"""Where you buy, fix, fuel and register cars: the pumps, the charger, the benches and the desks."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import (CONCRETE, DARK, GALV, HAZ, STEEL, Block, T, battery, board, bollard, cab, desk, face, glow_text, hose, island, keyboard,
                      keys, monitor, oil_can, paper, plan, pole, screws, toolbox, turn, tyre, ui, vice, wrench)

WHITE = (232, 232, 228)
SCREEN = M.flat((20, 23, 29), 0.0, edged=False)


def bezel(m, x0, x1, y0, y1, z0, z1, r, mat=M.black, name="bezel"):
    """A frame, its inside edge left open for a screen."""
    for a, b, c, d in ((x0, y0, x1, y0 + r), (x0, y1 - r, x1, y1), (x0, y0 + r, x0 + r, y1 - r), (x1 - r, y0 + r, x1, y1 - r)):
        m.box(T, a, b, z0, c, d, z1, mat, name=name)


# ---------------------------------------------------------------- pumps

def drop(c):
    """A drop of fuel on a white disc."""
    def f(s):
        s.disc(0, 8.4, 2.5, (240, 240, 236))
        s.disc(0, 7.7, 1.45, c)
        s.poly([(-1.35, 8.1), (0, 10.6), (1.35, 8.1)], c)
        s.disc(-0.5, 7.5, 0.4, (250, 250, 250))
    return f


def pump(id, title, c):
    m = Block(id, title)
    dark = tuple(int(v * 0.72) for v in c)
    C, D, W = M.coat(c, 0.7), M.coat(dark, 0.7), M.coat(WHITE, 0.5)
    YL = M.flat((248, 196, 28), 0.03)
    island(m, 7, -6, 6)
    for x in (-6, 6):
        bollard(m, x, -5)
    cab(m, -5.8, 5.8, 2.0, 3.0, -3.8, 3.8, 0.9, M.black, name="plinth")
    # the lower cabinet: doors with louvres, the brand's mark on the sides
    s = M.Sheet("zy", -3, 3, 3, 13)
    drop(c)(s)
    side = M.on(C, s)
    cab(m, -5.5, 5.5, 3.0, 13.0, -3.5, 3.5, 0.9, {"*": C, "w": side, "e": side}, top=False)
    m.box(T, -4.2, 4.0, -3.75, 4.2, 12.0, -3.4, D, name="door")
    m.box(T, -3.7, 4.5, -3.85, 3.7, 9.6, -3.7, C, name="door_panel")
    for i in range(4):
        m.box(T, -3.0, 5.3 + i * 0.62, -4.0, 3.0, 5.6 + i * 0.62, -3.8, D, name="louvre")
    face(m, -3.6, 3.6, 10.0, 11.6, -3.79, brand(c), name="door_badge")
    P.roundel(m, T, (3.0, 8.6, -3.9), 2, -1, 0.4, M.chrome, "door_lock", "door_lock")
    m.box(T, -4.0, 4.0, 3.4, 4.0, 12.0, 3.75, D, name="service_door")
    for i in range(6):
        m.box(T, -2.6, 8.0 + i * 0.6, 3.7, 2.6, 8.3 + i * 0.6, 3.95, M.black, name="vent")
    m.box(T, 2.8, 6.0, 3.7, 3.3, 7.4, 4.1, M.chrome, name="service_handle")
    face(m, -2.6, 0.4, 5.0, 7.0, 3.8, warn, name="warning", d=1)
    # the middle, where you pay
    cab(m, -6, 6, 13.0, 18.0, -4, 4, 0.9, W, top=False, name="middle", bottom=True)
    cab(m, -6.1, 6.1, 17.4, 18.0, -4.1, 4.1, 0.92, YL, top=False, name="stripe")
    m.box(T, -5.2, 13.5, -4.3, -0.4, 17.1, -3.9, M.plastic, name="pay_panel")
    face(m, -4.9, -2.3, 13.8, 16.8, -4.34, keys((40, 42, 46), (196, 200, 206), 0.75), name="keypad")
    face(m, -1.9, -0.7, 15.5, 16.8, -4.34, contactless, name="contactless")
    m.box(T, -2.0, 14.1, -4.7, -0.6, 14.9, -4.25, M.chrome, name="card_reader")
    m.box(T, -1.8, 14.4, -4.78, -0.8, 14.6, -4.6, M.void, name="card_slot")
    m.box("lights", -1.8, 15.1, -4.4, -0.8, 15.3, -4.25, M.flat((70, 230, 120), 0.0, edged=False), name="card_light")
    m.box(T, 0.5, 14.8, -4.4, 5.0, 17.0, -3.9, M.plastic, name="receipt_box")
    face(m, 0.9, 4.6, 15.8, 16.7, -4.44, slip, name="receipt_label")
    m.box(T, 1.2, 15.2, -4.6, 4.3, 15.5, -4.3, M.void, name="receipt_slot")
    with m.placed((24, 0, 0), (2.7, 15.3, -4.5)):
        m.box(T, 1.6, 13.9, -4.6, 3.8, 15.3, -4.52, {"*": paper()}, name="receipt")
    m.box(T, 0.5, 13.4, -4.25, 5.0, 14.4, -3.9, C, name="grade_button")
    # the head, its screen and lit sign: the game writes on both
    cab(m, -6, 6, 18.0, 27.0, -4, 4, 0.9, C, top=False, name="head")
    bezel(m, -5.5, 5.5, 18.5, 26.5, -5.35, -3.9, 0.5)
    face(m, -5.0, 5.0, 19.0, 26.0, -5.0, SCREEN, name="screen")
    m.box(T, -5.4, 18.6, -4.95, 5.4, 26.4, -4.0, M.black, name="screen_body", split=20)
    m.box(T, -4.0, 19.5, 3.9, 4.0, 25.5, 4.2, D, name="head_back")
    for i in range(7):
        m.box(T, -3.2, 20.2 + i * 0.7, 4.15, 3.2, 20.5 + i * 0.7, 4.35, M.black, name="vent")
    cab(m, -5.0, 5.0, 27.0, 28.0, -3.2, 3.2, 0.7, DARK, top=False, name="neck")
    cab(m, -7, 7, 28.0, 32.0, -5, 5, 0.8, W, top=C, name="sign", bottom=True)
    for y0, y1 in ((28.0, 28.5), (31.5, 32.0)):
        cab(m, -7.12, 7.12, y0, y1, -5.12, 5.12, 0.85, C, top=C if y1 > 31 else False, name="sign_trim", bottom=y0 < 29)
    for x in (-3.6, 3.6):
        m.box("lights", x - 1.6, 27.8, -4.6, x + 1.6, 28.02, -3.6, M.flat((255, 250, 230), 0.0, edged=False), name="downlight")
    # the nozzle in its cradle, and its hose on a swivel
    m.box(T, 5.9, 12.6, -2.3, 6.6, 18.4, 1.9, M.black, name="holster_back")
    m.box(T, 6.6, 12.6, -2.3, 8.0, 13.1, 1.9, M.black, name="holster_foot")
    for z in (-2.3, 1.5):
        m.box(T, 6.6, 13.1, z, 7.9, 15.0, z + 0.4, M.black, name="holster_side")
    nz = M.flat(c, 0.04)
    m.rod(T, (7.3, 13.2, 0.9), (7.3, 16.2, 0.9), 0.55, M.chrome, "nozzle_spout")
    m.rod(T, (7.3, 15.8, 1.0), (7.3, 17.5, -0.4), (0.95, 1.1), nz, "nozzle_body")
    m.rod(T, (7.3, 17.4, -0.4), (7.3, 16.4, -2.6), (0.75, 0.75), M.black, "nozzle_grip")
    m.rod(T, (7.3, 15.7, 0.1), (7.3, 15.4, -2.0), 0.24, M.chrome, "nozzle_trigger")
    m.rod(T, (7.3, 15.4, -2.0), (7.3, 16.3, -2.7), 0.24, M.black, "nozzle_guard")
    P.tube(m, T, (6.0, 24.6, 1.4), (7.2, 24.6, 1.4), 0.8, M.chrome, 10, "swivel")
    hose(m, [(7.1, 24.6, 1.4), (8.1, 23.6, 1.8), (8.5, 21.0, 2.0), (8.5, 9.5, 1.6), (8.4, 6.2, 0.8), (8.1, 4.8, -0.9), (7.9, 5.4, -2.6), (7.7, 7.6, -3.4), (7.4, 14.6, -3.2), (7.3, 16.3, -2.7)], 0.55, M.rubber)
    P.tube(m, T, (8.5, 11.6, 1.67), (8.5, 13.2, 1.73), 0.5, M.chrome, 8, "breakaway")
    return m


def brand(c):
    """The company's stripes, with a drop in the middle."""
    def f(F, rgba):
        x, y = F.a - F.w / 2, F.b
        rgba[..., :3] = (240, 240, 236)
        rgba[(y > 0.5) & (y < 0.76), :3] = (248, 196, 28)
        rgba[(y > 1.0) & (y < 1.26), :3] = c
        rgba[np.abs(x) < 0.9, :3] = (240, 240, 236)
        rgba[(np.hypot(x, y - 0.98) < 0.5) | ((np.abs(x) < (y - 0.1) * 0.6) & (y < 1.0)), :3] = c
    return f


