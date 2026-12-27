package com.example.pvpmod.client.keybinds;

import com.example.pvpmod.client.gui.screens.MainScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Key mappings for the PvP Training Mod. */
public final class PvpKeybinds {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("pvp-training-mod", "main"));

    public static final KeyMapping OPEN_MAIN_MENU = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.pvp_training.open_main_menu",
                    InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, CATEGORY));

    public static final KeyMapping TOGGLE_PRACTICE = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.pvp_training.toggle_practice",
                    InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F7, CATEGORY));

    private PvpKeybinds() {
    }

    /** Key mappings are registered when their static fields are initialized. */
    public static void register() {
        // Intentionally empty.
    }

    public static void onKeyPress() {
        Minecraft client = Minecraft.getInstance();
        while (OPEN_MAIN_MENU.consumeClick()) {
            if (client.gui.screen() == null) {
                client.gui.setScreen(new MainScreen());
            } else if (client.gui.screen() instanceof MainScreen) {
                client.gui.setScreen(null);
            }
        }

        // F7 is reserved for the practice toggle. No practice toggle action is
        // implemented in this project yet, so consume it without side effects.
        while (TOGGLE_PRACTICE.consumeClick()) {
            // TODO: connect this key to a registered training session.
        }
    }
}
