package com.arkcraft.client.model;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.entity.dino.TRexEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class TRexModel extends HierarchicalModel<TRexEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(ArkCraftMod.MODID, "trex"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart saddle;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart lowerJaw;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public TRexModel(ModelPart bakedRoot) {
        this.root = bakedRoot;
        this.body = bakedRoot.getChild("body");
        this.saddle = this.body.getChild("saddle");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.lowerJaw = this.head.getChild("lower_jaw");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.leftLeg = bakedRoot.getChild("left_leg");
        this.rightLeg = bakedRoot.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Colossal Sculpted T-Rex Ribcage, Muscular Chest, Pelvis & Dorsal Osteoderm Ridge!
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        // Deep barrel chest
                        .texOffs(0, 0).addBox(-7.5F, -8.5F, -14.0F, 15.0F, 16.0F, 16.0F)
                        // Muscular mid-pelvis
                        .texOffs(64, 0).addBox(-6.8F, -8.0F, 2.0F, 13.6F, 14.5F, 13.0F)
                        // Rounded back & belly contour micro-cubes
                        .texOffs(120, 0).addBox(-6.0F, -10.0F, -12.5F, 12.0F, 2.0F, 25.5F)
                        .texOffs(120, 28).addBox(-5.5F, 7.0F, -11.5F, 11.0F, 1.8F, 19.0F)
                        // Jagged ARK T-Rex dorsal scutes!
                        .texOffs(0, 34).addBox(-1.1F, -11.6F, -11.0F, 2.2F, 2.0F, 24.0F),
                PartPose.offset(0.0F, 1.0F, 0.0F));

        // Armored ARK Rex Saddle
        body.addOrReplaceChild("saddle",
                CubeListBuilder.create()
                        .texOffs(0, 176).addBox(-8.2F, -10.8F, -8.0F, 16.4F, 6.5F, 14.0F)
                        .texOffs(62, 176).addBox(-4.8F, -13.2F, -8.5F, 9.6F, 2.8F, 3.0F)
                        .texOffs(62, 184).addBox(-5.2F, -12.8F, 3.5F, 10.4F, 2.4F, 3.0F),
                PartPose.ZERO);

        // Thick muscular S-neck
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(0, 62).addBox(-5.2F, -9.0F, -6.5F, 10.4F, 11.5F, 9.5F)
                        .texOffs(42, 62).addBox(-4.5F, -13.5F, -7.8F, 9.0F, 7.0F, 8.2F)
                        .texOffs(78, 62).addBox(-1.0F, -14.5F, -1.0F, 2.0F, 12.0F, 2.2F),
                PartPose.offsetAndRotation(0.0F, -3.5F, -13.0F, 0.30F, 0.0F, 0.0F));

        // Iconic Sculpted T-Rex Skull, Brow Bosses, Snout & Serrated Teeth!
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        // Broad temporal cranium & jaw muscles
                        .texOffs(0, 86).addBox(-5.8F, -6.8F, -7.5F, 11.6F, 8.0F, 8.5F)
                        // Heavy maxilla / snout
                        .texOffs(42, 86).addBox(-4.4F, -6.0F, -16.5F, 8.8F, 6.8F, 9.2F)
                        .texOffs(80, 86).addBox(-3.6F, -5.0F, -20.5F, 7.2F, 5.8F, 4.2F)
                        // Binocular bony brow ridges & nasal rugosities!
                        .texOffs(106, 86).addBox(-6.2F, -8.0F, -6.5F, 3.2F, 2.2F, 4.8F)
                        .texOffs(106, 86).mirror().addBox(3.0F, -8.0F, -6.5F, 3.2F, 2.2F, 4.8F)
                        .texOffs(124, 86).addBox(-2.0F, -7.0F, -18.5F, 4.0F, 1.5F, 10.5F)
                        // Upper row of serrated white teeth!
                        .texOffs(156, 86).addBox(-3.8F, 0.5F, -19.5F, 7.6F, 1.8F, 11.8F),
                PartPose.offsetAndRotation(0.0F, -12.0F, -3.5F, -0.22F, 0.0F, 0.0F));

        // Hinged Deep T-Rex Lower Jaw + Lower Teeth!
        head.addOrReplaceChild("lower_jaw",
                CubeListBuilder.create()
                        .texOffs(0, 106).addBox(-5.0F, 0.0F, -7.0F, 10.0F, 3.8F, 7.5F)
                        .texOffs(38, 106).addBox(-3.5F, 0.2F, -19.2F, 7.0F, 3.0F, 12.5F)
                        .texOffs(80, 106).addBox(-3.1F, -1.2F, -18.5F, 6.2F, 1.4F, 11.0F),
                PartPose.offset(0.0F, 0.8F, -0.5F));

        // Classic Tiny 2-Clawed T-Rex Forelimbs!
        body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 122).addBox(0.0F, 0.0F, -1.5F, 2.4F, 5.0F, 3.0F)
                        .texOffs(12, 122).addBox(0.2F, 4.4F, -3.8F, 2.0F, 1.8F, 3.6F),
                PartPose.offsetAndRotation(7.0F, 3.2F, -11.5F, 0.45F, 0.0F, -0.1F));

        body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(0, 122).mirror().addBox(-2.4F, 0.0F, -1.5F, 2.4F, 5.0F, 3.0F)
                        .texOffs(12, 122).mirror().addBox(-2.2F, 4.4F, -3.8F, 2.0F, 1.8F, 3.6F),
                PartPose.offsetAndRotation(-7.0F, 3.2F, -11.5F, 0.45F, 0.0F, 0.1F));

        // Massive 3-Segment Heavy Counterbalance Tail!
        PartDefinition tail1 = body.addOrReplaceChild("tail1",
                CubeListBuilder.create()
                        .texOffs(28, 122).addBox(-5.2F, -5.8F, 0.0F, 10.4F, 11.2F, 14.0F)
                        .texOffs(78, 122).addBox(-0.9F, -7.2F, 1.0F, 1.8F, 1.6F, 12.0F),
                PartPose.offset(0.0F, -2.2F, 14.5F));

        PartDefinition tail2 = tail1.addOrReplaceChild("tail2",
                CubeListBuilder.create()
                        .texOffs(108, 122).addBox(-3.6F, -4.0F, 0.0F, 7.2F, 7.8F, 14.5F),
                PartPose.offset(0.0F, -0.5F, 13.5F));

        tail2.addOrReplaceChild("tail3",
                CubeListBuilder.create()
                        .texOffs(154, 122).addBox(-2.2F, -2.4F, 0.0F, 4.4F, 4.8F, 14.0F),
                PartPose.offset(0.0F, -0.4F, 14.0F));

        // Colossal Muscular Thighs, Shins & 3-Toed Taloned Feet reaching exact Y=24.0F!
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(0, 148).addBox(-3.8F, -3.5F, -5.2F, 7.6F, 12.5F, 10.4F)
                        .texOffs(38, 148).addBox(-2.8F, 8.5F, -1.0F, 5.6F, 10.5F, 6.2F)
                        .texOffs(64, 148).addBox(-3.6F, 18.2F, -6.8F, 7.2F, 2.8F, 9.5F)
                        // Three distinct front talons!
                        .texOffs(100, 148).addBox(-3.4F, 19.0F, -8.6F, 1.8F, 2.0F, 2.2F)
                        .texOffs(100, 148).addBox(-0.9F, 19.0F, -9.0F, 1.8F, 2.0F, 2.6F)
                        .texOffs(100, 148).addBox(1.6F, 19.0F, -8.6F, 1.8F, 2.0F, 2.2F),
                PartPose.offset(6.8F, 3.0F, 3.5F));

        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 148).mirror().addBox(-3.8F, -3.5F, -5.2F, 7.6F, 12.5F, 10.4F)
                        .texOffs(38, 148).mirror().addBox(-2.8F, 8.5F, -1.0F, 5.6F, 10.5F, 6.2F)
                        .texOffs(64, 148).mirror().addBox(-3.6F, 18.2F, -6.8F, 7.2F, 2.8F, 9.5F)
                        .texOffs(100, 148).mirror().addBox(-3.4F, 19.0F, -8.6F, 1.8F, 2.0F, 2.2F)
                        .texOffs(100, 148).mirror().addBox(-0.9F, 19.0F, -9.0F, 1.8F, 2.0F, 2.6F)
                        .texOffs(100, 148).mirror().addBox(1.6F, 19.0F, -8.6F, 1.8F, 2.0F, 2.2F),
                PartPose.offset(-6.8F, 3.0F, 3.5F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(TRexEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.saddle.visible = entity.hasSaddle();

        if (entity.isUnconscious()) {
            this.root.zRot = 1.48F;
            this.root.y = 14.5F;
            this.neck.xRot = 0.42F;
            this.lowerJaw.xRot = 0.25F;
            this.body.xScale = 1.0F + Mth.sin(ageInTicks * 0.07F) * 0.025F;
            return;
        }

        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.55F;
        this.head.xRot = -0.22F + headPitch * ((float) Math.PI / 180F) * 0.45F;
        this.neck.xRot = 0.30F + Mth.sin(ageInTicks * 0.06F) * 0.04F;

        int roar = entity.getRoarAnimTicks();
        int atk = entity.getAttackAnimTicks();
        if (roar > 0) {
            float roarCurve = Mth.sin((roar / 35.0F) * (float) Math.PI);
            this.neck.xRot = 0.05F - roarCurve * 0.35F;
            this.head.zRot = Mth.sin(ageInTicks * 1.1F) * 0.16F * roarCurve;
            this.lowerJaw.xRot = roarCurve * 0.88F;
        } else if (atk > 0) {
            float bite = Mth.sin((atk / 12.0F) * (float) Math.PI);
            this.neck.xRot += bite * 0.42F;
            this.lowerJaw.xRot = bite * 0.78F;
        } else {
            this.lowerJaw.xRot = 0.06F + Math.max(0.0F, Mth.sin(ageInTicks * 0.07F)) * 0.07F;
        }

        this.leftLeg.xRot = Mth.cos(limbSwing * 0.52F) * 0.85F * limbSwingAmount;
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.52F + (float) Math.PI) * 0.85F * limbSwingAmount;
        this.body.y = 1.0F - Math.abs(Mth.sin(limbSwing * 0.52F)) * 1.4F * limbSwingAmount;
        this.body.zRot = Mth.sin(limbSwing * 0.52F) * 0.05F * limbSwingAmount;

        float sway = Mth.sin(ageInTicks * 0.06F + limbSwing * 0.35F) * (0.09F + limbSwingAmount * 0.22F);
        this.tail1.yRot = sway;
        this.tail2.yRot = sway * 1.2F;
        this.tail3.yRot = sway * 1.35F;
        this.leftArm.xRot = 0.45F + Mth.sin(ageInTicks * 0.09F) * 0.08F;
        this.rightArm.xRot = 0.45F - Mth.sin(ageInTicks * 0.09F) * 0.08F;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
