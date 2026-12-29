"""What off-road toys stand on: rims, tires, brakes, and a snowmobile's skis, skid and track. A wheel's made about its hub, its outside to +x; a ski about its spindle."""
import math

import numpy as np

import mats as M
import parts as P
import toy_dims as D
from bike_frames import path, spring
from bike_wheels import ALU, BLACK, FLAT, IRON, PAINT, ZERO, rotor, treadface, wall, woven
from custom_frames import bolt, coated, tube

RUB = M.flat((33, 33, 35), 0.08)
GOLD = M.brushed((214, 170, 74), 0.06)
STRAW = M.flat((206, 172, 96), 0.05)


def segments(r):
    return 12 if r < 3.5 else 16 if r < 5.6 else 18


# ---------------------------------------------------------------- tires

def carcass(m, w, face, square=0.62, letters=None, band=None, bald=False, tall=0.0):
    r, R, h, n = w.r - tall, w.rim, w.w / 2, segments(w.r)
    m.ring("trim", ZERO, r - 1.0, r - 0.34, h, n, {"*": M.rubber, "up": treadface(face, h)}, 0, "tire_tread", "shoulder")
    m.ring("trim", ZERO, r - 0.45, r, h * square, n, {"*": M.rubber, "up": treadface(face, h * square)}, 0, "tire_tread", "tread")
    side = wall(r - 0.2, R, letters, band, bald)
    for turn in (0, 180):
        with m.placed((0, turn, 0)):
            P.disc(m, "trim", ZERO, -h, r - 0.4, side, R - 0.12, "wall", "tire_wall")
    return r, h, n


def knobs(lug, block=0.36, long=0.46, every=1, letters=None, tall=None):
    """Lugs all round: a row down the middle and a row on each shoulder, turn about."""
    def f(m, w):
        up = lug if tall is None else tall
        r, h, n = carcass(m, w, "road", letters=letters, tall=min(up, 0.5) * 0.5)
        n = n + 2 if every == 1 else n
        L = long * w.r / 4.6
        for i in range(n):
            with m.placed((-360.0 * (i + 0.5) / n, 0, 0)):
                if i % 2:
                    for s in (-1, 1):
                        m.box("trim", s * h * 0.62 - h * 0.34, r - 0.7, -L, s * h * 0.62 + h * 0.34, r - 0.15 + lug, L, RUB, name="knob", share="knobside")
                else:
                    m.box("trim", -h * block, r - 0.2, -L * 1.1, h * block, r + lug, L * 1.1, RUB, name="knob", share="knob")
    return "toy_wheel", f


def mud(m, w):
    """Bars in a chevron, as deep as a finger's long."""
    r, h, n = carcass(m, w, "road", letters=(214, 214, 208), tall=0.3)
    for i in range(n):
        for s in (-1, 1):
            with m.placed((-360.0 * (i + (0.5 if s > 0 else 0.0)) / n, 0, 0)):
                m.box("trim", s * h * 0.5 - h * 0.52, r - 0.5, -0.36, s * h * 0.5 + h * 0.52, r + 0.72, 0.36, RUB, rot=(0, s * 24, 0), pivot=(s * h * 0.5, r, 0), name="mud_lug", share="mudlug%d" % s)


def sand(m, w):
    """Scoops behind, to shovel with; and in front, one rib round the middle to steer by."""
    if w.front:
        r, h, n = carcass(m, w, "slick", tall=0.3)
        m.ring("trim", ZERO, r - 0.1, r + 0.55, 0.2, n, M.rubber, 0, "tire_rib", "rib")
        for s in (-1, 1):
            m.ring("trim", (s * h * 0.6, 0, 0), r - 0.35, r + 0.1, 0.14, n, M.rubber, 0, "tire_rib", "siderib")
        return
    r, h, n = carcass(m, w, "slick", tall=0.7)
    k = 9 if w.r < 5 else 11
    for i in range(k):
        with m.placed((-360.0 * i / k, 0, 0)):
            m.box("trim", -h * 0.34, r - 0.3, -0.22, h * 0.34, r + 1.15, 0.22, RUB, name="paddle", share="paddle")
            for s in (-1, 1):
                m.box("trim", s * h * 0.62 - h * 0.32, r - 0.4, -0.22, s * h * 0.62 + h * 0.32, r + 1.0, 0.22, RUB, rot=(0, -s * 26, 0), pivot=(s * h * 0.34, r, 0), name="paddle", share="paddle%d" % s)


