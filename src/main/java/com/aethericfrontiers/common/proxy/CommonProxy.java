package com.aethericfrontiers.common.proxy;

import com.aethericfrontiers.common.tile.TileEntityInventoryBase;
import com.aethericfrontiers.tile.TileEntityGenerator;
import net.minecraft.entity.player.EntityPlayer;

/** Dedicated-server implementation; client screens and renderers are never loaded on this side. */
public final class CommonProxy implements IProxy {
    @Override public Object createClientGui(int id, EntityPlayer player, TileEntityInventoryBase machine) { return null; }
    @Override public Object createGeneratorClientGui(EntityPlayer player, TileEntityGenerator generator) { return null; }
    @Override public void registerMagicRenderers() {}
}
