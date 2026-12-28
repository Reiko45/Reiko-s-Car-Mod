"""Custom cars' extras: mirrors, spoilers, and what goes on the roof."""
import math

import numpy as np

import mats as M
import parts as P
from custom_front import CARBON, HOLE, SATIN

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
    from kit import noise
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


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.startswith("mirror_") and callable(v)}
PARTS |= {k: ("size", v) for k, v in dict(globals()).items() if k.split("_")[0] in ("spoiler", "roofext") and callable(v)}
