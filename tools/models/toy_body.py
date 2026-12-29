"""What off-road toys wear: seats, steering wheels, noses, fenders, side panels, tails, tops, screens, racks, flags and lamps. See toy_dims.py."""
import math

import numpy as np

import mats as M
import parts as P
import toy_dims as D
import bike_body
from bike_body import COVER, pad, pan
from bike_frames import path
from cars import round_lens
from covers import INSERT, MAIN, hide
from custom_frames import bolt, coated, tube
from toy_frames import ALU, BLACK, GLOSS, GOLD, IRON, across, both, drilled

BRIGHT = M.lens((236, 242, 252), core=(255, 255, 255))
CLEAR = M.glass(alpha=70, seal=0.4)
SMOKE = M.glass((60, 66, 74), alpha=150, seal=0.4)
RED, WHITE, ORANGE = M.flat((206, 40, 36), 0.04), M.flat((230, 231, 234), 0.03), M.flat((240, 118, 24), 0.04)
PLASTIC = M.flat((40, 41, 45), 0.06)
NET = M.mesh((30, 31, 34), (66, 68, 74), 0.7)


def shell(m, *a, **k):
    """bike_body's, with its seams a little further over each other: these are bigger."""
    bike_body.shell(m, *a, grow=0.28, **k)


def wing(m, rows, c, mat=M.paint, name="fender", bone="body", sides=(-1, 1), tol=0.3, back=M.dark_paint):
    """A skin on both sides through `rows`: (z, [(x, y), ...]) for the right one. What's outside is what faces away from `c` (x, y, z)."""
    rows = [(float(z), np.array(p, float)) for z, p in rows]
    for (z0, p), (z1, q) in zip(rows, rows[1:]):
        for j in range(len(p) - 1):
            quad = np.array([(*p[j], z0), (*p[j + 1], z0), (*q[j + 1], z1), (*q[j], z1)])
            for s in sides:
                k = quad * [s, 1, 1]
                m.surface(bone, k, mat, None, name, tol, back, k.mean(0) - np.array(c, float) * [s, 1, 1], 0.28)


def flat(m, pts, mat=M.paint, out=(0, 1, 0), name="panel", bone="body", back=PLASTIC, mirror=True):
    """A sheet through its corners, and the same on the other side."""
    for s in ((-1, 1) if mirror else (1,)):
        k = np.array(pts, float) * [s, 1, 1]
        o = np.array(out, float) * [s, 1, 1]
        m.surface(bone, k, mat, None, name, 0.3, back, o, 0.28)


def number(n, back=(238, 239, 242), c=(26, 26, 30)):
    return M.on(M.coat(back), M.label(n, c, None, size=0.5, bold=True))


def louvers(n=5, half=2.2, z0=0.0, step=1.0):
    def f(F, rgba):
        for i in range(n):
            rgba[(np.abs(F.x) < half) & (np.abs(F.z - z0 - i * step) < 0.2), :3] = (14, 14, 16)
            rgba[(np.abs(F.x) < half) & (np.abs(F.z - z0 - i * step - 0.3) < 0.1), :3] = 250
        return rgba
    return M.on(M.paint, f)


# ---------------------------------------------------------------- the lines of a buggy's cage: toy_frames.cage and beach have the same

class Cage:
    def __init__(self, t):
        self.t, self.beach = t, t.id == "beach_buggy_frame"
        self.y, self.W = t.floor + (0.0 if self.beach else 0.5), t.rail
        self.X = t.rail + 0.6 if self.beach else t.rail - 0.6
        self.T = t.top - (1.4 if self.beach else 0.9)
        self.zf, self.zb = (t.stem[1] - 0.6, t.seats[0][2] + 7.0) if self.beach else (t.stem[1] + 1.2, t.seats[0][2] + 5.4)
        self.n = t.nose + 1.6
        self.F = 3.4 if t.id == "sandrail_frame" else 4.6
        self.shin = t.stem[0] + 1.6
        # the windshield's foot and its head (y, z), and half its width at each
        self.foot, self.head = ((16.6, -11.4), (self.T - 0.6, -7.2)) if self.beach else ((self.shin - 1.0, self.zf), (self.T - 0.3, self.zf + 5.2))
        self.wide = (7.0, 6.2) if self.beach else (self.X, self.X * 0.84)

    def rail(self, z):
        """The side's upper rail at z: x, y."""
        a, b = (self.F * 0.8, self.y + 5.0, self.n + 0.4), (self.X, self.shin - 2.4, self.zf - 0.6)
        k = (z - a[2]) / (b[2] - a[2])
        return a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k


# ---------------------------------------------------------------- what's sat astride

def saddle_quad(m, t):
    """Foam, long enough to move about on."""
    pan(m, t, t.s0, t.s1, 2.4)
    pad(m, t, t.s0 - 1.6, t.s1 + 0.4, [(0, 1.7, 1.5), (0.25, 2.5, 1.5), (0.6, 3.1, 1.6), (0.9, 3.3, 1.8), (1, 2.8, 1.6)])


def saddle_quad_race(m, t):
    """Narrow, with ribs to grip and a hump to push against."""
    pan(m, t, t.s0, t.s1, 2.0)
    pad(m, t, t.s0 - 1.8, t.s1 + 0.2, [(0, 1.5, 1.7), (0.3, 2.1, 1.5), (0.62, 2.5, 1.5), (0.72, 2.7, 2.6), (1, 2.2, 2.2)], hide(INSERT))
    pad(m, t, t.s0 + 0.8, t.s0 + (t.s1 - t.s0) * 0.62, [(0, 1.7, 0.5), (1, 1.9, 0.5)], M.slats((58, 60, 66), (34, 35, 38), 0.5, 0.3), low=1.38, name="gripper")


def saddle_quad_touring(m, t):
    """Wide, deep and heated, with something to lean on."""
    seam = hide(INSERT, puff=0.06)
    mid = t.hips[0][2] + 3.0
    pan(m, t, t.s0, t.s1, 2.8)
    pad(m, t, t.s0 - 1.4, mid, [(0, 1.8, 1.4), (0.4, 3.0, 1.6), (0.8, 3.8, 1.8), (1, 3.8, 2.8)], seam)
    pad(m, t, mid, t.s1 + 0.6, [(0, 3.7, 2.8), (0.5, 3.7, 2.5), (1, 3.3, 2.7)], seam)
    y, z = t.pan(t.s1), t.s1 + 0.6
    m.box("trim", -2.6, y + 3.2, z - 0.4, 2.6, y + 8.0, z + 0.7, seam, rot=(-10, 0, 0), pivot=(0, y + 2.4, z), name="backrest")
    for s in (-1, 1):
        m.rod("trim", (s * 1.6, y + 0.4, z), (s * 1.6, y + 6.0, z + 1.1), 0.3, GLOSS, "backrest_post", square=False)


# ---------------------------------------------------------------- bucket seats

def sat(t):
    """(x, y, z, a kart's) of each bucket; what's behind them on a beach buggy is a bench."""
    return [(x, y, z, t.style == "kart") for x, y, z in t.seats]


def bench(m, t, mat, insert):
    if len(t.hips) < 3:
        return
    x, y, z = t.hips[3]
    y -= D.RIDER
    m.box("trim", -6.2, y - 1.8, z - 3.6, 6.2, y, z + 2.0, {"*": mat, "up": insert}, name="rear_bench")
    m.box("trim", -6.2, y - 0.4, z + 1.4, 6.2, y + 6.4, z + 2.9, {"*": mat, "north": insert}, rot=(-12, 0, 0), pivot=(0, y, z + 1.4), name="rear_bench_back")


def bucket_shell(m, t):
    """One thin shell, with a pad stuck in it."""
    glass = M.on(M.paint_edged)
    for x, y, z, kart in sat(t):
        h, high = 3.0, 8.0 if kart else 11.0
        rows = [(z - 4.4, 1.5), (z - 1.0, 2.3), (z + 1.6, 3.0)]
        # the pan and its sides, then the back
        with m.placed((0, 0, 0), (0, 0, 0), (x, 0, 0)):
            m.box("body", -h, y - 1.0, z - 4.4, h, y - 0.7, z + 2.2, M.paint_edged, name="seat_shell")
            m.box("body", -h, y - 0.8, z + 1.7, h, y + high, z + 2.1, M.paint_edged, rot=(-16, 0, 0), pivot=(0, y - 0.8, z + 1.9), name="seat_shell")
            for s in (-1, 1):
                m.panel("body", [(s * h, y - 1.0, z - 4.4), (s * h, y + 0.6, z - 4.2), (s * h, y + 2.0, z + 0.4), (s * h, y + high * 0.62, z + 1.6 + high * 0.2), (s * h, y - 1.0, z + 2.2)], M.paint, out=(s, 0, 0), name="seat_shell", back=M.paint)
            m.box("trim", -2.5, y - 0.7, z - 4.0, 2.5, y, z + 1.6, hide(INSERT, puff=0.05), name="seat")
            m.box("trim", -2.4, y + 0.6, z + 1.0, 2.4, y + high - 1.0, z + 1.7, hide(MAIN, puff=0.05), rot=(-16, 0, 0), pivot=(0, y - 0.8, z + 1.9), name="seat_back")
            for s in (-1, 1):
                m.box("trim", s * 1.3 - 0.4, y - 2.0 if not kart else y - 1.4, z - 2.4, s * 1.3 + 0.4, y - 0.9, z + 1.0, IRON, name="seat_mount", share="toyseatmount")
    bench(m, t, hide(MAIN, puff=0.05), hide(INSERT, puff=0.05))


def harness(m, x, y, z, high, mat):
    for s in (-1, 1):
        m.rod("trim", (x + s * 1.0, y + high * 0.86, z + 3.0), (x + s * 0.7, y + 0.5, z - 0.4), (0.36, 0.1), mat, "harness")
    m.box("trim", x - 0.6, y + 0.2, z - 1.0, x + 0.6, y + 0.6, z - 0.1, M.steel, name="harness_buckle")
    for s in (-1, 1):
        m.rod("trim", (x + s * 2.6, y + 0.1, z + 0.6), (x + s * 0.5, y + 0.45, z - 0.5), (0.36, 0.1), mat, "harness")


