package id.gempur.app;

import android.content.Context;
import android.os.Build;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;

/** Compiled by the build gate; execution requires an isolated disposable emulator. */
@RunWith(AndroidJUnit4.class)
public final class PrivateMonitorStoreTest {
    private Context context;
    private PrivateMonitorStore store;
    private static final String PAIR_A = "pair_aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    private static final String PAIR_B = "pair_bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
    private static final String DEVICE = "device_cccccccccccccccccccccccccccccccc";

    @Before public void disposableEmulatorOnly() throws Exception {
        assumeTrue("Use a recognized emulator, never a personal phone", "ranchu".equals(Build.HARDWARE) || "goldfish".equals(Build.HARDWARE));
        assumeTrue("Explicit disposable-data opt-in required", "true".equals(InstrumentationRegistry.getArguments().getString("gempurDisposableTestData")));
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        store = new PrivateMonitorStore(context);
        // Reset only synthetic revocation state on the explicitly disposable emulator.
        store.disable(); JSONObject pending = store.pendingServerOff();
        if (!pending.optString("pairingId").isEmpty()) store.acknowledgeServerOff(pending);
        store.clear();
    }
    private void enable(String pair, int version) throws Exception {
        assertTrue(store.enable(store.epoch(), pair, 1, version, new JSONArray().put("domain"), "https://private-fixture.org", DEVICE));
    }
    private static void record(PrivateMonitorStore targetStore, String target) throws Exception {
        targetStore.recordObserved("domain", target, "known_rule", "known", "blocked",
                System.currentTimeMillis(), targetStore.observationEpoch(), () -> true);
    }
    @Test public void localConsentRecoveryEndsPersistedGrantAndKeepsRevocationProof() throws Exception {
        enable(PAIR_A, 3);
        record(store, "fixture-risk.org");
        JSONObject oldGrant = store.sharing();
        assertEquals(1, store.batch(oldGrant).length());
        // Reopen the durable vault; the recovery hook is used before restoring in-memory local consent.
        PrivateMonitoring.endUnresumedSharing(context);
        PrivateMonitorStore reopened = new PrivateMonitorStore(context);
        assertFalse(reopened.sharing().optBoolean("enabled"));
        assertEquals(0, reopened.batch(oldGrant).length());
        assertEquals(1, reopened.events().length());
        JSONObject pending = reopened.pendingServerOff();
        assertEquals(PAIR_A, pending.getString("pairingId"));
        assertEquals(DEVICE, pending.getString("deviceId"));
        assertEquals("https://private-fixture.org", pending.getString("endpoint"));
        assertEquals(3, pending.getInt("automationVersion"));
        assertFalse(pending.getString("revocationId").isEmpty());
        try { enable(PAIR_A, 4); fail("Unresolved server-off must block a new grant"); }
        catch (IllegalStateException expected) { /* preserve the revocation */ }
        PrivateMonitoring.endUnresumedSharing(context);
        assertEquals(pending.toString(), reopened.pendingServerOff().toString());
        assertTrue(reopened.acknowledgeServerOff(pending));
        enable(PAIR_A, 4);
        assertEquals(0, reopened.batch(reopened.sharing()).length());
    }
    @Test public void queuedObservationCannotBindToLaterGrantOrSurviveClear() throws Exception {
        long observedAt = System.currentTimeMillis();
        PrivateMonitorStore.ObservationEpoch beforeGrant = store.observationEpoch();
        enable(PAIR_A, 1);
        assertFalse(store.recordObserved("domain", "fixture-risk.org", "known_rule", "known", "blocked",
                observedAt, beforeGrant, () -> true));
        assertEquals(0, store.events().length());
        PrivateMonitorStore.ObservationEpoch beforeClear = store.observationEpoch();
        store.clear();
        assertFalse(store.recordObserved("domain", "fixture-risk.org", "known_rule", "known", "blocked",
                observedAt, beforeClear, () -> true));
        assertEquals(0, store.events().length());
        assertEquals(PAIR_A, store.pendingServerOff().getString("pairingId"));
    }
    @Test public void observationTimeAndLocalConsentSurviveAsynchronousDelay() throws Exception {
        PrivateMonitorStore.ObservationEpoch epoch = store.observationEpoch();
        long observedAt = PrivateEventPolicy.bucket(System.currentTimeMillis()) - PrivateEventPolicy.BUCKET_MS + 1_000;
        assertFalse(store.recordObserved("domain", "fixture-risk.org", "known_rule", "known", "blocked",
                observedAt, epoch, () -> false));
        assertFalse(store.recordObserved("domain", "fixture-risk.org", "known_rule", "known", "blocked",
                observedAt - PrivateEventPolicy.TTL_MS, epoch, () -> true));
        assertEquals(0, store.events().length());
        assertTrue(store.recordObserved("domain", "fixture-risk.org", "known_rule", "known", "blocked",
                observedAt, epoch, () -> true));
        assertSame(epoch, new PrivateMonitorStore(context).observationEpoch());
        assertFalse(store.recordObserved("domain", "fixture-risk.org", "known_rule", "known", "blocked",
                observedAt, epoch, () -> true));
        JSONObject event = store.events().getJSONObject(0);
        assertEquals(Instant.ofEpochMilli(PrivateEventPolicy.bucket(observedAt)).toString(), event.getString("occurredAt"));
        assertEquals(2, event.getInt("count"));
    }
    @Test public void sharingDefaultsOffAndOldLocalEventsAreNotUploaded() throws Exception {
        assertFalse(store.sharing().optBoolean("enabled"));
        record(store, "fixture-risk.org");
        enable(PAIR_A, 1);
        assertEquals(0, store.batch(store.sharing()).length());
        record(store, "fixture-risk.org");
        assertEquals(1, store.batch(store.sharing()).length());
        assertEquals(2, store.events().length());
    }
    @Test public void retriesFreezePayloadWhileLocalBurstCountCanGrow() throws Exception {
        enable(PAIR_A, 1); JSONObject grant = store.sharing();
        record(store, "fixture-risk.org");
        record(store, "fixture-risk.org");
        JSONObject first = store.batch(grant).getJSONObject(0);
        assertEquals(2, first.getInt("count"));
        record(store, "fixture-risk.org");
        JSONObject retry = store.batch(grant).getJSONObject(0);
        assertEquals(first.toString(), retry.toString());
        assertEquals(3, store.events().getJSONObject(0).getInt("count"));
        assertTrue(store.accepted(grant, new JSONArray().put(first.getString("eventId"))));
        assertEquals(0, store.batch(grant).length());
    }
    @Test public void revocationInvalidatesLateEnableAndNeverReplaysToNewPair() throws Exception {
        long staleEpoch = store.epoch(); store.disable();
        assertFalse(store.enable(staleEpoch, PAIR_A, 1, 1, new JSONArray().put("domain"), "https://private-fixture.org", DEVICE));
        enable(PAIR_A, 1);
        record(store, "fixture-risk.org");
        JSONObject oldGrant = store.sharing(); String oldId = store.batch(oldGrant).getJSONObject(0).getString("eventId");
        store.disable();
        JSONObject pending = store.pendingServerOff();
        assertEquals(PAIR_A, pending.getString("pairingId"));
        try { enable(PAIR_B, 2); fail("Unacknowledged remote stop must block re-enable"); } catch (IllegalStateException expected) {}
        store.acknowledgeServerOff(pending);
        enable(PAIR_B, 2);
        assertEquals(0, store.batch(store.sharing()).length());
        assertFalse(store.accepted(oldGrant, new JSONArray().put(oldId)));
        record(store, "fixture-risk.org");
        JSONObject fresh = store.batch(store.sharing()).getJSONObject(0);
        assertNotEquals(oldId, fresh.getString("eventId"));
    }
    @Test(timeout = 15_000) public void separateInstancesSerializeWritesAndDoNotOverwriteAccountVault() throws Exception {
        LocalStore account = new LocalStore(context); String old = account.get("private-test-marker");
        account.put("private-test-marker", "synthetic-marker");
        try {
            CountDownLatch start = new CountDownLatch(1); AtomicReference<Exception> failure = new AtomicReference<>();
            Thread[] threads = new Thread[16];
            for (int i = 0; i < threads.length; i++) {
                final int index = i;
                threads[i] = new Thread(() -> {
                    try { start.await(); record(new PrivateMonitorStore(context), "fixture" + index + ".risk-domain.org"); }
                    catch (Exception error) { failure.compareAndSet(null, error); }
                }); threads[i].start();
            }
            start.countDown(); for (Thread thread : threads) thread.join();
            if (failure.get() != null) throw failure.get();
            JSONArray events = new PrivateMonitorStore(context).events(); Set<String> targets = new HashSet<>();
            for (int i = 0; i < events.length(); i++) targets.add(events.getJSONObject(i).getString("target"));
            assertEquals(16, targets.size());
            assertEquals("synthetic-marker", new LocalStore(context).get("private-test-marker"));
        } finally { new LocalStore(context).put("private-test-marker", old); }
    }
    @Test public void lateStopAcknowledgementCannotEraseNewerPendingStop() throws Exception {
        enable(PAIR_A, 1); store.disable(); JSONObject first = store.pendingServerOff();
        assertTrue(store.acknowledgeServerOff(first)); enable(PAIR_A, 2); store.disable();
        JSONObject second = store.pendingServerOff(); assertNotEquals(first.getString("revocationId"), second.getString("revocationId"));
        assertFalse(store.acknowledgeServerOff(first));
        assertEquals(second.getString("revocationId"), store.pendingServerOff().getString("revocationId"));
        store.clear(); store.disable();
        assertEquals(second.getString("revocationId"), store.pendingServerOff().getString("revocationId"));
        assertTrue(store.acknowledgeServerOff(second));
        assertTrue(store.pendingServerOff().optString("pairingId").isEmpty());
    }
    @Test public void conditionalEpochDisablePreservesHistoryAndBoundRevocationProof() throws Exception {
        enable(PAIR_A, 8);
        record(store, "fixture-risk.org");
        long current = store.epoch();
        assertFalse(store.disableAtEpoch(current - 1));
        assertTrue(store.sharing().optBoolean("enabled"));
        assertTrue(store.disableAtEpoch(current));
        assertFalse(store.sharing().optBoolean("enabled"));
        assertEquals(1, store.events().length());
        JSONObject pending = store.pendingServerOff();
        assertEquals(PAIR_A, pending.getString("pairingId"));
        assertEquals(DEVICE, pending.getString("deviceId"));
        assertEquals("https://private-fixture.org", pending.getString("endpoint"));
        assertEquals(8, pending.getInt("automationVersion"));
        String revocation = pending.getString("revocationId");
        assertFalse(revocation.isEmpty());
        assertFalse(store.disableAtEpoch(current));
        assertEquals(revocation, store.pendingServerOff().getString("revocationId"));
    }
    @Test public void boundAccountActionRejectsStaleIdentityAndSerializesAccountWriter() throws Exception {
        LocalStore account = new LocalStore(context);
        String oldEndpoint = account.get("endpoint"), oldToken = account.get("token");
        try {
            account.put("endpoint", "https://private-fixture.org"); account.put("token", "synthetic-before");
            JSONObject dispatched = account.remoteContext();
            JSONObject wrong = new JSONObject(dispatched.toString()).put("token", "synthetic-wrong");
            assertFalse(account.ifRemoteContextCurrent(wrong, () -> { fail("Stale account action must not run"); return true; }));
            CountDownLatch inside = new CountDownLatch(1), release = new CountDownLatch(1), attempted = new CountDownLatch(1);
            AtomicReference<Throwable> failure = new AtomicReference<>(); AtomicReference<String> tokenInside = new AtomicReference<>();
            Thread conditional = new Thread(() -> {
                try { assertTrue(account.ifRemoteContextCurrent(dispatched, () -> {
                    inside.countDown(); assertTrue(release.await(5, java.util.concurrent.TimeUnit.SECONDS));
                    tokenInside.set(account.get("token")); return true;
                })); } catch (Throwable error) { failure.compareAndSet(null, error); }
            });
            Thread writer = new Thread(() -> {
                try { assertTrue(inside.await(5, java.util.concurrent.TimeUnit.SECONDS)); attempted.countDown(); account.put("token", "synthetic-after"); }
                catch (Throwable error) { failure.compareAndSet(null, error); }
            });
            conditional.start(); writer.start();
            try { assertTrue(attempted.await(5, java.util.concurrent.TimeUnit.SECONDS)); } finally { release.countDown(); }
            conditional.join(5000); writer.join(5000);
            assertFalse(conditional.isAlive()); assertFalse(writer.isAlive());
            if (failure.get() != null) throw new AssertionError(failure.get());
            assertEquals("synthetic-before", tokenInside.get()); assertEquals("synthetic-after", account.get("token"));
        } finally { account.put("endpoint", oldEndpoint); account.put("token", oldToken); }
    }
    @Test public void boundEpochOutcomeRejectsOldEpochAndBlocksDisableWriter() throws Exception {
        enable(PAIR_A, 9); record(store, "fixture-risk.org"); long epoch = store.epoch();
        assertFalse(store.ifEpochCurrent(epoch - 1, () -> { fail("Old epoch must not apply retry/status"); return true; }));
        CountDownLatch inside = new CountDownLatch(1), attempted = new CountDownLatch(1), release = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>(); AtomicReference<Long> epochInside = new AtomicReference<>();
        Thread outcome = new Thread(() -> {
            try { assertTrue(store.ifEpochCurrent(epoch, () -> {
                inside.countDown(); assertTrue(release.await(5, java.util.concurrent.TimeUnit.SECONDS));
                epochInside.set(store.epoch()); return true;
            })); } catch (Throwable error) { failure.compareAndSet(null, error); }
        });
        Thread disable = new Thread(() -> {
            try { assertTrue(inside.await(5, java.util.concurrent.TimeUnit.SECONDS)); attempted.countDown(); new PrivateMonitorStore(context).disable(); }
            catch (Throwable error) { failure.compareAndSet(null, error); }
        });
        outcome.start(); disable.start();
        try { assertTrue(attempted.await(5, java.util.concurrent.TimeUnit.SECONDS)); } finally { release.countDown(); }
        outcome.join(5000); disable.join(5000); assertFalse(outcome.isAlive()); assertFalse(disable.isAlive());
        if (failure.get() != null) throw new AssertionError(failure.get());
        assertEquals(Long.valueOf(epoch), epochInside.get());
        assertFalse(store.ifEpochCurrent(epoch, () -> { fail("Disable must invalidate old outcome"); return true; }));
        assertEquals(1, store.events().length());
        assertEquals(PAIR_A, store.pendingServerOff().getString("pairingId"));
        assertEquals(9, store.pendingServerOff().getInt("automationVersion"));
    }

