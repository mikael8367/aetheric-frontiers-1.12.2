package com.aethericfrontiers.common.registry;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.recipe.MachineRecipes;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;

public final class ModRecipes {
    private static boolean registered;

    private ModRecipes() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        MachineRecipes.registerDefaults();

        shaped("aetheric_crystal", new ItemStack(ModItems.AETHERIC_CRYSTAL),
                " P ", "PDP", " P ", 'P', Items.PRISMARINE_CRYSTALS, 'D', Items.DIAMOND);
        shaped("conflux_core", new ItemStack(ModBlocks.CONFLUX_CORE),
                "IRI", "RCR", "IRI", 'I', Items.IRON_INGOT, 'R', Items.REDSTONE, 'C', ModItems.AETHERIC_CRYSTAL);
        shaped("industrial_crusher", new ItemStack(ModBlocks.INDUSTRIAL_CRUSHER),
                "III", "DPD", "III", 'I', Items.IRON_INGOT, 'D', Items.DIAMOND, 'P', Blocks.PISTON);
        shaped("arcane_altar", new ItemStack(ModBlocks.ARCANE_ALTAR),
                "OEO", "OCO", "OOO", 'O', Blocks.OBSIDIAN, 'E', Items.ENDER_PEARL, 'C', ModItems.AETHERIC_CRYSTAL);

        GameRegistry.addSmelting(ModItems.IRON_DUST, new ItemStack(Items.IRON_INGOT), 0.7F);
        GameRegistry.addSmelting(ModItems.GOLD_DUST, new ItemStack(Items.GOLD_INGOT), 0.7F);
        registered = true;
    }

    private static void shaped(String name, ItemStack output, Object... recipe) {
        GameRegistry.addShapedRecipe(new ResourceLocation(AethericFrontiers.MODID, name),
                new ResourceLocation(AethericFrontiers.MODID, "technology"), output, recipe);
    }
}
