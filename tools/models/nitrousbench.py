"""A Nitrous Bench: a cabinet with rollers on it for making bottles, a tub to pump one full of water in with a big dial over it, and a rack of little brass jets
in front of a drill no thicker than a pencil lead."""
import mats as M
import parts as P
from blockkit import STEEL, Block, T, cab, face
from machining import CREAM, IRON, handwheel, readout
from tuning import dial

BLUE = M.coat((38, 82, 176), 0.6)
BOTTLE = M.brushed((44, 88, 206), edged=False)
BRASS = M.brushed((206, 172, 96), edged=False)
ALU = M.brushed((196, 200, 207), edged=False)
BOARD = M.flat((52, 56, 64), 0.08)
RED = M.flat((196, 48, 40), 0.04, edged=False)
GREEN = M.flat((58, 156, 82), 0.04, edged=False)


def nitrous_bench():
    m = Block("nitrous_bench", "Nitrous Bench")
    cab(m, -7.2, 7.2, 0.0, 0.9, -7.0, 7.4, 0.8, M.black, top=False, name="plinth")
    cab(m, -7.4, 7.4, 0.9, 7.4, -7.2, 7.6, 0.9, BLUE, top=BLUE, name="cabinet")
    cab(m, -7.46, 7.46, 6.3, 6.7, -7.26, 7.66, 0.92, CREAM, top=False, name="cabinet_stripe")
    m.box(T, -6.7, 1.4, -7.45, -0.3, 5.9, -7.15, BLUE, name="door")
    m.box(T, -1.3, 2.9, -7.75, -0.9, 4.5, -7.4, M.chrome, name="door_handle")
    for i in range(3):  # drawers of brass, on the right
        m.box(T, 0.3, 1.4 + i * 1.55, -7.45, 6.7, 2.8 + i * 1.55, -7.15, BLUE, name="drawer%d" % i)
        m.box(T, 2.7, 2.0 + i * 1.55, -7.7, 4.3, 2.3 + i * 1.55, -7.4, M.chrome, name="drawer_pull%d" % i)
    m.box(T, -7.8, 7.4, -7.6, 7.8, 8.2, 7.8, STEEL, name="top", split=16)
    m.box(T, -7.8, 8.2, 7.3, 7.8, 8.8, 7.8, STEEL, name="top_edge", split=16)

    # three rollers, one over two, with a bottle that's half made between them
    for x in (-7.3, 1.1):
        m.box(T, x, 8.2, 2.1, x + 0.9, 13.8, 6.5, IRON, name="roller_side%d" % (x > 0))
        m.box(T, x - 0.05, 13.4, 2.05, x + 0.95, 13.7, 6.55, CREAM, name="roller_stripe%d" % (x > 0))
    for y, z, r in ((9.5, 3.1, 0.62), (9.5, 5.5, 0.62), (12.7, 4.3, 0.62)):
        P.tube(m, T, (-6.4, y, z), (1.1, y, z), r, M.chrome, 12, "roller", "nbroller%d%d" % (y, z))
    P.tube(m, T, (-5.6, 11.05, 4.3), (0.3, 11.05, 4.3), 1.12, BOTTLE, 14, "rolling", "nbrolling")
    for x, out in ((-5.6, -1), (0.3, 1)):
        P.roundel(m, T, (x, 11.05, 4.3), 0, out, 1.12, ALU, "rolling_end")
    handwheel(m, (-7.4, 12.7, 4.3), 1.0, 0, -1, 20)

    # a bottle standing in a tub of water, with a hose from the pump and what it's got to on the big dial behind
    cab(m, 2.6, 7.4, 8.2, 11.0, 1.0, 5.8, 0.5, ALU, top=False, name="tub")
    m.box(T, 2.9, 10.2, 1.3, 7.1, 10.5, 5.5, M.flat((74, 134, 176), 0.06, edged=False), name="tub_water", only=["up"])
    P.tube(m, T, (5.0, 8.5, 3.4), (5.0, 12.6, 3.4), 1.05, BOTTLE, 14, "tested", "nbtested")
    P.tube(m, T, (5.0, 12.6, 3.4), (5.0, 13.2, 3.4), 0.72, BOTTLE, 14, "tested_neck", "nbneck", r0=1.05)
    m.rod(T, (5.0, 13.1, 3.4), (5.0, 13.9, 3.4), 0.36, BRASS, "tested_valve")
    m.rod(T, (5.0, 13.6, 3.4), (6.6, 13.6, 3.0), 0.16, M.rubber, "hose")
    m.rod(T, (6.6, 13.6, 3.0), (6.9, 9.0, -1.0), 0.16, M.rubber, "hose_down")
    m.box(T, 2.4, 8.8, 6.6, 7.6, 15.9, 7.2, BOARD, name="board")
    P.tube(m, T, (5.0, 14.3, 5.8), (5.0, 14.3, 6.6), 1.5, M.black, 18, "dial_case", "nbdial")
    face(m, 3.55, 6.45, 12.85, 15.75, 5.78, dial((5.0, 14.3), 40), "trim", "dial", ao=0)

    # the pump, with its lever up
    m.box(T, 5.2, 8.2, -3.4, 7.4, 9.6, -0.2, RED, name="pump")
    P.tube(m, T, (6.3, 9.6, -1.4), (6.3, 11.0, -1.4), 0.5, M.chrome, 10, "pump_ram")
    m.rod(T, (6.3, 10.7, -1.4), (6.3, 12.7, -5.2), 0.2, STEEL, "pump_lever")
    m.rod(T, (6.3, 12.5, -4.8), (6.3, 13.0, -5.8), 0.32, M.rubber, "pump_grip")

    # a drill for jets, and the jets, all in a row and none of them quite the same
    m.box(T, -7.0, 8.2, -5.8, -3.4, 8.8, -1.9, IRON, name="drill_foot")
    P.tube(m, T, (-6.3, 8.8, -2.5), (-6.3, 14.0, -2.5), 0.34, M.chrome, 10, "drill_post")
    m.box(T, -6.9, 12.2, -5.0, -4.5, 13.8, -2.0, BLUE, name="drill_head")
    m.box(T, -6.94, 12.8, -5.04, -4.46, 13.1, -1.96, CREAM, name="drill_stripe")
    P.tube(m, T, (-5.2, 11.3, -4.0), (-5.2, 12.2, -4.0), 0.36, M.chrome, 10, "drill_chuck")
    m.rod(T, (-5.2, 9.9, -4.0), (-5.2, 11.3, -4.0), 0.09, STEEL, "drill_bit")
    m.box(T, -5.8, 8.8, -4.6, -4.6, 9.5, -3.4, IRON, name="drill_vise")
    m.rod(T, (-5.2, 9.5, -4.0), (-5.2, 9.9, -4.0), 0.26, BRASS, "drill_jet")
    handwheel(m, (-4.4, 13.0, -3.5), 0.75, 0, 1, 25)
    m.box(T, -2.7, 8.2, -6.2, 4.2, 8.9, -3.6, BOARD, name="jets_tray")
    for i in range(7):
        for k, what in enumerate((RED, GREEN)):
            x, z = -2.2 + i * 0.98, -5.5 + k * 1.2
            m.rod(T, (x, 8.9, z), (x, 9.3 + i * 0.05, z), 0.28 + i * 0.015, BRASS, "jet")
            m.box(T, x - 0.3, 8.9, z - 0.62, x + 0.3, 8.96, z - 0.36, what, name="jet_mark%d%d" % (i, k))
    readout(m, 0.0, 9.2, 0.2, (("N2O", (120, 190, 255)),), 5.0)
    return m


MODELS = {"nitrous_bench": nitrous_bench}
