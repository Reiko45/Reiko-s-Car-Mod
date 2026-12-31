"""What a supercharger's built from by hand, on an Engine Stand, and what turns it: pulleys and belts.

A case's zero is the middle of what it stands on: the top of the engine. It's made for rotors as long as it comes with, and the game makes it longer or shorter, and
all that goes on its ends goes with those (com.reiko.cars.custom.BlowerShapes, which has the same sizes as CASES here). One with a wheel in it, a head, has its zero in the
middle of its shaft, like a turbo's core. A pulley's zero is its middle; they're made 6 inches across for the crankshaft and 4 for a blower, and a pixel wide.

Rotors and belts are made in the game, whatever they're cut like and wherever they go: "skin" is what they're made of, as squares to cut it from, and "one" is how they
look on the shelf."""
import math

import numpy as np

import mats as M
from custom_engine import BRASS, BRIGHT, GOLDEN, STEEL, ringed
from custom_mech import ALU, HOSE, core, fins
from custom_turbo import BIG, DARK, box, lathe, panel, ring, rod, roundel, stud, tube, wire
from kit import noise

INCH = 0.42
SMALL = ("blowercase_", "blowerbearings_", "blowerrotors_", "blowergears_", "blowernose_", "blowerbase_", "blowerbypass_", "crankpulley_", "blowerpulley_", "blowerbelt_")  # (drawn three times as big: custom_turbo.py)


class Case:
    """How far its rotors are from the middle of it, how big round they are, how high up and how long, from the middle to the end."""

    def __init__(self, id, out, round_, high, inches, mat, fin):
        self.id, self.out, self.r, self.high, self.half, self.mat, self.fin = id, out, round_, high, inches * INCH / 2, mat, fin
        self.wall = 0.16
        self.wide = out + round_ + self.wall  # its outside
        self.foot = high - round_ - 0.15  # the top of what's under it
        self.top = high + round_ + 0.2


CASES = {c.id: c for c in (Case("compact", 0.555, 0.75, 1.75, 6, (186, 189, 196), 4), Case("big", 0.85, 1.15, 2.25, 9, (198, 201, 208), 6), Case("screw", 0.63, 0.85, 1.85, 7, (92, 96, 106), 5))}
HEAD = "head"
CASED = {"one": CASES["compact"]} | CASES | {"head": HEAD}
SKINNED = {"one": None, "skin": "skin"}


def slab(m, pts, z0, z1, mat, name, edge=None):
    """A plate with corners at `pts` (x, y, going round), from z0 back to z1."""
    c = np.mean(pts, axis=0)
    n = len(pts)
    for z, s in ((z0, -1), (z1, 1)):
        for i in range(0, n, 2):
            a, b, d = pts[i], pts[(i + 1) % n], pts[(i + 2) % n]
            panel(m, "trim", [(*c, z), (*a, z), (*b, z), (*d, z)], mat, (0, 0, s), name)
    for i in range(n):
        a, b = np.array(pts[i]), np.array(pts[(i + 1) % n])
        out = (a + b) / 2 - c
        panel(m, "trim", [(*a, z0), (*b, z0), (*b, z1), (*a, z1)], edge or mat, (out[0], out[1], 0), name)


def eight(w, y0, y1, cut):
    """A box's outline with its corners cut off."""
    return [(-w, y0 + cut), (-w + cut, y0), (w - cut, y0), (w, y0 + cut), (w, y1 - cut), (w - cut, y1), (-w + cut, y1), (-w, y1 - cut)]


# ---------------------------------------------------------------- cases

