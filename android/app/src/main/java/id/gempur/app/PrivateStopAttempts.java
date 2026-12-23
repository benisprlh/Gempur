package id.gempur.app;

/** Exception-safe attempts only; does not serialize consent, confirm OS cleanup or handle process death. */
final class PrivateStopAttempts {
    private PrivateStopAttempts() {}

    interface CheckedOperation { void run() throws Exception; }

    /** Attempts cleanup after a checked or runtime operation failure without replacing that failure. */
    static boolean runCheckedWithCleanup(CheckedOperation operation,
            java.util.function.BooleanSupplier cleanup) throws Exception {
        Exception operationFailure = null;
        try { operation.run(); }
        catch (Exception failure) { operationFailure = failure; }
        boolean cleanupConfirmed = false;
        try { cleanupConfirmed = cleanup.getAsBoolean(); }
        catch (RuntimeException failure) {
            if (operationFailure == null) throw failure;
            if (failure != operationFailure) operationFailure.addSuppressed(failure);
        }
        if (operationFailure != null) throw operationFailure;
        return cleanupConfirmed;
    }

    static void run(Runnable localOff, Runnable sharingOff, Runnable requestStop, Runnable cancelAlerts) {
        runAll(localOff, sharingOff, requestStop, cancelAlerts);
    }

    /** False local results must not short-circuit the remaining shutdown attempts. */
    static boolean runWithResults(java.util.function.BooleanSupplier localOff,
            java.util.function.BooleanSupplier sharingOff, Runnable requestStop, Runnable cancelAlerts) {
        final boolean[] saved = {false, false};
        run(() -> saved[0] = localOff.getAsBoolean(), () -> saved[1] = sharingOff.getAsBoolean(),
                requestStop, cancelAlerts);
        return saved[0] && saved[1];
    }

    /** A failed operation or its error reporting must not skip the cleanup attempt. */
    static boolean runWithCleanup(java.util.function.BooleanSupplier operation,
            java.util.function.BooleanSupplier cleanup) {
        final boolean[] confirmed = {false, false};
        runAll(() -> confirmed[0] = operation.getAsBoolean(), () -> confirmed[1] = cleanup.getAsBoolean());
        return confirmed[0] && confirmed[1];
    }

    /** Attempts an ordered group, retaining its first runtime failure until the remaining attempts finish. */
    static void runAll(Runnable... attempts) {
        RuntimeException firstFailure = null;
        for (Runnable attempt : attempts) {
            try { attempt.run(); }
            catch (RuntimeException failure) {
                if (firstFailure == null) firstFailure = failure;
                else if (failure != firstFailure) firstFailure.addSuppressed(failure);
            }
        }
        if (firstFailure != null) throw firstFailure;
    }
}
