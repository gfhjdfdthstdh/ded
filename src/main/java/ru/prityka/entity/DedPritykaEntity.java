package ru.prityka.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import ru.prityka.config.DedConfig;

/**
 * Серверная сущность Деда Притыки.
 * На этом этапе здесь заданы тело, атрибуты и базовая реакция на игроков.
 * Сложное поведение будет вынесено в отдельные FSM Goals на следующем этапе.
 */
public final class DedPritykaEntity extends PathfinderMob {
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
    protected void registerGoals() {
        // Базовые цели нужны для тестирования появления и выбора игрока.
        // В FSM-этапе эти цели будут заменены собственными goal-классами.
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, (float) DedConfig.IDLE_LOOK_RANGE));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }
}
