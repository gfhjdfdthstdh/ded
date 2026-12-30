package ru.prityka.ai;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Path;
import ru.prityka.config.DedConfig;
import ru.prityka.entity.DedPritykaEntity;
import ru.prityka.sabotage.DedSabotageManager;
import ru.prityka.item.PritykaItems;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundSource;
import ru.prityka.sound.PritykaSounds;

/**
 * Главный контроллер поведения Деда.
 * Цель намеренно одна: так состояния не конфликтуют за управление навигацией.
 */
public final class DedPritykaFsmGoal extends Goal {
    private final DedPritykaEntity ded;
    private int stateTicks;
    private int lookAwayTicks;
    private int nextLookThreshold;
    private int rescanTicks;
    private boolean hitApplied;
    private int brightScanCooldown;
    private BlockPos cachedBrightSpot;
    private BlockPos idleWanderTarget;
    private int idleWanderTicks;
    private int mushroomCooldown;
    private int animalScanCooldown;
    private int animalAttackCooldown;
    private Animal animalTarget;
    private int poisonPotionCooldown;
    private int windChargeCooldown;
    private int nightArrowCooldown;
    private int ambientGroanCooldown;
    private int giantStepSoundCooldown;
    private int workbenchAmbushPhase;
    private int workbenchAmbushTicks;
    private BlockPos workbenchRetreatTarget;
    private Vec3 lastGiantPosition;
    private int giantNoProgressTicks;
    private int distantPlayerTeleportCooldown;

    public DedPritykaFsmGoal(DedPritykaEntity ded) {
        this.ded = ded;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        this.nextLookThreshold = DedConfig.LOOK_AWAY_MIN_TICKS;
    }

    @Override
    public boolean canUse() {
        return ded.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return ded.isAlive();
    }

    @Override
    public void start() {
        stateTicks = 0;
        lookAwayTicks = 0;
        // Первое укрытие ищем сразу, не заставляя Деда стоять первые две секунды.
        rescanTicks = DedConfig.FSM_RESCAN_TICKS;
        nextLookThreshold = randomLookThreshold();
        ded.setDedState(DedPritykaEntity.State.HIDING);
    }

    @Override
    public void stop() {
        ded.getNavigation().stop();
        ded.setDeltaMovement(Vec3.ZERO);
    }

