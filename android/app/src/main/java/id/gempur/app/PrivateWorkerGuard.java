package id.gempur.app;

import java.util.function.BooleanSupplier;

/** Entry/recheck guard only; does not make framework effects or request dispatch atomic with teardown. */
final class PrivateWorkerGuard {
    private PrivateWorkerGuard() {}

    static boolean mayContinue(BooleanSupplier instanceAlive, BooleanSupplier running,
            BooleanSupplier notificationsVisible, Runnable permissionLost) {
        if (!instanceAlive.getAsBoolean() || !running.getAsBoolean()) return false;
        boolean visible = notificationsVisible.getAsBoolean();
        // Permission inspection can overlap teardown and another service setting global RUNNING=true.
        if (!instanceAlive.getAsBoolean() || !running.getAsBoolean()) return false;
        if (!visible) { permissionLost.run(); return false; }
        return true;
    }
}
