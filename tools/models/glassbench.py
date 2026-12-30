"""The Lamp Bench, where people put lights of their own together, and the Glass Bench, where windows are cut, stained and ground: each
with a lit one, for while somebody's at it."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import Block, T, battery, cab, face

IRON = M.flat((52, 55, 62), 0.07)
STEEL = M.brushed((176, 181, 189))
OAK = M.wood((158, 112, 64))
DARK_OAK = M.wood((104, 70, 40))
NAVY = M.coat((38, 62, 104), 0.6)
TEAL = M.coat((40, 116, 118), 0.6)
CREAM = M.flat((226, 219, 200), 0.04)
RUBBER = M.flat((44, 47, 52), 0.10)
BRASS = M.flat((206, 164, 78), 0.05)
TOP = 14.0


def shine(c, core=(255, 255, 255), dark=0.32):
    """A lamp seen from in front: bright in the middle if it's lit (c), or as dull as it is when it isn't."""
    def f(on):
        def g(F, rgba):
            a, b = F.a / max(1e-6, F.a.max()) - 0.5, F.b / max(1e-6, F.b.max()) - 0.5
            r = np.clip(np.hypot(a, b) * 2.0, 0, 1)[..., None]
            tint = np.array(c, float)
            rgba[..., :3] = tint * r + np.array(core, float) * (1 - r) if on else tint * dark + 26 + 40 * (1 - r)
            rgba[..., 3] = 255
        return g
    return f


def pegs(c=(176, 138, 92)):
    base = M.flat(c, 0.06)

    def f(F, rgba):
        base(F, rgba)
        hole = np.hypot(np.mod(F.a, 1.2) - 0.6, np.mod(F.b, 1.2) - 0.6) < 0.2
        rgba[hole, :3] = np.array(c, float) * 0.42
    return f


def table(m, coat, wood, mat):
    """A cabinet with three drawers and a door, and a thick wooden top with something laid on it to work on."""
    cab(m, -7.0, 7.0, 0.0, 1.0, -6.4, 7.0, 0.5, IRON, top=False, name="kick")
    cab(m, -7.6, 7.6, 1.0, 12.4, -7.0, 7.6, 0.6, coat, top=False, name="cabinet")
    m.box(T, -8.0, 12.4, -8.0, 8.0, TOP, 8.0, wood, name="top")
    m.box(T, -6.6, TOP, -7.4, 6.6, TOP + 0.14, 3.4, mat, name="mat", only=["up", "north", "east", "west", "south"])
    for i, (y0, y1) in enumerate(((1.8, 5.4), (5.8, 8.6), (9.0, 11.8))):
        m.box(T, -6.9, y0, -7.4, 0.5, y1, -7.0, coat, name="drawer%d" % i)
        m.box(T, -4.4, (y0 + y1) / 2 - 0.25, -8.0, -2.0, (y0 + y1) / 2 + 0.25, -7.4, M.chrome, name="pull")
    m.box(T, 1.1, 1.8, -7.4, 6.9, 11.8, -7.0, coat, name="door")
    m.box(T, 1.7, 6.0, -8.0, 2.2, 8.4, -7.4, M.chrome, name="door_pull")


def round_lamp(m, x, y, z, r, on, c=(255, 226, 160), ring=M.chrome, name="lamp"):
    """One that looks out over the bench: its bowl, its ring, and its glass."""
    P.tube(m, T, (x, y, z), (x, y, z + r * 0.8), r * 0.92, IRON, 16, name + "_bowl", r0=0.0)
    m.ring(T, (x, y, z - 0.1), r * 0.8, r * 1.08, 0.24, 18, ring, 2, name + "_ring", name + "_ring")
    P.roundel(m, "lights" if on else T, (x, y, z - 0.22), 2, -1, r * 0.86, shine(c)(on), name + "_glass")


def lamp(id, title, on):
    m = Block(id, title)
    table(m, NAVY, OAK, RUBBER)
    # the board along the back, with what lamps are made of hung up on it
    m.box(T, -7.8, TOP, 6.6, 7.8, 25.4, 7.4, {"*": DARK_OAK, "north": pegs()}, name="pegboard")
    m.box(T, -8.0, 25.4, 6.2, 8.0, 26.2, 7.8, DARK_OAK, name="rail")
    for s in (-1, 1):
        m.box(T, s * 7.7 - 0.4, TOP, 6.3, s * 7.7 + 0.4, 25.4, 7.7, DARK_OAK, name="post")
    round_lamp(m, -4.9, 21.9, 5.4, 2.1, on)
    round_lamp(m, -0.2, 22.3, 5.6, 1.6, on, (190, 220, 255), IRON, name="spot")
    # a taillight, in three colors, and a string of little lamps under them all
    m.box(T, 2.6, 20.4, 5.7, 7.2, 23.4, 6.6, M.chrome, name="tail_frame")
    for i, c in enumerate(((250, 250, 250), (255, 150, 20), (232, 24, 20))):
        m.box("lights" if on else T, 2.9 + i * 1.35, 20.7, 5.4, 4.2 + i * 1.35, 23.1, 5.7, shine(c, tuple((255 + 2 * k) // 3 for k in c), 0.6)(on), name="tail%d" % i)
    m.box(T, -6.9, 18.0, 6.2, 6.9, 18.9, 6.6, M.flat((24, 26, 30)), name="strip")
    for i in range(12):
        hue = [(255, 60, 60), (255, 150, 40), (250, 230, 60), (90, 240, 90), (60, 220, 240), (90, 120, 255), (210, 80, 255)][i % 7]
        m.box("lights" if on else T, -6.5 + i * 1.1, 18.2, 6.05, -5.8 + i * 1.1, 18.7, 6.2, M.flat(hue if on else tuple(int(k * 0.45 + 30) for k in hue), 0.0, edged=False), name="led", only=["north", "up", "down"])
    # bulbs on a shelf
    m.box(T, -7.0, 15.9, 5.2, 7.0, 16.3, 6.8, OAK, name="shelf")
    for i in range(6):
        x = -5.8 + i * 1.5
        P.tube(m, T, (x, 16.3, 6.0), (x, 16.9, 6.0), 0.34, BRASS, 8, "bulb_base", "bulb_base")
        P.tube(m, "lights" if on and i % 2 else T, (x, 16.9, 6.0), (x, 17.7, 6.0), 0.42, M.flat((255, 236, 180) if on and i % 2 else (206, 214, 220), 0.03, edged=False), 8, "bulb%d" % (i % 2 if on else 0))
    m.box(T, 3.6, 16.3, 5.4, 6.6, 17.6, 6.7, M.flat((186, 52, 44), 0.05), name="box")
    # what's being made: a lens lying in a stand, with its lamps in rows behind the glass
    m.box(T, -3.4, TOP + 0.14, -3.0, 3.4, TOP + 0.9, 0.6, IRON, name="jig")
    m.box(T, -3.9, TOP + 0.9, -3.4, 3.9, TOP + 1.7, 1.0, M.chrome, name="lens_rim")

    def grid(F, rgba):
        a, b = np.mod(F.a, 0.8) - 0.4, np.mod(F.b, 0.8) - 0.4
        rgba[..., :3] = (22, 24, 28)
        lamp_ = (np.abs(a) < 0.27) & (np.abs(b) < 0.27)
        side = F.a / max(1e-6, F.a.max())
        rgba[lamp_, :3] = np.where(side[lamp_][:, None] > 0.7, (255, 170, 40) if on else (128, 88, 34), (240, 248, 255) if on else (118, 124, 132))
        rgba[..., 3] = 255
    m.box("lights" if on else T, -3.5, TOP + 1.7, -3.0, 3.5, TOP + 1.76, 0.6, grid, name="lens", only=["up"])
    # the sealant gun beside it, and its battery with a lead over to the jig
    m.box(T, 4.5, TOP + 0.2, -5.4, 5.7, TOP + 1.4, -1.0, M.coat((222, 120, 30), 0.5), rot=(0, 14, 0), pivot=(5, TOP, -3), name="gun")
    m.box(T, 4.9, TOP + 0.4, -7.2, 5.3, TOP + 0.9, -5.4, M.flat((232, 232, 228)), rot=(0, 14, 0), pivot=(5, TOP, -3), name="nozzle")
    m.box(T, 5.6, TOP + 0.2, -2.0, 7.4, TOP + 1.0, -1.2, IRON, rot=(0, 14, 0), pivot=(5, TOP, -3), name="trigger")
    battery(m, -6.0, TOP + 0.14, 2.4)
    m.rod(T, (-5.2, TOP + 2.7, 2.2), (-3.6, TOP + 1.2, -0.4), 0.16, M.flat((206, 40, 34)), "lead_red")
    m.rod(T, (-6.8, TOP + 2.7, 2.2), (-3.6, TOP + 0.8, -1.4), 0.16, M.flat((24, 25, 28)), "lead_black")
    # a pair of pliers and a coil of wire
    m.ring(T, (5.4, TOP + 0.5, 1.9), 0.9, 1.6, 0.36, 14, M.flat((214, 60, 48)), 1, "wire", "wire")
    for s in (-1, 1):
        m.box(T, -5.4 + s * 0.25 - 0.2, TOP + 0.14, -6.8, -5.4 + s * 0.25 + 0.2, TOP + 0.5, -3.8, M.flat((196, 40, 36)), rot=(0, s * 8, 0), pivot=(-5.4, TOP, -4.0), name="pliers")
    m.box(T, -5.7, TOP + 0.14, -3.9, -5.1, TOP + 0.5, -2.6, STEEL, name="pliers_jaw")
    return m


def lamp_bench():
    return lamp("lamp_bench", "Lamp Bench", False)


def lamp_bench_lit():
    return lamp("lamp_bench_lit", "Lamp Bench, Lit", True)


def glass(id, title, on):
    m = Block(id, title)
    table(m, TEAL, M.flat((206, 208, 206), 0.05), M.flat((232, 236, 238), 0.03))
    # sheets of glass on edge in a rack along the back
    m.box(T, -7.8, TOP, 2.6, 7.8, TOP + 0.9, 7.6, OAK, name="rack")
    for x in (-7.5, 7.0):
        m.box(T, x, TOP + 0.9, 6.6, x + 0.5, 25.6, 7.4, OAK, name="rack_post")
    m.box(T, -7.5, 24.6, 6.5, 7.5, 25.4, 7.3, OAK, name="rack_rail")
    for i, (c, x0, x1, h, a) in enumerate((((120, 180, 160), -6.6, 4.8, 9.6, 110), ((90, 150, 220), -4.2, 6.6, 8.0, 130), ((214, 70, 60), -6.8, -0.6, 6.4, 150))):
        z = 5.9 - i * 1.15
        m.box(T, x0, TOP + 0.9, z, x1, TOP + 0.9 + h, z + 0.25, M.glass(c, a, 0.0), rot=(-5, 0, 0), pivot=(0, TOP + 0.9, z), name="sheet%d" % i)
    # a round window in leaded colors, hung up to be seen
    m.ring(T, (3.9, 20.0, 3.5), 2.5, 2.95, 0.3, 20, BRASS, 2, "rose_ring", "rose_ring")

    def rose(F, rgba):
        a, b = F.a - F.a.max() / 2, F.b - F.b.max() / 2
        r, t = np.hypot(a, b), np.arctan2(b, a) / math.pi * 4
        k = np.floor(t).astype(int) % 4
        colors = np.array(((214, 36, 32), (36, 84, 206), (240, 190, 40), (40, 150, 70)), float)
        rgba[..., :3] = colors[k]
        rgba[r < 1.05, :3] = (250, 214, 90)
        lead = (np.abs(r - 1.05) < 0.14) | ((np.abs(t - np.rint(t)) * np.maximum(r, 0.4) < 0.13) & (r > 1.0))
        rgba[lead, :3] = (28, 29, 32)
        rgba[..., 3] = 255
    P.roundel(m, "lights" if on else T, (3.9, 20.0, 3.4), 2, -1, 2.6, rose, "rose")
    m.rod(T, (3.9, 22.9, 3.5), (3.9, 24.7, 6.4), 0.12, IRON, "rose_wire")
    # the grinding wheel, standing in its trough of water, on a motor
    m.box(T, -6.4, TOP + 0.14, -5.4, -1.4, TOP + 1.9, -1.2, M.flat((86, 92, 100), 0.06), name="trough")
    m.panel(T, [(-6.0, TOP + 1.95, -5.0), (-1.8, TOP + 1.95, -5.0), (-1.8, TOP + 1.95, -1.6), (-6.0, TOP + 1.95, -1.6)], M.flat((72, 132, 170), 0.05, edged=False), out=(0, 1, 0), name="water", grow=0.0)
    P.tube(m, T, (-4.4, TOP + 2.7, -3.3), (-3.3, TOP + 2.7, -3.3), 2.3, M.flat((196, 170, 140), 0.12), 20, "stone")
    P.tube(m, T, (-4.45, TOP + 2.7, -3.3), (-3.25, TOP + 2.7, -3.3), 0.6, M.chrome, 10, "stone_hub")
    P.tube(m, T, (-3.3, TOP + 2.7, -3.3), (-0.9, TOP + 2.7, -3.3), 0.3, STEEL, 8, "shaft")
    m.box(T, -1.2, TOP + 0.14, -4.6, 1.0, TOP + 3.9, -2.0, TEAL, name="motor")
    P.roundel(m, "lights" if on else T, (0.5, TOP + 3.1, -4.66), 2, -1, 0.3, M.flat((90, 240, 110) if on else (40, 84, 48), 0.0, edged=False), "motor_light")
    P.roundel(m, T, (-0.4, TOP + 2.3, -4.66), 2, -1, 0.55, M.flat((206, 40, 34)), "motor_switch")
    # a light table for drawing on, with a pane on it that's being etched
    m.box(T, 1.8, TOP + 0.14, -6.8, 7.0, TOP + 1.0, -0.8, IRON, name="light_table")

    def drawn(F, rgba):
        a, b = F.a / max(1e-6, F.a.max()) - 0.5, F.b / max(1e-6, F.b.max()) - 0.5
        r, t = np.hypot(a, b), np.arctan2(b, a)
        rgba[..., :3] = (236, 246, 252) if on else (176, 192, 202)
        flake = (np.abs(np.mod(t + math.pi / 6, math.pi / 3) - math.pi / 6) * r < 0.02) & (r < 0.4)
        flake |= (np.abs(np.abs(np.mod(t + math.pi / 6, math.pi / 3) - math.pi / 6) * r - (r - 0.22) * 0.6) < 0.018) & (r > 0.22) & (r < 0.36)
        rgba[flake, :3] = (70, 128, 176)
        rgba[..., 3] = 255
    m.box("lights" if on else T, 2.2, TOP + 1.0, -6.4, 6.6, TOP + 1.06, -1.2, drawn, name="light", only=["up"])
    # colors to stain it with, in jars, and brushes in a pot
    for i, c in enumerate(((206, 36, 40), (44, 92, 206), (244, 196, 44), (52, 158, 78), (140, 60, 190))):
        x = -6.6 + i * 1.7
        P.tube(m, T, (x, TOP + 0.14, 1.1), (x, TOP + 1.5, 1.1), 0.62, M.flat(c, 0.03), 10, "jar%d" % i)
        P.tube(m, T, (x, TOP + 1.5, 1.1), (x, TOP + 1.9, 1.1), 0.5, IRON, 10, "lid", "lid")
    P.tube(m, T, (3.2, TOP + 0.14, 1.0), (3.2, TOP + 1.7, 1.0), 0.75, CREAM, 10, "pot")
    for i, (dx, dz) in enumerate(((-0.6, 0.1), (0.1, 0.5), (0.6, -0.2))):
        m.rod(T, (3.2 + dx * 0.4, TOP + 1.2, 1.0 + dz * 0.4), (3.2 + dx * 1.5, TOP + 4.0, 1.0 + dz * 1.5), 0.13, OAK, "brush")
    # a glass cutter, and a suction cup
    m.rod(T, (4.4, TOP + 0.4, 0.6), (6.9, TOP + 0.4, 1.6), 0.24, BRASS, "cutter")
    P.tube(m, T, (6.2, TOP + 0.14, -0.1), (6.2, TOP + 0.5, -0.1), 0.0001 + 0.8, M.flat((30, 31, 35)), 12, "cup")
    return m


def glass_bench():
    return glass("glass_bench", "Glass Bench", False)


def glass_bench_lit():
    return glass("glass_bench_lit", "Glass Bench, Lit", True)


MODELS = {f.__name__: f for f in (lamp_bench, lamp_bench_lit, glass_bench, glass_bench_lit)}
