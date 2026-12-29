"""The rest of what custom tractors and combines are built from: hoods and noses, lamps, fenders, cabs and what's in them, weights, and what
a combine has instead. Made for each frame, right where they go, as farm_bodies.py's are."""
import math

import numpy as np

import custom_gauges as G
import custom_seats as Q
import farm_bodies as F
import farm_dims as D
import mats as M
import parts as P
from farm_bodies import BLACK, CAST, EDGED, FLAT, GLASS, HIDE, INS, IRON, ORANGE, PAINT, RED, SATIN, TREAD, YELLOW, bolt, pipe, rails, round_box, sheet

GRILLE = M.slats((58, 60, 66), (12, 12, 13), 1.0, 0.45)
UPRIGHT = M.slats((172, 175, 182), (14, 14, 16), 1.5, 0.6, vertical=True)
NET = M.mesh((26, 27, 30), (84, 87, 94), 0.75)
WARM, COLD = M.lens((255, 240, 205), rim=False), M.lens((236, 244, 255), core=(255, 255, 255))
GOLD = M.flat((222, 180, 76), 0.05)


def kk(t):
    return 0.68 if t.garden else 1.0 if t.f.r < 9 else 1.25


# ---------------------------------------------------------------- noses: what's in front of the radiator

def outline(t, crown, n=5, low=None):
    """The hood from the front, its right half from the bottom up: [(x, y above `low`, as a part of its height)]."""
    H = t.H
    return [(H, 0.0), (H, 1 - crown)] + [(H * math.cos(math.radians(a)) ** 0.8, 1 - crown + crown * math.sin(math.radians(a))) for a in np.linspace(90 / n, 90, n)]


def shell(m, t, crown, mat=PAINT, z0=None, z1=None, bone="body", low=0.0, drop=0.0, name="hood", n=5, taper=1.0, cut=None):
    """A skin over the engine from z0 to z1: `crown` is how much of its height is rounded, `low` where its sides stop."""
    z0, z1 = t.nose if z0 is None else z0, t.cowl if z1 is None else z1
    rows = []
    for i in range(4):
        k = i / 3
        z = z0 + (z1 - z0) * k
        top, w = t.top_at(z) - drop * (1 - k) ** 2, taper + (1 - taper) * min(1.0, k * 1.6)
        pts = [(max(0.0, x * w) if j < len(outline(t, crown, n)) - 1 else 0.0, t.low + (top - t.low) * max(low, y)) for j, (x, y) in enumerate(outline(t, crown, n))]
        rows.append((z, pts))
    m.loft(bone, rows, mat, name=name, cut=cut)
    return rows


def face(m, t, z, crown, mat, bone="trim", inset=0.0, name="grille", lo=0.0, n=5, wide=1.0):
    pts = outline(t, crown, n)
    h = t.yn - t.low
    left = [(-x * wide + (inset if x else 0), t.low + h * max(lo, y) - (inset if y > 0.5 else -inset * 0.3), z) for x, y in pts]
    right = [(-x, y, zz) for x, y, zz in reversed(left)]
    m.panel(bone, left + right, mat, out=(0, 0, -1), name=name)


def nose_vintage(m, t):
    """Tall, round-shouldered and slatted, with a chrome strip down the middle."""
    k, z, h = kk(t), t.nose, t.yn - t.low
    if not t.garden:
        round_box(m, "body", -t.H * 0.98, t.low - 0.6, z - 0.2, t.H * 0.98, t.low + 1.6 * k, z + 1.6 * k, 0.4, PAINT, "nose_chin")
    face(m, t, z, 0.42, PAINT, "body", name="nose")
    for q in (-1, 1):
        for i in range(9):
            y = t.low + h * (0.12 + 0.078 * i)
            x1 = t.H * (0.84 if i < 5 else 0.84 - 0.11 * (i - 4))
            m.box("trim", q * 0.9 * k, y, z - 0.22, q * x1, y + h * 0.036, z - 0.05, M.void, name="grille_slot")
    m.box("trim", -0.4 * k, t.low + h * 0.05, z - 0.5, 0.4 * k, t.yn - h * 0.05, z - 0.05, M.chrome, name="grille_strip")
    P.roundel(m, "trim", (0, t.yn - h * 0.17, z - 0.55), 2, -1, 1.15 * k, M.chrome, "badge")
    P.roundel(m, "trim", (0, t.yn - h * 0.17, z - 0.6), 2, -1, 0.8 * k, RED, "badge")
    shell(m, t, 0.42, z1=t.nose + 3.0 * k, name="nose")


def nose_square(m, t):
    """Upright bars in a square frame: the seventies."""
    k, z, h = kk(t), t.nose, t.yn - t.low
    face(m, t, z + 0.6, 0.12, UPRIGHT, inset=0.5 * k)
    H = t.H
    for q in (-1, 1):
        m.box("body", q * (H - 0.9 * k), t.low, z - 0.2, q * H, t.yn - h * 0.06, z + 3.0 * k, EDGED, name="nose_post")
    m.box("body", -H, t.yn - 1.1 * k, z - 0.4, H, t.yn, z + 3.0 * k, EDGED, name="nose_brow")
    m.box("body", -H, t.low - 0.4, z - 0.3, H, t.low + 0.8 * k, z + 3.0 * k, EDGED, name="nose_chin")
    m.box("trim", -H + 0.9 * k, t.low + h * 0.62, z + 0.2, H - 0.9 * k, t.low + h * 0.70, z + 0.55, SATIN, name="grille_bar")
    m.box("trim", -1.6 * k, t.low + h * 0.60, z - 0.1, 1.6 * k, t.low + h * 0.72, z + 0.2, M.on(BLACK, M.letters("REIKO", (236, 238, 242))), name="badge")


def nose_modern(m, t):
    """Raked back, all black mesh, between two sharp cheeks."""
    k, z, h, H = kk(t), t.nose, t.yn - t.low, t.H
    lean = 2.6 * k
    at = lambda x, u: (x, t.low + h * u, z - 0.4 + lean * u ** 1.6)
    for q in (-1, 1):
        m.surface("body", [at(q * H, 0.0), at(q * H * 0.70, 0.0), at(q * H * 0.52, 0.98), at(q * H * 0.92, 0.94)], PAINT, out=(0, 0, -1), name="nose_cheek")
        m.surface("body", [at(q * H, 0.0), (q * H, t.low, z + 3.0 * k), (q * H * 0.96, t.low + h * 0.92, z + 3.0 * k), at(q * H * 0.92, 0.94)], PAINT, out=(q, 0, 0), name="nose")
        m.surface("trim", [at(q * H * 0.70, 0.02), at(0, 0.02), at(0, 0.9), at(q * H * 0.54, 0.9)], NET, out=(0, 0, -1), name="grille")
        m.rod("trim", at(q * H * 0.71, 0.0), at(q * H * 0.53, 0.94), 0.22 * k, M.chrome, "grille_edge")
    m.surface("body", [at(-H * 0.92, 0.94), at(H * 0.92, 0.94), (H * 0.94, t.yn, z + 3.0 * k), (-H * 0.94, t.yn, z + 3.0 * k)], PAINT, out=(0, 1, -0.2), name="nose")
    m.box("body", -H, t.low - 0.8, z - 0.9, H, t.low + 0.5, z + 3.0 * k, EDGED, name="nose_chin")
    m.box("trim", -1.0 * k, t.low + h * 0.76, z + lean * 0.5, 1.0 * k, t.low + h * 0.86, z + lean * 0.72, M.chrome, rot=(12, 0, 0), name="badge")


def nose_open(m, t):
    """No nose. The radiator looks where it's going, behind a guard of welded bar."""
    k, z, h, H = kk(t), t.nose + 1.4, t.yn - t.low, t.H
    pipe(m, "body", [(-H * 0.94, t.low - 0.4, z), (-H * 0.94, t.yn - 0.8, z), (H * 0.94, t.yn - 0.8, z), (H * 0.94, t.low - 0.4, z), (-H * 0.94, t.low - 0.4, z)], 0.42 * k, EDGED, "nose_guard")
    for x in np.linspace(-H * 0.7, H * 0.7, 5):
        m.rod("body", (x, t.low - 0.4, z), (x, t.yn - 0.8, z), 0.24 * k, EDGED, "nose_guard", square=False)
    m.box("trim", -H * 0.8, t.low, z + 0.8, H * 0.8, t.yn - 1.6, z + 1.0, NET, name="grille")


# ---------------------------------------------------------------- hoods; a combine's is the lid over its engine

def lid(m, t, mat, vents):
    x, y0, y1, z0, z1 = t.H + 2.2, t.low + 0.4, t.yn + 0.6, t.nose, t.cowl + 2.0
    round_box(m, "body", -x, y0, z0, x, y1, z1, 2.2, mat, "engine_cover", under=False)
    for q in (-1, 1):
        m.box("trim", q * x - 0.1, y0 + 2.0, z0 + 3.0, q * x + 0.12, y1 - 3.4, z1 - 3.0, vents, name="cooling_screen")
    m.box("trim", -x + 2.4, y1 + 0.0, z0 + 3.0, x - 2.4, y1 + 0.14, z1 - 6.0, GRILLE, name="cooling_screen")


def crease(m, t, y, mat, z0=None, h=0.5):
    """A strip along both sides of the hood, `y` of the way up it."""
    z0 = t.nose + 3.4 * kk(t) if z0 is None else z0
    at = lambda z: t.low + (t.top_at(z) - t.low) * y
    for q in (-1, 1):
        m.panel("trim", [(q * (t.H + 0.07), at(z0), z0), (q * (t.H + 0.07), at(t.cowl), t.cowl - 0.3), (q * (t.H + 0.07), at(t.cowl) + h, t.cowl - 0.3), (q * (t.H + 0.07), at(z0) + h, z0)], mat, out=(q, 0, 0), name="hood_strip")


