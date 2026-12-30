"""What a turbo's built from by hand, on an Engine Stand; and what goes between one and the engine: charge pipes, intercoolers and blow-off valves.

A turbo's zero is the middle of its core, with the shaft along z: the exhaust's end is at the back, and the end that squeezes the air in front. Its wheels
and what's round them are made for wheels of 50 mm, and the game makes them bigger or smaller from there (com.reiko.cars.custom.TurboShapes, which also has
where the openings are). An intercooler's zero is a radiator's, the middle of its foot, and it goes in front of that; and a valve's is the pipe it's on.

Charge pipes are bent in the game to go from one thing to the next, whatever's in the car: "skin" is what they're made of, as four squares to cut it from, and
"one" is how they look on the shelf."""
import math

import numpy as np

import mats as M
import parts as P
from custom_engine import BRASS, BRIGHT, GOLDEN, STEEL, TITAN, ringed
from custom_frames import bolt
from custom_mech import ALU, CAST, HOSE, IRON, cable, core, fins
from kit import noise

DARK = M.flat((24, 24, 27), 0.05, edged=False)
RUST = (134, 104, 82)
TANK = M.brushed((196, 199, 206))
CENTER = 0.98  # how far along the shaft the middle of a housing is (TurboShapes.MOUTH_Z, past the core's end)


def baked(c, k=0.06):
    """Iron that's been red hot more than once."""
    return M.on(M.flat(c, k), lambda F, rgba: rgba.__setitem__((..., slice(0, 3)), np.clip(rgba[..., :3] * (0.90 + 0.22 * noise(F.P, 3.0, 5))[..., None], 0, 255)))


# These are little things, and there'd be too few texels on them to tell what they are: so they're drawn three times as big, and made smaller again
# once they're painted (SMALL, in custom.py).
BIG = 3.0
SMALL = ("turbocore_", "turbobearings_", "turbinewheel_", "compwheel_", "turbinehousing_", "compcover_", "wastegate_", "blowoff_")


def up(p):
    return tuple(q * BIG for q in p) if np.ndim(p) else p * BIG


def tube(m, bone, a, b, r, mat, n=10, name="tube", share=None, r0=0.0):
    P.tube(m, bone, up(a), up(b), r * BIG, mat, n, name, share, r0 * BIG)


def lathe(m, bone, c, prof, n, mat, name="", start=0.0):
    P.lathe(m, bone, up(c), [up(p) for p in prof], n, mat, name, start)


def roundel(m, bone, c, ax, sign, r, mat, name="", share=None):
    P.roundel(m, bone, up(c), ax, sign, r * BIG, mat, name, share)


def box(m, bone, x0, y0, z0, x1, y1, z1, mat, **k):
    m.box(bone, *up((x0, y0, z0, x1, y1, z1)), mat, **k)


def rod(m, bone, a, b, r, mat, name="", square=True):
    m.rod(bone, up(a), up(b), up(r), mat, name, square)


def ring(m, bone, c, r0, r1, half, n, mat, axis=0, name="", share=None):
    m.ring(bone, up(c), r0 * BIG, r1 * BIG, half * BIG, n, mat, axis, name, share)


def panel(m, bone, pts, mat, out, name):
    m.panel(bone, [np.asarray(p, float) * BIG for p in pts], mat, out=out, name=name)


def stud(m, x, y, z, ax, r):
    bolt(m, x * BIG, y * BIG, z * BIG, ax, r * BIG)


def wire(m, pts, r, mat):
    cable(m, [up(p) for p in pts], r * BIG, mat)


# ---------------------------------------------------------------- the core

