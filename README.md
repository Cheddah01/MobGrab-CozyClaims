# MobGrab — CozyClaims fork

This fork adds owner-only mob pickup protection using the public CozyClaims API.
Current fork version: **2.1.3-cozyclaims.5** — one JAR for Paper 26.2 and 26.3.

A PaperMC plugin that lets players pick up mobs as items and place them back down — full
entity state preserved (health, equipment, trades, name, variant, age, …). Includes a
villager/mob preset engine.

- **Website:** https://thconman.github.io/MobGrab/
- **Requires:** Java 25 and the **public standalone CozyClaims** plugin exposing
  `CozyClaimsApi` / `ClaimView` (integration targets public CozyClaims 1.65.4 on
  Paper 26.2). This fork now compiles against Paper 26.2 build 117; the same
  compiled classes are tested against Paper 26.3 build 40 alpha. Use a public
  CozyClaims build compatible with your server.

## Features

- **Sneak + right-click** a mob → it becomes a head item; **right-click a block** to place it back.
- **All living mobs** supported, each with a custom head texture (camel husk, parched,
  mannequin, nautilus, …; plus the **sulfur cube** automatically on 26.2 servers).
- **Fireproof mob items** (optional) so a pocketed mob survives fire/lava like netherite —
  toggle live from the admin GUI.
- **Admin GUI** (`/mobgrab gui`) with category filters, search-by-page, and bulk enable/disable.
- **Region protection**: respects WorldGuard / GriefPrevention / PlotSquared, plus a custom
  WorldGuard **`mob-grab`** flag to disable grabbing in specific regions.
- **Per-world disable**, per-mob permissions, RoseStacker stacks, Geyser/Floodgate (Bedrock)
  form GUI, and a preset engine for custom villagers/mobs.

## CozyClaims protection

- Both the player and the mob must be in wilderness or claims owned by that player.
- Other people's claims, admin claims, and ownerless claims deny pickup, including
  reaching across a claim boundary. Trusted members and operators do not bypass
  the owner-only rule; `mobgrab.bypass.protection` affects only other region hooks.
- Cancelled interaction events cannot remove mobs. Missing, unavailable, or failed
  claim lookups deny pickup. CozyClaims is a required dependency at startup.
- The API connection refreshes when CozyClaims is hot-reloaded with a replacement
  classloader. Pickup stays blocked while CozyClaims is disabled or unavailable.
- Mob placement, configuration, presets, and existing mob items are unchanged.
- `/mobgrab update` is disabled to prevent replacing this fork with an unprotected
  upstream release. Install reviewed builds from this fork manually.

Stop the server, replace the existing MobGrab JAR (keep only one), and restart.
The original public CozyClaims plugin needs no code changes.

The adapter calls only the public API through reflection because there is no
public CozyClaims Maven artifact configured for this project. No CozyClaims JAR,
private server data, or API implementation is bundled in the build.

## Pickup troubleshooting

Run `/mobgrab debugpickup <player>` as an administrator, have the online player
attempt one pickup, then read `[pickup-debug]` in the console. Tracing expires
after 60 seconds or 10 records and changes no permissions. It reports missing
permission nodes, disabled mobs/worlds, claim API/ownership failures, the blocking
region integration, a full inventory, cooldowns, errors, or successful pickup.
The command works from console too. Use the actual outcome before changing claim
settings or granting any bypass.

`You don't have permission to do that here.` is CozyClaims' interaction denial,
before MobGrab handles the click. In `/claim settings`, Disabled **Containers**
also blocks animal interactions, and Disabled **Villager Trading** blocks villager
interactions, including the owner. Use **Members Only** to allow the owner while
keeping visitors restricted. MobGrab still enforces its separate owner-only rule.

`You can only pick up mobs in wilderness or claims you own. Claim protection must
be online.` comes from MobGrab's ownership/API check. Check both player and mob
locations and that CozyClaims is enabled. Version `2.1.3-cozyclaims.3` fixes a stale
API connection after CozyClaims is hot-reloaded while MobGrab stays enabled.

## Build

Requires JDK 25. The Gradle wrapper is included.

```bash
./gradlew build                                   # -> build/libs/MobGrab.jar
./gradlew build -PpluginDir=/path/to/server/plugins   # build straight into a server
```

## Dual-version validation

Run `./gradlew clean build` for the 26.2 build, then test the same compiled
classes on 26.3 without recompiling:

```sh
./gradlew test -PpaperVersion=26.3.build.40-alpha --rerun-tasks -x compileJava -x compileTestJava -x processResources -x processTestResources
```

Owner-only protection, failed lookup handling, cancelled interactions and the
upstream-update block remain unchanged. Existing configuration, preset files,
item keys and snapshot serialization format are preserved without migration.
Tests cover protection logic and serialized-data helpers, not live entity
restoration. Test an existing mob item, a named/tamed mob and a villager with
trades through pickup, restart and placement on each server version. Do not
move 26.3-created mob snapshots back to 26.2. See [TESTING.md](TESTING.md).

## Commands

| Command | Description |
|---|---|
| `/mobgrab gui` | Open the mob-toggle GUI |
| `/mobgrab reload` | Reload config & presets |
| `/mobgrab enable\|disable <mob>` | Enable/disable a mob for pickup |
| `/mobgrab debugpickup <player>` | Trace pickup outcomes for 60 seconds (admin) |
| `/mobgrab status` | Show enabled count + settings |
| `/mobgrab give <player\|@s> <preset>` | Give a preset mob item |
| `/mobgrab list` | List presets |
| `/mobgrab save <name>` | Save the mob you're looking at as a preset |
| `/mobgrab delete <name>` | Delete a preset |
| `/mobgrab update` | Show manual update instructions for this fork |

## Key permissions

- `mobgrab.pickup.*` — pick up all mobs *(default op)* (or grant per-mob/bundle to players: `mobgrab.pickup.<mob>`, `.passive`, `.hostile`, `.utility`, `.villager`, `.boss`)
- `mobgrab.place` — place mobs back down *(default op)*
- `mobgrab.admin` — GUI, reload, enable/disable, presets *(default op)*
- `mobgrab.update` — show manual update instructions *(default op)*
- `mobgrab.bypass.protection` — ignore other region checks; cannot bypass CozyClaims ownership *(default op)*

> Admins (OP) can grab/place out of the box. To let **non-op players** pick up mobs, grant
> `mobgrab.pickup.*` (or a bundle) + `mobgrab.place` with a permissions plugin like LuckPerms.

## Config highlights (`config.yml`)

- `fireproof-items` — mob items survive fire/lava (default `true`)
- `disabled-worlds` — worlds where MobGrab is fully off
- `blacklist-mode`, `cooldown-seconds`, sound/particle effects, `enabled-mobs` toggles

## License

MIT — see [LICENSE](LICENSE).
