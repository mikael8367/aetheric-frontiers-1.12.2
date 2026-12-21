package com.aethericfrontiers.common.block;

import net.minecraft.util.IStringSerializable;

public enum IndustrialMachineType implements IStringSerializable {
    COMPRESSOR(0, "compressor"),
    ALLOY_SMELTER(1, "alloy_smelter"),
    ADVANCED_FURNACE(2, "advanced_furnace"),
    FLUID_EXTRACTOR(3, "fluid_extractor"),
    RECYCLER(4, "recycler"),
    AUTOMATED_MINER(5, "automated_miner"),
    ENERGY_BANK(6, "energy_bank"),
    SAWMILL(7, "sawmill"),
    INDUCTION_FURNACE(8, "induction_furnace"),
    ELECTRIC_PUMP(9, "electric_pump"),
    ENRICHMENT_CHAMBER(10, "enrichment_chamber"),
    ORE_WASHER(11, "ore_washer"),
    ENERGIZED_SMELTER(12, "energized_smelter"),
    AUTO_PLANTER(13, "auto_planter"),
    CROP_HARVESTER(14, "crop_harvester"),
    COMPOSTER(15, "composter");

    private final int metadata;
    private final String name;

    IndustrialMachineType(int metadata, String name) {
        this.metadata = metadata;
        this.name = name;
    }

    public int getMetadata() { return metadata; }

    @Override
    public String getName() { return name; }

    public static IndustrialMachineType byMetadata(int metadata) {
        for (IndustrialMachineType type : values()) {
            if (type.metadata == metadata) return type;
        }
        return COMPRESSOR;
    }
}