def bucket_suspension(m, t):
    """Cloth laced in a hoop of tube: it gives when the ground doesn't."""
    for x, y, z, kart in sat(t):
        h, high = 3.1, 7.6 if kart else 12.4
        lean = math.tan(math.radians(17))
        back = lambda q: (x, y - 0.4 + q, z + 1.9 + q * lean)
        for s in (-1, 1):
            path(m, [(x + s * h, y - 0.2, z - 4.6), (x + s * h, y - 0.8, z + 1.4), (x + s * h, y + high * 0.7, z + 1.9 + high * 0.7 * lean), (x + s * 1.9, y + high, z + 1.9 + high * lean), (x, y + high, z + 1.9 + high * lean)], 0.4, M.chrome, name="seat_tube")
        m.rod("trim", (x - h, y - 0.2, z - 4.6), (x + h, y - 0.2, z - 4.6), 0.4, M.chrome, "seat_tube", square=False)
        m.box("trim", x - h + 0.3, y - 0.8, z - 4.4, x + h - 0.3, y - 0.1, z + 1.8, hide(INSERT, puff=0.05), name="seat")
        m.panel("trim", [(x - h + 0.3, *back(0.2)[1:]), (x + h - 0.3, *back(0.2)[1:]), (x + h - 0.3, *back(high * 0.7)[1:]), (x + 1.8, *back(high)[1:]), (x - 1.8, *back(high)[1:]), (x - h + 0.3, *back(high * 0.7)[1:])], hide(MAIN), out=(0, 0.3, -1), name="seat_back", back=hide(MAIN))
        for s in (-1, 1):
            m.box("trim", x + s * (h - 0.7) - 0.5, y - 0.2, z - 3.8, x + s * (h - 0.7) + 0.5, y + 0.9, z + 1.4, hide(MAIN, puff=0.05), name="seat_bolster", share="tbolster")
            tube(m, (x + s * (h - 0.6), y - 2.0 if not kart else y - 1.5, z - 1.4), (x + s * (h - 0.4), y - 0.4, z - 1.4), 0.36, M.chrome, name="seat_leg")
        harness(m, x, y, z, high, RED)
    bench(m, t, hide(MAIN, puff=0.05), hide(INSERT, puff=0.05))


def bucket_plush(m, t):
    """Deep, fat and stitched in diamonds, like the back of a limousine."""
    tuft = hide(INSERT, puff=0.06)
    for x, y, z, kart in sat(t):
        P.seat(m, x, y, z, w=6.6, depth=6.4, high=8.4 if kart else 11.4, mat=hide(MAIN, puff=0.05), insert=tuft, rake=15, head=not kart, base=1.7 if kart else 2.2, belt=not kart, posts=not kart)
    bench(m, t, hide(MAIN, puff=0.05), tuft)


# ---------------------------------------------------------------- steering wheels: zero is the middle, its stem comes up from below, and the rider's behind it

def hub(m, mat, badge=RED):
    P.tube(m, "trim", (0, -1.2, 0), (0, 0.1, 0), 0.9, BLACK, 10, "steering_hub")
    P.tube(m, "trim", (0, 0.1, 0), (0, 0.35, 0), 0.62, badge, 10, "horn_button")


def wheel_kart(m):
    """Flat at the top and the bottom, for a small car with big knees in it."""
    suede = M.cloth((52, 53, 58), (44, 45, 50))
    hub(m, ALU)
    for s in (-1, 1):
        path(m, [(s * 1.5, 0, -1.9), (s * 2.6, 0, -1.6), (s * 3.1, 0.1, 0), (s * 2.6, 0, 1.6), (s * 1.5, 0, 1.9)], 0.42, suede, name="steering_wheel")
        m.rod("trim", (s * 0.6, -0.2, 0), (s * 2.9, 0, 0), (0.5, 0.14), ALU, "steering_spoke")
    for q in (-1, 1):
        m.rod("trim", (-1.6, 0, q * 1.9), (1.6, 0, q * 1.9), 0.36, suede, "steering_wheel", square=False)
    m.box("trim", -0.8, 0.1, -1.5, 0.8, 0.5, -0.8, {"*": BLACK, "up": P.screen("dial")}, name="lap_timer")


def wheel_buggy(m):
    """Three spokes and a ring of foam."""
    hub(m, ALU)
    m.ring("trim", (0, 0, 0), 2.7, 3.3, 0.32, 14, M.rubber, 1, "steering_wheel", "toywheel")
    for a in (0, 90, 270):
        with m.placed((0, a, 0)):
            m.box("trim", -0.45, -0.14, 0.6, 0.45, 0.1, 2.9, M.on(ALU, drilled(0.8, 0.2)), name="steering_spoke", share="toyspoke")


def wheel_dish(m):
    """Deep, chromed and wrapped in red flake: for driving slowly past people."""
    P.tube(m, "trim", (0, -2.2, 0), (0, -1.3, 0), 0.9, M.chrome, 10, "steering_hub")
    P.tube(m, "trim", (0, -1.3, 0), (0, -1.0, 0), 0.7, RED, 10, "horn_button")
    m.ring("trim", (0, 0, 0), 2.9, 3.5, 0.34, 14, M.on(M.flat((186, 32, 40), 0.12)), 1, "steering_wheel", "toydish")
    for a in (0, 90, 180, 270):
        with m.placed((0, a + 45, 0)):
            m.rod("trim", (0, -1.6, 0.6), (0, 0, 3.0), (0.32, 0.12), M.chrome, "steering_spoke", share="dishspoke")


# ---------------------------------------------------------------- noses

def nose_quad_sport(m, t):
    """All edges: a beak, and a cover back over the steering."""
    lx, ly, lz = D.lamps(t)["headlights"]
    sy, sz = t.stem
    w = lx + 1.5
    shell(m, "body", [(lz + 0.4, [(w, ly - 1.5), (w + 0.1, ly + 0.9), (w * 0.6, ly + 1.7), (0, ly + 1.9)]), (lz + 3.6, [(w * 0.9, ly - 1.7), (w * 0.9, ly + 1.2), (w * 0.52, ly + 2.4), (0, ly + 2.7)]),
                      (sz - 0.6, [(2.3, sy - 3.2), (2.5, sy - 1.6), (1.6, sy - 0.8), (0, sy - 0.6)])], caps=(False, False), name="nose", back=M.dark_paint, tol=0.3)
    m.panel("trim", [(-w, ly - 1.5, lz + 0.4), (w, ly - 1.5, lz + 0.4), (w + 0.1, ly + 0.9, lz + 0.4), (w * 0.6, ly + 1.7, lz + 0.4), (-w * 0.6, ly + 1.7, lz + 0.4), (-w - 0.1, ly + 0.9, lz + 0.4)], PLASTIC, out=(0, 0, -1), name="nose_face")
    # the beak
    m.panel("body", [(-w * 0.8, ly - 1.4, lz + 0.3), (w * 0.8, ly - 1.4, lz + 0.3), (1.1, ly - 2.4, t.nose + 0.2), (-1.1, ly - 2.4, t.nose + 0.2)], M.paint, out=(0, 1, -0.4), name="beak", back=PLASTIC)
    m.panel("body", [(-0.9, ly - 1.4, lz + 0.35), (0.9, ly - 1.4, lz + 0.35), (0.7, ly + 1.7, lz + 0.35), (-0.7, ly + 1.7, lz + 0.35)], M.paint, out=(0, 0, -1), name="nose_divider")
    for s in (-1, 1):
        m.panel("trim", [(s * 1.0, ly + 2.45, lz + 2.6), (s * 2.6, ly + 1.9, lz + 2.8), (s * 1.8, sy - 0.9, sz - 1.4), (s * 0.8, sy - 0.65, sz - 1.2)], M.slats((52, 53, 58), (16, 16, 18), 0.6, 0.3), out=(s * 0.2, 1, -0.3), name="nose_vent")
    m.box("trim", -1.2, t.floor + 5.6, t.a - 1.4, 1.2, ly - 1.0, t.a - 0.8, PLASTIC, name="nose_bracket")


def nose_quad_utility(m, t):
    """Square, with a grille like a truck's."""
    lx, ly, lz = D.lamps(t)["headlights"]
    sy, sz = t.stem
    w = lx + 1.6
    y0 = ly - 4.4
    shell(m, "body", [(lz + 0.4, [(w, y0), (w, ly + 1.2), (w - 0.8, ly + 1.8), (0, ly + 1.9)]), (lz + 4.0, [(w - 0.2, y0 + 1.2), (w - 0.2, ly + 1.6), (w - 1.2, ly + 2.4), (0, ly + 2.6)]),
                      (sz - 0.6, [(2.6, sy - 3.4), (2.8, sy - 1.8), (1.9, sy - 0.8), (0, sy - 0.6)])], caps=(False, False), name="nose", back=M.dark_paint, tol=0.3)
    m.panel("trim", [(-w, y0, lz + 0.4), (w, y0, lz + 0.4), (w, ly + 1.2, lz + 0.4), (w - 0.8, ly + 1.8, lz + 0.4), (-w + 0.8, ly + 1.8, lz + 0.4), (-w, ly + 1.2, lz + 0.4)], PLASTIC, out=(0, 0, -1), name="nose_face")
    m.box("trim", -w + 1.0, y0 + 0.4, lz + 0.05, w - 1.0, ly - 1.7, lz + 0.45, {"*": PLASTIC, "north": M.slats((74, 76, 82), (14, 14, 16), 0.9, 0.42)}, name="grille")
    m.box("body", -2.4, ly - 1.3, lz + 0.1, 2.4, ly + 1.1, lz + 0.5, {"*": M.paint_edged, "north": M.on(M.paint, M.letters("4X4", (236, 236, 232)))}, name="nose_badge")
    m.box("trim", -1.4, t.floor + 5.6, t.a - 1.4, 1.4, y0 + 0.6, t.a - 0.8, PLASTIC, name="nose_bracket")


def steering_shield(m, t, n, mat=M.paint):
    """The number on a stalk, over a kart's steering."""
    x = t.seats[0][0]
    y, z = t.stem[0] - 0.4, t.stem[1] - 2.6
    m.panel("body", [(x - 2.4, y - 4.6, z - 2.4), (x + 2.4, y - 4.6, z - 2.4), (x + 2.9, y - 0.6, z - 0.2), (x + 1.8, y + 0.8, z + 0.7), (x - 1.8, y + 0.8, z + 0.7), (x - 2.9, y - 0.6, z - 0.2)], mat, out=(0, 0.5, -1), name="number_plate", back=PLASTIC)
    m.panel("trim", [(x - 1.7, y - 4.1, z - 2.22), (x + 1.7, y - 4.1, z - 2.22), (x + 2.2, y - 0.7, z - 0.36), (x + 1.4, y + 0.3, z + 0.3), (x - 1.4, y + 0.3, z + 0.3), (x - 2.2, y - 0.7, z - 0.36)], number(n), out=(0, 0.5, -1), name="number")
    for s in (-1, 1):
        m.rod("trim", (x + s * 0.8, y - 0.8, z), (x + s * 0.6, t.stem[0] - 1.8, t.stem[1] - 1.0), 0.2, IRON, "shield_stay")


def nose_kart_race(m, t):
    """A bubble that keeps the air off the wheels, and a number."""
    n, y = t.nose, t.floor
    w = t.track - t.front.w / 2 - 1.0
    h = t.rf * 1.5
    secs = [(n - 0.6, [(w * 0.8, y + 0.3), (w * 0.86, y + 1.0), (w * 0.5, y + 1.5), (0, y + 1.7)]), (n + 1.0, [(w + 1.0, y), (w + 1.4, y + 1.4), (w * 0.6, y + h * 0.7), (0, y + h * 0.8)]),
            (n + 3.6, [(w + 0.4, y), (w + 0.4, y + h * 0.7), (w * 0.6, y + h), (0, y + h * 1.06)])]
    shell(m, "body", secs, name="nose", closed=True, back=M.dark_paint, tol=0.3)
    m.panel("trim", [(-w * 0.7, y + 0.6, n - 0.35), (w * 0.7, y + 0.6, n - 0.35), (w * 0.5, y + 1.3, n - 0.42), (-w * 0.5, y + 1.3, n - 0.42)], NET, out=(0, 0, -1), name="nose_intake")
    for s in (-1, 1):  # plates each side, ahead of the wheels
        m.box("body", s * (w + 1.4) - 0.2, y, n + 0.8, s * (w + 1.4) + 0.2, y + h * 0.9, n + 3.8, M.paint_edged, name="nose_plate")
        tube(m, (s * 2.4, y + 0.6, n + 3.4), (s * 2.4, y + 0.6, n + 5.2), 0.34, IRON, name="nose_bracket")
    steering_shield(m, t, "8")


