package me.rexsystems.rexPlayerWarps.service;

import me.rexsystems.rexPlayerWarps.config.PluginConfig;
import me.rexsystems.rexPlayerWarps.model.WarpRecord;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class WarpRules {

    /** Owner id stored on server warps. No player has it. */
    public static final UUID SERVER_OWNER = new UUID(0L, 0L);

    private WarpRules() {
    }

    public static boolean owns(Player player, WarpRecord warp) {
        return !warp.serverWarp() && warp.ownerId().equals(player.getUniqueId());
    }

    public static boolean canSee(Player player, WarpRecord warp, WarpCache cache, PluginConfig settings) {
        boolean owner = owns(player, warp);
        boolean admin = player.hasPermission("rexplayerwarps.admin");
        if (warp.locked() && !owner && !admin) {
            return false;
        }
        if (!settings.worldAllowed(warp.world()) && !owner && !admin) {
            return false;
        }
        if (owner || admin) {
            return true;
        }
        return allowed(player, warp, cache);
    }

    public static boolean canTeleport(Player player, WarpRecord warp, WarpCache cache, PluginConfig settings) {
        if (!settings.worldAllowed(warp.world())) {
            return false;
        }
        if (player.hasPermission("rexplayerwarps.admin")) {
            return true;
        }
        if (warp.locked()) {
            return false;
        }
        if (owns(player, warp)) {
            return true;
        }
        return allowed(player, warp, cache);
    }

    public static boolean canEdit(Player player, WarpRecord warp) {
        return owns(player, warp) || player.hasPermission("rexplayerwarps.admin");
    }

    public static long priceFor(Player player, WarpRecord warp, PluginConfig settings) {
        if (player.hasPermission("rexplayerwarps.bypass.price")) {
            return 0L;
        }
        if (!settings.ownerPays() && owns(player, warp)) {
            return 0L;
        }
        return Math.max(0L, warp.priceCents());
    }

    private static boolean allowed(Player player, WarpRecord warp, WarpCache cache) {
        return switch (warp.access()) {
            case PUBLIC -> true;
            case PRIVATE -> false;
            case WHITELIST -> cache.whitelisted(warp.id(), player.getUniqueId(), player.getName());
        };
    }

    public static boolean validName(String name, int maxLength) {
        if (name == null || name.isBlank() || name.length() > maxLength) {
            return false;
        }
        for (int index = 0; index < name.length(); index++) {
            char character = name.charAt(index);
            if (!Character.isLetterOrDigit(character) && character != '_' && character != '-') {
                return false;
            }
        }
        return true;
    }
}
