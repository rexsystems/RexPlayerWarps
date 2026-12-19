package me.rexsystems.rexPlayerWarps.logic;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PromotionsTest {

    private static final long HOUR = 3_600_000L;

    @Test
    void readsTiersInWrittenOrderAndSkipsBrokenOnes() {
        Map<String, Object> raw = new LinkedHashMap<>();
        raw.put("6h", 2500);
        raw.put("1h", "500.5");
        raw.put("forever", 10);
        raw.put("2h", "lots");
        raw.put("3h", -1);
        Map<String, Promotions.Tier> tiers = Promotions.tiers(raw);
        assertEquals(List.of("6h", "1h"), List.copyOf(tiers.keySet()));
        assertEquals(250_000L, tiers.get("6h").priceCents());
        assertEquals(50_050L, tiers.get("1h").priceCents());
        assertEquals(6 * HOUR, tiers.get("6h").millis());
        assertFalse(tiers.containsKey("forever"));
    }

    @Test
    void buyingAgainAddsTimeToTheEnd() {
        long now = 1_000_000L;
        assertEquals(now + HOUR, Promotions.extend(0L, now, HOUR));
        assertEquals(now + 3 * HOUR, Promotions.extend(now + 2 * HOUR, now, HOUR));
        assertEquals(now + HOUR, Promotions.extend(now - 5 * HOUR, now, HOUR));
    }

    @Test
    void fullSlotsBlockNewPromotionsButNotExtensions() {
        long now = 1_000_000L;
        assertEquals(Promotions.Verdict.NO_SLOT, Promotions.check(0L, now, HOUR, 3, 3, 0));
        assertEquals(Promotions.Verdict.OK, Promotions.check(now + HOUR, now, HOUR, 3, 3, 0));
        assertEquals(Promotions.Verdict.OK, Promotions.check(0L, now, HOUR, 50, 0, 0));
    }

    @Test
    void capOnTotalTimeAhead() {
        long now = 1_000_000L;
        assertEquals(Promotions.Verdict.TOO_LONG, Promotions.check(now + 6 * HOUR, now, 2 * HOUR, 0, 0, 7 * HOUR));
        assertEquals(Promotions.Verdict.OK, Promotions.check(now + 5 * HOUR, now, 2 * HOUR, 0, 0, 7 * HOUR));
    }

    @Test
    void countsRunningPromotionsAndFindsTheNextFreeSlot() {
        long now = 1_000L;
        List<Long> untils = List.of(500L, 5_000L, 2_000L, 0L);
        assertEquals(2, Promotions.active(untils, now));
        assertEquals(2_000L, Promotions.nextFree(untils, now));
        assertEquals(0L, Promotions.nextFree(List.of(10L), now));
    }
}
