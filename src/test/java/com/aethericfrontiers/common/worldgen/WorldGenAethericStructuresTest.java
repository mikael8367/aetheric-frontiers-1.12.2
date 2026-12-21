package com.aethericfrontiers.common.worldgen;

import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import com.aethericfrontiers.testutil.MinecraftTestBootstrap;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class WorldGenAethericStructuresTest {
    @BeforeClass
    public static void bootstrapMinecraft() {
        MinecraftTestBootstrap.bootstrap();
    }

    @Test
    public void everyCandidateFootprintRemainsInsideItsSourceChunk() {
        for (int chunkX = -12; chunkX <= 12; chunkX++) {
            for (int chunkZ = -12; chunkZ <= 12; chunkZ++) {
                for (int seed = 0; seed < 32; seed++) {
                    BlockPos center = WorldGenAethericStructures.candidateCenter(
                            chunkX, chunkZ, new Random(seed * 31L + chunkX * 17L + chunkZ));
                    assertTrue(WorldGenAethericStructures.footprintStaysInChunk(
                            center, chunkX, chunkZ, 3));
                }
            }
        }
    }

    @Test
    public void onlyUnmodifiedNaturalSurfaceBlocksAreAccepted() {
        assertTrue(WorldGenAethericStructures.isNaturalGround(Blocks.GRASS));
        assertTrue(WorldGenAethericStructures.isNaturalGround(Blocks.DIRT));
        assertTrue(WorldGenAethericStructures.isNaturalGround(Blocks.STONE));
        assertTrue(WorldGenAethericStructures.isNaturalGround(Blocks.SAND));
        assertFalse(WorldGenAethericStructures.isNaturalGround(Blocks.GRAVEL));
        assertFalse(WorldGenAethericStructures.isNaturalGround(Blocks.SANDSTONE));
        assertFalse(WorldGenAethericStructures.isNaturalGround(Blocks.HARDENED_CLAY));
        assertFalse(WorldGenAethericStructures.isNaturalGround(Blocks.OBSIDIAN));
    }

    @Test
    public void crystalHighlandsUsesAForgeSupportedTemperature() {
        float temperature = AethericOverworldBiomes.CRYSTAL_HIGHLANDS.getDefaultTemperature();
        assertTrue("temperature must not be in Forge's snow-invalid interval",
                temperature <= 0.1F || temperature >= 0.2F);
        assertEquals(0.2F, temperature, 0.0001F);
    }
}
