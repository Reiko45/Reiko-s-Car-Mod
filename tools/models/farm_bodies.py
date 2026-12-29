"""What custom tractors and combines are built from, but for their wheels and tools: frames, axles, hoods, cabs and the rest, each made for
every frame it goes on, from farm_dims.py's sizes. Most of them are drawn right where they go: zero's the middle of the machine, on the ground."""
import math

import numpy as np

import farm_dims as D
import mats as M
import parts as P
from covers import INSERT, MAIN, hide
from kit import S, grain, noise, smooth

PAINT, EDGED = M.paint, M.paint_edged
CAST = M.flat((70, 72, 77), 0.12)
IRON = M.flat((56, 58, 63), 0.10)
BLACK = M.flat((36, 37, 41), 0.07)
RED, YELLOW = M.flat((204, 40, 36), 0.05), M.flat((238, 186, 32), 0.05)
ORANGE = M.flat((240, 118, 26), 0.05)
SATIN = M.brushed((186, 189, 195), 0.06)
TREAD = M.tread_plate((120, 123, 129))
RUST = M.flat((112, 74, 52), 0.16)
GLASS = M.glass((112, 140, 152), 74, seal=0.6)
HIDE, FLAT, INS = hide(MAIN, puff=0.10), hide(MAIN), hide(INSERT, puff=0.10)


def bolt(m, x, y, z, ax=1, r=0.3, bone="trim", mat=None):
    h = [r, r, r]
    h[ax] = 0.16
    m.box(bone, x - h[0], y - h[1], z - h[2], x + h[0], y + h[1], z + h[2], mat or M.steel, name="bolt", share="fbolt%d%s" % (ax, r))


def rails(m, bone, a, b, r, mat, name="", **k):
    for q in (-1, 1):
        m.rod(bone, (q * a[0], a[1], a[2]), (q * b[0], b[1], b[2]), r, mat, name, **k)


def pipe(m, bone, pts, r, mat, name=""):
    """A bent pipe: a round bar between each two of `pts`."""
    for a, b in zip(pts, pts[1:]):
        m.rod(bone, a, b, r, mat, name, square=False)


def sheet(m, bone, pts, mat, out, name="", back=None, **k):
    m.panel(bone, pts, mat, out=out, name=name, back=back or mat, **k)


def round_box(m, bone, x0, y0, z0, x1, y1, z1, c, mat, name="", under=True):
    """A box along z with its long top edges cut off at `c`."""
    pts = [(x0, y0), (x0, y1 - c), (x0 + c, y1), (x1 - c, y1), (x1, y1 - c), (x1, y0)]
    for (ax, ay), (bx, by) in zip(pts, pts[1:]):
        m.surface(bone, [(ax, ay, z0), (bx, by, z0), (bx, by, z1), (ax, ay, z1)], mat, out=((ax + bx) / 2 - (x0 + x1) / 2, (ay + by) / 2 - (y0 + y1) / 2 + 0.01, 0), name=name)
    for z, q in ((z0, -1), (z1, 1)):
        m.panel(bone, [(x, y, z) for x, y in pts], mat, out=(0, 0, q), name=name)
    if under:
        m.panel(bone, [(x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1)], mat, out=(0, -1, 0), name=name)


# ---------------------------------------------------------------- frames

def pedals(m, t, x, z, y):
    for dx, mat in ((-x, IRON), (x * 0.62, IRON), (x, IRON)):
        m.rod("trim", (dx, y - 1.4, z - 1.0), (dx, y + 1.4, z - 0.2), 0.16, IRON, "pedal_arm")
        m.box("trim", dx - 0.6, y + 1.1, z - 0.5, dx + 0.6, y + 1.9, z - 0.2, TREAD, rot=(-30, 0, 0), name="pedal", share="pedal")


