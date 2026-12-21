package com.aethericfrontiers.common.registry;

import com.aethericfrontiers.common.block.OreType;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

public final class ItemBlockAethericOre extends ItemBlock {
    public ItemBlockAethericOre(Block block) {
        super(block);
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(ModItems.MATERIALS_TAB);
    }

    @Override public int getMetadata(int damage) { return damage; }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return super.getUnlocalizedName() + "." + OreType.byMetadata(stack.getMetadata()).getName();
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) {
            for (OreType type : OreType.values()) items.add(new ItemStack(this, 1, type.getMetadata()));
        }
    }
}
