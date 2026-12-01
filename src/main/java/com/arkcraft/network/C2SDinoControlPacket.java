package com.arkcraft.network;

import com.arkcraft.entity.ArkDinoBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SDinoControlPacket {
    public static final int CMD_MOUNT_PRIMARY = 0;
    public static final int CMD_MOUNT_SECONDARY = 1;
    public static final int CMD_FORCE_FEED = 2;
    public static final int CMD_UPGRADE_STAT = 3;
    public static final int CMD_CYCLE_STANCE = 4;
    public static final int CMD_CYCLE_ORDER = 5;

    private final int dinoEntityId;
    private final int commandType;
    private final int arg;

    public C2SDinoControlPacket(int dinoEntityId, int commandType, int arg) {
        this.dinoEntityId = dinoEntityId;
        this.commandType = commandType;
        this.arg = arg;
    }

    public static void encode(C2SDinoControlPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.dinoEntityId);
        buf.writeInt(msg.commandType);
        buf.writeInt(msg.arg);
    }

    public static C2SDinoControlPacket decode(FriendlyByteBuf buf) {
        return new C2SDinoControlPacket(buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void handle(C2SDinoControlPacket msg, Supplier<NetworkEvent.Context> ctxSup) {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;

            Entity entity = player.level().getEntity(msg.dinoEntityId);
            if (!(entity instanceof ArkDinoBase dino) || !dino.isAlive()) return;
            if (player.distanceToSqr(dino) > 100.0D) return;

            switch (msg.commandType) {
                case CMD_MOUNT_PRIMARY -> {
                    if (dino.getControllingPassenger() == player) {
                        dino.performPrimaryMountAbility(player);
                    }
                }
                case CMD_MOUNT_SECONDARY -> {
                    if (dino.getControllingPassenger() == player) {
                        dino.performSecondaryMountAbility(player);
                    }
                }
                case CMD_FORCE_FEED -> {
                    if (dino.isUnconscious() || dino.isOwnedBy(player)) {
                        if (dino.forceFeedFromInventory()) {
                            player.level().playSound(null, dino.blockPosition(),
                                    SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.9F, 1.0F);
                        }
                    }
                }
                case CMD_UPGRADE_STAT -> {
                    if (dino.isTamed() && dino.isOwnedBy(player)) {
                        if (dino.upgradeDinoStat(msg.arg)) {
                            player.level().playSound(null, dino.blockPosition(),
                                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.25F);
                        }
                    }
                }
                case CMD_CYCLE_STANCE -> {
                    if (dino.isTamed() && dino.isOwnedBy(player)) {
                        dino.setStance((dino.getStance() + 1) % 3);
                    }
                }
                case CMD_CYCLE_ORDER -> {
                    if (dino.isTamed() && dino.isOwnedBy(player)) {
                        dino.setOrder((dino.getOrder() + 1) % 2); // Toggle Follow / Stay
                    }
                }
            }
        });
        ctx.setPacketHandled(true);
    }
}
