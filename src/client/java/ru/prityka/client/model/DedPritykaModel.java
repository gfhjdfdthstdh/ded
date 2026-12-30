package ru.prityka.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import ru.prityka.client.state.DedPritykaRenderState;

/**
 * Скелетная модель Деда Притыки.
 *
 * UV atlas: 64x64. Все основные материалы разнесены по отдельным зонам:
 * кожа/лицо (0,0), волосы и борода (32,0), рубаха (0,24),
 * руки (20,24), штаны (40,24), ботинки (0,48), лопух (32,48).
 */
public final class DedPritykaModel extends EntityModel<DedPritykaRenderState> {
    private final ModelPart head, body, leftArm, rightArm, leftLeg, rightLeg, parachute, jaw;

    public DedPritykaModel(ModelPart root) {
        super(root);
        head = root.getChild("head");
        body = root.getChild("body");
        leftArm = root.getChild("left_arm");
        rightArm = root.getChild("right_arm");
        leftLeg = root.getChild("left_leg");
        rightLeg = root.getChild("right_leg");
        parachute = root.getChild("parachute");
        jaw = head.getChild("jaw");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Torso: narrow waist, sloped shoulders, forward-hunched silhouette.
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-2.15F, -5.0F, -1.65F, 4.3F, 11.5F, 3.3F)
                        .texOffs(0, 39).addBox(-1.65F, 4.8F, -1.4F, 3.3F, 2.4F, 2.8F)
                        // ragged hem
                        .texOffs(15, 39).addBox(-2.2F, 5.7F, -1.72F, 4.4F, 1.0F, 3.45F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 1.25F, 0.34F, 0.0F, 0.0F));

        // Oversized, slightly forward-tilted square head.
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.2F, -7.5F, -4.0F, 8.4F, 8.8F, 8.0F)
                        // temples and sparse grey hair
                        .texOffs(32, 0).addBox(-4.65F, -6.5F, -1.8F, 1.0F, 3.4F, 3.2F)
                        .texOffs(32, 0).addBox(3.65F, -6.5F, -1.8F, 1.0F, 3.4F, 3.2F)
                        .texOffs(32, 8).addBox(-3.7F, -8.0F, -1.0F, 7.4F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, -2.0F, 0.10F, 0.0F, 0.10F));

        // Deep-set sockets, eyelids, pupils and a long angular nose.
        head.addOrReplaceChild("brows",
                CubeListBuilder.create().texOffs(20, 0)
                        .addBox(-3.0F, -4.95F, -4.12F, 2.35F, 0.65F, 0.30F)
                        .addBox(0.65F, -4.95F, -4.12F, 2.35F, 0.65F, 0.30F),
                PartPose.ZERO);
        head.addOrReplaceChild("eye_sockets",
                CubeListBuilder.create().texOffs(20, 2)
                        .addBox(-2.85F, -4.55F, -4.13F, 2.05F, 1.55F, 0.26F)
                        .addBox(0.80F, -4.55F, -4.13F, 2.05F, 1.55F, 0.26F),
                PartPose.ZERO);
        head.addOrReplaceChild("eyes",
                CubeListBuilder.create().texOffs(20, 6)
                        .addBox(-2.45F, -4.25F, -4.30F, 1.35F, 0.82F, 0.18F)
                        .addBox(1.10F, -4.25F, -4.30F, 1.35F, 0.82F, 0.18F),
                PartPose.ZERO);
        head.addOrReplaceChild("pupils",
                CubeListBuilder.create().texOffs(27, 6)
                        .addBox(-1.95F, -4.20F, -4.42F, 0.42F, 0.72F, 0.12F)
                        .addBox(1.55F, -4.20F, -4.42F, 0.42F, 0.72F, 0.12F),
                PartPose.ZERO);
        head.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(20, 9)
                        .addBox(-0.75F, -3.8F, -4.35F, 1.5F, 2.35F, 1.35F),
                PartPose.ZERO);
        head.addOrReplaceChild("mouth",
                CubeListBuilder.create().texOffs(20, 13)
                        .addBox(-1.45F, -1.65F, -4.18F, 2.9F, 0.9F, 0.30F)
                        .texOffs(20, 15).addBox(-1.20F, -1.67F, -4.35F, 2.4F, 0.24F, 0.12F),
                PartPose.ZERO);
        head.addOrReplaceChild("cheeks",
                CubeListBuilder.create().texOffs(32, 12)
                        .addBox(-3.45F, -2.65F, -3.95F, 1.0F, 1.5F, 0.25F)
                        .addBox(2.45F, -2.65F, -3.95F, 1.0F, 1.5F, 0.25F),
                PartPose.ZERO);

        jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(32, 16)
                        .addBox(-1.35F, -0.75F, -3.8F, 2.7F, 0.8F, 0.8F),
                PartPose.ZERO);

        // Separate, layered beard: broad at the chin and tapering to a ragged point.
        head.addOrReplaceChild("beard",
                CubeListBuilder.create().texOffs(32, 20)
                        .addBox(-2.7F, -0.2F, -3.7F, 5.4F, 3.4F, 2.5F)
                        .texOffs(44, 20).addBox(-2.15F, 2.5F, -3.5F, 4.3F, 3.5F, 2.2F)
                        .texOffs(44, 28).addBox(-1.35F, 5.3F, -3.25F, 2.7F, 2.2F, 1.8F),
                PartPose.ZERO);

        body.addOrReplaceChild("rope_belt",
                CubeListBuilder.create().texOffs(20, 40)
                        .addBox(-2.35F, 1.7F, -1.95F, 4.7F, 0.55F, 3.9F)
                        .addBox(-0.8F, 2.0F, -2.05F, 0.45F, 2.4F, 0.45F),
                PartPose.ZERO);

        // Long, narrow arms: elbows sit low and hands reach below the knees.
        PartDefinition leftArm = root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(20, 24)
                        .addBox(-0.43F, 0.0F, -0.38F, 0.86F, 8.5F, 0.76F),
                PartPose.offsetAndRotation(-2.0F, 7.2F, 0.0F, 0.0F, 0.0F, 0.48F));
        PartDefinition leftForearm = leftArm.addOrReplaceChild("left_forearm",
                CubeListBuilder.create().texOffs(24, 24)
                        .addBox(-0.34F, 0.0F, -0.30F, 0.68F, 10.5F, 0.60F),
                PartPose.offsetAndRotation(-0.02F, 8.0F, 0.0F, 0.0F, 0.0F, -0.35F));
        addHand(leftForearm, "left_hand", true);

        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(20, 24)
                        .addBox(-0.43F, 0.0F, -0.38F, 0.86F, 8.5F, 0.76F),
                PartPose.offsetAndRotation(2.0F, 7.2F, 0.0F, 0.0F, 0.0F, -0.48F));
        PartDefinition rightForearm = rightArm.addOrReplaceChild("right_forearm",
                CubeListBuilder.create().texOffs(24, 24)
                        .addBox(-0.34F, 0.0F, -0.30F, 0.68F, 10.5F, 0.60F),
                PartPose.offsetAndRotation(0.02F, 8.0F, 0.0F, 0.0F, 0.0F, 0.35F));
        addHand(rightForearm, "right_hand", false);

        // Thin legs; the boots are deliberately broad, tall and heavy.
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(40, 32)
                        .addBox(-0.52F, 0.0F, -0.46F, 1.04F, 6.0F, 0.92F),
                PartPose.offset(-1.0F, 17.0F, 0.0F));
        leftLeg.addOrReplaceChild("left_shin",
                CubeListBuilder.create().texOffs(44, 32)
                        .addBox(-0.43F, 0.0F, -0.38F, 0.86F, 7.0F, 0.76F),
                PartPose.offsetAndRotation(0.0F, 5.8F, 0.0F, 0.03F, 0.0F, 0.02F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(40, 32)
                        .addBox(-0.52F, 0.0F, -0.46F, 1.04F, 6.0F, 0.92F),
                PartPose.offset(1.0F, 17.0F, 0.0F));
        rightLeg.addOrReplaceChild("right_shin",
                CubeListBuilder.create().texOffs(44, 32)
                        .addBox(-0.43F, 0.0F, -0.38F, 0.86F, 7.0F, 0.76F),
                PartPose.offsetAndRotation(0.0F, 5.8F, 0.0F, -0.03F, 0.0F, -0.02F));
        addBoot(leftLeg, "left_boot", -0.10F);
        addBoot(rightLeg, "right_boot", 0.10F);

        // Oversized green burdock leaf canopy; visible only while the parachute is open.
        root.addOrReplaceChild("parachute",
                CubeListBuilder.create().texOffs(32, 48)
                        .addBox(-8.5F, -0.8F, -6.0F, 17.0F, 1.0F, 12.0F)
                        .texOffs(32, 48).addBox(-7.0F, -1.2F, -5.0F, 14.0F, 0.6F, 10.0F),
                PartPose.offset(0.0F, -25.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void addHand(PartDefinition arm, String name, boolean left) {
        PartDefinition hand = arm.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(28, 32)
                        .addBox(-0.72F, 0.0F, -0.38F, 1.44F, 2.4F, 0.76F),
                PartPose.offset(0.0F, 10.2F, 0.0F));
        for (int i = 0; i < 4; i++) {
            float x = -0.62F + i * 0.36F;
            float length = (i == 0 || i == 3) ? 2.3F : 2.9F;
            hand.addOrReplaceChild("finger_" + i,
                    CubeListBuilder.create().texOffs(28, 36)
                            .addBox(x, 1.8F, -0.27F, 0.27F, length, 0.42F),
                    PartPose.ZERO);
        }
        hand.addOrReplaceChild("thumb",
                CubeListBuilder.create().texOffs(28, 36)
                        .addBox(left ? -1.0F : 0.7F, 0.55F, -0.25F, 0.32F, 2.0F, 0.42F),
                PartPose.ZERO);
    }

    private static void addBoot(PartDefinition leg, String name, float tilt) {
        leg.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(0, 48)
                        .addBox(-1.55F, 0.0F, -2.35F, 3.1F, 3.25F, 4.7F)
                        .texOffs(16, 48).addBox(-1.65F, 2.6F, -2.45F, 3.3F, 0.75F, 4.9F),
                PartPose.offsetAndRotation(0.0F, 11.4F, -0.35F, 0.0F, 0.0F, tilt));
    }

    @Override
    public void setupAnim(DedPritykaRenderState state) {
        super.setupAnim(state);
        parachute.visible = state.parachuteOpen;
        parachute.yRot = Mth.sin(state.ageInTicks * 0.035F) * 0.035F;

        float idle = state.ageInTicks * 0.045F;
        head.xRot = state.xRot * Mth.DEG_TO_RAD + 0.08F;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.zRot = 0.06F + Mth.sin(idle * 0.7F) * 0.012F;
        body.xRot = 0.34F + Mth.sin(idle) * 0.02F;
        body.yRot = Mth.sin(idle * 0.55F) * 0.03F;

        float swing = state.walkAnimationPos * 0.48F;
        float amount = state.walkAnimationSpeed;
        leftLeg.xRot = Mth.cos(swing) * 0.48F * amount;
        rightLeg.xRot = Mth.cos(swing + Mth.PI) * 0.48F * amount;
        leftArm.xRot = -0.05F + Mth.cos(swing + Mth.PI) * 0.18F * amount;
        rightArm.xRot = -0.05F + Mth.cos(swing) * 0.18F * amount;
        jaw.xRot = state.dedState == ru.prityka.entity.DedPritykaEntity.State.ATTACK
                ? -0.25F : Mth.sin(idle * 0.8F) * 0.025F;

        if (state.nightHunt) {
            leftArm.xRot = -0.90F;
            rightArm.xRot = -0.90F;
        } else if (state.dedState == ru.prityka.entity.DedPritykaEntity.State.ATTACK) {
            float lunge = Mth.sin(Mth.clamp(state.ageInTicks * 0.8F, 0.0F, Mth.PI));
            body.xRot = 0.34F - 0.24F * lunge;
            leftArm.xRot = -1.20F * lunge;
            rightArm.xRot = -1.20F * lunge;
            head.xRot -= 0.12F * lunge;
        } else if (state.giantPhase == 2) {
            float wave = Mth.sin(state.ageInTicks * 0.42F);
            leftArm.xRot = -2.0F + wave * 0.32F;
            rightArm.xRot = -2.0F - wave * 0.32F;
        }
    }
}
