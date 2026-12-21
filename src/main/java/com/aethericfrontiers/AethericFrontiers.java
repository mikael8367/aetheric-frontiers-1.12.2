package com.aethericfrontiers;

import com.aethericfrontiers.block.ModBlocks;
import com.aethericfrontiers.client.GuiHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import com.aethericfrontiers.tile.TileEntityGenerator;
import com.aethericfrontiers.tile.TileEntityEnergyCable;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.apache.logging.log4j.Logger;

@Mod(modid = AethericFrontiers.MODID, name = AethericFrontiers.NAME, version = AethericFrontiers.VERSION,
     dependencies = "required-after:mekanism")
public class AethericFrontiers {
    public static final int GUI_GENERATOR = 0;
    @Mod.Instance(MODID)
    public static AethericFrontiers INSTANCE;
    public static final String MODID = "aethericfrontiers";
    public static final String NAME = "Aetheric Frontiers";
    public static final String VERSION = "0.1.0";
    private static Logger logger;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        GameRegistry.registerTileEntity(TileEntityGenerator.class, MODID + ":generator");
        GameRegistry.registerTileEntity(TileEntityEnergyCable.class, MODID + ":energy_cable");
        logger.info("{} starting; Mekanism Joules integration enabled.", NAME);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
        logger.info("{} initialized.", NAME);
    }
}
