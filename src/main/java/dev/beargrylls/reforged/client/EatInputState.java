package dev.beargrylls.reforged.client;

/**
 * Tracks the local held-input counter for the Eat action.
 *
 * <p>The legacy handler is known to count held input and reset its state when
 * the selected hotbar slot changes. The exact trigger threshold and packet
 * timing are intentionally not implemented here until the remaining legacy
 * bytecode has been checked.</p>
 *
 * <p>Releasing the key clears the current hold counter as the provisional
 * lifecycle rule for this state holder; this must be compared with the legacy
 * handler before it is treated as a fidelity guarantee.</p>
 */
public final class EatInputState {
    private int selectedSlot = -1;
    private int heldTicks;

    /**
     * Advances the state by one client tick.
     *
     * @param keyDown whether the configurable Eat mapping is currently held
     * @param currentSelectedSlot the player's selected hotbar slot
     * @return the number of consecutive sampled ticks for which the key has
     *         been held in the current slot
     */
    public int tick(boolean keyDown, int currentSelectedSlot) {
        if (currentSelectedSlot != selectedSlot) {
            selectedSlot = currentSelectedSlot;
            heldTicks = 0;
        }

        if (!keyDown) {
            heldTicks = 0;
            return heldTicks;
        }

        if (heldTicks < Integer.MAX_VALUE) {
            heldTicks++;
        }
        return heldTicks;
    }

    /**
     * Clears transient input state, for example when the local player changes.
     */
    public void reset() {
        selectedSlot = -1;
        heldTicks = 0;
    }

    public int heldTicks() {
        return heldTicks;
    }

    public int selectedSlot() {
        return selectedSlot;
    }
}
