package me.rexsystems.rexPlayerWarps.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;

public final class WarpMenuHolder implements InventoryHolder {

    public enum Kind {
        BROWSER,
        MANAGE,
        EDIT,
        PROMOTE
    }

    private final Kind kind;
    private final long context;
    private Inventory inventory;
    private final Map<Integer, Long> warps = new HashMap<>();
    private final Map<Integer, String> buttons = new HashMap<>();

    public WarpMenuHolder() {
        this(Kind.BROWSER, 0L);
    }

    public WarpMenuHolder(Kind kind, long context) {
        this.kind = kind;
        this.context = context;
    }

    public Kind kind() {
        return kind;
    }

    /** The warp an edit or promote menu is about. 0 for the browser and the list of own warps. */
    public long context() {
        return context;
    }

    public void inventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void warp(int slot, long id) {
        warps.put(slot, id);
    }

    public Long warp(int slot) {
        return warps.get(slot);
    }

    public void button(int slot, String id) {
        buttons.put(slot, id);
    }

    public String button(int slot) {
        return buttons.get(slot);
    }
}
