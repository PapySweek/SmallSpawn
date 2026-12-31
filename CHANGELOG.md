# Changelog

## 2.0.0

Same features as before, rewritten and tested on current servers. Needs Minecraft 1.16.5 or newer.

**Fixed**

- Players with a bed or a respawn anchor now respawn there. Set `respawn.useBed: false` to always use the spawn, as in 1.x.
- `/setspawn` no longer overwrites manual edits made to `spawn.yml` while the server is running.
- `/smallspawn:setspawn` now works.
- A missing world or message no longer causes errors, and a broken `spawn.yml` is never overwritten.

**Changed**

- On a new install, the default spawn is the world's own spawn point instead of 0, 0.

**Upgrading from 1.x**: stop the server, replace the old jar, start again. Your `spawn.yml` is kept as is.
