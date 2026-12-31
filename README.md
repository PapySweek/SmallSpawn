<p align="center"><img src="logo.png" alt="SmallSpawn"></p>

# SmallSpawn

A small Minecraft plugin that manages your server's spawn, and nothing else.

- `/spawn` takes players to the spawn
- New players start at the spawn
- Players without a bed or respawn anchor respawn there after dying

## Install

1. Download the jar from the [latest release](https://github.com/PapySweek/SmallSpawn/releases/latest).
2. Put it in your server's `plugins` folder. If you are upgrading, delete the old jar.
3. Restart the server.
4. Stand where you want the spawn and run `/setspawn`.

## Compatibility

Works on Paper, from Minecraft 1.16.5. Each build is tested on real servers:

| Minecraft | Test |
|---|---|
| 1.16.5, 1.20.6, 1.21.11 | Full: a bot joins, uses the commands, dies and respawns |
| 26.3 | Startup and console only |

It only uses the Spigot API, so it should also run on Spigot, but that is not tested. Folia is not supported.

For older servers, see the [1.x versions on SpigotMC](https://www.spigotmc.org/resources/smallspawn.81324/history).

## Commands and permissions

| Command | Permission | Default |
|---|---|---|
| `/spawn` | none | everyone |
| `/setspawn` | `smallspawn.setspawn` | operators |

## Configuration

`plugins/SmallSpawn/spawn.yml` is created on first start. Changes apply immediately, no restart needed.

```yaml
spawn:
  world: world
  x: 0.5
  y: 64.0
  z: 0.5
  yaw: 180.0
  pitch: 0.0
respawn:
  # false: always respawn at the spawn, even with a bed
  useBed: true
messages:
  # Color codes use &. Set to '' to send nothing.
  teleportedSpawn: '&6You have been teleported to the spawn'
  definedSpawn: '&6You have defined a new server spawn point'
```

## Build

With Java 21: `./gradlew build`. The jar is created in `build/libs`.

To publish a release, update the version in `build.gradle` and `CHANGELOG.md`, then push a matching tag such as `v2.0.0` or create the release on GitHub. The jar is added once the tests pass.

## License

[MIT](LICENSE)
