"""Cooling that's built up by hand: radiators' cores and what goes on them, water pumps, thermostats, coolant hoses and oil coolers.

A radiator's zero is the middle of its foot, with its front to -z, as custom_mech.py's have it. Cores, fans, shrouds, hoses and oil coolers are put together in the game,
to whatever size somebody's made them (com.reiko.cars.custom.CoolingShapes): "skin" is what they're made of, as squares to cut it from, and "one" is how they look on
the shelf. A water pump's zero is the middle of its shaft; its skin is the belt that turns it."""
import math

import numpy as np

import mats as M
from custom_engine import BRASS, BRIGHT, GOLDEN, STEEL, ringed
from custom_fuel import lathe_up
from custom_mech import ALU, HOSE, IRON
from custom_turbo import BIG, DARK, box, lathe, panel, ring, rod, roundel, snail, stud, tube, wire
from kit import noise

SMALL = ("radcore_", "radfan_", "shroud_", "radcap_", "overflow_", "waterpump_", "impeller_", "thermostat_", "oilcooler_")  # (drawn three times as big: custom_turbo.py)
SKINNED = {"one": None, "skin": "skin"}
PIXEL = 0.16  # to a centimeter
COPPER = (196, 116, 72)
COOLANT = (72, 214, 120)
RED, BLUE = M.flat((196, 46, 44), 0.04), M.flat((44, 92, 204), 0.04)
RUBBER = M.flat((30, 30, 33), 0.06, edged=False)
WHITE = (238, 238, 232)


def skins(m, mats):
    """What's cut up in the game, one square after another; each a material, or that and what it's on: (what, "move") for something that turns, "body" for what's dyed."""
    for i, mat in enumerate(mats):
        mat, bone = mat if isinstance(mat, tuple) else (mat, "trim")
        box(m, bone, 0, -0.2, i * 5.0, 3.2, 0, i * 5.0 + 4.0, mat, name="skin", only=["up"], shades=False)


def on_skin(F):
    """Where on a square of skin it is, across and along, 0 to 1."""
    return np.clip(F.P[..., 0] / (3.2 * BIG), 0, 1), np.clip(np.mod(F.P[..., 2] / BIG, 5.0) / 4.0, 0, 1)


def metal(c, k=0.05):
    return M.brushed(c, k, edged=False)


# ---------------------------------------------------------------- cores: a square of fins is 1.6 across and 2 up

CORES = {"brass": dict(tube=(176, 132, 74), fin=(150, 88, 56), gap=(44, 28, 22), metal=(190, 148, 78), bar=(150, 116, 62), seam=(176, 178, 176), sideways=False),
         "aluminum": dict(tube=(214, 217, 224), fin=(150, 154, 162), gap=(40, 42, 47), metal=(206, 209, 216), bar=(186, 189, 196), seam=(236, 238, 242), sideways=True),
         "heavy": dict(tube=(116, 104, 90), fin=(82, 78, 74), gap=(22, 21, 21), metal=(66, 70, 76), bar=(52, 55, 60), seam=(172, 175, 182), sideways=False)}
FINS = {"coarse": 0, "middling": 1, "fine": 2}


def finned(kind, how, at):
    """Tubes with fins between them; `at` says where on a square of it, across and up, somewhere is."""
    c = CORES[kind]
    tubes, count = (6, (5, 8, 11)[FINS[how]]) if c["sideways"] else (5, (8, 12, 17)[FINS[how]])

    def f(F, rgba):
        u, v = at(F)
        along, over = (v, u) if c["sideways"] else (u, v)
        q = np.mod(along * tubes, 1.0)
        tube_ = np.abs(q - 0.5) < 0.17
        if c["sideways"]:  # (folded back and forth between them, like paper)
            w = np.mod(over * count, 1.0)
            fin = np.abs(np.abs(2 * w - 1) - np.clip(np.mod(q + 0.5, 1.0) / 0.66 - 0.25, 0, 1)) < 0.30
        else:
            fin = np.mod(over * count, 1.0) < 0.42
        rgba[..., :3] = np.where(fin[..., None], c["fin"], c["gap"])
        lit = 1.0 - 1.5 * np.abs(q - 0.44)
        rgba[tube_, :3] = np.clip(np.array(c["tube"]) * (0.72 + 0.42 * lit)[..., None], 0, 255)[tube_]
        rgba[..., :3] = np.clip(rgba[..., :3] * (0.92 + 0.16 * noise(F.P, 3.0, 7))[..., None], 0, 255)
        rgba[..., 3] = 255
    return f


def bead(c, drips=False):
    """A run of solder; and one with gaps in it, where it's green already."""
    def f(F, rgba):
        n = noise(F.P, 1.4, 11)
        rgba[..., :3] = np.clip(np.array(c) * (0.80 + 0.36 * n)[..., None], 0, 255)
        if drips:
            holes = noise(F.P, 2.2, 23) > 0.56
            rgba[holes, :3] = (70, 160, 116)
            rgba[noise(F.P, 2.2, 23) > 0.68, :3] = (22, 40, 34)
    return M.on(M.flat(c, 0.03, edged=False), f)


