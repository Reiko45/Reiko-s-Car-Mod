"""The Motorcycle Bench, where people beat out gas tanks and bend handlebars of their own: a tank on a stand with a bag of sand and a mallet by it, handlebars
in a bender, and more of them hung up along the back; and a lit one, for while somebody's at it."""
import math

import bike_body as B
import mats as M
import parts as P
from blockkit import Block, T
from glassbench import DARK_OAK, IRON, OAK, RUBBER, STEEL, TOP, pegs, table

ORANGE = M.coat((206, 96, 34), 0.6)
CREAM = M.coat((232, 222, 196), 0.6)
RED = M.coat((176, 34, 30), 0.8)
GRAPHITE = M.coat((62, 66, 76), 0.6)
RAW = M.brushed((168, 172, 180))
CHROME = M.chrome
BLACK = M.flat((38, 39, 43), 0.06)
BRASS = M.brushed((206, 166, 78))
CANVAS = M.cloth((176, 144, 98), (160, 128, 84), 0.5)
WOOD = M.wood((190, 144, 88))
SEAM = M.brushed((206, 172, 108))


def bent(m, way, r, mat, name, n=8, bone=T):
    for a, b in zip(way, way[1:]):
        P.tube(m, bone, a, b, r, mat, n, name, None)


def hung(m, x, y, half, up, mat, grip, name):
    """A set of handlebars on two pegs, seen from behind: how far out to each side they go, and how high."""
    z = 5.6
    for s in (-1, 1):
        bent(m, [(x, y, z), (x + s * half * 0.34, y, z), (x + s * half * 0.52, y + up, z), (x + s * half * 0.98, y + up - 0.2, z)], 0.3, mat, name)
        P.tube(m, T, (x + s * half * 0.7, y + up - 0.1, z), (x + s * half, y + up - 0.2, z), 0.46, grip, 8, name + "_grip")
    for s in (-1, 1):
        m.box(T, x + s * 1.0 - 0.18, y - 0.55, 5.0, x + s * 1.0 + 0.18, y - 0.28, 6.7, IRON, name="hook", share="hook")


