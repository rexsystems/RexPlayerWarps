package me.rexsystems.rexPlayerWarps.logic;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Rules for paid promotions. A promotion puts a warp at the top of the menu until it runs out.
 * The server can cap how many warps are promoted at the same time, which keeps the slots worth paying for.
 */
public final class Promotions {

    private Promotions() {
    }

    public record Tier(String id, long millis, long priceCents) {
    }

    public enum Verdict {
        OK,
        NO_SLOT,
        TOO_LONG
    }

    public static Map<String, Tier> tiers(Map<String, ?> raw) {
        Map<String, Tier> out = new LinkedHashMap<>();
        if (raw == null) {
            return out;
        }
        for (Map.Entry<String, ?> entry : raw.entrySet()) {
            String id = entry.getKey() == null ? "" : entry.getKey().trim().toLowerCase(java.util.Locale.ROOT);
            long millis = Durations.parse(id);
            if (millis <= 0) {
                continue;
            }
            double price;
            Object value = entry.getValue();
            if (value instanceof Number number) {
                price = number.doubleValue();
            } else {
                try {
                    price = Double.parseDouble(String.valueOf(value));
                } catch (NumberFormatException ignored) {
                    continue;
                }
            }
            if (price < 0) {
                continue;
            }
            out.put(id, new Tier(id, millis, Cents.from(price)));
        }
        return out;
    }

    public static int active(Collection<Long> untils, long now) {
        int count = 0;
        if (untils == null) {
            return 0;
        }
        for (Long until : untils) {
            if (until != null && until > now) {
                count++;
            }
        }
        return count;
    }

    /**
     * Time when the soonest running promotion ends, or 0 when none is running.
     */
    public static long nextFree(Collection<Long> untils, long now) {
        long best = 0L;
        if (untils == null) {
            return 0L;
        }
        for (Long until : untils) {
            if (until != null && until > now && (best == 0L || until < best)) {
                best = until;
            }
        }
        return best;
    }

    /**
     * @param currentUntil when this warp's promotion ends now, 0 if it has none
     * @param activeOthers running promotions on other warps
     * @param maxSlots     0 or less means no cap
     * @param maxMillis    longest total time one warp may stay promoted from now, 0 or less means no cap
     */
    public static Verdict check(long currentUntil, long now, long addMillis, int activeOthers, int maxSlots, long maxMillis) {
        boolean running = currentUntil > now;
        if (!running && maxSlots > 0 && activeOthers >= maxSlots) {
            return Verdict.NO_SLOT;
        }
        long end = extend(currentUntil, now, addMillis);
        if (maxMillis > 0 && end - now > maxMillis) {
            return Verdict.TOO_LONG;
        }
        return Verdict.OK;
    }

    /**
     * Buying again while a promotion runs adds the time to the end instead of starting over.
     */
    public static long extend(long currentUntil, long now, long addMillis) {
        long start = Math.max(now, currentUntil);
        return start + Math.max(0L, addMillis);
    }
}
