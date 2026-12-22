package com.aethericfrontiers.common.tile;

import com.aethericfrontiers.common.capability.ArcaneEnergyStorage;
import com.aethericfrontiers.common.capability.IArcaneEnergy;
import com.aethericfrontiers.common.capability.ModCapabilities;
import com.aethericfrontiers.common.magic.ArcaneWorkParticles;
import com.aethericfrontiers.common.magic.MagicAltarRecipes;
import com.aethericfrontiers.common.magic.block.MagicBlocks;
import com.aethericfrontiers.common.magic.tile.TileEntityInfusionPedestal;
import com.aethericfrontiers.common.recipe.MachineRecipes;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.capabilities.Capability;

public final class TileEntityArcaneAltar extends TileEntityInventoryBase implements ITickable {
    private static final int ARCANE_CAPACITY = 8000;
    private final ArcaneEnergyStorage arcane;
    private int progress;

    public TileEntityArcaneAltar() {
        super(3);
        arcane = new ArcaneEnergyStorage(ARCANE_CAPACITY, this::markDirty);
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        MachineRecipes.ArcaneRecipe baseRecipe = MachineRecipes.findArcaneRecipe(getStackInSlot(0), getStackInSlot(1));
        MagicAltarRecipes.Recipe ritualRecipe = baseRecipe == null
                ? MagicAltarRecipes.find(getStackInSlot(0), getStackInSlot(1)) : null;
        if (baseRecipe == null && ritualRecipe == null) {
            if (progress != 0) { progress = 0; markDirty(); }
            return;
        }
        if (ritualRecipe != null && !hasRequiredPedestals(ritualRecipe.getEssenceIndex())) {
            if (progress != 0) { progress = 0; markDirty(); }
            return;
        }
        ItemStack result = baseRecipe != null ? baseRecipe.getOutput() : ritualRecipe.getOutput();
        ItemStack output = getStackInSlot(2);
        if (!output.isEmpty() && (!ItemStack.areItemsEqual(output, result)
                || !ItemStack.areItemStackTagsEqual(output, result)
                || output.getCount() + result.getCount() > Math.min(getInventoryStackLimit(), output.getMaxStackSize()))) return;
        int arcanePerTick = baseRecipe != null ? baseRecipe.getArcanePerTick() : ritualRecipe.getArcanePerTick();
        int processTicks = baseRecipe != null ? baseRecipe.getProcessTicks() : ritualRecipe.getTicks();
        if (arcane.getArcaneStored() < arcanePerTick) return;
        arcane.extractArcane(arcanePerTick, false);
        progress++;
        ArcaneWorkParticles.emitAltar(world, pos,
                ritualRecipe == null ? -1 : ritualRecipe.getEssenceIndex());
        if (progress >= processTicks) {
            getStackInSlot(0).shrink(1);
            getStackInSlot(1).shrink(1);
            if (ritualRecipe != null) consumePedestalEssences(ritualRecipe.getEssenceIndex());
            if (output.isEmpty()) inventory.set(2, result); else output.grow(result.getCount());
            progress = 0;
            markDirty();
        } else if (world.getTotalWorldTime() % 20L == 0L) markDirty();
    }

    private BlockPos[] pedestalPositions() {
        return new BlockPos[]{pos.add(2, 0, 0), pos.add(-2, 0, 0), pos.add(0, 0, 2), pos.add(0, 0, -2)};
    }

    private boolean hasRequiredPedestals(int essence) {
        for (BlockPos pedestalPos : pedestalPositions()) {
            if (!(world.getTileEntity(pedestalPos) instanceof TileEntityInfusionPedestal)) return false;
            if (!((TileEntityInfusionPedestal) world.getTileEntity(pedestalPos)).holdsEssence(essence)) return false;
        }
        return true;
    }

    private void consumePedestalEssences(int essence) {
        for (BlockPos pedestalPos : pedestalPositions()) {
            TileEntityInfusionPedestal pedestal = (TileEntityInfusionPedestal) world.getTileEntity(pedestalPos);
            if (pedestal != null && pedestal.holdsEssence(essence)) {
                pedestal.getStackInSlot(0).shrink(1);
                pedestal.markDirty();
            }
        }
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        if ((index != 0 && index != 1) || stack == null || stack.isEmpty()) return false;
        for (MachineRecipes.ArcaneRecipe recipe : MachineRecipes.getArcaneRecipes()) if (recipe.acceptsInput(stack)) return true;
        if (!MagicAltarRecipes.acceptsIngredient(stack)) return false;
        ItemStack other = getStackInSlot(1 - index);
        return other.isEmpty() || MagicAltarRecipes.find(stack, other) != null;
    }

    @Override public boolean canInsertItem(int index, ItemStack stack, EnumFacing direction) { return isItemValidForSlot(index, stack); }
    @Override public boolean canExtractItem(int index, ItemStack stack, EnumFacing direction) { return index == 2; }
    @Override public int getField(int id) { return id == 0 ? arcane.getArcaneStored() : id == 1 ? progress : 0; }
    @Override public void setField(int id, int value) {
        if (id == 0) arcane.setArcaneStored(value);
        else if (id == 1) progress = Math.max(0, Math.min(400, value));
    }
    @Override public int getFieldCount() { return 2; }
    public int getProgress() { return progress; }
    public int getMaxProgress() {
        MachineRecipes.ArcaneRecipe base = MachineRecipes.findArcaneRecipe(getStackInSlot(0), getStackInSlot(1));
        if (base != null) return base.getProcessTicks();
        MagicAltarRecipes.Recipe ritual = MagicAltarRecipes.find(getStackInSlot(0), getStackInSlot(1));
        return ritual == null ? 100 : ritual.getTicks();
    }
    public int getArcaneStored() { return arcane.getArcaneStored(); }
    public int getArcaneCapacity() { return ARCANE_CAPACITY; }

    @Override public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("Progress", progress);
        arcane.writeToNBT(compound);
        return compound;
    }
    @Override public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        progress = Math.max(0, Math.min(400, compound.getInteger("Progress")));
        arcane.readFromNBT(compound);
    }
    @Override public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return (ModCapabilities.ARCANE_ENERGY != null && capability == ModCapabilities.ARCANE_ENERGY)
                || super.hasCapability(capability, facing);
    }
    @SuppressWarnings("unchecked")
    @Override public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        return ModCapabilities.ARCANE_ENERGY != null && capability == ModCapabilities.ARCANE_ENERGY
                ? (T) arcane : super.getCapability(capability, facing);
    }
}
