package dev.flesh.client;

import dev.flesh.entity.Predator;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class PredatorModel extends HierarchicalModel<Predator> {

    private static final int TENTACLE_COUNT = 10;
    private static final int SEGMENTS = 7;
    private static final int EYE_COUNT = 8;
    private static final int TOOTH_COUNT = 8;

    private final ModelPart root;
    private final ModelPart[][] tentacles = new ModelPart[TENTACLE_COUNT][SEGMENTS];
    private final ModelPart[] eyes = new ModelPart[EYE_COUNT];
    private final ModelPart maw;
    private final ModelPart[] teeth = new ModelPart[TOOTH_COUNT];

    public PredatorModel(ModelPart root) {
        this.root = root;

        for (int i = 0; i < TENTACLE_COUNT; i++) {
            for (int s = 0; s < SEGMENTS; s++) {
                this.tentacles[i][s] = root.getChild("tentacle" + i + "_" + s);
            }
        }
        for (int i = 0; i < EYE_COUNT; i++) {
            this.eyes[i] = root.getChild("eye" + i);
        }
        this.maw = root.getChild("maw");
        for (int i = 0; i < TOOTH_COUNT; i++) {
            this.teeth[i] = this.maw.getChild("tooth" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();

        // ---------- 核心肉团：4 块大小不一，堆成不规则团 ----------
        rootDef.addOrReplaceChild("core0",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F),
            PartPose.offset(0.0F, 13.0F, 0.0F));

        rootDef.addOrReplaceChild("core1",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F),
            PartPose.offsetAndRotation(2.5F, 11.5F, 1.5F, 0.30F, 0.50F, 0.00F));

        rootDef.addOrReplaceChild("core2",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.5F, -2.0F, -3.5F, 7.0F, 4.0F, 7.0F),
            PartPose.offsetAndRotation(-1.0F, 15.0F, -2.0F, -0.20F, 0.00F, 0.40F));

        rootDef.addOrReplaceChild("core3",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
            PartPose.offsetAndRotation(-3.0F, 10.0F, 2.0F, 0.50F, -0.40F, 0.20F));

        // ---------- 触手：10 根，每根 7 段 ----------
        for (int i = 0; i < TENTACLE_COUNT; i++) {
            float angle = (float) (Math.PI * 2.0D * i / TENTACLE_COUNT);
            float radius = 3.5F;
            float ox = Mth.cos(angle) * radius;
            float oz = Mth.sin(angle) * radius;
            float oy = 12.0F + (i % 2 == 0 ? 1.5F : -1.5F);

            PartDefinition parent = rootDef;
            for (int s = 0; s < SEGMENTS; s++) {
                PartPose pose;
                if (s == 0) {
                    pose = PartPose.offsetAndRotation(ox, oy, oz,
                        0.0F, (float) (Math.PI / 2.0D) - angle, 0.0F);
                } else {
                    pose = PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F,
                        0.12F, 0.0F, 0.0F);
                }
                parent = parent.addOrReplaceChild("tentacle" + i + "_" + s,
                    CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F),
                    pose);
            }
        }

        // ---------- 眼睛：8 个位置，游戏里随机显示其中一部分 ----------
        float[][] eyePos = {
            { 3.0F, 14.0F,  3.0F},
            {-3.0F, 15.0F, -2.0F},
            { 2.0F, 11.0F, -3.5F},
            {-2.5F, 12.0F,  3.5F},
            { 0.0F, 17.0F,  2.0F},
            { 3.5F, 12.0F,  0.0F},
            {-3.5F, 14.0F,  0.0F},
            { 0.0F, 10.0F, -3.5F}
        };
        for (int i = 0; i < EYE_COUNT; i++) {
            float[] p = eyePos[i];
            rootDef.addOrReplaceChild("eye" + i,
                CubeListBuilder.create().texOffs(0, 0)
                    .addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(p[0], p[1], p[2]));
        }

        // ---------- 巨口：朝目标方向张开 ----------
        PartDefinition mawDef = rootDef.addOrReplaceChild("maw",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -3.0F, -1.0F, 8.0F, 6.0F, 2.0F),
            PartPose.offset(0.0F, 13.0F, 4.0F));

        // ---------- 牙：8 颗，尺寸和角度全不同 ----------
        float[][] toothData = {
            //  x      y      z     宽    高   zRot
            {-3.5F,  1.5F, 1.0F, 1.0F, 2.0F,  0.35F},
            {-2.0F,  2.0F, 1.2F, 1.5F, 1.5F, -0.20F},
            {-0.5F,  1.8F, 1.0F, 1.0F, 2.5F,  0.10F},
            { 1.0F,  2.2F, 1.1F, 1.5F, 1.2F, -0.35F},
            { 2.5F,  1.6F, 1.0F, 1.0F, 2.0F,  0.25F},
            { 3.5F,  2.0F, 1.2F, 1.5F, 1.5F, -0.15F},
            {-2.8F, -2.5F, 1.0F, 1.0F, 1.8F, -0.30F},
            { 2.8F, -2.5F, 1.0F, 1.0F, 1.8F,  0.30F}
        };
        for (int i = 0; i < TOOTH_COUNT; i++) {
            float[] t = toothData[i];
            mawDef.addOrReplaceChild("tooth" + i,
                CubeListBuilder.create().texOffs(0, 0)
                    .addBox(-t[3] / 2.0F, -t[4] / 2.0F, 0.0F, t[3], t[4], 1.0F),
                PartPose.offsetAndRotation(t[0], t[1], t[2], 0.0F, 0.0F, t[5]));
        }

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(Predator entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {

        // ---------- 触手摆动 ----------
        for (int i = 0; i < TENTACLE_COUNT; i++) {
            for (int s = 0; s < SEGMENTS; s++) {
                ModelPart seg = this.tentacles[i][s];
                if (seg == null) continue;
                seg.xRot = Mth.sin(ageInTicks * 0.55F + i * 0.7F + s * 0.85F)
                    * (0.20F + s * 0.05F);
                seg.zRot = Mth.cos(ageInTicks * 0.40F + i * 1.3F + s * 0.60F)
                    * (0.10F + s * 0.03F);
            }
        }

        // ---------- 眼睛随机散布 ----------
        long seed = entity.getUUID().getMostSignificantBits();
        for (int i = 0; i < EYE_COUNT; i++) {
            ModelPart eye = this.eyes[i];
            if (eye == null) continue;
            eye.visible = ((seed >>> (i * 5)) & 1L) == 0L;
            float size = 0.7F + ((seed >>> (i * 3)) & 3L) * 0.15F;
            eye.xScale = size;
            eye.yScale = size;
            eye.zScale = size;
        }

        // ---------- 巨口朝向目标 ----------
        float mawYaw = 0.0F;
        float mawPitch = 0.0F;
        LivingEntity target = entity.getTarget();
        if (target != null) {
            double dx = target.getX() - entity.getX();
            double dy = target.getY() + target.getEyeHeight() - (entity.getY() + 1.0D);
            double dz = target.getZ() - entity.getZ();
            double horizDist = Math.sqrt(dx * dx + dz * dz);
            float worldYaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            mawYaw = Mth.wrapDegrees(worldYaw - entity.yBodyRot);
            mawPitch = (float) (-(Mth.atan2(dy, horizDist) * (180.0D / Math.PI)));
        }
        if (this.maw != null) {
            this.maw.yRot = mawYaw * ((float) Math.PI / 180.0F);
            this.maw.xRot = mawPitch * ((float) Math.PI / 180.0F);
        }

        // ---------- 攻击时张嘴 ----------
        float attack = entity.getAttackAnim(0.0F);
        float open = 1.0F + attack * 0.8F;
        if (this.maw != null) {
            this.maw.xScale = open;
            this.maw.yScale = open;
            this.maw.zScale = open;
        }
        for (int i = 0; i < TOOTH_COUNT; i++) {
            ModelPart tooth = this.teeth[i];
            if (tooth == null) continue;
            tooth.zRot = (i % 2 == 0 ? 1.0F : -1.0F) * (0.20F + attack * 0.50F);
        }
    }
}
