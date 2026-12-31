"""What makes a custom motorcycle go: engines and what bolts to them, gearboxes, chains, exhausts, and what feeds, cools and starts them.

An engine's built from its foot: the middle of the crank is at bike_dims' `crank` (y, z), its front to -z. Its back goes up against
the gearbox, which is where the gearbox's zero is."""
import math

import numpy as np

import bike_dims as D
import mats as M
import parts as P
from bike_frames import path
from bike_wheels import SPROCKETS
from custom_frames import bolt, coated, tube

CAST, DARK, ALU, IRON = coated((150, 153, 160), 0.07), coated((62, 64, 70), 0.08), M.brushed((186, 189, 196), 0.07), M.flat((78, 80, 86), 0.08)
BLACK, GOLD, STEEL = M.flat((34, 35, 38), 0.05), M.brushed((214, 170, 74), 0.06), M.steel
HOSE, WIRE, HV = M.flat((28, 28, 31), 0.05, edged=False), M.flat((206, 36, 40), 0.04, edged=False), M.flat((240, 126, 24), 0.03, edged=False)


def fins(c, size=0.75, gap=0.42):
    c = np.array(c, float)
    return M.slats(tuple(c), tuple(c * 0.36), size, size * gap)


def cooled(m, x0, y0, z0, x1, y1, z1, c, n, out=0.45, core=None, name="cylinder"):
    """An air-cooled barrel: a core with a stack of fins round it."""
    m.box("trim", x0 + out, y0, z0 + out, x1 - out, y1, z1 - out, core or M.flat(tuple(int(v * 0.5) for v in c), 0.05), name=name)
    t = (y1 - y0) / n
    for i in range(n):
        m.box("trim", x0, y0 + t * (i + 0.18), z0, x1, y0 + t * (i + 0.62), z1, M.flat(c, 0.04), name="fin", share="fin%s%s" % (x1 - x0, n))


def side_cover(m, s, x, y, z, r, mat, deep=0.7, n=14, badge=None):
    """A round cover on one side of the crankcase."""
    P.tube(m, "trim", (s * x, y, z), (s * (x + deep), y, z), r, mat, n, "engine_cover", "ec%s%s" % (r, deep))
    P.tube(m, "trim", (s * (x + deep), y, z), (s * (x + deep + 0.2), y, z), r * 0.6, badge or mat, n, "engine_cover", "ecb%s" % r)
    for i in range(5):
        t = 2 * math.pi * (i + 0.5) / 5
        bolt(m, s * (x + deep), y + r * 0.82 * math.cos(t), z + r * 0.82 * math.sin(t), 0, 0.2)


def crankcase(m, e, w, y1, mat, cover, r=1.9):
    """The bottom end: a case, a sump, the clutch's cover on the right and the front sprocket's side on the left."""
    y, z = e.crank
    h = e.half
    m.box("trim", -w, 0.7, -h + 0.3, w, y1, h, mat, name="crankcase")
    m.box("trim", -w * 0.7, 0, -h + 1.0, w * 0.7, 0.8, h - 0.4, mat, name="sump")
    m.box("trim", -w - 0.08, y - 0.2, -h + 0.2, w + 0.08, y + 0.1, h - 0.05, M.steel, name="case_seam")
    side_cover(m, 1, w, y, z + 0.4, min(r, h - 0.2), cover)
    P.tube(m, "trim", (w * 0.4, 1.5, -h + 0.3), (w * 0.4, 1.5, -h - 0.7), 0.62, M.flat((226, 226, 220), 0.03) if w > 2.2 else M.chrome, 8, "oil_filter")
    for s in (-1, 1):
        for dz in (-h + 0.9, h - 0.6):
            bolt(m, s * (w + 0.04), 1.2, dz, 0, 0.24)


def plug(m, x, y, z, ax=1, s=1):
    d = np.eye(3)[ax] * s
    p = np.array((x, y, z), float)
    m.rod("leaf_trim", p, p + d * 0.7, 0.2, M.flat((236, 236, 232), 0.03), "spark_plug")


# ---------------------------------------------------------------- engines

def engine_mower(m, e):
    """Off a lawnmower: a slanted cylinder, a pull cord and a tin fan cover."""
    red = coated((186, 40, 36), 0.05)
    m.box("trim", -1.9, 0, -1.8, 1.5, 3.9, 1.8, ALU, name="crankcase")
    with m.placed((-18, 0, 0), (0, 3.0, 0)):
        cooled(m, -1.5, 3.4, -1.9, 1.5, 5.6, 1.1, (172, 175, 181), 5)
        m.box("trim", -1.3, 5.6, -1.7, 1.3, 6.2, 0.9, ALU, name="cylinder_head")
        plug(m, 0, 5.9, -1.6, 2, -1)
    P.tube(m, "trim", (-2.6, 2.6, 0), (-1.8, 2.6, 0), 2.2, red, 12, "fan_cover")
    P.tube(m, "trim", (-3.0, 2.6, 0), (-2.6, 2.6, 0), 1.3, M.on(BLACK, M.slats((52, 53, 58), (20, 20, 22), 0.5, 0.25)), 10, "pull_start")
    m.rod("trim", (-3.0, 3.6, -0.6), (-3.0, 4.6, -1.3), (0.2, 0.7), BLACK, "pull_handle")
    m.box("trim", -1.9, 4.6, -1.4, -1.0, 6.8, 1.6, red, name="cooling_shroud")
    m.box("trim", 1.4, 1.4, 0.2, 2.3, 3.4, 1.9, IRON, name="gear_case")
    P.tube(m, "trim", (1.4, 1.2, -1.2), (2.4, 1.2, -1.2), 0.45, M.flat((240, 206, 40), 0.03), 8, "oil_plug")


def engine_two_stroke(m, e):
    """All fins and no valves."""
    crankcase(m, e, 1.9, 3.6, DARK, M.flat((170, 140, 90), 0.05), 1.7)
    cooled(m, -2.1, 3.6, -1.9, 2.1, 6.6, 1.9, (164, 167, 174), 6)
    m.box("trim", -1.7, 6.6, -1.5, 1.7, 7.1, 1.5, ALU, name="cylinder_head")
    for i in range(5):  # a sunburst head
        m.box("trim", -1.7 + i * 0.75, 7.0, -1.6, -1.45 + i * 0.75, 7.7, 1.6, ALU, name="head_fin", share="headfin")
    plug(m, 0, 7.2, 0)
    m.box("trim", -0.8, 3.7, -2.2, 0.8, 5.1, -1.6, IRON, name="exhaust_port")
    m.box("trim", -0.8, 3.7, 1.4, 0.8, 5.1, 2.0, BLACK, name="reed_block")


