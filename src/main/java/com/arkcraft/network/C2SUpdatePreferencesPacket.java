package com.arkcraft.network;

import com.arkcraft.survivor.SurvivorCapability;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SUpdatePreferencesPacket {
    private final boolean autoThirdPerson;
    private final float mountCameraZoom;
    private final boolean mousePitchFlight;
    private final boolean autoSprintMount;
    private final int defaultStance;

    public C2SUpdatePreferencesPacket(boolean autoThirdPerson, float mountCameraZoom,
                                      boolean mousePitchFlight, boolean autoSprintMount, int defaultStance) {
        this.autoThirdPerson = autoThirdPerson;
        this.mountCameraZoom = mountCameraZoom;
        this.mousePitchFlight = mousePitchFlight;
        this.autoSprintMount = autoSprintMount;
        this.defaultStance = defaultStance;
    }

    public static void encode(C2SUpdatePreferencesPacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.autoThirdPerson);
        buf.writeFloat(msg.mountCameraZoom);
        buf.writeBoolean(msg.mousePitchFlight);
        buf.writeBoolean(msg.autoSprintMount);
        buf.writeInt(msg.defaultStance);
    }

    public static C2SUpdatePreferencesPacket decode(FriendlyByteBuf buf) {
        return new C2SUpdatePreferencesPacket(
                buf.readBoolean(),
                buf.readFloat(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readInt()
        );
    }

    public static void handle(C2SUpdatePreferencesPacket msg, Supplier<NetworkEvent.Context> ctxSup) {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;
            SurvivorCapability.get(player).ifPresent(data -> {
                data.setAutoThirdPersonOnMount(msg.autoThirdPerson);
                data.setMountCameraZoom(msg.mountCameraZoom);
                data.setMousePitchFlight(msg.mousePitchFlight);
                data.setAutoSprintOnMount(msg.autoSprintMount);
                data.setDefaultTamedStance(msg.defaultStance);
                ModNetwork.syncSurvivor(player, data);
            });
        });
        ctx.setPacketHandled(true);
    }
}
