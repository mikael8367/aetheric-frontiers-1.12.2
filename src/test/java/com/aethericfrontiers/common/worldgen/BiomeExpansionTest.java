package com.aethericfrontiers.common.worldgen;

import com.aethericfrontiers.common.magic.world.MagicBiomes;
import com.aethericfrontiers.testutil.MinecraftTestBootstrap;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class BiomeExpansionTest {
    @BeforeClass
    public static void bootstrapMinecraft() {
        MinecraftTestBootstrap.bootstrap();
    }

    @Test
    public void existingOverworldAndMagicBiomeIdsRemainStable() {
        assertEquals("aethericfrontiers:aetheric_forest", AethericOverworldBiomes.AETHERIC_FOREST.getRegistryName().toString());
        assertEquals("aethericfrontiers:crystal_highlands", AethericOverworldBiomes.CRYSTAL_HIGHLANDS.getRegistryName().toString());
        assertEquals("aethericfrontiers:ashen_wastes", AethericOverworldBiomes.ASHEN_WASTES.getRegistryName().toString());
        assertEquals("aethericfrontiers:aether_grove", MagicBiomes.AETHER_GROVE.getRegistryName().toString());
        assertEquals("aethericfrontiers:crystal_reach", MagicBiomes.CRYSTAL_REACH.getRegistryName().toString());
        assertEquals("aethericfrontiers:void_flats", MagicBiomes.VOID_FLATS.getRegistryName().toString());
    }

    @Test
    public void newBiomesHaveUniqueModRegistryNames() {
        assertNotNull(AethericOverworldBiomes.AETHERIC_MARSH.getRegistryName());
        assertNotNull(MagicBiomes.EMBER_EXPANSE.getRegistryName());
        assertEquals("aethericfrontiers:aetheric_marsh", AethericOverworldBiomes.AETHERIC_MARSH.getRegistryName().toString());
        assertEquals("aethericfrontiers:ember_expanse", MagicBiomes.EMBER_EXPANSE.getRegistryName().toString());
    }
}
