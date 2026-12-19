---
title: Permissions
description: Use, create, promote, staff, bypass, and the warp limit nodes.
sidebar:
  order: 2
---

| Permission | Default | Description |
|---|---|---|
| `rexplayerwarps.use` | true | Open the menu, teleport, list, favorite, rate, and collect your own bank |
| `rexplayerwarps.create` | true | Create a warp. Editing a warp you own does not need this node |
| `rexplayerwarps.promote` | true | Pay to promote your own public warps |
| `rexplayerwarps.report` | true | Report a warp to staff |
| `rexplayerwarps.notify` | op | Get a message when someone reports a warp |
| `rexplayerwarps.reload` | op | `/rexplayerwarps reload` |
| `rexplayerwarps.admin` | op | Edit or delete any warp, visit private and locked warps, make server warps, lock, purge, and handle reports. Includes `notify` |
| `rexplayerwarps.bypass.cooldown` | op | Skip `teleport.cooldown-seconds` |
| `rexplayerwarps.bypass.delay` | false | Teleport without the countdown |
| `rexplayerwarps.bypass.costs` | false | Create, rename, move, and promote for free |
| `rexplayerwarps.bypass.price` | false | Visit paid warps for free. The owner gets nothing for those visits |
| `rexplayerwarps.warps.<n>` | false | The player may own `<n>` warps |

The limit is the highest `<n>` among granted nodes that match `rexplayerwarps.warps.<n>` exactly. `rexplayerwarps.warps.3` and `rexplayerwarps.warps.10` allow 10. `rexplayerwarps.warps.4.extra` is ignored. Nodes are compared without case sensitivity.

`plugin.yml` registers `rexplayerwarps.warps.1`, `.3`, `.5`, and `.10` so they show up in permission editors. Any other positive number works without being listed there. You still have to grant it. A player with only `rexplayerwarps.create` has a limit of 0.

`rexplayerwarps.admin` does not raise the limit. Give that account a `warps.<n>` node as well if they should create player warps. Server warps never count toward a limit.
