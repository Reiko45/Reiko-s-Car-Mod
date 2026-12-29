"""Where wheels are made by hand: the foundry rims are poured at, the press tires are cured in, the machine that gets the one on the
other, and the balancer. The tire machine's table is saved on its own, for the game to turn (see WheelStandRenderer), and so are the
lit ones of the first two."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import Block, T, cab, face, glow_text, pole, screws, turn
from machining import lever
from tuning import dial

IRON = M.flat((92, 96, 103), 0.07)
WORN = M.flat((66, 68, 73), 0.09)
SAND = M.flat((198, 164, 108), 0.13, edged=False)
BLUE = M.coat((46, 92, 158), 0.6)
RED = M.coat((186, 40, 34), 0.6)
WHITE = M.coat((214, 217, 222), 0.5)
DARK = M.coat((56, 61, 69), 0.5)
CREAM = M.coat((226, 218, 194), 0.5)
BUTTON = {"red": M.flat((206, 40, 34), 0.04), "green": M.flat((62, 176, 92), 0.04), "amber": M.flat((240, 178, 46), 0.04)}


def bricks(c=(150, 78, 58), mortar=(182, 172, 158), w=2.6, h=1.15):
    def f(F, rgba):
        row = np.floor(F.b / h)
        a = F.a + np.mod(row, 2) * w / 2
        i = np.floor(a / w)
        k = np.mod(np.sin(i * 12.9 + row * 78.2) * 43758.5, 1.0)
        rgba[..., :3] = np.array(c, float) * (0.8 + 0.34 * k)[..., None]
        rgba[..., :3] *= 0.96 + 0.08 * np.mod(np.sin(np.floor(F.a * 4) * 3.1 + np.floor(F.b * 4) * 17.7) * 991.7, 1.0)[..., None]
        joint = (np.mod(a, w) < 0.26) | (np.mod(F.b, h) < 0.26)
        rgba[joint, :3] = mortar
        rgba[..., 3] = 255
    return f


BRICK = bricks()


def embers(lit):
    def f(F, rgba):
        n = np.mod(np.sin(np.floor(F.x * 2.2) * 12.9 + np.floor((F.y + F.z) * 2.2) * 78.2) * 43758.5, 1.0)[..., None]
        rgba[..., :3] = (np.array((255, 122, 26)) * (1 - n) + np.array((255, 214, 96)) * n) if lit else (34, 26, 24) + 22 * n
        rgba[..., 3] = 255
    return f


def foundry(id, title, lit):
    """A brick furnace with a crucible let in its top, and in front of it a mold, with the shape of a rim in the sand."""
    m = Block(id, title)
    glow = "lights" if lit else T
    cab(m, -7.8, 7.8, 0.0, 1.0, -7.8, 7.8, 0.5, M.flat((112, 112, 110), 0.09), name="slab")
    # the furnace, iron round its corners, with a grate and a door that stands open
    m.box(T, -7.2, 1.0, -1.2, 7.2, 12.0, 7.4, BRICK, name="furnace", split=15)
    m.box(T, -7.5, 12.0, -1.5, 7.5, 13.0, 7.6, IRON, name="furnace_top", split=15)
    for y in (4.0, 9.6):
        m.box(T, -7.35, y, -1.35, 7.35, y + 0.6, 7.5, WORN, name="band", split=15)
    for x in (-7.35, 6.75):
        m.box(T, x, 1.0, -1.35, x + 0.6, 12.0, -0.75, WORN, name="corner")
    m.box(T, -5.6, 4.9, -1.5, -0.6, 9.2, -1.1, IRON, name="mouth_frame")
    m.box(glow, -5.1, 5.4, -1.62, -1.1, 8.7, -1.45, embers(lit), name="mouth", only=["north"])
    for x in (-4.3, -3.1, -1.9):
        m.box(T, x - 0.14, 5.4, -1.78, x + 0.14, 8.7, -1.6, WORN, name="grate")
    with m.placed((0, 100, 0), (-0.5, 7.0, -1.6)):
        m.box(T, -0.5, 5.0, -1.9, 3.9, 9.1, -1.5, IRON, name="door")
        m.box(T, 3.0, 6.8, -2.3, 3.4, 7.6, -1.9, M.chrome, name="door_handle")
    # bellows for the burner: a blower, and its pipe
    P.tube(m, T, (4.4, 7.2, -2.6), (4.4, 7.2, -1.2), 1.9, DARK, 16, "blower")
    P.roundel(m, T, (4.4, 7.2, -2.64), 2, -1, 1.5, M.slats((70, 74, 82), (12, 13, 15), size=0.5), "blower_grille")
    P.roundel(m, T, (4.4, 7.2, -2.7), 2, -1, 0.5, M.chrome, "blower_hub")
    P.tube(m, T, (4.4, 4.2, -2.0), (4.4, 5.6, -2.0), 0.5, IRON, 8, "blower_pipe")
    # the crucible in the top, and the tongs to lift it by
    m.ring(T, (-1.6, 13.4, 3.0), 2.9, 4.0, 0.45, 18, WORN, 1, "crucible_ring", "crucible_ring")
    turn(m, -1.6, 3.0, [(13.0, 2.7), (15.0, 3.2), (15.9, 3.3), (16.0, 2.9)], 18, M.flat((78, 72, 70), 0.10), "crucible")
    P.roundel(m, glow, (-1.6, 15.7, 3.0), 1, 1, 2.9, embers(lit), "melt")
    m.box(T, -2.2, 15.2, -0.9, -1.0, 16.3, -0.2, M.flat((78, 72, 70), 0.10), name="spout")
    for s in (-1, 1):
        m.rod(T, (-1.6 + s * 3.4, 15.0, 3.0), (-1.6 + s * 4.6, 16.4, 3.0), 0.26, IRON, "ear")
    # a flue up the back
    pole(m, 5.0, 5.0, 13.0, 25.5, 1.5, M.flat((104, 108, 115), 0.08), 14, "flue", "flue")
    m.ring(T, (5.0, 18.0, 5.0), 1.5, 1.75, 0.3, 14, WORN, 1, "flue_band", "flue_band", only=["up", "west", "east"])
    turn(m, 5.0, 5.0, [(26.2, 2.4), (27.4, 0.2)], 14, IRON, "cowl")
    for a in (45, 135, 225, 315):
        t = math.radians(a)
        m.rod(T, (5.0 + math.cos(t) * 1.3, 25.4, 5.0 + math.sin(t) * 1.3), (5.0 + math.cos(t) * 1.6, 26.3, 5.0 + math.sin(t) * 1.6), 0.13, IRON, "cowl_leg")
    # the mold: two iron halves of a box, sand in them

    def mold(F, rgba):
        SAND(F, rgba)
        x, z = F.x + 0.2, F.z + 4.9
        r, a = np.hypot(x, z), np.arctan2(z, x)
        deep = (np.abs(r - 2.3) < 0.24) | (r < 0.62) | ((r < 2.3) & (np.abs(np.mod(a + math.pi / 5, 2 * math.pi / 5) - math.pi / 5) * r < 0.3))
        rgba[deep, :3] = (255, 158, 48) if lit else (88, 66, 40)
    cab(m, -6.2, 5.8, 1.0, 2.7, -7.6, -2.2, 0.4, IRON, top=False, name="flask", bottom=False)
    cab(m, -6.4, 6.0, 2.5, 3.0, -7.8, -2.0, 0.4, WORN, top=False, name="flask_edge")
    m.panel(T, [(-6.0, 2.75, -7.4), (5.6, 2.75, -7.4), (5.6, 2.75, -2.4), (-6.0, 2.75, -2.4)], mold, out=(0, 1, 0), name="sand", grow=0.0)
    for s in (-6.9, 6.0):
        m.box(T, s, 1.7, -5.6, s + 0.5, 2.3, -4.2, M.steel, name="flask_handle")
    # bars of metal waiting on the slab
    for i, (x, y, z) in enumerate(((3.6, 13.0, 0.2), (3.6, 13.0, 1.7), (3.7, 13.8, 0.9))):
        m.box(T, x - 1.9, y, z - 0.6, x + 1.9, y + 0.8, z + 0.6, M.brushed((188, 193, 200)), name="ingot%d" % (i % 2))
    return m


def wheel_foundry():
    return foundry("wheel_foundry", "Wheel Foundry", False)


def wheel_foundry_lit():
    return foundry("wheel_foundry_lit", "Wheel Foundry, Lit", True)


def press(id, title, shut):
    """Two hot plates with a mold between them, and a ram over it in a frame. Shut, it's a little lower, and its lamp's on."""
    m = Block(id, title)
    y = 9.4 if shut else 11.6
    cab(m, -7.6, 7.6, 0.0, 0.9, -7.2, 7.4, 0.7, M.black, top=False, name="kick")
    cab(m, -7.8, 7.8, 0.9, 5.2, -7.0, 7.6, 0.9, BLUE, top=IRON, name="base")
    cab(m, -7.84, 7.84, 3.9, 4.3, -7.04, 7.64, 0.92, CREAM, top=False, name="base_stripe")
    face(m, -4.6, 4.6, 1.3, 3.6, -7.05, M.label("REIKO", (40, 44, 48), None, size=0.26, under=M.flat((226, 218, 194), 0.0, edged=False)), name="maker")
    # the frame
    for s in (-1, 1):
        m.box(T, s * 6.9 - 0.7, 5.2, 0.4, s * 6.9 + 0.7, 23.0, 3.6, BLUE, name="post")
        m.box(T, s * 6.9 - 0.76, 6.2, 1.5, s * 6.9 + 0.76, 22.0, 2.5, M.brushed((176, 181, 187), along="b"), name="post_way")
    cab(m, -7.7, 7.7, 22.4, 25.6, -0.4, 4.4, 0.7, BLUE, top=BLUE, name="crosshead", bottom=True)
    face(m, -6.0, 6.0, 23.1, 24.9, -0.45, M.hazard(size=1.6), name="hazard")
    # the ram and the hot plates, lagged, with a mold's two halves on them
    P.tube(m, T, (0, y + 4.4, 1.0), (0, 22.4, 1.0), 1.7, M.chrome, 16, "ram")
    P.tube(m, T, (0, 20.2, 1.0), (0, 22.5, 1.0), 2.5, IRON, 16, "ram_gland")
    for y0, name in ((5.2, "lower"), (y + 2.2, "upper")):
        P.tube(m, T, (0, y0, 1.0), (0, y0 + 2.2, 1.0), 6.3, M.flat((188, 190, 194), 0.08), 22, name + "_plate")
        for k in (0.5, 1.7):
            m.ring(T, (0, y0 + k, 1.0), 6.2, 6.42, 0.14, 22, WORN, 1, name + "_strap", "strap", only=["up"])
    P.tube(m, T, (0, 7.4, 1.0), (0, 9.4, 1.0), 5.7, M.brushed((146, 150, 157), along="b", edged=False), 22, "mold_lower")
    P.tube(m, T, (0, y, 1.0), (0, y + 2.2, 1.0), 5.7, M.brushed((146, 150, 157), along="b", edged=False), 22, "mold_upper")
    if not shut:
        m.ring(T, (0, 9.3, 1.0), 3.0, 5.0, 0.34, 22, M.rubber, 1, "green_tire", "green_tire")
    for a in range(0, 360, 60):  # (what holds the plate)
        t = math.radians(a + 30)
        P.tube(m, T, (math.cos(t) * 3.6, y + 4.4, 1.0 + math.sin(t) * 3.6), (math.cos(t) * 3.6, y + 4.9, 1.0 + math.sin(t) * 3.6), 0.4, M.steel, 6, "plate_bolt", "plate_bolt")
    # steam: a pipe up one side and over to the plate, its valve in front
    P.tube(m, T, (7.2, 5.2, -2.0), (7.2, 15.6, -2.0), 0.42, M.flat((186, 120, 70), 0.06), 10, "pipe")
    m.rod(T, (7.2, 15.4, -2.0), (5.6, y + 3.3, -0.6), 0.34, M.rubber, "pipe_hose")
    m.ring(T, (7.2, 9.4, -3.3), 0.9, 1.25, 0.18, 14, BUTTON["red"], 2, "valve", "valve")
    P.tube(m, T, (7.2, 9.4, -3.3), (7.2, 9.4, -2.0), 0.3, M.chrome, 8, "valve_stem")
    for a in (0, 60, 120):
        t = math.radians(a)
        m.rod(T, (7.2 - math.cos(t) * 1.0, 9.4 - math.sin(t) * 1.0, -3.3), (7.2 + math.cos(t) * 1.0, 9.4 + math.sin(t) * 1.0, -3.3), 0.12, BUTTON["red"], "valve_spoke")
    # the panel: a gauge, two buttons and a lamp
    with m.placed((-24, 0, 0), (-5.4, 12.0, -3.4)):
        m.box(T, -7.7, 10.2, -3.8, -3.6, 17.2, -2.4, DARK, name="panel")
        P.tube(m, T, (-5.65, 15.3, -4.1), (-5.65, 15.3, -3.8), 1.55, M.chrome, 18, "gauge_rim")
        P.roundel(m, T, (-5.65, 15.3, -4.14), 2, -1, 1.35, dial((-5.65, 15.3), 60 if shut else -110), "gauge")
        for x, c in ((-6.6, "green"), (-4.7, "red")):
            P.tube(m, T, (x, 12.4, -4.2), (x, 12.4, -3.8), 0.6, BUTTON[c], 10, "button_" + c)
        m.box("lights" if shut else T, -6.1, 10.9, -4.0, -5.2, 11.4, -3.78, M.flat((255, 178, 50) if shut else (90, 70, 40), 0.0, edged=False), name="lamp")
    m.box(T, -6.6, 5.2, -4.6, -4.8, 12.0, -3.2, DARK, name="panel_post")
    return m


def tire_press():
    return press("tire_press", "Tire Press", False)


def tire_press_lit():
    return press("tire_press_lit", "Tire Press, Shut", True)


def tire_machine():
    """A cabinet with pedals, its table (saved on its own) on top, and a post behind with an arm over it."""
    m = Block("tire_machine", "Tire Machine")
    cab(m, -6.6, 6.6, 0.0, 0.8, -5.2, 7.2, 0.8, M.black, top=False, name="kick")
    cab(m, -6.9, 6.9, 0.8, 8.6, -5.0, 7.4, 1.4, RED, top=IRON, name="cabinet")
    cab(m, -6.96, 6.96, 7.2, 7.7, -5.06, 7.46, 1.44, CREAM, top=False, name="cabinet_stripe")
    face(m, -4.8, 4.8, 3.6, 6.6, -5.06, M.label("REIKO", (246, 240, 224), None, size=0.28, under=M.flat((186, 40, 34), 0.0, edged=False)), name="maker")
    # pedals: one to turn it, one to clamp, one to break a bead
    for i, x in enumerate((-4.0, -1.3, 1.4)):
        m.box(T, x - 0.3, 1.2, -6.6, x + 0.3, 1.7, -4.8, IRON, name="pedal_arm")
        with m.placed((-14, 0, 0), (x, 1.5, -6.6)):
            m.box(T, x - 0.95, 1.3, -7.7, x + 0.95, 1.75, -6.0, M.tread_plate((150, 154, 161)), name="pedal")
    # a bead breaker's shovel on one side
    m.rod(T, (7.3, 5.6, 5.4), (7.5, 5.0, -2.6), 0.42, IRON, "breaker_arm")
    m.box(T, 7.0, 2.6, -4.3, 7.7, 6.0, -2.4, M.steel, name="breaker")
    m.box(T, 6.9, 1.2, -4.4, 7.5, 6.6, 1.0, M.rubber, name="breaker_pad")
    # the spindle the table's on
    P.tube(m, T, (0, 8.6, 0), (0, 9.5, 0), 2.6, IRON, 18, "spindle")
    # the post, and the arm out over the rim, with the head that holds a bead up on the end of its bar
    cab(m, -1.7, 1.7, 8.6, 24.4, 5.7, 8.0, 0.5, RED, top=RED, name="post")
    m.box(T, -1.2, 10.0, 5.55, 1.2, 23.0, 5.8, M.brushed((176, 181, 187), along="b"), name="post_way")
    cab(m, -1.35, 1.35, 21.6, 23.9, 0.6, 6.0, 0.4, IRON, top=IRON, name="arm", bottom=True)
    m.box(T, -0.55, 16.7, 3.05, 0.55, 26.8, 4.15, M.chrome, name="bar")
    m.box(T, -0.8, 26.8, 2.8, 0.8, 27.6, 4.4, M.black, name="bar_knob")
    m.box(T, -0.75, 16.1, 2.9, 0.75, 17.1, 4.5, M.steel, name="head")
    m.box(T, -1.7, 15.9, 3.2, 1.7, 16.5, 4.1, M.flat((226, 226, 220), 0.04), name="duck_head")
    lever(m, (1.2, 23.0, 2.2), (3.4, 23.8, 1.4))
    # air: a gauge on a stalk, a bottle behind, and a hose that hangs down
    m.rod(T, (1.6, 18.6, 6.2), (4.6, 19.6, 4.6), 0.3, IRON, "gauge_arm")
    P.tube(m, T, (4.9, 19.8, 3.7), (4.9, 19.8, 4.9), 1.9, M.black, 18, "gauge_case")
    P.roundel(m, T, (4.9, 19.8, 3.64), 2, -1, 1.6, dial((4.9, 19.8), -60), "gauge")
    turn(m, -4.6, 5.4, [(8.6, 1.5), (16.0, 1.5), (17.0, 1.1), (17.4, 0.3)], 14, BLUE, "bottle")
    P.tube(m, T, (-4.6, 17.4, 5.4), (-4.6, 18.2, 5.4), 0.4, M.chrome, 8, "bottle_neck")
    for a, b in (((-4.6, 18.0, 5.4), (-6.4, 16.4, 3.4)), ((-6.4, 16.4, 3.4), (-7.0, 11.0, 1.6)), ((-7.0, 11.0, 1.6), (-6.4, 8.9, -0.6))):
        m.rod(T, a, b, 0.24, M.rubber, "hose")
    # a tray with paste and a lever in it
    m.box(T, 3.4, 8.6, -4.4, 6.4, 9.0, -1.9, WORN, name="tray")
    P.tube(m, T, (4.3, 8.9, -3.2), (4.3, 10.2, -3.2), 0.75, M.flat((240, 178, 46), 0.05), 10, "paste")
    return m


def tire_machine_table():
    """What the rim's clamped to, about the block's middle: a cross with a jaw on each arm. Its top's 10.6 up."""
    m = Block("tire_machine_table", "Tire Machine Table")
    P.tube(m, T, (0, 9.4, 0), (0, 10.2, 0), 3.4, M.brushed((150, 155, 162), edged=False), 18, "table")
    for i in range(4):
        with m.placed((0, i * 90, 0), (0, 0, 0)):
            m.box(T, -0.95, 9.7, 0.0, 0.95, 10.6, 5.4, M.brushed((160, 165, 172), along="b"), name="arm")
            m.box(T, -0.2, 10.5, 1.0, 0.2, 10.66, 5.2, M.void, name="arm_slot")
            m.box(T, -0.75, 10.4, 3.3, 0.75, 11.5, 4.5, M.steel, name="jaw")
            m.box(T, -0.75, 11.0, 4.5, 0.75, 11.5, 4.9, M.steel, name="jaw_tooth")
    P.tube(m, T, (0, 10.2, 0), (0, 10.9, 0), 0.9, M.chrome, 12, "hub")
    return m


