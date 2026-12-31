"""What a long way from home takes: tents on the roof, snorkels up the windshield's pillar, cans on the back, water tanks, and kitchens
that slide out over the tailgate. (What they do is in com.reiko.cars.expedition.)

A tent's drawn pitched, about its zero: on top of the roof, in the middle, at the middle of the ones that fold out over the side, and at
the front end of the long ones. Its canvas is on `leaf_` bones and goes up from where it stands; what folds, slides or lifts is on
`tip_` ones, and so is all that hangs below the roof: a ladder, and an annex, which are made as long as it takes to reach the ground.
How it looks put away, if that isn't just the same thing shut, is a shape of its own, <tent>_packed.

A drawer's drawn out, on `leaf_` bones, with its lid up (or down) on `tip_` ones; a rack of cans on the back is on `leaf_` ones, and
swings out of the way of whatever opens there. The sums for all that are in com.reiko.cars.custom.Leaves."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from custom_bits import bars
from custom_cabin import pillar
from custom_campers import BIRCH, BRASS, CAST, COPPER, GLASS, GLOW, OAK, PINE, WALNUT, WHITE, key, quilted, solar, spun
from custom_rigs import BLACKED, POLISH, STAINLESS
from kit import grain, noise

OLIVE = M.flat((86, 92, 62), 0.07)
BLACK = M.flat((36, 37, 41), 0.06)
GREY = M.flat((94, 97, 104), 0.06)
RUBBER = M.rubber
TREAD = M.tread_plate((186, 189, 196))
TAPE = M.flat((176, 180, 186), 0.05)
PVC = M.flat((206, 208, 204), 0.04)
RED, BLUE, YELLOW = M.flat((196, 44, 36), 0.05), M.flat((48, 104, 176), 0.05), M.flat((238, 184, 44), 0.04)
DARK = M.flat((30, 28, 30), 0.05, edged=False)


# ---------------------------------------------------------------- canvas

def canvas(c, c2=None):
    """Heavy cloth, with the light coming through it a little."""
    c = M.col(c)

    def f(F, rgba):
        k = 0.965 + 0.07 * grain(F.P, 5) + 0.06 * (noise(F.P, 3.0, 9) - 0.5)
        rgba[..., :3] = c * k[..., None]
        seam = np.abs((F.a - F.w / 2 + 100 * 7.0) % 7.0 - 3.5) > 3.36
        rgba[seam, :3] *= 0.86
    return f


LIGHT = canvas((226, 224, 218))  # (what takes its color)
SAND, SLATE, FOREST, CHAR = canvas((198, 176, 132)), canvas((104, 110, 118)), canvas((70, 88, 66)), canvas((66, 68, 74))
NET = M.on(M.mesh((40, 42, 46), (74, 78, 84), 0.5))


def polygon(pts, p, q):
    """Which texels are inside a convex polygon."""
    ok = np.ones(p.shape, bool)
    area = sum(a[0] * b[1] - b[0] * a[1] for a, b in zip(pts, pts[1:] + pts[:1]))
    for a, b in zip(pts, pts[1:] + pts[:1]):
        side = (b[0] - a[0]) * (q - a[1]) - (b[1] - a[1]) * (p - a[0])
        ok &= side * np.sign(area) >= 0
    return ok


def windowed(base, windows, axes="x", net=NET, trim=(58, 60, 64)):
    """Cloth with net windows sewn in, in a dark binding. Each is a polygon in (x or z, y)."""
    def f(F, rgba):
        r = base(F, rgba)
        rgba = rgba if r is None else r
        p = F.x if axes == "x" else F.z
        for w in windows:
            cx, cy = np.mean([a for a, _ in w]), np.mean([b for _, b in w])
            inner = [(cx + (a - cx) * 0.86, cy + (b - cy) * 0.86) for a, b in w]
            rim, hole = polygon(w, p, F.y), polygon(inner, p, F.y)
            rgba[rim, :3] = trim
            view = rgba.copy()
            net(F, view)
            rgba[hole, :3] = view[hole, :3]
        return rgba
    return f


def box_window(p0, p1, y0, y1):
    return [(p0, y0), (p1, y0), (p1, y1), (p0, y1)]


def ladder(m, x, z, foot, lean=4.6, wide=2.0, mat=M.alu, rung=None, n=8, bone="tip_trim"):
    """From the edge of what it leans on down to the ground, on the right: its top's just under that."""
    top = -0.3
    for q in (-1, 1):
        m.rod(bone, (x, top, z + q * wide), (x + lean, foot, z + q * wide), (0.22, 0.34), mat, "tent_ladder")
    for i in range(n):
        t = (i + 0.7) / (n + 0.2)
        m.rod(bone, (x + lean * t, top + (foot - top) * t, z - wide), (x + lean * t, top + (foot - top) * t, z + wide), (0.16, 0.3), rung or mat, "tent_ladder")


def hang_lantern(m, x, y, z):
    m.rod("leaf_trim", (x, y, z), (x, y - 1.0, z), 0.08, M.black, "lantern_hook")
    P.tube(m, "leaf_trim", (x, y - 1.0, z), (x, y - 1.3, z), 0.6, M.black, 8, "lantern_cap", "tlcap")
    P.tube(m, "leaf_lights", (x, y - 1.3, z), (x, y - 2.5, z), 0.5, M.flat((255, 222, 150), 0.0, edged=False), 8, "lantern_glass", "tlglass")
    P.tube(m, "leaf_trim", (x, y - 2.5, z), (x, y - 2.8, z), 0.6, M.black, 8, "lantern_base", "tlbase")


# ---------------------------------------------------------------- tents

LONG = 30.0  # how long the ones are that lie along the roof


def wide(s):
    """Half as wide as a tent's floor is."""
    return round(s.xr - 0.6, 2)


def fold_out(m, s, z0, z1, high, body, fly, bone="leaf_paint"):
    """One whose floor's in two halves, hinged over the car's right side: as wide again as the roof, out past it."""
    w = wide(s)
    floor = M.on(M.flat((70, 72, 74), 0.06), M.slats((52, 54, 56), (78, 80, 82), 2.0, 0.15))
    m.box("trim", -w, 1.5, z0, w, 2.5, z1, floor, name="tent_base", split=15)
    m.box("tip_trim", w, 1.5, z0, 3 * w, 2.5, z1, floor, name="tent_base", split=15)
    for z in (z0 + 1.2, z1 - 1.2):
        m.box("trim", w - 1.0, 1.35, z - 0.6, w, 2.65, z + 0.6, M.alu, name="tent_hinge")
        m.box("tip_trim", w, 1.35, z - 0.6, w + 1.0, 2.65, z + 0.6, M.alu, name="tent_hinge")
    ye, e, out = 5.6, 3 * w, 5.4  # the walls' height at the ends; how far out its floor goes; and its porch
    door = e - 4.2
    yd = high - (high - ye) * (door - w) / (2 * w - 0.4)
    k = max(1, math.ceil((z1 - z0) / 14))
    zs = [z0 + (z1 - z0) * i / k for i in range(k + 1)]
    for a, b in zip(zs, zs[1:]):
        m.panel(bone, [(-w + 0.4, ye, a), (w, high, a), (w, high, b), (-w + 0.4, ye, b)], body, out=(-1, 1, 0), name="tent_roof")
        m.panel(bone, [(w, high, a), (door, yd, a), (door, yd, b), (w, high, b)], body, out=(1, 1, 0), name="tent_roof")
        m.panel(bone, [(-w, 2.5, a), (-w + 0.4, ye, a), (-w + 0.4, ye, b), (-w, 2.5, b)], body, out=(-1, 0, 0), name="tent_end")
        # its porch, propped up over the ladder
        m.panel(bone, [(door, yd, a), (e + out, yd - 0.9, a), (e + out, yd - 0.9, b), (door, yd, b)], body, out=(0.2, 1, 0), name="tent_porch")
        # and a fly over the ridge
        m.panel("leaf_trim", [(w - 0.62 * w, high - (high - ye) * 0.62 * w / (2 * w - 0.4) + 0.7, a), (w, high + 0.7, a), (w, high + 0.7, b), (w - 0.62 * w, high - (high - ye) * 0.62 * w / (2 * w - 0.4) + 0.7, b)], fly, out=(-1, 1, 0), name="tent_fly")
        m.panel("leaf_trim", [(w, high + 0.7, a), (w + 0.62 * w, high - (high - ye) * 0.62 * w / (2 * w - 0.4) + 0.7, a), (w + 0.62 * w, high - (high - ye) * 0.62 * w / (2 * w - 0.4) + 0.7, b), (w, high + 0.7, b)], fly, out=(1, 1, 0), name="tent_fly")
    side = [(-w, 2.5), (-w + 0.4, ye), (w, high), (e - 0.6, yd - (high - ye) * 3.6 / (2 * w - 0.4)), (e - 0.3, 2.5)]
    glass = [[(w - 7.0, 5.2), (w - 1.0, 5.2), (w - 1.0, high - 4.0), (w - 7.0, high - 6.4)], [(w + 1.0, 5.2), (w + 7.0, 5.2), (w + 7.0, high - 6.4), (w + 1.0, high - 4.0)]]
    for z, d in ((z0 + 0.15, -1), (z1 - 0.15, 1)):
        m.panel(bone, [(x, y, z) for x, y in side], windowed(body, glass), out=(0, 0, d), along=(1, 0, 0), name="tent_side")
        for g in glass:  # a flap rolled up over each
            (a, _), (b, _), (_, yb), (_, ya) = g
            m.rod("leaf_trim", (a, ya + 0.5, z + d * 0.35), (b, yb + 0.5, z + d * 0.35), 0.34, fly, "tent_flap", square=False)
    # inside, by the light of a lantern: a mattress, and somebody's sleeping bag
    m.panel("leaf_trim", [(e - 1.0, 2.6, z0 + 0.4), (e - 1.0, yd - 0.3, z0 + 0.4), (e - 1.0, yd - 0.3, z1 - 0.4), (e - 1.0, 2.6, z1 - 0.4)],
            M.on(M.flat((62, 54, 46), 0.08, edged=False)), out=(1, 0, 0), name="tent_inside", cut=lambda F: (np.abs(F.z - z0 - 0.4) < 1.2) | (np.abs(F.z - z1 + 0.4) < 1.2) | (F.y > yd - 1.2))
    m.box("leaf_trim", -w + 0.8, 2.5, z0 + 0.8, e - 1.4, 3.6, z1 - 0.8, M.flat((232, 230, 224), 0.05), name="tent_mattress", split=15)
    bags = (canvas((186, 84, 56)), canvas((60, 104, 132)), canvas((206, 160, 70)))
    n = max(1, round((z1 - z0) / 14))
    for i in range(n):
        a, b = z0 + 1.0 + (z1 - z0 - 2.0) * i / n, z0 + 1.0 + (z1 - z0 - 2.0) * (i + 1) / n
        m.box("leaf_trim", -w + 15.6 if n > 1 else e - 27.6, 3.6, a + 0.4, e - 1.8, 4.3, b - 0.4, bags[i], name="sleeping_bag", split=15)
    if n > 1:  # and one lying the other way, along the end
        m.box("leaf_trim", -w + 1.2, 3.6, z0 + 1.2, -w + 14.6, 4.3, z1 - 1.2, bags[2], name="sleeping_bag", split=15)
    for z in (z0 + 0.3, z1 - 0.3):
        m.rod("leaf_trim", (e - 0.2, 2.5, z), (e + out - 0.2, yd - 1.0, z), 0.14, M.alu, "tent_pole")
        m.rod("leaf_trim", (w, 2.5, z), (w, high, z), 0.2, M.alu, "tent_pole")
    hang_lantern(m, e + 1.0, yd - 0.4, z0 + 2.6)
    return w, e


