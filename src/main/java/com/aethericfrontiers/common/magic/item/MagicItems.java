package com.aethericfrontiers.common.magic.item;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.magic.IManaData;
import com.aethericfrontiers.common.magic.MagicProgression;
import com.aethericfrontiers.common.magic.MagicSpellSystem;
import com.aethericfrontiers.common.magic.ManaDataProvider;
import com.aethericfrontiers.common.magic.entity.EntityArcaneElemental;
import com.aethericfrontiers.common.magic.entity.EntityArcaneGolem;
import com.aethericfrontiers.common.magic.entity.EntityRuneGuardian;
import com.aethericfrontiers.common.magic.entity.EntityShadowWraith;
import com.aethericfrontiers.common.magic.entity.EntityVoidCreature;
import com.aethericfrontiers.common.magic.entity.EntityVoidOverlord;
import com.aethericfrontiers.common.registry.ModItems;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Single authoritative list for all magic items; each item receives one unique registry name. */
public final class MagicItems {
    private static final List<Item> ITEMS = new ArrayList<Item>();

    public static final Item ARCANE_CRYSTAL = material("arcane_crystal");
    public static final Item VOID_CRYSTAL = material("void_crystal");
    public static final Item ARCANE_FRAGMENT = material("arcane_fragment");
    public static final Item MAGIC_DUST = material("magic_dust");
    public static final Item ENCHANTED_INGOT = material("enchanted_ingot");
    public static final Item MANA_CRYSTAL = add(new ManaCrystalItem(), "mana_crystal", ModItems.MAGIC_TAB);
    public static final Item VOID_HEART = material("void_heart");
    public static final Item RUNE_SHARD = material("rune_shard");
    public static final Item PORTAL_KEY = material("portal_key");

    public static final Item[] ESSENCES = new Item[6];
    public static final Item[] ELEMENTAL_GEMS = new Item[6];
    private static final String[] ELEMENTS = {"fire", "water", "earth", "air", "light", "darkness"};
    static {
        for (int i = 0; i < ELEMENTS.length; i++) {
            ESSENCES[i] = material("essence_" + ELEMENTS[i]);
            ELEMENTAL_GEMS[i] = material("gem_" + ELEMENTS[i]);
        }
    }

    public enum StaffKind {
        ENCHANTED_WOOD("enchanted_wood_staff", 1, 0), CRYSTAL("crystal_staff", 2, 0),
        FIRE("fire_staff", 2, 1), ICE("ice_staff", 2, 2), LIGHTNING("lightning_staff", 2, 3),
        NATURE("nature_staff", 3, 4), SHADOW("shadow_staff", 4, 5), SUPREME("supreme_arcane_staff", 5, -1);
        private final String key;
        private final int tier;
        private final int affinity;
        StaffKind(String key, int tier, int affinity) { this.key = key; this.tier = tier; this.affinity = affinity; }
        public String getKey() { return key; }
        public int getTier() { return tier; }
        public int getPower() { return tier; }
        public int getAffinity() { return affinity; }
        public int getManaDiscount(MagicSpellSystem.SpellType spell) {
            if (this == SUPREME) return 4;
            int elementSpell = spell == MagicSpellSystem.SpellType.FIREBALL ? 1
                    : spell == MagicSpellSystem.SpellType.ICE_SPEAR ? 2
                    : spell == MagicSpellSystem.SpellType.LIGHTNING ? 3
                    : spell == MagicSpellSystem.SpellType.PLANT_GROWTH ? 4
                    : spell == MagicSpellSystem.SpellType.DARKNESS ? 5 : 0;
            return elementSpell != 0 && elementSpell == affinity ? 4 : 0;
        }
    }

    public static final StaffItem[] STAFFS = new StaffItem[StaffKind.values().length];
    static {
        for (StaffKind kind : StaffKind.values()) {
            STAFFS[kind.ordinal()] = add(new StaffItem(kind), kind.getKey(), ModItems.MAGIC_TAB);
        }
    }

    public static final RuneItem RUNES = add(new RuneItem(), "magic_rune", ModItems.MAGIC_TAB);
    public static final GrimoireItem[] GRIMOIRES = new GrimoireItem[5];
    static {
        for (int tier = 1; tier <= 5; tier++) {
            GRIMOIRES[tier - 1] = add(new GrimoireItem(tier), "grimoire_tier_" + tier, ModItems.MAGIC_TAB);
        }
    }

