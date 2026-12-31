"""What a motorcycle's engine is built from by hand, on an Engine Stand: its bare case, and everything that goes in it and on it.

A motorcycle's crank lies across it. So each of these is made as a car's is (custom_engine.py, which makes most of what goes inside), with its
crank from front to back and its exhaust on the right, and is turned about and put in its place when it's done (BikeFamily.bend). Put
together it's as big as the engine of the same sort that comes in one piece (bike_dims.ENGINES), with its ports, its carburetors and its
plugs where that has them, so that whatever bolts to the one bolts to the other."""
import math

import numpy as np

import bike_dims as B
import custom_electric as V
import custom_engine as E
import mats as M
import parts as P
from custom_engine import BLACK, BRASS, BRIGHT, Bank, GOLDEN, RED, paint
from custom_frames import bolt, coated
from custom_mech import ALU, CAST, HV, IRON, cable, fins


class BikeFamily(E.Family):
    """One sort of engine: `like` is the one-piece one, `case` half as wide as its case is, `base` where its barrels stand on that (along the
    cylinder), and `air` if they've fins on. `strokes` is 2 for one with no valves."""
    bike = True

    def __init__(self, id, kind, case, base, deck, hw, hh, cw, ch, wide, zs, pitch, lean=0.0, py=None, throws=(0,), air=True, strokes=4, badge=""):
        self.id, self.kind, self.case, self.base, self.air, self.strokes, self.badge = id, kind, case, base, air, strokes, badge
        self.like = B.ENGINES["engine_" + id]
        self.axis, self.cz = self.like.crank
        self.L, self.h, self.w, self.n = wide * 2, wide, hw * 2, len(zs) * (2 if kind == "vee" else 1)
        self.tall, self.diesel, self.pan, self.throws, self.pitch, self.half = 0.0, False, ALU, throws, pitch, hw
        self.x0, self.x1 = self.cz - self.like.half, self.cz + self.like.half - 0.3  # the back of its case, against the gearbox, and the front of it
        py = self.axis if py is None else py
        sides = (-1, 1) if kind == "vee" else (1,)
        self.banks = [Bank(s, -s * lean, py, deck, hw, hh, cw, ch, -wide, wide, zs) for s in sides]
        self.zs = zs
        self.bore = min(pitch * 0.42, hw * 0.68)

    def bend(self, p):
        p = np.asarray(p, float)
        return np.stack([p[:, 2], p[:, 1], self.cz - p[:, 0]], 1)

    def back(self, x, y, z):
        """Where something on the motorcycle is, before it's all turned about."""
        return self.cz - z, y, x


row = B.row
FAMILIES = {f.id: f for f in (
    BikeFamily("mower", "inline", 1.5, 3.3, 5.1, 1.4, 0.7, 1.15, 0.8, 1.4, [0], 2.4, lean=18, py=3.0),
    BikeFamily("two_stroke", "inline", 1.5, 3.6, 6.5, 1.85, 0.6, 1.5, 0.6, 1.95, [0], 2.9, strokes=2),
    BikeFamily("thumper", "inline", 1.7, 3.7, 5.9, 1.75, 1.4, 1.45, 1.05, 1.85, [0], 2.8, lean=6, py=3.6, badge="450"),
    BikeFamily("parallel_twin", "inline", 2.2, 3.9, 6.4, 1.7, 1.3, 1.45, 0.85, 2.85, row(2, 2.7), 2.7, lean=4, py=3.6, throws=(0, 0), badge="TWIN"),
    BikeFamily("vtwin", "vee", 1.85, 4.1, 6.7, 1.9, 0.75, 1.6, 0.95, 1.95, [0], 3.0, lean=23),
    BikeFamily("big_vtwin", "vee", 2.05, 4.2, 7.0, 2.05, 0.75, 1.75, 1.0, 2.1, [0], 3.3, lean=22.5, badge="114"),
    BikeFamily("triple", "inline", 2.6, 3.9, 6.4, 1.65, 1.3, 1.45, 0.85, 3.35, row(3, 2.1), 2.1, lean=10, py=3.6, throws=(0, 120, 240), air=False, badge="TRIPLE"),
    BikeFamily("inline_four", "inline", 3.0, 3.9, 6.4, 1.65, 1.3, 1.45, 0.85, 3.85, row(4, 1.85), 1.85, lean=16, py=3.6, throws=(0, 180, 180, 0), air=False, badge="DOHC"),
)}
# Those there's a pattern for, to cast one of your own: with its barrels cast in, all in one with the case.
CASTABLE = {k: FAMILIES[k] for k in ("thumper", "parallel_twin", "vtwin", "triple", "inline_four")}


