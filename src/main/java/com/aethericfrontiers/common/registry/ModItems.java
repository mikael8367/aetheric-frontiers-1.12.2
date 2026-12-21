package com.aethericfrontiers.common.registry;

import com.aethericfrontiers.AethericFrontiers;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.aethericfrontiers.common.registry.ModBlocks;

public final class ModItems {
    public static final CreativeTabs MACHINES_TAB = new CreativeTabs(AethericFrontiers.MODID + ".machines") {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(ModBlocks.INDUSTRIAL_CRUSHER);
        }
    };

    public static final CreativeTabs MAGIC_TAB = new CreativeTabs(AethericFrontiers.MODID + ".magic") {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(AETHERIC_CRYSTAL);
        }
    };

    public static final CreativeTabs MATERIALS_TAB = new CreativeTabs(AethericFrontiers.MODID + ".materials") {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(AETHERIC_CRYSTAL);
        }
    };

    public static final Item AETHERIC_CRYSTAL = item("aetheric_crystal");
    public static final Item IRON_DUST = item("iron_dust");
    public static final Item GOLD_DUST = item("gold_dust");
    public static final Item AETHERIUM_INGOT = item("aetherium_ingot");

    private ModItems() {
    }

    private static Item item(String name) {
        return new Item().setRegistryName(AethericFrontiers.MODID, name)
                .setUnlocalizedName(AethericFrontiers.MODID + "." + name)
                .setCreativeTab(MATERIALS_TAB);
    }
}