def engine_thumper(m, e):
    """One big piston."""
    crankcase(m, e, 2.1, 3.7, CAST, M.flat((170, 140, 90), 0.05))
    with m.placed((-6, 0, 0), (0, 3.6, 0)):
        cooled(m, -1.9, 3.6, -1.8, 1.9, 6.0, 1.7, (150, 153, 160), 4)
        m.box("trim", -1.9, 6.0, -1.8, 1.9, 7.6, 1.6, CAST, name="cylinder_head")
        m.box("trim", -1.6, 7.6, -1.5, 1.6, 8.6, 1.3, {"*": M.flat((176, 34, 32), 0.05), "up": M.on(M.flat((176, 34, 32), 0.05), M.letters("450", (236, 236, 232)))}, name="valve_cover")
        for x in (-1.75, 1.75):
            m.box("trim", x - 0.15, 6.3, -0.8, x + 0.15, 7.3, 0.6, BLACK, name="cam_plug")
    m.box("trim", -0.7, 5.8, -2.2, 0.7, 7.1, -1.6, IRON, name="exhaust_port")
    m.rod("trim", (1.5, 1.8, -1.9), (1.7, 6.2, -1.7), 0.16, M.steel, "oil_line")


def upright(m, e, w, colour, head, cover, badge, lean, tall=3.0, finned=True, lines=0):
    """Cylinders side by side across the bike, leaning forward by `lean`."""
    crankcase(m, e, w * 0.72, 3.9, colour, DARK if colour is CAST else CAST, 2.0)
    with m.placed((-lean, 0, 0), (0, 3.6, 0)):
        if finned:
            cooled(m, -w + 0.3, 3.8, -1.7, w - 0.3, 3.4 + tall, 1.6, (158, 161, 168), 4)
        else:
            m.box("trim", -w + 0.4, 3.8, -1.6, w - 0.4, 3.4 + tall, 1.5, colour, name="cylinder_block")
        y = 3.4 + tall
        m.box("trim", -w + 0.1, y, -1.8, w - 0.1, y + 1.4, 1.7, head, name="cylinder_head")
        for z in (-0.95, 0.85):  # two camshafts
            m.box("trim", -w, y + 1.4, z - 0.72, w, y + 2.2, z + 0.72, cover, name="cam_cover")
            for s in (-1, 1):
                P.roundel(m, "trim", (s * (w + 0.03), y + 1.75, z), 0, s, 0.48, M.steel, "cam_end", "camend")
        m.box("trim", -w * 0.5, y + 1.5, -0.3, w * 0.5, y + 1.9, 0.2, {"*": BLACK, "up": M.on(BLACK, badge)} if badge else BLACK, name="plug_cover")


def engine_parallel_twin(m, e):
    upright(m, e, 3.0, CAST, CAST, M.chrome, M.letters("TWIN", (230, 230, 226)), 4)
    ports(m, e)


def engine_triple(m, e):
    upright(m, e, 3.5, DARK, DARK, M.flat((46, 48, 53), 0.05), M.letters("TRIPLE", (226, 176, 60)), 10, finned=False)
    ports(m, e)


def engine_inline_four(m, e):
    upright(m, e, 4.0, CAST, ALU, M.flat((44, 46, 50), 0.05), M.letters("16V DOHC", (222, 60, 50)), 16, finned=False)
    ports(m, e)


def ports(m, e):
    for x, y, z in e.ports:
        m.box("trim", x - 0.6, y - 0.6, z - 0.4, x + 0.6, y + 0.6, z + 0.5, IRON, name="exhaust_port", share="export")


def vee(m, e, case, barrel, rocker, spread=23.0, tall=0.0, r=1.7, badge=None):
    """Two barrels in a V along the bike, with their pushrods out in the open on the right."""
    y, z = e.crank
    h = e.half
    w = 2.0 if e.size < 4 else 2.2
    m.box("trim", -w, 0.8, -h + 0.7, w, 4.4, h, case, name="crankcase")
    m.box("trim", -w * 0.7, 0, -h + 1.6, w * 0.7, 0.9, h - 0.8, case, name="sump")
    # the gear cover on the right, and the primary's on the left
    side_cover(m, 1, w, y, z - 0.3, 2.0, rocker, 0.6, badge=badge)
    m.box("trim", w, y - 0.8, z + 0.6, w + 0.55, y + 1.2, h - 0.3, rocker, name="gear_cover")
    for s in (-1, 1):
        with m.placed((s * spread, 0, 0), (0, y, z)):
            y0, y1 = y + 1.5, y + 4.1 + tall
            cooled(m, -r - 0.3, y0, z - r, r + 0.3, y1, z + r, barrel, 6, 0.4)
            m.box("trim", -r - 0.35, y1, z - r - 0.05, r + 0.35, y1 + 0.75, z + r + 0.05, case, name="cylinder_head")
            m.box("trim", -r - 0.2, y1 + 0.75, z - r + 0.1, r + 0.2, y1 + 1.5, z + r - 0.1, rocker, name="rocker_cover")
            m.box("trim", -r + 0.3, y1 + 1.5, z - r + 0.6, r - 0.3, y1 + 1.8, z + r - 0.6, rocker, name="rocker_cover")
            for q in (-0.45, 0.45):
                tube(m, (w + 0.2, y + 1.1, z + q * 1.5), (r + 0.35, y1 + 0.5, z + q), 0.2, M.chrome, name="pushrod")
            plug(m, -r - 0.3, y1 + 0.3, z, 0, -1)
    ports(m, e)


def engine_vtwin(m, e):
    vee(m, e, CAST, (166, 169, 176), M.chrome)


def engine_big_vtwin(m, e):
    vee(m, e, DARK, (52, 54, 60), M.chrome, 22.5, 0.25, 1.85, M.on(M.chrome, M.label("114", (30, 30, 34), None, size=0.2)))