class Hub(V.Motor):
    """A motor that lies across the frame."""

    def bend(self, p):
        p = np.asarray(p, float)
        return np.stack([p[:, 2], p[:, 1], -p[:, 0]], 1)


HUB = Hub("hub_motor", ((-2.3, 2.2),), B.ENGINES["engine_hub_motor"].crank[0], 2.3, (5.3, 2.0, -2.1, 2.1), 2.4, ALU, (126, 130, 140))
HUB_DUAL = Hub("hub_dual", ((-3.5, 3.2),), B.ENGINES["engine_hub_dual"].crank[0], 2.4, (5.45, 3.2, -2.2, 2.2), 2.6, ALU, (104, 108, 118))
VARIANTS = {"bikes": FAMILIES, "bikes_four": {k: f for k, f in FAMILIES.items() if f.strokes == 4}, "bikes_two": {k: f for k, f in FAMILIES.items() if f.strokes == 2}, "bikes_cast": CASTABLE,
            "bikes_motor": {"hub_motor": HUB, "hub_dual": HUB_DUAL}}


# ---------------------------------------------------------------- the case

def mouths(m, f, b, base, mat, deep=0.5):
    """The top of a case, with a hole for each barrel to stand in."""
    x = b.hw - 0.08
    face = E.holes(b, E.bolted(b, M.brushed((158, 161, 168)), E.deck_bolts(f, b, x - 0.25), 0.15, (52, 54, 60)), [(0, z) for z in b.zs], f.bore + 0.08, (212, 215, 222), 0.14)
    z0, z1 = max(b.z0 + 0.1, -f.case), min(b.z1 - 0.1, f.case)
    if len(b.zs) > 1:
        z0, z1 = min(z0, b.zs[0] - f.bore - 0.3), max(z1, b.zs[-1] + f.bore + 0.3)
    m.box("body", -x, base - deep, z0, x, base - 0.02, z1, mat, name="case_top", only=E.SIDES)
    m.box("trim", -x, base - deep, z0, x, base, z1, face, name="deck", only=("up",))
    E.bores(m, f, b, base)


