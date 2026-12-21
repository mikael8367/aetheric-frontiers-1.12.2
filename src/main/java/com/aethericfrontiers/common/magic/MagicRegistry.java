package com.aethericfrontiers.common.magic;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.magic.block.MagicBlocks;
import com.aethericfrontiers.common.magic.item.MagicItems;
import com.aethericfrontiers.common.magic.tile.TileEntityInfusionPedestal;
import com.aethericfrontiers.common.magic.tile.TileEntityMagicMachine;
import com.aethericfrontiers.common.registry.ModItems;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod.EventBusSubscriber(modid = AethericFrontiers.MODID)
public final class MagicRegistry {
    private MagicRegistry() {}

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(MagicBlocks.MAGIC_ORE, MagicBlocks.MAGIC_MACHINE,
                MagicBlocks.INFUSION_PEDESTAL, MagicBlocks.ARCANE_PORTAL);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(MagicItems.all().toArray(new Item[0]));
        event.getRegistry().register(new MetadataItemBlock(MagicBlocks.MAGIC_ORE, false)
                .setRegistryName(MagicBlocks.MAGIC_ORE.getRegistryName()).setCreativeTab(ModItems.MAGIC_TAB));
        event.getRegistry().register(new MetadataItemBlock(MagicBlocks.MAGIC_MACHINE, true)
                .setRegistryName(MagicBlocks.MAGIC_MACHINE.getRegistryName()).setCreativeTab(ModItems.MAGIC_TAB));
        event.getRegistry().register(new ItemBlock(MagicBlocks.INFUSION_PEDESTAL)
                .setRegistryName(MagicBlocks.INFUSION_PEDESTAL.getRegistryName()).setCreativeTab(ModItems.MAGIC_TAB));
        event.getRegistry().register(new ItemBlock(MagicBlocks.ARCANE_PORTAL)
                .setRegistryName(MagicBlocks.ARCANE_PORTAL.getRegistryName()).setCreativeTab(ModItems.MAGIC_TAB));
    }

    public static void registerTileEntities() {
        GameRegistry.registerTileEntity(TileEntityMagicMachine.class, new ResourceLocation(AethericFrontiers.MODID, "magic_machine"));
        GameRegistry.registerTileEntity(TileEntityInfusionPedestal.class, new ResourceLocation(AethericFrontiers.MODID, "infusion_pedestal"));
    }

    public static final class MetadataItemBlock extends ItemBlock {
        private final boolean machine;
        public MetadataItemBlock(Block block, boolean machine) { super(block); this.machine = machine; setHasSubtypes(true); }
        @Override public int getMetadata(int damage) { return damage; }
        @Override public String getUnlocalizedName(ItemStack stack) {
            if (machine) return super.getUnlocalizedName() + "." + MagicBlocks.MachineKind.byMeta(stack.getMetadata()).getName();
            return super.getUnlocalizedName() + "." + MagicBlocks.OreKind.byMeta(stack.getMetadata()).getName();
        }
        @Override public void getSubItems(net.minecraft.creativetab.CreativeTabs tab, net.minecraft.util.NonNullList<ItemStack> items) {
            if (!isInCreativeTab(tab)) return;
            int count = machine ? MagicBlocks.MachineKind.values().length : MagicBlocks.OreKind.values().length;
            for (int meta = 0; meta < count; meta++) items.add(new ItemStack(this, 1, meta));
        }
    }
}
