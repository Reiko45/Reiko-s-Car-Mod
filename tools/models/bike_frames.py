"""Custom motorcycles' bare frames, and what makes them roll: forks, their clamps, swingarms, foot controls, kickstands and crash bars."""
import math

import bike_dims as D
import mats as M
import parts as P
from custom_frames import bolt, coated, tube

GLOSS, SATIN, SILVER, ALU = coated((40, 41, 45), 0.05), coated((58, 60, 66), 0.06), coated((150, 153, 160), 0.05), M.brushed((186, 189, 196), 0.07)
ORANGE, SCARLET = coated((226, 104, 28), 0.05), coated((176, 34, 32), 0.05)
IRON, GOLD, BLACK = M.flat((78, 80, 86), 0.08), M.brushed((214, 170, 74), 0.06), M.flat((34, 35, 38), 0.05)
RUBBER = M.slats((44, 45, 49), (24, 24, 27), 0.5, 0.25)
TREAD = M.slats((186, 189, 196), (62, 64, 70), 0.5, 0.25, vertical=True)


def fork_space(m, f, h=0.0):
    """With this, what's built goes on the fork: y up it from `h` along, z square to it."""
    y, z = f.on_fork(h)
    return m.placed((f.rake, 0, 0), (0, 0, 0), (0, y, z))


def path(m, pts, r, mat, bone="trim", name="tube", ends=True):
    """A bent tube through points."""
    for i, (a, b) in enumerate(zip(pts, pts[1:])):
        tube(m, a, b, r, mat, bone, name)
    for p in pts[1:-1]:
        q = r * 0.93
        m.box(bone, p[0] - q, p[1] - q, p[2] - q, p[0] + q, p[1] + q, p[2] + q, mat, rot=(45, 20, 0), name=name, share="joint%s" % r)


def both(pts):
    return [[(s * x, y, z) for x, y, z in pts] for s in (-1, 1)]


def spring(m, a, b, r, mat, n=6, rod=0.3, bone="trim", shaft=None, body=None):
    """A shock absorber from a to b, with its coil."""
    m.rod(bone, a, b, rod, shaft or M.chrome, "shock_rod", square=False)
    a, b = [[*map(float, p)] for p in (a, b)]
    at = lambda t: [a[i] + (b[i] - a[i]) * t for i in range(3)]
    if body is not None:
        m.rod(bone, at(0.55), at(0.98), rod * 1.9, body, "shock_body", square=False)
    for i in range(n):
        t = 0.14 + 0.72 * i / (n - 1)
        m.rod(bone, at(t - 0.032), at(t + 0.032), r, mat, "shock_spring", square=False)


# ---------------------------------------------------------------- frames

def head(m, f, mat, gusset=True):
    with fork_space(m, f, f.neck):
        P.tube(m, "trim", (0, 0.45, D.OFF), (0, D.CLAMP - 0.45, D.OFF), 0.95, mat, 10, "steering_head")
        for y in (0.5, D.CLAMP - 0.75):
            P.tube(m, "trim", (0, y, D.OFF), (0, y + 0.3, D.OFF), 1.12, M.steel, 10, "head_bearing", "headbearing")
    if gusset:
        y, z = f.back
        for s in (-1, 1):
            m.panel("trim", [(s * 0.55, y + 0.3, z - 0.9), (s * 0.55, y - 2.8, z - 2.0), (s * 0.55, f.spine_at(z + 3.0) - 0.4, z + 3.0)], mat, out=(s, 0, 0), name="head_gusset")


def axle_plate(m, f, x, mat, slot=True):
    for s in (-1, 1):
        m.box("trim", s * x - 0.28, f.rr - 1.1, f.b - 1.5, s * x + 0.28, f.rr + 1.1, f.b + 1.3, mat, name="axle_plate")
        bolt(m, s * (x + 0.36), f.rr, f.b, 0, 0.5)
        if slot:
            m.rod("trim", (s * x, f.rr, f.b + 1.2), (s * x, f.rr, f.b + 2.2), 0.16, M.steel, "chain_adjuster")


def rails(m, f, mat, r=0.42, brace=True, w=1.9, drop=0.7):
    """What holds the seat and the tail up behind the backbone, on a frame with a swingarm."""
    z1 = f.s1 - 0.6
    y0, z0 = f.spine
    mid = (z0 + z1) / 2
    for s in (-1, 1):
        path(m, [(s * 0.9, y0 - 0.2, z0 - 0.4), (s * w, f.pan(mid) - drop, mid), (s * w * 0.9, f.pan(z1) - drop, z1)], r, mat, name="seat_rail")
        if brace:
            path(m, [(s * (w + 0.5), f.pivot[0] + 0.4, f.pivot[1]), (s * w, f.pan(mid + 2.4) - drop, mid + 2.4)], r, mat, name="seat_stay")
    m.rod("trim", (-w * 0.9, f.pan(z1) - drop, z1), (w * 0.9, f.pan(z1) - drop, z1), r * 0.9, mat, "seat_cross")
    m.rod("trim", (-w, f.pan(mid) - drop, mid), (w, f.pan(mid) - drop, mid), r * 0.9, mat, "seat_cross")


def pivot(m, f, mat, x=2.7):
    y, z = f.pivot
    for s in (-1, 1):
        m.box("trim", s * x - 0.3, y - 2.6, z - 1.5, s * x + 0.3, y + 2.2, z + 0.9, mat, name="pivot_plate")
        P.tube(m, "trim", (s * (x + 0.2), y, z), (s * (x + 0.55), y, z), 0.6, M.steel, 8, "pivot_bolt", "pivotbolt")


