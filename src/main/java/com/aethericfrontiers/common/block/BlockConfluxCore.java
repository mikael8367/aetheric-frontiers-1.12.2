package com.aethericfrontiers.common.block;

import com.aethericfrontiers.common.gui.ModGuiHandler;
import com.aethericfrontiers.common.tile.TileEntityConfluxCore;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public final class BlockConfluxCore extends BlockAethericMachine {
    public BlockConfluxCore() {
        super("conflux_core", Material.IRON, 4.0F, ModGuiHandler.GUI_CONFLUX_CORE);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityConfluxCore();
    }
}
