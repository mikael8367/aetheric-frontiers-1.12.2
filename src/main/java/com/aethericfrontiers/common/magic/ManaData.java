package com.aethericfrontiers.common.magic;

import net.minecraft.nbt.NBTTagCompound;

public final class ManaData implements IManaData {
    private int mana;
    private int magicExperience;
    private long unlockedMask = 0L;

    @Override public int getMana() { return mana; }
    @Override public void setMana(int value) { mana = Math.max(0, value); }

    @Override
    public int addMana(int amount, int capacity) {
        if (amount <= 0) return 0;
        int accepted = Math.min(amount, Math.max(0, capacity - mana));
        mana += accepted;
        return accepted;
    }

    @Override
    public boolean consumeMana(int amount) {
        if (amount < 0 || mana < amount) return false;
        mana -= amount;
        return true;
    }

    @Override public long getUnlockedMask() { return unlockedMask; }
    @Override public void setUnlockedMask(long mask) { unlockedMask = mask; }
    @Override public boolean isUnlocked(int spellId) {
        return spellId >= 0 && spellId < 63 && (unlockedMask & (1L << spellId)) != 0L;
    }
    @Override public void unlock(int spellId) {
        if (spellId >= 0 && spellId < 63) unlockedMask |= (1L << spellId);
    }
    @Override public int getMagicExperience() { return magicExperience; }
    @Override public void setMagicExperience(int experience) { magicExperience = Math.max(0, experience); }
    @Override public void addMagicExperience(int amount) {
        if (amount > 0) magicExperience = Math.min(Integer.MAX_VALUE - amount, magicExperience) + amount;
    }

    @Override
    public void readFromNbt(NBTTagCompound tag) {
        mana = Math.max(0, tag.getInteger("Mana"));
        magicExperience = Math.max(0, tag.getInteger("MagicExperience"));
        unlockedMask = tag.getLong("UnlockedSpells");
    }

    @Override
    public void writeToNbt(NBTTagCompound tag) {
        tag.setInteger("Mana", mana);
        tag.setInteger("MagicExperience", magicExperience);
        tag.setLong("UnlockedSpells", unlockedMask);
    }

    public void copyFrom(IManaData source) {
        if (source == null) return;
        mana = source.getMana();
        magicExperience = source.getMagicExperience();
        unlockedMask = source.getUnlockedMask();
    }
}
