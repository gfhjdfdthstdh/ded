package ru.prityka.sabotage;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;
import java.util.WeakHashMap;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.Heightmap;
import ru.prityka.entity.DedEntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.prityka.config.DedConfig;
import ru.prityka.entity.DedPritykaEntity;
import ru.prityka.sound.PritykaSounds;
import net.minecraft.sounds.SoundSource;

/**
 * Серверный диспетчер саботажа.
 * Кровать фиксируется через UseBlockCallback, а проверяется уже на следующем тике,
 * когда ванильный код успел поставить блок.
 */
public final class DedSabotageManager {
    private DedSabotageManager() {}

    private record BedCandidate(BlockPos pos, int expiresIn) {}
    private record WorkbenchCandidate(Player player, BlockPos pos, int expiresIn) {}
    private record PendingExplosion(BlockPos pos, int fuse, int entityId) {}

    private static final Map<ServerLevel, List<BedCandidate>> BED_CANDIDATES = new WeakHashMap<>();
    private static final Map<ServerLevel, List<WorkbenchCandidate>> WORKBENCH_CANDIDATES = new WeakHashMap<>();
    private static final Map<ServerLevel, List<PendingExplosion>> TNT_FUSES = new WeakHashMap<>();
    private static final Map<ServerLevel, Set<UUID>> WORKBENCH_SEEN_PLAYERS = new WeakHashMap<>();
    private static final Map<ServerLevel, Integer> BED_PLACEMENT_COUNTS = new WeakHashMap<>();

