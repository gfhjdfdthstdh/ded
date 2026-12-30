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

        // Narrow, hunched torso: no broad shoulders or bulky square body.
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 20).addBox(-2.6F, -5.0F, -2.0F, 5.2F, 10.0F, 4.0F)
                        .texOffs(0, 35).addBox(-2.8F, 3.0F, -2.1F, 5.6F, 3.0F, 4.2F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 1.0F, 0.30F, 0.0F, 0.0F));

        // Small, tilted skull with a receding, uneven hairline.
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 8.0F, 7.0F)
                        .texOffs(32, 0).addBox(-3.6F, -7.2F, -2.8F, 7.2F, 2.0F, 5.8F)
                        .texOffs(32, 9).addBox(-3.8F, -5.7F, 1.8F, 1.0F, 3.0F, 1.5F)
                        .texOffs(32, 9).addBox(2.8F, -5.8F, 1.8F, 1.0F, 3.0F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 2.0F, -2.0F, 0.10F, 0.0F, 0.18F));

        // Deep sockets, pale eyes, crooked nose and a fixed, unnerving grin.
        head.addOrReplaceChild("eye_sockets",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-2.65F, -4.5F, -3.58F, 2.0F, 1.5F, 0.22F)
                        .addBox(0.65F, -4.5F, -3.58F, 2.0F, 1.5F, 0.22F),
                PartPose.ZERO);
        head.addOrReplaceChild("eyes",
                CubeListBuilder.create().texOffs(20, 24)
                        .addBox(-2.0F, -4.25F, -3.72F, 0.75F, 0.65F, 0.16F)
                        .addBox(1.25F, -4.25F, -3.72F, 0.75F, 0.65F, 0.16F),
                PartPose.ZERO);
        head.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(28, 20)
                        .addBox(-0.55F, -3.7F, -4.05F, 1.1F, 2.4F, 1.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("mouth",
                CubeListBuilder.create().texOffs(28, 24)
                        .addBox(-2.0F, -1.65F, -3.82F, 4.0F, 1.0F, 0.28F)
                        .texOffs(28, 27).addBox(-1.6F, -1.7F, -3.98F, 3.2F, 0.35F, 0.12F),
                PartPose.ZERO);
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(28, 29)
                        .addBox(-1.8F, -0.75F, -3.55F, 3.6F, 0.8F, 0.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // Long, pointed, layered beard hanging over the chest.
        head.addOrReplaceChild("beard",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-2.7F, -0.2F, -3.7F, 5.4F, 4.0F, 2.8F)
                        .texOffs(32, 12).addBox(-2.0F, 3.0F, -3.35F, 4.0F, 3.5F, 2.1F)
                        .texOffs(44, 12).addBox(-1.1F, 5.5F, -3.0F, 2.2F, 2.2F, 1.6F),
                PartPose.ZERO);

        // A rope tied around the waist, with two hanging ends.
        body.addOrReplaceChild("rope_belt",
                CubeListBuilder.create().texOffs(20, 40)
                        .addBox(-2.9F, 1.7F, -2.25F, 5.8F, 0.65F, 4.5F)
                        .addBox(-0.8F, 2.0F, -2.55F, 0.55F, 3.0F, 0.55F)
                        .addBox(0.35F, 2.0F, -2.55F, 0.55F, 2.3F, 0.55F),
                PartPose.ZERO);

        // Arms are two very long, thin articulated bones, ending near the ankles.
        PartDefinition leftArm = root.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(20, 20).addBox(-0.85F, 0.0F, -0.75F, 1.7F, 10.0F, 1.5F),
                PartPose.offset(-3.0F, 8.0F, 0.0F));
        leftArm.addOrReplaceChild("left_forearm",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-0.62F, 0.0F, -0.6F, 1.25F, 11.0F, 1.2F),
                PartPose.offsetAndRotation(-0.05F, 9.0F, 0.0F, -0.10F, 0.0F, -0.08F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(20, 20).addBox(-0.85F, 0.0F, -0.75F, 1.7F, 10.0F, 1.5F),
                PartPose.offset(3.0F, 8.0F, 0.0F));
        rightArm.addOrReplaceChild("right_forearm",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-0.62F, 0.0F, -0.6F, 1.25F, 11.0F, 1.2F),
                PartPose.offsetAndRotation(0.05F, 9.0F, 0.0F, -0.10F, 0.0F, 0.08F));

        // Oversized bony palms and four individually separated crooked fingers.
        addHand(leftArm, "left_hand", true);
        addHand(rightArm, "right_hand", false);

        // Extremely thin, uneven legs and oversized dark boots.
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(44, 20)
                        .addBox(-0.9F, 0.0F, -0.8F, 1.8F, 7.5F, 1.6F),
                PartPose.offset(-1.35F, 17.0F, 0.0F));
        leftLeg.addOrReplaceChild("left_shin",
                CubeListBuilder.create().texOffs(44, 20)
                        .addBox(-0.62F, 0.0F, -0.6F, 1.25F, 8.5F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.08F, 0.0F, 0.04F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(44, 20)
                        .addBox(-0.9F, 0.0F, -0.8F, 1.8F, 7.5F, 1.6F),
                PartPose.offset(1.35F, 17.0F, 0.0F));
        rightLeg.addOrReplaceChild("right_shin",
                CubeListBuilder.create().texOffs(44, 20)
                        .addBox(-0.62F, 0.0F, -0.6F, 1.25F, 8.5F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.06F, 0.0F, -0.04F));
        addBoot(leftLeg, "left_boot", -0.2F);
        addBoot(rightLeg, "right_boot", 0.2F);

        root.addOrReplaceChild("parachute",
                CubeListBuilder.create().texOffs(48, 48)
                        .addBox(-8.0F, -1.0F, -6.0F, 16.0F, 1.0F, 12.0F),
                PartPose.offset(0.0F, -13.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void addHand(PartDefinition arm, String name, boolean left) {
        PartDefinition hand = arm.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(32, 20)
                        .addBox(-1.15F, 0.0F, -0.7F, 2.3F, 3.0F, 1.4F),
                PartPose.offset(0.0F, 19.0F, 0.0F));
        for (int i = 0; i < 4; i++) {
            float x = -1.05F + i * 0.68F;
            float length = (i == 0 || i == 3) ? 3.7F : 4.4F;
            hand.addOrReplaceChild("finger_" + i,
                    CubeListBuilder.create().texOffs(32, 20)
                            .addBox(x, 2.0F, -0.45F, 0.48F, length, 0.75F),
                    PartPose.offset(0.0F, 0.0F, 0.0F));
        }
        hand.addOrReplaceChild("thumb",
                CubeListBuilder.create().texOffs(32, 20)
                        .addBox(left ? -1.7F : 1.25F, 0.7F, -0.45F, 0.55F, 2.8F, 0.75F),
                PartPose.ZERO);
    }

    private static void addBoot(PartDefinition leg, String name, float tilt) {
        leg.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(0, 40)
                        .addBox(-1.55F, 0.0F, -2.4F, 3.1F, 4.5F, 4.8F)
                        .texOffs(0, 54).addBox(-1.7F, 3.2F, -2.5F, 3.4F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, -0.3F, 0.0F, 0.0F, tilt));
    }

    @Override
    public void setupAnim(DedPritykaRenderState state) {
        super.setupAnim(state);
        parachute.visible = state.parachuteOpen;
        parachute.yRot = Mth.sin(state.ageInTicks * 0.035F) * 0.035F;

        float idle = state.ageInTicks * 0.045F;
        head.xRot = state.xRot * Mth.DEG_TO_RAD + 0.10F;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.zRot = 0.18F + Mth.sin(idle * 0.7F) * 0.025F;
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