def blowercase(m, c):
    mat, plate = M.flat(c.mat, 0.07), M.brushed(tuple(min(255, v + 10) for v in c.mat))
    h, r, y = c.half, c.r + c.wall, c.high
    inside = M.flat((30, 31, 35), 0.06, edged=False)
    # round the outside of each rotor, and round the inside
    angles = [math.radians(a) for a in (-68, -40, -13, 13, 40, 64)]
    for s in (-1, 1):
        at = lambda a, q: (s * (c.out + q * math.cos(a)), y + q * math.sin(a))
        for a, b in zip(angles, angles[1:]):
            out = np.array([s * math.cos((a + b) / 2), math.sin((a + b) / 2), 0])
            panel(m, "trim", [(*at(a, r), -h), (*at(b, r), -h), (*at(b, r), h), (*at(a, r), h)], mat, out, "blower_case")
            q = c.r + 0.03
            panel(m, "trim", [(*at(a, q), -h), (*at(b, q), -h), (*at(b, q), h), (*at(a, q), h)], inside, -out, "blower_bore")
        # ribs, all the way over
        for i in range(c.fin):
            z = -h * 0.86 + 1.72 * h * i / (c.fin - 1)
            for a, b in zip(angles, angles[1:]):
                pts = [at(a, r), at(b, r), at(b, r + 0.11), at(a, r + 0.11)]
                out = np.array([s * math.cos((a + b) / 2), math.sin((a + b) / 2), 0])
                panel(m, "trim", [(*pts[3], z - 0.05), (*pts[2], z - 0.05), (*pts[2], z + 0.05), (*pts[3], z + 0.05)], plate, out, "blower_rib")
                for q in (-1, 1):
                    panel(m, "trim", [(*p, z + q * 0.05) for p in pts], mat, (0, 0, q), "blower_rib")
    # its top, with the hole the air comes in by, and the floor it goes out through
    w = c.out + c.r * 0.52
    hole, end = c.out + 0.05, h * 0.8
    for x0, x1, z0, z1 in ((-w, -hole, -h, h), (hole, w, -h, h), (-hole, hole, -h, -end), (-hole, hole, end, h)):
        box(m, "trim", x0, c.top - 0.17, z0, x1, c.top, z1, plate, name="blower_top")
    for s in (-1, 1):
        for i in range(4):
            stud(m, s * (w - 0.12), c.top + 0.02, h * (-0.84 + 0.56 * i), 1, 0.12)
    q = c.wide - 0.06
    box(m, "trim", -q, c.foot, -h, q, c.foot + 0.15, h, plate, name="blower_flange", only=["east", "west", "up", "down"])
    for s in (-1, 1):
        for i in range(4):
            stud(m, s * (q + 0.02), c.foot + 0.08, h * (-0.78 + 0.52 * i), 0, 0.12)
    # and its two ends, bored for the bearings
    for s, thick in ((-1, 0.12), (1, 0.2)):
        a, b = sorted((s * h, s * (h + thick)))
        slab(m, eight(c.wide + 0.02, c.foot, c.top - 0.03, c.r * 0.5), a, b, plate, "blower_end")
        for k in (-1, 1):
            roundel(m, "trim", (k * c.out, y, s * (h + thick + 0.012)), 2, s, c.r * 0.26 + 0.18, ringed((120, 123, 130), [(0.45, 0.62, 0.5), (0.86, 1.0, 1.12)], 0.42, (14, 14, 16)), "blower_bore")
        for k in (-1, 1):
            for v in (-1, 1):
                stud(m, k * (c.wide - c.r * 0.34), y + v * c.r * 0.72, s * (h + thick + 0.02), 2, 0.11)
    if c.id == "screw":  # (what makes it is cast in the side of it)
        for s in (-1, 1):
            box(m, "trim", min(s * r, s * (r + 0.1)) + s * c.out, y - 0.2, -h * 0.5, max(s * r, s * (r + 0.1)) + s * c.out, y + 0.2, h * 0.5, M.flat((196, 52, 44), 0.04), name="blower_badge")


def blowerhead(m):
    """Half a turbo's core, with its other half full of gears: open in front, till there's a snout on it."""
    mat = M.brushed((150, 154, 163))
    lathe(m, "trim", (0, 0, 0), [(-0.30, 1.08), (0.02, 1.08), (0.10, 0.92), (0.50, 0.92)], 14, mat, "head_case")
    ring(m, "trim", (0, 0, -0.16), 0.92, 1.08, 0.14, 14, mat, 2, "head_case", "hcase")
    roundel(m, "trim", (0, 0, 0.0), 2, -1, 0.93, M.flat((52, 54, 60), 0.08, edged=False), "head_floor")
    roundel(m, "trim", (0, 0, 0.5), 2, 1, 0.92, ringed((150, 153, 160), [(0.3, 0.4, 0.55), (0.8, 0.92, 1.12)], 0.2, (20, 20, 22)), "head_back")
    for i in range(8):
        a = math.radians(i * 45 + 10)
        stud(m, math.cos(a) * 1.0, math.sin(a) * 1.0, -0.31, 2, 0.11)
    # what it's bolted to the engine by, and where its oil goes in
    box(m, "trim", -2.0, -0.62, -0.12, -0.85, 0.42, 0.14, M.flat((44, 45, 50), 0.07), name="head_bracket")
    box(m, "trim", -2.12, -0.86, -0.3, -1.88, 0.66, 0.34, M.flat((44, 45, 50), 0.07), name="head_bracket")
    for y in (-0.6, 0.4):
        stud(m, -1.86, y, 0.02, 0, 0.12)
    tube(m, "trim", (0.5, 0.86, 0.2), (0.5, 1.22, 0.2), 0.16, GOLDEN, 8, "oil_cap", "ocap")
    box(m, "trim", 0.30, -0.98, 0.12, 0.7, -0.62, 0.4, M.gold, name="tag")


