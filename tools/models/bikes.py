"""Two wheels: the sport bike, cruiser, dirt bike, scooter and electric moped. Whatever turns with the handlebars is in the
fork bone, which the front wheel hangs from."""
import math

import numpy as np

import mats as M
import parts as P
from body import Body
from cars import eye, round_lens
from kit import Model

RUB = M.rubber
BLACK = M.flat((34, 35, 38), 0.05)
IRON = M.flat((78, 80, 86), 0.08)
CAST = M.flat((112, 115, 122), 0.08)
GOLD = M.flat((206, 160, 52), 0.04)
HIDE = M.leather((42, 43, 47))


def wire(c, R, n=16, metal=(206, 209, 215)):
    """Crossed wire spokes: only the wires are there."""
    def f(F, rgba):
        rr, th = P.polar(F, c)
        on = np.zeros(rr.shape, bool)
        for lean in (-1, 1):
            seg = 2 * math.pi / n
            a = th + lean * 0.42 * (1 - rr / R)
            on |= np.abs((a + seg / 2) % seg - seg / 2) * rr < 0.14
        rgba[..., :3] = np.array(metal) * (0.85 + 0.2 * np.cos(th * 2)[..., None])
        rgba[..., 3] = np.where(on & (rr < R), 255, 0)
    return f


def bike_wheel(m, name, y, z, r, w, style="cast", metal=(60, 62, 68), parent=None, tread="road", rim=0.72, rotor=0.0, both=True, spokes=5, white=False, n=18):
    """A motorcycle's wheel, open to see through: a round-shouldered tyre, a rim, spokes, a hub and brake discs."""
    m.bone(name, (0, y, z), parent=parent)
    c, R, h = np.array([0, y, z], float), r * rim, w / 2
    k = "%s%s%s%s" % (style, r, w, metal)
    coat = M.flat(metal, 0.04)
    o = (0, 0, 0)
    wall = P._tyre(c, r, R)
    if white:
        wall = M.on(wall, _whitewall(c, r, R))
    with m.placed(o, o, tuple(c)):
        m.ring(name, o, r - 1.1, r - 0.32, h, n, {"*": RUB, "up": P._tread(tread, h)}, 0, "tyre", k + "t")
        m.ring(name, o, r - 0.5, r, h * 0.58, n, {"*": RUB, "up": P._tread(tread, h * 0.58)}, 0, "tyre", k + "u")
        m.ring(name, o, R - 0.55, R + 0.1, h * 0.62, 14, M.brushed(metal, 0.05, edged=False), 0, "rim", k + "r")
        P.tube(m, name, (-h * 0.9, 0, 0), (h * 0.9, 0, 0), R * 0.24, M.flat(tuple(min(255, int(v * 1.15)) for v in metal), 0.04), 8, "hub", k + "h")
        P.tube(m, name, (-h - 0.35, 0, 0), (h + 0.35, 0, 0), R * 0.1, M.chrome, 6, "axle", k + "x")
        if tread == "lug":
            for i in range(n):
                t = 360.0 * i / n
                with m.placed((t, 0, 0), o, None):
                    a = h * (0.05 if i % 2 else 0.45)
                    m.box(name, -h * 0.85 if i % 2 else -a, r - 0.2, -0.45, -a if i % 2 else a, r + 0.4, 0.45, RUB, name="knob", share=k + "k%d" % (i % 2))
                    if i % 2:
                        m.box(name, a, r - 0.2, -0.45, h * 0.85, r + 0.4, 0.45, RUB, name="knob", share=k + "k1")
        if style == "cast":
            for i in range(spokes):
                with m.placed((360.0 * i / spokes, 0, 0), o, None):
                    for s in (-1, 1):
                        m.box(name, -h * 0.34, R * 0.16, -R * 0.075, h * 0.34, R - 0.3, R * 0.075, coat, rot=(s * 13, 0, 0), pivot=(0, R * 0.1, 0), name="spoke", share=k + "s")
    for side in (0, 180):
        with m.placed((0, side, 0), o, tuple(c)):
            P.disc(m, name, np.zeros(3), -h - 0.02, r - 0.36, wall, R, k + "w", "sidewall")
            if style == "wire":
                P.disc(m, name, np.zeros(3), -h * 0.36, R - 0.2, wire(c, R), 0, k + "s", "spokes")
            if rotor and (both or side == 0):
                P.disc(m, name, np.zeros(3), -h * 0.86, rotor, _rotor(c, rotor), rotor * 0.45, k + "d", "brake_disc")
                P.disc(m, name, np.zeros(3), -h * 0.86 + 0.06, rotor * 0.5, M.flat((52, 54, 60), 0.04), rotor * 0.2, k + "e", "brake_disc")


def _whitewall(c, r, R):
    def f(F, rgba):
        rr, _ = P.polar(F, c)
        on = (rr > R + (r - R) * 0.16) & (rr < R + (r - R) * 0.52)
        rgba[on, :3] = (228, 226, 220)
    return f


def _rotor(c, R):
    def f(F, rgba):
        rr, th = P.polar(F, c)
        k = 168 + 14 * np.cos(th * 2)
        hole = (np.floor((th + rr * 0.5) * 6 / math.pi * 2).astype(int) % 2 == 0) & (np.abs(rr - R * 0.74) < 0.3)
        k[hole] = 66
        rgba[..., :3] = k[..., None]
    return f


def seat_pad(m, secs, mat=None):
    """A saddle: a soft shape along z."""
    b = Body(m, secs, mat=mat or HIDE)
    k = len(secs[0][1]) - 1
    m.loft("trim", [(z, [tuple(map(float, p)) for p in pts]) for z, pts in secs], [mat or HIDE] * k, name="seat")
    for z, o in ((secs[0][0], -1), (secs[-1][0], 1)):
        b.cap(z, mat or HIDE, "trim", name="seat", out=(0, 0, o))
    return b


def blob(m, secs, bone="body", mat=None, caps=(True, True), name="side", step=99.0):
    """A shape lofted along z, with its ends closed."""
    mat = mat or M.paint
    k = len(secs[0][1]) - 1
    m.loft(bone, [(float(z), [tuple(map(float, p)) for p in pts]) for z, pts in secs], [mat] * k, name=name)
    b = Body(m, secs, mat=mat)
    for z, o, on in ((secs[0][0], -1, caps[0]), (secs[-1][0], 1, caps[1])):
        if on:
            b.cap(z, mat, bone, name=name, out=(0, 0, o))
    return b


def winker(m, s, x, y, z, bone="trim", stalk=1.6, front=True):
    """A turn signal on a little stalk."""
    a, d = sorted((s * x, s * (x + 1.5)))
    if stalk:
        m.rod(bone, (s * (x - stalk), y, z), (s * (x + 0.2), y, z), 0.2, M.black, "blinker_stalk")
    m.box(bone, a, y - 0.55, z - 0.6, d, y + 0.55, z + 0.6, {"*": M.black, "north" if front else "south": M.amber}, name="blinker")
    zf = z - 0.62 if front else z + 0.62
    P.signal(m, s, a + 0.1, y - 0.45, min(z, zf), d - 0.1, y + 0.45, max(z, zf))


def tail_plate(m, y, z):
    P.plate(m, 1, y, z, w=4.0, h=3.0)


def grips(m, bone, x0, x1, y, z, lever=True, r=0.5):
    """Handlebar ends: rubber grips, levers, switches and their reservoirs."""
    for s in (-1, 1):
        P.tube(m, bone, (s * x0, y, z), (s * x1, y, z), r + 0.15, M.slats((44, 45, 49), (24, 24, 27), 0.5, 0.25, vertical=True), 6, "grip")
        P.tube(m, bone, (s * x1, y, z), (s * (x1 + 0.4), y, z), r + 0.05, M.chrome, 6, "bar_end")
        m.box(bone, s * (x0 - 0.6) - 0.6, y - 0.6, z - 0.7, s * (x0 - 0.6) + 0.6, y + 0.6, z + 0.6, M.black, name="switch")
        if lever:
            m.rod(bone, (s * (x0 - 0.8), y - 0.1, z - 0.8), (s * (x1 - 0.2), y - 0.2, z - 1.5), 0.2, M.chrome, "lever")