def nose_kart_classic(m, t):
    """A loop of chromed tube, and a painted plate with a number on it."""
    n, y = t.nose, t.floor + 0.6
    for q in (0.0, 1.8):
        both(m, [(0.0, y + q, n), (3.6, y + q, n), (4.6, y + q, n + 1.4), (3.4, y, n + 4.0)], 0.4, M.chrome, "nose_bar")
    for s in (-1, 1):
        m.rod("trim", (s * 2.4, y, n), (s * 2.4, y + 1.8, n), 0.34, M.chrome, "nose_bar", square=False)
    m.panel("body", [(-3.2, y + 0.4, n - 0.45), (3.2, y + 0.4, n - 0.45), (3.4, y + 3.4, n - 0.3), (2.4, y + 4.6, n - 0.2), (-2.4, y + 4.6, n - 0.2), (-3.4, y + 3.4, n - 0.3)], M.paint, out=(0, 0, -1), name="nose", back=PLASTIC)
    m.panel("trim", [(-2.0, y + 0.9, n - 0.5), (2.0, y + 0.9, n - 0.5), (2.0, y + 3.9, n - 0.34), (-2.0, y + 3.9, n - 0.34)], number("7"), out=(0, 0, -1), name="number")


def nose_buggy_sheet(m, t):
    """Sheet metal between the tubes, with louvers stamped in it."""
    c = Cage(t)
    if c.beach:
        a, b = (3.6, 10.2, t.nose + 0.8), (7.2, 16.4, -11.4)
        flat(m, [(0, a[1], a[2]), a, b, (0, b[1], b[2])], louvers(6, 3.0, -21.0, 1.1), (0, 1, -0.4), "nose")
        flat(m, [a, (3.6, 7.0, a[2] + 0.8), (7.2, 6.0, -11.4), b], M.paint, (1, 0, 0), "nose")
        flat(m, [(0, 7.0, a[2] + 0.8), (3.6, 7.0, a[2] + 0.8), a, (0, a[1], a[2])], M.paint, (0, 0, -1), "nose")
        flat(m, [(0, 7.0, -11.3), (7.2, 7.0, -11.3), (7.2, 16.4, -11.3), (0, 16.4, -11.3)], PLASTIC, (0, 0, 1), "dashboard", "trim")
        return
    x0, y0, z0 = c.F * 0.8, c.y + 5.0, c.n + 0.4
    x1, y1, z1 = c.X, c.shin - 2.4, c.zf - 0.6
    u = 0.6
    flat(m, [(0, y0 + u, z0), (x0, y0 + u, z0), (x1, y1 + u, z1), (0, y1 + u, z1)], louvers(6, 2.6, z0 + 2.6, 1.0), (0, 1, -0.4), "nose")
    flat(m, [(0, y1 + u, z1), (x1, y1 + u, z1), (c.X, c.shin - 0.7, c.zf - 0.3), (0, c.shin - 0.7, c.zf - 0.3)], M.paint, (0, 0.6, -1), "cowl")
    flat(m, [(0, c.y + 2.0, c.n - 0.5), (x0 + 0.4, c.y + 2.0, c.n - 0.5), (x0 + 0.4, y0 + u, z0 - 0.4), (0, y0 + u, z0 - 0.4)], M.paint, (0, 0, -1), "nose")
    q = t.a + 3.2
    rx, ry = c.rail(q)
    k = (q - c.n - 3.0) / (c.zf + 0.4 - c.n - 3.0)
    flat(m, [(c.F + (c.W - c.F) * k + 0.5, c.y, q), (rx + 0.5, ry + 0.3, q), (x1 + 0.5, y1 + 0.3, z1), (c.W + 0.5, c.y, c.zf + 0.4)], M.paint, (1, 0, 0), "nose_side")


def nose_buggy_beach(m, t):
    """A round fiberglass hood, like an upturned bathtub."""
    c = Cage(t)
    if c.beach:
        secs = [(-24.2, [(2.6, 8.4), (3.8, 9.8), (2.6, 11.2), (0, 11.7)]), (-21.6, [(4.2, 8.4), (5.6, 10.8), (4.2, 13.4), (0, 14.2)]), (-17.0, [(4.8, 8.8), (6.6, 11.6), (5.2, 15.2), (0, 16.2)]), (-11.2, [(6.4, 6.0), (8.2, 9.8), (7.4, 15.2), (0, 17.0)])]
    else:
        z1, y1 = c.zf - 0.4, c.shin - 0.6
        zm = (c.n + z1) / 2
        ry = lambda z: c.rail(z)[1]
        rx = lambda z: c.rail(z)[0]
        secs = [(c.n - 1.6, [(c.F * 0.6, c.y + 2.2), (c.F * 0.9, c.y + 3.4), (c.F * 0.6, c.y + 4.8), (0, c.y + 5.2)]), (c.n + 1.4, [(c.F * 0.9, c.y + 2.6), (c.F + 0.6, c.y + 4.2), (c.F * 0.8, ry(c.n + 1.4) + 1.4), (0, ry(c.n + 1.4) + 2.2)]),
                (zm + 1.0, [(rx(zm + 1) + 0.8, c.y + 4.8), (rx(zm + 1) + 1.0, ry(zm + 1) - 0.4), (rx(zm + 1) * 0.8, ry(zm + 1) + 1.7), (0, ry(zm + 1) + 2.8)]), (z1, [(c.W + 0.6, c.y), (c.X + 1.0, y1 - 3.0), (c.X + 0.4, y1 - 0.6), (0, y1 + 0.6)])]
    shell(m, "body", secs, caps=(True, False), name="nose", back=M.dark_paint, tol=0.3)
    z, p = secs[-1]
    m.panel("trim", [(-p[1][0], p[1][1], z - 0.1), (p[1][0], p[1][1], z - 0.1), (p[2][0], p[2][1], z - 0.1), (0, p[3][1], z - 0.1), (-p[2][0], p[2][1], z - 0.1)], PLASTIC, out=(0, 0, 1), name="dashboard")
    lx, ly, lz = D.lamps(t)["headlights"]
    for s in (-1, 1):  # a stalk for each lamp
        m.rod("trim", (s * lx, ly - 1.0, lz + 1.4), (s * (lx - 1.6), ly - 3.4, lz + 1.8), 0.42, M.chrome, "lamp_stalk", square=False)


def hood_of(t):
    """A sled's hood, from its front back to the bars, as sections."""
    lx, ly, lz = D.lamps(t)["headlights"]
    sy, sz = t.stem
    f = t.floor
    return [(t.nose, [(1.6, f + 2.4), (2.6, f + 3.6), (2.4, f + 5.6), (0, f + 6.2)]), (lz + 1.3, [(3.6, f + 4.0), (4.9, f + 5.6), (4.4, ly + 0.9), (0, ly + 1.7)]), (t.a - 0.4, [(4.6, f + 5.2), (5.9, f + 6.6), (5.0, sy - 3.0), (0, sy - 1.9)]),
            (sz - 3.6, [(5.2, f + 5.2), (6.1, f + 6.6), (4.7, sy - 2.2), (0, sy - 1.0)]), (sz - 1.0, [(5.0, f + 5.2), (5.7, f + 6.4), (3.4, sy - 1.9), (0, sy - 0.9)])]


def nose_sled_trail(m, t):
    """A tall, round hood with room for your boots behind it."""
    lx, ly, lz = D.lamps(t)["headlights"]
    shell(m, "body", hood_of(t), caps=(True, False), name="hood", back=M.dark_paint, tol=0.3)
    chin(m, t, PLASTIC)
    for s in (-1, 1):
        m.panel("trim", [(s * 3.0, t.stem[0] - 2.3, t.a + 0.4), (s * 4.2, t.stem[0] - 2.75, t.a + 0.4), (s * 4.0, t.stem[0] - 2.1, t.a + 5.0), (s * 2.9, t.stem[0] - 1.6, t.a + 5.0)], NET, out=(s * 0.5, 1, 0), name="hood_vent")


def chin(m, t, mat, bone="trim"):
    f, n = t.floor, t.nose
    for s in (-1, 1):
        m.surface(bone, [(s * 1.6, f + 2.4, n), (s * 0.2, f + 1.6, n + 0.8), (s * 0.2, f + 1.0, t.a - 2.2), (s * 3.6, f + 3.6, t.a - 2.2)], mat, None, "chin", 0.3, PLASTIC, (s * 0.6, -1, -0.4))


def nose_sled_race(m, t):
    """Low, sharp and mostly holes."""
    lx, ly, lz = D.lamps(t)["headlights"]
    sy, sz = t.stem
    f = t.floor
    secs = [(t.nose - 0.8, [(0.8, f + 4.2), (1.2, f + 4.8), (0.8, f + 5.4), (0, f + 5.6)]), (lz + 0.2, [(3.4, f + 5.0), (4.8, f + 6.0), (3.4, ly + 0.8), (0, ly + 1.2)]), (t.a, [(4.2, f + 6.0), (5.4, f + 7.0), (3.6, sy - 3.6), (0, sy - 2.7)]),
            (sz - 1.0, [(4.6, f + 6.2), (5.4, f + 7.2), (2.8, sy - 2.0), (0, sy - 1.1)])]
    shell(m, "body", secs, caps=(True, False), name="hood", back=M.dark_paint, tol=0.3)
    m.panel("trim", [(-2.0, ly + 1.25, lz + 0.6), (2.0, ly + 1.25, lz + 0.6), (2.2, sy - 2.72, t.a - 0.6), (-2.2, sy - 2.72, t.a - 0.6)], NET, out=(0, 1, -0.4), name="hood_scoop")
    for s in (-1, 1):
        m.panel("trim", [(s * 4.7, f + 7.2, t.a + 1.4), (s * 4.9, f + 7.2, sz - 2.0), (s * 3.6, sy - 3.4, sz - 2.0), (s * 4.0, sy - 4.4, t.a + 1.4)], NET, out=(s, 0.6, 0), name="hood_vent")
        m.surface("body", [(s * 0.8, f + 4.2, t.nose - 0.8), (s * 0.3, f + 1.0, t.a - 3.0), (s * 3.6, f + 3.4, t.a - 2.4), (s * 3.4, f + 5.0, lz + 0.2)], M.paint, None, "chin", 0.3, PLASTIC, (s * 0.7, -1, -0.3))


