package dev.beargrylls.reforged.item;

import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsumptionProfileTest {
    @Test
    void preservesLegacyScalarFieldsWithoutApplyingUnverifiedClamps() {
        ConsumptionProfile profile = new ConsumptionProfile(
                3,
                0.6F,
                Optional.empty(),
                true,
                "audit-fixture"
        );

        assertEquals(3, profile.healValue());
        assertEquals(0.6F, profile.saturationValue());
        assertEquals(Optional.empty(), profile.effect());
        assertEquals(true, profile.flame());
        assertEquals("audit-fixture", profile.name());
    }

    @Test
    void requiresAnExplicitOptionalForEffect() {
        assertThrows(NullPointerException.class, () ->
                new ConsumptionProfile(0, 0.0F, null, false, "audit-fixture")
        );
    }

    @Test
    void requiresNonNullDisplayName() {
        assertThrows(NullPointerException.class, () ->
                new ConsumptionProfile(0, 0.0F, Optional.empty(), false, null)
        );
    }

    @Test
    void effectChanceUsesTheLegacyInclusiveComparison() {
        assertTrue(LegacyChance.isMet(0.5F, 0.5F));
        assertTrue(LegacyChance.isMet(0.499F, 0.5F));
        assertFalse(LegacyChance.isMet(0.501F, 0.5F));
    }

    @Test
    void effectChanceOfOneAcceptsEveryPossibleRandomFloat() {
        assertTrue(LegacyChance.isMet(0.0F, 1.0F));
        assertTrue(LegacyChance.isMet(Math.nextDown(1.0F), 1.0F));
    }

    @Test
    void effectChanceOfZeroPreservesTheInclusiveZeroBoundary() {
        assertTrue(LegacyChance.isMet(0.0F, 0.0F));
        assertFalse(LegacyChance.isMet(Math.nextUp(0.0F), 0.0F));
    }
}
