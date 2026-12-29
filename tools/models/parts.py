"""Parts most vehicles have: wheels, seats, dashboards, mirrors, lamps and the like."""
import math

import numpy as np

import mats as M
from kit import S, euler, grain, noise, smooth

SNUG = False  # round ends that stay inside their sides (custom cars' parts, which are seen close to)


# ---------------------------------------------------------------- wheels

def polar(F, c):
    y, z = F.y - c[1], F.z - c[2]
    return np.hypot(y, z), np.arctan2(z, y)


def _tyre(c, r, rim):
    def f(F, rgba):
        rr, th = polar(F, c)
        k = np.full(rr.shape, 30.0)
        k += 7 * smooth(r - 0.4, r - 1.0, rr) - 4 * smooth(rim + 0.9, rim + 0.1, rr)  # rounds over
        k[np.abs(rr - (rim + (r - rim) * 0.55)) < 0.28] -= 7
        letters = (np.abs(rr - (rim + (r - rim) * 0.55)) < 0.3) & (np.modf(np.abs(th) / math.pi * 2.0 + 0.12)[0] < 0.45) & (np.floor(th * r * S * 0.9).astype(int) % 2 == 0)
        k[letters] = 74
        rgba[..., :3] = (k * (1 + 0.06 * (grain(F.P, 3) - 0.5)))[..., None] * np.array([1, 1, 1.04])
    return f


def _tread(kind, half):
    def f(F, rgba):
        k = np.full(F.x.shape, 34.0)
        if F.name == "up" or F.name == "south" and False:
            pass
        x = np.abs(F.a - F.w / 2) if F.w < F.h * 0.9 else np.abs(F.b - F.h / 2)
        around = F.b if F.w < F.h * 0.9 else F.a
        if kind == "road":
            k[np.abs(x - half * 0.45) < 0.26] = 14
            k[(x > half * 0.55) & (np.floor(around * S).astype(int) % 2 == 0)] = 20
        else:
            k[(np.floor(around * S / 2).astype(int) % 2 == 0) & (x > half * 0.3)] = 16
            k[x < 0.26] = 16
        rgba[..., :3] = k[..., None] * np.array([1, 1, 1.04])
    return f


def _spokes(style, c, R, metal):
    """The wheel's face: which way it's cut out, and how it's shaded."""
    metal = M.col(metal)
    n, wide, taper = {"five": (5, 0.30, 0.55), "ten": (10, 0.15, 0.5), "seven": (7, 0.22, 0.5), "torq": (5, 0.40, 0.2), "six": (6, 0.30, 0.6),
                      "twin": (5, 0.34, 0.5), "eight": (8, 0.22, 0.6), "aero": (5, 0.5, 0.0), "steel": (8, 0.6, 0), "blade": (9, 0.2, 0.3), "mesh": (12, 0.13, 0.2),
                      "three": (3, 0.34, 0.6)}[style]
    hub = 0.30 * R

    def inside(rr, th, grow=0.0):
        seg = 2 * math.pi / n
        d = np.abs((th + seg / 2) % seg - seg / 2) * rr  # how far from the nearest spoke's middle
        if style == "aero":
            slot = (rr > R * 0.42) & (rr < R * 0.86) & (d > R * 0.30 * (rr / R))
            return ~slot
        if style == "steel":
            hole = np.hypot(rr - R * 0.68, ((th % seg) - seg / 2) * R * 0.68) < R * 0.17 - grow
            return ~hole
        w = R * wide * (1 - taper * rr / R) * 0.95 + grow
        s = d < w
        if style == "twin":
            s &= ~((d < 0.16 * R * rr / R) & (rr > R * 0.42))
        return s | (rr < hub) | (rr > R * 0.88)

    def face(F, rgba):
        rr, th = polar(F, c)
        seg = 2 * math.pi / n
        d = ((th + seg / 2) % seg - seg / 2)
        k = np.full(rr.shape, 0.94)
        if style in ("aero", "steel"):
            k += 0.10 * np.cos(rr / R * 5.0)
        else:
            k += np.where((rr > hub) & (rr < R * 0.88), np.clip(-d * 1.1, -0.2, 0.16), 0)
        k[rr > R * 0.86] = np.where(np.cos(th[rr > R * 0.86] - 0.6) > 0, 1.12, 0.92)
        k *= 1 - 0.28 * smooth(hub * 1.35, hub * 0.9, rr) * (rr > hub * 0.8)
        rgba[..., :3] = metal * k[..., None] * (1 + 0.03 * (grain(F.P, 2) - 0.5))[..., None]
        rgba[..., 3] = np.where(inside(rr, th) & (rr < R + 0.1), 255, 0)

    def behind(F, rgba):
        rr, th = polar(F, c)
        rgba[..., :3] = metal * 0.45
        rgba[..., 3] = np.where(inside(rr, th, 0.12) & (rr < R * 0.95), 255, 0)
    return face, behind


