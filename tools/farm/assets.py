"""Makes what lies in a field: swaths of grass, hay, straw and wheat, bales square and round, and mown grass. Their pictures and shapes, what they
drop, what they're made into and the tags they're in. Needs numpy and Pillow.

    python3 tools/farm/assets.py

(The words for them, and for all that custom tractors say, are in tools/farm/words.py; the tractors themselves are in tools/custom/farmlist.py.)
"""
import json
import math
import os

import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../..")
RES = os.path.join(ROOT, "src/main/resources")
ASSETS = os.path.join(RES, "assets/reikocars")
DATA = os.path.join(RES, "data")
N = 64

# dark, middling and light stalks of each, and what's under them all
STALKS = {
    "grass": [(66, 104, 38), (88, 132, 50), (112, 156, 66), (132, 170, 84)],
    "hay": [(122, 124, 62), (150, 148, 78), (176, 170, 98), (194, 186, 118)],
    "straw": [(168, 138, 74), (196, 166, 96), (218, 190, 120), (234, 210, 148)],
    "wheat": [(150, 112, 34), (184, 144, 44), (212, 172, 62), (230, 196, 92)],
}


def put(path, text):
    path = os.path.join(RES, path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(text if isinstance(text, str) else json.dumps(text, indent=2) + "\n")


def picture(name, im):
    path = os.path.join(ASSETS, "textures", name + ".png")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    im.save(path, optimize=True)


def stalks(size, kind, count, rng, way=None, spread=math.pi, long=(9, 20), base=None):
    """Stalks lying every way (or `way`, give or take `spread`), some over others; they go on over the edges, so it joins up with itself."""
    w, h = size
    im = Image.new("RGBA", (w * 3, h * 3), (0, 0, 0, 0) if base is None else base + (255,))
    draw = ImageDraw.Draw(im)
    colors = STALKS[kind]
    for i in range(count):
        x, y = rng.uniform(0, w), rng.uniform(0, h)
        a = rng.uniform(0, math.pi) if way is None else way + rng.normal(0, spread)
        n = rng.uniform(*long) / 2
        # (what's on top is lighter)
        c = np.array(colors[min(len(colors) - 1, int(rng.uniform(0, 1.6) + 2.6 * i / count))]) * rng.uniform(0.92, 1.08)
        c = tuple(int(v) for v in np.clip(c, 0, 255))
        dark = tuple(int(v * 0.72) for v in c)
        dx, dy = math.cos(a) * n, math.sin(a) * n
        bend = rng.uniform(-1.5, 1.5)
        for ox in range(3):
            for oy in range(3):
                px, py = x + ox * w, y + oy * h
                path = [(px - dx, py - dy), (px + bend, py - bend), (px + dx, py + dy)]
                draw.line([(q[0], q[1] + 1) for q in path], fill=dark + (255,), width=1)
                draw.line(path, fill=c + (255,), width=1)
    return im.crop((w, h, w * 2, h * 2))


def tinted(im, k):
    a = np.asarray(im).astype(float)
    a[..., :3] = np.clip(a[..., :3] * k, 0, 255)
    return Image.fromarray(a.astype(np.uint8))


# ---- a swath: a mat of stalks above, and loose ones below, on one picture

def swath_picture(kind, rng):
    im = Image.new("RGBA", (N, N * 2))
    im.paste(stalks((N, N), kind, 330, rng, base=tuple(int(v * 0.55) for v in STALKS[kind][0])), (0, 0))
    im.paste(stalks((N, N), kind, 92, rng, long=(12, 26)), (0, N))
    picture("block/swath_" + kind, im)


class Shape:
    """Faces for an OBJ model, in pixels: x and z from 0 to 16, y up. Pictures' corners go from 0 to 1, down."""

    def __init__(self, title):
        self.title, self.v, self.vt, self.vn, self.f = title, {}, {}, {}, []

    @staticmethod
    def ref(to, t):
        t = " ".join(("%.5f" % (x + 0.0)).rstrip("0").rstrip(".") if abs(x) > 5e-6 else "0" for x in t)
        return to.setdefault(t, len(to) + 1)

    def quad(self, pts, uv, both=False, up=False):
        """`up`: lit as what lies flat is, whichever way it faces."""
        pts = np.array(pts, float)
        n = np.cross(pts[1] - pts[0], pts[3] - pts[0])
        if np.linalg.norm(n) < 1e-9:
            n = np.cross(pts[2] - pts[1], pts[3] - pts[1])
        n = n / np.linalg.norm(n)
        for turned in ((False, True) if both else (False,)):
            q, t, m = (pts[::-1], uv[::-1], -n) if turned else (pts, uv, n)
            k = self.ref(self.vn, (0, 1, 0) if up else m)
            self.f.append(" ".join("%d/%d/%d" % (self.ref(self.v, p / 16), self.ref(self.vt, (u, 1 - v)), k) for p, (u, v) in zip(q, t)))

    def save(self, name):
        out = ["# %s, written by tools/farm/assets.py" % self.title, "mtllib reikocars:models/block/blocks.mtl"]
        for k, to in (("v", self.v), ("vt", self.vt), ("vn", self.vn)):
            out += ["%s %s" % (k, t) for t in to]
        put("assets/reikocars/models/block/%s.obj" % name, "\n".join(out + ["usemtl plain"] + ["f " + f for f in self.f]) + "\n")


def swath_shape(layers, rng):
    """Thin, it's loose stalks you can see the ground through; thick, a mound. Either way some stick up out of it."""
    s = Shape("A swath, %d deep" % layers)
    high = 0.4 + layers * 1.45
    if layers <= 2:
        for i in range(layers + 1):
            y = 0.35 + i * 0.75
            u, v = rng.integers(0, 4, 2) / 4
            s.quad([(0, y, 16), (16, y, 16), (16, y, 0), (0, y, 0)], [(0, 1), (1, 1), (1, 0.5), (0, 0.5)] if i % 2 else [(1, 1), (1, 0.5), (0, 0.5), (0, 1)], both=True)
    else:
        g = 6
        at = np.zeros((g + 1, g + 1))
        for i in range(g + 1):
            for j in range(g + 1):
                edge = min(i, j, g - i, g - j)
                at[i, j] = high * (0.42, 0.80, 0.95, 1.0)[min(edge, 3)] * rng.uniform(0.86, 1.1)
        c = 16 / g
        for i in range(g):
            for j in range(g):
                u0, v0, u1, v1 = i / g, j / g / 2, (i + 1) / g, (j + 1) / g / 2
                s.quad([(i * c, at[i, j + 1], (j + 1) * c), ((i + 1) * c, at[i + 1, j + 1], (j + 1) * c), ((i + 1) * c, at[i + 1, j], j * c), (i * c, at[i, j], j * c)],
                       [(u0, v1), (u1, v1), (u1, v0), (u0, v0)])
        for i in range(g):
            a, b = i * c, (i + 1) * c
            v = lambda h: h / 16 / 2
            for (p, q, ha, hb) in (((a, 16), (b, 16), at[i, g], at[i + 1, g]), ((b, 0), (a, 0), at[i + 1, 0], at[i, 0]), ((16, b), (16, a), at[g, i + 1], at[g, i]), ((0, a), (0, b), at[0, i], at[0, i + 1])):
                s.quad([(p[0], 0, p[1]), (q[0], 0, q[1]), (q[0], hb, q[1]), (p[0], ha, p[1])], [(i / g, v(ha)), ((i + 1) / g, v(hb)), ((i + 1) / g, 0), (i / g, 0)])
    for k in range(5 + layers // 2):
        x, z, a = rng.uniform(3, 13), rng.uniform(3, 13), rng.uniform(0, math.pi)
        r, h = rng.uniform(2.5, 4.5), rng.uniform(1.2, 2.4)
        dx, dz = math.cos(a) * r, math.sin(a) * r
        y = max(0.2, high * 0.72 - 0.4)
        lean = rng.uniform(-1.2, 1.2)
        u = rng.uniform(0, 0.5)
        v = 0.5 + rng.uniform(0, 0.3)
        s.quad([(x - dx, y, z - dz), (x + dx, y, z + dz), (x + dx + lean, y + h, z + dz + lean), (x - dx + lean, y + h, z - dz + lean)],
               [(u, v + 0.18), (u + 0.5, v + 0.18), (u + 0.5, v), (u, v)], both=True, up=True)
    s.save("swath_%d" % layers)


# ---- bales

def twine(im, rows, along=True):
    d = ImageDraw.Draw(im)
    for r in rows:
        for k, c in ((-1, (70, 52, 30)), (0, (168, 88, 52)), (1, (206, 124, 74)), (2, (92, 66, 38))):
            d.line([(0, r + k), (N, r + k)] if along else [(r + k, 0), (r + k, N)], fill=c + (255,))


def bale_pictures(name, kind, rng):
    dark = tuple(int(v * 0.6) for v in STALKS[kind][0])
    side = stalks((N, N), kind, 420, rng, way=0.0, spread=0.16, long=(10, 26), base=dark)
    # It's packed in slices, one after another.
    a = np.asarray(side).astype(float)
    for x in range(0, N, 8):
        a[:, x, :3] *= 0.80
        a[:, (x + 1) % N, :3] *= 1.05
    side = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))
    side = side.rotate(90)
    twine(side, (15, 47), along=False)
    picture("block/%s_side" % name, side)
    top = Image.new("RGBA", (N, N), dark + (255,))
    d = ImageDraw.Draw(top)
    for i in range(1500):
        x, y = rng.uniform(0, N, 2)
        c = tuple(int(v * rng.uniform(0.85, 1.05)) for v in STALKS[kind][rng.integers(0, 4)])
        if rng.random() < 0.4:
            r = 1.0
            d.ellipse([x - r, y - r, x + r, y + r], fill=c + (255,))
            d.point((x, y), fill=dark + (255,))
        else:
            a = rng.uniform(0, math.pi)
            d.line([(x, y), (x + 4 * math.cos(a), y + 4 * math.sin(a))], fill=c + (255,))
    d.rectangle([0, 0, N - 1, N - 1], outline=tuple(int(v * 0.8) for v in STALKS[kind][1]) + (255,))
    twine(top, (15, 47), along=False)
    picture("block/%s_top" % name, top)


