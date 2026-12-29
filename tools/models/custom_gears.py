"""What a gearbox, a driveline and an axle are built from by hand, on an Engine Stand; and the computers that run an engine.

A gearbox's case has zero where a whole one has (custom_mech.gearbox): the back of the engine, at its foot. Its lid's off, so there
are its gears, side by side: the ones that drive on the right, the ones they turn on the left, on the shaft that goes out of the
back. Each pair's made for the first place there is, and the game moves it back by PITCH for each one after that (`along` in
com.reiko.cars.gears.Cases). What's as long as the case is made for each length: "x5" is for five gears.

An axle's zero is its middle, as a whole one's is, and it's open at the back. A driveline's made for each frame, and so are its shaft
and its transfer case; "one" is how they look on the stand."""
import math

import numpy as np

import custom_dims as D
import custom_mech as C
import mats as M
import parts as P
from custom_engine import BLACK, BLUED, BRASS, BRIGHT, COPPER, GOLDEN, RED, STEEL, TITAN, bolted, disc, ringed
from custom_frames import bolt, coated
from custom_mech import ALU, CAST, IRON, fins
from kit import grain, noise

PITCH = 1.05  # from one pair of gears to the next (along(), in Cases.java)
FIRST = 3.0  # where the first pair is
MAIN, COUNTER = (-0.5, 2.7), (1.15, 1.95)  # the two shafts: what goes out, and what drives it
APART = math.hypot(MAIN[0] - COUNTER[0], MAIN[1] - COUNTER[1])
PAIR = 60  # teeth on both gears of a pair (Teeth.PAIR)
X0, X1, FLOOR, RIM = -2.4, 2.7, 0.6, 3.7  # the case: its sides, bottom and top edge
LENGTHS = {"one": 5, "x4": 4, "x5": 5, "x6": 6, "x8": 8}
GEARS = {"one": 21} | {"t%d" % t: t for t in range(12, 37, 3)}
VOID = M.flat((26, 26, 29), 0.05, edged=False)
MAGNESIUM = M.brushed((122, 118, 104))
CARBON = M.mesh((34, 35, 39), (52, 54, 60), 0.5)


def long(n):
    """How long the inside of a case for `n` gears is."""
    return n * PITCH + 0.8


# ---------------------------------------------------------------- gears

def gear(m, c, ax, half, r, color, teeth, name="gear", hub=(70, 72, 78), spokes=0, deep=0.12, n=12):
    """A toothed wheel about `c`, along axis `ax`."""
    c = np.array(c, float)
    side = np.eye(3)[ax] * half

    def cut(d, a):
        gone = (d > r * (1 - deep)) & (np.mod(a * teeth / (2 * math.pi), 1.0) < 0.46)
        if spokes:
            gone |= (d > r * 0.36) & (d < r * 0.66) & (np.abs(np.mod(a * spokes / (2 * math.pi), 1.0) - 0.5) < 0.30)
        return gone
    face = ringed(color, [(0.66, 0.84, 0.88), (0.84, 1.1, 1.12)], 0.26, hub)
    disc(m, c - side, ax, -1, r, face, name, cut)
    disc(m, c + side, ax, 1, r, face, name, cut)
    toothed = M.slats(M.col(color), M.col(color) * 0.45, 0.5, 0.25, vertical=True)
    m.ring("trim", c, r * 0.6, r * 0.93, half - 0.01, n, toothed, ax, name, only=["up"])


STYLES = {"helical": dict(color=(158, 161, 168), half=0.27), "wide": dict(color=(118, 124, 146), half=0.38, hub=(48, 50, 58)), "straight": dict(color=(206, 209, 216), half=0.30, hub=(196, 158, 70), spokes=5)}


def pair(m, teeth, kind):
    """Two gears in mesh, with `teeth` on the one that drives."""
    s = STYLES[kind]
    k = 10 if kind == "straight" else 14
    for (x, y), t in ((COUNTER, teeth), (MAIN, PAIR - teeth)):
        r = APART * t / PAIR * 1.04
        gear(m, (x, y, FIRST), 2, s["half"], r, s["color"], max(8, int(r * k)), hub=s.get("hub", (70, 72, 78)), spokes=s.get("spokes", 0) if r > 0.8 else 0)


# ---------------------------------------------------------------- the case, and what's as long as it is

def oily(F, rgba):
    """The bottom of the case, with oil in it."""
    rgba[..., :3] = np.array([58, 44, 28.0]) * (1 + 0.25 * (noise(F.P, 1.6, 9) - 0.5))[..., None]


