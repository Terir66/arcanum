package com.arcanum.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class Keybinds {
    public static final String CATEGORY = "key.categories.arcanum";

    public static final KeyMapping CYCLE_SPELL = new KeyMapping(
            "key.arcanum.cycle_spell", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);

    public static final KeyMapping PREV_SPELL = new KeyMapping(
            "key.arcanum.prev_spell", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY);

    public static final KeyMapping OPEN_GRIMOIRE = new KeyMapping(
            "key.arcanum.open_grimoire", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);

    public static final KeyMapping OPEN_TREE = new KeyMapping(
            "key.arcanum.open_tree", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY);

    private Keybinds() {
    }
}