def hood_vintage(m, t):
    """One long curve from side to side, with a cap at the front end of it."""
    if t.combine:
        return lid(m, t, PAINT, NET)
    k = kk(t)
    shell(m, t, 0.42, z0=t.nose + 3.0 * k, low=0.46)
    crease(m, t, 0.5, M.chrome, h=0.34)
    z = t.nose + 5.0 * k
    P.tube(m, "trim", (0, t.top_at(z) - 0.6, z), (0, t.top_at(z) + 0.8 * k, z), 0.9 * k, M.chrome, 10, "radiator_cap")
    for q in (-1, 1):
        for i in range(2):
            z = t.nose + (t.cowl - t.nose) * (0.34 + 0.4 * i)
            m.box("trim", q * t.H - 0.12, t.low + (t.top_at(z) - t.low) * 0.52, z - 0.8, q * t.H + 0.3, t.low + (t.top_at(z) - t.low) * 0.56, z + 0.8, M.chrome, name="hood_catch", share="hcatch")


def hood_square(m, t):
    if t.combine:
        return lid(m, t, EDGED, GRILLE)
    k = kk(t)
    shell(m, t, 0.12, z0=t.nose + 3.0 * k, low=0.5, n=2)
    crease(m, t, 0.62, M.flat((240, 240, 236), 0.03, edged=False), h=1.3 * k)
    crease(m, t, 0.60, BLACK, h=0.24)
    z = t.nose + (t.cowl - t.nose) * 0.5
    for q in (-1, 1):
        m.box("trim", q * t.H - 0.05, t.low + (t.top_at(z) - t.low) * 0.62, z - 3.0 * k, q * (t.H + 0.12), t.low + (t.top_at(z) - t.low) * 0.62 + 1.3 * k, z + 3.0 * k, M.label("REIKO", (30, 32, 36), (240, 240, 236)), name="hood_name")


def hood_modern(m, t):
    """Swept back in one piece, that lifts from the front all at once."""
    if t.combine:
        lid(m, t, PAINT, NET)
        m.box("trim", -5.0, t.yn + 0.6, t.nose + 1.0, 5.0, t.yn + 1.0, t.nose + 2.4, BLACK, name="cover_edge")
        return
    k = kk(t)
    shell(m, t, 0.3, z0=t.nose + 3.0 * k, low=0.34, n=3)
    at = lambda z, y: t.low + (t.top_at(z) - t.low) * y
    z0, z1 = t.nose + 3.0 * k, t.cowl
    for q in (-1, 1):
        zz = z0 + (z1 - z0) * 0.18
        m.panel("trim", [(q * (t.H + 0.08), at(zz, 0.40), zz), (q * (t.H + 0.08), at(z1, 0.40), z1 - 0.4), (q * (t.H + 0.08), at(z1, 0.60), z1 - 0.4), (q * (t.H + 0.08), at(zz, 0.50), zz)], NET, out=(q, 0, 0), name="hood_vent")
        m.panel("trim", [(q * (t.H + 0.08), at(z0, 0.56), z0), (q * (t.H + 0.08), at(z1, 0.64), z1 - 0.3), (q * (t.H + 0.08), at(z1, 0.68), z1 - 0.3), (q * (t.H + 0.08), at(z0, 0.62), z0)], SATIN, out=(q, 0, 0), name="hood_strip")
        m.rod("body", (q * t.H * 0.36, t.top_at(z0) + 0.1, z0), (q * t.H * 0.5, t.top_at(z1) + 0.1, z1 - 0.4), (0.4 * k, 0.22), PAINT, "hood_crease")


def hood_louvered(m, t):
    """Half open down the sides, and louvers punched all along what's left."""
    if t.combine:
        return lid(m, t, EDGED, M.slats((150, 153, 160), (20, 20, 22), 1.5, 0.7))
    k = kk(t)
    shell(m, t, 0.34, z0=t.nose + 3.0 * k, low=0.56, n=4)
    for q in (-1, 1):
        for z in np.arange(t.nose + 4.4 * k, t.cowl - 1.0, 1.5 * k):
            y0, y1 = t.low + (t.top_at(z) - t.low) * 0.59, t.low + (t.top_at(z) - t.low) * 0.70
            m.box("body", q * t.H - 0.1, y0, z - 0.3 * k, q * t.H + 0.36 * k, y1, z + 0.3 * k, EDGED, rot=(0, q * 18, 0), name="louver", share="louver%d" % q)
    zs = (t.nose + 5.0 * k, t.cowl - 2.0 * k)
    for z in zs:
        m.box("trim", -t.H * 0.8, t.top_at(z) + 0.02, z - 0.5 * k, t.H * 0.8, t.top_at(z) + 0.24, z + 0.5 * k, M.leather((104, 62, 34)), name="hood_strap")


# ---------------------------------------------------------------- what closes the sides of the engine, or of a combine

def sides_panels(m, t):
    if t.combine:
        return cladding(m, t, False)
    k = kk(t)
    z0, z1 = t.nose + 3.2 * k, t.cowl
    for q in (-1, 1):
        x = q * (t.H - 0.12)
        at = lambda z: t.low + (t.top_at(z) - t.low) * 0.47
        m.panel("body", [(x, t.low - 0.6, z0), (x, t.low - 0.6, z1), (x, at(z1), z1), (x, at(z0), z0)], PAINT, out=(q, 0, 0), name="side_panel", back=M.dark_paint)
        for i in range(4):
            z = z0 + (z1 - z0) * (0.24 + 0.14 * i)
            m.box("trim", x - 0.05, t.low + 0.8 * k, z - 0.45 * k, x + q * 0.12, at(z) - 1.0 * k, z + 0.45 * k, M.void, name="side_vent")
        for z in (z0 + 1.0, z1 - 1.0):
            P.roundel(m, "trim", (x + q * 0.1, t.low + 0.6, z), 0, q, 0.45 * k, M.chrome, "panel_knob")


def sides_screen(m, t):
    if t.combine:
        return cladding(m, t, True)
    k = kk(t)
    z0, z1 = t.nose + 3.2 * k, t.cowl
    for q in (-1, 1):
        x = q * (t.H - 0.12)
        at = lambda z: t.low + (t.top_at(z) - t.low) * 0.47
        m.panel("trim", [(x, t.low - 0.4, z0), (x, t.low - 0.4, z1), (x, at(z1), z1), (x, at(z0), z0)], M.mesh((24, 25, 28), (110, 113, 120), 0.75, cut=True), out=(q, 0, 0), name="side_screen")
        for a, b in (((t.low - 0.4, z0), (t.low - 0.4, z1)), ((t.low - 0.4, z0), (at(z0), z0)), ((t.low - 0.4, z1), (at(z1), z1))):
            m.rod("body", (x, *a), (x, *b), 0.3 * k, EDGED, "side_frame")


def cladding(m, t, screens):
    """A combine's sides: doors over all those belts."""
    W, (z0, z1, y0, y1) = D.BODY_W, D.BODY
    for q in (-1, 1):
        x = q * W
        for i, (a, b) in enumerate(((z0, 7.0), (7.3, 20.0), (20.3, z1))):
            if screens and i != 1:
                m.panel("trim", [(x, y0 + 0.4, a), (x, y0 + 0.4, b), (x, y1 - 0.6, b), (x, y1 - 0.6, a)], M.mesh((24, 25, 28), (110, 113, 120), 0.75, cut=True), out=(q, 0, 0), name="side_screen")
                pipe(m, "body", [(x, y0 + 0.4, a + 0.3), (x, y0 + 0.4, b - 0.3), (x, y1 - 0.6, b - 0.3), (x, y1 - 0.6, a + 0.3), (x, y0 + 0.4, a + 0.3)], 0.34, EDGED, "side_frame")
                continue
            m.panel("body", [(x, y0 + 0.2, a), (x, y0 + 0.2, b), (x + q * 0.9, y0 + 9.0, b), (x + q * 0.9, y0 + 9.0, a)], PAINT, out=(q, -0.05, 0), name="side_door")
            m.panel("body", [(x + q * 0.9, y0 + 9.0, a), (x + q * 0.9, y0 + 9.0, b), (x, y1 - 0.2, b), (x, y1 - 0.2, a)], PAINT, out=(q, 0.05, 0), name="side_door")
            m.box("trim", x + q * 0.6, y0 + 8.0, (a + b) / 2 - 1.0, x + q * 1.2, y0 + 8.8, (a + b) / 2 + 1.0, BLACK, name="door_catch", share="dcatch")
        m.box("trim", x + q * 0.8, y0 + 12.6, 8.0, x + q * 1.05, y0 + 16.4, 19.4, M.label("REIKO", (30, 32, 36), (240, 240, 236)), name="side_name")
        m.panel("trim", [(x + q * 0.95, y0 + 9.0, z0 + 0.4), (x + q * 0.95, y0 + 9.0, z1 - 0.4), (x + q * 0.9, y0 + 10.2, z1 - 0.4), (x + q * 0.9, y0 + 10.2, z0 + 0.4)], M.flat((240, 240, 236), 0.03, edged=False), out=(q, 0, 0), name="side_strip")


# ---------------------------------------------------------------- headlights

def eyes(m, x, y, z, r, shell_mat, lens=WARM, deep=2.0):
    for q in (-1, 1):
        P.lathe(m, "trim" if shell_mat is not PAINT else "body", (q * x, y, z), [(-0.1, r + 0.15), (0.4, r + 0.15), (deep * 0.7, r * 0.8), (deep, r * 0.2)], 12, shell_mat, "lamp_shell")
        P.roundel(m, "lights", (q * x, y, z - 0.12), 2, -1, r, lens, "headlight")


