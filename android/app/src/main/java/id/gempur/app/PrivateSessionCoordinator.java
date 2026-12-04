package id.gempur.app;

/** Process-local consent/teardown gate. No network or framework work runs in this class. */
final class PrivateSessionCoordinator {
    static final PrivateSessionCoordinator INSTANCE = new PrivateSessionCoordinator();
    final Object lock = new Object();
    private long generation;
    private Object stopOwner;
    private Object effectOwner;
    private boolean effectsFinished, teardownFinished;

    interface CheckedAction { boolean run() throws Exception; }
    interface BoundContext { boolean run(CheckedAction action) throws Exception; }

    /** The bounded completion must only mutate local retry/status, never framework or network state. */
    boolean completeIfCurrent(long expectedGeneration, java.util.function.BooleanSupplier serviceCurrent,
            BoundContext context, Runnable completion) throws Exception {
        if (completion == null) return false;
        return completeCheckedIfCurrent(expectedGeneration, serviceCurrent, context, () -> {
            completion.run(); return true;
        });
    }

    /** Checked local storage callbacks propagate failures; false means no successful completion. */
    boolean completeCheckedIfCurrent(long expectedGeneration, java.util.function.BooleanSupplier serviceCurrent,
            BoundContext context, CheckedAction completion) throws Exception {
        synchronized (lock) {
            if (serviceCurrent == null || context == null || completion == null
                    || !canStop(expectedGeneration) || !serviceCurrent.getAsBoolean()) return false;
            return context.run(() -> {
                if (!canStop(expectedGeneration) || !serviceCurrent.getAsBoolean()) return false;
                return completion.run();
            });
        }
    }

    /** Matching local mutation, followed by fenced cleanup outside all context locks. */
    boolean completeWithEffectsIfCurrent(long expectedGeneration, java.util.function.BooleanSupplier serviceCurrent,
            BoundContext context, CheckedAction mutation, Runnable published, Runnable effects) throws Exception {
        if (serviceCurrent == null || context == null || mutation == null || published == null || effects == null) return false;
        Object owner = new Object();
        final boolean[] committed = {false};
        try {
            synchronized (lock) {
                if (!canStop(expectedGeneration) || !serviceCurrent.getAsBoolean()) return false;
                return context.run(() -> {
                    if (!canStop(expectedGeneration) || !serviceCurrent.getAsBoolean() || !mutation.run()) return false;
                    // Mutation returned only after its durable write. Install before status can throw.
                    effectOwner = owner; generation++; committed[0] = true;
                    published.run();
                    return true;
                });
            }
        } finally {
            if (committed[0]) {
                try { effects.run(); }
                finally { synchronized (lock) { if (effectOwner == owner) effectOwner = null; } }
            }
        }
    }

    /** Only inside an already-bound mutation: invalidate old work even when local-off preferences fail. */
    boolean writeOrInvalidateOnFailure(CheckedAction write, Runnable localOff) throws Exception {
        synchronized (lock) {
            try { return write.run(); }
            catch (Exception failure) {
                try { localOff.run(); }
                catch (RuntimeException preferenceFailure) { if (preferenceFailure != failure) failure.addSuppressed(preferenceFailure); }
                finally { generation++; }
                throw failure;
            }
        }
    }

    /** Called only as deferred effects: a failed first cleanup must not skip the second attempt. */
    static void cleanupAttempts(Runnable first, Runnable second) {
        try { first.run(); }
        finally { second.run(); }
    }

    long generation() { synchronized (lock) { return generation; } }
    void requireActivationAllowed() {
        synchronized (lock) {
            if (stopOwner != null) throw new IllegalStateException("Layanan privat sedang dihentikan. Coba aktifkan kembali setelah proses berhenti.");
            if (effectOwner != null) throw new IllegalStateException("Izin berbagi sedang dihentikan. Coba lagi setelah pembersihan selesai.");
        }
    }
    void activationCommitted() {
        synchronized (lock) { requireActivationAllowed(); generation++; }
    }
    boolean canStop(long expectedGeneration) {
        synchronized (lock) { return stopOwner == null && effectOwner == null && expectedGeneration >= 0 && generation == expectedGeneration; }
    }
    boolean beginStop(Object owner, long expectedGeneration) {
        synchronized (lock) {
            if (owner == null || !canStop(expectedGeneration)) return false;
            stopOwner = owner; effectsFinished = false; teardownFinished = false;
            return true;
        }
    }
    void effectsFinished(Object owner) {
        synchronized (lock) { if (stopOwner == owner && owner != null) { effectsFinished = true; releaseIfFinished(); } }
    }
    void teardownFinished(Object owner) {
        synchronized (lock) { if (stopOwner == owner && owner != null) { teardownFinished = true; releaseIfFinished(); } }
    }
    private void releaseIfFinished() {
        if (effectsFinished && teardownFinished) { stopOwner = null; generation++; }
    }
}