def tank_metal(kind):
    c = CORES[kind]["metal"]
    if kind == "brass":
        return M.on(M.flat(c, 0.05, edged=False), lambda F, rgba: rgba.__setitem__((..., slice(0, 3)), np.clip(rgba[..., :3] * (0.88 + 0.26 * noise(F.P, 5.0, 3))[..., None], 0, 255)))
    return metal(c) if kind == "aluminum" else M.flat(c, 0.12, edged=False)


def radcore(m, what, kind):
    c = CORES[kind]
    if what == "skin":
        skins(m, [finned(kind, how, on_skin) for how in FINS] + [tank_metal(kind), M.flat(c["bar"], 0.05, edged=False), bead(c["seam"]), bead(c["seam"], True)])
        return
    # on the shelf: as wide and as tall as it comes
    w, h, t = 52.5 * PIXEL / 2, 33.5 * PIXEL, {"brass": 0.5, "aluminum": 0.7, "heavy": 0.9}[kind]
    tank = 0.62
    fin = finned(kind, "middling", lambda F: (F.P[..., 0] / BIG / 1.6, F.P[..., 1] / BIG / 2.0))
    skin, bar, seam = tank_metal(kind), M.flat(c["bar"], 0.05), bead(c["seam"])
    if c["sideways"]:
        box(m, "trim", -w + tank, 0.2, -t, w - tank, h - 0.2, 0, fin, name="core", only=["north", "south"])
        for y0, y1 in ((0, 0.2), (h - 0.2, h)):
            box(m, "trim", -w + tank, y0, -t - 0.03, w - tank, y1, 0.03, bar, name="core_bar")
        for s in (-1, 1):
            out = [(w - tank, -t - 0.1), (w - 0.24, -t - 0.1), (w - 0.05, -t + 0.03), (w, -t + 0.22), (w, -0.22), (w - 0.05, -0.03), (w - 0.24, 0.1), (w - tank, 0.1)]
            extruded(m, [(s * x, z) for x, z in out], 0, h, skin, 1)
            x0, x1 = sorted((s * (w - tank), s * (w - tank - 0.09)))
            box(m, "trim", x0, 0.04, -t - 0.07, x1, h - 0.04, 0.07, seam, name="solder")
        neck, ends = w - tank / 2, ((-w + tank / 2, h - 0.85), (w - tank / 2, 0.85))
    else:
        box(m, "trim", -w + 0.2, tank, -t, w - 0.2, h - tank, 0, fin, name="core", only=["north", "south"])
        for s in (-1, 1):
            x0, x1 = sorted((s * w, s * (w - 0.2)))
            box(m, "trim", x0, tank * 0.6, -t - 0.05, x1, h - tank * 0.6, 0.05, bar, name="core_bar")
        for a, b in ((tank, 0.0), (h - tank, h)):
            if kind == "heavy":
                box(m, "trim", -w, min(a, b), -t - 0.12, w, max(a, b), 0.12, skin, name="tank")
                box(m, "trim", -w - 0.08, a - 0.09, -t - 0.22, w + 0.08, a + 0.09, 0.22, bar, name="flange")
                for i in range(8):
                    x = -w + 2 * w * (i + 0.5) / 8
                    for z in (-t - 0.17, 0.17):
                        box(m, "trim", x - 0.08, a - 0.13, z - 0.05, x + 0.08, a + 0.13, z + 0.05, BRIGHT, name="bolt", share="cbolt")
                continue
            d = b - a
            extruded(m, [(a, -t - 0.1), (a + d * 0.62, -t - 0.1), (a + d * 0.92, -t + 0.03), (b, -t + 0.2), (b, -0.2), (a + d * 0.92, -0.03), (a + d * 0.62, 0.1), (a, 0.1)], -w, w, skin, 0)
            box(m, "trim", -w + 0.03, a - 0.05, -t - 0.12, w - 0.03, a + 0.05, 0.12, seam, name="solder")
        neck, ends = w - 1.0, ((-w + 1.1, h - tank / 2), (w - 1.1, tank / 2))
    tube(m, "trim", (neck, h - 0.1, -t / 2), (neck, h + 0.26, -t / 2), 0.27, skin, 8, "neck", "neck", r0=0.18)
    for x, y in ends:
        tube(m, "trim", (x, y, -0.05), (x, y, 0.5), 0.3, skin, 8, "stub", "stub", r0=0.22)


def extruded(m, pts, a, b, mat, axis):
    """A closed outline all the way from `a` to `b` along x (axis 0, and the outline's up and back) or y (1, across and back)."""
    n = len(pts)
    put = (lambda p, t: np.array([t, p[0], p[1]])) if axis == 0 else (lambda p, t: np.array([p[0], t, p[1]]))
    mid = np.mean([put(p, 0) for p in pts], axis=0)
    for i in range(n):
        p, q = pts[i], pts[(i + 1) % n]
        out = (put(p, 0) + put(q, 0)) / 2 - mid
        panel(m, "trim", [put(p, a), put(p, b), put(q, b), put(q, a)], mat, out, "tank")
    for t, s in ((a, -1), (b, 1)):
        for i in range(0, n - 3, 2):
            panel(m, "trim", [put(pts[0], t), put(pts[i + 1], t), put(pts[i + 2], t), put(pts[i + 3], t)], mat, np.eye(3)[axis] * s, "tank")


