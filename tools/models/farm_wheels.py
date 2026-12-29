"""Wheels for tractors, combines and what they pull (one corner's, on the left, about its axle, as custom_wheels.py's are), and two engines."""
import math

import numpy as np

import custom_mech as C
import mats as M
import parts as P
from farm_bodies import BLACK, CAST, IRON, RED, SATIN, YELLOW, bolt, pipe
from kit import S, grain, noise, smooth

ZERO = np.zeros(3)
WHITE = (236, 236, 238)
LUG = M.flat((34, 34, 36), 0.08)


def flats(r):
    return 14 if r < 4.5 else 16 if r < 6.5 else 20 if r < 10 else 28


def wall(w, letters=None):
    """A farm tire's side: tall, a little dusty at the bottom of its lettering, with ribs round the bead."""
    def f(F, rgba):
        rr, th = P.polar(F, ZERO)
        t = (rr - w.rim) / (w.r - w.rim)
        k = 31 + 8 * smooth(0.8, 0.35, t) - 6 * smooth(0.3, 0.0, t)
        k[np.abs(t - 0.88) < 0.05] -= 9
        k[np.abs(t - 0.12) < 0.04] += 9
        rgba[..., :3] = (k * (1 + 0.07 * (grain(F.P, 3) - 0.5)))[..., None] * np.array([1.02, 1.0, 0.98])
        if letters is not None:
            on = (np.abs(t - 0.55) < 0.12) & (np.modf(np.abs(th) / math.pi * 1.5 + 0.2)[0] < 0.42) & (np.floor(th * w.r * S * 0.6).astype(int) % 3 != 0)
            rgba[on, :3] = letters
    return f


def carcass(m, w, h, tread, letters=None, deep=1.1):
    r = w.r
    m.ring("trim", ZERO, r - deep, r, h - 0.3, flats(r), {"*": M.rubber, "up": tread or M.rubber}, 0, "tire_tread", "tread")
    side = wall(w, letters)
    P.disc(m, "trim", ZERO, -h, r - 0.14, side, w.rim - 0.1, "wall", "tire_wall")
    P.roundel(m, "trim", (h, 0, 0), 0, 1, r - 0.14, side, "tire_wall")


def bars(m, w, h, n, tall, thick, lean=34.0, over=1.0):
    """A tractor tire's bars: each from the middle out to the shoulder, leaning back, left and right by turns."""
    r = w.r
    for i in range(n):
        for s in (-1, 1):
            with m.placed((-360.0 * (i + (0.5 if s > 0 else 0.0)) / n, 0, 0)):
                m.box("trim", s * h * 0.48 - h * 0.60, r - 0.5, -thick, s * h * 0.48 + h * 0.60, r + tall, thick, LUG, rot=(0, s * lean, 0), pivot=(s * h * 0.48, r, 0), name="tire_bar", share="bar%d" % s)
                z = h * 0.58 * math.tan(math.radians(lean))
                m.box("trim", s * h - 0.12, r - 1.3 * over, z - thick * 0.9, s * h + 0.16, r + tall * 0.6, z + thick * 0.9, LUG, name="tire_shoulder", share="shoulder%d" % s)


def count(r, k=1.0):
    return max(9, round((2 * math.pi * r / 4.0 + 2) * k))


def tire_lug(m, w):
    """Chevrons as deep as your hand. What everybody means by a tractor tire."""
    h = w.w / 2
    carcass(m, w, h, None, (150, 148, 140))
    bars(m, w, h, count(w.r), 0.055 * w.r + 0.25, 0.05 * w.r + 0.16)


def tire_rib(m, w):
    """Smooth, but for three ribs round it, so the front end goes where it's pointed."""
    h = w.w * 0.92 / 2
    carcass(m, w, h, None, (150, 148, 140))
    for x, k in ((0, 1.0), (-h * 0.62, 0.7), (h * 0.62, 0.7)):
        m.ring("trim", (x, 0, 0), w.r - 0.2, w.r + (0.04 * w.r + 0.2) * k, 0.09 * w.w, flats(w.r), LUG, 0, "tire_rib", "rib%s" % k)


