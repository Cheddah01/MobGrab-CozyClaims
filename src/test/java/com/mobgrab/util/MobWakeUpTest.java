package com.mobgrab.util;

import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MobWakeUpTest {

    @Test
    void villagersAndSheepWithoutAiAreWoken() {
        assertTrue(MobWakeUp.isStuckWithoutAi(EntityType.VILLAGER, false, false));
        assertTrue(MobWakeUp.isStuckWithoutAi(EntityType.SHEEP, false, false));
    }

    @Test
    void otherNoAiMobsAreLeftAlone() {
        assertFalse(MobWakeUp.isStuckWithoutAi(EntityType.GOAT, false, false));
        assertFalse(MobWakeUp.isStuckWithoutAi(EntityType.VILLAGER, false, true));
        assertFalse(MobWakeUp.isStuckWithoutAi(EntityType.SHEEP, true, false));
    }

    @Test
    void frozenPresetMobIsFullyWokenUp() {
        assertEquals(new MobWakeUp.Flags(true, false, false), MobWakeUp.decide(false, true, true));
    }

    @Test
    void unawareMobIsAlwaysMadeAware() {
        assertEquals(new MobWakeUp.Flags(true, false, false), MobWakeUp.decide(false, false, false));
    }

    @Test
    void normalMobKeepsDeliberateSilentAndInvulnerable() {
        assertEquals(new MobWakeUp.Flags(true, true, true), MobWakeUp.decide(true, true, true));
        assertEquals(new MobWakeUp.Flags(true, false, false), MobWakeUp.decide(true, false, false));
    }

    @Test
    void worldSweepWakesOnlyTheExactLeakedPresetState() {
        assertTrue(MobWakeUp.isLeakedPresetState(false, true, true, true));
    }

    @Test
    void worldSweepLeavesMobsFrozenBySomethingElse() {
        // only unaware, or unaware with just one of the other flags
        assertFalse(MobWakeUp.isLeakedPresetState(false, false, false, true));
        assertFalse(MobWakeUp.isLeakedPresetState(false, true, false, true));
        assertFalse(MobWakeUp.isLeakedPresetState(false, false, true, true));
        // AI switched off (NoAI) by another plugin or a command
        assertFalse(MobWakeUp.isLeakedPresetState(false, true, true, false));
        // normal mobs that are deliberately silent/invulnerable
        assertFalse(MobWakeUp.isLeakedPresetState(true, true, true, true));
    }

    @Test
    void anyCreatureLagShieldLeftWithoutAiIsWoken() {
        // creature, NoAI, silent, vulnerable, visible, gravity on
        assertTrue(MobWakeUp.isLagShieldState(true, false, true, false, false, true));
    }

    @Test
    void deliberatelyFrozenCreaturesAreNotLagShieldState() {
        // AI still on: not frozen
        assertFalse(MobWakeUp.isLagShieldState(true, true, true, false, false, true));
        // NoAI but not silent: a plain /data NoAI mob
        assertFalse(MobWakeUp.isLagShieldState(true, false, false, false, false, true));
        // invulnerable: rope anchors, capture locks, prop mobs, display mobs
        assertFalse(MobWakeUp.isLagShieldState(true, false, true, true, false, true));
        // invisible or gravity off: display/prop mobs
        assertFalse(MobWakeUp.isLagShieldState(true, false, true, false, true, true));
        assertFalse(MobWakeUp.isLagShieldState(true, false, true, false, false, false));
        // not a creature (slime, ghast, phantom...): LagFixer never touches those
        assertFalse(MobWakeUp.isLagShieldState(false, false, true, false, false, true));
    }

    @Test
    void hoveringFlyersIgnoreGravity() {
        // bees, allays and happy ghasts keep NoGravity from their flying controller
        assertTrue(MobWakeUp.hoversWithoutGravity(EntityType.BEE));
        assertTrue(MobWakeUp.hoversWithoutGravity(EntityType.ALLAY));
        assertTrue(MobWakeUp.hoversWithoutGravity(EntityType.HAPPY_GHAST));
        assertFalse(MobWakeUp.hoversWithoutGravity(EntityType.COW));
        assertFalse(MobWakeUp.hoversWithoutGravity(EntityType.PARROT));
    }
}