    @Test public void checkedEpochAckRetainsHistoryAndDoesNotAcknowledgeAfterDisable() throws Exception {
        enable(PAIR_A, 10); record(store, "fixture-risk.org");
        JSONObject grant = store.sharing(); long epoch = store.epoch();
        JSONArray batch = store.batch(grant); String id = batch.getJSONObject(0).getString("eventId");
        assertFalse(store.accepted(grant, new JSONArray()));
        assertFalse(store.accepted(grant, new JSONArray().put("unsubmitted-synthetic-id")));
        assertEquals(1, store.batch(grant).length());
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
        AtomicReference<String> published = new AtomicReference<>("pending");
        assertTrue(gate.completeCheckedIfCurrent(gate.generation(), () -> true,
                action -> store.ifEpochCurrent(epoch, action), () -> {
                    if (!store.accepted(grant, new JSONArray().put(id))) return false;
                    published.set("server_received"); return true;
                }));
        assertEquals("server_received", published.get());
        assertEquals(1, store.events().length()); assertEquals(0, store.batch(grant).length());
        store.disable(); JSONObject proof = store.pendingServerOff(); published.set("stopped");
        assertFalse(gate.completeCheckedIfCurrent(gate.generation(), () -> true,
                action -> store.ifEpochCurrent(epoch, action), () -> {
                    published.set("wrong"); return store.accepted(grant, new JSONArray().put(id));
                }));
        assertEquals("stopped", published.get()); assertEquals(1, store.events().length());
        assertEquals(proof.toString(), store.pendingServerOff().toString());
        assertFalse(store.accepted(grant, new JSONArray().put(id)));
    }