def nose_sled_retro(m, t):
    """A square fiberglass hood with a chrome strip, louvers and a leather strap."""
    lx, ly, lz = D.lamps(t)["headlights"]
    sy, sz = t.stem
    f = t.floor
    w = 5.4
    z0, z1 = lz + 1.1, sz - 1.0
    secs = [(z0 - 0.8, [(w - 0.8, f + 5.0), (w - 0.4, ly), (w - 1.0, ly + 1.2), (0, ly + 1.5)]), (z0 + 1.0, [(w, f + 5.0), (w, ly + 0.8), (w - 0.8, ly + 1.9), (0, ly + 2.2)]), (z1, [(w + 0.4, f + 5.4), (w + 0.4, sy - 3.0), (w - 0.6, sy - 1.6), (0, sy - 1.0)])]
    shell(m, "body", secs, caps=(True, False), name="hood", back=M.dark_paint, tol=0.3)
    m.box("trim", -w + 0.8, f + 5.4, z0 - 1.05, w - 0.8, ly - 1.7, z0 - 0.75, {"*": M.chrome, "north": M.slats((206, 209, 215), (30, 31, 34), 0.8, 0.4)}, name="grille")
    chin(m, t, BLACK)
    for s in (-1, 1):
        m.rod("trim", (s * (w + 0.12), f + 6.4, z0 + 1.0), (s * (w + 0.52), f + 6.8, z1), (0.24, 0.1), M.chrome, "hood_strip")
        for i in range(5):
            z = t.a + 1.4 + i * 1.1
            m.box("body", s * (w + 0.32) - 0.2, f + 8.0, z - 0.25, s * (w + 0.32) + 0.2, f + 10.6, z + 0.25, M.paint_edged, rot=(0, s * 16, 0), name="louver", share="louver%d" % s)
        m.box("trim", s * (w + 0.3) - 0.2, f + 5.4, t.a + 0.2, s * (w + 0.3) + 0.2, f + 7.6, t.a + 1.0, M.leather((120, 78, 44)), name="hood_strap")


# ---------------------------------------------------------------- fenders

def arch(t, end):
    """What a quad's fender goes over: which way is out, its wheel's middle, how high to be, and how far out it goes."""
    return (t.a, t.rf, 2 * t.rf + 2.5, t.track + t.front.w / 2) if end == "f" else (t.b, t.rr, 2 * t.rr + 2.7, t.rtrack + t.rear.w / 2)


def mudguard_quad_sport(m, t):
    """Thin, sharp plastic, kicked up at the back."""
    z, r, y, x = arch(t, "f")
    wing(m, [(z - r - 2.4, [(3.4, y - 0.9), (x - 1.6, y - 2.4), (x - 1.0, y - 3.0)]), (z - 1.0, [(2.8, y + 1.3), (x - 0.2, y + 0.4), (x + 0.6, y - 0.8)]), (z + 3.0, [(2.6, y + 1.4), (x - 0.4, y + 0.5), (x + 0.3, y - 0.7)]),
             (z + r + 2.0, [(2.8, y - 0.8), (x - 1.4, y - 2.8), (x - 0.8, y - 4.0)])], (x - 2, y - 6, z))
    z, r, y, x = arch(t, "r")
    top = t.pan(t.s1) - 0.6
    wing(m, [(z - r - 2.2, [(2.8, y - 0.6), (x - 2.2, y - 2.8), (x - 1.8, y - 4.0)]), (z - 2.2, [(2.8, top - 0.2), (x - 0.6, y + 0.6), (x + 0.2, y - 0.8)]), (z + 2.6, [(2.8, top + 0.3), (x - 0.6, y + 1.2), (x + 0.2, y - 0.2)]), (z + r + 1.4, [(1.8, top + 0.9), (x - 2.4, y + 0.6), (x - 1.6, y - 1.0)])], (x - 2, y - 6, z))
    for s in (-1, 1):
        for q, h in ((t.a + 1.0, y - 0.2), (t.b, y - 0.2)):
            m.rod("trim", (s * 1.8, h - 1.6, q), (s * (x - 3.4), h - 0.4, q), 0.24, IRON, "fender_stay")


def mudguard_quad_wide(m, t):
    """Flat and wide, with rubber along the edges: everything stays off you."""
    for end in "fr":
        z, r, y, x = arch(t, end)
        x += 0.5
        top = y + 1.4
        rows = [(z - r - 2.0, [(3.0, y - 1.8), (x - 0.5, y - 2.4), (x, y - 3.4)]), (z - r * 0.55, [(3.0, top), (x - 0.5, top - 0.4), (x + 0.2, y - 0.2)]), (z + r * 0.55, [(3.0, top), (x - 0.5, top - 0.4), (x + 0.2, y - 0.2)]), (z + r + 2.0, [(3.0, y - 1.8), (x - 0.5, y - 2.4), (x, y - 3.4)])]
        wing(m, rows, (x - 2, y - 6, z))
        wing(m, [(q, [p[2], (p[2][0] + 0.7, p[2][1] - 1.0)]) for q, p in rows], (x - 3, y - 4, z), PLASTIC, "fender_flare", "trim")
        for s in (-1, 1):
            m.rod("trim", (s * 1.8, y - 1.8, z), (s * (x - 3.0), top - 0.5, z), 0.26, IRON, "fender_stay")


def cycle(m, x, y, z, r, half, a0, a1, mat=M.paint, bone="body", side=1.0):
    n = max(5, int((a1 - a0) / 18))
    for s in (-1, 1):
        m.ring(bone, (s * x, y, z), r, r + 0.4, half, n, mat, 0, "fender", "cyc%.1f" % r, start=a0, arc=a1 - a0)
        if side:
            m.ring(bone, (s * (x + half), y, z), r - side, r + 0.2, 0.14, n, mat, 0, "fender_side", "cycs%.1f" % r, start=a0, arc=a1 - a0)


def mudguard_buggy_cycle(m, t):
    """A strip over each wheel, on a stalk."""
    for x, y, z, w in ((t.track, t.rf, t.a, t.front), (t.rtrack, t.rr, t.b, t.rear)):
        lift = 1.6
        cycle(m, x, y + lift, z, w.r + 0.5, w.w / 2 + 0.4, -40, 84)
        for s in (-1, 1):
            path(m, [(s * (x - w.w / 2 - 1.0), y + 0.6, z), (s * (x - w.w / 2 - 0.9), y + lift + w.r * 0.6, z), (s * (x - 0.6), y + lift + w.r + 0.55, z)], 0.28, IRON, name="fender_stay")


def mudguard_beach(m, t):
    """Fiberglass, blown up like balloons."""
    for x, y, z, w, out in ((t.track, t.rf, t.a, t.front, 0.8), (t.rtrack, t.rr, t.b, t.rear, 1.2)):
        r = w.r + 1.6
        inn, o = x - w.w / 2 - 1.8, x + w.w / 2 + out
        rows = []
        for deg in (-68, -40, -12, 16, 46, 74):
            a = math.radians(deg)
            zz, yy = z + r * math.sin(a), y + 0.7 + r * math.cos(a)
            k = 1.0 if abs(deg) < 60 else 0.7
            rows.append((zz, [(inn - 0.8, yy + 0.2), (x, yy + 1.3 * k), (o - 0.2, yy + 0.5 * k), (o + 0.4, yy - 1.0)]))
        wing(m, rows, (x - 1, y - 2, z), tol=0.3)
        for s in (-1, 1):
            m.rod("trim", (s * (inn - 2.2), y + 3.2, z), (s * (inn + 0.4), y + r + 0.4, z), 0.32, IRON, "fender_stay")


# ---------------------------------------------------------------- sides

def panel_quad_shrouds(m, t):
    """From the nose down past the engine, with a vent in each."""
    sy, sz = t.stem
    top = t.pan(t.s0) - 0.2
    f = t.floor
    for s in (-1, 1):
        q = lambda x, y, z: (s * x, y, z)
        m.surface("body", [q(3.0, top - 5.6, sz - 3.0), q(3.6, top - 1.0, sz - 2.2), q(3.4, top - 0.4, t.s0 + 1.0), q(3.6, top - 4.2, t.s0 + 0.2)], M.paint, None, "shroud", 0.3, PLASTIC, (s, 0, 0))
        m.surface("body", [q(3.4, top - 0.4, t.s0 + 1.0), q(3.6, top - 4.2, t.s0 + 0.2), q(3.2, top - 3.0, t.s1 - 3.4), q(2.9, t.pan(t.s1 - 2) - 0.4, t.s1 - 2.0)], M.paint, None, "side_panel", 0.3, PLASTIC, (s, 0, 0))
        m.panel("trim", [q(3.55, top - 4.6, sz - 1.8), q(3.8, top - 1.8, sz - 1.4), q(3.75, top - 1.6, t.s0 - 1.0), q(3.75, top - 3.6, t.s0 - 1.6)], NET, out=(s, 0, 0), name="shroud_vent")
        m.rod("trim", (s * 2.0, top - 2.0, sz - 1.0), (s * 3.4, top - 2.0, sz - 1.0), 0.24, IRON, "shroud_stay")


def pods(m, t, race):
    """What fills in between a kart's wheels."""
    y = t.floor
    x0, x1 = t.rail + 0.8, t.track + t.front.w / 2 - 0.4
    z0, z1 = t.a + t.rf + 1.4, t.b - t.rr - 1.4
    h = 2.6 if race else 2.2
    q = lambda k: z0 + (z1 - z0) * k
    if race:
        wing(m, [(q(0), [(x0, y + 1.2), (x1 - 1.6, y + 1.2), (x1 - 0.8, y + 0.4)]), (q(0.14), [(x0, y + h), (x1 - 0.8, y + h), (x1, y + 0.4)]), (q(0.86), [(x0, y + h + 0.6), (x1 - 0.6, y + h + 0.6), (x1 + 0.2, y + 0.4)]), (q(1), [(x0, y + h), (x1 - 0.4, y + h), (x1 + 0.3, y + 0.4)])],
             (x0, y - 1, q(0.5)), name="side_pod", tol=0.3)
        for s in (-1, 1):
            m.panel("body", [(s * x0, y + h, q(1)), (s * (x1 - 0.4), y + h, q(1)), (s * (x1 + 0.3), y + 0.4, q(1)), (s * x0, y + 0.4, q(1))], M.paint, out=(0, 0, 1), name="side_pod")
            m.panel("trim", [(s * (x1 - 0.35), y + 0.9, q(0.3)), (s * (x1 - 0.35), y + 0.9, q(0.7)), (s * (x1 - 0.72), y + h - 0.1, q(0.7)), (s * (x1 - 0.74), y + h - 0.1, q(0.3))], number("8"), out=(s, 0.4, 0), name="number")
    else:
        for s in (-1, 1):  # a nerf bar, with a board on it
            path(m, [(s * t.rail, y + 0.5, z0 + 0.4), (s * (x1 - 0.6), y + 0.8, z0 + 0.8), (s * (x1 - 0.6), y + 0.8, z1 - 0.8), (s * t.rail, y + 0.5, z1 - 0.4)], 0.4, M.chrome, name="nerf_bar")
            m.box("body", s * (x0 + x1 - 0.4) / 2 - (x1 - x0) / 2 + 0.4, y + 1.0, z0 + 1.4, s * (x0 + x1 - 0.4) / 2 + (x1 - x0) / 2 - 0.4, y + 1.3, z1 - 1.4, M.paint_edged, name="side_board")
    for s in (-1, 1):
        for k in (0.2, 0.8):
            tube(m, (s * t.rail, y + 0.5, q(k)), (s * (x0 + 1.4), y + 0.9, q(k)), 0.3, IRON, name="pod_bracket")


