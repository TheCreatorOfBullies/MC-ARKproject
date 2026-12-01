package com.arkcraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class ArkIslandSavedData extends SavedData {
    private static final String DATA_NAME = "arkcraft_island_data";

    private boolean initialized = false;
    private BlockPos greenObeliskPos = BlockPos.ZERO;
    private BlockPos blueObeliskPos = BlockPos.ZERO;
    private BlockPos redObeliskPos = BlockPos.ZERO;
    private boolean greenBuilt = false;
    private boolean blueBuilt = false;
    private boolean redBuilt = false;

    public static ArkIslandSavedData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(
                ArkIslandSavedData::load,
                ArkIslandSavedData::new,
                DATA_NAME
        );
    }

    public static ArkIslandSavedData load(CompoundTag tag) {
        ArkIslandSavedData d = new ArkIslandSavedData();
        d.initialized = tag.getBoolean("Initialized");
        d.greenObeliskPos = BlockPos.of(tag.getLong("GreenPos"));
        d.blueObeliskPos = BlockPos.of(tag.getLong("BluePos"));
        d.redObeliskPos = BlockPos.of(tag.getLong("RedPos"));
        d.greenBuilt = tag.getBoolean("GreenBuilt");
        d.blueBuilt = tag.getBoolean("BlueBuilt");
        d.redBuilt = tag.getBoolean("RedBuilt");
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Initialized", initialized);
        tag.putLong("GreenPos", greenObeliskPos.asLong());
        tag.putLong("BluePos", blueObeliskPos.asLong());
        tag.putLong("RedPos", redObeliskPos.asLong());
        tag.putBoolean("GreenBuilt", greenBuilt);
        tag.putBoolean("BlueBuilt", blueBuilt);
        tag.putBoolean("RedBuilt", redBuilt);
        return tag;
    }

    public boolean isInitialized() { return initialized; }
    public void setInitialized(boolean v) { this.initialized = v; setDirty(); }

    public BlockPos getGreenObeliskPos() { return greenObeliskPos; }
    public void setGreenObeliskPos(BlockPos p) { this.greenObeliskPos = p; setDirty(); }

    public BlockPos getBlueObeliskPos() { return blueObeliskPos; }
    public void setBlueObeliskPos(BlockPos p) { this.blueObeliskPos = p; setDirty(); }

    public BlockPos getRedObeliskPos() { return redObeliskPos; }
    public void setRedObeliskPos(BlockPos p) { this.redObeliskPos = p; setDirty(); }

    public boolean isGreenBuilt() { return greenBuilt; }
    public void setGreenBuilt(boolean v) { this.greenBuilt = v; setDirty(); }

    public boolean isBlueBuilt() { return blueBuilt; }
    public void setBlueBuilt(boolean v) { this.blueBuilt = v; setDirty(); }

    public boolean isRedBuilt() { return redBuilt; }
    public void setRedBuilt(boolean v) { this.redBuilt = v; setDirty(); }
}
