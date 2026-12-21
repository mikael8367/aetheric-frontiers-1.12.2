package com.aethericfrontiers.common.magic;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MagicProgressionTest {
    @Test
    public void tiersAdvanceAtTheirConfiguredThresholds() {
        assertEquals(1, MagicProgression.getTier(-10));
        assertEquals(1, MagicProgression.getTier(0));
        assertEquals(1, MagicProgression.getTier(59));
        assertEquals(2, MagicProgression.getTier(60));
        assertEquals(3, MagicProgression.getTier(180));
        assertEquals(4, MagicProgression.getTier(360));
        assertEquals(5, MagicProgression.getTier(620));
    }

    @Test
    public void experienceNeededIsBoundedAndZeroAtMaximumTier() {
        assertEquals(60, MagicProgression.experienceNeededForNextTier(0));
        assertEquals(1, MagicProgression.experienceNeededForNextTier(59));
        assertEquals(120, MagicProgression.experienceNeededForNextTier(60));
        assertEquals(0, MagicProgression.experienceNeededForNextTier(620));
        assertEquals(620, MagicProgression.experienceForTier(99));
        assertEquals(0, MagicProgression.experienceForTier(-1));
    }
}