def panel_buggy_sheet(m, t):
    """Plain sheet, riveted on: it keeps the worst of it out."""
    c = Cage(t)
    x = c.W + 0.5
    if c.beach:
        flat(m, [(x, c.y - 0.4, -11.0), (x, 14.6, -11.0), (x, 12.0, -6.6), (x, c.y - 0.4, -6.6)], M.paint, (1, 0, 0), "side_panel")
        flat(m, [(x, c.y - 0.4, -6.6), (x, 12.0, -6.6), (x, 12.0, c.zb), (x, c.y - 0.4, c.zb)], M.paint, (1, 0, 0), "side_panel")
        m_ = c.zb + 2.4
        flat(m, [(x, c.y - 0.4, c.zb), (x, 12.0, c.zb), (x - 0.6, 12.6, m_), (x - 0.6, c.y + 1.4, m_)], M.paint, (1, 0, 0), "side_panel")
        return
    mid = (c.zb + c.zf) / 2 + 2.0
    flat(m, [(x, c.y, c.zf + 0.2), (c.X + 0.6, c.shin - 2.0, c.zf - 0.2), (x, c.y + 6.8, mid), (x, c.y, mid)], M.paint, (1, 0, 0), "side_panel")
    flat(m, [(x, c.y, mid), (x, c.y + 6.8, mid), (x - 0.2, c.y + 7.8, c.zb), (x, c.y, c.zb)], M.paint, (1, 0, 0), "side_panel")
    for s in (-1, 1):
        for z in (c.zf + 1.4, mid, c.zb - 0.6):
            for y in (c.y + 0.5, c.y + 5.6):
                m.box("trim", s * (x + 0.06) - 0.1, y - 0.2, z - 0.2, s * (x + 0.06) + 0.1, y + 0.2, z + 0.2, M.steel, name="rivet", share="rivet")
    m.panel("trim", [(-c.W + 0.6, c.y, c.zb + 0.5), (c.W - 0.6, c.y, c.zb + 0.5), (c.W - 0.6, c.y + 8.4, c.zb + 0.5), (-c.W + 0.6, c.y + 8.4, c.zb + 0.5)], ALU, out=(0, 0, -1), name="firewall", back=ALU)


def panel_buggy_tub(m, t):
    """A fiberglass tub with no doors: you step over the side."""
    c = Cage(t)
    x, y = c.W + 0.8, c.y - 0.2
    z0 = -11.2 if c.beach else c.zf - 0.4
    z1 = c.zb + (2.6 if c.beach else 0.8)
    hi, lo = (15.2, 11.4) if c.beach else (c.shin - 0.8, y + 6.6)
    k = lambda q: z0 + (z1 - z0) * q
    wing(m, [(k(q), [(x - 0.8, y), (x + 0.8, y + 2.0), (x + 0.9, (y + h) / 2 + 1), (x + 0.2, h), (x - 0.9, h + 0.1)]) for q, h in ((0.0, hi), (0.16, hi - 1.0), (0.34, lo), (0.72, lo), (0.9, lo + 1.6), (1.0, lo + 2.0))], (0, y + 2, k(0.5)), name="tub", tol=0.3)
    if not c.beach:
        m.panel("body", [(-c.W + 0.4, c.y, z1), (c.W - 0.4, c.y, z1), (c.W - 0.4, c.y + 8.4, z1), (-c.W + 0.4, c.y + 8.4, z1)], M.paint, out=(0, 0, -1), name="firewall", back=PLASTIC)
    for s in (-1, 1):
        m.rod("trim", (s * (x + 0.5), y + 1.0, k(0.06)), (s * (x + 0.5), y + 1.0, k(0.96)), 0.5, M.chrome, "side_bar", square=False)


def panel_sled(sport):
    def f(m, t):
        """Over the engine on both sides, under the hood."""
        f, sz, sy = t.floor, t.stem[1], t.stem[0]
        x = 5.7
        for s in (-1, 1):
            q = lambda x, y, z: (s * x, y, z)
            top = f + 6.4
            a = t.a + 2.4
            if sport:
                m.surface("body", [q(4.6, f + 1.8, a), q(x + 0.2, top, a - 0.4), q(x + 0.2, top, sz + 0.4), q(5.0, f + 0.4, sz + 1.6)], M.paint, None, "side_panel", 0.3, PLASTIC, (s, 0, 0))
                m.panel("trim", [q(5.25, f + 2.6, a + 1.4), q(x + 0.05, top - 1.0, a + 0.8), q(x + 0.05, top - 1.0, sz - 2.0), q(5.3, f + 2.0, sz - 1.2)], NET, out=(s, 0.1, 0), name="side_vent")
                m.surface("body", [q(x + 0.2, top, sz + 0.4), q(5.0, f + 0.4, sz + 1.6), q(4.4, f + 2.0, sz + 5.4), q(3.4, t.sy - 1.0, sz + 4.0)], M.paint, None, "knee_panel", 0.3, PLASTIC, (s, 0, 0.4))
            else:
                m.surface("body", [q(5.0, f + 0.6, a), q(x + 0.2, top, a - 0.4), q(x + 0.2, top, sz + 1.4), q(5.2, f + 0.2, sz + 1.4)], M.paint, None, "side_panel", 0.3, PLASTIC, (s, 0, 0))
                for i in range(4):
                    z = a + 1.6 + i * 1.3
                    m.box("trim", s * 5.6 - 0.25, f + 2.0, z - 0.3, s * 5.6 + 0.25, f + 5.4, z + 0.3, M.chrome, rot=(0, s * 14, 0), name="side_louver", share="sidelouver%d" % s)
                m.box("trim", s * 5.7 - 0.2, f + 5.6, a + 0.6, s * 5.7 + 0.2, f + 6.6, a + 1.4, M.leather((120, 78, 44)), name="hood_strap")
    return "toy:sled", f


# ---------------------------------------------------------------- tails, each with a taillight's place and a license plate's

def tails(t):
    """{tail: (y, z, how far it leans back)} for a taillight."""
    y = t.pan(t.s1) if t.astride else 0
    if t.style == "quad":
        return {"tail_quad_sport": (y + 0.7, t.tail + 0.1, 0), "tail_quad_utility": (y - 1.0, t.tail - 0.1, 0)}
    if t.style == "kart":
        return {"tail_kart_race": (t.rr * 2 + 0.4, t.tail + 0.7, 0), "tail_kart_bar": (t.rr * 2 + 0.6, t.tail + 0.6, 0)}
    if t.style == "buggy":
        h = {"crosskart_frame": 12.6, "sandrail_frame": 13.4, "beach_buggy_frame": 12.8}[t.id]
        return {"tail_buggy_cage": (h, t.tail + 0.4, 0), "tail_buggy_beach": (h + 0.6, t.tail + 0.6, 0)}
    k = D.SKIDS[t.id]
    return {"tail_sled_flap": (k.top + 2.2, t.tail + 0.4, 0), "tail_sled_short": (k.top + 2.0, t.tail - 0.4, 0)}


def hanger(m, t, tail, drop=2.9, w=4.0):
    y, z, _ = tails(t)[tail]
    m.rod("trim", (0, y - 0.2, z - 0.5), (0, y - drop, z - 0.1), 0.35, BLACK, "plate_hanger")
    P.plate(m, 1, y - drop, z + 0.35, w=w, h=2.4)


def tail_quad_sport(m, t):
    """A sharp little tail between the fenders, and a grab bar."""
    y, z, _ = tails(t)["tail_quad_sport"]
    p = t.pan(t.s1)
    shell(m, "body", [(t.s1 - 1.0, [(2.9, p - 1.6), (3.0, p - 0.2), (0, p + 0.4)]), (t.s1 + 1.6, [(2.2, p - 1.2), (2.4, p + 0.5), (0, p + 1.2)]), (z - 0.3, [(1.5, p - 0.2), (1.7, p + 1.2), (0, p + 1.7)])], closed=True, name="tail", back=M.dark_paint, tol=0.3)
    both(m, [(2.2, p - 1.0, t.s1 - 0.6), (3.4, p + 0.4, t.s1 + 1.4), (3.0, p + 0.6, z - 0.4), (0, p + 0.6, z - 0.2)], 0.34, ALU, "grab_bar")
    hanger(m, t, "tail_quad_sport")


def tail_quad_utility(m, t):
    """A flat back between the fenders, with a hitch."""
    y, z, _ = tails(t)["tail_quad_utility"]
    p = t.pan(t.s1)
    m.box("body", -4.6, p - 3.0, z - 0.7, 4.6, p + 0.4, z - 0.3, M.paint_edged, name="tail")
    m.box("body", -4.0, p, t.s1 - 0.6, 4.0, p + 0.4, z - 0.4, M.paint_edged, name="tail")
    back = t.tail + 4.0  # (where the game has a trailer's coupler, and how high)
    m.box("trim", -0.7, t.rr - 0.6, z - 3.0, 0.7, t.rr + 0.4, back - 0.6, IRON, name="hitch")
    m.box("trim", -0.6, t.rr + 0.2, back - 1.6, 0.6, 8.2, back - 0.6, IRON, name="hitch_riser")
    m.box("trim", -0.8, 7.7, back - 1.6, 0.8, 8.3, back + 0.8, IRON, name="hitch_tongue")
    P.tube(m, "trim", (0, 8.3, back), (0, 8.9, back), 0.45, M.chrome, 8, "ball_neck")
    P.tube(m, "trim", (0, 8.9, back), (0, 10.4, back), 0.85, M.chrome, 10, "hitch_ball")
    m.rod("trim", (0, t.rr, z - 1.0), (0, p - 2.6, z - 0.6), 0.4, IRON, "tail_bracket")
    hanger(m, t, "tail_quad_utility", 3.2)


def tail_kart_race(m, t):
    """A fat plastic bumper as wide as the wheels."""
    y, z, _ = tails(t)["tail_kart_race"]
    w = t.rtrack + t.rear.w / 2 - 0.4
    r = t.rr
    shell(m, "body", [(z - 1.8, [(w - 0.4, r - 0.8), (w, r + 0.4), (w - 0.6, r + 1.6), (0, r + 1.8)]), (z - 0.4, [(w - 1.0, r - 0.7), (w - 0.6, r + 0.4), (w - 1.2, r + 1.4), (0, r + 1.6)])], closed=True, name="tail", back=M.dark_paint, tol=0.3)
    both(m, [(t.rail, t.floor + 0.5, t.b + 1.0), (t.rail - 0.6, r + 0.4, z - 1.6)], 0.4, IRON, "bumper_stay")
    m.box("trim", -1.0, r + 1.4, z - 1.4, 1.0, y - 0.6, z - 0.6, BLACK, name="lamp_post")
    P.plate(m, 1, r + 0.5, z - 0.1, w=4.0, h=1.9)


