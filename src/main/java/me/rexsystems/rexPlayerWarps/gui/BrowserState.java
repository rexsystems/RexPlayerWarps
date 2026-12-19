package me.rexsystems.rexPlayerWarps.gui;

public final class BrowserState {

    /** What the next chat line from this player answers. */
    public enum Prompt {
        NONE,
        SEARCH,
        DESCRIPTION,
        PRICE,
        RENAME
    }

    int page;
    int managePage;
    int sortIndex;
    int categoryIndex;
    String search = "";
    boolean recent;
    boolean favoritesOnly;
    boolean typing;
    Prompt prompt = Prompt.NONE;
    long promptWarp;
}
