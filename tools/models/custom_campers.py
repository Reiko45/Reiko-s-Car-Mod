"""Campers and food trucks: what goes behind the seats of a van, in a box on a truck, or down the length of a bus. Beds, kitchens,
cupboards, nooks to sit in, counters let into the side to sell from, menu boards, awnings, two boxes to put it all in, and something big
to eat for the roof.

Everything but the boxes and what's on the roof is made for a room (custom_dims.py's Room), about its zero: the ground, in the
middle of its front end. Kitchens and nooks stand along the left wall and cupboards along the right one, under the counter; the bed's
across the back. A counter's shutter is on `leaf_` bones, hinged at its top edge, or rolling up; and an awning's cloth and arms are on
them as they are when it's out, with what stands under it on `tip_` ones. The sums for all that are in com.reiko.cars.custom.Leaves."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from custom_cabin import LINING
from custom_front import HOLE, bulb
from custom_rear import FRONT, cab_back, living_floor, lower
from custom_rigs import BLACKED, POLISH, STAINLESS, words
from kit import grain, noise

STEEL = STAINLESS
WHITE = M.flat((232, 231, 226), 0.03)
CREAM = M.flat((228, 219, 198), 0.03)
OAK, WALNUT, PINE, BIRCH = M.wood((168, 122, 74)), M.wood((104, 68, 42)), M.wood((196, 156, 102)), M.wood((214, 184, 142))
BRASS = M.brushed((206, 164, 84))
COPPER = M.brushed((198, 118, 78))
CAST = M.flat((36, 36, 39), 0.1)
RED, GREEN, BLUE, YELLOW = M.flat((196, 48, 42), 0.05), M.flat((74, 122, 78), 0.05), M.flat((58, 98, 150), 0.05), M.flat((236, 184, 52), 0.04)
GLASS = M.glass((150, 176, 188), 70)
FLAME = M.flat((255, 150, 40), 0.12, edged=False)
GLOW = M.flat((255, 236, 190), 0.0, edged=False)


def tiles(c=(226, 232, 230), grout=(168, 172, 170), w=2.0, h=1.0):
    """Little glazed tiles, laid like bricks."""
    c, grout = M.col(c), M.col(grout)

    def f(F, rgba):
        j = np.floor(F.b / h)
        a = (F.a + (j % 2) * w / 2) % w
        k = 0.96 + 0.08 * ((np.sin(np.floor((F.a + (j % 2) * w / 2) / w) * 12.9 + j * 78.2) * 43758.5) % 1.0)
        rgba[..., :3] = c * k[..., None]
        rgba[(a < 0.2) | (F.b % h < 0.2), :3] = grout
    return f


def bricks(c=(176, 92, 62), grout=(196, 178, 158), w=2.6, h=1.1):
    return tiles(c, grout, w, h)


def quilted(a, b, c, size=2.0):
    """A patchwork quilt."""
    cs = np.array([M.col(a), M.col(b), M.col(c)])

    def f(F, rgba):
        i, j = np.floor(F.a / size), np.floor(F.b / size)
        k = (np.floor((np.sin(i * 12.9 + j * 78.2) * 43758.5) % 1.0 * 3)).astype(int) % 3
        rgba[..., :3] = cs[k] * (0.94 + 0.12 * grain(F.P, 7))[..., None]
        rgba[(F.a % size < 0.2) | (F.b % size < 0.2), :3] *= 0.82
    return f


def spun(m, bone, c, prof, n, mat, name="", start=0.0, squash=1.0):
    """Turned on a wheel: prof is [(height, radius), ...] up from c. `squash` makes it narrower from front to back."""
    c = np.array(c, float)
    for i in range(n):
        t0, t1 = [2 * math.pi * (i + k) / n + math.radians(start) for k in (0, 1)]
        d = np.array([math.cos((t0 + t1) / 2), 0, math.sin((t0 + t1) / 2)])
        for (y0, r0), (y1, r1) in zip(prof, prof[1:]):
            at = lambda y, r, t: c + (r * math.cos(t), y, r * math.sin(t) * squash)
            m.panel(bone, [at(y0, r0, t0), at(y0, r0, t1), at(y1, r1, t1), at(y1, r1, t0)], mat, out=d * abs(y1 - y0) + np.array([0, (r0 - r1) * (1 if y1 > y0 else -1), 0]), name=name)


KEYS = []


def key(mat):
    """A name for a material, so only what's made of the same one shares a texture."""
    for i, k in enumerate(KEYS):
        if k is mat:
            return i
    KEYS.append(mat)
    return len(KEYS) - 1


# ---------------------------------------------------------------- things along a wall

class Wall:
    """The left (-1) or right (1) wall of a room: `box` puts something against it, by how far back, how high and how far out it is."""

    def __init__(self, m, r, side):
        self.m, self.r, self.side = m, r, side
        self.front = "east" if side < 0 else "west"  # the way what's on it faces

    def x(self, d, y=None):
        return self.side * (self.r.x(self.r.floor if y is None else y) - d)

    def box(self, a, b, y0, y1, d0, d1, mat, name, bone="trim", **k):
        w = min(self.r.x(y0), self.r.x(y1))
        x0, x1 = sorted((self.side * (w - d0), self.side * (w - d1)))
        return self.m.box(bone, x0, y0, a, x1, y1, b, mat, name=name, **k)

    def fronts(self, a, b, y0, y1, d, n, mat, knob=BRASS, drawers=False, name="cupboard_door"):
        """Doors (or drawers) across the front of something `d` deep, with a handle each."""
        for i in range(n):
            if drawers:
                p, q, lo, hi = a + 0.2, b - 0.2, y0 + (y1 - y0) * i / n + 0.15, y0 + (y1 - y0) * (i + 1) / n - 0.15
            else:
                p, q, lo, hi = a + (b - a) * i / n + 0.2, a + (b - a) * (i + 1) / n - 0.2, y0 + 0.2, y1 - 0.2
            self.box(p, q, lo, hi, d - 0.05, d + 0.25, mat, name)
            mid = (p + q) / 2 if drawers else (q - 0.8 if i % 2 == 0 else p + 0.8)
            half, tall = (0.7, 0.16) if drawers else (0.16, 0.7)
            y = (lo + hi) / 2 if drawers else hi - 1.5
            self.box(mid - half, mid + half, y - tall, y + tall, d + 0.2, d + 0.5, knob, "cupboard_handle")

    def top(self, a, b, y, d, mat, thick=0.6, over=0.5, name="worktop"):
        self.box(a - 0.05, b + 0.05, y - thick, y, 0.0, d + over, mat, name, split=14)

    def lockers(self, a, b, d, n, mat, knob=BRASS, high=5.4):
        """Cupboards overhead, if there's the height for them; returns how high their undersides are."""
        r = self.r
        b = min(b, r.bed[0] - 0.4) if r.loft else b
        y1 = r.top - 0.3
        y0 = y1 - high
        if y0 < r.worktop + 7.6 or b - a < 4:
            return y1
        w = min(r.x(y0), r.x(y1))
        self.box(a, b, y0, y1, 0.0, d, mat, "locker", split=14)
        for i in range(n):
            p, q = a + (b - a) * i / n + 0.2, a + (b - a) * (i + 1) / n - 0.2
            self.box(p, q, y0 + 0.3, y1 - 0.3, d, d + 0.25, mat, "locker_door")
            self.box((p + q) / 2 - 0.7, (p + q) / 2 + 0.7, y0 + 0.7, y0 + 1.0, d + 0.2, d + 0.5, knob, "cupboard_handle")
        return y0

    def spot(self, d, y, z):
        """Where something `d` out from the wall is: x, y, z."""
        return self.side * (min(self.r.x(self.r.floor), self.r.x(y)) - d), y, z


def jar(m, at, r, h, mat, lid=None, bone="trim", name="jar"):
    x, y, z = at
    P.tube(m, bone, (x, y, z), (x, y + h, z), r, mat, 8, name, "%s%s%s%d" % (name, r, h, key(mat)))
    if lid is not None:
        P.tube(m, bone, (x, y + h, z), (x, y + h + 0.4, z), r * 0.9, lid, 8, name + "_lid", "%slid%s%d" % (name, r, key(lid)))


def bottle(m, at, r, h, mat, name="bottle"):
    x, y, z = at
    P.tube(m, "trim", (x, y, z), (x, y + h * 0.62, z), r, mat, 8, name, "%s%s%s%d" % (name, r, h, key(mat)))
    P.tube(m, "trim", (x, y + h * 0.62, z), (x, y + h, z), r * 0.4, mat, 6, name, "%sneck%s%s%d" % (name, r, h, key(mat)))


def pot(m, at, r, h, mat, lid=True):
    x, y, z = at
    P.tube(m, "trim", (x, y, z), (x, y + h, z), r, mat, 12, "pot", "pot%s" % r)
    m.ring("trim", (x, y + h, z), r * 0.9, r * 1.08, 0.12, 12, mat, 1, "pot", "potrim%s" % r)
    if lid:
        spun(m, "trim", (x, y + h + 0.1, z), [(0.0, r * 0.96), (0.35, r * 0.5), (0.45, 0.05)], 12, mat, "pot_lid")
        P.tube(m, "trim", (x, y + h + 0.4, z), (x, y + h + 0.9, z), 0.3, M.black, 6, "pot_knob", "potknob")
    for q in (-1, 1):
        m.box("trim", x - 0.4, y + h - 0.7, z + q * (r + 0.3) - 0.3, x + 0.4, y + h - 0.4, z + q * (r + 0.3) + 0.3, M.black, name="pot_handle")


def pan(m, at, r, way, what=None):
    x, y, z = at
    P.tube(m, "trim", (x, y, z), (x, y + 0.25, z), r, CAST, 12, "pan", "pan%s" % r)
    m.ring("trim", (x, y + 0.45, z), r * 0.9, r * 1.06, 0.35, 12, CAST, 1, "pan", "panrim%s" % r)
    m.rod("trim", (x, y + 0.7, z + way * r), (x, y + 1.1, z + way * (r + 2.6)), (0.14, 0.24), M.black, "pan_handle")
    if what is not None:
        P.roundel(m, "trim", (x, y + 0.42, z), 1, 1, r * 0.86, what, "pan_food")


def egg(F, rgba):
    """Two eggs, sunny side up."""
    rgba[..., :3] = (52, 48, 46)
    cx, cz = F.cube.pivot_mid[0], F.cube.pivot_mid[2]
    for dx, dz in ((-0.45, -0.3), (0.5, 0.4)):
        d = np.hypot(F.x - cx - dx, F.z - cz - dz) + 0.18 * (noise(F.P, 0.8, 3) - 0.5)
        rgba[d < 0.75, :3] = (246, 244, 236)
        rgba[d < 0.32, :3] = (246, 178, 40)


def burners(w, y, d, zs, knobs=True, front=None):
    """A hob: gas rings with cast grates over them, let into the top."""
    m, r = w.m, w.r
    for z in zs:
        x, _, _ = w.spot(d, y, z)
        P.tube(m, "trim", (x, y, z), (x, y + 0.25, z), 0.75, CAST, 8, "gas_ring", "gasring")
        for q in (-1, 1):
            m.box("trim", x - 1.5, y + 0.3, z + q * 0.7 - 0.1, x + 1.5, y + 0.55, z + q * 0.7 + 0.1, CAST, name="grate", share="grate")
            m.box("trim", x + q * 1.4 - 0.1, y + 0.05, z - 1.3, x + q * 1.4 + 0.1, y + 0.5, z + 1.3, CAST, name="grate", share="grateleg")
    if knobs:
        for z in zs:
            w.box(z - 0.4, z + 0.4, y - 1.7, y - 0.9, front, front + 0.45, M.black, "knob", share="cookknob")


def sink(w, a, b, y, d, tap=M.chrome):
    """A basin let into the top, and a tap that's bent over it."""
    m = w.m
    x, _, _ = w.spot(d / 2 + 0.4, y, 0)
    m.box("trim", x - 2.0, y - 0.05, a, x + 2.0, y + 0.15, b, POLISH, name="sink_rim")
    m.box("trim", x - 1.6, y + 0.1, a + 0.4, x + 1.6, y + 0.18, b - 0.4, M.on(M.flat((108, 112, 118), 0.04), M.dots((40, 42, 46), [(0.5, 0.5)], 0.4)), name="sink")
    z = (a + b) / 2
    x0, x1 = w.spot(1.0, y, z)[0], w.spot(d / 2 - 0.2, y, z)[0]
    m.rod("trim", (x0, y, z), (x0, y + 3.0, z), 0.22, tap, "tap", square=False)
    m.rod("trim", (x0, y + 3.0, z), (x1, y + 3.2, z), 0.2, tap, "tap", square=False)
    m.rod("trim", (x1, y + 3.2, z), (x1, y + 2.3, z), 0.2, tap, "tap", square=False)
    for q in (-1, 1):
        m.box("trim", x0 - 0.2, y, z + q * 1.0 - 0.2, x0 + 0.2, y + 0.7, z + q * 1.0 + 0.2, tap, name="tap_handle", share="taph")


def hood(w, a, b, d, mat, y0=None, lamp=True):
    """An extractor: it takes the smoke up through the roof."""
    m, r = w.m, w.r
    y1 = r.top - 0.2
    b = min(b, r.bed[0] - 0.4) if r.loft else b
    y0 = max(r.worktop + 7.4, y1 - 6.4) if y0 is None else y0
    if y1 - y0 < 1.4 or b - a < 3:
        return
    s, x0, x1 = w.side, min(r.x(y0), r.x(y1)), min(r.x(y0), r.x(y1)) - d
    ym = y0 + min(1.6, (y1 - y0) * 0.5)
    w.box(a, b, y0, ym, 0.0, d, mat, "hood", split=14)
    m.panel("trim", [(s * x1, ym, a), (s * x1, ym, b), (s * (x0 - d * 0.42), y1, b - 1.2), (s * (x0 - d * 0.42), y1, a + 1.2)], mat, out=(-s, 0.4, 0), name="hood")
    for z, zz, q in ((a, a + 1.2, -1), (b, b - 1.2, 1)):
        m.panel("trim", [(s * x0, ym, z), (s * x1, ym, z), (s * (x0 - d * 0.42), y1, zz), (s * x0, y1, zz)], mat, out=(0, 0.2, q), name="hood")
    w.box(a + 0.4, b - 0.4, y0 - 0.12, y0 + 0.02, 0.4, d - 0.4, M.slats((172, 176, 182), (60, 62, 68), 0.75, 0.4, vertical=True), "hood_filter")
    if lamp:
        w.box((a + b) / 2 - 2.0, (a + b) / 2 + 2.0, y0 - 0.3, y0, d - 1.4, d - 0.5, GLOW, "hood_lamp", bone="lights")


def splash(w, a, b, y0, y1, mat):
    """What's on the wall behind it all."""
    m, r, s = w.m, w.r, w.side
    y1 = min(y1, r.top - 0.4)
    m.panel("trim", [(s * (r.x(y0) - 0.12), y0, a), (s * (r.x(y0) - 0.12), y0, b), (s * (r.x(y1) - 0.12), y1, b), (s * (r.x(y1) - 0.12), y1, a)], mat, out=(-s, 0, 0), along=(0, 0, 1), name="splashback")


# ---------------------------------------------------------------- kitchens

def carcass(w, a, b, mat, d=None, kick=True):
    r = w.r
    d = r.deep if d is None else d
    if kick:
        w.box(a + 0.2, b - 0.2, r.floor, r.floor + 0.9, 0.0, d - 0.6, M.black, "plinth", split=14)
    w.box(a, b, r.floor + (0.9 if kick else 0.0), r.worktop - 0.6, 0.0, d, mat, "carcass", split=14)
    return d


def kitchen_stove(m, r):
    """A camping stove on a trestle, a gas bottle under it, and a box to keep the milk cold."""
    w = Wall(m, r, -1)
    a, _ = r.kitchen
    a, b, y, f = a + 0.4, a + 13.0, r.worktop, r.floor
    w.top(a, b, y, 6.0, PINE, 0.7)
    for z in (a + 0.8, b - 0.8):
        for p, q in ((0.6, 5.6), (5.6, 0.6)):
            m.rod("trim", w.spot(p, f, z), w.spot(q, y - 0.7, z), (0.3, 0.3), PINE, "trestle")
    g = M.flat((62, 110, 78), 0.05)
    # the stove, with its lid up behind it for the wind
    w.box(a + 0.8, a + 9.0, y, y + 1.5, 1.4, 5.8, {"*": g, "up": M.flat((150, 154, 160), 0.05)}, "camp_stove")
    x0 = min(r.x(y + 1.5), r.x(y + 5.6))
    m.box("trim", -(x0 - 0.7), y + 1.4, a + 0.8, -(x0 - 1.1), y + 5.4, a + 9.0, g, rot=(0, 0, 8), name="stove_lid")
    for q in (0.8, 9.0):
        m.panel("trim", [w.spot(1.4, y + 1.5, a + q), w.spot(4.6, y + 1.5, a + q), w.spot(1.2, y + 4.6, a + q)], g, out=(0, 0, 1), back=g, name="wind_guard")
    burners(w, y + 1.5, 3.6, (a + 2.8, a + 7.0), True, 5.8)
    x, _, z = w.spot(3.6, 0, a + 2.8)
    P.tube(m, "trim", (x, y + 2.1, z), (x, y + 3.8, z), 1.35, RED, 10, "kettle")
    spun(m, "trim", (x, y + 3.8, z), [(0.0, 1.35), (0.6, 0.8), (0.75, 0.1)], 10, RED, "kettle")
    m.rod("trim", (x, y + 3.0, z + 1.2), (x, y + 4.2, z + 2.3), 0.24, RED, "kettle_spout")
    for p, q in (((x, y + 4.2, z - 1.1), (x, y + 5.4, z - 0.6)), ((x, y + 5.4, z - 0.6), (x, y + 5.4, z + 0.6)), ((x, y + 5.4, z + 0.6), (x, y + 4.4, z + 1.0))):
        m.rod("trim", p, q, 0.16, M.black, "kettle_handle")
    pan(m, w.spot(3.6, y + 2.05, a + 7.0), 1.6, 1, egg)
    # the gas, and its hose
    x, _, z = w.spot(3.0, 0, a + 3.6)
    spun(m, "trim", (x, f, z), [(0.0, 1.9), (0.5, 2.1), (4.4, 2.1), (5.4, 1.2), (5.8, 0.6)], 12, BLUE, "gas_bottle")
    P.tube(m, "trim", (x, f + 5.7, z), (x, f + 6.4, z), 0.5, BRASS, 6, "gas_valve")
    m.rod("trim", (x, f + 6.2, z), w.spot(1.2, y + 0.6, a + 1.2), 0.18, M.flat((220, 120, 40), 0.04), "gas_hose", square=False)
    # and a cool box
    w.box(a + 7.0, b - 0.4, f, f + 4.4, 0.8, 5.6, M.flat((58, 128, 160), 0.05), "cool_box")
    w.box(a + 6.8, b - 0.2, f + 4.4, f + 5.4, 0.6, 5.8, WHITE, "cool_box_lid")
    jar(m, w.spot(2.2, y, b - 1.8), 0.6, 1.6, M.flat((168, 92, 52), 0.05), M.black)
    jar(m, w.spot(4.2, y, b - 1.4), 0.6, 1.1, WHITE, name="mug")


