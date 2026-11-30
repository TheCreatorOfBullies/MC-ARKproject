package com.arkcraft.client.model;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.entity.dino.DodoEntity;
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

public class DodoModel extends HierarchicalModel<DodoEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(ArkCraftMod.MODID, "dodo"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart lowerBeak;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart tail;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public DodoModel(ModelPart bakedRoot) {
        this.root = bakedRoot;
        this.body = bakedRoot.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.lowerBeak = this.head.getChild("lower_beak");
        this.leftWing = this.body.getChild("left_wing");
        this.rightWing = this.body.getChild("right_wing");
        this.tail = this.body.getChild("tail");
        this.leftLeg = bakedRoot.getChild("left_leg");
        this.rightLeg = bakedRoot.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Plump multi-layered micro-voxel Dodo torso
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -5.0F, -6.0F, 10.0F, 9.0F, 12.0F)
                        .texOffs(0, 22).addBox(-4.2F, -6.0F, -4.8F, 8.4F, 1.5F, 9.6F)
                        .texOffs(36, 22).addBox(-4.0F, -4.0F, -7.2F, 8.0F, 7.0F, 2.0F)
                        .texOffs(0, 34).addBox(-4.2F, 3.5F, -4.5F, 8.4F, 1.5F, 9.0F),
                PartPose.offset(0.0F, 13.5F, 0.0F));

        // Curved S-neck
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(44, 0).addBox(-2.4F, -6.0F, -2.2F, 4.8F, 7.0F, 4.4F)
                        .texOffs(44, 12).addBox(-2.0F, -9.5F, -2.5F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -2.5F, -6.0F, 0.22F, 0.0F, 0.0F));

        // Sculpted Dodo head & iconic bulbous hooked beak
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-2.6F, -4.2F, -3.5F, 5.2F, 4.6F, 5.0F)
                        // Eye sockets / brow micro-cubes
                        .texOffs(22, 46).addBox(-2.85F, -3.2F, -2.2F, 5.7F, 1.4F, 1.8F)
                        // Upper beak bridge
                        .texOffs(38, 46).addBox(-1.6F, -3.0F, -7.0F, 3.2F, 2.0F, 3.8F)
                        // Bulbous hooked tip of ARK Dodo beak!
                        .texOffs(52, 46).addBox(-1.8F, -3.3F, -9.6F, 3.6F, 2.8F, 2.8F)
                        .texOffs(52, 53).addBox(-1.3F, -0.8F, -9.8F, 2.6F, 1.1F, 1.4F),
                PartPose.offsetAndRotation(0.0F, -9.0F, -0.5F, -0.18F, 0.0F, 0.0F));

        head.addOrReplaceChild("lower_beak",
                CubeListBuilder.create()
                        .texOffs(38, 53).addBox(-1.3F, 0.0F, -5.2F, 2.6F, 1.1F, 5.2F),
                PartPose.offset(0.0F, -1.0F, -3.2F));

        // Stubby layered wings
        body.addOrReplaceChild("left_wing",
                CubeListBuilder.create()
                        .texOffs(64, 0).addBox(0.0F, 0.0F, -3.5F, 1.6F, 5.5F, 7.0F)
                        .texOffs(64, 13).addBox(0.2F, 4.8F, -2.0F, 1.2F, 2.0F, 4.8F),
                PartPose.offset(5.0F, -3.5F, -0.5F));

        body.addOrReplaceChild("right_wing",
                CubeListBuilder.create()
                        .texOffs(64, 0).mirror().addBox(-1.6F, 0.0F, -3.5F, 1.6F, 5.5F, 7.0F)
                        .texOffs(64, 13).mirror().addBox(-1.4F, 4.8F, -2.0F, 1.2F, 2.0F, 4.8F),
                PartPose.offset(-5.0F, -3.5F, -0.5F));

        // Curly tufted Dodo tail plume
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 4.5F, 4.0F)
                        .texOffs(82, 10).addBox(-3.0F, -4.5F, 2.5F, 6.0F, 4.5F, 3.5F)
                        .texOffs(82, 19).addBox(-2.0F, -5.8F, 4.2F, 4.0F, 2.5F, 2.5F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 5.8F, 0.25F, 0.0F, 0.0F));

        // Scaly legs & 3-toed feet reaching Y=24.0F!
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-1.4F, 0.0F, -1.4F, 2.8F, 3.5F, 2.8F)
                        .texOffs(102, 7).addBox(-0.9F, 3.5F, -0.9F, 1.8F, 4.0F, 1.8F)
                        .texOffs(102, 14).addBox(-1.8F, 7.2F, -3.2F, 3.6F, 0.8F, 4.4F),
                PartPose.offset(2.6F, 16.0F, 0.5F));

        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(102, 0).mirror().addBox(-1.4F, 0.0F, -1.4F, 2.8F, 3.5F, 2.8F)
                        .texOffs(102, 7).mirror().addBox(-0.9F, 3.5F, -0.9F, 1.8F, 4.0F, 1.8F)
                        .texOffs(102, 14).mirror().addBox(-1.8F, 7.2F, -3.2F, 3.6F, 0.8F, 4.4F),
                PartPose.offset(-2.6F, 16.0F, 0.5F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(DodoEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        if (entity.isUnconscious()) {
            this.root.zRot = 1.48F;
            this.root.y = 6.5F;
            this.neck.xRot = 0.45F;
            this.body.xScale = 1.0F + Mth.sin(ageInTicks * 0.1F) * 0.03F;
            return;
        }

        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.65F;
        this.head.xRot = -0.18F + headPitch * ((float) Math.PI / 180F) * 0.5F;
        this.neck.xRot = 0.22F + Mth.sin(ageInTicks * 0.08F) * 0.05F + Mth.cos(limbSwing * 0.8F) * 0.12F * limbSwingAmount;
        this.lowerBeak.xRot = 0.06F + Math.max(0.0F, Mth.sin(ageInTicks * 0.12F)) * 0.12F;

        this.leftLeg.xRot = Mth.cos(limbSwing * 0.85F) * 1.15F * limbSwingAmount;
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.85F + (float) Math.PI) * 1.15F * limbSwingAmount;

        float flap = !entity.onGround() ? Math.abs(Mth.sin(ageInTicks * 0.85F)) * 1.1F : Math.abs(Mth.sin(limbSwing * 0.9F)) * 0.25F * limbSwingAmount;
        this.leftWing.zRot = -flap;
        this.rightWing.zRot = flap;
        this.tail.yRot = Mth.cos(limbSwing * 0.6F) * 0.25F * limbSwingAmount;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
