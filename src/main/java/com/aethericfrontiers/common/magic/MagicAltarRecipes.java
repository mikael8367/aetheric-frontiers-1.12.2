package com.aethericfrontiers.common.magic;

import com.aethericfrontiers.common.magic.item.MagicItems;
import net.minecraft.item.ItemStack;

public final class MagicAltarRecipes {
    private static final Recipe PORTAL_KEY = new Recipe(new ItemStack(MagicItems.ARCANE_CRYSTAL),
            new ItemStack(MagicItems.VOID_CRYSTAL), new ItemStack(MagicItems.PORTAL_KEY), 5, 16, 220);
    private MagicAltarRecipes() {}

    public static Recipe find(ItemStack first, ItemStack second) {
        return PORTAL_KEY.matches(first, second) ? PORTAL_KEY : null;
    }

    public static boolean acceptsIngredient(ItemStack stack) {
        return PORTAL_KEY.accepts(stack);
    }

    private static boolean same(ItemStack expected, ItemStack actual) {
        return !expected.isEmpty() && !actual.isEmpty() && expected.getItem() == actual.getItem()
                && expected.getMetadata() == actual.getMetadata();
    }

    public static final class Recipe {
        private final ItemStack first, second, output;
        private final int essenceIndex, arcanePerTick, ticks;
        private Recipe(ItemStack first, ItemStack second, ItemStack output, int essenceIndex, int arcanePerTick, int ticks) {
            this.first = first.copy(); this.second = second.copy(); this.output = output.copy();
            this.essenceIndex = essenceIndex; this.arcanePerTick = Math.max(1, arcanePerTick); this.ticks = Math.max(1, ticks);
        }
        public boolean matches(ItemStack a, ItemStack b) { return (same(first, a) && same(second, b)) || (same(first, b) && same(second, a)); }
        public boolean accepts(ItemStack stack) { return same(first, stack) || same(second, stack); }
        public int getEssenceIndex() { return essenceIndex; }
        public int getArcanePerTick() { return arcanePerTick; }
        public int getTicks() { return ticks; }
        public ItemStack getOutput() { return output.copy(); }
    }
}
