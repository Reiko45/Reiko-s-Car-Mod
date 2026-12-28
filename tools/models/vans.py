"""Vans: box vans, the ambulance and the walk-in step vans."""
import numpy as np

import mats as M
import parts as P
from body import Body, Cabin
from cars import cowl_grille, door_card, end_seams, eye, interior, lids, looking_glass, mirrored, round_lens, sec, side_seams, tail_lamp, top_seams, underpin
from kit import Model
from pickups import frame_rails

ALU = M.brushed((176, 179, 185))


def tall_mirror(m, x, y, z, h=8.0, w=2.0, mat=M.black, arm=2.6):
    """A truck's mirrors: a tall housing on two arms, with a wide-angle glass under the main one."""
    for s in (-1, 1):
        for dy in (h * 0.14, h * 0.8):
            m.rod("trim", (s * (x - arm), y + dy, z + 0.6), (s * x, y + dy, z), 0.3, M.black, "mirror_arm")
        a, b = sorted((s * x, s * (x + w)))
        m.box("trim", a, y, z - 0.8, b, y + h, z + 0.6, mat, name="mirror")
        m.box("trim", a + 0.2, y + h * 0.34, z + 0.55, b - 0.2, y + h - 0.3, z + 0.7, {"*": M.black, "south": P.looking}, name="mirror_glass")
        m.box("trim", a + 0.2, y + 0.3, z + 0.55, b - 0.2, y + h * 0.3, z + 0.7, {"*": M.black, "south": P.looking}, name="mirror_glass")


def markers(m, xs, y, z, mat=M.amber_plain, hw=0.9, hh=0.45, d=1.0, base=True):
    for x in xs:
        if base:
            m.box("trim", x - hw - 0.2, y - hh - 0.15, z - d / 2 + 0.1, x + hw + 0.2, y + hh, z + d / 2 + 0.2, M.black, name="marker_base")
        m.box("lights", x - hw, y - hh, z - d / 2, x + hw, y + hh + 0.15, z + d / 2, mat, name="marker_lamp")


def side_markers(m, x, y, zs, mats=None):
    for z, mt in zip(zs, mats or [M.amber] * len(zs)):
        m.pair("trim", x - 0.1, y - 0.5, z - 1.0, x + 0.25, y + 0.5, z + 1.0, mt, name="side_marker")


def box_body(m, W, z0, z1, y0, y1, arches=(), bev=1.3, mats=None, cap0=True, cap1=True, step=13.0, seams=True):
    """A cargo box with rounded top corners. Returns its Body."""
    mid = (y0 + y1) / 2
    pts = [(W, y0), (W, mid), (W, y1 - bev), (W - bev * 0.35, y1 - bev * 0.35), (W - bev, y1), (0, y1 + 0.25)]
    b = Body(m, [(z0, pts), (z1, pts)], arches)
    b.skin(bands=(0, 1, 2, 3), step=step)
    n = int(np.ceil((z1 - z0) / step))
    for i in range(n):
        a, c = z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n
        for s in (-1, 1):
            m.panel("body", [(0, y1 + 0.25, a), (s * (W - bev), y1, a), (s * (W - bev), y1, c), (0, y1 + 0.25, c)], M.paint, out=(0, 1, 0), name="roof")
    if cap0:
        b.cap(z0, out=(0, 0, -1))
    if cap1:
        b.cap(z1, out=(0, 0, 1))
    return b


def box_trim(m, W, z0, z1, y0, y1, bev=1.3, mat=None, gaps=()):
    """Aluminium along the edges, but not along the bottom across the wheel arches (`gaps`)."""
    mat = mat or ALU
    for s in (-1, 1):
        m.rod("trim", (s * (W - bev * 0.3), y1 - bev * 0.3, z0), (s * (W - bev * 0.3), y1 - bev * 0.3, z1), 0.45, mat, "corner_rail")
        for z in (z0, z1):
            m.box("trim", s * (W - 0.25) - 0.45, y0, z - 0.45, s * (W - 0.25) + 0.45, y1 - bev, z + 0.45, mat, name="corner_post")
        a = z0
        for g0, g1 in list(gaps) + [(z1, z1)]:
            if g0 - a > 0.5:
                m.box("trim", s * W - 0.35, y0 - 0.4, a, s * W + 0.35, y0 + 0.7, g0, mat, name="bottom_rail", split=14)
            a = g1
    for z in (z0, z1):
        m.box("trim", -W + bev, y1 - 0.4, z - 0.4, W - bev, y1 + 0.4, z + 0.4, mat, name="header_rail", split=14)


def roll_door(m, x, y0, y1, z, mat=None):
    """A roller shutter across the back."""
    sl = M.on(M.flat((186, 189, 195), 0.03), M.slats((198, 201, 207), (128, 131, 138), 2.0, 1.6))
    m.box("trim", -x, y0, z - 0.6, x, y1, z, {"*": M.black, "south": sl}, name="roll_door", split=14)
    for s in (-1, 1):
        m.box("trim", s * (x + 0.4) - 0.5, y0 - 0.4, z - 0.5, s * (x + 0.4) + 0.5, y1 + 0.8, z + 0.35, M.black, name="door_frame")
    m.box("trim", -x - 0.4, y1 - 0.1, z - 0.5, x + 0.4, y1 + 0.9, z + 0.35, M.black, name="door_frame", split=14)
    m.box("trim", -2.2, y0 + 1.0, z - 0.1, 2.2, y0 + 1.9, z + 0.3, M.black, name="door_latch")
    m.box("trim", -0.35, y0 + 1.9, z - 0.1, 0.35, y0 + 5.2, z + 0.12, M.flat((196, 150, 40), 0.05), name="door_strap")


def double_doors(m, x, y0, y1, z, mat, window=None, decor=None, bone="trim"):
    """Two back doors with hinges, handles and maybe windows (x0, y0, x1, y1 on the right one)."""
    for s in (-1, 1):
        a, b = sorted((s * 0.15, s * x))
        cut = None
        if window:
            wx0, wy0, wx1, wy1 = window
            cut = lambda F, s=s: ~((F.x * s > wx0) & (F.x * s < wx1) & (F.y > wy0) & (F.y < wy1))
        m.panel(bone, [(a, y0, z), (b, y0, z), (b, y1, z), (a, y1, z)], mat, out=(0, 0, 1), cut=cut, name="rear_door")
        if window:
            c, d = sorted((s * wx0, s * wx1))
            m.panel("trim", [(c, wy0, z - 0.15), (d, wy0, z - 0.15), (d, wy1, z - 0.15), (c, wy1, z - 0.15)], M.glass(), out=(0, 0, 1), name="rear_window")
            for u0, v0, u1, v1 in ((c - 0.3, wy0 - 0.3, d + 0.3, wy0 + 0.15), (c - 0.3, wy1 - 0.15, d + 0.3, wy1 + 0.3), (c - 0.3, wy0, c + 0.15, wy1), (d - 0.15, wy0, d + 0.3, wy1)):
                m.box("trim", u0, v0, z - 0.1, u1, v1, z + 0.15, M.rubber, name="window_seal")
        for y in (y0 + 2.4, (y0 + y1) / 2, y1 - 2.4):
            m.box("trim", s * x - 0.9, y - 0.4, z - 0.1, s * x + 0.5, y + 0.4, z + 0.35, M.iron, name="hinge")
        m.box("trim", s * 1.3 - 0.35, (y0 + y1) / 2 - 3.0, z, s * 1.3 + 0.35, (y0 + y1) / 2 + 0.4, z + 0.5, M.chrome, name="door_bar")
    m.box("trim", -0.18, y0, z - 0.2, 0.18, y1, z + 0.12, M.void, name="door_gap")


