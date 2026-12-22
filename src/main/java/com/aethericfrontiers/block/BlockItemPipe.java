package com.aethericfrontiers.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.creative.ModCreativeTabs;
import com.aethericfrontiers.tile.TileEntityItemPipe;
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

public class BlockItemPipe extends BlockContainer {
    public static final PropertyBool NORTH = PropertyBool.create("north");
    public static final PropertyBool EAST = PropertyBool.create("east");
    public static final PropertyBool SOUTH = PropertyBool.create("south");
    public static final PropertyBool WEST = PropertyBool.create("west");
    public static final PropertyBool UP = PropertyBool.create("up");
    public static final PropertyBool DOWN = PropertyBool.create("down");
    private static final AxisAlignedBB SELECTION = new AxisAlignedBB(5/16D, 5/16D, 5/16D, 11/16D, 11/16D, 11/16D);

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
        setHardness(1.2F);
        setResistance(3.0F);
        setCreativeTab(ModCreativeTabs.TECHNOLOGY);
        setDefaultState(blockState.getBaseState().withProperty(NORTH, false).withProperty(EAST, false)
                .withProperty(SOUTH, false).withProperty(WEST, false).withProperty(UP, false).withProperty(DOWN, false));
        setLightOpacity(0);
    }
    public int getTransferCount() { return transferCount; }
    public int getTickInterval() { return tickInterval; }

    @Override protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }
    @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState(); }
    @Override public int getMetaFromState(IBlockState state) { return 0; }
    @Override public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        return state.withProperty(NORTH, BlockConnectionUtils.connectsItems(world, pos.north(), EnumFacing.NORTH))
                .withProperty(EAST, BlockConnectionUtils.connectsItems(world, pos.east(), EnumFacing.EAST))
                .withProperty(SOUTH, BlockConnectionUtils.connectsItems(world, pos.south(), EnumFacing.SOUTH))
                .withProperty(WEST, BlockConnectionUtils.connectsItems(world, pos.west(), EnumFacing.WEST))
                .withProperty(UP, BlockConnectionUtils.connectsItems(world, pos.up(), EnumFacing.UP))
                .withProperty(DOWN, BlockConnectionUtils.connectsItems(world, pos.down(), EnumFacing.DOWN));
    }
    @Override public void neighborChanged(IBlockState state, World world, BlockPos pos, net.minecraft.block.Block block, BlockPos fromPos) {
        super.neighborChanged(state, world, pos, block, fromPos);
        world.markBlockRangeForRenderUpdate(pos, pos);
    }
    @Override public TileEntity createNewTileEntity(World world, int meta) { return new TileEntityItemPipe(); }
    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) { return SELECTION; }
    @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return null; }
    @Override public boolean isPassable(IBlockAccess world, BlockPos pos) { return true; }
    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public BlockRenderLayer getBlockLayer() { return BlockRenderLayer.CUTOUT; }
}