def turbocore(m, r=0.86, end=0.5, mat=IRON, twin=False, heavy=False):
    prof = [(-end, r), (-end + 0.14, r), (-end + 0.24, r * 0.58), (end - 0.24, r * 0.58), (end - 0.14, r * 0.92), (end, r * 0.92)]
    lathe(m, "trim", (0, 0, 0), prof, 12, mat, "turbo_core")
    for s, q in ((-1, r), (1, r * 0.92)):
        face = ringed((150, 153, 160) if s < 0 else (120, 104, 92), [(0.34, 0.42, 0.55), (0.62, 0.68, 0.8), (0.80, 0.92, 1.12)], 0.33, (20, 20, 22))
        roundel(m, "trim", (0, 0, s * end), 2, s, q * 0.98, face, "turbo_core")
        for i in range(6):
            a = math.radians(i * 60 + 30)
            stud(m, math.cos(a) * q * 0.82, math.sin(a) * q * 0.82, s * (end + 0.02), 2, 0.1)
    # oil in at the top, and out at the bottom; and the water that keeps it from cooking
    box(m, "trim", -0.24, r * 0.5, -0.22, 0.24, r * 0.92, 0.22, ALU, name="oil_feed")
    rod(m, "trim", (0, r * 0.9, 0), (0.1, r + 0.5, 0.1), 0.1, BRASS, "oil_feed", square=False)
    box(m, "trim", -0.32, -r * 0.98, -0.26, 0.32, -r * 0.5, 0.26, ALU, name="oil_drain")
    rod(m, "trim", (0, -r * 0.95, 0), (-0.1, -r - 0.5, 0), 0.2, HOSE, "oil_drain", square=False)
    for s in (-1, 1):
        rod(m, "trim", (s * r * 0.5, 0, 0), (s * r * 0.86, 0, 0), 0.15, M.flat((52, 92, 196) if s < 0 else (196, 52, 48), 0.03), "water_fitting", square=False)
    if heavy:
        for i in range(8):
            a = math.radians(i * 45)
            rod(m, "trim", (math.cos(a) * r * 0.55, math.sin(a) * r * 0.55, -end + 0.2), (math.cos(a) * r * 0.55, math.sin(a) * r * 0.55, end - 0.2), 0.08, mat, "core_rib")
    if twin:
        box(m, "trim", -0.3, 0.1, -0.24, -0.26 - r * 0.32, 0.5, 0.24, M.gold, name="tag")


# ---------------------------------------------------------------- what goes in it

def turbobearings(m, kind):
    c = {"journal": (196, 160, 92), "ball": (206, 209, 216), "ceramic": (38, 41, 50)}[kind]  # (silicon nitride is nearly black)
    for s in (-1, 1):
        if kind == "journal":
            ring(m, "trim", (0, 0, s * 0.42), 0.12, 0.27, 0.13, 10, M.brushed(c), 2, "bearing", "tj")
        else:
            ring(m, "trim", (0, 0, s * 0.42), 0.21, 0.28, 0.13, 10, BRIGHT, 2, "bearing", "tb")
            for i in range(7):
                a = math.radians(i * 360 / 7 + 12)
                x, y = math.cos(a) * 0.165, math.sin(a) * 0.165
                box(m, "trim", x - 0.05, y - 0.05, s * 0.42 - 0.14, x + 0.05, y + 0.05, s * 0.42 + 0.14, M.flat(c, 0.02), name="ball", share="ball" + kind)
    tube(m, "trim", (0, 0, -0.62), (0, 0, 0.62), 0.115, BRIGHT, 8, "turbo_shaft", "tshaft")


def bladed(m, s, z0, z1, mat, blades, base, mouth, hub, twist, splitters=False, back=None):
    """A wheel of blades from its back at z0 (`base` round) to its nose at z1 (`mouth` round); s is which way it looks."""
    back = back or mat
    lathe(m, "trim", (0, 0, 0), [(z0, base * 0.98), (z0 + s * 0.06, base * 0.96), (z0 + s * 0.16, base * 0.62), (z0 + (z1 - z0) * 0.55, hub * 1.35), (z1, hub)], 12, mat, "wheel_hub")
    roundel(m, "trim", (0, 0, z0), 2, -s, base * 0.98, back, "wheel_back")
    roundel(m, "trim", (0, 0, z1), 2, s, hub * 0.98, mat, "wheel_nose")
    n = blades * (2 if splitters else 1)
    shroud = lambda t: mouth + (base * 0.97 - mouth) * (1 - t) ** 2.6  # how far out its edge is, the way what's round it goes
    root = lambda t: hub + (base * 0.62 - hub) * (1 - t) ** 3.0
    for i in range(n):
        last = 0.70 if splitters and i % 2 else 0.97
        start = 2 * math.pi * i / n
        steps = [0.05, 0.3, 0.62, last] if last > 0.8 else [0.05, 0.36, last]
        at = lambda r, t: np.array([r * math.cos(start + twist * t ** 1.6), r * math.sin(start + twist * t ** 1.6), z0 + (z1 - z0) * t])
        for t0, t1 in zip(steps, steps[1:]):
            pts = [at(root(t0) * 0.96, t0), at(shroud(t0), t0), at(shroud(t1), t1), at(root(t1) * 0.96, t1)]
            out = np.cross(pts[2] - pts[0], pts[3] - pts[1])
            for w in (1, -1):
                panel(m, "trim", pts if w > 0 else pts[::-1], mat, out=out * w, name="blade")


