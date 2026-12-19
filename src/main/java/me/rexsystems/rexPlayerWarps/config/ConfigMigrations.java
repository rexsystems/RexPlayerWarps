package me.rexsystems.rexPlayerWarps.config;

import org.bukkit.configuration.ConfigurationSection;

import java.util.List;
import java.util.Map;

/**
 * Lists that 1.1.0 changed. A list is replaced only when it still matches the 1.0.x default exactly,
 * so a server that edited its help or lore keeps its own text.
 */
public final class ConfigMigrations {

    static final List<String> V1_HELP = List.of(
            "{prefix}<yellow>/rexplayerwarps help <gray>- show this list",
            "{prefix}<yellow>/rexplayerwarps create <name>",
            "{prefix}<yellow>/rexplayerwarps delete <name>",
            "{prefix}<yellow>/rexplayerwarps set <name> <description|icon|category|price|access> <value>",
            "{prefix}<yellow>/rexplayerwarps list",
            "{prefix}<yellow>/rexplayerwarps open [search]",
            "{prefix}<yellow>/rexplayerwarps favorite <name>",
            "{prefix}<yellow>/rexplayerwarps rate <name> <1-5>",
            "{prefix}<yellow>/rexplayerwarps collect <name>",
            "{prefix}<yellow>/rexplayerwarps whitelist <name> <add|remove|list> [player]",
            "{prefix}<yellow>/rexplayerwarps reload"
    );

    static final List<String> V1_WARP_LORE = List.of(
            "<gray>{description}",
            "<gray>Owner: <white>{owner}",
            "<gray>Category: <white>{category}",
            "<gray>Price: <white>{price}",
            "<gray>Rating: <white>{rating}",
            "<gray>Visits: <white>{visits}",
            "<gray>Favorites: <white>{favorites}",
            "<gray>Access: <white>{access}",
            "{favorite}"
    );

    private static final Map<String, List<String>> V1_LISTS = Map.of(
            "messages.help", V1_HELP,
            "messages.warp-lore", V1_WARP_LORE
    );

    private ConfigMigrations() {
    }

    /**
     * @return how many lists were replaced
     */
    public static int refreshUntouched(ConfigurationSection user, ConfigurationSection defaults) {
        int changed = 0;
        for (Map.Entry<String, List<String>> entry : V1_LISTS.entrySet()) {
            String path = entry.getKey();
            if (!user.isList(path) || !defaults.isList(path)) {
                continue;
            }
            if (user.getStringList(path).equals(entry.getValue())) {
                user.set(path, defaults.getStringList(path));
                changed++;
            }
        }
        return changed;
    }
}