def tractor_frame(m, t):
    if t.combine:
        return combine_body(m, t)
    ey, ez = t.eng
    k = 0.72 if t.garden else 1.0
    w = 2.9 if t.garden else 3.6  # half between the rails
    y1 = ey + 0.6
    # the front bolster, that the axle pivots under and weights hang on
    m.box("body", -w - 0.5, y1 - 2.6 * k, t.nose + 0.8, w + 0.5, y1 + 0.2, t.nose + 5.6 * k, EDGED, name="front_bolster")
    m.box("body", -w * 0.8, t.f.r + 0.2, t.a - 1.3 * k, w * 0.8, y1 - 0.6, t.a + 1.3 * k, EDGED, name="axle_saddle")
    for q in (-1, 1):
        m.box("body", q * w - 0.55, y1 - 2.0 * k, t.nose + 1.2, q * w + 0.55, y1 - 0.1, t.cowl + 2.0, EDGED, name="side_rail", split=16)
        for z in np.arange(t.nose + 3.0, t.cowl, 4.2):
            bolt(m, q * (w + 0.6), y1 - 1.0 * k, z, 0, 0.3)
    if not t.garden:
        m.box("trim", -3.0, y1 - 1.6, t.nose + 0.4, 3.0, y1 + 0.0, t.nose + 0.9, IRON, name="weight_bracket")
    # the bell housing and what the platform's bolted to
    zb = t.z - 5.0 * k
    m.box("body", -w - 0.2, t.floor - 3.0 * k, t.cowl - 0.6, w + 0.2, t.floor - 0.3, zb, EDGED, name="spine", split=16)
    # the platform, a step each side, and rubber on it
    f, C = t.floor, t.C - (0.4 if t.garden else 1.0)
    z0, z1 = t.c0 + 0.6, min(t.c1 - 5.0, t.z - 1.0)
    inner = t.tr - t.b.w / 2 - 0.5  # between the tires
    zt = t.z - math.sqrt(max(1.0, (t.b.r + 0.8) ** 2 - (f - t.b.r) ** 2)) if f < 2 * t.b.r else z1
    m.box("body", -C, f - 0.7, z0, C, f, min(z1, zt), EDGED, name="platform", split=16)
    m.box("trim", -C + 0.5, f, z0 + 0.4, C - 0.5, f + 0.14, min(z1, zt) - 0.3, M.on(M.rubber, M.slats((44, 45, 48), (24, 24, 26), 0.75, 0.4)), name="floor_mat", split=16)
    if z1 > zt:
        x = min(C, inner)
        m.box("body", -x, f - 0.7, zt, x, f, z1, EDGED, name="platform", split=16)
        m.box("trim", -x + 0.4, f, zt - 0.3, x - 0.4, f + 0.14, z1 - 0.3, M.on(M.rubber, M.slats((44, 45, 48), (24, 24, 26), 0.75, 0.4)), name="floor_mat", split=16)
    if not t.garden:
        steps = max(1, round((f - 4.5) / 5.0))
        for i in range(steps):
            y = f - 0.4 - (i + 1) * (f - 4.2) / (steps + 0.2)
            m.box("trim", -C - 1.4, y - 0.25, z0 + 0.6, -C + 1.8, y + 0.25, z0 + 5.4, TREAD, name="step")
        for z in (z0 + 0.8, z0 + 5.2):
            m.rod("trim", (-C + 0.4, f - 0.4, z), (-C + 0.2, 4.4, z), (0.3, 0.3), IRON, "step_rail")
        m.rod("trim", (C + 0.6, f - 1.6, z0 + 0.8), (C + 0.6, f - 1.6, z0 + 6.0), 1.5, M.flat((40, 41, 45), 0.06), "tool_box", square=True)
    pedals(m, t, 2.8 * k, z0 + 2.4, f + 0.4)
    # what the hitch and the seat are bolted to
    m.box("body", -w - 0.4, t.b.r - 1.2 * k, t.z + 1.6 * k, w + 0.4, t.b.r + 4.4 * k, t.tail - 0.4, EDGED, name="rear_housing")
    m.box("trim", -w * 0.5, t.b.r - 0.6, t.tail - 0.5, w * 0.5, t.b.r + 1.6, t.tail + 0.1, IRON, name="pto_guard")
    m.rod("trim", (0, t.b.r + 0.4, t.tail - 0.4), (0, t.b.r + 0.4, t.tail + 1.4 * k), 0.5 * k, SATIN, "pto_shaft", square=False)
    y = t.b.r + 4.4 * k
    if t.hips[0] - 2.4 > y + 0.4:
        m.box("body", -w * 0.7, y - 0.2, t.hips[1] - 2.0 * k, w * 0.7, t.hips[0] - 3.2 * k, t.hips[1] + 3.0 * k, EDGED, name="seat_box")
    # the pedestal under the dashboard
    round_box(m, "body", -2.7 * k, f, t.cowl - 0.6, 2.7 * k, t.yc - 3.0 * k, t.cowl + 2.2 * k, 0.8 * k, PAINT, "pedestal", under=False)
    m.rod("trim", (2.7 * k + 0.4, f + 2.0 * k, t.cowl + 1.4), (2.7 * k + 1.8, f + 6.4 * k, t.cowl + 2.6), 0.16, IRON, "hand_lever")
    m.box("trim", 2.7 * k + 1.5, f + 6.0 * k, t.cowl + 2.2, 2.7 * k + 2.2, f + 7.0 * k, t.cowl + 2.9, RED, name="hand_lever")


