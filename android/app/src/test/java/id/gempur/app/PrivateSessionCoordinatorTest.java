package id.gempur.app;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class PrivateSessionCoordinatorTest {
    private static void rejectedActivation(PrivateSessionCoordinator gate) {
        try { gate.requireActivationAllowed(); fail("Activation must wait for old teardown and effects"); }
        catch (IllegalStateException expected) { assertNotNull(expected.getMessage()); }
    }
    @Test public void newerAcceptedChoiceInvalidatesOldGenerationEvenWithSameAccount() {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
        long old = gate.generation();
        synchronized (gate.lock) { gate.requireActivationAllowed(); gate.activationCommitted(); }
        assertFalse(gate.canStop(old));
        assertFalse(gate.beginStop(new Object(), old));
        assertTrue(gate.canStop(gate.generation()));
        assertFalse(gate.canStop(-1));
    }
    @Test public void fenceNeedsBothEffectsAndOwningTeardownInEitherOrder() {
        for (boolean teardownFirst : new boolean[]{false, true}) {
            PrivateSessionCoordinator gate = new PrivateSessionCoordinator(); Object owner = new Object();
            long old = gate.generation(); assertTrue(gate.beginStop(owner, old));
            rejectedActivation(gate);
            if (teardownFirst) gate.teardownFinished(owner); else gate.effectsFinished(owner);
            rejectedActivation(gate);
            if (teardownFirst) gate.effectsFinished(owner); else gate.teardownFinished(owner);
            gate.requireActivationAllowed(); assertFalse(gate.canStop(old));
        }
    }
    @Test public void unrelatedCallbacksCannotReleaseOrReplacePendingStop() {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator(); Object owner = new Object(), other = new Object();
        assertFalse(gate.beginStop(null, gate.generation()));
        assertTrue(gate.beginStop(owner, gate.generation()));
        assertFalse(gate.beginStop(other, gate.generation()));
        gate.effectsFinished(other); gate.teardownFinished(other); rejectedActivation(gate);
        gate.effectsFinished(owner); gate.teardownFinished(other); rejectedActivation(gate);
        gate.teardownFinished(owner); gate.requireActivationAllowed();
        long current = gate.generation();
        gate.effectsFinished(owner); gate.teardownFinished(owner);
        assertEquals(current, gate.generation());
    }
    @Test public void activationCannotCrossConditionalCommitCriticalSection() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator(); Object owner = new Object();
        CountDownLatch inside = new CountDownLatch(1), release = new CountDownLatch(1), attempted = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        long dispatched = gate.generation();
        Thread stop = new Thread(() -> {
            try { synchronized (gate.lock) {
                assertTrue(gate.canStop(dispatched)); inside.countDown();
                assertTrue(release.await(5, TimeUnit.SECONDS));
                assertTrue(gate.beginStop(owner, dispatched));
            } } catch (Throwable error) { failure.compareAndSet(null, error); }
        });
        Thread activation = new Thread(() -> {
            try { assertTrue(inside.await(5, TimeUnit.SECONDS)); attempted.countDown();
                synchronized (gate.lock) { rejectedActivation(gate); }
            } catch (Throwable error) { failure.compareAndSet(null, error); }
        });
        stop.start(); activation.start();
        try { assertTrue(attempted.await(5, TimeUnit.SECONDS)); } finally { release.countDown(); }
        stop.join(5000); activation.join(5000);
        assertFalse(stop.isAlive()); assertFalse(activation.isAlive());
        if (failure.get() != null) throw new AssertionError(failure.get());
    }
    @Test public void earlyTeardownStillFencesUntilDeferredEffectsFinish() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator(); Object owner = new Object();
        assertTrue(gate.beginStop(owner, gate.generation()));
        CountDownLatch destroyed = new CountDownLatch(1); AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread destroy = new Thread(() -> { gate.teardownFinished(owner); destroyed.countDown(); });
        Thread activation = new Thread(() -> {
            try { assertTrue(destroyed.await(5, TimeUnit.SECONDS)); rejectedActivation(gate); }
            catch (Throwable error) { failure.set(error); }
        });
        destroy.start(); activation.start(); destroy.join(5000); activation.join(5000);
        assertFalse(destroy.isAlive()); assertFalse(activation.isAlive());
        if (failure.get() != null) throw new AssertionError(failure.get());
        gate.effectsFinished(owner); gate.requireActivationAllowed();
    }
    @Test public void currentOutcomeCommitsRetryAndStatusButRejectedContextDoesNeither() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
        DetectionInboxRetry retry = new DetectionInboxRetry(); AtomicReference<String> status = new AtomicReference<>("ready");
        Runnable failed = () -> { retry.failed(100, 429); status.set("deferred"); };
        assertFalse(gate.completeIfCurrent(gate.generation(), () -> true, action -> false, failed));
        assertTrue(retry.canAttempt(100)); assertEquals("ready", status.get());
        assertTrue(gate.completeIfCurrent(gate.generation(), () -> true, action -> action.run(), failed));
        assertFalse(retry.canAttempt(300_099)); assertTrue(retry.canAttempt(300_100)); assertEquals("deferred", status.get());
        assertTrue(gate.completeIfCurrent(gate.generation(), () -> true, action -> action.run(), retry::succeeded));
        assertTrue(retry.canAttempt(100));
    }
    @Test public void staleGenerationDeadOwnerAndPendingFenceCannotReachOutcome() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator(); long old = gate.generation();
        PrivateSessionCoordinator.BoundContext forbidden = action -> { fail("Obsolete outcome must not enter account/vault context"); return false; };
        Runnable forbiddenOutcome = () -> fail("Obsolete outcome must not mutate retry/status");
        gate.activationCommitted();
        assertFalse(gate.completeIfCurrent(old, () -> true, forbidden, forbiddenOutcome));
        assertFalse(gate.completeIfCurrent(gate.generation(), () -> false, forbidden, forbiddenOutcome));
        assertTrue(gate.beginStop(new Object(), gate.generation()));
        assertFalse(gate.completeIfCurrent(gate.generation(), () -> true, forbidden, forbiddenOutcome));
    }
    @Test public void unreadableContextAndOwnerChangeDuringContextDoNotCommit() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator(); Runnable forbidden = () -> fail("Unknown context must not publish fallback state");
        try {
            gate.completeIfCurrent(gate.generation(), () -> true, action -> { throw new java.io.IOException("synthetic vault failure"); }, forbidden);
            fail("Context failure must propagate to the containing facade");
        } catch (java.io.IOException expected) { assertEquals("synthetic vault failure", expected.getMessage()); }
        java.util.concurrent.atomic.AtomicBoolean alive = new java.util.concurrent.atomic.AtomicBoolean(true);
        assertFalse(gate.completeIfCurrent(gate.generation(), alive::get, action -> { alive.set(false); return action.run(); }, forbidden));
        java.util.concurrent.atomic.AtomicBoolean watching = new java.util.concurrent.atomic.AtomicBoolean(true);
        assertFalse(gate.completeIfCurrent(gate.generation(), () -> watching.get(),
                action -> { watching.set(false); return action.run(); }, forbidden));
        AtomicReference<String> partial = new AtomicReference<>("unchanged");
        try {
            gate.completeIfCurrent(gate.generation(), () -> true, action -> action.run(), () -> {
                partial.set("local-callback-started"); throw new IllegalStateException("synthetic status failure");
            });
            fail("Callback error must reach the facade; no rollback is implied");
        } catch (IllegalStateException expected) { assertEquals("synthetic status failure", expected.getMessage()); }
        assertEquals("local-callback-started", partial.get());
    }
    @Test public void acceptedActivationWaitsUntilCurrentOutcomeCallbackFinishes() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator(); long old = gate.generation();
        CountDownLatch inside = new CountDownLatch(1), attempted = new CountDownLatch(1), release = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>(); AtomicReference<String> status = new AtomicReference<>("pending");
        Thread outcome = new Thread(() -> {
            try { assertTrue(gate.completeIfCurrent(old, () -> true, action -> {
                inside.countDown(); assertTrue(release.await(5, TimeUnit.SECONDS)); return action.run();
            }, () -> { assertEquals(old, gate.generation()); status.set("completed-before-activation"); })); }
            catch (Throwable error) { failure.compareAndSet(null, error); }
        });
        Thread activation = new Thread(() -> {
            try { assertTrue(inside.await(5, TimeUnit.SECONDS)); attempted.countDown();
                synchronized (gate.lock) { assertEquals("completed-before-activation", status.get()); gate.activationCommitted(); }
            } catch (Throwable error) { failure.compareAndSet(null, error); }
        });
        outcome.start(); activation.start();
        try { assertTrue(attempted.await(5, TimeUnit.SECONDS)); } finally { release.countDown(); }
        outcome.join(5000); activation.join(5000); assertFalse(outcome.isAlive()); assertFalse(activation.isAlive());
        if (failure.get() != null) throw new AssertionError(failure.get());
        assertFalse(gate.completeIfCurrent(old, () -> true, action -> action.run(), () -> fail("Activation invalidates old completion")));
    }

    @Test public void checkedStorageCompletionRejectsStaleContextBeforeAckAndStatus() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
        long dispatched = gate.generation(); AtomicReference<String> result = new AtomicReference<>("pending");
        PrivateSessionCoordinator.CheckedAction ack = () -> { result.set("accepted"); return true; };
        assertFalse(gate.completeCheckedIfCurrent(dispatched, () -> true, action -> false, ack));
        assertEquals("pending", result.get());
        gate.activationCommitted(); // Same account and epoch can still represent a newer local choice.
        assertFalse(gate.completeCheckedIfCurrent(dispatched, () -> true,
                action -> { fail("New consent must reject before account/vault callback"); return false; }, ack));
        assertEquals("pending", result.get());
        assertTrue(gate.completeCheckedIfCurrent(gate.generation(), () -> true, action -> action.run(), ack));
        assertEquals("accepted", result.get());
    }
    @Test public void checkedStorageFailurePropagatesAndFalseIsNotSuccessfulCompletion() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
        java.io.IOException storageFailure = new java.io.IOException("synthetic ACK write failure");
        AtomicReference<String> result = new AtomicReference<>("pending");
        try {
            gate.completeCheckedIfCurrent(gate.generation(), () -> true, action -> action.run(), () -> {
                throw storageFailure;
            });
            fail("Matching storage failure must reach outer bound error handling");
        } catch (java.io.IOException expected) { assertSame(storageFailure, expected); }
        assertEquals("pending", result.get());
        assertFalse(gate.completeCheckedIfCurrent(gate.generation(), () -> true, action -> action.run(), () -> false));
        assertEquals("pending", result.get());
        // Failed callbacks do not create a teardown fence or grant a fresh activation implicitly.
        gate.requireActivationAllowed(); assertEquals(0, gate.generation());
    }

    @Test public void staleOrFailedGrantEndCannotPublishOrRunCleanup() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator(); long old = gate.generation();
        Runnable forbidden = () -> fail("Rejected grant end must not publish or clean allowances");
        assertFalse(gate.completeWithEffectsIfCurrent(old, () -> true, action -> false,
                () -> { fail("Wrong account/epoch must not disable grant"); return true; }, forbidden, forbidden));
        assertFalse(gate.completeWithEffectsIfCurrent(old, () -> true, action -> action.run(), () -> false, forbidden, forbidden));
        java.io.IOException failure = new java.io.IOException("synthetic grant write failure");
        try {
            gate.completeWithEffectsIfCurrent(old, () -> true, action -> action.run(), () -> { throw failure; }, forbidden, forbidden);
            fail("Storage failure must propagate");
        } catch (java.io.IOException expected) { assertSame(failure, expected); }
        gate.requireActivationAllowed(); assertEquals(old, gate.generation());
        gate.activationCommitted();
        assertFalse(gate.completeWithEffectsIfCurrent(old, () -> true, action -> action.run(), () -> {
            fail("Same-account new consent must reject old grant end"); return true;
        }, forbidden, forbidden));
    }
    @Test public void grantCleanupRunsOutsideLocksAndFencesActivationUntilAttemptFinishes() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator(); Object accountAndEpoch = new Object();
        CountDownLatch cleaning = new CountDownLatch(1), release = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>(); AtomicReference<String> state = new AtomicReference<>("enabled");
        long old = gate.generation();
        Thread end = new Thread(() -> {
            try {
                assertTrue(gate.completeWithEffectsIfCurrent(old, () -> true,
                    action -> { synchronized (accountAndEpoch) { return action.run(); } },
                    () -> { assertTrue(Thread.holdsLock(accountAndEpoch)); state.set("disabled"); return true; },
                    () -> { assertTrue(Thread.holdsLock(accountAndEpoch)); state.set("grant-ended"); },
                    () -> {
                        assertFalse(Thread.holdsLock(gate.lock)); assertFalse(Thread.holdsLock(accountAndEpoch));
                        cleaning.countDown();
                        try { assertTrue(release.await(5, TimeUnit.SECONDS)); }
                        catch (InterruptedException interrupted) { throw new AssertionError(interrupted); }
                    }));
            } catch (Throwable error) { failure.set(error); }
        });
        end.start();
        try {
            assertTrue(cleaning.await(5, TimeUnit.SECONDS)); assertEquals("grant-ended", state.get());
            rejectedActivation(gate); assertFalse(gate.canStop(gate.generation()));
            assertFalse(gate.beginStop(new Object(), gate.generation()));
            gate.effectsFinished(new Object()); gate.teardownFinished(new Object()); rejectedActivation(gate);
        } finally { release.countDown(); }
        end.join(5000); assertFalse(end.isAlive()); if (failure.get() != null) throw new AssertionError(failure.get());
        gate.requireActivationAllowed(); assertEquals(old + 1, gate.generation());
        assertFalse(gate.canStop(old)); // Late results remain obsolete after cleanup releases its fence.
        gate.activationCommitted(); assertEquals(old + 2, gate.generation());
    }
    @Test public void publicationOrCleanupExceptionCannotLeakGrantEffectFence() throws Exception {
        for (boolean publicationFails : new boolean[]{true, false}) {
            PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
            AtomicReference<String> attempted = new AtomicReference<>("no");
            IllegalStateException failure = new IllegalStateException("synthetic deferred effect failure");
            try {
                gate.completeWithEffectsIfCurrent(0, () -> true, action -> action.run(), () -> true,
                    () -> { rejectedActivation(gate); if (publicationFails) throw failure; },
                    () -> { rejectedActivation(gate); attempted.set("yes"); if (!publicationFails) throw failure; });
                fail("Failure must reach caller");
            } catch (IllegalStateException expected) { assertSame(failure, expected); }
            assertEquals("yes", attempted.get()); gate.requireActivationAllowed(); assertEquals(1, gate.generation());
            assertFalse(gate.canStop(0));
        }
    }

    @Test public void companionWatchEndRejectsLateSameAccountReoptInAndWatchOff() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
        java.util.concurrent.atomic.AtomicBoolean watching = new java.util.concurrent.atomic.AtomicBoolean(true);
        long dispatched = gate.generation(); gate.activationCommitted(); // Accepted new watch choice on the same account.
        Runnable forbidden = () -> fail("Old pairing response cannot publish or cancel newer watch alerts");
        assertFalse(gate.completeWithEffectsIfCurrent(dispatched, watching::get, action -> action.run(),
                () -> { watching.set(false); return true; }, forbidden, forbidden));
        assertTrue(watching.get());
        // A manual false choice can keep generation unchanged; recheck the watch predicate in the bound context.
        assertFalse(gate.completeWithEffectsIfCurrent(gate.generation(), watching::get,
                action -> { watching.set(false); return action.run(); },
                () -> { fail("Already-off watch must not commit a response"); return true; }, forbidden, forbidden));
    }
    @Test public void companionWatchWriteFailureDoesNotPublishOrFenceAndCancelFailureStillAttemptsCleanup() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
        java.util.concurrent.atomic.AtomicBoolean watching = new java.util.concurrent.atomic.AtomicBoolean(true);
        Runnable forbidden = () -> fail("Failed watch preference write must not publish/cancel alerts");
        try {
            gate.completeWithEffectsIfCurrent(0, watching::get, action -> action.run(), () -> {
                watching.set(false); throw new IllegalStateException("synthetic preference commit failure");
            }, forbidden, forbidden);
            fail("Preference failure must propagate, without rollback claim");
        } catch (IllegalStateException expected) { assertEquals("synthetic preference commit failure", expected.getMessage()); }
        assertFalse(watching.get()); gate.requireActivationAllowed(); assertEquals(0, gate.generation());
        watching.set(true); AtomicReference<String> attempted = new AtomicReference<>("none");
        try {
            gate.completeWithEffectsIfCurrent(0, watching::get, action -> action.run(),
                () -> { watching.set(false); return true; }, () -> assertFalse(watching.get()), () -> {
                    rejectedActivation(gate);
                    PrivateSessionCoordinator.cleanupAttempts(
                            () -> { attempted.set("cancel"); throw new IllegalStateException("synthetic cancel failure"); },
                            () -> attempted.set("allowances"));
                });
            fail("Cancellation failure must propagate after the cleanup attempt");
        } catch (IllegalStateException expected) { assertEquals("synthetic cancel failure", expected.getMessage()); }
        assertEquals("allowances", attempted.get()); gate.requireActivationAllowed(); assertEquals(1, gate.generation());
    }

    @Test public void unavailableAccountReadFailureDoesNotDisableOrCleanNewSession() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
        java.io.IOException unreadable = new java.io.IOException("synthetic account read failure");
        Runnable forbidden = () -> fail("Unknown account cannot stop or clean another session");
        try {
            gate.completeWithWriteFailureEffectsIfCurrent(0, () -> true, action -> { throw unreadable; },
                    () -> { fail("Unreadable account must not reach write"); return true; }, forbidden, forbidden, forbidden);
            fail("Context read failure must propagate");
        } catch (java.io.IOException expected) { assertSame(unreadable, expected); }
        assertEquals(0, gate.generation()); gate.requireActivationAllowed();
        gate.activationCommitted();
        assertFalse(gate.completeWithWriteFailureEffectsIfCurrent(0, () -> true, action -> action.run(),
                () -> { fail("New activation invalidates old account result"); return true; }, forbidden, forbidden, forbidden));
    }

    @Test public void unavailableAccountDurableOffSurvivesWatchPreferencePublicationFailure() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
        java.util.concurrent.atomic.AtomicBoolean grant = new java.util.concurrent.atomic.AtomicBoolean(true);
        AtomicReference<String> status = new AtomicReference<>("old"), cleanup = new AtomicReference<>("pending");
        IllegalStateException preferences = new IllegalStateException("synthetic watch preference commit failure");
        try {
            gate.completeWithWriteFailureEffectsIfCurrent(0, () -> true, action -> action.run(),
                () -> { grant.set(false); return true; },
                () -> { assertFalse(grant.get()); rejectedActivation(gate); throw preferences; },
                () -> fail("Successful vault write must not run failed-write local-off"),
                () -> { assertFalse(Thread.holdsLock(gate.lock)); rejectedActivation(gate); cleanup.set("attempted"); });
            fail("Preference publication failure must propagate");
        } catch (IllegalStateException expected) { assertSame(preferences, expected); }
        assertFalse(grant.get()); assertEquals("old", status.get()); assertEquals("attempted", cleanup.get());
        assertEquals(1, gate.generation()); gate.requireActivationAllowed(); assertFalse(gate.canStop(0));
    }

    @Test public void unavailableAccountWriteFailureClearsConsentAndAttemptsCleanupDespitePreferenceFailure() throws Exception {
        for (boolean preferencesFail : new boolean[]{false, true}) {
            PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
            java.util.concurrent.atomic.AtomicBoolean localConsent = new java.util.concurrent.atomic.AtomicBoolean(true);
            java.util.concurrent.atomic.AtomicInteger attempts = new java.util.concurrent.atomic.AtomicInteger();
            java.io.IOException write = new java.io.IOException("synthetic vault write failure");
            IllegalStateException preferences = new IllegalStateException("synthetic local-off preference failure");
            try {
                gate.completeWithWriteFailureEffectsIfCurrent(0, () -> true, action -> action.run(),
                    () -> { throw write; }, () -> fail("Failed write cannot publish successful grant-off"),
                    () -> { localConsent.set(false); if (preferencesFail) throw preferences; },
                    () -> { assertFalse(localConsent.get()); rejectedActivation(gate); attempts.incrementAndGet(); });
                fail("Original write failure must propagate after cleanup");
            } catch (java.io.IOException expected) {
                assertSame(write, expected); assertEquals(preferencesFail ? 1 : 0, expected.getSuppressed().length);
                if (preferencesFail) assertSame(preferences, expected.getSuppressed()[0]);
            }
            assertFalse(localConsent.get()); assertEquals(1, attempts.get()); assertEquals(1, gate.generation());
            assertFalse(gate.canStop(0)); gate.requireActivationAllowed();
        }
    }

    @Test public void successfulOrRejectedBoundWriteRunsOnlyItsApplicableCallbacks() throws Exception {
        for (boolean written : new boolean[]{true, false}) {
            PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
            java.util.concurrent.atomic.AtomicInteger published = new java.util.concurrent.atomic.AtomicInteger(), cleaned = new java.util.concurrent.atomic.AtomicInteger();
            assertEquals(written, gate.completeWithWriteFailureEffectsIfCurrent(0, () -> true, action -> action.run(),
                    () -> written, published::incrementAndGet, () -> fail("Only thrown write failure may clear consent"), cleaned::incrementAndGet));
            assertEquals(written ? 1 : 0, published.get()); assertEquals(written ? 1 : 0, cleaned.get());
            assertEquals(written ? 1 : 0, gate.generation()); gate.requireActivationAllowed();
        }
    }

    @Test public void failedWriteCleanupIsOutsideContextLocksAndFencesNewActivationUntilAttemptFinishes() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator(); Object accountAndEpoch = new Object();
        CountDownLatch cleaning = new CountDownLatch(1), release = new CountDownLatch(1);
        AtomicReference<Throwable> result = new AtomicReference<>();
        java.io.IOException write = new java.io.IOException("synthetic held-write failure");
        IllegalStateException preferences = new IllegalStateException("synthetic preferences failure");
        Thread end = new Thread(() -> {
            try {
                gate.completeWithWriteFailureEffectsIfCurrent(0, () -> true,
                    action -> { synchronized (accountAndEpoch) { return action.run(); } },
                    () -> { assertTrue(Thread.holdsLock(accountAndEpoch)); throw write; },
                    () -> fail("Write failure must not publish success"),
                    () -> { assertTrue(Thread.holdsLock(accountAndEpoch)); throw preferences; },
                    () -> {
                        assertFalse(Thread.holdsLock(gate.lock)); assertFalse(Thread.holdsLock(accountAndEpoch));
                        cleaning.countDown();
                        try { assertTrue(release.await(5, TimeUnit.SECONDS)); }
                        catch (InterruptedException interrupted) { throw new AssertionError(interrupted); }
                    });
                result.set(new AssertionError("Original write failure must propagate"));
            } catch (Throwable failure) { result.set(failure); }
        });
        end.start();
        try {
            assertTrue(cleaning.await(5, TimeUnit.SECONDS)); rejectedActivation(gate);
            assertFalse(gate.canStop(gate.generation()));
            assertFalse(gate.completeCheckedIfCurrent(gate.generation(), () -> true, action -> action.run(),
                    () -> { fail("Another completion cannot run during failed-write cleanup"); return true; }));
        } finally { release.countDown(); }
        end.join(5000); assertFalse(end.isAlive()); assertSame(write, result.get());
        assertEquals(1, write.getSuppressed().length); assertSame(preferences, write.getSuppressed()[0]);
        assertEquals(1, gate.generation()); assertFalse(gate.canStop(0)); gate.requireActivationAllowed();
    }

    @Test public void failedWriteCleanupExceptionIsSuppressedAndCannotLeakFence() throws Exception {
        PrivateSessionCoordinator gate = new PrivateSessionCoordinator();
        java.io.IOException write = new java.io.IOException("synthetic write failure");
        IllegalStateException preferences = new IllegalStateException("synthetic preference failure");
        IllegalStateException cleanup = new IllegalStateException("synthetic cleanup failure");
        try {
            gate.completeWithWriteFailureEffectsIfCurrent(0, () -> true, action -> action.run(), () -> { throw write; },
                    () -> fail("Failed write must not publish success"), () -> { throw preferences; },
                    () -> { rejectedActivation(gate); throw cleanup; });
            fail("Original write error must survive cleanup failure");
        } catch (java.io.IOException expected) {
            assertSame(write, expected); assertArrayEquals(new Throwable[]{preferences, cleanup}, expected.getSuppressed());
        }
        gate.requireActivationAllowed(); assertEquals(1, gate.generation()); assertFalse(gate.canStop(0));
    }

}