def block(m, f, cast=False):
    """Two halves of a case, with the crank's room open underneath: the clutch goes on the right of it, and what drives the cams on the left. With
    `cast`, its barrels are a piece of it."""
    m.bend = f.bend
    mat, y1 = paint, (4.3 if f.kind == "vee" else f.base - 0.35)
    x0, x1, c = f.x0, f.x1, f.case
    y0 = 0.85
    for a, b in ((x0, x0 + 0.4), (x1 - 0.4, x1)):  # its back and its front
        m.box("body", a, y0, -c, b, y1, c, mat, name="crankcase")
    for z in (-c, c - 0.4):
        m.box("body", x0 + 0.4, y0, z, x1 - 0.4, y1, z + 0.4, mat, name="crankcase")
    if f.kind != "vee":
        m.box("body", x0 + 0.02, y1 - 0.14, -c + 0.02, x1 - 0.02, y1 + 0.03, c - 0.02, mat, name="case_lid")
    m.box("trim", x0 - 0.06, f.axis - 0.14, -c - 0.06, x1 + 0.06, f.axis + 0.1, c + 0.06, M.steel, name="case_seam")
    for z in (-c - 0.06, c - 0.35):
        m.box("trim", x0 - 0.04, y0 - 0.22, z, x1 + 0.04, y0 + 0.06, z + 0.41, M.steel, name="pan_rail")
    for x in (x0 - 0.04, x1 - 0.38):
        m.box("trim", x, y0 - 0.22, -c, x + 0.42, y0 + 0.06, c, M.steel, name="pan_rail")
    for s in (-1, 1):  # where the crank comes out at each end, and what bolts the two halves together
        P.tube(m, "body", (0, f.axis, s * (c - 0.05)), (0, f.axis, s * (c + 0.16)), 1.05, mat, 12, "bearing_boss", "boss%s" % f.id)
        for x in (x0 + 0.35, x1 - 0.35):
            for y in (1.3, y1 - 0.4):
                bolt(m, x, y, s * (c + 0.02), 2, 0.2)
    for a, b in zip(f.zs, f.zs[1:]):  # what the crank hangs from, between one cylinder and the next
        m.box("trim", x0 + 0.4, f.axis, (a + b) / 2 - 0.14, x1 - 0.4, y1, (a + b) / 2 + 0.14, M.iron, name="main_web")
    m.box("body", x1 - 0.05, 1.5, -0.7, x1 + 0.3, 2.4, 0.7, mat, name="engine_mount")
    bolt(m, x1 + 0.3, 1.95, 0, 0, 0.26)
    if f.kind == "vee":
        for b in f.banks:
            with b(m):
                m.box("body", -b.hw * 0.86, 3.2, -c + 0.05, b.hw * 0.86, f.base - 0.4, c - 0.05, mat, name="case_top")
    for b in f.banks:
        with b(m):
            if cast:
                barrel(m, f, b, "cast")
            else:
                mouths(m, f, b, f.base, mat)
    if f.strokes == 2:  # no sump for it: what oils it is in its gasoline. And the magneto, on the left, where others have a cam chain
        P.tube(m, "trim", (0, f.axis, -c - 0.55), (0, f.axis, -c - 0.1), 1.35, coated((62, 64, 70), 0.08), 12, "magneto", "magneto")
        P.roundel(m, "trim", (0, f.axis, -c - 0.57), 2, -1, 0.62, ALU, "magneto", "magnetocap")
        m.box("body", x0 + 0.5, 0.0, -c + 0.3, x1 - 0.5, y0, c - 0.3, mat, name="case_foot")


def side_nose(m, f, mat):
    """The crank goes on through the case to what drives the cams."""
    P.tube(m, "trim", (0, f.axis, -f.h - 0.42), (0, f.axis, -f.case + 0.1), 0.36, mat, 8, "crankshaft", "bikenose")


def crank(m, f, **a):
    """In its case, which is narrower than the heads are."""
    was, f.h = f.h, f.case
    try:
        E.crank(m, f, **a)
    finally:
        f.h = was
    if f.strokes == 4:
        side_nose(m, f, a["mat"])


# ---------------------------------------------------------------- barrels

BARRELS = {"iron": ((112, 114, 120), None, 5), "aluminum": ((186, 190, 198), None, 6), "big": ((46, 48, 54), (206, 209, 216), 6), "plated": ((170, 160, 140), (222, 184, 96), 7), "cast": (None, None, 5)}


