package com.aethericfrontiers.tile;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class TileEntityFluidPipe extends TileEntity implements ITickable {
    private int cooldown;
    @Override public void update() {
        if (world == null || world.isRemote || isInvalid() || ++cooldown < 4) return;
        cooldown = 0;
        for (EnumFacing from : EnumFacing.values()) {
            TileEntity sourceTile = world.getTileEntity(pos.offset(from));
            if (sourceTile == null || sourceTile instanceof TileEntityFluidPipe) continue;
            IFluidHandler source = sourceTile.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, from.getOpposite());
            if (source == null) continue;
            FluidStack simulated = source.drain(250, false);
            if (simulated == null || simulated.amount <= 0) continue;
            for (EnumFacing to : EnumFacing.values()) {
                if (to == from) continue;
                TileEntity targetTile = world.getTileEntity(pos.offset(to));
                if (targetTile == null || targetTile instanceof TileEntityFluidPipe) continue;
                IFluidHandler target = targetTile.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, to.getOpposite());
                if (target == null) continue;
                int accepted = target.fill(simulated, false);
                if (accepted <= 0) continue;
                FluidStack drained = source.drain(accepted, true);
                if (drained != null && drained.amount > 0) {
                    int filled = target.fill(drained, true);
                    if (filled < drained.amount) {
                        FluidStack excess = drained.copy(); excess.amount -= filled;
                        source.fill(excess, true);
                    }
                    if (filled > 0) { sourceTile.markDirty(); targetTile.markDirty(); markDirty(); return; }
                }
            }
        }
    }
}