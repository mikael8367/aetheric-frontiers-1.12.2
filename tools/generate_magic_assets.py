#!/usr/bin/env python3
"""Generate deterministic 16x16 pixel-art textures and Minecraft 1.12.2 model JSON."""
from pathlib import Path
from hashlib import sha256
from PIL import Image, ImageDraw
import json

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/aethericfrontiers"
SPELLS = ["fireball", "ice_spear", "lightning", "arcane_bolt", "shield", "teleport", "heal",
          "night_vision", "arcane_explosion", "summon", "water_manipulation", "plant_growth",
          "protection", "light", "darkness"]
ELEMENTS = ["fire", "water", "earth", "air", "light", "darkness"]
STAFFS = ["enchanted_wood_staff", "crystal_staff", "fire_staff", "ice_staff", "lightning_staff",
          "nature_staff", "shadow_staff", "supreme_arcane_staff"]
ARMOR = [f"{s}_{p}" for s in ["arcane", "elemental", "shadow", "light", "supreme_mystic"]
         for p in ["helmet", "chestplate", "leggings", "boots"]]
ACCESSORIES = ["ring_of_flames", "amulet_of_vitality", "arcane_necklace", "talisman_of_warding", "relic_of_echoes"]
SIGILS = ["sigil_elemental", "sigil_arcane_golem", "sigil_rune_guardian", "sigil_shadow", "sigil_void", "sigil_void_overlord"]
MATERIALS = ["arcane_crystal", "void_crystal", "arcane_fragment", "magic_dust", "enchanted_ingot",
             "mana_crystal", "void_heart", "rune_shard", "portal_key"]
ITEMS = MATERIALS + [f"essence_{e}" for e in ELEMENTS] + [f"gem_{e}" for e in ELEMENTS] + STAFFS \
        + [f"grimoire_tier_{n}" for n in range(1, 6)] + ARMOR + ACCESSORIES + ["teleport_boots"] + SIGILS
ORE_KINDS = ["arcane", "void", "essence"]
MACHINE_KINDS = ["rune_table", "mystic_forge", "mana_condenser", "arcane_infuser", "crystallizer",
                 "essence_extractor", "mystic_incubator"]
ENTITY_TEXTURES = ["arcane_elemental", "arcane_golem", "rune_guardian", "shadow_wraith", "void_creature",
                   "void_overlord", "arcane_familiar"]

PALETTES = {
    "fire": ((232, 82, 34), (255, 194, 67), (112, 31, 36)),
    "water": ((58, 143, 223), (163, 232, 255), (33, 65, 132)),
    "earth": ((117, 157, 77), (209, 190, 108), (54, 78, 54)),
    "air": ((117, 219, 222), (228, 255, 255), (54, 116, 147)),
    "light": ((246, 211, 93), (255, 250, 196), (143, 96, 47)),
    "darkness": ((106, 64, 153), (197, 135, 245), (38, 23, 66)),
    "arcane": ((73, 190, 207), (184, 255, 242), (31, 70, 111)),
    "void": ((75, 43, 112), (171, 91, 208), (24, 17, 39)),
    "shadow": ((84, 72, 132), (180, 157, 225), (25, 24, 51)),
    "supreme": ((218, 159, 67), (255, 234, 138), (100, 47, 91)),
    "nature": ((76, 157, 95), (176, 224, 126), (37, 85, 68)),
    "neutral": ((132, 142, 155), (222, 231, 238), (51, 57, 73)),
}

def palette(name):
    low = name.lower()
    if "rune_table" in low: return PALETTES["arcane"]
    if "mystic_forge" in low: return PALETTES["supreme"]
    if "mana_condenser" in low: return PALETTES["water"]
    if "arcane_infuser" in low: return PALETTES["light"]
    if "crystallizer" in low: return PALETTES["arcane"]
    if "essence_extractor" in low: return PALETTES["earth"]
    if "mystic_incubator" in low: return PALETTES["nature"]
    for key in ["supreme", "darkness", "shadow", "void", "arcane", "fire", "water", "earth", "air", "light", "nature"]:
        if key in low:
            return PALETTES[key]
    return PALETTES["neutral"]

