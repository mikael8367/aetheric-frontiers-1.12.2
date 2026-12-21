package com.aethericfrontiers.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.creative.ModCreativeTabs;
import com.aethericfrontiers.tile.TileEntityEnergyCable;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockCable extends BlockContainer {
    private final String cableTier;
    private final double capacity;
    private final double transfer;

    public BlockCable() { this("basic", 10000.0D, 256.0D, "energy_cable"); }
    public BlockCable(String tier, double capacity, double transfer) {
        this(tier, capacity, transfer, "energy_cable_" + tier);
    }
    private BlockCable(String tier, double capacity, double transfer, String registryPath) {
        super(Material.IRON);
        this.cableTier = tier;
        this.capacity = capacity;
        this.transfer = transfer;
        setRegistryName(AethericFrontiers.MODID, registryPath);
        setUnlocalizedName(AethericFrontiers.MODID + "." + registryPath);
        setHardness(2.0F);
        setResistance(6.0F);
        setCreativeTab(ModCreativeTabs.TECHNOLOGY);
    }
    public double getCapacity() { return capacity; }
    public double getTransfer() { return transfer; }
    @Override public TileEntity createNewTileEntity(World world, int meta) { return new TileEntityEnergyCable(); }
    @Override public boolean isOpaqueCube(net.minecraft.block.state.IBlockState state) { return false; }
    @Override public boolean isFullCube(net.minecraft.block.state.IBlockState state) { return false; }
}