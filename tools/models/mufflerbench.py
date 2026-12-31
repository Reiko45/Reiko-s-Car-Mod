"""The Muffler Bench, where people punch, pack and roll shut mufflers of their own: a can on two rollers with a third leaning on its end, a little punch press
with a pipe going through it, rolls of packing and a finished one along the back, and a mallet; and a lit one, for while somebody's at it."""
import math

import mats as M
import parts as P
from blockkit import Block, T
from glassbench import DARK_OAK, IRON, OAK, RUBBER, STEEL, TOP, pegs, table

MAROON = M.coat((142, 38, 40), 0.6)
YELLOW = M.coat((226, 170, 40), 0.6)
GRAPHITE = M.coat((62, 66, 76), 0.6)
CAN = M.brushed((186, 190, 198))
RAW = M.brushed((168, 172, 180))
BLUED = M.brushed((112, 116, 170))
STRAW = M.brushed((196, 164, 108))
PINK = M.flat((233, 172, 186), 0.16)
FLEECE = M.flat((238, 232, 216), 0.14)
HOLE = M.flat((24, 25, 29))
HANDLE = M.flat((168, 122, 72), 0.1)


def roll(m, x, y, z, r, half, fluff, name):
    """A roll of packing, end on: what's wound up in it shows as rings."""
    P.tube(m, T, (x, y, z - half), (x, y, z + half), r, fluff, 14, name)
    for i, k in enumerate((0.74, 0.46)):
        P.roundel(m, T, (x, y, z - half - 0.02 - i * 0.02), 2, -1, r * k, fluff if i else M.flat((206, 142, 158) if fluff is PINK else (214, 206, 188), 0.1), name + "_wind%d" % i)
    P.roundel(m, T, (x, y, z - half - 0.07), 2, -1, r * 0.2, HOLE, name + "_core")


