package com.mobgrab.util;

import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Mob;

/**
 * Undoes the "frozen mob" state that older preset items carried.
 *
 * <p>Preset items were built from a temporary mob that was made unaware, silent and
 * invulnerable, and the saved snapshot kept all three. A mob placed from such an item
 * never moved again, and picking it up and placing it again carried the state along.
 *
 * <p>Placement always restores awareness: vanilla never makes a mob unaware, so an
 * unaware mob coming out of an item is always this leak. Silent and invulnerable are
 * only cleared together with it, so a mob that was deliberately made silent or
 * invulnerable (and is otherwise normal) keeps those flags.
 *
 * <p>Mobs placed before the fix are still frozen in the world, so {@link #wakeIfLeaked}
 * also runs on every mob as its chunk loads (see {@code FrozenMobListener}).
 */
public final class MobWakeUp {

    private MobWakeUp() {}

    /** The flags a placed mob should end up with. */
    public record Flags(boolean aware, boolean silent, boolean invulnerable) {}

    /** Pure decision so it can be unit tested without a server. */
    public static Flags decide(boolean aware, boolean silent, boolean invulnerable) {
        if (aware) return new Flags(true, silent, invulnerable);
        return new Flags(true, false, false);
    }

    /**
     * True only for the exact state preset items leaked: unaware, silent and invulnerable
     * at once, with AI still switched on. Used for mobs already standing in the world, so it
     * is deliberately stricter than {@link #decide}: a mob that is only unaware, or that had
     * its AI switched off (NoAI), was frozen by something else and is left alone.
     */
    public static boolean isLeakedPresetState(boolean aware, boolean silent, boolean invulnerable, boolean hasAi) {
        return !aware && silent && invulnerable && hasAi;
    }

    /**
     * Wakes a mob that is already in the world if it carries the leaked preset state.
     * Citizens NPCs are skipped. Returns whether the mob was changed.
     */
    public static boolean wakeIfLeaked(Entity entity) {
        if (!(entity instanceof Mob mob)) return false;
        if (mob.hasMetadata("NPC")) return false;
        if (!isLeakedPresetState(mob.isAware(), mob.isSilent(), mob.isInvulnerable(), mob.hasAI())) return false;
        mob.setAware(true);
        mob.setSilent(false);
        mob.setInvulnerable(false);
        return true;
    }

    /**
     * True for a villager or sheep stuck with AI switched off (NoAI), as left behind by a
     * lag plugin. Invulnerable ones are treated as deliberate props and left alone.
     */
    public static boolean isStuckWithoutAi(EntityType type, boolean hasAi, boolean invulnerable) {
        return (type == EntityType.VILLAGER || type == EntityType.SHEEP) && !hasAi && !invulnerable;
    }

    /**
     * True for the state LagFixer's LagShield {@code mobai} option leaves on any creature.
     * During a TPS dip it gives every loaded creature NoAI and Silent, and clears them only on
     * creatures still loaded when TPS recovers, so a creature whose chunk unloaded in between
     * is saved frozen. LagFixer never touches invulnerability, visibility or gravity, while the
     * Cozy plugins that switch AI off on purpose (rope anchors, capture locks, prop mobs) always
     * make the mob invulnerable, and hand-made display mobs are usually invulnerable, invisible
     * or without gravity. Only creatures (Bukkit {@link Creature}, NMS PathfinderMob) count,
     * as LagFixer only changes those.
     */
    public static boolean isLagShieldState(boolean creature, boolean hasAi, boolean silent,
                                           boolean invulnerable, boolean invisible, boolean gravity) {
        return creature && !hasAi && silent && !invulnerable && !invisible && gravity;
    }

    /**
     * True for mobs whose flying controller switches gravity off and never back on
     * (vanilla FlyingMoveControl with hoversInPlace). Nearly every one of these has
     * NoGravity saved, so gravity says nothing about whether it is a display mob.
     */
    public static boolean hoversWithoutGravity(EntityType type) {
        return type == EntityType.BEE || type == EntityType.ALLAY || type == EntityType.HAPPY_GHAST;
    }

    /**
     * Turns AI and sound back on for a stuck villager or sheep, or any creature in the LagShield
     * state. Citizens NPCs are skipped. Returns whether the mob was changed.
     */
    public static boolean wakeIfStuckWithoutAi(Entity entity) {
        if (!(entity instanceof Mob mob)) return false;
        if (mob.hasMetadata("NPC")) return false;
        boolean stuck = isStuckWithoutAi(mob.getType(), mob.hasAI(), mob.isInvulnerable())
                || isLagShieldState(mob instanceof Creature, mob.hasAI(), mob.isSilent(),
                        mob.isInvulnerable(), mob.isInvisible(),
                        mob.hasGravity() || hoversWithoutGravity(mob.getType()));
        if (!stuck) return false;
        mob.setAI(true);
        mob.setAware(true);
        mob.setSilent(false);
        mob.setCollidable(true);
        return true;
    }

    /** Applies {@link #decide} to a freshly placed entity. Non-mobs are left alone. */
    public static void wake(Entity entity) {
        if (!(entity instanceof Mob mob)) return;
        Flags flags = decide(mob.isAware(), mob.isSilent(), mob.isInvulnerable());
        mob.setAware(flags.aware());
        mob.setSilent(flags.silent());
        mob.setInvulnerable(flags.invulnerable());
    }
}
