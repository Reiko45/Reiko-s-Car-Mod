"""The Header Bench, where people bend and weld exhaust pipes of their own: a bender with a pipe in it, a set of headers standing in a jig, a torch on its
hose, and lengths of pipe along the back; and a lit one, for while somebody's at it."""
import math

import mats as M
import parts as P
from blockkit import Block, T
from glassbench import DARK_OAK, IRON, OAK, RUBBER, STEEL, TOP, pegs, table

TEAL = M.coat((36, 112, 120), 0.6)
RED = M.coat((200, 46, 36), 0.6)
GRAPHITE = M.coat((62, 66, 76), 0.6)
BRICK = M.flat((176, 92, 66), 0.12)
RAW = M.brushed((168, 172, 180))
STRAW = M.brushed((196, 164, 108))
BLUED = M.brushed((112, 116, 170))
BRASS = M.brushed((200, 164, 82))


def bent(m, way, r, mats, name, n=8):
    """A pipe that goes by each of `way`, a ball at each corner so that there's no gap on the outside of it."""
    for i in range(1, len(way)):
        P.tube(m, T, way[i - 1], way[i], r, mats[min(i - 1, len(mats) - 1)], n, name, None)


def arc(c, r, a0, a1, y, n):
    """Points round `c`, flat at height `y`."""
    return [(c[0] + r * math.cos(math.radians(a0 + (a1 - a0) * i / n)), y, c[1] + r * math.sin(math.radians(a0 + (a1 - a0) * i / n))) for i in range(n + 1)]


