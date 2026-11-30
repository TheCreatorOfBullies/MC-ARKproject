package com.arkcraft.client;

import com.arkcraft.client.gui.ArkSpawnScreen;
import com.arkcraft.client.gui.ArkSurvivorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

public final class ClientPacketHandlers {
    private ClientPacketHandlers() {}

    public static void handleSyncSurvivor(int entityId, CompoundTag tag) {
        ClientSurvivorCache.put(entityId, tag);
    }

    public static void handleOpenSpawnScreen(boolean respawnMode, BlockPos green, BlockPos blue, BlockPos red) {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new ArkSpawnScreen(respawnMode, green, blue, red));
    }

    public static void handleOpenStationScreen(int stationTier) {
        Minecraft mc = Minecraft.getInstance();
        ArkSurvivorScreen screen = new ArkSurvivorScreen(stationTier);
        mc.setScreen(screen);
    }
}
