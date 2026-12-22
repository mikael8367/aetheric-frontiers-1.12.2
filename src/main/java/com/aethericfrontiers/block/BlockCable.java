package com.aethericfrontiers.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.creative.ModCreativeTabs;
import com.aethericfrontiers.tile.TileEntityEnergyCable;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockCable extends BlockContainer {
    public static final PropertyBool NORTH = PropertyBool.create("north");
    public static final PropertyBool EAST = PropertyBool.create("east");
    public static final PropertyBool SOUTH = PropertyBool.create("south");
    public static final PropertyBool WEST = PropertyBool.create("west");
    public static final PropertyBool UP = PropertyBool.create("up");
    public static final PropertyBool DOWN = PropertyBool.create("down");
    private static final AxisAlignedBB SELECTION = new AxisAlignedBB(5/16D, 5/16D, 5/16D, 11/16D, 11/16D, 11/16D);

    private final double capacity;
    private final double transfer;

    public BlockCable() { this("basic", 10000.0D, 256.0D, "energy_cable"); }
    public BlockCable(String tier, double capacity, double transfer) {
        this(tier, capacity, transfer, "energy_cable_" + tier);
    }
    private BlockCable(String tier, double capacity, double transfer, String registryPath) {
        super(Material.IRON);
        this.capacity = capacity;
        this.transfer = transfer;
        setRegistryName(AethericFrontiers.MODID, registryPath);
        setUnlocalizedName(AethericFrontiers.MODID + "." + registryPath);
        setHardness(1.5F);
        setResistance(4.0F);
        setCreativeTab(ModCreativeTabs.TECHNOLOGY);
        setDefaultState(blockState.getBaseState().withProperty(NORTH, false).withProperty(EAST, false)
                .withProperty(SOUTH, false).withProperty(WEST, false).withProperty(UP, false).withProperty(DOWN, false));
        setLightOpacity(0);
    }

    public double getCapacity() { return capacity; }
    public double getTransfer() { return transfer; }

    @Override protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }
    @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState(); }
    @Override public int getMetaFromState(IBlockState state) { return 0; }

    @Override public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        return state.withProperty(NORTH, BlockConnectionUtils.connectsEnergy(world, pos.north(), EnumFacing.NORTH))
                .withProperty(EAST, BlockConnectionUtils.connectsEnergy(world, pos.east(), EnumFacing.EAST))
                .withProperty(SOUTH, BlockConnectionUtils.connectsEnergy(world, pos.south(), EnumFacing.SOUTH))
                .withProperty(WEST, BlockConnectionUtils.connectsEnergy(world, pos.west(), EnumFacing.WEST))
                .withProperty(UP, BlockConnectionUtils.connectsEnergy(world, pos.up(), EnumFacing.UP))
                .withProperty(DOWN, BlockConnectionUtils.connectsEnergy(world, pos.down(), EnumFacing.DOWN));
    }

    @Override public void neighborChanged(IBlockState state, World world, BlockPos pos, net.minecraft.block.Block block, BlockPos fromPos) {
        super.neighborChanged(state, world, pos, block, fromPos);
        world.markBlockRangeForRenderUpdate(pos, pos);
    }
    @Override public TileEntity createNewTileEntity(World world, int meta) { return new TileEntityEnergyCable(); }
    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) { return SELECTION; }
    @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return null; }
    @Override public boolean isPassable(IBlockAccess world, BlockPos pos) { return true; }
    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public BlockRenderLayer getBlockLayer() { return BlockRenderLayer.CUTOUT; }
}