# ---------------------------------------------------------------- what goes in one

def ends(c):
    """Where its shafts come out, how thick those are, and how far the bearings are from the middle."""
    if c is HEAD:
        return [(0.0, 0.0)], 0.15, (-0.16,)
    return [(-c.out, c.high), (c.out, c.high)], c.r * 0.26, (-c.half - 0.15, c.half + 0.22)


def blowerbearings(m, c, kind):
    ball = {"ball": (206, 209, 216), "angular": (226, 196, 120), "ceramic": (38, 41, 50)}[kind]
    race = BRIGHT if kind != "angular" else M.brushed((214, 200, 160))
    at, shaft, zs = ends(c)
    for x, y in at:
        for z in zs:
            ring(m, "trim", (x, y, z), shaft + 0.12, shaft + 0.18, 0.07, 12, race, 2, "bearing", "bb" + kind)
            for i in range(8):
                a = 2 * math.pi * i / 8 + 0.2
                q = shaft + 0.083
                px, py = x + math.cos(a) * q, y + math.sin(a) * q
                box(m, "trim", px - 0.034, py - 0.034, z - 0.075, px + 0.034, py + 0.034, z + 0.075, M.flat(ball, 0.02), name="ball", share="bball" + kind, only=["north", "south"])
    if c is HEAD:
        tube(m, "trim", (0, 0, -0.42), (0, 0, 0.62), 0.14, BRIGHT, 8, "head_shaft", "hshaft")


def gear(m, x, y, r, z0, z1, n, mat, slant=0.0, start=0.0, name="gear"):
    """A toothed wheel about a line along z, out to r at the tips of its teeth."""
    tall = 0.10
    lathe(m, "trim", (x, y, 0), [(z0, r * 0.30), (z0, r - tall), (z1, r - tall)], 16, mat, name)
    roundel(m, "trim", (x, y, z0 - 0.004), 2, -1, r - tall, ringed((170, 173, 180), [(0.42, 0.72, 0.72), (0.9, 1.0, 1.15)], 0.24, (60, 62, 68)), name)
    for i in range(n):
        a = 2 * math.pi * (i + start) / n
        half = math.pi / n * 0.52
        at = lambda b, q, z: (x + q * math.cos(b + slant * (z - z0)), y + q * math.sin(b + slant * (z - z0)), z)
        root, tip = r - tall - 0.01, r
        d = np.array([math.cos(a), math.sin(a), 0])
        panel(m, "trim", [at(a - half * 0.7, tip, z0), at(a + half * 0.7, tip, z0), at(a + half * 0.7, tip, z1), at(a - half * 0.7, tip, z1)], mat, d, "tooth")
        panel(m, "trim", [at(a - half, root, z0), at(a - half * 0.7, tip, z0), at(a + half * 0.7, tip, z0), at(a + half, root, z0)], mat, (0, 0, -1), "tooth")
        for s in (-1, 1):
            side = np.array([-math.sin(a), math.cos(a), 0]) * s
            panel(m, "trim", [at(a + s * half, root, z0), at(a + s * half * 0.7, tip, z0), at(a + s * half * 0.7, tip, z1), at(a + s * half, root, z1)], mat, side, "tooth")


def blowergears(m, c, kind):
    mat = M.brushed({"helical": (150, 153, 160), "straight": (188, 182, 168), "hardened": (96, 100, 112)}[kind])
    slant = {"helical": 0.9, "straight": 0.0, "hardened": 0.6}[kind]
    if c is HEAD:
        gear(m, 0, 0, 0.36, -0.52, -0.26, 9, mat, slant, name="pinion")
        for i in range(3):
            a = 2 * math.pi * i / 3 + 0.5
            gear(m, math.cos(a) * 0.62, math.sin(a) * 0.62, 0.34, -0.50, -0.28, 8, mat, -slant, 0.5, name="planet")
        return
    r = c.out + 0.045
    z = -c.half - 0.24
    for s in (-1, 1):
        gear(m, s * c.out, c.high, r, z - 0.3, z, 16, mat, slant * s, 0.25 * (1 + s) + (0.0 if s < 0 else 0.0), name="timing_gear")
        tube(m, "trim", (s * c.out, c.high, z - 0.42), (s * c.out, c.high, z - 0.28), 0.17, STEEL, 6, "gear_nut", "gnutb")