def combine_body(m, t):
    """The box everything happens in, the throat that feeds it, and a ladder up to the driver."""
    W, (z0, z1, y0, y1) = D.BODY_W, D.BODY
    # beams, and the walls (what's on `skirts` covers what's inside)
    for q in (-1, 1):
        m.box("body", q * (W - 1.2) - 0.8, y0 - 1.6, z0, q * (W - 1.2) + 0.8, y0 + 0.4, z1, EDGED, name="chassis_beam", split=16)
        m.box("body", q * (W - 0.6) - 0.5, y1 - 1.6, z0, q * (W - 0.6) + 0.5, y1, z1, EDGED, name="top_beam", split=16)
        for z in (z0 + 0.6, 6.0, 19.0, z1 - 0.8):
            m.box("body", q * (W - 0.6) - 0.5, y0, z - 0.7, q * (W - 0.6) + 0.5, y1 - 1.0, z + 0.7, EDGED, name="body_post")
        # what drives everything: pulleys and long belts down each side
        x = q * (W - 0.9)
        pul = [(26.0, 1.0, 3.4), (20.5, 12.0, 2.2), (30.0, 13.5, 3.0), (22.0, 27.0, 3.6), (32.0, 28.0, 1.8)] if q < 0 else [(28.0, 0.0, 2.6), (21.0, 9.0, 3.2), (24.0, 24.0, 2.8), (32.5, 16.0, 2.0)]
        for y, z, r in pul:
            P.tube(m, "trim", (x - 0.5, y, z), (x + 0.5, y, z), r, YELLOW if r > 3.1 else SATIN, 12, "pulley", "cpul%s" % r)
        for (ya, za, ra), (yb, zb, rb) in zip(pul, pul[1:]):
            d = math.hypot(yb - ya, zb - za)
            ny, nz = -(zb - za) / d, (yb - ya) / d
            for s in (-1, 1):
                m.rod("trim", (x + q * 0.1, ya + s * ny * ra, za + s * nz * ra), (x + q * 0.1, yb + s * ny * rb, zb + s * nz * rb), (0.18, 0.5), M.rubber, "drive_belt")
    m.box("trim", -W + 1.2, y0, z0 + 0.4, W - 1.2, y1 - 0.4, z1 - 0.6, M.flat((92, 96, 100), 0.10), name="threshing_box", split=16)
    m.box("body", -W, y1 - 0.4, z0, W, y1 + 0.2, z1, EDGED, name="top_deck", split=16)
    # the throat: a chute from the header up into it, between the front wheels
    a, b = (9.0, -31.0), (24.0, z0 + 0.6)
    pts = [(a[0] - 2.8, a[1]), (a[0] + 3.4, a[1]), (b[0] + 5.4, b[1]), (b[0] - 6.4, b[1])]
    for s in (-1, 1):
        m.panel("body", [(s * 7.0, y, z) for y, z in pts], PAINT, out=(s, 0, 0), name="feeder_side")
    for (ya, za), (yb, zb), out, mat in ((pts[1], pts[2], (0, 1, -0.4), PAINT), (pts[0], pts[3], (0, -1, 0.4), IRON)):
        m.surface("body" if mat is PAINT else "trim", [(-7.0, ya, za), (7.0, ya, za), (7.0, yb, zb), (-7.0, yb, zb)], mat, out=out, name="feeder_house")
    m.box("trim", -8.2, a[0] - 3.4, a[1] - 0.8, 8.2, a[0] + 4.0, a[1] + 0.4, IRON, name="header_plate")
    m.box("trim", -5.6, a[0] - 2.2, a[1] - 0.9, 5.6, a[0] + 2.8, a[1] - 0.7, M.void, name="feeder_mouth")
    rails(m, "trim", (5.4, 13.0, -12.0), (6.2, 11.0, -27.0), 0.8, M.flat((204, 170, 60), 0.06), "header_ram", square=False)
    # the driver's floor, and the ladder up to it on the left
    f, C = t.floor, t.C
    m.box("body", -C, f - 1.0, t.c0 + 1.0, C, f, t.c1, EDGED, name="platform", split=16)
    m.box("trim", -C + 0.6, f, t.c0 + 1.4, C - 0.6, f + 0.14, t.c1 - 0.4, M.on(M.rubber, M.slats((44, 45, 48), (24, 24, 26), 0.75, 0.4)), name="floor_mat", split=16)
    m.box("body", -C - 7.4, f - 1.0, -17.0, -C, f, -8.0, EDGED, name="landing")
    m.box("trim", -C - 7.2, f, -16.8, -C, f + 0.12, -8.2, TREAD, name="landing")
    x = -C - 6.6
    for z in (-24.0, -18.4):
        m.rod("trim", (x - 1.6, 6.0, z), (x, f + 0.4, z + (0.4 if z < -20 else 0)), (0.35, 0.3), IRON, "ladder_rail")
    for i in range(5):
        y = 7.0 + i * (f - 8.0) / 4.6
        m.box("trim", x - 2.2 + i * 0.3, y - 0.25, -24.0, x + 0.6 + i * 0.3, y + 0.25, -18.4, TREAD, name="ladder_step")
    pipe(m, "trim", [(x - 0.4, f, -8.6), (x - 0.4, f + 10.0, -8.6), (x - 0.4, f + 10.0, -16.0), (x - 0.4, f + 1.0, -17.6)], 0.32, YELLOW, "handrail")
    pipe(m, "trim", [(x, f, -25.0), (x + 0.6, f + 9.0, -24.0), (x + 5.6, f + 9.0, -24.0)], 0.32, YELLOW, "handrail")
    pedals(m, t, 2.8, t.c0 + 4.6, f + 0.4)
    m.box("body", -4.0, f, t.hips[1] - 1.6, 4.0, t.hips[0] - 4.2, t.hips[1] + 4.0, EDGED, name="seat_box")
    # where the straw comes out, at the back
    for s in (-1, 1):
        m.panel("body", [(s * (W - 0.8), y0 + 4.0, z1 - 0.6), (s * (W - 0.8), y1, z1 - 0.6), (s * (W - 0.8), y1 - 1.0, z1 + 4.0), (s * (W - 0.8), y0 + 7.0, z1 + 5.6)], PAINT, out=(s, 0, 0), name="straw_hood")
    m.surface("body", [(-W + 0.8, y1, z1 - 0.6), (W - 0.8, y1, z1 - 0.6), (W - 0.8, y1 - 1.0, z1 + 4.0), (-W + 0.8, y1 - 1.0, z1 + 4.0)], PAINT, out=(0, 1, 0.3), name="straw_hood")
    m.surface("body", [(-W + 0.8, y1 - 1.0, z1 + 4.0), (W - 0.8, y1 - 1.0, z1 + 4.0), (W - 0.8, y0 + 7.0, z1 + 5.6), (-W + 0.8, y0 + 7.0, z1 + 5.6)], PAINT, out=(0, 0, 1), name="straw_hood")
    m.box("trim", -8.0, y1 + 0.2, 35.0, -2.4, y1 + 0.8, 40.0, TREAD, name="service_step")
    for z in (-3.0, 4.0):
        m.rod("trim", (W, y1 - 0.4, z), (W + 0.0, y1 + 0.4, z), 0.3, IRON, "lug")


# ---------------------------------------------------------------- axles, and what steers them

def hubs(m, x, y, z, r=1.4, mat=CAST):
    for q in (-1, 1):
        P.tube(m, "trim", (q * (x - 1.6), y, z), (q * (x + 0.4), y, z), r, mat, 10, "hub", "fhub%s" % r)


def axle_wide(m, t):
    """A beam across the front that rocks on a pin, with a knuckle at each end."""
    y, z, k = t.f.r, t.a, 0.7 if t.garden else 1.0 if t.f.r < 9 else 1.4
    x = t.tf - t.f.w / 2 - 0.4
    top = y + 1.9 * k
    m.box("body", -x * 0.42, top - 1.0 * k, z - 1.1 * k, x * 0.42, top + 1.0 * k, z + 1.1 * k, EDGED, name="axle_beam")
    rails(m, "body", (x * 0.36, top, z), (x - 0.4, top - 0.4 * k, z), (0.8 * k, 0.8 * k), EDGED, "axle_leg")
    for i in (0.5, 0.64, 0.78):
        for q in (-1, 1):
            bolt(m, q * x * i, top + 0.9 * k, z, 1, 0.24 * k)
    P.tube(m, "trim", (0, top, z - 1.9 * k), (0, top, z + 1.9 * k), 0.7 * k, M.steel, 8, "axle_pin")
    for q in (-1, 1):
        P.tube(m, "trim", (q * (x - 0.4), y - 1.4 * k, z), (q * (x - 0.4), top + 1.4 * k, z), 0.75 * k, CAST, 8, "kingpin", "king")
        P.tube(m, "trim", (q * (x - 0.6), y, z), (q * (t.tf + 0.2), y, z), 1.0 * k, CAST, 8, "spindle", "spin")


def axle_tight(m, t):
    """Two small wheels right under the nose, on one post: a corn row fits either side."""
    y, z = t.f.r, t.a
    top = t.eng[0] - 1.0
    m.box("body", -2.2, top - 2.0, z - 2.0, 2.2, top + 0.6, z + 2.0, EDGED, name="post_head")
    P.tube(m, "body", (0, y + 1.0, z), (0, top - 1.8, z), 1.5, EDGED, 12, "front_post")
    m.box("body", -1.2, y - 1.1, z - 1.3, 1.2, y + 1.6, z + 1.3, EDGED, name="post_foot")
    P.tube(m, "trim", (-t.tight - 0.2, y, z), (t.tight + 0.2, y, z), 0.8, CAST, 8, "spindle")
    bolt(m, 0, top + 0.7, z, 1, 0.7)


