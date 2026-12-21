package com.aethericfrontiers.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.creative.ModCreativeTabs;
import com.aethericfrontiers.tile.TileEntityItemPipe;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockItemPipe extends BlockContainer {
    public BlockItemPipe() {
        super(Material.IRON);
        setRegistryName(AethericFrontiers.MODID, "item_pipe");
        setUnlocalizedName(AethericFrontiers.MODID + ".item_pipe");
        setHardness(1.5F);
        setResistance(5.0F);
        setCreativeTab(ModCreativeTabs.TECHNOLOGY);
    }
    @Override public TileEntity createNewTileEntity(World world, int meta) { return new TileEntityItemPipe(); }
    @Override public boolean isOpaqueCube(net.minecraft.block.state.IBlockState state) { return false; }
    @Override public boolean isFullCube(net.minecraft.block.state.IBlockState state) { return false; }
}