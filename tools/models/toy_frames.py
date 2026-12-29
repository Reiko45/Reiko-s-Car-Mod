"""Off-road toys' bare frames, and what makes them roll: front and rear suspension, steering, foot controls, bumpers and final drives. See toy_dims.py."""
import math

import numpy as np

import mats as M
import parts as P
import toy_dims as D
from bike_frames import path, spring
from custom_frames import bolt, coated, tube

GLOSS, SATIN, SILVER, ALU = coated((40, 41, 45), 0.05), coated((58, 60, 66), 0.06), coated((150, 153, 160), 0.05), M.brushed((186, 189, 196), 0.07)
RED, BLUE, WHITE, YELLOW, ORANGE, GREEN = (coated(c, 0.05) for c in ((186, 36, 32), (34, 84, 176), (214, 216, 218), (232, 180, 40), (224, 104, 30), (70, 150, 52)))
IRON, GOLD, BLACK = M.flat((78, 80, 86), 0.08), M.brushed((214, 170, 74), 0.06), M.flat((34, 35, 38), 0.05)
RUBBER = M.slats((44, 45, 49), (24, 24, 27), 0.5, 0.25)
TREAD = M.slats((186, 189, 196), (62, 64, 70), 0.5, 0.25, vertical=True)
BOOT = M.slats((40, 41, 44), (20, 20, 22), 0.5, 0.25, vertical=True)
FRAME = {"quad_frame": RED, "utility_quad_frame": GLOSS, "kart_frame": BLUE, "yard_kart_frame": RED, "crosskart_frame": YELLOW, "sandrail_frame": WHITE, "beach_buggy_frame": GLOSS,
         "sled_frame": GLOSS, "mountain_sled_frame": SATIN}


def drilled(step=2.0, r=0.4, c=(28, 29, 32)):
    """Holes punched all over a sheet."""
    def f(F, rgba):
        n = [max(1, round(q / step)) for q in (F.w, F.h)]
        a, b = (np.mod(q, w / k) - w / k / 2 for q, w, k in ((F.a, F.w, n[0]), (F.b, F.h, n[1])))
        rgba[np.hypot(a, b) < r, :3] = c
    return f


def both(m, pts, r, mat, name="tube"):
    for s in (-1, 1):
        path(m, [(s * x, y, z) for x, y, z in pts], r, mat, name=name)


def across(m, x, y, z, r, mat, name="cross_tube", x0=None):
    m.rod("trim", (-x if x0 is None else x0, y, z), (x, y, z), r, mat, name, square=False)


def pivot(t):
    """Where a quad's swingarm hinges: y, z."""
    return t.gear[0] + 1.8, t.gear[1] + 4.0


# ---------------------------------------------------------------- frames

def quad(m, t):
    """A double cradle, a bulkhead for the front arms and a subframe out behind."""
    mat, W, f = FRAME[t.id], t.rail, t.floor
    big = t.id.startswith("utility")
    r = 0.5 if big else 0.44
    py, pz = pivot(t)
    sy, sz = t.stem
    top = t.pan(t.s0) - 1.0
    front = t.a - 1.6
    both(m, [(1.6, f + 5.8, front + 0.6), (1.6, f + 0.4, front), (1.6, f, front + 1.0), (W, f, t.a + 4.6), (W, f, pz - 0.8), (W * 0.9, py + 1.0, pz + 0.6), (W * 0.74, top, pz - 0.6)], r, mat, "cradle")
    both(m, [(1.6, f + 5.8, front + 0.6), (1.5, top + 0.2, sz + 0.4), (W * 0.74, top, pz - 0.6), (W * 0.7, t.pan(t.s1) - 0.9, t.s1 - 0.6)], r, mat, "top_tube")
    both(m, [(W * 0.86, py + 0.4, pz + 0.3), (W * 0.74, t.pan(t.s1 - 2.0) - 1.0, t.s1 - 2.0)], r * 0.86, mat, "seat_stay")
    both(m, [(1.6, f + 0.2, t.a + 2.2), (1.5, top + 0.1, sz + 0.2)], r * 0.86, mat, "front_brace")
    for y, z, x in ((f, front + 1.0, 1.6), (f + 5.8, front + 0.6, 1.6), (f, pz - 0.8, W), (top, pz - 0.6, W * 0.74), (t.pan(t.s1) - 0.9, t.s1 - 0.6, W * 0.7), (f, t.gear[1] - 4.4, W)):
        across(m, x, y, z, r * 0.9, mat)
    m.box("trim", -1.7, f + 0.6, front + 0.1, 1.7, f + 5.2, front + 0.5, mat, name="bulkhead")
    for s in (-1, 1):
        m.box("trim", s * W - 0.3, py - 1.8, pz - 1.3, s * W + 0.3, py + 1.6, pz + 1.0, mat, name="pivot_plate")
        P.tube(m, "trim", (s * (W + 0.2), py, pz), (s * (W + 0.5), py, pz), 0.55, M.steel, 8, "pivot_bolt", "tpivot")
        for z in (t.a - 1.7, t.a + 1.9):  # what the front arms hinge on
            for y in (f + 0.7, f + 4.0):
                m.box("trim", s * 1.95 - 0.35, y - 0.45, z - 0.4, s * 1.95 + 0.35, y + 0.45, z + 0.4, mat, name="arm_bracket", share="armbracket")
        m.box("trim", s * (W + 0.7) - 0.7, f - 0.1, -1.0, s * (W + 0.7) + 0.7, f + 0.4, 0.0, mat, name="peg_bracket")
        m.box("trim", s * (W * 0.72) - 0.6, f + 7.4 if big else f + 6.4, t.a - 0.8, s * (W * 0.72) + 0.6, f + 7.8 if big else f + 6.8, t.a + 0.8, mat, name="shock_mount")
        tube(m, (s * (W * 0.72), f + 7.4 if big else f + 6.4, t.a), (s * 1.6, f + 5.8, front + 0.6), r * 0.8, mat, name="shock_brace")
    # what the steering stem runs in
    y, z = t.on_stem(-1.4)
    m.box("trim", -1.6, y - 0.4, z - 0.5, 1.6, y + 0.4, z + 0.7, mat, name="stem_mount")
    y, z = t.on_stem(-(t.stem[0] - f - 1.0) / t.cos)
    m.box("trim", -1.4, f - 0.1, z - 0.8, 1.4, f + 0.5, z + 0.8, mat, name="stem_foot")


def kart(m, t):
    """Tubes flat along the ground and not much else."""
    mat, y, W = FRAME[t.id], t.floor + 0.45, t.rail
    r = 0.42
    f, b = t.a, t.b
    race = t.gx != 0
    F = 3.0 if race else 3.4
    n = t.nose + 3.2
    both(m, [(F, y, n), (F, y, f + 2.4), (W, y, f + 6.6), (W, y, b - 1.2), (W * 0.92, t.rr - 0.2, b - 0.4) if not race else (W, y, b + 2.6)], r, mat, "frame_rail")
    for z, x in ((n, F), (f + 0.4, F + 1.6), (f + 6.6, W), (0.8 if race else -5.2, W), (b - 1.6, W), *(((b + 2.6, W),) if race else ((1.2, W),))):
        across(m, x, y, z, r * 0.94, mat)
    for s in (-1, 1):  # the C each front wheel's stub axle turns in
        x = t.track - t.front.w / 2 - 1.6
        path(m, [(s * F, y, f + 1.6), (s * (x - 0.7), max(y, t.rf - 0.4), f)], r, mat, name="axle_beam")
        for q in (-1, 1):
            m.box("trim", s * x - 0.75, t.rf + q * 1.15 - 0.22, f - 0.6, s * x + 0.55, t.rf + q * 1.15 + 0.22, f + 0.6, mat, name="yoke", share="yoke")
        m.box("trim", s * (x - 0.75) - 0.2, t.rf - 1.3, f - 0.6, s * (x - 0.75) + 0.2, t.rf + 1.3, f + 0.6, mat, name="yoke")
        # and what holds the back axle's bearings
        m.box("trim", s * W - 0.35, y - 0.2, b - 1.1, s * W + 0.35, t.rr + 1.1, b + 1.1, mat, name="axle_hanger")
    # what holds the steering up
    sx, (sy, sz) = t.seats[0][0], t.stem
    top = t.on_stem(-1.6)
    for s in (-1, 1):
        path(m, [(s * F * 0.8, y, top[1] - 0.6 if race else top[1] - 2.6), (sx + s * 0.7, top[0], top[1])], r * 0.7, mat, name="column_stay")
    # a sheet of aluminum to put your feet on
    m.box("trim", -F, y - 0.55, n + 0.4, F, y - 0.35, f + 6.4, {"*": ALU, "up": M.tread_plate()}, name="floor_tray")
    m.box("trim", -W, y - 0.55, f + 6.4, W, y - 0.35, (0.8 if race else -5.2), {"*": ALU, "up": M.tread_plate()}, name="floor_tray")
    x, sy0, sz0 = t.seats[0]
    if race:
        for s in (-1, 1):
            path(m, [(x + s * 3.0, y, sz0 + 3.0), (x + s * 3.3, sy0 + 5.4, sz0 + 3.4)], 0.3, mat, name="seat_stay")
    else:  # a hoop behind the seat, and a tray for the engine
        both(m, [(W, y, 0.6), (W * 0.9, y + 6.8, 1.0), (W * 0.62, y + 8.2, 1.1)], r, mat, "seat_hoop")
        across(m, W * 0.62, y + 8.2, 1.1, r, mat)
        both(m, [(W * 0.9, y + 6.4, 1.0), (W, t.rr, b - 0.4)], r * 0.8, mat, "hoop_brace")
        both(m, [(2.4, y, 1.2), (2.4, t.gear[0] - 0.3, 1.8), (2.4, t.gear[0] - 0.3, b - 1.6)], r * 0.8, mat, "engine_rail")
        m.box("trim", -2.7, t.gear[0] - 0.3, 1.6, 2.7, t.gear[0], b - 1.8, mat, name="engine_plate")
    if race:
        gx, gz = t.gx, t.gear[1]
        m.box("trim", gx - 2.3, y - 0.2, gz - 4.0, gx + 2.2, y + 0.3, gz + 2.6, ALU, name="engine_plate")
        path(m, [(W, y, gz - 3.4), (gx + 2.0, y, gz - 3.4), (gx + 2.0, y, gz + 2.2), (W, y, gz + 2.2)], r * 0.8, mat, name="engine_rail")


