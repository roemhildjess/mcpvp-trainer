package com.example.pvpmod;

import com.example.pvpmod.technique.TechniqueRegistry;
import com.example.pvpmod.client.keybinds.PvpKeybinds;
import com.example.pvpmod.client.config.PvpConfig;
import com.example.pvpmod.server.TrainingManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class PvpMod implements ModInitializer {

    public static final String MOD_ID = "pvp-training-mod";
    public static PvpConfig CONFIG;

    @Override
    public void onInitialize() {
        System.out.println("[" + MOD_ID + "] PvP Training Mod initializing...");

        TechniqueRegistry.loadTechniques();
        CONFIG = PvpConfig.load();

        // Register keybinds
        PvpKeybinds.register();

        // Tick keybind handling
        ClientTickEvents.END_CLIENT_TICK.register(client -> PvpKeybinds.onKeyPress());

        System.out.println("[" + MOD_ID + "] Initialized with " + TechniqueRegistry.getModes().size() + " modes");
    }
}