def gearcase(m, n, mat, band=None, ribs=STEEL, heavy=False):
    L, y = long(n), MAIN[1]
    a, b = 2.2, 2.2 + L
    # the bell housing, open at the front for the clutch
    P.lathe(m, "trim", (0, y, 0), [(0.0, 2.62), (0.5, 2.62), (0.9, 2.4), (2.2, 1.95)], 12, mat, "bell_housing", start=15)
    m.ring("trim", (0, y, 0.18), 2.36, 2.78, 0.18, 12, mat, 2, "bell_housing", "bellring", start=15)
    for i in range(6):
        t = math.radians(30 + 60 * i)
        bolt(m, 2.6 * math.cos(t), y + 2.6 * math.sin(t), 0.0, 2, 0.16)
    P.roundel(m, "trim", (0, y, 2.12), 2, -1, 1.95, M.on(mat, lambda F, c: c.__setitem__((..., slice(0, 3)), c[..., :3] * 0.72)), "bell_housing")
    m.box("trim", -2.75, y - 0.9, 0.9, -2.2, y - 0.1, 1.7, M.rubber, name="clutch_boot")
    m.rod("trim", (-2.6, y - 0.5, 1.3), (-3.3, y - 0.6, 1.0), (0.14, 0.24), M.steel, "clutch_fork")
    # the box behind it, with no lid
    wall = 0.28
    lip = M.brushed((176, 179, 186))
    m.box("trim", X0, FLOOR, a, X0 + wall, RIM, b, mat, name="gearcase")
    m.box("trim", X1 - wall, FLOOR, a, X1, RIM, b, mat, name="gearcase")
    for z in (a, b - wall):
        m.box("trim", X0 + wall, FLOOR, z, X1 - wall, RIM, z + wall, mat, name="gearcase")
    m.box("trim", X0 + 0.1, FLOOR - 0.12, a + 0.1, X1 - 0.1, FLOOR + 0.1, b - 0.1, {"*": mat, "up": oily}, name="gearcase")
    for x in (X0 - 0.12, X1 - 0.33):
        m.box("trim", x, RIM - 0.02, a - 0.06, x + 0.45, RIM + 0.14, b + 0.06, lip, name="case_rim")
    for z in (a - 0.06, b - 0.36):
        m.box("trim", X0 + 0.33, RIM - 0.02, z, X1 - 0.33, RIM + 0.14, z + 0.42, lip, name="case_rim")
    for i in range(n):
        z = FIRST + PITCH * i
        for x, k in ((X0, -1), (X1, 1)):
            lo, hi = sorted((x, x + k * 0.2))
            m.box("trim", lo, FLOOR + 0.1, z - 0.14, hi, RIM - 0.2, z + 0.14, mat, name="case_rib", share="caserib%d" % k)
    if band:
        m.box("trim", X1 - 0.02, 1.6, a + 0.7, X1 + 0.24, 2.6, a + 2.7, band, name="case_plate")
        m.box("trim", X0 - 0.24, 1.6, a + 0.7, X0 + 0.02, 2.6, a + 2.7, band, name="case_plate")
    if heavy:
        m.box("trim", X1, 1.2, a + 3.4, X1 + 1.2, 3.0, a + 5.8, mat, name="power_takeoff")
        for q in (-1, 1):
            bolt(m, X1 + 1.2, 2.1 + q * 0.6, a + 4.6 + q * 0.8, 0, 0.2)
    bolt(m, X0, 1.1, b - 0.9, 0, 0.26, BRASS)
    # out of the back
    P.lathe(m, "trim", (0, 2.6, b), [(-0.02, 1.35), (0.4, 1.0), (1.3, 0.95)], 10, mat, "tail_shaft")
    P.roundel(m, "trim", (0, 2.6, b + 1.3), 2, 1, 0.95, M.on(mat, lambda F, c: c.__setitem__(np.linalg.norm(F.P - F.cube.pivot_mid, axis=-1) < 0.6, (34, 35, 39, 255))), "tail_shaft")
    m.box("trim", -2.5, 0.15, b - 0.9, 2.5, 0.62, b + 0.4, IRON, name="transmission_mount")


def bearings(m, n, kind):
    """One at each end of each shaft."""
    out, race, balls = {"ball": ((128, 131, 138), (196, 199, 206), (226, 229, 236)), "roller": ((104, 108, 118), (170, 173, 182), (206, 180, 110)), "ceramic": ((196, 199, 206), (232, 232, 226), (250, 248, 238))}[kind]

    def face(F, rgba):
        q = F.P - F.cube.pivot_mid
        d, a = np.linalg.norm(q, axis=-1), np.arctan2(q[..., 1], q[..., 0])
        R = d.max() / math.sqrt(2)
        rgba[..., :3] = out
        rgba[d < R * 0.78, :3] = (46, 47, 52)
        rgba[(d < R * 0.78) & (np.mod(a * 8 / (2 * math.pi), 1.0) < (0.62 if kind != "roller" else 0.78)), :3] = balls
        rgba[d < R * 0.50, :3] = race
        rgba[d < R * 0.30, :3] = (40, 41, 45)
    b = 2.2 + long(n)
    for z0, z1 in ((2.02, 2.68), (b - 0.48, b + 0.1)):
        for (x, y), r in ((MAIN, 0.78), (COUNTER, 0.66)):
            if z0 > 2.5 or (x, y) == MAIN:
                P.tube(m, "trim", (x, y, z0), (x, y, z1), r, M.brushed(out), 10, "gear_bearing", "gearbearing%s" % r)
            else:
                P.tube(m, "trim", (x, y, 2.44), (x, y, z1), r, M.brushed(out), 10, "gear_bearing", "gearbearingc")
            for z, s in ((z0 - 0.02 if (x, y) == MAIN or z0 > 2.5 else 2.42, -1), (z1 + 0.02, 1)):
                P.roundel(m, "trim", (x, y, z), 2, s, r * 0.97, face, "gear_bearing", "bearingface%s" % r)


def splined(c):
    c = M.col(c)
    return M.slats(c, c * 0.55, 0.5, 0.25)


def shafts(m, n, c, r=0.27, drilled=False):
    """The one from the clutch and out of the back, and the one below it that drives."""
    b = 2.2 + long(n)
    mat = M.brushed(c)
    (x, y), (u, v) = MAIN, COUNTER
    P.tube(m, "trim", (0, y, 0.0), (0, y, 2.1), r * 0.95, splined(c), 8, "input_shaft", "inputshaft")
    P.tube(m, "trim", (0, y, -0.25), (0, y, 0.0), r * 0.55, mat, 6, "input_shaft", "inputtip")
    P.tube(m, "trim", (x, y, 2.1), (x, y, b + 0.2), r, mat, 8, "main_shaft", "mainshaft")
    P.tube(m, "trim", (u, v, 2.3), (u, v, b - 0.1), r, mat, 8, "counter_shaft", "countershaft")
    P.tube(m, "trim", (0, 2.6, b + 0.9), (0, 2.6, b + 1.9), r * 1.7, splined(c), 8, "output_shaft", "outputshaft")
    if drilled:
        for z, s in ((-0.27, -1), (b + 1.92, 1)):
            P.roundel(m, "trim", (0, y if s < 0 else 2.6, z), 2, s, r * (0.4 if s < 0 else 1.0), VOID, "drilling")