def cage(m, t):
    """A floor, a hoop behind the seats, another over the dash, and tubes between them."""
    mat, y, W = FRAME[t.id], t.floor + 0.5, t.rail
    rail_ = t.id == "sandrail_frame"
    r = 0.5
    zb, zf = t.seats[0][2] + 5.4, t.stem[1] + 1.2  # the hoop behind, and the one at the dash
    n, e = t.nose + 1.6, t.tail - 1.8
    X, T = W - 0.6, t.top - 0.9
    shin = t.stem[0] + 1.6
    # the bottom, from the nose round to the back
    F = 3.4 if rail_ else 4.6
    both(m, [(F * 0.8, y + 2.6, n), (F, y, n + 3.0), (W, y, zf + 0.4), (W, y, zb), (3.6, y + 0.6, t.b - 1.4), (3.4, y + 1.0, e - 1.0)], r, mat, "lower_rail")
    # the sides, at the elbows
    both(m, [(F * 0.8, y + 5.0, n + 0.4), (X, shin - 2.4, zf - 0.6), (W, y + 6.4, (zb + zf) / 2 + 2.0), (W - 0.2, y + 7.4, zb)], r * 0.9, mat, "side_rail")
    # the hoops, and the top of the cage
    both(m, [(W, y, zb), (W, y + 9.0, zb), (X * 0.86, T, zb + 0.4), (X * 0.62, T + 0.3, zb + 0.4)], r, mat, "main_hoop")
    both(m, [(W, y, zf), (X, shin - 1.0, zf), (X * 0.84, T - 0.3, zf + 5.2)], r, mat, "front_hoop")
    both(m, [(X * 0.84, T - 0.3, zf + 5.2), (X * 0.86, T, zb + 0.4)], r, mat, "roof_rail")
    both(m, [(X * 0.86, T - 0.1, zb + 0.6), (3.8, y + 8.6, t.b + 2.0), (3.4, y + 1.0, e - 1.0)], r * 0.9, mat, "rear_brace")
    both(m, [(W, y + 8.6, zb), (3.6, y + 0.8, t.b - 1.0)], r * 0.76, mat, "rear_diagonal")
    both(m, [(F * 0.8, y + 5.0, n + 0.4), (F * 0.8, y + 2.6, n)], r, mat, "nose_tube")
    both(m, [(F * 0.8, y + 5.0, n + 0.4), (F, y, t.a + 1.6)], r * 0.7, mat, "nose_diagonal")
    for x, yy, z in ((F * 0.8, y + 2.6, n), (F * 0.8, y + 5.0, n + 0.4), (F, y, n + 3.0), (F + 0.4, y, t.a + 2.4), (W, y, zf + 0.2), (W, y, zb), (W, y + 9.0, zb), (X * 0.62, T + 0.3, zb + 0.4), (X * 0.84, T - 0.3, zf + 5.2),
                      (X, shin - 1.0, zf), (3.8, y + 8.6, t.b + 2.0), (3.4, y + 1.0, e - 1.0), (3.6, y + 0.6, t.b - 1.4)):
        across(m, x, yy, z, r * 0.9, mat)
    path(m, [(-X * 0.84, T - 0.3, zf + 5.4), (0, T - 0.1, (zf + zb) / 2 + 2.8), (X * 0.84, T - 0.3, zf + 5.4)], r * 0.7, mat, name="roof_brace")
    m.box("trim", -W, y - 0.55, zf - 0.6, W, y - 0.3, zb, {"*": ALU, "up": M.tread_plate()}, name="floor_tray", split=15)
    m.panel("trim", [(-F, y - 0.4, n + 3.0), (F, y - 0.4, n + 3.0), (W, y - 0.4, zf - 0.6), (-W, y - 0.4, zf - 0.6)], ALU, out=(0, -1, 0), name="floor_tray")
    for s in (-1, 1):
        # where the front arms, or a beam, bolt on
        for z in (t.a - 1.8, t.a + 1.8):
            tube(m, (s * F, y, z), (s * F * 0.9, y + 4.6, z), r * 0.8, mat, name="arm_post")
        m.box("trim", s * F * 0.9 - 0.6, y + 7.2, t.a - 0.8, s * F * 0.9 + 0.6, y + 7.7, t.a + 0.8, mat, name="shock_mount")
        path(m, [(s * F * 0.9, y + 4.6, t.a - 1.8), (s * F * 0.9, y + 7.2, t.a), (s * F * 0.9, y + 4.6, t.a + 1.8)], r * 0.7, mat, name="shock_tower")
        # and behind, the arms' pivots and the shocks' tops
        m.box("trim", s * (W - 0.9) - 0.9, y - 0.4, zb - 0.2, s * (W - 0.9) + 0.9, y + 1.6, zb + 1.0, mat, name="arm_bracket")
        m.box("trim", s * 4.4 - 0.7, y + 9.2, t.b + 0.2, s * 4.4 + 0.7, y + 9.8, t.b + 1.8, mat, name="shock_mount")
        tube(m, (s * 4.0, y + 8.8, t.b + 1.2), (s * 4.4, y + 9.4, t.b + 1.0), r * 0.7, mat, name="shock_brace")
        gy, gz = t.gear
        m.box("trim", s * 2.4 - 0.4, gy - 0.4, gz - 2.2 * t.way, s * 2.4 + 0.4, gy + 0.2, gz + 1.4 * t.way, mat, name="engine_mount")
        tube(m, (s * 2.4, gy - 0.2, gz), (s * 3.6, y + 0.7, gz), r * 0.7, mat, name="engine_mount")