def tire_turf(m, w):
    """Low, close blocks that leave a lawn the way they found it."""
    def tread(F, rgba):
        x, y = (F.a - F.w / 2, F.b) if F.w < F.h * 0.9 else (F.b - F.h / 2, F.a)
        i, j = np.floor(y * 1.3).astype(int), np.floor((x + (np.floor(y * 1.3).astype(int) % 2) * 0.5) * 1.1).astype(int)
        fy, fx = np.mod(y * 1.3, 1.0), np.mod((x + (i % 2) * 0.5) * 1.1, 1.0)
        rgba[..., :3] = np.where((fy < 0.24) | (fx < 0.22), 17, 38 + (i + j) % 2 * 3)[..., None] * (1 + 0.05 * (grain(F.P, 9) - 0.5))[..., None]
    carcass(m, w, w.w * 1.08 / 2, tread)


def tire_deep(m, w):
    """For rice: bars so tall it paddles."""
    h = w.w * 0.94 / 2
    carcass(m, w, h, None, deep=1.4)
    bars(m, w, h, count(w.r, 0.72), 0.12 * w.r + 0.3, 0.045 * w.r + 0.14, 30.0, 1.5)


def tire_wide(m, w):
    """Half as wide again and soft as a cushion: it floats over what the others sink into."""
    h = w.w * 1.34 / 2
    carcass(m, w, h, None, (150, 148, 140))
    bars(m, w, h, count(w.r, 0.9), 0.045 * w.r + 0.2, 0.055 * w.r + 0.16, 40.0)


def tire_steel(m, w):
    """Iron, with cleats bolted across it. It was here before rubber."""
    h, r = w.w * 0.96 / 2, w.r
    rust = M.flat((116, 88, 68), 0.18)
    m.ring("trim", ZERO, r - 0.5, r, h, flats(r), rust, 0, "steel_tread", "tread")
    m.ring("trim", ZERO, w.rim - 0.2, w.rim + 0.3, h * 0.7, flats(r), rust, 0, "steel_band", "band")
    n = 10 if r < 9 else 14
    for i in range(n):
        with m.placed((360.0 * i / n, 0, 0)):
            for s in (-1, 1):
                m.rod("trim", (s * h * 0.6, w.rim, 0), (s * h * 0.6, r - 0.3, 0), (0.22, 0.4), rust, "steel_spoke", share="ss")
    n = count(r, 1.1)
    for i in range(n):
        s = 1 if i % 2 else -1
        with m.placed((-360.0 * i / n, 0, 0)):
            m.box("trim", s * h * 0.45 - h * 0.6, r - 0.05, -0.3, s * h * 0.45 + h * 0.6, r + 0.07 * r + 0.3, 0.3, IRON, rot=(0, s * 24, 0), pivot=(s * h * 0.45, r, 0), name="cleat", share="cleat%d" % s)


# ---------------------------------------------------------------- rims

def barrel(m, w, bone="body", mat=None):
    n = 12 if w.rim < 4.5 else 18
    m.ring(bone, ZERO, w.rim - 0.4, w.rim + 0.06, w.w / 2 - 0.15, n, mat or M.brushed(WHITE, 0.05, edged=False), 0, "rim", "barrel")
    for s in (-1, 1):
        m.ring(bone, (s * (w.w / 2 - 0.2), 0, 0), w.rim - 0.3, w.rim + 0.32, 0.18, n, mat or M.brushed(WHITE, 0.05, edged=False), 0, "rim_lip", "lip")


def nuts(m, x, R, n, e, mat=SATIN):
    for i in range(n):
        t = 2 * math.pi * (i + 0.5) / n
        a, b = R * math.cos(t), R * math.sin(t)
        m.box("trim", x - 0.3, a - e, b - e, x + 0.05, a + e, b + e, mat, name="lug_nut", share="nut")


def hub(m, w, x, mat=CAST, r=0.24, out=0.9):
    q = w.rim / 6
    P.tube(m, "trim", (x - out * q, 0, 0), (x + 0.2, 0, 0), w.rim * r, mat, 10, "hub", "hub")
    P.tube(m, "trim", (x - (out + 0.35) * q, 0, 0), (x - out * q, 0, 0), w.rim * r * 0.55, SATIN, 8, "hub_cap", "hubcap")


