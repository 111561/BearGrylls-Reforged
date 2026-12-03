package dev.beargrylls.reforged.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.beargrylls.reforged.BearGryllsReforged;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Client-only registration for the original Eat action.
 *
 * <p>This only registers the configurable key binding. Hold timing, repeat
 * behavior, and the actual consume request remain unimplemented until the
 * legacy input handler has been fully verified.</p>
 */
@EventBusSubscriber(
        modid = BearGryllsReforged.MOD_ID,
        bus = EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class ModKeyMappings {
    public static final KeyMapping EAT = new KeyMapping(
            "key.beargrylls.eat",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.beargrylls"
    );

    private ModKeyMappings() {}

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(EAT);
    }
}
