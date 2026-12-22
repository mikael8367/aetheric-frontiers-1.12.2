package com.aethericfrontiers.common.tile;

import com.aethericfrontiers.common.capability.ArcaneEnergyStorage;
import com.aethericfrontiers.common.block.IndustrialMachineType;
import com.aethericfrontiers.common.magic.MagicMachineRecipes;
import com.aethericfrontiers.testutil.MinecraftTestBootstrap;
import com.aethericfrontiers.common.magic.block.MagicBlocks;
import com.aethericfrontiers.common.magic.item.MagicItems;
import com.aethericfrontiers.common.magic.tile.TileEntityMagicMachine;
import com.aethericfrontiers.tile.TileEntityGenerator;
import net.minecraft.init.Items;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;

public class TileEntityPersistenceTest {
    @BeforeClass
    public static void bootstrapRegistries() {
        MinecraftTestBootstrap.bootstrap();
        GameRegistry.registerTileEntity(TileEntityConfluxCore.class,
                new ResourceLocation("minecraft", "test_conflux_core"));
        GameRegistry.registerTileEntity(TileEntityIndustrialCrusher.class,
                new ResourceLocation("minecraft", "test_industrial_crusher"));
        GameRegistry.registerTileEntity(TileEntityArcaneAltar.class,
                new ResourceLocation("minecraft", "test_arcane_altar"));
        GameRegistry.registerTileEntity(TileEntityIndustrialMachine.class,
                new ResourceLocation("minecraft", "test_industrial_machine"));
        GameRegistry.registerTileEntity(TileEntityGenerator.class,
                new ResourceLocation("minecraft", "test_generator_persistence"));
        GameRegistry.registerTileEntity(TileEntityAethericFluidTank.class,
                new ResourceLocation("minecraft", "test_fluid_tank"));
        GameRegistry.registerTileEntity(InventoryPersistenceProbe.class,
                new ResourceLocation("minecraft", "test_inventory_persistence"));
    }

    @Test
    public void arcaneStorageClampsAndPersistsItsValue() {
        ArcaneEnergyStorage source = new ArcaneEnergyStorage(1000);
        assertEquals(750, source.receiveArcane(750, false));
        assertEquals(250, source.receiveArcane(500, true));

        NBTTagCompound tag = source.writeToNBT(new NBTTagCompound());
        ArcaneEnergyStorage restored = new ArcaneEnergyStorage(1000);
        restored.readFromNBT(tag);

        assertEquals(750, restored.getArcaneStored());
        restored.setArcaneStored(5000);
        assertEquals(1000, restored.getArcaneStored());
    }

    @Test
    public void arcaneStorageNotifiesOnlyWhenStoredValueActuallyChanges() {
        final int[] changes = {0};
        ArcaneEnergyStorage storage = new ArcaneEnergyStorage(1000, new Runnable() {
            @Override public void run() { changes[0]++; }
        });

        assertEquals(750, storage.receiveArcane(750, false));
        assertEquals(250, storage.receiveArcane(500, true));
        assertEquals(300, storage.extractArcane(300, true));
        assertEquals(1, changes[0]);
        assertEquals(300, storage.extractArcane(300, false));
        storage.setArcaneStored(500);
        storage.setArcaneStored(500);
        assertEquals(3, changes[0]);

        NBTTagCompound saved = storage.writeToNBT(new NBTTagCompound());
        ArcaneEnergyStorage restored = new ArcaneEnergyStorage(1000, new Runnable() {
            @Override public void run() { changes[0]++; }
        });
        restored.readFromNBT(saved);
        assertEquals(3, changes[0]);
        assertEquals(500, restored.getArcaneStored());
    }

    @Test
    public void crusherPersistsFeProgressAndInventory() {
        TileEntityIndustrialCrusher source = new TileEntityIndustrialCrusher();
        source.setField(0, 4321);
        source.setField(1, 37);
        source.setInventorySlotContents(0, new ItemStack(Items.DIAMOND, 3));

        NBTTagCompound tag = source.writeToNBT(new NBTTagCompound());
        TileEntityIndustrialCrusher restored = new TileEntityIndustrialCrusher();
        restored.readFromNBT(tag);

        assertEquals(4321, restored.getEnergyStored());
        assertEquals(37, restored.getProgress());
        assertEquals(Items.DIAMOND, restored.getStackInSlot(0).getItem());
        assertEquals(3, restored.getStackInSlot(0).getCount());
    }