def slip(F, rgba):
    """A picture of a receipt, and an arrow down to the slot."""
    rgba[..., :3] = (30, 31, 34)
    rgba[(F.a > 0.5) & (F.a < 1.5) & (F.b > 0.2), :3] = (240, 240, 236)
    rgba[(F.a > 0.7) & (F.a < 1.3) & (np.abs(F.b - 0.6) < 0.13), :3] = (120, 124, 130)
    x = F.a - 2.6
    rgba[(np.abs(x) < 0.7 - F.b) | ((np.abs(x) < 0.14) & (F.b < 0.2)), :3] = (248, 196, 28)


def warn(F, rgba):
    """A small no-smoking plate."""
    rgba[..., :3] = (240, 240, 236)
    x, y = F.a - F.w / 2, F.b - F.h / 2
    r = np.hypot(x, y)
    rgba[(np.abs(y) < 0.26) & (np.abs(x) < 0.65), :3] = (40, 42, 46)
    rgba[((r > 0.62) & (r < 0.95)) | ((np.abs(x + y) < 0.2) & (r < 0.8)), :3] = (206, 30, 30)


def contactless(F, rgba):
    rgba[..., :3] = (30, 90, 170)
    r = np.hypot(F.a - 0.05, F.b - F.h / 2)
    rgba[(np.mod(r, 0.5) < 0.25) & (np.abs(F.b - F.h / 2) < (F.a + 0.1) * 0.9), :3] = (240, 244, 250)


def charging_station():
    m = Block("charging_station", "Charging Station")
    BL, W = (28, 146, 206), M.coat(WHITE, 0.5)
    B = M.coat(BL, 0.6)
    island(m, 7, -6, 6)
    for x in (-6, 6):
        bollard(m, x, -5)
    cab(m, -4.7, 4.7, 2.0, 3.0, -2.7, 2.7, 0.9, M.black, name="plinth")
    s = M.Sheet("zy", -2.5, 3, 2.5, 26)
    s.poly([(0.7, 23.0), (-1.5, 18.6), (-0.1, 18.6), (-0.7, 15.0), (1.5, 19.8), (0.1, 19.8)], BL)
    side = M.on(W, s)
    cab(m, -4.5, 4.5, 3.0, 26.0, -2.5, 2.5, 1.1, {"*": W, "w": side, "e": side}, top=False, corner=B, split=30)
    # a dark glass front, all one piece, with the screen in it
    m.box(T, -3.4, 9.6, -2.75, 3.4, 22.4, -2.4, M.black, name="front", split=30)
    bezel(m, -3.4, 3.4, 14.6, 21.4, -3.2, -2.7, 0.4)
    face(m, -3.0, 3.0, 15.0, 21.0, -3.0, SCREEN, name="screen")
    m.box("lights", -2.8, 21.7, -2.95, 2.8, 22.2, -2.7, M.flat((64, 224, 255), 0.0, edged=False), name="status")
    m.box(T, -2.9, 10.2, -3.0, -0.1, 13.9, -2.7, M.plastic, name="reader")
    face(m, -2.5, -0.5, 12.2, 13.6, -3.04, contactless, name="contactless")
    m.box(T, -2.6, 11.0, -3.15, -0.4, 11.3, -2.95, M.void, name="card_slot")
    m.box(T, -2.7, 10.6, -3.1, -0.3, 11.0, -2.95, M.chrome, name="card_lip")
    face(m, 0.4, 2.7, 10.4, 13.6, -2.79, keys((26, 27, 30), (170, 176, 184), 0.75), name="keypad")
    face(m, -2.4, 2.4, 4.8, 8.2, -2.54, M.label("EV", BL, None, size=0.375, under=M.flat(WHITE, 0.0, edged=False), bold=True), name="badge")
    for y in (4.2, 8.6):
        cab(m, -4.56, 4.56, y - 0.15, y + 0.15, -2.56, 2.56, 1.12, B, top=False, name="stripe")
    m.box(T, -3.2, 4.4, 2.4, 3.2, 21.6, 2.7, M.flat((206, 208, 210), 0.04), name="service_door", split=30)
    for i in range(9):
        m.box(T, -2.4, 6.0 + i * 0.75, 2.65, 2.4, 6.35 + i * 0.75, 2.85, M.black, name="vent")
    m.box(T, 2.2, 14.6, 2.65, 2.7, 16.4, 3.05, M.chrome, name="service_handle")
    face(m, -1.6, 1.6, 17.4, 20.0, 2.75, bolt_sign, name="warning", d=1)
    # the sign: the game writes on it
    cab(m, -5, 5, 26.0, 30.0, -3, 3, 0.8, W, top=False, name="sign", bottom=True)
    for y in (26.0, 29.6):
        cab(m, -5.1, 5.1, y, y + 0.4, -3.1, 3.1, 0.85, B, top=False, name="sign_trim", bottom=True)
    cab(m, -5.3, 5.3, 30.0, 30.7, -3.3, 3.3, 1.0, DARK, top=False, name="cap", bottom=True)
    cab(m, -4.4, 4.4, 30.7, 31.1, -2.5, 2.5, 0.8, M.flat((30, 44, 84), 0.03), name="solar", top=cells)
    # the plug in its holster, its cable in a loop
    m.box(T, 4.4, 14.6, -1.6, 5.1, 19.4, 1.6, M.black, name="holster")
    P.tube(m, T, (5.0, 18.0, 0.0), (6.0, 18.0, 0.0), 1.2, M.plastic, 12, "socket")
    P.tube(m, T, (5.8, 18.0, 0), (7.0, 17.7, 0), 0.95, M.black, 12, "plug")
    m.rod(T, (6.7, 17.9, 0), (7.4, 14.6, 0), (0.8, 0.9), M.black, "plug_grip")
    m.box(T, 6.6, 18.4, -0.3, 7.3, 18.8, 0.3, B, name="plug_button")
    CB = M.flat((36, 38, 42), 0.05)
    hose(m, [(7.4, 14.7, 0), (7.6, 12.0, 0.2), (7.7, 6.6, 0.7), (7.3, 4.4, 1.0), (6.4, 3.4, 1.2), (5.5, 4.4, 1.3), (5.1, 7.0, 1.3), (4.4, 8.2, 1.3)], 0.5, CB, "cable")
    P.tube(m, T, (4.4, 8.4, 1.3), (5.2, 8.0, 1.3), 0.6, M.black, 8, "gland")
    return m


def cells(F, rgba):
    rgba[..., :3] = (28, 44, 92)
    rgba[(np.mod(F.a, 1.5) < 0.26) | (np.mod(F.b, 1.5) < 0.26), :3] = (110, 130, 170)


def bolt_sign(F, rgba):
    """The yellow triangle with a lightning bolt."""
    x, y = F.a - F.w / 2, F.b
    rgba[..., :3] = (206, 208, 210)
    t = np.abs(x) < (y - 0.1) * 0.62
    rgba[t & (y < 2.5), :3] = (30, 30, 32)
    rgba[(np.abs(x) < (y - 0.6) * 0.6) & (y < 2.2), :3] = (246, 200, 30)
    rgba[(np.abs(x + (y - 1.5) * 0.35) < 0.2) & (y > 0.95) & (y < 2.1), :3] = (30, 30, 32)


# ---------------------------------------------------------------- benches

