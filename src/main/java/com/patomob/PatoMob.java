package com.patomob;

import net.fabricmc.api.ModInitializer;

public class PatoMob implements ModInitializer {
    public static final String MOD_ID = "patomob";

    @Override
    public void onInitialize() {
        ModEntities.register();
    }
}
