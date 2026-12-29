"""Draws what a food truck sells: the same shapes as the giant ones on its roof (tools/models/custom_campers.py), without what they stand on.

    python3 tools/custom/foods.py [--look OUT.png]
"""
import json
import math
import os
import sys
import types

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../models"))
import custom  # noqa: E402
import custom_campers as C  # noqa: E402
import icons as I  # noqa: E402
import mats as M  # noqa: E402

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/assets/reikocars/")
ROOF = types.SimpleNamespace(W=15.0, xr=14.0)
CHIP = M.flat((244, 200, 92), 0.10, edged=False)


def chips(m, spots, seed, length, thick, top):
    """Chips, standing about in something."""
    rng = np.random.RandomState(seed)
    for x, z in spots:
        h, a, b = length * (0.75 + 0.45 * rng.rand()), rng.rand() * 24 - 12, rng.rand() * 24 - 12
        m.box("trim", x - thick, top, z - thick, x + thick, top + h, z + thick, CHIP, rot=(a, rng.rand() * 60 - 30, b), name="chip", share="chip%d" % rng.randint(4))


def fries(m):
    """In a red carton, with one that's trying to get away."""
    red, white = M.flat((206, 40, 36), 0.04, edged=False), M.flat((244, 240, 230), 0.03, edged=False)
    chips(m, [(-3.6 + 1.45 * i, -1.2 + 1.2 * j) for i in range(6) for j in range(3)], 4, 9.0, 0.52, 4.6)
    front = lambda x: 9.0 - 2.2 * math.cos(x / 4.6 * math.pi / 2)  # lower in the middle
    n = 8
    for i in range(n):
        x0, x1 = -4.6 + 9.2 * i / n, -4.6 + 9.2 * (i + 1) / n
        low = lambda x: x * 0.74
        for z, zz, q, top in ((-2.4, -1.7, -1, front), (2.4, 1.7, 1, lambda x: 11.4 + 0.8 * math.cos(x / 4.6 * math.pi / 2))):
            m.panel("trim", [(low(x0), 0, zz), (low(x1), 0, zz), (x1, top(x1), z), (x0, top(x0), z)], red, out=(0, 0, q), back=white, name="carton")
    for q in (-1, 1):
        m.panel("trim", [(q * 4.6 * 0.74, 0, -1.7), (q * 4.6 * 0.74, 0, 1.7), (q * 4.6, 11.4, 2.4), (q * 4.6, 9.0, -2.4)], red, out=(q, 0, 0), back=white, name="carton")
    for i in range(10):  # a smile on it
        t0, t1 = math.pi * (1.15 + 0.7 * i / 10), math.pi * (1.15 + 0.7 * (i + 1) / 10)
        z = lambda y: -1.7 - 0.7 * y / 9.0 - 0.12
        p = lambda t: (2.4 * math.cos(t), 5.4 + 2.2 * math.sin(t), z(5.4 + 2.2 * math.sin(t)))
        m.rod("trim", p(t0), p(t1), 0.42, M.flat((250, 206, 60), 0.02, edged=False), "smile", square=False)


