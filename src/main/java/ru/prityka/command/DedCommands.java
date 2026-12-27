package ru.prityka.command;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.Heightmap;
import ru.prityka.entity.DedEntityTypes;
import ru.prityka.entity.DedPritykaEntity;

/** Команды для ручного управления появлением Деда Притыки. */
public final class DedCommands {
    private DedCommands() {}

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("prityka")
                        // Команда доступна игрокам; права на команды контролируются настройками мира/сервера.
                        .requires(source -> source.getEntity() instanceof ServerPlayer)
                        .then(Commands.literal("spawn")
                                .executes(context -> spawn(context.getSource().getPlayerOrException())))));
    }

    private static int spawn(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        BlockPos origin = player.blockPosition();

        // Ищем свободную площадку рядом с игроком; для команды освещение неважно.
        for (int radius = 2; radius <= 4; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                    BlockPos surface = level.getHeightmapPos(
                            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            origin.offset(dx, 0, dz));

                    if (!level.getBlockState(surface.below()).isSolid()) continue;
                    if (!level.getBlockState(surface).getCollisionShape(level, surface).isEmpty()) continue;
                    if (!level.getBlockState(surface.above()).getCollisionShape(level, surface.above()).isEmpty()) continue;
                    if (!level.getFluidState(surface).isEmpty() || !level.getFluidState(surface.above()).isEmpty()) continue;

                    DedPritykaEntity ded = DedEntityTypes.DED_PRITYKA.create(level, EntitySpawnReason.COMMAND);
                    if (ded == null) break;
                    ded.setPos(surface.getX() + 0.5, surface.getY(), surface.getZ() + 0.5);
                    ded.setYRot(player.getYRot() + 180.0F);
                    ded.setDedState(DedPritykaEntity.State.HIDING);

                    if (level.noCollision(ded, ded.getBoundingBox()) && level.addFreshEntity(ded)) {
                        player.sendSystemMessage(Component.translatable("commands.prityka.spawn.success"));
                        return 1;
                    }
                }
            }
        }

        player.sendSystemMessage(Component.translatable("commands.prityka.spawn.failed"));
        return 0;
    }
}
