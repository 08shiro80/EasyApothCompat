# Easy Magic + Apotheosis Compat

A Forge mod for Minecraft 1.20.1 that fixes compatibility between [Apotheosis](https://www.curseforge.com/minecraft/mc-mods/apotheosis) and [Easy Magic](https://www.curseforge.com/minecraft/mc-mods/easy-magic) when both are installed together.

## The Problem

When Apotheosis and Easy Magic are installed together, Apotheosis completely replaces the enchanting table block with its own (`ApothEnchantBlock` / `ApothEnchantTile`). Easy Magic's mixins target vanilla's `EnchantmentTableBlockEntity` and fail to apply — all Easy Magic features (item slot, reroll button, enchantment previews) stop working in the Apotheosis table.

## Features

- **Item stays in table** — closing the Apotheosis enchanting GUI leaves the item inside the table instead of returning it to your inventory
- **Item rendering** — the stored item floats above the table with a bobbing animation
- **Book animation** — the enchanting table book animates correctly when you approach
- **Reroll button** — Easy Magic's reroll button works inside the Apotheosis enchanting screen
- **Safe break** — breaking the table while an item is stored drops the item correctly

## Requirements

| Mod | Version |
|-----|---------|
| Minecraft | 1.20.1 |
| Forge | 47.x |
| Apotheosis | 7.x (enchanting module must be enabled) |
| Easy Magic | 8.x |

## Installation

Drop `easyapothcompat-*.jar` into your `mods/` folder alongside Apotheosis and Easy Magic.

## Configuration

`config/easyapothcompat-common.toml` — generated on first launch.

| Key | Default | Description |
|-----|---------|-------------|
| `reroll.enableReroll` | `true` | Enable the reroll button |
| `reroll.lapisCost` | `1` | Lapis lazuli cost per reroll |
| `reroll.xpCost` | `0` | XP levels cost per reroll |

## Building

```bash
./gradlew build
# Output: build/libs/easyapothcompat-1.0.0.jar
```

Requires the Apotheosis and Easy Magic dev JARs in `libs/`.

## Technical Details

The mod works entirely through Mixins and Forge events — no core mod patches:

- `ApothEnchantTileMixin` — injects `IStoredItemTile` interface into `ApothEnchantTile`, adds NBT save/load for the stored item
- `ApothMenuItemStayMixin` — cancels `EnchantmentMenu.removed()` and moves the item into the tile instead of returning it to the player
- `BlockEntityUpdateMixin` — overrides `getUpdatePacket()` with a custom tag builder so the stored item is synced to the client
- `ApothMenuRerollMixin` — handles the reroll button click (`clickMenuButton(player, 4)`)
- `ApothEnchantTableRendererMixin` — renders the stored item floating above the table
- `ApothEnchantScreenMixin` / `ApothEnchantRenderMixin` — reroll button rendering and click detection
- `EasyApothCompatClient` — client tick handler that drives the book animation for `ApothEnchantTile`

## License

MIT
