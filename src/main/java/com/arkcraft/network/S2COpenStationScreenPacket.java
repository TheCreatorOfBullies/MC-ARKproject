package com.arkcraft.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2COpenStationScreenPacket {
    private final int stationTier;
    private final BlockPos pos;

    public S2COpenStationScreenPacket(int stationTier, BlockPos pos) {
        this.stationTier = stationTier;
        this.pos = pos;
    }

    public static void encode(S2COpenStationScreenPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.stationTier);
        buf.writeBlockPos(msg.pos);
    }

    public static S2COpenStationScreenPacket decode(FriendlyByteBuf buf) {
        return new S2COpenStationScreenPacket(buf.readInt(), buf.readBlockPos());
    }

    public static void handle(S2COpenStationScreenPacket msg, Supplier<NetworkEvent.Context> ctxSup) {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.arkcraft.client.ClientPacketHandlers.handleOpenStationScreen(msg.stationTier)));
        ctx.setPacketHandled(true);
    }
}