def blowernose(m, c, kind):
    mat = {"plain": M.flat((168, 171, 178), 0.06), "heavy": M.flat((58, 60, 67), 0.06), "clutch": M.flat((150, 154, 162), 0.06)}[kind]
    y, back, front = (0.0, -0.30, -0.75) if c is HEAD else (c.high, -c.half - 0.12, -c.half - 0.75)
    if c is HEAD:
        lathe(m, "trim", (0, 0, 0), [(back, 1.08), (back - 0.12, 1.08), (front + 0.05, 0.80), (front, 0.62)], 14, mat, "snout_cover")
        for i in range(8):
            a = math.radians(i * 45 + 10)
            stud(m, math.cos(a) * 1.0, math.sin(a) * 1.0, back - 0.13, 2, 0.11)
    else:
        w, h = 2 * c.out + 0.16, c.out + 0.2
        slab(m, eight(w, y - h, y + h, h * 0.55), front + 0.12, back, mat, "snout_cover")
        lathe(m, "trim", (0, y, 0), [(front + 0.12, h * 0.95), (front, h * 0.72)], 14, mat, "snout_cover")
        for sx in (-1, 1):
            for sy in (-1, 1):
                stud(m, sx * (w - h * 0.32), y + sy * h * 0.62, front + 0.11, 2, 0.11)
            stud(m, sx * (w - 0.1), y, front + 0.11, 2, 0.11)
    big = 0.62 if c is HEAD else (c.out + 0.2) * 0.72
    r = {"plain": 0.30, "heavy": 0.42, "clutch": 0.32}[kind]
    tip = front - 1.0
    lathe(m, "trim", (0, y, 0), [(front, big), (front - 0.22, r + 0.08), (tip + 0.26, r), (tip + 0.26, r + 0.07), (tip + 0.04, r + 0.07)], 12, mat, "snout")
    roundel(m, "trim", (0, y, tip + 0.04), 2, -1, r + 0.07, ringed((150, 153, 160), [(0.5, 0.62, 0.45), (0.86, 1.0, 1.1)], 0.36, (28, 28, 31)), "snout")
    tube(m, "trim", (0, y, tip - 0.12), (0, y, tip + 0.06), 0.15, BRIGHT, 8, "snout_shaft", "nshaft")
    if kind == "heavy":
        for i in range(6):
            a = 2 * math.pi * i / 6 + 0.26
            d = np.array([math.cos(a), math.sin(a)])
            side = np.array([-d[1], d[0]]) * 0.035
            for s in (-1, 1):
                panel(m, "trim", [(d[0] * r * 0.9 + side[0] * s, y + d[1] * r * 0.9 + side[1] * s, front - 0.9), (d[0] * (r + 0.05) + side[0] * s, y + d[1] * (r + 0.05) + side[1] * s, front - 0.72),
                                  (d[0] * (big + 0.04) + side[0] * s, y + d[1] * (big + 0.04) + side[1] * s, front + 0.02), (d[0] * r * 0.9 + side[0] * s, y + d[1] * r * 0.9 + side[1] * s, front + 0.02)],
                      mat, (side[0] * s, side[1] * s, 0), "snout_rib")
    if kind == "clutch":
        ring(m, "trim", (0, y, tip + 0.24), r + 0.02, 0.56, 0.13, 14, M.on(M.flat((52, 92, 196), 0.04), M.slats((58, 100, 208), (36, 66, 150), 0.7, 0.35, vertical=True)), 2, "clutch_coil", "ccoil")
        wire(m, [(0.4, y - 0.3, tip + 0.3), (0.5, y - 0.6, tip + 0.7), (0.35, y - 0.5, front)], 0.05, M.flat((206, 36, 40), 0.03))