def car_workbench():
    m = Block("car_workbench", "Car Workbench")
    R, D = M.coat((186, 34, 34), 0.7), M.coat((138, 26, 26), 0.7)
    WD = M.wood((156, 108, 62))
    for i in range(4):  # a butcher-block top of four boards
        m.box(T, -8.0, 13.4, -8.0 + i * 4, 8.0, 16.0, -4.05 + i * 4, M.wood((156 + (i % 2) * 8, 108 + (i % 2) * 6, 62)), name="board", split=20)
    m.box(T, -7.9, 13.1, -7.9, 7.9, 13.5, 7.9, D, name="apron", split=20)
    for sx in (-1, 1):
        for sz in (-1, 1):
            a, b = sorted((sx * 5.4, sx * 7.4))
            c, d = sorted((sz * 5.4, sz * 7.4))
            cab(m, a, b, 0.5, 13.2, c, d, 0.4, R, top=False, name="leg")
            m.box(T, a - 0.3, 0.0, c - 0.3, b + 0.3, 0.6, d + 0.3, M.black, name="leg_foot")
            P.roundel(m, T, (sx * 6.4, 12.2, sz * 7.44), 2, sz, 0.4, M.chrome, "leg_bolt", "leg_bolt")
    for z in (-6.8, 6.2):
        m.box(T, -5.6, 11.6, z, 5.6, 13.2, z + 0.6, R, name="rail")
    for x in (-6.8, 6.2):
        m.box(T, x, 11.6, -5.6, x + 0.6, 13.2, 5.6, R, name="rail")
    m.box(T, -7.0, 3.0, -6.2, 7.0, 3.8, 6.2, WD, name="shelf", split=20)
    m.box(T, -7.0, 2.4, -6.6, 7.0, 3.6, -6.1, D, name="shelf_rail")
    m.box(T, -7.0, 2.4, 6.1, 7.0, 3.6, 6.6, D, name="shelf_rail")
    # a bank of drawers under one end
    m.box(T, 0.9, 5.9, -6.1, 5.6, 13.1, 5.6, D, name="drawers")
    for i in range(3):
        y = 6.2 + i * 2.3
        m.box(T, 1.2, y, -6.4, 5.3, y + 2.0, -6.0, R, name="drawer")
        m.box(T, 2.2, y + 1.25, -6.75, 4.3, y + 1.55, -6.35, M.chrome, name="drawer_handle")
    toolbox(m, 2.8, 3.8, -1.6, 6.0, 3.4, 2.0, (44, 84, 150))
    tyre(m, (-3.2, 5.0, 0.6), 1, 3.6, 1.2)
    tyre(m, (-3.1, 7.4, 0.8), 1, 3.6, 1.2, (150, 154, 160))
    # an engine on the bench: block, heads, pulleys, intake
    IR = M.flat((92, 96, 102), 0.08)
    x, z = 3.0, 1.6
    m.box(T, x - 2.6, 16.0, z - 2.6, x + 2.6, 16.8, z + 3.0, M.black, name="engine_sump")
    m.box(T, x - 2.2, 16.6, z - 2.8, x + 2.2, 19.0, z + 3.2, IR, name="engine_block")
    for s in (-1, 1):
        with m.placed((0, 0, -s * 32), (x + s * 1.5, 18.6, z)):
            m.box(T, x + s * 1.5 - 1.1, 18.4, z - 2.7, x + s * 1.5 + 1.1, 20.2, z + 3.1, IR, name="engine_head")
            m.box(T, x + s * 1.5 - 0.95, 20.2, z - 2.5, x + s * 1.5 + 0.95, 21.1, z + 2.9, R, name="valve_cover")
            for i in range(3):
                m.box(T, x + s * 1.5 - 0.3, 21.1, z - 2.0 + i * 1.7, x + s * 1.5 + 0.3, 21.3, z - 1.0 + i * 1.7, M.chrome, name="valve_rib")
        for i in range(4):
            q = z - 2.0 + i * 1.45
            m.rod(T, (x + s * 2.4, 18.6, q), (x + s * 3.4, 17.6, q + 0.3), 0.3, M.flat((166, 130, 96), 0.08), "header")
        m.rod(T, (x + s * 3.4, 17.5, z - 2.0), (x + s * 3.4, 17.0, z + 3.4), 0.4, M.flat((150, 118, 88), 0.08), "manifold")
    m.box(T, x - 0.9, 19.0, z - 2.0, x + 0.9, 20.8, z + 2.4, M.alu, name="intake")
    turn(m, x, z + 0.2, [(20.8, 1.2), (21.1, 1.9), (22.1, 1.9), (22.3, 1.5)], 14, M.chrome, "air_filter")
    P.roundel(m, T, (x, 22.32, z + 0.2), 1, 1, 1.5, M.chrome, "air_filter_top")
    P.tube(m, T, (x, 22.2, z + 0.2), (x, 22.6, z + 0.2), 0.25, M.black, 6, "wing_nut")
    for a, b, r in ((0, 17.4, 1.15), (-1.3, 19.0, 0.75), (1.3, 19.2, 0.75)):
        P.tube(m, T, (x + a, b, z - 3.4), (x + a, b, z - 2.7), r, M.iron, 12, "pulley")
        P.roundel(m, T, (x + a, b, z - 3.44), 2, -1, r * 0.6, M.chrome, "pulley_hub")
    m.rod(T, (x - 1.15, 17.2, z - 3.1), (x - 2.0, 19.1, z - 3.1), 0.2, M.rubber, "belt")
    m.rod(T, (x + 1.15, 17.2, z - 3.1), (x + 2.0, 19.3, z - 3.1), 0.2, M.rubber, "belt")
    m.rod(T, (x - 1.1, 19.75, z - 3.1), (x + 1.1, 19.95, z - 3.1), 0.2, M.rubber, "belt")
    vice(m, -5.4, 16.0, -5.6)
    m.panel(T, [(-7.2, 16.05, -2.4), (-1.6, 16.05, -2.9), (-1.2, 16.05, 1.3), (-6.8, 16.05, 1.8)], plan(), out=(0, 1, 0), along=(1, 0, 0), name="blueprint", grow=0.0, ao=0.4)
    wrench(m, -4.0, 16.05, 3.6, 4.6, 68)
    wrench(m, -3.6, 16.05, 5.2, 3.6, 80)
    turn(m, -6.7, 4.6, [(16.0, 0.8), (17.8, 0.8)], 10, M.flat((240, 240, 236), 0.03), "mug")
    P.roundel(m, T, (-6.7, 17.7, 4.6), 1, 1, 0.75, M.flat((70, 44, 28), 0.02), "coffee")
    turn(m, 0.3, -5.8, [(16.0, 0.65), (18.0, 0.65), (18.3, 0.3)], 8, M.flat((40, 130, 70), 0.04), "spray_can")
    turn(m, 0.3, -5.8, [(18.2, 0.35), (18.8, 0.35)], 6, M.flat((236, 236, 232), 0.0), "spray_cap")
    return m


