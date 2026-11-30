package com.arkcraft.client;

import com.arkcraft.survivor.SurvivorData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ClientSurvivorCache {
    private static final Map<Integer, SurvivorData> PLAYER_DATA = new HashMap<>();
    private static final SurvivorData FALLBACK = new SurvivorData();
    private static int implantInspectTicks = 0;

    private ClientSurvivorCache() {}

    public static void put(int entityId, CompoundTag tag) {
        SurvivorData d = PLAYER_DATA.computeIfAbsent(entityId, k -> new SurvivorData());
        d.loadNBT(tag);
    }

    public static SurvivorData getLocal() {
        Player p = Minecraft.getInstance().player;
        if (p == null) return FALLBACK;
        return PLAYER_DATA.getOrDefault(p.getId(), FALLBACK);
    }

    public static SurvivorData getForPlayer(Player player) {
        if (player == null) return FALLBACK;
        return PLAYER_DATA.getOrDefault(player.getId(), FALLBACK);
    }

    public static boolean isLocalProne() {
        return getLocal().isProne();
    }

    public static boolean isLocalUnconscious() {
        return getLocal().isUnconscious();
    }

    public static void triggerImplantInspect() {
        implantInspectTicks = 45;
    }

    public static int getImplantInspectTicks() {
        return implantInspectTicks;
    }

    public static void tickClient() {
        if (implantInspectTicks > 0) {
            implantInspectTicks--;
        }
    }

    public static void appendImplantTooltip(List<Component> tooltip) {
        SurvivorData d = getLocal();
        tooltip.add(Component.translatable("tooltip.arkcraft.implant_survivor", d.getSurvivorName(), d.getLevel())
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.arkcraft.implant_xp", d.getXp(), d.getXpForNextLevel())
                .withStyle(ChatFormatting.GREEN));
    }
}
