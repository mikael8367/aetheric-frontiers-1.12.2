package com.aethericfrontiers.tile;

import mekanism.api.energy.IStrictEnergyAcceptor;
import mekanism.api.energy.IStrictEnergyOutputter;
import mekanism.api.energy.IStrictEnergyStorage;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.capabilities.Capability;

public class TileEntityEnergyCable extends TileEntity implements ITickable,
        IStrictEnergyAcceptor, IStrictEnergyOutputter, IStrictEnergyStorage {
    private double capacity() {
        if (world != null && pos != null && world.getBlockState(pos).getBlock() instanceof com.aethericfrontiers.block.BlockCable)
            return ((com.aethericfrontiers.block.BlockCable) world.getBlockState(pos).getBlock()).getCapacity();
        return 250000.0D;
    }
    private double maxTransfer() {
        if (world != null && pos != null && world.getBlockState(pos).getBlock() instanceof com.aethericfrontiers.block.BlockCable)
            return ((com.aethericfrontiers.block.BlockCable) world.getBlockState(pos).getBlock()).getTransfer();
        return 16000.0D;
    }
    private double energy;

    @Override public void update() {
        if (world == null || world.isRemote || isInvalid()) return;

        // Collect Joules from adjacent Mekanism-compatible energy outputters.
        for (EnumFacing side : EnumFacing.VALUES) {
            if (energy >= capacity()) break;
            TileEntity neighbor = world.getTileEntity(pos.offset(side));
            if (neighbor == null || neighbor instanceof TileEntityEnergyCable) continue;
            IStrictEnergyOutputter outputter = neighbor.getCapability(
                    Capabilities.ENERGY_OUTPUTTER_CAPABILITY, side.getOpposite());
            if (outputter == null || !outputter.canOutputEnergy(side.getOpposite())) continue;
            double request = Math.min(maxTransfer(), capacity() - energy);
            double simulated = Math.max(0.0D, outputter.pullEnergy(side.getOpposite(), request, true));
            double extracted = Math.max(0.0D, Math.min(request, outputter.pullEnergy(side.getOpposite(), simulated, false)));
            energy = Math.min(capacity(), energy + extracted);
        }

        // Send Joules to adjacent machines and balance energy between cable segments.
        for (EnumFacing side : EnumFacing.VALUES) {
            if (energy <= 0.000001D) break;
            TileEntity neighbor = world.getTileEntity(pos.offset(side));
            if (neighbor == null) continue;
            double amount;
            if (neighbor instanceof TileEntityEnergyCable) {
                TileEntityEnergyCable cable = (TileEntityEnergyCable) neighbor;
                // Only the segment with more stored energy sends; this prevents cable-to-cable ping-pong.
                if (energy <= cable.energy + 0.000001D) continue;
                amount = Math.min(maxTransfer(), (energy - cable.energy) / 2.0D);
                amount = Math.min(amount, energy);
                double accepted = cable.acceptEnergy(side.getOpposite(), amount, false);
                energy -= Math.min(amount, Math.max(0.0D, accepted));
                continue;
            }
            IStrictEnergyAcceptor acceptor = neighbor.getCapability(
                    Capabilities.ENERGY_ACCEPTOR_CAPABILITY, side.getOpposite());
            if (acceptor == null || !acceptor.canReceiveEnergy(side.getOpposite())) continue;
            amount = Math.min(maxTransfer(), energy);
            double simulated = Math.max(0.0D, acceptor.acceptEnergy(side.getOpposite(), amount, true));
            double accepted = Math.max(0.0D, Math.min(amount,
                    acceptor.acceptEnergy(side.getOpposite(), simulated, false)));
            energy -= accepted;
        }
        if (world.getTotalWorldTime() % 20L == 0L) markDirty();
    }

    @Override public boolean canOutputEnergy(EnumFacing side) { return side != null && energy > 0.000001D; }
    @Override public double pullEnergy(EnumFacing side, double amount, boolean simulate) {
        if (side == null || amount <= 0) return 0;
        double extracted = Math.min(energy, Math.min(amount, maxTransfer()));
        if (!simulate && extracted > 0) { energy -= extracted; markDirty(); }
        return extracted;
    }
    @Override public boolean canReceiveEnergy(EnumFacing side) { return side != null && energy < capacity(); }
    @Override public double acceptEnergy(EnumFacing side, double amount, boolean simulate) {
        if (side == null || amount <= 0) return 0;
        double accepted = Math.min(amount, Math.min(maxTransfer(), capacity() - energy));
        if (!simulate && accepted > 0) { energy += accepted; markDirty(); }
        return accepted;
    }
    @Override public double getEnergy() { return energy; }
    @Override public void setEnergy(double value) {
        energy = Math.max(0.0D, Math.min(capacity(), value));
        markDirty();
    }
    @Override public double getMaxEnergy() { return capacity(); }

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
    @Override public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        compound.setDouble("MekanismJoules", energy);
        return super.writeToNBT(compound);
    }
    @Override public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        energy = Math.max(0.0D, Math.min(capacity(), compound.getDouble("MekanismJoules")));
    }
}
