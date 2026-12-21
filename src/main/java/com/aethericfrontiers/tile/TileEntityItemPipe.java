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

    private static final class Endpoint {
        final TileEntity tile; final EnumFacing face;
        Endpoint(TileEntity tile, EnumFacing face) { this.tile = tile; this.face = face; }
    }

    @Override public void update() {
        if (world == null || world.isRemote || isInvalid() || ++cooldown < 10) return;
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
                    for (Endpoint endpoint : endpoints) if (endpoint.tile == tile && endpoint.face == face.getOpposite()) { known = true; break; }
                    if (!known) endpoints.add(new Endpoint(tile, face.getOpposite()));
                }
            }
        }
        for (Endpoint sourceEnd : endpoints) {
            IItemHandler source = getHandler(sourceEnd.tile, sourceEnd.face);
            if (source == null) continue;
            for (int slot = 0; slot < source.getSlots(); slot++) {
                ItemStack simulated = source.extractItem(slot, 1, true);
                if (simulated.isEmpty()) continue;
                for (Endpoint targetEnd : endpoints) {
                    if (targetEnd.tile == sourceEnd.tile) continue;
                    IItemHandler target = getHandler(targetEnd.tile, targetEnd.face);
                    if (target == null) continue;
                    int acceptedSlot = -1;
                    for (int targetSlot = 0; targetSlot < target.getSlots(); targetSlot++) {
                        if (target.insertItem(targetSlot, simulated, true).isEmpty()) {
                            acceptedSlot = targetSlot;
                            break;
                        }
                    }
                    if (acceptedSlot < 0) continue;
                    ItemStack extracted = source.extractItem(slot, 1, false);
                    if (extracted.isEmpty()) continue;
                    ItemStack remainder = target.insertItem(acceptedSlot, extracted, false);
                    if (!remainder.isEmpty()) {
                        // The simulation should guarantee a full insertion; restore defensively.
                        source.insertItem(slot, remainder, false);
                        continue;
                    }
                    sourceEnd.tile.markDirty(); targetEnd.tile.markDirty();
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