def beach(m, t):
    """The floor off an old economy car, cut short, with a hoop and a windshield frame stood on it."""
    mat, y, W = FRAME[t.id], t.floor, t.rail
    zb, zf = t.seats[0][2] + 6.0, t.stem[1] - 0.6
    pan = coated((52, 54, 58), 0.08, ribs=2.4)
    m.box("trim", -W, y - 0.5, zf - 1.0, W, y, zb + 2.0, {"*": mat, "up": pan, "down": pan}, name="floor", split=15)
    m.box("trim", -1.5, y, t.a + 3.4, 1.5, y + 2.4, t.b - 3.4, mat, name="tunnel", split=15)
    m.panel("trim", [(-3.0, y - 0.5, t.a + 2.0), (3.0, y - 0.5, t.a + 2.0), (W, y - 0.5, zf - 1.0), (-W, y - 0.5, zf - 1.0)], mat, out=(0, -1, 0), name="floor")
    both(m, [(W - 0.4, y, zf - 1.0), (3.0, y + 0.2, t.a + 2.4), (3.0, y + 0.2, t.nose + 3.0)], 0.5, mat, "front_rail")
    m.box("trim", -2.6, y - 0.4, t.a + 1.4, 2.6, y + 3.8, t.a + 3.6, mat, name="frame_head")
    # over the back axle: horns out to the engine
    both(m, [(W - 1.0, y, zb + 1.6), (3.6, y + 0.4, t.b - 2.6), (3.2, y + 0.4, t.gear[1] + 1.0)], 0.6, mat, "frame_horn")
    m.box("trim", -4.4, y + 0.0, t.b - 4.0, 4.4, y + 1.0, t.b - 2.8, mat, name="torsion_tube")
    for s in (-1, 1):
        P.tube(m, "trim", (s * 3.0, y + 1.2, t.b - 4.2), (s * (W + 1.0), y + 1.2, t.b - 4.2), 1.0, mat, 10, "torsion_tube", "torsion")
        m.box("trim", s * 4.4 - 0.7, y + 9.0, t.b + 0.2, s * 4.4 + 0.7, y + 9.6, t.b + 1.8, mat, name="shock_mount")
        path(m, [(s * (W - 0.8), y + 1.2, t.b - 4.2), (s * 4.4, y + 9.0, t.b + 1.0), (s * 3.4, y + 1.0, t.gear[1] + 1.0)], 0.4, mat, name="shock_tower")
        m.box("trim", s * 2.7 - 0.6, y + 7.2, t.a - 0.8, s * 2.7 + 0.6, y + 7.7, t.a + 0.8, mat, name="shock_mount")
        path(m, [(s * 2.8, y + 0.4, t.a + 2.4), (s * 2.7, y + 7.2, t.a), (s * 2.8, y + 0.4, t.a - 2.6)], 0.4, mat, name="shock_tower")
    X, T = W + 0.6, t.top - 1.4
    both(m, [(X, y, zb + 1.0), (X, y + 11.0, zb + 1.0), (X * 0.8, T, zb + 1.4), (X * 0.5, T + 0.4, zb + 1.4)], 0.55, M.chrome, "roll_bar")
    across(m, X * 0.5, T + 0.4, zb + 1.4, 0.55, M.chrome, "roll_bar")
    both(m, [(X * 0.8, T - 0.6, zb + 1.6), (4.0, y + 4.2, t.b - 1.6)], 0.42, M.chrome, "roll_bar_brace")
    m.rod("trim", (-X, y + 9.8, zb + 1.0), (X * 0.8, T - 0.4, zb + 1.3), 0.36, M.chrome, "roll_bar_brace", square=False)


def sled(m, t):
    """A belly pan, a tunnel for the track, and a hoop of tube that holds the bars up."""
    mat, W, y = FRAME[t.id], t.rail, t.floor
    k = D.SKIDS[t.id]
    skin = coated((150, 153, 160), 0.05) if t.id == "sled_frame" else M.flat((52, 54, 60), 0.05)
    top = k.top + 0.9
    x = D.LINK[0] + 0.6
    e = t.tail - 1.6
    # the tunnel
    for z0, z1 in ((k.drive[0] - 3.4, k.drive[0] + 6), (k.drive[0] + 6, e - 6), (e - 6, e)):
        m.box("trim", -x, top, z0, x, top + 0.35, z1, skin, name="tunnel_top")
        for s in (-1, 1):
            low = y - 0.6 if z1 < e else y + 1.0
            m.box("trim", s * x - 0.16, low, z0, s * x + 0.16, top + 0.3, z1, M.on(skin, drilled(2.2, 0.3, (60, 62, 68))), name="tunnel_side")
    for s in (-1, 1):
        m.box("trim", s * (x + 0.5) - 0.5, y - 0.7, k.drive[0] - 2.0, s * (x + 0.5) + 0.5, y - 0.4, e - 6, skin, name="tunnel_flange")
        path(m, [(s * x, top - 1.0, e - 1.6), (s * (x - 0.2), top + 0.6, e + 1.4)], 0.4, GLOSS, name="grab_bar")
    across(m, x - 0.2, top + 0.6, e + 1.4, 0.4, GLOSS, "grab_bar")
    # the belly, and the bulkheads the skis' arms hinge on
    n = t.nose + 2.6
    m.loft("trim", [(n, [(0, y + 1.6), (1.4, y + 1.6), (1.8, y + 3.4)]), (n + 2.6, [(0, y - 0.2), (2.6, y - 0.1), (3.4, y + 3.2)]), (k.drive[0] - 3.4, [(0, y - 0.6), (3.6, y - 0.5), (W + 0.4, y + 2.6)])], mat, name="belly_pan")
    for z in (t.a - 1.8, t.a + 1.8):
        both(m, [(2.4, y + 0.2, z), (2.8, y + 6.0, z)], 0.42, mat, "bulkhead")
        across(m, 2.8, y + 6.0, z, 0.4, mat, "bulkhead")
        across(m, 2.4, y + 0.2, z, 0.4, mat, "bulkhead")
    # the hoop, from the nose up to the bars and back to the tunnel
    hy, hz = t.on_stem(-2.0)
    both(m, [(2.8, y + 6.0, t.a - 1.8), (2.2, hy, hz - 0.4), (3.0, top + 0.4, 2.0)], 0.42, mat, "steering_hoop")
    both(m, [(2.8, y + 6.0, t.a + 1.8), (W, y + 1.4, k.drive[0] - 3.2)], 0.42, mat, "side_tube")
    both(m, [(W, y + 1.4, k.drive[0] - 3.2), (2.2, hy, hz - 0.4)], 0.42, mat, "side_tube")
    across(m, 2.2, hy, hz - 0.4, 0.42, mat)
    m.box("trim", -2.9, t.gear[0] - 0.4, t.gear[1] - 7.4, 2.9, t.gear[0] - 0.05, t.gear[1] + 0.6, mat, name="engine_plate")
    for s in (-1, 1):
        m.box("trim", s * 2.8 - 0.6, y + 7.2, t.a - 0.8, s * 2.8 + 0.6, y + 7.7, t.a + 0.8, mat, name="shock_mount")
        tube(m, (s * 2.8, y + 6.0, t.a), (s * 2.8, y + 7.3, t.a), 0.5, mat, name="shock_mount")
    for s in (-1, 1):  # what the drive axle runs in
        P.tube(m, "trim", (s * (x + 0.1), k.drive[1], k.drive[0]), (s * (x + 0.5), k.drive[1], k.drive[0]), 1.2, M.steel, 10, "drive_bearing", "drivebearing")


def frame(m, t):
    {"quad": quad, "kart": kart, "sled": sled}.get(t.style, beach if t.id == "beach_buggy_frame" else cage)(m, t)


# ---------------------------------------------------------------- front suspension

def mounts(t):
    """What the front arms go by: how far out they're hinged, how high the lower ones are there, how high between the arms, and where the shocks' tops are (x, y)."""
    if t.style == "quad":
        big = t.id.startswith("utility")
        return 2.3, t.floor + 0.7, 3.3, (t.rail * 0.72, t.floor + (7.5 if big else 6.5))
    if t.style == "sled":
        return 2.9, t.floor + 0.6, 4.4, (2.8, t.floor + 7.3)
    F = {"sandrail_frame": 3.4, "beach_buggy_frame": 3.0}.get(t.id, 4.6)
    return F + 0.3, t.floor + 0.9, 3.4, (F * 0.9, t.floor + 7.6)


def knuckle(m, t, s, mat, x, lo, hi):
    """What a front wheel's hub (or a ski's spindle) turns on, with the arm the tie rod pulls."""
    y, z = t.rf, t.a
    if t.style == "sled":
        m.rod("trim", (s * x, hi + 0.6, z + 0.4), (s * (t.track - 0.2), y - 0.2, z - 0.4), (0.75, 0.6), mat, "spindle")
        m.box("trim", s * t.track - 0.55, y - 0.5, z - 0.9, s * t.track + 0.55, y + 0.6, z + 0.9, mat, name="ski_leg")
        m.box("trim", s * x - 0.3, hi + 0.4, z + 0.2, s * x + 0.3, hi + 0.8, z + 2.6, mat, name="steering_arm")
        return
    m.box("trim", s * x - 0.45, lo - 0.3, z - 0.6, s * x + 0.45, hi + 0.3, z + 0.6, mat, name="knuckle")
    P.tube(m, "trim", (s * x, y, z), (s * (t.track - t.front.w * 0.24), y, z), 0.7, M.steel, 8, "hub_spindle")
    m.box("trim", s * x - 0.3, y - 0.4, z, s * x + 0.3, y + 0.2, z + 2.2, mat, name="steering_arm")


