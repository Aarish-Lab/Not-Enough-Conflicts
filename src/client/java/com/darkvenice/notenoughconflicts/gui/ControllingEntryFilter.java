package com.darkvenice.notenoughconflicts.gui;

import com.darkvenice.notenoughconflicts.discovery.KeybindDiscovery;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Reflection-only bridge for Controlling and Multi Key Bindings; no hard dependency is added. */
public final class ControllingEntryFilter {
    private ControllingEntryFilter() {}

    public static List<?> filter(Object controllingList) {
        List<?> original = null;
        try {
            Object value = controllingList.getClass().getMethod("getAllEntries").invoke(controllingList);
            if (!(value instanceof List<?> entries)) return List.of();
            original = entries;
            return filterEntries(entries);
        } catch (ReflectiveOperationException | RuntimeException error) {
            System.err.println("[Not Enough Conflicts] Controlling entry filter skipped safely: " + error.getMessage());
            return original == null ? List.of() : original;
        }
    }

    /** Filters existing entry objects, retaining category headers only when a matching row follows. */
    public static List<?> filterEntries(List<?> entries) {
        String selected = ControlsTabState.selectedMod();
        String query = ControlsTabState.searchQuery().toLowerCase(Locale.ROOT).trim();
        if ("*".equals(selected) && query.isEmpty()) return entries;

        List<Object> filtered = new ArrayList<>();
        List<Object> pendingHeaders = new ArrayList<>();
        for (Object entry : entries) {
            KeyMapping mapping = findMapping(entry);
            if (mapping != null) {
                if (matchesMapping(mapping, selected, query)) {
                    filtered.addAll(pendingHeaders);
                    pendingHeaders.clear();
                    filtered.add(entry);
                }
                continue;
            }

            String multiAction = findMultiKeyAction(entry);
            if (multiAction != null) {
                if (matchesMultiKeyAction(entry, multiAction, selected, query)) {
                    filtered.addAll(pendingHeaders);
                    pendingHeaders.clear();
                    filtered.add(entry);
                }
                continue;
            }

            if (isCategoryEntry(entry)) pendingHeaders.add(entry);
        }
        return filtered;
    }

    private static boolean matchesMapping(KeyMapping mapping, String selected, String query) {
        String modId = KeybindDiscovery.ownerId(mapping);
        if (!"*".equals(selected) && !modId.equals(selected)) return false;
        if (query.isEmpty()) return true;
        String keyName = mapping.getName();
        String description = Component.translatable(keyName).getString();
        String binding = KeybindDiscovery.bindingLabel(mapping);
        return contains(keyName, query) || contains(description, query) || contains(binding, query);
    }

    private static boolean matchesMultiKeyAction(Object entry, String action, String selected, String query) {
        String actionKey = action.startsWith("multi.") ? action.substring("multi.".length()) : action;
        String owner = actionKey.startsWith("toggle.") || !actionKey.startsWith("key.")
                ? "multi-key-bindings" : KeybindDiscovery.ownerIdFromTranslationKey(actionKey);
        if (!"*".equals(selected) && !owner.equals(selected)) return false;
        if (query.isEmpty()) return true;
        String description = actionKey.startsWith("key.")
                ? Component.translatable(actionKey).getString() : actionKey;
        String binding = "";
        try {
            Object multi = entry.getClass().getMethod("getMultiKeyBinding").invoke(entry);
            binding = KeybindDiscovery.multiBindingLabel(multi);
        } catch (ReflectiveOperationException ignored) { }
        return contains(action, query) || contains(description, query) || contains(binding, query);
    }

    private static KeyMapping findMapping(Object entry) {
        for (Class<?> type = entry.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!KeyMapping.class.isAssignableFrom(field.getType())) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(entry);
                    if (value instanceof KeyMapping mapping) return mapping;
                } catch (ReflectiveOperationException | RuntimeException ignored) { }
            }
        }
        return null;
    }

    private static String findMultiKeyAction(Object entry) {
        try {
            Object multi = entry.getClass().getMethod("getMultiKeyBinding").invoke(entry);
            Object action = multi.getClass().getMethod("getAction").invoke(multi);
            return action instanceof String value ? value : null;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static boolean isCategoryEntry(Object entry) {
        try {
            entry.getClass().getMethod("category");
            return true;
        } catch (NoSuchMethodException ignored) {
            return entry.getClass().getSimpleName().contains("CategoryEntry");
        }
    }

    private static boolean contains(String value, String query) {
        return value != null && KeybindDiscovery.canonicalizeBinding(value)
                .contains(KeybindDiscovery.canonicalizeBinding(query));
    }

    public static boolean hasKeyRow(Object entry) {
        return findMapping(entry) != null || findMultiKeyAction(entry) != null;
    }
}
