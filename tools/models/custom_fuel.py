"""Fuel systems built up by hand: carburetors and fuel injection with what goes in them, pumps, fuel lines, and tanks welded to size.

An intake's zero is the middle of the top of the engine, as custom_mech.py's have it; a pump's is its place on the frame, with the fuel going in at the front.
What's in them is made about a zero of its own, and the game puts one at each barrel, each cylinder or each end of a rail, and makes what's cut to a size bigger
or smaller from there (com.reiko.cars.custom.FuelShapes, which has all of the same numbers). "one" is a whole one, for the shelf.

A tank is made as big as one comes, and the game stretches it between its edges; "baffle" is the row of welds that one behind it shows on the outside. Fuel lines
are bent in the game, as charge pipes are, from "skin"."""
import math

import numpy as np

import custom_turbo as T
import mats as M
import parts as P
from custom_engine import BRASS, BRIGHT, GOLDEN, STEEL, ringed
from custom_mech import ALU, HOSE, cable, fins
from custom_turbo import box, lathe, panel, ring, rod, roundel, stud, tube, wire

SMALL = ("carb_", "throats_", "floatbowl_", "jets_", "squirter_", "airhorn_", "injection_", "throttle_", "injector_", "fuelrail_", "regulator_", "pumpbody_", "pumprotor_", "pumpmotor_", "strainer_")

DARK = M.flat((24, 24, 27), 0.05, edged=False)
ZINC = M.flat((190, 176, 132), 0.07)  # (what carburetors are plated with goes this yellow)
GRAPHITE = M.flat((74, 77, 84), 0.07)
PLUG = M.flat((44, 46, 52), 0.05)
RED, BLUE = M.brushed((196, 44, 44)), M.brushed((48, 88, 200))


# ---------------------------------------------------------------- carburetors: where each has its barrels, how big it is each way round them, and how high

CARBS = {"single": dict(barrels=[(0, 0)], x=0.85, z=0.9, base=1.4, high=1.5), "double": dict(barrels=[(-0.72, 0), (0.72, 0)], x=1.45, z=0.9, base=1.5, high=1.6),
         "four": dict(barrels=[(-0.72, -0.75), (0.72, -0.75), (-0.72, 0.75), (0.72, 0.75)], x=1.45, z=1.6, base=2.4, high=1.7),
         "sixpack": dict(barrels=[(q * 0.68, z) for z in (-2.35, 0, 2.35) for q in (-1, 1)], x=1.35, z=0.8, base=3.5, high=1.7)}


def block(m, x, z, y0, y1, at=(0, 0), mat=ZINC):
    """The body of one, `x` and `z` either way from its middle."""
    a, b = at
    box(m, "trim", a - x + 0.1, y0, b - z + 0.1, a + x - 0.1, y1 - 0.28, b + z - 0.1, mat, name="carb_body")
    box(m, "trim", a - x, y0, b - z, a + x, y0 + 0.16, b + z, mat, name="carb_foot")
    box(m, "trim", a - x, y1 - 0.30, b - z, a + x, y1 - 0.02, b + z, mat, name="carb_top")
    for s in (-1, 1):
        for t in (-1, 1):
            stud(m, a + s * (x - 0.14), y0 + 0.18, b + t * (z - 0.14), 1, 0.08)


def hole(m, x, y, z, r=0.56):
    roundel(m, "trim", (x, y, z), 1, 1, r, ringed((150, 142, 112), [(0.86, 0.98, 0.7)], 0.80, (14, 14, 16)), "carb_hole", "carbhole%s" % r)


def carb(m, what, kind):
    if kind == "each":
        return carb_each(m, what)
    c = CARBS[kind]
    box(m, "trim", -1.75, 0, -c["base"], 1.75, 0.42, c["base"], ALU, name="intake_manifold")
    for z in (-c["base"] + 0.3, c["base"] - 0.3):
        for s in (-1, 1):
            stud(m, s * 1.5, 0.44, z, 1, 0.13)
    for z in (-2.35, 0, 2.35) if kind == "sixpack" else (0,):
        block(m, c["x"], c["z"], 0.42, c["high"], (0, z))
        # the arm that opens it all, and the rod it's on
        rod(m, "trim", (-c["x"] - 0.2, 0.72, z), (c["x"] + 0.12, 0.72, z), 0.07, STEEL, "throttle_shaft", square=False)
        box(m, "trim", -c["x"] - 0.26, 0.5, z - 0.10, -c["x"] - 0.16, 1.15, z + 0.22, GOLDEN, name="throttle_arm")
    if kind == "sixpack":
        rod(m, "trim", (-c["x"] - 0.24, 1.1, -2.35), (-c["x"] - 0.24, 1.1, 2.5), 0.05, STEEL, "linkage", square=False)
    for x, z in c["barrels"]:
        hole(m, x, c["high"] + 0.005, z)


def unit(m, x=0.0, z=0.0, throttle=False, mat=ZINC):
    """One for one cylinder: a carburetor, or only a throttle."""
    box(m, "trim", x - 0.62, 0, z - 0.60, x + 0.62, 0.14, z + 0.60, ALU, name="intake_flange")
    tube(m, "trim", (x, 0.12, z), (x, 0.60, z), 0.44, ALU, 10, "runner", "urun")
    if throttle:
        tube(m, "trim", (x, 0.60, z), (x, 1.42, z), 0.50, M.brushed((206, 209, 216)), 12, "throttle_barrel", "ubar")
        ring(m, "trim", (x, 0.66, z), 0.44, 0.58, 0.07, 12, GOLDEN, 1, "band", "uband")
        box(m, "trim", x - 0.30, 0.86, z - 0.58, x + 0.30, 1.14, z + 0.58, M.brushed((206, 209, 216)), name="throttle_boss")
    else:
        block(m, 0.58, 0.56, 0.56, 1.62, (x, z))
    hole(m, x, 1.43 if throttle else 1.605, z, 0.46)


