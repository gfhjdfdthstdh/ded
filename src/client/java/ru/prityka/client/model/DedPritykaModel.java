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
 * Кодовая геометрия Деда Притыки.
 * Части сделаны отдельными, чтобы в следующем этапе анимировать руки, пальцы и голову.
 */
public final class DedPritykaModel extends EntityModel<DedPritykaRenderState> {
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart parachute;

    public DedPritykaModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.parachute = root.getChild("parachute");
    }

    /** Создаём меш прямо в Java — Blockbench-файлы не используются. */
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Сутулое туловище наклонено вперёд, как на предоставленном референсе.
        PartDefinition body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                        .texOffs(16, 16).addBox(-4.0F, -6.0F, -2.5F, 8.0F, 12.0F, 5.0F)
                        // Рваные нижние лоскуты телогрейки.
                        .texOffs(16, 36).addBox(-4.5F, 3.0F, -2.8F, 9.0F, 4.0F, 5.5F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 1.5F, 0.38F, 0.0F, 0.0F)
        );

        PartDefinition head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        // Большая квадратная голова с тяжёлым лбом.
                        .texOffs(0, 38).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        // Седая клочковатая борода выступает вперёд и вниз.
                        .texOffs(0, 20).addBox(-3.0F, -1.0F, -4.5F, 6.0F, 6.0F, 5.0F),
                PartPose.offset(0.0F, 1.0F, -2.0F)
        );
        // Глаза — отдельные геометрические детали, чтобы emissive-слой подсвечивал только их.
        head.addOrReplaceChild(
                "left_eye",
                CubeListBuilder.create().texOffs(0, 60).addBox(-2.5F, -4.0F, -4.55F, 2.0F, 1.0F, 0.6F),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );
        head.addOrReplaceChild(
                "right_eye",
                CubeListBuilder.create().texOffs(8, 60).addBox(0.5F, -4.0F, -4.55F, 2.0F, 1.0F, 0.6F),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        // Длинные рукава и кисти свисают почти до колен.
        PartDefinition leftArm = root.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 13.0F, 3.0F)
                        .texOffs(40, 22).addBox(-2.0F, 11.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(-5.0F, 5.0F, 0.0F)
        );
        PartDefinition rightArm = root.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 13.0F, 3.0F)
                        .texOffs(0, 16).addBox(-2.0F, 11.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(5.0F, 5.0F, 0.0F)
        );
        // Кривые пальцы торчат из рукавов и делают кисти более похожими на человеческие.
        for (int finger = 0; finger < 3; finger++) {
            float x = -1.5F + finger * 1.5F;
            leftArm.addOrReplaceChild("finger_" + finger,
                    CubeListBuilder.create().texOffs(56, 22)
                            .addBox(x, 14.0F, -2.0F, 1.0F, 3.0F, 1.0F),
                    PartPose.offset(0.0F, 0.0F, 0.0F));
            rightArm.addOrReplaceChild("finger_" + finger,
                    CubeListBuilder.create().texOffs(0, 24)
                            .addBox(x, 14.0F, -2.0F, 1.0F, 3.0F, 1.0F),
                    PartPose.offset(0.0F, 0.0F, 0.0F));
        }

        // Неровные тонкие ноги и тяжёлые резиновые сапоги.
        root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                        .texOffs(40, 34).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                        .texOffs(0, 48).addBox(-2.0F, 6.0F, -3.0F, 4.0F, 5.0F, 5.0F),
                PartPose.offset(-2.2F, 15.0F, 0.0F)
        );
        root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                        .texOffs(0, 20).addBox(-2.0F, 6.0F, -3.0F, 4.0F, 5.0F, 5.0F),
                PartPose.offset(2.2F, 15.0F, 0.0F)
        );

        // Большой раскрытый лопух над головой: широкая листовая пластина,
        // заострённый кончик и центральная жилка. Силуэт читается как парашют.
        root.addOrReplaceChild("parachute",
                CubeListBuilder.create()
                        .texOffs(48, 48).addBox(-8.0F, -1.0F, -6.0F, 16.0F, 1.0F, 12.0F)
                        .texOffs(48, 48).addBox(-1.0F, -2.0F, -7.0F, 2.0F, 1.0F, 14.0F)
                        .texOffs(48, 48).addBox(-1.0F, -1.0F, -9.0F, 2.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, -13.0F, 0.0F));

        // Атлас 64x64 разделяет UV-области головы, туловища, рук и ног.
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(DedPritykaRenderState state) {
        super.setupAnim(state);
        this.parachute.visible = state.parachuteOpen;
        this.parachute.xRot = -0.08F;
        this.parachute.yRot = Mth.sin(state.ageInTicks * 0.035F) * 0.035F;

        // Голова следует за целью; резкий рывок при HIDING будет добавлен в FSM-анимации.
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;

        // Сутулость сохраняется и при ходьбе.
        this.body.xRot = 0.38F;
        float swing = state.walkAnimationPos * 0.65F;
        float amount = state.walkAnimationSpeed;
        this.leftLeg.xRot = Mth.cos(swing) * 0.8F * amount;
        this.rightLeg.xRot = Mth.cos(swing + Mth.PI) * 0.8F * amount;
        this.leftArm.xRot = Mth.cos(swing + Mth.PI) * 0.55F * amount - 0.18F;
        this.rightArm.xRot = Mth.cos(swing) * 0.55F * amount - 0.18F;

        // Даже на месте Дед едва заметно покачивается, будто тяжело дышит.
        float idle = state.ageInTicks * 0.045F;
        this.body.xRot = 0.38F + Mth.sin(idle) * 0.025F;
        this.body.yRot = Mth.sin(idle * 0.55F) * 0.035F;
        this.head.zRot = Mth.sin(idle * 0.7F) * 0.025F;

        // При наскоке он резко подаётся вперёд и выбрасывает обе длинные руки.
        if (state.nightHunt) {
            this.leftArm.xRot = -1.15F;
            this.rightArm.xRot = -1.15F;
            this.leftArm.yRot = -0.18F;
            this.rightArm.yRot = 0.18F;
            this.rightArm.zRot = -0.12F;
            this.leftArm.zRot = 0.12F;
        } else if (state.dedState == ru.prityka.entity.DedPritykaEntity.State.ATTACK) {
            float lunge = Mth.sin(Mth.clamp(state.ageInTicks * 0.8F, 0.0F, Mth.PI));
            this.body.xRot = 0.38F - 0.28F * lunge;
            this.leftArm.xRot = -1.65F * lunge;
            this.rightArm.xRot = -1.65F * lunge;
            this.head.xRot -= 0.18F * lunge;
        } else if (state.giantPhase == 2) {
            float wave = Mth.sin(state.ageInTicks * 0.42F);
            this.body.xRot = 0.12F;
            this.leftArm.xRot = -2.35F + wave * 0.42F;
            this.rightArm.xRot = -2.35F - wave * 0.42F;
            this.leftArm.zRot = -0.22F;
            this.rightArm.zRot = 0.22F;
        } else if (state.dedState == ru.prityka.entity.DedPritykaEntity.State.PEERING
                || state.dedState == ru.prityka.entity.DedPritykaEntity.State.HIDING) {
            // В укрытии голова чуть наклонена: Дед осторожно выглядывает из-за ствола.
            this.head.zRot += 0.06F;
            this.leftArm.xRot -= 0.08F;
            this.rightArm.xRot -= 0.08F;
        }
    }
}
