package ru.prityka.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import ru.prityka.PritykaMod;

/** Сутулая фигура с длинными руками и тяжёлыми сапогами. */
public final class DedPritykaModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(PritykaMod.MOD_ID, "ded_prityka"), "main");

    public DedPritykaModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.offset(0, 0, 0));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16).addBox(-4, -6, -2, 8, 12, 4), PartPose.offset(0, 6, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, -2, -1.5F, 3, 14, 3), PartPose.offset(5, 1, 0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, -2, -1.5F, 3, 14, 3), PartPose.offset(-5, 1, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 48).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(2, 12, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 48).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(-2, 12, 0));
        return LayerDefinition.create(mesh, 16, 64);
    }
}