def turbinewheel(m, kind):
    c = {"nickel": (120, 108, 98), "aluminide": (92, 98, 116), "highflow": (150, 136, 118)}[kind]
    bladed(m, 1, 0.56, 1.42, M.brushed(c), {"nickel": 11, "aluminide": 11, "highflow": 9}[kind], 0.70, 0.56 if kind != "highflow" else 0.61, 0.17, 0.7)
    tube(m, "trim", (0, 0, 1.42), (0, 0, 1.52), 0.12, STEEL, 6, "shaft_nut", "tnut")


def compwheel(m, kind):
    c = {"cast": (176, 179, 186), "billet": (222, 225, 231), "titanium": (150, 146, 158)}[kind]
    bladed(m, -1, -0.56, -1.40, M.brushed(c), {"cast": 6, "billet": 7, "titanium": 7}[kind], 0.72, {"cast": 0.52, "billet": 0.56, "titanium": 0.55}[kind], 0.15, 0.75, True)
    tube(m, "trim", (0, 0, -1.52), (0, 0, -1.40), 0.11, {"cast": STEEL, "billet": M.flat((196, 44, 40), 0.03), "titanium": M.flat((92, 60, 176), 0.03)}[kind], 6, "shaft_nut", "cnut")


# ---------------------------------------------------------------- what goes round that

def snail(m, z, mat, big, small, mid, from_, n=14, sides=7, name="volute", hand=1):
    """A pipe that goes once round the shaft and gets fatter all the way: from `small` to `big` round, its own middle `mid` out. It ends at angle `from_`
    (degrees), going the way `hand` says."""
    def section(k):
        t = k / n
        a = math.radians(from_) - hand * 2 * math.pi * (1 - t) * 0.94
        r = small + (big - small) * t
        c = mid - (big - r) * 0.35
        out = []
        for i in range(sides + 1):
            b = math.pi * (-0.62 + 1.24 * i / sides)
            q = c + r * math.cos(b)
            out.append(np.array([q * math.cos(a), q * math.sin(a), z + r * math.sin(b)]))
        return out, np.array([c * math.cos(a), c * math.sin(a), z])
    rings = [section(k) for k in range(n + 1)]
    for (p, pc), (q, qc) in zip(rings, rings[1:]):
        for i in range(sides):
            pts = [p[i], q[i], q[i + 1], p[i + 1]]
            panel(m, "trim", pts, mat, out=sum(pts) / 4 - (pc + qc) / 2, name=name)
    first, c = rings[0]
    panel(m, "trim", [first[0], first[2], first[sides - 2], first[sides]], mat, out=np.cross([0, 0, 1], c) * -hand, name=name)


def compcover(m, kind):
    c = {"plain": (178, 181, 188), "ported": (190, 193, 200), "mouth": (222, 225, 231)}[kind]
    mat = M.brushed(c) if kind != "plain" else M.flat(c, 0.09)
    z = -CENTER
    lathe(m, "trim", (0, 0, 0), [(-0.50, 0.98), (-0.62, 0.98), (-0.66, 0.90)], 12, mat, "cover_plate")
    snail(m, z, mat, 0.44, 0.17, 0.95, 180, hand=-1)
    # out at the top, on the engine's side
    tube(m, "trim", (-0.95, -0.05, z), (-0.95, 1.55, z), 0.43, mat, 10, "cover_outlet", "cout")
    ring(m, "trim", (-0.95, 1.44, z), 0.43, 0.49, 0.05, 10, mat, 1, "cover_bead", "cbead")
    # and in at the front
    mouth = {"plain": 0.58, "ported": 0.62, "mouth": 0.60}[kind]
    lathe(m, "trim", (0, 0, 0), [(z - 0.30, 0.86), (z - 0.46, mouth + 0.12), (z - 0.86, mouth + 0.12)], 12, mat, "cover_mouth")
    if kind == "mouth":
        lathe(m, "trim", (0, 0, 0), [(z - 0.86, mouth + 0.12), (z - 1.06, mouth + 0.22), (z - 1.16, mouth + 0.36), (z - 1.12, mouth + 0.12), (z - 0.7, mouth - 0.02)], 14, M.chrome, "trumpet")
    else:
        lathe(m, "trim", (0, 0, 0), [(z - 0.86, mouth + 0.12), (z - 0.86, mouth - 0.02), (z - 0.2, mouth - 0.02)], 12, mat, "cover_mouth")
    if kind == "ported":
        for i in range(8):
            a = 2 * math.pi * (i + 0.5) / 8
            q = mouth + 0.05
            box(m, "trim", q * math.cos(a) - 0.09, q * math.sin(a) - 0.09, z - 0.875, q * math.cos(a) + 0.09, q * math.sin(a) + 0.09, z - 0.84, DARK, name="port", share="port")
        ring(m, "trim", (0, 0, z - 0.66), mouth + 0.10, mouth + 0.17, 0.05, 12, M.flat((46, 96, 200), 0.03), 2, "cover_band", "cband")
    for i in range(6):
        a = math.radians(i * 60 + 10)
        stud(m, math.cos(a) * 0.9, math.sin(a) * 0.9, -0.66, 2, 0.09)


