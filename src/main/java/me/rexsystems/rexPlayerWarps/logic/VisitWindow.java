package me.rexsystems.rexPlayerWarps.logic;

/**
 * Decides whether a finished teleport adds one to a warp's visit count.
 * Repeat visits by the same player inside the window do not count, so a warp cannot be farmed
 * to the top of the visits sort by one player teleporting over and over.
 */
public final class VisitWindow {

    private VisitWindow() {
    }

    public static boolean counts(Long lastVisit, long now, long windowMillis, boolean owner, boolean countOwner) {
        if (owner && !countOwner) {
            return false;
        }
        if (windowMillis <= 0 || lastVisit == null || lastVisit <= 0) {
            return true;
        }
        return now - lastVisit >= windowMillis;
    }
}
