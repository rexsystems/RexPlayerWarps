---
title: Menu
description: Rows, filler, warp slots, and buttons.
sidebar:
  order: 5
---

```yaml
gui:
  rows: 6
  title: "<dark_gray>Warps <gray>({page}/{pages})"
  favorite-glow: true
  clicks:
    teleport: LEFT
    favorite: RIGHT
  filler:
    material: GRAY_STAINED_GLASS_PANE
    name: " "
    lore: []
    custom-model-data: 0
    glow: false
  warp-slots: [10, 11, 12]
  buttons:
    close:
      slot: -1
      material: BARRIER
      name: "<red>Close"
      lore: []
      custom-model-data: 0
      glow: false
```

`rows` is clamped to 1-6, so the inventory is 9, 18, 27, 36, 45, or 54 slots. Slots outside that inventory are ignored.

`filler.material` of `AIR`, or a name that is not an item, skips the filler. `custom-model-data` of 0 does not set a model. `glow: true` adds an enchantment and hides it.

`warp-slots` are where warp icons go, in order, skipping any slot used by a visible button. The page size is how many of those slots are left.

Buttons:

| Id | Default job |
|---|---|
| `previous` / `next` | Change page |
| `sort` | Next key in `sorts` |
| `search` | Close the menu and wait for chat |
| `recent` | Toggle warps you have visited |
| `favorites` | Toggle bookmarked warps |
| `category` | Cycle All, then each category |
| `my-warps` | Open the list of your own warps |
| `close` | Close the menu |

`slot: -1` does not place the button. The default close button is hidden that way. Clicks in the player's own inventory are not cancelled, except shift-click, which would otherwise push items into the menu. A click outside the window is not cancelled.

`gui.clicks.teleport` and `gui.clicks.favorite` are Bukkit click names such as `LEFT` and `RIGHT`. Shift-click matches the same button (`SHIFT_LEFT` counts as `LEFT`), except on a warp you can edit, where shift-click opens the editor.

Promoted warps come first, then server warps, then the rest in the chosen sort. Promoted warps glow when `promotions.glow` is on. `messages.warp-name-promoted`, `warp-name-server`, and `warp-name-locked` replace `warp-name` for those. A `{status}` line in `warp-lore` shows `messages.status-promoted`, `status-server`, or `status-locked`, and is left out for ordinary warps.

`favorite-glow` enchants a warp icon the viewer has bookmarked.

The search button tells the player to type a warp name or an owner name. That one chat message is cancelled so it is not broadcast. Other chat is left alone. A command clears the waiting state without being cancelled. The word in `search-cancel` clears the filter.

## Your warps, the editor, and promotions

`manage-gui`, `edit-gui`, and `promote-gui` work the same way: `rows`, `title`, and `buttons` with `slot`, `material`, `name`, `lore`, `custom-model-data`, and `glow`. The filler from `gui.filler` is used in all of them.

`manage-gui` lists your warps in every row but the last. Its buttons are `back`, `previous`, `next`, `create` (prints how to make one), and `collect-all`. `messages.manage-lore` is the lore of each warp there.

`edit-gui` buttons are `info` (shows the warp's own icon), `teleport`, `icon`, `description`, `price`, `access`, `category`, `rename`, `move`, `collect`, `promote`, `delete`, and `back`. Any warp token works in their text, plus `{balance}`, `{promoted}`, `{category-name}`, `{category-next}`, and `{access-next}`. Delete needs a shift-click. Description, price, and rename close the menu and read the next chat line. The `search-cancel` word leaves the value as it was.

`promote-gui` puts one `tier-item` per entry in `promotions.tiers` into `tier-slots`, in order. `{time}`, `{price}`, `{ends}`, `{used}`, `{max}`, and `{next}` work in its text.