def lamps_round(m, t):
    """Two pots on stalks, out where they can be knocked off."""
    k = kk(t)
    if t.combine:
        y, z = t.floor + 1.0, t.c0 - 0.6
        eyes(m, t.C - 2.0, y, z, 1.7, M.chrome)
        eyes(m, t.C - 6.0, y, z, 1.7, M.chrome)
        return
    y, z = t.low + (t.yn - t.low) * 0.66, t.nose + 4.2 * k
    eyes(m, t.H + 2.6 * k, y, z, 1.6 * k, PAINT, deep=2.4 * k)
    rails(m, "trim", (t.H - 0.4, y - 1.0 * k, z + 1.4 * k), (t.H + 2.6 * k, y - 1.2 * k, z + 1.0 * k), 0.36 * k, IRON, "lamp_stalk")


def lamps_grille(m, t):
    """Set in the nose, side by side."""
    k = kk(t)
    if t.combine:
        for q in (-1, 1):
            for i in range(2):
                m.box("trim", q * (t.C - 2.6 - i * 4.0) - 1.6, t.floor - 0.6, t.c0 - 0.5, q * (t.C - 2.6 - i * 4.0) + 1.6, t.floor + 1.8, t.c0 + 0.6, BLACK, name="lamp_box")
                m.box("lights", q * (t.C - 2.6 - i * 4.0) - 1.3, t.floor - 0.3, t.c0 - 0.62, q * (t.C - 2.6 - i * 4.0) + 1.3, t.floor + 1.5, t.c0 - 0.45, WARM, name="headlight")
        return
    y, z = t.low + (t.yn - t.low) * 0.5, t.nose
    for q in (-1, 1):
        x = q * t.H * 0.62
        m.box("trim", x - 1.7 * k, y - 1.5 * k, z - 0.75, x + 1.7 * k, y + 1.5 * k, z + 0.6, M.chrome, name="lamp_box", share="lbox")
        m.box("lights", x - 1.4 * k, y - 1.2 * k, z - 0.9, x + 1.4 * k, y + 1.2 * k, z - 0.7, WARM, name="headlight", share="lglass")


def lamps_led(m, t):
    k = kk(t)
    if t.combine:
        for q in (-1, 1):
            m.box("trim", q * 2.0, t.floor - 0.8, t.c0 - 0.5, q * (t.C - 0.4), t.floor + 0.8, t.c0 + 0.5, BLACK, name="led_bar")
            for i in range(5):
                m.box("lights", q * (3.0 + i * 1.8), t.floor - 0.5, t.c0 - 0.62, q * (4.3 + i * 1.8), t.floor + 0.5, t.c0 - 0.45, COLD, name="headlight")
        return
    h, z = t.yn - t.low, t.nose
    for q in (-1, 1):  # a slanted eye, high in each cheek, and a white line under it
        a, b = (q * t.H * 0.40, t.low + h * 0.70), (q * t.H * 0.98, t.low + h * 0.84)
        zz = lambda x: z - 0.5 + 1.6 * k * 0.7
        m.panel("trim", [(a[0], a[1] - 0.9 * k, z - 0.4), (b[0], b[1] - 1.5 * k, z + 0.6), (b[0], b[1] + 0.6 * k, z + 1.0), (a[0], a[1] + 1.0 * k, z + 0.4)], BLACK, out=(q * 0.2, 0, -1), name="lamp_box")
        for i in range(3):
            f = lambda u, v: (a[0] + (b[0] - a[0]) * u, a[1] + (b[1] - a[1]) * u + v * k, z - 0.62 + u * 1.0 + (v + 0.9) * 0.35)
            u0, u1 = 0.08 + i * 0.3, 0.32 + i * 0.3
            m.panel("lights", [f(u0, -0.6), f(u1, -0.7), f(u1, 0.5), f(u0, 0.6)], COLD, out=(0, 0, -1), name="headlight")


# ---------------------------------------------------------------- fenders over the back wheels

def arch(m, t, a0, a1, x0, x1, mat, R=None, n=9, lip=0.0, name="fender", bone="body"):
    """A sheet round the top of each back wheel, from x0 to x1 out; 0 degrees is straight up."""
    R = R or t.b.r + 1.4 * kk(t)
    pts = D.arc(t.b.r, t.z, R, a0, a1, n)
    for q in (-1, 1):
        for (ya, za), (yb, zb) in zip(pts, pts[1:]):
            m.surface(bone, [(q * x0, ya, za), (q * x1, ya, za), (q * x1, yb, zb), (q * x0, yb, zb)], mat, out=(0, (ya + yb) / 2 - t.b.r, (za + zb) / 2 - t.z), name=name)
            if lip:
                m.surface(bone, [(q * x1, ya, za), (q * x1, yb, zb), (q * x1, t.b.r + (yb - t.b.r) * (1 - lip / R), t.z + (zb - t.z) * (1 - lip / R)), (q * x1, t.b.r + (ya - t.b.r) * (1 - lip / R), t.z + (za - t.z) * (1 - lip / R))], mat, out=(q, 0, 0), name=name + "_lip")
    return pts


def inner(m, t, a0, a1, x, mat=PAINT, low=None, n=9):
    """The wall on the wheel's inner side, down to the platform."""
    R = t.b.r + 1.4 * kk(t)
    pts = D.arc(t.b.r, t.z, R, a0, a1, n)
    low = t.floor if low is None else low
    for q in (-1, 1):
        m.panel("body", [(q * x, y, z) for y, z in pts] + [(q * x, max(low, 0), pts[-1][1]), (q * x, max(low, 0), pts[0][1])], mat, out=(-q, 0, 0), name="fender_side")


def fenders_shell(m, t):
    """Round ones, like half a clam, right over the tire."""
    k = kk(t)
    x0, x1 = t.tr - t.b.w / 2 - 0.3, t.tr + t.b.w * 0.42
    arch(m, t, -72, 62, x0, x1, PAINT, lip=1.3 * k, n=10)
    inner(m, t, -72, 62, x0)
    pts = D.arc(t.b.r, t.z, t.b.r + 1.7 * k, -60, 50, 8)
    for q in (-1, 1):
        for a, b in zip(pts, pts[1:]):
            m.rod("body", (q * (x0 + x1) / 2, *a), (q * (x0 + x1) / 2, *b), (0.3, 0.9 * k), PAINT, "fender_rib")


def fenders_flat(m, t):
    """A flat top you can sit on, or put your lunch on, and a slope down in front."""
    k = kk(t)
    x0, x1 = t.tr - t.b.w / 2 - 0.3, t.tr + t.b.w * 0.40
    y = 2 * t.b.r + 1.6 * k
    z0, z1 = t.z - t.b.r * 0.62, t.z + t.b.r * 0.62
    zf, yf = t.z - t.b.r - 1.2, max(t.floor + 0.6, t.b.r * 1.02)
    for q in (-1, 1):
        m.box("body", q * x0, y - 0.3, z0, q * x1, y + 0.3, z1, EDGED, name="fender_top")
        m.surface("body", [(q * x0, y, z0), (q * x1, y, z0), (q * x1, yf, zf), (q * x0, yf, zf)], PAINT, out=(0, 0.6, -1), name="fender_front")
        m.panel("body", [(q * x0, y, z0), (q * x0, y, z1), (q * x0, t.floor, z1), (q * x0, t.floor, zf), (q * x0, yf, zf)], PAINT, out=(-q, 0, 0), name="fender_side")
        m.panel("body", [(q * x1, y, z0), (q * x1, y - 1.6 * k, z0 + 0.6), (q * x1, y - 1.6 * k, z1), (q * x1, y, z1)], PAINT, out=(q, 0, 0), name="fender_lip")
        m.box("body", q * x0, y - 2.0 * k, z1 - 0.2, q * x1, y + 0.2, z1 + 0.3, EDGED, name="fender_back")
        pipe(m, "trim", [(q * (x0 + 0.8), y, z0 + 1.0), (q * (x0 + 0.8), y + 2.2 * k, z0 + 1.6), (q * (x0 + 0.8), y + 2.2 * k, z0 + 5.0 * k), (q * (x0 + 0.8), y, z0 + 5.6 * k)], 0.26, IRON, "grab_rail")


def fenders_full(m, t):
    """Wide enough for a pair of tires each side, and thin ones over the front wheels."""
    k = kk(t)
    x0, x1 = t.tr - t.b.w / 2 - 0.3, t.tr + t.b.w / 2 + 1.4 * k
    arch(m, t, -84, 74, x0, x1, M.flat((44, 45, 49), 0.06), lip=1.0 * k, n=11, bone="trim")
    arch(m, t, -80, 70, x0 - 0.05, x0 + t.b.w * 0.5, PAINT, R=t.b.r + 1.7 * k, n=11)
    inner(m, t, -84, 74, x0)
    if not t.garden:  # and the front ones, on brackets off the hubs
        R = t.f.r + 1.0
        pts = D.arc(t.f.r, t.a, R, -40, 74, 7)
        for q in (-1, 1):
            a, b = t.tf - t.f.w / 2, t.tf + t.f.w / 2
            for (ya, za), (yb, zb) in zip(pts, pts[1:]):
                m.surface("trim", [(q * a, ya, za), (q * b, ya, za), (q * b, yb, zb), (q * a, yb, zb)], M.flat((44, 45, 49), 0.06), out=(0, (ya + yb) / 2 - t.f.r, (za + zb) / 2 - t.a), name="front_fender")
            m.rod("trim", (q * a, t.f.r + 1.0, t.a + 1.0), (q * a, pts[4][0], pts[4][1]), 0.36, IRON, "fender_bracket")


# ---------------------------------------------------------------- over the driver

def cab_posts(t):
    """Where a cab's posts are at the belt and at the top: front and back."""
    return t.c0 + 0.4, t.c1 - 0.6


def belt(t):
    """How high a cab's glass starts, at its back."""
    return max(t.floor + 6.0, 2 * t.b.r + 2.2 * kk(t)) if not t.combine else t.floor + 5.0


