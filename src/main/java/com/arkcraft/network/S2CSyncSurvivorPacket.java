package com.arkcraft.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CSyncSurvivorPacket {
    private final int entityId;
    private final CompoundTag dataTag;

    public S2CSyncSurvivorPacket(int entityId, CompoundTag dataTag) {
        this.entityId = entityId;
        this.dataTag = dataTag;
    }

    public static void encode(S2CSyncSurvivorPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.entityId);
        buf.writeNbt(msg.dataTag);
    }

    public static S2CSyncSurvivorPacket decode(FriendlyByteBuf buf) {
        return new S2CSyncSurvivorPacket(buf.readInt(), buf.readNbt());
    }

    public static void handle(S2CSyncSurvivorPacket msg, Supplier<NetworkEvent.Context> ctxSup) {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.arkcraft.client.ClientPacketHandlers.handleSyncSurvivor(msg.entityId, msg.dataTag)));
        ctx.setPacketHandled(true);
    }
}
