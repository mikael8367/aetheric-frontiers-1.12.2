package com.aethericfrontiers.client;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.block.IndustrialMachineType;
import com.aethericfrontiers.common.block.OreType;
import com.aethericfrontiers.common.magic.MagicSpellSystem;
import com.aethericfrontiers.common.magic.block.MagicBlocks;
import com.aethericfrontiers.common.magic.item.MagicItems;
import com.aethericfrontiers.common.registry.ModBlocks;
import com.aethericfrontiers.common.registry.ModItems;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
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
        ClientModelRegistry.registerModels();
        register(ModItems.AETHERIC_CRYSTAL);
        register(ModItems.IRON_DUST);
        register(ModItems.GOLD_DUST);
        register(ModItems.AETHERIUM_INGOT);
        register(ModItems.STEEL_INGOT);
        register(ModItems.AETHERITE_INGOT);
        register(ModItems.COPPER_DUST);
        register(ModItems.TIN_DUST);
        register(ModItems.OSMIUM_DUST);
        register(ModItems.URANIUM_DUST);
        register(ModItems.SILVER_DUST);
        register(ModItems.LEAD_DUST);
        register(ModItems.COPPER_INGOT);
        register(ModItems.TIN_INGOT);
        register(ModItems.OSMIUM_INGOT);
        register(ModItems.URANIUM_INGOT);
        register(ModItems.SILVER_INGOT);
        register(ModItems.LEAD_INGOT);
        register(ModItems.NICKEL_DUST);
        register(ModItems.LITHIUM_DUST);
        register(ModItems.PLATINUM_DUST);
        register(ModItems.NICKEL_INGOT);
        register(ModItems.LITHIUM_INGOT);
        register(ModItems.PLATINUM_INGOT);
        registerBlock(ModBlocks.CONFLUX_CORE);
        registerBlock(ModBlocks.INDUSTRIAL_CRUSHER);
        registerBlock(ModBlocks.ARCANE_ALTAR);
        registerBlock(ModBlocks.ORE_GRINDER);
        registerBlock(ModBlocks.ARCANE_FUSION_FURNACE);

        Item oreItem = Item.getItemFromBlock(ModBlocks.AETHERIC_ORE);
        for (OreType type : OreType.values()) {
            ModelLoader.setCustomModelResourceLocation(oreItem, type.getMetadata(),
                    new ModelResourceLocation(AethericFrontiers.MODID + ":"
                            + type.getName() + "_ore", "inventory"));
        }

        Item industrialMachines = Item.getItemFromBlock(ModBlocks.INDUSTRIAL_MACHINE);
        for (IndustrialMachineType type : IndustrialMachineType.metadataVariants()) {
            ModelLoader.setCustomModelResourceLocation(industrialMachines, type.getMetadata(),
                    new ModelResourceLocation(AethericFrontiers.MODID + ":" + type.getName(), "inventory"));
        }

        for (Item item : MagicItems.all()) {
            if (item == MagicItems.RUNES) {
                for (MagicSpellSystem.SpellType spell : MagicSpellSystem.SpellType.values()) {
                    ModelLoader.setCustomModelResourceLocation(item, spell.getId(),
                            new ModelResourceLocation(AethericFrontiers.MODID + ":magic_rune_"
                                    + spell.getKey(), "inventory"));
                }
            } else {
                register(item);
            }
        }
        registerVariants(MagicBlocks.MAGIC_ORE, MagicBlocks.OreKind.values().length, true);
        registerVariants(MagicBlocks.MAGIC_MACHINE, MagicBlocks.MachineKind.values().length, false);
        registerBlock(MagicBlocks.INFUSION_PEDESTAL);
        registerBlock(MagicBlocks.ARCANE_PORTAL);
    }

    private static void register(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }

    private static void registerBlock(Block block) {
        Item item = Item.getItemFromBlock(block);
        if (item instanceof ItemBlock) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                    new ModelResourceLocation(block.getRegistryName(), "inventory"));
        }
    }

    private static void registerVariants(Block block, int count, boolean ore) {
        Item item = Item.getItemFromBlock(block);
        if (!(item instanceof ItemBlock)) return;
        for (int meta = 0; meta < count; meta++) {
            String variant = ore ? "type=" + MagicBlocks.OreKind.byMeta(meta).getName()
                    : "type=" + MagicBlocks.MachineKind.byMeta(meta).getName();
            ModelLoader.setCustomModelResourceLocation(item, meta,
                    new ModelResourceLocation(block.getRegistryName(), variant));
        }
    }
}
