package com.aethericfrontiers.client;

import com.aethericfrontiers.client.gui.GuiAethericMachine;
import com.aethericfrontiers.common.inventory.ContainerAethericMachine;
import com.aethericfrontiers.common.proxy.IProxy;
import com.aethericfrontiers.common.tile.TileEntityInventoryBase;
import com.aethericfrontiers.tile.TileEntityGenerator;
import net.minecraft.entity.player.EntityPlayer;

public final class ClientProxy implements IProxy {
    @Override
    public Object createClientGui(int id, EntityPlayer player, TileEntityInventoryBase machine) {
        ContainerAethericMachine container = new ContainerAethericMachine(player.inventory, machine);
        return new GuiAethericMachine(container, machine, id);
    }

    @Override
    public Object createGeneratorClientGui(EntityPlayer player, TileEntityGenerator generator) {
        return new GuiGenerator(player.inventory, generator);
    }

    @Override
    public void registerMagicRenderers() {
        MagicEntityRenderRegistry.register();
    }
}
