"""The wiring items' flat pictures, and soap bubbles: python3 tools/wiring/assets.py [picture to look at them in]

The icons are 16 across, drawn below a letter to a pixel. A bubble has two pictures: one whole, and one as it pops.
"""
import json
import os
import sys

import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/")
ASSETS = RES + "assets/reikocars/"

TONES = {
    "k": (32, 35, 40), "K": (52, 56, 63), "d": (84, 90, 99), "a": (128, 135, 144), "h": (178, 184, 192), "w": (226, 230, 235),
    "r": (196, 52, 40), "R": (232, 96, 72), "m": (134, 30, 28), "c": (176, 104, 62), "C": (222, 154, 100), "o": (120, 66, 40),
    "u": (44, 96, 190), "U": (92, 150, 236), "n": (26, 58, 122), "y": (238, 186, 60), "Y": (255, 224, 130), "b": (150, 196, 232),
}

ICONS = {
    # A coil of red wire, with a stripped end sticking out.
    "wire": """
................
.....kkkkkk.....
...kkrRRRRrkk...
..krRrrrrrrrrk..
..krrmkkkkmrrk..
.krRmk.kk.kmrrk.
.krrkkrRRrkkrrk.
.krrkrrmmrrkrmk.
.krrkrmkkmrkrmk.
.krrkkrrrrkkrmk.
.kmrrkkkkkkrrmk.
..kmrrrrrrrrmk..
..kkmmrrrrmmrkk.
....kkkkkkkkrRck
...........kkkCc
..............kk
""",
    # Thicker, black and red, with a lug on its end.
    "heavy_wire": """
................
....kkkkkkkk....
..kkKdddddddKkk.
.kKddKKKKKKKddKk
.kddKKkkkkkkKKdk
kKdKkk....kkKKdk
kddKk..kkk..kKKk
kdKKk.kKddk.kKKk
kdKKk.kdKKk.kKkk
kKdKkkkKKkkkKKk.
.kKKdddKKKKKKkk.
.kkKKKKKKKKKkkk.
..kkkkkkkkkkrRrk
............kmCck
""",
    # A blade fuse: see-through and blue, a bit of metal in it, and two legs.
    "fuse": """
................
................
..kkkkkkkkkkkk..
..kUUUUUUUUUuk..
..kUuuwwwwuuuk..
..kUuwuuuuwunk..
..kUuwuuuuwunk..
..kUuuuuuuuunk..
..kunnnnnnnnnk..
..kkkkkkkkkkkk..
...khak..khak...
...khak..khak...
...khak..khak...
...khak..khak...
....kk....kk....
................
""",
    # Pliers with yellow grips and notches in their jaws.
    "wire_strippers": """
................
...........kk...
..........khhk..
.........khakhk.
........khakkhak
.......kwakkhak.
.......khhhhak..
......kkaddakk..
....kkyYkddkk...
...kyYyokkkk....
..kyYyokkyok....
.kyYyokkyYok....
.kyyok.kyyok....
.koook.kyyok....
..kkk..kyok.....
........kk......
""",
}


def icon(name, text):
    rows = text.strip("\n").splitlines()
    img = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(rows):
        for x, c in enumerate(row[:16]):
            if c != ".":
                img[y, x] = TONES[c] + (255,)
    return Image.fromarray(img, "RGBA")


def bubble(size=16):
    """A thin skin, brightest at its rim, with a window's light in it at the top left and a fainter one across from that."""
    y, x = (np.mgrid[0:size, 0:size] + 0.5 - size / 2) / (size / 2)
    r = np.hypot(x, y)
    rim = np.exp(-((r - 0.86) / 0.075) ** 2)
    inner = np.clip(1 - np.abs(r - 0.45) / 0.55, 0, 1) * 0.10 * (r < 0.9)
    shine = np.exp(-(((x + 0.42) / 0.17) ** 2 + ((y + 0.44) / 0.13) ** 2)) + 0.45 * np.exp(-(((x - 0.46) / 0.14) ** 2 + ((y - 0.44) / 0.1) ** 2))
    alpha = np.clip(rim * 0.72 + inner + shine * 0.95, 0, 1)
    white = np.clip(0.88 + shine, 0, 1)
    out = np.dstack([white * 255, white * 255, np.full_like(white, 255), np.round(alpha * 20) / 20 * 255])
    return Image.fromarray(out.astype(np.uint8), "RGBA")


def popped(size=16):
    """Eight drops flying apart."""
    out = np.zeros((size, size, 4), np.uint8)
    for i in range(8):
        a = i * np.pi / 4 + 0.2
        for d, light in ((5.4, 230), (6.6, 150)):
            px, py = int(size / 2 + np.cos(a) * d), int(size / 2 + np.sin(a) * d)
            out[py, px] = (255, 255, 255, light)
    return Image.fromarray(out, "RGBA")


RECIPES = {
    "wire": (["DDD", "CCC", "DDD"], {"D": {"item": "minecraft:paper"}, "C": {"tag": "c:ingots/copper"}}, 12),
    "heavy_wire": (["WWW", "WLW", "WWW"], {"W": {"item": "reikocars:wire"}, "L": {"tag": "c:leathers"}}, 4),
    "fuse": (["G", "N", "G"], {"G": {"tag": "c:glass_panes"}, "N": {"tag": "c:nuggets/iron"}}, 4),
    "wire_strippers": ([" I ", "IRI", "S S"], {"I": {"tag": "c:ingots/iron"}, "R": {"tag": "c:dusts/redstone"}, "S": {"tag": "c:rods/wooden"}}, 1),
}

if __name__ == "__main__":
    pictures = {name: icon(name, text) for name, text in ICONS.items()}
    for name, picture in pictures.items():
        picture.save(ASSETS + "textures/item/%s.png" % name, optimize=True)
        held = "handheld" if name == "wire_strippers" else "generated"
        with open(ASSETS + "models/item/%s.json" % name, "w") as f:
            f.write(json.dumps({"parent": "minecraft:item/" + held, "textures": {"layer0": "reikocars:item/" + name}}, indent=2) + "\n")
        rows, key, count = RECIPES[name]
        with open(RES + "data/reikocars/recipe/%s.json" % name, "w") as f:
            f.write(json.dumps({"type": "minecraft:crafting_shaped", "category": "equipment" if count == 1 else "misc", "key": dict(sorted(key.items())), "pattern": rows,
                                "result": {"count": count, "id": "reikocars:" + name}}, indent=2) + "\n")
    bubble().save(ASSETS + "textures/particle/soap_bubble.png", optimize=True)
    popped().save(ASSETS + "textures/particle/soap_bubble_pop.png", optimize=True)
    with open(ASSETS + "particles/soap_bubble.json", "w") as f:
        f.write(json.dumps({"textures": ["reikocars:soap_bubble", "reikocars:soap_bubble_pop"]}, indent=2) + "\n")
    if len(sys.argv) > 1:
        look = Image.new("RGB", (6 * 100, 100), (139, 139, 139))
        for i, picture in enumerate([*pictures.values(), bubble(), popped()]):
            big = picture.resize((96, 96), 0)
            look.paste(big, (i * 100 + 2, 2), big)
        look.save(sys.argv[1])