def packed(m, s, z0, z1, cover, straps, bolts=2):
    """Folded in half, under its cover."""
    w = wide(s)
    top, y = 6.6, 1.5
    zm = (z0 + z1) / 2
    prof = [(-w - 0.3, y + 0.8), (-w - 0.3, top - 1.0), (-w + 1.2, top), (w - 1.2, top), (w + 0.3, top - 1.0), (w + 0.3, y + 0.8)]
    k = max(1, math.ceil((z1 - z0) / 14))
    zs = [z0 - 0.3 + (z1 - z0 + 0.6) * i / k for i in range(k + 1)]
    for a, b in zip(zs, zs[1:]):
        for p, q in zip(prof, prof[1:]):
            m.panel("trim", [(*p, a), (*q, a), (*q, b), (*p, b)], cover, out=((p[0] + q[0]) / 2 / w, 1 if p[1] == q[1] else 0.1, 0), name="tent_cover")
    for z, d in ((zs[0], -1), (zs[-1], 1)):
        m.panel("trim", [(x, y, z) for x, y in prof], cover, out=(0, 0, d), along=(1, 0, 0), name="tent_cover")
    n = bolts
    for i in range(n):
        z = z0 + (z1 - z0) * (i + 0.5) / n + (0.0 if n > 1 else zm)
        for p, q in zip(prof, prof[1:]):
            up = lambda v: (v[0] + math.copysign(0.12, v[0]), v[1] + (0.12 if v[1] > 3 else 0), z)
            m.rod("trim", up(p), up(q), (0.1, 0.42), straps, "tent_strap")
        m.box("trim", w + 0.35, 3.4, z - 0.6, w + 0.75, 4.4, z + 0.6, M.steel, name="tent_buckle")


def roofext_tent(m, s):
    """Canvas on hoops: it folds out over the side of the car, onto its own ladder."""
    bars(m, s)
    w, e = fold_out(m, s, -7.8, 8.0, 14.6, LIGHT, FOREST)
    ladder(m, e - 0.4, 0.0, -s.roof)


def roofext_tent_packed(m, s):
    packed(m, s, -7.8, 8.0, FOREST, M.flat((206, 120, 36), 0.05))


def roofext_family(m, s):
    """The same idea for everybody at once, with a room hung under the end that sticks out."""
    bars(m, s, (3.0, 25.0))
    z0, z1 = 0.6, 27.6
    w, e = fold_out(m, s, z0, z1, 17.0, LIGHT, SLATE)
    foot = -s.roof
    a, b = w + 3.0, e - 0.4
    wall = canvas((214, 208, 194))
    n = 2
    for i in range(n):
        p, q = z0 + 0.4 + (z1 - z0 - 0.8) * i / n, z0 + 0.4 + (z1 - z0 - 0.8) * (i + 1) / n
        mid = (p + q) / 2
        win = [box_window(mid - 4.2, mid + 4.2, foot * 0.62, foot * 0.24)]
        m.panel("tip_paint", [(b, -0.2, p), (b, foot, p), (b, foot, q), (b, -0.2, q)], windowed(LIGHT, win, "z"), out=(1, 0, 0), along=(0, 0, 1), name="annex")
        m.panel("tip_trim", [(a, -0.2, p), (a, foot, p), (a, foot, q), (a, -0.2, q)], wall, out=(-1, 0, 0), along=(0, 0, 1), name="annex")
    for z, d in ((z0 + 0.4, -1), (z1 - 0.4, 1)):
        c = (a + b) / 2

        def zipped(F, rgba, c=c):
            LIGHT(F, rgba)
            t = np.abs(np.hypot((F.x - c) / 4.6, np.clip(F.y - foot * 0.45, 0, None) / 9.0) - 1.0) < 0.05
            t |= (np.abs(np.abs(F.x - c) - 4.6) < 0.16) & (F.y < foot * 0.45)
            rgba[t, :3] = (70, 70, 74)
            rgba[(np.abs(F.x - c - 3.9) < 0.3) & (np.abs(F.y - foot * 0.6) < 0.5), :3] = (230, 180, 60)
        m.panel("tip_paint", [(a, -0.2, z), (b, -0.2, z), (b, foot, z), (a, foot, z)], zipped, out=(0, 0, d), along=(1, 0, 0), name="annex_door")
    ladder(m, e - 0.2, (z0 + z1) / 2, foot, lean=5.6)


def roofext_family_packed(m, s):
    packed(m, s, 0.6, 27.6, SLATE, M.flat((206, 120, 36), 0.05), 3)


def shell(m, bone, w, z0, z1, y0, y1, mat, r=1.6):
    """A lid with its edges rounded off, narrower at the nose."""
    n = 2
    zs = [z0, z0 + 2.4, z0 + (z1 - z0) / 2, z1 - 1.0, z1]
    size = [(0.86, 0.45), (1.0, 1.0), (1.0, 1.0), (1.0, 1.0), (0.96, 0.7)]
    secs = []
    for z, (kx, ky) in zip(zs, size):
        W, T = w * kx, y0 + (y1 - y0) * ky
        secs.append((z, [(W, y0), (W, max(y0 + 0.2, T - r * 0.7)), (W - r, T), (0, T + 0.15)]))
    m.loft(bone, secs, mat, name="tent_lid", tol=0.3)
    for (z, pts), d in ((secs[0], -1), (secs[-1], 1)):
        full = [(x, y, z) for x, y in pts] + [(-x, y, z) for x, y in reversed(pts[:-1])]
        m.panel(bone, full, mat, out=(0, 0, d), along=(1, 0, 0), name="tent_lid_end")


def roofext_hardshell(m, s):
    """A shell in two halves, and gas struts that lift the top one straight up."""
    w, L, H = wide(s) + 0.2, LONG, 14.4
    bars(m, s, (5.0, L - 9.0))
    m.box("trim", -w, 1.4, 0.0, w, 2.6, L, M.on(M.flat((50, 52, 56), 0.06)), name="tent_tray", split=15)
    shell(m, "tip_paint", w + 0.1, -0.1, L + 0.1, H, H + 2.4, M.paint_edged)
    m.box("tip_trim", -w + 0.2, H - 0.15, 0.6, w - 0.2, H + 0.05, L - 0.4, SLATE, name="tent_lining", split=15)
    x = w - 0.5
    body = canvas((168, 172, 176))
    n = 2
    for i in range(n):
        a, b = 0.6 + (L - 1.2) * i / n, 0.6 + (L - 1.2) * (i + 1) / n
        c = (a + b) / 2
        for q in (-1, 1):
            shut = [box_window(c - 4.6, c + 4.6, 5.0, H - 2.6)] if not (q > 0 and i == 1) else []
            door = lambda F, q=q, i=i, c=c: ~((np.abs(F.z - c) < 5.0) & (F.y > 2.9) & (F.y < H - 1.6)) if q > 0 and i == 1 else np.ones(F.y.shape, bool)
            m.panel("leaf_trim", [(q * x, 2.6, a), (q * x, H, a), (q * x, H, b), (q * x, 2.6, b)], windowed(body, shut, "z"), out=(q, 0, 0), along=(0, 0, 1), cut=door, name="tent_wall")
            if shut:
                m.rod("leaf_trim", (q * (x + 0.35), H - 2.0, c - 4.6), (q * (x + 0.35), H - 2.0, c + 4.6), 0.4, SLATE, "tent_flap", square=False)
    c = 0.6 + (L - 1.2) * 0.75
    m.panel("leaf_trim", [(x, H - 1.6, c - 5.2), (x, H - 1.6, c + 5.2), (x + 7.0, H - 3.2, c + 5.2), (x + 7.0, H - 3.2, c - 5.2)], SLATE, out=(0.2, 1, 0), name="tent_porch")
    for q in (-1, 1):
        m.rod("leaf_trim", (x, 4.4, c + q * 5.0), (x + 6.8, H - 3.3, c + q * 5.0), 0.14, M.alu, "tent_pole")
    for z, d in ((0.6, -1), (L - 0.6, 1)):
        m.panel("leaf_trim", [(-x, 2.6, z), (x, 2.6, z), (x, H, z), (-x, H, z)], windowed(body, [box_window(-5.0, 5.0, 5.4, H - 3.0)]), out=(0, 0, d), along=(1, 0, 0), name="tent_wall")
    for q in (-1, 1):
        for z in (1.6, L - 1.6):
            m.rod("leaf_trim", (q * (x - 0.6), 2.6, z), (q * (x - 0.6), H, z), 0.26, M.chrome, "tent_strut")
    m.box("leaf_trim", -x + 0.4, 2.6, 1.0, x - 0.4, 3.6, L - 1.0, M.flat((226, 224, 216), 0.05), name="tent_mattress", split=15)
    m.box("leaf_trim", -x + 0.8, 3.6, 9.0, -0.4, 4.3, L - 1.4, canvas((66, 110, 120)), name="sleeping_bag", split=15)
    m.box("leaf_trim", 0.4, 3.6, 9.0, x - 0.8, 4.3, L - 1.4, canvas((196, 120, 60)), name="sleeping_bag", split=15)
    for q in (-1, 1):
        m.box("leaf_trim", q * x / 2 - 3.2, 3.6, 2.0, q * x / 2 + 3.2, 4.9, 6.4, WHITE, name="tent_pillow")
    hang_lantern(m, x + 1.2, H - 2.0, c - 3.8)
    ladder(m, w + 0.2, c, -s.roof)
    for z in (4.0, L - 4.0):  # what holds it shut
        m.box("trim", w, 1.6, z - 0.5, w + 0.4, 2.9, z + 0.5, M.steel, name="tent_latch")


WEDGE = 33.0  # how steep the lid of one that opens like a clam is, in degrees, and how high it's hinged: com.reiko.cars.custom.Leaves goes by them too
HINGE = 6.6


