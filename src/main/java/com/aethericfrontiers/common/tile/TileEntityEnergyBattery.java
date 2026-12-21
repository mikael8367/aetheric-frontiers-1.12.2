package com.aethericfrontiers.common.tile;

import com.aethericfrontiers.common.block.BlockEnergyBattery;
import com.aethericfrontiers.common.block.BlockEnergyBattery.Tier;
import mekanism.api.energy.IStrictEnergyAcceptor;
import mekanism.api.energy.IStrictEnergyOutputter;
import mekanism.api.energy.IStrictEnergyStorage;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;

public final class TileEntityEnergyBattery extends TileEntity implements
        IStrictEnergyAcceptor, IStrictEnergyOutputter, IStrictEnergyStorage {
    private double stored;

    private double capacity() {
        if (world == null || pos == null) return 16000000.0D;
        Tier tier = world.getBlockState(pos).getValue(BlockEnergyBattery.TIER);
        switch (tier) {
            case ADVANCED: return 4000000.0D;
            case ELITE: return 16000000.0D;
            default: return 1000000.0D;
        }
    }

    @Override public boolean canReceiveEnergy(EnumFacing side) { return stored < capacity(); }
    @Override public double acceptEnergy(EnumFacing side, double amount, boolean simulate) {
        if (amount <= 0.0D || !canReceiveEnergy(side)) return 0.0D;
        double accepted = Math.min(Math.min(amount, 8000.0D), capacity() - stored);
        if (!simulate && accepted > 0.0D) { stored += accepted; markDirty(); }
        return accepted;
    }
    @Override public boolean canOutputEnergy(EnumFacing side) { return stored > 0.000001D; }
    @Override public double pullEnergy(EnumFacing side, double amount, boolean simulate) {
        if (amount <= 0.0D || !canOutputEnergy(side)) return 0.0D;
        double extracted = Math.min(Math.min(amount, 8000.0D), stored);
        if (!simulate && extracted > 0.0D) { stored -= extracted; markDirty(); }
        return extracted;
    }
    @Override public double getEnergy() { return stored; }
    @Override public void setEnergy(double value) { stored = Math.max(0.0D, Math.min(capacity(), value)); markDirty(); }
    @Override public double getMaxEnergy() { return capacity(); }

    @Override public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setDouble("BatteryJoules", stored);
        return compound;
    }
    @Override public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        stored = Math.max(0.0D, Math.min(capacity(), compound.getDouble("BatteryJoules")));
    }
    @Override public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == Capabilities.ENERGY_ACCEPTOR_CAPABILITY
                || capability == Capabilities.ENERGY_OUTPUTTER_CAPABILITY
                || capability == Capabilities.ENERGY_STORAGE_CAPABILITY
                || super.hasCapability(capability, facing);
    }
    @SuppressWarnings("unchecked")
    @Override public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == Capabilities.ENERGY_ACCEPTOR_CAPABILITY
                || capability == Capabilities.ENERGY_OUTPUTTER_CAPABILITY
                || capability == Capabilities.ENERGY_STORAGE_CAPABILITY) return (T) this;
        return super.getCapability(capability, facing);
    }
}