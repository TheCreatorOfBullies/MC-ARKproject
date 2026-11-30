package com.arkcraft.client.gui;

import com.arkcraft.client.ClientSurvivorCache;
import com.arkcraft.network.C2SSpawnSelectionPacket;
import com.arkcraft.network.ModNetwork;
import com.arkcraft.survivor.SurvivorData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class ArkSpawnScreen extends Screen {
    private static final String[] ZONE_NAMES = {
            "Южная зона 1 — Пляж Рассвета",
            "Южная зона 2 — Залив Лагун",
            "Западная зона — Тропические Джунгли",
            "Восточная зона — Роща Секвой",
            "Северная зона — Снежные Пики и Вулкан"
    };
    private static final String[] ZONE_DIFF = {
            "ЛЕГКО • Пляж, Додо, Трицератопсы, ягоды",
            "ЛЕГКО • Лагуны, кремень, спокойный берег",
            "СРЕДНЕ • Густые джунгли, Рапторы, Птеранодоны",
            "СЛОЖНО • Гигантская тайга, металл и хищники",
            "ЭКСТРИМ • Мороз, Кристалл, Обсидиан и Т-Рексы!"
    };
    // Normalized (0..1) pin coordinates on the Island Map
    private static final float[][] ZONE_MAP_PINS = {
            {0.34f, 0.80f},
            {0.66f, 0.78f},
            {0.22f, 0.50f},
            {0.76f, 0.45f},
            {0.48f, 0.20f}
    };

    private final boolean respawnMode;
    private final BlockPos greenObelisk;
    private final BlockPos blueObelisk;
    private final BlockPos redObelisk;

    private int winX, winY;
    private final int winW = 360;
    private final int winH = 224;

    private int selectedZone = 0;
    private EditBox nameBox;
    private int skinTone;
    private int implantColor;
    private float heightScale;
    private float shoulderWidth;
    private float armThickness;
    private float legLength;
    private float headScale;

    public ArkSpawnScreen(boolean respawnMode, BlockPos greenObelisk, BlockPos blueObelisk, BlockPos redObelisk) {
        super(Component.translatable("screen.arkcraft.spawn_title"));
        this.respawnMode = respawnMode;
        this.greenObelisk = greenObelisk;
        this.blueObelisk = blueObelisk;
        this.redObelisk = redObelisk;

        SurvivorData cur = ClientSurvivorCache.getLocal();
        this.selectedZone = cur.getLastSpawnZone();
        this.skinTone = cur.getSkinToneIndex();
        this.implantColor = cur.getImplantColorIndex();
        this.heightScale = cur.getHeightScale();
        this.shoulderWidth = cur.getShoulderWidth();
        this.armThickness = cur.getArmThickness();
        this.legLength = cur.getLegLength();
        this.headScale = cur.getHeadScale();
    }

    @Override
    protected void init() {
        this.winX = (this.width - winW) / 2;
        this.winY = (this.height - winH) / 2;

        SurvivorData cur = ClientSurvivorCache.getLocal();
        String defaultName = cur.isCharacterCreated() ? cur.getSurvivorName()
                : (this.minecraft != null && this.minecraft.player != null ? this.minecraft.player.getName().getString() : "Survivor");

        this.nameBox = new EditBox(this.font, winX + 190, winY + 34, 158, 16, Component.literal("Имя"));
        this.nameBox.setMaxLength(20);
        this.nameBox.setValue(defaultName);
        if (!respawnMode) {
            this.addRenderableWidget(this.nameBox);
        }

        // Zone selection buttons under map
        for (int i = 0; i < 5; i++) {
            final int zoneIdx = i;
            this.addRenderableWidget(Button.builder(Component.literal("Зона " + (i + 1)), b -> this.selectedZone = zoneIdx)
                    .bounds(winX + 10 + i * 34, winY + 168, 32, 16).build());
        }

        // Right-panel Character Customization controls
        int cx = winX + 190;
        int cy = winY + 56;
        this.addRenderableWidget(Button.builder(Component.literal("Тон кожи"), b -> skinTone = (skinTone + 1) % 6)
                .bounds(cx, cy, 76, 16).build());
        this.addRenderableWidget(Button.builder(Component.literal("Имплант"), b -> implantColor = (implantColor + 1) % 5)
                .bounds(cx + 82, cy, 76, 16).build());

        addSliderPair(cx, cy + 22, -0.05f, () -> heightScale = Mth.clamp(heightScale - 0.04f, 0.80f, 1.20f),
                () -> heightScale = Mth.clamp(heightScale + 0.04f, 0.80f, 1.20f));
        addSliderPair(cx, cy + 40, -0.05f, () -> shoulderWidth = Mth.clamp(shoulderWidth - 0.05f, 0.80f, 1.35f),
                () -> shoulderWidth = Mth.clamp(shoulderWidth + 0.05f, 0.80f, 1.35f));
        addSliderPair(cx, cy + 58, -0.05f, () -> armThickness = Mth.clamp(armThickness - 0.05f, 0.75f, 1.35f),
                () -> armThickness = Mth.clamp(armThickness + 0.05f, 0.75f, 1.35f));
        addSliderPair(cx, cy + 76, -0.05f, () -> legLength = Mth.clamp(legLength - 0.04f, 0.82f, 1.20f),
                () -> legLength = Mth.clamp(legLength + 0.04f, 0.82f, 1.20f));
        addSliderPair(cx, cy + 94, -0.05f, () -> headScale = Mth.clamp(headScale - 0.05f, 0.80f, 1.25f),
                () -> headScale = Mth.clamp(headScale + 0.05f, 0.80f, 1.25f));

        // Main Spawn Confirm Button!
        String btnLabel = respawnMode ? "ВОЗРОДИТЬСЯ В ВЫБРАННОЙ ЗОНЕ" : "СОЗДАТЬ ВЫЖИВШЕГО И ПРОСНУТЬСЯ";
        this.addRenderableWidget(Button.builder(Component.literal(btnLabel), b -> confirmSpawn())
                .bounds(winX + 10, winY + winH - 26, winW - 20, 20).build());
    }

    private void addSliderPair(int x, int y, float unused, Runnable onMinus, Runnable onPlus) {
        this.addRenderableWidget(Button.builder(Component.literal("-"), b -> onMinus.run())
                .bounds(x + 76, y, 16, 15).build());
        this.addRenderableWidget(Button.builder(Component.literal("+"), b -> onPlus.run())
                .bounds(x + 94, y, 16, 15).build());
    }

    private void confirmSpawn() {
        String chosenName = this.nameBox != null ? this.nameBox.getValue() : ClientSurvivorCache.getLocal().getSurvivorName();
        ModNetwork.sendToServer(new C2SSpawnSelectionPacket(
                selectedZone, chosenName, skinTone, implantColor,
                heightScale, shoulderWidth, armThickness, legLength, headScale, true
        ));
        this.onClose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int mapX = winX + 10;
        int mapY = winY + 32;
        int mapW = 168;
        int mapH = 132;
        if (mouseX >= mapX && mouseX <= mapX + mapW && mouseY >= mapY && mouseY <= mapY + mapH) {
            for (int i = 0; i < ZONE_MAP_PINS.length; i++) {
                int px = mapX + Math.round(ZONE_MAP_PINS[i][0] * mapW);
                int py = mapY + Math.round(ZONE_MAP_PINS[i][1] * mapH);
                if (Math.abs(mouseX - px) <= 12 && Math.abs(mouseY - py) <= 12) {
                    this.selectedZone = i;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        ArkGuiWidgets.drawMcArkWindow(g, winX, winY, winW, winH);

        String header = respawnMode
                ? "ARKCRAFT — ВЫБОР РЕГИОНА ВОЗРОЖДЕНИЯ (THE ISLAND)"
                : "ARKCRAFT — СОЗДАНИЕ ВЫЖИВШЕГО И ТОЧКА СПАУНА";
        g.drawString(this.font, header, winX + 10, winY + 7, ArkGuiWidgets.ARK_CYAN, true);

        // 1) Left Panel: Topographic Pixel-Art Map of The Island + Obelisks + Spawn Pins!
        int mapX = winX + 10;
        int mapY = winY + 32;
        int mapW = 168;
        int mapH = 132;
        renderTheIslandMap(g, mapX, mapY, mapW, mapH);

        // Selected Zone Info Banner
        g.drawString(this.font, ZONE_NAMES[selectedZone], winX + 10, winY + 186, ArkGuiWidgets.ARK_GOLD, true);
        g.drawString(this.font, ZONE_DIFF[selectedZone], winX + 10, winY + 196, 0xFFCBD5E1, false);

        // 2) Right Panel: Survivor Proportions & Live Mannequin Preview
        int cx = winX + 190;
        if (respawnMode) {
            g.drawString(this.font, "Выживший: " + ClientSurvivorCache.getLocal().getSurvivorName(),
                    cx, winY + 38, ArkGuiWidgets.ARK_GOLD, true);
        }
        int sy = winY + 80;
        g.drawString(this.font, String.format("Рост: %.0f%%", heightScale * 100), cx, sy + 3, 0xFFE2E8F0, false);
        g.drawString(this.font, String.format("Плечи: %.0f%%", shoulderWidth * 100), cx, sy + 21, 0xFFE2E8F0, false);
        g.drawString(this.font, String.format("Руки: %.0f%%", armThickness * 100), cx, sy + 39, 0xFFE2E8F0, false);
        g.drawString(this.font, String.format("Ноги: %.0f%%", legLength * 100), cx, sy + 57, 0xFFE2E8F0, false);
        g.drawString(this.font, String.format("Голова: %.0f%%", headScale * 100), cx, sy + 75, 0xFFE2E8F0, false);

        // Live Proportional Survivor Silhouette Preview Box
        int prevX = winX + 306;
        int prevY = winY + 78;
        ArkGuiWidgets.drawInsetBox(g, prevX, prevY, 44, 92);
        renderProportionMannequin(g, prevX + 22, prevY + 82);

        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderTheIslandMap(GuiGraphics g, int x, int y, int w, int h) {
        // Deep ARK Ocean background
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, ArkGuiWidgets.MC_BORDER_DARK);
        g.fill(x, y, x + w, y + h, 0xFF103454);
        g.fill(x + 8, y + 8, x + w - 8, y + h - 8, 0xFF194B73);

        // Sandy South Coastline & Beaches
        g.fill(x + 24, y + 18, x + w - 24, y + h - 14, 0xFFD9C27E);
        // Lush Green Jungle / Plains Core
        g.fill(x + 28, y + 22, x + w - 28, y + h - 22, 0xFF3E7A3C);
        // East Redwoods dark forest sector
        g.fill(x + 92, y + 42, x + w - 30, y + 84, 0xFF28522E);
        // North Snow Biome & Central Volcano
        g.fill(x + 34, y + 18, x + w - 38, y + 42, 0xFFDCEEF5);
        g.fill(x + 68, y + 32, x + 94, y + 54, 0xFF4A4340);
        g.fill(x + 77, y + 39, x + 85, y + 46, 0xFFFF5924); // Volcano lava crater!

        // 3 Glowing ARK Obelisk Diamonds on Map
        drawObeliskIcon(g, x + 36, y + 66, 0xFF38F27B);  // Green Obelisk (West)
        drawObeliskIcon(g, x + 82, y + 26, 0xFF3D9BFF);  // Blue Obelisk (North)
        drawObeliskIcon(g, x + 132, y + 86, 0xFFFF4252); // Red Obelisk (South-East)

        // 5 Spawn Region Pins
        for (int i = 0; i < ZONE_MAP_PINS.length; i++) {
            int px = x + Math.round(ZONE_MAP_PINS[i][0] * w);
            int py = y + Math.round(ZONE_MAP_PINS[i][1] * h);
            boolean sel = (i == selectedZone);
            int ringCol = sel ? ArkGuiWidgets.ARK_GOLD : 0xFFFFFFFF;
            int innerCol = sel ? ArkGuiWidgets.ARK_CYAN : 0xFF2B3440;
            g.fill(px - 6, py - 6, px + 6, py + 6, ringCol);
            g.fill(px - 4, py - 4, px + 4, py + 4, innerCol);
            g.drawString(this.font, String.valueOf(i + 1), px - 2, py - 4, sel ? 0xFF000000 : 0xFFFFFFFF, false);
        }

        String obHint = String.format("Обелиски: G(%d,%d) B(%d,%d) R(%d,%d)",
                greenObelisk.getX(), greenObelisk.getZ(),
                blueObelisk.getX(), blueObelisk.getZ(),
                redObelisk.getX(), redObelisk.getZ());
        g.pose().pushPose();
        g.pose().scale(0.55F, 0.55F, 1.0F);
        g.drawString(this.font, obHint, Math.round((x + 3) / 0.55F), Math.round((y + h - 8) / 0.55F), 0xFFD9F7FF, false);
        g.pose().popPose();
    }

    private void drawObeliskIcon(GuiGraphics g, int cx, int cy, int color) {
        g.fill(cx - 2, cy - 5, cx + 2, cy + 5, 0xFF0A0E14);
        g.fill(cx - 1, cy - 4, cx + 1, cy + 4, color);
        g.fill(cx - 3, cy - 1, cx + 3, cy + 1, color);
    }

    private void renderProportionMannequin(GuiGraphics g, int footCenterX, int footBottomY) {
        int skin = ArkGuiWidgets.SKIN_TONE_RGB[skinTone];
        int shorts = 0xFF5A4634;
        int implant = ArkGuiWidgets.IMPLANT_COLORS[implantColor];

        int legH = Math.round(22 * legLength * heightScale);
        int torsoH = Math.round(22 * heightScale);
        int torsoW = Math.round(12 * shoulderWidth);
        int armW = Math.max(3, Math.round(4 * armThickness));
        int armH = Math.round(21 * heightScale);
        int headSz = Math.round(11 * headScale);

        // Legs & Survivor Cloth Shorts
        g.fill(footCenterX - 5, footBottomY - legH, footCenterX - 1, footBottomY, skin);
        g.fill(footCenterX + 1, footBottomY - legH, footCenterX + 5, footBottomY, skin);
        g.fill(footCenterX - 6, footBottomY - legH, footCenterX + 6, footBottomY - legH + 7, shorts);

        // Muscular Torso
        int torsoBottom = footBottomY - legH;
        int torsoTop = torsoBottom - torsoH;
        g.fill(footCenterX - torsoW / 2, torsoTop, footCenterX + torsoW / 2, torsoBottom, skin);

        // Left & Right Arms + Glowing Specimen Implant on Left Forearm!
        int leftArmX = footCenterX + torsoW / 2 + 1;
        int rightArmX = footCenterX - torsoW / 2 - 1 - armW;
        g.fill(leftArmX, torsoTop + 1, leftArmX + armW, torsoTop + 1 + armH, skin);
        g.fill(rightArmX, torsoTop + 1, rightArmX + armW, torsoTop + 1 + armH, skin);
        // Glowing Specimen Implant!
        g.fill(leftArmX + 1, torsoTop + armH - 6, leftArmX + armW - 1 + 1, torsoTop + armH - 3, implant);

        // Head
        g.fill(footCenterX - headSz / 2, torsoTop - headSz - 1, footCenterX + headSz / 2, torsoTop - 1, skin);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return respawnMode || ClientSurvivorCache.getLocal().isCharacterCreated();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
