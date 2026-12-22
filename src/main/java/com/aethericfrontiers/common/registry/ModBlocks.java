package com.aethericfrontiers.common.registry;

import com.aethericfrontiers.common.block.BlockAethericOre;
import com.aethericfrontiers.common.block.BlockArcaneAltar;
import com.aethericfrontiers.common.block.BlockConfluxCore;
import com.aethericfrontiers.common.block.BlockEnergyBattery;
import com.aethericfrontiers.common.block.BlockFluidTank;
import com.aethericfrontiers.common.block.BlockIndustrialCrusher;
import com.aethericfrontiers.common.block.BlockIndustrialMachine;
import com.aethericfrontiers.common.block.BlockIndustrialMachineUnit;
import com.aethericfrontiers.common.block.IndustrialMachineType;
import net.minecraft.block.Block;

public final class ModBlocks {
    public static final Block CONFLUX_CORE = new BlockConfluxCore();
    public static final Block INDUSTRIAL_CRUSHER = new BlockIndustrialCrusher();
    public static final Block ARCANE_ALTAR = new BlockArcaneAltar();
    public static final BlockIndustrialMachine INDUSTRIAL_MACHINE = new BlockIndustrialMachine();
    public static final BlockIndustrialMachineUnit ORE_GRINDER =
            new BlockIndustrialMachineUnit(IndustrialMachineType.ORE_GRINDER);
    public static final BlockIndustrialMachineUnit ARCANE_FUSION_FURNACE =
            new BlockIndustrialMachineUnit(IndustrialMachineType.ARCANE_FUSION_FURNACE);
    public static final BlockAethericOre AETHERIC_ORE = new BlockAethericOre();
    public static final BlockEnergyBattery ENERGY_BATTERY = new BlockEnergyBattery();
    public static final BlockFluidTank FLUID_TANK = new BlockFluidTank();

    private ModBlocks() {
    }
}
