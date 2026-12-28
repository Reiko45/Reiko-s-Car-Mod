"""Custom cars' extras: mirrors, spoilers, and what goes on the roof."""
import math

import numpy as np

import mats as M
import parts as P
from custom_front import CARBON, HOLE, SATIN
from kit import noise

# ---------------------------------------------------------------- mirrors: the left one; zero is where it meets the door


def mirror_door(m):
    """Body-coloured, with a signal in it."""
    P.mirror(m, 0, 0, 0, side=-1)


def glass_face(m, x0, y0, x1, y1, z):
    m.box("trim", x0, y0, z, x1, y1, z + 0.12, {"*": M.black, "south": P.looking}, name="mirror_glass")


def mirror_chrome(m):
    """A round one on a stalk."""
    m.rod("trim", (0.2, -0.2, 0), (-1.8, 1.4, -0.2), 0.2, M.chrome, "mirror_arm")
    m.box("trim", -0.3, -0.6, -0.6, 0.3, 0.1, 0.6, M.chrome, name="mirror_foot")
    P.lathe(m, "trim", (-2.4, 1.7, 0), [(-0.9, 0.5), (-0.3, 1.15), (0.3, 1.25)], 10, M.chrome, "mirror")
    P.roundel(m, "trim", (-2.4, 1.7, -0.9), 2, -1, 0.52, M.chrome, "mirror")
    P.roundel(m, "trim", (-2.4, 1.7, 0.34), 2, 1, 1.15, P.looking, "mirror_glass")


def mirror_race(m):
    """A sliver of a mirror on a blade."""
    m.panel("trim", [(0.2, 0, -0.5), (0.2, 0, 0.5), (-2.6, 1.6, 0.3), (-2.6, 1.6, -0.3)], CARBON, out=(0, 1, 0), name="mirror_arm")
    m.panel("trim", [(0.2, -0.12, -0.5), (0.2, -0.12, 0.5), (-2.6, 1.48, 0.3), (-2.6, 1.48, -0.3)], CARBON, out=(0, -1, 0), name="mirror_arm")
    m.box("body", -4.4, 1.2, -0.6, -1.9, 2.3, 0.4, M.paint_edged, rot=(0, 9, 0), name="mirror")
    m.box("trim", -4.2, 1.35, 0.4, -2.1, 2.15, 0.52, {"*": M.black, "south": P.looking}, rot=(0, 9, 0), pivot=(-3.15, 1.75, -0.1), name="mirror_glass")


def mirror_truck(m):
    """Tall ones on a frame, to see round a load."""
    for y in (-1.6, 4.6):
        m.rod("trim", (0.3, y * 0.7 + 0.2, 0), (-3.4, y, -0.2), 0.22, M.black, "mirror_arm")
    m.rod("trim", (-3.4, -2.0, -0.2), (-3.4, 5.0, -0.2), 0.22, M.black, "mirror_arm")
    m.box("trim", -4.5, -0.6, -0.9, -2.3, 3.8, 0.1, M.black, name="mirror")
    glass_face(m, -4.3, 1.0, -2.5, 3.6, 0.1)
    glass_face(m, -4.3, -0.4, -2.5, 0.8, 0.1)
    m.box("lights", -4.7, 1.4, -0.7, -4.45, 2.4, -0.2, M.amber_plain, name="mirror_signal")
    P.signal(m, -1, -4.7, 1.4, -0.7, -4.45, 2.4, -0.2)


def mirror_camera(m):
    """No glass at all: a camera on a fin."""
    m.box("trim", -2.0, 0.1, -0.35, 0.2, 0.55, 0.35, CARBON, rot=(0, 0, -8), name="mirror_arm")
    m.box("trim", -3.0, 0.1, -0.9, -1.7, 0.95, 0.6, SATIN, name="camera")
    m.box("lights", -2.75, 0.3, 0.55, -1.95, 0.75, 0.72, M.lens((70, 120, 190), core=(20, 24, 40), rim=False), name="camera_lens")
    m.box("lights", -3.1, 0.35, -0.8, -2.95, 0.6, 0.3, M.amber_plain, name="mirror_signal")
    P.signal(m, -1, -3.1, 0.35, -0.8, -2.95, 0.6, 0.3)


# ---------------------------------------------------------------- spoilers: zero is the back edge of the trunk (or roof), on top

def spoiler_lip(m, s):
    w = s.W * 0.78
    m.box("body", -w, -0.2, -2.2, w, 0.5, -0.1, M.paint_edged, rot=(-12, 0, 0), name="lip_spoiler", split=15)


def spoiler_ducktail(m, s):
    """Swept up out of the lid."""
    w = s.W * 0.82
    a, b = 4.6, 1.9
    m.panel("body", [(-w, -0.1, -a), (w, -0.1, -a), (w, b, 0.7), (-w, b, 0.7)], M.paint, out=(0, 1, -0.3), name="ducktail")
    m.panel("body", [(-w, -0.6, -0.1), (w, -0.6, -0.1), (w, b, 0.7), (-w, b, 0.7)], M.paint, out=(0, 0, 1), name="ducktail")
    for q in (-1, 1):
        m.panel("body", [(q * w, -0.6, -0.1), (q * w, -0.1, -a), (q * w, b, 0.7)], M.paint, out=(q, 0, 0), name="ducktail")
    m.box("trim", -w, b - 0.15, 0.5, w, b + 0.15, 1.0, M.black, name="ducktail_edge", split=15)


