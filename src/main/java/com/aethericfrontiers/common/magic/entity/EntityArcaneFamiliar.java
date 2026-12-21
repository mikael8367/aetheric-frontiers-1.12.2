package com.aethericfrontiers.common.magic.entity;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAISit;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;

public class EntityArcaneFamiliar extends EntityTameable {
    public EntityArcaneFamiliar(World world) { super(world); setSize(0.7F, 1.1F); }
    @Override protected void initEntityAI() {
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAISit(this));
        tasks.addTask(2, new EntityAIFollowOwner(this, 1.1D, 8.0F, 2.0F));
        tasks.addTask(3, new EntityAIAttackMelee(this, 1.15D, true));
        tasks.addTask(4, new EntityAIWander(this, 0.85D));
        tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityMob>(this, EntityMob.class, 10, true, false, null));
    }
    @Override protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(5.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.32D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(24.0D);
    }
    @Override public EntityAgeable createChild(EntityAgeable other) {
        EntityArcaneFamiliar child = new EntityArcaneFamiliar(world);
        if (isTamed() && other instanceof EntityArcaneFamiliar && ((EntityArcaneFamiliar) other).isTamed()
                && getOwnerId() != null && getOwnerId().equals(((EntityArcaneFamiliar) other).getOwnerId())) {
            child.setOwnerId(getOwnerId());
            child.setTamed(true);
        }
        return child;
    }
    @Override public boolean canBeLeashedTo(EntityPlayer player) { return !isTamed() && super.canBeLeashedTo(player); }
}
