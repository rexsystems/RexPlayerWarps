package me.rexsystems.rexPlayerWarps.service;

import me.rexsystems.rexPlayerWarps.RexPlayerWarps;
import me.rexsystems.rexPlayerWarps.logic.Durations;
import me.rexsystems.rexPlayerWarps.logic.Promotions;
import me.rexsystems.rexPlayerWarps.model.WarpAccess;
import me.rexsystems.rexPlayerWarps.model.WarpRecord;
import me.rexsystems.rexPlayerWarps.storage.SqlWarpStorage;
import me.rexsystems.rexPlayerWarps.util.SchedulerUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Paid promotions. A promoted warp sits at the top of the menu and glows until its time runs out.
 * Buying again while it runs adds time to the end.
 */
public final class WarpPromotions {

    private final RexPlayerWarps plugin;

    public WarpPromotions(RexPlayerWarps plugin) {
        this.plugin = plugin;
    }

    /** Shows the tiers and how many slots are free. */
    public void info(CommandSender sender) {
        if (!plugin.settings().promotionsEnabled()) {
            plugin.texts().send(sender, "promote-disabled");
            return;
        }
        long now = System.currentTimeMillis();
        List<Long> running = plugin.cache().promotedUntils(now);
        int max = plugin.settings().promotionSlots();
        Map<String, String> head = new HashMap<>();
        head.put("used", Integer.toString(running.size()));
        head.put("max", max <= 0 ? "∞" : Integer.toString(max));
        long next = Promotions.nextFree(running, now);
        head.put("next", next <= 0 ? "-" : Durations.format(next - now));
        plugin.texts().send(sender, "promote-header", head);
        if (plugin.settings().promotionTiers().isEmpty()) {
            plugin.texts().send(sender, "promote-no-tiers");
            return;
        }
        for (Promotions.Tier tier : plugin.settings().promotionTiers().values()) {
            plugin.texts().send(sender, "promote-tier", Map.of(
                    "tier", tier.id(),
                    "time", Durations.format(tier.millis()),
                    "price", plugin.texts().money(tier.priceCents())
            ));
        }
        plugin.texts().send(sender, "promote-usage");
    }

    public void promote(Player player, String name, String tierId) {
        if (!plugin.actions().ready(player)) {
            return;
        }
        if (!plugin.settings().promotionsEnabled()) {
            plugin.texts().send(player, "promote-disabled");
            return;
        }
        if (!player.hasPermission("rexplayerwarps.promote")) {
            plugin.texts().send(player, "no-permission");
            return;
        }
        WarpRecord warp = plugin.actions().editTarget(player, name);
        if (warp == null) {
            return;
        }
        if (warp.locked()) {
            plugin.texts().send(player, "warp-locked", Map.of("warp", warp.name(), "reason", warp.lockedReason()));
            return;
        }
        if (warp.access() != WarpAccess.PUBLIC) {
            plugin.texts().send(player, "promote-not-public", Map.of("warp", warp.name()));
            return;
        }
        Promotions.Tier tier = tierId == null ? null : plugin.settings().promotionTiers().get(tierId.toLowerCase(Locale.ROOT));
        if (tier == null) {
            plugin.texts().send(player, "promote-tier-unknown", Map.of("tier", tierId == null ? "" : tierId,
                    "tiers", String.join(", ", plugin.settings().promotionTiers().keySet())));
            return;
        }
        long now = System.currentTimeMillis();
        int max = plugin.settings().promotionSlots();
        long maxMillis = plugin.settings().promotionMaxMillis();
        List<Long> running = plugin.cache().promotedUntils(now);
        int others = warp.promoted(now) ? running.size() - 1 : running.size();
        Promotions.Verdict early = Promotions.check(warp.promotedUntil(), now, tier.millis(), Math.max(0, others), max, maxMillis);
        if (early != Promotions.Verdict.OK) {
            refuse(player, warp, early, Promotions.nextFree(running, now), now);
            return;
        }
        long price = player.hasPermission("rexplayerwarps.bypass.costs") ? 0L : tier.priceCents();
        plugin.actions().charge(player, price, "promote", () -> SchedulerUtils.runAsync(plugin, () -> {
            long at = System.currentTimeMillis();
            try {
                SqlWarpStorage.PromoteResult result = plugin.storage().promote(warp.id(), tier.millis(), at, max, maxMillis);
                if (result.verdict() != Promotions.Verdict.OK) {
                    plugin.actions().refund(player, price);
                    SchedulerUtils.runForPlayer(plugin, player, () -> refuse(player, warp, result.verdict(), result.nextFree(), at));
                    return;
                }
                plugin.cache().setPromotedUntil(warp.id(), result.until());
                Map<String, String> map = new HashMap<>();
                map.put("warp", warp.name());
                map.put("owner", warp.ownerName());
                map.put("time", Durations.format(tier.millis()));
                map.put("left", Durations.format(result.until() - at));
                map.put("price", plugin.texts().money(price));
                map.put("player", player.getName());
                SchedulerUtils.runForPlayer(plugin, player, () -> {
                    plugin.texts().send(player, "promoted", map);
                    plugin.texts().sound(player, "collect");
                });
                if (plugin.settings().promotionBroadcast()) {
                    for (Player online : Bukkit.getOnlinePlayers()) {
                        SchedulerUtils.runForPlayer(plugin, online, () -> plugin.texts().send(online, "promote-broadcast", map));
                    }
                }
            } catch (Exception failure) {
                plugin.actions().refund(player, price);
                plugin.getLogger().warning("Could not promote a warp: " + failure.getMessage());
            }
        }));
    }

    public void unpromote(CommandSender sender, String name) {
        WarpRecord warp = plugin.cache().byName(name);
        if (warp == null) {
            plugin.texts().send(sender, "not-found", Map.of("warp", name == null ? "" : name));
            return;
        }
        SchedulerUtils.runAsync(plugin, () -> {
            try {
                plugin.storage().setPromotedUntil(warp.id(), 0L);
                plugin.cache().setPromotedUntil(warp.id(), 0L);
                SchedulerUtils.runFor(plugin, sender, () -> plugin.texts().send(sender, "unpromoted", Map.of("warp", warp.name())));
            } catch (Exception failure) {
                plugin.getLogger().warning("Could not end a promotion: " + failure.getMessage());
            }
        });
    }

    private void refuse(Player player, WarpRecord warp, Promotions.Verdict verdict, long nextFree, long now) {
        if (verdict == Promotions.Verdict.NO_SLOT) {
            plugin.texts().send(player, "promote-full", Map.of(
                    "warp", warp.name(),
                    "max", Integer.toString(plugin.settings().promotionSlots()),
                    "next", nextFree <= 0 ? "-" : Durations.format(nextFree - now)
            ));
        } else {
            plugin.texts().send(player, "promote-too-long", Map.of(
                    "warp", warp.name(),
                    "max", Durations.format(plugin.settings().promotionMaxMillis())
            ));
        }
        plugin.texts().sound(player, "error");
    }
}