HOUSINGS = {"tight": (0.36, RUST, 0.94), "middling": (0.42, (146, 128, 112), 0.98), "open": (0.48, (126, 112, 104), 1.02), "huge": (0.58, (112, 92, 80), 1.08), "twin_scroll": (0.50, (156, 148, 142), 1.02)}


def turbinehousing(m, kind):
    big, c, mid = HOUSINGS[kind]
    mat = baked(c)
    z = CENTER
    lathe(m, "trim", (0, 0, 0), [(0.50, 0.94), (0.62, 0.94), (0.68, 0.86)], 12, mat, "housing_plate")
    if kind == "twin_scroll":
        snail(m, z - 0.20, mat, big * 0.78, 0.15, mid, 270, hand=-1)
        snail(m, z + 0.34, mat, big * 0.70, 0.13, mid, 270, hand=-1)
    else:
        snail(m, z, mat, big, 0.18, mid, 270, hand=-1)
    # the foot it stands on the manifold with, toward the engine
    y = -mid
    box(m, "trim", -1.25, y - big * 0.9, z - big * 0.95, 0.1, y + big * 0.9, z + big * 0.95, mat, name="housing_foot")
    box(m, "trim", -1.45, y - big * 1.25, z - big * 1.3, -1.25, y + big * 1.25, z + big * 1.3, M.brushed((150, 140, 130)), name="housing_flange")
    if kind == "twin_scroll":
        box(m, "trim", -1.47, y - 0.05, z - big, -1.44, y + 0.05, z + big, DARK, name="housing_flange")
        box(m, "trim", 0.62, -0.55, z - 0.1, 1.06, -0.15, z + 0.3, M.gold, name="tag")
    # out at the back
    q = 0.62 + (big - 0.42) * 0.6
    lathe(m, "trim", (0, 0, 0), [(z + 0.26, 0.90), (z + 0.44, q + 0.10), (z + 0.80, q + 0.10)], 12, mat, "housing_outlet")
    lathe(m, "trim", (0, 0, 0), [(z + 0.80, q + 0.24), (z + 0.92, q + 0.24), (z + 0.92, q - 0.02), (z + 0.3, q - 0.02)], 12, M.brushed((158, 150, 142)), "housing_outlet")
    lathe(m, "trim", (0, 0, 0), [(z + 0.80, q + 0.10), (z + 0.80, q + 0.24)], 12, mat, "housing_outlet")
    for i in range(5):
        a = math.radians(i * 72 + 20)
        stud(m, math.cos(a) * (q + 0.16), math.sin(a) * (q + 0.16), z + 0.93, 2, 0.08)


