package com.darkvenice.notenoughconflicts.discovery;

import java.util.Collection;

/** Optional integration point for mods that own custom key input outside vanilla KeyMapping. */
@FunctionalInterface
public interface KeybindProvider {
    Collection<KeybindEntry> getKeybinds();
}
