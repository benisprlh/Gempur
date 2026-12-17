package id.gempur.app;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.SystemClock;
import org.json.JSONArray;
import org.json.JSONObject;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/** User-started visible polling, not push delivery and never a hidden permanent runner. */
public final class PrivateAutomationService extends Service {
    public static final String ACTION_START = "id.gempur.app.PRIVATE_AUTOMATION_START";
    public static final String ACTION_STOP = "id.gempur.app.PRIVATE_AUTOMATION_STOP";
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
    private ScheduledExecutorService worker;
    private final AtomicBoolean instanceAlive = new AtomicBoolean(true);
    private final Object authenticationStopOwner = new Object();
    private boolean activated; // Never-started/rejected instances do not own global consent cleanup.
    private final DetectionAlertCooldown detectionAlerts = new DetectionAlertCooldown();
    private final DetectionInboxRetry detectionInboxRetry = new DetectionInboxRetry();
    private long nextAttemptAt = 0;
    private int failures = 0;
    public static boolean isRunning() { return RUNNING.get(); }

    @Override public void onCreate() { super.onCreate(); }
    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (!BuildConfig.PRIVATE_BUILD || intent == null || !ACTION_START.equals(intent.getAction())) {
            PrivateStopAttempts.runAll(() -> PrivateMonitoring.stop(this), () -> stopSelf());
            return START_NOT_STICKY;
        }
        if (!PrivateMonitoring.notificationsVisible(this)) {
            permissionLost(); return START_NOT_STICKY;
        }
        synchronized (PrivateSessionCoordinator.INSTANCE.lock) {
            try { PrivateSessionCoordinator.INSTANCE.requireActivationAllowed(); }
            catch (IllegalStateException stopping) { stopSelf(startId); return START_NOT_STICKY; }
            if (RUNNING.get()) return START_NOT_STICKY;
            startForeground(PrivateMonitoring.STATUS_NOTIFICATION, statusNotification());
            activated = true;
            RUNNING.set(true);
            PrivateMonitoring.state(this, "starting", "Layanan privat terlihat. Pengiriman dan notifikasi dapat tertunda.");
            worker = Executors.newSingleThreadScheduledExecutor();
            worker.scheduleWithFixedDelay(this::tick, 0, 30, TimeUnit.SECONDS);
            return START_NOT_STICKY;
        }
    }

    private Notification statusNotification() {
        PendingIntent stop = PendingIntent.getService(this, 311, new Intent(this, PrivateAutomationService.class).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Intent openIntent = new Intent(this, MainActivity.class).putExtra("private_tab", true).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent open = PendingIntent.getActivity(this, 312, openIntent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(this, PrivateMonitoring.STATUS_CHANNEL).setSmallIcon(android.R.drawable.ic_lock_lock)
                .setContentTitle("Gempur privat aktif").setContentText("Deteksi/pendamping sesuai pilihan Anda. Ketuk untuk meninjau atau hentikan.")
                .setContentIntent(open).setDeleteIntent(stop).setOngoing(true).setVisibility(Notification.VISIBILITY_PRIVATE)
                .addAction(new Notification.Action.Builder(null, "Hentikan privat", stop).build()).build();
    }

    private void tick() {
        if (!workerMayContinue()) return;
        if (SystemClock.elapsedRealtime() < nextAttemptAt) return;
        JSONObject dispatchedAccount = null;
        long dispatchedEpoch = -1;
        long dispatchedGeneration = -1;
        boolean dispatchedWatching = false;
        try {
            dispatchedGeneration = PrivateMonitoring.authenticationGeneration();
            dispatchedEpoch = PrivateMonitoring.sharingEpoch(this);
            JSONObject grant = PrivateMonitoring.sharing(this);
            boolean watching = PrivateMonitoring.companionWatching(this);
            dispatchedWatching = watching;
            boolean sharing = grant.optBoolean("enabled");
            JSONObject account = new LocalStore(this).remoteContext(); // One atomic, read-only account snapshot.
            dispatchedAccount = account;
            if (!sharing && !watching) {
                completeOutcome(account, dispatchedEpoch, dispatchedGeneration, false,
                        () -> PrivateMonitoring.state(this, "local_only", "Tidak ada pengiriman otomatis ke pendamping pada pilihan saat ini."));
                return;
            }
            if (account.optString("token").isEmpty() || account.optString("endpoint").isEmpty() || !account.optString("pendingRevocation").isEmpty()
                    || !account.optString("pendingAutomationOffPairing").isEmpty()) {
                PrivateMonitoring.endUnavailableAccountIfCurrent(this, account, dispatchedEpoch, dispatchedGeneration, watching,
                        () -> instanceAlive.get() && RUNNING.get());
                return;
            }
            String role = account.optString("role"); if (role.isEmpty()) role = "participant";
            if (sharing && "participant".equals(role)) upload(account, grant, dispatchedEpoch, dispatchedGeneration, watching);
            else if (sharing) endGrant(account, grant, dispatchedEpoch, dispatchedGeneration, watching, "grant_changed", "Peran akun berubah. Tinjau ulang berbagi otomatis.");
            if (watching && "companion".equals(role)) pollCompanion(account, dispatchedEpoch, dispatchedGeneration);
            else if (watching) endCompanionWatch(account, dispatchedEpoch, dispatchedGeneration, false, "companion_role_changed", "Peran akun berubah. Tinjau sesi sebelum menyalakan notifikasi pendamping.");
            completeOutcome(account, dispatchedEpoch, dispatchedGeneration, watching, () -> { failures = 0; nextAttemptAt = 0; });
        } catch (CompanionClient.ApiException rejected) {
            if (rejected.status == 401) {
                PrivateMonitoring.stopForAuthenticationIfCurrent(this, dispatchedAccount, dispatchedEpoch,
                        dispatchedGeneration, authenticationStopOwner, () -> instanceAlive.get() && RUNNING.get(),
                        () -> { instanceAlive.set(false); RUNNING.set(false); });
            } else {
                long completedAt = SystemClock.elapsedRealtime();
                completeOutcome(dispatchedAccount, dispatchedEpoch, dispatchedGeneration, dispatchedWatching, () -> {
                    failures++;
                    nextAttemptAt = completedAt + (rejected.status == 429 ? 5 * 60_000 : backoff());
                    PrivateMonitoring.state(this, rejected.status == 429 ? "server_busy" : "server_rejected", "Server belum menerima pembaruan. Proteksi lokal tetap tersedia; periksa koneksi dan izin berbagi.");
                });
            }
        } catch (Exception unavailable) {
            long completedAt = SystemClock.elapsedRealtime();
            completeOutcome(dispatchedAccount, dispatchedEpoch, dispatchedGeneration, dispatchedWatching, () -> {
                failures++; nextAttemptAt = completedAt + backoff();
                PrivateMonitoring.state(this, "offline_or_unavailable", "Pembaruan belum tersinkron. Antrean berbatas waktu; tidak ada klaim pendamping sudah menerima.");
            });
        }
    }

    private void upload(JSONObject account, JSONObject grant, long epoch, long generation, boolean watching) throws Exception {
        PrivateMonitorStore store = new PrivateMonitorStore(this);
        if (!grant.optString("pairingId").equals(account.optString("pairingId"))
                || !grant.optString("endpoint").equals(account.optString("endpoint")) || !grant.optString("accountId").equals(account.optString("deviceId"))
                || !Integer.toString(grant.optInt("consentVersion")).equals(account.optString("consentVersion"))) {
            endGrant(account, grant, epoch, generation, watching, "grant_changed", "Pasangan/izin berubah. Tinjau ulang berbagi otomatis."); return;
        }
        JSONArray events = store.batch(grant);
        if (events.length() == 0) {
            PrivateMonitoring.completeUploadIfCurrent(this, account, epoch, generation, watching,
                    () -> instanceAlive.get() && RUNNING.get(), () -> {
                        PrivateMonitoring.state(this, "sharing_ready", "Belum ada antrean yang dapat dikirim pada pemeriksaan ini.");
                        return true;
                    });
            return;
        }
        if (!dispatchStillCurrent(account, grant, epoch, generation, watching)) return;
        JSONObject request = new JSONObject().put("pairingId", grant.getString("pairingId")).put("consentVersion", grant.getInt("consentVersion"))
                .put("automationVersion", grant.getInt("automationVersion")).put("events", events);
        try {
            JSONObject result = new CompanionClient(new LocalStore(this)).requestPinned("POST", "/api/detections", request, account);
            if (!dispatchStillCurrent(account, grant, epoch, generation, watching)) return;
            JSONArray accepted = result.getJSONArray("acceptedEventIds");
            // Only acknowledge IDs from this exact immutable batch; unexpected server IDs cannot mutate other events.
            Set<String> sent = new java.util.HashSet<>(); for (int i = 0; i < events.length(); i++) sent.add(events.getJSONObject(i).getString("eventId"));
            JSONArray checked = new JSONArray(); for (int i = 0; i < accepted.length(); i++) { String id = accepted.getString(i); if (sent.contains(id)) checked.put(id); }
            PrivateMonitoring.completeUploadIfCurrent(this, account, epoch, generation, watching,
                    () -> instanceAlive.get() && RUNNING.get(), () -> {
                        if (!store.accepted(grant, checked)) return false;
                        PrivateMonitoring.state(this, "server_received", "Server menerima deteksi yang disepakati. Ini belum membuktikan notifikasi terkirim atau dibaca.");
                        return true;
                    });
        } catch (CompanionClient.ApiException rejected) {
            if (rejected.status == 400 || rejected.status == 403 || rejected.status == 404 || rejected.status == 409) {
                endGrant(account, grant, epoch, generation, watching, "grant_ended", "Pengiriman dihentikan karena izin/protokol berubah. Tinjau ulang di HP ini.");
                return;
            }
            throw rejected;
        }
    }

    private boolean dispatchStillCurrent(JSONObject previous, JSONObject grant, long epoch, long generation, boolean watching) throws Exception {
        if (!workerMayContinue() || !PrivateMonitoring.localEnabled(this)) return false;
        JSONObject current = PrivateMonitoring.sharing(this);
        JSONObject account = new LocalStore(this).remoteContext();
        boolean grantMatches = PrivateMonitorStore.sameGrant(current, grant) && account.optString("token").equals(previous.optString("token"))
                && account.optString("endpoint").equals(previous.optString("endpoint")) && account.optString("pairingId").equals(grant.optString("pairingId"))
                && account.optString("endpoint").equals(grant.optString("endpoint")) && account.optString("deviceId").equals(grant.optString("accountId"))
                && account.optString("consentVersion").equals(Integer.toString(grant.optInt("consentVersion")))
                && account.optString("pendingRevocation").isEmpty() && account.optString("pendingAutomationOffPairing").isEmpty();
        if (!grantMatches) return false;
        // Bind the captured batch to consent as well as its grant. Network dispatch stays outside these locks.
        // A later accepted choice invalidates this snapshot even when account and grant epoch are unchanged.
        return PrivateMonitoring.completeUploadIfCurrent(this, previous, epoch, generation, watching,
                () -> instanceAlive.get() && RUNNING.get(), () -> true);
    }

    private boolean completeOutcome(JSONObject account, long epoch, long generation, boolean watching, Runnable completion) {
        return PrivateMonitoring.completeOutcomeIfCurrent(this, account, epoch, generation, watching,
                () -> instanceAlive.get() && RUNNING.get(), completion);
    }

    private void pollCompanion(JSONObject account, long epoch, long generation) throws Exception {
        String pairId = account.optString("pairingId");
        if (!pairId.matches("pair_[a-f0-9]{32}")) {
            endCompanionWatch(account, epoch, generation, false, "pairing_required", "Pilih pasangan aktif sebelum menyalakan notifikasi pendamping."); return;
        }
        CompanionClient api = new CompanionClient(new LocalStore(this));
        JSONObject me = api.requestPinned("GET", "/api/me", null, account);
        if (!watchStillCurrent(account, epoch, generation)) return;
        JSONObject device = me.getJSONObject("device");
        if (!"companion".equals(device.optString("role"))
                || !account.getString("deviceId").equals(device.get("id"))) {
            endCompanionWatch(account, epoch, generation, false, "companion_identity_changed", "Identitas pendamping berubah. Tinjau sesi sebelum menyalakan notifikasi kembali.");
            return;
        }
        JSONObject pairing = null; JSONArray pairings = me.getJSONArray("pairings");
        for (int i = 0; i < pairings.length(); i++) { JSONObject candidate = pairings.getJSONObject(i); if (pairId.equals(candidate.optString("id")) && "active".equals(candidate.optString("status"))) pairing = candidate; }
        if (pairing == null) {
            endCompanionWatch(account, epoch, generation, true, "pairing_ended", "Akses pendamping tidak lagi aktif."); return;
        }
        JSONObject dashboard = api.requestPinned("GET", "/api/pairings/" + pairId + "/dashboard", null, account);
        if (!watchStillCurrent(account, epoch, generation)) return;
        PrivateMonitorStore store = new PrivateMonitorStore(this);
        Set<String> notified = store.notified(pairId);
        postCompanionRequests(account, epoch, generation, pairId, dashboard, store, notified);

        JSONObject automation = pairing.optJSONObject("automation");
        if (automation != null && Boolean.TRUE.equals(automation.opt("enabled"))
                && detectionAlerts.canPost(SystemClock.elapsedRealtime()) && watchStillCurrent(account, epoch, generation)) {
            JSONObject inbox = null;
            if (detectionInboxRetry.canAttempt(SystemClock.elapsedRealtime())) {
                try {
                    inbox = api.requestPinned("GET", "/api/detections?pairingId=" + pairId, null, account);
                    if (!completeOutcome(account, epoch, generation, true, detectionInboxRetry::succeeded)) return;
                } catch (CompanionClient.ApiException rejected) {
                    if (rejected.status == 401) throw rejected; // Expired authentication still stops the session.
                    long completedAt = SystemClock.elapsedRealtime();
                    if (!completeOutcome(account, epoch, generation, true, () -> detectionInboxRetry.failed(completedAt, rejected.status))) return;
                } catch (Exception unavailable) {
                    long completedAt = SystemClock.elapsedRealtime();
                    if (!completeOutcome(account, epoch, generation, true, () -> detectionInboxRetry.failed(completedAt, 0))) return;
                }
            }
            if (!watchStillCurrent(account, epoch, generation)) return;
            if (inbox == null) {
                completeOutcome(account, epoch, generation, true, () -> PrivateMonitoring.state(this, "companion_inbox_deferred", "Bantuan/koreksi diperiksa. Inbox temuan belum tersedia; retry inbox terpisah dari bantuan. Notifikasi tetap dapat tertunda."));
                return;
            }
            // Storage/notification errors stay outside the fetch catch, so they are never treated as received.
            postDetectionSummary(account, epoch, generation, pairId, inbox, store, notified);
        }
        completeOutcome(account, epoch, generation, true, () -> PrivateMonitoring.state(this, "companion_polling", "Pendamping diperiksa berkala sekitar 30 detik saat layanan terlihat. Notifikasi dapat tertunda."));
    }

    private void postCompanionRequests(JSONObject account, long epoch, long generation, String pairId, JSONObject dashboard,
                                       PrivateMonitorStore store, Set<String> notified) throws Exception {
        JSONArray requestIds = new JSONArray();
        JSONArray exceptions = dashboard.optJSONArray("exceptions");
        if (exceptions != null) for (int i = 0; i < exceptions.length(); i++) {
            JSONObject exception = exceptions.getJSONObject(i); String id = exception.optString("id");
            if (id.matches("exception_[a-f0-9]{32}") && "pending".equals(exception.optString("state"))
                    && notified.add(id)) requestIds.put(id);
        }
        JSONArray supports = dashboard.optJSONArray("supports");
        if (supports != null) for (int i = 0; i < supports.length(); i++) {
            JSONObject support = supports.getJSONObject(i); String id = support.optString("id");
            if (id.matches("support_[a-f0-9]{32}") && "received".equals(support.optString("status"))
                    && notified.add(id)) requestIds.put(id);
        }
        synchronized (PrivateMonitoring.NOTIFICATION_LOCK) {
            if (requestIds.length() > 0 && watchStillCurrent(account, epoch, generation)) {
                getSystemService(NotificationManager.class).notify(PrivateMonitoring.COMPANION_REQUEST_NOTIFICATION,
                        PrivateMonitoring.alert(this, "Ada permintaan peserta", "Buka Gempur untuk meninjau permintaan.").build());
                store.markNotified(pairId, requestIds);
            }
        }
    }

    private void postDetectionSummary(JSONObject account, long epoch, long generation, String pairId, JSONObject inbox,
                                      PrivateMonitorStore store, Set<String> notified) throws Exception {
        if (!watchStillCurrent(account, epoch, generation)) return;
        JSONArray detectionIds = new JSONArray();
        JSONArray detections = inbox.optJSONArray("detections");
        long cutoff = System.currentTimeMillis() - PrivateEventPolicy.TTL_MS;
        if (detections != null) for (int i = 0; i < detections.length(); i++) {
            JSONObject event = detections.getJSONObject(i); String id = event.optString("id");
            long occurred; try { occurred = Instant.parse(event.getString("occurredAt")).toEpochMilli(); } catch (Exception invalid) { continue; }
            if (id.matches("detection_[a-f0-9]{32}") && event.isNull("readAt") && occurred >= cutoff
                    && occurred <= System.currentTimeMillis() + 60_000 && notified.add(id)) detectionIds.put(id);
        }
        synchronized (PrivateMonitoring.NOTIFICATION_LOCK) {
            if (detectionIds.length() > 0 && watchStillCurrent(account, epoch, generation)) {
                getSystemService(NotificationManager.class).notify(PrivateMonitoring.COMPANION_NOTIFICATION,
                        PrivateMonitoring.alert(this, "Ada temuan untuk ditinjau", "Buka Gempur untuk melihat temuan.")
                                .setOnlyAlertOnce(true).build());
                detectionAlerts.posted(SystemClock.elapsedRealtime());
                store.markNotified(pairId, detectionIds);
            }
        }
    }

    private boolean watchStillCurrent(JSONObject previous, long epoch, long generation) {
        if (!workerMayContinue() || !"companion".equals(previous.optString("role"))) return false;
        // Read-only gate for the captured poll. The notification request stays outside these context locks.
        // An accepted same-account re-opt-in invalidates this snapshot even if its epoch did not change.
        return completeOutcome(previous, epoch, generation, true, () -> {});
    }
    private boolean workerMayContinue() {
        return PrivateWorkerGuard.mayContinue(() -> activated && instanceAlive.get(), RUNNING::get,
                () -> PrivateMonitoring.notificationsVisible(this), this::permissionLost);
    }
    private long backoff() { return Math.min(5 * 60_000L, 30_000L * (1L << Math.min(failures, 4))); }
    private void endGrant(JSONObject account, JSONObject grant, long epoch, long generation, boolean watching,
            String status, String message) throws Exception {
        PrivateMonitoring.endUploadGrantIfCurrent(this, account, grant, epoch, generation, watching,
                () -> instanceAlive.get() && RUNNING.get(), status, message);
    }
    private void endCompanionWatch(JSONObject account, long epoch, long generation, boolean clearTemporaryAllowances,
            String status, String message) throws Exception {
        PrivateMonitoring.endCompanionWatchIfCurrent(this, account, epoch, generation,
                () -> instanceAlive.get() && RUNNING.get(), clearTemporaryAllowances, status, message);
    }
    private void permissionLost() {
        PrivateStopAttempts.runAll(() -> {
            PrivateMonitoring.stop(this);
            PrivateMonitoring.state(this, "notification_permission_required", "Izin/kanal notifikasi dinonaktifkan; penghentian layanan privat diminta. Periksa status penyimpanan dan sinkronisasi.");
        }, () -> stopSelf());
    }
    @Override public void onDestroy() {
        final boolean ownsCleanup;
        synchronized (PrivateSessionCoordinator.INSTANCE.lock) {
            instanceAlive.set(false);
            ownsCleanup = activated;
            if (ownsCleanup) RUNNING.set(false);
        }
        try {
            PrivateStopAttempts.runAll(
                    () -> { if (worker != null) worker.shutdownNow(); },
                    () -> { if (ownsCleanup) PrivateMonitoring.serviceStopped(this); },
                    () -> { if (ownsCleanup) stopForeground(STOP_FOREGROUND_REMOVE); });
        } finally {
            PrivateSessionCoordinator.INSTANCE.teardownFinished(authenticationStopOwner);
            super.onDestroy();
        }
    }
}