def engine_hub_motor(m, e):
    """A motor across the frame, its controller on top."""
    y, z = e.crank
    P.tube(m, "trim", (-2.4, y, z), (2.4, y, z), 2.3, M.on(M.brushed((126, 130, 140), 0.06, edged=False), fins((126, 130, 140))), 16, "motor")
    for s in (-1, 1):
        P.tube(m, "trim", (s * 2.3, y, z), (s * 2.7, y, z), 2.45, ALU, 16, "motor_end", "motorend")
        P.tube(m, "trim", (s * 2.7, y, z), (s * 2.85, y, z), 1.0, HV if s > 0 else BLACK, 10, "motor_hub", "motorhub")
    m.box("trim", -2.2, 5.3, -2.2, 2.2, 6.6, 2.0, {"*": coated((52, 54, 60)), "up": M.on(fins((74, 77, 84)), M.letters("HV", (240, 200, 40)))}, name="controller")
    m.box("trim", -1.8, 0, -1.4, 1.8, 1.0, 2.3, ALU, name="motor_mount")
    m.box("trim", -2.2, 0.8, 1.2, 2.2, 5.0, 2.4, ALU, name="motor_mount")
    for x in (-1.2, 0, 1.2):
        path(m, [(x, 5.8, -2.1), (x, 5.2, -2.9), (x, 3.6, -2.4)], 0.2, HV, name="cable")


def engine_hub_dual(m, e):
    """As wide as a four, with two windings in the one can and a controller for each."""
    y, z = e.crank
    P.tube(m, "trim", (-3.4, y, z), (3.3, y, z), 2.4, M.on(M.brushed((104, 108, 118), 0.06, edged=False), fins((104, 108, 118))), 16, "motor", "bigmotor")
    P.tube(m, "trim", (-0.35, y, z), (0.35, y, z), 2.55, M.brushed((204, 118, 66)), 16, "motor_band", "motorband")
    for a, b in ((-3.75, -3.3), (3.2, 3.7)):
        P.tube(m, "trim", (a, y, z), (b, y, z), 2.55, ALU, 16, "motor_end", "bigmotorend")
    P.tube(m, "trim", (3.7, y, z), (3.95, y, z), 1.1, HV, 10, "motor_hub", "bigmotorhub")
    P.tube(m, "trim", (-3.95, y, z), (-3.75, y, z), 1.1, BLACK, 10, "motor_hub", "bigmotorhub")
    dark = coated((52, 54, 60))
    for s in (-1, 1):
        a, b = sorted((s * 0.15, s * 3.3))
        m.box("trim", a, 5.45, -2.3, b, 6.6, 2.1, {"*": dark, "up": M.on(fins((74, 77, 84)), M.letters("HV", (240, 200, 40)))}, name="controller")
        for x in (0.8, 1.7, 2.6):
            path(m, [(s * x, 5.9, -2.2), (s * x, 5.3, -2.95), (s * x, 3.7, -2.5)], 0.2, HV, name="cable")
    m.box("trim", -2.4, 0, -1.5, 2.4, 0.9, 2.5, ALU, name="motor_mount")
    m.box("trim", -2.8, 0.7, 1.4, 2.8, 5.2, 2.6, ALU, name="motor_mount")


# ---------------------------------------------------------------- what feeds it: made for each engine, at its foot

def throats(e):
    """For each carburetor: where it bolts on, and with `placed`, a way out of the engine that's always +z."""
    return e.intakes


def at_port(m, e, p):
    """What's built with this points straight out of the port: back, or to the right for a V-twin."""
    return m.placed((0, 90 if e.side else 0, 0), (0, 0, 0), p)


def runner(m, L=1.3, r=0.5, mat=None):
    P.tube(m, "trim", (0, 0, -0.2), (0, 0, L), r, mat or ALU, 8, "intake_runner", "runner%s" % L)
    P.tube(m, "trim", (0, 0, 0.3), (0, 0, 0.6), r + 0.12, HOSE, 8, "intake_boot", "boot")


def bowl(m, z=1.2):
    m.box("trim", -0.55, -1.2, z - 0.55, 0.55, 0.5, z + 0.55, ALU, name="carburetor", share="carb")
    m.box("trim", -0.42, -1.6, z - 0.42, 0.42, -1.1, z + 0.42, M.flat((202, 178, 118), 0.07), name="float_bowl", share="bowl")


def intake_airbox(m, e):
    """One box for all of them."""
    for p in throats(e):
        with at_port(m, e, p):
            runner(m, 1.4)
            bowl(m, 0.9)
    x, y, z = np.mean(e.intakes, 0)
    if e.side:
        m.box("trim", x + 1.2, y - 1.9, z - 2.3, x + 2.7, y + 1.7, z + 2.3, {"*": BLACK, "east": M.on(BLACK, M.slats((52, 53, 58), (30, 31, 34), 1.0, 0.5))}, name="airbox")
        return
    w = max(1.5, max(p[0] for p in e.intakes) + 0.9)
    m.box("trim", x - w, y - 1.5, z + 1.3, x + w, y + 1.5, z + 3.3, {"*": BLACK, "up": M.on(BLACK, M.slats((52, 53, 58), (30, 31, 34), 1.0, 0.5))}, name="airbox")
    for s in (-1, 1):
        m.box("trim", x + s * w - 0.15, y + 0.4, z + 1.9, x + s * w + 0.15, y + 1.1, z + 2.5, M.steel, name="clip")


def intake_teardrop(m, e):
    """A polished cover, the shape of a drop."""
    x, y, z = np.mean(e.intakes, 0)
    for p in throats(e):
        with at_port(m, e, p):
            runner(m, 1.2)
            bowl(m, 0.8)
    where = (x, y, z) if e.side else (max(p[0] for p in e.intakes) + 0.6, y, z + 1.8)
    with m.placed((0, 0, 0), (0, 0, 0), where):
        x0 = 1.2 if e.side else 0.0
        if not e.side:
            m.box("trim", -where[0] * 2 + 0.4, -1.3, -1.4, 0.2, 1.3, 1.3, BLACK, name="airbox")
        for r, zz in ((1.75, -0.8), (1.35, 0.7), (0.85, 1.9)):
            P.tube(m, "trim", (x0, 0, zz), (x0 + 1.1, 0, zz), r, M.chrome, 14, "air_cleaner", "tear%s" % r)
        P.tube(m, "trim", (x0 + 1.05, 0, -0.8), (x0 + 1.25, 0, -0.8), 0.75, M.flat((176, 34, 32), 0.04), 10, "air_cleaner_badge")


def intake_pods(m, e):
    """A little cone filter on each."""
    red = M.on(M.flat((190, 34, 34), 0.05, edged=False), fins((196, 40, 38), 0.5))
    for p in throats(e):
        with at_port(m, e, p):
            runner(m, 1.3)
            bowl(m, 0.9)
            P.lathe(m, "trim", (0, 0, 1.6), [(0, 0.85), (1.9, 0.62)], 8, red, "pod_filter")
            P.roundel(m, "trim", (0, 0, 3.5), 2, 1, 0.6, M.chrome, "pod_filter", "podcap")
            P.tube(m, "trim", (0, 0, 1.45), (0, 0, 1.75), 0.88, M.chrome, 8, "hose_clamp", "podclamp")