def roof_canopy(m, t):
    """Sheet metal on two posts and a hoop."""
    k = kk(t)
    y, C = t.roof - 1.6, t.C + 0.6
    z0, z1 = t.c0 + 2.0, t.c1 + 1.0
    m.box("body", -C, y, z0, C, y + 0.7, z1, EDGED, name="canopy", split=16)
    m.surface("body", [(-C, y + 0.35, z0), (C, y + 0.35, z0), (C - 0.6, y - 1.4, z0 - 1.6), (-C + 0.6, y - 1.4, z0 - 1.6)], PAINT, out=(0, 0.4, -1), name="canopy_lip")
    for z in np.linspace(z0 + 2.0, z1 - 2.0, 4):
        m.box("body", -C + 0.4, y + 0.68, z - 0.5, C - 0.4, y + 1.0, z + 0.5, PAINT, name="canopy_rib")
    foot = t.b.r + 3.0 * k if not t.combine else t.floor
    zb = t.z + 3.6 * k if not t.combine else t.c1 - 1.0
    for q in (-1, 1):
        x = q * (min(C - 1.0, t.tr - t.b.w / 2 - 1.2) if not t.combine else C - 1.4)
        m.rod("body", (x, foot, zb), (x, y, zb - 0.6), (0.7 * k, 0.9 * k), EDGED, "canopy_post")
        m.rod("body", (x, y - 5.0 * k, zb - 0.6), (x, y, zb - 6.0 * k), 0.4 * k, EDGED, "canopy_brace")
    m.box("body", -C + 1.0, y - 0.8, zb - 1.4, C - 1.0, y + 0.1, zb + 0.4, EDGED, name="canopy_beam")
    if t.combine:
        rails(m, "body", (C - 1.4, foot, z0 + 0.6), (C - 1.4, y, z0 + 0.6), 0.6, EDGED, "canopy_post")


def roof_umbrella(m, t):
    """Off the beach, by way of a hose clamp."""
    k = kk(t)
    y, z = t.roof + 1.0, t.hips[1] + 0.4
    x = 0.0
    m.rod("trim", (-3.6 * k, t.hips[0] - 3.4 * k, z + 4.2 * k), (x, y - 0.4, z), 0.32, M.wood((178, 146, 100)), "umbrella_pole", square=False)
    n, R = 8, t.C + 3.6
    colors = (M.cloth((206, 44, 40)), M.cloth((240, 236, 224)))
    edge = [(x + R * math.sin(2 * math.pi * i / n), y - 3.4 * k, z + R * math.cos(2 * math.pi * i / n)) for i in range(n)]
    mid = [(x + R * 0.55 * math.sin(2 * math.pi * i / n), y - 1.0 * k, z + R * 0.55 * math.cos(2 * math.pi * i / n)) for i in range(n)]
    for i in range(n):
        j = (i + 1) % n
        c = colors[i % 2]
        m.panel("trim", [(x, y, z), mid[i], mid[j]], c, out=(0, 1, 0), name="umbrella", back=c)
        m.surface("trim", [mid[i], edge[i], edge[j], mid[j]], c, out=(edge[i][0] + edge[j][0] - 2 * x, 4, edge[i][2] + edge[j][2] - 2 * z), name="umbrella", back=c)
        e = np.array(edge[i]), np.array(edge[j])
        m.surface("trim", [e[0], e[1], e[1] - (0, 1.0 * k, 0), e[0] - (0, 1.0 * k, 0)], c, out=(edge[i][0] + edge[j][0] - 2 * x, 0, edge[i][2] + edge[j][2] - 2 * z), name="umbrella_fringe")
        m.rod("trim", (x, y - 0.6, z), edge[i], 0.12, SATIN, "umbrella_rib")
    P.tube(m, "trim", (x, y - 0.1, z), (x, y + 0.9, z), 0.35, M.gold, 8, "umbrella_tip")


def roof_rollbar(m, t):
    """Two posts and a bar, that you'll be glad of once."""
    k = kk(t)
    zb = t.hips[1] + 4.6 * k if not t.combine else t.c1 - 1.6
    foot = t.b.r + 2.6 * k if not t.combine else t.floor
    x, y = min(t.C - 1.6, t.tr - t.b.w / 2 - 1.0) if not t.combine else t.C - 1.6, t.roof - 5.0 * k
    pipe(m, "body", [(-x, foot, zb), (-x, y - 2.0 * k, zb + 0.4), (-x + 2.0 * k, y, zb + 0.4), (x - 2.0 * k, y, zb + 0.4), (x, y - 2.0 * k, zb + 0.4), (x, foot, zb)], 0.75 * k, PAINT, "roll_bar")
    m.rod("body", (-x, foot + (y - foot) * 0.5, zb + 0.2), (x, foot + (y - foot) * 0.5, zb + 0.2), 0.5 * k, PAINT, "roll_bar_brace", square=False)
    for q in (-1, 1):
        m.box("trim", q * x - 1.0 * k, foot + (y - foot) * 0.55, zb - 0.9 * k, q * x + 1.0 * k, foot + (y - foot) * 0.61, zb + 1.3 * k, IRON, name="fold_joint", share="fjoint")
        m.box("trim", q * x - 0.85 * k, y - 4.0 * k, zb - 0.6 * k, q * x + 0.85 * k, y - 3.0 * k, zb + 1.3 * k, ORANGE, name="roll_bar_tape", share="tape")


def cab(m, t, top, round_top, posts):
    """A cab: posts, a back window and those behind the doors. Its windshield and doors are parts of their own."""
    k = kk(t)
    f, C, b = t.floor, t.C, belt(t)
    z0, z1 = cab_posts(t)
    y1 = t.roof - 2.6 * k
    zm = door_end(t)
    foot = {0: f, 1: b - 2.0 * k if not t.combine else f}
    for q in (-1, 1):
        m.rod(posts, (q * (C - 0.6), f, z0), (q * (C - 1.0), y1, z0 + 1.6 * k), (0.55 * k, 0.6 * k), PAINT if posts == "body" else BLACK, "cab_post")
        m.rod(posts, (q * (C - 0.6), foot[1], z1), (q * (C - 1.0), y1, z1 - 1.0 * k), (0.55 * k, 0.6 * k), PAINT if posts == "body" else BLACK, "cab_post")
        m.rod(posts, (q * (C - 0.6), foot[1], zm), (q * (C - 1.0), y1, zm), (0.5 * k, 0.5 * k), PAINT if posts == "body" else BLACK, "cab_post")
        m.panel("trim", [(q * (C - 0.7), b, zm + 0.5), (q * (C - 0.7), b, z1 - 0.4), (q * (C - 1.0), y1, z1 - 1.4 * k), (q * (C - 1.0), y1, zm + 0.5)], GLASS, out=(q, 0, 0), name="side_glass")
        m.box("body", q * (C - 1.0), foot[1] - 0.4, zm, q * (C - 0.2), b + 0.2, z1, EDGED, name="cab_wall")
    m.panel("trim", [(-C + 1.4, b, z1 + 0.1), (C - 1.4, b, z1 + 0.1), (C - 1.8, y1, z1 - 0.9 * k), (-C + 1.8, y1, z1 - 0.9 * k)], GLASS, out=(0, 0, 1), name="rear_glass")
    m.box("body", -C + 0.6, foot[1] - 0.4, z1 - 0.7, C - 0.6, b + 0.2, z1 + 0.1, EDGED, name="cab_wall")
    over = 1.0 * k
    if round_top:
        x = C + 0.8
        rows = [(z, [(x * w, y1 - 0.2), (x * w, y1 + 1.0 * k), (x * w - 1.2 * k, top - 0.4 * k), (x * 0.5 * w, top), (0, top)]) for z, w in ((z0 - over - 1.0 * k, 0.9), (z0 + 2.0, 1.0), (z1 - 2.0, 1.0), (z1 + over, 0.92))]
        m.loft("body", rows, PAINT, name="cab_roof")
        for i, q in ((0, -1), (-1, 1)):
            z, pts = rows[i]
            m.panel("body", [(-x_, y, z) for x_, y in pts] + [(x_, y, z) for x_, y in reversed(pts)], PAINT, out=(0, 0, q), name="cab_roof")
        m.box("trim", -x + 1.0, y1 - 0.4, z0 - 0.6, x - 1.0, y1 - 0.1, z1, M.cloth((176, 172, 160)), name="headliner")
    else:
        m.box("body", -C - 0.6, y1 - 0.2, z0 - over, C + 0.6, top - 0.5 * k, z1 + over, EDGED, name="cab_roof", split=16)
        m.box("body", -C + 0.8, top - 0.5 * k, z0 + 0.4, C - 0.8, top, z1 - 0.4, EDGED, name="cab_roof", split=16)
        m.box("trim", -C + 1.0, y1 - 0.4, z0 - 0.2, C - 1.0, y1 - 0.18, z1, M.cloth((70, 72, 78)), name="headliner")
    m.box("trim", -2.6 * k, top - 0.1, z1 - 7.0 * k, 2.6 * k, top + 1.0 * k, z1 - 2.6 * k, {"*": BLACK, "north": GRILLE, "south": GRILLE}, name="air_conditioner")


def door_end(t):
    """Where a cab's doors stop and the windows behind them start."""
    return t.c0 + (t.c1 - t.c0) * (0.56 if not t.combine else 0.72)


def roof_cab(m, t):
    """Four square posts and glass all round: warm, dry and dust-free."""
    cab(m, t, t.roof, False, "body")


def roof_cab_round(m, t):
    """Thin black posts and a deep, rounded roof with the lights let into it."""
    k = kk(t)
    cab(m, t, t.roof + 1.4 * k, True, "trim")
    z0, z1 = cab_posts(t)
    y = t.roof - 1.7 * k
    for q in (-1, 1):
        for i in range(2):
            x = q * (t.C * 0.42 + i * t.C * 0.32)
            m.box("trim", x - 1.1 * k, y - 0.6 * k, z0 - 2.3 * k, x + 1.1 * k, y + 0.8 * k, z0 - 1.9 * k, BLACK, name="roof_lamp", share="rlamp")
            m.box("lights", x - 0.9 * k, y - 0.4 * k, z0 - 2.42 * k, x + 0.9 * k, y + 0.6 * k, z0 - 2.28 * k, COLD, name="roof_lamp", share="rlens")


