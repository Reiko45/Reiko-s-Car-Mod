"""The boxes a police car, a fire engine, an ambulance, a tow truck, an expedition and a workshop on wheels come in: their pictures, models and recipes.

python3 tools/custom/kits.py [picture to look at them in]

What's in each is in com.reiko.cars.emergency.KitItem; a recipe asks for about as much metal as its parts would on the Parts Bench.
"""
import json
import os
import sys

import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/")

# A steel case with a handle and two catches: L, B and D are its lid's light, its color and its shade; E is where its badge goes.
CASE = """
................
.....kkkkkk.....
....khhhhhhk....
....kh....hk....
.kkkkkkkkkkkkkk.
kLLLLLLLLLLLLLLk
kBBaaBBBBBBaaBBk
kkkadkkkkkkadkkk
kLLddLEEEELddLLk
kBBBBEEEEEEBBBBk
kBBBBEEEEEEBBBBk
kBBBBEEEEEEBBBBk
kBBBBBEEEEBBBBBk
kDDDDDDDDDDDDDDk
.kkkkkkkkkkkkkk.
................
"""
TONES = {"k": (28, 30, 35), "h": (150, 156, 166), "a": (206, 210, 218), "d": (118, 124, 134),
         "w": (240, 242, 244), "y": (246, 200, 60), "o": (238, 132, 34), "r": (206, 44, 36), "u": (44, 104, 214), "n": (24, 26, 30)}

# (Its light, color and shade; what's on it, six across and five down.)
KITS = {
    "police_kit": ((74, 96, 140), (44, 60, 98), (28, 38, 66), [".yyyy.", "yyyyyy", ".yyyy.", ".yyyy.", ".y..y."]),
    "fire_kit": ((226, 78, 62), (190, 38, 32), (132, 22, 24), ["..y...", ".yoy..", "yooyy.", "yorooy", ".oro.."]),
    "ambulance_kit": ((246, 247, 246), (218, 222, 224), (166, 172, 178), [".u..u.", "uuuuuu", "uuuuuu", ".uuuu.", "..uu.."]),
    "tow_kit": ((250, 206, 84), (232, 168, 36), (170, 112, 20), ["......"] * 5),  # (stripes: see below)
    "expedition_kit": ((150, 160, 108), (108, 118, 74), (72, 80, 48), ["......", "..yy..", ".yyoy.", "yynnoy", "yynnoy"]),
    "workshop_kit": ((250, 158, 72), (228, 112, 28), (160, 72, 14), [".w..w.", ".wwww.", "..ww..", "..ww..", "..ww.."]),
}


def tag(name):
    return {"tag": name}


def item(name):
    return {"item": "minecraft:" + name}


IRON, RED, GLASS = tag("c:storage_blocks/iron"), tag("c:storage_blocks/redstone"), tag("c:glass_blocks")
RECIPES = {
    "police_kit": (["GRG", "QDQ", "ISI"], {"G": GLASS, "R": RED, "Q": item("quartz_block"), "D": tag("c:dyes/blue"), "I": IRON, "S": tag("c:slime_balls")}),
    "fire_kit": (["LCL", "BDB", "III"], {"L": item("glowstone"), "C": tag("c:storage_blocks/copper"), "B": item("bucket"), "D": tag("c:dyes/red"), "I": IRON}),
    "ambulance_kit": (["LRL", "WDW", "IHI"], {"L": item("glowstone"), "R": RED, "W": tag("minecraft:wool"), "D": tag("c:dyes/white"), "I": IRON, "H": item("honeycomb")}),
    "tow_kit": (["GRG", "PDC", "III"], {"G": GLASS, "R": RED, "P": item("piston"), "D": tag("c:dyes/yellow"), "C": item("chain"), "I": IRON}),
    "expedition_kit": (["WWW", "SBF", "ICI"], {"W": tag("minecraft:wool"), "S": tag("c:slime_balls"), "B": item("barrel"), "F": item("furnace"), "I": IRON, "C": tag("c:dyes/green")}),
    "workshop_kit": (["PRC", "BDT", "III"], {"P": item("piston"), "R": RED, "C": item("chain"), "B": item("barrel"), "D": tag("c:dyes/orange"), "T": item("crafting_table"), "I": IRON}),
}


def icon(name):
    light, color, shade, badge = KITS[name]
    tones = dict(TONES, L=light, B=color, D=shade)
    img = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(CASE.strip("\n").splitlines()):
        for x, c in enumerate(row):
            if c == "E":
                c = badge[y - 8][x - 5]
                c = c if c != "." else "L" if y == 8 else "B"
            if name == "tow_kit" and c == "B" and y > 8 and (x + y) % 6 < 3:
                c = "n"
            if c != ".":
                img[y, x] = tones[c] + (255,)
    return Image.fromarray(img, "RGBA")


def write(path, what):
    with open(RES + path, "w") as f:
        f.write(json.dumps(what, indent=2) + "\n")


if __name__ == "__main__":
    pictures = {name: icon(name) for name in KITS}
    for name, picture in pictures.items():
        picture.save(RES + "assets/reikocars/textures/item/%s.png" % name, optimize=True)
        write("assets/reikocars/models/item/%s.json" % name, {"parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/" + name}})
        rows, key = RECIPES[name]
        write("data/reikocars/recipe/%s.json" % name, {"type": "minecraft:crafting_shaped", "category": "misc", "key": dict(sorted(key.items())), "pattern": rows,
                                                       "result": {"count": 1, "id": "reikocars:" + name}})
    if len(sys.argv) > 1:
        look = Image.new("RGB", (len(pictures) * 160, 160), (139, 139, 139))
        for i, picture in enumerate(pictures.values()):
            big = picture.resize((144, 144), 0)
            look.paste(big, (i * 160 + 8, 8), big)
        look.save(sys.argv[1])