def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")

def icon(name):
    base, hi, dark = palette(name)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if name.startswith("enchanted_ingot"):
        d.polygon([(2, 5), (5, 2), (14, 4), (13, 12), (10, 14), (2, 11)], fill=base, outline=dark)
        d.line((4, 5, 11, 6), fill=hi, width=2); d.point((6, 9), fill=hi)
    elif "dust" in name or "fragment" in name or "shard" in name:
        pts = [(3, 11), (5, 6), (7, 9), (9, 3), (12, 8), (14, 10), (11, 13), (7, 12), (4, 14)]
        d.polygon(pts, fill=base, outline=dark)
        for p in [(5, 8), (9, 6), (11, 10)]: d.point(p, fill=hi)
    elif "heart" in name:
        d.polygon([(8, 14), (2, 8), (2, 5), (4, 3), (7, 3), (8, 5), (10, 3), (13, 3), (15, 6), (14, 9)], fill=base, outline=dark)
        d.point((5, 5), fill=hi); d.point((11, 6), fill=hi)
    elif "portal_key" in name:
        d.ellipse((2, 2, 9, 9), outline=hi, width=2); d.line((8, 8, 14, 14), fill=base, width=3)
        d.line((11, 11, 11, 14), fill=hi, width=2); d.point((8, 4), fill=hi)
    elif "rune" in name or name.startswith("magic_rune") or name.startswith("sigil"):
        d.polygon([(8, 1), (14, 5), (13, 12), (8, 15), (2, 11), (2, 5)], outline=hi, fill=(base[0], base[1], base[2], 180))
        d.line((4, 11, 8, 4, 12, 11), fill=hi, width=1); d.line((5, 8, 11, 8), fill=dark, width=1)
        d.point((8, 8), fill=(255, 255, 255, 255))
    elif "staff" in name:
        d.line((3, 14, 11, 3), fill=dark, width=4); d.line((4, 13, 11, 3), fill=base, width=2)
        d.polygon([(11, 1), (14, 3), (13, 7), (10, 6), (9, 3)], fill=hi, outline=dark)
        d.point((11, 3), fill=(255, 255, 255, 255))
    elif "grimoire" in name:
        d.rectangle((3, 1, 13, 14), fill=base, outline=dark); d.rectangle((2, 2, 5, 14), fill=dark)
        d.line((7, 4, 11, 4), fill=hi); d.line((7, 7, 12, 7), fill=hi); d.line((7, 10, 10, 10), fill=hi)
        d.polygon([(8, 5), (10, 7), (8, 9), (6, 7)], outline=hi)
    elif "helmet" in name or "chestplate" in name or "leggings" in name or "boots" in name or "teleport_boots" in name:
        if "helmet" in name:
            d.polygon([(3, 12), (3, 6), (5, 3), (11, 2), (14, 6), (13, 13), (9, 11), (6, 13)], fill=base, outline=dark)
            d.line((5, 7, 12, 7), fill=hi, width=2); d.point((6, 9), fill=dark); d.point((11, 9), fill=dark)
        elif "boots" in name:
            d.polygon([(3, 2), (7, 2), (7, 10), (13, 11), (13, 14), (3, 14)], fill=base, outline=dark)
            d.line((4, 11, 11, 11), fill=hi)
        elif "leggings" in name:
            d.polygon([(3, 2), (13, 2), (12, 7), (10, 14), (7, 14), (7, 8), (5, 14), (2, 14)], fill=base, outline=dark)
            d.line((8, 4, 8, 10), fill=hi)
        else:
            d.polygon([(4, 2), (7, 4), (9, 4), (12, 2), (15, 5), (12, 8), (12, 14), (4, 14), (4, 8), (1, 5)], fill=base, outline=dark)
            d.line((8, 5, 8, 12), fill=hi); d.point((8, 7), fill=(255, 255, 255, 255))
    elif any(k in name for k in ["ring", "amulet", "necklace", "talisman", "relic"]):
        d.ellipse((3, 2, 13, 12), outline=base, width=3); d.ellipse((6, 5, 10, 9), fill=(0, 0, 0, 0), outline=hi)
        d.line((8, 11, 8, 15), fill=hi, width=2); d.point((8, 3), fill=(255, 255, 255, 255))
    elif name.startswith("essence_"):
        d.ellipse((3, 2, 13, 13), outline=base, width=2); d.ellipse((5, 4, 11, 11), fill=(base[0], base[1], base[2], 180), outline=hi)
        d.arc((4, 3, 12, 12), 35, 300, fill=hi, width=2); d.point((8, 7), fill=(255, 255, 255, 255))
    else:
        d.polygon([(8, 1), (12, 4), (14, 8), (8, 15), (2, 8), (4, 4)], fill=base, outline=dark)
        d.polygon([(8, 2), (8, 12), (3, 8), (5, 4)], fill=hi)
        d.polygon([(9, 4), (12, 5), (13, 8), (9, 12)], fill=dark)
        d.point((7, 5), fill=(255, 255, 255, 255))
    im.save(ROOT / "textures/items" / f"{name}.png")

