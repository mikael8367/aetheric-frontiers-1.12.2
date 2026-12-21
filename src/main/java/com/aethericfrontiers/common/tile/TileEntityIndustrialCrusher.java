package com.aethericfrontiers.common.tile;

import com.aethericfrontiers.common.recipe.MachineRecipes;
import com.aethericfrontiers.common.capability.BoundedEnergyStorage;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;

public final class TileEntityIndustrialCrusher extends TileEntityInventoryBase implements ITickable {
    private static final int ENERGY_CAPACITY = 16000;
    private final BoundedEnergyStorage energy = new BoundedEnergyStorage(ENERGY_CAPACITY, 600, 600);
    private int progress;

    public TileEntityIndustrialCrusher() {
        super(2);
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) {
            return;
        }
        MachineRecipes.CrusherRecipe recipe = MachineRecipes.findCrusherRecipe(getStackInSlot(0));
        if (recipe == null) {
            if (progress != 0) {
                progress = 0;
                markDirty();
            }
            return;
        }
        ItemStack output = getStackInSlot(1);
        ItemStack result = recipe.getOutput();
        if (!output.isEmpty() && (!ItemStack.areItemsEqual(output, result)
                || !ItemStack.areItemStackTagsEqual(output, result)
                || output.getCount() + result.getCount() > Math.min(getInventoryStackLimit(), output.getMaxStackSize()))) {
            return;
        }
        if (energy.getEnergyStored() < recipe.getEnergyPerTick()) {
            return;
        }
        energy.extractEnergy(recipe.getEnergyPerTick(), false);
        progress++;
        if (progress >= recipe.getProcessTicks()) {
            getStackInSlot(0).shrink(1);
            if (output.isEmpty()) {
                inventory.set(1, result);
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
        return index == 0 && MachineRecipes.findCrusherRecipe(stack) != null;
    }

    @Override
    public boolean canInsertItem(int index, ItemStack stack, EnumFacing direction) {
        return index == 0 && isItemValidForSlot(index, stack);
    }

    @Override
    public boolean canExtractItem(int index, ItemStack stack, EnumFacing direction) {
        return index == 1;
    }

    @Override
    public int getField(int id) {
        if (id == 0) {
            return energy.getEnergyStored();
        }
        if (id == 1) {
            return progress;
        }
        return 0;
    }

    @Override
    public void setField(int id, int value) {
        if (id == 0) {
            energy.setEnergyStored(value);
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
        MachineRecipes.CrusherRecipe recipe = MachineRecipes.findCrusherRecipe(getStackInSlot(0));
        return recipe == null ? 80 : recipe.getProcessTicks();
    }

    public int getEnergyStored() {
        return energy.getEnergyStored();
    }

    public int getEnergyCapacity() {
        return ENERGY_CAPACITY;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("ForgeEnergy", energy.getEnergyStored());
        compound.setInteger("Progress", progress);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        energy.setEnergyStored(compound.getInteger("ForgeEnergy"));
        progress = Math.max(0, Math.min(200, compound.getInteger("Progress")));
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityEnergy.ENERGY || super.hasCapability(capability, facing);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        return capability == CapabilityEnergy.ENERGY ? (T) energy : super.getCapability(capability, facing);
    }
}