def spoiler_wing(m, s):
    """On two uprights, with end plates."""
    w = s.W * 0.92
    for q in (-1, 1):
        m.box("trim", q * w * 0.55 - 0.3, -0.3, -4.0, q * w * 0.55 + 0.3, 4.2, -1.6, M.black, rot=(-10, 0, 0), name="wing_strut")
        a, c = sorted((q * w, q * (w + 0.4)))
        m.box("trim", a, 2.8, -5.0, c, 5.4, 0.4, SATIN, name="wing_end")
    m.box("body", -w, 4.0, -4.6, w, 4.6, -0.2, M.paint_edged, rot=(-9, 0, 0), name="wing", split=15)


def spoiler_gt(m, s):
    """The full racing item: swan-neck stays, two planes and a gurney."""
    w = s.W * 1.02
    for q in (-1, 1):
        x = q * w * 0.45
        m.rod("trim", (x, -0.2, -5.0), (x, 6.8, -2.6), (0.75, 0.2), M.brushed((186, 189, 196)), "wing_strut")
        m.rod("trim", (x, 6.7, -3.0), (x, 6.5, 0.4), (0.5, 0.2), M.brushed((186, 189, 196)), "wing_strut")
        a, c = sorted((q * w, q * (w + 0.35)))
        m.box("body", a, 3.8, -4.2, c, 7.6, 2.6, M.paint_edged, name="wing_end")
    m.box("trim", -w, 5.7, -3.2, w, 6.15, 1.2, CARBON, rot=(-8, 0, 0), name="wing", split=15)
    m.box("trim", -w, 6.6, 0.6, w, 6.9, 2.4, CARBON, rot=(-26, 0, 0), name="wing_flap", split=15)
    m.box("trim", -w, 7.0, 2.1, w, 7.7, 2.3, M.black, name="gurney", split=15)


def spoiler_whale(m, s):
    """A broad tray with a rubber rim and a grille in it."""
    w = s.W * 0.80
    m.box("body", -w, 0.2, -6.0, w, 1.0, 1.8, M.paint_edged, rot=(-7, 0, 0), name="whale_tail", split=15)
    m.box("trim", -w * 0.6, 1.0, -4.8, w * 0.6, 1.3, -1.6, {"*": M.black, "up": M.slats((52, 54, 60), (12, 12, 14), 0.75, 0.3)}, rot=(-7, 0, 0), pivot=(0, 0.6, -2.1), name="whale_grille")
    m.box("trim", -w - 0.5, 1.0, 1.3, w + 0.5, 2.2, 2.6, M.rubber, name="whale_rim", split=15)
    for q in (-1, 1):
        a, c = sorted((q * (w - 0.3), q * (w + 0.5)))
        m.box("trim", a, 0.8, -4.4, c, 1.8, 2.4, M.rubber, rot=(-4, 0, 0), name="whale_rim")


def spoiler_box(m, s):
    """Somebody's plywood: two blocks, a plank and a prayer."""
    w = s.W * 0.86
    for q in (-1, 1):
        m.box("trim", q * w * 0.6 - 0.8, -0.2, -3.0, q * w * 0.6 + 0.8, 2.6, -0.8, M.wood((150, 112, 70)), rot=(0, 6 * q, 0), name="block")
        m.box("trim", q * w * 0.6 - 0.2, 3.0, -2.1, q * w * 0.6 + 0.2, 3.25, -1.7, M.steel, name="screw", share="screw")
    m.box("body", -w, 2.5, -3.8, w, 3.0, 0.0, M.on(M.paint, lambda F, c: grainy(F, c)), rot=(-7, 0, 2), name="plank", split=15)


def grainy(F, rgba):
    rgba[..., :3] *= (0.86 + 0.18 * noise(np.stack([F.P[..., 0] * 0.3, F.P[..., 1], F.P[..., 2] * 3], -1), 1.0, 61))[..., None]


# ---------------------------------------------------------------- on the roof: zero is the middle of it

def feet(m, s, zs=(-3.6, 3.6), h=1.0):
    for z in zs:
        m.rod("trim", (-s.xr + 1.0, h, z), (s.xr - 1.0, h, z), (0.25, 0.4), M.black, "roof_bar")
        for q in (-1, 1):
            m.box("trim", q * (s.xr - 1.2) - 0.4, -1.4, z - 0.6, q * (s.xr - 1.2) + 0.4, h, z + 0.6, M.black, name="roof_foot")