def repair_bench():
    m = Block("repair_bench", "Repair Bench")
    B, D = M.coat((38, 84, 164), 0.7), M.coat((26, 58, 116), 0.7)
    for x in (-6.0, 6.0):
        for z in (-5.4, 5.0):
            m.ring(T, (x, 0.75, z), 0, 0.75, 0.35, 10, M.rubber, 0, "caster", "caster", only=["up"])
            for d in (-1, 1):
                P.roundel(m, T, (x + d * 0.35, 0.75, z), 0, d, 0.75, M.flat((70, 72, 78), 0.03), "caster", "caster_side")
            m.box(T, x - 0.6, 1.0, z - 0.5, x + 0.6, 1.7, z + 0.5, M.iron, name="caster_fork")
    cab(m, -7.5, 7.5, 1.5, 13.0, -7.0, 6.5, 0.8, B, top=False, name="chest", bottom=True)
    y = 2.2
    for i, h in enumerate((2.7, 2.3, 1.9, 1.5, 1.5)):  # deep drawers at the bottom, thin ones above
        m.box(T, -6.6, y, -7.3, 6.6, y + h - 0.25, -6.9, B, name="drawer")
        m.box(T, -6.4, y + h - 0.75, -7.6, 6.4, y + h - 0.4, -7.2, M.chrome, name="drawer_handle")
        y += h
    P.tube(m, T, (-7.8, 11.2, -5.0), (-7.8, 11.2, 4.5), 0.35, M.chrome, 8, "push_bar")
    for z in (-4.6, 4.1):
        m.box(T, -7.9, 10.9, z - 0.3, -7.4, 11.5, z + 0.3, M.chrome, name="push_bar_end")
    P.roundel(m, T, (6.0, 12.2, -7.05), 2, -1, 0.35, M.chrome, "chest_lock", "chest_lock")
    cab(m, -7.9, 7.9, 13.0, 14.0, -7.5, 7.4, 0.8, M.black, top=False, name="top_edge", bottom=True)
    cab(m, -7.8, 7.8, 14.0, 15.0, -7.4, 7.3, 0.8, M.flat((150, 154, 160), 0.05), top=M.tread_plate((166, 170, 176)), name="top")
    # the pegboard and what hangs on it
    m.box(T, -8.0, 15.0, 7.0, 8.0, 28.0, 8.0, {"*": B, "north": pegs}, name="pegboard", split=20)
    for y in (17.4, 21.5, 25.6):  # stiffeners across its back, and its feet bolted to the chest
        m.box(T, -7.4, y - 0.5, 7.9, 7.4, y + 0.5, 8.3, D, name="stiffener", split=20)
    for x in (-5.6, 5.6):
        m.box(T, x - 0.9, 9.6, 6.4, x + 0.9, 16.4, 7.1, D, name="board_foot")
        for y in (10.4, 12.2):
            P.roundel(m, T, (x, y, 7.12), 2, 1, 0.35, M.chrome, "board_bolt", "board_bolt")
    for a, b, c, d in ((-8.0, 15.0, -7.4, 28.0), (7.4, 15.0, 8.0, 28.0), (-7.4, 27.4, 7.4, 28.0)):
        m.box(T, a, b, 6.7, c, d, 7.1, B, name="pegboard_frame", split=20)
    tyre(m, (3.9, 21.3, 5.9), 2, 3.1, 1.0)
    P.tube(m, T, (3.9, 21.3, 4.6), (3.9, 21.3, 5.4), 0.4, M.chrome, 8, "tyre_peg")
    for i, L in enumerate((3.2, 2.7, 2.2)):
        wrench(m, -0.9 - i * 1.35, 21.4 + L / 2 - 1.2, 6.75, L * 1.45, rot=(90, 0, 0))
    # a hammer, a saw, screwdrivers
    m.rod(T, (-5.6, 17.2, 6.6), (-5.6, 22.0, 6.6), (0.55, 0.5), M.wood((176, 124, 70)), "hammer_handle")
    m.box(T, -6.9, 21.8, 6.2, -4.5, 22.9, 7.0, M.iron, name="hammer_head")
    m.box(T, -4.9, 21.9, 6.1, -4.3, 22.8, 7.1, M.chrome, name="hammer_face")
    for i, c in enumerate(((240, 180, 30), (206, 40, 40), (60, 160, 80))):
        x = -3.7 + i * 1.3
        P.tube(m, T, (x, 17.8, 6.6), (x, 19.0, 6.6), 0.4, M.flat(c, 0.03), 8, "driver_handle")
        m.rod(T, (x, 16.0, 6.6), (x, 17.8, 6.6), 0.2, M.chrome, "driver_blade")
    m.panel(T, [(-7.0, 24.4, 6.6), (-1.6, 24.4, 6.6), (-1.6, 25.6, 6.6), (-7.0, 26.6, 6.6)], M.alu, out=(0, 0, -1), along=(1, 0, 0), name="saw", back=M.alu)
    m.box(T, -1.8, 24.0, 6.3, 0.4, 26.0, 6.9, M.wood((176, 124, 70)), name="saw_handle")
    # a strip lamp over it all
    m.box(T, -7.6, 28.0, 6.4, -7.0, 28.6, 7.8, DARK, name="lamp_arm")
    m.box(T, 7.0, 28.0, 6.4, 7.6, 28.6, 7.8, DARK, name="lamp_arm")
    m.panel(T, [(-8, 27.6, 2.8), (8, 27.6, 2.8), (8, 28.7, 4.2), (-8, 28.7, 4.2)], B, out=(0, 1, -1), along=(1, 0, 0), name="hood", back=M.flat((230, 230, 226), 0.02))
    m.panel(T, [(-8, 28.7, 4.2), (8, 28.7, 4.2), (8, 28.7, 7.4), (-8, 28.7, 7.4)], B, out=(0, 1, 0), along=(1, 0, 0), name="hood", back=M.flat((230, 230, 226), 0.02))
    P.tube(m, "lights", (-6.8, 27.8, 4.9), (6.8, 27.8, 4.9), 0.45, M.flat((250, 252, 255), 0.0, edged=False), 8, "tube_lamp")
    for x in (-7.2, 7.2):
        m.box(T, x - 0.4, 27.3, 4.4, x + 0.4, 28.7, 5.4, M.flat((230, 230, 226), 0.02), name="tube_end")
    vice(m, 5.4, 15.0, -5.0, (176, 36, 36))
    oil_can(m, 1.6, 15.0, -2.8)
    battery(m, -5.2, 15.0, 3.0)
    toolbox(m, 1.0, 15.0, 2.4, 5.4, 3.0, 2.8, turn_=8)
    wrench(m, -2.4, 15.02, -5.4, 4.4, 74)
    with m.placed((0, -14, 0), (-5.2, 15, -2.6)):
        m.box(T, -6.8, 15.0, -3.6, -3.6, 15.3, -1.4, M.flat((52, 92, 160), 0.2), name="rag")
        m.box(T, -6.2, 15.3, -3.4, -3.9, 15.6, -1.7, M.flat((60, 102, 172), 0.2), name="rag")
    return m


def pegs(F, rgba):
    rgba[..., :3] = (196, 198, 200)
    rgba[(np.mod(F.a, 1.0) < 0.26) & (np.mod(F.b, 1.0) < 0.26), :3] = (74, 78, 86)


def tuning_bench():
    m = Block("tuning_bench", "Tuning Bench")
    R, D = M.coat((186, 32, 34), 0.8), M.flat((30, 31, 34), 0.05)
    cab(m, -7, 7, 0.9, 10.0, -4, 5, 0.9, R, top=False, name="cabinet")
    m.box(T, -6.4, 0.0, -3.5, 6.4, 1.0, 4.6, M.black, name="kick")
    for i in range(2):
        for x0, x1 in ((-6.2, -0.2), (0.2, 6.2)):
            y = 1.6 + i * 4.1
            m.box(T, x0, y, -4.3, x1, y + 3.7, -3.9, R, name="drawer")
            m.box(T, x0 + 1.4, y + 2.5, -4.65, x1 - 1.4, y + 2.9, -4.25, M.chrome, name="drawer_handle")
    for i in range(3):
        m.box(T, -5.0 + i * 3.6, 2.0, 4.9, -2.2 + i * 3.6, 9.0, 5.2, D, name="back_door")
    cab(m, -7.6, 7.6, 10.0, 11.0, -5.0, 5.5, 0.8, M.flat((108, 112, 118), 0.05), top=M.tread_plate((132, 136, 142)), name="top", bottom=True)
    # a dyno's screen, a turbo, a set of spanners, a coil spring
    monitor(m, 3.2, 11.0, 0.6, 6.2, 4.2, 180.0, dyno)
    keyboard(m, 3.2, 11.0, -3.0, 4.4, 1.7)
    AL, HOT = M.brushed((186, 190, 196)), M.flat((128, 104, 86), 0.1)
    x, y, z = -3.6, 13.4, 1.2
    m.box(T, x - 1.8, 11.0, z - 1.0, x + 1.8, 11.5, z + 1.8, M.iron, name="turbo_stand")
    m.box(T, x - 0.6, 11.4, z - 0.2, x + 0.6, 12.4, z + 1.2, M.iron, name="turbo_stand")
    for q, r, mat in ((-1.1, 2.2, AL), (1.5, 2.0, HOT)):  # cold side and hot side, each a snail
        for i in range(12):
            a0, a1 = 2 * math.pi * i / 12, 2 * math.pi * (i + 1) / 12
            k = lambda a: r * (0.72 + 0.28 * a / (2 * math.pi))
            m.rod(T, (x + k(a0) * 0.72 * math.cos(a0), y + k(a0) * 0.72 * math.sin(a0), z + q), (x + k(a1) * 0.72 * math.cos(a1), y + k(a1) * 0.72 * math.sin(a1), z + q), 0.55 + 0.5 * i / 12, mat, "turbo_housing")
    P.tube(m, T, (x, y, z - 2.6), (x, y, z - 1.0), 1.15, AL, 12, "turbo_inlet")
    P.roundel(m, T, (x, y, z - 2.62), 2, -1, 0.9, blades, "turbo_wheel")
    P.tube(m, T, (x, y, z - 0.8), (x, y, z + 1.4), 0.9, M.iron, 10, "turbo_core")
    P.tube(m, T, (x + 1.6, y, z - 1.1), (x + 1.6, y + 2.4, z - 1.1), 0.75, AL, 10, "turbo_outlet")
    wrench(m, -4.6, 11.02, -3.6, 4.4, 74)
    wrench(m, -4.2, 11.02, -2.4, 3.2, 82)
    for i in range(4):
        m.ring(T, (-6.4, 11.5 + i * 0.75, 3.8), 0.75, 1.0, 0.16, 10, M.flat((240, 190, 30), 0.03), 1, "spring", "spring", only=["up"])
        P.roundel(m, T, (-6.4, 11.66 + i * 0.75, 3.8), 1, 1, 1.0, M.flat((240, 190, 30), 0.03), "spring", "spring_top")
    # the sign, over a chequered strip
    def check(F, rgba):
        k = (np.floor((F.x + 8) / 0.75) + np.floor((F.y - 19) / 0.75)).astype(int) % 2 == 0
        rgba[..., :3] = np.where(k[..., None], (240, 240, 238), (26, 26, 28))
    m.box(T, -7.4, 19.0, 6.2, 7.4, 20.5, 6.6, check, name="check_strip", split=20)
    board(m, "TUNING", (240, 240, 238), (26, 27, 31), (206, 208, 212))
    return m


