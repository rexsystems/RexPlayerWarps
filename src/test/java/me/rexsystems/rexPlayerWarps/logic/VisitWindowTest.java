package me.rexsystems.rexPlayerWarps.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisitWindowTest {

    private static final long HOUR = 3_600_000L;

    @Test
    void firstVisitCounts() {
        assertTrue(VisitWindow.counts(null, 10L, HOUR, false, false));
    }

    @Test
    void repeatInsideWindowDoesNotCount() {
        assertFalse(VisitWindow.counts(1_000L, 1_000L + HOUR - 1, HOUR, false, false));
        assertTrue(VisitWindow.counts(1_000L, 1_000L + HOUR, HOUR, false, false));
    }

    @Test
    void zeroWindowCountsEveryVisit() {
        assertTrue(VisitWindow.counts(1_000L, 1_001L, 0L, false, false));
    }

    @Test
    void ownerVisitsFollowTheSetting() {
        assertFalse(VisitWindow.counts(null, 10L, HOUR, true, false));
        assertTrue(VisitWindow.counts(null, 10L, HOUR, true, true));
    }
}
