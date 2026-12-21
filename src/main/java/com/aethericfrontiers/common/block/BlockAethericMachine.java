package com.aethericfrontiers.common.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.registry.ModItems;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class BlockAethericMachine extends BlockContainer {
    private final int guiId;

    protected BlockAethericMachine(String name, Material material, float hardness, int guiId) {
        super(material);
        this.guiId = guiId;
        setRegistryName(AethericFrontiers.MODID, name);
        setUnlocalizedName(AethericFrontiers.MODID + "." + name);
        setCreativeTab(ModItems.MACHINES_TAB);
        setHardness(hardness);
        setResistance(8.0F);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(AethericFrontiers.instance, guiId, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }
}