def parts_bench():
    """Where a custom car's parts are made: a drill press, a grinder and a half-made piston on a steel bench."""
    m = Block("parts_bench", "Parts Bench")
    R, D = M.coat((38, 92, 116), 0.8), M.flat((30, 31, 34), 0.05)
    YL, GN = M.flat((240, 190, 30), 0.04), M.coat((62, 122, 84), 0.7)
    ST, BR = M.brushed((176, 180, 186)), M.flat((190, 150, 74), 0.08)
    # the bench: a cupboard, a stack of drawers, bar stock on the shelf between them
    for sx in (-1, 1):
        for sz in (-1, 1):
            m.box(T, sx * 7.2 - 0.6, 0.0, sz * 4.6 - 0.6, sx * 7.2 + 0.6, 10.2, sz * 4.6 + 0.6, D, name="leg")
    m.box(T, -7.0, 1.6, -4.4, 7.0, 2.3, 5.0, D, name="shelf", split=20)
    cab(m, 1.4, 6.7, 2.2, 10.0, -4.4, 4.8, 0.6, R, top=False, name="drawers")
    for i in range(3):
        y = 2.6 + i * 2.45
        m.box(T, 1.8, y, -4.75, 6.3, y + 2.1, -4.3, R, name="drawer")
        m.box(T, 2.8, y + 1.35, -5.1, 5.3, y + 1.7, -4.7, M.chrome, name="drawer_handle")
    for i, (x, y, r, mat) in enumerate(((-5.6, 3.0, 0.7, ST), (-4.1, 3.0, 0.7, BR), (-2.6, 2.9, 0.6, ST), (-4.9, 4.2, 0.6, BR), (-3.4, 4.1, 0.55, ST))):
        P.tube(m, T, (x, y, -3.6), (x, y, 4.4), r, mat, 10, "bar_stock")
        P.roundel(m, T, (x, y, -3.62), 2, -1, r * 0.9, mat, "bar_end")
    m.box(T, -6.6, 6.6, 0.4, 0.9, 7.1, 4.8, D, name="half_shelf")
    for i, c in enumerate(((206, 60, 44), (44, 100, 180), (240, 180, 40))):
        x = -6.2 + i * 2.3
        m.box(T, x, 7.1, 1.0, x + 2.0, 9.0, 4.4, M.flat(c, 0.04), name="bin")
        m.box(T, x + 0.25, 8.6, 1.25, x + 1.75, 9.05, 4.15, M.iron, name="bolts")
    cab(m, -7.8, 7.8, 10.0, 11.0, -5.2, 5.6, 0.6, M.flat((96, 100, 106), 0.05), top=M.brushed((150, 154, 160)), name="top", bottom=True)
    # the drill press
    x, z = 4.6, 2.2
    cab(m, x - 2.2, x + 2.2, 11.0, 11.6, z - 3.4, z + 2.2, 0.5, GN, name="press_foot")
    P.tube(m, T, (x, 11.6, z + 0.9), (x, 21.6, z + 0.9), 0.62, M.chrome, 12, "press_column")
    m.box(T, x - 1.9, 14.0, z - 3.3, x + 1.9, 14.5, z + 0.2, M.iron, name="press_table")
    m.box(T, x - 0.9, 13.3, z - 0.4, x + 0.9, 14.6, z + 1.8, GN, name="press_table_arm")
    cab(m, x - 1.5, x + 1.5, 17.6, 20.6, z - 3.0, z + 2.6, 0.6, GN, name="press_head", bottom=True)
    cab(m, x - 1.3, x + 1.3, 20.6, 21.8, z - 2.8, z + 2.4, 0.9, D, name="press_belt_cover")
    m.box(T, x - 0.9, 18.4, z - 3.3, x + 0.9, 19.8, z - 2.9, YL, name="press_badge")
    P.tube(m, T, (x, 17.6, z - 1.7), (x, 16.6, z - 1.7), 0.75, M.chrome, 12, "press_quill")
    P.tube(m, T, (x, 16.6, z - 1.7), (x, 15.7, z - 1.7), 0.55, M.iron, 10, "press_chuck")
    P.tube(m, T, (x, 15.7, z - 1.7), (x, 14.6, z - 1.7), 0.16, M.chrome, 6, "press_bit")
    m.rod(T, (x + 1.4, 18.6, z - 1.2), (x + 2.2, 18.6, z - 1.2), 0.5, M.chrome, "press_hub")
    for i in range(3):
        a = math.radians(20 + i * 120)
        end = (x + 2.6, 18.6 + 2.2 * math.sin(a), z - 1.2 + 2.2 * math.cos(a))
        m.rod(T, (x + 2.0, 18.6, z - 1.2), end, 0.22, M.chrome, "press_spoke")
        m.box(T, end[0] - 0.4, end[1] - 0.4, end[2] - 0.4, end[0] + 0.4, end[1] + 0.4, end[2] + 0.4, M.black, name="press_knob")
    # a gear being drilled
    m.ring(T, (x, 14.5, z - 1.7), 0.4, 1.3, 0.5, 14, ST, 1, "gear_blank", "gear_blank", only=["up", "out"])
    # the grinder
    x, y, z = -5.0, 13.2, 1.4
    m.box(T, x - 1.0, 11.0, z - 1.0, x + 1.0, 12.4, z + 1.0, D, name="grinder_foot")
    P.tube(m, T, (x - 1.5, y, z), (x + 1.5, y, z), 1.25, R, 14, "grinder_motor")
    for s in (-1, 1):
        a, b = sorted((x + s * 1.6, x + s * 2.4))
        P.tube(m, T, (a, y, z), (b, y, z), 1.7, M.flat((150, 146, 138) if s > 0 else (112, 66, 52), 0.12), 14, "grinder_wheel")
        P.roundel(m, T, ((b if s > 0 else a) + s * 0.03, y, z), 0, s, 1.6, M.flat((150, 146, 138) if s > 0 else (112, 66, 52), 0.12), "grinder_side")
        P.roundel(m, T, ((b if s > 0 else a) + s * 0.08, y, z), 0, s, 0.5, M.chrome, "grinder_nut")
        m.box(T, a - 0.1, y - 0.9, z - 2.5, b + 0.1, y - 0.6, z - 1.7, M.iron, name="grinder_rest")
        m.box(T, a - 0.15, y + 1.3, z - 0.8, b + 0.15, y + 1.9, z + 1.2, D, name="grinder_guard")
    m.box(T, x - 0.4, y - 0.3, z - 1.4, x + 0.4, y + 0.3, z - 1.15, M.flat((206, 40, 40), 0.02), name="grinder_switch")
    # a piston and its rod, a pair of spanners, a drawing
    P.tube(m, T, (0.4, 11.0, -1.4), (0.4, 13.0, -1.4), 1.2, M.brushed((196, 200, 206)), 14, "piston")
    P.roundel(m, T, (0.4, 13.02, -1.4), 1, 1, 1.15, M.brushed((206, 210, 216)), "piston_crown")
    for y in (12.2, 12.6):
        P.tube(m, T, (0.4, y, -1.4), (0.4, y + 0.16, -1.4), 1.24, D, 14, "piston_ring")
    m.panel(T, [(-3.6, 11.05, -4.8), (-0.9, 11.05, -4.9), (-0.8, 11.05, -2.6), (-3.5, 11.05, -2.4)], plan(), out=(0, 1, 0), along=(1, 0, 0), name="blueprint", grow=0.0, ao=0.4)
    wrench(m, -6.6, 11.02, -3.8, 3.0, 84)
    wrench(m, 2.4, 11.02, -3.9, 3.4, 78)
    m.box(T, -7.4, 19.0, 6.2, 7.4, 20.5, 6.6, HAZ, name="hazard_strip", split=20)
    board(m, "PARTS", (240, 240, 238), (26, 27, 31), (206, 208, 212))
    return m