def block_texture(name, base, hi, dark, ore=False):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 255)); d = ImageDraw.Draw(im)
    seed = int.from_bytes(sha256(name.encode()).digest()[:4], "big")
    if ore:
        stone = (103 + seed % 23, 105 + seed % 17, 109 + seed % 13)
        d.rectangle((0, 0, 15, 15), fill=stone)
        for y in range(0, 16, 4):
            for x in range(0, 16, 4):
                if ((x * 3 + y * 5 + seed) % 7) < 3:
                    d.rectangle((x, y, x + 1, y + 1), fill=(82, 84, 91))
        crystals = [(3, 3), (9, 4), (6, 10), (12, 12)]
        for x, y in crystals[:2 + (seed % 3)]:
            d.polygon([(x, y + 2), (x + 1, y), (x + 3, y + 1), (x + 2, y + 4)], fill=base, outline=dark)
            d.point((x + 1, y + 1), fill=hi)
    elif "portal" in name:
        for y in range(16):
            for x in range(16):
                ring = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
                col = hi if int(ring * 2 + (x + y) / 4) % 4 == 0 else base if int(ring + x / 2) % 3 else dark
                im.putpixel((x, y), (*col, 255))
        d.rectangle((0, 0, 15, 15), outline=dark)
    elif "pedestal" in name:
        d.rectangle((0, 0, 15, 15), fill=(91, 94, 108))
        d.rectangle((2, 2, 13, 13), fill=(128, 134, 148), outline=(48, 53, 68))
        d.rectangle((4, 4, 11, 11), fill=dark, outline=hi)
        d.polygon([(8, 4), (10, 7), (8, 10), (6, 7)], fill=base, outline=hi)
        d.line((2, 14, 13, 14), fill=(203, 198, 224), width=1)
    else:
        d.rectangle((0, 0, 15, 15), fill=(47, 54, 69))
        d.rectangle((2, 2, 13, 13), fill=(65, 74, 91), outline=(25, 30, 42))
        d.rectangle((4, 4, 11, 11), fill=dark, outline=base)
        d.rectangle((5, 5, 10, 10), fill=base)
        d.line((6, 6, 9, 6), fill=hi, width=1)
        d.point((3, 3), fill=(177, 185, 197)); d.point((12, 3), fill=(177, 185, 197))
        d.point((3, 12), fill=(177, 185, 197)); d.point((12, 12), fill=(177, 185, 197))
    im.save(ROOT / "textures/blocks" / f"{name}.png")

