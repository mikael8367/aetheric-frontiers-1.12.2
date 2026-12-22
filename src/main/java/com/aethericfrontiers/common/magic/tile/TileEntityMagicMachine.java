package com.aethericfrontiers.common.magic.tile;

import com.aethericfrontiers.common.capability.ArcaneEnergyStorage;
import com.aethericfrontiers.common.capability.IArcaneEnergy;
import com.aethericfrontiers.common.capability.ModCapabilities;
import com.aethericfrontiers.common.magic.IManaData;
import com.aethericfrontiers.common.magic.ArcaneWorkParticles;
import com.aethericfrontiers.common.magic.MagicMachineRecipes;
import com.aethericfrontiers.common.magic.ManaDataProvider;
import com.aethericfrontiers.common.magic.block.MagicBlocks;
import com.aethericfrontiers.common.tile.TileEntityInventoryBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.common.capabilities.Capability;

public final class TileEntityMagicMachine extends TileEntityInventoryBase implements ITickable {
    private static final int ARCANE_CAPACITY = 24000;
    private final ArcaneEnergyStorage arcane;
    private MagicBlocks.MachineKind fallbackKind;
    private int progress;
    private int manaBuffer;

    public TileEntityMagicMachine() { this(MagicBlocks.MachineKind.RUNE_TABLE); }
    public TileEntityMagicMachine(MagicBlocks.MachineKind kind) {
        super(3);
        fallbackKind = kind;
        arcane = new ArcaneEnergyStorage(ARCANE_CAPACITY, this::markDirty);
    }

    public MagicBlocks.MachineKind getMachineKind() {
        if (world != null && !isInvalid()) {
            net.minecraft.block.state.IBlockState state = world.getBlockState(pos);
            if (state.getBlock() == com.aethericfrontiers.common.magic.block.MagicBlocks.MAGIC_MACHINE
                    && state.getPropertyKeys().contains(MagicBlocks.MagicMachineBlock.KIND)) return state.getValue(MagicBlocks.MagicMachineBlock.KIND);
        }
        return fallbackKind == null ? MagicBlocks.MachineKind.RUNE_TABLE : fallbackKind;
    }

    @Override public void update() {
        if (world == null || world.isRemote) return;
        if (getMachineKind() == MagicBlocks.MachineKind.MANA_CONDENSER && manaBuffer < 500
                && world.getTotalWorldTime() % 20L == 0L && arcane.extractArcane(120, true) >= 120) {
            arcane.extractArcane(120, false);
            manaBuffer = Math.min(500, manaBuffer + 10);
            markDirty();
            ArcaneWorkParticles.emitMachine(world, pos, MagicBlocks.MachineKind.MANA_CONDENSER, true);
        }
        MagicMachineRecipes.Recipe recipe = MagicMachineRecipes.find(getMachineKind(), getStackInSlot(0), getStackInSlot(1));
        if (recipe == null || !canAcceptOutput(recipe.getOutput())) {
            if (progress != 0) { progress = 0; markDirty(); }
            return;
        }
        if (arcane.extractArcane(recipe.getArcanePerTick(), true) < recipe.getArcanePerTick()) return;
        arcane.extractArcane(recipe.getArcanePerTick(), false);
        progress++;
        ArcaneWorkParticles.emitMachine(world, pos, getMachineKind(), false);
        if (progress >= recipe.getTicks()) {
            getStackInSlot(0).shrink(1);
            if (!getStackInSlot(1).isEmpty()) getStackInSlot(1).shrink(1);
            ItemStack output = getStackInSlot(2);
            if (output.isEmpty()) inventory.set(2, recipe.getOutput());
            else output.grow(recipe.getOutput().getCount());
            progress = 0;
            markDirty();
        } else if (world.getTotalWorldTime() % 20L == 0L) markDirty();
    }