def barrel(m, f, b, kind):
    """A bank's cylinders, from the case up to where the head sits: in fins, or smooth where there's water round them."""
    c, edge, n = BARRELS[kind]
    bone, base = ("body", f.base) if kind == "cast" else ("trim", f.base)
    out = 0.1 if kind == "big" else 0.0
    x, z0, z1 = b.hw + out, b.z0, b.z1
    skin = paint if kind == "cast" else M.brushed(c, 0.06)
    core = paint if kind == "cast" else M.flat(tuple(int(v * 0.62) for v in c), 0.05)
    top = b.deck - 0.02
    if f.air:
        m.box(bone, -x + 0.42, base - (0.5 if kind == "cast" else 0.0), z0 + 0.42, x - 0.42, top - 0.3, z1 - 0.42, core, name="barrel")
        t = (top - 0.3 - base) / n
        for i in range(n):
            m.box(bone, -x, base + t * (i + 0.22), z0, x, base + t * (i + 0.66), z1, {"*": M.flat(edge, 0.04) if edge else skin, "up": skin, "down": skin}, name="fin", share="bfin%s%s" % (f.id, kind))
    else:
        m.box(bone, -x + 0.12, base - (0.5 if kind == "cast" else 0.0), z0 + 0.12, x - 0.12, top - 0.3, z1 - 0.12, skin, name="barrel")
        for i in range(n):  # ribs, where the water goes round
            z = z0 + 0.3 + (i + 0.5) * (z1 - z0 - 0.6) / n
            for s in (-1, 1):
                m.box(bone, *sorted((s * (x - 0.12), s * (x + 0.02)))[:1], base + 0.4, z - 0.16, sorted((s * (x - 0.12), s * (x + 0.02)))[1], top - 0.6, z + 0.16, M.flat(edge, 0.04) if edge else skin, name="barrel_rib")
    face = E.holes(b, E.bolted(b, M.brushed((158, 161, 168)), E.deck_bolts(f, b, b.hw - 0.3), 0.15, (52, 54, 60)), [(0, z) for z in b.zs], f.bore, GOLD if kind == "plated" else (212, 215, 222))
    m.box(bone, -x, top - 0.3, z0, x, top, z1, skin, name="barrel_top", only=E.SIDES)
    m.box("trim", -x, top - 0.3, z0, x, b.deck, z1, face, name="deck", only=("up",))
    E.bores(m, f, b, b.deck)
    if f.strokes == 2:  # the ways in and out are in the barrel, with nothing to shut them but the piston
        (px, py, pz), (ix, iy, iz) = f.like.ports[0], f.like.intakes[0]
        a = f.cz - pz
        m.box("trim", x - 0.5, py - 0.7, px - 0.8, a + 0.4, py + 0.7, px + 0.8, {"*": M.iron, "east": M.on(M.iron, E.inset)}, name="exhaust_port")
        a = f.cz - iz
        m.box("trim", min(a + 0.05, -x - 0.12), iy - 0.7, ix - 0.8, -x + 0.5, iy + 0.7, ix + 0.8, {"*": skin, "west": M.on(skin, E.inset)}, name="reed_port")


GOLD = (222, 184, 96)


def barrels(m, f, kind):
    for b in f.banks:
        with b(m):
            barrel(m, f, b, kind)


def pistons(m, f, kind):
    """As a car's, but there's nothing round them until their barrels are on: so they've skirts, and pins."""
    E.pistons(m, f, kind)
    side = M.brushed({"cast": (150, 152, 158), "high": (182, 185, 192), "forged": (150, 158, 178), "race": (196, 199, 206)}[kind])

    def rings(F, rgba):
        side(F, rgba)
        if abs(F.n[1]) < 0.9:
            rgba[(F.b > 0.2) & (F.b < 0.7) & (np.mod(F.b, 0.25) < 0.125), :3] *= 0.35
    for b in f.banks:
        with b(m):
            for i, z in enumerate(b.zs):
                up = 0.5 + 0.5 * math.cos(math.radians(f.throws[i] - b.rot * 2))
                y = b.deck - 0.34 + 0.27 * up
                m.ring("trim", (0, y - 0.62, z), 0.0, f.bore - 0.03, 0.6, 10, rings, 1, "piston_skirt", "bikeskirt%d" % round(f.bore * 100), only=["up"])


# ---------------------------------------------------------------- on top

HEADS = {"iron": (IRON, M.iron), "aluminum": (ALU, CAST), "ported": (BRIGHT, GOLDEN), "four_valve": (M.brushed((188, 192, 202)), RED)}


