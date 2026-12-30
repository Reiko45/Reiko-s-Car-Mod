"""A Turbo Bench: a cabinet with a little lathe on it for cutting a turbo's wheels down to size, two knife edges to roll one on till it stops with its heavy
side down, and a grinder to do something about that."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import STEEL, Block, T, cab, face
from machining import CREAM, IRON, WAYS, handwheel, readout
from tuning import dial

BLUE = M.coat((52, 84, 128), 0.6)
ALU = M.brushed((196, 200, 207), edged=False)
BOARD = M.flat((182, 146, 100), 0.08)


def wheel(m, c, r, ax, d, mat, blades=9, name="wheel"):
    """A compressor wheel on a shaft along `ax`, with its nose to `d`: a cone of blades on a round back."""
    i, j = [k for k in range(3) if k != ax]

    def at(a, out, up):
        p = list(c)
        p[i] += math.cos(a) * out
        p[j] += math.sin(a) * out
        p[ax] += d * up
        return np.array(p)

    deep = r * 0.95
    back, front = list(c), list(c)
    back[ax] -= d * 0.18
    front[ax] += d * 0.1
    P.tube(m, T, tuple(back), tuple(front), r, mat, 18, name + "_back")
    P.roundel(m, T, tuple(front), ax, d, r, mat, name + "_face")
    P.roundel(m, T, tuple(back), ax, -d, r, mat, name + "_under")
    nose = list(c)
    nose[ax] += d * (deep + 0.1)
    P.tube(m, T, tuple(c), tuple(nose), r * 0.24, mat, 8, name + "_hub")
    P.roundel(m, T, tuple(nose), ax, d, r * 0.24, mat, name + "_nose")
    for k in range(blades):
        a = 2 * math.pi * k / blades
        pts = [at(a, r * 0.2, 0.1), at(a, r * 0.98, 0.1), at(a + 0.55, r * 0.70, deep), at(a + 0.55, r * 0.2, deep)]
        out = np.cross(pts[2] - pts[0], pts[3] - pts[1])
        for w in (1, -1):
            m.panel(T, pts if w > 0 else pts[::-1], mat, out=out * w, name=name + "_blade")


def turbo_bench():
    m = Block("turbo_bench", "Turbo Bench")
    # a cabinet with two drawers and a door, and a steel top with an edge round it
    cab(m, -7.2, 7.2, 0.0, 0.9, -7.0, 7.4, 0.8, M.black, top=False, name="plinth")
    cab(m, -7.4, 7.4, 0.9, 7.4, -7.2, 7.6, 0.9, BLUE, top=BLUE, name="cabinet")
    cab(m, -7.46, 7.46, 6.3, 6.7, -7.26, 7.66, 0.92, CREAM, top=False, name="cabinet_stripe")
    for y in (1.4, 3.8):
        m.box(T, -6.6, y, -7.45, -0.5, y + 2.1, -7.15, BLUE, name="drawer")
        m.box(T, -4.6, y + 0.9, -7.8, -2.5, y + 1.3, -7.4, M.chrome, name="drawer_pull")
    m.box(T, 0.4, 1.4, -7.45, 6.6, 5.9, -7.15, BLUE, name="door")
    m.box(T, 1.0, 2.9, -7.75, 1.4, 4.5, -7.4, M.chrome, name="door_handle")
    m.box(T, -7.8, 7.4, -7.6, 7.8, 8.2, 7.8, STEEL, name="top", split=16)
    m.box(T, -7.8, 8.2, 7.3, 7.8, 8.8, 7.8, STEEL, name="top_edge", split=16)
    # the lathe: a headstock, a wheel in its chuck, two ways and the tool that comes along them
    m.box(T, -7.2, 8.2, -4.2, -3.6, 12.6, 0.4, BLUE, name="headstock")
    m.box(T, -7.24, 11.6, -4.24, -3.56, 11.9, 0.44, CREAM, name="headstock_stripe")
    P.tube(m, T, (-3.6, 10.8, -1.9), (-2.7, 10.8, -1.9), 1.35, M.chrome, 14, "chuck")
    P.roundel(m, T, (-2.68, 10.8, -1.9), 0, 1, 1.35, M.chrome, "chuck_face")
    wheel(m, (-2.3, 10.8, -1.9), 1.5, 0, 1, ALU, 8, "cut_wheel")
    for z in (-3.0, -0.8):
        m.box(T, -3.6, 8.2, z - 0.3, 1.0, 8.8, z + 0.3, WAYS, name="way")
    m.box(T, -1.2, 8.8, -3.5, 0.6, 9.6, -0.3, IRON, name="carriage")
    m.box(T, -0.7, 9.6, -4.0, 0.1, 10.9, -3.2, IRON, name="tool_post")
    m.box(T, -1.3, 10.4, -3.7, -0.2, 10.75, -3.45, M.gold, name="tool")
    handwheel(m, (-0.3, 9.2, -4.0), 0.75, 2, -1, 40)
    for i, (x, z) in enumerate(((-2.4, -5.2), (-1.2, -5.9), (0.4, -5.1), (-3.4, -6.2))):
        with m.placed((0, i * 53, 0), (x, 8.2, z)):
            m.box(T, x - 0.4, 8.2, z - 0.08, x + 0.4, 8.42, z + 0.08, M.chrome, name="chip")
    # the knife edges, and a wheel on its shaft lying across them: its heavy side finds its own way down
    for z in (-4.6, 0.2):
        m.box(T, 1.6, 8.2, z - 0.35, 7.2, 8.6, z + 0.35, IRON, name="stand_foot")
        for x in (2.2, 6.6):
            m.rod(T, (x, 8.4, z), (x, 11.5, z), 0.24, IRON, "stand_leg")
        m.box(T, 1.7, 11.4, z - 0.2, 7.1, 11.75, z + 0.2, IRON, name="stand_bar")
        m.box(T, 1.7, 11.75, z - 0.06, 7.1, 12.0, z + 0.06, M.chrome, name="knife_edge")
    P.tube(m, T, (4.4, 12.25, -5.4), (4.4, 12.25, 1.0), 0.25, M.chrome, 10, "balance_shaft")
    P.roundel(m, T, (4.4, 12.25, -5.42), 2, -1, 0.25, M.chrome, "balance_shaft_end")
    wheel(m, (4.4, 12.25, -2.2), 2.7, 2, -1, ALU, 10, "balance_wheel")
    # a board behind it with what goes round them, a dial that says how much it shakes, and the grinder on its hook
    m.box(T, -7.4, 8.8, 6.6, 7.4, 15.9, 7.2, BOARD, name="board")
    for y in (8.8, 15.5):
        m.box(T, -7.5, y, 6.5, 7.5, y + 0.4, 7.3, BLUE, name="board_edge")
    for r, x, mat in ((1.9, -4.9, M.flat((134, 104, 82), 0.1)), (1.6, -0.6, ALU)):
        m.ring(T, (x, 12.6, 5.9), r * 0.42, r, 0.55, 16, mat, 2, "housing", "housing%.1f" % r)
        P.tube(m, T, (x + r * 0.7, 12.6, 5.9), (x + r * 0.7, 12.6 + r * 1.3, 5.9), r * 0.34, mat, 10, "housing_neck")
        P.roundel(m, T, (x + r * 0.7, 12.6 + r * 1.32, 5.9), 1, 1, r * 0.33, M.black, "housing_mouth")
    P.tube(m, T, (3.3, 13.6, 5.7), (3.3, 13.6, 6.6), 1.25, M.black, 18, "dial_case")
    face(m, 2.2, 4.4, 12.5, 14.7, 5.68, dial((3.3, 13.6), -40), "trim", "dial", ao=0)
    readout(m, 3.3, 9.4, 5.4, (("0.4", (110, 220, 140)),), 4.0)
    m.rod(T, (6.5, 14.6, 6.6), (6.5, 14.6, 5.6), 0.12, M.chrome, "hook")
    m.rod(T, (6.5, 14.5, 5.9), (6.5, 11.4, 5.9), 0.42, M.flat((226, 116, 34), 0.05), "grinder")
    m.rod(T, (6.5, 11.4, 5.9), (6.5, 10.3, 5.9), 0.14, M.chrome, "grinder_bit")
    m.rod(T, (6.5, 14.5, 5.9), (7.2, 9.0, 6.2), 0.1, M.rubber, "grinder_lead")
    return m


MODELS = {"turbo_bench": turbo_bench}
