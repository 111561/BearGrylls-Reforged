package dev.beargrylls.reforged.registry;

import dev.beargrylls.reforged.BearGryllsReforged;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(BearGryllsReforged.MOD_ID);

    public static final DeferredItem<Item> ZOMBIE_HAM =
            ITEMS.registerSimpleItem("zombie_ham", new Item.Properties());
    public static final DeferredItem<Item> ZOMBIE_LEATHER =
            ITEMS.registerSimpleItem("zombie_leather", new Item.Properties());
    public static final DeferredItem<Item> SPIDER_LEG =
            ITEMS.registerSimpleItem("spider_leg", new Item.Properties());
    public static final DeferredItem<Item> CREEPER_LEG =
            ITEMS.registerSimpleItem("creeper_leg", new Item.Properties());

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BearGryllsReforged.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BEARGRYLLS_TAB = CREATIVE_TABS.register(
            "main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.beargrylls"))
                    .icon(() -> ZOMBIE_HAM.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ZOMBIE_HAM.get());
                        output.accept(ZOMBIE_LEATHER.get());
                        output.accept(SPIDER_LEG.get());
                        output.accept(CREEPER_LEG.get());
                    })
                    .build()
    );

    private ModItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
    }
}
