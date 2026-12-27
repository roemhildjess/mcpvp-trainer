package com.example.pvpmod.client;

import com.example.pvpmod.client.config.PvpConfig;
import com.example.pvpmod.client.keybinds.PvpKeybinds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/** Client-only entrypoint for key mappings and client configuration. */
public class PvpClientMod implements ClientModInitializer {
    public static PvpConfig CONFIG;

    @Override
    public void onInitializeClient() {
        CONFIG = PvpConfig.load();
        PvpKeybinds.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> PvpKeybinds.onKeyPress());
    }
}
