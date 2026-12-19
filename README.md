<p align="center"><img src=".github/icon.png" width="128" alt="RexPlayerWarps"></p>

# RexPlayerWarps

Player warps for Paper, Purpur, and Folia. A player creates a warp at their feet, other players pay to visit, and the price sits in that warp's bank until the owner collects it. Owners can pay to promote a warp to the top of the menu, and staff get locks, reports and cleanup tools.

<p>
  <img src="https://img.shields.io/badge/Minecraft-1.21%2B-62B47A?style=for-the-badge" alt="Minecraft 1.21+">
  <img src="https://img.shields.io/badge/Java-21-blue?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21">
</p>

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

## Requirements

- Java 21
- Paper, Purpur, or Folia 1.21+
- Vault is optional. Without it, free warps still work. Paid warps need Vault or `economy.mode: command`
- PlaceholderAPI is optional

## Install

1. Put the jar in `plugins/`
2. Restart
3. Edit `plugins/RexPlayerWarps/config.yml` and, if you want, `categories.yml`
4. Run `/rexplayerwarps reload`

Grant a warp limit, for example `rexplayerwarps.warps.3`, or players with `rexplayerwarps.create` still cannot create a warp.

## Commands

| Command | Permission |
|---|---|
| `/pwarp` | `rexplayerwarps.use` |
| `/pwarp <name>`, `/pwarp go <name>` | `rexplayerwarps.use` |
| `/pwarp create <name>` | `rexplayerwarps.create` and a `rexplayerwarps.warps.<n>` node |
| `/pwarp my`, `/pwarp edit <name>` | owner, or `rexplayerwarps.admin` |
| `/pwarp set <name> <field> [value]` | owner, or `rexplayerwarps.admin` |
| `/pwarp rename <name> <new>`, `/pwarp move <name>` | owner, or `rexplayerwarps.admin` |
| `/pwarp transfer <name> <player>` | owner, or `rexplayerwarps.admin` |
| `/pwarp delete <name>` | owner, or `rexplayerwarps.admin` |
| `/pwarp promote [name] [time]` | `rexplayerwarps.promote` |
| `/pwarp collect [name\|all]` | owner |
| `/pwarp favorite <name>`, `/pwarp rate <name> <1-5>` | `rexplayerwarps.use` |
| `/pwarp whitelist <name> <add\|remove\|list> [player]` | owner, or `rexplayerwarps.admin` |
| `/pwarp report <name> <reason>` | `rexplayerwarps.report` |
| `/pwarp admin <server\|lock\|unlock\|reports\|dismiss\|clearreports\|info\|unpromote\|purge>` | `rexplayerwarps.admin` |
| `/pwarp reload` | `rexplayerwarps.reload` |

`/pwarp` is short for `/rexplayerwarps`. `/rpwarp` works too.

## Documentation

The pages in [docs/](docs/index.md) drop into a Starlight site at `src/content/docs/rexplayerwarps/`. Paste `docs/sidebar.mjs` into the site sidebar.

Full docs: [https://docs.rexsystems.me/rexplayerwarps/](https://docs.rexsystems.me/rexplayerwarps/)

## License

Licensed under the [GNU Affero General Public License v3.0](LICENSE).