def intake_trumpets(m, e):
    """An open bell for each cylinder, and a prayer that it doesn't rain."""
    for p in throats(e):
        with at_port(m, e, p):
            runner(m, 1.3)
            bowl(m, 0.9)
            P.lathe(m, "trim", (0, 0, 1.4), [(0, 0.5), (1.2, 0.58), (1.7, 0.95)], 10, GOLD, "trumpet")
            P.roundel(m, "trim", (0, 0, 2.2), 2, 1, 0.55, M.void, "trumpet", "trumpethole")


def intake_ram_air(m, e):
    """Ducted to the front, so the faster it goes the harder it breathes."""
    weave = M.flat((38, 39, 43), 0.03)
    for p in throats(e):
        with at_port(m, e, p):
            runner(m, 1.2)
            P.tube(m, "trim", (0, 0, 0.6), (0, 0, 1.3), 0.62, M.flat((36, 96, 200), 0.03), 8, "throttle_body", "throttle")
    x, y, z = np.mean(e.intakes, 0)
    w = 1.6 if e.side else max(1.6, max(p[0] for p in e.intakes) + 0.8)
    if e.side:
        m.box("trim", x + 1.1, y - 1.4, z - 2.0, x + 2.7, y + 1.5, z + 1.8, weave, name="airbox")
        m.rod("trim", (x + 2.0, y + 0.4, z - 1.8), (x + 2.4, y + 0.6, z - 5.0), (0.85, 0.6), weave, "ram_duct")
        m.box("trim", x + 1.7, y - 0.3, z - 5.2, x + 3.1, y + 1.5, z - 4.9, M.mesh(), name="ram_mouth")
        return
    m.box("trim", -w, y - 1.0, z + 1.2, w, y + 1.4, z + 3.2, weave, name="airbox")
    s = max(e.wide + 0.4, w)
    for q in (-1, 1):
        path(m, [(q * (w - 0.3), y + 0.4, z + 1.8), (q * s, y + 0.3, z - 0.6), (q * s, y + 1.0, z - 4.4)], 0.5, weave, name="ram_duct")
        m.box("trim", q * s - 0.65, y + 0.35, z - 5.0, q * s + 0.65, y + 1.75, z - 4.4, {"*": BLACK, "north": M.mesh()}, name="ram_mouth")


def turbo_bike(m, e):
    """Hung off the header, blowing back over the top."""
    x, y, z = (e.wide + 0.4, 2.0, -e.half - 0.6) if not e.side else (e.wide + 1.4, 1.6, -e.half - 0.2)
    hot = M.flat((150, 120, 96), 0.12)
    P.tube(m, "trim", (x - 0.2, y, z), (x + 0.6, y, z), 1.15, hot, 12, "turbine")
    P.tube(m, "trim", (x + 0.6, y, z), (x + 1.1, y, z), 0.6, IRON, 8, "turbo_centre")
    P.tube(m, "trim", (x + 1.1, y, z), (x + 2.0, y, z), 1.15, M.brushed((190, 193, 200)), 12, "compressor")
    P.tube(m, "trim", (x + 2.0, y, z), (x + 2.4, y, z), 0.6, ALU, 8, "compressor_mouth", r0=0.42)
    P.roundel(m, "trim", (x + 2.1, y, z), 0, 1, 0.5, M.slats((150, 153, 160), (20, 20, 22), 0.5, 0.2), "compressor_wheel")
    p = np.mean(e.intakes, 0) + ([1.6, 1.0, 0] if e.side else [0, 0.8, 1.4])
    path(m, [(x + 1.6, y + 1.0, z + 0.2), (x + 1.5, e.top - 2.4, z + 0.6), (e.wide + 0.9, e.top - 0.8, 0.2), (e.wide * 0.7 if not e.side else p[0], p[1] + 0.2, p[2])], 0.42, M.chrome, name="boost_pipe")


def leads(m, e, frm, mat, r=0.11):
    for x, y, z in e.plugs:
        a = np.array(frm, float)
        b = np.array((x, y, z))
        mid = (a + b) / 2 + [0, 0.6, 0]
        for p, q in ((a, mid), (mid, b)):
            m.rod("trim", p, q, r, mat, "plug_lead")
        m.box("trim", x - 0.24, y - 0.24, z - 0.24, x + 0.24, y + 0.3, z + 0.24, BLACK, name="plug_cap", share="plugcap")


def perch(e):
    """Where an ignition box bolts on: the left side, by the head."""
    return (-min(e.wide, 3.6) - 0.1, e.crank[0] + 2.4, e.half - 1.6) if not e.side else (-e.wide + 0.2, e.top - 3.4, 0.0)


def ignition_points(m, e):
    x, y, z = perch(e)
    P.tube(m, "trim", (x - 0.9, y, z), (x + 0.3, y, z), 0.8, ALU, 10, "points_cover", "points")
    m.box("trim", x - 0.5, y + 0.8, z - 0.5, x + 0.4, y + 2.0, z + 0.5, BLACK, name="coil")
    leads(m, e, (x, y + 2.0, z), WIRE)


def ignition_cdi(m, e):
    x, y, z = perch(e)
    m.box("trim", x - 0.7, y - 0.4, z - 0.9, x + 0.2, y + 1.6, z + 0.9, {"*": BLACK, "west": M.on(BLACK, M.letters("CDI", (236, 200, 60)))}, name="cdi_box")
    leads(m, e, (x, y + 1.6, z), BLACK)


def ignition_mapped(m, e):
    x, y, z = perch(e)
    blue = M.flat((30, 84, 190), 0.04)
    m.box("trim", x - 0.8, y - 0.4, z - 1.2, x + 0.2, y + 1.6, z + 1.0, {"*": fins((150, 153, 160), 0.5), "west": M.on(blue, M.letters("MAP", (240, 240, 236)))}, name="ecu")
    leads(m, e, (x, y + 1.6, z), M.flat((40, 90, 200), 0.04, edged=False), 0.14)


# the stator: on the left end of the crank

