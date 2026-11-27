package com.darkvenice.notenoughconflicts.client;

import com.darkvenice.notenoughconflicts.config.ModConfig;
import net.fabricmc.api.ClientModInitializer;

public final class NotEnoughConflictsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModConfig.load();
    }
}
