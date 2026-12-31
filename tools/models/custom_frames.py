"""The frames custom cars are built on, bare: rails, crossmembers, a floor, a firewall, and what everything bolts to."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from kit import S, grain, noise, smooth

HOLE = (15, 15, 17)


def coated(c, rough=0.07, holes=0.0, ribs=0.0, along="a"):
    """Painted or bare steel, with lightening holes punched every `holes` pixels, or pressed ribs."""
    base = M.flat(c, rough)
    c = M.col(c)

    def f(F, rgba):
        base(F, rgba)
        k = 1 + 0.10 * (noise(F.P, 3.0, 7) - 0.5) + 0.06 * (noise(F.P, 0.9, 8) - 0.5)
        rgba[..., :3] *= k[..., None]
        long, across, L, H = (F.a, F.b, F.w, F.h) if F.w >= F.h else (F.b, F.a, F.h, F.w)
        if holes and H >= 1.2 and L > holes and abs(F.n[0]) > 0.6:
            q = np.mod(long - L / 2 + holes / 2, holes) - holes / 2
            e = np.hypot(np.maximum(np.abs(q) - 0.45, 0), across - H / 2)
            r = min(H * 0.30, 0.8)
            rgba[e < r, :3] = HOLE
            rgba[(e >= r) & (e < r + 0.28) & (across > H / 2), :3] *= 1.18
        if ribs and L > 3 and H > 2 and abs(F.n[1]) > 0.6:
            q = np.mod(F.x, ribs) / ribs
            rgba[..., :3] *= np.where(q < 0.5, 1.07, 0.93)[..., None]
            rgba[(np.abs(q) < 0.10) | (np.abs(q - 0.5) < 0.10), :3] *= 0.86
    return f


BLACK, GREY, RAW, OXIDE, GALV = (43, 44, 48), (112, 116, 122), (168, 171, 178), (128, 52, 38), (142, 146, 150)


def bolt(m, x, y, z, ax=1, s=0.36, mat=None):
    r = np.full(3, s)
    r[ax] = 0.2
    m.box("trim", *(np.array((x, y, z)) - r), *(np.array((x, y, z)) + r), mat or M.flat((176, 179, 186), 0.04, edged=False), name="bolt", share="bolt%d%s" % (ax, s))


def rails(m, path, hw, hh, mat, bone="trim", sides=(-1, 1)):
    """A rail each side through (z, y, x) points."""
    for s in sides:
        for a, b in zip(path, path[1:]):
            m.rod(bone, (s * a[2], a[1], a[0]), (s * b[2], b[1], b[0]), (hh, hw), mat, "frame_rail")
        for a in path[1:-1]:  # a gusset over each joint
            m.box(bone, s * a[2] - hw - 0.12, a[1] - hh * 0.8, a[0] - 0.9, s * a[2] + hw + 0.12, a[1] + hh * 0.8, a[0] + 0.9, mat, name="gusset")


def tube(m, a, b, r, mat, bone="trim", name="tube"):
    m.rod(bone, a, b, r, mat, name, square=False)


def tower(m, x, y, z, h, mat, lean=0.9):
    """What a suspension's top bolts to, each side."""
    for s in (-1, 1):
        for q in (-1, 1):
            m.rod("trim", (s * x, y, z + q * 1.7), (s * (x - lean), y + h, z + q * 0.9), (0.35, 0.5), mat, "tower")
        m.box("trim", s * (x - lean) - 1.3, y + h - 0.2, z - 1.5, s * (x - lean) + 1.3, y + h + 0.35, z + 1.5, mat, name="tower_top")
        bolt(m, s * (x - lean) + 0.8, y + h + 0.45, z + 0.8)
        bolt(m, s * (x - lean) - 0.8, y + h + 0.45, z - 0.8)


def pan(m, W, y, z0, z1, mat, tunnel=True, th=2.2, sills=True):
    """The floor, pressed with ribs, a tunnel down its middle for the transmission, and sills along its edges."""
    m.box("trim", -W, y - 0.5, z0, W, y, z1, {"*": mat, "down": M.flat((36, 37, 40), 0.1, edged=False)}, name="floor", split=15)
    if tunnel:
        m.box("trim", -1.7, y, z0, 1.7, y + th, z1, mat, name="tunnel", split=15)
        for s in (-1, 1):
            m.box("trim", s * 1.7 - 0.45, y, z0, s * 1.7 + 0.45, y + th - 0.6, z1, mat, name="tunnel", split=15)
    if sills:
        for s in (-1, 1):
            m.box("trim", s * W - 0.7, y - 1.1, z0, s * W + 0.7, y + 1.3, z1, coated((92, 95, 100), holes=5.0), name="sill", split=15)
    n = max(1, int((z1 - z0) / 12))
    for i in range(n):
        z = z0 + (z1 - z0) * (i + 0.62) / n
        for s in (-1, 1):
            m.box("trim", s * W * 0.55 - W * 0.32, y, z - 0.6, s * W * 0.55 + W * 0.32, y + 0.8, z + 0.6, coated((104, 107, 112), holes=3.0), name="seat_mount")
            bolt(m, s * W * 0.55 - W * 0.2, y + 0.9, z)
            bolt(m, s * W * 0.55 + W * 0.2, y + 0.9, z)


def firewall(m, W, y, top, z, mat):
    def holes(F, rgba):
        mat(F, rgba)
        if abs(F.n[2]) > 0.6:
            for x, yy, r in ((-W * 0.55, y + 4.6, 0.9), (W * 0.2, y + 5.4, 0.6), (W * 0.62, y + 3.4, 0.7), (-W * 0.2, y + 2.6, 0.5)):
                d = np.hypot(F.x - x, F.y - yy)
                rgba[d < r + 0.35, :3] = (60, 61, 65)
                rgba[d < r, :3] = HOLE
            q = np.abs(np.mod(F.x + 60, 4.4) - 2.2)
            rgba[(q < 0.25) & (F.y > y + 0.8) & (F.y < top - 1.4), :3] *= 0.84
            rgba[(np.abs(q - 0.5) < 0.25) & (F.y > y + 0.8) & (F.y < top - 1.4), :3] *= 1.1
    m.box("trim", -W, y, z - 0.35, W, top - 1.2, z + 0.35, holes, name="firewall")
    m.box("trim", -W - 0.3, top - 1.4, z - 0.8, W + 0.3, top - 0.7, z + 0.8, mat, name="firewall_top")
    m.box("trim", W * 0.45 - 1.3, top - 4.4, z - 0.5, W * 0.45 + 1.3, top - 3.4, z - 0.3, M.on(M.flat((196, 198, 202), 0.03), M.slats((60, 60, 64), (196, 198, 202), 0.5, 0.25)), name="vin_plate")


def nose_hoop(m, W, y0, y1, z, mat, r=0.45):
    """The radiator support."""
    x = W - 4.2
    for s in (-1, 1):
        m.box("trim", s * x - r, y0, z - r, s * x + r, y1, z + r, mat, name="rad_support")
    m.box("trim", -x - r, y1 - 0.2, z - r - 0.15, x + r, y1 + 0.7, z + r + 0.15, mat, name="rad_support")
    m.box("trim", -0.7, y1 + 0.7, z - 0.4, 0.7, y1 + 1.0, z + 0.4, M.steel, name="hood_latch")


def horns(m, x, y, z, d, L, mat):
    """The stubs a bumper bolts to, each side; d is -1 at the front and 1 at the back."""
    for s in (-1, 1):
        a, b = sorted((z, z - d * L))
        m.box("trim", s * x - 0.75, y - 0.9, a, s * x + 0.75, y + 0.9, b, mat, name="bumper_horn")
        m.box("trim", s * x - 1.2, y - 1.3, z - 0.15, s * x + 1.2, y + 1.3, z + 0.15, mat, name="bumper_plate")
        bolt(m, s * x - 0.7, y + 0.8, z + d * 0.2, 2)
        bolt(m, s * x + 0.7, y - 0.8, z + d * 0.2, 2)


def lines(m, x, y, z0, z1, x2=None):
    """Fuel and brake lines clipped along a rail."""
    x2 = x if x2 is None else x2
    m.rod("trim", (x, y, z0), (x2, y, z1), 0.14, M.flat((176, 118, 66), 0.05, edged=False), "brake_line")
    m.rod("trim", (x - 0.4, y - 0.35, z0 + 2), (x2 - 0.4, y - 0.35, z1 - 1), 0.17, M.flat((60, 62, 68), 0.05, edged=False), "fuel_line")
    for i in range(3):
        z = z0 + (z1 - z0) * (i + 0.5) / 3
        m.box("trim", x - 0.75, y - 0.65, z - 0.3, x + 0.3, y + 0.3, z + 0.3, M.black, name="line_clip")


def mounts(m, f, x, y, mat):
    """Engine mounts and the crossmember under it, and the transmission's."""
    z = f.engine
    m.box("trim", -x, y - 0.5, z + 2.0, x, y + 0.7, z + 3.6, mat, name="cross_member")
    for s in (-1, 1):
        m.box("trim", s * (x - 1.3) - 0.8, y + 0.4, z - 0.8, s * (x - 1.3) + 0.8, y + 1.7, z + 0.8, mat, name="engine_mount")
        m.box("trim", s * (x - 1.5) - 0.7, y + 1.7, z - 0.7, s * (x - 1.5) + 0.7, y + 2.4, z + 0.7, M.rubber, name="engine_mount_rubber")
        bolt(m, s * (x - 1.5), y + 2.5, z)