def ports(m, f, side, port):
    """Out where the pipes start, and in where the carburetors go: the same as on the one that comes in one piece."""
    for x, y, z in f.like.ports:
        a, b, c = f.back(x, y, z)
        m.box("trim", a - 0.5, b - 0.55, c - 0.55, a + 0.4, b + 0.55, c + 0.55, {"*": port, "east": M.on(port, E.inset), "west": M.on(port, E.inset)}, name="exhaust_port", share="bikeport")
    for x, y, z in f.like.intakes:
        a, b, c = f.back(x, y, z)
        if f.like.side:  # on the right, down between the two
            m.box("trim", a - 1.0, b - 0.6, c - 1.4, a + 1.0, b + 0.5, c - 0.05, {"*": side, "south": M.on(side, E.inset)}, name="intake_port")
        else:
            m.box("trim", a, b - 0.55, c - 0.55, a + 0.7, b + 0.55, c + 0.55, {"*": side, "west": M.on(side, E.inset)}, name="intake_port", share="bikein")


def plugs(m, f):
    """(On a bone of its own: they come out one by one, and the game draws them.)"""
    for x, y, z in f.like.plugs:
        a = np.array(f.back(x, y, z), float)
        if f.id == "mower":
            d = np.array([1.0, 0, 0])
        elif f.id == "thumper" or f.like.side:
            d = np.array([0, 0, -1.0])
        else:
            d = np.array([0, 1.0, 0])
        m.rod("leaf_trim", a - d * 0.7, a + d * 0.1, 0.15, M.flat((236, 236, 230), 0.02, edged=False), "spark_plug", share="bikeplug")


def heads(m, f, kind):
    side, port = HEADS[kind]
    for b in f.banks:
        with b(m):
            y0, y1 = b.deck + 0.05, b.top
            if f.strokes == 2:  # nothing in it but a plug: all it does is keep cool
                m.box("trim", -b.hw + 0.15, y0, b.z0 + 0.15, b.hw - 0.15, y0 + 0.45, b.z1 - 0.15, side, name="cylinder_head")
                n = {"iron": 5, "aluminum": 6, "ported": 7}[kind]
                for i in range(n):  # a sunburst
                    z = b.z0 + 0.35 + (i + 0.5) * (b.z1 - b.z0 - 0.7) / n
                    m.box("trim", -b.hw + 0.25, y0 + 0.4, z - 0.12, b.hw - 0.25, 7.7 - 0.14 * abs(i - (n - 1) / 2), z + 0.12, port if kind == "ported" else side, name="head_fin", share="burst%d" % n)
                continue
            spots = [(x * b.hw * 0.42, z + d * f.pitch) for z in b.zs for x in (-1, 1) for d in ((0,) if kind != "four_valve" else (-0.2, 0.2))]

            def top(F, rgba, b=b, spots=spots):
                side(F, rgba)
                x, z = b.local(F)
                rgba[(np.abs(x) < b.hw * 0.78) & (z > b.z0 + 0.3) & (z < b.z1 - 0.3), :3] *= 0.72
                for sx, sz in spots:
                    d = np.hypot(x - sx, z - sz)
                    rgba[d < 0.26, :3] = (196, 176, 118)
                    rgba[d < 0.13, :3] = (30, 30, 33)
            if f.air:
                m.box("trim", -b.hw + 0.28, y0, b.z0 + 0.28, b.hw - 0.28, y1 - 0.25, b.z1 - 0.28, side, name="cylinder_head")
                n = max(1, round((y1 - y0 - 0.25) / 0.45))
                for i in range(n):
                    t = (y1 - y0 - 0.25) / n
                    m.box("trim", -b.hw, y0 + t * (i + 0.1), b.z0, b.hw, y0 + t * (i + 0.6), b.z1, side, name="head_fin", share="hfin" + f.id)
                m.box("trim", -b.hw + 0.1, y1 - 0.25, b.z0 + 0.1, b.hw - 0.1, y1, b.z1 - 0.1, {"*": side, "up": top}, name="cylinder_head")
            else:
                m.box("trim", -b.hw, y0, b.z0, b.hw, y1, b.z1, {"*": side, "up": top}, name="cylinder_head")
            for x, z in E.deck_bolts(f, b, b.hw - 0.26):
                m.box("trim", x - 0.13, b.top, z - 0.13, x + 0.13, b.top + 0.12, z + 0.13, M.steel, name="head_bolt", share="headbolt")
    if f.strokes == 4:
        ports(m, f, side, port)
    plugs(m, f)