def kitchen_galley(m, r):
    """Oak doors, a sink, two rings, and mugs on hooks."""
    w = Wall(m, r, -1)
    a, b = r.kitchen
    y, d = r.worktop, carcass(w, a, b, OAK)
    n = max(2, round((b - a) / 4.8))
    w.fronts(a, b, r.floor + 1.0, y - 2.2, d, n, OAK)
    w.box(a + 0.2, b - 0.2, y - 2.2, y - 0.7, d - 0.05, d + 0.2, OAK, "drawer_front", split=14)
    w.top(a, b, y, d, M.planks((190, 140, 86), 1.2), 0.7)
    k = (b - a) / 19.0
    sink(w, a + 1.4, a + 1.4 + 5.0 * k, y, d)
    z = (b - 5.6 * k, b - 2.2 * k)
    w.box(z[0] - 1.7, z[1] + 1.7, y - 0.05, y + 0.2, 1.4, d - 0.8, M.flat((40, 41, 45), 0.04), "hob")
    burners(w, y + 0.15, d / 2 + 0.5, z, True, d)
    pan(m, w.spot(d / 2 + 0.5, y + 0.7, z[0]), 1.5, -1, M.on(M.flat((196, 92, 40), 0.2, edged=False)))
    y0 = w.lockers(a, b, 4.2, n, OAK)
    splash(w, a, b, y, y0, tiles((214, 226, 220), (170, 178, 174)))
    rail = min(y0 - 0.6, y + 7.0)
    m.rod("trim", w.spot(0.6, rail, a + 0.6), w.spot(0.6, rail, b - 0.6), 0.14, BRASS, "mug_rail")
    for i, c in enumerate((RED, YELLOW, BLUE, WHITE)):
        x, _, z_ = w.spot(1.0, rail, a + 2.0 + i * 1.9)
        m.box("trim", x - 0.5, rail - 1.7, z_ - 0.5, x + 0.5, rail - 0.6, z_ + 0.5, c, name="mug", share="mug%d" % i)
        m.box("trim", x - 0.1, rail - 0.7, z_ - 0.1, x + 0.1, rail, z_ + 0.1, BRASS, name="mug_hook", share="mughook")
    zc = a + 1.4 + 5.0 * k + 1.4
    for i, c in enumerate(((186, 60, 44), (92, 126, 62), (206, 164, 76))):
        jar(m, w.spot(1.4, y, zc + i * 1.3), 0.5, 1.4, M.flat(c, 0.08), BRASS)


def kitchen_full(m, r):
    """What a house has: an oven under four rings, a copper hood, a deep sink, and doors painted cream."""
    w = Wall(m, r, -1)
    a, b = r.kitchen
    y, d = r.worktop, carcass(w, a, b, CREAM)
    marble = M.on(M.flat((224, 223, 219), 0.03))
    o0, o1 = b - 8.0, b - 0.6
    w.fronts(a, o0 - 0.2, r.floor + 1.0, y - 0.7, d, 2 if o0 - a < 9 else 3, CREAM, COPPER)
    w.top(a, b, y, d, marble, 0.7)
    # the oven, with its window and something in it
    w.box(o0, o1, r.floor + 1.0, y - 0.6, d - 0.05, d + 0.35, M.flat((44, 58, 66), 0.04), "oven")
    w.box(o0 + 1.0, o1 - 1.0, r.floor + 2.4, y - 3.6, d + 0.3, d + 0.42, M.on(M.flat((70, 40, 22), 0.1, edged=False), M.slats((112, 66, 34), (70, 40, 22), 1.3, 0.3)), "oven_window")
    w.box(o0 + 0.6, o1 - 0.6, y - 3.1, y - 2.75, d + 0.3, d + 0.9, COPPER, "oven_handle")
    zs = [o0 + (o1 - o0) * t for t in (0.24, 0.76)]
    w.box(o0, o1, y - 0.05, y + 0.2, 0.8, d - 0.3, M.flat((40, 41, 45), 0.04), "hob")
    for dd in (d * 0.30, d * 0.72):
        burners(w, y + 0.15, dd, zs, dd > d / 2, d + 0.3)
    pot(m, w.spot(d * 0.32, y + 0.7, zs[1]), 1.45, 2.0, COPPER)
    pan(m, w.spot(d * 0.72, y + 0.7, zs[0]), 1.4, -1, egg)
    sink(w, a + 1.0, min(a + 5.6, o0 - 0.6), y, d, COPPER)
    y0 = w.lockers(a, o0 - 0.4, 4.2, 2, CREAM, COPPER)
    hood(w, o0, o1, d * 0.8, COPPER)
    splash(w, a, b, y, y0, tiles((112, 158, 150), (206, 214, 208)))
    z = min(a + 6.2, o0 - 1.2)
    if o0 - z > 1.0:
        jar(m, w.spot(2.0, y, z), 0.75, 1.8, WHITE, name="crock")
        for i, dx in enumerate((-0.3, 0.3)):
            m.rod("trim", w.spot(2.0 + dx, y + 1.6, z), w.spot(2.0 + dx * 2.6, y + 3.6, z + dx), 0.14, OAK, "spoon")


def patty(c=(92, 52, 34)):
    return M.flat(c, 0.16, edged=False)


def griddle_top(F, rgba):
    """Hot steel, worn bright in the middle and brown round the edges."""
    t = noise(F.P, 3.0, 5) * 0.5 + 0.5 * np.clip(np.minimum(np.minimum(F.a, F.w - F.a) / 2, np.minimum(F.b, F.h - F.b) / 2), 0, 1)
    rgba[..., :3] = np.array([60, 52, 46]) * (1 - t)[..., None] + np.array([124, 124, 128]) * t[..., None]


def kitchen_griddle(m, r):
    """A flat-top as long as your arm, a hood over it, and the orders on a rail."""
    w = Wall(m, r, -1)
    a, b = r.kitchen
    y, d, f = r.worktop, r.deep, r.floor
    for z in (a + 0.4, (a + b) / 2, b - 0.4):
        for dd in (0.5, d - 0.5):
            w.box(z - 0.35, z + 0.35, f, y - 0.6, dd - 0.35, dd + 0.35, POLISH, "table_leg", share="steelleg")
    w.box(a, b, f + 2.6, f + 3.1, 0.0, d, STEEL, "undershelf", split=14)
    w.top(a, b, y, d, STEEL, 0.6, 0.0)
    g0, g1 = a + 0.6, b - 4.6
    w.box(g0, g1, y - 3.4, y + 0.7, 0.8, d + 0.4, {"*": STEEL, "up": griddle_top}, "griddle", split=15)
    for z0, z1, d0, d1 in ((g0, g1, 0.8, 1.1), (g0, g0 + 0.3, 0.8, d - 1.0), (g1 - 0.3, g1, 0.8, d - 1.0)):
        w.box(z0, z1, y + 0.6, y + 2.0, d0, d1, POLISH, "splash_guard", split=15)
    n = max(3, round((g1 - g0) / 2.4))
    for i in range(n):
        z = g0 + (g1 - g0) * (i + 0.5) / n
        w.box(z - 0.4, z + 0.4, y - 2.6, y - 1.8, d + 0.35, d + 0.85, M.on(M.black, M.dots((236, 60, 50), [(0.5, 0.2)], 0.15)), "knob", share="gridknob")
        for j, dd in enumerate((2.6, 5.2)):
            x, _, _ = w.spot(dd, y, 0)
            if (i + j) % 4 == 3:  # buns, toasting
                P.tube(m, "trim", (x, y + 0.7, z), (x, y + 1.2, z), 0.95, M.flat((222, 164, 88), 0.08), 10, "bun", "bun")
            else:
                P.tube(m, "trim", (x, y + 0.7, z), (x, y + 1.05, z), 0.9, patty() if (i + j) % 3 else patty((240, 190, 60)), 10, "patty", "patty%d" % ((i + j) % 3 == 0))
    # sauce, a stack of plates, and the spatula
    for i, c in enumerate((RED, YELLOW, WHITE)):
        bottle(m, w.spot(1.6 + i * 1.5, y, b - 1.4), 0.5, 2.6, c)
    x, _, z = w.spot(d - 2.0, 0, b - 2.6)
    for i in range(4):
        P.tube(m, "trim", (x, y + i * 0.32, z), (x, y + i * 0.32 + 0.24, z), 1.3, WHITE, 10, "plate", "plate")
    m.rod("trim", w.spot(4.4, y + 0.95, g1 - 1.6), w.spot(7.6, y + 1.6, g1 + 0.4), (0.12, 0.2), M.black, "spatula")
    hood(w, a + 0.2, b - 0.2, d * 0.86, STEEL)
    splash(w, a, b, y, y + 7.0, STEEL)
    ry = min(r.top - 1.0, y + 7.2)
    x = -(min(r.x(ry), r.x(y)) - d * 0.86 - 0.2)
    m.rod("trim", (x, ry, a + 0.8), (x, ry, (r.bed[0] if r.loft else b) - 0.8), 0.16, M.chrome, "order_rail")
    for i, c in enumerate(((250, 246, 232), (252, 232, 170), (250, 246, 232))):
        z = a + 2.4 + i * 1.9
        m.box("trim", x + 0.12, ry - 1.9, z - 0.55, x + 0.2, ry + 0.1, z + 0.55, M.on(M.flat(c, 0.02), M.slats(c, (150, 146, 140), 0.5, 0.25)), name="order")


def fry_oil(F, rgba):
    k = noise(F.P, 0.9, 9)
    rgba[..., :3] = np.array([222, 160, 44]) * (0.82 + 0.3 * k)[..., None]
    rgba[grain(F.P, 4, 0.5) > 0.86, :3] = (250, 224, 150)


def fries(F, rgba):
    k = np.floor(F.a / 0.4 + 2 * noise(F.P, 0.8, 3))
    rgba[..., :3] = np.array([240, 196, 92]) * (0.80 + 0.26 * ((np.sin(k * 12.9) * 43758.5) % 1.0))[..., None]


def kitchen_fryer(m, r):
    """Two vats of oil with a basket in each, and somewhere warm for what comes out of them."""
    w = Wall(m, r, -1)
    a, b = r.kitchen
    y, d, f = r.worktop, r.deep, r.floor
    v = min(5.4, (b - a - 5.0) / 2)
    for i in range(2):
        p, q = a + 0.3 + i * (v + 0.3), a + 0.3 + i * (v + 0.3) + v
        w.box(p, q, f + 0.8, y - 0.2, 0.2, d, STEEL, "fryer")
        for z in (p + 0.5, q - 0.5):
            w.box(z - 0.3, z + 0.3, f, f + 0.8, d - 1.0, d - 0.4, M.black, "fryer_foot", share="fryfoot")
        w.box(p + 0.3, q - 0.3, f + 1.2, y - 4.2, d - 0.05, d + 0.2, POLISH, "fryer_door")
        w.box(q - 1.4, q - 1.0, f + 3.4, f + 5.0, d + 0.15, d + 0.45, M.black, "cupboard_handle")
        w.box(p + 0.4, q - 0.4, y - 3.6, y - 2.0, d - 0.05, d + 0.25, M.on(M.black, M.dots((90, 220, 110), [(0.75, 0.4)], 0.2)), "fryer_dial")
        w.box(p + 0.5, q - 0.5, y - 0.25, y - 0.1, 1.6, d - 0.6, fry_oil, "oil")
        w.box(p, q, y - 0.3, y + 3.0, 0.2, 1.2, STEEL, "fryer_back")
        for z0, z1, d0, d1 in ((p, p + 0.4, 1.0, d), (q - 0.4, q, 1.0, d), (p, q, d - 0.5, d)):
            w.box(z0, z1, y - 0.3, y + 0.25, d0, d1, POLISH, "fryer_rim")
        # a basket: one's draining, up on its hook, and one's down in the oil
        up = 1.6 if i else 0.2
        wire = M.mesh((0, 0, 0), (196, 199, 206), 0.75, cut=True)
        x0, x1 = w.spot(2.0, y, 0)[0], w.spot(d - 1.6, y, 0)[0]
        for pts, o in (([(x1, y - 0.4 + up, p + 0.9), (x1, y - 0.4 + up, q - 0.9), (x1, y + 1.2 + up, q - 0.9), (x1, y + 1.2 + up, p + 0.9)], (1, 0, 0)),
                       ([(x0, y - 0.4 + up, p + 0.9), (x1, y - 0.4 + up, p + 0.9), (x1, y + 1.2 + up, p + 0.9), (x0, y + 1.2 + up, p + 0.9)], (0, 0, -1)),
                       ([(x0, y - 0.4 + up, q - 0.9), (x1, y - 0.4 + up, q - 0.9), (x1, y + 1.2 + up, q - 0.9), (x0, y + 1.2 + up, q - 0.9)], (0, 0, 1))):
            m.panel("trim", pts, wire, out=o, name="basket")
        m.panel("trim", [(x0, y + 0.7 + up, p + 0.95), (x1, y + 0.7 + up, p + 0.95), (x1, y + 0.7 + up, q - 0.95), (x0, y + 0.7 + up, q - 0.95)], fries, out=(0, 1, 0), name="fries")
        zz = (p + q) / 2
        m.rod("trim", (x1, y + 1.1 + up, zz), (x1 + 3.4, y + 1.9 + up, zz), (0.2, 0.3), M.black, "basket_handle")
    # the warm end
    p = a + 0.3 + 2 * (v + 0.3)
    w.box(p, b, f, y - 0.6, 0.0, d, STEEL, "carcass")
    w.fronts(p, b, f + 0.6, y - 0.8, d, 1, STEEL, M.black)
    w.top(p, b, y, d, POLISH, 0.6, 0.0)
    w.box(p + 0.4, b - 0.4, y, y + 0.9, 1.0, d - 0.6, {"*": POLISH, "up": fries}, "fries_tray")
    for z in (p + 0.5, b - 0.5):
        m.rod("trim", w.spot(1.2, y, z), w.spot(1.2, y + 5.0, z), 0.16, M.chrome, "heat_lamp_post")
    w.box(p + 0.2, b - 0.2, y + 4.8, y + 5.5, 1.0, d - 1.4, RED, "heat_lamp")
    w.box(p + 0.6, b - 0.6, y + 4.7, y + 4.85, 1.6, d - 2.0, M.flat((255, 178, 96), 0.0, edged=False), "heat_lamp", bone="lights")
    hood(w, a, p - 0.2, d * 0.86, STEEL)
    splash(w, a, b, y, y + 6.6, STEEL)


def kitchen_pizza(m, r):
    """A brick dome with a fire in the back of it. It isn't light."""
    w = Wall(m, r, -1)
    a, b = r.kitchen
    y, d, f = r.worktop, r.deep, r.floor
    o0, o1 = a + 0.4, a + 11.4
    if b - a < 16:
        o1 = a + 9.0
    # a stone stand with the logs in it
    w.box(o0, o1, f, f + 1.4, 0.0, d + 0.4, bricks(), "oven_base", split=14)
    for z0, z1 in ((o0, o0 + 1.6), (o1 - 1.6, o1)):
        w.box(z0, z1, f + 1.4, y - 3.0, 0.0, d + 0.4, bricks(), "oven_base")
    w.box(o0 + 1.6, o1 - 1.6, f + 1.4, y - 3.0, 0.0, 0.8, M.void, "log_store")
    n = max(2, int((o1 - o0 - 3.6) / 1.7))
    for j in range(2):
        for i in range(n - j % 2):
            z = o0 + 2.7 + j * 0.8 + i * 1.7
            if z + 0.8 < o1 - 1.6:
                x0, x1 = w.spot(1.0, 0, 0)[0], w.spot(d - 0.2, 0, 0)[0]
                P.tube(m, "trim", (x0, f + 2.2 + j * 1.5, z), (x1, f + 2.2 + j * 1.5, z), 0.75, M.wood((122, 84, 54)), 7, "log", "log")
    w.box(o0 - 0.2, o1 + 0.2, y - 3.0, y - 1.8, 0.0, d + 0.8, M.flat((172, 168, 160), 0.1), "oven_hearth", split=14)
    # the dome, plastered white, and its mouth
    zc, half = (o0 + o1) / 2, (o1 - o0) / 2 - 0.2
    x0 = r.x(y)
    high = min(8.4, r.top - y - 1.4, (r.bed[2] - 5 - y if r.loft and o1 > r.bed[0] else 99))
    plaster = M.flat((216, 204, 186), 0.08, edged=False)
    rings = [(0.0, 1.0), (0.34, 0.98), (0.66, 0.80), (0.88, 0.5), (1.0, 0.06)]
    cx = -(x0 - d * 0.5)
    for (h0, r0), (h1, r1) in zip(rings, rings[1:]):
        for i in range(12):
            t0, t1 = 2 * math.pi * i / 12, 2 * math.pi * (i + 1) / 12
            at = lambda h, rr, t: (cx + d * 0.5 * rr * math.cos(t), y - 1.8 + (high + 1.8) * h, zc + half * rr * math.sin(t))
            m.panel("trim", [at(h0, r0, t0), at(h0, r0, t1), at(h1, r1, t1), at(h1, r1, t0)], plaster, out=(math.cos((t0 + t1) / 2), 0.3 + h0, math.sin((t0 + t1) / 2)), name="oven_dome")
    x = cx + d * 0.5 + 0.3
    mouth = lambda F: (np.abs(F.z - zc) < 2.3) & (F.y > y - 1.6) & (F.y < y + 1.0 + 1.2 * np.sqrt(np.clip(1 - ((F.z - zc) / 2.3) ** 2, 0, 1)))

    def arch(F, rgba):
        bricks()(F, rgba)
        inn = mouth(F)
        rgba[inn, :3] = np.array([64, 26, 14])
        fire = inn & (F.y < y - 0.4 + 1.8 * noise(F.P, 1.0, 3))
        rgba[fire, :3] = (255, 150, 44)
        rgba[inn & (F.y < y - 0.9 + 1.4 * noise(F.P, 0.8, 8)), :3] = (255, 226, 130)
    m.box("trim", x - 1.4, y - 1.8, zc - 3.4, x + 0.3, y + 3.2, zc + 3.4, {"*": bricks(), "east": arch}, name="oven_mouth")
    cy = min(r.top - 0.1, r.bed[2] - 3.4 if r.loft else 99)
    P.tube(m, "trim", (cx - 0.6, y + high - 1.6, zc), (cx - 0.6, cy, zc), 0.95, M.flat((52, 53, 58), 0.06), 10, "flue")
    # a bench beside it, with one ready to go in
    p = o1 + 0.4
    w.box(p, b, f + 0.9, y - 0.6, 0.0, d, STEEL, "carcass")
    w.fronts(p, b, f + 1.0, y - 0.7, d, max(1, round((b - p) / 5)), STEEL, M.black)
    w.top(p, b, y, d, M.flat((206, 202, 194), 0.05), 0.6)
    x, _, _ = w.spot(d / 2 + 0.6, 0, 0)
    z = (p + b) / 2
    rr = min(2.4, (b - p) / 2 - 0.2)
    P.tube(m, "trim", (x, y, z), (x, y + 0.3, z), rr, M.flat((222, 176, 110), 0.08), 14, "pizza")
    P.roundel(m, "trim", (x, y + 0.34, z), 1, 1, rr * 0.86, pizza_top(x, z, rr * 0.86), "pizza")
    m.rod("trim", w.spot(0.6, f + 0.4, b - 0.7), w.spot(0.8, min(y + 9.0, r.top - 1), b - 0.9), 0.2, OAK, "peel")


