"""The Winding Bench, where the coils of electric motors are wound and magnets set in their rotors: a stator held in a ring with a crank, a big reel of copper over it, and
a rotor on its stand; and the Cell Bench, where battery cells are rolled, filled and welded: two reels of foil on a panel, a roll they go on, a spot welder over a module
that's half done, and a flask. And a lit one of each, for while somebody's at it."""
import math

import mats as M
import parts as P
from blockkit import Block, T
from glassbench import IRON, OAK, RUBBER, STEEL, TOP, table

COPPER = M.brushed((206, 120, 68))
WIRE = M.on(M.brushed((200, 110, 58), 0.05, edged=False), M.slats((222, 136, 80), (134, 62, 28), 0.34, 0.15))
STEELS = M.on(M.flat((96, 100, 108), 0.05), M.slats((112, 116, 124), (78, 82, 90), 0.3, 0.13))
ORANGE = M.coat((214, 112, 36), 0.6)
TEAL = M.coat((38, 116, 122), 0.6)
CREAM = M.coat((230, 226, 212), 0.6)
GRAPHITE = M.coat((62, 66, 76), 0.6)
BLACK = M.flat((38, 39, 43), 0.06)
NORTH = M.flat((206, 62, 52), 0.05)
SOUTH = M.flat((58, 104, 184), 0.05)
PAPER = M.flat((222, 208, 176), 0.05)
FOIL_BLUE = M.on(M.brushed((58, 126, 194), 0.05, edged=False), M.slats((72, 142, 210), (44, 104, 168), 0.4, 0.16))
FOIL_DARK = M.on(M.brushed((70, 72, 80), 0.05, edged=False), M.slats((86, 88, 96), (52, 54, 60), 0.4, 0.16))
LAMP = M.flat((255, 236, 190), 0.0, edged=False)
DIAL = M.flat((240, 240, 236), 0.03)


def lamp(m, on, x, z, up=25.0):
    """One on a bent arm, that looks down at the work."""
    m.rod(T, (x, TOP + 0.1, z), (x, up - 2.0, z), 0.24, IRON, "lamp_post", square=False)
    m.rod(T, (x, up - 2.0, z), (x * 0.55, up, z - 3.6), 0.24, IRON, "lamp_arm", square=False)
    P.tube(m, T, (x * 0.55, up - 1.2, z - 3.6), (x * 0.55, up + 0.3, z - 3.6), 1.5, GRAPHITE, 12, "lamp_shade")
    P.roundel(m, "lights" if on else T, (x * 0.55, up - 1.22, z - 3.6), 1, -1, 1.2, LAMP if on else M.flat((190, 186, 172)), "lamp_glass")


def coil(m, y, z, t, a, half, thick, z0, z1, mat, x=0.0):
    with m.placed((0, 0, math.degrees(t)), (x, y, 0)):
        m.box(T, x - half, y + a - thick, min(z0, z1), x + half, y + a + thick, max(z0, z1), mat, name="coil", share="coil")


