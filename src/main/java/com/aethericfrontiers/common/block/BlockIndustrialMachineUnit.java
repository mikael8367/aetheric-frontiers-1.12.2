package com.aethericfrontiers.common.block;

import com.aethericfrontiers.common.gui.ModGuiHandler;
import com.aethericfrontiers.common.tile.TileEntityIndustrialMachine;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** A standalone industrial machine block with its own registry ID and fixed type. */
public final class BlockIndustrialMachineUnit extends BlockAethericMachine {
    private final IndustrialMachineType machineType;

    public BlockIndustrialMachineUnit(IndustrialMachineType machineType) {
        super(machineType.getName(), Material.IRON, 4.0F, ModGuiHandler.GUI_INDUSTRIAL_MACHINE);
        this.machineType = machineType;
    }

    public IndustrialMachineType getMachineType() {
        return machineType;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityIndustrialMachine();
    }
}
