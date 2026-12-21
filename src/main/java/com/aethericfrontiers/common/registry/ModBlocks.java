package com.aethericfrontiers.common.registry;

import com.aethericfrontiers.common.block.BlockArcaneAltar;
import com.aethericfrontiers.common.block.BlockConfluxCore;
import com.aethericfrontiers.common.block.BlockIndustrialCrusher;
import net.minecraft.block.Block;

public final class ModBlocks {
    public static final Block CONFLUX_CORE = new BlockConfluxCore();
    public static final Block INDUSTRIAL_CRUSHER = new BlockIndustrialCrusher();
    public static final Block ARCANE_ALTAR = new BlockArcaneAltar();

    private ModBlocks() {
    }
}
