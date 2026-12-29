"""What makes a custom car go: engines and what bolts to them, the drive, fuel, steering, suspension and brakes.

Engines are built about the middle of the crank, their sumps at y 0, the front to -z; ENGINES says how tall, wide and long
each is, for what's fitted to it. The game reads that from frames.json."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from custom_frames import BLACK, bolt, coated, tube
from kit import S, euler, grain, noise

CAST, IRON, ALU = coated((104, 107, 112), 0.10), coated((66, 67, 71), 0.12), coated((172, 175, 181), 0.07)
HOSE, WIRE = M.flat((28, 28, 31), 0.05, edged=False), M.flat((206, 36, 40), 0.04, edged=False)
HV = M.flat((240, 126, 24), 0.03, edged=False)  # high-voltage cable, always orange


def fins(c, gap=None, size=0.75):
    c = M.col(c)
    return M.slats(c, c * 0.5 if gap is None else gap, size, size * 0.55)


def pulleys(m, z, w=2.2, y=2.6, top=5.0):
    """The front of an engine: the crank pulley, the water pump's and the belt round them. (That's on a bone of its own: it can snap.)"""
    for x, yy, r in ((0, y, 1.25), (-w * 0.1, y + (top - y) * 0.75, 0.8), (w * 0.95, y + (top - y) * 0.45, 0.65)):
        P.tube(m, "trim", (x, yy, z - 0.75), (x, yy, z), r, M.brushed((150, 153, 160)), 8, "pulley", "pulley%s" % r)
    pts = [(-1.2, y), (-w * 0.1 - 0.8, y + (top - y) * 0.75), (w * 0.95 + 0.6, y + (top - y) * 0.45), (1.2, y - 0.2)]
    for a, b in zip(pts, pts[1:] + pts[:1]):
        m.rod("tip_trim", (*a, z - 0.42), (*b, z - 0.42), (0.13, 0.22), M.rubber, "belt")


def bottom(m, L, w, y1, mat, pan=IRON, pulley=True, top=5.0):
    """The sump, the block and the bell housing."""
    h = L / 2
    m.box("trim", -w * 0.36, 0, -h + 0.6, w * 0.36, 1.3, h - 1.6, pan, name="oil_pan")
    m.box("trim", -w * 0.30, -0.5, h - 4.2, w * 0.30, 1.3, h - 1.0, pan, name="oil_pan")
    m.box("trim", -w * 0.44, 1.2, -h, w * 0.44, y1, h, mat, name="engine_block")
    m.box("trim", -w * 0.44 - 0.12, 1.1, -h - 0.1, w * 0.44 + 0.12, 1.5, h + 0.1, M.steel, name="engine_flange")
    P.tube(m, "trim", (w * 0.44, 2.2, -h * 0.3), (w * 0.44 + 1.3, 2.2, -h * 0.3), 0.75, M.flat((226, 226, 220), 0.03), 8, "oil_filter", "oil_filter")
    m.box("trim", -2.6, 0.8, h, 2.6, 5.0, h + 0.5, mat, name="bell_housing")
    for i in range(3):
        for s in (-1, 1):
            bolt(m, s * (w * 0.44 + 0.05), 2.6, -h + 1 + i * (L - 2) / 2, 0, 0.3)
    m.rod("trim", (-w * 0.44 - 0.2, 2.0, h - 2.4), (-w * 0.44 - 0.7, 6.0, h - 1.9), 0.13, M.steel, "dipstick")
    m.box("trim", -w * 0.44 - 1.0, 5.8, h - 2.2, -w * 0.44 - 0.3, 6.4, h - 1.6, M.flat((240, 206, 40), 0.03), name="dipstick")
    if pulley:
        pulleys(m, -h, w * 0.4, 2.6, top)


def cover(m, x, y, L, w, h, mat, lettering=None, caps=0, rot=0.0, about=(0, 0, 0)):
    """A cam or rocker cover, with its bolts, a filler cap and maybe a name on it."""
    with m.placed((0, 0, rot), about):
        m.box("trim", x - w / 2, y, -L / 2, x + w / 2, y + h, L / 2, {"*": mat, "up": mat if not lettering else M.on(mat, lettering)}, name="valve_cover")
        m.box("trim", x - w / 2 - 0.15, y - 0.2, -L / 2 - 0.15, x + w / 2 + 0.15, y + 0.12, L / 2 + 0.15, M.steel, name="valve_cover")
        for i in range(caps):
            bolt(m, x, y + h + 0.1, -L / 2 + 0.9 + i * (L - 1.8) / max(1, caps - 1), 1, 0.3)
        P.tube(m, "trim", (x, y + h, -L / 2 + 1.7), (x, y + h + 0.45, -L / 2 + 1.7), 0.5, M.black, 8, "oil_cap", "oil_cap")


def inline(m, n, colour, head, coverm, L, w=4.4, tall=0.0, diesel=False, text=None):
    y1 = 3.9 + tall
    bottom(m, L, w, y1, colour, top=5.4 + tall)
    m.box("trim", -w * 0.42, y1, -L / 2 + 0.2, w * 0.42, y1 + 1.4, L / 2 - 0.2, head, name="cylinder_head")
    cover(m, 0, y1 + 1.4, L - 0.8, w * 0.7, 0.9, coverm, text, 4)
    pitch = (L - 1.6) / n
    for i in range(n):
        z = -L / 2 + 0.8 + pitch * (i + 0.5)
        # its exhaust ports on one side, its intake runners on the other
        m.box("trim", w * 0.42, y1 + 0.2, z - 0.5, w * 0.42 + 0.7, y1 + 1.1, z + 0.5, M.iron, name="exhaust_port")
        m.box("trim", -w * 0.42 - 0.6, y1 + 0.3, z - 0.45, -w * 0.42, y1 + 1.1, z + 0.45, head, name="intake_port")
        if diesel:
            m.rod("trim", (-w * 0.2, y1 + 2.5, z), (-w * 0.55, y1 + 0.6, z), 0.12, M.steel, "injector_line")
            m.box("trim", -w * 0.2 - 0.25, y1 + 2.2, z - 0.25, -w * 0.2 + 0.25, y1 + 2.8, z + 0.25, M.steel, name="injector", share="injector")
    if diesel:
        m.box("trim", -w * 0.44 - 1.4, 2.6, -L / 2 + 0.6, -w * 0.44, 4.6, L * 0.12, CAST, name="injection_pump")


def vee(m, n, colour, head, coverm, L, w=8.0, angle=45.0, text=None, tall=0.0, caps=3):
    bottom(m, L, w * 0.72, 3.4, colour, top=5.2)
    m.box("trim", -1.7, 3.2, -L / 2 + 0.4, 1.7, 4.9 + tall, L / 2 - 0.4, colour, name="valley")
    per = n // 2
    for s in (-1, 1):
        pivot = (0, 1.6, 0)
        with m.placed((0, 0, -s * angle), pivot):
            m.box("trim", -1.5, 2.6, -L / 2 + 0.1, 1.5, 5.0 + tall, L / 2 - 0.1, colour, name="cylinder_bank")
            m.box("trim", -1.7, 5.0 + tall, -L / 2, 1.7, 5.9 + tall, L / 2, head, name="cylinder_head")
            m.box("trim", -1.45, 5.9 + tall, -L / 2 + 0.3, 1.45, 6.9 + tall, L / 2 - 0.3, {"*": coverm, "up": M.on(coverm, text) if text else coverm}, name="valve_cover")
            m.box("trim", -1.6, 5.8 + tall, -L / 2 + 0.15, 1.6, 6.1 + tall, L / 2 - 0.15, M.steel, name="valve_cover")
            for i in range(caps):
                bolt(m, 0, 7.0 + tall, -L / 2 + 1.0 + i * (L - 2.0) / max(1, caps - 1), 1, 0.28)
            for i in range(per):
                z = -L / 2 + (i + 0.5) * L / per
                a, b = sorted((s * 1.7, s * 2.4))
                m.box("trim", a, 5.05 + tall, z - 0.45, b, 5.75 + tall, z + 0.45, M.iron, name="exhaust_port")
            if s < 0:
                P.tube(m, "trim", (0, 6.9 + tall, -L / 2 + 1.7), (0, 7.3 + tall, -L / 2 + 1.7), 0.5, M.black, 8, "oil_cap", "oil_cap")


def names(s, c=(236, 236, 232)):
    return M.letters(s, c)


def engine_i3(m):
    inline(m, 3, CAST, ALU, M.flat((44, 46, 50), 0.05), 6.0, 4.0)


def engine_i4(m):
    inline(m, 4, CAST, ALU, M.flat((170, 34, 32), 0.05), 7.6, 4.4, text=names("16V"))


def engine_i6(m):
    inline(m, 6, coated((58, 62, 70)), ALU, M.brushed((196, 199, 206)), 10.4, 4.4, text=names("SIX", (50, 52, 58)))


def engine_flat4(m):
    """Boxer: a cylinder bank out each side."""
    L = 6.2
    bottom(m, L, 4.2, 4.2, ALU, top=4.6)
    for s in (-1, 1):
        a, b = sorted((s * 1.8, s * 4.0))
        m.box("trim", a, 1.9, -L / 2 + 0.3, b, 4.1, L / 2 - 0.3, {"*": fins((168, 171, 177))}, name="cylinder_bank")
        a, b = sorted((s * 4.0, s * 4.8))
        m.box("trim", a, 1.7, -L / 2 + 0.2, b, 4.3, L / 2 - 0.2, ALU, name="cylinder_head")
        a, b = sorted((s * 4.8, s * 5.5))
        m.box("trim", a, 1.9, -L / 2 + 0.5, b, 4.1, L / 2 - 0.5, M.flat((46, 78, 140), 0.05), name="valve_cover")
        for z in (-1.8, 1.8):
            bolt(m, s * 5.55, 3.0, z, 0)
            m.box("trim", s * 3.9 - 0.5, 1.1, z - 0.45, s * 3.9 + 0.5, 1.8, z + 0.45, M.iron, name="exhaust_port")
    m.box("trim", -1.7, 4.2, -1.8, 1.7, 5.0, 1.8, ALU, name="valley")
    P.tube(m, "trim", (-1.1, 5.0, -1.2), (-1.1, 5.45, -1.2), 0.45, M.black, 8, "oil_cap", "oil_cap")


def engine_v6(m):
    vee(m, 6, CAST, ALU, M.flat((52, 54, 60), 0.05), 6.2, 7.6, text=names("V6"))


def engine_v8(m):
    vee(m, 8, coated((40, 78, 150), 0.08), IRON, M.chrome, 7.8, 8.2)


def engine_big_v8(m):
    vee(m, 8, coated((206, 84, 28), 0.08), coated((206, 84, 28), 0.08), M.on(M.black, M.slats((62, 63, 68), (34, 35, 38), 0.75, 0.4, vertical=True)), 8.8, 9.0, tall=0.5, text=None, caps=4)
    for s in (-1, 1):  # a breather on each cover
        with m.placed((0, 0, -s * 45), (0, 1.6, 0)):
            P.tube(m, "trim", (0, 7.4, 2.4), (0, 8.2, 2.4), 0.75, M.chrome, 8, "breather", "breather")


def engine_v12(m):
    vee(m, 12, ALU, ALU, M.flat((176, 26, 30), 0.05), 11.6, 8.0, angle=34, text=names("V12", (224, 226, 230)), caps=5)


def engine_rotary(m):
    L = 5.6
    m.box("trim", -2.0, 0, -L / 2 + 0.4, 2.0, 1.1, L / 2 - 0.4, IRON, name="oil_pan")
    # rotor housings, waisted like an epitrochoid, between plates
    for i, (z, w, c) in enumerate(((-2.5, 0.6, IRON), (-1.5, 1.3, ALU), (-0.3, 0.8, IRON), (0.9, 1.3, ALU), (2.0, 0.8, IRON))):
        r = 2.5 if c is ALU else 2.65
        for dy in (1.9, 3.7):
            P.tube(m, "trim", (0, dy + 0.4, z - w / 2), (0, dy + 0.4, z + w / 2), r * 0.86, c, 12, "rotor_housing", "rotor%s%s" % (w, r))
        m.box("trim", -r * 0.72, 1.6, z - w / 2, r * 0.72, 4.8, z + w / 2, c, name="rotor_housing")
    for x, y in ((-1.9, 1.2), (1.9, 1.2), (-1.9, 5.2), (1.9, 5.2)):
        m.rod("trim", (x, y, -3.0), (x, y, 2.6), 0.2, M.steel, "tension_bolt")
    m.box("trim", -2.6, 0.8, L / 2, 2.6, 5.0, L / 2 + 0.5, ALU, name="bell_housing")
    for z in (-1.5, 0.9):
        m.box("trim", 2.1, 1.8, z - 0.5, 3.0, 2.8, z + 0.5, M.iron, name="exhaust_port")
        m.box("trim", -3.0, 3.6, z - 0.5, -2.1, 4.6, z + 0.5, ALU, name="intake_port")
    P.tube(m, "trim", (2.0, 0.75, -1.6), (3.2, 0.75, -1.6), 0.7, M.flat((226, 226, 220), 0.03), 8, "oil_filter", "oil_filter")
    m.rod("trim", (-1.6, 4.6, -2.3), (-2.3, 6.0, -2.3), 0.3, ALU, "oil_filler", square=False)
    P.tube(m, "trim", (-2.3, 6.0, -2.3), (-2.3, 6.4, -2.3), 0.48, M.black, 8, "oil_cap", "oil_cap")
    pulleys(m, -L / 2, 1.8, 2.6, 5.4)


def engine_diesel_i4(m):
    inline(m, 4, coated((62, 84, 62), 0.10), IRON, M.flat((36, 37, 41), 0.08), 8.0, 4.8, tall=0.6, diesel=True)


def engine_diesel_i6(m):
    inline(m, 6, coated((176, 150, 44), 0.10), IRON, M.flat((36, 37, 41), 0.08), 11.0, 5.2, tall=1.0, diesel=True)


def motor(m, z0, z1, y, r, x=0.0, c=(150, 153, 160)):
    P.tube(m, "trim", (x, y, z0), (x, y, z1), r, M.on(M.brushed(c, 0.06, edged=False), fins(c)), 14, "motor", "motor%s" % r)
    for z in (z0, z1):
        P.tube(m, "trim", (x, y, z - 0.35), (x, y, z + 0.35), r + 0.25, ALU, 14, "motor_end", "motorend%s" % r)


def cable(m, pts, r=0.24, mat=None):
    for a, b in zip(pts, pts[1:]):
        m.rod("trim", a, b, r, mat or HV, "cable")


def engine_electric(m):
    motor(m, -2.6, 2.4, 2.6, 2.4)
    m.box("trim", -2.6, 5.0, -2.8, 2.6, 6.4, 1.8, {"*": ALU, "up": M.on(fins((168, 171, 178)), M.letters("HV", (240, 200, 40)))}, name="inverter")
    m.box("trim", -2.6, 0.8, 2.6, 2.6, 5.0, 3.1, ALU, name="bell_housing")
    m.box("trim", -1.9, 0, -1.8, 1.9, 0.8, 1.8, ALU, name="motor_mount")
    for x in (-1.4, 0.0, 1.4):
        cable(m, [(x, 5.2, 1.7), (x, 5.0, 2.5), (x, 3.4, 2.7)])


def engine_electric_dual(m):
    motor(m, -4.4, -0.6, 2.6, 2.5, c=(126, 130, 140))
    motor(m, 0.6, 4.0, 2.6, 2.5, c=(126, 130, 140))
    m.box("trim", -2.3, 0.6, -0.8, 2.3, 4.6, 0.8, coated((178, 32, 34), 0.05), name="gear_case")
    m.box("trim", -2.8, 5.1, -4.4, 2.8, 6.6, 3.6, {"*": coated((48, 50, 56)), "up": M.on(fins((74, 77, 84)), M.letters("DUAL", (232, 60, 50)))}, name="inverter")
    m.box("trim", -2.6, 0.8, 4.2, 2.6, 5.0, 4.7, ALU, name="bell_housing")
    m.box("trim", -1.9, 0, -3.6, 1.9, 0.8, 3.4, ALU, name="motor_mount")
    for x in (-1.6, 0.0, 1.6):
        cable(m, [(x, 5.4, -4.3), (x, 5.0, -4.9), (x, 3.4, -4.8)])
        cable(m, [(x, 5.4, 3.5), (x, 5.0, 4.3), (x, 3.4, 4.3)])


# how each engine is measured (and the one you build from the block of the same name): how high its intake mounts, how far out its sides go, half its length, and its exhaust ports' height
ENGINES = {"engine_i3": (6.2, 2.4, 3.0, 4.4), "engine_i4": (6.2, 2.6, 3.8, 4.4), "engine_flat4": (5.0, 5.4, 3.1, 1.6), "engine_i6": (6.2, 2.6, 5.2, 4.4),
           "engine_v6": (4.9, 5.0, 3.1, 3.6), "engine_v8": (4.9, 5.0, 3.9, 3.6), "engine_big_v8": (5.4, 5.4, 4.4, 3.8), "engine_v12": (5.0, 4.6, 5.8, 4.2),
           "engine_rotary": (5.6, 2.9, 2.8, 2.3), "engine_diesel_i4": (6.8, 2.9, 4.0, 5.0), "engine_diesel_i6": (7.2, 3.1, 5.5, 5.4),
           "engine_flathead": (4.4, 4.7, 3.9, 2.7), "engine_electric": (6.4, 2.7, 2.7, 2.6), "engine_electric_dual": (6.6, 2.9, 4.4, 2.6),
           "engine_big_six": (8.0, 3.4, 7.2, 6.2), "engine_long_v8": (6.3, 5.8, 5.4, 4.4), "engine_screamer": (8.0, 5.2, 5.1, 4.2), "engine_electric_rig": (8.2, 2.9, 5.6, 2.6)}


# ---------------------------------------------------------------- on the engine; zero is the middle of its top

def intake_stock(m):
    """An airbox beside the engine, and a hose to it."""
    m.box("trim", -1.4, 0, -1.6, 1.4, 0.9, 1.6, M.flat((58, 60, 66), 0.06), name="plenum")
    m.box("trim", -5.0, -2.2, -3.4, -2.2, 0.6, 0.6, {"*": M.black, "up": M.on(M.black, M.slats((52, 53, 58), (30, 31, 34), 1.0, 0.5))}, name="airbox")
    for z in (-2.9, 0.1):
        m.box("trim", -5.15, -0.4, z - 0.25, -4.9, 0.3, z + 0.25, M.steel, name="clip")
    m.rod("trim", (-2.4, -0.4, -1.0), (-1.0, 0.4, -0.4), 0.65, M.on(HOSE, M.slats((44, 44, 48), (24, 24, 26), 0.5, 0.25, vertical=True)), "intake_hose", square=False)


def intake_cold_air(m):
    m.box("trim", -1.5, 0, -1.8, 1.5, 0.9, 1.8, ALU, name="plenum")
    for a, b in (((-1.2, 0.5, -0.8), (-3.4, 0.2, -1.6)), ((-3.4, 0.2, -1.6), (-4.6, -1.0, -4.0))):
        m.rod("trim", a, b, 0.62, M.chrome, "intake_pipe", square=False)
    P.lathe(m, "trim", (-4.8, -1.2, -4.2), [(-2.4, 1.0), (0.2, 1.35)], 10, M.on(M.flat((190, 34, 34), 0.05, edged=False), fins((196, 40, 38))), "cone_filter")
    P.roundel(m, "trim", (-4.8, -1.2, -6.6), 2, -1, 1.0, M.chrome, "cone_filter")
    m.box("trim", -3.7, -0.5, -1.9, -3.1, 0.9, -1.3, M.flat((50, 90, 190), 0.04), name="hose_clamp")


def intake_carburetors(m):
    m.box("trim", -1.9, 0, -2.6, 1.9, 0.6, 2.6, ALU, name="intake_manifold")
    brass = M.flat((202, 178, 118), 0.07)
    for z in (-1.3, 1.3):
        m.box("trim", -1.2, 0.6, z - 1.0, 1.2, 1.5, z + 1.0, brass, name="carburetor")
        m.box("trim", 1.2, 0.7, z - 0.6, 1.8, 1.3, z + 0.6, brass, name="float_bowl")
        m.rod("trim", (-1.5, 1.1, z - 0.8), (-1.5, 1.1, z + 0.8), 0.12, M.steel, "linkage")
    # one round chrome air cleaner over both
    P.tube(m, "trim", (0, 1.5, 0), (0, 2.2, 0), 2.7, fins((226, 224, 214), (150, 148, 140), 0.5), 14, "air_cleaner", "aircleaner")
    P.tube(m, "trim", (0, 2.2, 0), (0, 2.45, 0), 2.9, M.chrome, 14, "air_cleaner", "aircleanertop")
    bolt(m, 0, 2.6, 0, 1, 0.4)


def intake_stacks(m):
    """A trumpet for every cylinder."""
    m.box("trim", -2.2, 0, -3.4, 2.2, 0.7, 3.4, ALU, name="intake_manifold")
    for x in (-1.25, 1.25):
        for z in (-2.55, -0.85, 0.85, 2.55):
            P.tube(m, "trim", (x, 0.7, z), (x, 2.2, z), 0.55, M.brushed((204, 207, 214)), 8, "stack", "stack")
            P.tube(m, "trim", (x, 2.2, z), (x, 2.55, z), 0.8, M.chrome, 8, "stack_mouth", "stackmouth", r0=0.5)
            P.roundel(m, "trim", (x, 2.3, z), 1, 1, 0.52, M.void, "stack_mouth", "stackhole")
    m.rod("trim", (0, 1.4, -3.2), (0, 1.4, 3.2), 0.2, M.flat((190, 40, 40), 0.03), "fuel_rail")


# boost: turbos hang by the exhaust side; zero is the engine's side at its ports. Superchargers sit under the intake.

def turbo(m, x, y, z, r, c=(176, 160, 140)):
    P.tube(m, "trim", (x, y, z - 1.7 * r), (x, y, z - 0.5 * r), 1.0 * r, M.brushed((190, 193, 200)), 10, "compressor", "comp%s" % r)
    P.tube(m, "trim", (x, y, z - 2.1 * r), (x, y, z - 1.7 * r), 0.6 * r, ALU, 8, "compressor_mouth", "compm%s" % r, r0=0.4 * r)
    P.roundel(m, "trim", (x, y, z - 1.75 * r), 2, -1, 0.5 * r, M.slats((150, 153, 160), (20, 20, 22), 0.5, 0.2), "compressor_wheel")
    P.tube(m, "trim", (x, y, z - 0.5 * r), (x, y, z + 0.4 * r), 0.55 * r, IRON, 8, "turbo_centre", "turboc%s" % r)
    P.tube(m, "trim", (x, y, z + 0.4 * r), (x, y, z + 1.5 * r), 0.95 * r, M.flat(c, 0.12), 10, "turbine", "turb%s" % r)
    m.box("trim", x - 0.5 * r, y + 0.6 * r, z + 0.4 * r, x + 0.4 * r, y + 1.5 * r, z + 1.4 * r, M.flat(c, 0.12), name="turbine")


def turbo_single(m):
    turbo(m, 1.7, 0.2, 0.0, 1.35)
    m.rod("trim", (0.9, 1.6, -1.6), (-2.6, 2.6, -2.8), 0.5, M.chrome, "boost_pipe", square=False)
    m.rod("trim", (1.7, -1.0, 0.0), (1.2, -2.2, 0.6), 0.2, M.steel, "oil_line")


def turbo_twin(m):
    for z in (-2.2, 2.0):
        turbo(m, 1.6, 0.1, z, 1.1, (150, 120, 96))
        m.rod("trim", (0.9, 1.2, z - 1.4), (-2.6, 2.7, z * 0.3 - 0.8), 0.42, M.chrome, "boost_pipe", square=False)
    m.box("trim", 2.4, 0.9, -1.0, 3.2, 1.7, -0.2, M.flat((190, 34, 36), 0.04), name="wastegate")


def supercharger_roots(m):
    """A blower on top of the engine, driven by a toothed belt: too tall for a plain hood. 3.2 high."""
    m.box("trim", -2.1, 0, -3.0, 2.1, 0.7, 3.0, ALU, name="blower_manifold")
    m.box("trim", -2.3, 0.7, -3.2, 2.3, 3.0, 3.0, {"*": M.brushed((198, 201, 208), 0.08), "east": fins((198, 201, 208), size=0.6), "west": fins((198, 201, 208), size=0.6)}, name="blower")
    m.box("trim", -1.7, 3.0, -2.6, 1.7, 3.2, 2.6, ALU, name="blower_top")
    for s in (-1, 1):
        for z in (-2.4, 0, 2.2):
            bolt(m, s * 2.0, 3.1, z, 1, 0.26)
    P.tube(m, "trim", (0, 1.9, -4.6), (0, 1.9, -3.2), 1.05, M.on(M.brushed((160, 163, 170)), M.slats((172, 175, 182), (90, 92, 98), 0.5, 0.25)), 10, "blower_pulley", "blowerpulley")
    for s in (-1, 1):
        m.rod("trim", (s * 1.05, 1.9, -4.0), (s * 1.2, -2.4, -4.0), (0.14, 0.6), M.rubber, "blower_belt")


def supercharger_centrifugal(m):
    P.tube(m, "trim", (2.6, 0.6, -3.0), (2.6, 0.6, -1.4), 1.6, M.brushed((60, 62, 70)), 12, "blower", "centri")
    P.tube(m, "trim", (2.6, 0.6, -3.6), (2.6, 0.6, -3.0), 0.7, M.black, 8, "blower_mouth", "centrim", r0=0.5)
    P.tube(m, "trim", (2.6, 0.6, -1.4), (2.6, 0.6, -0.4), 0.8, ALU, 8, "blower_gear", "centrig")
    m.rod("trim", (1.6, 1.9, -2.2), (-2.4, 2.8, -1.4), 0.5, M.flat((44, 86, 180), 0.05), "boost_pipe", square=False)


# ignition: zero is the middle of the engine's top, at its back

def ignition_distributor(m):
    P.tube(m, "trim", (0, -0.6, 0), (0, 0.8, 0), 0.75, ALU, 8, "distributor", "dist")
    P.tube(m, "trim", (0, 0.8, 0), (0, 1.6, 0), 0.9, M.flat((176, 74, 32), 0.05), 8, "distributor_cap", "distcap")
    for i in range(4):
        for s in (-1, 1):
            cable(m, [(s * 0.6, 1.6, -0.2), (s * (1.4 + i * 0.1), 1.9 - i * 0.12, -1.0 - i * 0.9), (s * 2.3, 0.6, -1.6 - i * 1.3)], 0.12, WIRE)
    m.box("trim", 1.6, 0.0, 0.2, 2.6, 1.4, 1.0, M.black, name="coil")


def ignition_coils(m):
    m.box("trim", -0.6, 0.0, -5.4, 0.6, 0.35, 0.2, M.black, name="coil_rail")
    for i in range(4):
        z = -4.8 + i * 1.5
        m.box("trim", -0.5, 0.35, z - 0.45, 0.5, 1.05, z + 0.45, M.on(M.black, M.dots((210, 214, 220), [(0.5, 0.5)], 0.25)), name="coil_pack", share="coilpack")
    m.box("trim", 1.2, -0.4, -0.6, 3.2, 0.5, 1.0, {"*": ALU, "up": fins((176, 179, 186))}, name="ecu")
    cable(m, [(0.4, 0.6, 0.2), (1.6, 0.4, 0.2)], 0.2, M.black)


def ignition_race(m):
    ignition_coils(m)
    m.box("trim", -3.4, -0.4, -0.8, -1.0, 0.7, 1.2, {"*": M.flat((172, 28, 30), 0.04), "up": M.on(M.flat((172, 28, 30), 0.04), M.letters("ECU", (240, 240, 236)))}, name="race_ecu")
    for x in (-2.8, -2.2, -1.6):
        cable(m, [(x, 0.1, -0.8), (x + 0.6, 0.3, -2.0), (-0.4, 0.4, -2.4)], 0.12, M.flat((40, 90, 200), 0.04, edged=False))


# alternator: zero is its bracket, low on the front of the engine

def alternator(m, c, fan=(120, 123, 130), r=1.0):
    P.tube(m, "trim", (0, 0, -0.9), (0, 0, 0.9), r, M.on(M.brushed(c), fins(c, size=0.5)), 10, "alternator", "alt%s" % r)
    P.tube(m, "trim", (0, 0, -1.4), (0, 0, -0.9), r * 0.6, M.brushed(fan), 8, "pulley", "altp%s" % r)
    m.box("trim", -1.9, -0.5, -0.3, -0.7, 0.2, 0.3, M.iron, name="bracket")
    cable(m, [(0.2, r, 0.6), (0.8, r + 0.8, 1.6)], 0.14, WIRE)


# ---------------------------------------------------------------- in the bay

def radiator(m, w, h, d, core, tank, fan=1, shroud=True):
    """Zero is the middle of its foot; its front to -z."""
    m.box("trim", -w / 2 + 0.7, 0.3, -d / 2, w / 2 - 0.7, h - 0.3, d / 2, {"*": tank, "north": core, "south": core}, name="radiator")
    for s in (-1, 1):
        a, b = sorted((s * (w / 2 - 0.8), s * w / 2))
        m.box("trim", a, 0, -d / 2 - 0.15, b, h, d / 2 + 0.15, tank, name="radiator_tank")
    m.box("trim", -w / 2, h - 0.4, -d / 2 - 0.2, w / 2, h + 0.1, d / 2 + 0.2, tank, name="radiator_tank")
    P.tube(m, "trim", (w / 2 - 1.4, h, 0), (w / 2 - 1.4, h + 0.5, 0), 0.5, M.chrome, 8, "radiator_cap", "radcap")
    for i in range(fan):
        x = 0 if fan == 1 else (-1 if i == 0 else 1) * w * 0.24
        r = min(h * 0.44, w * (0.4 if fan == 1 else 0.22))

        def blades(F, rgba, x=x, r=r):
            rgba[..., :3] = (24, 25, 28)
            dx, dy = F.x - x, F.y - h / 2
            rr, th = np.hypot(dx, dy), np.arctan2(dy, dx)
            on = (np.mod(th * 7 / (2 * math.pi) + rr * 0.10, 1.0) < 0.55) & (rr < r - 0.3)
            rgba[on, :3] = (58, 60, 66)
            rgba[rr < r * 0.24, :3] = (90, 92, 98)
            rgba[np.abs(rr - r + 0.1) < 0.22, :3] = (70, 72, 78)
        P.roundel(m, "trim", (x, h / 2, d / 2 + 0.75), 2, 1, r, blades, "fan")
        if shroud:
            m.ring("trim", (x, h / 2, d / 2 + 0.45), r - 0.1, r + 0.15, 0.4, 12, M.black, 2, "fan_shroud", "fan%s" % r)
    m.rod("trim", (-w / 2 + 1.6, h - 0.8, d / 2), (-w / 2 + 2.2, h - 0.6, d / 2 + 2.6), 0.42, HOSE, "radiator_hose", square=False)
    m.rod("trim", (w / 2 - 1.6, 0.9, d / 2), (w / 2 - 2.6, 1.0, d / 2 + 2.6), 0.42, HOSE, "radiator_hose", square=False)


def core(c, gap):
    return M.slats(c, gap, 0.75, 0.4, vertical=True)


def radiator_small(m):
    radiator(m, 7.0, 4.2, 0.9, core((60, 62, 66), (34, 35, 38)), M.flat((128, 104, 60), 0.08))


def radiator_standard(m):
    radiator(m, 10.0, 4.8, 1.0, core((70, 72, 78), (38, 39, 43)), M.black)


def radiator_large(m):
    radiator(m, 12.6, 5.2, 1.4, core((150, 153, 160), (80, 82, 88)), M.brushed((190, 193, 200)), 2)


def radiator_race(m):
    radiator(m, 13.4, 5.4, 1.8, core((178, 181, 188), (92, 95, 102)), M.brushed((206, 209, 216)), 2)
    # an oil cooler in front, in blue and red fittings
    m.box("trim", -4.2, 0.4, -2.2, 4.2, 2.6, -1.3, {"*": M.black, "north": core((120, 123, 130), (52, 54, 60))}, name="oil_cooler")
    for s, c in ((-1, (40, 80, 200)), (1, (200, 40, 40))):
        m.box("trim", s * 4.6 - 0.4, 0.7, -2.0, s * 4.6 + 0.4, 1.5, -1.4, M.flat(c, 0.03), name="fitting")


def battery(m, c, top, w=4.8, h=2.8, d=2.6, text="12V"):
    m.box("trim", -w / 2 - 0.3, -0.3, -d / 2 - 0.3, w / 2 + 0.3, 0.3, d / 2 + 0.3, M.iron, name="battery_tray")
    m.box("trim", -w / 2, 0.2, -d / 2, w / 2, h, d / 2, {"*": M.flat(c, 0.04), "north": M.on(M.flat(c, 0.04), M.letters(text, (240, 240, 236))), "south": M.on(M.flat(c, 0.04), M.letters(text, (240, 240, 236)))}, name="car_battery")
    m.box("trim", -w / 2, h, -d / 2, w / 2, h + 0.3, d / 2, M.flat(top, 0.04), name="car_battery")
    for x, k in ((-w / 2 + 0.7, M.flat((40, 40, 44), 0.03)), (w / 2 - 0.7, M.flat((206, 34, 36), 0.03))):
        m.box("trim", x - 0.4, h + 0.3, -0.5, x + 0.4, h + 0.8, 0.3, k, name="terminal")
        m.rod("trim", (x, h + 0.5, 0.2), (x * 1.3, h - 0.6, d / 2 + 0.9), 0.17, k, "battery_cable")
    m.box("trim", -w / 2 - 0.2, h * 0.55, -0.3, w / 2 + 0.2, h * 0.55 + 0.25, 0.3, M.steel, name="battery_strap")


def nitrous(m, n):
    """Bottles in a cradle; zero is the middle of its foot."""
    for i in range(n):
        x = (i - (n - 1) / 2) * 3.0
        P.tube(m, "trim", (x, 1.7, -2.8), (x, 1.7, 2.0), 1.3, M.on(M.flat((36, 92, 200), 0.04, edged=False), lambda F, c: M.letters("NOS", (240, 242, 246))(F, c) if F.n[1] > 0.95 else None), 10, "bottle", None)
        P.lathe(m, "trim", (x, 1.7, 0), [(2.0, 1.3), (2.7, 0.8), (3.0, 0.4)], 10, M.flat((36, 92, 200), 0.04, edged=False), "bottle_neck")
        m.box("trim", x - 0.4, 1.3, 2.9, x + 0.4, 2.1, 3.7, M.gold, name="valve")
        for z in (-1.6, 0.8):
            m.ring("trim", (x, 1.7, z), 1.3, 1.5, 0.25, 10, M.steel, 2, "bottle_strap", "strap")
            m.box("trim", x - 1.4, 0, z - 0.3, x + 1.4, 0.7, z + 0.3, M.black, name="bottle_cradle")
        cable(m, [(x, 2.0, 3.6), (x + 0.6, 0.8, 3.8), (x + 1.2, 0.2, 2.6)], 0.17, M.steel)


# ---------------------------------------------------------------- fuel; zero is the middle of the tank's foot

def tank(m, w, h, d, mat, straps=True, cap=True):
    m.box("trim", -w / 2, 0.5, -d / 2, w / 2, h - 0.5, d / 2, mat, name="fuel_tank")
    m.box("trim", -w / 2 + 0.6, 0, -d / 2 + 0.6, w / 2 - 0.6, h, d / 2 - 0.6, mat, name="fuel_tank")
    if straps:
        for s in (-1, 1):
            m.box("trim", s * w * 0.28 - 0.4, -0.12, -d / 2 - 0.12, s * w * 0.28 + 0.4, h + 0.12, d / 2 + 0.12, M.steel, name="fuel_tank_strap")
    if cap:
        m.rod("trim", (w / 2 - 1.0, h - 0.6, 0.6), (w / 2 + 1.6, h + 2.4, 0.2), 0.5, HOSE, "filler_neck", square=False)
    P.tube(m, "trim", (-w * 0.1, h, 0), (-w * 0.1, h + 0.3, 0), 0.9, ALU, 8, "sender", "sender")


def battery_pack(m, w, h, d, cells):
    """An electric car's: a tray of modules under a ribbed lid."""
    m.box("trim", -w / 2, 0, -d / 2, w / 2, h, d / 2, {"*": M.flat((60, 63, 70), 0.05), "up": M.on(M.flat((132, 136, 144), 0.05), M.slats((142, 146, 154), (106, 110, 118), 1.5, 0.75))}, name="battery_pack", split=16)
    for s in (-1, 1):
        for i in range(cells):
            z = -d / 2 + (i + 0.5) * d / cells
            m.box("trim", s * w / 2 - 0.15, 0.4, z - d / cells * 0.36, s * w / 2 + 0.15, h - 0.4, z + d / cells * 0.36, M.flat((44, 128, 84), 0.05), name="battery_module")
    m.box("trim", -1.6, h, -d / 2 + 0.6, 1.6, h + 0.7, -d / 2 + 2.6, {"*": HV, "up": M.on(HV, M.letters("HV", (30, 30, 32)))}, name="service_plug")
    cable(m, [(0, h + 0.3, -d / 2 + 0.6), (0, h * 0.6, -d / 2 - 1.2)], 0.3)


