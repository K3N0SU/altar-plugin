# AltarPlugin

A Paper plugin for item altars. An admin captures any item in a small GUI, gives it a name and a
recipe in chat, and places it in the world. The altar shows up as a floating, spinning item with a
hologram above it listing the recipe. Players right-click it; if they carry the ingredients, those
are taken and they get the item. The altar then goes on a cooldown that is shared by everyone and
shown on the hologram as a live countdown.

![Claim flow and default hologram layout](docs/altar-overview.png)

## Features

- Captures the full item: display name, lore, enchantments, attributes, custom model data, trims,
  container contents and data added by other plugins (stored with Paper's item serialization).
- Recipes typed in chat as `MATERIAL xAMOUNT, MATERIAL xAMOUNT`. Duplicate materials are merged
  and the parser tells you which entry is wrong.
- Per placed altar cooldown, shared by all players, with a per-altar override and a configurable
  default.
- Per-altar title colour: a named colour, hex, a gradient or rainbow.
- Holograms through DecentHolograms when it is installed, or vanilla text display entities
  otherwise.
- The same altar can be placed any number of times; each copy keeps its own cooldown.
- `moveTo` picks up the nearest placed altar and rebuilds it where you are looking, keeping its
  cooldown (also across worlds).
- Altar entities cannot be damaged, and stray altar entities (for example after a crash) are
  removed when their chunk's entities load.
- Every message is configurable with MiniMessage formatting.

## Requirements

- Paper 1.21.x (compiled against the Paper 1.21.11 API)
- Java 21
- Optional: [DecentHolograms](https://github.com/DecentSoftware-eu/DecentHolograms). Without it
  the plugin uses vanilla text display entities.

## Installation

1. Download or build `AltarPlugin-<version>.jar`.
2. Put it in the server's `plugins/` folder.
3. Start the server once to generate `plugins/AltarPlugin/config.yml`.
4. Edit the config if needed and run `/altarplugin reload`.

## Usage

Create an altar with `/altarplugin createaltar [name]`:

1. A GUI opens. Put the reward item in the middle slot (shift-clicking from your inventory works).
2. Click confirm. The item is captured and handed back to you.
3. Type a name in chat, unless you passed one to the command. Names must match
   `creation.name-pattern`.
4. Type the recipe, for example `REDSTONE_BLOCK x10, DIAMOND_BLOCK x10`.
5. Type a title colour (`red`, `#ff5555`, `#ff5555:#aa0000`, `rainbow`), or `skip` for the
   default.

Type `cancel` at any point to stop. Then place it with `/altarplugin placealtar <name>`. It is
placed on top of the block you are looking at, or at your feet if no block is in range.

Title colours accepted by `settitlecolor` and the creation prompt:

| Input | Result |
| --- | --- |
| `red`, `gold`, `light_purple` | that named colour |
| `#ff5555` or `ff5555` | that hex colour |
| `#ff5555:#aa0000` | gradient between the two |
| `gold:red:dark_red` | gradient through all of them |
| `rainbow` | rainbow |
| `<gradient:#00ff87:#0068ff>` | any MiniMessage tag, used as is |
| `default`, `reset`, `clear`, `none`, `skip` | removes the override |

## Commands and permissions

The command is `/altarplugin`, with aliases `/altar`, `/altars` and `/ap`. Every subcommand
requires `altarplugin.admin`.

| Command | Description |
| --- | --- |
| `/altarplugin createaltar [name]` | Capture an item and create an altar (player only) |
| `/altarplugin placealtar <name>` | Place an altar where you are looking (player only) |
| `/altarplugin moveTo [radius]` | Move the nearest placed altar within `radius` (default 10) to where you are looking |
| `/altarplugin removeplaced [radius]` | Remove the nearest placed altar within `radius` (default 5) |
| `/altarplugin deletealtar <name>` | Delete an altar definition and every placed copy |
| `/altarplugin setcooldown <name> <seconds\|default>` | Set the altar's cooldown, or go back to the config default |
| `/altarplugin settitlecolor <name> <colour\|default>` | Set or clear the altar's title colour |
| `/altarplugin resetcooldown [radius\|all]` | Clear the cooldown of the nearest placed altar (default 5 blocks) or of all of them |
| `/altarplugin give <name> [player]` | Give the altar's reward item to yourself or another player |
| `/altarplugin list` | List saved altars |
| `/altarplugin info <name>` | Show an altar's item, cooldown, title colour, recipe and placed count |
| `/altarplugin cancel` | Cancel your altar creation |
| `/altarplugin reload` | Reload `config.yml` and `altars.yml` and redraw the placed altars |
| `/altarplugin help` | Show the command list |

Radius arguments must be positive numbers and are capped at 256. Cooldowns are clamped to
0 through 315360000 seconds (ten years).

| Permission | Default | Description |
| --- | --- | --- |
| `altarplugin.admin` | op | All `/altarplugin` subcommands |
| `altarplugin.use` | everyone | Claiming items from a placed altar |

## Configuration

`plugins/AltarPlugin/config.yml`. All text values are
[MiniMessage](https://docs.advntr.dev/minimessage/format.html).

### altar

| Key | Default | Description |
| --- | --- | --- |
| `default-cooldown-seconds` | `1800` | Cooldown for altars without their own (`setcooldown`) |
| `consume-ingredients` | `true` | Remove the recipe items from the player on a claim |
| `drop-if-inventory-full` | `true` | Drop the reward on the ground when the inventory is full. When `false` the claim is refused and nothing is taken |
| `include-offhand` | `false` | Count and consume items in the off-hand slot too |
| `claim-broadcast-radius` | `0` | Send `claim-broadcast` to other players within this many blocks. `0` disables it |
| `effects.claim-sound` | `block.beacon.activate` | Sound played at the altar on a claim. `""` disables it |
| `effects.claim-sound-volume` | `1.0` | Volume of the claim sound |
| `effects.claim-sound-pitch` | `1.2` | Pitch of the claim sound |
| `effects.deny-sound` | `block.note_block.bass` | Sound played to the player when a claim is refused. `""` disables it |
| `effects.deny-sound-volume` | `1.0` | Volume of the deny sound |
| `effects.deny-sound-pitch` | `0.6` | Pitch of the deny sound |
| `effects.claim-particles` | `true` | Spawn enchant and end rod particles on a claim |
| `interaction.width` | `1.0` | Width of the clickable hitbox (minimum 0.1) |
| `interaction.height` | `1.0` | Height of the clickable hitbox (minimum 0.1) |
| `item-display.y-offset` | `1.0` | Height of the floating item above the anchor |
| `item-display.scale` | `0.7` | Size of the floating item |
| `item-display.billboard` | `FIXED` | `FIXED`, `VERTICAL`, `HORIZONTAL` or `CENTER` |
| `item-display.glow` | `false` | Give the item a glow outline |
| `item-display.glow-color` | `#FFAA00` | Glow colour, `RRGGBB` or `AARRGGBB` hex |
| `item-display.block-light` | `-1` | Forced block light 0-15, `-1` uses the world light |
| `item-display.sky-light` | `-1` | Forced sky light 0-15, `-1` uses the world light |
| `item-display.view-range` | `1.0` | Render distance multiplier |
| `item-display.spin.enabled` | `true` | Rotate the item |
| `item-display.spin.degrees-per-second` | `40.0` | Rotation speed |

### hologram

| Key | Default | Description |
| --- | --- | --- |
| `provider` | `AUTO` | `AUTO` (DecentHolograms if installed, else text displays), `DECENT_HOLOGRAMS`, or `TEXT_DISPLAY` |
| `y-offset` | `1.9` | Height of the bottom hologram line above the anchor |
| `line-height` | `0.3` | Line spacing used to position DecentHolograms holograms. Keep it equal to DecentHolograms' own line height |
| `update-interval-ticks` | `20` | How often holograms and the countdown refresh |
| `pretty-item-names` | `true` | Show `Redstone Block` instead of `REDSTONE_BLOCK` |
| `text-display.billboard` | `CENTER` | Billboard mode for the text display backend |
| `text-display.see-through` | `false` | Text visible through blocks |
| `text-display.text-shadow` | `true` | Draw a shadow behind the text |
| `text-display.scale` | `1.0` | Text size |
| `text-display.view-range` | `1.0` | Render distance multiplier |
| `text-display.background` | `#40000000` | Background colour as `AARRGGBB` hex, or `none` |
| `lines.on-cooldown` | `<red><bold>ON COOLDOWN</bold>` | Top line while on cooldown |
| `lines.cooldown-timer` | `<red><time>` | Countdown line. `<time>` is the remaining time |
| `lines.show-ready-line` | `true` | Show the ready line when the altar can be claimed |
| `lines.ready` | `<green><bold>READY</bold>` | Top line when the altar can be claimed |
| `lines.show-title` | `true` | Show the title line |
| `lines.title` | `<color><bold><item></bold>` | Title line. `<color>` is the altar's title colour, `<item>` the reward name, `<amount>` its stack size, `<name>` the altar's saved name |
| `lines.default-title-color` | `<gradient:#ffd700:#ff8c00>` | Title colour for altars without their own |
| `lines.keep-item-name-colors` | `false` | Keep the colours of a custom item name instead of applying the title colour |
| `lines.show-recipe-header` | `true` | Show the recipe header line |
| `lines.recipe-header` | `<gray>Recipe` | Recipe header line |
| `lines.ingredient` | `<white><amount>x <yellow><item>` | One line per ingredient |
| `lines.show-spacer` | `false` | Add a spacer line at the bottom |
| `lines.spacer` | `" "` | Spacer line content |

### creation

| Key | Default | Description |
| --- | --- | --- |
| `timeout-seconds` | `180` | Drop an unfinished creation after this many idle seconds. `0` disables it |
| `gui-title` | `<dark_gray>Altar » <gray>Place your item` | Title of the capture GUI |
| `name-pattern` | `[A-Za-z0-9_-]{1,32}` | Regular expression altar names must match |
| `max-recipe-ingredients` | `9` | Maximum number of different ingredients in a recipe |

### placement

| Key | Default | Description |
| --- | --- | --- |
| `target-block-range` | `6` | Place on the block you look at within this range. `0` always uses your own position |
| `center-on-block` | `true` | Snap the altar to the centre of the block |
| `minimum-spacing` | `1.0` | Refuse to place or move an altar this close to another one. `0` disables it |

### messages

Every message can be changed. Placeholders available in each:

| Key | Placeholders |
| --- | --- |
| `prefix` | prepended to every plugin message |
| `no-permission`, `players-only`, `unknown-subcommand`, `not-creating`, `reloaded` | none |
| `usage` | `<usage>` |
| `player-not-found` | `<player>` |
| `already-creating`, `creation-cancelled`, `creation-timed-out`, `creation-no-item`, `creation-item-captured`, `creation-item-returned` | none |
| `creation-name-invalid` | `<pattern>` |
| `creation-name-taken`, `creation-name-set` | `<name>` |
| `creation-recipe-prompt`, `creation-recipe-format`, `creation-recipe-format-reminder` | none |
| `creation-recipe-invalid` | `<error>` |
| `creation-color-prompt`, `creation-color-format`, `creation-cancel-hint` | none |
| `creation-color-invalid` | `<input>` |
| `creation-complete` | `<name>` |
| `altar-not-found` | `<name>` |
| `altar-deleted` | `<name>`, `<count>` |
| `altar-placed`, `altar-moved` | `<name>`, `<x>`, `<y>`, `<z>` |
| `altar-place-too-close` | `<distance>` |
| `placed-removed` | `<name>` |
| `placed-none-nearby` | `<radius>` |
| `cooldown-reset` | `<count>` |
| `list-header` | `<count>` |
| `list-entry` | `<name>`, `<recipe>` |
| `list-empty` | none |
| `info-header` | `<name>` |
| `info-item` | `<item>` |
| `info-cooldown` | `<cooldown>` |
| `info-placed` | `<count>` |
| `info-recipe` | `<recipe>` |
| `info-title-color` | `<preview>`, `<color>` |
| `cooldown-set` | `<name>`, `<cooldown>` |
| `title-color-set` | `<name>`, `<color>`, `<preview>` |
| `title-color-cleared` | `<name>`, `<preview>` |
| `title-color-invalid` | `<input>` |
| `item-given` | `<name>`, `<player>` |
| `claim-success` | `<item>` |
| `claim-missing-items` | `<missing>` |
| `claim-on-cooldown` | `<time>` |
| `claim-inventory-full` | none |
| `claim-broadcast` | `<player>`, `<item>` |

### Data files

| File | Contents |
| --- | --- |
| `altars.yml` | Altar definitions: reward item, recipe, cooldown override and title colour |
| `placed-altars.yml` | Placed altars: world, position, entity ids and the current cooldown |

## Building from source

```
./gradlew build
```

The jar is written to `build/libs/AltarPlugin-<version>.jar`. `./gradlew dist` copies it to
`dist/AltarPlugin-<version>.jar`. Unit tests run as part of `build`.

## License

MIT. See [LICENSE](LICENSE).
