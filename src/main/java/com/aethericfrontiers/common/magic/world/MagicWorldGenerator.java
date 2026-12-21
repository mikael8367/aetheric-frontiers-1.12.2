package com.aethericfrontiers.common.magic.world;

import com.aethericfrontiers.common.magic.MagicConfig;
import com.aethericfrontiers.common.magic.MagicDimension;
import com.aethericfrontiers.common.magic.item.MagicItems;
import com.aethericfrontiers.common.magic.block.MagicBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.registry.GameRegistry;
import java.util.Random;

public final class MagicWorldGenerator implements IWorldGenerator {
    private static final WorldGenerator ARCANE_ORE = new WorldGenMinable(MagicBlocks.MAGIC_ORE.getDefaultState()
            .withProperty(MagicBlocks.MagicOreBlock.TYPE, MagicBlocks.OreKind.ARCANE), 7);
    private static final WorldGenerator VOID_ORE = new WorldGenMinable(MagicBlocks.MAGIC_ORE.getDefaultState()
            .withProperty(MagicBlocks.MagicOreBlock.TYPE, MagicBlocks.OreKind.VOID), 5);
    private static final WorldGenerator ESSENCE_ORE = new WorldGenMinable(MagicBlocks.MAGIC_ORE.getDefaultState()
            .withProperty(MagicBlocks.MagicOreBlock.TYPE, MagicBlocks.OreKind.ESSENCE), 6);
    private static boolean registered;

