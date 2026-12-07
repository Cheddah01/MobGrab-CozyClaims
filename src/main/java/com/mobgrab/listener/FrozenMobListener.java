package com.mobgrab.listener;

import com.mobgrab.util.MobWakeUp;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.EntitiesLoadEvent;

import java.util.function.BooleanSupplier;
import java.util.logging.Logger;

/**
 * Wakes mobs that were placed from old preset items and have stood frozen ever since.
 *
 * <p>The frozen state is saved with the mob, so it never clears by itself. Checking each
 * mob as its chunk loads (plus one pass over what is already loaded at startup) repairs
 * them in place, without players having to pick them up and place them again.
 *
 * <p>The same pass wakes villagers and sheep left with AI switched off, unless
 * {@code wake-noai-mobs} is false in the config.
 */
public final class FrozenMobListener implements Listener {

    private final Logger logger;

    private final BooleanSupplier wakeNoAi;

    public FrozenMobListener(Logger logger, BooleanSupplier wakeNoAi) {
        this.logger = logger;
        this.wakeNoAi = wakeNoAi;
    }

    @EventHandler
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        int woken = wakeAll(event.getEntities());
        if (woken > 0) {
            Chunk chunk = event.getChunk();
            logger.info("Woke " + woken + " frozen mob(s) from old preset items in "
                    + chunk.getWorld().getName() + " near x=" + (chunk.getX() * 16 + 8)
                    + " z=" + (chunk.getZ() * 16 + 8) + ".");
        }
        wakeStuck(event.getEntities());
    }

    /** Checks every mob in chunks that were already loaded before this listener existed. */
    public void sweepLoadedWorlds() {
        int woken = 0;
        for (World world : Bukkit.getWorlds()) {
            woken += wakeAll(world.getEntities());
            wakeStuck(world.getEntities());
        }
        if (woken > 0) {
            logger.info("Woke " + woken + " frozen mob(s) from old preset items in loaded chunks.");
        }
    }

    /** Logs each repair with its position, so a deliberately frozen mob can be found again. */
    private void wakeStuck(Iterable<? extends Entity> entities) {
        if (!wakeNoAi.getAsBoolean()) return;
        for (Entity entity : entities) {
            if (!MobWakeUp.wakeIfStuckWithoutAi(entity)) continue;
            var at = entity.getLocation();
            logger.info("Turned AI back on for " + entity.getType() + " " + entity.getUniqueId() + " in "
                    + entity.getWorld().getName() + " at x=" + at.getBlockX() + " y=" + at.getBlockY()
                    + " z=" + at.getBlockZ() + ".");
        }
    }

    private static int wakeAll(Iterable<? extends Entity> entities) {
        int woken = 0;
        for (Entity entity : entities) {
            if (MobWakeUp.wakeIfLeaked(entity)) woken++;
        }
        return woken;
    }
}
