"""The Engine Foundry, where people cast engine blocks of their own: a cupola with a chimney, a ladle on a chain that runs along a beam from there to a box of sand
with the shape of an engine in it, and a boring bar over a block that's just come out of one; and a lit one, for while somebody's at it."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import Block, T, cab, turn
from wheelshop import BRICK, IRON, SAND, WORN, embers

GREEN = M.coat((52, 104, 78), 0.6)
YELLOW = M.coat((226, 168, 38), 0.6)
CAST = M.flat((128, 131, 137), 0.10)
CLAY = M.flat((78, 72, 70), 0.10)
STEEL = M.brushed((176, 181, 189))
CONCRETE = M.flat((116, 116, 113), 0.09)
TOP = 1.0


def sandbox(lit):
    """The sand from above: two rows of cylinders, the web between them, and the runner that the metal goes in by."""
    def f(F, rgba):
        SAND(F, rgba)
        x, z = F.x + 2.2, F.z + 4.9
        deep = np.zeros(F.x.shape, bool)
        for row in (-1.05, 1.05):
            for i in range(4):
                r = np.hypot(x - (i - 1.5) * 1.75, z - row)
                deep |= np.abs(r - 0.66) < 0.2
        deep |= (np.abs(x) < 3.75) & (np.abs(z) < 2.05) & ~((np.abs(x) < 3.4) & (np.abs(z) < 1.75))
        deep |= (np.abs(z) < 0.16) & (np.abs(x) < 3.5)
        deep |= np.hypot(x - 4.4, z) < 0.55
        rgba[deep, :3] = (255, 158, 48) if lit else (84, 62, 38)
    return f


def foundry(id, title, lit):
    m = Block(id, title)
    glow = "lights" if lit else T
    cab(m, -7.8, 7.8, 0.0, TOP, -7.8, 7.8, 0.5, CONCRETE, name="slab")
    # the cupola: iron plates round brick, on legs, banded, with a hole to look in by and a spout to tap it from
    cx, cz = -3.6, 3.9
    for a in (45, 135, 225, 315):
        t = math.radians(a)
        m.box(T, cx + math.cos(t) * 2.7 - 0.45, TOP, cz + math.sin(t) * 2.7 - 0.45, cx + math.cos(t) * 2.7 + 0.45, 3.4, cz + math.sin(t) * 2.7 + 0.45, WORN, name="leg", share="leg")
    P.tube(m, T, (cx, 3.2, cz), (cx, 4.0, cz), 3.9, WORN, 18, "cupola_floor")
    P.tube(m, T, (cx, 4.0, cz), (cx, 9.6, cz), 3.55, BRICK, 18, "cupola_low")
    P.tube(m, T, (cx, 9.6, cz), (cx, 15.4, cz), 3.7, IRON, 18, "cupola")
    for y in (4.6, 9.4, 15.0):
        m.ring(T, (cx, y, cz), 3.3, 3.95, 0.35, 18, WORN, 1, "band", "band")
    for k in range(10):  # (rivets round it)
        t = 2 * math.pi * (k + 0.5) / 10
        m.box(T, cx + math.cos(t) * 3.7 - 0.16, 12.2, cz + math.sin(t) * 3.7 - 0.16, cx + math.cos(t) * 3.7 + 0.16, 12.5, cz + math.sin(t) * 3.7 + 0.16, WORN, name="rivet", share="rivet")
    turn(m, cx, cz, [(15.4, 3.7), (18.0, 1.7), (25.4, 1.55)], 18, IRON, "stack")
    m.ring(T, (cx, 21.4, cz), 1.5, 1.85, 0.3, 14, WORN, 1, "stack_band", "stack_band", only=["up", "west", "east"])
    m.ring(glow if lit else T, (cx, 25.4, cz), 1.1, 1.75, 0.35, 14, M.flat((214, 92, 34)) if lit else WORN, 1, "stack_lip", "stack_lip")
    m.box(T, cx - 1.6, 6.0, cz - 4.1, cx + 1.6, 8.9, cz - 3.2, IRON, name="mouth_frame")
    m.box(glow, cx - 1.1, 6.4, cz - 4.22, cx + 1.1, 8.5, cz - 4.05, embers(lit), name="mouth", only=["north"])
    for x in (-0.55, 0.15):
        m.box(T, cx + x, 6.4, cz - 4.36, cx + x + 0.28, 8.5, cz - 4.2, WORN, name="grate")
    # a blower with its pipe going round to the back
    P.tube(m, T, (-7.0, 3.4, -0.2), (-5.7, 3.4, -0.2), 1.5, YELLOW, 14, "blower")
    P.roundel(m, T, (-7.03, 3.4, -0.2), 0, -1, 1.2, M.slats((70, 74, 82), (12, 13, 15), size=0.5), "blower_grille")
    P.tube(m, T, (-6.3, 3.4, 0.9), (-6.3, 3.4, 3.0), 0.5, IRON, 8, "blower_pipe")
    m.box(T, -7.0, TOP, -0.8, -5.7, 2.0, 0.4, WORN, name="blower_foot")
    # the beam from the cupola to over the mold, with a trolley on it, and the ladle on its chains
    m.box(T, -7.6, TOP, -1.75, -6.9, 22.0, -1.05, YELLOW, name="post_l")
    m.box(T, 6.9, TOP, -1.75, 7.6, 22.0, -1.05, YELLOW, name="post_r")
    for y0, y1, half in ((22.0, 22.35, 0.75), (22.35, 23.6, 0.25), (23.6, 23.95, 0.75)):
        m.box(T, -7.9, y0, -1.4 - half, 7.9, y1, -1.4 + half, YELLOW, name="beam%d" % y0, split=16)
    for s in (-1, 1):
        m.rod(T, (s * 7.2, 19.4, -1.4), (s * 4.9, 22.0, -1.4), 0.3, YELLOW, "brace")
    lx, lz = (1.0, -4.0) if lit else (-0.4, -2.6)
    m.box(T, lx - 1.1, 20.7, -2.5, lx + 1.1, 22.1, -0.3, WORN, name="trolley")
    m.box(T, lx - 0.4, 20.4, lz - 0.4, lx + 0.4, 21.2, -1.4, IRON, name="trolley_arm")
    m.rod(T, (lx, 20.6, lz), (lx, 17.4, lz), 0.18, STEEL, "chain")
    ly = 11.6
    lean = 34 if lit else 0
    with m.placed((0, 0, lean), (lx, ly + 2.6, lz)):
        turn(m, lx, lz, [(ly - 0.3, 1.7), (ly, 2.0), (ly + 4.0, 2.45), (ly + 4.0, 2.0)], 16, CLAY, "ladle")
        m.ring(T, (lx, ly + 2.6, lz), 2.2, 2.6, 0.35, 16, WORN, 1, "ladle_band", "ladle_band")
        P.roundel(m, glow, (lx, ly + 3.5, lz), 1, 1, 2.05, embers(lit), "ladle_melt")
        P.roundel(m, T, (lx, ly - 0.32, lz), 1, -1, 1.7, CLAY, "ladle_foot")
        m.box(T, lx - 2.9, ly + 3.2, lz - 0.6, lx - 1.9, ly + 4.1, lz + 0.6, CLAY, name="ladle_lip")
        m.rod(T, (lx + 2.4, ly + 2.8, lz), (lx + 5.2, ly + 4.4, lz), 0.2, STEEL, "ladle_handle")
    for s in (-1, 1):  # (what it hangs and tips on)
        m.rod(T, (lx, ly + 2.6, lz + s * 2.5), (lx, ly + 5.4, lz + s * 2.3), 0.2, IRON, "bail")
    m.rod(T, (lx, ly + 5.4, lz - 2.3), (lx, ly + 5.4, lz + 2.3), 0.24, IRON, "bail_top")
    if lit:  # what's running out of it
        m.rod("lights", (lx - 3.0, ly + 1.9, lz), (lx - 3.3, 6.2, lz - 0.6), 0.24, M.flat((255, 196, 84)), "stream")
    # the box of sand, in two halves with pins through their ears
    for y0, y1, name in ((TOP, 3.4, "drag"), (3.5, 5.9, "cope")):
        cab(m, -7.4, 3.0, y0, y1, -7.7, -2.1, 0.4, IRON, top=False, name=name, bottom=False)
        cab(m, -7.6, 3.2, y1 - 0.5, y1, -7.8, -1.9, 0.4, WORN, top=False, name=name + "_edge")
    m.panel(T, [(-7.2, 5.6, -7.5), (2.8, 5.6, -7.5), (2.8, 5.6, -2.3), (-7.2, 5.6, -2.3)], sandbox(lit), out=(0, 1, 0), name="sand", grow=0.0)
    for x in (-7.75, 2.95):
        m.box(T, x, 2.9, -5.6, x + 0.6, 4.0, -4.2, STEEL, name="ear")
    # the boring machine: a green column with a head on it, the bar, and a block on its table with half its cylinders done
    m.box(T, 3.4, TOP, 1.0, 7.6, 3.6, 7.6, GREEN, name="bed")
    m.box(T, 4.2, 3.6, 4.7, 6.8, 18.4, 7.5, GREEN, name="column", split=16)
    m.box(T, 4.0, 18.4, 4.5, 7.0, 19.1, 7.7, WORN, name="column_cap")
    down = 10.4 if lit else 13.0
    m.box(T, 3.9, down, 1.4, 7.1, down + 3.6, 5.0, GREEN, name="head")
    P.roundel(m, T, (5.5, down + 1.9, 1.34), 2, -1, 0.95, M.flat((240, 240, 236)), "dial")
    m.box(T, 5.42, down + 1.8, 1.2, 5.58, down + 2.6, 1.32, M.flat((190, 40, 34)), name="dial_hand")
    P.tube(m, T, (5.5, down + 3.6, 3.0), (5.5, down + 5.0, 3.0), 0.9, YELLOW, 14, "motor")
    P.tube(m, T, (5.5, down - 4.0, 3.0), (5.5, down, 3.0), 0.5, STEEL, 12, "bar")
    P.tube(m, T, (5.5, down - 4.4, 3.0), (5.5, down - 3.6, 3.0), 0.66, WORN, 12, "cutter")
    m.rod(T, (3.8, down + 1.0, 2.6), (2.6, down + 0.2, 1.7), 0.16, STEEL, "feed_lever")
    P.tube(m, T, (2.6, down + 0.2, 1.5), (2.6, down + 0.2, 1.9), 0.3, M.flat((190, 40, 34)), 8, "feed_knob")
    m.box(T, 3.2, 3.6, 1.2, 7.8, 4.2, 6.2, STEEL, name="table")

    def deck(F, rgba):
        CAST(F, rgba)
        for i in range(3):
            r = np.hypot(F.x - 5.5, F.z - (1.95 + i * 1.32))
            rgba[r < 0.56, :3] = (34, 36, 40)
            rgba[(r >= 0.44) & (r < 0.56), :3] = (226, 230, 236) if i < 2 else (96, 98, 104)
    m.box(T, 4.4, 4.2, 1.3, 6.6, 8.2, 5.9, {"*": CAST, "up": deck}, name="work")
    for z in (2.0, 3.5, 5.0):
        m.box(T, 4.1, 4.9, z - 0.45, 4.4, 7.4, z + 0.45, CAST, name="rib", share="rib")
        P.tube(m, T, (4.28, 6.2, z + 0.75), (4.42, 6.2, z + 0.75), 0.24, STEEL, 8, "core_plug", "core_plug")
    m.box(T, 4.0, 4.2, 1.1, 7.0, 4.8, 6.1, CAST, name="work_foot")
    # iron waiting to go in, and a shovel in what's left of the sand
    for i, (x, y, z) in enumerate(((5.0, TOP, -3.4), (5.0, TOP, -5.0), (5.1, TOP + 0.9, -4.2))):
        m.box(T, x - 1.5, y, z - 0.65, x + 1.9, y + 0.85, z + 0.65, M.brushed((150, 153, 160)), name="ingot%d" % (i % 2))
    m.rod(T, (6.9, TOP + 0.5, -6.8), (5.4, TOP + 7.4, -2.3), 0.22, M.wood((158, 112, 64)), "shovel")
    m.box(T, 6.3, TOP, -7.6, 7.6, TOP + 0.35, -5.9, WORN, name="shovel_blade")
    return m


def engine_foundry():
    return foundry("engine_foundry", "Engine Foundry", False)


def engine_foundry_lit():
    return foundry("engine_foundry_lit", "Engine Foundry, Lit", True)


MODELS = {f.__name__: f for f in (engine_foundry, engine_foundry_lit)}