def stator(m, e, mat, r=1.6, badge=None):
    y, z = e.crank
    w = {"engine_mower": 1.9, "engine_two_stroke": 1.9, "engine_thumper": 2.1, "engine_vtwin": 2.0, "engine_big_vtwin": 2.2, "engine_hub_motor": 2.85, "engine_hub_dual": 3.95,
         "engine_kart": 2.7, "engine_fan_twin": 4.5, "engine_sled_twin": 3.0, "engine_flat_four": 2.1, "engine_sand_v8": 2.6}.get(e.id, e.wide * 0.72)
    side_cover(m, -1, w + (1.0 if e.id == "engine_mower" else 0), y, z - 0.4, r if e.half > 2 else min(r, 1.55), mat, 0.55, badge=badge)


# ---------------------------------------------------------------- the gearbox: zero is the foot of its front

OUT = (-3.0, 3.2, 2.2)  # where the chain comes off it


def gearbox(m, mat, cover, badge, ribs=0):
    m.box("trim", -2.1, 0.7, 0, 2.1, 5.0, 3.1, mat, name="gearbox")
    m.box("trim", -1.6, 0.1, 0.3, 1.6, 0.8, 2.6, mat, name="gearbox")
    m.box("trim", 2.1, 1.2, 0.4, 2.6, 4.6, 2.9, {"*": cover, "east": M.on(cover, badge)}, name="gearbox_cover")
    for i in range(ribs):
        m.box("trim", -2.15, 4.95, 0.4 + i * 0.7, 2.15, 5.3, 0.65 + i * 0.7, mat, name="gearbox_rib", share="rib")
    P.tube(m, "trim", (OUT[0] - 0.2, OUT[1], OUT[2]), (-2.0, OUT[1], OUT[2]), 0.42, M.steel, 8, "output_shaft")
    P.tube(m, "trim", (OUT[0] - 0.15, OUT[1], OUT[2]), (OUT[0] + 0.15, OUT[1], OUT[2]), 0.95, M.steel, 12, "front_sprocket")
    for y, z in ((1.5, 0.7), (4.3, 0.7), (1.5, 2.6), (4.3, 2.6)):
        bolt(m, 2.62, y, z, 0, 0.2)
    m.rod("trim", (-2.1, 1.4, 1.0), (-2.7, 1.4, 1.0), 0.2, M.steel, "shift_shaft")


def number(s, c=(236, 236, 232)):
    return M.label(s, c, None, size=0.32)


# ---------------------------------------------------------------- the chain, down the left

def drive(m, f, mat, r=0.3, guard=M.chrome, wide=0.3, belt=False):
    gy, gz = f.gear
    y0, z0 = gy + OUT[1], gz + OUT[2]
    x1 = -(f.rear.w / 2 + 0.45)
    x = -max(3.0, -x1)
    a, b = 0.95, f.rr * SPROCKETS["sprocket_standard"]
    d = math.hypot(f.b - z0, f.rr - y0)
    # the two straight runs, just touching both sprockets
    along = math.atan2(f.rr - y0, f.b - z0)
    for s in (-1, 1):
        t = along + s * (math.pi / 2 + math.asin(max(-1.0, min(1.0, (b - a) / d))))
        q = (math.sin(t), math.cos(t))
        m.rod("trim", (x, y0 + a * q[0], z0 + a * q[1]), (x1, f.rr + b * q[0], f.b + b * q[1]), (r if not belt else 0.16, wide), mat, "belt" if belt else "chain")
    if guard is not None:
        t = along + (math.pi / 2 + math.asin(max(-1.0, min(1.0, (b - a) / d))))
        q = (math.sin(t), math.cos(t))
        p0, p1 = [np.array((x - 0.1, y0 + (a + 0.75) * q[0], z0 + (a + 0.75) * q[1])), np.array((x1 - 0.1, f.rr + (b + 0.75) * q[0], f.b + (b + 0.75) * q[1]))]
        m.rod("trim", p0 + (p1 - p0) * 0.1, p0 + (p1 - p0) * 0.96, (0.14, wide + 0.35), guard, "chain_guard")


LINKS = M.slats((150, 148, 140), (50, 50, 52), 0.5, 0.25, vertical=True)
GOLDEN = M.slats((232, 186, 74), (96, 72, 24), 0.5, 0.25, vertical=True)
TOOTHED = M.slats((44, 45, 49), (24, 24, 27), 0.5, 0.25, vertical=True)


# ---------------------------------------------------------------- exhausts: header pipes for each engine, and what's behind them for each frame

def headers(m, e, mat, r=0.5, both_sides=False, shield=False):
    """From each port down in front (or down the right of a V-twin) to where the back half starts."""
    cx, cy, cz = D.COLLECTOR
    cz += e.half
    for i, (x, y, z) in enumerate(e.ports):
        P.tube(m, "trim", (x, y, z), (x, y, z - 0.35 if not e.side else z + 0.01), r + 0.22, M.chrome, 8, "header_flange", "hflange") if not e.side else None
        s = -1 if both_sides and i < len(e.ports) / 2 and len(e.ports) > 1 and not e.side else 1
        if e.side:
            front = z < 0
            out = x + 1.5
            low = cy + (0 if front else 0.0)
            pts = [(x, y, z), (out, y - 0.5, z - (0.9 if front else -0.5))]
            pts += [(out + 0.6, y - 2.6, z - 1.1), (out + 0.5, 2.0, z - 0.2), (cx + 0.3, cy, z + 1.4), (cx, cy, cz)] if front else [(cx + 0.9, y - 1.4, z + 0.9), (cx + 0.9, cy + 1.3, cz - 0.2), (cx, cy, cz + 0.2)]
        else:
            f = -e.half - 0.95
            lane = s * (0.75 + 0.62 * (i % 2 if both_sides else i)) if len(e.ports) > 1 else 0.9
            pts = [(x, y, z - 0.2), (x, y - 0.6, f - 0.2), (x * 0.75 + lane * 0.25, 2.2, f), (lane * 0.9, 0.2 - 0.3, f + 1.4)]
            pts += [(lane, -0.3, -0.4), (s * (cx - 0.7), cy - 0.8, cz - 1.8), (s * cx, cy, cz)]
        path(m, pts, r, mat, name="header")
    if e.side and shield:
        m.box("trim", cx + 0.55, 1.6, -1.8, cx + 0.9, 3.0, 2.2, M.on(M.chrome, M.slats((206, 209, 215), (70, 72, 78), 1.0, 0.7, vertical=True)), name="heat_shield")
    for s in ((-1, 1) if both_sides and not e.side else (1,)):
        P.tube(m, "trim", (s * cx, cy, cz - 0.6), (s * cx, cy, cz + 0.1), r + 0.26, mat, 8, "collector", "collector")


