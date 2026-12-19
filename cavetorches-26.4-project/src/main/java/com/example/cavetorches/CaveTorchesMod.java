package com.example.cavetorches;

import net.fabricmc.api.ModInitializer;

public final class CaveTorchesMod implements ModInitializer {
    public static final String MOD_ID = "cavetorches";

    @Override
    public void onInitialize() {
        ModCommands.init();
    }
}
