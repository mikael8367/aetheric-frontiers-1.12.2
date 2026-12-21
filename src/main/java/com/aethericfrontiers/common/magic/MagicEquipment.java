package com.aethericfrontiers.common.magic;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.magic.item.MagicItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = AethericFrontiers.MODID)
public final class MagicEquipment {
    private MagicEquipment() {}

    public static int bonusManaCapacity(EntityPlayer player) {
        int capacity = 0;
        MagicItems.ArmorSet set = fullSet(player);
        if (set != null) capacity += set.getManaCapacity();
        ItemStack offhand = player.getHeldItemOffhand();
        if (offhand.getItem() instanceof MagicItems.AccessoryItem) {
            switch (((MagicItems.AccessoryItem) offhand.getItem()).getKind()) {
                case AMULET: capacity += 20; break;
                case NECKLACE: capacity += 15; break;
                case RELIC: capacity += 30; break;
                default: capacity += 10;
            }
        }
        return capacity;
    }

    public static int bonusManaRegeneration(EntityPlayer player) {
        int regen = 0;
        MagicItems.ArmorSet set = fullSet(player);
        if (set != null) regen += set.getManaRegeneration();
        if (player.getHeldItemOffhand().getItem() instanceof MagicItems.AccessoryItem
                && ((MagicItems.AccessoryItem) player.getHeldItemOffhand().getItem()).getKind() == MagicItems.AccessoryKind.RELIC) regen++;
        return regen;
    }

    public static void applyPassiveEffects(EntityPlayer player) {
        if (player.world.isRemote) return;
        MagicItems.ArmorSet set = fullSet(player);
        if (set == MagicItems.ArmorSet.LIGHT || set == MagicItems.ArmorSet.SUPREME) {
            player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 45, 0, true, false));
        }
        if (set == MagicItems.ArmorSet.ELEMENTAL) {
            player.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE, 45, 0, true, false));
        }
        ItemStack accessory = player.getHeldItemOffhand();
        if (accessory.getItem() instanceof MagicItems.AccessoryItem) {
            switch (((MagicItems.AccessoryItem) accessory.getItem()).getKind()) {
                case RING: player.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE, 45, 0, true, false)); break;
                case AMULET: player.addPotionEffect(new PotionEffect(MobEffects.HEALTH_BOOST, 45, 0, true, false)); break;
                case NECKLACE: player.addPotionEffect(new PotionEffect(MobEffects.SPEED, 45, 0, true, false)); break;
                case TALISMAN: player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 45, 0, true, false)); break;
                case RELIC: player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 45, 0, true, false)); break;
            }
        }
    }

    private static MagicItems.ArmorSet fullSet(EntityPlayer player) {
        ItemStack head = player.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
        ItemStack chest = player.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        ItemStack legs = player.getItemStackFromSlot(EntityEquipmentSlot.LEGS);
        ItemStack feet = player.getItemStackFromSlot(EntityEquipmentSlot.FEET);
        if (!(head.getItem() instanceof MagicItems.ArmorItem) || !(chest.getItem() instanceof MagicItems.ArmorItem)
                || !(legs.getItem() instanceof MagicItems.ArmorItem) || !(feet.getItem() instanceof MagicItems.ArmorItem)) return null;
        MagicItems.ArmorSet set = ((MagicItems.ArmorItem) head.getItem()).getSet();
        return ((MagicItems.ArmorItem) chest.getItem()).getSet() == set
                && ((MagicItems.ArmorItem) legs.getItem()).getSet() == set
                && ((MagicItems.ArmorItem) feet.getItem()).getSet() == set ? set : null;
    }

    @SubscribeEvent
    public static void reduceDamage(LivingHurtEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        MagicItems.ArmorSet set = fullSet(player);
        if (set == MagicItems.ArmorSet.SHADOW) event.setAmount(event.getAmount() * 0.8F);
        else if (set == MagicItems.ArmorSet.LIGHT) event.setAmount(event.getAmount() * 0.85F);
        else if (set == MagicItems.ArmorSet.SUPREME) event.setAmount(event.getAmount() * 0.7F);
        if (player.getHeldItemOffhand().getItem() instanceof MagicItems.AccessoryItem
                && ((MagicItems.AccessoryItem) player.getHeldItemOffhand().getItem()).getKind() == MagicItems.AccessoryKind.TALISMAN) {
            event.setAmount(event.getAmount() * 0.9F);
        }
    }

    @SubscribeEvent
    public static void teleportBoots(PlayerInteractEvent.RightClickBlock event) {
        EntityPlayer player = event.getEntityPlayer();
        ItemStack boots = player.getItemStackFromSlot(EntityEquipmentSlot.FEET);
        if (boots.getItem() != MagicItems.TELEPORT_BOOTS
                || !player.isSneaking() || player.world.isRemote) return;
        BlockPos destination = event.getPos().offset(event.getFace());
        if (!player.world.isBlockLoaded(destination) || !player.world.isAirBlock(destination)
                || !player.world.isAirBlock(destination.up())
                || !player.world.getBlockState(destination.down()).isTopSolid()) return;
        IManaData data = ManaDataProvider.get(player);
        int cost = 18;
        if (data == null || !data.consumeMana(cost)) {
            player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.not_enough_mana", cost), true);
            return;
        }
        player.setPositionAndUpdate(destination.getX() + 0.5D, destination.getY(), destination.getZ() + 0.5D);
        if (player instanceof net.minecraft.entity.player.EntityPlayerMP)
            MagicNetwork.sync((net.minecraft.entity.player.EntityPlayerMP) player);
        event.setCanceled(true);
        event.setCancellationResult(net.minecraft.util.EnumActionResult.SUCCESS);
    }
}