    @Override
    public void tick() {
        if (windChargeCooldown > 0) windChargeCooldown--;
        // Дед регулярно ворчит независимо от текущего поведения.
        if (ambientGroanCooldown > 0) ambientGroanCooldown--;
        if (ambientGroanCooldown <= 0) {
            ded.level().playSound(null, ded.blockPosition(), PritykaSounds.GROAN,
                    SoundSource.NEUTRAL, 1.15F, 0.72F + ded.getRandom().nextFloat() * 0.22F);
            ambientGroanCooldown = 120 + ded.getRandom().nextInt(100);
        }
        // Телепортация проверяется раньше всех временных задач (включая засаду у верстака),
        // иначе активная засада могла навсегда блокировать возвращение Деда к убежавшему игроку.
        if (distantPlayerTeleportCooldown > 0) distantPlayerTeleportCooldown--;
        if (tryTeleportNearDistantPlayer()) return;
        if (ded.getWorkbenchAmbushTarget() != null) {
            tickWorkbenchAmbush();
            return;
        }
        if (ded.getTarget() instanceof Player windTarget && windTarget.isAlive()
                && tryThrowWindCharge(windTarget)) return;
        if (ded.isNightHunt()) {
            tickNightHunt();
            return;
        }
        if (!(ded.getTarget() instanceof Player player) || !player.isAlive()) {
            tickIdleBehavior();
            return;
        }

        stateTicks++;
        if (poisonPotionCooldown > 0) poisonPotionCooldown--;
        if (animalTarget != null) animalTarget = null;
        if (ded.isGrowingGiant()) {
            if (ded.distanceToSqr(player) <= DedConfig.ATTACK_DISTANCE * DedConfig.ATTACK_DISTANCE
                    && ded.getDedState() != DedPritykaEntity.State.ATTACK
                    && ded.getDedState() != DedPritykaEntity.State.FLEE) beginAttack();
            if (ded.getDedState() == DedPritykaEntity.State.ATTACK) {
                tickAttack(player);
                return;
            }
            if (ded.getDedState() == DedPritykaEntity.State.FLEE) {
                tickFlee(player);
                return;
            }
            tickGiantRampage();
            return;
        }

        // Дед боится ярких источников: ищем ближайший участок света в радиусе трёх блоков.
        BlockPos brightSpot = findNearbyBrightSpot();
        if (brightSpot != null) {
            ded.setDedState(DedPritykaEntity.State.FLEE);
            ded.getNavigation().stop();
            Vec3 awayFromLight = ded.position().subtract(Vec3.atCenterOf(brightSpot));
            awayFromLight = new Vec3(awayFromLight.x, 0.0, awayFromLight.z);
            if (awayFromLight.lengthSqr() < 0.001) awayFromLight = new Vec3(1.0, 0.0, 0.0);
            awayFromLight = awayFromLight.normalize();
            ded.setDeltaMovement(awayFromLight.x * DedConfig.FSM_MOVE_SPEED * 1.35,
                    0.08, awayFromLight.z * DedConfig.FSM_MOVE_SPEED * 1.35);
            return;
        }

        // Саботаж кровати — задача высшего приоритета: если Дед уже получил цель,
        // он прекращает даже начатый наскок и не переключается на атаку до установки TNT.
        if (ded.getSabotageBed() != null && ded.getSabotageCooldown() <= 0) {
            if (ded.getDedState() != DedPritykaEntity.State.SABOTAGE) {
                ded.setDedState(DedPritykaEntity.State.SABOTAGE);
                stateTicks = 0;
                hitApplied = true;
                ded.getNavigation().stop();
                ded.setDeltaMovement(Vec3.ZERO);
            }
            tickSabotage(player);
            return;
        }

        // Один и тот же результат проверки взгляда используем во всём тике:
        // это исключает двойной raycast и расхождение условий в пределах кадра.
        boolean playerLookingAtDed = isPlayerLookingAtDed(player);
        if (playerLookingAtDed) {
            lookAwayTicks = 0;
        } else {
            lookAwayTicks++;
        }

        // Тотем отталкивания не даёт Деду подойти ближе защитной дистанции.
        if (isRepelledByTotem(player) && ded.distanceToSqr(player) < DedConfig.TOTEM_KEEP_DISTANCE * DedConfig.TOTEM_KEEP_DISTANCE
                && ded.getDedState() != DedPritykaEntity.State.ATTACK) {
            ded.setDedState(DedPritykaEntity.State.FLEE);
            ded.getNavigation().stop();
            Vec3 away = directionAwayFrom(player);
            ded.setDeltaMovement(away.x * DedConfig.FSM_MOVE_SPEED * 1.4, 0.12, away.z * DedConfig.FSM_MOVE_SPEED * 1.4);
            return;
        }

        // Редкий шёпот возле дерева, за которым Дед притаился.
        if (ded.getHidingTree() != null && ded.getHidingTree().distToCenterSqr(player.position()) <= DedConfig.WHISPER_DISTANCE * DedConfig.WHISPER_DISTANCE
                && ded.getRandom().nextInt(DedConfig.WHISPER_CHANCE_PER_TICK) == 0) {
            ded.level().playSound(null, ded.blockPosition(), PritykaSounds.WHISPER, SoundSource.HOSTILE, 0.9F, 0.9F);
        }

        // Иногда Дед недовольно ворчит, когда выслеживает игрока поблизости.
        if (ded.distanceToSqr(player) <= DedConfig.GROAN_DISTANCE * DedConfig.GROAN_DISTANCE
                && ded.getRandom().nextInt(DedConfig.GROAN_CHANCE_PER_TICK) == 0) {
            ded.level().playSound(null, ded.blockPosition(), PritykaSounds.GROAN,
                    SoundSource.HOSTILE, 0.85F, 0.78F + ded.getRandom().nextFloat() * 0.18F);
        }

        // Редкая подлая атака: если Дед оказался за спиной и игрок отвернулся,
        // он метает взрывное зелье отравления, затем долго ждёт следующего случая.
        if (tryThrowPoisonPotion(player)) {
            return;
        }

        // При дистанции меньше десяти блоков Дед бросается даже если его заметили.
        if (ded.getDedState() != DedPritykaEntity.State.ATTACK
                && ded.getDedState() != DedPritykaEntity.State.FLEE
                && ded.getDedState() != DedPritykaEntity.State.SABOTAGE
                && ded.distanceToSqr(player) <= DedConfig.ATTACK_DISTANCE * DedConfig.ATTACK_DISTANCE) {
            beginAttack();
        }

        // Если Дед замечен издали — замирает полностью, навигация и инерция гасятся.
        if (playerLookingAtDed
                && ded.distanceToSqr(player) > DedConfig.ATTACK_DISTANCE * DedConfig.ATTACK_DISTANCE
                && ded.getDedState() != DedPritykaEntity.State.ATTACK
                && ded.getDedState() != DedPritykaEntity.State.FLEE
                && ded.getDedState() != DedPritykaEntity.State.SABOTAGE) {
            ded.setDedState(DedPritykaEntity.State.HIDING);
            ded.getNavigation().stop();
            ded.setDeltaMovement(Vec3.ZERO);
            ded.getLookControl().setLookAt(ded.getX(), ded.getY(), ded.getZ());
            return;
        }

        if (ded.getDedState() != DedPritykaEntity.State.ATTACK
                && ded.getDedState() != DedPritykaEntity.State.FLEE
                && ded.getDedState() != DedPritykaEntity.State.SABOTAGE
                && ded.distanceToSqr(player) <= DedConfig.UNWATCHED_ATTACK_DISTANCE * DedConfig.UNWATCHED_ATTACK_DISTANCE
                && lookAwayTicks >= nextLookThreshold) {
            beginAttack();
        }

        switch (ded.getDedState()) {
            case HIDING -> tickHiding(player);
            case PEERING -> tickPeering(player);
            case STALKING -> tickStalking(player);
            case ATTACK -> tickAttack(player);
            case FLEE -> tickFlee(player);
            case SABOTAGE -> tickSabotage(player);
        }
    }

    /**
     * Если игрок ушёл далеко и обычная цель уже потеряна, Дед переносится
     * на безопасную позицию в 18–26 блоках от него, предпочтительно за укрытием.
     */
    private boolean tryTeleportNearDistantPlayer() {
        if (!(ded.level() instanceof ServerLevel serverLevel) || ded.isGrowingGiant()
                || distantPlayerTeleportCooldown > 0) return false;

        Player player = serverLevel.players().stream()
                .filter(candidate -> candidate.isAlive() && !candidate.isSpectator())
                .min(java.util.Comparator.comparingDouble(ded::distanceToSqr))
                .orElse(null);
        if (player == null || ded.distanceToSqr(player) <= DedConfig.DISTANT_TELEPORT_TRIGGER_DISTANCE
                * DedConfig.DISTANT_TELEPORT_TRIGGER_DISTANCE) return false;

        BlockPos destination = findDistantTeleportSpot(serverLevel, player);
        if (destination == null) {
            // Не спамим поиском каждый тик, но повторяем попытку, если рядом пока нет площадки.
            distantPlayerTeleportCooldown = 100;
            return false;
        }

        ded.getNavigation().stop();
        ded.teleportAndKeepChunkLoaded(destination.getX() + 0.5, destination.getY(), destination.getZ() + 0.5);
        ded.setDeltaMovement(Vec3.ZERO);
        ded.setHidingSpot(null, null);
        ded.setDedState(DedPritykaEntity.State.HIDING);
        stateTicks = 0;
        lookAwayTicks = 0;
        distantPlayerTeleportCooldown = DedConfig.DISTANT_TELEPORT_COOLDOWN_TICKS;
        return true;
    }

