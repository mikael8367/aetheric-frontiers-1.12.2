package com.aethericfrontiers.common.block;

import net.minecraft.util.IStringSerializable;

public enum OreType implements IStringSerializable {
    COPPER(0, "copper", 1, 10, 24, 88, 7),
    TIN(1, "tin", 1, 9, 16, 72, 6),
    OSMIUM(2, "osmium", 2, 7, 10, 52, 6),
    URANIUM(3, "uranium", 2, 4, 5, 28, 4),
    SILVER(4, "silver", 2, 5, 8, 36, 5),
    LEAD(5, "lead", 1, 7, 6, 40, 6),
    NICKEL(6, "nickel", 2, 5, 8, 58, 6),
    LITHIUM(7, "lithium", 2, 4, 6, 34, 5),
    PLATINUM(8, "platinum", 3, 2, 5, 22, 4);

    private final int metadata;
    private final String name;
    private final int harvestLevel;
    private final int veinsPerChunk;
    private final int minY;
    private final int maxY;
    private final int veinSize;

    OreType(int metadata, String name, int harvestLevel, int veinsPerChunk, int minY, int maxY, int veinSize) {
        this.metadata = metadata;
        this.name = name;
        this.harvestLevel = harvestLevel;
        this.veinsPerChunk = veinsPerChunk;
        this.minY = minY;
        this.maxY = maxY;
        this.veinSize = veinSize;
    }

    public int getMetadata() { return metadata; }
    public int getHarvestLevel() { return harvestLevel; }
    public int getVeinsPerChunk() { return veinsPerChunk; }
    public int getMinY() { return minY; }
    public int getMaxY() { return maxY; }
    public int getVeinSize() { return veinSize; }
    @Override public String getName() { return name; }

    public static OreType byMetadata(int metadata) {
        for (OreType type : values()) if (type.metadata == metadata) return type;
        return COPPER;
    }
}
