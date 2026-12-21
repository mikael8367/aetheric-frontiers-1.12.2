package com.aethericfrontiers.common.magic.entity;

import com.aethericfrontiers.common.magic.item.MagicItems;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityArcaneElemental extends EntityMagicHostile {
    public EntityArcaneElemental(World world) { super(world); setSize(0.8F, 1.8F); }
    @Override protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(28.0D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(6.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.29D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(28.0D);
    }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) {
        entityDropItem(new ItemStack(MagicItems.ARCANE_CRYSTAL, 1 + rand.nextInt(2 + looting)), 0.0F);
        if (rand.nextInt(3) == 0) entityDropItem(new ItemStack(MagicItems.ESSENCES[0]), 0.0F);
    }
}
