package me.rexsystems.rexPlayerWarps.service;

import me.rexsystems.rexPlayerWarps.RexPlayerWarps;
import me.rexsystems.rexPlayerWarps.logic.Durations;
import me.rexsystems.rexPlayerWarps.logic.Inactivity;
import me.rexsystems.rexPlayerWarps.model.WarpRecord;
import me.rexsystems.rexPlayerWarps.model.WarpReport;
import me.rexsystems.rexPlayerWarps.util.SchedulerUtils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Staff tools. Every method here works from the console too.
 */
public final class WarpAdmin {

    private static final int REPORTS_PER_PAGE = 8;

    private final RexPlayerWarps plugin;

    public WarpAdmin(RexPlayerWarps plugin) {
        this.plugin = plugin;
    }

    public void lock(CommandSender sender, String name, String reason) {
        WarpRecord warp = find(sender, name);
        if (warp == null) {
            return;
        }
        String text = reason == null || reason.isBlank() ? plugin.settings().text("messages.lock-default-reason") : reason.trim();
        if (text.isBlank()) {
            text = "Locked by staff";
        }
        if (text.length() > plugin.settings().lockReasonLength()) {
            text = text.substring(0, plugin.settings().lockReasonLength());
        }
        String finalText = text;
        WarpRecord locked = warp.toBuilder().lockedReason(finalText).build();
        save(sender, locked, () -> {
            plugin.texts().send(sender, "locked", Map.of("warp", warp.name(), "reason", finalText));
            notifyOwner(warp, "owner-locked", Map.of("warp", warp.name(), "reason", finalText));
        });
    }

    public void unlock(CommandSender sender, String name) {
        WarpRecord warp = find(sender, name);
        if (warp == null) {
            return;
        }
        if (!warp.locked()) {
            plugin.texts().send(sender, "not-locked", Map.of("warp", warp.name()));
            return;
        }
        save(sender, warp.toBuilder().lockedReason("").build(), () -> {
            plugin.texts().send(sender, "unlocked", Map.of("warp", warp.name()));
            notifyOwner(warp, "owner-unlocked", Map.of("warp", warp.name()));
        });
    }

    public void reports(CommandSender sender, int page) {
        if (!ready(sender)) {
            return;
        }
        List<WarpReport> all = plugin.cache().reports();
        if (all.isEmpty()) {
            plugin.texts().send(sender, "reports-empty");
            return;
        }
        int pages = Math.max(1, (all.size() + REPORTS_PER_PAGE - 1) / REPORTS_PER_PAGE);
        int current = Math.max(1, Math.min(page, pages));
        plugin.texts().send(sender, "reports-header", Map.of(
                "count", Integer.toString(all.size()),
                "page", Integer.toString(current),
                "pages", Integer.toString(pages)
        ));
        long now = System.currentTimeMillis();
        int from = (current - 1) * REPORTS_PER_PAGE;
        for (WarpReport report : all.subList(from, Math.min(all.size(), from + REPORTS_PER_PAGE))) {
            WarpRecord warp = plugin.cache().byId(report.warpId());
            plugin.texts().send(sender, "reports-line", Map.of(
                    "id", Long.toString(report.id()),
                    "warp", warp == null ? "?" : warp.name(),
                    "owner", warp == null ? "?" : warp.ownerName(),
                    "player", report.reporterName(),
                    "reason", report.reason(),
                    "ago", Durations.format(now - report.createdAt())
            ));
        }
    }

    public void dismiss(CommandSender sender, String rawId) {
        if (!ready(sender)) {
            return;
        }
        long id;
        try {
            id = Long.parseLong(rawId == null ? "" : rawId.trim().replace("#", ""));
        } catch (NumberFormatException failure) {
            plugin.texts().send(sender, "report-id-invalid");
            return;
        }
        long reportId = id;
        SchedulerUtils.runAsync(plugin, () -> {
            try {
                boolean removed = plugin.storage().deleteReport(reportId);
                plugin.cache().removeReport(reportId);
                SchedulerUtils.runFor(plugin, sender, () -> plugin.texts().send(sender, removed ? "report-dismissed" : "report-missing",
                        Map.of("id", Long.toString(reportId))));
            } catch (Exception failure) {
                plugin.getLogger().warning("Could not remove a report: " + failure.getMessage());
            }
        });
    }

    public void clearReports(CommandSender sender, String name) {
        WarpRecord warp = find(sender, name);
        if (warp == null) {
            return;
        }
        SchedulerUtils.runAsync(plugin, () -> {
            try {
                int removed = plugin.storage().deleteReportsFor(warp.id());
                plugin.cache().removeReportsFor(warp.id());
                SchedulerUtils.runFor(plugin, sender, () -> plugin.texts().send(sender, "reports-cleared",
                        Map.of("warp", warp.name(), "count", Integer.toString(removed))));
            } catch (Exception failure) {
                plugin.getLogger().warning("Could not clear reports: " + failure.getMessage());
            }
        });
    }