def sport_bike():
    m = Model("sport_bike", "Sport Bike", [eye(0, 15, 3)])
    # ---- fairing: a sharp nose, wide shoulders, and side panels down to the belly
    nose = blob(m, [
        (-17.6, [(0.6, 13.0), (1.2, 13.4), (1.2, 14.4), (0.7, 15.0), (0, 15.2)]),
        (-15.4, [(1.8, 11.8), (3.0, 12.9), (3.2, 14.9), (2.1, 16.6), (0, 17.2)]),
        (-12.0, [(3.0, 11.2), (4.4, 12.8), (4.6, 15.6), (3.4, 17.7), (0, 18.4)]),
        (-7.6, [(3.8, 10.0), (4.8, 11.8), (4.9, 15.0), (4.0, 16.8), (2.6, 17.4)])], caps=(True, False), name="nose")
    side = blob(m, [
        (-9.6, [(3.6, 10.6), (4.5, 11.3), (4.8, 12.4), (4.6, 13.6)]),
        (-6.4, [(2.9, 5.6), (4.2, 6.8), (5.0, 10.0), (4.6, 14.0)]),
        (-3.6, [(2.3, 3.2), (3.8, 4.5), (4.9, 9.4), (4.2, 13.6)]),
        (3.8, [(2.1, 3.0), (3.4, 4.2), (4.2, 8.6), (3.7, 12.6)])], caps=(False, False), name="fairing")
    for s in (-1, 1):  # lining, so the fairing isn't hollow from behind
        m.panel("trim", [(s * 3.6, 12.8, -7.0), (s * 3.6, 5.4, -5.6), (s * 2.6, 4.0, 3.4), (s * 3.2, 12.2, 3.4)], BLACK, out=(-s, 0, 0), name="fairing_lining")
        m.panel("body", [(s * 2.1, 3.0, 3.8), (s * 3.4, 4.2, 3.8), (s * 4.2, 8.6, 3.8), (s * 3.7, 12.6, 3.8), (s * 2.1, 12.6, 3.8)], M.paint, out=(0, 0, 1), name="fairing_edge", back=BLACK)
        # vents behind the front wheel
        for i in range(2):
            z = -2.6 + i * 2.6
            m.panel("trim", [(s * 4.75, 6.8, z), (s * 4.95, 9.4, z + 0.8), (s * 4.75, 9.4, z + 2.2), (s * 4.55, 6.8, z + 1.4)], M.void, out=(s, 0, 0), name="fairing_vent")
    m.panel("body", [(-2.3, 3.1, -3.6), (2.3, 3.1, -3.6), (2.1, 3.0, 3.8), (-2.1, 3.0, 3.8)], M.paint, out=(0, -1, 0), name="belly")
    m.panel("body", [(-2.9, 5.6, -6.4), (2.9, 5.6, -6.4), (2.3, 3.2, -3.6), (-2.3, 3.2, -3.6)], M.paint, out=(0, -1, -1), name="belly")
    swoosh = M.Sheet("zy", -18, 2, 18, 20)
    swoosh.poly([(-13.0, 14.6), (-6.0, 12.6), (3.8, 11.2), (3.8, 9.6), (-5.0, 10.8)], (244, 245, 247))
    swoosh.poly([(-8.0, 9.8), (3.8, 8.2), (3.8, 7.4), (-7.0, 8.6)], (206, 34, 38))
    side.patch("trim", -9.4, 3.7, 3.4, 13.4, M.decal(swoosh), 0.08, name="stripe")
    # ---- tank and tail
    blob(m, [
        (-7.4, [(2.4, 12.6), (3.4, 14.4), (3.2, 16.8), (2.0, 18.2), (0, 18.6)]),
        (-4.0, [(3.4, 12.4), (4.3, 14.6), (4.0, 17.2), (2.4, 18.8), (0, 19.2)]),
        (-0.8, [(2.8, 12.4), (3.6, 14.2), (3.4, 16.2), (2.2, 17.6), (0, 18.0)]),
        (1.6, [(2.0, 12.4), (2.4, 13.4), (2.2, 14.6), (1.4, 15.4), (0, 15.6)])], name="tank")
    m.box("trim", -1.2, 19.0, -5.2, 1.2, 19.5, -2.9, M.chrome, name="fuel_cap")
    blob(m, [
        (6.4, [(2.2, 11.8), (2.9, 12.7), (2.6, 13.7), (1.6, 14.0), (0, 14.1)]),
        (11.6, [(1.8, 13.0), (2.7, 14.1), (2.4, 15.2), (1.4, 15.6), (0, 15.7)]),
        (17.4, [(0.7, 15.6), (1.2, 16.3), (1.0, 17.0), (0.5, 17.3), (0, 17.35)])], name="tail")
    m.panel("trim", [(-2.0, 12.0, 6.6), (2.0, 12.0, 6.6), (0.8, 15.6, 17.2), (-0.8, 15.6, 17.2)], BLACK, out=(0, -1, 0), name="undertail")
    seat_pad(m, [(0.6, [(1.8, 12.6), (2.2, 13.6), (1.7, 14.6), (0, 14.9)]), (3.0, [(2.4, 12.4), (3.0, 13.6), (2.4, 14.8), (0, 15.0)]), (7.0, [(2.4, 12.8), (2.8, 14.0), (2.3, 15.2), (0, 15.5)])])
    seat_pad(m, [(8.4, [(1.7, 14.0), (2.0, 14.9), (1.6, 15.9), (0, 16.1)]), (12.6, [(1.6, 15.2), (1.8, 16.0), (1.4, 16.7), (0, 16.9)])], M.leather((52, 53, 58)))
    # ---- screen, lamps, dash
    tint = M.glass((60, 72, 88), 130, seal=0.3)
    m.panel("trim", [(-1.7, 17.0, -15.2), (1.7, 17.0, -15.2), (1.4, 21.4, -10.8), (-1.4, 21.4, -10.8)], tint, out=(0, 1, -1), name="windscreen")
    for s in (-1, 1):
        m.panel("trim", [(s * 1.7, 17.0, -15.2), (s * 3.3, 17.5, -11.8), (s * 2.5, 20.9, -9.6), (s * 1.4, 21.4, -10.8)], tint, out=(s, 0.6, -0.6), name="windscreen")
        with m.placed((0, -s * 30, s * 14), (s * 1.9, 14.4, -16.0)):
            m.box("trim", s * 1.9 - 1.25, 13.5, -16.9, s * 1.9 + 1.25, 15.3, -15.4, M.black, name="headlight_bezel")
            m.box("lights", s * 1.9 - 1.05, 13.7, -17.05, s * 1.9 + 1.05, 15.1, -16.4, M.lens((236, 242, 252), core=(255, 255, 255)), name="headlight")
        # mirrors
        m.rod("trim", (s * 3.8, 17.0, -12.4), (s * 6.4, 19.2, -11.6), 0.25, M.black, "mirror_stalk")
        m.box("body", s * 7.2 - 1.4, 18.6, -12.2, s * 7.2 + 1.4, 20.2, -11.2, M.paint_edged, rot=(0, -s * 10, 0), name="mirror")
        m.box("trim", s * 7.2 - 1.2, 18.8, -11.25, s * 7.2 + 1.2, 20.0, -11.1, {"*": M.black, "south": P.looking}, rot=(0, -s * 10, 0), pivot=(s * 7.2, 19.4, -11.7), name="mirror_glass")
        winker(m, s, 4.2, 14.4, -14.2)
        winker(m, s, 2.0, 14.2, 16.2, front=False)
    m.box("trim", -0.6, 12.8, -17.4, 0.6, 14.4, -16.0, M.void, name="ram_air")
    with m.placed((-34, 0, 0), (0, 18.0, -9.6)):
        m.box("trim", -2.0, 17.0, -10.0, 2.0, 19.2, -9.5, M.black, name="dash")
        m.box("lights", -1.7, 17.3, -9.6, 1.7, 18.9, -9.35, {"*": M.black, "south": P.gauges("round")}, name="gauges")
    # ---- frame, engine, exhaust
    for s in (-1, 1):
        m.rod("trim", (s * 1.5, 15.0, -8.6), (s * 2.9, 10.6, -1.0), 0.7, M.alu, "frame")
        m.rod("trim", (s * 2.9, 10.6, -1.0), (s * 2.7, 6.2, 4.4), 0.75, M.alu, "frame")
        m.rod("trim", (s * 2.4, 11.0, 3.0), (s * 1.8, 13.6, 13.0), 0.4, BLACK, "subframe")
        m.rod("trim", (s * 2.2, 6.6, 3.8), (s * 2.2, 6.0, 11.6), 0.62, M.alu, "swingarm")
        m.box("trim", s * 2.2 - 0.6, 5.2, 10.4, s * 2.2 + 0.6, 6.9, 12.4, M.alu, name="axle_block")
        m.rod("trim", (s * 2.6, 7.6, 4.6), (s * 5.0, 7.8, 5.0), 0.3, M.alu, "peg")
        m.box("trim", s * 3.0 - 0.2, 7.0, 3.8, s * 3.0 + 0.2, 10.0, 6.2, M.alu, name="heel_plate")
        m.rod("trim", (s * 2.2, 9.4, 9.4), (s * 4.4, 9.6, 9.8), 0.25, M.alu, "rear_peg")
        m.rod("trim", (s * 2.2, 9.4, 9.4), (s * 1.9, 13.0, 8.2), 0.3, M.alu, "peg_hanger")
    m.box("trim", -3.0, 4.0, -4.4, 3.0, 11.0, 3.4, CAST, name="engine")
    P.tube(m, "trim", (-3.6, 6.4, 0.4), (3.6, 6.4, 0.4), 1.9, IRON, 10, "engine_cover")
    m.box("trim", -3.4, 7.0, -6.4, 3.4, 13.0, -5.4, M.mesh((22, 23, 26), (74, 77, 83), 0.75), rot=(-10, 0, 0), name="radiator")
    m.box("trim", -2.62, 6.1, 4.4, -2.38, 6.9, 11.2, M.slats((92, 90, 82), (36, 36, 38), 0.5, 0.25, vertical=True), name="chain")
    m.box("trim", -2.62, 4.9, 4.4, -2.38, 5.5, 11.2, M.slats((92, 90, 82), (36, 36, 38), 0.5, 0.25, vertical=True), name="chain")
    m.rod("trim", (0, 7.4, 6.0), (0, 12.6, 3.6), 0.45, M.chrome, "shock")
    for i in range(5):
        P.tube(m, "trim", (0, 8.2 + i * 0.85, 5.6 - i * 0.4), (0, 8.55 + i * 0.85, 5.6 - i * 0.4), 0.95, M.flat((206, 40, 36), 0.03), 8, "shock_spring", "sbspring")
    m.ring("trim", (0, 6, 11), 6.5, 6.8, 1.6, 6, BLACK, 0, "hugger", "sbhug", start=-52, arc=84)
    with m.placed((13, 0, 0), (4.4, 6.4, 5.6)):
        P.tube(m, "trim", (4.4, 6.4, 2.0), (4.4, 6.4, 6.4), 0.7, M.flat((150, 134, 112), 0.05), 8, "exhaust_link")
        P.tube(m, "trim", (4.4, 6.4, 6.2), (4.4, 6.4, 13.8), 1.35, M.flat((58, 60, 66), 0.06), 8, "muffler")
        P.tube(m, "trim", (4.4, 6.4, 13.6), (4.4, 6.4, 14.8), 1.45, M.alu, 8, "muffler_tip")
        m.box("trim", 3.7, 5.7, 14.0, 5.1, 7.1, 14.9, M.void, name="muffler_tip")
        P.tube(m, "trim", (4.4, 6.4, 8.8), (4.4, 6.4, 9.3), 1.5, M.alu, 8, "muffler_band")
    # ---- tail lamp, plate
    m.box("lights", -1.3, 15.8, 16.9, 1.3, 16.8, 17.7, M.red, name="taillight")
    m.rod("trim", (0, 15.4, 15.6), (0, 11.6, 16.6), 0.5, BLACK, "plate_hanger")
    tail_plate(m, 10.8, 17.2)
    # ---- fork and wheels
    m.bone("fork", (0, 6, -10))
    with m.placed((24, 0, 0), (0, 6, -11)):
        for s in (-1, 1):
            P.tube(m, "fork", (s * 2.2, 5.4, -11), (s * 2.2, 10.6, -11), 0.62, BLACK, 8, "fork_slider")
            P.tube(m, "fork", (s * 2.2, 10.4, -11), (s * 2.2, 17.4, -11), 0.85, GOLD, 8, "fork_tube")
            m.box("fork", s * 2.2 - 0.8, 4.9, -11.8, s * 2.2 + 0.8, 6.8, -10.2, M.alu, name="fork_foot")
            m.box("fork", s * 2.0 - 0.55, 6.6, -9.9, s * 2.0 + 0.55, 9.4, -8.6, M.flat((206, 40, 36), 0.03), name="brake_caliper")
            m.rod("fork", (s * 2.6, 16.2, -11), (s * 5.2, 16.0, -10.4), 0.4, BLACK, "clipon")
        m.box("fork", -3.1, 12.6, -12.0, 3.1, 13.6, -9.8, BLACK, name="clamp_low")
        m.box("fork", -3.1, 16.6, -12.0, 3.1, 17.4, -9.6, M.alu, name="clamp_top")
        m.box("fork", 2.8, 17.0, -12.4, 4.0, 18.2, -11.2, M.flat((60, 62, 68), 0.03), name="reservoir")
        grips(m, "fork", 5.2, 8.0, 15.9, -10.2)
    m.ring("fork", (0, 6, -10), 6.5, 6.9, 1.7, 8, M.flat((52, 54, 60), 0.05), 0, "hugger", "sbfender", start=-64, arc=116)
    for s in (-1, 1):
        m.rod("fork", (s * 1.8, 6.2, -10), (s * 1.8, 12.0, -7.2), 0.25, BLACK, "hugger_stay")
    bike_wheel(m, "wheel_fl", 6, -10, 6, 2.6, "cast", (58, 60, 66), parent="fork", rotor=3.1)
    bike_wheel(m, "wheel_rl", 6, 11, 6, 3.4, "cast", (58, 60, 66), rotor=2.3, both=False)
    m.door = (4.95, 9.4, -1.2, 2.2)
    return m


