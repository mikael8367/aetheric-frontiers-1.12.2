package com.aethericfrontiers.testutil;

import net.minecraft.init.Bootstrap;

/** Ensures vanilla registries are ready before tests touch static Minecraft blocks or biomes. */
public final class MinecraftTestBootstrap {
    private static boolean bootstrapped;

    private MinecraftTestBootstrap() { }

    public static synchronized void bootstrap() {
        if (bootstrapped) return;
        Bootstrap.register();
        bootstrapped = true;
    }
}
