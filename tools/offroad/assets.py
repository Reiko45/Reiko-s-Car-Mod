"""What going off the road needs that isn't a vehicle or a part: its flat pictures, the deep mud's texture, block states, item models,
loot tables, recipes, tags, and the mud holes out in the world.

    python3 tools/offroad/assets.py [folder for a look]

The compressor's and the board's shapes come from tools/models/garage.py. The icons are 16 across, a letter to a pixel.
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
    "b": (38, 78, 150), "B": (76, 126, 204), "n": (24, 48, 98),
}

ICONS = {
    # A round dial on a chrome stem, with the chuck that goes on the valve.
    "tire_gauge": """
.....kkkkk......
...kkhhhhhkk....
..khhWWWWWhhk...
..khWWkWkWWhk...
.khWkWWWWrkWhk..
.khWWWWWrWWWhk..
.khWkWWrWWkWhk..
.khWWWkWWWWWhk..
.khWkWWWWWkWhk..
..khWWWWWWWhk...
..khhWWWWWhhk...
...kkhhhhhkk....
.....kkakk......
......kaykk.....
......kaaadk....
.......kkkk.....
""",
    # A pedal over a barrel, on its foot, with a hose going off to one side.
    "foot_pump": """
.........kkkk...
.......kkrRRrk..
.....kkrRRrrk...
....krRRrrkkk...
....kmrrkkhk....
.....kkkkkhk....
....kbBBnkhk.kk.
...kkkkkkkkhkykk
..khwhaadnkhkkyk
..khwhaadnkhk.yk
..kkkkkkkkkhk.yk
....kbBBnk.hkyyk
..kkkkkkkkkkkykk
.kaahhhaaaadkk..
.kddddddddddk...
..kkk....kkk....
""",
    # A ring gear, and the collar that slides across to lock it.
    "locking_differentials": """
......kkkk......
...kkkahhakkk...
..khakhwwhkahk..
..kahhkkkkhhak..
.kkhkkyyyykkhkk.
.kakkyYoookykkak
khhkyYkkkkoykhhk
khwkyokddkoykwhk
khwkyokddkoykwhk
khhkyokkkkoykhhk
.kakkyoooooykkak
.kkhkkyyyykkhkk.
..kahhkkkkhhak..
..khakhwwhkahk..
...kkkahhakkk...
......kkkk......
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


def deep_mud():
    """Browner and wetter than the mud in a swamp: lumps, with the sky lying in the hollows between them. It meets itself at the edges."""
    rng = np.random.RandomState(11)
    y, x = np.mgrid[0:16, 0:16] / 16.0
    high = np.zeros((16, 16))
    for fx, fy, much in ((1, 0, 0.6), (0, 1, 0.5), (1, 1, 0.8), (2, 1, 0.7), (1, -2, 0.7), (3, 1, 0.45), (2, -3, 0.4), (3, 3, 0.25)):
        high += much * np.sin(2 * np.pi * (fx * x + fy * y) + rng.uniform(0, 6.283))
    high += rng.uniform(-0.55, 0.55, (16, 16))
    tones = [(78, 66, 58), (58, 46, 40), (46, 35, 30), (54, 41, 34), (63, 48, 39), (72, 55, 44), (82, 63, 50)]
    at = np.argsort(np.argsort(high.ravel())).reshape(16, 16) / 256.0
    cut = np.searchsorted([0.07, 0.15, 0.34, 0.56, 0.76, 0.92], at, side="right")
    out = np.zeros((16, 16, 4), np.uint8)
    out[..., :3], out[..., 3] = np.array(tones, np.uint8)[cut], 255
    return out


def turned(model):
    return {"facing=%s" % f: {"model": "reikocars:block/" + model} | ({"y": y} if y else {}) for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}


def crafted(name, count=1, category="misc", **how):
    shape = "shaped" if "pattern" in how else "shapeless"
    write(DATA + "/recipe/%s.json" % name, {"type": "minecraft:crafting_" + shape, "category": category, **how, "result": {"count": count, "id": "reikocars:" + name}})


def tagged(path, *names):
    """Puts these in a tag that has other things in it already."""
    path = RES + "/data/" + path
    had = json.load(open(path)) if os.path.exists(path) else {"values": []}
    had["values"] += ["reikocars:" + n for n in names if "reikocars:" + n not in had["values"]]
    write(path, had)


