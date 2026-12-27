package ru.prityka.entity;

import net.minecraft.world.entity.EntityType;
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

    private State dedState = State.HIDING;
    private net.minecraft.core.BlockPos hidingTree;
    private net.minecraft.core.BlockPos hidingPosition;
    private net.minecraft.core.BlockPos sabotageBed;
    private int sabotageCooldown;

    public State getDedState() { return dedState; }
    public void setDedState(State state) { this.dedState = state; }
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
        if (sabotageCooldown > 0) sabotageCooldown--;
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
                .add(Attributes.KNOCKBACK_RESISTANCE, DedConfig.KNOCKBACK_RESISTANCE);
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