# fuel pumps: zero is on the frame rail

def pump_mechanical(m):
    P.tube(m, "trim", (0, 0, -0.6), (0, 0, 0.6), 1.0, ALU, 8, "fuel_pump", "fpm")
    m.box("trim", -0.4, -1.4, -0.4, 0.4, -0.6, 0.4, M.iron, name="fuel_pump")
    m.box("trim", -0.8, 0.8, -0.8, 0.8, 1.2, 0.8, M.steel, name="fuel_pump")


def pump_electric(m, c=(60, 62, 68), n=1, r=0.7):
    for i in range(n):
        x = (i - (n - 1) / 2) * 1.8
        P.tube(m, "trim", (x, 0, -1.6), (x, 0, 1.2), r, M.brushed(c), 8, "fuel_pump", "fpe%s%s" % (r, c[0]))
        for z in (-1.9, 1.5):
            P.tube(m, "trim", (x, 0, z - 0.3), (x, 0, z + 0.3), 0.35, M.gold, 6, "fitting", "fpf")
    m.box("trim", -0.9 * n - 0.1, -0.2, -0.4, 0.9 * n + 0.1, 0.9 + r * 0.2, 0.3, M.black, name="bracket")


# ---------------------------------------------------------------- gearboxes; zero is the engine's back, at its foot

