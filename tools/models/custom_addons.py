"""What custom trucks work with: winches, snow plows, tow gear and light bars. They only go on the big frames (custom_dims.py's
TRUCKS), so each is made once. Zero is where each is bolted on: see `places`. The pieces that move are on `move` and `move_paint`:
a plow's blade goes up and down, a tow ball is put away under a trailer's own, and a light bar's are its lamps when they're lit."""
import math

import numpy as np

import mats as M
import parts as P

IRON = M.flat((62, 64, 69), 0.08)
BLACK = M.flat((40, 41, 45), 0.07)
RED = M.flat((206, 40, 36), 0.05)
ORANGE = M.flat((236, 116, 28), 0.05)
YELLOW = M.flat((238, 186, 32), 0.05)
PAINT, EDGED = M.paint, M.paint_edged
RUB = M.rubber
CABLE = M.on(M.steel, M.slats((168, 171, 178), (104, 107, 114), 0.45, 0.25, vertical=True))


def rails(m, bone, a, b, r, mat, name="", **k):
    for q in (-1, 1):
        m.rod(bone, (q * a[0], a[1], a[2]), (q * b[0], b[1], b[2]), r, mat, name, **k)


def bolts(m, xs, y, zs, ax=1, r=0.32):
    for x in xs:
        for z in zs:
            h = [r, r, r]
            h[ax] = 0.16
            m.box("trim", x - h[0], y - h[1], z - h[2], x + h[0], y + h[1], z + h[2], M.steel, name="bolt", share="abolt%d%s" % (ax, r))


# ---------------------------------------------------------------- winches: on a cradle over the front bumper

def cradle(m, w=5.0, z0=-4.6, z1=-0.4, mat=IRON):
    m.box("trim", -w, 0.0, z0, w, 0.5, z1, mat, name="winch_plate")
    m.box("trim", -w * 0.62, -1.9, z0 - 0.3, w * 0.62, 1.7, z0 + 0.1, mat, name="fairlead_plate")
    rails(m, "trim", (w - 1.0, 0.0, -1.2), (w - 0.6, -2.0, 3.6), 0.5, mat, "winch_arm")
    bolts(m, (-w + 0.7, w - 0.7), 0.55, (z0 + 0.7, z1 - 0.7))


def drum(m, y, z, w, r, rope, name="winch_drum"):
    P.tube(m, "trim", (-w, y, z), (w, y, z), r, rope, 12, name)
    for q in (-1, 1):
        P.tube(m, "trim", (q * w, y, z), (q * (w + 0.4), y, z), r + 0.55, BLACK, 12, "winch_flange", "wfl%s" % r)


def fairlead(m, z, rollers=True):
    if rollers:
        for y in (-0.9, 0.7):
            P.tube(m, "trim", (-1.9, y, z - 0.5), (1.9, y, z - 0.5), 0.36, M.chrome, 8, "fairlead_roller")
        for q in (-1, 1):
            P.tube(m, "trim", (q * 2.1, -1.3, z - 0.5), (q * 2.1, 1.1, z - 0.5), 0.36, M.chrome, 8, "fairlead_roller")
    else:
        m.box("trim", -2.6, -1.1, z - 0.5, 2.6, 0.9, z, M.brushed((206, 209, 215)), name="fairlead")
        m.box("trim", -1.7, -0.45, z - 0.55, 1.7, 0.25, z - 0.35, M.void, name="fairlead_mouth")


def hook(m, y, z, mat=RED):
    """The hook, hung on the front till somebody takes it: on `move`, as it's not there while the rope's out."""
    m.ring("move", (0, y, z), 0.45, 0.85, 0.26, 8, mat, 0, "winch_hook", "whook", start=-60, arc=250)
    m.box("move", -0.3, y + 0.6, z - 0.2, 0.3, y + 1.5, z + 0.5, mat, name="winch_hook")
    m.rod("move", (0, y + 1.2, z + 0.3), (0, y + 1.0, z + 1.4), 0.17, CABLE, "winch_rope")


def winch_hand(m):
    """A drum, a ratchet and a long handle. Bring lunch."""
    cradle(m, 3.8)
    drum(m, 2.1, -2.4, 1.7, 1.0, M.slats((190, 160, 104), (150, 122, 74), 0.5, 0.25, vertical=True))
    for q in (-1, 1):
        m.box("trim", q * 2.5 - 0.25, 0.4, -3.5, q * 2.5 + 0.25, 3.4, -1.3, M.flat((58, 96, 70), 0.07), name="winch_cheek")
    m.ring("trim", (3.0, 2.1, -2.4), 0.5, 1.4, 0.2, 12, M.steel, 0, "winch_ratchet", "wratch")
    m.box("trim", 2.8, 3.2, -2.6, 3.2, 3.9, -1.0, M.steel, name="winch_pawl")
    m.rod("trim", (3.4, 2.1, -2.4), (3.4, 6.6, -1.4), (0.3, 0.22), M.steel, "winch_lever")
    m.rod("trim", (3.4, 6.4, -1.4), (5.4, 6.4, -1.4), 0.4, M.wood((150, 106, 62)), "winch_grip", square=False)
    fairlead(m, -4.9, False)
    hook(m, -1.5, -5.9, M.flat((150, 153, 160), 0.05))


