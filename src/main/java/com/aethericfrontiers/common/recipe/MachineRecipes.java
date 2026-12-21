package com.aethericfrontiers.common.recipe;

import com.aethericfrontiers.common.registry.ModItems;
import com.aethericfrontiers.common.registry.ModBlocks;
import com.aethericfrontiers.common.block.OreType;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MachineRecipes {
    private static final List<CrusherRecipe> CRUSHER_RECIPES = new ArrayList<CrusherRecipe>();
    private static final List<ArcaneRecipe> ARCANE_RECIPES = new ArrayList<ArcaneRecipe>();
    private static boolean defaultsRegistered;

    private MachineRecipes() {
    }

    public static void registerDefaults() {
        if (defaultsRegistered) {
            return;
        }
        registerCrusher(new ItemStack(Blocks.IRON_ORE), new ItemStack(ModItems.IRON_DUST, 2), 4, 80);
        registerCrusher(new ItemStack(Blocks.GOLD_ORE), new ItemStack(ModItems.GOLD_DUST, 2), 4, 80);
        registerCrusher(new ItemStack(ModBlocks.AETHERIC_ORE, 1, OreType.COPPER.getMetadata()), new ItemStack(ModItems.COPPER_DUST, 2), 5, 90);
        registerCrusher(new ItemStack(ModBlocks.AETHERIC_ORE, 1, OreType.TIN.getMetadata()), new ItemStack(ModItems.TIN_DUST, 2), 5, 90);
        registerCrusher(new ItemStack(ModBlocks.AETHERIC_ORE, 1, OreType.OSMIUM.getMetadata()), new ItemStack(ModItems.OSMIUM_DUST, 2), 7, 100);
        registerCrusher(new ItemStack(ModBlocks.AETHERIC_ORE, 1, OreType.URANIUM.getMetadata()), new ItemStack(ModItems.URANIUM_DUST, 2), 8, 120);
        registerCrusher(new ItemStack(ModBlocks.AETHERIC_ORE, 1, OreType.SILVER.getMetadata()), new ItemStack(ModItems.SILVER_DUST, 2), 6, 100);
        registerCrusher(new ItemStack(ModBlocks.AETHERIC_ORE, 1, OreType.LEAD.getMetadata()), new ItemStack(ModItems.LEAD_DUST, 2), 6, 100);
        registerArcane(new ItemStack(Items.IRON_INGOT), new ItemStack(ModItems.AETHERIC_CRYSTAL),
                new ItemStack(ModItems.AETHERIUM_INGOT), 8, 100);
        defaultsRegistered = true;
    }

    private static void registerCrusher(ItemStack input, ItemStack output, int energyPerTick, int processTicks) {
        CRUSHER_RECIPES.add(new CrusherRecipe(input, output, energyPerTick, processTicks));
    }

    private static void registerArcane(ItemStack first, ItemStack second, ItemStack output,
                                       int arcanePerTick, int processTicks) {
        ARCANE_RECIPES.add(new ArcaneRecipe(first, second, output, arcanePerTick, processTicks));
    }

    public static CrusherRecipe findCrusherRecipe(ItemStack input) {
        for (CrusherRecipe recipe : CRUSHER_RECIPES) {
            if (recipe.matches(input)) {
                return recipe;
            }
        }
        return null;
    }

    public static ArcaneRecipe findArcaneRecipe(ItemStack first, ItemStack second) {
        for (ArcaneRecipe recipe : ARCANE_RECIPES) {
            if (recipe.matches(first, second)) {
                return recipe;
            }
        }
        return null;
    }

    public static List<CrusherRecipe> getCrusherRecipes() {
        return Collections.unmodifiableList(CRUSHER_RECIPES);
    }

    public static List<ArcaneRecipe> getArcaneRecipes() {
        return Collections.unmodifiableList(ARCANE_RECIPES);
    }

    private static boolean sameItem(ItemStack expected, ItemStack actual) {
        return expected != null && actual != null && !expected.isEmpty() && !actual.isEmpty()
                && expected.getItem() == actual.getItem()
                && expected.getMetadata() == actual.getMetadata();
    }

    public static final class CrusherRecipe {
        private final ItemStack input;
        private final ItemStack output;
        private final int energyPerTick;
        private final int processTicks;

        private CrusherRecipe(ItemStack input, ItemStack output, int energyPerTick, int processTicks) {
            this.input = input.copy();
            this.output = output.copy();
            this.energyPerTick = Math.max(1, energyPerTick);
            this.processTicks = Math.max(1, processTicks);
        }

        public boolean matches(ItemStack candidate) {
            return sameItem(input, candidate);
        }

        public ItemStack getOutput() {
            return output.copy();
        }

        public int getEnergyPerTick() {
            return energyPerTick;
        }

        public int getProcessTicks() {
            return processTicks;
        }
    }

    public static final class ArcaneRecipe {
        private final ItemStack first;
        private final ItemStack second;
        private final ItemStack output;
        private final int arcanePerTick;
        private final int processTicks;

        private ArcaneRecipe(ItemStack first, ItemStack second, ItemStack output,
                             int arcanePerTick, int processTicks) {
            this.first = first.copy();
            this.second = second.copy();
            this.output = output.copy();
            this.arcanePerTick = Math.max(1, arcanePerTick);
            this.processTicks = Math.max(1, processTicks);
        }

        public boolean acceptsInput(ItemStack candidate) {
            return sameItem(first, candidate) || sameItem(second, candidate);
        }

        public boolean matches(ItemStack firstInput, ItemStack secondInput) {
            return (sameItem(first, firstInput) && sameItem(second, secondInput))
                    || (sameItem(first, secondInput) && sameItem(second, firstInput));
        }

        public ItemStack getOutput() {
            return output.copy();
        }

        public int getArcanePerTick() {
            return arcanePerTick;
        }

        public int getProcessTicks() {
            return processTicks;
        }
    }
}