    public enum ArmorSet {
        ARCANE("arcane", 20, 1, new int[]{2, 5, 6, 2}),
        ELEMENTAL("elemental", 16, 1, new int[]{2, 5, 6, 2}),
        SHADOW("shadow", 28, 2, new int[]{2, 5, 6, 2}),
        LIGHT("light", 24, 2, new int[]{2, 5, 6, 2}),
        SUPREME("supreme_mystic", 60, 3, new int[]{3, 6, 8, 3}),
        AETHERITE("aetherite", 42, 4, new int[]{3, 6, 8, 3});
        private final String key;
        private final int manaCapacity;
        private final int manaRegeneration;
        private final ItemArmor.ArmorMaterial material;
        ArmorSet(String key, int capacity, int regeneration, int[] protection) {
            this.key = key;
            this.manaCapacity = capacity;
            this.manaRegeneration = regeneration;
            this.material = EnumHelper.addArmorMaterial("AF_" + key.toUpperCase(java.util.Locale.ROOT),
                    AethericFrontiers.MODID + ":" + key, 18, protection, 18,
                    SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, key.equals("supreme_mystic") ? 3.0F : 1.0F);
        }
        public String getKey() { return key; }
        public int getManaCapacity() { return manaCapacity; }
        public int getManaRegeneration() { return manaRegeneration; }
        public ItemArmor.ArmorMaterial getMaterial() { return material; }
    }

    private static final String[] ARMOR_PIECES = {"helmet", "chestplate", "leggings", "boots"};
    private static final net.minecraft.inventory.EntityEquipmentSlot[] ARMOR_SLOTS = {
            net.minecraft.inventory.EntityEquipmentSlot.HEAD, net.minecraft.inventory.EntityEquipmentSlot.CHEST,
            net.minecraft.inventory.EntityEquipmentSlot.LEGS, net.minecraft.inventory.EntityEquipmentSlot.FEET};
    public static final ArmorItem[][] ARMOR = new ArmorItem[ArmorSet.values().length][4];
    static {
        for (ArmorSet set : ArmorSet.values()) {
            for (int piece = 0; piece < ARMOR_PIECES.length; piece++) {
                ARMOR[set.ordinal()][piece] = add(new ArmorItem(set, piece), set.getKey() + "_" + ARMOR_PIECES[piece], ModItems.MAGIC_TAB);
            }
        }
    }

    public enum AccessoryKind { RING, AMULET, NECKLACE, TALISMAN, RELIC }
    public static final AccessoryItem[] ACCESSORIES = new AccessoryItem[AccessoryKind.values().length];
    static {
        String[] names = {"ring_of_flames", "amulet_of_vitality", "arcane_necklace", "talisman_of_warding", "relic_of_echoes"};
        for (AccessoryKind kind : AccessoryKind.values()) ACCESSORIES[kind.ordinal()] = add(new AccessoryItem(kind), names[kind.ordinal()], ModItems.MAGIC_TAB);
    }

    public static final TeleportBootsItem TELEPORT_BOOTS = add(new TeleportBootsItem(), "teleport_boots", ModItems.MAGIC_TAB);

    public static final SigilItem[] SIGILS = new SigilItem[6];
    static {
        String[] names = {"sigil_elemental", "sigil_arcane_golem", "sigil_rune_guardian", "sigil_shadow", "sigil_void", "sigil_void_overlord"};
        for (int i = 0; i < SIGILS.length; i++) SIGILS[i] = add(new SigilItem(i), names[i], ModItems.MAGIC_TAB);
    }

    private MagicItems() {}

    private static Item material(String name) { return add(new Item(), name, ModItems.MATERIALS_TAB); }

    private static <T extends Item> T add(T item, String name, CreativeTabs tab) {
        item.setRegistryName(AethericFrontiers.MODID, name)
                .setUnlocalizedName(AethericFrontiers.MODID + "." + name)
                .setCreativeTab(tab);
        ITEMS.add(item);
        return item;
    }

