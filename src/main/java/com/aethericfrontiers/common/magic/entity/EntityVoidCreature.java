package com.aethericfrontiers.common.magic.entity;

import com.aethericfrontiers.common.magic.item.MagicItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class EntityVoidCreature extends EntityMagicHostile {
    public EntityVoidCreature(World world) { super(world); setSize(0.9F, 2.1F); }
    @Override protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(42.0D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(9.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.31D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(36.0D);
    }
    @Override protected void applyMagicAttack(EntityLivingBase target) {
        target.addPotionEffect(new PotionEffect(MobEffects.WITHER, 80, 0));
    }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) {
        entityDropItem(new ItemStack(MagicItems.VOID_CRYSTAL, 1 + rand.nextInt(2 + looting)), 0.0F);
        if (rand.nextInt(3) == 0) entityDropItem(new ItemStack(MagicItems.ESSENCES[5]), 0.0F);
    }
}
