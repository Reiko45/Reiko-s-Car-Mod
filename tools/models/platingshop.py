"""Where metal's made to shine: the buffing wheel, the plating tank with its hoist and rectifier, and the engraver's bench. Each has a
lit one too, for when somebody's at it."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import Block, T, cab, desk, face, pole, screws, turn
from tuning import dial

IRON = M.flat((92, 96, 103), 0.07)
WORN = M.flat((66, 68, 73), 0.09)
GREEN = M.coat((52, 112, 86), 0.6)
GRAY = M.coat((150, 156, 164), 0.5)
DARK = M.coat((50, 55, 63), 0.5)
CREAM = M.coat((226, 218, 194), 0.5)
COPPER = M.brushed((204, 122, 76))
BUTTON = {"red": M.flat((206, 40, 34), 0.04), "green": M.flat((62, 176, 92), 0.04)}


def cotton(c, spin):
    """A wheel sewn out of rounds of cotton, seen from its side: stitches round it, unless it's spinning."""
    def f(F, rgba):
        y, z = F.y - c[1], F.z - c[2]
        r, a = np.hypot(y, z), np.arctan2(z, y)
        rgba[..., :3] = np.array((236, 226, 204), float) * (0.93 + 0.07 * np.sin(r * 5.5))[..., None]
        if spin:
            rgba[..., :3] *= (0.95 + 0.05 * np.sin(r * 11 + 1))[..., None]
        else:
            for at, n in ((1.7, 10), (2.8, 16)):
                rgba[(np.abs(r - at) < 0.14) & (np.mod(a * n / math.pi, 1) < 0.55), :3] = (150, 136, 112)
        rgba[r > 3.7, :3] = np.array((150, 104, 66)) * (0.92 + 0.08 * np.sin(a[r > 3.7] * 26))[..., None]
        rgba[..., 3] = 255
    return f


def tread(F, rgba):
    rgba[..., :3] = np.array((160, 114, 74), float) * (0.9 + 0.1 * np.mod(np.sin(np.floor(F.a * 5) * 12.9 + np.floor(F.b * 3) * 7.7) * 4375.5, 1.0))[..., None]
    rgba[..., 3] = 255


def buffer(id, title, spin):
    """A motor on a pedestal with a cotton wheel on either end, a tray for compound, and a lamp."""
    m = Block(id, title)
    cab(m, -5.4, 5.4, 0.0, 1.0, -4.6, 4.8, 0.7, M.black, name="foot")
    for x in (-4.4, 4.4):
        for z in (-3.6, 3.8):
            P.tube(m, T, (x, 1.0, z), (x, 1.35, z), 0.45, M.steel, 6, "foot_bolt", "foot_bolt")
    cab(m, -2.6, 2.6, 1.0, 9.6, -2.0, 2.4, 0.8, GREEN, name="pedestal")
    for y, c in ((4.8, "green"), (3.2, "red")):
        P.tube(m, T, (0, y, -2.4), (0, y, -1.9), 0.62, BUTTON[c], 12, "button_" + c)
    # the motor, with its fins, and the shaft
    P.tube(m, T, (-3.4, 11.4, 0.2), (3.4, 11.4, 0.2), 2.5, GREEN, 20, "motor")
    for x in (-3.7, 3.4):
        P.tube(m, T, (x, 11.4, 0.2), (x + 0.3, 11.4, 0.2), 2.65, IRON, 20, "motor_end", "motor_end")
    for i in range(6):
        P.tube(m, T, (-2.2 + i * 0.85, 11.4, 0.2), (-2.05 + i * 0.85, 11.4, 0.2), 2.66, GREEN, 20, "fin", "fin")
    P.tube(m, T, (-7.7, 11.4, 0.2), (7.7, 11.4, 0.2), 0.42, M.steel, 10, "shaft")
    for s in (-1, 1):
        c = (s * 5.9, 11.4, 0.2)
        for k in range(3):
            x = c[0] + (k - 1) * 0.58
            P.tube(m, T, (x - 0.27, 11.4, 0.2), (x + 0.27, 11.4, 0.2), 4.35 - 0.12 * (k != 1), tread, 26, "wheel%d" % k, "wheel%d" % k)
            P.roundel(m, T, (x + s * 0.275, 11.4, 0.2), 0, s, 4.35 - 0.12 * (k != 1), cotton(c, spin), "wheel_side")
        P.roundel(m, T, (c[0] - s * 0.86, 11.4, 0.2), 0, -s, 4.2, cotton(c, spin), "wheel_back")
        P.tube(m, T, (s * 6.75, 11.4, 0.2), (s * 7.05, 11.4, 0.2), 1.0, M.steel, 14, "flange", "flange")
        P.tube(m, T, (s * 7.05, 11.4, 0.2), (s * 7.55, 11.4, 0.2), 0.62, M.gold, 6, "nut", "nut")
        # a hood over the back of it
        for i in range(6):
            a, b = (math.radians(60 + (i + d) * 25) for d in (0, 1))
            m.panel(T, [(c[0] - 1.3, 11.4 + math.sin(a) * 4.9, 0.2 + math.cos(a - math.pi / 2) * 0 + math.cos(math.pi - a) * 4.9), (c[0] + 1.3, 11.4 + math.sin(a) * 4.9, 0.2 + math.cos(math.pi - a) * 4.9),
                        (c[0] + 1.3, 11.4 + math.sin(b) * 4.9, 0.2 + math.cos(math.pi - b) * 4.9), (c[0] - 1.3, 11.4 + math.sin(b) * 4.9, 0.2 + math.cos(math.pi - b) * 4.9)],
                    GREEN, out=(0, math.sin((a + b) / 2), math.cos(math.pi - (a + b) / 2)), name="hood", back=IRON)
    # the tray: a bar of brown compound, one of white, and a rag
    cab(m, -3.4, 3.4, 8.6, 9.0, -4.9, -1.9, 0.4, IRON, name="tray", bottom=True)
    for x0, x1, z0, z1 in ((-3.4, 3.4, -4.9, -4.6), (-3.4, -3.1, -4.9, -1.9), (3.1, 3.4, -4.9, -1.9)):
        m.box(T, x0, 9.0, z0, x1, 9.4, z1, IRON, name="tray_lip")
    m.box(T, -2.8, 9.0, -4.2, -0.6, 9.8, -3.1, M.flat((132, 84, 48), 0.08), name="tripoli")
    m.box(T, 0.4, 9.0, -4.3, 2.6, 9.7, -3.3, M.flat((222, 164, 160), 0.07), name="rouge")
    # a lamp on a bent arm
    m.rod(T, (0, 13.8, 1.8), (0, 16.6, 2.6), 0.2, M.steel, "lamp_arm")
    m.rod(T, (0, 16.6, 2.6), (0, 17.6, -0.6), 0.2, M.steel, "lamp_arm2")
    turn(m, 0, -1.4, [(16.4, 1.5), (17.6, 0.7), (18.0, 0.4)], 14, DARK, "lamp_shade")
    P.roundel(m, "lights" if spin else T, (0, 16.45, -1.4), 1, -1, 1.35, M.glow_white if spin else M.flat((206, 204, 190), 0.0, edged=False), "bulb")
    return m


