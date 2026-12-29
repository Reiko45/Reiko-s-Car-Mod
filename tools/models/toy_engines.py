"""What makes off-road toys go, that motorcycles don't have: more engines, belt drives and clutches, exhausts and fuel tanks. An engine's
built from its foot, as in bike_engines.py; an exhaust comes in two halves, the pipes off the engine and what's behind them."""
import math

import numpy as np

import bike_dims as B
import mats as M
import parts as P
import toy_dims as D
from bike_engines import ALU, BLACK, CAST, DARK, GOLD, HOSE, HV, IRON, STEEL, can, cooled, crankcase, fins, plug, ports, side_cover
from bike_frames import path
from custom_frames import bolt, coated, tube
from toy_frames import drilled

CHROME = M.chrome
RAW = M.flat((150, 146, 138), 0.10)
WRAP = M.slats((150, 134, 108), (112, 98, 76), 0.75, 0.3, vertical=True)
TITAN = M.brushed((172, 158, 178), 0.06)


# ---------------------------------------------------------------- engines

def engine_kart(m, e):
    """A hundred and twenty-five cubic centimeters with a fat radiator hose, and a starter ring on the end."""
    crankcase(m, e, 1.8, 3.4, CAST, M.flat((206, 40, 36), 0.04), 1.7)
    m.box("trim", -1.7, 3.4, -1.6, 1.7, 5.9, 1.6, ALU, name="cylinder")
    m.box("trim", -1.9, 5.9, -1.8, 1.9, 6.7, 1.8, M.flat((206, 40, 36), 0.04), name="cylinder_head")
    for s in (-1, 1):
        for z in (-1.3, 1.3):
            bolt(m, s * 1.4, 6.8, z, 1, 0.26)
    m.box("trim", -0.8, 3.5, -2.1, 0.8, 4.9, -1.5, IRON, name="exhaust_port")
    m.box("trim", -0.9, 3.2, 1.5, 0.9, 4.7, 2.0, BLACK, name="reed_block")
    P.tube(m, "trim", (0.6, 6.7, 0.9), (0.6, 7.3, 0.9), 0.42, HOSE, 8, "coolant_neck")
    P.tube(m, "trim", (-2.7, 2.2, 0), (-1.8, 2.2, 0), 1.6, M.on(ALU, drilled(0.9, 0.22)), 12, "starter_ring")


def engine_fan_twin(m, e):
    """Two finned barrels in a tin shroud, and a fan with a rope to pull."""
    crankcase(m, e, 2.6, 3.6, DARK, CAST, 1.8)
    tin = coated((214, 216, 218), 0.05)
    for x in B.row(2, 2.8):
        cooled(m, x - 1.4, 3.6, -1.7, x + 1.4, 6.6, 1.6, (150, 153, 160), 6)
        m.box("trim", x - 1.1, 6.6, -1.3, x + 1.1, 7.2, 1.3, ALU, name="cylinder_head")
        plug(m, x, 7.0, -1.2, 1)
    m.panel("trim", [(-2.9, 3.8, 1.8), (2.9, 3.8, 1.8), (2.9, 7.4, 1.8), (-2.9, 7.4, 1.8)], tin, out=(0, 0, 1), name="cooling_shroud")
    m.box("trim", -2.9, 7.3, -1.0, 2.9, 7.7, 1.9, tin, name="cooling_shroud")
    m.box("trim", -3.4, 3.6, -1.4, -2.8, 7.7, 1.9, tin, name="cooling_shroud")
    P.tube(m, "trim", (-4.2, 4.6, 0.2), (-3.2, 4.6, 0.2), 2.3, M.flat((206, 40, 36), 0.04), 14, "fan_housing")
    P.tube(m, "trim", (-4.5, 4.6, 0.2), (-4.2, 4.6, 0.2), 1.6, M.on(BLACK, M.slats((52, 53, 58), (20, 20, 22), 0.5, 0.25)), 12, "pull_start")
    ports(m, e)


