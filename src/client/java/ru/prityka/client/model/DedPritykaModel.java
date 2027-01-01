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

        // Visible skin-coloured neck bridges the head and the hunched torso.
        root.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-1.15F, 0.0F, -1.35F, 2.3F, 4.2F, 2.5F),
                PartPose.offset(0.0F, 1.8F, -1.15F));

        // Taller, bald elderly head with prominent ears, a broad nose and a clearly readable face.
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -7.5F, -4.0F, 8.0F, 8.0F, 8.0F)
                        // Sparse grey side hair, leaving the forehead open.
                        .texOffs(32, 9).addBox(-4.5F, -6.2F, -1.0F, 1.2F, 3.2F, 2.0F)
                        .texOffs(32, 9).addBox(3.3F, -6.2F, -1.0F, 1.2F, 3.2F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, -2.0F, 0.08F, 0.0F, 0.0F));

        // Face mask: use the clean side-skin UV strip to cover the misplaced eye/mouth pixels
        // on the old front UV. All new features are then placed symmetrically in model space.
        head.addOrReplaceChild("face_mask",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-3.78F, -7.05F, -4.18F, 7.56F, 7.0F, 0.10F),
                PartPose.ZERO);

        // Small skin patch covers only the stray dark rectangular mark on the visible right cheek.
        head.addOrReplaceChild("right_cheek_cleanup",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(4.015F, -3.1F, -1.65F, 0.08F, 1.65F, 2.2F),
                PartPose.ZERO);

        PartDefinition face = head.addOrReplaceChild("face_details",
                CubeListBuilder.create(),
                PartPose.ZERO);
        // Large, close-set eyes and heavy brows create a permanently grumpy expression.
        face.addOrReplaceChild("left_eye",
                CubeListBuilder.create().texOffs(0, 40)
                        .addBox(-2.45F, -5.45F, -4.34F, 1.35F, 1.15F, 0.16F),
                PartPose.ZERO);
        face.addOrReplaceChild("right_eye",
                CubeListBuilder.create().texOffs(0, 40)
                        .addBox(1.10F, -5.45F, -4.34F, 1.35F, 1.15F, 0.16F),
                PartPose.ZERO);
        face.addOrReplaceChild("left_brow",
                CubeListBuilder.create().texOffs(32, 9)
                        .addBox(-2.65F, -6.05F, -4.48F, 1.85F, 0.55F, 0.34F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.18F));
        face.addOrReplaceChild("right_brow",
                CubeListBuilder.create().texOffs(32, 9)
                        .addBox(0.80F, -6.05F, -4.48F, 1.85F, 0.55F, 0.34F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.18F));
        // Very large hooked nose, broad at the tip and clearly projecting from the face.
        face.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-0.82F, -5.0F, -4.58F, 1.64F, 2.35F, 0.95F)
                        .addBox(-1.15F, -3.25F, -4.85F, 2.3F, 1.15F, 1.25F),
                PartPose.ZERO);
        // A short, downturned frown below the nose.
        face.addOrReplaceChild("mouth",
                CubeListBuilder.create().texOffs(0, 40)
                        .addBox(-1.15F, -1.65F, -4.35F, 2.3F, 0.32F, 0.14F),
                PartPose.ZERO);

        // Oversized ears and beard; facial details are drawn once in the head's dedicated UV area.
        head.addOrReplaceChild("ears",
                CubeListBuilder.create().texOffs(32, 9)
                        .addBox(-5.0F, -4.8F, -1.0F, 1.5F, 2.8F, 1.7F)
                        .addBox(3.5F, -4.8F, -1.0F, 1.5F, 2.8F, 1.7F),
                PartPose.ZERO);

        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // Long grey beard sits in front of the head surface (negative Z), not buried inside it.
        head.addOrReplaceChild("beard",
                CubeListBuilder.create().texOffs(32, 9)
                        .addBox(-2.75F, -0.15F, -4.28F, 5.5F, 5.0F, 1.0F)
                        .addBox(-2.05F, 4.15F, -4.18F, 4.1F, 2.8F, 0.9F)
                        .addBox(-1.25F, 6.35F, -4.05F, 2.5F, 1.8F, 0.8F),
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
                        .texOffs(20, 20).addBox(-0.75F, 0.0F, -0.65F, 1.5F, 6.5F, 1.3F),
                PartPose.offset(-3.8F, 7.0F, 0.0F));
        PartDefinition leftForearm = leftArm.addOrReplaceChild("left_forearm",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-0.55F, 0.0F, -0.5F, 1.1F, 6.5F, 1.0F),
                PartPose.offsetAndRotation(-0.05F, 6.0F, 0.0F, -0.06F, 0.0F, -0.08F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(20, 20).addBox(-0.75F, 0.0F, -0.65F, 1.5F, 8.0F, 1.3F),
                PartPose.offset(3.8F, 7.0F, 0.0F));
        PartDefinition rightForearm = rightArm.addOrReplaceChild("right_forearm",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-0.55F, 0.0F, -0.5F, 1.1F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(0.05F, 6.0F, 0.0F, -0.06F, 0.0F, 0.08F));

        // Both hands are attached to the ends of their forearms.
        addHand(leftForearm, "left_hand", true);
        addHand(rightForearm, "right_hand", false);

        // Extremely thin, uneven legs and oversized dark boots.
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(44, 20)
                        .addBox(-0.75F, 0.0F, -0.65F, 1.5F, 4.5F, 1.3F),
                PartPose.offset(-1.35F, 12.0F, 0.0F));
        leftLeg.addOrReplaceChild("left_shin",
                CubeListBuilder.create().texOffs(44, 20)
                        .addBox(-0.55F, 0.0F, -0.5F, 1.1F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.5F, 0.0F, 0.04F, 0.0F, 0.02F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(44, 20)
                        .addBox(-0.9F, 0.0F, -0.8F, 1.8F, 7.5F, 1.6F),
                PartPose.offset(1.35F, 12.0F, 0.0F));
        rightLeg.addOrReplaceChild("right_shin",
                CubeListBuilder.create().texOffs(44, 20)
                        .addBox(-0.62F, 0.0F, -0.6F, 1.25F, 8.5F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 4.5F, 0.0F, -0.04F, 0.0F, -0.02F));
        addBoot(leftLeg, "left_boot", -0.2F);
        addBoot(rightLeg, "right_boot", 0.2F);

        root.addOrReplaceChild("parachute",
                CubeListBuilder.create().texOffs(48, 48)
                        .addBox(-8.0F, -1.0F, -6.0F, 16.0F, 1.0F, 12.0F),
                PartPose.offset(0.0F, -21.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void addHand(PartDefinition arm, String name, boolean left) {
        PartDefinition hand = arm.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(32, 20)
                        .addBox(-0.85F, 0.0F, -0.55F, 1.7F, 2.4F, 1.1F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        for (int i = 0; i < 4; i++) {
            float x = -0.72F + i * 0.48F;
            float length = (i == 0 || i == 3) ? 1.65F : 1.9F;
            hand.addOrReplaceChild("finger_" + i,
                    CubeListBuilder.create().texOffs(32, 20)
                            .addBox(x, 1.8F, -0.35F, 0.34F, length, 0.55F),
                    PartPose.offset(0.0F, 0.0F, 0.0F));
        }
        hand.addOrReplaceChild("thumb",
                CubeListBuilder.create().texOffs(32, 20)
                        .addBox(left ? -1.15F : 0.75F, 0.55F, -0.35F, 0.4F, 1.6F, 0.55F),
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
        head.xRot = state.xRot * Mth.DEG_TO_RAD + 0.10F;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.zRot = 0.015F + Mth.sin(idle * 0.7F) * 0.008F;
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