def roofext_rack(m, s):
    """A basket, loaded: cases, a rolled tent and a rope."""
    feet(m, s)
    w = s.xr - 1.4
    for y in (1.3, 2.7):
        for q in (-1, 1):
            m.rod("trim", (q * w, y, -5.0), (q * w, y, 5.0), 0.2, M.black, "roof_rack")
            m.rod("trim", (-w, y, q * 5.0), (w, y, q * 5.0), 0.2, M.black, "roof_rack")
    for i in range(5):
        z = -4.0 + i * 2.0
        m.rod("trim", (-w, 1.3, z), (w, 1.3, z), 0.16, M.black, "roof_rack")
    m.box("trim", -w + 0.8, 1.5, -4.2, -w + 6.4, 4.0, -0.4, {"*": M.leather((132, 84, 46)), "up": M.on(M.leather((132, 84, 46)), M.dots((210, 170, 70), [(0.2, 0.5), (0.8, 0.5)], 0.3))}, name="suitcase")
    m.box("trim", -w + 1.4, 1.5, 0.2, -w + 6.0, 3.3, 3.8, M.leather((62, 84, 110)), name="suitcase")
    P.tube(m, "trim", (w - 2.2, 2.6, -4.2), (w - 2.2, 2.6, 3.6), 1.2, M.on(M.cloth((86, 112, 70)), M.slats((104, 74, 46), (86, 112, 70), 2.5, 0.4)), 8, "tent", "tent")
    m.box("trim", -0.6, 1.5, -2.2, w - 4.0, 3.6, 1.6, M.on(M.wood((160, 120, 76)), M.slats((120, 86, 50), (168, 128, 82), 1.0, 0.25)), name="crate")


def roofext_lightbar(m, s):
    """A row of spots across the front."""
    w = s.xr - 0.8
    z = -4.2
    m.rod("trim", (-w, 1.3, z), (w, 1.3, z), 0.4, M.black, "light_bar", square=False)
    for q in (-1, 1):
        m.rod("trim", (q * w, 1.3, z), (q * (w - 0.2), -1.0, z + 1.2), 0.3, M.black, "light_bar")
    n = 5 if s.W > 12 else 4
    for i in range(n):
        x = -w + 1.6 + (2 * w - 3.2) * i / (n - 1)
        P.tube(m, "trim", (x, 2.1, z - 0.7), (x, 2.1, z + 0.7), 1.25, M.black, 10, "spot_light", "spot")
        P.roundel(m, "lights", (x, 2.1, z - 0.78), 2, -1, 1.05, M.lens((255, 246, 214), core=(255, 255, 255)), "spot_light")


def roofext_spare(m, s):
    """A spare tire, strapped down."""
    m.box("trim", -3.4, 0.0, -3.4, 3.4, 0.5, 3.4, M.tread_plate((110, 113, 119)), name="tire_carrier")
    m.ring("trim", (0, 1.8, 0), 3.0, 4.8, 1.3, 14, {"*": M.rubber, "up": M.slats((34, 34, 36), (16, 16, 18), 0.75, 0.4, vertical=True)}, 1, "spare_tire", "spare")
    m.ring("trim", (0, 1.8, 0), 0.9, 3.05, 0.5, 10, M.flat((150, 153, 160), 0.05), 1, "spare_rim", "sparerim")
    for t in (0, 90):
        m.box("trim", -5.2, 3.1, -0.35, 5.2, 3.3, 0.35, M.flat((206, 120, 36), 0.05), rot=(0, 45 + t, 0), pivot=(0, 3.2, 0), name="strap")


def roofext_box(m, s):
    """A smooth luggage pod."""
    feet(m, s, h=0.6)
    w = s.xr - 3.6
    sec = lambda z, a, y0, y1: (z, [(a - 0.8, y0), (a, y0 + 0.9), (a - 0.3, y1 - 0.7), (a - 1.6, y1), (0, y1 + 0.2)])
    m.loft("body", [sec(-5.6, w - 1.6, 1.0, 2.2), sec(-3.6, w, 0.9, 3.8), sec(3.4, w, 0.9, 4.0), sec(5.4, w - 0.8, 1.0, 3.2)], M.paint, name="roof_box", tol=0.5, out=(0, 1, 0))
    for z, a, y1, d in ((-5.6, w - 1.6, 2.2, -1), (5.4, w - 0.8, 3.2, 1)):
        m.panel("body", [(-a, 1.0, z), (a, 1.0, z), (a - 1.0, y1 + 0.1, z), (-a + 1.0, y1 + 0.1, z)], M.paint, out=(0, 0, d), name="roof_box")
    m.box("trim", -w - 0.1, 1.9, -3.6, w + 0.1, 2.15, 3.4, M.black, name="roof_box_seam", split=15)


