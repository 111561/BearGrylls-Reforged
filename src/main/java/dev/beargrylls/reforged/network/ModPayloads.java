package dev.beargrylls.reforged.network;

import dev.beargrylls.reforged.BearGryllsReforged;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers the play-phase payloads used by BearGrylls Reforged.
 */
@EventBusSubscriber(
        modid = BearGryllsReforged.MOD_ID,
        bus = EventBusSubscriber.Bus.MOD
)
public final class ModPayloads {
    private ModPayloads() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                EatInputPayload.TYPE,
                EatInputPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        BearGryllsReforged.LOGGER.debug(
                                "Received Eat input state {} from {}",
                                payload.keyDown(),
                                context.player().getUUID()
                        )
                )
        );
    }
}
