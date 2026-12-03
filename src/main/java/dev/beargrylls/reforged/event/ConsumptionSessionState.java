package dev.beargrylls.reforged.event;

/**
 * Pure server-side lifecycle state for one custom Eat interaction.
 *
 * <p>This class deliberately has no Minecraft dependencies so its transition
 * rules can be tested independently. The caller must supply the actual
 * server-side selected slot, stack identity/count, and current eligibility.</p>
 */
public final class ConsumptionSessionState {
    public static final int LEGACY_COMPLETION_TICKS = 65;

    public enum TickResult {
        INACTIVE,
        WAITING,
        CANCELLED,
        COMPLETED
    }

    private boolean active;
    private int selectedSlot = -1;
    private Object stackIdentity;
    private int initialCount;
    private int elapsedTicks;

    /**
     * Starts a session from a server-observed inventory snapshot.
     *
     * @return true only when a new session was started; duplicate starts do
     *         not restart or accelerate an existing session
     */
    public boolean start(int slot, Object stackIdentity, int stackCount) {
        if (active || slot < 0 || stackIdentity == null || stackCount <= 0) {
            return false;
        }

        this.active = true;
        this.selectedSlot = slot;
        this.stackIdentity = stackIdentity;
        this.initialCount = stackCount;
        this.elapsedTicks = 0;
        return true;
    }

    /**
     * Advances an active session by one logical-server tick after validating
     * the current server-observed inventory snapshot and eligibility.
     */
    public TickResult tick(
            int currentSlot,
            Object currentStackIdentity,
            int currentStackCount,
            boolean eligible
    ) {
        if (!active) {
            return TickResult.INACTIVE;
        }

        if (!eligible
                || currentSlot != selectedSlot
                || currentStackIdentity != stackIdentity
                || currentStackCount != initialCount) {
            reset();
            return TickResult.CANCELLED;
        }

        elapsedTicks++;
        if (elapsedTicks >= LEGACY_COMPLETION_TICKS) {
            reset();
            return TickResult.COMPLETED;
        }
        return TickResult.WAITING;
    }

    /** Cancels an active session, for example when the key is released. */
    public boolean cancel() {
        boolean wasActive = active;
        reset();
        return wasActive;
    }

    private void reset() {
        active = false;
        selectedSlot = -1;
        stackIdentity = null;
        initialCount = 0;
        elapsedTicks = 0;
    }

    public boolean isActive() {
        return active;
    }

    public int elapsedTicks() {
        return elapsedTicks;
    }

    public int selectedSlot() {
        return selectedSlot;
    }
}