def round_picture(name, kind, rng):
    """Its side, with a net round it, and an end, rolled up like a carpet."""
    dark = tuple(int(v * 0.6) for v in STALKS[kind][0])
    im = Image.new("RGBA", (N * 2, N), dark + (255,))
    side = stalks((N, N), kind, 520, rng, way=math.pi / 2, spread=0.5, long=(8, 18), base=dark)
    net = Image.new("RGBA", (N, N), (0, 0, 0, 0))
    d = ImageDraw.Draw(net)
    for i in range(-N, N * 2, 8):
        d.line([(i, 0), (i + 16, N)], fill=(236, 236, 226, 62))
        d.line([(i + 16, 0), (i, N)], fill=(236, 236, 226, 46))
    im.paste(Image.alpha_composite(side, net), (0, 0))
    end = np.zeros((N, N, 4))
    rows, cols = np.mgrid[0:N, 0:N]
    x, y = cols - 31.5, rows - 31.5
    r, t = np.hypot(x, y), np.arctan2(y, x)
    turn = (r / 5.0 - t / (2 * math.pi)) % 1.0
    grain = rng.random((N, N))
    fine = np.sin(t * 60 + r * 2.0 + 6 * grain)
    colors = np.array(STALKS[kind], float)
    pick = np.clip((turn * 2.2 + 0.7 * fine + grain).astype(int), 0, 3)
    end[..., :3] = colors[pick] * (0.70 + 0.34 * np.clip(turn * 4, 0, 1))[..., None] * (0.9 + 0.2 * grain)[..., None]
    end[..., 3] = 255
    im.paste(Image.fromarray(np.clip(end, 0, 255).astype(np.uint8)), (N, 0))
    picture("block/" + name, im)


