package dev.beargrylls.reforged.client;

import dev.beargrylls.reforged.BearGryllsReforged;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Samples the configurable Eat mapping once per client game tick.
 *
 * <p>This class deliberately does not send packets or perform gameplay.
 * Trigger timing and packet semantics must first be recovered from the
 * original 1.6.2 handler.</p>
 */
@EventBusSubscriber(
        modid = BearGryllsReforged.MOD_ID,
        bus = EventBusSubscriber.Bus.GAME,
        value = Dist.CLIENT
)
public final class EatInputHandler {
    private static final EatInputState STATE = new EatInputState();
    private static LocalPlayer lastPlayer;

    private EatInputHandler() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null) {
            STATE.reset();
            lastPlayer = null;
            return;
        }

        if (player != lastPlayer) {
            STATE.reset();
            lastPlayer = player;
        }

        STATE.tick(
                ModKeyMappings.EAT.isDown(),
                player.getInventory().getSelectedSlot()
        );
    }
}