def glass_cab(m, t):
    """The front of a cab, in one piece, with its wiper."""
    k = kk(t)
    C, y1 = t.C, t.roof - 2.6 * k
    z0, _ = cab_posts(t)
    y0 = t.yc + 0.2 if not t.combine else t.floor + 0.6
    if t.combine:
        m.panel("trim", [(-C + 1.0, y0, z0 + 0.2), (C - 1.0, y0, z0 + 0.2), (C - 1.4, y1, z0 + 1.6), (-C + 1.4, y1, z0 + 1.6)], GLASS, out=(0, 0, -1), name="windshield")
    else:
        m.panel("trim", [(-C + 1.0, y0, z0 + 0.3), (C - 1.0, y0, z0 + 0.3), (C - 1.4, y1, z0 + 1.6 * k), (-C + 1.4, y1, z0 + 1.6 * k)], GLASS, out=(0, 0, -1), name="windshield")
        for q in (-1, 1):  # and a pane each side of the hood, down to the driver's feet
            m.panel("trim", [(q * (t.H + 0.2), t.floor + 0.6, z0), (q * (C - 1.0), t.floor + 0.6, z0), (q * (C - 1.0), y0, z0 + 0.3), (q * (t.H + 0.2), y0, z0 + 0.3)], GLASS, out=(0, 0, -1), name="foot_glass")
        m.box("trim", -C + 1.0, y0 - 0.3, z0 - 0.1, C - 1.0, y0 + 0.2, z0 + 0.5, BLACK, name="windshield_bar")
    m.rod("trim", (0, y1 - 0.4, z0 + 1.2 * k), (C * 0.5, y0 + (y1 - y0) * 0.45, z0 + 0.4 * k), 0.14, BLACK, "wiper_arm")
    m.rod("trim", (C * 0.24, y0 + (y1 - y0) * 0.36, z0 + 0.4 * k), (C * 0.7, y0 + (y1 - y0) * 0.6, z0 + 0.4 * k), 0.2, M.rubber, "wiper_blade")


def glass_screen(m, t):
    """A pane in a tin frame, stood on the hood: it keeps the bugs off."""
    k = kk(t)
    w = min(t.C - 1.0, t.H + 2.6)
    y0 = t.yc + 0.2 if not t.combine else t.floor + 0.4
    y1 = min(t.roof - 6.0 * k, y0 + 13.0 * k)
    z = t.c0 + 0.6
    pts = [(-w, y0), (w, y0), (w * 0.96, y1), (-w * 0.96, y1)]
    m.panel("trim", [(x, y, z + (y - y0) * 0.16) for x, y in pts], GLASS, out=(0, 0, -1), name="windshield")
    for (xa, ya), (xb, yb) in zip(pts, pts[1:] + pts[:1]):
        m.rod("body", (xa, ya, z + (ya - y0) * 0.16), (xb, yb, z + (yb - y0) * 0.16), 0.36 * k, EDGED, "screen_frame")
    if not t.combine and w > t.H:
        rails(m, "body", (w, y0, z), (w - 0.6, t.floor, z + 0.4), 0.3 * k, EDGED, "screen_leg")


# ---------------------------------------------------------------- doors: the left one; the right one's the same turned over

def door_cut(t, y0, y1):
    """The wheel's arch out of the back of a door."""
    if t.combine:
        return None
    R = t.b.r + 2.2 * kk(t)
    return lambda F: np.hypot(F.y - t.b.r, F.z - t.z) > R


def door_glass(m, t):
    """All glass, in a thin frame, hung at the back."""
    k = kk(t)
    x, f = -t.C + 0.2, t.floor
    z0, _ = cab_posts(t)
    a, b, y1 = z0 + 0.7 * k, door_end(t) - 0.3, t.roof - 3.0 * k
    cut = door_cut(t, f, y1)
    m.panel("trim", [(x, f + 0.6, a), (x, f + 0.6, b), (x + 0.4, y1, b), (x + 0.4, y1, a + 1.4 * k)], M.glass((112, 140, 152), 74, seal=0.0), out=(-1, 0, 0), cut=cut, name="door_glass")
    R = t.b.r + 2.2 * k
    edge = [(f + 0.6, a), (y1, a + 1.4 * k), (y1, b)]
    if t.combine:
        edge += [(f + 0.6, b), (f + 0.6, a)]
    else:
        yb = t.b.r + math.sqrt(max(0.0, R * R - (b - t.z) ** 2)) if abs(b - t.z) < R else f + 0.6
        zf = t.z - math.sqrt(max(0.0, R * R - (f + 0.6 - t.b.r) ** 2)) if abs(f + 0.6 - t.b.r) < R else b
        if yb > f + 1.0:
            a0, a1 = math.degrees(math.atan2(b - t.z, yb - t.b.r)), math.degrees(math.atan2(max(a + 0.6, min(b, zf)) - t.z, f + 0.6 - t.b.r))
            edge += D.arc(t.b.r, t.z, R, a0, a1, 6)
        else:
            edge += [(f + 0.6, b)]
        edge += [(f + 0.6, a)]
    for (ya, za), (yb, zb) in zip(edge, edge[1:]):
        if math.hypot(yb - ya, zb - za) > 0.2:
            m.rod("body", (x, ya, za), (x, yb, zb), 0.36 * k, EDGED, "door_frame")
    y = max(t.wheel[0] - 1.0, f + 8.0 * k)
    m.box("trim", x - 0.8, y, a + 1.6 * k, x - 0.1, y + 0.6 * k, a + 4.2 * k, BLACK, name="door_handle")
    m.box("trim", x + 0.2, y - 2.0 * k, a + 1.4 * k, x + 0.7, y - 1.4 * k, a + 6.0 * k, BLACK, name="grab_bar")


def door_half(m, t):
    """Tin up to your elbow, and weather above that."""
    k = kk(t)
    x, f = -t.C + 0.2, t.floor
    z0, _ = cab_posts(t)
    a, b = z0 + 0.7 * k, door_end(t) - 0.3
    y1 = min(t.hips[0] + 4.0 * k, t.roof - 8.0 * k)
    cut = door_cut(t, f, y1)
    m.panel("body", [(x, f + 0.4, a), (x, f + 0.4, b), (x, y1, b), (x, y1, a)], PAINT, out=(-1, 0, 0), cut=cut, name="door", back=M.dark_paint)
    m.box("body", x - 0.3, y1 - 0.4, a, x + 0.5, y1 + 0.3, b, EDGED, name="door_rail")
    m.box("trim", x - 0.6, y1 - 2.4 * k, a + 1.0 * k, x - 0.05, y1 - 1.8 * k, a + 3.4 * k, M.chrome, name="door_handle")


# ---------------------------------------------------------------- seats

def seat_pan(m, t):
    """Stamped steel, the shape of somebody who's gone now, on one leaf spring."""
    y, z = t.hips
    y -= 0.4
    n = 8
    mat = M.on(PAINT, M.dots((18, 18, 20), [(u / 6 + 0.1, v / 6 + 0.1) for u in range(6) for v in range(6)], 0.24))
    rim = [(4.6 * math.sin(2 * math.pi * i / n) * (1.0 if math.cos(2 * math.pi * i / n) > -0.3 else 0.86), 4.2 * math.cos(2 * math.pi * i / n)) for i in range(n)]
    up = [1.0 if q > 0.8 else 0.6 if q > -1 else -0.4 for _, q in rim]
    for i in range(n):
        j = (i + 1) % n
        a, b = rim[i], rim[j]
        m.panel("body", [(0, y - 0.6, z), (a[0] * 0.6, y - 0.4, z + a[1] * 0.6), (b[0] * 0.6, y - 0.4, z + b[1] * 0.6)], mat, out=(0, 1, 0), name="seat_pan")
        m.surface("body", [(a[0] * 0.6, y - 0.4, z + a[1] * 0.6), (a[0], y + up[i], z + a[1]), (b[0], y + up[j], z + b[1]), (b[0] * 0.6, y - 0.4, z + b[1] * 0.6)], mat, out=(0, 1, 0), name="seat_pan")
        if a[1] > 1.0 or b[1] > 1.0:
            m.surface("body", [(a[0], y + up[i], z + a[1]), (a[0] * 1.02, y + up[i] + 3.0 * max(0, a[1]) / 4.2, z + a[1] * 1.1), (b[0] * 1.02, y + up[j] + 3.0 * max(0, b[1]) / 4.2, z + b[1] * 1.1), (b[0], y + up[j], z + b[1])], PAINT, out=(-a[0], 0, -1), name="seat_pan")
    foot = max(t.floor, t.b.r + 4.0 * kk(t)) if not t.combine else t.floor
    pipe(m, "trim", [(0, y - 0.8, z), (0, y - 1.4, z + 3.0), (0, y - 2.4, z + 3.6), (0, min(y - 2.6, foot + 0.2), z - 3.0)], (0.9, 0.25), IRON, "seat_spring")


