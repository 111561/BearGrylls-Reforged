package dev.beargrylls.reforged.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConsumptionSessionControllerTest {
    @Test
    void startsOnlyFromAnEligibleServerObservedStack() {
        ConsumptionSessionController controller = new ConsumptionSessionController();

        controller.setKeyHeld(true, 0, null, 0, false);
        assertTrue(controller.isKeyHeld());
        assertFalse(controller.isActive());

        Object stack = new Object();
        controller.setKeyHeld(true, 0, stack, 1, true);
        assertTrue(controller.isActive());
        assertEquals(0, controller.elapsedTicks());
    }

    @Test
    void heldKeyBeginsAnotherCycleOnTheTickAfterCompletion() {
        ConsumptionSessionController controller = new ConsumptionSessionController();
        Object stack = new Object();
        controller.setKeyHeld(true, 1, stack, 3, true);

        for (int tick = 1; tick < ConsumptionSessionState.LEGACY_COMPLETION_TICKS; tick++) {
            assertEquals(ConsumptionSessionState.TickResult.WAITING,
                    controller.tick(1, stack, 3, true));
        }

        assertEquals(ConsumptionSessionState.TickResult.COMPLETED,
                controller.tick(1, stack, 3, true));
        assertTrue(controller.isKeyHeld());
        assertFalse(controller.isActive());
        assertEquals(0, controller.elapsedTicks());

        assertEquals(ConsumptionSessionState.TickResult.WAITING,
                controller.tick(1, stack, 3, true));
        assertTrue(controller.isActive());
        assertEquals(0, controller.elapsedTicks());

        for (int tick = 1; tick < ConsumptionSessionState.LEGACY_COMPLETION_TICKS; tick++) {
            assertEquals(ConsumptionSessionState.TickResult.WAITING,
                    controller.tick(1, stack, 3, true));
        }
        assertEquals(ConsumptionSessionState.TickResult.COMPLETED,
                controller.tick(1, stack, 3, true));
        assertFalse(controller.isActive());
    }

    @Test
    void nextCycleSnapshotsTheDecrementedStackCount() {
        ConsumptionSessionController controller = new ConsumptionSessionController();
        Object stack = new Object();
        controller.setKeyHeld(true, 0, stack, 2, true);

        for (int tick = 0; tick < ConsumptionSessionState.LEGACY_COMPLETION_TICKS; tick++) {
            controller.tick(0, stack, 2, true);
        }

        // Simulate the server consuming one item after COMPLETED is returned.
        assertFalse(controller.isActive());
        assertEquals(ConsumptionSessionState.TickResult.WAITING,
                controller.tick(0, stack, 1, true));
        assertTrue(controller.isActive());
        assertEquals(0, controller.elapsedTicks());
    }

    @Test
    void heldKeyWaitsForANewStackAfterThePreviousStackIsConsumed() {
        ConsumptionSessionController controller = new ConsumptionSessionController();
        Object lastItem = new Object();
        controller.setKeyHeld(true, 0, lastItem, 1, true);

        for (int tick = 0; tick < ConsumptionSessionState.LEGACY_COMPLETION_TICKS; tick++) {
            controller.tick(0, lastItem, 1, true);
        }

        // The last item is consumed; the selected slot is now empty.
        assertEquals(ConsumptionSessionState.TickResult.INACTIVE,
                controller.tick(0, null, 0, false));
        assertTrue(controller.isKeyHeld());
        assertFalse(controller.isActive());

        Object replacement = new Object();
        assertEquals(ConsumptionSessionState.TickResult.WAITING,
                controller.tick(0, replacement, 1, true));
        assertTrue(controller.isActive());
        assertEquals(0, controller.elapsedTicks());
    }

    @Test
    void releaseCancelsAndPreventsFurtherCycles() {
        ConsumptionSessionController controller = new ConsumptionSessionController();
        Object stack = new Object();
        controller.setKeyHeld(true, 0, stack, 1, true);
        controller.tick(0, stack, 1, true);

        controller.setKeyHeld(false, 0, stack, 1, false);
        assertFalse(controller.isKeyHeld());
        assertFalse(controller.isActive());
        assertEquals(ConsumptionSessionState.TickResult.INACTIVE,
                controller.tick(0, stack, 1, true));
    }

    @Test
    void changedSlotCancelsOldCycleAndStartsWithNewStackWhileHeld() {
        ConsumptionSessionController controller = new ConsumptionSessionController();
        Object first = new Object();
        Object second = new Object();
        controller.setKeyHeld(true, 0, first, 2, true);
        controller.tick(0, first, 2, true);

        assertEquals(ConsumptionSessionState.TickResult.CANCELLED,
                controller.tick(1, second, 2, true));
        assertTrue(controller.isKeyHeld());
        assertTrue(controller.isActive());
        assertEquals(0, controller.elapsedTicks());
    }

    @Test
    void repeatedDownSignalDoesNotResetAnActiveCycle() {
        ConsumptionSessionController controller = new ConsumptionSessionController();
        Object stack = new Object();
        controller.setKeyHeld(true, 2, stack, 2, true);
        controller.tick(2, stack, 2, true);

        controller.setKeyHeld(true, 2, stack, 2, true);
        assertEquals(1, controller.elapsedTicks());
    }
}
