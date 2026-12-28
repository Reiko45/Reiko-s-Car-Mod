"""What a junkyard's made of: heaps of scrap, crushed cars, stacks of tires and a corrugated iron fence."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import Block, T, face, pole, turn
from kit import grain, noise, smooth

RUST, DEEP = np.array([146, 80, 42.0]), np.array([92, 50, 32.0])


def rusty(mat, much=0.5, seed=1, size=2.6):
    """`mat`, with rust over `much` of it (0 to 1)."""
    def f(F, rgba):
        mat(F, rgba)
        n = 0.62 * noise(F.P, size, seed) + 0.38 * noise(F.P, size * 0.36, seed + 1)
        on = np.clip((n - 0.86 + 0.72 * much) * 7, 0, 1)[..., None]
        deep = np.clip((n - 0.72 + 0.4 * much) * 4, 0, 1)[..., None]
        c = (RUST * (1 - deep) + DEEP * deep) * (0.82 + 0.36 * grain(F.P, seed + 2))[..., None]
        rgba[..., :3] = rgba[..., :3] * (1 - on) + c * on
    return f


STEEL = rusty(M.flat((132, 134, 138), 0.07), 0.45, 11)
IRON = rusty(M.flat((84, 82, 82), 0.08), 0.7, 21)
CHROME = rusty(M.chrome, 0.22, 31)
OLD = rusty(M.flat((120, 74, 46), 0.1), 0.85, 41)
GLASS = M.flat((112, 136, 138), 0.06)
RUBBER = M.flat((46, 44, 44), 0.1)
PAINTS = {"red": (138, 46, 38), "blue": (62, 92, 124), "cream": (186, 172, 134), "green": (72, 98, 78)}


def tread(F, rgba):
    """An old tire standing on end or lying down: ribs round it, worn and dusty."""
    a = np.arctan2(F.z, F.x)
    k = 0.92 + 0.16 * (grain(F.P, 4) - 0.5)
    k = np.where(np.mod(a * 14 / math.pi, 1) < 0.24, k * 0.6, k)
    rgba[..., :3] = np.array([54, 51, 49.0]) * k[..., None] + (16 * noise(F.P, 3, 5))[..., None]


def tire(m, x, y, z, r=6.8, hole=3.7, high=3.7, n=14):
    """One lying flat, open in the middle."""
    with m.placed((-90, 0, 0), (0, 0, 0), (x, y, z)):
        P.lathe(m, T, (0, 0, 0), [(0.0, r - 0.8), (0.55, r), (high - 0.55, r), (high, r - 0.8)], n, tread, "tread", 180.0 / n)
        for h, d in ((0.0, -1), (high, 1)):
            for i in range(n):
                t0, t1 = [2 * math.pi * (i + k) / n + math.pi / n for k in (0, 1)]
                pts = [(q * math.cos(t), q * math.sin(t), h - d * (0.35 if q == hole else 0.0)) for q, t in ((hole, t0), (r - 0.8, t0), (r - 0.8, t1), (hole, t1))]
                m.panel(T, pts, RUBBER, out=(0, 0, d), name="sidewall", grow=0.0)
        for i in range(n):
            t0, t1 = [2 * math.pi * (i + k) / n + math.pi / n for k in (0, 1)]
            pts = [(hole * math.cos(t), hole * math.sin(t), h) for t, h in ((t0, 0.35), (t1, 0.35), (t1, high - 0.35), (t0, high - 0.35))]
            m.panel(T, pts, M.void, out=(-math.cos((t0 + t1) / 2), -math.sin((t0 + t1) / 2), 0), name="tire_in", grow=0.0)


def tire_stack():
    m = Block("tire_stack", "Tire Stack")
    for i, (x, z) in enumerate(((0.2, -0.3), (-0.5, 0.2), (0.4, 0.4), (-0.1, -0.2))):
        tire(m, x, i * 3.72, z, 6.8 - 0.25 * (i % 2))
    turn(m, 0, 0, [(0.0, 3.9), (0.4, 3.9)], 10, M.void, "tires_in")
    return m


def crushed_car(paint):
    """A car that's been through the crusher: a cube of folded panels, with bits of what it was sticking out."""
    m = Block("crushed_car_" + paint, "Crushed Car")
    rng = np.random.RandomState(sum(map(ord, paint)))
    body = rusty(M.coat(PAINTS[paint], 0.4), 0.42, 51)
    bare = rusty(M.flat((108, 110, 114), 0.08), 0.6, 61)
    under = rusty(M.flat((52, 52, 55), 0.08), 0.55, 71)
    m.box(T, -6.9, 0.0, -6.9, 6.9, 15.2, 6.9, IRON, name="core")
    layers, y = [(2.3, under), (2.6, body), (1.5, bare), (2.9, body), (1.3, under), (2.7, body), (2.4, body)], 0.0
    for i, (high, mat) in enumerate(layers):
        y1 = min(16.0, y + high)
        for side in range(4):
            c, s = math.cos(side * math.pi / 2), math.sin(side * math.pi / 2)
            # Pleats: the sheet goes in and out as it goes along, and leans in at the top or the bottom of each fold.
            xs = np.concatenate([[-7.7], np.sort(rng.uniform(-6.6, 6.6, 4)), [7.7]])
            out = [7.6] + [float(rng.uniform(6.95, 7.95)) for _ in range(4)] + [7.6]
            for a, b, da, db in zip(xs, xs[1:], out, out[1:]):
                pts = [(a, y, -da), (b, y, -db), (b, y1, -db), (a, y1, -da)]
                m.panel(T, [(p[0] * c - p[2] * s, p[1], p[0] * s + p[2] * c) for p in pts], mat, out=(s, 0, -c), name="fold", grow=0.0)
        # The edge of the sheet, turned over.
        t = float(rng.uniform(-1.2, 1.2))
        m.box(T, -7.75, y1 - 0.3, -7.75, 7.75, y1 + 0.02, 7.75, mat, rot=(0, t, 0), pivot=(0, y1, 0), name="sheet_edge")
        y = y1
    # The roof, folded flat on top.
    zs = [-7.6, -4.4, -1.9, 1.6, 4.5, 7.6]
    ys = [15.75, 15.98, 15.7, 15.98, 15.72, 15.9]
    for a, b, ya, yb in zip(zs, zs[1:], ys, ys[1:]):
        m.panel(T, [(-7.6, ya, a), (7.6, ya, a), (7.6, yb, b), (-7.6, yb, b)], body, out=(0, 1, 0), name="roof_fold", grow=0.0)
    # The front: a chrome bumper bent round it, a lamp, a grille, a plate; the sides: a squashed wheel, a strip of window, a pipe.
    for x0, x1, rot in ((-7.4, 0.2, 4), (0.0, 7.6, -5)):
        m.box(T, x0, 4.3, -8.35, x1, 5.7, -7.6, CHROME, rot=(0, 0, rot), pivot=(0, 5, -8), name="bumper")
    m.box(T, -6.4, 7.4, -8.1, -2.8, 9.8, -7.6, CHROME, rot=(0, 0, 8), pivot=(-4.6, 8.6, -8), name="lamp_rim")
    face(m, -6.0, -3.2, 7.8, 9.4, -8.16, M.flat((196, 200, 190), 0.06), name="lamp")
    for i in range(5):
        m.box(T, -1.6 + i * 1.5, 7.2, -8.05, -0.9 + i * 1.5, 9.6, -7.6, CHROME, rot=(0, 0, 3 * i - 9), pivot=(-1.2 + i * 1.5, 8.4, -8), name="grille")
    m.box(T, -2.6, 1.5, -8.12, 2.4, 3.6, -7.7, M.flat((176, 156, 122), 0.08), rot=(0, 0, -9), pivot=(0, 2.5, -8), name="old_plate")
    P.roundel(m, T, (-7.95, 5.4, 1.2), 0, -1, 3.3, RUBBER, "flat_tire")
    P.roundel(m, T, (-8.02, 5.4, 1.2), 0, -1, 1.9, CHROME, "hubcap")
    P.roundel(m, T, (-8.08, 5.4, 1.2), 0, -1, 0.7, IRON, "hub")
    m.box(T, -8.0, 10.4, -5.6, -7.5, 12.0, 4.2, GLASS, rot=(3, 0, 0), pivot=(-8, 11, 0), name="window")
    m.box(T, -8.08, 10.1, -1.0, -7.5, 12.2, -0.5, CHROME, rot=(3, 0, 0), pivot=(-8, 11, 0), name="window_frame")
    m.rod(T, (7.6, 2.2, -3.0), (8.0, 2.8, 5.6), 0.6, IRON, "exhaust", square=False)
    m.box(T, 7.5, 9.7, -4.8, 8.0, 11.6, 5.6, GLASS, rot=(-4, 0, 0), pivot=(8, 10.6, 0), name="window")
    P.roundel(m, T, (7.98, 6.6, -4.0), 0, 1, 2.3, RUBBER, "flat_tire")
    P.roundel(m, T, (8.04, 6.6, -4.0), 0, 1, 1.2, STEEL, "wheel")
    m.box(T, -6.6, 6.2, 7.5, -2.9, 7.9, 8.1, M.flat((128, 30, 28), 0.05), rot=(0, 0, 5), pivot=(-4, 7, 8), name="tail_lamp")
    m.box(T, -7.0, 3.2, 7.6, 7.2, 4.5, 8.3, CHROME, rot=(0, 0, 3), pivot=(0, 4, 8), name="bumper")
    return m


