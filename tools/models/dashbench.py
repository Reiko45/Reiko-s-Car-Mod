"""The Dashboard Bench, where people cut out and wire up dashboards of their own: one on a stand, half finished, with spools of wire hung up behind
it and a jigsaw at the front; and a lit one, for while somebody's at it."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import Block, T
from glassbench import DARK_OAK, IRON, OAK, RUBBER, STEEL, TOP, pegs, table

# how high what's being made stands
UP = TOP + 2.2
PLUM = M.coat((104, 58, 46), 0.6)
VINYL = M.flat((40, 42, 48), 0.10)
WALNUT = M.wood((122, 76, 46))
WIRES = ((206, 44, 38), (240, 200, 50), (50, 104, 216), (60, 170, 84), (236, 236, 232))


def dial(on, needle, numbers=11):
    """A dial's face: dark, with marks round it and a needle; lit up, the marks glow."""
    def f(F, rgba):
        a, b = F.a - F.a.max() / 2, F.b - F.b.max() / 2
        r, t = np.hypot(a, b) / max(1e-6, F.a.max() / 2), np.degrees(np.arctan2(-b, a))
        rgba[..., :3] = (20, 22, 27)
        mark = (190, 226, 255) if on else (216, 218, 222)
        along = np.mod(225 - t, 360) / 270 * (numbers - 1)
        rgba[(r > 0.66) & (r < 0.86) & (along < numbers - 0.8) & (np.abs(along - np.round(along)) < 0.16), :3] = mark
        way = math.radians(225 - 270 * needle)
        x, y = math.cos(way), -math.sin(way)
        rgba[(np.abs(a * y - b * x) < 0.17) & (a * x + b * y > 0) & (r < 0.76), :3] = (255, 74, 44)
        rgba[r < 0.17, :3] = (120, 124, 132)
        rgba[..., 3] = 255
    return f


def spool(m, x, y, z, c, name):
    """A reel of wire on a peg."""
    P.tube(m, T, (x, y, z), (x, y, z + 1.5), 0.85, M.flat(c, 0.12), 14, name)
    for q in (0.0, 1.3):
        P.tube(m, T, (x, y, z + q - 0.1), (x, y, z + q + 0.1), 1.2, M.flat((196, 168, 124), 0.05), 14, name + "_side")
    P.tube(m, T, (x, y, z - 0.3), (x, y, z - 0.1), 0.26, STEEL, 8, "peg")


