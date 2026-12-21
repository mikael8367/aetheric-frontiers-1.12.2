package com.aethericfrontiers.common.inventory;

import com.aethericfrontiers.common.tile.TileEntityInventoryBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public final class ContainerAethericMachine extends Container {
    private final TileEntityInventoryBase machine;
    private final int machineSlots;
    private final int[] lastFields;

    public ContainerAethericMachine(InventoryPlayer playerInventory, TileEntityInventoryBase machine) {
        this.machine = machine;
        this.machineSlots = machine.getSizeInventory();
        this.lastFields = new int[machine.getFieldCount()];
        addMachineSlots();
        addPlayerInventory(playerInventory);
    }

    private void addMachineSlots() {
        int[][] positions;
        if (machineSlots == 1) {
            positions = new int[][]{{80, 36}};
        } else if (machineSlots == 2) {
            positions = new int[][]{{44, 36}, {116, 36}};
        } else if (machineSlots == 4) {
            positions = new int[][]{{35, 30}, {62, 30}, {98, 30}, {125, 30}};
        } else {
            positions = new int[][]{{35, 36}, {62, 36}, {125, 36}};
        }
        for (int slot = 0; slot < machineSlots; slot++) {
            addSlotToContainer(new Slot(machine, slot, positions[slot][0], positions[slot][1]));
        }
    }

    private void addPlayerInventory(InventoryPlayer playerInventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlotToContainer(new Slot(playerInventory, column + row * 9 + 9,
                        8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlotToContainer(new Slot(playerInventory, column, 8 + column * 18, 142));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return machine.isUsableByPlayer(player);
    }

    @Override
    public void addListener(IContainerListener listener) {
        super.addListener(listener);
        for (int field = 0; field < machine.getFieldCount(); field++) {
            listener.sendWindowProperty(this, field, machine.getField(field));
        }
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (IContainerListener listener : listeners) {
            for (int field = 0; field < machine.getFieldCount(); field++) {
                int value = machine.getField(field);
                if (lastFields[field] != value) {
                    listener.sendWindowProperty(this, field, value);
                }
            }
        }
        for (int field = 0; field < machine.getFieldCount(); field++) {
            lastFields[field] = machine.getField(field);
        }
    }

    @Override
    public void updateProgressBar(int id, int data) {
        machine.setField(id, data);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        if (index < 0 || index >= inventorySlots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();
        if (index < machineSlots) {
            if (!mergeItemStack(stack, machineSlots, inventorySlots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            boolean inserted = false;
            for (int machineSlot = 0; machineSlot < machineSlots; machineSlot++) {
                if (machine.isItemValidForSlot(machineSlot, stack)
                        && mergeItemStack(stack, machineSlot, machineSlot + 1, false)) {
                    inserted = true;
                    break;
                }
            }
            if (!inserted) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.putStack(ItemStack.EMPTY);
        } else {
            slot.onSlotChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }
}
