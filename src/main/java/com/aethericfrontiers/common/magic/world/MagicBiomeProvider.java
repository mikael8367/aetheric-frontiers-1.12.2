package com.aethericfrontiers.common.magic.world;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.storage.WorldInfo;

import java.util.Arrays;
import java.util.List;

public final class MagicBiomeProvider extends BiomeProvider {
    private static final Biome[] LEGACY_BIOMES = {
            MagicBiomes.AETHER_GROVE, MagicBiomes.CRYSTAL_REACH, MagicBiomes.VOID_FLATS};
    private final List<Biome> spawnBiomes = Arrays.asList(MagicBiomes.AETHER_GROVE);
    private final long seed;

    public MagicBiomeProvider(WorldInfo worldInfo) {
        super(worldInfo);
        seed = worldInfo.getSeed();
    }

    private Biome choose(int x, int z) {
        return selectBiome(seed, x, z);
    }

    static Biome selectBiome(long seed, int x, int z) {
        long mixed = regionHash(seed, x, z);
        long newBiomeHash = mixed ^ (mixed >>> 17);
        if (Math.floorMod(newBiomeHash, 13L) == 0L) return MagicBiomes.EMBER_EXPANSE;
        return LEGACY_BIOMES[(int) Math.floorMod(mixed, (long) LEGACY_BIOMES.length)];
    }

    static Biome selectLegacyBiome(long seed, int x, int z) {
        return LEGACY_BIOMES[(int) Math.floorMod(regionHash(seed, x, z), (long) LEGACY_BIOMES.length)];
    }

    private static long regionHash(long seed, int x, int z) {
        int regionX = Math.floorDiv(x, 192);
        int regionZ = Math.floorDiv(z, 192);
        long mixed = seed ^ (regionX * 341873128712L) ^ (regionZ * 132897987541L);
        mixed ^= mixed >>> 33; mixed *= 0xff51afd7ed558ccdL; mixed ^= mixed >>> 33;
        return mixed;
    }

    @Override public Biome getBiome(BlockPos pos) { return choose(pos.getX(), pos.getZ()); }
    @Override public Biome getBiome(BlockPos pos, Biome defaultBiome) { return getBiome(pos); }

    @Override
    public Biome[] getBiomesForGeneration(Biome[] reuse, int x, int z, int width, int height) {
        Biome[] result = reuse == null || reuse.length < width * height ? new Biome[width * height] : reuse;
        // ChunkGeneratorOverworld supplies quart-grid coordinates here (one step per four blocks).
        for (int dz = 0; dz < height; dz++) for (int dx = 0; dx < width; dx++) {
            result[dx + dz * width] = choose((x + dx) * 4, (z + dz) * 4);
        }
        return result;
    }

    @Override
    public Biome[] getBiomes(Biome[] reuse, int x, int z, int width, int height, boolean cacheFlag) {
        Biome[] result = reuse == null || reuse.length < width * height ? new Biome[width * height] : reuse;
        for (int dz = 0; dz < height; dz++) for (int dx = 0; dx < width; dx++) {
            result[dx + dz * width] = choose(x + dx, z + dz);
        }
        return result;
    }

    @Override public List<Biome> getBiomesToSpawnIn() { return spawnBiomes; }
}
