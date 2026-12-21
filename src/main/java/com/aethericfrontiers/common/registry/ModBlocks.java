package com.aethericfrontiers.common.registry;

import com.aethericfrontiers.common.block.BlockArcaneAltar;
import com.aethericfrontiers.common.block.BlockConfluxCore;
import com.aethericfrontiers.common.block.BlockIndustrialCrusher;
import com.aethericfrontiers.common.block.BlockIndustrialMachine;
import com.aethericfrontiers.common.block.BlockAethericOre;
import net.minecraft.block.Block;

public final class ModBlocks {
    public static final Block CONFLUX_CORE = new BlockConfluxCore();
    public static final Block INDUSTRIAL_CRUSHER = new BlockIndustrialCrusher();
    public static final Block ARCANE_ALTAR = new BlockArcaneAltar();
    public static final BlockIndustrialMachine INDUSTRIAL_MACHINE = new BlockIndustrialMachine();
    public static final BlockAethericOre AETHERIC_ORE = new BlockAethericOre();

    private ModBlocks() {
    }
}
