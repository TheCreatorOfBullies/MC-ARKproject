package com.arkcraft.client.renderer;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.client.ClientSurvivorCache;
import com.arkcraft.client.gui.ArkGuiWidgets;
import com.arkcraft.survivor.SurvivorData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArkCraftMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ArkFirstPersonRenderer {
    public static final ModelLayerLocation SURVIVOR_HAND_LAYER =
            new ModelLayerLocation(new ResourceLocation(ArkCraftMod.MODID, "survivor_hand"), "main");

    private static final ResourceLocation HAND_TEXTURE =
            new ResourceLocation(ArkCraftMod.MODID, "textures/entity/survivor_hand.png");
    private static final ResourceLocation IMPLANT_TEXTURE =
            new ResourceLocation(ArkCraftMod.MODID, "textures/entity/specimen_implant_glow.png");

    private static ModelPart bakedRoot;

    public static LayerDefinition createHandLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Micro-voxel articulated arm & 5-finger hand (scaled by 0.5 in renderer so 1 unit = 0.5 pixel micro-cube!)
        PartDefinition forearm = root.addOrReplaceChild("forearm",
                CubeListBuilder.create()
                        // Muscular upper forearm
                        .texOffs(0, 0).addBox(-3.5F, -10.0F, -3.5F, 7.0F, 6.0F, 7.0F)
                        // Tapered lower forearm & wrist tendons
                        .texOffs(0, 14).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                        // Wristband / survivor wrap subtle detail
                        .texOffs(24, 14).addBox(-3.1F, -0.5F, -3.1F, 6.2F, 1.5F, 6.2F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // Specimen Implant socket & diamond crystal on wrist
        forearm.addOrReplaceChild("implant",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.2F, -3.2F, -3.6F, 2.4F, 2.4F, 0.9F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));

        // Sculpted anatomical palm
        PartDefinition palm = forearm.addOrReplaceChild("palm",
                CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-3.2F, 1.0F, -2.2F, 6.4F, 4.2F, 4.4F)
                        // Knuckle ridge
                        .texOffs(22, 26).addBox(-3.0F, 4.8F, -2.3F, 6.0F, 1.0F, 4.5F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // Articulated Thumb (2 phalanges)
        palm.addOrReplaceChild("thumb",
                CubeListBuilder.create()
                        .texOffs(0, 36).addBox(-1.1F, 0.0F, -1.1F, 2.0F, 2.6F, 2.0F)
                        .texOffs(8, 36).addBox(-1.0F, 2.4F, -1.0F, 1.8F, 2.0F, 1.8F),
                PartPose.offsetAndRotation(-3.3F, 1.8F, -1.2F, -0.25F, 0.0F, 0.42F));

        // 4 Articulated Fingers (Index, Middle, Ring, Pinky)
        palm.addOrReplaceChild("index_finger",
                CubeListBuilder.create()
                        .texOffs(16, 36).addBox(-0.75F, 0.0F, -0.8F, 1.5F, 2.6F, 1.6F)
                        .texOffs(24, 36).addBox(-0.7F, 2.4F, -0.75F, 1.4F, 2.2F, 1.5F),
                PartPose.offset(-2.2F, 5.2F, -0.8F));

        palm.addOrReplaceChild("middle_finger",
                CubeListBuilder.create()
                        .texOffs(16, 36).addBox(-0.75F, 0.0F, -0.8F, 1.5F, 2.9F, 1.6F)
                        .texOffs(24, 36).addBox(-0.7F, 2.7F, -0.75F, 1.4F, 2.3F, 1.5F),
                PartPose.offset(-0.7F, 5.2F, -0.9F));

        palm.addOrReplaceChild("ring_finger",
                CubeListBuilder.create()
                        .texOffs(16, 36).addBox(-0.75F, 0.0F, -0.8F, 1.5F, 2.6F, 1.6F)
                        .texOffs(24, 36).addBox(-0.7F, 2.4F, -0.75F, 1.4F, 2.1F, 1.5F),
                PartPose.offset(0.8F, 5.2F, -0.8F));

        palm.addOrReplaceChild("pinky_finger",
                CubeListBuilder.create()
                        .texOffs(16, 36).addBox(-0.7F, 0.0F, -0.75F, 1.35F, 2.1F, 1.4F)
                        .texOffs(24, 36).addBox(-0.65F, 2.0F, -0.7F, 1.25F, 1.8F, 1.3F),
                PartPose.offset(2.2F, 5.0F, -0.6F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static ModelPart ensureModel() {
        if (bakedRoot == null) {
            bakedRoot = Minecraft.getInstance().getEntityModels().bakeLayer(SURVIVOR_HAND_LAYER);
        }
        return bakedRoot;
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        AbstractClientPlayer player = mc.player;
        if (player == null) return;

        PoseStack pose = event.getPoseStack();
        float pt = event.getPartialTick();
        float ageTicks = player.tickCount + pt;

        // Subtle realistic ARK breathing & movement inertia bobbing
        float breathY = Mth.sin(ageTicks * 0.09F) * 0.012F;
        float breathRot = Mth.cos(ageTicks * 0.09F) * 0.6F;
        pose.translate(0.0F, breathY, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(breathRot));

        if (player.isSprinting() && !player.isUsingItem()) {
            float sprintPump = Mth.sin(ageTicks * 0.65F) * 0.045F;
            pose.translate(0.0F, Math.abs(sprintPump) * 0.5F, -sprintPump);
            pose.mulPose(Axis.XP.rotationDegrees(-8.0F + sprintPump * 90.0F));
        }

        if (ClientSurvivorCache.isLocalProne()) {
            pose.translate(0.0F, -0.08F, -0.05F);
            pose.mulPose(Axis.XP.rotationDegrees(14.0F));
        }

        // H-key ARK Specimen Implant Inspect Animation (renders left wrist up to eyes!)
        int inspect = ClientSurvivorCache.getImplantInspectTicks();
        if (inspect > 0 && event.getHand() == InteractionHand.MAIN_HAND) {
            float progress = inspect > 35 ? (45 - inspect) / 10.0F
                    : (inspect < 10 ? inspect / 10.0F : 1.0F);
            progress = Mth.clamp(progress, 0.0F, 1.0F);

            pose.pushPose();
            pose.translate(-0.34F * progress, -0.22F * progress, -0.52F * progress);
            pose.mulPose(Axis.YP.rotationDegrees(38.0F * progress));
            pose.mulPose(Axis.XP.rotationDegrees(-62.0F * progress));
            pose.mulPose(Axis.ZP.rotationDegrees(22.0F * progress));
            renderMicroVoxelHand(pose, event.getMultiBufferSource(), event.getPackedLight(),
                    player, HumanoidArm.LEFT, 0.15F);
            pose.popPose();
        }
    }

    @SubscribeEvent
    public static void onRenderArm(RenderArmEvent event) {
        AbstractClientPlayer player = event.getPlayer();
        event.setCanceled(true);
        float swing = player.getAttackAnim(Minecraft.getInstance().getFrameTime());
        renderMicroVoxelHand(event.getPoseStack(), event.getMultiBufferSource(),
                event.getPackedLight(), player, event.getArm(), swing);
    }

    public static void renderMicroVoxelHand(PoseStack pose, MultiBufferSource buffer, int packedLight,
                                            AbstractClientPlayer player, HumanoidArm arm, float curlAmount) {
        ModelPart root;
        try {
            root = ensureModel();
        } catch (Exception e) {
            return;
        }

        SurvivorData data = ClientSurvivorCache.getForPlayer(player);
        int skinHex = ArkGuiWidgets.SKIN_TONE_RGB[data.getSkinToneIndex()];
        float sr = ((skinHex >> 16) & 0xFF) / 255.0F;
        float sg = ((skinHex >> 8) & 0xFF) / 255.0F;
        float sb = (skinHex & 0xFF) / 255.0F;

        ModelPart forearm = root.getChild("forearm");
        ModelPart palm = forearm.getChild("palm");
        ModelPart implant = forearm.getChild("implant");

        // Natural relaxed finger curl + fist clench on punch swing!
        float fingerCurl = 0.22F + Mth.sin(curlAmount * (float) Math.PI) * 1.05F;
        palm.getChild("index_finger").xRot = fingerCurl;
        palm.getChild("middle_finger").xRot = fingerCurl * 1.08F;
        palm.getChild("ring_finger").xRot = fingerCurl * 1.12F;
        palm.getChild("pinky_finger").xRot = fingerCurl * 1.16F;
        palm.getChild("thumb").xRot = -0.25F - fingerCurl * 0.45F;

        boolean isLeft = (arm == HumanoidArm.LEFT);
        implant.visible = false; // Rendered separately with full-bright glow below!

        pose.pushPose();
        float side = isLeft ? -1.0F : 1.0F;
        float thick = data.getArmThickness();
        pose.translate(side * 0.56F, -0.52F, -0.72F);
        pose.mulPose(Axis.YP.rotationDegrees(side * 42.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(side * -18.0F));
        pose.mulPose(Axis.XP.rotationDegrees(-68.0F));
        if (isLeft) {
            pose.scale(-0.072F * thick, 0.072F, 0.072F * thick);
        } else {
            pose.scale(0.072F * thick, 0.072F, 0.072F * thick);
        }

        VertexConsumer skinConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(HAND_TEXTURE));
        forearm.render(pose, skinConsumer, packedLight, OverlayTexture.NO_OVERLAY, sr, sg, sb, 1.0F);

        // Glowing Specimen Implant on Left Forearm!
        if (isLeft) {
            implant.visible = true;
            int impHex = ArkGuiWidgets.IMPLANT_COLORS[data.getImplantColorIndex()];
            float pulse = 0.82F + 0.18F * Mth.sin((player.tickCount + Minecraft.getInstance().getFrameTime()) * 0.16F);
            float ir = (((impHex >> 16) & 0xFF) / 255.0F) * pulse;
            float ig = (((impHex >> 8) & 0xFF) / 255.0F) * pulse;
            float ib = ((impHex & 0xFF) / 255.0F) * pulse;
            VertexConsumer glowConsumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(IMPLANT_TEXTURE));
            implant.render(pose, glowConsumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ir, ig, ib, 0.95F);
            implant.visible = false;
        }
        pose.popPose();
    }
}