def engine_sled_twin(m, e):
    """Eight hundred cubic centimeters and no valves: two big pots under one water jacket."""
    crankcase(m, e, 3.0, 3.6, DARK, M.flat((36, 96, 200), 0.04), 2.0)
    m.box("trim", -3.0, 3.6, -1.9, 3.0, 5.8, 1.8, CAST, name="cylinder_block")
    m.box("trim", -3.2, 5.8, -2.0, 3.2, 6.9, 1.9, M.flat((36, 96, 200), 0.04), name="cylinder_head")
    m.box("trim", -1.6, 6.9, -0.5, 1.6, 7.2, 0.6, {"*": BLACK, "up": M.on(BLACK, M.letters("800", (236, 236, 232)))}, name="head_badge")
    for x in B.row(2, 3.0):
        plug(m, x, 7.0, 0)
        for q in (-1, 1):
            for z in (-1.5, 1.4):
                bolt(m, x + q * 1.1, 7.0, z, 1, 0.24)
        m.box("trim", x - 0.9, 3.8, 1.7, x + 0.9, 5.4, 2.2, BLACK, name="reed_block")
        for q in (-1, 1):  # power valves
            P.tube(m, "trim", (x + q * 0.5, 5.6, -2.7), (x + q * 0.5, 5.6, -2.0), 0.42, GOLD, 8, "power_valve", "pvalve")
    P.tube(m, "trim", (3.2, 6.2, 0.8), (4.0, 6.2, 0.8), 0.5, HOSE, 8, "coolant_neck")
    ports(m, e)


def engine_flat_four(m, e):
    """Two cylinders lying down each side, and a tin tower with a fan in it: off an old economy car."""
    y, z = e.crank
    h = e.half
    tin = coated((44, 45, 49), 0.04)
    m.box("trim", -2.1, 0.7, -h + 0.7, 2.1, 5.2, h, CAST, name="crankcase")
    m.box("trim", -1.6, 0, -h + 1.4, 1.6, 0.8, h - 1.0, M.on(CAST, M.slats((150, 153, 160), (86, 88, 94), 0.6, 0.3)), name="oil_sump")
    for s in (-1, 1):
        for q in (-1.45, 1.45):
            for i in range(5):
                x = 2.2 + i * 0.44
                a, b = sorted((s * x, s * (x + 0.22)))
                m.box("trim", a, 1.7, q - 1.2, b, 4.1, q + 1.2, M.flat((120, 118, 114), 0.08), name="fin", share="flatfin")
            P.tube(m, "trim", (s * 2.0, 2.9, q), (s * 4.4, 2.9, q), 0.85, IRON, 8, "cylinder")
        a, b = sorted((s * 4.3, s * 5.3))
        m.box("trim", a, 1.5, -2.8, b, 4.3, 2.8, ALU, name="cylinder_head")
        a, b = sorted((s * 4.9, s * 5.7))
        m.box("trim", a, 1.1, -2.6, b, 2.6, 2.6, CHROME, rot=(0, 0, s * 12), name="valve_cover")
        a, b = sorted((s * 2.0, s * 4.9))
        m.box("trim", a, 4.2, -2.9, b, 4.6, 2.9, tin, name="cooling_tin")
        # a carburetor stands on each side
        m.rod("trim", (s * 3.6, 4.5, 0.6), (s * 3.6, 6.2, 0.6), (0.5, 0.7), ALU, "intake_manifold")
        m.box("trim", s * 3.6 - 0.8, 5.9, -0.2, s * 3.6 + 0.8, 7.2, 1.4, ALU, name="carburetor")
    # the fan's tower, across the back of the block, with the dynamo on the end of its shaft
    m.box("trim", -2.6, 4.6, 1.0, 2.6, 5.8, 2.9, tin, name="fan_shroud")
    P.tube(m, "trim", (0, 6.4, 1.0), (0, 6.4, 2.9), 2.4, tin, 14, "fan_shroud")
    P.roundel(m, "trim", (0, 6.4, 0.98), 2, -1, 1.5, M.slats((96, 98, 104), (16, 16, 18), 0.6, 0.3), "fan")
    P.tube(m, "trim", (0, 6.4, -1.4), (0, 6.4, 1.0), 0.95, BLACK, 10, "generator")
    P.tube(m, "trim", (0, 6.4, -2.0), (0, 6.4, -1.7), 1.05, STEEL, 12, "generator_pulley")
    P.tube(m, "trim", (0, 2.6, -h - 0.1), (0, 2.6, -h + 0.7), 1.5, M.on(STEEL, drilled(1.0, 0.24)), 14, "crank_pulley")
    for s in (-1, 1):
        m.rod("trim", (s * 1.2, 2.6, -h + 0.1 + 0.2), (s * 0.95, 6.4, -1.85), (0.24, 0.1), M.rubber, "fan_belt")
    P.tube(m, "trim", (1.5, 5.2, -1.4), (1.5, 6.4, -1.4), 0.4, BLACK, 8, "oil_filler")