def synchros(m, n, ring, hub, square=False):
    """The hubs that slide between one gear and the next, with what each has to grab them by; and the forks that slide them."""
    x, y = MAIN
    rail = (1.55, 3.95)
    b = 2.2 + long(n)
    m.rod("trim", (*rail, 2.5), (*rail, b - 0.4), 0.13, BRIGHT, "fork_rail", square=False)
    for i in range(0, n, 2):
        z = FIRST + PITCH * (i + 0.5)
        P.tube(m, "trim", (x, y, z - 0.13), (x, y, z + 0.13), 0.92, hub, 12, "synchro_hub", "synchrohub")
        for s in (-1, 1):
            if square:
                for k in range(6):
                    t = 2 * math.pi * k / 6
                    X, Y = x + 0.62 * math.cos(t), y + 0.62 * math.sin(t)
                    m.box("trim", X - 0.17, Y - 0.17, z + s * 0.12, X + 0.17, Y + 0.17, z + s * 0.25, ring, name="dog", share="dog")
            else:
                P.tube(m, "trim", (x, y, z + s * 0.12), (x, y, z + s * 0.22), 0.80, ring, 12, "synchro_ring", "synchroring")
        # its fork, over the top
        m.box("trim", rail[0] - 0.22, rail[1] - 0.24, z - 0.16, rail[0] + 0.22, rail[1] + 0.24, z + 0.16, BRASS, name="shift_fork", share="forkhub")
        m.rod("trim", (rail[0], rail[1], z), (x + 0.1, y + 1.22, z), (0.14, 0.09), BRASS, "shift_fork")
        m.rod("trim", (x + 0.2, y + 1.22, z), (x - 0.75, y + 0.62, z), (0.14, 0.09), BRASS, "shift_fork")


LEVERS = {4: (5.4, 3.6), 5: (5.8, 3.0), 6: (6.2, 2.8), 8: (7.6, 5.0)}


