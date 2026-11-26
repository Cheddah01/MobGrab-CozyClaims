package com.mobgrab.util;

import org.bukkit.entity.Entity;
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

    /** Applies {@link #decide} to a freshly placed entity. Non-mobs are left alone. */
    public static void wake(Entity entity) {
        if (!(entity instanceof Mob mob)) return;
        Flags flags = decide(mob.isAware(), mob.isSilent(), mob.isInvulnerable());
        mob.setAware(flags.aware());
        mob.setSilent(flags.silent());
        mob.setInvulnerable(flags.invulnerable());
    }
}
