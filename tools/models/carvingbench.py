"""The Carving Bench, where people make steering wheels and shift knobs of their own: a small lathe with a knob on it at the back, a steering wheel in a clamp
at the front, chisels hung up behind them, and hides and thread to sew them up with; and a lit one, for while somebody's at it."""
import math

import mats as M
import parts as P
from blockkit import Block, T
from glassbench import BRASS, DARK_OAK, IRON, OAK, RUBBER, STEEL, TOP, pegs, round_lamp, table

RUST = M.coat((148, 78, 34), 0.6)
WALNUT = M.wood((112, 68, 42))
CHERRY = M.wood((150, 74, 46))
MAPLE = M.wood((214, 176, 122))
TAN = M.leather((166, 104, 58))
BLACK = M.leather((38, 39, 43))
RED = M.leather((150, 36, 34))


def spool(m, x, y, z, c, name):
    """A reel of thread, standing up."""
    P.tube(m, T, (x, y, z), (x, y + 1.4, z), 0.5, M.flat(c, 0.12), 10, name)
    for q in (0.0, 1.3):
        P.tube(m, T, (x, y + q, z), (x, y + q + 0.14, z), 0.68, M.wood((190, 150, 98)), 10, name + "_side")


def chisel(m, x, y, z, long, name):
    """One hung up on the board, its edge down."""
    P.tube(m, T, (x, y, z), (x, y - 2.3, z), 0.36, WALNUT, 8, name + "_handle")
    P.tube(m, T, (x, y - 2.2, z), (x, y - 2.5, z), 0.4, BRASS, 8, name + "_ring")
    m.box(T, x - 0.26, y - 2.5 - long, z - 0.08, x + 0.26, y - 2.5, z + 0.08, STEEL, name=name + "_blade")


def steering_wheel(m, c, r, lean):
    """A wheel on a post, turned to whoever's at the bench: its rim half wrapped, and three spokes."""
    x, y, z = c
    with m.placed((lean, 0, 0), c):
        n = 20
        for i in range(n):
            p, q = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n
            wrapped = 3 <= i < 15
            m.rod(T, (x + r * math.sin(p), y + r * math.cos(p), z), (x + r * math.sin(q), y + r * math.cos(q), z), 0.52 if wrapped else 0.4, RED if wrapped else CHERRY, "rim")
        for t in (90, 180, 270):
            p = math.radians(t)
            m.rod(T, (x + 0.5 * math.sin(p), y + 0.5 * math.cos(p), z + 0.3), (x + r * math.sin(p), y + r * math.cos(p), z), 0.26, STEEL, "spoke")
        P.tube(m, T, (x, y, z - 0.2), (x, y, z + 0.7), 1.05, M.chrome, 14, "hub")
        P.tube(m, T, (x, y, z - 0.32), (x, y, z - 0.18), 0.75, M.flat((30, 31, 35)), 14, "button")


