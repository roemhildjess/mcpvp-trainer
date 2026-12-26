package com.example.pvpmod.client;

import com.example.pvpmod.client.keybinds.PvpKeybinds;
import net.fabricmc.api.ClientModInitializer;

public class PvpClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PvpKeybinds.register();
    }
}