def winch_electric(m):
    """A motor one end, gears the other, and steel rope between."""
    cradle(m)
    drum(m, 2.2, -2.4, 1.9, 1.05, CABLE)
    P.tube(m, "trim", (2.3, 2.2, -2.4), (4.7, 2.2, -2.4), 1.55, BLACK, 12, "winch_motor")
    P.tube(m, "trim", (4.7, 2.2, -2.4), (5.0, 2.2, -2.4), 1.2, M.steel, 12, "motor_cap")
    P.tube(m, "trim", (-4.6, 2.2, -2.4), (-2.3, 2.2, -2.4), 1.65, BLACK, 12, "winch_gears")
    P.tube(m, "trim", (-5.0, 2.2, -2.4), (-4.6, 2.2, -2.4), 1.0, RED, 10, "gear_cap")
    m.box("trim", -2.6, 3.4, -3.4, 2.6, 5.0, -1.4, BLACK, name="winch_controls")
    m.box("trim", -1.8, 3.8, -3.5, 1.8, 4.6, -3.35, M.label("9500", (240, 240, 240), (40, 41, 45)), name="winch_name")
    for q in (-1, 1):
        m.rod("trim", (q * 2.2, 3.9, -1.5), (q * 3.4, 0.4, 1.6), 0.18, RED if q > 0 else M.black, "winch_wire")
    fairlead(m, -4.9)
    hook(m, -1.9, -6.0)


def winch_rope(m):
    """Synthetic rope: half the weight, and it floats."""
    cradle(m, 5.0, mat=M.flat((120, 123, 130), 0.06))
    drum(m, 2.2, -2.4, 2.0, 1.2, M.slats((250, 142, 40), (206, 104, 20), 0.6, 0.3, vertical=True))
    silver = M.brushed((196, 199, 205))
    P.tube(m, "trim", (2.4, 2.2, -2.4), (4.8, 2.2, -2.4), 1.5, silver, 12, "winch_motor")
    for x in (2.8, 3.4, 4.0, 4.6):
        m.ring("trim", (x, 2.2, -2.4), 1.4, 1.75, 0.12, 12, silver, 0, "motor_fin", "mfin")
    P.tube(m, "trim", (-4.8, 2.2, -2.4), (-2.4, 2.2, -2.4), 1.6, silver, 12, "winch_gears")
    P.tube(m, "trim", (-5.0, 2.2, -2.4), (-4.8, 2.2, -2.4), 0.9, ORANGE, 10, "gear_cap")
    m.box("trim", -5.0, 3.9, -3.2, 5.0, 4.3, -1.6, silver, name="winch_brace")
    fairlead(m, -4.9, False)
    hook(m, -1.5, -5.9, ORANGE)


def winch_hydraulic(m):
    """Runs off the steering pump, and doesn't mind doing it all day."""
    cradle(m, 5.4, -4.8, 0.2)
    drum(m, 2.6, -2.3, 2.2, 1.35, CABLE)
    P.tube(m, "trim", (-5.2, 2.6, -2.3), (-2.7, 2.6, -2.3), 1.95, YELLOW, 12, "winch_gears")
    m.box("trim", 2.8, 0.7, -3.8, 4.4, 4.4, -0.8, YELLOW, name="winch_motor")
    P.tube(m, "trim", (4.4, 2.6, -2.3), (5.4, 2.6, -2.3), 1.3, M.iron, 10, "winch_motor")
    for y in (3.4, 1.8):
        P.tube(m, "trim", (3.6, y, -0.8), (3.6, y, -0.1), 0.45, M.chrome, 8, "hose_end", "hend")
        m.rod("trim", (3.6, y, -0.2), (4.6, y - 1.4, 3.4), 0.32, M.black, "winch_hose")
    m.box("trim", -2.6, 4.4, -2.9, 2.6, 4.9, -1.7, YELLOW, name="winch_brace")
    fairlead(m, -5.1)
    hook(m, -2.0, -6.3, YELLOW)


def winch_recovery(m):
    """Two motors on one drum, off a tank wagon. The truck may give before it does."""
    cradle(m, 6.4, -5.2, 0.6, M.flat((70, 78, 62), 0.09))
    green = M.flat((84, 96, 66), 0.09)
    drum(m, 3.0, -2.4, 2.6, 1.7, CABLE)
    for q in (-1, 1):
        P.tube(m, "trim", (q * 3.1, 3.0, -2.4), (q * 4.4, 3.0, -2.4), 2.4, green, 14, "winch_gears", "wgear")
        P.tube(m, "trim", (q * 4.4, 3.0, -2.4), (q * 6.4, 3.0, -2.4), 1.7, BLACK, 12, "winch_motor", "wmotor")
        for a in range(6):
            u = math.radians(a * 60)
            m.box("trim", q * 4.45 - 0.12, 3.0 + 2.0 * math.sin(u) - 0.24, -2.4 + 2.0 * math.cos(u) - 0.24, q * 4.45 + 0.12, 3.0 + 2.0 * math.sin(u) + 0.24, -2.4 + 2.0 * math.cos(u) + 0.24, M.steel, name="bolt", share="wbolt")
    m.box("trim", -3.2, 5.0, -3.6, 3.2, 5.6, -1.2, green, name="winch_brace")
    m.box("trim", -2.2, 5.58, -3.0, 2.2, 5.72, -1.8, M.hazard(), name="winch_warning")
    fairlead(m, -5.5)
    hook(m, -2.0, -6.7, YELLOW)


# ---------------------------------------------------------------- plows: zero is the ground, under the truck's nose; drawn down

