package com.aethericfrontiers.tile;

import com.aethericfrontiers.block.BlockGenerator.GeneratorType;
import com.aethericfrontiers.block.ModBlocks;
import mekanism.api.energy.IStrictEnergyAcceptor;
import mekanism.api.energy.IStrictEnergyOutputter;
import mekanism.api.energy.IStrictEnergyStorage;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.item.EntityItem;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public class TileEntityGenerator extends TileEntity implements ITickable,
        IStrictEnergyAcceptor, IStrictEnergyOutputter, IStrictEnergyStorage {
    private static final double CAPACITY = 100000.0D;
    private static final double NUCLEAR_CAPACITY = 2000000.0D;
    private static final double MAX_OUTPUT_PER_TICK = 256.0D;
    private static final double NUCLEAR_MAX_OUTPUT_PER_TICK = 512.0D;
    private static final int[] OUTPUT = {8, 5, 20, 30, 6, 512};
    private int generatorType;
    private double energy;
    private int burnTime;
    private int totalBurnTime;
    private int dirtyTicks;
    private int nuclearHeat;
    private boolean nuclearTripped;

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override protected void onContentsChanged(int slot) { markDirty(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return isFuel(stack); }
    };

    public TileEntityGenerator() { this(0); }
    public TileEntityGenerator(int type) { generatorType = Math.max(0, Math.min(5, type)); }

    private boolean isFuel(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (generatorType == GeneratorType.COAL.ordinal())
            return stack.getItem() == Items.COAL && stack.getMetadata() <= 1;
        if (generatorType == GeneratorType.NUCLEAR.ordinal()) return stack.getItem() == com.aethericfrontiers.common.registry.ModItems.AETHERIUM_INGOT;
        return generatorType == GeneratorType.COMBUSTION.ordinal()
                && TileEntityFurnace.getItemBurnTime(stack) > 0;
    }

    @Override public void update() {
        if (world == null || world.isRemote || isInvalid()) return;
        int produced = generatorType == GeneratorType.NUCLEAR.ordinal()
                ? (isNuclearStructureFormed() ? tickNuclearReactor(energy < getMaxEnergy()) : 0)
                : (energy < getMaxEnergy() ? getProduction() : 0);
        if (produced > 0) energy = Math.min(getMaxEnergy(), energy + produced);
        if ((produced > 0 || generatorType == GeneratorType.NUCLEAR.ordinal()) && ++dirtyTicks >= 20) {
            dirtyTicks = 0;
            markDirty();
        }
    }

    private int tickNuclearReactor(boolean allowProduction) {
        boolean cooled = false;
        for (int y = 1; y <= 3; y++) {
            if (world.getBlockState(pos.add(0, y, 1)).getMaterial() == Material.WATER) {
                cooled = true;
                break;
            }
        }
        if (cooled) nuclearHeat = Math.max(0, nuclearHeat - 5);
        else if (burnTime > 0) nuclearHeat = Math.min(1000, nuclearHeat + 2);
        else nuclearHeat = Math.max(0, nuclearHeat - 1);
        if (nuclearHeat >= 900) nuclearTripped = true;
        if (nuclearTripped) { if (nuclearHeat <= 250) nuclearTripped = false; return 0; }
        if (!allowProduction) return 0;
        if (burnTime <= 0 && inventory.getStackInSlot(0).getItem() == com.aethericfrontiers.common.registry.ModItems.AETHERIUM_INGOT) {
            inventory.extractItem(0, 1, false); burnTime = 12000; totalBurnTime = 12000; markDirty();
        }
        if (burnTime > 0) { burnTime--; return OUTPUT[GeneratorType.NUCLEAR.ordinal()]; }
        return 0;
    }

    private int getProduction() {
        switch (generatorType) {
            case 0:
                if (pos.getY() < 64 || !world.canSeeSky(pos.up())) return 0;
                return Math.min(OUTPUT[0], 2 + (pos.getY() - 64) / 24);
            case 1:
                return world.isDaytime() && world.canSeeSky(pos.up()) && !world.isRainingAt(pos.up())
                        ? OUTPUT[1] : 0;
            case 2:
            case 3:
                return tickFuelGenerator();
            case 4:
                for (EnumFacing side : EnumFacing.HORIZONTALS)
                    if (world.getBlockState(pos.offset(side)).getMaterial() == Material.WATER)
                        return OUTPUT[4];
                return 0;
            default: return 0;
        }
    }

    private int tickFuelGenerator() {
        if (burnTime <= 0) {
            ItemStack fuel = inventory.getStackInSlot(0);
            if (isFuel(fuel)) {
                int duration = TileEntityFurnace.getItemBurnTime(fuel);
                if (duration > 0) {
                    burnTime = duration;
                    totalBurnTime = duration;
                    ItemStack consumed = inventory.extractItem(0, 1, false);
                    if (!consumed.isEmpty() && consumed.getItem().hasContainerItem(consumed)) {
                        ItemStack remainder = consumed.getItem().getContainerItem(consumed);
                        if (!remainder.isEmpty()) {
                            ItemStack left = inventory.insertItem(0, remainder, false);
                            if (!left.isEmpty() && world != null) {
                                world.spawnEntity(new EntityItem(world, pos.getX() + 0.5D,
                                        pos.getY() + 0.5D, pos.getZ() + 0.5D, left));
                            }
                        }
                    }
                }
            }
        }
        if (burnTime > 0) {
            burnTime--;
            return OUTPUT[generatorType];
        }
        return 0;
    }

    public IItemHandler getInventory() { return inventory; }
    public boolean isFuelGenerator() { return generatorType == GeneratorType.COAL.ordinal() || generatorType == GeneratorType.COMBUSTION.ordinal() || generatorType == GeneratorType.NUCLEAR.ordinal(); }
    public boolean isNuclearReactor() { return generatorType == GeneratorType.NUCLEAR.ordinal(); }

    /**
     * Controller is the front-center block at the bottom of a 3x5x3 reactor.
     * The remaining 41 shell positions must all contain dedicated reactor casing.
     * The 1x3x1 inner column is intentionally left open for coolant.
     */
    public boolean isNuclearStructureFormed() {
        if (!isNuclearReactor() || world == null || pos == null) return false;
        for (int y = 0; y < 5; y++) {
            for (int z = 0; z < 3; z++) {
                for (int x = -1; x <= 1; x++) {
                    boolean shell = x == -1 || x == 1 || z == 0 || z == 2 || y == 0 || y == 4;
                    if (!shell) continue;
                    if (x == 0 && y == 0 && z == 0) continue;
                    if (world.getBlockState(pos.add(x, y, z)).getBlock() != ModBlocks.REACTOR_CASING)
                        return false;
                }
            }
        }
        return true;
    }

    public int getNuclearHeatPercent() { return Math.max(0, Math.min(100, nuclearHeat / 10)); }
    public boolean isNuclearTripped() { return nuclearTripped; }
    public int getGeneratorType() { return generatorType; }
    public int getBurnTime() { return burnTime; }
    public int getTotalBurnTime() { return totalBurnTime; }
    public int getProductionRate() {
        switch (generatorType) {
            case 0: return OUTPUT[0];
            case 1: return OUTPUT[1];
            case 2: return OUTPUT[2];
            case 3: return OUTPUT[3];
            case 4: return OUTPUT[4];
            case 5: return OUTPUT[5];
            default: return 0;
        }
    }
    public ItemStack removeFuelForDrop() {
        ItemStack stack = inventory.getStackInSlot(0).copy();
        inventory.setStackInSlot(0, ItemStack.EMPTY);
        return stack;
    }

    @Override public boolean canOutputEnergy(EnumFacing side) { return side != null && (!isNuclearReactor() || isNuclearStructureFormed()); }
    @Override public double pullEnergy(EnumFacing side, double amount, boolean simulate) {
        if (side == null || amount <= 0 || (isNuclearReactor() && !isNuclearStructureFormed())) return 0;
        double limit = isNuclearReactor() ? NUCLEAR_MAX_OUTPUT_PER_TICK : MAX_OUTPUT_PER_TICK;
        double extracted = Math.min(energy, Math.min(amount, limit));
        if (!simulate && extracted > 0) { energy -= extracted; markDirty(); }
        return extracted;
    }
    @Override public boolean canReceiveEnergy(EnumFacing side) { return false; }
    @Override public double acceptEnergy(EnumFacing side, double amount, boolean simulate) { return 0; }
    @Override public double getEnergy() { return energy; }
    @Override public void setEnergy(double value) {
        energy = Math.max(0, Math.min(getMaxEnergy(), value));
        markDirty();
    }
    @Override public double getMaxEnergy() { return isNuclearReactor() ? NUCLEAR_CAPACITY : CAPACITY; }

    @Override public boolean hasCapability(net.minecraftforge.common.capabilities.Capability<?> capability,
                                          EnumFacing facing) {
        return capability == net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                || capability == Capabilities.ENERGY_OUTPUTTER_CAPABILITY
                || capability == Capabilities.ENERGY_STORAGE_CAPABILITY
                || capability == Capabilities.ENERGY_ACCEPTOR_CAPABILITY
                || super.hasCapability(capability, facing);
    }
    @SuppressWarnings("unchecked")
    @Override public <T> T getCapability(net.minecraftforge.common.capabilities.Capability<T> capability,
                                         EnumFacing facing) {
        if (capability == net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
            return (T) inventory;
        if (capability == Capabilities.ENERGY_OUTPUTTER_CAPABILITY
                || capability == Capabilities.ENERGY_STORAGE_CAPABILITY
                || capability == Capabilities.ENERGY_ACCEPTOR_CAPABILITY)
            return (T) this;
        return super.getCapability(capability, facing);
    }

    @Override public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        compound.setInteger("GeneratorType", generatorType);
        compound.setDouble("Energy", energy);
        compound.setInteger("BurnTime", burnTime);
        compound.setInteger("TotalBurnTime", totalBurnTime);
        compound.setInteger("NuclearHeat", nuclearHeat);
        compound.setBoolean("NuclearTripped", nuclearTripped);
        compound.setTag("Inventory", inventory.serializeNBT());
        return super.writeToNBT(compound);
    }
    @Override public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        generatorType = Math.max(0, Math.min(5, compound.getInteger("GeneratorType")));
        energy = Math.max(0, Math.min(getMaxEnergy(), compound.getDouble("Energy")));
        nuclearHeat = Math.max(0, Math.min(1000, compound.getInteger("NuclearHeat")));
        nuclearTripped = compound.getBoolean("NuclearTripped");
        burnTime = Math.max(0, compound.getInteger("BurnTime"));
        totalBurnTime = Math.max(0, compound.getInteger("TotalBurnTime"));
        if (compound.hasKey("Inventory")) inventory.deserializeNBT(compound.getCompoundTag("Inventory"));
    }
}