    /** Ищет открытую площадку на поверхности на заданном удалении от игрока. */
    private BlockPos findDistantTeleportSpot(ServerLevel serverLevel, Player player) {
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        Vec3 playerEye = player.getEyePosition();

        for (int attempt = 0; attempt < DedConfig.DISTANT_TELEPORT_SEARCH_ATTEMPTS; attempt++) {
            double angle = ded.getRandom().nextDouble() * Math.PI * 2.0;
            double distance = DedConfig.DISTANT_TELEPORT_MIN_DISTANCE
                    + ded.getRandom().nextDouble() * (DedConfig.DISTANT_TELEPORT_MAX_DISTANCE
                    - DedConfig.DISTANT_TELEPORT_MIN_DISTANCE);
            int x = player.blockPosition().getX() + (int) Math.round(Math.cos(angle) * distance);
            int z = player.blockPosition().getZ() + (int) Math.round(Math.sin(angle) * distance);
            BlockPos surface = serverLevel.getHeightmapPos(
                    net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    new BlockPos(x, player.blockPosition().getY(), z));

            if (!serverLevel.hasChunkAt(surface) || !serverLevel.hasChunkAt(surface.above())) continue;
            BlockState feet = serverLevel.getBlockState(surface);
            BlockState head = serverLevel.getBlockState(surface.above());
            BlockState floor = serverLevel.getBlockState(surface.below());
            if (!feet.getCollisionShape(serverLevel, surface).isEmpty()
                    || !head.getCollisionShape(serverLevel, surface.above()).isEmpty()
                    || !feet.getFluidState().isEmpty() || !head.getFluidState().isEmpty()
                    || !floor.isFaceSturdy(serverLevel, surface.below(), Direction.UP)) continue;

            Vec3 target = new Vec3(surface.getX() + 0.5, surface.getY(), surface.getZ() + 0.5);
            AABB movedBox = ded.getBoundingBox().move(target.subtract(ded.position()));
            if (!serverLevel.noCollision(ded, movedBox)) continue;

            HitResult sight = serverLevel.clip(new ClipContext(playerEye, target.add(0.0, 1.0, 0.0),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            boolean hidden = sight instanceof BlockHitResult;
            double score = Math.abs(distance - 22.0) + (hidden ? 0.0 : 12.0)
                    + ded.distanceToSqr(target) * 0.0005;
            if (score < bestScore) {
                bestScore = score;
                best = surface.immutable();
                if (hidden && score < 2.0) break;
            }
        }
        return best;
    }

    /** Поведение, когда рядом нет цели-игрока: тихое блуждание, грибы и охота. */
    private void tickIdleBehavior() {
        if (!(ded.level() instanceof ServerLevel serverLevel) || ded.isGrowingGiant()) return;
        if (mushroomCooldown > 0) mushroomCooldown--;
        if (animalAttackCooldown > 0) animalAttackCooldown--;
        if (animalScanCooldown > 0) animalScanCooldown--;

        // Сначала Дед ищет ближайшее мирное животное и преследует его.
        if (animalScanCooldown <= 0 || animalTarget == null || !animalTarget.isAlive()) {
            animalScanCooldown = DedConfig.ANIMAL_RESCAN_TICKS;
            animalTarget = ded.level().getEntitiesOfClass(Animal.class,
                    ded.getBoundingBox().inflate(DedConfig.ANIMAL_SEARCH_RADIUS),
                    animal -> animal.isAlive() && !animal.isBaby())
                    .stream().min(java.util.Comparator.comparingDouble(ded::distanceToSqr)).orElse(null);
        }
        if (animalTarget != null && animalTarget.isAlive()) {
            idleWanderTarget = null;
            ded.getLookControl().setLookAt(animalTarget, 30.0F, 30.0F);
            if (ded.distanceToSqr(animalTarget) > 2.8 * 2.8) {
                ded.getNavigation().moveTo(animalTarget, DedConfig.ANIMAL_HUNT_SPEED);
            } else {
                ded.getNavigation().stop();
                if (animalAttackCooldown <= 0) {
                    animalTarget.hurtServer(serverLevel, ded.damageSources().mobAttack(ded),
                            (float) DedConfig.ANIMAL_ATTACK_DAMAGE);
                    animalAttackCooldown = DedConfig.ANIMAL_ATTACK_COOLDOWN_TICKS;
                }
            }
            return;
        }

        // Чаще оставляет грибы. Если в точке стоит высокая трава/папоротник,
        // Дед срывает только растение и ставит гриб на освободившееся место.
        if (mushroomCooldown <= 0 && ded.getRandom().nextInt(DedConfig.MUSHROOM_CHANCE_PER_TICK) == 0) {
            BlockPos mushroomPos = ded.blockPosition();
            BlockState atFeet = ded.level().getBlockState(mushroomPos);
            boolean replaceablePlant = atFeet.is(net.minecraft.world.level.block.Blocks.SHORT_GRASS)
                    || atFeet.is(net.minecraft.world.level.block.Blocks.TALL_GRASS)
                    || atFeet.is(net.minecraft.world.level.block.Blocks.FERN)
                    || atFeet.is(net.minecraft.world.level.block.Blocks.LARGE_FERN);
            if (!atFeet.isAir() && !replaceablePlant) mushroomPos = mushroomPos.above();
            if (replaceablePlant) ded.level().destroyBlock(mushroomPos, false, ded);
            var mushroom = net.minecraft.world.level.block.Blocks.BROWN_MUSHROOM.defaultBlockState();
            if (ded.level().getBlockState(mushroomPos).isAir()
                    && mushroom.canSurvive(ded.level(), mushroomPos)) {
                ded.level().setBlock(mushroomPos, mushroom, 3);
            }
            mushroomCooldown = DedConfig.MUSHROOM_COOLDOWN_TICKS;
        }

        // Выбирает новую точку и неторопливо гуляет вокруг места появления.
        if (idleWanderTicks > 0) idleWanderTicks--;
        if (idleWanderTarget == null || idleWanderTicks <= 0
                || ded.blockPosition().distSqr(idleWanderTarget) <= 2.25
                || ded.getNavigation().isDone()) {
            idleWanderTicks = DedConfig.IDLE_WANDER_INTERVAL_TICKS;
            BlockPos origin = ded.blockPosition();
            for (int attempt = 0; attempt < 8; attempt++) {
                BlockPos candidate = origin.offset(
                        ded.getRandom().nextInt(DedConfig.IDLE_WANDER_RADIUS * 2 + 1) - DedConfig.IDLE_WANDER_RADIUS,
                        0,
                        ded.getRandom().nextInt(DedConfig.IDLE_WANDER_RADIUS * 2 + 1) - DedConfig.IDLE_WANDER_RADIUS);
                if (ded.level().getBlockState(candidate).isAir()
                        && ded.level().getBlockState(candidate.above()).isAir()
                        && ded.level().getBlockState(candidate.below()).isFaceSturdy(ded.level(), candidate.below(), Direction.UP)) {
                    idleWanderTarget = candidate.immutable();
                    break;
                }
            }
        }
        if (idleWanderTarget != null) {
            ded.getNavigation().moveTo(idleWanderTarget.getX() + 0.5, idleWanderTarget.getY(),
                    idleWanderTarget.getZ() + 0.5, DedConfig.IDLE_WANDER_SPEED);
        }
    }

    /** Проверяет, находится ли Дед за спиной игрока, и бросает splash-зелье яда. */
    private boolean tryThrowPoisonPotion(Player player) {
        if (poisonPotionCooldown > 0 || !(ded.level() instanceof ServerLevel serverLevel)) return false;
        Vec3 look = player.getLookAngle();
        Vec3 toDed = ded.position().subtract(player.position());
        Vec3 flatLook = new Vec3(look.x, 0.0, look.z);
        Vec3 flatToDed = new Vec3(toDed.x, 0.0, toDed.z);
        if (flatLook.lengthSqr() < 0.001 || flatToDed.lengthSqr() < 0.001) return false;
        double distanceSqr = flatToDed.lengthSqr();
        if (distanceSqr < DedConfig.POISON_MIN_DISTANCE * DedConfig.POISON_MIN_DISTANCE
                || distanceSqr > DedConfig.POISON_MAX_DISTANCE * DedConfig.POISON_MAX_DISTANCE
                || flatLook.normalize().dot(flatToDed.normalize()) > DedConfig.POISON_BEHIND_DOT) return false;
        if (ded.getRandom().nextInt(DedConfig.POISON_CHANCE_PER_TICK) != 0) return false;

        if (!throwPoisonPotionAt(player, serverLevel)) return false;
        poisonPotionCooldown = DedConfig.POISON_COOLDOWN_TICKS;
        return true;
    }

    /** Редкий одиночный выстрел зарядом ветра с большим интервалом между атаками. */
    private boolean tryThrowWindCharge(Player player) {
        if (windChargeCooldown > 0 || !(ded.level() instanceof ServerLevel serverLevel)) return false;
        double distanceSqr = ded.distanceToSqr(player);
        if (distanceSqr < 5.0 * 5.0 || distanceSqr > 20.0 * 20.0
                || !ded.hasLineOfSight(player)) return false;

        Vec3 aim = player.getEyePosition().add(player.getDeltaMovement().scale(3.0))
                .subtract(ded.getEyePosition());
        if (aim.lengthSqr() < 0.001) return false;
        WindCharge charge = new WindCharge(serverLevel, ded.getX(), ded.getY() + 1.15,
                ded.getZ(), aim.normalize());
        charge.setOwner(ded);
        charge.shoot(aim.x, aim.y + 0.10, aim.z, 1.35F, 0.0F);
        if (!serverLevel.addFreshEntity(charge)) return false;
        windChargeCooldown = DedConfig.WIND_CHARGE_MIN_COOLDOWN_TICKS
                + ded.getRandom().nextInt(DedConfig.WIND_CHARGE_COOLDOWN_VARIANCE_TICKS + 1);
        return true;
    }

    private boolean throwPoisonPotionAt(Player player, ServerLevel serverLevel) {
        ItemStack stack = new ItemStack(Items.SPLASH_POTION);
        stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.POISON));
        ThrownSplashPotion potion = new ThrownSplashPotion(serverLevel, ded, stack);
        Vec3 aim = player.getEyePosition().add(player.getDeltaMovement().scale(4.0))
                .subtract(potion.position());
        potion.shoot(aim.x, aim.y + 0.08, aim.z, DedConfig.POISON_THROW_SPEED,
                DedConfig.POISON_THROW_INACCURACY);
        return serverLevel.addFreshEntity(potion);
    }