def axle_drive(m, t):
    """A front axle that's driven: a diff in the middle, and gears in each hub."""
    y, z, k = t.f.r, t.a, 0.7 if t.garden else 1.0 if t.f.r < 9 else 1.5
    x = t.tf - t.f.w / 2 - 0.2
    P.tube(m, "body", (-x, y, z), (x, y, z), 1.15 * k, EDGED, 10, "axle_tube")
    P.lathe(m, "body", (0, y, z), [(-2.4 * k, 1.0 * k), (-1.4 * k, 2.2 * k), (1.4 * k, 2.3 * k), (2.6 * k, 1.1 * k)], 10, PAINT, "axle_diff")
    P.roundel(m, "trim", (0, y, z + 2.62 * k), 2, 1, 1.1 * k, CAST, "pinion")
    m.box("trim", -1.8 * k, y + 1.4 * k, z - 1.4 * k, 1.8 * k, t.eng[0] - 1.6, z + 1.4 * k, CAST, name="axle_mount")
    for q in (-1, 1):
        P.tube(m, "trim", (q * (x - 0.8 * k), y, z), (q * (x + 0.8 * k), y, z), 2.0 * k, CAST, 12, "hub_gears", "hubg")
        P.tube(m, "trim", (q * (x + 0.8 * k), y, z), (q * (t.tf + 0.4), y, z), 1.3 * k, CAST, 10, "hub_gears", "hubh")
        m.box("trim", q * x - 0.7 * k, y + 1.6 * k, z - 0.8 * k, q * x + 0.7 * k, y + 2.8 * k, z + 0.8 * k, CAST, name="kingpin", share="kingd")
    rails(m, "trim", (2.4 * k, y + 0.6, z + 1.6 * k), (x - 1.4 * k, y + 0.8, z + 1.8 * k), 0.4 * k, SATIN, "steering_ram", square=False)


def axle_sprung(m, t):
    """The same, on two rams and a pair of gas balls that take the bumps."""
    axle_drive(m, t)
    y, z, k = t.f.r, t.a, 0.7 if t.garden else 1.0 if t.f.r < 9 else 1.4
    for q in (-1, 1):
        x = q * 3.4 * k
        P.tube(m, "trim", (x, y + 1.4 * k, z + 2.4 * k), (x, t.eng[0] - 1.0, z + 2.4 * k), 0.7 * k, YELLOW, 8, "axle_ram", "aram")
        P.lathe(m, "trim", (x * 1.35, t.eng[0] - 1.6, z + 3.6 * k), [(-1.2 * k, 0.3), (-0.8 * k, 1.0 * k), (0.8 * k, 1.0 * k), (1.2 * k, 0.3)], 8, M.flat((204, 40, 36), 0.05), "gas_ball")
    rails(m, "body", (2.6 * k, y + 1.0, z + 1.0), (2.2 * k, t.eng[0] - 1.4, z + 8.0 * k), (0.5 * k, 0.9 * k), EDGED, "axle_link")


def axle_combine(m, t):
    """What a combine stands on: a square beam, and a final drive as big as a car's wheel at each end."""
    y, z = t.f.r, t.a
    x = t.tf - t.f.w / 2
    m.box("body", -x, y + 1.0, z - 2.2, x, y + 4.6, z + 2.2, EDGED, name="axle_beam", split=16)
    for q in (-1, 1):
        m.box("body", q * (x - 1.4) - 1.4, y - 2.8, z - 2.8, q * (x - 1.4) + 1.4, y + 5.2, z + 2.8, EDGED, name="final_drive")
        P.tube(m, "trim", (q * x, y, z), (q * (t.tf + 0.6), y, z), 2.4, CAST, 12, "hub", "chub")
    P.tube(m, "trim", (-x + 2, y, z), (x - 2, y, z), 0.9, M.steel, 8, "drive_shaft")


def final_plain(m, t, R=1.7, mat=None, planets=0):
    y, z, k = t.b.r, t.z, 0.62 if t.garden else 1.0
    w = 3.3 * k
    mat = mat or EDGED
    m.box("body", -w, y - 2.6 * k, z - 3.4 * k, w, y + 3.0 * k, z + 2.2 * k, mat, name="axle_centre")
    P.roundel(m, "trim", (0, y, z - 3.5 * k), 2, -1, 1.8 * k, CAST, "input_flange")
    for q in (-1, 1):
        x0, x1 = w, t.tr - t.b.w / 2 + 0.4
        P.tube(m, "body", (q * x0, y, z), (q * (x0 + (x1 - x0) * 0.62), y, z), R * 1.35 * k, mat, 12, "axle_trumpet", "trum")
        P.tube(m, "body", (q * (x0 + (x1 - x0) * 0.6), y, z), (q * x1, y, z), R * k, mat, 12, "axle_trumpet", "trum2")
        P.tube(m, "trim", (q * x1, y, z), (q * (t.tr + t.b.w * 0.2), y, z), 1.0 * k, M.steel, 10, "axle_shaft", "axsh")
        for i in range(6):
            u = math.radians(i * 60)
            bolt(m, q * (x0 + (x1 - x0) * 0.62 + 0.1), y + R * 1.12 * k * math.sin(u), z + R * 1.12 * k * math.cos(u), 0, 0.24 * k)
        if planets:
            P.tube(m, "trim", (q * x1, y, z), (q * (x1 + 1.6 * k), y, z), R * 1.7 * k, CAST, 14, "planet_gears", "plan")


