package com.aethericfrontiers.common.tile;

import com.aethericfrontiers.common.block.BlockFluidTank;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;

public final class TileEntityAethericFluidTank extends TileEntity {
    private final FluidTank tank = new DirtyFluidTank(256000, this::markDirty) {
        @Override public int getCapacity() {
            if (world == null || pos == null) return 256000;
            BlockFluidTank.Tier tier = world.getBlockState(pos).getValue(BlockFluidTank.TIER);
            switch (tier) {
                case ADVANCED: return 64000;
                case INDUSTRIAL: return 256000;
                default: return 16000;
            }
        }
    };

    @Override public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        tank.writeToNBT(compound);
        return compound;
    }
    @Override public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        tank.readFromNBT(compound);
    }
    @Override public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
    }
    @SuppressWarnings("unchecked")
    @Override public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return (T) tank;
        return super.getCapability(capability, facing);
    }
}
