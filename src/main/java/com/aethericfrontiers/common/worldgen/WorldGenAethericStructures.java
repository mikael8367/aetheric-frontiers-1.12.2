package com.aethericfrontiers.common.worldgen;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

public final class WorldGenAethericStructures implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world == null || world.provider.getDimension() != 0) return;

        int x = chunkX * 16 + 4 + random.nextInt(8);
        int z = chunkZ * 16 + 4 + random.nextInt(8);
        BlockPos surface = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));
        Biome biome = world.getBiome(surface);

        if (biome == AethericOverworldBiomes.AETHERIC_FOREST && random.nextInt(180) == 0) {
            generateWatchtower(world, surface);
        } else if (biome == AethericOverworldBiomes.CRYSTAL_HIGHLANDS && random.nextInt(150) == 0) {
            generateCrystalShrine(world, surface);
        } else if (biome == AethericOverworldBiomes.ASHEN_WASTES && random.nextInt(160) == 0) {
            generateRuinedForge(world, surface);
        }
    }

    private void generateWatchtower(World world, BlockPos surface) {
        if (!isSuitableSite(world, surface, 3, 7)) return;
        BlockPos base = surface.down();
        for (int dx=-3; dx<=3; dx++) for (int dz=-3; dz<=3; dz++) {
            world.setBlockState(base.add(dx,0,dz), Blocks.STONEBRICK.getDefaultState(), 2);
            boolean corner = Math.abs(dx)==3 && Math.abs(dz)==3;
            boolean wall = Math.abs(dx)==3 || Math.abs(dz)==3;
            for (int y=1; y<=5; y++) {
                BlockPos p=base.up(y).add(dx,0,dz);
                if (corner) world.setBlockState(p, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 2);
                else if (wall && y!=3) world.setBlockState(p, Blocks.STONEBRICK.getDefaultState(), 2);
                else if (!wall) world.setBlockToAir(p);
            }
            if (Math.abs(dx)<=2 && Math.abs(dz)<=2) {
                world.setBlockState(base.up(6).add(dx,0,dz), Blocks.OAK_PLANKS.getDefaultState(), 2);
            }
        }
        world.setBlockState(base.up(1).add(0,0,0), Blocks.LADDER.getDefaultState()
                .withProperty(net.minecraft.block.BlockLadder.FACING, net.minecraft.util.EnumFacing.NORTH), 2);
        world.setBlockState(base.up(5).add(0,0,0), Blocks.GLOWSTONE.getDefaultState(), 2);
    }

    private void generateCrystalShrine(World world, BlockPos surface) {
        if (!isSuitableSite(world, surface, 3, 5)) return;
        BlockPos base=surface.down();
        for(int dx=-3;dx<=3;dx++) for(int dz=-3;dz<=3;dz++) {
            if(dx*dx+dz*dz<=9) world.setBlockState(base.add(dx,0,dz),Blocks.QUARTZ_BLOCK.getDefaultState(),2);
        }
        for(int[] corner:new int[][]{{-2,-2},{-2,2},{2,-2},{2,2}}) {
            for(int y=1;y<=4;y++) world.setBlockState(base.up(y).add(corner[0],0,corner[1]),
                    Blocks.PRISMARINE.getStateFromMeta(1),2);
            world.setBlockState(base.up(5).add(corner[0],0,corner[1]),Blocks.SEA_LANTERN.getDefaultState(),2);
        }
        world.setBlockState(base.up().add(0,0,0),Blocks.EMERALD_BLOCK.getDefaultState(),2);
        world.setBlockState(base.up(2).add(0,0,0),Blocks.GLOWSTONE.getDefaultState(),2);
    }

    private void generateRuinedForge(World world, BlockPos surface) {
        if (!isSuitableSite(world, surface, 3, 4)) return;
        BlockPos base=surface.down();
        for(int dx=-3;dx<=3;dx++) for(int dz=-3;dz<=3;dz++) {
            world.setBlockState(base.add(dx,0,dz),Blocks.OBSIDIAN.getDefaultState(),2);
            boolean wall=Math.abs(dx)==3||Math.abs(dz)==3;
            if(wall) {
                for(int y=1;y<=3;y++) {
                    BlockPos p=base.up(y).add(dx,0,dz);
                    if((Math.abs(dx)==3 && dz==0)||(Math.abs(dz)==3 && dx==0)) {
                        if(y==2) world.setBlockState(p,Blocks.IRON_BARS.getDefaultState(),2);
                    } else if(y!=3 || randomCorner(dx,dz)) {
                        world.setBlockState(p,Blocks.NETHER_BRICK.getDefaultState(),2);
                    }
                }
            }
        }
        world.setBlockState(base.up().add(0,0,0),Blocks.MAGMA.getDefaultState(),2);
        world.setBlockState(base.up(2).add(0,0,0),Blocks.GLOWSTONE.getDefaultState(),2);
        world.setBlockState(base.up(3).add(0,0,0),Blocks.GOLD_BLOCK.getDefaultState(),2);
    }

    private boolean randomCorner(int dx,int dz) {
        return Math.abs(dx)==3 && Math.abs(dz)==3;
    }

    private boolean isSuitableSite(World world, BlockPos surface, int radius, int height) {
        if(surface.getY()<60 || surface.getY()>120) return false;
        int baseY=surface.getY()-1;
        for(int dx=-radius;dx<=radius;dx++) for(int dz=-radius;dz<=radius;dz++) {
            BlockPos floor=new BlockPos(surface.getX()+dx,baseY,surface.getZ()+dz);
            if(!world.isBlockLoaded(floor)||world.getTileEntity(floor)!=null) return false;
            if(Math.abs(world.getTopSolidOrLiquidBlock(floor).getY()-surface.getY())>1) return false;
            if(!isNaturalGround(world.getBlockState(floor).getBlock())) return false;
            for(int y=1;y<=height;y++) {
                BlockPos above=floor.up(y);
                if(!world.isBlockLoaded(above)||world.getTileEntity(above)!=null) return false;
                IBlockState state=world.getBlockState(above);
                if(!world.isAirBlock(above)&&!state.getBlock().isReplaceable(world,above)) return false;
            }
        }
        return true;
    }

    private boolean isNaturalGround(Block block) {
        return block==Blocks.GRASS||block==Blocks.DIRT||block==Blocks.STONE
                ||block==Blocks.SAND||block==Blocks.RED_SAND||block==Blocks.SANDSTONE
                ||block==Blocks.HARDENED_CLAY||block==Blocks.GRAVEL;
    }
}