def tail_kart_bar(m, t):
    """A bent bar, to push it by."""
    y, z, _ = tails(t)["tail_kart_bar"]
    for q in (-0.6, 1.2):
        both(m, [(t.rail, t.floor + 0.5, t.b), (t.rail, t.rr + q, t.b + t.rr), (t.rail - 1.2, t.rr + q, z - 0.6), (0, t.rr + q, z - 0.6)], 0.4, M.chrome, "rear_bar")
    m.rod("trim", (0, t.rr - 0.6, z - 0.6), (0, y, z - 0.5), 0.34, M.chrome, "rear_bar", square=False)
    m.box("body", -t.rail + 1.6, t.rr - 0.2, z - 0.6, t.rail - 1.6, t.rr + 0.8, z - 0.3, M.paint_edged, name="tail")
    P.plate(m, 1, t.rr + 0.1, z + 0.1, w=3.6, h=2.2)


def behind(t):
    """Where the back of a buggy's frame is, for what's hung on it: x, y, z."""
    return (3.2, t.floor + 1.0, t.gear[1] + 1.0) if t.id == "beach_buggy_frame" else (3.4, t.floor + 1.5, t.b + 4.0)


def tail_buggy_cage(m, t):
    """Tubes round the engine, so that it lands on them."""
    y, z, _ = tails(t)["tail_buggy_cage"]
    x0, y0, z0 = behind(t)
    c = Cage(t)
    f = t.floor
    both(m, [(x0, y0, z0), (4.6, y0 - 0.6, z - 2.4), (4.4, y0 + 1.6, z - 0.6), (4.0, y, z - 0.6), (3.8, y + 0.8, z - 2.0), (4.2, f + 9.4, t.b + 1.4)], 0.44, GLOSS, "engine_cage")
    for yy in (y0 + 1.6, y):
        across(m, 4.2, yy, z - 0.6, 0.4, GLOSS, "engine_cage")
    m.panel("body", [(-3.8, y + 1.0, z - 2.0), (3.8, y + 1.0, z - 2.0), (4.0, f + 10.4, t.b + 2.4), (-4.0, f + 10.4, t.b + 2.4)] if False else [(-3.9, y - 1.4, z - 0.4), (3.9, y - 1.4, z - 0.4), (3.9, y + 0.5, z - 0.4), (-3.9, y + 0.5, z - 0.4)], M.paint, out=(0, 0, 1), name="tail", back=PLASTIC)
    hanger(m, t, "tail_buggy_cage", 3.2)


def tail_buggy_beach(m, t):
    """A round deck over the gearbox, and a chrome bar round the engine."""
    y, z, _ = tails(t)["tail_buggy_beach"]
    x0, y0, z0 = behind(t)
    c = Cage(t)
    b0, b1 = (c.zb + 4.4, t.gear[1] - 0.6) if c.beach else (c.zb + 0.8, t.b - 1.6)
    h = 13.8 if c.beach else c.y + 9.0
    w = c.W + 0.6
    if b1 - b0 > 1.0:
        shell(m, "body", [(b0, [(w + 0.6, h - 3.4), (w + 0.4, h - 1.0), (w - 1.4, h + 0.6), (0, h + 1.0)]), (b1, [(5.6, h - 3.6), (5.6, h - 1.4), (4.4, h - 0.2), (0, h + 0.2)])], caps=(False, False), name="deck", back=M.dark_paint, tol=0.3)
    for q in (y - 1.2, y - 5.0):
        both(m, [(0, q, z - 0.5), (4.4, q, z - 0.5), (5.8, q, z - 1.8), (5.6, q, z - 5.4)], 0.46, M.chrome, "rear_bumper")
    for s in (-1, 1):
        m.rod("trim", (s * 3.4, y - 5.0, z - 0.5), (s * 3.4, y - 1.2, z - 0.5), 0.4, M.chrome, "rear_bumper", square=False)
        path(m, [(s * 5.6, y - 5.0, z - 5.4), (s * x0, y0, z0)], 0.4, M.chrome, name="bumper_stay")
        m.panel("body", [(s * 0.2, y - 0.8, z - 0.2), (s * 4.0, y - 0.8, z - 0.2), (s * 3.4, y + 0.9, z - 0.3), (s * 0.2, y + 1.1, z - 0.3)], M.paint, out=(0, 0, 1), name="tail", back=PLASTIC)
    P.plate(m, 1, y - 3.2, z + 0.1, w=4.6, h=2.6)


def tail_sled_flap(m, t):
    """A flap to stop the snow landing on whoever's behind."""
    y, z, _ = tails(t)["tail_sled_flap"]
    k = D.SKIDS[t.id]
    e = t.tail - 1.6
    m.box("body", -4.2, k.top + 1.2, e - 3.0, 4.2, k.top + 1.9, z - 0.4, M.paint_edged, name="tail")
    m.box("body", -4.2, k.top - 0.8, z - 0.7, 4.2, y + 0.9, z - 0.3, M.paint_edged, name="tail")
    m.panel("trim", [(-4.0, k.top - 0.6, z - 0.5), (4.0, k.top - 0.6, z - 0.5), (4.3, 1.6, z + 1.0), (-4.3, 1.6, z + 1.0)], M.on(M.rubber, M.letters("SNOW", (214, 214, 208))), out=(0, 0.1, 1), name="snow_flap", back=M.rubber)
    P.plate(m, 1, k.top - 0.5, z + 0.4, w=4.0, h=2.2)


def tail_sled_short(m, t):
    """Hardly there: less to catch on the way up."""
    y, z, _ = tails(t)["tail_sled_short"]
    k = D.SKIDS[t.id]
    m.panel("body", [(-3.8, k.top + 1.3, z - 3.4), (3.8, k.top + 1.3, z - 3.4), (2.2, y + 0.9, z - 0.4), (-2.2, y + 0.9, z - 0.4)], M.paint, out=(0, 1, -0.2), name="tail", back=PLASTIC)
    for s in (-1, 1):
        m.panel("body", [(s * 3.8, k.top + 1.3, z - 3.4), (s * 2.2, y + 0.9, z - 0.4), (s * 2.2, y - 0.8, z - 0.4), (s * 3.8, k.top + 0.9, z - 3.0)], M.paint, out=(s, 0, 0.4), name="tail", back=PLASTIC)
    m.panel("body", [(-2.2, y - 0.8, z - 0.4), (2.2, y - 0.8, z - 0.4), (2.2, y + 0.9, z - 0.4), (-2.2, y + 0.9, z - 0.4)], M.paint, out=(0, 0, 1), name="tail", back=PLASTIC)
    m.panel("trim", [(-3.6, k.top + 0.2, z - 0.8), (3.6, k.top + 0.2, z - 0.8), (3.2, k.top - 3.6, z - 0.2), (-3.2, k.top - 3.6, z - 0.2)], M.rubber, out=(0, 0, 1), name="snow_flap", back=M.rubber)
    P.plate(m, 1, k.top - 1.4, z + 0.1, w=3.6, h=2.0)


# ---------------------------------------------------------------- tops and screens

def roofline(t):
    """(half its width in front, and behind, y in front, and behind, z in front, and behind) of the top of a buggy's cage."""
    c = Cage(t)
    if c.beach:
        return c.wide[1], c.X * 0.8, c.head[0] + 0.5, c.T + 0.7, c.head[1], c.zb
    return c.X * 0.84 + 0.4, c.X * 0.86 + 0.4, c.T + 0.5, c.T + 0.9, c.zf + 5.0, c.zb + 0.8


def posts(m, t, mat, r=0.36):
    """What holds a top up in front, where there's no cage to."""
    c = Cage(t)
    if c.beach:
        w0, w1, y0, y1, z0, z1 = roofline(t)
        both(m, [(c.wide[0], c.foot[0], c.foot[1]), (w0, y0 - 0.3, z0)], r, mat, "top_post")
        both(m, [(w0, y0 - 0.3, z0), (w1, y1 - 0.5, z1)], r, mat, "top_rail")
        across(m, w0, y0 - 0.3, z0, r, mat, "top_rail")


def canopy_sheet(m, t):
    """A sheet of aluminum between you and the sky."""
    w0, w1, y0, y1, z0, z1 = roofline(t)
    posts(m, t, GLOSS)
    m.panel("body", [(-w0, y0, z0), (w0, y0, z0), (w1, y1, z1), (-w1, y1, z1)], M.paint, out=(0, 1, 0), name="roof", back=PLASTIC)
    for s in (-1, 1):
        m.panel("body", [(s * w0, y0, z0), (s * w1, y1, z1), (s * (w1 + 0.5), y1 - 0.8, z1), (s * (w0 + 0.5), y0 - 0.8, z0)], M.paint, out=(s, 0.3, 0), name="roof_edge", back=PLASTIC)
        for k in (0.2, 0.5, 0.8):
            y, z = y0 + (y1 - y0) * k, z0 + (z1 - z0) * k
            m.box("body", s * 2.2 - 1.2, y + 0.02, z - 0.3, s * 2.2 + 1.2, y + 0.3, z + 0.3, M.paint_edged, name="roof_rib", share="roofrib")
    m.panel("body", [(-w0, y0, z0), (w0, y0, z0), (w0 - 0.3, y0 - 0.9, z0 - 0.8), (-w0 + 0.3, y0 - 0.9, z0 - 0.8)], M.paint, out=(0, 0.6, -1), name="roof_edge", back=PLASTIC)


def canopy_surrey(m, t):
    """Stripes, and a fringe all the way round. It's never been anywhere in a hurry."""
    w0, w1, y0, y1, z0, z1 = roofline(t)
    posts(m, t, M.chrome)
    w0, w1, z0, z1 = w0 + 0.8, w1 + 0.8, z0 - 1.4, z1 + 1.0

    def stripes(F, rgba):
        k = np.floor((F.x + 40) / 1.9).astype(int) % 2 == 0
        rgba[..., :3] = np.where(k[..., None], (236, 234, 224), (52, 150, 160))
        rgba[..., :3] *= (0.94 + 0.06 * np.sin(F.z * 1.3))[..., None]
    top = max(y0, y1) + 1.5
    zm = (z0 + z1) / 2
    for a, b, wa, wb, ya, yb in ((z0, zm, w0, (w0 + w1) / 2, y0, top), (zm, z1, (w0 + w1) / 2, w1, top, y1)):
        for s in (-1, 1):
            m.surface("trim", [(0, ya + 0.5, a), (s * wa, ya, a), (s * wb, yb - (0.5 if yb == top else 0), b), (0, yb + 0.5, b)], stripes, None, "surrey_top", 0.3, stripes, (0, 1, 0))

    def fringe(F, rgba):
        u = F.x if F.w > 0 and abs(F.x.max() - F.x.min()) > abs(F.z.max() - F.z.min()) else F.z
        rgba[..., :3] = (240, 238, 228)
        rgba[(F.b > F.h * 0.4) & (np.mod(u, 0.5) < 0.22), 3] = 0
        rgba[F.b < F.h * 0.25, :3] = (40, 128, 138)
    for s in (-1, 1):
        for a, b, wa, wb, ya, yb in ((z0, zm, w0, (w0 + w1) / 2, y0, top - 0.5), (zm, z1, (w0 + w1) / 2, w1, top - 0.5, y1)):
            m.panel("trim", [(s * wa, ya, a), (s * wb, yb, b), (s * wb, yb - 1.5, b), (s * wa, ya - 1.5, a)], fringe, out=(s, 0, 0), name="fringe", back=fringe)
    for z, w, y, o in ((z0, w0, y0, -1), (z1, w1, y1, 1)):
        m.panel("trim", [(-w, y, z), (w, y, z), (w, y - 1.5, z), (-w, y - 1.5, z)], fringe, out=(0, 0, o), name="fringe", back=fringe)


