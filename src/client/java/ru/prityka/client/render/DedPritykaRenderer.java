package ru.prityka.client.render;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import ru.prityka.PritykaMod;
import ru.prityka.client.model.DedPritykaModel;
import ru.prityka.client.model.DedPritykaModelLayers;
import ru.prityka.client.state.DedPritykaRenderState;
import ru.prityka.entity.DedPritykaEntity;

/** Рендерер привязывает кодовую модель и текстуру к серверной сущности. */
public final class DedPritykaRenderer extends MobRenderer<DedPritykaEntity, DedPritykaRenderState, DedPritykaModel> {
    private static final Identifier TEXTURE =
            PritykaMod.id("textures/entity/ded_prityka.png");

    public DedPritykaRenderer(EntityRendererProvider.Context context) {
        super(context, new DedPritykaModel(context.bakeLayer(DedPritykaModelLayers.MAIN)), 0.55F);
        // Глаза рендерятся отдельным слоем с полноярким свечением.
        this.addLayer(new DedPritykaEyesLayer(this));
    }

    @Override
    public DedPritykaRenderState createRenderState() {
        return new DedPritykaRenderState();
    }

    @Override
    public void extractRenderState(DedPritykaEntity entity, DedPritykaRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.dedState = entity.getDedState();
        state.parachuteOpen = entity.isParachuteOpen();
        state.giantPhase = entity.getGiantPhase();
        state.nightHunt = entity.isNightHunt();
    }

    @Override
    public Identifier getTextureLocation(DedPritykaRenderState state) {
        return TEXTURE;
    }
}
