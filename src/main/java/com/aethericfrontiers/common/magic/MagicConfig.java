package com.aethericfrontiers.common.magic;

import net.minecraftforge.common.config.Configuration;
import java.io.File;

/** Tunable magic progression values; independent from FE and Mekanism Joules. */
public final class MagicConfig {
    private static Configuration loadedConfiguration;
    public static int baseManaCapacity = 100;
    public static int manaRegenPerSecond = 2;
    public static int magicDimensionId = 72;
    public static int oreVeinMultiplier = 100;
    public static boolean enableMagicStructures = true;

    private MagicConfig() {}

    public static void load(File configDirectory) {
        File file = new File(configDirectory, "aethericfrontiers-magic.cfg");
        Configuration config = new Configuration(file);
        loadedConfiguration = config;
        config.load();
        baseManaCapacity = config.getInt("baseCapacity", "mana", 100, 40, 1000,
                "Base player mana capacity before armor and accessories.");
        manaRegenPerSecond = config.getInt("regenPerSecond", "mana", 2, 0, 40,
                "Mana restored each second on the server.");
        magicDimensionId = config.getInt("dimensionId", "world", 72, -4096, 4096,
                "Preferred dimension ID; if occupied, a free ID is selected and saved here.");
        oreVeinMultiplier = config.getInt("oreVeinMultiplierPercent", "worldgen", 100, 0, 300,
                "Scales magic ore generation frequency from 0 to 300 percent.");
        enableMagicStructures = config.getBoolean("enableStructures", "worldgen", true,
                "Generate wizard towers, arcane ruins, elemental temples, sanctuaries and dungeons.");
        if (config.hasChanged()) config.save();
    }

    public static void persistEffectiveDimensionId(int dimensionId) {
        magicDimensionId = dimensionId;
        if (loadedConfiguration == null) return;
        loadedConfiguration.get("world", "dimensionId", dimensionId).set(dimensionId);
        loadedConfiguration.save();
    }
}
