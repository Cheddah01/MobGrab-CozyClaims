package com.mobgrab.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MobWakeUpTest {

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
}
