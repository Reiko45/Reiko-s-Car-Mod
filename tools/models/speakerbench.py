"""The Speaker Bench, where people build boxes of speakers for their trunks: a box on it with one speaker in and a hole for the other, more speakers hung up behind it, a
jigsaw, glue, and a meter to tune it by; and a lit one, for while somebody's at it."""
import math

import mats as M
import parts as P
from blockkit import Block, T
from glassbench import BRASS, DARK_OAK, IRON, OAK, RUBBER, STEEL, TOP, pegs, round_lamp, table

PLUM = M.coat((86, 52, 104), 0.6)
CARPET = M.cloth((58, 60, 66), (46, 48, 53), 0.5)
BIRCH = M.wood((222, 198, 150))
BLACK = M.flat((27, 28, 31), 0.05)
SOFT = M.flat((40, 42, 47), 0.12)
PAPER = M.flat((74, 77, 84), 0.10)
CREAM = M.flat((232, 224, 200), 0.05)
RED = M.flat((196, 42, 36), 0.05)
YELLOW = M.flat((238, 180, 40), 0.05)
TEAL = M.flat((36, 128, 138), 0.05)
COPPER = M.flat((198, 112, 62), 0.05)


def bowl(m, c, z0, r0, z1, r1, mat, name, n=20):
    """A ring that goes in from r0 at z0 to r1 at z1, seen from inside: from -z."""
    for i in range(n):
        a, b = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n
        at = [(c[0] + r * math.cos(t), c[1] + r * math.sin(t), c[2] + z) for r, z, t in ((r0, z0, a), (r0, z0, b), (r1, z1, b), (r1, z1, a))]
        m.panel(T, at, mat, out=(-0.2 * math.cos((a + b) / 2), -0.2 * math.sin((a + b) / 2), -1.0), name=name)


def woofer(m, x, y, z, r, name, cone=PAPER, cap=BLACK, ring=M.chrome):
    """One that looks out over the bench, toward -z."""
    P.lathe(m, T, (x, y, z), [(0.0, r), (-0.34, r), (-0.34, r * 0.88)], 20, ring, name + "_ring")
    P.lathe(m, T, (x, y, z), [(-0.3, r * 0.88), (-0.52, r * 0.8)], 20, SOFT, name + "_roll")
    bowl(m, (x, y, z), -0.52, r * 0.8, -0.3, r * 0.71, SOFT, name + "_roll_in")
    bowl(m, (x, y, z), -0.3, r * 0.71, 0.2, r * 0.3, cone, name + "_cone")
    P.lathe(m, T, (x, y, z), [(0.2, r * 0.33), (-0.02, r * 0.22), (-0.1, 0.0)], 16, cap, name + "_cap")


def meter(m, x, y, z, on):
    """A needle on a dial, in a box with a handle: it's what a port's note is read off."""
    m.box(T, x, y, z, x + 3.4, y + 3.0, z + 1.7, YELLOW, name="meter")
    m.box(T, x + 0.3, y + 1.1, z - 0.08, x + 3.1, y + 2.7, z, M.flat((255, 246, 214) if on else (206, 200, 180), 0.02), name="meter_dial")
    turn = math.radians(6 if on else -44)
    m.rod(T, (x + 1.7, y + 1.2, z - 0.14), (x + 1.7 + 1.3 * math.sin(turn), y + 1.2 + 1.3 * math.cos(turn), z - 0.14), 0.06, RED, "needle")
    for i in range(3):
        P.tube(m, T, (x + 0.8 + i * 0.9, y + 0.55, z), (x + 0.8 + i * 0.9, y + 0.55, z - 0.24), 0.26, BLACK, 8, "knob%d" % i)


def jigsaw(m, x, y, z):
    m.box(T, x, y + 0.7, z, x + 1.5, y + 1.0, z + 3.8, STEEL, name="saw_foot")
    m.box(T, x + 0.1, y + 1.0, z + 0.5, x + 1.4, y + 2.4, z + 3.9, TEAL, name="saw_body")
    m.box(T, x + 0.3, y + 3.0, z + 1.0, x + 1.2, y + 3.6, z + 4.0, BLACK, name="saw_grip")
    m.box(T, x + 0.35, y + 2.4, z + 0.9, x + 1.15, y + 3.1, z + 1.6, TEAL, name="saw_neck")
    m.box(T, x + 0.35, y + 2.4, z + 3.2, x + 1.15, y + 3.1, z + 3.9, TEAL, name="saw_heel")
    m.box(T, x + 0.7, y - 0.1, z + 0.35, x + 0.8, y + 0.8, z + 0.7, STEEL, name="blade")


