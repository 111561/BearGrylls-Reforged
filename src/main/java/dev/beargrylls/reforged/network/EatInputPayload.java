package dev.beargrylls.reforged.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client intent indicating whether the configurable Eat key is currently held.
 *
 * <p>This payload carries input state only. It never carries an item, effect,
 * healing value, inventory slot, or completion claim; those must be derived
 * and validated by the logical server.</p>
 */
public record EatInputPayload(boolean keyDown) implements CustomPacketPayload {
    public static final Type<EatInputPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("beargrylls", "eat_input")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, EatInputPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,
                    EatInputPayload::keyDown,
                    EatInputPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
