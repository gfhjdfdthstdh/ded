package ru.prityka;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.prityka.command.DedCommands;
import ru.prityka.entity.DedEntityTypes;
import ru.prityka.entity.DedSpawnRegistration;
import ru.prityka.entity.DedJoinSpawnManager;
import ru.prityka.config.DedConfig;
import ru.prityka.sabotage.DedSabotageManager;
import ru.prityka.item.PritykaItems;
import ru.prityka.sound.PritykaSounds;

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
        // Инициализируем регистрацию существа и его атрибутов до загрузки миров.
        DedEntityTypes.initialize();
        DedSpawnRegistration.initialize();
        DedJoinSpawnManager.initialize();
        DedCommands.initialize();
        PritykaItems.initialize();
        PritykaSounds.initialize();
        // Подписываемся на установку кроватей и серверный таймер TNT.
        DedSabotageManager.initialize();
        LOGGER.info("Дед Притыка проснулся. Теперь в лесу кто-то есть...");
    }
}
