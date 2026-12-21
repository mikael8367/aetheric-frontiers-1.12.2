package com.aethericfrontiers.common.tile;

import com.aethericfrontiers.common.capability.ArcaneEnergyStorage;
import com.aethericfrontiers.common.capability.BoundedEnergyStorage;
import com.aethericfrontiers.common.capability.IArcaneEnergy;
import com.aethericfrontiers.common.capability.ModCapabilities;
import com.aethericfrontiers.common.registry.ModItems;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;

public final class TileEntityConfluxCore extends TileEntityInventoryBase implements ITickable {
    private static final int ENERGY_CAPACITY = 12000;
    private static final int ARCANE_CAPACITY = 8000;
    private static final int ENERGY_PER_CRYSTAL = 2000;
    private static final int ARCANE_PER_CRYSTAL = 1000;
    private static final int TRANSFER_RATE = 250;
    private static final int ARCANE_TRANSFER_RATE = 100;

    private final BoundedEnergyStorage energy = new BoundedEnergyStorage(ENERGY_CAPACITY, 400, 400);
    private final ArcaneEnergyStorage arcane = new ArcaneEnergyStorage(ARCANE_CAPACITY);
    private int generationTicks;

    public TileEntityConfluxCore() {
        super(1);
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) {
            return;
        }

        boolean changed = false;
        generationTicks++;
        if (generationTicks >= 20) {
            generationTicks = 0;
            ItemStack fuel = getStackInSlot(0);
            if (!fuel.isEmpty() && fuel.getItem() == ModItems.AETHERIC_CRYSTAL
                    && ENERGY_CAPACITY - energy.getEnergyStored() >= ENERGY_PER_CRYSTAL
                    && ARCANE_CAPACITY - arcane.getArcaneStored() >= ARCANE_PER_CRYSTAL) {
                fuel.shrink(1);
                energy.receiveEnergy(ENERGY_PER_CRYSTAL, false);
                arcane.receiveArcane(ARCANE_PER_CRYSTAL, false);
                changed = true;
            }
        }

        if (world.getTotalWorldTime() % 5L == 0L) {
            changed |= distributeEnergy();
        }
        if (changed || world.getTotalWorldTime() % 20L == 0L) {
            markDirty();
        }
    }

    private boolean distributeEnergy() {
        boolean changed = false;
        for (EnumFacing side : EnumFacing.values()) {
            TileEntity neighbor = world.getTileEntity(pos.offset(side));
            if (neighbor == null) {
                continue;
            }
            EnumFacing receivingSide = side.getOpposite();
            if (neighbor.hasCapability(CapabilityEnergy.ENERGY, receivingSide)) {
                IEnergyStorage target = neighbor.getCapability(CapabilityEnergy.ENERGY, receivingSide);
                if (target != null && target.canReceive()) {
                    int offered = energy.extractEnergy(TRANSFER_RATE, true);
                    int accepted = target.receiveEnergy(offered, false);
                    if (accepted > 0) {
                        energy.extractEnergy(accepted, false);
                        changed = true;
                    }
                }
            }
            if (ModCapabilities.ARCANE_ENERGY != null
                    && neighbor.hasCapability(ModCapabilities.ARCANE_ENERGY, receivingSide)) {
                IArcaneEnergy target = neighbor.getCapability(ModCapabilities.ARCANE_ENERGY, receivingSide);
                if (target != null) {
                    int offered = arcane.extractArcane(ARCANE_TRANSFER_RATE, true);
                    int accepted = target.receiveArcane(offered, false);
                    if (accepted > 0) {
                        arcane.extractArcane(accepted, false);
                        changed = true;
                    }
                }
            }
        }
        return changed;
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return index == 0 && stack != null && !stack.isEmpty() && stack.getItem() == ModItems.AETHERIC_CRYSTAL;
    }

    @Override
    public boolean canExtractItem(int index, ItemStack stack, EnumFacing direction) {
        return false;
    }

    @Override
    public int getField(int id) {
        if (id == 0) {
            return energy.getEnergyStored();
        }
        if (id == 1) {
            return arcane.getArcaneStored();
        }
        return 0;
    }

    @Override
    public void setField(int id, int value) {
        if (id == 0) {
            energy.setEnergyStored(value);
        } else if (id == 1) {
            arcane.setArcaneStored(value);
        }
    }

    @Override
    public int getFieldCount() {
        return 2;
    }

    public int getFieldMaxEnergy() {
        return ENERGY_CAPACITY;
    }

    public int getFieldMaxArcane() {
        return ARCANE_CAPACITY;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("ForgeEnergy", energy.getEnergyStored());
        compound.setInteger("GenerationTicks", generationTicks);
        arcane.writeToNBT(compound);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        energy.setEnergyStored(compound.getInteger("ForgeEnergy"));
        generationTicks = Math.max(0, compound.getInteger("GenerationTicks")) % 20;
        arcane.readFromNBT(compound);
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityEnergy.ENERGY
                || (ModCapabilities.ARCANE_ENERGY != null && capability == ModCapabilities.ARCANE_ENERGY)
                || super.hasCapability(capability, facing);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityEnergy.ENERGY) {
            return (T) energy;
        }
        if (ModCapabilities.ARCANE_ENERGY != null && capability == ModCapabilities.ARCANE_ENERGY) {
            return (T) arcane;
        }
        return super.getCapability(capability, facing);
    }
}
