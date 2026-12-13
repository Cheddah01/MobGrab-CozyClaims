# Changelog

## 2.1.3-cozyclaims.9

- Fix frozen bees, allays and happy ghasts never being woken. Their flying controller
  turns gravity off and never back on, so nearly all of them have NoGravity saved and
  the LagFixer repair took them for display mobs. For these three the gravity check
  is skipped; invulnerable or invisible ones (such as rope anchor allays) stay frozen.

## 2.1.3-cozyclaims.8

- Also wake any other creature that LagFixer's LagShield left frozen. With its `mobai`
  TPS threshold on, LagFixer gives every loaded creature NoAI and Silent during a TPS
  dip and clears them only on creatures still loaded when TPS recovers, so mobs whose
  chunk unloaded in between stayed frozen. A creature with both NoAI and Silent that is
  vulnerable, visible and affected by gravity now gets AI and sound back as its chunk
  loads. Same `wake-noai-mobs` toggle and per-mob log line as villagers and sheep.
- Invulnerable mobs (Cozy rope anchors, capture locks, prop mobs), invisible or
  no-gravity display mobs, NoAI mobs that are not silent, and Citizens NPCs are left
  alone. A plain mob that staff made NoAI and Silent by hand looks the same and is woken.
- Turn LagShield's `mobai` threshold off (`-1`) too, or LagFixer keeps freezing mobs.

## 2.1.3-cozyclaims.7

- Wake villagers and sheep left with AI switched off (NoAI), as their chunk loads and
  once at startup. AI is turned on and silence cleared. Invulnerable mobs and Citizens
  NPCs are skipped, and each repair is logged with its position.
- This also wakes villagers and sheep frozen on purpose. Set `wake-noai-mobs: false`
  to turn it off.

## 2.1.3-cozyclaims.6

- Wake mobs that are already frozen in the world from old preset items. Each mob is
  checked as its chunk loads (and once at startup for chunks already loaded); a mob
  that is unaware, silent and invulnerable at once, with AI still on, gets all three
  cleared. Players no longer need to pick frozen mobs up and place them again.
- Mobs frozen any other way (NoAI, only unaware, Citizens NPCs) are left alone.
- Each repair is logged with the world and approximate coordinates.

## 2.1.3-cozyclaims.5

- Fix mobs freezing in place after being placed from a preset item. Presets were
  saved from a temporary mob that was unaware, silent and invulnerable, and placed
  mobs kept that state forever (it also survived being picked up again).
- New preset items save a normal mob. Placing any mob now restores awareness; an
  unaware mob also has silent and invulnerable cleared. Picking up a frozen mob and
  placing it again wakes it up.

## 2.1.3-cozyclaims.4

- Add admin-only `/mobgrab debugpickup <player>` to record the exact pickup
  outcome for up to 60 seconds / 10 records, including the missing permission,
  claim API failure, blocking region integration, inventory, cooldown, or error.
- Preserve ownership, region checks, cancelled-event handling, item formats,
  and existing pickup messages. No protection bypass is added.

## 2.1.3-cozyclaims.3

- Reconnect to the current CozyClaims API classloader after a hot reload, fixing
  pickup staying blocked when CozyClaims is replaced while MobGrab stays enabled.
- Keep pickup blocked during API downtime and preserve ownership checks and
  cancelled-event handling after reconnection.
- Document the separate claim-setting denial for animal and villager interactions.

## 2.1.3-cozyclaims.2

- Build one Java 25 JAR against Paper 26.2 build 117 for both 26.2 and 26.3; declare minimum API 26.2.
- Run the same compiled test suite with Paper 26.3 build 40 alpha.
- Preserve owner-only CozyClaims checks, cancelled-event handling and disabled upstream self-update.
- Keep existing mob-item keys, snapshot format, configuration and presets unchanged. Live mob restoration still needs testing on each server version.


## 2.1.3-cozyclaims.1

- Add required public CozyClaims integration for owner-only mob pickup at both
  player and mob locations, including cross-boundary attempts.
- Deny pickup when the claim API is unavailable or a lookup fails.
- Respect cancelled interactions and run pickup at highest event priority.
- Keep CozyClaims ownership checks outside the general protection bypass.
- Disable upstream self-update so it cannot erase this fork's protection.
- Preserve upstream 2.1.3 mob support, item formats, placement, and configuration.