def roofext_surf(m, s):
    """Two surfboards."""
    feet(m, s, (-3.0, 3.0))
    for x, c, c2 in ((-s.xr * 0.4, (238, 232, 212), (206, 60, 50)), (s.xr * 0.4, (70, 160, 186), (240, 240, 236))):
        def board(F, rgba, x=x, c=c, c2=c2):
            rgba[..., :3] = c
            rgba[np.abs(F.x - x) < 0.3, :3] = c2
            rgba[np.abs(np.abs(F.x - x) - 1.3) < 0.16, :3] = c2
        cut = lambda F, x=x: np.abs(F.x - x) < 2.5 * np.sqrt(np.clip(1 - (np.abs(F.z + 0.6) / 8.4) ** 2.4, 0, 1))
        for y, d in ((1.4, -1), (1.9, 1)):
            m.panel("trim", [(x - 2.5, y, -9.0), (x + 2.5, y, -9.0), (x + 2.5, y, 7.8), (x - 2.5, y, 7.8)], board, out=(0, d, 0), cut=cut, name="surfboard")
        m.box("trim", x - 0.12, 1.9, 5.0, x + 0.12, 3.4, 6.8, M.black, rot=(-20, 0, 0), name="surf_fin")
    for z in (-3.0, 3.0):
        m.box("trim", -s.xr + 1.6, 2.0, z - 0.3, s.xr - 1.6, 2.15, z + 0.3, M.flat((40, 90, 200), 0.05), name="strap", split=15)


def roofext_horns(m, s):
    """A fan of brass trumpets, and a beacon."""
    for i, L in enumerate((4.6, 3.8, 3.0)):
        x = (i - 1) * 2.4
        P.lathe(m, "trim", (x, 1.4, -1.0), [(-L, 1.15), (-L + 1.0, 0.55), (0, 0.32)], 10, M.brushed((222, 180, 84), 0.05), "horn")
        P.roundel(m, "trim", (x, 1.4, -1.0 - L + 0.4), 2, -1, 0.8, M.void, "horn")
        m.box("trim", x - 0.3, -0.4, -1.6, x + 0.3, 1.2, -1.0, M.black, name="horn_foot")
    m.rod("trim", (-2.8, 1.4, -0.9), (2.8, 1.4, -0.9), 0.3, M.gold, "horn_pipe")
    P.tube(m, "trim", (0, 0, 3.0), (0, 0.8, 3.0), 1.4, M.black, 10, "beacon_base", "bbase")
    P.tube(m, "lights", (0, 0.8, 3.0), (0, 2.8, 3.0), 1.15, M.lens((255, 150, 30), ribs=0.5), 8, "beacon", "blens")


def roofext_steer(m, s):
    """A steer's horns, wired to the roof."""
    bone = M.flat((230, 222, 200), 0.06)
    m.box("trim", -2.2, 0.0, -4.6, 2.2, 1.6, -3.0, M.leather((116, 74, 44)), name="horn_mount")
    for q in (-1, 1):
        pts = [((q * 1.8, 0.9, -3.8), 0.85), ((q * 4.6, 1.2, -4.0), 0.72), ((q * 7.4, 2.4, -4.4), 0.55), ((q * 9.0, 4.6, -4.8), 0.34), ((q * 9.2, 6.6, -5.4), 0.16)]
        for (a, r0), (b, r1) in zip(pts, pts[1:]):
            m.rod("trim", a, b, (r0 + r1) / 2, bone, "steer_horn", square=False)


def bars(m, s, zs=(-4.2, 4.2), h=1.3):
    """Aero crossbars on clamped feet."""
    w = s.xr - 0.5
    for z in zs:
        m.rod("trim", (-w, h, z), (w, h, z), (0.28, 0.62), M.brushed((196, 199, 206)), "crossbar")
        for q in (-1, 1):
            m.box("trim", q * (s.xr - 1.1) - 0.5, -1.5, z - 0.8, q * (s.xr - 1.1) + 0.5, h - 0.2, z + 0.8, M.black, name="bar_foot")
            a, c = sorted((q * w, q * (w + 0.3)))
            m.box("trim", a, h - 0.35, z - 0.7, c, h + 0.35, z + 0.7, M.black, name="bar_cap")


def strap(m, pts, c=(206, 120, 36)):
    for a, b in zip(pts, pts[1:]):
        m.rod("trim", a, b, (0.1, 0.36), M.flat(c, 0.05), "strap")


def roofext_bars(m, s):
    """Two bare crossbars, ready for anything."""
    bars(m, s)


def roofext_ski(m, s):
    """Three pairs of skis and their poles, in clamps."""
    bars(m, s)
    colors = ((206, 44, 40), (246, 200, 40), (40, 110, 190)) if s.W > 12 else ((206, 44, 40), (40, 110, 190))
    n = len(colors)
    for i, c in enumerate(colors):
        x = (i - (n - 1) / 2) * 4.4
        top = M.on(M.flat(c, 0.04), M.slats((240, 240, 236), c, 3.0, 0.35, vertical=True))
        for q in (-0.62, 0.62):
            m.box("trim", x + q - 0.5, 1.75, -8.0, x + q + 0.5, 2.05, 7.4, {"*": M.black, "up": top}, name="ski", split=16)
            m.box("trim", x + q - 0.5, 1.95, -9.6, x + q + 0.5, 2.2, -7.9, {"*": M.black, "up": M.flat(c, 0.04)}, rot=(24, 0, 0), name="ski_tip")
            m.box("trim", x + q - 0.35, 2.05, -0.9, x + q + 0.35, 2.7, 1.3, M.black, name="binding", share="binding")
        m.rod("trim", (x + 1.7, 1.9, -6.0), (x + 1.7, 1.9, 5.4), 0.14, M.alu, "ski_pole")
        m.box("trim", x + 1.45, 1.65, 5.2, x + 1.95, 2.15, 6.6, M.black, name="pole_grip", share="polegrip")
    w = s.xr - 1.6
    for z in (-4.2, 4.2):
        m.box("trim", -w, 2.72, z - 0.45, w, 3.1, z + 0.45, M.black, name="ski_clamp", split=15)
        for q in (-1, 1):
            m.box("trim", q * w - 0.4, 1.5, z - 0.5, q * w + 0.4, 3.1, z + 0.5, M.black, name="ski_clamp")