def gearbox(m, L, mat, w=4.4, ribs=True, pan=False, tail=2.4):
    m.box("trim", -w / 2 - 0.4, 0.8, 0.0, w / 2 + 0.4, 5.0, 0.5, mat, name="bell_housing")
    P.lathe(m, "trim", (0, 2.7, 0), [(0.4, 2.7), (2.4, 1.9)], 8, mat, "bell_housing", start=22.5)
    m.box("trim", -w * 0.36, 1.0, 2.2, w * 0.36, 4.3, 2.2 + L, mat, name="transmission")
    if ribs:
        for i in range(int(L / 1.6)):
            z = 3.0 + i * 1.6
            m.box("trim", -w * 0.36 - 0.25, 1.1, z - 0.2, w * 0.36 + 0.25, 4.2, z + 0.2, mat, name="transmission_rib", share="trib%s" % w)
    if pan:
        m.box("trim", -w * 0.42, 0.4, 2.8, w * 0.42, 1.1, 2.0 + L, M.flat((42, 43, 47), 0.06), name="transmission_pan")
    P.tube(m, "trim", (0, 2.6, 2.2 + L), (0, 2.6, 2.2 + L + tail), 0.95, mat, 8, "tail_shaft", "tail%s" % tail)
    m.box("trim", -2.6, 0.2, 1.4 + L, 2.6, 0.9, 2.8 + L, M.iron, name="transmission_mount")