def scrap_heap():
    m = Block("scrap_heap", "Scrap Heap")
    rng = np.random.RandomState(7)
    mats = [STEEL, IRON, OLD, rusty(M.coat(PAINTS["blue"], 0.4), 0.5, 81), rusty(M.coat(PAINTS["red"], 0.4), 0.5, 91), rusty(M.coat(PAINTS["cream"], 0.4), 0.45, 95), OLD]
    turn(m, 0, 0, [(0.0, 6.9), (2.0, 5.9), (5.4, 3.5), (8.2, 1.2), (8.6, 0.05)], 9, IRON, "heap")
    # Sheets and plates, lying every way on the slope of it.
    for i in range(44):
        a = i * 2.399 + float(rng.uniform(-0.3, 0.3))
        up = (i + 0.3) / 44
        r = 6.7 * (1 - up) ** 0.72
        x, z, y = r * math.cos(a), r * math.sin(a), 0.8 + 8.8 * up
        w, d = float(rng.uniform(2.4, 4.6)), float(rng.uniform(0.9, 2.2))
        lean = float(rng.uniform(15, 58))
        with m.placed((0, -math.degrees(a) + float(rng.uniform(-25, 25)), -lean), (0, 0, 0), (x, y, z)):
            m.box(T, -w / 2, -0.2, -d, w / 2, 0.2, d, mats[i % len(mats)], name="plate")
            if i % 3 == 0:  # bent over at one edge
                m.box(T, w / 2 - 0.4, -0.2, -d, w / 2, 1.0, d, mats[i % len(mats)], name="plate_lip")
    # And what can still be told for what it was: a hood, a wheel, a pipe, a spring, a gear, a radiator, a bumper.
    with m.placed((8, 28, -30), (0, 0, 0), (3.4, 6.4, -2.0)):
        m.box(T, -3.2, 0.0, -2.8, 3.2, 0.4, 2.8, rusty(M.coat(PAINTS["blue"], 0.5), 0.38, 101), name="hood")
        m.box(T, -2.0, 0.4, -0.7, 1.2, 0.95, 0.7, rusty(M.coat(PAINTS["blue"], 0.5), 0.38, 101), name="hood_scoop")
    with m.placed((-52, -36, 0), (0, 0, 0), (-3.9, 3.9, -4.0)):
        P.lathe(m, T, (0, 0, 0), [(-0.9, 3.0), (0.9, 3.0)], 12, RUBBER, "tire")
        for d in (-1, 1):
            P.roundel(m, T, (0, 0, d * 0.92), 2, d, 3.0, RUBBER, "sidewall")
            P.roundel(m, T, (0, 0, d * 0.97), 2, d, 1.9, STEEL, "rim")
            P.roundel(m, T, (0, 0, d * 1.02), 2, d, 0.6, IRON, "hub")
    m.rod(T, (-6.8, 1.6, 5.0), (0.6, 9.4, 3.2), 0.5, STEEL, "pipe", square=False)
    m.rod(T, (0.6, 9.4, 3.2), (3.4, 10.4, 1.4), 0.5, STEEL, "pipe", square=False)
    m.rod(T, (7.2, 1.0, 2.6), (-1.0, 9.2, 4.4), 0.32, IRON, "rod", square=False)
    with m.placed((24, 0, 18), (0, 0, 0), (-1.6, 10.2, -0.6)):
        for i in range(5):
            turn(m, 0, 0, [(i * 0.85, 1.25), (i * 0.85 + 0.38, 1.25)], 9, OLD, "spring")
        pole(m, 0, 0, -0.6, 4.4, 0.4, IRON, 6, "damper")
    with m.placed((-38, 24, 0), (0, 0, 0), (4.3, 4.4, 4.9)):
        P.lathe(m, T, (0, 0, 0), [(-0.4, 1.9), (0.4, 1.9)], 10, IRON, "gear")
        P.roundel(m, T, (0, 0, 0.42), 2, 1, 1.9, IRON, "gear_face")
        P.roundel(m, T, (0, 0, 0.47), 2, 1, 0.7, M.void, "gear_hole")
        for i in range(8):
            c, s = 2.1 * math.cos(i * math.pi / 4), 2.1 * math.sin(i * math.pi / 4)
            m.box(T, c - 0.4, s - 0.4, -0.4, c + 0.4, s + 0.4, 0.4, IRON, name="gear_tooth")
    with m.placed((-22, 158, 8), (0, 0, 0), (-3.0, 2.6, 5.6)):
        m.box(T, -2.6, -1.6, -0.35, 2.6, 1.9, 0.35, M.on(M.flat((70, 66, 62), 0.05), M.slats((104, 92, 80), (44, 40, 38), 0.5, 0.25)), name="radiator")
        for y in (-1.9, 1.9):
            m.box(T, -2.8, y, -0.5, 2.8, y + 0.5, 0.5, IRON, name="radiator_tank")
    with m.placed((0, 62, 24), (0, 0, 0), (0.4, 4.6, -6.0)):
        m.box(T, -4.2, -0.5, -0.4, 4.2, 0.7, 0.35, CHROME, name="bumper")
    return m


