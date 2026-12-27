package ru.prityka.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import ru.prityka.PritykaMod;
import ru.prityka.entity.DedPritykaEntity;

/** Подключает текстуру Placeholder 16x64 к модели Деда. */
public final class DedPritykaRenderer extends MobRenderer<DedPritykaEntity, LivingEntityRenderState, DedPritykaModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(PritykaMod.MOD_ID, "textures/entity/ded_prityka.png");

    public DedPritykaRenderer(EntityRendererProvider.Context context) {
        super(context, new DedPritykaModel(context.bakeLayer(DedPritykaModel.LAYER)), 0.55F);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
