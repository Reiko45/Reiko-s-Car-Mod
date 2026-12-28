"""Where cars are sprayed: the paint booth's console, and the grating its car stands on. (Its walls and lights are plain cubes:
their textures come from tools/paint/assets.py.)"""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import DARK, STEEL, Block, T, cab, face, glow_text, hose, screws
from kit import grain

WHITE = M.coat((226, 229, 232), 0.7)
TEAL = M.coat((18, 128, 134), 0.8)
# What's on the shelves, and it's what's been splashed about: a can's lid, or a drip.
COLORS = [(206, 36, 32), (240, 130, 24), (246, 206, 40), (70, 176, 60), (24, 150, 160), (36, 84, 196), (122, 52, 184), (226, 92, 158), (238, 238, 234), (38, 40, 44)]


def can(m, x, y, z, c, r=1.0, h=2.1, lid=True):
    """A tin of paint with its color round it: open, there's paint in it."""
    P.tube(m, T, (x, y, z), (x, y + h, z), r, band(c, y, h), 12, "can")
    m.ring(T, (x, y + h, z), r * 0.86, r * 1.05, 0.12, 12, M.chrome, 1, "can_rim", "can_rim", only=["up", "north"])
    P.roundel(m, T, (x, y + h + (0.05 if lid else -0.1), z), 1, 1, r * 0.88, M.flat((186, 190, 196) if lid else c, 0.03, edged=False), "can_lid")
    if lid:
        P.roundel(m, T, (x, y + h + 0.08, z), 1, 1, r * 0.5, M.flat(c, 0.03, edged=False), "can_dab")


def band(c, y, h):
    """Bright tin with a wide label of the color that's in it, and a drip or two."""
    def f(F, rgba):
        M.brushed((190, 194, 200), along="b", edged=False)(F, rgba)
        t = (F.y - y) / h
        rgba[(t > 0.2) & (t < 0.8), :3] = c
        rgba[(t > 0.44) & (t < 0.52), :3] = (240, 240, 236)
        rgba[(np.mod(F.x * 1.7 + F.z * 2.3, 2.1) < 0.3) & (t > 0.72), :3] = c
    return f


def splashed(base, seed, n=26):
    """`base` with paint splashed on it."""
    rng = np.random.default_rng(seed)
    spots = [(rng.random(), rng.random() ** 0.7, rng.uniform(0.08, 0.42), COLORS[rng.integers(0, 8)], rng.random() < 0.3) for _ in range(n)]

    def f(F, rgba):
        base(F, rgba)
        for u, v, r, c, runs in spots:
            da, db = F.a - u * F.w, F.b - v * F.h
            spot = np.hypot(da, db) < r
            if runs:
                spot |= (np.abs(da) < r * 0.4) & (db > 0) & (db < r * 5)
            rgba[spot, :3] = c
    return f


def swatches(F, rgba):
    """The mixing screen: a color wheel's worth of tiles, and the one that's picked, big."""
    rgba[..., :3] = (22, 25, 30)
    u, v = F.a / F.w, F.b / F.h
    column, row = np.floor(u * 8 - 0.3).astype(int), np.floor(v * 5 - 0.4).astype(int)
    inside = (np.mod(u * 8 - 0.3, 1) < 0.8) & (np.mod(v * 5 - 0.4, 1) < 0.78) & (row >= 0) & (row < 4) & (column >= 0) & (column < 5)
    hue = (column + 0.3) / 5.0
    k = np.stack([np.clip(np.abs(np.mod(hue + o, 1) * 6 - 3) - 1, 0, 1) for o in (0, 2 / 3, 1 / 3)], -1)
    tone = (0.45 + 0.18 * row)[..., None]
    c = (k * tone + np.clip(tone - 0.8, 0, 1) * 0.6) * 255
    rgba[inside, :3] = np.clip(c, 0, 255)[inside]
    big = (u > 0.7) & (u < 0.96) & (v > 0.12) & (v < 0.6)
    rgba[big, :3] = (np.stack([40 + 150 * (v - 0.12) / 0.48, 190 - 120 * (v - 0.12) / 0.48, 200 + 0 * v], -1))[big]
    line = (u > 0.7) & (u < 0.96) & (np.mod(v * 14, 1) < 0.45) & (v > 0.68) & (v < 0.9)
    rgba[line, :3] = (150, 160, 172)