def outriggers(m, x0, x1, y, zs, mat):
    """Arms from the rails out to the body, with rubber body mounts on them."""
    for z in zs:
        for s in (-1, 1):
            m.rod("trim", (s * x0, y, z), (s * x1, y, z), (0.6, 0.6), mat, "outrigger")
            m.box("trim", s * (x1 - 0.9) - 0.8, y + 0.6, z - 0.8, s * (x1 - 0.9) + 0.8, y + 1.1, z + 0.8, M.rubber, name="body_mount")
            bolt(m, s * (x1 - 0.9), y + 1.2, z)


def cross(m, x, y, z, mat, r=0.55, drop=0.0):
    if drop:
        for s in (-1, 1):
            m.rod("trim", (s * x, y, z), (s * x * 0.5, y - drop, z), r, mat, "cross_member", square=False)
        m.rod("trim", (-x * 0.5, y - drop, z), (x * 0.5, y - drop, z), r, mat, "cross_member", square=False)
    else:
        m.rod("trim", (-x, y, z), (x, y, z), r, mat, "cross_member", square=False)


def car_path(f, x, front=None, back=None, wide=None):
    """A car's rails: low between the wheels, kicked up over the axles, and in at the ends."""
    s, (za, zb) = f.size, f.axles
    front, back, wide = front or x, back or x, wide or x
    y, up = s.rail + 0.9, s.r + 1.6
    return [(f.nose + 1.6, up, front), (za - 1.0, up, front), (f.cowl - 1.4 if za > f.cowl - 9 else za + 6.5, y, wide), (f.bulk - 1.0, y, wide), (zb - 1.6, up + 0.4, back),
            (f.tail - 1.6, up + 0.4, back)]


def common(m, f, mat, x, rad=True):
    s = f.size
    up = s.r + 1.6
    if rad:
        nose_hoop(m, s.W, up - 1, f.front.nose - 1.6, f.nose + 3.0, mat)
    horns(m, x, up, f.nose + 0.9, -1, 2.4, mat)
    horns(m, x, up + 0.4, f.tail - 0.9, 1, 2.4, mat)
    firewall(m, s.W - 1.6, s.floor, s.belt, f.cowl + 0.4, mat)


def micro(m, f):
    s, mat = f.size, coated(GALV, holes=4.5)
    path = car_path(f, 5.4)
    rails(m, path, 0.75, 0.95, mat)
    pan(m, s.W - 1.5, s.floor, f.cowl, f.bulk + 1.0, coated((132, 136, 140), ribs=2.4), th=1.8)
    common(m, f, mat, 5.4)
    for z in (f.nose + 5.4, f.cowl + 8, f.bulk + 1.5, f.tail - 3):
        cross(m, 5.4, s.rail + (0.9 if f.cowl < z < f.bulk else 3.2), z, mat, 0.5)
    mounts(m, f, 5.4, s.rail + 1.4, mat)
    tower(m, 6.8, s.r + 1.0, f.axles[0], 4.2, mat)
    tower(m, 6.8, s.r + 1.4, f.axles[1], 3.6, mat)
    lines(m, -4.4, s.rail + 1.4, f.cowl, f.bulk)


def compact(m, f):
    """A pressed-steel platform, the way small cars are made: the floor is the frame."""
    s, mat = f.size, coated(GREY, holes=5.0)
    path = car_path(f, 5.8)
    rails(m, path, 0.9, 0.95, mat)
    pan(m, s.W - 1.5, s.floor, f.cowl, f.bulk + 1.4, coated((120, 124, 131), ribs=3.0), th=2.0)
    common(m, f, mat, 5.8)
    # pressed inner wings at the front, and wheel tubs behind
    for q in (-1, 1):
        for z0, z1, y1 in ((f.nose + 3.4, f.axles[0] - 1.4, 9.4), (f.axles[0] + 1.4, f.cowl, 10.6)):
            m.box("trim", q * 6.6 - 0.25, s.r + 0.6, z0, q * 6.6 + 0.25, y1, z1, coated((116, 120, 127), holes=3.2), name="inner_wing")
    cross(m, 5.8, s.r + 1.8, f.nose + 5.4, mat)
    cross(m, 5.8, s.r + 2.0, f.tail - 3.0, mat)
    cross(m, 5.8, s.rail + 0.6, f.cowl + 9.0, mat)
    m.box("trim", -6.0, s.floor, f.bulk - 1.2, 6.0, s.floor + 2.4, f.bulk + 1.2, coated((112, 116, 123), holes=3.0), name="seat_step")
    mounts(m, f, 5.8, s.rail + 1.4, mat)
    tower(m, 7.0, s.r + 1.0, f.axles[0], 4.8, mat)
    tower(m, 7.0, s.r + 1.4, f.axles[1], 4.4, mat)
    lines(m, -4.8, s.rail + 1.5, f.cowl, f.bulk)


def midsize(m, f, extra=()):
    """A perimeter frame: rails out at the sills, in at the ends, with torque boxes between."""
    s, mat = f.size, coated(BLACK, holes=6.0)
    path = car_path(f, 6.4, wide=9.6)
    rails(m, path, 0.95, 1.05, mat)
    pan(m, s.W - 1.6, s.floor, f.cowl, f.bulk + 1.6, coated((94, 97, 103), ribs=3.2))
    common(m, f, mat, 6.4)
    for z in (f.cowl - 1.0, f.bulk - 0.6):
        for q in (-1, 1):
            m.box("trim", q * 8.0 - 2.4, s.rail + 0.2, z - 1.6, q * 8.0 + 2.4, s.rail + 1.7, z + 1.6, mat, name="torque_box")
            bolt(m, q * 9.0, s.rail + 1.8, z)
            bolt(m, q * 7.0, s.rail + 1.8, z)
    cross(m, 6.4, s.r + 1.6, f.nose + 5.6, mat, 0.7)
    cross(m, 6.4, s.r + 2.0, f.axles[1] + 6.4, mat, 0.6)
    cross(m, 9.6, s.rail + 0.9, f.cowl + 10.5, mat, 0.6, drop=0.4)
    for z in extra:
        cross(m, 9.6, s.rail + 0.9, z, mat, 0.7, drop=0.4)
    mounts(m, f, 6.4, s.rail + 1.6, mat)
    tower(m, 7.8, s.r + 1.0, f.axles[0], 5.0, mat)
    tower(m, 7.8, s.r + 1.6, f.axles[1], 4.6, mat)
    outriggers(m, 6.4, 10.4, s.r + 2.0, (f.tail - 4.4,), mat)
    lines(m, -8.2, s.rail + 1.5, f.cowl + 1, f.bulk)


def limo(m, f):
    midsize(m, f, [f.cowl + 21, f.cowl + 31.5, f.cowl + 42])
    # it's a midsize frame cut in two with a new middle let in: doubled rails, and the welds to show for it
    s, mat = f.size, coated((66, 68, 74), holes=4.0)
    a, b = f.cowl + 16.5, f.cowl + 42.5
    for q in (-1, 1):
        m.box("trim", q * 9.6 - 1.2, s.rail - 0.9, a, q * 9.6 + 1.2, s.rail + 0.1, b, mat, name="stretch_rail", split=13)
        for z in (a, b):
            m.box("trim", q * 9.6 - 1.25, s.rail - 0.6, z - 0.3, q * 9.6 + 1.25, s.rail + 2.1, z + 0.3, M.flat((150, 140, 128), 0.25), name="weld")
        for i in range(3):
            z = a + (b - a) * (i + 0.5) / 3
            m.rod("trim", (q * 9.4, s.rail, z - 3.6), (q * 2.6, s.rail, z + 3.6), (0.45, 0.5), mat, "brace")


def cruiser(m, f):
    """An X-frame: the rails run in to meet at the middle, and out again."""
    s, mat = f.size, coated((36, 37, 41), holes=0)
    up, y = s.r + 1.6, s.rail + 0.9
    mid = (f.cowl + f.bulk) / 2
    path = [(f.nose + 1.6, up, 6.6), (f.axles[0] - 1, up, 6.6), (f.axles[0] + 7.4, y, 5.8), (mid - 3.4, y, 1.9), (mid + 3.4, y, 1.9), (f.bulk - 1.6, y, 6.4),
            (f.axles[1] - 1.8, up + 0.4, 6.8), (f.tail - 1.6, up + 0.4, 6.8)]
    rails(m, path, 1.0, 1.2, mat)
    m.box("trim", -3.4, y - 1.3, mid - 3.6, 3.4, y - 0.9, mid + 3.6, coated((60, 62, 67), holes=2.6), name="x_plate")
    m.box("trim", -3.4, y + 0.9, mid - 3.6, 3.4, y + 1.3, mid + 3.6, coated((60, 62, 67), holes=2.6), name="x_plate")
    for a in (-1, 1):
        for b in (-1, 1):
            bolt(m, a * 2.8, y - 1.4, mid + b * 3.0)
    pan(m, s.W - 1.6, s.floor + 0.6, f.cowl, f.bulk + 2.0, coated((88, 90, 97), ribs=4.0))
    common(m, f, mat, 6.6)
    outriggers(m, 4.6, 10.6, y, (f.cowl + 3.0, f.bulk - 3.0), mat)
    outriggers(m, 6.8, 10.6, up + 0.3, (f.tail - 5.0,), mat)
    cross(m, 6.6, up, f.nose + 5.4, mat, 0.8)
    cross(m, 6.8, up + 0.4, f.axles[1] + 7.0, mat, 0.6)
    cross(m, 6.8, up + 0.4, f.tail - 3.4, mat, 0.6)
    mounts(m, f, 6.4, s.rail + 1.6, mat)
    tower(m, 7.8, s.r + 1.0, f.axles[0], 5.2, mat)
    tower(m, 7.8, s.r + 1.6, f.axles[1], 4.6, mat)
    lines(m, -4.2, y + 1.2, f.cowl + 14, f.bulk + 1, -5.0)