def carb_each(m, what, throttle=False):
    """"one" for the shelf; and in the game a "unit" for each cylinder, with a "base" that's as long as they are in a row."""
    if what == "unit":
        return unit(m, throttle=throttle)
    if what == "base":
        rod(m, "trim", (0, 0.84 if throttle else 0.94, -3.1), (0, 0.84 if throttle else 0.94, 3.1), 0.07, STEEL, "throttle_shaft", square=False)
        box(m, "trim", -0.22, 0.62, -0.62, -0.10, 1.35, -0.50, GOLDEN, name="throttle_arm")
        return
    for z in (-2.4, -0.8, 0.8, 2.4):
        unit(m, 0, z, throttle)
    carb_each(m, "base", throttle)


def throats(m, kind):
    """Zero's on top of the body, over its hole: the way in, which narrows, and what the fuel comes out of. Made 34 mm across."""
    c = {"cast": (176, 166, 132), "annular": (196, 184, 150), "knife": (214, 217, 224)}[kind]
    mat = M.flat(c, 0.06) if kind != "knife" else M.brushed(c)
    lathe_up(m, [(0.0, 0.52), (0.34, 0.52), (0.40, 0.47), (0.26, 0.40), (0.03, 0.31)], mat, "throat")
    roundel(m, "trim", (0, 0.035, 0), 1, 1, 0.31, M.void, "throat", "thvoid")
    arm = {"cast": 0.055, "annular": 0.05, "knife": 0.025}[kind]
    a, b, k = {"cast": (0.05, 0.11, BRASS), "annular": (0.09, 0.17, M.flat((202, 138, 82), 0.05)), "knife": (0.05, 0.085, M.gold)}[kind]
    box(m, "trim", -0.44, 0.20, -arm, 0.0, 0.29, arm, k if kind != "annular" else mat, name="booster_arm")
    ring(m, "trim", (0, 0.22, 0), a, b, 0.09, 10, k, 1, "booster", "boost" + kind)


def lathe_up(m, prof, mat, name, n=14, at=(0, 0, 0)):
    """What's turned about something upright: how high, and how wide there."""
    x, y, z = at
    for (y0, r0), (y1, r1) in zip(prof, prof[1:]):
        for i in range(n):
            a0, a1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n
            spot = lambda r, a, h: np.array([x + r * math.cos(a), y + h, z + r * math.sin(a)])
            pts = [spot(r0, a0, y0), spot(r1, a0, y1), spot(r1, a1, y1), spot(r0, a1, y0)]
            mid = (a0 + a1) / 2
            up = r0 - r1
            out = np.array([math.cos(mid) * (y1 - y0), up, math.sin(mid) * (y1 - y0)])  # (outside on the way up, and inside on the way down)
            panel(m, "trim", pts, mat, out=out, name=name)


def turned(m, prof, mat, name, n=14, at=(0, 0, 0)):
    """The same, about something that looks forward: how far back, and how wide there."""
    x, y, z = at
    lathe(m, "trim", (x, y, z), prof, n, mat, name)


# ---------------------------------------------------------------- what goes on one: zero is on the body's face, which looks forward ("one") or to the left ("side")

def sideways(fn):
    """Made looking forward, and turned to look left if it's asked to."""
    def made(m, what, kind):
        if what == "side":
            with m.placed((0, 90, 0), (0, 0, 0)):
                fn(m, kind)
        else:
            fn(m, kind)
    return made


def floatbowl(m, kind):
    if kind == "brass":
        box(m, "trim", -0.60, 0.0, -0.52, 0.60, 0.70, 0, M.flat((206, 176, 104), 0.06), name="float_bowl")
        box(m, "trim", -0.68, 0.62, -0.60, 0.68, 0.78, 0, M.flat((206, 176, 104), 0.06), name="float_bowl")
    elif kind == "center":
        box(m, "trim", -0.72, 0.0, -0.54, 0.72, 0.76, 0, M.brushed((198, 201, 208)), name="float_bowl")
        roundel(m, "trim", (0, 0.40, -0.545), 2, -1, 0.24, ringed((120, 200, 210), [(0.80, 0.98, 0.45)], 0.0, (30, 40, 44)), "sight_glass", "sight")
    else:
        box(m, "trim", -0.76, 0.0, -0.54, 0.76, 0.80, 0, RED, name="float_bowl")
        for s in (-1, 1):
            tube(m, "trim", (s * 0.40, 0.78, -0.28), (s * 0.40, 1.02, -0.28), 0.12, BRIGHT, 8, "needle_valve", "needle")
        box(m, "trim", -0.52, 0.22, -0.56, 0.52, 0.56, -0.535, M.on(M.flat((24, 24, 27), 0.02, edged=False), M.letters("RACE", (240, 240, 240))), name="stencil", only=["north"])
    rod(m, "trim", (0.52, 0.55, -0.27), (0.98, 0.55, -0.27), 0.10, BRASS if kind != "race" else BLUE, "fuel_fitting", square=False)
    for s in (-1, 1):
        stud(m, s * 0.48, 0.14, -0.55, 2, 0.07)


def jets(m, kind):
    for x, r in ((-0.40, 0.14), (0.0, 0.19), (0.40, 0.14)):
        tube(m, "trim", (x, 0.30, -0.30), (x, 0.30, 0.0), r, BRASS if kind == "brass" else M.gold, 8, "jet", "jet%s%s" % (r, kind))
        roundel(m, "trim", (x, 0.30, -0.305), 2, -1, r * 0.95, ringed((226, 190, 104), [], 0.45, (40, 26, 10)), "jet", "jetend%s" % r)
        if kind == "emulsion":
            tube(m, "trim", (x, 0.44, -0.12), (x, 0.92, -0.12), 0.075, M.on(M.brushed((222, 190, 110)), M.slats((222, 190, 110), (90, 64, 20), 0.12, 0.05)), 6, "emulsion_tube", "emul")


def squirter(m, kind):
    if kind == "diaphragm":
        tube(m, "trim", (0, 0.18, -0.26), (0, 0.18, 0.0), 0.25, ZINC, 10, "squirter", "sqd")
        ring(m, "trim", (0, 0.18, -0.13), 0.24, 0.30, 0.03, 10, M.flat((150, 52, 40), 0.03), 2, "diaphragm", "sqr")
    else:
        for x in (0,) if kind == "piston" else (-0.26, 0.26):
            tube(m, "trim", (x, -0.10, -0.16), (x, 0.42, -0.16), 0.13, BRIGHT if kind == "double" else BRASS, 8, "squirter", "sqp" + kind)
            tube(m, "trim", (x, 0.42, -0.16), (x, 0.66, -0.16), 0.04, STEEL, 6, "squirter_rod", "sqrod")
    box(m, "trim", -0.34, 0.60 if kind != "diaphragm" else 0.36, -0.24, 0.42, 0.68 if kind != "diaphragm" else 0.44, -0.10, GOLDEN, name="squirter_lever")


