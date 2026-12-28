"""Where engines are built and cars are measured: the engine stand, and the dyno's console and rollers."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import DARK, HAZ, STEEL, Block, T, cab, face, glow_text, keys
from shops import SCREEN, bezel

RED = M.coat((196, 36, 32), 0.8)
BLUE = M.coat((30, 74, 148), 0.8)


def tyred(m, x, z, r=0.85):
    """A caster: a small wheel in a fork, that turns with nothing."""
    m.box(T, x - 0.75, r * 1.55, z - 0.75, x + 0.75, 2.2, z + 0.75, M.chrome, name="caster_plate")
    for s in (-1, 1):
        m.box(T, x + s * 0.62 - 0.12, r * 0.8, z - 0.4, x + s * 0.62 + 0.12, r * 1.7, z + 0.4, M.chrome, name="caster_fork")
    P.tube(m, T, (x - 0.42, r, z), (x + 0.42, r, z), r, M.rubber, 12, "caster")
    for s in (-1, 1):
        P.roundel(m, T, (x + s * 0.44, r, z), 0, s, r * 0.5, M.chrome, "caster_hub", "caster_hub")


def engine_stand():
    """A post on wheels with a plate that turns, for an engine to be bolted to by its back. (Its pivot is 12 up; the engine's
    back is 3.6 behind the block's middle: see EngineStandBlockEntity.)"""
    m = Block("engine_stand", "Engine Stand")
    # the foot: a long tube forward and one across each end, on casters
    m.box(T, -0.9, 2.2, -6.4, 0.9, 4.0, 7.2, RED, name="foot")
    for z, w in ((-6.4, 6.6), (6.4, 6.2)):
        m.box(T, -w, 2.2, z - 0.85, w, 3.9, z + 0.85, RED, name="foot_cross")
        for s in (-1, 1):
            m.box(T, s * w - 0.12, 2.3, z - 0.75, s * w + 0.12, 3.8, z + 0.75, M.black, name="foot_cap")
            tyred(m, s * (w - 0.95), z)
    # a tray for what comes out of it, with some of it in
    m.box(T, -5.4, 4.0, -5.0, 5.4, 4.3, 4.6, STEEL, name="tray", split=12)
    for a, b, c, d in ((-5.4, -5.0, 5.4, -4.7), (-5.4, 4.3, 5.4, 4.6), (-5.4, -4.7, -5.1, 4.3), (5.1, -4.7, 5.4, 4.3)):
        m.box(T, a, 4.3, b, c, 4.9, d, STEEL, name="tray_edge")
    for i, (x, z) in enumerate(((-4.0, -3.4), (-3.1, -2.6), (-4.3, -2.2), (3.8, 1.4), (3.0, 2.2), (4.2, 2.6))):
        P.tube(m, T, (x, 4.3, z), (x, 4.75, z), 0.34, M.chrome, 6, "loose_nut")
    P.tube(m, T, (3.6, 4.3, -2.9), (3.6, 5.5, -2.9), 0.9, M.flat((214, 150, 30), 0.05), 12, "grease_tin")
    P.roundel(m, T, (3.6, 5.52, -2.9), 1, 1, 0.8, M.flat((236, 236, 230), 0.03), "tin_lid")
    # the post, leaning on its brace
    m.box(T, -1.1, 3.9, 5.1, 1.1, 13.3, 7.3, RED, name="post")
    m.box(T, -1.0, 13.3, 5.2, 1.0, 13.45, 7.2, M.black, name="post_cap")
    for s in (-1, 1):
        m.panel(T, [(s * 0.7, 4.0, 1.6), (s * 0.7, 4.0, 5.2), (s * 0.7, 8.4, 5.2)], RED, out=(s, 0, 0), name="gusset", grow=0.0)
    m.rod(T, (0, 4.0, 1.4), (0, 8.7, 5.4), 0.55, RED, "brace")
    m.box(T, -0.8, 6.8, 7.25, 0.8, 9.0, 7.4, M.flat((236, 236, 230), 0.03), name="badge")
    # the head: a pipe through the post, its plate in front and its handle behind
    P.tube(m, T, (0, 12.0, 4.5), (0, 12.0, 7.8), 1.55, M.flat((62, 64, 70), 0.05), 14, "head")
    m.ring(T, (0, 12.0, 6.9), 1.5, 1.85, 0.35, 14, M.chrome, 2, "head_ring", "head_ring", only=["up", "north", "south"])
    P.tube(m, T, (0, 12.0, 4.0), (0, 12.0, 4.6), 2.5, STEEL, 18, "plate")
    P.roundel(m, T, (0, 12.0, 3.98), 2, -1, 2.45, STEEL, "plate_face")
    P.tube(m, T, (0, 12.0, 3.7), (0, 12.0, 4.0), 0.8, M.iron, 10, "plate_boss")
    for a in (38, 142, 218, 322):
        x, y = math.cos(math.radians(a)), math.sin(math.radians(a))
        m.rod(T, (x * 1.0, 12.0 + y * 1.0, 3.9), (x * 3.7, 12.0 + y * 3.7, 3.9), (0.42, 0.24), M.flat((86, 90, 97), 0.06), "arm")
        P.tube(m, T, (x * 3.5, 12.0 + y * 3.5, 3.45), (x * 3.5, 12.0 + y * 3.5, 4.35), 0.42, M.chrome, 8, "arm_bolt")
    m.rod(T, (0, 12.0, 7.5), (0, 14.9, 7.5), 0.3, M.chrome, "crank_arm")
    P.tube(m, T, (0, 14.6, 7.4), (0, 14.6, 7.98), 0.55, M.black, 10, "crank_grip")
    m.rod(T, (1.4, 12.6, 6.2), (2.4, 13.2, 6.2), 0.25, M.chrome, "lock_pin")
    P.tube(m, T, (2.3, 13.2, 5.9), (2.3, 13.2, 6.5), 0.5, M.flat((240, 190, 30), 0.03), 8, "lock_knob")
    return m


def dial(c, needle):
    """A round gauge: a white face with marks, a red end, and a needle."""
    def f(F, rgba):
        x, y = F.x - c[0], F.y - c[1]
        r, a = np.hypot(x, y), np.degrees(np.arctan2(x, y))
        rgba[..., :3] = (238, 238, 232)
        marks = (r > 0.78) & (np.mod(a + 135, 30) < 7) & (np.abs(a) < 139)
        rgba[marks, :3] = (30, 32, 36)
        rgba[(r > 0.86) & (a > 80) & (a < 136), :3] = (206, 40, 32)
        t = math.radians(needle)
        along, off = x * math.sin(t) + y * math.cos(t), np.abs(x * math.cos(t) - y * math.sin(t))
        rgba[(off < 0.09) & (along > -0.2) & (along < 0.85), :3] = (206, 40, 32)
        rgba[r < 0.17, :3] = (30, 32, 36)
        rgba[r > 1.06, :3] = (30, 32, 36)
    return f


def dyno():
    """The console: a cabinet of electronics, with the graph's screen over it. (The game draws on the screen: 12.4 by 8.4 about 23 up,
    4 in front of the middle.)"""
    m = Block("dyno", "Dyno")
    C, D = M.coat((44, 48, 56), 0.5), M.flat((26, 28, 32), 0.05)
    cab(m, -6.6, 6.6, 0.0, 1.4, -4.8, 6.2, 0.8, D, top=False, name="kick")
    cab(m, -7.0, 7.0, 1.4, 14.4, -5.2, 6.6, 0.9, C, top=False, name="cabinet")
    cab(m, -7.06, 7.06, 12.7, 13.4, -5.26, 6.66, 0.92, BLUE, top=False, name="stripe")
    # its front: a rack of boxes behind a door with a window, and two drawers
    m.box(T, -6.0, 2.2, -5.45, 0.6, 12.2, -5.1, D, name="rack_frame")
    for i in range(5):
        y = 2.7 + i * 1.86
        m.box(T, -5.6, y, -5.6, 0.2, y + 1.62, -5.4, M.flat((70, 74, 82) if i % 2 else (58, 62, 69), 0.05), name="rack_unit")
        for k in range(3):
            m.box("lights", -5.2 + k * 0.62, y + 0.62, -5.66, -4.86 + k * 0.62, y + 0.96, -5.58, M.flat(((70, 230, 120), (250, 186, 40), (60, 150, 255))[(i + k) % 3], 0.0, edged=False), name="rack_light")
        m.box(T, -2.9, y + 0.35, -5.66, -0.2, y + 1.25, -5.58, M.slats((40, 43, 49), (12, 13, 15), size=0.45), name="rack_vent")
    for i in range(3):
        y = 2.4 + i * 3.25
        m.box(T, 1.2, y, -5.5, 6.2, y + 2.9, -5.15, BLUE, name="drawer")
        m.box(T, 2.4, y + 2.0, -5.85, 5.0, y + 2.4, -5.45, M.chrome, name="drawer_handle")
    for s in (-1, 1):
        for i in range(6):
            m.box(T, s * 7.0 - 0.12, 4.0 + i * 1.1, -2.6, s * 7.0 + 0.12, 4.6 + i * 1.1, 4.0, D, name="louvre")
    # the shelf in front of the screen: its keys, its big red button, and a pull handle
    m.box(T, -7.4, 14.4, -7.2, 7.4, 15.2, 6.8, M.flat((88, 93, 101), 0.05), name="shelf", split=16)
    m.box(T, -7.4, 14.5, -7.45, 7.4, 15.1, -7.2, M.black, name="shelf_edge")
    with m.placed((-6, 0, 0), (-1.2, 15.2, -5.6)):
        m.box(T, -5.6, 15.2, -6.7, 2.2, 15.55, -4.6, {"*": M.black, "up": keys()}, name="keyboard")
    P.tube(m, T, (5.0, 15.2, -5.6), (5.0, 15.6, -5.6), 1.35, M.flat((240, 190, 30), 0.04), 14, "stop_base")
    P.tube(m, T, (5.0, 15.6, -5.6), (5.0, 16.3, -5.6), 0.95, M.flat((206, 30, 26), 0.04), 14, "stop_button")
    P.roundel(m, T, (5.0, 16.32, -5.6), 1, 1, 0.9, M.flat((226, 44, 38), 0.04), "stop_top")
    # the screen in its bezel, on a cabinet as deep as the tubes it used to have
    cab(m, -7.2, 7.2, 17.2, 28.6, -3.2, 4.4, 0.8, C, top=C, name="hood", bottom=True)
    cab(m, -3.4, 3.4, 15.2, 17.2, -1.6, 3.2, 0.6, D, top=False, name="neck")
    bezel(m, -7.0, 7.0, 18.0, 28.0, -4.35, -3.1, 0.8)
    face(m, -6.2, 6.2, 18.8, 27.2, -4.0, SCREEN, name="screen")
    m.box(T, -6.4, 18.6, -3.95, 6.4, 27.4, -3.2, M.black, name="screen_body", split=20)
    m.box("lights", 5.7, 18.2, -4.42, 6.2, 18.5, -4.3, M.flat((70, 230, 120), 0.0, edged=False), name="power_light")
    for i in range(7):
        m.box(T, -5.0, 19.4 + i * 1.1, 4.3, 5.0, 19.9 + i * 1.1, 4.5, D, name="back_vent")
    # two gauges and its name along the top
    m.box(T, -7.2, 28.6, -2.6, 7.2, 31.4, 2.6, D, name="crown", split=16)
    m.box(T, -4.0, 28.9, -2.7, 4.0, 31.1, -2.55, M.black, name="sign_back")
    face(m, -3.875, 3.875, 29.0, 31.0, -2.73, glow_text("DYNO", 0.25, (255, 255, 255), (30, 74, 148)), "lights", "sign", ao=0)
    for x, n in ((-5.55, -70), (5.55, 48)):
        P.tube(m, T, (x, 30.0, -3.0), (x, 30.0, -2.5), 1.25, M.chrome, 16, "gauge_rim", "gauge_rim")
        P.roundel(m, T, (x, 30.0, -3.03), 2, -1, 1.1, dial((x, 30.0), n), "gauge_face")
    # a lead down its back to the rollers
    m.rod(T, (4.6, 20.0, 4.7), (4.6, 8.0, 6.9), 0.3, M.rubber, "lead")
    m.rod(T, (4.6, 8.0, 6.9), (4.6, 0.3, 7.0), 0.3, M.rubber, "lead")
    return m


def knurled(F, rgba):
    """Bright steel with grooves round it to grip a tire, and dark where tires have been."""
    M.brushed((158, 162, 168), along="b", edged=False)(F, rgba)
    rgba[..., :3] = rgba[..., :3] * (1 - 0.22 * np.clip(1.4 - np.abs(np.abs(F.x) - 0.5) / 4.5, 0, 1))[..., None]
    rgba[np.mod(F.x, 1.0) < 0.25, :3] = (92, 95, 101)


def dyno_rollers():
    """Two drums in a low deck, as wide as the block, so several side by side make one wide set. The car comes from the south or north."""
    m = Block("dyno_rollers", "Dyno Rollers")
    PLATE = M.tread_plate((132, 136, 143))
    for a, b in ((-8.0, -5.4), (-1.2, 1.2), (5.4, 8.0)):
        m.box(T, -8.0, 0.0, a, 8.0, 3.0, b, {"*": DARK, "up": PLATE}, name="deck", split=16)
    for z in (-7.75, 7.75):
        m.box(T, -8.0, 2.0, z - 0.28, 8.0, 3.06, z + 0.28, HAZ, name="lip", split=16)
    m.box(T, -8.0, 0.0, -5.4, 8.0, 0.5, 5.4, M.flat((20, 21, 24), 0.03), name="pit", split=16)
    for z in (-3.32, 3.32):
        P.tube(m, T, (-8.0, 1.98, z), (8.0, 1.98, z), 1.9, knurled, 18, "drum")
        for x in (-7.99, 7.99):
            P.roundel(m, T, (x, 1.98, z), 0, 1 if x > 0 else -1, 1.85, STEEL, "drum_end", "drum_end")
    return m


MODELS = {f.__name__: f for f in (engine_stand, dyno, dyno_rollers)}
