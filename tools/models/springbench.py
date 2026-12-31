"""The Spring Bench, where people wind springs and fill shocks of their own: a mandrel with a crank and half a spring on it at the front, a little forge to warm the wire in and a tub of
oil to drop it in behind, a gas bottle with a gauge, and springs hung up on the board; and a lit one, for while somebody's at it."""
import math

import mats as M
import parts as P
from blockkit import Block, T
from glassbench import BRASS, DARK_OAK, IRON, RUBBER, STEEL, TOP, pegs, round_lamp, table

RED = M.coat((150, 36, 32), 0.6)
SLATE = M.brushed((92, 97, 106), 0.05)
BLUE = M.coat((44, 104, 140), 0.6)
BRICK = M.flat((96, 58, 46), 0.16)
OIL = M.flat((66, 44, 16), 0.05)
COLORS = ((214, 44, 36), (240, 200, 40), (40, 98, 200))


def coil(m, foot, top, r, turns, wire, mat, name, n=8):
    """A spring from one place to another, whichever way that is."""
    way = [b - a for a, b in zip(foot, top)]
    long = math.sqrt(sum(w * w for w in way))
    up = [w / long for w in way]
    side = (0, 0, 1) if abs(up[2]) < 0.9 else (1, 0, 0)
    dot = sum(a * b for a, b in zip(side, up))
    right = [a - b * dot for a, b in zip(side, up)]
    size = math.sqrt(sum(a * a for a in right))
    right = [a / size for a in right]
    back = [right[1] * up[2] - right[2] * up[1], right[2] * up[0] - right[0] * up[2], right[0] * up[1] - right[1] * up[0]]
    at = lambda i: [foot[k] + way[k] * i / (turns * n) + r * (right[k] * math.cos(2 * math.pi * i / n) + back[k] * math.sin(2 * math.pi * i / n)) for k in range(3)]
    for i in range(int(turns * n)):
        m.rod(T, tuple(at(i)), tuple(at(i + 1)), wire, mat, name)