    @Test public void conditionalGrantEndPreservesHistoryAndProofRejectingOldEpochOrGrant() throws Exception {
        enable(PAIR_A, 11); record(store, "fixture-risk.org"); JSONObject grant = store.sharing();
        long epoch = store.epoch();
        assertFalse(store.ifEpochCurrent(epoch - 1, () -> { fail("Old epoch cannot end grant"); return true; }));
        JSONObject wrong = new JSONObject(grant.toString()).put("pairingId", PAIR_B);
        assertFalse(store.ifEpochCurrent(epoch, () -> store.disableIfCurrent(wrong)));
        assertTrue(store.sharing().getBoolean("enabled")); assertEquals(epoch, store.epoch());
        assertTrue(store.ifEpochCurrent(epoch, () -> store.disableIfCurrent(grant)));
        assertFalse(store.sharing().getBoolean("enabled")); assertEquals(1, store.events().length());
        assertEquals(0, store.batch(grant).length()); JSONObject pending = store.pendingServerOff();
        assertEquals(PAIR_A, pending.getString("pairingId")); assertEquals(DEVICE, pending.getString("deviceId"));
        assertEquals(11, pending.getInt("automationVersion"));
        assertEquals("https://private-fixture.org", pending.getString("endpoint"));
        assertFalse(pending.getString("revocationId").isEmpty());
        assertFalse(store.ifEpochCurrent(epoch, () -> { fail("Committed disable invalidates old epoch"); return true; }));
        assertEquals(pending.toString(), store.pendingServerOff().toString());
    }