def screen(high, glass, wrap=0.0, frame=None):
    """`high`: against how high it could be."""
    def f(m, t):
        if t.style == "buggy":
            c = Cage(t)
            (y0, z0), (y1, z1) = c.foot, c.head
            w0, w1 = c.wide
            y0, z0 = y0 + 0.4, z0 - 0.35
            k = high
            wt, yt, zt = w0 + (w1 - w0) * k, y0 + (y1 - y0) * k, z0 + (z1 - z0) * k
            m.panel("trim", [(-w0 + 0.3, y0, z0), (w0 - 0.3, y0, z0), (wt - 0.3, yt, zt), (-wt + 0.3, yt, zt)], glass, out=(0, 0.3, -1), name="windscreen")
            both(m, [(w0, y0 - 0.2, z0), (wt, yt, zt), (0, yt, zt)] if frame else [(w0, y0 - 0.2, z0), (wt, yt, zt)], 0.32, frame or BLACK, "screen_frame")
            if wrap:
                for s in (-1, 1):
                    m.panel("trim", [(s * w0, y0, z0), (s * wt, yt, zt), (s * (wt + 0.3), yt - 1.4, zt + 3.4), (s * (w0 + 0.3), y0, z0 + 4.4)], glass, out=(s, 0, 0), name="windscreen")
            return
        sy, sz = t.stem
        sled = t.style == "sled"
        y0, z0 = (sy - 1.4, sz - 4.6) if sled else (sy - 0.9, sz - 3.0)
        h = 10.0 * high
        lean = 0.5
        w0, w1 = (3.8, 2.8) if sled else (2.6, 2.2)
        q = lambda x, up, back=0.0: (x, y0 + up, z0 + up * lean + back)
        m.panel("trim", [q(-w0, 0), q(w0, 0), q(w0 + 0.3, h * 0.6), q(w1, h), q(-w1, h), q(-w0 - 0.3, h * 0.6)], glass, out=(0, 0.4, -1), name="windscreen")
        for s in (-1, 1):
            o = 2.4 + wrap
            m.panel("trim", [q(s * w0, 0), q(s * (w0 + o * 0.6), -0.6, 2.6), q(s * (w0 + o * 0.7), h * 0.5, 2.0), q(s * (w0 + 0.3), h * 0.6)], glass, out=(s, 0.2, -0.6), name="windscreen")
            m.rod("trim", q(s * 1.6, 0.6, 0.2), (s * 1.2, sy - 1.6, sz - 1.4), 0.24, BLACK, "screen_bracket")
            if wrap and high > 0.7:  # and guards for your hands
                x, y, z = s * 8.2, sy + 3.4, sz - 1.2
                m.panel("trim", [(x - 1.9, y - 1.6, z), (x + 1.9, y - 1.6, z + 0.6), (x + 1.7, y + 2.6, z + 1.6), (x - 1.5, y + 2.6, z + 1.0)], glass, out=(0, 0.2, -1), name="hand_guard")
                m.rod("trim", q(s * (w0 + o * 0.65), h * 0.3, 2.2), (x - s * 1.6, y + 0.2, z + 0.5), 0.26, BLACK, "hand_guard_bracket")
                m.rod("trim", q(s * (w0 + o * 0.3), h * 0.12, 1.2), (x - s * 1.7, y - 1.4, z + 0.3), 0.26, BLACK, "hand_guard_bracket")
        if frame:
            m.rod("trim", q(-w1, h), q(w1, h), 0.24, frame, "screen_strip")
    return "toy:tall", f


# ---------------------------------------------------------------- racks, and what's on them

def deck(t):
    """Where things are carried: how high, its two ends, half how wide, and where it stands: [(x, y, z)] on the right."""
    if t.style == "quad":
        y, z0 = t.pan(t.s1) + 1.9, t.s1 + (0.6 if len(t.hips) == 1 else 1.4)
        return y, z0, max(t.tail + 1.0, z0 + 5.6), 5.4, [(3.4, y - 2.8, z0 + 0.6), (3.4, y - 2.8, t.tail - 1.6)]
    if t.style == "sled":
        k = D.SKIDS[t.id]
        e = t.tail - 1.4
        return k.top + 2.4, max(t.s1 + 1.0, e - 9.0), e, 3.9, [(3.6, k.top + 1.0, max(t.s1 + 1.0, e - 9.0) + 0.6), (3.6, k.top + 1.0, e - 0.6)]
    c = Cage(t)
    if c.beach:
        return 18.4, c.zb + 5.6, c.zb + 13.0, 5.0, [(5.8, 15.0, c.zb + 1.8), (3.2, t.floor + 1.0, t.gear[1] + 1.0)]
    w0, w1, y0, y1, z0, z1 = roofline(t)
    return max(y0, y1) + 1.0, z0 + 0.4, z1 - 0.2, w0 - 0.4, [(w0 - 0.5, y0 - 0.6, z0 + 0.6), (w1 - 0.5, y1 - 0.6, z1 - 0.6)]


def rack(m, t, mat=GLOSS):
    y, z0, z1, w, feet = deck(t)
    for s in (-1, 1):
        m.rod("trim", (s * w, y, z0), (s * w, y, z1), 0.34, mat, "rack", square=False)
        for (x, fy, fz), z in zip(feet, (z0 + 0.6, z1 - 0.6)):
            tube(m, (s * x, fy, fz), (s * min(w - 0.4, max(x, w * 0.6)), y - 0.1, z), 0.3, mat, name="rack_leg")
    n = max(3, round((z1 - z0) / 1.8))
    for i in range(n + 1):
        z = z0 + (z1 - z0) * i / n
        m.rod("trim", (-w, y, z), (w, y, z), 0.26 if 0 < i < n else 0.34, mat, "rack", square=False)
    return y + 0.3, z0, z1, w


def carrier_racks(m, t):
    """Tube racks: in front as well, where there's room for one."""
    y, z0, z1, w = rack(m, t)
    if t.style == "quad":
        lx, ly, lz = D.lamps(t)["headlights"]
        a, b, h, q = t.nose + 0.4, t.stem[1] - 3.6, ly + 3.4, 5.8
        for s in (-1, 1):
            m.rod("trim", (s * q, h, a), (s * q, h, b), 0.34, GLOSS, "rack", square=False)
            tube(m, (s * 3.0, t.floor + 6.4, t.a - 1.0), (s * 4.0, h, t.a - 1.6), 0.3, GLOSS, name="rack_leg")
        for i in range(5):
            z = a + (b - a) * i / 4
            m.rod("trim", (-q, h, z), (q, h, z), 0.26 if 0 < i < 4 else 0.34, GLOSS, "rack", square=False)
    for s in (-1, 1):  # a rail to tie to
        m.rod("trim", (s * w, y + 1.0, z0 + 0.6), (s * w, y + 1.0, z1), 0.26, GLOSS, "rack_rail", square=False)
        for z in (z0 + 0.6, z1):
            m.rod("trim", (s * w, y - 0.2, z), (s * w, y + 1.0, z), 0.26, GLOSS, "rack_rail", square=False)


def carrier_box(m, t):
    """A lidded box, with a lock."""
    y, z0, z1, w = rack(m, t)
    w -= 0.4
    m.box("trim", -w, y, z0 + 0.3, w, y + 3.6, z1 - 0.2, PLASTIC, name="cargo_box")
    m.box("trim", -w - 0.2, y + 3.6, z0 + 0.1, w + 0.2, y + 4.8, z1, {"*": PLASTIC, "up": M.slats((52, 54, 60), (34, 35, 38), 1.2, 0.3)}, name="cargo_lid")
    m.box("body", -w + 0.8, y + 4.75, z0 + 1.0, w - 0.8, y + 4.95, z1 - 0.9, M.paint_edged, name="cargo_panel")
    for s in (-1, 1):
        m.box("trim", s * w * 0.6 - 0.5, y + 3.0, z1 - 0.3, s * w * 0.6 + 0.5, y + 4.2, z1 + 0.15, ALU, name="latch", share="latch")


def carrier_cooler(m, t):
    """For the fish. Or for lunch."""
    y, z0, z1, w = rack(m, t)
    w = min(w - 0.6, 4.4)
    b = min(z1, z0 + 6.6)
    m.box("trim", -w, y, z0 + 0.3, w, y + 4.0, b - 0.2, M.flat((196, 40, 38), 0.03), name="cooler")
    m.box("trim", -w - 0.15, y + 4.0, z0 + 0.15, w + 0.15, y + 5.0, b, WHITE, name="cooler_lid")
    for s in (-1, 1):
        m.box("trim", s * (w + 0.2) - 0.2, y + 2.6, z0 + 1.6, s * (w + 0.2) + 0.2, y + 3.2, b - 1.6, WHITE, name="cooler_handle", share="coolerhandle")
        m.rod("trim", (s * w * 0.5, y + 5.1, z0), (s * w * 0.5, y + 5.1, b + 0.1), (0.3, 0.1), ORANGE, "strap")
    if z1 - b > 1.0:
        P.tube(m, "trim", (-w, y + 1.0, (z1 + b) / 2), (w, y + 1.0, (z1 + b) / 2), 0.9, M.cloth((86, 100, 64), (70, 84, 52)), 10, "bedroll")


def carrier_cans(m, t):
    """Two cans of fuel and a shovel: for going further than you should."""
    y, z0, z1, w = rack(m, t)
    q = min(w - 0.4, 4.6)
    m_ = min(z1, z0 + 5.0)
    for s in (-1, 1):
        m.box("trim", s * q * 0.5 - q * 0.42, y, z0 + 0.4, s * q * 0.5 + q * 0.42, y + 4.8, m_ - 0.4, {"*": M.flat((186, 36, 32), 0.05), "south": M.on(M.flat((186, 36, 32), 0.05), M.slats((186, 36, 32), (130, 24, 22), 1.0, 0.2)), "north": M.on(M.flat((186, 36, 32), 0.05), M.slats((186, 36, 32), (130, 24, 22), 1.0, 0.2))}, name="gas_can", share="gascan")
        m.box("trim", s * q * 0.5 - 0.9, y + 4.8, z0 + 1.6, s * q * 0.5 + 0.9, y + 5.6, z0 + 2.2, IRON, name="can_handle", share="canhandle")
        m.rod("trim", (s * q * 0.5, y + 4.95, z0), (s * q * 0.5, y + 4.95, m_), (0.3, 0.1), BLACK, "strap")
    m.rod("trim", (-w + 0.4, y + 0.5, z0 - 0.4), (w - 2.4, y + 0.5, z0 - 0.4), 0.26, M.wood(), "shovel", square=False)
    m.box("trim", w - 2.4, y - 0.1, z0 - 0.6, w - 0.2, y + 1.3, z0 - 0.3, IRON, name="shovel_blade")


# ---------------------------------------------------------------- flags and wings

def mast(t):
    """What a whip's screwed to."""
    if t.style == "quad":
        return -4.6, t.pan(t.s1) - 0.6, t.b + 2.6
    if t.style == "kart":
        return -t.rail + 0.6, t.rr + 1.2, t.b + t.rr
    if t.style == "sled":
        return -3.6, D.SKIDS[t.id].top + 1.2, t.tail - 2.6
    c = Cage(t)
    return -c.X * 0.84, c.T, c.zb + 0.9