def roofext_wedge(m, s):
    """A flat case, no bigger than a suitcase for a very tall person; it opens at the back, like a clam. The lid's all solar panel."""
    w, L = wide(s) + 0.2, LONG + 1.4
    bars(m, s, (5.0, L - 9.0))
    t = math.radians(WEDGE)
    y0 = HINGE
    at = lambda d, up=0.0: (y0 + d * math.sin(t) + up * math.cos(t), d * math.cos(t) - up * math.sin(t))
    grey = M.on(M.flat((40, 42, 46), 0.06))
    m.box("trim", -w, 1.4, 0.0, w, 2.2, L, grey, name="tent_tray", split=15)
    for q in (-1, 1):
        a, b = sorted((q * w, q * (w - 0.5)))
        m.box("trim", a, 2.2, 0.0, b, y0, L, grey, name="tent_tray_side", split=15)
        a, b = sorted((q * w, q * (w + 0.25)))
        m.box("trim", a, 1.7, 1.0, b, 2.3, L - 1.0, M.alu, name="tent_rail", split=15)
        for z in (6.0, L - 6.0):
            m.box("trim", a, 5.0, z - 0.6, b + (0.1 if q > 0 else 0), y0 + 0.5, z + 0.6, M.steel, name="tent_latch")
    for a, b in ((0.0, 0.5), (L - 0.5, L)):
        m.box("trim", -w + 0.5, 2.2, a, w - 0.5, y0, b, grey, name="tent_tray_end", split=15)
    skin = BLACKED
    for a, b in ((0.0, L / 2), (L / 2, L)):  # the lid: top, underside, and its edges
        (ya, za), (yb, zb), (yc, zc), (yd, zd) = at(a, 1.3), at(b, 1.3), at(b), at(a)
        m.panel("tip_trim", [(-w, ya, za), (w, ya, za), (w, yb, zb), (-w, yb, zb)], skin, out=(0, 1, -0.5), name="tent_lid")
        m.panel("tip_trim", [(-w, yd, zd), (w, yd, zd), (w, yc, zc), (-w, yc, zc)], CHAR, out=(0, -1, 0.5), name="tent_lining")
        for q in (-1, 1):
            m.panel("tip_paint", [(q * w, ya, za), (q * w, yb, zb), (q * w, yc, zc), (q * w, yd, zd)], M.paint_edged, out=(q, 0, 0), name="tent_edge")
        (pa, qa), (pb, qb) = at(a + (1.6 if a == 0 else 0.4), 1.42), at(b - (0.4 if a == 0 else 1.2), 1.42)
        m.panel("tip_trim", [(-w + 1.0, pa, qa), (w - 1.0, pa, qa), (w - 1.0, pb, qb), (-w + 1.0, pb, qb)], solar, out=(0, 1, -0.5), name="solar")
    for d, o in ((0.0, -1), (L, 1)):
        (ya, za), (yd, zd) = at(d, 1.3), at(d)
        m.panel("tip_paint", [(-w, ya, za), (w, ya, za), (w, yd, zd), (-w, yd, zd)], M.paint_edged, out=(0, 0.2, o), name="tent_edge")
    x = w - 0.4
    yt, zt = at(L - 0.6)
    body = canvas((150, 156, 128))
    for q in (-1, 1):
        for a, b in ((0.4, L / 2), (L / 2, L - 0.5)):
            tri = [(a, y0), (b, y0)] + ([(zt, yt)] if b > zt else [(b, y0 + b * math.tan(t))]) + ([(a, y0 + a * math.tan(t))] if a > 1 else [])
            win = [[(18.4, y0 + 1.6), (25.4, y0 + 1.6), (24.0, yt - 3.0), (18.4, y0 + 18.4 * math.tan(t) - 2.8)]] if b > zt else []
            m.panel("leaf_trim", [(q * x, y, z) for z, y in tri], windowed(body, win, "z"), out=(q, 0, 0), along=(0, 0, 1), name="tent_wall")
    foot, top = L - 0.5, zt
    lean = lambda y: foot + (top - foot) * (y - y0) / (yt - y0)
    m.panel("leaf_trim", [(-x, y0, foot), (x, y0, foot), (x, yt, top), (-x, yt, top)], body, out=(0, 0.2, 1), along=(1, 0, 0), name="tent_back",
            cut=lambda F: ~((np.abs(F.x) < x - 2.4) & (F.y > y0 - 0.1) & (F.y < yt - 2.4)))
    m.panel("leaf_trim", [(-x + 2.2, yt - 2.2, lean(yt - 2.2)), (x - 2.2, yt - 2.2, lean(yt - 2.2)), (x - 2.2, yt - 3.0, L + 7.0), (-x + 2.2, yt - 3.0, L + 7.0)], CHAR, out=(0, 1, 0.2), name="tent_porch")
    for q in (-1, 1):
        m.rod("leaf_trim", (q * (x - 2.4), y0, foot), (q * (x - 2.4), yt - 3.1, L + 6.8), 0.14, M.alu, "tent_pole")
        m.rod("leaf_trim", (q * (x - 0.5), y0, L - 8.0), (q * (x - 0.5), y0 + (L - 12.0) * math.tan(t), L - 12.0), 0.24, M.chrome, "tent_strut")
    m.box("trim", -w + 0.5, 2.2, 0.5, w - 0.5, 3.1, L - 0.5, M.flat((226, 224, 216), 0.05), name="tent_mattress", split=15)
    m.box("trim", -w + 0.8, 3.1, 1.0, w - 0.8, 3.8, L - 8.0, quilted((176, 84, 60), (222, 190, 120), (74, 110, 116), 2.5), name="sleeping_bag", split=15)
    for q in (-1, 1):
        m.box("trim", q * w / 2 - 3.2, 3.1, L - 6.6, q * w / 2 + 3.2, 4.4, L - 1.6, WHITE, name="tent_pillow")
    hang_lantern(m, x - 3.4, yt - 2.6, L + 1.8)
    ladder(m, w + 0.2, L - 5.0, -s.roof)


def stripes(F, rgba):
    rgba[..., :3] = np.where((np.floor(F.a / 1.2).astype(int) % 2 == 0)[..., None], (226, 220, 204), (112, 128, 150))
    rgba[..., :3] *= (0.95 + 0.1 * grain(F.P, 3))[..., None]


TARP = M.on(canvas((52, 104, 178)))


def roofext_tarp(m, s):
    """Two pallets, somebody's old mattress and a blue tarp."""
    w, L = wide(s) - 0.4, LONG - 1.0
    for z0 in (0.4, 15.0):
        for q in (-1, 0, 1):
            m.box("trim", q * (w - 1.0) - 0.8, 0.1, z0, q * (w - 1.0) + 0.8, 1.3, z0 + 14.0, PINE, name="pallet", split=15)
        for i in range(6):
            z = z0 + 0.1 + i * 2.44
            m.box("trim", -w, 1.3, z, w, 1.8, z + 1.7, PINE, name="pallet", share="pallet%d" % (i % 3), split=15)
    m.box("trim", -w + 0.6, 1.8, 0.8, w - 0.6, 3.5, L - 0.8, {"*": stripes, "up": stripes}, name="mattress", split=15)
    for z in (5.0, 24.0):  # what it's tied on with
        for q in (-1, 1):
            m.rod("trim", (q * w, 1.6, z), (q * (s.xr + 0.2), s.eave - s.roof, z), 0.14, M.flat((214, 186, 120), 0.1), "rope")
        m.rod("trim", (-w, 1.9, z), (w, 1.9, z), 0.14, M.flat((214, 186, 120), 0.1), "rope")
    H, x, y = 13.6, w + 3.6, 3.2
    for z in (1.0, L - 1.0):
        m.rod("leaf_trim", (0, 1.8, z), (0, H + 1.0, z), 0.4, M.wood((132, 98, 62)), "pole", square=False)
    m.rod("leaf_trim", (0, H - 0.2, 0.0), (0, H - 0.2, L), 0.12, M.flat((214, 186, 120), 0.1), "rope")
    k = 2
    for i in range(k):
        a, b = -0.6 + (L + 1.2) * i / k, -0.6 + (L + 1.2) * (i + 1) / k
        for q in (-1, 1):
            m.panel("leaf_paint", [(0, H, a), (q * x, y, a), (q * x, y, b), (0, H, b)], M.on(LIGHT), out=(q, 1, 0), name="tarp")
            for z in (a + 0.4, b - 0.4):  # eyelets, and string to the gutter
                m.box("leaf_trim", q * x - 0.2, y - 0.1, z - 0.2, q * x + 0.2, y + 0.3, z + 0.2, BRASS, name="eyelet", share="eyelet")
                m.rod("leaf_trim", (q * x, y, z), (q * (w - 0.2), 1.2, z), 0.08, M.flat((214, 186, 120), 0.1), "string")
    m.box("leaf_trim", -w + 1.2, 3.5, 9.0, w - 1.2, 4.3, L - 1.6, quilted((150, 62, 52), (206, 178, 120), (72, 96, 82), 3.0), name="blanket", split=15)
    m.box("leaf_trim", -3.4, 3.5, 1.8, 3.4, 4.8, 6.0, WHITE, name="tent_pillow")
    hang_lantern(m, 1.2, H - 1.6, L - 1.6)
    ladder(m, w + 0.4, 18.0, -s.roof, mat=PINE, rung=PINE, n=6)


def roofext_tarp_packed(m, s):
    w, L = wide(s) - 0.4, LONG - 1.0
    P.tube(m, "trim", (-w + 1.4, 5.0, 12.0), (w - 1.4, 5.0, 12.0), 1.6, TARP, 10, "tarp_roll")
    for q in (-1, 1):
        m.ring("trim", (q * (w - 4.0), 5.0, 12.0), 1.5, 1.85, 0.3, 10, M.flat((214, 186, 120), 0.1), 0, "rope")
    for i, x in enumerate((-2.0, 0.4)):
        m.rod("trim", (x, 4.0, 14.6), (x + 0.8, 4.0, L - 1.6), 0.4, M.wood((132, 98, 62)), "pole", square=False)