def bench(id, title, on):
    m = Block(id, title)
    table(m, MAROON, OAK, RUBBER)
    # along the back: packing on a peg, pipe with holes in it, and one that's finished
    m.box(T, -7.8, TOP, 6.6, 7.8, 23.4, 7.4, {"*": DARK_OAK, "north": pegs()}, name="pegboard")
    m.box(T, -8.0, 23.4, 6.2, 8.0, 24.2, 7.8, DARK_OAK, name="rail")
    roll(m, -5.6, 20.9, 5.2, 1.9, 1.3, PINK, "roll")
    roll(m, -1.7, 21.3, 5.4, 1.45, 1.1, FLEECE, "fleece")
    P.tube(m, T, (0.7, 22.2, 5.9), (7.3, 22.2, 5.9), 0.62, RAW, 12, "core")
    for i in range(8):
        P.roundel(m, T, (1.2 + i * 0.8, 22.2, 5.9 - 0.61), 2, -1, 0.2, HOLE, "core_hole")
    P.tube(m, T, (1.4, 19.5, 5.4), (6.6, 19.5, 5.4), 1.25, BLUED, 14, "finished", None)
    for x in (1.4, 6.3):
        P.tube(m, T, (x, 19.5, 5.4), (x + 0.3, 19.5, 5.4), 1.4, M.chrome, 14, "finished_end")
    for a, b, coat in ((0.6, 1.4, STRAW), (6.6, 7.4, RAW)):
        P.tube(m, T, (a, 19.5, 5.4), (b, 19.5, 5.4), 0.5, coat, 10, "finished_neck")
    for x in (0.9, 7.0):
        m.box(T, x - 0.2, 21.2, 5.2, x + 0.2, 21.5, 6.6, IRON, name="hook", share="hook")
    for x in (2.6, 5.4):
        m.box(T, x - 0.25, 17.9, 4.2, x + 0.25, 18.2, 6.6, IRON, name="cradle", share="cradle")
    # the can on its rollers, and the seaming wheel that leans on its end
    for z in (-2.7, 0.5):
        P.tube(m, T, (-7.2, TOP + 0.95, z), (-0.6, TOP + 0.95, z), 0.6, GRAPHITE, 12, "roller")
        for x in (-7.3, -0.6):
            m.box(T, x - 0.25, TOP + 0.14, z - 0.7, x + 0.25, TOP + 1.7, z + 0.7, YELLOW, name="bearing")
    y, z = TOP + 3.5, -1.1
    P.tube(m, T, (-6.8, y, z), (-1.6, y, z), 2.2, CAN, 18, "can", None)
    P.tube(m, T, (-1.9, y, z), (-1.5, y, z), 2.42, M.chrome, 18, "seam")
    P.tube(m, T, (-7.0, y, z), (-6.7, y, z), 2.42, M.chrome, 18, "seam_far")
    P.tube(m, T, (-1.5, y, z), (-0.5, y, z), 0.8, RAW, 12, "neck")
    P.roundel(m, T, (-0.48, y, z), 0, 1, 0.62, HOLE, "neck_hole")
    m.box(T, -0.4, TOP + 0.14, 1.6, 0.6, TOP + 6.6, 2.6, GRAPHITE, name="arm_post")
    dip = 0.0 if on else 1.1
    m.rod(T, (0.1, TOP + 6.2, 2.1), (-1.7, y + 3.0 + dip, z + 0.2), 0.42, YELLOW, "arm")
    P.tube(m, T, (-2.1, y + 2.95 + dip, z), (-1.4, y + 2.95 + dip, z), 0.62, M.chrome, 14, "wheel")
    # the punch: a frame like a C, the ram in it, and a pipe that goes in under that
    m.box(T, 2.2, TOP + 0.14, -1.4, 6.6, TOP + 1.0, 3.4, GRAPHITE, name="press_foot")
    m.box(T, 3.0, TOP + 1.0, 1.4, 5.8, TOP + 8.4, 3.2, MAROON, name="press_back")
    m.box(T, 3.0, TOP + 6.4, -1.0, 5.8, TOP + 8.4, 1.4, MAROON, name="press_head")
    low = 1.0 if on else 0.0
    P.tube(m, T, (4.4, TOP + 4.6 - low, 0.0), (4.4, TOP + 6.4, 0.0), 0.62, M.chrome, 12, "ram")
    P.tube(m, T, (4.4, TOP + 3.7 - low, 0.0), (4.4, TOP + 4.6 - low, 0.0), 0.26, IRON, 8, "punch")
    P.tube(m, T, (0.9, TOP + 2.0, 0.0), (7.8, TOP + 2.0, 0.0), 0.72, RAW, 12, "work")
    for i in range(4):
        P.roundel(m, T, (5.3 + i * 0.7, TOP + 2.73, 0.0), 1, 1, 0.22, HOLE, "work_hole")
    for x in (2.6, 6.2):
        m.box(T, x - 0.3, TOP + 1.0, -0.8, x + 0.3, TOP + 1.5, 0.8, IRON, name="vee")
    P.tube(m, T, (6.1, TOP + 7.4, 0.4), (6.5, TOP + 7.4, 0.4), 0.9, YELLOW, 14, "wheel_hub")
    for i in range(3):
        a = math.radians(90 + 120 * i + (50 if on else 0))
        m.rod(T, (6.3, TOP + 7.4, 0.4), (6.3, TOP + 7.4 + 2.1 * math.sin(a), 0.4 + 2.1 * math.cos(a)), 0.16, M.chrome, "spoke")
        P.tube(m, T, (6.1, TOP + 7.4 + 2.1 * math.sin(a), 0.4 + 2.1 * math.cos(a)), (6.8, TOP + 7.4 + 2.1 * math.sin(a), 0.4 + 2.1 * math.cos(a)), 0.3, RUBBER, 8, "knob")
    # the slugs it's punched out, a wad of packing, and the mallet
    for i, (x, zz) in enumerate(((3.4, -3.4), (4.2, -2.6), (5.0, -3.6), (3.9, -4.4), (5.6, -2.7), (4.7, -4.9))):
        P.tube(m, T, (x, TOP + 0.14, zz), (x, TOP + 0.24, zz), 0.24, M.chrome, 8, "slug", "slug")
    m.box(T, 5.9, TOP + 0.14, -6.4, 7.6, TOP + 0.9, -4.6, PINK, rot=(0, 22, 0), pivot=(6.7, TOP, -5.5), name="wad")
    m.rod(T, (-6.4, TOP + 0.6, -6.2), (0.2, TOP + 0.6, -5.4), 0.3, HANDLE, "mallet_handle")
    P.tube(m, T, (0.7, TOP + 0.85, -6.9), (0.7, TOP + 0.85, -3.9), 0.82, HANDLE, 12, "mallet_head")
    for z in (-6.95, -4.15):
        P.tube(m, T, (0.7, TOP + 0.85, z), (0.7, TOP + 0.85, z + 0.3), 0.9, IRON, 12, "mallet_band")
    # a gauge on the arm's post, and a lamp over the punch
    P.roundel(m, "lights" if on else T, (0.1, TOP + 5.2, 1.58), 2, -1, 0.42, M.flat((244, 244, 240)), "gauge")
    m.box("lights" if on else T, 3.6, TOP + 6.2, -0.7, 4.0, TOP + 6.4, 0.5, M.flat((255, 236, 180)) if on else M.flat((196, 190, 170)), name="lamp")
    if on:
        for i, (dx, dy, dz) in enumerate(((0.9, 0.5, -0.7), (-0.8, 0.9, -0.6), (0.6, 1.2, -1.0), (-0.3, 0.3, -1.1))):
            m.box("lights", 4.4 + dx, TOP + 2.6 + dy, dz, 4.62 + dx, TOP + 2.82 + dy, dz + 0.22, M.flat((255, 196, 84)), name="spark")
        for i, (dx, dy, dz) in enumerate(((0.4, 0.5, 0.6), (0.6, -0.2, -0.7), (0.3, 1.0, -0.3))):
            m.box("lights", -1.6 + dx, y + 2.4 + dy, z + dz, -1.38 + dx, y + 2.62 + dy, z + dz + 0.22, M.flat((255, 196, 84)), name="spark")
    return m


def muffler_bench():
    return bench("muffler_bench", "Muffler Bench", False)


def muffler_bench_lit():
    return bench("muffler_bench_lit", "Muffler Bench, Lit", True)


MODELS = {f.__name__: f for f in (muffler_bench, muffler_bench_lit)}
