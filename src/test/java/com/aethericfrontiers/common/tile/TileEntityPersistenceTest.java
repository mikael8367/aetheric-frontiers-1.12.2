package com.aethericfrontiers.common.tile;

import com.aethericfrontiers.common.capability.ArcaneEnergyStorage;
import com.aethericfrontiers.common.magic.MagicMachineRecipes;
import com.aethericfrontiers.common.magic.block.MagicBlocks;
import com.aethericfrontiers.common.magic.item.MagicItems;
import com.aethericfrontiers.common.magic.tile.TileEntityMagicMachine;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TileEntityPersistenceTest {
    @BeforeClass
    public static void bootstrapRegistries() {
        Bootstrap.register();
        GameRegistry.registerTileEntity(TileEntityConfluxCore.class,
                new ResourceLocation("minecraft", "test_conflux_core"));
        GameRegistry.registerTileEntity(TileEntityIndustrialCrusher.class,
                new ResourceLocation("minecraft", "test_industrial_crusher"));
        GameRegistry.registerTileEntity(TileEntityArcaneAltar.class,
                new ResourceLocation("minecraft", "test_arcane_altar"));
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
}
