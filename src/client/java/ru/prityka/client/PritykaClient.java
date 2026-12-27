package ru.prityka.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import ru.prityka.client.model.DedPritykaModel;
import ru.prityka.client.model.DedPritykaModelLayers;
import ru.prityka.client.render.DedPritykaRenderer;
import ru.prityka.entity.DedEntityTypes;

/** Клиентская регистрация модели и рендера Деда. */
public final class PritykaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Регистрируем геометрию до создания рендерера.
        ModelLayerRegistry.registerModelLayer(
                DedPritykaModelLayers.MAIN,
                DedPritykaModel::createBodyLayer
        );
        EntityRenderers.register(DedEntityTypes.DED_PRITYKA, DedPritykaRenderer::new);
    }
}