def sport(m, f):
    """An aluminium tub with subframes of tube at each end."""
    s = f.size
    alu, tubes = coated(RAW, 0.05, holes=4.0), M.brushed((186, 189, 196), 0.08)
    # the tub: a honeycomb floor between deep sills
    pan(m, s.W - 1.8, s.floor, f.cowl, f.bulk + 0.6, M.on(M.brushed((158, 161, 168), 0.06), lambda F, c: M.mesh((140, 143, 150), (166, 169, 176), 1.5)(F, c) if F.n[1] > 0.6 else None),
        th=2.6, sills=False)
    for q in (-1, 1):
        m.box("trim", q * (s.W - 2.6) - 1.4, s.floor - 1.0, f.cowl - 0.4, q * (s.W - 2.6) + 1.4, s.floor + 3.0, f.bulk + 1.0, alu, name="tub_sill", split=15)
        for z in (f.cowl + 2, f.cowl + 10, f.bulk - 2):
            bolt(m, q * (s.W - 2.6), s.floor + 3.1, z, 1, 0.34, M.gold)
    m.box("trim", -(s.W - 2.0), s.floor, f.bulk + 0.2, s.W - 2.0, s.floor + 6.4, f.bulk + 1.0, alu, name="tub_back")
    firewall(m, s.W - 1.8, s.floor, s.belt, f.cowl + 0.4, M.brushed((172, 175, 182), 0.06))
    for d, z0, z1, za in ((-1, f.cowl, f.nose + 1.4, f.axles[0]), (1, f.bulk + 1, f.tail - 1.4, f.axles[1])):
        for q in (-1, 1):
            low, high = s.rail + 0.6, s.r + 4.2
            tube(m, (q * 8.4, low, z0), (q * 6.0, low + 0.4, z1), 0.5, tubes)
            tube(m, (q * 8.8, high, z0), (q * 6.0, high - 1.4, z1), 0.45, tubes)
            tube(m, (q * 8.6, low, z0), (q * 7.4, high - 0.5, za), 0.4, tubes)
            tube(m, (q * 7.4, high - 0.5, za), (q * 6.4, low + 0.3, z1 - d * 2.6), 0.4, tubes)
            tube(m, (q * 6.0, low + 0.4, z1), (q * 6.0, high - 1.4, z1), 0.45, tubes)
            m.box("trim", q * 6.6 - 1.0, s.r - 0.8, za - 1.6, q * 6.6 + 1.0, s.r + 0.6, za + 1.6, alu, name="arm_mount")
        tube(m, (-6.0, s.rail + 1.0, z1), (6.0, s.rail + 1.0, z1), 0.45, tubes)
        tube(m, (-6.0, s.r + 2.8, z1), (6.0, s.r + 2.8, z1), 0.45, tubes)
        tube(m, (-6.6, s.rail + 0.9, za + d * 2.2), (6.6, s.rail + 0.9, za + d * 2.2), 0.45, tubes)
    # a brace from tower to tower
    for za in f.axles:
        tower(m, 7.8, s.r + 1.6, za, 3.2, alu)
    tube(m, (-6.8, s.r + 5.1, f.axles[1]), (6.8, s.r + 5.1, f.axles[1]), 0.35, M.flat((186, 40, 36), 0.03))
    mounts(m, f, 6.0, s.rail + 1.0, alu)
    lines(m, -8.6, s.floor + 3.4, f.cowl, f.bulk)


def hot_rod(m, f):
    """Narrow rails, pinched at the front and stepped up over the back axle, in red oxide primer."""
    s, mat = f.size, coated(OXIDE, 0.10)
    y = s.rail + 1.2
    za, zb = f.axles
    path = [(f.nose + 0.8, y + 2.4, 3.6), (za + 1.0, y + 1.9, 3.8), (f.cowl - 4.0, y, 5.6), (f.bulk - 3.6, y, 7.2), (zb - 3.4, y + 4.2, 6.2), (f.tail - 2.4, y + 4.0, 6.0)]
    rails(m, path, 0.65, 1.15, mat)
    # the wishbones and the crossmember of an old Ford
    for q in (-1, 1):
        tube(m, (q * 7.0, s.r - 0.2, za), (q * 1.0, s.rail + 0.4, f.cowl - 1.0), 0.42, mat)
        tube(m, (q * 7.4, s.r + 0.4, zb), (q * 1.4, s.rail + 0.6, f.cowl + 7.0), 0.45, mat)
    m.box("trim", -3.8, y + 1.2, za - 1.1, 3.8, y + 2.8, za + 0.7, mat, name="cross_member")
    for z, h, x in ((f.cowl + 8.0, 0.0, 6.4), (f.bulk - 3.0, 0.4, 7.0), (f.tail - 3.2, 4.0, 6.0)):
        cross(m, x, y + h, z, mat, 0.6)
    for q in (-1, 1):  # the X in the middle
        m.rod("trim", (q * 6.0, y, f.cowl - 2.0), (q * 1.4, y, f.cowl + 7.0), (0.7, 0.4), mat, "x_member")
        m.rod("trim", (q * 1.4, y, f.cowl + 7.0), (q * 7.0, y, f.bulk - 3.4), (0.7, 0.4), mat, "x_member")
    pan(m, s.W - 2.2, s.floor + 1.0, f.cowl + 0.4, f.bulk, M.planks((132, 92, 56), 2.6, "b"), th=1.6)
    firewall(m, s.W - 2.0, s.floor + 0.6, s.belt, f.cowl + 0.4, M.brushed((176, 178, 184), 0.10))
    mounts(m, f, 5.4, y - 0.1, mat)
    horns(m, 3.6, y + 2.4, f.nose + 0.5, -1, 1.6, mat)
    horns(m, 6.0, y + 4.0, f.tail - 1.2, 1, 1.6, mat)
    # radiator cradle
    for q in (-1, 1):
        m.box("trim", q * 3.6 - 0.4, y + 2.6, f.nose + 2.2, q * 3.6 + 0.4, y + 4.0, f.nose + 3.6, mat, name="rad_support")
    tower(m, 7.0, y + 4.6, zb, 3.4, mat, 1.2)
    lines(m, -5.4, y + 1.4, f.cowl, f.bulk - 4, -6.4)


def highboy(m, f):
    """An old Ford's two rails, boxed, smoothed and painted: they show under the body, all the way along."""
    s, mat, bare = f.size, M.paint_edged, M.brushed((186, 189, 196), 0.06)
    y = s.rail + 0.9
    za, zb = f.axles
    path = [(f.nose + 0.4, y + 2.7, 4.4), (za + 0.8, y + 2.7, 4.6), (za + 5.6, y + 0.4, 5.8), (f.cowl, y, 8.4), (f.bulk - 1.0, y, 8.8), (zb - 4.6, y + 1.2, 8.0), (zb - 1.4, y + 5.0, 6.8), (f.tail - 1.6, y + 4.4, 6.4)]
    rails(m, path, 0.62, 1.15, mat, "body")
    # the swage down the side of each rail that a '32's has
    for q in (-1, 1):
        for a, b in zip(path[2:5], path[3:6]):
            m.rod("body", (q * (a[2] + 0.62), a[1] + 0.1, a[0]), (q * (b[2] + 0.62), b[1] + 0.1, b[0]), (0.34, 0.12), M.dark_paint, "rail_swage")
    # what the front spring sits under, with its two big bolts
    m.box("body", -4.4, y + 2.6, za - 1.2, 4.4, y + 4.1, za + 1.2, mat, name="cross_member")
    for q in (-1, 1):
        bolt(m, q * 1.0, y + 4.2, za, 1, 0.4, M.chrome)
    for z, h, x in ((f.cowl + 9.6, 0.0, 8.4), (zb, 5.6, 6.6), (f.tail - 2.0, 4.4, 6.2)):
        tube(m, (-x, y + h, z), (x, y + h, z), 0.6, mat, "body", "cross_member")
    for q in (-1, 1):  # the K in the middle, drilled
        m.rod("trim", (q * 7.6, y, f.cowl + 1.0), (q * 1.8, y, f.cowl + 8.6), (0.8, 0.35), coated((92, 95, 100), holes=2.4), "k_member")
        m.rod("trim", (q * 1.8, y, f.cowl + 8.6), (q * 8.0, y, f.bulk - 2.0), (0.8, 0.35), coated((92, 95, 100), holes=2.4), "k_member")
        for z in (f.cowl + 1.2, f.cowl + 9.0, f.bulk - 1.4):  # rubber blocks for the body to sit on
            m.box("trim", q * 8.6 - 0.7, y + 1.1, z - 0.7, q * 8.6 + 0.7, s.sill + 0.5, z + 0.7, M.rubber, name="body_mount")
    pan(m, s.W - 2.0, s.floor, f.cowl + 0.4, f.bulk + 0.4, coated((74, 77, 83), ribs=3.4), th=2.0, sills=False)
    firewall(m, s.W - 1.7, s.floor, s.belt, f.cowl + 0.4, bare)
    mounts(m, f, 5.0, y + 0.6, mat)
    horns(m, 4.4, y + 2.7, f.nose + 0.3, -1, 1.2, mat)
    horns(m, 6.4, y + 4.4, f.tail - 1.0, 1, 1.2, mat)
    for q in (-1, 1):  # the grille shell's saddle
        m.box("trim", q * 3.8 - 0.4, y + 3.6, f.nose + 2.2, q * 3.8 + 0.4, y + 5.2, f.nose + 3.4, mat, name="rad_support")
        m.rod("trim", (q * 4.2, f.front.nose - 0.9, f.nose + 3.4), (q * 6.4, s.belt - 1.6, f.cowl), 0.22, M.chrome, "hood_stay", square=False)
    tower(m, 6.6, y + 5.2, zb, 3.2, mat, 1.2)
    lines(m, -7.2, y + 1.2, f.cowl + 1.0, f.bulk - 4, -7.6)


