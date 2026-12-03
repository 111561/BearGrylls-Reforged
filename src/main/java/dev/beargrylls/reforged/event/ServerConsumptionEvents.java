package dev.beargrylls.reforged.event;

import dev.beargrylls.reforged.BearGryllsReforged;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Server-owned lifecycle for custom Eat input sessions.
 *
 * <p>This stage validates and times sessions only. It deliberately does not
 * apply healing, effects, damage, item consumption, or presentation yet.</p>
 */
@EventBusSubscriber(
        modid = BearGryllsReforged.MOD_ID,
        bus = EventBusSubscriber.Bus.GAME
)
public final class ServerConsumptionEvents {
    // All access occurs on the logical server thread.
    private static final Map<UUID, ConsumptionSessionController> SESSIONS = new HashMap<>();

    private ServerConsumptionEvents() {}

    /**
     * Handles a client input transition. Inventory state is read only from the
     * server-side player; no item identity or slot is trusted from the payload.
     */
    public static void handleInput(Player player, boolean keyDown) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        UUID playerId = serverPlayer.getUUID();
        if (!keyDown) {
            ConsumptionSessionController controller = SESSIONS.remove(playerId);
            if (controller != null) {
                controller.reset();
            }
            return;
        }

        ItemStack selected = serverPlayer.getInventory().getSelected();
        ConsumptionSessionController controller =
                SESSIONS.computeIfAbsent(playerId, ignored -> new ConsumptionSessionController());
        controller.setKeyHeld(
                true,
                serverPlayer.getInventory().selected,
                selected.isEmpty() ? null : selected,
                selected.getCount(),
                !selected.isEmpty() && serverPlayer.isAlive()
        );
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer) || player.level().isClientSide) {
            return;
        }

        UUID playerId = serverPlayer.getUUID();
        ConsumptionSessionController controller = SESSIONS.get(playerId);
        if (controller == null) {
            return;
        }

        ItemStack selected = serverPlayer.getInventory().getSelected();
        ConsumptionSessionState.TickResult result = controller.tick(
                serverPlayer.getInventory().selected,
                selected.isEmpty() ? null : selected,
                selected.getCount(),
                !selected.isEmpty() && serverPlayer.isAlive()
        );

        if (result == ConsumptionSessionState.TickResult.CANCELLED
                || result == ConsumptionSessionState.TickResult.COMPLETED) {
            BearGryllsReforged.LOGGER.debug(
                    "Eat session {} for player {}",
                    result.name().toLowerCase(),
                    playerId
            );
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ConsumptionSessionController controller = SESSIONS.remove(event.getEntity().getUUID());
        if (controller != null) {
            controller.reset();
        }
    }
}
