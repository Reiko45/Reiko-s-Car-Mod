"""The Key Bench, where people cut keys and make up fobs for them: a cutting machine with a blank in its vise, rows of blanks on hooks behind it, and a finished key
lying at the front; and a lit one, for while somebody's at it."""
import math

import mats as M
import parts as P
from blockkit import Block, T
from glassbench import BRASS, DARK_OAK, IRON, OAK, RUBBER, STEEL, TOP, pegs, table

TEAL = M.coat((34, 104, 112), 0.6)
GREEN = M.coat((44, 96, 74), 0.55)
GOLD = M.flat((226, 180, 72), 0.05)
COPPER = M.flat((198, 118, 74), 0.05)
BLACK = M.flat((32, 34, 39), 0.08)


def blank(m, x, y, z, mat, name):
    """One hanging by its head from a hook, with its blade down."""
    P.tube(m, T, (x, y, z), (x, y, z + 0.24), 0.62, mat, 10, name)
    m.box(T, x - 0.24, y - 2.7, z + 0.02, x + 0.24, y - 0.5, z + 0.2, mat, name=name + "_blade")
    P.tube(m, T, (x, y + 0.28, z - 0.3), (x, y + 0.28, z + 0.7), 0.1, IRON, 6, "hook")


def key(id, title, on):
    m = Block(id, title)
    table(m, TEAL, OAK, RUBBER)
    lights = "lights" if on else T
    # the board along the back, with three rows of blanks on it
    m.box(T, -7.8, TOP, 6.6, 7.8, 27.4, 7.4, {"*": DARK_OAK, "north": pegs()}, name="pegboard")
    m.box(T, -8.0, 27.4, 6.2, 8.0, 28.2, 7.8, DARK_OAK, name="rail")
    metals = (STEEL, GOLD, COPPER, STEEL, BRASS, BLACK, GOLD, STEEL, COPPER, BRASS)
    for row in range(3):
        for i in range(8):
            if (row, i) not in ((1, 5), (2, 2)):  # (somebody's had those)
                blank(m, -6.3 + i * 1.8, 26.2 - row * 3.9, 6.1, metals[(row * 3 + i) % len(metals)], "blank%d%d" % (row, i))
    # the machine: a heavy foot, a head with a motor in it, and the wheel on its arbor
    m.box(T, -6.2, TOP + 0.14, -2.6, 2.6, TOP + 1.3, 4.4, GREEN, name="foot")
    m.box(T, -5.8, TOP + 1.3, 1.2, -1.4, TOP + 6.2, 4.2, GREEN, name="column")
    P.tube(m, T, (-6.4, TOP + 5.0, 2.7), (0.8, TOP + 5.0, 2.7), 1.7, GREEN, 18, "motor")
    P.tube(m, T, (-6.7, TOP + 5.0, 2.7), (-6.4, TOP + 5.0, 2.7), 1.3, IRON, 18, "motor_cap")
    P.tube(m, T, (0.8, TOP + 5.0, 2.7), (3.2, TOP + 5.0, 2.7), 0.34, STEEL, 10, "arbor")
    P.tube(m, T, (1.5, TOP + 5.0, 2.7), (1.9, TOP + 5.0, 2.7), 1.95, M.brushed((206, 210, 216)), 24, "wheel")
    P.tube(m, T, (1.4, TOP + 5.0, 2.7), (2.0, TOP + 5.0, 2.7), 0.72, IRON, 12, "wheel_hub")
    m.box(T, 1.2, TOP + 5.6, 1.2, 2.2, TOP + 7.2, 4.6, M.flat((222, 84, 40), 0.06), name="guard")
    # the vise under it, on its slide, with a blank held fast in it
    m.box(T, -0.6, TOP + 1.3, 0.8, 4.6, TOP + 1.8, 4.2, STEEL, name="slide")
    m.box(T, 2.2, TOP + 1.8, 1.4, 4.2, TOP + 2.7, 3.9, IRON, name="vise")
    m.box(T, 2.5, TOP + 2.7, 1.9, 3.9, TOP + 3.1, 3.4, IRON, name="vise_jaw")
    m.box(T, 0.2, TOP + 2.5, 2.5, 3.0, TOP + 3.1, 2.9, GOLD, name="cut_blade")
    P.tube(m, T, (4.0, TOP + 2.7, 2.5), (4.0, TOP + 2.7, 2.9), 0.8, GOLD, 12, "cut_head")
    P.tube(m, T, (3.2, TOP + 3.1, 2.6), (3.2, TOP + 4.0, 2.6), 0.2, STEEL, 8, "vise_screw")
    m.box(T, 2.5, TOP + 3.9, 2.45, 3.9, TOP + 4.2, 2.75, BLACK, name="vise_wing")
    # its lever, with a ball on the end
    m.rod(T, (4.4, TOP + 1.7, 1.2), (6.6, TOP + 4.6, -0.9), 0.2, STEEL, "lever")
    P.tube(m, T, (6.35, TOP + 4.9, -1.1), (7.0, TOP + 4.9, -1.1), 0.55, M.flat((206, 44, 38), 0.08), 12, "knob")
    # a switch and a lamp on the foot
    m.box(T, -5.4, TOP + 0.5, -2.8, -3.8, TOP + 1.1, -2.6, BLACK, name="switch")
    P.roundel(m, lights, (-2.9, TOP + 0.8, -2.62), 2, -1, 0.28, M.flat((90, 240, 110) if on else (52, 84, 58), 0.0, edged=False), "power")
    m.rod(T, (-6.6, TOP, 4.8), (-6.6, TOP + 8.8, 4.8), 0.24, IRON, "lamp_post")
    m.rod(T, (-6.6, TOP + 8.8, 4.8), (-1.4, TOP + 9.6, 1.6), 0.22, IRON, "lamp_arm")
    P.tube(m, T, (-1.2, TOP + 9.9, 1.4), (-0.8, TOP + 8.7, 0.9), 1.15, BLACK, 14, "lamp")
    P.tube(m, lights, (-0.82, TOP + 8.74, 0.92), (-0.74, TOP + 8.5, 0.83), 0.92, M.flat((255, 240, 190) if on else (150, 148, 138), 0.0, edged=False), 14, "lamp_glass")
    # what comes off the wheel
    for i in range(9):
        x, z = 0.4 + 2.2 * math.sin(i * 2.4) * 0.6, 0.0 + 1.6 * math.cos(i * 3.1) * 0.6
        m.box(T, x, TOP + 1.3, z, x + 0.26, TOP + 1.38, z + 0.14, GOLD, rot=(0, 37 * i, 0), pivot=(x, TOP, z), name="chip")
    # a finished one at the front: its fob, with three buttons, on a ring
    m.box(T, -5.6, TOP + 0.14, -6.7, -2.0, TOP + 0.8, -4.7, BLACK, name="fob")
    m.box(T, -5.4, TOP + 0.8, -6.5, -2.2, TOP + 0.92, -4.9, M.flat((178, 40, 36), 0.05), name="fob_face")
    for i, c in enumerate(((232, 234, 238), (232, 234, 238), (246, 196, 60))):
        P.tube(m, T, (-4.8 + i * 1.0, TOP + 0.92, -5.7), (-4.8 + i * 1.0, TOP + 1.04, -5.7), 0.36, M.flat(c, 0.0), 10, "button")
    m.box(T, -2.0, TOP + 0.36, -5.95, 1.2, TOP + 0.56, -5.45, STEEL, name="fob_blade")
    for i in range(4):
        m.box(T, -1.5 + i * 0.66, TOP + 0.35, -5.52, -1.2 + i * 0.66, TOP + 0.57, -5.36 + 0.06 * (i % 2), RUBBER, name="fob_cut")
    m.rod(T, (-5.8, TOP + 0.4, -5.7), (-6.9, TOP + 0.4, -5.1), 0.1, STEEL, "ring")
    m.rod(T, (-6.9, TOP + 0.4, -5.1), (-6.9, TOP + 0.4, -6.3), 0.1, STEEL, "ring")
    m.rod(T, (-6.9, TOP + 0.4, -6.3), (-5.8, TOP + 0.4, -5.7), 0.1, STEEL, "ring")
    # a wire brush for the burrs, and a file
    m.box(T, 2.6, TOP + 0.6, -5.2, 6.6, TOP + 1.2, -4.0, M.wood((166, 108, 62)), name="brush")
    m.box(T, 2.8, TOP + 0.14, -5.0, 5.0, TOP + 0.6, -4.2, BRASS, name="bristles")
    P.tube(m, T, (4.6, TOP + 0.44, -6.6), (6.6, TOP + 0.44, -6.6), 0.34, M.wood((190, 132, 78)), 10, "file_grip")
    m.box(T, 1.2, TOP + 0.3, -6.85, 4.6, TOP + 0.56, -6.35, M.brushed((120, 124, 132)), name="file")
    return m


def key_bench():
    return key("key_bench", "Key Bench", False)


def key_bench_lit():
    return key("key_bench_lit", "Key Bench, Lit", True)


MODELS = {f.__name__: f for f in (key_bench, key_bench_lit)}