def lowrider(m, f):
    """A perimeter frame wrapped in plate and painted to match the car, for what hydraulics do to one, with a bridge over the back axle."""
    s, mat, plate = f.size, M.paint_edged, M.brushed((196, 199, 206), 0.05)
    path = car_path(f, 6.4, wide=10.0)
    rails(m, path, 1.05, 1.15, mat, "body")
    for q in (-1, 1):  # the plates, welded on, with a polished edge
        for a, b in zip(path[1:5], path[2:6]):
            m.rod("trim", (q * a[2], a[1] - 1.2, a[0]), (q * b[2], b[1] - 1.2, b[0]), (0.16, 1.25), plate, "wrap_plate")
        for z in (f.cowl - 1.4, f.bulk - 1.0):
            m.box("body", q * 8.4 - 2.6, s.rail + 0.1, z - 2.0, q * 8.4 + 2.6, s.rail + 1.9, z + 2.0, mat, name="torque_box")
            for dz in (-1.2, 1.2):
                bolt(m, q * 9.6, s.rail + 2.0, z + dz, 1, 0.34, M.gold)
                bolt(m, q * 7.4, s.rail + 2.0, z + dz, 1, 0.34, M.gold)
    pan(m, s.W - 1.6, s.floor, f.cowl, f.bulk + 1.6, coated((88, 90, 97), ribs=3.6), th=2.8)
    firewall(m, s.W - 1.6, s.floor, s.belt, f.cowl + 0.4, M.paint_edged)
    up = s.r + 1.6
    nose_hoop(m, s.W, up - 1, f.front.nose - 1.6, f.nose + 3.0, mat)
    horns(m, 6.4, up, f.nose + 0.9, -1, 2.4, mat)
    horns(m, 6.4, up + 0.4, f.tail - 0.9, 1, 2.4, mat)
    cross(m, 6.4, up, f.nose + 6.0, M.chrome, 0.7)
    cross(m, 10.0, s.rail + 0.9, f.cowl + 11.0, plate, 0.7, drop=0.4)
    cross(m, 6.4, up + 0.4, f.axles[1] + 7.4, M.chrome, 0.6)
    outriggers(m, 6.4, 10.6, up + 0.4, (f.tail - 6.0,), mat)
    mounts(m, f, 6.4, s.rail + 1.6, mat)
    for za, h in ((f.axles[0], 3.6), (f.axles[1], 4.2)):  # what the cylinders push against
        tower(m, 7.8, s.r + 1.2, za, h, mat)
        for q in (-1, 1):
            m.ring("trim", (q * 6.9, s.r + 1.7 + h, za), 0.7, 1.5, 0.2, 10, M.chrome, 1, "cylinder_cup", "lowcup")
    for q in (-1, 1):  # the bridge
        m.rod("body", (q * 6.6, up + 1.4, f.axles[1] - 3.4), (q * 5.2, up + 4.4, f.axles[1] - 1.8), 0.5, mat, "bridge")
    m.box("body", -5.4, up + 4.0, f.axles[1] - 2.4, 5.4, up + 4.9, f.axles[1] - 1.2, mat, name="bridge")
    lines(m, -8.4, s.rail + 1.6, f.cowl + 1, f.bulk)


def buggy(m, f):
    """A welded cage of tube: the frame, the roll bars and the bumpers in one, painted the car's colour."""
    s, mat = f.size, M.paint_edged
    W, za, zb = 8.6, *f.axles
    lo, belt, top = s.rail + 0.8, s.belt - 1.4, s.roof + 0.6
    k = dict(bone="body", name="cage")
    A, B, C = f.cowl + 1.0, f.bulk - 0.6, f.tail - 2.2
    N = f.nose + 1.2
    head = f.cowl + 9.0
    for q in (-1, 1):
        t = lambda a, b, r=0.55: tube(m, (q * a[0], a[1], a[2]), (q * b[0], b[1], b[2]), r, mat, **k)
        t((W, lo, A), (W, lo, B), 0.6)  # sills
        t((W, belt, A), (W, belt, B))
        t((W, lo, A), (4.4, lo + 1.6, N + 1.0), 0.6)  # nose
        t((W, belt, A), (4.4, belt - 3.6, N + 1.4))
        t((4.4, lo + 1.6, N + 1.0), (4.4, belt - 3.6, N + 1.4))
        t((4.4, belt - 3.6, N + 1.4), (6.8, belt - 1.8, za + 1.0), 0.4)
        t((W, belt, A), (6.6, top - 1.0, head))  # A-pillar
        t((6.6, top - 1.0, head), (6.6, top, B))  # roof rail
        t((W, lo, B), (W, belt, B), 0.6)  # main hoop
        t((W, belt, B), (6.6, top, B), 0.6)
        t((W, lo, A), (W, belt, A))
        t((W, lo, A + 0.6), (W, belt, (A + B) / 2), 0.4)  # door brace
        t((W, lo, B - 0.6), (W, belt, (A + B) / 2), 0.4)
        t((6.6, top, B), (6.0, belt + 0.4, C), 0.5)  # back stays
        t((W, belt, B), (6.0, belt + 0.4, C), 0.45)
        t((W, lo, B), (6.0, lo + 3.2, C), 0.6)
        t((6.0, lo + 3.2, C), (6.0, belt + 0.4, C))
        t((W, belt, B), (6.0, lo + 3.2, C - 0.4), 0.4)
        m.box("trim", q * 8.0 - 1.2, s.r - 0.6, zb - 1.6, q * 8.0 + 0.2, s.r + 1.6, zb + 1.6, coated(BLACK), name="arm_mount")
        m.box("trim", q * 6.4 - 1.2, s.r - 0.6, za - 1.6, q * 6.4 + 0.2, s.r + 1.2, za + 1.6, coated(BLACK), name="arm_mount")
        m.box("trim", q * 6.6 - 1.2, belt + 1.0, zb - 1.0, q * 6.6 + 1.2, belt + 1.5, zb + 1.0, coated(BLACK), name="tower_top")
    for y, z, x in ((lo, A, W), (belt, A, W), (lo, B, W), (belt, B, W), (top, B, 6.6), (top - 1.0, head, 6.6), (lo + 1.6, N + 1.0, 4.4), (belt - 3.6, N + 1.4, 4.4), (lo + 3.2, C, 6.0),
                    (belt + 0.4, C, 6.0), (lo, f.cowl + 10, W)):
        tube(m, (-x, y, z), (x, y, z), 0.5, mat, **k)
    tube(m, (-6.6, top, B), (6.6, top - 1.0, head), 0.4, mat, **k)
    tube(m, (-W, lo, B), (6.6, top, B), 0.42, mat, **k)
    # a push bar, and a skid plate under the nose
    for q in (-1, 1):
        tube(m, (q * 3.0, lo + 1.6, N + 1.2), (q * 3.0, belt - 2.0, N - 0.8), 0.45, mat, **k)
    tube(m, (-3.0, belt - 2.0, N - 0.8), (3.0, belt - 2.0, N - 0.8), 0.45, mat, **k)
    m.box("trim", -4.6, lo - 0.4, N + 1.4, 4.6, lo, A, M.tread_plate(), rot=(-5, 0, 0), name="skid_plate")
    pan(m, W - 0.6, s.floor, A, B, M.tread_plate((138, 141, 147)), tunnel=False, sills=False)
    m.box("trim", -W + 0.8, s.floor, A - 0.3, W - 0.8, belt - 0.8, A + 0.1, M.brushed((160, 163, 170)), name="firewall")
    m.box("trim", -W + 0.8, s.floor, B - 0.1, W - 0.8, belt - 0.8, B + 0.3, M.brushed((160, 163, 170)), name="firewall")
    for q in (-1, 1):  # engine cradle, at the back
        m.rod("trim", (q * 4.6, s.rail + 1.6, B + 0.6), (q * 4.6, s.rail + 2.8, C - 0.4), (0.5, 0.5), coated(BLACK), "cradle")
        m.box("trim", q * 4.4 - 0.7, s.rail + 2.2, f.engine - 0.7, q * 4.4 + 0.7, s.rail + 3.8, f.engine + 0.7, M.rubber, name="engine_mount_rubber")


def ladder_path(f, x, x2=None, high=None):
    """`high` is where its rails are up over the back axle from, if that isn't just ahead of it."""
    s, (za, zb) = f.size, f.axles
    x2 = x2 or x
    y, up = s.rail + 1.2, s.r + 2.4
    high = zb - 3.6 if high is None else high
    return [(f.nose + 1.0, up - 0.4, x), (za + 1.0, up - 0.4, x), (za + 7.6, y, x), (high - 5.4, y, x2), (high, up + 0.6, x2), (f.tail - 1.4, up + 0.6, x2)]


