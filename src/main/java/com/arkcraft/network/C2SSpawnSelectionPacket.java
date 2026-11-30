package com.arkcraft.network;

import com.arkcraft.registry.ModItems;
import com.arkcraft.survivor.SurvivorCapability;
import com.arkcraft.world.ArkIslandDirector;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SSpawnSelectionPacket {
    private final int zoneIndex;
    private final String survivorName;
    private final int skinTone;
    private final int implantColor;
    private final float heightScale;
    private final float shoulderWidth;
    private final float armThickness;
    private final float legLength;
    private final float headScale;
    private final boolean teleportToZone;

    public C2SSpawnSelectionPacket(int zoneIndex, String survivorName, int skinTone, int implantColor,
                                   float heightScale, float shoulderWidth, float armThickness,
                                   float legLength, float headScale, boolean teleportToZone) {
        this.zoneIndex = zoneIndex;
        this.survivorName = survivorName;
        this.skinTone = skinTone;
        this.implantColor = implantColor;
        this.heightScale = heightScale;
        this.shoulderWidth = shoulderWidth;
        this.armThickness = armThickness;
        this.legLength = legLength;
        this.headScale = headScale;
        this.teleportToZone = teleportToZone;
    }

    public static void encode(C2SSpawnSelectionPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.zoneIndex);
        buf.writeUtf(msg.survivorName != null ? msg.survivorName : "Survivor", 24);
        buf.writeInt(msg.skinTone);
        buf.writeInt(msg.implantColor);
        buf.writeFloat(msg.heightScale);
        buf.writeFloat(msg.shoulderWidth);
        buf.writeFloat(msg.armThickness);
        buf.writeFloat(msg.legLength);
        buf.writeFloat(msg.headScale);
        buf.writeBoolean(msg.teleportToZone);
    }

    public static C2SSpawnSelectionPacket decode(FriendlyByteBuf buf) {
        return new C2SSpawnSelectionPacket(
                buf.readInt(),
                buf.readUtf(24),
                buf.readInt(),
                buf.readInt(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readBoolean()
        );
    }

    public static void handle(C2SSpawnSelectionPacket msg, Supplier<NetworkEvent.Context> ctxSup) {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;

            SurvivorCapability.get(player).ifPresent(data -> {
                data.setCharacterCreated(true);
                data.setSurvivorName(msg.survivorName);
                data.setSkinToneIndex(msg.skinTone);
                data.setImplantColorIndex(msg.implantColor);
                data.setHeightScale(msg.heightScale);
                data.setShoulderWidth(msg.shoulderWidth);
                data.setArmThickness(msg.armThickness);
                data.setLegLength(msg.legLength);
                data.setHeadScale(msg.headScale);
                data.setLastSpawnZone(msg.zoneIndex);
                data.applyAttributes(player);

                ensureSpecimenImplant(player);

                if (msg.teleportToZone && player.server != null) {
                    ServerLevel overworld = player.server.overworld();
                    BlockPos spawnPos = ArkIslandDirector.findSpawnZoneLocation(overworld, msg.zoneIndex);
                    player.teleportTo(overworld, spawnPos.getX() + 0.5D, spawnPos.getY() + 0.2D, spawnPos.getZ() + 0.5D,
                            player.getYRot(), 0.0F);
                    player.fallDistance = 0.0F;
                    overworld.playSound(null, spawnPos, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 1.1F);
                    player.displayClientMessage(Component.translatable("message.arkcraft.woke_up_beach", data.getSurvivorName())
                            .withStyle(ChatFormatting.AQUA), true);
                }

                ModNetwork.syncSurvivor(player, data);
            });
        });
        ctx.setPacketHandled(true);
    }

    public static void ensureSpecimenImplant(ServerPlayer player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.SPECIMEN_IMPLANT.get())) {
                return;
            }
        }
        ItemStack implant = new ItemStack(ModItems.SPECIMEN_IMPLANT.get());
        if (!player.getInventory().add(implant)) {
            player.drop(implant, false);
        }
    }
}