def start(f):
    """Where the back half starts: x, y, z."""
    return np.array((D.COLLECTOR[0], f.gear[0] + D.COLLECTOR[1], f.gear[1] + D.COLLECTOR[2]))


def can(m, a, b, r, mat, tip=None, band=None, n=10, tail=None):
    """A muffler from a to b, whichever way it points."""
    a, b = np.array(a, float), np.array(b, float)
    L = np.linalg.norm(b - a)
    d = (b - a) / L
    pitch = math.degrees(math.atan2(-d[1], d[2]))
    yaw = math.degrees(math.asin(np.clip(d[0], -1, 1)))
    with m.placed((pitch, yaw, 0), (0, 0, 0), a):
        P.lathe(m, "trim", (0, 0, 0), [(-0.5, r * 0.55), (0.2, r)], n, mat, "muffler")
        P.tube(m, "trim", (0, 0, 0.2), (0, 0, L - 0.4), r, mat, n, "muffler")
        P.tube(m, "trim", (0, 0, L - 0.5), (0, 0, L), r * 1.06, tip or mat, n, "muffler_tip", r0=r * 0.55)
        P.roundel(m, "trim", (0, 0, L - 0.3), 2, 1, r * 0.6, M.void, "muffler_tip")
        for t in (0.3, 0.7) if band else ():
            P.tube(m, "trim", (0, 0, L * t - 0.18), (0, 0, L * t + 0.18), r * 1.08, band, n, "muffler_band", "mband%s" % r)
        if tail:
            tail(L, r)


def side(s, p):
    return np.array(p, float) * (s, 1, 1)


def low(f, x=None):
    """A line low along the right side, out past the axle: where most of them run."""
    return f.rear.w / 2 + 2.4 if x is None else x, max(f.gear[0] + 0.9, f.rr * 0.62)


def pipes_stock(m, f):
    a = start(f)
    x, y = low(f)
    z = f.b - f.rr * 0.8
    path(m, [a, (x, y, z)], 0.52, M.chrome, name="link_pipe")
    can(m, (x, y, z), (x, y + 0.5, f.b + f.rr * 0.7), 1.1 if f.rr > 4 else 0.8, M.chrome, M.flat((52, 54, 60), 0.05))
    return [(x, y + 0.5, f.b + f.rr * 0.7)]


def pipes_dual(m, f):
    """One down each side."""
    x, y = low(f)
    z = f.b - f.rr * 0.8
    for s in (-1, 1):
        k = 1 if s > 0 else 1.12
        path(m, [side(s, start(f)), (s * x * k, y, z)], 0.5, M.chrome, name="link_pipe")
        can(m, (s * x * k, y, z), (s * x * k, y + 0.3, f.b + f.rr * 0.9), 0.95 if f.rr > 4 else 0.7, M.chrome, M.chrome)
    return [(s * x * k, y + 0.3, f.b + f.rr * 0.9) for s, k in ((-1, 1.12), (1, 1))]


def pipes_drag(m, f):
    """Two straight pipes and nothing in them, cut off at an angle."""
    a = start(f)
    x, _ = low(f)
    ends = []
    for i, dy in enumerate((0.0, 1.5)):
        b = np.array((x + 0.3 - i * 0.2, f.gear[0] + 1.0 + dy, f.b + f.rr * (0.35 + 0.3 * (1 - i))))
        path(m, [a + (0, 0, i * 0.4), a + (x - a[0], dy, 1.4 + i * 0.8), b - (0, 0, 0.6), b + (0.9, 0, 0.6)], 0.66, M.chrome, name="drag_pipe")
        m.box("trim", b[0] + 0.9 - 0.3, b[1] - 0.42, b[2] + 0.4, b[0] + 0.9 + 0.42, b[1] + 0.42, b[2] + 1.15, M.void, rot=(0, 34, 0), name="pipe_mouth")
        ends.append(tuple(b + (0.9, 0, 0.8)))
    return ends


def pipes_fishtail(m, f):
    """Long, and flared at the end like a fish."""
    a = start(f)
    x, y = low(f)
    b = np.array((x, y + 0.2, f.b + f.rr * 0.3))
    path(m, [a, (x, y, f.pivot[1] + 1.6), b], 0.6, M.chrome, name="long_pipe")
    c = b + (0, 0.7, 5.4)
    for s in (-1, 1):
        m.panel("trim", [b + (s * 0.6, -0.62, 0), b + (s * 0.6, 0.62, 0), c + (s * 0.34, 1.9, 0), c + (s * 0.34, -1.5, -0.6)], M.chrome, out=(s, 0, 0), name="fishtail")
    m.panel("trim", [b + (-0.6, 0.62, 0), b + (0.6, 0.62, 0), c + (0.34, 1.9, 0), c + (-0.34, 1.9, 0)], M.chrome, out=(0, 1, 0), name="fishtail")
    m.panel("trim", [b + (-0.6, -0.62, 0), b + (0.6, -0.62, 0), c + (0.34, -1.5, -0.6), c + (-0.34, -1.5, -0.6)], M.chrome, out=(0, -1, 0), name="fishtail")
    m.panel("trim", [c + (-0.3, 1.8, -0.15), c + (0.3, 1.8, -0.15), c + (0.3, -1.4, -0.7), c + (-0.3, -1.4, -0.7)], M.void, out=(0, 0, 1), name="fishtail")
    return [tuple(c)]


def pipes_shorty(m, f):
    """Wrapped in tape, and over before it's begun."""
    wrap = M.slats((150, 134, 108), (112, 98, 76), 0.75, 0.3, vertical=True)
    a = start(f)
    x, y = low(f)
    b = np.array((x, y + 0.2, f.pivot[1] + 1.4))
    path(m, [a, b], 0.6, wrap, name="wrapped_pipe")
    can(m, b, b + (0.5, 0.6, 4.6 if f.rr > 4 else 3.0), 0.95, BLACK, STEEL)
    return [tuple(b + (0.5, 0.6, 4.6 if f.rr > 4 else 3.0))]


def pipes_race(m, f):
    """A titanium can, up beside the tail."""
    ti = M.brushed((172, 158, 178), 0.06)
    a = start(f)
    x = f.rear.w / 2 + 2.0
    b = np.array((x, f.rr + 1.4, f.b - f.rr * 0.62))
    blue = M.on(ti, lambda F, rgba: heat(F, rgba, b[2]))
    path(m, [a, (x - 0.2, a[1] + 0.6, f.pivot[1]), b], 0.6, blue, name="link_pipe")
    can(m, b, (x + 0.5, f.rr + 4.6, f.b + f.rr * 0.78), 1.25 if f.rr > 4 else 0.85, ti, M.flat((38, 39, 43), 0.03), M.flat((206, 40, 36), 0.03), 8)
    return [(x + 0.5, f.rr + 4.6, f.b + f.rr * 0.78)]