def studs(m, w):
    """Snow blocks, with a steel point in every one."""
    r, h, n = carcass(m, w, "winter", letters=(150, 190, 226), tall=0.2)
    n += 4
    for i in range(n):
        with m.placed((-360.0 * (i + 0.5) / n, 0, 0)):
            for x in ((-0.62, 0.62) if i % 2 else (0.0,)):
                m.box("trim", x * h - h * 0.3, r - 0.3, -0.5, x * h + h * 0.3, r + 0.3, 0.5, RUB, name="knob", share="snowblock%d" % (x != 0))
                for q in (-0.14, 0.14):
                    m.box("trim", (x + q) * h - 0.12, r + 0.25, -0.12, (x + q) * h + 0.12, r + 0.62, 0.12, M.flat((216, 218, 224), 0.03), name="stud", share="istud")


def slick(m, w):
    carcass(m, w, "slick", 0.86, letters=(222, 196, 60))


def turf(m, w):
    """Little blocks, all alike, that don't leave a mark on a lawn."""
    carcass(m, w, "terrain", 0.84)


def worn(m, w):
    carcass(m, w, "bald", 0.8, bald=True)


# ---------------------------------------------------------------- rims

def barrel(m, w, bone="body", mat=None, deep=0.4, lips=True):
    R, h, n = w.rim, w.w / 2, 12
    m.ring(bone, ZERO, R - deep, R + 0.06, h * 0.9, n, mat or PAINT, 0, "rim", "barrel")
    if lips:
        for s in (-1, 1):
            m.ring(bone, (s * h * 0.92, 0, 0), R - 0.2, R + 0.16, h * 0.08, n, mat or PAINT, 0, "rim_lip", "lip")
    return R, h


def cap(m, w, x, r, mat):
    P.tube(m, "trim", (x - 0.4, 0, 0), (x + 0.4, 0, 0), r, mat, 10, "hub_cap", "hubcap")


def nuts(m, w, x, r, n=4):
    for i in range(n):
        t = 2 * math.pi * (i + 0.5) / n
        m.box("trim", x - 0.16, r * math.cos(t) - 0.2, r * math.sin(t) - 0.2, x + 0.22, r * math.cos(t) + 0.2, r * math.sin(t) + 0.2, M.steel, name="lug_nut", share="lug")


def face(m, w, x, mat, holes=0, at=0.62, size=0.18, slot=0.0, bone="body", dish=5.0):
    R = w.rim

    def f(F, rgba):
        rr, th = P.polar(F, ZERO)
        mat(F, rgba)
        rgba[..., :3] *= (0.9 + 0.12 * np.cos(rr / R * dish))[..., None]
        if holes:
            seg = 2 * math.pi / holes
            a = (th + seg / 2) % seg - seg / 2
            hole = (np.abs(rr - R * at) < R * size) & (np.abs(a) * rr < R * (slot or size)) if slot else np.hypot(rr * np.cos(a) - R * at, rr * np.sin(a)) < R * size
            rgba[..., 3] = np.where(hole, 0, 255)
    P.disc(m, bone, ZERO, x, R - 0.08, f, 0, "face", "rim_face")


def steel(m, w):
    R, h = barrel(m, w)
    face(m, w, h * 0.34, FLAT, 6, 0.7, 0.13)
    cap(m, w, h * 0.34, R * 0.26, IRON)
    nuts(m, w, h * 0.36, R * 0.42)