# ---------------------------------------------------------------- what they breathe through: zero is on top of a barrel ("one"), or at the front of a throttle that looks forward ("front")

def horn(m, tall, what, mat, lip):
    prof = [(0.0, 0.56), (tall * 0.55, 0.60), (tall * 0.84, 0.72), (tall - 0.05, lip), (tall, lip - 0.05), (tall * 0.86, 0.62), (tall * 0.45, 0.47)]
    if what == "front":
        turned(m, [(-q, r) for q, r in prof], mat, "air_horn", 12)
        roundel(m, "trim", (0, 0, -tall * 0.45), 2, -1, 0.47, M.void, "air_horn", "hornvoid")
    else:
        lathe_up(m, prof, mat, "air_horn", 12)
        roundel(m, "trim", (0, tall * 0.45, 0), 1, 1, 0.47, M.void, "air_horn", "hornvoid")


def airhorn_short(m, what):
    horn(m, 1.0, what, M.brushed((216, 219, 226)), 0.86)


def airhorn_long(m, what):
    horn(m, 2.2, what, M.brushed((206, 209, 216)), 0.84)


PAPER = fins((226, 224, 214), (150, 148, 140), 0.36)


def airhorn_cleaner(m, what):
    if what == "sock":  # a little one each
        tube(m, "trim", (0, 0, 0), (0, 0.78, 0), 0.70, PAPER, 10, "air_cleaner", "sockf")
        tube(m, "trim", (0, 0.78, 0), (0, 0.9, 0), 0.74, BRIGHT, 10, "air_cleaner", "sockt")
    elif what == "front":  # a cone on the end of the throttle
        turned(m, [(0.0, 0.62), (-0.28, 0.66), (-0.30, 0.98), (-1.35, 0.78)], M.on(M.flat((190, 34, 34), 0.05, edged=False), fins((196, 40, 38), size=0.3)), "cone_filter", 12)
        tube(m, "trim", (0, 0, -1.43), (0, 0, -1.33), 0.78, BRIGHT, 12, "cone_filter", "conecap")
    else:  # one round one over everything
        tube(m, "trim", (0, 0.10, 0), (0, 0.72, 0), 2.30, PAPER, 18, "air_cleaner", "aircleaner")
        tube(m, "trim", (0, 0.0, 0), (0, 0.12, 0), 2.45, GRAPHITE, 18, "air_cleaner", "aircleanerfoot")
        lathe_up(m, [(0.72, 2.45), (0.80, 2.45), (0.86, 2.2), (0.90, 0.3)], M.chrome, "air_cleaner", 18)
        tube(m, "trim", (0, 0.86, 0), (0, 1.02, 0), 0.22, M.chrome, 8, "wing_nut", "wing")
        box(m, "trim", -0.42, 0.94, -0.06, 0.42, 1.10, 0.06, M.chrome, name="wing_nut")


def airhorn_scoop(m, what):
    red = M.brushed((206, 210, 218))
    if what == "front":
        turned(m, [(0.0, 0.60), (-0.4, 0.64), (-1.1, 0.98), (-1.6, 1.02), (-1.55, 0.92), (-0.8, 0.6)], red, "scoop", 12)
        roundel(m, "trim", (0, 0, -0.8), 2, -1, 0.6, M.void, "scoop", "scvoid")
        return
    box(m, "trim", -1.55, 0.0, -1.75, 1.55, 0.35, 1.75, red, name="scoop_foot")
    side = [(-1.75, 0.35), (-1.45, 1.1), (-2.5, 1.25), (-2.5, 2.9), (0.4, 2.7), (1.75, 1.5), (1.75, 0.35)]
    for s in (-1, 1):
        panel(m, "trim", [(s * 1.5, y, z) for z, y in ((-1.45, 1.1), (-1.75, 0.35), (1.75, 0.35), (1.75, 1.5))], red, out=(s, 0, 0), name="scoop")
        panel(m, "trim", [(s * 1.5, y, z) for z, y in ((-1.45, 1.1), (1.75, 1.5), (0.4, 2.7), (-2.5, 2.9))], red, out=(s, 0, 0), name="scoop")
        panel(m, "trim", [(s * 1.5, y, z) for z, y in ((-1.45, 1.1), (-2.5, 2.9), (-2.5, 2.0), (-2.5, 1.25))], red, out=(s, 0, 0), name="scoop")
    for (z0, y0), (z1, y1) in zip(side, side[1:]):
        if (z0, z1) == (-2.5, -2.5):
            continue
        out = np.cross(np.array([1, 0, 0]), np.array([0, y1 - y0, z1 - z0]))
        mid = np.array([0, (y0 + y1) / 2 - 1.4, (z0 + z1) / 2])
        panel(m, "trim", [(-1.5, y0, z0), (1.5, y0, z0), (1.5, y1, z1), (-1.5, y1, z1)], red, out=out if np.dot(out, mid) > 0 else -out, name="scoop")
    # three flaps, in three holes
    flap = M.flat((196, 40, 40), 0.03)
    box(m, "trim", -1.44, 1.32, -2.42, 1.44, 2.82, -2.36, DARK, name="scoop_mouth")
    for x in (-0.95, 0, 0.95):
        tube(m, "trim", (x, 2.07, -2.52), (x, 2.07, -2.40), 0.43, flap, 12, "scoop_flap", "flap")
        box(m, "trim", x - 0.44, 2.03, -2.56, x + 0.44, 2.11, -2.50, STEEL, name="scoop_flap")


# ---------------------------------------------------------------- fuel injection: a body with its air going in at the front of it, or on top

LONG = 3.3  # how far it goes either way from the middle, for an engine 3.8 either way