    public static List<Item> all() { return Collections.unmodifiableList(ITEMS); }
    public static ArmorItem armor(ArmorSet set, int piece) { return ARMOR[set.ordinal()][piece]; }
    public static int elementIndex(String element) {
        for (int i = 0; i < ELEMENTS.length; i++) if (ELEMENTS[i].equals(element)) return i;
        return -1;
    }

    public static final class ManaCrystalItem extends Item {
        private ManaCrystalItem() { setMaxStackSize(16); }
        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack used = player.getHeldItem(hand);
            if (!world.isRemote) {
                ItemStack offhand = player.getHeldItemOffhand();
                boolean chargedStaff = offhand.getItem() instanceof StaffItem
                        && StaffItem.chargeStoredMana(offhand, 40) > 0;
                int restored = 0;
                if (!chargedStaff) {
                    IManaData data = ManaDataProvider.get(player);
                    if (data != null) restored = data.addMana(40, ManaDataProvider.capacity(player));
                    if (restored > 0 && player instanceof net.minecraft.entity.player.EntityPlayerMP) {
                        com.aethericfrontiers.common.magic.MagicNetwork.sync((net.minecraft.entity.player.EntityPlayerMP) player);
                    }
                }
                if (!player.capabilities.isCreativeMode && (chargedStaff || restored > 0)) used.shrink(1);
            }
            return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, used);
        }
    }

    public static final class StaffItem extends Item {
        private final StaffKind kind;
        private StaffItem(StaffKind kind) { this.kind = kind; setMaxStackSize(1); setMaxDamage(0); }
        public StaffKind getKind() { return kind; }
        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            if (world.isRemote) return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
            if (player.isSneaking()) {
                IManaData data = ManaDataProvider.get(player);
                List<MagicSpellSystem.SpellType> available = MagicSpellSystem.availableSpells(data, kind);
                if (!available.isEmpty()) {
                    int current = stack.hasTagCompound() ? stack.getTagCompound().getInteger("SelectedSpell") : -1;
                    int next = 0;
                    for (int i = 0; i < available.size(); i++) if (available.get(i).getId() == current) next = (i + 1) % available.size();
                    MagicSpellSystem.SpellType selected = available.get(next);
                    if (!stack.hasTagCompound()) stack.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
                    stack.getTagCompound().setInteger("SelectedSpell", selected.getId());
                    player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.spell_selected",
                            new TextComponentTranslation("spell.aethericfrontiers." + selected.getKey())), true);
                } else {
                    player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.no_spells"), true);
                }
            } else {
                MagicSpellSystem.cast(player, stack, kind);
            }
            return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
        }
        public static boolean consumeStoredMana(ItemStack stack, int amount) {
            if (stack == null || stack.isEmpty() || amount <= 0 || !stack.hasTagCompound()) return false;
            int stored = stack.getTagCompound().getInteger("StoredMana");
            if (stored < amount) return false;
            stack.getTagCompound().setInteger("StoredMana", stored - amount);
            return true;
        }
        public static int chargeStoredMana(ItemStack stack, int amount) {
            if (stack == null || stack.isEmpty() || amount <= 0 || !(stack.getItem() instanceof StaffItem)) return 0;
            if (!stack.hasTagCompound()) stack.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
            int stored = stack.getTagCompound().getInteger("StoredMana");
            int accepted = Math.min(amount, 100 - Math.max(0, stored));
            stack.getTagCompound().setInteger("StoredMana", stored + accepted);
            return accepted;
        }
    }

    public static final class RuneItem extends Item {
        private RuneItem() { setHasSubtypes(true); setMaxStackSize(16); }
        @Override public String getUnlocalizedName(ItemStack stack) {
            MagicSpellSystem.SpellType spell = MagicSpellSystem.SpellType.byId(stack.getMetadata());
            return super.getUnlocalizedName() + "." + spell.getKey();
        }
        @Override public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
            if (isInCreativeTab(tab)) for (MagicSpellSystem.SpellType spell : MagicSpellSystem.SpellType.values()) items.add(new ItemStack(this, 1, spell.getId()));
        }
        @Override public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            if (!world.isRemote) {
                MagicSpellSystem.SpellType spell = MagicSpellSystem.SpellType.byId(stack.getMetadata());
                if (MagicSpellSystem.unlockSpell(player, spell) && !player.capabilities.isCreativeMode) stack.shrink(1);
            }
            return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
        }
    }

    public static final class GrimoireItem extends Item {
        private final int tier;
        private GrimoireItem(int tier) { this.tier = tier; setMaxStackSize(1); }
        public int getTier() { return tier; }
        @Override public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            if (!world.isRemote) {
                IManaData data = ManaDataProvider.get(player);
                if (data != null) {
                    data.addMagicExperience(MagicProgression.experienceForTier(tier) - data.getMagicExperience());
                    for (MagicSpellSystem.SpellType spell : MagicSpellSystem.SpellType.values()) {
                        if (spell.getTier() <= tier) data.unlock(spell.getId());
                    }
                    if (!player.capabilities.isCreativeMode) stack.shrink(1);
                    if (player instanceof net.minecraft.entity.player.EntityPlayerMP) com.aethericfrontiers.common.magic.MagicNetwork.sync((net.minecraft.entity.player.EntityPlayerMP) player);
                    player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.grimoire_learned", tier), true);
                }
            }
            return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
        }
    }

    public static final class ArmorItem extends ItemArmor {
        private final ArmorSet set;
        private final int piece;
        private ArmorItem(ArmorSet set, int piece) { super(set.getMaterial(), 0, ARMOR_SLOTS[piece]); this.set = set; this.piece = piece; setMaxStackSize(1); }
        public ArmorSet getSet() { return set; }
        public int getPiece() { return piece; }
    }

    public static final class AccessoryItem extends Item {
        private final AccessoryKind kind;
        private AccessoryItem(AccessoryKind kind) { this.kind = kind; setMaxStackSize(1); }
        public AccessoryKind getKind() { return kind; }
    }

    public static final class TeleportBootsItem extends ItemArmor {
        private TeleportBootsItem() { super(ArmorSet.ARCANE.getMaterial(), 0, net.minecraft.inventory.EntityEquipmentSlot.FEET); setMaxStackSize(1); }
    }

    public static final class SigilItem extends Item {
        private final int type;
        private SigilItem(int type) { this.type = type; setMaxStackSize(16); }
        @Override public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            if (world.isRemote) return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
            IManaData mana = ManaDataProvider.get(player);
            int cost = type == 5 ? 80 : 25;
            if (mana == null || !mana.consumeMana(cost)) {
                player.sendStatusMessage(new TextComponentTranslation("message.aethericfrontiers.not_enough_mana", cost), true);
                return new ActionResult<ItemStack>(EnumActionResult.FAIL, stack);
            }
            EntityLiving entity = createEntity(world);
            if (entity == null) {
                mana.addMana(cost, ManaDataProvider.capacity(player));
                if (player instanceof net.minecraft.entity.player.EntityPlayerMP)
                    com.aethericfrontiers.common.magic.MagicNetwork.sync((net.minecraft.entity.player.EntityPlayerMP) player);
                return new ActionResult<ItemStack>(EnumActionResult.FAIL, stack);
            }
            BlockPos spawn = player.getPosition().offset(player.getHorizontalFacing(), 2);
            entity.setPosition(spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D);
            boolean spawned = world.spawnEntity(entity);
            if (!spawned) mana.addMana(cost, ManaDataProvider.capacity(player));
            else if (!player.capabilities.isCreativeMode) stack.shrink(1);
            if (player instanceof net.minecraft.entity.player.EntityPlayerMP)
                com.aethericfrontiers.common.magic.MagicNetwork.sync((net.minecraft.entity.player.EntityPlayerMP) player);
            return new ActionResult<ItemStack>(spawned ? EnumActionResult.SUCCESS : EnumActionResult.FAIL, stack);
        }
        private EntityLiving createEntity(World world) {
            switch (type) {
                case 0: return new EntityArcaneElemental(world);
                case 1: return new EntityArcaneGolem(world);
                case 2: return new EntityRuneGuardian(world);
                case 3: return new EntityShadowWraith(world);
                case 4: return new EntityVoidCreature(world);
                case 5: return new EntityVoidOverlord(world);
                default: return null;
            }
        }
        public int getType() { return type; }
    }
}