def final_portal(m, t):
    """Gears in a drop box at each wheel, so the middle of it clears what's growing."""
    y, z, k = t.b.r, t.z, 0.62 if t.garden else 1.0
    up = 3.2 * k
    w = 3.2 * k
    m.box("body", -w, y - 2.0 * k + up, z - 3.0 * k, w, y + 2.4 * k + up, z + 2.2 * k, EDGED, name="axle_centre")
    x1 = t.tr - t.b.w / 2 - 0.2
    P.tube(m, "body", (-x1, y + up, z), (x1, y + up, z), 1.35 * k, EDGED, 10, "axle_tube")
    for q in (-1, 1):
        for a in (y + up, y):
            P.tube(m, "body", (q * (x1 - 1.0 * k), a, z), (q * (x1 + 0.9 * k), a, z), 2.2 * k, EDGED, 12, "drop_box", "drop")
        m.box("body", q * x1 - 0.95 * k, y, z - 2.15 * k, q * x1 + 0.85 * k, y + up, z + 2.15 * k, EDGED, name="drop_box")
        P.tube(m, "trim", (q * x1, y, z), (q * (t.tr + t.b.w * 0.2), y, z), 1.0 * k, M.steel, 10, "axle_shaft", "axsh")
        for a in range(5):
            u = math.radians(a * 45 - 90)
            bolt(m, q * (x1 + 0.95 * k), y + up + 1.75 * k * math.cos(u), z + 1.75 * k * math.sin(u), 0, 0.22 * k)


def final_combine(m, t):
    """The back axle: light, and it does the steering."""
    y, z = t.b.r, t.z
    x = t.tr - t.b.w / 2
    m.box("body", -x + 0.8, y + 1.0, z - 1.3, x - 0.8, y + 3.6, z + 1.3, EDGED, name="axle_beam", split=16)
    m.box("body", -2.6, y + 3.0, z - 2.0, 2.6, D.BODY[2] - 0.6, z + 2.0, EDGED, name="axle_post")
    for q in (-1, 1):
        P.tube(m, "trim", (q * (x - 0.8), y - 1.4, z), (q * (x - 0.8), y + 4.0, z), 0.9, CAST, 8, "kingpin", "king")
        P.tube(m, "trim", (q * (x - 0.8), y, z), (q * (t.tr + 0.2), y, z), 1.1, CAST, 8, "spindle", "spin")


def steer(m, t, ram=False):
    """From the box under the wheel to the axle: a drag link and a tie rod, or a ram."""
    k = 0.7 if t.garden else 1.0
    y, z = (t.b.r, t.z) if t.combine else (t.f.r, t.a)
    x = (t.tr - t.b.w / 2 if t.combine else t.tf - t.f.w / 2) - 0.6
    mat = SATIN if ram else IRON
    back = z + 2.2 * k * (-1 if t.combine else 1)
    m.rod("trim", (-x + 0.6, y + 0.2, back), (x - 0.6, y + 0.2, back), 0.34 * k, mat, "tie_rod", square=False)
    for q in (-1, 1):
        m.rod("trim", (q * (x - 0.2), y + 0.2, back), (q * x, y + 0.4, z), (0.34 * k, 0.5 * k), CAST, "steering_arm")
        m.box("trim", q * (x - 0.4) - 0.5 * k, y - 0.3, back - 0.5 * k, q * (x - 0.4) + 0.5 * k, y + 0.7, back + 0.5 * k, CAST, name="ball_joint", share="bj")
    if t.combine:
        for q in (-1, 1):
            pipe(m, "trim", [(q * 2.0, y + 1.6, back), (q * 2.4, y + 5.0, z - 5.0), (q * 7.0, D.BODY[2] + 0.4, 18.0)], 0.22, M.black, "steering_hose")
        return
    wy, wz = t.wheel
    top = t.floor + 2.0 * k
    if ram:
        m.rod("trim", (1.4 * k, y + 0.4, back + 0.2), (x - 1.0, y + 0.3, back), 0.62 * k, M.flat((40, 41, 45), 0.05), "steering_ram", square=False)
        for q in (-1, 1):
            pipe(m, "trim", [(q * 0.8, y + 1.0, back), (q * 1.4 * k, t.eng[0] - 2.8 * k, z + 6 * k), (q * 1.6 * k, t.eng[0] - 2.8 * k, t.cowl)], 0.2 * k, M.black, "steering_hose")
        m.box("trim", -1.4 * k, top - 0.8 * k, t.cowl + 1.0 * k, 1.4 * k, top + 1.6 * k, t.cowl + 3.0 * k, CAST, name="steering_valve")
    else:
        m.box("trim", -t.H * 0.62 - 1.0 * k, top - 1.4 * k, t.cowl + 0.6 * k, -t.H * 0.62 + 1.0 * k, top + 1.6 * k, t.cowl + 3.0 * k, CAST, name="steering_box")
        m.rod("trim", (-t.H * 0.62 - 1.0 * k, top - 1.0 * k, t.cowl + 1.6 * k), (-t.H * 0.62 - 1.0 * k, t.eng[0] - 1.6 * k, t.cowl + 1.4 * k), (0.4 * k, 0.6 * k), CAST, "pitman_arm")
        m.rod("trim", (-t.H * 0.62 - 1.4 * k, t.eng[0] - 1.4 * k, t.cowl + 1.4 * k), (-x + 0.2, y + 0.6, back), 0.3 * k, mat, "drag_link", square=False)
    m.rod("trim", (0, top + 1.0 * k, t.cowl + 1.8 * k), (0, wy - 0.4, wz - 0.4), 0.45 * k, BLACK, "steering_column", square=False)


# ---------------------------------------------------------------- the drive

