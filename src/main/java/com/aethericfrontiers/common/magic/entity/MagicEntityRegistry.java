package com.aethericfrontiers.common.magic.entity;

import com.aethericfrontiers.AethericFrontiers;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityRegistry;

public final class MagicEntityRegistry {
    private static int nextId = 40;
    private static boolean registered;
    private MagicEntityRegistry() {}

    public static void register() {
        if (registered) return;
        register("arcane_elemental", EntityArcaneElemental.class, 80, 3, true);
        register("arcane_golem", EntityArcaneGolem.class, 80, 3, true);
        register("rune_guardian", EntityRuneGuardian.class, 80, 3, true);
        register("shadow_wraith", EntityShadowWraith.class, 80, 3, true);
        register("void_creature", EntityVoidCreature.class, 80, 3, true);
        register("void_overlord", EntityVoidOverlord.class, 96, 2, true);
        register("arcane_familiar", EntityArcaneFamiliar.class, 64, 3, true);
        register("magic_projectile", EntityMagicProjectile.class, 64, 2, true);
        registered = true;
    }

    private static void register(String name, Class<? extends Entity> type, int range, int updateFrequency, boolean velocity) {
        EntityRegistry.registerModEntity(new ResourceLocation(AethericFrontiers.MODID, name), type, name,
                nextId++, AethericFrontiers.INSTANCE, range, updateFrequency, velocity);
    }
}
