package id.gempur.app;

/** Exception-safe attempts only; does not serialize consent, confirm OS cleanup or handle process death. */
final class PrivateStopAttempts {
    private PrivateStopAttempts() {}

    static void run(Runnable localOff, Runnable sharingOff, Runnable requestStop, Runnable cancelAlerts) {
        RuntimeException firstFailure = null;
        for (Runnable attempt : new Runnable[]{localOff, sharingOff, requestStop, cancelAlerts}) {
            try { attempt.run(); }
            catch (RuntimeException failure) {
                if (firstFailure == null) firstFailure = failure;
                else if (failure != firstFailure) firstFailure.addSuppressed(failure);
            }
        }
        if (firstFailure != null) throw firstFailure;
    }
}