def rim_spoke(m, w):
    """Flat iron spokes, in two rows, from a hub like a bucket."""
    barrel(m, w)
    n = 8 if w.rim < 4.5 else 12
    for i in range(n):
        for s in (-1, 1):
            t = 2 * math.pi * (i + (0.25 if s > 0 else -0.25)) / n
            a, b = (s * w.w * 0.14, w.rim * 0.2 * math.cos(t), w.rim * 0.2 * math.sin(t)), (s * w.w * 0.32, (w.rim - 0.2) * math.cos(t), (w.rim - 0.2) * math.sin(t))
            m.rod("body", a, b, (0.05 * w.rim, 0.028 * w.rim), M.brushed(WHITE, 0.05), "spoke", share="spoke")
    P.tube(m, "body", (-w.w * 0.36, 0, 0), (w.w * 0.3, 0, 0), w.rim * 0.23, M.brushed(WHITE, 0.05), 12, "hub", "hub")
    P.tube(m, "trim", (-w.w * 0.36 - 0.5, 0, 0), (-w.w * 0.36, 0, 0), w.rim * 0.13, M.brushed((206, 170, 70)), 8, "hub_cap", "cap")


def rim_disc(m, w):
    """Pressed steel, dished, with four lugs and room for a jack between them."""
    barrel(m, w)
    R, x = w.rim, -w.w * 0.12

    def dish(F, rgba):
        rr, th = P.polar(F, ZERO)
        M.brushed(WHITE, 0.05, edged=False)(F, rgba)
        a = np.mod(th + math.pi / 4, math.pi / 2) - math.pi / 4
        slot = np.hypot((rr * np.cos(a) - R * 0.78) / 0.10, rr * np.sin(a) / 0.30) < R
        k = 1 + 0.10 * np.cos(rr / R * 6.0)
        rgba[..., :3] *= k[..., None]
        rgba[slot, 3] = 0
        rgba[np.abs(rr - R * 0.52) < 0.16, :3] *= 0.76
    P.disc(m, "body", ZERO, x, R, dish, 0, "face", "rim_face")
    P.roundel(m, "body", (x + 0.3, 0, 0), 0, 1, R, dish, "rim_face")
    hub(m, w, x, r=0.26)
    nuts(m, x, R * 0.42, 6 if R < 4.5 else 8, 0.055 * R)


def rim_cast(m, w):
    """Cast iron, thick as a manhole cover: it does the work of a rack of weights."""
    barrel(m, w)
    R, x = w.rim, -w.w * 0.30
    n = 6

    def cast(F, rgba):
        rr, th = P.polar(F, ZERO)
        M.brushed(WHITE, 0.07, edged=False)(F, rgba)
        seg = 2 * math.pi / n
        a = np.abs(np.mod(th + seg / 2, seg) - seg / 2) * rr
        web = a < R * 0.17
        rgba[(rr > R * 0.40) & (rr < R * 0.84) & ~web, 3] = 0
        rgba[(np.abs(rr - R * 0.62) < 0.18), :3] *= 0.8
    P.disc(m, "body", ZERO, x, R, cast, 0, "face", "rim_face")
    for i in range(n):
        with m.placed((360.0 * i / n, 0, 0)):
            m.box("body", x, R * 0.3, -R * 0.14, x + w.w * 0.36, R * 0.94, R * 0.14, M.brushed(WHITE, 0.07), name="cast_spoke", share="cast")
    P.tube(m, "body", (x - 0.4, 0, 0), (x + w.w * 0.36, 0, 0), R * 0.42, M.brushed(WHITE, 0.07), 14, "cast_hub", "chub")
    hub(m, w, x - 0.4, r=0.2)
    nuts(m, x - 0.4, R * 0.32, n, 0.05 * R)


def rim_dual(m, w):
    """Two on each side, clamped together with long bolts. (The game puts a second tire on it: farm_dims.DUAL further out.)"""
    import farm_dims as D
    rim_disc(m, w)
    out = w.w + D.DUAL
    with m.placed((0, 0, 0), (0, 0, 0), (-out, 0, 0)):
        rim_disc(m, w)
    P.tube(m, "trim", (-out + w.w * 0.4, 0, 0), (-w.w * 0.4, 0, 0), w.rim * 0.7, CAST, 14, "dual_band", "dband")
    for i in range(6):
        t = 2 * math.pi * i / 6
        m.rod("trim", (-out + 0.4, w.rim * 0.8 * math.cos(t), w.rim * 0.8 * math.sin(t)), (-0.4, w.rim * 0.8 * math.cos(t), w.rim * 0.8 * math.sin(t)), 0.05 * w.rim, SATIN, "dual_bolt", share="dbolt")


