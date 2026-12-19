package me.rexsystems.rexPlayerWarps.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.rexsystems.rexPlayerWarps.RexPlayerWarps;
import me.rexsystems.rexPlayerWarps.logic.TopList;
import me.rexsystems.rexPlayerWarps.logic.WarpLimits;
import me.rexsystems.rexPlayerWarps.model.SortableWarp;
import me.rexsystems.rexPlayerWarps.model.WarpAccess;
import me.rexsystems.rexPlayerWarps.model.WarpRecord;
import me.rexsystems.rexPlayerWarps.model.WarpSortKey;
import me.rexsystems.rexPlayerWarps.service.WarpActions;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Placeholders, all under %rexplayerwarps_...%:
 * count, limit, bank, total, promoted_count,
 * top_&lt;visits|rating|favorites|newest&gt;_&lt;n&gt;_&lt;name|owner|value&gt;,
 * warp_&lt;name&gt;_&lt;visits|rating|owner|price|favorites|category|promoted&gt;.
 */
public final class WarpPlaceholders extends PlaceholderExpansion {

    private static final long TOP_REFRESH_MILLIS = 30_000L;

    private final RexPlayerWarps plugin;
    private final Map<WarpSortKey, List<SortableWarp>> tops = new EnumMap<>(WarpSortKey.class);
    private long topsBuiltAt;

    public WarpPlaceholders(RexPlayerWarps plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "rexplayerwarps";
    }

    @Override
    public @NotNull String getAuthor() {
        return "RexSystems";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        if (!plugin.cache().ready()) {
            return "";
        }
        String key = params.toLowerCase(Locale.ROOT);
        if (key.equals("total")) {
            return Integer.toString(publicRows(System.currentTimeMillis()).size());
        }
        if (key.equals("promoted_count")) {
            return Integer.toString(plugin.cache().promotedUntils(System.currentTimeMillis()).size());
        }
        if (key.startsWith("top_")) {
            return top(key.substring(4));
        }
        if (key.startsWith("warp_")) {
            return warp(params.substring(5));
        }
        if (player == null) {
            return "";
        }
        if (key.equals("count")) {
            return Integer.toString(plugin.cache().countOwned(player.getUniqueId()));
        }
        if (key.equals("bank")) {
            return plugin.texts().money(plugin.cache().bank(player.getUniqueId()));
        }
        if (key.equals("limit")) {
            Player online = player.getPlayer();
            if (online == null) {
                return "0";
            }
            return Integer.toString(WarpLimits.highest(WarpActions.granted(online)));
        }
        return null;
    }

    private String top(String rest) {
        String[] parts = rest.split("_");
        if (parts.length != 3) {
            return null;
        }
        WarpSortKey sort = switch (parts[0]) {
            case "visits" -> WarpSortKey.VISITS;
            case "rating" -> WarpSortKey.RATING;
            case "favorites" -> WarpSortKey.FAVORITES;
            case "newest" -> WarpSortKey.NEWEST;
            default -> null;
        };
        if (sort == null) {
            return null;
        }
        int position;
        try {
            position = Integer.parseInt(parts[1]);
        } catch (NumberFormatException failure) {
            return null;
        }
        SortableWarp row = TopList.at(ranked(sort), position);
        if (row == null) {
            return plugin.settings().text("messages.top-empty");
        }
        return switch (parts[2]) {
            case "name" -> row.name();
            case "owner" -> row.ownerName();
            case "value" -> switch (sort) {
                case VISITS -> Integer.toString(row.visits());
                case RATING -> String.format(Locale.US, "%.1f", row.rating());
                case FAVORITES -> Integer.toString(row.favorites());
                default -> row.name();
            };
            default -> null;
        };
    }

    private String warp(String rest) {
        int split = rest.lastIndexOf('_');
        if (split <= 0) {
            return null;
        }
        WarpRecord warp = plugin.cache().byName(rest.substring(0, split));
        if (warp == null) {
            return "";
        }
        long now = System.currentTimeMillis();
        return switch (rest.substring(split + 1).toLowerCase(Locale.ROOT)) {
            case "visits" -> Integer.toString(warp.visits());
            case "rating" -> plugin.cache().ratingCount(warp.id()) == 0 ? plugin.settings().text("messages.rating-empty")
                    : String.format(Locale.US, "%.1f", plugin.cache().rating(warp.id()));
            case "owner" -> warp.ownerName();
            case "price" -> plugin.texts().money(warp.priceCents());
            case "favorites" -> Integer.toString(plugin.cache().favoriteCount(warp.id()));
            case "category" -> warp.category();
            case "promoted" -> Boolean.toString(warp.promoted(now));
            default -> null;
        };
    }

    private synchronized List<SortableWarp> ranked(WarpSortKey sort) {
        long now = System.currentTimeMillis();
        if (now - topsBuiltAt > TOP_REFRESH_MILLIS) {
            tops.clear();
            topsBuiltAt = now;
        }
        return tops.computeIfAbsent(sort, ignored -> TopList.rank(publicRows(now), sort));
    }

    /** Only public, unlocked warps go on leaderboards, so a private base never shows up there. */
    private List<SortableWarp> publicRows(long now) {
        List<SortableWarp> rows = new ArrayList<>();
        for (WarpRecord warp : plugin.cache().all()) {
            if (warp.access() != WarpAccess.PUBLIC || warp.locked()) {
                continue;
            }
            rows.add(new SortableWarp(warp.id(), warp.name(), warp.ownerName(), warp.category(), warp.priceCents(),
                    plugin.cache().rating(warp.id()), warp.visits(), plugin.cache().favoriteCount(warp.id()),
                    warp.createdAt(), warp.promoted(now), warp.serverWarp()));
        }
        return rows;
    }
}
