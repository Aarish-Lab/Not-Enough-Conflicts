package com.darkvenice.notenoughconflicts.discovery;

import com.darkvenice.notenoughconflicts.gui.ControlsTabState;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Reads vanilla mappings and optional provider integrations without probing raw GLFW hooks. */
public final class KeybindDiscovery {
    private KeybindDiscovery() {}

    public static List<KeybindEntry> discover() {
        Minecraft minecraft = Minecraft.getInstance();
        List<KeybindEntry> entries = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (KeyMapping mapping : minecraft.options.keyMappings) {
            String modId = ownerId(mapping);
            String description = Component.translatable(mapping.getName()).getString();
            String binding = bindingLabel(mapping);
            if (binding == null || binding.isBlank()) binding = "Unbound";
            String identity = modId + "\u0000" + mapping.getName() + "\u0000" + binding;
            if (seen.add(identity)) entries.add(new KeybindEntry(modId, displayName(modId), description, binding));
        }

        discoverMultiKeyBindings(entries, seen);
        for (KeybindProvider provider : KeybindProviders.all()) {
            try {
                for (KeybindEntry entry : provider.getKeybinds()) {
                    if (entry == null) continue;
                    String identity = entry.modId() + "\u0000" + entry.description() + "\u0000" + entry.binding();
                    if (seen.add(identity)) entries.add(entry);
                }
            } catch (RuntimeException exception) {
                System.err.println("[Not Enough Conflicts] A keybind provider failed: " + exception.getMessage());
            }
        }
        entries.sort(Comparator.comparing(KeybindEntry::modName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(KeybindEntry::description, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(KeybindEntry::binding, String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(entries);
    }

    private static void discoverMultiKeyBindings(List<KeybindEntry> entries, Set<String> seen) {
        if (!FabricLoader.getInstance().isModLoaded("multi-key-bindings")) return;
        try {
            Class<?> manager = Class.forName("us.kenny.MultiKeyBindingManager");
            Object result = manager.getMethod("getKeyBindings").invoke(null);
            if (!(result instanceof Collection<?> bindings)) return;
            for (Object binding : bindings) {
                String action = String.valueOf(binding.getClass().getMethod("getAction").invoke(binding));
                String actionKey = action.startsWith("multi.") ? action.substring("multi.".length()) : action;
                String modId = ownerIdFromTranslationKey(actionKey);
                if (actionKey.startsWith("toggle.") || !actionKey.startsWith("key.")) modId = "multi-key-bindings";

                String description = actionKey.startsWith("key.")
                        ? Component.translatable(actionKey).getString() : actionKey;
                try {
                    Object translated = binding.getClass().getMethod("getTranslationKey").invoke(binding);
                    if (translated instanceof String translationKey && !translationKey.isBlank()) {
                        description = Component.translatable(translationKey).getString();
                    }
                } catch (ReflectiveOperationException ignored) { }

                String boundName = multiBindingLabel(binding);
                if (boundName == null || boundName.isBlank()) boundName = "Unbound";
                String id = String.valueOf(binding.getClass().getMethod("getId").invoke(binding));
                String identity = modId + "\u0000" + action + "\u0000" + id + "\u0000" + boundName;
                if (seen.add(identity)) entries.add(new KeybindEntry(modId, displayName(modId), description, boundName));
            }
        } catch (ReflectiveOperationException | LinkageError error) {
            System.err.println("[Not Enough Conflicts] Multi Key Bindings integration unavailable: " + error.getMessage());
        }
    }

    /** Resolves a vanilla KeyMapping to its likely owner from the translation namespace. */
    public static String ownerId(KeyMapping mapping) {
        return ownerIdFromTranslationKey(mapping.getName());
    }

    public static String ownerIdFromTranslationKey(String name) {
        if (name == null || !name.startsWith("key.")) return "minecraft";
        String[] parts = name.split("\\.", 3);
        if (parts.length < 3) return "minecraft";
        String namespace = parts[1];
        return namespace.equals("minecraft") || FabricLoader.getInstance().isModLoaded(namespace)
                ? namespace : "minecraft";
    }

    public static String displayName(String modId) {
        if ("minecraft".equals(modId)) return "Minecraft";
        if ("multi-key-bindings".equals(modId)) return "Multi Key Bindings";
        return FabricLoader.getInstance().getModContainer(modId)
                .map(container -> container.getMetadata().getName())
                .orElseGet(() -> prettify(modId));
    }

    /** Mods with currently registered mappings or provider-published actions. */
    public static List<String> registeredModIds() {
        Set<String> ids = new HashSet<>();
        ids.add("minecraft");
        // This project gets an explicit tab even before it exposes its own keybinding.
        ids.add("notenoughconflicts");
        for (KeyMapping mapping : Minecraft.getInstance().options.keyMappings) ids.add(ownerId(mapping));
        // Include MKB-owned toggle actions and its custom bindings, but do not create empty tabs
        // for provider-only inputs that have no native Controls-screen row adapter.
        List<KeybindEntry> multiEntries = new ArrayList<>();
        discoverMultiKeyBindings(multiEntries, new HashSet<>());
        for (KeybindEntry entry : multiEntries) ids.add(entry.modId());
        return ids.stream()
                .sorted(Comparator.comparing(KeybindDiscovery::displayName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public static boolean matchesScreenFilter(KeyMapping mapping) {
        String selected = ControlsTabState.selectedMod();
        if (!"*".equals(selected) && !ownerId(mapping).equals(selected)) return false;
        String query = ControlsTabState.searchQuery();
        if (query.isBlank()) return true;
        String needle = query.toLowerCase(Locale.ROOT);
        String description = Component.translatable(mapping.getName()).getString();
        String binding = bindingLabel(mapping);
        return mapping.getName().toLowerCase(Locale.ROOT).contains(needle)
                || description.toLowerCase(Locale.ROOT).contains(needle)
                || (binding != null && binding.toLowerCase(Locale.ROOT).contains(needle));
    }

    /** Includes optional Multi Key Bindings modifier chords when that mod is present. */
    public static String bindingLabel(KeyMapping mapping) {
        if (mapping.isUnbound()) return "Unbound";
        String base = normalizeBinding(KeyMappingHelper.getBoundKeyOf(mapping).getName());
        if (!FabricLoader.getInstance().isModLoaded("multi-key-bindings")) return base;
        try {
            Class<?> manager = Class.forName("us.kenny.ModifierManager");
            Object modifiers = manager.getMethod("getModifiers", String.class).invoke(null, mapping.getName());
            if (modifiers instanceof Collection<?> values && !values.isEmpty()) {
                List<String> parts = new ArrayList<>();
                for (Object modifier : values) {
                    Object name = modifier.getClass().getMethod("getName").invoke(modifier);
                    parts.add(normalizeBinding(String.valueOf(name)));
                }
                parts.add(base);
                return String.join("+", parts);
            }
        } catch (ReflectiveOperationException | LinkageError ignored) { }
        return base;
    }

    public static String multiBindingLabel(Object binding) {
        try {
            Object key = binding.getClass().getMethod("getKey").invoke(binding);
            String base = normalizeBinding(String.valueOf(key.getClass().getMethod("getName").invoke(key)));
            String id = String.valueOf(binding.getClass().getMethod("getId").invoke(binding));
            if (!FabricLoader.getInstance().isModLoaded("multi-key-bindings")) return base;
            Class<?> manager = Class.forName("us.kenny.ModifierManager");
            Object modifiers = manager.getMethod("getModifiers", String.class).invoke(null, id);
            if (modifiers instanceof Collection<?> values && !values.isEmpty()) {
                List<String> parts = new ArrayList<>();
                for (Object modifier : values) {
                    Object name = modifier.getClass().getMethod("getName").invoke(modifier);
                    parts.add(normalizeBinding(String.valueOf(name)));
                }
                parts.add(base);
                return String.join("+", parts);
            }
            return base;
        } catch (ReflectiveOperationException | LinkageError error) {
            return "Unbound";
        }
    }

    public static String normalizeBinding(String raw) {
        if (raw == null) return "Unbound";
        String value = raw.toLowerCase(Locale.ROOT);
        if (value.equals("key.keyboard.unknown") || value.equals("unknown")) return "Unbound";
        if (value.startsWith("key.keyboard.")) return value.substring("key.keyboard.".length()).replace('.', '_').toUpperCase(Locale.ROOT);
        if (value.startsWith("key.mouse.")) {
            String mouse = value.substring("key.mouse.".length());
            return switch (mouse) {
                case "left" -> "MOUSE_BUTTON_1";
                case "right" -> "MOUSE_BUTTON_2";
                case "middle" -> "MOUSE_BUTTON_3";
                default -> "MOUSE_" + mouse.toUpperCase(Locale.ROOT);
            };
        }
        if (value.startsWith("key.")) return value.substring(value.lastIndexOf('.') + 1).toUpperCase(Locale.ROOT);
        return value.toUpperCase(Locale.ROOT);
    }

    private static String prettify(String id) {
        if (id.equals("minecraft")) return "Minecraft";
        String value = id.replace('_', ' ').replace('-', ' ');
        return value.isEmpty() ? "Unknown" : Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    public static String canonicalizeBinding(String value) {
        return value.toUpperCase(Locale.ROOT).replace("LEFT_CONTROL", "CTRL").replace("RIGHT_CONTROL", "CTRL")
                .replace("LEFT_SHIFT", "SHIFT").replace("RIGHT_SHIFT", "SHIFT")
                .replace("LEFT_ALT", "ALT").replace("RIGHT_ALT", "ALT")
                .replace(" ", "");
    }

    public static List<KeybindEntry> search(List<KeybindEntry> entries, String query, boolean contains) {
        if (query == null || query.isBlank()) return List.of();
        String needle = canonicalizeBinding(query);
        return entries.stream().filter(entry -> {
            String binding = canonicalizeBinding(entry.binding());
            if (contains) return binding.contains(needle);
            return binding.equals(needle);
        }).toList();
    }
}
