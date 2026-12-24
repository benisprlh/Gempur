package id.gempur.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

/** Explicit private-trial facade. Ordinary distributions cannot activate this feature. */
public final class PrivateMonitoring {
    static final String PREFS = "gempur-private-monitor-state";
    static final String STATUS_CHANNEL = "gempur_private_status";
    static final String ALERT_CHANNEL = "gempur_private_alerts";
    static final int STATUS_NOTIFICATION = 301, LOCAL_NOTIFICATION = 302, COMPANION_NOTIFICATION = 303,
            COMPANION_REQUEST_NOTIFICATION = 304;
    static final Object NOTIFICATION_LOCK = new Object();
    private static final Object LOCAL_CONSENT_LOCK = PrivateSessionCoordinator.INSTANCE.lock;
    // A stopped service or failed local-off save cannot reuse an earlier in-memory opt-in.
    private static volatile Object localObservationConsent;
    private PrivateMonitoring() {}

    static final class Observation {
        private final long observedAt;
        private final PrivateMonitorStore.ObservationEpoch epoch;
        private final Object localConsent;
        private final Object aiConsent;

        private Observation(long observedAt, PrivateMonitorStore.ObservationEpoch epoch, Object localConsent, Object aiConsent) {
            this.observedAt = observedAt;
            this.epoch = epoch;
            this.localConsent = localConsent;
            this.aiConsent = aiConsent;
        }

        boolean allowsAi() { return aiConsent != null; }

        private boolean stillConsented(Context context, boolean ai) {
            return localConsent == localObservationConsent && localEnabled(context)
                    && localConsent == localObservationConsent
                    && (!ai || (aiConsent != null && aiConsent == DomainAiRepository.observationConsent(context)));
        }
    }

    static Observation observe(Context context) {
        if (!BuildConfig.PRIVATE_BUILD || !isRunning()) return null;
        try {
            Object local = localObservationConsent;
            if (local == null) return null;
            PrivateMonitorStore store = new PrivateMonitorStore(context);
            PrivateMonitorStore.ObservationEpoch epoch = store.observationEpoch();
            if (epoch == null) return null;
            Object ai = DomainAiRepository.observationConsent(context);
            long observedAt = System.currentTimeMillis();
            if (!localEnabled(context) || local != localObservationConsent || store.observationEpoch() != epoch) return null;
            return new Observation(observedAt, epoch, local, ai);
        } catch (RuntimeException unavailable) {
            // Observation failure must not interrupt DNS forwarding.
            return null;
        }
    }

    static void recordObserved(Context context, String kind, String target, String reason, String verdict, String action,
            Observation observation) {
        if (!BuildConfig.PRIVATE_BUILD || observation == null) return;
        boolean ai = "ml_model".equals(reason);
        try {
            PrivateMonitorStore store = new PrivateMonitorStore(context);
            boolean created = store.recordObserved(kind, target, reason, verdict, action, observation.observedAt,
                    observation.epoch, () -> observation.stillConsented(context, ai));
            synchronized (NOTIFICATION_LOCK) {
                if (created && store.observationEpoch() == observation.epoch && observation.stillConsented(context, ai)) {
                    NotificationManager manager = context.getSystemService(NotificationManager.class);
                    manager.notify(LOCAL_NOTIFICATION, alert(context, "Deteksi lokal perlu ditinjau", "Buka Gempur untuk melihat alasan. Ini bukan bukti seseorang berjudi.").setOnlyAlertOnce(true).build());
                }
            }
        } catch (IllegalArgumentException diagnosticsOrInvalid) {
            // Synthetic diagnostics and malformed targets must never be activity reports.
        } catch (Exception failure) { state(context, "storage_error", "Deteksi tidak tersimpan. Proteksi lokal tetap berjalan."); }
    }