def engine_sand_v8(m, e):
    """All aluminum, with a stack for every cylinder's worth of sand."""
    h = e.half
    blue = M.flat((36, 96, 200), 0.04)
    m.box("trim", -2.6, 0.9, -h + 0.9, 2.6, 5.4, h, ALU, name="engine_block")
    m.box("trim", -2.1, 0, -h + 1.4, 2.1, 1.0, h - 0.6, M.on(BLACK, M.slats((52, 53, 58), (30, 31, 34), 0.8, 0.4)), name="oil_sump")
    for s in (-1, 1):
        with m.placed((0, 0, -s * 40), (0, 4.4, 0)):
            m.box("trim", -1.3, 4.4, -h + 1.0, 1.3, 8.2, h - 0.2, ALU, name="cylinder_bank")
            m.box("trim", -1.5, 8.2, -h + 0.9, 1.5, 9.4, h - 0.1, blue, name="valve_cover")
            m.box("trim", -0.5, 9.4, -h + 1.4, 0.5, 9.6, h - 0.8, {"*": GOLD, "up": M.on(GOLD, M.letters("SAND V8", (30, 30, 34)))}, name="coil_cover")
        for z in (-3.4, -0.4, 2.6):
            m.box("trim", s * 3.8 - 0.5, 4.4, z - 0.5, s * 3.8 + 0.5, 5.5, z + 0.5, IRON, name="exhaust_port", share="v8port")
    m.box("trim", -1.7, 7.4, -h + 1.2, 1.7, 8.4, h - 0.4, BLACK, name="intake_manifold")
    P.tube(m, "trim", (0, 2.8, -h - 0.4), (0, 2.8, -h + 0.9), 1.4, M.on(STEEL, drilled(0.9, 0.22)), 14, "crank_pulley")
    P.tube(m, "trim", (0, 6.0, -h - 0.2), (0, 6.0, -h + 0.9), 1.0, STEEL, 12, "water_pump")
    for s in (-1, 1):
        m.rod("trim", (s * 1.1, 3.0, -h - 0.1), (s * 0.85, 6.0, -h - 0.1), (0.3, 0.12), M.rubber, "fan_belt")


# ---------------------------------------------------------------- gearboxes; zero is the foot of its front

def cvt(m):
    """A belt between two sheaves that squeeze: there aren't any gears to change."""
    m.box("trim", -1.9, 0.8, 0, 2.1, 5.0, 3.0, CAST, name="gearbox")
    x0, x1 = -5.0, -2.9
    for y, z, r in ((2.6, -2.2, 1.9), (3.2, 2.2, 2.3)):
        P.tube(m, "trim", (x0 + 0.3, y, z), (x1, y, z), r + 0.3, BLACK, 14, "clutch_cover")
        P.tube(m, "trim", (x0 - 0.05, y, z), (x0 + 0.3, y, z), r * 0.78, M.on(M.flat((206, 40, 36), 0.04), M.slats((150, 28, 26), (20, 20, 22), 0.7, 0.3)), 12, "clutch_vent")
        P.tube(m, "trim", (x0 - 0.25, y, z), (x0, y, z), r * 0.3, STEEL, 8, "clutch_bolt")
    m.box("trim", x0 + 0.35, 1.3, -2.2, x1 - 0.05, 5.0, 2.2, BLACK, name="clutch_cover")
    m.rod("trim", (x1 + 0.2, 5.2, 2.6), (x1 + 1.4, 7.4, 3.4), 0.55, HOSE, "clutch_duct", square=False)
    P.tube(m, "trim", (-3.2, 3.2, 2.2), (-1.8, 3.2, 2.2), 0.42, STEEL, 8, "output_shaft")


