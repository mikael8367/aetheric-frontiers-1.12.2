package com.aethericfrontiers.common.proxy;

import com.aethericfrontiers.common.tile.TileEntityInventoryBase;
import com.aethericfrontiers.tile.TileEntityGenerator;
import net.minecraft.entity.player.EntityPlayer;

/** Side-safe bridge for operations whose implementation differs between client and server. */
public interface IProxy {
    Object createClientGui(int id, EntityPlayer player, TileEntityInventoryBase machine);
    Object createGeneratorClientGui(EntityPlayer player, TileEntityGenerator generator);
    void registerMagicRenderers();
}
