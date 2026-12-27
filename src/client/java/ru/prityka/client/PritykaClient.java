package ru.prityka.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import ru.prityka.entity.DedEntityTypes;

/** Клиентская регистрация модели и рендера Деда. */
public final class PritykaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(DedPritykaModel.LAYER, DedPritykaModel::createLayer);
        EntityRendererRegistry.register(DedEntityTypes.DED_PRITYKA, DedPritykaRenderer::new);
    }
}