def drive(m, t, four=False):
    """A tunnel of cast iron, with the clutch at one end of it and the back axle at the other; and a shaft along to the front, if that's driven."""
    k = 0.66 if t.garden else 1.0
    if t.combine:
        W, y = D.BODY_W, t.f.r
        m.box("trim", -2.6, y + 4.6, t.a - 2.4, 2.6, y + 9.6, t.a + 5.0, CAST, name="hydrostat")
        for q in (-1, 1):
            pipe(m, "trim", [(q * 1.4, y + 8.0, t.a + 5.0), (q * 5.0, 28.0, 6.0), (q * 6.0, 36.0, 14.0)], 0.5, M.black, "drive_hose")
        if four:
            m.box("trim", -2.0, t.b.r - 1.4, t.z - 4.6, 2.0, t.b.r + 1.0, t.z - 1.4, CAST, name="rear_motor")
            for q in (-1, 1):
                pipe(m, "trim", [(q * 1.0, t.b.r, t.z - 4.6), (q * 3.0, 14.0, 8.0), (q * 1.8, y + 5.6, t.a + 5.0)], 0.36, M.black, "drive_hose")
        return
    ey, ez = t.eng
    y0, z0, z1 = min(ey, t.b.r - 1.0), t.cowl + 2.4 * k, t.z - 3.2 * k
    P.tube(m, "trim", (0, y0 + 2.4 * k, z0 - 2.2 * k), (0, y0 + 2.4 * k, z0), 2.5 * k, CAST, 12, "clutch_housing")
    m.box("trim", -2.4 * k, y0 - 0.2 * k, z0, 2.4 * k, y0 + 3.6 * k, z1, CAST, name="gear_tunnel", split=16)
    for z in np.arange(z0 + 1.4, z1 - 0.6, 2.8 * k):
        m.box("trim", -2.6 * k, y0 - 0.3 * k, z - 0.25, 2.6 * k, y0 + 3.7 * k, z + 0.25, CAST, name="tunnel_rib", share="trib")
        for q in (-1, 1):
            bolt(m, q * 2.7 * k, y0 + 1.2 * k, z + 0.9 * k, 0, 0.26 * k)
    m.rod("trim", (2.0 * k, y0 + 3.0 * k, z1 - 1.0), (3.4 * k, y0 + 5.6 * k, z1 - 1.8), 0.18, IRON, "pto_lever")
    if four:
        y = t.f.r
        m.box("trim", 0.6 * k, y0 - 2.0 * k, z0 + 0.4, 3.4 * k, y0 + 0.2, z0 + 3.0 * k, CAST, name="drop_box")
        m.rod("trim", (1.6 * k, y0 - 1.0 * k, z0 + 0.6), (0.4, y + 0.2, t.a + 2.8 * k), 0.55 * k, M.steel, "front_shaft", square=False)
        for a in ((1.6 * k, y0 - 1.0 * k, z0 + 0.2), (0.4, y + 0.2, t.a + 3.0 * k)):
            m.box("trim", a[0] - 0.8 * k, a[1] - 0.8 * k, a[2] - 0.5 * k, a[0] + 0.8 * k, a[1] + 0.8 * k, a[2] + 0.5 * k, YELLOW, name="u_joint", share="uj")


def gearbox(m, L, mat, w=5.2, h=5.2, ribs=False):
    """Zero's the engine's back, at its foot, as with cars' gearboxes."""
    m.box("trim", -2.8, 0.4, 0.0, 2.8, 5.4, 0.7, mat, name="bell_housing")
    m.box("trim", -w / 2, 0.2, 0.7, w / 2, h, L, mat, name="gearbox")
    if ribs:
        for z in np.arange(1.6, L - 0.4, 1.4):
            m.box("trim", -w / 2 - 0.2, 0.0, z - 0.2, w / 2 + 0.2, h + 0.2, z + 0.2, mat, name="gearbox_rib", share="gbr")
    P.tube(m, "trim", (0, 2.4, L), (0, 2.4, L + 1.2), 1.0, M.steel, 8, "output_shaft")


def gearbox_crash(m):
    gearbox(m, 6.0, M.flat((64, 92, 60), 0.10), ribs=True)
    m.box("trim", -1.2, 5.2, 2.4, 1.2, 6.2, 4.6, IRON, name="shift_tower")
    for x, c in ((-0.6, (204, 40, 36)), (0.6, (238, 186, 32))):
        m.rod("trim", (x, 6.0, 3.6), (x * 2.4, 10.6, 5.2), 0.2, IRON, "shift_lever")
        m.box("trim", x * 2.4 - 0.45, 10.4, 4.8, x * 2.4 + 0.45, 11.3, 5.7, M.flat(c, 0.04), name="lever_knob")


def gearbox_powershift(m):
    gearbox(m, 7.6, M.flat((120, 124, 130), 0.08), 5.8, 5.6)
    for i in range(4):
        for q in (-1, 1):
            m.box("trim", q * 2.9 - 0.2, 1.4 + i * 0.95, 2.2, q * 2.9 + 0.35, 2.0 + i * 0.95, 5.8, M.flat((38, 40, 44), 0.05), name="solenoid", share="sol")
    m.box("trim", -1.8, 5.6, 2.0, 1.8, 6.4, 6.0, M.flat((40, 90, 190), 0.05), name="valve_block")
    pipe(m, "trim", [(-2.9, 4.6, 2.0), (-3.6, 4.0, 0.6), (-3.4, 2.0, -2.0)], 0.22, M.black, "oil_line")


def gearbox_hydro(m):
    """No gears: a pump at one end pushes oil through a motor at the other."""
    m.box("trim", -2.6, 0.8, 0.0, 2.6, 5.0, 0.6, CAST, name="bell_housing")
    P.tube(m, "trim", (0, 2.8, 0.6), (0, 2.8, 3.0), 2.3, M.flat((186, 150, 52), 0.07), 12, "hydro_pump", "hyp")
    m.box("trim", -2.5, 0.6, 3.0, 2.5, 5.0, 4.0, CAST, name="hydro_plate")
    P.tube(m, "trim", (0, 2.8, 4.0), (0, 2.8, 5.8), 1.9, M.flat((186, 150, 52), 0.07), 12, "hydro_motor", "hym")
    P.tube(m, "trim", (2.6, 2.2, 1.0), (2.6, 2.2, 3.0), 0.8, M.flat((226, 226, 220), 0.03), 8, "oil_filter")
    P.tube(m, "trim", (0, 2.6, 5.8), (0, 2.6, 6.8), 0.9, M.steel, 8, "output_shaft")


def diff_lock(m):
    """In a tractor's back axle there's only this to see: a pedal, and what it pushes in."""
    P.lathe(m, "trim", (0, 0, 0), [(-2.2, 1.0), (-1.2, 2.2), (1.2, 2.3), (1.8, 1.8)], 10, CAST, "differential")
    P.roundel(m, "trim", (0, 0, 1.85), 2, 1, 1.8, YELLOW, "diff_cover")
    m.rod("trim", (2.0, 0.6, -0.4), (3.4, 1.0, -1.6), 0.24, YELLOW, "lock_rod")


def diff_open(m):
    P.lathe(m, "trim", (0, 0, 0), [(-2.2, 1.0), (-1.2, 2.2), (1.2, 2.3), (1.8, 1.8)], 10, CAST, "differential")
    P.roundel(m, "trim", (0, 0, 1.85), 2, 1, 1.8, CAST, "diff_cover")


