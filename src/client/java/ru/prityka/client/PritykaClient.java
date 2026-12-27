package ru.prityka.client;

import net.fabricmc.api.ClientModInitializer;

/** Клиентская точка входа; регистрация модели и рендера будет добавлена на этапе сущности. */
public final class PritykaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Здесь подключаются модель, текстуры, анимации и emissive-слой глаз.
    }
}
