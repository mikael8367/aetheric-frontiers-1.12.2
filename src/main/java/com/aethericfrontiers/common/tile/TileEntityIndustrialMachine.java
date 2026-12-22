package com.aethericfrontiers.common.tile;

import com.aethericfrontiers.common.block.BlockIndustrialMachine;
import com.aethericfrontiers.common.block.BlockIndustrialMachineUnit;
import com.aethericfrontiers.common.block.IndustrialMachineType;
import com.aethericfrontiers.common.registry.ModItems;
import com.aethericfrontiers.common.registry.ModBlocks;
import com.aethericfrontiers.common.block.OreType;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.item.ItemSeeds;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import mekanism.api.energy.IStrictEnergyAcceptor;
import mekanism.api.energy.IStrictEnergyOutputter;
import mekanism.api.energy.IStrictEnergyStorage;
import mekanism.common.capabilities.Capabilities;
import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

import java.util.List;

/** Shared implementation for the industrial machine variants. */
public final class TileEntityIndustrialMachine extends TileEntityInventoryBase implements ITickable,
        IStrictEnergyAcceptor, IStrictEnergyOutputter, IStrictEnergyStorage {
    private static final int PROCESSOR_CAPACITY = 32000;
    private static final int ENERGY_BANK_CAPACITY = 1000000;
    private static final int MINER_TICKS = 200;
    private static final int TANK_CAPACITY = 8000;

    private final MachineEnergyStorage energy = new MachineEnergyStorage();
    private final FluidTank fluidTank = new DirtyFluidTank(TANK_CAPACITY, this::markDirty);
    private int progress;
    private int syncedEnergyLow;
    private int syncedEnergyHigh;
    private int syncedFluidAmount;

    public TileEntityIndustrialMachine() {
        super(4);
    }

    public IndustrialMachineType getMachineType() {
        if (world != null && pos != null) {
            IBlockState state = world.getBlockState(pos);
            if (state.getBlock() instanceof BlockIndustrialMachineUnit) {
                return ((BlockIndustrialMachineUnit) state.getBlock()).getMachineType();
            }
            if (state.getBlock() instanceof BlockIndustrialMachine) {
                return state.getValue(BlockIndustrialMachine.TYPE);
            }
        }
        return IndustrialMachineType.COMPRESSOR;
    }

    @Override
    public int getSizeInventory() {
        switch (getMachineType()) {
            case ENERGY_BANK:
            case ELECTRIC_PUMP: return 0;
            case CROP_HARVESTER: return 4;
            case ALLOY_SMELTER: return 3;
            case ARCANE_FUSION_FURNACE: return 3;
            default: return 2;
        }
    }

    @Override
    public int[] getSlotsForFace(EnumFacing side) {
        int[] slots = new int[getSizeInventory()];
        for (int i = 0; i < slots.length; i++) slots[i] = i;
        return slots;
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        switch (getMachineType()) {
            case COMPRESSOR:
                return index == 0 && (is(stack, Items.IRON_INGOT) || is(stack, Items.GOLD_INGOT) || isCoal(stack));
            case ALLOY_SMELTER:
                return (index == 0 || index == 1)
                        && (is(stack, Items.IRON_INGOT) || isCoal(stack));
            case ADVANCED_FURNACE:
                return index == 0 && !FurnaceRecipes.instance().getSmeltingResult(stack).isEmpty();
            case FLUID_EXTRACTOR:
                return index == 0 && hasFluid(stack);
            case RECYCLER:
                return index == 0 && getRecyclerOutput(stack) != null;
            case SAWMILL:
                return index == 0 && isLog(stack);
            case INDUCTION_FURNACE:
                return index == 0 && !FurnaceRecipes.instance().getSmeltingResult(stack).isEmpty();
            case ENRICHMENT_CHAMBER:
            case ORE_WASHER:
                return index == 0 && getOreDust(stack, 1) != null;
            case ORE_GRINDER:
                return index == 0 && getOreDust(stack, 1) != null;
            case ARCANE_FUSION_FURNACE:
                return (index == 0 || index == 1)
                        && (is(stack, ModItems.AETHERIC_CRYSTAL) || is(stack, ModItems.STEEL_INGOT));
            case ENERGIZED_SMELTER:
                return index == 0 && getIngotFromDust(stack) != null;
            case AUTO_PLANTER:
                return index == 0 && stack.getItem() instanceof ItemSeeds;
            case COMPOSTER:
                return index == 0 && isCompostable(stack);
            default:
                return false;
        }
    }

    @Override
    public boolean canInsertItem(int index, ItemStack stack, EnumFacing direction) {
        return isItemValidForSlot(index, stack);
    }

    @Override
    public boolean canExtractItem(int index, ItemStack stack, EnumFacing direction) {
        switch (getMachineType()) {
            case COMPRESSOR:
            case ADVANCED_FURNACE:
            case RECYCLER:
            case FLUID_EXTRACTOR:
            case SAWMILL:
            case INDUCTION_FURNACE:
            case ENRICHMENT_CHAMBER:
            case ORE_WASHER:
            case ORE_GRINDER:
            case ENERGIZED_SMELTER:
                return index == 1;
            case ALLOY_SMELTER:
                return index == 2;
            case ARCANE_FUSION_FURNACE:
                return index == 2;
            case AUTOMATED_MINER:
                return index == 0 || index == 1;
            case CROP_HARVESTER:
                return index >= 0 && index < 4;
            default:
                return false;
        }
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        IndustrialMachineType type = getMachineType();

        if (type == IndustrialMachineType.ENERGY_BANK) {
            if (world.getTotalWorldTime() % 5L == 0L) distributeStoredEnergy();
            return;
        }
        if (type == IndustrialMachineType.ELECTRIC_PUMP) {
            if (world.getTotalWorldTime() % 20L == 0L) updatePump();
            return;
        }
        if (type == IndustrialMachineType.FLUID_EXTRACTOR) {
            if (world.getTotalWorldTime() % 20L == 0L) processFluidContainer();
            return;
        }
        if (type == IndustrialMachineType.AUTOMATED_MINER) {
            updateMiner();
            return;
        }
        if (type == IndustrialMachineType.AUTO_PLANTER) {
            if (world.getTotalWorldTime() % 10L == 0L) updatePlanter();
            return;
        }
        if (type == IndustrialMachineType.CROP_HARVESTER) {
            if (world.getTotalWorldTime() % 20L == 0L) updateCropHarvester();
            return;
        }

        if (type == IndustrialMachineType.ORE_WASHER && !hasWaterForOreWasher()) return;
        ProcessingRecipe recipe = findRecipe(type, getStackInSlot(0), getStackInSlot(1));
        if (recipe == null) {
            resetProgress();
            return;
        }
        if (!canFit(getStackInSlot(recipe.outputSlot), recipe.output)
                || energy.getEnergyStored() < recipe.energyPerTick) return;

        energy.consume(recipe.energyPerTick);
        progress++;
        if (progress >= recipe.processTicks) {
            if (type == IndustrialMachineType.ORE_WASHER) fluidTank.drain(1000, true);
            ItemStack first = getStackInSlot(0);
            first.shrink(recipe.consumeFirst);
            if (recipe.consumeSecond > 0) getStackInSlot(1).shrink(recipe.consumeSecond);
            addToSlot(recipe.outputSlot, recipe.output);
            progress = 0;
            markDirty();
        } else if (world.getTotalWorldTime() % 20L == 0L) {
            markDirty();
        }
    }

    private void updatePlanter() {
        ItemStack seeds = getStackInSlot(0);
        if (seeds.isEmpty() || !(seeds.getItem() instanceof ItemSeeds) || energy.getEnergyStored() < 5) return;
        ItemSeeds seedItem = (ItemSeeds) seeds.getItem();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos soilPos = pos.add(dx, -1, dz);
                BlockPos plantPos = soilPos.up();
                if (!world.isBlockLoaded(plantPos) || !world.isBlockLoaded(soilPos)) continue;
                if (world.getBlockState(soilPos).getBlock() != Blocks.FARMLAND
                        || !world.isAirBlock(plantPos)) continue;
                IBlockState plant = seedItem.getPlant(world, plantPos);
                if (plant == null || plant.getBlock().isAir(plant, world, plantPos)) continue;
                if (world.setBlockState(plantPos, plant, 3)) {
                    seeds.shrink(1);
                    energy.consume(5);
                    markDirty();
                    return;
                }
            }
        }
    }

    private void updateCropHarvester() {
        if (energy.getEnergyStored() < 20) return;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockPos cropPos = pos.add(dx, 0, dz);
                if (!world.isBlockLoaded(cropPos)) continue;
                IBlockState state = world.getBlockState(cropPos);
                if (!(state.getBlock() instanceof BlockCrops)) continue;
                BlockCrops crop = (BlockCrops) state.getBlock();
                if (!crop.isMaxAge(state)) continue;
                NonNullList<ItemStack> drops = NonNullList.create();
                crop.getDrops(drops, world, cropPos, state, 0);
                if (drops.isEmpty()) continue;
                ItemStack[] output = buildFarmOutput(drops);
                if (output == null) continue;
                IBlockState replanted = state.withProperty(BlockCrops.AGE, 0);
                if (!world.setBlockState(cropPos, replanted, 3)) continue;
                for (int slot = 0; slot < 4; slot++) inventory.set(slot, output[slot]);
                energy.consume(20);
                markDirty();
                return;
            }
        }
    }

    private ItemStack[] buildFarmOutput(List<ItemStack> drops) {
        ItemStack[] result = new ItemStack[4];
        for (int slot = 0; slot < 4; slot++) result[slot] = getStackInSlot(slot).copy();
        for (ItemStack drop : drops) {
            if (drop.isEmpty()) continue;
            ItemStack pending = drop.copy();
            for (int slot = 0; slot < result.length && !pending.isEmpty(); slot++) {
                ItemStack current = result[slot];
                if (current.isEmpty()) {
                    int amount = Math.min(pending.getCount(), Math.min(getInventoryStackLimit(), pending.getMaxStackSize()));
                    ItemStack placed = pending.copy(); placed.setCount(amount); result[slot] = placed; pending.shrink(amount);
                } else if (ItemStack.areItemsEqual(current, pending) && ItemStack.areItemStackTagsEqual(current, pending)) {
                    int room = Math.min(getInventoryStackLimit(), current.getMaxStackSize()) - current.getCount();
                    int amount = Math.min(Math.max(0, room), pending.getCount());
                    if (amount > 0) { current.grow(amount); pending.shrink(amount); }
                }
            }
            if (!pending.isEmpty()) return null;
        }
        return result;
    }

    private static boolean isCompostable(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        return item == Items.WHEAT || item == Items.WHEAT_SEEDS || item == Items.CARROT
                || item == Items.POTATO || item == Items.BEETROOT || item == Items.BEETROOT_SEEDS
                || item == Items.PUMPKIN_SEEDS || item == Items.MELON_SEEDS || item == Items.APPLE;
    }

    private void updatePump() {
        if (energy.getEnergyStored() < 40 || fluidTank.getCapacity() - fluidTank.getFluidAmount() < 1000) return;
        BlockPos sourcePos = pos.down();
        if (!world.isBlockLoaded(sourcePos)) return;
        IBlockState source = world.getBlockState(sourcePos);
        FluidStack fluid = null;
        if (source.getBlock() == Blocks.WATER) {
            fluid = new FluidStack(FluidRegistry.WATER, 1000);
        } else if (source.getBlock() == Blocks.LAVA) {
            fluid = new FluidStack(FluidRegistry.LAVA, 1000);
        }
        if (fluid == null || fluidTank.fill(fluid, false) < 1000) return;
        if (!world.setBlockToAir(sourcePos)) return;
        if (fluidTank.fill(fluid, true) == 1000) {
            energy.consume(40);
            markDirty();
        } else {
            world.setBlockState(sourcePos, source, 3);
        }
    }

    private void updateMiner() {
        BlockPos targetPos = pos.down();
        if (targetPos.getY() <= 0 || !world.isBlockLoaded(targetPos) || energy.getEnergyStored() < 2) return;

        IBlockState state = world.getBlockState(targetPos);
        Block block = state.getBlock();
        if (block.isAir(state, world, targetPos) || block == Blocks.BEDROCK
                || block.hasTileEntity(state) || state.getMaterial().isLiquid()
                || block.getBlockHardness(state, world, targetPos) < 0.0F) {
            resetProgress();
            return;
        }

        if (progress >= MINER_TICKS - 1) {
            NonNullList<ItemStack> drops = NonNullList.create();
            block.getDrops(drops, world, targetPos, state, 0);
            if (drops.isEmpty()) return;
            ItemStack[] output = buildOutputStacks(drops);
            if (output == null || !world.setBlockToAir(targetPos)) return;
            inventory.set(0, output[0]);
            inventory.set(1, output[1]);
            progress = 0;
            markDirty();
            return;
        }

        energy.consume(2);
        progress++;
        if (world.getTotalWorldTime() % 20L == 0L) markDirty();
    }

    private ItemStack[] buildOutputStacks(List<ItemStack> drops) {
        ItemStack[] result = {getStackInSlot(0).copy(), getStackInSlot(1).copy()};
        for (ItemStack drop : drops) {
            if (drop.isEmpty()) continue;
            ItemStack pending = drop.copy();
            for (int slot = 0; slot < result.length && !pending.isEmpty(); slot++) {
                ItemStack current = result[slot];
                if (current.isEmpty()) {
                    int amount = Math.min(pending.getCount(),
                            Math.min(getInventoryStackLimit(), pending.getMaxStackSize()));
                    ItemStack placed = pending.copy();
                    placed.setCount(amount);
                    result[slot] = placed;
                    pending.shrink(amount);
                } else if (ItemStack.areItemsEqual(current, pending)
                        && ItemStack.areItemStackTagsEqual(current, pending)) {
                    int room = Math.min(getInventoryStackLimit(), current.getMaxStackSize()) - current.getCount();
                    int amount = Math.min(Math.max(0, room), pending.getCount());
                    if (amount > 0) {
                        current.grow(amount);
                        pending.shrink(amount);
                    }
                }
            }
            if (!pending.isEmpty()) return null;
        }
        return result;
    }

    private void processFluidContainer() {
        ItemStack input = getStackInSlot(0);
        if (input.isEmpty() || energy.getEnergyStored() < 160) return;
        FluidActionResult simulated = FluidUtil.tryEmptyContainer(input, fluidTank, 1000, null, false);
        if (!simulated.isSuccess() || !canFit(getStackInSlot(1), simulated.getResult())) return;
        FluidActionResult result = FluidUtil.tryEmptyContainer(input, fluidTank, 1000, null, true);
        if (!result.isSuccess()) return;

        energy.consume(160);
        if (input.getCount() > 1) input.shrink(1);
        else inventory.set(0, ItemStack.EMPTY);
        addToSlot(1, result.getResult());
        markDirty();
    }

    private void distributeStoredEnergy() {
        for (EnumFacing side : EnumFacing.VALUES) {
            net.minecraft.tileentity.TileEntity neighbor = world.getTileEntity(pos.offset(side));
            if (neighbor == null) continue;
            IStrictEnergyAcceptor target = neighbor.getCapability(
                    Capabilities.ENERGY_ACCEPTOR_CAPABILITY, side.getOpposite());
            if (target == null || !target.canReceiveEnergy(side.getOpposite())) continue;
            double offered = Math.min(2000.0D, energy.getStored());
            if (offered <= 0.000001D) return;
            double simulated = Math.max(0.0D, target.acceptEnergy(side.getOpposite(), offered, true));
            double accepted = Math.max(0.0D, Math.min(offered,
                    target.acceptEnergy(side.getOpposite(), Math.min(offered, simulated), false)));
            if (accepted > 0.0D) {
                energy.consume(accepted);
                markDirty();
            }
        }
    }

    private void resetProgress() {
        if (progress != 0) {
            progress = 0;
            markDirty();
        }
    }

    private boolean canFit(ItemStack existing, ItemStack result) {
        if (result == null || result.isEmpty()) return false;
        if (existing.isEmpty()) return result.getCount() <= Math.min(getInventoryStackLimit(), result.getMaxStackSize());
        return ItemStack.areItemsEqual(existing, result) && ItemStack.areItemStackTagsEqual(existing, result)
                && existing.getCount() + result.getCount()
                <= Math.min(getInventoryStackLimit(), existing.getMaxStackSize());
    }

    private void addToSlot(int slot, ItemStack result) {
        ItemStack existing = getStackInSlot(slot);
        if (existing.isEmpty()) inventory.set(slot, result.copy());
        else existing.grow(result.getCount());
    }

    static ProcessingRecipe findRecipe(IndustrialMachineType type, ItemStack first, ItemStack second) {
        switch (type) {
            case COMPRESSOR:
                if (is(first, Items.IRON_INGOT) && first.getCount() >= 9)
                    return new ProcessingRecipe(9, 0, 1, new ItemStack(Blocks.IRON_BLOCK), 8, 100);
                if (is(first, Items.GOLD_INGOT) && first.getCount() >= 9)
                    return new ProcessingRecipe(9, 0, 1, new ItemStack(Blocks.GOLD_BLOCK), 8, 100);
                if (isCoal(first) && first.getCount() >= 9)
                    return new ProcessingRecipe(9, 0, 1, new ItemStack(Blocks.COAL_BLOCK), 8, 100);
                break;
            case ALLOY_SMELTER:
                if ((is(first, Items.IRON_INGOT) && isCoal(second))
                        || (isCoal(first) && is(second, Items.IRON_INGOT)))
                    return new ProcessingRecipe(1, 1, 2, new ItemStack(ModItems.STEEL_INGOT), 12, 120);
                break;
            case ADVANCED_FURNACE:
                ItemStack smelted = FurnaceRecipes.instance().getSmeltingResult(first);
                if (smelted != null && !smelted.isEmpty())
                    return new ProcessingRecipe(1, 0, 1, smelted.copy(), 18, 40);
                break;
            case RECYCLER:
                ItemStack recycled = getRecyclerOutput(first);
                if (recycled != null) return new ProcessingRecipe(1, 0, 1, recycled, 6, 60);
                break;
            case ENRICHMENT_CHAMBER:
                ItemStack enrichedDust = getOreDust(first, 2);
                if (enrichedDust != null) return new ProcessingRecipe(1, 0, 1, enrichedDust, 10, 80);
                break;
            case ORE_GRINDER:
                ItemStack groundDust = getOreDust(first, 2);
                if (groundDust != null) return new ProcessingRecipe(1, 0, 1, groundDust, 8, 100);
                break;
            case ORE_WASHER:
                ItemStack washedDust = getOreDust(first, 3);
                if (washedDust != null) return new ProcessingRecipe(1, 0, 1, washedDust, 14, 100);
                break;
            case ARCANE_FUSION_FURNACE:
                boolean fusionInputs = (is(first, ModItems.AETHERIC_CRYSTAL) && is(second, ModItems.STEEL_INGOT))
                        || (is(first, ModItems.STEEL_INGOT) && is(second, ModItems.AETHERIC_CRYSTAL));
                if (fusionInputs) return new ProcessingRecipe(1, 1, 2,
                        new ItemStack(ModItems.AETHERITE_INGOT), 24, 160);
                break;
            case COMPOSTER:
                if (isCompostable(first) && first.getCount() >= 4)
                    return new ProcessingRecipe(4, 0, 1, new ItemStack(Items.DYE, 2, 15), 4, 80);
                break;
            case ENERGIZED_SMELTER:
                ItemStack ingot = getIngotFromDust(first);
                if (ingot != null) return new ProcessingRecipe(1, 0, 1, ingot, 18, 50);
                break;
            case SAWMILL:
                ItemStack planks = getSawmillOutput(first);
                if (planks != null) return new ProcessingRecipe(1, 0, 1, planks, 10, 60);
                break;
            case INDUCTION_FURNACE:
                ItemStack inductionSmelted = FurnaceRecipes.instance().getSmeltingResult(first);
                if (inductionSmelted != null && !inductionSmelted.isEmpty())
                    return new ProcessingRecipe(1, 0, 1, inductionSmelted.copy(), 24, 20);
                break;
            default:
                break;
        }
        return null;
    }

    private boolean hasWaterForOreWasher() {
        FluidStack fluid = fluidTank.getFluid();
        return fluid != null && fluid.getFluid() == FluidRegistry.WATER && fluid.amount >= 1000;
    }

    private static ItemStack getOreDust(ItemStack input, int count) {
        if (input.isEmpty() || input.getItem() != Item.getItemFromBlock(ModBlocks.AETHERIC_ORE)) return null;
        Item dust;
        switch (OreType.byMetadata(input.getMetadata())) {
            case COPPER: dust = ModItems.COPPER_DUST; break;
            case TIN: dust = ModItems.TIN_DUST; break;
            case OSMIUM: dust = ModItems.OSMIUM_DUST; break;
            case URANIUM: dust = ModItems.URANIUM_DUST; break;
            case SILVER: dust = ModItems.SILVER_DUST; break;
            case LEAD: dust = ModItems.LEAD_DUST; break;
            case NICKEL: dust = ModItems.NICKEL_DUST; break;
            case LITHIUM: dust = ModItems.LITHIUM_DUST; break;
            case PLATINUM: dust = ModItems.PLATINUM_DUST; break;
            default: return null;
        }
        return new ItemStack(dust, Math.max(1, count));
    }

    private static ItemStack getIngotFromDust(ItemStack input) {
        if (input.isEmpty()) return null;
        if (input.getItem() == ModItems.COPPER_DUST) return new ItemStack(ModItems.COPPER_INGOT);
        if (input.getItem() == ModItems.TIN_DUST) return new ItemStack(ModItems.TIN_INGOT);
        if (input.getItem() == ModItems.OSMIUM_DUST) return new ItemStack(ModItems.OSMIUM_INGOT);
        if (input.getItem() == ModItems.URANIUM_DUST) return new ItemStack(ModItems.URANIUM_INGOT);
        if (input.getItem() == ModItems.SILVER_DUST) return new ItemStack(ModItems.SILVER_INGOT);
        if (input.getItem() == ModItems.LEAD_DUST) return new ItemStack(ModItems.LEAD_INGOT);
        if (input.getItem() == ModItems.NICKEL_DUST) return new ItemStack(ModItems.NICKEL_INGOT);
        if (input.getItem() == ModItems.LITHIUM_DUST) return new ItemStack(ModItems.LITHIUM_INGOT);
        if (input.getItem() == ModItems.PLATINUM_DUST) return new ItemStack(ModItems.PLATINUM_INGOT);
        return null;
    }

    private static boolean isLog(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item oldLog = Item.getItemFromBlock(Blocks.LOG);
        Item newLog = Item.getItemFromBlock(Blocks.LOG2);
        return (stack.getItem() == oldLog && stack.getMetadata() >= 0 && stack.getMetadata() <= 3)
                || (stack.getItem() == newLog && stack.getMetadata() >= 0 && stack.getMetadata() <= 1);
    }

    private static ItemStack getSawmillOutput(ItemStack input) {
        if (!isLog(input)) return null;
        int wood = input.getItem() == Item.getItemFromBlock(Blocks.LOG)
                ? input.getMetadata() : input.getMetadata() + 4;
        return new ItemStack(Blocks.PLANKS, 6, wood);
    }

    private static boolean is(ItemStack stack, Item item) {
        return !stack.isEmpty() && stack.getItem() == item && stack.getMetadata() == 0;
    }

    private static boolean isCoal(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == Items.COAL && stack.getMetadata() == 0;
    }

    private static boolean hasFluid(ItemStack stack) {
        net.minecraftforge.fluids.capability.IFluidHandlerItem handler = FluidUtil.getFluidHandler(stack);
        return handler != null && handler.drain(1000, false) != null;
    }

    private static ItemStack getRecyclerOutput(ItemStack input) {
        if (input.isEmpty()) return null;
        Item item = input.getItem();
        if (isAny(item, Items.IRON_PICKAXE, Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HOE,
                Items.IRON_SWORD, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS))
            return new ItemStack(Items.IRON_NUGGET, 2);
        if (isAny(item, Items.GOLDEN_PICKAXE, Items.GOLDEN_AXE, Items.GOLDEN_SHOVEL, Items.GOLDEN_HOE,
                Items.GOLDEN_SWORD, Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS))
            return new ItemStack(Items.GOLD_NUGGET, 2);
        if (isAny(item, Items.DIAMOND_PICKAXE, Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_HOE,
                Items.DIAMOND_SWORD, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS))
            return new ItemStack(Items.DIAMOND);
        if (isAny(item, Items.BOW, Items.FISHING_ROD)) return new ItemStack(Items.STICK, 2);
        if (isAny(item, Items.WOODEN_PICKAXE, Items.WOODEN_AXE, Items.WOODEN_SHOVEL,
                Items.WOODEN_HOE, Items.WOODEN_SWORD)) return new ItemStack(Items.STICK);
        return null;
    }

    private static boolean isAny(Item item, Item... choices) {
        for (Item choice : choices) if (item == choice) return true;
        return false;
    }

    public int getEnergyStored() { return energy.getEnergyStored(); }

    public int getEnergyCapacity() {
        return getMachineType() == IndustrialMachineType.ENERGY_BANK
                ? ENERGY_BANK_CAPACITY : PROCESSOR_CAPACITY;
    }

    public int getProgress() { return progress; }

    public int getMaxProgress() {
        if (getMachineType() == IndustrialMachineType.AUTOMATED_MINER) return MINER_TICKS;
        ProcessingRecipe recipe = findRecipe(getMachineType(), getStackInSlot(0), getStackInSlot(1));
        return recipe == null ? 100 : recipe.processTicks;
    }

    public int getFluidAmount() {
        return world != null && world.isRemote ? syncedFluidAmount : fluidTank.getFluidAmount();
    }

    public int getFluidCapacity() { return TANK_CAPACITY; }

    @Override
    public int getField(int id) {
        if (id == 0) return energy.getEnergyStored() & 0xFFFF;
        if (id == 1) return (energy.getEnergyStored() >>> 16) & 0xFFFF;
        if (id == 2) return progress;
        if (id == 3) return fluidTank.getFluidAmount();
        return 0;
    }

    @Override
    public void setField(int id, int value) {
        if (id == 0) {
            syncedEnergyLow = value & 0xFFFF;
            energy.setStored((syncedEnergyHigh << 16) | syncedEnergyLow);
        } else if (id == 1) {
            syncedEnergyHigh = value & 0xFFFF;
            energy.setStored((syncedEnergyHigh << 16) | syncedEnergyLow);
        } else if (id == 2) {
            progress = Math.max(0, Math.min(MINER_TICKS, value));
        } else if (id == 3) {
            syncedFluidAmount = Math.max(0, Math.min(TANK_CAPACITY, value));
        }
    }

    @Override
    public int getFieldCount() { return 4; }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setDouble("MachineJoules", energy.getStored());
        compound.setInteger("MachineProgress", progress);
        fluidTank.writeToNBT(compound);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        energy.setStored(compound.hasKey("MachineJoules") ? compound.getDouble("MachineJoules")
                : compound.getInteger("MachineEnergy"));
        progress = Math.max(0, Math.min(MINER_TICKS, compound.getInteger("MachineProgress")));
        fluidTank.readFromNBT(compound);
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == Capabilities.ENERGY_ACCEPTOR_CAPABILITY
                || capability == Capabilities.ENERGY_OUTPUTTER_CAPABILITY
                || capability == Capabilities.ENERGY_STORAGE_CAPABILITY
                || ((getMachineType() == IndustrialMachineType.FLUID_EXTRACTOR
                || getMachineType() == IndustrialMachineType.ELECTRIC_PUMP
                || getMachineType() == IndustrialMachineType.ORE_WASHER)
                && capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY)
                || super.hasCapability(capability, facing);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == Capabilities.ENERGY_ACCEPTOR_CAPABILITY
                || capability == Capabilities.ENERGY_OUTPUTTER_CAPABILITY
                || capability == Capabilities.ENERGY_STORAGE_CAPABILITY) return (T) this;
        if ((getMachineType() == IndustrialMachineType.FLUID_EXTRACTOR
                || getMachineType() == IndustrialMachineType.ELECTRIC_PUMP
                || getMachineType() == IndustrialMachineType.ORE_WASHER)
                && capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return (T) fluidTank;
        return super.getCapability(capability, facing);
    }

    private final class MachineEnergyStorage {
        private double stored;
        private int getEnergyStored() { return (int) Math.round(stored); }
        private double getStored() { return stored; }
        private double receive(double amount, boolean simulate) {
            if (amount <= 0.0D) return 0.0D;
            double accepted = Math.max(0.0D, Math.min(amount,
                    Math.min(2000.0D, getEnergyCapacity() - stored)));
            if (!simulate && accepted > 0.0D) { stored += accepted; markDirty(); }
            return accepted;
        }
        private void setStored(double amount) {
            stored = Math.max(0.0D, Math.min(getEnergyCapacity(), amount));
        }
        private void consume(double amount) {
            stored = Math.max(0.0D, stored - Math.max(0.0D, amount));
        }
    }

    @Override public boolean canOutputEnergy(EnumFacing side) {
        return side != null && getMachineType() == IndustrialMachineType.ENERGY_BANK
                && energy.getStored() > 0.000001D;
    }
    @Override public double pullEnergy(EnumFacing side, double amount, boolean simulate) {
        if (!canOutputEnergy(side) || amount <= 0.0D) return 0.0D;
        double extracted = Math.min(Math.min(amount, 2000.0D), energy.getStored());
        if (!simulate && extracted > 0.0D) { energy.consume(extracted); markDirty(); }
        return extracted;
    }
    @Override public boolean canReceiveEnergy(EnumFacing side) {
        return side != null && energy.getStored() < getEnergyCapacity();
    }
    @Override public double acceptEnergy(EnumFacing side, double amount, boolean simulate) {
        if (!canReceiveEnergy(side) || amount <= 0.0D) return 0.0D;
        return energy.receive(amount, simulate);
    }
    @Override public double getEnergy() { return energy.getStored(); }
    @Override public void setEnergy(double value) { energy.setStored(value); markDirty(); }
    @Override public double getMaxEnergy() { return getEnergyCapacity(); }

    static final class ProcessingRecipe {
        private final int consumeFirst;
        private final int consumeSecond;
        private final int outputSlot;
        private final ItemStack output;
        private final int energyPerTick;
        private final int processTicks;

        private ProcessingRecipe(int consumeFirst, int consumeSecond, int outputSlot,
                                  ItemStack output, int energyPerTick, int processTicks) {
            this.consumeFirst = consumeFirst;
            this.consumeSecond = consumeSecond;
            this.outputSlot = outputSlot;
            this.output = output.copy();
            this.energyPerTick = energyPerTick;
            this.processTicks = processTicks;
        }

        ItemStack getOutput() { return output.copy(); }
        int getOutputSlot() { return outputSlot; }
        int getEnergyPerTick() { return energyPerTick; }
        int getProcessTicks() { return processTicks; }
        int getConsumeFirst() { return consumeFirst; }
    }
}