def cradle(m, f, mat, r=0.52, wide=2.0, single=False):
    """Two tubes down in front of the engine and back under it."""
    gy, gz = f.gear
    hy, hz = f.on_fork(f.neck + 0.8, D.OFF + 0.6)
    foot = gy - 0.35
    if single:
        path(m, [(0, hy, hz), (0, gy + 3.0, f.down)], r * 1.15, mat, name="downtube")
    for s in (-1, 1):
        start = (0, gy + 3.0, f.down) if single else (s * 0.6, hy, hz)
        end = f.pivot[1] - 0.4
        path(m, [start, (s * wide, foot + 1.0, f.down), (s * (wide + 0.2), foot, f.down + 1.1), (s * (wide + 0.4), foot, end)], r, mat, name="cradle")
        path(m, [(s * (wide + 0.4), foot, end), (s * 2.3, (foot + f.spine[0]) / 2, f.pivot[1] - 0.2), (s * 1.5, f.spine[0] - 0.4, f.spine[1])], r, mat, name="seat_post")
    for z in (f.down + 1.6, end - 0.4):
        m.rod("trim", (-wide, foot, z), (wide, foot, z), r * 0.85, mat, "cross_tube")
    m.rod("trim", (-1.4, f.spine[0] - 0.6, f.spine[1]), (1.4, f.spine[0] - 0.6, f.spine[1]), r, mat, "cross_tube")
    for s in (-1, 1):  # what the engine bolts to
        m.box("trim", s * wide - 0.18, gy + 0.2, f.down - 0.2, s * wide + 0.18, gy + 1.7, f.down + 1.3, mat, name="engine_mount")
        bolt(m, s * (wide + 0.25), gy + 1.0, f.down + 0.6, 0, 0.32)
    return foot


def backbone(m, f, mat, r=0.72):
    y, z = f.back
    path(m, [(0, y, z - 0.6), (0, *f.spine)], r, mat, name="backbone")


def hardtail(m, f):
    """No springs behind: the frame runs straight to the back axle."""
    mat = SCARLET if f.style == "mini" else GLOSS
    mini = f.style == "mini"
    head(m, f, mat)
    backbone(m, f, mat, 0.6 if mini else 0.72)
    foot = cradle(m, f, mat, 0.45 if mini else 0.52, 1.8 if mini else 2.0)
    x = f.rear.w / 2 + 0.85
    y0, z0 = f.spine
    for s in (-1, 1):
        path(m, [(s * 1.5, y0 - 0.4, z0), (s * x, f.arch(f.b - f.rr * 0.45, f.rr) - 1.2 if not mini else f.rr + 3.2, f.b - f.rr * 0.62), (s * x, f.rr + 0.6, f.b - 0.4)], 0.46, mat, name="upper_stay")
        path(m, [(s * 2.3, foot, f.pivot[1] - 0.4), (s * x, f.rr - 0.8 if not mini else foot + 0.6, f.b - f.rr * 0.75), (s * x, f.rr - 0.3, f.b - 0.6)], 0.46, mat, name="lower_stay")
        # the bracket for the seat's springs, and where the fender struts go
        m.box("trim", s * 1.5 - 0.3, y0 - 1.2, z0 + 0.2, s * 1.5 + 0.3, y0 - 0.2, z0 + 1.4, mat, name="seat_bracket")
    axle_plate(m, f, x, mat)
    if mini:
        for s in (-1, 1):
            path(m, [(s * 1.5, y0 - 0.2, z0), (s * 1.9, f.pan(f.s1) - 0.6, f.s1 - 0.4)], 0.4, mat, name="seat_rail")
            path(m, [(s * 1.9, f.pan(f.s1) - 0.7, f.s1 - 1.0), (s * x, f.rr + 0.8, f.b)], 0.36, mat, name="seat_stay")
        m.rod("trim", (-1.9, f.pan(f.s1) - 0.6, f.s1 - 0.4), (1.9, f.pan(f.s1) - 0.6, f.s1 - 0.4), 0.36, mat, "seat_cross")


def tourer(m, f):
    head(m, f, GLOSS)
    backbone(m, f, GLOSS, 0.8)
    cradle(m, f, GLOSS, 0.55)
    rails(m, f, GLOSS, 0.5, w=2.3, drop=0.9)
    pivot(m, f, GLOSS)


def cafe(m, f):
    head(m, f, SILVER)
    backbone(m, f, SILVER, 0.62)
    for s in (-1, 1):  # a featherbed: two more tubes along the top
        y, z = f.back
        path(m, [(s * 0.6, y - 1.4, z - 0.8), (s * 1.9, f.spine_at(z + 3.0) - 0.6, z + 3.0), (s * 1.6, f.spine[0] - 0.4, f.spine[1])], 0.4, SILVER, name="top_tube")
    cradle(m, f, SILVER, 0.48)
    rails(m, f, SILVER, 0.42)
    pivot(m, f, SILVER)


def superbike(m, f):
    """Two fat aluminum spars, round either side of the engine to a swingarm pivot cast in one with them."""
    gy, gz = f.gear
    head(m, f, ALU, False)
    hy, hz = f.on_fork(f.neck + 1.9, D.OFF)
    py, pz = f.pivot
    for s in (-1, 1):
        a, b, c, d = (s * 1.0, hy, hz + 0.3), (s * 4.1, gy + 8.9, gz - 4.2), (s * 4.2, gy + 7.6, gz + 0.4), (s * 3.2, py + 0.6, pz)
        for p, q, r in ((a, b, (1.25, 0.42)), (b, c, (1.15, 0.42)), (c, d, (1.2, 0.42))):
            m.rod("trim", p, q, r, ALU, "spar")
        for p, r in ((b, 1.05), (c, 1.05)):
            m.box("trim", p[0] - 0.5, p[1] - r, p[2] - r, p[0] + 0.5, p[1] + r, p[2] + r, ALU, rot=(25, 0, 0), name="spar_joint")
        m.box("trim", s * 3.1 - 0.45, py - 2.9, pz - 1.7, s * 3.1 + 0.45, py + 1.6, pz + 1.0, ALU, rot=(8, 0, 0), name="pivot_casting")
        P.tube(m, "trim", (s * 3.4, py, pz), (s * 3.8, py, pz), 0.7, M.steel, 8, "pivot_bolt", "pivotbolt")
        m.rod("trim", (s * 3.9, gy + 8.0, gz - 3.8), (s * 3.2, gy + 2.6, gz - 4.6), (0.6, 0.3), ALU, "engine_hanger")
        bolt(m, s * 3.6, gy + 2.7, gz - 4.6, 0, 0.36)
        # a bolt-on subframe, up and back to the tail
        z1 = f.s1 - 0.6
        path(m, [(s * 3.4, gy + 8.0, gz + 1.2), (s * 1.8, f.pan(z1) - 0.8, z1)], 0.36, SATIN, name="subframe")
        path(m, [(s * 3.2, py + 1.6, pz + 0.4), (s * 2.3, f.pan(f.s1 - 5.0) - 1.2, f.s1 - 5.0)], 0.36, SATIN, name="subframe")
    m.rod("trim", (-3.8, gy + 7.6, gz + 0.4), (3.8, gy + 7.6, gz + 0.4), 0.55, ALU, "cross_casting")
    m.rod("trim", (-3.0, py - 2.4, pz), (3.0, py - 2.4, pz), 0.55, ALU, "cross_casting")
    m.rod("trim", (-1.8, f.pan(f.s1 - 0.6) - 0.8, f.s1 - 0.6), (1.8, f.pan(f.s1 - 0.6) - 0.8, f.s1 - 0.6), 0.34, SATIN, "seat_cross")
    m.rod("trim", (-2.4, f.pan(f.s1 - 6.0) - 1.0, f.s1 - 6.0), (2.4, f.pan(f.s1 - 6.0) - 1.0, f.s1 - 6.0), 0.34, SATIN, "seat_cross")