def fish_and_chips(m):
    """On yesterday's paper, with a slice of lemon."""
    paper = M.flat((236, 232, 218), 0.04, edged=False)

    def news(F, rgba):
        rgba[..., :3] = (238, 234, 220)
        line = (F.y % 1.3 < 0.5) & ((F.x * 1.7 + np.floor(F.y / 1.3) * 2.3) % 4.4 < 3.7)
        rgba[line, :3] = (150, 148, 142)
    rng = np.random.RandomState(9)
    for i in range(26):  # a heap of chips behind it
        x, z = -5.6 + 11.2 * rng.rand(), 1.6 + 3.0 * rng.rand()
        h = 5.0 + 3.4 * rng.rand() + 1.6 * math.cos(x / 5.6 * math.pi / 2)
        m.box("trim", x - 0.62, 1.0, z - 0.62, x + 0.62, 1.0 + h, z + 0.62, CHIP, rot=(rng.rand() * 30 - 10, rng.rand() * 60 - 30, rng.rand() * 50 - 25), name="chip", share="chip%d" % rng.randint(4))
    batter = M.on(M.flat((214, 142, 56), 0.10, edged=False), C.blister)
    C.capsule(m, 3.6, 7.4, 2.6, batter, "fish", 12, 1.6)
    for q in (-1, 1):
        m.panel("trim", [(6.4, 5.0, 0), (10.2, 6.6 + q * 2.4, 0), (8.6, 6.0, 0)], batter, out=(0, 0, -1), back=batter, name="tail")
    # the tray: paper, folded up all round
    rim, low = [(-8.2, -4.2), (8.2, -4.2), (8.2, 5.8), (-8.2, 5.8)], [(-6.4, -2.8), (6.4, -2.8), (6.4, 4.4), (-6.4, 4.4)]
    tall = (3.2, 3.6, 4.4, 3.6)
    m.panel("trim", [(x, 0.2, z) for x, z in low], paper, out=(0, 1, 0), name="paper")
    for i in range(4):
        j = (i + 1) % 4
        m.panel("trim", [(low[i][0], 0, low[i][1]), (low[j][0], 0, low[j][1]), (rim[j][0], tall[j], rim[j][1]), (rim[i][0], tall[i], rim[i][1])], news,
                out=((0, -0.3, -1), (1, -0.3, 0), (0, -0.3, 1), (-1, -0.3, 0))[i], back=paper, name="paper")
    peel, inside = M.flat((244, 206, 48), 0.03, edged=False), M.flat((252, 238, 150), 0.04, edged=False)
    for i in range(8):  # half a slice of lemon
        t0, t1 = math.pi * i / 8, math.pi * (i + 1) / 8
        e = lambda t, r: (-4.6 + r * math.cos(t), 4.4 + r * math.sin(t), -3.1)
        m.panel("trim", [e(t0, 0), e(t0, 2.4), e(t1, 2.4), e(t1, 0)], inside, out=(0, 0, -1), back=inside, name="lemon")
        m.rod("trim", e(t0, 2.6), e(t1, 2.6), 0.36, peel, "peel", square=False)


#        what it's shaped like, and where it's seen from (round, then up)
FOODS = {"burger": (C.roofext_burger, (-36, 16)), "hot_dog": (C.roofext_hot_dog, (-30, 30)), "taco": (C.roofext_taco, (-24, 20)), "pizza_slice": (C.roofext_pizza, (-22, 10)),
         "fries": (fries, (-24, 14)), "fish_and_chips": (fish_and_chips, (-24, 28)), "donut": (C.roofext_donut, (-26, 12)), "coffee": (C.roofext_coffee, (-30, 16))}


def shape(fn):
    """One of them, without feet, rails or struts."""
    box, rod, tube, feet = custom.Part.box, custom.Part.rod, C.P.tube, C.feet
    skip = lambda f: lambda *a, **k: None if any(isinstance(v, str) and v.startswith("sign_") for v in list(a) + list(k.values())) else f(*a, **k)
    custom.Part.box, custom.Part.rod, C.P.tube, C.feet = skip(box), skip(rod), skip(tube), lambda *a: None
    try:
        whole = custom.make("food", "one", (lambda m: fn(m)) if fn in (fries, fish_and_chips) else (lambda m: fn(m, ROOF)), "one").picture()
        return custom.together([(whole, (0, 0, 0))])
    finally:
        custom.Part.box, custom.Part.rod, C.P.tube, C.feet = box, rod, tube, feet


if __name__ == "__main__":
    look = sys.argv[sys.argv.index("--look") + 1] if "--look" in sys.argv else None
    shown = []
    for id, (fn, at) in FOODS.items():
        _, black, cover = I.shots(shape(fn), at)
        on = cover > 0.42
        im = I.layer(I.outline(np.clip(I.crisp(black) * 1.12 + 10, 0, 255), on), on)
        im.save(RES + "textures/item/%s.png" % id, optimize=True)
        with open(RES + "models/item/%s.json" % id, "w") as f:
            json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/" + id}}, f, indent=2)
        shown.append(im)
    if look:
        sheet = Image.new("RGBA", (len(shown) * 68, 68), (139, 139, 139, 255))
        for k, im in enumerate(shown):
            sheet.alpha_composite(im, (k * 68 + 2, 2))
        sheet.resize((sheet.width * 2, sheet.height * 2), 0).save(look)
