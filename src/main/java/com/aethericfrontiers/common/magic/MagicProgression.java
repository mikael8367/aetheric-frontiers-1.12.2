package com.aethericfrontiers.common.magic;

public final class MagicProgression {
    private static final int[] THRESHOLDS = {0, 0, 60, 180, 360, 620};
    private MagicProgression() {}

    public static int getTier(int experience) {
        int xp = Math.max(0, experience);
        int tier = 1;
        for (int i = 2; i <= 5; i++) if (xp >= THRESHOLDS[i]) tier = i;
        return tier;
    }

    public static int experienceForTier(int tier) {
        return THRESHOLDS[Math.max(1, Math.min(5, tier))];
    }

    public static int experienceNeededForNextTier(int experience) {
        int tier = getTier(experience);
        return tier >= 5 ? 0 : Math.max(0, THRESHOLDS[tier + 1] - Math.max(0, experience));
    }
}
