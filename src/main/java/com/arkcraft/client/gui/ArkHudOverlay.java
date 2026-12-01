package com.arkcraft.client.gui;

import com.arkcraft.client.ClientSurvivorCache;
import com.arkcraft.entity.ArkDinoBase;
import com.arkcraft.item.ArkSpyglassItem;
import com.arkcraft.survivor.SurvivorData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import org.jetbrains.annotations.Nullable;

public class ArkHudOverlay implements IGuiOverlay {

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int screenW, int screenH) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || player.isSpectator()) return;

        Font font = mc.font;
        SurvivorData data = ClientSurvivorCache.getLocal();

        // 1) Compact Minecraft-styled ARK Vitals Panel on bottom-right
        int panelW = 112;
        int panelH = 84;
        int px = screenW - panelW - 6;
        int py = screenH - panelH - 6;

        ArkGuiWidgets.drawMcArkWindow(g, px, py, panelW, panelH);

        String lvlTitle = "УР. " + data.getLevel() + (data.getStatPoints() > 0 ? " [+" + data.getStatPoints() + " K]" : "");
        int titleColor = data.getStatPoints() > 0 ? ArkGuiWidgets.ARK_GOLD : ArkGuiWidgets.ARK_CYAN;
        g.drawString(font, lvlTitle, px + 5, py + 4, titleColor, true);

        String tempStr = String.format("%.0f°C", data.getAmbientTemp());
        int tempColor = data.getAmbientTemp() > 32.0f ? 0xFFFF6B4A
                : (data.getAmbientTemp() < 8.0f ? 0xFF64C8FF : 0xFFB8D4E3);
        g.drawString(font, tempStr, px + panelW - font.width(tempStr) - 5, py + 4, tempColor, true);

        // XP thin bar under header
        float xpRatio = (float) data.getXp() / Math.max(1, data.getXpForNextLevel());
        ArkGuiWidgets.drawArkBar(g, px + 4, py + 15, panelW - 8, 3, xpRatio, ArkGuiWidgets.ARK_GOLD, 0xFF222222);

        int rowY = py + 25;
        drawHudStatRow(g, font, px + 5, rowY, "ВЫН", data.getStamina() / data.getMaxStamina(),
                String.format("%.0f", data.getStamina()), 0xFF39E66B);
        rowY += 12;
        drawHudStatRow(g, font, px + 5, rowY, "ВОД", data.getWater() / data.getMaxWater(),
                String.format("%.0f%%", (data.getWater() / data.getMaxWater()) * 100f), 0xFF34A8FF);
        rowY += 12;
        int weightColor = data.isOverEncumbered() ? 0xFFFF3838 : (data.getWeightRatio() > 0.8f ? 0xFFFFA834 : 0xFFD9B26F);
        drawHudStatRow(g, font, px + 5, rowY, "ВЕС", data.getWeightRatio(),
                String.format("%.0f/%.0f", data.getCurrentWeight(), data.getMaxWeight()), weightColor);
        rowY += 12;
        drawHudStatRow(g, font, px + 5, rowY, "СОН", data.getTorpor() / data.getMaxTorpor(),
                String.format("%.0f", data.getTorpor()), ArkGuiWidgets.ARK_PURPLE_TORP);

        // Status alerts above hotbar
        if (data.isOverEncumbered()) {
            String warn = Component.translatable("hud.arkcraft.over_encumbered").getString();
            g.drawString(font, warn, (screenW - font.width(warn)) / 2, screenH - 62, 0xFFFF4040, true);
        } else if (data.isProne()) {
            String proneTxt = Component.translatable("hud.arkcraft.prone_active").getString();
            g.drawString(font, proneTxt, (screenW - font.width(proneTxt)) / 2, screenH - 62, 0xFF7CE8FF, true);
        }

        // 2) Mounted Dinosaur HUD (Bottom-Left)
        if (player.getVehicle() instanceof ArkDinoBase mount) {
            renderMountedDinoHud(g, font, mount, screenH);
        }

        // 3) ARK Spyglass / Crosshair Dinosaur Target Card (Top-Center)
        boolean usingSpyglass = player.isUsingItem() && player.getUseItem().getItem() instanceof ArkSpyglassItem;
        double range = usingSpyglass ? 110.0D : 22.0D;
        ArkDinoBase lookedDino = raycastDino(player, range, partialTick);
        if (lookedDino != null) {
            renderTargetDinoCard(g, font, lookedDino, screenW);
        }
    }

    private void drawHudStatRow(GuiGraphics g, Font font, int x, int y, String shortLabel, float ratio, String val, int color) {
        g.drawString(font, shortLabel, x, y, 0xFFCBD5E1, false);
        ArkGuiWidgets.drawArkBar(g, x + 25, y + 1, 46, 6, ratio, color, 0xFF1F242D);
        g.drawString(font, val, x + 74, y, 0xFFE2E8F0, false);
    }

    private void renderMountedDinoHud(GuiGraphics g, Font font, ArkDinoBase mount, int screenH) {
        int w = 138;
        int h = 58;
        int x = 6;
        int y = screenH - h - 6;
        ArkGuiWidgets.drawMcArkWindow(g, x, y, w, h);

        String title = mount.getType().getDescription().getString() + " [Ур." + mount.getDinoLevel() + "]";
        g.drawString(font, title, x + 5, y + 5, ArkGuiWidgets.ARK_CYAN, true);

        ArkGuiWidgets.drawArkBar(g, x + 5, y + 26, w - 10, 6,
                mount.getHealth() / mount.getMaxHealth(), 0xFFFF4D5A, 0xFF221418);
        ArkGuiWidgets.drawArkBar(g, x + 5, y + 36, w - 10, 6,
                mount.getDinoStamina() / mount.getMaxDinoStamina(), 0xFF39E66B, 0xFF142218);

        String controls = mount.canFlyMount() ? "[R] Бочка  [C/Пробел] Полёт" : "[R] Удар/Сбор  [C] Рёв";
        g.drawString(font, controls, x + 5, y + 46, 0xFFFFD97D, false);
    }

    private void renderTargetDinoCard(GuiGraphics g, Font font, ArkDinoBase dino, int screenW) {
        int cardW = 186;
        int cardH = dino.isUnconscious() && !dino.isTamed() ? 72 : 52;
        int cx = (screenW - cardW) / 2;
        int cy = 8;

        ArkGuiWidgets.drawMcArkWindow(g, cx, cy, cardW, cardH);

        String gender = dino.isFemale() ? "♀" : "♂";
        String prefix = dino.isTamed() ? "[Приручен] " : "[Дикий] ";
        String header = prefix + dino.getType().getDescription().getString() + " " + gender + " Ур." + dino.getDinoLevel();
        int headerCol = dino.isTamed() ? 0xFF4BFF7B : (dino.isHerbivore() ? 0xFFFFE066 : 0xFFFF6868);
        g.drawString(font, header, cx + 6, cy + 5, headerCol, true);

        // Health Bar
        ArkGuiWidgets.drawArkBar(g, cx + 6, cy + 26, cardW - 12, 7,
                dino.getHealth() / dino.getMaxHealth(), 0xFFE84855, 0xFF281619);
        g.drawString(font, String.format("HP: %.0f / %.0f", dino.getHealth(), dino.getMaxHealth()),
                cx + 9, cy + 26, 0xFFFFFFFF, false);

        // Torpor Bar
        ArkGuiWidgets.drawArkBar(g, cx + 6, cy + 37, cardW - 12, 7,
                dino.getTorpor() / dino.getMaxTorpor(), ArkGuiWidgets.ARK_PURPLE_TORP, 0xFF20142B);
        g.drawString(font, String.format("Оглуш: %.0f / %.0f", dino.getTorpor(), dino.getMaxTorpor()),
                cx + 9, cy + 37, 0xFFF3E8FF, false);

        if (dino.isUnconscious() && !dino.isTamed()) {
            ArkGuiWidgets.drawArkBar(g, cx + 6, cy + 48, cardW - 12, 8,
                    dino.getTamingProgress() / 100.0f, ArkGuiWidgets.ARK_GOLD, 0xFF2B2412);
            g.drawString(font, String.format("Приручение: %.1f%% (Эфф. %.0f%%)",
                    dino.getTamingProgress(), dino.getTamingEffectiveness()), cx + 9, cy + 48, 0xFFFFFFFF, false);

            String foodHint = dino.isHerbivore()
                    ? "ПКМ -> Положите Межоберри / Ягоды"
                    : "ПКМ -> Первосортное или Сырое мясо";
            g.drawString(font, foodHint, cx + 6, cy + 59, 0xFF7CE8FF, false);
        }
    }

    @Nullable
    private ArkDinoBase raycastDino(Player player, double maxDist, float partialTick) {
        Vec3 eyePos = player.getEyePosition(partialTick);
        Vec3 viewVec = player.getViewVector(partialTick);
        Vec3 endPos = eyePos.add(viewVec.scale(maxDist));
        AABB searchBox = player.getBoundingBox().expandTowards(viewVec.scale(maxDist)).inflate(2.0D);

        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                player, eyePos, endPos, searchBox,
                e -> e instanceof ArkDinoBase && !e.isSpectator() && e.isPickable() && e != player.getVehicle(),
                maxDist * maxDist);

        if (hit != null && hit.getEntity() instanceof ArkDinoBase dino) {
            return dino;
        }
        return null;
    }
}
