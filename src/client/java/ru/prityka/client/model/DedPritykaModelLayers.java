package ru.prityka.client.model;

import net.minecraft.client.model.geom.ModelLayerLocation;
import ru.prityka.PritykaMod;

/** Идентификатор слоя геометрии модели Деда. */
public final class DedPritykaModelLayers {
    private DedPritykaModelLayers() {}

    public static final ModelLayerLocation MAIN =
            new ModelLayerLocation(PritykaMod.id("ded_prityka"), "main");
}