REEDS = {"steel": (150, 153, 160), "fiberglass": (206, 214, 150), "carbon": (44, 46, 52)}


def reeds(m, f, c):
    """Little flaps that let the mixture in and not out again: a cage of them, in the port at the back, on a plate that's bolted over it."""
    x, y, z = f.back(*f.like.intakes[0])
    with m.placed((0, 0, 0), (0, 0, 0), (min(x, -f.banks[0].hw) - 0.2, y, z)):
        cage(m, c, 1.0)


def cage(m, c, k):
    mat = M.flat(c, 0.04)
    m.box("trim", -0.12 * k, -0.85 * k, -0.95 * k, 0.1 * k, 0.85 * k, 0.95 * k, {"*": ALU, "west": M.on(ALU, E.inset)}, name="reed_block")
    for s in (-1, 1):
        for i in range(3):
            q = (i - 1) * 0.54 * k
            m.rod("trim", (0.1 * k, s * 0.62 * k, q), (1.2 * k, s * 0.08 * k, q), (0.05 * k, 0.24 * k), mat, "reed")


def valves(m, f, spring, cap, twin=None):
    E.valves(m, f, spring, cap, twin)
    if f.kind == "vee":  # worked from down in the case, with their pushrods out in the open on the right
        for b in f.banks:
            with b(m):
                for q in (-0.5, 0.5):
                    m.rod("trim", (q * 0.7, 3.5, f.case + 0.22), (q, b.top + 0.3, b.z1 + 0.14), 0.17, M.chrome, "pushrod", square=False)


# ---------------------------------------------------------------- round the outside

def flywheel(m, f, kind):
    """On the right-hand end of the crank, with the clutch on it, out in the open."""
    z0, y = f.case + 0.2, f.axis
    c = {"heavy": (92, 95, 102), "stock": (142, 145, 152), "light": (192, 196, 204)}[kind]
    z1 = z0 + {"heavy": 0.62, "stock": 0.46, "light": 0.34}[kind]
    R = min(1.75, y - 0.35)
    if f.id == "mower":  # that's all there is to it: vanes, to blow on the barrel, and a cord to pull
        E.disc(m, (0, y, z1), 2, 1, R, E.ringed(c, [(0.4, 0.9, 1.1)], 0.3, (186, 40, 36)), "flywheel")
        m.ring("trim", (0, y, (z0 + z1) / 2), R * 0.5, R * 0.95, (z1 - z0) / 2, 12, M.brushed(c), 2, "flywheel", "mowervane")
        P.tube(m, "trim", (0, y, z1), (0, y, z1 + 0.25), 0.7, coated((186, 40, 36), 0.05), 10, "pull_start", "pullcup")
        m.box("trim", -0.14, y + 0.6, z1 + 0.02, 0.14, y + 1.35, z1 + 0.26, BLACK, name="pull_handle")
        return

    def cut(d, a):
        gone = (d > R * 0.93) & (np.mod(a * 36 / (2 * math.pi), 1.0) < 0.45)
        if kind == "light":
            gone |= (np.abs(d - R * 0.76) < 0.16) & (np.abs(np.mod(a * 8 / (2 * math.pi), 1.0) - 0.5) < 0.26)
        return gone
    E.disc(m, (0, y, z1), 2, 1, R, E.ringed(c, [(0.62, 0.9, 1.14), (0.9, 0.95, 0.6)]), "flywheel", cut)
    m.ring("trim", (0, y, (z0 + z1) / 2), R * 0.7, R * 0.92, (z1 - z0) / 2, 16, M.brushed(tuple(int(v * 0.8) for v in c)), 2, "flywheel", "bikewheel" + f.id, only=["up"])
    # a clutch, dry: a basket with its plates in, and the springs that press them together
    basket = {"heavy": IRON, "stock": ALU, "light": M.brushed(GOLD)}[kind]
    P.tube(m, "trim", (0, y, z1), (0, y, z1 + 0.3), R * 0.66, M.on(basket, M.slats((200, 203, 210), (60, 61, 66), 0.25, 0.125)), 12, "clutch_basket", "clutch" + f.id)
    P.roundel(m, "trim", (0, y, z1 + 0.33), 2, 1, R * 0.58, E.ringed({"heavy": (120, 122, 128), "stock": (176, 179, 186), "light": (206, 60, 44)}[kind], [(0.8, 1.0, 0.8)], 0.22, (54, 56, 62)), "clutch_plate", "clutchp" + f.id)
    for i in range(5):
        t = 2 * math.pi * (i + 0.5) / 5
        bolt(m, R * 0.38 * math.sin(t), y + R * 0.38 * math.cos(t), z1 + 0.34, 2, 0.15)