def disc(m, bone, c, x, r, mat, r0=0.0, share=None, name="", ao=1.0):
    """A round, flat piece facing out (-x), cut from a square."""
    def cut(F):
        rr = np.hypot(F.y - F.cube.pivot_mid[1], F.z - F.cube.pivot_mid[2])
        return (rr <= r + 0.02) & (rr >= r0)
    k = math.ceil(r * S) / S
    pts = [(x, c[1] - k, c[2] - k), (x, c[1] + k, c[2] - k), (x, c[1] + k, c[2] + k), (x, c[1] - k, c[2] + k)]
    cube = m.panel(bone, pts, mat, out=(-1, 0, 0), cut=cut, share=share, name=name, ao=ao)
    cube.pivot_mid = cube.pivot.copy() if m.place is None else np.array(cube.pivot)
    return cube


def wheel(m, name, x, y, z, r, width, style="five", metal=(188, 191, 198), rim=0.66, tread="road", parent=None, dual=False, cap=None, disc_brake=True, segs=16, lugs=5, lip=None, hub_out=0.0):
    """A wheel whose axle is at (x, y, z), `width` wide. Every wheel of a kind shares one set of textures: the ones on the
    right are the left ones turned about."""
    m.bone(name, (x, y, z), parent=parent)
    key = "wheel%s%s%s%s" % (style, r, width, dual)
    right = x > 0
    c0 = np.zeros(3)
    R = r * rim
    h = width / 2
    if r >= 6.5:
        segs = max(segs, 20)
    with m.placed((0, 180 if right else 0, 0), (0, 0, 0), (x, y, z)):
        # painted by the first one built, about its own axle
        c = np.array([x, y, z], float)
        # materials work in model space: the first wheel of a kind is the one that's painted
        fc, bh = _spokes(style, c, R, metal)
        sh = lambda s: key + s

        def tyre(x0, x1, tag):
            hw = (x1 - x0) / 2
            m.ring(name, ((x0 + x1) / 2, 0, 0), r - 1.1, r, hw - 0.3, segs, {"*": M.rubber, "up": _tread(tread, hw - 0.3)}, 0, "tread", sh("tread"))
            if tread == "lug":
                for i in range(segs):
                    t = 360.0 * i / segs
                    for s in (-1, 1):
                        with m.placed((-t, 0, 0), (0, 0, 0), None):
                            m.box(name, (x0 + x1) / 2 + s * hw * 0.55 - hw * 0.4, r - 0.1, -0.55, (x0 + x1) / 2 + s * hw * 0.55 + hw * 0.4, r + 0.35, 0.55, M.rubber, name="lug", share=sh("lug"))
        if dual:
            g = 0.25
            tyre(-h, -g, "a")
            tyre(g, h, "b")
            disc(m, name, c0, g + 0.02, r - 0.2, _tyre(c, r, R), R, sh("wall"), "sidewall")
            disc(m, name, c0, -g - 0.02, r - 0.2, _tyre(c, r, R), R, sh("wall"), "sidewall")
        else:
            tyre(-h, h, "a")
        disc(m, name, c0, -h, r - 0.12, _tyre(c, r, R), R - 0.1, sh("wall"), "sidewall")
        disc(m, name, c0, h, r - 0.12, M.on(_tyre(c, r, R), _backing(c, R)), 0, sh("back"), "back")
        deep = {"torq": 1.1, "steel": 0.5, "aero": 0.25, "dish": 1.5}.get(style, 0.55) * (r / 5) ** 0.7
        if dual:
            deep = 2.2
        # the rim: its lip, the barrel inside it, and the face
        n = 12 if r < 6.5 else 16
        m.ring(name, (-h + (deep + 1.2) / 2 - 0.12, 0, 0), R - 0.35, R + 0.05, (deep + 1.2) / 2, n, M.brushed(M.col(lip if lip is not None else metal) * 0.96, 0.05, edged=False), 0, "rim", sh("rim"))
        disc(m, name, c0, -h + deep, R, fc, 0, sh("face"), "face")
        if style not in ("steel", "aero"):
            disc(m, name, c0, -h + deep + 0.35, R, bh, 0, sh("face2"), "face")
        if disc_brake:
            disc(m, name, c0, -h + deep + 1.1, R - 0.2, _rotor(c, R), 0, sh("rotor"), "brake_disc")
        q = 0.2 * R
        out = -h + deep - 0.28 - hub_out
        m.box(name, out, -q, -q, -h + deep + 0.2, q, q, M.flat(M.col(cap) if cap is not None else M.col(metal) * 0.9, 0.02), name="hub", share=sh("hub"))
        m.box(name, out - 0.02, -q * 0.7, -q * 0.7, -h + deep + 0.1, q * 0.7, q * 0.7, M.flat(M.col(cap) if cap is not None else M.col(metal), 0.02), rot=(45, 0, 0), pivot=(out, 0, 0), name="hub", share=sh("hub2"))
        if lugs:
            for i in range(lugs):
                t = 2 * math.pi * (i + 0.5) / lugs
                a, b = 0.36 * R * math.cos(t), 0.36 * R * math.sin(t)
                e = 0.18 * (r / 5)
                m.box(name, -h + deep - 0.16 * (r / 5) - 0.05, a - e, b - e, -h + deep + 0.05, a + e, b + e, M.flat((212, 214, 220), 0.02, edged=False), name="lug_nut", share=sh("nut"))


