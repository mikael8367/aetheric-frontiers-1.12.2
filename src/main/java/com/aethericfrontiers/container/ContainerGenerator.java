package com.aethericfrontiers.container;

import com.aethericfrontiers.tile.TileEntityGenerator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerGenerator extends Container {
    private final TileEntityGenerator generator;
    private final boolean hasFuelSlot;
    private int clientEnergyPercent;
    private int clientBurnPercent;
    private int clientNuclearHeatPercent;
    private boolean clientNuclearStructureFormed;
    private boolean clientNuclearTripped;

    public ContainerGenerator(InventoryPlayer playerInventory, TileEntityGenerator generator) {
        this.generator = generator;
        this.hasFuelSlot = generator.isFuelGenerator();

        if (hasFuelSlot) addSlotToContainer(new SlotItemHandler(generator.getInventory(), 0, 56, 53));

        int inventoryStart = 84;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlotToContainer(new Slot(playerInventory, col + row * 9 + 9,
                        8 + col * 18, inventoryStart + row * 18));
        for (int col = 0; col < 9; col++)
            addSlotToContainer(new Slot(playerInventory, col, 8 + col * 18, inventoryStart + 58));
    }

    @Override public boolean canInteractWith(EntityPlayer player) {
        if (generator == null || generator.isInvalid() || generator.getWorld() == null) return false;
        net.minecraft.util.math.BlockPos pos = generator.getPos();
        return generator.getWorld().getTileEntity(pos) == generator
                && player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (net.minecraft.inventory.IContainerListener listener : listeners) {
            listener.sendWindowProperty(this, 0, getEnergyPercent());
            listener.sendWindowProperty(this, 1, getBurnPercent());
            listener.sendWindowProperty(this, 2, generator.getNuclearHeatPercent());
            listener.sendWindowProperty(this, 3, generator.isNuclearStructureFormed() ? 1 : 0);
            listener.sendWindowProperty(this, 4, generator.isNuclearTripped() ? 1 : 0);
        }
    }

    @Override public void updateProgressBar(int id, int data) {
        if (id == 0) clientEnergyPercent = data;
        if (id == 1) clientBurnPercent = data;
        if (id == 2) clientNuclearHeatPercent = Math.max(0, Math.min(100, data));
        if (id == 3) clientNuclearStructureFormed = data != 0;
        if (id == 4) clientNuclearTripped = data != 0;
    }

    public int getEnergyPercent() {
        return (int) Math.max(0, Math.min(100, Math.round(generator.getEnergy() * 100.0D / generator.getMaxEnergy())));
    }
    public int getBurnPercent() {
        if (!generator.isFuelGenerator() || generator.getTotalBurnTime() <= 0) return 0;
        return (int) Math.max(0, Math.min(100,
                Math.round(generator.getBurnTime() * 100.0D / generator.getTotalBurnTime())));
    }
    public int getDisplayedEnergyPercent() { return worldIsRemote() ? clientEnergyPercent : getEnergyPercent(); }
    public int getDisplayedBurnPercent() { return worldIsRemote() ? clientBurnPercent : getBurnPercent(); }
    public int getDisplayedNuclearHeatPercent() { return worldIsRemote() ? clientNuclearHeatPercent : generator.getNuclearHeatPercent(); }
    public boolean isDisplayedNuclearStructureFormed() { return worldIsRemote() ? clientNuclearStructureFormed : generator.isNuclearStructureFormed(); }
    public boolean isDisplayedNuclearTripped() { return worldIsRemote() ? clientNuclearTripped : generator.isNuclearTripped(); }
    private boolean worldIsRemote() { return generator.getWorld() != null && generator.getWorld().isRemote; }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        int machineSlots = hasFuelSlot ? 1 : 0;
        int totalSlots = inventorySlots.size();
        if (index < 0 || index >= totalSlots) return ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return ItemStack.EMPTY;

        ItemStack original = slot.getStack();
        ItemStack copy = original.copy();
        if (index < machineSlots) {
            if (!mergeItemStack(original, machineSlots, totalSlots, true)) return ItemStack.EMPTY;
        } else if (hasFuelSlot && inventorySlots.get(0).isItemValid(original)) {
            if (!mergeItemStack(original, 0, 1, false)) return ItemStack.EMPTY;
        } else {
            int playerStart = machineSlots;
            int mainEnd = playerStart + 27;
            if (index < mainEnd) {
                if (!mergeItemStack(original, mainEnd, totalSlots, false)) return ItemStack.EMPTY;
            } else if (!mergeItemStack(original, playerStart, mainEnd, false)) return ItemStack.EMPTY;
        }
        if (original.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        if (original.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, original);
        return copy;
    }
}
