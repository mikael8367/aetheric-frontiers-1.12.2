package com.aethericfrontiers.common.magic;

import net.minecraft.nbt.NBTTagCompound;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MagicDimensionSaveDataTest {
    @Test
    public void effectiveDimensionIdRoundTripsThroughWorldNbt() {
        MagicDimensionSaveData original = new MagicDimensionSaveData(-72);
        NBTTagCompound saved = original.writeToNBT(new NBTTagCompound());

        MagicDimensionSaveData restored = new MagicDimensionSaveData();
        restored.readFromNBT(saved);

        assertTrue(restored.isInitialized());
        assertEquals(-72, restored.getDimensionId());
    }

    @Test
    public void mapStorageStringConstructorSupportsEmptyLegacyData() {
        MagicDimensionSaveData data = new MagicDimensionSaveData(MagicDimensionSaveData.DATA_NAME);
        data.readFromNBT(new NBTTagCompound());
        assertFalse(data.isInitialized());
    }

    @Test
    public void legacyEmptyDataCanBeInitializedWithoutRejectingNegativeIds() {
        MagicDimensionSaveData data = new MagicDimensionSaveData();
        data.readFromNBT(new NBTTagCompound());
        assertFalse(data.isInitialized());

        data.setDimensionId(-4096);
        assertTrue(data.isInitialized());
        assertEquals(-4096, data.getDimensionId());
    }
}