def winding(id, title, on):
    m = Block(id, title)
    table(m, ORANGE, OAK, RUBBER)
    # The stator, in a ring on two feet, its coils half on; and the crank that turns it.
    cx, cy, cz = -2.5, TOP + 5.0, -1.4
    r = 3.6
    m.box(T, cx - 3.4, TOP + 0.1, cz - 1.1, cx + 3.4, TOP + 0.8, cz + 1.9, GRAPHITE, name="jig_foot")
    for s in (-1, 1):
        m.box(T, cx + s * 2.9 - 0.5, TOP + 0.6, cz - 0.5, cx + s * 2.9 + 0.5, cy - 1.6, cz + 1.3, GRAPHITE, name="jig_leg", share="jig_leg")
    P.tube(m, T, (cx, cy, cz - 1.0), (cx, cy, cz + 1.8), r, STEELS, 18, "stator", "stator", r0=r * 0.6)
    m.ring(T, (cx, cy, cz + 0.4), r, r + 0.5, 0.9, 18, ORANGE, 2, "jig_ring", "jig_ring")
    n = 12
    wound = 9 if on else 7
    for i in range(n):
        t = 2 * math.pi * (i + 0.5) / n
        a, half = r * 0.8, 0.94 * math.pi * r * 0.8 / n
        mat = WIRE if i < wound else PAPER
        coil(m, cy, 0, t, a, half * (1.0 if i < wound else 0.55), 0.62 if i < wound else 0.4, cz - 1.0, cz - (1.75 if i < wound else 1.15), mat, cx)
        coil(m, cy, 0, t, a, half * (1.0 if i < wound else 0.55), 0.62 if i < wound else 0.4, cz + 1.8, cz + (2.5 if i < wound else 1.95), mat, cx)
    turn = math.radians(140 if on else 25)
    hub = (cx - 4.6, cy - 1.0, cz + 0.4)
    m.rod(T, (cx - 3.4, cy - 1.0, cz + 0.4), (cx - 5.0, cy - 1.0, cz + 0.4), 0.34, STEEL, "crank_shaft", square=False)
    m.rod(T, hub, (hub[0], hub[1] + 2.5 * math.cos(turn), hub[2] + 2.5 * math.sin(turn)), 0.3, STEEL, "crank")
    end = (hub[0], hub[1] + 2.5 * math.cos(turn), hub[2] + 2.5 * math.sin(turn))
    m.rod(T, end, (end[0] - 1.3, end[1], end[2]), 0.42, M.flat((150, 40, 34)), "crank_grip", square=False)
    # The reel the wire comes off, up on a stand at the back; and two more waiting.
    for s in (-1, 1):
        m.box(T, -2.0 + s * 2.9 - 0.3, TOP + 0.1, 4.6, -2.0 + s * 2.9 + 0.3, 21.6, 5.6, IRON, name="reel_post", share="reel_post")
    m.rod(T, (-5.2, 20.6, 5.1), (1.2, 20.6, 5.1), 0.34, STEEL, "reel_axle", square=False)
    for x0, x1, rad, mat in ((-4.4, -4.0, 3.1, OAK), (-4.0, 0.0, 2.4, WIRE), (0.0, 0.4, 3.1, OAK)):
        P.tube(m, T, (x0, 20.6, 5.1), (x1, 20.6, 5.1), rad, mat, 18, "reel", "reel%s" % rad)
    m.rod(T, (-2.3, 18.6, 3.9), (cx + 0.5, cy + r * 0.92, cz - 1.5), 0.13, COPPER, "wire")
    # The rotor, on a stand, every other magnet the other way up; and those that are left.
    rx, rz = 4.7, -2.4
    P.tube(m, T, (rx, TOP + 0.1, rz), (rx, TOP + 0.7, rz), 2.1, GRAPHITE, 16, "stand")
    P.tube(m, T, (rx, TOP + 0.7, rz), (rx, TOP + 7.6, rz), 0.42, STEEL, 10, "shaft")
    P.tube(m, T, (rx, TOP + 1.7, rz), (rx, TOP + 5.7, rz), 1.72, STEELS, 16, "rotor")
    poles = 8
    for i in range(poles):
        if i in ((2,) if on else (1, 2)):
            continue
        with m.placed((0, 360.0 * i / poles, 0), (rx, 0, rz)):
            m.box(T, rx - 0.62, TOP + 1.9, rz - 2.15, rx + 0.62, TOP + 5.5, rz - 1.6, {"*": M.brushed((176, 180, 188)), "north": M.on(M.brushed((186, 190, 198)), M.dots((206, 62, 52) if i % 2 else (58, 104, 184), [(0.5, 0.22), (0.5, 0.78)], 0.3))},
                  name="magnet", share="magnet%d" % (i % 2))
    for i, c in enumerate((NORTH, SOUTH, NORTH)):
        m.box(T, 2.6 + i * 1.7, TOP + 0.1, -6.8, 3.9 + i * 1.7, TOP + 0.6, -5.2, {"*": M.brushed((176, 180, 188)), "up": c}, name="spare", share="spare%d" % (i % 2))
    # Varnish, with a brush in it; a roll of paper; and a pair of pliers.
    P.tube(m, T, (6.2, TOP + 0.1, 3.8), (6.2, TOP + 2.7, 3.8), 1.3, M.on(M.coat((172, 116, 44)), M.letters("VARNISH", (250, 240, 214))), 14, "tin")
    P.roundel(m, T, (6.2, TOP + 2.72, 3.8), 1, 1, 1.05, M.flat((116, 62, 22), 0.03), "varnish")
    m.rod(T, (6.3, TOP + 2.0, 3.8), (7.0, TOP + 5.4, 4.6), 0.2, OAK, "brush")
    P.tube(m, T, (3.0, TOP + 0.9, 3.0), (3.0, TOP + 0.9, 5.0), 0.8, PAPER, 12, "paper")
    m.rod(T, (-6.8, TOP + 0.3, -6.4), (-4.4, TOP + 0.3, -5.4), 0.22, M.flat((178, 40, 34)), "pliers")
    m.rod(T, (-6.7, TOP + 0.3, -5.4), (-4.4, TOP + 0.3, -6.2), 0.22, M.flat((178, 40, 34)), "pliers")
    m.rod(T, (-4.6, TOP + 0.35, -5.8), (-3.4, TOP + 0.35, -5.8), 0.26, STEEL, "pliers_jaw")
    lamp(m, on, 7.2, 6.4)
    return m


