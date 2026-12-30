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

/** Tall, skeletal Prityka based on the user's "Костлявый" reference. */
public final class DedPritykaModel extends EntityModel<DedPritykaRenderState> {
    private final ModelPart head, body, leftArm, rightArm, leftLeg, rightLeg, parachute;
    private final ModelPart jaw;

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

        // Thin, hunched torso with sloping shoulders and a narrow waist.
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 20).addBox(-2.2F, -5.0F, -1.7F, 4.4F, 11.5F, 3.4F)
                        .texOffs(0, 35).addBox(-1.7F, 5.0F, -1.45F, 3.4F, 2.0F, 2.9F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 1.0F, 0.38F, 0.0F, 0.0F));

        // Small, narrow, slightly tilted skull. The beard hangs separately below the face.
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.55F, -5.8F, -2.55F, 5.1F, 6.2F, 5.1F),
                PartPose.offsetAndRotation(0.0F, 1.2F, -2.0F, 0.10F, 0.0F, -0.10F));

        head.addOrReplaceChild("ears",
                CubeListBuilder.create().texOffs(32, 9)
                        .addBox(-3.45F, -4.1F, -0.65F, 0.95F, 2.0F, 1.25F)
                        .addBox(2.5F, -4.1F, -0.65F, 0.95F, 2.0F, 1.25F),
                PartPose.ZERO);
        head.addOrReplaceChild("side_hair",
                CubeListBuilder.create().texOffs(32, 9)
                        .addBox(-2.65F, -5.5F, -0.5F, 0.65F, 2.0F, 1.5F)
                        .addBox(2.0F, -5.5F, -0.5F, 0.65F, 2.0F, 1.5F),
                PartPose.ZERO);
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-0.95F, -0.10F, -2.65F, 1.9F, 0.5F, 0.5F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("beard",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-2.0F, -0.05F, -2.7F, 4.0F, 3.0F, 1.9F)
                        .texOffs(32, 12).addBox(-1.55F, 2.5F, -2.45F, 3.1F, 3.0F, 1.6F)
                        .texOffs(44, 12).addBox(-0.8F, 4.8F, -2.15F, 1.6F, 2.0F, 1.25F),
                PartPose.ZERO);

        // A rope tied around the waist, with two hanging ends.
        body.addOrReplaceChild("rope_belt",
                CubeListBuilder.create().texOffs(20, 40)
                        .addBox(-2.9F, 1.7F, -2.25F, 5.8F, 0.65F, 4.5F)
                        .addBox(-0.8F, 2.0F, -2.55F, 0.55F, 3.0F, 0.55F)
                        .addBox(0.35F, 2.0F, -2.55F, 0.55F, 2.3F, 0.55F),
                PartPose.ZERO);

        // Long, bent arms: they flare away from the shoulders, then drop almost vertically.
        PartDefinition leftArm = root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-0.42F, 0.0F, -0.34F, 0.82F, 8.0F, 0.68F),
                PartPose.offsetAndRotation(-2.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.62F));
        PartDefinition leftForearm = leftArm.addOrReplaceChild("left_forearm",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-0.34F, 0.0F, -0.30F, 0.68F, 10.0F, 0.60F),
                PartPose.offsetAndRotation(-0.05F, 7.4F, 0.0F, 0.0F, 0.0F, -0.48F));
        addHand(leftForearm, "left_hand", true);

        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-0.42F, 0.0F, -0.34F, 0.82F, 8.0F, 0.68F),
                PartPose.offsetAndRotation(2.0F, 7.0F, 0.0F, 0.0F, 0.0F, -0.62F));
        PartDefinition rightForearm = rightArm.addOrReplaceChild("right_forearm",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-0.34F, 0.0F, -0.30F, 0.68F, 10.0F, 0.60F),
                PartPose.offsetAndRotation(0.05F, 7.4F, 0.0F, 0.0F, 0.0F, 0.48F));
        addHand(rightForearm, "right_hand", false);

        // Extremely thin, uneven legs and oversized dark boots.
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(44, 20)
                        .addBox(-0.55F, 0.0F, -0.48F, 1.1F, 5.0F, 0.96F),
                PartPose.offset(-1.0F, 16.0F, 0.0F));
        leftLeg.addOrReplaceChild("left_shin",
                CubeListBuilder.create().texOffs(44, 20)
                        .addBox(-0.42F, 0.0F, -0.38F, 0.84F, 5.5F, 0.76F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.04F, 0.0F, 0.02F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(44, 20)
                        .addBox(-0.65F, 0.0F, -0.55F, 1.3F, 5.0F, 1.1F),
                PartPose.offset(1.0F, 16.0F, 0.0F));
        rightLeg.addOrReplaceChild("right_shin",
                CubeListBuilder.create().texOffs(44, 20)
                        .addBox(-0.48F, 0.0F, -0.42F, 0.96F, 5.5F, 0.84F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.04F, 0.0F, -0.02F));
        addBoot(leftLeg, "left_boot", -0.2F);
        addBoot(rightLeg, "right_boot", 0.2F);

        root.addOrReplaceChild("parachute",
                CubeListBuilder.create().texOffs(48, 48)
                        .addBox(-8.0F, -1.0F, -6.0F, 16.0F, 1.0F, 12.0F),
                PartPose.offset(0.0F, -24.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addHand(PartDefinition arm, String name, boolean left) {
        PartDefinition hand = arm.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(32, 20)
                        .addBox(-0.65F, 0.0F, -0.38F, 1.3F, 2.2F, 0.75F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        for (int i = 0; i < 4; i++) {
            float x = -0.62F + i * 0.38F;
            float length = (i == 0 || i == 3) ? 2.5F : 3.0F;
            hand.addOrReplaceChild("finger_" + i,
                    CubeListBuilder.create().texOffs(32, 20)
                            .addBox(x, 1.7F, -0.28F, 0.28F, length, 0.42F),
                    PartPose.offset(0.0F, 0.0F, 0.0F));
        }
        hand.addOrReplaceChild("thumb",
                CubeListBuilder.create().texOffs(32, 20)
                        .addBox(left ? -1.0F : 0.7F, 0.45F, -0.28F, 0.32F, 2.2F, 0.42F),
                PartPose.ZERO);
    }

    private static void addBoot(PartDefinition leg, String name, float tilt) {
        leg.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(0, 40)
                        .addBox(-1.45F, 0.0F, -2.2F, 2.9F, 3.0F, 4.4F)
                        .texOffs(0, 54).addBox(-1.55F, 2.2F, -2.3F, 3.1F, 0.8F, 4.6F),
                PartPose.offsetAndRotation(0.0F, 9.0F, -0.3F, 0.0F, 0.0F, tilt));
    }

    @Override
    public void setupAnim(DedPritykaRenderState state) {
        super.setupAnim(state);
        parachute.visible = state.parachuteOpen;
        parachute.yRot = Mth.sin(state.ageInTicks * 0.035F) * 0.035F;

        float idle = state.ageInTicks * 0.045F;
        head.xRot = state.xRot * Mth.DEG_TO_RAD + 0.04F;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.zRot = 0.04F + Mth.sin(idle * 0.7F) * 0.012F;
        body.xRot = 0.30F + Mth.sin(idle) * 0.025F;
        body.yRot = Mth.sin(idle * 0.55F) * 0.035F;

        float swing = state.walkAnimationPos * 0.55F;
        float amount = state.walkAnimationSpeed;
        leftLeg.xRot = Mth.cos(swing) * 0.55F * amount;
        rightLeg.xRot = Mth.cos(swing + Mth.PI) * 0.55F * amount;
        leftArm.xRot = -0.08F + Mth.cos(swing + Mth.PI) * 0.22F * amount;
        rightArm.xRot = -0.08F + Mth.cos(swing) * 0.22F * amount;
        jaw.xRot = state.dedState == ru.prityka.entity.DedPritykaEntity.State.ATTACK
                ? -0.28F : Mth.sin(idle * 0.8F) * 0.035F;

        if (state.nightHunt) {
            leftArm.xRot = -0.95F;
            rightArm.xRot = -0.95F;
        } else if (state.dedState == ru.prityka.entity.DedPritykaEntity.State.ATTACK) {
            float lunge = Mth.sin(Mth.clamp(state.ageInTicks * 0.8F, 0.0F, Mth.PI));
            body.xRot = 0.30F - 0.25F * lunge;
            leftArm.xRot = -1.25F * lunge;
            rightArm.xRot = -1.25F * lunge;
            head.xRot -= 0.15F * lunge;
        } else if (state.giantPhase == 2) {
            float wave = Mth.sin(state.ageInTicks * 0.42F);
            leftArm.xRot = -2.1F + wave * 0.35F;
            rightArm.xRot = -2.1F - wave * 0.35F;
        }
    }
}