def corrugated(m, x0, x1, waves):
    """A sheet of it standing along x: its front to the north, its ridges upright."""
    n = waves * 6
    def out(x):
        return 0.55 * math.sin((x + 8) / 2.0 * math.pi)

    def sheet(F, rgba):
        k = 0.94 + 0.1 * (grain(F.P, 3) - 0.5)
        rgba[..., :3] = np.array([142, 146, 148.0]) * k[..., None]
        # Rust runs down from the top edge, up from the ground, and in streaks from the nails.
        top, foot = smooth(10.5, 16.5, F.y), smooth(6.5, -0.5, F.y)
        streak = noise(np.stack([F.x * 1.0, F.y * 0.12, F.z * 0], -1), 0.9, 8)
        n_ = 0.55 * noise(F.P, 2.2, 13) + 0.45 * streak + 0.42 * np.maximum(top, foot)
        on = np.clip((n_ - 0.62) * 6, 0, 1)[..., None]
        deep = np.clip((n_ - 0.84) * 4, 0, 1)[..., None]
        c = (RUST * (1 - deep) + DEEP * deep) * (0.84 + 0.32 * grain(F.P, 14))[..., None]
        rgba[..., :3] = rgba[..., :3] * (1 - on) + c * on
    xs = np.linspace(x0, x1, n + 1)
    for a, b in zip(xs, xs[1:]):
        for d in (-1, 1):
            t = 0.12 * d
            m.panel(T, [(a, 0, out(a) + t), (b, 0, out(b) + t), (b, 16, out(b) + t), (a, 16, out(a) + t)], sheet, out=(0, 0, d), name="sheet", grow=0.0)