def motocross(m, f):
    gy, gz = f.gear
    head(m, f, ALU)
    hy, hz = f.on_fork(f.neck + 2.4, D.OFF + 0.4)
    py, pz = f.pivot
    for s in (-1, 1):
        m.rod("trim", (s * 0.8, hy, hz), (s * 2.3, f.spine[0] - 1.4, f.spine[1] - 0.8), (0.95, 0.36), ALU, "spar")
        m.rod("trim", (s * 2.3, f.spine[0] - 1.2, f.spine[1] - 1.0), (s * 2.6, py, pz), (0.95, 0.4), ALU, "spar")
        m.box("trim", s * 2.4 - 0.4, f.spine[0] - 2.4, f.spine[1] - 1.9, s * 2.4 + 0.4, f.spine[0] - 0.4, f.spine[1] + 0.3, ALU, rot=(30, 0, 0), name="spar_joint")
    cradle(m, f, ALU, 0.42, 1.7, single=True)
    m.rod("trim", (0, f.back[0], f.back[1] - 0.6), (0, *f.spine), 0.5, ALU, "backbone")
    rails(m, f, BLACK, 0.34, w=1.6)
    pivot(m, f, ALU, 2.6)


def adventure(m, f):
    """A trellis of thin tube."""
    gy, gz = f.gear
    head(m, f, ORANGE)
    hy, hz = f.on_fork(f.neck + 3.0, D.OFF + 0.3)
    ly, lz = f.on_fork(f.neck + 0.6, D.OFF + 0.3)
    py, pz = f.pivot
    top = lambda t: (0.7 + 2.2 * min(1, t * 1.6), hy + (f.spine[0] - hy) * t, hz + (f.spine[1] - hz) * t)
    low = lambda t: (0.7 + 2.4 * min(1, t * 1.6), ly + (py + 1.4 - ly) * t ** 1.2, lz + (pz - 0.4 - lz) * t)
    for s in (-1, 1):
        flip = lambda p: (s * p[0], p[1], p[2])
        path(m, [flip(top(t)) for t in (0, 0.45, 1)], 0.42, ORANGE, name="trellis")
        path(m, [flip(low(t)) for t in (0, 0.4, 0.75, 1)], 0.42, ORANGE, name="trellis")
        for a, b in ((0.12, 0.3), (0.45, 0.3), (0.45, 0.62), (0.8, 0.62), (0.8, 0.95), (1, 0.98)):
            m.rod("trim", flip(top(a)), flip(low(b)), 0.3, ORANGE, "trellis", square=False)
    cradle(m, f, ORANGE, 0.4, 1.9)
    rails(m, f, ORANGE, 0.36, w=2.0)
    pivot(m, f, SATIN)


def frame(m, f):
    {"chopper_frame": hardtail, "bobber_frame": hardtail, "mini_bike_frame": hardtail, "tourer_frame": tourer, "cafe_frame": cafe,
     "superbike_frame": superbike, "motocross_frame": motocross, "adventure_frame": adventure}[f.id](m, f)


# ---------------------------------------------------------------- the fork; in fork space, y up it from the axle

def legs(m, f, low, high, split=0.55, r0=0.95, r1=0.66, more=0.0, foot=ALU, up=True):
    """Two tubes to the top clamp: the lower part `split` of the way, thick, then thin."""
    top = f.neck + D.CLAMP + 0.5 + more
    cut = (f.neck + more) * split
    for s in (-1, 1):
        x = s * D.LEGS
        P.tube(m, "trim", (x, -0.2, 0), (x, cut, 0), r0, low, 10, "fork_leg", "forklow")
        P.tube(m, "trim", (x, cut, 0), (x, top, 0), r1, high, 10, "fork_leg", "forkhigh")
        P.tube(m, "trim", (x, cut - 0.35, 0), (x, cut + 0.15, 0), max(r0, r1) + 0.12, BLACK, 10, "fork_seal", "forkseal")
        m.box("trim", x - 0.75, -0.85, -0.8, x + 0.75, 0.9, 0.8, foot, name="fork_foot", share="forkfoot")
        P.tube(m, "trim", (x, top, 0), (x, top + 0.3, 0), r1 * 0.8, M.chrome, 8, "fork_cap", "forkcap")
        bolt(m, x + s * 0.8, 0, 0, 0, 0.4)
    m.rod("trim", (-D.LEGS - 0.5, 0, 0), (D.LEGS + 0.5, 0, 0), 0.36, M.steel, "axle", square=False)
    return top, cut


