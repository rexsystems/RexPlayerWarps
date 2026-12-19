---
title: Promotions
description: Players pay to put their warp at the top of the menu.
sidebar:
  order: 2
---

A promoted warp sits above every other warp in the menu, glows, and shows how long it has left. It is a money sink that players are happy to pay into, and it gives new warps a way to be found.

## Buying

Owners click **Promote** in the editor (`/pwarp my`, then the warp), or run:

```
/pwarp promote market 6h
```

`/pwarp promote` alone lists the tiers and how many slots are in use. Only public warps that are not locked can be promoted. Buying again while a promotion runs adds the time to the end.

## Settings

```yaml
promotions:
  enabled: true
  max-slots: 7
  max-duration: 7d
  pin-to-top: true
  glow: true
  broadcast: true
  tiers:
    1h: 500
    6h: 2500
    1d: 8000
```

- `max-slots` caps how many warps can be promoted at the same time. When it is full, buyers are told when the next slot frees up. Extending a running promotion never needs a free slot. 0 is no cap.
- `max-duration` caps how far ahead one warp can be promoted, so nobody buys a month in one go. Empty is no cap.
- `tiers` maps a duration (`s`, `m`, `h`, `d`, `w`, combined like `1d12h`) to a price.
- `broadcast` tells the server about each purchase.

The slot cap is checked again inside the database write, so two players buying the last slot at the same moment cannot both get it. The loser is refunded.

Staff can end a promotion with `/pwarp admin unpromote <name>`. Nothing is refunded. Server warps cannot be promoted, and `server-warps.pin-to-top` puts them right under the promoted ones.