def bicycle(m, x, c, turn=1):
    """A bicycle standing along the car, its wheels on y = 1.9."""
    r, y, tube = 3.1, 5.0, M.flat(c, 0.04)
    f, b = -4.7 * turn, 4.5 * turn
    for z in (f, b):
        m.ring("trim", (x, y, z), r - 0.34, r, 0.2, 14, M.rubber, 0, "bike_tire", "biketire")
        P.tube(m, "trim", (x - 0.35, y, z), (x + 0.35, y, z), 0.35, M.steel, 6, "bike_hub", "bikehub")
        for a in (0, 60, 120):
            t = math.radians(a)
            u = np.array([0, math.cos(t), math.sin(t)]) * (r - 0.3)
            m.rod("trim", np.array([x, y, z]) - u, np.array([x, y, z]) + u, 0.05, M.steel, "spoke", ends=False)
    p = lambda yy, zz: (x, yy, zz * turn)
    crank, seat, head, neck = p(y - 0.4, 0.5), p(y + 3.8, 1.8), p(y + 3.4, -3.2), p(y + 2.4, -3.5)
    for u, v in ((crank, seat), (crank, neck), (p(y + 3.0, 1.55), head), (crank, p(y, 4.5)), (p(y + 3.0, 1.55), p(y, 4.5)), (head, neck)):
        m.rod("trim", u, v, 0.24, tube, "bike_frame")
    m.rod("trim", neck, p(y, -4.7), 0.2, M.steel, "bike_fork")
    m.rod("trim", head, p(y + 4.4, -3.0), 0.18, M.steel, "bike_stem")
    m.rod("trim", (x - 1.9, y + 4.4, -3.2 * turn), (x + 1.9, y + 4.4, -3.2 * turn), 0.18, M.black, "handlebar")
    m.box("trim", x - 0.5, y + 3.8, min(1.0 * turn, 3.0 * turn), x + 0.5, y + 4.3, max(1.0 * turn, 3.0 * turn), M.leather((44, 40, 38)), name="saddle")
    P.tube(m, "trim", (x - 0.45, y - 0.4, 0.5 * turn), (x + 0.45, y - 0.4, 0.5 * turn), 0.8, M.steel, 8, "chainring", "chainring")
    for q in (-1, 1):
        m.rod("trim", (x + q * 0.5, y - 0.4, 0.5 * turn), (x + q * 0.6, y - 0.4 + q * 1.3, 0.8 * turn), 0.14, M.steel, "pedal")


def roofext_bikes(m, s):
    """Two bicycles, stood up in trays, nose to tail."""
    bars(m, s)
    for x, c, t in ((-s.xr * 0.42, (206, 60, 44), 1), (s.xr * 0.42, (60, 170, 150), -1)):
        m.box("trim", x - 0.55, 1.55, -8.0, x + 0.55, 1.85, 8.0, M.black, name="bike_tray", split=16)
        bicycle(m, x, c, t)
        q = -1 if x < 0 else 1
        m.rod("trim", (x + q * 1.4, 1.7, 0.6 * t), (x, 4.4, 0.6 * t), 0.2, M.steel, "bike_clamp")
        for z in (-4.7 * t, 4.5 * t):
            m.box("trim", x - 0.45, 1.8, z - 0.5, x + 0.45, 2.7, z + 0.5, M.flat((206, 120, 36), 0.05), name="wheel_strap", share="wheelstrap")