def blowerbase(m, c, kind):
    mat = M.flat({"plain": (170, 173, 180), "cooled": (186, 189, 196), "race": (62, 65, 73)}[kind], 0.06)
    w, h, top = c.wide - 0.02, c.half + 0.1, c.foot
    # narrow at the bottom, where the ports are, and as wide as the case at the top
    for s in (-1, 1):
        panel(m, "trim", [(s * w * 0.72, 0, -h), (s * w, top - 0.16, -h), (s * w, top - 0.16, h), (s * w * 0.72, 0, h)], mat, (s, -0.3, 0), "manifold")
        slab_z = s * h
        panel(m, "trim", [(-w * 0.72, 0, slab_z), (w * 0.72, 0, slab_z), (w, top - 0.16, slab_z), (-w, top - 0.16, slab_z)], mat, (0, 0, s), "manifold")
        for i in range(4):  # a runner to each port
            z = h * (-0.72 + 0.48 * i)
            rod(m, "trim", (s * w * 0.7, 0.12, z), (s * (w + 0.35), 0.06, z), 0.17, mat, "runner", square=False)
    box(m, "trim", -w - 0.08, top - 0.16, -h - 0.06, w + 0.08, top, h + 0.06, M.brushed((196, 199, 206)), name="manifold_deck")
    if kind == "plain":
        return
    blue, red = M.flat((52, 92, 196), 0.03), M.flat((196, 52, 48), 0.03)
    for s in (-1, 1):  # the little radiator in the floor of it, through a slot in either side
        x0, x1 = sorted((s * (w * 0.84), s * (w * 0.93)))
        box(m, "trim", x0, top * 0.3, -h * 0.66, x1, top - 0.2, h * 0.66, {"*": DARK, "east": core((196, 150, 104), (92, 62, 40)), "west": core((196, 150, 104), (92, 62, 40))}, name="chargecooler")
    for x, col in ((-0.35, blue), (0.35, red)):
        tube(m, "trim", (x, top * 0.5, -h - 0.22), (x, top * 0.5, -h + 0.02), 0.13, BRASS, 8, "water_fitting", "bfit")
        end = (x * 2.6, -0.25, -h - 0.55)
        rod(m, "trim", (x, top * 0.5, -h - 0.2), end, 0.1, col, "water_hose", square=False)
    if kind == "race":  # and the tank, with ice in it
        z0, z1 = h + 0.35, h + 1.35
        box(m, "trim", -w * 0.8, 0.12, z0, w * 0.8, top + 0.75, z1, M.flat((214, 222, 230), 0.03), name="ice_tank")
        box(m, "trim", -w * 0.72, top + 0.72, z0 + 0.09, w * 0.72, top + 0.77, z1 - 0.09, M.on(M.flat((150, 200, 236), 0.04, edged=False), M.dots((232, 244, 252), [(0.2, 0.3), (0.45, 0.65), (0.7, 0.35), (0.85, 0.7), (0.3, 0.75)], 0.5)), name="ice")
        for x in (-0.4, 0.4):
            rod(m, "trim", (x, top * 0.5, h), (x, top * 0.5, z0 + 0.05), 0.1, blue if x < 0 else red, "water_hose", square=False)
        box(m, "trim", -w * 0.84, top * 0.3, z0 - 0.03, w * 0.84, top * 0.3 + 0.16, z1 + 0.03, M.steel, name="tank_strap")


def blowerbypass(m, c, kind):
    w, y, h = c.wide, c.foot + 0.35, c.half
    if kind in ("vacuum", "race"):
        can = GOLDEN if kind == "vacuum" else M.brushed((150, 38, 44))
        box(m, "trim", -w - 0.42, y - 0.3, h * 0.08, -w + 0.1, y + 0.18, h * 0.55, M.brushed((178, 181, 188)), name="bypass_body")
        tube(m, "trim", (-w - 0.24, y + 0.18, h * 0.32), (-w - 0.24, y + 0.32, h * 0.32), 0.07, BRASS, 6, "bypass_shaft", "bysh")
        box(m, "trim", -w - 0.29, y + 0.28, -h * 0.02, -w - 0.19, y + 0.34, h * 0.36, STEEL, name="bypass_arm")
        rod(m, "trim", (-w - 0.24, y + 0.31, 0.02), (-w - 0.24, y + 0.31, -h * 0.3), 0.035, STEEL, "actuator_rod")
        tube(m, "trim", (-w - 0.24, y + 0.31, -h * 0.62), (-w - 0.24, y + 0.31, -h * 0.3), 0.26, can, 12, "actuator", "byact" + kind)
        wire(m, [(-w - 0.24, y + 0.31, -h * 0.62), (-w - 0.3, y + 0.5, -h * 0.8), (-w * 0.6, c.top - 0.1, -h * 0.86)], 0.05, HOSE)
    if kind in ("panel", "race"):
        z = h * 0.62
        x = w * 0.86
        y0, y1 = c.foot * 0.16, c.foot - 0.2
        box(m, "trim", x, y0, -z, x + 0.12, y1, z, M.flat((222, 176, 60), 0.05), name="burst_panel")
        for i in range(4):
            for v in (0.2, 0.8):
                q = (x + 0.12, y0 + (y1 - y0) * v, -z * 0.84 + z * 0.56 * i)
                tube(m, "trim", q, (q[0] + 0.14, q[1], q[2]), 0.055, M.on(STEEL, M.slats((206, 209, 216), (70, 72, 78), 0.3, 0.14, vertical=True)), 6, "panel_spring", "pspr")