def bench(id, title, on):
    m = Block(id, title)
    table(m, RED, DARK_OAK, RUBBER)
    m.box(T, -7.8, TOP, 6.6, 7.8, 25.4, 7.4, {"*": DARK_OAK, "north": pegs()}, name="pegboard")
    m.box(T, -8.0, 25.4, 6.2, 8.0, 26.2, 7.8, SLATE, name="rail")
    # three that are done, on pegs
    for i, c in enumerate(COLORS):
        x = -5.4 + i * 2.9
        P.tube(m, T, (x, 24.0, 6.6), (x, 24.0, 4.9), 0.24, STEEL, 8, "peg")
        coil(m, (x, 19.2 + 0.7 * (i % 2), 5.6), (x, 24.4, 5.6), 0.92, 5, 0.26, M.flat(c, 0.05), "hung%d" % i)
    # a shock beside them
    P.tube(m, T, (4.6, 18.4, 5.7), (4.6, 21.8, 5.7), 0.7, BLUE, 12, "shock_body")
    P.tube(m, T, (4.6, 21.8, 5.7), (4.6, 24.4, 5.7), 0.3, M.chrome, 8, "shock_rod")
    for y in (18.0, 24.4):
        m.rod(T, (4.6, y, 5.0), (4.6, y, 6.4), 0.52, IRON, "shock_eye")
    # the forge: bricks round a bed of coals, with a hood over it
    m.box(T, -7.4, TOP + 0.14, 0.6, -2.6, TOP + 2.6, 5.4, BRICK, name="forge")
    m.box(T, -6.8, TOP + 2.6, 1.2, -3.2, TOP + 2.9, 4.8, M.flat((255, 132, 34) if on else (58, 40, 36), 0.3), name="coals")
    for x0, z0, x1, z1 in ((-7.4, 0.6, -6.8, 5.4), (-3.2, 0.6, -2.6, 5.4), (-6.8, 4.8, -3.2, 5.4)):
        m.box(T, x0, TOP + 2.6, z0, x1, TOP + 3.6, z1, BRICK, name="forge_wall")
    m.rod(T, (-1.2, TOP + 3.4, 1.4), (-5.6, TOP + 3.0, 3.0), 0.24, M.flat((255, 170, 70) if on else (96, 100, 108), 0.08), "wire")
    # the tub of oil
    P.tube(m, T, (0.4, TOP + 0.14, 3.6), (0.4, TOP + 3.0, 3.6), 1.9, SLATE, 14, "tub")
    P.tube(m, T, (0.4, TOP + 2.9, 3.6), (0.4, TOP + 3.05, 3.6), 1.6, OIL, 14, "oil")
    # and the gas, with its gauge
    P.tube(m, T, (5.6, TOP + 0.14, 2.6), (5.6, TOP + 6.0, 2.6), 1.3, BLUE, 14, "bottle")
    P.tube(m, T, (5.6, TOP + 6.0, 2.6), (5.6, TOP + 6.9, 2.6), 0.6, BRASS, 10, "neck")
    P.tube(m, T, (5.6, TOP + 6.9, 2.6), (5.6, TOP + 7.2, 2.6), 0.95, M.flat((206, 40, 36), 0.06), 10, "tap")
    m.rod(T, (5.6, TOP + 6.5, 2.4), (4.0, TOP + 6.5, 1.2), 0.24, BRASS, "arm")
    P.tube(m, T, (4.0, TOP + 6.5, 1.3), (4.0, TOP + 6.5, 0.7), 1.05, BRASS, 14, "gauge")
    P.tube(m, T, (4.0, TOP + 6.5, 0.72), (4.0, TOP + 6.5, 0.62), 0.85, M.flat((240, 238, 228), 0.02), 14, "dial")
    m.rod(T, (4.0, TOP + 6.5, 0.56), (4.5, TOP + 7.0, 0.56), 0.1, M.flat((190, 36, 30), 0.03), "needle")
    m.rod(T, (4.0, TOP + 5.5, 1.0), (3.4, TOP + 0.6, -0.4), 0.22, RUBBER, "hose")
    # the mandrel, with its crank, and as much of a spring as there is so far
    y, z = TOP + 2.6, -3.6
    m.box(T, -6.6, TOP + 0.14, -5.0, 6.6, TOP + 0.7, -2.2, IRON, name="bed")
    for x in (-6.0, 5.2):
        m.box(T, x - 0.5, TOP + 0.7, z - 0.9, x + 0.5, y + 1.1, z + 0.9, SLATE, name="post")
    m.rod(T, (-6.8, y, z), (6.2, y, z), 0.8, STEEL, "mandrel", square=False)
    coil(m, (-4.9, y, z), (1.4, y, z), 1.15, 7, 0.34, M.flat((236, 110, 40) if on else (126, 131, 140), 0.1), "winding")
    m.rod(T, (6.2, y, z), (6.9, y, z), 0.5, IRON, "axle", square=False)
    m.rod(T, (6.9, y, z), (6.9, y + 2.2, z - 0.6), 0.4, IRON, "crank")
    m.rod(T, (6.9, y + 2.2, z - 0.6), (7.9, y + 2.2, z - 0.6), 0.5, M.wood((150, 74, 46)), "grip")
    round_lamp(m, 7.0, TOP + 9.8, 5.6, 0.5, on)
    # odds and ends
    P.tube(m, T, (-5.4, TOP + 0.14, -6.8), (-5.4, TOP + 1.9, -6.8), 0.7, M.flat((206, 40, 36), 0.05), 10, "can")
    m.rod(T, (-5.4, TOP + 1.9, -6.8), (-4.2, TOP + 2.6, -6.8), 0.2, STEEL, "spout")
    m.rod(T, (-1.6, TOP + 0.4, -6.9), (3.4, TOP + 0.4, -6.4), 0.32, STEEL, "spanner")
    P.tube(m, T, (3.7, TOP + 0.25, -6.4), (3.7, TOP + 0.55, -6.4), 0.7, STEEL, 10, "spanner_end")
    return m


def spring_bench():
    return bench("spring_bench", "Spring Bench", False)


def spring_bench_lit():
    return bench("spring_bench_lit", "Spring Bench, Lit", True)


MODELS = {f.__name__: f for f in (spring_bench, spring_bench_lit)}
