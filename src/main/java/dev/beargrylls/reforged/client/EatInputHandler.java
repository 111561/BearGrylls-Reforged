package dev.beargrylls.reforged.client;

import dev.beargrylls.reforged.BearGryllsReforged;
import dev.beargrylls.reforged.network.EatInputPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Samples the configurable Eat mapping and sends only input-state transitions.
 */
@EventBusSubscriber(
        modid = BearGryllsReforged.MOD_ID,
        bus = EventBusSubscriber.Bus.GAME,
        value = Dist.CLIENT
)
public final class EatInputHandler {
    private static final EatInputState STATE = new EatInputState();
    private static LocalPlayer lastPlayer;
    private static boolean lastSentDown;

    private EatInputHandler() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null) {
            STATE.reset();
            lastPlayer = null;
            sendIfChanged(minecraft, false);
            return;
        }

        if (player != lastPlayer) {
            STATE.reset();
            lastPlayer = player;
            sendIfChanged(minecraft, false);
        }

        boolean keyDown = minecraft.screen == null && ModKeyMappings.EAT.isDown();
        STATE.tick(keyDown, player.getInventory().selected);
        sendIfChanged(minecraft, keyDown);
    }

    private static void sendIfChanged(Minecraft minecraft, boolean keyDown) {
        if (keyDown == lastSentDown || minecraft.getConnection() == null) {
            return;
        }

        PacketDistributor.sendToServer(new EatInputPayload(keyDown));
        lastSentDown = keyDown;
    }
}