def wastegate(m, kind):
    if kind == "internal":
        ring(m, "trim", (1.42, 0.74, -0.15), 0.0, 0.40, 0.24, 12, GOLDEN, 2, "actuator", "act")
        tube(m, "trim", (1.42, 0.74, 0.05), (1.42, 0.74, 0.18), 0.43, GOLDEN, 12, "actuator", "act2")
        tube(m, "trim", (1.42, 0.74, -0.52), (1.42, 0.74, -0.38), 0.12, BRASS, 6, "nipple", "nip")
        rod(m, "trim", (1.42, 0.74, 0.1), (1.42, 0.74, 1.35), 0.06, STEEL, "actuator_rod")
        box(m, "trim", 0.8, 0.62, 1.25, 1.5, 0.84, 1.42, STEEL, name="gate_arm")
        box(m, "trim", 0.7, 0.2, 0.62, 1.2, 0.95, 0.72, IRON, name="bracket")
        return
    r, c, h = {"external": (0.42, (52, 92, 196), 1.0), "race": (0.60, (150, 38, 44), 1.3)}[kind]
    x, y, z = 0.62, 1.16, CENTER + 0.12
    tube(m, "trim", (x, y - 0.5, z), (x, y + 0.2, z), r * 0.72, M.brushed((158, 150, 142)), 10, "gate_neck", "gneck" + kind)
    ring(m, "trim", (x, y + 0.2, z), r * 0.7, r * 1.05, 0.07, 12, BRIGHT, 1, "gate_band", "gband" + kind)
    tube(m, "trim", (x, y + 0.27, z), (x, y + 0.27 + h * 0.45, z), r * 0.92, M.on(M.brushed((190, 193, 200)), fins((190, 193, 200), size=0.7)), 12, "gate_body", "gbody" + kind)
    tube(m, "trim", (x, y + 0.27 + h * 0.45, z), (x, y + 0.27 + h * 0.75, z), r, M.brushed(c), 12, "gate_cap", "gcap" + kind)
    tube(m, "trim", (x, y + 0.27 + h * 0.75, z), (x, y + 0.36 + h * 0.75, z), r * 0.4, BRIGHT, 8, "gate_cap", "gnut" + kind)
    # what it lets by goes back in the exhaust; or, off a race one, straight out
    end = (x + 1.0, y - 0.3, z + 0.6) if kind == "external" else (x + 1.15, y + 1.1, z + 0.5)
    rod(m, "trim", (x + r * 0.5, y + 0.45, z), (x + r * 0.5 + 0.5, y + 0.45, z + 0.15), r * 0.5, TITAN if kind == "race" else M.brushed((158, 150, 142)), "gate_pipe", square=False)
    rod(m, "trim", (x + r * 0.5 + 0.42, y + 0.45, z + 0.12), end, r * 0.5, TITAN if kind == "race" else M.brushed((158, 150, 142)), "gate_pipe", square=False)
    tube(m, "trim", (x + r * 0.98, y + 0.3 + h * 0.6, z), (x + r * 1.35, y + 0.3 + h * 0.6, z), 0.09, BRASS, 6, "nipple", "gnip")


# ---------------------------------------------------------------- the pipes

PIPES = {"rubber": dict(c=(34, 34, 38)), "steel": dict(c=(150, 152, 158)), "aluminum": dict(c=(214, 217, 223)), "titanium": dict(c=(186, 180, 176))}
CLAMP = M.on(M.brushed((206, 209, 216)), M.slats((206, 209, 216), (96, 98, 104), 0.32, 0.12))


def skin_of(kind):
    """What pipes of that sort are made of: the pipe, the hoses that join it up, their clamps, and what its welds look like."""
    c = PIPES[kind]["c"]
    if kind == "rubber":
        wrapped = M.on(M.flat(c, 0.06, edged=False), M.slats((44, 44, 49), (30, 30, 33), 0.5, 0.2))
        return wrapped, M.flat((40, 40, 45), 0.05, edged=False), CLAMP, wrapped
    hose = {"steel": (30, 31, 35), "aluminum": (44, 92, 196), "titanium": (28, 28, 32)}[kind]
    metal = M.brushed(c, 0.06, edged=False)

    def weld(F, rgba):
        z = F.P[..., 2] - 15.0  # (along the pipe, 0 to 4: the weld's in the middle)
        off = np.abs(z - 2.0)
        if kind == "titanium":
            for a, b, q in ((0.35, 0.8, (222, 190, 96)), (0.8, 1.15, (176, 92, 150)), (1.15, 1.5, (72, 92, 200)), (1.5, 1.9, (112, 176, 214))):
                on = (off >= a) & (off < b)
                rgba[on, :3] = rgba[on, :3] * 0.25 + np.array(q) * 0.75
        else:
            rgba[off < 1.2, :3] = rgba[off < 1.2, :3] * 0.8 + np.array((120, 104, 84)) * 0.2
        bead = off < 0.35
        scale = 0.78 + 0.3 * (np.mod(F.P[..., 0] * 3.2, 1.0) > 0.5)
        rgba[bead, :3] = np.clip(np.array(c) * scale[bead][:, None], 0, 255)
    return metal, M.on(M.flat(hose, 0.04, edged=False), M.slats(np.array(hose) * 1.12, hose, 0.6, 0.3)), CLAMP, M.on(metal, weld)