# ---------------------------------------------------------------- rotors

ROTORS = {"cast": (150, 152, 157), "billet": (214, 218, 226), "magnesium": (168, 160, 138), "coated": (72, 118, 158)}


def rotor_skin(kind):
    """The side of a rotor, from the top of one lobe across the valley to the top of the next; its end; and its shaft."""
    c = np.array(ROTORS[kind], float)

    def side(F, rgba):
        u = np.clip(F.P[..., 0] / (3.2 * BIG), 0, 1)
        high = 0.5 + 0.5 * np.cos(2 * np.pi * u)  # 1 on top of a lobe
        k = 0.50 + 0.56 * high ** 0.8
        k = k + np.where(high > 0.955, 0.12, 0.0)  # (the edge that runs close to the case)
        rgba[..., :3] = np.clip(c * k[..., None], 0, 255)
        if kind == "billet":  # (each pass of the cutter)
            rgba[..., :3] *= (0.97 + 0.05 * (np.mod(F.P[..., 2] * 1.4, 1.0) > 0.5))[..., None]
        elif kind in ("cast", "magnesium"):
            rgba[..., :3] = np.clip(rgba[..., :3] * (0.9 + 0.2 * noise(F.P, 2.4, 5))[..., None], 0, 255)

    metal = M.flat(tuple(int(v * 0.94) for v in ROTORS[kind]), 0.05, edged=False)
    return M.on(metal, side), metal, M.flat((206, 209, 216), 0.03, edged=False)


def skins(m, mats):
    for i, mat in enumerate(mats):
        box(m, "trim", 0, -0.2, i * 5.0, 3.2, 0, i * 5.0 + 4.0, mat, name="skin", only=["up"], shades=False)


def blowerrotors(m, what, kind):
    if what == "skin":
        skins(m, rotor_skin(kind))
        return
    c = CASES["compact"]
    mat = M.brushed(ROTORS[kind])
    valley = M.flat(tuple(int(v * 0.66) for v in ROTORS[kind]), 0.05, edged=False)
    count, twist, each, steps = 3, math.radians(60), 8, 5
    half = c.half
    for k, x in enumerate((-c.out, c.out)):
        start = math.pi + math.pi / count if k else 0.0
        winds = -twist if k else twist

        def at(i, t):
            a = 2 * math.pi * i / (each * count) + start + winds * t
            r = (0.74 + 0.26 * math.cos(2 * math.pi * i / each)) * c.r
            return np.array([x + r * math.cos(a), 0.8 + r * math.sin(a), -half + 2 * half * t])
        for i in range(each * count):
            low = abs((i % each) + 0.5 - each / 2) < each / 4
            for j in range(steps):
                pts = [at(i, j / steps), at(i + 1, j / steps), at(i + 1, (j + 1) / steps), at(i, (j + 1) / steps)]
                panel(m, "trim", pts, valley if low else mat, sum(pts) / 4 - np.array([x, 0.8, -half + 2 * half * (j + 0.5) / steps]), "rotor")
        for t, s in ((0, -1), (1, 1)):
            for i in range(0, each * count, 2):
                panel(m, "trim", [np.array([x, 0.8, -half + 2 * half * t]), at(i, t), at(i + 1, t), at(i + 2, t)], mat, (0, 0, s), "rotor_end")
        tube(m, "trim", (x, 0.8, -half - 0.45), (x, 0.8, half + 0.45), c.r * 0.26, BRIGHT, 8, "rotor_shaft", "rsh")


# ---------------------------------------------------------------- pulleys

PULLEYS = {"steel": ((112, 115, 122), (84, 86, 92)), "billet": ((222, 225, 231), (196, 200, 208)), "gritted": ((70, 72, 80), (196, 150, 58))}


