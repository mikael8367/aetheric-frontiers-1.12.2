package com.aethericfrontiers.common.capability;

import net.minecraft.nbt.NBTTagCompound;

/** Bounded mutable storage for the mod's arcane-energy capability. */
public final class ArcaneEnergyStorage implements IArcaneEnergy {
    private static final Runnable NO_OP = new Runnable() {
        @Override public void run() { }
    };
    private final int capacity;
    private final Runnable onChanged;
    private int stored;

    public ArcaneEnergyStorage() {
        this(0);
    }

    public ArcaneEnergyStorage(int capacity) {
        this(capacity, null);
    }

    public ArcaneEnergyStorage(int capacity, Runnable onChanged) {
        this.capacity = Math.max(0, capacity);
        this.onChanged = onChanged == null ? NO_OP : onChanged;
    }

    @Override
    public int receiveArcane(int maximum, boolean simulate) {
        if (maximum <= 0) {
            return 0;
        }
        int accepted = Math.min(maximum, capacity - stored);
        if (!simulate && accepted > 0) {
            stored += accepted;
            onChanged.run();
        }
        return accepted;
    }

    @Override
    public int extractArcane(int maximum, boolean simulate) {
        if (maximum <= 0) {
            return 0;
        }
        int extracted = Math.min(maximum, stored);
        if (!simulate && extracted > 0) {
            stored -= extracted;
            onChanged.run();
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
        int bounded = Math.max(0, Math.min(capacity, amount));
        if (bounded != stored) {
            stored = bounded;
            onChanged.run();
        }
    }

    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        tag.setInteger("Stored", stored);
        return tag;
    }

    public void readFromNBT(NBTTagCompound tag) {
        stored = Math.max(0, Math.min(capacity, tag.getInteger("Stored")));
    }
}
