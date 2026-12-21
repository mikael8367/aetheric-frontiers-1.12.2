package com.aethericfrontiers.common.block;

import com.aethericfrontiers.common.gui.ModGuiHandler;
import com.aethericfrontiers.common.tile.TileEntityIndustrialCrusher;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public final class BlockIndustrialCrusher extends BlockAethericMachine {
    public BlockIndustrialCrusher() {
        super("industrial_crusher", Material.IRON, 3.5F, ModGuiHandler.GUI_INDUSTRIAL_CRUSHER);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityIndustrialCrusher();
    }
}
