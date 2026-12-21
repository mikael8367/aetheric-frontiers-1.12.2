package com.aethericfrontiers.client;

import com.aethericfrontiers.common.magic.IManaData;
import com.aethericfrontiers.common.magic.ManaDataProvider;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class MagicClientSync {
    private static int capacity;
    private static int experience;

    private MagicClientSync() {}

    public static void apply(final int mana, final int newCapacity, final int newExperience) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() {
                capacity = Math.max(0, newCapacity);
                experience = Math.max(0, newExperience);
                if (Minecraft.getMinecraft().player != null) {
                    IManaData data = ManaDataProvider.get(Minecraft.getMinecraft().player);
                    if (data != null) data.setMana(Math.min(Math.max(0, mana), capacity));
                }
            }
        });
    }

    public static int getCapacity() { return capacity; }
    public static int getExperience() { return experience; }
}
