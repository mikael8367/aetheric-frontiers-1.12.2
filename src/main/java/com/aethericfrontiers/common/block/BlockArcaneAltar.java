package com.aethericfrontiers.common.block;

import com.aethericfrontiers.common.gui.ModGuiHandler;
import com.aethericfrontiers.common.tile.TileEntityArcaneAltar;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public final class BlockArcaneAltar extends BlockAethericMachine {
    public BlockArcaneAltar() {
        super("arcane_altar", Material.ROCK, 3.0F, ModGuiHandler.GUI_ARCANE_ALTAR);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityArcaneAltar();
    }
}
