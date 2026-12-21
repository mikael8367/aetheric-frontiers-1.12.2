package com.aethericfrontiers.common.registry;

import com.aethericfrontiers.AethericFrontiers;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.translation.I18n;

public final class ItemBlockStorage extends ItemBlock {
    public ItemBlockStorage(Block block) {
        super(block);
        setHasSubtypes(true);
        setMaxDamage(0);
        setRegistryName(block.getRegistryName());
        setCreativeTab(ModItems.MACHINES_TAB);
    }
    @Override public int getMetadata(int damage) { return damage; }
    @Override public String getItemStackDisplayName(ItemStack stack) {
        String path = getBlock().getRegistryName().getResourcePath();
        String tier = getBlock().getRegistryName().getResourcePath().equals("energy_battery")
                ? new String[]{"basic", "advanced", "elite"}[Math.max(0, Math.min(2, stack.getMetadata()))]
                : new String[]{"basic", "advanced", "industrial"}[Math.max(0, Math.min(2, stack.getMetadata()))];
        return I18n.translateToLocal("tile." + AethericFrontiers.MODID + "." + path + "_" + tier + ".name");
    }
}