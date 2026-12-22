package com.aethericfrontiers.common.magic;

import com.aethericfrontiers.common.magic.block.MagicBlocks;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** Server-sent visual feedback for real arcane work; safe to load on a dedicated server. */
public final class ArcaneWorkParticles {
    private static final long MACHINE_PARTICLE_PERIOD = 5L;

    private ArcaneWorkParticles() { }

    public static void emitMachine(World world, BlockPos pos, MagicBlocks.MachineKind kind, boolean force) {
        if (!(world instanceof WorldServer)
                || (!force && world.getTotalWorldTime() % MACHINE_PARTICLE_PERIOD != 0L)) return;

        EnumParticleTypes particle = machineParticle(kind);
        ((WorldServer) world).spawnParticle(particle, false,
                pos.getX() + 0.5D, pos.getY() + 0.78D, pos.getZ() + 0.5D,
                2, 0.18D, 0.12D, 0.18D, 0.012D);
        if (kind == MagicBlocks.MachineKind.RUNE_TABLE || kind == MagicBlocks.MachineKind.ARCANE_INFUSER) {
            ((WorldServer) world).spawnParticle(EnumParticleTypes.ENCHANTMENT_TABLE, false,
                    pos.getX() + 0.5D, pos.getY() + 0.92D, pos.getZ() + 0.5D,
                    1, 0.32D, 0.08D, 0.32D, 0.015D);
        }
    }

    public static void emitAltar(World world, BlockPos pos, int essenceIndex) {
        if (!(world instanceof WorldServer) || world.getTotalWorldTime() % MACHINE_PARTICLE_PERIOD != 0L) return;
        WorldServer serverWorld = (WorldServer) world;
        serverWorld.spawnParticle(EnumParticleTypes.SPELL_WITCH, false,
                pos.getX() + 0.5D, pos.getY() + 0.86D, pos.getZ() + 0.5D,
                2, 0.3D, 0.08D, 0.3D, 0.012D);
        serverWorld.spawnParticle(EnumParticleTypes.ENCHANTMENT_TABLE, false,
                pos.getX() + 0.5D, pos.getY() + 0.95D, pos.getZ() + 0.5D,
                1, 0.45D, 0.12D, 0.45D, 0.02D);

        if (essenceIndex < 0 || essenceIndex > 5) return;
        EnumParticleTypes essenceParticle = essenceParticle(essenceIndex);
        BlockPos[] pedestals = {pos.add(2, 0, 0), pos.add(-2, 0, 0), pos.add(0, 0, 2), pos.add(0, 0, -2)};
        for (BlockPos pedestal : pedestals) {
            serverWorld.spawnParticle(essenceParticle, false,
                    pedestal.getX() + 0.5D, pedestal.getY() + 0.9D, pedestal.getZ() + 0.5D,
                    1, 0.04D, 0.06D, 0.04D, 0.006D);
        }
    }

    private static EnumParticleTypes machineParticle(MagicBlocks.MachineKind kind) {
        switch (kind) {
            case RUNE_TABLE: return EnumParticleTypes.ENCHANTMENT_TABLE;
            case MYSTIC_FORGE: return EnumParticleTypes.FLAME;
            case MANA_CONDENSER: return EnumParticleTypes.END_ROD;
            case ARCANE_INFUSER: return EnumParticleTypes.SPELL_WITCH;
            case CRYSTALLIZER: return EnumParticleTypes.CRIT_MAGIC;
            case ESSENCE_EXTRACTOR: return EnumParticleTypes.SPELL_MOB_AMBIENT;
            case MYSTIC_INCUBATOR: return EnumParticleTypes.TOWN_AURA;
            default: return EnumParticleTypes.SPELL;
        }
    }

    private static EnumParticleTypes essenceParticle(int essenceIndex) {
        switch (essenceIndex) {
            case 0: return EnumParticleTypes.FLAME;
            case 1: return EnumParticleTypes.WATER_BUBBLE;
            case 2: return EnumParticleTypes.CRIT;
            case 3: return EnumParticleTypes.CLOUD;
            case 4: return EnumParticleTypes.END_ROD;
            case 5: return EnumParticleTypes.SPELL_WITCH;
            default: return EnumParticleTypes.SPELL;
        }
    }
}
