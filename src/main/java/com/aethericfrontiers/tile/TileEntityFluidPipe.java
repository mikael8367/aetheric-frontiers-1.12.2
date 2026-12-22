package com.aethericfrontiers.tile;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TileEntityFluidPipe extends TileEntity implements ITickable {
    private int cooldown;
    private static final int MAX_NETWORK_BLOCKS = 128;

    private int getTransferAmount() {
        if (world != null && pos != null && world.getBlockState(pos).getBlock() instanceof com.aethericfrontiers.block.BlockFluidPipe)
            return ((com.aethericfrontiers.block.BlockFluidPipe) world.getBlockState(pos).getBlock()).getTransferAmount();
        return 250;
    }

    private int getTickInterval() {
        if (world != null && pos != null && world.getBlockState(pos).getBlock() instanceof com.aethericfrontiers.block.BlockFluidPipe)
            return ((com.aethericfrontiers.block.BlockFluidPipe) world.getBlockState(pos).getBlock()).getTickInterval();
        return 10;
    }

    private static final class Endpoint {
        final TileEntity tile; final EnumFacing face;
        Endpoint(TileEntity tile, EnumFacing face) { this.tile = tile; this.face = face; }
    }

    private boolean isNetworkLeader(List<BlockPos> network) {
        for (BlockPos candidate : network) {
            if (candidate.getX() < pos.getX()
                    || (candidate.getX() == pos.getX() && candidate.getY() < pos.getY())
                    || (candidate.getX() == pos.getX() && candidate.getY() == pos.getY()
                        && candidate.getZ() < pos.getZ())) return false;
        }
        return true;
    }

    @Override public void update() {
        if (world == null || world.isRemote || isInvalid() || ++cooldown < getTickInterval()) return;
        cooldown = 0;
        List<BlockPos> network = new ArrayList<>();
        List<Endpoint> endpoints = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(pos); visited.add(pos);

        while (!queue.isEmpty() && network.size() < MAX_NETWORK_BLOCKS) {
            BlockPos pipePos = queue.removeFirst();
            network.add(pipePos);
            for (EnumFacing face : EnumFacing.values()) {
                BlockPos adjacent = pipePos.offset(face);
                TileEntity tile = world.getTileEntity(adjacent);
                if (tile instanceof TileEntityFluidPipe) {
                    if (visited.add(adjacent)) queue.addLast(adjacent);
                } else if (tile != null) {
                    boolean known = false;
                    for (Endpoint endpoint : endpoints) {
                        if (endpoint.tile == tile && endpoint.face == face.getOpposite()) { known = true; break; }
                    }
                    if (!known) endpoints.add(new Endpoint(tile, face.getOpposite()));
                }
            }
        }

        // Only one segment processes a connected network per interval.
        if (!queue.isEmpty() || !isNetworkLeader(network)) return;

        int amount = getTransferAmount();
        for (Endpoint sourceEnd : endpoints) {
            IFluidHandler source = sourceEnd.tile.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, sourceEnd.face);
            if (source == null) continue;
            FluidStack available = source.drain(amount, false);
            if (available == null || available.amount <= 0) continue;

            for (Endpoint targetEnd : endpoints) {
                if (targetEnd.tile == sourceEnd.tile) continue;
                IFluidHandler target = targetEnd.tile.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, targetEnd.face);
                if (target == null) continue;
                int accepted = target.fill(available, false);
                if (accepted <= 0) continue;
                FluidStack drained = source.drain(accepted, true);
                if (drained == null || drained.amount <= 0) continue;
                int filled = target.fill(drained, true);
                if (filled < drained.amount) {
                    FluidStack excess = drained.copy();
                    excess.amount -= filled;
                    source.fill(excess, true);
                }
                if (filled > 0) {
                    sourceEnd.tile.markDirty();
                    targetEnd.tile.markDirty();
                    for (BlockPos pipePos : network) {
                        TileEntity pipe = world.getTileEntity(pipePos);
                        if (pipe != null) pipe.markDirty();
                    }
                    return;
                }
            }
        }
    }
}