def roofext_kayak(m, s):
    """A two-tone kayak, upside up, on cradles, with its paddle."""
    bars(m, s)
    top, under = M.flat((240, 130, 30), 0.05), M.flat((250, 214, 60), 0.05)
    x = -s.xr * 0.2
    prof = [(-11.2, 0.15, 4.6, 4.9), (-9.0, 1.3, 2.9, 4.5), (-5.0, 2.5, 1.9, 4.2), (0.0, 2.9, 1.7, 4.2), (5.0, 2.5, 1.9, 4.2), (9.0, 1.3, 2.9, 4.4), (11.2, 0.15, 4.4, 4.7)]
    for (z0, w0, a0, b0), (z1, w1, a1, b1) in zip(prof, prof[1:]):
        for q in (-1, 1):
            m.surface("trim", [(x, a0, z0), (x + q * w0 * 0.75, a0 + 0.5, z0), (x + q * w1 * 0.75, a1 + 0.5, z1), (x, a1, z1)], under, out=(q * 0.3, -1, 0), name="kayak")
            m.surface("trim", [(x + q * w0 * 0.75, a0 + 0.5, z0), (x + q * w0, b0 - 0.7, z0), (x + q * w1, b1 - 0.7, z1), (x + q * w1 * 0.75, a1 + 0.5, z1)], under, out=(q, -0.2, 0), name="kayak")
            m.surface("trim", [(x + q * w0, b0 - 0.7, z0), (x, b0, z0), (x, b1, z1), (x + q * w1, b1 - 0.7, z1)], top, out=(q * 0.2, 1, 0), name="kayak")
    m.ring("trim", (x, 4.15, 0.6), 1.55, 1.95, 0.3, 10, M.black, 1, "cockpit", "cockpit")
    P.roundel(m, "trim", (x, 4.25, 0.6), 1, 1, 1.6, M.void, "cockpit")
    for z in (-4.2, 4.2):
        for q in (-1, 1):
            m.rod("trim", (x + q * 1.0, 1.5, z), (x + q * 3.2, 3.0, z), (0.25, 0.6), M.rubber, "cradle")
        strap(m, [(x - 3.4, 1.6, z), (x - 2.7, 3.7, z), (x, 4.35, z), (x + 2.7, 3.7, z), (x + 3.4, 1.6, z)], (40, 90, 200))
    px = min(s.xr - 1.2, x + 5.4)
    m.rod("trim", (px, 1.9, -7.0), (px, 1.9, 7.0), 0.18, M.black, "paddle")
    for q in (-1, 1):
        m.box("trim", px - 0.75, 1.75, min(q * 6.6, q * 9.8), px + 0.75, 2.05, max(q * 6.6, q * 9.8), M.flat((206, 44, 40), 0.05), name="paddle_blade")


def roofext_safari(m, s):
    """An expedition's: a full basket with fuel cans, a spare, a chest, sand ladders and a rolled awning."""
    w, L = s.xr - 0.8, 7.0
    feet(m, s, (-5.4, 0.0, 5.4))
    for y in (1.3, 2.8):
        for q in (-1, 1):
            m.rod("trim", (q * w, y, -L), (q * w, y, L), 0.24, M.black, "roof_rack")
            m.rod("trim", (-w, y, q * L), (w, y, q * L), 0.24, M.black, "roof_rack")
    for q in (-1, 1):
        for z in (-L, -L / 2, 0, L / 2, L):
            m.rod("trim", (q * w, 1.3, z), (q * w, 2.8, z), 0.2, M.black, "roof_rack")
    m.box("trim", -w, 1.2, -L, w, 1.4, L, {"*": M.black, "up": M.slats((58, 60, 66), (22, 23, 26), 1.5, 0.4, vertical=True)}, name="rack_floor", split=15)
    can = M.flat((96, 108, 62), 0.07)
    for i, c in enumerate((can, can, M.flat((176, 40, 34), 0.06))):  # two of water and one of fuel
        x = -w + 0.9 + i * 1.9
        m.box("trim", x - 0.75, 1.4, -6.4, x + 0.75, 5.0, -3.6, {"*": c, "east": M.on(c, M.dots((60, 68, 40), [(0.5, 0.5)], 0.7)), "west": c}, name="jerry_can")
        m.box("trim", x - 0.2, 4.9, -5.8, x + 0.2, 5.5, -4.2, M.black, name="can_handle", share="canhandle")
    m.ring("trim", (w - 4.0, 2.2, -3.2), 1.9, 3.5, 0.9, 12, {"*": M.rubber, "up": M.slats((34, 34, 36), (16, 16, 18), 0.75, 0.4, vertical=True)}, 1, "spare_tire", "ssparetire")
    m.ring("trim", (w - 4.0, 2.2, -3.2), 0.6, 1.95, 0.4, 10, M.flat((226, 222, 210), 0.05), 1, "spare_rim", "ssparerim")
    m.box("trim", -w + 0.8, 1.4, 1.6, -w + 6.6, 4.2, 5.8, M.on(M.wood((132, 96, 58)), M.slats((96, 68, 40), (140, 104, 64), 1.5, 0.2)), name="chest")
    m.box("trim", -w + 3.3, 2.8, 1.4, -w + 4.1, 3.6, 1.7, M.gold, name="chest_latch")
    P.tube(m, "trim", (w - 5.0, 2.5, 2.6), (w - 1.4, 2.5, 2.6), 1.1, M.cloth((150, 116, 78)), 8, "bedroll", "bedroll")
    P.tube(m, "trim", (w - 5.0, 2.5, 5.0), (w - 1.4, 2.5, 5.0), 1.1, M.cloth((86, 104, 124)), 8, "bedroll", "bedroll2")
    # an awning in its bag along one side, and sand ladders along the other
    m.box("trim", w + 0.3, 1.2, -L + 0.4, w + 1.7, 2.7, L - 0.4, M.on(M.cloth((58, 62, 58)), M.slats((40, 42, 40), (62, 66, 62), 4.0, 0.12, vertical=True)), name="awning", split=16)
    m.box("trim", -w - 0.8, 0.4, -L + 1.0, -w - 0.3, 2.9, L - 1.0, M.on(M.flat((232, 132, 36), 0.06), M.dots((40, 36, 32), [((i + 0.5) / 8, k) for i in range(8) for k in (0.3, 0.7)], 0.4)), name="sand_ladder", split=16)
    n = 4 if s.W > 12 else 3
    for i in range(n):
        x = -w + 1.6 + (2 * w - 3.2) * i / (n - 1)
        P.tube(m, "trim", (x, 2.4, -L - 1.1), (x, 2.4, -L - 0.2), 1.05, M.black, 10, "spot_light", "sspot")
        P.roundel(m, "lights", (x, 2.4, -L - 1.18), 2, -1, 0.9, M.lens((255, 240, 190), core=(255, 255, 255)), "spot_light")