def oil_pan(m, f, kind):
    x0, x1, c = f.x0, f.x1, f.case
    y1 = 0.72
    if kind == "dry":
        m.box("trim", x0 + 0.3, 0.3, -c + 0.2, x1 - 0.3, y1, c - 0.2, M.brushed((150, 153, 160)), name="sump")
        P.tube(m, "trim", (x1 + 0.45, 0.9, -c + 0.2), (x1 + 0.45, 3.4, -c + 0.2), 0.52, BRIGHT, 10, "oil_tank", "bikeoiltank")
        P.tube(m, "trim", (x1 + 0.45, 3.4, -c + 0.2), (x1 + 0.45, 3.65, -c + 0.2), 0.3, RED, 8, "oil_cap", "bikeoilcap")
        m.rod("trim", (x1 - 0.4, 0.55, -c + 0.4), (x1 + 0.45, 0.95, -c + 0.2), 0.16, BLACK, "oil_line")
    else:
        mat = f.pan if kind == "stock" else fins((172, 175, 181), (112, 115, 121), 0.6)
        inset = 0.7 if kind == "stock" else 0.25
        m.box("trim", x0 + inset, 0.0, -c + 0.35, x1 - inset, y1, c - 0.35, mat, name="sump")
        bolt(m, (x0 + x1) / 2, -0.02, 0, 1, 0.24, BRASS)
    m.box("trim", x0 + 0.02, y1 - 0.06, -c + 0.02, x1 - 0.02, y1 + 0.06, c - 0.02, {"*": M.steel, "up": M.flat((40, 41, 45), 0.05)}, name="sump")
    P.tube(m, "trim", (x1 - 0.1, 1.45, f.case * 0.45), (x1 + 0.72, 1.45, f.case * 0.45), 0.55, {"stock": M.flat((226, 226, 220), 0.03), "deep": M.flat((40, 74, 150), 0.03), "dry": M.chrome}[kind], 8, "oil_filter", "bikefilter" + kind)


# ---------------------------------------------------------------- a motor across the frame

def hub(m, f=HUB):
    m.bend = f.bend
    y, r, (z0, z1), c = f.y, f.r, f.cans[0], f.colour
    P.tube(m, "trim", (0, y, z0), (0, y, z1), r, M.on(M.brushed(c, 0.06, edged=False), fins(c)), 16, "motor", "hubcan", r0=r - 0.35)
    P.roundel(m, "trim", (0, y, z0 + 1.0), 2, -1, r - 0.3, V.DARK, "motor_inside", "hubin")
    P.tube(m, "trim", (0, y, z1 - 0.2), (0, y, z1 + 0.4), r + 0.12, ALU, 16, "motor_end", "hubend")
    P.tube(m, "trim", (0, y, z1 + 0.4), (0, y, z1 + 0.6), 1.0, HV, 10, "motor_hub", "hubnose")
    P.tube(m, "trim", (0, y, z0 - 0.12), (0, y, z0 + 0.35), r + 0.12, ALU, 16, "motor_lip", "hublip", r0=r - 0.35)
    if f is HUB_DUAL:  # a band round its middle, where one winding ends and the other starts
        P.tube(m, "trim", (0, y, -0.45), (0, y, 0.25), r + 0.12, V.COPPER, 16, "motor_band", "hubband", r0=r - 0.05)
    h = 1.8 if f is HUB else 2.4
    top = f.box[0]
    m.box("trim", -2.3, 0, -h, 1.4, 1.0, h, ALU, name="motor_mount")
    m.box("trim", -2.4, 0.8, -h - 0.4, -1.2, top - 0.3, h + 0.4, ALU, name="motor_mount")
    m.box("trim", -2.2, top - 0.3, -f.box[1], 2.0, top, f.box[1], ALU, name="motor_shelf")


