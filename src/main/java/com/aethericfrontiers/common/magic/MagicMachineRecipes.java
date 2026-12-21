package com.aethericfrontiers.common.magic;

import com.aethericfrontiers.common.magic.block.MagicBlocks;
import com.aethericfrontiers.common.magic.item.MagicItems;
import com.aethericfrontiers.common.registry.ModItems;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MagicMachineRecipes {
    private static final List<Recipe> RECIPES = new ArrayList<Recipe>();
    private static boolean registered;
    private MagicMachineRecipes() {}

    public static void registerDefaults() {
        if (registered) return;
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.ARCANE_FRAGMENT), new ItemStack(MagicItems.MAGIC_DUST), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.ARCANE_BOLT.getId()), 8, 80);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.RUNE_SHARD), new ItemStack(MagicItems.ESSENCES[4]), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.LIGHT.getId()), 12, 100);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.ESSENCES[0]), new ItemStack(MagicItems.MAGIC_DUST), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.FIREBALL.getId()), 10, 90);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.ESSENCES[1]), new ItemStack(MagicItems.MAGIC_DUST), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.ICE_SPEAR.getId()), 10, 90);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.ESSENCES[3]), new ItemStack(MagicItems.MAGIC_DUST), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.LIGHTNING.getId()), 12, 100);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.ESSENCES[2]), new ItemStack(MagicItems.ARCANE_FRAGMENT), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.SHIELD.getId()), 10, 100);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.ESSENCES[5]), new ItemStack(MagicItems.ARCANE_CRYSTAL), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.TELEPORT.getId()), 18, 150);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.ESSENCES[4]), new ItemStack(MagicItems.ARCANE_FRAGMENT), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.HEAL.getId()), 12, 110);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.ESSENCES[4]), new ItemStack(MagicItems.MAGIC_DUST), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.NIGHT_VISION.getId()), 12, 100);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.VOID_CRYSTAL), new ItemStack(MagicItems.ARCANE_FRAGMENT), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.ARCANE_EXPLOSION.getId()), 24, 180);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.VOID_HEART), new ItemStack(MagicItems.ESSENCES[2]), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.SUMMON.getId()), 24, 180);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.ESSENCES[1]), new ItemStack(MagicItems.ARCANE_CRYSTAL), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.WATER_MANIPULATION.getId()), 14, 120);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.ESSENCES[2]), new ItemStack(MagicItems.MAGIC_DUST), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.PLANT_GROWTH.getId()), 9, 90);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.ESSENCES[4]), new ItemStack(MagicItems.VOID_CRYSTAL), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.PROTECTION.getId()), 18, 150);
        add(MagicBlocks.MachineKind.RUNE_TABLE, new ItemStack(MagicItems.ESSENCES[5]), new ItemStack(MagicItems.MAGIC_DUST), new ItemStack(MagicItems.RUNES, 1, MagicSpellSystem.SpellType.DARKNESS.getId()), 18, 150);
        add(MagicBlocks.MachineKind.MYSTIC_FORGE, new ItemStack(MagicItems.ENCHANTED_INGOT), new ItemStack(MagicItems.ARCANE_CRYSTAL), new ItemStack(MagicItems.STAFFS[0]), 10, 120);
        add(MagicBlocks.MachineKind.MYSTIC_FORGE, new ItemStack(MagicItems.ARCANE_CRYSTAL), new ItemStack(ModItems.AETHERIC_CRYSTAL), new ItemStack(MagicItems.STAFFS[1]), 12, 130);
        add(MagicBlocks.MachineKind.MYSTIC_FORGE, new ItemStack(MagicItems.ENCHANTED_INGOT), new ItemStack(MagicItems.ELEMENTAL_GEMS[0]), new ItemStack(MagicItems.STAFFS[2]), 12, 130);
        add(MagicBlocks.MachineKind.MYSTIC_FORGE, new ItemStack(MagicItems.ENCHANTED_INGOT), new ItemStack(MagicItems.ELEMENTAL_GEMS[1]), new ItemStack(MagicItems.STAFFS[3]), 12, 130);
        add(MagicBlocks.MachineKind.MYSTIC_FORGE, new ItemStack(MagicItems.ENCHANTED_INGOT), new ItemStack(MagicItems.ELEMENTAL_GEMS[3]), new ItemStack(MagicItems.STAFFS[4]), 14, 150);
        add(MagicBlocks.MachineKind.MYSTIC_FORGE, new ItemStack(MagicItems.ENCHANTED_INGOT), new ItemStack(MagicItems.ELEMENTAL_GEMS[2]), new ItemStack(MagicItems.STAFFS[5]), 16, 160);
        add(MagicBlocks.MachineKind.MYSTIC_FORGE, new ItemStack(MagicItems.ENCHANTED_INGOT), new ItemStack(MagicItems.VOID_CRYSTAL), new ItemStack(MagicItems.STAFFS[6]), 18, 180);
        add(MagicBlocks.MachineKind.MYSTIC_FORGE, new ItemStack(MagicItems.VOID_HEART), new ItemStack(MagicItems.ENCHANTED_INGOT), new ItemStack(MagicItems.STAFFS[7]), 30, 240);
        add(MagicBlocks.MachineKind.MANA_CONDENSER, new ItemStack(MagicItems.ARCANE_CRYSTAL), new ItemStack(ModItems.AETHERIC_CRYSTAL), new ItemStack(MagicItems.MANA_CRYSTAL), 10, 100);
        for (int i = 0; i < 6; i++) {
            add(MagicBlocks.MachineKind.ARCANE_INFUSER, new ItemStack(MagicItems.ESSENCES[i]), new ItemStack(MagicItems.ARCANE_FRAGMENT), new ItemStack(MagicItems.ELEMENTAL_GEMS[i]), 8 + i, 100 + i * 5);
            add(MagicBlocks.MachineKind.CRYSTALLIZER, new ItemStack(MagicItems.MAGIC_DUST), new ItemStack(MagicItems.ESSENCES[i]), new ItemStack(MagicItems.ELEMENTAL_GEMS[i]), 9, 90);
        }
        add(MagicBlocks.MachineKind.CRYSTALLIZER, new ItemStack(MagicItems.ARCANE_CRYSTAL), new ItemStack(MagicItems.MAGIC_DUST), new ItemStack(MagicItems.MANA_CRYSTAL), 8, 100);
        add(MagicBlocks.MachineKind.ESSENCE_EXTRACTOR, new ItemStack(Items.BLAZE_POWDER), ItemStack.EMPTY, new ItemStack(MagicItems.ESSENCES[0]), 6, 60);
        add(MagicBlocks.MachineKind.ESSENCE_EXTRACTOR, new ItemStack(Items.PRISMARINE_CRYSTALS), ItemStack.EMPTY, new ItemStack(MagicItems.ESSENCES[1]), 6, 60);
        add(MagicBlocks.MachineKind.ESSENCE_EXTRACTOR, new ItemStack(Items.IRON_INGOT), ItemStack.EMPTY, new ItemStack(MagicItems.ESSENCES[2]), 6, 60);
        add(MagicBlocks.MachineKind.ESSENCE_EXTRACTOR, new ItemStack(Items.FEATHER), ItemStack.EMPTY, new ItemStack(MagicItems.ESSENCES[3]), 6, 60);
        add(MagicBlocks.MachineKind.ESSENCE_EXTRACTOR, new ItemStack(Items.GLOWSTONE_DUST), ItemStack.EMPTY, new ItemStack(MagicItems.ESSENCES[4]), 6, 60);
        add(MagicBlocks.MachineKind.ESSENCE_EXTRACTOR, new ItemStack(Items.ENDER_PEARL), ItemStack.EMPTY, new ItemStack(MagicItems.ESSENCES[5]), 8, 80);
        for (int i = 0; i < 6; i++) {
            add(MagicBlocks.MachineKind.MYSTIC_INCUBATOR, new ItemStack(Items.EGG), new ItemStack(MagicItems.ESSENCES[i]), new ItemStack(MagicItems.SIGILS[Math.min(i, 4)]), 12 + i * 2, 160 + i * 10);
        }
        add(MagicBlocks.MachineKind.MYSTIC_INCUBATOR, new ItemStack(MagicItems.VOID_HEART), new ItemStack(Items.NETHER_STAR), new ItemStack(MagicItems.SIGILS[5]), 40, 400);
        registered = true;
    }

    private static void add(MagicBlocks.MachineKind machine, ItemStack first, ItemStack second, ItemStack output, int arcanePerTick, int ticks) {
        RECIPES.add(new Recipe(machine, first, second, output, arcanePerTick, ticks));
    }

    public static Recipe find(MagicBlocks.MachineKind machine, ItemStack first, ItemStack second) {
        for (Recipe recipe : RECIPES) if (recipe.matches(machine, first, second)) return recipe;
        return null;
    }

    public static List<Recipe> all() { return Collections.unmodifiableList(RECIPES); }

    private static boolean same(ItemStack expected, ItemStack actual) {
        return expected.isEmpty() ? actual.isEmpty() : !actual.isEmpty()
                && expected.getItem() == actual.getItem() && expected.getMetadata() == actual.getMetadata();
    }

    public static final class Recipe {
        private final MagicBlocks.MachineKind machine;
        private final ItemStack first, second, output;
        private final int arcanePerTick, ticks;
        private Recipe(MagicBlocks.MachineKind machine, ItemStack first, ItemStack second, ItemStack output, int energy, int ticks) {
            this.machine = machine; this.first = first.copy(); this.second = second.copy(); this.output = output.copy();
            arcanePerTick = Math.max(1, energy); this.ticks = Math.max(1, ticks);
        }
        public MagicBlocks.MachineKind getMachineKind() { return machine; }
        public boolean matches(MagicBlocks.MachineKind kind, ItemStack a, ItemStack b) {
            if (kind != machine) return false;
            return (same(first, a) && same(second, b)) || (!second.isEmpty() && same(first, b) && same(second, a));
        }
        public boolean accepts(int slot, ItemStack candidate) {
            if (candidate.isEmpty() || slot < 0 || slot > 1) return false;
            return same(first, candidate) || same(second, candidate);
        }
        public ItemStack getOutput() { return output.copy(); }
        public int getArcanePerTick() { return arcanePerTick; }
        public int getTicks() { return ticks; }
    }
}
