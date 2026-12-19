package me.rexsystems.rexPlayerWarps.gui;

import me.rexsystems.rexPlayerWarps.RexPlayerWarps;
import me.rexsystems.rexPlayerWarps.config.PluginConfig;
import me.rexsystems.rexPlayerWarps.logic.Durations;
import me.rexsystems.rexPlayerWarps.logic.Promotions;
import me.rexsystems.rexPlayerWarps.logic.WarpLimits;
import me.rexsystems.rexPlayerWarps.model.WarpAccess;
import me.rexsystems.rexPlayerWarps.logic.WarpOrdering;
import me.rexsystems.rexPlayerWarps.model.SortableWarp;
import me.rexsystems.rexPlayerWarps.model.WarpRecord;
import me.rexsystems.rexPlayerWarps.model.WarpSortKey;
import me.rexsystems.rexPlayerWarps.service.WarpActions;
import me.rexsystems.rexPlayerWarps.service.WarpRules;
import me.rexsystems.rexPlayerWarps.util.MessageService;
import me.rexsystems.rexPlayerWarps.util.SchedulerUtils;
import me.rexsystems.rexPlayerWarps.util.PapiBridge;
import me.rexsystems.rexPlayerWarps.util.TextParser;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class MenuService {

    private final RexPlayerWarps plugin;
    private final Map<UUID, BrowserState> states = new HashMap<>();

    public MenuService(RexPlayerWarps plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        open(player, null);
    }

    public void open(Player player, String search) {
        if (!player.hasPermission("rexplayerwarps.use")) {
            plugin.texts().send(player, "no-permission");
            return;
        }
        if (!plugin.cache().ready()) {
            plugin.texts().send(player, "storage-starting");
            return;
        }
        BrowserState state = states.computeIfAbsent(player.getUniqueId(), ignored -> new BrowserState());
        if (search != null) {
            state.search = search;
            state.page = 0;
            state.typing = false;
        }
        List<WarpSortKey> sorts = plugin.settings().sorts();
        if (state.sortIndex >= sorts.size()) {
            state.sortIndex = 0;
        }
        WarpSortKey sort = sorts.get(state.sortIndex);
        String category = selectedCategory(state);
        List<SortableWarp> rows = new ArrayList<>();
        long now = System.currentTimeMillis();
        Set<Long> recent = state.recent ? Set.copyOf(plugin.cache().recentIds(player.getUniqueId(), plugin.settings().recentSize())) : Set.of();
        for (WarpRecord warp : plugin.cache().all()) {
            if (!WarpRules.canSee(player, warp, plugin.cache(), plugin.settings())) {
                continue;
            }
            if (state.favoritesOnly && !plugin.cache().favorite(warp.id(), player.getUniqueId())) {
                continue;
            }
            if (state.recent && !recent.contains(warp.id())) {
                continue;
            }
            if (!category.isEmpty() && !warp.category().equalsIgnoreCase(category)) {
                continue;
            }
            if (!matches(warp, state.search)) {
                continue;
            }
            rows.add(new SortableWarp(
                    warp.id(),
                    warp.name(),
                    warp.ownerName(),
                    warp.category(),
                    warp.priceCents(),
                    plugin.cache().rating(warp.id()),
                    warp.visits(),
                    plugin.cache().favoriteCount(warp.id()),
                    warp.createdAt(),
                    warp.promoted(now),
                    warp.serverWarp()
            ));
        }
        rows.sort(WarpOrdering.comparator(sort, plugin.settings().pinPromoted(), plugin.settings().pinServer()));
        int size = plugin.settings().guiRows() * 9;
        List<Integer> slots = new ArrayList<>(plugin.settings().warpSlots(size));
        Set<Integer> reserved = new HashSet<>();
        for (PluginConfig.ButtonSpec button : plugin.settings().buttons().values()) {
            if (button.slot() >= 0 && button.slot() < size) {
                reserved.add(button.slot());
            }
        }
        slots.removeIf(reserved::contains);
        int pageSize = Math.max(1, slots.size());
        int pages = Math.max(1, (int) Math.ceil(rows.size() / (double) pageSize));
        if (state.page >= pages) {
            state.page = pages - 1;
        }
        if (state.page < 0) {
            state.page = 0;
        }
        Map<String, String> view = viewMap(player, state, sort, category, pages);
        WarpMenuHolder holder = new WarpMenuHolder();
        Inventory inventory = Bukkit.createInventory(holder, size, MessageService.component(player, plugin.settings().guiTitle(), view));
        holder.inventory(inventory);
        PluginConfig.ItemSpec filler = plugin.settings().filler();
        Material fillerMaterial = material(filler.material(), null);
        if (fillerMaterial != null) {
            ItemStack fillerItem = item(player, fillerMaterial, filler.name(), filler.lore(), filler.modelData(), filler.glow(), view, null);
            for (int slot = 0; slot < size; slot++) {
                inventory.setItem(slot, fillerItem.clone());
            }
        }
        for (PluginConfig.ButtonSpec button : plugin.settings().buttons().values()) {
            if (button.slot() < 0 || button.slot() >= size) {
                continue;
            }
            Material buttonMaterial = material(button.material(), Material.STONE);
            if ("category".equals(button.id()) && !category.isEmpty()) {
                Material categoryIcon = material(plugin.categories().icon(category), buttonMaterial);
                if (categoryIcon != null) {
                    buttonMaterial = categoryIcon;
                }
            }
            inventory.setItem(button.slot(), item(player, buttonMaterial, button.name(), button.lore(), button.modelData(), button.glow(), view, null));
            holder.button(button.slot(), button.id());
        }
        if (!slots.isEmpty()) {
            int from = state.page * pageSize;
            int to = Math.min(rows.size(), from + pageSize);
            for (int index = from; index < to; index++) {
                SortableWarp row = rows.get(index);
                WarpRecord warp = plugin.cache().byId(row.id());
                if (warp == null) {
                    continue;
                }
                int slot = slots.get(index - from);
                boolean favorite = plugin.cache().favorite(warp.id(), player.getUniqueId());
                Map<String, String> map = warpMap(player, warp, favorite);
                String favoriteLine = plugin.settings().text(favorite ? "messages.lore-favorite-yes" : "messages.lore-favorite-no");
                Material icon = material(warp.icon(), Material.ENDER_PEARL);
                boolean promoted = warp.promoted(now);
                boolean glow = (favorite && plugin.settings().favoriteGlow()) || (promoted && plugin.settings().promotionGlow());
                inventory.setItem(slot, item(player, icon, nameTemplate(warp, now),
                        plugin.settings().textList("messages.warp-lore"), 0, glow, map, favoriteLine));
                holder.warp(slot, warp.id());
            }
        }
        player.openInventory(inventory);
    }

    public void click(Player player, WarpMenuHolder holder, int slot, ClickType click) {
        switch (holder.kind()) {
            case MANAGE -> clickManage(player, holder, slot);
            case EDIT -> clickEdit(player, holder, slot, click);
            case PROMOTE -> clickPromote(player, holder, slot);
            default -> clickBrowser(player, holder, slot, click);
        }
    }

    private void clickBrowser(Player player, WarpMenuHolder holder, int slot, ClickType click) {
        BrowserState state = states.computeIfAbsent(player.getUniqueId(), ignored -> new BrowserState());
        String button = holder.button(slot);
        if (button != null) {
            plugin.texts().sound(player, "click");
            switch (button) {
                case "previous" -> state.page--;
                case "next" -> state.page++;
                case "sort" -> {
                    state.sortIndex++;
                    state.page = 0;
                }
                case "my-warps" -> {
                    SchedulerUtils.runForPlayerLater(plugin, player, () -> openManage(player), 1L);
                    return;
                }
                case "search" -> {
                    state.typing = true;
                    state.prompt = BrowserState.Prompt.SEARCH;
                    player.closeInventory();
                    plugin.texts().send(player, "search-prompt", Map.of("cancel", plugin.settings().searchCancel()));
                    return;
                }
                case "recent" -> {
                    state.recent = !state.recent;
                    state.page = 0;
                }
                case "favorites" -> {
                    state.favoritesOnly = !state.favoritesOnly;
                    state.page = 0;
                }
                case "category" -> {
                    state.categoryIndex++;
                    state.page = 0;
                }
                case "close" -> {
                    player.closeInventory();
                    return;
                }
                default -> {
                    return;
                }
            }
            SchedulerUtils.runForPlayerLater(plugin, player, () -> open(player), 1L);
            return;
        }
        Long warpId = holder.warp(slot);
        if (warpId == null) {
            return;
        }
        WarpRecord warp = plugin.cache().byId(warpId);
        if (warp == null) {
            plugin.texts().send(player, "warp-removed");
            open(player);
            return;
        }
        if (click.isShiftClick() && WarpRules.canEdit(player, warp)) {
            SchedulerUtils.runForPlayerLater(plugin, player, () -> openEdit(player, warp.id()), 1L);
            return;
        }
        if (matchesClick(plugin.settings().clickFavorite(), click)) {
            plugin.actions().favorite(player, warp, () -> {
                if (player.isOnline() && player.getOpenInventory().getTopInventory().getHolder() instanceof WarpMenuHolder) {
                    open(player);
                }
            });
            return;
        }
        if (matchesClick(plugin.settings().clickTeleport(), click)) {
            plugin.teleports().request(player, warp);
        }
    }

    /**
     * Handles the chat line a player typed after a menu asked for one.
     */
    public void acceptChat(Player player, String text) {
        BrowserState state = states.computeIfAbsent(player.getUniqueId(), ignored -> new BrowserState());
        BrowserState.Prompt prompt = state.prompt;
        long warpId = state.promptWarp;
        state.typing = false;
        state.prompt = BrowserState.Prompt.NONE;
        if (prompt == BrowserState.Prompt.NONE || prompt == BrowserState.Prompt.SEARCH) {
            acceptSearch(player, text);
            return;
        }
        String word = text == null ? "" : text.trim();
        WarpRecord warp = plugin.cache().byId(warpId);
        if (warp == null) {
            plugin.texts().send(player, "warp-removed");
            return;
        }
        if (word.equalsIgnoreCase(plugin.settings().searchCancel())) {
            plugin.texts().send(player, "prompt-cancelled");
            openEdit(player, warpId);
            return;
        }
        switch (prompt) {
            case DESCRIPTION -> plugin.actions().setDescription(player, warp.name(), word);
            case PRICE -> plugin.actions().setPrice(player, warp.name(), word);
            case RENAME -> plugin.actions().rename(player, warp.name(), word);
            default -> {
            }
        }
        // The save runs off thread, so reopen a moment later to show the new value.
        SchedulerUtils.runForPlayerLater(plugin, player, () -> {
            if (player.isOnline() && plugin.cache().byId(warpId) != null) {
                openEdit(player, warpId);
            }
        }, 10L);
    }

    public void acceptSearch(Player player, String text) {
        BrowserState state = states.computeIfAbsent(player.getUniqueId(), ignored -> new BrowserState());
        state.typing = false;
        state.prompt = BrowserState.Prompt.NONE;
        String word = text == null ? "" : text.trim();
        if (word.equalsIgnoreCase(plugin.settings().searchCancel())) {
            state.search = "";
            state.page = 0;
            plugin.texts().send(player, "search-cleared");
            open(player);
            return;
        }
        if (word.length() > plugin.settings().searchLength()) {
            plugin.texts().send(player, "search-long", Map.of("max", Integer.toString(plugin.settings().searchLength())));
            return;
        }
        state.search = word;
        state.page = 0;
        plugin.texts().send(player, "search-set", Map.of("search", word));
        open(player);
    }

    public boolean typing(UUID playerId) {
        BrowserState state = states.get(playerId);
        return state != null && state.typing;
    }

    public void stopTyping(UUID playerId) {
        BrowserState state = states.get(playerId);
        if (state != null) {
            state.typing = false;
            state.prompt = BrowserState.Prompt.NONE;
        }
    }

    public void forget(UUID playerId) {
        states.remove(playerId);
    }

    public void openManage(Player player) {
        if (!player.hasPermission("rexplayerwarps.use")) {
            plugin.texts().send(player, "no-permission");
            return;
        }
        if (!plugin.cache().ready()) {
            plugin.texts().send(player, "storage-starting");
            return;
        }
        BrowserState state = states.computeIfAbsent(player.getUniqueId(), ignored -> new BrowserState());
        List<WarpRecord> owned = plugin.cache().owned(player.getUniqueId());
        int size = plugin.settings().manageRows() * 9;
        int listSize = size - 9;
        int pages = Math.max(1, (int) Math.ceil(owned.size() / (double) listSize));
        state.managePage = Math.max(0, Math.min(state.managePage, pages - 1));
        Map<String, String> view = new HashMap<>();
        view.put("count", Integer.toString(owned.size()));
        view.put("limit", Integer.toString(WarpLimits.highest(WarpActions.granted(player))));
        view.put("bank", plugin.texts().money(plugin.cache().bank(player.getUniqueId())));
        view.put("page", Integer.toString(state.managePage + 1));
        view.put("pages", Integer.toString(pages));
        view.put("player", player.getName());
        WarpMenuHolder holder = new WarpMenuHolder(WarpMenuHolder.Kind.MANAGE, 0L);
        Inventory inventory = Bukkit.createInventory(holder, size, MessageService.component(player, plugin.settings().manageTitle(), view));
        holder.inventory(inventory);
        fill(player, inventory, size - 9, size, view);
        long now = System.currentTimeMillis();
        int from = state.managePage * listSize;
        for (int index = from; index < Math.min(owned.size(), from + listSize); index++) {
            WarpRecord warp = owned.get(index);
            Map<String, String> map = warpMap(player, warp, plugin.cache().favorite(warp.id(), player.getUniqueId()));
            int slot = index - from;
            boolean glow = warp.promoted(now) && plugin.settings().promotionGlow();
            inventory.setItem(slot, item(player, material(warp.icon(), Material.ENDER_PEARL), nameTemplate(warp, now),
                    plugin.settings().textList("messages.manage-lore"), 0, glow, map, ""));
            holder.warp(slot, warp.id());
        }
        if (owned.isEmpty()) {
            plugin.texts().send(player, "list-empty");
        }
        placeButtons(player, inventory, holder, plugin.settings().manageButtons(), size, view);
        player.openInventory(inventory);
    }

    public void openEdit(Player player, long warpId) {
        WarpRecord warp = plugin.cache().byId(warpId);
        if (warp == null) {
            plugin.texts().send(player, "warp-removed");
            return;
        }
        if (!WarpRules.canEdit(player, warp)) {
            plugin.texts().send(player, "not-owner", Map.of("owner", warp.ownerName(), "warp", warp.name()));
            return;
        }
        int size = plugin.settings().editRows() * 9;
        Map<String, String> map = warpMap(player, warp, plugin.cache().favorite(warp.id(), player.getUniqueId()));
        map.put("category-next", nextCategory(warp.category()));
        map.put("access-next", nextAccess(warp.access()).label());
        WarpMenuHolder holder = new WarpMenuHolder(WarpMenuHolder.Kind.EDIT, warp.id());
        Inventory inventory = Bukkit.createInventory(holder, size, MessageService.component(player, plugin.settings().editTitle(), map));
        holder.inventory(inventory);
        fill(player, inventory, 0, size, map);
        for (PluginConfig.ButtonSpec button : plugin.settings().editButtons().values()) {
            if (button.slot() < 0 || button.slot() >= size) {
                continue;
            }
            if (!editButtonVisible(button.id(), warp)) {
                continue;
            }
            Material material = material(button.material(), Material.STONE);
            if ("info".equals(button.id())) {
                material = material(warp.icon(), Material.ENDER_PEARL);
            }
            inventory.setItem(button.slot(), item(player, material, button.name(), button.lore(), button.modelData(), button.glow(), map, ""));
            holder.button(button.slot(), button.id());
        }
        player.openInventory(inventory);
    }

    public void openPromote(Player player, long warpId) {
        WarpRecord warp = plugin.cache().byId(warpId);
        if (warp == null) {
            plugin.texts().send(player, "warp-removed");
            return;
        }
        if (!plugin.settings().promotionsEnabled()) {
            plugin.texts().send(player, "promote-disabled");
            return;
        }
        int size = plugin.settings().promoteRows() * 9;
        long now = System.currentTimeMillis();
        List<Long> running = plugin.cache().promotedUntils(now);
        int max = plugin.settings().promotionSlots();
        Map<String, String> view = warpMap(player, warp, false);
        view.put("used", Integer.toString(running.size()));
        view.put("max", max <= 0 ? "\u221e" : Integer.toString(max));
        long next = Promotions.nextFree(running, now);
        view.put("next", next <= 0 ? "-" : Durations.format(next - now));
        WarpMenuHolder holder = new WarpMenuHolder(WarpMenuHolder.Kind.PROMOTE, warp.id());
        Inventory inventory = Bukkit.createInventory(holder, size, MessageService.component(player, plugin.settings().promoteTitle(), view));
        holder.inventory(inventory);
        fill(player, inventory, 0, size, view);
        List<Integer> slots = plugin.settings().promoteTierSlots(size);
        PluginConfig.ItemSpec spec = plugin.settings().promoteTierItem();
        int index = 0;
        for (Promotions.Tier tier : plugin.settings().promotionTiers().values()) {
            if (index >= slots.size()) {
                break;
            }
            Map<String, String> tierMap = new HashMap<>(view);
            tierMap.put("tier", tier.id());
            tierMap.put("time", Durations.format(tier.millis()));
            tierMap.put("price", plugin.texts().money(tier.priceCents()));
            tierMap.put("ends", Durations.format(Promotions.extend(warp.promotedUntil(), now, tier.millis()) - now));
            int slot = slots.get(index++);
            inventory.setItem(slot, item(player, material(spec.material(), Material.GOLD_BLOCK), spec.name(), spec.lore(),
                    spec.modelData(), spec.glow(), tierMap, ""));
            holder.button(slot, "tier:" + tier.id());
        }
        placeButtons(player, inventory, holder, plugin.settings().promoteButtons(), size, view);
        player.openInventory(inventory);
    }

    private void clickManage(Player player, WarpMenuHolder holder, int slot) {
        BrowserState state = states.computeIfAbsent(player.getUniqueId(), ignored -> new BrowserState());
        String button = holder.button(slot);
        if (button != null) {
            plugin.texts().sound(player, "click");
            switch (button) {
                case "previous" -> state.managePage--;
                case "next" -> state.managePage++;
                case "back" -> {
                    SchedulerUtils.runForPlayerLater(plugin, player, () -> open(player), 1L);
                    return;
                }
                case "collect-all" -> {
                    plugin.actions().collectAll(player);
                    SchedulerUtils.runForPlayerLater(plugin, player, () -> reopen(player, WarpMenuHolder.Kind.MANAGE, 0L), 10L);
                    return;
                }
                case "create" -> {
                    player.closeInventory();
                    plugin.texts().send(player, "create-hint");
                    return;
                }
                case "close" -> {
                    player.closeInventory();
                    return;
                }
                default -> {
                    return;
                }
            }
            SchedulerUtils.runForPlayerLater(plugin, player, () -> openManage(player), 1L);
            return;
        }
        Long warpId = holder.warp(slot);
        if (warpId != null) {
            plugin.texts().sound(player, "click");
            SchedulerUtils.runForPlayerLater(plugin, player, () -> openEdit(player, warpId), 1L);
        }
    }

    private void clickEdit(Player player, WarpMenuHolder holder, int slot, ClickType click) {
        String button = holder.button(slot);
        if (button == null) {
            return;
        }
        WarpRecord warp = plugin.cache().byId(holder.context());
        if (warp == null) {
            plugin.texts().send(player, "warp-removed");
            player.closeInventory();
            return;
        }
        BrowserState state = states.computeIfAbsent(player.getUniqueId(), ignored -> new BrowserState());
        plugin.texts().sound(player, "click");
        long id = warp.id();
        switch (button) {
            case "teleport" -> {
                player.closeInventory();
                plugin.teleports().request(player, warp);
            }
            case "icon" -> {
                Material hand = player.getInventory().getItemInMainHand().getType();
                if (hand.isAir()) {
                    plugin.texts().send(player, "icon-hand-empty");
                    return;
                }
                plugin.actions().setIcon(player, warp.name(), hand.name());
                reopenSoon(player, WarpMenuHolder.Kind.EDIT, id);
            }
            case "description", "price", "rename" -> {
                state.typing = true;
                state.prompt = switch (button) {
                    case "description" -> BrowserState.Prompt.DESCRIPTION;
                    case "price" -> BrowserState.Prompt.PRICE;
                    default -> BrowserState.Prompt.RENAME;
                };
                state.promptWarp = id;
                player.closeInventory();
                plugin.texts().send(player, "prompt-" + button, Map.of("warp", warp.name(),
                        "cancel", plugin.settings().searchCancel(),
                        "clear", plugin.settings().descriptionClear()));
            }
            case "access" -> {
                plugin.actions().setAccess(player, warp.name(), nextAccess(warp.access()).name());
                reopenSoon(player, WarpMenuHolder.Kind.EDIT, id);
            }
            case "category" -> {
                String next = nextCategory(warp.category());
                if (!next.isEmpty()) {
                    plugin.actions().setCategory(player, warp.name(), next);
                    reopenSoon(player, WarpMenuHolder.Kind.EDIT, id);
                }
            }
            case "move" -> {
                plugin.actions().move(player, warp.name());
                reopenSoon(player, WarpMenuHolder.Kind.EDIT, id);
            }
            case "collect" -> {
                plugin.actions().collect(player, warp.name());
                reopenSoon(player, WarpMenuHolder.Kind.EDIT, id);
            }
            case "promote" -> SchedulerUtils.runForPlayerLater(plugin, player, () -> openPromote(player, id), 1L);
            case "delete" -> {
                if (!click.isShiftClick()) {
                    plugin.texts().send(player, "delete-shift", Map.of("warp", warp.name()));
                    return;
                }
                player.closeInventory();
                plugin.actions().delete(player, warp.name());
            }
            case "back" -> SchedulerUtils.runForPlayerLater(plugin, player, () -> openManage(player), 1L);
            case "close" -> player.closeInventory();
            default -> {
            }
        }
    }

    private void clickPromote(Player player, WarpMenuHolder holder, int slot) {
        String button = holder.button(slot);
        if (button == null) {
            return;
        }
        WarpRecord warp = plugin.cache().byId(holder.context());
        if (warp == null) {
            plugin.texts().send(player, "warp-removed");
            player.closeInventory();
            return;
        }
        plugin.texts().sound(player, "click");
        if (button.startsWith("tier:")) {
            player.closeInventory();
            plugin.promotions().promote(player, warp.name(), button.substring("tier:".length()));
            return;
        }
        long id = warp.id();
        switch (button) {
            case "back" -> SchedulerUtils.runForPlayerLater(plugin, player, () -> openEdit(player, id), 1L);
            case "close" -> player.closeInventory();
            default -> {
            }
        }
    }

    private void reopenSoon(Player player, WarpMenuHolder.Kind kind, long id) {
        SchedulerUtils.runForPlayerLater(plugin, player, () -> reopen(player, kind, id), 10L);
    }

    private void reopen(Player player, WarpMenuHolder.Kind kind, long id) {
        if (!player.isOnline()) {
            return;
        }
        if (!(player.getOpenInventory().getTopInventory().getHolder() instanceof WarpMenuHolder current) || current.kind() != kind) {
            return;
        }
        if (kind == WarpMenuHolder.Kind.EDIT) {
            openEdit(player, id);
        } else if (kind == WarpMenuHolder.Kind.MANAGE) {
            openManage(player);
        }
    }

    private boolean editButtonVisible(String id, WarpRecord warp) {
        return switch (id) {
            case "collect" -> !warp.serverWarp();
            case "promote" -> plugin.settings().promotionsEnabled() && !warp.serverWarp();
            default -> true;
        };
    }

    private String nextCategory(String current) {
        List<String> ids = plugin.categories().ids();
        if (ids.isEmpty()) {
            return "";
        }
        int index = ids.indexOf(current == null ? "" : current.toLowerCase(Locale.ROOT));
        return ids.get((index + 1) % ids.size());
    }

    private static WarpAccess nextAccess(WarpAccess current) {
        WarpAccess[] values = WarpAccess.values();
        return values[(current.ordinal() + 1) % values.length];
    }

    private void fill(Player player, Inventory inventory, int from, int to, Map<String, String> map) {
        PluginConfig.ItemSpec filler = plugin.settings().filler();
        Material fillerMaterial = material(filler.material(), null);
        if (fillerMaterial == null) {
            return;
        }
        ItemStack fillerItem = item(player, fillerMaterial, filler.name(), filler.lore(), filler.modelData(), filler.glow(), map, null);
        for (int slot = from; slot < to; slot++) {
            inventory.setItem(slot, fillerItem.clone());
        }
    }

    private void placeButtons(Player player, Inventory inventory, WarpMenuHolder holder, Map<String, PluginConfig.ButtonSpec> buttons,
                              int size, Map<String, String> map) {
        for (PluginConfig.ButtonSpec button : buttons.values()) {
            if (button.slot() < 0 || button.slot() >= size) {
                continue;
            }
            inventory.setItem(button.slot(), item(player, material(button.material(), Material.STONE), button.name(), button.lore(),
                    button.modelData(), button.glow(), map, ""));
            holder.button(button.slot(), button.id());
        }
    }

    private String selectedCategory(BrowserState state) {
        List<String> ids = plugin.categories().ids();
        int span = ids.size() + 1;
        state.categoryIndex = Math.floorMod(state.categoryIndex, span);
        if (state.categoryIndex == 0) {
            return "";
        }
        return ids.get(state.categoryIndex - 1);
    }

    private Map<String, String> viewMap(Player player, BrowserState state, WarpSortKey sort, String category, int pages) {
        Map<String, String> map = new HashMap<>();
        map.put("page", Integer.toString(state.page + 1));
        map.put("pages", Integer.toString(pages));
        map.put("sort", plugin.settings().sortLabel(sort));
        map.put("search", state.search.isBlank() ? plugin.settings().text("messages.search-all") : state.search);
        map.put("category", category.isEmpty()
                ? plugin.settings().text("messages.category-all")
                : net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                .serialize(TextParser.parse(plugin.categories().display(category))));
        map.put("player", player.getName());
        return map;
    }

    private Map<String, String> warpMap(Player player, WarpRecord warp, boolean favorite) {
        Map<String, String> map = new HashMap<>();
        int ratings = plugin.cache().ratingCount(warp.id());
        map.put("warp", warp.name());
        map.put("owner", warp.ownerName());
        map.put("description", warp.description());
        map.put("category", warp.category());
        map.put("price", plugin.texts().money(warp.priceCents()));
        map.put("rating", ratings == 0 ? plugin.settings().text("messages.rating-empty")
                : String.format(Locale.US, "%.1f", plugin.cache().rating(warp.id())));
        map.put("visits", Integer.toString(warp.visits()));
        map.put("favorites", Integer.toString(plugin.cache().favoriteCount(warp.id())));
        map.put("access", warp.access().label());
        map.put("player", player.getName());
        map.put("favorite", favorite ? "yes" : "no");
        long now = System.currentTimeMillis();
        map.put("promoted", warp.promoted(now) ? Durations.format(warp.promotedUntil() - now) : "-");
        map.put("balance", plugin.texts().money(warp.balanceCents()));
        map.put("category-name", net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                .serialize(TextParser.parse(plugin.categories().display(warp.category()))));
        map.put("lock-reason", warp.lockedReason());
        map.put("status-line", statusLine(warp, now));
        return map;
    }

    private String nameTemplate(WarpRecord warp, long now) {
        if (warp.locked()) {
            return orDefault("messages.warp-name-locked", "messages.warp-name");
        }
        if (warp.promoted(now)) {
            return orDefault("messages.warp-name-promoted", "messages.warp-name");
        }
        if (warp.serverWarp()) {
            return orDefault("messages.warp-name-server", "messages.warp-name");
        }
        return plugin.settings().text("messages.warp-name");
    }

    private String statusLine(WarpRecord warp, long now) {
        if (warp.locked()) {
            return plugin.settings().text("messages.status-locked");
        }
        if (warp.promoted(now)) {
            return plugin.settings().text("messages.status-promoted");
        }
        if (warp.serverWarp()) {
            return plugin.settings().text("messages.status-server");
        }
        return "";
    }

    private String orDefault(String path, String fallback) {
        String value = plugin.settings().text(path);
        return value == null || value.isBlank() ? plugin.settings().text(fallback) : value;
    }

    private ItemStack item(Player player, Material material, String name, List<String> lore, int model, boolean glow,
                           Map<String, String> map, String favoriteLine) {
        ItemStack stack = new ItemStack(material == null ? Material.ENDER_PEARL : material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(MessageService.component(player, name == null ? "" : name, map));
        List<Component> lines = new ArrayList<>();
        if (lore != null) {
            for (String line : lore) {
                if (line == null || line.isEmpty()) {
                    continue;
                }
                if (line.trim().equals("{status}") && map.getOrDefault("status-line", "").isEmpty()) {
                    continue;
                }
                lines.add(line(player, line, map, favoriteLine));
            }
        }
        meta.lore(lines);
        if (model > 0) {
            meta.setCustomModelData(model);
        }
        if (glow) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        stack.setItemMeta(meta);
        return stack;
    }

    private Component line(Player player, String template, Map<String, String> map, String favoriteLine) {
        String rawFavorite = favoriteLine == null ? "" : favoriteLine;
        String rawStatus = map.getOrDefault("status-line", "");
        String marked = template.replace("{favorite}", "\u0000").replace("%favorite%", "\u0000")
                .replace("{status}", "\u0001");
        String applied = TextParser.apply(marked, map);
        if (player != null) {
            applied = PapiBridge.apply(player, applied);
        }
        applied = applied.replace("\u0000", rawFavorite).replace("\u0001", TextParser.apply(rawStatus, map));
        return TextParser.parse(applied);
    }

    private static boolean matches(WarpRecord warp, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }
        String query = search.toLowerCase(Locale.ROOT);
        return warp.name().toLowerCase(Locale.ROOT).contains(query)
                || warp.ownerName().toLowerCase(Locale.ROOT).contains(query);
    }

    private static boolean matchesClick(String configured, ClickType type) {
        if (configured == null || type == null) {
            return false;
        }
        String expected = configured.trim().toUpperCase(Locale.ROOT);
        String actual = type.name();
        return actual.equals(expected) || actual.endsWith("_" + expected);
    }

    private static Material material(String name, Material fallback) {
        Material material = Material.matchMaterial(name == null ? "" : name.trim());
        if (material == null || !material.isItem() || material.isAir()) {
            return fallback;
        }
        return material;
    }
}
