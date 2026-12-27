package ru.prityka.client.render;

import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import ru.prityka.PritykaMod;
import ru.prityka.client.model.DedPritykaModel;
import ru.prityka.client.state.DedPritykaRenderState;

/** Отдельный полностью emissive-слой: светятся только непрозрачные пиксели текстуры глаз. */
public final class DedPritykaEyesLayer extends EyesLayer<DedPritykaRenderState, DedPritykaModel> {
    private static final RenderType EYES = RenderTypes.eyes(
            PritykaMod.id("textures/entity/ded_prityka_eyes.png")
    );

    public DedPritykaEyesLayer(RenderLayerParent<DedPritykaRenderState, DedPritykaModel> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return EYES;
    }
}
