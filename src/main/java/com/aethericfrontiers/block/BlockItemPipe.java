package com.aethericfrontiers.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.creative.ModCreativeTabs;
import com.aethericfrontiers.tile.TileEntityItemPipe;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockItemPipe extends BlockContainer {
    private final int transferCount;
    private final int tickInterval;

    public BlockItemPipe() { this("basic", 1, 10, "item_pipe"); }
    public BlockItemPipe(String tier, int transferCount, int tickInterval) {
        this(tier, transferCount, tickInterval, "item_pipe_" + tier);
    }
    private BlockItemPipe(String tier, int transferCount, int tickInterval, String registryPath) {
        super(Material.IRON);
        this.transferCount = transferCount;
        this.tickInterval = tickInterval;
        setRegistryName(AethericFrontiers.MODID, registryPath);
        setUnlocalizedName(AethericFrontiers.MODID + "." + registryPath);
        setHardness(1.5F);
        setResistance(5.0F);
        setCreativeTab(ModCreativeTabs.TECHNOLOGY);
    }
    public int getTransferCount() { return transferCount; }
    public int getTickInterval() { return tickInterval; }
    @Override public TileEntity createNewTileEntity(World world, int meta) { return new TileEntityItemPipe(); }
    @Override public boolean isOpaqueCube(net.minecraft.block.state.IBlockState state) { return false; }
    @Override public boolean isFullCube(net.minecraft.block.state.IBlockState state) { return false; }
}