def cushioned(m, t, high, arms, stand):
    y, z = t.hips
    with m.placed((0, 0, 0), (0, 0, 0), (0, y, z)):
        Q.cushion(m, [(-4.4, 2.3, 3.4, 0.1, -0.9), (-3.8, 2.6, 3.8, 0.5, 0.0), (-0.8, 2.5, 3.9, 0.7, -0.2), (1.9, 2.4, 3.6, 0.6, -0.1)])
        if high:
            Q.back(m, [(-0.8, 2.4, 3.5, 0.6, 1.4), (1.2, 2.5, 3.8, 1.0, 1.0), (4.5, 2.5, 3.8, 1.1, 0.9), (7.6, 2.5, 3.7, 0.9, 1.2), (9.2, 2.2, 3.3, 0.4, 1.5), (9.8, 1.8, 2.6, 0.0, 1.8)])
            if not t.garden:
                Q.headrest(m, 10.6)
        else:
            Q.back(m, [(-0.6, 2.4, 3.6, 0.6, 1.4), (1.0, 2.6, 3.9, 0.9, 1.0), (3.6, 2.5, 3.8, 0.9, 1.0), (4.8, 2.0, 3.0, 0.3, 1.5), (5.2, 1.6, 2.4, 0.0, 1.8)])
        for q in arms:
            Q.armrest(m, q * 4.2)
    stand(m, y - 2.0, z)


def seat_spring(m, t):
    """A low back and a coil spring under it."""
    def stand(m, y, z):
        low = max(t.floor, t.b.r + 3.6 * kk(t)) if not t.combine else t.hips[0] - 4.2
        for i in range(3):
            m.ring("trim", (0, low + (y - low) * (0.2 + 0.3 * i), z), 1.4, 1.75, 0.18, 10, YELLOW, 1, "seat_coil", "coil")
        m.box("trim", -2.6, y - 0.4, z - 3.0, 2.6, y + 0.1, z + 2.4, IRON, name="seat_plate")
        m.box("trim", -2.6, low - 0.1, z - 2.2, 2.6, low + 0.3, z + 2.2, IRON, name="seat_plate")
    cushioned(m, t, False, (), stand)


def seat_air(m, t):
    """On a bag of air, with an arm each side and a stick on the right one."""
    def stand(m, y, z):
        low = max(t.floor, t.b.r + 3.6 * kk(t)) if not t.combine else t.hips[0] - 4.2
        m.box("trim", -2.8, low, z - 2.6, 2.8, y, z + 2.6, M.on(M.rubber, M.slats((46, 47, 50), (22, 22, 24), 1.0, 0.5)), name="air_bellows")
        m.box("trim", -3.4, y - 0.1, z - 3.4, 3.4, y + 0.3, z + 2.8, BLACK, name="seat_plate")
    cushioned(m, t, True, (-1, 1), stand)
    y, z = t.hips
    m.box("trim", 3.9, y + 3.6, z - 6.0, 6.3, y + 4.4, z - 2.4, BLACK, name="control_pad")
    m.rod("trim", (5.0, y + 4.2, z - 5.0), (5.0, y + 6.0, z - 5.6), 0.36, BLACK, "joystick", square=False)
    m.box("trim", 4.5, y + 5.8, z - 6.2, 5.5, y + 7.0, z - 5.0, BLACK, name="joystick")
    m.box("trim", 4.7, y + 6.6, z - 6.3, 5.3, y + 7.05, z - 5.9, ORANGE, name="joystick_button")
    m.box("trim", 4.2, y + 4.4, z - 4.2, 6.0, y + 4.5, z - 2.8, {"*": BLACK, "up": M.dots((220, 60, 50), [(0.2, 0.3), (0.5, 0.3), (0.8, 0.3), (0.2, 0.7), (0.5, 0.7), (0.8, 0.7)], 0.2)}, name="control_pad")


# ---------------------------------------------------------------- dashboards

def dash_vintage(m, t):
    """A plate with three brass-rimmed clocks, and a key that's always in it."""
    k = kk(t)
    y, z = (t.wheel[0] - 3.2, t.wheel[1] - 3.4) if t.combine else (t.yc - 2.0 * k, t.cowl + 2.2 * k)
    w = 4.4 * k
    if t.combine:
        round_box(m, "trim", -2.0, t.floor, z - 1.4, 2.0, y, z + 0.6, 0.6, CAST, "pedestal")
    m.box("trim", -w, y - 2.0 * k, z - 0.6, w, y + 2.0 * k, z, EDGED if False else CAST, rot=(-18, 0, 0), name="dash_plate")
    with m.placed((-18, 0, 0), (0, y, z - 0.3)):
        G.dial(m, "speed", (0, y + 0.2 * k, z + 0.1), 1.35 * k, G.IVORY, 0, 0, M.gold, red=2)
        G.dial(m, "temp", (-2.8 * k, y + 0.1 * k, z + 0.1), 0.9 * k, G.IVORY, 0, 0, M.gold)
        G.dial(m, "oil", (2.8 * k, y + 0.1 * k, z + 0.1), 0.9 * k, G.IVORY, 0, 0, M.gold, red=2)
        m.box("trim", 1.6 * k, y - 1.7 * k, z, 2.0 * k, y - 1.2 * k, z + 0.7, M.gold, name="key")
        P.roundel(m, "trim", (-1.8 * k, y - 1.4 * k, z + 0.06), 2, 1, 0.36 * k, RED, "choke_knob")
    m.rod("trim", (w * 0.86, y + 0.6 * k, z + 0.4), (w * 1.5, y + 1.2 * k, z + 2.4 * k), 0.16, SATIN, "throttle_lever")
    m.box("trim", w * 1.5 - 0.4, y + 0.9 * k, z + 2.2 * k, w * 1.5 + 0.4, y + 1.6 * k, z + 3.0 * k, RED, name="throttle_knob")


def dash_modern(m, t):
    """Figures, a rev counter, and a screen on a post by the right hand for what's behind you."""
    k = kk(t)
    y, z = (t.wheel[0] - 2.4, t.wheel[1] - 3.2) if t.combine else (t.yc - 1.2 * k, t.cowl + 2.2 * k)
    w = 4.0 * k
    if t.combine:
        round_box(m, "trim", -1.8, t.floor, z - 1.4, 1.8, y, z + 0.6, 0.6, BLACK, "pedestal")
    m.box("trim", -w, y - 1.8 * k, z - 1.0, w, y + 1.8 * k, z, M.soft, rot=(-20, 0, 0), name="dash_pod")
    m.box("trim", -w - 0.2, y + 1.5 * k, z - 0.8, w + 0.2, y + 2.0 * k, z + 1.0 * k, M.soft, rot=(-20, 0, 0), name="dash_hood")
    with m.placed((-20, 0, 0), (0, y, z - 0.5)):
        G.dial(m, "rpm", (-2.0 * k, y, z + 0.08), 1.3 * k, G.BLACK, 0, 0, M.black)
        G.digits(m, "speed", (1.6 * k, y + 0.6 * k, z + 0.12), 1.2 * k, (110, 255, 140))
        G.bar(m, "fuel", (1.6 * k, y - 0.5 * k, z + 0.12), 2.8 * k, 0.3, (90, 190, 255))
        G.bar(m, "temp", (1.6 * k, y - 1.1 * k, z + 0.12), 2.8 * k, 0.3, (255, 120, 80))
        m.box("trim", 0.0, y - 1.5 * k, z, 3.4 * k, y + 1.4 * k, z + 0.05, M.dark, name="dash_glass")
    if t.garden:
        return
    x, yy, zz = 7.0, t.hips[0] + 9.0, t.hips[1] - 6.6
    m.rod("trim", (x + 0.6, t.floor, zz - 1.0), (x, yy - 1.0, zz - 0.4), 0.3, BLACK, "screen_post", square=False)
    m.box("trim", x - 2.6, yy - 1.8, zz - 0.4, x + 2.6, yy + 1.8, zz + 0.2, BLACK, rot=(-8, -24, 0), name="field_screen")

    def field(FF, rgba):  # rows done and to do, and where we are
        i, j = FF.a / FF.w, FF.b / FF.h
        rgba[..., :3] = (34, 74, 40)
        rgba[(np.floor(i * 9) % 2 == 0), :3] = (44, 92, 50)
        rgba[(i < 0.44) & (np.floor(i * 9) % 2 == 0), :3] = (214, 178, 70)
        rgba[(i < 0.44) & (np.floor(i * 9) % 2 == 1), :3] = (196, 160, 58)
        rgba[(np.abs(i - 0.5) < 0.05) & (j > 0.5) & (j < 0.7), :3] = (250, 250, 250)
        rgba[(j < 0.14), :3] = (20, 24, 30)
    m.box("lights", x - 2.3, yy - 1.5, zz + 0.16, x + 2.3, yy + 1.5, zz + 0.3, {"*": BLACK, "south": field}, rot=(-8, -24, 0), pivot=(x, yy, zz - 0.1), name="field_screen")


# ---------------------------------------------------------------- mirrors and lights

def mirrors_round(m, t):
    k = kk(t)
    y, z = t.hips[0] + 11.0 * k, t.c0 + 0.6
    base = (min(t.C - 0.8, t.H), t.yc - 1.0) if not t.combine else (t.C, t.floor + 8.0)
    for q in (-1, 1):
        x = q * (t.C + 3.4 * k)
        pipe(m, "trim", [(q * base[0], base[1], z), (q * (base[0] + 1.4), base[1] + 1.0, z), (x, y - 1.8 * k, z)], 0.2, M.chrome, "mirror_arm")
        P.lathe(m, "trim", (x, y, z), [(-0.9, 0.3), (-0.5, 1.6 * k), (0.2, 1.95 * k)], 12, M.chrome, "mirror_shell")
        P.roundel(m, "trim", (x, y, z + 0.22), 2, 1, 1.8 * k, P.looking, "mirror_glass")


