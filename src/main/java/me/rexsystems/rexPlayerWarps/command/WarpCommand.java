package me.rexsystems.rexPlayerWarps.command;

import me.rexsystems.rexPlayerWarps.RexPlayerWarps;
import me.rexsystems.rexPlayerWarps.model.WarpRecord;
import me.rexsystems.rexPlayerWarps.model.WarpReport;
import me.rexsystems.rexPlayerWarps.model.WhitelistEntry;
import me.rexsystems.rexPlayerWarps.service.WarpRules;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class WarpCommand implements CommandExecutor, TabCompleter {

    private static final List<String> FIELDS = List.of("description", "icon", "category", "price", "access", "name", "location");
    private static final List<String> ACCESS = List.of("public", "private", "whitelist");
    private static final List<String> SCORES = List.of("1", "2", "3", "4", "5");
    private static final List<String> WHITELIST = List.of("add", "remove", "list");
    private static final List<String> ADMIN = List.of("server", "lock", "unlock", "reports", "dismiss", "clearreports",
            "info", "unpromote", "purge");
    private static final Set<String> SUBCOMMANDS = Set.of("help", "create", "delete", "set", "list", "open", "favorite", "rate",
            "collect", "whitelist", "reload", "go", "visit", "tp", "my", "manage", "edit", "rename", "move", "transfer",
            "promote", "report", "admin");

    private final RexPlayerWarps plugin;

    public WarpCommand(RexPlayerWarps plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player && player.hasPermission("rexplayerwarps.use")) {
                plugin.menus().open(player);
                return true;
            }
            plugin.texts().help(sender);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("help")) {
            plugin.texts().help(sender);
            if (sender.hasPermission("rexplayerwarps.admin")) {
                plugin.texts().helpAdmin(sender);
            }
            return true;
        }
        if (sub.equals("reload")) {
            if (!sender.hasPermission("rexplayerwarps.reload")) {
                plugin.texts().send(sender, "no-permission");
                return true;
            }
            plugin.reloadPlugin();
            plugin.texts().send(sender, "reloaded");
            return true;
        }
        if (sub.equals("admin")) {
            admin(sender, args);
            return true;
        }
        if (sub.equals("promote") && args.length == 1) {
            plugin.promotions().info(sender);
            return true;
        }
        if (!(sender instanceof Player player)) {
            plugin.texts().send(sender, "players-only");
            return true;
        }
        switch (sub) {
            case "create" -> {
                if (args.length < 2) {
                    plugin.texts().send(player, "usage");
                    return true;
                }
                plugin.actions().create(player, args[1]);
            }
            case "delete" -> {
                if (args.length < 2) {
                    plugin.texts().send(player, "usage");
                    return true;
                }
                plugin.actions().delete(player, args[1]);
            }
            case "set" -> set(player, args);
            case "list" -> plugin.actions().list(player);
            case "open" -> plugin.menus().open(player, args.length >= 2 ? join(args, 1) : null);
            case "my", "manage" -> plugin.menus().openManage(player);
            case "edit" -> {
                if (args.length < 2) {
                    plugin.menus().openManage(player);
                    return true;
                }
                WarpRecord warp = plugin.actions().editTarget(player, args[1]);
                if (warp != null) {
                    plugin.menus().openEdit(player, warp.id());
                }
            }
            case "go", "visit", "tp" -> {
                if (args.length < 2) {
                    plugin.texts().send(player, "usage");
                    return true;
                }
                visit(player, args[1]);
            }
            case "favorite" -> {
                if (args.length < 2) {
                    plugin.texts().send(player, "usage");
                    return true;
                }
                plugin.actions().favorite(player, args[1]);
            }
            case "rate" -> {
                if (args.length < 3) {
                    plugin.texts().send(player, "usage");
                    return true;
                }
                int score;
                try {
                    score = Integer.parseInt(args[2]);
                } catch (NumberFormatException failure) {
                    plugin.texts().send(player, "rate-range");
                    return true;
                }
                plugin.actions().rate(player, args[1], score);
            }
            case "collect" -> {
                if (args.length < 2 || args[1].equalsIgnoreCase("all")) {
                    plugin.actions().collectAll(player);
                    return true;
                }
                plugin.actions().collect(player, args[1]);
            }
            case "whitelist" -> whitelist(player, args);
            case "rename" -> {
                if (args.length < 3) {
                    plugin.texts().send(player, "usage");
                    return true;
                }
                plugin.actions().rename(player, args[1], args[2]);
            }
            case "move" -> {
                if (args.length < 2) {
                    plugin.texts().send(player, "usage");
                    return true;
                }
                plugin.actions().move(player, args[1]);
            }
            case "transfer" -> {
                if (args.length < 3) {
                    plugin.texts().send(player, "usage");
                    return true;
                }
                plugin.actions().transfer(player, args[1], args[2]);
            }
            case "promote" -> {
                if (args.length < 3) {
                    WarpRecord warp = plugin.actions().editTarget(player, args[1]);
                    if (warp != null) {
                        plugin.menus().openPromote(player, warp.id());
                    }
                    return true;
                }
                plugin.promotions().promote(player, args[1], args[2]);
            }
            case "report" -> {
                if (args.length < 3) {
                    plugin.texts().send(player, "report-usage");
                    return true;
                }
                plugin.actions().report(player, args[1], join(args, 2));
            }
            default -> {
                // /pwarp <name> teleports, like /warp <name> on most servers.
                if (plugin.settings().nameShortcut() && args.length == 1 && plugin.cache().byName(args[0]) != null) {
                    visit(player, args[0]);
                    return true;
                }
                plugin.texts().send(player, "usage");
            }
        }
        return true;
    }

    private void visit(Player player, String name) {
        if (!plugin.actions().ready(player)) {
            return;
        }
        WarpRecord warp = plugin.cache().byName(name);
        if (warp == null || !WarpRules.canSee(player, warp, plugin.cache(), plugin.settings())) {
            plugin.texts().send(player, "not-found", Map.of("warp", name == null ? "" : name));
            return;
        }
        plugin.teleports().request(player, warp);
    }

    private void admin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rexplayerwarps.admin")) {
            plugin.texts().send(sender, "no-permission");
            return;
        }
        if (args.length < 2) {
            plugin.texts().helpAdmin(sender);
            return;
        }
        String action = args[1].toLowerCase(Locale.ROOT);
        String target = args.length >= 3 ? args[2] : null;
        switch (action) {
            case "server" -> {
                if (!(sender instanceof Player player)) {
                    plugin.texts().send(sender, "players-only");
                    return;
                }
                if (target == null) {
                    plugin.texts().helpAdmin(sender);
                    return;
                }
                plugin.actions().create(player, target, true);
            }
            case "lock" -> {
                if (target == null) {
                    plugin.texts().helpAdmin(sender);
                    return;
                }
                plugin.admin().lock(sender, target, args.length >= 4 ? join(args, 3) : "");
            }
            case "unlock" -> {
                if (target == null) {
                    plugin.texts().helpAdmin(sender);
                    return;
                }
                plugin.admin().unlock(sender, target);
            }
            case "reports" -> {
                int page = 1;
                if (target != null) {
                    try {
                        page = Integer.parseInt(target);
                    } catch (NumberFormatException ignored) {
                        page = 1;
                    }
                }
                plugin.admin().reports(sender, page);
            }
            case "dismiss" -> {
                if (target == null) {
                    plugin.texts().helpAdmin(sender);
                    return;
                }
                plugin.admin().dismiss(sender, target);
            }
            case "clearreports" -> {
                if (target == null) {
                    plugin.texts().helpAdmin(sender);
                    return;
                }
                plugin.admin().clearReports(sender, target);
            }
            case "info" -> {
                if (target == null) {
                    plugin.texts().helpAdmin(sender);
                    return;
                }
                plugin.admin().info(sender, target);
            }
            case "unpromote" -> {
                if (target == null) {
                    plugin.texts().helpAdmin(sender);
                    return;
                }
                plugin.promotions().unpromote(sender, target);
            }
            case "purge" -> {
                if (target == null) {
                    plugin.texts().send(sender, "purge-usage");
                    return;
                }
                boolean confirm = args.length >= 4 && args[3].equalsIgnoreCase("confirm");
                plugin.admin().purge(sender, target, confirm);
            }
            default -> plugin.texts().helpAdmin(sender);
        }
    }

    private void set(Player player, String[] args) {
        if (args.length < 3) {
            plugin.texts().send(player, "field-unknown");
            return;
        }
        String field = args[2].toLowerCase(Locale.ROOT);
        String value = join(args, 3);
        if (value.isBlank() && !"description".equals(field) && !"location".equals(field)) {
            plugin.texts().send(player, "usage");
            return;
        }
        switch (field) {
            case "description" -> plugin.actions().setDescription(player, args[1], value);
            case "icon" -> plugin.actions().setIcon(player, args[1], value);
            case "category" -> plugin.actions().setCategory(player, args[1], value);
            case "price" -> plugin.actions().setPrice(player, args[1], value);
            case "access" -> plugin.actions().setAccess(player, args[1], value);
            case "name" -> plugin.actions().rename(player, args[1], args[3]);
            case "location" -> plugin.actions().move(player, args[1]);
            default -> plugin.texts().send(player, "field-unknown");
        }
    }

    private void whitelist(Player player, String[] args) {
        if (args.length < 3) {
            plugin.texts().send(player, "whitelist-usage");
            return;
        }
        String action = args[2].toLowerCase(Locale.ROOT);
        switch (action) {
            case "add" -> {
                if (args.length < 4) {
                    plugin.texts().send(player, "whitelist-usage");
                    return;
                }
                plugin.actions().whitelistAdd(player, args[1], args[3]);
            }
            case "remove" -> {
                if (args.length < 4) {
                    plugin.texts().send(player, "whitelist-usage");
                    return;
                }
                plugin.actions().whitelistRemove(player, args[1], args[3]);
            }
            case "list" -> plugin.actions().whitelistList(player, args[1]);
            default -> plugin.texts().send(player, "whitelist-usage");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> options = subcommands(sender);
            if (sender instanceof Player player && plugin.settings().nameShortcut() && plugin.cache().ready()
                    && !args[0].isEmpty()) {
                options.addAll(visible(player));
            }
            return filter(args[0], options);
        }
        if (!plugin.cache().ready()) {
            return List.of();
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("admin")) {
            return completeAdmin(sender, args);
        }
        if (!(sender instanceof Player player)) {
            return List.of();
        }
        if (args.length == 2) {
            return switch (sub) {
                case "delete", "set", "whitelist", "rename", "move", "transfer", "promote", "edit" -> filter(args[1], editable(player));
                case "collect" -> {
                    List<String> names = new ArrayList<>(editable(player));
                    names.add("all");
                    yield filter(args[1], names);
                }
                case "favorite", "rate", "open", "go", "visit", "tp", "report" -> filter(args[1], visible(player));
                default -> List.of();
            };
        }
        if (args.length == 3) {
            return switch (sub) {
                case "set" -> filter(args[2], FIELDS);
                case "rate" -> filter(args[2], SCORES);
                case "whitelist" -> filter(args[2], WHITELIST);
                case "promote" -> filter(args[2], new ArrayList<>(plugin.settings().promotionTiers().keySet()));
                case "transfer" -> filter(args[2], onlineNames());
                default -> List.of();
            };
        }
        if (args.length == 4 && sub.equals("set")) {
            return switch (args[2].toLowerCase(Locale.ROOT)) {
                case "category" -> filter(args[3], plugin.categories().ids());
                case "access" -> filter(args[3], ACCESS);
                default -> List.of();
            };
        }
        if (args.length == 4 && sub.equals("whitelist")) {
            String action = args[2].toLowerCase(Locale.ROOT);
            if (action.equals("add")) {
                return filter(args[3], onlineNames());
            }
            if (action.equals("remove")) {
                WarpRecord warp = plugin.cache().byName(args[1]);
                if (warp == null) {
                    return List.of();
                }
                List<String> names = new ArrayList<>();
                for (WhitelistEntry entry : plugin.cache().whitelist(warp.id())) {
                    names.add(entry.name());
                }
                return filter(args[3], names);
            }
        }
        return List.of();
    }

    private List<String> completeAdmin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rexplayerwarps.admin")) {
            return List.of();
        }
        if (args.length == 2) {
            return filter(args[1], ADMIN);
        }
        String action = args[1].toLowerCase(Locale.ROOT);
        if (args.length == 3) {
            return switch (action) {
                case "lock", "unlock", "info", "unpromote", "clearreports" -> {
                    List<String> names = new ArrayList<>();
                    for (WarpRecord warp : plugin.cache().all()) {
                        names.add(warp.name());
                    }
                    yield filter(args[2], names);
                }
                case "dismiss" -> {
                    List<String> ids = new ArrayList<>();
                    for (WarpReport report : plugin.cache().reports()) {
                        ids.add(Long.toString(report.id()));
                    }
                    yield filter(args[2], ids);
                }
                case "purge" -> filter(args[2], List.of("30", "60", "90"));
                default -> List.of();
            };
        }
        if (args.length == 4 && action.equals("purge")) {
            return filter(args[3], List.of("confirm"));
        }
        return List.of();
    }

    private List<String> subcommands(CommandSender sender) {
        List<String> names = new ArrayList<>(List.of("help", "go", "create", "delete", "set", "list", "my", "edit", "open",
                "favorite", "rate", "collect", "whitelist", "rename", "move", "transfer", "promote", "report"));
        if (sender.hasPermission("rexplayerwarps.reload")) {
            names.add("reload");
        }
        if (sender.hasPermission("rexplayerwarps.admin")) {
            names.add("admin");
        }
        return names;
    }

    private List<String> editable(Player player) {
        List<String> names = new ArrayList<>();
        boolean admin = player.hasPermission("rexplayerwarps.admin");
        for (WarpRecord warp : plugin.cache().all()) {
            if (admin || WarpRules.owns(player, warp)) {
                names.add(warp.name());
            }
        }
        return names;
    }

    private List<String> visible(Player player) {
        List<String> names = new ArrayList<>();
        for (WarpRecord warp : plugin.cache().all()) {
            if (WarpRules.canSee(player, warp, plugin.cache(), plugin.settings())
                    && !SUBCOMMANDS.contains(warp.nameKey())) {
                names.add(warp.name());
            }
        }
        return names;
    }

    private static List<String> onlineNames() {
        List<String> names = new ArrayList<>();
        Bukkit.getOnlinePlayers().forEach(online -> names.add(online.getName()));
        return names;
    }

    private static List<String> filter(String token, List<String> options) {
        String lower = token == null ? "" : token.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(lower)) {
                matches.add(option);
            }
        }
        return matches;
    }

    private static String join(String[] args, int from) {
        StringBuilder builder = new StringBuilder();
        for (int index = from; index < args.length; index++) {
            if (index > from) {
                builder.append(' ');
            }
            builder.append(args[index]);
        }
        return builder.toString();
    }
}