def main():
    pictures = {"textures/item/" + name: icon(text) for name, text in ICONS.items()} | {"textures/block/deep_mud": deep_mud()}
    for name, im in pictures.items():
        Image.fromarray(im).save("%s/%s.png" % (ASSETS, name), optimize=True)
    for name in ICONS:
        write(ASSETS + "/models/item/%s.json" % name, {"parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/" + name}})

    write(ASSETS + "/models/block/deep_mud.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "reikocars:block/deep_mud"}})
    # (Turned about at random, so that a big patch of it doesn't look like tiles.)
    write(ASSETS + "/blockstates/deep_mud.json", {"variants": {"": [{"model": "reikocars:block/deep_mud"} | ({"y": y} if y else {}) for y in (0, 90, 180, 270)]}})
    write(ASSETS + "/blockstates/traction_board.json", {"variants": turned("traction_board")})
    write(ASSETS + "/blockstates/air_compressor.json", {"variants": {k + ",running=" + on: v for on, tail in (("false", ""), ("true", "_running"))
                                                                     for k, v in turned("air_compressor" + tail).items()}})
    for name in ("deep_mud", "traction_board", "air_compressor"):
        write(ASSETS + "/models/item/%s.json" % name, {"parent": "reikocars:block/" + name})
        write(DATA + "/loot_table/blocks/%s.json" % name, {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "reikocars:" + name}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": "reikocars:blocks/" + name})

    iron, nugget, gear = {"tag": "c:ingots/iron"}, {"tag": "c:nuggets/iron"}, {"tag": "c:gears/iron"}
    crafted("deep_mud", 4, "building", ingredients=[{"item": "minecraft:mud"}] * 4 + [{"item": "minecraft:water_bucket"}])
    crafted("traction_board", 4, pattern=["NNN", "SDS", "NNN"], key={"N": nugget, "S": {"tag": "minecraft:wooden_slabs"}, "D": {"tag": "c:dyes/orange"}})
    crafted("air_compressor", pattern=["PGR", "IBI", "NDN"], key={"P": {"item": "minecraft:piston"}, "G": gear, "R": {"tag": "c:dusts/redstone"}, "I": iron,
                                                                 "B": {"item": "minecraft:bucket"}, "N": nugget, "D": {"tag": "c:dyes/red"}})
    crafted("tire_gauge", ingredients=[iron, nugget, {"tag": "c:glass_panes"}])
    crafted("foot_pump", ingredients=[iron, iron, {"item": "minecraft:piston"}, {"tag": "c:leathers"}])
    crafted("locking_differentials", ingredients=[gear, gear, iron, iron, {"tag": "c:dusts/redstone"}])

    tagged("minecraft/tags/block/mineable/shovel.json", "deep_mud")
    tagged("minecraft/tags/block/mineable/pickaxe.json", "air_compressor")

    # Mud holes: a few blocks across and three deep, on dry ground where it's wet the rest of the time.
    write(DATA + "/tags/worldgen/biome/has_mud_holes.json", {"values": ["#c:is_swamp", "#minecraft:is_jungle"]})
    write(DATA + "/worldgen/configured_feature/mud_hole.json", {"type": "minecraft:disk", "config": {
        "half_height": 1,
        "radius": {"type": "minecraft:uniform", "min_inclusive": 2, "max_inclusive": 4},
        "state_provider": {"fallback": {"type": "minecraft:simple_state_provider", "state": {"Name": "reikocars:deep_mud"}}, "rules": []},
        "target": {"type": "minecraft:matching_blocks", "blocks": ["minecraft:dirt", "minecraft:grass_block", "minecraft:podzol", "minecraft:mud"]}}})
    write(DATA + "/worldgen/placed_feature/mud_hole.json", {"feature": "reikocars:mud_hole", "placement": [
        {"type": "minecraft:rarity_filter", "chance": 5},
        {"type": "minecraft:in_square"},
        {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
        {"type": "minecraft:random_offset", "xz_spread": 0, "y_spread": -1},
        {"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:matching_blocks", "blocks": ["minecraft:dirt", "minecraft:grass_block", "minecraft:podzol", "minecraft:mud"]}},
        {"type": "minecraft:biome"}]})
    write(DATA + "/neoforge/biome_modifier/mud_holes.json", {"type": "neoforge:add_features", "biomes": "#reikocars:has_mud_holes", "features": "reikocars:mud_hole", "step": "underground_ores"})

    if len(sys.argv) > 1:
        look = Image.new("RGBA", (200 * len(ICONS) + 264, 264), (139, 139, 139, 255))
        for i, name in enumerate(ICONS):
            look.alpha_composite(Image.fromarray(pictures["textures/item/" + name]).resize((192, 192), 0), (i * 200 + 4, 4))
        mud = Image.fromarray(pictures["textures/block/deep_mud"])
        for k in range(4):
            look.alpha_composite(mud.resize((128, 128), 0), (200 * len(ICONS) + 4 + 128 * (k % 2), 4 + 128 * (k // 2)))
        look.save(os.path.join(sys.argv[1], "offroad.png"))


if __name__ == "__main__":
    main()
