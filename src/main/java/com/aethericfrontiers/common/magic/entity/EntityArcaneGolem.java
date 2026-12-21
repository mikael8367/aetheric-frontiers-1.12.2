package com.aethericfrontiers.common.magic.entity;

import com.aethericfrontiers.common.magic.item.MagicItems;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityArcaneGolem extends EntityMagicHostile {
    public EntityArcaneGolem(World world) { super(world); setSize(1.35F, 2.7F); }
    @Override protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(110.0D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(13.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.20D);
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(0.85D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(30.0D);
    }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) {
        entityDropItem(new ItemStack(MagicItems.ENCHANTED_INGOT, 1 + rand.nextInt(2)), 0.0F);
        entityDropItem(new ItemStack(MagicItems.RUNE_SHARD, 1 + rand.nextInt(2 + looting)), 0.0F);
    }
}
