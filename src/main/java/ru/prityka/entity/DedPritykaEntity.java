package ru.prityka.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import ru.prityka.ai.DedPritykaFsmGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import ru.prityka.config.DedConfig;
import net.minecraft.sounds.SoundEvent;
import ru.prityka.sound.PritykaSounds;

/**
 * Серверная сущность Деда Притыки.
 * На этом этапе здесь заданы тело, атрибуты и базовая реакция на игроков.
 * Сложное поведение будет вынесено в отдельные FSM Goals на следующем этапе.
 */
public final class DedPritykaEntity extends PathfinderMob {
    /** Состояние FSM хранится на серверной сущности; Goal меняет его по условиям мира. */
    public enum State { HIDING, PEERING, STALKING, ATTACK, FLEE, SABOTAGE }

    private static final EntityDataAccessor<Integer> DATA_DED_STATE =
            SynchedEntityData.defineId(DedPritykaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_PARACHUTE_OPEN =
            SynchedEntityData.defineId(DedPritykaEntity.class, EntityDataSerializers.BOOLEAN);
    private net.minecraft.core.BlockPos hidingTree;
    private net.minecraft.core.BlockPos hidingPosition;
    private net.minecraft.core.BlockPos sabotageBed;
    private int sabotageCooldown;
    private net.minecraft.core.BlockPos giantGrowthBed;
    private int giantGrowthTicks;
    private boolean giantSmashDone;
    private int giantPhase;
    private int giantPhaseTicks;
    private Player workbenchAmbushTarget;
    private int forcedChunkX = Integer.MIN_VALUE;
    private int forcedChunkZ = Integer.MIN_VALUE;
    private static final EntityDataAccessor<Boolean> DATA_NIGHT_HUNT =
            SynchedEntityData.defineId(DedPritykaEntity.class, EntityDataSerializers.BOOLEAN);

    public void beginWorkbenchAmbush(Player player) {
        if (player != null && player.isAlive() && !isGrowingGiant()) {
            workbenchAmbushTarget = player;
            setDedState(State.ATTACK);
            getNavigation().stop();
        }
    }
    public Player getWorkbenchAmbushTarget() { return workbenchAmbushTarget; }
    public void clearWorkbenchAmbush() { workbenchAmbushTarget = null; }
    public boolean isNightHunt() { return this.entityData.get(DATA_NIGHT_HUNT); }

    /** Keep the chunk containing Ded loaded while the player is far away. */
    public void keepCurrentChunkLoaded() {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel serverLevel)) return;
        setPersistenceRequired();
        int chunkX = chunkPosition().x();
        int chunkZ = chunkPosition().z();
        if (forcedChunkX == chunkX && forcedChunkZ == chunkZ) return;
        if (forcedChunkX != Integer.MIN_VALUE) serverLevel.setChunkForced(forcedChunkX, forcedChunkZ, false);
        serverLevel.setChunkForced(chunkX, chunkZ, true);
        forcedChunkX = chunkX;
        forcedChunkZ = chunkZ;
    }

    /** Teleport while moving the forced chunk ticket with the entity. */
    public void teleportAndKeepChunkLoaded(double x, double y, double z) {
        teleportTo(x, y, z);
        keepCurrentChunkLoaded();
    }

    public State getDedState() {
        int ordinal = this.entityData.get(DATA_DED_STATE);
        State[] states = State.values();
        return ordinal >= 0 && ordinal < states.length ? states[ordinal] : State.HIDING;
    }

    public void setDedState(State state) {
        if (state != null) this.entityData.set(DATA_DED_STATE, state.ordinal());
    }

    public boolean isParachuteOpen() { return this.entityData.get(DATA_PARACHUTE_OPEN); }
    public void setParachuteOpen(boolean open) { this.entityData.set(DATA_PARACHUTE_OPEN, open); }
    public boolean isGrowingGiant() { return giantGrowthBed != null; }
    public int getGiantPhase() { return giantPhase; }
    public int getGiantPhaseTicks() { return giantPhaseTicks; }
    public net.minecraft.core.BlockPos getGiantGrowthBed() { return giantGrowthBed; }
    public void setGiantPhase(int phase) { giantPhase = phase; giantPhaseTicks = 0; }
    public void beginGiantGrowth(net.minecraft.core.BlockPos bed) {
        giantGrowthBed = bed.immutable(); giantGrowthTicks = 0; giantSmashDone = false;
        giantPhase = 0; giantPhaseTicks = 0;
        setParachuteOpen(false); setDedState(State.SABOTAGE); getNavigation().stop();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DED_STATE, State.HIDING.ordinal());
        builder.define(DATA_PARACHUTE_OPEN, false);
        builder.define(DATA_NIGHT_HUNT, false);
    }
    public net.minecraft.core.BlockPos getHidingTree() { return hidingTree; }
    public net.minecraft.core.BlockPos getHidingPosition() { return hidingPosition; }
    public net.minecraft.core.BlockPos getSabotageBed() { return sabotageBed; }
    public void setSabotageBed(net.minecraft.core.BlockPos pos) { this.sabotageBed = pos; }
    public void clearSabotageBed() { this.sabotageBed = null; }
    public int getSabotageCooldown() { return sabotageCooldown; }
    public void setSabotageCooldown(int ticks) { this.sabotageCooldown = ticks; }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) keepCurrentChunkLoaded();
        if (sabotageCooldown > 0) sabotageCooldown--;
        if (!level().isClientSide()) {
            long time = level().getOverworldClockTime() % 24000L;
            boolean night = time >= 13000L && time < 23000L;
            if (isNightHunt() != night) {
                this.entityData.set(DATA_NIGHT_HUNT, night);
                var scaleAttribute = getAttribute(Attributes.SCALE);
                if (scaleAttribute != null) scaleAttribute.setBaseValue(night ? 1.15 : 1.0);
                setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
                        night ? new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOW)
                                : net.minecraft.world.item.ItemStack.EMPTY);
            }
        }
        if (giantGrowthBed != null && !level().isClientSide()) {
            giantGrowthTicks++;
            giantPhaseTicks++;
            var scale = getAttribute(Attributes.SCALE);
            if (giantPhase == 0) {
                double progress = Math.min(1.0, giantGrowthTicks / 240.0);
                if (scale != null) scale.setBaseValue(1.0 + 3.5 * progress);
                if (giantGrowthTicks >= 240) setGiantPhase(1);
            } else if (giantPhase == 2 && giantPhaseTicks >= 60 && !giantSmashDone) {
                giantSmashDone = true;
                ru.prityka.sabotage.DedSabotageManager.smashHouse(this, giantGrowthBed);
                setGiantPhase(3);
            } else if (giantPhase == 3) {
                double progress = Math.min(1.0, giantPhaseTicks / (double) DedConfig.GIANT_SHRINK_TICKS);
                if (scale != null) scale.setBaseValue(4.5 - 3.5 * progress);
                if (giantPhaseTicks >= DedConfig.GIANT_SHRINK_TICKS) {
                    if (scale != null) scale.setBaseValue(1.0);
                    giantGrowthBed = null; giantGrowthTicks = 0; giantSmashDone = false;
                    giantPhase = 0; giantPhaseTicks = 0;
                    setDedState(State.HIDING);
                }
            }
        }
    }
    public void setHidingSpot(net.minecraft.core.BlockPos tree, net.minecraft.core.BlockPos position) {
        this.hidingTree = tree;
        this.hidingPosition = position;
    }

    public DedPritykaEntity(EntityType<? extends DedPritykaEntity> type, Level level) {
        super(type, level);
    }

    /** Базовые характеристики: Дед живучий, быстрый и опасный вблизи. */
    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, DedConfig.MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, DedConfig.MOVEMENT_SPEED)
                .add(Attributes.ATTACK_DAMAGE, DedConfig.BASE_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, DedConfig.FOLLOW_RANGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, DedConfig.KNOCKBACK_RESISTANCE)
                .add(Attributes.SCALE, 1.0);
    }

    // Вертикальный наскок — часть анимации атаки; падение после него
    // не должно наносить Деду урон и запускать бесконечные самоповреждения.
    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier,
                                   net.minecraft.world.damagesource.DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() { return PritykaSounds.AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) { return PritykaSounds.ATTACK; }

    @Override
    protected SoundEvent getDeathSound() { return PritykaSounds.AFTER_EXPLOSION; }

    @Override
    protected void registerGoals() {
        // Единственная управляющая Goal реализует переходы FSM и собственную атаку.
        this.goalSelector.addGoal(1, new DedPritykaFsmGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }
}
