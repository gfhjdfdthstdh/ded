package ru.prityka;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.prityka.config.DedConfig;

/** Главная точка входа мода «Дед Притыка». */
public final class PritykaMod implements ModInitializer {
    public static final String MOD_ID = "prityka";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Единый способ создавать идентификаторы ресурсов мода. */
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        DedConfig.validate();
        LOGGER.info("Дед Притыка: каркас мода загружен. Лес пока спокоен...");
    }
}