def _backing(c, R):
    def f(F, rgba):
        rr, th = polar(F, c)
        m = rr < R
        rgba[m, :3] = np.where((rr[m] < R * 0.45)[:, None], (62, 63, 67), (30, 31, 34))
    return f


def _rotor(c, R):
    def f(F, rgba):
        rr, th = polar(F, c)
        k = np.where(rr < R * 0.42, 70.0, 128 + 10 * np.sin(rr * 9))
        holes = (np.floor(th * 5 + rr * 1.4).astype(int) % 3 == 0) & (np.abs(rr - R * 0.68) < 0.5)
        k[holes] = 66
        k[rr > R * 0.9] = 44
        rgba[..., :3] = k[..., None]
    return f


# ---------------------------------------------------------------- inside

def seat(m, x, y, z, w=7.5, depth=6.5, high=12.5, mat=None, insert=None, rake=12.0, head=True, bone="trim", base=3.0, belt=True, side=None, posts=True):
    """A seat whose cushion's top is at y, with the hips at (x, z)."""
    mat = mat or M.leather((52, 53, 58))
    insert = insert or M.leather((66, 67, 73), seam=1.5)
    h = w / 2
    f, b = z - depth + 2.0, z + 2.2
    m.box(bone, x - h + 0.6, y - 1.6, f, x + h - 0.6, y - 0.2, b, {"*": mat, "up": insert}, rot=(3, 0, 0), name="seat")
    for s in (-1, 1):
        m.box(bone, x + s * h - s * 1.0 - 0.5, y - 1.8, f + 0.3, x + s * h - s * 1.0 + 0.5, y + 0.55, b - 0.5, mat, name="seat_bolster")
    m.box(bone, x - h + 0.8, y - base, f + 1, x + h - 0.8, y - 1.6, b - 0.5, M.black, name="seat_frame")
    with m.placed((rake, 0, 0), (x, y - 0.6, b - 0.4)):
        m.box(bone, x - h + 0.7, y - 0.6, b - 0.9, x + h - 0.7, y + high - 2.0, b + 0.5, {"*": mat, "north": insert}, name="seat_back")
        for s in (-1, 1):
            m.box(bone, x + s * h - s * 1.0 - 0.5, y + 0.6, b - 1.7, x + s * h - s * 1.0 + 0.5, y + high - 4.0, b + 0.3, mat, name="seat_bolster")
        m.box(bone, x - h + 1.5, y + high - 2.0, b - 0.7, x + h - 1.5, y + high - 1.3, b + 0.4, mat, name="seat_top")
        if head:
            if posts:
                for s in (-1, 1):
                    m.box(bone, x + s * 1.1 - 0.2, y + high - 1.4, b - 0.3, x + s * 1.1 + 0.2, y + high, b + 0.1, M.chrome, name="headrest_post")
            m.box(bone, x - 2.1, y + high - 0.4, b - 1.1, x + 2.1, y + high + 2.3, b + 0.4, {"*": mat, "north": insert}, name="headrest")
        if belt and side:
            m.box(bone, x + side * (h - 0.4) - 0.4, y + 2, b + 0.5, x + side * (h - 0.4) + 0.4, y + high - 1.5, b + 0.65, M.flat((38, 39, 42), 0.08, edged=False), name="belt")