def chargepipe(m, what, kind):
    pipe, hose, clamp, weld = skin_of(kind)
    if what == "skin":
        for i, mat in enumerate((pipe, hose, clamp, weld)):
            m.box("trim", 0, -0.2, i * 5.0, 3.2, 0, i * 5.0 + 4.0, mat, name="skin", only=["up"], shades=False)
        return
    # on the shelf: a bend with a hose at each end, and a straight bit leaning on it
    r = 0.62
    way = [(-3.2, 0.7, 1.6), (-3.2, 0.7, -0.6), (-2.4, 0.9, -1.9), (-0.9, 1.3, -2.4), (1.4, 1.9, -2.2)]
    for a, b in zip(way, way[1:]):
        m.rod("trim", a, b, r, pipe, "pipe", square=False)
    for a, b in ((way[0], way[1]), (way[-1], way[-2])):
        a, b = np.array(a), np.array(b)
        d = (b - a) / np.linalg.norm(b - a)
        m.rod("trim", a - d * 0.7, a + d * 0.7, r + 0.14, hose, "hose", square=False)
        for q in (-0.5, 0.4):
            m.rod("trim", a + d * q, a + d * (q + 0.2), r + 0.2, clamp, "clamp", square=False)
    m.rod("trim", (0.2, 0.62, 2.0), (3.4, 0.62, -0.6), r, pipe, "pipe", square=False)
    if kind != "rubber":
        d = np.array((3.2, 0, -2.6)) / 4.12
        a = np.array((1.5, 0.62, 0.95))
        for q, c in ((-0.55, (112, 176, 214)), (-0.3, (176, 92, 150)), (0.0, tuple(int(v * 0.86) for v in PIPES[kind]["c"])), (0.3, (222, 190, 96))) if kind == "titanium" else ((0.0, tuple(int(v * 0.8) for v in PIPES[kind]["c"])),):
            m.rod("trim", a + d * q, a + d * (q + 0.24), r + 0.03, M.flat(c, 0.05, edged=False), "weld", square=False)


# ---------------------------------------------------------------- the intercoolers

FINNED = core((176, 179, 186), (84, 87, 94))


def cooled(m, w, y0, y1, tank=1.0, mat=TANK, front=FINNED, name=None, ports=0.8, z0=-2.4, z1=-1.1, bars=0):
    """A core `w` either way from the middle, with a tank on each end; its back stays where it is, and the game makes it thicker from there."""
    m.box("trim", -w, y0, z0, w, y1, z1, {"*": mat, "north": front, "south": front}, name="intercooler")
    for i in range(bars):
        y = y0 + (y1 - y0) * (i + 1) / (bars + 1)
        m.box("trim", -w, y - 0.09, z0 - 0.05, w, y + 0.09, z1 + 0.05, mat, name="intercooler_bar", share="ibar")
    for s in (-1, 1):
        a, b = sorted((s * w, s * (w + tank * 0.6)))
        m.box("trim", a, y0 - 0.1, z0 - 0.08, b, y1 + 0.1, z1 + 0.08, mat, name="intercooler_tank", share="itank")
        a, b = sorted((s * (w + tank * 0.6), s * (w + tank * 0.85)))
        m.box("trim", a, y0 + 0.1, z0 + 0.12, b, y0 + (y1 - y0) * 0.72, z1 - 0.12, mat, name="intercooler_tank", share="itank2")
        P.tube(m, "trim", (s * (w + tank * 0.5), y0 + ports, (z0 + z1) / 2), (s * (w + tank + 0.35), y0 + ports, (z0 + z1) / 2), 0.46, mat, 10, "intercooler_port", "iport")
    if name:
        m.box("trim", -w * 0.62, (y0 + y1) / 2 - 1.1, z0 - 0.09, w * 0.62, (y0 + y1) / 2 + 1.1, z0 - 0.06, M.on(M.flat(name[1], 0.02, edged=False), M.letters(name[0], name[2])), name="stencil", only=["north"])