def ladder(m, f, mat, x=6.6, hw=0.9, hh=1.25, rungs=5, plate=(104, 107, 113), path=None):
    """A truck's: two deep rails with crossmembers between, like a ladder."""
    s = f.size
    y, up = s.rail + 1.2, s.r + 2.4
    za, zb = f.axles
    path = path or ladder_path(f, x)
    rails(m, path, hw, hh, mat)
    for i in range(rungs):
        z = f.nose + 5.2 + (f.tail - f.nose - 8.0) * i / (rungs - 1)
        h = y if za + 7 < z < path[3][0] else up + (0.6 if z > 0 else -0.4)
        m.box("trim", -x, h - 0.8, z - 0.7, x, h + 0.8, z + 0.7, mat, name="cross_member")
        for q in (-1, 1):
            m.box("trim", q * (x - 1.4) - 0.7, h - 0.95, z - 1.0, q * (x - 1.4) + 0.7, h + 0.95, z + 1.0, mat, name="gusset")
            bolt(m, q * (x - 1.4), h + 1.05, z)
    pan(m, s.W - 1.8, s.floor, f.cowl, f.bulk - 0.6, coated(plate, ribs=3.4), th=2.0)
    firewall(m, s.W - 1.8, s.floor, s.belt, f.cowl + 0.4, mat)
    nose_hoop(m, s.W, up - 1, f.front.nose - 1.6, f.nose + 3.0, mat, 0.55)
    horns(m, x, up - 0.4, f.nose + 0.7, -1, 2.0, mat)
    horns(m, x, up + 0.6, f.tail - 0.9, 1, 2.0, mat)
    mounts(m, f, x, s.rail + 2.2, mat)
    tower(m, x + 2.4, up - 0.6, za, 5.0, mat, 1.0)
    tower(m, x + 2.4, up, zb, 4.0, mat, 1.4)
    outriggers(m, x, s.W - 1.6, y, (f.cowl + 2.4, f.bulk - 3.0), mat)
    lines(m, -x + 1.2, y + 1.0, za + 8, zb - 9)
    return x, y, up


def bed_mounts(m, f, x, up, n, mat):
    """Sills across the rails for a bed or a box."""
    s = f.size
    for i in range(n):
        z = f.bulk + 2.6 + (f.rear.len - 6.4) * i / max(1, n - 1)
        if abs(z - f.axles[1]) < f.rear.R - 1.0:
            m.box("trim", -x - 0.4, up + 1.8, z - 0.6, x + 0.4, up + 2.6, z + 0.6, mat, name="bed_sill")
        else:
            m.box("trim", -s.W + 1.8, up + 1.8, z - 0.6, s.W - 1.8, up + 2.6, z + 0.6, mat, name="bed_sill")
        for q in (-1, 1):
            bolt(m, q * (x + 0.1), up + 2.7, z)


def pickup(m, f):
    mat = coated(BLACK, holes=7.0)
    x, y, up = ladder(m, f, mat)
    bed_mounts(m, f, x, up, 4, mat)


def off_road(m, f):
    """A boxed ladder, with a skid plate, rock guards and recovery hooks."""
    mat = coated((52, 56, 52), 0.09)
    x, y, up = ladder(m, f, mat, hw=1.05, hh=1.35)
    s = f.size
    m.box("trim", -5.6, y - 1.8, f.nose + 3.0, 5.6, y - 1.4, f.cowl + 2.0, M.tread_plate(), rot=(-4, 0, 0), name="skid_plate", split=13)
    m.box("trim", -5.0, y - 1.9, f.cowl + 4.0, 5.0, y - 1.5, f.cowl + 13, M.tread_plate(), name="skid_plate")
    for q in (-1, 1):
        tube(m, (q * (s.W - 1.4), y - 0.6, f.cowl + 1.4), (q * (s.W - 1.4), y - 0.6, f.bulk - 3.0), 0.6, mat)
        for z in (f.cowl + 4, f.cowl + 13, f.bulk - 6):
            tube(m, (q * x, y, z), (q * (s.W - 1.4), y - 0.6, z), 0.45, mat)
        P.tow_hook(m, q * x, up - 1.6, f.nose + 1.0, M.flat((206, 34, 34), 0.03))
        m.box("trim", q * x - 0.5, up - 1.2, f.tail - 2.2, q * x + 0.5, up - 0.2, f.tail - 0.4, M.flat((206, 34, 34), 0.03), name="tow_hook")
    bed_mounts(m, f, x, up, 3, mat)


def hauler(m, f):
    """Doubled rails and a hitch: made to pull."""
    mat = coated((58, 36, 32), 0.08, holes=8.0)
    x, y, up = ladder(m, f, mat, x=6.8, hw=0.9, hh=1.6, rungs=7)
    s = f.size
    inner = coated((40, 41, 45), 0.08)
    path = [(z, yy + 0.1, xx - 1.5) for z, yy, xx in ladder_path(f, x)][2:]
    rails(m, path, 0.45, 1.2, inner)
    # fishplates, bolted over the joints
    for z in (f.cowl + 6, f.bulk - 4, f.axles[1] + 6.4):
        h = y if z < f.axles[1] - 9 else up + 0.6
        for q in (-1, 1):
            m.box("trim", q * (x + 1.05) - 0.2, h - 1.3, z - 2.2, q * (x + 1.05) + 0.2, h + 1.3, z + 2.2, inner, name="fishplate")
            for a in (-1.5, 0, 1.5):
                for b in (-0.8, 0.8):
                    bolt(m, q * (x + 1.35), h + b, z + a, 0, 0.26)
    # the hitch
    zt = f.tail
    m.box("trim", -x, up - 2.2, zt - 3.4, x, up - 0.8, zt - 1.8, mat, name="hitch_beam")
    m.box("trim", -1.1, up - 2.6, zt - 3.6, 1.1, up - 0.8, zt + 1.2, inner, name="hitch")
    m.box("trim", -0.8, up - 2.4, zt + 1.0, 0.8, up - 1.7, zt + 3.6, M.iron, name="hitch_bar")
    m.ring("trim", (0, up - 1.0, zt + 2.8), 0, 0.75, 0.7, 8, M.chrome, 1, "ball_hitch", "hitch")
    bed_mounts(m, f, x, up, 6, mat)


def multi_axle(m, f):
    """A hauler's, but its rails go up over the axles right behind the cab, and stay up all the way to the tail: any of them can be anywhere."""
    mat = coated((44, 50, 58), 0.08, holes=5.0)
    x, y, up = ladder(m, f, mat, x=6.8, hw=0.95, hh=1.5, rungs=9, path=ladder_path(f, 6.8, high=f.bulk + 1.0))
    s, zt = f.size, f.tail
    inner = coated((150, 58, 40), 0.07)
    rails(m, [(z, yy + 0.1, xx - 1.55) for z, yy, xx in ladder_path(f, x, high=f.bulk + 1.0)][3:], 0.45, 1.15, inner)
    # a row of holes to hang an axle by, on a strip along the outside of each rail
    for q in (-1, 1):
        m.box("trim", q * (x + 1.1) - 0.18, up - 0.5, f.bulk + 2.0, q * (x + 1.1) + 0.18, up + 0.9, zt - 3.0, inner, name="axle_strip", split=13)
        z = f.bulk + 3.4
        while z < zt - 4:
            bolt(m, q * (x + 1.4), up + 0.2, z, 0, 0.3)
            z += 3.0
    m.box("trim", -x, up - 2.2, zt - 3.4, x, up - 0.8, zt - 1.8, mat, name="hitch_beam")
    m.box("trim", -1.1, up - 2.6, zt - 3.6, 1.1, up - 0.8, zt + 1.2, inner, name="hitch")
    m.box("trim", -0.8, up - 2.4, zt + 1.0, 0.8, up - 1.7, zt + 3.6, M.iron, name="hitch_bar")
    m.ring("trim", (0, up - 1.0, zt + 2.8), 0, 0.75, 0.7, 8, M.chrome, 1, "ball_hitch", "hitch")
    bed_mounts(m, f, x, up, 9, mat)


def monster(m, f):
    """A truck's frame hung in a cage of tubes, with the axles a long way down on bars as long as a leg."""
    mat = coated((40, 41, 46), 0.07)
    cage = coated((214, 190, 40), 0.05)
    x, y, up = ladder(m, f, mat, hw=1.0, hh=1.3)
    s, hub = f.size, f.hub
    bed_mounts(m, f, x, up, 4, mat)
    za, zb = f.axles
    low, xl = 0.6, 7.4
    # The cage under it: a tube each side, up at both ends, and crossed between.
    pts = [(xl - 1.0, up - 2.0, f.nose + 2.2), (xl, low + 1.4, za - 3.0), (xl, low, za + 9.0), (xl, low, zb - 9.0), (xl, low + 1.4, zb + 3.0), (xl - 1.0, up - 1.4, f.tail - 2.4)]
    for q in (-1, 1):
        for a, b in zip(pts, pts[1:]):
            tube(m, (q * a[0], a[1], a[2]), (q * b[0], b[1], b[2]), 0.62, cage)
        zs = np.linspace(za + 9.0, zb - 9.0, 5)
        for i, z in enumerate(zs):
            tube(m, (q * xl, low, z), (q * (x + 0.4), y - 1.0, z), 0.42, cage)
            if i:
                tube(m, (q * xl, low if i % 2 else y - 1.0, zs[i - 1]), (q * xl, y - 1.0 if i % 2 else low, z), 0.34, cage)
        for z, d in ((za, 1), (zb, -1)):  # what the shocks hang from
            for e in (-1, 1):
                tube(m, (q * (x + 0.6), up - 0.6, z + e * 4.4), (q * 9.0, 11.4, z + e * 1.6), 0.5, cage)
            m.box("trim", q * 9.0 - 1.1, 11.0, z - 3.0, q * 9.0 + 1.1, 11.6, z + 3.0, cage, name="shock_hoop")
            for e in (-1.9, 1.9):
                bolt(m, q * 9.0, 11.7, z + e)
            m.box("trim", q * xl - 0.8, low - 1.0, z + d * 9.0 - 0.9, q * xl + 0.8, low + 0.9, z + d * 9.0 + 0.9, mat, name="link_bracket")
    for z in (za + 9.0, (za + zb) / 2, zb - 9.0):
        tube(m, (-xl, low, z), (xl, low, z), 0.55, cage)
    m.box("trim", -5.0, low - 0.9, za + 11.0, 5.0, low - 0.5, zb - 11.0, M.tread_plate(), name="belly_plate", split=13)
    # Nitrogen bottles for the shocks, and a tow eye each end: they don't always drive home.
    for q in (-1, 1):
        P.tube(m, "trim", (q * 4.4, low + 1.6, -3.0), (q * 4.4, low + 1.6, 4.0), 1.0, M.flat((60, 120, 200), 0.04), 10, "bottle", "nbottle")
        P.tube(m, "trim", (q * 4.4, low + 1.6, 4.0), (q * 4.4, low + 1.6, 4.8), 0.4, M.steel, 6, "bottle_neck", "nneck")
    P.tow_hook(m, 0, up - 1.6, f.nose + 0.8, M.flat((206, 34, 34), 0.03))


