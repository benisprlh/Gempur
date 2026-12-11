package id.gempur.app;

/** Exception-safe attempts only; does not serialize consent, confirm OS cleanup or handle process death. */
final class PrivateStopAttempts {
    private PrivateStopAttempts() {}

    static void run(Runnable localOff, Runnable sharingOff, Runnable requestStop, Runnable cancelAlerts) {
        runAll(localOff, sharingOff, requestStop, cancelAlerts);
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
