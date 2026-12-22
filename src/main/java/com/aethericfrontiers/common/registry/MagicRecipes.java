package com.aethericfrontiers.common.registry;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.magic.block.MagicBlocks;
import com.aethericfrontiers.common.magic.item.MagicItems;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** Crafting-table recipes for the materials and block foundations of magic progression. */
public final class MagicRecipes {
    private static boolean registered;
    private static final ResourceLocation GROUP = new ResourceLocation(AethericFrontiers.MODID, "magic");
    private MagicRecipes() {}

    public static void register() {
        if (registered) return;
        shaped("arcane_fragment", new ItemStack(MagicItems.ARCANE_FRAGMENT, 4),
                " C ", "CRC", " C ", 'C', MagicItems.ARCANE_CRYSTAL, 'R', Items.REDSTONE);
        shapeless("magic_dust", new ItemStack(MagicItems.MAGIC_DUST, 2), MagicItems.ARCANE_FRAGMENT, Items.GLOWSTONE_DUST);
        shaped("rune_shard", new ItemStack(MagicItems.RUNE_SHARD, 2), " P ", "PFP", " P ", 'P', Items.PAPER, 'F', MagicItems.ARCANE_FRAGMENT);
        shaped("enchanted_ingot", new ItemStack(MagicItems.ENCHANTED_INGOT, 2), " G ", "GFG", " G ", 'G', Items.GOLD_INGOT, 'F', MagicItems.ARCANE_FRAGMENT);
        GameRegistry.addSmelting(MagicItems.ARCANE_FRAGMENT, new ItemStack(MagicItems.ENCHANTED_INGOT), 0.5F);

        shaped("rune_table", machine(MagicBlocks.MachineKind.RUNE_TABLE), "IRI", "BFC", "III",
                'I', Items.IRON_INGOT, 'R', MagicItems.RUNE_SHARD, 'B', Items.BOOK, 'F', MagicItems.ARCANE_FRAGMENT, 'C', MagicItems.ARCANE_CRYSTAL);
        shaped("mystic_forge", machine(MagicBlocks.MachineKind.MYSTIC_FORGE), "OEO", "ICI", "OFO",
                'O', Blocks.OBSIDIAN, 'E', Items.ENDER_PEARL, 'I', MagicItems.ENCHANTED_INGOT, 'C', MagicItems.ARCANE_CRYSTAL, 'F', Blocks.FURNACE);
        shaped("mana_condenser", machine(MagicBlocks.MachineKind.MANA_CONDENSER), "GCG", "RER", "GCG",
                'G', Blocks.GLASS, 'C', MagicItems.ARCANE_CRYSTAL, 'R', Items.REDSTONE, 'E', MagicItems.ENCHANTED_INGOT);
        shaped("arcane_infuser", machine(MagicBlocks.MachineKind.ARCANE_INFUSER), "GCG", "EPE", "GCG",
                'G', Blocks.GLASS, 'C', MagicItems.ARCANE_CRYSTAL, 'E', MagicItems.ENCHANTED_INGOT, 'P', Blocks.PISTON);
        shaped("crystallizer", machine(MagicBlocks.MachineKind.CRYSTALLIZER), "ICI", "GCG", "IEI",
                'I', Items.IRON_INGOT, 'C', MagicItems.ARCANE_CRYSTAL, 'G', Blocks.GLASS, 'E', MagicItems.ENCHANTED_INGOT);
        shaped("essence_extractor", machine(MagicBlocks.MachineKind.ESSENCE_EXTRACTOR), "IFI", "GCG", "IEI",
                'I', Items.IRON_INGOT, 'F', Items.FLINT, 'G', Blocks.GLASS, 'C', MagicItems.ARCANE_CRYSTAL, 'E', MagicItems.ENCHANTED_INGOT);
        shaped("mystic_incubator", machine(MagicBlocks.MachineKind.MYSTIC_INCUBATOR), "GEG", "CEC", "GFG",
                'G', Blocks.GLASS, 'E', Items.EGG, 'C', MagicItems.ARCANE_CRYSTAL, 'F', MagicItems.ENCHANTED_INGOT);
        shaped("infusion_pedestal", new ItemStack(MagicBlocks.INFUSION_PEDESTAL), " C ", "SFS", "SSS",
                'C', MagicItems.ARCANE_CRYSTAL, 'S', Blocks.STONE_SLAB, 'F', MagicItems.ESSENCES[4]);
        shaped("arcane_portal", new ItemStack(MagicBlocks.ARCANE_PORTAL), "OOO", "OKO", "OOO",
                'O', Blocks.OBSIDIAN, 'K', MagicItems.PORTAL_KEY);

        for (MagicItems.StaffKind kind : MagicItems.StaffKind.values()) {
            int index = kind.ordinal();
            ItemStack output = new ItemStack(MagicItems.STAFFS[index]);
            if (index == 0) {
                shaped("staff_" + kind.getKey(), output, "  C", " S ", "S  ", 'C', MagicItems.ARCANE_CRYSTAL, 'S', Items.STICK);
            } else if (index == 7) {
                shaped("staff_" + kind.getKey(), output, "VHV", " E ", " S ", 'V', MagicItems.VOID_CRYSTAL, 'H', MagicItems.VOID_HEART, 'E', MagicItems.ENCHANTED_INGOT, 'S', Items.STICK);
            } else {
                int element = kind.getAffinity() < 0 ? 4 : kind.getAffinity();
                ItemStack core = index == 1 ? new ItemStack(MagicItems.ARCANE_CRYSTAL) : new ItemStack(MagicItems.ELEMENTAL_GEMS[element]);
                shaped("staff_" + kind.getKey(), output, "  C", " E ", "S  ", 'C', core, 'E', MagicItems.ENCHANTED_INGOT, 'S', Items.STICK);
            }
        }

        for (MagicItems.ArmorSet set : MagicItems.ArmorSet.values()) {
            ItemStack material = armorMaterial(set);
            shaped("armor_" + set.getKey() + "_helmet", new ItemStack(MagicItems.armor(set, 0)), "MMM", "M M", 'M', material);
            shaped("armor_" + set.getKey() + "_chestplate", new ItemStack(MagicItems.armor(set, 1)), "M M", "MMM", "MMM", 'M', material);
            shaped("armor_" + set.getKey() + "_leggings", new ItemStack(MagicItems.armor(set, 2)), "MMM", "M M", "M M", 'M', material);
            shaped("armor_" + set.getKey() + "_boots", new ItemStack(MagicItems.armor(set, 3)), "M M", "M M", 'M', material);
        }
        shaped("teleport_boots", new ItemStack(MagicItems.TELEPORT_BOOTS), "E E", "C C", 'E', Items.ENDER_PEARL, 'C', MagicItems.ARCANE_CRYSTAL);
        shaped("ring_of_flames", new ItemStack(MagicItems.ACCESSORIES[0]), " G ", "GFG", " G ", 'G', Items.GOLD_INGOT, 'F', MagicItems.ESSENCES[0]);
        shaped("amulet_of_vitality", new ItemStack(MagicItems.ACCESSORIES[1]), " G ", "GCG", " G ", 'G', Items.GOLD_INGOT, 'C', MagicItems.ARCANE_CRYSTAL);
        shaped("arcane_necklace", new ItemStack(MagicItems.ACCESSORIES[2]), "S S", " F ", "S S", 'S', Items.STRING, 'F', MagicItems.ARCANE_FRAGMENT);
        shaped("talisman_of_warding", new ItemStack(MagicItems.ACCESSORIES[3]), " V ", "VIV", " V ", 'V', MagicItems.VOID_CRYSTAL, 'I', Items.IRON_INGOT);
        shaped("relic_of_echoes", new ItemStack(MagicItems.ACCESSORIES[4]), "EHE", "HNH", "EHE", 'E', MagicItems.ESSENCES[5], 'H', MagicItems.VOID_HEART, 'N', Items.NETHER_STAR);

        shaped("grimoire_tier_1", new ItemStack(MagicItems.GRIMOIRES[0]), " P ", "BDB", " C ", 'P', Items.PAPER, 'B', Items.BOOK, 'D', MagicItems.MAGIC_DUST, 'C', MagicItems.ARCANE_CRYSTAL);
        for (int tier = 2; tier <= 5; tier++) {
            ItemStack catalyst = new ItemStack(MagicItems.ELEMENTAL_GEMS[(tier - 2) % MagicItems.ELEMENTAL_GEMS.length]);
            if (tier == 5) catalyst = new ItemStack(MagicItems.VOID_HEART);
            shaped("grimoire_tier_" + tier, new ItemStack(MagicItems.GRIMOIRES[tier - 1]), " C ", "BGB", " C ",
                    'C', catalyst, 'B', Items.BOOK, 'G', MagicItems.GRIMOIRES[tier - 2]);
        }
        registered = true;
    }

