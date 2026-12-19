package me.rexsystems.rexPlayerWarps.logic;

/**
 * Used by the purge command to find warps whose owner stopped playing.
 */
public final class Inactivity {

    private Inactivity() {
    }

    /**
     * @param lastSeen 0 when the server has no record of the player. Those are kept, because a missing
     *                 record says nothing about how long the player has been away.
     */
    public static boolean inactive(long lastSeen, long now, int days) {
        if (days <= 0) {
            return false;
        }
        if (lastSeen <= 0) {
            return false;
        }
        return now - lastSeen >= days * 86_400_000L;
    }
}