def bench(id, title, on):
    m = Block(id, title)
    table(m, RUST, OAK, RUBBER)
    m.box(T, -7.8, TOP, 6.6, 7.8, 25.4, 7.4, {"*": DARK_OAK, "north": pegs()}, name="pegboard")
    m.box(T, -8.0, 25.4, 6.2, 8.0, 26.2, 7.8, DARK_OAK, name="rail")
    for i, long in enumerate((3.0, 2.4, 2.8, 1.9)):
        chisel(m, -6.6 + i * 1.5, 24.6, 6.0, long, "chisel%d" % i)
    # hides over a peg, one in front of the other
    P.tube(m, T, (0.8, 24.0, 5.4), (7.2, 24.0, 5.4), 0.3, DARK_OAK, 8, "peg")
    for x, w, h, mat in ((1.0, 2.6, 5.6, TAN), (3.2, 2.2, 6.6, BLACK), (5.0, 2.0, 4.6, RED)):
        m.box(T, x, 24.2 - h, 5.0, x + w, 24.4, 5.24, mat, name="hide")
        m.box(T, x, 24.2 - h * 0.7, 5.56, x + w, 24.4, 5.8, mat, name="hide_back")
        m.box(T, x, 24.2, 5.0, x + w, 24.44, 5.8, mat, name="hide_over")
    # the lathe: a bed, what turns it, what holds the other end, and a knob in between
    y, z = TOP + 3.4, 2.6
    m.box(T, -7.4, TOP + 0.14, 1.4, 7.4, TOP + 0.8, 3.8, IRON, name="bed")
    m.box(T, -7.4, TOP + 0.8, 1.7, 7.4, TOP + 1.1, 2.1, STEEL, name="way")
    m.box(T, -7.4, TOP + 0.8, 3.1, 7.4, TOP + 1.1, 3.5, STEEL, name="way")
    m.box(T, -7.4, TOP + 0.8, 1.2, -4.0, TOP + 4.9, 4.0, RUST, name="headstock")
    P.tube(m, T, (-4.0, y, z), (-3.4, y, z), 1.1, STEEL, 14, "chuck")
    P.tube(m, T, (-3.4, y, z), (-2.9, y, z), 0.7, IRON, 12, "jaws")
    m.box(T, 3.9, TOP + 0.8, 1.4, 6.0, TOP + 4.1, 3.8, RUST, name="tailstock")
    P.tube(m, T, (2.2, y, z), (3.9, y, z), 0.42, STEEL, 10, "quill")
    P.tube(m, T, (6.0, y, z), (6.5, y, z), 0.95, IRON, 12, "handwheel")
    P.tube(m, T, (-2.9, y, z), (2.2, y, z), 0.5, MAPLE, 10, "blank")
    for x0, x1, r in ((-2.4, -1.6, 0.95), (-1.6, -0.6, 1.4), (-0.6, 0.6, 1.62), (0.6, 1.3, 1.3), (1.3, 1.8, 0.85)):
        P.tube(m, T, (x0, y, z), (x1, y, z), r, MAPLE, 14, "knob")
    m.box(T, -2.6, TOP + 2.7, 0.5, 2.2, TOP + 3.1, 0.9, IRON, name="rest")
    m.box(T, -0.4, TOP + 0.8, 0.6, 0.2, TOP + 2.7, 1.2, IRON, name="rest_post")
    round_lamp(m, -5.7, TOP + 3.9, 1.1, 0.5, on)
    # a wheel on a stand, and what's to go on it
    steering_wheel(m, (-2.6, TOP + 3.0, -3.4), 3.5, 48)
    m.rod(T, (-2.6, TOP + 0.3, -1.8), (-2.6, TOP + 2.5, -2.9), 0.5, IRON, "stand")
    m.box(T, -4.0, TOP + 0.14, -3.0, -1.2, TOP + 0.5, -0.6, IRON, name="stand_foot")
    for i, c in enumerate(((230, 226, 214), (206, 40, 38), (40, 98, 200))):
        spool(m, 3.0 + i * 1.7, TOP + 0.14, -1.4 - 0.3 * (i % 2), c, "thread%d" % i)
    P.tube(m, T, (2.4, TOP + 0.9, -4.4), (6.6, TOP + 0.9, -4.4), 0.76, TAN, 12, "roll")
    m.box(T, 3.0, TOP + 0.14, -7.0, 6.0, TOP + 0.3, -5.6, BLACK, name="piece")
    m.rod(T, (3.4, TOP + 0.4, -6.6), (5.4, TOP + 0.4, -6.0), 0.1, STEEL, "needle")
    # shavings
    for i in range(12):
        x, q = -6.6 + (i * 37 % 100) / 100 * 8.0, -0.4 + (i * 53 % 100) / 100 * 1.6
        m.box(T, x, TOP + 0.14, q, x + 0.5, TOP + 0.28, q + 0.22, MAPLE, rot=(0, 47 * i, 0), pivot=(x, TOP, q), name="shaving")
    return m


def carving_bench():
    return bench("carving_bench", "Carving Bench", False)


def carving_bench_lit():
    return bench("carving_bench_lit", "Carving Bench, Lit", True)


MODELS = {f.__name__: f for f in (carving_bench, carving_bench_lit)}
