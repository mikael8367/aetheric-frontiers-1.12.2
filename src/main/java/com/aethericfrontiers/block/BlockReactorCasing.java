package com.aethericfrontiers.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.creative.ModCreativeTabs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockReactorCasing extends Block {
    public BlockReactorCasing() {
        super(Material.IRON);
        setRegistryName(AethericFrontiers.MODID, "reactor_casing");
        setUnlocalizedName(AethericFrontiers.MODID + ".reactor_casing");
        setHardness(5.0F);
        setResistance(30.0F);
        setCreativeTab(ModCreativeTabs.TECHNOLOGY);
    }
}