def bench(id, title, on):
    m = Block(id, title)
    table(m, PLUM, OAK, RUBBER)
    m.box(T, -7.8, TOP, 6.6, 7.8, 25.4, 7.4, {"*": DARK_OAK, "north": pegs()}, name="pegboard")
    m.box(T, -8.0, 25.4, 6.2, 8.0, 26.2, 7.8, DARK_OAK, name="rail")
    # speakers hung up, biggest first
    woofer(m, -4.9, 22.1, 6.5, 2.5, "big", cone=PAPER)
    woofer(m, 0.0, 22.6, 6.5, 1.9, "middling", cone=COPPER, cap=COPPER)
    woofer(m, 3.6, 23.2, 6.5, 1.3, "small", cone=CREAM, cap=BLACK)
    woofer(m, 6.2, 23.5, 6.5, 0.9, "least", cone=BLACK, cap=STEEL)
    # the box: a carpeted one, with one speaker in, a hole for another, and its port in the middle
    x0, x1, y0, y1, z0, z1 = -7.0, 3.2, TOP + 0.14, TOP + 5.4, 0.6, 5.6
    m.box(T, x0, y0, z0 + 0.4, x1, y1, z1, CARPET, name="box")
    m.box(T, x0, y0, z0, x1, y1, z0 + 0.4, BIRCH, name="front")
    cy = (y0 + y1) / 2
    woofer(m, -4.4, cy, z0, 2.1, "fitted", cone=PAPER, cap=STEEL)
    P.roundel(m, T, (0.75, cy, z0 - 0.03), 2, -1, 1.9, M.flat((20, 17, 15), 0.03), "hole")
    P.lathe(m, T, (0.75, cy, z0), [(-0.05, 1.98), (-0.05, 1.86)], 20, M.wood((176, 146, 98)), "sawn")
    P.lathe(m, T, (-1.75, cy + 1.3, z0), [(0.0, 0.62), (-0.16, 0.56), (-0.05, 0.42)], 14, BLACK, "port")
    P.roundel(m, T, (-1.75, cy + 1.3, z0 - 0.04), 2, -1, 0.44, M.flat((8, 8, 9), 0.0), "port_hole")
    for x in (x0, x1 - 0.8):  # corners
        for y in (y0, y1 - 0.8):
            m.box(T, x - 0.08, y - 0.02, z0 - 0.08, x + 0.88, y + 0.84, z0 + 0.7, M.chrome, name="corner")
    # the disc that came out of it, leaning on the front
    with m.placed((-22, 0, 0), (1.0, TOP + 0.14, -1.2)):
        P.tube(m, T, (1.0, TOP + 1.95, -1.2), (1.0, TOP + 1.95, -0.8), 1.8, BIRCH, 18, "disc")
    meter(m, 4.1, TOP + 0.14, 2.2, on)
    m.rod(T, (4.6, TOP + 0.5, 2.1), (3.2, TOP + 0.3, 0.2), 0.12, RED, "lead")
    m.rod(T, (6.6, TOP + 0.5, 2.1), (5.6, TOP + 0.3, 0.0), 0.12, BLACK, "lead")
    jigsaw(m, -6.4, TOP + 0.14, -6.2)
    # glue, screws, and a length of port
    P.tube(m, T, (6.0, TOP + 0.14, -1.6), (6.0, TOP + 2.7, -1.6), 0.72, CREAM, 12, "glue")
    P.tube(m, T, (6.0, TOP + 0.7, -1.6), (6.0, TOP + 1.8, -1.6), 0.76, TEAL, 12, "glue_label")
    P.tube(m, T, (6.0, TOP + 2.7, -1.6), (6.0, TOP + 3.9, -1.6), 0.24, RED, 8, "glue_tip")
    with m.placed((0, 17, 0), (-1.4, TOP, -4.6)):
        P.tube(m, T, (-3.4, TOP + 0.95, -4.6), (0.6, TOP + 0.95, -4.6), 0.8, BLACK, 14, "pipe")
    for i in range(9):
        x, z = 2.4 + (i * 37 % 100) / 100 * 3.8, -6.8 + (i * 53 % 100) / 100 * 2.4
        m.rod(T, (x, TOP + 0.26, z), (x + 0.7 * math.cos(i), TOP + 0.26, z + 0.7 * math.sin(i)), 0.09, BRASS, "screw%d" % i)
    for i in range(12):  # sawdust
        x, z = -5.4 + (i * 41 % 100) / 100 * 5.4, -2.6 + (i * 59 % 100) / 100 * 1.6
        m.box(T, x, TOP + 0.14, z, x + 0.36, TOP + 0.24, z + 0.3, BIRCH, rot=(0, 47 * i, 0), pivot=(x, TOP, z), name="dust")
    round_lamp(m, 5.9, TOP + 6.9, 6.0, 0.8, on)
    return m


def speaker_bench():
    return bench("speaker_bench", "Speaker Bench", False)


def speaker_bench_lit():
    return bench("speaker_bench_lit", "Speaker Bench, Lit", True)


MODELS = {f.__name__: f for f in (speaker_bench, speaker_bench_lit)}
