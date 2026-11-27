package com.darkvenice.notenoughconflicts.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    public enum SearchMode { EXACT, CONTAINS }
    public enum Theme { DARK, MIDNIGHT_BLUE }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("notenoughconflicts.json");
    private static ModConfig INSTANCE = new ModConfig();

    public boolean showControlsButton = true;
    public boolean highlightConflicts = true;
    public SearchMode defaultMode = SearchMode.EXACT;
    public Theme theme = Theme.DARK;

    public static ModConfig get() { return INSTANCE; }

    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        try {
            ModConfig loaded = GSON.fromJson(Files.readString(FILE), ModConfig.class);
            if (loaded != null) INSTANCE = loaded;
            if (INSTANCE.defaultMode == null) INSTANCE.defaultMode = SearchMode.EXACT;
            if (INSTANCE.theme == null) INSTANCE.theme = Theme.DARK;
        } catch (Exception exception) {
            System.err.println("[Not Enough Conflicts] Could not load config: " + exception.getMessage());
            INSTANCE = new ModConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (IOException exception) {
            System.err.println("[Not Enough Conflicts] Could not save config: " + exception.getMessage());
        }
    }

    public static void reset() { INSTANCE = new ModConfig(); save(); }
}