def outer(t):
    """The outer ends of the arms: how far out, how high the lower one's is, and the upper one's."""
    if t.style == "sled":
        return t.track - 1.5, 5.0, 8.2
    return t.track - t.front.w / 2 - 0.9, t.rf - 1.5, t.rf + 1.8


def arms(mat, coil, body=None, thick=0.36, fat=0.95, reservoir=False, up=0.0, plate=False):
    def f(m, t):
        xi, yl, gap, (sx, sy) = mounts(t)
        xo, lo, hi = outer(t)
        for s in (-1, 1):
            for y0, y1, w in ((yl, lo, 1.8), (yl + gap, hi, 1.5)):
                for q in (-1, 1):
                    tube(m, (s * xi, y0, t.a + q * w), (s * (xo - 0.2), y1, t.a + q * 0.25), thick, mat, name="control_arm")
                    P.tube(m, "trim", (s * xi, y0, t.a + q * w - 0.4), (s * xi, y0, t.a + q * w + 0.4), 0.5, BLACK, 8, "arm_bushing", "armbush")
                k = 0.45
                tube(m, (s * (xi + (xo - xi) * k), y0 + (y1 - y0) * k, t.a - w * (1 - k)), (s * (xi + (xo - xi) * k), y0 + (y1 - y0) * k, t.a + w * (1 - k)), thick * 0.8, mat, name="control_arm")
                m.box("trim", s * xo - 0.4, y1 - 0.4, t.a - 0.4, s * xo + 0.4, y1 + 0.4, t.a + 0.4, M.steel, name="ball_joint", share="balljoint")
            if plate:
                a, b = 0.12, 0.62
                pt = lambda u, q: (s * (xi + (xo - xi) * u), yl + (lo - yl) * u - thick, t.a + q * 1.8 * (1 - u))
                m.panel("trim", [pt(a, -1), pt(a, 1), pt(b, 1), pt(b, -1)], ALU, out=(0, -1, 0), name="arm_guard")
            knuckle(m, t, s, mat if t.style == "sled" else IRON, xo, lo, hi)
            q = 0.66
            foot = (s * (xi + (xo - xi) * q), yl + (lo - yl) * q + 0.4, t.a)
            top = (s * sx, sy + up, t.a)
            spring(m, foot, top, fat, coil, 7, 0.32, body=body or BLACK)
            if reservoir:
                P.tube(m, "trim", (s * (sx + 0.9), sy - 2.6, t.a + 1.4), (s * (sx + 0.9), sy + 0.4, t.a + 1.4), 0.6, body or GOLD, 8, "shock_reservoir")
                tube(m, (s * (sx + 0.9), sy + 0.2, t.a + 1.2), (s * sx, sy - 0.2, t.a + 0.2), 0.14, BLACK, name="shock_hose")
    return f


def beam(m, t):
    """Two tubes across the front with torsion leaves in them, and an arm trailing off each end: off an old economy car."""
    y = t.rf + 0.2
    x = t.track - t.front.w / 2 - 1.8
    z = t.a - 2.6
    for q in (-1.5, 1.5):
        across(m, x, y + q, z, 0.75, GLOSS, "beam_tube")
    for s in (-1, 1):
        m.box("trim", s * 2.6 - 0.35, y - 2.4, z - 0.9, s * 2.6 + 0.35, y + 2.4, z + 0.9, GLOSS, name="beam_web")
        m.box("trim", s * x - 0.4, y - 2.2, z - 0.9, s * x + 0.4, y + 3.2, z + 0.9, GLOSS, name="beam_tower")
        for q in (-1.5, 1.5):
            m.rod("trim", (s * (x + 0.7), y + q, z), (s * (x + 0.7), y + q - 0.2, t.a), (0.55, 0.3), IRON, "trailing_arm")
        knuckle(m, t, s, IRON, x + 0.9, y - 1.7, y + 1.4)
        spring(m, (s * (x + 0.6), y - 1.2, t.a - 0.2), (s * (x + 0.1), y + 3.6, z + 0.2), 0.6, WHITE, 6, 0.3, body=RED)
        tube(m, (s * 2.6, y - 1.0, z + 0.6), (s * 2.6, t.floor + 0.6, t.a + 1.8), 0.4, GLOSS, name="beam_mount")


def spindles(mat, race):
    def f(m, t):
        """No springs at all: a pin in each yoke, and the stub axle on it."""
        x = t.track - t.front.w / 2 - 1.6
        for s in (-1, 1):
            m.box("trim", s * x - 0.4, t.rf - 0.92, t.a - 0.5, s * x + 0.5, t.rf + 0.92, t.a + 0.5, mat, name="spindle")
            P.tube(m, "trim", (s * x, t.rf - 1.7, t.a), (s * x, t.rf + 1.8, t.a), 0.26, M.steel, 8, "king_pin")
            P.tube(m, "trim", (s * (x + 0.4), t.rf, t.a), (s * (t.track + t.front.w * 0.2), t.rf, t.a), 0.42, M.steel, 8, "stub_axle")
            m.box("trim", s * x - 0.3, t.rf - 0.75, t.a, s * x + 0.3, t.rf - 0.4, t.a + 2.3, mat, name="steering_arm")
            if race:
                for q in (-1, 1):  # shims, for what the track's like today
                    P.tube(m, "trim", (s * x, t.rf + q * 1.42, t.a), (s * x, t.rf + q * 1.6, t.a), 0.5, GOLD, 8, "camber_shim", "camber")
    return f


# ---------------------------------------------------------------- rear suspension

def axle_tube(m, t, mat, x=None, r=0.62):
    x = t.rtrack - t.rear.w * 0.24 if x is None else x
    P.tube(m, "trim", (-x, t.rr, t.b), (x, t.rr, t.b), r, mat, 10, "rear_axle")


def swing(mat, coil, body, brace=False, long=0.0):
    """A quad's: one arm, one shock, and a solid axle through a carrier on the end of it."""
    def f(m, t):
        y, z = pivot(t)
        W = 1.9
        for s in (-1, 1):
            m.rod("trim", (s * (W + 0.3), y, z), (s * W, t.rr + 0.2, t.b - 0.6), (0.85, 0.42), mat, "swingarm")
            if brace:
                tube(m, (s * (W + 0.2), y + 1.4, z + 0.8), (s * W, t.rr + 1.4, t.b - 0.8), 0.32, mat, name="swingarm_brace")
        m.box("trim", -W - 0.2, y - 0.6, z + 1.0, W + 0.2, y + 0.6, z + 1.9, mat, name="swingarm")
        P.tube(m, "trim", (-W - 0.7, t.rr, t.b), (W + 0.7, t.rr, t.b), 1.35, mat, 12, "axle_carrier")
        for s in (-1, 1):
            P.tube(m, "trim", (s * (W + 0.7), t.rr, t.b), (s * (W + 1.0), t.rr, t.b), 1.0, M.steel, 10, "axle_bearing", "axbearing")
        axle_tube(m, t, M.steel)
        for s in (-1, 1):
            P.tube(m, "trim", (s * (t.rtrack - t.rear.w * 0.42), t.rr, t.b), (s * (t.rtrack - t.rear.w * 0.3), t.rr, t.b), 1.15, IRON, 8, "wheel_hub", "whub")
        top = (0, t.pan(t.s0 + 6.0) - 1.4, z - 0.2)
        spring(m, (0, t.rr + 1.4 + long * 0.2, t.b - 1.9), top, 1.1, coil, 8, 0.42, body=body)
        if brace:
            P.tube(m, "trim", (1.9, top[1] - 2.2, top[2]), (1.9, top[1] - 0.2, top[2] + 1.0), 0.62, body, 8, "shock_reservoir")
    return f


def rear_top(t):
    """Where a rear shock's top goes each side: x, y, z."""
    if t.style == "quad":
        return t.rail * 0.9, t.pan(t.s1) - 1.4, t.b - 0.4
    return 4.4, t.floor + (9.4 if t.id != "beach_buggy_frame" else 9.0), t.b + 1.0


def cv(m, t, s, x0, y0):
    """A half shaft, with its boots."""
    x1 = t.rtrack - t.rear.w * 0.34
    tube(m, (s * x0, y0, t.b), (s * x1, t.rr, t.b), 0.42, M.steel, name="half_shaft")
    for q in (0.08, 0.86):
        m.rod("trim", (s * (x0 + (x1 - x0) * q), y0 + (t.rr - y0) * q, t.b), (s * (x0 + (x1 - x0) * (q + 0.2)), y0 + (t.rr - y0) * (q + 0.2), t.b), 0.85, BOOT, "cv_boot", square=False)
    P.tube(m, "trim", (s * (x1 - 0.2), t.rr, t.b), (s * (x1 + 0.4), t.rr, t.b), 1.3, IRON, 8, "wheel_hub", "whubb")


