package com.aethericfrontiers.common.block;

import com.aethericfrontiers.common.gui.ModGuiHandler;
import com.aethericfrontiers.common.tile.TileEntityArcaneAltar;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public final class BlockArcaneAltar extends BlockAethericMachine {
    private static final AxisAlignedBB BASE = box(0, 0, 0, 16, 3, 16);
    private static final AxisAlignedBB PILLAR = box(2, 3, 2, 14, 9, 14);
    private static final AxisAlignedBB WAIST = box(0, 9, 0, 16, 11, 16);
    private static final AxisAlignedBB RUNE_TABLE = box(1, 11, 1, 15, 13, 15);
    private static final AxisAlignedBB CORE = box(6, 13, 6, 10, 16, 10);
    private static final AxisAlignedBB[] PILLARS = {
            box(2, 13, 2, 4, 16, 4), box(12, 13, 2, 14, 16, 4),
            box(2, 13, 12, 4, 16, 14), box(12, 13, 12, 14, 16, 14)
    };

    public BlockArcaneAltar() {
        super("arcane_altar", Material.ROCK, 3.0F, ModGuiHandler.GUI_ARCANE_ALTAR);
    }

    private static AxisAlignedBB box(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        return new AxisAlignedBB(minX / 16.0D, minY / 16.0D, minZ / 16.0D,
                maxX / 16.0D, maxY / 16.0D, maxZ / 16.0D);
    }

    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }

    @Override
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos,
                                      AxisAlignedBB entityBox, List<AxisAlignedBB> collidingBoxes,
                                      Entity entityIn, boolean isActualState) {
        addCollisionBoxToList(pos, entityBox, collidingBoxes, BASE);
        addCollisionBoxToList(pos, entityBox, collidingBoxes, PILLAR);
        addCollisionBoxToList(pos, entityBox, collidingBoxes, WAIST);
        addCollisionBoxToList(pos, entityBox, collidingBoxes, RUNE_TABLE);
        addCollisionBoxToList(pos, entityBox, collidingBoxes, CORE);
        for (AxisAlignedBB pillar : PILLARS) {
            addCollisionBoxToList(pos, entityBox, collidingBoxes, pillar);
        }
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityArcaneAltar();
    }
}
