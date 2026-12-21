package com.aethericfrontiers.common.magic.entity;

import com.aethericfrontiers.common.magic.item.MagicItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class EntityShadowWraith extends EntityMagicHostile {
    public EntityShadowWraith(World world) { super(world); setSize(0.65F, 1.9F); }
    @Override protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(34.0D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(7.5D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.36D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(34.0D);
    }
    @Override protected void applyMagicAttack(EntityLivingBase target) {
        target.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 60, 0));
    }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) {
        entityDropItem(new ItemStack(MagicItems.ESSENCES[5], 1 + rand.nextInt(2 + looting)), 0.0F);
        if (rand.nextInt(4) == 0) entityDropItem(new ItemStack(MagicItems.ARCANE_FRAGMENT), 0.0F);
    }
}