def beadlock(m, w):
    """A ring bolted on over the tire's edge, so that it can't come off however soft it is."""
    R, h = barrel(m, w, lips=False)
    m.ring("trim", (h * 0.96, 0, 0), R - 0.34, R + 0.42, 0.18, 14, M.brushed((206, 209, 215)), 0, "beadlock", "beadlock")
    for i in range(14):
        t = 2 * math.pi * i / 14
        r = R + 0.06
        m.box("trim", h * 0.96 + 0.14, r * math.cos(t) - 0.14, r * math.sin(t) - 0.14, h * 0.96 + 0.36, r * math.cos(t) + 0.14, r * math.sin(t) + 0.14, M.steel, name="bead_bolt", share="beadbolt")
    face(m, w, h * 0.42, FLAT, 5, 0.62, 0.2)
    cap(m, w, h * 0.42, R * 0.24, BLACK)
    nuts(m, w, h * 0.44, R * 0.36)


def cast(n, thick, mat=None, bone="body", twist=0.0, fork=False):
    def f(m, w):
        R, h = barrel(m, w)
        coat = mat or FLAT
        cap(m, w, h * 0.5, R * 0.28, coat if bone == "trim" else IRON)
        for i in range(n):
            with m.placed((360.0 * i / n, 0, 0)):
                for s in ((-1, 1) if fork else (0,)):
                    m.rod(bone, (h * 0.5, R * 0.16, 0), (h * 0.66, R - 0.24, s * R * 0.24 + twist * R), (0.34, R * thick), coat, "spoke", share="spoke%d" % s)
        nuts(m, w, h * 0.72, R * 0.2, 4)
    return "toy_wheel", f


def dish(m, w):
    """Chrome and as deep as a bucket."""
    R, h = barrel(m, w, "trim", M.chrome)
    face(m, w, -h * 0.3, M.chrome, 0, bone="trim", dish=7.0)
    m.ring("trim", (h * 0.3, 0, 0), R - 0.62, R - 0.34, h * 0.55, 12, M.chrome, 0, "rim", "dish")
    P.tube(m, "body", (-h * 0.3, 0, 0), (h * 0.36, 0, 0), R * 0.3, PAINT, 10, "hub_cap", "hubcap")
    P.tube(m, "trim", (h * 0.34, 0, 0), (h * 0.5, 0, 0), R * 0.18, M.chrome, 8, "hub_cap", "hubcap2")
    nuts(m, w, -h * 0.28, R * 0.5, 5)


def carbon(m, w):
    weave = M.on(M.flat((38, 39, 43), 0.03), woven)
    R, h = w.rim, w.w / 2
    m.ring("trim", ZERO, R - 0.4, R + 0.06, h * 0.9, 12, weave, 0, "rim", "barrel")
    for s in (-1, 1):
        m.ring("body", (s * h * 0.92, 0, 0), R - 0.2, R + 0.16, h * 0.08, 12, PAINT, 0, "rim_stripe", "lip")
    cap(m, w, h * 0.5, R * 0.24, GOLD)
    for i in range(6):
        with m.placed((60.0 * i, 0, 0)):
            m.rod("trim", (h * 0.5, R * 0.14, 0), (h * 0.7, R - 0.24, R * 0.1), (0.24, R * 0.13), weave, "spoke", share="cspoke")


# ---------------------------------------------------------------- brakes: inside the wheel, or on a bare axle

def size(w):
    """How big a disc there's room for, and how far in it goes."""
    return (1.75, 0.0) if isinstance(w, str) else (min(w.rim * 0.94, 2.4) * (1 if w.rim > 1.5 else 1.1), -w.w / 2 + 0.3)


def drum(m, w):
    r, x = size(w)
    P.tube(m, "trim", (x - 0.7, 0, 0), (x + 0.4, 0, 0), r * 0.92, M.on(ALU, M.slats((150, 153, 160), (86, 88, 94), 0.5, 0.25)), 12, "brake_drum")
    P.tube(m, "trim", (x - 1.0, 0, 0), (x - 0.7, 0, 0), r * 0.6, IRON, 10, "brake_plate")
    m.rod("trim", (x - 0.9, r * 0.4, 0.2), (x - 0.9, r * 0.5, -1.4), 0.16, M.steel, "brake_arm")


