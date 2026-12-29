"""The Sewing Machine: an old treadle one, black and gold, on its cast-iron table, with a roll of upholstery on it."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import Block
from kit import S

T = "trim"


def gilt(F, rgba):
    """Black enamel with gold scrolls on it."""
    M.flat((20, 21, 25), 0.03)(F, rgba)
    i, j = np.floor(F.a * S).astype(int), np.floor(F.b * S).astype(int)
    w, h = int(F.w * S), int(F.h * S)
    line = ((i == 2) | (i == w - 3) | (j == 2) | (j == h - 3)) & (i >= 2) & (i <= w - 3) & (j >= 2) & (j <= h - 3)
    u, v = np.abs(i - (w - 1) / 2), np.abs(j - (h - 1) / 2)
    leaf = (w > 14) & (h >= 8) & ((np.abs(u - 5) + v < 2.2) | (u < 1) & (v < 2.2) | (v < 0.6) & (u < 9))
    rgba[line | leaf, :3] = (214, 172, 78)


def sewing_machine():
    m = Block("sewing_machine", "Sewing Machine")
    iron, brass, steel = M.flat((34, 35, 40), 0.07), M.flat((206, 164, 78), 0.05), M.brushed((196, 199, 206))
    wood = M.wood((126, 78, 42))
    red, thread = M.leather((150, 34, 34)), M.flat((236, 214, 150), 0.08)
    # the table's legs: two iron frames, splayed at the foot, with a cross between them
    for q in (-1, 1):
        x = q * 6.4
        for z in (-1, 1):
            m.rod(T, (x, 0.5, z * 4.8), (x, 9.6, z * 3.0), 0.55, iron, "leg")
            m.box(T, x - 0.6, 0, z * 4.8 - 0.9, x + 0.6, 0.7, z * 4.8 + 0.9, iron, name="foot")
        for y0, y1 in ((1.2, 5.2), (5.2, 9.2)):
            k0, k1 = 4.8 - 1.8 * y0 / 9.6, 4.8 - 1.8 * y1 / 9.6
            m.rod(T, (x, y0, -k0), (x, y1, k1), 0.32, iron, "scroll")
            m.rod(T, (x, y0, k0), (x, y1, -k1), 0.32, iron, "scroll")
        P.tube(m, T, (x - 0.3, 5.2, 0), (x + 0.3, 5.2, 0), 0.9, brass, 10, "boss", "boss")
    m.rod(T, (-6.4, 1.4, 3.6), (6.4, 1.4, 3.6), 0.4, iron, "stretcher")
    m.rod(T, (-6.4, 8.8, 2.6), (6.4, 8.8, 2.6), 0.4, iron, "stretcher")
    # the treadle and the wheel it turns
    m.box(T, -4.4, 1.5, -3.6, 2.4, 1.9, 1.8, M.mesh((40, 41, 46), (90, 92, 100)), rot=(-9, 0, 0), pivot=(0, 1.7, -1), name="treadle")
    P.tube(m, T, (4.7, 4.7, 0.6), (5.3, 4.7, 0.6), 3.1, iron, 16, "flywheel", r0=2.5)
    for i in range(3):
        a = math.radians(30 + 60 * i)
        c, s = 2.7 * math.cos(a), 2.7 * math.sin(a)
        m.rod(T, (5.0, 4.7 - s, 0.6 - c), (5.0, 4.7 + s, 0.6 + c), 0.3, iron, "spoke")
    m.rod(T, (5.0, 7.8, 0.6), (5.0, 11.4, 1.0), 0.16, M.flat((96, 62, 38)), "belt")
    m.rod(T, (2.0, 1.9, 0.6), (4.8, 3.4, 0.6), 0.25, steel, "pitman")
    # the top, and a drawer at each end
    m.box(T, -7.9, 9.6, -5.4, 7.9, 10.6, 5.4, wood, name="top")
    for q in (-1, 1):
        a, b = sorted((q * 4.4, q * 7.5))
        m.box(T, a, 7.6, -5.0, b, 9.6, -0.6, wood, name="drawer")
        m.box(T, (a + b) / 2 - 0.4, 8.4, -5.35, (a + b) / 2 + 0.4, 8.9, -5.0, brass, name="pull")
    # the machine itself: a bed, a post at the right, an arm over it and the head at the left
    m.box(T, -4.4, 10.6, -0.9, 5.0, 11.4, 2.5, {"*": gilt, "up": gilt}, name="bed")
    m.box(T, -4.2, 11.4, -0.6, -1.6, 11.5, 2.1, steel, name="plate")
    m.box(T, 2.2, 11.4, -0.4, 4.6, 15.0, 2.0, gilt, name="post")
    m.box(T, -3.4, 14.4, -0.2, 4.4, 16.4, 1.8, gilt, name="arm")
    m.box(T, -4.4, 13.2, -0.5, -2.2, 16.6, 2.1, gilt, name="head")
    m.box(T, -4.6, 13.5, 0.1, -4.4, 16.2, 1.5, brass, name="face_plate")
    m.rod(T, (-3.3, 13.2, 0.8), (-3.3, 11.6, 0.8), 0.18, steel, "needle", square=False)
    m.box(T, -3.8, 11.5, 0.2, -2.8, 11.75, 1.5, steel, name="presser")
    P.tube(m, T, (4.6, 14.6, 0.8), (5.5, 14.6, 0.8), 1.75, steel, 14, "hand_wheel")
    P.tube(m, T, (5.5, 14.6, 0.8), (5.7, 14.6, 0.8), 0.7, brass, 10, "hand_wheel_cap")
    # thread on its pin, a little lamp, what's being sewn, and a roll of more
    P.tube(m, T, (1.0, 16.4, 0.8), (1.0, 18.0, 0.8), 0.62, thread, 10, "spool")
    P.tube(m, T, (1.0, 18.0, 0.8), (1.0, 18.2, 0.8), 0.75, wood, 10, "spool_end")
    m.box(T, -7.0, 11.42, -4.4, -1.4, 11.62, 3.0, red, name="work")
    m.box(T, -7.0, 10.6, -5.5, -1.4, 11.5, -4.3, red, name="work_edge")
    P.tube(m, T, (-7.2, 11.9, 3.9), (3.6, 11.9, 3.9), 1.3, red, 12, "roll")
    for x, s in ((-7.22, -1), (3.62, 1)):
        P.roundel(m, T, (x, 11.9, 3.9), 0, s, 1.28, coil, "roll_end", share="coil")
    for i, c in enumerate(((44, 96, 170), (232, 184, 48), (64, 140, 86))):
        P.tube(m, T, (5.6 + 0.2 * (i % 2), 10.6, -4.2 + i * 1.7), (5.6 + 0.2 * (i % 2), 11.9, -4.2 + i * 1.7), 0.6, M.flat(c, 0.07), 8, "bobbin")
    return m


def coil(F, rgba):
    r = np.hypot(F.a - F.w / 2, F.b - F.h / 2)
    rgba[..., :3] = np.where((np.floor(r * S) % 2 == 0)[..., None], (122, 26, 28), (74, 16, 18))
    rgba[r < 0.35, :3] = (176, 140, 92)


MODELS = {"sewing_machine": sewing_machine}
