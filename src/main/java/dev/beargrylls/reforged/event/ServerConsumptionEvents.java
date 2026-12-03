package dev.beargrylls.reforged.event;

import dev.beargrylls.reforged.BearGryllsReforged;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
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
    private static final Map<UUID, ConsumptionSessionState> SESSIONS = new HashMap<>();
    private static final Set<UUID> HELD_PLAYERS = new HashSet<>();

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
            HELD_PLAYERS.remove(playerId);
            ConsumptionSessionState existing = SESSIONS.remove(playerId);
            if (existing != null) {
                existing.cancel();
            }
            return;
        }

        // Repeated "down" messages must not restart an active session.
        HELD_PLAYERS.add(playerId);
        startSessionIfPossible(serverPlayer);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer) || player.level().isClientSide) {
            return;
        }

        UUID playerId = serverPlayer.getUUID();
        if (!HELD_PLAYERS.contains(playerId)) {
            return;
        }

        ConsumptionSessionState session = SESSIONS.get(playerId);
        if (session == null) {
            // The original input handler can begin again while the key remains held.
            startSessionIfPossible(serverPlayer);
            return;
        }

        ItemStack selected = serverPlayer.getInventory().getSelected();
        ConsumptionSessionState.TickResult result = session.tick(
                serverPlayer.getInventory().selected,
                selected.isEmpty() ? null : selected,
                selected.getCount(),
                !selected.isEmpty() && serverPlayer.isAlive()
        );

        if (result == ConsumptionSessionState.TickResult.CANCELLED
                || result == ConsumptionSessionState.TickResult.COMPLETED) {
            SESSIONS.remove(playerId, session);
            BearGryllsReforged.LOGGER.debug(
                    "Eat session {} for player {}",
                    result.name().toLowerCase(),
                    playerId
            );
            // If the key is still held, begin the next legacy-length cycle
            // from this tick rather than inserting an extra idle tick.
            startSessionIfPossible(serverPlayer);
        }
    }

    private static void startSessionIfPossible(ServerPlayer player) {
        UUID playerId = player.getUUID();
        if (!HELD_PLAYERS.contains(playerId) || SESSIONS.containsKey(playerId)
                || !player.isAlive()) {
            return;
        }

        ItemStack selected = player.getInventory().getSelected();
        if (selected.isEmpty()) {
            return;
        }

        ConsumptionSessionState session = new ConsumptionSessionState();
        if (session.start(player.getInventory().selected, selected, selected.getCount())) {
            SESSIONS.put(playerId, session);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID playerId = event.getEntity().getUUID();
        HELD_PLAYERS.remove(playerId);
        ConsumptionSessionState session = SESSIONS.remove(playerId);
        if (session != null) {
            session.cancel();
        }
    }
}
