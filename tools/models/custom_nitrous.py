"""Nitrous that's built up by hand: bottles as big as they've been rolled, with what goes in and on them; the line; nozzles and plates with their solenoids and
jets; what fires it; and purges.

A bottle's zero is the middle of it, and its valve's at the front; it's made 18 cm across and 50 long, and the game stretches it between its ends
(com.reiko.cars.custom.NitrousShapes, which has the same numbers as this). A stage's zero is where its nozzle goes into the side of an intake: everything else
is on a bracket to the right of that. What goes on either has a zero of its own. "one" is a whole one, for the shelf. The line's bent in the game, from "skin"."""
import math

import numpy as np

import custom_turbo as T
import mats as M
import parts as P
from custom_engine import BRASS, BRIGHT, GOLDEN, STEEL
from custom_mech import ALU, HOSE
from custom_turbo import box, lathe, ring, rod, roundel, stud, tube, wire

SMALL = ("nosbottle_", "bottlevalve_", "bottlewarmer_", "nosstage_", "nossolenoid_", "gassolenoid_", "nosjets_", "noscontrol_", "purge_")

PX = 0.16  # to a centimeter
ACROSS, LONG = 18 * PX, 50 * PX
R = ACROSS / 2
FOOT = R + 0.35  # from a bottle's middle down to what its cradle stands on
BLUE, RED = M.brushed((44, 88, 206)), M.brushed((204, 42, 42))
BLUEISH = M.flat((40, 84, 196), 0.04)
BOX = M.flat((30, 31, 36), 0.05)


# ---------------------------------------------------------------- bottles

def label(m, text, at, half, back, color, dot=0.1875):
    """Stuck on each side of a bottle, near the top, and read from that side of the car: so it's not the color the bottle's painted."""
    wide = int(M.text_width(text))
    grid = np.array([[_dot(text, i, j) for i in range(wide)] for j in range(7)])

    def lettering(side):
        def paint(F, rgba):
            x, y, z = (F.P[..., i] / T.BIG for i in range(3))
            down = np.arctan2(side * x, y) - math.radians(51.4)
            u, v = (wide * dot / 2 - side * (z - at)) / dot, down * R / dot + 3.5
            ok = (u >= 0) & (u < wide) & (v >= 0) & (v < 7)
            hit = ok & grid[np.clip(np.floor(v).astype(int), 0, 6), np.clip(np.floor(u).astype(int), 0, wide - 1)]
            rgba[hit, :3] = color
            rgba[(np.abs(z - at) > half - 0.17) | (np.abs(down * R) > 0.86), :3] = color
        return M.on(back, paint)

    r = R + 0.025
    for side, facets in ((1, (0, 1, 2)), (-1, (4, 5, 6))):
        for i in facets:
            a, b = 2 * math.pi * i / 14, 2 * math.pi * (i + 1) / 14
            pts = [(r * math.cos(q), r * math.sin(q), z) for q, z in ((a, at - half), (b, at - half), (b, at + half), (a, at + half))]
            T.panel(m, "trim", pts, lettering(side), out=(math.cos((a + b) / 2), math.sin((a + b) / 2), 0), name="bottle_label")


def _dot(s, i, j):
    x = 0
    for ch in s:
        rows = M.FONT.get(ch, M.FONT[" "])
        if x <= i < x + len(rows[0]):
            return rows[j][i - x] == "#"
        x += len(rows[0]) + 1
    return False


def wound(F, rgba):
    """Thread wound round it both ways, under clear resin."""
    M.paint(F, rgba)
    turn, z = np.arctan2(F.P[..., 0], F.P[..., 1]) * R, F.P[..., 2] / T.BIG
    a, b = turn * 2.4 + z * 3.4, turn * 2.4 - z * 3.4
    over = (np.mod(a, 2.0) < 1.0) ^ (np.mod(b, 2.0) < 1.0)
    rgba[..., :3] = np.clip(rgba[..., :3] * np.where(over, 1.12, 0.84)[..., None], 0, 255)


SHELL = [(-3.72, 0.56), (-3.56, 0.86), (-3.28, 1.20), (-2.92, 1.39), (-2.6, R), (3.35, R), (3.66, 1.34), (3.88, 1.06), (4.0, 0.68)]