# ---------------------------------------------------------------- fans

FANS = {"belt": dict(blade=(188, 191, 198), edge=(226, 168, 40), hub=(96, 99, 106), motor=(120, 123, 130), badge=(120, 123, 130), across=41),
        "clutch": dict(blade=(44, 46, 52), edge=(70, 72, 80), hub=(150, 153, 160), motor=(190, 193, 200), badge=(120, 123, 130), across=41),
        "electric": dict(blade=(38, 40, 46), edge=(60, 62, 70), hub=(30, 31, 35), motor=(58, 60, 66), badge=(120, 123, 130), across=35),
        "twin": dict(blade=(40, 78, 168), edge=(92, 132, 220), hub=(30, 31, 35), motor=(58, 60, 66), badge=(120, 123, 130), across=32)}


def blade_mat(kind, at):
    """A blade, from its foot (0) to its tip (1), and from its front edge back."""
    c = FANS[kind]

    def f(F, rgba):
        u, v = at(F)
        rgba[..., :3] = np.array(c["blade"]) * (0.80 + 0.28 * u)[..., None] * (0.96 + 0.08 * noise(F.P, 3.0, 3))[..., None]
        rgba[(u < 0.09) | (u > 0.94), :3] = c["edge"]
        if kind == "belt":  # (the tips are painted, so nobody puts a hand in it)
            rgba[v > 0.86, :3] = c["edge"]
            for q in (0.32, 0.68):
                rgba[np.hypot((u - q) * 1.6, (v - 0.09) * 3.0) < 0.10, :3] = (90, 92, 98)
        rgba[..., :3] = np.clip(rgba[..., :3], 0, 255)
    return M.on(M.flat(c["blade"], 0.03, edged=False), f)


def ribs(c, n):
    """Something round with fins on it."""
    c = np.array(c, float)
    return M.on(M.flat(tuple(c), 0.04, edged=False), lambda F, rgba: rgba.__setitem__((..., slice(0, 3)), np.where((np.mod(on_skin(F)[0] * n, 1.0) < 0.5)[..., None], c, c * 0.55)))


def radfan(m, what, kind):
    c = FANS[kind]
    if what == "skin":
        hub = M.flat(c["hub"], 0.05, edged=False)
        spins = kind == "clutch"
        skins(m, [(blade_mat(kind, on_skin), "move"), (hub, "move"), (ribs(c["motor"], 20), "move") if spins else M.on(M.flat(c["motor"], 0.05, edged=False), lambda F, rgba: rgba.__setitem__((np.mod(on_skin(F)[1] * 3, 1.0) < 0.14, slice(0, 3)), (150, 153, 160))),
                  M.flat((40, 42, 47), 0.05, edged=False), (metal(c["badge"]), "move")])
        return
    n, twist, r = 7, math.radians(27), c["across"] * PIXEL / 2
    twin = kind == "twin"
    r = r * 0.82 if twin else r
    for cx in ((-r - 0.12, r + 0.12) if twin else (0,)):
        mid = np.array([cx, r + 0.15, 0.0])
        hub = min(0.85, r * 0.3)
        mat = M.on(M.flat(c["blade"], 0.04), lambda F, rgba, mid=mid: rgba.__setitem__((np.hypot(F.P[..., 0] / BIG - mid[0], F.P[..., 1] / BIG - mid[1]) > r * 0.88, slice(0, 3)), c["edge"]))
        for i in range(n):
            start = 2 * math.pi * i / n
            rows = []
            for t in (0.0, 0.33, 0.67, 1.0):
                q = hub * 0.9 + (r - hub * 0.9) * t
                a, wide = twist * (1.12 - 0.24 * t), min(1.0, 5.2 * r / n / 3.0) * (0.78 + 0.34 * t - (0.16 if t == 1 else 0))
                off, deep, at = wide * math.cos(a) / 2 / max(0.3, q), min(0.2, wide * math.sin(a) / 2), start + 0.16 * t * t
                rows.append([mid + (q * math.cos(at + off), q * math.sin(at + off), -deep), mid + (q * math.cos(at - off), q * math.sin(at - off), deep)])
            for (p0, p1), (q0, q1) in zip(rows, rows[1:]):
                out = np.cross(q0 - p0, p1 - p0)
                for s in (1, -1):
                    panel(m, "trim", [p0, q0, q1, p1][::s], mat, out * s, "blade")
        tube(m, "trim", mid + (0, 0, -0.16), mid + (0, 0, 0.14), hub, M.flat(c["hub"], 0.05), 12, "hub", "hub")
        if kind in ("electric", "twin"):
            tube(m, "trim", mid + (0, 0, 0.0), mid + (0, 0, 0.45), 0.56, M.flat(c["motor"], 0.05), 10, "motor", "motor")
            ring(m, "trim", mid + (0, 0, 0.1), r + 0.05, r + 0.14, 0.22, 20, M.black, 2, "guard", "guard")
            for i in range(4):
                a = math.pi * (0.25 + 0.5 * i)
                d = np.array([math.cos(a), math.sin(a), 0])
                rod(m, "trim", mid + d * hub * 0.6 + (0, 0, 0.27), mid + d * (r + 0.1) + (0, 0, 0.27), 0.06, M.black, "arm")
            wire(m, [mid + (0.3, 0, 0.45), mid + (0.7, -0.9, 0.42), mid + (0.5, -r - 0.05, 0.36)], 0.05, M.flat((206, 36, 40), 0.03, edged=False))
        else:
            if kind == "clutch":
                for i in range(3):
                    tube(m, "trim", mid + (0, 0, -0.38 + i * 0.08), mid + (0, 0, -0.33 + i * 0.08), hub * (0.7 + 0.05 * i), metal(c["motor"]), 14, "clutch", "cl%d" % i)
            tube(m, "trim", mid + (0, 0, 0.14), mid + (0, 0, 0.5), 0.34, STEEL, 8, "spacer", "spacer")
            for i in range(4):
                a = math.radians(45 + 90 * i)
                stud(m, mid[0] + 0.45 * math.cos(a), mid[1] + 0.45 * math.sin(a), -0.17, 2, 0.08)


