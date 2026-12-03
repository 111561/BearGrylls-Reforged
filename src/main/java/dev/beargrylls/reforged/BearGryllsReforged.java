package dev.beargrylls.reforged;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import dev.beargrylls.reforged.registry.ModItems;
import org.slf4j.Logger;

@Mod(BearGryllsReforged.MOD_ID)
public final class BearGryllsReforged {
    public static final String MOD_ID = "beargrylls";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BearGryllsReforged(IEventBus modEventBus, ModContainer modContainer) {
        ModItems.register(modEventBus);
        LOGGER.info("BearGrylls Reforged is initializing.");
    }
}
