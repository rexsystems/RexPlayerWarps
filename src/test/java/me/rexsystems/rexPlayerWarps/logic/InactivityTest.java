package me.rexsystems.rexPlayerWarps.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InactivityTest {

    private static final long DAY = 86_400_000L;

    @Test
    void goneLongerThanTheLimitIsInactive() {
        long now = 100 * DAY;
        assertTrue(Inactivity.inactive(now - 31 * DAY, now, 30));
        assertFalse(Inactivity.inactive(now - 29 * DAY, now, 30));
    }

    @Test
    void missingRecordsAndZeroDaysAreKept() {
        assertFalse(Inactivity.inactive(0L, 100 * DAY, 30));
        assertFalse(Inactivity.inactive(1L, 100 * DAY, 0));
    }
}
