package com.aethericfrontiers.common.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.registry.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

public final class BlockAethericOre extends Block {
    public static final PropertyEnum<OreType> TYPE = PropertyEnum.create("type", OreType.class);

    public BlockAethericOre() {
        super(Material.ROCK);
        setRegistryName(AethericFrontiers.MODID, "aetheric_ore");
        setUnlocalizedName(AethericFrontiers.MODID + ".aetheric_ore");
        setCreativeTab(ModItems.MATERIALS_TAB);
        setHardness(3.2F);
        setResistance(5.0F);
        setDefaultState(blockState.getBaseState().withProperty(TYPE, OreType.COPPER));
        for (OreType type : OreType.values()) {
            setHarvestLevel("pickaxe", type.getHarvestLevel(), getDefaultState().withProperty(TYPE, type));
        }
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, TYPE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(TYPE, OreType.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(TYPE).getMetadata();
    }

    @Override
    public int damageDropped(IBlockState state) {
        return getMetaFromState(state);
    }

    @Override
    public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (tab == getCreativeTabToDisplayOn()) {
            for (OreType type : OreType.values()) items.add(new ItemStack(this, 1, type.getMetadata()));
        }
    }
}
