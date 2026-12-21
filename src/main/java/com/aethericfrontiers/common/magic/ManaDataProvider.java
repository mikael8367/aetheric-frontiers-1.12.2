package com.aethericfrontiers.common.magic;

import com.aethericfrontiers.AethericFrontiers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

public final class ManaDataProvider implements ICapabilitySerializable<NBTTagCompound> {
    public static final ResourceLocation KEY = new ResourceLocation(AethericFrontiers.MODID, "player_mana");
    @CapabilityInject(IManaData.class)
    public static Capability<IManaData> CAPABILITY = null;
    private final IManaData data = new ManaData();

    public static void register() {
        CapabilityManager.INSTANCE.register(IManaData.class, new Capability.IStorage<IManaData>() {
            @Override
            public NBTBase writeNBT(Capability<IManaData> capability, IManaData instance, EnumFacing side) {
                NBTTagCompound tag = new NBTTagCompound();
                instance.writeToNbt(tag);
                return tag;
            }

            @Override
            public void readNBT(Capability<IManaData> capability, IManaData instance, EnumFacing side, NBTBase nbt) {
                if (nbt instanceof NBTTagCompound) instance.readFromNbt((NBTTagCompound) nbt);
            }
        }, ManaData::new);
    }

    public static IManaData get(Entity entity) {
        return entity == null || CAPABILITY == null ? null : entity.getCapability(CAPABILITY, null);
    }

    public static int capacity(EntityPlayer player) {
        return Math.max(0, MagicConfig.baseManaCapacity + MagicEquipment.bonusManaCapacity(player));
    }

    @Override public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CAPABILITY;
    }

    @SuppressWarnings("unchecked")
    @Override public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        return capability == CAPABILITY ? (T) data : null;
    }

    @Override public NBTTagCompound serializeNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        data.writeToNbt(tag);
        return tag;
    }

    @Override public void deserializeNBT(NBTTagCompound nbt) { data.readFromNbt(nbt); }
}
