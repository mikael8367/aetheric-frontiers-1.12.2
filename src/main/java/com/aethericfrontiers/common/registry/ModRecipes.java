package com.aethericfrontiers.common.registry;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.block.IndustrialMachineType;
import com.aethericfrontiers.common.block.OreType;
import net.minecraftforge.oredict.OreDictionary;
import com.aethericfrontiers.common.recipe.MachineRecipes;
import com.aethericfrontiers.common.registry.ModBlocks;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;

public final class ModRecipes {
    private static boolean registered;

    private ModRecipes() { }

    public static void register() {
        if (registered) return;
        MachineRecipes.registerDefaults();

        shaped("aetheric_crystal", new ItemStack(ModItems.AETHERIC_CRYSTAL),
                " P ", "PDP", " P ", 'P', Items.PRISMARINE_CRYSTALS, 'D', Items.DIAMOND);
        shaped("conflux_core", new ItemStack(ModBlocks.CONFLUX_CORE),
                "IRI", "RCR", "IRI", 'I', Items.IRON_INGOT, 'R', Items.REDSTONE, 'C', ModItems.AETHERIC_CRYSTAL);
        shaped("industrial_crusher", new ItemStack(ModBlocks.INDUSTRIAL_CRUSHER),
                "III", "DPD", "III", 'I', Items.IRON_INGOT, 'D', Items.DIAMOND, 'P', Blocks.PISTON);
        shaped("arcane_altar", new ItemStack(ModBlocks.ARCANE_ALTAR),
                "OEO", "OCO", "OOO", 'O', Blocks.OBSIDIAN, 'E', Items.ENDER_PEARL, 'C', ModItems.AETHERIC_CRYSTAL);

        shaped("industrial_compressor", machine(IndustrialMachineType.COMPRESSOR),
                "III", "IPI", "IRI", 'I', Items.IRON_INGOT, 'P', Blocks.PISTON, 'R', Items.REDSTONE);
        shaped("industrial_alloy_smelter", machine(IndustrialMachineType.ALLOY_SMELTER),
                "IGI", "IFI", "IRI", 'I', Items.IRON_INGOT, 'G', Items.GOLD_INGOT, 'F', Blocks.FURNACE, 'R', Items.REDSTONE);
        shaped("advanced_furnace", machine(IndustrialMachineType.ADVANCED_FURNACE),
                "III", "IFI", "IRI", 'I', Items.IRON_INGOT, 'F', Blocks.FURNACE, 'R', Blocks.REDSTONE_BLOCK);
        shaped("fluid_extractor", machine(IndustrialMachineType.FLUID_EXTRACTOR),
                "IPI", "BFB", "IRI", 'I', Items.IRON_INGOT, 'P', Blocks.PISTON, 'B', Items.BUCKET, 'F', Blocks.FURNACE, 'R', Items.REDSTONE);
        shaped("industrial_recycler", machine(IndustrialMachineType.RECYCLER),
                "IHI", "ICI", "IRI", 'I', Items.IRON_INGOT, 'H', Blocks.HOPPER, 'C', Blocks.CHEST, 'R', Items.REDSTONE);
        shaped("automated_miner", machine(IndustrialMachineType.AUTOMATED_MINER),
                "IDI", "PDP", "IRI", 'I', Items.IRON_INGOT, 'D', Items.DIAMOND_PICKAXE, 'P', Blocks.PISTON, 'R', Blocks.REDSTONE_BLOCK);
        shaped("energy_bank", machine(IndustrialMachineType.ENERGY_BANK),
                "RGR", "GCG", "RGR", 'R', Blocks.REDSTONE_BLOCK, 'G', Items.GOLD_INGOT, 'C', ModItems.AETHERIC_CRYSTAL);
        shaped("electric_sawmill", machine(IndustrialMachineType.SAWMILL),
                "III", "GPG", "IRI", 'I', Items.IRON_INGOT, 'G', Blocks.GLASS, 'P', Blocks.PISTON, 'R', Items.REDSTONE);
        shaped("induction_furnace", machine(IndustrialMachineType.INDUCTION_FURNACE),
                "IGI", "IFI", "IRI", 'I', Items.IRON_INGOT, 'G', Items.GOLD_INGOT, 'F', Blocks.FURNACE, 'R', Blocks.REDSTONE_BLOCK);
        shaped("electric_pump", machine(IndustrialMachineType.ELECTRIC_PUMP),
                "IBI", "PFP", "IRI", 'I', Items.IRON_INGOT, 'B', Items.BUCKET, 'P', Blocks.PISTON, 'F', Blocks.FURNACE, 'R', Items.REDSTONE);
        shaped("enrichment_chamber", machine(IndustrialMachineType.ENRICHMENT_CHAMBER),
                "OGO", "IPI", "ORO", 'O', ModItems.OSMIUM_INGOT, 'G', Items.GOLD_INGOT,
                'I', Items.IRON_INGOT, 'P', Blocks.PISTON, 'R', Blocks.REDSTONE_BLOCK);
        shaped("ore_washer", machine(IndustrialMachineType.ORE_WASHER),
                "TBT", "PWP", "TRT", 'T', ModItems.TIN_INGOT, 'B', Items.BUCKET,
                'P', Blocks.PISTON, 'W', Blocks.CAULDRON, 'R', Items.REDSTONE);
        shaped("energized_smelter", machine(IndustrialMachineType.ENERGIZED_SMELTER),
                "OFO", "GRG", "OFO", 'O', ModItems.OSMIUM_INGOT, 'F', Blocks.FURNACE,
                'G', Items.GOLD_INGOT, 'R', Blocks.REDSTONE_BLOCK);
        shaped("ore_grinder", new ItemStack(ModBlocks.ORE_GRINDER),
                "III", "PDP", "IRI", 'I', Items.IRON_INGOT, 'P', Blocks.PISTON,
                'D', Items.DIAMOND, 'R', Items.REDSTONE);
        shaped("arcane_fusion_furnace", new ItemStack(ModBlocks.ARCANE_FUSION_FURNACE),
                "SAS", "PFP", "SRS", 'S', ModItems.STEEL_INGOT, 'A', ModItems.AETHERIC_CRYSTAL,
                'P', Blocks.PISTON, 'F', Blocks.FURNACE, 'R', Blocks.REDSTONE_BLOCK);

        GameRegistry.addSmelting(ModItems.IRON_DUST, new ItemStack(Items.IRON_INGOT), 0.7F);
        GameRegistry.addSmelting(ModItems.GOLD_DUST, new ItemStack(Items.GOLD_INGOT), 0.7F);
        registerMetalOre(OreType.COPPER, "Copper", ModItems.COPPER_DUST, ModItems.COPPER_INGOT);
        registerMetalOre(OreType.TIN, "Tin", ModItems.TIN_DUST, ModItems.TIN_INGOT);
        registerMetalOre(OreType.OSMIUM, "Osmium", ModItems.OSMIUM_DUST, ModItems.OSMIUM_INGOT);
        registerMetalOre(OreType.URANIUM, "Uranium", ModItems.URANIUM_DUST, ModItems.URANIUM_INGOT);
        registerMetalOre(OreType.SILVER, "Silver", ModItems.SILVER_DUST, ModItems.SILVER_INGOT);
        registerMetalOre(OreType.LEAD, "Lead", ModItems.LEAD_DUST, ModItems.LEAD_INGOT);
        registerMetalOre(OreType.NICKEL, "Nickel", ModItems.NICKEL_DUST, ModItems.NICKEL_INGOT);
        registerMetalOre(OreType.LITHIUM, "Lithium", ModItems.LITHIUM_DUST, ModItems.LITHIUM_INGOT);
        registerMetalOre(OreType.PLATINUM, "Platinum", ModItems.PLATINUM_DUST, ModItems.PLATINUM_INGOT);
        registered = true;
    }

    private static void registerMetalOre(OreType type, String dictionaryName,
                                         net.minecraft.item.Item dust, net.minecraft.item.Item ingot) {
        ItemStack ore = new ItemStack(ModBlocks.AETHERIC_ORE, 1, type.getMetadata());
        OreDictionary.registerOre("ore" + dictionaryName, ore);
        OreDictionary.registerOre("dust" + dictionaryName, dust);
        OreDictionary.registerOre("ingot" + dictionaryName, ingot);
        GameRegistry.addSmelting(ore, new ItemStack(ingot), 0.7F);
        GameRegistry.addSmelting(dust, new ItemStack(ingot), 0.7F);
    }

    private static ItemStack machine(IndustrialMachineType type) {
        return new ItemStack(ModBlocks.INDUSTRIAL_MACHINE, 1, type.getMetadata());
    }

    private static void shaped(String name, ItemStack output, Object... recipe) {
        GameRegistry.addShapedRecipe(new ResourceLocation(AethericFrontiers.MODID, name),
                new ResourceLocation(AethericFrontiers.MODID, "technology"), output, recipe);
    }
}