def round_shape(eaten, rng):
    """Lying along x. Animals start at the top."""
    s = Shape("A round bale, eaten %d times" % eaten)
    m = 24
    ring = []
    for i in range(m):
        a = 2 * math.pi * i / m
        y, z = 8 + 8 * math.sin(a), 8 + 8 * math.cos(a)
        if y > 8 and eaten:
            y = 8 + (y - 8) * (1 - 0.27 * eaten) + rng.uniform(-0.7, 0.2) * eaten * 0.8
        ring.append((max(0.0, y), z))
    for i in range(m):
        (y0, z0), (y1, z1) = ring[i], ring[(i + 1) % m]
        s.quad([(16, y0, z0), (16, y1, z1), (0, y1, z1), (0, y0, z0)], [(0.5, i / m * 3 % 1), (0.5, i / m * 3 % 1 + 3 / m), (0, i / m * 3 % 1 + 3 / m), (0, i / m * 3 % 1)])
        for x, way in ((16, -1), (0, 1)):
            pts = [(x, 8 if not eaten else 6, 8), (x, y0, z0), (x, y1, z1)]
            uv = [(0.75, 0.5 if not eaten else 1 - 6 / 16)] + [(0.5 + z / 32, 1 - y / 16) for y, z in ((y0, z0), (y1, z1))]
            pts, uv = pts + [pts[2]], uv + [uv[2]]
            if way < 0:
                pts, uv = [pts[0], pts[2], pts[1], pts[1]], [uv[0], uv[2], uv[1], uv[1]]
            else:
                pts, uv = [pts[0], pts[1], pts[2], pts[2]], [uv[0], uv[1], uv[2], uv[2]]
            s.quad(pts, uv)
    # what's been pulled out of it, round the foot
    s.save("round_bale_%d" % eaten)


