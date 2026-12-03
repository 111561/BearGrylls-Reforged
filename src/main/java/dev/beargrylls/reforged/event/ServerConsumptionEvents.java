package dev.beargrylls.reforged.event;

import dev.beargrylls.reforged.BearGryllsReforged;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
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
    private static final Map<UUID, ConsumptionSessionState> SESSIONS =
            new ConcurrentHashMap<>();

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
            ConsumptionSessionState existing = SESSIONS.get(playerId);
            if (existing != null) {
                existing.cancel();
                SESSIONS.remove(playerId, existing);
            }
            return;
        }

        ItemStack selected = serverPlayer.getInventory().getSelected();
        if (selected.isEmpty()) {
            return;
        }

        ConsumptionSessionState session = SESSIONS.computeIfAbsent(
                playerId, ignored -> new ConsumptionSessionState()
        );
        boolean started = session.start(
                serverPlayer.getInventory().selected,
                selected,
                selected.getCount()
        );
        if (!started && !session.isActive()) {
            SESSIONS.remove(playerId, session);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer) || player.level().isClientSide) {
            return;
        }

        UUID playerId = serverPlayer.getUUID();
        ConsumptionSessionState session = SESSIONS.get(playerId);
        if (session == null || !session.isActive()) {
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
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ConsumptionSessionState session = SESSIONS.remove(event.getEntity().getUUID());
        if (session != null) {
            session.cancel();
        }
    }
}