def clutch(m):
    """Shoes in a drum: give it gas and it grabs."""
    m.box("trim", -1.6, 1.0, 0, 1.8, 4.8, 1.6, CAST, name="gear_case")
    m.box("trim", -1.0, 0.4, 0.2, 1.0, 1.1, 1.4, CAST, name="gear_case")
    P.tube(m, "trim", (-3.2, 3.2, 2.2), (-1.4, 3.2, 2.2), 0.42, STEEL, 8, "output_shaft")
    m.box("trim", -1.6, 2.0, 1.4, -0.4, 4.4, 3.0, CAST, name="gear_case")
    P.tube(m, "trim", (-2.9, 3.2, 2.2), (-2.0, 3.2, 2.2), 1.7, M.on(M.flat((206, 172, 92), 0.05), drilled(0.8, 0.2)), 14, "clutch_drum")
    P.tube(m, "trim", (-2.2, 3.2, 2.2), (-1.8, 3.2, 2.2), 1.2, IRON, 12, "clutch_shoes")


def transaxle(m):
    """Four gears and the back axle in the one case, off an old economy car."""
    m.box("trim", -2.0, 0.3, 0, 2.0, 4.8, 1.4, CAST, name="bell_housing")
    m.box("trim", -1.6, 0.8, 1.3, 1.6, 4.4, 4.6, CAST, name="transaxle")
    for i in range(4):
        m.box("trim", -1.75, 0.7, 1.7 + i * 0.75, 1.75, 4.5, 1.95 + i * 0.75, CAST, name="transaxle_rib", share="tarib")
    for s in (-1, 1):
        P.tube(m, "trim", (s * 1.6, 1.8, 1.6), (s * 2.3, 1.8, 1.6), 1.4, CAST, 12, "transaxle_side", "taside")
    P.lathe(m, "trim", (0, 2.6, 4.6), [(0, 1.5), (2.4, 0.9), (2.8, 0.5)], 10, CAST, "nose_cone")
    P.tube(m, "trim", (-3.2, 3.2, 2.2), (-1.5, 3.2, 2.2), 0.36, STEEL, 8, "output_shaft")


# ---------------------------------------------------------------- exhausts

def gather(e, out):
    """Where an engine's pipes come together: on its right, down by the gearbox's front; or with `out`, on an engine turned about, out in front of it."""
    return np.array((2.0, 2.2, -e.half - 1.8)) if out else np.array((B.COLLECTOR[0], B.COLLECTOR[1], e.half + B.COLLECTOR[2]))


