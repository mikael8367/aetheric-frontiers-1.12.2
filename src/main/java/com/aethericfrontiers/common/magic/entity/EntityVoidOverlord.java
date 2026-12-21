package com.aethericfrontiers.common.magic.entity;

import com.aethericfrontiers.common.magic.MagicSpellSystem;
import com.aethericfrontiers.common.magic.item.MagicItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityVoidOverlord extends EntityMagicHostile {
    public EntityVoidOverlord(World world) { super(world); setSize(1.15F, 2.8F); experienceValue = 80; }
    @Override protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(260.0D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(15.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25D);
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(0.75D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48.0D);
    }
    @Override public void onLivingUpdate() {
        super.onLivingUpdate();
        if (world.isRemote || ticksExisted % 80 != 0) return;
        EntityLivingBase target = getAttackTarget();
        if (target != null && getDistanceSq(target) < 24.0D * 24.0D) {
            EntityMagicProjectile shot = new EntityMagicProjectile(world, this,
                    MagicSpellSystem.SpellType.ARCANE_BOLT.getId(), 5);
            shot.shoot(this, rotationPitch, rotationYaw, 0.0F, 1.3F, 0.25F);
            world.spawnEntity(shot);
        }
    }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) {
        entityDropItem(new ItemStack(MagicItems.VOID_HEART, 1), 0.0F);
        entityDropItem(new ItemStack(MagicItems.VOID_CRYSTAL, 4 + rand.nextInt(4)), 0.0F);
        entityDropItem(new ItemStack(MagicItems.ESSENCES[5], 3 + rand.nextInt(4)), 0.0F);
        entityDropItem(new ItemStack(MagicItems.PORTAL_KEY, 1), 0.0F);
        entityDropItem(new ItemStack(MagicItems.ENCHANTED_INGOT, 2 + rand.nextInt(3)), 0.0F);
    }
}