def pulley(m, r, kind, holes):
    """Turned about z, a pixel wide, with ribs round it; its web a little way back."""
    rim, web = PULLEYS[kind]
    grit = lambda F, rgba: rgba.__setitem__((..., slice(0, 3)), np.clip(rgba[..., :3] * (0.72 + 0.7 * (noise(F.P, 0.55, 7) > 0.62))[..., None], 0, 255))
    face = M.on(M.flat(rim, 0.05, edged=False), M.slats(rim, tuple(int(v * 0.62) for v in rim), 0.42, 0.2)) if kind != "gritted" else M.on(M.flat(rim, 0.12, edged=False), grit)
    metal, inner = M.brushed(rim), M.brushed(web)
    n = 20
    ring(m, "move", (0, 0, 0), r * 0.84, r, 0.5, n, face, 2, "pulley_rim")
    for s in (-1, 1):
        ring(m, "move", (0, 0, s * 0.47), r * 0.84, r + 0.05, 0.03, n, metal, 2, "pulley_lip", None)

    def spokes(F, rgba):
        x, y = F.P[..., 0] / BIG, F.P[..., 1] / BIG
        a = np.arctan2(y, x)
        d = np.hypot(x, y) / r
        step = 2 * np.pi / holes
        off = np.mod(a + step / 2, step) - step / 2
        far = np.hypot(d * np.cos(off) - 0.56, d * np.sin(off))
        size = {"steel": 0.13, "billet": 0.21, "gritted": 0.16}[kind]
        rgba[far < size, :3] = (15, 15, 17)
        rgba[(far >= size) & (far < size + 0.035), :3] *= 1.18
        rgba[(d > 0.26) & (d < 0.30), :3] *= 0.7
        rgba[..., :3] = np.clip(rgba[..., :3], 0, 255)
    disc = M.on(inner, spokes)
    for s, z in ((-1, -0.22), (1, 0.22)):
        roundel(m, "move", (0, 0, z), 2, s, r * 0.85, disc, "pulley_web")
    tube(m, "move", (0, 0, -0.36), (0, 0, -0.2), r * 0.24, metal, 10, "pulley_hub", None)
    tube(m, "move", (0, 0, -0.46), (0, 0, -0.34), min(0.2, r * 0.17), STEEL, 6, "pulley_bolt", None)
    if kind == "steel":  # (a paint mark, as whoever fitted it would've left)
        box(m, "move", r * 0.62, -0.04, -0.505, r * 0.97, 0.04, -0.49, M.flat((236, 200, 60), 0.0, edged=False), name="pulley_mark")


# ---------------------------------------------------------------- belts

BELTS = {"ribbed": ("6PK", (30, 30, 33), (214, 214, 208), 0.5), "wide": ("10PK", (30, 30, 33), (240, 200, 60), 0.8), "toothed": ("8M", (26, 26, 29), (120, 196, 236), 0.8), "race": ("14M", (24, 24, 27), (240, 84, 60), 1.26)}


def belt_skin(kind):
    """A belt's back, with a mark on it; its inside; its edge; and the metal of what keeps it tight. Along it is back in the picture, a mark's length of it."""
    word, c, ink, _ = BELTS[kind]
    rubber = M.flat(c, 0.06, edged=False)

    def back(F, rgba):
        x, z = F.P[..., 0] / (3.2 * BIG), F.P[..., 2] / BIG % 5.0 / 4.0
        rgba[(z > 0.06) & (z < 0.13), :3] = np.array(ink) * 0.92
        if kind in ("toothed", "race"):  # a stripe down each side of it, too
            rgba[(np.abs(x - 0.5) > 0.39) & (np.abs(x - 0.5) < 0.43), :3] = np.array(ink) * 0.8

    def under(F, rgba):
        x, z = F.P[..., 0] / (3.2 * BIG), F.P[..., 2] / BIG % 5.0 / 4.0
        if kind in ("toothed", "race"):
            on = np.mod(z * 10, 1.0) < 0.55
            rgba[..., :3] = np.where(on[..., None], np.array(c) * 1.5, np.array(c) * 0.5)
        else:
            on = np.mod(x * {"ribbed": 6, "wide": 10}[kind], 1.0) < 0.6
            rgba[..., :3] = np.where(on[..., None], np.array(c) * 1.4, np.array(c) * 0.55)

    def edge(F, rgba):
        z = F.P[..., 2] / BIG % 5.0 / 4.0
        if kind in ("toothed", "race"):
            x = F.P[..., 0] / (3.2 * BIG)
            rgba[(np.mod(z * 10, 1.0) > 0.55) & (x < 0.5), :3] = (8, 8, 9)
    return M.on(rubber, back), M.on(rubber, under), M.on(rubber, edge), M.brushed((160, 163, 170), 0.06, edged=False)


