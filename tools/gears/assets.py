"""What the Gear Cutter, the Tuning Laptop and the Plug-In Harness need besides their shapes and sounds: flat pictures, block states, item models, loot
tables, recipes and tags.

    python3 tools/gears/assets.py [folder for a look]

The cutter's shape comes from tools/models/machining.py; the parts of gearboxes and axles from tools/custom/gearlist.py and tools/models/custom_gears.py. The
icons are 16 across, a letter to a pixel.
"""
import json
import os
import sys

import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources")
ASSETS, DATA = RES + "/assets/reikocars", RES + "/data/reikocars"

TONES = {
    "k": (24, 26, 31), "K": (46, 50, 58), "d": (78, 84, 94), "a": (122, 129, 139), "h": (172, 178, 187), "w": (226, 230, 235),
    # its screen, and what's on that
    "S": (14, 24, 38), "s": (24, 40, 62), "b": (57, 135, 229), "o": (238, 128, 52), "g": (96, 214, 126), "y": (250, 208, 78),
    # wires, and a plug
    "r": (216, 52, 44), "R": (240, 112, 92), "B": (44, 98, 200), "C": (110, 158, 240), "G": (47, 143, 62), "H": (102, 196, 112), "Y": (232, 198, 42), "n": (166, 132, 24),
    "p": (228, 222, 204), "P": (178, 170, 150), "c": (201, 162, 74),
}

ICONS = {
    # Open, with a map on its screen in blue and orange, and a lead out of its side.
    "tuning_laptop": """
................
..kkkkkkkkkkkk..
.kKddddddddddKk.
.kdSSSSSSSSSSdk.
.kdSbbSsoSooSdk.
.kdSbbbSsoooSdk.
.kdSSSSSSSSSSdk.
.kdSbSbbsSooSdk.
.kdSgggSSyySSdk.
.kdSSSSSSSSSSdk.
.kKddddddddddKk.
.kkkkkkkkkkkkkk.
khahahahahahahkk
kahahahahahahakr
kddddwwwwddddkkr
.kkkkkkkkkkkk.rr
""",
    # A white plug, and a loom of colored wires out of the back of it, tied once.
    "plug_in_harness": """
.........kkkkk..
........kppppPk.
.......kpckckPkk
.......kpppppPkk
.......kpckckPk.
......kkpppppPk.
.....kRYkPPPPk..
....kRYHkkkkk...
...krYHCrk......
...kYGCRYk......
..kKKKKYGk......
..kKKKKGBk......
..krGBkkk.......
.krGBYk.........
krkGBkY.........
r.G.B..Y........
""",
}


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(json.dumps(data, indent=2) + "\n")


def icon(name, text):
    rows = text.strip("\n").split("\n")
    assert len(rows) == 16 and all(len(row) == 16 for row in rows), (name, [len(row) for row in rows])
    out = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                out[y, x] = (*TONES[c], 255)
    return out


def crafted(name, pattern, key, category="misc"):
    write(DATA + "/recipe/%s.json" % name, {"type": "minecraft:crafting_shaped", "category": category, "key": key, "pattern": pattern, "result": {"count": 1, "id": "reikocars:" + name}})


def tagged(path, *names):
    """Puts these in a tag that has other things in it already."""
    path = RES + "/data/" + path
    had = json.load(open(path))
    had["values"] += ["reikocars:" + n for n in names if "reikocars:" + n not in had["values"]]
    write(path, had)


def main():
    pictures = {name: icon(name, text) for name, text in ICONS.items()}
    for name, im in pictures.items():
        Image.fromarray(im).save("%s/textures/item/%s.png" % (ASSETS, name), optimize=True)
        write(ASSETS + "/models/item/%s.json" % name, {"parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/" + name}})
    write(ASSETS + "/blockstates/gear_cutter.json", {"variants": {"facing=%s" % f: {"model": "reikocars:block/gear_cutter"} | ({"y": y} if y else {})
                                                                  for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    write(ASSETS + "/models/item/gear_cutter.json", {"parent": "reikocars:block/gear_cutter"})
    write(DATA + "/loot_table/blocks/gear_cutter.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": "reikocars:gear_cutter"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "reikocars:blocks/gear_cutter"})
    tagged("minecraft/tags/block/mineable/pickaxe.json", "gear_cutter")

    iron, redstone, wire = {"tag": "c:ingots/iron"}, {"tag": "c:dusts/redstone"}, {"item": "reikocars:wire"}
    crafted("gear_cutter", ["LDG", "IRI", "BIB"], {"L": {"tag": "c:dyes/green"}, "D": {"tag": "c:gems/diamond"}, "G": {"tag": "c:gears/iron"}, "I": iron, "R": redstone, "B": {"tag": "c:storage_blocks/iron"}})
    crafted("tuning_laptop", ["IGI", "RQR", "IWI"], {"I": iron, "G": {"tag": "c:glass_panes"}, "R": redstone, "Q": {"tag": "c:gems/quartz"}, "W": wire}, "equipment")
    crafted("plug_in_harness", ["WWW", "CRC", "WWW"], {"W": wire, "C": {"tag": "c:ingots/copper"}, "R": redstone})

    if len(sys.argv) > 1:
        look = Image.new("RGBA", (200 * len(ICONS), 200), (139, 139, 139, 255))
        for i, im in enumerate(pictures.values()):
            look.alpha_composite(Image.fromarray(im).resize((192, 192), 0), (i * 200 + 4, 4))
        look.save(os.path.join(sys.argv[1], "gears.png"))


if __name__ == "__main__":
    main()