def shifter(m, z, L=3.4, top=M.black, lean=-12):
    m.box("trim", -0.7, 4.2, z - 0.7, 0.7, 4.8, z + 0.7, M.black, name="shifter_boot")
    m.rod("trim", (0, 4.6, z), (0, 4.6 + L, z + 0.6), 0.2, M.chrome, "shifter")
    m.box("trim", -0.5, 4.4 + L, z + 0.1, 0.5, 5.4 + L, z + 1.1, top, name="shift_knob")


def transmission_auto3(m):
    gearbox(m, 4.6, CAST, 4.8, ribs=False, pan=True)


def transmission_auto8(m):
    gearbox(m, 5.6, ALU, 5.0, ribs=True, pan=True)
    m.box("trim", 1.9, 2.2, 3.2, 2.6, 3.6, 5.6, M.black, name="valve_body")


def transmission_manual4(m):
    gearbox(m, 4.0, IRON, 4.0)
    shifter(m, 5.4, 4.0)


def transmission_manual5(m):
    gearbox(m, 4.6, ALU, 4.0)
    shifter(m, 5.8, 3.4)


def transmission_manual6(m):
    gearbox(m, 5.2, ALU, 4.2)
    m.box("trim", -1.0, 4.3, 3.0, 1.0, 4.6, 6.0, M.flat((178, 34, 34), 0.04), name="transmission_top")
    shifter(m, 6.2, 2.8, M.chrome)


def transmission_sequential(m):
    gearbox(m, 5.0, M.on(M.brushed((92, 95, 104)), M.dots((40, 41, 45), [(0.2, 0.3), (0.5, 0.3), (0.8, 0.3)], 0.3)), 4.0)
    m.box("trim", -1.1, 4.3, 3.0, 1.1, 4.7, 7.0, M.gold, name="transmission_top")
    shifter(m, 5.6, 5.2, M.flat((206, 34, 36), 0.03), 0)


def transmission_heavy(m):
    gearbox(m, 6.4, coated((62, 84, 62), 0.10), 5.4, ribs=True)
    m.box("trim", 1.9, 1.4, 3.6, 3.4, 3.6, 6.4, coated((62, 84, 62), 0.10), name="power_takeoff")
    shifter(m, 7.0, 5.6)


def transmission_cvt(m):
    m.box("trim", -2.6, 0.8, 0.0, 2.6, 5.0, 0.5, ALU, name="bell_housing")
    m.box("trim", -2.3, 0.6, 0.5, 2.3, 4.6, 4.6, ALU, name="transmission")
    for y, r in ((1.8, 1.4), (3.6, 1.1)):
        P.tube(m, "trim", (2.3, y, 2.4), (2.9, y, 2.4), r, M.brushed((196, 199, 206)), 10, "cvt_cone", "cvt%s" % r)
    P.tube(m, "trim", (0, 2.6, 4.6), (0, 2.6, 6.4), 0.95, ALU, 8, "tail_shaft", "tailcvt")


def transmission_single(m):
    m.box("trim", -2.6, 0.8, 0.0, 2.6, 5.0, 0.5, ALU, name="bell_housing")
    P.tube(m, "trim", (0, 2.9, 0.5), (0, 2.9, 2.6), 2.1, ALU, 12, "reduction_gear", "redg")
    m.box("trim", -1.2, 0.8, 0.6, 1.2, 1.6, 2.4, ALU, name="reduction_gear")
    P.tube(m, "trim", (0, 2.6, 2.6), (0, 2.6, 4.4), 0.95, ALU, 8, "tail_shaft", "tailsg")


# ---------------------------------------------------------------- the drive, made for each frame's length

def heights(f):
    return D.sump(f.size)


def joint(m, x, y, z, r=0.8):
    m.box("trim", x - r, y - r * 0.5, z - 0.5, x + r, y + r * 0.5, z + 0.5, M.iron, name="u_joint")
    m.box("trim", x - r * 0.5, y - r, z - 0.5, x + r * 0.5, y + r, z + 0.5, M.iron, name="u_joint")


def shaft(m, a, b, r, mat):
    joint(m, *a)
    joint(m, *b)
    m.rod("trim", a, b, r, mat, "drive_shaft", square=False)


def half_shafts(m, f, axle, w=None):
    """From the middle out to each wheel."""
    s = f.on
    y, z = f.hub, f.axles[axle]
    for q in (-1, 1):
        m.rod("trim", (q * 1.6, y, z), (q * (s.track - 1.6), y, z), 0.42, M.steel, "axle", square=False)
        for x in (2.4, s.track - 2.4):
            P.tube(m, "trim", (q * x - 0.6, y, z), (q * x + 0.6, y, z), 0.85, M.on(M.rubber, M.slats((44, 44, 48), (20, 20, 22), 0.5, 0.25, vertical=True)), 8, "cv_boot", "cv")


def gearbox_end(f):
    """Where a drive shaft starts: behind the gearbox (or, in a buggy, there isn't one: the engine's at the axle)."""
    return f.engine + 10.6


def drive_shaft(m, f, r, mat):
    y = heights(f) + 2.6
    if f.rear_engine:
        joint(m, 0, f.hub, f.axles[1] - 1.8)
        return
    a, b = f.engine + 12.4, f.diff - 2.4
    if f.single:
        chain(m, f)
    if f.tandem:
        between_axles(m, f, r, mat)
    if b - a > 24:  # in two halves, with a bearing between
        mid = (a + b) / 2
        shaft(m, (0, y, a), (0, y - 0.6, mid), r, mat)
        shaft(m, (0, y - 0.6, mid), (0, f.hub, b), r, mat)
        m.box("trim", -1.6, y - 1.8, mid - 0.6, 1.6, y + 0.4, mid + 0.6, M.black, name="centre_bearing")
    elif b > a + 1:
        shaft(m, (0, y, a), (0, f.hub, b), r, mat)


