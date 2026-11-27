package com.darkvenice.notenoughconflicts.discovery;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Other client mods may register a provider during client initialization. */
public final class KeybindProviders {
    private static final List<KeybindProvider> PROVIDERS = new CopyOnWriteArrayList<>();
    private KeybindProviders() {}

    public static void register(KeybindProvider provider) {
        if (provider != null && !PROVIDERS.contains(provider)) PROVIDERS.add(provider);
    }

    public static void unregister(KeybindProvider provider) { PROVIDERS.remove(provider); }
    static List<KeybindProvider> all() { return List.copyOf(PROVIDERS); }
}
