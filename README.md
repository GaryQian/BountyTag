# BountyTag

A Paper/Spigot plugin that displays each player's inventory value as a bounty on their name tag.

## Requirements

- Java 21
- Paper 1.21.1 or compatible Spigot fork

## Build

```bash
mvn package
```

The plugin JAR is written to `target/BountyTag-2.0.0.jar`.

## Install

1. Copy the built JAR into your server's `plugins/` folder.
2. Start or restart the server.
3. Edit `plugins/BountyTag/config.yml` to set item values and options.

## Commands

| Command | Permission | Description |
|---------|------------|-------------|
| `/bounty` | `bountytag.bounty` (default: everyone) | Show your current inventory bounty |
| `/retag` | `bountytag.retag` (default: op) | Force a full bounty recalculation |

## Configuration

Item values are defined under `values:` using [Material](https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Material.html) names instead of legacy numeric IDs.

The optional `unstuck` section can teleport players who are stuck inside configured blocks. It is disabled by default.

## Changes in 2.0.0

- Targets Paper API 1.21.1 and Java 21
- Replaces deprecated TagAPI with scoreboard team prefixes
- Removes the private LevelSystem dependency
- Uses Material names in config instead of legacy item IDs
- Uses Adventure API components for chat messages
- Makes the unstuck teleport configurable and off by default