def dash(id, title, on):
    m = Block(id, title)
    table(m, PLUM, OAK, RUBBER)
    lights = "lights" if on else T
    # the board along the back, with the wire on it, and tools
    m.box(T, -7.8, TOP, 6.6, 7.8, 25.8, 7.4, {"*": DARK_OAK, "north": pegs()}, name="pegboard")
    m.box(T, -8.0, 25.8, 6.2, 8.0, 26.6, 7.8, DARK_OAK, name="rail")
    for i, c in enumerate(WIRES):
        spool(m, -6.0 + i * 3.0, 24.0, 5.0, c, "spool%d" % i)
    # what's being made: up on two feet, leaning back a bit, its face to whoever's at it
    for x in (-5.4, 5.4):
        m.box(T, x - 0.5, TOP + 0.14, 1.8, x + 0.5, UP + 0.1, 3.4, IRON, name="foot")
    m.box(T, -7.4, UP, 1.4, 7.4, UP + 4.8, 3.6, VINYL, name="dash")
    m.box(T, -7.6, UP + 4.7, 0.5, 7.6, UP + 5.4, 4.0, VINYL, name="brow")
    m.box(T, -7.0, UP + 0.5, 1.24, 7.0, UP + 4.4, 1.4, WALNUT, name="veneer")

    for x, r, needle, name in ((-4.7, 1.5, 0.62 if on else 0.0, "speed"), (-1.5, 1.5, 0.48 if on else 0.0, "revs"), (1.2, 0.85, 0.7 if on else 0.0, "fuel")):
        y, z = UP + 2.5, 0.95
        P.tube(m, T, (x, y, z), (x, y, z + 0.9), r + 0.16, M.chrome, 20, name + "_ring")
        P.roundel(m, lights, (x, y, z - 0.05), 2, -1, r, dial(on, needle), name + "_face")
    # a hole where there's something still to go in, its wires hanging out; and switches
    m.box(T, 2.7, UP + 2.2, 1.14, 6.4, UP + 3.9, 1.3, M.flat((10, 11, 13)), name="hole")
    for i, c in enumerate(WIRES[:4]):
        x = 3.2 + i * 0.85
        m.rod(T, (x, UP + 2.8, 1.1), (x + 0.2 * (i - 1.5), UP + 0.3 - 0.3 * (i % 2), -0.3), 0.13, M.flat(c, 0.05), "loose")
        m.box(T, x + 0.2 * (i - 1.5) - 0.24, UP - 0.1 - 0.3 * (i % 2), -0.6, x + 0.2 * (i - 1.5) + 0.24, UP + 0.4 - 0.3 * (i % 2), -0.1, M.flat((230, 230, 224)), name="plug")
    for i in range(3):
        y, z = UP + 1.25, 1.05
        P.tube(m, T, (3.1 + i * 1.3, y, z - 0.2), (3.1 + i * 1.3, y, z + 0.3), 0.32, STEEL, 8, "switch")
        P.roundel(m, lights, (3.1 + i * 1.3, y, z - 0.24), 2, -1, 0.24, M.flat(((90, 240, 110), (255, 190, 60), (255, 80, 60))[i] if on else (70, 72, 78), 0.0, edged=False), "switch_light")
    # the jigsaw, on a piece it's halfway through
    m.box(T, -6.8, TOP + 0.14, -7.0, 1.4, TOP + 0.55, -2.4, M.wood((206, 172, 120)), name="blank")
    m.box(T, -6.8, TOP + 0.56, -4.9, -2.9, TOP + 0.58, -4.72, M.flat((40, 40, 44)), name="cut", only=["up"])
    m.box(T, -2.9, TOP + 0.56, -4.9, 1.4, TOP + 0.58, -4.72, M.flat((250, 250, 250)), name="line", only=["up"])
    m.box(T, -3.4, TOP + 0.56, -5.9, 0.0, TOP + 0.8, -3.7, STEEL, name="sole")
    m.box(T, -2.7, TOP + 0.8, -5.6, 0.4, TOP + 2.0, -4.0, M.flat((44, 104, 186), 0.05), name="saw")
    m.box(T, -3.1, TOP + 0.8, -5.2, -2.7, TOP + 1.7, -4.4, IRON, name="saw_nose")
    m.box(T, -1.9, TOP + 2.6, -5.1, 1.0, TOP + 3.1, -4.5, M.flat((30, 32, 38), 0.08), name="saw_grip")
    for x in (-1.9, 0.3):
        m.box(T, x, TOP + 2.0, -5.1, x + 0.6, TOP + 2.6, -4.5, M.flat((44, 104, 186), 0.05), name="saw_post")
    P.roundel(m, lights, (-3.12, TOP + 1.3, -4.8), 0, -1, 0.26, M.flat((255, 240, 190) if on else (120, 122, 130), 0.0, edged=False), "saw_lamp")
    # a soldering iron on its stand, and what's come off the saw
    m.box(T, 3.6, TOP + 0.14, -6.6, 6.4, TOP + 0.5, -4.6, IRON, name="stand")
    P.tube(m, T, (4.2, TOP + 1.2, -7.4), (4.2, TOP + 1.2, -4.9), 0.42, M.flat((214, 120, 40), 0.05), 10, "iron_grip")
    P.tube(m, T, (4.2, TOP + 1.2, -4.9), (4.2, TOP + 1.2, -3.4), 0.18, STEEL, 8, "iron_rod")
    P.tube(m, lights, (4.2, TOP + 1.2, -3.4), (4.2, TOP + 1.2, -2.9), 0.13, M.flat((255, 130, 50) if on else (110, 112, 118), 0.0, edged=False), 6, "iron_tip")
    P.tube(m, T, (5.6, TOP + 0.5, -5.6), (5.6, TOP + 1.3, -5.6), 0.62, M.brushed((190, 192, 198)), 12, "solder")
    for i, (x, z) in enumerate(((-4.4, -3.3), (-5.2, -4.0), (-3.6, -2.9), (1.9, -4.4), (2.2, -3.1))):
        m.box(T, x, TOP + (0.56 if x < 1.4 else 0.14), z, x + 0.4, TOP + (0.66 if x < 1.4 else 0.24), z + 0.2, M.flat((226, 196, 146)), rot=(0, 41 * i, 0), pivot=(x, TOP, z), name="chip")
    return m


def dash_bench():
    return dash("dash_bench", "Dashboard Bench", False)


def dash_bench_lit():
    return dash("dash_bench_lit", "Dashboard Bench, Lit", True)


MODELS = {f.__name__: f for f in (dash_bench, dash_bench_lit)}
