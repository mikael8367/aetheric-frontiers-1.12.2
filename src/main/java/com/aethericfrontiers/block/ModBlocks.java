package com.aethericfrontiers.block;

import com.aethericfrontiers.AethericFrontiers;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = AethericFrontiers.MODID)
public final class ModBlocks {
    public static BlockGenerator GENERATOR;
    public static BlockCable ENERGY_CABLE;
    public static BlockReactorCasing REACTOR_CASING;

    private ModBlocks() {}

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        GENERATOR = new BlockGenerator();
        ENERGY_CABLE = new BlockCable();
        REACTOR_CASING = new BlockReactorCasing();
        event.getRegistry().register(GENERATOR);
        event.getRegistry().register(ENERGY_CABLE);
        event.getRegistry().register(REACTOR_CASING);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<net.minecraft.item.Item> event) {
        if (GENERATOR != null) {
            ItemBlock generatorItem = new ItemBlock(GENERATOR) {
                @Override public int getMetadata(int damage) { return damage; }
                @Override public String getUnlocalizedName(ItemStack stack) {
                    int meta = Math.max(0, Math.min(BlockGenerator.GeneratorType.values().length - 1, stack.getMetadata()));
                    return "tile.aethericfrontiers.generator." + BlockGenerator.GeneratorType.values()[meta].getName();
                }
                @Override public void getSubItems(net.minecraft.creativetab.CreativeTabs tab, NonNullList<ItemStack> items) {
                    if (!isInCreativeTab(tab)) return;
                    for (int i = 0; i < BlockGenerator.GeneratorType.values().length; i++)
                        items.add(new ItemStack(this, 1, i));
                }
            };
            generatorItem.setRegistryName(GENERATOR.getRegistryName());
            generatorItem.setHasSubtypes(true);
            event.getRegistry().register(generatorItem);
        }
        if (ENERGY_CABLE != null) {
            ItemBlock cableItem = new ItemBlock(ENERGY_CABLE);
            cableItem.setRegistryName(ENERGY_CABLE.getRegistryName());
            event.getRegistry().register(cableItem);
        }
        if (REACTOR_CASING != null) {
            ItemBlock casingItem = new ItemBlock(REACTOR_CASING);
            casingItem.setRegistryName(REACTOR_CASING.getRegistryName());
            event.getRegistry().register(casingItem);
        }
    }
}
