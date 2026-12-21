package com.aethericfrontiers.client;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.block.IndustrialMachineType;
import com.aethericfrontiers.common.registry.ModBlocks;
import com.aethericfrontiers.common.registry.ModItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = AethericFrontiers.MODID, value = Side.CLIENT)
public final class ClientRegistryEvents {
    private ClientRegistryEvents() { }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        register(ModItems.AETHERIC_CRYSTAL);
        register(ModItems.IRON_DUST);
        register(ModItems.GOLD_DUST);
        register(ModItems.AETHERIUM_INGOT);
        register(ModItems.STEEL_INGOT);
        registerBlock(ModBlocks.CONFLUX_CORE);
        registerBlock(ModBlocks.INDUSTRIAL_CRUSHER);
        registerBlock(ModBlocks.ARCANE_ALTAR);
        Item machines = Item.getItemFromBlock(ModBlocks.INDUSTRIAL_MACHINE);
        for (IndustrialMachineType type : IndustrialMachineType.values()) {
            ModelLoader.setCustomModelResourceLocation(machines, type.getMetadata(),
                    new ModelResourceLocation(AethericFrontiers.MODID + ":" + type.getName(), "inventory"));
        }
    }

    private static void register(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }

    private static void registerBlock(net.minecraft.block.Block block) {
        Item item = Item.getItemFromBlock(block);
        if (item instanceof ItemBlock) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                    new ModelResourceLocation(block.getRegistryName(), "inventory"));
        }
    }
}