def chain(m, f):
    """From the differential back to the one wheel behind it."""
    y, a, b = f.hub, f.diff, f.axles[1]
    links = M.on(M.flat((92, 94, 100), 0.10), M.slats((132, 134, 140), (52, 53, 57), 0.5, 0.25, vertical=True))
    for x, z, r in ((2.9, a, 1.0), (2.9, b, 2.1)):
        P.tube(m, "trim", (x - 0.16, y, z), (x + 0.16, y, z), r, M.brushed((196, 199, 206)), 12, "sprocket", "sprocket%s" % r)
    for k in (-1, 1):
        m.rod("trim", (2.9, y + k * 1.0, a), (2.9, y + k * 2.1, b), (0.2, 0.3), links, "chain")
    m.box("trim", 2.5, y + 2.5, a + 1.4, 3.6, y + 2.8, b + 1.0, M.flat((38, 39, 43), 0.05), rot=(-7, 0, 0), name="chain_guard")


def drive_front(m, f):
    half_shafts(m, f, 0)
    y, z = f.hub, f.axles[0]
    m.box("trim", -2.0, y - 1.4, z - 1.4, 2.0, y + 1.2, z + 1.4, ALU, name="transaxle")
    P.tube(m, "trim", (-2.2, y, z), (2.2, y, z), 1.7, ALU, 10, "transaxle", "transaxle")


def between_axles(m, f, r, mat):
    """On from one back axle to the next."""
    for a, b in zip(f.back, f.back[1:]):
        shaft(m, (0, f.hub + 1.2, a + 2.4), (0, f.hub, b - 2.4), r, mat)


def drive_rear(m, f):
    drive_shaft(m, f, 0.62, M.steel)


def drive_rear_carbon(m, f):
    drive_shaft(m, f, 0.72, M.mesh((34, 35, 39), (52, 54, 60), 0.5))


def transfer(m, f, mat, lever=False):
    y = heights(f) + 2.6
    z = f.engine + 11.0 if not f.rear_engine else f.axles[1] - 6
    m.box("trim", -1.6, y - 1.8, z - 1.4, 3.4, y + 1.4, z + 1.4, mat, name="transfer_case")
    P.tube(m, "trim", (2.2, y - 0.6, z - 2.2), (2.2, y - 0.6, z + 1.8), 1.2, mat, 8, "transfer_case", "tcase")
    a = f.axles[0] + 2.0
    if z - 2.4 > a + 2:
        shaft(m, (2.4, y - 0.8, z - 2.6), (1.6, f.hub, a), 0.5, M.steel)
    if lever:
        m.rod("trim", (2.0, y + 1.2, z), (2.4, y + 5.6, z + 0.8), 0.2, M.chrome, "transfer_lever")
        m.box("trim", 1.9, y + 5.2, z + 0.4, 2.9, y + 6.2, z + 1.4, M.flat((206, 34, 36), 0.03), name="transfer_lever")


def drive_all(m, f):
    drive_shaft(m, f, 0.62, M.steel)
    transfer(m, f, ALU)
    half_shafts(m, f, 0)
    y, z = f.hub, f.axles[0]
    P.tube(m, "trim", (0.4, y, z - 1.3), (0.4, y, z + 1.6), 1.5, ALU, 8, "front_differential", "fdiff")


def drive_four(m, f):
    """The truck's kind: a solid front axle, and a lever for the transfer case."""
    s = f.on
    drive_shaft(m, f, 0.75, M.iron)
    transfer(m, f, IRON, True)
    y, z = f.hub, f.axles[0]
    P.tube(m, "trim", (-(s.track - 2.0), y, z), (s.track - 2.0, y, z), 0.8, IRON, 8, "axle_housing", None)
    P.lathe(m, "trim", (1.6, y, z), [(-1.8, 0.9), (-0.9, 1.9), (0.9, 1.9), (1.7, 1.0)], 10, IRON, "axle_housing")
    P.roundel(m, "trim", (1.6, y, z - 1.8), 2, -1, 1.0, IRON, "axle_housing")


def drive_crawler(m, f):
    """Two transfer cases in a row, a lever each, and axles to stand up to it."""
    s = f.on
    drive_shaft(m, f, 0.9, M.iron)
    yellow = M.flat((236, 184, 36), 0.05)
    transfer(m, f, yellow, True)
    y = heights(f) + 2.6
    z = f.engine + 11.0 if not f.rear_engine else f.axles[1] - 6
    m.box("trim", -1.4, y - 1.6, z + 1.4, 3.2, y + 1.2, z + 3.6, ALU, name="transfer_case")
    m.rod("trim", (2.7, y + 1.0, z + 2.4), (3.3, y + 5.2, z + 3.0), 0.2, M.chrome, "transfer_lever")
    m.box("trim", 2.8, y + 4.8, z + 2.6, 3.8, y + 5.8, z + 3.6, M.flat((236, 238, 240), 0.03), name="transfer_lever")
    m.box("trim", -3.4, y - 2.5, z - 2.6, 4.4, y - 2.1, z + 4.4, M.brushed((150, 153, 160)), name="skid_plate")
    h, a = f.hub, f.axles[0]
    P.tube(m, "trim", (-(s.track - 2.0), h, a), (s.track - 2.0, h, a), 1.0, M.flat((52, 54, 60), 0.06), 8, "axle_housing", None)
    P.lathe(m, "trim", (1.6, h, a), [(-1.9, 1.0), (-0.9, 2.2), (0.9, 2.2), (1.8, 1.1)], 10, yellow, "axle_housing")
    P.roundel(m, "trim", (1.6, h, a - 1.95), 2, -1, 1.1, yellow, "axle_housing")
    m.box("trim", 0.2, h - 2.4, a - 2.2, 3.0, h - 1.9, a + 0.6, M.brushed((150, 153, 160)), rot=(-20, 0, 0), pivot=(1.6, h - 2.0, a), name="skid_plate")


def differential(m, c, cover_mat, finned=False):
    """Zero is the middle of the axle."""
    P.lathe(m, "trim", (0, 0, 0), [(-2.0, 0.9), (-1.0, 1.9), (1.0, 2.0), (1.6, 1.6)], 10, c, "differential")
    P.roundel(m, "trim", (0, 0, 1.65), 2, 1, 1.65, cover_mat, "differential")
    P.roundel(m, "trim", (0, 0, -2.0), 2, -1, 0.95, c, "differential")
    for i in range(8):
        t = 2 * math.pi * (i + 0.5) / 8
        bolt(m, 1.35 * math.cos(t), 1.35 * math.sin(t), 1.75, 2, 0.24)
    if finned:
        for y in (-0.9, -0.3, 0.3, 0.9):
            m.box("trim", -1.1, y - 0.12, 1.6, 1.1, y + 0.12, 2.2, cover_mat, name="diff_fin", share="difffin")
    for s in (-1, 1):
        P.tube(m, "trim", (s * 1.7, 0, 0), (s * 2.6, 0, 0), 0.9, c, 8, "differential", "diffarm")


def diff_welded(m):
    """An open one with its cover burned on, by somebody in a hurry."""
    differential(m, M.flat((92, 70, 54), 0.16), M.flat((74, 72, 74), 0.14))
    bead = M.flat((176, 160, 140), 0.18)
    for i in range(14):
        t = 2 * math.pi * i / 14
        r = 1.72 + 0.10 * math.sin(i * 2.7)
        e = 0.24 + 0.07 * math.sin(i * 1.9)
        m.box("trim", r * math.cos(t) - e, r * math.sin(t) - e, 1.35, r * math.cos(t) + e, r * math.sin(t) + e, 1.82, bead, rot=(0, 0, 26 * i), pivot=(r * math.cos(t), r * math.sin(t), 1.6), name="weld_bead")
    m.box("trim", -0.95, -0.2, 1.7, 0.95, 0.2, 2.0, bead, rot=(0, 0, 38), pivot=(0, 0, 1.8), name="weld_bead")
    m.box("trim", -0.95, -0.2, 1.7, 0.95, 0.2, 1.98, bead, rot=(0, 0, -47), pivot=(0, 0, 1.8), name="weld_bead")


def diff_air(m):
    """A finned one, a blue line in to lock it, and what blows it."""
    blue = M.flat((40, 120, 220), 0.03, edged=False)
    differential(m, ALU, M.flat((36, 98, 206), 0.05), True)
    P.tube(m, "trim", (-1.5, 2.9, -0.2), (0.3, 2.9, -0.2), 0.62, M.flat((34, 35, 39), 0.05), 8, "compressor_motor", "compmotor")
    m.box("trim", 0.3, 2.1, -0.8, 1.4, 3.7, 0.4, ALU, name="compressor_head")
    for i in range(3):
        m.box("trim", 0.25, 2.5 + i * 0.42, -0.95, 1.45, 2.66 + i * 0.42, 0.55, M.brushed((206, 209, 216)), name="compressor_fin", share="compfin")
    cable(m, [(1.4, 3.0, -0.2), (2.3, 2.9, 0.4), (2.2, 1.4, 1.0), (1.3, 0.9, 1.4)], 0.15, blue)


# ---------------------------------------------------------------- the exhaust, made for each frame

def pipe(m, pts, r, mat, name="exhaust_pipe"):
    for a, b in zip(pts, pts[1:]):
        m.rod("trim", a, b, r, mat, name, square=False)


def headers(m, f, mat, r=0.42, sides=(1,)):
    """Pipes off the engine's side, down into one."""
    y = heights(f) + 3.6
    ze = f.engine
    for s in sides:
        for i in range(3):
            z = ze - 2.2 + i * 2.0
            pipe(m, [(s * 4.6, y + 0.6, z), (s * 5.6, y - 0.6, z + 0.4), (s * 4.8, y - 3.0, ze + 4.4)], r, mat, "header")
        P.tube(m, "trim", (s * 4.8, y - 3.0, ze + 4.2), (s * 4.8, y - 3.0, ze + 5.6), 0.8, mat, 8, "collector", "collector")


def low(f):
    """How high the exhaust runs: under the rails of anything heavy, between those of the rest."""
    if f.size.heavy:
        return f.size.rail - (5.0 if f.rig else 2.8)
    return f.size.rail - 0.2 if not f.size.tall else f.size.rail + 0.6


def tail_y(f):
    """And where it comes out at the back."""
    return low(f) + 0.2 if f.size.heavy else f.size.sill + 1.5


def side_run(f):
    """Where a pipe along each side starts and ends: along the sills, or whatever's between the wheels of something with some under its cabin."""
    if not f.flat:
        return f.cowl + 3.0, f.bulk - 3.2
    a = f.cowl + f.cabin.wheel + f.size.R + 2.0
    return (a, f.bulk - 1.0) if f.rear_engine else (f.bulk + 1.0, f.back[0] - f.size.R - 3.6)