def brake_band(m):
    P.tube(m, "trim", (-0.9, 0, 0), (0.5, 0, 0), 3.0, M.on(CAST, M.slats((86, 88, 94), (60, 62, 66), 1.0, 0.5, vertical=True)), 14, "brake_drum")
    m.ring("trim", (-0.2, 0, 0), 3.0, 3.35, 0.45, 14, RUST, 0, "brake_band", "band")
    m.box("trim", -0.6, 3.0, -0.8, 0.2, 4.4, 0.8, IRON, name="band_clamp")


def brake_wet(m):
    P.tube(m, "trim", (-0.7, 0, 0), (0.9, 0, 0), 3.2, CAST, 16, "wet_brake")
    for i in range(8):
        u = math.radians(i * 45)
        bolt(m, -0.8, 2.7 * math.cos(u), 2.7 * math.sin(u), 0, 0.28)
    pipe(m, "trim", [(-0.2, 3.0, 0.4), (0.4, 4.2, 0.8), (1.6, 4.4, 0.8)], 0.2, M.steel, "brake_line")


# ---------------------------------------------------------------- tanks

def tank_dash(m, t):
    """Up under the back of the hood, where it can run down to the engine."""
    if t.combine:
        W = D.BODY_W
        round_box(m, "body", -W + 1.4, 22.0, 26.0, W - 1.4, 30.0, 35.0, 1.2, PAINT, "fuel_tank")
        P.tube(m, "trim", (-W + 3.4, 30.0, 33.0), (-W + 3.4, 31.4, 33.0), 1.0, BLACK, 10, "fuel_cap")
        return
    k = 0.62 if t.garden else 1.0
    y = t.yc - 5.0 * k
    round_box(m, "body", -t.H * 0.72, y, t.cowl - 5.4 * k, t.H * 0.72, t.yc - 0.9 * k, t.cowl - 0.6, 1.3 * k, PAINT, "fuel_tank")
    P.tube(m, "trim", (0, t.yc - 1.0 * k, t.cowl - 2.6 * k), (0, t.yc + 0.9 * k, t.cowl - 2.6 * k), 0.85 * k, SATIN, 10, "fuel_cap")


def tank_saddle(m, t):
    """One each side, under the platform: more fuel than anybody can plow in a day."""
    k = 0.6 if t.garden else 1.0
    if t.combine:
        W = D.BODY_W
        for q in (-1, 1):
            round_box(m, "body", q * (W - 2.6) - 2.4, 5.6, 2.0, q * (W - 2.6) + 2.4, 14.0, 18.0, 1.4, PAINT, "fuel_tank")
            P.tube(m, "trim", (q * (W - 2.6), 14.0, 5.0), (q * (W - 2.6), 15.2, 5.0), 1.0, YELLOW, 10, "fuel_cap", "fcap")
        return
    y1 = t.floor - 1.0 * k
    y0 = max(2.6, y1 - 6.6 * k)
    z0, z1 = t.c0 + (0.0 if t.garden else 6.4), t.z - t.b.r - 0.6 if t.z - t.b.r - 0.6 > t.c0 + 9.0 else t.c0 + 11.0 * k
    x = 5.2 * k
    for q in (-1, 1):
        round_box(m, "body", q * x - 1.8 * k, y0, z0 - 2.0, q * x + 2.6 * k, y1, z1 - 1.0, 0.9 * k, PAINT, "fuel_tank")
        m.box("trim", q * x - 2.0 * k, y0 + 0.4, (z0 + z1) / 2 - 1.8, q * x + 2.8 * k, y1 + 0.1, (z0 + z1) / 2 - 1.2, SATIN, name="tank_strap")
        P.tube(m, "trim", (q * (x + 2.6 * k), y1 - 1.4 * k, z0 - 0.6), (q * (x + 3.4 * k), y1 - 1.4 * k, z0 - 0.6), 0.7 * k, YELLOW, 8, "fuel_cap", "fcap")


def tank_barrel(m, t):
    """An oil drum on straps. It holds a lot, and it was free."""
    drum = M.on(M.flat((44, 96, 150), 0.12), M.slats((52, 106, 162), (32, 78, 126), 3.0, 0.4, vertical=True))
    k = 0.66 if t.garden else 1.0
    if t.combine:
        y, z, x = D.BODY[3] + 3.6, 37.4, 5.6
        P.tube(m, "trim", (-x, y, z), (x, y, z), 3.2, drum, 14, "drum")
    else:
        y, z, x = t.yc + 2.6 * k, t.cowl - 3.6 * k, 4.6 * k
        P.tube(m, "trim", (-x, y, z), (x, y, z), 2.8 * k, drum, 14, "drum")
        for q in (-1, 1):
            m.box("trim", q * 2.8 * k - 0.4, t.yc - 0.4, z - 2.4 * k, q * 2.8 * k + 0.4, y - 1.4 * k, z + 2.4 * k, IRON, name="drum_cradle")
    r = 3.2 if t.combine else 2.8 * k
    for q in (-0.5, 0.5):
        m.ring("trim", (q * x, y, z), r, r + 0.18, 0.35, 14, SATIN, 0, "drum_strap", "dstrap")
    P.tube(m, "trim", (x * 0.8, y + r - 0.2, z), (x * 0.8, y + r + 0.7, z), 0.7, YELLOW, 8, "fuel_cap")


# ---------------------------------------------------------------- exhausts: up through the hood, mostly

def stack_at(t):
    """Where a stack comes up: its foot, x and z, and how high it stands."""
    if t.combine:
        return 5.4, 15.0, t.yc, t.yc + 11.0
    k = 0.7 if t.garden else 1.0
    return t.H * 0.55, t.nose + (t.cowl - t.nose) * 0.42, t.top_at(t.nose + (t.cowl - t.nose) * 0.42), t.top_at(t.nose) + 17.0 * k


def manifold(m, t, x, z, y, r, mat=RUST):
    """From the engine's side out and up to the foot of the stack."""
    ey, ez = t.eng
    out = t.H - 0.9
    pipe(m, "trim", [(3.6 if not t.garden else 3.0, ey + 3.8, ez), (out, ey + 4.2, ez), (x, min(y - 1.6, ey + 7.0), z), (x, y, z)], r, mat, "manifold")


