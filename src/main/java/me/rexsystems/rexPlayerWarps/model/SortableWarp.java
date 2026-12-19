package me.rexsystems.rexPlayerWarps.model;

public record SortableWarp(
        long id,
        String name,
        String ownerName,
        String category,
        long priceCents,
        double rating,
        int visits,
        int favorites,
        long createdAt,
        boolean promoted,
        boolean serverWarp
) {

    public SortableWarp(long id, String name, String ownerName, String category, long priceCents, double rating,
                        int visits, int favorites, long createdAt) {
        this(id, name, ownerName, category, priceCents, rating, visits, favorites, createdAt, false, false);
    }
}