    /** Invoke only from an explicit foreground user action, after the disclosure. */
    public static void start(Context context) {
        requirePrivate();
        if (!notificationsVisible(context)) throw new IllegalStateException("Aktifkan izin dan kedua kanal notifikasi Gempur privat terlebih dahulu.");
        synchronized (LOCAL_CONSENT_LOCK) {
            PrivateSessionCoordinator.INSTANCE.requireActivationAllowed();
            context.startForegroundService(new Intent(context, PrivateAutomationService.class).setAction(PrivateAutomationService.ACTION_START));
            PrivateSessionCoordinator.INSTANCE.activationCommitted();
        }
    }
    /** Invalidates local observation consent and attempts shutdown; UI separately synchronizes remote grant revocation. */
    public static void stop(Context context) {
        if (!BuildConfig.PRIVATE_BUILD) return;
        boolean localResultsConfirmed = PrivateStopAttempts.runWithResults(
                () -> saveLocalOff(context, true),
                () -> disableSharingWithResult(context),
                () -> context.stopService(new Intent(context, PrivateAutomationService.class)),
                () -> cancelAlerts(context));
        state(context, localResultsConfirmed ? "stopped" : "storage_error", localResultsConfirmed
                ? "Penghentian layanan privat diminta di HP ini."
                : "Penghentian layanan diminta, tetapi hasil penyimpanan pilihan, penghentian berbagi atau pencabutan koreksi lokal belum dapat dikonfirmasi. Periksa penyimpanan HP.");
    }
    public static boolean isRunning() { return BuildConfig.PRIVATE_BUILD && PrivateAutomationService.isRunning(); }
    public static boolean localEnabled(Context context) {
        return BuildConfig.PRIVATE_BUILD && localObservationConsent != null && isRunning()
                && prefs(context).getBoolean("local_enabled", false) && notificationsVisible(context);
    }
    public static void setLocalEnabled(Context context, boolean enabled) {
        requirePrivate();
        if (!enabled) {
            boolean resultsConfirmed = PrivateStopAttempts.runWithCleanup(() -> saveLocalOff(context, false),
                    () -> disableSharingWithResult(context));
            if (!resultsConfirmed) throw new IllegalStateException("Penyimpanan pilihan deteksi, penghentian berbagi atau pencabutan koreksi lokal belum dapat dikonfirmasi.");
            return;
        }
        synchronized (LOCAL_CONSENT_LOCK) {
            PrivateSessionCoordinator.INSTANCE.requireActivationAllowed();
            if (!notificationsVisible(context)) throw new IllegalStateException("Izinkan notifikasi Gempur privat sebelum mengaktifkan deteksi.");
            boolean restoringConsent = localObservationConsent == null;
            localObservationConsent = null;
            if (restoringConsent) {
                try { endUnresumedSharing(context); }
                catch (Exception failure) { throw new IllegalStateException("Persetujuan deteksi belum diaktifkan. Periksa penyimpanan dan pencabutan koreksi lokal.", failure); }
            }
            if (!prefs(context).edit().putBoolean("local_enabled", true).commit()) throw new IllegalStateException("Pilihan deteksi belum tersimpan.");
            localObservationConsent = new Object();
            PrivateSessionCoordinator.INSTANCE.activationCommitted();
        }
    }
    // Process death may skip Service.onDestroy. A local-only opt-in must not revive its durable grant.
    static void endUnresumedSharing(Context context) throws Exception {
        if (!PrivateStopAttempts.runCheckedWithCleanup(
                () -> new PrivateMonitorStore(context).disable(),
                () -> clearAllowances(context))) {
            throw new IllegalStateException("Pencabutan koreksi lokal belum dapat dikonfirmasi.");
        }
    }
    private static boolean saveLocalOff(Context context, boolean stopCompanion) {
        synchronized (LOCAL_CONSENT_LOCK) {
            localObservationConsent = null;
            SharedPreferences.Editor edit = prefs(context).edit().putBoolean("local_enabled", false);
            if (stopCompanion) edit.putBoolean("companion_watching", false);
            return edit.commit();
        }
    }
    public static boolean companionWatching(Context context) { return BuildConfig.PRIVATE_BUILD && prefs(context).getBoolean("companion_watching", false); }
    public static void setCompanionWatching(Context context, boolean enabled) {
        requirePrivate();
        synchronized (LOCAL_CONSENT_LOCK) {
            if (enabled) PrivateSessionCoordinator.INSTANCE.requireActivationAllowed();
            if (enabled && !notificationsVisible(context)) throw new IllegalStateException("Izinkan notifikasi sebelum menyalakan pendamping.");
            if (!prefs(context).edit().putBoolean("companion_watching", enabled).commit()) throw new IllegalStateException("Pilihan pendamping belum tersimpan.");
            if (enabled) PrivateSessionCoordinator.INSTANCE.activationCommitted();
        }
    }
    public static long sharingEpoch(Context context) {
        if (!BuildConfig.PRIVATE_BUILD) return -1;
        try { return new PrivateMonitorStore(context).epoch(); }
        catch (Exception failure) { throw unavailable(failure); }
    }
    public static JSONObject sharing(Context context) {
        try { return BuildConfig.PRIVATE_BUILD ? new PrivateMonitorStore(context).sharing() : new JSONObject().put("enabled", false); }
        catch (Exception failure) { throw unavailable(failure); }
    }
    public static void enableSharing(Context context, String pairingId, int consentVersion, int automationVersion, JSONArray scopes) {
        long epoch = sharingEpoch(context);
        if (!enableSharingIfCurrent(context, epoch, pairingId, consentVersion, automationVersion, scopes)) throw new IllegalStateException("Pilihan berbagi berubah. Tinjau ulang sebelum mengaktifkan.");
    }
    public static boolean enableSharingIfCurrent(Context context, long epoch, String pairingId, int consentVersion, int automationVersion, JSONArray scopes) {
        requirePrivate();
        synchronized (LOCAL_CONSENT_LOCK) {
            PrivateSessionCoordinator.INSTANCE.requireActivationAllowed();
            if (!localEnabled(context)) throw new IllegalStateException("Aktifkan deteksi lokal dan notifikasi terlebih dahulu.");
            try {
                JSONObject account = new LocalStore(context).remoteContext();
                if (account.optString("token").isEmpty() || account.optString("deviceId").isEmpty() || !pairingId.equals(account.optString("pairingId"))
                        || !Integer.toString(consentVersion).equals(account.optString("consentVersion")) || !account.optString("pendingRevocation").isEmpty()
                        || !account.optString("pendingAutomationOffPairing").isEmpty()) throw new IllegalStateException("Sinkronkan sesi dan persetujuan pasangan terlebih dahulu.");
                String endpoint = CompanionClient.validateEndpoint(account.optString("endpoint"), BuildConfig.DEBUG);
                boolean enabled = new PrivateMonitorStore(context).enable(epoch, pairingId, consentVersion, automationVersion, scopes, endpoint, account.optString("deviceId"));
                if (enabled) PrivateSessionCoordinator.INSTANCE.activationCommitted();
                return enabled;
            }
            catch (Exception failure) { throw unavailable(failure); }
        }
    }

