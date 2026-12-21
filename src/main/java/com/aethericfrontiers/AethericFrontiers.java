package com.aethericfrontiers;

import com.aethericfrontiers.common.capability.ModCapabilities;
import com.aethericfrontiers.common.gui.ModGuiHandler;
import com.aethericfrontiers.common.magic.MagicConfig;
import com.aethericfrontiers.common.magic.MagicDimension;
import com.aethericfrontiers.common.magic.MagicNetwork;
import com.aethericfrontiers.common.magic.MagicRegistry;
import com.aethericfrontiers.common.magic.ManaDataProvider;
import com.aethericfrontiers.common.magic.MagicMachineRecipes;
import com.aethericfrontiers.common.magic.entity.MagicEntityRegistry;
import com.aethericfrontiers.common.magic.world.MagicWorldGenerator;
import com.aethericfrontiers.common.worldgen.AethericOverworldBiomes;
import com.aethericfrontiers.common.worldgen.WorldGenAethericOres;
import com.aethericfrontiers.common.worldgen.WorldGenAethericStructures;
import com.aethericfrontiers.common.proxy.IProxy;
import com.aethericfrontiers.common.recipe.MachineRecipes;
import com.aethericfrontiers.common.registry.ModRecipes;
import com.aethericfrontiers.common.registry.ModRegistry;
import com.aethericfrontiers.common.registry.MagicRecipes;
import com.aethericfrontiers.tile.TileEntityEnergyCable;
import com.aethericfrontiers.tile.TileEntityItemPipe;
import com.aethericfrontiers.tile.TileEntityFluidPipe;
import com.aethericfrontiers.tile.TileEntityGenerator;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.apache.logging.log4j.Logger;

@Mod(modid = AethericFrontiers.MODID, name = AethericFrontiers.NAME, version = AethericFrontiers.VERSION,
        dependencies = "required-after:mekanism@[1.12.2-9.8.3.390,1.12.2-9.8.4)")
public class AethericFrontiers {
    public static final String MODID = "aethericfrontiers";
    public static final String NAME = "Aetheric Frontiers";
    public static final String VERSION = "0.1.0";
    public static final int GUI_GENERATOR = 0;

    @Mod.Instance(MODID)
    public static AethericFrontiers INSTANCE;

    @Mod.Instance(MODID)
    public static AethericFrontiers instance;

    @SidedProxy(clientSide = "com.aethericfrontiers.client.ClientProxy",
            serverSide = "com.aethericfrontiers.common.proxy.CommonProxy")
    public static IProxy proxy;

    private static Logger logger;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        MagicConfig.load(event.getModConfigurationDirectory());
        ManaDataProvider.register();
        ModCapabilities.register();
        MagicNetwork.register();
        ModRegistry.registerTileEntities();
        MagicRegistry.registerTileEntities();
        MagicEntityRegistry.register();
        MagicDimension.register();
        MagicWorldGenerator.register();
        GameRegistry.registerWorldGenerator(new WorldGenAethericOres(), 2);
        GameRegistry.registerWorldGenerator(new WorldGenAethericStructures(), 3);
        GameRegistry.registerTileEntity(TileEntityGenerator.class, MODID + ":generator");
        GameRegistry.registerTileEntity(TileEntityEnergyCable.class, MODID + ":energy_cable");
        GameRegistry.registerTileEntity(TileEntityItemPipe.class, MODID + ":item_pipe");
        GameRegistry.registerTileEntity(TileEntityFluidPipe.class, MODID + ":fluid_pipe");
        proxy.registerMagicRenderers();
        logger.info("{} {} pre-initialized for Minecraft 1.12.2 / Forge 14.23.5.2860", NAME, VERSION);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        AethericOverworldBiomes.registerOverworldBiomes();
        MachineRecipes.registerDefaults();
        MagicMachineRecipes.registerDefaults();
        ModRecipes.register();
        MagicRecipes.register();
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new ModGuiHandler());
        logger.info("{} initialized: generators, tiered Joules cables, item/fluid pipes, FE machines, arcane energy and rituals are ready", NAME);
    }
}