def cell(id, title, on):
    m = Block(id, title)
    table(m, TEAL, M.brushed((178, 182, 190)), RUBBER)
    # The panel at the back, with a reel of each foil on it, and what keeps them apart between them.
    m.box(T, -7.8, TOP, 6.2, 7.8, 25.0, 7.2, {"*": CREAM, "north": M.on(CREAM, M.slats((222, 218, 204), (206, 202, 188), 3.2, 0.12, vertical=True))}, name="panel")
    m.box(T, -8.0, 25.0, 5.9, 8.0, 25.7, 7.5, TEAL, name="panel_top")
    for x, y, rad, mat, tag in ((-5.0, 21.6, 2.5, FOIL_BLUE, "a"), (0.0, 22.6, 1.7, M.flat((236, 236, 230), 0.03), "b"), (4.6, 21.6, 2.5, FOIL_DARK, "c")):
        P.tube(m, T, (x, y, 3.4), (x, y, 5.9), rad, mat, 18, "foil", "foil" + tag)
        P.roundel(m, T, (x, y, 3.36), 2, -1, 0.7, STEEL, "foil_hub", "foil_hub")
        m.rod(T, (x, y, 2.9), (x, y, 6.3), 0.24, IRON, "foil_axle", square=False)
    # They come together on a roller, and go down onto the roll.
    P.tube(m, T, (-0.2, 18.2, 3.2), (-0.2, 18.2, 6.2), 0.6, STEEL, 12, "roller", "roller")
    for a, b, mat in (((-5.0 + 1.5, 19.6), (-0.6, 18.7), FOIL_BLUE), ((4.6 - 1.5, 19.6), (0.2, 18.7), FOIL_DARK), ((-0.2, 18.0), (-0.2, TOP + 3.6), FOIL_BLUE)):
        m.rod(T, (a[0], a[1], 4.6), (b[0], b[1], 4.6), 0.14, mat, "web")
    roll = 1.8 if on else 1.4
    P.tube(m, T, (-0.2, TOP + 2.4, 3.3), (-0.2, TOP + 2.4, 5.9), roll, M.on(M.flat((232, 230, 220), 0.03), M.slats((226, 224, 214), (70, 120, 176), 0.5, 0.12)), 18, "roll")
    P.roundel(m, T, (-0.2, TOP + 2.4, 3.27), 2, -1, 0.5, STEEL, "roll_hub")
    # The spot welder: a column, its arm, and two copper points over the module.
    m.box(T, 3.6, TOP + 0.1, 0.6, 7.4, TOP + 0.9, 5.4, GRAPHITE, name="welder_foot")
    m.box(T, 4.4, TOP + 0.9, 2.6, 6.8, 20.4, 5.2, ORANGE, name="welder")
    P.roundel(m, T, (5.6, 18.6, 2.56), 2, -1, 0.85, DIAL, "dial")
    m.box(T, 5.5, 18.6, 2.44, 5.7, 19.3, 2.54, M.flat((190, 40, 34)), name="dial_hand")
    m.box("lights" if on else T, 4.8, 16.4, 2.5, 5.3, 16.9, 2.6, M.flat((255, 110, 60)) if on else M.flat((110, 46, 38)), name="welder_lamp")
    m.box("lights" if on else T, 5.9, 16.4, 2.5, 6.4, 16.9, 2.6, M.flat((110, 230, 130)) if on else M.flat((44, 92, 54)), name="welder_lamp")
    low = 0.0 if on else 1.3
    m.box(T, 4.9, 19.0, -3.4, 6.3, 20.2, 2.8, ORANGE, name="welder_arm")
    m.box(T, 4.9, TOP + 4.2 + low, -4.0, 6.3, 19.4, -2.8, BLACK, name="welder_head")
    for s in (-1, 1):
        m.rod(T, (5.6 + s * 0.4, TOP + 4.3 + low, -3.4), (5.6 + s * 0.22, TOP + 2.3 + low, -3.4), 0.2, COPPER, "point", square=False)
    if on:
        P.roundel(m, "lights", (5.6, TOP + 2.36, -3.4), 1, 1, 0.55, M.flat((255, 246, 208), 0.0, edged=False), "spot")
        for dx, dy, dz in ((0.9, 0.7, -0.7), (-0.9, 0.9, -0.5), (0.4, 1.5, -1.0), (-0.5, 0.4, 0.9), (1.4, 0.3, 0.4)):
            m.box("lights", 5.6 + dx, TOP + 2.3 + dy, -3.4 + dz, 5.8 + dx, TOP + 2.5 + dy, -3.2 + dz, M.flat((255, 196, 84)), name="spark")
    # The module under it, its cells end up, and a strap over some of them.
    x0, z0 = 1.6, -6.0
    m.box(T, x0 - 0.3, TOP + 0.1, z0 - 0.3, x0 + 5.7, TOP + 0.6, z0 + 5.1, BLACK, name="tray")
    for i in range(4):
        for k in range(3):
            x, z = x0 + 0.7 + i * 1.33, z0 + 0.8 + k * 1.55
            P.tube(m, T, (x, TOP + 0.5, z), (x, TOP + 2.0, z), 0.6, M.coat((66, 152, 96)), 8, "cell", "cell")
            P.roundel(m, T, (x, TOP + 2.02, z), 1, 1, 0.42, M.on(M.brushed((206, 210, 216)), M.dots((120, 124, 132), [(0.5, 0.5)], 0.22)), "cell_top", "cell_top")
    for k in range(3 if on else 2):
        z = z0 + 0.8 + k * 1.55
        m.box(T, x0 + 0.4, TOP + 2.02, z - 0.2, x0 + 5.0, TOP + 2.14, z + 0.2, COPPER, name="strap", share="strap")
    # A flask of what they're filled with, on a stand, with a tap; and cells that are done, in a box.
    P.tube(m, T, (-5.0, TOP + 0.1, -2.4), (-5.0, TOP + 0.5, -2.4), 1.7, IRON, 14, "flask_foot")
    m.rod(T, (-6.4, TOP + 0.4, -1.6), (-6.4, TOP + 6.6, -1.6), 0.22, IRON, "flask_post", square=False)
    m.rod(T, (-6.4, TOP + 4.6, -1.6), (-5.0, TOP + 4.6, -2.4), 0.2, IRON, "flask_clamp")
    P.tube(m, "lights" if on else T, (-5.0, TOP + 2.6, -2.4), (-5.0, TOP + 4.8, -2.4), 1.25, M.flat((108, 214, 204), 0.03), 14, "flask")
    P.tube(m, T, (-5.0, TOP + 4.8, -2.4), (-5.0, TOP + 5.6, -2.4), 1.25, M.flat((206, 222, 226), 0.02), 14, "flask_top")
    P.tube(m, T, (-5.0, TOP + 5.6, -2.4), (-5.0, TOP + 6.6, -2.4), 0.5, M.flat((214, 228, 232), 0.02), 10, "flask_neck")
    P.tube(m, T, (-5.0, TOP + 1.5, -2.4), (-5.0, TOP + 2.6, -2.4), 0.24, STEEL, 8, "tap")
    m.box(T, -5.7, TOP + 1.9, -2.6, -4.6, TOP + 2.15, -2.2, M.flat((178, 40, 34)), name="tap_handle")
    m.box(T, -7.2, TOP + 0.1, -7.0, -1.4, TOP + 1.3, -4.4, OAK, name="box")
    for i in range(5):
        for k in range(2):
            x, z = -6.5 + i * 1.12, -6.35 + k * 1.25
            P.tube(m, T, (x, TOP + 0.8, z), (x, TOP + 2.2, z), 0.48, M.coat((58, 126, 194)) if (i + k) % 2 else M.coat((66, 152, 96)), 8, "done", "done%d" % ((i + k) % 2))
            P.roundel(m, T, (x, TOP + 2.22, z), 1, 1, 0.4, M.brushed((206, 210, 216)), "done_top", "done_top")
    return m


def winding_bench():
    return winding("winding_bench", "Winding Bench", False)


def winding_bench_lit():
    return winding("winding_bench_lit", "Winding Bench, Lit", True)


def cell_bench():
    return cell("cell_bench", "Cell Bench", False)


def cell_bench_lit():
    return cell("cell_bench_lit", "Cell Bench, Lit", True)


MODELS = {f.__name__: f for f in (winding_bench, winding_bench_lit, cell_bench, cell_bench_lit)}
