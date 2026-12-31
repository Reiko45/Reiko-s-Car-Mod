"""The Seat Bench, where people make seats of their own: a bare frame with a cushion on it already, held in a jig on top; rolls of cloth on a rail behind that;
and blocks of foam, a welding torch and a box of clips; and a lit one, for while somebody's at it."""
import math

import mats as M
import parts as P
from blockkit import Block, T
from glassbench import BRASS, DARK_OAK, IRON, OAK, RUBBER, STEEL, TOP, round_lamp, table

BROWN = M.coat((122, 66, 48), 0.6)
HIDE = M.leather((150, 58, 40), seam=0.8)
FOAM = M.flat((233, 214, 150), 0.12)
TUBE = M.coat((52, 56, 64), 0.8)
ROLLS = (M.cloth((52, 78, 128), (70, 98, 150)), M.leather((58, 60, 66)), M.cloth((176, 52, 48), (150, 40, 38)), M.leather((206, 172, 120)))


def roll(m, x0, x1, y, z, r, mat, name):
    """One of cloth, on its rail, with the end of it hanging down."""
    P.tube(m, T, (x0, y, z), (x1, y, z), r, mat, 12, name)
    P.tube(m, T, (x0 - 0.12, y, z), (x1 + 0.12, y, z), 0.42, M.wood((190, 150, 98)), 8, name + "_core")
    m.box(T, x0 + 0.05, y - r - 2.4, z - r - 0.02, x1 - 0.05, y, z - r + 0.16, mat, name=name + "_end")


def frame(m, z, lean):
    """The back of a seat, bare: a hoop with bars across it, and foam in the bottom half of it."""
    y = TOP + 1.2
    with m.placed((lean, 0, 0), (0, y, z)):
        path = [(-3.1, 0), (-3.2, 2.4), (-3.7, 5.2), (-3.4, 7.6), (-2.3, 8.7), (2.3, 8.7), (3.4, 7.6), (3.7, 5.2), (3.2, 2.4), (3.1, 0), (-3.1, 0)]
        for a, b in zip(path, path[1:]):
            m.rod(T, (a[0], y + a[1], z), (b[0], y + b[1], z), 0.55, TUBE, "hoop")
        for up, half in ((4.6, 3.6), (6.6, 3.5)):
            m.rod(T, (-half, y + up, z), (half, y + up, z), 0.4, TUBE, "bar")
        for x in (-1.2, 1.2):
            m.rod(T, (x, y + 8.6, z), (x, y + 10.2, z), 0.3, STEEL, "post")
        m.box(T, -2.7, y + 0.4, z - 1.1, 2.7, y + 4.2, z + 0.2, FOAM, name="padding")
        for q in (-1, 1):
            a, b = sorted((q * 2.0, q * 3.1))
            m.box(T, a, y + 0.4, z - 1.9, b, y + 4.4, z + 0.1, FOAM, name="side")


def bench(id, title, on):
    m = Block(id, title)
    table(m, BROWN, OAK, RUBBER)
    # what the cloth hangs on
    for q in (-1, 1):
        m.box(T, q * 7.5 - 0.5, TOP, 6.0, q * 7.5 + 0.5, 25.6, 7.0, DARK_OAK, name="upright")
    P.tube(m, T, (-7.4, 24.2, 6.5), (7.4, 24.2, 6.5), 0.36, STEEL, 8, "rail")
    x = -6.7
    for i, (wide, r) in enumerate(((3.2, 1.35), (2.7, 1.1), (3.4, 1.5), (2.9, 1.2))):
        roll(m, x, x + wide, 24.2, 6.5, r, ROLLS[i], "roll%d" % i)
        x += wide + 0.4
    # a seat in the making: its cushion's done, and its back isn't
    m.box(T, -4.4, TOP + 0.14, -4.6, 4.4, TOP + 0.6, -4.0, IRON, name="jig")
    m.box(T, -4.4, TOP + 0.14, 1.4, 4.4, TOP + 0.6, 2.0, IRON, name="jig")
    for q in (-1, 1):
        m.rod(T, (q * 3.0, TOP + 0.9, -5.0), (q * 3.0, TOP + 0.9, 2.6), 0.5, TUBE, "side_rail")
    m.box(T, -2.7, TOP + 1.1, -5.6, 2.7, TOP + 2.9, 1.6, HIDE, name="cushion")
    for q in (-1, 1):
        a, b = sorted((q * 2.5, q * 3.7))
        m.box(T, a, TOP + 1.1, -5.4, b, TOP + 3.5, 1.6, HIDE, name="cushion_side")
    frame(m, 2.3, 12)
    # foam that's waiting its turn, a torch on its hook, and clips
    m.box(T, -7.4, TOP + 0.14, -1.6, -4.9, TOP + 2.0, 3.6, FOAM, rot=(0, 6, 0), pivot=(-6, TOP, 1), name="block")
    m.box(T, -7.2, TOP + 2.0, -0.8, -5.1, TOP + 3.4, 3.0, M.flat((142, 152, 166), 0.12), rot=(0, -5, 0), pivot=(-6, TOP, 1), name="block_on_top")
    m.rod(T, (5.4, TOP + 0.5, -5.6), (6.2, TOP + 0.6, -2.6), 0.62, M.flat((178, 54, 44), 0.05), "torch")
    m.rod(T, (5.3, TOP + 0.5, -5.8), (5.0, TOP + 0.4, -7.0), 0.34, BRASS, "torch_tip")
    m.rod(T, (6.2, TOP + 0.6, -2.6), (7.2, TOP + 0.3, 1.0), 0.3, RUBBER, "hose")
    m.rod(T, (7.2, TOP + 0.3, 1.0), (7.0, TOP + 0.3, 4.6), 0.3, RUBBER, "hose")
    m.box(T, 5.0, TOP + 0.14, 1.6, 6.8, TOP + 1.2, 3.8, DARK_OAK, name="box")
    for i in range(6):
        cx, cz = 5.35 + i % 3 * 0.52, 2.1 + i // 3 * 1.0
        m.box(T, cx, TOP + 1.2, cz, cx + 0.34, TOP + 1.42, cz + 0.6, STEEL, rot=(0, 40 * i, 0), pivot=(cx, TOP, cz), name="clip")
    m.box(T, -6.9, TOP + 0.14, -6.6, -4.7, TOP + 0.3, -5.9, STEEL, rot=(0, 18, 0), pivot=(-6, TOP, -6), name="blade")
    m.box(T, -4.8, TOP + 0.14, -6.7, -3.4, TOP + 0.46, -5.9, DARK_OAK, rot=(0, 18, 0), pivot=(-6, TOP, -6), name="grip")
    # a lamp on the post
    m.rod(T, (7.5, 21.0, 6.0), (6.2, 21.6, 3.8), 0.4, IRON, "lamp_arm")
    round_lamp(m, 6.1, 20.7, 3.6, 0.75, on)
    return m


def seat_bench():
    return bench("seat_bench", "Seat Bench", False)


def seat_bench_lit():
    return bench("seat_bench_lit", "Seat Bench, Lit", True)


MODELS = {f.__name__: f for f in (seat_bench, seat_bench_lit)}