def van(m, f):
    mat = coated((70, 74, 82), 0.07, holes=6.0)
    x, y, up = ladder(m, f, mat, x=6.8, rungs=7)
    bed_mounts(m, f, x, up, 8, mat)
    s = f.size
    for z in (f.bulk + 4.0, f.axles[1] + 9.0, f.tail - 3.0):
        for q in (-1, 1):
            m.rod("trim", (q * x, up - 0.4, z), (q * (s.W - 2.0), up + 2.0, z), (0.5, 0.4), mat, "brace")

def heavy_rails(m, f, x, y, hh, mat, holes=True):
    """A big truck's: two deep channels, dead straight from one end to the other, with the crossmembers bolted in between."""
    a, b = f.nose + 1.0, f.tail - 0.6
    n = max(2, math.ceil((b - a) / 26))
    for q in (-1, 1):
        for i in range(n):
            z0, z1 = a + (b - a) * i / n, a + (b - a) * (i + 1) / n
            m.box("trim", q * x - 0.35, y - hh, z0, q * x + 0.35, y + hh, z1, mat, name="frame_rail")
            for e in (-hh, hh):  # the channel's lips, turned in
                m.box("trim", q * (x - 0.75) - 0.75, y + e - 0.25, z0, q * (x - 0.75) + 0.75, y + e + 0.25, z1, mat, name="frame_rail")
    k = max(4, round((b - a) / 14))
    for i in range(k):
        z = a + 3.0 + (b - a - 6.0) * i / (k - 1)
        if abs(z - f.engine) < 6 or any(abs(z - w) < 3 for w in f.back):
            continue
        m.box("trim", -x + 0.3, y - hh + 0.5, z - 0.6, x - 0.3, y + hh - 0.7, z + 0.6, mat, name="cross_member")
        for q in (-1, 1):
            m.box("trim", q * (x - 1.0) - 0.7, y - hh + 0.3, z - 1.1, q * (x - 1.0) + 0.7, y + hh - 0.3, z + 1.1, mat, name="gusset")
            for dy in (-0.7, 0.7):
                bolt(m, q * (x + 0.45), y + dy, z, 0, 0.26)


def cab_floor(m, f, x, y, mat, plate):
    """What the cab stands on, with room under it for its wheels if that's where they are, and a cover over the engine if that is."""
    s, c = f.size, f.cabin
    z1 = f.bulk - 0.6
    W = s.W - 1.8
    pan(m, W, s.floor, f.cowl, z1, plate, tunnel=not f.flat, th=2.0, sills=False)
    for q in (-1, 1):
        zs = [f.cowl, z1]
        if c.wheel:
            zs = [f.cowl, f.cowl + c.wheel - s.R - 0.4, f.cowl + c.wheel + s.R + 0.4, z1]
        for a, b in list(zip(zs, zs[1:]))[::2]:
            if b - a > 1:
                m.box("trim", q * W - 0.7, s.sill + 0.4, a, q * W + 0.7, s.floor + 0.8, b, coated((92, 95, 100), holes=5.0), name="sill", split=15)
    firewall(m, W, s.floor, s.belt, f.cowl + 0.4, mat)
    for z in (f.cowl + 2.6, f.bulk - 3.4):
        for q in (-1, 1):
            m.box("trim", q * x - 1.0, y, z - 1.0, q * x + 1.0, s.floor - 0.5, z + 1.0, M.rubber, name="cab_mount")


def cylinder(m, x, y, z0, z1, r, mat, name, bands=2):
    """A tank along the frame, with its straps: air, or fuel."""
    P.tube(m, "trim", (x, y, z0), (x, y, z1), r, mat, 12, name, None)
    for i in range(bands):
        z = z0 + (z1 - z0) * (i + 0.5) / bands
        m.ring("trim", (x, y, z), r, r + 0.18, 0.4, 12, M.steel, 2, "tank_strap", "strap%s" % r)


def fifth_plate(m, f, x, y, mat):
    """Holes along the rails where a fifth wheel's bolted on: what goes there's for whoever's building it."""
    z = (f.back[0] + f.back[-1]) / 2 - 1.0
    for q in (-1, 1):
        m.box("trim", q * x - 1.1, y, z - 7.0, q * x + 1.1, y + 0.5, z + 7.0, M.iron, name="slider_rail")
        for i in range(7):
            bolt(m, q * x, y + 0.55, z - 6.0 + i * 2.0, 1, 0.3, M.dark)


def rig(m, f, c=(40, 41, 45)):
    """A tractor's: as deep as they come, with its air tanks, batteries and springs' hangers on it."""
    s = f.size
    mat = coated(c, 0.07, holes=5.0)
    x, y, hh = 5.4, s.rail - 0.1, 1.5
    heavy_rails(m, f, x, y, hh, mat)
    cab_floor(m, f, x, y + hh, mat, coated((86, 89, 95), ribs=3.4))
    if not f.flat:
        nose_hoop(m, s.W, y, f.front.nose - 1.6, f.nose + 3.0, mat, 0.6)
    horns(m, x, y, f.nose + 0.9, -1, 2.4, mat)
    mounts(m, f, x, y - 2.8, mat)
    # each spring's hangers, and a tower for what stands on the axle
    for i, z in enumerate((f.axles[0], *f.back)):
        for q in (-1, 1):
            xx = (s.track - 4.8) if i == 0 else x + 0.6
            m.rod("trim", (q * x, y, z), (q * xx, y + 1.0, z), (0.8, 1.4), mat, "outrigger")
            for d in (-7.4, 7.4) if i == 0 else ():
                m.rod("trim", (q * x, y - 0.4, z + d), (q * (s.track - 4.6), y - 0.8, z + d), (0.6, 0.6), mat, "spring_hanger")
    # brake air: a tank across, and one along each side of the frame
    zb = f.bulk + (3.4 if f.rear.sleeper else 1.6)
    for q in (-1, 1):
        cylinder(m, q * 2.6, y - 0.2, f.back[0] - 14.5, f.back[0] - 8.6, 1.15, M.brushed((186, 189, 196)), "air_tank")
    m.box("trim", s.W * 0.6 - 3.4, y - 3.4, zb, s.W * 0.6 + 3.4, y + 1.4, zb + 6.6, {"*": M.black, "up": M.tread_plate(), "east": M.on(M.tread_plate(), M.letters("24V", (240, 206, 40)))}, name="battery_box")
    for z in (zb + 1.0, zb + 5.6):
        m.rod("trim", (x, y, z), (s.W * 0.6, y - 3.5, z), (0.4, 0.4), mat, "battery_box_bracket")
    fifth_plate(m, f, x, y + hh, mat)
    lines(m, -x + 1.4, y + 0.8, f.cowl + 4.0, f.back[-1] + 4.0)
    m.box("trim", -x, y - 1.2, f.tail - 1.4, x, y + 1.2, f.tail - 0.5, mat, name="end_member")
    for q in (-1, 1):
        P.tow_hook(m, q * (x - 1.4), y - 1.0, f.nose + 0.7, M.flat((206, 34, 34), 0.03))
    return x, y, hh


def day_cab(m, f):
    rig(m, f, (108, 34, 30))


def long_nose(m, f):
    x, y, hh = rig(m, f, (40, 41, 45))
    s = f.size
    inner = coated((62, 64, 70), 0.08, holes=4.0)  # it's longer than one rail will carry
    for q in (-1, 1):
        m.box("trim", q * (x + 0.55) - 0.2, y - hh + 0.4, f.bulk - 6.0, q * (x + 0.55) + 0.2, y + hh - 0.4, f.back[0] + 2.0, inner, name="frame_liner", split=13)