def disc(mat, wave=False, big=1.0):
    def f(m, w):
        r, x = size(w)
        rotor(m, x - 0.1, r, wave, True)
        m.box("trim", x - 0.7, r * 0.56 - 0.5 * big, r * 0.52 - 0.9 * big, x + 0.5, r * 0.56 + 0.7 * big, r * 0.52 + 0.6 * big, mat, rot=(-40, 0, 0), name="brake_caliper")
        m.rod("trim", (x - 0.5, r * 0.5, r * 0.6), (x - 1.8, r * 0.9, r * 0.4), 0.12, BLACK, "brake_line")
        P.tube(m, "trim", (x - 0.5, 0, 0), (x + 0.3, 0, 0), r * 0.3, IRON, 8, "brake_hub")
    return "toy_brake", f


# ---------------------------------------------------------------- skis: zero is the bolt through the bottom of the spindle

SOLE = -D.SKI + 0.35  # how high the bottom of a ski is, on its runner


def ski(half, front, back, tip, mat=None, bone="body", loop=True, rib=0.55, deep=0.3, shape=None):
    """`half` is how wide it is each side, `front` and `back` how long, `tip` how far its end turns up."""
    def f(m, _):
        coat = mat or PAINT
        y = SOLE
        runs = [(-front, y + tip, half * 0.62), (-front + 1.6, y + tip * 0.62, half * 0.86), (-front + 3.4, y + tip * 0.22, half), (-front + 5.4, y, half), (back - 1.2, y, half * (shape or 1.0)), (back, y + 0.5, half * 0.86)]
        for (z0, y0, w0), (z1, y1, w1) in zip(runs, runs[1:]):
            m.panel(bone, [(-w0, y0, z0), (w0, y0, z0), (w1, y1, z1), (-w1, y1, z1)], coat, out=(0, -1, 0.0), name="ski_sole")
            m.panel(bone, [(-w0, y0 + deep, z0), (w0, y0 + deep, z0), (w1, y1 + deep, z1), (-w1, y1 + deep, z1)], coat, out=(0, 1, 0), name="ski_top")
            for s in (-1, 1):
                m.panel(bone, [(s * w0, y0, z0), (s * w0, y0 + deep + rib * 0.5, z0), (s * w1, y1 + deep + rib * 0.5, z1), (s * w1, y1, z1)], coat, out=(s, 0, 0), name="ski_edge")
        m.box(bone, -0.4, y + deep, -front + 5.0, 0.4, y + deep + rib, back - 1.6, coat, name="ski_keel")
        # the saddle the spindle's bolted in
        for s in (-1, 1):
            m.box("trim", s * 0.72 - 0.16, y + deep, -1.3, s * 0.72 + 0.16, 0.7, 1.1, M.steel, name="ski_saddle", share="skisaddle")
        P.tube(m, "trim", (-1.05, 0, 0), (1.05, 0, 0), 0.32, M.steel, 8, "ski_bolt")
        m.box("trim", -0.55, y + deep, 0.4, 0.55, -0.6, 1.8, M.rubber, name="ski_rubber")
        if loop:  # something to pull it out by
            path(m, [(0, y + tip + deep, -front + 0.3), (0, y + tip + 1.9, -front + 1.2), (0, y + tip * 0.6 + 1.8, -front + 2.8), (0, y + deep + 0.4, -front + 5.6)], 0.24, BLACK if bone == "body" else IRON, name="ski_loop")
    return "ski", f