    public static void disableSharing(Context context) {
        disableSharingWithResult(context);
    }
    /** Reports local operation results only, not OS completion or server revocation proof. */
    private static boolean disableSharingWithResult(Context context) {
        if (!BuildConfig.PRIVATE_BUILD) return true;
        return PrivateStopAttempts.runWithCleanup(() -> {
            try { new PrivateMonitorStore(context).disable(); return true; }
            catch (Exception failure) {
                // Fail closed even if a corrupt vault prevents queue mutation.
                boolean flagsSaved = saveLocalOff(context, true);
                state(context, "storage_error", flagsSaved ? "Penyimpanan privat perlu diperiksa; pengiriman dihentikan." : "Penyimpanan dan pilihan privat gagal ditulis. Hentikan layanan dan periksa penyimpanan HP.");
                return false;
            }
        }, () -> clearAllowances(context));
    }
    static long authenticationGeneration() { return PrivateSessionCoordinator.INSTANCE.generation(); }
    /** Binds retry/status only. Unreadable or obsolete contexts publish no unbound fallback status. */
    static boolean completeOutcomeIfCurrent(Context context, JSONObject account, long epoch, long generation, boolean watching,
            java.util.function.BooleanSupplier serviceCurrent, Runnable completion) {
        if (!BuildConfig.PRIVATE_BUILD || account == null || serviceCurrent == null) return false;
        try {
            return PrivateSessionCoordinator.INSTANCE.completeIfCurrent(generation,
                    () -> serviceCurrent.getAsBoolean() && companionWatching(context) == watching,
                    action -> new LocalStore(context).ifRemoteContextCurrent(account,
                            () -> new PrivateMonitorStore(context).ifEpochCurrent(epoch, action)), completion);
        } catch (Exception unavailable) { return false; }
    }

