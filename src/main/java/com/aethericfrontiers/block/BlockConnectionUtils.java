package com.aethericfrontiers.block;

import mekanism.common.capabilities.Capabilities;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.inventory.IInventory;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;

/** Shared compatibility checks for the three independent transport networks. */
public final class BlockConnectionUtils {
    private BlockConnectionUtils() { }

    public static boolean connectsEnergy(IBlockAccess world, BlockPos pos, EnumFacing side) {
        if (world.getBlockState(pos).getBlock() instanceof BlockCable) return true;
        TileEntity tile = world.getTileEntity(pos);
        if (tile == null) return false;
        EnumFacing face = side.getOpposite();
        return tile.hasCapability(Capabilities.ENERGY_ACCEPTOR_CAPABILITY, face)
                || tile.hasCapability(Capabilities.ENERGY_OUTPUTTER_CAPABILITY, face);
    }

    public static boolean connectsItems(IBlockAccess world, BlockPos pos, EnumFacing side) {
        if (world.getBlockState(pos).getBlock() instanceof BlockItemPipe) return true;
        TileEntity tile = world.getTileEntity(pos);
        if (tile == null) return false;
        return tile instanceof IInventory
                || tile.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, side.getOpposite());
    }

    public static boolean connectsFluids(IBlockAccess world, BlockPos pos, EnumFacing side) {
        if (world.getBlockState(pos).getBlock() instanceof BlockFluidPipe) return true;
        TileEntity tile = world.getTileEntity(pos);
        return tile != null && tile.hasCapability(
                CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, side.getOpposite());
    }
}