def ski_steel(m, _):
    """Two leaves and a shoe: pressed steel, turned up at the end."""
    ski(1.5, 9.4, 6.4, 3.2, M.brushed((168, 171, 178)), "trim", False)[1](m, _)
    y = SOLE
    for i, (a, b) in enumerate(((-4.6, 4.2), (-3.0, 2.8))):  # a leaf spring over it
        m.rod("trim", (0, y + 1.3 + i * 0.4, 0), (0, y + 0.6 + i * 0.4, a), (0.16, 0.7), IRON, "ski_leaf")
        m.rod("trim", (0, y + 1.3 + i * 0.4, 0), (0, y + 0.6 + i * 0.4, b), (0.16, 0.7), IRON, "ski_leaf")
    m.box("body", -1.5, y + 0.32, -3.6, 1.5, y + 0.42, 3.6, PAINT, name="ski_stripe")


def ski_twin(m, _):
    """Two keels, so it goes where it's pointed."""
    ski(1.9, 9.6, 6.6, 3.4)[1](m, _)
    y = SOLE
    for s in (-1, 1):
        m.box("trim", s * 1.1 - 0.3, y - 0.32, -5.2, s * 1.1 + 0.3, y + 0.05, 5.2, BLACK, name="ski_keel")


def runner(mat, keel, teeth=0, long=4.0):
    """The bar down the middle of a ski's sole, that it steers with."""
    def f(m, _):
        y = SOLE
        m.rod("trim", (0, y - 0.05, -long), (0, y - 0.05, long), (0.3, 0.16), M.steel, "runner")
        for q in (-1, 1):
            m.rod("trim", (0, y - 0.1, q * long), (0, y + 0.5, q * (long + 0.9)), 0.16, M.steel, "runner")
        for i in range(keel):
            z = -long * 0.7 + (long * 1.4) * i / max(1, keel - 1)
            m.box("trim", -0.14, y - 0.46, z - 0.8, 0.14, y - 0.2, z + 0.8, mat, name="carbide", share="carbide")
        for i in range(teeth):
            z = -long + 2 * long * (i + 0.5) / teeth
            for s in (-1, 1):
                m.box("trim", s * 0.7 - 0.14, y - 0.4, z - 0.14, s * 0.7 + 0.14, y + 0.1, z + 0.14, mat, name="ski_stud", share="skistud")
    return "ski", f


# ---------------------------------------------------------------- the skid: what the track runs round, under the tunnel, on the ground

def skid(rail, coil, body, tall=False, light=False):
    def f(m, t):
        k = D.SKIDS[t.id]
        a, b = k.a, k.idler[0]
        x = 1.7
        y = D.LINK[1] + 0.5
        top = k.top - 1.4
        for s in (-1, 1):  # two rails with a strip of plastic along the bottom, turned up at the front
            m.rod("trim", (s * x, y + 0.5, a + 0.6), (s * x, y + 0.5, b + 1.2), (0.62, 0.24), rail, "skid_rail")
            m.rod("trim", (s * x, y + 0.5, a + 0.6), (s * x, y + 1.9, a - 1.6), (0.5, 0.24), rail, "skid_rail")
            m.rod("trim", (s * x, y - 0.1, a + 0.8), (s * x, y - 0.1, b), (0.16, 0.34), M.flat((222, 210, 176), 0.03), "slide")
        for z in (a + 1.4, (a + b) / 2, b):
            m.rod("trim", (-x, y + 0.7, z), (x, y + 0.7, z), 0.26, M.steel, "skid_cross", square=False)
        # two arms up to the tunnel, a shock on each
        h = top - 0.4
        for z0, z1, w in ((a + 2.4, a + 0.4, 1.3), (b - 1.8, b - 6.4, 2.2)):
            for s in (-1, 1):
                tube(m, (s * w, y + 0.7, z0), (s * w, h, z1), 0.36, rail, name="skid_arm")
            m.rod("trim", (-D.LINK[0] - 0.3, h, z1), (D.LINK[0] + 0.3, h, z1), 0.42, M.steel, "skid_axle", square=False)
        spring(m, (0, y + 1.0, a + 4.4), (0, h, a + 0.8), 0.95, coil, 6, 0.34, body=body)
        spring(m, (0, y + 1.0, (a + b) / 2 + (3.0 if tall else 1.4)), (0, h, b - 6.2), 0.95, coil, 7, 0.34, body=body)
        if not light:  # torsion springs, for two
            for s in (-1, 1):
                P.tube(m, "trim", (s * 0.9, h, b - 6.4), (s * 2.4, h, b - 6.4), 0.8, M.slats((60, 62, 68), (26, 26, 28), 0.5, 0.25, vertical=True), 8, "torsion_spring", "tspring")
                m.rod("trim", (s * 2.4, h, b - 6.4), (s * x, y + 1.0, b - 1.0), 0.2, IRON, "torsion_leg")
        if tall:
            P.tube(m, "trim", (0, y + 1.4, a + 6.2), (0, y + 1.4, a + 9.0), 0.6, body, 8, "shock_reservoir")
    return "toy:sled", f


