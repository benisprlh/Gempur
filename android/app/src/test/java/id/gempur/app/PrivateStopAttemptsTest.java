package id.gempur.app;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class PrivateStopAttemptsTest {
    @Test public void checkedOperationCleanupPreservesResultsOrderAndExceptionIdentity() {
        for (int operationKind = 0; operationKind < 4; operationKind++)
            for (int cleanupKind = 0; cleanupKind < 3; cleanupKind++) {
                List<Integer> called = new ArrayList<>();
                Exception operationFailure = operationKind == 0 ? null
                        : operationKind == 1 ? new Exception("checked operation")
                        : operationKind == 2 ? new IllegalStateException("runtime operation")
                        : new Exception("suppression disabled", null, false, true) {};
                RuntimeException cleanupFailure = new IllegalStateException("cleanup");
                final int cleanupOutcome = cleanupKind;
                Exception caught = null;
                boolean result = false;
                try {
                    result = PrivateStopAttempts.runCheckedWithCleanup(
                            () -> { called.add(0); if (operationFailure != null) throw operationFailure; },
                            () -> { called.add(1); if (cleanupOutcome == 2) throw cleanupFailure;
                                return cleanupOutcome == 1; });
                } catch (Exception failure) { caught = failure; }
                assertEquals(Arrays.asList(0, 1), called);
                if (operationFailure == null && cleanupKind != 2) {
                    assertNull(caught);
                    assertEquals(cleanupKind == 1, result);
                } else {
                    assertSame(operationFailure != null ? operationFailure : cleanupFailure, caught);
                    assertArrayEquals(operationKind != 0 && operationKind != 3 && cleanupKind == 2
                            ? new Throwable[]{cleanupFailure} : new Throwable[0], caught.getSuppressed());
                }
            }
    }

    @Test public void checkedCleanupReusingRuntimePrimaryDoesNotSelfSuppress() {
        List<Integer> called = new ArrayList<>();
        RuntimeException sameFailure = new IllegalStateException("shared failure");
        try {
            PrivateStopAttempts.runCheckedWithCleanup(() -> { called.add(0); throw sameFailure; },
                    () -> { called.add(1); throw sameFailure; });
            fail("Failure must remain visible");
        } catch (Exception actual) {
            assertSame(sameFailure, actual);
            assertEquals(0, actual.getSuppressed().length);
        }
        assertEquals(Arrays.asList(0, 1), called);
    }

    @Test public void normalStopAttemptsKeepTheirOrder() {
        List<Integer> called = new ArrayList<>();
        PrivateStopAttempts.run(() -> called.add(0), () -> called.add(1),
                () -> called.add(2), () -> called.add(3));
        assertEquals(Arrays.asList(0, 1, 2, 3), called);
    }

    @Test public void anyRuntimeFailureCombinationStillAttemptsEveryPhaseAndPreservesFailures() {
        for (int mask = 1; mask < 16; mask++) {
            List<Integer> called = new ArrayList<>();
            RuntimeException[] failures = new RuntimeException[]{new IllegalStateException("prefs"),
                    new IllegalStateException("sharing"), new IllegalStateException("stop"),
                    new IllegalStateException("notification")};
            final int failing = mask;
            Runnable[] phases = new Runnable[4];
            for (int i = 0; i < phases.length; i++) {
                final int phase = i;
                phases[i] = () -> { called.add(phase); if ((failing & (1 << phase)) != 0) throw failures[phase]; };
            }
            try { PrivateStopAttempts.run(phases[0], phases[1], phases[2], phases[3]); fail("Failure must remain visible"); }
            catch (RuntimeException actual) {
                int first = Integer.numberOfTrailingZeros(mask);
                assertSame(failures[first], actual);
                List<Throwable> later = new ArrayList<>();
                for (int i = first + 1; i < 4; i++) if ((mask & (1 << i)) != 0) later.add(failures[i]);
                assertArrayEquals(later.toArray(new Throwable[0]), actual.getSuppressed());
            }
            assertEquals(Arrays.asList(0, 1, 2, 3), called);
        }
    }

    @Test public void repeatedExceptionInstanceCannotSkipLaterAttemptsThroughSelfSuppression() {
        List<Integer> called = new ArrayList<>();
        RuntimeException sameFailure = new IllegalStateException("shared failure");
        try {
            PrivateStopAttempts.run(() -> { called.add(0); throw sameFailure; },
                    () -> { called.add(1); throw sameFailure; },
                    () -> { called.add(2); throw sameFailure; }, () -> called.add(3));
            fail("Failure must remain visible");
        } catch (RuntimeException actual) {
            assertSame(sameFailure, actual);
            assertEquals(0, actual.getSuppressed().length);
        }
        assertEquals(Arrays.asList(0, 1, 2, 3), called);
    }

    @Test public void threeAlertAttemptsKeepOrderForEveryRuntimeFailureCombination() {
        for (int mask = 0; mask < 8; mask++) {
            List<Integer> called = new ArrayList<>();
            RuntimeException[] failures = new RuntimeException[]{new IllegalStateException("local alert"),
                    new IllegalStateException("companion alert"), new IllegalStateException("request alert")};
            final int failing = mask;
            Runnable[] cancellations = new Runnable[3];
            for (int i = 0; i < cancellations.length; i++) {
                final int alert = i;
                cancellations[i] = () -> { called.add(alert); if ((failing & (1 << alert)) != 0) throw failures[alert]; };
            }
            RuntimeException caught = null;
            try { PrivateStopAttempts.runAll(cancellations); }
            catch (RuntimeException failure) { caught = failure; }
            assertEquals(Arrays.asList(0, 1, 2), called);
            if (mask == 0) assertNull(caught);
            else {
                int first = Integer.numberOfTrailingZeros(mask);
                assertSame(failures[first], caught);
                List<Throwable> later = new ArrayList<>();
                for (int i = first + 1; i < 3; i++) if ((mask & (1 << i)) != 0) later.add(failures[i]);
                assertArrayEquals(later.toArray(new Throwable[0]), caught.getSuppressed());
            }
        }
    }

    @Test public void repeatedPrimaryFailureStillAttemptsAllThreeAlertCancellations() {
        List<Integer> called = new ArrayList<>();
        RuntimeException sameFailure = new IllegalStateException("shared cancellation failure");
        try {
            PrivateStopAttempts.runAll(() -> { called.add(0); throw sameFailure; },
                    () -> { called.add(1); throw sameFailure; },
                    () -> { called.add(2); throw sameFailure; });
            fail("Failure must remain visible");
        } catch (RuntimeException actual) {
            assertSame(sameFailure, actual);
            assertEquals(0, actual.getSuppressed().length);
        }
        assertEquals(Arrays.asList(0, 1, 2), called);
    }

    @Test public void falseLocalResultsDoNotSkipSharingFrameworkOrAlertAttempts() {
        for (int mask = 0; mask < 4; mask++) {
            List<Integer> called = new ArrayList<>();
            final int successful = mask;
            boolean result = PrivateStopAttempts.runWithResults(
                    () -> { called.add(0); return (successful & 1) != 0; },
                    () -> { called.add(1); return (successful & 2) != 0; },
                    () -> called.add(2), () -> called.add(3));
            assertEquals(Arrays.asList(0, 1, 2, 3), called);
            assertEquals(mask == 3, result);
        }
    }

    @Test public void runtimeFailuresRemainVisibleAfterAllAttemptsEvenWithFalseLocalResults() {
        for (int successful = 0; successful < 4; successful++) for (int mask = 1; mask < 16; mask++) {
            List<Integer> called = new ArrayList<>();
            RuntimeException[] failures = new RuntimeException[]{new IllegalStateException("prefs"),
                    new IllegalStateException("sharing"), new IllegalStateException("stop"),
                    new IllegalStateException("notification")};
            final int failing = mask, localResults = successful;
            java.util.function.BooleanSupplier[] local = new java.util.function.BooleanSupplier[2];
            Runnable[] effects = new Runnable[2];
            for (int i = 0; i < 2; i++) {
                final int phase = i;
                local[i] = () -> { called.add(phase); if ((failing & (1 << phase)) != 0) throw failures[phase];
                    return (localResults & (1 << phase)) != 0; };
                final int effect = i + 2;
                effects[i] = () -> { called.add(effect); if ((failing & (1 << effect)) != 0) throw failures[effect]; };
            }
            try { PrivateStopAttempts.runWithResults(local[0], local[1], effects[0], effects[1]);
                fail("A runtime failure must not become a false result"); }
            catch (RuntimeException actual) {
                int first = Integer.numberOfTrailingZeros(mask);
                assertSame(failures[first], actual);
                List<Throwable> later = new ArrayList<>();
                for (int i = first + 1; i < 4; i++) if ((mask & (1 << i)) != 0) later.add(failures[i]);
                assertArrayEquals(later.toArray(new Throwable[0]), actual.getSuppressed());
            }
            assertEquals(Arrays.asList(0, 1, 2, 3), called);
        }
    }

    @Test public void cleanupAttemptRetainsBooleanResultsAndFailuresForEveryCombination() {
        for (int successful = 0; successful < 4; successful++) for (int mask = 0; mask < 4; mask++) {
            List<Integer> called = new ArrayList<>();
            RuntimeException operationFailure = new IllegalStateException("operation or error reporting");
            RuntimeException cleanupFailure = new IllegalStateException("cleanup");
            final int localResults = successful, failing = mask;
            RuntimeException caught = null;
            boolean result = false;
            try {
                result = PrivateStopAttempts.runWithCleanup(
                        () -> { called.add(0); if ((failing & 1) != 0) throw operationFailure;
                            return (localResults & 1) != 0; },
                        () -> { called.add(1); if ((failing & 2) != 0) throw cleanupFailure;
                            return (localResults & 2) != 0; });
            } catch (RuntimeException failure) { caught = failure; }
            assertEquals(Arrays.asList(0, 1), called);
            if (mask == 0) {
                assertNull(caught);
                assertEquals(successful == 3, result);
            } else {
                assertSame((mask & 1) != 0 ? operationFailure : cleanupFailure, caught);
                assertArrayEquals(mask == 3 ? new Throwable[]{cleanupFailure} : new Throwable[0],
                        caught.getSuppressed());
            }
        }
    }

    @Test public void cleanupReusingTheOperationFailureDoesNotCauseSelfSuppression() {
        List<Integer> called = new ArrayList<>();
        RuntimeException sameFailure = new IllegalStateException("shared failure");
        try {
            PrivateStopAttempts.runWithCleanup(() -> { called.add(0); throw sameFailure; },
                    () -> { called.add(1); throw sameFailure; });
            fail("Failure must remain visible");
        } catch (RuntimeException actual) {
            assertSame(sameFailure, actual);
            assertEquals(0, actual.getSuppressed().length);
        }
        assertEquals(Arrays.asList(0, 1), called);
    }

    @Test public void nestedCleanupRetainsLocalResultAndFailureGroups() {
        for (boolean localSaved : new boolean[]{false, true})
            for (boolean reuseFailure : new boolean[]{false, true}) for (int mask = 0; mask < 8; mask++) {
                List<Integer> called = new ArrayList<>();
                RuntimeException localFailure = new IllegalStateException("local");
                RuntimeException sharingFailure = reuseFailure ? localFailure : new IllegalStateException("sharing");
                RuntimeException alertFailure = reuseFailure ? localFailure : new IllegalStateException("alerts");
                final int failing = mask;
                boolean result = false;
                RuntimeException caught = null;
                try {
                    result = PrivateStopAttempts.runWithCleanup(() -> {
                        called.add(0); if ((failing & 1) != 0) throw localFailure;
                        return localSaved;
                    }, () -> {
                        PrivateStopAttempts.runAll(
                                () -> { called.add(1); if ((failing & 2) != 0) throw sharingFailure; },
                                () -> { called.add(2); if ((failing & 4) != 0) throw alertFailure; });
                        return true;
                    });
                } catch (RuntimeException failure) { caught = failure; }
                assertEquals(Arrays.asList(0, 1, 2), called);
                if (mask == 0) { assertNull(caught); assertEquals(localSaved, result); }
                else if (reuseFailure) { assertSame(localFailure, caught); assertEquals(0, caught.getSuppressed().length); }
                else {
                    RuntimeException cleanupFailure = (mask & 2) != 0 ? sharingFailure : alertFailure;
                    assertSame((mask & 1) != 0 ? localFailure : cleanupFailure, caught);
                    assertArrayEquals((mask & 1) != 0 && (mask & 6) != 0
                            ? new Throwable[]{cleanupFailure} : new Throwable[0], localFailure.getSuppressed());
                    assertArrayEquals((mask & 6) == 6 ? new Throwable[]{alertFailure} : new Throwable[0],
                            sharingFailure.getSuppressed());
                    assertEquals(0, alertFailure.getSuppressed().length);
                }
            }
    }

    @Test public void nestedCleanupRetainsBothBooleanResultsAndFailureGroups() {
        for (int successful = 0; successful < 4; successful++)
            for (boolean reuseFailure : new boolean[]{false, true}) for (int mask = 0; mask < 8; mask++) {
                List<Integer> called = new ArrayList<>();
                RuntimeException localFailure = new IllegalStateException("local");
                RuntimeException sharingFailure = reuseFailure ? localFailure : new IllegalStateException("sharing");
                RuntimeException alertFailure = reuseFailure ? localFailure : new IllegalStateException("alerts");
                final int failing = mask, results = successful;
                boolean result = false;
                RuntimeException caught = null;
                try {
                    result = PrivateStopAttempts.runWithCleanup(() -> {
                        called.add(0); if ((failing & 1) != 0) throw localFailure;
                        return (results & 1) != 0;
                    }, () -> PrivateStopAttempts.runWithCleanup(() -> {
                        called.add(1); if ((failing & 2) != 0) throw sharingFailure;
                        return (results & 2) != 0;
                    }, () -> {
                        called.add(2); if ((failing & 4) != 0) throw alertFailure;
                        return true;
                    }));
                } catch (RuntimeException failure) { caught = failure; }
                assertEquals(Arrays.asList(0, 1, 2), called);
                if (mask == 0) { assertNull(caught); assertEquals(successful == 3, result); }
                else if (reuseFailure) { assertSame(localFailure, caught); assertEquals(0, caught.getSuppressed().length); }
                else {
                    RuntimeException cleanupFailure = (mask & 2) != 0 ? sharingFailure : alertFailure;
                    assertSame((mask & 1) != 0 ? localFailure : cleanupFailure, caught);
                    assertArrayEquals((mask & 1) != 0 && (mask & 6) != 0
                            ? new Throwable[]{cleanupFailure} : new Throwable[0], localFailure.getSuppressed());
                    assertArrayEquals((mask & 6) == 6 ? new Throwable[]{alertFailure} : new Throwable[0],
                            sharingFailure.getSuppressed());
                    assertEquals(0, alertFailure.getSuppressed().length);
                }
            }
    }

}
