package dev.beargrylls.reforged.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConsumptionSessionStateTest {
    @Test
    void requiresAValidServerObservedStackToStart() {
        ConsumptionSessionState state = new ConsumptionSessionState();

        assertFalse(state.start(-1, new Object(), 1));
        assertFalse(state.start(0, null, 1));
        assertFalse(state.start(0, new Object(), 0));
        assertFalse(state.isActive());
    }

    @Test
    void duplicateStartDoesNotResetOrAccelerateSession() {
        ConsumptionSessionState state = new ConsumptionSessionState();
        Object stack = new Object();

        assertTrue(state.start(2, stack, 4));
        assertEquals(ConsumptionSessionState.TickResult.WAITING,
                state.tick(2, stack, 4, true));
        assertFalse(state.start(2, stack, 4));
        assertEquals(1, state.elapsedTicks());
    }

    @Test
    void completesOnTheSixtyFifthValidatedServerTick() {
        ConsumptionSessionState state = new ConsumptionSessionState();
        Object stack = new Object();
        assertTrue(state.start(1, stack, 2));

        for (int tick = 1; tick < ConsumptionSessionState.LEGACY_COMPLETION_TICKS; tick++) {
            assertEquals(ConsumptionSessionState.TickResult.WAITING,
                    state.tick(1, stack, 2, true));
        }

        assertEquals(ConsumptionSessionState.TickResult.COMPLETED,
                state.tick(1, stack, 2, true));
        assertFalse(state.isActive());
        assertEquals(ConsumptionSessionState.TickResult.INACTIVE,
                state.tick(1, stack, 2, true));
    }

    @Test
    void cancelsWhenSelectedSlotChanges() {
        ConsumptionSessionState state = new ConsumptionSessionState();
        Object stack = new Object();
        state.start(1, stack, 2);

        assertEquals(ConsumptionSessionState.TickResult.CANCELLED,
                state.tick(2, stack, 2, true));
        assertFalse(state.isActive());
    }

    @Test
    void cancelsWhenStackIdentityOrCountChanges() {
        ConsumptionSessionState state = new ConsumptionSessionState();
        Object stack = new Object();
        state.start(1, stack, 2);

        assertEquals(ConsumptionSessionState.TickResult.CANCELLED,
                state.tick(1, new Object(), 2, true));

        assertTrue(state.start(1, stack, 2));
        assertEquals(ConsumptionSessionState.TickResult.CANCELLED,
                state.tick(1, stack, 1, true));
    }

    @Test
    void cancelsWhenPlayerIsNoLongerEligible() {
        ConsumptionSessionState state = new ConsumptionSessionState();
        Object stack = new Object();
        state.start(1, stack, 2);

        assertEquals(ConsumptionSessionState.TickResult.CANCELLED,
                state.tick(1, stack, 2, false));
    }

    @Test
    void releaseCancelsAndClearsSession() {
        ConsumptionSessionState state = new ConsumptionSessionState();
        Object stack = new Object();
        state.start(1, stack, 2);
        state.tick(1, stack, 2, true);

        assertTrue(state.cancel());
        assertFalse(state.cancel());
        assertFalse(state.isActive());
        assertEquals(0, state.elapsedTicks());
    }
}