def bench(m, x0, x1, y, z, depth=6.5, high=12.5, mat=None, insert=None, rake=12.0, heads=(), bone="trim", base=3.0, seats=3):
    mat = mat or M.leather((52, 53, 58))
    insert = insert or M.leather((66, 67, 73), seam=1.5)
    f, b = z - depth + 2.0, z + 2.2
    n = max(1, seats)
    w = (x1 - x0) / n
    m.box(bone, x0 + 0.3, y - base, f + 0.8, x1 - 0.3, y - 1.4, b, M.black, name="bench_base")
    for i in range(n):
        a = x0 + w * i
        m.box(bone, a + 0.12, y - 1.6, f, a + w - 0.12, y, b, {"*": mat, "up": insert}, name="bench")
    with m.placed((rake, 0, 0), ((x0 + x1) / 2, y - 0.6, b - 0.4)):
        for i in range(n):
            a = x0 + w * i
            m.box(bone, a + 0.12, y - 0.6, b - 1.0, a + w - 0.12, y + high - 2, b + 0.5, {"*": mat, "north": insert}, name="bench_back")
        for hx in heads:
            m.box(bone, hx - 1.9, y + high - 2.0, b - 0.9, hx + 1.9, y + high + 0.6, b + 0.3, {"*": mat, "north": insert}, name="headrest")


def steering(m, x, y, z, r=3.0, tilt=25.0, bone="trim", mat=None, spokes=(90, -90, 180), column=4.0, hub=None):
    """A steering wheel: a ring of eight, its spokes and its hub, on a column."""
    mat = mat or M.black
    with m.placed((90 - tilt - 90, 0, 0), (x, y, z)):
        m.ring(bone, (x, y, z), r - 0.45, r, 0.28, 10, mat, 2, "steering_wheel", "steer")
        for t in spokes:
            with m.placed((0, 0, t), (x, y, z)):
                m.box(bone, x - 0.35, y + 0.4, z - 0.12, x + 0.35, y + r - 0.3, z + 0.12, M.flat((96, 98, 104), 0.03), name="steering_spoke", share="spoke")
        m.box(bone, x - 1.0, y - 0.8, z - 0.35, x + 1.0, y + 0.8, z + 0.4, hub or M.plastic, name="steering_hub")
        m.box(bone, x - 0.5, y - 0.5, z - column, x + 0.5, y + 0.5, z - 0.3, M.plastic, name="steering_column")
        for s in (-1, 1):
            m.box(bone, x + s * 0.4, y - 0.1, z - 1.6, x + s * 2.4, y + 0.15, z - 1.3, M.black, name="stalk")


