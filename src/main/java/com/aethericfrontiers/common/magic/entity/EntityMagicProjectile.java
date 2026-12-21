package com.aethericfrontiers.common.magic.entity;

import com.aethericfrontiers.common.magic.MagicSpellSystem;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

public class EntityMagicProjectile extends EntityThrowable implements IEntityAdditionalSpawnData {
    private int spellId = MagicSpellSystem.SpellType.ARCANE_BOLT.getId();
    private int power = 1;

    public EntityMagicProjectile(World world) { super(world); }
    public EntityMagicProjectile(World world, EntityLivingBase thrower, int spellId, int power) {
        super(world, thrower);
        this.spellId = spellId;
        this.power = Math.max(1, power);
        setSize(0.25F, 0.25F);
    }

    @Override protected void onImpact(RayTraceResult hit) {
        if (world.isRemote) return;
        if (hit.entityHit instanceof EntityLivingBase && hit.entityHit != getThrower()) {
            EntityLivingBase target = (EntityLivingBase) hit.entityHit;
            float damage = spellId == MagicSpellSystem.SpellType.FIREBALL.getId() ? 5.0F + power * 1.8F
                    : spellId == MagicSpellSystem.SpellType.ICE_SPEAR.getId() ? 4.0F + power * 1.5F
                    : 3.5F + power * 1.4F;
            target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, getThrower()), damage);
            if (spellId == MagicSpellSystem.SpellType.FIREBALL.getId()) target.setFire(3 + power);
            if (spellId == MagicSpellSystem.SpellType.ICE_SPEAR.getId()) target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 100 + power * 20, 1));
        } else if (hit.typeOfHit == RayTraceResult.Type.BLOCK && spellId == MagicSpellSystem.SpellType.FIREBALL.getId()) {
            BlockPos fire = hit.getBlockPos().offset(hit.sideHit);
            if (world.isAirBlock(fire) && Blocks.FIRE.canPlaceBlockAt(world, fire)) world.setBlockState(fire, Blocks.FIRE.getDefaultState());
        }
        if (world instanceof WorldServer) ((WorldServer) world).spawnParticle(EnumParticleTypes.SPELL_WITCH,
                false, posX, posY, posZ, 12, 0.3D, 0.3D, 0.3D, 0.02D);
        setDead();
    }

    @Override public void writeSpawnData(ByteBuf buffer) { buffer.writeInt(spellId); buffer.writeInt(power); }
    @Override public void readSpawnData(ByteBuf buffer) { spellId = buffer.readInt(); power = Math.max(1, buffer.readInt()); }
}