def exhaust_run(m, f, x, r, mat, sides=(1,), tip=None, tip_r=0.8, cross=False):
    """All the way to the back. (What it comes with for a muffler is a piece of its own, "_can": it goes when a better one's fitted.)"""
    s = f.size
    ze, y0 = f.engine, heights(f) + 0.6
    if f.rear_engine:
        for q in sides:
            y = heights(f)
            pipe(m, [(q * 4.8, y + 0.6, ze + 1.0), (q * 4.8, y + 0.2, f.tail - 1.0)], r, mat)
            P.exhaust(m, q * 4.8, y + 0.4, f.tail + 0.8, tip_r, 2.4, tip)
        return
    y, zb = low(f), f.axles[1]
    up = s.r + 1.2
    end = f.tail - 1.0
    z0 = max(f.cowl + 2.0, ze + 7.0) if f.flat else f.cowl + 2.0
    if cross:  # both sides meet, and go on
        P.tube(m, "trim", (0, y, f.cowl + 6.4), (0, y, f.cowl + 9.6), r * 1.9, mat, 8, "x_pipe", None)
        m.box("trim", -1.7, y - 0.12, f.cowl + 6.0, 1.7, y + 0.12, f.cowl + 10.0, mat, name="x_plate")
    for q in sides:
        meet = [(q * 0.7, y, f.cowl + 6.4), (q * 0.7, y, f.cowl + 9.6), (q * x, y, f.cowl + 13.4)] if cross else []
        pts = [(q * 4.8, y0, ze + 5.4), (q * x, y, z0)] + meet + [(q * x, y, zb - 6.6), (q * x, up - 0.4, zb - 1.0), (q * x, up - 0.6, zb + 1.4), (q * x, s.sill + 1.4, zb + 5.0), (q * x, s.sill + 1.4, end)]
        if f.rear.len - f.rear.axle < 7.6:
            pts = pts[:-2] + [(q * x, s.sill + 1.6, end)]
        if s.heavy:
            pts = pts[:-5] + [(q * x, y, end)]
        pipe(m, pts, r, mat)
        for z in (f.cowl + (3.4 if cross else 5), zb - 7.6):
            m.box("trim", q * x - 0.7, y + r, z - 0.2, q * x + 0.7, y + r + 0.9, z + 0.2, M.rubber, name="exhaust_hanger")
        P.exhaust(m, q * x, tail_y(f), f.tail + 0.4, tip_r, 2.6, tip)


def can(m, f, x, c, sides=(1,), r=1.35, square=True):
    if f.rear_engine:
        x, y, z, half = 4.8, heights(f) + 0.2, f.tail - 3.6, 2.0
    else:
        y, z, half = low(f), f.axles[1] - 9.6, 2.6
    for q in sides:
        x1 = q * x
        if square:
            m.box("trim", x1 - 1.9, y - 0.9, z - half, x1 + 1.9, y + 0.9, z + half, c, name="muffler")
            m.box("trim", x1 - 1.6, y - 1.15, z - half + 0.2, x1 + 1.6, y + 1.15, z + half - 0.2, c, name="muffler")
        else:
            P.tube(m, "trim", (x1, y, z - half), (x1, y, z + half), r, c, 10, "muffler", "muffler%s%s" % (r, half))


def RUSTY(F, rgba):
    M.flat((116, 108, 102), 0.10)(F, rgba)
    rgba[noise(F.P, 1.4, 21) > 0.62, :3] *= np.array([0.78, 0.60, 0.48])


def exhaust_stock(m, f):
    headers(m, f, M.flat((104, 88, 78), 0.12), 0.5)
    exhaust_run(m, f, 4.8, 0.45, RUSTY, (1,), tip_r=0.65)


def exhaust_stock_can(m, f):
    can(m, f, 4.8, M.flat((132, 134, 140), 0.08))


def exhaust_dual(m, f):
    headers(m, f, M.brushed((190, 193, 200)), 0.42, (-1, 1))
    exhaust_run(m, f, 4.8, 0.5, M.brushed((176, 179, 186)), (-1, 1), tip_r=0.95)


def exhaust_dual_can(m, f):
    can(m, f, 4.8, M.brushed((196, 199, 206)), (-1, 1), 1.4, False)


def exhaust_x_pipe(m, f):
    c = M.brushed((206, 209, 216))
    headers(m, f, c, 0.45, (-1, 1))
    exhaust_run(m, f, 4.8, 0.55, c, (-1, 1), M.brushed((176, 179, 186)), 1.05, cross=True)


def exhaust_x_pipe_can(m, f):
    can(m, f, 4.8, M.brushed((168, 172, 180)), (-1, 1), 1.15, False)


def exhaust_straight(m, f):
    headers(m, f, M.flat((62, 64, 70), 0.08), 0.5)
    exhaust_run(m, f, 4.8, 0.62, M.flat((74, 76, 82), 0.08), (1,), M.flat((58, 60, 66), 0.05), 1.25)


def blued(f):
    def blue(F, rgba):
        M.brushed((186, 184, 190), 0.07)(F, rgba)
        t = np.clip((F.z - f.engine) / max(1.0, f.tail - f.engine), 0, 1)
        k = 0.5 + 0.5 * np.sin(F.z * 0.55)
        rgba[..., :3] = rgba[..., :3] * (1 - 0.35 * k[..., None]) + np.array([112, 88, 176.0]) * 0.35 * k[..., None] + 8 * t[..., None]
    return blue


def exhaust_titanium(m, f):
    headers(m, f, blued(f), 0.45, (-1, 1))
    exhaust_run(m, f, 3.4, 0.6, blued(f), (-1, 1), M.flat((206, 122, 60), 0.05), 1.2)


def exhaust_titanium_can(m, f):
    can(m, f, 3.4, blued(f), (-1, 1), 1.3, False)


def zoomies(f):
    """Where each pipe leaves the engine, its bend, and where it ends, on the right: four a side, up and out over the hood."""
    s, y = f.size, heights(f) + 4.2
    for i in range(4):
        z = f.engine - 3.3 + i * 2.1
        yield (4.6, y, z), (6.6, y + 0.9, z + 0.2), (8.8, s.belt + 3.0, z + 1.7)


def exhaust_zoomies(m, f):
    """A pipe for every cylinder, straight up and out through the hood."""
    c = M.on(M.chrome, lambda F, rgba: rgba.__setitem__((..., slice(0, 3)), rgba[..., :3] * np.array([1.0, 0.97, 0.92])))
    for a, b, e in zoomies(f):
        for q in (-1, 1):
            a1, b1, e1 = [(q * p[0], p[1], p[2]) for p in (a, b, e)]
            m.box("trim", a1[0] - 0.3, a1[1] - 0.8, a1[2] - 0.8, a1[0] + 0.3, a1[1] + 0.8, a1[2] + 0.8, M.iron, name="port_flange", share="flange")
            m.rod("trim", a1, b1, 0.62, c, "zoomie", square=False)
            P.tube(m, "trim", b1, e1, 0.66, c, 8, "zoomie", None)
            k = np.array(e1) - np.array(b1)
            k = k / np.linalg.norm(k)
            u = np.cross(k, (0, 0, 1.0))
            u, v = u / np.linalg.norm(u), np.cross(k, u / np.linalg.norm(u))
            m.panel("trim", [tuple(np.array(e1) + k * 0.04 + (u * math.cos(t) + v * math.sin(t)) * 0.5) for t in (math.pi * (j + 0.5) / 4 for j in range(8))], M.void, out=tuple(k), name="zoomie_end")


def exhaust_side(m, f):
    """Pipes along the sills, out ahead of the back wheels."""
    s = f.size
    headers(m, f, M.chrome, 0.45, (-1, 1))
    y, x = low(f) + 0.3, s.W + 0.3
    a, b = side_run(f)
    ze = f.engine
    for q in (-1, 1):
        pipe(m, [(q * 4.8, heights(f) + 0.6, ze + 5.4), (q * (s.W - 1.6), y, a - 2.0), (q * x, y, a)], 0.55, M.chrome)
        P.tube(m, "trim", (q * x, y, a), (q * x, y, b), 1.0, M.on(M.chrome, lambda F, c: c.__setitem__((np.mod(F.z, 1.5) < 0.5) & (np.abs(F.n[0]) > 0.3), (40, 41, 45, 255))), 8, "side_pipe", None)
        P.exhaust(m, q * x, y, b + 1.0, 0.85, 2.4, M.chrome)
        for z in (a + 1.0, b - 1.0):
            m.box("trim", q * (x - 1.2) - 1.0, y - 0.3, z - 0.3, q * (x - 1.2) + 1.0, y + 0.3, z + 0.3, M.black, name="exhaust_hanger")


def stack_at(f, by=0.0):
    """Where a stack stands on the right: how far out, and how far back. Behind the cab, or with nothing but cab or glass there, beside it."""
    if f.size.heavy:
        return f.size.W + 1.5 + by, f.bulk + 1.6
    return f.size.W - 2.0, f.bulk + 1.6


def exhaust_stacks(m, f):
    """Straight up behind the cab, one each side."""
    s = f.size
    headers(m, f, M.flat((104, 88, 78), 0.12), 0.5, (-1, 1))
    y, (x, z) = low(f), stack_at(f)
    top = s.roof + 5.0
    z0 = max(f.cowl + 2.0, f.engine + 7.0) if f.flat else f.cowl + 2.0
    for q in (-1, 1):
        pipe(m, [(q * 4.8, heights(f) + 0.6, f.engine + 5.4), (q * 4.8, y, z0), (q * 4.8, y, z - 1.6), (q * x, y + 1.6, z), (q * x, s.belt, z)], 0.55, M.chrome)
        P.tube(m, "trim", (q * x, s.belt - 3.0, z), (q * x, top - 5.0, z), 1.2, M.on(M.chrome, M.dots((44, 45, 50), [(i / 4, j / 9 + 0.05) for i in range(1, 4) for j in range(9)], 0.22)), 10, "stack_shield", "shield%s" % s.id)
        P.tube(m, "trim", (q * x, top - 5.0, z), (q * x, top, z), 0.8, M.chrome, 8, "stack", "stackpipe")
        P.roundel(m, "trim", (q * x, top + 0.02, z), 1, 1, 0.62, M.void, "stack")


# ---------------------------------------------------------------- steering, suspension, brakes: zero is the middle of the axle's line

def steering(m, s, mat, ball, pump=False, box=False):
    y, x = -0.6, s.track - 2.4
    if box:
        m.box("trim", -5.6, y - 0.6, 1.2, -3.6, y + 2.0, 3.6, IRON, name="steering_box")
        m.rod("trim", (-4.6, y - 0.8, 2.0), (4.6, y - 0.8, 2.0), 0.35, M.iron, "drag_link")
    else:
        P.tube(m, "trim", (-4.0, y, 2.4), (4.0, y, 2.4), 0.62, mat, 8, "steering_rack", None)
        for q in (-1, 1):
            P.tube(m, "trim", (q * 4.0, y, 2.4), (q * 5.4, y, 2.4), 0.75, M.on(M.rubber, M.slats((44, 44, 48), (20, 20, 22), 0.5, 0.25, vertical=True)), 8, "rack_boot", "rackboot")
    for q in (-1, 1):
        m.rod("trim", (q * 5.0, y, 2.3), (q * x, y + 0.2, 1.8), 0.24, M.steel, "tie_rod")
        m.box("trim", q * x - 0.4, y - 0.3, 1.4, q * x + 0.4, y + 0.6, 2.2, ball, name="tie_rod_end")
    m.rod("trim", (-4.4, y + 0.6, 2.6), (-6.0, y + 5.4, 8.0), 0.28, M.steel, "steering_shaft")
    if pump:
        P.tube(m, "trim", (3.0, y + 1.8, 2.4), (3.0, y + 3.0, 2.4), 0.8, ALU, 8, "steering_pump", "spump")
        m.rod("trim", (3.0, y + 1.8, 2.4), (1.4, y + 0.5, 2.4), 0.16, HOSE, "hose")


def coil(m, x, y0, y1, z, r, mat, turns=5, lean=0.0, wire=0.24):
    """A coil spring: a stack of rings, near enough."""
    for i in range(turns):
        t = (i + 0.5) / turns
        m.ring("trim", (x - lean * t, y0 + (y1 - y0) * t, z), r - wire, r + wire * 0.6, wire, 6, mat, 1, "spring", "coil%s%s" % (r, wire), start=30.0 * (i % 2), only=["up", "north", "south"])