def cabover(m, f):
    """The same, with its cab over the engine: that has a cover of its own up between the seats."""
    x, y, hh = rig(m, f, (52, 62, 84))
    s = f.size
    quilt = M.leather((74, 70, 66), seam=2.0)
    z0, z1 = f.engine - 9.6, min(f.engine + 9.6, f.bulk - 1.0)
    m.box("trim", -4.6, s.floor - 0.4, z0, 4.6, s.floor + 5.0, z1, quilt, name="engine_cover", split=15)
    m.box("trim", -3.9, s.floor + 5.0, z0 + 0.8, 3.9, s.floor + 5.7, z1 - 0.8, quilt, name="engine_cover", split=15)
    for q in (-1, 1):
        m.box("trim", q * 4.6 - 0.2, s.floor + 1.8, f.engine - 1.0, q * 4.6 + 0.2, s.floor + 3.0, f.engine + 1.0, M.chrome, name="cover_latch")
        m.rod("trim", (q * (x + 0.6), y - 0.4, f.nose + 5.6), (q * (x + 2.2), s.floor - 0.6, f.cowl + 7.0), 0.55, M.chrome, "tilt_ram", square=False)


def bus(m, f, c, floor):
    """A bus's: rails to carry it, and all of its floor, with a box over every wheel that comes up through that."""
    s = f.size
    mat = coated(c, 0.08, holes=6.0)
    x, y, hh = 6.0, s.rail - 0.2, 1.3
    heavy_rails(m, f, x, y, hh, mat)
    W = s.W - 1.6
    end = f.tail - 1.4 if not f.rear_engine else f.axles[1] + s.R + 1.2
    m.box("trim", -W, s.floor - 0.6, f.cowl, W, s.floor, end, {"*": mat, "down": M.flat((36, 37, 40), 0.1, edged=False), "up": floor}, name="floor", split=15)
    m.box("trim", -2.4, s.floor, f.cowl + 3.0, 2.4, s.floor + 0.08, end - 1.0, {"*": M.black, "up": M.on(M.rubber, M.slats((70, 71, 76), (36, 37, 41), 0.75, 0.3))}, name="aisle", split=15)
    for q in (-1, 1):
        for e in (0.0, 2.4):
            m.box("trim", q * (2.5 if e else 2.5) - 0.12, s.floor, f.cowl + 3.0, q * 2.5 + 0.12, s.floor + 0.12, end - 1.0, M.flat((232, 190, 44), 0.05), name="aisle_line", split=15)
            break
    firewall(m, W, s.floor, s.belt, f.cowl + 0.4, mat)
    k = max(3, round((end - f.cowl) / 13))
    for i in range(k + 1):
        z = f.cowl + 1.4 + (end - f.cowl - 2.8) * i / k
        m.box("trim", -W, s.sill + 0.9, z - 0.7, W, s.floor - 0.5, z + 0.7, mat, name="floor_beam")
    tub = coated((70, 73, 79), 0.08)
    for z in ((f.axles[0],) if f.flat else ()) + tuple(f.back):
        deep = 5.2 if z == f.axles[0] else 11.6
        for q in (-1, 1):
            a, b = sorted((q * (W - 0.2), q * (W - 0.2 - deep)))
            m.box("trim", a, s.floor, z - s.R + 0.6, b, s.r + s.R + 0.4, z + s.R - 0.6, {"*": tub, "up": M.tread_plate()}, name="wheel_box")
        # and with somebody living in it, a step over the axle too, from one of those to the other, for its springs are higher than the floor
        w = W - 0.4 - deep
        m.box("trim", -w, s.floor - 0.1, z - 8.6, w, s.floor + 2.4, z + (8.8 if z == f.axles[0] else 7.4), {"*": mat, "up": floor}, name="home_step", split=15)
        m.box("trim", -2.4, s.floor + 2.4, z - 8.6, 2.4, s.floor + 2.48, z + (8.8 if z == f.axles[0] else 7.4), M.on(M.rubber, M.slats((70, 71, 76), (36, 37, 41), 0.75, 0.3)), name="home_aisle")
    for z in (f.axles[0], *f.back):
        for q in (-1, 1):
            m.rod("trim", (q * x, y + 0.8, z), (q * (x + 2.6), s.floor - 0.7, z), (0.8, 1.2), mat, "outrigger")
    if not f.flat:
        nose_hoop(m, s.W, y + 1, f.front.nose - 1.6, f.nose + 3.0, mat, 0.6)
    horns(m, x, y + 0.4, f.nose + 0.9, -1, 2.4, mat)
    horns(m, x, y + 0.4, f.tail - 0.9, 1, 2.4, mat)
    mounts(m, f, x, y - 2.0, mat)
    lines(m, -x + 1.4, y + 0.6, f.cowl + 4.0, f.back[-1] - 4.0)
    for q in (-1, 1):
        cylinder(m, q * 2.4, y + 0.4, f.bulk - 22.0, f.bulk - 15.0, 1.1, M.brushed((186, 189, 196)), "air_tank")
    # rails to hold on to, from the floor to the roof, all the way back
    pole = M.chrome if f.rear_engine else M.flat((236, 196, 40), 0.04)
    for i, z in enumerate(f.cabin.rows[1:]):
        if i % 2 == 0 and f.cowl + z < end - 3:
            for q in (-1, 1) if f.rear_engine else ():
                m.rod("up_trim", (q * 3.6, s.floor, f.cowl + z - 5.4), (q * 3.6, s.eave - 0.4, f.cowl + z - 5.4), 0.28, pole, "aisle_pole", square=False)
    if f.rear_engine:
        for q in (-1, 1):
            m.rod("up_trim", (q * 3.6, s.eave - 1.6, f.cowl + 10.0), (q * 3.6, s.eave - 1.6, f.bulk - 1.0), 0.26, pole, "aisle_pole", square=False)
    return x, y, mat, end


def school_bus(m, f):
    x, y, mat, end = bus(m, f, (38, 39, 43), M.on(M.rubber, M.slats((66, 68, 74), (52, 54, 59), 1.5, 0.75)))
    s = f.size
    for q in (-1, 1):  # guards for the drive shaft, and the steps up inside the door
        m.box("trim", q * 1.9 - 0.25, y - hh_(s), f.cowl + 14.0, q * 1.9 + 0.25, y - hh_(s) + 0.5, f.bulk - 4.0, mat, name="shaft_guard", split=15)
    steps(m, f)


def hh_(s):
    return 1.7


def steps(m, f):
    """Down into the front door, on the right."""
    s = f.size
    for i, (y, a) in enumerate(((s.sill + 0.6, 0.0), (s.sill + 2.6, 2.4))):
        m.box("trim", s.W - 8.4 + a - 1.0, y, f.cowl + 2.4, s.W - 1.4 - a * 0.2, y + 0.5, f.cowl + 13.2, {"*": M.steel, "up": M.tread_plate()}, name="bus_step")
    m.rod("up_trim", (s.W - 9.0, s.floor, f.cowl + 3.0), (s.W - 9.0, s.belt + 7.0, f.cowl + 3.0), 0.3, M.chrome, "grab_pole", square=False)


def coach(m, f):
    x, y, mat, end = bus(m, f, (84, 88, 96), M.on(M.flat((92, 96, 106), 0.05), M.slats((104, 108, 118), (88, 92, 101), 3.0, 1.5)))
    s = f.size
    # the engine's bay, with a wall and a bench's step ahead of it
    m.box("trim", -s.W + 1.8, s.floor - 0.6, end - 0.4, s.W - 1.8, s.belt - 4.6, end + 0.4, coated((112, 116, 124), 0.05), name="engine_wall", split=15)
    m.box("trim", -s.W + 1.8, s.belt - 5.0, end, s.W - 1.8, s.belt - 4.4, f.tail - 1.6, coated((112, 116, 124), 0.05), name="engine_lid", split=15)
    # and somewhere for the bags, between the axles
    for q in (-1, 1):
        m.box("trim", q * (s.W - 5.2) - 3.2, s.sill + 0.2, f.axles[0] + 14.0, q * (s.W - 5.2) + 3.2, s.sill + 0.8, f.axles[1] - 14.0, mat, name="luggage_floor", split=15)
    steps(m, f)


def trike(m, f):
    """A backbone: two tubes that run back from the front axle and close on the one wheel behind, with a fork to hold it."""
    s, mat = f.size, coated((34, 78, 60), 0.08)
    za, zb, y = *f.axles, s.rail + 1.0
    up, x = s.r + 1.6, 5.4
    for q in (-1, 1):
        pts = [(f.nose + 1.6, up, x), (za + 1.0, up, x), (f.cowl + 1.0, y, 6.4), (f.bulk - 1.6, y, 6.4), (f.diff + 1.2, y + 1.4, 4.2)]
        for a, b in zip(pts, pts[1:]):
            tube(m, (q * a[2], a[1], a[0]), (q * b[2], b[1], b[0]), 0.75, mat, name="frame_rail")
        # an upper tube, and the braces between
        tube(m, (q * 6.8, s.belt - 2.4, f.bulk), (q * 3.6, s.belt - 2.6, f.tail - 2.6), 0.5, mat)
        tube(m, (q * 6.4, y, f.bulk - 1.6), (q * 6.8, s.belt - 2.4, f.bulk), 0.5, mat)
        tube(m, (q * 4.2, y + 1.4, f.diff + 1.2), (q * 5.4, s.belt - 2.5, zb - 3.0), 0.42, mat)
        tube(m, (q * 6.6, s.belt - 2.4, f.bulk + 0.4), (q * 4.2, y + 1.4, f.diff + 1.2), 0.42, mat)
        # the fork, out to the wheel's hub
        tube(m, (q * 4.2, s.r, f.diff + 1.0), (q * 3.4, s.r, zb), 0.7, mat, name="swing_arm")
        m.box("trim", q * 3.4 - 0.4, s.r - 1.3, zb - 1.3, q * 3.4 + 0.4, s.r + 1.3, zb + 1.3, mat, name="axle_plate")
        bolt(m, q * 3.9, s.r, zb, 0, 0.5)
        m.box("trim", q * 4.6 - 0.9, s.r - 0.9, f.diff - 0.2, q * 4.6 + 0.9, s.r + 0.9, f.diff + 1.6, mat, name="swing_arm_pivot")
    for z, h, w in ((f.nose + 1.6, up, x), (f.cowl + 8.0, y, 6.4), (f.bulk - 1.6, y, 6.4), (f.bulk, s.belt - 2.4, 6.8), (f.tail - 2.6, s.belt - 2.6, 3.6)):
        cross(m, w, h, z, mat, 0.6)
    pan(m, s.W - 1.5, s.floor, f.cowl, f.bulk + 0.6, coated((132, 136, 140), ribs=2.4), th=1.8)
    nose_hoop(m, s.W, up - 1, f.front.nose - 1.6, f.nose + 3.0, mat)
    horns(m, x, up, f.nose + 0.9, -1, 2.4, mat)
    horns(m, 3.2, s.belt - 2.6, f.tail - 0.9, 1, 1.8, mat)
    firewall(m, s.W - 1.6, s.floor, s.belt, f.cowl + 0.4, mat)
    mounts(m, f, x, s.rail + 1.4, mat)
    tower(m, 6.8, s.r + 1.0, za, 4.2, mat)
    lines(m, -5.2, y + 1.0, f.cowl, f.bulk)