# ---- mown grass: in grays, for the game to color as it does grass

def mown(rng):
    """Short and even, with the light on it one way or the other."""
    base = rng.normal(0, 1, (N, N))
    fine = base * 0.5 + np.roll(base, 1, 0) * 0.35 + np.roll(base, 2, 0) * 0.15
    for name, level, contrast in (("", 148, 9), ("_light", 171, 8), ("_dark", 121, 8)):
        g = np.clip(level + fine * contrast, 0, 255)
        lines = 3 * np.sin(np.arange(N) * 2 * math.pi / 8)[:, None]
        g = np.clip(g + (lines if name else 0), 0, 255).astype(np.uint8)
        picture("block/mown_grass_top" + name, Image.merge("RGB", [Image.fromarray(g)] * 3))


# ---- loose, in the hand

def bundle(name, kind, rng):
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    for i in range(70):
        u = i / 70
        x = 16 + rng.normal(0, 5.5)
        y = 24 - rng.uniform(0, 12) * math.exp(-((x - 16) / 8) ** 2)
        a = rng.uniform(-0.5, 0.5) + (0.35 if x < 16 else -0.35)
        n = rng.uniform(4, 8)
        c = tuple(int(v * rng.uniform(0.92, 1.06)) for v in STALKS[kind][min(3, int(u * 3 + rng.uniform(0, 1.3)))])
        p, q = (x - n * math.cos(a), y - n * math.sin(a)), (x + n * math.cos(a), y + n * math.sin(a))
        d.line([(p[0], p[1] + 1), (q[0], q[1] + 1)], fill=tuple(int(v * 0.62) for v in c) + (255,))
        d.line([p, q], fill=c + (255,))
    picture("item/" + name, im)
    put("assets/reikocars/models/item/%s.json" % name, {"parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/" + name}})


# ---- models, drops, recipes and tags

