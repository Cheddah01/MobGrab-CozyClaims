# CozyClaims fork validation — 2.1.3-cozyclaims.9

## Frozen mob repair (2.1.3-cozyclaims.5 / .6)

- [ ] Find a frozen villager on the live world. `/data get entity @n[type=villager]`
      shows `Bukkit.Aware: 0b`, `Silent: 1b` and `Invulnerable: 1b`.
- [ ] Start the server with this JAR and load that area. The console logs
      "Woke N frozen mob(s) from old preset items", and the villager walks, works
      and makes sounds again. The same `/data get` no longer shows those flags.
- [ ] A Citizens NPC and a mob given NoAI (`/data merge entity @n {NoAI:1b}`) stay still.
- [ ] `/mobgrab give @s mending_librarian` and place it: the villager moves normally.

## LagFixer frozen mob repair (2.1.3-cozyclaims.8)

- [ ] Find a non-villager, non-sheep mob frozen by LagFixer: `/data get entity @n[type=!player]`
      shows `NoAI: 1b` and `Silent: 1b` but not `Invulnerable: 1b`.
- [ ] Load that area with this JAR. The console logs "Turned AI back on for <TYPE> ..."
      and the mob walks and makes sounds again.
- [ ] Rope anchors (`/rope`), a CozyRealms capture in progress, and a cow given
      `{NoAI:1b,Silent:1b,Invulnerable:1b}` or `{NoAI:1b,Silent:1b,NoGravity:1b}` stay still.
- [ ] (.9) A frozen bee showing `NoAI: 1b`, `Silent: 1b` and `NoGravity: 1b` flies again
      after its area reloads.

## CozyClaims protection

Run `./gradlew build` on JDK 25. Automated tests cover both sides of claim
boundaries, owner/visitor/admin claims, missing and failed API lookups, bypass
permissions, API classloader replacement after hot reload, and cancellation, alongside upstream item tests. The API types
under `src/test/java/gg/` are minimal test fixtures and are not shipped.

Before deployment, perform these live checks on both Paper 26.2 and 26.3 with a
compatible public CozyClaims build (not yet live-tested for this release):

- [ ] Start with both plugins; verify the CozyClaims pickup protection startup log.
- [ ] Start without CozyClaims; MobGrab must not enable.
- [ ] `/mobgrab debugpickup <player>` reports the actual denial or success for that
      player only; permission-denied and region-denied attempts do not remove mobs.
- [ ] A non-op owner can pick up mobs in their claim and in wilderness.
- [ ] Hot-reload CozyClaims with PlugManX while MobGrab stays enabled. Owner pickup
      recovers when CozyClaims is ready; foreign-claim pickup remains blocked.
- [ ] With Containers Disabled, animal pickup is denied even to the owner; with
      Members Only, owner pickup works. Repeat for villagers with Villager Trading.
- [ ] A visitor, trusted member, and operator cannot pick up mobs in someone else's claim.
- [ ] Reach into a foreign claim from wilderness, and out of one into wilderness;
      both attempts leave the animal and inventory unchanged.
- [ ] Admin claims deny pickup; repeat with Bedrock/Geyser and stacked animals if used.
- [ ] Place an existing stored mob and verify its state is preserved.
- [ ] `/mobgrab update` gives manual instructions without downloading anything.

The checklist below is retained from upstream. Its previous auto-validation
claims describe upstream 2.1.3, not this fork's CozyClaims integration.

---

# MobGrab 2.1.3 — Human Testing Checklist (universal jar)

**One jar runs on both Paper 26.1.2 and 26.2.** Auto-validated on headless 26.1.2 and 26.2
servers (loads, reloads, summons the new mobs, zero plugin errors). The items below need a
real client and a human. The **sulfur cube** only exists on 26.2 — on your 26.1.2 server it
simply won't appear (everything else is identical).

## Build / deploy
```bash
cd ~/MobGrab
./gradlew build                       # -> build/libs/MobGrab.jar
# or drop straight into your SMP:
./gradlew build -PpluginDir=/home/con/smp/plugins
```
Server must run **Paper 26.1.2** on **Java 25**.

## Smoke (already auto-tested, re-confirm in-game)
- [ ] Server starts, console shows `MobGrab v2.1.3 enabled` + `Loaded 90 mob toggles`.
- [ ] `/mobgrab gui` opens the settings chest.

## All-mobs + new mobs
- [ ] In the GUI, page through — every mob has a head icon (no blank/steve heads).
- [ ] New mobs appear and toggle: **camel_husk, parched, mannequin, nautilus,
      zombie_nautilus** (also giant/illusioner).
- [ ] Sneak + right-click each new mob → you get a head item; right-click a block to place it
      back with its state preserved.

## Fireproof items (your request)
- [ ] In the GUI, the **Fireproof Items** button (netherite ingot) toggles ON/OFF and persists.
- [ ] With it ON, grab a mob, drop the item in lava → it survives (like netherite).
- [ ] With it OFF, the item burns.

## WorldGuard flag (your request — needs WorldGuard installed)
- [ ] In a region: `/region flag <id> mob-grab deny` → grabbing is blocked there.
- [ ] Set it `allow` (or clear) → grabbing works again.
- [ ] No WorldGuard installed → plugin still loads clean (flag silently unavailable).

## Per-world disable (your request)
- [ ] Add a world to `disabled-worlds:` in config.yml, `/mobgrab reload`.
- [ ] In that world, pickup AND placement do nothing; other worlds unaffected.

## Safety fixes
- [ ] Fill your inventory, try to grab a mob → "inventory full", the **mob is NOT removed**.
- [ ] Disable a mob in the GUI, then try to place one you grabbed earlier → blocked.
- [ ] Spam right-click to place → rate-limited by the cooldown.

## Notes
- Bedrock/Geyser, RoseStacker stacks, GriefPrevention/PlotSquared regions: untested here
  (no such plugins on the test box) — exercise if your SMP runs them.
