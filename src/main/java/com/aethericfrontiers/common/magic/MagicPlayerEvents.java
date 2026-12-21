package com.aethericfrontiers.common.magic;

import com.aethericfrontiers.AethericFrontiers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod.EventBusSubscriber(modid = AethericFrontiers.MODID)
public final class MagicPlayerEvents {
    private MagicPlayerEvents() {}

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) {
            event.addCapability(ManaDataProvider.KEY, new ManaDataProvider());
        }
    }

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        IManaData oldData = ManaDataProvider.get(event.getOriginal());
        IManaData newData = ManaDataProvider.get(event.getEntityPlayer());
        if (oldData != null && newData instanceof ManaData) {
            ((ManaData) newData).copyFrom(oldData);
        }
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.SERVER || event.player.isDead) return;
        EntityPlayer player = event.player;
        if (player.world.getTotalWorldTime() % 20L != 0L) return;
        IManaData data = ManaDataProvider.get(player);
        if (data == null) return;
        int capacity = ManaDataProvider.capacity(player);
        if (data.getMana() > capacity) data.setMana(capacity);
        int regeneration = Math.max(0, MagicConfig.manaRegenPerSecond + MagicEquipment.bonusManaRegeneration(player));
        data.addMana(regeneration, capacity);
        MagicEquipment.applyPassiveEffects(player);
        if (player instanceof EntityPlayerMP) MagicNetwork.sync((EntityPlayerMP) player);
    }
}
