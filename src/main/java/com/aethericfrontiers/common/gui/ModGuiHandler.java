package com.aethericfrontiers.common.gui;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.inventory.ContainerAethericMachine;
import com.aethericfrontiers.common.magic.tile.TileEntityInfusionPedestal;
import com.aethericfrontiers.common.magic.tile.TileEntityMagicMachine;
import com.aethericfrontiers.common.tile.TileEntityArcaneAltar;
import com.aethericfrontiers.common.tile.TileEntityConfluxCore;
import com.aethericfrontiers.common.tile.TileEntityIndustrialCrusher;
import com.aethericfrontiers.common.tile.TileEntityIndustrialMachine;
import com.aethericfrontiers.common.tile.TileEntityInventoryBase;
import com.aethericfrontiers.container.ContainerGenerator;
import com.aethericfrontiers.tile.TileEntityGenerator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public final class ModGuiHandler implements IGuiHandler {
    public static final int GUI_GENERATOR = AethericFrontiers.GUI_GENERATOR;
    public static final int GUI_CONFLUX_CORE = 1;
    public static final int GUI_INDUSTRIAL_CRUSHER = 2;
    public static final int GUI_ARCANE_ALTAR = 3;
    public static final int GUI_INFUSION_PEDESTAL = 11;
    public static final int GUI_INDUSTRIAL_MACHINE = 12;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
        if (id == GUI_GENERATOR) {
            return tile instanceof TileEntityGenerator
                    ? new ContainerGenerator(player.inventory, (TileEntityGenerator) tile) : null;
        }
        if (!matchesMachineGui(id, tile)) return null;
        return new ContainerAethericMachine(player.inventory, (TileEntityInventoryBase) tile);
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
        if (AethericFrontiers.proxy == null) return null;
        if (id == GUI_GENERATOR) {
            return tile instanceof TileEntityGenerator
                    ? AethericFrontiers.proxy.createGeneratorClientGui(player, (TileEntityGenerator) tile) : null;
        }
        if (!matchesMachineGui(id, tile)) return null;
        return AethericFrontiers.proxy.createClientGui(id, player, (TileEntityInventoryBase) tile);
    }

    private boolean matchesMachineGui(int id, TileEntity tile) {
        if (id == GUI_CONFLUX_CORE) return tile instanceof TileEntityConfluxCore;
        if (id == GUI_INDUSTRIAL_CRUSHER) return tile instanceof TileEntityIndustrialCrusher;
        if (id == GUI_ARCANE_ALTAR) return tile instanceof TileEntityArcaneAltar;
        if (id == GUI_INFUSION_PEDESTAL) return tile instanceof TileEntityInfusionPedestal;
        if (id == GUI_INDUSTRIAL_MACHINE) return tile instanceof TileEntityIndustrialMachine;
        if (tile instanceof TileEntityMagicMachine) {
            return ((TileEntityMagicMachine) tile).getMachineKind().getGuiId() == id;
        }
        return false;
    }
}