def pizza_top(x, z, r):
    """Cheese, tomato and pepperoni, on one `r` across from its middle."""
    def f(F, rgba):
        n = noise(F.P, 0.8, 5)
        rgba[..., :3] = np.array([240, 196, 92]) * (0.9 + 0.2 * n)[..., None]
        rgba[n > 0.74, :3] = (222, 132, 56)
        for i in range(9):
            a, rr = i * 2.4, r * 0.86 * math.sqrt((i + 0.3) / 9)
            d = np.hypot(F.x - x - math.cos(a) * rr, F.z - z - math.sin(a) * rr)
            rgba[d < r * 0.17, :3] = (178, 46, 34)
            d = np.hypot(F.x - x - math.cos(a + 0.9) * rr, F.z - z - math.sin(a + 0.9) * rr)
            if i % 2:
                rgba[d < r * 0.08, :3] = (70, 120, 54)
    return f


def kitchen_smoker(m, r):
    """Low and slow: a black iron barrel with its fire off to one side."""
    w = Wall(m, r, -1)
    a, b = r.kitchen
    y, f = r.worktop, r.floor
    R = r.deep * 0.5
    x, _, _ = w.spot(R + 0.3, 0, 0)
    black = M.flat((38, 38, 41), 0.12, edged=False)
    z0, z1 = a + 4.4, b - 0.8
    cy = max(f + R + 3.0, y - R * 0.75)
    n = max(1, math.ceil((z1 - z0) / 13))
    for i in range(n):
        P.lathe(m, "trim", (x, cy, 0), [(z0 + (z1 - z0) * i / n, R), (z0 + (z1 - z0) * (i + 1) / n, R)], 12, black, "smoker")
    for z, q in ((z0, -1), (z1, 1)):
        P.roundel(m, "trim", (x, cy, z), 2, q, R * 0.99, black, "smoker")
        m.ring("trim", (x, cy, z), R * 0.97, R * 1.04, 0.25, 12, M.iron, 2, "smoker_band", "smband%s" % R)
    # its lid, with a cool handle and a dial to tell how hot it is
    seam = M.flat((14, 14, 16), 0.05, edged=False)
    m.rod("trim", (x + R * 0.98, cy + 0.2, z0 + 1.0), (x + R * 0.98, cy + 0.2, z1 - 1.0), (0.12, 0.14), seam, "lid_seam")
    m.rod("trim", (x + R * 1.22, cy + 1.2, z0 + 2.4), (x + R * 1.22, cy + 1.2, z1 - 2.4), 0.24, OAK, "smoker_handle", square=False)
    for z in (z0 + 2.4, z1 - 2.4):
        m.rod("trim", (x + R * 0.92, cy + 1.2, z), (x + R * 1.22, cy + 1.2, z), 0.16, M.steel, "smoker_handle")

    def dial(F, rgba):
        rgba[..., :3] = (240, 238, 228)
        c = F.cube.pivot_mid
        t, rr = np.arctan2(F.y - c[1], F.z - c[2]), np.hypot(F.y - c[1], F.z - c[2])
        rgba[rr > 0.82, :3] = (120, 122, 128)
        rgba[(rr > 0.5) & (rr < 0.75) & (t > 0) & (t < 1.2), :3] = (206, 60, 46)
        rgba[(rr < 0.7) & (np.abs(t - 1.5) < 0.2), :3] = (30, 30, 32)
    P.tube(m, "trim", (x + R * 0.8, cy + 2.2, (z0 + z1) / 2), (x + R * 0.86 + 0.5, cy + 2.2, (z0 + z1) / 2), 1.0, M.chrome, 10, "dial")
    P.roundel(m, "trim", (x + R * 0.86 + 0.56, cy + 2.2, (z0 + z1) / 2), 0, 1, 0.92, dial, "dial")
    # the firebox
    m.box("trim", x - R * 0.7, cy - R - 0.4, a + 0.2, x + R * 0.8, cy + R * 0.3, z0 - 0.2, black, name="firebox")
    m.box("trim", x + R * 0.8 - 0.05, cy - R + 0.4, a + 0.9, x + R * 0.8 + 0.2, cy - 0.8, z0 - 0.9, M.on(M.flat((196, 74, 26), 0.2, edged=False), M.slats((255, 176, 60), (60, 24, 14), 0.9, 0.4)), name="firebox_grate")
    for z in (a + 1.0, z0 + 0.8, z1 - 0.8):
        for q in (-1, 1):
            m.box("trim", x + q * R * 0.62 - 0.3, f, z - 0.3, x + q * R * 0.62 + 0.3, cy - R * 0.6, z + 0.3, M.iron, name="smoker_leg")
    top_ = min(r.top - 0.1, r.bed[2] - 3.4 if r.loft else 99)
    P.tube(m, "trim", (x - R * 0.4, cy + R * 0.7, z1 - 1.8), (x - R * 0.4, top_, z1 - 1.8), 0.85, black, 10, "flue")
    # split logs under it, and sausages over it
    for i in range(max(2, int((z1 - z0 - 3.0) / 1.9))):
        for j in range(2):
            z = z0 + 2.4 + i * 1.8 + j * 0.9
            if z < z1 - 1.6 and f + 0.8 + j * 1.35 < cy - R - 0.6:
                P.tube(m, "trim", (x - R * 0.5, f + 0.8 + j * 1.35, z), (x + R * 0.6, f + 0.8 + j * 1.35, z), 0.7, M.wood((112, 74, 46)), 7, "log", "hickory")
    ry = r.top - 1.4
    if ry - (cy + R) > 5.0 and not r.loft:
        xx = -(r.x(ry) - 3.0)
        m.rod("trim", (xx, ry, z0 + 0.6), (xx, ry, z1 - 3.4), 0.16, M.steel, "sausage_rail")
        for i in range(int((z1 - z0 - 5.0) / 1.1)):
            z = z0 + 1.4 + i * 1.1
            h = 2.6 if i % 3 else 3.4
            P.tube(m, "trim", (xx, ry - h, z), (xx, ry - 0.2, z), 0.42, M.flat((158, 62, 44) if i % 2 else (134, 46, 36), 0.1), 6, "sausage", "saus%d%d" % (i % 3 > 0, i % 2))