def roofext_tent(m, s):
    """A tent that folds out on the roof, with a ladder down the side."""
    bars(m, s)
    w = s.xr - 0.6
    cloth, trim = M.cloth((196, 168, 116)), M.cloth((104, 84, 56))
    m.box("trim", -w, 1.6, -6.4, w, 2.7, 6.6, M.on(M.flat((60, 62, 60), 0.06), M.slats((44, 46, 44), (64, 66, 64), 2.0, 0.15)), name="tent_base", split=15)
    ridge = 9.4
    for q in (-1, 1):
        m.panel("trim", [(q * w, 2.7, -6.2), (q * w, 2.7, 6.4), (0, ridge, 6.4), (0, ridge, -6.2)], cloth, out=(q, 0.8, 0), name="tent")
        m.panel("trim", [(q * (w + 0.9), 3.6, -6.9), (q * (w + 0.9), 3.6, 7.1), (0, ridge + 0.4, 7.1), (0, ridge + 0.4, -6.9)], trim, out=(q, 0.8, 0), name="tent_fly", cut=lambda F: F.y > ridge - 2.4)

    def door(F, rgba):
        cloth(F, rgba)
        rgba[(np.abs(F.x) < 1.9 * np.clip((ridge - 0.9 - F.y) / 4.5, 0, 1)) & (F.y > 3.0), :3] = (44, 40, 34)
    for z, d in ((-6.2, -1), (6.4, 1)):
        m.panel("trim", [(-w, 2.7, z), (w, 2.7, z), (0, ridge, z)], door if d > 0 else cloth, out=(0, 0, d), name="tent_end")
    for z in (3.0, 4.8):  # its ladder
        m.rod("trim", (w - 0.2, 2.4, z), (w + 4.4, -11.0, z), 0.2, M.alu, "tent_ladder")
    for i in range(6):
        t = (i + 0.6) / 6.4
        m.rod("trim", (w - 0.2 + 4.6 * t, 2.4 - 13.4 * t, 3.0), (w - 0.2 + 4.6 * t, 2.4 - 13.4 * t, 4.8), 0.16, M.alu, "tent_ladder")


def roofext_luggage(m, s):
    """Chrome rails and varnished slats, with a steamer trunk, a hatbox and a case strapped down."""
    w, L = s.xr - 1.8, 5.2
    wood = M.wood((156, 98, 52))
    for q in (-1, 1):
        m.rod("trim", (q * w, 1.5, -L), (q * w, 1.5, L), 0.2, M.chrome, "luggage_rail")
        m.rod("trim", (-w, 1.5, q * L), (w, 1.5, q * L), 0.2, M.chrome, "luggage_rail")
        for z in (-L, 0, L):
            m.rod("trim", (q * w, -0.8, z), (q * w, 1.5, z), 0.2, M.chrome, "luggage_rail")
            P.tube(m, "trim", (q * w, 1.3, z), (q * w, 1.9, z), 0.35, M.chrome, 6, "luggage_knob", "lugknob")
    n = 5
    for i in range(n):
        x = -w + 1.0 + (2 * w - 2.0) * i / (n - 1)
        m.box("trim", x - 0.55, 0.5, -L + 0.2, x + 0.55, 0.85, L - 0.2, wood, name="slat", share="lugslat")
    tan, brown = M.leather((150, 98, 54)), M.leather((92, 56, 34))
    m.box("trim", -w + 0.6, 0.9, -4.4, w - 0.8, 4.2, 0.2, brown, name="trunk")
    for t in (0.22, 0.78):
        x = -w + 0.6 + (2 * w - 1.4) * t
        m.box("trim", x - 0.35, 0.85, -4.5, x + 0.35, 4.32, 0.3, M.wood((176, 128, 76)), name="trunk_rib", share="trunkrib")
    for x in (-w + 0.6, w - 0.8):
        for z in (-4.4, 0.2):
            m.box("trim", x - 0.4, 3.8, z - 0.4, x + 0.4, 4.4, z + 0.4, M.gold, name="trunk_corner", share="trunkcorner")
    m.box("trim", -0.5, 2.6, 0.2, 0.5, 3.4, 0.5, M.gold, name="trunk_latch")
    m.box("trim", -w + 0.6, 0.9, 1.0, 0.4, 3.0, 4.6, tan, name="suitcase")
    P.tube(m, "trim", (w - 2.6, 0.9, 2.8), (w - 2.6, 3.1, 2.8), 2.0, M.flat((190, 60, 70), 0.05), 10, "hatbox", "hatbox")
    P.tube(m, "trim", (w - 2.6, 2.6, 2.8), (w - 2.6, 3.3, 2.8), 2.16, M.flat((236, 224, 200), 0.05), 10, "hatbox_lid", "hatboxlid")
    for x in (-w * 0.5, w * 0.5):
        m.box("trim", x - 0.25, 4.25, -4.6, x + 0.25, 4.42, 0.4, M.leather((60, 38, 26)), name="strap", share="lugstrap")