    /** Ночью Дед преследует замеченного игрока и обстреливает его стрелами. */
    private void tickNightHunt() {
        if (!(ded.level() instanceof ServerLevel serverLevel)) return;
        Player player = ded.getTarget() instanceof Player found && found.isAlive() ? found : null;
        if (player == null) { ded.getNavigation().stop(); return; }
        ded.getLookControl().setLookAt(player, 50.0F, 50.0F);
        Vec3 delta = player.getEyePosition().subtract(ded.getEyePosition());
        double distance = delta.length();
        // Держит дистанцию для стрельбы: не подходит вплотную к игроку.
        if (distance > 16.0 && distance < DedConfig.FOLLOW_RANGE) {
            ded.getNavigation().moveTo(player, 0.85);
        } else if (distance < 10.0) {
            Vec3 away = ded.position().subtract(player.position());
            away = new Vec3(away.x, 0.0, away.z);
            if (away.lengthSqr() < 0.001) away = new Vec3(1.0, 0.0, 0.0);
            BlockPos retreat = BlockPos.containing(ded.position().add(away.normalize().scale(8.0)));
            navigateTo(retreat, 0.95);
        } else {
            ded.getNavigation().stop();
        }
        if (nightArrowCooldown > 0) nightArrowCooldown--;
        if (nightArrowCooldown <= 0 && distance <= DedConfig.FOLLOW_RANGE && ded.hasLineOfSight(player)) {
            net.minecraft.world.entity.projectile.arrow.Arrow arrow =
                    new net.minecraft.world.entity.projectile.arrow.Arrow(serverLevel, ded,
                            ded.getMainHandItem(), new ItemStack(Items.ARROW));
            Vec3 aim = player.getEyePosition().add(player.getDeltaMovement().scale(Math.min(1.5, distance * 0.08)))
                    .subtract(arrow.position());
            arrow.shoot(aim.x, aim.y + distance * 0.025, aim.z, 2.4F, 1.0F);
            if (serverLevel.addFreshEntity(arrow)) {
                
                nightArrowCooldown = 35;
            }
        }
    }