def roofext_posts(m, r):
    """What holds a tent up over a pickup's bed: hoops from one rail to the other, as high as the cab's roof."""
    s, L = r.size, r.len
    n = 3 if L > 26 else 2
    y1 = s.roof + 0.1
    for i in range(n):
        z = 2.4 + (L - 5.4) * i / (n - 1)
        for q in (-1, 1):
            m.rod("trim", (q * (s.W - 1.6), s.r + r.R + 0.9, z), (q * (s.xr - 0.8), y1, z), (0.42, 0.6), BLACK, "bed_rack")
            m.box("trim", q * (s.W - 1.6) - 0.8, r.deck - 0.4, z - 1.0, q * (s.W - 1.6) + 0.8, r.deck + 0.6, z + 1.0, BLACK, name="bed_rack_foot")
        m.rod("trim", (-s.xr + 0.5, y1, z), (s.xr - 0.5, y1, z), (0.42, 0.6), BLACK, "bed_rack")
    ym = (r.deck + y1) / 2 + 0.6
    xm = (s.W - 1.6 + s.xr - 0.8) / 2
    for q in (-1, 1):
        m.rod("trim", (q * xm, ym, 2.4), (q * xm, ym, L - 3.0), (0.36, 0.3), BLACK, "bed_rack")
        m.rod("trim", (q * (s.xr - 0.8), y1, 2.4), (q * (s.xr - 0.8), y1, L - 3.0), (0.3, 0.4), BLACK, "bed_rack")


# ---------------------------------------------------------------- snorkels: out of the right front fender, and up the windshield's pillar

def run(c):
    """Where one goes: out of the fender (or, with no fender, the corner of the cab), back to the pillar, up that, and over the roof."""
    s = c.size
    flat = c.wheel is not None
    y = s.belt - (5.4 if flat else 3.0)
    z = 0.9 if flat else -3.8
    x = s.W + 0.75
    up = lambda yy, off=0.0: (s.xb + (s.xr - s.xb) * (yy - s.belt) / (s.eave - s.belt) + 1.05, yy, pillar(c, yy) - 0.5 + off)
    a = [(x, y, z), (x, y + 0.5, -0.4 if not flat else 0.6), up(s.belt + 1.4), up(s.eave - 0.4)]
    return a


def pipe(m, pts, r, mat, round_=True, name="snorkel"):
    for a, b in zip(pts, pts[1:]):
        m.rod("trim", a, b, r, mat, name, square=not round_)
    for p in pts[1:-1]:  # its elbows
        k = r if np.isscalar(r) else max(r)
        m.box("trim", *(v - k for v in p), *(v + k for v in p), mat, rot=(20, 0, 12), pivot=p, name=name)


def flange(m, p, mat, w=2.4, h=2.0):
    m.box("trim", p[0] - 0.95, p[1] - h, p[2] - w, p[0] - 0.3, p[1] + h, p[2] + w, mat, name="snorkel_flange")
    for q in (-1, 1):
        for u in (-1, 1):
            m.box("trim", p[0] - 0.3, p[1] + q * (h - 0.5) - 0.2, p[2] + u * (w - 0.5) - 0.2, p[0] - 0.12, p[1] + q * (h - 0.5) + 0.2, p[2] + u * (w - 0.5) + 0.2, M.steel, name="bolt", share="snbolt")


def clamps(m, c, mat, ts=(0.3, 0.8), r=0.95):
    pts = run(c)
    a, b = np.array(pts[2]), np.array(pts[3])
    for t in ts:
        p = a + (b - a) * t
        m.box("trim", p[0] - 1.3, p[1] - 0.35, p[2] - r, p[0] + r, p[1] + 0.35, p[2] + r, mat, name="snorkel_clamp")


def snorkel_ram(m, c):
    """Black plastic, with a mouth that faces the wind."""
    s, pts = c.size, run(c)
    flange(m, pts[0], BLACK)
    top = (pts[3][0], s.roof + 1.6, pts[3][2] + 0.3)
    pipe(m, pts + [top], (0.85, 0.8), BLACK, round_=False)
    clamps(m, c, M.steel, (0.82,))
    x, y, z = top[0], s.roof + 3.4, top[2]
    m.box("trim", x - 1.4, y - 1.7, z - 1.0, x + 1.4, y + 1.7, z + 1.5, {"*": BLACK, "north": M.on(M.slats((66, 68, 74), (10, 10, 11), 0.75, 0.25))}, name="snorkel_head")
    m.box("trim", x - 1.55, y + 1.3, z - 1.5, x + 1.55, y + 1.9, z + 1.1, BLACK, name="snorkel_brow")
    m.box("trim", x - 1.55, y - 1.9, z - 1.3, x + 1.55, y - 1.4, z + 0.9, BLACK, name="snorkel_brow")


def snorkel_cyclone(m, c):
    """The dust goes round and round in a glass bowl till it's had enough."""
    s, pts = c.size, run(c)
    flange(m, pts[0], BLACK)
    x, z = pts[3][0] + 0.2, pts[3][2] + 0.3
    pipe(m, pts + [(x, s.roof + 1.4, z)], 0.72, BLACK)
    clamps(m, c, BLACK)
    y = s.roof + 1.4
    P.tube(m, "trim", (x, y, z), (x, y + 0.7, z), 1.5, BLACK, 10, "bowl_foot")

    def dusty(F, rgba):
        GLASS(F, rgba)
        t = np.clip((y + 2.1 + 0.4 * noise(F.P, 1.0, 4) - F.y) / 0.3, 0, 1)
        rgba[..., :3] = rgba[..., :3] * (1 - t[..., None]) + np.array([172, 132, 84]) * t[..., None]
        rgba[..., 3] = rgba[..., 3] * (1 - t) + 255 * t
    P.tube(m, "trim", (x, y + 0.7, z), (x, y + 3.3, z), 1.95, dusty, 12, "bowl")
    P.tube(m, "trim", (x, y + 0.7, z), (x, y + 3.3, z), 0.5, BLACK, 6, "bowl_pipe")
    for i in range(6):  # vanes
        t = math.pi * i / 3
        m.box("trim", x + 1.5 * math.cos(t) - 0.35, y + 3.3, z + 1.5 * math.sin(t) - 0.35, x + 1.5 * math.cos(t) + 0.35, y + 3.8, z + 1.5 * math.sin(t) + 0.35, BLACK, name="vane", share="vane")
    spun(m, "trim", (x, y + 3.8, z), [(0.0, 2.2), (0.5, 2.0), (1.2, 0.8), (1.3, 0.05)], 12, RED, "bowl_lid")


def snorkel_stainless(m, c):
    """Four inches of polished pipe, welded up in rings, with a flap on top."""
    s, pts = c.size, run(c)
    flange(m, pts[0], POLISH, 2.6, 2.2)
    x, z = pts[3][0] + 0.25, pts[3][2] + 0.3
    end = (x, s.roof + 4.2, z)
    pipe(m, pts + [end], 0.95, M.chrome)
    clamps(m, c, POLISH, (0.25, 0.55, 0.85), 1.15)
    P.tube(m, "trim", (x, s.roof + 3.6, z), (x, s.roof + 4.4, z), 1.3, POLISH, 10, "pipe_end")
    P.roundel(m, "trim", (x, s.roof + 4.42, z), 1, 1, 1.0, M.void, "pipe_mouth")
    m.box("trim", x - 1.2, s.roof + 4.4, z - 1.1, x + 1.2, s.roof + 4.7, z + 1.3, POLISH, rot=(-34, 0, 0), pivot=(x, s.roof + 4.5, z + 1.3), name="rain_flap")
    m.box("trim", x - 0.2, s.roof + 3.2, z + 1.2, x + 0.2, s.roof + 4.8, z + 1.8, M.steel, name="flap_weight")


def snorkel_tall(m, c):
    """Off something that was driven onto a beach. It'll breathe with the whole car under."""
    s, pts = c.size, run(c)
    flange(m, pts[0], OLIVE, 2.8, 2.3)
    x, z = pts[3][0] + 0.3, pts[3][2] + 0.4
    top = s.roof + 17.0
    pipe(m, pts, 1.0, OLIVE)
    m.rod("trim", pts[3], (x, s.roof + 1.6, z), 1.0, OLIVE, "snorkel", square=False)
    for i in range(2):
        a, b = s.roof + 1.2 + 7.6 * i, s.roof + 1.2 + 7.6 * (i + 1)
        P.tube(m, "trim", (x, a, z), (x, b, z), 1.15, OLIVE, 10, "snorkel_pipe", "tallpipe")
        P.tube(m, "trim", (x, a, z), (x, a + 0.8, z), 1.45, BLACK, 10, "snorkel_ring", "tallring")
    m.rod("trim", (x, top - 1.2, z), (x, top + 0.4, z + 1.2), 1.0, OLIVE, "snorkel", square=False)
    m.rod("trim", (x, top + 0.4, z + 1.2), (x, top + 0.2, z + 3.0), 1.0, OLIVE, "snorkel", square=False)
    m.rod("trim", (x, top + 0.2, z + 3.0), (x, top - 1.4, z + 3.8), (1.15, 1.15), {"*": OLIVE, "east": M.mesh()}, "snorkel", square=False)
    clamps(m, c, BLACK, (0.3, 0.85), 1.2)
    yb = s.roof + 9.0
    m.rod("trim", (x, yb, z), (x - 5.0, s.roof, z + 6.0), 0.2, BLACK, "snorkel_stay")
    m.rod("trim", (x, yb, z), (x - 0.4, s.roof - 0.6, z + 8.5), 0.2, BLACK, "snorkel_stay")
    m.box("trim", x - 1.35, s.roof + 6.4, z - 0.6, x + 1.35, s.roof + 7.4, z + 0.6, M.flat((232, 232, 226), 0.05), name="depth_mark")


def snorkel_drainpipe(m, c):
    """Off the side of a house, with a good deal of tape."""
    s, pts = c.size, run(c)
    m.box("trim", pts[0][0] - 1.0, pts[0][1] - 1.6, pts[0][2] - 2.0, pts[0][0] - 0.4, pts[0][1] + 1.6, pts[0][2] + 2.0, M.planks((150, 112, 70), 1.4), name="patch")
    x, z = pts[3][0] + 0.2, pts[3][2]
    pipe(m, pts[:3] + [(x, s.eave + 0.2, z)], 0.78, PVC)
    a, b = np.array(pts[2]), np.array([x, s.eave + 0.2, z])
    for t in (0.06, 0.5, 0.54, 0.93):
        p = a + (b - a) * t
        d = (b - a) / np.linalg.norm(b - a) * 0.5
        m.rod("trim", p - d, p + d, 0.95, TAPE, "tape", square=False)
    spun(m, "trim", (x, s.eave + 0.2, z), [(0.0, 0.8), (1.6, 1.9), (1.9, 1.9)], 10, M.flat((190, 104, 66), 0.08), "flower_pot")
    P.roundel(m, "trim", (x, s.eave + 1.95, z), 1, 1, 1.7, M.mesh((30, 30, 32), (150, 154, 160), 0.75), "sieve")
    for i in range(3):
        m.box("trim", x - 1.3, a[1] + (b[1] - a[1]) * 0.28 + i * 0.32, pts[2][2] + (z - pts[2][2]) * 0.28 - 1.0, x + 1.0, a[1] + (b[1] - a[1]) * 0.28 + i * 0.32 + 0.16, pts[2][2] + (z - pts[2][2]) * 0.28 + 1.0,
              M.flat((214, 186, 120), 0.1), name="rope")