def dyno(F, rgba):
    """Power and torque curves."""
    i, j = F.a / F.w, 1 - F.b / F.h
    rgba[..., :3] = (18, 24, 30)
    rgba[(np.mod(F.a, 1.0) < 0.26) | (np.mod(F.b, 1.0) < 0.26), :3] = (36, 50, 58)
    rgba[np.abs(j - (0.12 + 0.75 * np.sin(np.clip(i, 0, 1) * 1.9) ** 1.4)) < 0.055, :3] = (70, 230, 120)
    rgba[np.abs(j - (0.3 + 0.35 * np.sin(np.clip(i * 1.15, 0, 1) * 2.6))) < 0.05, :3] = (255, 170, 40)


def blades(F, rgba):
    rgba[..., :3] = (24, 25, 28)
    t = np.arctan2(F.b - F.h / 2, F.a - F.w / 2)
    r = np.hypot(F.b - F.h / 2, F.a - F.w / 2)
    rgba[(np.sin(t * 6 + r * 2.5) > 0.1), :3] = (196, 200, 206)
    rgba[r < 0.3, :3] = (226, 230, 236)


# ---------------------------------------------------------------- desks

def clerk(m, x, c, sc=None, y=12.0):
    """What every clerk has: a screen turned to them, a keyboard, a mouse."""
    monitor(m, x, y, -0.4, 5.6, 3.9, 0.0, sc or ui(c))
    keyboard(m, x, y, 2.4, 4.6, 1.8)


def dealership():
    m = Block("dealership", "Car Dealership")
    R = (190, 30, 34)
    desk(m, R, WHITE)
    clerk(m, 2.6, R)
    # brochures in a stand, a pen, a set of keys, a model car
    for i, c in enumerate(((44, 100, 180), (206, 40, 40), (240, 180, 40))):
        with m.placed((-16, 0, 0), (-4.6, 12, -2.2 + i * 0.8)):
            m.box(T, -6.0, 12.2, -2.4 + i * 0.8, -3.2, 15.4 + i * 0.5, -2.2 + i * 0.8, {"*": paper(), "north": brochure(c)}, name="brochure")
    m.box(T, -6.4, 12.0, -3.4, -2.8, 13.0, -2.9, M.flat((60, 62, 68), 0.03), name="brochure_stand")
    m.box(T, -6.4, 12.0, -3.4, -2.8, 12.25, 0.4, M.flat((60, 62, 68), 0.03), name="brochure_stand")
    little_car(m, -4.4, 12.0, 2.8, (36, 110, 190))
    P.tube(m, T, (0.2, 12.1, -3.6), (1.2, 12.1, -3.4), 0.3, M.gold, 8, "key_ring")
    m.rod(T, (1.1, 12.12, -3.4), (2.6, 12.12, -3.0), 0.24, M.chrome, "key")
    m.box(T, -0.8, 12.0, -4.0, 0.3, 12.4, -3.2, M.black, name="key_fob")
    board(m, "CARS", R, (240, 240, 236), R, lamps=False)
    # pennants on a string between the posts
    for i, c in enumerate(((206, 40, 40), (240, 190, 40), (50, 150, 80), (40, 100, 190), (206, 40, 40), (240, 190, 40), (50, 150, 80))):
        a = -6.4 + i * 1.85
        sag = lambda q: 31.4 - 0.9 * (1 - (q / 6.8) ** 2)
        m.panel(T, [(a, sag(a), 7.0), (a + 1.6, sag(a + 1.6), 7.0), (a + 0.8, sag(a + 0.8) - 1.7, 6.7)], M.flat(c, 0.03), out=(0, 0, -1), along=(1, 0, 0), name="pennant", back=M.flat(c, 0.03))
        m.rod(T, (a - 0.2, sag(a - 0.2), 7.0), (a + 1.65, sag(a + 1.65), 7.0), 0.14, M.black, "string")
    return m


def brochure(c):
    def f(F, rgba):
        i, j = F.a / F.w, F.b / F.h
        rgba[..., :3] = c
        rgba[(j > 0.45) & (j < 0.62) & (i > 0.1) & (i < 0.9), :3] = (244, 244, 240)
        rgba[(j > 0.33) & (j < 0.5) & (i > 0.28) & (i < 0.7), :3] = (244, 244, 240)
        rgba[(j > 0.76) & (j < 0.84) & (i > 0.15) & (i < 0.7), :3] = (244, 244, 240)
    return f


def little_car(m, x, y, z, c, s=1.0):
    C = M.coat(c, 0.8)
    m.box(T, x - 1.9 * s, y + 0.35, z - 0.9 * s, x + 1.9 * s, y + 1.05, z + 0.9 * s, C, name="little_car")
    m.box(T, x - 0.8 * s, y + 1.05, z - 0.75 * s, x + 1.2 * s, y + 1.7, z + 0.75 * s, {"*": M.flat((30, 40, 52), 0.02), "up": C}, name="little_car_cabin")
    for a in (-1.15, 1.15):
        m.ring(T, (x + a * s, y + 0.42, z), 0, 0.42, 0.95 * s, 8, M.rubber, 2, "little_wheel", "little_wheel", only=["up"])
        for d in (-1, 1):
            P.roundel(m, T, (x + a * s, y + 0.42, z + d * 0.96 * s), 2, d, 0.42, M.rubber, "little_wheel", "little_wheel_s")
            P.roundel(m, T, (x + a * s, y + 0.42, z + d * 1.0 * s), 2, d, 0.22, M.chrome, "little_hub", "little_hub")


def rental_desk():
    m = Block("rental_desk", "Rental Desk")
    B = (30, 98, 186)
    desk(m, B, (246, 190, 40))
    clerk(m, 3.0, B)
    # a bell, a clipboard
    turn(m, -1.6, -3.0, [(12.0, 1.05), (12.3, 1.05)], 10, M.black, "bell_foot")
    turn(m, -1.6, -3.0, [(12.3, 0.95), (12.8, 0.85), (13.2, 0.45), (13.3, 0.05)], 10, M.gold, "bell")
    P.tube(m, T, (-1.6, 13.2, -3.0), (-1.6, 13.7, -3.0), 0.22, M.chrome, 6, "bell_button")
    clipboard(m, -5.0, 12.0, 0.4, 10)
    # keys on hooks, each with its tag
    m.box(T, -4.6, 13.2, 6.3, 5.4, 19.2, 7.0, M.wood((166, 116, 66)), name="key_board", split=20)
    m.box(T, -4.8, 19.0, 6.1, 5.6, 19.5, 7.1, M.wood((128, 86, 48)), name="key_board_top", split=20)
    tags = ((206, 40, 40), (240, 190, 40), (50, 150, 80), (240, 240, 236), (40, 100, 190))
    for r in range(2):
        for i in range(5):
            x, y = -3.6 + i * 2.0, 18.0 - r * 2.8
            P.tube(m, T, (x, y, 5.8), (x, y, 6.4), 0.2, M.gold, 6, "hook")
            if (i + r * 3) % 5 != 2:
                m.box(T, x - 0.2, y - 1.2, 5.85, x + 0.2, y, 6.05, M.chrome, name="key")
                m.box(T, x - 0.45, y - 2.1, 5.8, x + 0.45, y - 1.1, 6.1, M.flat(tags[(i * 2 + r) % 5], 0.02), name="key_tag")
    board(m, "RENTALS", B, (240, 240, 236), B)
    return m


def clipboard(m, x, y, z, turn_=0.0):
    with m.placed((0, turn_, 0), (x, y, z)):
        m.box(T, x - 1.5, y, z - 2.0, x + 1.5, y + 0.2, z + 2.0, M.wood((150, 104, 60)), name="clipboard")
        m.box(T, x - 1.3, y + 0.2, z - 1.6, x + 1.3, y + 0.32, z + 1.8, {"*": M.flat((242, 242, 238), 0.0), "up": paper(head=(40, 90, 180))}, name="form")
        m.box(T, x - 0.7, y + 0.2, z - 2.1, x + 0.7, y + 0.6, z - 1.5, M.chrome, name="clip")
    m.rod(T, (x + 1.9, y + 0.15, z - 1.2), (x + 2.2, y + 0.15, z + 1.4), 0.26, M.flat((30, 60, 140), 0.0), "pen")