    @Test
    public void confluxCorePersistsBothEnergyNetworks() {
        TileEntityConfluxCore source = new TileEntityConfluxCore();
        source.setField(0, 9700);
        source.setField(1, 5100);

        NBTTagCompound tag = source.writeToNBT(new NBTTagCompound());
        TileEntityConfluxCore restored = new TileEntityConfluxCore();
        restored.readFromNBT(tag);

        assertEquals(9700, restored.getField(0));
        assertEquals(5100, restored.getField(1));
    }

    @Test
    public void arcaneAltarPersistsEnergyAndProgress() {
        TileEntityArcaneAltar source = new TileEntityArcaneAltar();
        source.setField(0, 6250);
        source.setField(1, 68);

        NBTTagCompound tag = source.writeToNBT(new NBTTagCompound());
        TileEntityArcaneAltar restored = new TileEntityArcaneAltar();
        restored.readFromNBT(tag);

        assertEquals(6250, restored.getArcaneStored());
        assertEquals(68, restored.getProgress());
    }

    @Test
    public void magicMachinesAcceptOnlyTheirOwnValidRecipeInputs() {
        MagicMachineRecipes.registerDefaults();
        TileEntityMagicMachine runeTable = new TileEntityMagicMachine(MagicBlocks.MachineKind.RUNE_TABLE);
        TileEntityMagicMachine forge = new TileEntityMagicMachine(MagicBlocks.MachineKind.MYSTIC_FORGE);

        ItemStack arcaneFragment = new ItemStack(MagicItems.ARCANE_FRAGMENT);
        assertTrue(runeTable.isItemValidForSlot(0, arcaneFragment));
        assertFalse(runeTable.isItemValidForSlot(1, arcaneFragment));
        assertFalse(forge.isItemValidForSlot(0, arcaneFragment));

        ItemStack ingot = new ItemStack(MagicItems.ENCHANTED_INGOT);
        forge.setInventorySlotContents(0, ingot.copy());
        assertTrue(forge.isItemValidForSlot(1, new ItemStack(MagicItems.ARCANE_CRYSTAL)));
        assertFalse(forge.isItemValidForSlot(1, new ItemStack(MagicItems.ESSENCES[0])));
    }

    @Test
    public void sawmillAndInductionFurnaceHaveFunctionalRecipes() {
        TileEntityIndustrialMachine.ProcessingRecipe sawmill = TileEntityIndustrialMachine.findRecipe(
                IndustrialMachineType.SAWMILL, new ItemStack(Blocks.LOG, 1, 0), ItemStack.EMPTY);
        assertNotNull(sawmill);
        assertEquals(Item.getItemFromBlock(Blocks.PLANKS), sawmill.getOutput().getItem());
        assertEquals(6, sawmill.getOutput().getCount());
        assertEquals(0, sawmill.getOutput().getMetadata());
        assertEquals(1, sawmill.getConsumeFirst());
        assertEquals(1, sawmill.getOutputSlot());

        TileEntityIndustrialMachine.ProcessingRecipe induction = TileEntityIndustrialMachine.findRecipe(
                IndustrialMachineType.INDUCTION_FURNACE, new ItemStack(Blocks.IRON_ORE), ItemStack.EMPTY);
        assertNotNull(induction);
        assertEquals(Items.IRON_INGOT, induction.getOutput().getItem());
        assertEquals(24, induction.getEnergyPerTick());
        assertEquals(20, induction.getProcessTicks());
    }

    @Test
    public void sharedInventoryPreservesStackMetadataAndTagThroughNbt() {
        InventoryPersistenceProbe source = new InventoryPersistenceProbe();
        ItemStack taggedCoal = new ItemStack(Items.COAL, 7, 1);
        NBTTagCompound stackTag = new NBTTagCompound();
        stackTag.setString("Marker", "persisted");
        taggedCoal.setTagCompound(stackTag);
        source.setInventorySlotContents(2, taggedCoal);

        NBTTagCompound saved = source.writeToNBT(new NBTTagCompound());
        InventoryPersistenceProbe restored = new InventoryPersistenceProbe();
        restored.readFromNBT(saved);

        ItemStack loaded = restored.getStackInSlot(2);
        assertEquals(Items.COAL, loaded.getItem());
        assertEquals(7, loaded.getCount());
        assertEquals(1, loaded.getMetadata());
        assertNotNull(loaded.getTagCompound());
        assertEquals("persisted", loaded.getTagCompound().getString("Marker"));
    }

