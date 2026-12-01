package com.arkcraft.client.gui;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;

public final class ArkGuiWidgets {
    // Classic Minecraft Java beveled stone + ARK cyan hologram accent palette
    public static final int MC_BG_FILL       = 0xEB23272E;
    public static final int MC_PANEL_INNER   = 0xFF161A20;
    public static final int MC_SLOT_BG       = 0xFF373737;
    public static final int MC_SLOT_DARK     = 0xFF1E1E1E;
    public static final int MC_BORDER_LIGHT  = 0xFF8B9BB4;
    public static final int MC_BORDER_DARK   = 0xFF0E1116;
    public static final int ARK_CYAN         = 0xFF2CE8F5;
    public static final int ARK_CYAN_DIM     = 0xFF145E6E;
    public static final int ARK_GOLD         = 0xFFFFC845;
    public static final int ARK_PURPLE_TORP  = 0xFFA84CFF;

    public static final int[] SKIN_TONE_RGB = {
            0xFFE7C2A4, // 0: Warm Light
            0xFFD49E73, // 1: Beach Sun-Tan
            0xFFC28E64, // 2: Olive Survivor
            0xFF9F6842, // 3: Bronze Hunter
            0xFF6B4228, // 4: Deep Umber
            0xFFF0D8C8  // 5: Nordic Pale
    };

    public static final int[] IMPLANT_COLORS = {
            0xFF2CE8F5, // 0: Cyan Specimen
            0xFF38F27B, // 1: Green Obelisk
            0xFF3D9BFF, // 2: Blue Obelisk
            0xFFFF4252, // 3: Red Obelisk
            0xFFFFD03B  // 4: Tek Ascension Gold
    };

    private ArkGuiWidgets() {}

    public static void drawMcArkWindow(GuiGraphics g, int x, int y, int w, int h) {
        // Outer Minecraft-style 3D bevel with ARK tech trim
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, MC_BORDER_DARK);
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, MC_BORDER_LIGHT);
        g.fill(x, y, x + w, y + h, MC_BG_FILL);
        // Subtle cyan header bar line
        g.fill(x + 2, y + 22, x + w - 2, y + 23, ARK_CYAN_DIM);
    }

    public static void drawInsetBox(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, MC_BORDER_DARK);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, MC_PANEL_INNER);
        g.fill(x + 1, y + h - 1, x + w, y + h, 0xFF3E4652);
        g.fill(x + w - 1, y + 1, x + w, y + h, 0xFF3E4652);
    }

    public static void drawMcSlot(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 18, y + 18, MC_SLOT_DARK);
        g.fill(x + 1, y + 1, x + 18, y + 18, 0xFF7A7A7A);
        g.fill(x + 1, y + 1, x + 17, y + 17, MC_SLOT_BG);
    }

    public static void drawArkBar(GuiGraphics g, int x, int y, int w, int h, float ratio, int fillColor, int bgColor) {
        float clamped = Mth.clamp(ratio, 0.0f, 1.0f);
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF0A0D12);
        g.fill(x, y, x + w, y + h, bgColor);
        int fillW = Math.round(w * clamped);
        if (fillW > 0) {
            g.fill(x, y, x + fillW, y + h, fillColor);
            // Crisp top highlight pixel row
            g.fill(x, y, x + fillW, y + 1, 0x55FFFFFF);
        }
    }

    @SuppressWarnings("deprecation")
    public static void renderLivingEntity(GuiGraphics guiGraphics, int posX, int posY, int scale,
                                          float yawOffset, float pitchOffset, LivingEntity entity) {
        float yBodyRotO = entity.yBodyRot;
        float yRotO = entity.getYRot();
        float xRotO = entity.getXRot();
        float yHeadRotO = entity.yHeadRotO;
        float yHeadRot = entity.yHeadRot;

        Quaternionf poseRot = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf camRot = new Quaternionf().rotateX(pitchOffset * 20.0F * ((float) Math.PI / 180F));
        poseRot.mul(camRot);

        entity.yBodyRot = 180.0F + yawOffset * 28.0F;
        entity.setYRot(180.0F + yawOffset * 40.0F);
        entity.setXRot(-pitchOffset * 20.0F);
        entity.yHeadRot = entity.getYRot();
        entity.yHeadRotO = entity.getYRot();

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(posX, posY, 60.0D);
        guiGraphics.pose().scale(scale, scale, -scale);
        guiGraphics.pose().mulPose(poseRot);

        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        camRot.conjugate();
        dispatcher.overrideCameraOrientation(camRot);
        dispatcher.setRenderShadow(false);
        RenderSystem.runAsFancy(() -> dispatcher.render(entity, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F,
                guiGraphics.pose(), guiGraphics.bufferSource(), 15728880));
        guiGraphics.flush();
        dispatcher.setRenderShadow(true);
        guiGraphics.pose().popPose();
        Lighting.setupFor3DItems();

        entity.yBodyRot = yBodyRotO;
        entity.setYRot(yRotO);
        entity.setXRot(xRotO);
        entity.yHeadRotO = yHeadRotO;
        entity.yHeadRot = yHeadRot;
    }
}