def nosbottle(m, kind):
    skin = {"steel": M.paint, "aluminum": M.paint, "carbon": wound}[kind]
    for (z0, r0), (z1, r1) in zip(SHELL, SHELL[1:]):
        lathe(m, "body", (0, 0, 0), [(z0, r0), (z1, r1)], 14, skin, "bottle")
    roundel(m, "body", (0, 0, 4.0), 2, 1, 0.68, M.paint, "bottle_end")
    label(m, "N2O", 0.1, 2.3, M.flat((236, 238, 243), 0.03, edged=False), {"steel": (30, 62, 150), "aluminum": (30, 62, 150), "carbon": (150, 112, 30)}[kind])
    metal = {"steel": STEEL, "aluminum": BRIGHT, "carbon": GOLDEN}[kind]
    tube(m, "trim", (0, 0, -4.0), (0, 0, -3.66), 0.60, metal, 12, "bottle_neck", "nosneck" + kind)
    if kind == "steel":  # (the foot ring that it'd stand on, and a weld round its middle)
        ring(m, "trim", (0, 0, 3.78), 0.92, 1.12, 0.22, 14, STEEL, 2, "bottle_foot", "nosfoot")
    if kind == "carbon":
        for z in (-2.95, 3.35):
            ring(m, "trim", (0, 0, z), R - 0.02, R + 0.05, 0.12, 14, GOLDEN, 2, "bottle_band", "nosband")
    for z in (-2.42, 2.62):
        ring(m, "trim", (0, 0, z), R, R + 0.09, 0.19, 14, STEEL if kind != "carbon" else BOX, 2, "bottle_strap", "nosstrap" + kind)
        box(m, "trim", -R - 0.05, -FOOT, z - 0.24, R + 0.05, -FOOT + 0.62, z + 0.24, M.black, name="bottle_cradle")
        box(m, "trim", R * 0.72, -0.16, z - 0.21, R + 0.26, 0.16, z + 0.21, BRIGHT, name="bottle_latch")


def bottlevalve(m, kind):
    """On the neck, which is behind it; the line goes on at the front."""
    big = 1.22 if kind == "highflow" else 1.0
    mat = {"brass": BRASS, "highflow": BLUE, "remote": BRASS}[kind]
    box(m, "trim", -0.34 * big, -0.34 * big, -0.95, 0.34 * big, 0.34 * big, 0.0, mat, name="bottle_valve")
    tube(m, "trim", (0, 0, -1.28), (0, 0, -0.95), 0.24 * big, BLUE if kind != "highflow" else BRIGHT, 6, "line_fitting", "bvfit" + kind)
    # the disc that lets go before the bottle does, and a gauge
    tube(m, "trim", (-0.34 * big - 0.26, 0, -0.52), (-0.34 * big, 0, -0.52), 0.17, BRIGHT, 6, "burst_disc", "bvdisc")
    tube(m, "trim", (0.34 * big, 0, -0.5), (0.34 * big + 0.2, 0, -0.5), 0.08, BRASS, 6, "gauge_stem", "bvstem")
    tube(m, "trim", (0.34 * big + 0.2, 0.0, -0.5), (0.34 * big + 0.42, 0.0, -0.5), 0.36, BRIGHT, 12, "bottle_gauge", "bvgauge")
    roundel(m, "trim", (0.34 * big + 0.43, 0.0, -0.5), 0, 1, 0.30, dial, "bottle_gauge", "bvdial")
    y = 0.34 * big
    if kind == "remote":
        box(m, "trim", -0.42, y, -0.92, 0.42, y + 0.72, -0.06, BOX, name="valve_motor")
        box(m, "trim", -0.30, y + 0.72, -0.8, 0.30, y + 0.80, -0.2, BLUEISH, name="valve_motor")
        wire(m, [(0.2, y + 0.4, -0.06), (0.5, y + 0.5, 0.5), (0.9, y + 0.3, 1.2)], 0.05, M.flat((196, 44, 40), 0.03, edged=False))
        wire(m, [(0.0, y + 0.4, -0.06), (0.35, y + 0.6, 0.5), (0.8, y + 0.4, 1.2)], 0.05, DARK)
        return
    tube(m, "trim", (0, y, -0.48), (0, y + 0.34, -0.48), 0.11, BRIGHT, 6, "valve_stem", "bvshaft")
    ring(m, "trim", (0, y + 0.42, -0.48), 0.30, 0.48, 0.09, 12, BLACKENED if kind == "brass" else RED, 1, "valve_wheel", "bvwheel" + kind)
    for a in (0, 60, 120):
        c, s = math.cos(math.radians(a)) * 0.32, math.sin(math.radians(a)) * 0.32
        rod(m, "trim", (-c, y + 0.42, -0.48 - s), (c, y + 0.42, -0.48 + s), 0.05, BLACKENED if kind == "brass" else RED, "valve_wheel", square=False)