def hub_dual(m):
    hub(m, HUB_DUAL)


# ---------------------------------------------------------------- by themselves, for their icons

def show_barrels(m, kind):
    f = FAMILIES["parallel_twin"]
    with m.placed((0, 0, 0), (0, 0, 0), (0, -f.base, 0)):
        barrel(m, f, Bank(1, 0, 0, f.banks[0].deck, *([f.banks[0].hw, 1.3, 1.4, 0.8]), -f.h, f.h, f.zs), kind)


def show_reeds(m, c):
    with m.placed((0, 0, 90), (0, 0, 0), (0, 0.4, 0)):
        cage(m, c, 2.6)


# ---------------------------------------------------------------- which parts there are

def also(id, kind, fn):
    """What's made for a car's engines is made for a motorcycle's as well."""
    def made(m, what=None):
        if not isinstance(what, BikeFamily):
            return fn(m) if what is None else fn(m, what)
        return fn_bike(m, what)
    fn_bike = BIKE.get(id) or fn
    return made


BIKE = {"crank_" + k: (lambda m, f, a=a: crank(m, f, **a)) for k, a in E.CRANKS.items()}
BIKE |= {"pistons_" + k: (lambda m, f, k=k: pistons(m, f, k)) for k in ("cast", "high", "forged", "race")}
BIKE |= {"heads_" + k: (lambda m, f, k=k: heads(m, f, k)) for k in HEADS}
BIKE |= {"valves_" + k: (lambda m, f, a=a: valves(m, f, *a)) for k, a in E.VALVES.items()}
BIKE |= {"oil_pan_" + k: (lambda m, f, k=k: oil_pan(m, f, k)) for k in ("stock", "deep", "dry")}
BIKE |= {"flywheel_" + k: (lambda m, f, k=k: flywheel(m, f, k)) for k in ("heavy", "stock", "light")}
BIKE |= {"block_handmade": lambda m, f: block(m, f, True)}

FOUR = ("cam_", "valves_", "timing_", "covers_", "oil_pan_", "heads_four_valve")  # what a two-stroke has none of
FITS = {id: "bikes_cast" if id == "block_handmade" else "bikes_four" if id.startswith(FOUR) else "bikes" for id in E.PARTS
        if id.startswith(("crank_", "rods_", "pistons_", "gasket_", "heads_") + FOUR) and "diesel" not in id and id != "crank_eccentric" or id == "block_handmade"} | {k: "bikes" for k in E.PARTS if k.startswith("flywheel_")}
PARTS = {id: (E.PARTS[id][0] + "+" + fits, also(id, *E.PARTS[id])) for id, fits in FITS.items()}
PARTS |= {"block_" + f.id: ("one", lambda m, f=f: block(m, f)) for f in FAMILIES.values()}
PARTS |= {"block_hub_motor": ("one", hub), "block_hub_dual": ("one", hub_dual)}
PARTS |= {"barrels_" + k: ("bikes", lambda m, f=None, k=k: barrels(m, f, k) if f is not None else show_barrels(m, k)) for k in ("iron", "aluminum", "big", "plated")}
PARTS |= {"reeds_" + k: ("bikes_two", lambda m, f=None, c=c: reeds(m, f, c) if f is not None else show_reeds(m, c)) for k, c in REEDS.items()}
PARTS |= {id: (kind + "+bikes_motor", fn) for id, (kind, fn) in V.PARTS.items() if kind == "motor"}
