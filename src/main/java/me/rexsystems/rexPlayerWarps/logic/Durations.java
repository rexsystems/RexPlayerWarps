package me.rexsystems.rexPlayerWarps.logic;

import java.util.Locale;

/**
 * Reads durations such as 30m, 6h, 2d or 1d12h, and prints the time that is left in the same style.
 */
public final class Durations {

    private Durations() {
    }

    /**
     * @return milliseconds, or -1 when the text is not a duration
     */
    public static long parse(String raw) {
        if (raw == null) {
            return -1L;
        }
        String text = raw.trim().toLowerCase(Locale.ROOT);
        if (text.isEmpty()) {
            return -1L;
        }
        long total = 0L;
        long number = -1L;
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (Character.isDigit(character)) {
                long digit = character - '0';
                number = number < 0 ? digit : number * 10 + digit;
                if (number > 1_000_000L) {
                    return -1L;
                }
                continue;
            }
            if (number < 0) {
                return -1L;
            }
            long unit = switch (character) {
                case 's' -> 1_000L;
                case 'm' -> 60_000L;
                case 'h' -> 3_600_000L;
                case 'd' -> 86_400_000L;
                case 'w' -> 604_800_000L;
                default -> -1L;
            };
            if (unit < 0) {
                return -1L;
            }
            total += number * unit;
            number = -1L;
        }
        if (number >= 0) {
            // A bare number is minutes.
            total += number * 60_000L;
        }
        return total <= 0 ? -1L : total;
    }

    public static String format(long millis) {
        long seconds = Math.max(0L, (millis + 999L) / 1000L);
        long days = seconds / 86_400L;
        long hours = (seconds % 86_400L) / 3_600L;
        long minutes = (seconds % 3_600L) / 60L;
        long secs = seconds % 60L;
        StringBuilder builder = new StringBuilder();
        if (days > 0) {
            builder.append(days).append("d ");
        }
        if (hours > 0) {
            builder.append(hours).append("h ");
        }
        if (minutes > 0 && days == 0) {
            builder.append(minutes).append("m ");
        }
        if (days == 0 && hours == 0 && (secs > 0 || builder.length() == 0)) {
            builder.append(secs).append("s ");
        }
        return builder.toString().trim();
    }
}
