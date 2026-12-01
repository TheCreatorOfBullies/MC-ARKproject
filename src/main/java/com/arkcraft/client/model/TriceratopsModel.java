package com.arkcraft.client.model;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.entity.dino.TriceratopsEntity;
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

public class TriceratopsModel extends HierarchicalModel<TriceratopsEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(ArkCraftMod.MODID, "triceratops"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart saddle;
    private final ModelPart head;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart frontLeftLeg;
    private final ModelPart frontRightLeg;
    private final ModelPart backLeftLeg;
    private final ModelPart backRightLeg;

    public TriceratopsModel(ModelPart bakedRoot) {
        this.root = bakedRoot;
        this.body = bakedRoot.getChild("body");
        this.saddle = this.body.getChild("saddle");
        this.head = this.body.getChild("head");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.frontLeftLeg = bakedRoot.getChild("front_left_leg");
        this.frontRightLeg = bakedRoot.getChild("front_right_leg");
        this.backLeftLeg = bakedRoot.getChild("back_left_leg");
        this.backRightLeg = bakedRoot.getChild("back_right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Massive barrel ribcage, shoulders & arched dorsal spine
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8.5F, -8.5F, -12.0F, 17.0F, 15.0F, 24.0F)
                        .texOffs(82, 0).addBox(-7.5F, -10.2F, -9.0F, 15.0F, 2.2F, 18.0F)
                        .texOffs(82, 22).addBox(-8.0F, -7.0F, -15.0F, 16.0F, 12.5F, 4.0F)
                        // Dorsal osteoderm ridge micro-cubes
                        .texOffs(0, 40).addBox(-1.2F, -11.2F, -8.0F, 2.4F, 1.4F, 18.0F),
                PartPose.offset(0.0F, 8.5F, 0.0F));

        // Trike Saddle
        body.addOrReplaceChild("saddle",
                CubeListBuilder.create()
                        .texOffs(0, 100).addBox(-9.0F, -10.8F, -6.5F, 18.0F, 5.5F, 12.0F)
                        .texOffs(62, 100).addBox(-5.0F, -12.8F, -6.8F, 10.0F, 2.4F, 2.5F)
                        .texOffs(62, 106).addBox(-5.5F, -12.5F, 3.5F, 11.0F, 2.2F, 2.5F),
                PartPose.ZERO);

        // Iconic Sculpted Triceratops Head, Scalloped Bony Frill, Beak & 3 Horns!
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        // Skull & cheeks
                        .texOffs(0, 60).addBox(-5.5F, -4.5F, -9.0F, 11.0F, 8.5F, 9.0F)
                        // Rostral parrot-like beak
                        .texOffs(40, 60).addBox(-3.8F, -2.5F, -15.5F, 7.6F, 6.2F, 6.8F)
                        .texOffs(70, 60).addBox(-2.4F, -1.0F, -18.2F, 4.8F, 4.8F, 3.0F)
                        // Nasal horn
                        .texOffs(88, 60).addBox(-1.1F, -6.2F, -16.8F, 2.2F, 4.2F, 2.2F)
                        // Broad multi-tier scalloped bony Neck Frill + marginal spikes!
                        .texOffs(0, 78).addBox(-9.5F, -12.5F, -2.5F, 19.0F, 13.5F, 2.6F)
                        .texOffs(44, 78).addBox(-11.0F, -10.5F, -2.2F, 22.0F, 9.0F, 2.2F)
                        .texOffs(94, 78).addBox(-7.5F, -14.2F, -2.2F, 15.0F, 2.2F, 2.2F)
                        // Frill crown spikes
                        .texOffs(94, 84).addBox(-8.5F, -15.2F, -2.0F, 2.0F, 1.5F, 1.8F)
                        .texOffs(94, 84).addBox(-3.5F, -15.6F, -2.0F, 2.0F, 1.5F, 1.8F)
                        .texOffs(94, 84).addBox(1.5F, -15.6F, -2.0F, 2.0F, 1.5F, 1.8F)
                        .texOffs(94, 84).addBox(6.5F, -15.2F, -2.0F, 2.0F, 1.5F, 1.8F),
                PartPose.offset(0.0F, -1.5F, -15.0F));

        // Left & Right Long Forward-Curving Segmented Brow Horns!
        head.addOrReplaceChild("left_brow_horn",
                CubeListBuilder.create()
                        .texOffs(98, 60).addBox(-1.3F, -1.3F, -8.5F, 2.6F, 2.6F, 8.5F)
                        .texOffs(98, 72).addBox(-0.9F, -1.8F, -15.5F, 1.8F, 1.8F, 7.5F),
                PartPose.offsetAndRotation(4.2F, -5.2F, -5.5F, -0.28F, -0.08F, 0.0F));

        head.addOrReplaceChild("right_brow_horn",
                CubeListBuilder.create()
                        .texOffs(98, 60).mirror().addBox(-1.3F, -1.3F, -8.5F, 2.6F, 2.6F, 8.5F)
                        .texOffs(98, 72).mirror().addBox(-0.9F, -1.8F, -15.5F, 1.8F, 1.8F, 7.5F),
                PartPose.offsetAndRotation(-4.2F, -5.2F, -5.5F, -0.28F, 0.08F, 0.0F));

        // Heavy tapering tail
        PartDefinition tail1 = body.addOrReplaceChild("tail1",
                CubeListBuilder.create()
                        .texOffs(128, 0).addBox(-4.5F, -4.0F, 0.0F, 9.0F, 8.5F, 10.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 11.5F, -0.14F, 0.0F, 0.0F));

        tail1.addOrReplaceChild("tail2",
                CubeListBuilder.create()
                        .texOffs(128, 20).addBox(-2.8F, -2.8F, 0.0F, 5.6F, 5.6F, 10.5F)
                        .texOffs(128, 38).addBox(-1.5F, -1.6F, 10.0F, 3.0F, 3.2F, 6.5F),
                PartPose.offset(0.0F, 0.2F, 9.5F));

        // 4 sturdy columnar legs reaching Y=24.0F
        CubeListBuilder frontLegCubes = CubeListBuilder.create()
                .texOffs(168, 0).addBox(-2.8F, -2.0F, -2.8F, 5.6F, 7.5F, 5.6F)
                .texOffs(168, 14).addBox(-2.3F, 5.5F, -2.3F, 4.6F, 6.5F, 4.6F)
                .texOffs(168, 26).addBox(-2.7F, 11.2F, -3.4F, 5.4F, 1.8F, 5.8F);

        CubeListBuilder backLegCubes = CubeListBuilder.create()
                .texOffs(194, 0).addBox(-3.2F, -2.5F, -3.2F, 6.4F, 8.5F, 6.4F)
                .texOffs(194, 16).addBox(-2.5F, 6.0F, -2.5F, 5.0F, 6.0F, 5.0F)
                .texOffs(194, 28).addBox(-2.9F, 11.2F, -3.5F, 5.8F, 1.8F, 6.0F);

        root.addOrReplaceChild("front_left_leg", frontLegCubes, PartPose.offset(5.8F, 11.0F, -9.5F));
        root.addOrReplaceChild("front_right_leg", frontLegCubes, PartPose.offset(-5.8F, 11.0F, -9.5F));
        root.addOrReplaceChild("back_left_leg", backLegCubes, PartPose.offset(6.2F, 11.0F, 8.5F));
        root.addOrReplaceChild("back_right_leg", backLegCubes, PartPose.offset(-6.2F, 11.0F, 8.5F));

        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public void setupAnim(TriceratopsEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.saddle.visible = entity.hasSaddle();

        if (entity.isUnconscious()) {
            this.root.zRot = 1.48F;
            this.root.y = 11.5F;
            this.head.xRot = 0.25F;
            this.body.xScale = 1.0F + Mth.sin(ageInTicks * 0.08F) * 0.025F;
            return;
        }

        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.45F;
        this.head.xRot = headPitch * ((float) Math.PI / 180F) * 0.35F + Mth.sin(ageInTicks * 0.06F) * 0.04F;

        int atk = entity.getAttackAnimTicks();
        if (atk > 0) {
            float gore = Mth.sin((atk / 12.0F) * (float) Math.PI);
            this.head.xRot -= gore * 0.55F;
        }

        this.frontLeftLeg.xRot = Mth.cos(limbSwing * 0.66F) * 0.85F * limbSwingAmount;
        this.backRightLeg.xRot = Mth.cos(limbSwing * 0.66F) * 0.85F * limbSwingAmount;
        this.frontRightLeg.xRot = Mth.cos(limbSwing * 0.66F + (float) Math.PI) * 0.85F * limbSwingAmount;
        this.backLeftLeg.xRot = Mth.cos(limbSwing * 0.66F + (float) Math.PI) * 0.85F * limbSwingAmount;

        float tailSway = Mth.cos(ageInTicks * 0.07F + limbSwing * 0.4F) * (0.12F + limbSwingAmount * 0.2F);
        this.tail1.yRot = tailSway;
        this.tail2.yRot = tailSway * 1.2F;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