def diff_y(t):
    return t.gear[0] + 1.6 if t.turned else t.rr + 0.3


def diff(m, t, mat):
    """The lump in the middle that both half shafts come out of (with a transaxle, that's the gearbox itself)."""
    y = diff_y(t)
    P.tube(m, "trim", (-1.7, y, t.b), (1.7, y, t.b), 1.5, mat, 12, "differential")
    for s in (-1, 1):
        P.tube(m, "trim", (s * 1.7, y, t.b), (s * 2.1, y, t.b), 0.95, M.steel, 10, "diff_flange", "diffflange")


def independent(mat, coil, body, fat=1.0):
    """Two arms each side, and a half shaft between them."""
    def f(m, t):
        y0 = diff_y(t)
        diff(m, t, IRON)
        xo = t.rtrack - t.rear.w / 2 - 0.8
        for s in (-1, 1):
            cv(m, t, s, 2.0, y0)
            for yi, yo, w in ((t.floor + 0.8, t.rr - 1.7, 2.6), (t.floor + 4.0, t.rr + 1.9, 2.2)):
                for q in (-1, 1):
                    tube(m, (s * 2.6, yi, t.b + q * w), (s * xo, yo, t.b + q * 0.5), 0.4, mat, name="control_arm")
            m.box("trim", s * xo - 0.4, t.rr - 2.0, t.b - 0.9, s * xo + 0.4, t.rr + 2.2, t.b + 0.9, IRON, name="knuckle")
            x, y, z = rear_top(t)
            spring(m, (s * (2.6 + (xo - 2.6) * 0.62), t.rr + 0.9, t.b + 1.3 if t.style == "quad" else t.b + 1.0), (s * x, y, z + (0.8 if t.style == "quad" else 0)), fat, coil, 8, 0.36, body=body)
        for q in (-1, 1):
            across(m, 2.6, t.floor + 0.8, t.b + q * 2.6, 0.36, mat)
    return f


def trailing(mat, coil, body, long=False):
    """An arm each side, hinged ahead of the wheel: a buggy's."""
    def f(m, t):
        y0 = diff_y(t)
        zp = t.seats[0][2] + (6.0 if t.id != "beach_buggy_frame" else 9.4)
        yp = t.floor + (1.1 if t.id != "beach_buggy_frame" else 1.2)
        xo = t.rtrack - t.rear.w / 2 - 1.0
        if not t.turned:
            diff(m, t, IRON)
        for s in (-1, 1):
            cv(m, t, s, 2.0, y0)
            xi = min(t.rail - 0.4, xo - 0.6)
            m.rod("trim", (s * xi, yp, zp), (s * xo, t.rr, t.b - 0.4), (0.9, 0.5), mat, "trailing_arm")
            tube(m, (s * (xi - 2.2), yp, zp), (s * (xo - 0.4), t.rr - 0.5, t.b - 1.4), 0.42, mat, name="trailing_arm")
            m.panel("trim", [(s * (xi - 0.2), yp + 0.4, zp + 0.4), (s * (xi - 1.9), yp + 0.3, zp + 0.8), (s * (xo - 0.6), t.rr + 0.2, t.b - 2.0)], mat, out=(0, 1, 0), name="trailing_arm")
            m.box("trim", s * xo - 0.45, t.rr - 1.4, t.b - 1.5, s * xo + 0.45, t.rr + 1.4, t.b + 1.0, mat, name="hub_carrier")
            x, y, z = rear_top(t)
            foot = (s * (xo - 0.4), t.rr + 1.2, t.b - 1.0)
            spring(m, foot, (s * x, y, z), 1.0, coil, 9 if long else 7, 0.36, body=body)
            if long:  # a bypass shock beside it, with its tubes out in the open
                a, b = np.array((s * (xo - 0.4), t.rr + 1.0, t.b + 0.8)), np.array((s * (x + 0.2), y, z + 1.8))
                m.rod("trim", a, b, 0.3, M.chrome, "bypass_rod", square=False)
                m.rod("trim", a + (b - a) * 0.42, b, 0.72, GOLD, "bypass_shock", square=False)
                for q in (-1, 1):
                    m.rod("trim", a + (b - a) * 0.5 + (0, 0, 0.75 * q), a + (b - a) * 0.9 + (0, 0, 0.75 * q), 0.16, GOLD, "bypass_tube")
    return f


def live(mat, carriers):
    """A kart's: a bar through two bearings."""
    def f(m, t):
        axle_tube(m, t, mat, r=0.5)
        for s in (-1, 1):
            P.tube(m, "trim", (s * (t.rail - 0.6), t.rr, t.b), (s * (t.rail + 0.6), t.rr, t.b), 1.0, carriers, 10, "axle_bearing", "karb")
            P.tube(m, "trim", (s * (t.rtrack - t.rear.w * 0.5), t.rr, t.b), (s * (t.rtrack - t.rear.w * 0.1), t.rr, t.b), 0.85, carriers, 8, "wheel_hub", "khub")
            bolt(m, s * t.rail, t.rr + 1.1, t.b, 1, 0.3)
    return f


# ---------------------------------------------------------------- steering

def ends(t):
    """Where the tie rods end, on the wheels: x, y, z."""
    if t.style == "sled":
        xo, _, hi = outer(t)
        return xo, hi + 0.6, t.a + 2.4
    if t.style == "kart":
        return t.track - t.front.w / 2 - 1.6, t.rf - 0.55, t.a + 2.1
    return outer(t)[0], t.rf - 0.1, t.a + 2.0


def stem(mat, rod, motor=False, quick=False):
    """The post the bars or the wheel are on, down to a pair of tie rods."""
    def f(m, t):
        x0 = 0 if t.seats is None else t.seats[0][0]
        xe, ye, ze = ends(t)
        top = np.array((x0, *t.on_stem(-0.3)))
        if t.astride:
            zf = ze + 0.6
            foot = np.array((0, ye + 0.5, *[t.on_stem(-(t.stem[0] - ye) / t.cos)[1]]))
        else:
            foot = np.array((x0 * 0.5, max(ye + 0.8, t.floor + 1.2), ze + 1.6))
        tube(m, foot, top, 0.44, mat, name="steering_stem")
        if t.astride:
            with m.placed((t.rake, 0, 0), (0, 0, 0), (0, *t.stem)):
                m.box("trim", -1.9, -0.9, -0.5, 1.9, 0.5, 1.5, mat, name="bar_mount")
        P.tube(m, "trim", tuple(foot - (0, 0.4, 0)), tuple(foot + (0, 0.5, 0)), 0.75, IRON, 8, "stem_bearing")
        rack = not t.astride and t.style != "kart"
        if rack:
            P.tube(m, "trim", (-2.8, foot[1], foot[2]), (2.8, foot[1], foot[2]), 0.62, mat, 10, "steering_rack")
            for s in (-1, 1):
                m.rod("trim", (s * 2.8, foot[1], foot[2]), (s * 4.0, foot[1], foot[2]), 0.7, BOOT, "rack_boot", square=False)
        else:
            m.box("trim", foot[0] - 0.9, foot[1] - 0.35, foot[2] - 1.5, foot[0] + 0.9, foot[1] + 0.1, foot[2] + 0.2, mat, name="pitman_arm")
        for s in (-1, 1):
            a = np.array((s * 3.6, foot[1], foot[2])) if rack else np.array((foot[0] + s * 0.7, foot[1] - 0.1, foot[2] - 1.2))
            b = np.array((s * xe, ye, ze))
            tube(m, a, b, 0.24, rod, name="tie_rod")
            for p in (a, b):
                m.box("trim", *(p - 0.36), *(p + 0.36), M.steel, name="rod_end", share="rodend")
        if motor:
            q = foot + (top - foot) * 0.42
            with m.placed((0, 0, 0), (0, 0, 0), tuple(q)):
                P.tube(m, "trim", (0.3, 0, 0), (3.0, 0, 0), 0.95, BLACK, 10, "steering_motor")
                m.box("trim", -0.9, -0.9, -0.9, 0.9, 0.9, 0.9, ALU, name="steering_gearbox")
        if quick:
            P.tube(m, "trim", tuple(foot + (top - foot) * 0.94), tuple(top), 0.8, rod, 8, "quick_release")
    return f


# ---------------------------------------------------------------- where feet go

def feet(t):
    """How far out a peg is, how high, and how far back."""
    if t.style == "quad":
        return t.rail + 1.0, t.floor + 0.6, t.hips[0][2] - 4.4
    if t.style == "sled":
        return D.LINK[0] + 1.2, t.floor - 0.3, 0.0
    return None