    /** Upload ACK/status only: checked vault failure must reach the bound outer error handler. */
    static boolean completeUploadIfCurrent(Context context, JSONObject account, long epoch, long generation, boolean watching,
            java.util.function.BooleanSupplier serviceCurrent, PrivateSessionCoordinator.CheckedAction completion) throws Exception {
        if (!BuildConfig.PRIVATE_BUILD || account == null || serviceCurrent == null) return false;
        return PrivateSessionCoordinator.INSTANCE.completeCheckedIfCurrent(generation,
                () -> serviceCurrent.getAsBoolean() && companionWatching(context) == watching
                        && localObservationConsent != null && prefs(context).getBoolean("local_enabled", false),
                action -> new LocalStore(context).ifRemoteContextCurrent(account,
                        () -> new PrivateMonitorStore(context).ifEpochCurrent(epoch, action)), completion);
    }

    /** Upload grant termination only; cleanup attempts finish before accepting another activation. */
    static boolean endUploadGrantIfCurrent(Context context, JSONObject account, JSONObject grant, long epoch,
            long generation, boolean watching, java.util.function.BooleanSupplier serviceCurrent,
            String status, String message) throws Exception {
        if (!BuildConfig.PRIVATE_BUILD || account == null || grant == null || serviceCurrent == null) return false;
        PrivateMonitorStore store = new PrivateMonitorStore(context);
        return PrivateSessionCoordinator.INSTANCE.completeWithEffectsIfCurrent(generation,
                () -> serviceCurrent.getAsBoolean() && companionWatching(context) == watching,
                action -> new LocalStore(context).ifRemoteContextCurrent(account,
                        () -> store.ifEpochCurrent(epoch, action)),
                () -> store.disableIfCurrent(grant),
                () -> state(context, status, message),
                () -> clearAllowances(context));
    }

    /** Ends only the matching unavailable-account snapshot; no unbound fallback on storage/context failure. */
    static boolean endUnavailableAccountIfCurrent(Context context, JSONObject account, long epoch, long generation,
            boolean watching, java.util.function.BooleanSupplier serviceCurrent) throws Exception {
        if (!BuildConfig.PRIVATE_BUILD || account == null || serviceCurrent == null) return false;
        if (!account.optString("token").isEmpty() && !account.optString("endpoint").isEmpty()
                && account.optString("pendingRevocation").isEmpty() && account.optString("pendingAutomationOffPairing").isEmpty()) return false;
        PrivateMonitorStore store = new PrivateMonitorStore(context);
        return PrivateSessionCoordinator.INSTANCE.completeWithWriteFailureEffectsIfCurrent(generation,
                () -> serviceCurrent.getAsBoolean() && companionWatching(context) == watching,
                action -> new LocalStore(context).ifRemoteContextCurrent(account,
                        () -> store.ifEpochCurrent(epoch, action)),
                () -> store.disableAtEpoch(epoch),
                () -> {
                    setCompanionWatching(context, false);
                    state(context, "account_required", "Sesi belum siap atau pencabutan belum selesai. Tidak ada data dikirim.");
                },
                () -> {
                    if (!saveLocalOff(context, true)) throw new IllegalStateException("Pilihan privat belum tersimpan setelah kegagalan penyimpanan.");
                },
                () -> clearAllowances(context));
    }

    /** Companion polling termination only; no participant grant/history/proof is rewritten. */
    static boolean endCompanionWatchIfCurrent(Context context, JSONObject account, long epoch, long generation,
            java.util.function.BooleanSupplier serviceCurrent, boolean clearTemporaryAllowances,
            String status, String message) throws Exception {
        if (!BuildConfig.PRIVATE_BUILD || account == null || serviceCurrent == null) return false;
        return PrivateSessionCoordinator.INSTANCE.completeWithEffectsIfCurrent(generation,
                () -> serviceCurrent.getAsBoolean() && companionWatching(context),
                action -> new LocalStore(context).ifRemoteContextCurrent(account,
                        () -> new PrivateMonitorStore(context).ifEpochCurrent(epoch, action)),
                () -> { setCompanionWatching(context, false); return true; },
                () -> state(context, status, message),
                () -> PrivateSessionCoordinator.cleanupAttempts(() -> cancelAlerts(context),
                        () -> { if (clearTemporaryAllowances) clearAllowances(context); }));
    }

