package com.arkcraft.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2COpenSpawnScreenPacket {
    private final boolean respawnMode;
    private final BlockPos greenObelisk;
    private final BlockPos blueObelisk;
    private final BlockPos redObelisk;

    public S2COpenSpawnScreenPacket(boolean respawnMode, BlockPos greenObelisk, BlockPos blueObelisk, BlockPos redObelisk) {
        this.respawnMode = respawnMode;
        this.greenObelisk = greenObelisk;
        this.blueObelisk = blueObelisk;
        this.redObelisk = redObelisk;
    }

    public static void encode(S2COpenSpawnScreenPacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.respawnMode);
        buf.writeBlockPos(msg.greenObelisk);
        buf.writeBlockPos(msg.blueObelisk);
        buf.writeBlockPos(msg.redObelisk);
    }

    public static S2COpenSpawnScreenPacket decode(FriendlyByteBuf buf) {
        return new S2COpenSpawnScreenPacket(
                buf.readBoolean(),
                buf.readBlockPos(),
                buf.readBlockPos(),
                buf.readBlockPos()
        );
    }

    public static void handle(S2COpenSpawnScreenPacket msg, Supplier<NetworkEvent.Context> ctxSup) {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.arkcraft.client.ClientPacketHandlers.handleOpenSpawnScreen(
                        msg.respawnMode, msg.greenObelisk, msg.blueObelisk, msg.redObelisk)));
        ctx.setPacketHandled(true);
    }
}
