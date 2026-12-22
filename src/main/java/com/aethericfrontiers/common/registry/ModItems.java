package com.aethericfrontiers.common.registry;

import com.aethericfrontiers.AethericFrontiers;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class ModItems {
    public static final CreativeTabs MACHINES_TAB = new CreativeTabs(AethericFrontiers.MODID + ".machines") {
        @Override
        public ItemStack getTabIconItem() { return new ItemStack(ModBlocks.INDUSTRIAL_CRUSHER); }
    };

    public static final CreativeTabs MAGIC_TAB = new CreativeTabs(AethericFrontiers.MODID + ".magic") {
        @Override
        public ItemStack getTabIconItem() { return new ItemStack(AETHERIC_CRYSTAL); }
    };

    public static final CreativeTabs MATERIALS_TAB = new CreativeTabs(AethericFrontiers.MODID + ".materials") {
        @Override
        public ItemStack getTabIconItem() { return new ItemStack(AETHERIC_CRYSTAL); }
    };

    public static final Item AETHERIC_CRYSTAL = item("aetheric_crystal");
    public static final Item IRON_DUST = item("iron_dust");
    public static final Item GOLD_DUST = item("gold_dust");
    public static final Item AETHERIUM_INGOT = item("aetherium_ingot");
    public static final Item STEEL_INGOT = item("steel_ingot");
    public static final Item AETHERITE_INGOT = item("aetherite_ingot");
    public static final Item COPPER_DUST = item("copper_dust");
    public static final Item TIN_DUST = item("tin_dust");
    public static final Item OSMIUM_DUST = item("osmium_dust");
    public static final Item URANIUM_DUST = item("uranium_dust");
    public static final Item SILVER_DUST = item("silver_dust");
    public static final Item LEAD_DUST = item("lead_dust");
    public static final Item COPPER_INGOT = item("copper_ingot");
    public static final Item TIN_INGOT = item("tin_ingot");
    public static final Item OSMIUM_INGOT = item("osmium_ingot");
    public static final Item URANIUM_INGOT = item("uranium_ingot");
    public static final Item SILVER_INGOT = item("silver_ingot");
    public static final Item LEAD_INGOT = item("lead_ingot");
    public static final Item NICKEL_DUST = item("nickel_dust");
    public static final Item LITHIUM_DUST = item("lithium_dust");
    public static final Item PLATINUM_DUST = item("platinum_dust");
    public static final Item NICKEL_INGOT = item("nickel_ingot");
    public static final Item LITHIUM_INGOT = item("lithium_ingot");
    public static final Item PLATINUM_INGOT = item("platinum_ingot");

    private ModItems() { }

    private static Item item(String name) {
        return new Item().setRegistryName(AethericFrontiers.MODID, name)
                .setUnlocalizedName(AethericFrontiers.MODID + "." + name)
                .setCreativeTab(MATERIALS_TAB);
    }
}