def roofext_ladder(m, s):
    """A tradesman's: an extending ladder, lengths of pipe and a warning flag."""
    bars(m, s, (-5.0, 5.0))
    alu = M.brushed((200, 203, 210))
    x = -s.xr * 0.35
    for dy, L, dx in ((0.0, 11.0, 2.1), (0.8, 9.6, 1.6)):
        for q in (-1, 1):
            m.rod("trim", (x + q * dx, 1.9 + dy, -L), (x + q * dx, 1.9 + dy, L), (0.4, 0.2), alu, "ladder")
        k = int(L * 2 / 2.4)
        for i in range(k):
            z = -L + 1.2 + i * 2.4
            m.rod("trim", (x - dx, 1.9 + dy, z), (x + dx, 1.9 + dy, z), 0.18, alu, "rung")
    for i, (r, c) in enumerate(((0.55, (206, 120, 60)), (0.55, (206, 120, 60)), (0.75, (228, 228, 224)))):
        px = s.xr * 0.25 + i * 1.4
        P.tube(m, "trim", (px, 1.6 + r, -8.6), (px, 1.6 + r, 9.6 - i), r, M.flat(c, 0.05), 8, "pipe", "lpipe%s" % i)
    m.panel("trim", [(s.xr * 0.25, 1.9, 9.6), (s.xr * 0.25 + 2.2, 1.9, 9.7), (s.xr * 0.25 + 2.0, -0.4, 9.9), (s.xr * 0.25 + 0.2, -0.4, 9.8)], M.flat((230, 60, 40), 0.06), out=(0, 0, 1), name="flag")
    for z in (-5.0, 5.0):
        strap(m, [(-s.xr + 1.0, 1.6, z), (x - 2.3, 3.0, z), (x + 2.3, 3.0, z), (s.xr * 0.25 + 2.0, 3.1, z), (s.xr - 1.0, 1.6, z)], (230, 190, 40))


def roofext_tree(m, s):
    """A spruce, netted and tied on, tip to the back."""
    feet(m, s, (-3.6, 3.6), 0.8)

    def green(F, rgba):
        M.flat((44, 92, 52), 0.16, edged=False)(F, rgba)
        n = noise(F.P, 0.9, 17)
        rgba[n > 0.62, :3] = (70, 124, 66)
        rgba[n < 0.30, :3] = (28, 62, 38)
    x = 0.0
    for i, (z, r, L) in enumerate(((-6.4, 3.3, 5.6), (-2.6, 2.9, 5.0), (0.9, 2.4, 4.6), (4.2, 1.8, 4.2), (7.2, 1.1, 3.6))):
        P.lathe(m, "trim", (x, 3.4, z), [(-0.2, r * 0.55), (0.3, r), (L, r * 0.3)], 8, green, "spruce", start=22.5 * (i % 2))
        P.roundel(m, "trim", (x, 3.4, z - 0.15), 2, -1, r * 0.9, green, "spruce")
    P.tube(m, "trim", (x, 3.4, -9.4), (x, 3.4, -6.2), 0.75, M.wood((104, 72, 46)), 8, "trunk", "sprucetrunk")
    P.roundel(m, "trim", (x, 3.4, -9.42), 2, -1, 0.72, M.flat((206, 172, 120), 0.06), "trunk")
    for z in (-3.6, 3.6):
        r = 3.1 if z < 0 else 2.2
        strap(m, [(-s.xr + 1.4, 0.8, z), (-r * 0.8, 3.4 + r * 0.7, z), (r * 0.8, 3.4 + r * 0.7, z), (s.xr - 1.4, 0.8, z)], (206, 180, 130))


def roofext_taxi(m, s):
    """A lit sign, for hire."""
    m.box("trim", -5.0, 0.0, -1.5, 5.0, 0.6, 1.5, M.black, name="sign_base")
    face = M.label("TAXI", (24, 24, 26), (255, 206, 50), bold=True)
    m.box("lights", -4.6, 0.6, -1.1, 4.6, 3.8, 1.1, {"*": M.flat((255, 206, 50), 0.02), "north": face, "south": face}, name="taxi_sign")
    for y in (0.6, 3.6):
        m.box("trim", -4.75, y, -1.2, 4.75, y + 0.3, 1.2, M.on(M.black, M.slats((240, 240, 236), (24, 24, 26), 1.0, 0.5, vertical=True)), name="sign_trim")


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.startswith("mirror_") and callable(v)}
PARTS |= {k: ("size", v) for k, v in dict(globals()).items() if k.startswith("roofext_") and callable(v)}
PARTS |= {k: ("tail", v) for k, v in dict(globals()).items() if k.startswith("spoiler_") and callable(v)}