# ---------------------------------------------------------------- racks for cans, on the back: about the rear's zero

CAN = (5.4, 7.4, 2.6)  # how wide, high and deep a can is
SQUARE = {k: D.REARS[k] for k in ("n11", "n15", "m16", "m21", "s16", "s26", "l16", "l22", "l31", "l38", "l49")}  # the backs that are flat enough to hang one on


def rack(r):
    """Where one hangs: how high its arm is, how far back it starts, and where its hinge is across."""
    return round(r.lo - 1.3, 2), round(r.len + 0.9, 2), round(-r.size.W * 0.86, 2)


def swing_arm(m, r, x1, mat=BLACK):
    """A post at the left corner, and an arm along the back from it, that latches at the other end."""
    y, z, x0 = rack(r)
    m.box("trim", x0 - 0.8, y - 1.0, r.len - 0.8, x0 + 0.8, y + 2.4, z + 0.2, mat, name="rack_bracket")
    P.tube(m, "leaf_trim", (x0, y - 0.7, z + 1.2), (x0, y + 2.6, z + 1.2), 0.75, M.steel, 8, "rack_hinge")
    m.box("leaf_trim", x0, y - 0.45, z + 0.6, x1, y + 0.45, z + 1.6, mat, name="rack_arm", split=15)
    m.rod("leaf_trim", (x0, y + 2.3, z + 1.1), (x0 + 5.0, y + 0.3, z + 1.1), 0.3, mat, "rack_brace")
    m.box("leaf_trim", x1 - 0.4, y - 0.7, z - 0.2, x1 + 0.6, y + 0.7, z + 1.8, M.steel, name="rack_latch")
    m.box("leaf_lights", x1 - 1.6, y - 0.3, z + 1.55, x1 - 0.6, y + 0.3, z + 1.75, M.glow_red, name="rack_reflector")
    return y, z


def holder(m, x, y, z, turned=False, mat=BLACK):
    """An open box that a can stands in, and the strap over it."""
    w, h, d = CAN
    if turned:
        w, d = d, w
    a, b = w / 2 + 0.25, d / 2 + 0.25
    m.box("leaf_trim", x - a, y, z - b, x + a, y + 0.3, z + b, mat, name="can_tray")
    for q in (-1, 1):
        m.box("leaf_trim", x + q * a - 0.15, y, z - b, x + q * a + 0.15, y + 2.0, z + b, mat, name="can_tray", share="cantrayx%d" % turned)
        m.box("leaf_trim", x - a, y, z + q * b - 0.15, x + a, y + 2.0, z + q * b + 0.15, mat, name="can_tray", share="cantrayz%d" % turned)
    if turned:
        m.box("leaf_trim", x - 0.35, y + 2.0, z - b - 0.1, x + 0.35, y + 6.4, z - b + 0.1, mat, name="can_back", share="canback1")
    else:
        for q in (-1, 1):
            m.box("leaf_trim", x + q * 1.9 - 0.3, y + 2.0, z - b - 0.1, x + q * 1.9 + 0.3, y + 6.4, z - b + 0.1, mat, name="can_back", share="canback0")


def spots(id, r):
    """Where each can stands in the rack called that: the middle of its foot, and whether it's edge on."""
    y, z, _ = rack(r)
    k = min(1.0, r.size.W / 13)
    if id == "crate":
        return [(3.4 * k, y + 1.0, z + 3.4, False)]
    if id == "rear":
        return [(q * 3.2 + 0.4, y + 0.8, z + 3.2, False) for q in (-1, 1)]
    if id == "spare":
        return [(r.size.W * 0.62, y + 0.8, z + 3.2, True), (r.size.W * 0.62 - 3.4, y + 0.8, z + 3.2, True)]
    return [((i - 1.5) * 3.5 + 0.4, y + 0.8, z + 4.2, True) for i in range(4)]


def cans_crate(m, r):
    """A milk crate, on a plank, on a gate hinge."""
    y, z, x0 = rack(r)
    wood = M.planks((150, 112, 70), 1.4)
    m.box("trim", x0 - 0.9, y - 1.0, r.len - 0.8, x0 + 0.9, y + 1.6, z + 0.3, wood, name="rack_bracket")
    P.tube(m, "leaf_trim", (x0, y - 0.8, z + 1.0), (x0, y + 1.4, z + 1.0), 0.5, M.iron, 8, "rack_hinge")
    m.box("leaf_trim", x0, y - 0.5, z + 0.3, r.size.W * 0.62, y + 0.7, z + 1.1, wood, name="rack_arm", split=15)
    x, yy, zz, _ = spots("crate", r)[0]
    m.box("leaf_trim", x - 3.6, y - 0.7, z + 0.9, x + 3.6, y + 0.4, z + 5.8, wood, name="rack_shelf")
    blue = M.on(M.flat((206, 54, 46), 0.05), M.slats((206, 54, 46), (96, 24, 22), 1.0, 0.5, vertical=True))
    a, b = 3.2, 1.9
    m.box("leaf_trim", x - a, y + 0.4, zz - b, x + a, y + 0.7, zz + b, blue, name="crate")
    for q in (-1, 1):
        m.box("leaf_trim", x + q * a - 0.2, y + 0.4, zz - b, x + q * a + 0.2, y + 4.2, zz + b, blue, name="crate", share="cratex")
        m.box("leaf_trim", x - a, y + 0.4, zz + q * b - 0.2, x + a, y + 4.2, zz + q * b + 0.2, blue, name="crate", share="cratez")
    m.rod("leaf_trim", (x - a - 0.2, y + 2.4, zz + b + 0.3), (x + a + 0.2, y + 2.9, zz + b + 0.3), 0.18, M.flat((240, 200, 40), 0.05), "bungee")


def cans_rear(m, r):
    """Two cans side by side, on an arm that swings out of the way."""
    y, z = swing_arm(m, r, r.size.W * 0.70)
    for x, yy, zz, t in spots("rear", r):
        holder(m, x, yy - 0.3, zz, t)
        m.box("leaf_trim", x - 1.0, y - 0.3, z + 1.4, x + 1.0, yy - 0.3, zz + 0.8, BLACK, name="rack_foot")


def cans_spare(m, r):
    """A spare wheel, two cans, and somewhere to hang your boots."""
    s = r.size
    y, z = swing_arm(m, r, s.W * 0.86)
    R = min(s.r, 6.0)
    x, yy = -s.W * 0.22, y + R + 0.9
    m.box("leaf_trim", x - 1.0, y, z + 0.7, x + 1.0, yy + 1.0, z + 1.5, BLACK, name="rack_post")
    m.ring("leaf_trim", (x, yy, z + 3.4), R * 0.62, R, 1.9, 14, M.on(RUBBER, M.slats((38, 38, 41), (14, 14, 15), 0.75, 0.25, vertical=True)), 2, "spare_tire")
    for zz in (z + 1.6, z + 5.1):
        P.roundel(m, "leaf_trim", (x, yy, zz), 2, 1 if zz > z + 3 else -1, R * 0.64, M.iron, "spare_rim")
    P.tube(m, "leaf_trim", (x, yy, z + 5.1), (x, yy, z + 5.7), 1.2, M.steel, 8, "spare_hub")
    for i in range(5):
        t = 2 * math.pi * i / 5
        m.box("leaf_trim", x + 2.2 * math.cos(t) - 0.3, yy + 2.2 * math.sin(t) - 0.3, z + 5.05, x + 2.2 * math.cos(t) + 0.3, yy + 2.2 * math.sin(t) + 0.3, z + 5.4, M.steel, name="spare_nut", share="sparenut")
    for cx, cy, cz, t in spots("spare", r):
        holder(m, cx, cy - 0.3, cz, t)


def cans_four(m, r):
    """Four abreast, for the sort of trip where nobody's selling any."""
    y, z = swing_arm(m, r, r.size.W * 0.78)
    at = spots("four", r)
    a, b = at[0][0] - 2.0, at[-1][0] + 2.0
    m.box("leaf_trim", a, y + 0.1, z + 1.0, b, y + 0.5, z + 7.2, TREAD, name="can_shelf", split=15)
    for x, yy, zz, t in at:
        holder(m, x, yy - 0.3, zz, t)
    for yy in (y + 5.6,):
        m.rod("leaf_trim", (a, yy, z + 7.3), (b, yy, z + 7.3), 0.3, BLACK, "can_bar")
        for x in (a, b):
            m.rod("leaf_trim", (x, y + 0.3, z + 7.0), (x, yy, z + 7.3), 0.3, BLACK, "can_bar")
            m.rod("leaf_trim", (x, yy, z + 7.3), (x, yy, z + 1.2), 0.3, BLACK, "can_bar")
    for q in (-1, 1):
        m.rod("leaf_trim", (q * 4.0, y - 0.2, z + 1.0), (q * 4.0, y + 0.1, z + 6.6), (0.3, 0.4), BLACK, "can_brace")


# ---------------------------------------------------------------- the floor of a wagon, a van or a pickup's bed: what stands on it

class Hold:
    """How low its floor is, and from how far behind the bulkhead there's room: under a roof or in a bed, or up on a flatbed's boards."""

    def __init__(self, r, flat):
        s = r.size
        self.r, self.size, self.flat = r, s, flat
        self.floor = round(s.r + r.R + 0.76, 2) if flat else round(s.floor + 0.8, 2)
        self.front = 2.8 if flat else 1.9
        self.w = round(min(s.W - 2.6, s.xb + (s.xr - s.xb) * min(1.0, (r.deck + 6.0 - s.belt) / (s.eave - s.belt)) - 0.9), 2)
        self.top = self.floor + 7.4 if flat else r.deck  # how high what stands behind the cab is
        self.slide = round(r.deck + 0.45, 2)  # how high a drawer has to be to go out over the back
        self.back = round(r.len - 2.2, 2)
        self.deep = round(min(15.0, self.back - self.front - 3.9), 2)
        self.out = round(self.deep - 1.4, 2)  # and how far out it comes


HOLDS = {k + ("f" if flat else ""): Hold(r, flat) for k, r in SQUARE.items() for flat in (False, True)}
DEEP = {k: h for k, h in HOLDS.items() if h.deep >= 7.0}