def gauges(kind="round", needle=(255, 90, 40)):
    """An instrument cluster's face, lit."""
    def f(F, rgba):
        rgba[..., :3] = (14, 16, 20)
        if kind == "screen":
            m = (F.a > 0.4) & (F.a < F.w - 0.4) & (F.b > 0.4) & (F.b < F.h - 0.4)
            t = F.b / F.h
            rgba[m, :3] = (np.stack([20 + 20 * t, 60 + 50 * t, 110 + 60 * t], -1))[m]
            for fx, s in ((0.25, 0.9), (0.72, 0.6)):
                rr = np.hypot(F.a - F.w * fx, F.b - F.h / 2)
                rgba[(np.abs(rr - F.h * 0.3) < 0.26), :3] = (150, 226, 255)
            rgba[(np.abs(F.b - F.h * 0.5) < 0.26) & (np.abs(F.a - F.w * 0.25) < 0.6), :3] = (255, 255, 255)
            return
        for fx in (0.27, 0.73):
            dx, dy = F.a - F.w * fx, F.b - F.h * 0.55
            rr = np.hypot(dx, dy)
            R = min(F.h * 0.46, F.w * 0.22)
            ring = np.abs(rr - R) < 0.27
            rgba[ring, :3] = (196, 204, 214)
            m = (np.abs(dx + dy * 0.6) < 0.3) & (rr < R * 0.9) & (dy < 0.1)
            rgba[m, :3] = needle
        m = (np.abs(F.a - F.w / 2) < 0.4) & (np.abs(F.b - F.h * 0.6) < 0.8)
        rgba[m, :3] = (90, 220, 140)
    return f


def screen(kind="map"):
    def f(F, rgba):
        rgba[..., :3] = (18, 22, 30)
        i = F.a / max(F.w, 0.1)
        j = F.b / max(F.h, 0.1)
        if kind == "map":
            rgba[..., :3] = np.where((noise(F.P, 1.3, 4) > 0.5)[..., None], (52, 78, 70), (44, 58, 78))
            rgba[np.abs(i - 0.3 - 0.4 * j) < 0.09, :3] = (240, 240, 235)
            rgba[np.abs(j - 0.55) < 0.07, :3] = (200, 206, 210)
            rgba[np.hypot((i - 0.52) * F.w, (j - 0.55) * F.h) < 0.45, :3] = (60, 150, 255)
        elif kind == "radio":
            rgba[(j < 0.45) & (i > 0.1) & (i < 0.9), :3] = (90, 210, 190)
            rgba[(j > 0.6) & (np.floor(F.a * S).astype(int) % 2 == 0), :3] = (170, 176, 184)
        m = np.minimum(np.minimum(F.a, F.w - F.a), np.minimum(F.b, F.h - F.b)) < 0.3
        rgba[m, :3] = (12, 12, 14)
    return f


def vent(m, x, y, z, w=2.2, h=1.1, bone="trim"):
    m.box(bone, x - w / 2, y - h / 2, z - 0.1, x + w / 2, y + h / 2, z + 0.25, {"*": M.black, "south": M.slats((86, 88, 94), (12, 12, 13), 1.0, 0.5)}, name="vent")


def mirror(m, x, y, z, w=2.8, h=2.0, d=1.4, side=1, shell="body", mat=None, arm=2.0, glow=True):
    """A door mirror at the end of its arm; side is 1 on the right, -1 on the left. (x, y, z) is where the arm meets the door."""
    mat = mat or M.paint_edged
    s = side
    m.rod("trim", (x, y, z), (x + s * arm, y + 0.5, z + 0.1), (0.35, 0.55), M.black, "mirror_arm")
    cx, cy = x + s * (arm + w / 2 - 0.3), y + 0.9
    r = (0, -s * 9, 0)
    p = (cx, cy, z)
    m.box(shell, cx - w / 2, cy - h / 2, z - d / 2, cx + w / 2, cy + h / 2, z + d / 2, mat, r, p, name="mirror")
    m.box(shell, cx - w / 2 + 0.3, cy - h / 2 + 0.3, z - d / 2 - 0.4, cx + w / 2 - 0.3, cy + h / 2 - 0.25, z - d / 2, mat, r, p, name="mirror")
    m.box("trim", cx - w / 2 + 0.25, cy - h / 2 + 0.25, z + d / 2, cx + w / 2 - 0.25, cy + h / 2 - 0.25, z + d / 2 + 0.12, {"*": M.black, "south": looking}, r, p, name="mirror_glass")
    if glow:
        lamp(m, "lights", cx + s * (w / 2 - 0.35), cy - h / 2 + 0.5, z - 0.1, 0.35, 0.3, 0.55, M.amber_plain, turn=s, name="mirror_signal")


