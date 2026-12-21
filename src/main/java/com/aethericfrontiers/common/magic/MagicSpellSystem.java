package com.aethericfrontiers.common.magic;

import com.aethericfrontiers.common.magic.item.MagicItems;
import com.aethericfrontiers.common.magic.entity.EntityArcaneElemental;
import com.aethericfrontiers.common.magic.entity.EntityArcaneFamiliar;
import com.aethericfrontiers.common.magic.entity.EntityMagicProjectile;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.effect.EntityLightningBolt;

import java.util.ArrayList;
import java.util.List;

public final class MagicSpellSystem {
    public enum SpellType {
        FIREBALL(0, 10, 2), ICE_SPEAR(1, 12, 2), LIGHTNING(2, 18, 2), ARCANE_BOLT(3, 8, 1),
        SHIELD(4, 15, 1), TELEPORT(5, 20, 3), HEAL(6, 12, 2), NIGHT_VISION(7, 10, 2),
        ARCANE_EXPLOSION(8, 30, 3), SUMMON(9, 25, 3), WATER_MANIPULATION(10, 14, 2),
        PLANT_GROWTH(11, 8, 1), PROTECTION(12, 20, 3), LIGHT(13, 6, 1), DARKNESS(14, 18, 4);

        private final int id;
        private final int manaCost;
        private final int tier;
        SpellType(int id, int manaCost, int tier) { this.id = id; this.manaCost = manaCost; this.tier = tier; }
        public int getId() { return id; }
        public int getManaCost() { return manaCost; }
        public int getTier() { return tier; }
        public String getKey() { return name().toLowerCase(java.util.Locale.ROOT); }
        public static SpellType byId(int id) {
            for (SpellType spell : values()) if (spell.id == id) return spell;
            return ARCANE_BOLT;
        }
    }

    private MagicSpellSystem() {}

    public static List<SpellType> availableSpells(IManaData data, MagicItems.StaffKind staff) {
        List<SpellType> result = new ArrayList<SpellType>();
        if (data == null || staff == null) return result;
        int playerTier = MagicProgression.getTier(data.getMagicExperience());
        for (SpellType spell : SpellType.values()) {
            if (data.isUnlocked(spell.getId()) && spell.getTier() <= staff.getTier()
                    && spell.getTier() <= Math.max(1, playerTier)) result.add(spell);
        }
        return result;
    }

    public static boolean unlockSpell(EntityPlayer player, SpellType spell) {
        IManaData data = ManaDataProvider.get(player);
        if (data == null || spell == null || data.isUnlocked(spell.getId())) return false;
        data.unlock(spell.getId());
        data.addMagicExperience(8 + spell.getTier() * 3);
        if (!player.world.isRemote) player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.spell_unlocked", new TextComponentTranslation("spell.aethericfrontiers." + spell.getKey())), true);
        if (player instanceof net.minecraft.entity.player.EntityPlayerMP) MagicNetwork.sync((net.minecraft.entity.player.EntityPlayerMP) player);
        return true;
    }

    public static boolean cast(EntityPlayer player, ItemStack staffStack, MagicItems.StaffKind staff) {
        if (player == null || staffStack == null || staff == null || player.world.isRemote) return false;
        IManaData data = ManaDataProvider.get(player);
        if (data == null) return false;
        int selected = staffStack.hasTagCompound() ? staffStack.getTagCompound().getInteger("SelectedSpell") : SpellType.ARCANE_BOLT.getId();
        SpellType spell = SpellType.byId(selected);
        if (!data.isUnlocked(spell.getId()) || spell.getTier() > staff.getTier()
                || spell.getTier() > Math.max(1, MagicProgression.getTier(data.getMagicExperience()))) {
            player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.spell_locked"), true);
            return false;
        }
        int cost = Math.max(1, spell.getManaCost() - staff.getManaDiscount(spell));
        boolean paidFromPlayer = data.consumeMana(cost);
        if (!paidFromPlayer && !MagicItems.StaffItem.consumeStoredMana(staffStack, cost)) {
            player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.not_enough_mana", cost), true);
            return false;
        }
        boolean success = perform(player, spell, staff.getPower());
        if (success) {
            data.addMagicExperience(1 + spell.getTier());
            spawnParticles(player.world, player.posX, player.posY + 1.0D, player.posZ, 10);
            if (player instanceof net.minecraft.entity.player.EntityPlayerMP) MagicNetwork.sync((net.minecraft.entity.player.EntityPlayerMP) player);
        } else {
            if (paidFromPlayer) data.addMana(cost, ManaDataProvider.capacity(player));
            else MagicItems.StaffItem.chargeStoredMana(staffStack, cost);
        }
        return success;
    }

