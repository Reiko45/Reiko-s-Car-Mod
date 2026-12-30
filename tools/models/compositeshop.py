"""Where body panels are made of cloth and resin: the layup table, with its rolls of cloth on a rack behind, and the autoclave, a round
oven that can take pressure. Each has a lit one too, for when somebody's at it."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import Block, T, cab, face, pole, turn
from tuning import dial

FRAME = M.coat((58, 66, 78), 0.5)
IRON = M.flat((92, 96, 103), 0.07)
WHITE = M.coat((222, 226, 230), 0.6)
BLUE = M.coat((44, 86, 142), 0.6)
CARD = M.flat((176, 134, 88), 0.06)
RESIN = M.flat((206, 146, 48), 0.05, edged=False)


def woven(warp, weft, size=0.5):
    """Cloth on a roll, or hanging: twill, going round it."""
    warp, weft = np.array(warp, float), np.array(weft, float)

    def f(F, rgba):
        i, j = np.floor(F.a / size), np.floor(F.b / size)
        up = np.mod(i + j, 4) < 2
        n = 0.94 + 0.1 * np.mod(np.sin(i * 12.9 + j * 78.2) * 43758.5, 1.0)
        rgba[..., :3] = np.where(up[..., None], warp, weft) * n[..., None]
        rgba[..., 3] = 255
    return f


CARBON = woven((66, 69, 75), (28, 29, 32))
GLASS = woven((238, 243, 236), (204, 216, 204))
ARAMID = woven((236, 196, 72), (196, 150, 40))


def wound(rgb):
    """The end of a roll: turn upon turn of cloth, round a tube of card."""
    rgb = np.array(rgb, float)

    def f(F, rgba):
        r = np.hypot(F.a - F.w / 2, F.b - F.h / 2)
        rgba[..., :3] = rgb * (0.8 + 0.2 * (np.mod(r * 2.6, 1.0) > 0.45))[..., None]
        rgba[r < 0.75, :3] = (176, 134, 88)
        rgba[r < 0.5, :3] = (20, 20, 22)
        rgba[..., 3] = 255
    return f


def table(id, title, lit):
    """A steel table with a mat on it that panels are laid up on, drawers and a shelf of cans under it, and three rolls of cloth behind."""
    m = Block(id, title)
    for x in (-6.9, 6.9):
        for z in (-6.7, 6.6):
            m.box(T, x - 0.7, 0.0, z - 0.7, x + 0.7, 11.6, z + 0.7, FRAME, name="leg")
            P.tube(m, T, (x, 0.0, z), (x, 0.5, z), 1.0, M.black, 10, "foot", "foot")
    m.box(T, -7.0, 2.4, -6.2, 7.0, 3.2, 6.4, IRON, name="shelf")
    cab(m, -7.4, 7.4, 8.8, 11.6, -7.0, 7.0, 0.4, FRAME, top=False, name="apron")
    # the drawers
    for x0, x1 in ((-6.9, -0.3), (0.3, 6.9)):
        m.box(T, x0, 9.1, -7.3, x1, 11.3, -6.9, WHITE, name="drawer")
        m.box(T, (x0 + x1) / 2 - 1.4, 10.3, -7.8, (x0 + x1) / 2 + 1.4, 10.7, -7.4, M.chrome, name="drawer_handle")
    # the top, a pale green mat with a grid on it
    m.box(T, -8.0, 11.6, -7.8, 8.0, 12.7, 7.8, M.brushed((176, 181, 188)), name="top", split=16)

    def mat(F, rgba):
        rgba[..., :3] = np.array((74, 122, 104), float) * (0.97 + 0.03 * np.sin(F.x * 7 + F.z * 5))[..., None]
        fine = (np.mod(F.x + 0.06, 1.0) < 0.13) | (np.mod(F.z + 0.06, 1.0) < 0.13)
        rgba[fine, :3] = (92, 142, 122)
        thick = (np.mod(F.x + 0.12, 4.0) < 0.26) | (np.mod(F.z + 0.12, 4.0) < 0.26)
        rgba[thick, :3] = (156, 196, 176)
        rgba[..., 3] = 255
    m.box(T, -7.3, 12.7, -7.1, 7.3, 13.0, 5.6, {"*": M.flat((58, 98, 84), 0.04), "up": mat}, name="mat", split=15)
    # cans of resin, a bucket and a roll of tape on the shelf
    for x, z, c, h in ((-5.0, -3.6, (196, 60, 44), 3.0), (-1.7, -3.9, (44, 92, 160), 3.0), (-3.4, -0.4, (236, 238, 240), 3.6)):
        turn(m, x, z, [(3.2, 1.4), (3.2 + h, 1.4), (3.4 + h, 1.1)], 14, M.coat(c, 0.5), "can")
        turn(m, x, z, [(4.0, 1.44), (4.0 + h * 0.45, 1.44)], 14, M.flat((238, 236, 226), 0.05), "label")
        turn(m, x, z, [(3.4 + h, 0.5), (3.8 + h, 0.5)], 10, M.black, "cap")
    turn(m, 3.6, -2.6, [(3.2, 1.8), (6.4, 2.3)], 16, WHITE, "bucket")
    P.roundel(m, T, (3.6, 6.1, -2.6), 1, 1, 2.2, RESIN, "resin")
    m.rod(T, (3.4, 5.6, -2.4), (4.9, 8.6, -1.4), 0.16, M.wood((160, 112, 66)), "brush_handle")
    m.ring(T, (4.4, 3.8, 2.6), 0.9, 1.6, 0.6, 14, M.flat((216, 184, 64), 0.05), 1, "tape", "tape")
    # the rack behind, with its rolls
    for x in (-7.3, 7.3):
        m.box(T, x - 0.4, 12.7, 6.4, x + 0.4, 25.0, 7.4, FRAME, name="post")
        for y in (15.8, 19.4, 23.0):
            m.box(T, x - 0.45, y - 0.5, 5.4, x + 0.45, y + 0.2, 6.5, IRON, name="hook", share="hook")
    for y, r, stuff, end in ((15.8, 1.35, CARBON, (52, 54, 60)), (19.4, 1.55, GLASS, (222, 230, 220)), (23.0, 1.2, ARAMID, (222, 178, 62))):
        P.tube(m, T, (-7.6, y, 5.9), (7.6, y, 5.9), 0.62, CARD, 10, "core", "core")
        P.tube(m, T, (-6.4, y, 5.9), (6.4, y, 5.9), r, stuff, 18, "roll")
        for s in (-1, 1):
            P.roundel(m, T, (s * 6.42, y, 5.9), 0, s, r, wound(end), "roll_end")
        # (a bit of it's come off the roll)
        m.panel(T, [(-6.2, y - 2.3, 5.9 - r - 0.03), (6.2, y - 2.3, 5.9 - r - 0.03), (6.2, y + 0.1, 5.9 - r - 0.03), (-6.2, y + 0.1, 5.9 - r - 0.03)], stuff, out=(0, 0, -1), name="hanging", grow=0.0, back=stuff)
    # a lamp along the top of it
    cab(m, -7.7, 7.7, 25.0, 26.0, 3.6, 7.6, 0.3, FRAME, name="lamp", bottom=True)
    m.box("lights" if lit else T, -6.6, 24.75, 4.2, 6.6, 25.02, 5.4, M.glow_white if lit else M.flat((206, 208, 200), 0.02, edged=False), name="tube")
    # a roller hanging at the side
    m.rod(T, (-7.9, 21.6, 7.0), (-7.9, 18.6, 7.0), 0.2, M.flat((190, 50, 40), 0.04), "roller_handle")
    m.rod(T, (-7.9, 18.6, 7.0), (-7.9, 17.6, 5.2), 0.12, M.steel, "roller_wire")
    return m


def layup_table():
    return table("layup_table", "Layup Table", False)


def layup_table_lit():
    return table("layup_table_lit", "Layup Table, Lit", True)


CY = 8.6  # how high the middle of the autoclave is


def oven(id, title, lit):
    """A pressure vessel lying down, its door toward whoever's using it: with clamps round it, a window, dials and a safety valve."""
    m = Block(id, title)
    # the cradle it lies in
    for z in (-4.6, 4.6):
        m.box(T, -6.6, 0.0, z - 0.9, 6.6, 1.2, z + 0.9, IRON, name="cradle_foot")
        for s in (-1, 1):
            m.box(T, s * 5.2 - 1.0, 1.0, z - 0.7, s * 5.2 + 1.0, 5.4, z + 0.7, FRAME, name="cradle", rot=(0, 0, s * 22), pivot=(s * 5.2, 1.0, z))
        m.box(T, -4.2, 1.0, z - 0.6, 4.2, 2.6, z + 0.6, FRAME, name="cradle_middle")
    # the vessel, with bands round it, and its back
    P.tube(m, T, (0, CY, -5.6), (0, CY, 5.8), 6.6, WHITE, 28, "vessel")
    for z in (-2.8, 0.6, 4.0):
        P.tube(m, T, (0, CY, z - 0.35), (0, CY, z + 0.35), 6.78, IRON, 28, "band", "band")
    for z0, z1, r in ((5.8, 6.7, 6.1), (6.7, 7.4, 5.0), (7.4, 7.8, 3.4)):
        P.tube(m, T, (0, CY, z0), (0, CY, z1), r, WHITE, 28, "back")
    # the door: a flange, a ring of clamps, and a dome with a window in it
    P.tube(m, T, (0, CY, -6.5), (0, CY, -5.6), 7.35, IRON, 28, "flange")
    for z0, z1, r in ((-7.2, -6.5, 6.3), (-7.7, -7.2, 5.2), (-7.95, -7.7, 3.9)):
        P.tube(m, T, (0, CY, z0), (0, CY, z1), r, BLUE, 28, "door")
    for i in range(10):
        a = math.radians(i * 36 + 18)
        c = (math.cos(a) * 6.75, CY + math.sin(a) * 6.75, -6.8)
        m.box(T, c[0] - 0.95, c[1] - 0.55, -7.35, c[0] + 0.95, c[1] + 0.55, -6.2, M.steel, name="clamp", share="clamp", rot=(0, 0, math.degrees(a)), pivot=c)
        P.tube(m, T, (c[0], c[1], -7.7), (c[0], c[1], -7.3), 0.34, M.gold, 6, "clamp_nut", "clamp_nut")
    P.tube(m, T, (0, CY, -8.15), (0, CY, -7.9), 2.9, M.chrome, 24, "window_rim")

    def inside(F, rgba):
        r = np.hypot(F.x, F.y - CY)
        if lit:
            rgba[..., :3] = np.array((255, 150, 50), float) * np.clip(1.15 - r / 4.5, 0.3, 1.0)[..., None] + np.array((0, 26, 20)) * np.clip(1 - r, 0, 1)[..., None]
            shelf = np.abs(F.y - CY + 0.9) < 0.16
            rgba[shelf | ((np.hypot(F.x / 1.6, (F.y - CY + 0.6) / 0.7) < 1) & (F.y > CY - 0.8)), :3] = (92, 34, 14)
        else:
            rgba[..., :3] = np.array((38, 46, 54), float) * (1.0 - r[..., None] / 8.0)
            rgba[np.abs(F.x + (F.y - CY) + 0.9) < 0.3, :3] = (112, 130, 142)
        rgba[..., 3] = 255
    P.roundel(m, "lights" if lit else T, (0, CY, -8.18), 2, -1, 2.35, inside, "window")
    # its hinge, and the wheel that shuts it
    m.box(T, 6.6, CY - 2.2, -7.0, 7.9, CY + 2.2, -5.0, IRON, name="hinge")
    P.tube(m, T, (7.4, CY - 2.7, -6.6), (7.4, CY + 2.7, -6.6), 0.5, M.steel, 10, "hinge_pin")
    # on top: the dials, a safety valve, and a pipe to a gas bottle at the side
    P.tube(m, T, (-2.6, 14.6, -3.6), (-2.6, 16.6, -3.6), 0.4, M.steel, 8, "stalk", "stalk")
    P.tube(m, T, (2.6, 14.6, -3.6), (2.6, 16.6, -3.6), 0.4, M.steel, 8, "stalk", "stalk")
    for x, a in ((-2.6, 60 if lit else -120), (2.6, 20 if lit else -120)):
        P.tube(m, T, (x, 18.0, -4.6), (x, 18.0, -3.2), 1.75, M.chrome, 18, "dial_rim", "dial_rim")
        P.roundel(m, T, (x, 18.0, -4.64), 2, -1, 1.5, dial((x, 18.0), a), "dial")
    turn(m, 0.0, 0.6, [(15.0, 0.9), (16.4, 0.9), (16.8, 0.55), (18.2, 0.55), (18.4, 0.9), (18.9, 0.3)], 10, M.gold, "valve")
    m.rod(T, (0.0, 18.0, 0.6), (2.2, 18.6, 0.6), 0.16, M.flat((206, 40, 34), 0.04), "valve_lever")
    turn(m, -7.0, 6.2, [(0.0, 1.0), (10.6, 1.0), (11.5, 0.6), (12.0, 0.4), (13.0, 0.4)], 12, M.coat((52, 130, 84), 0.6), "bottle")
    m.rod(T, (-7.0, 12.7, 6.2), (-4.4, 16.2, 3.4), 0.24, M.black, "hose")
    m.rod(T, (-4.4, 16.2, 3.4), (-2.4, 14.8, 2.8), 0.24, M.black, "hose2")
    # a box of buttons on the side
    m.box(T, -8.0, CY - 1.2, -4.4, -6.2, CY + 3.0, -0.6, FRAME, name="controls")
    for z, y, c in ((-3.5, CY + 2.0, (90, 236, 120) if lit else (40, 78, 48)), (-1.5, CY + 2.0, (206, 40, 34)), (-3.5, CY, (244, 196, 40)), (-1.5, CY, (70, 124, 206))):
        P.tube(m, "lights" if lit and c[1] == 236 else T, (-8.0, y, z), (-7.85, y, z), 0.55, M.flat(c, 0.03), 12, "button")
    return m


def autoclave():
    return oven("autoclave", "Autoclave", False)


def autoclave_lit():
    return oven("autoclave_lit", "Autoclave, Running", True)


MODELS = {f.__name__: f for f in (layup_table, layup_table_lit, autoclave, autoclave_lit)}
