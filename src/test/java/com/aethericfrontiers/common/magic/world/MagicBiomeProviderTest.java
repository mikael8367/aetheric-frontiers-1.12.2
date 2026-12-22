package com.aethericfrontiers.common.magic.world;

import com.aethericfrontiers.common.magic.world.MagicBiomes;
import com.aethericfrontiers.testutil.MinecraftTestBootstrap;
import net.minecraft.world.biome.Biome;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class MagicBiomeProviderTest {
    @BeforeClass
    public static void bootstrapMinecraft() {
        MinecraftTestBootstrap.bootstrap();
    }

    @Test
    public void emberExpanseUsesANewRegistryName() {
        assertNotNull(MagicBiomes.EMBER_EXPANSE.getRegistryName());
        assertEquals("aethericfrontiers:ember_expanse",
                MagicBiomes.EMBER_EXPANSE.getRegistryName().toString());
    }

    @Test
    public void legacyBiomeSelectionIsPreservedOutsideNewRegions() {
        int emberRegions = 0;
        for (long seed = -8; seed <= 8; seed++) {
            for (int regionX = -48; regionX <= 48; regionX++) {
                for (int regionZ = -48; regionZ <= 48; regionZ++) {
                    int x = regionX * 192 + 96;
                    int z = regionZ * 192 + 96;
                    Biome selected = MagicBiomeProvider.selectBiome(seed, x, z);
                    if (selected == MagicBiomes.EMBER_EXPANSE) {
                        emberRegions++;
                    } else {
                        assertSame(MagicBiomeProvider.selectLegacyBiome(seed, x, z), selected);
                    }
                }
            }
        }
        assertTrue("the new biome should be selected for a nonzero subset of regions", emberRegions > 0);
        assertSame(MagicBiomes.AETHER_GROVE, MagicBiomeProvider.selectLegacyBiome(0L, 0, 0));
    }
}
