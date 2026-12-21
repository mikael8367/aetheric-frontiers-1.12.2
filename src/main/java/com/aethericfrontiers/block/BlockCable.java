package com.aethericfrontiers.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.creative.ModCreativeTabs;
import com.aethericfrontiers.tile.TileEntityEnergyCable;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockCable extends Block {
    public BlockCable() {
        super(Material.IRON);
        setRegistryName(AethericFrontiers.MODID, "energy_cable");
        setUnlocalizedName(AethericFrontiers.MODID + ".energy_cable");
        setHardness(2.0F);
        setResistance(6.0F);
        setCreativeTab(ModCreativeTabs.TECHNOLOGY);
    }
    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityEnergyCable();
    }
}
