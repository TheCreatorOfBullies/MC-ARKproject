package com.arkcraft.client.model;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.entity.dino.RaptorEntity;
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

public class RaptorModel extends HierarchicalModel<RaptorEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(ArkCraftMod.MODID, "raptor"), "main");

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

    public RaptorModel(ModelPart bakedRoot) {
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

        // Sleek muscular Utahraptor torso & chest out of tapered micro-cubes
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, -5.0F, -9.0F, 9.0F, 9.5F, 11.0F)
                        .texOffs(40, 0).addBox(-4.0F, -4.5F, 2.0F, 8.0F, 8.5F, 8.0F)
                        .texOffs(0, 21).addBox(-3.6F, -5.8F, -8.0F, 7.2F, 1.2F, 16.5F)
                        // Dorsal feather quill ridge
                        .texOffs(48, 21).addBox(-0.6F, -7.0F, -7.0F, 1.2F, 1.4F, 14.0F),
                PartPose.offset(0.0F, 7.5F, 0.0F));

        // Raptor Saddle (visible when saddled!)
        body.addOrReplaceChild("saddle",
                CubeListBuilder.create()
                        .texOffs(0, 96).addBox(-4.9F, -5.6F, -5.5F, 9.8F, 4.5F, 9.5F)
                        .texOffs(40, 96).addBox(-3.0F, -7.2F, -5.8F, 6.0F, 2.0F, 2.2F)
                        .texOffs(40, 102).addBox(-3.2F, -6.8F, 2.2F, 6.4F, 1.6F, 2.0F)
                        .texOffs(58, 96).addBox(-5.2F, -1.2F, -2.5F, 10.4F, 5.2F, 2.2F),
                PartPose.ZERO);

        // S-curved theropod neck + neck feathers
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-2.6F, -7.5F, -3.0F, 5.2F, 8.5F, 5.5F)
                        .texOffs(96, 0).addBox(-2.2F, -12.0F, -3.4F, 4.4F, 5.5F, 4.8F)
                        .texOffs(114, 0).addBox(-0.8F, -12.5F, 1.0F, 1.6F, 10.0F, 2.2F),
                PartPose.offsetAndRotation(0.0F, -2.2F, -8.5F, 0.35F, 0.0F, 0.0F));

        // Detailed ARK Utahraptor skull, snout, teeth & feather crown!
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-3.0F, -4.5F, -5.0F, 6.0F, 4.8F, 5.8F)
                        .texOffs(24, 40).addBox(-2.2F, -4.0F, -11.0F, 4.4F, 3.4F, 6.2F)
                        .texOffs(46, 40).addBox(-1.7F, -3.4F, -13.2F, 3.4F, 2.7F, 2.4F)
                        // Brow crests
                        .texOffs(58, 40).addBox(-3.3F, -4.8F, -4.2F, 6.6F, 1.2F, 3.2F)
                        // Upper micro-voxel serrated teeth
                        .texOffs(78, 40).addBox(-1.9F, -0.7F, -12.4F, 3.8F, 0.9F, 7.0F)
                        // Swept-back ARK Raptor head feathers!
                        .texOffs(100, 40).addBox(-1.2F, -6.2F, -2.5F, 2.4F, 2.2F, 6.5F)
                        .texOffs(100, 50).addBox(-0.8F, -7.2F, 1.5F, 1.6F, 2.0F, 5.5F),
                PartPose.offsetAndRotation(0.0F, -11.2F, -1.2F, -0.26F, 0.0F, 0.0F));

        head.addOrReplaceChild("lower_jaw",
                CubeListBuilder.create()
                        .texOffs(0, 52).addBox(-2.4F, 0.0F, -4.5F, 4.8F, 1.8F, 4.8F)
                        .texOffs(20, 52).addBox(-1.6F, 0.0F, -11.8F, 3.2F, 1.4F, 7.5F)
                        .texOffs(42, 52).addBox(-1.4F, -0.6F, -11.2F, 2.8F, 0.7F, 6.2F),
                PartPose.offset(0.0F, -0.8F, -0.8F));

        // Feathered grasping forearms & 3 claws
        body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 62).addBox(0.0F, 0.0F, -1.4F, 2.2F, 5.5F, 2.8F)
                        .texOffs(10, 62).addBox(0.2F, 4.8F, -3.8F, 1.8F, 2.0F, 4.2F)
                        // Forearm wing feathers
                        .texOffs(22, 62).addBox(1.5F, 1.5F, 0.8F, 0.8F, 5.2F, 3.8F),
                PartPose.offsetAndRotation(4.2F, 0.5F, -7.2F, 0.35F, 0.0F, -0.12F));

        body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(0, 62).mirror().addBox(-2.2F, 0.0F, -1.4F, 2.2F, 5.5F, 2.8F)
                        .texOffs(10, 62).mirror().addBox(-2.0F, 4.8F, -3.8F, 1.8F, 2.0F, 4.2F)
                        .texOffs(22, 62).mirror().addBox(-2.3F, 1.5F, 0.8F, 0.8F, 5.2F, 3.8F),
                PartPose.offsetAndRotation(-4.2F, 0.5F, -7.2F, 0.35F, 0.0F, 0.12F));

        // 3-segment stiff counterbalance tail + feathered tail fan
        PartDefinition tail1 = body.addOrReplaceChild("tail1",
                CubeListBuilder.create()
                        .texOffs(34, 60).addBox(-3.0F, -3.2F, 0.0F, 6.0F, 6.2F, 10.0F),
                PartPose.offset(0.0F, -1.5F, 9.5F));

        PartDefinition tail2 = tail1.addOrReplaceChild("tail2",
                CubeListBuilder.create()
                        .texOffs(66, 60).addBox(-2.1F, -2.3F, 0.0F, 4.2F, 4.4F, 11.0F),
                PartPose.offset(0.0F, -0.4F, 9.5F));

        tail2.addOrReplaceChild("tail3",
                CubeListBuilder.create()
                        .texOffs(96, 60).addBox(-1.3F, -1.4F, 0.0F, 2.6F, 2.8F, 10.0F)
                        // Feathered tail frond!
                        .texOffs(74, 76).addBox(-3.8F, -0.6F, 3.5F, 7.6F, 1.2F, 9.5F),
                PartPose.offset(0.0F, -0.2F, 10.5F));

        // Powerful digitigrade legs + iconic curved Utahraptor sickle toe-claw reaching Y=24.0F!
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(0, 74).addBox(-2.2F, -2.0F, -3.2F, 4.4F, 8.5F, 6.4F)
                        .texOffs(22, 74).addBox(-1.6F, 6.0F, -0.5F, 3.2F, 7.5F, 3.6F)
                        .texOffs(36, 74).addBox(-2.0F, 13.0F, -4.6F, 4.0F, 1.5F, 6.2F)
                        // Raised curved inner sickle claw!
                        .texOffs(58, 74).addBox(-2.6F, 10.6F, -5.4F, 1.0F, 3.2F, 2.6F),
                PartPose.offset(4.2F, 9.5F, 2.0F));

        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 74).mirror().addBox(-2.2F, -2.0F, -3.2F, 4.4F, 8.5F, 6.4F)
                        .texOffs(22, 74).mirror().addBox(-1.6F, 6.0F, -0.5F, 3.2F, 7.5F, 3.6F)
                        .texOffs(36, 74).mirror().addBox(-2.0F, 13.0F, -4.6F, 4.0F, 1.5F, 6.2F)
                        .texOffs(58, 74).mirror().addBox(1.6F, 10.6F, -5.4F, 1.0F, 3.2F, 2.6F),
                PartPose.offset(-4.2F, 9.5F, 2.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(RaptorEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.saddle.visible = entity.hasSaddle();

        if (entity.isUnconscious()) {
            this.root.zRot = 1.50F;
            this.root.y = 12.0F;
            this.neck.xRot = 0.5F;
            this.lowerJaw.xRot = 0.18F;
            this.body.xScale = 1.0F + Mth.sin(ageInTicks * 0.09F) * 0.025F;
            return;
        }

        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.65F;
        this.head.xRot = -0.26F + headPitch * ((float) Math.PI / 180F) * 0.5F;
        this.neck.xRot = 0.35F + Mth.sin(ageInTicks * 0.07F) * 0.04F - limbSwingAmount * 0.25F;

        int atk = entity.getAttackAnimTicks();
        if (atk > 0) {
            float bite = Mth.sin((atk / 12.0F) * (float) Math.PI);
            this.lowerJaw.xRot = bite * 0.68F;
            this.neck.xRot += bite * 0.35F;
        } else {
            this.lowerJaw.xRot = 0.05F + Math.max(0.0F, Mth.sin(ageInTicks * 0.08F)) * 0.06F;
        }

        this.leftLeg.xRot = Mth.cos(limbSwing * 0.66F) * 1.15F * limbSwingAmount;
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.66F + (float) Math.PI) * 1.15F * limbSwingAmount;
        this.body.y = 7.5F - Math.abs(Mth.sin(limbSwing * 0.66F)) * 1.2F * limbSwingAmount;

        float sway = Mth.sin(ageInTicks * 0.08F + limbSwing * 0.45F) * (0.10F + limbSwingAmount * 0.22F);
        this.tail1.yRot = sway;
        this.tail2.yRot = sway * 1.15F;
        this.tail3.yRot = sway * 1.25F;
        this.leftArm.xRot = 0.35F + Mth.sin(ageInTicks * 0.1F) * 0.08F;
        this.rightArm.xRot = 0.35F - Mth.sin(ageInTicks * 0.1F) * 0.08F;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