def pegs_nerf(m, t):
    """Pegs with teeth, and a net each side between the wheels to catch a foot that slips."""
    x, y, z = feet(t)
    a, b = t.a + t.rf + 1.2, t.b - t.rr - 0.8
    X = t.track + t.front.w * 0.3
    for s in (-1, 1):
        m.box("trim", *sorted((s * (x - 0.6), s * (x + 2.8)))[:1], y, z - 0.9, max(s * (x - 0.6), s * (x + 2.8)), y + 0.4, z + 0.9, TREAD, name="foot_peg")
        path(m, [(s * t.rail, y - 0.2, a + 0.6), (s * (X - 1.4), y - 0.2, a), (s * X, y + 0.2, a + 1.8), (s * X, y + 0.2, b - 1.6), (s * (X - 1.2), y - 0.2, b), (s * t.rail, y - 0.2, b - 0.4)], 0.36, ALU, name="nerf_bar")
        m.panel("trim", [(s * (t.rail + 0.6), y - 0.1, a + 0.8), (s * (X - 0.4), y + 0.1, a + 1.4), (s * (X - 0.4), y + 0.1, b - 1.4), (s * (t.rail + 0.6), y - 0.1, b - 0.6)], M.mesh((16, 16, 18), (52, 54, 58), 0.9), out=(0, 1, 0), name="nerf_net", cut=net)
        levers(m, t, s, x, y, z)


def net(F):
    """Only the strings of it."""
    return (np.mod(F.a, 1.0) < 0.26) | (np.mod(F.b, 1.0) < 0.26)


def levers(m, t, s, x, y, z):
    """The shifter on the left, and the brake on the right."""
    m.rod("trim", (s * (t.rail + 0.5), y + 0.6, z - 1.0), (s * (x + 1.0), y + 1.0, z - 4.0), (0.24, 0.4), M.steel, "foot_lever")
    m.box("trim", s * (x + 1.2) - 0.9, y + 0.8, z - 4.5, s * (x + 1.2) + 0.9, y + 1.3, z - 3.7, RUBBER, name="lever_pad")


def pegs_boards(m, t):
    """Something wide to stand on, on both sides."""
    x, y, z = feet(t)
    plate = {"*": BLACK, "up": M.tread_plate((74, 76, 82)), "down": BLACK}
    if t.style == "quad":
        a, b = t.a + t.rf + 0.8, t.b - t.rr - 0.4
        for s in (-1, 1):
            p, q = sorted((s * (t.rail + 0.4), s * (t.track + 1.6)))
            m.box("trim", p, y - 0.4, a + 1.4, q, y, b, plate, name="footwell")
            m.panel("trim", [(p, y - 0.2, a + 1.4), (q, y - 0.2, a + 1.4), (q, y + 3.4, a - 0.8), (p, y + 3.4, a - 0.8)], BLACK, out=(0, 0.4, 1), name="footwell")
            m.panel("trim", [(p, y - 0.2, b), (q, y - 0.2, b), (q, y + 3.0, b + 1.4), (p, y + 3.0, b + 1.4)], BLACK, out=(0, 0.4, -1), name="footwell")
            for i in range(4):
                m.box("trim", p + 0.5, y, a + 2.4 + i * (b - a - 3.0) / 4, q - 0.5, y + 0.35, a + 2.9 + i * (b - a - 3.0) / 4, RUBBER, name="footwell_rib", share="rib%s" % t.id)
            levers(m, t, s, x, y + 0.2, z)
        return
    k = D.SKIDS[t.id]
    e = t.tail - 5.0
    for s in (-1, 1):
        p, q = sorted((s * (D.LINK[0] + 0.9), s * (D.LINK[0] + 4.6)))
        m.box("trim", p, y - 0.4, -5.4, q, y, e, {"*": ALU, "up": M.tread_plate()}, name="running_board", split=15)
        m.box("trim", (q if s > 0 else p) - 0.25, y - 0.5, -5.4, (q if s > 0 else p) + 0.25, y + 0.5, e, ALU, name="board_edge", split=15)
        m.panel("trim", [(p, y, -5.2), (q, y, -5.2), (q, y + 3.6, -7.0), (p, y + 3.6, -7.0)], RUBBER, out=(0, 0.4, 1), name="toe_hold")


def pegs_grip(m, t):
    """Open boards with teeth, so that snow drops through."""
    x, y, z = feet(t)
    if t.style == "quad":
        for s in (-1, 1):
            p, q = sorted((s * (x - 0.6), s * (x + 3.4)))
            m.box("trim", p, y, z - 1.1, q, y + 0.35, z + 1.1, TREAD, name="foot_peg")
            for i in range(4):
                for w in (-1, 1):
                    m.box("trim", p + 0.5 + i, y + 0.3, z + w * 0.9 - 0.12, p + 0.8 + i, y + 0.75, z + w * 0.9 + 0.12, M.steel, name="peg_tooth", share="tooth")
            tube(m, (s * x, y, z + 0.8), (s * (t.rail - 0.1), y - 0.4, z + 2.4), 0.3, IRON, name="peg_stay")
            m.panel("trim", [(s * (t.rail + 0.5), y + 0.6, z + 1.4), (s * (t.rail + 0.5), y + 5.4, z + 2.4), (s * (t.rail + 0.6), y + 4.8, z + 5.2), (s * (t.rail + 0.6), y + 0.8, z + 4.4)], ALU, out=(s, 0, 0), name="heel_guard")
            levers(m, t, s, x, y, z)
        return
    e = t.tail - 5.0
    for s in (-1, 1):
        a, b = D.LINK[0] + 0.9, D.LINK[0] + 4.4
        for q in (a + 0.2, b):
            m.rod("trim", (s * q, y - 0.2, -5.4), (s * q, y - 0.2, e), (0.34, 0.24), GOLD, "running_board")
        n = 11
        for i in range(n):
            zz = -5.0 + (e + 4.4) * i / (n - 1)
            m.box("trim", min(s * a, s * b), y - 0.35, zz - 0.2, max(s * a, s * b), y + 0.1, zz + 0.2, GOLD, name="board_tooth", share="btooth")
        path(m, [(s * a, y + 2.4, -7.0), (s * b, y + 2.4, -6.6), (s * b, y - 0.1, -5.2)], 0.3, GOLD, name="toe_hold")


def pegs_pedals(m, t):
    """One to go and one to stop."""
    y = t.floor + (0.6 if t.style == "kart" else 0.6)
    race = t.style == "kart"
    for x0, *_ in t.seats[:1]:
        zz = t.hips[0][2] - 12.0
        zz = max(zz, t.a - (1.6 if race else -3.0))
        for s, c in ((-1, RED), (1, ALU)):
            x = x0 * (0.4 if race else 1.0) + s * (1.9 if race else 1.5)
            m.rod("trim", (x, y, zz + 0.6), (x, y + 3.8, zz - 0.6), 0.26, c, "pedal_arm")
            m.box("trim", x - 0.8, y + 2.6, zz - 0.5, x + 0.8, y + 4.6, zz - 0.1, {"*": c, "south": TREAD}, rot=(-16, 0, 0), name="pedal")
            P.tube(m, "trim", (x - 0.5, y + 0.2, zz + 0.5), (x + 0.5, y + 0.2, zz + 0.5), 0.36, M.steel, 8, "pedal_pivot", "pedalpivot")
        tube(m, (x0 * (0.4 if race else 1.0) - (1.9 if race else 1.5), y + 1.4, zz + 0.2), (t.gx * 0.5 - 2.0, y + 0.6, zz + 6.0), 0.14, M.steel, name="brake_rod")


def pegs_race_pedals(m, t):
    """The same, drilled, with a heel plate and a dead pedal."""
    pegs_pedals(m, t)
    x0 = t.seats[0][0] * (0.4 if t.style == "kart" else 1.0)
    zz = max(t.hips[0][2] - 12.0, t.a - (1.6 if t.style == "kart" else -3.0))
    y = t.floor + 0.4
    m.box("trim", x0 - 2.9, y, zz + 1.4, x0 + 2.9, y + 0.25, zz + 4.0, TREAD, name="heel_plate")
    m.box("trim", x0 - 3.9, y + 0.6, zz - 0.4, x0 - 2.9, y + 4.4, zz, {"*": GOLD, "south": M.on(GOLD, drilled(0.9, 0.24))}, rot=(-16, 0, 0), name="dead_pedal")


# ---------------------------------------------------------------- bumpers and guards

