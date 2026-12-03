package dev.beargrylls.reforged.event;

/**
 * Pure controller for a held Eat key and its repeated 65-tick sessions.
 *
 * <p>It is independent of Minecraft so held-key continuation and cancellation
 * can be tested without launching a game.</p>
 */
public final class ConsumptionSessionController {
    private boolean keyHeld;
    private ConsumptionSessionState session;

    public void setKeyHeld(
            boolean keyHeld,
            int selectedSlot,
            Object stackIdentity,
            int stackCount,
            boolean eligible
    ) {
        this.keyHeld = keyHeld;
        if (!keyHeld) {
            if (session != null) {
                session.cancel();
                session = null;
            }
            return;
        }
        startIfPossible(selectedSlot, stackIdentity, stackCount, eligible);
    }

    /**
     * Advances the active cycle. A cancelled cycle may restart immediately
     * from the newly validated stack. A completed cycle deliberately remains
     * inactive until the next server tick, allowing the caller to apply the
     * completed consumption before a subsequent session snapshots inventory.
     */
    public ConsumptionSessionState.TickResult tick(
            int selectedSlot,
            Object stackIdentity,
            int stackCount,
            boolean eligible
    ) {
        if (!keyHeld) {
            return ConsumptionSessionState.TickResult.INACTIVE;
        }

        if (session == null) {
            startIfPossible(selectedSlot, stackIdentity, stackCount, eligible);
            return session == null
                    ? ConsumptionSessionState.TickResult.INACTIVE
                    : ConsumptionSessionState.TickResult.WAITING;
        }

        ConsumptionSessionState.TickResult result =
                session.tick(selectedSlot, stackIdentity, stackCount, eligible);

        if (result == ConsumptionSessionState.TickResult.CANCELLED) {
            session = null;
            startIfPossible(selectedSlot, stackIdentity, stackCount, eligible);
        } else if (result == ConsumptionSessionState.TickResult.COMPLETED) {
            session = null;
        }
        return result;
    }

    private void startIfPossible(
            int selectedSlot,
            Object stackIdentity,
            int stackCount,
            boolean eligible
    ) {
        if (!keyHeld || session != null || !eligible) {
            return;
        }

        ConsumptionSessionState candidate = new ConsumptionSessionState();
        if (candidate.start(selectedSlot, stackIdentity, stackCount)) {
            session = candidate;
        }
    }

    public boolean isKeyHeld() {
        return keyHeld;
    }

    public boolean isActive() {
        return session != null && session.isActive();
    }

    public int elapsedTicks() {
        return session == null ? 0 : session.elapsedTicks();
    }

    public void reset() {
        keyHeld = false;
        if (session != null) {
            session.cancel();
            session = null;
        }
    }
}