def cap(m, x, y, z, r, mat=SATIN):
    """A rain cap: a flap the exhaust holds open (on `move`)."""
    P.tube(m, "trim", (x, y - 0.5, z), (x, y + 0.02, z), r + 0.16, mat, 10, "stack_lip")
    m.box("move", x - r - 0.2, y + 0.06, z - r - 0.2, x + r + 0.2, y + 0.3, z + r + 0.2, mat, name="rain_cap")
    m.box("move", x - 0.3, y + 0.1, z + r, x + 0.3, y + 0.7, z + r + 1.0, IRON, name="cap_weight")


def exhaust_stack(m, t):
    x, z, y, top = stack_at(t)
    k = 0.7 if t.garden else 1.0
    manifold(m, t, x, z, y, 0.7 * k)
    P.tube(m, "trim", (x, y - 1.0, z), (x, top, z), 0.8 * k, BLACK, 10, "stack")
    cap(m, x, top, z, 0.8 * k)


def exhaust_can(m, t):
    x, z, y, top = stack_at(t)
    k = 0.7 if t.garden else 1.0
    manifold(m, t, x, z, y, 0.7 * k)
    P.tube(m, "trim", (x, y - 1.0, z), (x, y + 2.6 * k, z), 0.75 * k, BLACK, 10, "stack")
    P.tube(m, "trim", (x, y + 2.4 * k, z), (x, y + 10.6 * k, z), 1.9 * k, BLACK, 14, "stack_muffler")
    for a in (3.0, 9.8):
        m.ring("trim", (x, y + a * k, z), 1.9 * k, 2.1 * k, 0.25 * k, 14, IRON, 1, "muffler_band", "mband")
    P.tube(m, "trim", (x, y + 10.6 * k, z), (x, top, z), 0.75 * k, BLACK, 10, "stack")
    m.rod("trim", (x, top - 0.4, z), (x, top + 1.2 * k, z + 1.2 * k), 0.75 * k, BLACK, "stack_end", square=False)


def exhaust_chrome(m, t):
    x, z, y, top = stack_at(t)
    k = 0.7 if t.garden else 1.0
    if not t.combine:
        x = t.H + 1.9 * k
        z = t.cowl - 1.0 * k
    base = t.eng[0] + 4.2
    pipe(m, "trim", [(3.4, base, t.eng[1]), (t.H - 0.6, base, t.eng[1]), (x, base + 0.6, z - 1.6), (x, base + 3.0, z)], 0.8 * k, RUST, "manifold")
    P.tube(m, "trim", (x, base + 2.6, z), (x, top, z), 0.95 * k, M.chrome, 12, "stack")
    P.tube(m, "trim", (x, base + 5.0, z), (x, top - 6.0 * k, z), 1.6 * k, M.on(M.chrome, M.dots((24, 24, 27), [(u / 8 + 0.06, v / 6 + 0.08) for u in range(8) for v in range(6)], 0.28)), 14, "heat_shield")
    m.rod("trim", (x, top - 0.6, z), (x + 0.2, top + 1.6 * k, z + 1.6 * k), 0.95 * k, M.chrome, "stack_end", square=False)


def exhaust_pulling(m, t):
    """Straight up from the turbo, as wide as it'll go, with a bow tie in it for when the turbo lets go."""
    x, z, y, top = stack_at(t)
    k = 0.7 if t.garden else 1.0
    manifold(m, t, 0, z, y, 0.9 * k, M.chrome)
    P.tube(m, "trim", (0, y - 0.6, z), (0, top - 3.0 * k, z), 1.35 * k, M.chrome, 14, "stack")
    for i, (h, r) in enumerate(((3.0, 1.55), (1.6, 1.85), (0.0, 2.2))):
        P.tube(m, "trim", (0, top - (h + 1.6) * k, z), (0, top - h * k, z), r * k, M.chrome, 14, "stack_flare")
    m.box("trim", -1.6 * k, top - 0.1, z - 0.18, 1.6 * k, top + 0.1, z + 0.18, RED, name="stack_bolt")
    m.box("trim", -0.18, top - 0.1, z - 1.6 * k, 0.18, top + 0.1, z + 1.6 * k, RED, name="stack_bolt")


def exhaust_low(m, t):
    """Under the frame and out of the side, where the smoke isn't in anybody's face."""
    k = 0.66 if t.garden else 1.0
    ey, ez = t.eng
    if t.combine:
        pipe(m, "trim", [(3.4, ey + 4.0, ez), (6.4, ey + 4.0, ez), (6.4, ey + 4.0, 34.0)], 0.9, RUST, "manifold")
        P.tube(m, "trim", (6.4, ey + 4.0, 34.0), (6.4, ey + 4.0, 41.0), 1.8, BLACK, 12, "muffler")
        P.tube(m, "trim", (6.4, ey + 4.0, 41.0), (6.4, ey + 4.0, 44.0), 0.9, BLACK, 10, "tailpipe")
        return
    y = max(3.4 * k, t.f.r - 0.6)
    x = t.H * 0.92
    pipe(m, "trim", [(3.2, ey + 3.6, ez), (x, ey + 3.0, ez), (x, y, ez + 1.0), (x, y, ez + 3.0)], 0.65 * k, RUST, "manifold")
    P.tube(m, "trim", (x, y, ez + 2.8), (x, y, ez + 8.6 * k), 1.5 * k, BLACK, 12, "muffler")
    P.tube(m, "trim", (x, y, ez + 8.4 * k), (x, y, ez + 11.0 * k), 0.65 * k, BLACK, 10, "tailpipe")


def _end(f):
    def g(t):
        x, z, y, top = stack_at(t)
        return f(t, x, z, y, top, 0.7 if t.garden else 1.0)
    return g


TIPS = {
    "farm_exhaust_stack": _end(lambda t, x, z, y, top, k: [(x, top, z)]), "farm_exhaust_can": _end(lambda t, x, z, y, top, k: [(x, top + 0.8, z + 0.8)]),
    "farm_exhaust_chrome": _end(lambda t, x, z, y, top, k: [((x if t.combine else t.H + 1.9 * k), top + 1.2, (z if t.combine else t.cowl - 1.0 * k) + 1.2)]),
    "farm_exhaust_pulling": _end(lambda t, x, z, y, top, k: [(0, top, z)]),
    "farm_exhaust_low": lambda t: [(6.4, t.eng[0] + 4.0, 44.0)] if t.combine else [(t.H * 0.92, max(3.4 * (0.66 if t.garden else 1), t.f.r - 0.6), t.eng[1] + 11.0 * (0.66 if t.garden else 1))],
}