def wheel_balancer():
    """A cabinet with a shaft out of the front of it for the wheel, a tray of weights on top, and a screen over that."""
    m = Block("wheel_balancer", "Wheel Balancer")
    cab(m, -6.4, 6.4, 0.0, 0.8, 0.2, 7.2, 0.6, M.black, top=False, name="kick")
    cab(m, -6.7, 6.7, 0.8, 13.6, 0.0, 7.4, 1.0, WHITE, top=DARK, name="cabinet")
    cab(m, -6.76, 6.76, 1.6, 2.6, -0.06, 7.46, 1.04, BLUE, top=False, name="cabinet_stripe")
    cab(m, -2.6, 2.6, 0.0, 1.0, -5.6, 0.4, 0.8, DARK, name="foot")
    # the shaft, its cone and the nut for it
    P.tube(m, T, (0, 9.0, -1.2), (0, 9.0, 0.2), 2.2, DARK, 18, "shaft_boss")
    P.tube(m, T, (0, 9.0, -7.4), (0, 9.0, -1.0), 0.55, M.brushed((186, 190, 196)), 10, "shaft")
    # the top: bins of weights, big ones and small ones
    for i, x in enumerate((-5.4, -2.7, 0.0, 2.7)):
        m.box(T, x, 13.6, 0.6, x + 2.5, 14.5, 3.4, M.flat((40, 43, 49), 0.05), name="bin")
        m.box(T, x + 0.2, 14.3, 0.8, x + 2.3, 14.54, 3.2, M.void, name="bin_well")
        for k in range(4):
            wx = x + 0.45 + (k % 2) * 0.95
            wz = 1.0 + (k // 2) * 1.15
            m.box(T, wx, 14.4, wz, wx + 0.35 + 0.14 * i, 14.85, wz + 0.7, M.flat((168, 172, 178), 0.08), name="weight")
    # the screen, tipped back, on a post
    m.box(T, -0.9, 13.6, 4.6, 0.9, 17.6, 6.0, DARK, name="screen_post")
    with m.placed((-12, 0, 0), (0, 17.0, 4.4)):
        m.box(T, -5.6, 16.4, 3.6, 5.6, 23.4, 5.0, DARK, name="screen_case")
        m.box("lights", -4.9, 17.6, 3.52, 4.9, 22.8, 3.62, M.flat((16, 26, 36), 0.0, edged=False), name="screen", only=["north"])
        m.box("lights", 4.0, 16.8, 3.5, 4.6, 17.2, 3.62, M.flat((70, 230, 120), 0.0, edged=False), name="power")
        for i in range(3):
            m.box(T, -4.7 + i * 1.6, 16.7, 3.4, -3.6 + i * 1.6, 17.3, 3.62, BUTTON[("green", "amber", "red")[i]], name="button%d" % i)
    # a guard over the wheel, up out of the way behind it
    for i in range(6):
        a = math.radians(24 + i * 26.4)
        b = math.radians(24 + (i + 1) * 26.4)
        m.panel(T, [(math.cos(a) * 7.4, 9.0 + math.sin(a) * 7.4, 0.1), (math.cos(b) * 7.4, 9.0 + math.sin(b) * 7.4, 0.1), (math.cos(b) * 7.4, 9.0 + math.sin(b) * 7.4, -1.9),
                    (math.cos(a) * 7.4, 9.0 + math.sin(a) * 7.4, -1.9)], BLUE, out=(math.cos((a + b) / 2), math.sin((a + b) / 2), 0), name="guard", back=BLUE)
    # spare cones on the side, and the caliper that's pulled out to a rim
    for i, r in enumerate((1.5, 1.2)):
        P.tube(m, T, (6.7, 10.6 - i * 3.6, 3.6), (7.7, 10.6 - i * 3.6, 3.6), r, M.steel, 14, "cone%d" % i)
    m.box(T, -7.3, 10.4, 1.0, -6.7, 11.4, 6.0, M.steel, name="caliper")
    m.rod(T, (-7.0, 10.9, 1.0), (-7.0, 10.9, -3.4), 0.2, M.chrome, "caliper_rod")
    return m


MODELS = {f.__name__: f for f in (wheel_foundry, wheel_foundry_lit, tire_press, tire_press_lit, tire_machine, tire_machine_table, wheel_balancer)}