def headgear(m, lamps=True, mat=None):
    """The frame on the truck that the blade's hung from."""
    mat = mat or BLACK
    rails(m, "trim", (5.6, 4.6, 2.2), (5.6, 17.6, -1.6), (0.7, 0.6), mat, "plow_mast")
    m.box("trim", -6.2, 5.2, -1.0, 6.2, 7.0, 1.4, mat, name="plow_mount", split=15)
    m.box("trim", -9.8, 17.0, -2.4, 9.8, 18.2, -1.0, mat, name="plow_crossbar", split=15)
    P.tube(m, "trim", (0, 7.4, -1.6), (0, 14.8, -2.6), 0.85, YELLOW, 10, "plow_ram")
    m.rod("trim", (0, 14.6, -2.6), (0, 17.6, -2.4), 0.45, M.chrome, "plow_ram_rod", square=False)
    rails(m, "trim", (2.4, 17.4, -2.2), (2.8, 10.6, -4.6), 0.2, M.chrome, "plow_chain")
    if lamps:
        for q in (-1, 1):
            m.box("trim", q * 8.4 - 1.7, 18.2, -2.6, q * 8.4 + 1.7, 21.4, -0.4, BLACK, name="plow_lamp")
            m.box("lights", q * 8.4 - 1.4, 18.6, -2.85, q * 8.4 + 1.4, 21.0, -2.55, M.lens((240, 246, 255), ribs=0.6, core=(255, 255, 255)), name="plow_lamp_lens")


def push_arms(m, zb, mat=None):
    """What pushes the blade: a triangle, hinged under the truck's nose."""
    mat = mat or BLACK
    rails(m, "move", (5.0, 4.6, 0.4), (1.6, 3.4, zb + 1.0), (0.9, 0.7), mat, "plow_arm")
    m.box("move", -3.2, 2.8, zb + 0.4, 3.2, 4.6, zb + 1.6, mat, name="plow_pivot")
    m.box("move", -3.8, 4.2, zb * 0.45 - 0.5, 3.8, 5.0, zb * 0.45 + 0.5, mat, name="plow_brace")
    rails(m, "move", (3.4, 4.6, zb * 0.5), (7.0, 6.0, zb + 2.0), 0.5, M.chrome, "plow_angle_ram", square=False)


def curve(h, deep=2.6, n=6, z=0.0, lean=0.0):
    """A blade from the side: from its cutting edge up and round, [(y, z)]; its hollow faces the front."""
    return [(0.5 + (h - 0.5) * i / n, z + deep * (1 - (2 * i / n - 1) ** 2) * 0.9 - (1.4 if i == n else 0.35 * (i == n - 1)) - lean * i / n) for i in range(n + 1)]


def blade(m, xs, prof, mat, bone="move_paint", ribs=True, edge=True, name="plow_blade"):
    """`xs` is [(x, how far forward, how much taller)] along it, its profile the same all the way."""
    for (xa, za, ka), (xb, zb, kb) in zip(xs, xs[1:]):
        for (ya, da), (yb, db) in zip(prof, prof[1:]):
            q = [(xa, ya * ka, za + da), (xb, ya * kb, zb + da), (xb, yb * kb, zb + db), (xa, yb * ka, za + db)]
            m.surface(bone, q, mat, out=(0, 0, -1), name=name, back=mat)
        if edge:
            m.surface("move", [(xa, 0.05, za + prof[0][1] - 0.15), (xb, 0.05, zb + prof[0][1] - 0.15), (xb, 1.7, zb + prof[0][1] - 0.05), (xa, 1.7, za + prof[0][1] - 0.05)], M.steel, out=(0, 0, -1), name="plow_edge", back=M.steel)
    if ribs:
        for (xa, za, ka), (xb, zb, kb) in zip(xs, xs[1:]):
            n = max(1, round(math.hypot(xb - xa, zb - za) / 4.6))
            for i in range(n):
                k = (i + 0.5) / n
                x, z, t = xa + (xb - xa) * k, za + (zb - za) * k, ka + (kb - ka) * k
                for (ya, da), (yb, db) in zip(prof, prof[1:]):
                    m.rod("move", (x, ya * t, z + da + 0.55), (x, yb * t, z + db + 0.55), (0.3, 0.45), BLACK, "plow_rib")


def markers(m, xs, y):
    for x, z in xs:
        m.rod("move", (x, y, z), (x, y + 7.0, z), 0.22, ORANGE, "plow_marker")
        m.box("move", x - 0.4, y + 6.4, z - 0.4, x + 0.4, y + 7.4, z + 0.4, ORANGE, name="plow_marker")


def feet(m, at):
    for x, z in at:
        m.rod("move", (x, 0.6, z), (x, 5.0, z), 0.35, M.steel, "plow_shoe_post")
        P.tube(m, "move", (x, 0.0, z), (x, 0.6, z), 1.2, M.iron, 10, "plow_shoe", "pshoe")


def plow_straight(m):
    """The plow everybody's neighbour has, set to throw it all to the right."""
    headgear(m)
    push_arms(m, -7.4)
    w, lean = 17.4, 0.12
    xs = [(x, -10.2 + x * lean, 1.0) for x in np.linspace(-w, w, 6)]
    blade(m, xs, curve(11.0), PAINT)
    m.surface("move", [(-w, 10.9, xs[0][1] - 1.3), (w, 10.9, xs[-1][1] - 1.3), (w, 11.9, xs[-1][1] - 2.4), (-w, 11.9, xs[0][1] - 2.4)], RUB, out=(0, 0.3, -1), name="plow_deflector", back=RUB)
    markers(m, ((-w + 0.4, xs[0][1] - 0.4), (w - 0.4, xs[-1][1] - 0.4)), 11.0)
    feet(m, ((-9, -7.4), (9, -5.2)))


