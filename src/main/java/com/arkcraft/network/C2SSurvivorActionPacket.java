package com.arkcraft.network;

import com.arkcraft.block.ArkStationBlock;
import com.arkcraft.entity.ArkDinoBase;
import com.arkcraft.survivor.EngramRegistry;
import com.arkcraft.survivor.SurvivorCapability;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

public class C2SSurvivorActionPacket {
    public static final int ACTION_UPGRADE_STAT = 0;
    public static final int ACTION_UNLOCK_ENGRAM = 1;
    public static final int ACTION_CRAFT_ENGRAM = 2;
    public static final int ACTION_TOGGLE_PRONE = 3;
    public static final int ACTION_GLOBAL_WHISTLE = 4;

    private final int actionType;
    private final int intArg;
    private final String strArg;

    public C2SSurvivorActionPacket(int actionType, int intArg, String strArg) {
        this.actionType = actionType;
        this.intArg = intArg;
        this.strArg = strArg != null ? strArg : "";
    }

    public static void encode(C2SSurvivorActionPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.actionType);
        buf.writeInt(msg.intArg);
        buf.writeUtf(msg.strArg, 64);
    }

    public static C2SSurvivorActionPacket decode(FriendlyByteBuf buf) {
        return new C2SSurvivorActionPacket(buf.readInt(), buf.readInt(), buf.readUtf(64));
    }

    public static void handle(C2SSurvivorActionPacket msg, Supplier<NetworkEvent.Context> ctxSup) {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;

            SurvivorCapability.get(player).ifPresent(data -> {
                switch (msg.actionType) {
                    case ACTION_UPGRADE_STAT -> {
                        if (data.upgradeStat(msg.intArg, player)) {
                            player.level().playSound(null, player.blockPosition(),
                                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7F, 1.3F);
                        }
                    }
                    case ACTION_UNLOCK_ENGRAM -> {
                        EngramRegistry.EngramEntry entry = EngramRegistry.get(msg.strArg);
                        if (entry != null && !data.hasEngram(entry.id()) && data.getLevel() >= entry.requiredLevel()) {
                            if (data.spendEngramPoints(entry.epCost())) {
                                data.unlockEngram(entry.id());
                                player.level().playSound(null, player.blockPosition(),
                                        SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.9F, 1.15F);
                            }
                        }
                    }
                    case ACTION_CRAFT_ENGRAM -> {
                        int nearbyStationTier = detectNearbyStationTier(player);
                        if (EngramRegistry.craft(player, data, msg.strArg, nearbyStationTier)) {
                            player.level().playSound(null, player.blockPosition(),
                                    SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.45F, 1.35F);
                        }
                    }
                    case ACTION_TOGGLE_PRONE -> {
                        data.setProne(!data.isProne());
                    }
                    case ACTION_GLOBAL_WHISTLE -> {
                        AABB whistleBox = player.getBoundingBox().inflate(36.0D);
                        List<ArkDinoBase> owned = player.level().getEntitiesOfClass(ArkDinoBase.class, whistleBox,
                                d -> d.isTamed() && d.isOwnedBy(player) && !d.isUnconscious());
                        for (ArkDinoBase dino : owned) {
                            if (msg.intArg == 0) dino.setOrder(0);       // Follow All
                            else if (msg.intArg == 1) dino.setOrder(1);  // Stop All
                            else if (msg.intArg == 2) dino.setStance(0); // Passive All
                            else if (msg.intArg == 3) dino.setStance(1); // Neutral All
                            else if (msg.intArg == 4) dino.setStance(2); // Aggressive All
                        }
                        player.level().playSound(null, player.blockPosition(),
                                SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.PLAYERS, 1.0F, 1.4F);
                        player.displayClientMessage(Component.translatable("message.arkcraft.whistle_" + msg.intArg, owned.size())
                                .withStyle(ChatFormatting.GREEN), true);
                    }
                }
                ModNetwork.syncSurvivor(player, data);
            });
        });
        ctx.setPacketHandled(true);
    }

    private static int detectNearbyStationTier(ServerPlayer player) {
        int best = 0;
        BlockPos center = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-5, -3, -5), center.offset(5, 3, 5))) {
            Block b = player.level().getBlockState(pos).getBlock();
            if (b instanceof ArkStationBlock station) {
                best = Math.max(best, station.getStationType().tierId);
            }
        }
        return best;
    }
}