def arms(m, x0, x1, y0, y1, mat, w=1.9, r=0.34):
    for q in (-1, 1):
        for z in (-w, w):
            m.rod("trim", (q * x0, y0, z), (q * x1, y1, z * 0.18), r, mat, "control_arm")
        m.box("trim", q * x1 - 0.55, y1 - 0.5, -0.6, q * x1 + 0.55, y1 + 0.5, 0.6, mat, name="ball_joint")
        for z in (-w, w):
            P.tube(m, "trim", (q * x0, y0, z - 0.4), (q * x0, y0, z + 0.4), 0.5, M.rubber, 6, "bushing", "bush")


def knuckle(m, s, mat=None):
    for q in (-1, 1):
        m.box("trim", q * (s.track - 2.3) - 0.5, -1.8, -0.8, q * (s.track - 2.3) + 0.5, 1.9, 0.8, mat or IRON, name="knuckle")
        P.tube(m, "trim", (q * (s.track - 2.2), 0, 0), (q * (s.track - 0.6), 0, 0), 0.8, M.steel, 8, "hub", "hub")


def top(s):
    return {"n": 4.8, "m": 5.6, "s": 4.8, "l": 6.6, "c": 4.6, "k": 5.2, "x": 13.0, "h": 6.0, "b": 5.4}[s.id]


def shock(m, s, spring, body, h, r=0.95, turns=5, adjust=None, foot=-1.0):
    x, xt = s.track - 3.2, {"n": 5.9, "m": 6.9, "s": 6.9, "l": 8.0, "c": 6.1, "k": 6.9, "x": 8.8, "h": 8.8, "b": 9.6}[s.id]
    for q in (-1, 1):
        m.rod("trim", (q * x, foot, 0), (q * xt, h, 0), 0.42, body, "shock", square=False)
        lean = (x - xt) * q * ((h - 0.3) - (foot + 1.0)) / (h - foot)
        xb = q * (x - (x - xt) * 1.0 / (h - foot))
        coil(m, xb, foot + 1.0, h - 0.3, 0, r, spring, turns, lean)
        for y in (foot + 0.9, h - 0.2):
            t = (y - foot) / (h - foot)
            P.tube(m, "trim", (q * (x + (xt - x) * t), y - 0.15, 0), (q * (x + (xt - x) * t), y + 0.15, 0), r + 0.25, adjust or M.black, 8, "spring_perch", "perch%s" % r)


def suspension_stock(m, s):
    arms(m, 4.8, s.track - 2.4, -1.2, -1.5, M.iron)
    knuckle(m, s)
    shock(m, s, M.flat((52, 54, 60), 0.05), M.black, top(s))


def suspension_lowered(m, s):
    arms(m, 4.8, s.track - 2.4, -0.9, -1.5, M.iron)
    knuckle(m, s)
    shock(m, s, M.flat((206, 36, 36), 0.04), M.flat((60, 62, 68), 0.04), top(s), turns=4)


def suspension_coilover(m, s):
    arms(m, 4.8, s.track - 2.4, -1.0, -1.5, M.brushed((186, 189, 196)))
    arms(m, 5.4, s.track - 2.6, 1.8, 1.7, M.brushed((186, 189, 196)), 1.5, 0.28)
    knuckle(m, s, ALU)
    shock(m, s, M.flat((240, 196, 30), 0.04), M.brushed((200, 203, 210)), top(s), 0.85, 6, M.flat((40, 90, 200), 0.04))
    for q in (-1, 1):
        m.box("trim", q * (s.track - 4.6) - 0.5, 0.4, 1.0, q * (s.track - 4.6) + 0.5, 3.0, 2.0, M.flat((40, 90, 200), 0.04), name="reservoir")


def solid_axle(m, s, r=0.85, mat=None):
    P.tube(m, "trim", (-(s.track - 1.8), 0, 0), (s.track - 1.8, 0, 0), r, mat or IRON, 8, "axle_housing", None)
    for q in (-1, 1):
        m.box("trim", q * (s.track - 2.0) - 0.4, -1.4, -1.4, q * (s.track - 2.0) + 0.4, 1.4, 1.4, mat or IRON, name="axle_flange")


def suspension_leaf(m, s, n=4, mat=None, r=0.85):
    solid_axle(m, s, r)
    x = s.track - 4.6
    for q in (-1, 1):
        for i in range(n):
            L = 7.0 - i * 1.35
            y = -0.9 - i * 0.42
            for d in (-1, 1):
                m.rod("trim", (q * x, y, 0), (q * x, y + 1.5 * (L / 7.0) ** 1.6, d * L), (0.19, 0.75), mat or M.flat((62, 64, 70), 0.10), "leaf_spring")
        for d in (-1, 1):
            m.box("trim", q * x - 0.2, -2.8, d * 0.9 - 0.2, q * x + 0.2, 1.2, d * 0.9 + 0.2, M.steel, name="u_bolt")
            m.box("trim", q * x - 0.6, 0.3, d * 7.0 - 0.5, q * x + 0.6, 2.3, d * 7.0 + 0.5, M.iron, name="shackle")
        m.box("trim", q * x - 1.0, -3.0, -1.3, q * x + 1.0, -2.6, 1.3, M.iron, name="spring_plate")
        m.rod("trim", (q * (x - 1.4), -1.4, 1.2), (q * (x - 2.6), 4.6, -0.6), 0.45, M.black, "shock", square=False)


def suspension_heavy(m, s):
    suspension_leaf(m, s, 6, M.flat((78, 60, 48), 0.12), 1.1)


def suspension_lift(m, s):
    """Long-travel: high arms, two shocks a corner."""
    solid_axle(m, s, 0.95, coated((58, 60, 66)))
    red = M.flat((206, 40, 36), 0.04)
    for q in (-1, 1):
        for z in (-2.2, 2.2):
            m.rod("trim", (q * (s.track - 3.4), -0.6, z * 0.3), (q * 4.4, 0.4, z * 3.2), 0.4, red, "link")
        for d in (-1, 1):
            m.rod("trim", (q * (s.track - 3.8), -0.4, d * 1.6), (q * (s.track - 5.2), top(s) + 1.4, d * 0.9), 0.5, M.flat((236, 238, 240), 0.04), "shock", square=False)
            m.rod("trim", (q * (s.track - 4.4), top(s) * 0.45, d * 1.3), (q * (s.track - 5.2), top(s) + 1.4, d * 0.9), 0.62, red, "shock_boot", square=False)
        coil(m, q * (s.track - 6.0), 0.8, top(s) + 0.6, 0, 1.1, M.flat((44, 128, 72), 0.04), 6)


