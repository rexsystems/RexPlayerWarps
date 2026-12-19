---
title: Commands
description: /rexplayerwarps and the rpwarp and pwarp aliases.
sidebar:
  order: 1
---

The command is `/rexplayerwarps`. Aliases are `/rpwarp` and `/pwarp`. With no arguments, a player gets the menu and the console gets help.

## Players

| Command | What it does |
|---|---|
| `/pwarp` | Opens the menu |
| `/pwarp <name>` | Teleports to that warp, when `commands.name-shortcut` is on and the name is not a subcommand |
| `/pwarp go <name>` | Teleports to that warp. `visit` and `tp` work too |
| `/pwarp help` | Prints `messages.help`, and `messages.help-admin` for staff |
| `/pwarp create <name>` | Saves a warp at your feet. Charges `costs.create` |
| `/pwarp delete <name>` | Deletes that warp. Owners are blocked while the bank is above 0 |
| `/pwarp my` | Opens the list of your warps. Click one to edit it. `manage` works too |
| `/pwarp edit <name>` | Opens the editor for that warp |
| `/pwarp set <name> description <text>` | Replaces the description. The clear word stores an empty one |
| `/pwarp set <name> icon <material>` | Sets the menu icon |
| `/pwarp set <name> category <id>` | Sets a category from `categories.yml` |
| `/pwarp set <name> price <amount>` | Sets the visit price |
| `/pwarp set <name> access <public\|private\|whitelist>` | Sets who can visit |
| `/pwarp set <name> name <new>` | Same as `rename` |
| `/pwarp set <name> location` | Same as `move` |
| `/pwarp rename <name> <new>` | Renames the warp. Charges `costs.rename` |
| `/pwarp move <name>` | Moves the warp to where you stand. Charges `costs.move` |
| `/pwarp transfer <name> <player>` | Gives the warp, with its bank, to an online player who is under their limit |
| `/pwarp promote` | Shows the promotion tiers and how many slots are free |
| `/pwarp promote <name>` | Opens the promotion menu for that warp |
| `/pwarp promote <name> <time>` | Buys a tier from `promotions.tiers`, for example `6h` |
| `/pwarp list` | Lists warps you own, with access, price, visits, and bank |
| `/pwarp open [search]` | Opens the menu. Extra words become the search |
| `/pwarp favorite <name>` | Toggles your bookmark |
| `/pwarp rate <name> <1-5>` | Sets your rating. A second rate updates the same row |
| `/pwarp collect [name\|all]` | Pays you one warp bank, or all of them |
| `/pwarp whitelist <name> <add\|remove\|list> [player]` | Edits the whitelist |
| `/pwarp report <name> <reason>` | Reports a warp to staff |

## Staff

These need `rexplayerwarps.admin`. All of them except `server` work from the console.

| Command | What it does |
|---|---|
| `/pwarp admin server <name>` | Saves a server warp at your feet |
| `/pwarp admin lock <name> [reason]` | Hides the warp from players and blocks visits. The owner is told why |
| `/pwarp admin unlock <name>` | Lifts the lock |
| `/pwarp admin reports [page]` | Lists open reports |
| `/pwarp admin dismiss <id>` | Closes one report |
| `/pwarp admin clearreports <name>` | Closes every report on that warp |
| `/pwarp admin info <name>` | Owner, place, bank, rating, promotion, lock and reports |
| `/pwarp admin unpromote <name>` | Ends a promotion. Nothing is refunded |
| `/pwarp admin purge <days> [confirm]` | Shows, then with `confirm` deletes, warps whose owner has not joined for that many days |
| `/pwarp reload` | Reloads `config.yml` and re-reads `categories.yml`. Needs `rexplayerwarps.reload` |

A price or an unsafe spot is confirmed by clicking that warp again.