def mirrors_long(m, t):
    """Tall ones on hoops, wide enough to see round a load of hay."""
    k = kk(t)
    y, z = t.hips[0] + 11.0 * k, t.c0 + 1.0
    base = min(t.C - 0.4, t.H + 1.0) if not t.combine else t.C - 0.4
    for q in (-1, 1):
        x = q * (t.C + 5.4 * k)
        for dy in (-2.6, 2.6):
            m.rod("trim", (q * base, y + dy * k, z), (x, y + dy * k, z), 0.24, BLACK, "mirror_arm")
        if not t.combine:
            m.rod("trim", (q * base, y + 2.8 * k, z), (q * base, t.floor + 0.2, z), 0.3, BLACK, "mirror_post")
        m.box("trim", x - 1.6 * k, y - 3.2 * k, z - 0.5, x + 1.6 * k, y + 3.2 * k, z + 0.4, BLACK, name="mirror_shell")
        m.box("trim", x - 1.3 * k, y - 1.2 * k, z + 0.4, x + 1.3 * k, y + 2.9 * k, z + 0.5, {"*": BLACK, "south": P.looking}, name="mirror_glass")
        m.box("trim", x - 1.3 * k, y - 2.9 * k, z + 0.4, x + 1.3 * k, y - 1.5 * k, z + 0.5, {"*": BLACK, "south": P.looking}, name="mirror_glass")


def tail_at(t):
    k = kk(t)
    if t.combine:
        return D.BODY_W - 2.0, D.BODY[3] - 5.0, D.BODY[1] + 5.4
    return t.tr, 2 * t.b.r + 1.6 * k - 2.0, t.z + t.b.r * 0.62 + 0.6


def tail_lamps(m, t):
    k = kk(t)
    x, y, z = tail_at(t)
    for q in (-1, 1):
        m.box("trim", q * x - 1.9 * k, y - 0.9 * k, z - 0.5, q * x + 1.9 * k, y + 1.0 * k, z + 0.5, BLACK, name="lamp_box", share="tbox")
        m.box("lights", q * x - 0.4 * k - 1.2 * k * (q > 0), y - 0.65 * k, z + 0.5, q * x + 0.4 * k + 1.2 * k * (q < 0), y + 0.75 * k, z + 0.8, M.red, name="taillight")
        a, b = q * (x + 0.6 * k), q * (x + 1.7 * k)
        m.box("trim", a, y - 0.65 * k, z + 0.5, b, y + 0.75 * k, z + 0.8, M.amber, name="turn_signal")
        P.signal(m, q, min(a, b), y - 0.65 * k, z + 0.5, max(a, b), y + 0.75 * k, z + 0.8)


def tail_triangle(m, t):
    """Lamps on stalks, and the orange triangle that says: go round me."""
    k = kk(t)
    x, y, z = tail_at(t)
    for q in (-1, 1):
        m.rod("trim", (q * x, y - 0.4, z - 0.4), (q * x, y + 3.6 * k, z - 0.2), 0.24, IRON, "lamp_stalk")
        yy = y + 4.0 * k
        P.lathe(m, "trim", (q * x, yy, z), [(-1.0, 0.4), (-0.6, 1.2 * k), (0.4, 1.35 * k)], 10, M.chrome, "lamp_shell")
        P.roundel(m, "lights", (q * x, yy, z + 0.45), 2, 1, 1.2 * k, M.red, "taillight")
        P.roundel(m, "trim", (q * x, yy, z - 1.05), 2, -1, 0.9 * k, M.amber_plain, "turn_signal")
        P.signal(m, q, q * x - 0.9 * k, yy - 0.9 * k, z - 1.1, q * x + 0.9 * k, yy + 0.9 * k, z + 0.5)
    y0 = (t.b.r + 5.0 * k) if not t.combine else D.BODY[2] + 9.0
    zz = t.tail + 0.4 if not t.combine else D.BODY[1] + 6.2
    if not t.combine:
        m.box("trim", -0.5 * k, t.b.r + 3.0 * k, t.tail - 0.8, 0.5 * k, y0 + 1.0, t.tail + 0.2, IRON, name="triangle_post")
    for r, c in ((3.4 * k, M.flat((214, 40, 30), 0.04, edged=False)), (2.5 * k, M.flat((255, 126, 20), 0.04, edged=False))):
        zz += 0.08
        m.panel("trim", [(-r, y0 + 2.2 * k - r * 0.62, zz), (r, y0 + 2.2 * k - r * 0.62, zz), (0, y0 + 2.2 * k + r * 1.15, zz)], c, out=(0, 0, 1), name="slow_triangle")


# ---------------------------------------------------------------- on the front of the frame

def weight_spot(t):
    k = kk(t)
    y = t.eng[0] + 0.6
    return k, y - 0.6 * k, t.nose - 0.2


def weights_suitcase(m, t):
    """A row of iron cases, hung on a bar, each as much as you can carry."""
    k, y, z = weight_spot(t)
    m.box("trim", -5.6 * k, y - 0.2, z - 1.4 * k, 5.6 * k, y + 0.9 * k, z + 0.6, IRON, name="weight_bracket")
    n = 8 if not t.garden else 6
    for i in range(n):
        x = (i - (n - 1) / 2) * 1.35 * k
        m.box("body", x - 0.56 * k, y - 4.6 * k, z - 3.0 * k, x + 0.56 * k, y + 1.5 * k, z - 0.3 * k, EDGED, name="suitcase_weight", share="suit")
        m.box("trim", x - 0.62 * k, y - 0.4 * k, z - 3.1 * k, x + 0.62 * k, y + 0.5 * k, z - 2.2 * k, M.void, name="weight_grip", share="suitgrip")


def weights_block(m, t):
    """One lump of concrete, cast in a feed trough."""
    k, y, z = weight_spot(t)
    stone = M.flat((150, 148, 142), 0.16)
    m.box("trim", -4.8 * k, y - 4.0 * k, z - 4.4 * k, 4.8 * k, y + 1.6 * k, z - 0.4, stone, name="concrete_weight")
    m.box("trim", -4.2 * k, y + 1.6 * k, z - 4.0 * k, 4.2 * k, y + 2.1 * k, z - 0.8, stone, name="concrete_weight")
    m.ring("trim", (0, y + 2.1 * k, z - 2.4 * k), 0.8 * k, 1.1 * k, 0.16, 8, M.steel, 2, "weight_ring", start=0, arc=180)
    m.box("trim", -5.0 * k, y - 1.6 * k, z - 4.5 * k, 5.0 * k, y - 0.8 * k, z + 0.2, IRON, name="weight_strap")


def bumper_bull(m, t):
    """Bent tube, in case of cows."""
    k, y, z = weight_spot(t)
    w = t.H + 1.4 * k
    top = t.low + (t.yn - t.low) * 0.72
    zz = z - 2.4 * k
    pipe(m, "body", [(-w, y - 1.0 * k, zz), (-w, top - 1.4 * k, zz), (-w + 1.6 * k, top, zz), (w - 1.6 * k, top, zz), (w, top - 1.4 * k, zz), (w, y - 1.0 * k, zz), (-w, y - 1.0 * k, zz)], 0.55 * k, PAINT, "bull_bar")
    for x in (-w * 0.34, w * 0.34):
        m.rod("body", (x, y - 1.0 * k, zz), (x, top, zz), 0.45 * k, PAINT, "bull_bar", square=False)
    rails(m, "body", (3.0 * k, y - 0.4, zz), (3.0 * k, y - 0.2, z + 1.2), 0.6 * k, EDGED, "bull_bar_arm")


# ---------------------------------------------------------------- on the roof

def beacon(m, t):
    """One orange beacon, on a stalk if there's no roof to stand it on. (Its lamp's on `move`: it's there when it's lit.)"""
    k = kk(t)
    x, y, z = t.C - 2.4 * k, t.roof - 0.3, t.c1 - 3.0 * k
    if t.combine:
        y += 0.0
    P.tube(m, "trim", (x, y, z), (x, y + 1.0 * k, z), 1.3 * k, BLACK, 12, "beacon_base")
    amber = M.glass((255, 150, 24), 190, seal=0)
    P.tube(m, "trim", (x, y + 1.0 * k, z), (x, y + 3.4 * k, z), 1.1 * k, amber, 12, "beacon")
    P.tube(m, "trim", (x, y + 3.4 * k, z), (x, y + 3.8 * k, z), 0.8 * k, amber, 12, "beacon")
    P.tube(m, "move", (x, y + 1.2 * k, z), (x, y + 3.7 * k, z), 1.25 * k, M.glow_amber, 12, "beacon_glow")


def worklights(m, t):
    """Six lamps along the front of the roof, and two behind."""
    k = kk(t)
    y, z = t.roof + 0.2, t.c0 + 1.2 * k
    m.box("trim", -t.C + 1.0, y - 0.2, z - 0.4, t.C - 1.0, y + 0.3, z + 0.4, BLACK, name="lamp_rail")
    n = 6
    for i in range(n):
        x = (i - (n - 1) / 2) * (2 * t.C - 4.0) / (n - 1)
        m.box("trim", x - 1.0 * k, y + 0.4, z - 0.9 * k, x + 1.0 * k, y + 2.2 * k, z + 0.5, BLACK, name="work_lamp", share="wlamp")
        m.box("trim", x - 0.8 * k, y + 0.6, z - 1.0 * k, x + 0.8 * k, y + 2.0 * k, z - 0.85 * k, COLD, name="work_lens", share="wlens")
        m.box("move", x - 0.86 * k, y + 0.55, z - 1.06 * k, x + 0.86 * k, y + 2.05 * k, z - 0.88 * k, M.glow_white, name="work_glow", share="wglow")
    for q in (-1, 1):
        x, zz = q * (t.C - 3.0), t.c1 - 0.4
        m.box("trim", x - 1.0 * k, y - 0.4, zz - 0.5, x + 1.0 * k, y + 1.6 * k, zz + 0.8 * k, BLACK, name="work_lamp", share="wlampb")
        m.box("trim", x - 0.8 * k, y - 0.1, zz + 0.76 * k, x + 0.8 * k, y + 1.4 * k, zz + 0.9 * k, COLD, name="work_lens", share="wlensb")
        m.box("move", x - 0.86 * k, y - 0.16, zz + 0.8 * k, x + 0.86 * k, y + 1.46 * k, zz + 0.98 * k, M.glow_white, name="work_glow", share="wglowb")