# ---------------------------------------------------------------- shrouds

SHROUDS = {"plastic": dict(panel=M.flat((40, 41, 46), 0.05, edged=False), lip=M.flat((52, 53, 59), 0.04, edged=False), flap=RUBBER, duct=RUBBER, bone="trim"),
           "aluminum": dict(panel=M.paint, lip=M.paint, flap=RUBBER, duct=RUBBER, bone="body"),
           "ducted": dict(panel=metal((198, 201, 208)), lip=metal((214, 217, 224)), flap=RUBBER, duct=metal((172, 175, 182)), bone="trim")}


def shroud(m, what, kind):
    c = SHROUDS[kind]
    if what == "skin":
        skins(m, [(c["panel"], c["bone"]), (c["lip"], c["bone"]), c["flap"], c["duct"]])
        return
    w, h, r, z = 3.9, 4.6, 2.05, 0.4
    mat, bone, y = c["panel"], c["bone"], h / 2
    n = 24
    turns = sorted([2 * math.pi * i / n for i in range(n)] + [math.atan2(b, a) % (2 * math.pi) for a in (-w, w) for b in (-y, y)])
    reach = lambda a: min(w / max(1e-6, abs(math.cos(a))), y / max(1e-6, abs(math.sin(a))))
    for a, b in zip(turns, turns[1:] + [turns[0] + 2 * math.pi]):
        if b - a < 1e-3:
            continue
        p = lambda t, q, d: np.array([q * math.cos(t), y + q * math.sin(t), d])
        plate = [p(a, reach(a), z - 0.12), p(a, r, z), p(b, r, z), p(b, reach(b), z - 0.12)]
        out = np.array([math.cos((a + b) / 2), math.sin((a + b) / 2), 0])
        for s in (1, -1):
            panel(m, bone, plate[::s], mat, (0, 0, s), "shroud")
            panel(m, bone, [p(a, r, z), p(a, r, z + 0.4), p(b, r, z + 0.4), p(b, r, z)][::s], c["lip"], out * s, "lip")
    for x0, y0, x1, y1 in ((-w, -0.05, w, 0.05), (-w, h - 0.05, w, h + 0.05), (-w - 0.05, 0, -w + 0.05, h), (w - 0.05, 0, w + 0.05, h)):
        box(m, bone, x0, y0, -0.1, x1, y1, z - 0.12, c["lip"], name="shroud_side")
    if kind == "aluminum":
        for sx in (-1, 1):
            for yy in (0.95, h - 0.95):
                box(m, "trim", sx * 3.2 - 0.4, yy - 0.32, z - 0.08, sx * 3.2 + 0.4, yy + 0.32, z + 0.03, RUBBER, name="flap", share="flap")
    if kind == "ducted":
        corners = [(-w, 0), (w, 0), (w, h), (-w, h)]
        for i in range(4):
            p, q = corners[i], corners[(i + 1) % 4]
            far = lambda k: (k[0] + math.copysign(0.45, k[0]), k[1] + (0.35 if k[1] > 0 else -0.35), -1.1)
            board = [np.array((*p, -0.1)), np.array(far(p)), np.array(far(q)), np.array((*q, -0.1))]
            out = np.array([(p[0] + q[0]) / 2, (p[1] + q[1]) / 2 - y, 0])
            for s in (1, -1):
                panel(m, "trim", board[::s], c["duct"], out * s, "duct")


# ---------------------------------------------------------------- caps and bottles: zero is what they stand on

CAPS = {"low": (BRASS, "7", (60, 44, 20)), "plain": (M.brushed((198, 201, 208)), "13", (40, 41, 45)), "high": (M.brushed((62, 64, 70)), "20", (240, 196, 60)), "race": (M.brushed((226, 229, 236)), "30", (196, 40, 40))}


def radcap(m, kind):
    mat, text, ink = CAPS[kind]
    lathe_up(m, [(-0.02, 0.36), (0.12, 0.40), (0.17, 0.36), (0.22, 0.30)], mat, "cap", 14)
    roundel(m, "trim", (0, 0.22, 0), 1, 1, 0.30, M.on(mat, M.letters(text, ink)), "cap")
    for s in (-1, 1):
        box(m, "trim", s * 0.40 - 0.08, 0.02, -0.14, s * 0.40 + 0.08, 0.13, 0.14, mat, name="ear", share="ear")
    if kind == "race":
        with m.placed((0, 25, 0), (0, 0, 0)):
            box(m, "trim", -0.10, 0.22, -0.12, 0.72, 0.30, 0.12, RED, name="lever")
        tube(m, "trim", (0, 0.2, 0), (0, 0.36, 0), 0.09, BRIGHT, 8, "pin", "pin")