DARK = M.flat((26, 26, 29), 0.03, edged=False)
BLACKENED = M.flat((40, 41, 46), 0.05)


def dial(F, rgba):
    """A little pressure gauge's face: green where it should be, red over that, and a needle."""
    d = F.P - F.cube.pivot_mid
    r = np.linalg.norm(d, axis=-1) / T.BIG
    a = np.degrees(np.arctan2(d[..., 2], d[..., 1]))
    rgba[..., :3] = (238, 240, 243)
    rgba[(r > 0.20) & (a > 10) & (a < 70), :3] = (58, 168, 78)
    rgba[(r > 0.20) & (a >= 70) & (a < 130), :3] = (206, 50, 44)
    rgba[(r < 0.23) & (np.abs(a - 38) < 9), :3] = (24, 24, 28)
    rgba[r < 0.06, :3] = (24, 24, 28)
    rgba[r > 0.275, :3] = (60, 62, 68)


def siphon(m, kind):
    """What hangs in one from its valve: zero's at the neck, and it goes back from there."""
    m.ring("trim", (0, 0, -0.06), 0.10, 0.44, 0.10, 10, BRASS, 2, "siphon_nut", "sinut")
    if kind == "straight":
        m.rod("trim", (0, 0, 0), (0, 0, 6.6), 0.13, M.flat((198, 124, 74), 0.05), "siphon", square=False)
    elif kind == "bent":
        way = [(0, 0, 0), (0, 0, 4.6), (0, -0.35, 5.6), (0, -1.0, 6.5)]
        for a, b in zip(way, way[1:]):
            m.rod("trim", a, b, 0.13, M.flat((198, 124, 74), 0.05), "siphon", square=False)
    else:
        way = [(0, 0, 0), (0, 0, 1.5), (0, -0.25, 3.0), (0, -0.7, 4.6), (0, -1.0, 6.0)]
        for i, (a, b) in enumerate(zip(way, way[1:])):
            m.rod("trim", a, b, 0.13 if i == 0 else 0.17, BRIGHT if i == 0 else HOSE, "siphon", square=False)
        P.tube(m, "trim", (0, -1.02, 5.9), (0, -1.02, 6.7), 0.34, BRASS, 8, "siphon_weight", "siweight")


def quilt(c, c2, stitch):
    def paint(F, rgba):
        turn, z = np.arctan2(F.P[..., 0], F.P[..., 1]) * R, F.P[..., 2] / T.BIG
        a, b = np.mod(turn * 0.9 + z * 0.9, 1.0), np.mod(turn * 0.9 - z * 0.9, 1.0)
        seam = np.minimum(np.minimum(a, 1 - a), np.minimum(b, 1 - b))
        rgba[..., :3] = np.array(c2) + (np.array(c) - np.array(c2)) * np.clip(seam * 4.0, 0, 1)[..., None]
        rgba[(seam < 0.05), :3] = stitch
    return paint


def bottlewarmer(m, kind):
    """Round the middle of a bottle, between its straps."""
    skin = M.on(M.flat((40, 72, 160), 0.05, edged=False), quilt((206, 210, 218), (150, 156, 168), (236, 238, 243))) if kind == "blanket" else M.on(
        M.flat((34, 35, 40), 0.05, edged=False), quilt((48, 50, 57), (30, 31, 36), (212, 60, 44)))
    prof = [(-2.12, R + 0.03), (-2.0, R + 0.18), (2.2, R + 0.18), (2.32, R + 0.03)]
    lathe(m, "trim", (0, 0, 0), prof, 14, skin, "bottle_blanket")
    if kind == "blanket":
        for z in (-1.0, 0.0, 1.0):
            tube(m, "trim", (R + 0.12, 0.35, z), (R + 0.24, 0.35, z), 0.16, BRIGHT, 8, "snap", "bwsnap")
        return
    box(m, "trim", R + 0.05, -0.1, -0.75, R + 0.55, 0.75, 0.35, BOX, name="thermostat")
    box(m, "trim", R + 0.55, 0.1, -0.5, R + 0.60, 0.55, 0.05, M.flat((60, 196, 96), 0.02), name="thermostat_light")
    rod(m, "trim", (R + 0.3, -0.05, 0.3), (R + 0.3, -1.2, 1.2), 0.10, DARK, "warmer_cord", square=False)


# ---------------------------------------------------------------- the line: each square of "skin" is a piece of it (custom_fuel.fuelline_mats has the same four)

