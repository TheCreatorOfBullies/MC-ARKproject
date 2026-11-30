package com.arkcraft.network;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.survivor.SurvivorData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ArkCraftMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int nextId = 0;

    private ModNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(nextId++, S2CSyncSurvivorPacket.class,
                S2CSyncSurvivorPacket::encode, S2CSyncSurvivorPacket::decode, S2CSyncSurvivorPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, S2COpenSpawnScreenPacket.class,
                S2COpenSpawnScreenPacket::encode, S2COpenSpawnScreenPacket::decode, S2COpenSpawnScreenPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, S2COpenStationScreenPacket.class,
                S2COpenStationScreenPacket::encode, S2COpenStationScreenPacket::decode, S2COpenStationScreenPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(nextId++, C2SSpawnSelectionPacket.class,
                C2SSpawnSelectionPacket::encode, C2SSpawnSelectionPacket::decode, C2SSpawnSelectionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(nextId++, C2SSurvivorActionPacket.class,
                C2SSurvivorActionPacket::encode, C2SSurvivorActionPacket::decode, C2SSurvivorActionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(nextId++, C2SUpdatePreferencesPacket.class,
                C2SUpdatePreferencesPacket::encode, C2SUpdatePreferencesPacket::decode, C2SUpdatePreferencesPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(nextId++, C2SDinoControlPacket.class,
                C2SDinoControlPacket::encode, C2SDinoControlPacket::decode, C2SDinoControlPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void sendToPlayer(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendToTrackingAndSelf(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), packet);
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void syncSurvivor(ServerPlayer player, SurvivorData data) {
        sendToTrackingAndSelf(player, new S2CSyncSurvivorPacket(player.getId(), data.saveNBT()));
    }
}