    /** Дед мчится к игроку после установки верстака, бросает яд и отступает. */
    private void tickWorkbenchAmbush() {
        if (!(ded.level() instanceof ServerLevel serverLevel)) return;
        Player target = ded.getWorkbenchAmbushTarget();
        if (target == null || !target.isAlive()) {
            ded.clearWorkbenchAmbush();
            ded.getNavigation().stop();
            return;
        }
        workbenchAmbushTicks++;
        ded.getLookControl().setLookAt(target, 40.0F, 40.0F);
        if (workbenchAmbushPhase == 0) {
            if (ded.distanceToSqr(target) > 7.0 * 7.0) {
                ded.getNavigation().moveTo(target, 1.35);
                return;
            }
            ded.getNavigation().stop();
            throwPoisonPotionAt(target, serverLevel);
            workbenchAmbushPhase = 1;
            workbenchAmbushTicks = 0;
            Vec3 away = ded.position().subtract(target.position());
            away = new Vec3(away.x, 0.0, away.z);
            if (away.lengthSqr() < 0.001) away = new Vec3(1.0, 0.0, 0.0);
            away = away.normalize();
            workbenchRetreatTarget = BlockPos.containing(ded.position().add(away.scale(9.0)));
        } else {
            if (workbenchRetreatTarget != null) {
                navigateTo(workbenchRetreatTarget, DedConfig.FSM_MOVE_SPEED * 1.25);
            }
            if (workbenchAmbushTicks >= 80 || ded.distanceToSqr(target) >= 9.0 * 9.0) {
                ded.clearWorkbenchAmbush();
                ded.getNavigation().stop();
                workbenchAmbushPhase = 0;
                workbenchRetreatTarget = null;
                stateTicks = 0;
            }
        }
    }

