package ru.prityka.entity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import ru.prityka.config.DedConfig;

/**
 * Гарантирует первое появление Деда рядом с каждым игроком через минуту после входа.
 * Если вокруг игрока нет подходящего тёмного и безопасного места, поиск повторяется
 * каждый тик, пока место не найдётся. Естественный случайный спавн не нужен.
 */
public final class DedJoinSpawnManager {
    private DedJoinSpawnManager() {}

    private static final Map<UUID, Integer> JOIN_TIMERS = new HashMap<>();

    public static void initialize() {
        // Запускаем индивидуальный таймер после полного подключения игрока.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                JOIN_TIMERS.put(handler.player.getUUID(), DedConfig.FIRST_SPAWN_DELAY_TICKS));

        // Смена измерения не должна сбрасывать ожидание: Дед появится рядом с игроком.
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) ->
                JOIN_TIMERS.putIfAbsent(player.getUUID(), 1));

        ServerTickEvents.END_SERVER_TICK.register(DedJoinSpawnManager::tick);
    }

    private static void tick(MinecraftServer server) {
        Iterator<Map.Entry<UUID, Integer>> iterator = JOIN_TIMERS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Integer> entry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                iterator.remove();
                continue;
            }

            int remaining = entry.getValue() - 1;
            if (remaining > 0) {
                entry.setValue(remaining);
                continue;
            }

            ServerLevel level = player.serverLevel();

            // Если Дед уже живёт рядом (например, после переподключения), второго не создаём.
            AABB nearby = player.getBoundingBox().inflate(DedConfig.FIRST_SPAWN_DUPLICATE_RADIUS);
            if (!level.getEntitiesOfClass(DedPritykaEntity.class, nearby, DedPritykaEntity::isAlive).isEmpty()) {
                iterator.remove();
                continue;
            }

            if (trySpawnBesidePlayer(level, player)) {
                iterator.remove();
            } else {
                // Не теряем гарантированный спавн из-за тесной комнаты, воды или яркого двора.
                entry.setValue(1);
            }
        }
    }

    private static boolean trySpawnBesidePlayer(ServerLevel level, ServerPlayer player) {
        for (int attempt = 0; attempt < DedConfig.FIRST_SPAWN_SEARCH_ATTEMPTS; attempt++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0;
            double distance = DedConfig.FIRST_SPAWN_MIN_DISTANCE
                    + player.getRandom().nextDouble()
                    * (DedConfig.FIRST_SPAWN_MAX_DISTANCE - DedConfig.FIRST_SPAWN_MIN_DISTANCE);
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
            BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, player.blockPosition().getY(), z));

            if (!isSafeSpawnColumn(level, surface)) continue;

            DedPritykaEntity ded = DedEntityTypes.DED_PRITYKA.create(level, EntitySpawnReason.EVENT);
            if (ded == null) return false;

            ded.moveTo(surface.getX() + 0.5, surface.getY(), surface.getZ() + 0.5,
                    player.getRandom().nextFloat() * 360.0F, 0.0F);
            if (!level.noCollision(ded, ded.getBoundingBox())) continue;

            // Сразу выбираем HIDING: Дед появляется неподалёку и пытается скрыться.
            ded.setDedState(DedPritykaEntity.State.HIDING);
            return level.addFreshEntity(ded);
        }
        return false;
    }

    private static boolean isSafeSpawnColumn(ServerLevel level, BlockPos pos) {
        if (pos.getY() < level.getMinY() || pos.getY() + 1 >= level.getMaxY()) return false;
        if (!level.getBlockState(pos.below()).isSolid()) return false;
        if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) return false;
        if (!level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) return false;
        if (level.getMaxLocalRawBrightness(pos) > DedConfig.MAX_SAFE_LIGHT_LEVEL) return false;
        return level.getFluidState(pos).isEmpty() && level.getFluidState(pos.above()).isEmpty();
    }
}
