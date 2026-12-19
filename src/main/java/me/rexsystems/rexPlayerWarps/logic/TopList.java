package me.rexsystems.rexPlayerWarps.logic;

import me.rexsystems.rexPlayerWarps.model.SortableWarp;
import me.rexsystems.rexPlayerWarps.model.WarpSortKey;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Ranked warps for leaderboards, for example a hologram that shows the five most visited warps.
 */
public final class TopList {

    private TopList() {
    }

    public static List<SortableWarp> rank(Collection<SortableWarp> rows, WarpSortKey key) {
        List<SortableWarp> sorted = new ArrayList<>(rows == null ? List.of() : rows);
        sorted.sort(WarpOrdering.comparator(key));
        return sorted;
    }

    /**
     * @param position 1 is the first place
     * @return null when there is no warp at that place
     */
    public static SortableWarp at(List<SortableWarp> ranked, int position) {
        if (ranked == null || position < 1 || position > ranked.size()) {
            return null;
        }
        return ranked.get(position - 1);
    }
}
