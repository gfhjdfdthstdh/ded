package ru.prityka.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import ru.prityka.PritykaMod;

/** Регистрация типа существа и его атрибутов в реестрах Minecraft. */
public final class DedEntityTypes {
    private DedEntityTypes() {}

    public static final ResourceKey<EntityType<?>> DED_PRITYKA_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, PritykaMod.id("ded_prityka"));

    public static final EntityType<DedPritykaEntity> DED_PRITYKA =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    DED_PRITYKA_KEY,
                    EntityType.Builder.<DedPritykaEntity>of(DedPritykaEntity::new, MobCategory.MONSTER)
                            // Хитбокс чуть шире игрока и заметно выше него.
                            .sized((float) ru.prityka.config.DedConfig.ENTITY_WIDTH, (float) ru.prityka.config.DedConfig.ENTITY_HEIGHT)
                            .clientTrackingRange(10)
                            .updateInterval(2)
                            .build(DED_PRITYKA_KEY)
            );

    /** Fabric регистрирует атрибуты отдельно от самого EntityType. */
    public static void initialize() {
        FabricDefaultAttributeRegistry.register(DED_PRITYKA, DedPritykaEntity.createAttributes());
    }
}
