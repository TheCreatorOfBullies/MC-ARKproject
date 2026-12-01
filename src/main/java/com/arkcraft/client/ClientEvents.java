package com.arkcraft.client;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.client.gui.ArkGuiWidgets;
import com.arkcraft.client.gui.ArkHudOverlay;
import com.arkcraft.client.gui.ArkSurvivorScreen;
import com.arkcraft.client.gui.DinoInventoryScreen;
import com.arkcraft.client.model.DodoModel;
import com.arkcraft.client.model.PteranodonModel;
import com.arkcraft.client.model.RaptorModel;
import com.arkcraft.client.model.TRexModel;
import com.arkcraft.client.model.TriceratopsModel;
import com.arkcraft.client.renderer.ArkDinoRenderer;
import com.arkcraft.client.renderer.ArkFirstPersonRenderer;
import com.arkcraft.client.renderer.ThrownSpearRenderer;
import com.arkcraft.client.renderer.TranqArrowRenderer;
import com.arkcraft.entity.ArkDinoBase;
import com.arkcraft.item.ArkSpyglassItem;
import com.arkcraft.network.C2SDinoControlPacket;
import com.arkcraft.network.C2SSurvivorActionPacket;
import com.arkcraft.network.ModNetwork;
import com.arkcraft.registry.ModEntities;
import com.arkcraft.registry.ModMenus;
import com.arkcraft.survivor.SurvivorData;
import com.arkcraft.survivor.WeightSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class ClientEvents {
    private ClientEvents() {}

    @Mod.EventBusSubscriber(modid = ArkCraftMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBusEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> MenuScreens.register(ModMenus.DINO_INVENTORY.get(), DinoInventoryScreen::new));
        }

        @SubscribeEvent
        public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(ArkFirstPersonRenderer.SURVIVOR_HAND_LAYER, ArkFirstPersonRenderer::createHandLayer);
            event.registerLayerDefinition(DodoModel.LAYER_LOCATION, DodoModel::createBodyLayer);
            event.registerLayerDefinition(RaptorModel.LAYER_LOCATION, RaptorModel::createBodyLayer);
            event.registerLayerDefinition(TriceratopsModel.LAYER_LOCATION, TriceratopsModel::createBodyLayer);
            event.registerLayerDefinition(PteranodonModel.LAYER_LOCATION, PteranodonModel::createBodyLayer);
            event.registerLayerDefinition(TRexModel.LAYER_LOCATION, TRexModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntities.DODO.get(),
                    ctx -> new ArkDinoRenderer<>(ctx, new DodoModel(ctx.bakeLayer(DodoModel.LAYER_LOCATION)), 0.35F, "dodo", 0.52F));

            event.registerEntityRenderer(ModEntities.RAPTOR.get(),
                    ctx -> new ArkDinoRenderer<>(ctx, new RaptorModel(ctx.bakeLayer(RaptorModel.LAYER_LOCATION)), 0.65F, "raptor", 0.65F));

            event.registerEntityRenderer(ModEntities.TRICERATOPS.get(),
                    ctx -> new ArkDinoRenderer<>(ctx, new TriceratopsModel(ctx.bakeLayer(TriceratopsModel.LAYER_LOCATION)), 1.15F, "triceratops", 0.92F));

            event.registerEntityRenderer(ModEntities.PTERANODON.get(),
                    ctx -> new ArkDinoRenderer<>(ctx, new PteranodonModel(ctx.bakeLayer(PteranodonModel.LAYER_LOCATION)), 0.65F, "pteranodon", 0.72F));

            event.registerEntityRenderer(ModEntities.TREX.get(),
                    ctx -> new ArkDinoRenderer<>(ctx, new TRexModel(ctx.bakeLayer(TRexModel.LAYER_LOCATION)), 1.65F, "trex", 1.38F));

            event.registerEntityRenderer(ModEntities.THROWN_SPEAR.get(), ThrownSpearRenderer::new);
            event.registerEntityRenderer(ModEntities.TRANQ_ARROW.get(), TranqArrowRenderer::new);
            event.registerEntityRenderer(ModEntities.THROWN_BOLA.get(), ThrownItemRenderer::new);
            event.registerEntityRenderer(ModEntities.TRANQ_DART.get(), ThrownItemRenderer::new);
        }

        @SubscribeEvent
        public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("ark_hud", new ArkHudOverlay());
        }

        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            ModKeyMappings.register(event);
        }
    }

    @Mod.EventBusSubscriber(modid = ArkCraftMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ForgeBusEvents {
        private static boolean wasRidingDino = false;
        private static int whistleCycleIndex = 0;

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            Player player = mc.player;
            if (player == null) return;

            ClientSurvivorCache.tickClient();
            SurvivorData data = ClientSurvivorCache.getLocal();
            if ((data.isProne() || data.isUnconscious()) && !player.isPassenger()) {
                player.setPose(net.minecraft.world.entity.Pose.SWIMMING);
            }

            // Auto 3rd-person camera switch when mounting/dismounting an ARK dinosaur!
            boolean ridingDino = player.getVehicle() instanceof ArkDinoBase;
            if (ridingDino && !wasRidingDino && data.isAutoThirdPersonOnMount()) {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            } else if (!ridingDino && wasRidingDino && data.isAutoThirdPersonOnMount()) {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
            }
            wasRidingDino = ridingDino;

            if (mc.screen != null) return;

            while (ModKeyMappings.OPEN_SURVIVOR_GUI.consumeClick()) {
                mc.setScreen(new ArkSurvivorScreen(0));
            }

            while (ModKeyMappings.DINO_PRIMARY_ATTACK.consumeClick()) {
                if (player.getVehicle() instanceof ArkDinoBase dino) {
                    ModNetwork.sendToServer(new C2SDinoControlPacket(dino.getId(), C2SDinoControlPacket.CMD_MOUNT_PRIMARY, 0));
                }
            }

            while (ModKeyMappings.DINO_SECONDARY_ABILITY.consumeClick()) {
                if (player.getVehicle() instanceof ArkDinoBase dino) {
                    ModNetwork.sendToServer(new C2SDinoControlPacket(dino.getId(), C2SDinoControlPacket.CMD_MOUNT_SECONDARY, 0));
                }
            }

            while (ModKeyMappings.TOGGLE_PRONE.consumeClick()) {
                ModNetwork.sendToServer(new C2SSurvivorActionPacket(C2SSurvivorActionPacket.ACTION_TOGGLE_PRONE, 0, ""));
            }

            while (ModKeyMappings.WHISTLE_CYCLE.consumeClick()) {
                ModNetwork.sendToServer(new C2SSurvivorActionPacket(
                        C2SSurvivorActionPacket.ACTION_GLOBAL_WHISTLE, whistleCycleIndex, ""));
                whistleCycleIndex = (whistleCycleIndex + 1) % 4;
            }

            while (ModKeyMappings.INSPECT_IMPLANT.consumeClick()) {
                ClientSurvivorCache.triggerImplantInspect();
            }
        }

        @SubscribeEvent
        public static void onComputeFov(ComputeFovModifierEvent event) {
            Player p = event.getPlayer();
            if (p.isUsingItem() && p.getUseItem().getItem() instanceof ArkSpyglassItem) {
                event.setNewFovModifier(0.20F);
            }
        }

        @SubscribeEvent
        public static void onItemTooltip(ItemTooltipEvent event) {
            ItemStack stack = event.getItemStack();
            if (stack.isEmpty()) return;
            float unitW = WeightSystem.getUnitWeight(stack);
            if (unitW > 0.0f) {
                float totalW = WeightSystem.getStackWeight(stack);
                String text = stack.getCount() > 1
                        ? String.format("Вес ARK: %.2f кг (Стак: %.1f кг)", unitW, totalW)
                        : String.format("Вес ARK: %.2f кг", unitW);
                event.getToolTip().add(Component.literal(text).withStyle(ChatFormatting.DARK_AQUA));
            }
        }

        @SubscribeEvent
        public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
            Player player = event.getEntity();
            SurvivorData data = ClientSurvivorCache.getForPlayer(player);
            PoseStack pose = event.getPoseStack();
            pose.pushPose();

            // Overall ARK Survivor Height & Shoulder Width scaling!
            pose.scale(data.getShoulderWidth(), data.getHeightScale(), data.getShoulderWidth());

            PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();
            model.head.xScale = data.getHeadScale();
            model.head.yScale = data.getHeadScale();
            model.head.zScale = data.getHeadScale();
            model.hat.xScale = data.getHeadScale();
            model.hat.yScale = data.getHeadScale();
            model.hat.zScale = data.getHeadScale();

            model.leftArm.xScale = data.getArmThickness();
            model.leftArm.zScale = data.getArmThickness();
            model.rightArm.xScale = data.getArmThickness();
            model.rightArm.zScale = data.getArmThickness();

            model.leftLeg.yScale = data.getLegLength();
            model.rightLeg.yScale = data.getLegLength();
        }

        @SubscribeEvent
        public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
            PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();
            model.head.xScale = model.head.yScale = model.head.zScale = 1.0F;
            model.hat.xScale = model.hat.yScale = model.hat.zScale = 1.0F;
            model.leftArm.xScale = model.leftArm.zScale = 1.0F;
            model.rightArm.xScale = model.rightArm.zScale = 1.0F;
            model.leftLeg.yScale = model.rightLeg.yScale = 1.0F;

            event.getPoseStack().popPose();
        }
    }
}
