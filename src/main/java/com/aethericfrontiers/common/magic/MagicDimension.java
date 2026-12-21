package com.aethericfrontiers.common.magic;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.magic.world.MagicBiomeProvider;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.ChunkGeneratorOverworld;
import net.minecraftforge.common.DimensionManager;
import org.apache.logging.log4j.LogManager;

public final class MagicDimension {
    public static int DIMENSION_ID = -1;
    private static DimensionType TYPE;
    private static boolean registered;
    private MagicDimension() {}

    public static void register() {
        if (registered) return;
        int wanted = MagicConfig.magicDimensionId;
        if (DimensionManager.isDimensionRegistered(wanted)) wanted = DimensionManager.getNextFreeDimId();
        DIMENSION_ID = wanted;
        TYPE = DimensionType.register("AethericFrontiers", "_aethericfrontiers", DIMENSION_ID, MagicWorldProvider.class, false);
        DimensionManager.registerDimension(DIMENSION_ID, TYPE);
        registered = true;
        LogManager.getLogger(AethericFrontiers.MODID).info("Magic dimension registered with ID {}", DIMENSION_ID);
    }

    public static DimensionType getType() { return TYPE; }

    public static final class MagicWorldProvider extends WorldProviderSurface {
        @Override public void init() {
            super.init();
            biomeProvider = new MagicBiomeProvider(world.getWorldInfo());
            hasSkyLight = true;
        }
        @Override public IChunkGenerator createChunkGenerator() {
            return new ChunkGeneratorOverworld(world, world.getSeed(), false, world.getWorldInfo().getGeneratorOptions());
        }
        @Override public DimensionType getDimensionType() { return TYPE == null ? DimensionType.OVERWORLD : TYPE; }
        @Override public Vec3d getSkyColor(net.minecraft.entity.Entity cameraEntity, float partialTicks) {
            return new Vec3d(0.36D, 0.28D, 0.62D);
        }
        @Override public boolean isSurfaceWorld() { return true; }
        @Override public float getCloudHeight() { return 128.0F; }
        @Override public boolean canRespawnHere() { return true; }
    }
}
