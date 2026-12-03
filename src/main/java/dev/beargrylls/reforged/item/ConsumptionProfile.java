package dev.beargrylls.reforged.item;

import java.util.Objects;
import java.util.Optional;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

/**
 * Typed representation of the legacy per-item consumption properties.
 *
 * Values are intentionally data-only: this record does not decide when or
 * how consumption is allowed. Those rules belong to the server-side handler.
 */
public record ConsumptionProfile(
        int healValue,
        float saturationValue,
        Optional<EffectProfile> effect,
        boolean flame,
        String name
) {
    public ConsumptionProfile {
        effect = Objects.requireNonNull(effect, "effect");
        name = Objects.requireNonNull(name, "name");
    }

    /**
     * Modern registry-backed representation of the legacy potion fields.
     * Duration is expressed in game ticks, matching Minecraft's effect API.
     */
    public record EffectProfile(
            Holder<MobEffect> effect,
            int durationTicks,
            float chance
    ) {
        public EffectProfile {
            Objects.requireNonNull(effect, "effect");
        }

        /**
         * Preserves the legacy PacketHandler comparison: random.nextFloat()
         * is compared with {@code <=}, not {@code <}.
         */
        public boolean shouldApply(float randomRoll) {
            return isChanceMet(randomRoll, chance);
        }

        /**
         * Pure legacy probability comparison, separated from registry data so
         * the exact boundary behavior can be tested without game bootstrap.
         */
        public static boolean isChanceMet(float randomRoll, float chance) {
            return randomRoll <= chance;
        }
    }
}
