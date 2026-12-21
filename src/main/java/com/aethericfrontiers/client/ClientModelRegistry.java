package com.aethericfrontiers.client;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.block.IndustrialMachineType;
import com.aethericfrontiers.block.BlockGenerator;
import com.aethericfrontiers.block.ModBlocks;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = AethericFrontiers.MODID, value = net.minecraftforge.fml.relauncher.Side.CLIENT)
public final class ClientModelRegistry {
    private ClientModelRegistry() {}

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        if (ModBlocks.ENERGY_CABLE != null) {
            Item cableItem = Item.getItemFromBlock(ModBlocks.ENERGY_CABLE);
            if (cableItem != null) ModelLoader.setCustomModelResourceLocation(cableItem, 0,
                    new ModelResourceLocation(AethericFrontiers.MODID + ":energy_cable", "inventory"));
        }
        if (ModBlocks.GENERATOR == null) return;
        Item casingItem = Item.getItemFromBlock(ModBlocks.REACTOR_CASING);
        if (casingItem != null) ModelLoader.setCustomModelResourceLocation(casingItem, 0,
                new ModelResourceLocation(AethericFrontiers.MODID + ":reactor_casing", "inventory"));
        Item item = Item.getItemFromBlock(ModBlocks.GENERATOR);
        for (int meta = 0; meta < BlockGenerator.GeneratorType.values().length; meta++) {
            String name = BlockGenerator.GeneratorType.values()[meta].getName();
            ModelLoader.setCustomModelResourceLocation(item, meta,
                    new ModelResourceLocation(AethericFrontiers.MODID + ":generator_" + name, "inventory"));
        }
        Item machineItem = Item.getItemFromBlock(
                com.aethericfrontiers.common.registry.ModBlocks.INDUSTRIAL_MACHINE);
        for (IndustrialMachineType type : IndustrialMachineType.values()) {
            ModelLoader.setCustomModelResourceLocation(machineItem, type.getMetadata(),
                    new ModelResourceLocation(AethericFrontiers.MODID + ":" + type.getName(), "inventory"));
        }
        Item batteryItem = Item.getItemFromBlock(com.aethericfrontiers.common.registry.ModBlocks.ENERGY_BATTERY);
        for (int meta = 0; meta < 3; meta++) ModelLoader.setCustomModelResourceLocation(batteryItem, meta,
                new ModelResourceLocation(AethericFrontiers.MODID + ":energy_battery_" + new String[]{"basic", "advanced", "elite"}[meta], "inventory"));
        Item basicCable = Item.getItemFromBlock(ModBlocks.ENERGY_CABLE);
        if (basicCable != null) ModelLoader.setCustomModelResourceLocation(basicCable, 0, new ModelResourceLocation(AethericFrontiers.MODID + ":energy_cable", "inventory"));
        Item reinforcedCable = Item.getItemFromBlock(ModBlocks.ENERGY_CABLE_REINFORCED);
        if (reinforcedCable != null) ModelLoader.setCustomModelResourceLocation(reinforcedCable, 0, new ModelResourceLocation(AethericFrontiers.MODID + ":energy_cable_reinforced", "inventory"));
        Item advancedCable = Item.getItemFromBlock(ModBlocks.ENERGY_CABLE_ADVANCED);
        if (advancedCable != null) ModelLoader.setCustomModelResourceLocation(advancedCable, 0, new ModelResourceLocation(AethericFrontiers.MODID + ":energy_cable_advanced", "inventory"));
        Item itemPipe = Item.getItemFromBlock(ModBlocks.ITEM_PIPE);
        if (itemPipe != null) ModelLoader.setCustomModelResourceLocation(itemPipe, 0, new ModelResourceLocation(AethericFrontiers.MODID + ":item_pipe", "inventory"));
        Item fluidPipe = Item.getItemFromBlock(ModBlocks.FLUID_PIPE);
        if (fluidPipe != null) ModelLoader.setCustomModelResourceLocation(fluidPipe, 0, new ModelResourceLocation(AethericFrontiers.MODID + ":fluid_pipe", "inventory"));
        Item reinforcedItemPipe = Item.getItemFromBlock(ModBlocks.ITEM_PIPE_REINFORCED);
        if (reinforcedItemPipe != null) ModelLoader.setCustomModelResourceLocation(reinforcedItemPipe, 0, new ModelResourceLocation(AethericFrontiers.MODID + ":item_pipe_reinforced", "inventory"));
        Item advancedItemPipe = Item.getItemFromBlock(ModBlocks.ITEM_PIPE_ADVANCED);
        if (advancedItemPipe != null) ModelLoader.setCustomModelResourceLocation(advancedItemPipe, 0, new ModelResourceLocation(AethericFrontiers.MODID + ":item_pipe_advanced", "inventory"));
        Item reinforcedFluidPipe = Item.getItemFromBlock(ModBlocks.FLUID_PIPE_REINFORCED);
        if (reinforcedFluidPipe != null) ModelLoader.setCustomModelResourceLocation(reinforcedFluidPipe, 0, new ModelResourceLocation(AethericFrontiers.MODID + ":fluid_pipe_reinforced", "inventory"));
        Item advancedFluidPipe = Item.getItemFromBlock(ModBlocks.FLUID_PIPE_ADVANCED);
        if (advancedFluidPipe != null) ModelLoader.setCustomModelResourceLocation(advancedFluidPipe, 0, new ModelResourceLocation(AethericFrontiers.MODID + ":fluid_pipe_advanced", "inventory"));
        Item tankItem = Item.getItemFromBlock(com.aethericfrontiers.common.registry.ModBlocks.FLUID_TANK);
        for (int meta = 0; meta < 3; meta++) ModelLoader.setCustomModelResourceLocation(tankItem, meta,
                new ModelResourceLocation(AethericFrontiers.MODID + ":fluid_tank_" + new String[]{"basic", "advanced", "industrial"}[meta], "inventory"));
    }
}
