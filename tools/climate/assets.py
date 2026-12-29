"""What a car needs for the weather that isn't a part: tire chains, an ice scraper, and what goes in a radiator and in the washers.

    python3 tools/climate/assets.py [folder for a look]

Their pictures are 16 across, a letter to a pixel. The parts' shapes are in tools/models/custom_weather.py.
"""
import json
import os
import sys

import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources")
ASSETS, DATA = RES + "/assets/reikocars", RES + "/data/reikocars"

TONES = {
    "k": (32, 35, 40), "K": (52, 56, 63), "d": (84, 90, 99), "a": (128, 135, 144), "h": (178, 184, 192), "w": (226, 230, 235), "W": (246, 246, 240),
    "r": (196, 52, 40), "R": (228, 92, 62), "m": (134, 30, 28), "y": (238, 186, 60), "Y": (255, 222, 122), "o": (190, 128, 34),
    "b": (38, 78, 150), "B": (76, 126, 204), "n": (24, 48, 98), "c": (120, 200, 240), "C": (190, 232, 250),
    "g": (54, 132, 58), "G": (98, 196, 92), "l": (164, 232, 140), "f": (28, 78, 36),
}

ICONS = {
    # Two long chains with cross links between them, laid in a ring, and a hook.
    "tire_chains": """
.....kkkkkk.....
...kkhwkkwhkk...
..kwhkkaakkhwk..
.khkkakkkkakkhk.
.kwkakk..kkakwk.
khkakk....kkakhk
kwkak......kakwk
kkak........kakk
kkak........kakk
kwkak......kakwk
khkakk....kkakhk
.kwkakk..kkakwk.
.khkkakkkkakkhk.
..kwhkkaakkhwkyk
...kkhwkkwhkkyok
.....kkkkkk..kk.
""",
    # A blue blade on a handle, with a brush at the other end for the snow.
    "ice_scraper": """
...........kkk..
..........kCcck.
.........kCccBck
........kCccBbk.
.........kcBbk..
........krkbk...
.......krRmk....
......krRmk.....
.....krRmk......
....kkRmk.......
...kyYkk........
..kyYyok........
.kYyYok.........
kYyyok..........
.kyok...........
..kk............
""",
    # A jug with a spout, green.
    "coolant": """
....kkkk........
....kyok........
...kkkkkkkkk....
..kGlGGGGGkkk...
.kGlGGGGGGk.kk..
.kGlGGGGGGk..k..
.kGGGGGGGGk..k..
.kwwwwwwwwk..k..
.kwwBwBwwwkkkk..
.kwwwBwwwwgfk...
.kwwBwBwwwgfk...
.kwwwwwwwwgfk...
.kGGGGGGGGgfk...
.kGlGGGGGggfk...
.kggggggggffk...
..kkkkkkkkkk....
""",
    # The same, thin and blue.
    "washer_fluid": """
....kkkk........
....kWwk........
...kkkkkkkkk....
..kCWCCCCCkkk...
.kCWCCCCCCk.kk..
.kCWCCCCCCk..k..
.kCCCCCCCCk..k..
.kwwwwwwwwk..k..
.kwbwwwwbwkkkk..
.kwwbwwbwwcBk...
.kwbwbbwbwcBk...
.kwwwwwwwwcBk...
.kCCCCCCCCcBk...
.kCWCCCCCccBk...
.kccccccccBBk...
..kkkkkkkkkk....
""",
}


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(json.dumps(data, indent=2) + "\n")


def icon(text):
    rows = text.strip("\n").split("\n")
    out = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(rows):
        for x, c in enumerate(row[:16]):
            if c != ".":
                out[y, x] = (*TONES[c], 255)
    return out


def crafted(name, count=1, category="misc", **how):
    shape = "shaped" if "pattern" in how else "shapeless"
    write(DATA + "/recipe/%s.json" % name, {"type": "minecraft:crafting_" + shape, "category": category, **how, "result": {"count": count, "id": "reikocars:" + name}})


def main():
    pictures = {name: icon(text) for name, text in ICONS.items()}
    for name, im in pictures.items():
        Image.fromarray(im).save("%s/textures/item/%s.png" % (ASSETS, name), optimize=True)
        write(ASSETS + "/models/item/%s.json" % name, {"parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/" + name}})

    iron, chain, bottle = {"tag": "c:ingots/iron"}, {"item": "minecraft:chain"}, {"item": "minecraft:glass_bottle"}
    water, sugar = {"item": "minecraft:water_bucket"}, {"item": "minecraft:sugar"}
    crafted("tire_chains", pattern=["CNC", "N N", "CNC"], key={"C": chain, "N": {"tag": "c:nuggets/iron"}})
    crafted("ice_scraper", pattern=["  G", " S ", "W  "], key={"G": {"tag": "c:glass_panes"}, "S": {"tag": "c:rods/wooden"}, "W": {"tag": "minecraft:wool"}})
    crafted("coolant", 4, ingredients=[water, sugar, {"tag": "c:slime_balls"}, {"tag": "c:dyes/green"}] + [bottle] * 4)
    crafted("washer_fluid", 4, ingredients=[water, sugar, {"tag": "c:dyes/light_blue"}] + [bottle] * 4)

    if len(sys.argv) > 1:
        look = Image.new("RGBA", (200 * len(ICONS) + 4, 200), (139, 139, 139, 255))
        for i, im in enumerate(pictures.values()):
            look.alpha_composite(Image.fromarray(im).resize((192, 192), 0), (i * 200 + 4, 4))
        look.save(os.path.join(sys.argv[1], "climate.png"))


if __name__ == "__main__":
    main()