def suspension_crawler(m, s):
    """Four long links and a coilover a corner that's taller than the tire, each with a bottle of its own, and boxes on the axle's ends."""
    yellow, dark = M.flat((236, 184, 36), 0.05), M.flat((52, 54, 60), 0.06)
    big = 1.5 if s.r > 10 else 1.0
    solid_axle(m, s, 1.05 * big, dark)
    h = top(s) + 2.0
    for q in (-1, 1):
        m.box("trim", q * (s.track - 2.4) - 0.9, -1.5 * big, -1.7 * big, q * (s.track - 2.4) + 0.9, 2.5 * big, 1.7 * big, yellow, name="portal_box")
        for i in range(4):
            y, z = (-1.0 + 3.0 * (i // 2)) * big, (-1.2 + 2.4 * (i % 2)) * big
            m.box("trim", q * (s.track - 1.45) - 0.12, y - 0.22, z - 0.22, q * (s.track - 1.45) + 0.12, y + 0.22, z + 0.22, M.steel, name="portal_bolt", share="portalbolt")
        x, xt = s.track - 4.0, s.track - 5.6
        for d in (-1, 1):
            m.rod("trim", (q * (x - 0.4), -0.7 * big, d * 0.9), (q * 4.2, 0.6, d * 8.6), 0.42 * big ** 0.5, yellow, "link", square=False)
            P.tube(m, "trim", (q * 4.2 - 0.6, 0.6, d * 8.6), (q * 4.2 + 0.6, 0.6, d * 8.6), 0.62, M.rubber, 8, "link_end", "linkend")
        lean = q * (x - xt) * 0.74
        m.rod("trim", (q * x, 0.6 * big, -1.0), (q * xt, h, -0.6), 0.30 * big, M.chrome, "shock_rod", square=False)
        coil(m, q * (x - 0.3), 1.2 * big, h - 0.9, -0.85, 1.02 * big, M.flat((232, 234, 238), 0.04), 8, lean, 0.2 * big)
        P.tube(m, "trim", (q * xt, h - 0.5, -0.6), (q * xt, h + 0.1, -0.6), 1.25 * big, dark, 8, "spring_perch", "crawlperch")
        P.tube(m, "trim", (q * (x - 0.6), 1.6, 1.8), (q * (xt - 0.2), h - 1.2, 1.5), 0.55 * big, M.brushed((206, 209, 216)), 8, "reservoir", None)
        cable(m, [(q * (xt - 0.2), h - 1.0, 1.4), (q * xt, h + 0.7, 0.6), (q * xt, h + 0.1, -0.4)], 0.14, HOSE)
        m.rod("trim", (q * (x - 1.2), 0.4, 0.4), (q * (xt - 0.9), h * 0.8, 0.2), 0.14, M.flat((206, 40, 36), 0.05), "limit_strap")


def suspension_monster(m, s):
    """An axle on four long bars, and four shocks a corner as long as they'll go: for landing on, not for riding on."""
    k = 1.7 if s.r > 10 else 1.0
    h = top(s) + (0.0 if k > 1 else 1.6)
    paint, blue = M.flat((216, 218, 224), 0.05), M.flat((36, 98, 206), 0.04)
    solid_axle(m, s, 0.95 * k, M.flat((52, 54, 60), 0.06))
    P.tube(m, "trim", (0, 0, -1.6 * k), (0, 0, 1.6 * k), 1.9 * k, M.flat((52, 54, 60), 0.06), 10, "axle_center", None)
    for q in (-1, 1):
        x, xt = s.track - (7.0 if k > 1 else 4.0), 9.0 if k > 1 else s.track - 5.2
        P.tube(m, "trim", (q * (s.track - 3.2 * k), 0, 0), (q * (s.track - 1.6 * k), 0, 0), 1.7 * k, paint, 10, "axle_planet", None)
        for d in (-1, 1):
            # the bars, from under and over the axle to the frame's middle
            m.rod("trim", (q * (x - 0.6), -0.9 * k, d * 0.8), (q * 7.4, 0.4 + (2.2 if k > 1 else 0.0), d * 8.8), 0.40 * k ** 0.5, paint, "link", square=False)
            for e in (0.55, 1.5):
                a, b = (q * x, 0.6, d * e * 1.1 * k), (q * xt, h, d * e * 0.9 * k)
                m.rod("trim", a, b, 0.24 * k, M.chrome, "shock_rod", square=False)
                c = [a[i] + (b[i] - a[i]) * 0.44 for i in range(3)]
                m.rod("trim", c, b, 0.46 * k, blue, "shock", square=False)
        m.rod("trim", (q * (x - 0.8), 0.2, 0), (q * (xt - 0.6), h * 0.72, 0), 0.16, M.flat((226, 60, 40), 0.05), "limit_strap")


def suspension_air(m, s):
    arms(m, 4.8, s.track - 2.4, -0.8, -1.5, M.black)
    knuckle(m, s)
    for q in (-1, 1):
        x = s.track - 4.6
        for i in range(3):
            P.tube(m, "trim", (q * x, 0.1 + i * 1.1, 0), (q * x, 1.0 + i * 1.1, 0), 1.35, M.rubber, 10, "air_bag", "airbag")
        P.tube(m, "trim", (q * x, 3.3, 0), (q * x, 3.8, 0), 1.45, ALU, 10, "air_bag_top", "airbagtop")
        cable(m, [(q * x, 3.8, 0), (q * (x - 1.2), 4.6, 1.0), (q * 3.0, 3.0, 2.6)], 0.14, M.flat((40, 120, 220), 0.03, edged=False))
    P.tube(m, "trim", (-3.0, 2.4, 2.6), (3.0, 2.4, 2.6), 0.85, M.brushed((200, 203, 210)), 8, "air_tank", "airtank")


def suspension_hydraulic(m, s):
    """Chrome rams on short coils, a pump and its tank between them, and braided hoses out to each side."""
    chrome, gold = M.chrome, M.brushed((214, 168, 62))
    arms(m, 4.8, s.track - 2.4, -0.9, -1.5, chrome)
    knuckle(m, s, M.brushed((150, 153, 160)))
    h, x, xt = top(s), s.track - 3.4, s.track - 5.0
    for q in (-1, 1):
        at = lambda y: q * (x + (xt - x) * (y + 1.0) / (h + 1.0))
        m.rod("trim", (q * x, -1.0, 0), (at(h), h, 0), 0.42, chrome, "ram", square=False)
        coil(m, at(-0.2), -0.6, 1.0, 0, 1.0, gold, 3)
        P.tube(m, "trim", (at(1.9), 1.2, 0), (at(1.9), h - 0.5, 0), 0.92, chrome, 10, "cylinder", "hydrocylinder")
        for y in (1.25, h - 0.55):
            P.tube(m, "trim", (at(1.9), y - 0.18, 0), (at(1.9), y + 0.18, 0), 1.12, gold, 10, "cylinder_ring", "hydroring")
        cable(m, [(at(1.9), h - 1.1, 0.8), (q * 4.0, h - 0.6, 2.0), (q * 1.7, 2.9, 2.9)], 0.17, M.on(M.steel, M.slats((196, 199, 206), (120, 124, 132), 0.4, 0.4)))
    m.box("trim", -2.0, 1.1, 2.2, 2.0, 2.7, 3.6, M.brushed((200, 203, 210)), name="pump_block")
    P.tube(m, "trim", (-1.9, 3.3, 2.9), (1.9, 3.3, 2.9), 0.85, chrome, 10, "pump_tank", "pumptank")
    for q in (-1, 1):
        P.tube(m, "trim", (q * 2.0, 1.9, 2.9), (q * 3.5, 1.9, 2.9), 0.62, M.flat((34, 35, 39), 0.05), 8, "pump_motor", "pumpmotor")
        P.tube(m, "trim", (q * 3.5, 1.9, 2.9), (q * 3.7, 1.9, 2.9), 0.7, gold, 8, "pump_motor", "pumpcap")


def sway_bar(m, s, r, mat, ends):
    x, y = s.track - 3.4, -0.2
    m.rod("trim", (-x + 1.2, y, -2.8), (x - 1.2, y, -2.8), r, mat, "sway_bar", square=False)
    for q in (-1, 1):
        m.rod("trim", (q * (x - 1.2), y, -2.8), (q * x, y - 0.6, -0.8), r, mat, "sway_bar", square=False)
        m.rod("trim", (q * x, y - 0.8, -0.8), (q * x, y + 1.4, -0.8), 0.2, M.steel, "drop_link")
        m.box("trim", q * 4.6 - 0.6, y - 0.5, -3.4, q * 4.6 + 0.6, y + 0.6, -2.2, ends, name="sway_bush")


# brakes: one corner, on the left; its wheel's axle is at zero and the hub faces -x

def brake_drum(m):
    P.tube(m, "trim", (-1.0, 0, 0), (0.6, 0, 0), 2.6, M.on(M.flat((90, 80, 72), 0.12), M.slats((98, 88, 80), (74, 66, 60), 1.0, 0.5, vertical=True)), 14, "brake_drum", "drum")
    m.box("trim", 0.6, -2.3, -2.3, 0.8, 2.3, 2.3, M.iron, name="backing_plate")
    for i in range(5):
        t = 2 * math.pi * i / 5
        bolt(m, -1.1, 1.1 * math.cos(t), 1.1 * math.sin(t), 0, 0.26)


def rotor(m, R, face, caliper, big=False, hat=(120, 123, 130), text=None):
    def f(F, rgba):
        rr, th = np.hypot(F.y, F.z), np.arctan2(F.z, F.y)
        c = M.col(face)
        rgba[..., :3] = c * (1 + 0.05 * np.sin(rr * 11))[..., None]
        if big:
            hole = (np.mod(th * 10 / (2 * math.pi) + rr * 0.22, 1.0) < 0.26) & (np.mod(rr, 0.9) < 0.42) & (rr > R * 0.5) & (rr < R * 0.95)
            rgba[hole, :3] = c * 0.4
        rgba[rr < R * 0.46, :3] = hat
    for x, d in ((-0.35, -1), (0.35, 1)):
        P.roundel(m, "trim", (x, 0, 0), 0, d, R, f, "brake_disc")
    m.ring("trim", (0, 0, 0), R - 0.25, R, 0.34, 14, M.flat((70, 72, 78), 0.1), 0, "brake_disc", "rotoredge%s" % R)
    P.tube(m, "trim", (-0.9, 0, 0), (0.2, 0, 0), R * 0.42, M.flat(hat, 0.05), 10, "brake_hat", "hat%s" % R)
    h = 1.5 if big else 1.1
    m.box("trim", -0.9, -h, -R - 0.35, 0.95, h, -R + 1.05, {"*": caliper, "west": M.on(caliper, M.letters(text, (240, 240, 236))) if text else caliper}, name="caliper")


def brake_disc(m):
    rotor(m, 2.5, (150, 153, 160), M.flat((104, 107, 113), 0.06))


def brake_sport(m):
    rotor(m, 2.8, (168, 171, 178), M.flat((206, 32, 34), 0.04), True)


def brake_ceramic(m):
    rotor(m, 2.95, (84, 86, 92), M.flat((240, 190, 30), 0.04), True, (190, 193, 200))


def one(fn, *a, **k):
    return ("one", lambda m: fn(m, *a, **k))


PARTS = {k: ("one", globals()[k]) for k in ENGINES if k in globals()}  # (the rest are in custom_rigs.py)
PARTS |= {
    "intake_stock": one(intake_stock), "intake_cold_air": one(intake_cold_air), "intake_carburetors": one(intake_carburetors), "intake_stacks": one(intake_stacks),
    "turbo_single": one(turbo_single), "turbo_twin": one(turbo_twin), "supercharger_roots": one(supercharger_roots), "supercharger_centrifugal": one(supercharger_centrifugal),
    "ignition_distributor": one(ignition_distributor), "ignition_coils": one(ignition_coils), "ignition_race": one(ignition_race),
    "alternator_stock": one(alternator, (150, 153, 160)), "alternator_high": one(alternator, (206, 209, 216), (206, 40, 40), 1.25),
    "radiator_small": one(radiator_small), "radiator_standard": one(radiator_standard), "radiator_large": one(radiator_large), "radiator_race": one(radiator_race),
    "battery_standard": one(battery, (38, 39, 43), (60, 62, 68)), "battery_heavy": one(battery, (40, 74, 150), (206, 209, 214), 5.4, 3.0, 3.0, "AGM"),
    "battery_lithium": one(battery, (182, 30, 32), (34, 35, 38), 3.4, 2.4, 2.0, "LI"),
    "nitrous_single": one(nitrous, 1), "nitrous_twin": one(nitrous, 2),
    "tank_small": one(tank, 8.0, 2.6, 4.0, coated((96, 99, 105))), "tank_standard": one(tank, 11.0, 2.9, 5.0, coated((104, 107, 113))),
    "tank_long_range": one(tank, 14.0, 3.6, 5.6, coated((64, 66, 72))),
    "tank_race": one(tank, 9.0, 3.8, 4.8, M.on(M.flat((34, 35, 39), 0.05), M.mesh((30, 31, 34), (44, 46, 51), 1.0)), False, False),
    "pack_small": one(battery_pack, 12.0, 2.2, 9.0, 3), "pack_large": one(battery_pack, 14.0, 2.6, 14.0, 5),
    "pump_mechanical": one(pump_mechanical), "pump_electric": one(pump_electric), "pump_high_flow": one(pump_electric, (176, 34, 36), 2, 0.75),
    "transmission_auto3": one(transmission_auto3), "transmission_auto8": one(transmission_auto8), "transmission_manual4": one(transmission_manual4),
    "transmission_manual5": one(transmission_manual5), "transmission_manual6": one(transmission_manual6), "transmission_sequential": one(transmission_sequential),
    "transmission_heavy": one(transmission_heavy), "transmission_cvt": one(transmission_cvt), "transmission_single": one(transmission_single),
    "drive_front": ("frame", drive_front), "drive_rear": ("frame", drive_rear), "drive_rear_carbon": ("frame", drive_rear_carbon), "drive_all": ("frame", drive_all), "drive_four": ("frame", drive_four), "drive_crawler": ("frame", drive_crawler),
    "diff_open": one(differential, IRON, IRON), "diff_limited": one(differential, CAST, M.flat((176, 34, 36), 0.05)), "diff_locking": one(differential, ALU, M.brushed((200, 203, 210)), True),
    "diff_welded": one(diff_welded), "diff_air": one(diff_air),
    "exhaust_stock": ("frame", exhaust_stock), "exhaust_dual": ("frame", exhaust_dual), "exhaust_straight": ("frame", exhaust_straight), "exhaust_side": ("frame", exhaust_side),
    "exhaust_stacks": ("frame", exhaust_stacks), "exhaust_titanium": ("frame", exhaust_titanium), "exhaust_x_pipe": ("frame", exhaust_x_pipe), "exhaust_zoomies": ("frame", exhaust_zoomies),
    "exhaust_stock_can": ("frame", exhaust_stock_can), "exhaust_dual_can": ("frame", exhaust_dual_can), "exhaust_titanium_can": ("frame", exhaust_titanium_can), "exhaust_x_pipe_can": ("frame", exhaust_x_pipe_can),
    "steering_manual": ("steer", lambda m, s: steering(m, s, IRON, M.iron, box=True)), "steering_power": ("steer", lambda m, s: steering(m, s, ALU, M.iron, True)),
    "steering_quick": ("steer", lambda m, s: steering(m, s, M.brushed((206, 209, 216)), M.flat((40, 90, 200), 0.04))),
    "suspension_leaf": ("axle", suspension_leaf), "suspension_stock": ("axle", suspension_stock), "suspension_lowered": ("axle", suspension_lowered),
    "suspension_coilover": ("axle", suspension_coilover), "suspension_air": ("axle", suspension_air), "suspension_lift": ("axle", suspension_lift),
    "suspension_monster": ("axle", suspension_monster), "suspension_crawler": ("axle", suspension_crawler),
    "suspension_heavy": ("axle", suspension_heavy), "suspension_hydraulic": ("axle", suspension_hydraulic),
    "sway_bar_steel": ("axle", lambda m, s: sway_bar(m, s, 0.32, M.black, M.rubber)), "sway_bar_race": ("axle", lambda m, s: sway_bar(m, s, 0.45, M.flat((206, 40, 36), 0.04), M.brushed((200, 203, 210)))),
    "brake_drum": one(brake_drum), "brake_disc": one(brake_disc), "brake_sport": one(brake_sport), "brake_ceramic": one(brake_ceramic),
}
