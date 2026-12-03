package dev.beargrylls.reforged.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EatInputStateTest {
    @Test
    void countsConsecutiveHeldTicks() {
        EatInputState state = new EatInputState();

        assertEquals(1, state.tick(true, 0));
        assertEquals(2, state.tick(true, 0));
        assertEquals(3, state.tick(true, 0));
    }

    @Test
    void changingSelectedSlotStartsANewHoldCount() {
        EatInputState state = new EatInputState();

        assertEquals(1, state.tick(true, 2));
        assertEquals(2, state.tick(true, 2));
        assertEquals(1, state.tick(true, 3));
        assertEquals(2, state.tick(true, 3));
    }

    @Test
    void releasingKeyClearsHoldCountButKeepsSelectedSlot() {
        EatInputState state = new EatInputState();

        assertEquals(1, state.tick(true, 4));
        assertEquals(2, state.tick(true, 4));
        assertEquals(0, state.tick(false, 4));
        assertEquals(4, state.selectedSlot());
        assertEquals(1, state.tick(true, 4));
    }

    @Test
    void resetClearsSlotAndCounter() {
        EatInputState state = new EatInputState();

        state.tick(true, 5);
        state.tick(true, 5);
        state.reset();

        assertEquals(-1, state.selectedSlot());
        assertEquals(0, state.heldTicks());
        assertEquals(1, state.tick(true, 5));
    }
}