def plow_v(m):
    """Two wings to a point: straight through a drift, and half of it to each side."""
    headgear(m)
    push_arms(m, -7.0)
    w = 17.4
    xs = [(-w, -6.6, 1.12), (-w * 0.5, -10.6, 1.0), (0, -14.6, 0.92), (w * 0.5, -10.6, 1.0), (w, -6.6, 1.12)]
    blade(m, xs, curve(10.8, 2.2), PAINT)
    m.box("move", -0.7, 0.3, -15.6, 0.7, 9.8, -14.0, M.steel, name="plow_nose")
    rails(m, "move", (1.8, 4.6, -7.0), (8.6, 6.0, -7.0), 0.55, M.chrome, "plow_angle_ram", square=False)
    markers(m, ((-w + 0.4, -6.8), (w - 0.4, -6.8)), 12.0)
    feet(m, ((-7, -7.6), (7, -7.6)))


def plow_highway(m):
    """Off a county truck: low at one end, over your head at the other, and it rolls the snow like surf."""
    headgear(m, mat=ORANGE)
    push_arms(m, -7.6, ORANGE)
    w = 19.0
    xs = [(-w + 37.5 * k, -13.4 + 6.0 * k, 0.86 + 0.62 * k) for k in np.linspace(0, 1, 7)]
    blade(m, xs, curve(12.4, 4.0, 8, lean=2.2), ORANGE, "move")
    for k in (0.16, 0.5, 0.84):
        x, z, t = -w + 37.5 * k, -13.4 + 6.0 * k, 0.86 + 0.62 * k
        m.rod("move", (x, 9.6 * t, z + 3.0), (x * 0.4, 4.4, -6.6), 0.55, BLACK, "plow_stay")
    markers(m, ((-w + 0.5, -14.0),), 10.6)
    feet(m, ((-8, -7.2), (8, -5.0)))
    m.box("move", -7.0, 5.6, -10.2 + 3.4, 7.0, 7.6, -10.2 + 3.7, M.hazard(), name="plow_hazard")


def plow_box(m):
    """A pusher: with ends on it, so nothing gets away. For parking lots."""
    headgear(m)
    push_arms(m, -7.4)
    w = 17.8
    blade(m, [(x, -9.4, 1.0) for x in np.linspace(-w, w, 6)], [(0.5, 0.6), (4.0, 0.9), (8.0, 0.9), (11.6, 0.3)], PAINT, edge=False)
    m.box("move", -w, 0.0, -9.6, w, 1.8, -8.8, RUB, name="plow_rubber", split=15)
    for q in (-1, 1):
        m.panel("move_paint", [(q * w, 0.8, -8.4), (q * w, 11.6, -8.4), (q * w, 11.6, -11.0), (q * w, 7.0, -19.0), (q * w, 0.8, -19.0)], PAINT, out=(q, 0, 0), name="plow_end", back=PAINT)
        m.box("move", q * w - 0.6, 0.0, -20.0, q * w + 0.6, 1.0, -7.6, M.steel, name="plow_runner", split=15)
        m.box("move", q * (w + 0.1) - 0.1, 2.4, -17.6, q * (w + 0.1) + 0.12, 3.8, -9.6, M.hazard(), name="plow_hazard")
    m.box("move", -w, 11.2, -9.6, w, 12.0, -8.4, BLACK, name="plow_top_rail", split=15)
    markers(m, ((-w + 0.4, -9.0), (w - 0.4, -9.0)), 12.0)


def plow_timber(m):
    """Planks off the barn, shod with whatever was lying about. It moves snow, mostly."""
    headgear(m, lamps=False, mat=M.flat((112, 74, 52), 0.16))
    push_arms(m, -7.4, M.wood((120, 88, 56)))
    w = 16.6
    for i in range(4):
        y = 0.6 + i * 2.5
        m.box("move", -w + (i % 2) * 0.8, y, -9.4 - 0.3 * (i == 3), w - (i % 3) * 0.6, y + 2.3, -8.4, M.wood([(150, 112, 70), (134, 98, 60), (162, 124, 80), (124, 92, 58)][i]), name="plow_plank", split=17)
    for x in (-12, -4, 4, 12):
        m.box("move", x - 0.9, 0.4, -8.4, x + 0.9, 11.0, -7.2, M.wood((112, 82, 52)), name="plow_post")
        for y in (1.8, 4.3, 6.8, 9.3):
            m.box("move", x - 0.3, y - 0.3, -9.75, x + 0.3, y + 0.3, -9.35, M.iron, name="plow_nail", share="pnail")
    m.box("move", -w - 0.2, 0.0, -9.8, w + 0.2, 1.5, -9.3, M.flat((126, 84, 58), 0.2), name="plow_edge", split=17)
    rails(m, "move", (10.0, 9.8, -7.6), (3.2, 4.4, -2.2), 0.6, M.wood((120, 88, 56)), "plow_stay")


# ---------------------------------------------------------------- tow gear: zero is the ground, under the truck's tail

def receiver(m, y=6.4):
    """A square tube across under the back, with a socket in the middle of it."""
    P.tube(m, "trim", (-10.6, y, -1.4), (10.6, y, -1.4), 0.9, BLACK, 8, "receiver_tube")
    rails(m, "trim", (10.0, y + 0.8, -1.4), (10.0, y + 1.6, -9.0), (0.5, 1.2), BLACK, "receiver_arm")
    m.box("trim", -1.7, y - 1.2, -3.4, 1.7, y + 1.2, 2.6, BLACK, name="receiver")
    m.box("trim", -2.0, y - 1.5, 2.0, 2.0, y + 1.5, 2.8, IRON, name="receiver_collar")
    for q in (-1, 1):
        m.ring("trim", (q * 3.2, y - 1.6, 0.0), 0.5, 0.9, 0.2, 8, M.steel, 2, "chain_loop", "cloop")
    m.box("trim", 4.4, y - 1.8, -0.8, 6.4, y - 0.4, 0.6, BLACK, name="wiring_socket")
    m.box("trim", 4.6, y - 1.6, 0.5, 6.2, y - 0.6, 0.9, M.flat((40, 104, 196), 0.05), name="wiring_flap")
    m.rod("trim", (-2.4, y, 1.4), (2.4, y, 1.4), 0.26, M.chrome, "hitch_pin")