def step_bumper(m, W, y0, y1, z0, z1, plate=True, py=None):
    m.box("trim", -W, y0, z0, W, y1, z1, {"*": M.flat((44, 45, 49), 0.07), "up": M.tread_plate((96, 98, 104))}, name="step_bumper", split=14)
    m.pair("trim", W - 3.2, (y0 + y1) / 2 - 0.45, z1 - 0.1, W - 0.6, (y0 + y1) / 2 + 0.45, z1 + 0.2, M.red, name="reflector")
    if plate:
        P.plate(m, 1, (y0 + y1) / 2 if py is None else py, z1 + 0.35, h=2.6)


def cutaway(m):
    """The cab of a box van: a short nose, a tall screen and a flat back."""
    W = 14.6
    k = dict(sill=6.6, mid=13.0, sh=1.4, edge=1.2, tuck=0.9)
    b = Body(m, [
        (-35.2, [(11.8, 7.6), (12.8, 9.0), (13.3, 13.0), (13.1, 17.4), (12.4, 18.6), (0, 19.1)]),
        (-33.6, [(13.4, 7.2), (14.2, 8.8), (14.5, 13.0), (14.3, 18.6), (13.3, 20.0), (0, 20.5)]),
        sec(-29.6, W, 21.2, **k), sec(-26.7, W, 22.0, **k), sec(-26.6, W, 22.2, **k), sec(-16, W, 22.4, **k), sec(-9.6, W, 22.4, **k)], [(6, -23, 7.3)])
    b.skin(bands=(0, 1, 2, 3))
    lids(m, b, -26.7, 99)
    b.cap(-35.2)
    c = Cabin(m, (-28.2, 21.8), (-23.0, 36.4), (-9.6, 36.4), (-9.5, 22.0), 13.7, 12.9, 22.0, 36.5, 38.0)
    w1 = [(-25.2, 23.4), (-25.2, 26.6), (-22.2, 35.0), (-12.4, 35.0), (-12.4, 23.4)]
    c.frames([w1])
    c.windows([w1])
    c.screens(rear=False)
    c.top(ends=1.4)
    c.rails([(-26.4, 22.9), (-11.4, 22.9)], M.black, 0.22, name="belt_molding")
    side_seams(m, [[(-26.0, 22), (-26.0, 16.6), (-16.0, 8.4), (-11.4, 8.4), (-11.4, 22)], [(-31.4, 20), (-31.4, 11), (-34, 10)]], faint=[[(-33, 17.0), (-10, 17.4)]])
    top_seams(m, mirrored([(12.4, -27), (12.4, -30), (10.6, -34.4)]), faint=mirrored([(6.6, -27), (5.6, -34.6)]), light=mirrored([(7.1, -27), (6.1, -34.6)]))
    # nose
    m.box("trim", -9.8, 10.2, -35.7, 9.8, 17.4, -34.6, M.black, name="grille_surround", split=10)
    for i in range(4):
        y = 11.0 + i * 1.6
        m.box("trim", -9.3, y, -35.95, 9.3, y + 0.8, -35.4, M.chrome if i in (0, 3) else M.alu, name="grille_bar", split=10)
    m.box("trim", -1.9, 12.9, -36.1, 1.9, 14.7, -35.5, M.on(M.flat((34, 66, 150), 0.02), M.label("R", (236, 238, 242), None)), name="badge")
    for s in (-1, 1):
        a, d = sorted((s * 10.0, s * 13.0))
        m.box("trim", a, 9.8, -35.6, d, 17.6, -34.4, M.black, name="headlight_bezel")
        m.box("lights", a + 0.25, 13.2, -35.85, d - 0.25, 17.2, -35.2, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
        q = (a + 0.25, 10.2, -35.82, d - 0.25, 12.8, -35.2)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("trim", s * 14.0 - 1.4, 5.0, -36.4, s * 14.0 + 1.4, 9.0, -34.8, M.plastic, rot=(0, -s * 20, 0), name="front_bumper")
        m.box("trim", s * 14.3 - 0.8, 7.2, -21.0, s * 14.3 + 0.9, 8.2, -12.0, {"*": M.black, "up": M.tread_plate((96, 98, 104))}, name="cab_step")
    b.patch("trim", -34.2, -31.8, 12.6, 14.2, M.amber, 0.18, name="side_marker")
    m.box("trim", -12.8, 5.0, -37.0, 12.8, 9.0, -35.2, M.plastic, name="front_bumper", split=13)
    m.box("trim", -12.4, 7.6, -37.15, 12.4, 8.2, -36.9, M.rubber, name="bumper_strip", split=13)
    P.plate(m, 0, 6.4, -37.25, h=2.6)
    cowl_grille(m, 12.6, 22.0, -27.4)
    markers(m, (-9, -4.5, 0, 4.5, 9), 37.9, -21.6)
    P.handle(m, 14.4, 19.0, -13.6, mat=M.black, bone="trim")
    tall_mirror(m, 17.0, 24.6, -23.4)
    underpin(m, W, [(6, -23, 6, 7.3)], x=12.75, width=4.4, style="steel", inner=9.8, metal=(196, 199, 206), cap=(74, 76, 82), flare=0.4, axle=10)
    frame_rails(m, -32, 34, y=6.2, x=6.0)
    # inside
    interior(m, (-25.4, -10.4), 13.0, (-27.2, 23.6), (-7, 21.0, -19.6), y=12.4, wheel_r=3.4, trim=M.black)
    m.box("trim", -3.2, 12.4, -25.0, 3.2, 17.0, -18.0, M.flat((56, 57, 62), 0.06), name="engine_cover")
    for s in (-1, 1):
        P.seat(m, s * 7, 16, -15, 8.2, side=s, base=3.6)
    door_card(m, 13.3, -24.8, -11.6, 13.0, 22.8)
    for s in (-1, 1):
        m.box("trim", s * 6 - 3.6, 33.6, -22.0, s * 6 + 3.6, 34.0, -18.8, M.flat((140, 139, 136), 0.04), rot=(14, 0, 0), name="sun_visor")
    return b, c


def rear_axle(m, y, z, r, R, W, x, width=4.4, dual=False, **k):
    P.well(m, x - width / 2 - 1.0, W - 0.2, y, z, R + 0.1)
    for n, s in (("wheel_rl", -1), ("wheel_rr", 1)):
        P.wheel(m, n, s * x, y, z, r, width, dual=dual, **k)
    P.suspension(m, y, z, x - width / 2 - 0.4)


def delivery_van():
    m = Model("delivery_van", "Delivery Van", [eye(-7, 16, -15), eye(7, 16, -15)])
    cutaway(m)
    W, z0, z1, y0, y1 = 15.5, -9.6, 35.0, 8.6, 41.2
    b = box_body(m, W, z0, z1, y0, y1, [(6, 22, 7.4)])
    m.box("trim", -12.8, 12.4, -10.6, 12.8, 36.2, -10.0, M.flat((70, 72, 78), 0.06), name="bulkhead", split=13)
    m.box("body", -13.6, 36.4, -12.6, 13.6, 40.6, -9.4, M.paint, rot=(0, 0, 0), name="fairing", split=14)
    box_trim(m, W, z0, z1, y0, y1, gaps=[(14.9, 29.1)])
    rear_axle(m, 6, 22, 6, 7.4, W, 12.75, style="steel", metal=(196, 199, 206), cap=(74, 76, 82))
    P.flare(m, W - 0.2, 6, 22, 7.4, 0.5, 0.45, 12, 170, M.black, bone="trim")
    # panel joints with rivets, a rub rail, a side door on the kerb side
    s = M.Shade("zy", -40, 0, 40, 60, facing=0.45)
    for z in (2.5, 13.5, 24.5):
        s.line([(z, y0), (z, y1)], (96, 96, 96), 0.5)
        s.line([(z + 0.5, y0), (z + 0.5, y1)], (142, 142, 142), 0.5)
        for y in np.arange(12, 40, 2.5):
            s.rect(z - 1.0, y, z - 0.5, y + 0.5, (98, 98, 98))
            s.rect(z + 1.25, y, z + 1.75, y + 0.5, (98, 98, 98))
    m.decor.append(s)
    m.pair("trim", W - 0.1, 13.2, z0 + 0.6, W + 0.4, 14.4, 13.8, M.rubber, name="rub_rail", split=13)
    m.pair("trim", W - 0.1, 13.6, 30.2, W + 0.4, 14.4, z1 - 0.6, M.rubber, name="rub_rail")
    m.panel("body", [(W + 0.1, 12.0, -7.6), (W + 0.1, 38.0, -7.6), (W + 0.1, 38.0, 1.6), (W + 0.1, 12.0, 1.6)], M.on(M.paint_edged), out=(1, 0, 0), name="side_door")
    m.box("trim", W, 24.0, 0.0, W + 0.5, 26.0, 1.0, M.black, name="side_door_handle")
    for y in (15.0, 35.0):
        m.box("trim", W, y - 0.6, -7.9, W + 0.35, y + 0.6, -6.9, M.iron, name="hinge")
    # signwriting: a parcel and speed lines
    logo = M.Sheet("zy", 3, 14, 34, 40)
    logo.read, logo.about = True, 19.0
    blue, orange = (30, 74, 150), (242, 140, 30)
    logo.text(19.0, 31.4, "REIKO", blue, 0.82, bold=True)
    logo.text(19.0, 24.4, "EXPRESS", orange, 0.5, bold=True)
    logo.rect(6.6, 27.0, 31.4, 27.6, orange)
    for sd in (-1, 1):
        x = sd * (W + 0.12)
        m.panel("trim", [(x, 21.5, 4.0), (x, 35.5, 4.0), (x, 35.5, 34.0), (x, 21.5, 34.0)], M.decal(logo), out=(sd, 0, 0), name="signwriting", ao=0.5)
    side_markers(m, W + 0.3, 11.6, (-6, 10, 32), (M.amber, M.amber, M.red))
    # the back
    roll_door(m, 12.2, 10.6, 37.6, z1 + 0.5)
    tail_lamp(m, 13.1, 12.4, 15.1, 20.0, z1 + 0.9, M.black, turn=(0.66, 0.96), back=(0.04, 0.3), d=0.7)
    markers(m, (-3, 0, 3), 39.8, z1 + 0.4, M.red, d=0.8)
    markers(m, (-13.4, 13.4), 39.6, z1 + 0.4, M.red, d=0.8)
    markers(m, (-12.6, 12.6), 40.0, z0 - 0.1, M.amber_plain, d=0.8)
    step_bumper(m, 14.4, 5.0, 8.0, 34.6, 38.0)
    for sd in (-1, 1):
        m.box("trim", sd * 12.6 - 2.6, 1.8, 30.4, sd * 12.6 + 2.6, 8.4, 30.9, M.rubber, name="mudflap")
    m.box("trim", 7.6, 5.4, -4.0, 14.2, 9.0, 8.0, M.flat((60, 62, 68), 0.08), name="fuel_tank")
    P.exhaust(m, -9.0, 4.6, 33.6, 0.8, 3.0)
    looking_glass(m, -24.0, 34.6)
    m.door = (15.6, 18.0, -4.6, 5.5)
    return m


def heart(sheet, a, b, k, c):
    """A pixel heart, its middle at (a, b).

    The ambulance's own emblem. A red cross is a protected one (the Geneva Conventions, and in the US 18 U.S.C. 706), in games too,
    and so are the Star of Life, the red crescent and the red crystal: don't paint those on it."""
    rows = ("01101100", "11111110", "11111110", "11111110", "01111100", "00111000", "00010000")
    for j, r in enumerate(rows):
        for i, v in enumerate(r):
            if v == "1":
                sheet.rect(a + (i - 3.5) * k, b + (3.5 - j) * k, a + (i - 2.5) * k, b + (2.5 - j) * k, c)


def ambulance():
    m = Model("ambulance", "Ambulance", [eye(-7, 16, -15), eye(7, 16, -15), eye(-6, 16, 14), eye(9, 16, 6), eye(9, 16, 18)])
    cutaway(m)
    W, z0, z1, y0, y1 = 15.5, -9.6, 35.0, 8.6, 41.2
    b = box_body(m, W, z0, z1, y0, y1, [(6, 22, 7.4)], cap1=False)
    m.box("body", -14.6, 36.4, -12.6, 14.6, 41.2, -9.4, M.paint, name="fairing", split=15)
    box_trim(m, W, z0, z1, y0, y1, mat=M.coat((226, 229, 234)), gaps=[(14.9, 29.1)])
    rear_axle(m, 6, 22, 6, 7.4, W, 12.75, style="steel", metal=(214, 217, 223), cap=(200, 40, 40))
    P.flare(m, W - 0.2, 6, 22, 7.4, 0.5, 0.45, 12, 170, M.black, bone="trim")
    red, blue, yellow = (214, 34, 36), (34, 92, 204), (246, 214, 30)
    # a band of checks, lettering, a heart
    def checks(F, rgba):
        u = np.floor((F.z + 60) / 4).astype(int) + np.floor((F.y - 14.0) / 2.5).astype(int)
        rgba[..., :3] = np.where((u % 2 == 0)[..., None], red, yellow)
        rgba[(F.y < 14.3) | (F.y > 18.7), :3] = (238, 240, 243)
    b.patch("trim", z0 + 0.6, z1 - 0.6, 14.0, 19.0, checks, 0.1, cut=b.cut, step=13, name="check_band")
    logo = M.Sheet("zy", -10, 14, 36, 42)
    logo.read, logo.about = True, 12.7
    logo.text(12.7, 36.4, "AMBULANCE", red, 0.5, bold=True)
    heart(logo, 0.4, 28.2, 1.15, blue)
    heart(logo, 25.0, 28.2, 1.15, blue)
    for sd in (-1, 1):
        x = sd * (W + 0.12)
        for a, d in ((-9.0, 12.7), (12.7, 34.4)):
            m.panel("trim", [(x, 20.0, a), (x, 39.6, a), (x, 39.6, d), (x, 20.0, d)], M.decal(logo), out=(sd, 0, 0), name="signwriting", ao=0.5)
        # a dark window each side
        m.box("trim", x - 0.15, 26.4, 7.0, x + 0.15, 32.8, 18.4, M.rubber, name="window_seal")
        m.box("trim", x - 0.2, 26.8, 7.4, x + 0.22, 32.4, 18.0, {"*": M.black, "east" if sd > 0 else "west": M.glass((44, 58, 72), 255, seal=0.4)}, name="side_window")
        m.box("trim", x - 0.2, 26.8, 12.5, x + 0.3, 32.4, 12.9, M.rubber, name="window_bar")
    # side door on the kerb side
    side_seams(m, [[(3.4, 10), (3.4, 40)], [(5.6, 10), (5.6, 40)]])
    m.pair("trim", W - 0.1, 9.6, z0 + 0.6, W + 0.4, 10.8, 13.4, M.rubber, name="rub_rail", split=13)
    # lights all round
    r, w = M.lens((232, 34, 38), ribs=1.0), M.lens((240, 244, 250), ribs=1.0)
    m.box("trim", -10.6, 37.8, -19.6, 10.6, 38.6, -14.4, M.black, name="light_bar_base", split=11)
    for x0, x1, bone, mat in ((-10.4, -5.6, "beacon_a", r), (-5.4, -1.0, "beacon_b", w), (1.0, 5.4, "beacon_a", w), (5.6, 10.4, "beacon_b", r)):
        m.box(bone, x0, 38.6, -19.4, x1, 41.0, -14.6, mat, name="beacon")
    m.box("trim", -0.9, 38.6, -19.0, 0.9, 40.8, -15.0, M.chrome, name="siren")
    m.box("trim", -10.5, 41.0, -19.2, 10.5, 41.3, -14.8, M.flat((52, 54, 60), 0.03), name="light_bar_top", split=11)
    for sd, bones in ((-1, ("beacon_a", "beacon_b")), (1, ("beacon_b", "beacon_a"))):
        for z, bone in ((-6.8, bones[0]), (31.8, bones[1])):
            m.box(bone, sd * W - 0.2, 38.2, z - 1.7, sd * W + 0.5, 39.9, z + 1.7, r, name="flasher")
        m.box(bones[0], sd * 12.4 - 2.0, 38.0, z1 - 0.1, sd * 12.4 + 2.0, 40.0, z1 + 0.7, r, name="flasher")
        m.box(bones[1], sd * 5.2 - 1.6, 10.0, -36.5, sd * 5.2 + 1.6, 11.6, -35.8, r if sd < 0 else M.lens((34, 80, 236), ribs=1.0), name="grille_flasher")
    # back doors
    def back(F, rgba):
        rgba[..., :3] = (238, 240, 243)
        low = F.y < 19.0
        k = np.mod(np.abs(F.x) + (F.y - 9.0) + 40, 6.0) < 3.0
        rgba[low & k, :3] = red
        rgba[low & ~k, :3] = yellow
        rgba[(F.y > 19.0) & (F.y < 19.5), :3] = (60, 62, 68)
    m.panel("trim", [(-W + 0.3, y0, z1 - 0.1), (W - 0.3, y0, z1 - 0.1), (W - 0.3, y1 - 0.6, z1 - 0.1), (-W + 0.3, y1 - 0.6, z1 - 0.1)], M.coat((226, 229, 234)), out=(0, 0, 1),
            cut=lambda F: (np.abs(F.x) > 12.4) | (F.y > 37.2) | (F.y < 9.4), name="rear_frame")
    sh = M.Sheet("xy", -14, 18, 14, 40, sides=1)
    heart(sh, -6.6, 23.2, 0.7, blue)
    heart(sh, 6.6, 23.2, 0.7, blue)
    double_doors(m, 12.4, 9.4, 37.2, z1 + 0.05, M.on(back, sh), window=(3.0, 27.6, 10.4, 35.4))
    tail_lamp(m, 13.2, 12.4, 15.1, 20.0, z1 + 0.7, M.black, turn=(0.66, 0.96), back=(0.04, 0.3), d=0.7)
    step_bumper(m, 14.4, 5.0, 8.0, 34.6, 38.0)
    for sd in (-1, 1):
        m.box("trim", sd * 12.6 - 2.6, 1.8, 30.4, sd * 12.6 + 2.6, 8.4, 30.9, M.rubber, name="mudflap")
    m.ring("trim", (0, 42.0, 10.0), 0, 2.6, 0.5, 10, M.flat((210, 213, 219), 0.04), 1, "roof_vent", "rv")
    # inside the back: floor, white walls, a stretcher, a bench, cabinets, lamps
    white, grey = M.flat((226, 229, 232), 0.03), M.flat((196, 200, 206), 0.04)
    X = W - 0.8
    m.box("trim", -X, 11.6, z0 + 0.4, X, 12.4, z1 - 0.6, {"*": M.iron, "up": M.flat((92, 98, 106), 0.12)}, name="box_floor", split=14)
    for sd in (-1, 1):
        m.panel("trim", [(sd * X, 12.4, z0 + 0.6), (sd * X, 40.0, z0 + 0.6), (sd * X, 40.0, z1 - 0.6), (sd * X, 12.4, z1 - 0.6)], white, out=(-sd, 0, 0), name="inner_wall")
    m.panel("trim", [(-X, 40.2, z0 + 0.6), (X, 40.2, z0 + 0.6), (X, 40.2, z1 - 0.6), (-X, 40.2, z1 - 0.6)], white, out=(0, -1, 0), name="inner_roof")
    m.box("trim", -X, 12.4, z0 + 0.2, X, 40.2, z0 + 0.8, {"*": white, "north": M.flat((70, 72, 78), 0.06)}, name="bulkhead", split=15)
    m.box("lights", -1.4, 39.7, -4.0, 1.4, 40.1, 30.0, M.glow_white, name="ceiling_lamp", split=17)
    m.box("trim", -13.0, 12.4, 2.6, -3.0, 13.4, 29.6, M.alu, name="stretcher_frame", split=14)
    m.box("trim", -12.4, 14.0, 3.0, -3.4, 15.8, 29.0, M.cloth((214, 218, 224), (204, 209, 216), 0.5), name="stretcher", split=14)
    m.box("trim", -11.0, 15.8, 23.4, -4.8, 17.4, 28.4, M.cloth((240, 242, 246), (230, 233, 238), 0.5), name="pillow")
    for z in (8.0, 16.0):
        m.box("trim", -12.6, 15.7, z, -3.2, 16.0, z + 1.2, M.flat((230, 120, 30), 0.04), name="strap")
    P.bench(m, 5.6, 13.4, 16, 6, depth=6.5, high=11, base=3.6, seats=1, mat=M.leather((60, 92, 138)), insert=M.leather((72, 108, 158), seam=1.0))
    P.bench(m, 5.6, 13.4, 16, 18, depth=6.5, high=11, base=3.6, seats=1, mat=M.leather((60, 92, 138)), insert=M.leather((72, 108, 158), seam=1.0))
    for z in (-7.6, -1.4):
        m.box("trim", 9.8, 12.4, z, 14.4, 27.6, z + 5.8, {"*": grey, "west": M.on(white, M.dots((90, 94, 102), [(0.8, 0.5)], 0.5))}, name="cabinet")
        m.box("trim", 9.9, 29.4, z, 14.4, 38.6, z + 5.8, {"*": grey, "west": M.glass((150, 180, 196), 255, seal=0.5)}, name="cabinet_top")
    m.box("lights", -14.4, 27.0, -5.0, -13.6, 32.0, 2.0, {"*": M.plastic, "east": P.screen("map")}, name="monitor")
    m.box("trim", -14.4, 33.6, 20.0, -11.4, 38.4, 30.0, {"*": grey, "east": M.on(white, M.dots((210, 40, 40), [(0.25, 0.5), (0.75, 0.5)], 0.7))}, name="locker")
    m.rod("trim", (-13.0, 38.6, 6.0), (-13.0, 38.6, 18.0), 0.25, M.chrome, "grab_rail")
    m.box("trim", -11.2, 32.4, 5.2, -9.6, 36.4, 6.4, M.flat((214, 226, 214), 0.02), name="drip_bag")
    looking_glass(m, -24.0, 34.6)
    m.door = (14.7, 13.6, -14.0, 3.6)
    return m


def electric_van():
    m = Model("electric_van", "Electric Van", [eye(-7, 16, -17), eye(7, 16, -17)])
    W = 15.0
    k = dict(sill=6.0, mid=13.0, sh=1.4, edge=1.2, tuck=1.0)
    ar = [(6, -25, 7.3), (6, 24, 7.3)]
    b = Body(m, [
        (-37.4, [(11.4, 7.2), (12.6, 8.6), (13.2, 12.6), (12.9, 17.0), (12.0, 18.4), (0, 19.0)]),
        (-35.6, [(13.4, 6.6), (14.3, 8.4), (14.7, 13.0), (14.3, 18.4), (13.3, 19.8), (0, 20.4)]),
        sec(-31.4, W, 21.2, **k), sec(-29.4, W, 21.8, **k), sec(-29.3, W, 22.0, **k), sec(36.6, W, 22.0, **k)], ar)
    b.skin(bands=(0, 1, 2, 3))
    lids(m, b, -29.4, 99)
    b.cap(-37.4)
    c = Cabin(m, (-31.6, 21.4), (-22.8, 40.6), (36.4, 40.6), (36.8, 21.6), 14.55, 13.6, 21.6, 40.8, 42.8)
    w1 = [(-27.4, 23.2), (-27.4, 27.0), (-22.0, 38.6), (-12.0, 38.6), (-12.0, 23.2)]
    c.frames([w1])
    c.windows([w1])
    c.screens(rear=False)
    c.top(ends=2.0)
    m.panel("body", [(-14.8, 21.0, 36.7), (14.8, 21.0, 36.7), (13.6, 41.0, 36.5), (-13.6, 41.0, 36.5)], M.paint, out=(0, 0, 1), cut=lambda F: (np.abs(F.x) > 12.0) | (F.y > 38.4), name="rear_frame")
    m.panel("body", [(-14.6, 7.0, 36.6), (14.6, 7.0, 36.6), (14.9, 21.4, 36.6), (-14.9, 21.4, 36.6)], M.paint, out=(0, 0, 1), cut=lambda F: (np.abs(F.x) > 12.0) | (F.y < 9.4), name="rear_frame")
    side_seams(m, [[(-28.4, 22), (-28.4, 17), (-18.6, 8.0), (-10.8, 8.0), (-10.8, 39.8), (-22.4, 39.8)], [(-33.6, 20), (-33.6, 11), (-37, 10)]], faint=[[(-36, 16.6), (36, 16.6)]])
    kerb = M.Shade("zy", -40, 0, 40, 60, facing=0.45, sides=1)
    kerb.seam([(-9.0, 39.8), (-9.0, 9.0), (8.0, 9.0), (8.0, 39.8), (-9.0, 39.8)])
    m.decor.append(kerb)
    m.box("trim", 14.5, 22.3, 8.4, 14.95, 23.0, 31.0, M.black, rot=(0, 0, 0), name="door_track", split=12)
    m.box("trim", 14.6, 21.4, 5.2, 15.1, 24.0, 6.4, M.black, name="side_door_handle")
    top_seams(m, mirrored([(12.2, -29.8), (12.0, -33), (9.8, -36.8)]) + [[(-9.8, -36.8), (9.8, -36.8)]])
    ax = dict(style="aero", metal=(206, 210, 216), cap=(80, 190, 240))
    underpin(m, W, [(6, -25, 6, 7.3), (6, 24, 6, 7.3)], x=12.75, width=4.4, inner=9.8, flare=0.4, axle=10, **ax)
    m.box("trim", -9.4, 5.6, -16, 9.4, 7.6, 15, {"*": M.alu, "down": M.flat((60, 62, 68), 0.06)}, name="battery_pack", split=16)
    # nose
    m.box("trim", -12.0, 12.4, -37.8, 12.0, 17.4, -36.8, M.flat((22, 23, 27), 0.02), name="face_panel", split=12)
    m.box("lights", -11.4, 16.4, -38.05, 11.4, 17.0, -37.6, M.glow_white, name="light_bar", split=12)
    for s in (-1, 1):
        a, d = sorted((s * 7.4, s * 11.6))
        m.box("lights", a, 13.4, -38.02, d, 16.0, -37.6, M.lens((236, 243, 252), ribs=1.0, core=(255, 255, 255)), name="headlight")
    b.patch("lights", -37.1, -34.8, 13.2, 17.0, M.amber, 0.2, y0b=13.8, y1b=17.8, name="turn_signal", signal=1)
    m.box("trim", -1.6, 13.6, -38.2, 1.6, 15.6, -37.7, M.on(M.chrome, M.label("E", (40, 140, 210), None, bold=True)), name="badge")
    m.box("trim", -13.0, 5.2, -38.6, 13.0, 9.6, -36.6, M.plastic, name="front_bumper", split=13)
    m.pair("trim", 12.4, 5.2, -38.0, 15.2, 9.6, -36.0, M.plastic, rot=(0, -22, 0), name="front_bumper")
    m.box("trim", -7.4, 9.8, -37.9, 7.4, 11.8, -36.8, {"*": M.black, "north": M.slats((56, 58, 64), (14, 14, 16), 0.75, 0.4)}, name="intake")
    P.plate(m, 0, 7.2, -38.9, h=2.6)
    b.patch("trim", -34.8, -32.8, 14.6, 17.0, M.flat((34, 36, 41), 0.02), 0.08, sides=(-1,), name="charge_port")
    cowl_grille(m, 13.2, 21.7, -30.6)
    P.handle(m, 14.8, 18.8, -13.0, mat=M.black, bone="trim")
    m.pair("trim", 14.4, 5.8, -16.6, 15.4, 8.4, 15.8, M.plastic, name="skirt", split=11)
    tall_mirror(m, 17.0, 25.0, -25.8, h=7.0)
    # signwriting: a leaf-green bolt
    logo = M.Sheet("zy", -12, 8, 37, 42)
    logo.read, logo.about = True, 14.0
    logo.poly([(1.4, 37.4), (-4.2, 28.6), (-0.8, 28.6), (-3.0, 21.8), (4.4, 31.0), (0.8, 31.0), (4.0, 37.4)], (124, 214, 70))
    logo.text(18.4, 32.2, "REIKO", (246, 248, 250), 0.66, bold=True)
    logo.text(18.4, 26.4, "ZERO FUEL", (246, 248, 250), 0.44)
    for s in (-1, 1):
        for a, d in ((-9.6, 13.0), (13.0, 35.4)):
            m.panel("trim", [c.at(a, 21.9, 0.14, s), c.at(a, 39.2, 0.14, s), c.at(d, 39.2, 0.14, s), c.at(d, 21.9, 0.14, s)], M.decal(logo), out=(s, 0.2, 0), name="signwriting", ao=0.5)
    # the back
    roll_door(m, 11.6, 10.4, 37.4, 37.1)
    for s in (-1, 1):
        a, d = sorted((s * 12.7, s * 14.3))
        m.box("lights", a, 14.0, 36.4, d, 30.0, 37.3, M.red, name="taillight")
        m.box("lights", a, 22.0, 36.6, d, 25.0, 37.4, M.amber, name="turn_signal")
        P.signal(m, s, a, 22.0, 36.6, d, 25.0, 37.4)
        m.box("lights", a, 14.4, 36.6, d, 16.8, 37.4, M.reverse, name="reverse_lamp")
        m.box("trim", s * 12.6 - 2.4, 2.0, 32.2, s * 12.6 + 2.4, 8.0, 32.7, M.rubber, name="mudflap")
    m.box("lights", -4.0, 39.4, 36.2, 4.0, 40.4, 37.1, M.glow_red, name="third_brake_light")
    step_bumper(m, 14.4, 5.6, 8.6, 36.2, 39.6)
    # inside
    interior(m, (-28.0, -10.6), 13.6, (-29.6, 23.0), (-7, 21.0, -21.8), y=12.0, wheel_r=3.2, gauge="screen", trim=M.flat((86, 200, 248), 0.02))
    m.box("lights", -3.6, 21.6, -25.4, 3.6, 26.0, -25.0, {"*": M.plastic, "south": P.screen("map")}, rot=(-8, 0, 0), name="big_screen")
    for s in (-1, 1):
        P.seat(m, s * 7, 16, -17, 8.2, side=s, base=4.0)
    m.box("trim", -13.6, 12.0, -11.4, 13.6, 40.4, -10.8, {"*": M.flat((84, 88, 96), 0.05), "north": M.on(M.flat((84, 88, 96), 0.05), M.dots((60, 62, 68), [(0.5, 0.45)], 0.9))}, name="bulkhead", split=14)
    door_card(m, 13.9, -27.0, -11.8, 12.6, 22.6)
    looking_glass(m, -25.0, 38.0)
    m.door = (15.1, 14.6, -13.4, 3.6)
    return m


def step_van(id, title, kind):
    m = Model(id, title, [eye(7, 15, -16), eye(-7, 15, -16)])
    W = 15.0
    ice = kind == "ice"
    k = dict(sill=5.2, mid=12.0, sh=1.2, edge=1.0, tuck=0.6)
    b = Body(m, [
        (-36.2, [(11.8, 6.4), (12.9, 7.8), (13.4, 12.0), (13.1, 16.6), (12.3, 17.8), (0, 18.4)]),
        (-34.4, [(13.6, 6.0), (14.4, 7.6), (14.7, 12.4), (14.4, 18.4), (13.4, 19.8), (0, 20.4)]),
        sec(-30.8, W, 21.4, **k), sec(-29.0, W, 21.8, **k), sec(-28.9, W, 22.0, **k), sec(35.8, W, 22.0, **k)], [(6, -23, 7.2), (6, 23, 7.2)])
    b.skin(bands=(0, 1, 2, 3))
    lids(m, b, -29.0, 99)
    b.cap(-36.2)
    c = Cabin(m, (-30.4, 21.6), (-27.2, 43.0), (35.6, 43.0), (35.9, 21.6), 14.7, 14.2, 21.6, 43.2, 46.0)
    w1 = [(-26.8, 23.4), (-25.0, 40.2), (-12.6, 40.2), (-12.6, 23.4)]
    holes = [w1]
    c.frames(holes)
    c.windows(holes)
    c.screens(rear=False)
    c.top(ends=2.4, edge=2.2)
    white = M.coat((236, 238, 242))
    # the back: double doors in a frame
    m.panel("body", [(-14.9, 21.0, 35.8), (14.9, 21.0, 35.8), (14.2, 43.2, 35.6), (-14.2, 43.2, 35.6)], M.paint, out=(0, 0, 1), cut=lambda F: (np.abs(F.x) > 12.4) | (F.y > 40.6), name="rear_frame")
    m.panel("body", [(-14.6, 6.4, 35.8), (14.6, 6.4, 35.8), (14.9, 21.4, 35.8), (-14.9, 21.4, 35.8)], M.paint, out=(0, 0, 1), cut=lambda F: (np.abs(F.x) > 12.4) | (F.y < 9.0), name="rear_frame")
    double_doors(m, 12.4, 9.0, 40.6, 36.0, white, window=(3.0, 29.0, 10.4, 37.0))
    s1 = [[(-11.8, 41.6), (-11.8, 6.8), (-17.6, 6.8)], [(-28.2, 22), (-28.2, 15)], [(-32.8, 20), (-32.8, 10)]]
    side_seams(m, s1, faint=[[(-34, 16.4), (35, 16.4)]] if not ice else [])
    top_seams(m, mirrored([(12.2, -29.4), (12.0, -32), (10.0, -35.4)]) + [[(-10.0, -35.4), (10.0, -35.4)]] + [[(-11, z), (11, z)] for z in (-12, 4, 20)])
    underpin(m, W, [(6, -23, 6, 7.2), (6, 23, 6, 7.2)], x=12.5, width=4.4, style="steel", inner=9.6, metal=(206, 209, 215), cap=(236, 120, 160) if ice else (40, 80, 170), flare=0.4, axle=10)
    frame_rails(m, -33, 34, y=5.2, x=6.0)
    # nose
    m.box("trim", -7.4, 10.0, -36.6, 7.4, 15.4, -35.6, {"*": M.black, "north": M.mesh((16, 17, 19), (70, 72, 78), 1.0)}, name="grille")
    for y in (9.7, 15.3):
        m.box("trim", -7.8, y, -36.8, 7.8, y + 0.5, -35.6, M.chrome, name="grille_trim")
    m.pair("trim", 7.3, 9.7, -36.8, 7.8, 15.8, -35.6, M.chrome, name="grille_trim")
    m.box("trim", -1.6, 11.6, -36.95, 1.6, 13.6, -36.4, M.on(M.chrome, M.label("R", (40, 80, 170), None)), name="badge")
    for s in (-1, 1):
        m.ring("trim", (s * 10.4, 13.4, -36.4), 1.7, 2.15, 0.45, 12, M.chrome, 2, "headlight_ring", "hring")
        m.panel("lights", [(s * 10.4 - 1.8, 11.6, -36.6), (s * 10.4 + 1.8, 11.6, -36.6), (s * 10.4 + 1.8, 15.2, -36.6), (s * 10.4 - 1.8, 15.2, -36.6)], round_lens(s * 10.4, 13.4, 1.8), out=(0, 0, -1), name="headlight")
        q = (s * 10.4 - 1.5, 9.4, -36.7, s * 10.4 + 1.5, 10.8, -35.8)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("lights", s * 12.2 - 0.9, 6.8, -39.0, s * 12.2 + 0.9, 8.4, -38.4, M.headlight, name="fog_lamp")
        m.box("trim", s * 14.2 - 1.3, 5.2, -37.8, s * 14.2 + 1.3, 9.0, -35.8, M.plastic, rot=(0, -s * 20, 0), name="front_bumper")
    m.box("trim", -13.4, 5.2, -38.6, 13.4, 9.0, -36.6, M.plastic, name="front_bumper", split=14)
    P.plate(m, 0, 7.0, -38.95, h=2.6)
    cowl_grille(m, 13.4, 21.8, -30.0)
    markers(m, (-12.4, 12.4), 43.6, -27.4, d=0.8)
    # sliding cab doors: a track, a tall handle, a step
    c.rails([(-12.4, 41.4), (2.0, 41.4)], M.black, 0.3, out=0.1, name="door_track")
    for s in (-1, 1):
        m.box("trim", s * 14.7 - 0.2, 24.6, -13.4, s * 14.7 + 0.5, 29.6, -12.8, M.chrome, name="grab_handle")
        m.box("trim", s * 14.6 - 1.2, 4.6, -15.0, s * 14.6 + 0.6, 5.6, -8.0, {"*": M.black, "up": M.tread_plate((110, 112, 118))}, name="side_step")
    tall_mirror(m, 17.4, 26.0, -27.6, h=8.0)
    tail_lamp(m, 13.0, 11.4, 14.7, 19.4, 36.5, M.black, turn=(0.66, 0.96), back=(0.04, 0.3), d=0.7)
    markers(m, (-3, 0, 3), 42.0, 35.9, M.red, d=0.8)
    markers(m, (-12.6, 12.6), 42.0, 35.9, M.red, d=0.8)
    step_bumper(m, 14.4, 4.6, 7.6, 35.6, 38.8)
    # inside the cab
    interior(m, (-29.4, -11.0), 13.6, (-29.6, 22.4), (7, 20.0, -20.8), y=9.6, wheel_r=3.4, trim=M.black)
    for s in (-1, 1):
        P.seat(m, s * 7, 15, -16, 8.0, side=s, base=5.4)
        m.box("trim", s * 7 - 1.4, 9.6, -18.0, s * 7 + 1.4, 11.4, -14.0, M.iron, name="seat_post")
    door_card(m, 13.9, -26.4, -12.2, 10.2, 22.8, M.flat((120, 122, 128), 0.05), arm=False)
    looking_glass(m, -26.2, 40.6)
    if not ice:
        mail_trim(m, b, c, W, white)
    else:
        ice_trim(m, b, c, W, white)
    m.door = (15.1, 13.6, -14.0, 3.4)
    return m


BLUE, RED = (28, 74, 156), (206, 40, 44)


def mail_trim(m, b, c, W, white):
    m.box("trim", -13.6, 9.6, -11.2, 13.6, 42.8, -10.6, M.flat((180, 184, 190), 0.05), name="bulkhead", split=14)
    m.box("trim", -11.8, 23.0, -11.5, -2.2, 24.0, -10.0, M.planks(), name="shelf")
    for i, (x, h, cc) in enumerate(((-11.0, 2.4, (186, 146, 98)), (-7.6, 3.4, (172, 132, 84)), (-4.6, 1.8, (196, 158, 110)))):
        m.box("trim", x, 24.0, -13.2, x + 2.6, 24.0 + h, -11.0, M.flat(cc, 0.08), name="parcel")
    # a blue band with a red line over it
    b.patch("trim", -30.6, 35.4, 8.0, 12.4, M.coat(BLUE), 0.1, cut=b.cut, step=13, name="stripe")
    b.patch("trim", -30.6, 35.4, 12.7, 13.7, M.coat(RED), 0.1, cut=b.cut, step=13, name="stripe")
    logo = M.Sheet("zy", -11, 18, 36, 44)
    logo.read, logo.about = True, 12.0
    logo.text(14.6, 34.6, "MAIL", BLUE, 1.3, bold=True)
    # an envelope with wings of speed
    logo.rect(8.4, 23.0, 19.4, 29.6, BLUE)
    logo.rect(9.0, 23.6, 18.8, 29.0, (244, 246, 250))
    logo.line([(9.0, 29.0), (13.9, 25.4), (18.8, 29.0)], BLUE, 0.6)
    logo.line([(9.0, 23.6), (12.6, 26.4)], BLUE, 0.4)
    logo.line([(18.8, 23.6), (15.2, 26.4)], BLUE, 0.4)
    for i, w in enumerate((5.0, 7.0, 4.0)):
        logo.rect(7.4 - w, 24.0 + i * 1.9, 7.4, 24.9 + i * 1.9, RED)
    for s in (-1, 1):
        for a, d in ((-10.6, 12.2), (12.2, 34.6)):
            m.panel("trim", [c.at(a, 22.4, 0.14, s), c.at(a, 40.6, 0.14, s), c.at(d, 40.6, 0.14, s), c.at(d, 22.4, 0.14, s)], M.decal(logo), out=(s, 0.1, 0), name="signwriting", ao=0.5)
    door = M.Sheet("xy", -13, 10, 13, 41, sides=1)
    door.rect(-9.0, 19.0, -4.4, 22.4, BLUE)
    door.rect(-8.6, 19.4, -4.8, 22.0, (244, 246, 250))
    door.line([(-8.6, 22.0), (-6.7, 20.4), (-4.8, 22.0)], BLUE, 0.4)
    door.rect(-12.0, 11.0, 12.0, 13.4, BLUE)
    door.rect(-12.0, 13.8, 12.0, 14.6, RED)
    m.panel("trim", [(-12.2, 10.0, 36.12), (12.2, 10.0, 36.12), (12.2, 24.0, 36.12), (-12.2, 24.0, 36.12)], M.decal(door), out=(0, 0, 1), name="signwriting", ao=0.5)
    # roof: an amber beacon and an air vent
    m.box("trim", -1.2, 45.8, -23.0, 1.2, 46.6, -20.6, M.black, name="beacon_base")
    m.box("lights", -0.9, 46.6, -22.7, 0.9, 48.6, -20.9, M.amber_plain, name="roof_beacon")
    m.box("trim", -5.0, 45.8, 6.0, 5.0, 47.4, 14.0, {"*": M.black, "up": M.slats((58, 60, 66), (18, 18, 20), 1.5, 0.75)}, name="roof_vent")


def ice_trim(m, b, c, W, white):
    pink, deep, sky, cream = (246, 150, 184), (222, 84, 136), (110, 200, 226), (255, 246, 226)
    # a scalloped pink skirt with sprinkles
    def drip(F, rgba):
        w = 12.4 + 2.2 * np.sqrt(np.clip(1 - (np.mod(F.z + 60.4, 4.4) / 2.2 - 1) ** 2, 0, 1))  # scalloped
        rgba[..., :3] = pink
        rgba[F.y < 9.2, :3] = deep
        rgba[..., 3] = np.where(F.y < w, 255, 0)
    b.patch("trim", -30.6, 35.4, 6.4, 16.8, drip, 0.12, cut=b.cut, step=13, name="icing")
    for i, (z, y) in enumerate(((-9, 11.4), (-4.2, 10.4), (2.0, 11.8), (7.4, 10.6), (12.6, 11.6), (31.6, 11.0), (-1.2, 12.6), (10.0, 12.6))):
        b.patch("trim", z, z + 1.4, y, y + 0.6, M.flat(((255, 236, 120), sky, (255, 255, 255), (160, 220, 130))[i % 4], 0.0, edged=False), 0.2, name="sprinkle")
    # signs
    word = M.label("ICE CREAM", (255, 255, 255), deep, bold=True)
    for s in (-1, 1):
        for y0, y1, mt, o in ((37.0, 42.0, word, 0.35),):
            z0, z1 = 0.0, 33.0
            m.box("trim", min(s * 14.35, s * 14.85), y0, z0, max(s * 14.35, s * 14.85), y1, z1, {"*": M.flat(deep, 0.02), "east" if s > 0 else "west": word}, name="sign")
    # the serving hatch on the left side: a counter, an awning, tubs behind the glass
    x = -c.x(28)
    m.box("trim", x - 0.25, 23.0, 0.4, x + 0.6, 33.6, 17.6, M.flat((250, 250, 250), 0.02), name="hatch_frame")
    m.box("trim", x - 0.4, 24.0, 1.4, x + 0.3, 32.6, 16.6, {"*": M.void, "west": freezer}, name="hatch")
    m.box("trim", x - 3.4, 22.6, 0.2, x + 0.2, 23.5, 17.8, M.alu, name="counter")
    for z in (2.0, 16.0):
        m.rod("trim", (x - 2.8, 22.6, z), (x + 0.2, 19.8, z), 0.3, M.alu, "counter_bracket")
    def candy(F, rgba):
        k = np.mod(F.z - 0.2, 4.0) < 2.0
        rgba[..., :3] = np.where(k[..., None], (250, 250, 250), pink)
    with m.placed((0, 0, 24), (x, 34.6, 9)):
        m.box("trim", x - 6.6, 34.4, 0.0, x + 0.2, 34.9, 18.0, candy, name="awning", split=10)
        m.box("trim", x - 6.8, 33.2, 0.0, x - 6.4, 34.9, 18.0, candy, name="awning_valance", split=10)
    for i, cc in enumerate(((250, 236, 190), (242, 150, 178), (122, 78, 52), (160, 216, 160))):
        z = 11.4 + i * 1.5
        m.ring("trim", (x - 2.3, 24.0, z), 0, 0.5, 0.6, 6, M.flat((224, 170, 96), 0.06), 1, "cone", "cone_cup")
        m.box("trim", x - 2.9, 24.5, z - 0.6, x - 1.7, 25.6, z + 0.6, M.flat(cc, 0.02), name="scoop")
    # the menu board: little pictures and prices
    def menu(F, rgba):
        rgba[..., :3] = (38, 44, 52)
        cols = ((250, 236, 190), (242, 150, 178), (122, 78, 52), (160, 216, 160), (120, 190, 240), (255, 170, 70))
        for i, cc in enumerate(cols):
            v, u = divmod(i, 2)
            cx, cy = 2.6 + u * 5.0, 3.6 + v * 3.6
            rgba[(np.hypot(F.a - cx, F.b - cy) < 1.0), :3] = cc
            rgba[(np.abs(F.a - cx) < 0.75 - (F.b - cy - 0.8) * 0.4) & (F.b > cy + 0.8) & (F.b < cy + 2.3), :3] = (214, 160, 92)
            rgba[(np.abs(F.b - cy) < 0.26) & (F.a > cx + 1.5) & (F.a < cx + 2.8), :3] = (236, 238, 240)
        rgba[(F.b > 0.8) & (F.b < 1.5) & (np.abs(F.a - F.w / 2) < 3), :3] = (255, 220, 120)
    m.box("trim", x - 0.3, 20.6, 19.6, x + 0.2, 34.6, 30.4, {"*": M.flat((222, 84, 136), 0.02), "west": menu}, name="menu_board")
    # the other side: a big cone painted on
    art = M.Sheet("zy", 0, 17, 34, 37, sides=1)
    art.poly([(14.0, 27.4), (22.0, 27.4), (18.0, 18.0)], (220, 164, 92))
    for i in range(5):
        art.line([(14.6 + i * 1.6, 27.4), (18.4 + i * 0.6, 20.0 + i * 1.2)], (186, 128, 62), 0.3)
        art.line([(21.4 - i * 1.6, 27.4), (17.6 - i * 0.6, 20.0 + i * 1.2)], (186, 128, 62), 0.3)
    art.disc(18.0, 29.4, 4.6, pink)
    art.disc(18.0, 32.4, 3.6, (255, 248, 232))
    art.disc(18.0, 35.6, 1.0, (214, 34, 40))
    for a, bb, cc in ((6, 24, sky), (9, 31, (255, 220, 120)), (28, 23, (255, 220, 120)), (26.4, 32, sky), (4, 33, pink), (31, 28, pink)):
        art.disc(a, bb, 0.9, cc)
    m.panel("trim", [c.at(1, 18 + 4.2, 0.14, 1), c.at(1, 36.8, 0.14, 1), c.at(33, 36.8, 0.14, 1), c.at(33, 22.2, 0.14, 1)], M.decal(art), out=(1, 0.1, 0), name="signwriting", ao=0.5)
    m.panel("trim", [(W + 0.12, 17.2, 1.0), (W + 0.12, 22.0, 1.0), (W + 0.12, 22.0, 33.0), (W + 0.12, 17.2, 33.0)], M.decal(art), out=(1, 0, 0), name="signwriting", ao=0.5)
    m.box("trim", -13.6, 9.6, -11.2, 13.6, 42.8, -10.6, M.flat((250, 236, 240), 0.03), name="bulkhead", split=14)
    # loudspeaker for the jingle
    m.box("trim", -1.0, 45.6, -20.4, 1.0, 46.8, -18.6, M.black, name="speaker_base")
    m.ring("trim", (0, 48.2, -21.0), 1.0, 1.9, 0.6, 8, M.flat((236, 238, 242), 0.03), 2, "loudspeaker", "sp1")
    m.ring("trim", (0, 48.2, -19.8), 0, 1.3, 1.0, 8, M.flat((206, 209, 215), 0.03), 2, "loudspeaker", "sp2")
    # the giant cone
    z = 14.0
    n = 12
    for i in range(6):
        y0, y1 = 45.6 + i * 2.0, 47.6 + i * 2.0
        r = 1.6 + i * 0.86
        m.ring("trim", (0, (y0 + y1) / 2, z), 0 if i in (0, 5) else r - 1.2, r, (y1 - y0) / 2, n, giant_waffle, 1, "giant_cone", "gc%d" % i)
    m.ring("trim", (0, 57.8, z), 4.6, 6.7, 0.7, n, M.flat((206, 150, 80), 0.06), 1, "giant_cone_rim", "gcr")
    for y0, y1, r, cc in ((58.4, 60.4, 6.2, pink), (60.4, 61.9, 5.6, pink), (61.9, 63.6, 4.9, (255, 248, 232)), (63.6, 65.0, 4.0, (255, 248, 232)), (65.0, 66.2, 2.8, (255, 248, 232))):
        m.ring("trim", (0, (y0 + y1) / 2, z), 0, r, (y1 - y0) / 2, n, M.flat(cc, 0.03, edged=False), 1, "giant_scoop", "gs%s" % y0)
    for i in range(8):
        t = i * 0.785 + 0.3
        m.box("trim", 5.9 * np.cos(t) - 0.5, 60.0 + (i % 3) * 0.5, z + 5.9 * np.sin(t) - 0.5, 5.9 * np.cos(t) + 0.5, 60.4 + (i % 3) * 0.5 + 0.3, z + 5.9 * np.sin(t) + 0.5, M.flat(((255, 236, 120), sky, (255, 255, 255), deep)[i % 4], 0.0), rot=(0, -np.degrees(t), 20), name="sprinkle")
    m.ring("trim", (0, 67.0, z), 0, 1.2, 1.0, 8, M.flat((214, 34, 40), 0.04), 1, "cherry", "cherry")
    m.rod("trim", (0, 67.8, z), (0.8, 69.6, z), 0.18, M.flat((70, 110, 50), 0.03), "cherry_stem")


def giant_waffle(F, rgba):
    rgba[..., :3] = (222, 168, 96)
    k = (np.mod(F.a + F.b, 1.6) < 0.4) | (np.mod(F.a - F.b, 1.6) < 0.4)
    rgba[k, :3] = (182, 126, 62)


def freezer(F, rgba):
    """Behind the hatch: a lit shop, tubs of ice cream in a row."""
    rgba[..., :3] = (74, 64, 72)
    rgba[F.b < 1.2, :3] = (255, 236, 190)
    rgba[(F.b > 2.2) & (F.b < 2.7), :3] = (206, 170, 120)
    cols = ((250, 236, 190), (242, 150, 178), (122, 78, 52), (160, 216, 160), (120, 190, 240), (255, 170, 70), (250, 236, 190))
    for i, c in enumerate(cols):
        a = 0.6 + i * 2.05
        rgba[(F.a > a) & (F.a < a + 1.75) & (F.b > 5.4) & (F.b < 6.6), :3] = c
        rgba[(F.a > a) & (F.a < a + 1.75) & (F.b > 6.2) & (F.b < 6.6), :3] = np.array(c) * 0.8
        rgba[(F.a > a + 0.4) & (F.a < a + 1.2) & (F.b > 1.4) & (F.b < 2.2), :3] = cols[(i * 3 + 1) % 7]
    rgba[F.b > 6.6, :3] = (214, 220, 226)
    rgba[(F.b > 6.6) & (F.b < 7.0), :3] = (160, 166, 174)


def mail_van():
    return step_van("mail_van", "Mail Van", "mail")


def ice_cream_truck():
    return step_van("ice_cream_truck", "Ice Cream Truck", "ice")


MODELS = {f.__name__: f for f in (delivery_van, ambulance, electric_van, mail_van, ice_cream_truck)}