def headers(m, what):
    e, out = what
    end = gather(e, out)
    r = 0.46
    n = len(e.ports)
    for i, (x, y, z) in enumerate(e.ports):
        s = 1 if x >= 0 else -1
        d = np.array((0, 0, -1.0)) if not e.side else np.array((1.0, 0, 0))
        if abs(x) > 3.2:
            d = np.array((s * 0.8, -0.5, -0.2))
        a = np.array((x, y, z))
        p = a + d * 1.1
        if out:
            pts = [a, p, (x * 0.6 + end[0] * 0.4, max(1.4, y - 2.0), min(-e.half - 1.2, z - 0.6)), end + (0, 0, 0.4)]
        else:
            low = -0.3 + 0.16 * i
            front = min(-e.half - 0.9, p[2])
            lane = end[0] - 0.4 * (n - 1 - i)
            if e.side:
                pts = [a, p, (max(p[0], end[0] + 0.4), 2.4, z + (0.6 if i == 0 else 1.2)), end]
            elif abs(x) > 3.2:
                pts = [a, p, (p[0], low + 0.4, p[2]), (lane * 0.8 if s > 0 else -2.0, low, front * 0.4 if s < 0 else 1.0), end] if s < 0 else [a, p, (max(p[0], end[0]), 1.0, z + 1.4), end]
            else:
                pts = [a, p + (0, -0.4, 0), (x * 0.6 + 0.8, 1.6, front), (lane * 0.7, low, front + 1.2), (end[0] - 0.5, low, 0.4), end]
        path(m, pts, r, RAW, name="header")
        P.tube(m, "trim", tuple(a - np.abs(d) * 0.0), tuple(a + (d * 0.4 if not np.count_nonzero(d) > 1 else np.array((0, 0, -0.4)))), r + 0.24, IRON, 8, "header_flange")
    P.tube(m, "trim", tuple(end - (0, 0, 0.5)), tuple(end + (0, 0, 0.3)), r + 0.24, RAW, 8, "collector")


HEADERS = {id: (e, False) for id, e in B.GAS.items()} | {id + "_out": (e, True) for id, e in B.GAS.items() if e.size >= 1}


def begins(t, half=D.PIPED):
    """Where the back half starts on a frame. (On one with its engine turned about, that goes by the engine: this is an ordinary one's.)"""
    x, y, z = B.COLLECTOR
    if t.turned:
        return np.array((-2.0, t.gear[0] + 2.2, t.gear[1] + 2 * half + 1.8))
    return np.array((t.gx + x, t.gear[0] + y, t.gear[1] + z))


def run(t):
    """The way an exhaust goes: points from where it begins to where its muffler does, and to where that ends."""
    a = begins(t)
    if t.style == "quad":
        x = 4.4 if t.id == "quad_frame" else 5.0
        y = t.pan(t.s1) - 2.6
        return [a, (t.rail + 1.6, a[1] + 1.6, a[2] + 2.0), (t.rail + 1.4, y - 1.2, t.b - t.rr * 0.6)], (x - 0.4, y - 0.4, t.b - 0.6), (x, y + 0.6, t.tail - 0.2)
    if t.style == "kart":
        if t.gx:
            return [a, (t.gx + 3.3, a[1] + 3.4, a[2] + 1.0), (3.4, t.rr * 2 + 1.6, t.b - 0.4)], (1.6, t.rr * 2 + 1.8, t.b + 0.4), (-4.4, t.rr * 2 + 1.8, t.b + 1.6)
        return [a, (4.4, a[1] + 1.4, a[2] + 1.2)], (4.4, a[1] + 1.8, a[2] + 2.0), (4.4, a[1] + 2.4, t.tail + 0.4)
    if t.style == "buggy":
        if t.turned:
            return [a, (-1.0, a[1] + 1.2, a[2] + 0.6)], (-0.4, a[1] + 1.8, a[2] + 0.8), (5.4, a[1] + 2.6, a[2] + 1.2)
        return [a, (4.6, a[1] + 2.0, a[2] + 1.2)], (4.4, a[1] + 3.0, a[2] + 2.0), (4.2, a[1] + 4.2, t.tail + 1.0)
    # a sled's comes out of the side of the hood, under it
    return [a, (4.6, a[1] - 0.2, a[2] - 1.4)], (4.6, a[1] - 0.4, a[2] - 2.6), (5.0, t.floor - 0.8, a[2] - 6.6)


def back(fn):
    def f(m, t):
        pts, a, b = run(t)
        return fn(m, t, [np.array(p, float) for p in pts], np.array(a, float), np.array(b, float))
    return f


@back
def pipes_quiet(m, t, pts, a, b):
    """A big muffler with a spark arrestor on the end, so the neighbors and the woods are safe."""
    path(m, pts + [a], 0.5, RAW, name="link_pipe")
    can(m, a, b, 1.3 if t.style != "kart" else 1.0, BLACK, STEEL)
    return [tuple(b)]


