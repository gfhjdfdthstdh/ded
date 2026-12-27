package ru.prityka.item;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import ru.prityka.PritykaMod;

/** Регистрация предметов мода. Все свойства задаются здесь, чтобы предметы легко расширять. */
public final class PritykaItems {
    private PritykaItems() {}

    public static final Item CURSED_LOG = register("cursed_log", new Item(
            new Item.Properties().setId(ResourceKey.create(Registries.ITEM, PritykaMod.id("cursed_log")))
    ));

    public static final Item REPULSION_TOTEM = register("repulsion_totem", new Item(
            new Item.Properties().stacksTo(1)
                    .setId(ResourceKey.create(Registries.ITEM, PritykaMod.id("repulsion_totem")))
    ));

    private static Item register(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, PritykaMod.id(name), item);
    }

    /** Вызов нужен для гарантированной инициализации статических полей до загрузки мира. */
    public static void initialize() {}
}
