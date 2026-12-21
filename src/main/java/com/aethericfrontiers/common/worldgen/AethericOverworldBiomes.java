package com.aethericfrontiers.common.worldgen;

import com.aethericfrontiers.AethericFrontiers;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = AethericFrontiers.MODID)
public final class AethericOverworldBiomes {
    public static final Biome AETHERIC_FOREST = new AethericBiome(
            "aetheric_forest", 0.78F, 0.88F, Blocks.GRASS.getDefaultState(),
            Blocks.DIRT.getDefaultState(), 0.18F, 0.28F, 0x65B987, 0x5BCB8C, 0x75BFE8);
    public static final Biome CRYSTAL_HIGHLANDS = new AethericBiome(
            "crystal_highlands", 0.12F, 0.25F, Blocks.GRASS.getDefaultState(),
            Blocks.STONE.getDefaultState(), 1.25F, 0.48F, 0x91AFC9, 0xB5D5E8, 0xA6C9F0);
    public static final Biome ASHEN_WASTES = new AethericBiome(
            "ashen_wastes", 1.65F, 0.0F, Blocks.RED_SAND.getDefaultState(),
            Blocks.HARDENED_CLAY.getDefaultState(), 0.08F, 0.16F, 0xA98975, 0x8D7166, 0xC58C72);

    private static boolean addedToOverworld;

    private AethericOverworldBiomes() { }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<Biome> event) {
        event.getRegistry().registerAll(AETHERIC_FOREST, CRYSTAL_HIGHLANDS, ASHEN_WASTES);
        BiomeDictionary.addTypes(AETHERIC_FOREST, BiomeDictionary.Type.FOREST,
                BiomeDictionary.Type.LUSH, BiomeDictionary.Type.MAGICAL);
        BiomeDictionary.addTypes(CRYSTAL_HIGHLANDS, BiomeDictionary.Type.COLD,
                BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.SPARSE);
        BiomeDictionary.addTypes(ASHEN_WASTES, BiomeDictionary.Type.HOT,
                BiomeDictionary.Type.DRY, BiomeDictionary.Type.DEAD);
    }

    public static void registerOverworldBiomes() {
        if (addedToOverworld) return;
        BiomeManager.addBiome(BiomeManager.BiomeType.WARM,
                new BiomeManager.BiomeEntry(AETHERIC_FOREST, 7));
        BiomeManager.addBiome(BiomeManager.BiomeType.COOL,
                new BiomeManager.BiomeEntry(CRYSTAL_HIGHLANDS, 6));
        BiomeManager.addBiome(BiomeManager.BiomeType.WARM,
                new BiomeManager.BiomeEntry(ASHEN_WASTES, 4));
        BiomeManager.addSpawnBiome(AETHERIC_FOREST);
        BiomeManager.addSpawnBiome(CRYSTAL_HIGHLANDS);
        BiomeManager.addSpawnBiome(ASHEN_WASTES);
        addedToOverworld = true;
    }

    private static final class AethericBiome extends Biome {
        private final int grassColor;
        private final int foliageColor;
        private final int skyColor;

        private AethericBiome(String name, float temperature, float rainfall,
                              net.minecraft.block.state.IBlockState top,
                              net.minecraft.block.state.IBlockState filler,
                              float baseHeight, float heightVariation,
                              int grassColor, int foliageColor, int skyColor) {
            super(new BiomeProperties(name).setTemperature(temperature).setRainfall(rainfall)
                    .setBaseHeight(baseHeight).setHeightVariation(heightVariation)
                    .setWaterColor(0x5D9BAA));
            setRegistryName(new ResourceLocation(AethericFrontiers.MODID, name));
            topBlock = top;
            fillerBlock = filler;
            this.grassColor = grassColor;
            this.foliageColor = foliageColor;
            this.skyColor = skyColor;
            if ("aetheric_forest".equals(name)) {
                decorator.treesPerChunk = 6;
                decorator.grassPerChunk = 9;
                decorator.flowersPerChunk = 3;
            } else if ("crystal_highlands".equals(name)) {
                decorator.treesPerChunk = 1;
                decorator.grassPerChunk = 2;
                decorator.flowersPerChunk = 1;
            } else {
                decorator.treesPerChunk = 0;
                decorator.grassPerChunk = 0;
                decorator.deadBushPerChunk = 4;
                decorator.cactiPerChunk = 2;
            }
        }

        @Override public int getGrassColorAtPos(net.minecraft.util.math.BlockPos pos) { return grassColor; }
        @Override public int getFoliageColorAtPos(net.minecraft.util.math.BlockPos pos) { return foliageColor; }
        @Override public int getSkyColorByTemp(float temperature) { return skyColor; }
    }
}