def dmv_office():
    m = Block("dmv_office", "DMV Office")
    B = (34, 62, 122)
    desk(m, B, (226, 228, 232))
    clerk(m, 3.6, B)
    # the licence camera on its stand, the take-a-number box, forms
    turn(m, -1.4, -0.6, [(12.0, 1.0), (12.3, 1.0), (12.5, 0.4)], 10, M.black, "camera_foot")
    pole(m, -1.4, -0.6, 12.4, 15.4, 0.24, M.chrome, 8, "camera_stand")
    m.box(T, -2.5, 15.3, -1.2, -0.3, 17.0, 0.1, M.black, name="camera")
    m.box(T, -2.1, 17.0, -0.9, -1.2, 17.5, -0.2, M.black, name="camera_flash")
    P.tube(m, T, (-1.4, 16.1, -2.0), (-1.4, 16.1, -1.1), 0.7, M.plastic, 12, "camera_lens")
    P.roundel(m, T, (-1.4, 16.1, -2.03), 2, -1, 0.5, M.flat((44, 60, 110), 0.0), "camera_glass")
    m.box(T, -0.8, 16.5, -1.26, -0.5, 16.8, -1.15, M.flat((240, 40, 40), 0.0), name="camera_dot")
    R = M.coat((200, 34, 34), 0.7)
    turn(m, -5.4, -3.0, [(12.0, 1.3), (12.4, 1.3), (13.0, 0.8), (13.4, 1.1), (15.0, 1.1), (15.4, 0.6), (15.5, 0.05)], 12, R, "ticket_box")
    m.box(T, -6.0, 13.2, -4.7, -4.8, 13.4, -3.8, M.flat((244, 244, 240), 0.0), name="ticket")
    clipboard(m, -5.0, 12.0, 1.9, -6)
    # an eye chart on the back
    m.box(T, -4.2, 12.6, 6.3, 3.6, 20.4, 7.0, M.black, name="chart_frame", split=20)

    def chart(F, rgba):
        rgba[..., :3] = (246, 246, 242)
        t = np.zeros(rgba.shape[:2], bool)
        for s, y, k in (("E", 18.4, 0.375), ("F P", 16.0, 0.25), ("TOZ", 14.0, 0.25)):
            w = M.text_width(s) * k
            x = -0.3 + w / 2
            for ch in s:
                rows = M.FONT.get(ch, M.FONT[" "])
                for j, row in enumerate(rows):
                    for i, bit in enumerate(row):
                        if bit == "#":
                            t |= (x - F.x >= i * k) & (x - F.x < (i + 1) * k) & (y + 3.5 * k - F.y >= j * k) & (y + 3.5 * k - F.y < (j + 1) * k)
                x -= (len(rows[0]) + 1) * k
        rgba[t, :3] = (24, 24, 26)
    face(m, -3.8, 3.2, 13.0, 20.0, 6.26, chart, name="chart")
    board(m, "DMV", (240, 240, 238), B, (206, 210, 216))
    return m


def impound_office():
    m = Block("impound_office", "Impound Office")
    G, D = M.flat((72, 75, 81), 0.06), M.flat((46, 48, 53), 0.06)
    cab(m, -6.2, 6.2, 0.0, 3.0, -3.2, 6.2, 0.9, HAZ, top=False, name="base")
    cab(m, -6.0, 6.0, 3.0, 10.4, -3.0, 6.0, 0.9, G, top=False, name="booth")
    for i in range(4):
        m.box(T, -4.9 + i * 2.6, 4.0, -3.25, -2.9 + i * 2.6, 9.4, -2.9, D, name="booth_panel")
    cab(m, -6.6, 6.6, 10.4, 11.2, -4.2, 6.4, 0.9, D, top=M.flat((98, 102, 108), 0.05), name="counter", bottom=True)
    # the window: bars, a hatch, a clerk's screen behind
    for x in (-5.6, 5.6):
        for z in (-2.6, 5.6):
            m.box(T, x - 0.4, 11.2, z - 0.4, x + 0.4, 18.0, z + 0.4, STEEL, name="roof_post")
    for i in range(6):
        x = -4.2 + i * 1.68
        P.tube(m, T, (x, 11.2, 5.6), (x, 18.0, 5.6), 0.22, STEEL, 6, "bar", "impbar")
    m.box(T, -5.2, 14.4, 5.4, 5.2, 14.8, 5.8, STEEL, name="bar_rail")
    cab(m, -7.2, 7.2, 18.0, 19.0, -4.4, 6.4, 0.9, D, name="roof", bottom=True)
    cab(m, -7.3, 7.3, 18.0, 18.35, -4.5, 6.5, 0.9, M.flat((244, 196, 28), 0.03), top=False, name="roof_stripe")
    m.box("lights", -3.0, 17.7, -1.0, 3.0, 18.0, 0.4, M.flat((255, 246, 214), 0.0, edged=False), name="roof_lamp")
    monitor(m, 3.2, 11.2, 1.6, 4.4, 3.2, 0.0, ui((210, 150, 20)))
    keyboard(m, 3.2, 11.2, 3.8, 3.6, 1.4)
    clipboard(m, -3.4, 11.2, -1.0, 8)
    # a wheel clamp left on the counter, chains on the sign
    CL = M.flat((244, 196, 28), 0.04)
    for i in range(7):
        a0, a1 = [math.radians(-30 + 34 * q) for q in (i, i + 1)]
        m.rod(T, (-3.2 + 1.7 * math.cos(a0), 13.1 + 1.7 * math.sin(a0), 3.4), (-3.2 + 1.7 * math.cos(a1), 13.1 + 1.7 * math.sin(a1), 3.4), 0.5, CL, "clamp")
    m.box(T, -4.4, 12.4, 3.0, -2.0, 13.9, 3.9, CL, name="clamp_lock")
    P.roundel(m, T, (-3.2, 13.1, 2.96), 2, -1, 0.35, M.void, "clamp_key")
    for x in (-5.2, 5.2):
        for i in range(3):
            m.box(T, x - 0.3, 19.1 + i * 0.75, 6.0 + (i % 2) * 0.1, x + 0.3, 19.7 + i * 0.75, 6.3 + (i % 2) * 0.1, M.iron, name="chain")
    board(m, "IMPOUND", (24, 24, 26), (244, 196, 28), (30, 30, 33), lamps=False)
    # the barrier: a counterweighted arm, standing up
    cab(m, 6.4, 8.0, 0.0, 9.0, -7.0, -5.4, 0.35, D, name="barrier_post")
    cab(m, 6.3, 8.1, 0.0, 2.0, -7.1, -5.3, 0.35, HAZ, name="barrier_foot")
    P.tube(m, T, (6.2, 7.8, -6.2), (8.2, 7.8, -6.2), 0.5, M.chrome, 10, "barrier_pivot")

    def arm(F, rgba):
        k = np.mod(np.floor((F.y - 9.0) / 2.5), 2) < 0.5
        rgba[..., :3] = np.where(k[..., None], (206, 34, 34), (242, 242, 238))
    m.box(T, 6.8, 6.6, -6.55, 7.6, 24.0, -5.85, arm, name="barrier_arm", split=30)
    m.box(T, 6.5, 5.6, -6.8, 7.9, 7.0, -5.6, M.iron, name="counterweight")
    m.box("lights", 6.9, 24.0, -6.5, 7.5, 24.6, -5.9, M.flat((255, 60, 50), 0.0, edged=False), name="barrier_lamp")
    return m