def guard_tube(m, t):
    """A loop of tube at each end."""
    r = 0.42
    if t.style == "quad":
        y, z = t.floor + 1.0, t.nose
        path(m, [(-2.0, y + 1.6, z + 3.6), (-2.2, y, z + 1.0), (-2.6, y + 3.4, z), (-2.2, y + 6.6, z + 1.0), (2.2, y + 6.6, z + 1.0), (2.6, y + 3.4, z), (2.2, y, z + 1.0), (2.0, y + 1.6, z + 3.6)], r, ALU, name="bumper")
        across(m, 2.6, y + 3.4, z, r * 0.9, ALU, "bumper")
        w = t.rail * 0.7
        path(m, [(-w, t.pan(t.s1) - 1.2, t.s1 - 0.8), (-w - 0.4, t.pan(t.s1) - 1.2, t.tail - 1.6), (w + 0.4, t.pan(t.s1) - 1.2, t.tail - 1.6), (w, t.pan(t.s1) - 1.2, t.s1 - 0.8)], r, ALU, name="grab_bar")
    elif t.style == "kart":
        y, z = t.floor + 0.5, t.nose + 0.6
        F = 3.0 if t.gx else 3.4
        path(m, [(-F, y, z + 2.8), (-F - 0.8, y + 0.4, z + 0.6), (-F, y + 0.6, z), (F, y + 0.6, z), (F + 0.8, y + 0.4, z + 0.6), (F, y, z + 2.8)], r, M.chrome, name="bumper")
        path(m, [(-F, y + 0.4, z + 1.8), (-F + 0.4, y + 2.8, z + 1.0), (F - 0.4, y + 2.8, z + 1.0), (F, y + 0.4, z + 1.8)], r * 0.9, M.chrome, name="bumper")
        e, X = t.tail - 0.4, t.rail
        path(m, [(-X, y + 0.6, t.b + 1.0), (-X - 1.6, y + 1.2, e), (X + 1.6, y + 1.2, e), (X, y + 0.6, t.b + 1.0)], r, M.chrome, name="bumper")
        for s in (-1, 1):
            m.rod("trim", (s * (t.rail - 0.2), y + 0.2, t.a + 6.4), (s * (t.track + 0.8), y + 0.6, t.a + 7.4), r, M.chrome, "side_bumper", square=False)
            path(m, [(s * (t.track + 0.8), y + 0.6, t.a + 7.4), (s * (t.track + 1.0), y + 0.6, t.b - t.rr - 2.2), (s * (t.rail - 0.2), y + 0.2, t.b - t.rr - 1.4)], r, M.chrome, name="side_bumper")
    elif t.style == "buggy":
        y, z = t.floor + 1.0, t.nose - 0.2
        F = 3.2 if t.id == "sandrail_frame" else 4.4
        path(m, [(-F, y + 1.6, z + 2.4), (-F - 0.8, y + 1.8, z), (F + 0.8, y + 1.8, z), (F, y + 1.6, z + 2.4)], 0.5, M.chrome, name="bumper")
        path(m, [(-F, y + 4.4, z + 2.4), (-F + 0.6, y + 5.0, z + 0.2), (F - 0.6, y + 5.0, z + 0.2), (F, y + 4.4, z + 2.4)], 0.5, M.chrome, name="bumper")
        for s in (-1, 1):
            tube(m, (s * 2.2, y + 1.8, z), (s * 2.0, y + 5.0, z + 0.2), 0.36, M.chrome, name="bumper")
        e = t.tail
        path(m, [(-3.2, y + 0.6, e - 3.4), (-5.4, y + 1.2, e), (5.4, y + 1.2, e), (3.2, y + 0.6, e - 3.4)], 0.5, M.chrome, name="bumper")
        path(m, [(-5.0, y + 1.3, e), (-4.4, y + 6.0, e - 0.2), (4.4, y + 6.0, e - 0.2), (5.0, y + 1.3, e)], 0.42, M.chrome, name="bumper")
    else:
        y, z = t.floor + 1.0, t.nose
        path(m, [(-1.8, y + 1.0, z + 3.6), (-2.6, y + 1.6, z + 0.2), (2.6, y + 1.6, z + 0.2), (1.8, y + 1.0, z + 3.6)], r, ALU, name="bumper")
        path(m, [(-2.4, y + 1.6, z + 0.4), (-2.0, y + 5.0, z + 1.0), (2.0, y + 5.0, z + 1.0), (2.4, y + 1.6, z + 0.4)], r * 0.9, ALU, name="bumper")


def guard_brush(m, t):
    """Heavy square bars, with a grille between them, for going through things."""
    y = t.floor + 0.6
    W = {"quad": t.rail + 2.2, "buggy": 5.4, "sled": 3.4}[t.style]
    H = {"quad": 8.6, "buggy": 8.4, "sled": 6.0}[t.style]
    z = t.nose - 0.4
    for s in (-1, 1):
        for x in (W, W * 0.42):
            path(m, [(s * x * 0.7, y + 0.2, z + 3.4), (s * x, y + 0.6, z + 0.6), (s * x, y + H * 0.62, z), (s * x * 0.94, y + H, z + 1.6)], 0.5, GLOSS, name="brush_guard")
    for h, dz in ((0.12, 0.5), (0.4, 0.2), (0.66, 0.1), (0.98, 1.4)):
        across(m, W, y + H * h, z + dz, 0.42, GLOSS, "brush_guard")
    m.panel("trim", [(-W * 0.9, y + H * 0.14, z + 0.6), (W * 0.9, y + H * 0.14, z + 0.6), (W * 0.9, y + H * 0.62, z + 0.3), (-W * 0.9, y + H * 0.62, z + 0.3)], M.mesh((16, 16, 18), (70, 72, 78), 1.2), out=(0, 0, -1), name="brush_mesh", cut=lambda F: (np.mod(F.a, 1.4) < 0.3) | (np.mod(F.b, 1.4) < 0.3))
    m.box("trim", -1.3, y + 1.0, z - 0.3, 1.3, y + 2.4, z + 0.3, M.steel, name="hook_plate")


def guard_skid(m, t):
    """Aluminum all the way along underneath, turned up at the front."""
    y = t.floor - 0.35
    plate = {"*": ALU, "down": M.on(ALU, drilled(2.4, 0.4, (60, 62, 68))), "north": M.on(ALU, drilled(2.4, 0.4, (60, 62, 68)))}
    W = {"quad": t.rail + 0.6, "kart": t.rail, "buggy": t.rail - 1.4, "sled": t.rail - 0.6}[t.style]
    z0, z1 = t.a - 1.4, {"quad": t.b - t.rr, "kart": 0.8, "buggy": t.b - 2.0, "sled": -4.6}[t.style]
    m.box("trim", -W, y - 0.25, z0 + 1.6, W, y, z1, plate, name="skid_plate", split=15)
    h = {"quad": 4.0, "kart": 1.4, "buggy": 4.0, "sled": 2.4}[t.style]
    w = W * (0.6 if t.style != "kart" else 0.8)
    m.panel("trim", [(-W, y - 0.1, z0 + 1.7), (W, y - 0.1, z0 + 1.7), (w, y + h, t.nose + 1.0), (-w, y + h, t.nose + 1.0)], M.on(ALU, drilled(2.4, 0.4, (60, 62, 68))), out=(0, -0.6, -1), name="skid_plate")
    for s in (-1, 1):
        for q in (0.15, 0.5, 0.85):
            bolt(m, s * (W - 0.5), y + 0.05, z0 + 1.6 + (z1 - z0 - 1.6) * q, 1, 0.3)


# ---------------------------------------------------------------- power to the axle: from the gearbox's side

def to(t):
    """Where the final drive ends: x, y, z, and how big its sprocket is."""
    x, y, z = t.out
    if t.style == "sled":
        k = D.SKIDS[t.id]
        return -D.LINK[0] - 1.5, k.drive[1], k.drive[0], 1.5
    if t.style == "quad":
        return -3.2, t.rr, t.b, 2.1
    if t.style == "kart":
        return x, t.rr, t.b, 1.9
    return x, diff_y(t), t.b, 2.0


