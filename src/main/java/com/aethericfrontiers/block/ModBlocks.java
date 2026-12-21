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
    public static BlockCable ENERGY_CABLE_REINFORCED;
    public static BlockCable ENERGY_CABLE_ADVANCED;
    public static BlockItemPipe ITEM_PIPE;
    public static BlockItemPipe ITEM_PIPE_REINFORCED;
    public static BlockItemPipe ITEM_PIPE_ADVANCED;
    public static BlockFluidPipe FLUID_PIPE;
    public static BlockFluidPipe FLUID_PIPE_REINFORCED;
    public static BlockFluidPipe FLUID_PIPE_ADVANCED;
    public static BlockReactorCasing REACTOR_CASING;

    private ModBlocks() {}

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        GENERATOR = new BlockGenerator();
        ENERGY_CABLE = new BlockCable();
        ENERGY_CABLE_REINFORCED = new BlockCable("reinforced", 50000.0D, 2048.0D);
        ENERGY_CABLE_ADVANCED = new BlockCable("advanced", 250000.0D, 16000.0D);
        ITEM_PIPE = new BlockItemPipe();
        ITEM_PIPE_REINFORCED = new BlockItemPipe("reinforced", 4, 5);
        ITEM_PIPE_ADVANCED = new BlockItemPipe("advanced", 16, 2);
        FLUID_PIPE = new BlockFluidPipe();
        FLUID_PIPE_REINFORCED = new BlockFluidPipe("reinforced", 1000, 5);
        FLUID_PIPE_ADVANCED = new BlockFluidPipe("advanced", 4000, 2);
        REACTOR_CASING = new BlockReactorCasing();
        event.getRegistry().register(GENERATOR);
        event.getRegistry().register(ENERGY_CABLE);
        event.getRegistry().register(ENERGY_CABLE_REINFORCED);
        event.getRegistry().register(ENERGY_CABLE_ADVANCED);
        event.getRegistry().register(ITEM_PIPE);
        event.getRegistry().register(ITEM_PIPE_REINFORCED);
        event.getRegistry().register(ITEM_PIPE_ADVANCED);
        event.getRegistry().register(FLUID_PIPE);
        event.getRegistry().register(FLUID_PIPE_REINFORCED);
        event.getRegistry().register(FLUID_PIPE_ADVANCED);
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
        if (ENERGY_CABLE_REINFORCED != null) event.getRegistry().register(new ItemBlock(ENERGY_CABLE_REINFORCED).setRegistryName(ENERGY_CABLE_REINFORCED.getRegistryName()));
        if (ENERGY_CABLE_ADVANCED != null) event.getRegistry().register(new ItemBlock(ENERGY_CABLE_ADVANCED).setRegistryName(ENERGY_CABLE_ADVANCED.getRegistryName()));
        if (ITEM_PIPE != null) event.getRegistry().register(new ItemBlock(ITEM_PIPE).setRegistryName(ITEM_PIPE.getRegistryName()));
        if (ITEM_PIPE_REINFORCED != null) event.getRegistry().register(new ItemBlock(ITEM_PIPE_REINFORCED).setRegistryName(ITEM_PIPE_REINFORCED.getRegistryName()));
        if (ITEM_PIPE_ADVANCED != null) event.getRegistry().register(new ItemBlock(ITEM_PIPE_ADVANCED).setRegistryName(ITEM_PIPE_ADVANCED.getRegistryName()));
        if (FLUID_PIPE != null) event.getRegistry().register(new ItemBlock(FLUID_PIPE).setRegistryName(FLUID_PIPE.getRegistryName()));
        if (FLUID_PIPE_REINFORCED != null) event.getRegistry().register(new ItemBlock(FLUID_PIPE_REINFORCED).setRegistryName(FLUID_PIPE_REINFORCED.getRegistryName()));
        if (FLUID_PIPE_ADVANCED != null) event.getRegistry().register(new ItemBlock(FLUID_PIPE_ADVANCED).setRegistryName(FLUID_PIPE_ADVANCED.getRegistryName()));
        if (REACTOR_CASING != null) {
            ItemBlock casingItem = new ItemBlock(REACTOR_CASING);
            casingItem.setRegistryName(REACTOR_CASING.getRegistryName());
            event.getRegistry().register(casingItem);
        }
    }
}
