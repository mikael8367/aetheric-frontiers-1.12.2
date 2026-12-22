package com.aethericfrontiers.common.magic;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.WorldSavedData;

/** Records the effective magic dimension ID in each world save. */
public final class MagicDimensionSaveData extends WorldSavedData {
    public static final String DATA_NAME = "aethericfrontiers_magic_dimension";
    private static final String DIMENSION_ID_KEY = "DimensionId";

    private int dimensionId;
    private boolean initialized;

    public MagicDimensionSaveData() {
        this(DATA_NAME);
    }

    public MagicDimensionSaveData(String name) {
        super(name);
    }

    public MagicDimensionSaveData(int dimensionId) {
        this();
        setDimensionId(dimensionId);
    }

    public int getDimensionId() {
        return dimensionId;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public void setDimensionId(int dimensionId) {
        this.dimensionId = dimensionId;
        this.initialized = true;
        markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        initialized = tag.hasKey(DIMENSION_ID_KEY);
        if (initialized) dimensionId = tag.getInteger(DIMENSION_ID_KEY);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        if (initialized) tag.setInteger(DIMENSION_ID_KEY, dimensionId);
        return tag;
    }
}
