---
title: Placeholders
description: Counts, banks, leaderboards, and single warps for PlaceholderAPI.
sidebar:
  order: 3
---

These register when PlaceholderAPI is already installed at enable. They read the in-memory warp list, not the database. Until storage has finished loading they are empty.

## The player

| Placeholder | Description |
|---|---|
| `%rexplayerwarps_count%` | How many warps that player owns |
| `%rexplayerwarps_bank%` | Sum of their warp banks, using `number-format` |
| `%rexplayerwarps_limit%` | Highest `rexplayerwarps.warps.<n>` for an online player. Offline lookups return `0` |

## The server

| Placeholder | Description |
|---|---|
| `%rexplayerwarps_total%` | Public warps that are not locked |
| `%rexplayerwarps_promoted_count%` | Promotions running now |

## Leaderboards

`%rexplayerwarps_top_<board>_<place>_<field>%`

- `<board>` is `visits`, `rating`, `favorites`, or `newest`
- `<place>` starts at 1
- `<field>` is `name`, `owner`, or `value`

For example, `%rexplayerwarps_top_visits_1_name%` and `%rexplayerwarps_top_visits_1_value%` give the most visited warp and its visits. Only public warps that are not locked are ranked. The boards are rebuilt at most every 30 seconds, so they are cheap to show on a hologram. An empty place prints `messages.top-empty`.

## One warp

`%rexplayerwarps_warp_<name>_<field>%`, where `<field>` is `visits`, `rating`, `owner`, `price`, `favorites`, `category`, or `promoted`.

Inside `config.yml`, menu and message tokens use braces, such as `{warp}` and `{player}`. Those are not PlaceholderAPI identifiers. External placeholders in a message are resolved when PlaceholderAPI is present.