def fence_side():
    """From the middle of a block to its north edge (the game turns it for the other sides)."""
    m = Block("corrugated_fence_side", "Corrugated Fence")
    with m.placed((0, -90, 0), (0, 0, 0), (0, 0, 0)):
        corrugated(m, -8.0, 0.0, 4)
        for y in (3.0, 12.2):
            m.box(T, -8.0, y, 0.75, 0.0, y + 1.2, 1.45, M.wood((112, 88, 62)), name="rail")
            for x in (-6.9, -2.9):
                P.roundel(m, T, (x, y + 0.6, -0.74), 2, -1, 0.28, IRON, "nail")
    return m


def fence_post():
    m = Block("corrugated_fence_post", "Corrugated Fence")
    m.box(T, -1.1, 0.0, -1.1, 1.1, 16.0, 1.1, M.wood((104, 80, 56)), name="post")
    return m


def fence_item():
    m = Block("corrugated_fence", "Corrugated Fence", item=True)
    corrugated(m, -8.0, 8.0, 8)
    for y in (3.0, 12.2):
        m.box(T, -8.0, y, 0.75, 8.0, y + 1.2, 1.45, M.wood((112, 88, 62)), name="rail")
    return m


MODELS = {"scrap_heap": scrap_heap, "tire_stack": tire_stack, "corrugated_fence_side": fence_side, "corrugated_fence_post": fence_post,
          "corrugated_fence_item": fence_item}
for paint in PAINTS:
    MODELS["crushed_car_" + paint] = lambda paint=paint: crushed_car(paint)