def buffing_wheel():
    return buffer("buffing_wheel", "Buffing Wheel", False)


def buffing_wheel_lit():
    return buffer("buffing_wheel_lit", "Buffing Wheel, Running", True)


def soup(c, lit):
    def f(F, rgba):
        n = 0.5 + 0.5 * np.sin(F.x * 1.1 + 1.3 * np.sin(F.z * 0.8)) * np.cos(F.z * 1.3 + F.x * 0.3)
        rgba[..., :3] = np.array(c, float) * (0.86 + 0.2 * n)[..., None]
        rgba[n > 0.93, :3] = np.minimum(255, np.array(c) * 1.3 + 50)
        if lit:
            k = np.mod(np.sin(np.floor(F.x * 3) * 12.9 + np.floor(F.z * 3) * 78.2) * 43758.5, 1.0)
            rgba[k > 0.86, :3] = (226, 246, 250)
        rgba[..., 3] = 255
    return f


def tank(id, title, lit):
    """Two baths side by side with bars of copper over them, parts hanging on hooks, and a rectifier behind with its dials."""
    m = Block(id, title)
    glow = "lights" if lit else T
    for x in (-6.8, 6.8):
        for z in (-6.6, 1.2):
            m.box(T, x - 0.6, 0.0, z - 0.6, x + 0.6, 1.4, z + 0.6, WORN, name="leg")
    cab(m, -7.8, 7.8, 1.4, 11.0, -7.6, 2.6, 0.7, GRAY, top=False, name="tank")
    for y in (3.4, 8.2):
        cab(m, -7.95, 7.95, y, y + 0.7, -7.75, 2.75, 0.75, IRON, top=False, name="band")
    face(m, -3.9, 3.9, 5.0, 7.4, -7.65, M.label("ACID", (30, 32, 36), None, size=0.26, under=M.flat((244, 196, 40), 0.0, edged=False)), name="warning")
    # the rim, the lining, and what's in them: copper's blue, chrome's brown
    for x0, x1, z0, z1 in ((-7.9, 7.9, -7.7, -6.9), (-7.9, 7.9, 1.9, 2.7), (-7.9, -7.1, -7.0, 2.0), (7.1, 7.9, -7.0, 2.0), (-0.5, 0.5, -7.0, 2.0)):
        m.box(T, x0, 10.4, z0, x1, 11.5, z1, M.flat((40, 44, 50), 0.06), name="rim")
    m.panel(glow, [(-7.1, 10.3, -6.9), (-0.5, 10.3, -6.9), (-0.5, 10.3, 1.9), (-7.1, 10.3, 1.9)], soup((58, 140, 214), lit), out=(0, 1, 0), name="copper_bath", grow=0.0)
    m.panel(glow, [(0.5, 10.3, -6.9), (7.1, 10.3, -6.9), (7.1, 10.3, 1.9), (0.5, 10.3, 1.9)], soup((176, 84, 40), lit), out=(0, 1, 0), name="chrome_bath", grow=0.0)
    # bars across, on insulators, with anodes on the outer ones and a part on the middle one
    for z, share in ((-5.6, "a"), (-2.5, "b"), (0.8, "c")):
        P.tube(m, T, (-7.6, 12.6, z), (7.6, 12.6, z), 0.3, COPPER, 8, "bar", "bar")
        for x in (-7.5, 0.0, 7.5):
            m.box(T, x - 0.4, 11.5, z - 0.4, x + 0.4, 12.4, z + 0.4, M.flat((236, 236, 230), 0.03), name="insulator", share="insulator")
    for x in (-5.6, -3.8, -2.0, 2.0, 3.8, 5.6):
        for z in (-5.6, 0.8):
            m.box(T, x - 0.5, 9.9, z - 0.16, x + 0.5, 12.9, z + 0.16, COPPER if x < 0 else M.flat((120, 124, 130), 0.06), name="anode")
    for x, mat in ((-3.8, M.brushed((218, 134, 88))), (3.8, M.chrome)):
        m.rod(T, (x - 1.4, 12.7, -2.5), (x - 1.4, 10.6, -2.5), 0.1, M.steel, "hook")
        m.rod(T, (x + 1.4, 12.7, -2.5), (x + 1.4, 10.6, -2.5), 0.1, M.steel, "hook")
        m.box(T, x - 2.3, 10.2, -2.95, x + 2.3, 11.5, -2.05, mat, name="part")
    # the rectifier behind, with its dials, and fat cables down to the bars
    cab(m, -6.6, 6.6, 0.0, 17.6, 3.2, 7.6, 0.8, CREAM, top=DARK, name="rectifier")
    m.box(T, -5.8, 12.6, 3.04, 5.8, 16.8, 3.24, DARK, name="dial_plate")
    for x, a in ((-3.6, 40 if lit else -110), (0.0, 10 if lit else -110)):
        P.tube(m, T, (x, 14.8, 2.8), (x, 14.8, 3.1), 1.55, M.chrome, 18, "dial_rim", "dial_rim")
        P.roundel(m, T, (x, 14.8, 2.76), 2, -1, 1.35, dial((x, 14.8), a), "dial")
    P.tube(m, T, (3.6, 15.2, 2.5), (3.6, 15.2, 3.1), 1.0, M.black, 14, "knob")
    m.box(T, 3.5, 15.2, 2.42, 3.7, 16.1, 2.55, M.glow_white, name="knob_mark")
    m.box(glow, 2.3, 13.0, 2.9, 3.1, 13.6, 3.1, M.flat((90, 236, 120) if lit else (40, 78, 48), 0.0, edged=False), name="lamp")
    m.box(T, 4.1, 13.0, 2.9, 4.9, 13.6, 3.1, BUTTON["red"], name="stop")
    for i in range(5):
        m.box(T, -5.0 + i * 0.9, 17.6, 4.2, -4.5 + i * 0.9, 17.7, 6.8, M.void, name="vent", only=["up"])
    for x, c in ((-6.9, (186, 40, 34)), (6.9, (34, 36, 40))):
        m.rod(T, (x * 0.94, 11.8, 4.4), (x, 12.9, 2.2), 0.42, M.flat(c, 0.04), "cable")
        m.rod(T, (x, 12.9, 2.2), (x, 12.7, 0.8), 0.42, M.flat(c, 0.04), "cable2")
    return m


