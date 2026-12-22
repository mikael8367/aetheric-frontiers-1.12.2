package com.aethericfrontiers.common.magic.block;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.magic.MagicConfig;
import com.aethericfrontiers.common.magic.MagicSpellSystem;
import com.aethericfrontiers.common.magic.ManaDataProvider;
import com.aethericfrontiers.common.magic.MagicDimension;
import com.aethericfrontiers.common.magic.item.MagicItems;
import com.aethericfrontiers.common.magic.tile.TileEntityInfusionPedestal;
import com.aethericfrontiers.common.magic.tile.TileEntityMagicMachine;
import com.aethericfrontiers.common.registry.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public final class MagicBlocks {
    public static final MagicOreBlock MAGIC_ORE = new MagicOreBlock();
    public static final MagicMachineBlock MAGIC_MACHINE = new MagicMachineBlock();
    public static final InfusionPedestalBlock INFUSION_PEDESTAL = new InfusionPedestalBlock();
    public static final ArcanePortalBlock ARCANE_PORTAL = new ArcanePortalBlock();
    private MagicBlocks() {}

    public enum OreKind implements IStringSerializable {
        ARCANE("arcane"), VOID("void"), ESSENCE("essence");
        private final String name;
        OreKind(String name) { this.name = name; }
        @Override public String getName() { return name; }
        public static OreKind byMeta(int meta) { return values()[Math.max(0, Math.min(values().length - 1, meta))]; }
    }

    public enum MachineKind implements IStringSerializable {
        RUNE_TABLE("rune_table", 4), MYSTIC_FORGE("mystic_forge", 5), MANA_CONDENSER("mana_condenser", 6),
        ARCANE_INFUSER("arcane_infuser", 7), CRYSTALLIZER("crystallizer", 8),
        ESSENCE_EXTRACTOR("essence_extractor", 9), MYSTIC_INCUBATOR("mystic_incubator", 10);
        private final String name;
        private final int guiId;
        MachineKind(String name, int guiId) { this.name = name; this.guiId = guiId; }
        @Override public String getName() { return name; }
        public int getGuiId() { return guiId; }
        public static MachineKind byMeta(int meta) { return values()[Math.max(0, Math.min(values().length - 1, meta))]; }
    }

    public static final class MagicOreBlock extends Block {
        public static final PropertyEnum<OreKind> TYPE = PropertyEnum.create("type", OreKind.class);
        private MagicOreBlock() {
            super(Material.ROCK);
            setRegistryName(AethericFrontiers.MODID, "magic_ore");
            setUnlocalizedName(AethericFrontiers.MODID + ".magic_ore");
            setCreativeTab(ModItems.MAGIC_TAB);
            setHardness(3.0F);
            setResistance(5.0F);
            setHarvestLevel("pickaxe", 2);
            setDefaultState(blockState.getBaseState().withProperty(TYPE, OreKind.ARCANE));
        }
        @Override protected net.minecraft.block.state.BlockStateContainer createBlockState() {
            return new net.minecraft.block.state.BlockStateContainer(this, TYPE);
        }
        @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(TYPE, OreKind.byMeta(meta)); }
        @Override public int getMetaFromState(IBlockState state) { return state.getValue(TYPE).ordinal(); }
        @Override public int damageDropped(IBlockState state) { return state.getValue(TYPE).ordinal(); }
        @Override public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, net.minecraft.world.IBlockAccess world,
                                       BlockPos pos, IBlockState state, int fortune) {
            int bonus = fortune <= 0 ? 0 : world instanceof net.minecraft.world.World
                    ? ((net.minecraft.world.World) world).rand.nextInt(fortune + 1) : 0;
            switch (state.getValue(TYPE)) {
                case ARCANE: drops.add(new ItemStack(MagicItems.ARCANE_CRYSTAL, 1 + bonus)); break;
                case VOID: drops.add(new ItemStack(MagicItems.VOID_CRYSTAL, 1 + bonus)); break;
                case ESSENCE:
                    drops.add(new ItemStack(MagicItems.ESSENCES[world instanceof net.minecraft.world.World
                            ? ((net.minecraft.world.World) world).rand.nextInt(6) : 0], 1 + Math.min(1, bonus)));
                    break;
            }
        }
    }

    public static final class MagicMachineBlock extends BlockContainer {
        public static final PropertyEnum<MachineKind> KIND = PropertyEnum.create("type", MachineKind.class);
        private MagicMachineBlock() {
            super(Material.IRON);
            setRegistryName(AethericFrontiers.MODID, "magic_machine");
            setUnlocalizedName(AethericFrontiers.MODID + ".magic_machine");
            setCreativeTab(ModItems.MAGIC_TAB);
            setHardness(3.5F);
            setResistance(10.0F);
            setDefaultState(blockState.getBaseState().withProperty(KIND, MachineKind.RUNE_TABLE));
        }
        @Override protected net.minecraft.block.state.BlockStateContainer createBlockState() {
            return new net.minecraft.block.state.BlockStateContainer(this, KIND);
        }
        @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(KIND, MachineKind.byMeta(meta)); }
        @Override public int getMetaFromState(IBlockState state) { return state.getValue(KIND).ordinal(); }
        @Override public TileEntity createNewTileEntity(World world, int meta) { return new TileEntityMagicMachine(MachineKind.byMeta(meta)); }
        @Override public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                                  EnumHand hand, EnumFacing face, float hitX, float hitY, float hitZ) {
            if (world.isRemote) return true;
            MachineKind kind = state.getValue(KIND);
            TileEntity tile = world.getTileEntity(pos);
            if (kind == MachineKind.MANA_CONDENSER && player.isSneaking() && tile instanceof TileEntityMagicMachine) {
                int moved = ((TileEntityMagicMachine) tile).transferManaTo(player, 40);
                if (moved <= 0) player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.condenser_empty"), true);
                return true;
            }
            player.openGui(AethericFrontiers.INSTANCE, kind.getGuiId(), world, pos.getX(), pos.getY(), pos.getZ());
            return true;
        }
    }

    public static final class InfusionPedestalBlock extends BlockContainer {
        private static final AxisAlignedBB BASE = box(0, 0, 0, 16, 2, 16);
        private static final AxisAlignedBB BAND = box(1, 2, 1, 15, 3, 15);
        private static final AxisAlignedBB SHAFT = box(5, 3, 5, 11, 11, 11);
        private static final AxisAlignedBB CROWN = box(2, 11, 2, 14, 13, 14);
        private static final AxisAlignedBB CORE = box(6, 13, 6, 10, 16, 10);
        private static final AxisAlignedBB[] CORNER_STONES = {
                box(3, 13, 3, 5, 15, 5), box(11, 13, 3, 13, 15, 5),
                box(3, 13, 11, 5, 15, 13), box(11, 13, 11, 13, 15, 13)
        };

        private InfusionPedestalBlock() {
            super(Material.ROCK);
            setRegistryName(AethericFrontiers.MODID, "infusion_pedestal");
            setUnlocalizedName(AethericFrontiers.MODID + ".infusion_pedestal");
            setCreativeTab(ModItems.MAGIC_TAB);
            setHardness(2.5F);
            setResistance(7.0F);
        }
        private static AxisAlignedBB box(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
            return new AxisAlignedBB(minX / 16.0D, minY / 16.0D, minZ / 16.0D,
                    maxX / 16.0D, maxY / 16.0D, maxZ / 16.0D);
        }
        @Override public boolean isOpaqueCube(IBlockState state) { return false; }
        @Override public boolean isFullCube(IBlockState state) { return false; }
        @Override public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos,
                                                    AxisAlignedBB entityBox, List<AxisAlignedBB> collidingBoxes,
                                                    Entity entityIn, boolean isActualState) {
            addCollisionBoxToList(pos, entityBox, collidingBoxes, BASE);
            addCollisionBoxToList(pos, entityBox, collidingBoxes, BAND);
            addCollisionBoxToList(pos, entityBox, collidingBoxes, SHAFT);
            addCollisionBoxToList(pos, entityBox, collidingBoxes, CROWN);
            addCollisionBoxToList(pos, entityBox, collidingBoxes, CORE);
            for (AxisAlignedBB cornerStone : CORNER_STONES) {
                addCollisionBoxToList(pos, entityBox, collidingBoxes, cornerStone);
            }
        }
        @Override public TileEntity createNewTileEntity(World world, int meta) { return new TileEntityInfusionPedestal(); }
        @Override public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                                  EnumHand hand, EnumFacing face, float hitX, float hitY, float hitZ) {
            if (!world.isRemote) player.openGui(AethericFrontiers.INSTANCE, 11, world, pos.getX(), pos.getY(), pos.getZ());
            return true;
        }
    }

    public static final class ArcanePortalBlock extends Block {
        private ArcanePortalBlock() {
            super(Material.PORTAL);
            setRegistryName(AethericFrontiers.MODID, "arcane_portal");
            setUnlocalizedName(AethericFrontiers.MODID + ".arcane_portal");
            setCreativeTab(ModItems.MAGIC_TAB);
            setHardness(1.0F);
            setResistance(20.0F);
            setLightLevel(0.8F);
        }
        @Override public boolean isOpaqueCube(IBlockState state) { return false; }
        @Override public boolean isFullCube(IBlockState state) { return false; }
        @Override public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random random) {
            if (!world.isRemote || random.nextInt(3) != 0) return;
            double x = pos.getX() + 0.32D + random.nextDouble() * 0.36D;
            double y = pos.getY() + 0.32D + random.nextDouble() * 0.5D;
            double z = pos.getZ() + 0.32D + random.nextDouble() * 0.36D;
            world.spawnParticle(EnumParticleTypes.PORTAL, x, y, z,
                    (random.nextDouble() - 0.5D) * 0.018D,
                    (random.nextDouble() - 0.5D) * 0.018D,
                    (random.nextDouble() - 0.5D) * 0.018D);
            if (random.nextInt(4) == 0) {
                world.spawnParticle(EnumParticleTypes.SPELL_WITCH, x, y, z, 0.0D, 0.015D, 0.0D);
            }
        }
        @Override public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                                  EnumHand hand, EnumFacing face, float hitX, float hitY, float hitZ) {
            if (world.isRemote) return true;
            if (player.dimension != MagicDimension.DIMENSION_ID && !hasPortalKey(player)) {
                player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.portal_key_required"), true);
                return true;
            }
            if (player.dimension != MagicDimension.DIMENSION_ID && !MagicDimension.isAvailable()) {
                player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.dimension_unavailable"), true);
                return true;
            }
            if (player.dimension != MagicDimension.DIMENSION_ID && player.dimension != 0) return true;
            com.aethericfrontiers.common.magic.IManaData data = ManaDataProvider.get(player);
            if (data == null || !data.consumeMana(25)) {
                player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.not_enough_mana", 25), true);
                return true;
            }
            int destination = player.dimension == MagicDimension.DIMENSION_ID ? 0 : MagicDimension.DIMENSION_ID;
            net.minecraft.entity.Entity moved = player.changeDimension(destination);
            if (moved == null) {
                data.addMana(25, ManaDataProvider.capacity(player));
                if (player instanceof net.minecraft.entity.player.EntityPlayerMP)
                    com.aethericfrontiers.common.magic.MagicNetwork.sync((net.minecraft.entity.player.EntityPlayerMP) player);
                player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.portal_travel_failed"), true);
                return true;
            }
            if (moved instanceof net.minecraft.entity.player.EntityPlayerMP)
                com.aethericfrontiers.common.magic.MagicNetwork.sync((net.minecraft.entity.player.EntityPlayerMP) moved);
            return true;
        }
        private boolean hasPortalKey(EntityPlayer player) {
            for (ItemStack stack : player.inventory.mainInventory) if (stack.getItem() == MagicItems.PORTAL_KEY) return true;
            return false;
        }
    }
}
