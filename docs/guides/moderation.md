---
title: Moderation
description: Server warps, locks, reports, and cleaning up warps of players who left.
sidebar:
  order: 3
---

## Server warps

`/pwarp admin server spawn` saves a warp at your feet that belongs to the server. It shows `server-warps.owner-name` as the owner, never counts toward anyone's limit, has no bank, and sits near the top of the menu when `server-warps.pin-to-top` is on. Edit it like any other warp. A price on a server warp is a plain fee.

## Locks

`/pwarp admin lock market Scam shop` hides the warp from everyone but its owner and staff, and blocks visits. The owner sees the reason in the menu and gets a message if online. `/pwarp admin unlock market` lifts it. Locked warps cannot be promoted and leave every leaderboard.

## Reports

Players run `/pwarp report <name> <reason>`. Each player can have one open report per warp, cannot report their own, and waits `reports.cooldown-seconds` between reports. Staff with `rexplayerwarps.notify` get a message right away.

- `/pwarp admin reports` lists them, newest last, 8 to a page
- `/pwarp admin info <name>` shows the warp, including how many reports are open
- `/pwarp admin dismiss <id>` closes one
- `/pwarp admin clearreports <name>` closes all on a warp

Deleting a warp removes its reports.

## Purging warps of players who left

```
/pwarp admin purge 60
/pwarp admin purge 60 confirm
```

The first command only counts. The second deletes warps whose owner has not joined for 60 days. Warps with money in the bank and warps with a running promotion are always kept, and so are owners the server has no record of. Server warps are never touched.

## Fair numbers

- `visits.repeat-window-minutes` stops one player from farming a warp up the visits sort. Their repeat visits inside the window still teleport, they just do not count.
- `visits.count-owner: false` keeps owners from counting their own visits.
- `ratings.require-visit` means a player has to visit before rating, and `ratings.owner-can-rate: false` blocks rating your own warp.
