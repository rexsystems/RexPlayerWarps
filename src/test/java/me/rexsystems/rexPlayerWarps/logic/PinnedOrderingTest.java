package me.rexsystems.rexPlayerWarps.logic;

import me.rexsystems.rexPlayerWarps.model.SortableWarp;
import me.rexsystems.rexPlayerWarps.model.WarpSortKey;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PinnedOrderingTest {

    @Test
    void promotedThenServerThenTheRest() {
        List<SortableWarp> rows = new ArrayList<>();
        rows.add(row(1, "Alpha", 50, false, false));
        rows.add(row(2, "Spawn", 5, false, true));
        rows.add(row(3, "Shop", 1, true, false));
        rows.add(row(4, "Beta", 90, false, false));
        rows.sort(WarpOrdering.comparator(WarpSortKey.VISITS, true, true));
        assertEquals(List.of("Shop", "Spawn", "Beta", "Alpha"), rows.stream().map(SortableWarp::name).toList());
    }

    @Test
    void pinsCanBeTurnedOff() {
        List<SortableWarp> rows = new ArrayList<>();
        rows.add(row(1, "Alpha", 50, false, false));
        rows.add(row(3, "Shop", 1, true, false));
        rows.sort(WarpOrdering.comparator(WarpSortKey.VISITS, false, false));
        assertEquals("Alpha", rows.get(0).name());
    }

    @Test
    void topListPicksPlaces() {
        List<SortableWarp> rows = List.of(row(1, "A", 3, false, false), row(2, "B", 9, false, false));
        List<SortableWarp> ranked = TopList.rank(rows, WarpSortKey.VISITS);
        assertEquals("B", TopList.at(ranked, 1).name());
        assertEquals("A", TopList.at(ranked, 2).name());
        assertEquals(null, TopList.at(ranked, 3));
        assertEquals(null, TopList.at(ranked, 0));
    }

    private static SortableWarp row(long id, String name, int visits, boolean promoted, boolean server) {
        return new SortableWarp(id, name, "owner", "general", 0L, 0.0, visits, 0, id, promoted, server);
    }
}
