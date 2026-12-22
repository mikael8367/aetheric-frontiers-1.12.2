package com.aethericfrontiers.common.registry;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.tile.TileEntityArcaneAltar;
import com.aethericfrontiers.common.tile.TileEntityConfluxCore;
import com.aethericfrontiers.common.tile.TileEntityIndustrialCrusher;
import com.aethericfrontiers.common.tile.TileEntityIndustrialMachine;
import com.aethericfrontiers.common.tile.TileEntityEnergyBattery;
import com.aethericfrontiers.common.tile.TileEntityAethericFluidTank;
import com.aethericfrontiers.common.registry.ItemBlockAethericOre;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod.EventBusSubscriber(modid = AethericFrontiers.MODID)
public final class ModRegistry {
    private ModRegistry() { }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<net.minecraft.block.Block> event) {
        event.getRegistry().registerAll(ModBlocks.CONFLUX_CORE, ModBlocks.INDUSTRIAL_CRUSHER,
                ModBlocks.ARCANE_ALTAR, ModBlocks.INDUSTRIAL_MACHINE, ModBlocks.AETHERIC_ORE,
                ModBlocks.ENERGY_BATTERY, ModBlocks.FLUID_TANK, ModBlocks.ORE_GRINDER,
                ModBlocks.ARCANE_FUSION_FURNACE);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<net.minecraft.item.Item> event) {
        event.getRegistry().registerAll(ModItems.AETHERIC_CRYSTAL, ModItems.IRON_DUST,
                ModItems.GOLD_DUST, ModItems.AETHERIUM_INGOT, ModItems.STEEL_INGOT,
                ModItems.AETHERITE_INGOT,
                ModItems.COPPER_DUST, ModItems.TIN_DUST, ModItems.OSMIUM_DUST,
                ModItems.URANIUM_DUST, ModItems.SILVER_DUST, ModItems.LEAD_DUST,
                ModItems.COPPER_INGOT, ModItems.TIN_INGOT, ModItems.OSMIUM_INGOT,
                ModItems.URANIUM_INGOT, ModItems.SILVER_INGOT, ModItems.LEAD_INGOT,
                ModItems.NICKEL_DUST, ModItems.LITHIUM_DUST, ModItems.PLATINUM_DUST,
                ModItems.NICKEL_INGOT, ModItems.LITHIUM_INGOT, ModItems.PLATINUM_INGOT);
        event.getRegistry().register(new ItemBlock(ModBlocks.CONFLUX_CORE)
                .setRegistryName(ModBlocks.CONFLUX_CORE.getRegistryName()).setCreativeTab(ModItems.MACHINES_TAB));
        event.getRegistry().register(new ItemBlock(ModBlocks.INDUSTRIAL_CRUSHER)
                .setRegistryName(ModBlocks.INDUSTRIAL_CRUSHER.getRegistryName()).setCreativeTab(ModItems.MACHINES_TAB));
        event.getRegistry().register(new ItemBlock(ModBlocks.ARCANE_ALTAR)
                .setRegistryName(ModBlocks.ARCANE_ALTAR.getRegistryName()).setCreativeTab(ModItems.MAGIC_TAB));
        event.getRegistry().register(new ItemBlockIndustrialMachine(ModBlocks.INDUSTRIAL_MACHINE));
        event.getRegistry().register(new ItemBlock(ModBlocks.ORE_GRINDER)
                .setRegistryName(ModBlocks.ORE_GRINDER.getRegistryName()).setCreativeTab(ModItems.MACHINES_TAB));
        event.getRegistry().register(new ItemBlock(ModBlocks.ARCANE_FUSION_FURNACE)
                .setRegistryName(ModBlocks.ARCANE_FUSION_FURNACE.getRegistryName()).setCreativeTab(ModItems.MACHINES_TAB));
        event.getRegistry().register(new ItemBlockStorage(ModBlocks.ENERGY_BATTERY));
        event.getRegistry().register(new ItemBlockStorage(ModBlocks.FLUID_TANK));
        event.getRegistry().register(new ItemBlockAethericOre(ModBlocks.AETHERIC_ORE)
                .setRegistryName(ModBlocks.AETHERIC_ORE.getRegistryName())
                .setCreativeTab(ModItems.MATERIALS_TAB));
    }

    public static void registerTileEntities() {
        GameRegistry.registerTileEntity(TileEntityConfluxCore.class,
                new ResourceLocation(AethericFrontiers.MODID, "conflux_core"));
        GameRegistry.registerTileEntity(TileEntityIndustrialCrusher.class,
                new ResourceLocation(AethericFrontiers.MODID, "industrial_crusher"));
        GameRegistry.registerTileEntity(TileEntityArcaneAltar.class,
                new ResourceLocation(AethericFrontiers.MODID, "arcane_altar"));
        GameRegistry.registerTileEntity(TileEntityEnergyBattery.class,
                new ResourceLocation(AethericFrontiers.MODID, "energy_battery"));
        GameRegistry.registerTileEntity(TileEntityAethericFluidTank.class,
                new ResourceLocation(AethericFrontiers.MODID, "fluid_tank"));
        GameRegistry.registerTileEntity(TileEntityIndustrialMachine.class,
                new ResourceLocation(AethericFrontiers.MODID, "industrial_machine"));
    }
}
