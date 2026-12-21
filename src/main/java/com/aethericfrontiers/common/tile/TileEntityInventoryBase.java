package com.aethericfrontiers.common.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import java.util.Arrays;

/** Shared persistent inventory and sided item-handler implementation for machines. */
public abstract class TileEntityInventoryBase extends TileEntity implements ISidedInventory {
    protected final NonNullList<ItemStack> inventory;
    private final SidedInvWrapper[] itemHandlers;
    private final int[] allSlots;
    protected String customName;

    protected TileEntityInventoryBase(int inventorySize) {
        inventory = NonNullList.withSize(Math.max(0, inventorySize), ItemStack.EMPTY);
        allSlots = new int[inventory.size()];
        for (int i = 0; i < allSlots.length; i++) {
            allSlots[i] = i;
        }
        itemHandlers = new SidedInvWrapper[EnumFacing.values().length];
        for (EnumFacing facing : EnumFacing.values()) {
            itemHandlers[facing.ordinal()] = new SidedInvWrapper(this, facing);
        }
    }

    @Override
    public int getSizeInventory() {
        return inventory.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : inventory) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return index >= 0 && index < inventory.size() ? inventory.get(index) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        if (index < 0 || index >= inventory.size() || count <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack result = net.minecraft.inventory.ItemStackHelper.getAndSplit(inventory, index, count);
        if (!result.isEmpty()) {
            markDirty();
        }
        return result;
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        if (index < 0 || index >= inventory.size()) {
            return ItemStack.EMPTY;
        }
        ItemStack result = net.minecraft.inventory.ItemStackHelper.getAndRemove(inventory, index);
        if (!result.isEmpty()) {
            markDirty();
        }
        return result;
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        if (index < 0 || index >= inventory.size()) {
            return;
        }
        ItemStack safeStack = stack == null ? ItemStack.EMPTY : stack;
        if (!safeStack.isEmpty() && safeStack.getCount() > getInventoryStackLimit()) {
            safeStack = safeStack.copy();
            safeStack.setCount(getInventoryStackLimit());
        }
        inventory.set(index, safeStack);
        markDirty();
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return world != null && !isInvalid() && world.getTileEntity(pos) == this
                && player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public void openInventory(EntityPlayer player) {
    }

    @Override
    public void closeInventory(EntityPlayer player) {
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return index >= 0 && index < inventory.size();
    }

    @Override
    public int[] getSlotsForFace(EnumFacing side) {
        return Arrays.copyOf(allSlots, allSlots.length);
    }

    @Override
    public boolean canInsertItem(int index, ItemStack itemStackIn, EnumFacing direction) {
        return isItemValidForSlot(index, itemStackIn);
    }

    @Override
    public boolean canExtractItem(int index, ItemStack stack, EnumFacing direction) {
        return true;
    }

    @Override
    public String getName() {
        return customName == null || customName.isEmpty() ? "container.aethericfrontiers.machine" : customName;
    }

    @Override
    public boolean hasCustomName() {
        return customName != null && !customName.isEmpty();
    }

    @Override
    public ITextComponent getDisplayName() {
        return new TextComponentString(getName());
    }

    @Override
    public int getField(int id) {
        return 0;
    }

    @Override
    public void setField(int id, int value) {
    }

    @Override
    public int getFieldCount() {
        return 0;
    }

    @Override
    public void clear() {
        for (int i = 0; i < inventory.size(); i++) {
            inventory.set(i, ItemStack.EMPTY);
        }
        markDirty();
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        net.minecraft.inventory.ItemStackHelper.saveAllItems(compound, inventory);
        if (hasCustomName()) {
            compound.setString("CustomName", customName);
        }
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        net.minecraft.inventory.ItemStackHelper.loadAllItems(compound, inventory);
        customName = compound.hasKey("CustomName", 8) ? compound.getString("CustomName") : null;
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            EnumFacing selected = facing == null ? EnumFacing.UP : facing;
            return (T) itemHandlers[selected.ordinal()];
        }
        return super.getCapability(capability, facing);
    }
}
