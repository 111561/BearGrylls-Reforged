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
        assertTrue(ConsumptionProfile.EffectProfile.isChanceMet(0.5F, 0.5F));
        assertTrue(ConsumptionProfile.EffectProfile.isChanceMet(0.499F, 0.5F));
        assertFalse(ConsumptionProfile.EffectProfile.isChanceMet(0.501F, 0.5F));
    }

    @Test
    void effectChanceOfOneAcceptsEveryPossibleRandomFloat() {
        assertTrue(ConsumptionProfile.EffectProfile.isChanceMet(0.0F, 1.0F));
        assertTrue(ConsumptionProfile.EffectProfile.isChanceMet(Math.nextDown(1.0F), 1.0F));
    }

    @Test
    void effectChanceOfZeroPreservesTheInclusiveZeroBoundary() {
        assertTrue(ConsumptionProfile.EffectProfile.isChanceMet(0.0F, 0.0F));
        assertFalse(ConsumptionProfile.EffectProfile.isChanceMet(Math.nextUp(0.0F), 0.0F));
    }
}
