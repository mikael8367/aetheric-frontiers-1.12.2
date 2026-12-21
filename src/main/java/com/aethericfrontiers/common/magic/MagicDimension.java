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
import net.minecraft.world.storage.MapStorage;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.logging.log4j.LogManager;

@Mod.EventBusSubscriber(modid = AethericFrontiers.MODID)
public final class MagicDimension {
    public static int DIMENSION_ID = -1;
    private static DimensionType TYPE;
    private static boolean registered;
    private static boolean worldIdConsistent = true;
    private MagicDimension() {}

    public static void register() {
        if (registered) return;
        int wanted = MagicConfig.magicDimensionId;
        if (DimensionManager.isDimensionRegistered(wanted)) {
            wanted = DimensionManager.getNextFreeDimId();
            MagicConfig.persistEffectiveDimensionId(wanted);
        }
        DIMENSION_ID = wanted;
        TYPE = DimensionType.register("AethericFrontiers", "_aethericfrontiers", DIMENSION_ID, MagicWorldProvider.class, false);
        DimensionManager.registerDimension(DIMENSION_ID, TYPE);
        registered = true;
        LogManager.getLogger(AethericFrontiers.MODID).info("Magic dimension registered with ID {}", DIMENSION_ID);
    }

    public static DimensionType getType() { return TYPE; }

    public static boolean isAvailable() {
        return registered && worldIdConsistent && DimensionManager.isDimensionRegistered(DIMENSION_ID);
    }

    @SubscribeEvent
    public static void onWorldLoad(WorldEvent.Load event) {
        World world = event.getWorld();
        if (world.isRemote || world.provider.getDimension() != 0 || !registered) return;

        MapStorage storage = world.getPerWorldStorage();
        MagicDimensionSaveData data = (MagicDimensionSaveData) storage.getOrLoadData(
                MagicDimensionSaveData.class, MagicDimensionSaveData.DATA_NAME);
        if (data == null) {
            data = new MagicDimensionSaveData(DIMENSION_ID);
            storage.setData(MagicDimensionSaveData.DATA_NAME, data);
        } else if (!data.isInitialized()) {
            data.setDimensionId(DIMENSION_ID);
        }

        worldIdConsistent = data.getDimensionId() == DIMENSION_ID;
        if (!worldIdConsistent) {
            LogManager.getLogger(AethericFrontiers.MODID).error(
                    "This save records magic dimension ID {}, but the current configuration registered ID {}. "
                            + "Set world.dimensionId to {} before using the arcane portal.",
                    data.getDimensionId(), DIMENSION_ID, data.getDimensionId());
        }
    }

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