@back
def pipes_slip_on(m, t, pts, a, b):
    path(m, pts + [a], 0.52, CHROME, name="link_pipe")
    can(m, a, b, 1.15 if t.style != "kart" else 0.95, ALU, M.flat((38, 39, 43), 0.03), M.flat((206, 40, 36), 0.03), 8)
    return [tuple(b)]


@back
def pipes_twin(m, t, pts, a, b):
    """One each side, or one over the other where there's only the one side."""
    path(m, pts + [a], 0.5, TITAN, name="link_pipe")
    r = 0.95 if t.style != "kart" else 0.75
    out = []
    if t.style in ("quad", "buggy") and not t.turned:
        for s in (-1, 1):
            can(m, a * (s, 1, 1), b * (s, 1, 1), r, TITAN, BLACK, None, 8)
            out.append(tuple(b * (s, 1, 1)))
        tube(m, a, a * (-1, 1, 1), 0.46, TITAN, name="link_pipe")
    else:
        d = np.array((0, 1.9, 0)) if t.style != "kart" else np.array((0, 0, 1.6))
        for q in (0, 1):
            can(m, a + d * q, b + d * q, r, TITAN, BLACK, None, 8)
            out.append(tuple(b + d * q))
        tube(m, a, a + d, 0.46, TITAN, name="link_pipe")
    return out


def pointed(p, q):
    L = np.linalg.norm(q - p)
    d = (q - p) / L
    return L, (math.degrees(math.atan2(-d[1], math.hypot(d[0], d[2]))) * 1.0, math.degrees(math.atan2(d[0], d[2])), 0)


@back
def pipes_tuned(m, t, pts, a, b):
    """A fat belly the pressure bounces off the end of, and a little silencer on it."""
    path(m, pts, 0.5, RAW, name="link_pipe")
    p = pts[-1]
    q = a + (b - a) * (0.55 if t.style != "sled" else 0.6)
    L = np.linalg.norm(q - p)
    d = (q - p) / L
    k = 1.35 if t.style != "kart" else 1.1
    with m.placed((math.degrees(math.atan2(-d[1], d[2])) if abs(d[0]) < 0.8 else 0, math.degrees(math.asin(np.clip(d[0], -1, 1))), 0), (0, 0, 0), p):
        P.lathe(m, "trim", (0, 0, 0), [(0, 0.5), (L * 0.34, k), (L * 0.66, k), (L, 0.42)], 12, RAW, "expansion_chamber")
    can(m, q, b, 0.72, ALU, STEEL, None, 8)
    return [tuple(b)]


@back
def pipes_stinger(m, t, pts, a, b):
    """No muffler. One long cone, and everybody knows about it."""
    path(m, pts + [a], 0.5, WRAP, name="wrapped_pipe")
    c = a + (b - a) * 0.86
    d = (c - a) / np.linalg.norm(c - a)
    for i in range(4):
        m.rod("trim", a + (c - a) * i / 4, a + (c - a) * (i + 1) / 4, 0.5 + i * 0.14, CHROME, "stinger", square=False)
    P.tube(m, "trim", tuple(c), tuple(c + np.eye(3)[int(np.argmax(np.abs(d)))] * 0.05 * np.sign(d[int(np.argmax(np.abs(d)))])), 0.7, M.void, 10, "pipe_mouth")
    return [tuple(c)]


@back
def pipes_zoomies(m, t, pts, a, b):
    """Four short ones, straight up into the air."""
    path(m, pts + [a], 0.56, CHROME, name="link_pipe")
    ends = []
    along = np.array((0, 0, 1.0)) if abs((b - a)[2]) > abs((b - a)[0]) else np.array((1.0, 0, 0))
    along *= np.sign((b - a) @ along)
    m.rod("trim", a - along * 0.3, a + along * 4.6, 0.62, CHROME, "collector", square=False)
    out = np.array((0.5, 0, 0)) if t.style == "sled" else np.array((0, 0, 0.6))
    for i in range(4):
        p = a + along * (0.2 + i * 1.35)
        q = p + (0, 2.6, 0) + out * 0.6
        e = q + (0, 2.2, 0) + out * 2.2
        path(m, [p, q, e], 0.5, CHROME, name="zoomie")
        P.roundel(m, "trim", tuple(e + (0, 0.12, 0)), 1, 1, 0.42, M.void, "pipe_mouth")
        ends.append(tuple(e))
    return ends[1:3]


