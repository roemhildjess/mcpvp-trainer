package com.example.pvpmod;

import com.example.pvpmod.technique.TechniqueRegistry;
import net.fabricmc.api.ModInitializer;

/**
 * Common entrypoint. This class must not reference client-only Minecraft APIs.
 */
public class PvpMod implements ModInitializer {
    public static final String MOD_ID = "pvp-training-mod";

    @Override
    public void onInitialize() {
        System.out.println("[" + MOD_ID + "] PvP Training Mod initializing...");
        TechniqueRegistry.loadTechniques();
        System.out.println("[" + MOD_ID + "] Initialized with "
                + TechniqueRegistry.getModes().size() + " modes");
    }
}
