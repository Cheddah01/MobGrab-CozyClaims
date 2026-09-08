# MobGrab — CozyClaims fork

This fork adds owner-only mob pickup protection using the public CozyClaims API.
Current fork version: **2.1.3-cozyclaims.1**.

A PaperMC plugin that lets players pick up mobs as items and place them back down — full
entity state preserved (health, equipment, trades, name, variant, age, …). Includes a
villager/mob preset engine.

- **Website:** https://thconman.github.io/MobGrab/
- **Requires:** Java 25 and the **public standalone CozyClaims** plugin exposing
  `CozyClaimsApi` / `ClaimView` (integration targets public CozyClaims 1.65.4 on
  Paper 26.2). MobGrab retains its upstream 26.1.2 API compatibility, but the
  installed CozyClaims version determines the server version you can run.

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
- Mob placement, configuration, presets, and existing mob items are unchanged.
- `/mobgrab update` is disabled to prevent replacing this fork with an unprotected
  upstream release. Install reviewed builds from this fork manually.

Stop the server, replace the existing MobGrab JAR (keep only one), and restart.
The original public CozyClaims plugin needs no code changes.

The adapter calls only the public API through reflection because there is no
public CozyClaims Maven artifact configured for this project. No CozyClaims JAR,
private server data, or API implementation is bundled in the build.

## Build

Requires JDK 25 (Paper 26.2's runtime). The Gradle wrapper is included.

```bash
./gradlew build                                   # -> build/libs/MobGrab.jar
./gradlew build -PpluginDir=/path/to/server/plugins   # build straight into a server
```

## Commands

| Command | Description |
|---|---|
| `/mobgrab gui` | Open the mob-toggle GUI |
| `/mobgrab reload` | Reload config & presets |
| `/mobgrab enable\|disable <mob>` | Enable/disable a mob for pickup |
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