# ---------------------------------------------------------------- fuel, or a battery in the same place

def cap(m, x, y, z, mat=CHROME, r=0.8):
    P.tube(m, "trim", (x, y - 0.2, z), (x, y + 0.55, z), r, mat, 10, "fuel_cap")


def tank_plastic(m, t):
    """Molded, and you can see how much there is in it."""
    (x, y, z), (w, h, l) = t.tank
    skin = M.flat((206, 200, 184), 0.03)
    m.box("trim", x - w, y - h * 0.8, z - l, x + w, y + h * 0.62, z + l, skin, name="fuel_tank")
    m.box("trim", x - w * 0.74, y + h * 0.6, z - l * 0.8, x + w * 0.74, y + h, z + l * 0.8, skin, name="fuel_tank")
    m.box("trim", x - w - 0.05, y - h * 0.7, z - l * 0.2, x + w + 0.05, y - h * 0.1, z + l * 0.6, M.flat((176, 132, 60), 0.04), name="fuel_line")
    cap(m, x, y + h, z - l * 0.2, M.flat((206, 40, 36), 0.03), 0.9)


def tank_spun(m, t):
    """A polished drum with a strap at each end: every buggy at the beach has one."""
    (x, y, z), (w, h, l) = t.tank
    r = min(h, l) * 1.02
    P.tube(m, "trim", (x - w, y, z), (x + w, y, z), r, M.brushed((206, 209, 215), 0.05), 16, "fuel_tank")
    for s in (-1, 1):
        P.tube(m, "trim", (x + s * w * 0.55 - 0.3, y, z), (x + s * w * 0.55 + 0.3, y, z), r + 0.1, BLACK, 16, "tank_strap", "tankstrap")
        P.tube(m, "trim", (x + s * w, y, z), (x + s * (w + 0.25), y, z), r * 0.6, M.brushed((186, 189, 196), 0.05), 12, "tank_end")
    cap(m, x, y + r, z, CHROME, 0.8)


def tank_desert(m, t):
    """As big as there's room for: a cell in a sheet-metal box."""
    (x, y, z), (w, h, l) = t.tank
    w, h, l = w + 0.5, h + 0.2, l + 0.3
    m.box("body", x - w, y - h, z - l, x + w, y + h, z + l, M.paint_edged, name="fuel_tank")
    for s in (-1, 1):
        for q in (-0.5, 0.5):
            m.rod("body", (x + s * (w + 0.03), y - h * 0.6, z + q * l - l * 0.3), (x + s * (w + 0.03), y + h * 0.6, z + q * l + l * 0.3), (0.26, 0.1), M.paint_edged, "tank_press")
    m.box("trim", x - w * 0.5, y + h, z - l * 0.6, x + w * 0.5, y + h + 0.3, z + l * 0.6, ALU, name="fill_plate")
    cap(m, x, y + h + 0.3, z, BLACK, 0.95)


def pack(big):
    def f(m, t):
        (x, y, z), (w, h, l) = t.tank
        if big:
            w, h, l = w + 0.6, h + 0.4, l + 0.4
        case = coated((52, 54, 60))
        m.box("trim", x - w, y - h, z - l, x + w, y + h, z + l, {"*": case, "up": M.on(fins((74, 77, 84)), M.letters("400V" if big else "HV", (240, 200, 40)))}, name="battery_box")
        m.box("body", x - w - 0.12, y - h * 0.3, z - l - 0.12, x + w + 0.12, y + h * 0.3, z + l + 0.12, M.paint_edged, name="battery_band")
        glow = M.flat((60, 220, 130), 0.02, edged=False)
        for s in (-1, 1):
            for i in range(5):
                q = z - l * 0.7 + i * l * 0.3
                a, b = sorted((x + s * (w + 0.1), x + s * (w + 0.2)))
                m.box("lights", a, y - h * 0.16, q, b, y + h * 0.16, q + l * 0.2, glow, name="battery_gauge", share="tgauge")
        P.tube(m, "trim", (x + w * 0.6, y + h, z), (x + w * 0.6, y + h + 0.5, z), 0.5, HV, 8, "charge_port")
    return f