def whip_flag(m, t):
    """So that whoever's coming over the next dune knows you're there."""
    x, y, z = mast(t)
    h = 18.0
    m.box("trim", x - 0.6, y - 1.6, z - 0.6, x + 0.6, y + 0.2, z + 0.6, IRON, name="whip_mount")
    P.tube(m, "trim", (x, y, z), (x, y + 1.6, z), 0.42, M.slats((180, 183, 190), (40, 41, 45), 0.4, 0.2), 8, "whip_spring")
    m.rod("trim", (x, y + 1.4, z), (x, y + h, z + 1.6), 0.2, WHITE, "whip", square=False)

    def f(F, rgba):
        rgba[..., :3] = (244, 112, 24)
        rgba[np.abs(F.a - F.w * 0.4) < 0.4, :3] = (250, 214, 60)
        rgba[..., :3] *= (0.92 + 0.08 * np.sin(F.a * 1.6))[..., None]
    m.panel("trim", [(x, y + h, z + 1.7), (x, y + h - 3.6, z + 1.4), (x + 0.3, y + h - 2.1, z + 7.0)], f, out=(1, 0, 0), name="flag", back=f)


def whip_led(m, t):
    """Six feet of light, going through every color there is."""
    from custom_extras import dotted
    for s in (-1, 1):
        x, y, z = mast(t)
        x *= s
        h = 15.0
        m.box("trim", x - 0.6, y - 1.6, z - 0.6, x + 0.6, y + 0.4, z + 0.6, IRON, name="whip_mount")
        P.tube(m, "trim", (x, y + 0.2, z), (x, y + 1.4, z), 0.5, ALU, 8, "whip_base")
        m.rod("glow", (x, y + 1.4, z), (x, y + h, z + 1.2), 0.3, dotted, "whip_light")
        P.tube(m, "trim", (x, y + h - 0.1, z + 1.2), (x, y + h + 0.4, z + 1.2), 0.36, BLACK, 8, "whip_cap")


def wing_buggy(m, t):
    """It holds the back down. At thirty miles an hour it holds it down very slightly."""
    c = Cage(t)
    y, z = c.T + 3.2, c.zb + 3.4
    w = c.W + 0.6
    for d, a in ((0.0, 12), (2.6, 30)):
        m.box("body", -w, y - 0.18 + d * 0.3, z + d, w, y + 0.18 + d * 0.3, z + d + 2.8, M.paint_edged, rot=(a, 0, 0), pivot=(0, y + d * 0.3, z + d), name="wing", split=15)
    for s in (-1, 1):
        m.panel("trim", [(s * w, y - 1.0, z - 0.6), (s * w, y + 1.4, z - 0.2), (s * w, y + 2.4, z + 5.4), (s * w, y - 0.6, z + 5.4)], PLASTIC, out=(s, 0, 0), name="wing_end", back=PLASTIC)
        tube(m, (s * c.X * 0.7, c.T + 0.2, c.zb + 0.6), (s * 3.6, y - 0.1, z + 1.6), 0.36, GLOSS, name="wing_strut")
        tube(m, (s * c.X * 0.7, c.T - 0.6, c.zb + 1.4), (s * 3.6, y + 0.4, z + 3.8), 0.36, GLOSS, name="wing_strut")


# ---------------------------------------------------------------- lamps; zero is the middle of the lens's face, and they look to -z. The game mirrors the left one

def turn(m, x=1.0, y=-1.6):
    P.lamp(m, "trim", x, y, 0.2, 0.55, 0.3, 0.2, M.amber_plain, name="winker")
    for side in (1, -1):
        P.signal(m, side, x - 0.55, y - 0.3, 0.0, x + 0.55, y + 0.3, 0.4)


def lamp_toy_round(m):
    """Plain round ones."""
    P.tube(m, "trim", (0, 0, 0.1), (0, 0, 1.6), 1.45, BLACK, 12, "lamp_bucket")
    m.ring("trim", (0, 0, 0.0), 1.15, 1.5, 0.16, 12, M.chrome, 2, "lamp_ring", "toylampring")
    P.roundel(m, "lights", (0, 0, -0.02), 2, -1, 1.2, round_lens(0, 0, 1.2), "headlight")
    winks(m, 0, -1.8)


def winks(m, x, y, w=0.6, h=0.26):
    """A turn signal under each lamp: the game draws whichever side's blinking."""
    m.box("trim", x - w, y - h, -0.05, x + w, y + h, 0.5, M.amber_plain, name="winker")
    P.signal(m, 1, x - w, y - h, -0.05, x + w, y + h, 0.5)


def lamp_toy_slit(m):
    """Narrow and mean, with a tooth of light under each."""
    m.panel("lights", [(-1.6, -0.5, 0), (1.5, 0.1, 0.0), (1.8, 0.8, 0.1), (-1.5, 0.4, 0)], BRIGHT, out=(0, 0, -1), name="headlight")
    m.panel("trim", [(-1.9, -0.9, 0.06), (1.7, -0.2, 0.06), (2.1, 1.1, 0.12), (-1.8, 0.7, 0.06)], BLACK, out=(0, 0, -1), name="lamp_housing")
    m.panel("lights", [(-1.6, -1.2, 0), (0.6, -0.8, 0), (0.6, -0.6, 0), (-1.6, -0.95, 0)], BRIGHT, out=(0, 0, -1), name="running_light")
    winks(m, 1.1, -0.95, 0.5, 0.2)


def lamp_toy_bug(m):
    """Big chromed ones on stalks, like a frog's."""
    P.lathe(m, "trim", (0, 0, 0), [(0.0, 1.7), (1.0, 1.7), (2.2, 1.1), (2.8, 0.3)], 12, M.chrome, "lamp_shell")
    m.ring("trim", (0, 0, 0.0), 1.4, 1.8, 0.2, 12, M.chrome, 2, "lamp_ring", "buglampring")
    P.roundel(m, "lights", (0, 0, -0.02), 2, -1, 1.45, round_lens(0, 0, 1.45), "headlight")
    m.rod("trim", (0, -1.4, 1.2), (0, -2.4, 1.4), 0.36, M.chrome, "lamp_stalk", square=False)
    winks(m, 0, -2.3, 0.5, 0.3)


def lamp_bar(m):
    """Twelve diodes in a row. Turns night into day, for everybody."""
    m.box("trim", -5.4, -0.75, 0.1, 5.4, 0.75, 1.3, {"*": BLACK, "south": M.slats((52, 54, 60), (24, 25, 28), 0.5, 0.25, vertical=True)}, name="light_bar")

    def cells(F, rgba):
        a = np.mod(F.a, F.w / 12) - F.w / 24
        d = np.hypot(a, F.b - F.h / 2)
        rgba[..., :3] = (40, 42, 48)
        rgba[d < 0.42, :3] = (222, 232, 246)
        rgba[d < 0.22, :3] = (255, 255, 255)
    m.box("lights", -5.2, -0.55, 0.0, 5.2, 0.55, 0.2, {"north": cells, "*": BLACK}, name="headlight")
    for s in (-1, 1):
        m.box("trim", s * 4.2 - 0.3, -1.6, 0.4, s * 4.2 + 0.3, -0.6, 1.0, IRON, name="bar_bracket", share="ledbracket")
        m.box("trim", s * 5.75 - 0.35, -0.5, 0.1, s * 5.75 + 0.35, 0.5, 0.9, M.amber_plain, name="winker", share="ledwink")
        P.signal(m, s, s * 5.75 - 0.35, -0.5, 0.1, s * 5.75 + 0.35, 0.5, 0.9)


PARTS = {
    "saddle_quad": ("toy:astride", saddle_quad), "saddle_quad_race": ("toy:astride", saddle_quad_race), "saddle_quad_touring": ("toy:astride", saddle_quad_touring),
    "bucket_shell": ("toy:seated", bucket_shell), "bucket_suspension": ("toy:seated", bucket_suspension), "bucket_plush": ("toy:seated", bucket_plush),
    "wheel_kart": ("one", wheel_kart), "wheel_buggy": ("one", wheel_buggy), "wheel_dish": ("one", wheel_dish),
    "nose_quad_sport": ("toy:quad", nose_quad_sport), "nose_quad_utility": ("toy:quad", nose_quad_utility), "nose_kart_race": ("toy:kart", nose_kart_race), "nose_kart_classic": ("toy:kart", nose_kart_classic),
    "nose_buggy_sheet": ("toy:buggy", nose_buggy_sheet), "nose_buggy_beach": ("toy:buggy", nose_buggy_beach),
    "nose_sled_trail": ("toy:sled", nose_sled_trail), "nose_sled_race": ("toy:sled", nose_sled_race), "nose_sled_retro": ("toy:sled", nose_sled_retro),
    "mudguard_quad_sport": ("toy:quad", mudguard_quad_sport), "mudguard_quad_wide": ("toy:quad", mudguard_quad_wide), "mudguard_buggy_cycle": ("toy:buggy", mudguard_buggy_cycle), "mudguard_beach": ("toy:buggy", mudguard_beach),
    "panel_quad_shrouds": ("toy:quad", panel_quad_shrouds), "panel_kart_pods": ("toy:kart", lambda m, t: pods(m, t, True)), "panel_kart_bars": ("toy:kart", lambda m, t: pods(m, t, False)),
    "panel_buggy_sheet": ("toy:buggy", panel_buggy_sheet), "panel_buggy_tub": ("toy:buggy", panel_buggy_tub), "panel_sled_sport": panel_sled(True), "panel_sled_retro": panel_sled(False),
    "tail_quad_sport": ("toy:quad", tail_quad_sport), "tail_quad_utility": ("toy:quad", tail_quad_utility), "tail_kart_race": ("toy:kart", tail_kart_race), "tail_kart_bar": ("toy:kart", tail_kart_bar),
    "tail_buggy_cage": ("toy:buggy", tail_buggy_cage), "tail_buggy_beach": ("toy:buggy", tail_buggy_beach), "tail_sled_flap": ("toy:sled", tail_sled_flap), "tail_sled_short": ("toy:sled", tail_sled_short),
    "canopy_sheet": ("toy:buggy", canopy_sheet), "canopy_surrey": ("toy:buggy", canopy_surrey),
    "screen_low": screen(0.42, SMOKE), "screen_tall": screen(0.96, CLEAR, frame=M.chrome), "screen_wrap": screen(0.8, CLEAR, 1.6),
    "carrier_racks": ("toy:tall", carrier_racks), "carrier_box": ("toy:tall", carrier_box), "carrier_cooler": ("toy:tall", carrier_cooler), "carrier_cans": ("toy:tall", carrier_cans),
    "whip_flag": ("toy", whip_flag), "whip_led": ("toy", whip_led), "wing_buggy": ("toy:buggy", wing_buggy),
    "lamp_toy_round": ("one", lamp_toy_round), "lamp_toy_slit": ("one", lamp_toy_slit), "lamp_toy_bug": ("one", lamp_toy_bug), "lamp_bar": ("one", lamp_bar),
}
