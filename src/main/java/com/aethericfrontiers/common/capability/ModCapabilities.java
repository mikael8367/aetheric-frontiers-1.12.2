package com.aethericfrontiers.common.capability;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;

public final class ModCapabilities {
    @CapabilityInject(IArcaneEnergy.class)
    public static Capability<IArcaneEnergy> ARCANE_ENERGY = null;

    private static boolean registered;

    private ModCapabilities() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        CapabilityManager.INSTANCE.register(IArcaneEnergy.class, new Capability.IStorage<IArcaneEnergy>() {
            @Override
            public NBTBase writeNBT(Capability<IArcaneEnergy> capability, IArcaneEnergy instance, EnumFacing side) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setInteger("Stored", instance.getArcaneStored());
                return tag;
            }

            @Override
            public void readNBT(Capability<IArcaneEnergy> capability, IArcaneEnergy instance, EnumFacing side, NBTBase nbt) {
                if (nbt instanceof NBTTagCompound) {
                    instance.setArcaneStored(((NBTTagCompound) nbt).getInteger("Stored"));
                }
            }
        }, ArcaneEnergyStorage::new);
        registered = true;
    }
}