def overflow(m, kind):
    if kind == "plastic":
        def bottle(F, rgba):
            y = F.P[..., 1] / BIG
            rgba[..., :3] = np.array((224, 226, 216)) * (0.95 + 0.08 * noise(F.P, 4.0, 5))[..., None]
            wet = y < 0.86
            rgba[wet, :3] = np.array((150, 206, 150)) * 0.98
            for q in (0.5, 1.15):
                on = (np.abs(y - q) < 0.035) & (np.abs(F.P[..., 0] / BIG) < 0.22)
                rgba[on, :3] = (60, 62, 66)
        mat = M.on(M.flat((224, 226, 216), 0.03), bottle)
        box(m, "trim", -0.45, 0, -0.38, 0.45, 1.45, 0.38, mat, name="bottle")
        box(m, "trim", -0.33, 1.45, -0.28, 0.33, 1.58, 0.28, mat, name="bottle")
        tube(m, "trim", (0, 1.55, 0), (0, 1.78, 0), 0.24, M.flat((38, 40, 46), 0.04), 10, "lid", "lid")
        way = [(-0.18, 1.55, 0), (-0.55, 1.95, 0.05), (-1.0, 2.0, 0.0)]
    else:
        tube(m, "trim", (0, 0.05, 0), (0, 1.5, 0), 0.43, M.brushed((206, 209, 216)), 14, "can", "can")
        for y in (0.05, 1.45):
            ring(m, "trim", (0, y, 0), 0.40, 0.47, 0.05, 14, M.brushed((230, 232, 238)), 1, "weld", "canw")
        tube(m, "trim", (0, 1.5, 0), (0, 1.78, 0), 0.22, GOLDEN, 10, "lid", "lid")
        box(m, "trim", 0.40, 0.25, -0.06, 0.52, 1.25, 0.06, M.on(M.flat((190, 226, 200), 0.02, edged=False), lambda F, rgba: rgba.__setitem__((F.P[..., 1] / BIG < 0.95, slice(0, 3)), COOLANT)), name="sight_tube")
        for y in (0.22, 1.28):
            box(m, "trim", 0.36, y - 0.07, -0.09, 0.55, y + 0.07, 0.09, BRASS, name="fitting", share="sfit")
        way = [(-0.35, 1.3, 0), (-0.7, 1.75, 0.05), (-1.05, 1.95, 0.0)]
    wire(m, way, 0.07, RUBBER)
    for y in (0.3, 1.1):
        box(m, "trim", -0.62, y - 0.08, 0.3, 0.2, y + 0.08, 0.46, M.flat((56, 58, 64), 0.04), name="strap", share="ostrap")


# ---------------------------------------------------------------- water pumps: zero is the middle of the shaft, with the pulley in front

PUMPS = {"cast": (M.flat((78, 80, 86), 0.12), (120, 123, 130)), "billet": (M.brushed((214, 217, 224)), (44, 92, 204)), "electric": (M.flat((44, 46, 52), 0.05), (196, 46, 44))}
PLANE = -1.03  # where the belt is