def plenum(m, kind):
    mat = {"port": M.flat((58, 61, 68), 0.08), "direct": M.flat((46, 52, 70), 0.06), "diesel": M.flat((52, 54, 58), 0.10)}[kind]
    y, r = 1.02, 0.60
    turned(m, [(-LONG, r * 0.9), (-LONG + 0.12, r), (LONG - 0.35, r), (LONG, r * 0.55)], mat, "plenum", 12, at=(0, y, 0))
    roundel(m, "trim", (0, y, LONG), 2, 1, r * 0.56, mat, "plenum", "plenend" + kind)
    tube(m, "trim", (0, y, -LONG - 0.16), (0, y, -LONG), 0.66, ALU, 12, "throttle_flange", "tflange" + kind)
    roundel(m, "trim", (0, y, -LONG - 0.165), 2, -1, 0.60, ringed((170, 173, 180), [(0.86, 0.98, 0.7)], 0.78, (14, 14, 16)), "throttle_flange", "tflangeh")
    box(m, "trim", -0.34, 0.0, -LONG + 0.2, 0.34, 0.5, LONG - 0.4, mat, name="plenum_foot")
    if kind == "diesel":
        for i in range(4):
            z = -2.6 + i * 1.6
            ring(m, "trim", (0, y, z), r, r + 0.07, 0.10, 12, mat, 2, "plenum_rib", "dprib")
    else:
        box(m, "trim", -0.42, y + r - 0.06, -1.5, 0.42, y + r + 0.03, 1.5, M.on(M.brushed((196, 199, 206)), M.letters("DIRECT" if kind == "direct" else "FUEL INJ", (176, 36, 36) if kind == "direct" else (44, 46, 52))), name="plenum_plate")


def runner(m, kind, x=0.0, z=0.0):
    """From the plenum over and down to a port, on the right."""
    mat = {"port": M.flat((58, 61, 68), 0.08), "direct": M.flat((46, 52, 70), 0.06), "diesel": M.flat((52, 54, 58), 0.10)}[kind]
    way = [(0.30, 1.20), (0.95, 1.30), (1.45, 1.00), (1.62, 0.50), (1.62, 0.10)]
    for (x0, y0), (x1, y1) in zip(way, way[1:]):
        rod(m, "trim", (x + x0, y0, z), (x + x1, y1, z), 0.33, mat, "runner", square=False)
    box(m, "trim", x + 1.20, 0, z - 0.52, x + 2.05, 0.14, z + 0.52, ALU, name="intake_flange")


def injection(m, what, kind):
    if kind == "throttles":
        return carb_each(m, what, True)
    if kind == "throttle_body":
        box(m, "trim", -1.75, 0, -1.5, 1.75, 0.42, 1.5, ALU, name="intake_manifold")
        block(m, 1.45, 0.95, 0.42, 1.6, mat=M.brushed((198, 201, 208)))
        for x in (-0.72, 0.72):
            hole(m, x, 1.605, 0, 0.58)
        box(m, "trim", -1.85, 0.6, -0.5, -1.45, 1.2, 0.5, PLUG, name="throttle_sensor")
        wire(m, [(-1.8, 0.9, 0.4), (-2.3, 0.7, 1.0), (-1.9, 0.3, 2.0)], 0.07, M.flat((206, 60, 50), 0.03, edged=False))
        return
    if what == "runner":
        return runner(m, kind)
    plenum(m, kind)
    if what == "one":
        for z in (-2.4, -0.8, 0.8, 2.4):
            runner(m, kind, 0, z)


def throttle(m, what, kind):
    """The plate that opens, in its own bit of pipe. Made 50 mm across: zero's where the air leaves it, and "front" looks forward."""
    c = {"cable": (190, 193, 200), "electronic": (92, 96, 104), "slide": (212, 176, 92)}[kind]
    mat = M.brushed(c)
    plate = {"cable": M.flat((206, 168, 84), 0.05), "electronic": M.brushed((170, 174, 182)), "slide": M.brushed((222, 225, 231))}[kind]
    if what == "front":
        turned(m, [(0.0, 0.58), (-0.50, 0.58), (-0.55, 0.53), (-0.30, 0.50)], mat, "throttle", 12)
        roundel(m, "trim", (0, 0, -0.30), 2, -1, 0.50, plate, "throttle_plate", "tplate" + kind)
        rod(m, "trim", (0, -0.64, -0.30), (0, 0.70, -0.30), 0.06, STEEL, "throttle_shaft", square=False)
        if kind == "electronic":
            box(m, "trim", 0.40, -0.45, -0.56, 0.98, 0.55, -0.02, PLUG, name="throttle_motor")
        elif kind == "cable":
            tube(m, "trim", (0, 0.66, -0.30), (0, 0.78, -0.30), 0.34, GOLDEN, 10, "throttle_wheel", "twheel")
        else:
            box(m, "trim", -0.86, -0.30, -0.42, -0.50, 0.30, -0.16, mat, name="throttle_slide")
        return
    lathe_up(m, [(0.0, 0.58), (0.30, 0.58), (0.34, 0.53), (0.14, 0.50)], mat, "throttle", 12)
    roundel(m, "trim", (0, 0.14, 0), 1, 1, 0.50, plate, "throttle_plate", "tplate" + kind)
    rod(m, "trim", (0, 0.14, -0.66), (0, 0.14, 0.66), 0.06, STEEL, "throttle_shaft", square=False)
    if kind == "electronic":
        box(m, "trim", 0.36, 0.0, 0.16, 0.74, 0.30, 0.62, PLUG, name="throttle_motor")
    elif kind == "slide":
        box(m, "trim", -0.86, 0.06, -0.34, -0.50, 0.24, 0.34, mat, name="throttle_slide")


INJECTORS = {"pintle": ((92, 96, 104), (44, 46, 52)), "disc": ((58, 132, 78), (44, 46, 52)), "multihole": ((204, 84, 40), (44, 46, 52)), "pressure": ((186, 189, 196), (70, 92, 160)), "piezo": ((206, 209, 216), (134, 70, 170))}


