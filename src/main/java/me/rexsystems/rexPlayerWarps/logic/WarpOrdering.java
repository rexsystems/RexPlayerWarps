package me.rexsystems.rexPlayerWarps.logic;

import me.rexsystems.rexPlayerWarps.model.SortableWarp;
import me.rexsystems.rexPlayerWarps.model.WarpSortKey;

import java.util.Comparator;

public final class WarpOrdering {

    private WarpOrdering() {
    }

    public static Comparator<SortableWarp> comparator(WarpSortKey key) {
        WarpSortKey selected = key == null ? WarpSortKey.NAME : key;
        Comparator<SortableWarp> primary = switch (selected) {
            case NAME -> Comparator.comparing(SortableWarp::name, String.CASE_INSENSITIVE_ORDER);
            case OWNER -> Comparator.comparing(SortableWarp::ownerName, String.CASE_INSENSITIVE_ORDER);
            case RATING -> Comparator.comparingDouble(SortableWarp::rating).reversed();
            case VISITS -> Comparator.comparingInt(SortableWarp::visits).reversed();
            case NEWEST -> Comparator.comparingLong(SortableWarp::createdAt).reversed();
            case OLDEST -> Comparator.comparingLong(SortableWarp::createdAt);
            case PRICE -> Comparator.comparingLong(SortableWarp::priceCents);
            case FAVORITES -> Comparator.comparingInt(SortableWarp::favorites).reversed();
            case CATEGORY -> Comparator.comparing(SortableWarp::category, String.CASE_INSENSITIVE_ORDER);
        };
        return primary.thenComparing(SortableWarp::name, String.CASE_INSENSITIVE_ORDER).thenComparingLong(SortableWarp::id);
    }

    /**
     * Puts promoted warps first, then server warps, then the rest, each group in the chosen order.
     */
    public static Comparator<SortableWarp> comparator(WarpSortKey key, boolean pinPromoted, boolean pinServer) {
        Comparator<SortableWarp> base = comparator(key);
        if (!pinPromoted && !pinServer) {
            return base;
        }
        Comparator<SortableWarp> groups = Comparator.comparingInt(row -> group(row, pinPromoted, pinServer));
        return groups.thenComparing(base);
    }

    private static int group(SortableWarp row, boolean pinPromoted, boolean pinServer) {
        if (pinPromoted && row.promoted()) {
            return 0;
        }
        if (pinServer && row.serverWarp()) {
            return 1;
        }
        return 2;
    }
}
