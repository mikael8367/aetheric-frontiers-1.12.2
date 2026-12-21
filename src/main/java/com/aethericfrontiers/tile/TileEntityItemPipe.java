package com.aethericfrontiers.tile;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraft.item.ItemStack;

public class TileEntityItemPipe extends TileEntity implements ITickable {
    private int cooldown;
    @Override public void update() {
        if (world == null || world.isRemote || isInvalid() || ++cooldown < 4) return;
        cooldown = 0;
        for (EnumFacing from : EnumFacing.values()) {
            TileEntity sourceTile = world.getTileEntity(pos.offset(from));
            if (sourceTile == null || sourceTile instanceof TileEntityItemPipe) continue;
            IItemHandler source = sourceTile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, from.getOpposite());
            if (source == null) continue;
            for (int slot = 0; slot < source.getSlots(); slot++) {
                ItemStack simulated = source.extractItem(slot, 1, true);
                if (simulated.isEmpty()) continue;
                for (EnumFacing to : EnumFacing.values()) {
                    if (to == from) continue;
                    TileEntity targetTile = world.getTileEntity(pos.offset(to));
                    if (targetTile == null || targetTile instanceof TileEntityItemPipe) continue;
                    IItemHandler target = targetTile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, to.getOpposite());
                    if (target == null) continue;
                    ItemStack extracted = source.extractItem(slot, 1, false);
                    if (extracted.isEmpty()) continue;
                    ItemStack remainder = extracted;
                    for (int targetSlot = 0; targetSlot < target.getSlots() && !remainder.isEmpty(); targetSlot++)
                        remainder = target.insertItem(targetSlot, remainder, false);
                    if (!remainder.isEmpty()) {
                        ItemStack restore = remainder;
                        for (int restoreSlot = 0; restoreSlot < source.getSlots() && !restore.isEmpty(); restoreSlot++)
                            restore = source.insertItem(restoreSlot, restore, false);
                    } else {
                        sourceTile.markDirty(); targetTile.markDirty(); markDirty();
                        return;
                    }
                }
            }
        }
    }
}