package com.darkvenice.notenoughconflicts.discovery;

public record KeybindEntry(String modId, String modName, String description, String binding) {
    public String conflictKey() { return binding.toLowerCase(java.util.Locale.ROOT); }
}
