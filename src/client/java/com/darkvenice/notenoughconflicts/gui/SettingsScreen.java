package com.darkvenice.notenoughconflicts.gui;

import com.darkvenice.notenoughconflicts.config.ModConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SettingsScreen extends Screen {
    private final Screen parent;
    public SettingsScreen(Screen parent) {
        super(Component.translatable("notenoughconflicts.settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModConfig config = ModConfig.get();
        int x = width / 2 - 150;
        int y = height / 2 - 62;
        addRenderableWidget(Button.builder(label("Show Controls search button", config.showControlsButton), b -> {
            config.showControlsButton = !config.showControlsButton;
            b.setMessage(label("Show Controls search button", config.showControlsButton)); ModConfig.save();
        }).bounds(x, y, 300, 20).build());
        addRenderableWidget(Button.builder(label("Highlight conflicting bindings", config.highlightConflicts), b -> {
            config.highlightConflicts = !config.highlightConflicts;
            b.setMessage(label("Highlight conflicting bindings", config.highlightConflicts)); ModConfig.save();
        }).bounds(x, y + 26, 300, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Default mode: " + config.defaultMode.name()), b -> {
            config.defaultMode = config.defaultMode == ModConfig.SearchMode.EXACT ? ModConfig.SearchMode.CONTAINS : ModConfig.SearchMode.EXACT;
            b.setMessage(Component.literal("Default mode: " + config.defaultMode.name())); ModConfig.save();
        }).bounds(x, y + 52, 300, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Theme: " + config.theme.name()), b -> {
            config.theme = config.theme == ModConfig.Theme.DARK ? ModConfig.Theme.MIDNIGHT_BLUE : ModConfig.Theme.DARK;
            b.setMessage(Component.literal("Theme: " + config.theme.name())); ModConfig.save();
        }).bounds(x, y + 78, 300, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("notenoughconflicts.reset"), b -> {
            ModConfig.reset(); onClose();
        }).bounds(x, y + 110, 145, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("notenoughconflicts.close"), b -> onClose())
                .bounds(x + 155, y + 110, 145, 20).build());
    }

    private Component label(String text, boolean enabled) {
        return Component.literal(text + ": " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, height / 2 - 94, 0xFFFFFFFF);
        graphics.centeredText(font, "Changes are saved automatically", width / 2, height / 2 + 90, 0xFFA0A0A0);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }
}
