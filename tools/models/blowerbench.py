"""A Blower Bench: a cabinet with a long cutter on it that follows a rotor's twist round from one end to the other, two bearing blocks to lay a pair in and turn
them by hand under a gauge, and a board with pulleys and a belt to hang on it."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import STEEL, Block, T, cab, face
from machining import CREAM, IRON, WAYS, handwheel, readout
from tuning import dial

RED = M.coat((150, 40, 36), 0.6)
ALU = M.brushed((196, 200, 207), edged=False)
DARK = M.brushed((112, 118, 128), edged=False)
BOARD = M.flat((182, 146, 100), 0.08)
RUBBER = M.flat((30, 31, 34), 0.05)
LOBES = 3


def rotor(m, x0, x1, y, z, r, mat, twist=100.0, turn=0.0, cuts=6, name="rotor"):
    """A rotor on its shaft along x: three lobes that go round by `twist` degrees from one end to the other."""
    n = LOBES * 4
    out = [r * (0.68 + 0.32 * math.cos(2 * math.pi * k / 4)) for k in range(4)]

    def ends(at):
        a0 = math.radians(turn + twist * at)
        return [np.array((x0 + (x1 - x0) * at, y + math.cos(a0 + 2 * math.pi * k / n) * out[k % 4], z + math.sin(a0 + 2 * math.pi * k / n) * out[k % 4])) for k in range(n)]

    rings = [ends(i / cuts) for i in range(cuts + 1)]
    for a, b in zip(rings, rings[1:]):
        for k in range(n):
            j = (k + 1) % n
            pts = [a[k], a[j], b[j], b[k]]
            mid = sum(pts) / 4
            m.panel(T, pts, mat, out=mid - np.array((mid[0], y, z)), name=name)
    for ring, x, s in ((rings[0], x0, -1), (rings[-1], x1, 1)):
        hub = np.array((x, y, z))
        for k in range(0, n, 4):  # a lobe at a time, and the middle between them
            m.panel(T, [ring[(k - 2) % n], ring[(k - 1) % n], ring[k], ring[k + 1], ring[(k + 2) % n], hub], mat, out=(s, 0, 0), name=name + "_end")


def pulley(m, x, y, z, r, mat, name="pulley"):
    """One that hangs on the board, with its grooves showing round the edge."""
    P.tube(m, T, (x, y, z), (x, y, z + 0.9), r, mat, 18, name)
    P.roundel(m, T, (x, y, z), 2, -1, r, mat, name + "_face")
    P.tube(m, T, (x, y, z - 0.25), (x, y, z), r * 0.42, M.chrome, 12, name + "_hub")
    P.roundel(m, T, (x, y, z - 0.25), 2, -1, r * 0.42, M.chrome, name + "_nut")
    P.roundel(m, T, (x, y, z - 0.27), 2, -1, r * 0.16, M.black, name + "_hole")


def blower_bench():
    m = Block("blower_bench", "Blower Bench")
    # a cabinet with a door, three drawers and a steel top with an edge round it
    cab(m, -7.2, 7.2, 0.0, 0.9, -7.0, 7.4, 0.8, M.black, top=False, name="plinth")
    cab(m, -7.4, 7.4, 0.9, 7.4, -7.2, 7.6, 0.9, RED, top=RED, name="cabinet")
    cab(m, -7.46, 7.46, 6.3, 6.7, -7.26, 7.66, 0.92, CREAM, top=False, name="cabinet_stripe")
    m.box(T, -6.6, 1.4, -7.45, -0.4, 5.9, -7.15, RED, name="door")
    m.box(T, -1.4, 2.9, -7.75, -1.0, 4.5, -7.4, M.chrome, name="door_handle")
    for y in (1.4, 2.95, 4.5):
        m.box(T, 0.5, y, -7.45, 6.6, y + 1.35, -7.15, RED, name="drawer")
        m.box(T, 2.5, y + 0.5, -7.8, 4.6, y + 0.85, -7.4, M.chrome, name="drawer_pull")
    m.box(T, -7.8, 7.4, -7.6, 7.8, 8.2, 7.8, STEEL, name="top", split=16)
    m.box(T, -7.8, 8.2, 7.3, 7.8, 8.8, 7.8, STEEL, name="top_edge", split=16)
    # the cutter: a rotor between its two ends, and a head on ways that comes along over it
    m.box(T, -7.4, 8.2, -6.6, -4.9, 11.8, -2.6, RED, name="headstock")
    m.box(T, -7.44, 11.0, -6.64, -4.86, 11.3, -2.56, CREAM, name="headstock_stripe")
    P.tube(m, T, (-4.9, 10.2, -4.6), (-4.2, 10.2, -4.6), 0.9, M.chrome, 12, "chuck")
    P.roundel(m, T, (-4.18, 10.2, -4.6), 0, 1, 0.9, M.chrome, "chuck_face")
    P.tube(m, T, (-4.2, 10.2, -4.6), (4.6, 10.2, -4.6), 0.42, M.chrome, 8, "cut_shaft")
    rotor(m, -3.2, 3.6, 10.2, -4.6, 1.5, ALU, 130.0, 20.0, 7, "cut_rotor")
    m.box(T, 4.6, 8.2, -5.6, 6.6, 11.0, -3.6, IRON, name="tailstock")
    handwheel(m, (6.6, 10.2, -4.6), 0.9, 0, 1, 25)
    for z in (-2.3, -1.3):
        m.box(T, -4.9, 8.2, z - 0.25, 6.6, 8.7, z + 0.25, WAYS, name="way")
    m.box(T, -0.4, 8.7, -2.8, 2.0, 12.9, -0.9, IRON, name="column")
    m.box(T, -0.2, 12.0, -5.5, 1.8, 13.4, -2.4, RED, name="cutter_head")
    m.rod(T, (0.8, 12.0, -4.6), (0.8, 11.75, -4.6), 0.4, M.gold, "cutter")
    for i, (x, z) in enumerate(((-2.4, -6.6), (-1.0, -7.0), (1.4, -6.5), (3.0, -6.9))):
        with m.placed((0, i * 53, 0), (x, 8.2, z)):
            m.box(T, x - 0.4, 8.2, z - 0.08, x + 0.4, 8.42, z + 0.08, M.chrome, name="chip")
    # the pair that's being fitted, in two bearing blocks, with a gauge over them
    for x in (-6.0, 1.6):
        m.box(T, x - 0.5, 8.2, 0.4, x + 0.5, 10.6, 5.6, IRON, name="bearing_block")
        for z in (1.9, 4.1):
            P.tube(m, T, (x - 0.62, 10.2, z), (x + 0.62, 10.2, z), 0.85, M.gold, 12, "bearing")
    for z, turn, twist in ((1.9, 0.0, 70.0), (4.1, 60.0, -70.0)):
        P.tube(m, T, (-6.9, 10.2, z), (2.6, 10.2, z), 0.36, M.chrome, 8, "fit_shaft")
        rotor(m, -5.1, 0.7, 10.2, z, 1.42, DARK if z > 3 else ALU, twist, turn, 6, "fit_rotor%.0f" % z)
    m.rod(T, (3.5, 8.2, 3.0), (3.5, 13.0, 3.0), 0.2, M.chrome, "gauge_post")
    m.rod(T, (3.5, 12.7, 3.0), (-1.4, 12.7, 3.0), 0.16, M.chrome, "gauge_arm")
    m.rod(T, (-1.4, 12.7, 2.9), (-1.4, 11.2, 2.9), 0.1, M.chrome, "gauge_foot")
    P.tube(m, T, (-1.4, 12.9, 2.3), (-1.4, 12.9, 3.2), 1.05, M.black, 16, "dial_case")
    face(m, -2.35, -0.45, 11.95, 13.85, 2.27, dial((-1.4, 12.9), -30), "trim", "dial", ao=0)
    # a board behind it all, with pulleys and a belt on it, and what the gap comes to
    m.box(T, -7.4, 8.8, 6.6, 7.4, 15.9, 7.2, BOARD, name="board")
    for y in (8.8, 15.5):
        m.box(T, -7.5, y, 6.5, 7.5, y + 0.4, 7.3, RED, name="board_edge")
    for x, r, mat in ((-5.6, 1.5, DARK), (-2.5, 1.15, ALU)):
        pulley(m, x, 13.8 if x < -4 else 14.1, 5.7, r, mat, "pulley%.0f" % (r * 10))
    pulley(m, 5.0, 11.0, 5.7, 2.0, M.gold, "pulley_big")
    belt = [(1.0, 14.9), (3.0, 14.9), (3.5, 14.4), (3.4, 13.7), (1.6, 10.9), (1.0, 10.6), (0.4, 10.9), (0.4, 14.3)]
    for k, (a, b) in enumerate(zip(belt, belt[1:] + belt[:1])):
        m.rod(T, (*a, 6.1), (*b, 6.1), 0.2, RUBBER, "belt")
    readout(m, 5.6, 13.25, 6.0, (("8", (110, 220, 140)),), 2.2)
    return m


MODELS = {"blower_bench": blower_bench}