def entity_texture(name):
    base, hi, dark = palette(name)
    im = Image.new("RGBA", (64, 64), (*base, 255)); d = ImageDraw.Draw(im)
    seed = int.from_bytes(sha256(name.encode()).digest()[:2], "big")
    for y in range(64):
        col = hi if ((y // 4 + seed) % 7 == 0) else base if (y // 8) % 2 == 0 else dark
        d.line((0, y, 63, y), fill=(*col, 255))
    # Rune-like chest and limb markings on the vanilla 64x64 biped texture atlas.
    for ox, oy in [(20, 20), (36, 20), (4, 20), (44, 20), (20, 36), (4, 36)]:
        d.rectangle((ox, oy, ox + 7, oy + 7), fill=(*base, 255), outline=(*dark, 255))
        d.line((ox + 1, oy + 5, ox + 4, oy + 1, ox + 6, oy + 5), fill=(*hi, 255), width=1)
    d.rectangle((8, 8, 15, 14), fill=(*dark, 255))
    d.point((10, 10), fill=(255, 255, 255, 255)); d.point((13, 10), fill=(255, 255, 255, 255))
    im.save(ROOT / "textures/entity" / f"{name}.png")

# Individual 16x16 item sprites.
(ROOT / "textures/items").mkdir(parents=True, exist_ok=True)
for name in ITEMS:
    icon(name)
for name in [f"magic_rune_{spell}" for spell in SPELLS]:
    icon(name)

# Block textures and 1.12.2 models/states.
(ROOT / "textures/blocks").mkdir(parents=True, exist_ok=True)
for name in ORE_KINDS:
    base, hi, dark = palette(name)
    block_texture(f"magic_ore_{name}", base, hi, dark, ore=True)
for name in MACHINE_KINDS:
    base, hi, dark = palette(name)
    block_texture(f"magic_machine_{name}", base, hi, dark)
block_texture("infusion_pedestal", *palette("arcane"))
block_texture("arcane_portal", *palette("void"))

write_json(ROOT / "blockstates/magic_ore.json", {"variants": {f"type={kind}": {"model": f"aethericfrontiers:magic_ore_{kind}"} for kind in ORE_KINDS}})
write_json(ROOT / "blockstates/magic_machine.json", {"variants": {f"type={kind}": {"model": f"aethericfrontiers:magic_machine_{kind}"} for kind in MACHINE_KINDS}})
write_json(ROOT / "blockstates/infusion_pedestal.json", {"variants": {"normal": {"model": "aethericfrontiers:infusion_pedestal"}}})
write_json(ROOT / "blockstates/arcane_portal.json", {"variants": {"normal": {"model": "aethericfrontiers:arcane_portal"}}})
for kind in ORE_KINDS:
    write_json(ROOT / f"models/block/magic_ore_{kind}.json", {"parent": "block/cube_all", "textures": {"all": f"aethericfrontiers:blocks/magic_ore_{kind}"}})
for kind in MACHINE_KINDS:
    write_json(ROOT / f"models/block/magic_machine_{kind}.json", {"parent": "block/cube_all", "textures": {"all": f"aethericfrontiers:blocks/magic_machine_{kind}"}})
for name in ["infusion_pedestal", "arcane_portal"]:
    write_json(ROOT / f"models/block/{name}.json", {"parent": "block/cube_all", "textures": {"all": f"aethericfrontiers:blocks/{name}"}})
    write_json(ROOT / f"models/item/{name}.json", {"parent": f"aethericfrontiers:block/{name}"})

# Item model JSON, including metadata runes referenced by the client model registry.
for name in ITEMS + [f"magic_rune_{spell}" for spell in SPELLS]:
    write_json(ROOT / f"models/item/{name}.json", {"parent": "item/generated", "textures": {"layer0": f"aethericfrontiers:items/{name}"}})

# Humanoid renderers use vanilla's 64x64 biped texture layout.
(ROOT / "textures/entity").mkdir(parents=True, exist_ok=True)
for name in ENTITY_TEXTURES:
    entity_texture(name)

print(f"Generated {len(ITEMS) + len(SPELLS)} item sprites, {len(ORE_KINDS) + len(MACHINE_KINDS) + 2} block sprites, {len(ENTITY_TEXTURES)} entity textures and model/state JSON under {ROOT}")
