package com.example.pvpmod.client.keybinds;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import com.example.pvpmod.client.gui.screens.MainScreen;
import org.lwjgl.glfw.GLFW;

/**
 * Keybinds for the PvP Training Mod.
 */
public class PvpKeybinds {

    public static final KeyMapping OPEN_MAIN_MENU = new KeyMapping(
            "key.pvp_training.open_main_menu",
            GLFW.GLFW_KEY_P,
            "category.pvp_training");

    public static final KeyMapping TOGGLE_PRACTICE = new KeyMapping(
            "key.pvp_training.toggle_practice",
            GLFW.GLFW_KEY_F7,
            "category.pvp_training");

    public static void register() {
        net.minecraft.client.KeyMappingRegistry.register(OPEN_MAIN_MENU);
        net.minecraft.client.KeyMappingRegistry.register(TOGGLE_PRACTICE);
    }

    public static void onKeyPress() {
        if (OPEN_MAIN_MENU.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            Screen current = mc.screen;
            if (current == null) {
                mc.setScreen(new MainScreen());
            } else if (current instanceof MainScreen) {
                mc.setScreen(null);
            }
        }
    }
}