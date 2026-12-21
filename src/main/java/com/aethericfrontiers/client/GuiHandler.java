package com.aethericfrontiers.client;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.container.ContainerGenerator;
import com.aethericfrontiers.tile.TileEntityGenerator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id != AethericFrontiers.GUI_GENERATOR) return null;
        TileEntityGenerator tile = getGenerator(world, x, y, z);
        return tile == null ? null : new ContainerGenerator(player.inventory, tile);
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id != AethericFrontiers.GUI_GENERATOR) return null;
        TileEntityGenerator tile = getGenerator(world, x, y, z);
        return tile == null ? null : new GuiGenerator(player.inventory, tile);
    }

    private TileEntityGenerator getGenerator(World world, int x, int y, int z) {
        if (world.getTileEntity(new BlockPos(x, y, z)) instanceof TileEntityGenerator)
            return (TileEntityGenerator) world.getTileEntity(new BlockPos(x, y, z));
        return null;
    }
}
