"""The Jerry Can: its shape, its colors, and how it's made.

    python3 tools/expedition/assets.py [folder for a look]

It's made of boxes, 16 units tall: red with gasoline in it, yellow with diesel, blue with water, green with nothing, and gray with anything
else. On a car's rack it's drawn smaller (CansView). The texture's 128 across, in quarters: from the front, from the end and from above.
"""
import json
import os
import sys

import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources")
ASSETS, DATA = RES + "/assets/reikocars", RES + "/data/reikocars"

LOADS = {"empty": (92, 102, 66), "gasoline": (186, 40, 34), "diesel": (222, 164, 40), "water": (44, 102, 176), "other": (150, 152, 154)}
X0, X1, Z0, Z1, TOP = 2.2, 13.8, 5.2, 10.8, 12.0
STEEL = (120, 124, 130)

# from, to, and whether it's bare steel instead of painted; a turn about z through a point, if it leans
BOXES = [
    ((X0, .5, Z0 + .6), (X1, TOP, Z1 - .6), 0, None), ((X0 + .6, .5, Z0), (X1 - .6, TOP, Z1), 0, None), ((X0 + .6, 0, Z0 + .6), (X1 - .6, .5, Z1 - .6), 0, None),
    ((X0 + .5, TOP, Z0 + .6), (X1 - .5, TOP + .7, Z1 - .6), 0, None), ((X0 + 1.3, TOP + .7, Z0 + 1.1), (X1 - 1.3, TOP + 1.2, Z1 - 1.1), 0, None),
    # the seam round the middle of it
    ((X0 - .18, .9, 7.75), (X1 + .18, TOP - .4, 8.25), 0, None),
    # the X pressed into both its sides
    *[((7.35, -.4, z0), (8.65, 12.8, z1), 0, (8, 6.2, 8, a)) for a in (45, -45) for z0, z1 in ((Z0 - .28, Z0), (Z1, Z1 + .28))],
    # three handles, and what they stand on
    *[((5.7, 14.5, z - .42), (12.4, 15.4, z + .42), 0, None) for z in (6.2, 8, 9.8)],
    *[((x, TOP + 1.0, 5.8), (x + .8, 14.6, 10.2), 0, None) for x in (6.0, 11.3)],
    # the spout, its cap, and the lever that holds that down
    ((2.7, TOP + .3, 6.9), (4.9, 14.2, 9.1), 0, (3.8, 12.4, 8, 22.5)), ((2.4, 14.2, 6.6), (5.2, 15.1, 9.4), 1, (3.8, 12.4, 8, 22.5)),
    ((3.5, 15.1, 7.5), (6.6, 15.6, 8.5), 1, (3.8, 12.4, 8, 22.5)),
]


def face(side, a, b):
    """Where it's cut from: its own place, seen from that side, in that view's quarter of the texture."""
    if side in ("north", "south"):
        u0, u1, v0, v1, at = a[0], b[0], 16 - b[1], 16 - a[1], (0, 0)
        if side == "north":
            u0, u1 = u1, u0
    elif side in ("east", "west"):
        u0, u1, v0, v1, at = a[2], b[2], 16 - b[1], 16 - a[1], (8, 0)
        if side == "east":
            u0, u1 = u1, u0
    else:
        u0, u1, v0, v1, at = a[0], b[0], a[2], b[2], (0, 8)
    clip = lambda n: min(16.0, max(0.0, n)) / 2
    return [round(at[0] + clip(u0), 4), round(at[1] + clip(v0), 4), round(at[0] + clip(u1), 4), round(at[1] + clip(v1), 4)]


def model():
    out = []
    for a, b, bare, turn in BOXES:
        faces = {side: {"uv": face(side, a, b) if not bare else [8.5, 8.5, 11, 11], "texture": "#can"} for side in ("north", "south", "east", "west", "up", "down")}
        one = {"from": [round(n, 3) for n in a], "to": [round(n, 3) for n in b], "faces": faces}
        if turn:
            one["rotation"] = {"origin": list(turn[:3]), "axis": "z", "angle": turn[3]}
        out.append(one)
    return out


