package id.gempur.app;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class PrivateStopAttemptsTest {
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
}
