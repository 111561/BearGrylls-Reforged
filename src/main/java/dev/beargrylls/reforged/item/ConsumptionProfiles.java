package dev.beargrylls.reforged.item;

import java.util.Map;
import java.util.Optional;

import net.minecraft.world.item.Item;

/**
 * Authoritative lookup for legacy-derived consumption profiles.
 *
 * <p>The table is intentionally empty until every legacy item/block mapping
 * and its associated values have been extracted and verified. Do not add
 * guessed defaults here.</p>
 */
public final class ConsumptionProfiles {
    private static final Map<Item, ConsumptionProfile> PROFILES = Map.of();

    private ConsumptionProfiles() {}

    /**
     * Returns the verified profile for an item, if the legacy audit has
     * established one.
     */
    public static Optional<ConsumptionProfile> find(Item item) {
        return Optional.ofNullable(PROFILES.get(item));
    }

    /**
     * Exposes the immutable verified profile table for inspection and tests.
     */
    public static Map<Item, ConsumptionProfile> all() {
        return PROFILES;
    }
}
