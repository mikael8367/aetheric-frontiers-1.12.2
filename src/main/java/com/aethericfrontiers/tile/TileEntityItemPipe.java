package com.aethericfrontiers.tile;

import net.minecraft.item.ItemStack;
import net.minecraft.inventory.IInventory;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TileEntityItemPipe extends TileEntity implements ITickable {
    private int cooldown;
    private static final int MAX_NETWORK_BLOCKS = 128;

    private IItemHandler getHandler(TileEntity tile, EnumFacing face) {
        IItemHandler handler = tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, face);
        if (handler == null && tile instanceof IInventory) handler = new InvWrapper((IInventory) tile);
        return handler;
    }

    private int getTransferCount() {
        if (world != null && pos != null && world.getBlockState(pos).getBlock() instanceof com.aethericfrontiers.block.BlockItemPipe)
            return ((com.aethericfrontiers.block.BlockItemPipe) world.getBlockState(pos).getBlock()).getTransferCount();
        return 1;
    }

    private int getTickInterval() {
        if (world != null && pos != null && world.getBlockState(pos).getBlock() instanceof com.aethericfrontiers.block.BlockItemPipe)
            return ((com.aethericfrontiers.block.BlockItemPipe) world.getBlockState(pos).getBlock()).getTickInterval();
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
                if (tile instanceof TileEntityItemPipe) {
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

        // Only the lexicographically first pipe owns this network tick. This prevents every
        // segment from independently moving items and multiplying the advertised rate.
        if (!queue.isEmpty() || !isNetworkLeader(network)) return;

        int transferred = 0;
        int limit = getTransferCount();
        for (Endpoint sourceEnd : endpoints) {
            IItemHandler source = getHandler(sourceEnd.tile, sourceEnd.face);
            if (source == null) continue;
            for (int slot = 0; slot < source.getSlots() && transferred < limit; slot++) {
                for (Endpoint targetEnd : endpoints) {
                    if (transferred >= limit) break;
                    if (targetEnd.tile == sourceEnd.tile) continue;
                    IItemHandler target = getHandler(targetEnd.tile, targetEnd.face);
                    if (target == null) continue;

                    while (transferred < limit) {
                        ItemStack simulated = source.extractItem(slot, 1, true);
                        if (simulated.isEmpty()) break;
                        int acceptedSlot = -1;
                        for (int targetSlot = 0; targetSlot < target.getSlots(); targetSlot++) {
                            if (target.insertItem(targetSlot, simulated, true).isEmpty()) {
                                acceptedSlot = targetSlot;
                                break;
                            }
                        }
                        if (acceptedSlot < 0) break;
                        ItemStack extracted = source.extractItem(slot, 1, false);
                        if (extracted.isEmpty()) break;
                        ItemStack remainder = target.insertItem(acceptedSlot, extracted, false);
                        if (!remainder.isEmpty()) {
                            source.insertItem(slot, remainder, false);
                            break;
                        }
                        transferred++;
                    }
                }
            }
        }

        if (transferred > 0) {
            for (Endpoint endpoint : endpoints) endpoint.tile.markDirty();
            for (BlockPos pipePos : network) {
                TileEntity pipe = world.getTileEntity(pipePos);
                if (pipe != null) pipe.markDirty();
            }
        }
    }
}