def blowerbelt(m, what, kind):
    if what == "skin":
        skins(m, belt_skin(kind))
        return
    # on the shelf: stood up on its edge, the way it'd be round two pulleys
    word, c, ink, w = BELTS[kind]
    back = M.flat(c, 0.06, edged=False)
    under = M.on(M.flat(c, 0.05, edged=False), M.slats(np.array(c) * 1.6, np.array(c) * 0.6, 0.55, 0.28, vertical=kind in ("ribbed", "wide")))
    path = []
    for i in range(13):
        a = math.pi * (0.5 + i / 12)
        path.append((-1.5 + 0.95 * math.cos(a), 1.1 + 0.95 * math.sin(a), math.cos(a), math.sin(a)))
    for i in range(13):
        a = math.pi * (1.5 + i / 12)
        path.append((1.5 + 0.95 * math.cos(a), 1.1 + 0.95 * math.sin(a), math.cos(a), math.sin(a)))
    path.append(path[0])
    h = 0.1
    for (ax, ay, au, av), (bx, by, bu, bv) in zip(path, path[1:]):
        out = np.array([au + bu, av + bv, 0])
        for s, mat in ((1, back), (-1, under)):
            panel(m, "trim", [(ax + au * h * s, ay + av * h * s, -w / 2), (bx + bu * h * s, by + bv * h * s, -w / 2), (bx + bu * h * s, by + bv * h * s, w / 2), (ax + au * h * s, ay + av * h * s, w / 2)], mat, out * s, "belt")
        for s in (-1, 1):
            panel(m, "trim", [(ax - au * h, ay - av * h, s * w / 2), (bx - bu * h, by - bv * h, s * w / 2), (bx + bu * h, by + bv * h, s * w / 2), (ax + au * h, ay + av * h, s * w / 2)], back, (0, 0, s), "belt_edge")
    box(m, "trim", -0.9, 1.1 + 0.95 + h, -w * 0.46, 0.9, 1.1 + 0.95 + h + 0.01, w * 0.46, M.on(M.flat(c, 0.05, edged=False), M.letters(word, ink)), name="belt_print", only=["up"], shades=False)


# ----------------------------------------------------------------

PARTS = {"blowercase_" + k: ("one", lambda m, c=c: blowercase(m, c)) for k, c in CASES.items()} | {"blowercase_head": ("one", blowerhead)}
PARTS |= {"blowerbearings_" + k: ("cased", lambda m, c, k=k: blowerbearings(m, c, k)) for k in ("ball", "angular", "ceramic")}
PARTS |= {"blowerrotors_" + k: ("cutfrom", lambda m, what=None, k=k: blowerrotors(m, what, k)) for k in ROTORS}
PARTS |= {"blowergears_" + k: ("cased", lambda m, c, k=k: blowergears(m, c, k)) for k in ("helical", "straight", "hardened")}
PARTS |= {"blowernose_" + k: ("cased", lambda m, c, k=k: blowernose(m, c, k)) for k in ("plain", "heavy", "clutch")}
PARTS |= {"blowerbase_" + k: ("rotored", lambda m, c, k=k: blowerbase(m, c, k)) for k in ("plain", "cooled", "race")}
PARTS |= {"blowerbypass_" + k: ("rotored", lambda m, c, k=k: blowerbypass(m, c, k)) for k in ("vacuum", "panel", "race")}
PARTS |= {"crankpulley_" + k: ("one", lambda m, k=k: pulley(m, 6 * INCH / 2, k, 5)) for k in PULLEYS}
PARTS |= {"blowerpulley_" + k: ("one", lambda m, k=k: pulley(m, 4 * INCH / 2, k, 5)) for k in PULLEYS}
PARTS |= {"blowerbelt_" + k: ("cutfrom", lambda m, what=None, k=k: blowerbelt(m, what, k)) for k in BELTS}

VARIANTS = {"cased": CASED, "rotored": {k: c for k, c in CASED.items() if c is not HEAD}, "cutfrom": SKINNED}

# How high each case is on the stand, how far out its sides and its back are (from its middle), as custom_mech.ENGINES has engines.
SIZES = {"blowercase_" + k: (c.top, c.wide, c.half + 0.3, 0) for k, c in CASES.items()} | {"blowercase_head": (1.1, 1.1, 1.9, 0)}