def tow_ball(m):
    """A receiver hitch and a ball, for trailers."""
    receiver(m)
    m.box("move", -1.0, 5.6, 1.6, 1.0, 7.2, 5.6, IRON, name="ball_shank")
    m.box("move", -1.5, 6.8, 2.8, 1.5, 7.9, 5.6, IRON, name="ball_bar")
    P.tube(m, "move", (0, 7.9, 4.0), (0, 8.8, 4.0), 0.65, M.chrome, 8, "ball_neck")
    P.tube(m, "move", (0, 8.8, 4.0), (0, 10.8, 4.0), 1.2, M.chrome, 12, "ball")


def tow_hook(m):
    """A forged hook on a swivel, and a strap to put on somebody else's."""
    receiver(m)
    m.box("trim", -1.0, 5.6, 1.6, 1.0, 7.2, 4.4, IRON, name="hook_shank")
    P.tube(m, "trim", (0, 6.4, 4.2), (0, 6.4, 5.6), 0.9, RED, 10, "hook_swivel")
    m.ring("trim", (0, 5.4, 7.0), 0.8, 1.7, 0.45, 12, RED, 0, "tow_hook", "bighook", start=-50, arc=250)
    m.box("trim", -0.3, 6.2, 5.5, 0.3, 6.8, 8.0, M.steel, name="hook_latch")
    # the strap, coiled over the receiver
    strap = M.flat((250, 214, 52), 0.05)
    for i, (r, x) in enumerate(((1.9, -6.4), (1.9, -7.6))):
        m.ring("move", (x, 8.8, 1.2), r - 0.6, r + 0.2, 0.5, 14, strap, 0, "tow_strap", "strapring")
    m.box("move", -8.3, 6.8, 0.7, -5.8, 7.4, 1.7, BLACK, name="strap_hanger")


def cradle_arm(m, mat, y=3.6):
    """The lift: an arm out from under the back, and a crossbar with a pocket for each front wheel."""
    m.box("trim", -1.4, y - 0.9, -8.0, 1.4, y + 0.9, 9.0, mat, name="lift_arm", split=15)
    m.box("trim", -1.0, y - 0.6, 8.0, 1.0, y + 0.6, 12.4, M.chrome, name="lift_slide")
    m.box("trim", -10.6, y - 0.8, 12.0, 10.6, y + 0.8, 13.6, mat, name="lift_crossbar", split=15)
    for q in (-1, 1):
        for z in (10.2, 17.4):
            m.box("trim", min(q * 7.0, q * 12.6), y - 1.0, z - 0.6, max(q * 7.0, q * 12.6), y + 0.4, z + 0.6, IRON, name="wheel_grid")
        m.box("trim", q * 9.8 - 0.8, y - 0.9, 10.2, q * 9.8 + 0.8, y + 0.2, 17.4, IRON, name="wheel_grid")
        m.box("trim", q * 12.4 - 0.5, y - 0.8, 10.2, q * 12.4 + 0.5, y + 1.6, 17.4, YELLOW, name="wheel_stop")


def tow_boom(m):
    """A wheel lift and a boom, with a light on its mast. The bed's what holds it up, so nothing with a roof on its back."""
    rails(m, "body", (6.4, 5.0, -14.0), (2.0, 27.0, -14.6), (1.1, 1.3), EDGED, "mast")
    m.box("body", -7.6, 14.0, -15.4, 7.6, 16.4, -12.6, EDGED, name="mast_cross", split=16)
    m.box("body", -3.0, 26.0, -16.0, 3.0, 28.4, -12.8, EDGED, name="mast_head")
    # the boom
    m.rod("body", (0, 27.0, -14.0), (0, 30.6, 1.4), (1.5, 1.4), PAINT, "boom")
    m.rod("trim", (0, 30.2, 0.4), (0, 31.6, 6.0), (1.0, 0.95), M.chrome, "boom_slide")
    P.tube(m, "trim", (-1.4, 31.6, 6.4), (1.4, 31.6, 6.4), 1.3, IRON, 12, "boom_sheave")
    m.rod("trim", (0, 17.0, -13.0), (0, 28.6, -4.4), 0.8, M.chrome, "boom_ram", square=False)
    P.tube(m, "trim", (0, 16.4, -13.4), (0, 23.4, -8.2), 1.15, YELLOW, 10, "boom_cylinder")
    m.rod("trim", (0, 31.4, 7.6), (0, 21.4, 8.0), 0.2, CABLE, "boom_cable")
    m.ring("trim", (0, 19.8, 8.0), 0.7, 1.4, 0.35, 10, RED, 0, "boom_hook", "bhook", start=-60, arc=250)
    m.box("trim", -0.6, 20.8, 7.4, 0.6, 22.2, 8.6, RED, name="boom_hook")
    m.rod("trim", (0, 30.0, 0.0), (0, 18.6, -15.2), 0.18, CABLE, "boom_cable")
    drum(m, 18.4, -16.8, 2.4, 1.2, CABLE)
    P.tube(m, "trim", (2.8, 18.4, -16.8), (4.8, 18.4, -16.8), 1.4, BLACK, 10, "winch_motor")
    cradle_arm(m, YELLOW)
    m.box("trim", -5.6, 28.4, -15.4, 5.6, 29.2, -13.4, BLACK, name="beacon_bar")
    for q in (-1, 1):
        P.tube(m, "trim", (q * 4.2, 29.2, -14.4), (q * 4.2, 31.0, -14.4), 1.1, M.amber_plain, 10, "beacon", "tbeacon")
        m.box("lights", q * 5.0 - 1.1, 24.6, -12.8, q * 5.0 + 1.1, 26.4, -12.3, M.lens((240, 246, 255), core=(255, 255, 255)), name="work_lamp")
        m.rod("trim", (q * 5.0, 25.6, -13.2), (q * 2.4, 25.6, -14.2), 0.3, BLACK, "lamp_arm")


