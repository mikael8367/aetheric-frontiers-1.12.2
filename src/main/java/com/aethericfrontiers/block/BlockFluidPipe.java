package com.aethericfrontiers.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.creative.ModCreativeTabs;
import com.aethericfrontiers.tile.TileEntityFluidPipe;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.world.World;

public class BlockFluidPipe extends BlockContainer {
    private final int transferAmount;
    private final int tickInterval;

    public BlockFluidPipe() { this("basic", 250, 10, "fluid_pipe"); }
    public BlockFluidPipe(String tier, int transferAmount, int tickInterval) {
        this(tier, transferAmount, tickInterval, "fluid_pipe_" + tier);
    }
    private BlockFluidPipe(String tier, int transferAmount, int tickInterval, String registryPath) {
        super(Material.IRON);
        this.transferAmount = transferAmount;
        this.tickInterval = tickInterval;
        setRegistryName(AethericFrontiers.MODID, registryPath);
        setUnlocalizedName(AethericFrontiers.MODID + "." + registryPath);
        setHardness(1.5F);
        setResistance(5.0F);
        setCreativeTab(ModCreativeTabs.TECHNOLOGY);
    }
    public int getTransferAmount() { return transferAmount; }
    public int getTickInterval() { return tickInterval; }
    @Override public TileEntity createNewTileEntity(World world, int meta) { return new TileEntityFluidPipe(); }
    @Override public BlockRenderLayer getBlockLayer() { return BlockRenderLayer.TRANSLUCENT; }
    @Override public boolean isOpaqueCube(net.minecraft.block.state.IBlockState state) { return false; }
    @Override public boolean isFullCube(net.minecraft.block.state.IBlockState state) { return false; }
}