package com.aethericfrontiers.common.magic;

public interface IManaData {
    int getMana();
    void setMana(int value);
    int addMana(int amount, int capacity);
    boolean consumeMana(int amount);
    long getUnlockedMask();
    void setUnlockedMask(long mask);
    boolean isUnlocked(int spellId);
    void unlock(int spellId);
    int getMagicExperience();
    void setMagicExperience(int experience);
    void addMagicExperience(int amount);
    void readFromNbt(net.minecraft.nbt.NBTTagCompound tag);
    void writeToNbt(net.minecraft.nbt.NBTTagCompound tag);
}
