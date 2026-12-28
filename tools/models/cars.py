"""The cars."""
import math

import numpy as np

import mats as M
import parts as P
from body import Body, Cabin, inside
from kit import Model, S

STEEL, DARK = (188, 191, 198), (70, 72, 78)


def eye(x, y, z):
    return (x, y + 13.5, z - 1.0)


def side_seams(m, lines, faint=()):
    s = M.Shade("zy", -70, 0, 70, 60, facing=0.45)
    for pts in lines:
        s.seam(pts)
    for pts in faint:
        s.line([(a, b + 0.5) for a, b in pts], (141, 141, 141), 0.5)
        s.line(pts, (108, 108, 108), 0.5)
    m.decor.append(s)
    return s


def top_seams(m, lines, faint=(), light=()):
    s = M.Shade("xz", -20, -70, 20, 70, facing=0.6)
    for pts in lines:
        s.line(pts, (62, 62, 62), 0.5)
    for pts in faint:
        s.line(pts, (104, 104, 104), 0.5)
    for pts in light:
        s.line(pts, (142, 142, 142), 0.5)
    m.decor.append(s)
    return s


def end_seams(m, lines, faint=(), sides=None):
    s = M.Shade("xy", -20, 0, 20, 60, facing=0.6, sides=sides)
    for pts in lines:
        s.line(pts, (62, 62, 62), 0.5)
    for pts in faint:
        s.line(pts, (104, 104, 104), 0.5)
    m.decor.append(s)
    return s


def mirrored(pts):
    return [pts, [(-a, b) for a, b in pts]]


def sec(z, w, deck, sill=2.6, tuck=1.0, mid=8.2, sh=1.0, crown=0.35, edge=1.3):
    """A cross-section: sill tuck, sill, waist, shoulder, deck edge, middle."""
    return (z, [(w - tuck, sill), (w - 0.25, sill + 1.6), (w, mid), (w - 0.35, deck - sh), (w - edge, deck), (0, deck + crown)])


def underpin(m, W, axles, x=11.3, width=3.6, style="twin", inner=8.6, flare=0.45, arc=196, metal=STEEL, axle=8.6, **k):
    """Arches, wells, wheels and axles. axles: (y, z, radius, arch radius), front to back."""
    names = (("wheel_fl", "wheel_fr"), ("wheel_rl", "wheel_rr"))
    for (y, z, r, R), pair in zip(axles, names):
        if flare is not None:
            P.flare(m, W - 0.3, y, z, R, flare, 0.45, 11, arc)
        P.well(m, inner, W - 0.3, y, z, R + 0.1)
        for n, s in zip(pair, (-1, 1)):
            P.wheel(m, n, s * x, y, z, r, width, style, metal, **k)
        P.suspension(m, y, z, axle)


def lids(m, b, front_to, back_from, hood=M.paint, trunk=M.paint, bands=1):
    n = len(b.secs[0][1]) - 1 - bands
    front = [s for s in b.secs if s[0] <= front_to]
    back = [s for s in b.secs if s[0] >= back_from]
    if front:
        m.loft("body", front, [None] * n + [hood] * bands, name="hood", join=False, out=(0, 1, 0))
    if back:
        m.loft("body", back, [None] * n + [trunk] * bands, name="trunk", join=False, out=(0, 1, 0))


def turn_box(m, x0, y0, z0, x1, y1, z1, mat=None, bone="trim", name="turn_signal"):
    """An amber lamp on both sides (given on the right), that blinks."""
    m.pair(bone, x0, y0, z0, x1, y1, z1, mat or M.amber, name=name)
    P.signal(m, 1, x0, y0, z0, x1, y1, z1)
    P.signal(m, -1, -x1, y0, z0, -x0, y1, z1)


