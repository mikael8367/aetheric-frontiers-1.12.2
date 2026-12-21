package com.aethericfrontiers.common.magic.tile;

import com.aethericfrontiers.common.magic.item.MagicItems;
import com.aethericfrontiers.common.tile.TileEntityInventoryBase;
import net.minecraft.item.ItemStack;

public final class TileEntityInfusionPedestal extends TileEntityInventoryBase {
    public TileEntityInfusionPedestal() { super(1); }

    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (slot != 0 || stack == null || stack.isEmpty()) return false;
        for (net.minecraft.item.Item essence : MagicItems.ESSENCES) if (stack.getItem() == essence) return true;
        return false;
    }

    public boolean holdsEssence(int elementIndex) {
        ItemStack stack = getStackInSlot(0);
        return elementIndex >= 0 && elementIndex < MagicItems.ESSENCES.length
                && !stack.isEmpty() && stack.getItem() == MagicItems.ESSENCES[elementIndex];
    }
}
