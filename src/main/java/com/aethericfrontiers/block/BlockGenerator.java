package com.aethericfrontiers.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.tile.TileEntityGenerator;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.World;

public class BlockGenerator extends Block {
    public static final PropertyEnum<GeneratorType> TYPE = PropertyEnum.create("type", GeneratorType.class);

    public BlockGenerator() {
        super(Material.IRON);
        setRegistryName(AethericFrontiers.MODID, "generator");
        setUnlocalizedName(AethericFrontiers.MODID + ".generator");
        setHardness(3.0F);
        setResistance(10.0F);
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.REDSTONE);
        setDefaultState(blockState.getBaseState().withProperty(TYPE, GeneratorType.WIND));
    }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityGenerator(state.getValue(TYPE).ordinal());
    }
    @Override protected net.minecraft.block.state.BlockStateContainer createBlockState() {
        return new net.minecraft.block.state.BlockStateContainer(this, TYPE);
    }
    @Override public IBlockState getStateFromMeta(int meta) {
        GeneratorType[] values = GeneratorType.values();
        return getDefaultState().withProperty(TYPE, values[Math.max(0, Math.min(values.length - 1, meta))]);
    }
    @Override public int getMetaFromState(IBlockState state) { return state.getValue(TYPE).ordinal(); }
    @Override public int damageDropped(IBlockState state) { return getMetaFromState(state); }

    public enum GeneratorType implements IStringSerializable {
        WIND("wind_turbine"), SOLAR("solar_panel"), COAL("coal_generator"),
        COMBUSTION("combustion_generator"), HYDRO("hydro_generator");
        private final String name;
        GeneratorType(String name) { this.name = name; }
        @Override public String getName() { return name; }
    }
}