    public void info(CommandSender sender, String name) {
        WarpRecord warp = find(sender, name);
        if (warp == null) {
            return;
        }
        long now = System.currentTimeMillis();
        Map<String, String> map = new HashMap<>(plugin.actions().moneyMap(warp));
        map.put("location", String.format(Locale.US, "%s %.1f %.1f %.1f", warp.world(), warp.x(), warp.y(), warp.z()));
        map.put("created", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(warp.createdAt())));
        int ratings = plugin.cache().ratingCount(warp.id());
        map.put("rating", ratings == 0 ? plugin.settings().text("messages.rating-empty")
                : String.format(Locale.US, "%.1f (%d)", plugin.cache().rating(warp.id()), ratings));
        map.put("favorites", Integer.toString(plugin.cache().favoriteCount(warp.id())));
        map.put("reports", Integer.toString(plugin.cache().reportCount(warp.id())));
        map.put("promoted", warp.promoted(now) ? Durations.format(warp.promotedUntil() - now) : "-");
        map.put("locked", warp.locked() ? warp.lockedReason() : "-");
        map.put("type", warp.serverWarp() ? "server" : "player");
        for (String line : plugin.settings().textList("messages.info")) {
            me.rexsystems.rexPlayerWarps.util.MessageService.send(sender, line, plugin.texts().placeholders(sender, map));
        }
    }

    /**
     * Deletes warps whose owner has not joined for the given days. Warps with money in the bank,
     * running promotions and server warps are kept. Runs only when confirm is true.
     */
    public void purge(CommandSender sender, String rawDays, boolean confirm) {
        if (!ready(sender)) {
            return;
        }
        int days;
        try {
            days = Integer.parseInt(rawDays == null ? "" : rawDays.trim());
        } catch (NumberFormatException failure) {
            plugin.texts().send(sender, "purge-usage");
            return;
        }
        if (days < 1) {
            plugin.texts().send(sender, "purge-usage");
            return;
        }
        long now = System.currentTimeMillis();
        List<WarpRecord> targets = new ArrayList<>();
        int kept = 0;
        for (WarpRecord warp : plugin.cache().all()) {
            if (warp.serverWarp()) {
                continue;
            }
            OfflinePlayer owner = Bukkit.getOfflinePlayer(warp.ownerId());
            if (owner.isOnline()) {
                continue;
            }
            if (!Inactivity.inactive(owner.getLastSeen(), now, days)) {
                continue;
            }
            if (warp.balanceCents() > 0 || warp.promoted(now)) {
                kept++;
                continue;
            }
            targets.add(warp);
        }
        Map<String, String> map = Map.of(
                "count", Integer.toString(targets.size()),
                "days", Integer.toString(days),
                "kept", Integer.toString(kept)
        );
        if (!confirm) {
            plugin.texts().send(sender, "purge-preview", map);
            return;
        }
        SchedulerUtils.runAsync(plugin, () -> {
            int removed = 0;
            for (WarpRecord warp : targets) {
                try {
                    plugin.storage().delete(warp.id());
                    plugin.cache().remove(warp.id());
                    removed++;
                } catch (Exception failure) {
                    plugin.getLogger().warning("Could not purge " + warp.name() + ": " + failure.getMessage());
                }
            }
            int done = removed;
            plugin.getLogger().info("Purged " + done + " inactive warp(s) older than " + days + " day(s).");
            SchedulerUtils.runFor(plugin, sender, () -> plugin.texts().send(sender, "purged", Map.of(
                    "count", Integer.toString(done),
                    "days", Integer.toString(days),
                    "kept", map.get("kept")
            )));
        });
    }

    private void save(CommandSender sender, WarpRecord warp, Runnable done) {
        SchedulerUtils.runAsync(plugin, () -> {
            try {
                plugin.storage().update(warp);
                plugin.cache().replaceRecord(warp);
                SchedulerUtils.runFor(plugin, sender, done);
            } catch (Exception failure) {
                plugin.getLogger().warning("Could not update a warp: " + failure.getMessage());
            }
        });
    }

    private void notifyOwner(WarpRecord warp, String key, Map<String, String> map) {
        if (warp.serverWarp()) {
            return;
        }
        org.bukkit.entity.Player owner = Bukkit.getPlayer(warp.ownerId());
        if (owner != null) {
            SchedulerUtils.runForPlayer(plugin, owner, () -> plugin.texts().send(owner, key, map));
        }
    }

    private WarpRecord find(CommandSender sender, String name) {
        if (!ready(sender)) {
            return null;
        }
        WarpRecord warp = plugin.cache().byName(name);
        if (warp == null) {
            plugin.texts().send(sender, "not-found", Map.of("warp", name == null ? "" : name));
        }
        return warp;
    }

    private boolean ready(CommandSender sender) {
        if (plugin.storage().open() && plugin.cache().ready()) {
            return true;
        }
        plugin.texts().send(sender, "storage-starting");
        return false;
    }
}
