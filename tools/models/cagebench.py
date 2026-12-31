"""The Cage Bench, where people bend and weld roll cages of their own: a small cage stood up on top of a steel plate, a tube bender with a tube halfway round it,
more tubes leaning on a rack, and a torch; and a lit one, for while somebody's at it."""
import math

import mats as M
import parts as P
from blockkit import Block, T
from glassbench import BRASS, DARK_OAK, IRON, OAK, RUBBER, STEEL, TOP, round_lamp, table

ORANGE = M.coat((206, 98, 30), 0.7)
PLATE = M.brushed((120, 126, 136))
CAGE = M.coat((196, 42, 40), 0.8)
TUBES = (M.brushed((188, 192, 200)), M.brushed((140, 145, 155)), M.brushed((214, 218, 224)))


def bent(m, path, r, mat, name):
    for a, b in zip(path, path[1:]):
        m.rod(T, a, b, r, mat, name)


def cage(m, x, z):
    """A small one, for a car nobody's built yet."""
    y = TOP + 0.4
    hoop = lambda at, wide, high: [(x - wide, y, at), (x - wide, y + high * 0.55, at), (x - wide * 0.72, y + high, at), (x + wide * 0.72, y + high, at), (x + wide, y + high * 0.55, at), (x + wide, y, at)]
    bent(m, hoop(z + 1.4, 3.3, 7.0), 0.36, CAGE, "main_hoop")
    for q in (-1, 1):
        # down beside the windshield, along the door, and down to the back
        bent(m, [(x + q * 2.4, y + 7.0, z + 1.4), (x + q * 2.4, y + 6.8, z - 1.8), (x + q * 3.2, y + 3.4, z - 4.4), (x + q * 3.2, y, z - 4.6)], 0.32, CAGE, "side")
        m.rod(T, (x + q * 3.25, y + 0.9, z + 1.4), (x + q * 3.2, y + 3.0, z - 4.4), 0.24, CAGE, "door_bar")
        m.rod(T, (x + q * 2.3, y + 6.7, z + 1.4), (x + q * 2.6, y, z + 4.8), 0.26, CAGE, "stay")
        for at in (z + 1.4, z - 4.6):
            m.box(T, x + q * 3.2 - 0.6, TOP + 0.14, at - 0.6, x + q * 3.2 + 0.6, TOP + 0.4, at + 0.6, STEEL, name="foot")
    m.rod(T, (x - 3.0, y + 1.0, z + 1.4), (x + 2.5, y + 6.7, z + 1.4), 0.24, CAGE, "slant")
    m.rod(T, (x - 2.4, y + 6.8, z - 1.8), (x + 2.4, y + 6.8, z - 1.8), 0.28, CAGE, "header")


def bender(m, x, z):
    """What bends them: a round die with a groove, a ram that pushes, and a long handle to pump."""
    P.tube(m, T, (x, TOP + 0.14, z), (x, TOP + 1.0, z), 1.0, IRON, 12, "stand")
    P.tube(m, T, (x, TOP + 1.0, z), (x, TOP + 1.45, z), 2.0, STEEL, 18, "die")
    P.tube(m, T, (x, TOP + 1.45, z), (x, TOP + 1.85, z), 1.65, IRON, 18, "groove")
    P.tube(m, T, (x, TOP + 1.85, z), (x, TOP + 2.2, z), 2.0, STEEL, 18, "die_top")
    m.rod(T, (x, TOP + 2.2, z), (x, TOP + 2.7, z), 0.7, BRASS, "nut")
    path = [(x - 1.95, TOP + 1.65, z - 5.0), (x - 1.95, TOP + 1.65, z)]
    path += [(x - 1.95 * math.cos(a), TOP + 1.65, z + 1.95 * math.sin(a)) for a in (0.35, 0.7, 1.05)]
    end = path[-1]
    path.append((end[0] + math.sin(1.05) * 3.0, TOP + 1.65, end[2] + math.cos(1.05) * 3.0))
    bent(m, path, 0.42, TUBES[2], "on_the_die")
    m.box(T, x - 3.6, TOP + 0.14, z - 2.0, x - 2.5, TOP + 2.0, z - 0.4, ORANGE, name="ram")


def bench(id, title, on):
    m = Block(id, title)
    table(m, ORANGE, OAK, PLATE)
    # tubes on a rack along the back
    for q in (-1, 1):
        m.box(T, q * 7.4 - 0.4, TOP, 6.4, q * 7.4 + 0.4, 24.6, 7.2, DARK_OAK, name="upright")
        for y in (17.4, 20.4, 23.4):
            m.box(T, q * 7.4 - 0.4, y - 0.5, 4.7, q * 7.4 + 0.4, y, 6.4, IRON, name="arm")
    for i, (y, z, r) in enumerate(((17.8, 5.9, 0.42), (17.8, 5.1, 0.36), (20.75, 5.8, 0.36), (20.8, 5.05, 0.42), (23.8, 5.8, 0.42), (23.7, 5.05, 0.3))):
        P.tube(m, T, (-7.9 + 0.1 * (i % 3), y, z), (7.8 - 0.14 * (i % 2), y, z), r, TUBES[i % 3], 8, "tube%d" % i)
    cage(m, -2.9, -1.0)
    bender(m, 4.4, -1.0)
    # a torch with its hose, and a square
    m.rod(T, (1.6, TOP + 0.55, -6.6), (3.8, TOP + 0.6, -5.7), 0.5, RUBBER, "torch")
    m.rod(T, (1.6, TOP + 0.55, -6.6), (0.6, TOP + 0.4, -6.7), 0.26, BRASS, "torch_tip")
    m.rod(T, (3.8, TOP + 0.6, -5.7), (7.2, TOP + 0.35, -4.2), 0.24, M.flat((178, 54, 44), 0.05), "hose")
    m.box(T, 5.2, TOP + 0.14, -7.0, 7.2, TOP + 0.3, -6.6, STEEL, name="square")
    m.box(T, 6.8, TOP + 0.14, -7.0, 7.2, TOP + 0.3, -5.2, STEEL, name="square_leg")
    # a lamp on the post
    m.rod(T, (7.4, 22.0, 6.4), (6.4, 22.4, 3.6), 0.36, IRON, "lamp_arm")
    round_lamp(m, 6.3, 21.6, 3.2, 0.75, on)
    return m


def cage_bench():
    return bench("cage_bench", "Cage Bench", False)


def cage_bench_lit():
    return bench("cage_bench_lit", "Cage Bench, Lit", True)


MODELS = {f.__name__: f for f in (cage_bench, cage_bench_lit)}
