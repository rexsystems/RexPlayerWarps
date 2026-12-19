package me.rexsystems.rexPlayerWarps.logic;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers until when each player has to wait. Thread safe.
 */
public final class CooldownBook {

    private final Map<UUID, Long> until = new ConcurrentHashMap<>();

    public long remaining(UUID playerId, long now) {
        Long end = until.get(playerId);
        if (end == null) {
            return 0L;
        }
        long left = end - now;
        if (left <= 0) {
            until.remove(playerId, end);
            return 0L;
        }
        return left;
    }

    public void start(UUID playerId, long now, long millis) {
        if (millis <= 0) {
            return;
        }
        until.put(playerId, now + millis);
    }

    public void clear(UUID playerId) {
        until.remove(playerId);
    }

    public void clearAll() {
        until.clear();
    }
}