    @Test public void boundCompanionWatchPreferenceEndsWithoutRewritingParticipantHistoryOrProof() throws Exception {
        enable(PAIR_A, 12); record(store, "fixture-risk.org"); store.disable();
        JSONObject proof = store.pendingServerOff(); String history = store.events().toString(); long epoch = store.epoch();
        android.content.SharedPreferences preferences = context.getSharedPreferences(PrivateMonitoring.PREFS, Context.MODE_PRIVATE);
        boolean previous = preferences.getBoolean("companion_watching", false);
        LocalStore account = new LocalStore(context); JSONObject dispatched = account.remoteContext();
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
        try {
            assertTrue(preferences.edit().putBoolean("companion_watching", true).commit());
            AtomicReference<String> status = new AtomicReference<>("watching"), effects = new AtomicReference<>("pending");
            assertTrue(gate.completeWithEffectsIfCurrent(gate.generation(), () -> preferences.getBoolean("companion_watching", false),
                action -> account.ifRemoteContextCurrent(dispatched, () -> store.ifEpochCurrent(epoch, action)),
                () -> preferences.edit().putBoolean("companion_watching", false).commit(),
                () -> status.set("pairing_ended"), () -> {
                    assertFalse(Thread.holdsLock(gate.lock)); effects.set("attempted");
                }));
            assertFalse(preferences.getBoolean("companion_watching", true));
            assertEquals("pairing_ended", status.get()); assertEquals("attempted", effects.get());
            assertEquals(epoch, store.epoch()); assertEquals(history, store.events().toString());
            assertEquals(proof.toString(), store.pendingServerOff().toString());
        } finally { assertTrue(preferences.edit().putBoolean("companion_watching", previous).commit()); }
    }

}
