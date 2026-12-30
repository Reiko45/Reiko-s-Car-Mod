"""The Brake Bench, where people make discs and calipers of their own: a small lathe with a disc on it, a drill beside it, and calipers hung
up behind; and a lit one, for while somebody's at it."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import Block, T, cab
from glassbench import DARK_OAK, IRON, OAK, RUBBER, STEEL, TOP, pegs, table

GRAPHITE = M.coat((62, 66, 76), 0.6)
GREEN = M.coat((66, 104, 84), 0.6)
RED = M.coat((200, 34, 32), 0.6)
YELLOW = M.coat((236, 178, 30), 0.6)
CAST = M.brushed((150, 153, 160))


def turned(hot):
    """The face of a disc: rings left by the tool, a rust-dark middle, and holes through it; hot, it's red at the edge that's being cut."""
    def f(F, rgba):
        a, b = F.a - F.a.max() / 2, F.b - F.b.max() / 2
        r, t = np.hypot(a, b), np.arctan2(b, a)
        out = r.max() / math.sqrt(2)
        k = np.clip(r / out, 0, 1)
        shade = 168 + 16 * np.sin(k * 46) + 22 * np.cos(2 * t)
        rgba[..., :3] = shade[..., None] * np.array((1.0, 1.01, 1.04))
        if hot:
            edge = np.clip((k - 0.62) / 0.34, 0, 1)[..., None]
            rgba[..., :3] = rgba[..., :3] * (1 - edge) + np.array((255, 120, 34), float) * edge
        swirl = np.mod(t / (2 * math.pi) * 10 + k * 1.2, 1.0)
        rgba[(np.abs(swirl - 0.5) * k * 2 * math.pi / 10 * out < 0.16) & (np.abs(np.mod(k * 6.0, 1.0) - 0.5) < 0.2) & (k > 0.52), :3] = (38, 40, 45)
        rgba[k < 0.44, :3] = (52, 54, 60)
        rgba[k < 0.18, :3] = (22, 23, 26)
        rgba[..., 3] = 255
    return f


def caliper(m, x, y, z, coat, pistons, name):
    """One hung up on its bracket, with the insides of its pistons showing."""
    m.box(T, x - 2.1, y - 1.2, z, x + 2.1, y + 1.2, z + 1.4, coat, name=name)
    m.box(T, x - 1.5, y - 1.55, z + 0.1, x + 1.5, y - 1.2, z + 1.3, coat, name=name + "_lip")
    for q in (-1, 1):
        P.tube(m, T, (x + q * 1.75, y - 0.7, z - 0.18), (x + q * 1.75, y - 0.7, z), 0.24, M.chrome, 6, "bolt", "bolt")
    for i in range(pistons):
        px = x + (i - (pistons - 1) / 2) * 3.0 / max(1, pistons)
        P.tube(m, T, (px, y + 0.15, z - 0.2), (px, y + 0.15, z), 0.52, STEEL, 10, "piston", "piston")


def brake(id, title, on):
    m = Block(id, title)
    table(m, GRAPHITE, OAK, RUBBER)
    # what's been made, on a board along the back
    m.box(T, -7.8, TOP, 6.6, 7.8, 23.4, 7.4, {"*": DARK_OAK, "north": pegs()}, name="pegboard")
    m.box(T, -8.0, 23.4, 6.2, 8.0, 24.2, 7.8, DARK_OAK, name="rail")
    caliper(m, -4.6, 21.0, 5.2, RED, 3, "caliper_red")
    caliper(m, 0.6, 21.0, 5.2, YELLOW, 2, "caliper_yellow")
    P.tube(m, T, (5.6, 20.4, 6.2), (5.6, 20.4, 6.6), 2.0, CAST, 20, "spare")
    P.roundel(m, T, (5.6, 20.4, 6.14), 2, -1, 1.96, turned(False), "spare_face")
    # the lathe: its bed, the head with a chuck on it, the disc in that, and the tool on its slide
    m.box(T, -7.2, TOP + 0.14, -2.6, 2.2, TOP + 1.5, 1.6, GREEN, name="bed")
    for z in (-2.0, 0.8):
        m.box(T, -4.0, TOP + 1.5, z, 2.0, TOP + 1.8, z + 0.5, STEEL, name="way")
    m.box(T, -7.4, TOP + 1.5, -2.9, -4.0, TOP + 6.4, 1.9, GREEN, name="head")
    P.tube(m, T, (-4.0, TOP + 4.3, -0.5), (-3.0, TOP + 4.3, -0.5), 1.1, STEEL, 12, "chuck")
    P.tube(m, T, (-3.0, TOP + 4.3, -0.5), (-2.3, TOP + 4.3, -0.5), 2.9, CAST, 24, "disc")
    P.roundel(m, "lights" if on else T, (-2.24, TOP + 4.3, -0.5), 0, 1, 2.84, turned(on), "disc_face")
    P.tube(m, T, (-2.3, TOP + 4.3, -0.5), (-1.5, TOP + 4.3, -0.5), 1.1, M.flat((44, 46, 52)), 12, "hat")
    m.box(T, -1.4, TOP + 1.8, -3.0, 0.8, TOP + 2.6, 1.4, IRON, name="slide")
    m.box(T, -0.9, TOP + 2.6, -2.9, 0.5, TOP + 3.9, -1.6, STEEL, name="post")
    m.box(T, -2.2, TOP + 3.4, -2.6, -0.4, TOP + 3.8, -2.1, M.flat((216, 170, 60) if on else (120, 122, 130), 0.03), name="tool")
    P.tube(m, T, (-0.2, TOP + 2.2, -3.7), (-0.2, TOP + 2.2, -3.0), 0.8, M.chrome, 12, "wheel")
    P.tube(m, T, (0.3, TOP + 2.4, -4.4), (0.3, TOP + 2.4, -3.7), 0.18, RUBBER, 6, "wheel_grip")
    P.roundel(m, "lights" if on else T, (-6.3, TOP + 5.4, -2.96), 2, -1, 0.36, M.flat((90, 240, 110) if on else (40, 84, 48), 0.0, edged=False), "lathe_light")
    P.roundel(m, T, (-5.0, TOP + 5.4, -2.96), 2, -1, 0.5, M.flat((206, 40, 34)), "lathe_switch")
    # the drill, over a table with a caliper on it that's being bored
    m.box(T, 3.2, TOP + 0.14, -2.4, 7.4, TOP + 0.8, 3.6, IRON, name="drill_foot")
    P.tube(m, T, (5.3, TOP + 0.8, 2.4), (5.3, TOP + 8.6, 2.4), 0.5, M.chrome, 10, "column")
    m.box(T, 4.0, TOP + 5.8, -1.8, 6.6, TOP + 8.4, 3.4, GRAPHITE, name="drill_head")
    P.tube(m, T, (5.3, TOP + 4.6, -0.6), (5.3, TOP + 5.8, -0.6), 0.55, STEEL, 10, "drill_chuck")
    P.tube(m, T, (5.3, TOP + (2.4 if on else 3.4), -0.6), (5.3, TOP + 4.6, -0.6), 0.2, M.chrome, 6, "bit")
    for a in (90, 210, 330):
        m.rod(T, (6.7, TOP + 7.0, 0.4), (6.9, TOP + 7.0 + 1.8 * math.sin(math.radians(a)), 0.4 + 1.8 * math.cos(math.radians(a))), 0.13, M.chrome, "drill_arm")
    m.box(T, 4.1, TOP + 0.8, -1.8, 6.5, TOP + 2.4, 0.7, RED, name="caliper_work")
    P.tube(m, T, (5.3, TOP + 2.4, -0.6), (5.3, TOP + 2.44, -0.6), 0.6, M.flat((30, 31, 36)), 10, "bore")
    # pads in a pair, a dial gauge, a rag, and what's come off
    for i in range(2):
        m.box(T, 2.2 + i * 1.9, TOP + 0.14, -6.7 + i * 0.5, 3.9 + i * 1.9, TOP + 0.6, -4.6 + i * 0.5, STEEL, rot=(0, 8 - 14 * i, 0), pivot=(3 + i * 1.9, TOP, -5.6), name="pad_back", share="pad_back")
        m.box(T, 2.35 + i * 1.9, TOP + 0.6, -6.5 + i * 0.5, 3.75 + i * 1.9, TOP + 1.0, -4.8 + i * 0.5, M.flat((58, 48, 44), 0.16), rot=(0, 8 - 14 * i, 0), pivot=(3 + i * 1.9, TOP, -5.6), name="pad", share="pad")
    P.tube(m, T, (-5.6, TOP + 0.14, -5.6), (-5.6, TOP + 0.6, -5.6), 1.05, M.chrome, 14, "gauge")
    P.roundel(m, T, (-5.6, TOP + 0.64, -5.6), 1, 1, 0.88, M.flat((244, 244, 240)), "gauge_face")
    m.box(T, -5.68, TOP + 0.66, -6.3, -5.52, TOP + 0.7, -5.5, M.flat((206, 40, 34)), rot=(0, 34, 0), pivot=(-5.6, TOP, -5.6), name="gauge_hand")
    m.box(T, -3.9, TOP + 0.14, -6.6, -0.6, TOP + 0.34, -4.4, M.cloth((62, 96, 150)) if hasattr(M, "cloth") else M.flat((62, 96, 150), 0.14), rot=(0, -11, 0), pivot=(-2, TOP, -5.5), name="rag")
    for i, (x, z) in enumerate(((-2.9, -3.7), (-1.8, -3.4), (-3.6, -3.2), (1.5, -3.5), (1.9, -2.6))):
        m.box("lights" if on and i < 3 else T, x, TOP + 0.14, z, x + 0.5, TOP + 0.3, z + 0.2, M.flat((255, 150, 50) if on and i < 3 else (186, 189, 196)), rot=(0, 37 * i, 0), pivot=(x, TOP, z), name="chip")
    return m


def brake_bench():
    return brake("brake_bench", "Brake Bench", False)


def brake_bench_lit():
    return brake("brake_bench_lit", "Brake Bench, Lit", True)


MODELS = {f.__name__: f for f in (brake_bench, brake_bench_lit)}