def looking(F, rgba):
    """Mirror glass: sky over ground."""
    t = F.b / max(F.h, 0.1)
    rgba[..., :3] = np.where((t < 0.55)[..., None], (170, 198, 220), (96, 104, 100))
    rgba[np.abs((F.a + F.b) - (F.w + F.h) * 0.35) < 0.3, :3] = (226, 238, 246)


def lamp(m, bone, x, y, z, hw, hh, hd, mat, turn=0, rot=None, name="lamp", grow=0.13):
    """A lamp's lens; `turn` 1 or -1 makes it a turn signal on that side (an amber copy that's drawn while it blinks)."""
    m.box(bone, x - hw, y - hh, z - hd, x + hw, y + hh, z + hd, mat, rot, (x, y, z) if rot else None, name=name)
    if turn:
        signal(m, turn, x - hw, y - hh, z - hd, x + hw, y + hh, z + hd, rot, (x, y, z) if rot else None, grow)


def signal(m, side, x0, y0, z0, x1, y1, z1, rot=None, pivot=None, grow=0.13):
    b = "signal_r" if side > 0 else "signal_l"
    m.box(b, x0 - grow, y0 - grow, z0 - grow, x1 + grow, y1 + grow, z1 + grow, M.glow_amber, rot, pivot, name="signal", ao=0, shades=False)


def plate(m, which, y, z, w=6.0, h=3.0, bone="trim", x=0.0, frame=True, tilt=0.0):
    """A number plate: which 0 is the front (z is its face), 1 the back."""
    s = -1 if which == 0 else 1
    if frame:
        m.box(bone, x - w / 2 - 0.4, y - h / 2 - 0.4, z - s * 0.5, x + w / 2 + 0.4, y + h / 2 + 0.4, z - s * 0.2, M.black, name="plate_frame")
    m.box(bone, x - w / 2, y - h / 2, z - s * 0.4, x + w / 2, y + h / 2, z, {"*": M.black, "north" if s < 0 else "south": M.plate}, name="plate")
    m.plates[which] = (y, z, w, h)


def exhaust(m, x, y, z, r=0.8, L=2.0, mat=None):
    """A tailpipe's tip, pointing back."""
    n = 8
    m.ring("trim", (x, y, z), r - 0.25, r, L / 2, n, mat or M.chrome, 2, "exhaust", "exhaust%s%s" % (r, L))
    m.box("trim", x - r * 0.75, y - r * 0.75, z - L / 2, x + r * 0.75, y + r * 0.75, z + L / 2 - 0.6, M.void, name="exhaust")


def well(m, x_in, x_out, y, z, R, n=8, arc=200.0, mat=None, wall=True, low=None):
    """The inside of a wheel arch, both sides: a dark tunnel round the wheel, and the wall behind it. `low` is how far down it comes,
    for a body that's high off its axles."""
    if low is not None and low > y - R * 0.17:
        arc = 2 * math.degrees(math.acos(min(1.0, (low - y) / R)))
    mat = mat or M.flat((22, 22, 25), 0.12, edged=False)
    half = (x_out - x_in) / 2
    for s in (-1, 1):
        m.ring("trim", (s * (x_in + half), y, z), R, R + 0.2, half, n, mat, 0, "wheel_well", "well%s" % R, start=-arc / 2, arc=arc)
        if wall:
            def cut(F, y=y, z=z):
                return (np.hypot(F.y - y, F.z - z) < R + 0.3) & (F.y > (y - R * 0.5 if low is None else max(low, y - R * 0.5)))
            m.panel("trim", [(s * x_in, y - R, z - R), (s * x_in, y + R, z - R), (s * x_in, y + R, z + R), (s * x_in, y - R, z + R)], mat, out=(s, 0, 0), cut=cut, name="wheel_well")


def flare(m, x, y, z, R, thick=0.6, half=0.6, n=10, arc=190.0, mat=None, bone="body", out=0.0):
    """The lip round a wheel arch, both sides."""
    for s in (-1, 1):
        m.ring(bone, (s * (x + out), y, z), R - 0.15, R + thick, half, n, mat or M.paint, 0, "arch", None, start=-arc / 2, arc=arc)


