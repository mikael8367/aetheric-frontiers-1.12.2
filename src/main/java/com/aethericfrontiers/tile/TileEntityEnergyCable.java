package com.aethericfrontiers.tile;

import com.aethericfrontiers.block.BlockCable;
import mekanism.api.energy.IStrictEnergyAcceptor;
import mekanism.api.energy.IStrictEnergyOutputter;
import mekanism.api.energy.IStrictEnergyStorage;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.capabilities.Capability;

/** Mekanism Joules cable with a per-tick network throughput budget. */
public class TileEntityEnergyCable extends TileEntity implements ITickable,
        IStrictEnergyAcceptor, IStrictEnergyOutputter, IStrictEnergyStorage {
    private double energy;

    private double capacity() {
        if (world != null && pos != null && world.getBlockState(pos).getBlock() instanceof BlockCable)
            return ((BlockCable) world.getBlockState(pos).getBlock()).getCapacity();
        return 250000.0D;
    }
    private double maxTransfer() {
        if (world != null && pos != null && world.getBlockState(pos).getBlock() instanceof BlockCable)
            return ((BlockCable) world.getBlockState(pos).getBlock()).getTransfer();
        return 16000.0D;
    }

    @Override public void update() {
        if (world == null || world.isRemote || isInvalid()) return;
        double actualCapacity = capacity();
        double transferBudget = maxTransfer();
        if (energy > actualCapacity) energy = actualCapacity;
        if (energy < 0.0D) energy = 0.0D;

        // Inbound traffic has one shared budget across all six faces.
        double inboundRemaining = transferBudget;
        for (EnumFacing side : EnumFacing.VALUES) {
            if (inboundRemaining <= 0.000001D || energy >= actualCapacity) break;
            TileEntity neighbor = world.getTileEntity(pos.offset(side));
            if (neighbor == null || neighbor instanceof TileEntityEnergyCable) continue;
            IStrictEnergyOutputter outputter = neighbor.getCapability(
                    Capabilities.ENERGY_OUTPUTTER_CAPABILITY, side.getOpposite());
            if (outputter == null || !outputter.canOutputEnergy(side.getOpposite())) continue;
            double request = Math.min(inboundRemaining, actualCapacity - energy);
            double simulated = Math.max(0.0D, Math.min(request,
                    outputter.pullEnergy(side.getOpposite(), request, true)));
            if (simulated <= 0.000001D) continue;
            double extracted = Math.max(0.0D, Math.min(simulated,
                    outputter.pullEnergy(side.getOpposite(), simulated, false)));
            energy += extracted;
            inboundRemaining -= extracted;
        }

        // Outbound traffic also has one shared budget, including cable-to-cable balancing.
        double outboundRemaining = transferBudget;
        for (EnumFacing side : EnumFacing.VALUES) {
            if (outboundRemaining <= 0.000001D || energy <= 0.000001D) break;
            TileEntity neighbor = world.getTileEntity(pos.offset(side));
            if (neighbor == null) continue;
            double request;
            double accepted;
            if (neighbor instanceof TileEntityEnergyCable) {
                TileEntityEnergyCable cable = (TileEntityEnergyCable) neighbor;
                if (energy <= cable.energy + 0.000001D) continue;
                request = Math.min(outboundRemaining, Math.min(energy, (energy - cable.energy) / 2.0D));
                accepted = Math.max(0.0D, Math.min(request,
                        cable.acceptEnergy(side.getOpposite(), request, false)));
            } else {
                IStrictEnergyAcceptor acceptor = neighbor.getCapability(
                        Capabilities.ENERGY_ACCEPTOR_CAPABILITY, side.getOpposite());
                if (acceptor == null || !acceptor.canReceiveEnergy(side.getOpposite())) continue;
                request = Math.min(outboundRemaining, energy);
                double simulated = Math.max(0.0D, Math.min(request,
                        acceptor.acceptEnergy(side.getOpposite(), request, true)));
                accepted = simulated <= 0.000001D ? 0.0D : Math.max(0.0D, Math.min(simulated,
                        acceptor.acceptEnergy(side.getOpposite(), simulated, false)));
            }
            energy -= accepted;
            outboundRemaining -= accepted;
        }
        if (world.getTotalWorldTime() % 20L == 0L) markDirty();
    }

    @Override public boolean canOutputEnergy(EnumFacing side) { return side != null && energy > 0.000001D; }
    @Override public double pullEnergy(EnumFacing side, double amount, boolean simulate) {
        if (side == null || amount <= 0.0D) return 0.0D;
        double extracted = Math.min(energy, Math.min(amount, maxTransfer()));
        if (!simulate && extracted > 0.0D) { energy -= extracted; markDirty(); }
        return extracted;
    }
    @Override public boolean canReceiveEnergy(EnumFacing side) { return side != null && energy < capacity(); }
    @Override public double acceptEnergy(EnumFacing side, double amount, boolean simulate) {
        if (side == null || amount <= 0.0D) return 0.0D;
        double accepted = Math.min(amount, Math.min(maxTransfer(), capacity() - energy));
        if (!simulate && accepted > 0.0D) { energy += accepted; markDirty(); }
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
        // Do not clamp before the block tier is known; the first server tick applies its real capacity.
        energy = Math.max(0.0D, compound.getDouble("MekanismJoules"));
    }
}