def intercooler_side(m):
    m.box("trim", 7.0, 0.1, -2.4, 9.5, 3.4, -1.1, {"*": TANK, "north": FINNED, "south": FINNED}, name="intercooler")
    for y0, y1 in ((-0.35, 0.1), (3.4, 3.85)):
        m.box("trim", 6.9, y0, -2.46, 9.6, y1, -1.04, TANK, name="intercooler_tank")
    P.tube(m, "trim", (7.5, 2.7, -1.2), (7.5, 2.7, -0.6), 0.44, TANK, 10, "intercooler_port", "isp")
    P.tube(m, "trim", (9.0, 0.8, -1.2), (9.0, 0.8, -0.6), 0.44, TANK, 10, "intercooler_port", "isp")
    m.box("trim", 6.5, 1.0, -1.9, 7.0, 1.4, -1.5, M.black, name="bracket")


def intercooler_front(m):
    cooled(m, 5.0, 0.0, 3.3, bars=2)


def intercooler_race(m):
    cooled(m, 5.7, -0.2, 4.9, mat=M.brushed((222, 225, 231)), bars=3, name=("BOOST", (24, 24, 27), (226, 38, 40)), ports=1.0)


def intercooler_truck(m):
    cooled(m, 7.5, -5.4, 5.7, tank=1.1, mat=M.brushed((190, 193, 200)), bars=5, ports=10.0)


def intercooler_water(m, what=None):
    red, blue = M.flat((196, 48, 44), 0.03), M.flat((48, 88, 196), 0.03)
    if what == "front":  # the little radiator the water goes round by, and its pump
        m.box("trim", -4.4, 0.3, -2.0, 4.4, 2.3, -1.4, {"*": M.black, "north": core((150, 153, 160), (66, 68, 74))}, name="heat_exchanger")
        for s, c in ((-1, blue), (1, red)):
            m.box("trim", s * 4.7 - 0.3, 0.2, -2.05, s * 4.7 + 0.3, 2.4, -1.35, TANK, name="heat_exchanger")
            m.rod("trim", (s * 4.7, 0.5, -1.4), (s * 5.6, 0.2, 1.2), 0.22, c, "water_hose", square=False)
        P.tube(m, "trim", (-5.6, 0.2, 1.0), (-5.6, 0.2, 2.4), 0.5, M.black, 10, "water_pump", "wpump")
        return
    m.box("trim", -0.85, 0.0, -1.7, 0.85, 1.7, 1.7, {"*": M.brushed((206, 209, 216)), "west": M.on(M.brushed((206, 209, 216)), M.slats((206, 209, 216), (120, 123, 130), 0.55, 0.2))}, name="water_cooler")
    m.box("trim", -0.95, 0.2, -1.95, 0.95, 1.5, -1.7, TANK, name="water_cooler")
    m.box("trim", -0.95, 0.2, 1.7, 0.95, 1.5, 1.95, TANK, name="water_cooler")
    P.tube(m, "trim", (0, 0.9, -2.35), (0, 0.9, -1.9), 0.46, TANK, 10, "water_cooler_port", "wport")
    P.tube(m, "trim", (0.9 - 0.4, 1.6, 0.4), (0.9 - 0.4, 2.1, 0.4), 0.46, TANK, 10, "water_cooler_port", "wport2")
    for z, c in ((-0.9, blue), (1.1, red)):
        m.rod("trim", (-0.8, 0.5, z), (-1.35, 0.5, z), 0.2, c, "water_fitting", square=False)
        cable(m, [(-1.3, 0.5, z), (-1.7, -0.2, z - 1.0), (-1.5, -0.9, z - 2.4)], 0.18, HOSE)


# ---------------------------------------------------------------- blow-off valves: zero is on top of the pipe it's on

