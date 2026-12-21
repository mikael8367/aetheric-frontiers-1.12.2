package com.aethericfrontiers.common.magic;

import com.aethericfrontiers.AethericFrontiers;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class MagicNetwork {
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(AethericFrontiers.MODID + "_magic");
    private static boolean registered;

    private MagicNetwork() {}

    public static void register() {
        if (registered) return;
        CHANNEL.registerMessage(MessageManaSync.class, MessageManaSync.class, 0, Side.CLIENT);
        registered = true;
    }

    public static void sync(EntityPlayerMP player) {
        IManaData data = ManaDataProvider.get(player);
        if (data != null) CHANNEL.sendTo(new MessageManaSync(data.getMana(), ManaDataProvider.capacity(player),
                data.getMagicExperience(), data.getUnlockedMask()), player);
    }
}
