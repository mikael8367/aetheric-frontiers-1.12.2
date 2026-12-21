package com.aethericfrontiers.common.registry;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.block.IndustrialMachineType;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.translation.I18n;

public final class ItemBlockIndustrialMachine extends ItemBlock {
    public ItemBlockIndustrialMachine(Block block) {
        super(block);
        setHasSubtypes(true);
        setMaxDamage(0);
        setRegistryName(block.getRegistryName());
        setCreativeTab(ModItems.MACHINES_TAB);
    }

    @Override
    public int getMetadata(int damage) {
        return IndustrialMachineType.byMetadata(damage).getMetadata();
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        IndustrialMachineType type = IndustrialMachineType.byMetadata(stack.getMetadata());
        return I18n.translateToLocal("tile." + AethericFrontiers.MODID + "." + type.getName() + ".name");
    }
}