def waterpump(m, what, kind):
    mat, accent = PUMPS[kind]
    if what == "skin":  # the belt round its pulley and the crankshaft's: its back, its inside, its edges and what keeps it tight
        def ribbed(F, rgba):
            u, v = on_skin(F)
            rgba[..., :3] = np.where((np.mod(u * 5, 1.0) < 0.5)[..., None], (44, 44, 48), (20, 20, 22))
        skins(m, [M.flat((30, 30, 33), 0.05, edged=False), M.on(RUBBER, ribbed), RUBBER, metal((150, 153, 160))])
        return
    # a snail that gets fatter all the way to where the water goes out, into the block
    snail(m, 0.0, mat, 0.46, 0.20, 0.62, 20, n=12, sides=6, name="pump_body")
    lathe(m, "trim", (0, 0, 0), [(-0.46, 0.34), (-0.34, 0.74), (-0.24, 0.98)], 12, mat, "pump_front")
    ring(m, "trim", (0, 0, 0.36), 0.80, 0.98, 0.10, 14, mat, 2, "pump_rim", "prim")
    for i in range(6):
        a = math.radians(60 * i + 30)
        stud(m, 0.89 * math.cos(a), 0.89 * math.sin(a), 0.47, 2, 0.07)
    roundel(m, "trim", (0, 0, -0.10), 2, 1, 0.82, ringed((92, 95, 102) if kind != "billet" else (196, 199, 206), [(0.5, 0.56, 0.7), (0.9, 1.0, 1.1)]), "pump_inside")
    tube(m, "trim", (0.55, 0.5, 0.0), (1.25, 0.5, 0.0), 0.36, mat, 10, "pump_out", "pout")
    tube(m, "trim", (-0.1, -0.6, 0.1), (-0.1, -1.05, 0.1), 0.32, mat, 10, "pump_in", "pin")
    tube(m, "trim", (0, 0.6, 0.05), (0, 0.92, 0.05), 0.36, mat, 10, "pump_neck", "pneck")
    if kind == "electric":
        tube(m, "trim", (0, 0, -1.35), (0, 0, -0.40), 0.52, M.on(M.flat((52, 54, 60), 0.04), lambda F, rgba: rgba.__setitem__((np.abs(F.P[..., 2] / BIG + 0.62) < 0.09, slice(0, 3)), accent)), 12, "pump_motor", "pmotor")
        tube(m, "trim", (0, 0, -1.44), (0, 0, -1.35), 0.34, M.flat((30, 31, 35), 0.04), 10, "pump_motor", "pmotor2")
        box(m, "trim", 0.35, 0.25, -1.2, 0.72, 0.6, -0.85, M.black, name="plug")
        wire(m, [(0.7, 0.42, -1.0), (1.1, 0.7, -0.8), (1.35, 0.95, -0.3)], 0.06, M.flat((206, 36, 40), 0.03, edged=False))
        return
    tube(m, "trim", (0, 0, -0.95), (0, 0, -0.40), 0.17, BRIGHT, 8, "pump_shaft", "pshaft")
    lathe(m, "trim", (0, 0, 0), [(-0.78, 0.26), (-0.46, 0.34)], 10, mat, "pump_nose")
    face = metal((150, 153, 160)) if kind == "cast" else metal(accent)
    lathe(m, "move", (0, 0, 0), [(PLANE - 0.15, 0.68), (PLANE - 0.09, 0.62), (PLANE + 0.09, 0.62), (PLANE + 0.15, 0.68)], 16, metal((112, 115, 122)), "pump_pulley")
    for z, s in ((PLANE - 0.15, -1), (PLANE + 0.15, 1)):
        def holed(F, rgba, z=z):
            x, y = F.P[..., 0] / BIG, F.P[..., 1] / BIG
            r, a = np.hypot(x, y), np.arctan2(y, x)
            hole = (np.abs(r - 0.40) < 0.10) & (np.abs(np.mod(a / (2 * math.pi) * 5, 1.0) - 0.5) < 0.28)
            rgba[hole, :3] = (26, 27, 31)
            rgba[r < 0.16, :3] = (196, 199, 206)
        roundel(m, "move", (0, 0, z), 2, s, 0.67, M.on(face, holed), "pump_pulley")


IMPELLERS = {"stamped": (166, 169, 176), "cast": (128, 118, 104), "closed": (214, 184, 108)}


def impeller(m, kind):
    """Made for 68 mm; its back's in front, and what it scoops with looks out behind."""
    c, r = IMPELLERS[kind], 68 * PIXEL / 20
    mat = M.brushed(c)
    tube(m, "trim", (0, 0, -0.10), (0, 0, -0.04), r, mat, 16, "plate", "iplate")
    vanes = 6 if kind != "stamped" else 5
    for i in range(vanes):
        start = 2 * math.pi * i / vanes
        curl = 0.0 if kind == "stamped" else 0.9
        rows = []
        for t in (0.0, 0.35, 0.7, 1.0):
            q, a = 0.15 + (r - 0.17) * t, start + curl * t
            rows.append(np.array([q * math.cos(a), q * math.sin(a), 0]))
        for p, q in zip(rows, rows[1:]):
            out = np.cross(q - p, (0, 0, 1))
            for s in (1, -1):
                panel(m, "trim", [p + (0, 0, -0.04), q + (0, 0, -0.04), q + (0, 0, 0.16), p + (0, 0, 0.16)][::s], mat, out * s, "vane")
    tube(m, "trim", (0, 0, -0.06), (0, 0, 0.20), 0.14, BRIGHT, 8, "hub", "ihub")
    if kind == "closed":
        ring(m, "trim", (0, 0, 0.18), 0.30, r, 0.025, 16, mat, 2, "lid", "ilid")


THERMOSTATS = {"cool": (44, 92, 204), "plain": (214, 178, 92), "warm": (206, 60, 44), "plate": (166, 169, 176)}


def thermostat(m, kind):
    """Its zero's the seat it lies on."""
    c = THERMOSTATS[kind]
    if kind == "plate":
        ring(m, "trim", (0, 0.05, 0), 0.13, 0.44, 0.045, 16, M.brushed(c), 1, "plate", "tplate")
        return
    ring(m, "trim", (0, 0.04, 0), 0.26, 0.46, 0.04, 16, BRASS, 1, "flange", "tflange")
    lathe_up(m, [(0.02, 0.27), (0.10, 0.26), (0.15, 0.12)], M.flat((214, 178, 92), 0.05), "valve", 12)
    for s in (-1, 1):
        rod(m, "trim", (s * 0.32, 0.06, 0), (s * 0.10, 0.44, 0), 0.05, STEEL, "bridge")
    box(m, "trim", -0.14, 0.41, -0.08, 0.14, 0.49, 0.08, STEEL, name="bridge")
    tube(m, "trim", (0, 0.14, 0), (0, 0.42, 0), 0.05, BRIGHT, 6, "pin", "tpin")
    tube(m, "trim", (0, -0.34, 0), (0, 0.02, 0), 0.11, M.flat(c, 0.04), 8, "wax", "twax")
    for i in range(3):
        ring(m, "trim", (0, -0.05 - i * 0.09, 0), 0.17, 0.21, 0.02, 10, STEEL, 1, "spring", "tspr")


