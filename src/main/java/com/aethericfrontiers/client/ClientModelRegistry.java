package com.aethericfrontiers.client;

import com.aethericfrontiers.AethericFrontiers;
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
        if (ModBlocks.GENERATOR == null) return;
        Item item = Item.getItemFromBlock(ModBlocks.GENERATOR);
        for (int meta = 0; meta < BlockGenerator.GeneratorType.values().length; meta++) {
            String name = BlockGenerator.GeneratorType.values()[meta].getName();
            ModelLoader.setCustomModelResourceLocation(item, meta,
                    new ModelResourceLocation(AethericFrontiers.MODID + ":generator_" + name, "inventory"));
        }
    }
}
