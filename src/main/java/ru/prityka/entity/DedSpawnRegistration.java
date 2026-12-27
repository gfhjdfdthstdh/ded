package ru.prityka.entity;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import ru.prityka.config.DedConfig;

/**
 * Регистрация естественного появления Деда.
 * Выбираем лесные и таёжные биомы, вес низкий, группа всегда одиночная.
 * Проверка яркости запрещает появление при свете выше безопасного порога.
 */
public final class DedSpawnRegistration {
    private DedSpawnRegistration() {}

    public static void initialize() {
        SpawnPlacements.register(
                DedEntityTypes.DED_PRITYKA,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos) <= DedConfig.MAX_SAFE_LIGHT_LEVEL
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_FOREST),
                MobCategory.MONSTER,
                DedEntityTypes.DED_PRITYKA,
                2,
                1,
                1
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_TAIGA),
                MobCategory.MONSTER,
                DedEntityTypes.DED_PRITYKA,
                2,
                1,
                1
        );
    }
}
