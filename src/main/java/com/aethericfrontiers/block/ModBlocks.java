package com.aethericfrontiers.block;

import com.aethericfrontiers.AethericFrontiers;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = AethericFrontiers.MODID)
public final class ModBlocks {
    public static BlockGenerator GENERATOR;

    private ModBlocks() {}

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        GENERATOR = new BlockGenerator();
        event.getRegistry().register(GENERATOR);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<net.minecraft.item.Item> event) {
        if (GENERATOR == null) return;
        ItemBlock item = new ItemBlock(GENERATOR) {
            @Override public int getMetadata(int damage) { return damage; }
            @Override public String getUnlocalizedName(ItemStack stack) {
                int meta = Math.max(0, Math.min(BlockGenerator.GeneratorType.values().length - 1, stack.getMetadata()));
                return "tile.aethericfrontiers.generator." + BlockGenerator.GeneratorType.values()[meta].getName();
            }
            @Override public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
                if (!isInCreativeTab(tab)) return;
                for (int i = 0; i < BlockGenerator.GeneratorType.values().length; i++)
                    items.add(new ItemStack(this, 1, i));
            }
        };
        item.setRegistryName(GENERATOR.getRegistryName());
        item.setHasSubtypes(true);
        event.getRegistry().register(item);
    }
}
