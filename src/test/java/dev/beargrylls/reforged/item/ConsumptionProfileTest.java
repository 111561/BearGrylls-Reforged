package dev.beargrylls.reforged.item;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsumptionProfileTest {
    private static Holder<MobEffect> effectFixture() {
        // A direct holder avoids bootstrapping the global game registries in a unit test.
        MobEffect effect = new MobEffect(MobEffectCategory.BENEFICIAL, 0x55AA55) {};
        return Holder.direct(effect);
    }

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
                new ConsumptionProfile.EffectProfile(effectFixture(), 200, 0.5F);

        assertTrue(profile.shouldApply(0.5F));
        assertTrue(profile.shouldApply(0.499F));
        assertFalse(profile.shouldApply(0.501F));
    }

    @Test
    void effectChanceOfOneAcceptsEveryPossibleRandomFloat() {
        ConsumptionProfile.EffectProfile profile =
                new ConsumptionProfile.EffectProfile(effectFixture(), 200, 1.0F);

        assertTrue(profile.shouldApply(0.0F));
        assertTrue(profile.shouldApply(Math.nextDown(1.0F)));
    }

    @Test
    void effectChanceOfZeroPreservesTheInclusiveZeroBoundary() {
        ConsumptionProfile.EffectProfile profile =
                new ConsumptionProfile.EffectProfile(effectFixture(), 200, 0.0F);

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