def suspension(m, y, z, x=8.0, spring=True):
    m.rod("trim", (-x, y, z), (x, y, z), 0.6, M.iron, "axle")
    m.box("trim", -1.6, y - 1.5, z - 1.5, 1.6, y + 1.5, z + 1.5, M.iron, name="differential")
    if spring:
        for s in (-1, 1):
            for i in range(4):
                m.box("trim", s * (x - 1.5) - 0.8, y + 0.6 + i * 0.9, z - 0.8, s * (x - 1.5) + 0.8, y + 1.0 + i * 0.9, z + 0.8, M.flat((190, 60, 40), 0.03), rot=(0, 20 * i, 0), name="spring", share="spring")


def handle(m, x, y, z, L=2.6, mat=None, bone="body", side=None, cup=True):
    """Door handles on both sides (or one)."""
    for s in ((-1, 1) if side is None else (side,)):
        if cup:
            m.box("trim", s * (x - 0.05) - 0.02, y - 0.55, z - L / 2 + 0.2, s * (x - 0.05) + 0.06, y + 0.55, z + L / 2 - 0.4, M.flat((26, 27, 30), 0.03, edged=False), name="handle_cup")
        m.box(bone, s * (x + 0.05), y - 0.05, z - L / 2, s * (x + 0.5), y + 0.45, z + L / 2, mat or M.paint_edged, name="handle")


def tow_hook(m, x, y, z, mat, bone="trim"):
    m.box(bone, x - 0.5, y - 0.4, z - 1, x + 0.5, y + 0.4, z + 0.4, mat, name="tow_hook")
    m.box(bone, x - 0.5, y - 1.2, z - 1, x + 0.5, y - 0.4, z - 0.4, mat, name="tow_hook")


def roundel(m, bone, c, ax, sign, r, mat, name="", share=None, ao=1.0):
    """A round, flat piece about `c`, facing along an axis (0 x, 1 y, 2 z)."""
    u, v = np.eye(3)[(ax + 1) % 3], np.eye(3)[(ax + 2) % 3]
    k = math.ceil(r * S) / S
    c = np.array(c, float)
    cube = m.panel(bone, [c - u * k - v * k, c + u * k - v * k, c + u * k + v * k, c - u * k + v * k], mat, out=np.eye(3)[ax] * sign, name=name, share=share, ao=ao,
                   cut=lambda F: np.linalg.norm(F.P - F.cube.pivot_mid, axis=-1) <= r + 0.02)
    cube.pivot_mid = (cube.bone.matrix() @ np.append(cube.pivot, 1))[:3]
    return cube


def tube(m, bone, a, b, r, mat, n=10, name="tube", share=None, r0=0.0):
    """A round bar along one axis from a to b; with `r0`, a pipe."""
    a, b = np.array(a, float), np.array(b, float)
    ax = int(np.argmax(np.abs(b - a)))
    half = abs(b[ax] - a[ax]) / 2
    if r0:
        m.ring(bone, (a + b) / 2, r0, r, half, n, mat, ax, name, share)
        return
    m.ring(bone, (a + b) / 2, 0.0, r, half, n, mat, ax, name, share, only=["up"])
    for p in (a, b):
        roundel(m, bone, p, ax, np.sign(p[ax] - (a + b)[ax] / 2), r * (math.cos(math.pi / n) * 1.02 if SNUG else 1.03), mat, name, share and share + "end")


def lathe(m, bone, c, prof, n, mat, name="", start=0.0, only=None, ao=1.0):
    """A turned shape about a line along z through c: prof is [(z, radius), ...]; each side is a flat panel."""
    c = np.array(c, float)
    for i in range(n):
        t0, t1 = [2 * math.pi * (i + k) / n + math.radians(start) for k in (0, 1)]
        d = np.array([math.cos((t0 + t1) / 2), math.sin((t0 + t1) / 2), 0])
        for (z0, r0), (z1, r1) in zip(prof, prof[1:]):
            pts = [c + (r0 * math.cos(t0), r0 * math.sin(t0), z0), c + (r0 * math.cos(t1), r0 * math.sin(t1), z0),
                   c + (r1 * math.cos(t1), r1 * math.sin(t1), z1), c + (r1 * math.cos(t0), r1 * math.sin(t0), z1)]
            out = d * abs(z1 - z0) + np.array([0, 0, (r0 - r1) * (1 if z1 > z0 else -1)])
            m.panel(bone, pts, mat, out=out, name=name, ao=ao)
