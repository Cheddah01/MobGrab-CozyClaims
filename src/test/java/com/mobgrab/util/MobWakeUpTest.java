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
}
