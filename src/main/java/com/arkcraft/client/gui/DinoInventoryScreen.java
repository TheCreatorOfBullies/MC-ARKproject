package com.arkcraft.client.gui;

import com.arkcraft.entity.ArkDinoBase;
import com.arkcraft.menu.DinoInventoryMenu;
import com.arkcraft.network.C2SDinoControlPacket;
import com.arkcraft.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class DinoInventoryScreen extends AbstractContainerScreen<DinoInventoryMenu> {
    private static final String[] STANCES = {"Пассив", "Защита", "Агрессия"};
    private static final String[] ORDERS  = {"Следовать", "Стоять"};

    public DinoInventoryScreen(DinoInventoryMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth = 276;
        this.imageHeight = 200;
        this.inventoryLabelY = 106;
    }

    @Override
    protected void init() {
        super.init();
        ArkDinoBase dino = this.menu.getDino();
        if (dino == null) return;

        int sideX = this.leftPos + 180;
        int sideY = this.topPos + 24;

        // Force-feed Narcotic / Stimberry button!
        this.addRenderableWidget(Button.builder(Component.literal("Накормить Нарко/Стим"), b ->
                ModNetwork.sendToServer(new C2SDinoControlPacket(
                        dino.getId(), C2SDinoControlPacket.CMD_FORCE_FEED, 0)))
                .bounds(sideX, sideY + 60, 90, 16).build());

        // Behavior & Follow buttons for tamed dinos
        this.addRenderableWidget(Button.builder(Component.literal("Режим боя"), b ->
                ModNetwork.sendToServer(new C2SDinoControlPacket(
                        dino.getId(), C2SDinoControlPacket.CMD_CYCLE_STANCE, 0)))
                .bounds(sideX, sideY + 79, 44, 16).build());

        this.addRenderableWidget(Button.builder(Component.literal("Приказ"), b ->
                ModNetwork.sendToServer(new C2SDinoControlPacket(
                        dino.getId(), C2SDinoControlPacket.CMD_CYCLE_ORDER, 0)))
                .bounds(sideX + 46, sideY + 79, 44, 16).build());

        // 4 Dino Stat Upgrade '+' Buttons (HP, Stamina, Weight, Melee)
        String[] statBtns = {"+HP", "+ВЫН", "+ВЕС", "+УРОН"};
        for (int i = 0; i < 4; i++) {
            final int statId = i;
            this.addRenderableWidget(Button.builder(Component.literal(statBtns[i]), b ->
                    ModNetwork.sendToServer(new C2SDinoControlPacket(
                            dino.getId(), C2SDinoControlPacket.CMD_UPGRADE_STAT, statId)))
                    .bounds(sideX + (i % 2) * 46, sideY + 114 + (i / 2) * 18, 44, 16).build());
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        // Main Minecraft-beveled Dino Container + Side ARK Taming/Stats Panel
        ArkGuiWidgets.drawMcArkWindow(g, this.leftPos, this.topPos, 176, this.imageHeight);
        ArkGuiWidgets.drawMcArkWindow(g, this.leftPos + 178, this.topPos, 98, this.imageHeight);

        // Draw crisp Minecraft slot frames for every container slot
        for (Slot slot : this.menu.slots) {
            ArkGuiWidgets.drawMcSlot(g, this.leftPos + slot.x - 1, this.topPos + slot.y - 1);
        }

        // Saddle slot label & 3D Dinosaur Preview Box
        g.drawString(this.font, "Седло", this.leftPos + 9, this.topPos + 46, ArkGuiWidgets.ARK_GOLD, false);
        ArkGuiWidgets.drawInsetBox(g, this.leftPos + 8, this.topPos + 64, 160, 40);

        ArkDinoBase dino = this.menu.getDino();
        if (dino != null) {
            int scale = Math.max(8, Math.round(22.0F / Math.max(0.8F, dino.getBbHeight())));
            ArkGuiWidgets.renderLivingEntity(g, this.leftPos + 36, this.topPos + 100, scale, 0.4F, 0.0F, dino);

            g.drawString(this.font, String.format("HP: %.0f/%.0f", dino.getHealth(), dino.getMaxHealth()),
                    this.leftPos + 68, this.topPos + 68, 0xFFFF6E7A, false);
            g.drawString(this.font, String.format("ВЫН: %.0f/%.0f", dino.getDinoStamina(), dino.getMaxDinoStamina()),
                    this.leftPos + 68, this.topPos + 80, 0xFF50FA7B, false);
            g.drawString(this.font, String.format("ВЕС: %d/%.0f кг",
                    this.menu.getSyncedCargoWeight(), dino.getMaxCarryWeight()),
                    this.leftPos + 68, this.topPos + 92, ArkGuiWidgets.ARK_GOLD, false);

            // Right Panel: Torpor, Taming %, Stance & Stat Points
            int rx = this.leftPos + 182;
            int ry = this.topPos + 8;
            g.drawString(this.font, dino.isTamed() ? "ПРИРУЧЕН" : "ДИКИЙ", rx, ry,
                    dino.isTamed() ? 0xFF4BFF7B : 0xFFFF6868, true);

            g.drawString(this.font, "Оглушение:", rx, ry + 20, 0xFFE9D5FF, false);
            ArkGuiWidgets.drawArkBar(g, rx, ry + 30, 88, 7,
                    dino.getTorpor() / dino.getMaxTorpor(), ArkGuiWidgets.ARK_PURPLE_TORP, 0xFF20142B);
            g.drawString(this.font, String.format("%.0f/%.0f", dino.getTorpor(), dino.getMaxTorpor()),
                    rx + 2, ry + 30, 0xFFFFFFFF, false);

            g.drawString(this.font, "Приручение:", rx, ry + 41, ArkGuiWidgets.ARK_GOLD, false);
            float tameRatio = dino.isTamed() ? 1.0f : (dino.getTamingProgress() / 100.0f);
            ArkGuiWidgets.drawArkBar(g, rx, ry + 51, 88, 7, tameRatio, ArkGuiWidgets.ARK_GOLD, 0xFF2B2412);
            g.drawString(this.font, String.format("%.1f%%", tameRatio * 100.0f), rx + 2, ry + 51, 0xFFFFFFFF, false);

            if (dino.isTamed()) {
                g.drawString(this.font, STANCES[dino.getStance()] + " • " + ORDERS[dino.getOrder() % 2],
                        rx, ry + 114, ArkGuiWidgets.ARK_CYAN, false);
            }
            int pts = this.menu.getSyncedStatPoints();
            g.drawString(this.font, "Очки ур: " + pts, rx, ry + 125, pts > 0 ? 0xFF50FA7B : 0xFF94A3B8, true);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, 8, 7, ArkGuiWidgets.ARK_CYAN, true);
        g.drawString(this.font, this.playerInventoryTitle, 8, this.inventoryLabelY, 0xFFCBD5E1, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);
    }
}