class Roller:
    def __init__(self, role, r):
        self.role, self.r = role, r


ROLLERS = {role + "_s": Roller(role, r) for role, r in {role: r for role, _, _, r in next(iter(D.SKIDS.values())).wheels}.items()}


def skid_wheel(mat, holes):
    def f(m, w):
        r = w.r
        if w.role == "drive":  # two toothed wheels on an axle, that pull the track
            P.tube(m, "trim", (-D.LINK[0] - 0.6, 0, 0), (D.LINK[0] + 0.6, 0, 0), 0.5, M.steel, 8, "drive_axle")
            for x in (-1.5, 1.5):
                P.tube(m, "trim", (x - 0.35, 0, 0), (x + 0.35, 0, 0), r * 0.84, BLACK, 12, "drive_sprocket", "drivesp")
                for i in range(9):
                    with m.placed((40.0 * i, 0, 0)):
                        m.box("trim", x - 0.32, r * 0.78, -0.3, x + 0.32, r + 0.1, 0.3, BLACK, name="drive_tooth", share="dtooth")
            return
        w_ = 0.4 if w.role == "bogie" else 0.5
        for x in ((-2.5, 2.5) if w.role == "bogie" else (-2.4, 0, 2.4)):
            m.ring("trim", (x, 0, 0), r - 0.4, r, w_, 10, M.rubber, 0, "bogie_tire", "bogiet")

            def f2(F, rgba):
                rr, th = P.polar(F, ZERO)
                mat(F, rgba)
                seg = 2 * math.pi / holes
                g = (th + seg / 2) % seg - seg / 2
                rgba[(np.abs(rr - r * 0.52) < r * 0.17) & (np.abs(g) * rr < r * 0.16), :3] = (18, 18, 20)
            for s in (-1, 1):
                P.disc(m, "trim", (x, 0, 0), x + s * w_ * 0.7, r - 0.36, f2, 0, "bogie%d" % s, "bogie_wheel")
        P.tube(m, "trim", (-2.9, 0, 0), (2.9, 0, 0), 0.32, M.steel, 8, "bogie_axle")
    return "skid_roller", f


# ---------------------------------------------------------------- the track, one link of it: its outside is up, at 0, and it goes along z

def band(m, windows=True):
    h, t, p = D.LINK[0], D.LINK[1], D.LINK[2] / 2
    for x0, x1 in ((-h, -h * 0.52), (-h * 0.36, h * 0.36), (h * 0.52, h)):
        m.box("trim", x0, -t, -p - 0.1, x1, -t * 0.4, p + 0.1, RUB, name="belt", share="belt%.1f" % (x1 - x0))
    m.box("trim", -h, -t, -0.42 * p, h, -t * 0.38, 0.42 * p, RUB, name="belt_rod")
    for x in (-0.44, 0.44):
        m.box("trim", x * h - 0.32, -t - 0.1, -0.5 * p, x * h + 0.32, -t * 0.3, 0.5 * p, M.steel, name="track_clip", share="clip")
    return h, t, p


