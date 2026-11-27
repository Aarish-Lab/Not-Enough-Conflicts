package com.darkvenice.notenoughconflicts.gui;

import com.darkvenice.notenoughconflicts.config.ModConfig;
import com.darkvenice.notenoughconflicts.discovery.KeybindDiscovery;
import com.darkvenice.notenoughconflicts.discovery.KeybindEntry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FinderScreen extends Screen {
    private final Screen parent;
    private final List<KeybindEntry> allEntries;
    private final List<Integer> capturedKeys = new ArrayList<>();
    private String query = "";
    private boolean capturing = true;
    private boolean contains = ModConfig.get().defaultMode == ModConfig.SearchMode.CONTAINS;
    private int scroll;
    private final String selectedScopeMod;
    private boolean globalScope = true;
    private Button scopeButton;

    public FinderScreen(Screen parent) {
        super(Component.translatable("notenoughconflicts.title"));
        this.parent = parent;
        this.allEntries = KeybindDiscovery.discover();
        String selected = ControlsTabState.selectedMod();
        this.selectedScopeMod = "*".equals(selected) ? "minecraft" : selected;
    }

    @Override
    protected void init() {
        int center = width / 2;
        int left = center - 178;
        addRenderableWidget(Button.builder(Component.literal(contains ? "Contains key" : "Exact match"), b -> {
            contains = !contains;
            b.setMessage(Component.literal(contains ? "Contains key" : "Exact match"));
            scroll = 0;
        }).bounds(left, height - 34, 94, 20).build());
        scopeButton = Button.builder(scopeLabel(), b -> {
            globalScope = !globalScope;
            b.setMessage(scopeLabel());
            scroll = 0;
        }).bounds(left + 100, height - 34, 110, 20).build();
        addRenderableWidget(scopeButton);
        addRenderableWidget(Button.builder(Component.literal("Clear"), b -> {
            capturedKeys.clear();
            query = "";
            capturing = true;
            scroll = 0;
        }).bounds(left + 216, height - 34, 60, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("notenoughconflicts.close"), b -> onClose())
                .bounds(left + 282, height - 34, 72, 20).build());
    }

    private Component scopeLabel() {
        return Component.literal(globalScope
                ? "Scope: All mods"
                : "Scope: " + KeybindDiscovery.displayName(selectedScopeMod));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        if (!capturing) {
            return super.keyPressed(event);
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!capturedKeys.isEmpty()) {
                capturedKeys.remove(capturedKeys.size() - 1);
            }
            rebuildQuery();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            capturing = false;
            return true;
        }
        if (key == GLFW.GLFW_KEY_LEFT_CONTROL || key == GLFW.GLFW_KEY_RIGHT_CONTROL
                || key == GLFW.GLFW_KEY_LEFT_SHIFT || key == GLFW.GLFW_KEY_RIGHT_SHIFT
                || key == GLFW.GLFW_KEY_LEFT_ALT || key == GLFW.GLFW_KEY_RIGHT_ALT) {
            if (!capturedKeys.contains(key)) {
                capturedKeys.add(key);
            }
            rebuildQuery();
            return true;
        }
        if (key >= 0 && !capturedKeys.contains(key)) {
            capturedKeys.add(key);
            rebuildQuery();
            capturing = false;
            return true;
        }
        return true;
    }

    private String keyLabel(int key) {
        if (key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_Z) {
            return Character.toString((char) (key - GLFW.GLFW_KEY_A + 'A'));
        }
        if (key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9) {
            return Character.toString((char) (key - GLFW.GLFW_KEY_0 + '0'));
        }
        if (key >= GLFW.GLFW_KEY_F1 && key <= GLFW.GLFW_KEY_F25) {
            return "F" + (key - GLFW.GLFW_KEY_F1 + 1);
        }
        return switch (key) {
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_ENTER -> "ENTER";
            case GLFW.GLFW_KEY_TAB -> "TAB";
            case GLFW.GLFW_KEY_ESCAPE -> "ESC";
            case GLFW.GLFW_KEY_UP -> "UP";
            case GLFW.GLFW_KEY_DOWN -> "DOWN";
            case GLFW.GLFW_KEY_LEFT -> "LEFT";
            case GLFW.GLFW_KEY_RIGHT -> "RIGHT";
            default -> GLFW.glfwGetKeyName(key, 0) == null
                    ? "KEY_" + key
                    : GLFW.glfwGetKeyName(key, 0).toUpperCase();
        };
    }

    private boolean isModifier(int key) {
        return key == GLFW.GLFW_KEY_LEFT_CONTROL || key == GLFW.GLFW_KEY_RIGHT_CONTROL
                || key == GLFW.GLFW_KEY_LEFT_SHIFT || key == GLFW.GLFW_KEY_RIGHT_SHIFT
                || key == GLFW.GLFW_KEY_LEFT_ALT || key == GLFW.GLFW_KEY_RIGHT_ALT;
    }

    private void rebuildQuery() {
        List<String> parts = new ArrayList<>();
        boolean ctrl = capturedKeys.contains(GLFW.GLFW_KEY_LEFT_CONTROL)
                || capturedKeys.contains(GLFW.GLFW_KEY_RIGHT_CONTROL);
        boolean shift = capturedKeys.contains(GLFW.GLFW_KEY_LEFT_SHIFT)
                || capturedKeys.contains(GLFW.GLFW_KEY_RIGHT_SHIFT);
        boolean alt = capturedKeys.contains(GLFW.GLFW_KEY_LEFT_ALT)
                || capturedKeys.contains(GLFW.GLFW_KEY_RIGHT_ALT);

        if (ctrl) parts.add("CTRL+");
        if (alt) parts.add("ALT+");
        if (shift) parts.add("SHIFT+");

        for (int key : capturedKeys) {
            if (!isModifier(key)) {
                if (key >= 1000) {
                    parts.add("MOUSE_BUTTON_" + (key - 1000 + 1));
                } else {
                    parts.add(keyLabel(key));
                }
            }
        }
        query = String.join("", parts);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // Let actual UI controls receive clicks first; only clicks outside widgets are captured.
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        int button = event.button();
        if (capturing && button >= 0) {
            capturedKeys.removeIf(k -> !isModifier(k));
            capturedKeys.add(1000 + button);
            rebuildQuery();
            capturing = false;
            return true;
        }
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int panel = ModConfig.get().theme == ModConfig.Theme.MIDNIGHT_BLUE ? 0xF0121B32 : 0xF018181C;
        graphics.fill(width / 2 - 190, 34, width / 2 + 190, height - 62, panel);
        graphics.centeredText(font, title, width / 2, 14, 0xFFFFFFFF);
        graphics.text(font, capturing
                        ? "INPUT CAPTURE ACTIVE — press a key or mouse button"
                        : "Search: " + query,
                width / 2 - 176, 45, capturing ? 0x55D6FF : 0xFFFFFFFF);
        graphics.text(font, "Enter to finish capture • Backspace to edit • Clear to reset",
                width / 2 - 176, 61, 0xFFA0A0A0);

        List<KeybindEntry> results = query.isBlank()
                ? List.of()
                : KeybindDiscovery.search(allEntries, query, contains);
        if (!globalScope) {
            results = results.stream()
                    .filter(entry -> entry.modId().equals(selectedScopeMod))
                    .toList();
        }

        Map<String, Integer> counts = new HashMap<>();
        for (KeybindEntry entry : results) {
            if (!entry.binding().equalsIgnoreCase("Unbound")) {
                counts.merge(entry.conflictKey(), 1, Integer::sum);
            }
        }

        if (results.isEmpty()) {
            graphics.centeredText(font,
                    query.isBlank()
                            ? "Press a key combination to search"
                            : "No matching keybindings were found.",
                    width / 2, 104, 0xFFB8B8B8);
        } else {
            graphics.text(font, results.size() + " matching actions",
                    width / 2 - 176, 84, 0xFF55D6FF);
            int y = 101;
            for (int i = scroll; i < Math.min(results.size(), scroll + 11); i++) {
                KeybindEntry entry = results.get(i);
                boolean conflict = !entry.binding().equalsIgnoreCase("Unbound")
                        && counts.getOrDefault(entry.conflictKey(), 0) > 1;
                int color = conflict && ModConfig.get().highlightConflicts
                        ? 0xFFFF7777
                        : 0xFFE8E8E8;
                graphics.fill(width / 2 - 178, y - 3, width / 2 + 178, y + 24,
                        conflict ? 0x553F2020 : 0x33202020);
                graphics.text(font, entry.modName() + "  —  " + entry.description(),
                        width / 2 - 170, y, color);
                graphics.text(font, entry.binding(), width / 2 + 75, y + 12, 0xFFB8B8B8);
                y += 29;
            }
            long conflictCount = counts.values().stream().filter(count -> count > 1).count();
            graphics.text(font, conflictCount + " conflicting binding group(s)",
                    width / 2 - 176, height - 56, 0xFFFF7777);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