    private static boolean perform(EntityPlayer player, SpellType spell, int power) {
        World world = player.world;
        BlockPos target = rayBlock(player, 24.0D);
        EntityLivingBase living = rayLiving(player, 18.0D);
        switch (spell) {
            case FIREBALL:
            case ICE_SPEAR:
            case ARCANE_BOLT: {
                EntityMagicProjectile projectile = new EntityMagicProjectile(world, player, spell.getId(), power);
                projectile.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F,
                        1.5F + power * 0.18F, 0.4F);
                return world.spawnEntity(projectile);
            }
            case LIGHTNING: {
                if (living != null) living.attackEntityFrom(DamageSource.MAGIC, 4.0F + power * 2.0F);
                BlockPos strike = living != null ? living.getPosition() : target != null ? target : new BlockPos(player.posX + player.getLookVec().x * 6, player.posY, player.posZ + player.getLookVec().z * 6);
                world.addWeatherEffect(new EntityLightningBolt(world, strike.getX() + 0.5D, strike.getY(), strike.getZ() + 0.5D, true));
                return true;
            }
            case SHIELD:
                player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 160 + power * 20, 0));
                return true;
            case TELEPORT:
                return teleport(player, target, 16.0D);
            case HEAL: {
                float healthBefore = player.getHealth();
                player.heal(6.0F + power * 2.0F);
                return player.getHealth() > healthBefore;
            }
            case NIGHT_VISION:
                player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 2400, 0, false, true));
                return true;
            case ARCANE_EXPLOSION: {
                BlockPos center = target == null ? new BlockPos(player.posX + player.getLookVec().x * 5,
                        player.posY + player.getLookVec().y * 5, player.posZ + player.getLookVec().z * 5) : target;
                world.newExplosion(player, center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D,
                        2.0F + power * 0.3F, false, false);
                return true;
            }
            case SUMMON: {
                EntityArcaneFamiliar familiar = new EntityArcaneFamiliar(world);
                familiar.setPosition(player.posX + player.getLookVec().x * 2.0D, player.posY,
                        player.posZ + player.getLookVec().z * 2.0D);
                familiar.setTamedBy(player);
                familiar.setHealth(familiar.getMaxHealth());
                return world.spawnEntity(familiar);
            }
            case WATER_MANIPULATION: {
                BlockPos place = target == null ? player.getPosition().offset(player.getHorizontalFacing()) : target.up();
                if (world.isBlockLoaded(place) && world.isAirBlock(place) && Blocks.WATER.canPlaceBlockAt(world, place)) {
                    return world.setBlockState(place, Blocks.WATER.getDefaultState());
                }
                return false;
            }
            case PLANT_GROWTH: {
                if (target == null) return false;
                if (!(world.getBlockState(target).getBlock() instanceof IGrowable)) return false;
                ItemStack bonemeal = new ItemStack(Items.DYE, 1, 15);
                return ItemDye.applyBonemeal(bonemeal, world, target, player, EnumHand.MAIN_HAND);
            }
            case PROTECTION:
                player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 400, 1, false, true));
                player.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE, 400, 0, false, true));
                return true;
            case LIGHT: {
                BlockPos place = target == null ? player.getPosition().offset(player.getHorizontalFacing()) : target.up();
                if (world.isBlockLoaded(place) && world.isAirBlock(place) && Blocks.GLOWSTONE.canPlaceBlockAt(world, place)) {
                    return world.setBlockState(place, Blocks.GLOWSTONE.getDefaultState());
                }
                player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 600, 0, false, true));
                return true;
            }
            case DARKNESS: {
                if (living != null && living != player) {
                    living.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 160 + power * 20, 0));
                    living.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 100 + power * 20, 0));
                    return true;
                }
                boolean affected = false;
                for (EntityLivingBase candidate : world.getEntitiesWithinAABB(EntityLivingBase.class,
                        player.getEntityBoundingBox().grow(6.0D))) {
                    if (candidate != player && candidate.isEntityAlive()) {
                        candidate.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 80, 0));
                        affected = true;
                    }
                }
                return affected;
            }
            default:
                return false;
        }
    }

    private static BlockPos rayBlock(EntityPlayer player, double range) {
        RayTraceResult result = player.rayTrace(range, 1.0F);
        return result != null && result.typeOfHit == RayTraceResult.Type.BLOCK ? result.getBlockPos() : null;
    }

    private static EntityLivingBase rayLiving(EntityPlayer player, double range) {
        Vec3d eyes = player.getPositionEyes(1.0F);
        Vec3d look = player.getLookVec().normalize();
        EntityLivingBase best = null;
        double bestDistance = range * range;
        for (EntityLivingBase candidate : player.world.getEntitiesWithinAABB(EntityLivingBase.class,
                player.getEntityBoundingBox().grow(range))) {
            if (candidate == player || !candidate.isEntityAlive() || !player.canEntityBeSeen(candidate)) continue;
            Vec3d delta = candidate.getPositionEyes(1.0F).subtract(eyes);
            double distance = delta.lengthVector();
            if (distance > range || distance * distance >= bestDistance || distance <= 0.001D) continue;
            if (look.dotProduct(delta.scale(1.0D / distance)) > 0.94D) {
                best = candidate;
                bestDistance = distance * distance;
            }
        }
        return best;
    }

    private static boolean teleport(EntityPlayer player, BlockPos target, double range) {
        Vec3d look = player.getLookVec().normalize();
        if (target != null) {
            for (int lift = 1; lift <= 3; lift++) {
                BlockPos safe = target.up(lift);
                if (isSafe(player, safe)) {
                    player.setPositionAndUpdate(safe.getX() + 0.5D, safe.getY(), safe.getZ() + 0.5D);
                    return true;
                }
            }
        }
        for (int distance = (int) range; distance >= 2; distance--) {
            BlockPos safe = new BlockPos(player.posX + look.x * distance, player.posY, player.posZ + look.z * distance);
            if (isSafe(player, safe)) {
                player.setPositionAndUpdate(safe.getX() + 0.5D, safe.getY(), safe.getZ() + 0.5D);
                return true;
            }
        }
        return false;
    }

    private static boolean isSafe(EntityPlayer player, BlockPos feet) {
        World world = player.world;
        return world.isBlockLoaded(feet) && world.isAirBlock(feet) && world.isAirBlock(feet.up())
                && world.getBlockState(feet.down()).isTopSolid();
    }

    public static void spawnParticles(World world, double x, double y, double z, int count) {
        if (world instanceof WorldServer) {
            ((WorldServer) world).spawnParticle(EnumParticleTypes.SPELL_WITCH, false, x, y, z,
                    count, 0.35D, 0.45D, 0.35D, 0.03D);
        }
    }
}
