package com.aethericfrontiers.common.magic.entity;

import com.aethericfrontiers.common.magic.item.MagicItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class EntityRuneGuardian extends EntityMagicHostile {
    public EntityRuneGuardian(World world) { super(world); setSize(0.85F, 2.0F); }
    @Override protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(48.0D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(8.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.28D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0D);
    }
    @Override protected void applyMagicAttack(EntityLivingBase target) {
        target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 100, 0));
    }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) {
        entityDropItem(new ItemStack(MagicItems.RUNE_SHARD, 1 + rand.nextInt(2 + looting)), 0.0F);
    }
}
