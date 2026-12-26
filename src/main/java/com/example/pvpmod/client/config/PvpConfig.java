package com.example.pvpmod.client.config;

import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Client-side configuration for the PvP Training Mod.
 */
public class PvpConfig {

    public boolean showHitboxes = true;
    public boolean showCooldownBar = true;
    public boolean showRangeIndicator = true;
    public int difficulty = 1; // 0=Beginner, 1=Intermediate, 2=Advanced, 3=Expert
    public boolean pingSimulatorEnabled = false;
    public int simulatedPingMs = 0;

    public static PvpConfig load() {
        PvpConfig config = new PvpConfig();
        // In a real implementation, load from Cloth Config / JSON file
        return config;
    }

    public static void save(PvpConfig config) {
        // Persist to file
    }
}