def tow_crane(m):
    """How it was done in 1930: two girders, a hand winch and a chain with a hook."""
    iron = M.flat((132, 44, 38), 0.12)
    rails(m, "trim", (7.0, 5.4, -13.0), (1.4, 30.0, 3.4), (0.7, 1.2), iron, "crane_leg")
    rails(m, "trim", (6.6, 5.4, -23.0), (1.6, 27.0, 1.0), (0.5, 0.7), iron, "crane_stay")
    for k in (0.25, 0.5, 0.75):
        y, z, x = 5.4 + 24.6 * k, -13.0 + 16.4 * k, 7.0 - 5.6 * k
        m.box("trim", -x, y - 0.5, z - 0.5, x, y + 0.5, z + 0.5, iron, name="crane_rung")
    P.tube(m, "trim", (-1.8, 30.0, 4.0), (1.8, 30.0, 4.0), 1.5, IRON, 12, "crane_wheel")
    m.rod("trim", (0, 30.0, 5.4), (0, 14.6, 5.6), 0.28, M.on(M.steel, M.slats((150, 153, 160), (74, 76, 82), 0.8, 0.45, vertical=True)), "crane_chain")
    m.ring("trim", (0, 12.6, 5.6), 0.9, 1.8, 0.45, 12, IRON, 0, "crane_hook", "chook", start=-60, arc=250)
    m.box("trim", -0.7, 13.8, 4.9, 0.7, 15.0, 6.3, IRON, name="crane_hook")
    m.rod("trim", (0, 30.0, 2.6), (0, 12.6, -11.4), 0.24, M.steel, "crane_chain")
    drum(m, 11.8, -11.8, 3.2, 1.3, M.slats((150, 153, 160), (74, 76, 82), 0.8, 0.4, vertical=True))
    m.ring("trim", (6.6, 11.8, -11.8), 0.6, 2.8, 0.3, 16, iron, 0, "crane_gear", "cgear")
    m.rod("trim", (7.2, 11.8, -11.8), (7.2, 15.6, -9.6), 0.35, M.steel, "crane_crank")
    m.rod("trim", (7.0, 15.4, -9.7), (9.4, 15.4, -9.7), 0.45, M.wood((150, 106, 62)), "crane_grip", square=False)
    # a beam and two chains to go round an axle
    cradle_arm(m, M.wood((142, 104, 66)))
    for q in (-1, 1):
        m.rod("trim", (0, 12.0, 5.8), (q * 8.4, 4.4, 12.8), 0.24, M.on(M.steel, M.slats((150, 153, 160), (74, 76, 82), 0.8, 0.45, vertical=True)), "sling_chain")


def tow_fifth(m):
    """A fifth wheel on a frame of its own, for a gooseneck's kingpin or a semi's. Zero is under the pin."""
    top = 17.6
    rails(m, "trim", (8.0, 5.0, -7.4), (8.0, 11.4, -6.4), (0.9, 0.8), BLACK, "fifth_leg")
    rails(m, "trim", (8.0, 5.0, 7.4), (8.0, 11.4, 6.4), (0.9, 0.8), BLACK, "fifth_leg")
    for q in (-1, 1):
        m.box("trim", q * 8.0 - 1.0, 10.8, -8.0, q * 8.0 + 1.0, 12.4, 8.0, BLACK, name="fifth_rail", split=17)
        m.panel("trim", [(q * 7.6, 12.2, -3.0), (q * 7.6, 16.4, -1.0), (q * 7.6, 16.4, 1.0), (q * 7.6, 12.2, 3.0)], IRON, out=(q, 0, 0), name="fifth_ear", back=IRON)
    P.tube(m, "trim", (-8.6, 15.4, 0), (8.6, 15.4, 0), 0.6, M.steel, 8, "fifth_pin")
    greased = M.flat((56, 58, 63), 0.18)
    # the plate: a horseshoe, open to the back
    m.box("trim", -7.6, top - 0.9, -6.0, 7.6, top, 1.6, greased, name="fifth_plate")
    for q in (-1, 1):
        m.box("trim", min(q * 1.4, q * 7.6), top - 0.9, 1.6, max(q * 1.4, q * 7.6), top, 5.4, greased, name="fifth_plate")
        m.box("trim", min(q * 3.4, q * 7.0), top - 1.2, 5.4, max(q * 3.4, q * 7.0), top - 0.3, 8.0, greased, rot=(14, 0, 0), name="fifth_ramp")
    m.box("trim", -1.3, top - 0.8, -1.2, 1.3, top + 0.05, 1.4, M.void, name="fifth_jaw")
    m.rod("trim", (6.0, top - 1.8, -2.0), (11.4, top - 1.8, -2.0), 0.35, RED, "fifth_handle")
    bolts(m, (-8.0, 8.0), 12.5, (-6.8, -4.4, 4.4, 6.8))


# ---------------------------------------------------------------- light bars: over the windshield; zero is its top edge