def run(m, t, mat, r=0.28, wide=0.3, guard=None):
    """A chain, round both sprockets."""
    x0, y0, z0 = t.out
    x1, y1, z1, b = to(t)
    a = 0.95
    d = math.hypot(z1 - z0, y1 - y0)
    along = math.atan2(y1 - y0, z1 - z0)
    P.tube(m, "trim", (x0 - 0.2, y0, z0), (x0 + 0.2, y0, z0), a, M.steel, 10, "front_sprocket")
    if d > b + a * 0.4:
        for s in (-1, 1):
            q = along + s * (math.pi / 2 + math.asin(max(-1.0, min(1.0, (b - a) / d))))
            n = (math.sin(q), math.cos(q))
            m.rod("trim", (x0, y0 + a * n[0], z0 + a * n[1]), (x1, y1 + b * n[0], z1 + b * n[1]), (r, wide), mat, "chain")
    m.ring("trim", (x1, y1, z1), b - r, b + r, wide, 12, mat, 0, "chain", "chainring%s%s" % (t.id, r))
    if guard is not None:
        s = -1 if x1 < 0 else 1
        lo, hi = min(z0, z1), max(z0, z1)
        m.box("trim", x1 + s * 0.5 - 0.12, max(y0, y1) + 0.9, lo - 0.6, x1 + s * 0.5 + 0.12, max(y0, y1) + 2.2, hi + 0.4, guard, name="chain_guard")


def shaft(m, t, front=False):
    """No chain to oil: a shaft down a tube, with bevel gears on the end. Or one to each end."""
    y = t.floor + 0.9 if t.style == "quad" else t.gear[0] + 1.2
    gz = t.gear[1]
    case = coated((142, 146, 152), 0.06)
    by = t.rr if t.style == "quad" else diff_y(t)
    z0 = gz + 1.4 * t.way
    m.rod("trim", (-0.4, y + 0.8, z0), (-0.4, by, t.b - 1.2), 0.62, case, "drive_shaft", square=False)
    P.lathe(m, "trim", (0, by, t.b), [(-2.6, 0.9), (-1.2, 1.7), (1.0, 1.9), (1.8, 1.2)], 10, case, "final_drive")
    P.tube(m, "trim", (-2.2, by, t.b), (2.2, by, t.b), 1.25, case, 10, "final_drive")
    if front:
        m.rod("trim", (0.6, y + 0.8, gz - 1.0), (0.6, t.floor + 1.8, t.a + 1.6), 0.36, M.steel, "front_shaft", square=False)
        for z in (gz - 1.4, t.a + 2.4):
            P.tube(m, "trim", (0.6, y + 0.6 if z > t.a + 3 else t.floor + 1.8, z - 0.4), (0.6, y + 0.6 if z > t.a + 3 else t.floor + 1.8, z + 0.4), 0.7, IRON, 8, "u_joint")
        P.tube(m, "trim", (-1.5, t.floor + 1.8, t.a), (1.5, t.floor + 1.8, t.a), 1.4, case, 10, "front_diff")
        for s in (-1, 1):
            x1 = t.track - t.front.w * 0.34
            tube(m, (s * 1.5, t.floor + 1.8, t.a), (s * x1, t.rf, t.a), 0.36, M.steel, name="half_shaft")
            for q in (0.1, 0.8):
                a, b = np.array((s * 1.5, t.floor + 1.8, t.a)), np.array((s * x1, t.rf, t.a))
                m.rod("trim", a + (b - a) * q, a + (b - a) * (q + 0.18), 0.72, BOOT, "cv_boot", square=False)


def chaincase(m, t, mat, belt=False):
    """A sled's: down the left side, from the clutch to the axle that turns the track."""
    x0, y0, z0 = t.out
    x1, y1, z1, _ = to(t)
    x = x1 - 0.2
    if belt:
        for (y, z, r) in ((y0, z0, 1.3), (y1, z1, 1.9)):
            P.tube(m, "trim", (x - 0.8, y, z), (x + 0.5, y, z), r, M.on(ALU, drilled(0.9, 0.24)), 14, "belt_pulley")
        for s in (-1, 1):
            q = math.atan2(y1 - y0, z1 - z0) + s * math.pi / 2
            n = (math.sin(q), math.cos(q))
            m.rod("trim", (x - 0.2, y0 + 1.35 * n[0], z0 + 1.35 * n[1]), (x - 0.2, y1 + 1.95 * n[0], z1 + 1.95 * n[1]), (0.16, 0.75), M.slats((44, 45, 49), (24, 24, 27), 0.5, 0.25, vertical=True), "belt")
    else:
        m.rod("trim", (x - 0.2, y0, z0), (x - 0.2, y1, z1), (1.75, 0.75), mat, "chaincase")
        for (y, z, r) in ((y0, z0, 1.75), (y1, z1, 2.0)):
            P.tube(m, "trim", (x - 0.95, y, z), (x + 0.55, y, z), r, mat, 12, "chaincase")
            P.tube(m, "trim", (x - 1.15, y, z), (x - 0.95, y, z), r * 0.5, M.steel, 8, "chaincase_cap")
    tube(m, (x, y1, z1), (D.LINK[0] + 1.0, y1, z1), 0.42, M.steel, name="drive_axle")
    tube(m, (x, y0, z0), (x0 + 0.4, y0, z0), 0.42, M.steel, name="jackshaft")


LINKS = M.slats((150, 148, 140), (50, 50, 52), 0.5, 0.25, vertical=True)
GOLDEN = M.slats((232, 186, 74), (96, 72, 24), 0.5, 0.25, vertical=True)


def cog(teeth):
    """The sprocket on the axle, or a sled's lower one: `teeth` against an ordinary one."""
    def f(m, t):
        x, y, z, b = to(t)
        r = b * teeth
        P.tube(m, "trim", (x - 0.12, y, z), (x + 0.12, y, z), r, M.on(M.steel, drilled(1.3, 0.3)), 14, "axle_sprocket")
        m.ring("trim", (x, y, z), r - 0.1, r + 0.22, 0.1, 14, M.steel, 0, "sprocket_teeth", "cogteeth%s%s" % (t.id, teeth))
        P.tube(m, "trim", (x - 0.4, y, z), (x + 0.4, y, z), 0.9, GOLD if teeth != 1 else IRON, 8, "sprocket_hub")
    return f


PARTS = {
    "toy_frame": ("toy", frame),
    "arms_steel": ("toy:arms", arms(GLOSS, RED)), "arms_tube": ("toy:arms", arms(RED, WHITE, BLUE, 0.4, 1.0)), "arms_long": ("toy:arms", arms(ALU, M.flat((36, 96, 200), 0.04), GOLD, 0.4, 1.1, True, 0.3)),
    "arms_guarded": ("toy:arms", arms(GLOSS, YELLOW, BLACK, 0.46, 1.1, plate=True)), "arms_beam": ("toy:buggy", beam),
    "arms_spindle": ("toy:kart", spindles(GLOSS, False)), "arms_spindle_race": ("toy:kart", spindles(M.chrome, True)),
    "swing_quad": ("toy:quad", swing(GLOSS, RED, BLACK)), "swing_quad_race": ("toy:quad", swing(ALU, M.flat((36, 96, 200), 0.04), GOLD, True)),
    "swing_independent": ("toy:arms_rear", independent(GLOSS, RED, BLACK)), "swing_trailing": ("toy:buggy", trailing(GLOSS, WHITE, RED)), "swing_trailing_long": ("toy:buggy", trailing(ALU, M.flat((240, 126, 24), 0.03), GOLD, True)),
    "swing_live": ("toy:kart", live(M.steel, IRON)), "swing_live_race": ("toy:kart", live(M.chrome, M.brushed((206, 40, 36), 0.05))),
    "stem_steel": ("toy", stem(IRON, IRON)), "stem_billet": ("toy", stem(M.chrome, M.brushed((206, 40, 36), 0.05), quick=True)), "stem_power": ("toy", stem(GLOSS, ALU, motor=True)),
    "pegs_nerf": ("toy:quad", pegs_nerf), "pegs_boards": ("toy:astride", pegs_boards), "pegs_grip": ("toy:astride", pegs_grip), "pegs_pedals": ("toy:seated", pegs_pedals), "pegs_race_pedals": ("toy:seated", pegs_race_pedals),
    "guard_tube": ("toy", guard_tube), "guard_brush": ("toy:tall", guard_brush), "guard_belly": ("toy", guard_skid),
    "final_chain": ("toy:wheeled", lambda m, t: run(m, t, LINKS, guard=BLACK)), "final_chain_race": ("toy:wheeled", lambda m, t: run(m, t, GOLDEN, 0.32)),
    "final_shaft": ("toy:arms_rear", shaft), "final_4x4": ("toy:arms_rear", lambda m, t: shaft(m, t, True)),
    "final_chaincase": ("toy:sled", lambda m, t: chaincase(m, t, coated((142, 146, 152), 0.06))), "final_belt": ("toy:sled", lambda m, t: chaincase(m, t, ALU, True)),
}
# These a motorcycle has as well, in its own shape: see books() in custom.py.
ALSO = {"sprocket_standard": cog(1), "sprocket_short": cog(1.14), "sprocket_tall": cog(0.84)}