def water_tank_bladder(m, h):
    """Soft, blue, and it sloshes. Strapped upright behind the seats."""
    r = h.r
    w, y0, y1, z0, z1 = h.w - 0.6, h.floor, h.top - 0.2, h.front, h.front + 3.0
    mid = (y0 + y1) / 2

    def soft(F, rgba):
        k = 0.9 + 0.2 * noise(F.P, 2.4, 6) + 0.05 * grain(F.P, 2)
        rgba[..., :3] = np.array([62, 128, 190]) * k[..., None]
    n = max(2, round(2 * w / 9))
    for i in range(n):
        a, b = -w + 2 * w * i / n, -w + 2 * w * (i + 1) / n
        m.box("trim", a + 0.1, y0 + 0.3, z0 + 0.3, b - 0.1, y1 - 0.4, z1 - 0.3, soft, name="bladder", split=15)
        m.box("trim", a + 0.9, y0 + 1.0, z0, b - 0.9, y1 - 1.2, z1, soft, name="bladder", split=15)
        m.rod("trim", (b, y0, z1 + 0.05), (b, y1, z1 + 0.05), (0.1, 0.4), M.flat((206, 120, 36), 0.05), "strap") if i < n - 1 else None
    m.box("trim", -w, y1 - 0.5, z0 + 0.8, w, y1, z1 - 0.8, M.flat((44, 96, 148), 0.06), name="bladder_seam", split=15)
    P.tube(m, "trim", (w - 3.0, y1 - 0.2, (z0 + z1) / 2), (w - 3.0, y1 + 0.9, (z0 + z1) / 2), 0.9, M.black, 8, "tank_cap")
    m.rod("trim", (-w + 2.0, y0 + 1.4, z1), (-w + 2.0, y0 + 1.4, z1 + 0.9), 0.36, BRASS, "tap")


def water_tank_steel(m, h):
    """Welded steel, with a pump, a hose and a gauge."""
    r = h.r
    w, y0, y1, z0, z1 = h.w - 0.2, h.floor, h.top - 0.1, h.front, h.front + 3.8
    x1 = w - 5.6
    m.box("trim", -w, y0, z0, x1, y1, z1, STAINLESS, name="tank", split=15)
    for x in np.linspace(-w + 2.0, x1 - 2.0, max(2, round((x1 + w) / 5))):
        m.box("trim", x - 0.3, y0, z0 - 0.15, x + 0.3, y1 + 0.15, z1 + 0.15, POLISH, name="tank_rib")
    P.tube(m, "trim", (-w + 3.6, y1, (z0 + z1) / 2), (-w + 3.6, y1 + 0.8, (z0 + z1) / 2), 1.2, BLUE, 10, "tank_cap")

    def gauge(F, rgba):
        rgba[..., :3] = (22, 26, 30)
        ok = (F.a > 0.2) & (F.a < F.w - 0.2) & (F.b > 0.2) & (F.b < F.h * 0.62)
        rgba[ok, :3] = (70, 160, 226)
    m.box("trim", x1 - 1.2, y0 + 1.2, z1 + 0.1, x1 - 0.5, y1 - 1.0, z1 + 0.35, {"*": M.steel, "south": gauge}, name="sight_glass")
    # the pump, beside it
    m.box("trim", x1 + 0.3, y0, z0 + 0.2, w, y0 + 0.7, z1, M.black, name="pump_foot")
    P.tube(m, "trim", (x1 + 0.8, y0 + 2.2, (z0 + z1) / 2), (w - 0.6, y0 + 2.2, (z0 + z1) / 2), 1.4, BLUE, 10, "pump")
    P.tube(m, "trim", (w - 1.4, y0 + 2.2, (z0 + z1) / 2), (w - 0.3, y0 + 2.2, (z0 + z1) / 2), 1.65, M.iron, 10, "pump_head")
    if y1 - y0 > 6.6:
        m.ring("trim", (x1 + 3.0, y1 - 1.4, z1 - 0.6), 0.8, 1.8, 0.5, 12, M.flat((44, 128, 84), 0.05), 2, "hose")
        m.ring("trim", (x1 + 3.0, y1 - 1.4, z1 + 0.4), 0.8, 1.7, 0.45, 12, M.flat((52, 142, 94), 0.05), 2, "hose")
    m.rod("trim", (x1 + 0.4, y0 + 4.0, z1 - 0.8), (x1 - 0.6, y0 + 4.0, z1 - 0.8), 0.3, COPPER, "pump_pipe", square=False)


def water_tank_shower(m, c):
    """A black pipe along the edge of the roof: the sun does the rest. A tap at the back, and a rose to stand under."""
    s = c.size
    z0, z1 = tube(c)
    x, y, r = -(s.xr + 1.35), s.roof - 0.1, 1.45
    P.tube(m, "trim", (x, y, z0), (x, y, z1), r, BLACK, 12, "shower_tube")
    for z in (z0 - 0.3, z1 - 0.5):
        P.tube(m, "trim", (x, y, z), (x, y, z + 0.8), r + 0.25, GREY, 12, "tube_end", "tubeend")
    for z in (z0 + 1.6, z1 - 2.2):
        m.ring("trim", (x, y, z), r - 0.1, r + 0.2, 0.35, 12, M.steel, 2, "tube_band", "tubeband")
        m.box("trim", x + 0.6, y - 0.4, z - 0.6, -s.xr + 1.2, y + 0.4, z + 0.6, M.steel, name="tube_bracket")
    P.tube(m, "trim", (x, y + r, z0 + 3.4), (x, y + r + 0.7, z0 + 3.4), 0.7, BLUE, 8, "tank_cap")
    m.rod("trim", (x, y, z1), (x, y, z1 + 1.0), 0.4, BRASS, "tap", square=False)
    m.box("trim", x - 0.9, y + 0.3, z1 + 0.5, x + 0.9, y + 0.7, z1 + 0.9, RED, name="tap_lever")
    hx = x - 4.6
    m.rod("trim", (x, y, z1 + 0.8), (hx, y + 1.4, z1 + 0.8), 0.24, M.chrome, "shower_arm", square=False)
    m.rod("trim", (hx, y + 1.4, z1 + 0.8), (hx, y + 0.4, z1 + 0.8), 0.24, M.chrome, "shower_arm", square=False)
    spun(m, "trim", (hx, y - 0.4, z1 + 0.8), [(0.0, 1.5), (0.5, 1.4), (0.9, 0.3)], 10, M.chrome, "shower_rose")
    P.roundel(m, "trim", (hx, y - 0.42, z1 + 0.8), 1, -1, 1.45, M.on(M.flat((150, 154, 160), 0.03), M.dots((40, 42, 46), [(i / 6, j / 6) for i in range(1, 6) for j in range(1, 6)], 0.14)), "shower_rose")


def tube(c):
    """How far back a shower's pipe starts and stops, along the cabin's roof."""
    a = c.head[0] + 1.2
    return round(a, 2), round(min(c.len - 0.6, a + 24.0), 2)


def rose(c):
    """Where the water comes out of it."""
    s = c.size
    return -(s.xr + 1.35) - 4.6, s.roof - 0.5, tube(c)[1] + 0.8


def water_tank_under(m):
    """Flat, and out of the way under the floor, with its tap where a kettle fits under it."""
    a, b, y0, y1, z = 4.6, 13.0, 1.6, 5.4, 6.4
    plastic = M.flat((52, 58, 66), 0.06)
    m.box("trim", a, y0, -z, b, y1, z, plastic, name="tank", split=15)
    for q in (-1, 1):
        m.box("trim", a - 0.2, y0 - 0.25, q * 3.8 - 0.6, b + 0.25, y0 + 0.05, q * 3.8 + 0.6, M.steel, name="tank_strap")
        m.box("trim", b, y0 - 0.25, q * 3.8 - 0.6, b + 0.25, y1 + 1.6, q * 3.8 + 0.6, M.steel, name="tank_strap")
    for i in range(3):
        m.box("trim", b, y0 + 0.8, -2.4 + i * 1.8 - 0.3, b + 0.12, y1 - 0.6, -2.4 + i * 1.8 + 0.3, M.flat((66, 72, 80), 0.05), name="tank_rib", share="undertankrib")
    P.tube(m, "trim", (b + 0.0, y1 - 1.0, z - 1.4), (b + 0.7, y1 - 1.0, z - 1.4), 0.9, BLUE, 8, "tank_cap")
    m.rod("trim", (b, y0 + 1.2, z - 1.4), (b + 1.0, y0 + 1.2, z - 1.4), 0.3, BRASS, "tap", square=False)
    m.rod("trim", (b + 1.0, y0 + 1.4, z - 1.4), (b + 1.0, y0 + 0.5, z - 1.4), 0.26, BRASS, "tap", square=False)
    m.box("trim", b + 0.6, y0 + 1.5, z - 1.9, b + 1.4, y0 + 1.75, z - 0.9, RED, name="tap_lever")


# ---------------------------------------------------------------- drawer kitchens: out over the tailgate

class Drawer:
    """Its box, on the floor, and what slides out of the top of that. `z` is how far back something `d` from the drawer's front end is, with it out."""

    def __init__(self, m, h, side, face, top, high=3.4):
        self.m, self.h = m, h
        w, self.w = h.w, h.w - 0.5
        self.y = h.slide
        self.top = h.slide + high
        a, b = h.back - h.deep, h.back
        m.box("trim", -w, h.floor, a, w, h.slide - 0.15, b, side, name="drawer_box", split=15)
        for q in (-1, 1):
            m.box("trim", *sorted((q * w, q * (w - 0.4)))[:1], h.slide - 0.15, a, sorted((q * w, q * (w - 0.4)))[1], h.slide + 0.9, b, M.steel, name="drawer_rail", split=15)
        if h.slide - h.floor > 5:  # (what's in the drawers under it stays there)
            n = 2
            for i in range(n):
                p, q = -w + 0.5 + (2 * w - 1.0) * i / n + 0.15, -w + 0.5 + (2 * w - 1.0) * (i + 1) / n - 0.15
                m.box("trim", p, h.floor + 0.5, b, q, h.slide - 0.6, b + 0.2, face, name="drawer_front", split=15)
        self.a, self.b = a + h.out, b + h.out
        m.box("leaf_trim", -self.w, self.y, self.a, self.w, self.y + 0.5, self.b, M.steel, name="drawer_tray", split=15)
        if top is not None:
            m.box("leaf_trim", -self.w, self.y + 0.5, self.a, self.w, self.top, self.b, {"*": face, "up": top}, name="drawer_top", split=15)

    def handle(self, x=0.0, wide=2.6, y=None):
        y = (self.y + self.top) / 2 if y is None else y
        self.m.box("leaf_trim", x - wide, y - 0.35, self.b, x + wide, y + 0.35, self.b + 0.5, M.black, name="drawer_handle")
        self.m.box("leaf_trim", x - wide + 0.4, y - 0.2, self.b + 0.45, x + wide - 0.4, y + 0.2, self.b + 0.6, M.steel, name="drawer_handle")

    def ring(self, x, z, knob=None):
        m, y = self.m, self.top
        P.tube(m, "leaf_trim", (x, y, z), (x, y + 0.2, z), 0.75, CAST, 8, "gas_ring", "dgasring")
        for q in (-1, 1):
            m.box("leaf_trim", x - 1.6, y + 0.25, z + q * 0.7 - 0.1, x + 1.6, y + 0.5, z + q * 0.7 + 0.1, CAST, name="grate", share="dgrate")
            m.box("leaf_trim", x + q * 1.5 - 0.1, y + 0.05, z - 1.3, x + q * 1.5 + 0.1, y + 0.45, z + 1.3, CAST, name="grate", share="dgrateleg")
        if knob is not None:
            P.tube(m, "leaf_trim", (knob, self.top - 1.0, self.b), (knob, self.top - 1.0, self.b + 0.45), 0.5, M.black, 8, "knob", "dknob")

    def basin(self, x0, x1, z0, z1, tap=M.chrome):
        m, y = self.m, self.top
        m.box("leaf_trim", x0, y, z0, x1, y + 0.15, z1, POLISH, name="sink_rim")
        m.box("leaf_trim", x0 + 0.4, y + 0.1, z0 + 0.4, x1 - 0.4, y + 0.18, z1 - 0.4, M.on(M.flat((108, 112, 118), 0.04), M.dots((40, 42, 46), [(0.5, 0.5)], 0.4)), name="sink")
        x = (x0 + x1) / 2
        m.rod("leaf_trim", (x, y, z0 + 0.1), (x, y + 1.3, z0 + 0.1), 0.2, tap, "tap", square=False)
        m.rod("leaf_trim", (x, y + 1.3, z0 + 0.1), (x, y + 1.2, z0 + 1.7), 0.18, tap, "tap", square=False)

    def lid(self, high, mat, inside, lip=1.7, x0=None, x1=None, bone="tip_trim"):
        """Standing up along its front end, to keep the wind off the flame."""
        m, z, y = self.m, self.a + 0.5, self.top + 0.05
        x0, x1 = -self.w if x0 is None else x0, self.w if x1 is None else x1
        m.box(bone, x0, y, z - 0.4, x1, y + high, z, {"*": mat, "south": inside}, name="drawer_lid", split=15)
        for x in (x0, x1 - 0.3):
            m.box(bone, x, y, z, x + 0.3, y + high, z + lip, mat, name="drawer_lid", split=15)
        m.box(bone, x0, y + high - 0.3, z, x1, y + high, z + lip, mat, name="drawer_lid", split=15)
        return z, y