def heat(F, rgba, z):
    """Titanium's rainbow, nearest the muffler."""
    t = np.clip((F.z - z + 4) / 4, 0, 1)[..., None]
    rgba[..., :3] = rgba[..., :3] * (1 - 0.55 * t) + np.array((70, 96, 190)) * 0.55 * t


def pipes_underseat(m, f):
    """Up behind the engine and out under the tail, one each side of the light."""
    a = start(f)
    z1 = f.s1 - 0.4
    y = f.pan(f.s1 - 4.0) - 2.6
    path(m, [a, (3.6, f.pivot[0] + 1.0, f.pivot[1] - 0.6), (2.0, y - 0.4, f.s1 - 6.4), (1.4, y, f.s1 - 5.0)], 0.55, M.brushed((150, 153, 160)), name="link_pipe")
    m.rod("trim", (1.6, y - 0.1, f.s1 - 5.2), (-1.4, y, f.s1 - 5.0), 0.55, M.brushed((150, 153, 160)), "link_pipe", square=False)
    for s in (-1, 1):
        can(m, (s * 1.4, y, f.s1 - 5.0), (s * 1.6, f.pan(z1) - 1.9, z1 + 1.6), 0.95, BLACK, ALU, None, 8)
    return [(s * 1.6, f.pan(z1) - 1.9, z1 + 1.6) for s in (-1, 1)]


def pipes_scrambler(m, f):
    """High along the right side, out of the mud, behind a guard."""
    a = start(f)
    x = f.rear.w / 2 + 2.1
    y = f.pivot[0] + 2.6
    p = np.array((4.0, y, f.pivot[1] - 1.0))
    for d in (0.0, 1.2):
        path(m, [a, (4.3, a[1] + 1.8, a[2] + 0.4 + d * 0.4), p + (0.1, d, 0), (x, y + 0.8 + d, f.b - 3.0)], 0.48, M.chrome, name="high_pipe")
    can(m, (x, y + 1.4, f.b - 3.2), (x + 0.2, y + 2.4, f.b + f.rr * 0.8), 1.15 if f.rr > 4 else 0.8, BLACK, M.chrome)
    m.box("trim", x + 0.9, y - 0.2, f.pivot[1] - 0.6, x + 1.15, y + 2.0, f.b - 3.8, M.on(M.chrome, M.slats((206, 209, 215), (70, 72, 78), 1.0, 0.7, vertical=True)), rot=(-6, 0, 0), name="heat_shield")
    return [(x + 0.2, y + 2.4, f.b + f.rr * 0.8)]


def pipes_chamber(m, f):
    """A two-stroke's: a fat belly in the middle and a pencil out of the end."""
    raw = M.flat((150, 146, 138), 0.10)
    a = start(f)
    x = f.rear.w / 2 + 1.9
    y = f.pivot[0] + 1.0
    path(m, [a, (3.9, y - 1.0, f.pivot[1] - 1.8)], 0.5, raw, name="link_pipe")
    p, q = np.array((3.9, y - 1.0, f.pivot[1] - 1.8)), np.array((x, y + 1.6, f.b - 1.0))
    L = np.linalg.norm(q - p)
    d = (q - p) / L
    with m.placed((math.degrees(math.atan2(-d[1], d[2])), math.degrees(math.asin(d[0])), 0), (0, 0, 0), p):
        P.lathe(m, "trim", (0, 0, 0), [(0, 0.55), (L * 0.35, 1.4), (L * 0.62, 1.4), (L * 0.95, 0.4)], 12, raw, "expansion_chamber")
    can(m, q, q + (0.2, 1.0, 4.0 if f.rr > 4 else 2.6), 0.7, ALU, STEEL, None, 8)
    return [tuple(q + (0.2, 1.0, 4.0 if f.rr > 4 else 2.6))]


def pipes(back, mat, r=0.5, both_sides=False, shield=False):
    """An exhaust: `back` for a frame, which gives back where it ends, and headers for an engine."""
    return "bike_pipes", lambda m, a: back(m, a) if isinstance(a, D.BikeFrame) else headers(m, a, mat, r, both_sides, shield)


# ---------------------------------------------------------------- cooling and electrics; zero is their middle

def radiator(m, w, h, mat, core, fan=True):
    m.box("trim", -w, -h, -0.35, w, h, 0.35, {"*": mat, "north": core, "south": core}, rot=(-10, 0, 0), name="radiator")
    for s in (-1, 1):
        m.box("trim", s * (w + 0.3) - 0.4, -h - 0.1, -0.45, s * (w + 0.3) + 0.4, h + 0.1, 0.45, mat, rot=(-10, 0, 0), pivot=(0, 0, 0), name="radiator_tank")
    P.tube(m, "trim", (w, h, 0), (w, h + 0.6, 0), 0.42, M.steel, 8, "radiator_cap")
    m.rod("trim", (-w, -h + 0.4, 0.4), (-w * 0.7, -h - 0.6, 1.4), 0.3, HOSE, "radiator_hose")
    if fan:
        P.tube(m, "trim", (0, 0, 0.4), (0, 0, 0.8), h * 0.8, BLACK, 12, "fan")


def oil_cooler(m):
    m.box("trim", -2.2, -1.1, -0.35, 2.2, 1.1, 0.35, {"*": ALU, "north": fins((172, 175, 181), 0.5), "south": fins((172, 175, 181), 0.5)}, name="oil_cooler")
    for s in (-1, 1):
        m.rod("trim", (s * 2.0, -1.0, 0.2), (s * 1.4, -3.2, 1.4), 0.2, M.flat((172, 40, 38), 0.05), "oil_hose")


def battery(m, mat, top, text, w=1.4, h=1.5, d=0.9):
    m.box("trim", -w, -h, -d, w, h - 0.3, d, {"*": mat, "west": M.on(mat, M.letters(text, (240, 240, 236))), "east": M.on(mat, M.letters(text, (240, 240, 236)))}, name="battery")
    m.box("trim", -w - 0.05, h - 0.35, -d - 0.05, w + 0.05, h, d + 0.05, top, name="battery_lid")
    for s, c in ((-1, WIRE), (1, BLACK)):
        m.box("trim", s * w * 0.6 - 0.2, h, -0.2, s * w * 0.6 + 0.2, h + 0.3, 0.2, c, name="terminal")
        m.rod("trim", (s * w * 0.6, h + 0.2, 0), (s * (w + 0.5), h - 0.6, -d - 0.6), 0.12, c, "battery_lead")


