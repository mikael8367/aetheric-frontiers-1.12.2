package com.aethericfrontiers.common.magic;

import net.minecraft.nbt.NBTTagCompound;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ManaDataTest {
    @Test
    public void manaIsCapacityBoundedAndConsumptionCannotOverdraw() {
        ManaData data = new ManaData();
        assertEquals(0, data.addMana(0, 100));
        assertEquals(80, data.addMana(80, 100));
        assertEquals(20, data.addMana(50, 100));
        assertEquals(100, data.getMana());
        assertFalse(data.consumeMana(101));
        assertFalse(data.consumeMana(-1));
        assertTrue(data.consumeMana(25));
        assertEquals(75, data.getMana());
    }

    @Test
    public void manaExperienceAndUnlockedSpellsPersistThroughNbt() {
        ManaData source = new ManaData();
        source.setMana(73);
        source.addMagicExperience(359);
        source.unlock(0);
        source.unlock(14);
        source.unlock(63);
        source.unlock(-1);

        NBTTagCompound tag = new NBTTagCompound();
        source.writeToNbt(tag);
        ManaData restored = new ManaData();
        restored.readFromNbt(tag);

        assertEquals(73, restored.getMana());
        assertEquals(359, restored.getMagicExperience());
        assertTrue(restored.isUnlocked(0));
        assertTrue(restored.isUnlocked(14));
        assertFalse(restored.isUnlocked(63));
        assertFalse(restored.isUnlocked(-1));
    }

    @Test
    public void synchronizedProgressionReplacesExperienceAndUnlockedMask() {
        ManaData data = new ManaData();
        data.addMagicExperience(100);
        data.unlock(1);

        long serverMask = (1L << 4) | (1L << 14);
        data.setMagicExperience(359);
        data.setUnlockedMask(serverMask);

        assertEquals(359, data.getMagicExperience());
        assertEquals(serverMask, data.getUnlockedMask());
        assertTrue(data.isUnlocked(4));
        assertTrue(data.isUnlocked(14));
        assertFalse(data.isUnlocked(1));

        data.setMagicExperience(-1);
        assertEquals(0, data.getMagicExperience());
    }

    @Test
    public void serializableManaProviderRoundTripsAllPlayerProgress() {
        NBTTagCompound savedPlayerData = new NBTTagCompound();
        savedPlayerData.setInteger("Mana", 73);
        savedPlayerData.setInteger("MagicExperience", 359);
        savedPlayerData.setLong("UnlockedSpells", (1L << 0) | (1L << 14));

        ManaDataProvider provider = new ManaDataProvider();
        provider.deserializeNBT(savedPlayerData);
        NBTTagCompound serialized = provider.serializeNBT();

        ManaDataProvider reloadedProvider = new ManaDataProvider();
        reloadedProvider.deserializeNBT(serialized);
        NBTTagCompound reloadedSave = reloadedProvider.serializeNBT();

        assertEquals(73, reloadedSave.getInteger("Mana"));
        assertEquals(359, reloadedSave.getInteger("MagicExperience"));
        assertEquals((1L << 0) | (1L << 14), reloadedSave.getLong("UnlockedSpells"));
    }
}