def insurance_office():
    m = Block("insurance_office", "Insurance Office")
    N, GO = (28, 48, 104), (222, 176, 64)
    WD = M.wood((150, 98, 54))
    desk(m, N, GO, z0=-5.0, z1=4.0, tz=(-5.5, 4.5), panels=3, topmat=WD)
    # a shield with a tick, raised off the front
    sh = [(-2.6, 8.4), (0.0, 9.2), (2.6, 8.4), (2.5, 5.2), (1.5, 3.2), (0.0, 1.9), (-1.5, 3.2), (-2.5, 5.2)]

    def shield(F, rgba):
        x, y = -F.x, F.y
        d = np.minimum(np.minimum(2.55 - np.abs(x), 8.9 - y), (y - 1.9) - np.abs(x) * 0.95)
        rgba[..., :3] = (240, 242, 244)
        rgba[d < 0.55, :3] = GO
        t = (np.abs(y - (4.3 + (x + 0.3))) < 0.55) & (x > -0.3) & (x < 1.6) | (np.abs(y - (4.3 - (x + 0.3))) < 0.55) & (x <= -0.3) & (x > -1.5)
        rgba[t, :3] = (40, 150, 80)
    m.panel(T, [(a, b, -5.5) for a, b in sh], shield, out=(0, 0, -1), along=(1, 0, 0), name="shield", grow=0.0)
    for (a, b), (c, d) in zip(sh, sh[1:] + sh[:1]):
        m.panel(T, [(a, b, -5.5), (c, d, -5.5), (c, d, -4.9), (a, b, -4.9)], M.flat(GO, 0.03), out=(a + c, b + d - 11, 0), name="shield_edge", grow=0.0)
    # forms, a stamp on its pad, a pen in its stand, a green-shaded lamp
    for i in range(3):
        with m.placed((0, -8 + i * 9, 0), (-3.4, 12 + i * 0.14, -1.0)):
            m.box(T, -5.0, 12.0 + i * 0.14, -3.2, -1.8, 12.14 + i * 0.14, 1.2, {"*": M.flat((242, 242, 238), 0.0), "up": paper(head=N)}, name="form")
    m.box(T, 0.2, 12.0, -3.8, 2.4, 12.5, -2.0, M.black, name="ink_pad")
    m.box(T, 0.4, 12.5, -3.6, 2.2, 12.6, -2.2, M.flat((150, 30, 40), 0.03), name="ink")
    turn(m, 3.9, -2.8, [(12.0, 0.95), (12.6, 0.95), (12.9, 0.4), (13.6, 0.35), (14.0, 0.7), (14.6, 0.6), (14.8, 0.05)], 10, M.wood((120, 62, 34)), "stamp")
    m.box(T, -6.6, 12.0, 1.8, -4.4, 12.5, 3.2, M.gold, name="pen_stand")
    m.rod(T, (-5.5, 12.4, 2.5), (-6.3, 15.0, 1.8), 0.26, M.black, "pen")
    turn(m, 5.0, 1.8, [(12.0, 1.2), (12.4, 1.1), (12.7, 0.3)], 10, M.gold, "lamp_foot")
    pole(m, 5.0, 1.8, 12.6, 15.0, 0.2, M.gold, 6, "lamp_stand")
    P.tube(m, T, (3.0, 15.0, 1.6), (7.0, 15.0, 1.6), 0.95, M.coat((30, 120, 70), 1.0), 10, "lamp_shade")
    m.box("lights", 3.4, 14.0, 1.1, 6.6, 14.2, 2.1, M.flat((255, 244, 206), 0.0, edged=False), name="lamp_bulb")
    board(m, "INSURANCE", (240, 240, 238), N, GO, y0=16.0, y1=23.0, x=7.5, z0=1.5, z1=2.5, posts=((-6.0, 3.1), (6.0, 3.1)), py0=12.0, py1=22.6, bold=False, size=0.25, lamps=False)
    return m


def race_control():
    m = Block("race_control", "Race Control")
    W, R, D = M.coat(WHITE, 0.4), M.flat((206, 34, 34), 0.03), DARK
    cab(m, -6.2, 6.2, 0.0, 1.0, -5.2, 5.2, 0.9, M.black, top=False, name="plinth")
    cab(m, -6, 6, 1.0, 12.0, -5, 5, 0.9, W, top=False, name="booth")
    cab(m, -6.1, 6.1, 4.4, 5.2, -5.1, 5.1, 0.92, R, top=False, name="stripe")
    cab(m, -6.1, 6.1, 3.7, 4.1, -5.1, 5.1, 0.92, M.black, top=False, name="stripe")
    # a wide window with a lap screen glowing behind it, a door at the back
    bezel(m, -5.0, 5.0, 6.0, 11.0, -5.5, -4.9, 0.5)

    def pane(F, rgba):
        rgba[..., :3] = (22, 28, 38)
        x, y = -F.x, F.y
        rgba[(np.mod(x - y * 0.8, 6.0) < 0.9), :3] = (40, 50, 64)
        rgba[(x > 0.6) & (x < 3.8) & (y > 7.0) & (y < 9.6), :3] = (30, 80, 120)
        rgba[(x > 0.9) & (x < 3.3 - np.mod(np.floor(y * 1.34), 3) * 0.5) & (np.mod(y, 0.75) < 0.4) & (y > 7.2) & (y < 9.4), :3] = (120, 230, 250)
        for a, h in ((-2.8, 8.0), (-1.0, 7.8)):  # two heads in the window
            rgba[(np.hypot(x - a, y - h - 0.5) < 0.75), :3] = (58, 66, 80)
            rgba[(np.abs(x - a) < 1.2) & (y < h - 0.3), :3] = (58, 66, 80)
    face(m, -4.6, 4.6, 6.4, 10.6, -5.2, pane, name="window")
    for s in (-1, 1):
        m.panel(T, [(s * 6.04, 6.4, -3.6), (s * 6.04, 6.4, 0.6), (s * 6.04, 10.6, 0.6), (s * 6.04, 10.6, -3.6)], M.flat((26, 32, 42), 0.0, edged=False), out=(s, 0, 0), along=(0, 0, 1), name="side_window", grow=0.0)
    m.box(T, -2.4, 1.2, 4.9, 2.4, 10.6, 5.25, M.flat((196, 198, 200), 0.03), name="door")
    P.tube(m, T, (1.7, 5.8, 5.2), (1.7, 5.8, 5.7), 0.35, M.chrome, 8, "door_knob")
    cab(m, -6.7, 6.7, 12.0, 12.9, -5.7, 5.7, 0.9, D, name="roof", bottom=True)
    for i in range(5):  # a megaphone and a rail on the roof
        m.box(T, -6.0 + i * 3.0 - 0.15, 12.9, -5.2, -6.0 + i * 3.0 + 0.15, 14.2, -4.9, M.chrome, name="rail_post")
    m.box(T, -6.2, 14.2, -5.25, 6.2, 14.5, -4.85, M.chrome, name="rail", split=20)
    turn(m, 4.0, 1.0, [(12.9, 0.5), (14.0, 0.3)], 8, M.black, "horn_foot")
    P.tube(m, T, (4.0, 14.4, 1.6), (4.0, 14.4, 0.4), 0.5, M.flat(WHITE, 0.03), 10, "horn")
    P.tube(m, T, (4.0, 14.4, 0.4), (4.0, 14.4, -0.8), 1.1, M.flat(WHITE, 0.03), 12, "horn")
    P.roundel(m, T, (4.0, 14.4, -0.83), 2, -1, 0.85, M.void, "horn_mouth")
    pole(m, 0, 0, 12.9, 22.0, 1.3, STEEL, 10, "mast")
    turn(m, 0, 0, [(12.9, 2.2), (13.4, 2.2), (13.8, 1.4)], 10, STEEL, "mast_foot")

    def check(F, rgba):
        a = F.x + 8 if abs(F.n[0]) < 0.5 else F.z + 1
        k = (np.floor(a) + np.floor(F.y - 22)).astype(int) % 2 == 0
        rgba[..., :3] = np.where(k[..., None], (240, 240, 238), (26, 26, 28))
    m.box(T, -8.0, 22.0, -1.0, 8.0, 25.0, 1.0, check, name="gantry", split=20)
    for s in (-1, 1):
        m.rod(T, (0, 18.4, 0), (s * 5.0, 22.0, 0), 0.4, STEEL, "gantry_stay")
    m.box(T, -7.0, 25.0, -0.9, 7.0, 28.6, 0.9, M.black, name="light_box", split=20)
    # five reds and a green, both ways
    for i in range(6):
        x = 5.8 - i * 2.32
        c = (255, 48, 40) if i < 5 else (60, 230, 100)
        for d in (-1, 1):
            P.roundel(m, T, (x, 26.8, d * 0.94), 2, d, 1.05, M.flat((66, 68, 74), 0.03), "lamp_rim", "rc_rim")
            P.roundel(m, "lights", (x, 26.8, d * 0.98), 2, d, 0.8, bulb(c, (x, 26.8)), "lamp", "rc_lamp%d" % (i == 5))
            m.box(T, x - 1.0, 27.7, min(d * 0.9, d * 1.9), x + 1.0, 28.0, max(d * 0.9, d * 1.9), M.black, name="lamp_visor")
    return m


def bulb(c, at):
    c = np.array(c, float)

    def f(F, rgba):
        r = np.hypot(F.x - at[0], F.y - at[1])
        rgba[..., :3] = np.clip(c * (1.12 - 0.35 * r)[..., None] + 90 * (r < 0.3)[..., None], 0, 255)
    return f


MODELS = {"gas_pump": lambda: pump("gas_pump", "Gas Pump", (198, 40, 40)), "diesel_pump": lambda: pump("diesel_pump", "Diesel Pump", (46, 125, 50))}
for f in (charging_station, car_workbench, repair_bench, tuning_bench, parts_bench, dealership, rental_desk, dmv_office, impound_office, insurance_office, race_control):
    MODELS[f.__name__] = f