    public static void initialize() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClientSide() || player.isSpectator()) return InteractionResult.PASS;

            ItemStack held = player.getItemInHand(hand);
            if (world instanceof ServerLevel level) {
                BlockPos clicked = hit.getBlockPos().immutable();
                BlockPos adjacent = clicked.relative(hit.getDirection()).immutable();
                if (held.is(Items.CRAFTING_TABLE)) {
                    WORKBENCH_CANDIDATES.computeIfAbsent(level, ignored -> new ArrayList<>())
                            .add(new WorkbenchCandidate(player, adjacent, 20));
                }
                // Проверяем сам тип предмета: не полагаемся на теги кроватей.
                if (held.is(ItemTags.BEDS)) {
                    List<BedCandidate> candidates = BED_CANDIDATES.computeIfAbsent(
                            level, ignored -> new ArrayList<>());
                    candidates.add(new BedCandidate(clicked, 10));
                    if (!adjacent.equals(clicked)) candidates.add(new BedCandidate(adjacent, 10));
                }
            }
            return InteractionResult.PASS;
        });

        ServerTickEvents.END_LEVEL_TICK.register(DedSabotageManager::tick);
    }

    private static void tick(ServerLevel level) {
        processBedCandidates(level);
        processWorkbenchCandidates(level);
        processTnt(level);
    }

    /** После установки верстака ближайший Дед получает цель для отравляющей вылазки. */
    private static void processWorkbenchCandidates(ServerLevel level) {
        List<WorkbenchCandidate> candidates = WORKBENCH_CANDIDATES.get(level);
        if (candidates == null) return;
        ListIterator<WorkbenchCandidate> iterator = candidates.listIterator();
        while (iterator.hasNext()) {
            WorkbenchCandidate candidate = iterator.next();
            BlockPos placedTable = findNearbyWorkbench(level, candidate.pos());
            if (placedTable != null && candidate.player().isAlive()) {
                AABB area = new AABB(candidate.pos()).inflate(32.0);
                Player player = candidate.player();
                Set<UUID> seenPlayers = WORKBENCH_SEEN_PLAYERS.computeIfAbsent(level, ignored -> new HashSet<>());
                boolean firstWorkbench = !seenPlayers.contains(player.getUUID());
                if (firstWorkbench) {
                    // Первый верстак: создаём ровно одного Деда возле места установки.
                    DedPritykaEntity spawned = spawnWorkbenchDed(level, placedTable, player);
                    if (spawned != null) {
                        spawned.beginWorkbenchAmbush(player);
                        seenPlayers.add(player.getUUID());
                    } else {
                        // Не помечаем событие завершённым, если рядом не нашлось места для спавна.
                        iterator.set(new WorkbenchCandidate(player, candidate.pos(), 5));
                        continue;
                    }
                } else {
                    // Все последующие верстаки: используем уже существующего Деда.
                    DedPritykaEntity nearest = null;
                    double best = Double.MAX_VALUE;
                    for (DedPritykaEntity ded : level.getEntitiesOfClass(DedPritykaEntity.class,
                            area, entity -> entity.isAlive() && !entity.isGrowingGiant()
                                    && entity.getWorkbenchAmbushTarget() == null)) {
                        double distance = ded.distanceToSqr(player);
                        if (distance < best) { best = distance; nearest = ded; }
                    }
                    if (nearest != null) nearest.beginWorkbenchAmbush(player);
                }
                iterator.remove();
            } else if (candidate.expiresIn() <= 0 || !candidate.player().isAlive()) {
                iterator.remove();
            } else {
                iterator.set(new WorkbenchCandidate(candidate.player(), candidate.pos(), candidate.expiresIn() - 1));
            }
        }
        if (candidates.isEmpty()) WORKBENCH_CANDIDATES.remove(level);
    }

    /** Finds the newly placed table around the clicked face; placement callbacks can report either side. */
    private static BlockPos findNearbyWorkbench(ServerLevel level, BlockPos center) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (level.getBlockState(pos).is(Blocks.CRAFTING_TABLE)) return pos.immutable();
                }
            }
        }
        return null;
    }

    /** Создаёт первого Деда на безопасной площадке рядом с первым верстаком игрока. */
    private static DedPritykaEntity spawnWorkbenchDed(ServerLevel level, BlockPos workbench, Player player) {
        for (int radius = 2; radius <= 4; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                    BlockPos surface = level.getHeightmapPos(
                            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            workbench.offset(dx, 0, dz));
                    if (!level.getBlockState(surface.below()).isSolid()) continue;
                    if (!level.getBlockState(surface).getCollisionShape(level, surface).isEmpty()) continue;
                    if (!level.getBlockState(surface.above()).getCollisionShape(level, surface.above()).isEmpty()) continue;
                    if (!level.getFluidState(surface).isEmpty()
                            || !level.getFluidState(surface.above()).isEmpty()) continue;

                    DedPritykaEntity ded = DedEntityTypes.DED_PRITYKA.create(level, EntitySpawnReason.EVENT);
                    if (ded == null) return null;
                    ded.setPos(surface.getX() + 0.5, surface.getY(), surface.getZ() + 0.5);
                    ded.keepCurrentChunkLoaded();
                    ded.setYRot(player.getYRot() + 180.0F);
                    ded.setDedState(DedPritykaEntity.State.HIDING);
                    if (level.noCollision(ded, ded.getBoundingBox()) && level.addFreshEntity(ded)) {
                        return ded;
                    }
                }
            }
        }
        return null;
    }

    /** Проверяем отложенные позиции и сообщаем ближайшим живым Дедам о новом доме. */
    private static void processBedCandidates(ServerLevel level) {
        List<BedCandidate> candidates = BED_CANDIDATES.get(level);
        if (candidates == null) return;

        // У кровати две половинки; обе позиции могут попасть в очередь одного клика.
        // В течение этого прохода считаем пару одним событием установки.
        Set<BlockPos> processedBeds = new HashSet<>();
        ListIterator<BedCandidate> iterator = candidates.listIterator();
        while (iterator.hasNext()) {
            BedCandidate candidate = iterator.next();
            BlockState state = level.getBlockState(candidate.pos());
            if (state.getBlock() instanceof BedBlock) {
                BlockPos canonicalBed = candidate.pos();
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BlockPos neighbor = candidate.pos().relative(direction);
                    if (level.getBlockState(neighbor).getBlock() instanceof BedBlock
                            && neighbor.compareTo(canonicalBed) < 0) {
                        canonicalBed = neighbor;
                    }
                }
                if (!processedBeds.add(canonicalBed)) {
                    iterator.remove();
                    continue;
                }
                AABB search = new AABB(candidate.pos()).inflate(DedConfig.BED_TRIGGER_RADIUS);
                DedPritykaEntity nearestDed = null;
                double nearestDistance = Double.MAX_VALUE;
                for (DedPritykaEntity ded : level.getEntitiesOfClass(DedPritykaEntity.class,
                        search, entity -> entity.isAlive() && !entity.isGrowingGiant())) {
                    double distance = ded.distanceToSqr(candidate.pos().getX() + 0.5,
                            candidate.pos().getY(), candidate.pos().getZ() + 0.5);
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearestDed = ded;
                    }
                }
                // Одну новую кровать саботирует только один ближайший Дед:
                // иначе несколько существ одновременно поставят TNT у одного дома.
                if (nearestDed != null) {
                    int placements = BED_PLACEMENT_COUNTS.merge(level, 1, Integer::sum);
                    if (placements >= 2) nearestDed.beginGiantGrowth(candidate.pos());
                    else nearestDed.setSabotageBed(candidate.pos());
                }
                iterator.remove();
            } else if (candidate.expiresIn() <= 0) {
                iterator.remove();
            } else {
                // Уменьшаем короткое окно ожидания ванильной установки кровати.
                iterator.set(new BedCandidate(candidate.pos(), candidate.expiresIn() - 1));
            }
        }
        if (candidates.isEmpty()) BED_CANDIDATES.remove(level);
    }

    /** Гигантский Дед проламывает дом вокруг повторно установленной кровати. */
    public static void smashHouse(DedPritykaEntity ded, BlockPos bed) {
        if (!(ded.level() instanceof ServerLevel level)) return;
        int radius = 6;
        for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++)
            for (int y = -1; y <= 6; y++) {
                BlockPos pos = bed.offset(x, y, z);
                if (!pos.equals(bed) && !level.getBlockState(pos).isAir()) level.destroyBlock(pos, true, ded);
            }
        level.explode(ded, bed.getX() + 0.5, bed.getY() + 1.0, bed.getZ() + 0.5, 6.0F, Level.ExplosionInteraction.TNT);
        level.playSound(null, bed, PritykaSounds.AFTER_EXPLOSION, SoundSource.HOSTILE, 2.0F, 0.55F);
    }

    /**
     * Выбирает свободное место рядом с кроватью. TNT ставится на опору,
     * не заменяя существующие блоки, двери или сундуки.
     */
    public static BlockPos findTntPlacement(Level level, BlockPos bed) {
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        int radius = (int) Math.ceil(DedConfig.TNT_SEARCH_RADIUS);

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = x * x + z * z;
                if (distance < 4.0 || distance > radius * radius) continue;

                for (int y = -1; y <= 2; y++) {
                    BlockPos pos = bed.offset(x, y, z);
                    BlockState feet = level.getBlockState(pos);
                    BlockState head = level.getBlockState(pos.above());
                    BlockState floor = level.getBlockState(pos.below());

                    if (!feet.isAir() || !head.isAir() || !floor.isFaceSturdy(level, pos.below(), Direction.UP)) {
                        continue;
                    }
                    if (!level.getFluidState(pos).isEmpty()) continue;

                    // Приоритет у позиции рядом со стеной или дверью дома.
                    int walls = 0;
                    for (Direction direction : Direction.Plane.HORIZONTAL) {
                        BlockState neighbor = level.getBlockState(pos.relative(direction));
                        if (!neighbor.isAir() && neighbor.isCollisionShapeFullBlock(level, pos.relative(direction))) {
                            walls++;
                        }
                    }
                    double score = distance - walls * 1.5 + Math.abs(y) * 0.25;
                    if (score < bestScore) {
                        bestScore = score;
                        best = pos.immutable();
                    }
                }
            }
        }
        return best;
    }

    /** Ставит настоящий блок TNT. Пока идёт таймер, игрок может сломать его как обычно. */
    public static boolean plantTnt(DedPritykaEntity ded, BlockPos pos) {
        if (!(ded.level() instanceof ServerLevel level)) return false;
        if (!level.getBlockState(pos).isAir()
                || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
            return false;
        }

        if (!level.setBlock(pos, Blocks.TNT.defaultBlockState(), 3)) return false;
        int fuse = DedConfig.TNT_FUSE_MIN_TICKS
                + ded.getRandom().nextInt(DedConfig.TNT_FUSE_MAX_TICKS - DedConfig.TNT_FUSE_MIN_TICKS + 1);
        TNT_FUSES.computeIfAbsent(level, ignored -> new ArrayList<>())
                .add(new PendingExplosion(pos.immutable(), fuse, ded.getId()));
        return true;
    }

    /** Таймер не срабатывает, если игрок успел добыть блок TNT до взрыва. */
    private static void processTnt(ServerLevel level) {
        List<PendingExplosion> fuses = TNT_FUSES.get(level);
        if (fuses == null) return;

        ListIterator<PendingExplosion> iterator = fuses.listIterator();
        while (iterator.hasNext()) {
            PendingExplosion pending = iterator.next();
            if (!level.getBlockState(pending.pos()).is(Blocks.TNT)) {
                iterator.remove();
                continue;
            }

            if (pending.fuse() > 0) {
                iterator.set(new PendingExplosion(
                        pending.pos(), pending.fuse() - 1, pending.entityId()));
                continue;
            }

            BlockPos pos = pending.pos();
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            DedPritykaEntity ded = level.getEntity(pending.entityId()) instanceof DedPritykaEntity found
                    ? found : null;

            // Взрыв использует штатный механизм Minecraft и обычную силу TNT.
            level.explode(ded, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    (float) DedConfig.TNT_EXPLOSION_POWER, Level.ExplosionInteraction.TNT);

            level.playSound(null, pos, PritykaSounds.AFTER_EXPLOSION, SoundSource.HOSTILE, 1.2F, 0.8F);
            wakeAndDisplaceSleepingPlayers(level, pos, ded);
            iterator.remove();
        }
        if (fuses.isEmpty()) TNT_FUSES.remove(level);
    }

    /** Если игрок спал во время взрыва — будим, наносим урон и отбрасываем на свободное место. */
    private static void wakeAndDisplaceSleepingPlayers(ServerLevel level, BlockPos blast, DedPritykaEntity ded) {
        AABB area = new AABB(blast).inflate(6.0);
        for (Player player : level.getEntitiesOfClass(Player.class, area, Player::isAlive)) {
            if (!player.isSleeping()) continue;

            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.stopSleepInBed(true, true);
            }

            float damage = (float) (player.getMaxHealth() * DedConfig.EXPLOSION_DAMAGE_HEALTH_FRACTION);
            player.hurtServer(level, ded != null ? ded.damageSources().mobAttack(ded) : level.damageSources().generic(), damage);

            Vec3 away = player.position().subtract(Vec3.atCenterOf(blast));
            if (away.lengthSqr() < 0.001) away = new Vec3(1.0, 0.0, 0.0);
            away = away.normalize();

            double distance = DedConfig.TELEPORT_MIN_DISTANCE
                    + player.getRandom().nextDouble() * (DedConfig.TELEPORT_MAX_DISTANCE - DedConfig.TELEPORT_MIN_DISTANCE);
            Vec3 destination = player.position().add(away.scale(distance));
            // Проверяем несколько точек, чтобы не телепортировать внутрь стены или потолка.
            for (int attempt = 0; attempt < 8; attempt++) {
                AABB movedBox = player.getBoundingBox().move(destination.subtract(player.position()));
                if (level.noCollision(player, movedBox)
                        && level.getBlockState(BlockPos.containing(destination).below()).isSolid()) {
                    if (player instanceof ServerPlayer serverPlayer) {
                        serverPlayer.teleportTo(destination.x, destination.y, destination.z);
                    } else {
                        player.teleportTo(destination.x, destination.y, destination.z);
                    }
                    break;
                }
                destination = destination.add(away.scale(0.5));
            }
        }
    }
}