def fork_telescopic(m, f, more=0.0):
    top, cut = legs(m, f, M.brushed((198, 201, 208)), M.chrome, 0.5, more=more)
    if f.neck > 9:
        for s in (-1, 1):  # headlight ears
            m.box("trim", s * D.LEGS - 0.8, f.neck + more + 0.7, -0.8, s * D.LEGS + 0.8, f.neck + more + 3.2, 0.8, GLOSS, name="fork_ear")


def fork_extended(m, f):
    fork_telescopic(m, f, 5.0)


def fork_upside_down(m, f):
    """The thick tubes at the top, and gold."""
    legs(m, f, M.chrome, GOLD, 0.42, 0.62, 0.92, foot=M.flat((44, 45, 50), 0.05))
    for s in (-1, 1):  # what the brake calipers bolt to
        m.box("trim", s * D.LEGS - 0.3, 0.6, 0.4, s * D.LEGS + 0.3, 3.2, 1.5, M.flat((44, 45, 50), 0.05), name="caliper_mount")
        P.tube(m, "trim", (s * D.LEGS, f.neck + D.CLAMP + 0.8, 0), (s * D.LEGS, f.neck + D.CLAMP + 1.0, 0), 0.5, M.flat((36, 96, 200), 0.03), 6, "adjuster", "adjuster")


def fork_long_travel(m, f):
    """For landing on: long legs, guards over them and rubber boots."""
    top, cut = legs(m, f, M.brushed((206, 209, 215)), M.flat((40, 70, 150), 0.05), 0.5, 0.62, 0.9, foot=M.flat((44, 45, 50), 0.05))
    for s in (-1, 1):
        m.box("body", s * D.LEGS - 0.85, 0.4, -1.15, s * D.LEGS + 0.85, cut + 0.4, -0.85, M.paint_edged, name="fork_guard")
        m.box("body", s * (D.LEGS + 0.9) - 0.12, 0.4, -1.1, s * (D.LEGS + 0.9) + 0.12, cut + 0.4, 0.5, M.paint_edged, name="fork_guard")


def fork_cartridge(m, f):
    """Black over chrome, with what there is to turn on the caps."""
    dark = M.flat((38, 40, 45), 0.05)
    top, cut = legs(m, f, M.chrome, dark, 0.42, 0.62, 0.92, foot=M.brushed((178, 181, 188), 0.05))
    for s in (-1, 1):
        m.box("trim", s * D.LEGS - 0.3, 0.6, 0.4, s * D.LEGS + 0.3, 3.2, 1.5, M.brushed((178, 181, 188), 0.05), name="caliper_mount")
        P.tube(m, "trim", (s * D.LEGS, top + 0.25, 0), (s * D.LEGS, top + 0.6, 0), 0.62, M.flat((36, 96, 200), 0.03), 6, "preload_nut", "preloadnut")
        P.tube(m, "trim", (s * D.LEGS, top + 0.6, 0), (s * D.LEGS, top + 0.95, 0), 0.34, M.flat((206, 40, 36), 0.03), 8, "rebound_knob", "reboundknob")
        P.tube(m, "trim", (s * D.LEGS, cut + 1.2, 0), (s * D.LEGS, cut + 1.7, 0), 1.0, M.flat((36, 96, 200), 0.03), 10, "fork_band", "forkband")


def fork_adventure(m, f):
    """Long gold legs with half guards, and boots over the seals."""
    top, cut = legs(m, f, M.brushed((206, 209, 215)), GOLD, 0.5, 0.62, 0.92, foot=M.flat((44, 45, 50), 0.05))
    for s in (-1, 1):
        m.box("body", s * D.LEGS - 0.85, 0.4, -1.15, s * D.LEGS + 0.85, cut * 0.8, -0.85, M.paint_edged, name="fork_guard")
        P.tube(m, "trim", (s * D.LEGS, top + 0.25, 0), (s * D.LEGS, top + 0.55, 0), 0.62, M.flat((36, 96, 200), 0.03), 6, "preload_nut", "preloadnut")
        P.tube(m, "trim", (s * D.LEGS, top + 0.55, 0), (s * D.LEGS, top + 0.85, 0), 0.34, M.flat((206, 40, 36), 0.03), 8, "rebound_knob", "reboundknob")


def fork_springer(m, f):
    """Two pairs of legs and big springs out in the open, as they had before the war."""
    top = f.neck + D.CLAMP + 0.4
    for s in (-1, 1):
        path(m, [(s * D.LEGS, 0.4, 0.8), (s * D.LEGS, top, 0.3)], 0.5, M.chrome, name="rear_leg")
        path(m, [(s * D.LEGS, 0.0, -1.5), (s * D.LEGS, f.neck + 1.6, -1.5), (s * 1.1, f.neck + 2.6, -1.8)], 0.42, M.chrome, name="front_leg")
        m.rod("trim", (s * D.LEGS, 0.0, -1.6), (s * D.LEGS, 0.4, 1.0), (0.5, 0.45), M.chrome, "rocker")
        for z in (-1.5, 0.8):
            bolt(m, s * (D.LEGS + 0.5), 0.2, z, 0, 0.45)
        spring(m, (s * 1.0, f.neck + 0.2, -2.1), (s * 1.0, f.neck + 5.0, -2.1), 0.72, M.chrome, 7, 0.2)
    m.rod("trim", (-1.6, f.neck + 2.6, -2.0), (1.6, f.neck + 2.6, -2.0), (0.4, 0.5), M.chrome, "spring_perch")
    m.rod("trim", (-1.4, f.neck + 5.1, -2.0), (1.4, f.neck + 5.1, -2.0), 0.35, M.chrome, "spring_top")
    m.rod("trim", (-D.LEGS - 0.5, 0, 0), (D.LEGS + 0.5, 0, 0), 0.36, M.steel, "axle", square=False)


