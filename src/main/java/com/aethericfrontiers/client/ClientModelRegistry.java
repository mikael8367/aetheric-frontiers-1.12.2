package com.aethericfrontiers.client;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.block.BlockGenerator;
import com.aethericfrontiers.block.ModBlocks;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;

public final class ClientModelRegistry {
    private ClientModelRegistry() { }

    private static void model(Item item, int metadata, String path, String variant) {
        if (item != null) ModelLoader.setCustomModelResourceLocation(item, metadata,
                new ModelResourceLocation(AethericFrontiers.MODID + ":" + path, variant));
    }

    public static void registerModels() {
        if (ModBlocks.GENERATOR != null) {
            Item generatorItem = Item.getItemFromBlock(ModBlocks.GENERATOR);
            for (int meta = 0; meta < BlockGenerator.GeneratorType.values().length; meta++) {
                String name = BlockGenerator.GeneratorType.values()[meta].getName();
                model(generatorItem, meta, "generator_" + name, "inventory");
            }
            Item casingItem = Item.getItemFromBlock(ModBlocks.REACTOR_CASING);
            model(casingItem, 0, "reactor_casing", "inventory");
        }

        Item batteryItem = Item.getItemFromBlock(
                com.aethericfrontiers.common.registry.ModBlocks.ENERGY_BATTERY);
        String[] batteryTiers = {"basic", "advanced", "elite"};
        for (int meta = 0; meta < batteryTiers.length; meta++)
            model(batteryItem, meta, "energy_battery_" + batteryTiers[meta], "inventory");

        Item tankItem = Item.getItemFromBlock(
                com.aethericfrontiers.common.registry.ModBlocks.FLUID_TANK);
        String[] tankTiers = {"basic", "advanced", "industrial"};
        for (int meta = 0; meta < tankTiers.length; meta++)
            model(tankItem, meta, "fluid_tank_" + tankTiers[meta], "inventory");

        model(Item.getItemFromBlock(ModBlocks.ENERGY_CABLE), 0, "energy_cable", "inventory");
        model(Item.getItemFromBlock(ModBlocks.ENERGY_CABLE_REINFORCED), 0, "energy_cable_reinforced", "inventory");
        model(Item.getItemFromBlock(ModBlocks.ENERGY_CABLE_ADVANCED), 0, "energy_cable_advanced", "inventory");
        model(Item.getItemFromBlock(ModBlocks.ITEM_PIPE), 0, "item_pipe", "inventory");
        model(Item.getItemFromBlock(ModBlocks.ITEM_PIPE_REINFORCED), 0, "item_pipe_reinforced", "inventory");
        model(Item.getItemFromBlock(ModBlocks.ITEM_PIPE_ADVANCED), 0, "item_pipe_advanced", "inventory");
        model(Item.getItemFromBlock(ModBlocks.FLUID_PIPE), 0, "fluid_pipe", "inventory");
        model(Item.getItemFromBlock(ModBlocks.FLUID_PIPE_REINFORCED), 0, "fluid_pipe_reinforced", "inventory");
        model(Item.getItemFromBlock(ModBlocks.FLUID_PIPE_ADVANCED), 0, "fluid_pipe_advanced", "inventory");
    }
}
