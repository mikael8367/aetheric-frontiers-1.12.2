package com.aethericfrontiers.common.tile;

import com.aethericfrontiers.common.block.IndustrialMachineType;
import com.aethericfrontiers.common.registry.ModBlocks;
import com.aethericfrontiers.common.registry.ModItems;
import com.aethericfrontiers.testutil.MinecraftTestBootstrap;
import net.minecraft.item.ItemStack;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class IndustrialMachineExpansionTest {
    @BeforeClass
    public static void bootstrapMinecraft() {
        MinecraftTestBootstrap.bootstrap();
    }

    @Test
    public void newMachinesUseSeparateBlocksWithoutChangingPublishedMetadata() {
        String[] publishedNames = {
                "compressor", "alloy_smelter", "advanced_furnace", "fluid_extractor",
                "recycler", "automated_miner", "energy_bank", "sawmill",
                "induction_furnace", "electric_pump", "enrichment_chamber", "ore_washer",
                "energized_smelter", "auto_planter", "crop_harvester", "composter"
        };
        for (int metadata = 0; metadata < publishedNames.length; metadata++) {
            IndustrialMachineType type = IndustrialMachineType.byMetadata(metadata);
            assertEquals(metadata, type.getMetadata());
            assertEquals(publishedNames[metadata], type.getName());
        }
        assertEquals(16, IndustrialMachineType.metadataVariants().size());
        assertFalse(IndustrialMachineType.ORE_GRINDER.hasMetadataVariant());
        assertFalse(IndustrialMachineType.ARCANE_FUSION_FURNACE.hasMetadataVariant());
        assertSame(IndustrialMachineType.ORE_GRINDER, ModBlocks.ORE_GRINDER.getMachineType());
        assertSame(IndustrialMachineType.ARCANE_FUSION_FURNACE, ModBlocks.ARCANE_FUSION_FURNACE.getMachineType());
        assertEquals("aethericfrontiers:ore_grinder", ModBlocks.ORE_GRINDER.getRegistryName().toString());
        assertEquals("aethericfrontiers:arcane_fusion_furnace",
                ModBlocks.ARCANE_FUSION_FURNACE.getRegistryName().toString());
        assertSame(IndustrialMachineType.COMPRESSOR, IndustrialMachineType.byMetadata(16));
        assertSame(IndustrialMachineType.COMPRESSOR, IndustrialMachineType.byMetadata(17));
        assertSame(IndustrialMachineType.COMPRESSOR, IndustrialMachineType.byMetadata(99));
    }

    @Test
    public void arcaneFusionFurnaceMakesAetheriteFromCrystalAndSteelInEitherInputOrder() {
        TileEntityIndustrialMachine.ProcessingRecipe forward = TileEntityIndustrialMachine.findRecipe(
                IndustrialMachineType.ARCANE_FUSION_FURNACE,
                new ItemStack(ModItems.AETHERIC_CRYSTAL), new ItemStack(ModItems.STEEL_INGOT));
        TileEntityIndustrialMachine.ProcessingRecipe reverse = TileEntityIndustrialMachine.findRecipe(
                IndustrialMachineType.ARCANE_FUSION_FURNACE,
                new ItemStack(ModItems.STEEL_INGOT), new ItemStack(ModItems.AETHERIC_CRYSTAL));

        assertNotNull(forward);
        assertNotNull(reverse);
        assertEquals(ModItems.AETHERITE_INGOT, forward.getOutput().getItem());
        assertEquals(1, forward.getOutput().getCount());
        assertEquals(2, forward.getOutputSlot());
        assertEquals(24, forward.getEnergyPerTick());
        assertEquals(160, forward.getProcessTicks());
        assertEquals(ModItems.AETHERITE_INGOT, reverse.getOutput().getItem());

        assertNull(TileEntityIndustrialMachine.findRecipe(
                IndustrialMachineType.ARCANE_FUSION_FURNACE,
                new ItemStack(ModItems.AETHERIC_CRYSTAL), new ItemStack(ModItems.AETHERIC_CRYSTAL)));
    }
}