def panned(m, x, y, z, r, what, way=1):
    P.tube(m, "leaf_trim", (x, y, z), (x, y + 0.25, z), r, CAST, 12, "pan", "dpan%s" % r)
    m.ring("leaf_trim", (x, y + 0.4, z), r * 0.9, r * 1.06, 0.3, 12, CAST, 1, "pan", "dpanrim%s" % r)
    m.rod("leaf_trim", (x, y + 0.6, z + way * r), (x, y + 0.8, z + way * (r + 2.2)), (0.14, 0.24), M.black, "pan_handle")
    P.roundel(m, "leaf_trim", (x, y + 0.36, z), 1, 1, r * 0.86, what, "pan_food")


def stew(F, rgba):
    k = noise(F.P, 0.9, 5)
    rgba[..., :3] = np.array([150, 78, 38]) * (0.85 + 0.3 * k)[..., None]
    rgba[k > 0.72, :3] = (214, 128, 48)
    rgba[(k > 0.36) & (k < 0.42), :3] = (96, 130, 62)


def eggs(F, rgba):
    rgba[..., :3] = (52, 48, 46)
    cx, cz = F.cube.pivot_mid[0], F.cube.pivot_mid[2]
    for dx, dz in ((-0.6, -0.4), (0.6, 0.5)):
        d = np.hypot(F.x - cx - dx, F.z - cz - dz) + 0.18 * (noise(F.P, 0.8, 3) - 0.5)
        rgba[d < 0.9, :3] = (246, 244, 236)
        rgba[d < 0.38, :3] = (246, 178, 40)


def drawers_slide(m, h):
    """Aluminum, with two rings, a board and a sink. Its lid keeps the wind off."""
    alu = M.brushed((188, 191, 198), 0.06)
    d = Drawer(m, h, M.on(M.flat((64, 66, 72), 0.06)), alu, alu)
    w, z = d.w, (d.a + d.b) / 2 + 0.4
    e = min(2.6, (d.b - d.a) / 2 - 2.4)
    m.box("leaf_trim", -w + 0.6, d.top, d.a + 0.9, -w * 0.12, d.top + 0.1, d.b - 0.5, BLACK, name="hob")
    if d.b - d.a > 9.5:
        d.ring(-w * 0.56, z - e - 0.3, -w * 0.72)
        d.ring(-w * 0.56, z + e, -w * 0.42)
        panned(m, -w * 0.56, d.top + 0.5, z - e - 0.3, 1.8, eggs)
    else:
        d.ring(-w * 0.78, z, -w * 0.72)
        d.ring(-w * 0.34, z, -w * 0.42)
        panned(m, -w * 0.78, d.top + 0.5, z, 1.6, eggs)
    d.basin(w * 0.44, w - 0.7, d.a + 1.6, d.b - 0.9)
    m.box("leaf_trim", w * 0.02, d.top, d.a + 1.4, w * 0.38, d.top + 0.45, d.b - 0.8, M.wood((196, 156, 102)), name="board")
    for x, c in ((w * 0.12, (206, 56, 44)), (w * 0.27, (214, 128, 48))):
        P.tube(m, "leaf_trim", (x, d.top + 0.45, z), (x, d.top + 1.25, z), 0.65, M.flat(c, 0.05), 8, "vegetable", "veg%d" % c[1])
    d.handle(w * 0.35)
    d.lid(min(6.4, d.b - d.a - 0.6), alu, BLACK)


def drawers_chuck(m, h):
    """An oak box off the back of a wagon, one ring, a coffee pot, and a front that lets down for a table."""
    d = Drawer(m, h, M.wood((120, 82, 48)), OAK, None)
    w, y0, y1, a = d.w, d.y + 0.5, d.y + 7.6, d.a
    b = d.b
    t = 0.5
    m.box("leaf_trim", -w, y0, a, w, y0 + t, b, WALNUT, name="chuck_floor", split=15)
    m.box("leaf_trim", -w, y1 - t, a, w, y1, b, WALNUT, name="chuck_top", split=15)
    for x in (-w, w - t):
        m.box("leaf_trim", x, y0, a, x + t, y1, b, OAK, name="chuck_side", split=15)
    m.box("leaf_trim", -w, y0, a, w, y1, a + t, OAK, name="chuck_back", split=15)
    mid, shelf = w * 0.2, y0 + 3.6
    m.box("leaf_trim", mid - 0.2, y0, a + 0.5, mid + 0.2, y1 - t, b - 0.4, OAK, name="chuck_shelf")
    m.box("leaf_trim", mid, shelf, a + 0.5, w - t, shelf + 0.35, b - 0.4, OAK, name="chuck_shelf")
    n = 3
    for i in range(n):  # little drawers, and tins over them
        p, q = mid + 0.3 + (w - t - mid - 0.4) * i / n, mid + 0.3 + (w - t - mid - 0.4) * (i + 1) / n
        m.box("leaf_trim", p + 0.1, y0 + 0.6, b - 1.2, q - 0.1, shelf - 0.1, b - 0.5, PINE, name="chuck_drawer")
        m.box("leaf_trim", (p + q) / 2 - 0.25, (y0 + shelf) / 2, b - 0.55, (p + q) / 2 + 0.25, (y0 + shelf) / 2 + 0.5, b - 0.2, BRASS, name="chuck_knob", share="chuckknob")
        c = ((196, 60, 48), (226, 190, 90), (76, 122, 84))[i]
        P.tube(m, "leaf_trim", ((p + q) / 2, shelf + 0.35, b - 1.8), ((p + q) / 2, shelf + 2.3, b - 1.8), min(0.95, (q - p) / 2 - 0.1), M.flat(c, 0.05), 8, "tin", "ctin%d" % i)
    x = (-w + mid) / 2
    m.box("leaf_trim", x - 2.4, y0 + t, b - 6.0, x + 2.4, y0 + t + 1.0, b - 1.0, GREY, name="stove")
    P.tube(m, "leaf_trim", (x, y0 + t + 1.0, b - 3.4), (x, y0 + t + 1.2, b - 3.4), 1.2, CAST, 8, "gas_ring")
    spun(m, "leaf_trim", (x, y0 + t + 1.2, b - 3.4), [(0.0, 1.5), (2.2, 1.1), (2.5, 0.9), (3.0, 0.2)], 10, M.flat((52, 98, 158), 0.05), "coffee_pot")  # blue enamel
    m.rod("leaf_trim", (x + 1.2, y0 + t + 2.0, b - 3.4), (x + 2.2, y0 + t + 3.2, b - 3.4), 0.22, M.flat((52, 98, 158), 0.05), "coffee_spout")
    m.ring("leaf_trim", (x - 1.5, y0 + t + 2.4, b - 3.4), 0.7, 0.95, 0.15, 8, M.flat((52, 98, 158), 0.05), 2, "coffee_handle")
    # the front, let down on two chains
    L = y1 - y0
    m.box("tip_trim", -w, y0 - 0.1, b, w, y0 + 0.4, b + L, M.planks((168, 122, 74), 1.8), name="chuck_table", split=15)
    m.box("tip_trim", w * 0.2, y0 + 0.4, b + 1.4, w * 0.2 + 3.4, y0 + 0.75, b + 4.6, M.wood((196, 156, 102)), name="board")
    P.tube(m, "tip_trim", (w * 0.2 + 1.6, y0 + 0.75, b + 3.0), (w * 0.2 + 1.6, y0 + 1.6, b + 3.0), 0.9, M.flat((214, 170, 96), 0.08), 8, "loaf")
    P.tube(m, "tip_trim", (-w * 0.5, y0 + 0.4, b + 3.6), (-w * 0.5, y0 + 1.6, b + 3.6), 0.65, M.flat((52, 98, 158), 0.05), 8, "mug")
    for q in (-1, 1):
        m.rod("tip_trim", (q * (w - 0.3), y0 + 0.2, b + L - 0.8), (q * (w - 0.3), y1 - 1.6, b), 0.1, M.steel, "chuck_chain")
    d.handle(0.0, 2.0, d.y + 0.2)