def fork_girder(m, f):
    """A blade each side, braced across, on two links and one spring."""
    top = f.neck + 3.0
    for s in (-1, 1):
        m.rod("trim", (s * D.LEGS, -0.6, 0), (s * D.LEGS, top, -0.6), (0.75, 0.36), GLOSS, "girder")
        m.rod("trim", (s * D.LEGS, 0.3 * top, -0.3), (s * D.LEGS, 0.62 * top, 1.0), 0.3, GLOSS, "girder_brace")
        m.rod("trim", (s * D.LEGS, 0.62 * top, 1.0), (s * D.LEGS, top, -0.4), 0.3, GLOSS, "girder_brace")
        for h in (f.neck + 0.3, f.neck + 2.9):
            m.rod("trim", (s * (D.LEGS + 0.45), h, -0.6), (s * (D.LEGS + 0.45), h, D.OFF + 0.4), (0.35, 0.2), M.chrome, "link")
            bolt(m, s * (D.LEGS + 0.7), h, -0.6, 0, 0.42)
    for h in (f.rf + 1.4, f.neck - 0.5, top):
        m.rod("trim", (-D.LEGS, h, -0.6), (D.LEGS, h, -0.6), 0.42, GLOSS, "girder_cross")
    spring(m, (0, f.neck - 0.4, -1.4), (0, f.neck + 4.4, -0.4), 0.85, M.chrome, 7, 0.25)
    m.rod("trim", (-D.LEGS - 0.5, 0, 0), (D.LEGS + 0.5, 0, 0), 0.36, M.steel, "axle", square=False)


# the clamps: zero is the lower one, on the line of the fork legs

def clamps(m, mat, thick=0.9, wide=0.95, holes=False, nut=M.chrome, stem=IRON):
    P.tube(m, "trim", (0, -0.2, D.OFF), (0, D.CLAMP + 0.6, D.OFF), 0.5, stem, 8, "steering_stem")
    for y, z1 in ((0, D.OFF + 0.9), (D.CLAMP, D.OFF + 1.0)):
        m.box("trim", -D.LEGS - wide, y - thick / 2, -1.0, D.LEGS + wide, y + thick / 2, 0.95, mat, name="triple_clamp")
        m.box("trim", -1.5, y - thick / 2, 0.9, 1.5, y + thick / 2, z1, mat, name="triple_clamp")
        for s in (-1, 1):
            bolt(m, s * (D.LEGS + wide + 0.05), y, -0.5, 0, 0.28)
            if holes:
                m.box("trim", s * 0.95 - 0.35, y + thick / 2 - 0.06, -0.6, s * 0.95 + 0.35, y + thick / 2 + 0.03, 0.5, M.void, name="lightening")
    P.tube(m, "trim", (0, D.CLAMP + thick / 2, D.OFF), (0, D.CLAMP + thick / 2 + 0.35, D.OFF), 0.62, nut, 6, "stem_nut")


# ---------------------------------------------------------------- the back end

def arm(m, f, mat, hw=0.42, hh=0.7, x=None, brace=False, gap=None):
    x = f.rear.w / 2 + 0.95 if x is None else x
    y, z = f.pivot
    for s in (-1, 1):
        m.rod("trim", (s * 2.0, y, z), (s * x, f.rr + 0.3, f.b - f.rr * 0.7), (hh, hw), mat, "swingarm")
        m.rod("trim", (s * x, f.rr + 0.3, f.b - f.rr * 0.7 - 0.3), (s * x, f.rr, f.b + 1.0), (hh * 0.9, hw), mat, "swingarm")
        if brace:
            m.rod("trim", (s * 2.1, y + 0.4, z + 1.2), (s * x, f.rr + 2.4, f.b - f.rr * 0.8), 0.36, mat, "swingarm_brace")
            m.rod("trim", (s * x, f.rr + 2.4, f.b - f.rr * 0.8), (s * x, f.rr + 0.3, f.b - 0.4), 0.36, mat, "swingarm_brace")
    P.tube(m, "trim", (-2.4, y, z), (2.4, y, z), 0.8, mat, 8, "swingarm_pivot")
    zc = min(z + 1.5, f.b - f.rr - 0.6)
    m.box("trim", -2.1, y - 0.6 - 0.05 * (zc - z), zc - 0.4, 2.1, y + 0.6 - 0.05 * (zc - z), zc + 0.4, mat, name="swingarm_cross")
    axle_plate(m, f, x, mat)
    return x


def swingarm_twin_shock(m, f):
    x = arm(m, f, GLOSS)
    zt = f.b - 3.2
    for s in (-1, 1):
        top = (s * 2.4, f.pan(min(zt, f.s1 - 1)) - 0.9, zt)
        spring(m, (s * (x + 0.5), f.rr + 0.9, f.b - 1.0), top, 0.72, M.chrome, 6, body=GLOSS)
        bolt(m, s * (x + 0.9), f.rr + 0.9, f.b - 1.0, 0, 0.4)


def mono(m, f, c, body, r=0.95):
    y, z = f.pivot
    spring(m, (0, y - 0.6, z + 1.0), (0, min(f.pan(z) - 1.2, y + 6.2), z - 1.4), r, c, 6, 0.32, body=body)


def swingarm_mono(m, f):
    arm(m, f, ALU, 0.5, 0.95)
    mono(m, f, M.flat((206, 40, 36), 0.03), BLACK)


def swingarm_race(m, f):
    """Braced, with a shock that has a bottle of its own."""
    arm(m, f, M.brushed((168, 171, 180), 0.05), 0.46, 0.8, brace=True)
    mono(m, f, M.flat((240, 200, 40), 0.03), GOLD, 0.9)
    y, z = f.pivot
    P.tube(m, "trim", (-1.7, y + 2.4, z - 1.6), (-1.7, y + 5.0, z - 1.6), 0.6, GOLD, 8, "reservoir")
    m.rod("trim", (-1.6, y + 4.8, z - 1.4), (0, y + 5.4, z - 1.2), 0.18, BLACK, "reservoir_hose")


def swingarm_long_travel(m, f):
    arm(m, f, ALU, 0.45, 0.85, brace=f.style != "mini")
    mono(m, f, M.flat((238, 238, 240), 0.03), M.flat((40, 70, 150), 0.05), 0.9)
    y, z = f.pivot
    P.tube(m, "trim", (1.6, y + 2.2, z - 1.4), (1.6, y + 4.4, z - 1.4), 0.55, M.flat((40, 70, 150), 0.05), 8, "reservoir")


