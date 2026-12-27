package ru.prityka.client.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import ru.prityka.entity.DedPritykaEntity;

/** Клиентское состояние кадра; сюда позже добавятся флаги FSM и анимаций. */
public final class DedPritykaRenderState extends LivingEntityRenderState {
    /** Снимок серверного состояния для выбора клиентской позы модели. */
    public DedPritykaEntity.State dedState = DedPritykaEntity.State.HIDING;
    public boolean parachuteOpen;
    public int giantPhase;
    public boolean nightHunt;
}