def lamp_glow(m, x0, y0, x1, y1, z, c=(252, 253, 255)):
    """What's there when it's lit."""
    m.box("move", x0 - 0.06, y0 - 0.06, z - 0.12, x1 + 0.06, y1 + 0.06, z + 0.02, M.flat(c, 0.0, edged=False), name="lit", ao=0, shades=False)


def lightbar_led(m):
    """Forty watts of tomorrow in an aluminium stick."""
    w = 10.4
    m.box("trim", -w, 1.0, -2.0, w, 3.4, 0.4, M.brushed((56, 58, 63)), name="light_bar", split=15)
    for y in (1.3, 2.0, 2.7):
        m.box("trim", -w + 0.2, y, 0.38, w - 0.2, y + 0.3, 0.8, BLACK, name="light_bar_fin", split=15)
    n = 12
    s = 2 * (w - 0.5) / n
    for i in range(n):
        x = -w + 0.5 + s * i
        m.box("trim", x + 0.08, 1.4, -2.2, x + s - 0.08, 3.0, -1.95, M.lens((206, 214, 226), ribs=0, core=(236, 226, 150)), name="led", share="led")
        lamp_glow(m, x + 0.08, 1.4, x + s - 0.08, 3.0, -2.2)
    for q in (-1, 1):
        m.box("trim", q * (w - 1.0) - 0.4, -0.8, -1.4, q * (w - 1.0) + 0.4, 1.2, 0.0, BLACK, name="light_bar_foot")


def lightbar_curved(m):
    """The same, bent to follow the roof, and twice as many of them."""
    pts = [(12.6 * math.sin(math.radians(a)) / math.sin(math.radians(30)), -2.4 + 3.4 * (1 - math.cos(math.radians(a))) / (1 - math.cos(math.radians(30)))) for a in np.linspace(-30, 30, 9)]
    for (xa, za), (xb, zb) in zip(pts, pts[1:]):
        o = (0, 0, -1)
        for z, mat, y0, y1 in ((0.0, M.lens((206, 214, 226), ribs=0.6, core=(236, 226, 150)), 1.3, 3.5),):
            m.surface("trim", [(xa, y0, za), (xb, y0, zb), (xb, y1, zb), (xa, y1, za)], mat, out=o, name="led")
        m.surface("move", [(xa, 1.35, za - 0.12), (xb, 1.35, zb - 0.12), (xb, 3.45, zb - 0.12), (xa, 3.45, za - 0.12)], M.flat((252, 253, 255), 0.0, edged=False), out=o, name="lit")
        m.rod("trim", (xa, 3.7, za + 1.0), (xb, 3.7, zb + 1.0), (1.0, 0.35), BLACK, "light_bar")
        m.rod("trim", (xa, 1.0, za + 1.0), (xb, 1.0, zb + 1.0), (1.0, 0.35), BLACK, "light_bar")
        m.surface("trim", [(xa, 0.8, za + 1.9), (xb, 0.8, zb + 1.9), (xb, 3.9, zb + 1.9), (xa, 3.9, za + 1.9)], BLACK, out=(0, 0, 1), name="light_bar")
    m.box("trim", -0.3, 1.3, -2.55, 0.3, 3.5, -2.2, BLACK, name="light_bar_rib")
    for q in (-1, 1):
        m.box("trim", q * 11.6 - 0.45, -0.8, -0.4, q * 11.6 + 0.45, 1.0, 1.2, IRON, name="light_bar_foot")


def lightbar_round(m):
    """Four rally lamps on a tube. The moths will talk."""
    m.rod("trim", (-10.4, 0.6, -0.4), (10.4, 0.6, -0.4), 0.5, BLACK, "light_tube", square=False)
    for q in (-1, 1):
        m.rod("trim", (q * 10.2, 0.6, -0.4), (q * 11.2, -1.0, 0.8), 0.5, BLACK, "light_tube", square=False)
    glass = M.lens((250, 226, 120), ribs=0.7, core=(255, 250, 214))
    for x in (-8.4, -2.9, 2.9, 8.4):
        P.lathe(m, "trim", (x, 3.4, -2.2), [(0, 2.35), (0.6, 2.3), (1.6, 1.8), (2.4, 0.9)], 14, M.chrome, "rally_lamp")
        P.roundel(m, "trim", (x, 3.4, -2.25), 2, -1, 2.2, glass, "rally_glass", "rglass")
        P.roundel(m, "move", (x, 3.4, -2.42), 2, -1, 2.1, M.on(M.flat((255, 240, 170), 0.0, edged=False), M.dots((255, 255, 250), [(0.5, 0.5)], 0.6)), "lit", "rlit", ao=0)
        P.roundel(m, "trim", (x, 3.4, 0.2), 2, 1, 0.95, M.chrome, "rally_lamp", "rback")
        m.box("trim", x - 0.4, 0.8, -1.4, x + 0.4, 1.6, -0.4, BLACK, name="rally_bracket")


def lightbar_beacon(m):
    """Amber, turning. For road crews, plow drivers and anyone who'd like to look busy."""
    m.box("trim", -9.0, 0.6, -1.6, 9.0, 1.7, 1.6, BLACK, name="light_bar", split=15)
    amber = M.flat((232, 142, 30), 0.03, edged=False)
    for q in (-1, 1):
        m.box("trim", min(q * 3.0, q * 8.8), 1.7, -1.5, max(q * 3.0, q * 8.8), 4.1, 1.5, M.on(amber, M.slats((240, 156, 44), (206, 118, 20), 0.6, 0.3, vertical=True)), name="beacon")
        m.box("move", min(q * 2.9, q * 8.9), 1.8, -1.62, max(q * 2.9, q * 8.9), 4.2, 1.62, M.on(M.flat((255, 176, 50), 0.0, edged=False), M.slats((255, 206, 96), (255, 160, 30), 1.2, 0.5, vertical=True)), name="lit", ao=0, shades=False)
        m.box("trim", q * 7.8 - 0.5, -0.8, -0.8, q * 7.8 + 0.5, 0.7, 0.8, IRON, name="light_bar_foot")
    m.box("trim", -2.8, 1.7, -1.2, 2.8, 3.2, 1.2, M.steel, name="beacon_speaker")
    m.box("trim", -2.4, 1.9, -1.35, 2.4, 3.0, -1.15, M.slats((52, 54, 60), (22, 23, 26), 0.5, 0.25), name="beacon_grille")