def models():
    kinds = list(STALKS)
    states = {}
    for kind in kinds:
        for n in range(1, 9):
            put("assets/reikocars/models/block/swath_%s_%d.json" % (kind, n), {
                "parent": "block/block", "textures": {"all": "reikocars:block/swath_" + kind, "particle": "reikocars:block/swath_" + kind},
                "loader": "neoforge:obj", "model": "reikocars:models/block/swath_%d.obj" % n, "render_type": "minecraft:cutout"})
            states["kind=%s,layers=%d" % (kind, n)] = [{"model": "reikocars:block/swath_%s_%d" % (kind, n)} | ({"y": y} if y else {}) for y in (0, 90, 180, 270)]
    put("assets/reikocars/blockstates/swath.json", {"variants": states})
    for name in ("straw_bale", "meadow_bale"):
        tex = {"end": "reikocars:block/%s_top" % name, "side": "reikocars:block/%s_side" % name}
        put("assets/reikocars/models/block/%s.json" % name, {"parent": "minecraft:block/cube_column", "textures": tex})
        put("assets/reikocars/models/block/%s_horizontal.json" % name, {"parent": "minecraft:block/cube_column_horizontal", "textures": tex})
        put("assets/reikocars/models/item/%s.json" % name, {"parent": "reikocars:block/" + name})
        put("assets/reikocars/blockstates/%s.json" % name, {"variants": {
            "axis=x": {"model": "reikocars:block/%s_horizontal" % name, "x": 90, "y": 90}, "axis=y": {"model": "reikocars:block/" + name}, "axis=z": {"model": "reikocars:block/%s_horizontal" % name, "x": 90}}})
    for name in ("round_hay_bale", "round_wheat_bale", "round_straw_bale"):
        states = {}
        for eaten in range(4):
            model = name + ("_%d" % eaten if eaten else "")
            put("assets/reikocars/models/block/%s.json" % model, {
                "parent": "block/block", "textures": {"all": "reikocars:block/" + name, "particle": "reikocars:block/" + name},
                "loader": "neoforge:obj", "model": "reikocars:models/block/round_bale_%d.obj" % eaten, "render_type": "minecraft:solid"})
            states["axis=x,eaten=%d" % eaten] = {"model": "reikocars:block/" + model}
            states["axis=z,eaten=%d" % eaten] = {"model": "reikocars:block/" + model, "y": 90}
        put("assets/reikocars/blockstates/%s.json" % name, {"variants": states})
        put("assets/reikocars/models/item/%s.json" % name, {"parent": "reikocars:block/" + name})
    states = {}
    for stripe, tail in (("none", ""), ("light", "_light"), ("dark", "_dark")):
        put("assets/reikocars/models/block/mown_grass%s.json" % tail, {"parent": "minecraft:block/grass_block", "render_type": "minecraft:cutout_mipped", "textures": {"top": "reikocars:block/mown_grass_top" + tail}})
        states["stripe=" + stripe] = [{"model": "reikocars:block/mown_grass" + tail}] + ([{"model": "reikocars:block/mown_grass", "y": y} for y in (90, 180, 270)] if stripe == "none" else [])
    put("assets/reikocars/blockstates/mown_grass.json", {"variants": states})
    put("assets/reikocars/models/item/mown_grass.json", {"parent": "reikocars:block/mown_grass"})


