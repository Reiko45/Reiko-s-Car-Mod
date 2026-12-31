"""The Body Kit Bench, where people cut out and rivet together grilles, bumpers and spoilers of their own: a chrome grille held up in a stand, half its bars in, a
bumper and a wing hung up behind it, a rivet gun and a cutting torch at the front; and a lit one, for while somebody's at it."""
import math

import mats as M
import parts as P
from blockkit import Block, T
from glassbench import DARK_OAK, IRON, OAK, RUBBER, STEEL, TOP, pegs, round_lamp, table

UP = TOP + 1.0
TEAL = M.coat((38, 98, 108), 0.7)
RED = M.coat((186, 34, 30), 1.0)
BLACK = M.flat((30, 31, 35), 0.08)


def kit(id, title, on):
    m = Block(id, title)
    table(m, TEAL, OAK, RUBBER)
    lights = "lights" if on else T
    # the board along the back, with a bumper on it and a wing over that
    m.box(T, -7.8, TOP, 6.6, 7.8, 27.8, 7.4, {"*": DARK_OAK, "north": pegs((84, 92, 100))}, name="pegboard")
    m.box(T, -8.0, 27.8, 6.2, 8.0, 28.6, 7.8, DARK_OAK, name="rail")
    m.box(T, -6.6, 25.4, 4.2, 6.6, 26.0, 6.2, RED, rot=(-14, 0, 0), pivot=(0, 25.7, 6.0), name="wing")
    for q in (-1, 1):
        m.box(T, q * 6.6 - 0.25, 24.2, 3.8, q * 6.6 + 0.25, 27.2, 6.5, BLACK, name="wing_end")
        m.box(T, q * 3.0 - 0.25, 24.4, 5.4, q * 3.0 + 0.25, 25.6, 6.6, IRON, name="wing_hook")
    P.tube(m, T, (-7.0, 21.9, 5.6), (7.0, 21.9, 5.6), 1.15, M.chrome, 14, "bumper")
    for q in (-1, 1):
        P.tube(m, T, (q * 3.4, 21.9, 5.0), (q * 3.4, 21.9, 3.2), 0.95, M.chrome, 12, "bullet", r0=0.05)
        m.box(T, q * 5.6 - 0.2, 20.6, 5.8, q * 5.6 + 0.2, 23.2, 6.7, IRON, name="bumper_hook")
    # what's being made: a grille stood up in a stand, its frame done and its bars only half in
    for x in (-5.0, 5.0):
        m.box(T, x - 0.5, TOP + 0.14, 0.6, x + 0.5, UP + 0.2, 3.4, IRON, name="foot")
    y0, y1, z0, z1 = UP, UP + 5.4, 1.4, 2.4
    m.box(T, -6.6, y0 + 0.4, z0 + 0.6, 6.6, y1 - 0.4, z0 + 0.8, M.flat((14, 15, 18)), name="behind")
    for y in (y0, y1 - 0.7):
        m.box(T, -6.4, y, z0, 6.4, y + 0.7, z1, M.chrome, name="frame")
    for q in (-1, 1):
        m.box(T, q * 6.5 - 0.45, y0 + 0.3, z0, q * 6.5 + 0.45, y1 - 0.3, z1, M.chrome, name="frame_side")
    for i in range(6):
        y = y0 + 1.15 + i * 0.6
        end = 6.1 if i < 3 else 0.4 if i == 3 else -5.4
        if end > -5:
            m.box(T, -6.1, y, z0 + 0.2, end, y + 0.26, z0 + 0.7, M.chrome, name="bar")
    m.box(T, 0.6, UP + 3.0, 0.7, 6.4, UP + 3.26, 1.3, M.brushed(), rot=(0, 0, -9), pivot=(0.6, UP + 3.0, 1.0), name="loose_bar")
    P.roundel(m, T, (-6.5, y1 - 0.65, z0 - 0.06), 2, -1, 0.2, STEEL, "rivet")
    P.roundel(m, T, (-6.5, y0 + 0.65, z0 - 0.06), 2, -1, 0.2, STEEL, "rivet")
    # the rivet gun, lying on its side by a tin of rivets
    P.tube(m, T, (-6.6, TOP + 1.0, -4.0), (-2.8, TOP + 1.0, -4.0), 0.8, M.flat((214, 140, 30), 0.05), 12, "gun")
    P.tube(m, T, (-2.8, TOP + 1.0, -4.0), (-1.8, TOP + 1.0, -4.0), 0.42, STEEL, 10, "gun_nose", r0=0.26)
    P.tube(m, T, (-1.8, TOP + 1.0, -4.0), (-1.1, TOP + 1.0, -4.0), 0.16, M.chrome, 8, "gun_tip")
    m.box(T, -5.9, TOP + 0.45, -7.2, -4.5, TOP + 1.5, -4.4, BLACK, rot=(0, -9, 0), pivot=(-5.2, TOP + 1, -4.4), name="gun_grip")
    P.tube(m, T, (0.8, TOP + 0.14, -6.0), (0.8, TOP + 1.2, -6.0), 1.05, M.brushed((186, 188, 194)), 14, "tin")
    for i in range(7):
        a = i * 2.4
        r = 0.0 if i == 0 else 0.62
        P.tube(m, T, (0.8 + r * math.cos(a), TOP + 1.1, -6.0 + r * math.sin(a)), (0.8 + r * math.cos(a), TOP + 1.42, -6.0 + r * math.sin(a)), 0.2, M.chrome, 7, "rivets")
    # the torch, on a bit of sheet it's halfway through: the cut's still hot
    m.box(T, 2.4, TOP + 0.14, -7.2, 7.0, TOP + 0.36, -2.2, M.brushed((150, 154, 162)), name="sheet")
    m.box(T, 3.0, TOP + 0.37, -5.0, 5.0, TOP + 0.39, -4.8, M.flat((18, 18, 20)), name="cut", only=["up"])
    m.box(lights, 4.6, TOP + 0.38, -5.02, 5.2, TOP + 0.41, -4.78, M.flat((255, 170, 70) if on else (60, 56, 54), 0.0, edged=False), name="hot", only=["up"])
    P.tube(m, T, (5.1, TOP + 0.75, -4.9), (5.5, TOP + 1.7, -5.2), 0.22, M.flat((190, 150, 80), 0.05), 8, "torch_tip")
    P.tube(m, T, (5.5, TOP + 1.7, -5.2), (7.2, TOP + 2.3, -7.4), 0.42, BLACK, 10, "torch")
    if on:
        P.tube(m, lights, (5.1, TOP + 0.75, -4.9), (4.95, TOP + 0.36, -4.85), 0.17, M.flat((170, 220, 255), 0.0, edged=False), 7, "flame", r0=0.03)
    # a work light on an arm, over it all
    P.tube(m, T, (-7.4, TOP, 5.4), (-7.4, 20.6, 5.4), 0.3, IRON, 8, "arm")
    P.tube(m, T, (-7.4, 20.6, 5.4), (-7.4, 21.7, 1.9), 0.26, IRON, 8, "arm")
    round_lamp(m, -7.4, 21.4, 0.8, 0.85, on, name="work_light")
    return m


def body_kit_bench():
    return kit("body_kit_bench", "Body Kit Bench", False)


def body_kit_bench_lit():
    return kit("body_kit_bench_lit", "Body Kit Bench, Lit", True)


MODELS = {f.__name__: f for f in (body_kit_bench, body_kit_bench_lit)}