def swingarm_dual(m, f):
    """A bolt each side to hang a shock on."""
    x = arm(m, f, M.brushed((60, 62, 68), 0.05), 0.5, 0.85)
    for s in (-1, 1):
        bolt(m, s * (x + 0.5), f.rr + 0.9, f.b - 1.0, 0, 0.5)
        m.box("trim", s * x - 0.35, f.rr + 0.1, f.b - 1.7, s * x + 0.35, f.rr + 1.5, f.b - 0.3, M.brushed((60, 62, 68), 0.05), name="shock_mount")


def swingarm_linkage(m, f):
    """Braced, with a rocker under it for the one shock."""
    alu = M.brushed((186, 189, 197), 0.05)
    arm(m, f, alu, 0.48, 0.9, brace=True)
    y, z = f.pivot
    for s in (-1, 1):
        m.panel("trim", [(s * 0.7, y - 0.4, z + 0.4), (s * 0.7, y - 1.9, z + 1.6), (s * 0.7, y - 0.4, z + 2.6)], alu, out=(s, 0, 0), name="link_plate", back=alu)
        bolt(m, s * 0.8, y - 0.6, z + 1.0, 0, 0.35)
        bolt(m, s * 0.8, y - 1.5, z + 1.6, 0, 0.3)


# ---------------------------------------------------------------- shocks by themselves, stood up: the game puts them where they go

TALL = 6.0  # from one eye to the other (com.reiko.cars.custom.BikeShocks)


def coilover(m, k, coil, body, shaft=M.chrome, turns=8, bottle=None, cover=None, wide=0.72):
    """A spring round a shock: its foot at 0."""
    r = wide * k
    for y in (0, TALL):
        P.tube(m, "trim", (-0.42 * k, y, 0), (0.42 * k, y, 0), 0.4 * k, BLACK, 8, "shock_eye", "shockeye")
        bolt(m, 0.46 * k, y, 0, 0, 0.22 * k)
        bolt(m, -0.46 * k, y, 0, 0, 0.22 * k)
    P.tube(m, "trim", (0, 0.25, 0), (0, 3.3, 0), 0.42 * k, body, 10, "shock_body", "shockbody")
    P.tube(m, "trim", (0, 3.3, 0), (0, TALL - 0.3, 0), 0.2 * k, shaft, 8, "shock_rod", "shockrod")
    for y in (0.85, TALL - 0.6):
        P.tube(m, "trim", (0, y - 0.12, 0), (0, y + 0.12, 0), r + 0.16, body, 10, "spring_seat", "springseat")
    n = turns * 8
    turned = [(r * math.cos(2 * math.pi * i / 8), 1.0 + (TALL - 1.75) * i / n, r * math.sin(2 * math.pi * i / 8)) for i in range(n + 1)]
    for a, b in zip(turned, turned[1:]):
        m.rod("trim", a, b, 0.17 * k, coil, "shock_spring", square=False)
    if bottle is not None:
        z = r + 0.62 * k
        P.tube(m, "trim", (0, TALL - 2.8, z), (0, TALL - 0.4, z), 0.42 * k, bottle, 10, "shock_bottle", "shockbottle")
        P.tube(m, "trim", (0, TALL - 3.0, z), (0, TALL - 2.75, z), 0.3 * k, M.flat((206, 40, 36), 0.03), 8, "shock_knob", "shockknob")
        m.box("trim", -0.24 * k, TALL - 0.75, 0.2, 0.24 * k, TALL - 0.3, z, bottle, name="shock_bridge")
        P.tube(m, "trim", (0, 0.4, r * 0.4), (0, 0.4, r + 0.2), 0.2 * k, M.flat((36, 96, 200), 0.03), 6, "shock_knob_low", "shockknoblow")
    if cover is not None:
        P.tube(m, "trim", (0, TALL - 2.7, 0), (0, TALL - 0.5, 0), r + 0.26, cover, 12, "shock_cover", "shockcover")


def stood(*a, **k):
    return ("shock", lambda m, wide: coilover(m, wide, *a, **k))


# ---------------------------------------------------------------- feet

def controls(f):
    """Where pegs go: y, z."""
    return {"cruiser": (f.gear[0] + 1.2, f.down + 0.8), "classic": (f.gear[0] + 1.6, f.gear[1] - 0.6), "sport": (f.pivot[0] + 0.6, f.pivot[1] - 0.6),
            "dirt": (f.gear[0] + 1.0, f.gear[1] + 1.0), "mini": (f.gear[0] + 0.2, f.gear[1] - 1.8)}[f.style]


def pedals(m, y, z, x, mat, ahead=2.6):
    """The gear lever on the left, and the brake on the right."""
    for s in (-1, 1):
        m.rod("trim", (s * (x - 0.6), y + 0.2, z), (s * (x - 0.5), y - 0.1, z - ahead), 0.2, mat, "pedal")
        if s < 0:
            P.tube(m, "trim", (s * (x - 0.7), y + 0.1, z - ahead), (s * (x + 0.9), y + 0.1, z - ahead), 0.34, M.rubber, 6, "shift_peg", "shiftpeg")
        else:
            m.box("trim", x - 0.6, y - 0.1, z - ahead - 0.6, x + 0.9, y + 0.2, z - ahead + 0.5, TREAD, name="brake_pedal")


def peg(m, y, z, x0, x1, mat, r=0.42):
    for s in (-1, 1):
        m.rod("trim", (s * x0, y, z), (s * (x1 - 2.6), y, z), 0.28, mat, "peg_mount")
        P.tube(m, "trim", (s * (x1 - 2.6), y, z), (s * x1, y, z), r, RUBBER if r > 0.5 else TREAD, 8, "peg", "peg")