def sedan(id="sedan", title="Sedan", kind="plain"):
    m = Model(id, title, [eye(-6, 7, -2), eye(6, 7, -2), eye(-6, 7, 9), eye(6, 7, 9)])
    W, wy, wz, r, R = 13.0, 5.0, 18.0, 5.0, 6.1
    secs = [
        (-29.2, [(8.6, 2.8), (9.6, 4.2), (10.0, 6.4), (9.9, 8.0), (9.4, 8.9), (0, 9.2)]),
        (-27.6, [(10.9, 2.7), (11.7, 4.2), (12.0, 7.4), (11.7, 9.8), (11.0, 10.7), (0, 11.1)]),
        sec(-24.5, 12.9, 11.5), sec(-18, W, 12.0), sec(-13.6, W, 12.7), sec(-13.5, W, 13.0), sec(12, W, 13.2), sec(20.5, W, 14.2), sec(25.5, 12.8, 14.6),
        (28.4, [(11.0, 3.4), (11.7, 5.0), (12.1, 9.0), (11.9, 13.2), (11.2, 14.2), (0, 14.6)]),
        (29.4, [(9.4, 3.8), (10.0, 5.0), (10.5, 9.0), (10.3, 12.4), (9.8, 13.2), (0, 13.6)]),
    ]
    b = Body(m, secs, [(wy, -wz, R), (wy, wz, R)])
    b.skin(bands=(0, 1, 2, 3))
    lids(m, b, -13.6, 20.5)
    b.cap(-29.2)
    b.cap(29.4)
    c = Cabin(m, (-14.0, 13.0), (-6.6, 26.9), (13.2, 26.9), (21.0, 14.6), 12.15, 9.9, 13.0, 27.0, 28.9)
    w1 = [(-12.0, 14.2), (-6.0, 25.6), (1.4, 25.6), (1.4, 14.2)]
    w2 = [(3.0, 14.2), (3.0, 25.6), (12.0, 25.6), (14.0, 22.4), (14.0, 14.2)]
    c.frames([w1, w2])
    c.windows([w1, w2])
    c.side([(1.5, 14.0), (1.5, 25.8), (2.9, 25.8), (2.9, 14.0)], "trim", M.flat((26, 27, 30), 0.03, edged=False), out=0.12, name="b_pillar")
    c.screens()
    c.top()
    c.rails([(-12.6, 13.9), (14.4, 13.9)], M.black if kind == "police" else M.chrome, 0.22, name="belt_molding")
    c.rails([(-12.4, 14.0), (-6.2, 25.9), (12.2, 25.9), (14.4, 22.4), (14.4, 14.0)], M.black, 0.2, out=0.05, name="window_molding")
    if kind == "plain":
        m.box("trim", -4.5, 28.86, -4.5, 4.5, 29.0, 5.0, M.glass((38, 46, 56), 235, seal=0.5), name="sunroof")
    m.box("body", -0.5, 28.8, 9.6, 0.5, 29.6, 13.0, M.paint, name="antenna")
    m.box("body", -0.4, 29.4, 11.0, 0.4, 30.5, 13.2, M.paint, rot=(-14, 0, 0), name="antenna")
    side_seams(m, [
        [(-12.2, 13.2), (-12.2, 9.0), (-11.4, 4.4), (2.0, 4.4), (2.0, 13.2)],
        [(2.0, 4.4), (11.2, 4.4), (12.4, 8.4), (14.2, 11.4), (14.2, 13.4)],
        [(-24.6, 11.6), (-24.6, 8.6), (-29, 7.4)], [(24.4, 14.6), (24.4, 9.8), (29.5, 9.2)],
        [(17.5, 13.4), (17.5, 10.6), (20.5, 10.6), (20.5, 13.2)]],
        faint=[[(-24, 10.0), (-12, 10.6), (13, 11.0), (28, 11.4)], [(-11, 6.0), (11, 6.0)]])
    top_seams(m, mirrored([(10.9, -13.8), (10.9, -24.2), (8.6, -28.2)]) + [[(-8.6, -28.2), (8.6, -28.2)]] + mirrored([(10.6, 21.4), (10.6, 28.2)]),
              faint=mirrored([(6.6, -14.5), (5.0, -27.5)]) + [[(-9.6, 22), (-9.6, 28)]], light=mirrored([(7.1, -14.5), (5.5, -27.5)]))
    end_seams(m, [[(-10.6, 13.0), (-9.0, 6.6), (9.0, 6.6), (10.6, 13.0)]], sides=1)
    ax = [(wy, -wz, r, R), (wy, wz, r, R)]
    if kind == "police":
        underpin(m, W, ax, style="steel", metal=(58, 60, 66), cap=(196, 199, 206))
    elif kind == "taxi":
        underpin(m, W, ax, style="steel", metal=(170, 173, 180), cap=(214, 217, 224))
    else:
        underpin(m, W, ax)
    # ---- nose
    bright = M.black if kind == "police" else M.chrome
    m.box("trim", -5.6, 6.6, -29.5, 5.6, 9.0, -28.6, {"*": M.black, "north": M.mesh((16, 17, 19), (64, 66, 72))}, name="grille")
    m.box("trim", -6.1, 8.9, -29.75, 6.1, 9.4, -28.6, bright, name="grille_trim")
    m.box("trim", -5.9, 6.2, -29.7, 5.9, 6.65, -28.6, bright, name="grille_trim")
    m.pair("trim", 5.5, 6.4, -29.7, 6.0, 9.2, -28.6, bright, name="grille_trim")
    m.box("trim", -5.6, 7.7, -29.62, 5.6, 8.0, -28.8, bright, name="grille_bar")
    m.box("trim", -0.9, 7.2, -29.95, 0.9, 8.6, -29.2, M.on(M.chrome, M.dots((40, 70, 140), [(0.5, 0.5)], 0.45)), name="badge")
    m.box("trim", -7.4, 3.6, -29.55, 7.4, 5.6, -28.4, {"*": M.black, "north": M.mesh((12, 12, 14), (52, 54, 60), 1.0)}, name="intake")
    m.box("trim", -10.4, 2.3, -29.7, 10.4, 2.9, -26.8, M.black, name="splitter")
    m.pair("trim", 10.0, 2.3, -29.2, 12.0, 2.9, -25.5, M.black, rot=(0, -32, 0), name="splitter")
    m.pair("trim", 7.9, 3.7, -29.45, 9.5, 5.4, -28.6, M.black, name="fog_bezel")
    m.pair("lights", 8.2, 4.0, -29.6, 9.2, 5.0, -28.8, M.headlight, name="fog_lamp")
    m.pair("trim", 6.2, 6.9, -29.42, 9.9, 8.9, -28.8, M.flat((52, 54, 60), 0.02), name="headlight_housing")
    m.pair("lights", 6.4, 7.0, -29.62, 8.0, 8.6, -29.0, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
    m.pair("lights", 8.15, 7.0, -29.58, 9.6, 8.4, -29.0, M.lens((226, 234, 244), ribs=0.5), name="headlight")
    m.pair("lights", 6.4, 8.55, -29.66, 9.7, 8.85, -29.0, M.glow_white, name="running_light")
    b.patch("trim", -29.1, -25.0, 6.8, 8.7, M.flat((52, 54, 60), 0.02), 0.08, y0b=8.0, y1b=10.2, name="headlight_housing")
    b.patch("lights", -29.0, -27.4, 7.1, 8.6, M.lens((232, 239, 247), ribs=0.5), 0.2, y0b=7.6, y1b=9.4, name="headlight")
    b.patch("lights", -27.3, -25.3, 7.7, 9.5, M.amber, 0.2, y0b=8.2, y1b=10.0, name="turn_signal", signal=1)
    P.plate(m, 0, 4.7, -29.95)
    m.pair("trim", 2.6, 12.2, -14.9, 3.2, 12.75, -14.3, M.black, name="washer_jet")
    m.box("trim", -11.0, 12.6, -14.6, 11.0, 13.05, -13.2, {"*": M.black, "up": M.slats((40, 41, 45), (16, 16, 18), 1.0, 0.5, vertical=True)}, name="cowl")
    # ---- tail
    m.box("trim", -9.6, 3.3, 28.4, 9.6, 5.4, 29.75, M.black, name="diffuser")
    for x in (-3.6, -1.2, 1.2, 3.6):
        m.box("trim", x - 0.2, 2.9, 28.2, x + 0.2, 4.8, 30.0, M.plastic, name="diffuser_fin")
    m.pair("trim", 5.6, 3.5, 29.2, 8.8, 4.9, 30.0, M.chrome, name="exhaust_bezel")
    m.pair("trim", 5.95, 3.8, 29.4, 8.45, 4.6, 30.05, M.void, name="exhaust")
    m.pair("lights", 6.0, 9.6, 29.0, 10.2, 12.0, 29.72, M.red, name="taillight")
    m.pair("lights", 6.4, 10.1, 29.1, 9.6, 10.6, 29.8, M.glow_red, name="taillight_strip")
    m.pair("trim", 5.9, 9.3, 28.9, 10.3, 9.6, 29.6, bright, name="taillight_trim")
    m.pair("lights", 6.2, 11.0, 29.1, 7.7, 11.8, 29.8, M.reverse, name="reverse_lamp")
    b.patch("lights", 25.6, 29.2, 9.8, 12.8, M.red, 0.18, y0b=9.6, y1b=12.0, name="taillight")
    turn_box(m, 8.0, 10.9, 29.2, 9.9, 11.9, 29.84)
    m.box("trim", -5.8, 11.9, 29.3, 5.8, 12.4, 29.85, bright, name="trunk_trim")
    m.box("trim", -0.8, 10.8, 29.3, 0.8, 11.7, 29.75, M.chrome, name="badge")
    m.pair("trim", 9.4, 6.0, 29.2, 11.0, 6.6, 29.7, M.red, rot=(0, 20, 0), name="reflector")
    P.plate(m, 1, 9.0, 29.95)
    m.box("body", -9.6, 14.2, 27.0, 9.6, 14.9, 28.9, M.paint_edged, rot=(-10, 0, 0), name="lip_spoiler")
    m.box("lights", -2.4, 26.2, 12.4, 2.4, 26.6, 13.3, M.glow_red, name="third_brake_light")
    # ---- sides
    P.handle(m, 12.85, 10.6, 0.2)
    P.handle(m, 12.85, 10.8, 11.4)
    m.pair("trim", 12.55, 2.4, -11.6, 13.15, 3.5, 11.6, M.black, name="skirt", split=12)
    if kind != "police":
        b.patch("trim", -11.6, 11.6, 6.0, 6.5, M.black, 0.12, name="side_molding")
    P.mirror(m, 12.0, 13.4, -10.8, side=1)
    P.mirror(m, -12.0, 13.4, -10.8, side=-1)
    # ---- inside
    interior(m, floor=(-11.4, 14.0), x=10.9, dash=(-13.2, 14.6), wheel=(-6, 13.2, -8.2), console=(-9.5, 3.0))
    for s in (-1, 1):
        P.seat(m, s * 6, 7, -2, 7.6, side=s)
    P.bench(m, -10.4, 10.4, 7, 9, high=11.5, heads=(-6.2, 6.2))
    m.box("trim", -10.9, 13.2, 13.6, 10.9, 14.2, 21.0, M.carpet, name="parcel_shelf")
    for z0, z1 in ((-11.0, 1.4), (3.0, 13.4)):
        door_card(m, 10.95, z0, z1, 4.6, 13.6)
    m.box("trim", -2.0, 24.6, -7.6, 2.0, 25.9, -7.2, {"*": M.black, "south": P.looking}, rot=(-8, 0, 0), name="rearview_mirror")
    m.pair("trim", 2.6, 26.2, -7.0, 8.6, 26.55, -4.6, M.flat((140, 139, 136), 0.04), rot=(8, 0, 0), name="sun_visor")
    if kind == "taxi":
        def checks(F, rgba):
            k = (np.floor(F.z) + np.floor(F.y)).astype(int) % 2 == 0
            rgba[..., :3] = np.where(k[..., None], (24, 24, 26), (244, 244, 238))
        b.patch("trim", -11.6, 13.0, 7.0, 9.0, checks, 0.1, name="checker_band")
        m.box("trim", -6.6, 28.9, 0.4, 6.6, 29.5, 4.6, M.black, name="sign_base")
        sign = M.label("TAXI", (24, 24, 26), (255, 226, 120), bold=True)
        m.box("lights", -6.0, 29.5, 1.0, 6.0, 34.0, 4.0, {"*": M.flat((255, 226, 120), 0.02), "north": sign, "south": sign}, name="taxi_sign")
        m.pair("trim", 6.0, 29.5, 1.0, 6.4, 34.0, 4.0, M.black, name="sign_end")
        m.box("trim", -6.4, 34.0, 0.9, 6.4, 34.4, 4.1, M.black, name="sign_top")
        m.box("lights", 0.6, 15.4, -9.6, 3.8, 17.4, -8.4, {"*": M.black, "south": M.label("3.50", (255, 80, 60), (20, 20, 22))}, name="meter")
        m.box("trim", -10.2, 8.0, 2.4, 10.2, 24.6, 2.7, M.glass((150, 160, 168), 60, 0.5, streak=False), name="partition")
    if kind == "police":
        police(m, b)
    m.door = (13.1, 9.4, -5.0, 6)
    return m


def taxi():
    return sedan("taxi", "Taxi", "taxi")


def police_car():
    return sedan("police_car", "Police Car", "police")


def police(m, b):
    """White doors with their lettering, a light bar, a push bar, a spotlight and a cage."""
    white = M.coat((238, 240, 243))
    t = M.Sheet("zy", -12.4, 3, 14.4, 14, facing=0.4)
    t.read, t.about = True, -0.2
    t.text(-0.2, 8.1, "POLICE", (22, 24, 30), 0.6, bold=True)
    s = M.Shade("zy", -70, 0, 70, 60, facing=0.4)
    s.seam([(2.0, 4.4), (2.0, 13.2)])
    b.patch("trim", -11.9, 1.9, 4.3, 11.9, M.on(white, t, s), 0.07, name="white_door", step=13)
    b.patch("trim", 2.1, 11.0, 4.3, 11.9, M.on(white, t, s), 0.07, name="white_door", step=13)
    b.patch("trim", 11.0, 14.0, 10.2, 11.9, M.on(white, s), 0.07, name="white_door", y0b=11.4)
    # light bar
    m.box("trim", -9.2, 28.9, 1.6, 9.2, 29.6, 5.4, M.black, name="light_bar_base")
    m.pair("trim", 8.6, 27.6, 2.6, 9.4, 29.2, 4.4, M.chrome, name="light_bar_foot")
    blue, red = M.lens((34, 80, 236), ribs=1.0), M.lens((232, 34, 38), ribs=1.0)
    for x0, x1, bone, mat in ((-9.4, -5.6, "beacon_a", blue), (-5.4, -1.8, "beacon_b", blue), (1.8, 5.4, "beacon_a", red), (5.6, 9.4, "beacon_b", red)):
        m.box(bone, x0, 29.6, 1.4, x1, 31.4, 5.6, mat, name="beacon")
    m.box("trim", -1.7, 29.6, 1.8, 1.7, 31.2, 5.2, M.flat((210, 214, 220), 0.03), name="light_bar_middle")
    m.box("trim", -9.5, 31.4, 1.6, 9.5, 31.7, 5.4, M.flat((52, 54, 60), 0.03), name="light_bar_top")
    for x0, x1, bone, mat in ((-4.6, -2.6, "beacon_a", blue), (2.6, 4.6, "beacon_b", red)):
        m.box(bone, x0, 7.9, -30.0, x1, 8.6, -29.5, mat, name="grille_flasher")
    for x0, x1, bone, mat in ((-6.6, -4.0, "beacon_b", blue), (4.0, 6.6, "beacon_a", red)):
        m.box(bone, x0, 14.4, 17.4, x1, 15.6, 18.6, mat, name="deck_flasher")
    # push bar
    for s in (-1, 1):
        m.box("trim", s * 4.6 - 0.5, 2.8, -31.6, s * 4.6 + 0.5, 9.8, -30.6, M.black, name="push_bar")
        m.box("trim", s * 4.6 - 0.3, 3.4, -30.6, s * 4.6 + 0.3, 4.6, -29.4, M.black, name="push_bar")
        m.box("trim", s * 4.6 - 0.62, 3.2, -31.85, s * 4.6 + 0.62, 9.2, -31.55, M.rubber, name="push_bar_pad")
    for y in (3.4, 8.6):
        m.box("trim", -4.2, y, -31.4, 4.2, y + 0.8, -30.8, M.black, name="push_bar")
    m.box("trim", -10.6, 5.9, -31.3, -4.8, 6.6, -30.7, M.black, name="push_bar")
    m.box("trim", 4.8, 5.9, -31.3, 10.6, 6.6, -30.7, M.black, name="push_bar")
    # spotlight, cage, laptop, aerials
    m.rod("trim", (-11.9, 14.6, -11.2), (-13.4, 15.6, -12.2), 0.25, M.chrome, "spotlight_arm")
    m.ring("trim", (-13.8, 16.2, -12.6), 0, 1.2, 0.8, 8, M.chrome, 2, "spotlight", "spot")
    m.box("lights", -14.6, 15.4, -13.5, -13.0, 17.0, -13.35, M.headlight, name="spotlight")
    m.box("trim", -10.2, 6.0, 2.4, 10.2, 13.0, 2.8, M.black, name="cage")
    m.box("trim", -10.2, 13.0, 2.4, 10.2, 25.0, 2.7, M.mesh((0, 0, 0), (56, 58, 64), 1.5, cut=True), name="cage")
    m.box("trim", 1.2, 11.6, -6.6, 4.8, 12.0, -4.0, M.plastic, name="laptop")
    m.box("lights", 1.2, 12.0, -7.0, 4.8, 14.4, -6.7, {"*": M.plastic, "south": P.screen("map")}, rot=(-15, 0, 0), name="laptop_screen")
    for x in (-5, 0.5, 6):
        m.rod("trim", (x, 14.6, 25.4), (x, 21.6 + abs(x) * 0.3, 26.6), 0.12, M.black, "aerial")
        m.box("trim", x - 0.4, 14.4, 25.0, x + 0.4, 15.1, 25.8, M.black, name="aerial_base")


def door_card(m, x, z0, z1, y0, y1, mat=None, arm=True, handle=True):
    mat = mat or M.leather((58, 59, 64))
    m.pair("trim", x - 0.5, y0, z0, x, y1, z1, {"*": M.soft, "west": mat, "east": mat}, name="door_card", split=13)
    if arm:
        zc = (z0 + z1) / 2
        m.pair("trim", x - 1.6, y0 + 4.6, zc - 3.6, x - 0.4, y0 + 5.4, zc + 3.0, M.black, name="armrest")
        m.pair("trim", x - 0.9, y0 + 6.6, zc - 3.4, x - 0.4, y0 + 7.1, zc - 1.8, M.chrome, name="inner_handle")
        m.pair("trim", x - 0.7, y0 + 0.8, z0 + 1.2, x - 0.4, y0 + 3.2, z0 + 3.6, M.mesh((22, 22, 24), (62, 63, 68)), name="speaker")


def interior(m, floor, x, dash, wheel, console=None, y=4.0, lefty=True, gauge="round", tone=None, wheel_r=2.9, trim=None):
    """Floor, dashboard, wheel, console and pedals. dash is (front z, top y); wheel the steering wheel's middle."""
    tone = tone or M.flat((50, 51, 56), 0.05)
    trim = trim or M.chrome
    z0, z1 = floor
    dz, dy = dash
    m.box("trim", -x, y - 0.6, z0, x, y, z1, {"*": M.carpet, "down": M.flat((38, 38, 41), 0.1, edged=False)}, name="floor", split=14)
    m.box("trim", -x, y, z0 - 0.6, x, dy - 1.6, z0, M.carpet, name="firewall")
    # the dash: a padded top, a face that slopes under it, and a trim strip
    m.box("trim", -x, dy - 1.2, dz - 1.0, x, dy, dz + 3.4, tone, name="dash_top")
    m.box("trim", -x, dy - 3.4, dz + 0.2, x, dy - 1.2, dz + 3.0, {"*": tone, "south": M.leather((62, 63, 69))}, name="dash")
    m.box("trim", -x, dy - 5.0, dz + 0.2, x, dy - 3.4, dz + 2.2, tone, name="dash_lower")
    m.box("trim", -x, dy - 2.0, dz + 2.9, x, dy - 1.6, dz + 3.12, trim, name="dash_trim")
    wx, wy, wz = wheel
    m.box("trim", wx - 3.0, dy - 0.6, dz + 1.0, wx + 3.0, dy + 1.0, dz + 3.7, tone, name="binnacle")
    m.box("lights", wx - 2.6, dy - 1.7, dz + 3.35, wx + 2.6, dy + 0.7, dz + 3.75, {"*": M.black, "south": P.gauges(gauge)}, name="gauges")
    m.box("lights", -2.3, dy - 2.6, dz + 3.0, 2.3, dy + 0.3, dz + 3.5, {"*": M.black, "south": P.screen()}, name="screen")
    for vx in (-x + 1.4, x - 1.4, -3.6 if wx > 0 else 3.6):
        P.vent(m, vx, dy - 2.4, dz + 3.0)
    m.box("trim", -wx - 2.6, dy - 4.7, dz + 2.1, -wx + 2.6, dy - 3.5, dz + 2.4, M.soft, name="glove_box")
    P.steering(m, wx, wy, wz, wheel_r)
    for k, px in enumerate((-1.6, 0.0, 1.6)):
        m.box("trim", wx + px - 0.5, y + 0.6, z0 + 0.6, wx + px + 0.5, y + 2.2, z0 + 0.9, M.alu, rot=(-25, 0, 0), name="pedal")
    if console:
        a, b = console
        m.box("trim", -1.9, y, a, 1.9, y + 3.2, b, tone, name="console")
        m.box("trim", -1.7, y + 3.2, b - 5.5, 1.7, y + 4.5, b, M.leather((62, 63, 69)), name="console_armrest")
        m.box("trim", -0.9, y + 3.1, a + 3.0, 0.9, y + 3.5, a + 5.0, M.black, name="shifter_boot")
        m.box("trim", -0.2, y + 3.4, a + 3.8, 0.2, y + 5.0, a + 4.2, M.chrome, rot=(-10, 0, 0), name="shifter")
        m.box("trim", -0.55, y + 4.8, a + 3.4, 0.55, y + 5.8, a + 4.4, M.black, rot=(-10, 0, 0), name="shift_knob")
        for cx in (-0.8, 0.8):
            m.box("trim", cx - 0.6, y + 3.18, a + 5.4, cx + 0.6, y + 3.32, a + 6.6, M.void, name="cup_holder")


def stripes(m, pairs, z0, z1, shade=0.45):
    """Racing stripes down the middle, in a darker shade of the paint: pairs are (x from, x to), both sides."""
    t = M.Shade("xz", -20, -70, 20, 70, facing=0.35)
    v = int(128 * shade)
    for a, b in pairs:
        t.rect(a, z0, b, z1, (v, v, v))
        t.rect(-b, z0, -a, z1, (v, v, v))
    m.decor.append(t)
    e = M.Shade("xy", -20, 0, 20, 60, facing=0.6)
    for a, b in pairs:
        e.rect(a, 6, b, 60, (v, v, v))
        e.rect(-b, 6, -a, 60, (v, v, v))
    m.decor.append(e)


def sports_car():
    m = Model("sports_car", "Sports Car", [eye(-6, 5, 4), eye(6, 5, 4)])
    W, r = 14.0, 5.0
    def s7(z, w, sill, waist, peak, dip, mid, px=12.4, dx=8.8, tuck=1.2):
        return (z, [(w - tuck, sill), (w - 0.2, sill + 1.5), (w, waist), (px + 0.9, peak - 1.2), (px - 0.3, peak), (dx, dip), (0, mid)])
    secs = [
        (-29.6, [(9.6, 3.2), (10.6, 4.0), (10.9, 5.2), (10.6, 6.2), (10.0, 6.8), (7.0, 6.9), (0, 7.1)]),
        (-27.4, [(12.0, 2.8), (12.8, 3.9), (13.1, 5.6), (12.7, 7.4), (11.8, 8.4), (8.0, 7.9), (0, 8.1)]),
        s7(-22, 13.9, 2.5, 7.0, 11.0, 9.4, 9.6), s7(-17, W, 2.5, 7.4, 12.0, 10.5, 10.6, dx=8.2), s7(-11.5, 13.7, 2.4, 7.4, 11.8, 10.6, 11.0, 12.0),
        s7(-10, 13.3, 2.4, 7.4, 12.0, 11.7, 11.9, 11.9, 9.5), s7(0, 13.0, 2.4, 7.4, 12.2, 12.0, 12.0, 11.8, 9.6), s7(8, 13.3, 2.4, 7.4, 13.0, 12.6, 12.6, 12.0, 9.6),
        s7(13, 14.2, 2.4, 7.6, 14.2, 13.4, 13.4, 12.6, 9.6), s7(18, 14.4, 2.6, 7.8, 14.6, 13.6, 13.9, 12.8, 9.4), s7(24, 14.1, 2.9, 8.0, 14.4, 13.8, 14.2, 12.5, 9.0),
        (28.4, [(12.2, 3.6), (12.9, 5.0), (13.2, 8.4), (12.9, 12.2), (12.0, 13.4), (8.0, 13.6), (0, 13.9)]),
        (29.4, [(11.2, 4.4), (11.7, 5.6), (11.9, 8.4), (11.7, 11.4), (11.0, 12.4), (8.0, 12.6), (0, 12.8)]),
    ]
    b = Body(m, secs, [(5, -17, 6.0), (5, 18, 6.0)])
    stripes(m, [(1.2, 4.2)], -31, 31)
    b.skin(bands=(0, 1, 2, 3))
    lids(m, b, -10, 13, bands=2)
    b.cap(-29.6)
    b.cap(29.4)
    c = Cabin(m, (-11.2, 11.8), (-2.6, 22.7), (8.6, 22.7), (22.6, 14.1), 11.9, 9.6, 12.0, 22.8, 24.3)
    w1 = [(-8.8, 13.0), (-2.2, 21.5), (7.2, 21.5), (7.2, 13.0)]
    w2 = [(8.6, 13.6), (8.6, 21.1), (15.6, 16.9), (15.6, 14.6)]
    c.frames([w1, w2])
    c.windows([w1, w2])
    c.screens(rear=False)
    # engine cover: a glass window with louvres over it
    c.across((22.6, 14.1), (8.6, 22.7), "trim", M.glass((70, 84, 96), 120), inset=0.8, out=-0.12, name="rear_window")
    for i in range(5):
        t = 0.12 + i * 0.17
        z, y = 22.6 - 14 * t, 14.1 + 8.6 * t
        x = c.x(y) - 1.4
        m.box("trim", -x, y - 0.1, z - 1.2, x, y + 0.25, z + 0.5, M.black, rot=(12, 0, 0), name="louvre")
    c.top(edge=1.6)
    c.rails([(-9.2, 12.8), (16.0, 14.0)], M.black, 0.2, name="belt_molding")
    side_seams(m, [[(-9.6, 12.2), (-9.6, 8), (-8.8, 4.0), (7.6, 4.0), (8.6, 8.0), (8.6, 13.4)], [(-23.4, 11), (-23.4, 7.2), (-29.8, 5.6)], [(24.2, 14.4), (24.2, 9.4), (29.5, 8.8)]],
               faint=[[(-10, 6.4), (8, 7.4), (12, 9.0)], [(-10, 9.8), (12, 11.2)]])
    top_seams(m, mirrored([(9.4, -11), (9.2, -22), (7.2, -27.6)]) + [[(-7.2, -27.6), (7.2, -27.6)]] + mirrored([(9.6, 21.4), (9.2, 28.4)]))
    underpin(m, W, [(5, -17, r, 6.0), (5, 18, r, 6.0)], x=12.0, width=4.4, style="ten", inner=10.4, metal=(74, 76, 82), flare=0.5, cap=(200, 40, 40), axle=9)
    # calipers
    for z in (-17, 18):
        m.pair("trim", 11.6, 5.2, z - 2.9, 12.8, 7.4, z - 1.7, M.flat((214, 40, 36), 0.02), name="caliper")
    # nose
    m.box("trim", -13.0, 2.0, -30.6, 13.0, 2.7, -26.0, M.black, name="splitter", split=13)
    m.pair("trim", 12.4, 2.6, -29.6, 12.9, 4.6, -26.6, M.black, name="splitter_fin")
    m.pair("trim", 4.4, 3.4, -29.95, 10.2, 5.8, -28.8, {"*": M.black, "north": M.mesh((10, 10, 12), (50, 52, 58), 1.0)}, name="intake")
    m.box("trim", -4.0, 3.2, -29.95, 4.0, 5.8, -28.8, {"*": M.black, "north": M.mesh((10, 10, 12), (50, 52, 58), 1.0)}, name="grille")
    for x in (-4.2, 4.2):
        m.box("body", x - 0.35, 3.0, -30.2, x + 0.35, 6.2, -29.0, M.paint, name="intake_strut")
    m.box("trim", -0.8, 6.0, -30.0, 0.8, 7.0, -29.4, M.on(M.gold, M.dots((30, 30, 32), [(0.5, 0.5)], 0.3)), name="badge")
    b.patch("trim", -28.8, -22.6, 5.9, 7.6, M.flat((26, 27, 30), 0.02), 0.08, y0b=8.6, y1b=10.6, name="headlight_housing")
    b.patch("lights", -28.6, -24.6, 6.3, 7.3, M.lens((238, 244, 252), ribs=1.0), 0.2, y0b=8.0, y1b=9.4, name="headlight")
    b.patch("lights", -28.6, -23.0, 7.4, 7.8, M.glow_white, 0.24, y0b=10.2, y1b=10.7, name="running_light")
    b.patch("lights", -24.5, -23.0, 8.0, 9.2, M.amber, 0.2, y0b=8.7, y1b=9.9, name="turn_signal", signal=1)
    for s in (-1, 1):
        m.box("trim", s * 5.4 - 2.2, 10.1, -20.8, s * 5.4 + 2.2, 10.4, -15.0, {"*": M.black, "up": M.slats((58, 60, 66), (10, 10, 12), 1.25, 0.5)}, rot=(-9, 0, 0), name="hood_vent")
        # side scoops ahead of the back wheels
        m.box("trim", s * 13.5 - 0.35, 5.4, 8.6, s * 13.5 + 0.35, 11.4, 11.6, M.void, rot=(0, s * 14, 0), name="side_intake")
        m.box("body", s * 13.7 - 0.5, 4.9, 9.4, s * 13.7 + 0.5, 5.5, 12.6, M.paint, rot=(0, s * 10, 0), name="side_blade")
        m.box("body", s * 13.7 - 0.5, 11.2, 8.8, s * 13.7 + 0.5, 11.9, 12.8, M.paint, rot=(0, s * 10, 0), name="side_blade")
    # tail
    m.box("trim", -11.6, 6.6, 29.2, 11.6, 9.6, 29.6, {"*": M.black, "south": M.mesh((12, 12, 14), (46, 48, 54), 1.0)}, name="rear_mesh")
    m.box("lights", -11.4, 10.6, 29.2, 11.4, 11.2, 29.75, M.glow_red, name="light_bar")
    m.pair("lights", 7.6, 9.9, 29.1, 11.3, 11.6, 29.7, M.red, name="taillight")
    turn_box(m, 7.8, 10.0, 29.2, 9.4, 10.5, 29.8)
    b.patch("lights", 27.0, 29.2, 10.2, 12.2, M.red, 0.18, y0b=9.9, y1b=11.6, name="taillight")
    m.box("trim", -12.0, 2.4, 27.4, 12.0, 4.4, 30.0, M.black, name="diffuser", split=12)
    for x in (-9.6, -6.0, -2.4, 2.4, 6.0, 9.6):
        m.box("trim", x - 0.2, 1.8, 27.0, x + 0.2, 4.6, 30.6, M.plastic, name="diffuser_fin")
    for x in (-5.2, -3.0, 3.0, 5.2):
        P.exhaust(m, x, 5.4, 30.0, 0.95, 2.2)
    P.plate(m, 1, 8.1, 29.95)
    # wing
    for x in (-8.2, 8.2):
        m.box("trim", x - 0.3, 13.8, 23.6, x + 0.3, 18.6, 26.2, M.black, rot=(-10, 0, 0), name="wing_strut")
    m.box("body", -13.0, 18.4, 23.0, 13.0, 18.9, 27.4, M.paint, rot=(-9, 0, 0), name="wing", split=13)
    m.box("trim", -13.0, 19.2, 26.6, 13.0, 19.5, 27.8, M.black, rot=(-28, 0, 0), name="wing_flap", split=13)
    m.pair("trim", 13.0, 16.8, 22.4, 13.4, 20.4, 28.0, M.black, name="wing_end")
    m.box("trim", -6, 13.75, 21.6, 6, 14.0, 24.6, {"*": M.black, "up": M.slats((54, 56, 62), (10, 10, 12), 1.0, 0.5)}, name="engine_vent")
    m.pair("trim", 12.6, 1.8, -10.4, 13.9, 2.9, 11.4, M.black, name="skirt", split=12)
    P.handle(m, 12.95, 9.8, 5.2, L=2.2)
    P.mirror(m, 11.6, 12.6, -6.8, 2.6, 1.6, 1.4, 1)
    P.mirror(m, -11.6, 12.6, -6.8, 2.6, 1.6, 1.4, -1)
    m.box("trim", -10.4, 11.4, -11.2, 10.4, 12.0, -9.8, {"*": M.black, "up": M.slats((40, 41, 45), (16, 16, 18), 1.0, 0.5, vertical=True)}, name="cowl")
    # inside
    alcantara = M.leather((38, 39, 44))
    red = M.leather((150, 30, 32), seam=1.25)
    interior(m, (-10.0, 12.0), 10.8, (-10.8, 12.0), (-6, 10.6, -4.8), console=(-6.6, 6.0), y=3.0, wheel_r=2.5, gauge="screen", trim=M.flat((170, 36, 36), 0.02))
    for s in (-1, 1):
        P.seat(m, s * 6, 5, 4, 7.6, high=11.5, mat=alcantara, insert=red, side=s, rake=16, base=2.0)
    m.box("trim", -10.8, 3, 11.8, 10.8, 13.4, 12.6, alcantara, name="bulkhead")
    m.box("trim", -10.4, 12.8, 12.4, 10.4, 13.6, 21.0, M.flat((60, 62, 68), 0.08), name="engine_deck")
    m.box("trim", -4.6, 13.4, 13.6, 4.6, 15.4, 19.0, M.flat((176, 34, 34), 0.05), name="engine_cover")
    for x in (-5.8, 5.8):
        m.box("trim", x - 0.8, 13.4, 13.6, x + 0.8, 15.0, 19.4, M.alu, name="intake_runner")
    door_card(m, 10.95, -9.0, 8.4, 3.4, 12.2, red)
    m.box("trim", -1.7, 20.6, -3.4, 1.7, 21.7, -3.0, {"*": M.black, "south": P.looking}, name="rearview_mirror")
    m.door = (13.2, 8.6, 0.4, 5)
    return m


def muscle_car():
    m = Model("muscle_car", "Muscle Car", [eye(-6, 6, 2), eye(6, 6, 2)])
    W = 14.0
    def s6(z, w, deck, sill=3.4, mid=8.4, sh=1.6, crown=0.4, edge=0.9):
        return (z, [(w - 0.9, sill), (w - 0.2, sill + 1.8), (w, mid), (w - 0.25, deck - sh), (w - edge, deck), (0, deck + crown)])
    secs = [
        (-29.4, [(11.4, 5.4), (12.4, 6.0), (12.8, 8.0), (12.7, 10.4), (12.2, 11.2), (0, 11.5)]),
        s6(-28.2, 13.4, 11.8, 4.6), s6(-24, 13.9, 12.0), s6(-19, W, 12.2), s6(-9.4, 13.6, 12.3), s6(-9.3, 13.6, 12.3), s6(3, 13.4, 12.3), s6(11, 13.9, 13.2, mid=9.0), s6(19, 14.4, 13.8, mid=9.4), s6(26, 14.1, 13.5, mid=9.0),
        s6(30.2, 13.4, 13.2, 4.6), (31.0, [(11.8, 5.4), (12.6, 6.2), (13.0, 9.0), (12.8, 11.8), (12.2, 12.6), (0, 12.9)]),
    ]
    b = Body(m, secs, [(5, -19, 6.1), (6, 19, 7.1)])
    stripes(m, [(1.6, 5.0)], -31, 33, 0.35)
    b.skin(bands=(0, 1, 2, 3))
    lids(m, b, -9.4, 19)
    b.cap(-29.4)
    b.cap(31.0)
    c = Cabin(m, (-9.6, 12.4), (-2.8, 23.4), (9.4, 23.4), (21.4, 13.7), 12.8, 10.4, 12.3, 23.6, 25.2)
    w1 = [(-7.4, 13.4), (-2.2, 22.2), (7.0, 22.2), (7.0, 13.4)]
    w2 = [(8.4, 13.8), (8.4, 22.0), (10.0, 21.6), (12.4, 18.6), (12.4, 13.8)]
    c.frames([w1, w2])
    c.windows([w1, w2])
    c.screens()
    c.top(edge=1.3)
    c.rails([(-7.8, 13.1), (12.8, 13.5)], M.chrome, 0.22, name="belt_molding")
    c.rails([(-7.8, 13.2), (-2.4, 22.7), (10.0, 22.7), (12.9, 18.9), (12.9, 13.6)], M.chrome, 0.18, out=0.05, name="drip_rail")
    side_seams(m, [[(-9.2, 12.4), (-9.2, 5.2), (7.6, 5.2), (8.2, 8), (8.2, 13)], [(23.8, 13.6), (23.8, 9.0)], [(-24.8, 12), (-24.8, 6)]],
               faint=[[(-28, 9.6), (-9, 9.6), (8, 9.4), (30, 10.6)], [(-13, 6.6), (12, 6.6)]])
    top_seams(m, mirrored([(12.0, -9.8), (12.0, -28.6)]) + mirrored([(11.6, 21.8), (11.6, 30.4)]) + [[(-11.6, 30.2), (11.6, 30.2)]])
    underpin(m, W, [(5, -19, 5, 6.1)], x=12.0, width=4.2, style="torq", inner=9.0, flare=0.35, cap=(206, 208, 214), axle=9)
    P.flare(m, 13.9, 6, 19, 7.1, 0.35, 0.45, 12, 196)
    P.well(m, 8.4, 13.9, 6, 19, 7.2)
    for n, s in (("wheel_rl", -1), ("wheel_rr", 1)):
        P.wheel(m, n, s * 11.9, 6, 19, 6, 5.0, "torq", STEEL, cap=(206, 208, 214))
    P.suspension(m, 6, 19, 9)
    # nose: a full-width grille between round lamps, in a chrome surround
    m.box("trim", -11.8, 6.4, -29.9, 11.8, 10.8, -29.0, {"*": M.black, "north": M.slats((66, 68, 74), (12, 12, 14), 1.0, 0.5)}, name="grille", split=12)
    for y0, y1 in ((10.7, 11.2), (6.0, 6.5)):
        m.box("trim", -12.4, y0, -30.2, 12.4, y1, -28.8, M.chrome, name="grille_surround", split=13)
    m.pair("trim", 11.9, 6.2, -30.2, 12.5, 11.0, -28.8, M.chrome, name="grille_surround")
    for s in (-1, 1):
        for x in (6.9, 10.2):
            m.ring("trim", (s * x, 8.6, -30.0), 1.3, 1.7, 0.35, 10, M.chrome, 2, "headlight_ring", "hring")
            m.panel("lights", [(s * x - 1.5, 7.1, -30.15), (s * x + 1.5, 7.1, -30.15), (s * x + 1.5, 10.1, -30.15), (s * x - 1.5, 10.1, -30.15)], round_lens(s * x, 8.6, 1.42), out=(0, 0, -1), name="headlight")
    m.box("trim", -1.6, 7.9, -30.2, 1.6, 9.3, -29.7, M.on(M.chrome, M.dots((190, 30, 30), [(0.3, 0.5), (0.7, 0.5)], 0.3)), name="badge")
    m.box("trim", -13.8, 4.0, -31.4, 13.8, 5.9, -30.0, M.chrome, name="front_bumper", split=14)
    m.pair("trim", 13.0, 4.0, -31.2, 14.3, 5.9, -27.4, M.chrome, rot=(0, -12, 0), name="front_bumper")
    m.pair("trim", 7.2, 3.4, -32.0, 8.4, 6.6, -31.2, M.chrome, name="overrider")
    m.pair("trim", 7.0, 6.2, -32.0, 8.6, 6.7, -31.0, M.rubber, name="overrider_pad")
    turn_box(m, 9.4, 3.0, -30.8, 12.0, 3.9, -30.0)
    m.box("trim", -12.4, 2.8, -30.4, 12.4, 4.0, -28.0, M.black, name="valance", split=13)
    # shaker scoop
    m.box("body", -3.8, 12.2, -24.4, 3.8, 14.2, -13.4, M.paint, rot=(1.5, 0, 0), name="scoop")
    m.box("body", -4.4, 12.0, -23.6, 4.4, 13.4, -13.0, M.paint, rot=(1.5, 0, 0), name="scoop")
    m.box("trim", -3.3, 12.7, -24.8, 3.3, 14.1, -24.2, {"*": M.black, "north": M.mesh((8, 8, 9), (40, 42, 46))}, name="scoop_mouth")
    m.pair("trim", 9.8, 12.3, -27.0, 10.4, 12.9, -26.4, M.chrome, name="hood_pin")
    m.box("trim", -11.8, 12.0, -10.4, 11.8, 12.5, -9.0, {"*": M.black, "up": M.slats((50, 52, 58), (14, 14, 16), 1.0, 0.5, vertical=True)}, name="cowl", split=12)
    # tail
    m.box("trim", -12.4, 8.4, 30.7, 12.4, 12.4, 31.35, M.black, name="tail_panel", split=13)
    for s in (-1, 1):
        for i in range(3):
            x = s * (5.4 + i * 2.6)
            m.box("trim", x - 1.2, 8.8, 31.0, x + 1.2, 12.0, 31.55, M.chrome, name="taillight_bezel")
            m.box("lights", x - 0.95, 9.1, 31.1, x + 0.95, 11.7, 31.7, M.red, name="taillight")
        P.signal(m, s, *((9.65, 9.1, 31.1, 11.55, 11.7, 31.72) if s > 0 else (-11.55, 9.1, 31.1, -9.65, 11.7, 31.72)))
    m.ring("trim", (0, 10.4, 31.5), 0, 1.5, 0.35, 8, M.chrome, 2, "fuel_cap", "cap")
    m.box("trim", -13.8, 4.2, 31.2, 13.8, 6.0, 32.5, M.chrome, name="rear_bumper", split=14)
    m.pair("trim", 13.0, 4.2, 28.4, 14.3, 6.0, 32.2, M.chrome, rot=(0, 12, 0), name="rear_bumper")
    P.plate(m, 1, 7.4, 31.95)
    for s in (-1, 1):
        P.exhaust(m, s * 9.0, 3.4, 32.0, 0.9, 2.6)
        m.rod("trim", (s * 9.0, 3.4, 31.0), (s * 7.0, 3.2, 12.0), 0.6, M.iron, "exhaust_pipe")
        m.box("trim", s * 7 - 1.6, 2.6, 2.0, s * 7 + 1.6, 4.2, 10.0, M.iron, name="muffler")
        m.box("trim", s * 14.0 - 0.3, 8.6, 8.8, s * 14.0 + 0.2, 11.6, 11.4, {"*": M.black, "east": M.slats((60, 62, 68), (10, 10, 12), 1.0, 0.4), "west": M.slats((60, 62, 68), (10, 10, 12), 1.0, 0.4)}, name="side_scoop")
    m.box("body", -13.2, 13.4, 27.4, 13.2, 14.3, 31.0, M.paint, rot=(-10, 0, 0), name="ducktail", split=14)
    m.pair("trim", 13.3, 3.6, -12.4, 13.75, 4.6, 11.4, M.chrome, name="rocker_trim", split=12)
    P.handle(m, 13.3, 10.2, 5.4, mat=M.chrome, bone="trim")
    for s in (-1, 1):
        P.mirror(m, s * 12.6, 12.6, -5.8, 2.4, 1.8, 1.4, s, shell="trim", mat=M.chrome, glow=False)
    # inside: black vinyl and wood
    vinyl = M.leather((40, 40, 43))
    interior(m, (-8.6, 13.0), 11.6, (-9.8, 13.0), (-6, 11.4, -4.6), console=(-6.0, 5.0), y=3.6, trim=M.wood())
    for s in (-1, 1):
        P.seat(m, s * 6, 6, 2, 7.8, high=11.0, mat=vinyl, insert=M.leather((52, 52, 56), seam=1.0), side=s, base=2.4)
    P.bench(m, -11.0, 11.0, 7.0, 11.0, 5.0, 6.8, vinyl, base=3.2)
    m.box("trim", -11.4, 12.6, 13.6, 11.4, 13.4, 21.4, M.carpet, name="parcel_shelf")
    door_card(m, 12.0, -8.2, 8.0, 4.0, 12.8, vinyl)
    m.box("trim", -1.8, 21.4, -3.6, 1.8, 22.5, -3.2, {"*": M.chrome, "south": P.looking}, name="rearview_mirror")
    for i, x in enumerate((-0.45, 0.45)):
        m.box("trim", x - 0.35, 18.8 - i * 0.4, -3.3, x + 0.35, 20.0 - i * 0.4, -2.7, M.cloth((240, 240, 236), (230, 60, 60), 0.35), rot=(0, 20 * (i * 2 - 1), 8), name="dice")
    m.door = (13.7, 8.4, 0.0, 4)
    return m


def round_lens(x, y, r, c=(240, 245, 252), back=(150, 156, 164)):
    """A round lamp on a flat piece facing the front or back."""
    def f(F, rgba):
        rr = np.hypot(F.x - x, F.y - y)
        k = 1.05 - 0.25 * M.smooth(0.2 * r, r, rr) + 0.05 * np.cos(F.x * 6)
        rgba[..., :3] = np.array(c, float) * k[..., None]
        rgba[rr > r * 0.86, :3] = back
        rgba[..., 3] = np.where(rr <= r, 255, 0)
    return f


def shell(m, secs, arches, hood_to, trunk_from, bands=1, caps=True):
    """A body with its lids and ends."""
    b = Body(m, secs, arches)
    b.skin(bands=tuple(range(len(secs[0][1]) - 1 - bands)))
    lids(m, b, hood_to, trunk_from, bands=bands)
    if caps:
        b.cap(secs[0][0])
        b.cap(secs[-1][0])
    return b


def house(m, c, holes, trim=M.black, belt=None, posts=(), liner=None, sunk=-0.2, tint=None, top=True, screens=True, **roof):
    """The cabin's frames, glass, black B-pillars at `posts` (z from, z to), and a moulding along the belt."""
    c.frames(holes)
    c.windows(holes, tint, out=sunk)
    y0, y1 = min(y for h in holes for _, y in h), max(y for h in holes for _, y in h)
    for a, b in posts:
        c.side([(a, y0 - 0.2), (a, y1 + 0.2), (b, y1 + 0.2), (b, y0 - 0.2)], "trim", M.flat((26, 27, 30), 0.03, edged=False), out=0.12, name="b_pillar")
    if screens:
        c.screens()
    if top:
        c.top(liner=liner, **roof)
    if belt:
        c.rails(belt, trim, 0.22, name="belt_molding")


def cowl_grille(m, x, y, z, d=1.4):
    m.box("trim", -x, y - 0.45, z - d / 2, x, y, z + d / 2, {"*": M.black, "up": M.slats((40, 41, 45), (16, 16, 18), 1.0, 0.5, vertical=True)}, name="cowl")


def looking_glass(m, z, y):
    m.box("trim", -2.0, y - 0.65, z - 0.2, 2.0, y + 0.65, z + 0.2, {"*": M.black, "south": P.looking}, rot=(-8, 0, 0), name="rearview_mirror")


def tail_lamp(m, x0, y0, x1, y1, z, bezel=None, turn=(0.0, 0.0), back=(0.0, 0.0), d=0.6):
    """A lamp cluster on both sides: red, with an amber band from turn[0] to turn[1] of its height and a white one."""
    if bezel:
        m.pair("trim", x0 - 0.3, y0 - 0.3, z - d, x1 + 0.3, y1 + 0.3, z - 0.12, bezel, name="taillight_bezel")
    m.pair("lights", x0, y0, z - d, x1, y1, z, M.red, name="taillight")
    h = y1 - y0
    if turn[1]:
        turn_box(m, x0 + 0.25, y0 + h * turn[0], z - 0.2, x1 - 0.25, y0 + h * turn[1], z + 0.1, bone="lights")
    if back[1]:
        m.pair("lights", x0 + 0.25, y0 + h * back[0], z - 0.2, x1 - 0.25, y0 + h * back[1], z + 0.1, M.reverse, name="reverse_lamp")


def hatchback():
    m = Model("hatchback", "Hatchback", [eye(-6, 7, -1), eye(6, 7, -1), eye(-6, 7, 11), eye(6, 7, 11)])
    W = 13.0
    b = shell(m, [
        (-25.2, [(9.4, 2.8), (10.4, 4.0), (10.8, 6.4), (10.7, 8.6), (10.0, 9.6), (0, 9.9)]),
        (-23.8, [(11.2, 2.7), (12.0, 4.1), (12.4, 7.4), (12.1, 10.4), (11.4, 11.4), (0, 11.8)]),
        sec(-20.5, 12.95, 12.2), sec(-15, W, 12.9), sec(-13.3, W, 13.2), sec(-13.2, W, 13.4), sec(10, W, 13.9), sec(19, W, 14.8, mid=8.6),
        (23.6, [(11.6, 3.0), (12.2, 4.6), (12.7, 8.8), (12.5, 13.6), (11.9, 15.0), (0, 15.3)]),
        (25.0, [(10.4, 3.4), (11.0, 4.8), (11.5, 8.8), (11.3, 13.4), (10.8, 14.8), (0, 15.0)]),
    ], [(5, -15, 6.1), (5, 15, 6.1)], -13.3, 19)
    c = Cabin(m, (-14.2, 13.3), (-7.6, 26.7), (17.0, 26.7), (22.4, 15.3), 12.1, 10.1, 13.6, 26.8, 28.6)
    w1 = [(-12.3, 14.4), (-7.0, 25.4), (1.4, 25.4), (1.4, 14.4)]
    w2 = [(3.0, 14.4), (3.0, 25.4), (12.0, 25.4), (12.0, 14.8)]
    w3 = [(13.4, 15.2), (13.4, 25.2), (15.6, 25.0), (18.2, 19.0), (18.2, 16.2)]
    house(m, c, [w1, w2, w3], M.black, [(-12.8, 14.1), (13.0, 14.5), (18.6, 15.9)], [(1.5, 2.9)])
    side_seams(m, [
        [(-12.4, 13.4), (-12.4, 9), (-11.4, 4.4), (2.2, 4.4), (2.2, 13.8)], [(2.2, 4.4), (8.8, 4.4), (10.2, 8.2), (12.4, 11.6), (12.4, 14)],
        [(-20.8, 12), (-20.8, 9), (-25, 8)], [(21.4, 15), (21.4, 9.4), (25.2, 9)], [(15.6, 14.4), (15.6, 11.8), (18.6, 11.8), (18.6, 14.6)]],
        faint=[[(-20, 10.4), (13, 11.2), (24, 11.8)], [(-10, 6.4), (9, 6.4)]])
    top_seams(m, mirrored([(11.0, -13.6), (11.0, -20.4), (9.0, -24.4)]) + [[(-9.0, -24.4), (9.0, -24.4)]], faint=mirrored([(6.0, -14), (4.6, -24)]), light=mirrored([(6.5, -14), (5.1, -24)]))
    end_seams(m, [[(-10.8, 15), (-10.8, 5.8), (10.8, 5.8), (10.8, 15)]], sides=1)
    underpin(m, W, [(5, -15, 5, 6.1), (5, 15, 5, 6.1)], style="five")
    # nose: a slim grille between big lamps, over a wide lower mouth
    m.box("trim", -6.6, 8.0, -25.5, 6.6, 9.6, -24.6, {"*": M.black, "north": M.slats((58, 60, 66), (14, 14, 16), 0.75, 0.4)}, name="grille")
    m.box("trim", -6.8, 9.5, -25.65, 6.8, 9.85, -24.6, M.chrome, name="grille_trim")
    m.box("trim", -1.1, 7.9, -25.9, 1.1, 9.7, -25.2, M.on(M.chrome, M.dots((180, 30, 34), [(0.5, 0.5)], 0.4)), name="badge")
    m.box("trim", -8.2, 3.6, -25.5, 8.2, 6.2, -24.4, {"*": M.black, "north": M.mesh((12, 12, 14), (52, 54, 60), 1.0)}, name="intake")
    m.box("trim", -10.6, 2.3, -25.7, 10.6, 2.9, -23.0, M.black, name="splitter")
    m.pair("trim", 8.5, 3.8, -25.4, 10.0, 5.8, -24.6, M.black, name="fog_bezel")
    m.pair("lights", 8.8, 4.2, -25.55, 9.8, 5.2, -24.8, M.headlight, name="fog_lamp")
    m.pair("trim", 7.0, 7.4, -25.45, 10.7, 9.7, -24.6, M.flat((40, 42, 47), 0.02), name="headlight_housing")
    m.pair("lights", 7.2, 7.6, -25.62, 9.1, 9.4, -24.9, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
    m.pair("lights", 9.25, 7.6, -25.58, 10.5, 9.2, -24.9, M.lens((226, 234, 244), ribs=0.5), name="headlight")
    b.patch("trim", -25.1, -20.8, 7.4, 9.5, M.flat((40, 42, 47), 0.02), 0.08, y0b=8.8, y1b=11.4, name="headlight_housing")
    b.patch("lights", -25.0, -23.4, 7.7, 9.3, M.lens((232, 239, 247), ribs=0.5), 0.2, y0b=8.3, y1b=10.3, name="headlight")
    b.patch("lights", -23.3, -21.1, 8.4, 10.4, M.amber, 0.2, y0b=9.0, y1b=11.1, name="turn_signal", signal=1)
    P.plate(m, 0, 4.9, -25.8)
    cowl_grille(m, 11.0, 13.4, -13.9)
    # tail: tall lamps up the pillars, a wiper, a roof spoiler
    m.pair("lights", 8.9, 9.8, 24.4, 11.1, 14.6, 25.4, M.red, name="taillight")
    turn_box(m, 9.1, 11.6, 24.9, 10.9, 12.8, 25.5, bone="lights")
    m.pair("lights", 9.1, 10.2, 24.9, 10.9, 11.3, 25.5, M.reverse, name="reverse_lamp")
    b.patch("lights", 22.0, 24.9, 10.0, 14.6, M.red, 0.18, y0b=9.8, y1b=14.4, name="taillight")
    m.box("trim", -10.4, 2.6, 24.0, 10.4, 5.2, 25.5, M.black, name="diffuser")
    m.pair("trim", 8.2, 3.6, 25.1, 10.0, 4.2, 25.65, M.red, name="reflector")
    P.exhaust(m, -7.0, 3.6, 25.6, 0.8, 2.2)
    P.plate(m, 1, 9.0, 25.3)
    m.box("trim", -3.4, 11.0, 24.9, 3.4, 11.7, 25.5, M.black, name="hatch_handle")
    m.box("trim", -0.8, 12.6, 24.9, 0.8, 13.8, 25.4, M.chrome, name="badge")
    m.rod("trim", (0.0, 15.8, 22.7), (6.4, 17.0, 22.2), 0.2, M.black, "rear_wiper")
    m.box("trim", -0.6, 15.2, 22.3, 0.6, 16.2, 23.2, M.black, name="wiper_hub")
    m.box("body", -9.7, 26.9, 15.6, 9.7, 27.8, 20.2, M.paint_edged, rot=(5, 0, 0), name="roof_spoiler")
    m.box("lights", -2.4, 26.6, 19.6, 2.4, 27.1, 20.3, M.glow_red, name="third_brake_light")
    # sides and roof
    P.handle(m, 12.85, 11.0, 0.0)
    P.handle(m, 12.85, 11.4, 10.2)
    m.pair("trim", 12.55, 2.4, -8.6, 13.15, 3.5, 8.6, M.black, name="skirt")
    b.patch("trim", -8.8, 8.8, 6.4, 6.9, M.black, 0.12, name="side_molding")
    for s in (-1, 1):
        P.mirror(m, s * 12.0, 13.8, -10.9, side=s)
        m.box("trim", s * 8.4 - 0.4, 28.4, -5.0, s * 8.4 + 0.4, 29.3, 14.6, M.black, name="roof_rail", split=12)
    m.box("body", -0.5, 28.5, 12.0, 0.5, 29.2, 14.4, M.paint, name="antenna")
    m.rod("trim", (0, 29.0, 13.6), (0, 32.6, 16.4), 0.13, M.black, "antenna")
    # inside
    fabric = M.cloth((62, 66, 74), (82, 100, 88), 0.6)
    interior(m, (-11.6, 15.4), 10.9, (-13.4, 14.8), (-6, 13.4, -7.6), console=(-8.8, 4.0))
    for s in (-1, 1):
        P.seat(m, s * 6, 7, -1, 7.6, side=s, insert=fabric)
    P.bench(m, -10.4, 10.4, 7, 11, high=11.5, heads=(-6.2, 6.2), insert=fabric)
    m.box("trim", -10.9, 4.0, 15.4, 10.9, 4.8, 24.0, M.carpet, name="boot_floor")
    m.box("trim", -10.8, 14.6, 15.8, 10.8, 15.3, 22.2, M.carpet, name="parcel_shelf")
    for z0, z1 in ((-11.2, 1.4), (3.0, 12.0)):
        door_card(m, 10.95, z0, z1, 4.6, 14.0)
    looking_glass(m, -8.2, 25.2)
    m.door = (13.1, 9.2, -4.6, 5)
    return m


def city_ev():
    m = Model("city_ev", "City EV", [eye(-6, 7, 1), eye(6, 7, 1)])
    W = 12.6
    b = shell(m, [
        (-22.0, [(8.6, 3.0), (9.6, 4.2), (10.2, 7.4), (10.0, 10.4), (9.2, 11.6), (0, 12.0)]),
        (-20.6, [(10.6, 2.8), (11.4, 4.2), (11.9, 8.0), (11.6, 11.8), (10.8, 12.9), (0, 13.3)]),
        sec(-17, 12.5, 13.6), sec(-12.3, W, 14.2), sec(-12.2, W, 14.0), sec(8, W, 14.4), sec(14, W, 15.0, mid=8.8), sec(18.4, 12.4, 15.4),
        (20.8, [(10.6, 3.2), (11.4, 4.8), (11.9, 9.0), (11.6, 14.0), (10.9, 15.4), (0, 15.8)]),
        (22.0, [(9.2, 3.6), (10.0, 5.0), (10.6, 9.0), (10.3, 13.6), (9.6, 14.8), (0, 15.2)]),
    ], [(5, -14, 6.0), (5, 14, 6.0)], -12.3, 14)
    c = Cabin(m, (-13.4, 14.1), (-6.6, 26.8), (14.8, 26.8), (19.4, 15.8), 11.7, 9.8, 14.0, 26.9, 28.4)
    w1 = [(-11.4, 15.0), (-5.8, 25.6), (5.4, 25.6), (5.4, 15.0)]
    w2 = [(7.0, 15.2), (7.0, 25.6), (12.6, 25.6), (15.4, 19.4), (15.4, 16.0)]
    house(m, c, [w1, w2], M.black, [(-11.8, 14.7), (15.8, 15.6)], top=False)
    c.top(mat=M.flat((30, 31, 35), 0.04, 0.35), bone="trim")
    # the roof floats: its pillars are black
    c.side([(5.5, 14.8), (5.5, 25.8), (6.9, 25.8), (6.9, 14.8)], "trim", M.flat((26, 27, 30), 0.03, edged=False), out=0.12, name="b_pillar")
    c.rails([(-6.4, 26.6), (14.6, 26.6)], M.flat((30, 31, 35), 0.04, edged=False), 0.45, out=0.02, name="roof_edge")
    for s in (-1, 1):
        m.box("trim", s * 7.6 - 0.35, 28.2, -4, s * 7.6 + 0.35, 28.8, 12.4, M.plastic, name="roof_rib", split=12)
    side_seams(m, [[(-10.6, 14.2), (-10.6, 9), (-9.8, 4.4), (5.0, 4.4), (6.2, 7.6), (6.2, 14.4)], [(-18.4, 13.4), (-18.4, 8.4), (-22, 7.6)], [(18.2, 15.4), (18.2, 9.4), (22, 8.8)],
                   [(-17.0, 11.0), (-17.0, 13.0)]],
               faint=[[(-18, 10.6), (6, 11.4), (20, 12.2)], [(-9, 6.0), (5, 6.0)]])
    top_seams(m, mirrored([(10.6, -12.6), (10.6, -17.4), (8.4, -21.0)]) + [[(-8.4, -21.0), (8.4, -21.0)]])
    end_seams(m, [[(-9.8, 15.4), (-9.8, 5.8), (9.8, 5.8), (9.8, 15.4)]], sides=1)
    underpin(m, W, [(5, -14, 5, 6.0), (5, 14, 5, 6.0)], x=10.9, style="aero", inner=8.2, metal=(206, 210, 216), cap=(80, 190, 240), axle=8.2)
    # a friendly face: round lamps in a dark band, no grille
    m.box("trim", -9.6, 7.0, -22.35, 9.6, 10.6, -21.4, M.flat((22, 23, 27), 0.02), name="face_panel", split=12)
    for s in (-1, 1):
        m.ring("lights", (s * 7.2, 8.8, -22.4), 1.25, 1.65, 0.25, 10, M.glow_white, 2, "running_light", "ring")
        m.panel("lights", [(s * 7.2 - 1.3, 7.5, -22.5), (s * 7.2 + 1.3, 7.5, -22.5), (s * 7.2 + 1.3, 10.1, -22.5), (s * 7.2 - 1.3, 10.1, -22.5)], round_lens(s * 7.2, 8.8, 1.2, back=(24, 25, 29)), out=(0, 0, -1), name="headlight")
    m.box("lights", -5.2, 8.6, -22.45, 5.2, 8.95, -22.2, M.flat((86, 200, 248), 0.0, edged=False), name="light_line")
    m.box("trim", -1.3, 7.9, -22.6, 1.3, 9.7, -22.2, M.on(M.chrome, M.label("E", (40, 140, 210), None, bold=True)), name="badge")
    turn_box(m, 8.9, 6.0, -21.95, 10.0, 6.8, -21.2)
    m.box("trim", -7.4, 3.6, -22.3, 7.4, 5.6, -21.2, {"*": M.black, "north": M.slats((52, 54, 60), (14, 14, 16), 1.0, 0.45, vertical=True)}, name="intake")
    m.box("trim", -9.6, 2.4, -22.4, 9.6, 3.1, -19.8, M.black, name="splitter")
    P.plate(m, 0, 4.7, -22.55)
    cowl_grille(m, 10.6, 14.2, -13.1)
    # tail
    m.box("lights", -9.4, 11.9, 21.6, 9.4, 12.5, 22.4, M.glow_red, name="light_bar")
    for s in (-1, 1):
        m.ring("lights", (s * 8.0, 10.6, 22.1), 0.0, 1.5, 0.3, 10, M.red, 2, "taillight", "rring")
    turn_box(m, 5.2, 10.2, 21.7, 6.3, 11.2, 22.4, bone="lights")
    m.pair("lights", 7.5, 10.1, 22.2, 8.5, 11.1, 22.55, M.reverse, name="reverse_lamp")
    m.box("trim", -9.4, 2.8, 21.0, 9.4, 5.0, 22.6, M.black, name="diffuser")
    m.pair("trim", 7.0, 3.6, 22.3, 8.8, 4.2, 22.75, M.red, name="reflector")
    P.plate(m, 1, 8.2, 22.3)
    m.box("trim", -9.2, 26.6, 13.6, 9.2, 27.3, 17.4, M.flat((30, 31, 35), 0.04, 0.35), rot=(6, 0, 0), name="roof_spoiler")
    m.box("lights", -2.2, 26.2, 16.9, 2.2, 26.7, 17.5, M.glow_red, name="third_brake_light")
    # charging port on the front wing, driver's side, and the sides
    b.patch("trim", -17.8, -15.4, 10.4, 12.4, M.flat((34, 36, 41), 0.02), 0.1, sides=(-1,), name="charge_port")
    P.handle(m, 12.45, 11.2, 4.0, mat=M.black, bone="trim")
    m.pair("trim", 12.1, 2.4, -7.6, 12.8, 3.6, 7.6, M.black, name="skirt")
    b.patch("trim", -8.0, 8.0, 3.6, 4.4, M.flat((86, 200, 248), 0.02), 0.1, name="accent_line")
    for s in (-1, 1):
        P.mirror(m, s * 11.6, 14.4, -9.9, 2.4, 1.8, 1.3, s, shell="trim", mat=M.black)
    # inside: pale, simple, one big screen
    pale = M.leather((206, 208, 212))
    interior(m, (-10.4, 9.6), 10.6, (-12.4, 14.8), (-6, 13.4, -6.0), y=4.0, gauge="screen", tone=M.flat((196, 199, 204), 0.04), trim=M.flat((86, 200, 248), 0.02))
    m.box("lights", -3.2, 13.6, -9.2, 3.2, 17.6, -8.8, {"*": M.plastic, "south": P.screen("map")}, rot=(-8, 0, 0), name="big_screen")
    for s in (-1, 1):
        P.seat(m, s * 5.8, 7, 1, 7.4, side=s, mat=pale, insert=M.leather((86, 176, 214), seam=1.0))
    m.box("trim", -10.6, 4.0, 9.4, 10.6, 14.8, 20.4, M.carpet, name="boot")
    door_card(m, 10.65, -10.2, 5.6, 4.6, 14.4, pale)
    looking_glass(m, -7.4, 25.4)
    m.door = (12.7, 9.0, -2.4, 5)
    return m


def electric_sedan():
    m = Model("electric_sedan", "Electric Sedan", [eye(-6, 7, -2), eye(6, 7, -2), eye(-6, 7, 10), eye(6, 7, 10)])
    W = 13.0
    b = shell(m, [
        (-30.2, [(8.8, 3.0), (9.8, 4.2), (10.2, 6.0), (9.9, 7.6), (9.0, 8.4), (0, 8.8)]),
        (-28.2, [(11.2, 2.7), (12.0, 4.0), (12.3, 6.8), (11.9, 9.2), (10.9, 10.2), (0, 10.7)]),
        sec(-24, 12.95, 11.4, sill=2.4), sec(-19, W, 12.1, sill=2.4), sec(-14.3, W, 12.8, sill=2.4), sec(-14.2, W, 12.7, sill=2.4), sec(4, W, 13.2, sill=2.4), sec(14, W, 14.2, sill=2.4), sec(23, 13.0, 15.0, sill=2.6, mid=8.8),
        (28.8, [(11.0, 3.2), (11.8, 5.0), (12.2, 9.0), (11.8, 13.6), (11.0, 14.8), (0, 15.4)]),
        (30.0, [(9.6, 3.8), (10.4, 5.2), (10.9, 9.0), (10.5, 13.2), (9.8, 14.4), (0, 15.0)]),
    ], [(5, -19, 6.0), (5, 19, 6.0)], -14.3, 23)
    c = Cabin(m, (-15.4, 12.8), (-5.0, 26.2), (9.6, 26.2), (24.6, 15.3), 12.1, 9.8, 13.0, 26.3, 27.8)
    w1 = [(-12.6, 13.9), (-4.4, 24.9), (2.4, 24.9), (2.4, 13.9)]
    w2 = [(3.8, 14.0), (3.8, 24.9), (9.0, 24.9), (14.6, 21.0), (17.2, 16.4), (17.2, 15.2)]
    house(m, c, [w1, w2], M.black, [(-13.2, 13.6), (3.0, 13.6), (17.8, 14.9)], [(2.5, 3.7)], hole=(7.6, -3.2, 8.2), ends=1.6)
    side_seams(m, [[(-12.6, 13), (-12.6, 9), (-11.8, 4.2), (3.2, 4.2), (3.2, 13.6)], [(3.2, 4.2), (12.2, 4.2), (13.4, 8.4), (15.4, 11.6), (15.4, 14.4)],
                   [(-24.8, 11.4), (-24.8, 8), (-30, 6.8)], [(25.2, 15), (25.2, 10.2), (30, 9.8)]],
               faint=[[(-25, 9.4), (-12, 10.2), (16, 11.2), (29, 11.8)], [(-11, 5.8), (12, 6.4)]])
    top_seams(m, mirrored([(10.9, -14.6), (10.9, -24.2), (8.4, -29)]) + [[(-8.4, -29), (8.4, -29)]] + mirrored([(10.4, 24.8), (10.0, 29.2)]), faint=mirrored([(5.6, -15), (3.6, -28)]), light=mirrored([(6.1, -15), (4.1, -28)]))
    underpin(m, W, [(5, -19, 5, 6.0), (5, 19, 5, 6.0)], style="aero", metal=(52, 54, 60), cap=(190, 194, 202), flare=0.35)
    # nose: smooth, with slim lamps joined by a light line
    m.pair("trim", 5.4, 7.2, -30.4, 9.6, 8.3, -29.6, M.flat((30, 32, 37), 0.02), name="headlight_housing")
    m.pair("lights", 5.6, 7.35, -30.6, 7.4, 8.1, -29.9, M.lens((240, 246, 255), core=(255, 255, 255)), name="headlight")
    m.pair("lights", 7.55, 7.35, -30.55, 9.4, 8.1, -29.9, M.lens((236, 242, 252), ribs=0.5), name="headlight")
    m.box("lights", -5.4, 8.0, -30.5, 5.4, 8.3, -30.0, M.glow_white, name="light_line")
    b.patch("trim", -30.0, -25.4, 7.1, 8.3, M.flat((30, 32, 37), 0.02), 0.08, y0b=9.0, y1b=10.4, name="headlight_housing")
    b.patch("lights", -29.9, -27.4, 7.3, 8.1, M.lens((236, 242, 250), ribs=0.5), 0.2, y0b=8.2, y1b=9.2, name="headlight")
    b.patch("lights", -27.2, -25.7, 8.3, 9.3, M.amber, 0.2, y0b=9.0, y1b=10.1, name="turn_signal", signal=1)
    m.box("trim", -0.9, 5.6, -30.7, 0.9, 7.2, -30.0, M.on(M.chrome, M.label("E", (60, 64, 72), None, bold=True)), name="badge")
    m.box("trim", -7.8, 3.2, -30.5, 7.8, 4.6, -29.4, {"*": M.black, "north": M.slats((50, 52, 58), (12, 12, 14), 0.75, 0.4)}, name="intake")
    m.pair("trim", 8.4, 3.6, -30.2, 9.4, 6.0, -29.2, M.void, name="air_curtain")
    m.box("trim", -10.2, 2.2, -30.7, 10.2, 2.8, -27.6, M.black, name="splitter")
    P.plate(m, 0, 4.1, -30.75, h=2.6)
    cowl_grille(m, 11.0, 12.9, -14.9)
    # tail: one long lamp, a lip and a diffuser
    m.box("lights", -10.2, 11.4, 29.4, 10.2, 12.2, 30.35, M.red, name="light_bar", split=11)
    m.box("lights", -10.0, 11.7, 29.6, 10.0, 11.9, 30.45, M.glow_red, name="light_bar_core", split=11)
    b.patch("lights", 26.0, 29.9, 11.4, 12.3, M.red, 0.18, y0b=11.4, y1b=12.2, name="taillight")
    turn_box(m, 7.4, 10.4, 29.8, 9.8, 11.2, 30.3, bone="lights")
    m.pair("lights", 5.2, 10.4, 29.8, 7.2, 11.2, 30.3, M.reverse, name="reverse_lamp")
    m.box("trim", -10.0, 2.8, 28.8, 10.0, 5.4, 30.4, M.black, name="diffuser")
    for x in (-6.6, -4.0, 4.0, 6.6):
        m.box("trim", x - 0.2, 2.2, 28.4, x + 0.2, 4.8, 30.8, M.plastic, name="diffuser_fin")
    m.pair("trim", 8.2, 5.8, 29.8, 9.8, 6.3, 30.35, M.red, name="reflector")
    P.plate(m, 1, 8.6, 30.3)
    m.box("trim", -3.4, 13.0, 30.0, 3.4, 13.6, 30.4, M.on(M.flat((40, 42, 47), 0.02), M.label("ELECTRIC", (214, 218, 224), None)), name="badge")
    m.box("body", -9.8, 14.9, 27.4, 9.8, 15.6, 30.2, M.paint_edged, rot=(-14, 0, 0), name="lip_spoiler")
    # charge port, flush handles, mirrors
    b.patch("trim", 24.0, 26.0, 12.6, 14.0, M.flat((34, 36, 41), 0.02), 0.06, sides=(-1,), name="charge_port")
    for z in (0.2, 12.4):
        P.handle(m, 12.85, 10.6 + z * 0.04, z, mat=M.chrome, bone="trim")
    m.pair("trim", 12.5, 2.2, -12.4, 13.15, 3.3, 12.4, M.black, name="skirt", split=13)
    c.rails([(-12.6, 14.0), (-4.8, 25.2), (9.4, 25.2)], M.chrome, 0.16, out=0.05, name="window_trim")
    for s in (-1, 1):
        P.mirror(m, s * 12.0, 13.2, -10.8, 2.6, 1.7, 1.3, s)
    # inside
    white = M.leather((226, 226, 224))
    interior(m, (-13.0, 14.8), 10.9, (-14.2, 14.2), (-6, 12.8, -8.2), console=(-9.5, 3.0), gauge="screen", tone=M.flat((62, 64, 70), 0.04), trim=M.wood())
    m.box("lights", -3.6, 13.0, -10.6, 3.6, 17.2, -10.2, {"*": M.plastic, "south": P.screen("map")}, rot=(-6, 0, 0), name="big_screen")
    for s in (-1, 1):
        P.seat(m, s * 6, 7, -2, 7.6, side=s, mat=white, insert=M.leather((206, 206, 206), seam=1.0))
    P.bench(m, -10.4, 10.4, 7, 10, high=11.0, heads=(-6.2, 6.2), mat=white, insert=M.leather((206, 206, 206), seam=1.0))
    m.box("trim", -10.9, 13.6, 14.6, 10.9, 14.6, 24.0, M.carpet, name="parcel_shelf")
    for z0, z1 in ((-12.0, 2.4), (3.8, 14.6)):
        door_card(m, 10.95, z0, z1, 4.6, 13.5, white)
    looking_glass(m, -5.6, 24.6)
    m.door = (13.1, 9.0, -4.8, 5)
    return m


def minivan():
    m = Model("minivan", "Minivan", [eye(x, 10, z) for x in (-6, 6) for z in (-12, 1, 15)])
    W = 14.0
    b = shell(m, [
        (-33.4, [(9.6, 3.4), (10.8, 4.8), (11.3, 8.0), (11.0, 11.0), (10.2, 12.0), (0, 12.4)]),
        (-31.6, [(12.0, 3.2), (12.9, 4.8), (13.3, 8.8), (12.9, 12.6), (12.0, 13.8), (0, 14.3)]),
        sec(-27, 13.9, 14.8, sill=3.2, mid=9.4), sec(-22.3, W, 16.0, sill=3.0, mid=9.4), sec(-22.2, W, 16.2, sill=3.0, mid=9.4), sec(0, W, 16.6, sill=3.0, mid=9.4), sec(24, W, 17.2, sill=3.0, mid=9.6), sec(30.5, 13.8, 17.6, sill=3.2, mid=9.8),
        (33.0, [(12.4, 3.6), (13.1, 5.4), (13.5, 10.0), (13.3, 16.2), (12.6, 17.6), (0, 18.0)]),
        (34.2, [(11.4, 4.0), (12.1, 5.6), (12.6, 10.0), (12.4, 15.8), (11.7, 17.4), (0, 17.6)]),
    ], [(6, -21, 7.0), (6, 21, 7.0)], -22.3, 24)
    c = Cabin(m, (-24.4, 16.0), (-13.4, 32.8), (27.8, 32.8), (32.0, 18.0), 13.1, 11.2, 16.4, 32.9, 34.6)
    w1 = [(-20.8, 17.4), (-12.2, 31.2), (-5.4, 31.2), (-5.4, 17.4)]
    w2 = [(-3.8, 17.4), (-3.8, 31.2), (9.2, 31.2), (9.2, 17.6)]
    w3 = [(10.8, 17.8), (10.8, 31.2), (25.6, 31.2), (28.6, 20.4), (28.6, 18.6)]
    house(m, c, [w1, w2, w3], M.chrome, [(-21.4, 17.0), (9.2, 17.2), (29.0, 18.2)], [(-5.3, -3.9), (9.3, 10.7)])
    # where the quarter windows part
    c.side([(-15.2, 17.2), (-15.2, 27.2), (-14.4, 28.4), (-14.4, 17.2)], "body", M.paint, out=0.02, name="quarter_post")
    side_seams(m, [[(-19.6, 16.4), (-19.6, 11), (-13.2, 5.0), (-4.6, 5.0), (-4.6, 16.6)], [(-4.6, 5.0), (12.8, 5.0), (13.0, 9.0), (10.0, 13.0), (10.0, 17)],
                   [(-27.6, 14.6), (-27.6, 10.6), (-33, 9.4)], [(29.4, 17.8), (29.4, 11), (34, 10.6)], [(-25.4, 11.8), (-25.4, 14.2)]],
               faint=[[(-27, 12.0), (10, 12.8), (32, 13.6)], [(-13, 6.8), (13, 6.8)]])
    # the sliding door's track
    b.patch("trim", 10.4, 28.6, 14.4, 14.9, M.black, 0.06, name="door_track")
    top_seams(m, mirrored([(11.8, -22.6), (11.8, -27.4), (9.6, -32.4)]) + [[(-9.6, -32.4), (9.6, -32.4)]], faint=mirrored([(6.6, -23), (5.0, -32)]), light=mirrored([(7.1, -23), (5.5, -32)]))
    end_seams(m, [[(-11.8, 17.6), (-11.8, 6.6), (11.8, 6.6), (11.8, 17.6)]], sides=1)
    underpin(m, W, [(6, -21, 6, 7.0), (6, 21, 6, 7.0)], x=12.1, width=3.9, style="seven", inner=9.2, axle=9)
    # nose
    m.box("trim", -6.6, 9.4, -33.8, 6.6, 12.0, -32.8, {"*": M.black, "north": M.slats((150, 154, 162), (18, 18, 20), 0.75, 0.35)}, name="grille")
    m.box("trim", -7.0, 11.9, -34.0, 7.0, 12.4, -32.8, M.chrome, name="grille_trim")
    m.box("trim", -6.8, 9.0, -33.95, 6.8, 9.45, -32.8, M.chrome, name="grille_trim")
    m.box("trim", -1.2, 9.8, -34.15, 1.2, 11.8, -33.4, M.on(M.chrome, M.dots((60, 90, 150), [(0.5, 0.5)], 0.4)), name="badge")
    m.box("trim", -8.0, 4.4, -33.8, 8.0, 7.6, -32.6, {"*": M.black, "north": M.mesh((14, 14, 16), (54, 56, 62), 1.0)}, name="intake")
    m.box("trim", -11.4, 2.8, -34.0, 11.4, 3.6, -30.6, M.black, name="splitter")
    m.pair("trim", 8.6, 4.8, -33.7, 10.4, 7.0, -32.8, M.black, name="fog_bezel")
    m.pair("lights", 8.9, 5.2, -33.85, 10.1, 6.4, -33.0, M.headlight, name="fog_lamp")
    m.pair("trim", 7.1, 9.0, -33.7, 11.1, 12.0, -32.8, M.flat((44, 46, 52), 0.02), name="headlight_housing")
    m.pair("lights", 7.3, 9.2, -33.9, 9.3, 11.5, -33.1, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
    m.pair("lights", 9.45, 9.2, -33.85, 10.9, 11.2, -33.1, M.lens((228, 235, 245), ribs=0.5), name="headlight")
    b.patch("trim", -33.3, -27.6, 9.0, 11.9, M.flat((44, 46, 52), 0.02), 0.08, y0b=10.8, y1b=13.8, name="headlight_housing")
    b.patch("lights", -33.2, -30.6, 9.3, 11.6, M.lens((232, 239, 247), ribs=0.5), 0.2, y0b=10.0, y1b=12.5, name="headlight")
    b.patch("lights", -30.4, -28.0, 10.3, 12.6, M.amber, 0.2, y0b=10.9, y1b=13.4, name="turn_signal", signal=1)
    P.plate(m, 0, 6.0, -34.05)
    cowl_grille(m, 12.0, 16.3, -23.4)
    # tail: lamps up the corners, a big window over the gate
    tail_lamp(m, 10.0, 11.4, 12.2, 17.2, 34.7, turn=(0.42, 0.68), back=(0.05, 0.34), d=0.9)
    b.patch("lights", 30.8, 34.1, 11.6, 17.0, M.red, 0.18, y0b=11.4, y1b=16.8, name="taillight")
    m.box("trim", -7.0, 13.6, 34.2, 7.0, 14.3, 34.75, M.chrome, name="gate_trim")
    m.box("trim", -11.8, 3.0, 33.0, 11.8, 6.0, 34.9, M.black, name="rear_bumper")
    m.box("trim", -9.0, 6.0, 33.4, 9.0, 6.3, 34.8, M.tread_plate(), name="step_pad")
    m.pair("trim", 9.0, 4.2, 34.6, 11.0, 4.9, 35.05, M.red, name="reflector")
    P.exhaust(m, -8.6, 3.4, 35.0, 0.8, 2.2)
    P.plate(m, 1, 11.4, 34.5)
    m.rod("trim", (0.4, 18.6, 32.3), (7.4, 20.6, 31.8), 0.2, M.black, "rear_wiper")
    m.box("trim", -0.5, 17.9, 31.9, 0.9, 19.0, 32.9, M.black, name="wiper_hub")
    m.box("body", -10.6, 33.0, 26.6, 10.6, 33.8, 30.8, M.paint_edged, rot=(6, 0, 0), name="roof_spoiler")
    m.box("lights", -2.6, 32.6, 30.2, 2.6, 33.1, 30.9, M.glow_red, name="third_brake_light")
    for s in (-1, 1):
        for z in (-9.0, 6.0, 21.0):
            m.box("trim", s * 9.0 - 0.5, 34.0, z - 0.8, s * 9.0 + 0.5, 35.2, z + 0.8, M.black, name="rail_foot")
        m.box("trim", s * 9.0 - 0.35, 35.0, -10.0, s * 9.0 + 0.35, 35.6, 23.0, M.alu, name="roof_rail", split=12)
        P.mirror(m, s * 13.0, 16.6, -18.4, 3.2, 2.4, 1.6, s)
    P.handle(m, 13.75, 13.2, -7.2)
    P.handle(m, 13.75, 13.2, -2.6)
    m.pair("trim", 13.4, 2.6, -13.4, 14.1, 3.8, 13.4, M.black, name="skirt", split=14)
    # inside
    grey = M.cloth((92, 96, 104), (108, 112, 120), 0.6)
    interior(m, (-19.6, 27.0), 11.9, (-23.0, 18.2), (-6, 16.8, -18.6), y=6.0, console=(-19.4, -8.0))
    for s in (-1, 1):
        P.seat(m, s * 6, 10, -12, 7.8, side=s, insert=grey)
        P.seat(m, s * 6, 10, 1, 7.8, side=s, insert=grey)
        m.box("trim", s * 2.0 - 0.45, 14.4, -14.0, s * 2.0 + 0.45, 15.1, -8.4, M.leather((62, 63, 69)), name="armrest")
    P.bench(m, -11.0, 11.0, 10, 15, high=12.0, heads=(-6.4, 6.4), insert=grey)
    m.box("trim", -11.9, 6.0, 26.4, 11.9, 6.6, 33.0, M.carpet, name="boot_floor")
    for z0, z1 in ((-19.0, -5.6), (-3.8, 9.4), (10.8, 27.0)):
        door_card(m, 11.95, z0, z1, 6.4, 16.8, arm=z0 < 10)
    m.box("trim", -5.0, 30.0, -4.0, 5.0, 32.2, 1.6, {"*": M.flat((120, 120, 122), 0.04), "south": P.screen("map")}, name="overhead_screen")
    looking_glass(m, -14.0, 31.2)
    m.door = (14.0, 11.2, -9.6, 5.5)
    return m


def convertible():
    m = Model("convertible", "Convertible", [eye(-6, 6, 3), eye(6, 6, 3)])
    W = 13.0
    def s7(z, w, sill, waist, peak, dip, mid, px=11.0, dx=8.4, tuck=1.2):
        return (z, [(w - tuck, sill), (w - 0.2, sill + 1.6), (w, waist), (px + 0.9, peak - 1.2), (px - 0.4, peak), (dx, dip), (0, mid)])
    b = Body(m, [
        (-28.6, [(7.4, 3.6), (8.6, 4.6), (9.2, 6.6), (8.8, 8.8), (8.0, 9.6), (6.0, 9.5), (0, 9.4)]),
        (-26.6, [(10.2, 3.2), (11.2, 4.6), (11.6, 7.2), (11.2, 10.0), (10.2, 11.0), (7.4, 10.4), (0, 10.6)]),
        s7(-23, 12.8, 2.9, 7.4, 12.0, 11.0, 11.6), s7(-17, W, 2.8, 7.6, 12.8, 11.8, 12.4), s7(-9.0, 12.8, 2.8, 7.6, 12.6, 12.4, 12.9), s7(-8.9, 12.8, 2.8, 7.6, 12.6, 12.4, 12.8), s7(2, 12.7, 2.8, 7.6, 12.0, 12.0, 12.0),
        s7(9.0, 12.8, 2.8, 7.6, 12.4, 12.2, 12.3), s7(17, W, 2.8, 7.8, 13.2, 12.6, 13.0), s7(23.5, 12.7, 3.0, 7.6, 12.6, 11.8, 12.2),
        (27.4, [(10.0, 3.4), (10.9, 4.8), (11.3, 7.4), (10.8, 10.4), (9.9, 11.4), (7.2, 10.9), (0, 11.2)]),
        (28.8, [(8.4, 4.0), (9.3, 5.0), (9.8, 7.0), (9.3, 9.2), (8.4, 10.0), (6.4, 9.9), (0, 10.0)]),
    ], [(5, -17, 6.1), (5, 17, 6.1)])
    b.skin(bands=(0, 1, 2, 3))
    lids(m, b, -9.0, 9.0, bands=2)
    b.cap(-28.6)
    b.cap(28.8)
    side_seams(m, [[(-7.4, 12.6), (-7.4, 7), (-6.6, 4.2), (7.2, 4.2), (8.2, 7.0), (8.2, 12.4)]], faint=[[(-28, 7.6), (-12, 9.4), (12, 9.4), (28, 7.4)], [(-7, 5.8), (7, 5.8)]])
    top_seams(m, mirrored([(8.2, -10), (8.0, -23), (6.0, -27.4)]) + [[(-6, -27.4), (6, -27.4)]] + mirrored([(8.0, 15), (7.0, 26.6)]) + [[(-7, 26.6), (7, 26.6)], [(-8, 15), (8, 15)]], light=[[(0, -10), (0, -28)]])
    underpin(m, W, [(5, -17, 5, 6.1), (5, 17, 5, 6.1)], style="mesh", inner=9.6, metal=(206, 208, 214), cap=(222, 224, 230), flare=0.4)
    # nose: round lamps in chrome rings, an oval grille, split chrome bumpers
    m.box("trim", -5.2, 5.0, -29.0, 5.2, 7.8, -28.0, {"*": M.black, "north": M.slats((168, 172, 180), (18, 18, 20), 0.9, 0.35, vertical=True)}, name="grille")
    m.box("trim", -4.6, 7.7, -29.25, 4.6, 8.2, -28.2, M.chrome, name="grille_surround")
    m.box("trim", -4.6, 4.6, -29.25, 4.6, 5.1, -28.2, M.chrome, name="grille_surround")
    for s in (-1, 1):
        m.box("trim", s * 5.1 - 0.25, 5.0, -29.25, s * 5.1 + 0.25, 7.8, -28.2, M.chrome, rot=(0, 0, 0), name="grille_surround")
        m.ring("body", (s * 9.4, 9.4, -26.6), 1.5, 2.1, 1.5, 10, M.paint, 2, "headlight_pod", "pod")
        m.ring("trim", (s * 9.4, 9.4, -28.2), 1.5, 1.95, 0.3, 10, M.chrome, 2, "headlight_ring", "hring")
        m.panel("lights", [(s * 9.4 - 1.6, 7.8, -28.2), (s * 9.4 + 1.6, 7.8, -28.2), (s * 9.4 + 1.6, 11.0, -28.2), (s * 9.4 - 1.6, 11.0, -28.2)], round_lens(s * 9.4, 9.4, 1.6), out=(0, 0, -1), name="headlight")
        m.box("trim", s * 7.4 - 3.2, 3.4, -30.0, s * 7.4 + 3.2, 4.8, -29.2, M.chrome, rot=(0, -s * 10, 0), name="front_bumper")
        m.box("trim", s * 11.2 - 1.6, 3.4, -28.8, s * 11.2 + 1.6, 4.8, -28.0, M.chrome, rot=(0, -s * 48, 0), name="front_bumper")
        m.box("trim", s * 5.2 - 0.5, 3.0, -30.5, s * 5.2 + 0.5, 6.4, -29.6, M.chrome, name="overrider")
        m.box("trim", s * 7.4 - 3.2, 3.4, 29.0, s * 7.4 + 3.2, 4.8, 29.8, M.chrome, rot=(0, s * 10, 0), name="rear_bumper")
        m.box("trim", s * 11.0 - 1.6, 3.4, 27.6, s * 11.0 + 1.6, 4.8, 28.4, M.chrome, rot=(0, s * 48, 0), name="rear_bumper")
        m.box("trim", s * 5.2 - 0.5, 3.0, 29.4, s * 5.2 + 0.5, 6.4, 30.3, M.chrome, name="overrider")
        m.ring("trim", (s * 8.2, 7.4, 28.9), 0.95, 1.35, 0.3, 8, M.chrome, 2, "taillight_ring", "tring")
        m.ring("lights", (s * 8.2, 7.4, 29.0), 0, 1.0, 0.35, 8, M.red, 2, "taillight", "trr")
        m.ring("lights", (s * 6.0, 7.4, 28.95), 0, 0.7, 0.3, 8, M.amber, 2, "turn_signal", "tam")
        P.signal(m, s, s * 6.0 - 0.6, 6.8, 28.8, s * 6.0 + 0.6, 8.0, 29.35)
        P.exhaust(m, s * 3.4, 3.4, 30.0, 0.65, 2.4)
    turn_box(m, 9.0, 5.6, -28.2, 10.4, 6.8, -27.4)
    m.box("trim", -0.7, 9.3, -28.8, 0.7, 10.3, -28.0, M.chrome, name="badge")
    P.plate(m, 1, 6.4, 29.3)
    P.plate(m, 0, 4.0, -30.2, w=5.4, h=2.0)
    m.box("trim", -0.25, 11.9, 17.0, 0.25, 12.6, 26.0, M.chrome, rot=(5, 0, 0), name="trunk_trim")
    for s in (-1, 1):  # a luggage rack's rails
        m.rod("trim", (s * 4.4, 13.45, 17.4), (s * 3.9, 12.25, 25.0), 0.22, M.chrome, "luggage_rack")
    for z, y in ((17.6, 13.45), (21.2, 12.85), (24.8, 12.3)):
        m.rod("trim", (-4.6, y, z), (4.6, y, z), 0.22, M.chrome, "luggage_rack")
    m.ring("trim", (9.0, 13.1, 13.6), 0, 0.9, 0.35, 8, M.chrome, 1, "fuel_cap", "fuel")
    # sides
    b.patch("trim", -10.4, 10.4, 4.4, 4.9, M.chrome, 0.14, name="side_molding", step=11)
    for s in (-1, 1):
        for i in range(3):
            m.box("trim", s * 12.85 - 0.12, 8.4, -10.4 + i * 1.1, s * 12.85 + 0.12, 10.6, -9.8 + i * 1.1, M.void, rot=(0, 0, s * 9), name="fender_vent")
        m.rod("trim", (s * 11.4, 12.4, -5.6), (s * 12.4, 13.6, -6.0), 0.2, M.chrome, "mirror_arm")
        m.ring("trim", (s * 12.9, 14.3, -6.1), 0, 1.15, 0.45, 8, M.chrome, 2, "mirror", "mir")
        m.box("trim", s * 12.9 - 0.75, 13.55, -5.7, s * 12.9 + 0.75, 15.05, -5.55, {"*": M.chrome, "south": P.looking}, name="mirror_glass")
    P.handle(m, 12.2, 10.6, 6.0, mat=M.chrome, bone="trim")
    # the windscreen: a chrome frame, open above
    a, t = (-9.6, 12.8), (-4.8, 21.6)
    for s in (-1, 1):
        m.rod("trim", (s * 10.6, a[1] - 0.4, a[0]), (s * 9.4, t[1], t[0]), 0.42, M.chrome, "windshield_frame")
    m.rod("trim", (-9.7, t[1], t[0]), (9.7, t[1], t[0]), 0.42, M.chrome, "windshield_frame")
    m.rod("trim", (-10.8, a[1], a[0]), (10.8, a[1], a[0]), 0.42, M.chrome, "windshield_frame")
    m.panel("trim", [(-10.4, a[1], a[0]), (10.4, a[1], a[0]), (9.2, t[1], t[0]), (-9.2, t[1], t[0])], M.glass(band=1.5), out=(0, 1, -1), name="windshield")
    for s in (-1, 1):  # a straight seal over the glass's stepped edge
        m.rod("trim", (s * 10.0, a[1], a[0]), (s * 8.8, t[1], t[0]), (0.24, 0.5), M.flat((22, 23, 26), 0.03, edged=False), "window_seal")
    for s in (-1, 1):  # quarter lights
        m.panel("trim", [(s * 10.6, 12.8, -8.6), (s * 9.7, 19.6, -5.2), (s * 10.5, 13.0, -4.2)], M.glass(), out=(s, 0.2, 0), name="quarter_light")
        m.rod("trim", (s * 9.6, 19.8, -5.3), (s * 10.5, 12.6, -4.1), 0.3, M.chrome, "quarter_light_frame")
    # the cockpit's edge, tan inside
    tan, wood = M.leather((186, 132, 82)), M.wood()
    for s in (-1, 1):
        m.box("body", s * 11.0 - 0.95, 11.4, -8.9, s * 11.0 + 0.95, 12.35, 9.0, M.paint, name="door_top", split=9)
        m.box("trim", s * 10.2 - 0.4, 11.7, -8.4, s * 10.2 + 0.4, 12.6, 9.0, tan, name="door_pad", split=9)
    interior(m, (-10.0, 9.4), 10.2, (-9.8, 13.0), (-6, 12.0, -4.4), console=(-6.0, 7.0), y=3.2, wheel_r=2.8, tone=M.leather((92, 60, 38)), trim=wood)
    m.box("trim", -9.9, 9.8, -6.85, 9.9, 11.6, -6.65, wood, name="dash_wood")
    for s in (-1, 1):
        P.seat(m, s * 6, 6, 3, 7.6, high=10.5, mat=tan, insert=M.leather((170, 116, 70), seam=1.0), side=s, rake=14, base=2.4)
        m.rod("trim", (s * 6 - 2.4, 11.0, 9.4), (s * 6 - 2.4, 18.4, 9.8), 0.45, M.chrome, "roll_hoop")
        m.rod("trim", (s * 6 + 2.4, 11.0, 9.4), (s * 6 + 2.4, 18.4, 9.8), 0.45, M.chrome, "roll_hoop")
        m.rod("trim", (s * 6 - 2.8, 18.5, 9.8), (s * 6 + 2.8, 18.5, 9.8), 0.45, M.chrome, "roll_hoop")
    m.box("trim", -10.2, 3.2, 8.8, 10.2, 12.2, 9.6, tan, name="bulkhead")
    # the folded top
    top = M.cloth((44, 40, 38), (52, 47, 44), 0.5)
    m.box("trim", -10.4, 12.2, 10.0, 10.4, 13.9, 12.4, top, name="folded_top", split=11)
    m.box("trim", -10.1, 12.4, 12.2, 10.1, 13.6, 14.6, top, rot=(6, 0, 0), name="folded_top", split=11)
    door_card(m, 10.25, -8.0, 8.2, 3.8, 11.8, tan)
    m.box("trim", -1.8, 19.2, -6.0, 1.8, 20.4, -5.6, {"*": M.chrome, "south": P.looking}, name="rearview_mirror")
    m.door = (12.7, 7.8, 0.4, 4.5)
    return m


MODELS = {f.__name__: f for f in (sedan, taxi, police_car, sports_car, muscle_car, hatchback, city_ev, electric_sedan, minivan, convertible)}