def header(id, title, on):
    m = Block(id, title)
    table(m, TEAL, OAK, RUBBER)
    # pipe waiting to be bent, on hooks along the back
    m.box(T, -7.8, TOP, 6.6, 7.8, 23.4, 7.4, {"*": DARK_OAK, "north": pegs()}, name="pegboard")
    m.box(T, -8.0, 23.4, 6.2, 8.0, 24.2, 7.8, DARK_OAK, name="rail")
    for i, (y, r, coat) in enumerate(((22.2, 0.55, RAW), (20.7, 0.7, STRAW), (19.0, 0.8, RAW))):
        P.tube(m, T, (-7.2, y, 5.8), (2.6 + i * 0.7, y, 5.8), r, coat, 10, "pipe%d" % i, None, r0=r * 0.8)
        for x in (-5.6, 0.8):
            m.box(T, x - 0.2, y - r - 0.3, 5.0, x + 0.2, y - r, 6.6, IRON, name="hook", share="hook")
    # bends that were cut off, hung up for another day
    bent(m, [(4.6, 22.8, 6.0), (4.6, 21.0, 6.0), (5.1, 20.0, 6.0), (6.2, 19.5, 6.0)], 0.6, [RAW, STRAW, BLUED], "offcut")
    bent(m, [(6.9, 22.8, 6.0), (6.9, 21.8, 6.0), (6.5, 21.1, 6.0)], 0.5, [BLUED, STRAW], "offcut_small")
    # the bender: a post, the former it's bent round, the block that holds one end of it, and a lever with a roller
    P.tube(m, T, (-4.2, TOP + 0.14, -1.2), (-4.2, TOP + 0.7, -1.2), 2.6, GRAPHITE, 18, "bender_foot")
    P.tube(m, T, (-4.2, TOP + 0.7, -1.2), (-4.2, TOP + 2.2, -1.2), 0.9, IRON, 12, "bender_post")
    P.tube(m, T, (-4.2, TOP + 2.2, -1.2), (-4.2, TOP + 3.4, -1.2), 1.7, RED, 18, "former")
    P.tube(m, T, (-4.2, TOP + 3.4, -1.2), (-4.2, TOP + 3.8, -1.2), 0.6, M.chrome, 8, "former_nut")
    turn = 68 if on else 34
    y = TOP + 2.8
    c = (-4.2, -1.2)
    bent(m, [(-7.6, y, -1.2 - 2.2)] + [(p[0], y, p[2]) for p in arc(c, 2.2, -90, -90 + turn, y, 5)]
         + [(c[0] + 2.2 * math.cos(math.radians(-90 + turn)) - 3.4 * math.sin(math.radians(-90 + turn)), y, c[1] + 2.2 * math.sin(math.radians(-90 + turn)) + 3.4 * math.cos(math.radians(-90 + turn)))],
         0.5, [RAW], "work")
    m.box(T, -7.4, TOP + 2.1, -4.8, -5.6, TOP + 3.5, -3.95, IRON, name="clamp")
    a = math.radians(-90 + turn)
    m.rod(T, (c[0], TOP + 3.7, c[1]), (c[0] + 7.4 * math.cos(a), TOP + 4.1, c[1] + 7.4 * math.sin(a)), 0.3, RED, "lever")
    m.rod(T, (c[0] + 5.6 * math.cos(a), TOP + 4.0, c[1] + 5.6 * math.sin(a)), (c[0] + 7.7 * math.cos(a), TOP + 4.12, c[1] + 7.7 * math.sin(a)), 0.44, RUBBER, "lever_grip")
    # what's being made: four pipes off one flange, swept together into a collector, standing on firebrick
    m.box(T, 0.6, TOP + 0.14, -0.6, 7.2, TOP + 0.9, 3.6, BRICK, name="brick")
    m.box(T, 1.0, TOP + 5.9, 1.2, 7.0, TOP + 6.9, 1.6, STEEL, name="flange")
    for x in (1.2, 6.8):
        m.box(T, x - 0.2, TOP + 0.9, 1.6, x + 0.2, TOP + 6.9, 2.0, IRON, name="jig", share="jig")
    for i in range(4):
        x = 1.75 + i * 1.5
        out = -0.9 - (0.5 if i in (1, 2) else 0.0)
        end = (3.7 + (i % 2) * 0.62, -0.6 + (i // 2) * 0.62)
        bent(m, [(x, TOP + 6.4, 1.2), (x, TOP + 6.3, out + 0.5), (x + (end[0] - x) * 0.15, TOP + 5.7, out), (x + (end[0] - x) * 0.7, TOP + 4.1, (out + end[1]) / 2), (end[0], TOP + 3.0, end[1])],
             0.42, [BLUED, BLUED, STRAW, RAW], "primary%d" % i)
        for bolt in (-1, 1):
            P.tube(m, T, (x + 0.36 * bolt, TOP + 6.4 + 0.36 * bolt, 1.06), (x + 0.36 * bolt, TOP + 6.4 + 0.36 * bolt, 1.2), 0.13, BRASS, 6, "stud", "stud")
    P.tube(m, "lights" if on else T, (4.0, TOP + 2.85, -0.3), (4.0, TOP + 3.05, -0.3), 0.98, M.flat((255, 176, 70)) if on else STRAW, 14, "weld")
    P.tube(m, T, (4.0, TOP + 1.5, -0.3), (4.0, TOP + 2.9, -0.3), 0.6, RAW, 12, "collector", None, r0=0.9)
    P.tube(m, T, (4.0, TOP + 0.9, -0.3), (4.0, TOP + 1.5, -0.3), 0.6, RAW, 12, "tail")
    # the torch, on a hose that goes down the back; held to the seam while it's lit
    tip, grip = ((3.2, TOP + 3.0, -1.4), (0.9, TOP + 4.9, -3.8)) if on else ((4.2, TOP + 0.5, -4.3), (1.2, TOP + 0.6, -5.4))
    P.tube(m, T, grip, tuple(g + (t - g) * 0.7 for g, t in zip(grip, tip)), 0.36, M.flat((44, 46, 52)), 8, "torch")
    P.tube(m, T, tuple(g + (t - g) * 0.7 for g, t in zip(grip, tip)), tip, 0.2, BRASS, 8, "torch_cup")
    if on:
        P.roundel(m, "lights", (tip[0] + 0.12, tip[1], tip[2] + 0.1), 2, -1, 0.7, M.flat((222, 240, 255), 0.0, edged=False), "arc")
        for i, (dx, dy, dz) in enumerate(((0.9, 1.2, -0.7), (-0.8, 0.9, -1.0), (1.5, 0.3, -0.9), (-0.2, 1.9, -0.5), (-1.3, 0.1, -0.6))):
            m.box("lights", tip[0] + dx, tip[1] + dy, tip[2] + dz, tip[0] + dx + 0.22, tip[1] + dy + 0.22, tip[2] + dz + 0.22, M.flat((255, 196, 84)), name="spark")
    hose = [grip, (grip[0] - 1.6, TOP + 0.6 + (2.6 if on else 0.0), grip[2] - 0.4), (-1.4, TOP + 0.5, -6.2), (-6.6, TOP + 0.5, -6.3), (-7.4, TOP + 0.5, -5.0)]
    bent(m, hose, 0.22, [M.flat((190, 60, 46))], "hose", 6)
    # a gas bottle with a gauge on it, and a gloved mask left on the bench
    P.tube(m, T, (6.6, TOP + 0.14, 5.0), (6.6, TOP + 0.14 + 3.4, 5.0), 0.95, M.coat((66, 104, 84), 0.6), 14, "bottle")
    P.tube(m, T, (6.6, TOP + 3.54, 5.0), (6.6, TOP + 4.3, 5.0), 0.34, BRASS, 8, "valve")
    P.roundel(m, "lights" if on else T, (6.6, TOP + 4.0, 4.5), 2, -1, 0.5, M.flat((244, 244, 240)), "gauge")
    m.box(T, 5.2, TOP + 0.14, -6.9, 7.2, TOP + 1.9, -5.2, GRAPHITE, rot=(0, -14, 0), pivot=(6.2, TOP, -6), name="mask")
    m.box(T, 5.5, TOP + 0.9, -7.0, 6.9, TOP + 1.6, -6.9, M.flat((26, 60, 40)), rot=(0, -14, 0), pivot=(6.2, TOP, -6), name="mask_glass")
    # filler rods in a tin
    P.tube(m, T, (-6.6, TOP + 0.14, 4.4), (-6.6, TOP + 2.2, 4.4), 0.7, M.brushed((150, 153, 160)), 12, "tin")
    for i, (dx, dz) in enumerate(((0.3, 0.1), (-0.25, 0.2), (0.0, -0.3))):
        m.rod(T, (-6.6 + dx * 0.4, TOP + 1.0, 4.4 + dz * 0.4), (-6.6 + dx * 2.2, TOP + 4.6 + 0.3 * i, 4.4 + dz * 1.6), 0.08, BRASS, "filler")
    return m


def header_bench():
    return header("header_bench", "Header Bench", False)


def header_bench_lit():
    return header("header_bench_lit", "Header Bench, Lit", True)


MODELS = {f.__name__: f for f in (header_bench, header_bench_lit)}
