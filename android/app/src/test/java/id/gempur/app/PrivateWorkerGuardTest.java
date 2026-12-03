package id.gempur.app;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class PrivateWorkerGuardTest {
    @Test public void destroyedWorkerCannotInspectPermissionsOrStopReplacement() {
        Runnable forbidden = () -> fail("Obsolete worker must not stop a replacement");
        assertFalse(PrivateWorkerGuard.mayContinue(() -> false, () -> true,
                () -> { fail("Obsolete worker must not query notification channels"); return false; }, forbidden));
        assertFalse(PrivateWorkerGuard.mayContinue(() -> true, () -> false,
                () -> { fail("Stopped worker must not query notification channels"); return false; }, forbidden));
    }

    @Test public void teardownDuringPermissionInspectionRejectsEvenWhenReplacementRuns() {
        for (boolean visible : new boolean[]{true, false}) {
            AtomicBoolean alive = new AtomicBoolean(true);
            assertFalse(PrivateWorkerGuard.mayContinue(alive::get, () -> true,
                    () -> { alive.set(false); return visible; },
                    () -> fail("Permission result from destroyed instance cannot stop replacement")));
        }
    }

    @Test public void currentWorkerContinuesOnlyWithVisiblePermissionAndOtherwiseRequestsStop() {
        AtomicInteger stopped = new AtomicInteger();
        assertTrue(PrivateWorkerGuard.mayContinue(() -> true, () -> true, () -> true, stopped::incrementAndGet));
        assertEquals(0, stopped.get());
        assertFalse(PrivateWorkerGuard.mayContinue(() -> true, () -> true, () -> false, stopped::incrementAndGet));
        assertEquals(1, stopped.get());
    }
}