def passenger(m, f, mat):
    """Folding ones for whoever's on the back."""
    if f.riders < 2:
        return
    y, z = f.pivot[0] + 2.4, f.pivot[1] + 3.0
    for s in (-1, 1):
        m.rod("trim", (s * 2.4, f.pan(z) - 1.0, z - 0.6), (s * 3.0, y, z), 0.26, mat, "peg_hanger")
        P.tube(m, "trim", (s * 3.0, y, z), (s * 5.2, y, z), 0.36, RUBBER, 6, "rear_peg", "rearpeg")


def pegs_mid(m, f):
    y, z = f.gear[0] + 1.6, f.gear[1] - 0.4
    for s in (-1, 1):
        m.box("trim", s * 2.6 - 0.25, y - 0.8, z - 0.9, s * 2.6 + 0.25, y + 0.7, z + 0.9, GLOSS, name="peg_plate")
    peg(m, y, z, 2.6, 6.2, M.chrome, 0.55)
    pedals(m, y, z, 4.4, M.chrome)
    passenger(m, f, M.chrome)


def pegs_forward(m, f):
    """Feet up in front."""
    y, z = f.gear[0] + 2.4, f.down - 2.4
    for s in (-1, 1):
        m.rod("trim", (s * 2.1, f.gear[0] + 0.8, f.down + 0.4), (s * 2.7, y, z), (0.5, 0.35), M.chrome, "control_arm")
        P.tube(m, "trim", (s * 2.6, y, z), (s * 3.1, y, z), 0.8, M.chrome, 10, "control_hub", "controlhub")
    peg(m, y, z, 2.9, 6.4, M.chrome, 0.6)
    pedals(m, y + 0.4, z, 4.4, M.chrome, 2.2)
    passenger(m, f, M.chrome)


def pegs_floorboards(m, f):
    y, z = f.gear[0] + 0.5, f.down + 1.6
    for s in (-1, 1):
        a, b = sorted((s * 3.3, s * 6.7))
        m.box("trim", a, y - 0.35, z - 3.0, b, y + 0.3, z + 2.8, {"*": M.chrome, "up": M.slats((52, 53, 58), (28, 28, 31), 0.75, 0.4)}, rot=(6, 0, 0), name="floorboard")
        for dz in (-1.6, 1.6):
            m.rod("trim", (s * 2.1, y, z + dz), (s * 3.6, y, z + dz), 0.3, M.chrome, "floorboard_hanger")
    pedals(m, y + 1.6, z - 1.2, 5.0, M.chrome, 2.6)
    passenger(m, f, M.chrome)


def pegs_rearset(m, f):
    """Up and back, for lying along the tank."""
    y, z = f.pivot[0] + 1.2, f.pivot[1] + 0.2
    metal = M.brushed((150, 153, 162), 0.05)
    for s in (-1, 1):
        m.box("trim", s * 3.6 - 0.18, y - 1.6, z - 1.4, s * 3.6 + 0.18, y + 1.8, z + 1.0, M.on(metal, M.dots((24, 24, 27), [(0.3, 0.3), (0.7, 0.3), (0.5, 0.75)], 0.32)), name="heel_plate")
    peg(m, y, z, 3.4, 6.4, metal, 0.36)
    pedals(m, y, z, 4.7, metal, 2.7)
    passenger(m, f, metal)


def pegs_serrated(m, f):
    """Wide steel teeth that a muddy boot doesn't slip off."""
    y, z = f.gear[0] + 1.0, f.gear[1] + 1.6
    for s in (-1, 1):
        m.rod("trim", (s * 2.3, y, z), (s * 3.6, y, z), 0.4, M.steel, "peg_mount")
        a, b = sorted((s * 3.4, s * 6.2))
        m.box("trim", a, y - 0.3, z - 0.85, b, y + 0.2, z + 0.85, {"*": M.steel, "up": M.mesh((40, 41, 45), (196, 199, 206), 0.75)}, name="peg")
        for i in range(4):
            for dz in (-0.75, 0.75):
                m.box("trim", s * (3.7 + i * 0.75) - 0.12, y + 0.2, z + dz - 0.12, s * (3.7 + i * 0.75) + 0.12, y + 0.5, z + dz + 0.12, M.steel, name="peg_tooth", share="tooth")
    pedals(m, y - 0.1, z, 4.2, M.steel, 3.2)
    passenger(m, f, M.steel)


def kickstand_side(m, f):
    """Folded up along the left side: it's down when nobody's on, but the bike leans on it then, so it hardly shows."""
    y, z = f.gear[0] - 0.2, f.pivot[1] - 1.6
    m.box("trim", -3.0, y - 0.4, z - 0.6, -2.2, y + 0.7, z + 0.6, IRON, name="stand_mount")
    path(m, [(-2.9, y, z), (-5.0, 1.2, z - 1.4)], 0.32, M.chrome, name="kickstand")
    m.box("trim", -5.8, 0.85, z - 2.2, -4.6, 1.2, z - 0.8, M.chrome, rot=(0, 0, -9), name="kickstand_foot")
    m.rod("trim", (-2.7, y + 0.4, z + 0.4), (-3.9, y * 0.5 + 0.9, z - 0.6), 0.16, M.steel, "stand_spring")


def kickstand_center(m, f):
    """Two legs, folded back under the frame."""
    y, z = f.gear[0] - 0.4, f.pivot[1] - 0.8
    for s in (-1, 1):
        path(m, [(s * 2.2, y, z), (s * 2.9, max(0.9, y - 1.4), z + 3.6)], 0.36, IRON, name="center_stand")
        m.box("trim", s * 2.9 - 0.7, max(0.5, y - 1.8), z + 3.2, s * 2.9 + 0.7, max(0.5, y - 1.8) + 0.4, z + 4.4, IRON, name="center_stand_foot")
    m.rod("trim", (-2.5, y - 0.7, z + 1.6), (2.5, y - 0.7, z + 1.6), 0.3, IRON, "center_stand")
    m.rod("trim", (-2.9, max(0.9, y - 1.4), z + 3.4), (-4.6, max(0.9, y - 1.4) + 0.8, z + 3.8), 0.2, IRON, "stand_tang")
    m.rod("trim", (1.2, y + 0.5, z - 0.4), (1.2, y - 0.5, z + 1.6), 0.18, M.steel, "stand_spring")


