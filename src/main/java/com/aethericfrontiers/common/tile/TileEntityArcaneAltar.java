package com.aethericfrontiers.common.tile;

import com.aethericfrontiers.common.capability.ArcaneEnergyStorage;
import com.aethericfrontiers.common.capability.IArcaneEnergy;
import com.aethericfrontiers.common.capability.ModCapabilities;
import com.aethericfrontiers.common.recipe.MachineRecipes;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.common.capabilities.Capability;

public final class TileEntityArcaneAltar extends TileEntityInventoryBase implements ITickable {
    private static final int ARCANE_CAPACITY = 8000;
    private final ArcaneEnergyStorage arcane = new ArcaneEnergyStorage(ARCANE_CAPACITY);
    private int progress;

    public TileEntityArcaneAltar() {
        super(3);
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) {
            return;
        }
        MachineRecipes.ArcaneRecipe recipe = MachineRecipes.findArcaneRecipe(getStackInSlot(0), getStackInSlot(1));
        if (recipe == null) {
            if (progress != 0) {
                progress = 0;
                markDirty();
            }
            return;
        }
        ItemStack output = getStackInSlot(2);
        ItemStack result = recipe.getOutput();
        if (!output.isEmpty() && (!ItemStack.areItemsEqual(output, result)
                || !ItemStack.areItemStackTagsEqual(output, result)
                || output.getCount() + result.getCount() > Math.min(getInventoryStackLimit(), output.getMaxStackSize()))) {
            return;
        }
        if (arcane.getArcaneStored() < recipe.getArcanePerTick()) {
            return;
        }
        arcane.extractArcane(recipe.getArcanePerTick(), false);
        progress++;
        if (progress >= recipe.getProcessTicks()) {
            getStackInSlot(0).shrink(1);
            getStackInSlot(1).shrink(1);
            if (output.isEmpty()) {
                inventory.set(2, result);
            } else {
                output.grow(result.getCount());
            }
            progress = 0;
            markDirty();
        } else if (world.getTotalWorldTime() % 20L == 0L) {
            markDirty();
        }
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        if ((index != 0 && index != 1) || stack == null || stack.isEmpty()) {
            return false;
        }
        for (MachineRecipes.ArcaneRecipe recipe : MachineRecipes.getArcaneRecipes()) {
            if (recipe.acceptsInput(stack)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canInsertItem(int index, ItemStack stack, EnumFacing direction) {
        return isItemValidForSlot(index, stack);
    }

    @Override
    public boolean canExtractItem(int index, ItemStack stack, EnumFacing direction) {
        return index == 2;
    }

    @Override
    public int getField(int id) {
        if (id == 0) {
            return arcane.getArcaneStored();
        }
        if (id == 1) {
            return progress;
        }
        return 0;
    }

    @Override
    public void setField(int id, int value) {
        if (id == 0) {
            arcane.setArcaneStored(value);
        } else if (id == 1) {
            progress = Math.max(0, Math.min(200, value));
        }
    }

    @Override
    public int getFieldCount() {
        return 2;
    }

    public int getProgress() {
        return progress;
    }

    public int getMaxProgress() {
        MachineRecipes.ArcaneRecipe recipe = MachineRecipes.findArcaneRecipe(getStackInSlot(0), getStackInSlot(1));
        return recipe == null ? 100 : recipe.getProcessTicks();
    }

    public int getArcaneStored() {
        return arcane.getArcaneStored();
    }

    public int getArcaneCapacity() {
        return ARCANE_CAPACITY;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("Progress", progress);
        arcane.writeToNBT(compound);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        progress = Math.max(0, Math.min(200, compound.getInteger("Progress")));
        arcane.readFromNBT(compound);
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return (ModCapabilities.ARCANE_ENERGY != null && capability == ModCapabilities.ARCANE_ENERGY)
                || super.hasCapability(capability, facing);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        return ModCapabilities.ARCANE_ENERGY != null && capability == ModCapabilities.ARCANE_ENERGY
                ? (T) arcane : super.getCapability(capability, facing);
    }
}
