package com.aethericfrontiers.common.block;

import net.minecraft.util.IStringSerializable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
    COMPOSTER(15, "composter"),
    ORE_GRINDER(-1, "ore_grinder"),
    ARCANE_FUSION_FURNACE(-1, "arcane_fusion_furnace");

    private static final List<IndustrialMachineType> METADATA_VARIANTS;

    static {
        List<IndustrialMachineType> variants = new ArrayList<IndustrialMachineType>();
        for (IndustrialMachineType type : values()) {
            if (type.hasMetadataVariant()) variants.add(type);
        }
        METADATA_VARIANTS = Collections.unmodifiableList(variants);
    }

    private final int metadata;
    private final String name;

    IndustrialMachineType(int metadata, String name) {
        this.metadata = metadata;
        this.name = name;
    }

    public int getMetadata() { return metadata; }

    public boolean hasMetadataVariant() { return metadata >= 0 && metadata <= 15; }

    public static List<IndustrialMachineType> metadataVariants() { return METADATA_VARIANTS; }

    @Override
    public String getName() { return name; }

    public static IndustrialMachineType byMetadata(int metadata) {
        for (IndustrialMachineType type : METADATA_VARIANTS) {
            if (type.metadata == metadata) return type;
        }
        return COMPRESSOR;
    }
}
