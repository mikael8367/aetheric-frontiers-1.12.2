package com.aethericfrontiers.common.worldgen;

import com.aethericfrontiers.common.block.BlockAethericOre;
import com.aethericfrontiers.common.block.OreType;
import com.aethericfrontiers.common.registry.ModBlocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

public final class WorldGenAethericOres implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world == null || world.provider.getDimension() != 0) return;
        for (OreType type : OreType.values()) {
            WorldGenMinable feature = new WorldGenMinable(
                    ModBlocks.AETHERIC_ORE.getDefaultState().withProperty(BlockAethericOre.TYPE, type),
                    type.getVeinSize());
            for (int vein = 0; vein < type.getVeinsPerChunk(); vein++) {
                int x = chunkX * 16 + random.nextInt(16);
                int z = chunkZ * 16 + random.nextInt(16);
                int y = type.getMinY() + random.nextInt(type.getMaxY() - type.getMinY() + 1);
                feature.generate(world, random, new BlockPos(x, y, z));
            }
        }
    }
}
