package com.aethericfrontiers.common.worldgen;

import com.aethericfrontiers.common.magic.MagicConfig;
import com.aethericfrontiers.common.magic.block.MagicBlocks;
import com.aethericfrontiers.common.registry.ModBlocks;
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

/**
 * Small surface structures are confined to their source chunk and only replace
 * untouched natural terrain. Existing vanilla structures are queried directly
 * from the active 1.12.2 chunk generator before any block is placed.
 */
public final class WorldGenAethericStructures implements IWorldGenerator {
    private static final int STRUCTURE_RADIUS = 3;
    private static final String[] VANILLA_OVERWORLD_STRUCTURES = {
            "Mineshaft", "Village", "Stronghold", "Temple", "Monument", "Mansion"
    };

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world == null || world.isRemote || world.provider.getDimension() != 0
                || !MagicConfig.enableMagicStructures) return;

        BlockPos sample = candidateCenter(chunkX, chunkZ, random);
        BlockPos surface = world.getTopSolidOrLiquidBlock(sample);
        Biome biome = world.getBiome(surface);

        if (biome == AethericOverworldBiomes.AETHERIC_FOREST) {
            if (random.nextInt(180) == 0) {
                generateWatchtower(world, generator, surface, chunkX, chunkZ);
            } else if (random.nextInt(320) == 0) {
                generateArcaneSanctuary(world, generator, surface, chunkX, chunkZ);
            }
        } else if (biome == AethericOverworldBiomes.CRYSTAL_HIGHLANDS
                && random.nextInt(150) == 0) {
            generateCrystalShrine(world, generator, surface, chunkX, chunkZ);
        } else if (biome == AethericOverworldBiomes.ASHEN_WASTES
                && random.nextInt(160) == 0) {
            generateRuinedForge(world, generator, surface, chunkX, chunkZ);
        }
    }

    static BlockPos candidateCenter(int chunkX, int chunkZ, Random random) {
        return new BlockPos(chunkX * 16 + 4 + random.nextInt(8), 0,
                chunkZ * 16 + 4 + random.nextInt(8));
    }

    static boolean footprintStaysInChunk(BlockPos center, int chunkX, int chunkZ, int radius) {
        return (center.getX() - radius) >> 4 == chunkX
                && (center.getX() + radius) >> 4 == chunkX
                && (center.getZ() - radius) >> 4 == chunkZ
                && (center.getZ() + radius) >> 4 == chunkZ;
    }

    static boolean isNaturalGround(Block block) {
        return block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.STONE
                || block == Blocks.SAND;
    }

    private void generateWatchtower(World world, IChunkGenerator generator, BlockPos surface,
                                    int chunkX, int chunkZ) {
        if (!isSafeSite(world, generator, surface, STRUCTURE_RADIUS, 7, chunkX, chunkZ)) return;
        BlockPos base = surface.down();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            world.setBlockState(base.add(dx, 0, dz), Blocks.STONEBRICK.getDefaultState(), 2);
            boolean corner = Math.abs(dx) == 3 && Math.abs(dz) == 3;
            boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;
            for (int y = 1; y <= 5; y++) {
                BlockPos p = base.up(y).add(dx, 0, dz);
                if (corner) world.setBlockState(p, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 2);
                else if (wall && y != 3) world.setBlockState(p, Blocks.STONEBRICK.getDefaultState(), 2);
                else if (!wall) world.setBlockToAir(p);
            }
            if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
                world.setBlockState(base.up(6).add(dx, 0, dz), Blocks.PLANKS.getStateFromMeta(0), 2);
            }
        }
        world.setBlockState(base.up(1), Blocks.LADDER.getDefaultState()
                .withProperty(net.minecraft.block.BlockLadder.FACING, net.minecraft.util.EnumFacing.NORTH), 2);
        world.setBlockState(base.up(5), Blocks.GLOWSTONE.getDefaultState(), 2);
    }

    /** A naturally generated ritual station with the four pedestals required by altar recipes. */
    private void generateArcaneSanctuary(World world, IChunkGenerator generator, BlockPos surface,
                                         int chunkX, int chunkZ) {
        if (!isSafeSite(world, generator, surface, STRUCTURE_RADIUS, 5, chunkX, chunkZ)) return;
        BlockPos base = surface.down();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                IBlockState floor = Math.abs(dx) == 3 || Math.abs(dz) == 3
                        ? Blocks.PRISMARINE.getStateFromMeta(1) : Blocks.QUARTZ_BLOCK.getDefaultState();
                world.setBlockState(base.add(dx, 0, dz), floor, 2);
            }
        }
        for (int[] corner : new int[][]{{-3, -3}, {-3, 3}, {3, -3}, {3, 3}}) {
            for (int y = 1; y <= 3; y++) {
                world.setBlockState(base.up(y).add(corner[0], 0, corner[1]),
                        Blocks.PRISMARINE.getStateFromMeta(1), 2);
            }
            world.setBlockState(base.up(4).add(corner[0], 0, corner[1]),
                    Blocks.SEA_LANTERN.getDefaultState(), 2);
        }
        world.setBlockState(base.up(1), ModBlocks.ARCANE_ALTAR.getDefaultState(), 2);
        world.setBlockState(base.up(1).east(2), MagicBlocks.INFUSION_PEDESTAL.getDefaultState(), 2);
        world.setBlockState(base.up(1).west(2), MagicBlocks.INFUSION_PEDESTAL.getDefaultState(), 2);
        world.setBlockState(base.up(1).south(2), MagicBlocks.INFUSION_PEDESTAL.getDefaultState(), 2);
        world.setBlockState(base.up(1).north(2), MagicBlocks.INFUSION_PEDESTAL.getDefaultState(), 2);
    }

    private void generateCrystalShrine(World world, IChunkGenerator generator, BlockPos surface,
                                       int chunkX, int chunkZ) {
        if (!isSafeSite(world, generator, surface, STRUCTURE_RADIUS, 5, chunkX, chunkZ)) return;
        BlockPos base = surface.down();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            if (dx * dx + dz * dz <= 9) {
                world.setBlockState(base.add(dx, 0, dz), Blocks.QUARTZ_BLOCK.getDefaultState(), 2);
            }
        }
        for (int[] corner : new int[][]{{-2, -2}, {-2, 2}, {2, -2}, {2, 2}}) {
            for (int y = 1; y <= 4; y++) {
                world.setBlockState(base.up(y).add(corner[0], 0, corner[1]),
                        Blocks.PRISMARINE.getStateFromMeta(1), 2);
            }
            world.setBlockState(base.up(5).add(corner[0], 0, corner[1]),
                    Blocks.SEA_LANTERN.getDefaultState(), 2);
        }
        world.setBlockState(base.up(), Blocks.EMERALD_BLOCK.getDefaultState(), 2);
        world.setBlockState(base.up(2), Blocks.GLOWSTONE.getDefaultState(), 2);
    }

    private void generateRuinedForge(World world, IChunkGenerator generator, BlockPos surface,
                                     int chunkX, int chunkZ) {
        if (!isSafeSite(world, generator, surface, STRUCTURE_RADIUS, 4, chunkX, chunkZ)) return;
        BlockPos base = surface.down();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            world.setBlockState(base.add(dx, 0, dz), Blocks.OBSIDIAN.getDefaultState(), 2);
            boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;
            if (wall) {
                for (int y = 1; y <= 3; y++) {
                    BlockPos p = base.up(y).add(dx, 0, dz);
                    if ((Math.abs(dx) == 3 && dz == 0) || (Math.abs(dz) == 3 && dx == 0)) {
                        if (y == 2) world.setBlockState(p, Blocks.IRON_BARS.getDefaultState(), 2);
                    } else if (y != 3 || isCorner(dx, dz)) {
                        world.setBlockState(p, Blocks.NETHER_BRICK.getDefaultState(), 2);
                    }
                }
            }
        }
        world.setBlockState(base.up(), Blocks.MAGMA.getDefaultState(), 2);
        world.setBlockState(base.up(2), Blocks.GLOWSTONE.getDefaultState(), 2);
        world.setBlockState(base.up(3), Blocks.GOLD_BLOCK.getDefaultState(), 2);
    }

    private boolean isSafeSite(World world, IChunkGenerator generator, BlockPos surface,
                               int radius, int height, int chunkX, int chunkZ) {
        if (surface.getY() < 60 || surface.getY() > 120
                || !footprintStaysInChunk(surface, chunkX, chunkZ, radius)
                || overlapsVanillaStructure(world, generator, surface, radius, height)) return false;

        int baseY = surface.getY() - 1;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                BlockPos floor = new BlockPos(surface.getX() + dx, baseY, surface.getZ() + dz);
                if (!world.isBlockLoaded(floor) || world.getTileEntity(floor) != null) return false;
                if (Math.abs(world.getTopSolidOrLiquidBlock(floor).getY() - surface.getY()) > 1
                        || !isNaturalGround(world.getBlockState(floor).getBlock())) return false;
                for (int y = 1; y <= height; y++) {
                    BlockPos above = floor.up(y);
                    if (!world.isBlockLoaded(above) || world.getTileEntity(above) != null
                            || !world.isAirBlock(above)) return false;
                }
            }
        }
        return true;
    }

    private boolean overlapsVanillaStructure(World world, IChunkGenerator generator, BlockPos surface,
                                             int radius, int height) {
        if (generator == null) return true;
        int baseY = surface.getY() - 1;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int y = 0; y <= height; y++) {
                    BlockPos check = new BlockPos(surface.getX() + dx, baseY + y, surface.getZ() + dz);
                    for (String structure : VANILLA_OVERWORLD_STRUCTURES) {
                        try {
                            if (generator.isInsideStructure(world, structure, check)) return true;
                        } catch (RuntimeException ignored) {
                            // A custom generator that cannot answer the query is treated conservatively.
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static boolean isCorner(int dx, int dz) {
        return Math.abs(dx) == 3 && Math.abs(dz) == 3;
    }
}
