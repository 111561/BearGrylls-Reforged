package dev.beargrylls.reforged.item;

/**
 * Pure helper for the original mod's inclusive random-chance comparison.
 * Kept independent of Minecraft classes so it can be tested in a plain JVM.
 */
public final class LegacyChance {
    private LegacyChance() {
    }

    public static boolean isMet(float randomRoll, float chance) {
        return randomRoll <= chance;
    }
}
