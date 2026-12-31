"""A Cooling Bench: a brass radiator with its bottom tank off lies in a frame, half soldered, with a gas bottle and a torch next to it; and a rack behind with a fan,
some hoses and a stick or two of solder on it."""
import math

import mats as M
import parts as P
from blockkit import STEEL, Block, T, cab, face
from machining import CREAM, IRON
from tuning import dial

TEAL = M.coat((34, 112, 116), 0.6)
BOARD = M.flat((182, 146, 100), 0.08)
BRASS = M.brushed((196, 156, 84), edged=False)
COPPER = M.brushed((190, 110, 66), edged=False)
SOLDER = M.flat((206, 210, 216), 0.05, edged=False)
ALU = M.brushed((196, 200, 207), edged=False)
BLACK = M.flat((36, 38, 43), 0.05, edged=False)
FIRE = M.flat((222, 74, 50), 0.05, edged=False)


def fins(F, rgba):
    """Tubes that go up, and fins across them."""
    x, y = F.P[..., 0], F.P[..., 1]
    rgba[..., :3] = (150, 88, 56)
    rgba[(y % 0.5) < 0.22, :3] = (48, 30, 24)
    rgba[(x % 0.75) < 0.26, :3] = (184, 142, 82)


def cooling_bench():
    m = Block("cooling_bench", "Cooling Bench")
    cab(m, -7.2, 7.2, 0.0, 0.9, -7.0, 7.4, 0.8, M.black, top=False, name="plinth")
    cab(m, -7.4, 7.4, 0.9, 7.4, -7.2, 7.6, 0.9, TEAL, top=TEAL, name="cabinet")
    cab(m, -7.46, 7.46, 6.3, 6.7, -7.26, 7.66, 0.92, CREAM, top=False, name="cabinet_stripe")
    for i in range(3):  # drawers, for all the bits
        m.box(T, -6.6, 1.3 + i * 1.65, -7.45, -0.3, 2.75 + i * 1.65, -7.15, TEAL, name="drawer%d" % i)
        m.box(T, -4.3, 1.9 + i * 1.65, -7.75, -2.6, 2.2 + i * 1.65, -7.4, M.chrome, name="drawer_handle%d" % i)
    m.box(T, 0.3, 1.3, -7.45, 6.7, 5.9, -7.15, TEAL, name="door")
    m.box(T, 0.9, 2.9, -7.75, 1.3, 4.5, -7.4, M.chrome, name="door_handle")
    for i in range(4):
        m.box(T, 2.4, 2.4 + i * 0.7, -7.5, 5.9, 2.7 + i * 0.7, -7.44, BLACK, name="vent%d" % i)
    m.box(T, -7.8, 7.4, -7.6, 7.8, 8.2, 7.8, STEEL, name="top", split=16)
    m.box(T, -7.8, 8.2, 7.3, 7.8, 8.8, 7.8, STEEL, name="top_edge", split=16)

    # the core, held up in a frame, with the ends of its tubes up in the air
    core = M.on(M.flat((150, 88, 56), 0.04, edged=False), fins)
    for x in (-7.0, 1.2):
        m.box(T, x, 8.2, -4.4, x + 0.7, 12.4, -1.2, IRON, name="jig")
        m.rod(T, (x + 0.35, 11.4, -4.4), (x + 0.35, 11.4, -5.4), 0.18, M.chrome, "jig_screw")
        P.tube(m, T, (x + 0.35, 11.4, -5.7), (x + 0.35, 11.4, -5.3), 0.45, M.black, 8, "jig_knob", "cbknob")
    m.box(T, -6.3, 8.9, -3.7, 1.2, 13.1, -1.9, core, name="core", split=8)
    m.box(T, -6.4, 8.2, -4.0, 1.3, 9.3, -1.6, BRASS, name="tank")
    m.box(T, -6.4, 9.2, -4.06, 1.3, 9.45, -1.54, SOLDER, name="tank_seam")
    m.box(T, -6.5, 13.1, -4.0, 1.4, 13.35, -1.6, BRASS, name="header")
    for i in range(8):  # five of them are done
        x = -5.95 + i * 0.94
        m.box(T, x - 0.18, 13.3, -3.6, x + 0.18, 13.75, -2.0, COPPER, name="tube_end")
        if i < 5:
            m.box(T, x - 0.32, 13.33, -3.75, x + 0.32, 13.5, -1.85, SOLDER, name="tube_solder")
    P.tube(m, T, (0.2, 8.8, -4.6), (0.2, 8.8, -3.9), 0.42, BRASS, 8, "tank_stub")

    # a bottle of gas, a hose, and the torch across the bench
    P.tube(m, T, (5.6, 8.2, -4.6), (5.6, 12.2, -4.6), 1.35, M.flat((60, 110, 190), 0.05), 14, "bottle")
    P.lathe(m, T, (5.6, 12.2, -4.6), [(0.0, 1.35), (0.5, 1.05), (0.8, 0.5)], 14, M.flat((60, 110, 190), 0.05), "bottle_top")
    P.tube(m, T, (5.6, 12.2, -4.6), (5.6, 13.3, -4.6), 0.38, BRASS, 8, "bottle_valve")
    m.box(T, 5.0, 13.2, -4.9, 6.2, 13.5, -4.3, FIRE, name="bottle_tap")
    m.box(T, 4.95, 9.6, -6.0, 6.25, 11.0, -5.9, CREAM, name="bottle_label")
    way = [(5.6, 12.8, -4.2), (4.4, 12.6, -3.0), (3.2, 10.4, -2.6), (2.9, 8.6, -3.4), (3.0, 8.6, -5.0)]
    for a, b in zip(way, way[1:]):
        m.rod(T, a, b, 0.2, M.rubber, "gas_hose")
    m.rod(T, (3.0, 8.6, -5.0), (2.4, 8.7, -6.0), 0.34, M.black, "torch_grip")
    m.rod(T, (2.4, 8.7, -6.0), (0.6, 9.1, -6.5), 0.18, BRASS, "torch_neck")
    m.rod(T, (0.6, 9.1, -6.5), (-0.2, 9.4, -6.6), 0.32, COPPER, "torch_tip")

    # a board behind it all: a fan, a coil of solder, and hoses
    m.box(T, -7.4, 8.8, 6.6, 7.4, 15.9, 7.2, BOARD, name="board", split=16)
    for y in (8.8, 15.5):
        m.box(T, -7.5, y, 6.5, 7.5, y + 0.4, 7.3, TEAL, name="board_edge%d" % (y > 9), split=16)
    cx, cy = -3.7, 12.35
    m.ring(T, (cx, cy, 5.9), 2.95, 3.2, 0.5, 20, BLACK, 2, "fan_ring", "cbring")
    for i in range(7):
        a = 2 * math.pi * i / 7
        d, s = (math.cos(a), math.sin(a)), (-math.sin(a), math.cos(a))
        near, far, w = 0.7, 2.85, 0.62
        pts = [(cx + d[0] * near - s[0] * w * 0.6, cy + d[1] * near - s[1] * w * 0.6, 5.7), (cx + d[0] * far - s[0] * w, cy + d[1] * far - s[1] * w, 5.6),
               (cx + d[0] * far + s[0] * w, cy + d[1] * far + s[1] * w, 6.2), (cx + d[0] * near + s[0] * w * 0.6, cy + d[1] * near + s[1] * w * 0.6, 6.1)]
        m.rod(T, (cx + d[0] * near, cy + d[1] * near, 5.9), (cx + d[0] * far, cy + d[1] * far, 5.9), 0.42, M.flat((188, 191, 198), 0.05), "fan_blade")
    P.tube(m, T, (cx, cy, 5.3), (cx, cy, 6.5), 0.85, M.flat((96, 99, 106), 0.05), 12, "fan_hub")
    for i, (x, mat) in enumerate(((1.4, M.rubber), (2.9, M.flat((40, 92, 196), 0.05, edged=False)))):  # two hoses hung up by their middles
        m.rod(T, (x, 10.2, 6.1), (x + 0.2, 13.6, 6.1), 0.42, mat, "hose%d" % i)
        m.rod(T, (x + 0.2, 13.6, 6.1), (x + 0.8, 14.4, 6.1), 0.42, mat, "hose%d" % i)
        m.box(T, x - 0.5, 10.4, 5.6, x + 0.55, 10.7, 6.6, M.chrome, name="hose_clamp%d" % i)
    m.ring(T, (5.4, 13.6, 6.1), 0.55, 1.15, 0.5, 14, SOLDER, 2, "solder_reel", "cbreel")
    P.tube(m, T, (5.4, 13.6, 5.6), (5.4, 13.6, 6.6), 0.3, M.black, 8, "solder_pin")
    P.tube(m, T, (5.4, 10.6, 5.7), (5.4, 10.6, 6.6), 1.05, M.black, 16, "dial_case")
    face(m, 4.4, 6.4, 9.6, 11.6, 5.68, dial((5.4, 10.6), 60), "trim", "dial", ao=0)
    return m


MODELS = {"cooling_bench": cooling_bench}