def gun(m, x, y, z, c):
    """A spray gun hung by its hook, pointing left (at -x)."""
    A = M.flat((198, 202, 208), 0.04)
    m.box(T, x - 1.5, y, z - 0.35, x + 0.9, y + 0.75, z + 0.35, A, name="gun_body")
    P.tube(m, T, (x - 2.3, y + 0.38, z), (x - 1.5, y + 0.38, z), 0.42, M.flat((214, 170, 70), 0.05), 8, "gun_cap")
    m.rod(T, (x + 0.55, y + 0.1, z), (x + 1.05, y - 2.0, z), 0.34, A, "gun_grip")
    m.rod(T, (x - 0.35, y - 0.05, z), (x - 0.1, y - 1.2, z), 0.12, M.chrome, "gun_trigger")
    P.tube(m, T, (x - 0.6, y + 0.75, z), (x - 0.6, y + 2.3, z), 0.72, M.flat(c, 0.04), 10, "gun_cup")
    P.tube(m, T, (x - 0.6, y + 2.3, z), (x - 0.6, y + 2.55, z), 0.78, M.black, 10, "gun_cup_lid")


def paint_booth():
    """The console: a cabinet with a screen to mix on, shelves of paint over it, and the guns hanging down its side."""
    m = Block("paint_booth", "Paint Booth")
    cab(m, -6.6, 6.6, 0.0, 1.4, -4.8, 6.2, 0.8, DARK, top=False, name="kick")
    cab(m, -7.0, 7.0, 1.4, 13.4, -5.2, 6.6, 0.9, {"*": WHITE, "n": splashed(WHITE, 5, 14)}, top=False, name="cabinet")
    cab(m, -7.06, 7.06, 11.6, 12.4, -5.26, 6.66, 0.92, TEAL, top=False, name="stripe")
    # two doors, one of them open on the drums under the mixer, both of them well splashed
    m.box(T, -6.2, 2.2, -5.5, -0.2, 11.2, -5.15, splashed(WHITE, 8, 18), name="door")
    m.box(T, -1.2, 5.6, -5.85, -0.8, 7.8, -5.45, M.chrome, name="door_handle")
    m.box(T, 0.4, 2.2, -5.35, 6.3, 11.2, -5.15, M.void, name="cupboard")
    for i, x in enumerate((1.9, 4.8)):
        can(m, x, 2.2, -5.0, COLORS[(1, 5)[i]], 1.35, 3.6)
        can(m, x, 6.9, -5.0, COLORS[(6, 3)[i]], 1.2, 2.9)
    m.box(T, 0.4, 6.5, -5.7, 6.3, 6.85, -5.2, STEEL, name="cupboard_shelf")
    # the worktop: the scale with a can being mixed on it, a stir stick, a rag, and the drips
    m.box(T, -7.4, 13.4, -7.0, 7.4, 14.2, 6.8, {"*": STEEL, "up": splashed(M.brushed((150, 154, 160)), 21, 40)}, name="top", split=16)
    m.box(T, -6.2, 14.2, -6.0, -2.4, 14.8, -2.2, M.flat((58, 62, 69), 0.05), name="scale")
    face(m, -5.6, -3.0, 14.3, 14.7, -6.04, glow_text("1.20", 0.12, (90, 255, 140), (10, 20, 14)), "lights", "scale_display", ao=0)
    can(m, -4.3, 14.8, -4.1, COLORS[4], 1.35, 2.3, lid=False)
    m.rod(T, (-4.6, 16.4, -4.3), (-3.4, 18.9, -3.6), 0.17, M.wood((196, 160, 110)), "stick")
    m.box(T, -4.5, 17.0, -4.3, -4.0, 17.5, -4.0, M.flat(COLORS[4], 0.02, edged=False), name="stick_paint")
    can(m, -0.6, 14.2, -5.2, COLORS[0], 0.85, 1.6)
    # the screen it's mixed on, tipped back on an arm
    with m.placed((16, 0, 0), (3.6, 15.4, -3.8)):
        m.box(T, 0.6, 14.9, -4.2, 6.8, 19.3, -3.7, M.black, name="screen_body")
        face(m, 0.95, 6.45, 15.25, 18.95, -4.24, swatches, "lights", "screen", ao=0)
    m.rod(T, (3.7, 14.2, -2.2), (3.7, 16.4, -3.1), 0.35, STEEL, "screen_arm")
    # shelves of paint up the back, under a sign
    m.box(T, -7.0, 14.2, 3.4, 7.0, 30.0, 4.0, M.flat((70, 76, 84), 0.05), name="back", split=16)
    for s in (-1, 1):
        m.box(T, s * 7.0 - 0.35, 14.2, -0.4, s * 7.0 + 0.35, 30.0, 4.4, WHITE, name="side")
    for k, y in enumerate((18.8, 23.2)):
        m.box(T, -6.7, y, -0.2, 6.7, y + 0.4, 3.5, STEEL, name="shelf", split=16)
        m.box(T, -6.7, y + 0.4, -0.35, 6.7, y + 0.9, -0.1, STEEL, name="shelf_lip", split=16)
        for i in range(5):
            can(m, -5.2 + i * 2.6, y + 0.4, 1.4, COLORS[(i * 3 + k * 5 + i // 3) % 10], 1.12, 2.5 if (i + k) % 3 else 2.0)
    for i, x in enumerate((-5.0, -2.2, 0.9)):
        can(m, x, 14.2, 1.6, COLORS[(7, 2, 9)[i]], 1.2, 2.8)
    m.box(T, -7.35, 27.2, -1.6, 7.35, 31.2, 4.4, TEAL, name="crown", split=16)
    m.box(T, -6.6, 27.7, -1.75, 6.6, 30.7, -1.55, M.black, name="sign_back")
    face(m, -6.25, 6.25, 27.95, 30.45, -1.78, glow_text("PAINT", 0.32, (255, 255, 255), (14, 96, 104)), "lights", "sign", ao=0)
    # a gun on each side, with its air line
    for s, c in ((-1, COLORS[0]), (1, COLORS[5])):
        with m.placed((0, 90 * s, 0), (s * 7.9, 21.0, 1.4)):
            gun(m, s * 7.9, 21.0, 1.4, c)
        m.box(T, min(s * 7.3, s * 7.95), 21.7, 0.6, max(s * 7.3, s * 7.95), 22.0, 2.2, M.chrome, name="hook")
        hose(m, [(s * 7.9, 19.0, 1.4 + s * 1.05), (s * 7.75, 16.0, 3.4), (s * 7.6, 15.0, 5.6), (s * 7.3, 9.0, 6.9), (s * 7.0, 3.0, 6.9)], 0.24, M.flat((196, 44, 34), 0.05), "air_line")
    # the pump and its filter behind
    P.tube(m, T, (-4.0, 9.0, 6.6), (4.0, 9.0, 6.6), 1.1, M.flat((86, 90, 97), 0.06), 14, "pump")
    for i in range(6):
        m.box(T, -5.0, 3.0 + i * 0.8, 6.5, 5.0, 3.4 + i * 0.8, 6.75, DARK, name="vent")
    screws(m, [(-6.6, 1.9), (6.6, 1.9), (-6.6, 12.9), (6.6, 12.9)], -5.25)
    return m


def grating(F, rgba):
    """Bars along and across, and between them a look down their sides at the filter underneath. (It's all painted on: with real holes
    it'd shimmer from across the booth.)"""
    M.brushed((158, 163, 170), edged=False)(F, rgba)
    a, b = np.mod(F.a, 2.0), np.mod(F.b, 2.0)
    hole = (a > 0.5) & (b > 0.5)
    down = np.clip((np.minimum(a, b) - 0.5) / 0.9, 0, 1)
    pit = (34 + 62 * down) * (1 + 0.1 * (grain(F.P, 7) - 0.5))
    far = (a > 1.74) | (b > 1.74)  # the sides of the far bars catch the light
    pit = np.where(far, 104, pit)
    rgba[hole, :3] = (pit[..., None] * np.array([0.98, 1.0, 1.02]))[hole]
    rgba[((a <= 0.25) & ~hole) | ((b <= 0.25) & ~hole), :3] *= 1.1


def booth_floor():
    m = Block("booth_floor", "Booth Floor")
    m.panel(T, [(-8, 2.0, -8), (8, 2.0, -8), (8, 2.0, 8), (-8, 2.0, 8)], grating, out=(0, 1, 0), name="grating", grow=0.0, ao=0)
    side = M.brushed((112, 116, 123))
    for a, b, out in (((-8, -8), (8, -8), (0, 0, -1)), ((8, 8), (-8, 8), (0, 0, 1)), ((-8, 8), (-8, -8), (-1, 0, 0)), ((8, -8), (8, 8), (1, 0, 0))):
        m.panel(T, [(a[0], 0, a[1]), (b[0], 0, b[1]), (b[0], 2.0, b[1]), (a[0], 2.0, a[1])], side, out=out, name="edge", grow=0.0, share="edge", ao=0)
    return m


MODELS = {f.__name__: f for f in (paint_booth, booth_floor)}