# ---------------------------------------------------------------- engines, about the middle of the crank with their feet at y 0

def engine_twin(m):
    """A garden tractor's: two finned cylinders in a V, and a fan on top that blows on everything."""
    alu, black = M.flat((168, 171, 178), 0.07), M.flat((40, 41, 45), 0.06)
    m.box("trim", -2.6, 0.0, -2.2, 2.6, 2.4, 2.2, alu, name="crankcase")
    m.box("trim", -2.0, 0.8, 2.2, 2.0, 4.4, 2.6, alu, name="bell_housing")
    for q in (-1, 1):
        with m.placed((0, 0, -q * 50), (0, 2.0, 0)):
            m.box("trim", -1.2, 3.0, -1.3, 1.2, 5.2, 1.3, {"*": C.fins((176, 179, 186))}, name="cylinder")
            m.box("trim", -1.4, 5.2, -1.5, 1.4, 6.1, 1.5, black, name="rocker_cover")
        m.rod("trim", (q * 3.6, 4.6, -1.2), (q * 1.8, 5.2, -1.6), 0.12, RED, "plug_wire")
    P.tube(m, "trim", (0, 3.0, 0), (0, 4.6, 0), 2.7, black, 14, "blower_housing")
    P.tube(m, "trim", (0, 4.6, 0), (0, 5.0, 0), 2.1, M.on(black, M.slats((86, 88, 94), (20, 20, 22), 0.75, 0.35)), 14, "fan_screen")
    P.tube(m, "trim", (0, 5.0, 0), (0, 5.3, 0), 0.7, RED, 8, "fan_cap")
    P.tube(m, "trim", (-2.6, 1.2, 0.8), (-3.8, 1.2, 0.8), 0.7, M.flat((238, 196, 40), 0.04), 8, "oil_filter")
    C.pulleys(m, -2.2, 1.4, 1.4, 3.2)
    m.rod("trim", (2.4, 1.2, 1.4), (3.2, 4.4, 1.6), 0.13, M.steel, "dipstick")


def engine_popper(m):
    """Two great slow cylinders lying down, and a flywheel out in the open that says so."""
    green, dark = M.flat((66, 96, 64), 0.10), M.flat((48, 72, 48), 0.10)
    m.box("trim", -2.6, 0.0, -1.2, 2.6, 5.2, 3.6, green, name="crankcase")
    m.box("trim", -2.4, 0.8, 3.6, 2.4, 5.2, 4.2, green, name="bell_housing")
    m.box("trim", -2.3, 1.0, -4.0, 2.3, 5.0, -1.2, dark, name="cylinder_block")
    m.box("trim", -2.6, 0.8, -4.8, 2.6, 5.2, -4.0, green, name="cylinder_head")
    m.box("trim", -2.2, 1.2, -5.4, 2.2, 4.8, -4.8, M.on(green, M.letters("TWIN", (232, 226, 200))), name="valve_cover")
    for q in (-1, 1):
        for y in (1.2, 4.8):
            bolt(m, q * 2.3, y, -5.0, 2, 0.28)
    P.tube(m, "trim", (-2.6, 2.8, 1.4), (-3.4, 2.8, 1.4), 3.0, CAST, 16, "flywheel")
    m.ring("trim", (-3.0, 2.8, 1.4), 2.4, 3.1, 0.5, 16, M.flat((60, 90, 58), 0.1), 0, "flywheel_rim", "frim")
    P.tube(m, "trim", (2.6, 2.8, 1.4), (3.3, 2.8, 1.4), 2.0, M.brushed((150, 153, 160)), 14, "belt_pulley")
    m.box("trim", -0.8, 5.2, -0.4, 0.8, 6.0, 2.8, green, name="inspection_cover")
    P.tube(m, "trim", (1.6, 5.2, 2.6), (1.6, 6.4, 2.6), 0.5, YELLOW, 8, "oil_filler")
    pipe(m, "trim", [(-2.4, 1.6, -4.4), (-2.9, 0.6, -2.0), (-2.6, 0.6, 1.0)], 0.22, SATIN, "oil_line")


ENGINES = {"farm_engine_twin": (5.3, 3.4, 2.4, 1.6), "farm_engine_popper": (6.0, 3.4, 4.0, 3.2)}