def plating_tank():
    return tank("plating_tank", "Plating Tank", False)


def plating_tank_lit():
    return tank("plating_tank_lit", "Plating Tank, Running", True)


def scrolled(F, rgba):
    M.brushed((206, 211, 218))(F, rgba)
    x, z = F.x, F.z + 1.0
    r, a = np.hypot(x, z), np.arctan2(z, x)
    cut = (np.abs(np.mod(r * 1.25 + a / (2 * math.pi) * 1.0, 1.0) - 0.5) < 0.13) & (r < 2.2) | (np.abs(r - 2.5) < 0.12)
    rgba[cut, :3] = (62, 66, 74)


def engraver(id, title, lit):
    """A wooden bench with a ball vise in the middle, a plate in it half engraved, gravers in a rack, a lens on an arm and a lamp."""
    m = Block(id, title)
    wood, dark = M.wood((132, 90, 54)), M.wood((92, 60, 36))
    for x in (-6.6, 6.6):
        for z in (-6.2, 6.2):
            m.box(T, x - 0.9, 0.0, z - 0.9, x + 0.9, 10.6, z + 0.9, dark, name="leg")
    m.box(T, -6.6, 2.2, -5.4, 6.6, 3.0, 6.4, wood, name="shelf", split=14)
    cab(m, -7.0, 7.0, 7.6, 10.6, -5.8, 6.8, 0.3, dark, top=False, name="apron")
    for x in (-3.4, 3.4):
        m.box(T, x - 3.0, 8.0, -6.1, x + 3.0, 10.2, -5.7, wood, name="drawer")
        P.tube(m, T, (x, 9.1, -6.6), (x, 9.1, -6.1), 0.4, M.gold, 10, "drawer_knob", "drawer_knob")
    m.box(T, -8.0, 10.6, -7.2, 8.0, 12.0, 7.8, wood, name="top", split=15)
    # the leather pad, the ball, and its jaws with a plate in them
    turn(m, 0, -1.0, [(12.0, 3.4), (12.5, 3.4), (12.6, 3.0)], 18, M.leather((96, 54, 34)), "pad")
    turn(m, 0, -1.0, [(12.4, 1.6), (13.0, 2.3), (13.8, 2.5), (14.4, 2.2)], 18, M.brushed((150, 155, 163)), "ball")
    for s in (-1, 1):
        m.box(T, s * 2.0 - 0.5, 14.3, -3.0, s * 2.0 + 0.5, 15.3, 1.0, M.steel, name="jaw")
    m.box(T, -2.9, 14.9, -3.9, 2.9, 15.4, 1.9, scrolled, name="plate")
    # the rack of gravers at the back
    m.box(T, -7.0, 12.0, 5.4, -0.6, 13.6, 7.2, dark, name="rack")
    for i in range(5):
        x = -6.3 + i * 1.25
        turn(m, x, 6.3, [(13.6, 0.32), (14.8, 0.5), (15.5, 0.3)], 8, M.flat([(170, 60, 44), (60, 96, 150), (196, 150, 60), (70, 120, 76), (120, 72, 130)][i], 0.05), "graver")
        m.rod(T, (x, 15.4, 6.3), (x, 17.2, 6.3), 0.12, M.chrome, "graver_steel")
    # two jars of enamel and a little pot of gold leaf
    for x, c in ((1.4, (188, 34, 46)), (3.2, (40, 92, 176)), (5.0, (226, 178, 74))):
        turn(m, x, 6.2, [(12.0, 0.75), (13.3, 0.75), (13.5, 0.5)], 12, M.flat(c, 0.04), "jar")
        turn(m, x, 6.2, [(13.5, 0.62), (14.0, 0.62)], 12, M.black, "lid")
    # the hammer
    m.rod(T, (4.0, 12.35, -5.6), (7.0, 12.35, -2.0), 0.22, wood, "hammer_handle")
    m.box(T, 6.3, 12.0, -2.6, 7.7, 12.9, -1.6, M.steel, name="hammer_head", rot=(0, -40, 0), pivot=(7.0, 12.4, -2.1))
    # a lens and a lamp on one bent arm
    P.tube(m, T, (7.0, 12.0, 4.4), (7.0, 12.8, 4.4), 0.9, M.black, 14, "arm_foot")
    m.rod(T, (7.0, 12.8, 4.4), (6.4, 20.6, 4.4), 0.22, M.steel, "arm")
    m.rod(T, (6.4, 20.6, 4.4), (1.6, 19.4, 0.8), 0.22, M.steel, "arm2")
    m.ring(T, (0.0, 19.0, -0.8), 1.8, 2.2, 0.3, 20, DARK, 1, "lens_ring", "lens_ring")
    P.roundel(m, "lights" if lit else T, (0.0, 18.85, -0.8), 1, -1, 1.82, M.glow_white if lit else M.flat((176, 204, 220), 0.02, edged=False), "lens_under")
    P.roundel(m, T, (0.0, 19.1, -0.8), 1, 1, 1.82, M.flat((196, 220, 234), 0.03, edged=False), "lens")
    return m


def engravers_bench():
    return engraver("engravers_bench", "Engraver's Bench", False)


def engravers_bench_lit():
    return engraver("engravers_bench_lit", "Engraver's Bench, Lit", True)


MODELS = {f.__name__: f for f in (buffing_wheel, buffing_wheel_lit, plating_tank, plating_tank_lit, engravers_bench, engravers_bench_lit)}
