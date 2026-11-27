package com.darkvenice.notenoughconflicts.gui;

/** Shared state for the native Controls screen tab strip and the KeyBindsList filter. */
public final class ControlsTabState {
    private static String selectedMod = "*";
    private static String searchQuery = "";
    private static int page;

    private ControlsTabState() {}

    public static String selectedMod() { return selectedMod; }
    public static String searchQuery() { return searchQuery; }
    public static int page() { return page; }

    public static void select(String modId) { selectedMod = modId == null ? "*" : modId; }
    public static void setSearchQuery(String query) { searchQuery = query == null ? "" : query.trim(); }
    public static void setPage(int value) { page = Math.max(0, value); }
}
