package me.rexsystems.rexPlayerWarps.logic;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CooldownBookTest {

    @Test
    void countsDownAndEnds() {
        CooldownBook book = new CooldownBook();
        UUID player = UUID.randomUUID();
        assertEquals(0L, book.remaining(player, 0L));
        book.start(player, 1_000L, 5_000L);
        assertEquals(4_000L, book.remaining(player, 2_000L));
        assertEquals(0L, book.remaining(player, 6_000L));
        assertEquals(0L, book.remaining(player, 2_000L));
    }

    @Test
    void zeroLengthDoesNothingAndClearWorks() {
        CooldownBook book = new CooldownBook();
        UUID player = UUID.randomUUID();
        book.start(player, 0L, 0L);
        assertEquals(0L, book.remaining(player, 0L));
        book.start(player, 0L, 10_000L);
        book.clear(player);
        assertEquals(0L, book.remaining(player, 1L));
    }
}
