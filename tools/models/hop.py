"""The hop stick: a ruler four blocks tall that stands beside a car on hydraulics, in as many blocks: python3 tools/models/build.py hop_stick hop_stick_1 hop_stick_2 hop_stick_3"""
import numpy as np

import mats as M
import parts as P
from blockkit import DARK, GALV, STEEL, Block, T, cab, pole, turn

INCH = 16 / 39.37
WIDE = 3.0  # half the ruler's width
FRONT = -1.2
INK, CREAM, YELLOW, RED = (22, 22, 24), (243, 238, 224), (246, 190, 44), (196, 38, 32)
BLACK = M.flat((30, 31, 34), 0.05)


def ruler(m, part, y0, y1, k=1.0):
    """The bit of ruler in block `part`, from y0 to y1 in it, bands of ten inches each with its number."""
    s = M.Sheet("xy", -WIDE, y0, WIDE, y1)
    s.read, s.about = True, 0.0
    base = part * 16
    inch = INCH * k

    def bands(F, rgba):
        n = np.floor((F.y + base) / (10 * inch)).astype(int)
        c = np.where((n % 2 == 0)[..., None], CREAM, YELLOW)
        rgba[..., :3] = c * (1 - 0.02 * np.mod(np.floor(F.a * 4) + np.floor(F.b * 4), 2))[..., None]
    for n in range(0, 130, 2):
        y = n * inch - base
        if y0 <= y <= y1:
            long_ = 1.5 if n % 10 == 0 else 0.75
            s.rect(-WIDE, y - 0.125, -WIDE + long_, y + 0.125, INK)
    for cm in range(0, 320, 5):
        y = cm * 0.16 * k - base
        if y0 <= y <= y1:
            s.rect(WIDE - (1.0 if cm % 50 == 0 else 0.5), y - 0.125, WIDE, y + 0.125, INK)
    for n in range(0, 130, 10):
        y = (n + 5) * inch - base
        if n and y0 - 1 < y - 5 * inch + 1.6 < y1 + 1:
            s.text(0.1, y - 5 * inch + 1.6, str(n), RED if n % 50 == 0 else INK, 0.25, bold=n % 50 == 0)
    m.box(T, -WIDE, y0, FRONT, WIDE, y1, -0.7, {"*": M.flat((206, 186, 140), 0.05), "north": M.on(bands, s)}, name="ruler", split=16)
    m.box(T, -0.8, y0, -0.7, 0.8, y1, 0.9, GALV, name="post", split=16)


def foot(m):
    turn(m, 0, 0, [(0, 4.6), (0.4, 4.8), (0.9, 4.6), (1.2, 3.4), (1.3, 0.8)], 16, DARK, "foot")
    for x, z in ((3.3, 2.2), (-3.3, 2.2), (0, 3.9)):
        P.tube(m, T, (x, 0.8, z), (x, 1.35, z), 0.42, STEEL, 6, "bolt", "bolt")


def board(m, y0, says=None):
    """A box with a black glass front in a chrome frame: what the game writes on it goes from y0 + 0.9 up."""
    top = y0 + 12.6
    cab(m, -6.7, 6.7, y0, top, -1.6, 1.4, 0.7, M.flat((176, 26, 34), 0.04), name="case", bottom=True)

    def glass(F, rgba):
        rgba[..., :3] = 20 + 5 * np.mod(np.floor(F.a * 2) + np.floor(F.b * 2), 2)[..., None]
        rgba[np.abs(F.y - (y0 + 6.95)) < 0.13, :3] = (120, 96, 40)
    s = M.Sheet("xy", -6, y0, 6, top)
    s.read, s.about = True, 0.0
    if says:
        s.text(0.0, y0 + 9.7, says, (255, 154, 46), 0.5, bold=True)
        for i, (wide, c) in enumerate(((4.2, (255, 217, 92)), (3.4, (232, 228, 216)), (3.0, (232, 228, 216)))):
            s.rect(-5.0, y0 + 5.0 - i * 1.6, -5.0 + wide, y0 + 5.7 - i * 1.6, c)
            s.rect(2.6, y0 + 5.0 - i * 1.6, 5.0, y0 + 5.7 - i * 1.6, c)
    m.box(T, -6.0, y0 + 0.7, -1.9, 6.0, top - 0.7, -1.55, {"*": M.chrome, "north": M.on(glass, s)}, name="glass")
    for a in (-1, 1):
        m.box(T, a * 6.0 - 0.2, y0 + 0.5, -2.05, a * 6.0 + 0.2, top - 0.5, -1.6, M.chrome, name="frame")
    for y in (y0 + 0.7, top - 0.7):
        m.box(T, -6.2, y - 0.2, -2.05, 6.2, y + 0.2, -1.6, M.chrome, name="frame")
    # a crown of bulbs, as on a drive-in's sign
    for i in range(7):
        x = -5.4 + i * 1.8
        P.tube(m, T, (x, top - 0.1, 0.0), (x, top + 0.35, 0.0), 0.5, M.gold, 8, "socket", "socket")
        turn(m, x, 0.0, [(top + 0.3, 0.42), (top + 0.75, 0.55), (top + 1.15, 0.4), (top + 1.3, 0.05)], 8, M.flat((255, 226, 150), 0.02), "bulb", bone="lights")


def stick(part):
    m = Block("hop_stick" + ("_%d" % part if part else ""), "Hop Stick")
    if part == 0:
        foot(m)
        ruler(m, 0, 1.0, 16.0)
    elif part < 3:
        ruler(m, part, 0.0, 16.0)
    else:
        m.box(T, -0.8, 0.0, -0.7, 0.8, 1.2, 0.9, GALV, name="post")
        board(m, 1.0)
        m.particle = "reikocars:block/hop_stick"
    return m


def held():
    """Only for a hand and a slot: the same, with most of its ruler left out."""
    m = Block("hop_stick", "Hop Stick", item=True)
    foot(m)
    ruler(m, 0, 1.0, 11.5, k=0.62)
    board(m, 11.0, "HOP")
    return m


MODELS = {"hop_stick": lambda: stick(0), "hop_stick_1": lambda: stick(1), "hop_stick_2": lambda: stick(2), "hop_stick_3": lambda: stick(3), "hop_stick_item": held}
