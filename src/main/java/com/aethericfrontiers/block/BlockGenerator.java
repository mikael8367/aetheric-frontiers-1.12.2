package com.aethericfrontiers.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.creative.ModCreativeTabs;
import com.aethericfrontiers.tile.TileEntityGenerator;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockGenerator extends Block {
    public static final PropertyEnum<GeneratorType> TYPE = PropertyEnum.create("type", GeneratorType.class);

    public BlockGenerator() {
        super(Material.IRON);
        setRegistryName(AethericFrontiers.MODID, "generator");
        setUnlocalizedName(AethericFrontiers.MODID + ".generator");
        setHardness(3.0F);
        setResistance(10.0F);
        setCreativeTab(ModCreativeTabs.TECHNOLOGY);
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

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
        if (!(world.getTileEntity(pos) instanceof TileEntityGenerator)) return false;
        TileEntityGenerator generator = (TileEntityGenerator) world.getTileEntity(pos);
        ItemStack held = player.getHeldItem(hand);
        if (held.isEmpty()) return false;
        if (world.isRemote) return true;
        ItemStack one = held.copy();
        one.setCount(1);
        ItemStack remainder = generator.getInventory().insertItem(0, one, false);
        if (!remainder.isEmpty()) return false;
        if (!player.isCreative()) held.shrink(1);
        return true;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity tile = world.getTileEntity(pos);
        if (!world.isRemote && tile instanceof TileEntityGenerator) {
            ItemStack fuel = ((TileEntityGenerator) tile).removeFuelForDrop();
            if (!fuel.isEmpty()) world.spawnEntity(new EntityItem(world, pos.getX() + 0.5D,
                    pos.getY() + 0.5D, pos.getZ() + 0.5D, fuel));
        }
        super.breakBlock(world, pos, state);
    }

    public enum GeneratorType implements IStringSerializable {
        WIND("wind_turbine"), SOLAR("solar_panel"), COAL("coal_generator"),
        COMBUSTION("combustion_generator"), HYDRO("hydro_generator");
        private final String name;
        GeneratorType(String name) { this.name = name; }
        @Override public String getName() { return name; }
    }
}
