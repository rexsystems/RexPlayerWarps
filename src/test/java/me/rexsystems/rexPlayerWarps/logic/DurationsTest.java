package me.rexsystems.rexPlayerWarps.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DurationsTest {

    @Test
    void readsUnitsAndCombinations() {
        assertEquals(3_600_000L, Durations.parse("1h"));
        assertEquals(86_400_000L + 43_200_000L, Durations.parse("1d12h"));
        assertEquals(30 * 60_000L, Durations.parse("30m"));
        assertEquals(7 * 86_400_000L, Durations.parse("1W"));
        assertEquals(15 * 60_000L, Durations.parse("15"));
    }

    @Test
    void rejectsJunk() {
        assertEquals(-1L, Durations.parse(""));
        assertEquals(-1L, Durations.parse(null));
        assertEquals(-1L, Durations.parse("h"));
        assertEquals(-1L, Durations.parse("5x"));
        assertEquals(-1L, Durations.parse("0h"));
    }

    @Test
    void formatsWhatIsLeft() {
        assertEquals("1h 30m", Durations.format(90 * 60_000L));
        assertEquals("2d 3h", Durations.format(2 * 86_400_000L + 3 * 3_600_000L + 59_000L));
        assertEquals("45s", Durations.format(45_000L));
        assertEquals("0s", Durations.format(0L));
        assertEquals("1s", Durations.format(1L));
    }
}