    private boolean canAcceptOutput(ItemStack result) {
        ItemStack output = getStackInSlot(2);
        return output.isEmpty() || (ItemStack.areItemsEqual(output, result)
                && ItemStack.areItemStackTagsEqual(output, result)
                && output.getCount() + result.getCount() <= Math.min(getInventoryStackLimit(), output.getMaxStackSize()));
    }

    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (slot < 0 || slot > 1 || stack == null || stack.isEmpty()) return false;
        MagicBlocks.MachineKind kind = getMachineKind();
        if (slot == 1 && getStackInSlot(0).isEmpty()) return false;
        ItemStack first = slot == 0 ? stack : getStackInSlot(0);
        ItemStack second = slot == 1 ? stack : getStackInSlot(1);
        for (MagicMachineRecipes.Recipe recipe : MagicMachineRecipes.all()) {
            if (recipe.getMachineKind() != kind || !recipe.accepts(slot, stack)) continue;
            if (slot == 0 && getStackInSlot(1).isEmpty()) return true;
            if (recipe.matches(kind, first, second)) return true;
        }
        return false;
    }

    @Override public boolean canInsertItem(int slot, ItemStack stack, EnumFacing side) { return isItemValidForSlot(slot, stack); }
    @Override public boolean canExtractItem(int slot, ItemStack stack, EnumFacing side) { return slot == 2; }
    public int getProgress() { return progress; }
    public int getMaxProgress() {
        MagicMachineRecipes.Recipe recipe = MagicMachineRecipes.find(getMachineKind(), getStackInSlot(0), getStackInSlot(1));
        return recipe == null ? 100 : recipe.getTicks();
    }
    public int getArcaneStored() { return arcane.getArcaneStored(); }
    public int getArcaneCapacity() { return ARCANE_CAPACITY; }
    public int getManaBuffer() { return manaBuffer; }

    public int transferManaTo(EntityPlayer player, int maximum) {
        if (world == null || world.isRemote || getMachineKind() != MagicBlocks.MachineKind.MANA_CONDENSER) return 0;
        IManaData data = ManaDataProvider.get(player);
        if (data == null || maximum <= 0) return 0;
        int amount = Math.min(maximum, manaBuffer);
        int accepted = data.addMana(amount, ManaDataProvider.capacity(player));
        if (accepted > 0) {
            manaBuffer -= accepted;
            if (player instanceof net.minecraft.entity.player.EntityPlayerMP)
                com.aethericfrontiers.common.magic.MagicNetwork.sync((net.minecraft.entity.player.EntityPlayerMP) player);
            markDirty();
        }
        return accepted;
    }

    @Override public int getField(int id) {
        if (id == 0) return arcane.getArcaneStored();
        if (id == 1) return progress;
        if (id == 2) return manaBuffer;
        return 0;
    }
    @Override public void setField(int id, int value) {
        if (id == 0) arcane.setArcaneStored(value);
        else if (id == 1) progress = Math.max(0, Math.min(1000, value));
        else if (id == 2) manaBuffer = Math.max(0, Math.min(500, value));
    }
    @Override public int getFieldCount() { return 3; }

    @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("MagicProgress", progress);
        tag.setInteger("ManaBuffer", manaBuffer);
        tag.setInteger("MachineKind", getMachineKind().ordinal());
        arcane.writeToNBT(tag);
        return tag;
    }
    @Override public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        progress = Math.max(0, Math.min(1000, tag.getInteger("MagicProgress")));
        manaBuffer = Math.max(0, Math.min(500, tag.getInteger("ManaBuffer")));
        fallbackKind = MagicBlocks.MachineKind.byMeta(tag.getInteger("MachineKind"));
        arcane.readFromNBT(tag);
    }
    @Override public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return (ModCapabilities.ARCANE_ENERGY != null && capability == ModCapabilities.ARCANE_ENERGY) || super.hasCapability(capability, facing);
    }
    @SuppressWarnings("unchecked")
    @Override public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        return ModCapabilities.ARCANE_ENERGY != null && capability == ModCapabilities.ARCANE_ENERGY
                ? (T) arcane : super.getCapability(capability, facing);
    }
}
