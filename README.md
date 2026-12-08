# SimpleHomes

SimpleHomes is a Paper 1.21+ plugin that lets players save, list, delete, and teleport to multiple personal home locations. Player data is stored in per-player YAML files under `plugins/SimpleHomes/data/`.

## Features

- Multi-home support with tab completion for `/home` and `/delhome`.
- Configurable home limits with per-player permission overrides (`simplehomes.limit.<number>` and `simplehomes.limit.unlimited`).
- Configurable teleport warmup that cancels if the player moves a block or takes damage.
- Configurable teleport cooldown with bypass permissions.
- Per-player YAML storage (`plugins/SimpleHomes/data/<uuid>.yml`) and MiniMessage-formatted messages.

## Commands & Permissions

| Command | Description | Permission | Default |
| --- | --- | --- | --- |
| `/sethome [name]` | Set or update a home (defaults to `home`) | `simplehomes.sethome` | true |
| `/home [name]` | Teleport to a saved home (defaults to `home`) | `simplehomes.home` | true |
| `/delhome <name>` | Delete a saved home | `simplehomes.delhome` | true |
| `/homes` | List all saved homes | `simplehomes.homes` | true |
| `/simplehomes reload` | Reload `config.yml` | `simplehomes.admin` | op |

Additional permissions:

| Permission | Description | Default |
| --- | --- | --- |
| `simplehomes.limit.<number>` | Override the maximum number of homes for a player | none |
| `simplehomes.limit.unlimited` | Allow unlimited homes | op |
| `simplehomes.bypass.warmup` | Bypass teleport warmup | op |
| `simplehomes.bypass.cooldown` | Bypass teleport cooldown | op |

## Configuration

Default `config.yml`:

```yaml
# Default maximum number of homes per player.
# Can be overridden with permission simplehomes.limit.<number> or simplehomes.limit.unlimited.
default-max-homes: 3

# Seconds a player must stand still before teleporting. Set to 0 to disable.
warmup-seconds: 3

# Seconds a player must wait between home teleports. Set to 0 to disable.
cooldown-seconds: 10

# Messages support MiniMessage formatting.
messages:
  player-only: "<red>Only players can use this command.</red>"
  no-permission: "<red>You do not have permission to use this command.</red>"
  invalid-name: "<red>Home names may only contain letters, numbers, underscores, and hyphens (max 32 characters).</red>"
  home-set: "<green>Home '<white><name></white>' has been set.</green>"
  home-updated: "<green>Home '<white><name></white>' has been updated.</green>"
  home-limit-reached: "<red>You have reached your home limit (<limit>).</red>"
  home-not-found: "<red>Home '<white><name></white>' does not exist.</red>"
  home-deleted: "<green>Home '<white><name></white>' has been deleted.</green>"
  home-world-missing: "<red>The world for home '<white><name></white>' is not loaded.</red>"
  homes-empty: "<yellow>You have no saved homes.</yellow>"
  homes-list: "<green>Your homes (<count>/<limit>):</green> <white><homes></white>"
  teleport-warmup: "<yellow>Teleporting to '<white><name></white>' in <seconds> seconds. Do not move or take damage.</yellow>"
  teleport-already-warming: "<red>You already have a teleport in progress.</red>"
  teleport-cancelled-move: "<red>Teleport cancelled because you moved.</red>"
  teleport-cancelled-damage: "<red>Teleport cancelled because you took damage.</red>"
  teleport-success: "<green>Teleported to home '<white><name></white>'.</green>"
  teleport-failed: "<red>Teleport to '<white><name></white>' was cancelled.</red>"
  teleport-cooldown: "<red>You must wait <seconds> seconds before teleporting again.</red>"
  reload-success: "<green>SimpleHomes configuration reloaded.</green>"
  usage-delhome: "<red>Usage: /delhome <name></red>"
  usage-simplehomes: "<red>Usage: /simplehomes reload</red>"
```

## Requirements

- Paper or Purpur 1.21+
- Java 21+

## Support

If this plugin is useful to your server, you can donate via Bitcoin:
`bc1qs80pt6h38dfefuq058tmclzxmm9fmlzqqzmyqy`
