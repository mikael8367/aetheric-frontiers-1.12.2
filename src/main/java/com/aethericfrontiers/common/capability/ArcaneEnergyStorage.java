package com.aethericfrontiers.common.capability;

import net.minecraft.nbt.NBTTagCompound;

/** Bounded mutable storage for the mod's arcane-energy capability. */
public final class ArcaneEnergyStorage implements IArcaneEnergy {
    private final int capacity;
    private int stored;

    public ArcaneEnergyStorage() {
        this(0);
    }

    public ArcaneEnergyStorage(int capacity) {
        this.capacity = Math.max(0, capacity);
    }

    @Override
    public int receiveArcane(int maximum, boolean simulate) {
        if (maximum <= 0) {
            return 0;
        }
        int accepted = Math.min(maximum, capacity - stored);
        if (!simulate) {
            stored += accepted;
        }
        return accepted;
    }

    @Override
    public int extractArcane(int maximum, boolean simulate) {
        if (maximum <= 0) {
            return 0;
        }
        int extracted = Math.min(maximum, stored);
        if (!simulate) {
            stored -= extracted;
        }
        return extracted;
    }

    @Override
    public int getArcaneStored() {
        return stored;
    }

    @Override
    public int getMaxArcaneStored() {
        return capacity;
    }

    @Override
    public void setArcaneStored(int amount) {
        stored = Math.max(0, Math.min(capacity, amount));
    }

    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        tag.setInteger("Stored", stored);
        return tag;
    }

    public void readFromNBT(NBTTagCompound tag) {
        setArcaneStored(tag.getInteger("Stored"));
    }
}
