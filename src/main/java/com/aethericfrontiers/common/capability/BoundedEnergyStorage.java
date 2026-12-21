package com.aethericfrontiers.common.capability;

import net.minecraftforge.energy.EnergyStorage;

/** EnergyStorage with an explicit bounded state setter for NBT and container synchronization. */
public final class BoundedEnergyStorage extends EnergyStorage {
    public BoundedEnergyStorage(int capacity, int maxReceive, int maxExtract) {
        super(capacity, maxReceive, maxExtract);
    }

    public void setEnergyStored(int amount) {
        energy = Math.max(0, Math.min(getMaxEnergyStored(), amount));
    }
}