def bench(id, title, on):
    m = Block(id, title)
    table(m, ORANGE, OAK, RUBBER)
    m.box(T, -7.8, TOP, 6.6, 7.8, 25.8, 7.4, {"*": DARK_OAK, "north": pegs()}, name="pegboard")
    m.box(T, -8.0, 25.8, 6.2, 8.0, 26.6, 7.8, DARK_OAK, name="rail")
    hung(m, -2.6, 20.6, 4.9, 3.6, CHROME, BLACK, "apes")
    hung(m, -2.6, 18.6, 4.4, 0.8, RAW, M.flat((132, 80, 44), 0.06), "drag")
    # a mallet and a slapper on the wall
    P.tube(m, T, (4.0, 18.9, 6.0), (4.0, 23.6, 6.0), 0.26, WOOD, 8, "mallet_handle")
    P.tube(m, T, (3.0, 24.0, 6.0), (5.0, 24.0, 6.0), 0.72, M.wood((150, 100, 56)), 10, "mallet_head")
    m.box(T, 6.1, 19.0, 6.1, 6.9, 24.6, 6.5, STEEL, name="slapper")
    P.tube(m, T, (6.5, 18.0, 6.3), (6.5, 20.0, 6.3), 0.3, BLACK, 8, "slapper_grip")
    # the tank that's being made, on a stand, its halves joined; its bottom's bare metal still, and red over that
    y = TOP + 2.2
    for x in (0.9, 5.7):
        m.box(T, x - 0.3, TOP + 0.14, -3.6, x + 0.3, y - 0.2, -3.0, IRON, name="stand", share="stand")
        m.box(T, x - 0.3, TOP + 0.14, 0.2, x + 0.3, y - 0.2, 0.8, IRON, name="stand", share="stand")
        m.box(T, x - 0.4, y - 0.4, -3.9, x + 0.4, y + 0.1, 1.1, OAK, name="stand_rail", share="stand_rail")
    with m.placed((0, 90, 0), (0, 0, 0), (-0.8, y + 0.4, -1.4)):
        shape = [(t * 8.2, [(px * 0.78, py * 0.92) for px, py in p]) for t, p in B.TEARDROP]
        B.shell(m, T, [(z, p[:2]) for z, p in shape], RAW, closed=True, name="tank_low", caps=(True, True))
        B.shell(m, T, [(z, p[1:]) for z, p in shape], RAW if on else RED, name="tank", caps=(True, True))
        line = [(z, p[1]) for z, p in shape]
        for (z0, a), (z1, b) in zip(line, line[1:]):
            for s in (-1, 1):
                m.rod("lights" if on and s > 0 else T, (s * a[0], a[1], z0), (s * b[0], b[1], z1), 0.16, M.flat((255, 170, 70)) if on and s > 0 else SEAM, "seam")
        P.tube(m, T, (0, 4.3, 2.9), (0, 4.9, 2.9), 0.62, CHROME, 10, "cap")
    # a bag of sand with a dent in it, and the sheet that's next
    for i, (r0, r1, a, b) in enumerate(((1.7, 2.3, 0.14, 0.7), (2.3, 2.3, 0.7, 1.5), (2.3, 1.6, 1.5, 2.1))):
        P.tube(m, T, (-5.0, TOP + a, 2.6), (-5.0, TOP + b, 2.6), max(r0, r1), CANVAS, 14, "sandbag%d" % i)
    m.box(T, -6.6, TOP + 2.1, 1.2, -3.4, TOP + 2.24, 4.2, RAW, rot=(0, 24, 5), pivot=(-5, TOP + 2.1, 2.6), name="sheet")
    # handlebars in the bender in front of it: a former, what holds them, a lever with a roller, and the bend that's been made
    c = (-4.4, -3.4)
    h = TOP + 1.8
    P.tube(m, T, (c[0], TOP + 0.14, c[1]), (c[0], TOP + 0.6, c[1]), 2.1, GRAPHITE, 16, "bender_foot")
    P.tube(m, T, (c[0], TOP + 0.6, c[1]), (c[0], TOP + 1.3, c[1]), 0.8, IRON, 10, "bender_post")
    P.tube(m, T, (c[0], TOP + 1.3, c[1]), (c[0], TOP + 2.3, c[1]), 1.3, CREAM, 16, "former")
    P.tube(m, T, (c[0], TOP + 2.3, c[1]), (c[0], TOP + 2.7, c[1]), 0.5, CHROME, 8, "former_nut")
    turn = 66 if on else 30
    a = math.radians(-90 + turn)
    way = [(c[0] - 3.3, h, c[1] - 1.7), (c[0], h, c[1] - 1.7)]
    way += [(c[0] + 1.7 * math.cos(math.radians(-90 + turn * k / 4)), h, c[1] + 1.7 * math.sin(math.radians(-90 + turn * k / 4))) for k in range(1, 5)]
    way.append((way[-1][0] - 3.2 * math.sin(a), h, way[-1][2] + 3.2 * math.cos(a)))
    bent(m, way, 0.34, RAW, "work")
    m.box(T, c[0] - 3.0, TOP + 1.2, c[1] - 2.9, c[0] - 1.6, TOP + 2.4, c[1] - 2.1, IRON, name="clamp")
    m.rod(T, (c[0], TOP + 2.55, c[1]), (c[0] + 5.6 * math.cos(a), TOP + 2.8, c[1] + 5.6 * math.sin(a)), 0.24, RED, "lever")
    m.rod(T, (c[0] + 4.2 * math.cos(a), TOP + 2.74, c[1] + 4.2 * math.sin(a)), (c[0] + 5.9 * math.cos(a), TOP + 2.81, c[1] + 5.9 * math.sin(a)), 0.38, BLACK, "lever_grip")
    # a tub to look for leaks in, and a jar of caps
    m.box(T, 3.4, TOP + 0.14, 3.4, 7.4, TOP + 2.4, 6.4, M.coat((74, 108, 134), 0.5), name="tub")
    m.box(T, 3.7, TOP + 2.3, 3.7, 7.1, TOP + 2.45, 6.1, M.flat((70, 142, 186), 0.05), name="water", only=["up"])
    for x, z in ((6.4, -5.8), (5.2, -6.2)):
        P.tube(m, T, (x, TOP + 0.14, z), (x, TOP + 0.7, z), 0.62, CHROME if x > 6 else BRASS, 10, "spare_cap")
    # the torch: on its hook, or held to the seam
    if on:
        tip, grip = (3.0, y + 1.5, -4.1), (1.0, y + 3.0, -6.4)
        P.roundel(m, "lights", (tip[0] + 0.05, tip[1], tip[2] + 0.1), 2, -1, 0.8, M.flat((222, 240, 255), 0.0, edged=False), "arc")
        for dx, dy, dz in ((0.9, 1.2, -0.7), (-0.8, 0.9, -1.0), (1.5, 0.3, -0.9), (-0.2, 1.9, -0.5), (-1.3, 0.1, -0.6)):
            m.box("lights", tip[0] + dx, tip[1] + dy, tip[2] + dz, tip[0] + dx + 0.22, tip[1] + dy + 0.22, tip[2] + dz + 0.22, M.flat((255, 196, 84)), name="spark")
    else:
        tip, grip = (1.6, TOP + 0.5, -5.2), (-0.8, TOP + 0.5, -6.4)
    mid = tuple(g + (t - g) * 0.7 for g, t in zip(grip, tip))
    m.rod(T, grip, mid, 0.34, BLACK, "torch")
    m.rod(T, mid, tip, 0.18, BRASS, "torch_cup")
    bent(m, [grip, (grip[0] - 1.0, TOP + 0.5, -7.0), (-7.2, TOP + 0.4, -7.0)], 0.2, M.flat((190, 60, 46)), "hose", 6)
    return m


def motorcycle_bench():
    return bench("motorcycle_bench", "Motorcycle Bench", False)


def motorcycle_bench_lit():
    return bench("motorcycle_bench_lit", "Motorcycle Bench, Lit", True)


MODELS = {f.__name__: f for f in (motorcycle_bench, motorcycle_bench_lit)}
