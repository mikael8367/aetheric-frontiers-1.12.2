package com.aethericfrontiers.creative;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.block.ModBlocks;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;

public final class ModCreativeTabs {
    public static final CreativeTabs TECHNOLOGY = new CreativeTabs(AethericFrontiers.MODID + ".technology") {
        @Override public ItemStack getTabIconItem() {
            return ModBlocks.GENERATOR == null ? new ItemStack(Items.IRON_INGOT)
                    : new ItemStack(ModBlocks.GENERATOR, 1, 2);
        }
    };
    public static final CreativeTabs MAGIC = new CreativeTabs(AethericFrontiers.MODID + ".magic") {
        @Override public ItemStack getTabIconItem() {
            return new ItemStack(Items.ENCHANTED_BOOK);
        }
    };
    private ModCreativeTabs() {}
}