# ---------------------------------------------------------------- for when it falls over

def guard_engine(m, f, mat=M.chrome, wide=6.2, r=0.42):
    """A loop either side of the engine."""
    z = f.down - 0.4
    y0, y1 = f.gear[0] + 0.6, f.gear[0] + 7.6
    for s in (-1, 1):
        path(m, [(s * 1.4, y1 + 0.6, z + 0.3), (s * (wide - 1.0), y1, z - 0.2), (s * wide, y1 - 1.6, z - 0.2), (s * (wide - 0.6), y0 + 1.6, z), (s * 2.1, y0 - 0.4, z + 0.8)], r, mat, name="engine_guard")
    return y0, y1, z


def guard_highway(m, f):
    """With pegs on it, to stretch your legs."""
    y0, y1, z = guard_engine(m, f, M.chrome, 6.4)
    for s in (-1, 1):
        P.tube(m, "trim", (s * 5.6, y1 - 0.8, z - 0.9), (s * 8.2, y1 - 0.8, z - 0.9), 0.55, RUBBER, 8, "highway_peg", "hwpeg")
        m.rod("trim", (s * 6.3, y1 - 1.4, z - 0.2), (s * 6.0, y1 - 0.8, z - 0.9), 0.3, M.chrome, "highway_mount")


def guard_skid_plate(m, f):
    """A dished plate under the engine, and a cage round it."""
    plate = M.on(M.brushed((178, 181, 188), 0.08), M.dots((30, 30, 33), [(0.25, 0.3), (0.5, 0.3), (0.75, 0.3), (0.25, 0.7), (0.5, 0.7), (0.75, 0.7)], 0.32))
    y, z0, z1 = f.gear[0] - 1.0, f.down + 0.4, f.pivot[1] - 1.2
    m.box("trim", -2.6, y - 0.3, z0, 2.6, y, z1, plate, name="skid_plate")
    m.panel("trim", [(-2.6, y - 0.3, z0), (2.6, y - 0.3, z0), (2.0, y + 3.4, z0 - 1.6), (-2.0, y + 3.4, z0 - 1.6)], plate, out=(0, -0.4, -1), name="skid_plate", back=BLACK)
    for s in (-1, 1):
        m.panel("trim", [(s * 2.6, y, z0), (s * 2.6, y, z1), (s * 3.2, y + 1.4, z1 - 0.8), (s * 3.0, y + 1.8, z0 + 0.4)], plate, out=(s, 0, 0), name="skid_plate", back=BLACK)
        if f.style != "mini":
            path(m, [(s * 2.2, y + 1.6, z0), (s * 4.6, y + 3.6, z0 + 0.2), (s * 4.8, y + 6.6, z0 + 0.4), (s * 1.6, y + 8.8, z0 - 0.4)], 0.36, IRON, name="crash_cage")


def guard_sliders(m, f):
    """Nylon mushrooms, that wear away instead of the engine."""
    for s in (-1, 1):
        for y, z, x in ((f.gear[0] + 6.4, f.gear[1] - 3.4, 4.4), (f.rr, f.b, f.rear.w / 2 + 1.4)):
            m.rod("trim", (s * (x - 1.6), y, z), (s * x, y, z), 0.3, M.steel, "slider_bolt")
            P.tube(m, "trim", (s * x, y, z), (s * (x + 1.7), y, z), 0.8, BLACK, 10, "slider", "slider")
            P.roundel(m, "trim", (s * (x + 1.75), y, z), 0, s, 0.4, M.flat((206, 40, 36), 0.03), "slider", "slidercap")


PARTS = {"bike_frame": ("bike", frame)}
PARTS |= {"fork_telescopic": ("bike", fork_telescopic), "fork_extended": ("bike", fork_extended), "fork_upside_down": ("bike", fork_upside_down),
          "fork_long_travel": ("bike", fork_long_travel), "fork_springer": ("bike", fork_springer), "fork_girder": ("bike", fork_girder)}
PARTS |= {"clamps_steel": ("one", lambda m: clamps(m, GLOSS)), "clamps_chrome": ("one", lambda m: clamps(m, M.chrome)),
          "clamps_billet": ("one", lambda m: clamps(m, M.brushed((196, 154, 66), 0.05), 1.0, 0.85, True, M.flat((36, 96, 200), 0.03)))}
PARTS |= {"swingarm_twin_shock": ("sprung", swingarm_twin_shock), "swingarm_mono": ("sprung", swingarm_mono), "swingarm_race": ("sprung", swingarm_race),
          "swingarm_long_travel": ("sprung", swingarm_long_travel), "swingarm_dual": ("sprung", swingarm_dual), "swingarm_linkage": ("sprung", swingarm_linkage)}
PARTS |= {"fork_cartridge": ("bike", fork_cartridge), "fork_adventure": ("bike", fork_adventure)}
PARTS |= {"bikeshocks_chrome": stood(M.chrome, M.brushed((168, 171, 180), 0.05), turns=7, cover=M.chrome),
          "bikeshocks_reservoir": stood(M.flat((240, 200, 40), 0.03), GOLD, bottle=GOLD),
          "bikeshocks_long": stood(M.flat((238, 238, 240), 0.03), M.flat((40, 70, 150), 0.05), bottle=M.flat((40, 70, 150), 0.05), turns=10),
          "bikeshocks_low": stood(BLACK, M.flat((44, 45, 50), 0.05), turns=6, wide=0.84)}
PARTS |= {"pegs_mid": ("bike", pegs_mid), "pegs_forward": ("bike", pegs_forward), "pegs_floorboards": ("bike", pegs_floorboards), "pegs_rearset": ("bike", pegs_rearset),
          "pegs_serrated": ("bike", pegs_serrated)}
PARTS |= {"kickstand_side": ("bike", kickstand_side), "kickstand_center": ("bike", kickstand_center)}
PARTS |= {"guard_engine": ("bike", guard_engine), "guard_highway": ("bike", guard_highway), "guard_skid_plate": ("bike", guard_skid_plate), "guard_sliders": ("bike", guard_sliders)}
