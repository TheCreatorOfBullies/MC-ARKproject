package com.arkcraft.client.model;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.entity.dino.PteranodonEntity;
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

public class PteranodonModel extends HierarchicalModel<PteranodonEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(ArkCraftMod.MODID, "pteranodon"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart saddle;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart lowerBeak;
    private final ModelPart leftWingInner;
    private final ModelPart leftWingOuter;
    private final ModelPart rightWingInner;
    private final ModelPart rightWingOuter;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public PteranodonModel(ModelPart bakedRoot) {
        this.root = bakedRoot;
        this.body = bakedRoot.getChild("body");
        this.saddle = this.body.getChild("saddle");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.lowerBeak = this.head.getChild("lower_beak");
        this.leftWingInner = this.body.getChild("left_wing_inner");
        this.leftWingOuter = this.leftWingInner.getChild("left_wing_outer");
        this.rightWingInner = this.body.getChild("right_wing_inner");
        this.rightWingOuter = this.rightWingInner.getChild("right_wing_outer");
        this.leftLeg = this.body.getChild("left_leg");
        this.rightLeg = this.body.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Aerodynamic Pteranodon chest, sternum & short tapering tail
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.2F, -3.8F, -7.5F, 8.4F, 7.2F, 12.5F)
                        .texOffs(42, 0).addBox(-3.2F, -3.0F, 5.0F, 6.4F, 5.0F, 5.5F)
                        .texOffs(66, 0).addBox(-1.6F, -2.0F, 10.2F, 3.2F, 2.5F, 4.5F),
                PartPose.offset(0.0F, 15.0F, 0.0F));

        // Flight Saddle
        body.addOrReplaceChild("saddle",
                CubeListBuilder.create()
                        .texOffs(0, 100).addBox(-4.6F, -4.4F, -4.5F, 9.2F, 3.6F, 8.5F)
                        .texOffs(36, 100).addBox(-2.6F, -5.8F, -4.8F, 5.2F, 1.8F, 2.0F),
                PartPose.ZERO);

        // Slender arched neck
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-2.0F, -6.5F, -2.5F, 4.0F, 7.5F, 4.2F),
                PartPose.offsetAndRotation(0.0F, -1.5F, -7.0F, 0.42F, 0.0F, 0.0F));

        // Iconic ARK Pteranodon Long Pointed Beak + Swept-Back Cranial Crest!
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-2.5F, -3.8F, -4.5F, 5.0F, 4.2F, 5.2F)
                        // Tapered upper spear-beak (3 micro-voxel steps!)
                        .texOffs(22, 22).addBox(-1.6F, -2.8F, -11.5F, 3.2F, 2.4F, 7.2F)
                        .texOffs(44, 22).addBox(-1.1F, -2.2F, -18.0F, 2.2F, 1.8F, 6.8F)
                        .texOffs(64, 22).addBox(-0.7F, -1.8F, -22.5F, 1.4F, 1.2F, 4.8F)
                        // Swept-back ARK cranial crest!
                        .texOffs(80, 22).addBox(-1.2F, -5.2F, 0.2F, 2.4F, 2.8F, 7.5F)
                        .texOffs(100, 22).addBox(-0.8F, -6.4F, 6.8F, 1.6F, 2.2F, 7.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, -0.8F, -0.35F, 0.0F, 0.0F));

        head.addOrReplaceChild("lower_beak",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-1.2F, 0.0F, -14.5F, 2.4F, 1.2F, 13.5F)
                        .texOffs(34, 34).addBox(-0.6F, 0.0F, -20.5F, 1.2F, 0.9F, 6.2F),
                PartPose.offset(0.0F, -0.8F, -1.0F));

        // Left Articulated Wing (Inner Arm + Wing Claw + Membrane + Outer Wing Finger!)
        PartDefinition leftInner = body.addOrReplaceChild("left_wing_inner",
                CubeListBuilder.create()
                        .texOffs(0, 50).addBox(0.0F, -1.0F, -2.2F, 13.0F, 2.0F, 2.4F)
                        // Wing thumb claws
                        .texOffs(32, 50).addBox(11.8F, -0.8F, -4.4F, 1.8F, 1.5F, 2.4F)
                        // Inner leathery membrane
                        .texOffs(0, 56).addBox(0.0F, -0.2F, 0.0F, 13.0F, 0.5F, 11.5F),
                PartPose.offset(4.0F, -1.8F, -5.5F));

        leftInner.addOrReplaceChild("left_wing_outer",
                CubeListBuilder.create()
                        .texOffs(50, 50).addBox(0.0F, -0.8F, -1.8F, 18.0F, 1.5F, 1.8F)
                        // Tapered outer wing membrane
                        .texOffs(50, 56).addBox(0.0F, -0.2F, -0.2F, 18.0F, 0.4F, 9.5F),
                PartPose.offset(13.0F, 0.0F, 0.0F));

        // Right Articulated Wing
        PartDefinition rightInner = body.addOrReplaceChild("right_wing_inner",
                CubeListBuilder.create()
                        .texOffs(0, 50).mirror().addBox(-13.0F, -1.0F, -2.2F, 13.0F, 2.0F, 2.4F)
                        .texOffs(32, 50).mirror().addBox(-13.6F, -0.8F, -4.4F, 1.8F, 1.5F, 2.4F)
                        .texOffs(0, 56).mirror().addBox(-13.0F, -0.2F, 0.0F, 13.0F, 0.5F, 11.5F),
                PartPose.offset(-4.0F, -1.8F, -5.5F));

        rightInner.addOrReplaceChild("right_wing_outer",
                CubeListBuilder.create()
                        .texOffs(50, 50).mirror().addBox(-18.0F, -0.8F, -1.8F, 18.0F, 1.5F, 1.8F)
                        .texOffs(50, 56).mirror().addBox(-18.0F, -0.2F, -0.2F, 18.0F, 0.4F, 9.5F),
                PartPose.offset(-13.0F, 0.0F, 0.0F));

        // Slender hind legs reaching Y=24.0F when standing
        body.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(0, 74).addBox(-1.1F, 0.0F, -1.1F, 2.2F, 8.2F, 2.2F)
                        .texOffs(10, 74).addBox(-1.6F, 8.0F, -3.0F, 3.2F, 1.0F, 4.0F),
                PartPose.offset(2.4F, 0.0F, 4.5F));

        body.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 74).mirror().addBox(-1.1F, 0.0F, -1.1F, 2.2F, 8.2F, 2.2F)
                        .texOffs(10, 74).mirror().addBox(-1.6F, 8.0F, -3.0F, 3.2F, 1.0F, 4.0F),
                PartPose.offset(-2.4F, 0.0F, 4.5F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(PteranodonEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.saddle.visible = entity.hasSaddle();

        if (entity.isUnconscious()) {
            this.root.zRot = 1.48F;
            this.root.y = 8.0F;
            this.leftWingInner.zRot = 1.1F;
            this.leftWingOuter.zRot = -1.8F;
            this.rightWingInner.zRot = -1.1F;
            this.rightWingOuter.zRot = 1.8F;
            return;
        }

        // Barrel Roll 360-degree spin!
        int rollTicks = entity.getRoarAnimTicks();
        if (rollTicks > 0) {
            this.body.zRot = ((14 - rollTicks) / 14.0F) * ((float) Math.PI * 2.0F);
        }

        boolean airborne = entity.isFlying() || !entity.onGround();
        if (airborne) {
            this.body.xRot = 0.08F;
            this.neck.xRot = 0.12F;
            this.head.xRot = -0.10F + headPitch * ((float) Math.PI / 180F) * 0.4F;
            this.leftLeg.xRot = 1.25F;
            this.rightLeg.xRot = 1.25F;

            float flap = Mth.sin(ageInTicks * 0.34F) * 0.55F;
            this.leftWingInner.zRot = flap;
            this.leftWingOuter.zRot = flap * 0.65F;
            this.rightWingInner.zRot = -flap;
            this.rightWingOuter.zRot = -flap * 0.65F;
        } else {
            // Quadrupedal folded-wing ARK beach walk!
            this.body.xRot = -0.22F;
            this.head.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.55F;
            this.head.xRot = -0.20F + headPitch * ((float) Math.PI / 180F) * 0.4F;

            this.leftWingInner.zRot = 1.18F;
            this.leftWingOuter.zRot = -2.25F;
            this.rightWingInner.zRot = -1.18F;
            this.rightWingOuter.zRot = 2.25F;

            this.leftWingInner.xRot = Mth.cos(limbSwing * 0.66F) * 0.45F * limbSwingAmount;
            this.rightWingInner.xRot = Mth.cos(limbSwing * 0.66F + (float) Math.PI) * 0.45F * limbSwingAmount;
            this.leftLeg.xRot = Mth.cos(limbSwing * 0.66F + (float) Math.PI) * 0.65F * limbSwingAmount;
            this.rightLeg.xRot = Mth.cos(limbSwing * 0.66F) * 0.65F * limbSwingAmount;
        }

        int atk = entity.getAttackAnimTicks();
        this.lowerBeak.xRot = atk > 0 ? Mth.sin((atk / 12.0F) * (float) Math.PI) * 0.55F : 0.04F;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
