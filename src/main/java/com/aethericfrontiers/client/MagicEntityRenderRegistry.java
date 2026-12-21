package com.aethericfrontiers.client;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.magic.entity.EntityMagicProjectile;
import com.aethericfrontiers.common.magic.entity.EntityArcaneElemental;
import com.aethericfrontiers.common.magic.entity.EntityArcaneFamiliar;
import com.aethericfrontiers.common.magic.entity.EntityArcaneGolem;
import com.aethericfrontiers.common.magic.entity.EntityRuneGuardian;
import com.aethericfrontiers.common.magic.entity.EntityShadowWraith;
import com.aethericfrontiers.common.magic.entity.EntityVoidCreature;
import com.aethericfrontiers.common.magic.entity.EntityVoidOverlord;
import com.aethericfrontiers.common.magic.item.MagicItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public final class MagicEntityRenderRegistry {
    private MagicEntityRenderRegistry() {}
    public static void register() {
        register(EntityArcaneElemental.class, "textures/entity/arcane_elemental.png");
        register(EntityArcaneGolem.class, "textures/entity/arcane_golem.png");
        register(EntityRuneGuardian.class, "textures/entity/rune_guardian.png");
        register(EntityShadowWraith.class, "textures/entity/shadow_wraith.png");
        register(EntityVoidCreature.class, "textures/entity/void_creature.png");
        register(EntityVoidOverlord.class, "textures/entity/void_overlord.png");
        register(EntityArcaneFamiliar.class, "textures/entity/arcane_familiar.png");
        RenderingRegistry.registerEntityRenderingHandler(EntityMagicProjectile.class,
                manager -> new RenderSnowball<EntityMagicProjectile>(manager, MagicItems.MANA_CRYSTAL, Minecraft.getMinecraft().getRenderItem()));
    }
    private static <T extends EntityLiving> void register(Class<T> entity, String path) {
        final ResourceLocation texture = new ResourceLocation(AethericFrontiers.MODID, path);
        RenderingRegistry.registerEntityRenderingHandler(entity, manager -> new MagicRender<T>(manager, texture));
    }
    private static final class MagicRender<T extends EntityLiving> extends RenderBiped<T> {
        private final ResourceLocation texture;
        MagicRender(RenderManager manager, ResourceLocation texture) { super(manager, new ModelBiped(), 0.5F); this.texture = texture; }
        @Override protected ResourceLocation getEntityTexture(T entity) { return texture; }
    }
}