def cruiser():
    m = Model("cruiser", "Cruiser", [eye(0, 12, 2)])
    tan = M.leather((112, 70, 38))
    # ---- a teardrop tank with a chrome dash
    blob(m, [
        (-8.8, [(1.2, 13.4), (1.8, 14.4), (1.6, 15.8), (0.8, 16.6), (0, 16.8)]),
        (-6.4, [(2.8, 12.6), (3.8, 14.2), (3.6, 16.4), (2.2, 17.8), (0, 18.2)]),
        (-3.2, [(3.0, 12.4), (4.1, 14.0), (3.8, 16.2), (2.3, 17.6), (0, 18.0)]),
        (0.8, [(1.8, 12.4), (2.6, 13.4), (2.4, 14.6), (1.4, 15.4), (0, 15.6)]),
        (2.6, [(1.0, 12.2), (1.4, 12.8), (1.2, 13.4), (0.7, 13.8), (0, 13.9)])], name="tank")
    m.box("trim", -1.1, 17.7, -6.6, 1.1, 18.7, -1.6, M.chrome, rot=(5, 0, 0), name="tank_dash")
    m.box("lights", -0.85, 18.5, -5.6, 0.85, 18.85, -3.9, {"*": M.black, "up": P.gauges("round")}, rot=(5, 0, 0), pivot=(0, 18.2, -4.1), name="gauges")
    P.tube(m, "trim", (2.0, 17.2, -3.0), (2.0, 18.4, -3.0), 0.7, M.chrome, 8, "fuel_cap")
    flame = M.Sheet("zy", -10, 11, 4, 19)
    flame.poly([(-8.4, 13.6), (-8.4, 16.0), (-4.6, 15.8), (-6.2, 15.2), (-1.6, 15.0), (-5.0, 14.4), (0.0, 13.8), (-5.4, 13.6)], (238, 150, 36))
    flame.poly([(-8.2, 14.0), (-8.2, 15.4), (-6.0, 15.2), (-7.0, 14.8), (-3.6, 14.7), (-6.2, 14.2)], (250, 214, 80))
    tb = Body(m, [(-8.8, [(1.2, 13.4), (1.8, 14.4), (1.6, 15.8)]), (-6.4, [(2.8, 12.6), (3.8, 14.2), (3.6, 16.4)]), (-3.2, [(3.0, 12.4), (4.1, 14.0), (3.8, 16.2)]), (0.8, [(1.8, 12.4), (2.6, 13.4), (2.4, 14.6)])])
    tb.patch("trim", -8.6, 0.4, 13.2, 14.4, M.decal(flame), 0.08, name="flames", y0b=13.2, y1b=13.8)
    tb.patch("trim", -8.6, 0.4, 14.4, 16.0, M.decal(flame), 0.08, name="flames", y0b=13.8, y1b=14.6)
    # ---- fenders and side covers
    m.ring("body", (0, 6, 13), 6.7, 7.3, 2.7, 10, M.paint, 0, "rear_fender", start=-58, arc=170)
    for s in (-1, 1):
        m.ring("body", (s * 2.55, 6, 13), 5.6, 6.9, 0.2, 10, M.paint, 0, "rear_fender_side", start=-58, arc=170)
        m.rod("trim", (s * 2.9, 12.6, 6.4), (s * 2.9, 9.6, 17.0), 0.35, M.chrome, "fender_strut")
        cover = [(s * 3.3, 7.2, -0.4), (s * 3.3, 11.2, -0.8), (s * 3.3, 11.2, 5.0), (s * 3.3, 7.2, 4.2)]
        m.panel("body", cover, M.paint_edged, out=(s, 0, 0), name="side_cover", back=BLACK)
        m.panel("trim", [(s * 3.42, 8.2, 0.6), (s * 3.42, 10.2, 0.6), (s * 3.42, 10.2, 3.4), (s * 3.42, 8.2, 3.4)], M.on(M.chrome, M.label("R", (30, 30, 34), None, size=0.25)), out=(s, 0, 0), name="side_badge")
        # shocks, swingarm, floorboards
        m.rod("trim", (s * 3.4, 6.6, 11.6), (s * 3.2, 12.4, 8.6), 0.4, M.chrome, "shock")
        for i in range(5):
            t = 0.2 + i * 0.15
            P.tube(m, "trim", (s * 3.3, 6.6 + 5.8 * t - 0.2, 11.6 - 3 * t), (s * 3.3, 6.6 + 5.8 * t + 0.2, 11.6 - 3 * t), 0.75, M.chrome, 6, "shock_spring", "crspring")
        m.rod("trim", (s * 2.9, 6.6, 3.2), (s * 2.9, 6.0, 13.6), 0.55, BLACK, "swingarm")
        a, d = sorted((s * 4.0, s * 7.6))
        m.box("trim", a, 4.0, -9.4, d, 4.7, -4.2, {"*": M.chrome, "up": M.slats((52, 53, 58), (28, 28, 31), 0.75, 0.4)}, rot=(6, 0, 0), name="floorboard")
        m.rod("trim", (s * 2.6, 5.0, -5.6), (s * 5.0, 4.4, -5.8), 0.3, M.chrome, "floorboard_hanger")
        m.rod("trim", (s * 2.6, 8.6, 6.4), (s * 5.2, 8.6, 6.8), 0.3, M.chrome, "rear_peg")
        # saddlebags: leather, a flap, two buckles, a fringe of studs
        a, d = sorted((s * 3.8, s * 7.4))
        m.box("trim", a, 6.6, 8.4, d, 12.2, 16.0, tan, name="saddlebag")
        a, d = sorted((s * 3.7, s * 7.7))
        m.box("trim", a, 11.0, 8.1, d, 12.8, 16.3, {"*": tan}, name="saddlebag_lid")
        for z in (10.0, 13.6):
            m.box("trim", s * 7.6 - 0.15, 8.0, z - 0.5, s * 7.6 + 0.2, 11.6, z + 0.5, M.leather((78, 46, 24)), name="strap")
            m.box("trim", s * 7.7 - 0.1, 8.8, z - 0.7, s * 7.7 + 0.3, 9.9, z + 0.7, M.chrome, name="buckle")
        for i in range(6):
            m.box("trim", s * 7.7 - 0.05, 12.0, 8.8 + i * 1.3, s * 7.7 + 0.15, 12.4, 9.2 + i * 1.3, M.chrome, name="stud")
        # the sissy bar
        m.rod("trim", (s * 2.6, 11.0, 12.0), (s * 2.6, 21.6, 13.4), 0.35, M.chrome, "sissy_bar")
        winker(m, s, 3.0, 11.6, 19.4, front=False, stalk=1.8)
    m.rod("trim", (-2.6, 21.6, 13.4), (2.6, 21.6, 13.4), 0.35, M.chrome, "sissy_top")
    m.box("trim", -2.3, 16.4, 11.9, 2.3, 20.8, 12.9, HIDE, rot=(7.5, 0, 0), name="sissy_pad")
    # ---- a stepped, studded saddle
    seat_pad(m, [(-1.0, [(1.4, 11.2), (1.8, 11.9), (1.3, 12.5), (0, 12.6)]), (2.0, [(3.4, 10.6), (4.4, 11.4), (3.6, 12.1), (0, 11.9)]), (5.0, [(3.6, 11.0), (4.4, 12.2), (3.4, 13.4), (0, 13.6)]), (6.0, [(2.8, 11.6), (3.4, 12.8), (2.6, 14.0), (0, 14.2)])])
    seat_pad(m, [(6.2, [(2.2, 12.0), (2.7, 12.9), (2.1, 13.7), (0, 13.9)]), (11.6, [(2.0, 12.8), (2.4, 13.6), (1.8, 14.3), (0, 14.5)])])
    # ---- the engine: two finned cylinders in a V
    fins = M.slats((178, 181, 188), (58, 60, 66), 0.75, 0.42)
    m.box("trim", -2.8, 3.0, -7.2, 2.8, 9.0, 2.6, CAST, name="crankcase")
    P.tube(m, "trim", (2.6, 6.0, -2.2), (3.9, 6.0, -2.2), 2.6, M.chrome, 12, "timing_cover")
    P.tube(m, "trim", (3.8, 6.0, -2.2), (4.1, 6.0, -2.2), 1.6, BLACK, 10, "timing_cover")
    m.box("trim", -4.0, 3.6, -7.0, -2.6, 8.0, 3.2, M.chrome, name="primary_cover")
    P.tube(m, "trim", (-4.2, 5.8, -4.6), (-3.8, 5.8, -4.6), 1.5, M.chrome, 10, "primary_cover")
    P.tube(m, "trim", (-4.2, 5.8, 0.8), (-3.8, 5.8, 0.8), 1.9, M.chrome, 10, "primary_cover")
    for a, z in ((-24, -3), (24, -1)):
        with m.placed((a, 0, 0), (0, 8.4, z)):
            m.box("trim", -2.3, 8.4, z - 1.9, 2.3, 13.0, z + 1.9, fins, name="cylinder")
            m.box("trim", -2.6, 13.0, z - 2.1, 2.6, 14.6, z + 2.1, M.chrome, name="rocker_cover")
            m.rod("trim", (2.5, 8.4, z), (2.5, 13.4, z), 0.25, M.chrome, "pushrod")
    P.tube(m, "trim", (2.6, 10.8, -2.0), (4.4, 10.8, -2.0), 2.0, M.chrome, 12, "air_cleaner")
    m.panel("trim", [(4.45, 9.2, -3.6), (4.45, 12.4, -3.6), (4.45, 12.4, -0.4), (4.45, 9.2, -0.4)], M.on(BLACK, M.label("R", (230, 232, 236), None, size=0.25)), out=(1, 0, 0), name="air_cleaner_badge", cut=lambda F: np.hypot(F.y - 10.8, F.z + 2.0) < 1.5)
    # frame tubes and two long pipes down the right
    for s in (-1, 1):
        m.rod("trim", (s * 0.6, 15.4, -10.8), (s * 1.8, 3.4, -7.8), 0.42, BLACK, "downtube")
        m.rod("trim", (s * 1.8, 3.4, -7.8), (s * 2.2, 3.2, 4.0), 0.42, BLACK, "frame")
        m.rod("trim", (s * 2.2, 3.2, 4.0), (s * 2.2, 11.4, 5.2), 0.42, BLACK, "frame")
    m.rod("trim", (0, 15.6, -10.8), (0, 12.0, 4.0), 0.6, BLACK, "backbone")
    for (za, ya), y in (((-5.4, 10.0), 6.4), ((1.2, 10.0), 4.0)):
        p = [(2.4, ya, za), (4.2, ya - 1.0, za + 0.2), (4.6, y, za + 2.6), (4.6, y, 8.0)]
        for q, r in zip(p, p[1:]):
            m.rod("trim", q, r, 0.62, M.chrome, "pipe", square=False)
        P.tube(m, "trim", (4.6, y, 7.6), (4.6, y, 19.4), 0.95, M.chrome, 8, "muffler")
        m.box("trim", 4.0, y - 0.6, 18.6, 5.2, y + 0.6, 19.5, M.void, name="pipe_tip")
    m.box("trim", 5.2, 5.6, 0.8, 5.5, 7.2, 6.6, M.on(M.chrome, M.slats((206, 209, 215), (70, 72, 78), 1.0, 0.7, vertical=True)), name="heat_shield")
    m.box("trim", -4.2, 5.2, 3.4, -3.8, 6.8, 12.4, M.slats((40, 41, 45), (24, 24, 27), 0.5, 0.25, vertical=True), name="belt")
    m.box("trim", -1.0, 3.0, -8.4, 1.0, 6.4, -7.0, M.chrome, name="oil_filter")
    m.rod("trim", (-2.4, 3.2, 1.6), (-4.8, 1.4, 5.4), 0.3, M.chrome, "kickstand")
    # ---- tail lamp and plate
    m.box("trim", -1.6, 10.8, 19.2, 1.6, 12.9, 20.4, M.chrome, name="taillight_shell")
    m.box("lights", -1.3, 11.0, 19.9, 1.3, 12.6, 20.7, M.red, name="taillight")
    m.rod("trim", (0, 10.8, 19.4), (0, 7.4, 20.0), 0.4, BLACK, "plate_hanger")
    tail_plate(m, 8.6, 20.7)
    # ---- the fork: long and raked, a big round lamp, pulled-back bars
    m.bone("fork", (0, 7, -13))
    with m.placed((30, 0, 0), (0, 7, -15)):
        for s in (-1, 1):
            P.tube(m, "fork", (s * 2.3, 6.0, -15), (s * 2.3, 12.4, -15), 0.95, M.chrome, 8, "fork_slider")
            P.tube(m, "fork", (s * 2.3, 12.0, -15), (s * 2.3, 21.6, -15), 0.65, M.chrome, 8, "fork_tube")
            P.tube(m, "fork", (s * 2.3, 14.6, -15), (s * 2.3, 18.0, -15), 0.95, BLACK, 8, "fork_cover")
            m.rod("fork", (s * 1.3, 21.8, -15), (s * 1.3, 24.6, -14.6), 0.4, M.chrome, "riser")
            m.rod("fork", (s * 1.0, 24.6, -14.6), (s * 5.4, 25.4, -14.8), 0.38, M.chrome, "bar")
            m.rod("fork", (s * 5.4, 25.4, -14.8), (s * 8.0, 25.0, -12.6), 0.38, M.chrome, "bar")
            m.rod("fork", (s * 5.6, 25.4, -14.6), (s * 6.4, 28.0, -14.4), 0.22, M.chrome, "bar_mirror_stalk")
            P.tube(m, "fork", (s * 6.6, 28.6, -14.8), (s * 6.6, 28.6, -14.1), 1.5, M.chrome, 10, "bar_mirror")
            P.roundel(m, "fork", (s * 6.6, 28.6, -14.04), 2, 1, 1.2, P.looking, "bar_mirror_glass")
            m.box("fork", s * 1.9 - 0.5, 7.6, -13.9, s * 1.9 + 0.5, 10.0, -12.4, M.flat((62, 64, 70), 0.05), name="brake_caliper")
        m.box("fork", -3.2, 17.8, -16.0, 3.2, 18.8, -14.0, M.chrome, name="clamp_low")
        m.box("fork", -3.2, 21.0, -16.0, 3.2, 21.9, -14.0, M.chrome, name="clamp_top")
        grips(m, "fork", 8.0, 10.6, 24.9, -12.4)
    blob(m, [(-13.6, [(1.9, 16.6), (2.4, 17.6), (2.4, 19.4), (1.6, 20.8), (0, 21.2)]), (-9.8, [(0.9, 17.4), (1.2, 18.0), (1.2, 19.0), (0.8, 19.6), (0, 19.8)])], "trim", M.chrome, name="nacelle")
    m.panel("trim", [(-1.9, 16.6, -13.4), (1.9, 16.6, -13.4), (0.9, 17.4, -9.9), (-0.9, 17.4, -9.9)], M.chrome, out=(0, -1, 0), name="nacelle")
    m.ring("trim", (0, 18.9, -13.8), 1.8, 2.3, 0.4, 12, M.chrome, 2, "headlight_ring", "crring")
    m.panel("lights", [(-2.0, 16.9, -14.0), (2.0, 16.9, -14.0), (2.0, 20.9, -14.0), (-2.0, 20.9, -14.0)], round_lens(0, 18.9, 2.0), out=(0, 0, -1), name="headlight")
    for s in (-1, 1):
        winker(m, s, 3.4, 17.6, -12.2, stalk=1.6)
        P.tube(m, "trim", (s * 4.4, 15.0, -13.0), (s * 4.4, 15.0, -11.4), 1.1, M.chrome, 10, "spot_lamp_shell")
        m.panel("lights", [(s * 4.4 - 1, 14.0, -13.1), (s * 4.4 + 1, 14.0, -13.1), (s * 4.4 + 1, 16.0, -13.1), (s * 4.4 - 1, 16.0, -13.1)], round_lens(s * 4.4, 15.0, 1.0), out=(0, 0, -1), name="spot_lamp")
        m.rod("trim", (s * 0.8, 15.2, -11.4), (s * 4.0, 15.0, -12.0), 0.22, M.chrome, "spot_lamp_bar")
    m.ring("fork", (0, 7, -13), 7.6, 8.0, 1.9, 10, M.chrome, 0, "front_fender", "crfender", start=-74, arc=136)
    for s in (-1, 1):
        m.ring("fork", (s * 1.8, 7, -13), 7.0, 7.7, 0.15, 10, M.chrome, 0, "front_fender_side", "crfside", start=-74, arc=136)
        m.rod("fork", (s * 2.0, 7.2, -13), (s * 1.9, 13.4, -9.0), 0.25, M.chrome, "fender_stay")
    bike_wheel(m, "wheel_fl", 7, -13, 7, 2.6, "wire", (206, 209, 215), parent="fork", rotor=2.6, white=True, rim=0.7, n=20)
    bike_wheel(m, "wheel_rl", 6, 13, 6, 4.0, "wire", (206, 209, 215), rotor=2.2, both=False, white=True, rim=0.66)
    m.door = (4.0, 14.6, -4.2, 1.7)
    return m


