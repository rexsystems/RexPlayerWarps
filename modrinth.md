# RexPlayerWarps

Player warps for Paper, Purpur, and Folia. Create a warp where you stand, set who can use it, and let visitors pay into that warp's bank. You collect the balance later, including visits that happened while you were offline.

**Java 21. Paper, Purpur, or Folia 1.21+.** Vault and PlaceholderAPI are optional.

## Features

- **Paid promotions:** owners pay to put a warp at the top of the menu for a set time. Tiers, a cap on running promotions, a cap on time bought ahead, glow, and a server announcement are all in the config
- **Editor menu:** `/pwarp my` lists your warps. Change the icon from the item in your hand, type a new description, price or name, cycle access and category, move the warp, collect the bank, promote, or delete, all from the menu
- **Fast travel:** `/pwarp <name>` or `/pwarp go <name>` teleports straight there
- Create a warp with a name, description, icon, category, price, and access: public, private, or whitelist
- Menu search by warp name or owner name, plus recent visits and favorites
- Sort cycle from `sorts` in `config.yml`. Promoted warps come first, then server warps
- **Fair numbers:** repeat visits by one player inside a window do not count, owners cannot rate their own warp, and a player has to visit before rating
- Visitors pay when the teleport delay finishes. The warp stores the money, including while the owner is offline. Owners get a message on each visit and a reminder on join
- Teleport cooldown, plus bypass permissions for cooldown, delay, fees and prices
- Fees for creating, renaming and moving warps
- Rename, move, and transfer a warp with its bank to another player
- **Staff tools:** server warps, locks with a reason, player reports with instant staff alerts, warp info, and a purge for warps of players who left. All but server warps work from the console
- Unsafe spots and prices ask for a second click. Moving, damage, or quitting during the delay cancels without taking money
- If the teleport fails after payment, the visitor is refunded
- SQLite by default, MySQL optional. Database work runs off the region thread. Upgrading from 1.0 keeps every warp
- PlaceholderAPI leaderboards: most visited, best rated, most favorited, and newest warps
- Warp limit is the highest `rexplayerwarps.warps.<n>` the player has

## Commands

| Command | Description |
|---|---|
| `/pwarp` | Open the menu |
| `/pwarp <name>` or `/pwarp go <name>` | Teleport to a warp |
| `/pwarp create <name>` | Create a warp at your feet |
| `/pwarp my` | Your warps, with an editor for each |
| `/pwarp set <name> <field> [value]` | Change description, icon, category, price, access, name, or location |
| `/pwarp rename <name> <new>` / `move <name>` / `transfer <name> <player>` | Rename, move, or give away a warp |
| `/pwarp promote [name] [time]` | See tiers, or buy a promotion |
| `/pwarp collect [name\|all]` | Take the warp bank |
| `/pwarp favorite <name>` / `rate <name> <1-5>` | Bookmark or rate |
| `/pwarp whitelist <name> <add\|remove\|list> [player]` | Edit the whitelist |
| `/pwarp report <name> <reason>` | Report a warp to staff |
| `/pwarp admin ...` | Server warps, locks, reports, info, unpromote, purge |
| `/pwarp reload` | Reload the config |

Aliases: `/rexplayerwarps`, `/rpwarp`

## Permissions

| Permission | Default | Description |
|---|---|---|
| `rexplayerwarps.use` | true | Open the menu, teleport, favorite, rate, and list |
| `rexplayerwarps.create` | true | Create a warp. A `rexplayerwarps.warps.<n>` node still sets the limit |
| `rexplayerwarps.promote` | true | Promote your own public warps |
| `rexplayerwarps.report` | true | Report a warp |
| `rexplayerwarps.notify` | op | Hear about new reports |
| `rexplayerwarps.reload` | op | Reload the plugin |
| `rexplayerwarps.admin` | op | Edit, delete, lock, and visit any warp, server warps, reports, purge |
| `rexplayerwarps.bypass.cooldown` | op | Skip the teleport cooldown |
| `rexplayerwarps.bypass.delay` | false | Skip the countdown |
| `rexplayerwarps.bypass.costs` | false | No fees for create, rename, move, promote |
| `rexplayerwarps.bypass.price` | false | Visit paid warps for free |
| `rexplayerwarps.warps.<n>` | false | Allows `<n>` warps. The highest matching node is the limit |

Documentation: https://docs.rexsystems.me/rexplayerwarps/