def injector(m, kind):
    """Standing on its nose, 1.1 high."""
    c, plug = INJECTORS[kind]
    hard = kind in ("pressure", "piezo")
    tube(m, "trim", (0, 0.0, 0), (0, 0.26, 0), 0.09, BRIGHT, 8, "injector_nose", "injn")
    tube(m, "trim", (0, 0.24, 0), (0, 0.72, 0), 0.17, M.brushed(c) if hard else M.flat(c, 0.04), 8, "injector", "injb" + kind)
    tube(m, "trim", (0, 0.72, 0), (0, 1.02, 0), 0.10, BRIGHT if hard else M.flat(c, 0.04), 8, "injector", "injt" + kind)
    ring(m, "trim", (0, 0.98, 0), 0.09, 0.15, 0.05, 8, M.flat((150, 40, 32), 0.03), 1, "injector_ring", "injo")
    box(m, "trim", 0.10, 0.50, -0.12, 0.42, 0.74, 0.12, M.flat(plug, 0.04), name="injector_plug")


def fuelrail(m, kind):
    if kind == "pressed":
        box(m, "trim", -0.17, 0, -LONG, 0.17, 0.32, LONG, M.flat((176, 160, 110), 0.07), name="fuel_rail")
    else:
        box(m, "trim", -0.24, 0, -LONG, 0.24, 0.42, LONG, RED, name="fuel_rail")
        box(m, "trim", -0.25, 0.14, -LONG + 0.4, 0.25, 0.28, LONG - 0.4, M.brushed((222, 225, 231)), name="fuel_rail")
    for z, mat in ((-LONG - 0.22, BLUE if kind == "billet" else BRASS), (LONG, BRASS if kind == "pressed" else BLUE)):
        tube(m, "trim", (0, 0.18, z), (0, 0.18, z + 0.24), 0.13, mat, 6, "fuel_fitting", "ffit" + kind)


def regulator(m, kind):
    """On the end of a rail that's in front of it."""
    c = {"fixed": (186, 170, 120), "adjustable": (52, 92, 200), "boost": (206, 44, 44)}[kind]
    mat = M.brushed(c)
    tube(m, "trim", (0, -0.05, 0.28), (0, 0.32, 0.28), 0.26, mat, 10, "regulator", "rega" + kind)
    ring(m, "trim", (0, 0.35, 0.28), 0.0, 0.34, 0.05, 10, BRIGHT, 1, "regulator", "regb" + kind)
    tube(m, "trim", (0, 0.40, 0.28), (0, 0.66, 0.28), 0.24, mat, 10, "regulator", "regc" + kind)
    if kind != "fixed":
        tube(m, "trim", (0, 0.66, 0.28), (0, 0.90, 0.28), 0.07, BRIGHT, 6, "regulator_screw", "regs")
    if kind == "boost":
        rod(m, "trim", (0.16, 0.54, 0.28), (0.44, 0.60, 0.28), 0.05, BRASS, "nipple", square=False)
        wire(m, [(0.42, 0.60, 0.28), (0.74, 0.5, 0.0), (0.7, 0.2, -0.6)], 0.06, HOSE)
    rod(m, "trim", (0, 0.05, 0.50), (0, 0.05, 0.80), 0.08, BRASS, "fuel_fitting", square=False)


# ---------------------------------------------------------------- pumps: fuel goes in at the front, and the motor's at the back

PUMPS = {"mechanical": dict(r=0.76, a=-0.62, b=0.72, at=[0]), "inline": dict(r=0.72, a=-0.95, b=1.15, at=[0]), "twin": dict(r=0.62, a=-0.95, b=1.05, at=[-0.74, 0.74]), "heavy": dict(r=1.02, a=-1.05, b=1.25, at=[0])}


def pumpbody(m, kind):
    p = PUMPS[kind]
    mat = {"mechanical": ALU, "inline": M.brushed((206, 209, 216)), "twin": M.brushed((58, 62, 72)), "heavy": M.flat((96, 100, 92), 0.10)}[kind]
    for x in p["at"]:
        turned(m, [(p["a"], p["r"]), (p["a"] + 0.16, p["r"] + 0.05), (p["a"] + 0.3, p["r"]), (p["b"] - 0.12, p["r"]), (p["b"], p["r"] * 0.86)], mat, "pump_body", 14, at=(x, 0, 0))
        roundel(m, "trim", (x, 0, p["a"]), 2, -1, p["r"] * 0.98, ringed((150, 153, 160), [(0.86, 0.98, 0.75)], 0.84, (40, 42, 47)), "pump_face", "pface" + kind)
        roundel(m, "trim", (x, 0, p["b"]), 2, 1, p["r"] * 0.86, ringed((150, 153, 160), [(0.86, 0.98, 0.75)], 0.62, (30, 31, 35)), "pump_back", "pback" + kind)
    if kind == "mechanical":
        box(m, "trim", -0.9, -0.95, -0.2, 0.9, -0.70, 0.5, M.iron, name="pump_foot")
        ring(m, "trim", (0, 0, 0.08), 0.74, 0.94, 0.05, 14, BRASS, 2, "pump_seam", "pseam")
    elif kind == "twin":
        box(m, "trim", -1.5, 0.62, -0.7, 1.5, 0.86, 0.8, M.gold, name="pump_hanger")
        box(m, "trim", -0.16, -0.5, -0.4, 0.16, 0.66, 0.6, M.gold, name="pump_hanger")
    elif kind == "heavy":
        for z in (-0.4, 0.1, 0.6):
            ring(m, "trim", (0, 0, z), 1.0, 1.12, 0.07, 14, mat, 2, "pump_rib", "prib")
        box(m, "trim", -0.8, 0.95, -0.5, 0.8, 1.3, 0.6, M.black, name="bracket")
    else:
        box(m, "trim", -0.5, 0.66, -0.35, 0.5, 0.98, 0.35, M.black, name="bracket")
        ring(m, "trim", (0, 0, 0.1), 0.70, 0.78, 0.24, 14, M.on(M.flat((40, 92, 176), 0.03, edged=False), M.slats((40, 92, 176), (226, 229, 236), 1.5, 0.5)), 2, "pump_label", "plabel")