def cover(m, n, kind):
    """The lid, with the lever that comes up out of it."""
    a, b = 2.2, 2.2 + long(n)
    y = RIM + 0.14
    if kind == "finned":
        mat = ALU
        m.box("trim", X0 + 0.05, y, a + 0.1, X1 - 0.05, y + 0.28, b - 0.1, mat, name="gear_cover")
        k = 9
        for i in range(k):
            x = X0 + 0.35 + (X1 - X0 - 0.7) * i / (k - 1)
            m.box("trim", x - 0.1, y + 0.28, a + 0.35, x + 0.1, y + 0.65, b - 0.35, M.brushed((206, 209, 216)), name="cover_fin", share="coverfin")
    else:
        mat = coated((54, 56, 62), 0.05)
        m.box("trim", X0 - 0.05, y, a, X1 + 0.05, y + 0.14, b, mat, name="gear_cover")
        m.box("trim", X0 + 0.4, y + 0.14, a + 0.45, X1 - 0.4, y + 0.42, b - 0.45, M.on(mat, pressed), name="gear_cover")
        m.box("trim", X0 + 0.75, y + 0.42, a + 0.8, X1 - 0.75, y + 0.56, b - 0.8, mat, name="gear_cover")
    for i in range(max(3, n // 2 + 1)):
        z = a + 0.35 + (b - a - 0.7) * i / max(2, n // 2)
        for x in (X0 + 0.17, X1 - 0.17):
            bolt(m, x, y + (0.28 if kind == "finned" else 0.14), z, 1, 0.15)
    z, L = LEVERS[n]
    with m.placed((0, 0, 0), (0, 0, 0), (0, 0.1, 0)):
        C.shifter(m, z, L, M.black if kind == "stamped" else M.chrome)


def pressed(F, rgba):
    """A cross pressed into tin, to stiffen it."""
    if F.n[1] > 0.6 and F.w > 1 and F.h > 1:
        d = np.minimum(np.abs(F.a / F.w - F.b / F.h), np.abs(F.a / F.w + F.b / F.h - 1))
        rgba[d < 0.05, :3] *= 1.3


# ---------------------------------------------------------------- the clutch

def clutch_disc(m, z, kind, R=2.05):
    c, back = {"organic": ((150, 112, 72), (112, 114, 120)), "kevlar": ((206, 184, 88), (120, 122, 128)), "ceramic": ((196, 120, 76), (150, 153, 160)), "twin": ((44, 45, 50), (222, 184, 96))}[kind]
    pucks = kind == "ceramic"

    def face(F, rgba):
        q = F.P - F.cube.pivot_mid
        d, a = np.linalg.norm(q, axis=-1), np.arctan2(q[..., 1], q[..., 0])
        rgba[..., :3] = M.col(back) * (1 + 0.05 * np.sin(d * 13))[..., None]
        lining = d > R * 0.62
        rgba[lining, :3] = (M.col(c) * (1 + 0.22 * (grain(F.P, 6) - 0.5))[..., None])[lining]
        if not pucks:
            rgba[lining & (np.mod(a * 16 / (2 * math.pi), 1.0) < 0.12), :3] *= 0.6
        rgba[(np.abs(d - R * 0.81) < 0.12) & (np.abs(np.mod(a * 12 / (2 * math.pi), 1.0) - 0.5) < 0.12), :3] = (212, 184, 110)
        spring = (np.abs(d - R * 0.42) < 0.24) & (np.abs(np.mod(a * 4 / (2 * math.pi), 1.0) - 0.5) < 0.24)
        rgba[spring, :3] = np.where((np.mod(a[spring] * 14, 1.0) < 0.5)[..., None], M.col({"organic": (60, 110, 200), "kevlar": (60, 160, 90), "ceramic": (206, 44, 44), "twin": (206, 44, 44)}[kind]), 40)
        rgba[d < R * 0.21, :3] = (74, 76, 82)
        rgba[d < R * 0.12, :3] = (28, 28, 31)

    def cut(d, a):
        return (d > R * 0.60) & (np.mod(a * 6 / (2 * math.pi), 1.0) < 0.36) if pucks else (d > R * 0.96) & (np.mod(a * 8 / (2 * math.pi), 1.0) < 0.1)
    for s in (-1, 1):
        disc(m, (0, MAIN[1], z + s * 0.12), 2, s, R, face, "clutch_disc", cut, "clutch%s" % kind)
    if not pucks:
        m.ring("trim", (0, MAIN[1], z), R * 0.7, R * 0.965, 0.12, 16, M.flat(c, 0.08), 2, "clutch_disc", only=["up"])
    P.tube(m, "trim", (0, MAIN[1], z - 0.3), (0, MAIN[1], z + 0.3), 0.42, M.brushed((112, 114, 120)), 8, "clutch_hub", "clutchhub")


def clutch(m, kind):
    if kind == "twin":
        clutch_disc(m, 1.12, kind, 1.95)
        P.tube(m, "trim", (0, MAIN[1], 0.86), (0, MAIN[1], 0.98), 1.98, STEEL, 14, "floater", "floater")
    clutch_disc(m, 0.72, kind)


def pressure_plate(m, kind):
    """The cover that's bolted over the disc, with the spring's fingers in the middle of it, and gaps to see the disc by."""
    y, R, z = MAIN[1], 2.32, 0.2
    c, fingers = {"stock": ((116, 119, 126), (150, 146, 128)), "heavy": ((46, 86, 176), (176, 179, 186)), "race": ((190, 38, 40), (222, 184, 96))}[kind]
    k = 18 if kind == "stock" else 12

    def face(F, rgba):
        q = F.P - F.cube.pivot_mid
        d, a = np.linalg.norm(q, axis=-1), np.arctan2(q[..., 1], q[..., 0])
        rgba[..., :3] = M.col(c) * (1 + 0.10 * (grain(F.P, 4) - 0.5))[..., None]
        rgba[(d > R * 0.62) & (d < R * 0.67), :3] *= 0.55
        spring = d < R * 0.60
        rgba[spring, :3] = M.col(fingers)
        rgba[spring & (np.mod(a * k / (2 * math.pi), 1.0) < 0.2), :3] = (44, 45, 49)
        rgba[(np.abs(d - R * 0.88) < 0.14) & (np.abs(np.mod(a * 6 / (2 * math.pi), 1.0) - 0.5) < 0.06), :3] = (222, 225, 232)

    def cut(d, a):
        gone = d < R * 0.24
        gone |= (d > R * 0.70) & (np.mod(a * 6 / (2 * math.pi), 1.0) < 0.42) & (d < R * (0.96 if kind != "race" else 1.1))
        return gone
    disc(m, (0, y, z - 0.18), 2, -1, R, face, "pressure_plate", cut)
    disc(m, (0, y, z + 0.16), 2, 1, R, face, "pressure_plate", cut)
    m.ring("trim", (0, y, z), R * 0.66, R * 0.73, 0.16, 14, M.flat(tuple(int(v * 0.8) for v in c), 0.05), 2, "pressure_plate", only=["up"])


# ---------------------------------------------------------------- drivelines

SHOW = (-5.4, 5.4)  # from where to where the shaft goes, on the stand
AT = 3.4  # and how high it is (EngineStandBlockEntity.AXIS)


def runs(f):
    """Each length of shaft there is in `f`: from where to where; and whether there's a bearing between two of them."""
    y = C.heights(f) + 2.6
    a, b = f.engine + 12.4, f.diff - 2.4
    out, mid = [], None
    if f.rear_engine or b <= a + 1:
        z = (f.axles[1] if f.rear_engine else f.diff) - 1.8
        out.append(((0, f.hub, z - 1.4), (0, f.hub, z)))
    elif b - a > 24:
        mid = (0, y - 0.6, (a + b) / 2)
        out += [((0, y, a), mid), (mid, (0, f.hub, b))]
    else:
        out.append(((0, y, a), (0, f.hub, b)))
    if f.tandem and not f.rear_engine:
        out += [((0, f.hub + 1.2, p + 2.4), (0, f.hub, q - 2.4)) for p, q in zip(f.back, f.back[1:])]
    return out, mid


def yokes(m, f, mat=None):
    """The ends, the bearing and the brackets: what's there whatever the shaft's made of."""
    out, mid = runs(f)
    if f.single:
        C.chain(m, f)
    for a, b in out:
        C.joint(m, *a)
        C.joint(m, *b)
    if mid:
        _, y, z = mid
        m.box("trim", -1.6, y - 1.2, z - 0.6, 1.6, y + 1.0, z + 0.6, M.black, name="centre_bearing")


def show_driveline(m, kind):
    """On the stand: the yoke at each end and the bearing between, on the rail it all hangs from."""
    a, b = SHOW
    rail = {"rear": M.black, "front": ALU, "all": M.flat((52, 74, 112), 0.05), "four": coated((62, 84, 62), 0.08)}[kind]
    wide = 1.0 if kind in ("rear", "front") else 1.3
    m.box("trim", -wide, 0.2, a - 0.2, wide, 0.7, b + 0.6, rail, name="driveline_rail")
    for z in (a - 0.5, b + 0.1):
        m.box("trim", -1.2, 0.2, z, 1.2, AT - 1.0, z + 0.4, rail, name="driveline_bracket")
        m.ring("trim", (0, AT, z + 0.2), 0.75, 1.3, 0.2, 10, rail, 2, "driveline_bracket", "drivebracket")
        P.tube(m, "trim", (0, AT, z - 0.12), (0, AT, z + 0.52), 0.8, M.brushed((150, 153, 160)), 10, "flange", "driveflange")
        for q in (-1, 1):
            bolt(m, q * 0.95, 0.72, z + 0.2, 1, 0.18)
    m.box("trim", -0.9, 0.7, 0.9, 0.9, AT - 0.9, 1.4, rail, name="driveline_bracket")
    m.ring("trim", (0, AT, 1.15), 0.78, 1.25, 0.3, 10, M.rubber, 2, "centre_bearing", "centrebearing")
    if kind != "rear":  # and the front wheels' share
        for q in (-1, 1):
            m.rod("trim", (q * 1.2, 0.6, a + 0.9), (q * 3.6, 0.9, a + 0.9), 0.3, M.steel, "axle", square=False)
            P.tube(m, "trim", (q * 1.5, 0.63, a + 0.9), (q * 2.5, 0.63, a + 0.9), 0.55, M.on(M.rubber, M.slats((44, 44, 48), (20, 20, 22), 0.5, 0.25, vertical=True)), 8, "cv_boot", "showcv")
        if kind == "four":
            P.tube(m, "trim", (-1.3, 0.75, a + 0.9), (1.3, 0.75, a + 0.9), 1.0, IRON, 10, "axle_housing", "showaxle")


def driveline_rear(m, f=None):
    yokes(m, f) if f else show_driveline(m, "rear")


def driveline_front(m, f=None):
    C.drive_front(m, f) if f else show_driveline(m, "front")


def front_axle(m, f, solid=False):
    y, z = f.hub, f.axles[0]
    if solid:
        s = f.on
        P.tube(m, "trim", (-(s.track - 2.0), y, z), (s.track - 2.0, y, z), 0.8, IRON, 8, "axle_housing", None)
        P.lathe(m, "trim", (1.6, y, z), [(-1.8, 0.9), (-0.9, 1.9), (0.9, 1.9), (1.7, 1.0)], 10, IRON, "axle_housing")
        P.roundel(m, "trim", (1.6, y, z - 1.8), 2, -1, 1.0, IRON, "axle_housing")
    else:
        C.half_shafts(m, f, 0)
        P.tube(m, "trim", (0.4, y, z - 1.3), (0.4, y, z + 1.6), 1.5, ALU, 8, "front_differential", "fdiff")


def driveline_all(m, f=None):
    if f:
        yokes(m, f)
        front_axle(m, f)
    else:
        show_driveline(m, "all")


def driveline_four(m, f=None):
    if f:
        yokes(m, f)
        front_axle(m, f, True)
    else:
        show_driveline(m, "four")


SHAFTS = {"steel": (0.62, M.steel, None), "aluminum": (0.74, M.brushed((206, 209, 216)), (58, 60, 66)), "chromoly": (0.70, M.brushed((96, 98, 108)), (222, 184, 96)), "carbon": (0.72, CARBON, (196, 199, 206))}


def propshaft(m, f, kind):
    """The tube, with its ends in another metal; in as many lengths as there are."""
    r, mat, ends = SHAFTS[kind]
    for a, b in runs(f)[0] if f else [((0, AT, SHOW[0] + 0.4), (0, AT, SHOW[1] - 0.4))]:
        a, b = np.array(a, float), np.array(b, float)
        L = np.linalg.norm(b - a)
        m.rod("trim", a, b, r, mat, "drive_shaft", square=False)
        if ends and L > 4:
            for p, q in ((a, b), (b, a)):
                way = (q - p) / L
                m.rod("trim", p + way * 0.7, p + way * 1.5, r + 0.07, M.brushed(ends), "drive_shaft", square=False)


def joints(m, kind):
    """One at each end of the shaft, on the stand."""
    for z, s in ((SHOW[0] + 0.25, 1), (SHOW[1] - 0.25, -1)):
        if kind == "cv":
            P.tube(m, "trim", (0, AT, z - 0.35), (0, AT, z + 0.35), 0.98, BRIGHT, 12, "cv_joint", "cvjoint")
            P.tube(m, "trim", (0, AT, z + s * 0.35), (0, AT, z + s * 1.25), 0.86, M.on(M.rubber, M.slats((44, 44, 48), (20, 20, 22), 0.5, 0.25, vertical=True)), 10, "cv_boot", "cvboot%d" % s)
        else:
            mat, r = (BLUED, 1.0) if kind == "heavy" else (M.iron, 0.88)
            m.box("trim", -r, AT - r * 0.45, z - 0.5, r, AT + r * 0.45, z + 0.1, mat, name="u_joint")
            m.box("trim", -r * 0.45, AT - r, z - 0.1, r * 0.45, AT + r, z + 0.5, mat, name="u_joint")
            for q in (-1, 1):
                P.tube(m, "trim", (q * (r - 0.05), AT, z - 0.2), (q * (r + 0.1), AT, z - 0.2), 0.28, BRASS if kind == "heavy" else BRIGHT, 8, "u_joint_cap", "ujcap")
                P.tube(m, "trim", (0, AT + q * (r - 0.05), z + 0.2), (0, AT + q * (r + 0.1), z + 0.2), 0.28, BRASS if kind == "heavy" else BRIGHT, 8, "u_joint_cap", "ujcapy")


TRANSFERS = {"chain": (ALU, False), "planetary": (M.flat((60, 84, 128), 0.05), False), "gear": (IRON, True), "crawler": (M.flat((236, 184, 36), 0.05), True)}


def transfer(m, f, kind):
    mat, lever = TRANSFERS[kind]
    if f:
        C.transfer(m, f, mat, lever)
        if kind == "crawler":  # another one behind it, and a lever for that
            y = C.heights(f) + 2.6
            z = f.engine + 11.0 if not f.rear_engine else f.axles[1] - 6
            m.box("trim", -1.4, y - 1.6, z + 1.4, 3.2, y + 1.2, z + 3.4, ALU, name="transfer_case")
            m.rod("trim", (2.7, y + 1.0, z + 2.4), (3.3, y + 5.2, z + 3.0), 0.2, M.chrome, "transfer_lever")
            m.box("trim", 2.8, y + 4.8, z + 2.6, 3.8, y + 5.8, z + 3.6, M.flat((236, 238, 240), 0.03), name="transfer_lever")
        return
    z = -2.2
    m.box("trim", -1.7, AT - 1.7, z - 1.2, 1.7, AT + 1.5, z + 1.2, mat, name="transfer_case")
    m.box("trim", 1.2, AT - 2.6, z - 1.1, 3.9, AT + 0.6, z + 1.1, mat, name="transfer_case")
    m.box("trim", -1.85, AT - 1.8, z - 0.12, 4.0, AT + 1.6, z + 0.12, STEEL, name="case_seam")
    P.tube(m, "trim", (2.7, AT - 1.4, z - 2.1), (2.7, AT - 1.4, z + 1.6), 0.8, mat, 10, "transfer_case", "tcshow")
    P.tube(m, "trim", (2.7, AT - 1.4, z - 2.5), (2.7, AT - 1.4, z - 2.1), 0.5, BRIGHT, 8, "flange", "tcflange")
    P.tube(m, "trim", (0, AT, z + 1.2), (0, AT, z + 1.7), 1.2, mat, 10, "transfer_case", "tcback")
    if kind == "chain":
        m.box("trim", 1.0, AT - 2.0, z - 1.32, 3.6, AT + 0.2, z - 1.08, M.slats((132, 134, 140), (52, 53, 57), 0.5, 0.25, vertical=True), name="chain_window")
    if kind == "planetary":
        P.roundel(m, "trim", (0, AT, z + 1.72), 2, 1, 1.05, ringed((206, 180, 110), [(0.5, 0.7, 0.7)], 0.3), "planetary")
    if kind == "crawler":
        m.box("trim", -1.5, AT - 1.5, z + 1.6, 1.5, AT + 1.3, z + 3.0, ALU, name="transfer_case")
    if lever:
        for x, k in ((0.9, (206, 34, 36)), (1.6, (236, 238, 240)))[:2 if kind == "crawler" else 1]:
            m.rod("trim", (x, AT + 1.4, z), (x + 0.3, AT + 4.0, z + 0.7), 0.17, M.chrome, "transfer_lever")
            m.box("trim", x - 0.1, AT + 3.8, z + 0.3, x + 0.7, AT + 4.6, z + 1.1, M.flat(k, 0.03), name="transfer_lever")


# ---------------------------------------------------------------- axles; zero is the middle

def axlehousing(m, kind):
    mat = {"iron": IRON, "aluminum": ALU, "heavy": coated((44, 46, 52), 0.06)}[kind]
    k = 1.06 if kind == "heavy" else 1.0
    P.lathe(m, "trim", (0, 0, 0), [(-2.6, 0.75 * k), (-1.9, 0.95 * k), (-1.0, 1.9 * k), (1.0, 2.0 * k), (1.5, 1.85 * k)], 12, mat, "differential", start=15)
    m.ring("trim", (0, 0, 1.46), 1.55 * k, 2.02 * k, 0.12, 12, M.brushed((168, 171, 178)), 2, "differential", "diffrim", start=15)
    P.roundel(m, "trim", (0, 0, -1.05), 2, 1, 1.8, VOID, "differential")
    P.tube(m, "trim", (0, 0, -3.0), (0, 0, -2.6), 0.8, STEEL, 10, "pinion_flange", "pinionflange")
    for s in (-1, 1):
        P.tube(m, "trim", (s * 1.6, 0, 0), (s * 2.7, 0, 0), 0.95 * k, mat, 10, "differential", "diffarm%s" % k)
        P.tube(m, "trim", (s * 2.55, 0, 0), (s * 2.8, 0, 0), 1.1 * k, M.brushed((150, 153, 160)) if kind != "heavy" else mat, 10, "differential", "diffcollar")
    if kind == "aluminum":
        for i in range(5):
            m.box("trim", -1.5 + i * 0.75 - 0.1, -2.3, -0.8, -1.5 + i * 0.75 + 0.1, -1.7, 1.2, ALU, name="diff_fin", share="alufin")
    if kind == "heavy":
        for q in (-1, 1):
            m.rod("trim", (q * 0.3, 2.3, 0.3), (q * 2.7, 1.0, 0.3), (0.2, 0.5), mat, "axle_brace")
        m.box("trim", -0.6, 1.9, -0.2, 0.6, 2.45, 0.8, mat, name="axle_brace")
        m.box("trim", -1.3, -2.45, -1.6, 1.3, -2.05, 1.1, STEEL, name="skid_plate")


def carrier(m, kind):
    """What holds the wheels' gears, across the middle, with a bearing at each end."""
    c = {"open": (142, 145, 152), "clutch": (112, 118, 136), "helical": (176, 179, 186), "locker": (120, 122, 128), "spool": (196, 199, 206)}[kind]
    for s in (-1, 1):
        P.tube(m, "trim", (s * 1.15, 0, 0.1), (s * 1.5, 0, 0.1), 0.62, BRIGHT, 10, "carrier_bearing", "carrierbearing")
        P.roundel(m, "trim", (s * 1.52, 0, 0.1), 0, s, 0.34, VOID, "carrier_bearing")
    if kind == "spool":
        P.tube(m, "trim", (-1.15, 0, 0.1), (1.15, 0, 0.1), 0.66, M.brushed(c), 10, "spool", "spoolbody")
        for x in (-0.55, 0.75):
            gear(m, (x, 0, 0.1), 0, 0.1, 1.15, c, 30, "spool", spokes=6, deep=0.0)
        return

    def body(F, rgba):
        M.brushed(c)(F, rgba)
        if kind == "clutch":  # its plates, by way of the slots
            rgba[np.abs(np.mod(F.x * 4, 1.0) - 0.5) < 0.22, :3] *= 0.55
        if kind == "locker":
            rgba[F.x > 0.35, :3] = (38, 78, 176)
    P.tube(m, "trim", (-1.15, 0, 0.1), (1.15, 0, 0.1), 1.02, body, 12, "carrier", "carrier%s" % kind)
    if kind == "helical":
        for i in range(6):
            t = math.radians(60 * i + 30)
            y, z = 0.98 * math.cos(t), 0.1 + 0.98 * math.sin(t)
            P.tube(m, "trim", (-0.9, y, z), (0.9, y, z), 0.27, M.slats((222, 184, 96), (120, 92, 40), 0.5, 0.25, vertical=True), 6, "helical_gear", "helicalgear")
    else:  # the window in it, and the little gears you can see
        m.box("trim", -0.55, -0.6, 0.72, 0.55, 0.6, 1.1, VOID, name="carrier_window")
        P.tube(m, "trim", (0, -0.7, 0.98), (0, 0.7, 0.98), 0.15, BRIGHT, 6, "cross_pin", "crosspin")
        for q in (-1, 1):
            P.tube(m, "trim", (0, q * 0.36, 0.98), (0, q * 0.6, 0.98), 0.34, BRASS if kind == "clutch" else M.brushed((190, 193, 200)), 8, "spider_gear", "spider")
    if kind == "locker":
        P.tube(m, "trim", (0.78, 0, 0.1), (1.12, 0, 0.1), 1.14, M.slats((170, 173, 180), (70, 72, 78), 0.5, 0.25, vertical=True), 12, "lock_ring", "lockring")
        m.rod("trim", (0.95, 0.9, 0.7), (1.6, 1.3, 1.3), 0.09, RED, "lock_wire")


def ringpinion(m, kind):
    s = {"helical": dict(c=(158, 161, 168), half=0.2, k=13), "wide": dict(c=(118, 124, 146), half=0.3, k=13), "race": dict(c=(214, 217, 224), half=0.24, k=10)}[kind]
    gear(m, (-0.95, 0, 0.1), 0, s["half"], 1.62, s["c"], int(1.62 * s["k"]), "ring_gear", hub=(60, 62, 68) if kind != "race" else (196, 158, 70), deep=0.10, n=16)
    for i in range(8):
        t = 2 * math.pi * (i + 0.5) / 8
        bolt(m, -0.95 - s["half"], 1.1 * math.cos(t), 0.1 + 1.1 * math.sin(t), 0, 0.13)
    P.lathe(m, "trim", (-0.45, 0, 0), [(-1.55, 0.72), (-0.85, 0.42)], 10, M.slats(M.col(s["c"]), M.col(s["c"]) * 0.5, 0.5, 0.25), "pinion")
    P.tube(m, "trim", (-0.1, 0, -2.7), (-0.1, 0, -1.5), 0.32, M.brushed(s["c"]), 8, "pinion", "pinionshaft")


def axleshafts(m, kind):
    c, r = {"forged": ((142, 145, 152), 0.36), "chromoly": ((96, 98, 108), 0.40), "drilled": ((206, 209, 216), 0.44)}[kind]
    for s in (-1, 1):
        P.tube(m, "trim", (s * 1.6, 0, 0), (s * 5.6, 0, 0), r, M.brushed(c), 8, "axle_shaft", "axleshaft")
        P.tube(m, "trim", (s * 5.6, 0, 0), (s * 5.95, 0, 0), 1.05, M.brushed(tuple(int(v * 0.9) for v in c)), 12, "axle_flange", "axleflange")
        for i in range(5):
            t = 2 * math.pi * i / 5
            P.tube(m, "trim", (s * 5.95, 0.7 * math.cos(t), 0.7 * math.sin(t)), (s * 6.35, 0.7 * math.cos(t), 0.7 * math.sin(t)), 0.13, BRIGHT, 6, "wheel_stud", "axlestud")
        if kind == "drilled":
            P.roundel(m, "trim", (s * 5.98, 0, 0), 0, s, 0.32, VOID, "drilling")


def diffcover(m, kind):
    if kind == "stamped":
        mat = coated((62, 64, 70), 0.05)
        P.lathe(m, "trim", (0, 0, 0), [(1.58, 1.98), (1.68, 1.98), (1.75, 1.55), (2.15, 1.15), (2.25, 0.6)], 12, mat, "diff_cover", start=15)
        P.roundel(m, "trim", (0, 0, 2.24), 2, 1, 0.62, mat, "diff_cover")
        bolt(m, 0.5, 0.35, 2.2, 2, 0.2, BRASS)
    else:
        mat = M.brushed((186, 189, 196))
        P.lathe(m, "trim", (0, 0, 0), [(1.58, 2.02), (1.9, 2.02), (2.1, 1.6), (2.5, 1.4)], 12, mat, "diff_cover", start=15)
        P.roundel(m, "trim", (0, 0, 2.5), 2, 1, 1.42, mat, "diff_cover")
        for i in range(5):
            y = (i - 2) * 0.52
            w = math.sqrt(max(0.1, 1.35 ** 2 - y * y))
            m.box("trim", -w, y - 0.1, 2.48, w, y + 0.1, 2.85, mat, name="diff_fin")
        for q in (-1, 1):  # what props the bearings up
            bolt(m, q * 1.5, 0, 2.2, 2, 0.32, RED)
    for i in range(10):
        t = 2 * math.pi * (i + 0.5) / 10
        bolt(m, 1.79 * math.cos(t), 1.79 * math.sin(t), 1.72 if kind == "stamped" else 1.95, 2, 0.15)


# ---------------------------------------------------------------- computers; zero is the middle of the bottom of what's bolted to the firewall

def ecu(m, w, h, d, mat, name, badge, plugs, lights=(), finned=False):
    """A box with its back to the firewall, its plugs at the bottom and its name on the front."""
    for s in (-1, 1):
        m.box("trim", s * (w + 0.35) - 0.4, 0.3, 0, s * (w + 0.35) + 0.4, h - 0.3, 0.2, mat, name="ecu_tab", share="ecutab")
        bolt(m, s * (w + 0.42), h / 2, 0.25, 2, 0.16)
    front = M.on(mat, M.letters(name, badge))
    m.box("trim", -w, 0, 0, w, h, d, {"*": mat, "south": front}, name="ecu")
    if finned:
        for i in range(6):
            x = -w + 0.35 + (2 * w - 0.7) * i / 5
            m.box("trim", x - 0.08, h - 0.02, 0.15, x + 0.08, h + 0.35, d - 0.15, mat, name="ecu_fin", share="ecufin")
    n = len(plugs)
    for i, c in enumerate(plugs):
        x = (i - (n - 1) / 2) * (2 * w / n)
        m.box("trim", x - w / n * 0.75, -0.55, 0.2, x + w / n * 0.75, 0.05, d - 0.2, M.flat(c, 0.04), name="ecu_plug")
        for k, wire in enumerate(((206, 44, 44), (240, 200, 40), (60, 160, 90))):
            q = x + (k - 1) * w / n * 0.4
            m.rod("trim", (q, -0.5, d / 2), (q * 0.7, -1.7, 0.35), 0.09, M.flat(wire, 0.03, edged=False), "ecu_wire")
    for i, c in enumerate(lights):
        m.box("glow", w - 0.35 - i * 0.4, h - 0.42, d - 0.01, w - 0.13 - i * 0.4, h - 0.2, d + 0.06, M.flat(c, 0.0, edged=False), name="ecu_light")


def ecu_piggyback(m):
    ecu(m, 1.3, 1.8, 0.7, M.flat((38, 39, 43), 0.05), "+", (120, 220, 130), [(28, 28, 31)], [(90, 230, 110)])


def ecu_standalone(m):
    ecu(m, 2.4, 2.4, 0.9, M.brushed((176, 179, 186)), "ECU", (30, 32, 38), [(28, 28, 31), (150, 152, 158)], [(90, 230, 110), (240, 170, 50)], True)


def ecu_race(m):
    ecu(m, 2.6, 2.7, 0.9, M.brushed((40, 42, 50)), "PRO", (222, 184, 96), [(196, 40, 42), (222, 184, 96), (40, 90, 200)], [(90, 230, 110), (240, 170, 50), (80, 160, 255)], True)


# ---------------------------------------------------------------- which parts there are

CASES = {"4": (4, dict(mat=IRON)), "5": (5, dict(mat=ALU)), "6": (6, dict(mat=M.brushed((150, 154, 164)), band=M.flat((178, 34, 34), 0.04))),
         "dog": (6, dict(mat=MAGNESIUM, band=M.gold)), "heavy": (8, dict(mat=coated((62, 84, 62), 0.10), heavy=True))}
SHAFT = {"forged": dict(c=(142, 145, 152)), "alloy": dict(c=(112, 118, 136), r=0.29), "billet": dict(c=(206, 209, 216), r=0.31, drilled=True)}
SYNCHRO = {"brass": (BRASS, STEEL), "carbon": (CARBON, BRIGHT), "dog": (BRIGHT, BLUED, True)}

PARTS = {"gearcase_" + k: ("one", lambda m, n=n, a=a: gearcase(m, n, **a)) for k, (n, a) in CASES.items()}
PARTS |= {"gearbearings_" + k: ("gearcase", lambda m, n, k=k: bearings(m, n, k)) for k in ("ball", "roller", "ceramic")}
PARTS |= {"gearshafts_" + k: ("gearcase", lambda m, n, a=a: shafts(m, n, **a)) for k, a in SHAFT.items()}
PARTS |= {"synchro_" + k: ("gearcase", lambda m, n, a=a: synchros(m, n, *a)) for k, a in SYNCHRO.items()}
PARTS |= {"gearcover_" + k: ("gearcase", lambda m, n, k=k: cover(m, n, k)) for k in ("stamped", "finned")}
PARTS |= {"gear_" + k: ("teeth", lambda m, t, k=k: pair(m, t, k)) for k in STYLES}
PARTS |= {"clutch_" + k: ("one", lambda m, k=k: clutch(m, k)) for k in ("organic", "kevlar", "ceramic", "twin")}
PARTS |= {"pressureplate_" + k: ("one", lambda m, k=k: pressure_plate(m, k)) for k in ("stock", "heavy", "race")}
PARTS |= {"driveline_" + k: ("drive", globals()["driveline_" + k]) for k in ("rear", "front", "all", "four")}
PARTS |= {"propshaft_" + k: ("drive", lambda m, f=None, k=k: propshaft(m, f, k)) for k in SHAFTS}
PARTS |= {"joints_" + k: ("one", lambda m, k=k: joints(m, k)) for k in ("cross", "heavy", "cv")}
PARTS |= {"transfer_" + k: ("drive", lambda m, f=None, k=k: transfer(m, f, k)) for k in TRANSFERS}
PARTS |= {"axlehousing_" + k: ("one", lambda m, k=k: axlehousing(m, k)) for k in ("iron", "aluminum", "heavy")}
PARTS |= {"carrier_" + k: ("one", lambda m, k=k: carrier(m, k)) for k in ("open", "clutch", "helical", "locker", "spool")}
PARTS |= {"ringpinion_" + k: ("one", lambda m, k=k: ringpinion(m, k)) for k in ("helical", "wide", "race")}
PARTS |= {"axleshafts_" + k: ("one", lambda m, k=k: axleshafts(m, k)) for k in ("forged", "chromoly", "drilled")}
PARTS |= {"diffcover_" + k: ("one", lambda m, k=k: diffcover(m, k)) for k in ("stamped", "girdle")}
PARTS |= {k: ("one", v) for k, v in dict(globals()).items() if k.startswith("ecu_") and callable(v)}

# How high each case's top is, how far out its sides and its back are (from its zero, or its middle), as custom_mech.ENGINES has engines.
SIZES = {"gearcase_" + k: (4.8, 2.8, 2.2 + long(n) + 1.3, 0) for k, (n, _) in CASES.items()} | {
    "driveline_" + k: (4.8, 1.6, SHOW[1] + 0.7, 0) for k in ("rear", "front", "all", "four")} | {
    "axlehousing_" + k: (2.2, 2.8, 3.1, 0) for k in ("iron", "aluminum", "heavy")}
