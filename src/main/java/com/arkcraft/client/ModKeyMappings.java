package com.arkcraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

public final class ModKeyMappings {
    public static final String CATEGORY = "key.categories.arkcraft";

    public static final KeyMapping OPEN_SURVIVOR_GUI = new KeyMapping(
            "key.arkcraft.survivor_gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY);

    public static final KeyMapping DINO_PRIMARY_ATTACK = new KeyMapping(
            "key.arkcraft.dino_primary", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);

    public static final KeyMapping DINO_SECONDARY_ABILITY = new KeyMapping(
            "key.arkcraft.dino_secondary", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY);

    public static final KeyMapping TOGGLE_PRONE = new KeyMapping(
            "key.arkcraft.toggle_prone", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);

    public static final KeyMapping WHISTLE_CYCLE = new KeyMapping(
            "key.arkcraft.whistle_cycle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);

    public static final KeyMapping INSPECT_IMPLANT = new KeyMapping(
            "key.arkcraft.inspect_implant", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, CATEGORY);

    private ModKeyMappings() {}

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN_SURVIVOR_GUI);
        event.register(DINO_PRIMARY_ATTACK);
        event.register(DINO_SECONDARY_ABILITY);
        event.register(TOGGLE_PRONE);
        event.register(WHISTLE_CYCLE);
        event.register(INSPECT_IMPLANT);
    }
}
