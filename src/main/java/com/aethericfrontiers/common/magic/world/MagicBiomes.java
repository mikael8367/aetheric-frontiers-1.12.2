package com.aethericfrontiers.common.magic.world;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.magic.entity.EntityArcaneElemental;
import com.aethericfrontiers.common.magic.entity.EntityRuneGuardian;
import com.aethericfrontiers.common.magic.entity.EntityShadowWraith;
import com.aethericfrontiers.common.magic.entity.EntityVoidCreature;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = AethericFrontiers.MODID)
public final class MagicBiomes {
    public static final Biome AETHER_GROVE = new MagicBiome("aether_grove", 0.7F, 0.8F,
            Blocks.GRASS.getDefaultState(), Blocks.DIRT.getDefaultState(), 0x6DC9B0, 0x75E7D3, 0x42B8D8);
    public static final Biome CRYSTAL_REACH = new MagicBiome("crystal_reach", 0.25F, 0.2F,
            Blocks.END_STONE.getDefaultState(), Blocks.END_STONE.getDefaultState(), 0xA781E8, 0xE3A9FF, 0x5855A8);
    public static final Biome VOID_FLATS = new MagicBiome("void_flats", 0.4F, 0.0F,
            Blocks.PURPUR_BLOCK.getDefaultState(), Blocks.END_STONE.getDefaultState(), 0x342449, 0x7145A8, 0x33204B);
    private MagicBiomes() {}

    @SubscribeEvent
    public static void register(RegistryEvent.Register<Biome> event) {
        event.getRegistry().registerAll(AETHER_GROVE, CRYSTAL_REACH, VOID_FLATS);
        BiomeDictionary.addTypes(AETHER_GROVE, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.LUSH, BiomeDictionary.Type.MAGICAL);
        BiomeDictionary.addTypes(CRYSTAL_REACH, BiomeDictionary.Type.COLD, BiomeDictionary.Type.SPARSE, BiomeDictionary.Type.MAGICAL);
        BiomeDictionary.addTypes(VOID_FLATS, BiomeDictionary.Type.SPOOKY, BiomeDictionary.Type.DEAD, BiomeDictionary.Type.MAGICAL);
    }

    private static final class MagicBiome extends Biome {
        private final int grassColor;
        private final int foliageColor;
        private final int skyColor;
        MagicBiome(String name, float temperature, float rainfall, net.minecraft.block.state.IBlockState top,
                   net.minecraft.block.state.IBlockState filler, int grass, int foliage, int sky) {
            super(new BiomeProperties(name).setTemperature(temperature).setRainfall(rainfall)
                    .setBaseHeight(0.12F).setHeightVariation(0.24F).setWaterColor(0x5642B6));
            setRegistryName(new ResourceLocation(AethericFrontiers.MODID, name));
            topBlock = top;
            fillerBlock = filler;
            grassColor = grass;
            foliageColor = foliage;
            skyColor = sky;
            spawnableMonsterList.clear();
            if (name.equals("aether_grove")) {
                spawnableMonsterList.add(new SpawnListEntry(EntityArcaneElemental.class, 18, 1, 3));
            } else if (name.equals("crystal_reach")) {
                spawnableMonsterList.add(new SpawnListEntry(EntityRuneGuardian.class, 16, 1, 2));
                spawnableMonsterList.add(new SpawnListEntry(EntityArcaneElemental.class, 8, 1, 2));
            } else {
                spawnableMonsterList.add(new SpawnListEntry(EntityShadowWraith.class, 14, 1, 3));
                spawnableMonsterList.add(new SpawnListEntry(EntityVoidCreature.class, 12, 1, 2));
            }
            spawnableCreatureList.clear();
            spawnableWaterCreatureList.clear();
        }
        @Override public int getGrassColorAtPos(net.minecraft.util.math.BlockPos pos) { return grassColor; }
        @Override public int getFoliageColorAtPos(net.minecraft.util.math.BlockPos pos) { return foliageColor; }
        @Override public int getSkyColorByTemp(float temperature) { return skyColor; }
    }
}