def kitchen_coffee(m, r):
    """Chrome, steam, and a tray of doughnuts."""
    w = Wall(m, r, -1)
    a, b = r.kitchen
    y, d, f = r.worktop, carcass(w, a, b, WALNUT), r.floor
    slate = M.flat((46, 54, 56), 0.05)
    w.box(a + 0.5, b - 0.5, f + 1.4, y - 1.2, d - 0.05, d + 0.15, M.planks((104, 68, 42), 1.6), "bar_front", split=14)
    w.top(a, b, y, d, slate, 0.7)
    # the machine
    e0 = a + 1.2
    e1 = e0 + min(9.6, (b - a) * 0.52)
    w.box(e0, e1, y + 0.4, y + 1.4, 1.0, d - 0.4, POLISH, "espresso_tray")
    w.box(e0, e1, y + 1.4, y + 6.0, 1.0, 3.4, M.chrome, "espresso_machine")
    w.box(e0 - 0.1, e1 + 0.1, y + 4.0, y + 6.2, 1.0, d - 1.4, {"*": M.chrome, w.front: M.on(RED)}, "espresso_machine")
    w.box(e0 + 0.6, e1 - 0.6, y + 4.6, y + 5.6, d - 1.45, d - 1.25, M.on(M.chrome, M.dots((40, 42, 46), [(0.1, 0.5), (0.9, 0.5)], 0.35)), "espresso_badge")
    for t in (0.28, 0.72):
        z = e0 + (e1 - e0) * t
        x, _, _ = w.spot(d - 2.4, 0, z)
        P.tube(m, "trim", (x, y + 3.2, z), (x, y + 4.0, z), 0.8, M.chrome, 10, "group_head", "grouph")
        m.rod("trim", (x, y + 3.4, z), (x + 2.4, y + 3.2, z), (0.24, 0.24), M.black, "portafilter")
        jar(m, (x, y + 1.4, z), 0.55, 0.9, WHITE, name="cup")
    m.rod("trim", w.spot(d - 1.6, y + 4.2, e1 - 0.3), w.spot(d - 0.8, y + 2.0, e1 + 0.2), 0.13, M.chrome, "steam_wand")
    for i in range(6):
        jar(m, w.spot(2.0 + (i % 2) * 1.5, y + 6.2, e0 + 1.2 + (i // 2) * 1.8), 0.6, 0.9, WHITE if i % 3 else M.flat((120, 176, 170), 0.04), name="cup")
    # the grinder, full of beans
    g = e1 + 1.8
    x, _, _ = w.spot(2.8, 0, g)
    m.box("trim", x - 1.0, y, g - 1.0, x + 1.2, y + 3.4, g + 1.0, M.black, name="grinder")
    spun(m, "trim", (x, y + 3.4, g), [(0.0, 0.7), (2.4, 1.3)], 8, M.flat((74, 44, 28), 0.3, edged=False), "hopper")
    P.tube(m, "trim", (x, y + 5.8, g), (x, y + 6.1, g), 1.35, M.black, 8, "hopper_lid")
    # doughnuts under glass
    p = g + 2.6
    if b - p > 2.0:
        x, _, _ = w.spot(d - 3.0, 0, 0)
        zz, rr = min((p + b) / 2, p + 2.0), min(2.0, (b - p) / 2)
        P.tube(m, "trim", (x, y, zz), (x, y + 0.9, zz), 0.6, WHITE, 8, "cake_stand")
        P.tube(m, "trim", (x, y + 0.9, zz), (x, y + 1.15, zz), rr, WHITE, 12, "cake_stand")
        for i in range(4):
            t = i * math.pi / 2 + 0.5
            m.ring("trim", (x + rr * 0.55 * math.cos(t), y + 1.45, zz + rr * 0.55 * math.sin(t)), 0.2, 0.62, 0.3, 8, M.flat(((232, 130, 160), (110, 64, 38), (244, 226, 190), (232, 130, 160))[i], 0.08), 1, "doughnut", "dough%d" % (i % 3))
        spun(m, "trim", (x, y + 1.15, zz), [(0.0, rr * 0.96), (1.4, rr * 0.9), (2.3, rr * 0.5), (2.5, 0.05)], 10, GLASS, "cake_dome")
    for j in (0, 1):  # shelves of syrup
        yy = y + 7.6 + j * 3.6
        lim = (r.bed[2] - 3.4 if r.loft else r.top) - 2.6
        if yy < lim:
            w.box(a + 0.6, b - 0.6, yy - 0.4, yy, 0.0, 2.2, WALNUT, "shelf", split=14)
            for i in range(int((b - a - 2.4) / 1.5)):
                c = ((196, 96, 40), (110, 58, 34), (222, 176, 84), (150, 40, 52), (238, 226, 200))[(i * 3 + j) % 5]
                bottle(m, w.spot(1.2, yy, a + 1.6 + i * 1.5), 0.45, 2.3, M.flat(c, 0.05))
    splash(w, a, b, y, y + 7.0, tiles((238, 236, 230), (70, 74, 78)))


# ---------------------------------------------------------------- beds

def mattress(m, r, y, z0, z1, blanket, sheet=WHITE, pillows=1, w=None):
    """The head's to the left, as somebody sleeping in it lies."""
    w = r.x(y) - 0.3 if w is None else w
    m.box("trim", -w, y - 1.7, z0, w, y, z1, sheet, name="mattress", split=16)
    n = pillows
    for i in range(n):
        a, b = z0 + 0.8 + (z1 - z0 - 1.2) * i / n, z0 + 0.4 + (z1 - z0 - 1.2) * (i + 1) / n
        m.box("trim", -w + 0.6, y, a, -w + 5.0, y + 1.0, b, M.flat((242, 241, 238), 0.03), name="pillow")
    m.box("trim", -w + 8.6, y - 1.2, z0 - 0.15, w + 0.08, y + 0.45, z1 + 0.05, blanket, name="blanket", split=16)
    m.box("trim", -w + 7.4, y - 1.0, z0 - 0.2, -w + 8.8, y + 0.55, z1 + 0.1, sheet, name="blanket_fold")


def bearers(m, r, z0, z1, y, mat):
    """What a bed that's up under the roof lies on."""
    w = r.x(y)
    for z in (z0 + 0.3, z1 - 0.3):
        m.box("trim", -w, y - 1.0, z - 0.4, w, y, z + 0.4, mat, name="bed_bearer", split=16)
    m.box("trim", -w, y - 0.4, z0, w, y, z1, mat, name="bed_board", split=16)


def base(m, r, z0, z1, y, mat, front=None, drawers=0, knob=BRASS):
    """A box right across to lie on, with drawers in the front of it to go under it."""
    w = r.x(r.floor)
    m.box("trim", -w, r.floor, z0, w, y, z1, mat, name="bed_base", split=16)
    if drawers:
        a, b = -w + 0.6, w - 0.6
        for i in range(drawers):
            p, q = a + (b - a) * i / drawers + 0.25, a + (b - a) * (i + 1) / drawers - 0.25
            m.box("trim", p, r.floor + 0.8, z0 - 0.25, q, y - 0.7, z0 + 0.05, front or mat, name="drawer_front", split=16)
            m.box("trim", (p + q) / 2 - 0.9, (r.floor + y) / 2 - 0.2, z0 - 0.6, (p + q) / 2 + 0.9, (r.floor + y) / 2 + 0.2, z0 - 0.2, knob, name="drawer_handle")


def bed_platform(m, r):
    """A sheet of ply, a mattress, and a blanket somebody's gran made."""
    z0, z1, y = r.bed
    if r.loft:
        bearers(m, r, z0, z1, y - 1.7, BIRCH)
        for i in range(4):
            yy = r.floor + 3.2 + i * 5.0
            m.rod("trim", (r.x(20) * 0.10, yy, z1 - 1.0), (r.x(20) * 0.42, yy, z1 - 1.0), 0.3, BIRCH, "ladder_rung")
        for t in (0.10, 0.42):
            m.rod("trim", (r.x(20) * t, r.floor, z1 - 1.0), (r.x(20) * t, y - 1.7, z1 - 1.0), 0.35, BIRCH, "ladder")
    else:
        base(m, r, z0, z1, y - 1.7, BIRCH, BIRCH, 2)
    mattress(m, r, y, z0, z1, quilted((196, 88, 62), (232, 196, 120), (92, 132, 138)))


def bed_bunks(m, r):
    """One up, one down. Whoever's youngest gets the top."""
    z0, z1, y = r.bed
    base(m, r, z0, z1, y - 1.7, PINE, PINE, 3)
    mattress(m, r, y, z0, z1, M.cloth((58, 98, 150), (222, 226, 230), 1.0))
    if not r.bunk:
        return
    u = r.bunk
    w = r.x(u + 1.0)
    bearers(m, r, z0, z1, u - 1.7, PINE)
    mattress(m, r, u, z0, z1, M.cloth((196, 60, 48), (238, 214, 180), 1.0))
    # a rail so they don't fall out of it, and a ladder up to it
    h = min(2.6, r.top - u - 1.6)
    m.rod("trim", (-w * 0.95, u + h, z0 + 0.2), (w * 0.34, u + h, z0 + 0.2), 0.3, PINE, "bunk_rail")
    for t in (-0.95, -0.52, -0.09, 0.34):
        m.rod("trim", (w * t, u - 1.7, z0 + 0.2), (w * t, u + h, z0 + 0.2), 0.3, PINE, "bunk_rail")
    for t in (0.50, 0.80):
        m.rod("trim", (w * t, r.floor, z0 - 1.3), (w * t, u + h, z0 - 0.2), 0.36, PINE, "ladder")
    k = 5
    for i in range(k):
        t = (i + 0.7) / k
        yy = r.floor + (u - r.floor) * t
        m.rod("trim", (w * 0.50, yy, z0 - 1.3 + 1.1 * t * 0.9), (w * 0.80, yy, z0 - 1.3 + 1.1 * t * 0.9), 0.3, PINE, "ladder_rung")


def bed_captain(m, r):
    """Off a ship: dark wood, brass, and drawers right to the floor."""
    z0, z1, y = r.bed
    if r.loft:
        bearers(m, r, z0, z1, y - 1.7, WALNUT)
        w = r.x(y)
        for i in range(3):  # its drawers are along the front edge, up there
            p, q = -w + 0.6 + (2 * w - 1.2) * i / 3 + 0.2, -w + 0.6 + (2 * w - 1.2) * (i + 1) / 3 - 0.2
            m.box("trim", p, y - 4.2, z0 + 0.3, q, y - 2.2, z0 + 5.0, WALNUT, name="drawer")
            m.box("trim", (p + q) / 2 - 0.7, y - 3.4, z0, (p + q) / 2 + 0.7, y - 3.0, z0 + 0.4, BRASS, name="drawer_handle")
    else:
        base(m, r, z0, z1, y - 1.7, WALNUT, WALNUT, 4)
        w = r.x(r.floor)
        m.box("trim", -w, y - 1.9, z0 - 0.3, w, y - 0.5, z0 + 0.3, WALNUT, name="bed_rail", split=16)
    mattress(m, r, y, z0 + 0.3, z1, M.on(M.flat((38, 56, 96), 0.06), M.dots((214, 176, 92), [(i / 8, j) for i in range(1, 8) for j in (0.2, 0.5, 0.8)], 0.2)))
    w = min(r.x(y), r.x(min(y + 5.0, r.top))) - 0.1
    top = min(y + 5.0, r.top - 0.4)
    m.box("trim", -w, y - 1.0, z0 + 0.2, -w + 0.7, top, z1, M.on(WALNUT, M.slats((112, 74, 46), (82, 52, 32), 2.4, 2.0, vertical=True)), name="headboard")
    for z in (z0 + 0.5, z1 - 0.3):
        P.tube(m, "trim", (-w + 0.4, top, z), (-w + 0.4, min(top + 0.8, r.top), z), 0.5, BRASS, 8, "bed_knob", "bedknob")
    if r.top - y > 8:  # a ship's lamp to read by
        m.box("trim", -w + 0.6, y + 5.8, (z0 + z1) / 2 - 0.4, -w + 1.6, y + 6.4, (z0 + z1) / 2 + 0.4, BRASS, name="lamp_arm")
        m.box("lights", -w + 0.8, y + 4.4, (z0 + z1) / 2 - 0.7, -w + 2.2, y + 5.8, (z0 + z1) / 2 + 0.7, GLOW, name="lamp")


def bed_canopy(m, r):
    """Velvet, tassels and fairy lights: for somebody who's camping under protest."""
    z0, z1, y = r.bed
    velvet, trim = M.cloth((118, 34, 62), (104, 28, 54), 0.5), M.gold
    if r.loft:
        bearers(m, r, z0, z1, y - 1.7, M.gold)
    else:
        base(m, r, z0, z1, y - 1.7, M.cloth((132, 42, 70), (112, 32, 58), 1.0))
        w = r.x(r.floor)
        m.box("trim", -w, y - 2.6, z0 - 0.2, w, y - 1.7, z0 + 0.1, trim, name="bed_braid", split=16)
    mattress(m, r, y, z0, z1, quilted((132, 42, 70), (214, 172, 96), (232, 214, 196), 2.4), pillows=2)
    top = r.top - 0.2
    if top - y < 7:
        return
    w = min(r.x(y), r.x(top)) - 0.1

    def drape(F, rgba):
        velvet(F, rgba)
        rgba[..., :3] *= (0.84 + 0.22 * np.abs(np.sin(F.x * 2.1)))[..., None]
    # a valance with a scalloped hem right across, and a curtain tied back at each side
    n = 6
    for i in range(n):
        a, b = -w + 2 * w * i / n, -w + 2 * w * (i + 1) / n
        c = (a + b) / 2
        m.panel("trim", [(a, top, z0 - 0.1), (b, top, z0 - 0.1), (b, top - 3.4, z0 - 0.1), (a, top - 3.4, z0 - 0.1)], drape, out=(0, 0, -1), back=drape,
                cut=lambda F, c=c, h=(b - a) / 2: F.y > top - 3.3 + 1.6 * ((F.x - c) / h) ** 2, name="valance")
        P.tube(m, "trim", (a + 0.001, top - 2.8, z0 - 0.2), (a + 0.001, top - 1.7, z0 - 0.2), 0.3, trim, 6, "tassel", "tassel")
    for q in (-1, 1):
        for (y0, a0, b0), (y1, a1, b1) in zip([(top - 0.4, 0.62, 1.0), (y + 4.4, 0.84, 1.0)], [(y + 4.4, 0.84, 1.0), (y - 2.0, 0.76, 1.0)]):
            m.panel("trim", [(q * w * a0, y0, z0 - 0.15), (q * w * b0, y0, z0 - 0.15), (q * w * b1, y1, z0 - 0.15), (q * w * a1, y1, z0 - 0.15)], drape, out=(0, 0, -1), back=drape, name="curtain")
        m.box("trim", *sorted((q * w * 0.83, q * w))[:1], y + 4.0, z0 - 0.35, sorted((q * w * 0.83, q * w))[1], y + 4.8, z0 + 0.05, trim, name="curtain_tie")
    k = 11
    for i in range(k):  # the lights sag from side to side of it
        t = (i + 0.5) / k
        x, yy = -w + 2 * w * t, top - 0.9 - 0.8 * abs(math.sin(t * math.pi * 3))
        m.box("lights", x - 0.25, yy - 0.25, z0 - 0.5, x + 0.25, yy + 0.25, z0 - 0.2, M.flat((255, 224, 150), 0.0, edged=False), name="fairy_light", share="fairy")


# ---------------------------------------------------------------- cupboards: under the counter, facing in

def cupboards_shelves(m, r):
    """Wire shelves and whatever'll go on them."""
    w = Wall(m, r, 1)
    a, b = r.hole
    y, d, f = r.worktop - 0.2, r.low, r.floor
    for z in (a + 0.3, b - 0.3):
        for dd in (0.4, d - 0.3):
            w.box(z - 0.25, z + 0.25, f, y, dd - 0.25, dd + 0.25, M.steel, "shelf_post", share="shelfpost")
    ys = (f + 0.8, f + (y - f) * 0.52, y)
    for yy in ys:
        w.box(a, b, yy - 0.4, yy, 0.1, d, {"*": M.steel, "up": M.slats((150, 154, 160), (84, 87, 93), 0.75, 0.4)}, "wire_shelf", split=14)
    kinds = ((206, 60, 46), (236, 186, 60), (70, 124, 74), (62, 104, 160), (232, 226, 210))
    z, i = a + 1.6, 0
    while z < b - 1.6:  # tins and jars above
        if i % 4 == 3:
            w.box(z - 0.8, z + 1.2, ys[1], ys[1] + 2.4, 1.0, d - 1.0, M.wood((168, 128, 82)), "crate")
            z += 1.0
        else:
            jar(m, w.spot(2.0 + (i % 2) * 1.6, ys[1], z), 0.65, 1.7, M.on(M.flat(kinds[i % 5], 0.05), M.slats((236, 232, 222), kinds[i % 5], 1.7, 0.5)), M.steel, name="tin%d" % (i % 5))
        z += 1.75
        i += 1
    z, i = a + 0.9, 0
    while z + 4.0 < b:  # crates and a sack below
        if i % 3 == 1:
            x, _, _ = w.spot(d / 2, 0, 0)
            spun(m, "trim", (x, ys[0], z + 1.9), [(0.0, 1.8), (1.4, 2.0), (2.8, 1.5), (3.2, 0.7), (3.8, 0.9)], 9, M.cloth((192, 166, 122), (176, 150, 106), 0.5), "sack")
        else:
            w.box(z, z + 3.8, ys[0], ys[0] + 3.0, 0.6, d - 0.4, M.planks((178, 138, 88), 1.0, "b"), "crate")
            w.box(z + 0.4, z + 3.4, ys[0] + 2.4, ys[0] + 3.4, 1.0, d - 0.8, M.on(M.flat((198, 146, 78) if i % 2 else (206, 70, 48), 0.25, edged=False)), "vegetables")
        z += 4.4
        i += 1


def cupboards_wood(m, r):
    """Cane doors and brass knobs."""
    w = Wall(m, r, 1)
    a, b = r.hole
    y, d, f = r.worktop, r.low, r.floor
    w.box(a + 0.2, b - 0.2, f, f + 0.9, 0.0, d - 0.6, M.black, "plinth", split=14)
    w.box(a, b, f + 0.9, y - 0.5, 0.0, d, OAK, "carcass", split=14)
    n = max(2, round((b - a) / 4.8))
    w.fronts(a, b, f + 1.0, y - 0.6, d, n, OAK)
    cane = M.on(M.flat((222, 194, 142), 0.05, edged=False), M.mesh((186, 152, 98), (226, 200, 150), 0.75))
    for i in range(n):
        p, q = a + (b - a) * i / n + 0.9, a + (b - a) * (i + 1) / n - 0.9
        w.box(p, q, f + 1.9, y - 2.6, d + 0.22, d + 0.3, cane, "cane")
    w.top(a, b, y - 0.1, d, M.planks((176, 126, 76), 1.2), 0.5, 0.3)


def cupboards_fridge(m, r):
    """A round-shouldered fridge in mint green, and a larder that slides out beside it."""
    w = Wall(m, r, 1)
    a, b = r.hole
    y, d, f = r.worktop, r.low, r.floor
    mint = M.coat((150, 206, 186), edged=True)
    e = a + min(7.4, (b - a) * 0.5)
    w.box(a, e, f + 0.5, y - 0.2, 0.0, d, mint, "fridge")
    w.box(a + 0.15, e - 0.15, y - 4.4, y - 0.5, d - 0.05, d + 0.5, mint, "fridge_door")
    w.box(a + 0.15, e - 0.15, f + 0.9, y - 4.7, d - 0.05, d + 0.5, mint, "fridge_door")
    for y0, y1 in ((y - 3.6, y - 2.0), (y - 7.6, y - 5.6)):
        w.box(e - 1.5, e - 1.1, y0, y1, d + 0.45, d + 0.95, M.chrome, "fridge_handle")
    w.box(a + 1.0, a + 3.6, y - 2.2, y - 1.5, d + 0.45, d + 0.6, M.chrome, "fridge_badge")
    for z in (a + 0.6, e - 0.6):
        w.box(z - 0.3, z + 0.3, f, f + 0.5, d - 0.9, d - 0.3, M.black, "fridge_foot", share="frfoot")
    p = e + 0.3
    w.box(p, b, f + 0.9, y - 0.5, 0.0, d, CREAM, "carcass", split=14)
    w.box(p + 0.2, b - 0.2, f, f + 0.9, 0.0, d - 0.6, M.black, "plinth", split=14)
    w.fronts(p, b, f + 1.0, y - 0.6, d, 3, CREAM, M.chrome, drawers=True)
    w.top(a, b, y - 0.1, d, BIRCH, 0.4, 0.5)


def cupboards_steel(m, r):
    """A chiller to work on: two doors under, and everything that goes on top in a row of tubs."""
    w = Wall(m, r, 1)
    a, b = r.hole
    y, d, f = r.worktop, r.low, r.floor
    w.box(a, b, f + 1.2, y - 0.5, 0.0, d, STEEL, "chiller", split=14)
    for z in (a + 0.6, b - 0.6):
        for dd in (0.6, d - 0.6):
            w.box(z - 0.35, z + 0.35, f, f + 1.2, dd - 0.35, dd + 0.35, M.black, "chiller_foot", share="chfoot")
    n = max(2, round((b - a) / 8.0))
    w.fronts(a, b, f + 2.6, y - 0.8, d, n, POLISH, M.black)
    w.box(a + 0.3, b - 0.3, f + 1.3, f + 2.4, d - 0.05, d + 0.25, M.slats((120, 123, 130), (30, 31, 34), 0.6, 0.3), "chiller_vent", split=14)
    w.top(a, b, y - 0.1, d, POLISH, 0.5, 0.3)
    k = max(4, round((b - a) / 2.4))
    stuff = ((92, 150, 62), (206, 58, 40), (240, 214, 96), (232, 230, 214), (128, 62, 44), (212, 142, 60), (70, 112, 54))
    for i in range(k):
        p = a + 0.6 + (b - a - 1.2) * i / k
        q = p + (b - a - 1.2) / k - 0.25
        w.box(p, q, y - 0.15, y + 0.12, d - 2.6, d - 0.6, {"*": POLISH, "up": M.on(M.flat(stuff[i % 7], 0.3, edged=False))}, "tub")


# ---------------------------------------------------------------- nooks: behind the kitchen in a bus

def stand(w, a, b, d):
    """What it stands on where the floor's over a wheel; returns how high that is."""
    r = w.r
    y = r.floor + r.stand
    if r.stand:
        w.box(a, b, r.floor, y, 0.0, d, M.planks((150, 112, 70), 2.0), "step_up", split=14)
    return y


def nook_dinette(m, r):
    """A table for two by the window, with a bench at each end of it."""
    w = Wall(m, r, -1)
    a, b = r.nook
    d = 11.0
    y = stand(w, a, b, d)
    leather, seam = M.leather((176, 58, 48)), M.flat((236, 228, 210), 0.03)
    for z0, z1, back in ((a + 0.2, a + 4.4, a + 0.2), (b - 4.4, b - 0.2, b - 1.4)):
        w.box(z0, z1, y, y + 2.4, 0.2, d - 0.6, OAK, "bench")
        w.box(z0 + 0.1, z1 - 0.1, y + 2.4, y + 4.0, 0.2, d - 0.6, leather, "bench_seat")
        w.box(back, back + 1.2, y + 4.0, y + 11.0, 0.6, d - 0.8, M.on(leather, M.slats((196, 72, 60), (150, 44, 38), 1.6, 1.3, vertical=True)), "bench_back")
        w.box(back - 0.05, back + 1.25, y + 10.8, y + 11.3, 0.5, d - 0.7, seam, "bench_piping")
    t0, t1, ty = a + 4.8, b - 4.8, y + 7.6
    w.box(t0, t1, ty, ty + 0.6, 0.0, d - 1.0, {"*": M.chrome, "up": M.flat((236, 233, 224), 0.03)}, "table")
    x, _, z = w.spot(d * 0.55, 0, (t0 + t1) / 2)
    P.tube(m, "trim", (x, y, z), (x, ty, z), 0.5, M.chrome, 8, "table_leg")
    P.tube(m, "trim", (x, y, z), (x, y + 0.4, z), 1.8, M.chrome, 10, "table_foot")
    jar(m, w.spot(1.6, ty + 0.6, z - 0.9), 0.4, 1.7, RED, M.black, name="ketchup")
    jar(m, w.spot(1.6, ty + 0.6, z + 0.2), 0.4, 1.2, WHITE, M.chrome, name="salt")
    w.box(z + 0.9, z + 1.5, ty + 0.6, ty + 2.4, 1.0, 2.2, WHITE, "napkins")
    jar(m, w.spot(7.4, ty + 0.6, z + 0.8), 0.6, 1.1, YELLOW, name="mug")
    # a lamp over it
    if r.top - ty > 12:
        m.rod("trim", (x, r.top, z), (x, ty + 11.0, z), 0.1, M.black, "lamp_cord")
        spun(m, "trim", (x, ty + 9.4, z), [(0.0, 1.9), (1.4, 0.7), (1.7, 0.3)], 10, M.flat((60, 112, 104), 0.04), "lamp_shade")
        P.roundel(m, "lights", (x, ty + 9.5, z), 1, -1, 1.5, GLOW, "lamp")


def nook_woodstove(m, r):
    """Cast iron with a kettle on it. The cat comes separately."""
    w = Wall(m, r, -1)
    a, b = r.nook
    d = 10.0
    y = stand(w, a, b, d)
    zc = a + 5.6
    w.box(a + 1.0, a + 10.2, y, y + 0.7, 0.4, d - 0.4, bricks((150, 128, 116)), "hearth")
    splash(w, a + 1.0, a + 10.2, y, min(y + 14.0, r.top - 1.0), bricks((168, 142, 128)))
    x, _, _ = w.spot(5.0, 0, 0)
    for dx in (-2.0, 2.0):
        for dz in (-2.6, 2.6):
            m.rod("trim", (x + dx, y + 0.7, zc + dz), (x + dx * 0.9, y + 2.2, zc + dz * 0.9), 0.35, CAST, "stove_leg")
    m.box("trim", x - 2.8, y + 2.0, zc - 3.4, x + 2.8, y + 8.4, zc + 3.4, CAST, name="wood_stove")
    m.box("trim", x - 3.1, y + 8.3, zc - 3.7, x + 3.1, y + 8.9, zc + 3.7, CAST, name="wood_stove_top")
    m.box("trim", x + 2.75, y + 3.0, zc - 2.6, x + 3.1, y + 7.6, zc + 2.6, M.iron, name="stove_door")

    def fire(F, rgba):
        n = noise(F.P * [1, 0.6, 1], 0.9, 4)
        t = np.clip((F.b / F.h) * 1.1 - 0.15 + 0.5 * (n - 0.5), 0, 1)
        rgba[..., :3] = np.array([72, 24, 12]) * (1 - t)[..., None] + np.array([255, 178, 60]) * t[..., None]
        rgba[(F.b / F.h > 0.72) & (np.abs(np.sin(F.a * 3.0)) > 0.6), :3] = (96, 50, 26)
    m.box("trim", x + 3.05, y + 3.6, zc - 2.0, x + 3.16, y + 7.0, zc + 2.0, fire, name="stove_glass")
    m.box("trim", x + 3.1, y + 5.0, zc + 2.1, x + 3.7, y + 5.4, zc + 3.0, BRASS, name="stove_latch")
    P.tube(m, "trim", (x - 0.8, y + 8.9, zc), (x - 0.8, r.top - 0.1, zc), 0.95, CAST, 10, "flue")
    m.ring("trim", (x - 0.8, r.top - 0.4, zc), 0.95, 1.9, 0.2, 10, M.iron, 1, "flue_collar")
    P.tube(m, "trim", (x + 1.4, y + 8.9, zc + 1.8), (x + 1.4, y + 10.4, zc + 1.8), 1.1, COPPER, 10, "kettle")
    spun(m, "trim", (x + 1.4, y + 10.4, zc + 1.8), [(0.0, 1.1), (0.5, 0.5), (0.8, 0.1)], 10, COPPER, "kettle")
    m.rod("trim", (x + 1.4, y + 9.8, zc + 2.7), (x + 1.4, y + 10.8, zc + 3.6), 0.2, COPPER, "kettle_spout")
    for i in range(9):  # logs beside it
        row = (0, 0, 0, 1, 1, 1, 2, 2, 3)[i]
        k = (0, 1, 2, 0, 1, 2, 0, 1, 0)[i]
        z = a + 11.4 + k * 1.3
        if z < b - 0.4:
            P.tube(m, "trim", (-(r.x(y) - 0.4), y + 0.75 + row * 1.3, z), (-(r.x(y) - 6.6), y + 0.75 + row * 1.3, z), 0.68, M.wood((134, 94, 60)), 7, "log", "hearthlog")


def nook_workbench(m, r):
    """A bench with a vice on it, and every tool where it ought to be."""
    w = Wall(m, r, -1)
    a, b = r.nook
    d = 8.4
    y = stand(w, a, b, d)
    ty = y + 10.0
    w.box(a + 0.4, b - 0.4, ty - 1.4, ty, 0.0, d, M.planks((166, 118, 70), 1.6), "bench_top", split=14)
    for z in (a + 1.2, b - 1.2):
        for dd in (0.9, d - 0.9):
            w.box(z - 0.6, z + 0.6, y, ty - 1.4, dd - 0.6, dd + 0.6, PINE, "bench_leg", share="benchleg")
    w.box(a + 1.2, b - 1.2, y + 2.4, y + 3.0, 0.4, d - 0.6, PINE, "bench_shelf", split=14)
    w.box(a + 2.0, a + 6.0, y + 3.0, y + 5.6, 1.0, d - 1.4, RED, "toolbox")
    w.box(a + 3.4, a + 4.6, y + 5.6, y + 6.2, 3.4, 3.8, M.chrome, "toolbox_handle")
    w.box(b - 5.6, b - 2.0, y + 3.0, y + 5.4, 0.8, d - 1.2, M.planks((178, 138, 88), 1.0, "b"), "crate")
    # pegboard and tools
    y0, y1 = ty + 0.4, min(ty + 9.0, r.top - 1.0)
    peg = M.on(M.flat((206, 176, 130), 0.03), M.dots((112, 86, 58), [((i + 0.5) / 12, (j + 0.5) / 7) for i in range(12) for j in range(7)], 0.13))
    splash(w, a + 0.8, b - 0.8, y0, y1, peg)
    x = -(min(r.x(y0), r.x(y1)) - 0.4)
    m.rod("trim", (x, y1 - 1.2, a + 2.4), (x, y0 + 2.0, a + 2.4), 0.26, OAK, "hammer")
    m.box("trim", x - 0.3, y1 - 1.6, a + 1.4, x + 0.4, y1 - 0.8, a + 3.4, M.steel, name="hammer")
    m.panel("trim", [(x + 0.2, y0 + 2.6, a + 4.6), (x + 0.2, y0 + 4.4, a + 4.6), (x + 0.2, y0 + 5.4, a + 9.4), (x + 0.2, y0 + 5.0, a + 9.4)], M.steel, out=(1, 0, 0), name="saw")
    m.box("trim", x - 0.2, y0 + 2.4, a + 3.4, x + 0.5, y0 + 4.8, a + 4.7, OAK, name="saw_handle")
    for i in range(3):
        m.rod("trim", (x, y1 - 1.0, b - 4.6 + i * 1.3), (x, y1 - 3.6 + i * 0.6, b - 4.6 + i * 1.3), (0.2, 0.3), M.chrome, "spanner")
    # the vice
    z = b - 3.0
    x, _, _ = w.spot(d - 1.6, 0, 0)
    m.box("trim", x - 1.4, ty, z - 1.2, x + 1.2, ty + 0.8, z + 1.2, BLUE, name="vice")
    for dx in (-0.6, 1.0):
        m.box("trim", x + dx - 0.4, ty + 0.8, z - 1.2, x + dx + 0.4, ty + 2.4, z + 1.2, BLUE, name="vice_jaw")
    m.rod("trim", (x + 1.0, ty + 1.2, z), (x + 3.0, ty + 1.2, z), 0.22, M.chrome, "vice_screw")
    m.rod("trim", (x + 2.8, ty + 0.4, z), (x + 2.8, ty + 2.0, z), 0.14, M.chrome, "vice_bar")
    # a half-built birdhouse
    x, _, _ = w.spot(3.4, 0, 0)
    z = a + 4.4
    m.box("trim", x - 1.2, ty, z - 1.2, x + 1.2, ty + 2.4, z + 1.2, {"*": BIRCH, "east": M.on(BIRCH, M.dots((40, 30, 24), [(0.5, 0.45)], 0.45))}, name="birdhouse")


# ---------------------------------------------------------------- counters: in the hole in the right side

def surround(m, r, mat, thick=0.5):
    """The hole's edges, right through the wall."""
    (a, b), y0, y1 = r.hole, r.y0, r.y1
    X, x = lambda y: r.out(y) + 0.22, lambda y: r.x(y) - 0.2
    for z0, z1 in ((a - 0.1, a + thick), (b - thick, b + 0.1)):
        n = 1
        m.panel("trim", [(X(y0), y0, z0), (X(y0), y0, z1), (X(y1), y1, z1), (X(y1), y1, z0)], mat, out=(1, 0, 0), name="hatch_frame")
        zi, q = (z1, 1) if z0 < a else (z0, -1)
        m.panel("trim", [(X(y0), y0, zi), (x(y0), y0, zi), (x(y1), y1, zi), (X(y1), y1, zi)], mat, out=(0, 0, q), name="hatch_frame")
        m.panel("trim", [(x(y0), y0, z0), (x(y0), y0, z1), (x(y1), y1, z1), (x(y1), y1, z0)], mat, out=(-1, 0, 0), name="hatch_frame")
    m.box("trim", min(x(y1), x(y0)), y1 - thick, a - 0.1, X(y1), y1 + 0.1, b + 0.1, mat, name="hatch_frame", split=14)


def ledge(m, r, mat, out=3.0, into=2.6, thick=0.7):
    a, b = r.hole
    m.box("trim", r.x(r.y0) - into, r.y0 - thick, a - 0.3, r.out(r.y0) + out, r.y0, b + 0.3, mat, name="counter", split=14)


def under(m, r, mat, out=3.0, n=3):
    """Brackets that hold the ledge up."""
    a, b = r.hole
    x = r.out(r.y0 - 4.0) + 0.05
    for i in range(n):
        z = a + 1.4 + (b - a - 2.8) * i / (n - 1)
        m.panel("trim", [(x, r.y0 - 0.7, z), (x + out - 0.6, r.y0 - 0.7, z), (x, r.y0 - 3.4, z)], mat, out=(0, 0, 1), back=mat, name="counter_bracket")


def glow(m, r):
    """A lamp along the top, inside."""
    a, b = r.hole
    x = min(r.x(r.y1), r.x(r.y0)) - 1.2
    m.box("lights", x - 0.4, r.y1 - 0.9, a + 1.0, x + 0.4, r.y1 - 0.5, b - 1.0, GLOW, name="counter_lamp", split=14)


def shutter(m, r, bone, mat, back=None, out=0.3, name="hatch", y0=None, y1=None, inset=0.05, thick=True):
    (a, b) = r.hole
    y0, y1 = r.y0 + 0.1 if y0 is None else y0, r.y1 + 0.2 if y1 is None else y1
    n = max(1, math.ceil((b - a) / 14))
    X = lambda y: r.out(y) + out
    for i in range(n):
        p, q = a + inset + (b - a - 2 * inset) * i / n, a + inset + (b - a - 2 * inset) * (i + 1) / n
        m.panel(bone, [(X(y0), y0, p), (X(y0), y0, q), (X(y1), y1, q), (X(y1), y1, p)], mat, out=(1, 0, 0), back=back, name=name)


def counter_hatch(m, r):
    """The side of the van, on a hinge."""
    a, b = r.hole
    surround(m, r, M.alu)
    ledge(m, r, {"*": M.alu, "up": POLISH})
    under(m, r, M.alu)
    glow(m, r)
    shutter(m, r, "leaf_paint", M.paint, WHITE)
    X = lambda y: r.out(y) + 0.36
    for z in (a + 0.35, b - 0.35):
        m.panel("leaf_trim", [(X(r.y0), r.y0 + 0.1, z - 0.3), (X(r.y0), r.y0 + 0.1, z + 0.3), (X(r.y1), r.y1 + 0.2, z + 0.3), (X(r.y1), r.y1 + 0.2, z - 0.3)], M.alu, out=(1, 0, 0), name="hatch_edge")
    m.rod("leaf_trim", (X(r.y0), r.y0 + 0.3, a), (X(r.y0), r.y0 + 0.3, b), (0.3, 0.2), M.alu, "hatch_edge")
    m.box("leaf_trim", X(r.y0) - 0.1, r.y0 + 0.9, (a + b) / 2 - 1.2, X(r.y0) + 0.4, r.y0 + 1.5, (a + b) / 2 + 1.2, M.black, name="hatch_handle")


def striped(r, n, first):
    """Which part of a striped cloth is whose: the painted stripes, or the white ones."""
    a, b = r.hole
    w = (b - a) / n
    return lambda F: (np.floor((F.z - a) / w).astype(int) % 2 == 0) == first


def counter_awning(m, r):
    """Under a striped awning, scalloped along the edge, as a shop has."""
    a, b = r.hole
    surround(m, r, WHITE)
    ledge(m, r, {"*": WHITE, "up": M.flat((236, 233, 224), 0.03)})
    under(m, r, WHITE)
    glow(m, r)
    n = max(5, round((b - a) / 2.2) | 1)
    w = (b - a) / n
    cloth = M.flat((226, 226, 228), 0.05, edged=False)
    # shut, it hangs down over the counter; out, it's hinged up from the top of that
    for bone, first, mat in (("leaf_paint", True, cloth), ("leaf_trim", False, M.flat((240, 238, 230), 0.04, edged=False))):
        X = lambda y: r.out(y) + 0.42
        y0, y1 = r.y0 + 1.7, r.y1 + 0.3
        m.panel(bone, [(X(y0), y0, a - 0.2), (X(y0), y0, b + 0.2), (X(y1), y1, b + 0.2), (X(y1), y1, a - 0.2)], mat, cut=striped(r, n, first), out=(1, 0, 0), name="awning_cloth", along=(0, 0, 1))

        def scallops(F, first=first):
            t = ((F.z - a) % w - w / 2) / (w / 2)
            return striped(r, n, first)(F) & (F.y > r.y0 + 0.2 + 1.0 * t ** 2)
        m.panel(bone, [(X(y0), y0 + 0.05, a), (X(y0), y0 + 0.05, b), (X(y0), r.y0 + 0.2, b), (X(y0), r.y0 + 0.2, a)], mat, cut=scallops, out=(1, 0, 0), name="awning_valance", along=(0, 0, 1), grow=0.0)
    m.rod("leaf_trim", (r.out(r.y0) + 0.3, r.y0 + 1.7, a - 0.2), (r.out(r.y0) + 0.3, r.y0 + 1.7, b + 0.2), 0.2, M.alu, "awning_bar")
    for z in (a, b):
        m.rod("leaf_trim", (r.out(r.y0) + 0.25, r.y0 + 1.7, z), (r.out(r.y1) + 0.25, r.y1 + 0.2, z), 0.18, M.alu, "awning_arm")


def counter_wood(m, r):
    """A slab of oak to lean on, and a shutter that rolls up out of the way."""
    a, b = r.hole
    surround(m, r, WALNUT, 0.7)
    ledge(m, r, OAK, 3.8, 2.6, 1.0)
    x = r.out(r.y0 - 4.0) + 0.05
    for i in range(4):
        z = a + 1.2 + (b - a - 2.4) * i / 3
        m.rod("trim", (x, r.y0 - 4.2, z), (x + 3.0, r.y0 - 1.0, z), (0.36, 0.36), WALNUT, "counter_bracket")
        m.box("trim", x, r.y0 - 4.6, z - 0.4, x + 0.5, r.y0 - 1.0, z + 0.4, WALNUT, name="counter_bracket")
    glow(m, r)
    X = r.out(r.y1)
    m.box("body", X - 0.1, r.y1 - 0.4, a - 0.4, X + 1.7, r.y1 + 1.6, b + 0.4, M.paint_edged, name="shutter_box", split=14)
    shutter(m, r, "leaf_paint", lambda F, rgba: rgba.__setitem__((..., slice(0, 3)), (228 * (0.72 + 0.32 * np.abs(np.sin(F.y * math.pi / 0.9))))[..., None]), None, 0.3, "shutter", inset=0.5)
    m.rod("leaf_trim", (r.out(r.y0) + 0.4, r.y0 + 0.4, a + 0.6), (r.out(r.y0) + 0.4, r.y0 + 0.4, b - 0.6), (0.36, 0.24), M.alu, "shutter_edge")


def counter_glass(m, r):
    """What there is to eat, lit up behind glass, so nobody can walk past it."""
    a, b = r.hole
    surround(m, r, M.chrome)
    ledge(m, r, {"*": M.chrome, "up": M.flat((236, 233, 224), 0.03)}, 3.4, 4.4)
    under(m, r, M.chrome, 3.4)
    glow(m, r)
    # the case: a slanted front, glass ends, and a shelf
    X, y, h = r.out(r.y0) + 2.9, r.y0, min(4.4, (r.y1 - r.y0) * 0.42)
    x0 = r.x(r.y0) - 1.6
    p, q = a + 0.9, b - 0.9
    m.panel("trim", [(X, y + 0.4, p), (X, y + 0.4, q), (X - 1.5, y + h, q), (X - 1.5, y + h, p)], GLASS, out=(1, 0.3, 0), name="case_glass")
    m.panel("trim", [(X - 1.5, y + h, p), (X - 1.5, y + h, q), (x0, y + h, q), (x0, y + h, p)], GLASS, out=(0, 1, 0), name="case_glass")
    for z, s in ((p, -1), (q, 1)):
        m.panel("trim", [(X, y + 0.4, z), (X - 1.5, y + h, z), (x0, y + h, z), (x0, y + 0.4, z)], GLASS, out=(0, 0, s), name="case_glass")
        m.rod("trim", (X, y + 0.3, z), (X - 1.5, y + h, z), 0.16, M.chrome, "case_edge")
        m.rod("trim", (x0, y, z), (x0, y + h, z), 0.16, M.chrome, "case_edge")
    m.rod("trim", (X, y + 0.25, p), (X, y + 0.25, q), 0.25, M.chrome, "case_edge")
    m.rod("trim", (X - 1.5, y + h, p), (X - 1.5, y + h, q), 0.16, M.chrome, "case_edge")
    m.box("lights", X - 1.9, y + h - 0.35, p + 0.4, X - 1.6, y + h - 0.1, q - 0.4, GLOW, name="case_lamp", split=14)
    # and a hatch with a window in it, that comes down over the lot
    shutter(m, r, "leaf_paint", M.paint, WHITE, y0=y + h + 0.4)
    shutter(m, r, "leaf_trim", M.glass((90, 110, 122), 150), None, 0.36, "hatch_window", y0=y + h + 1.4, y1=r.y1 - 1.0, inset=1.4)
    m.rod("leaf_trim", (r.out(y + h) + 0.4, y + h + 0.5, a), (r.out(y + h) + 0.4, y + h + 0.5, b), (0.3, 0.2), M.chrome, "hatch_edge")


# ---------------------------------------------------------------- menu boards: on the side behind the counter. The game writes on them.

def board(m, r, frame, face, thick=0.7, edge=0.7, out=0.0):
    a, b, y0, y1 = r.board
    x = r.out(y0) + 0.05 + out
    m.box("trim", x, y0, a, x + thick, y1, b, {"*": frame, "east": face}, name="menu_board")
    for (p, q, lo, hi) in ((a - 0.1, a + edge, y0 - 0.1, y1 + 0.1), (b - edge, b + 0.1, y0 - 0.1, y1 + 0.1), (a, b, y0 - 0.1, y0 + edge), (a, b, y1 - edge, y1 + 0.1)):
        m.box("trim", x - 0.02, lo, p, x + thick + 0.3, hi, q, frame, name="menu_frame")
    return x + thick, a, b, y0, y1


def chalky(F, rgba):
    """Slate that's been wiped down with a sleeve."""
    n = noise(F.P * [1, 0.5, 1], 2.5, 6)
    rgba[..., :3] = np.array([38, 46, 44]) * (0.9 + 0.55 * np.clip(n - 0.35, 0, 1))[..., None]


def menu_chalk(m, r):
    """A blackboard in a pine frame, with the chalk on its ledge."""
    x, a, b, y0, y1 = board(m, r, PINE, chalky)
    m.box("trim", x, y0 - 0.4, a + 0.6, x + 1.0, y0, b - 0.6, PINE, name="chalk_ledge")
    for i, c in enumerate(((244, 243, 236), (242, 170, 180), (246, 226, 130))):
        m.box("trim", x + 0.45, y0, a + 1.4 + i * 1.3, x + 0.7, y0 + 0.24, a + 2.3 + i * 1.3, M.flat(c, 0.02), name="chalk", share="chalk%d" % i)


def menu_lit(m, r):
    """Black letters on a white light: open late."""
    face = M.flat((250, 246, 232), 0.0, edged=False)
    x, a, b, y0, y1 = board(m, r, M.alu, face, 1.2, 0.5)
    m.panel("lights", [(x + 0.03, y0 + 0.4, a + 0.4), (x + 0.03, y0 + 0.4, b - 0.4), (x + 0.03, y1 - 0.4, b - 0.4), (x + 0.03, y1 - 0.4, a + 0.4)], face, out=(1, 0, 0), name="menu_light")
    for z in (a + 1.0, b - 1.0):
        m.box("lights", x - 0.4, y1 + 0.1, z - 0.5, x + 0.3, y1 + 0.7, z + 0.5, GLOW, name="menu_lamp", share="menulamp")


def menu_neon(m, r):
    """Pink and blue tubes, bent round a black board. It buzzes."""
    x, a, b, y0, y1 = board(m, r, BLACKED, M.flat((18, 18, 24), 0.03, edged=False), 0.8, 0.3)
    for d, c in ((0.75, (255, 92, 170)), (1.25, (92, 214, 255))):
        tube = M.flat(c, 0.0, edged=False)
        pts = [(a + d, y0 + d), (b - d, y0 + d), (b - d, y1 - d), (a + d, y1 - d)]
        for (z0, ya), (z1, yb) in zip(pts, pts[1:] + pts[:1]):
            m.rod("lights", (x + 0.3, ya, z0), (x + 0.3, yb, z1), 0.13, tube, "neon")


# ---------------------------------------------------------------- awnings: on the left, made as they are when they're out

REACH = 26.0


def awning_y(r):
    """How high up the side its case is."""
    return (r.box - 3.0) if r.box else r.size.eave - 0.6


def cloth_out(m, r, stripe, plain, wide=4.0, drop=4.4, scallop=True):
    """The cloth: from its case out to a bar, dropping as it goes. The stripes that take its color are on leaf_paint."""
    a, b = r.awning
    y = awning_y(r)
    x0, x1 = -(r.out(y) + 0.9), -(r.out(y) + REACH)
    n = 1 if wide > b - a else max(3, round((b - a) / wide) | 1)
    w = (b - a) / n
    on = lambda first: lambda F: (np.floor((F.z - a) / w).astype(int) % 2 == 0) == first
    k = max(1, math.ceil((b - a) / 14))
    for bone, first, mat in (("leaf_paint", True, stripe), ("leaf_trim", False, plain))[:min(n, 2)]:
        for i in range(k):
            p, q = a + (b - a) * i / k, a + (b - a) * (i + 1) / k
            for (xa, ya), (xb, yb) in zip([(x0, y), ((x0 + x1) / 2, y - drop * 0.42)], [((x0 + x1) / 2, y - drop * 0.42), (x1, y - drop)]):
                m.panel(bone, [(xa, ya, p), (xb, yb, p), (xb, yb, q), (xa, ya, q)], mat, cut=on(first), out=(0, 1, 0), along=(0, 0, 1), name="awning_cloth")

            def hem(F, first=first):
                t = ((F.z - a) % w - w / 2) / (w / 2)
                return on(first)(F) & (F.y > y - drop - 2.6 + (1.4 * t ** 2 if scallop else 0.0))
            m.panel(bone, [(x1, y - drop, p), (x1, y - drop, q), (x1, y - drop - 2.6, q), (x1, y - drop - 2.6, p)], mat, cut=hem, out=(-1, 0, 0), along=(0, 0, 1), name="awning_valance", grow=0.0)
    return x0, x1, y, y - drop


def arms(m, r, x0, x1, y, y1, mat=M.alu):
    """What holds it out: an arm along each end, propped from low on the side. (Folded, they lie flat against that.)"""
    a, b = r.awning
    for z in (a + 0.4, b - 0.4):
        m.rod("leaf_trim", (x0, y - 0.5, z), (x1, y1 - 0.4, z), 0.3, mat, "awning_arm")
        m.rod("leaf_trim", (-(r.out(y - 14) + 0.5), max(y - 15.0, r.floor + 4), z), (x0 + (x1 - x0) * 0.62, y - (y - y1) * 0.62 - 0.5, z), 0.28, mat, "awning_prop")
    m.rod("leaf_trim", (x1, y1 - 0.2, a), (x1, y1 - 0.2, b), 0.36, mat, "awning_bar")


def case(m, r, mat):
    a, b = r.awning
    y = awning_y(r)
    x = r.out(y)
    m.box("trim", -x - 1.7, y - 1.0, a - 0.4, -x + 0.2, y + 0.9, b + 0.4, mat, name="awning_case", split=15)
    for z in (a - 0.6, b + 0.2):
        m.box("trim", -x - 1.9, y - 1.2, z, -x + 0.3, y + 1.1, z + 0.4, M.black, name="awning_cap")


def folding_chair(m, x, z, c):
    """A canvas one, facing out."""
    weave = M.cloth(c, tuple(int(v * 0.8) for v in c), 0.5)
    m.box("tip_trim", x - 3.2, 6.6, z - 3.0, x + 3.2, 7.3, z + 3.0, weave, name="chair_seat")
    m.box("tip_trim", x + 3.0, 7.0, z - 3.0, x + 3.6, 15.6, z + 3.0, weave, rot=(0, 0, -10), pivot=(x + 3.2, 7.0, z), name="chair_back")
    for q in (-1, 1):
        zz = z + q * 3.3
        m.rod("tip_trim", (x - 3.2, 0.2, zz), (x + 3.4, 8.2, zz), 0.28, M.alu, "chair_leg")
        m.rod("tip_trim", (x + 3.0, 0.2, zz), (x - 3.0, 10.8, zz), 0.28, M.alu, "chair_leg")
        m.rod("tip_trim", (x + 3.2, 7.4, zz), (x + 4.7, 15.6, zz), 0.28, M.alu, "chair_post")
        m.box("tip_trim", x - 3.4, 10.6, zz - 0.5, x + 3.6, 11.2, zz + 0.5, M.black, name="chair_arm")


def deck_chair(m, x, z, c):
    """Wood, with a slung seat, leaning right back."""
    weave = M.on(M.cloth(c, (240, 236, 224), 1.5))
    for q in (-1, 1):
        zz = z + q * 3.2
        m.rod("tip_trim", (x - 5.0, 0.4, zz), (x + 5.0, 14.6, zz), (0.4, 0.3), PINE, "chair_frame")
        m.rod("tip_trim", (x + 4.6, 0.4, zz), (x - 4.4, 7.4, zz), (0.4, 0.3), PINE, "chair_frame")
    m.panel("tip_trim", [(x - 4.0, 7.2, z - 2.9), (x - 4.0, 7.2, z + 2.9), (x + 1.4, 6.0, z + 2.9), (x + 1.4, 6.0, z - 2.9)], weave, out=(0, 1, 0), back=weave, name="chair_seat")
    m.panel("tip_trim", [(x + 1.4, 6.0, z - 2.9), (x + 1.4, 6.0, z + 2.9), (x + 4.9, 14.4, z + 2.9), (x + 4.9, 14.4, z - 2.9)], weave, out=(-1, 0.4, 0), back=weave, name="chair_seat")
    for xx, yy in ((x - 4.4, 7.4), (x + 5.0, 14.6)):
        m.rod("tip_trim", (xx, yy, z - 3.4), (xx, yy, z + 3.4), 0.36, PINE, "chair_bar")


def lantern(m, x, y, z, c=(40, 110, 70)):
    P.tube(m, "tip_trim", (x, y, z), (x, y + 0.7, z), 1.1, M.flat(c, 0.03), 8, "lantern_base")
    P.tube(m, "tip_trim", (x, y + 0.7, z), (x, y + 2.5, z), 0.85, M.flat((255, 224, 150), 0.02, edged=False), 8, "lantern_glass")
    P.tube(m, "tip_trim", (x, y + 2.5, z), (x, y + 3.2, z), 1.1, M.flat(c, 0.03), 8, "lantern_top")


def chairs(r):
    """Where the two chairs are: x and z of each."""
    a, b = r.awning
    x = -(r.out(0) + 14.0)
    m = (a + b) / 2
    e = min(9.0, (b - a) / 2 - 3.6)
    return [(x, m - e), (x, m + e)]


def awning_canvas(m, r):
    """Stripes, two folding chairs, and a lantern on the table between them."""
    case(m, r, WHITE)
    cloth = M.flat((222, 222, 224), 0.05, edged=False)
    arms(m, r, *cloth_out(m, r, cloth, M.flat((238, 234, 222), 0.04, edged=False)))
    at = chairs(r)
    for (x, z), c in zip(at, ((58, 98, 150), (186, 74, 52))):
        folding_chair(m, x, z, c)
    x, z = at[0][0] + 1.0, (at[0][1] + at[1][1]) / 2
    h = 2.6
    m.box("tip_trim", x - h, 8.0, z - h, x + h, 8.6, z + h, M.planks((178, 134, 84), 1.4), name="table_top")
    for q in (-1, 1):
        m.rod("tip_trim", (x - h + 0.5, 0.2, z + q * (h - 0.6)), (x + h - 0.5, 8.0, z + q * (h - 0.6)), 0.26, M.alu, "table_leg")
        m.rod("tip_trim", (x + h - 0.5, 0.2, z + q * (h - 0.6)), (x - h + 0.5, 8.0, z + q * (h - 0.6)), 0.26, M.alu, "table_leg")
    lantern(m, x, 8.6, z)
    jar(m, (x - 1.7, 8.6, z + 1.6), 0.55, 1.1, WHITE, bone="tip_trim", name="mug")


def awning_lights(m, r):
    """Plain cloth with lights strung along it, two deck chairs, and something cold in a tub."""
    case(m, r, WALNUT)
    x0, x1, y, y1 = cloth_out(m, r, M.flat((236, 234, 228), 0.04, edged=False), None, 99.0, scallop=False)
    arms(m, r, x0, x1, y, y1, OAK)
    a, b = r.awning
    colors = ((255, 214, 120), (255, 130, 96), (130, 224, 160), (120, 196, 255))
    for row, x in enumerate((x1 - 0.5, (x0 + x1) / 2)):
        top = y1 - 0.3 if row == 0 else (y + y1) / 2 - 0.1
        n = max(2, round((b - a) / 9))
        for i in range(n):
            p, q = a + 0.4 + (b - a - 0.8) * i / n, a + 0.4 + (b - a - 0.8) * (i + 1) / n
            mid = (p + q) / 2
            for (za, ya), (zb, yb) in (((p, top), (mid, top - 1.4)), ((mid, top - 1.4), (q, top))):
                m.rod("leaf_trim", (x, ya, za), (x, yb, zb), 0.09, M.black, "light_string")
            for j, t in enumerate((0.0, 0.25, 0.5, 0.75)):
                yy = top - 1.4 * (1 - abs(t - 0.5) * 2)
                m.box("leaf_lights", x - 0.4, yy - 1.0, p + (q - p) * t - 0.4, x + 0.4, yy - 0.2, p + (q - p) * t + 0.4, M.flat(colors[(i * 4 + j + row) % 4], 0.0, edged=False), name="bulb", share="bulb%d" % ((i * 4 + j + row) % 4))
    at = chairs(r)
    for (x, z), c in zip(at, ((206, 92, 60), (70, 142, 140))):
        deck_chair(m, x, z, c)
    x, z = at[0][0], (at[0][1] + at[1][1]) / 2
    spun(m, "tip_trim", (x, 0.0, z), [(0.0, 2.2), (4.2, 2.8)], 12, STEEL, "ice_tub")
    P.roundel(m, "tip_trim", (x, 3.6, z), 1, 1, 2.6, M.on(M.flat((214, 232, 240), 0.2, edged=False)), "ice")
    for i, c in enumerate(((60, 120, 70), (150, 74, 40), (60, 120, 70))):
        t = i * 2.1 + 0.4
        P.tube(m, "tip_trim", (x + 1.3 * math.cos(t), 3.2, z + 1.3 * math.sin(t)), (x + 1.3 * math.cos(t), 5.0, z + 1.3 * math.sin(t)), 0.45, M.flat(c, 0.05), 6, "bottle", "icebottle%d" % (i % 2))
        P.tube(m, "tip_trim", (x + 1.3 * math.cos(t), 5.0, z + 1.3 * math.sin(t)), (x + 1.3 * math.cos(t), 5.8, z + 1.3 * math.sin(t)), 0.2, M.flat(c, 0.05), 6, "bottle", "iceneck%d" % (i % 2))


def thatch(F, rgba):
    k = noise(np.stack([F.z * 4.0, (F.x + F.y) * 0.5, F.z * 0], -1), 1.0, 12)
    rgba[..., :3] = np.array([206, 170, 98]) * (0.66 + 0.5 * k)[..., None]


def awning_tiki(m, r):
    """Palm thatch on bamboo, a torch at each corner, and stools to sit on till the sun's gone."""
    bamboo = M.on(M.wood((198, 168, 96)), M.slats((206, 178, 108), (150, 118, 62), 3.0, 2.7, vertical=True))
    case(m, r, bamboo)
    y = awning_y(r)
    x0, x1, y1 = -(r.out(y) + 0.9), -(r.out(y) + REACH), y - 5.6
    a, b = r.awning
    k = max(1, math.ceil((b - a) / 14))
    rows = 4
    for i in range(k):
        p, q = a + (b - a) * i / k, a + (b - a) * (i + 1) / k
        for j in range(rows):  # each row of leaves hangs over the one below
            t0, t1 = j / rows, (j + 1.25) / rows
            xa, xb = x0 + (x1 - x0) * t0, x0 + (x1 - x0) * t1
            ya, yb = y + 0.35 - (y - y1) * t0, y - (y - y1) * t1 - 0.25
            m.panel("leaf_trim", [(xa, ya, p), (xb, yb, p), (xb, yb, q), (xa, ya, q)], thatch, out=(0, 1, 0), back=thatch, name="thatch", along=(0, 0, 1),
                    cut=lambda F, xb=xb, s=j: np.abs(F.x - xb) > 1.3 * grain(np.stack([F.P[..., 0] * 0, F.P[..., 1] * 0, F.P[..., 2]], -1), 3 + s, 0.5))
    arms(m, r, x0, x1, y - 0.4, y1 - 0.4, bamboo)
    for z in (a + 1.0, b - 1.0):  # torches, stuck in the ground
        x = x1 - 1.0
        m.rod("tip_trim", (x, 0.0, z), (x, 17.0, z), 0.42, bamboo, "torch", square=False)
        spun(m, "tip_trim", (x, 16.6, z), [(0.0, 0.7), (2.6, 1.3)], 8, thatch, "torch_head")
        spun(m, "tip_trim", (x, 19.0, z), [(0.0, 0.9), (1.0, 1.1), (3.4, 0.05)], 6, FLAME, "torch_flame")
    at = chairs(r)
    for (x, z), c in zip(at, ((206, 92, 60), (70, 142, 140))):
        spun(m, "tip_trim", (x, 0.0, z), [(0.0, 2.8), (2.4, 2.0), (4.8, 2.6)], 10, bamboo, "stool")
        P.tube(m, "tip_trim", (x, 4.8, z), (x, 6.2, z), 2.9, M.cloth(c, tuple(int(v * 0.8) for v in c), 0.5), 12, "stool_cushion")
    x, z = at[0][0], (at[0][1] + at[1][1]) / 2
    spun(m, "tip_trim", (x, 0.0, z), [(0.0, 1.6), (7.0, 1.3)], 8, M.wood((122, 84, 50)), "table")
    P.tube(m, "tip_trim", (x, 7.0, z), (x, 7.8, z), 2.8, M.wood((168, 120, 72)), 12, "table_top")
    P.tube(m, "tip_trim", (x - 0.9, 7.8, z - 0.8), (x - 0.9, 9.6, z - 0.8), 0.95, M.flat((112, 74, 46), 0.2), 8, "coconut")  # with a straw in it
    m.rod("tip_trim", (x - 0.9, 9.4, z - 0.8), (x - 0.4, 11.0, z - 0.5), 0.12, RED, "straw")


# ---------------------------------------------------------------- boxes: the back of a truck or a van, tall enough to stand up in

def shell_box(m, r, windows, lining, floor_mat, corner, band=None):
    """Straight sides over the body's own, a roof, and two doors at the back. `windows` is {side: [(z0, z1, y0, y1)]}."""
    s, R, L = r.size, D.ROOMS[r.id + "x"], r.len
    cab_back(m, r)
    lower(m, r)
    X, T, y0, e = s.W + D.BOX_OUT, R.box, s.belt - 1.4, 1.3
    z0, z1 = 1.0, L - 0.15
    n = max(1, math.ceil((z1 - z0) / 13))
    for q in (-1, 1):
        holes = windows.get(q, [])

        def cut(F, holes=holes):
            ok = np.ones(F.x.shape, bool)
            for a, b, lo, hi in holes:
                ok &= ~((F.z > a) & (F.z < b) & (F.y > lo) & (F.y < hi))
            return ok
        for i in range(n):
            a, b = z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n
            m.panel("body", [(q * X, y0, a), (q * X, y0, b), (q * X, T - e, b), (q * X, T - e, a)], M.paint, cut=cut, out=(q, 0, 0), name="box_side")
            m.panel("trim", [(q * (X - 0.6), max(y0, R.floor), a), (q * (X - 0.6), max(y0, R.floor), b), (q * (X - 0.6), T - 0.6, b), (q * (X - 0.6), T - 0.6, a)], lining, cut=cut, out=(-q, 0, 0), name="box_lining")
            # (and inside the body, below its own sides: that gets narrower towards the back)
            c = min(b, L - 1.8)
            if R.floor >= y0:
                continue
            m.panel("trim", [(q * (s.W - 1.9), R.floor, a), (q * (s.W - 1.9), R.floor, c), (q * (s.W - 1.9), y0, c), (q * (s.W - 1.9), y0, a)], lining, out=(-q, 0, 0), name="box_lining")
            m.panel("trim", [(q * (s.W - 1.9), y0, a), (q * (s.W - 1.9), y0, c), (q * (X - 0.6), y0, c), (q * (X - 0.6), y0, a)], lining, out=(0, 1, 0), name="box_lining")
            m.panel("body", [(q * X, T - e, a), (q * X, T - e, b), (q * (X - e), T, b), (q * (X - e), T, a)], M.paint, out=(q, 1, 0), name="box_roof")
        for a, b, lo, hi in holes:
            m.panel("trim", [(q * (X - 0.25), lo, a), (q * (X - 0.25), lo, b), (q * (X - 0.25), hi, b), (q * (X - 0.25), hi, a)], M.glass((92, 116, 132), 120), out=(q, 0, 0), name="box_window")
            pts = [(q * (X - 0.05), lo, a), (q * (X - 0.05), lo, b), (q * (X - 0.05), hi, b), (q * (X - 0.05), hi, a)]
            for p, t in zip(pts, pts[1:] + pts[:1]):
                m.rod("trim", p, t, 0.32, M.black, "window_frame")
        m.box("trim", *sorted((q * (X - 0.4), q * (X + 0.14)))[:1], y0 - 0.45, z0, sorted((q * (X - 0.4), q * (X + 0.14)))[1], y0 + 0.2, z1, corner, name="box_rail", split=14)
        for z in (z0, z1):
            m.box("trim", *sorted((q * (X - 0.5), q * (X + 0.12)))[:1], y0, z - 0.3, sorted((q * (X - 0.5), q * (X + 0.12)))[1], T - e, z + 0.3, corner, name="box_corner", split=16)
        m.rod("trim", (q * (X - e * 0.5), T - e * 0.42, z0), (q * (X - e * 0.5), T - e * 0.42, z1), 0.2, corner, "box_edge")
        for z, lens in ((z0 + 1.4, M.amber_plain), (z1 - 1.4, M.glow_red)):
            m.box("lights", *sorted((q * (X - 0.1), q * (X + 0.3)))[:1], T - e - 1.4, z - 0.6, sorted((q * (X - 0.1), q * (X + 0.3)))[1], T - e - 0.8, z + 0.6, lens, name="marker_lamp")
    for i in range(n):
        a, b = z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n
        for q in (-1, 1):
            m.panel("body", [(0, T, a), (q * (X - e), T, a), (q * (X - e), T, b), (0, T, b)], M.paint, out=(0, 1, 0), name="box_roof")
        m.panel("trim", [(-X + 0.6, T - 0.6, a), (X - 0.6, T - 0.6, a), (X - 0.6, T - 0.6, b), (-X + 0.6, T - 0.6, b)], WHITE, out=(0, -1, 0), name="box_ceiling")
    ends = lambda z: [(-X, y0, z), (X, y0, z), (X, T - e, z), (X - e, T, z), (-X + e, T, z), (-X, T - e, z)]
    m.panel("body", ends(z0), M.paint, out=(0, 0, -1), name="box_front")
    for x, lo, hi in ((s.W - 1.9, R.floor, y0), (X - 0.6, max(y0, R.floor), T - 0.6)):
        if hi <= lo:
            continue
        m.panel("trim", [(-x, lo, z0 + 0.4), (x, lo, z0 + 0.4), (x, hi, z0 + 0.4), (-x, hi, z0 + 0.4)], lining, out=(0, 0, 1), name="box_lining")
    m.box("trim", -s.W + 1.5, R.floor - 0.5, z0, s.W - 1.5, R.floor, L - 0.6, floor_mat, name="load_floor", split=15)
    living_floor(m, r, floor_mat, lining, back=False)
    # round the doors, and the doors
    w, lo, hi = X - 1.5, r.deck + 0.2, T - 2.6
    for q in (-1, 1):
        m.panel("body", [(q * w, y0, z1), (q * X, y0, z1), (q * X, T - e, z1), (q * (X - e), T, z1), (q * w, T, z1)], M.paint, out=(0, 0, 1), back=lining, name="box_back")
        m.panel("leaf_paint", [(0, lo, z1 + 0.05), (q * w, lo, z1 + 0.05), (q * w, hi, z1 + 0.05), (0, hi, z1 + 0.05)], M.paint, out=(0, 0, 1), back=WHITE, name="rear_door")
        m.panel("leaf_trim", [(0, lo, z1 - 0.06), (q * w, lo, z1 - 0.06), (q * w, hi, z1 - 0.06), (0, hi, z1 - 0.06)], lining, out=(0, 0, -1), name="box_lining")
        m.panel("trim", [(q * w, y0, z1 - 0.06), (q * (X - 0.6), y0, z1 - 0.06), (q * (X - 0.6), T - 0.6, z1 - 0.06), (q * w, T - 0.6, z1 - 0.06)], lining, out=(0, 0, -1), name="box_lining")
        for y in (lo + 1.6, hi - 1.8):
            m.box("trim", q * w - 0.5, y - 0.5, z1 - 0.1, q * w + 0.5, y + 0.5, z1 + 0.4, corner, name="hinge", share="boxhinge")
    m.panel("body", [(-w, hi, z1), (w, hi, z1), (w, T, z1), (-w, T, z1)], M.paint, out=(0, 0, 1), back=lining, name="box_back")
    m.box("trim", -w, lo - 0.3, z1 - 0.5, w, lo, z1 + 0.2, corner, name="box_sill", split=15)
    m.box("leaf_trim", -1.0, (lo + hi) / 2 - 3.0, z1, -0.5, (lo + hi) / 2 + 1.0, z1 + 0.6, corner, name="handle")
    m.box("leaf_trim", 0.5, (lo + hi) / 2 - 3.0, z1, 1.0, (lo + hi) / 2 + 1.0, z1 + 0.6, corner, name="handle")
    m.eyes += [np.array((x, R.floor + h, z), float) for x in (-4.0, 4.0) for h in (6.0, 16.0) for z in (5.0, L / 2, L - 5.0)]
    return R, X, T, z0, z1, w, lo, hi


def rear_camper(m, r):
    """Windows, a skylight and birch inside: all it wants is somewhere to go."""
    R = D.ROOMS[r.id + "x"]
    (h0, h1), (k0, k1) = R.hole, R.kitchen
    y0, y1 = R.y0 + 3.4, min(R.y1 - 1.2, R.y0 + 10.4)
    pane = lambda a, b, y0, y1: (a, b, y0, y1)
    both = [] if not R.loft else [(R.bed[0] + 2.0, R.bed[1] - 2.0, R.bed[2] + 1.6, R.bed[2] + 4.8)]
    if not R.loft:
        b0, b1, by = R.bed
        both = [(b0 + 2.6, b1 - 2.4, by + 4.0, min(by + 10.4, R.top - 3.0))]
    m_ = (k0 + k1) / 2
    half = min(5.4, (k1 - k0) / 2 - 1.6)
    c, hw = (h0 + h1) / 2, min(5.4, (h1 - h0) / 2 - 1.4)
    R, X, T, z0, z1, w, lo, hi = shell_box(m, r, {-1: [pane(m_ - half, m_ + half, y0, y1)] + both, 1: [pane(c - hw, c + hw, y0, y1)] + both}, M.planks((218, 190, 150), 3.0, "b"), M.planks((176, 134, 88), 2.4), M.alu)
    for q in (-1, 1):  # two stripes, that run up at the back
        for y, h, c_ in ((T - 3.6, 0.9, CREAM), (T - 4.9, 0.4, CREAM)):
            m.panel("trim", [(q * (X + 0.04), y, z0 + 0.4), (q * (X + 0.04), y + h, z0 + 0.4), (q * (X + 0.04), y + h, z1 - 0.4), (q * (X + 0.04), y, z1 - 0.4)], c_, out=(q, 0, 0), name="stripe")
        # the doors' windows, with a blind half down
        a, b = sorted((q * 1.6, q * (w - 1.8)))
        ya, yb = lo + (hi - lo) * 0.45, hi - 1.6
        m.panel("leaf_trim", [(a, ya, z1 + 0.14), (b, ya, z1 + 0.14), (b, yb, z1 + 0.14), (a, yb, z1 + 0.14)], M.glass((92, 116, 132), 160), out=(0, 0, 1), name="rear_door_window")
        for p, t in (((a, ya), (b, ya)), ((b, ya), (b, yb)), ((b, yb), (a, yb)), ((a, yb), (a, ya))):
            m.rod("leaf_trim", (*p, z1 + 0.16), (*t, z1 + 0.16), 0.28, M.black, "window_frame")
    # a ladder up the left-hand door
    for x in (-w + 1.6, -w + 4.8):
        m.rod("leaf_trim", (x, lo + 0.6, z1 + 1.0), (x, hi - 0.4, z1 + 1.0), 0.22, M.chrome, "ladder", square=False)
    for i in range(5):
        y = lo + 1.4 + i * (hi - lo - 2.6) / 4
        m.rod("leaf_trim", (-w + 1.6, y, z1 + 1.0), (-w + 4.8, y, z1 + 1.0), 0.2, M.chrome, "ladder", square=False)
    # a skylight, a solar panel, and a mushroom vent
    zc = R.len * 0.30
    m.box("trim", -3.0, T, zc - 3.0, 3.0, T + 0.6, zc + 3.0, WHITE, name="skylight")
    m.box("trim", -2.6, T + 0.5, zc - 2.6, 2.6, T + 1.3, zc + 2.6, M.glass((130, 150, 160), 190), name="skylight")
    p0, p1 = R.len * 0.52, R.len - 3.0
    cell = M.on(M.flat((32, 42, 78), 0.06), solar)
    m.box("trim", -X * 0.62, T + 0.5, p0, X * 0.62, T + 0.9, p1, {"*": M.alu, "up": cell}, name="solar_panel", split=16)
    for x in (-X * 0.5, X * 0.5):
        m.box("trim", x - 0.3, T - 0.1, p0 + 0.5, x + 0.3, T + 0.5, p1 - 0.5, M.alu, name="solar_rail", split=16)


def solar(F, rgba):
    line = (F.a % 1.75 < 0.13) | (F.b % 1.75 < 0.13)
    rgba[line, :3] = (112, 124, 156)


def rear_foodbox(m, r):
    """Ribbed, riveted and hosed down every night: a kitchen on wheels, as soon as there's a kitchen in it."""
    R0 = D.ROOMS[r.id + "x"]
    R, X, T, z0, z1, w, lo, hi = shell_box(m, r, {}, M.flat((222, 224, 224), 0.03, edged=False), M.tread_plate((132, 136, 142)), POLISH)
    s = r.size
    (h0, h1) = R.hole
    for q in (-1, 1):
        n = max(3, round((z1 - z0) / 5.0))
        for i in range(1, n):  # ribs, with rivets down them
            z = z0 + (z1 - z0) * i / n
            m.box("body", *sorted((q * (X - 0.05), q * (X + 0.22)))[:1], s.belt - 0.6, z - 0.35, sorted((q * (X - 0.05), q * (X + 0.22)))[1], T - 1.6, z + 0.35, M.on(M.paint, M.dots((168, 170, 176), [(0.5, (j + 0.5) / 9) for j in range(9)], 0.13)), name="box_rib")
        m.box("trim", *sorted((q * (X - 0.05), q * (X + 0.16)))[:1], s.belt - 1.0, z0 + 0.4, sorted((q * (X - 0.05), q * (X + 0.16)))[1], s.belt + 0.9, z1 - 0.4, M.tread_plate((188, 191, 198)), name="kick_plate", split=14)
        a, b = sorted((q * 1.8, q * (w - 2.0)))
        ya, yb = lo + (hi - lo) * 0.55, hi - 2.0
        m.panel("leaf_trim", [(a, ya, z1 + 0.14), (b, ya, z1 + 0.14), (b, yb, z1 + 0.14), (a, yb, z1 + 0.14)], M.glass((92, 116, 132), 160), out=(0, 0, 1), name="rear_door_window")
        for p, t in (((a, ya), (b, ya)), ((b, ya), (b, yb)), ((b, yb), (a, yb)), ((a, yb), (a, ya))):
            m.rod("leaf_trim", (*p, z1 + 0.16), (*t, z1 + 0.16), 0.28, M.alu, "window_frame")
        m.box("leaf_trim", *sorted((q * 0.4, q * (w - 0.3)))[:1], lo + 0.2, z1 + 0.04, sorted((q * 0.4, q * (w - 0.3)))[1], lo + 3.4, z1 + 0.2, M.tread_plate((188, 191, 198)), name="kick_plate")
    # louvres on the kitchen's side, a fan and a pipe on the roof
    m.panel("trim", [(-(X + 0.28), T - 6.0, z1 - 9.4), (-(X + 0.28), T - 6.0, z1 - 3.6), (-(X + 0.28), T - 3.0, z1 - 3.6), (-(X + 0.28), T - 3.0, z1 - 9.4)], M.slats((206, 209, 216), (40, 42, 47), 0.75, 0.45), out=(-1, 0, 0), name="louvre")
    zc = R.len * 0.34
    x = -X * 0.42
    P.tube(m, "trim", (x, T, zc), (x, T + 1.6, zc), 2.0, POLISH, 12, "extractor")
    spun(m, "trim", (x, T + 1.6, zc), [(0.0, 3.2), (0.5, 3.4), (1.5, 2.2), (1.9, 0.1)], 12, POLISH, "extractor")
    P.roundel(m, "trim", (x, T + 1.6, zc), 1, -1, 3.2, M.black, "extractor")
    m.box("trim", X * 0.18, T, R.len * 0.62, X * 0.72, T + 2.2, R.len * 0.62 + 6.0, {"*": M.flat((214, 216, 218), 0.04), "south": M.slats((180, 183, 188), (44, 46, 50), 0.75, 0.4), "north": M.slats((180, 183, 188), (44, 46, 50), 0.75, 0.4)}, name="cooler_unit")


# ---------------------------------------------------------------- something to eat, for the roof; zero is the middle of that

def feet(m, s, w, d, h=0.9):
    for x in (-w, w):
        m.box("trim", x - 0.4, -0.1, -d, x + 0.4, h, d, M.iron, name="sign_rail")


def scale(s):
    return min(1.12, max(0.72, s.W / 15))


def roofext_burger(m, s):
    """Two of everything, and sesame on top."""
    k = scale(s)
    feet(m, s, 4.0 * k, 4.2 * k)
    bun, crumb = M.flat((214, 146, 72), 0.06, edged=False), M.flat((240, 212, 160), 0.05, edged=False)
    n, y = 14, 0.8
    c = lambda h: (0, h * k, 0)
    pr = lambda *p: [(a * k, b * k) for a, b in p]
    spun(m, "trim", c(y), pr((0.0, 5.6), (0.5, 6.4), (2.2, 6.5)), n, bun, "bun")
    y += 2.2

    def wavy(col, r, t, h, amp, waves, name):
        for i in range(n * 2):
            t0, t1 = 2 * math.pi * i / (n * 2), 2 * math.pi * (i + 1) / (n * 2)
            rr = lambda t: (r + amp * math.sin(t * waves)) * k
            dy = lambda t: 0.35 * k * math.sin(t * waves + 1.0)
            P0, P1 = [(rr(q) * math.cos(q), y_ * k + dy(q) + e, rr(q) * math.sin(q)) for q, e in ((t0, 0), (t1, 0))], [(rr(q) * math.cos(q), y_ * k + dy(q) - h * k, rr(q) * math.sin(q)) for q in (t1, t0)]
            m.panel("trim", P0 + P1, col, out=(math.cos((t0 + t1) / 2), 0, math.sin((t0 + t1) / 2)), name=name)
            m.panel("trim", [(0, y_ * k, 0), P0[0], P0[1]], col, out=(0, 1, 0), name=name)
    spun(m, "trim", c(y), pr((0.0, 5.7), (4.6, 5.7)), n, patty((88, 48, 30)), "patty")  # so there's no seeing through it
    for j in range(2):
        spun(m, "trim", c(y), pr((0.0, 6.4), (0.3, 6.9), (1.5, 6.9), (1.8, 6.4)), n, patty((104, 58, 36)), "patty")
        y += 1.8
        y_ = y + 0.15
        q = 6.6 * k  # cheese, its corners hanging down
        cheese = M.flat((250, 186, 48), 0.03, edged=False)
        with m.placed((0, 45 * j + 12, 0)):
            m.box("trim", -q * 0.76, y_ * k - 0.1, -q * 0.76, q * 0.76, y_ * k + 0.25 * k, q * 0.76, cheese, name="cheese")
            for a in range(4):
                with m.placed((0, 90 * a, 0)):
                    m.panel("trim", [(q * 0.76, y_ * k + 0.2 * k, q * 0.76), (q * 0.76, y_ * k + 0.2 * k, q * 0.24), (q * 0.82, (y_ - 1.7) * k, q * 0.62)], cheese, out=(1, 0, 0), back=cheese, name="cheese")
        y += 0.3
    y_ = y + 0.7
    wavy(M.flat((112, 176, 62), 0.12, edged=False), 7.0, 0, 0.9, 0.7, 7, "lettuce")
    y = y_ + 0.0
    spun(m, "trim", c(y - 0.5), pr((0.0, 5.8), (0.9, 5.9)), n, M.flat((206, 52, 38), 0.06, edged=False), "tomato")
    y += 0.4
    prof = pr((0.0, 6.2), (0.4, 6.7), (1.6, 6.6), (3.4, 5.5), (4.8, 3.4), (5.4, 1.2), (5.5, 0.05))
    spun(m, "trim", c(y), prof, n, bun, "bun")
    P.roundel(m, "trim", (0, y * k + 0.02, 0), 1, -1, 6.2 * k, crumb, "bun")
    rs, ys = np.array([p[1] for p in prof]), np.array([p[0] for p in prof])
    for i in range(26):  # sesame
        a, rr = i * 2.39996, 5.4 * k * math.sqrt((i + 0.5) / 26)
        yy = float(np.interp(rr, rs[::-1], ys[::-1])) + y * k
        m.box("trim", rr * math.cos(a) - 0.22, yy - 0.15, rr * math.sin(a) - 0.34, rr * math.cos(a) + 0.22, yy + 0.18, rr * math.sin(a) + 0.34, M.flat((250, 238, 206), 0.02), rot=(0, math.degrees(-a), 0), name="sesame", share="sesame")
    P.tube(m, "trim", (0, (y + 5.0) * k, 0), (0, (y + 9.4) * k, 0), 0.24 * k, M.wood((206, 170, 110)), 6, "stick")
    m.panel("trim", [(0.1, (y + 9.3) * k, 0), (0.1, (y + 7.1) * k, 0), (0.1, (y + 8.2) * k, 3.6 * k)], RED, out=(1, 0, 0), back=RED, name="flag")


def capsule(m, y, L, R, mat, name, n=12, bend=0.0):
    """A long thing with round ends, from side to side, drooping (or with its ends up) by `bend`."""
    xs = [(-1.0, 0.05), (-0.94, 0.62), (-0.82, 0.92), (-0.6, 1.0), (-0.2, 1.0), (0.2, 1.0), (0.6, 1.0), (0.82, 0.92), (0.94, 0.62), (1.0, 0.05)]
    mid = lambda t: y + bend * t * t
    for (a, ra), (b, rb) in zip(xs, xs[1:]):
        for i in range(n):
            t0, t1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n
            pt = lambda t, r, q: (t * L, mid(t) + r * R * math.sin(q), r * R * math.cos(q))
            m.panel("trim", [pt(a, ra, t0), pt(a, ra, t1), pt(b, rb, t1), pt(b, rb, t0)], mat, out=((a + b) * 0.5 * (abs(a + b) > 1.5), math.sin((t0 + t1) / 2), math.cos((t0 + t1) / 2)), name=name)


def roofext_hot_dog(m, s):
    """As long as the roof's wide, with mustard the whole way."""
    k = scale(s)
    feet(m, s, 5.0 * k, 3.2 * k)
    L = min(11.5 * k, s.xr - 0.4)
    bun, inside_ = M.flat((222, 160, 88), 0.06, edged=False), M.flat((246, 222, 176), 0.05, edged=False)
    # the bun: a trough with round lips
    prof = [(-3.4, 5.6), (-4.5, 4.4), (-4.6, 2.6), (-3.4, 1.0), (0.0, 0.7), (3.4, 1.0), (4.6, 2.6), (4.5, 4.4), (3.4, 5.6)]
    xs = [(-1.0, 0.55), (-0.9, 0.9), (-0.66, 1.0), (-0.22, 1.0), (0.22, 1.0), (0.66, 1.0), (0.9, 0.9), (1.0, 0.55)]
    for (a, ra), (b, rb) in zip(xs, xs[1:]):
        for (z0, y0), (z1, y1) in zip(prof, prof[1:]):
            p = lambda t, r, z, y: (t * L * 0.9, (3.2 + (y - 3.2) * r) * k, z * r * k)
            zz, yy = (z0 + z1) / 2, (y0 + y1) / 2
            m.panel("trim", [p(a, ra, z0, y0), p(a, ra, z1, y1), p(b, rb, z1, y1), p(b, rb, z0, y0)], bun, out=((a + b) * (abs(a + b) > 1.7), yy - 3.4, zz), back=inside_, name="bun")
    for q in (-1, 1):
        pts = [(q * L * 0.9, (3.2 + (y - 3.2) * 0.55) * k, z * 0.55 * k) for z, y in prof]
        m.panel("trim", pts, inside_, out=(q, 0, 0), name="bun")
        for (a, ra), (b, rb) in zip(xs, xs[1:]):
            p = lambda t, r, z, y: (t * L * 0.9, (3.2 + (y - 3.2) * r) * k, z * r * k)
            m.panel("trim", [p(a, ra, q * 3.4, 5.6), p(b, rb, q * 3.4, 5.6), p(b, rb, q * 2.0, 4.6), p(a, ra, q * 2.0, 4.6)], inside_, out=(0, 1, -q * 0.3), name="bun")
    capsule(m, 5.2 * k, L, 2.7 * k, M.flat((178, 66, 42), 0.08, edged=False), "sausage", 12, 0.5 * k)
    pts = [(L * 0.84 * (2 * i / 13 - 1), 1.1 * k * (1 if i % 2 else -1)) for i in range(14)]
    for (x0, z0), (x1, z1) in zip(pts, pts[1:]):
        y0, y1 = [7.85 * k + 0.5 * k * (x / L) ** 2 - 0.12 * k for x in (x0, x1)]
        m.rod("trim", (x0, y0, z0), (x1, y1, z1), 0.42 * k, YELLOW, "mustard", square=False)


def roofext_taco(m, s):
    """Crunchy, and the size of a wheelbarrow."""
    k = scale(s)
    feet(m, s, 5.0 * k, 3.0 * k)
    R = min(9.4 * k, s.xr - 0.6)
    shell, inner = M.on(M.flat((236, 188, 92), 0.05, edged=False), blister), M.flat((246, 210, 130), 0.05, edged=False)
    n = 12
    y0 = 0.7 * k
    for q in (-1, 1):  # two half rounds, leaning apart, joined along the bottom
        rim = [(R * math.cos(math.pi * i / n), R * 0.92 * math.sin(math.pi * i / n)) for i in range(n + 1)]
        z = lambda y: q * (0.9 * k + 2.4 * k * (y / (R * 0.92)))
        for (x0, a), (x1, b) in zip(rim, rim[1:]):
            m.panel("trim", [(x0, y0 + a, z(a)), (x1, y0 + b, z(b)), (x1, y0, z(0)), (x0, y0, z(0))], shell, out=(0, -0.1, q), back=inner, name="taco_shell")
            m.rod("trim", (x0, y0 + a, z(a)), (x1, y0 + b, z(b)), 0.3 * k, inner, "taco_edge")
    m.panel("trim", [(-R, y0, -0.9 * k), (R, y0, -0.9 * k), (R, y0, 0.9 * k), (-R, y0, 0.9 * k)], shell, out=(0, -1, 0), name="taco_shell")
    rng = np.random.RandomState(7)
    for i in range(52):  # what's spilling out of it
        t = math.pi * (0.06 + 0.88 * (i + 0.5) / 52)
        rr = R * (0.86 + 0.10 * rng.rand())
        x, y = rr * math.cos(t), y0 + 0.92 * rr * math.sin(t)
        zz = (rng.rand() - 0.5) * 4.6 * k * max(0.3, math.sin(t))
        c = ((112, 176, 62), (134, 74, 44), (206, 52, 38), (250, 206, 84), (112, 176, 62))[i % 5]
        w = (0.9 + 0.5 * rng.rand()) * k
        m.box("trim", x - w, y - w * 0.5, zz - w * 0.7, x + w, y + w * 0.6, zz + w * 0.7, M.flat(c, 0.14), rot=(rng.rand() * 50 - 25, rng.rand() * 90, math.degrees(t) - 90), name="filling")
    m.panel("trim", [(-R * 0.9, y0 + 0.4, 0), (R * 0.9, y0 + 0.4, 0), (R * 0.72, y0 + R * 0.60, 0), (0, y0 + R * 0.84, 0), (-R * 0.72, y0 + R * 0.60, 0)], patty((134, 74, 44)), out=(0, 0, 1), name="filling")


def blister(F, rgba):
    n = noise(F.P, 1.1, 17)
    rgba[n > 0.70, :3] = np.array([206, 146, 62])
    rgba[n > 0.80, :3] = np.array([176, 112, 46])


def roofext_pizza(m, s):
    """One slice. It feeds a village."""
    k = scale(s)
    L, W, t = 15.0 * k, min(8.6 * k, s.xr - 0.8), 1.3 * k
    lean = math.radians(58)
    at = lambda u, v, h: (u, 1.0 + v * math.sin(lean) + h * math.cos(lean), -5.0 * k + v * math.cos(lean) - h * math.sin(lean))
    crust, dough = M.flat((206, 142, 72), 0.08, edged=False), M.flat((240, 212, 156), 0.05, edged=False)
    # standing on its point, leaning back: v runs up from that to the crust

    def cheese(F, rgba):
        n = noise(F.P, 1.6, 5)
        rgba[..., :3] = np.array([246, 200, 92]) * (0.92 + 0.16 * n)[..., None]
        rgba[n > 0.74, :3] = (232, 150, 62)
    m.panel("trim", [at(0, 0, t), at(-W, L, t), at(W, L, t)], cheese, out=(0, math.cos(lean), -math.sin(lean)), name="pizza")
    m.panel("trim", [at(0, 0, 0), at(-W, L, 0), at(W, L, 0)], dough, out=(0, -math.cos(lean), math.sin(lean)), name="pizza")
    for q in (-1, 1):
        m.panel("trim", [at(0, 0, 0), at(q * W, L, 0), at(q * W, L, t), at(0, 0, t)], M.on(dough, M.slats((206, 74, 40), (240, 212, 156), t * 0.9, 0.3)), out=(q, -0.4, 0), name="pizza")
        m.rod("trim", (q * 3.4 * k, 0.0, 4.6 * k), at(q * 3.4 * k, L * 0.62, 0), 0.34 * k, M.iron, "sign_strut")
    m.rod("trim", (-3.4 * k, 0.2, 4.6 * k), (3.4 * k, 0.2, 4.6 * k), 0.34 * k, M.iron, "sign_strut")
    m.box("trim", -2.2 * k, -0.1, -5.8 * k, 2.2 * k, 1.4, -3.8 * k, M.iron, name="sign_foot")
    n = 7
    for i in range(n):
        u0, u1 = -W - 0.6 * k + (2 * W + 1.2 * k) * i / n, -W - 0.6 * k + (2 * W + 1.2 * k) * (i + 1) / n
        m.rod("trim", at(u0, L + 0.6 * k, t * 0.7), at(u1, L + 0.6 * k, t * 0.7), 1.45 * k * (0.94 + 0.08 * (i % 2)), crust, "crust", square=False)
    for u, v, r in ((0.0, 0.30, 1.5), (-0.42, 0.62, 1.7), (0.40, 0.56, 1.6), (-0.06, 0.84, 1.7), (0.62, 0.86, 1.3), (-0.72, 0.90, 1.1)):
        c = np.array(at(u * W * v / 0.62 * 0.9 if v < 0.62 else u * W, v * L, t))
        up = np.array([0, math.cos(lean), -math.sin(lean)])
        for j in range(10):  # a round of pepperoni, lying on the slope
            q0, q1 = 2 * math.pi * j / 10, 2 * math.pi * (j + 1) / 10
            along = np.array([0, math.sin(lean), math.cos(lean)])
            e = lambda q, h: c + up * h * k + (np.array([1.0, 0, 0]) * math.cos(q) + along * math.sin(q)) * r * k
            m.panel("trim", [c + up * 0.4 * k, e(q0, 0.4), e(q1, 0.4)], M.flat((186, 50, 36), 0.12, edged=False), out=up, name="pepperoni")
            m.panel("trim", [e(q0, 0), e(q1, 0), e(q1, 0.4), e(q0, 0.4)], M.flat((150, 36, 28), 0.05, edged=False), out=np.array([1.0, 0, 0]) * math.cos((q0 + q1) / 2) + along * math.sin((q0 + q1) / 2), name="pepperoni")
    for u, v, turn in ((0.12, 0.46, 30), (-0.22, 0.42, -40), (0.18, 0.72, 70), (-0.5, 0.78, 10)):
        c = at(u * W, v * L, t + 0.3 * k)
        m.box("trim", c[0] - 0.9 * k, c[1] - 0.3 * k, c[2] - 0.25 * k, c[0] + 0.9 * k, c[1] + 0.3 * k, c[2] + 0.25 * k, M.flat((78, 138, 60), 0.1), rot=(0, 0, turn), name="basil")


def roofext_donut(m, s):
    """Pink, with sprinkles, and a bite you could park a bicycle in."""
    k = scale(s)
    R, r, n, q = min(6.4 * k, s.xr - 3.4 * k), 2.9 * k, 18, 9
    y = R + r + 0.8
    feet(m, s, 2.8 * k, 2.4 * k, 1.4)
    dough, ice = M.flat((222, 160, 88), 0.06, edged=False), M.flat((240, 128, 170), 0.04, edged=False)

    def at(t, p, rr=r):
        w = R + rr * math.cos(p)
        return np.array((w * math.cos(t), y + w * math.sin(t), rr * math.sin(p)))
    for i in range(n):
        t0, t1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n
        for j in range(q):
            p0, p1 = 2 * math.pi * j / q, 2 * math.pi * (j + 1) / q
            tm, pm = (t0 + t1) / 2, (p0 + p1) / 2
            out = np.array((math.cos(tm) * math.cos(pm), math.sin(tm) * math.cos(pm), math.sin(pm)))
            m.surface("trim", [at(t0, p0), at(t1, p0), at(t1, p1), at(t0, p1)], dough, out=out, name="doughnut", tol=0.5)
            wob = 0.5 + 0.35 * math.sin(tm * 5.0) + 0.2 * math.sin(tm * 9.0)
            if abs(math.sin(pm)) > 0.32 * wob + 0.1:  # iced on both faces, so it's seen from in front and behind
                m.surface("trim", [at(t0, p0, r * 1.07), at(t1, p0, r * 1.07), at(t1, p1, r * 1.07), at(t0, p1, r * 1.07)], ice, out=out, name="icing", tol=0.5)
    rng = np.random.RandomState(3)
    cs = ((255, 255, 250), (120, 206, 240), (250, 214, 90), (150, 220, 120), (150, 92, 200))
    for i in range(46):
        t, p = rng.rand() * 2 * math.pi, (0.24 + 0.52 * rng.rand()) * math.pi * (1 if i % 2 else -1)
        c = at(t, p, r * 1.1)
        m.box("trim", c[0] - 0.62 * k, c[1] - 0.2 * k, c[2] - 0.2 * k, c[0] + 0.62 * k, c[1] + 0.2 * k, c[2] + 0.2 * k, M.flat(cs[i % 5], 0.02), rot=(0, 0, rng.rand() * 180), name="sprinkle", share="sprinkle%d" % (i % 5))


def roofext_cone(m, s):
    """Three scoops, and it never drips."""
    k = scale(s)
    P.tube(m, "trim", (0, -0.1, 0), (0, 1.2, 0), 3.2 * k, M.iron, 12, "sign_foot")

    def waffle(F, rgba):
        t = np.arctan2(F.z, F.x) * 3.0 * k
        a, b = (t + F.y) % 1.6, (t - F.y) % 1.6
        rgba[..., :3] = np.where(((a < 0.35) | (b < 0.35))[..., None], (184, 122, 58), (226, 172, 96))
    spun(m, "trim", (0, 0.9, 0), [(0.0, 1.0 * k), (9.0 * k, 4.6 * k)], 12, waffle, "cone")
    m.ring("trim", (0, 0.9 + 8.9 * k, 0), 4.2 * k, 5.0 * k, 0.5 * k, 12, M.flat((206, 148, 76), 0.05), 1, "cone_rim")
    ball = lambda r: [(-r * 0.55, r * 0.92), (-r * 0.2, r), (r * 0.25, r * 0.95), (r * 0.62, r * 0.74), (r * 0.88, r * 0.42), (r, 0.05)]
    y = 0.9 + 11.6 * k
    for (r, c, dx, dz) in ((4.9, (244, 150, 176), 0.0, 0.0), (4.4, (250, 236, 196), 0.4, -0.3), (3.8, (118, 74, 48), -0.3, 0.2)):
        spun(m, "trim", (dx * k, y, dz * k), [(a * k, b * k) for a, b in ball(r)], 12, M.flat(c, 0.09, edged=False), "scoop", start=dx * 40)
        for i in range(12):  # where it's squashed out over the one below
            t = 2 * math.pi * (i + 0.5) / 12
            m.box("trim", dx * k + r * 0.93 * k * math.cos(t) - 0.7 * k, y - r * 0.62 * k, dz * k + r * 0.93 * k * math.sin(t) - 0.7 * k, dx * k + r * 0.93 * k * math.cos(t) + 0.7 * k, y - r * 0.30 * k, dz * k + r * 0.93 * k * math.sin(t) + 0.7 * k,
                  M.flat(c, 0.09), rot=(0, 30 * i, 0), name="scoop_edge", share="scoop%s" % r)
        y += r * 1.12 * k
    P.lathe(m, "trim", (-0.3 * k, y + 0.0, 0.2 * k), [(-1.1 * k, 0.05), (-0.7 * k, 0.85 * k), (0.0, 1.15 * k), (0.7 * k, 0.85 * k), (1.1 * k, 0.05)], 8, M.flat((206, 34, 44), 0.04, edged=False), "cherry")
    m.rod("trim", (-0.3 * k, y + 0.9 * k, 0.2 * k), (0.8 * k, y + 2.8 * k, 0.6 * k), 0.14 * k, M.flat((92, 122, 54), 0.04), "cherry_stalk")


def roofext_coffee(m, s):
    """To go. A long way, by the size of it."""
    k = scale(s)
    P.tube(m, "trim", (0, -0.1, 0), (0, 0.8, 0), 3.6 * k, M.iron, 14, "sign_foot")
    n = 16
    paper = M.flat((240, 236, 226), 0.03, edged=False)
    spun(m, "trim", (0, 0.8, 0), [(0.0, 3.9 * k), (13.0 * k, 5.5 * k)], n, paper, "cup")

    def sleeve(F, rgba):
        t = np.arctan2(F.z, F.x)
        rgba[..., :3] = np.array([172, 122, 76]) * (0.86 + 0.2 * (np.sin(t * 60) > 0))[..., None]
        for c in (-math.pi / 2, math.pi / 2):  # a bean, front and back
            d = (t - c + math.pi) % (2 * math.pi) - math.pi
            u, v = d * 5.0 * k, F.y - 0.8 - 6.8 * k
            in_ = (u / (1.7 * k)) ** 2 + (v / (2.3 * k)) ** 2 < 1
            rgba[in_, :3] = (74, 42, 26)
            rgba[in_ & (np.abs(u - 0.5 * k * np.sin(v / k)) < 0.24 * k), :3] = (172, 122, 76)
    spun(m, "trim", (0, 0.8 + 4.2 * k, 0), [(0.0, 4.65 * k), (5.2 * k, 5.28 * k)], n, sleeve, "cup_sleeve")
    lid = M.flat((44, 40, 40), 0.04, edged=False)
    spun(m, "trim", (0, 0.8 + 13.0 * k, 0), [(-0.5 * k, 5.9 * k), (0.4 * k, 5.9 * k), (0.9 * k, 5.2 * k), (2.0 * k, 4.8 * k), (2.0 * k, 4.2 * k), (1.5 * k, 3.9 * k), (1.5 * k, 0.05)], n, lid, "cup_lid")
    m.box("trim", -1.0 * k, 0.8 + 14.5 * k, -4.0 * k, 1.0 * k, 0.8 + 14.6 * k, -3.2 * k, M.void, name="cup_hole")
    steam = M.glass((250, 250, 252), 120, seal=0.0)
    for x, z, h in ((-1.4, 0.4, 5.0), (0.4, -0.6, 6.6), (1.8, 0.8, 4.4)):  # and steam, on wires
        pts = [(x * k + 0.7 * k * math.sin(i * 1.5), 0.8 + 14.8 * k + h * k * i / 5, z * k) for i in range(6)]
        for a, b in zip(pts, pts[1:]):
            m.rod("trim", a, b, 0.42 * k, M.flat((246, 247, 250), 0.02, edged=False), "steam", square=False)


def roofext_fish(m, s):
    """Caught this morning, by the look on its face."""
    k = scale(s)
    L = min(10.4 * k, s.xr - 0.4)
    for x in (-3.0 * k, 3.4 * k):
        m.rod("trim", (x, 0, 0), (x, 4.0 * k, 0), 0.4 * k, M.iron, "sign_post", square=False)
        m.box("trim", x - 1.0, -0.1, -2.4 * k, x + 1.0, 0.5, 2.4 * k, M.iron, name="sign_foot")
    y = 6.4 * k
    secs = [(-1.0, 0.3, 0.2), (-0.86, 1.6, 0.9), (-0.62, 3.0, 1.7), (-0.3, 3.8, 2.1), (0.08, 3.5, 1.9), (0.42, 2.2, 1.2), (0.66, 1.0, 0.6), (0.74, 0.9, 0.35)]
    n = 12

    def scales(F, rgba):
        t = np.clip((F.y - y) / (3.6 * k), -1, 1)
        base_ = np.array([196, 206, 214]) * np.clip(1 - t, 0, 1)[..., None] + np.array([64, 116, 156]) * np.clip(t, 0, 1)[..., None]
        j = np.floor(F.y / 0.8)
        a = (F.x + (j % 2) * 0.55) % 1.1 - 0.55
        arc_ = np.abs(np.hypot(a, (F.y % 0.8)) - 0.6) < 0.14
        rgba[..., :3] = base_ * np.where(arc_ & (F.x > -0.52 * L), 0.82, 1.0)[..., None]
        rgba[(np.abs(F.x + 0.50 * L + 0.05 * (F.y - y) ** 2) < 0.3) & (np.abs(F.y - y) < 2.7 * k), :3] = (90, 104, 118)  # the gill
    for (a, h0, w0), (b, h1, w1) in zip(secs, secs[1:]):
        for i in range(n):
            t0, t1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n
            p = lambda x, h, w, t: (x * L, y + h * k * math.sin(t), w * k * math.cos(t))
            tm = (t0 + t1) / 2
            m.surface("trim", [p(a, h0, w0, t0), p(a, h0, w0, t1), p(b, h1, w1, t1), p(b, h1, w1, t0)], scales, out=((a + b) * 0.4, math.sin(tm), math.cos(tm)), name="fish", tol=0.4)
    fin = M.on(M.flat((74, 126, 160), 0.06, edged=False), M.slats((94, 148, 180), (62, 106, 140), 0.9, 0.5, vertical=True))
    for pts in ([(0.68, 0.4), (1.0, 3.8), (0.92, 0.6), (1.0, -3.0), (0.68, -0.6)],):
        up, down = [pts[0], pts[1], pts[2]], [pts[2], pts[3], pts[4]]
        for tri in (up, down, [pts[0], pts[2], pts[4]]):
            m.panel("trim", [(x * L, y + h * k, 0) for x, h in tri], fin, out=(0, 0, 1), back=fin, name="fin")
    m.panel("trim", [(-0.42 * L, y + 3.5 * k, 0), (-0.2 * L, y + 6.0 * k, 0), (0.22 * L, y + 4.8 * k, 0), (0.30 * L, y + 2.6 * k, 0)], fin, out=(0, 0, 1), back=fin, name="fin")
    m.panel("trim", [(0.0, y - 3.4 * k, 0), (0.24 * L, y - 4.8 * k, 0), (0.30 * L, y - 2.4 * k, 0)], fin, out=(0, 0, 1), back=fin, name="fin")
    for q in (-1, 1):
        m.panel("trim", [(-0.34 * L, y - 0.8 * k, q * 2.0 * k), (-0.06 * L, y - 0.2 * k, q * 3.0 * k), (-0.08 * L, y - 2.4 * k, q * 3.0 * k)], fin, out=(0, 0, q), back=fin, name="fin")
        c = (-0.70 * L, y + 0.9 * k, q * 1.42 * k)
        P.tube(m, "trim", (c[0], c[1], c[2] - q * 0.4), (c[0], c[1], c[2] + q * 0.2), 0.85 * k, M.flat((244, 236, 200), 0.02), 10, "eye")
        P.roundel(m, "trim", (c[0], c[1], c[2] + q * 0.28), 2, q, 0.5 * k, M.void, "eye")
    m.box("trim", -0.99 * L, y - 0.9 * k, -0.5 * k, -0.86 * L, y - 0.6 * k, 0.5 * k, M.flat((150, 74, 74), 0.04), name="mouth")


# ---------------------------------------------------------------- where it all goes

SPOTS = 9  # how many things to eat there's room to show on a counter


def places(f):
    """{slot: [...]}, as in custom_dims.places; what's for a box is under the slot's name and "_box". Some aren't parts but places: where a
    sleeper's head lies in each bed, where what's for sale stands, what the menu's written on ("wide x high"), the chairs in the camp, where
    smoke comes out of the roof, where a customer stands, and where the seats in the nook are."""
    at = lambda x, y, z, v="": (v, round(float(x), 3), round(float(y), 3), round(float(z), 3), False, False)
    out = {}
    for suffix, (id, back) in D.ROOMS_OF.get(f.rear.id, {}).items():
        r, z = D.ROOMS[id], f.bulk + back
        put = lambda name, *ps: out.__setitem__(name + suffix, [at(x, y, q + z, v) for x, y, q, v in ps])
        for slot in ("kitchen", "bed", "cupboards", "counter", "menu_board", "awning"):
            put(slot, (0, 0, 0, id))
        if r.nook:
            put("nook", (0, 0, 0, id))
        put("home_front", (0, r.floor if f.rear.size.heavy else 11.5, 0, ""))  # (what you'd stand on: custom_rear.py's living_floor)
        b0, b1, y = r.bed
        put("bed_spots", *[(-(r.x(h) - 0.3) + 5.0, h, (b0 + b1) / 2, "") for h in (y, r.bunk) if h])
        a, b = r.hole
        x0, x1 = r.x(r.y0) - 1.2, r.out(r.y0) + 1.5
        put("counter_spots", *([(x1, r.y0, a + (b - a) * (i + 0.5) / 5, "") for i in range(5)] + [(x0, r.y0, a + (b - a) * (i + 1.0) / 5, "") for i in range(4)]))
        a, b, y0, y1 = r.board
        put("menu_face", (r.out(y0) + 0.05, (y0 + y1) / 2, (a + b) / 2, "%.1fx%.1f" % (b - a, y1 - y0)))
        put("camp_chairs", *[(x, 0, q, "") for x, q in chairs(r)])
        k0, k1 = r.kitchen
        put("vent", (-r.size.W * 0.45, (r.box or r.size.roof) + 2.0, (k0 + k1) / 2, ""))
        put("customer", (r.out(r.y0) + 12.0, 0, sum(r.hole) / 2, ""))
        put("food_sign", (0, r.box or r.size.roof, r.len * (0.30 if id in ("b61", "b78") else 0.5), r.size.id))
        if r.nook:
            a, b = r.nook
            put("nook_seats", (-(r.x(20) - 5.6), r.floor + r.stand + 4.0, a + 2.9, "back"), (-(r.x(20) - 5.6), r.floor + r.stand + 4.0, b - 2.9, ""))
    return out


KINDS = {"kitchen_": "room", "bed_": "room", "cupboards_": "room", "nook_": "nook", "counter_": "room", "menu_": "room", "awning_": "room", "rear_": "box", "roofext_": "size"}
NOT = ("awning_y",)
PARTS = {k: (kind, v) for k, v in dict(globals()).items() for p, kind in KINDS.items() if k.startswith(p) and callable(v) and k not in NOT and getattr(v, "__module__", "") == __name__}