def drops():
    def table(name, pools):
        put("data/reikocars/loot_table/blocks/%s.json" % name, {"type": "minecraft:block", "pools": pools, "random_sequence": "reikocars:blocks/" + name})
    whole = {"condition": "minecraft:survives_explosion"}
    for name in ("straw_bale", "meadow_bale"):
        table(name, [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "reikocars:" + name}], "conditions": [whole]}])

    def state(block, **to):
        return {"condition": "minecraft:block_state_property", "block": "reikocars:" + block, "properties": {k: str(v) for k, v in to.items()}}
    for name, square in (("round_hay_bale", "reikocars:meadow_bale"), ("round_wheat_bale", "minecraft:hay_block"), ("round_straw_bale", "reikocars:straw_bale")):
        table(name, [{"rolls": 1, "entries": [{"type": "minecraft:alternatives", "children": [{"type": "minecraft:item", "name": "reikocars:" + name, "conditions": [state(name, eaten=0)]}] + [
            {"type": "minecraft:item", "name": square, "conditions": [state(name, eaten=k)], "functions": [{"function": "minecraft:set_count", "count": 4 - k}]} for k in (1, 2, 3)]}], "conditions": [whole]}])
    loose = {"grass": "reikocars:grass_clippings", "hay": "reikocars:loose_hay", "straw": "reikocars:straw", "wheat": "minecraft:wheat"}
    table("swath", [{"rolls": 1, "entries": [{"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": item, "conditions": [state("swath", kind=kind)],
         "functions": [{"function": "minecraft:set_count", "count": n, "conditions": [state("swath", layers=n)]} for n in range(2, 9)]} for kind, item in loose.items()]}]}])
    silk = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
    table("mown_grass", [{"rolls": 1, "entries": [{"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": "reikocars:mown_grass", "conditions": [silk]}, {"type": "minecraft:item", "name": "minecraft:dirt", "conditions": [whole]}]}]}])

    def find(item, weight, low=1, high=1):
        return {"type": "minecraft:item", "name": item, "weight": weight} | ({"functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": low, "max": high}}]} if high > 1 else {})
    put("data/reikocars/loot_table/gameplay/plowed_up.json", {"type": "minecraft:empty", "pools": [{"rolls": 1, "entries": [
        find("minecraft:flint", 24, 1, 3), find("minecraft:bone", 18, 1, 2), find("minecraft:brick", 14, 1, 3), find("minecraft:clay_ball", 14, 1, 4), find("minecraft:iron_nugget", 14, 2, 7),
        find("minecraft:gold_nugget", 8, 1, 4), find("reikocars:scrap_metal", 12), find("minecraft:potato", 8), find("minecraft:glass_bottle", 8), find("minecraft:leather_boots", 3), find("minecraft:bowl", 4),
        find("minecraft:arrow", 5, 1, 3), find("minecraft:horse_armor".replace("horse", "iron_horse"), 1), find("minecraft:emerald", 3), find("minecraft:plenty_pottery_sherd", 2), find("minecraft:sheaf_pottery_sherd", 2),
        find("minecraft:shelter_pottery_sherd", 2), find("minecraft:friend_pottery_sherd", 2)]}], "random_sequence": "reikocars:gameplay/plowed_up"})


def recipes():
    def shapeless(name, of, makes, count, group=None):
        put("data/reikocars/recipe/%s.json" % name, {"type": "minecraft:crafting_shapeless", "category": "misc"} | ({"group": group} if group else {}) | {
            "ingredients": [{"item": i} for i in of], "result": {"id": makes, "count": count}})
    for loose, bale in (("reikocars:loose_hay", "reikocars:meadow_bale"), ("reikocars:straw", "reikocars:straw_bale")):
        name = bale.split(":")[1]
        put("data/reikocars/recipe/%s.json" % name, {"type": "minecraft:crafting_shaped", "category": "building", "pattern": ["###"] * 3, "key": {"#": {"item": loose}}, "result": {"id": bale, "count": 1}})
        shapeless(loose.split(":")[1], [bale], loose, 9)
    for name, bale in (("round_hay_bale", "reikocars:meadow_bale"), ("round_wheat_bale", "minecraft:hay_block"), ("round_straw_bale", "reikocars:straw_bale")):
        shapeless(name + "_unrolled", ["reikocars:" + name], bale, 4)
    # Clippings dry by a fire as well as in the sun; and straw goes into bricks of mud, as it always has.
    for how, time in (("smelting", 200), ("smoking", 100), ("campfire_cooking", 300)):
        put("data/reikocars/recipe/loose_hay_from_%s.json" % how, {"type": "minecraft:" + how, "category": "misc", "ingredient": {"item": "reikocars:grass_clippings"},
                                                                     "result": {"id": "reikocars:loose_hay"}, "experience": 0.0, "cookingtime": time} if how != "campfire_cooking" else {
            "type": "minecraft:campfire_cooking", "ingredient": {"item": "reikocars:grass_clippings"}, "result": {"id": "reikocars:loose_hay"}, "experience": 0.0, "cookingtime": time})
    shapeless("packed_mud_from_straw", ["minecraft:mud", "reikocars:straw"], "minecraft:packed_mud", 1)