def drawers_chef(m, h):
    """Stainless all over: three rings, a sink, and everything on hooks inside the lid."""
    d = Drawer(m, h, STAINLESS, STAINLESS, POLISH, 3.8)
    w, z = d.w, (d.a + d.b) / 2 + 0.4
    m.box("leaf_trim", -w + 0.5, d.top, d.a + 0.9, w * 0.30, d.top + 0.12, d.b - 0.5, BLACK, name="hob", split=15)
    xs = np.linspace(-w * 0.78, w * 0.08, 3)
    for i, x in enumerate(xs):
        d.ring(x, z, x)
    panned(m, xs[0], d.top + 0.5, z, 1.6, stew)
    P.tube(m, "leaf_trim", (xs[2], d.top + 0.5, z), (xs[2], d.top + 1.5, z), 1.5, COPPER, 12, "pot")
    P.roundel(m, "leaf_trim", (xs[2], d.top + 1.52, z), 1, 1, 1.35, stew, "pot_food")
    d.basin(w * 0.44, w - 0.6, d.a + 1.6, d.b - 0.9)
    d.handle(w * 0.55, 1.8)
    n = 7.2 if d.b - d.a > 8 else d.b - d.a - 0.6
    zl, yl = d.lid(min(n, d.b - d.a - 0.6), STAINLESS, M.brushed((170, 173, 180), 0.06))
    high = min(n, d.b - d.a - 0.6)
    m.rod("tip_trim", (-w + 1.0, yl + high - 1.3, zl + 0.5), (w - 1.0, yl + high - 1.3, zl + 0.5), 0.14, M.chrome, "hook_rail")
    for i, x in enumerate(np.linspace(-w + 2.0, w - 2.0, 7)):
        L = (2.6, 3.4, 2.8, 3.6, 2.4, 3.0, 3.2)[i]
        L = min(L, high - 2.0)
        mat = (OAK, M.black, OAK, M.black, RED, OAK, M.black)[i]
        m.box("tip_trim", x - 0.12, yl + high - 1.4 - L, zl + 0.4, x + 0.12, yl + high - 1.4, zl + 0.65, mat, name="utensil")
        m.box("tip_trim", x - 0.5, yl + high - 1.9 - L, zl + 0.35, x + 0.5, yl + high - 1.0 - L, zl + 0.7, M.chrome if i % 2 else OAK, name="utensil")


def drawers_fridge(m, h):
    """Twelve volts, and cold enough for ice cream: a chest that slides out, with its lid at the right height to lean on."""
    d = Drawer(m, h, M.on(M.flat((64, 66, 72), 0.06)), M.on(M.flat((64, 66, 72), 0.06)), None)
    w, y0, y1 = d.w, d.y + 0.5, d.y + 6.8
    grey = M.flat((206, 209, 212), 0.04)
    x1 = w * 0.42
    m.box("leaf_trim", -w + 0.3, y0, d.a + 0.4, x1, y1, d.b - 0.3, {"*": grey, "up": GREY}, name="fridge", split=15)
    cold = M.flat((176, 214, 232), 0.03, edged=False)
    m.box("leaf_lights", -w + 1.1, y1 - 0.1, d.a + 1.2, x1 - 0.8, y1 + 0.06, d.b - 1.1, cold, name="fridge_inside", split=15)
    for i, c in enumerate(((60, 120, 70), (196, 60, 48), (240, 240, 236), (150, 74, 40), (238, 184, 44), (60, 120, 70))):
        x = -w + 2.2 + (x1 + w - 3.4) * (i % 3) / 2
        z = d.a + 2.6 + (d.b - d.a - 5.4) * (i // 3)
        P.tube(m, "leaf_trim", (x, y1, z), (x, y1 + 0.5, z), 0.75, M.flat(c, 0.05), 8, "bottle", "fbottle%d" % (i % 5))
        P.tube(m, "leaf_trim", (x, y1 + 0.5, z), (x, y1 + 0.95, z), 0.35, M.flat(c, 0.05), 6, "bottle", "fneck%d" % (i % 5))
    m.box("leaf_trim", -w + 1.2, y0 + 0.8, d.b - 0.3, x1 - 0.9, y0 + 2.4, d.b, M.slats((90, 93, 100), (20, 20, 22), 0.75, 0.25), name="fridge_vent")

    def shows(F, rgba):
        rgba[..., :3] = (14, 22, 30)
        P_ = M.label("-4", (120, 220, 255), (14, 22, 30))
        return P_(F, rgba)
    m.box("leaf_lights", x1 - 5.0, y1 - 2.0, d.b - 0.3, x1 - 1.4, y1 - 0.5, d.b + 0.05, {"*": M.black, "south": shows}, name="fridge_dial")
    # a cupboard beside it, for what doesn't need to be cold
    m.box("leaf_trim", x1 + 0.4, y0, d.a + 0.4, w - 0.2, y1 - 1.0, d.b - 0.3, M.wood((150, 108, 66)), name="larder", split=15)
    m.box("leaf_trim", x1 + 0.4, y1 - 1.0, d.a + 0.3, w - 0.1, y1 - 0.5, d.b, M.wood((196, 156, 102)), name="larder_top", split=15)
    for i in range(2):
        yy = y0 + 0.4 + i * (y1 - 1.4 - y0) / 2
        m.box("leaf_trim", x1 + 0.8, yy, d.b - 0.3, w - 0.6, yy + (y1 - 1.4 - y0) / 2 - 0.3, d.b, BIRCH, name="larder_drawer")
        m.box("leaf_trim", (x1 + w) / 2 - 0.7, yy + 0.9, d.b, (x1 + w) / 2 + 0.7, yy + 1.3, d.b + 0.4, M.black, name="larder_pull", share="larderpull")
    d.top = y1
    high = min(d.b - d.a - 0.9, 9.0)
    d.lid(d.b - d.a - 0.8, grey, WHITE, 0.7, -w + 0.3, x1)


def drawers_tools(m, h):
    """Steel drawers for the spanners, and a bench on top with a vise on the end of it."""
    red = M.flat((184, 40, 34), 0.05)
    d = Drawer(m, h, M.flat((54, 56, 62), 0.06), red, M.planks((178, 134, 84), 2.2), 3.8)
    w = d.w
    n = 3
    for i in range(n):
        p, q = -w + 0.4 + (2 * w - 0.8) * i / n, -w + 0.4 + (2 * w - 0.8) * (i + 1) / n
        m.box("leaf_trim", p + 0.1, d.y + 0.7, d.b, q - 0.1, d.top - 0.9, d.b + 0.2, red, name="tool_drawer")
        m.box("leaf_trim", p + 0.5, d.top - 1.6, d.b + 0.15, q - 0.5, d.top - 1.2, d.b + 0.5, M.chrome, name="tool_pull", share="toolpull")
    y = d.top
    x, z = w - 3.4, d.b - 2.4
    m.box("leaf_trim", x - 1.3, y, z - 1.4, x + 1.3, y + 0.6, z + 1.4, M.iron, name="vise_base")
    m.box("leaf_trim", x - 1.1, y + 0.6, z - 1.8, x + 1.1, y + 2.3, z - 0.3, BLUE, name="vise")
    m.box("leaf_trim", x - 1.1, y + 0.8, z + 0.5, x + 1.1, y + 2.3, z + 1.5, BLUE, name="vise_jaw")
    m.rod("leaf_trim", (x, y + 1.2, z - 0.3), (x, y + 1.2, z + 2.8), 0.3, M.steel, "vise_screw")
    m.rod("leaf_trim", (x - 1.4, y + 1.2, z + 2.7), (x + 1.4, y + 1.2, z + 2.7), 0.14, M.steel, "vise_bar")
    # a roll of spanners, a hammer, and a socket set
    m.box("leaf_trim", -w + 1.0, y, d.a + 1.6, -w + 7.4, y + 0.2, d.b - 1.4, M.leather((128, 84, 48)), name="tool_roll")
    for i in range(6):
        L = min((d.b - d.a) - 4.2, 5.2) * (0.62 + 0.076 * i)
        xx = -w + 1.7 + i
        m.box("leaf_trim", xx - 0.18, y + 0.2, d.b - 2.0 - L, xx + 0.18, y + 0.42, d.b - 2.0, M.chrome, name="spanner")
        m.box("leaf_trim", xx - 0.42, y + 0.18, d.b - 2.5 - L, xx + 0.42, y + 0.46, d.b - 1.8 - L, M.chrome, name="spanner", share="spannerhead")
    m.rod("leaf_trim", (-w + 8.6, y + 0.35, d.b - 1.4), (-w + 9.4, y + 0.35, d.b - 5.6), 0.22, OAK, "hammer")
    m.box("leaf_trim", -w + 8.4, y + 0.05, d.b - 6.4, -w + 10.4, y + 0.8, d.b - 5.4, M.steel, name="hammer")


# ---------------------------------------------------------------- where they all go

def places(f):
    """For custom_dims.places; a tent's, a drawer's and a tank's depend on what sort of back the car has. Some aren't for parts: how wide a tent's
    floor is, where each can stands, and where a shower comes out."""
    s, c, r = f.size, f.cabin, f.rear
    at = lambda x, y, z, v="", turned=False: (v, round(float(x), 3), round(float(y), 3), round(float(z), 3), False, turned)
    out = {"tent_size": [at(wide(s), 0, 0)]}
    if not f.rear_engine:
        out["snorkel"] = [at(0, 0, f.cowl, c.id)]
    # Where a roof starts, for a tent to: whether it's long enough for one is for com.reiko.cars.expedition.Tents to say.
    out["tent"] = [at(0, s.roof, f.cowl + c.head[0] + (15.0 if c.coach else 1.0), s.id)]  # (a bus has a sign over its windshield)
    if r.id in SQUARE:
        out["tent_posts"] = [at(0, 0, f.bulk, r.id)]
        out["can_rack"] = [at(0, 0, f.bulk, r.id)]
        for id in ("crate", "rear", "spare", "four"):
            out["can_spots_" + id] = [at(x, y, f.bulk + z, turned=t) for x, y, z, t in spots(id, r)]
        out["water_tank_in"], out["water_tank_flat"] = [at(0, 0, f.bulk, r.id)], [at(0, 0, f.bulk, r.id + "f")]
        if r.id in DEEP:
            out["drawers"] = [at(0, 0, f.bulk, r.id)]
            if r.id + "f" in DEEP:
                out["drawers_flat"] = [at(0, 0, f.bulk, r.id + "f")]
    out["water_tank"] = [at(0, 0, f.cowl, c.id)]
    x, y, z = rose(c)
    out["shower"] = [at(x, y, f.cowl + z)]
    if s.id == "l":
        out["water_tank_under"] = [at(0, 0, (f.axles[0] + f.axles[1]) / 2 + 1.0)]
    return out


KINDS = {"roofext": "size", "snorkel": "cabin", "cans": "square", "drawers": "deep"}
PARTS = {k: (KINDS[k.split("_")[0]], v) for k, v in dict(globals()).items() if k.split("_")[0] in KINDS and callable(v)}
PARTS |= {"roofext_posts": ("square", roofext_posts), "water_tank_bladder": ("hold", water_tank_bladder), "water_tank_steel": ("hold", water_tank_steel),
          "water_tank_shower": ("cabin", water_tank_shower), "water_tank_under": ("one", water_tank_under)}