def blowoff(m, kind):
    tube(m, "trim", (0, -0.2, 0), (0, 0.3, 0), 0.26, ALU, 8, "valve_foot", "vfoot")
    ring(m, "trim", (0, 0.32, 0), 0.0, 0.42, 0.06, 10, BRIGHT, 1, "valve_flange", "vflange")
    if kind == "recirculating":
        black = M.flat((36, 36, 40), 0.05)
        tube(m, "trim", (0, 0.36, 0), (0, 1.0, 0), 0.42, black, 10, "valve", "vrec")
        tube(m, "trim", (0, 1.0, 0), (0, 1.12, 0), 0.46, black, 10, "valve", "vrec2")
        rod(m, "trim", (0.3, 0.66, 0), (1.05, 0.66, 0), 0.24, black, "valve_hose", square=False)
        rod(m, "trim", (0.95, 0.66, 0), (1.5, 0.5, 0.9), 0.24, HOSE, "valve_hose", square=False)
    elif kind == "vented":
        tube(m, "trim", (0, 0.36, 0), (0, 0.86, 0), 0.40, M.brushed((222, 225, 231)), 12, "valve", "vv")
        tube(m, "trim", (0, 0.86, 0), (0, 1.32, 0), 0.47, M.brushed((206, 40, 44)), 12, "valve_cap", "vv2")
        tube(m, "trim", (0, 1.32, 0), (0, 1.42, 0), 0.16, BRASS, 8, "valve_nut", "vv3")
        rod(m, "trim", (0.3, 0.6, 0), (0.75, 0.6, 0), 0.24, BRIGHT, "valve_horn", square=False)
        rod(m, "trim", (0.75, 0.6, 0), (0.95, 0.6, 0), 0.34, BRIGHT, "valve_horn", square=False)
        box(m, "trim", 0.94, 0.4, -0.2, 0.97, 0.8, 0.2, DARK, name="valve_horn")
    else:
        tube(m, "trim", (0, 0.36, 0), (0, 1.02, 0), 0.44, M.brushed((60, 62, 70)), 12, "valve", "va")
        tube(m, "trim", (0, 1.02, 0), (0, 1.24, 0), 0.48, M.flat((230, 150, 40), 0.03), 12, "valve_cap", "va2")
        box(m, "trim", -0.95, 0.4, -0.3, -0.4, 0.95, 0.3, M.on(M.black, M.dots((236, 60, 44), [(0.5, 0.5)], 0.2)), name="valve_solenoid")
        wire(m, [(-0.7, 0.95, 0), (-0.9, 1.4, 0.4), (-1.3, 0.9, 1.0)], 0.07, M.flat((230, 60, 50), 0.03, edged=False))
        rod(m, "trim", (0.3, 0.7, 0), (0.9, 0.7, 0.3), 0.26, TITAN, "valve_pipe", square=False)
        rod(m, "trim", (0.85, 0.7, 0.27), (1.3, 1.1, 0.9), 0.26, TITAN, "valve_pipe", square=False)


# ---------------------------------------------------------------- which parts there are

PIPED = {"one": None, "skin": "skin"}
WATER = {"one": None, "front": "front"}

PARTS = {"turbocore_single": ("one", lambda m: turbocore(m)), "turbocore_twin": ("one", lambda m: turbocore(m, r=0.74, mat=ALU, twin=True)),
         "turbocore_heavy": ("one", lambda m: turbocore(m, r=1.12, end=0.8, mat=CAST, heavy=True))}
PARTS |= {"turbobearings_" + k: ("one", lambda m, k=k: turbobearings(m, k)) for k in ("journal", "ball", "ceramic")}
PARTS |= {"turbinewheel_" + k: ("one", lambda m, k=k: turbinewheel(m, k)) for k in ("nickel", "aluminide", "highflow")}
PARTS |= {"compwheel_" + k: ("one", lambda m, k=k: compwheel(m, k)) for k in ("cast", "billet", "titanium")}
PARTS |= {"turbinehousing_" + k: ("one", lambda m, k=k: turbinehousing(m, k)) for k in HOUSINGS}
PARTS |= {"compcover_" + k: ("one", lambda m, k=k: compcover(m, k)) for k in ("plain", "ported", "mouth")}
PARTS |= {"wastegate_" + k: ("one", lambda m, k=k: wastegate(m, k)) for k in ("internal", "external", "race")}
PARTS |= {"chargepipe_" + k: ("piped", lambda m, what=None, k=k: chargepipe(m, what, k)) for k in PIPES}
PARTS |= {"intercooler_" + k: ("one", globals()["intercooler_" + k]) for k in ("side", "front", "race", "truck")} | {"intercooler_water": ("water", intercooler_water)}
PARTS |= {"blowoff_" + k: ("one", lambda m, k=k: blowoff(m, k)) for k in ("recirculating", "vented", "antilag")}

# How high each core is on the stand, how far out its sides and its back are (from its middle), as custom_mech.ENGINES has engines.
SIZES = {"turbocore_single": (1.6, 1.6, 2.7, 0), "turbocore_twin": (1.6, 1.6, 4.4, 0), "turbocore_heavy": (2.4, 2.4, 3.8, 0)}