def dirt_bike():
    m = Model("dirt_bike", "Dirt Bike", [eye(0, 18, 3)])
    WHITE = M.coat((238, 239, 242))
    # ---- tank, shrouds, side panels, high tail
    blob(m, [
        (-7.6, [(1.6, 14.6), (2.4, 15.6), (2.2, 17.2), (1.2, 18.2), (0, 18.4)]),
        (-4.0, [(2.2, 14.0), (3.0, 15.4), (2.6, 17.4), (1.4, 18.4), (0, 18.6)]),
        (0.0, [(1.8, 14.2), (2.3, 15.2), (2.0, 16.6), (1.2, 17.4), (0, 17.5)])], name="tank")
    P.tube(m, "trim", (0, 18.2, -4.6), (0, 19.3, -4.6), 0.8, M.flat((206, 40, 36), 0.03), 8, "fuel_cap")
    num = M.Sheet("zy", -14, 8, 14, 22)
    num.read, num.about = True, 6.4
    num.text(6.4, 13.8, "7", (26, 26, 30), 0.62, bold=True)
    for s in (-1, 1):
        # a pointed shroud either side of the radiator
        m.panel("body", [(s * 4.2, 17.6, -9.6), (s * 4.6, 12.2, -8.4), (s * 4.0, 11.4, -6.4), (s * 2.9, 14.6, -0.6), (s * 2.7, 17.4, -2.4)], M.paint, out=(s, 0.1, 0), back=BLACK, name="shroud")
        m.panel("trim", [(s * 4.36, 16.2, -9.0), (s * 4.62, 13.2, -8.4), (s * 3.4, 14.6, -2.6), (s * 3.2, 15.6, -2.8)], M.coat((24, 74, 176)), out=(s, 0.1, 0), name="shroud_stripe")
        m.box("trim", s * 2.7 - 1.2, 11.4, -7.8, s * 2.7 + 1.2, 16.0, -6.8, M.mesh((22, 23, 26), (92, 95, 101), 0.75), name="radiator")
        m.panel("body", [(s * 2.4, 16.4, 2.4), (s * 3.0, 11.6, 3.4), (s * 2.9, 11.6, 8.4), (s * 2.1, 16.8, 11.0)], M.paint, out=(s, 0, 0), back=BLACK, name="side_panel")
        m.panel("trim", [(s * 2.72, 15.8, 3.6), (s * 3.12, 11.9, 4.2), (s * 3.02, 11.9, 8.2), (s * 2.6, 15.8, 9.0)], _numbered(WHITE, num), out=(s, 0, 0), name="side_number")
        # frame, footpegs, swingarm
        m.rod("trim", (s * 0.8, 17.4, -8.6), (s * 1.6, 5.0, -7.0), 0.45, BLACK, "downtube")
        m.rod("trim", (s * 1.6, 5.0, -7.0), (s * 2.0, 4.4, 2.6), 0.45, BLACK, "frame")
        m.rod("trim", (s * 2.0, 4.4, 2.6), (s * 1.9, 14.6, 3.6), 0.5, BLACK, "frame")
        m.rod("trim", (s * 1.7, 13.0, 3.6), (s * 1.6, 16.2, 14.0), 0.35, BLACK, "subframe")
        m.rod("trim", (s * 1.9, 7.4, 2.6), (s * 1.9, 7.0, 11.8), (0.7, 0.4), M.alu, "swingarm")
        m.box("trim", s * 1.9 - 0.5, 6.2, 10.4, s * 1.9 + 0.5, 7.9, 12.6, M.alu, name="axle_block")
        m.box("trim", s * 3.6 - 1.3, 7.2, 0.6, s * 3.6 + 1.3, 7.8, 2.2, M.slats((186, 189, 196), (62, 64, 70), 0.5, 0.25, vertical=True), name="peg")
        winker(m, s, 2.0, 15.8, 19.0, front=False, stalk=1.4)
    blob(m, [(8.6, [(1.8, 16.0), (2.1, 16.6), (1.8, 17.0), (0, 17.3)]), (15.0, [(1.7, 16.9), (2.0, 17.4), (1.7, 17.8), (0, 18.1)]), (21.4, [(0.9, 18.2), (1.1, 18.5), (0.9, 18.8), (0, 18.9)])], name="rear_fender")
    m.panel("trim", [(-1.8, 16.0, 8.8), (1.8, 16.0, 8.8), (0.9, 18.2, 21.2), (-0.9, 18.2, 21.2)], BLACK, out=(0, -1, 0), name="undertail")
    seat_pad(m, [(-4.6, [(1.2, 17.0), (1.5, 17.8), (1.1, 18.6), (0, 18.8)]), (0.0, [(1.8, 16.2), (2.2, 17.1), (1.7, 18.0), (0, 18.2)]), (9.0, [(1.8, 16.4), (2.2, 17.3), (1.7, 18.2), (0, 18.4)]), (12.0, [(1.4, 17.0), (1.7, 17.6), (1.3, 18.2), (0, 18.3)])], M.leather((36, 60, 140)))
    # ---- engine
    fins = M.slats((150, 153, 160), (52, 54, 60), 0.75, 0.42)
    m.box("trim", -2.3, 4.6, -5.6, 2.3, 9.6, 2.2, CAST, name="crankcase")
    P.tube(m, "trim", (2.1, 6.8, -1.0), (3.1, 6.8, -1.0), 2.0, M.flat((170, 140, 90), 0.05), 10, "clutch_cover")
    P.tube(m, "trim", (-3.0, 6.8, -2.6), (-2.1, 6.8, -2.6), 1.7, M.flat((170, 140, 90), 0.05), 10, "stator_cover")
    with m.placed((-8, 0, 0), (0, 9, -3.6)):
        m.box("trim", -1.9, 9.2, -5.4, 1.9, 13.0, -1.8, fins, name="cylinder")
        m.box("trim", -2.1, 13.0, -5.6, 2.1, 14.6, -1.6, M.alu, name="cylinder_head")
        m.box("trim", -0.5, 14.4, -4.2, 0.5, 15.4, -3.2, M.flat((206, 40, 36), 0.03), name="spark_plug")
    m.box("trim", -2.4, 3.0, -7.0, 2.4, 3.8, 2.6, M.alu, name="skid_plate")
    m.box("trim", -2.4, 3.2, -7.4, 2.4, 6.6, -6.8, M.alu, rot=(-14, 0, 0), name="skid_plate")
    p = [(1.0, 13.0, -5.2), (1.8, 11.0, -7.6), (3.0, 9.8, -6.4), (3.4, 10.8, -1.0), (3.3, 12.6, 2.6)]
    for a, d in zip(p, p[1:]):
        m.rod("trim", a, d, 0.55, M.flat((176, 160, 132), 0.06), "header", square=False)
    with m.placed((-12, 0, 0), (3.6, 13.0, 3.0)):
        P.tube(m, "trim", (3.7, 13.0, 2.6), (3.7, 13.0, 13.4), 1.15, M.alu, 8, "silencer")
        P.tube(m, "trim", (3.7, 13.0, 13.2), (3.7, 13.0, 14.0), 0.7, BLACK, 8, "silencer_tip")
        m.box("trim", 4.75, 12.4, 5.6, 4.95, 13.6, 10.2, M.flat((206, 40, 36), 0.03), name="silencer_badge")
    m.rod("trim", (0, 7.6, 4.4), (0, 14.2, 2.4), 0.45, M.chrome, "shock")
    for i in range(6):
        P.tube(m, "trim", (0, 8.4 + i * 0.9, 4.1 - i * 0.28), (0, 8.8 + i * 0.9, 4.1 - i * 0.28), 1.0, M.flat((240, 200, 50), 0.03), 8, "shock_spring", "dbspring")
    for y in (7.9, 6.0):
        m.box("trim", -2.5, y - 0.3, 2.8, -2.26, y + 0.3, 11.0, M.slats((156, 130, 60), (44, 44, 48), 0.5, 0.25, vertical=True), name="chain")
    m.rod("trim", (-2.6, 7.0, -3.4), (-3.6, 7.0, -5.0), 0.25, M.chrome, "gear_lever")
    m.rod("trim", (2.8, 9.8, 0.4), (3.6, 13.4, 1.4), 0.3, M.chrome, "kick_start")
    m.box("lights", -0.9, 17.4, 20.8, 0.9, 18.4, 21.6, M.red, name="taillight")
    # ---- fork: long travel, a high fender, a number board, wide bars with a pad
    m.bone("fork", (0, 7, -12))
    with m.placed((26, 0, 0), (0, 7, -13)):
        for s in (-1, 1):
            P.tube(m, "fork", (s * 2.2, 5.8, -13), (s * 2.2, 13.0, -13), 0.65, M.chrome, 8, "fork_slider")
            m.box("fork", s * 2.2 - 0.9, 5.4, -14.0, s * 2.2 + 0.9, 11.4, -13.4, M.coat((238, 239, 242)), name="fork_guard")
            P.tube(m, "fork", (s * 2.2, 12.6, -13), (s * 2.2, 22.6, -13), 0.95, GOLD, 8, "fork_tube")
            m.box("fork", s * 2.2 - 0.8, 5.0, -13.8, s * 2.2 + 0.8, 6.8, -12.2, M.alu, name="fork_foot")
            m.rod("fork", (s * 1.2, 24.2, -13), (s * 4.4, 25.4, -13), 0.4, M.flat((206, 40, 36), 0.03), "bars")
            m.rod("fork", (s * 4.4, 25.4, -13), (s * 7.0, 25.4, -12.4), 0.4, M.flat((206, 40, 36), 0.03), "bars")
            m.box("fork", s * 7.4 - 2.0, 24.6, -14.9, s * 7.4 + 2.0, 26.6, -14.4, M.coat((238, 239, 242)), rot=(0, -s * 14, 0), name="hand_guard")
        m.box("fork", -3.2, 18.6, -14.2, 3.2, 19.6, -11.8, BLACK, name="clamp_low")
        m.box("fork", -3.2, 22.2, -14.2, 3.2, 23.1, -11.8, M.alu, name="clamp_top")
        m.box("fork", -1.6, 23.0, -13.6, 1.6, 24.4, -12.4, M.alu, name="bar_mount")
        m.rod("fork", (-3.6, 26.0, -13), (3.6, 26.0, -13), 0.25, M.flat((206, 40, 36), 0.03), "crossbar")
        m.box("fork", -2.6, 25.4, -13.7, 2.6, 26.8, -12.3, M.on(M.flat((206, 40, 36), 0.04), M.label("R", (246, 246, 242), None, size=0.18)), name="bar_pad")
        grips(m, "fork", 7.0, 9.6, 25.4, -12.2)
    with m.placed((26, 0, 0), (0, 7, -13)):
        m.panel("fork", [(-1.6, 17.6, -14.7), (1.6, 17.6, -14.7), (2.9, 19.6, -14.7), (2.7, 24.4, -14.7), (-2.7, 24.4, -14.7), (-2.9, 19.6, -14.7)], _numbered_front(WHITE), out=(0, 0, -1), back=BLACK, name="number_board")
    m.box("lights", -1.5, 12.4, -16.6, 1.5, 14.4, -15.6, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
    m.box("trim", -1.8, 12.1, -16.3, 1.8, 14.7, -14.6, M.black, name="headlight_shell")
    m.rod("trim", (0, 13.6, -14.8), (0, 15.6, -9.0), 0.4, BLACK, "headlight_arm")
    for s in (-1, 1):
        winker(m, s, 2.8, 13.4, -15.4, stalk=1.2)
    blob(m, [(-21.6, [(0.8, 15.5), (1.1, 15.8), (0.9, 16.1), (0, 16.3)]), (-17.0, [(1.6, 16.1), (2.1, 16.5), (1.8, 17.0), (0, 17.3)]), (-10.6, [(1.7, 15.7), (2.1, 16.1), (1.8, 16.6), (0, 16.9)])], "fork", WHITE, name="front_fender")
    m.panel("fork", [(-0.8, 15.5, -21.4), (0.8, 15.5, -21.4), (1.6, 16.1, -17.0), (-1.6, 16.1, -17.0)], BLACK, out=(0, -1, 0), name="front_fender")
    m.panel("fork", [(-1.6, 16.1, -17.0), (1.6, 16.1, -17.0), (1.7, 15.7, -10.8), (-1.7, 15.7, -10.8)], BLACK, out=(0, -1, 0), name="front_fender")
    bike_wheel(m, "wheel_fl", 7, -12, 7, 2.2, "wire", (200, 203, 210), parent="fork", tread="lug", rotor=2.3, both=False, rim=0.76, n=20)
    bike_wheel(m, "wheel_rl", 7, 11, 7, 2.8, "wire", (200, 203, 210), tread="lug", rotor=2.0, both=False, rim=0.7, n=20)
    m.door = (3.2, 13.8, 6.4, 0.0)
    return m


def _numbered(base, sheet):
    def f(F, rgba):
        base(F, rgba)
        sheet(F, rgba)
    return f


def _numbered_front(base):
    lab = M.label("7", (26, 26, 30), None, size=0.62, bold=True)

    def f(F, rgba):
        base(F, rgba)
        lab(F, rgba)
    return f


def scooter():
    m = Model("scooter", "Scooter", [eye(0, 13, 6)])
    tan = M.leather((150, 98, 56), seam=1.0)
    cream = M.coat((240, 234, 218))
    # ---- the leg shield, curled at its edges, and the step-through floor
    with m.placed((10, 0, 0), (0, 5, -8)):
        for (xa, za), (xb, zb) in (((0, -8.8), (2.6, -8.6)), ((2.6, -8.6), (4.6, -7.6)), ((4.6, -7.6), (5.3, -6.2))):
            for s in (-1, 1):
                top = lambda x: 17.6 - 0.10 * x * x
                m.panel("body", [(s * xa, 4.6, za), (s * xb, 4.6, zb), (s * xb, top(xb), zb), (s * xa, top(xa), za)], M.paint, out=(s * (xb > 2.7) * 0.6 + 0.001, 0, -1) if xb < 5 else (s, 0, 0), back=cream, name="leg_shield")
        for s in (-1, 1):
            pts = [(s * 5.35, 5.0, -6.1), (s * 5.35, 14.6, -6.1), (s * 2.6, 17.0, -8.5), (0, 17.7, -8.7)]
            for a, d in zip(pts, pts[1:]):
                m.rod("trim", a, d, 0.28, M.chrome, "shield_edge")
        m.box("body", -1.5, 7.0, -9.8, 1.5, 15.4, -8.6, M.paint_edged, name="horncast")
        m.box("trim", -1.1, 12.6, -10.0, 1.1, 14.8, -9.6, M.slats((206, 209, 215), (40, 41, 45), 0.6, 0.35), name="horn_grille")
        m.box("trim", -1.7, 8.4, -10.0, 1.7, 9.4, -9.7, M.on(M.chrome, M.label("R", (30, 30, 34), None, size=0.12)), name="badge")
        m.box("trim", -3.6, 9.0, -8.2, 3.6, 13.6, -6.0, cream, name="glove_box")
        m.box("trim", -0.6, 13.0, -6.1, 0.6, 13.6, -5.7, M.chrome, name="glove_box_latch")
    blob(m, [(-8.2, [(4.0, 3.6), (4.6, 4.2), (4.6, 5.0), (0, 5.1)]), (2.0, [(4.0, 3.6), (4.6, 4.2), (4.6, 5.0), (0, 5.1)])], name="floorboard")
    m.panel("trim", [(-4.0, 3.6, -8.0), (4.0, 3.6, -8.0), (4.0, 3.6, 2.0), (-4.0, 3.6, 2.0)], BLACK, out=(0, -1, 0), name="underside")
    for x in (-3.2, -1.6, 0, 1.6, 3.2):
        m.box("trim", x - 0.35, 5.0, -7.4, x + 0.35, 5.45, 1.6, M.black, name="floor_strip")
    # ---- the back: a rounded body with a bulge each side
    blob(m, [
        (0.8, [(2.2, 4.8), (3.0, 6.0), (2.9, 9.0), (2.4, 11.2), (0, 11.4)]),
        (4.0, [(2.8, 5.2), (3.6, 6.8), (3.4, 9.6), (2.6, 11.6), (0, 11.8)]),
        (10.0, [(2.6, 6.6), (3.4, 7.8), (3.2, 9.8), (2.4, 11.4), (0, 11.6)]),
        (14.2, [(1.4, 7.8), (1.9, 8.6), (1.8, 9.6), (1.2, 10.4), (0, 10.6)])], name="cowl")
    for s in (-1, 1):
        secs = [(1.6, 3.2, 6.6, 8.4), (3.4, 5.2, 4.8, 10.0), (7.0, 5.9, 4.2, 10.4), (10.6, 5.2, 5.0, 10.0), (13.2, 3.2, 6.8, 8.6)]
        for (z0, x0, l0, h0), (z1, x1, l1, h1) in zip(secs, secs[1:]):
            m0, m1 = (l0 + h0) / 2, (l1 + h1) / 2
            for (ya, xa), (yb, xb), (yc, xc), (yd, xd), o in (((l0, x0 - 1.0), (m0, x0), (m1, x1), (l1, x1 - 1.0), -0.5), ((m0, x0), (h0, x0 - 1.1), (h1, x1 - 1.1), (m1, x1), 0.6)):
                m.surface("body", np.array([(s * xa, ya, z0), (s * xb, yb, z0), (s * xc, yc, z1), (s * xd, yd, z1)]), M.paint, name="side_cowl", out=(s, o, 0))
        m.box("trim", s * 5.75 - 0.15, 7.0, 4.4, s * 5.75 + 0.2, 7.5, 10.0, M.chrome, name="cowl_trim")
        for i in range(4):
            m.box("trim", s * 5.55 - 0.15, 8.4, 5.0 + i * 1.2, s * 5.55 + 0.1, 9.6, 5.5 + i * 1.2, M.void, name="cowl_louvre")
        winker(m, s, 2.6, 9.6, 13.4, front=False, stalk=1.0)
    # ---- saddle, chrome rack, spare details
    seat_pad(m, [(0.2, [(1.4, 11.4), (1.8, 12.0), (1.4, 12.7), (0, 12.9)]), (3.0, [(2.6, 11.4), (3.2, 12.2), (2.6, 13.0), (0, 13.1)]), (7.4, [(2.6, 11.6), (3.2, 12.5), (2.6, 13.4), (0, 13.6)]), (11.6, [(2.0, 11.8), (2.4, 12.6), (2.0, 13.3), (0, 13.5)])], tan)
    for s in (-1, 1):
        m.rod("trim", (s * 2.4, 11.4, 10.6), (s * 2.6, 13.0, 12.4), 0.25, M.chrome, "rack")
        m.rod("trim", (s * 2.6, 13.0, 12.4), (s * 2.6, 13.0, 16.4), 0.25, M.chrome, "rack")
    for x in (-1.3, 0, 1.3):
        m.rod("trim", (x, 13.0, 12.4), (x, 13.0, 16.4), 0.2, M.chrome, "rack")
    for z in (12.4, 16.4):
        m.rod("trim", (-2.8, 13.0, z), (2.8, 13.0, z), 0.25, M.chrome, "rack")
    m.box("trim", 1.2, 2.4, 3.6, 3.8, 6.4, 10.0, CAST, name="engine")
    P.tube(m, "trim", (3.6, 4.0, 9.0), (4.2, 4.0, 9.0), 1.7, M.slats((150, 153, 160), (52, 54, 60), 0.6, 0.35), 8, "fan_cover")
    P.tube(m, "trim", (-3.0, 3.4, 5.0), (-3.0, 3.4, 11.4), 1.05, BLACK, 8, "muffler")
    P.tube(m, "trim", (-3.0, 3.6, 11.2), (-3.0, 3.6, 12.8), 0.45, M.chrome, 6, "exhaust")
    m.rod("trim", (-1.6, 3.4, 0.6), (-3.4, 1.4, 2.4), 0.3, M.chrome, "kickstand")
    m.box("trim", -1.5, 8.6, 13.8, 1.5, 10.2, 14.6, M.chrome, name="taillight_shell")
    m.box("lights", -1.2, 8.8, 14.3, 1.2, 10.0, 15.0, M.red, name="taillight")
    m.ring("trim", (0, 4, 9), 4.4, 4.7, 1.4, 5, BLACK, 0, "rear_mudguard", "scmud", start=30, arc=70)
    tail_plate(m, 6.7, 14.8)
    # ---- fork, round lamp on the handlebars, mirrors
    m.bone("fork", (0, 4, -10))
    with m.placed((18, 0, 0), (0, 4, -10)):
        m.rod("fork", (-1.9, 3.6, -10), (-1.9, 9.6, -10), 0.55, M.chrome, "fork_link")
        m.rod("fork", (1.9, 3.6, -10), (1.9, 9.6, -10), 0.55, M.chrome, "fork_link")
        m.box("fork", -2.4, 9.2, -10.8, 2.4, 10.4, -9.2, M.chrome, name="fork_yoke")
        P.tube(m, "fork", (0, 10.0, -10), (0, 19.4, -10), 0.7, M.chrome, 8, "column")
        m.box("fork", -2.2, 18.8, -11.6, 2.2, 21.4, -8.8, cream, name="headset")
        m.box("fork", -1.6, 21.2, -10.8, 1.6, 21.8, -9.0, cream, name="headset")
        m.box("fork", -1.3, 21.5, -10.4, 1.3, 22.0, -9.2, {"*": M.chrome, "up": P.gauges("round")}, name="speedometer")
        for s in (-1, 1):
            m.rod("fork", (s * 2.0, 20.2, -10.2), (s * 4.6, 20.4, -9.8), 0.5, cream, "bars")
            m.rod("fork", (s * 4.0, 20.6, -10.0), (s * 5.4, 24.0, -9.8), 0.2, M.chrome, "bar_mirror_stalk")
            P.tube(m, "fork", (s * 5.8, 24.6, -10.2), (s * 5.8, 24.6, -9.6), 1.35, M.chrome, 10, "bar_mirror")
            P.roundel(m, "fork", (s * 5.8, 24.6, -9.54), 2, 1, 1.08, P.looking, "bar_mirror_glass")
        grips(m, "fork", 4.9, 7.2, 20.4, -9.7)
    m.ring("fork", (0, 4, -10), 4.6, 5.0, 1.9, 8, cream, 0, "front_fender", "scfender", start=-86, arc=150)
    for s in (-1, 1):
        m.ring("fork", (s * 1.75, 4, -10), 3.6, 4.7, 0.2, 8, cream, 0, "front_fender_side", "scfside", start=-86, arc=150)
        winker(m, s, 3.4, 15.0, -9.6, stalk=1.0)
    P.tube(m, "trim", (0, 17.2, -9.4), (0, 17.2, -6.0), 1.9, M.chrome, 12, "headlight_shell")
    m.panel("lights", [(-1.6, 15.6, -9.5), (1.6, 15.6, -9.5), (1.6, 18.8, -9.5), (-1.6, 18.8, -9.5)], round_lens(0, 17.2, 1.6), out=(0, 0, -1), name="headlight")
    bike_wheel(m, "wheel_fl", 4, -10, 4, 2.2, "cast", (206, 209, 215), parent="fork", white=True, rim=0.62, spokes=4, n=16)
    bike_wheel(m, "wheel_rl", 4, 9, 4, 2.2, "cast", (206, 209, 215), white=True, rim=0.62, spokes=4, n=16)
    m.door = (5.9, 7.6, 7.0, 0.0)
    return m


def electric_moped():
    m = Model("electric_moped", "Electric Moped", [eye(0, 13, 5), eye(0, 13, 12)])
    GREEN = (60, 220, 130)
    glow = M.flat(GREEN, 0.02, edged=False)
    graph = M.flat((52, 54, 60), 0.05)
    # ---- a clean, creased front shield
    with m.placed((10, 0, 0), (0, 5, -9)):
        for s in (-1, 1):
            m.panel("body", [(0, 4.8, -10.2), (s * 3.0, 4.8, -9.8), (s * 3.4, 17.0, -9.6), (0, 18.0, -10.0)], M.paint, out=(s * 0.1, 0, -1), back=graph, name="leg_shield")
            m.panel("body", [(s * 3.0, 4.8, -9.8), (s * 4.8, 5.6, -7.8), (s * 5.0, 15.0, -7.4), (s * 3.4, 17.0, -9.6)], M.paint, out=(s, 0, -0.8), back=graph, name="leg_shield")
            m.panel("trim", [(s * 4.8, 5.6, -7.8), (s * 4.6, 6.0, -6.6), (s * 4.8, 14.4, -6.2), (s * 5.0, 15.0, -7.4)], graph, out=(s, 0, 0.3), back=graph, name="shield_edge")
            m.panel("lights", [(s * 3.2, 8.0, -9.85), (s * 3.5, 8.0, -9.6), (s * 3.75, 16.0, -9.4), (s * 3.45, 16.0, -9.65)], glow, out=(s * 0.6, 0, -1), name="accent_light")
        m.box("trim", -1.6, 5.0, -10.6, 1.6, 12.6, -9.6, graph, name="front_panel")
        m.box("trim", -3.4, 7.0, -9.4, 3.4, 13.0, -6.6, graph, name="glove_box")
        m.box("lights", -0.7, 11.6, -6.7, 0.7, 12.4, -6.4, glow, name="usb_port")
        # a ring of light round the badge
        m.ring("lights", (0, 14.6, -10.3), 1.35, 1.75, 0.2, 14, M.flat((236, 244, 255), 0.01, edged=False), 2, "drl_ring", "edrl")
        m.box("trim", -0.8, 13.8, -10.5, 0.8, 15.4, -10.0, M.on(M.chrome, M.label("R", (30, 30, 34), None, size=0.18)), name="badge")
    blob(m, [(-9.0, [(3.4, 3.6), (4.4, 4.2), (4.4, 5.0), (0, 5.05)]), (3.0, [(3.4, 3.6), (4.4, 4.2), (4.4, 5.0), (0, 5.05)])], name="floorboard")
    m.panel("trim", [(-3.4, 3.6, -8.8), (3.4, 3.6, -8.8), (3.4, 3.6, 3.0), (-3.4, 3.6, 3.0)], BLACK, out=(0, -1, 0), name="underside")
    m.box("trim", -3.6, 5.0, -8.0, 3.6, 5.4, 2.4, {"*": M.black, "up": M.slats((58, 60, 66), (34, 35, 38), 1.0, 0.6)}, name="floor_mat")
    # ---- the tail: a tapering body, a battery behind a window
    blob(m, [
        (1.8, [(2.6, 4.8), (3.8, 5.6), (4.0, 9.6), (3.2, 11.8), (0, 12.0)]),
        (6.0, [(3.0, 5.6), (4.4, 6.8), (4.5, 10.0), (3.4, 12.0), (0, 12.2)]),
        (11.0, [(2.8, 7.4), (3.9, 8.4), (3.9, 10.6), (3.0, 12.2), (0, 12.4)]),
        (16.4, [(1.8, 9.6), (2.4, 10.2), (2.4, 11.2), (1.8, 12.2), (0, 12.4)])], name="tail")
    for s in (-1, 1):
        m.panel("trim", [(s * 4.25, 6.4, 3.0), (s * 4.35, 9.8, 3.0), (s * 4.5, 9.8, 8.0), (s * 4.45, 7.4, 8.0)], graph, out=(s, 0, 0), name="battery_cover")
        for i in range(4):
            m.panel("lights", [(s * 4.45, 7.7, 3.6 + i * 1.05), (s * 4.5, 9.0, 3.6 + i * 1.05), (s * 4.55, 9.0, 4.3 + i * 1.05), (s * 4.5, 7.7, 4.3 + i * 1.05)], glow, out=(s, 0, 0), name="battery_gauge")
        m.rod("trim", (s * 2.8, 12.4, 10.4), (s * 3.4, 13.6, 12.0), 0.3, graph, "grab_rail")
        m.rod("trim", (s * 3.4, 13.6, 12.0), (s * 3.2, 13.8, 17.4), 0.3, graph, "grab_rail")
        m.rod("trim", (s * 1.9, 6.0, 4.6), (s * 1.9, 4.0, 11.6), 0.5, M.alu, "swingarm")
        m.rod("trim", (s * 2.3, 4.6, 10.6), (s * 2.3, 9.6, 8.6), 0.35, M.chrome, "shock")
        for i in range(4):
            P.tube(m, "trim", (s * 2.3, 5.8 + i * 0.9, 10.1 - i * 0.36), (s * 2.3, 6.2 + i * 0.9, 10.1 - i * 0.36), 0.7, M.flat(GREEN, 0.03), 6, "shock_spring", "empring")
        m.rod("trim", (s * 2.6, 5.6, 6.6), (s * 4.8, 5.8, 7.0), 0.3, M.alu, "rear_peg")
        winker(m, s, 3.0, 9.8, 15.6, front=False, stalk=1.2)
    m.rod("trim", (-3.2, 13.8, 17.4), (3.2, 13.8, 17.4), 0.3, graph, "grab_rail")
    seat_pad(m, [(1.4, [(1.8, 11.8), (2.3, 12.4), (1.8, 13.0), (0, 13.1)]), (4.6, [(2.8, 11.8), (3.4, 12.5), (2.7, 13.2), (0, 13.2)]), (8.6, [(2.8, 12.0), (3.4, 12.9), (2.7, 13.8), (0, 14.0)]), (16.8, [(2.2, 12.2), (2.7, 13.1), (2.1, 13.9), (0, 14.1)])], M.leather((48, 49, 54), seam=1.0))
    # ---- lamps and plate
    m.box("lights", -2.2, 10.2, 16.2, 2.2, 11.2, 16.9, M.red, name="taillight")
    m.box("trim", -1.6, 8.0, 14.6, 1.6, 10.2, 16.4, graph, name="plate_hanger")
    tail_plate(m, 7.6, 16.7)
    m.ring("trim", (0, 4, 11), 4.5, 4.8, 1.4, 6, graph, 0, "rear_mudguard", "emmud", start=-10, arc=90)
    m.box("trim", -1.0, 4.4, 1.2, 1.0, 6.4, 5.4, graph, name="frame")
    m.rod("trim", (-1.6, 3.8, 0.0), (-3.4, 1.4, 1.8), 0.3, M.alu, "kickstand")
    # ---- fork, a square lamp, a wide screen between the bars
    m.bone("fork", (0, 4, -11))
    with m.placed((18, 0, 0), (0, 4, -11)):
        for s in (-1, 1):
            P.tube(m, "fork", (s * 1.9, 3.4, -11), (s * 1.9, 8.0, -11), 0.75, graph, 8, "fork_slider")
            P.tube(m, "fork", (s * 1.9, 7.6, -11), (s * 1.9, 10.4, -11), 0.5, M.chrome, 8, "fork_tube")
            m.rod("fork", (s * 2.4, 20.6, -11.0), (s * 4.8, 21.0, -10.6), 0.45, graph, "bars")
            m.rod("fork", (s * 4.0, 21.0, -10.8), (s * 5.4, 24.0, -10.6), 0.2, M.black, "bar_mirror_stalk")
            m.box("fork", s * 5.8 - 1.4, 23.8, -11.1, s * 5.8 + 1.4, 25.4, -10.4, M.black, name="bar_mirror")
            m.box("fork", s * 5.8 - 1.2, 24.0, -10.45, s * 5.8 + 1.2, 25.2, -10.3, {"*": M.black, "south": P.looking}, name="bar_mirror_glass")
        m.box("fork", -2.6, 10.2, -11.8, 2.6, 11.4, -10.2, graph, name="fork_yoke")
        P.tube(m, "fork", (0, 11.0, -11), (0, 19.6, -11), 0.7, graph, 8, "column")
        m.box("fork", -2.8, 19.2, -12.4, 2.8, 21.8, -9.6, graph, name="headset")
        m.box("fork", -2.2, 21.7, -11.8, 2.2, 22.2, -9.8, M.black, rot=(-18, 0, 0), name="display_shell")
        m.box("fork", -1.9, 22.1, -11.5, 1.9, 22.3, -10.1, {"*": M.black, "up": P.screen("map")}, rot=(-18, 0, 0), pivot=(0, 21.95, -10.8), name="display")
        grips(m, "fork", 5.0, 7.2, 21.0, -10.5)
    m.ring("fork", (0, 4, -11), 4.5, 4.85, 1.6, 8, graph, 0, "front_fender", "emfender", start=-70, arc=130)
    m.box("trim", -2.4, 16.8, -10.8, 2.4, 20.2, -7.0, graph, name="headlight_shell")
    m.box("lights", -2.0, 17.2, -11.2, 2.0, 19.8, -10.5, M.lens((236, 242, 252), core=(255, 255, 255)), name="headlight")
    for s in (-1, 1):
        winker(m, s, 3.2, 18.2, -9.4, stalk=1.0)
    bike_wheel(m, "wheel_fl", 4, -11, 4, 2.0, "cast", (46, 48, 53), parent="fork", rim=0.68, spokes=5, rotor=1.7, n=16)
    bike_wheel(m, "wheel_rl", 4, 11, 4, 2.4, "cast", (46, 48, 53), rim=0.68, spokes=5, n=16)
    P.tube(m, "wheel_rl", (-1.3, 4, 11), (1.3, 4, 11), 1.7, M.alu, 12, "hub_motor")
    m.door = (4.75, 8.2, 9.4, 0.0)
    return m


MODELS = {f.__name__: f for f in (sport_bike, cruiser, dirt_bike, scooter, electric_moped)}