def line_mats(kind):
    if kind == "braided":
        def weave(F, rgba):
            a, b = F.P[..., 0] * 3.0, np.mod(F.P[..., 2], 5.0) * 3.0
            over = (np.mod(a + b, 2.0) < 1.0) ^ (np.mod(a - b, 2.0) < 1.0)
            rgba[..., :3] = np.where(over[..., None], (226, 229, 236), (138, 142, 150))
        return M.on(M.brushed((190, 193, 200), 0.05, edged=False), weave), M.brushed((40, 80, 210), edged=False), M.brushed((58, 104, 230), edged=False), DARK
    if kind == "nylon":
        return M.flat((48, 104, 216), 0.05, edged=False), M.flat((34, 35, 40), 0.04, edged=False), M.flat((206, 172, 92), 0.05, edged=False), DARK
    return M.brushed((206, 210, 218), 0.06, edged=False), M.brushed((40, 80, 210), edged=False), M.brushed((206, 176, 104), edged=False), M.brushed((150, 153, 160), edged=False)


def nosline(m, what, kind):
    mats = line_mats(kind)
    if what == "skin":
        for i, mat in enumerate(mats):
            m.box("trim", 0, -0.2, i * 5.0, 3.2, 0, i * 5.0 + 4.0, mat, name="skin", only=["up"], shades=False)
        return
    line, end, band, _ = mats
    r, big = 0.30, 2.5
    n = 20
    at = lambda i: (math.cos(2 * math.pi * i / n) * (big + 0.18 * math.sin(i)), r + 0.50 * (i // n) + 0.50 * (i % n) / n, math.sin(2 * math.pi * i / n) * (big + 0.18 * math.sin(i)))
    way = [at(i) for i in range(2 * n + 4)]
    way = [(way[0][0] + 0.6, r, way[0][2] - 2.0)] + way + [(way[-1][0] - 1.4, way[-1][1] + 0.5, way[-1][2] + 1.8)]
    for a, b in zip(way, way[1:]):
        m.rod("trim", a, b, r, line, "nitrous_line", square=False)
    for a, b in ((way[0], way[1]), (way[-1], way[-2])):
        a, b = np.array(a), np.array(b)
        d = (b - a) / np.linalg.norm(b - a)
        m.rod("trim", a - d * 0.8, a + d * 0.3, r + 0.16, end, "line_fitting", square=False)
        m.rod("trim", a + d * 0.3, a + d * 0.6, r + 0.22, band, "line_fitting", square=False)


# ---------------------------------------------------------------- stages

SOLENOIDS = 1.5, -0.2, 0.52  # how far out they are, how high they stand, and how far either way of the middle
NOZZLE = 0.42, 0.18  # the middle of a nozzle, and how high that is
BARS = 3.6, 3.0  # a plate, across and along


def bracket(m, kind):
    mat = {"dry": BLACKENED, "fogger": BLACKENED, "plate": BLACKENED, "direct": GOLDEN}[kind]
    box(m, "trim", 0.72, -0.34, -1.08, 2.18, -0.20, 1.08, mat, name="solenoid_bracket")
    box(m, "trim", 0.72, -0.62, -1.08, 0.86, -0.34, 1.08, mat, name="solenoid_bracket")
    for z in (-0.9, 0.9):
        stud(m, 2.02, -0.19, z, 1, 0.07)


def nozzle(m, x, y, z, dry=False, k=1.0):
    """Pointing left, into whatever it's screwed into."""
    tube(m, "trim", (x - 0.62 * k, y, z), (x - 0.26 * k, y, z), 0.13 * k, BRIGHT, 8, "nozzle_tip", "nztip%s" % k)
    tube(m, "trim", (x - 0.26 * k, y, z), (x + 0.10 * k, y, z), 0.23 * k, STEEL if not dry else BRIGHT, 6, "nozzle", "nzhex%s" % k)
    tube(m, "trim", (x + 0.10 * k, y, z), (x + 0.30 * k, y, z), 0.17 * k, BRASS, 8, "nozzle", "nzbody%s" % k)


def fittings(m, x, y, z, dry=False, k=1.0):
    """What the hoses from the solenoids screw onto: blue for nitrous, and red for fuel."""
    for s, mat in ((-1, BLUE), (1, RED))[:1 if dry else 2]:
        tube(m, "trim", (x, y, z + s * 0.16 * k), (x, y, z + s * 0.42 * k), 0.13 * k, mat, 6, "line_fitting", "nzfit%s%s" % (s, k))


def hoses(m, dry=False):
    x, y, d = SOLENOIDS
    nx, ny = NOZZLE
    for s in (-1, 1)[:1 if dry else 2]:
        mat = M.brushed((190, 193, 200), edged=False)
        wire(m, [(nx, ny, s * 0.40), (nx + 0.02, ny, s * 0.62), (nx + 0.35, 0.02, s * 0.66), (x - 0.4, 0.0, s * d)], 0.09, mat)


def nosstage(m, what, kind):
    if what == "unit":  # one of the nozzles for each cylinder, with the ends of its two little pipes
        nozzle(m, 0.42, 0, 0, k=0.72)
        fittings(m, 0.42, 0, 0, k=0.72)
        return
    if what == "plate":
        a, b = BARS[0] / 2, BARS[1] / 2
        mat = M.brushed((206, 209, 216))
        for s in (-1, 1):
            box(m, "trim", min(s * a, s * (a - 0.42)), 0, -b, max(s * a, s * (a - 0.42)), 0.26, b, mat, name="spray_plate")
            box(m, "trim", -a + 0.42, 0, min(s * b, s * (b - 0.42)), a - 0.42, 0.26, max(s * b, s * (b - 0.42)), mat, name="spray_plate")
        tube(m, "trim", (-a + 0.4, 0.17, -0.42), (a - 0.4, 0.17, -0.42), 0.09, BRASS, 8, "spray_bar", "npbar")
        tube(m, "trim", (-a + 0.4, 0.09, 0.42), (a - 0.4, 0.09, 0.42), 0.09, BRASS, 8, "spray_bar", "npbar")
        for i in range(7):
            x = -0.99 + i * 0.33
            for z in (-0.42, 0.42):
                box(m, "trim", x - 0.04, 0.12, z + 0.06, x + 0.04, 0.20, z + 0.11, M.void, name="spray_hole", share="nphole")
        for s in (-1, 1):
            for t in (-1, 1):
                stud(m, s * (a - 0.2), 0.27, t * (b - 0.2), 1, 0.10)
        for z, mat in ((-0.42, BLUE), (0.42, RED)):
            tube(m, "trim", (a, 0.13, z), (a + 0.3, 0.13, z), 0.14, mat, 6, "line_fitting", "npfit%s" % z)
        return
    bracket(m, kind)
    dry = kind == "dry"
    if kind in ("dry", "fogger"):
        nozzle(m, NOZZLE[0], NOZZLE[1], 0, dry)
        hoses(m, dry)
        if dry:  # (what was the fuel's place has a plug in it)
            box(m, "trim", 1.18, -0.2, 0.26, 1.82, -0.06, 0.78, STEEL, name="blank")
    elif kind == "plate":
        for s in (-1, 1):
            wire(m, [(0.05, -0.17, s * 0.42), (0.6, 0.02, s * 0.52), (1.1, 0.0, s * 0.52)], 0.09, M.brushed((190, 193, 200), edged=False))
        if what == "one":
            with m.placed((0, 0, 0), (0, 0, 0), T.up((-BARS[0] / 2 - 0.26, -0.3, 0))):
                nosstage(m, "plate", kind)
    else:  # two blocks that share it out between the cylinders
        for z, mat in ((-0.52, BLUE), (0.52, RED)):
            tube(m, "trim", (1.02, 0.95, z), (1.02, 1.35, z), 0.30, mat, 8, "spray_block", "ndblock%s" % z)
            tube(m, "trim", (1.02, -0.2, z), (1.02, 0.95, z), 0.09, STEEL, 6, "spray_block", "ndpost")
        if what == "one":
            for i, z in enumerate((-2.4, -0.8, 0.8, 2.4)):
                with m.placed((0, 0, 0), (0, 0, 0), T.up((-0.55, 0.3, z))):
                    nosstage(m, "unit", kind)
                for s in (-1, 1):
                    wire(m, [(1.02, 1.3, s * 0.52), (0.6, 1.5, s * 0.52 + (z - s * 0.52) * 0.4), (0.0, 1.0, z), (-0.13, 0.42, z + s * 0.24)], 0.055, M.brushed((206, 210, 218), edged=False))


def solenoid(m, r, high, base, coil, cap, wires, fancy=False):
    """Zero is the middle of its foot. What it lets by goes from right to left through the bottom of it."""
    box(m, "trim", -r, 0, -r, r, 0.40, r, base, name="solenoid_body")
    tube(m, "trim", (r, 0.19, 0), (r + 0.24, 0.19, 0), 0.14, BLUE if cap is BLUE else RED, 6, "line_fitting", "sofit%s%s" % (r, cap is BLUE))
    tube(m, "trim", (-r - 0.18, 0.19, 0), (-r, 0.19, 0), 0.11, BRIGHT, 6, "line_fitting", "soout%s" % r)
    tube(m, "trim", (0, 0.40, 0), (0, 0.40 + high, 0), r * 0.94, coil, 12, "solenoid_coil", "socoil%s%s" % (r, cap is BLUE))
    for y in (0.40 + high * 0.1, 0.40 + high * 0.86):
        ring(m, "trim", (0, y, 0), r * 0.90, r * 0.99, 0.04, 12, BRIGHT, 1, "solenoid_band", "soband%s" % r)
    tube(m, "trim", (0, 0.40 + high, 0), (0, 0.52 + high, 0), r * 0.42, cap, 6, "solenoid_nut", "sonut%s%s" % (r, cap is BLUE))
    if fancy:
        ring(m, "trim", (0, 0.40 + high * 0.48, 0), r * 0.92, r * 1.0, high * 0.16, 12, M.brushed((222, 225, 231)), 1, "solenoid_label", "solabel%s" % r)
    for s, c in ((-1, (206, 44, 40)), (1, (28, 28, 32))):
        wire(m, [(s * 0.08, 0.40 + high * 0.6, r * 0.9), (s * 0.10, 0.3 + high * 0.5, r + 0.28), (s * 0.12, 0.05, r + 0.34)], 0.045, M.flat(c, 0.03, edged=False))


def nossolenoid(m, kind):
    r, high = {"small": (0.30, 0.52), "big": (0.38, 0.66), "race": (0.45, 0.82)}[kind]
    solenoid(m, r, high, BRASS if kind == "small" else BRIGHT, BLUEISH if kind != "race" else M.brushed((36, 72, 180)), BLUE, 2, kind == "race")


def gassolenoid(m, kind):
    r, high = {"brass": (0.30, 0.52), "race": (0.42, 0.72)}[kind]
    solenoid(m, r, high, BRASS if kind == "brass" else BRIGHT, M.flat((186, 36, 36), 0.04) if kind == "brass" else M.brushed((190, 34, 34)), RED, 2, kind == "race")


def nosjets(m, what, kind):
    """In the ends of the hoses; and for the shelf, a pair of them as big as life, more or less."""
    mat = BRASS if kind == "brass" else BRIGHT
    if what == "in":
        fittings(m, 0, 0, 0)
        for s in (-1, 1):
            ring(m, "trim", (0, 0, s * 0.17), 0.05, 0.19, 0.03, 10, mat, 2, "jet", "njring" + kind)
        return
    if what == "dry":
        fittings(m, 0, 0, 0, dry=True)
        ring(m, "trim", (0, 0, -0.17), 0.05, 0.19, 0.03, 10, mat, 2, "jet", "njring" + kind)
        return
    for s, c in ((-1, BLUEISH), (1, M.flat((190, 38, 36), 0.04))):
        x = s * 0.55
        tube(m, "trim", (x, 0, 0), (x, 0.34, 0), 0.40, mat, 6, "jet", "njhex" + kind)
        lathe_up(m, [(0.34, 0.30), (0.62, 0.30), (0.95, 0.13 if kind == "flared" else 0.18), (0.95, 0.07)], mat, "jet", (x, 0, 0))
        roundel(m, "trim", (x, 0.90, 0), 1, 1, 0.09, M.void, "jet_hole", "njhole")
        ring(m, "trim", (x, 0.47, 0), 0.29, 0.325, 0.07, 10, c, 1, "jet_band", "njband%s" % s)


def lathe_up(m, prof, mat, name, at):
    import custom_fuel
    custom_fuel.lathe_up(m, prof, mat, name, 12, at)


# ---------------------------------------------------------------- what fires it: zero is the middle of its top edge, under the dashboard, and it looks back

def noscontrol(m, kind):
    if kind == "button":
        box(m, "trim", -0.62, -1.15, -0.30, 0.62, 0.0, 0.16, BOX, name="nitrous_box")
        tube(m, "trim", (0, -0.58, 0.16), (0, -0.58, 0.26), 0.44, BRIGHT, 12, "button_ring", "ncring")
        tube(m, "trim", (0, -0.58, 0.26), (0, -0.58, 0.46), 0.32, M.flat((214, 34, 30), 0.03), 12, "nitrous_button", "ncbutton")
        return
    w, h = (1.05, 1.5) if kind == "stages" else (1.3, 1.7)
    box(m, "trim", -w, -h, -0.42, w, 0.0, 0.20, BOX if kind == "stages" else M.brushed((58, 62, 72)), name="nitrous_box")
    glass = M.on(M.flat((14, 28, 34), 0.0, edged=False), reading(kind))
    box(m, "trim", -w + 0.16, -h + 0.66, 0.20, w - 0.16, -0.14, 0.24, {"*": BOX, "south": glass}, name="nitrous_screen")
    n = 3
    for i in range(n):  # a lamp for each stage
        x = (i - 1) * 0.42 - (0.25 if kind != "stages" else 0)
        tube(m, "lights", (x, -h + 0.36, 0.20), (x, -h + 0.36, 0.28), 0.11, M.flat([(70, 210, 96), (244, 196, 52), (232, 70, 48)][i], 0.02, edged=False), 8, "stage_lamp", "nclamp%d" % i)
    if kind != "stages":
        tube(m, "trim", (w - 0.38, -h + 0.36, 0.20), (w - 0.38, -h + 0.36, 0.42), 0.22, BRIGHT, 10, "nitrous_knob", "ncknob")


def reading(kind):
    def paint(F, rgba):
        a, b = F.a / max(0.01, F.w), 1 - F.b / max(0.01, F.h)
        green = (96, 240, 150)
        if kind == "stages":  # three steps up
            top = np.where(a < 0.36, 0.30, np.where(a < 0.66, 0.55, 0.80))
        else:
            top = 0.16 + 0.68 * np.clip(a * 1.25 - 0.1, 0, 1)
        rgba[(np.abs(b - top) < 0.07) & (a > 0.08) & (a < 0.92), :3] = green
        rgba[(b < top) & (b > 0.10) & (a > 0.08) & (a < 0.92) & (np.mod(F.a, 1.0) < 0.5), :3] = (28, 96, 70)
    return paint


# ---------------------------------------------------------------- purges

def purge(m, kind):
    if kind == "fender":  # out of its side: zero's on the skin of it, and it looks left
        tube(m, "trim", (-0.10, 0, 0), (0.04, 0, 0), 0.62, BRIGHT, 14, "purge_flange", "pfflange")
        for a in (45, 135, 225, 315):
            stud(m, -0.11, math.sin(math.radians(a)) * 0.48, math.cos(math.radians(a)) * 0.48, 0, 0.07)
        tube(m, "trim", (-0.62, 0, 0), (-0.08, 0, 0), 0.34, M.chrome, 12, "purge_pipe", "pfpipe", r0=0.24)
        roundel(m, "trim", (-0.14, 0, 0), 0, -1, 0.26, M.void, "purge_pipe", "pfhole")
        return
    if kind == "tower":
        tube(m, "trim", (0, -0.4, 0), (0, 0.10, 0), 0.62, BRIGHT, 14, "purge_flange", "ptflange")
        tube(m, "trim", (0, 0.10, 0), (0, 3.3, 0), 0.36, M.chrome, 12, "purge_stack", "ptstack")
        ring(m, "trim", (0, 3.4, 0), 0.30, 0.44, 0.10, 12, GOLDEN, 1, "purge_lip", "ptlip")
        roundel(m, "trim", (0, 3.32, 0), 1, 1, 0.31, M.void, "purge_stack", "pthole")
        for y in (1.0, 2.1):
            ring(m, "trim", (0, y, 0), 0.35, 0.42, 0.06, 12, GOLDEN, 1, "purge_band", "ptband")
        return
    # up out of the cowl, and a bit outward
    tube(m, "trim", (0, -0.5, 0), (0, 0.07, 0), 0.48, BRIGHT, 12, "purge_flange", "pcflange")
    rod(m, "trim", (0, 0.0, 0), (-0.05, 0.55, 0), 0.22, M.chrome, "purge_pipe", square=False)
    rod(m, "trim", (-0.05, 0.50, 0), (-0.34, 1.16, 0), 0.21, M.chrome, "purge_pipe", square=False)
    rod(m, "trim", (-0.33, 1.13, 0), (-0.345, 1.18, 0), 0.15, M.void, "purge_pipe", square=False)
    if kind == "lit":
        rod(m, "body", (-0.24, 0.93, 0), (-0.32, 1.12, 0), 0.30, M.paint, "purge_lamp", square=False)


# ---------------------------------------------------------------- which parts there are

RUN = {"one": "one", "skin": "skin"}
STAGE = {"one": "one", "base": "base"}
PLATED = STAGE | {"plate": "plate"}
PORTED = STAGE | {"unit": "unit"}
JETTED = {"one": "one", "in": "in", "dry": "dry"}
VARIANTS = {"nos_run": RUN, "nos_stage": STAGE, "nos_plated": PLATED, "nos_ported": PORTED, "nos_jetted": JETTED}

PARTS = {"nosbottle_" + k: ("one", lambda m, k=k: nosbottle(m, k)) for k in ("steel", "aluminum", "carbon")}
PARTS |= {"bottlevalve_" + k: ("one", lambda m, k=k: bottlevalve(m, k)) for k in ("brass", "highflow", "remote")}
PARTS |= {"siphon_" + k: ("one", lambda m, k=k: siphon(m, k)) for k in ("straight", "bent", "swinging")}
PARTS |= {"bottlewarmer_" + k: ("one", lambda m, k=k: bottlewarmer(m, k)) for k in ("blanket", "heater")}
PARTS |= {"nosline_" + k: ("nos_run", lambda m, what, k=k: nosline(m, what, k)) for k in ("nylon", "braided", "hard")}
PARTS |= {"nosstage_" + k: (v, lambda m, what, k=k: nosstage(m, what, k)) for k, v in (("dry", "nos_stage"), ("fogger", "nos_stage"), ("plate", "nos_plated"), ("direct", "nos_ported"))}
PARTS |= {"nossolenoid_" + k: ("one", lambda m, k=k: nossolenoid(m, k)) for k in ("small", "big", "race")}
PARTS |= {"gassolenoid_" + k: ("one", lambda m, k=k: gassolenoid(m, k)) for k in ("brass", "race")}
PARTS |= {"nosjets_" + k: ("nos_jetted", lambda m, what, k=k: nosjets(m, what, k)) for k in ("brass", "flared")}
PARTS |= {"noscontrol_" + k: ("one", lambda m, k=k: noscontrol(m, k)) for k in ("button", "stages", "progressive")}
PARTS |= {"purge_" + k: ("one", lambda m, k=k: purge(m, k)) for k in ("cowl", "fender", "tower", "lit")}

# How big the ones that go together on a stand are: up from the middle, either way of it, and half as long as they are.
SIZES = {"nosbottle_" + k: (1.6, 1.6, 4.0, 0) for k in ("steel", "aluminum", "carbon")} | {"nosstage_dry": (1.4, 2.2, 1.4, 0), "nosstage_fogger": (1.4, 2.2, 1.4, 0),
                                                                                         "nosstage_plate": (1.4, 3.2, 1.8, 0), "nosstage_direct": (1.6, 2.2, 3.0, 0)}


def places(f):
    """{slot: [...]}, as in custom_dims.places: under the dashboard, between the wheel and what else hangs there; and where each sort of purge comes out."""
    import custom_dims as D
    s, fr, c = f.size, f.front, f.cabin
    at = lambda x, y, z, turned=False, mirrored=False, v="": (v, round(float(x), 3), round(float(y), 3), round(float(z), 3), mirrored, turned)
    front = lambda x, y, z: (fr.bend(np.array([[x, y, z]], float))[0] if fr.bend is not None else (x, y, z))
    out = {"nitrous_controller": [at(-D.seat_x(s) * 0.5, s.belt - 4.3, f.cowl + 4.3)], "purge": [], "purge_fender": [], "purge_tower": []}
    a = f.axles[0]
    for q in (-1, 1):
        if fr.flat:  # no hood: under the windshield, on the corners of its face
            x, y, z = front(q * s.W * 0.62, s.belt - 0.6, -fr.len)
            out["purge"].append(at(x, y, z + f.cowl - 0.5, mirrored=q > 0))
            out["purge_tower"].append(at(x, y, z + f.cowl - 0.6, mirrored=q > 0))
        elif fr.open:  # on the firewall, either side of the hood
            out["purge"].append(at(q * s.W * 0.80, s.belt + 0.1, f.cowl - 0.6, mirrored=q > 0))
            out["purge_tower"].append(at(q * s.W * 0.80, s.belt - 0.2, f.cowl - 1.0, mirrored=q > 0))
        else:
            x, y, z = front(q * s.W * 0.46, fr.deck(-1.5), -1.5)
            out["purge"].append(at(x, y, z + f.cowl, mirrored=q > 0))
            x, y, z = front(q * s.W * 0.30, fr.deck(-3.0), -3.0)
            out["purge_tower"].append(at(x, y, z + f.cowl, mirrored=q > 0))
        z = min(a + f.on.r + 1.0, f.cowl - 1.6) if not fr.flat else f.cowl + 2.0
        out["purge_fender"].append(at(q * (s.W + 0.05), s.belt - 1.9 if not fr.open else s.sill + 2.0, z if not fr.open else f.cowl - 1.2, mirrored=q > 0))
    return out