    /** Atomically binds only the local conditional mutation; remote revocation still needs proof. */
    static boolean stopForAuthenticationIfCurrent(Context context, JSONObject account, long epoch, long generation,
            Object owner, java.util.function.BooleanSupplier serviceCurrent, Runnable markStopping) {
        if (!BuildConfig.PRIVATE_BUILD || owner == null || serviceCurrent == null || markStopping == null) return false;
        PrivateSessionCoordinator gate = PrivateSessionCoordinator.INSTANCE;
        final boolean[] flagsSaved = {false};
        boolean accepted;
        try {
            synchronized (LOCAL_CONSENT_LOCK) {
                if (!gate.canStop(generation) || !serviceCurrent.getAsBoolean()) return false;
                accepted = new LocalStore(context).ifRemoteContextCurrent(account, () -> {
                    if (!serviceCurrent.getAsBoolean() || !new PrivateMonitorStore(context).disableAtEpoch(epoch)) return false;
                    flagsSaved[0] = saveLocalOff(context, true);
                    if (!gate.beginStop(owner, generation)) throw new IllegalStateException("Private stop generation changed");
                    markStopping.run();
                    return true;
                });
            }
        } catch (Exception unavailable) {
            // Unknown account/epoch or an uncommitted vault transition must not stop another session.
            try { state(context, "storage_error", "Penghentian sesi belum dapat dikonfirmasi. Periksa penyimpanan dan pilihan privat."); }
            catch (RuntimeException failed) { /* Do not cancel the polling worker while reporting a vault failure. */ }
            return false;
        }
        if (!accepted) return false;
        try {
            // All account/private locks are released before notification or framework side effects.
            boolean cleanupConfirmed = true;
            try { cleanupConfirmed = clearAllowances(context); } catch (RuntimeException failed) { cleanupConfirmed = false; }
            try { cancelAlerts(context); } catch (RuntimeException failed) { cleanupConfirmed = false; }
            boolean stopRequested;
            try { stopRequested = context.stopService(new Intent(context, PrivateAutomationService.class)); }
            catch (RuntimeException failed) { stopRequested = false; }
            try {
                if (!flagsSaved[0]) state(context, "storage_error", "Sesi dihentikan, tetapi pilihan belum tersimpan. Periksa penyimpanan HP.");
                else if (!cleanupConfirmed || !stopRequested) state(context, "session_stop_pending", "Pilihan privat dihentikan. Akhir layanan atau pembersihan belum dikonfirmasi; aktivasi baru menunggu proses berhenti.");
                else state(context, "session_ended", "Sesi server berakhir. Masuk ulang sebelum mengaktifkan privat.");
            } catch (RuntimeException failed) { /* Memory remains off and the owner fence remains until actual teardown. */ }
        } finally { gate.effectsFinished(owner); }
        return true;
    }
    public static JSONObject pendingServerOff(Context context) {
        if (!BuildConfig.PRIVATE_BUILD) return new JSONObject();
        try { return new PrivateMonitorStore(context).pendingServerOff(); }
        catch (Exception failure) { throw unavailable(failure); }
    }
    public static boolean acknowledgeServerOff(Context context, JSONObject expectedPending) {
        if (!BuildConfig.PRIVATE_BUILD) return false;
        try { return new PrivateMonitorStore(context).acknowledgeServerOff(expectedPending); }
        catch (Exception failure) { throw unavailable(failure); }
    }
    public static JSONArray events(Context context) {
        if (!BuildConfig.PRIVATE_BUILD) return new JSONArray();
        try { return new PrivateMonitorStore(context).events(); }
        catch (Exception failure) { throw unavailable(failure); }
    }
    public static JSONObject status(Context context) {
        try {
            JSONObject result = new JSONObject().put("running", isRunning()).put("state", prefs(context).getString("state", "stopped"))
                    .put("message", prefs(context).getString("message", "")).put("updatedAt", prefs(context).getLong("updated_at", 0))
                    .put("localEnabled", localEnabled(context)).put("companionWatching", companionWatching(context));
            if (BuildConfig.PRIVATE_BUILD) result.put("overflowCount", new PrivateMonitorStore(context).overflow());
            return result;
        } catch (Exception failure) { throw unavailable(failure); }
    }
    public static void clear(Context context) {
        if (!BuildConfig.PRIVATE_BUILD) return;
        stop(context);
        try { new PrivateMonitorStore(context).clear(); }
        catch (Exception failure) { throw unavailable(failure); }
    }
    static void state(Context context, String state, String message) {
        prefs(context).edit().putString("state", state).putString("message", message).putLong("updated_at", System.currentTimeMillis()).apply();
    }
    static boolean notificationsVisible(Context context) {
        if (!BuildConfig.PRIVATE_BUILD) return false;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return false;
        manager.createNotificationChannel(new NotificationChannel(STATUS_CHANNEL, "Layanan privat terlihat", NotificationManager.IMPORTANCE_LOW));
        manager.createNotificationChannel(new NotificationChannel(ALERT_CHANNEL, "Deteksi dan permintaan tinjauan", NotificationManager.IMPORTANCE_DEFAULT));
        NotificationChannel status = manager.getNotificationChannel(STATUS_CHANNEL), alerts = manager.getNotificationChannel(ALERT_CHANNEL);
        return manager.areNotificationsEnabled() && status != null && status.getImportance() != NotificationManager.IMPORTANCE_NONE
                && alerts != null && alerts.getImportance() != NotificationManager.IMPORTANCE_NONE;
    }
    static Notification.Builder alert(Context context, String title, String text) {
        Intent intent = new Intent(context, MainActivity.class).putExtra("private_tab", true).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent open = PendingIntent.getActivity(context, 310, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification publicVersion = new Notification.Builder(context, ALERT_CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Gempur").setContentText("Ada pembaruan privat.").build();
        return new Notification.Builder(context, ALERT_CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title).setContentText(text).setContentIntent(open).setAutoCancel(true)
                .setVisibility(Notification.VISIBILITY_PRIVATE).setPublicVersion(publicVersion);
    }
    static void cancelAlerts(Context context) {
        synchronized (NOTIFICATION_LOCK) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                PrivateStopAttempts.runAll(
                        () -> manager.cancel(LOCAL_NOTIFICATION),
                        () -> manager.cancel(COMPANION_NOTIFICATION),
                        () -> manager.cancel(COMPANION_REQUEST_NOTIFICATION));
            }
        }
    }
    static void serviceStopped(Context context) {
        if (!BuildConfig.PRIVATE_BUILD) return;
        boolean resultsConfirmed = PrivateStopAttempts.runWithCleanup(() -> saveLocalOff(context, true),
                () -> PrivateStopAttempts.runWithCleanup(() -> disableSharingWithResult(context),
                        () -> { cancelAlerts(context); return true; }));
        if (!resultsConfirmed) state(context, "storage_error", "Penghentian layanan diminta, tetapi hasil penyimpanan pilihan, penghentian berbagi atau pencabutan koreksi lokal belum dapat dikonfirmasi. Periksa penyimpanan HP.");
    }
    static boolean clearAllowances(Context context) {
        if (!BuildConfig.PRIVATE_BUILD) return true;
        try {
            // Independent stores: a failed domain cleanup must not skip the app cleanup attempt.
            PrivateSessionCoordinator.cleanupAttempts(() -> RuleRepository.clearTemporaryAllowances(context),
                    () -> AppRiskRepository.clearTemporaryAllowances(context));
            return true;
        }
        catch (Exception failure) {
            try { state(context, "allowance_storage_error", "Pencabutan koreksi lokal belum tersimpan. Periksa penyimpanan dan masa berlaku izin."); }
            catch (RuntimeException failed) { /* Preserve the cleanup failure even when its status cannot be saved. */ }
            return false;
        }
    }
    private static SharedPreferences prefs(Context context) { return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE); }
    private static void requirePrivate() { if (!BuildConfig.PRIVATE_BUILD) throw new IllegalStateException("Fitur ini hanya tersedia di APK uji privat."); }
    private static IllegalStateException unavailable(Exception cause) { return new IllegalStateException("Data privat belum dapat diproses. Tidak ada data yang dihapus otomatis.", cause); }
}