def guidance(m, t):
    """A yellow dome that knows where it is to the inch, out in front of the roof."""
    k = kk(t)
    y, z = t.roof + 0.6, t.c0 + 1.0
    m.box("trim", -1.0 * k, y - 0.8, z - 1.6 * k, 1.0 * k, y, z + 1.4 * k, BLACK, name="globe_bracket")
    P.tube(m, "trim", (0, y, z), (0, y + 0.8 * k, z), 2.3 * k, YELLOW, 14, "globe")
    P.tube(m, "trim", (0, y + 0.8 * k, z), (0, y + 1.6 * k, z), 2.0 * k, YELLOW, 14, "globe")
    P.tube(m, "trim", (0, y + 1.6 * k, z), (0, y + 2.1 * k, z), 1.2 * k, YELLOW, 14, "globe")
    m.box("trim", -0.9 * k, y + 0.2, z - 2.4 * k, 0.9 * k, y + 0.6 * k, z - 2.2 * k, M.flat((50, 200, 90), 0.02), name="globe_light")


# ---------------------------------------------------------------- a combine's insides, and what's on top of it

def thresher_drum(m, t):
    """A drum of rasp bars spinning in a cage, and shakers behind it."""
    W = D.BODY_W - 1.6
    P.tube(m, "trim", (-W, 22.0, -1.0), (W, 22.0, -1.0), 3.8, IRON, 12, "threshing_drum")
    for i in range(8):
        u = 2 * math.pi * i / 8
        y, z = 22.0 + 4.0 * math.cos(u), -1.0 + 4.0 * math.sin(u)
        m.box("trim", -W, y - 0.4, z - 0.4, W, y + 0.4, z + 0.4, M.on(M.steel, M.slats((150, 153, 160), (92, 95, 102), 1.0, 0.5, vertical=True)), rot=(math.degrees(u), 0, 0), name="rasp_bar", split=16)
    for q in (-1, 1):
        for i in range(3):
            y = 27.0 - i * 0.4
            m.box("trim", q * (2.0 + 3.4 * i) - 1.4, y, 5.0, q * (2.0 + 3.4 * i) + 1.4, y + 1.0, 33.0, SATIN, rot=(8, 0, 0), name="straw_walker", split=16)
        P.tube(m, "trim", (q * W, 22.0, -1.0), (q * (W + 1.4), 22.0, -1.0), 2.8, RED, 12, "drum_pulley", "dpul")


def thresher_rotor(m, t):
    """One long screw down the middle does all of it, gently."""
    P.tube(m, "trim", (0, 24.0, -4.0), (0, 24.0, 32.0), 4.6, M.on(IRON, M.slats((96, 99, 106), (52, 54, 58), 2.0, 0.8, vertical=True)), 12, "rotor")
    for i in range(12):
        with m.placed((0, 0, i * 48.0), (0, 24.0, 0)):
            m.box("trim", -1.6, 28.4, -3.0 + i * 2.9, 1.6, 29.6, -1.2 + i * 2.9, SATIN, rot=(0, 30, 0), name="rotor_tooth", share="rtooth")
    m.box("trim", -7.0, 16.6, -4.0, 7.0, 18.4, 32.0, NET, name="rotor_cage", split=16)
    for q in (-1, 1):
        P.tube(m, "trim", (q * (D.BODY_W - 1.0), 24.0, 14.0), (q * (D.BODY_W + 0.2), 24.0, 14.0), 3.0, YELLOW, 12, "rotor_pulley", "rpul")


def tank_walls(m, t, y1, flare):
    W, (z0, z1, y0, _) = D.BODY_W, D.TANK
    a = (W - 1.0, z0, z1, y0 + 0.2)
    b = (W - 1.0 + flare, z0 - flare * 0.5, z1 + flare * 0.3, y1)
    for q in (-1, 1):
        m.surface("body", [(q * a[0], a[3], a[1]), (q * a[0], a[3], a[2]), (q * b[0], b[3], b[2]), (q * b[0], b[3], b[1])], PAINT, out=(q, 0, 0), name="grain_tank", back=M.flat((168, 172, 178), 0.06))
    for z, zz, s in ((a[1], b[1], -1), (a[2], b[2], 1)):
        m.surface("body", [(-a[0], a[3], z), (a[0], a[3], z), (b[0], b[3], zz), (-b[0], b[3], zz)], PAINT, out=(0, 0, s), name="grain_tank", back=M.flat((168, 172, 178), 0.06))
    rim = [(-b[0], b[1]), (b[0], b[1]), (b[0], b[2]), (-b[0], b[2])]
    for (xa, za), (xb, zb) in zip(rim, rim[1:] + rim[:1]):
        m.rod("body", (xa, b[3], za), (xb, b[3], zb), 0.4, EDGED, "tank_rim")
    m.rod("trim", (0, a[3] + 0.6, (a[1] + a[2]) / 2 + 3.0), (0, y1 - 1.0, (a[1] + a[2]) / 2), 0.7, SATIN, "filling_auger", square=False)


def bin_standard(m, t):
    tank_walls(m, t, D.TANK[3], 0.0)


def bin_tall(m, t):
    """Boards on top that lean out: half as much again before you have to stop."""
    tank_walls(m, t, D.TANK[3] - 1.0, 0.0)
    W, (z0, z1, y0, y) = D.BODY_W, D.TANK
    y -= 1.0
    f, h = 2.6, 5.0
    a, b = (W - 1.0, z0, z1), (W - 1.0 + f, z0 - f * 0.3, z1 + f * 0.3)
    for q in (-1, 1):
        m.surface("trim", [(q * a[0], y, a[1]), (q * a[0], y, a[2]), (q * b[0], y + h, b[2]), (q * b[0], y + h, b[1])], BLACK, out=(q, 0, 0), name="tank_board", back=BLACK)
    for z, zz, s in ((a[1], b[1], -1), (a[2], b[2], 1)):
        m.surface("trim", [(-a[0], y, z), (a[0], y, z), (b[0], y + h, zz), (-b[0], y + h, zz)], BLACK, out=(0, 0, s), name="tank_board", back=BLACK)


AUGER = (-D.BODY_W + 2.0, 41.0, D.TANK[1] + 2.0)  # what the unloading auger turns about: it lies back along the machine till it's wanted


def spout(m, t, L):
    x, y, z = AUGER
    P.tube(m, "trim", (x, y - 6.0, z), (x, y - 1.0, z), 1.9, CAST, 12, "auger_foot")
    P.tube(m, "move_paint", (x, y - 1.4, z), (x, y + 2.0, z), 2.1, EDGED, 12, "auger_elbow")
    m.rod("move_paint", (x, y + 1.4, z), (x, y + 4.0, z + L), 1.5, PAINT, "auger_tube", square=False)
    for i in (0.25, 0.6, 0.94):
        m.box("move", x - 1.75, y + 1.4 + 2.6 * i - 1.75, z + L * i - 0.3, x + 1.75, y + 1.4 + 2.6 * i + 1.75, z + L * i + 0.3, IRON, name="auger_band", share="aband")
    m.box("move", x - 1.5, y + 1.4, z + L - 0.6, x + 1.5, y + 4.6, z + L + 2.0, M.rubber, name="auger_spout")
    m.box("move", x - 1.0, y + 5.4, z + L - 1.6, x + 1.0, y + 6.4, z + L - 0.4, COLD, name="auger_lamp")


def auger_short(m, t):
    spout(m, t, 28.0)


def auger_long(m, t):
    spout(m, t, 40.0)


def straw_chute(m, t):
    """Lets the straw fall in a row, for the baler."""
    W, z = D.BODY_W - 2.0, D.BODY[1] + 4.8
    y0 = D.BODY[2] + 7.0
    m.surface("trim", [(-W, y0 + 1.0, z), (W, y0 + 1.0, z), (W * 0.62, y0 - 7.0, z + 5.0), (-W * 0.62, y0 - 7.0, z + 5.0)], BLACK, out=(0, 0.4, 1), name="straw_chute", back=BLACK)
    for q in (-1, 1):
        m.surface("trim", [(q * W, y0 + 1.0, z), (q * W * 0.62, y0 - 7.0, z + 5.0), (q * W * 0.62, y0 - 6.0, z + 1.0), (q * W, y0 + 1.0, z - 3.0)], BLACK, out=(q, 0, 0), name="straw_chute", back=BLACK)
    gold = M.flat((214, 184, 100), 0.2, edged=False)
    for i in range(7):
        x = (i - 3) * 1.9
        m.rod("trim", (x, y0 + 0.4, z - 0.6), (x * 0.7 + (i % 3 - 1) * 0.6, y0 - 7.6, z + 4.2), 0.24, gold, "straw")


def straw_chopper(m, t):
    """Knives on a drum, and vanes that fan the chaff out behind."""
    W, z = D.BODY_W - 1.4, D.BODY[1] + 3.6
    y0 = D.BODY[2] + 5.6
    m.box("body", -W, y0 - 5.0, z - 3.0, W, y0 + 1.4, z + 4.0, EDGED, name="chopper", split=16)
    m.panel("trim", [(-W, y0 - 4.6, z + 4.0), (W, y0 - 4.6, z + 4.0), (W + 2.0, y0 - 6.4, z + 9.0), (-W - 2.0, y0 - 6.4, z + 9.0)], SATIN, out=(0, 1, 0.4), name="spreader_plate")
    for i in range(8):
        x = (i - 3.5) * 2.7
        m.box("trim", x - 0.14, y0 - 7.4, z + 4.4, x + 0.14, y0 - 5.0, z + 8.6, SATIN, rot=(18, -x * 1.8, 0), name="spreader_vane")
    for q in (-1, 1):
        P.tube(m, "trim", (q * W, y0 - 1.8, z + 0.4), (q * (W + 1.0), y0 - 1.8, z + 0.4), 2.2, YELLOW, 12, "chopper_pulley", "chpul")