def pumprotor(m, kind):
    """In the front of it, with its shaft along z. Made 28 mm across."""
    if kind == "vane":
        tube(m, "trim", (0, -0.05, -0.24), (0, -0.05, 0), 0.40, M.brushed((198, 201, 208)), 12, "rotor", "rvane")
        for i in range(6):
            a = 2 * math.pi * i / 6
            rod(m, "trim", (math.cos(a) * 0.32, math.sin(a) * 0.32 - 0.05, -0.13), (math.cos(a) * 0.52, math.sin(a) * 0.52, -0.13), 0.06, M.flat((70, 74, 82), 0.03), "vane")
    elif kind == "gerotor":
        ring(m, "trim", (0, 0, -0.12), 0.40, 0.54, 0.12, 14, M.brushed((206, 168, 84)), 2, "rotor_outer", "rgout")
        for i in range(7):
            a = 2 * math.pi * i / 7
            tube(m, "trim", (math.cos(a) * 0.41, math.sin(a) * 0.41, -0.235), (math.cos(a) * 0.41, math.sin(a) * 0.41, 0), 0.075, M.brushed((206, 168, 84)), 6, "rotor_outer", "rglobe")
        tube(m, "trim", (0.06, 0, -0.25), (0.06, 0, 0), 0.24, BRIGHT, 12, "rotor_inner", "rgin")
        for i in range(6):
            a = 2 * math.pi * (i + 0.5) / 6
            tube(m, "trim", (0.06 + math.cos(a) * 0.24, math.sin(a) * 0.24, -0.25), (0.06 + math.cos(a) * 0.24, math.sin(a) * 0.24, 0), 0.075, BRIGHT, 6, "rotor_inner", "rgtooth")
    else:
        tube(m, "trim", (0, 0, -0.20), (0, 0, 0), 0.44, M.brushed((222, 225, 231)), 16, "rotor", "rturb")
        for i in range(16):
            a = 2 * math.pi * i / 16
            rod(m, "trim", (math.cos(a) * 0.42, math.sin(a) * 0.42, -0.10), (math.cos(a) * 0.54, math.sin(a) * 0.54, -0.10), 0.05, BRIGHT, "rotor_blade")
    tube(m, "trim", (0, 0, -0.32), (0, 0, -0.2), 0.09, STEEL, 6, "rotor_shaft", "rshaft")


def pumpmotor(m, kind):
    """On the back of it."""
    if kind == "lever":
        box(m, "trim", -0.16, -0.30, 0.0, 0.16, 0.26, 0.34, M.iron, name="pump_pivot")
        rod(m, "trim", (0, 0.0, 0.25), (0, -0.38, 1.15), 0.13, M.iron, "pump_lever")
        box(m, "trim", -0.18, -0.58, 1.02, 0.18, -0.28, 1.26, BRIGHT, name="pump_lever")
        return
    turned(m, [(0.0, 0.52), (0.34, 0.50), (0.46, 0.34)], GRAPHITE if kind == "brushed" else M.brushed((46, 84, 170)), "pump_motor", 12)
    roundel(m, "trim", (0, 0, 0.46), 2, 1, 0.34, PLUG, "pump_motor", "pmend" + kind)
    for x, c in ((-0.18, (206, 50, 44)), (0.18, (36, 36, 40))):
        tube(m, "trim", (x, 0.02, 0.46), (x, 0.02, 0.62), 0.07, BRASS, 6, "terminal", "term")
        wire(m, [(x, 0.02, 0.6), (x * 1.6, 0.4, 0.95), (x * 2.0, 0.9, 0.7)], 0.05, M.flat(c, 0.03, edged=False))
    if kind == "brushless":
        for i in range(8):
            a = 2 * math.pi * i / 8
            box(m, "trim", math.cos(a) * 0.52 - 0.05, math.sin(a) * 0.52 - 0.05, 0.02, math.cos(a) * 0.52 + 0.05, math.sin(a) * 0.52 + 0.05, 0.32, M.brushed((206, 209, 216)), name="motor_fin", share="mfin")


def strainer(m, kind):
    """Over the front of it."""
    if kind == "sock":
        cloth = M.on(M.flat((226, 222, 206), 0.06, edged=False), M.slats((232, 228, 214), (196, 190, 170), 0.16, 0.05))
        turned(m, [(0.02, 0.62), (-0.16, 0.64), (-0.20, 0.52), (-0.9, 0.60), (-1.15, 0.36)], cloth, "strainer", 12)
        roundel(m, "trim", (0, 0, -1.15), 2, -1, 0.36, cloth, "strainer", "sockend")
        ring(m, "trim", (0, 0, -0.10), 0.62, 0.68, 0.06, 12, BRIGHT, 2, "clamp", "sockband")
        return
    turned(m, [(0.02, 0.60), (-0.14, 0.64), (-0.18, 0.56), (-1.0, 0.56), (-1.12, 0.36)], M.brushed((222, 225, 231)), "fuel_filter", 14)
    roundel(m, "trim", (0, 0, -1.12), 2, -1, 0.36, BRIGHT, "fuel_filter", "ffend")
    ring(m, "trim", (0, 0, -0.62), 0.55, 0.585, 0.22, 14, M.flat((226, 180, 40), 0.03), 2, "fuel_filter", "fflabel")
    tube(m, "trim", (0, 0, -1.36), (0, 0, -1.12), 0.13, BRASS, 6, "fuel_fitting", "ffin")


# ---------------------------------------------------------------- the lines

LINES = {"rubber": (34, 34, 38), "steel": (196, 199, 206), "nylon": (26, 27, 31), "braided": (190, 193, 200)}


def fuelline_mats(kind):
    """What they're made of: the line itself, what's on the ends of it, the band round that, and what it's clipped down with."""
    c = LINES[kind]
    if kind == "braided":
        def weave(F, rgba):
            a, b = F.P[..., 0] * 3.0, np.mod(F.P[..., 2], 5.0) * 3.0
            over = (np.mod(a + b, 2.0) < 1.0) ^ (np.mod(a - b, 2.0) < 1.0)
            rgba[..., :3] = np.where(over[..., None], (222, 225, 231), (126, 130, 138))
        line = M.on(M.brushed(c, 0.05, edged=False), weave)
        return line, M.brushed((48, 88, 206), edged=False), M.brushed((206, 44, 44), edged=False), M.flat((40, 41, 45), 0.04, edged=False)
    line = M.brushed(c, 0.06, edged=False) if kind == "steel" else M.flat(c, 0.05, edged=False)
    end = {"rubber": M.flat((40, 40, 45), 0.05, edged=False), "steel": M.brushed((206, 176, 104), edged=False), "nylon": M.flat((196, 198, 190), 0.04, edged=False)}[kind]
    band = {"rubber": T.CLAMP, "steel": M.brushed((206, 176, 104), edged=False), "nylon": M.flat((60, 150, 80), 0.04, edged=False)}[kind]
    return line, end, band, M.brushed((150, 153, 160), edged=False)