    private static ItemStack machine(MagicBlocks.MachineKind kind) {
        return new ItemStack(MagicBlocks.MAGIC_MACHINE, 1, kind.ordinal());
    }
    private static ItemStack armorMaterial(MagicItems.ArmorSet set) {
        switch (set) {
            case ARCANE: return new ItemStack(MagicItems.ARCANE_CRYSTAL);
            case ELEMENTAL: return new ItemStack(MagicItems.ELEMENTAL_GEMS[0]);
            case SHADOW: return new ItemStack(MagicItems.VOID_CRYSTAL);
            case LIGHT: return new ItemStack(MagicItems.ELEMENTAL_GEMS[4]);
            case SUPREME: return new ItemStack(MagicItems.VOID_HEART);
            case AETHERITE: return new ItemStack(ModItems.AETHERITE_INGOT);
            default: return new ItemStack(MagicItems.ARCANE_CRYSTAL);
        }
    }
    private static void shaped(String name, ItemStack output, Object... recipe) {
        GameRegistry.addShapedRecipe(new ResourceLocation(AethericFrontiers.MODID, name), GROUP, output, recipe);
    }
    private static Ingredient ingredient(Object value) {
        if (value instanceof Ingredient) return (Ingredient) value;
        if (value instanceof Item) return Ingredient.fromItem((Item) value);
        if (value instanceof Block) return Ingredient.fromStacks(new ItemStack((Block) value));
        if (value instanceof ItemStack) return Ingredient.fromStacks((ItemStack) value);
        throw new IllegalArgumentException("Unsupported shapeless ingredient: " + value);
    }
    private static void shapeless(String name, ItemStack output, Object... recipe) {
        Ingredient[] ingredients = new Ingredient[recipe.length];
        for (int i = 0; i < recipe.length; i++) ingredients[i] = ingredient(recipe[i]);
        GameRegistry.addShapelessRecipe(new ResourceLocation(AethericFrontiers.MODID, name), GROUP, output, ingredients);
    }
}