def lugs(tall, rows, wide=0.94, lean=0.0, thick=0.2, studs=0, cup=False):
    """Rubber paddles, `tall` high (up to where the ground is, and through it)."""
    def f(m, _):
        h, t, p = band(m)
        for i in range(rows):
            z = p * (-0.5 + (i + 0.5) / rows) * 1.6
            for j, (x0, x1) in enumerate(((-wide, -0.4), (-0.34, 0.34), (0.4, wide)) if i % 2 == 0 else ((-wide * 0.72, -0.06), (0.06, wide * 0.72))):
                m.box("trim", x0 * h, -t * 0.5, z - thick, x1 * h, tall, z + thick, RUB, rot=(lean, 0, 0), pivot=(0, -t * 0.4, z), name="track_lug", share="lug%.2f%d" % (x1 - x0, i))
                if cup:
                    m.box("trim", (x0 + x1) / 2 * h - 0.2, -t * 0.4, z - thick - 0.4, (x0 + x1) / 2 * h + 0.2, tall * 0.7, z - thick, RUB, name="lug_rib", share="lugrib%d" % i)
        for i in range(studs):
            x = -0.8 + 1.6 * (i + 0.5) / studs
            m.box("trim", x * h - 0.34, -t * 0.4, -0.34, x * h + 0.34, -t * 0.1, 0.34, ALU, name="stud_plate", share="studplate")
            m.box("trim", x * h - 0.13, -t * 0.2, -0.13, x * h + 0.13, tall + 0.35, 0.13, M.flat((226, 228, 234), 0.03), name="track_stud", share="trackstud")
    return "toy_link", f


PARTS = {
    "rim_quad_steel": ("toy_wheel", steel), "rim_quad_beadlock": ("toy_wheel", beadlock), "rim_quad_cast": cast(5, 0.12, fork=True), "rim_quad_turbine": cast(9, 0.075, twist=0.16),
    "rim_quad_dish": ("toy_wheel", dish), "rim_quad_carbon": ("toy_wheel", carbon),
    "tire_quad_trail": knobs(0.34, 0.4), "tire_quad_race": knobs(0.24, 0.3, 0.34, letters=(214, 214, 208)), "tire_quad_mud": ("toy_wheel", mud), "tire_quad_sand": ("toy_wheel", sand),
    "tire_quad_slick": ("toy_wheel", slick), "tire_quad_turf": ("toy_wheel", turf), "tire_quad_studded": ("toy_wheel", studs), "tire_quad_worn": ("toy_wheel", worn),
    "brake_quad_drum": ("toy_brake", drum), "brake_quad_disc": disc(IRON), "brake_quad_race": disc(M.flat((206, 40, 36), 0.03), True, 1.15),
    "ski_steel": ("ski", ski_steel), "ski_trail": ski(1.7, 9.8, 6.8, 3.6), "ski_powder": ski(2.7, 10.6, 7.2, 4.2, rib=0.8, shape=0.8), "ski_race": ("ski", ski_twin),
    "runner_steel": runner(M.steel, 0), "runner_carbide": runner(M.flat((214, 216, 222), 0.03), 2), "runner_ice": runner(M.flat((214, 216, 222), 0.03), 3, 7, 4.6),
    "skid_trail": skid(IRON, M.flat((206, 40, 36), 0.03), BLACK), "skid_race": skid(ALU, M.flat((36, 96, 200), 0.04), GOLD, light=True), "skid_long": skid(GOLD, M.flat((214, 216, 218), 0.03), M.flat((36, 96, 200), 0.04), True, True),
    "skid_trail_wheel": skid_wheel(M.flat((206, 208, 212), 0.05), 5), "skid_race_wheel": skid_wheel(M.flat((206, 40, 36), 0.04), 4), "skid_long_wheel": skid_wheel(GOLD, 6),
    "snowtrack_trail": lugs(0.35, 2), "snowtrack_powder": lugs(1.5, 1, 0.96, 6, 0.24, cup=True), "snowtrack_studded": lugs(0.3, 2, studs=5), "snowtrack_worn": lugs(0.02, 2),
}