def bottle(m):
    """A little blue one, strapped to the side."""
    with m.placed((34, 0, 0)):
        P.lathe(m, "trim", (0, 0, 0), [(-2.4, 0.75), (1.6, 0.85), (2.3, 0.35)], 10, M.flat((30, 84, 190), 0.03, edged=False), "nitrous_bottle")
        P.roundel(m, "trim", (0, 0, -2.4), 2, -1, 0.74, M.flat((30, 84, 190), 0.03), "nitrous_bottle")
        P.tube(m, "trim", (0, 0, 2.2), (0, 0, 2.9), 0.3, M.chrome, 8, "nitrous_valve")
        for z in (-1.4, 0.8):
            P.tube(m, "trim", (0, 0, z - 0.2), (0, 0, z + 0.2), 0.95, M.steel, 10, "nitrous_strap", "nstrap")
    m.rod("trim", (0, -1.4, 2.2), (0.8, 0.4, -2.0), 0.12, M.steel, "nitrous_line")


def petcock(m):
    """A brass tap, and a hose."""
    P.tube(m, "trim", (0, -0.9, 0), (0, 0.4, 0), 0.4, M.flat((206, 172, 92), 0.05), 8, "petcock")
    m.box("trim", -1.1, -0.6, -0.2, -0.3, -0.2, 0.2, M.flat((206, 172, 92), 0.05), name="petcock_lever")
    path(m, [(0, -0.9, 0), (0, -1.9, 0.3), (0.5, -2.8, -0.4)], 0.18, HOSE, name="fuel_line")


def pump(m):
    P.tube(m, "trim", (-0.5, -0.8, 0), (-0.5, 0.7, 0), 0.75, ALU, 10, "fuel_pump")
    P.tube(m, "trim", (-0.5, -0.1, 0), (-0.5, 0.2, 0), 0.82, M.flat((206, 40, 36), 0.03), 10, "fuel_pump")
    path(m, [(-0.5, -0.8, 0), (-0.2, -1.8, 0.3), (0.5, -2.8, -0.4)], 0.2, M.flat((172, 40, 38), 0.05), name="fuel_line")


CORE = M.mesh((22, 23, 26), (92, 95, 101), 0.75)

PARTS = {n: ("one", lambda m, fn=fn, n=n: fn(m, D.ENGINES[n])) for n, fn in (
    ("engine_mower", engine_mower), ("engine_two_stroke", engine_two_stroke), ("engine_thumper", engine_thumper), ("engine_parallel_twin", engine_parallel_twin),
    ("engine_vtwin", engine_vtwin), ("engine_big_vtwin", engine_big_vtwin), ("engine_triple", engine_triple), ("engine_inline_four", engine_inline_four),
    ("engine_hub_motor", engine_hub_motor), ("engine_hub_dual", engine_hub_dual))}
PARTS |= {"intake_airbox": ("bike_gas", intake_airbox), "intake_teardrop": ("bike_gas", intake_teardrop), "intake_pods": ("bike_gas", intake_pods),
          "intake_trumpets": ("bike_gas", intake_trumpets), "intake_ram_air": ("bike_gas", intake_ram_air), "turbo_bike": ("bike_gas", turbo_bike)}
PARTS |= {"ignition_points": ("bike_gas", ignition_points), "ignition_cdi": ("bike_gas", ignition_cdi), "ignition_mapped": ("bike_gas", ignition_mapped)}
PARTS |= {"stator_stock": ("bike_engine", lambda m, e: stator(m, e, CAST)),
          "stator_high": ("bike_engine", lambda m, e: stator(m, e, M.brushed((196, 154, 66), 0.05), 1.75, M.flat((206, 40, 36), 0.03)))}
PARTS |= {"gearbox_4": ("one", lambda m: gearbox(m, DARK, M.chrome, number("4", (40, 41, 45)))), "gearbox_5": ("one", lambda m: gearbox(m, CAST, CAST, number("5", (40, 41, 45)))),
          "gearbox_6": ("one", lambda m: gearbox(m, CAST, DARK, number("6"), 3)), "gearbox_race": ("one", lambda m: gearbox(m, M.flat((172, 140, 86), 0.06), GOLD, number("R", (176, 30, 30)), 4)),
          "gearbox_single": ("one", lambda m: gearbox(m, ALU, HV, number("E", (30, 30, 34))))}
PARTS |= {"chain_steel": ("bike", lambda m, f: drive(m, f, LINKS)), "chain_gold": ("bike", lambda m, f: drive(m, f, GOLDEN, 0.34, BLACK)),
          "belt_drive": ("bike", lambda m, f: drive(m, f, TOOTHED, 0.2, M.chrome, 0.55, True))}
PARTS |= {"pipes_stock": pipes(pipes_stock, M.chrome), "pipes_dual": pipes(pipes_dual, M.chrome, 0.46, True), "pipes_drag": pipes(pipes_drag, M.chrome, 0.56, shield=True),
          "pipes_fishtail": pipes(pipes_fishtail, M.chrome, 0.52, shield=True), "pipes_shorty": pipes(pipes_shorty, M.slats((150, 134, 108), (112, 98, 76), 0.75, 0.3, vertical=True), 0.55),
          "pipes_race": pipes(pipes_race, M.brushed((172, 158, 178), 0.06), 0.52), "pipes_underseat": pipes(pipes_underseat, M.brushed((150, 153, 160)), 0.5),
          "pipes_scrambler": pipes(pipes_scrambler, M.chrome, 0.48), "pipes_chamber": pipes(pipes_chamber, M.flat((150, 146, 138), 0.10), 0.52)}
PARTS |= {"radiator_bike": ("one", lambda m: radiator(m, 2.3, 1.9, BLACK, CORE)), "radiator_bike_large": ("one", lambda m: radiator(m, 3.0, 2.5, ALU, CORE)),
          "radiator_oil": ("one", oil_cooler)}
PARTS |= {"battery_bike": ("one", lambda m: battery(m, BLACK, M.flat((206, 40, 36), 0.03), "12V")),
          "battery_bike_lithium": ("one", lambda m: battery(m, M.flat((36, 120, 78), 0.03), BLACK, "LI", 1.1, 1.1, 0.8))}
PARTS |= {"nitrous_bike": ("one", bottle), "pump_petcock": ("one", petcock), "pump_bike": ("one", pump)}