def fuelline(m, what, kind):
    mats = fuelline_mats(kind)
    if what == "skin":
        for i, mat in enumerate(mats):
            m.box("trim", 0, -0.2, i * 5.0, 3.2, 0, i * 5.0 + 4.0, mat, name="skin", only=["up"], shades=False)
        return
    line, end, band, _ = mats
    r, R = 0.34, 2.5
    n = 20
    at = lambda i: (math.cos(2 * math.pi * i / n) * (R + 0.18 * math.sin(i)), r + 0.55 * (i // n) + 0.55 * (i % n) / n, math.sin(2 * math.pi * i / n) * (R + 0.18 * math.sin(i)))
    way = [at(i) for i in range(2 * n + 4)]
    way = [(way[0][0] + 0.6, r, way[0][2] - 2.0)] + way + [(way[-1][0] - 1.4, way[-1][1] + 0.5, way[-1][2] + 1.8)]
    for a, b in zip(way, way[1:]):
        m.rod("trim", a, b, r, line, "fuel_line", square=False)
    for a, b in ((way[0], way[1]), (way[-1], way[-2])):
        a, b = np.array(a), np.array(b)
        d = (b - a) / np.linalg.norm(b - a)
        m.rod("trim", a - d * 0.8, a + d * 0.3, r + 0.16, end, "fuel_fitting", square=False)
        m.rod("trim", a + d * 0.3, a + d * 0.6, r + 0.22, band, "fuel_fitting", square=False)


# ---------------------------------------------------------------- tanks: zero is the middle of the foot, and "one" is as big as they come

PX = 0.16  # to a centimeter
UNDER = (68 * PX, 20 * PX, 30 * PX)  # across, up and back
SIDE = (42 * PX, 42 * PX, 95 * PX)


def bead(c):
    """A weld along the edges, one ripple after another."""
    def paint(F, rgba):
        t = np.mod((F.P[..., 0] + F.P[..., 1] + F.P[..., 2]) * 2.4, 1.0)
        rgba[..., :3] = np.clip(np.array(c) * (0.74 + 0.36 * t[..., None]), 0, 255)
    return M.on(M.flat(c, 0.03, edged=False), paint)


TANKS = {"steel": (M.flat((104, 110, 116), 0.10), (84, 78, 72)), "aluminum": (M.brushed((204, 208, 216)), (232, 235, 241)), "plastic": (M.flat((222, 223, 212), 0.05), (240, 241, 234)),
         "cell": (M.flat((166, 38, 34), 0.05), (196, 199, 206)), "saddle": (M.brushed((210, 214, 222)), (236, 239, 244))}


def fueltank(m, what, kind):
    mat, weld = TANKS[kind]
    weld = bead(weld)
    w, h, d = SIDE if kind == "saddle" else UNDER
    x, z = w / 2, d / 2
    if what == "baffle":  # the spots where one's been welded in, right round
        for a, b in (((-0.12, h - 0.03, -z + 0.35), (0.12, h + 0.03, z - 0.35)), ((-0.12, -0.03, -z + 0.35), (0.12, 0.03, z - 0.35)), ((-0.12, 0.35, -z - 0.03), (0.12, h - 0.35, -z + 0.03)),
                     ((-0.12, 0.35, z - 0.03), (0.12, h - 0.35, z + 0.03))) if kind != "saddle" else (
                    ((-x + 0.35, h - 0.03, -0.12), (x - 0.35, h + 0.03, 0.12)), ((-x - 0.03, 0.35, -0.12), (-x + 0.03, h - 0.35, 0.12)), ((x - 0.03, 0.35, -0.12), (x + 0.03, h - 0.35, 0.12))):
            m.box("trim", *a, *b, weld, name="tank_baffle")
        return
    m.box("trim", -x + 0.06, 0.06, -z + 0.06, x - 0.06, h - 0.06, z - 0.06, mat, name="fuel_tank")
    e = 0.13
    for sy in (0, 1):  # a bead along every edge
        yy = (0, 2 * e) if sy == 0 else (h - 2 * e, h)
        for s in (-1, 1):
            a, b = sorted((s * z, s * (z - 2 * e)))
            m.box("trim", -x, yy[0], a, x, yy[1], b, weld, name="tank_seam")
            a, b = sorted((s * x, s * (x - 2 * e)))
            m.box("trim", a, yy[0], -z, b, yy[1], z, weld, name="tank_seam")
    for s in (-1, 1):
        for t in (-1, 1):
            a, b = sorted((s * x, s * (x - 2 * e)))
            c, f = sorted((t * z, t * (z - 2 * e)))
            m.box("trim", a, 0, c, b, h, f, weld, name="tank_seam")
    if kind == "saddle":
        for q in (-0.30, 0.30):
            m.box("trim", -x - 0.12, -0.12, q * d - 0.45, x + 0.12, h + 0.12, q * d + 0.45, M.brushed((166, 170, 178)), name="tank_strap")
        P.tube(m, "trim", (x - 1.4, h - 0.1, z - 1.6), (x - 1.4, h + 0.75, z - 1.6), 0.8, M.chrome, 10, "fuel_cap", "ownsaddlecap")
        m.box("trim", x - 0.05, h * 0.26, -z + 1.2, x + 1.0, h * 0.26 + 0.4, -z + 5.0, {"*": M.chrome, "up": M.tread_plate((206, 209, 216))}, name="tank_step")
        m.box("trim", x - 0.05, h * 0.72, -z + 1.2, x + 0.6, h * 0.72 + 0.4, -z + 5.0, {"*": M.chrome, "up": M.tread_plate((206, 209, 216))}, name="tank_step")
        return
    if kind != "cell":
        for s in (-1, 1):
            m.box("trim", s * w * 0.28 - 0.32, -0.1, -z - 0.1, s * w * 0.28 + 0.32, h + 0.1, z + 0.1, M.steel, name="fuel_tank_strap")
        m.rod("trim", (x - 0.9, h - 0.3, 0.5), (x + 1.3, h + 2.2, 0.2), 0.42, HOSE if kind != "aluminum" else M.brushed((204, 208, 216)), "filler_neck", square=False)
    else:  # it's filled at the top, and there's foam to be seen
        m.box("trim", -1.6, h - 0.05, -1.2, 1.6, h + 0.12, 1.2, M.brushed((196, 199, 206)), name="cell_plate")
        P.tube(m, "trim", (0.7, h + 0.1, 0), (0.7, h + 0.55, 0), 0.62, M.black, 10, "fuel_cap", "cellcap")
        for s in (-1, 1):
            for t in (-1, 1):
                T.bolt(m, s * 1.4, h + 0.14, t * 1.0, 1, 0.14)
        m.box("trim", -x + 1.6, h * 0.24, -z - 0.02, -x + 4.6, h * 0.78, -z + 0.08, M.on(M.flat((240, 206, 72), 0.06, edged=False), M.dots((206, 160, 40), [((i % 7 + 0.5) / 7, (i // 7 + 0.5) / 4) for i in range(28)], 0.045)), name="cell_foam")
    P.tube(m, "trim", (-x + 1.4, h - 0.05, 0), (-x + 1.4, h + 0.3, 0), 0.7, ALU, 8, "sender", "ownsender")


# ---------------------------------------------------------------- which parts there are

UNITS = {"one": "one", "base": "base", "unit": "unit"}
PLENUM = {"one": "one", "base": "base", "runner": "runner"}
FACING = {"one": "one", "side": "side"}
UPRIGHT = {"one": "one", "front": "front"}
CLEANED = {"one": "one", "front": "front", "sock": "sock"}
RUN = {"one": "one", "skin": "skin"}
WELDED = {"one": "one", "baffle": "baffle"}
VARIANTS = {"fuel_units": UNITS, "fuel_plenum": PLENUM, "fuel_facing": FACING, "fuel_upright": UPRIGHT, "fuel_cleaned": CLEANED, "fuel_run": RUN, "fuel_welded": WELDED}

PARTS = {"carb_" + k: ("one", lambda m, k=k: carb(m, None, k)) for k in CARBS} | {"carb_each": ("fuel_units", lambda m, what: carb(m, what, "each"))}
PARTS |= {"throats_" + k: ("one", lambda m, k=k: throats(m, k)) for k in ("cast", "annular", "knife")}
PARTS |= {"floatbowl_" + k: ("fuel_facing", lambda m, what, k=k: sideways(floatbowl)(m, what, k)) for k in ("brass", "center", "race")}
PARTS |= {"jets_" + k: ("fuel_facing", lambda m, what, k=k: sideways(jets)(m, what, k)) for k in ("brass", "emulsion")}
PARTS |= {"squirter_" + k: ("fuel_facing", lambda m, what, k=k: sideways(squirter)(m, what, k)) for k in ("diaphragm", "piston", "double")}
PARTS |= {"airhorn_cleaner": ("fuel_cleaned", airhorn_cleaner)} | {"airhorn_" + k: ("fuel_upright", globals()["airhorn_" + k]) for k in ("short", "long", "scoop")}
PARTS |= {"injection_throttle_body": ("one", lambda m: injection(m, None, "throttle_body")), "injection_throttles": ("fuel_units", lambda m, what: injection(m, what, "throttles"))}
PARTS |= {"injection_" + k: ("fuel_plenum", lambda m, what, k=k: injection(m, what, k)) for k in ("port", "direct", "diesel")}
PARTS |= {"throttle_" + k: ("fuel_upright", lambda m, what, k=k: throttle(m, what, k)) for k in ("cable", "electronic", "slide")}
PARTS |= {"injector_" + k: ("one", lambda m, k=k: injector(m, k)) for k in INJECTORS}
PARTS |= {"fuelrail_" + k: ("one", lambda m, k=k: fuelrail(m, k)) for k in ("pressed", "billet")}
PARTS |= {"regulator_" + k: ("one", lambda m, k=k: regulator(m, k)) for k in ("fixed", "adjustable", "boost")}
PARTS |= {"pumpbody_" + k: ("one", lambda m, k=k: pumpbody(m, k)) for k in PUMPS}
PARTS |= {"pumprotor_" + k: ("one", lambda m, k=k: pumprotor(m, k)) for k in ("vane", "gerotor", "turbine")}
PARTS |= {"pumpmotor_" + k: ("one", lambda m, k=k: pumpmotor(m, k)) for k in ("lever", "brushed", "brushless")}
PARTS |= {"strainer_" + k: ("one", lambda m, k=k: strainer(m, k)) for k in ("sock", "fine")}
PARTS |= {"fuelline_" + k: ("fuel_run", lambda m, what, k=k: fuelline(m, what, k)) for k in LINES}
PARTS |= {"fueltank_" + k: ("fuel_welded", lambda m, what, k=k: fueltank(m, what, k)) for k in TANKS}

# How high each is on the stand, how far out its sides and its back are (from its middle), as custom_mech.ENGINES has engines.
SIZES = {"carb_single": (2.6, 1.9, 1.6, 0), "carb_double": (2.7, 1.9, 1.8, 0), "carb_four": (2.8, 1.9, 2.6, 0), "carb_sixpack": (2.8, 1.9, 3.7, 0), "carb_each": (2.8, 1.4, 3.3, 0),
         "injection_throttle_body": (2.7, 2.1, 1.8, 0), "injection_port": (2.4, 2.1, 3.8, 0), "injection_throttles": (2.6, 1.6, 3.3, 0), "injection_direct": (2.4, 2.1, 3.8, 0), "injection_diesel": (2.4, 2.1, 3.8, 0),
         "pumpbody_mechanical": (1.0, 1.0, 1.4, 0), "pumpbody_inline": (1.0, 0.9, 1.8, 0), "pumpbody_twin": (1.0, 1.5, 1.8, 0), "pumpbody_heavy": (1.3, 1.2, 2.0, 0)}
