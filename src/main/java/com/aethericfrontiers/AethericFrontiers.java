package com.aethericfrontiers;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.Logger;

@Mod(modid = AethericFrontiers.MODID, name = AethericFrontiers.NAME, version = AethericFrontiers.VERSION)
public class AethericFrontiers {
    public static final String MODID = "aethericfrontiers";
    public static final String NAME = "Aetheric Frontiers";
    public static final String VERSION = "0.1.0";

    private static Logger logger;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        logger.info("{} starting", NAME);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        logger.info("{} initialized", NAME);
    }
}
