package com.aethericfrontiers.common.magic.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public abstract class EntityMagicHostile extends EntityZombie {
    protected EntityMagicHostile(World world) {
        super(world);
        isImmuneToFire = true;
        setChild(false);
    }

    @Override public boolean isPotionApplicable(PotionEffect effect) {
        return effect.getPotion() != MobEffects.POISON && super.isPotionApplicable(effect);
    }

    @Override public boolean attackEntityAsMob(net.minecraft.entity.Entity target) {
        boolean hit = super.attackEntityAsMob(target);
        if (hit && target instanceof EntityLivingBase) applyMagicAttack((EntityLivingBase) target);
        return hit;
    }

    protected void applyMagicAttack(EntityLivingBase target) {}
}