ENGINES = {"engine_kart": engine_kart, "engine_fan_twin": engine_fan_twin, "engine_sled_twin": engine_sled_twin, "engine_flat_four": engine_flat_four, "engine_sand_v8": engine_sand_v8}
def radiator_buggy(m):
    """As wide as the cage it's hung in, with two fans to pull air through it when there's no wind to push."""
    core = M.mesh((22, 23, 26), (92, 95, 101), 0.75)
    m.box("trim", -5.0, -2.7, -0.45, 5.0, 2.7, 0.45, {"*": ALU, "north": core, "south": core}, rot=(-10, 0, 0), name="radiator")
    for s in (-1, 1):
        m.box("trim", s * 5.4 - 0.5, -2.8, -0.55, s * 5.4 + 0.5, 2.8, 0.55, ALU, rot=(-10, 0, 0), pivot=(0, 0, 0), name="radiator_tank")
        P.tube(m, "trim", (s * 2.5, 0, 0.45), (s * 2.5, 0, 1.0), 2.2, BLACK, 14, "fan_shroud", "bigfan")
        P.roundel(m, "trim", (s * 2.5, 0, 1.03), 2, 1, 1.8, M.slats((70, 72, 78), (14, 14, 16), 0.5, 0.25), "fan")
        m.rod("trim", (s * 4.6, -2.6, 0.4), (s * 3.4, -4.4, 1.2), (0.36, 0.36), HOSE, "radiator_hose")
    P.tube(m, "trim", (5.4, 2.7, 0), (5.4, 3.3, 0), 0.5, STEEL, 8, "radiator_cap")


def pump_buggy(m):
    """Two of them in line, and a filter you can see into."""
    blue = M.flat((36, 96, 200), 0.04)
    for x in (-1.0, 0.8):
        P.tube(m, "trim", (x, -0.9, 0), (x, 0.8, 0), 0.72, ALU, 10, "fuel_pump", "pump_can")
        P.tube(m, "trim", (x, -0.2, 0), (x, 0.2, 0), 0.8, blue, 10, "fuel_pump", "pump_band")
    m.rod("trim", (-1.0, 0.9, 0), (0.8, 0.9, 0), (0.24, 0.24), STEEL, "fuel_rail")
    path(m, [(-1.0, -0.9, 0), (-0.4, -1.8, 0.3), (0.5, -2.8, -0.4)], 0.22, M.on(STEEL, M.slats((172, 175, 181), (96, 98, 104), 0.3, 0.15)), name="fuel_line")


PARTS = {n: ("one", lambda m, fn=fn, n=n: fn(m, B.ENGINES[n])) for n, fn in ENGINES.items()}
PARTS |= {"radiator_buggy": ("one", radiator_buggy), "pump_buggy": ("one", pump_buggy)}
PARTS |= {"gearbox_cvt": ("one", cvt), "gearbox_clutch": ("one", clutch), "gearbox_transaxle": ("one", transaxle), "toy_headers": ("toy_headers", headers)}
PIPES = {"pipes_quiet": pipes_quiet, "pipes_slip_on": pipes_slip_on, "pipes_twin": pipes_twin, "pipes_tuned": pipes_tuned, "pipes_stinger": pipes_stinger, "pipes_zoomies": pipes_zoomies}
PARTS |= {k: ("toy", fn) for k, fn in PIPES.items()}
PARTS |= {"tank_plastic": ("toy", tank_plastic), "tank_spun": ("toy", tank_spun), "tank_desert": ("toy", tank_desert), "pack_quad": ("toy", pack(False)), "pack_quad_large": ("toy", pack(True))}
