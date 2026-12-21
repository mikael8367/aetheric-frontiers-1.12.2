package com.aethericfrontiers.common.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.registry.ModItems;
import com.aethericfrontiers.common.tile.TileEntityAethericFluidTank;
import net.minecraft.block.BlockContainer;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidUtil;

public final class BlockFluidTank extends BlockContainer {
    public static final PropertyEnum<Tier> TIER = PropertyEnum.create("tier", Tier.class);

    public enum Tier implements net.minecraft.util.IStringSerializable {
        BASIC(0, "basic"), ADVANCED(1, "advanced"), INDUSTRIAL(2, "industrial");
        private final int meta;
        private final String name;
        Tier(int meta, String name) { this.meta = meta; this.name = name; }
        public int getMeta() { return meta; }
        @Override public String getName() { return name; }
        public static Tier byMeta(int meta) {
            for (Tier tier : values()) if (tier.meta == meta) return tier;
            return BASIC;
        }
    }

    public BlockFluidTank() {
        super(Material.GLASS);
        setRegistryName(AethericFrontiers.MODID, "fluid_tank");
        setUnlocalizedName(AethericFrontiers.MODID + ".fluid_tank");
        setCreativeTab(ModItems.MACHINES_TAB);
        setHardness(2.0F);
        setResistance(6.0F);
        setDefaultState(blockState.getBaseState().withProperty(TIER, Tier.BASIC));
    }

    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public BlockRenderLayer getBlockLayer() { return BlockRenderLayer.TRANSLUCENT; }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, TIER); }
    @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(TIER, Tier.byMeta(meta)); }
    @Override public int getMetaFromState(IBlockState state) { return state.getValue(TIER).getMeta(); }
    @Override public int damageDropped(IBlockState state) { return getMetaFromState(state); }
    @Override public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (tab == getCreativeTabToDisplayOn()) for (Tier tier : Tier.values()) items.add(new ItemStack(this, 1, tier.getMeta()));
    }
    @Override public TileEntity createNewTileEntity(World world, int meta) { return new TileEntityAethericFluidTank(); }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        return FluidUtil.interactWithFluidHandler(player, hand, world, pos, side);
    }
}