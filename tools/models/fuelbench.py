"""A Fuel Bench: a cabinet with a row of glass tubes on it for matching injectors, a boring head over a carburetor's body, and a tub of water to find the holes in a
tank in; with a board of hoses and brass behind."""
import mats as M
import parts as P
from blockkit import STEEL, Block, T, cab, face
from machining import CREAM, IRON, handwheel, readout
from tuning import dial

RED = M.coat((150, 42, 36), 0.6)
BOARD = M.flat((182, 146, 100), 0.08)
ZINC = M.flat((190, 176, 132), 0.07)
BRASS = M.brushed((206, 172, 96), edged=False)
FUEL = M.flat((236, 176, 62), 0.04, edged=False)
GLASSY = M.flat((206, 226, 232), 0.03, edged=False)
WATER = M.flat((74, 134, 176), 0.06, edged=False)
ALU = M.brushed((196, 200, 207), edged=False)


def fuel_bench():
    m = Block("fuel_bench", "Fuel Bench")
    cab(m, -7.2, 7.2, 0.0, 0.9, -7.0, 7.4, 0.8, M.black, top=False, name="plinth")
    cab(m, -7.4, 7.4, 0.9, 7.4, -7.2, 7.6, 0.9, RED, top=RED, name="cabinet")
    cab(m, -7.46, 7.46, 6.3, 6.7, -7.26, 7.66, 0.92, CREAM, top=False, name="cabinet_stripe")
    for s in (-1, 1):
        a, b = sorted((s * 0.3, s * 6.7))
        m.box(T, a, 1.4, -7.45, b, 5.9, -7.15, RED, name="door%d" % s)
        a, b = sorted((s * 0.9, s * 1.3))
        m.box(T, a, 2.9, -7.75, b, 4.5, -7.4, M.chrome, name="door_handle%d" % s)
    m.box(T, -7.8, 7.4, -7.6, 7.8, 8.2, 7.8, STEEL, name="top", split=16)
    m.box(T, -7.8, 8.2, 7.3, 7.8, 8.8, 7.8, STEEL, name="top_edge", split=16)

    # the tubes: what each injector's sprayed stands in one, and they're none of them level yet
    m.box(T, -7.3, 8.2, 1.2, 1.3, 8.9, 4.0, IRON, name="tester_foot")
    for x in (-7.1, 1.1):
        m.rod(T, (x, 8.6, 2.6), (x, 15.0, 2.6), 0.22, M.chrome, "tester_post")
    m.box(T, -7.3, 14.6, 2.1, 1.3, 15.3, 3.1, RED, name="tester_rail")
    m.box(T, -7.3, 12.5, 2.0, 1.3, 12.9, 3.2, IRON, name="tester_bar")
    for i, level in enumerate((1.9, 2.4, 1.5, 2.1)):
        x = -5.9 + i * 1.95
        P.tube(m, T, (x, 8.9, 2.6), (x, 8.9 + level, 2.6), 0.62, FUEL, 10, "tube_fuel", "fbfuel%d" % i)
        P.roundel(m, T, (x, 8.9 + level, 2.6), 1, 1, 0.62, FUEL, "tube_fuel")
        P.tube(m, T, (x, 8.9 + level, 2.6), (x, 12.4, 2.6), 0.66, GLASSY, 10, "tube_glass", "fbglass%d" % i)
        m.rod(T, (x, 12.3, 2.6), (x, 12.9, 2.6), 0.16, M.chrome, "injector_nose")
        P.tube(m, T, (x, 12.9, 2.6), (x, 14.1, 2.6), 0.42, M.flat((58, 132, 78), 0.04), 8, "injector", "fbinj")
        m.box(T, x - 0.3, 13.3, 1.7, x + 0.3, 13.9, 2.3, M.black, name="injector_plug")
        m.rod(T, (x, 14.1, 2.6), (x, 14.7, 2.6), 0.24, M.black, "injector_top")
        for k in range(3):  # what they go by is marked on the bar in front of them
            m.box(T, x - 0.72, 9.7 + k * 0.8, 1.9, x - 0.5, 9.82 + k * 0.8, 1.96, M.black, name="mark")

    # a boring head over a carburetor's body in a vise
    m.box(T, -6.9, 8.2, -5.9, -2.1, 8.8, -1.6, IRON, name="vise")
    for z in (-5.7, -2.1):
        m.box(T, -6.3, 8.8, z, -2.7, 9.6, z + 0.5, IRON, name="vise_jaw%d" % (z > -3))
    m.box(T, -5.7, 8.8, -5.2, -3.3, 10.6, -2.2, ZINC, name="body")
    m.box(T, -5.9, 10.3, -5.3, -3.1, 10.7, -2.1, ZINC, name="body_top")
    P.roundel(m, T, (-4.5, 10.72, -3.7), 1, 1, 0.82, M.black, "body_hole")
    m.box(T, -7.3, 8.2, -1.5, -5.9, 14.2, -0.2, RED, name="borer_post")
    m.box(T, -7.2, 13.0, -4.6, -3.6, 14.4, -0.3, RED, name="borer_head")
    m.box(T, -7.24, 13.5, -4.64, -3.56, 13.8, -0.26, CREAM, name="borer_stripe")
    P.tube(m, T, (-4.5, 11.8, -3.7), (-4.5, 13.0, -3.7), 0.55, M.chrome, 10, "borer_chuck")
    m.rod(T, (-4.5, 10.8, -3.7), (-4.5, 11.8, -3.7), 0.22, M.gold, "borer_bit")
    handwheel(m, (-5.6, 13.7, -4.7), 0.75, 2, -1, 30)
    for x, z in ((-1.6, -5.2), (-2.6, -6.6), (-1.1, -3.6)):
        m.box(T, x - 0.4, 8.2, z - 0.1, x + 0.4, 8.4, z + 0.1, BRASS, name="chip%.1f" % x)

    # a tub of water, with a corner of a tank under it and what's coming out of that
    cab(m, 1.7, 7.4, 8.2, 11.2, -6.6, -0.4, 0.5, ALU, top=False, name="tub")
    m.box(T, 2.1, 10.3, -6.2, 7.0, 10.6, -0.8, WATER, name="tub_water", only=["up"])
    m.box(T, 3.0, 10.5, -5.2, 6.1, 11.9, -2.0, M.flat((104, 110, 116), 0.10), name="tub_tank")
    for a, b in (((2.94, 11.8, -5.26), (6.16, 12.0, -5.0)), ((2.94, 11.8, -2.2), (6.16, 12.0, -1.94)), ((2.94, 11.8, -5.26), (3.2, 12.0, -1.94)), ((5.9, 11.8, -5.26), (6.16, 12.0, -1.94))):
        m.box(T, *a, *b, M.flat((150, 140, 128), 0.16), name="tub_seam%.1f%.1f" % (a[0], a[2]))
    P.tube(m, T, (4.5, 11.9, -3.6), (4.5, 12.6, -3.6), 0.6, M.black, 8, "tub_cap")
    for x, z, r in ((2.6, -1.5, 0.22), (2.9, -1.2, 0.15), (6.5, -4.9, 0.2), (6.6, -5.4, 0.14), (2.5, -5.6, 0.16)):
        m.box(T, x - r, 10.55, z - r, x + r, 10.7, z + r, GLASSY, name="bubble%.1f" % x)

    # a board behind it all, with a gauge and a coil of line on it
    m.box(T, 1.8, 8.8, 6.6, 7.4, 15.9, 7.2, BOARD, name="board")
    for y in (8.8, 15.5):
        m.box(T, 1.7, y, 6.5, 7.5, y + 0.4, 7.3, RED, name="board_edge%d" % (y > 9))
    m.ring(T, (4.0, 12.9, 6.2), 0.9, 1.35, 0.45, 14, M.rubber, 2, "coil", "fbcoil")
    m.ring(T, (4.0, 12.9, 5.8), 0.75, 1.15, 0.4, 14, M.rubber, 2, "coil", "fbcoil2")
    m.rod(T, (4.9, 12.1, 6.1), (5.6, 10.0, 6.1), 0.2, M.rubber, "coil_end")
    m.rod(T, (5.6, 10.0, 6.1), (5.7, 9.5, 6.1), 0.3, BRASS, "coil_fitting")
    P.tube(m, T, (6.4, 14.2, 5.7), (6.4, 14.2, 6.6), 0.95, M.black, 16, "dial_case")
    face(m, 5.5, 7.3, 13.3, 15.1, 5.68, dial((6.4, 14.2), 30), "trim", "dial", ao=0)
    readout(m, 0.0, 9.3, 1.0, (("3.0", (110, 220, 140)),), 2.4)
    return m


MODELS = {"fuel_bench": fuel_bench}
