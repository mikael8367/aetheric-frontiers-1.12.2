from pathlib import Path
import random
from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/aethericfrontiers/textures/blocks"
OUT.mkdir(parents=True, exist_ok=True)


def canvas(color):
    return Image.new("RGB", (16, 16), color)


def save(image, name):
    image.save(OUT / f"{name}.png", optimize=True)


def steel_panel():
    im = canvas((48, 61, 71))
    d = ImageDraw.Draw(im)
    for x in range(16):
        shade = (x % 4) * 2
        d.line((x, 1, x, 14), fill=(58 + shade, 72 + shade, 81 + shade))
    d.rectangle((1, 1, 14, 14), outline=(104, 123, 132))
    d.rectangle((3, 3, 12, 12), fill=(51, 66, 76), outline=(78, 98, 108))
    d.line((4, 5, 11, 5), fill=(91, 113, 122))
    d.line((4, 10, 11, 10), fill=(39, 51, 61))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        d.point((x, y), fill=(168, 181, 180))
        d.point((x, y + 1 if y == 2 else y - 1), fill=(48, 59, 66))
    d.rectangle((7, 7, 8, 8), fill=(42, 150, 171))
    d.point((7, 7), fill=(106, 216, 221))
    return im


def carbon_composite():
    im = canvas((24, 31, 37))
    p = im.load()
    rng = random.Random(8137)
    for y in range(16):
        for x in range(16):
            n = rng.choice((-5, -2, 0, 2, 4))
            p[x, y] = (max(0, 26 + n), max(0, 34 + n), max(0, 40 + n))
    d = ImageDraw.Draw(im)
    d.rectangle((1, 1, 14, 14), outline=(55, 69, 75))
    d.line((2, 5, 5, 2), fill=(74, 89, 93))
    d.line((2, 6, 6, 2), fill=(39, 54, 60))
    d.line((9, 13, 13, 9), fill=(68, 82, 87))
    d.line((10, 13, 13, 10), fill=(39, 51, 57))
    d.rectangle((6, 7, 9, 8), fill=(31, 82, 94))
    d.point((7, 7), fill=(55, 151, 159))
    return im


def pulse_crystal():
    im = canvas((39, 24, 38))
    d = ImageDraw.Draw(im)
    d.rectangle((2, 2, 13, 13), outline=(99, 49, 79))
    d.line((3, 8, 6, 5), fill=(169, 54, 86))
    d.line((6, 5, 8, 7), fill=(232, 87, 74))
    d.line((8, 7, 12, 3), fill=(188, 65, 83))
    d.line((4, 12, 7, 9), fill=(125, 45, 78))
    d.line((7, 9, 10, 12), fill=(220, 92, 71))
    d.rectangle((7, 6, 9, 9), fill=(245, 138, 72))
    d.point((8, 7), fill=(255, 218, 130))
    d.point((8, 8), fill=(255, 184, 88))
    d.point((3, 3), fill=(80, 39, 69))
    d.point((12, 12), fill=(89, 39, 67))
    return im


def tidal_alloy():
    im = canvas((30, 92, 100))
    d = ImageDraw.Draw(im)
    for y in range(1, 15):
        offset = 1 if (y // 3) % 2 else 0
        for x in range(offset, 16, 4):
            d.line((x, y, min(x + 2, 15), y), fill=(42, 117, 122) if y % 3 else (57, 145, 145))
    d.line((1, 3, 5, 3), fill=(104, 192, 179))
    d.line((10, 7, 14, 7), fill=(75, 167, 160))
    d.point((7, 12), fill=(130, 207, 187))
    d.rectangle((0, 0, 15, 15), outline=(23, 68, 79))
    return im


def tidal_bricks():
    im = canvas((31, 76, 86))
    d = ImageDraw.Draw(im)
    # Staggered, hand-drawn 4x3 brick courses with original marine-blue mortar.
    d.rectangle((0, 0, 15, 15), fill=(35, 82, 91))
    for y, start in ((1, 1), (6, -3), (11, 1)):
        x = start
        while x < 16:
            left, right = max(0, x), min(15, x + 6)
            if left <= right:
                d.rectangle((left, y, right, min(y + 3, 15)), fill=(46, 104, 111))
                d.line((left, y, right, y), fill=(72, 133, 132))
                d.line((left, y + 1, left, min(y + 3, 15)), fill=(53, 118, 121))
                d.point((right, min(y + 3, 15)), fill=(27, 65, 75))
            x += 8
    return im


def aether_quartz():
    im = canvas((126, 173, 183))
    d = ImageDraw.Draw(im)
    d.rectangle((1, 1, 14, 14), fill=(157, 198, 203))
    d.polygon(((2, 2), (7, 1), (5, 6), (2, 8)), fill=(193, 222, 220))
    d.polygon(((8, 1), (13, 2), (10, 7), (6, 6)), fill=(133, 183, 194))
    d.polygon(((2, 9), (6, 6), (9, 11), (5, 14)), fill=(111, 161, 177))
    d.polygon(((7, 7), (13, 4), (14, 11), (10, 14)), fill=(177, 211, 210))
    d.line((2, 2, 6, 1), fill=(224, 239, 228))
    d.line((10, 2, 13, 3), fill=(210, 233, 225))
    d.point((8, 8), fill=(231, 244, 229))
    d.rectangle((0, 0, 15, 15), outline=(77, 119, 141))
    return im


def lumen_core():
    im = canvas((94, 61, 34))
    d = ImageDraw.Draw(im)
    for box, color in (((2, 2, 13, 13), (138, 83, 37)), ((4, 4, 11, 11), (191, 111, 43)), ((6, 6, 9, 9), (239, 168, 67))):
        d.rectangle(box, fill=color)
    d.line((7, 1, 8, 4), fill=(224, 142, 54))
    d.line((7, 11, 8, 14), fill=(211, 122, 43))
    d.line((1, 7, 4, 8), fill=(206, 119, 42))
    d.line((11, 7, 14, 8), fill=(232, 151, 58))
    d.point((7, 7), fill=(255, 230, 139))
    d.point((8, 8), fill=(255, 208, 101))
    d.point((4, 4), fill=(246, 181, 77))
    d.point((11, 11), fill=(244, 166, 64))
    return im


def voidglass():
    im = canvas((24, 25, 47))
    d = ImageDraw.Draw(im)
    d.rectangle((1, 1, 14, 14), fill=(34, 35, 64), outline=(67, 66, 105))
    d.line((3, 2, 5, 5), fill=(87, 73, 132))
    d.line((5, 5, 4, 8), fill=(111, 91, 162))
    d.line((4, 8, 8, 10), fill=(81, 78, 141))
    d.line((8, 10, 10, 7), fill=(119, 100, 170))
    d.line((10, 7, 13, 5), fill=(74, 70, 128))
    d.line((8, 10, 11, 13), fill=(78, 78, 147))
    d.point((5, 5), fill=(153, 132, 193))
    d.point((10, 7), fill=(179, 151, 208))
    d.point((8, 10), fill=(65, 196, 205))
    d.point((9, 9), fill=(107, 222, 220))
    return im


for name, draw in (
    ("machine_steel", steel_panel),
    ("carbon_composite", carbon_composite),
    ("pulse_crystal", pulse_crystal),
    ("tidal_alloy", tidal_alloy),
    ("tidal_bricks", tidal_bricks),
    ("aether_quartz", aether_quartz),
    ("lumen_core", lumen_core),
    ("voidglass", voidglass),
):
    save(draw(), name)

print(f"Created 8 original 16x16 textures in {OUT}")