def noise(seed, shape, step):
    rng = np.random.default_rng(seed)
    small = rng.random((shape[0] // step + 2, shape[1] // step + 2))
    big = np.asarray(Image.fromarray((small * 255).astype(np.uint8)).resize((shape[1] + step, shape[0] + step), Image.BICUBIC), float) / 255
    return big[:shape[0], :shape[1]] * 2 - 1


def picture(load):
    base = np.array(LOADS[load], float)
    im = np.zeros((128, 128, 3))
    grain = .035 * noise(4, (128, 128), 1) + .05 * noise(5, (128, 128), 6) + .05 * noise(6, (128, 128), 20)
    shade = np.ones((128, 128))
    y = np.arange(64)[:, None] / 4.0  # units down from the top
    # Lighter toward the top, dirtier at the foot, and dark in the corners where boxes meet.
    down = 1.10 - .20 * np.clip((y - 3) / 13, 0, 1)
    shade[:64, :64] *= down
    shade[:64, 64:] *= down * .93
    shade[64:, :64] *= 1.12
    x = np.arange(64)[None, :] / 4.0
    for edge in (X0, X1):  # (a worn edge catches the light)
        shade[:64, :64] *= 1 + .16 * np.exp(-((x - edge) / .28) ** 2)
    shade[:64, :64] *= 1 - .16 * np.exp(-((y - (16 - TOP)) / .25) ** 2) - .22 * np.clip((y - 14.6) / 1.4, 0, 1)
    im[:] = base[None, None] * (shade * (1 + grain))[..., None]
    # Chips down to bare steel, along the bottom and the edges.
    rng = np.random.default_rng(11)
    for _ in range(46):
        cx, cy = rng.choice([X0 + .2, X1 - .2, rng.uniform(X0, X1)]) * 4, (16 - rng.choice([rng.uniform(0, 1.2), rng.uniform(0, TOP)])) * 4
        for _ in range(rng.integers(1, 5)):
            px, py = int(np.clip(cx + rng.integers(-1, 2), 0, 63)), int(np.clip(cy + rng.integers(-1, 2), 0, 63))
            im[py, px] = np.array(STEEL) * rng.uniform(.8, 1.15)
    # What it holds, stenciled across the middle.
    steel = np.array(STEEL, float)[None, None] * (1 + 2.2 * grain[64:, 64:, None])
    im[64:, 64:] = steel
    return np.dstack([np.clip(im, 0, 255), np.full((128, 128), 255)]).astype(np.uint8)


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(json.dumps(data, indent=2) + "\n")


DISPLAY = {
    "gui": {"rotation": [20, 205, 0], "translation": [0, 0, 0], "scale": [.94, .94, .94]},
    "ground": {"translation": [0, 2, 0], "scale": [.42, .42, .42]},
    "fixed": {"scale": [.9, .9, .9]},
    "head": {"translation": [0, 12, 0]},
    "thirdperson_righthand": {"rotation": [0, 90, 0], "translation": [0, -2.5, 1], "scale": [.5, .5, .5]},
    "thirdperson_lefthand": {"rotation": [0, 90, 0], "translation": [0, -2.5, 1], "scale": [.5, .5, .5]},
    "firstperson_righthand": {"rotation": [0, 60, 0], "translation": [1, 1, 0], "scale": [.5, .5, .5]},
    "firstperson_lefthand": {"rotation": [0, 60, 0], "translation": [1, 1, 0], "scale": [.5, .5, .5]},
}


def main():
    name = "jerry_can"
    for load in LOADS:
        Image.fromarray(picture(load)).convert("RGB").save("%s/textures/item/%s_%s.png" % (ASSETS, name, load), optimize=True)
        if load != "empty":
            write("%s/models/item/%s_%s.json" % (ASSETS, name, load), {"parent": "reikocars:item/" + name, "textures": {"can": "reikocars:item/%s_%s" % (name, load), "particle": "reikocars:item/%s_%s" % (name, load)}})
    # (Which it is follows JerryCanItem.Load: 1 with nothing in it, then these.)
    write("%s/models/item/%s.json" % (ASSETS, name), {
        "gui_light": "side", "textures": {"can": "reikocars:item/jerry_can_empty", "particle": "reikocars:item/jerry_can_empty"}, "elements": model(), "display": DISPLAY,
        "overrides": [{"predicate": {"reikocars:load": n}, "model": "reikocars:item/%s_%s" % (name, load)} for n, load in ((2, "gasoline"), (3, "diesel"), (4, "water"), (5, "other"))]})
    iron = {"tag": "c:ingots/iron"}
    write(DATA + "/recipe/jerry_can.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["NI ", "IBI", "III"],
                                            "key": {"I": iron, "N": {"tag": "c:nuggets/iron"}, "B": {"item": "minecraft:bucket"}}, "result": {"count": 1, "id": "reikocars:jerry_can"}})


if __name__ == "__main__":
    main()