# ---------------------------------------------------------------- hoses, and what's bent from them

def weave(F, rgba):
    a, b = F.P[..., 0] * 3.0, np.mod(F.P[..., 2], 5.0) * 3.0
    over = (np.mod(a + b, 2.0) < 1.0) ^ (np.mod(a - b, 2.0) < 1.0)
    rgba[..., :3] = np.where(over[..., None], (222, 225, 231), (126, 130, 138))


HOSES = {"rubber": (RUBBER, "trim", M.flat((36, 36, 40), 0.05, edged=False), "trim", metal((176, 179, 186))),
         "silicone": (M.paint, "body", M.paint, "body", metal((206, 209, 216))),
         "braided": (M.on(M.brushed((190, 193, 200), 0.05, edged=False), weave), "trim", metal((44, 92, 204)), "trim", metal((196, 46, 44))),
         "copper": (M.brushed(COPPER, 0.07, edged=False), "trim", RUBBER, "trim", metal((206, 209, 216)))}


def coolhose(m, what, kind):
    hose, b0, end, b1, clamp = HOSES[kind]
    if what == "skin":
        for i, (mat, bone) in enumerate(((hose, b0), (end, b1), (clamp, "trim"), (M.flat((222, 184, 96) if kind == "copper" else (60, 62, 68), 0.04, edged=False), "trim"))):
            m.box(bone, 0, -0.2, i * 5.0, 3.2, 0, i * 5.0 + 4.0, mat, name="skin", only=["up"], shades=False)
        return
    r = 0.62
    for way in ([(-3.0, 0.7, 2.4), (-3.0, 0.7, 0.2), (-2.3, 1.0, -1.3), (-0.8, 1.7, -2.0), (1.2, 2.5, -2.0)], [(3.0, 0.7, 2.2), (2.6, 0.7, 0.6), (1.4, 0.7, -0.2), (-0.6, 0.7, -0.4)]):
        for a, b in zip(way, way[1:]):
            m.rod(b0, a, b, r, hose, "hose", square=False)
        for a, b in ((way[0], way[1]), (way[-1], way[-2])):
            a, b = np.array(a), np.array(b)
            d = (b - a) / np.linalg.norm(b - a)
            m.rod(b1, a - d * 0.5, a + d * 0.8, r + 0.10, end, "hose_end", square=False)
            m.rod("trim", a - d * 0.1, a + d * 0.15, r + 0.18, clamp, "clamp", square=False)


# ---------------------------------------------------------------- oil coolers: zero is the middle of their foot, at the back

OILS = {"tube": dict(plate=(172, 175, 182), fin=(110, 113, 120), end=(186, 189, 196), n=3), "plate": dict(plate=(34, 35, 40), fin=(96, 99, 106), end=(28, 29, 33), n=6), "fan": dict(plate=(34, 35, 40), fin=(96, 99, 106), end=(28, 29, 33), n=6)}
PLATE = 0.77 * PIXEL


def stacked(kind, at):
    """Plates with fins between them: six to a square."""
    c = OILS[kind]

    def f(F, rgba):
        u, v = at(F)
        q = np.mod(v * c["n"], 1.0)
        zig = np.mod(u * 13 + np.where(q < 0.72, q * 0.8, 0), 1.0) < 0.45
        rgba[..., :3] = np.where(zig[..., None], c["fin"], (22, 23, 26))
        rgba[q > 0.62 if kind == "tube" else q > 0.70, :3] = c["plate"]
        rgba[..., 3] = 255
    return f


def fan_face(F, rgba):
    u, v = on_skin(F)
    x, y = u * 2 - 1, v * 2 - 1
    r, a = np.hypot(x, y), np.arctan2(y, x)
    rgba[..., :3] = (30, 31, 35)
    rgba[(r < 0.92) & (np.mod(a / (2 * math.pi) * 8 + r * 0.4, 1.0) < 0.62), :3] = (62, 64, 72)
    rgba[r < 0.34, :3] = (44, 92, 204)
    rgba[np.abs(r - 0.94) < 0.05, :3] = (96, 99, 106)


