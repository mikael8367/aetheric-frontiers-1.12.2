package com.aethericfrontiers.common.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.registry.ModItems;
import com.aethericfrontiers.common.tile.TileEntityEnergyBattery;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class BlockEnergyBattery extends BlockContainer {
    public static final PropertyEnum<Tier> TIER = PropertyEnum.create("tier", Tier.class);

    public enum Tier implements net.minecraft.util.IStringSerializable {
        BASIC(0, "basic"), ADVANCED(1, "advanced"), ELITE(2, "elite");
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

    public BlockEnergyBattery() {
        super(Material.IRON);
        setRegistryName(AethericFrontiers.MODID, "energy_battery");
        setUnlocalizedName(AethericFrontiers.MODID + ".energy_battery");
        setCreativeTab(ModItems.MACHINES_TAB);
        setHardness(4.0F);
        setResistance(10.0F);
        setDefaultState(blockState.getBaseState().withProperty(TIER, Tier.BASIC));
    }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, TIER); }
    @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(TIER, Tier.byMeta(meta)); }
    @Override public int getMetaFromState(IBlockState state) { return state.getValue(TIER).getMeta(); }
    @Override public int damageDropped(IBlockState state) { return getMetaFromState(state); }
    @Override public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (tab == getCreativeTabToDisplayOn()) for (Tier tier : Tier.values()) items.add(new ItemStack(this, 1, tier.getMeta()));
    }
    @Override public TileEntity createNewTileEntity(World world, int meta) { return new TileEntityEnergyBattery(); }
}