def roadster(m, f):
    """Slim boxed rails under an ash frame, the old way: steel to carry it, and timber to hang the body on."""
    s, mat = f.size, coated((70, 82, 92), 0.08)
    ash = M.wood((176, 138, 92))
    za, zb = f.axles
    path = car_path(f, 5.0, 4.4, 6.2, 7.4)
    path[1] = (za + 1.0, path[1][1], 4.6)
    rails(m, path, 0.7, 1.15, mat)
    pan(m, s.W - 2.0, s.floor, f.cowl, f.bulk + 0.6, M.planks((150, 112, 72), 2.4, "b"), th=1.8, sills=False)
    for q in (-1, 1):  # the ash sill, the posts for the door, and the hoop behind the seats
        a, c = sorted((q * (s.W - 3.0), q * (s.W - 1.6)))
        m.box("trim", a, s.floor - 0.8, f.cowl, c, s.floor + 0.8, f.bulk + 1.0, ash, name="ash_sill", split=15)
        m.box("trim", a, s.floor + 0.8, f.bulk - 0.6, c, s.belt - 1.6, f.bulk + 0.6, ash, name="ash_post")
        m.rod("trim", (q * (s.W - 2.3), s.belt - 2.0, f.bulk + 0.2), (q * 5.0, s.belt - 2.4, f.tail - 3.0), (0.5, 0.6), ash, "ash_rail")
        m.rod("trim", (q * 5.0, s.belt - 2.4, f.tail - 3.0), (q * 5.4, s.r + 2.4, f.tail - 2.6), (0.5, 0.5), ash, "ash_post")
        for z in (f.cowl + 3.0, f.bulk - 2.0):
            m.box("trim", *sorted((q * 6.6, q * (s.W - 2.0)))[:1], s.rail + 0.3, z - 0.6, sorted((q * 6.6, q * (s.W - 2.0)))[1], s.rail + 1.1, z + 0.6, mat, name="outrigger")
            bolt(m, q * (s.W - 2.3), s.floor + 0.9, z, 1, 0.32, M.gold)
    m.rod("trim", (-(s.W - 2.3), s.belt - 2.0, f.bulk + 0.2), (s.W - 2.3, s.belt - 2.0, f.bulk + 0.2), (0.5, 0.6), ash, "ash_rail")
    m.rod("trim", (-5.0, s.belt - 2.4, f.tail - 3.0), (5.0, s.belt - 2.4, f.tail - 3.0), (0.5, 0.5), ash, "ash_rail")
    horns(m, 4.4, s.r + 1.6, f.nose + 1.5, -1, 1.8, mat)
    horns(m, 6.0, s.r + 2.0, f.tail - 1.5, 1, 2.2, mat)
    firewall(m, s.W - 2.0, s.floor, s.belt, f.cowl + 0.4, M.brushed((186, 188, 194), 0.08))
    nose_hoop(m, s.W - 2.4, s.r + 0.6, f.front.nose - 1.8, f.nose + 3.6, mat)
    for z, x, y in ((f.nose + 6.0, 4.5, s.r + 1.6), (f.cowl - 1.4, 7.2, s.rail + 0.9), (f.cowl + 10.0, 7.4, s.rail + 0.9), (f.bulk - 1.0, 7.4, s.rail + 0.9), (f.tail - 2.6, 6.2, s.r + 2.0)):
        cross(m, x, y, z, mat, 0.55)
    for q in (-1, 1):  # the X between the rails
        m.rod("trim", (q * 7.0, s.rail + 0.9, f.cowl - 1.0), (-q * 7.0, s.rail + 0.9, f.bulk - 1.4), (0.8, 0.35), mat, "x_member")
    mounts(m, f, 5.6, s.rail + 1.4, mat)
    tower(m, 6.6, s.r + 1.0, za, 4.0, mat)
    tower(m, 6.8, s.r + 1.4, zb, 3.6, mat)
    lines(m, -6.0, s.rail + 1.8, f.cowl + 1, f.bulk)


def stand(m):
    """A jack stand: its head at zero, for the game to put under a corner with no wheel. Its foot is cut off by the ground."""
    red = M.flat((196, 42, 36), 0.05)
    h = 7.0
    for a in (-1, 1):
        for b in (-1, 1):
            m.rod("trim", (a * 0.5, -1.2, b * 0.5), (a * 2.0, -h, b * 2.0), (0.32, 0.32), red, "stand_leg")
    for y, r in ((-h + 0.4, 2.0), (-h * 0.55, 1.3)):
        for a in (-1, 1):
            m.box("trim", a * r - 0.2, y - 0.2, -r, a * r + 0.2, y + 0.2, r, red, name="stand_brace")
            m.box("trim", -r, y - 0.2, a * r - 0.2, r, y + 0.2, a * r + 0.2, red, name="stand_brace")
    m.box("trim", -0.6, -4.4, -0.6, 0.6, -0.4, 0.6, M.on(M.steel, M.slats((150, 153, 160), (70, 72, 78), 0.75, 0.25)), name="stand_post")
    m.box("trim", -1.4, -0.5, -0.9, 1.4, 0.0, 0.9, M.steel, name="stand_head")
    for a in (-1, 1):
        m.box("trim", a * 1.2 - 0.25, 0.0, -0.9, a * 1.2 + 0.25, 0.6, 0.9, M.steel, name="stand_head")
    m.rod("trim", (0.4, -1.8, 0.0), (2.4, -2.6, 0.0), 0.22, M.black, "stand_handle")


def cinder(F, rgba):
    """Old concrete block: rough, pitted and stained."""
    k = 0.86 + 0.2 * noise(F.P, 1.3, 31) + 0.16 * (grain(F.P, 32) - 0.5)
    k[grain(F.P, 33) > 0.93] *= 0.72
    rgba[..., :3] = np.array([150, 147, 139.0]) * k[..., None]
    M.edge(F, rgba, 1.08, 0.82, 0.3)


def cinder_blocks(m):
    """What a wreck stands on where it's lost a wheel: blocks laid crosswise, one on another, for as far down as the ground is."""
    planks = M.wood((104, 82, 58))
    m.box("trim", -2.6, -0.8, -2.9, 2.6, 0.0, 2.9, planks, rot=(0, 5, 0), name="cinder_plank")
    for i, turn in enumerate((3, 94, -5, 88, 2)):
        y = -0.8 - 3.2 * i
        with m.placed((0, turn, 0), (0, 0, 0), (0.25 * (-1) ** i, y, 0)):
            # Two webs and an end each side, round two holes; blocks laid flat show their holes to the sides.
            m.box("trim", -1.7, -0.75, -3.3, 1.7, 0.0, 3.3, cinder, name="cinder")
            m.box("trim", -1.7, -3.15, -3.3, 1.7, -2.4, 3.3, cinder, name="cinder")
            for z0, z1 in ((-3.3, -2.5), (-0.4, 0.4), (2.5, 3.3)):
                m.box("trim", -1.7, -2.4, z0, 1.7, -0.75, z1, cinder, name="cinder")
            for z0, z1 in ((-2.5, -0.4), (0.4, 2.5)):
                m.box("trim", -0.2, -2.4, z0, 0.2, -0.75, z1, M.dark, name="cinder_hole")


FRAMES = {"micro_frame": micro, "compact_frame": compact, "midsize_frame": midsize, "cruiser_frame": cruiser, "sport_frame": sport, "hot_rod_frame": hot_rod,
          "buggy_frame": buggy, "limo_frame": limo, "pickup_frame": pickup, "off_road_frame": off_road, "monster_frame": monster, "hauler_frame": hauler, "multi_axle_frame": multi_axle, "van_frame": van, "trike_frame": trike, "roadster_frame": roadster, "highboy_frame": highboy, "lowrider_frame": lowrider,
          "day_cab_frame": day_cab, "long_nose_frame": long_nose, "cabover_frame": cabover, "school_bus_frame": school_bus, "coach_frame": coach}


def frame(m, f):
    FRAMES[f.id](m, f)


PARTS = {"frame": ("frame", frame), "jack_stand": ("one", stand), "cinder_blocks": ("one", cinder_blocks)}