    @Test
    public void generatorPreservesFuelHandlerInventoryAndEnergyThroughNbt() {
        TileEntityGenerator source = new TileEntityGenerator(0);
        source.setEnergy(12345.5D);
        ItemStack fuel = new ItemStack(Items.COAL, 4, 1);
        NBTTagCompound fuelTag = new NBTTagCompound();
        fuelTag.setString("Marker", "generator-fuel");
        fuel.setTagCompound(fuelTag);
        assertTrue(source.getInventory().insertItem(0, fuel, false).isEmpty());

        NBTTagCompound saved = source.writeToNBT(new NBTTagCompound());
        TileEntityGenerator restored = new TileEntityGenerator();
        restored.readFromNBT(saved);

        assertEquals(0, restored.getGeneratorType());
        assertEquals(12345.5D, restored.getEnergy(), 0.001D);
        ItemStack loadedFuel = restored.getInventory().getStackInSlot(0);
        assertEquals(Items.COAL, loadedFuel.getItem());
        assertEquals(4, loadedFuel.getCount());
        assertEquals(1, loadedFuel.getMetadata());
        assertEquals("generator-fuel", loadedFuel.getTagCompound().getString("Marker"));
    }

    @Test
    public void industrialMachinePreservesFourPhysicalSlotsAndTankThroughNbt() throws Exception {
        TileEntityIndustrialMachine source = new TileEntityIndustrialMachine();
        source.setInventorySlotContents(3, new ItemStack(Items.DIAMOND, 2));
        FluidTank sourceTank = industrialTank(source);
        assertEquals(2500, sourceTank.fill(new FluidStack(FluidRegistry.WATER, 2500), true));

        NBTTagCompound saved = source.writeToNBT(new NBTTagCompound());
        TileEntityIndustrialMachine restored = new TileEntityIndustrialMachine();
        restored.readFromNBT(saved);

        assertEquals(2, restored.getSizeInventory());
        assertEquals(Items.DIAMOND, restored.getStackInSlot(3).getItem());
        assertEquals(2, restored.getStackInSlot(3).getCount());
        assertEquals(2500, industrialTank(restored).getFluidAmount());
    }

    @Test
    public void fluidTankCallbackRunsForCommittedChangesNotSimulations() {
        final int[] changes = {0};
        DirtyFluidTank tank = new DirtyFluidTank(5000, new Runnable() {
            @Override public void run() { changes[0]++; }
        });
        FluidStack water = new FluidStack(FluidRegistry.WATER, 5000);

        assertEquals(5000, tank.fill(water, false));
        assertEquals(0, changes[0]);
        int beforeFill = changes[0];
        assertEquals(5000, tank.fill(water, true));
        assertTrue(changes[0] > beforeFill);
        assertEquals(5000, tank.getFluidAmount());
        int beforeSimulatedDrain = changes[0];
        assertEquals(1000, tank.drain(1000, false).amount);
        assertEquals(beforeSimulatedDrain, changes[0]);
        int beforeDrain = changes[0];
        assertEquals(1000, tank.drain(1000, true).amount);
        assertTrue(changes[0] > beforeDrain);
    }

    @Test
    public void blockFluidCapabilityPreservesContentsThroughTileNbt() {
        TileEntityAethericFluidTank source = new TileEntityAethericFluidTank();
        IFluidHandler sourceHandler = source.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
        assertNotNull(sourceHandler);
        assertEquals(3000, sourceHandler.fill(new FluidStack(FluidRegistry.WATER, 3000), true));

        NBTTagCompound saved = source.writeToNBT(new NBTTagCompound());
        TileEntityAethericFluidTank restored = new TileEntityAethericFluidTank();
        restored.readFromNBT(saved);
        IFluidHandler restoredHandler = restored.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
        FluidStack drained = restoredHandler.drain(3000, true);

        assertNotNull(drained);
        assertEquals(FluidRegistry.WATER, drained.getFluid());
        assertEquals(3000, drained.amount);
    }

    private static FluidTank industrialTank(TileEntityIndustrialMachine machine) throws Exception {
        Field field = TileEntityIndustrialMachine.class.getDeclaredField("fluidTank");
        field.setAccessible(true);
        return (FluidTank) field.get(machine);
    }

    public static class InventoryPersistenceProbe extends TileEntityInventoryBase {
        public InventoryPersistenceProbe() {
            super(4);
        }
    }
}