def oilcooler(m, what, kind):
    c = OILS[kind]
    if what == "skin":
        line = M.on(M.brushed((190, 193, 200), 0.05, edged=False), weave) if kind != "tube" else RUBBER
        ends = metal((44, 92, 204)) if kind != "tube" else metal((206, 176, 104))
        skins(m, [line, ends, metal((196, 46, 44)) if kind != "tube" else metal((176, 179, 186)), metal((150, 153, 160)), stacked(kind, on_skin), M.flat(c["end"], 0.05, edged=False), M.flat((60, 62, 68), 0.05, edged=False),
                  M.on(M.flat((30, 31, 35), 0.03, edged=False), fan_face)])
        return
    n, w = 18, 1.44 if kind != "tube" else 1.92
    h, d = n * PLATE, 0.5 if kind != "tube" else 0.4
    box(m, "trim", -w, 0, -d, w, h, 0, stacked(kind, lambda F: (F.P[..., 0] / BIG / 1.6, F.P[..., 1] / BIG / (6 * PLATE))), name="stack", only=["north", "south"])
    end = M.flat(c["end"], 0.05)
    for y0, y1 in ((-0.05, 0.03), (h - 0.03, h + 0.05)):
        box(m, "trim", -w - 0.05, y0, -d - 0.02, w + 0.05, y1, 0.02, end, name="stack_end")
    for s in (-1, 1):
        if kind == "tube":
            for i in range(n // 2 - 1):
                if i % 2 == (s + 1) // 2:
                    y = (i + 0.5) * PLATE * 2
                    a, b = sorted((s * w, s * (w + 0.2)))
                    box(m, "trim", a, y - 0.06, -d * 0.7, b, y + PLATE * 2 + 0.06, -d * 0.3, end, name="bend", share="obend")
        else:
            a, b = sorted((s * w, s * (w + 0.12)))
            box(m, "trim", a, 0, -d, b, h, 0, end, name="stack_side")
        fit = BLUE if s < 0 else RED
        x = s * (w - 0.22)
        tube(m, "trim", (x, h, -d / 2), (x, h + 0.28, -d / 2), 0.17, fit if kind != "tube" else BRASS, 8, "fitting", "ofit%d" % s)
        wire(m, [(x, h + 0.25, -d / 2), (x + s * 0.1, h + 0.7, 0.1), (x + s * 0.4, h + 0.8, 0.9), (x + s * 0.5, h * 0.4, 1.4)], 0.12, RUBBER if kind == "tube" else STEEL)
    if kind == "fan":
        r = h / 2 + 0.1
        box(m, "trim", -r, -0.1, 0, r, h + 0.1, 0.3, end, name="fan_box")

        def face(F, rgba):
            x, y = F.P[..., 0] / BIG / r, (F.P[..., 1] / BIG - h / 2) / r
            q, a = np.hypot(x, y), np.arctan2(y, x)
            rgba[(q < 0.92) & (np.mod(a / (2 * math.pi) * 8 + q * 0.4, 1.0) < 0.62), :3] = (62, 64, 72)
            rgba[q < 0.34, :3] = (44, 92, 204)
            rgba[np.abs(q - 0.94) < 0.05, :3] = (96, 99, 106)
        box(m, "trim", -r, -0.1, 0.3, r, h + 0.1, 0.31, M.on(M.flat((30, 31, 35), 0.03, edged=False), face), name="fan_face", only=["south"])


def oilcooler_water(m):
    """Goes on round the foot of the oil filter: its zero's on the side of the block."""
    for i in range(5):
        tube(m, "trim", (0.06 + i * 0.12, 0, 0), (0.13 + i * 0.12, 0, 0), 0.98, M.brushed((206, 209, 216)), 14, "stack", "wstack")
        tube(m, "trim", (0.02 + i * 0.12, 0, 0), (0.06 + i * 0.12, 0, 0), 0.88, M.flat((96, 99, 106), 0.05), 14, "stack", "wstack2")
    for s, mat in ((-1, BLUE), (1, RED)):
        tube(m, "trim", (0.35, 0.75, s * 0.42), (0.35, 1.2, s * 0.42), 0.16, mat, 8, "fitting", "wfit%d" % s)
        wire(m, [(0.35, 1.1, s * 0.42), (0.45, 1.7, s * 0.6 - 0.5), (0.2, 2.2, s * 0.5 - 1.4)], 0.14, RUBBER)


PARTS = {"radcore_" + k: ("cool_cut", lambda m, what=None, k=k: radcore(m, what, k)) for k in CORES}
PARTS |= {"radfan_" + k: ("cool_cut", lambda m, what=None, k=k: radfan(m, what, k)) for k in FANS}
PARTS |= {"shroud_" + k: ("cool_cut", lambda m, what=None, k=k: shroud(m, what, k)) for k in SHROUDS}
PARTS |= {"radcap_" + k: ("one", lambda m, k=k: radcap(m, k)) for k in CAPS}
PARTS |= {"overflow_" + k: ("one", lambda m, k=k: overflow(m, k)) for k in ("plastic", "tank")}
PARTS |= {"waterpump_" + k: ("cool_cut", lambda m, what=None, k=k: waterpump(m, what, k)) for k in PUMPS}
PARTS |= {"impeller_" + k: ("one", lambda m, k=k: impeller(m, k)) for k in IMPELLERS}
PARTS |= {"thermostat_" + k: ("one", lambda m, k=k: thermostat(m, k)) for k in THERMOSTATS}
PARTS |= {"coolhose_" + k: ("cool_cut", lambda m, what=None, k=k: coolhose(m, what, k)) for k in HOSES}
PARTS |= {"oilcooler_" + k: ("cool_cut", lambda m, what=None, k=k: oilcooler(m, what, k)) for k in OILS} | {"oilcooler_water": ("one", oilcooler_water)}

VARIANTS = {"cool_cut": SKINNED}

# How high each is on the stand, how far out its sides and its back are (from its middle), as custom_mech.ENGINES has engines.
SIZES = {"radcore_" + k: (5.4, 4.2, 0.6, 0) for k in CORES} | {"waterpump_" + k: (1.3, 1.2, 1.4, 0) for k in PUMPS}