def lightbar_spots(m):
    """Two searchlights on swivels, one for each side of the road."""
    m.box("trim", -10.6, 0.2, -0.7, 10.6, 0.9, 0.7, M.steel, name="light_rail", split=15)
    glass = M.lens((226, 234, 246), ribs=0, core=(255, 255, 255))
    for q in (-1, 1):
        x = q * 7.6
        m.box("trim", x - 0.6, 0.8, -0.6, x + 0.6, 1.8, 0.6, M.chrome, name="spot_swivel")
        for s in (-1, 1):
            m.box("trim", x + s * 2.75 - 0.2, 1.6, -0.5, x + s * 2.75 + 0.2, 4.8, 0.5, M.chrome, name="spot_fork", share="sfork")
        m.box("trim", x - 2.9, 1.5, -0.5, x + 2.9, 2.0, 0.5, M.chrome, name="spot_fork")
        P.lathe(m, "trim", (x, 4.6, -2.2), [(0, 2.6), (1.4, 2.6), (3.0, 2.0), (4.0, 1.0)], 14, M.flat((52, 54, 60), 0.05), "spotlight")
        P.roundel(m, "trim", (x, 4.6, 1.8), 2, 1, 1.05, M.flat((52, 54, 60), 0.05), "spotlight", "sback")
        P.roundel(m, "trim", (x, 4.6, -2.25), 2, -1, 2.45, glass, "spot_glass", "sglass")
        P.roundel(m, "move", (x, 4.6, -2.42), 2, -1, 2.3, M.flat((252, 253, 255), 0.0, edged=False), "lit", "slit", ao=0)
        m.box("trim", q * 10.0 - 0.5, -0.9, -0.6, q * 10.0 + 0.5, 0.3, 0.6, IRON, name="light_bar_foot")


def lightbar_lanterns(m):
    """Three barn lanterns on a beam. They won't blind anybody, but they've got manners."""
    m.box("trim", -10.0, 0.2, -1.0, 10.0, 1.4, 0.8, M.wood((128, 94, 58)), name="light_beam", split=15)
    brass = M.flat((190, 146, 70), 0.08)
    for x in (-7.6, 0, 7.6):
        m.box("trim", x - 1.6, 1.4, -1.6, x + 1.6, 2.0, 1.4, brass, name="lantern_base")
        m.box("trim", x - 1.3, 2.0, -1.4, x + 1.3, 4.8, 1.2, M.flat((224, 196, 128), 0.05), name="lantern_glass")
        m.box("move", x - 1.38, 2.0, -1.5, x + 1.38, 4.85, 1.3, M.on(M.flat((255, 214, 120), 0.0, edged=False), M.dots((255, 250, 214), [(0.5, 0.4)], 0.7)), name="lit", ao=0, shades=False)
        for a in (-1, 1):
            for b in (-1.5, 1.3):
                m.box("trim", x + a * 1.45 - 0.16, 2.0, b - 0.16, x + a * 1.45 + 0.16, 4.8, b + 0.16, brass, name="lantern_post", share="lpost")
        m.box("trim", x - 1.6, 4.8, -1.7, x + 1.6, 5.3, 1.5, brass, name="lantern_cap")
        m.box("trim", x - 0.8, 5.3, -0.9, x + 0.8, 6.1, 0.7, brass, name="lantern_cap")
    for q in (-1, 1):
        m.box("trim", q * 9.0 - 0.5, -0.9, -0.6, q * 9.0 + 0.5, 0.3, 0.6, IRON, name="light_bar_foot")


# ---------------------------------------------------------------- where it all goes

TRUCKS = ("pickup_frame", "off_road_frame", "hauler_frame", "multi_axle_frame", "van_frame")
FIFTH = {"pickup_frame": 1.0, "hauler_frame": 7.0, "multi_axle_frame": -8.0}  # how far behind the back axle a fifth wheel's pin is


def places(f):
    """{slot: [...]} for a truck's frame, as in custom_dims.places."""
    at = lambda y, z: [("", 0, y, z, False, False)]
    if f.rig:  # its fifth wheel is just ahead of the middle of its back axles
        return {"winch": at(14.4, f.nose), "plow": at(0, f.nose), "tow_gear": at(0, f.tail), "light_bar": at(f.size.eave + 0.6, f.cowl + f.cabin.head[0] - 0.8),
                "fifth_wheel": at(0, round((f.back[0] + f.back[-1]) / 2 - 1.0, 2))}
    if f.id not in TRUCKS:
        return {}
    out = {"winch": at(8.6, f.nose), "plow": at(0, f.nose), "tow_gear": at(0, f.tail), "light_bar": at(f.size.eave + 0.6, f.cowl + 6.4)}
    if f.id in FIFTH:
        out["fifth_wheel"] = at(0, f.axles[1] + FIFTH[f.id])
    return out


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.startswith(("winch_", "plow_", "tow_", "lightbar_")) and callable(v)}