    /** Возвращает ближайший блок, где освещённость превышает допустимый порог. */
    private BlockPos findNearbyBrightSpot() {
        // Проверяем блоковый свет, а не суммарную освещённость: дневное небо
        // не должно заставлять Деда бесконечно убегать на открытой местности.
        if (brightScanCooldown > 0) {
            brightScanCooldown--;
            if (cachedBrightSpot != null
                    && ded.blockPosition().distSqr(cachedBrightSpot) <= Math.pow(DedConfig.LIGHT_AVOID_RADIUS + 1.0, 2)
                    && ded.level().getBrightness(LightLayer.BLOCK, cachedBrightSpot) > DedConfig.MAX_SAFE_LIGHT_LEVEL) {
                return cachedBrightSpot;
            }
            if (cachedBrightSpot == null) return null;
        }

        brightScanCooldown = 5;
        BlockPos origin = ded.blockPosition();
        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        int radius = (int) Math.ceil(DedConfig.LIGHT_AVOID_RADIUS);
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x * x + y * y + z * z > radius * radius) continue;
                    BlockPos pos = origin.offset(x, y, z);
                    if (ded.level().getBrightness(LightLayer.BLOCK, pos) <= DedConfig.MAX_SAFE_LIGHT_LEVEL) continue;
                    double distance = origin.distSqr(pos);
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = pos.immutable();
                    }
                }
            }
        }
        cachedBrightSpot = nearest;
        return nearest;
    }

    /** Проверяем направление взгляда и прямую видимость: стены не должны «замораживать» Деда. */
    private boolean isPlayerLookingAtDed(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 target = ded.position().add(0.0, ded.getBbHeight() * 0.65, 0.0);
        Vec3 toDed = target.subtract(eye);
        if (toDed.lengthSqr() < 0.0001) return true;
        if (player.getLookAngle().dot(toDed.normalize()) < DedConfig.LOOK_DOT_THRESHOLD) {
            return false;
        }

        HitResult sight = ded.level().clip(new ClipContext(
                eye, target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return sight.getType() == HitResult.Type.MISS;
    }

    private void tickHiding(Player player) {
        // Поиск стволов дорогой: повторяем его по таймеру, даже если укрытие пока не найдено.
        rescanTicks++;
        if (rescanTicks >= DedConfig.FSM_RESCAN_TICKS) {
            rescanTicks = 0;
            BlockPos currentHide = ded.getHidingPosition();
            if (currentHide == null || !isSafeStandingSpot(currentHide)
                    || Math.sqrt(currentHide.distToCenterSqr(player.position())) > DedConfig.PEEK_MAX_DISTANCE
                    || Math.sqrt(currentHide.distToCenterSqr(player.position())) < DedConfig.PEEK_MIN_DISTANCE) {
                findAndSetHidingSpot(player, DedConfig.PEEK_MIN_DISTANCE, DedConfig.PEEK_MAX_DISTANCE);
            }
        }

        BlockPos hide = ded.getHidingPosition();
        if (hide == null) {
            // Если деревьев поблизости нет, не бежим на игрока: медленно смещаемся в тень.
            return;
        }

        if (ded.blockPosition().distSqr(hide) > 3.0) {
            navigateTo(hide, DedConfig.FSM_MOVE_SPEED);
        } else if (stateTicks >= DedConfig.PEEK_WAIT_TICKS) {
            ded.setDedState(DedPritykaEntity.State.PEERING);
            stateTicks = 0;
        }
    }

    /** Подглядывает из-за ствола и ждёт, пока игрок отвернётся или уйдёт дальше. */
    private void tickPeering(Player player) {
        ded.getNavigation().stop();
        ded.setDeltaMovement(Vec3.ZERO);
        ded.getLookControl().setLookAt(player, 90.0F, 35.0F);

        if (ded.distanceToSqr(player) > DedConfig.PEEK_MAX_DISTANCE * DedConfig.PEEK_MAX_DISTANCE
                || stateTicks >= DedConfig.PEEK_WAIT_TICKS * 2) {
            ded.setDedState(DedPritykaEntity.State.STALKING);
            stateTicks = 0;
        }
    }

    /** Ищет следующий ствол на краю радиуса наблюдения и перебегает к нему. */
    private void tickStalking(Player player) {
        if (stateTicks == 1) {
            rescanTicks = DedConfig.FSM_RESCAN_TICKS;
        }
        if (ded.getHidingPosition() == null || ded.blockPosition().distSqr(ded.getHidingPosition()) <= 3.0) {
            rescanTicks++;
            if (rescanTicks >= DedConfig.FSM_RESCAN_TICKS) {
                rescanTicks = 0;
                findAndSetHidingSpot(player, DedConfig.PEEK_MIN_DISTANCE, DedConfig.PEEK_MAX_DISTANCE);
            }
        }

        BlockPos hide = ded.getHidingPosition();
        if (hide != null) {
            navigateTo(hide, DedConfig.FSM_MOVE_SPEED);
            if (ded.blockPosition().distSqr(hide) <= 3.0) {
                ded.setDedState(DedPritykaEntity.State.HIDING);
                stateTicks = 0;
            }
        } else {
            ded.setDedState(DedPritykaEntity.State.HIDING);
            stateTicks = 0;
        }
    }

    /** Безопасное направление отхода при совпавших координатах Деда и игрока. */
    private Vec3 directionAwayFrom(Player player) {
        Vec3 away = ded.position().subtract(player.position());
        away = new Vec3(away.x, 0.0, away.z);
        if (away.lengthSqr() < 0.0001) {
            away = new Vec3(ded.getRandom().nextBoolean() ? 1.0 : -1.0, 0.0,
                    ded.getRandom().nextBoolean() ? 1.0 : -1.0);
        }
        return away.normalize();
    }

    private boolean isRepelledByTotem(Player player) {
        return player.getMainHandItem().is(PritykaItems.REPULSION_TOTEM)
                || player.getOffhandItem().is(PritykaItems.REPULSION_TOTEM);
    }

    private void beginAttack() {
        ded.level().playSound(null, ded.blockPosition(), PritykaSounds.ATTACK, SoundSource.HOSTILE, 1.4F, 0.85F);
        ded.setDedState(DedPritykaEntity.State.ATTACK);
        stateTicks = 0;
        hitApplied = false;
        ded.getNavigation().stop();
    }

    /** Рывок длится секунду; удар применяется один раз в момент наскока. */
    private void tickAttack(Player player) {
        ded.getLookControl().setLookAt(player, 180.0F, 90.0F);

        // Оберег может прервать наскок до нанесения урона, даже если игрок
        // достал его уже после начала атаки.
        if (!hitApplied && isRepelledByTotem(player)
                && ded.distanceToSqr(player) < DedConfig.TOTEM_KEEP_DISTANCE * DedConfig.TOTEM_KEEP_DISTANCE) {
            ded.setDedState(DedPritykaEntity.State.FLEE);
            stateTicks = 0;
            ded.getNavigation().stop();
            Vec3 away = directionAwayFrom(player);
            ded.setDeltaMovement(away.x * DedConfig.FSM_MOVE_SPEED * 1.4, 0.12,
                    away.z * DedConfig.FSM_MOVE_SPEED * 1.4);
            return;
        }

        Vec3 direction = player.position().subtract(ded.position());
        direction = new Vec3(direction.x, 0.0, direction.z);
        if (direction.lengthSqr() < 0.0001) direction = new Vec3(1.0, 0.0, 0.0);
        direction = direction.normalize();

        if (stateTicks <= DedConfig.ATTACK_BOOST_TICKS) {
            ded.setDeltaMovement(direction.x * DedConfig.ATTACK_BOOST_SPEED,
                    DedConfig.ATTACK_JUMP_POWER,
                    direction.z * DedConfig.ATTACK_BOOST_SPEED);
        }

        // Проверяем контакт на каждом тике наскока, а не в одной поздней точке:
        // при высокой скорости Дед мог пролетать мимо игрока до ATTACK_HIT_TICK.
        // Радиус оставляет небольшой запас для рассинхронизации серверных позиций.
        if (!hitApplied && stateTicks >= 2
                && ded.level() instanceof ServerLevel serverLevel
                && (ded.getBoundingBox().inflate(0.75).intersects(player.getBoundingBox())
                    || ded.distanceToSqr(player) <= DedConfig.ATTACK_HIT_DISTANCE * DedConfig.ATTACK_HIT_DISTANCE)) {
            float damage = (float) (player.getMaxHealth() * DedConfig.ATTACK_DAMAGE_HEALTH_FRACTION);
            var damageSource = ded.damageSources().mobAttack(ded);
            if (player.hurtServer(serverLevel, damageSource, damage)) {
                hitApplied = true;
                player.knockback(DedConfig.ATTACK_KNOCKBACK, -direction.x, -direction.z,
                        damageSource, damage);
            }
        }

        if (stateTicks >= DedConfig.ATTACK_BOOST_TICKS) {
            ded.setParachuteOpen(true);
            ded.setDedState(DedPritykaEntity.State.FLEE);
            stateTicks = 0;
            findAndSetHidingSpot(player, 2.0, DedConfig.HIDE_SEARCH_RADIUS);
        }
    }

    /** Гигант подходит к дому, останавливается для взмаха руками, затем отходит. */
    private void tickGiantRampage() {
        BlockPos bed = ded.getGiantGrowthBed();
        if (bed == null) return;
        ded.setDedState(DedPritykaEntity.State.SABOTAGE);
        int phase = ded.getGiantPhase();
        if (phase == 0 || phase == 2) {
            ded.getNavigation().stop();
            ded.setDeltaMovement(0.0, ded.getDeltaMovement().y, 0.0);
            return;
        }
        if (phase == 3) {
            lastGiantPosition = null;
            giantNoProgressTicks = 0;
            Vec3 away = ded.position().subtract(Vec3.atCenterOf(bed));
            away = new Vec3(away.x, 0.0, away.z);
            if (away.lengthSqr() < 0.001) away = new Vec3(1.0, 0.0, 0.0);
            BlockPos retreat = BlockPos.containing(Vec3.atCenterOf(bed).add(away.normalize().scale(14.0)));
            navigateTo(retreat, DedConfig.FSM_MOVE_SPEED);
            return;
        }
        if (phase == 1) {
            Vec3 current = ded.position();
            if (lastGiantPosition != null && current.distanceToSqr(lastGiantPosition) < 0.04) {
                giantNoProgressTicks++;
            } else {
                giantNoProgressTicks = 0;
            }
            lastGiantPosition = current;
            double distance = ded.distanceToSqr(bed.getX() + 0.5, bed.getY(), bed.getZ() + 0.5);
            if (distance > 25.0) {
                if (giantStepSoundCooldown > 0) giantStepSoundCooldown--;
                if (giantStepSoundCooldown <= 0) {
                    ded.level().playSound(null, ded.blockPosition(), PritykaSounds.GIANT_STEP,
                            SoundSource.NEUTRAL, 2.4F, 0.48F + ded.getRandom().nextFloat() * 0.12F);
                    giantStepSoundCooldown = 9;
                }
                navigateTo(bed, DedConfig.FSM_MOVE_SPEED * 1.15);

                // Увеличенный хитбокс иногда зажимает Деда под потолком или в стене.
                // Сначала пробуем подняться на ближайшее свободное место.
                if (giantNoProgressTicks >= 30 && (ded.horizontalCollision || ded.isInWall())) {
                    if (tryEscapeGiantBlockage()) {
                        giantNoProgressTicks = 0;
                        lastGiantPosition = ded.position();
                    }
                }
                // Если путь всё равно заблокирован, не зависаем навсегда у дома:
                // запускаем завершающую фазу, которая через 3 секунды разрушит постройку.
                if (giantNoProgressTicks >= 100) {
                    ded.getNavigation().stop();
                    ded.setGiantPhase(2);
                    giantNoProgressTicks = 0;
                    lastGiantPosition = null;
                }
            } else {
                ded.getNavigation().stop();
                ded.setDeltaMovement(Vec3.ZERO);
                ded.setGiantPhase(2);
                giantNoProgressTicks = 0;
                lastGiantPosition = null;
            }
        }
    }

    /** Ищет свободную позицию над/рядом с застрявшим гигантом и переносит его туда. */
    private boolean tryEscapeGiantBlockage() {
        Vec3 origin = ded.position();
        for (int dy = 1; dy <= 8; dy++) {
            for (int radius = 0; radius <= 2; radius++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                        Vec3 candidate = new Vec3(
                                Math.floor(origin.x) + 0.5 + dx,
                                Math.floor(origin.y) + dy,
                                Math.floor(origin.z) + 0.5 + dz);
                        AABB movedBox = ded.getBoundingBox().move(candidate.subtract(origin));
                        if (ded.level().noCollision(ded, movedBox)) {
                            ded.getNavigation().stop();
                            ded.teleportAndKeepChunkLoaded(candidate.x, candidate.y, candidate.z);
                            ded.setDeltaMovement(Vec3.ZERO);
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /** Крадётся к дому, оставляет TNT у стены и немедленно уходит в укрытие. */
    private void tickSabotage(Player player) {
        BlockPos bed = ded.getSabotageBed();
        if (bed == null || !(ded.level().getBlockState(bed).getBlock() instanceof BedBlock)) {
            // Игрок мог сломать кровать, пока Дед добирался до дома: отменяем устаревшую цель.
            ded.clearSabotageBed();
            ded.setDedState(DedPritykaEntity.State.HIDING);
            stateTicks = 0;
            return;
        }

        if (ded.distanceToSqr(bed.getX() + 0.5, bed.getY(), bed.getZ() + 0.5)
                > DedConfig.SABOTAGE_START_DISTANCE * DedConfig.SABOTAGE_START_DISTANCE) {
            // Кровать отмечается менеджером в большом радиусе, но Дед не должен
            // бесконечно переключаться HIDING/SABOTAGE у слишком далёкой цели.
            ded.clearSabotageBed();
            ded.setDedState(DedPritykaEntity.State.HIDING);
            stateTicks = 0;
            return;
        }

        BlockPos plantSpot = DedSabotageManager.findTntPlacement(ded.level(), bed);
        if (plantSpot == null) {
            // Дом окружён блоками/светом — не ломаем постройки игрока ради установки TNT.
            return;
        }

        if (ded.blockPosition().distSqr(plantSpot) > DedConfig.SABOTAGE_APPROACH_DISTANCE
                * DedConfig.SABOTAGE_APPROACH_DISTANCE) {
            navigateTo(plantSpot, DedConfig.FSM_MOVE_SPEED);
            return;
        }

        if (DedSabotageManager.plantTnt(ded, plantSpot)) {
            // После первой установки динамита Дед довольно смеётся и удирает.
            ded.level().playSound(null, ded.blockPosition(), PritykaSounds.LAUGH,
                    SoundSource.NEUTRAL, 1.5F, 0.85F + ded.getRandom().nextFloat() * 0.15F);
            ded.clearSabotageBed();
            ded.setSabotageCooldown(DedConfig.SABOTAGE_MIN_INTERVAL_TICKS
                    + ded.getRandom().nextInt(DedConfig.SABOTAGE_MAX_INTERVAL_TICKS
                    - DedConfig.SABOTAGE_MIN_INTERVAL_TICKS + 1));
            ded.setDedState(DedPritykaEntity.State.FLEE);
            stateTicks = 0;
            findAndSetHidingSpot(player, 2.0, Math.min(8.0, DedConfig.HIDE_SEARCH_RADIUS));
            // Если рядом нет подходящего дерева, отходит лишь на несколько блоков,
            // а не получает бесконечный импульс в сторону от игрока.
            if (ded.getHidingPosition() == null) {
                Vec3 away = directionAwayFrom(player);
                ded.setHidingSpot(null, BlockPos.containing(ded.position().add(away.scale(7.0))));
            }
        }
    }

    /** После наскока Дед отскакивает от игрока и ищет ближайшее укрытие. */
    private void tickFlee(Player player) {
        // После атакующего прыжка Дед раскрывает лопух и медленно снижается.
        // Навигация временно отключена, чтобы путь не перебивал вертикальное торможение.
        if (ded.isParachuteOpen()) {
            if (!ded.onGround()) {
                ded.getNavigation().stop();
                Vec3 velocity = ded.getDeltaMovement();
                ded.setDeltaMovement(velocity.x * 0.985, Math.max(velocity.y, -0.035), velocity.z * 0.985);
                return;
            }
            // Сразу после касания земли лопух складывается, обычное бегство продолжается.
            ded.setParachuteOpen(false);
        }
        BlockPos hide = ded.getHidingPosition();
        if (hide == null || stateTicks == 1) {
            findAndSetHidingSpot(player, 2.0, DedConfig.HIDE_SEARCH_RADIUS);
            hide = ded.getHidingPosition();
        }

        if (hide != null) {
            navigateTo(hide, DedConfig.FSM_MOVE_SPEED * 1.2);
            if (ded.blockPosition().distSqr(hide) <= 4.0) {
                ded.setDedState(DedPritykaEntity.State.HIDING);
                stateTicks = 0;
                lookAwayTicks = 0;
                nextLookThreshold = randomLookThreshold();
                return;
            }
        } else {
            // Резервный отход по короткому маршруту вместо постоянного задания
            // скорости: это предотвращает разгон и улёт при повторных тиках.
            Vec3 away = directionAwayFrom(player);
            BlockPos retreat = BlockPos.containing(ded.position().add(away.scale(6.0)));
            navigateTo(retreat, DedConfig.FSM_MOVE_SPEED);
            if (ded.blockPosition().distSqr(retreat) <= 3.0) {
                ded.getNavigation().stop();
                ded.setDedState(DedPritykaEntity.State.HIDING);
                stateTicks = 0;
                return;
            }
        }

        if (stateTicks >= DedConfig.FLEE_MAX_TICKS) {
            ded.setDedState(DedPritykaEntity.State.HIDING);
            stateTicks = 0;
        }
    }

    /** Ищем бревно, а точку остановки ставим с противоположной от игрока стороны. */
    private void findAndSetHidingSpot(Player player, double minDistance, double maxDistance) {
        BlockPos origin = player.blockPosition();
        BlockPos bestTree = null;
        BlockPos bestHide = null;
        double bestScore = Double.MAX_VALUE;

        int radius = (int) Math.ceil(maxDistance);
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z > radius * radius) continue;
                for (int y = -4; y <= 4; y++) {
                    BlockPos log = origin.offset(x, y, z);
                    if (!ded.level().getBlockState(log).is(BlockTags.LOGS)) continue;

                    Vec3 away = new Vec3(log.getX() + 0.5 - player.getX(), 0.0,
                            log.getZ() + 0.5 - player.getZ());
                    if (away.lengthSqr() < 0.01) continue;
                    away = away.normalize();

                    BlockPos hide = BlockPos.containing(
                            log.getX() + 0.5 + away.x * DedConfig.TREE_HIDE_OFFSET,
                            log.getY(),
                            log.getZ() + 0.5 + away.z * DedConfig.TREE_HIDE_OFFSET
                    );
                    double distance = Math.sqrt(hide.distToCenterSqr(player.position()));
                    if (distance < minDistance || distance > maxDistance) continue;
                    if (!isSafeStandingSpot(hide)) continue;

                    // Проверяем полный хитбокс существа, а не только два блока по высоте.
                    AABB targetBox = ded.getBoundingBox().move(
                            hide.getX() + 0.5 - ded.getX(),
                            hide.getY() - ded.getY(),
                            hide.getZ() + 0.5 - ded.getZ());
                    if (!ded.level().noCollision(ded, targetBox)) continue;

                    // Укрытие должно действительно скрывать Деда: луч от глаз игрока
                    // к точке за стволом обязан встретить блок, а не проходить насквозь.
                    HitResult cover = ded.level().clip(new ClipContext(
                            player.getEyePosition(), Vec3.atCenterOf(hide),
                            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
                    if (!(cover instanceof BlockHitResult blockHit)
                            || !ded.level().getBlockState(blockHit.getBlockPos()).is(BlockTags.LOGS)) continue;

                    double score = Math.abs(distance - (minDistance + maxDistance) * 0.5)
                            + ded.distanceToSqr(hide.getX() + 0.5, hide.getY(), hide.getZ() + 0.5) * 0.025;
                    if (score < bestScore) {
                        bestScore = score;
                        bestTree = log;
                        bestHide = hide;
                    }
                }
            }
        }

        // Не сохраняем старую точку, если её дерево исчезло или нового укрытия нет.
        ded.setHidingSpot(bestTree, bestHide);
    }

    /** Не выбираем огонь и воздух над пустотой — укрытие должно быть устойчивым. */
    private boolean isSafeStandingSpot(BlockPos pos) {
        BlockState feet = ded.level().getBlockState(pos);
        BlockState head = ded.level().getBlockState(pos.above());
        BlockState floor = ded.level().getBlockState(pos.below());
        if (!feet.isAir() || !head.isAir()
                || !floor.isFaceSturdy(ded.level(), pos.below(), Direction.UP)) return false;
        // Учитываем свет от блоков, а не дневное небо: иначе днём Дед теряет все укрытия под деревьями.
        return ded.level().getBrightness(LightLayer.BLOCK, pos) <= DedConfig.MAX_SAFE_LIGHT_LEVEL;
    }

    /** Путь устанавливаем напрямую, чтобы не пересоздавать его каждый тик. */
    private void navigateTo(BlockPos pos, double speed) {
        PathNavigation navigation = ded.getNavigation();
        if (navigation.isDone() || navigation.getPath() == null
                || navigation.getPath().getTarget() == null
                || !navigation.getPath().getTarget().equals(pos)) {
            Path path = navigation.createPath(pos, 0);
            // В API Minecraft 26.3 прямой setPath заменён на moveTo(Path, speed).
            if (path != null) navigation.moveTo(path, speed);
        }
    }

    private int randomLookThreshold() {
        return DedConfig.LOOK_AWAY_MIN_TICKS
                + ded.getRandom().nextInt(DedConfig.LOOK_AWAY_MAX_TICKS - DedConfig.LOOK_AWAY_MIN_TICKS + 1);
    }
}
