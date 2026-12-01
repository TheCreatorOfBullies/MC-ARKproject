package com.arkcraft.client.gui;

import com.arkcraft.client.ClientSurvivorCache;
import com.arkcraft.network.C2SSpawnSelectionPacket;
import com.arkcraft.network.C2SSurvivorActionPacket;
import com.arkcraft.network.C2SUpdatePreferencesPacket;
import com.arkcraft.network.ModNetwork;
import com.arkcraft.survivor.EngramRegistry;
import com.arkcraft.survivor.SurvivorData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ArkSurvivorScreen extends Screen {
    private static final String[] STAT_NAMES = {
            "Здоровье (HP)",
            "Выносливость (STA)",
            "Кислород (O2)",
            "Сытость (FOOD)",
            "Вода / Жажда (H2O)",
            "Переносимый Вес (KG)",
            "Урон ближнего боя (%)",
            "Скорость бега (%)"
    };

    private static final String[] STANCE_LABELS = {
            "Пассивный",
            "Защита (Нейтрал)",
            "Агрессивный"
    };

    private final int stationTier; // 0=Hand, 1=Mortar, 2=Smithy, 3=Obelisk
    private int currentTab = 0;    // 0=Stats, 1=Engrams, 2=Character, 3=Riding/Taming
    private int engramPage = 0;
    private int selectedEngramIdx = 0;

    private int winX, winY;
    private final int winW = 356;
    private final int winH = 224;

    public ArkSurvivorScreen(int stationTier) {
        super(Component.translatable("screen.arkcraft.survivor_tablet"));
        this.stationTier = stationTier;
        if (stationTier > 0) {
            this.currentTab = 1; // Crafting station opens directly on Engrams & Crafting!
        }
    }

    @Override
    protected void init() {
        this.clearWidgets();
        this.winX = (this.width - winW) / 2;
        this.winY = (this.height - winH) / 2;

        // Top 4 Minecraft-styled Tab Buttons
        String[] tabs = {"Статы и Вес", "Энграммы и Крафт", "Персонаж", "Езда и Приручение"};
        for (int i = 0; i < 4; i++) {
            final int tabIdx = i;
            this.addRenderableWidget(Button.builder(Component.literal(tabs[i]), b -> {
                this.currentTab = tabIdx;
                this.init();
            }).bounds(winX + 6 + i * 87, winY + 26, 84, 16).build());
        }

        if (currentTab == 0) {
            initStatsTab();
        } else if (currentTab == 1) {
            initEngramsTab();
        } else if (currentTab == 2) {
            initCharacterTab();
        } else if (currentTab == 3) {
            initRidingTab();
        }
    }

    private void initStatsTab() {
        int sx = winX + 324;
        int sy = winY + 54;
        for (int i = 0; i < SurvivorData.STAT_COUNT; i++) {
            final int statIdx = i;
            this.addRenderableWidget(Button.builder(Component.literal("+"), b ->
                    ModNetwork.sendToServer(new C2SSurvivorActionPacket(
                            C2SSurvivorActionPacket.ACTION_UPGRADE_STAT, statIdx, "")))
                    .bounds(sx, sy + i * 19, 20, 16).build());
        }
    }

    private void initEngramsTab() {
        List<EngramRegistry.EngramEntry> all = EngramRegistry.getAll();
        int perPage = 8;
        int maxPage = Math.max(0, (all.size() - 1) / perPage);
        this.engramPage = Mth.clamp(this.engramPage, 0, maxPage);

        // Engram slot buttons (2 cols x 4 rows on left)
        int start = engramPage * perPage;
        for (int slot = 0; slot < perPage && (start + slot) < all.size(); slot++) {
            final int globalIdx = start + slot;
            EngramRegistry.EngramEntry entry = all.get(globalIdx);
            int col = slot % 2;
            int row = slot / 2;
            int bx = winX + 10 + col * 102;
            int by = winY + 52 + row * 32;
            String shortName = entry.output().get().getHoverName().getString();
            if (shortName.length() > 14) shortName = shortName.substring(0, 14);
            this.addRenderableWidget(Button.builder(Component.literal(shortName), b -> {
                this.selectedEngramIdx = globalIdx;
                this.init();
            }).bounds(bx + 20, by, 78, 20).build());
        }

        this.addRenderableWidget(Button.builder(Component.literal("< Стр."), b -> {
            if (engramPage > 0) { engramPage--; init(); }
        }).bounds(winX + 10, winY + 186, 60, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("Стр. >"), b -> {
            if (engramPage < maxPage) { engramPage++; init(); }
        }).bounds(winX + 148, winY + 186, 60, 18).build());

        // Right detail pane Learn & Craft buttons
        if (selectedEngramIdx >= 0 && selectedEngramIdx < all.size()) {
            EngramRegistry.EngramEntry sel = all.get(selectedEngramIdx);
            this.addRenderableWidget(Button.builder(Component.literal("Изучить (" + sel.epCost() + " EP)"), b ->
                    ModNetwork.sendToServer(new C2SSurvivorActionPacket(
                            C2SSurvivorActionPacket.ACTION_UNLOCK_ENGRAM, 0, sel.id())))
                    .bounds(winX + 220, winY + 166, 126, 18).build());

            this.addRenderableWidget(Button.builder(Component.literal("СКРАФТИТЬ"), b ->
                    ModNetwork.sendToServer(new C2SSurvivorActionPacket(
                            C2SSurvivorActionPacket.ACTION_CRAFT_ENGRAM, 0, sel.id())))
                    .bounds(winX + 220, winY + 188, 126, 20).build());
        }
    }

    private void initCharacterTab() {
        SurvivorData d = ClientSurvivorCache.getLocal();
        int cx = winX + 124;
        int cy = winY + 56;

        this.addRenderableWidget(Button.builder(Component.literal("Сменить тон кожи"), b ->
                sendAppearanceUpdate(d.getSkinToneIndex() + 1, d.getImplantColorIndex(),
                        d.getHeightScale(), d.getShoulderWidth(), d.getArmThickness(), d.getLegLength(), d.getHeadScale()))
                .bounds(cx, cy, 108, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("Цвет Импланта"), b ->
                sendAppearanceUpdate(d.getSkinToneIndex(), d.getImplantColorIndex() + 1,
                        d.getHeightScale(), d.getShoulderWidth(), d.getArmThickness(), d.getLegLength(), d.getHeadScale()))
                .bounds(cx + 112, cy, 108, 18).build());

        addCharStep(cx, cy + 26, () -> sendAppearanceUpdate(d.getSkinToneIndex(), d.getImplantColorIndex(),
                d.getHeightScale() - 0.04f, d.getShoulderWidth(), d.getArmThickness(), d.getLegLength(), d.getHeadScale()),
                () -> sendAppearanceUpdate(d.getSkinToneIndex(), d.getImplantColorIndex(),
                        d.getHeightScale() + 0.04f, d.getShoulderWidth(), d.getArmThickness(), d.getLegLength(), d.getHeadScale()));

        addCharStep(cx, cy + 48, () -> sendAppearanceUpdate(d.getSkinToneIndex(), d.getImplantColorIndex(),
                d.getHeightScale(), d.getShoulderWidth() - 0.05f, d.getArmThickness(), d.getLegLength(), d.getHeadScale()),
                () -> sendAppearanceUpdate(d.getSkinToneIndex(), d.getImplantColorIndex(),
                        d.getHeightScale(), d.getShoulderWidth() + 0.05f, d.getArmThickness(), d.getLegLength(), d.getHeadScale()));

        addCharStep(cx, cy + 70, () -> sendAppearanceUpdate(d.getSkinToneIndex(), d.getImplantColorIndex(),
                d.getHeightScale(), d.getShoulderWidth(), d.getArmThickness() - 0.05f, d.getLegLength(), d.getHeadScale()),
                () -> sendAppearanceUpdate(d.getSkinToneIndex(), d.getImplantColorIndex(),
                        d.getHeightScale(), d.getShoulderWidth(), d.getArmThickness() + 0.05f, d.getLegLength(), d.getHeadScale()));

        addCharStep(cx, cy + 92, () -> sendAppearanceUpdate(d.getSkinToneIndex(), d.getImplantColorIndex(),
                d.getHeightScale(), d.getShoulderWidth(), d.getArmThickness(), d.getLegLength() - 0.04f, d.getHeadScale()),
                () -> sendAppearanceUpdate(d.getSkinToneIndex(), d.getImplantColorIndex(),
                        d.getHeightScale(), d.getShoulderWidth(), d.getArmThickness(), d.getLegLength() + 0.04f, d.getHeadScale()));

        addCharStep(cx, cy + 114, () -> sendAppearanceUpdate(d.getSkinToneIndex(), d.getImplantColorIndex(),
                d.getHeightScale(), d.getShoulderWidth(), d.getArmThickness(), d.getLegLength(), d.getHeadScale() - 0.05f),
                () -> sendAppearanceUpdate(d.getSkinToneIndex(), d.getImplantColorIndex(),
                        d.getHeightScale(), d.getShoulderWidth(), d.getArmThickness(), d.getLegLength(), d.getHeadScale() + 0.05f));
    }

    private void addCharStep(int x, int y, Runnable minus, Runnable plus) {
        this.addRenderableWidget(Button.builder(Component.literal("-"), b -> minus.run()).bounds(x + 150, y, 24, 16).build());
        this.addRenderableWidget(Button.builder(Component.literal("+"), b -> plus.run()).bounds(x + 178, y, 24, 16).build());
    }

    private void sendAppearanceUpdate(int skin, int imp, float h, float sh, float arm, float leg, float head) {
        SurvivorData d = ClientSurvivorCache.getLocal();
        ModNetwork.sendToServer(new C2SSpawnSelectionPacket(
                d.getLastSpawnZone(), d.getSurvivorName(), skin % 6, imp % 5,
                Mth.clamp(h, 0.80f, 1.20f), Mth.clamp(sh, 0.80f, 1.35f),
                Mth.clamp(arm, 0.75f, 1.35f), Mth.clamp(leg, 0.82f, 1.20f),
                Mth.clamp(head, 0.80f, 1.25f), false
        ));
    }

    private void initRidingTab() {
        SurvivorData d = ClientSurvivorCache.getLocal();
        int rx = winX + 14;
        int ry = winY + 54;

        this.addRenderableWidget(Button.builder(Component.literal(
                "Авто 3-е лицо в седле: " + (d.isAutoThirdPersonOnMount() ? "ВКЛ" : "ВЫКЛ")), b -> {
            ModNetwork.sendToServer(new C2SUpdatePreferencesPacket(
                    !d.isAutoThirdPersonOnMount(), d.getMountCameraZoom(), d.isMousePitchFlight(),
                    d.isAutoSprintOnMount(), d.getDefaultTamedStance()));
        }).bounds(rx, ry, 200, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal(
                "Полёт Птера по взгляду мыши: " + (d.isMousePitchFlight() ? "ВКЛ" : "ВЫКЛ")), b -> {
            ModNetwork.sendToServer(new C2SUpdatePreferencesPacket(
                    d.isAutoThirdPersonOnMount(), d.getMountCameraZoom(), !d.isMousePitchFlight(),
                    d.isAutoSprintOnMount(), d.getDefaultTamedStance()));
        }).bounds(rx, ry + 22, 200, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal(
                "Авто-спринт верхом: " + (d.isAutoSprintOnMount() ? "ВКЛ" : "ВЫКЛ")), b -> {
            ModNetwork.sendToServer(new C2SUpdatePreferencesPacket(
                    d.isAutoThirdPersonOnMount(), d.getMountCameraZoom(), d.isMousePitchFlight(),
                    !d.isAutoSprintOnMount(), d.getDefaultTamedStance()));
        }).bounds(rx, ry + 44, 200, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal(
                "Поведение новых дино: " + STANCE_LABELS[d.getDefaultTamedStance()]), b -> {
            ModNetwork.sendToServer(new C2SUpdatePreferencesPacket(
                    d.isAutoThirdPersonOnMount(), d.getMountCameraZoom(), d.isMousePitchFlight(),
                    d.isAutoSprintOnMount(), (d.getDefaultTamedStance() + 1) % 3));
        }).bounds(rx, ry + 66, 200, 18).build());

        // Global Whistle Buttons (Right column)
        int wx = winX + 224;
        String[] whistles = {"Свист: ВСЕ ЗА МНОЙ", "Свист: ВСЕ СТОЯТЬ", "Свист: ВСЕ ПАССИВ", "Свист: ВСЕ ЗАЩИТА", "Свист: ВСЕ В АТАКУ"};
        for (int i = 0; i < whistles.length; i++) {
            final int wCmd = i;
            this.addRenderableWidget(Button.builder(Component.literal(whistles[i]), b ->
                    ModNetwork.sendToServer(new C2SSurvivorActionPacket(
                            C2SSurvivorActionPacket.ACTION_GLOBAL_WHISTLE, wCmd, "")))
                    .bounds(wx, ry + i * 24, 120, 20).build());
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        ArkGuiWidgets.drawMcArkWindow(g, winX, winY, winW, winH);

        SurvivorData d = ClientSurvivorCache.getLocal();
        String stationSuffix = switch (stationTier) {
            case 1 -> " • [СТУПКА И ПЕСТИК]";
            case 2 -> " • [ВЕРСТАК КУЗНЕЦА]";
            case 3 -> " • [ТЕРМИНАЛ ОБЕЛИСКА ARK]";
            default -> "";
        };
        g.drawString(this.font, "ПЛАНШЕТ ВЫЖИВШЕГО ARK — " + d.getSurvivorName() + " (Ур. " + d.getLevel() + ")" + stationSuffix,
                winX + 8, winY + 7, ArkGuiWidgets.ARK_CYAN, true);

        if (currentTab == 0) {
            renderStatsTab(g, mouseX, mouseY, d);
        } else if (currentTab == 1) {
            renderEngramsTab(g, d);
        } else if (currentTab == 2) {
            renderCharacterTab(g, mouseX, mouseY, d);
        } else if (currentTab == 3) {
            renderRidingTab(g, d);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderStatsTab(GuiGraphics g, int mouseX, int mouseY, SurvivorData d) {
        // Left 3D Live Player Model Box!
        int boxX = winX + 10;
        int boxY = winY + 50;
        ArkGuiWidgets.drawInsetBox(g, boxX, boxY, 96, 134);
        if (this.minecraft != null && this.minecraft.player != null) {
            float yaw = (float) (boxX + 48 - mouseX) / 40.0F;
            float pitch = (float) (boxY + 50 - mouseY) / 40.0F;
            ArkGuiWidgets.renderLivingEntity(g, boxX + 48, boxY + 120, 52, yaw, pitch, this.minecraft.player);
        }

        // Weight & XP summary below 3D box
        g.drawString(this.font, String.format("Вес: %.1f / %.0f кг", d.getCurrentWeight(), d.getMaxWeight()),
                boxX, boxY + 140, d.isOverEncumbered() ? 0xFFFF4444 : ArkGuiWidgets.ARK_GOLD, true);
        g.drawString(this.font, String.format("Опыт: %d / %d", d.getXp(), d.getXpForNextLevel()),
                boxX, boxY + 152, 0xFF8BE9FD, false);
        g.drawString(this.font, "Доступно очков: " + d.getStatPoints(),
                boxX, boxY + 164, d.getStatPoints() > 0 ? 0xFF50FA7B : 0xFF94A3B8, true);

        // Right 8 ARK Stat Rows
        String[] statValues = {
                String.format("%.0f HP", d.getMaxHealthPoints()),
                String.format("%.0f", d.getMaxStamina()),
                String.format("%.0f", d.getMaxOxygen()),
                String.format("%.0f", d.getMaxFoodCapacity()),
                String.format("%.0f", d.getMaxWater()),
                String.format("%.0f кг", d.getMaxWeight()),
                String.format("%.0f%%", d.getMeleeMultiplier() * 100f),
                String.format("%.0f%%", d.getSpeedMultiplier() * 100f)
        };

        int rx = winX + 114;
        int ry = winY + 54;
        for (int i = 0; i < SurvivorData.STAT_COUNT; i++) {
            ArkGuiWidgets.drawInsetBox(g, rx, ry + i * 19, 206, 16);
            g.drawString(this.font, STAT_NAMES[i], rx + 4, ry + i * 19 + 4, 0xFFE2E8F0, false);
            String val = statValues[i] + " (+" + d.getStatLevel(i) + ")";
            g.drawString(this.font, val, rx + 202 - this.font.width(val), ry + i * 19 + 4, ArkGuiWidgets.ARK_CYAN, false);
        }
    }

    private void renderEngramsTab(GuiGraphics g, SurvivorData d) {
        List<EngramRegistry.EngramEntry> all = EngramRegistry.getAll();
        int perPage = 8;
        int start = engramPage * perPage;

        for (int slot = 0; slot < perPage && (start + slot) < all.size(); slot++) {
            EngramRegistry.EngramEntry entry = all.get(start + slot);
            int col = slot % 2;
            int row = slot / 2;
            int bx = winX + 10 + col * 102;
            int by = winY + 52 + row * 32;

            ArkGuiWidgets.drawMcSlot(g, bx, by + 1);
            g.renderItem(entry.output().get(), bx + 1, by + 2);

            boolean unlocked = d.hasEngram(entry.id());
            String status = unlocked ? "Изучено" : ("Ур." + entry.requiredLevel() + " • " + entry.epCost() + " EP");
            int stColor = unlocked ? 0xFF4BFF7B : (d.getLevel() >= entry.requiredLevel() ? ArkGuiWidgets.ARK_GOLD : 0xFFFF6B6B);
            g.drawString(this.font, status, bx + 20, by + 21, stColor, false);
        }

        g.drawString(this.font, "Очки Энграмм: " + d.getEngramPoints() + " EP",
                winX + 74, winY + 191, ArkGuiWidgets.ARK_GOLD, true);

        // Right Engram Inspector & Crafting Panel
        int dx = winX + 216;
        int dy = winY + 50;
        ArkGuiWidgets.drawInsetBox(g, dx, dy, 134, 164);

        if (selectedEngramIdx >= 0 && selectedEngramIdx < all.size()) {
            EngramRegistry.EngramEntry sel = all.get(selectedEngramIdx);
            ItemStack out = sel.output().get();
            g.renderItem(out, dx + 6, dy + 6);
            g.drawString(this.font, out.getHoverName().getString() + " x" + out.getCount(),
                    dx + 26, dy + 10, ArkGuiWidgets.ARK_CYAN, true);

            String stationReq = switch (sel.stationTier()) {
                case 1 -> "Нужна: Ступка и пестик";
                case 2 -> "Нужен: Верстак кузнеца";
                default -> "Крафт: В руках";
            };
            g.drawString(this.font, stationReq, dx + 6, dy + 28, 0xFFFFD97D, false);
            g.drawString(this.font, "Ресурсы:", dx + 6, dy + 42, 0xFFCBD5E1, false);

            Player player = this.minecraft != null ? this.minecraft.player : null;
            int iy = dy + 54;
            for (EngramRegistry.IngredientSpec ing : sel.ingredients()) {
                int have = player != null ? EngramRegistry.countMatching(player.getInventory(), ing.matcher()) : 0;
                int col = have >= ing.count() ? 0xFF50FA7B : 0xFFFF6E6E;
                String line = Component.translatable(ing.labelKey()).getString() + ": " + have + "/" + ing.count();
                g.drawString(this.font, line, dx + 6, iy, col, false);
                iy += 12;
            }
        }
    }

    private void renderCharacterTab(GuiGraphics g, int mouseX, int mouseY, SurvivorData d) {
        int boxX = winX + 12;
        int boxY = winY + 52;
        ArkGuiWidgets.drawInsetBox(g, boxX, boxY, 102, 152);
        if (this.minecraft != null && this.minecraft.player != null) {
            float yaw = (float) (boxX + 51 - mouseX) / 40.0F;
            float pitch = (float) (boxY + 60 - mouseY) / 40.0F;
            ArkGuiWidgets.renderLivingEntity(g, boxX + 51, boxY + 136, 56, yaw, pitch, this.minecraft.player);
        }

        int lx = winX + 124;
        int ly = winY + 86;
        g.drawString(this.font, String.format("Рост выжившего: %.0f%%", d.getHeightScale() * 100f), lx, ly, 0xFFE2E8F0, false);
        g.drawString(this.font, String.format("Ширина плеч / торса: %.0f%%", d.getShoulderWidth() * 100f), lx, ly + 22, 0xFFE2E8F0, false);
        g.drawString(this.font, String.format("Мускулатура рук: %.0f%%", d.getArmThickness() * 100f), lx, ly + 44, 0xFFE2E8F0, false);
        g.drawString(this.font, String.format("Длина ног: %.0f%%", d.getLegLength() * 100f), lx, ly + 66, 0xFFE2E8F0, false);
        g.drawString(this.font, String.format("Размер головы: %.0f%%", d.getHeadScale() * 100f), lx, ly + 88, 0xFFE2E8F0, false);
    }

    private void renderRidingTab(GuiGraphics g, SurvivorData d) {
        int rx = winX + 14;
        g.drawString(this.font, "Подсказки управления динозаврами и выжившим:", rx, winY + 148, ArkGuiWidgets.ARK_GOLD, true);
        g.drawString(this.font, "• ПКМ по спящему дино -> Инвентарь приручения и Наркотик", rx, winY + 161, 0xFFCBD5E1, false);
        g.drawString(this.font, "• Shift + ПКМ по своему дино -> Седло, Груз и Прокачка статов", rx, winY + 173, 0xFFCBD5E1, false);
        g.drawString(this.font, "• В седле: [R] Атака/Сбор/Бочка • [C] Полёт/Рёв • [V] Ползком • [H] Имплант", rx, winY + 185, 0xFF8BE9FD, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
