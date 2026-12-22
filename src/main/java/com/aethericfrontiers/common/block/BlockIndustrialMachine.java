package com.aethericfrontiers.common.block;

import com.aethericfrontiers.common.gui.ModGuiHandler;
import com.aethericfrontiers.common.tile.TileEntityIndustrialMachine;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;

public final class BlockIndustrialMachine extends BlockAethericMachine {
    public static final net.minecraft.block.properties.PropertyEnum<IndustrialMachineType> TYPE =
            net.minecraft.block.properties.PropertyEnum.create("type", IndustrialMachineType.class,
                    IndustrialMachineType.metadataVariants());

    public BlockIndustrialMachine() {
        super("industrial_machine", Material.IRON, 4.0F, ModGuiHandler.GUI_INDUSTRIAL_MACHINE);
        setDefaultState(blockState.getBaseState().withProperty(TYPE, IndustrialMachineType.COMPRESSOR));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, TYPE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(TYPE, IndustrialMachineType.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(TYPE).getMetadata();
    }

    @Override
    public int damageDropped(IBlockState state) {
        return getMetaFromState(state);
    }

    @Override
    public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (tab == getCreativeTabToDisplayOn()) {
            for (IndustrialMachineType type : IndustrialMachineType.metadataVariants()) {
                items.add(new ItemStack(this, 1, type.getMetadata()));
            }
        }
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityIndustrialMachine();
    }
}
