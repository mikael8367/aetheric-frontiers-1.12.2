package com.aethericfrontiers;

import com.aethericfrontiers.common.capability.ModCapabilities;
import com.aethericfrontiers.common.gui.ModGuiHandler;
import com.aethericfrontiers.common.proxy.IProxy;
import com.aethericfrontiers.common.recipe.MachineRecipes;
import com.aethericfrontiers.common.registry.ModRecipes;
import com.aethericfrontiers.common.registry.ModRegistry;
import com.aethericfrontiers.tile.TileEntityEnergyCable;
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
        ModCapabilities.register();
        ModRegistry.registerTileEntities();
        GameRegistry.registerTileEntity(TileEntityGenerator.class, MODID + ":generator");
        GameRegistry.registerTileEntity(TileEntityEnergyCable.class, MODID + ":energy_cable");
        logger.info("{} {} pre-initialized for Minecraft 1.12.2 / Forge 14.23.5.2860", NAME, VERSION);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MachineRecipes.registerDefaults();
        ModRecipes.register();
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new ModGuiHandler());
        logger.info("{} initialized: generators, Joules cable, FE machines, arcane energy and rituals are ready", NAME);
    }
}