    public static void register() {
        if (registered) return;
        GameRegistry.registerWorldGenerator(new MagicWorldGenerator(), 4);
        registered = true;
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator generator, IChunkProvider provider) {
        int dimension = world.provider.getDimension();
        if (dimension != 0 && dimension != MagicDimension.DIMENSION_ID) return;
        int scale = Math.max(0, Math.min(300, MagicConfig.oreVeinMultiplier));
        generateVeins(ARCANE_ORE, world, random, chunkX, chunkZ, 8 * scale / 100, 8, 48);
        generateVeins(VOID_ORE, world, random, chunkX, chunkZ, 3 * scale / 100, 4, 24);
        generateVeins(ESSENCE_ORE, world, random, chunkX, chunkZ, 4 * scale / 100, 18, 78);
        if (dimension == MagicDimension.DIMENSION_ID) {
            generateVeins(VOID_ORE, world, random, chunkX, chunkZ, 4 * scale / 100, 8, 52);
            generateVeins(ESSENCE_ORE, world, random, chunkX, chunkZ, 6 * scale / 100, 12, 96);
        }
        if (MagicConfig.enableMagicStructures && random.nextInt(dimension == 0 ? 340 : 120) == 0) {
            int type = random.nextInt(5);
            int radius = type == 2 ? 4 : 3;
            int x = chunkX * 16 + radius + random.nextInt(16 - radius * 2);
            int z = chunkZ * 16 + radius + random.nextInt(16 - radius * 2);
            BlockPos surface = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));
            if (type == 4 && dimension == 0) generateDungeon(world, random, surface.down(5));
            else generateSurfaceStructure(world, random, surface, type);
        }
    }

    private void generateVeins(WorldGenerator feature, World world, Random random, int chunkX, int chunkZ,
                               int attempts, int minimumY, int maximumY) {
        for (int i = 0; i < attempts; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = minimumY + random.nextInt(Math.max(1, maximumY - minimumY));
            int z = chunkZ * 16 + random.nextInt(16);
            feature.generate(world, random, new BlockPos(x, y, z));
        }
    }

    private void generateSurfaceStructure(World world, Random random, BlockPos surface, int type) {
        if (surface.getY() < 60 || surface.getY() > 120) return;
        BlockPos base = surface.down();
        IBlockState material = type == 2 ? Blocks.PRISMARINE.getDefaultState()
                : world.provider.getDimension() == MagicDimension.DIMENSION_ID ? Blocks.PURPUR_BLOCK.getDefaultState()
                : Blocks.STONEBRICK.getDefaultState();
        int radius = type == 0 ? 3 : type == 2 ? 4 : 3;
        int height = type == 0 ? 7 : type == 2 ? 4 : 1;
        if (!canGenerateSurface(world, surface, radius, height)) return;
        if (type == 0) { // Wizard tower
            for (int y = 0; y < 8; y++) for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                boolean wall = Math.abs(dx) == radius || Math.abs(dz) == radius;
                if (wall || y == 0) world.setBlockState(base.up(y).add(dx, 0, dz), material, 2);
                else if (y < 7) world.setBlockToAir(base.up(y).add(dx, 0, dz));
            }
            world.setBlockToAir(base.up(1));
            placeLootChest(world, base.up(2).add(1, 0, 1), random);
        } else if (type == 1) { // Arcane ruins
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                if (Math.abs(dx) == radius && Math.abs(dz) == radius && random.nextBoolean()) continue;
                if (Math.abs(dx) == radius || Math.abs(dz) == radius || (dx == 0 && dz == 0))
                    world.setBlockState(base.add(dx, 0, dz), typeBlock(material), 2);
                if (Math.abs(dx) == radius && Math.abs(dz) < radius && random.nextInt(3) == 0)
                    world.setBlockState(base.up(1).add(dx, 0, dz), material, 2);
            }
            placeLootChest(world, base.up().add(0, 0, 0), random);
        } else if (type == 2) { // Elemental temple
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                world.setBlockState(base.add(dx, 0, dz), material, 2);
                if (Math.abs(dx) == radius && Math.abs(dz) == radius)
                    for (int y = 1; y <= 4; y++) world.setBlockState(base.up(y).add(dx, 0, dz), Blocks.PRISMARINE.getStateFromMeta(1), 2);
            }
            world.setBlockState(base.up().add(0, 0, 0), MagicBlocks.INFUSION_PEDESTAL.getDefaultState(), 2);
            placeLootChest(world, base.up().add(2, 0, 0), random);
        } else if (type == 3) { // Sanctuary
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz <= radius * radius) world.setBlockState(base.add(dx, 0, dz), Blocks.MOSSY_COBBLESTONE.getDefaultState(), 2);
            }
            world.setBlockState(base.up(), Blocks.GLOWSTONE.getDefaultState(), 2);
            for (EnumFacing facing : new EnumFacing[]{EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST})
                world.setBlockState(base.up().offset(facing, radius), Blocks.GLOWSTONE.getDefaultState(), 2);
            placeLootChest(world, base.up().add(0, 0, 2), random);
        } else { // Above-ground mystic dungeon entrance
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                if (Math.abs(dx) == radius || Math.abs(dz) == radius) world.setBlockState(base.add(dx, 0, dz), Blocks.MOSSY_COBBLESTONE.getDefaultState(), 2);
            }
            placeLootChest(world, base.up().add(0, 0, 0), random);
        }
    }

    private IBlockState typeBlock(IBlockState original) { return original; }

    private boolean canGenerateSurface(World world, BlockPos surface, int radius, int height) {
        BlockPos base = surface.down();
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            BlockPos floor = base.add(dx, 0, dz);
            if (!world.isBlockLoaded(floor) || world.getTileEntity(floor) != null
                    || !isNaturalSurfaceBlock(world.getBlockState(floor).getBlock())) return false;
            for (int y = 1; y <= height; y++) {
                BlockPos above = base.up(y).add(dx, 0, dz);
                if (!world.isBlockLoaded(above) || world.getTileEntity(above) != null) return false;
                IBlockState state = world.getBlockState(above);
                if (!world.isAirBlock(above) && !state.getBlock().isReplaceable(world, above)) return false;
            }
        }
        return true;
    }

    private boolean isNaturalSurfaceBlock(Block block) {
        return block == Blocks.GRASS || block == Blocks.DIRT
                || block == Blocks.STONE || block == Blocks.SAND || block == Blocks.GRAVEL
                || block == Blocks.MYCELIUM || block == Blocks.SANDSTONE;
    }

    private void generateDungeon(World world, Random random, BlockPos origin) {
        if (origin.getY() < 8 || !canGenerateDungeon(world, origin)) return;
        IBlockState brick = Blocks.MOSSY_COBBLESTONE.getDefaultState();
        for (int y = 0; y < 4; y++) for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;
            if (wall || y == 0 || y == 3) world.setBlockState(origin.up(y).add(dx, 0, dz), brick, 2);
            else world.setBlockToAir(origin.up(y).add(dx, 0, dz));
        }
        world.setBlockToAir(origin.up(1));
        placeLootChest(world, origin.up().add(2, 0, 0), random);
        BlockPos mobSpawn = origin.up();
        if (world.isAirBlock(mobSpawn)) {
            world.setBlockState(mobSpawn, Blocks.MOB_SPAWNER.getDefaultState(), 2);
            TileEntity spawnerTile = world.getTileEntity(mobSpawn);
            if (spawnerTile instanceof TileEntityMobSpawner) {
                ((TileEntityMobSpawner) spawnerTile).getSpawnerBaseLogic()
                        .setEntityId(new ResourceLocation("aethericfrontiers", "void_creature"));
            }
        }
    }

    private boolean canGenerateDungeon(World world, BlockPos origin) {
        for (int y = 0; y <= 3; y++) for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            BlockPos pos = origin.up(y).add(dx, 0, dz);
            if (!world.isBlockLoaded(pos) || world.getTileEntity(pos) != null) return false;
            Block block = world.getBlockState(pos).getBlock();
            if (y == 0 || y == 3) {
                if (!isNaturalDungeonBlock(block)) return false;
            } else if (block != Blocks.AIR && !isNaturalDungeonBlock(block)) return false;
        }
        return true;
    }

    private boolean isNaturalDungeonBlock(Block block) {
        return block == Blocks.STONE || block == Blocks.DIRT || block == Blocks.GRAVEL;
    }

    private void placeLootChest(World world, BlockPos pos, Random random) {
        if (!world.isBlockLoaded(pos) || world.getTileEntity(pos) != null) return;
        IBlockState current = world.getBlockState(pos);
        if (!world.isAirBlock(pos) && !current.getBlock().isReplaceable(world, pos)) return;
        if (!world.setBlockState(pos, Blocks.CHEST.getDefaultState(), 2)) return;
        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof TileEntityChest)) return;
        TileEntityChest chest = (TileEntityChest) tile;
        ItemStack[] loot = {new ItemStack(MagicItems.ARCANE_FRAGMENT, 2 + random.nextInt(3)),
                new ItemStack(MagicItems.MAGIC_DUST, 2 + random.nextInt(3)),
                new ItemStack(MagicItems.ESSENCES[random.nextInt(6)]),
                new ItemStack(MagicItems.RUNE_SHARD), new ItemStack(MagicItems.VOID_CRYSTAL)};
        int nextSlot = random.nextInt(chest.getSizeInventory());
        for (ItemStack stack : loot) {
            for (int offset = 0; offset < chest.getSizeInventory(); offset++) {
                int slot = (nextSlot + offset) % chest.getSizeInventory();
                if (!chest.getStackInSlot(slot).isEmpty()) continue;
                chest.setInventorySlotContents(slot, stack);
                nextSlot = (slot + 1) % chest.getSizeInventory();
                break;
            }
        }
        chest.markDirty();
    }
}