def tag(path, values):
    """Adds to a tag what isn't in it yet."""
    file = os.path.join(DATA, path)
    have = json.load(open(file, encoding="utf-8")) if os.path.exists(file) else {"values": []}
    have["values"] += [v for v in values if v not in have["values"]]
    put("data/" + path, have)


def tags():
    mod = lambda *names: ["reikocars:" + n for n in names]
    bales = mod("straw_bale", "meadow_bale", "round_hay_bale", "round_wheat_bale", "round_straw_bale")
    tag("reikocars/tags/block/mown.json", ["minecraft:short_grass", "minecraft:tall_grass", "minecraft:fern", "minecraft:large_fern"])
    tag("reikocars/tags/block/tall_crops.json", ["minecraft:sugar_cane", "minecraft:bamboo"])
    tag("reikocars/tags/block/bales.json", ["minecraft:hay_block"] + bales)
    tag("reikocars/tags/block/gives_straw.json", ["minecraft:wheat"] + [{"id": i, "required": False} for i in ("farmersdelight:rice_panicles", "croptopia:barley_crop", "croptopia:rice_crop", "croptopia:oat_crop",
                                                                                                                  "croptopia:rye_crop", "supplementaries:flax")])
    tag("reikocars/tags/block/vine_fruit.json", ["minecraft:pumpkin", "minecraft:melon"])
    tag("minecraft/tags/block/dirt.json", mod("mown_grass"))
    tag("minecraft/tags/block/animals_spawnable_on.json", mod("mown_grass"))
    tag("minecraft/tags/block/mineable/shovel.json", mod("mown_grass"))
    tag("minecraft/tags/block/mineable/hoe.json", mod("swath") + bales)
    for animal in ("cow", "sheep", "goat", "llama", "horse"):
        tag("minecraft/tags/item/%s_food.json" % animal, mod("loose_hay"))
    put("data/neoforge/data_maps/item/compostables.json", {"values": {"reikocars:grass_clippings": {"chance": 0.3}, "reikocars:loose_hay": {"chance": 0.5}, "reikocars:straw": {"chance": 0.5},
                                                                       "reikocars:meadow_bale": {"chance": 0.85}, "reikocars:straw_bale": {"chance": 0.85}, "reikocars:mown_grass": {"chance": 0.3}}})
    file = os.path.join(DATA, "neoforge/data_maps/item/furnace_fuels.json")
    fuels = json.load(open(file))
    fuels["values"] |= {"reikocars:straw": {"burn_time": 100}, "reikocars:loose_hay": {"burn_time": 100}}
    put("data/neoforge/data_maps/item/furnace_fuels.json", fuels)


if __name__ == "__main__":
    for i, kind in enumerate(STALKS):
        swath_picture(kind, np.random.default_rng(40 + i))
    for n in range(1, 9):
        swath_shape(n, np.random.default_rng(60 + n))
    bale_pictures("straw_bale", "straw", np.random.default_rng(71))
    bale_pictures("meadow_bale", "hay", np.random.default_rng(72))
    for i, (name, kind) in enumerate((("round_hay_bale", "hay"), ("round_wheat_bale", "wheat"), ("round_straw_bale", "straw"))):
        round_picture(name, kind, np.random.default_rng(80 + i))
    for eaten in range(4):
        round_shape(eaten, np.random.default_rng(90 + eaten))
    mown(np.random.default_rng(99))
    for i, (name, kind) in enumerate((("grass_clippings", "grass"), ("loose_hay", "hay"), ("straw", "straw"))):
        bundle(name, kind, np.random.default_rng(100 + i))
    models()
    drops()
    recipes()
    tags()
