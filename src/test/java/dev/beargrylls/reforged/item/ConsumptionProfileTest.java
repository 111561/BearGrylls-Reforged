package dev.beargrylls.reforged.item;

import org.junit.jupiter.api.Test;

import java.util.Optional;\n\nimport net.minecraft.core.Holder;\nimport net.minecraft.world.effect.MobEffect;\nimport net.minecraft.core.registries.BuiltInRegistries;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;\nimport static org.junit.jupiter.api.Assertions.assertTrue;\nimport static org.junit.jupiter.api.Assertions.assertFalse;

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
        ConsumptionProfile.EffectProfile profile =
                new ConsumptionProfile.EffectProfile(Holder.direct(BuiltInRegistries.MOB_EFFECT.get(BuiltInRegistries.MOB_EFFECT.getKey(BuiltInRegistries.MOB_EFFECT.iterator().next()))), 200, 0.5F);

        assertTrue(profile.shouldApply(0.5F));
        assertTrue(profile.shouldApply(0.499F));
        assertFalse(profile.shouldApply(0.501F));
    }

    @Test
    void effectChanceOfOneAcceptsEveryPossibleRandomFloat() {
        ConsumptionProfile.EffectProfile profile =
                new ConsumptionProfile.EffectProfile(nullSafeHolder(), 200, 1.0F);

        assertTrue(profile.shouldApply(0.0F));
        assertTrue(profile.shouldApply(Math.nextDown(1.0F)));
    }

    @Test
    void effectChanceOfZeroPreservesTheInclusiveZeroBoundary() {
        ConsumptionProfile.EffectProfile profile =
                new ConsumptionProfile.EffectProfile(nullSafeHolder(), 200, 0.0F);

        assertTrue(profile.shouldApply(0.0F));
        assertFalse(profile.shouldApply(Math.nextUp(0.0F)));
    }

    @Test
    void effectProfileRequiresARegistryHolder() {
        assertThrows(NullPointerException.class, () ->
                new ConsumptionProfile.EffectProfile(null, 0, 0.0F)
        );
    }
}
