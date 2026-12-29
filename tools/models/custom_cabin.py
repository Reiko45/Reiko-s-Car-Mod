"""Custom cars' cabins: windshields, doors, roofs, sills and roll cages. Zero is the cowl, on the ground. Doors are built for
the left side; the right one is the same turned over. What's only there under a roof (window frames, their glass) goes in the
up_ bones."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from body import Body, Cabin, clip, inside
from covers import INSERT, MAIN, hide
from custom_front import CARBON, HOLE, SATIN
from kit import noise

LINING = M.flat((112, 112, 114), 0.05, edged=False)
SEAL = M.flat((22, 23, 26), 0.03, edged=False)


def house(m, c):
    s = c.size
    return Cabin(m, (0.2, s.belt), c.head, (c.len, s.eave - 0.1), (c.len, s.belt), s.xb, s.xr, s.belt, s.eave, s.roof)


def pillar(c, y):
    """Where the windshield's pillar is at a height."""
    s = c.size
    return 0.2 + (c.head[0] - 0.2) * (y - s.belt) / (c.head[1] - s.belt)


# ---------------------------------------------------------------- windshields: the glass, its pillars, and the scuttle under it

def scuttle(m, c):
    s = c.size
    b = Body(m, [D.line(s, 0.0), D.line(s, c.door0 - 0.05)], c.arches)
    b.skin(bands=(1, 2, 3))
    e = s.W - (1.0 if s.tall else 1.3)
    m.box("trim", -e, s.belt - 0.6, -0.6, e, s.belt + 0.12, 0.6, {"*": M.black, "up": M.slats((40, 41, 45), (16, 16, 18), 1.0, 0.5, vertical=True)}, name="cowl")
    for q in (-1, 1):
        m.panel("body", [(q * (e + 0.05), s.belt, 0), (q * s.xb * 0.9, s.belt + 0.1, 0), (q * s.xb * 0.9, s.belt + 0.1, c.door0), (q * (e + 0.05), s.belt, c.door0)], M.paint, out=(0, 1, 0), name="cowl_top")
        m.box("trim", q * (s.W - 1.6) - 0.3, s.sill + 1.6, 0.1, q * (s.W - 1.6) + 0.3, s.belt, c.door0 - 0.1, LINING, name="door_post")


def posts(m, c, bone="body", mat=None, w=1.0):
    h = house(m, c)
    a, b = h.cowl, h.head
    for q in (-1, 1):
        wa, wb = h.x(a[1]), h.x(b[1])
        m.panel(bone, [(q * wa, a[1], a[0]), (q * (wa - w), a[1], a[0]), (q * (wb - w), b[1], b[0]), (q * wb, b[1], b[0])], mat or M.paint, out=(0, 1, -1), along=(0, b[1] - a[1], b[0] - a[0]), name="windshield_pillar")
        m.panel(bone, [h.at(a[0], a[1], 0, q), h.at(b[0], b[1], 0, q), h.at(b[0] + 1.0, b[1], 0, q), h.at(a[0] + 1.0, a[1], 0, q)], mat or M.paint, out=(q, 0.2, 0), along=(0, b[1] - a[1], b[0] - a[0]), name="windshield_pillar")
        m.rod(bone, (q * (wa - 0.18), a[1], a[0]), (q * (wb - 0.18), b[1], b[0]), 0.3, mat or M.paint, "windshield_pillar")
        m.rod("trim", (q * (wa - w - 0.2), a[1], a[0]), (q * (wb - w - 0.2), b[1], b[0]), (0.24, 0.5), SEAL, "window_seal")
        m.rod("trim", (q * (wa - 0.7), a[1], a[0] + 0.7), (q * (wb - 0.7), b[1], b[0] + 0.7), (0.4, 0.4), LINING, "pillar_trim")
    m.rod(bone, (-h.x(b[1]) + 0.3, b[1] - 0.15, b[0] + 0.2), (h.x(b[1]) - 0.3, b[1] - 0.15, b[0] + 0.2), (0.34, 0.45), mat or M.paint, "header")
    return h


def wipers(m, h, at=(-0.62, 0.06)):
    a, b = np.array([0, h.cowl[1], h.cowl[0]]), np.array([0, h.head[1], h.head[0]])
    d = (b - a) / np.linalg.norm(b - a)
    n = np.array([0, d[2], -d[1]])
    n = n if n[1] > 0 else -n
    for t in at:
        x = h.xb * t
        p = a + d * 0.5 + n * 0.25 + [x, 0, 0]
        q = a + d * 1.0 + n * 0.25 + [x + h.xb * 0.5, 0, 0]
        m.rod("trim", p, q, 0.14, M.black, "wiper")
        m.box("trim", p[0] - 0.3, p[1] - 0.3, p[2] - 0.3, p[0] + 0.3, p[1] + 0.2, p[2] + 0.3, M.black, name="wiper")


def glazed(tint=None, band=2.0, wipe=True, **k):
    def f(m, c):
        scuttle(m, c)
        h = posts(m, c, **k)
        h.across(h.cowl, h.head, "trim", tint or M.glass(band=band), inset=0.8, out=-0.12, name="windshield")
        if wipe:
            wipers(m, h)
        s = c.size
        m.box("trim", -2.0, c.head[1] - 2.0, c.head[0] + 0.4, 2.0, c.head[1] - 0.7, c.head[0] + 0.8, {"*": M.black, "south": P.looking}, rot=(-8, 0, 0), name="rearview_mirror")
        return h
    return f


windshield_clear = glazed(band=0.0)
windshield_tinted = glazed(M.glass((58, 72, 84), 130, band=3.0))


def windshield_split(m, c):
    """Two flat panes and a chrome bar, with chrome all round."""
    h = glazed(band=0.0)(m, c)
    a, b = h.cowl, h.head
    m.rod("trim", (0, a[1], a[0] - 0.1), (0, b[1], b[0] - 0.1), (0.3, 0.35), M.chrome, "center_bar")
    for q in (-1, 1):
        m.rod("trim", (q * (h.x(a[1]) - 1.1), a[1], a[0] - 0.12), (q * (h.x(b[1]) - 1.1), b[1], b[0] - 0.12), (0.18, 0.25), M.chrome, "windshield_trim")
    m.rod("trim", (-h.x(b[1]) + 1.1, b[1] - 0.6, b[0] - 0.5), (h.x(b[1]) - 1.1, b[1] - 0.6, b[0] - 0.5), 0.18, M.chrome, "windshield_trim")


def windshield_visor(m, c):
    """A painted sun visor out over the glass, on stays."""
    h = glazed(band=0.0)(m, c)
    s = c.size
    y, z, w = c.head[1] + 0.2, c.head[0], h.xr
    m.panel("body", [(-w, y, z + 0.4), (w, y, z + 0.4), (w * 0.94, y - 1.7, z - 4.4), (-w * 0.94, y - 1.7, z - 4.4)], M.paint_edged, out=(0, 1, -0.3), back=M.black, name="visor")
    m.panel("trim", [(-w, y - 0.12, z + 0.4), (w, y - 0.12, z + 0.4), (w * 0.94, y - 1.82, z - 4.4), (-w * 0.94, y - 1.82, z - 4.4)], M.black, out=(0, -1, 0.3), name="visor")
    m.box("trim", -w * 0.94, y - 2.05, z - 4.6, w * 0.94, y - 1.65, z - 4.3, M.chrome, name="visor_edge", split=15)
    m.rod("trim", (0, y - 1.8, z - 4.2), (0, y - 3.6, z - 1.7), 0.14, M.chrome, "visor_stay")


def windshield_race(m, c):
    """Tinted along the top under a painted banner, held in with clips."""
    h = glazed(M.glass((120, 140, 156), 70), 0.0, False)(m, c)
    a, b = h.cowl, h.head
    t = 0.80
    p = (a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t)
    h.across(p, b, "body", M.paint, inset=0.9, out=0.02, name="banner")
    for i in range(4):
        x = h.xb * (-0.6 + 0.4 * i)
        m.box("trim", x - 0.3, a[1] - 0.1, a[0] - 0.4, x + 0.3, a[1] + 0.9, a[0] + 0.3, M.steel, name="windshield_clip", share="clip")
    m.rod("trim", (0, a[1] + 0.2, a[0] - 0.5), (h.xb * 0.35, a[1] + 5.4, a[0] + 2.5), 0.16, M.black, "wiper")


def windshield_low(m, c):
    """No more than a wind deflector: for open cars."""
    scuttle(m, c)
    s = c.size
    w, y0, z0 = s.xb - 0.8, s.belt, 0.2
    y1, z1 = y0 + 4.6, 3.2
    m.panel("trim", [(-w, y0, z0), (w, y0, z0), (w - 1.4, y1, z1), (-w + 1.4, y1, z1)], M.glass((120, 150, 170), 76, seal=0.5), out=(0, 1, -1), name="windshield")
    m.rod("trim", (-w + 1.2, y1, z1), (w - 1.2, y1, z1), 0.28, M.chrome, "windshield_trim", square=False)
    for q in (-1, 1):
        m.rod("trim", (q * w, y0, z0), (q * (w - 1.3), y1, z1), 0.3, M.chrome, "windshield_trim", square=False)
        m.rod("trim", (q * (w - 0.2), y0, z0 + 2.8), (q * (w - 1.0), y0 + 3.0, z0 + 2.0), 0.2, M.chrome, "windshield_stay")


def windshield_aero(m, c):
    """A little curved screen for each seat, as racing roadsters had: for open cars."""
    scuttle(m, c)
    s = c.size
    y0, z0 = s.belt + 0.1, 1.0
    for q in (-1, 1):
        cx, r = q * s.W * 0.46, s.W * 0.33
        n = 5
        at = [(cx + r * math.sin(math.radians(a)), z0 + 2.6 * (1 - math.cos(math.radians(a)))) for a in np.linspace(-78, 78, n + 1)]
        top = [(cx + (x - cx) * 0.80, z + 1.5) for x, z in at]
        h = lambda i: 3.7 - 1.5 * abs(i / n - 0.5) * 2
        for i in range(n):
            a, b, u, v = at[i], at[i + 1], top[i], top[i + 1]
            m.surface("trim", [(a[0], y0, a[1]), (b[0], y0, b[1]), (v[0], y0 + h(i + 1), v[1]), (u[0], y0 + h(i), u[1])], M.glass((150, 176, 190), 74, seal=0.0), out=((a[0] + b[0]) / 2 - cx, 0.5, -2), name="aero_screen")
            m.rod("trim", (u[0], y0 + h(i), u[1]), (v[0], y0 + h(i + 1), v[1]), 0.15, M.chrome, "aero_trim")
            m.rod("trim", (a[0], y0, a[1]), (b[0], y0, b[1]), 0.2, M.chrome, "aero_trim")
        for i in (0, n):
            m.rod("trim", (at[i][0], y0, at[i][1]), (top[i][0], y0 + h(i), top[i][1]), 0.17, M.chrome, "aero_trim")
    m.rod("trim", (0, y0 - 0.2, 1.4), (0, y0 + 1.6, 1.9), 0.2, M.chrome, "mirror_stalk")
    m.box("trim", -1.5, y0 + 1.3, 1.7, 1.5, y0 + 2.4, 2.1, {"*": M.chrome, "south": P.looking}, name="rearview_mirror")


# ---------------------------------------------------------------- doors

class Side(Body):
    """A door's own skin, for laying things over: whatever's laid there stops at a wheel arch, too."""

    def __init__(self, m, d):
        super().__init__(m, [D.line(d.size, d.z0), D.line(d.size, d.z1)], d.arches)

    def patch(self, *a, **k):
        if self.arches:
            k.setdefault("cut", self.cut)
        super().patch(*a, **k)


def poly(c, z0, z1, front, inset=(0.0, 0.0, 0.0, 0.0)):
    """The outline above the belt: (z, y) corners, `inset` from the bottom, the back, the top and the front."""
    s = c.size
    lo, bk, hi, fr = inset
    y0, y1 = s.belt + lo, s.eave - hi
    if front:
        return [(max(pillar(c, y0) + 1.0 + fr, z0 + fr), y0), (pillar(c, y1) + 1.0 + fr, y1), (z1 - bk, y1), (z1 - bk, y0)]
    return [(z0 + fr, y0), (z0 + fr, y1), (z1 - bk, y1), (z1 - bk, y0)]


def upper(m, d, frame=None, frame_bone="up_paint", glass=None, wide=0.8, bars=(), fixed=()):
    """The window: its frame and its glass, on the left. `fixed` are more pillars along a long one."""
    c, s = d.cabin, d.size
    h = house(m, c)
    cuts = [d.z0] + [z for z in fixed] + [d.z1]
    holes = []
    for a, b in zip(cuts, cuts[1:]):
        holes.append(poly(c, a, b, d.front and a == d.z0, (0.9, wide * (1.0 if b == d.z1 else 0.6), wide * 0.9, wide * 0.75)))
    outline = poly(c, d.z0, d.z1, d.front)
    outline = [(outline[0][0], s.belt - 0.9)] + outline + [(outline[3][0], s.belt - 0.9)]

    def cut(F):
        ok = np.ones(F.x.shape, bool)
        for hh in holes:
            ok &= ~inside(hh, F.z, F.y)
        return ok
    n = max(1, math.ceil((d.z1 - d.z0) / 14))
    for i in range(n):
        piece = clip(outline, d.z0 + (d.z1 - d.z0) * i / n, d.z0 + (d.z1 - d.z0) * (i + 1) / n)
        if len(piece) >= 3:
            h.side(piece, frame_bone, frame or M.paint, cut=cut, name="window_frame", sides=(-1,))
            h.side(piece, "up_trim", LINING, out=-0.45, cut=cut, name="window_lining", sides=(-1,), grow=-0.1)
    for hh in holes:
        h.side(hh, "up_trim", glass or M.glass(), out=-0.2, name="window", sides=(-1,))
        if d.front and hh is holes[0]:
            a, b = np.array(hh[0]), np.array(hh[1])
            m.rod("up_trim", h.at(a[0] + 0.3, a[1], -0.22, -1), h.at(b[0] + 0.3, b[1], -0.22, -1), (0.5, 0.36), SEAL, "window_seal")
    for z in bars:
        m.rod("up_trim", h.at(z, s.belt + 0.9, 0.05, -1), h.at(z, s.eave - 0.8, 0.05, -1), (0.2, 0.25), M.black, "window_bar")
    m.rod("trim", h.at(max(d.z0, 1.4), s.belt + 0.55, 0.08, -1), h.at(d.z1, s.belt + 0.55, 0.08, -1), (0.2, 0.25), M.black, "belt_seal")
    return h, holes


def lower(m, d, mat=None, bands=(1, 2, 3), bone="body"):
    """The door's skin below the window, its edges, top and lining; cut away over a wheel that's under it."""
    c, s = d.cabin, d.size
    b = Body(m, [D.line(s, d.z0), D.line(s, d.z1)], d.arches)
    cut = b.cut if d.arches else None
    pts = b.section(d.z0)
    n = max(1, math.ceil((d.z1 - d.z0) / 13))
    for i in range(n):
        za, zb = d.z0 + (d.z1 - d.z0) * i / n, d.z0 + (d.z1 - d.z0) * (i + 1) / n
        for j in bands:
            p, q = pts[j], pts[j + 1]
            m.surface(bone, [(-p[0], p[1], za), (-q[0], q[1], za), (-q[0], q[1], zb), (-p[0], p[1], zb)], mat or M.paint, cut, name="door", out=(-1, 0.2 if j == 3 else 0, 0))
    for y, z, R in d.arches:
        eyebrow(m, s, y, z, R, d.z0, d.z1)
    for z, w in ((d.z0, 1), (d.z1, -1)):
        y0 = max(s.sill + 1.7, over(d, z) + 0.2)
        m.panel("trim", [(-s.W + 0.3, y0, z + 0.05 * w), (-s.W + 0.4, s.belt - 1.0, z + 0.05 * w), (-s.W + 2.2, s.belt - 0.4, z + 0.05 * w), (-s.W + 2.2, y0, z + 0.05 * w)], M.flat((30, 31, 34), 0.05, edged=False), out=(0, 0, -w), name="door_edge")
    m.box("trim", -s.W + 1.0, s.belt - 0.45, d.z0 + 0.1, -s.W + 2.6, s.belt + 0.05, d.z1 - 0.1, M.black, name="door_top", split=15)
    return b


def over(d, z):
    """How high the arch of a wheel under the door comes, z back from the cowl; 0 clear of it."""
    return max([y + math.sqrt(R * R - (z - at) ** 2) for y, at, R in d.arches if abs(z - at) < R] or [0.0])


def eyebrow(m, s, y, z, R, z0, z1):
    """The rolled lip round an arch that's cut in a door or a bus's side, and the wheel's house behind it."""
    n = 14
    at = [math.radians(a) for a in np.linspace(-20, 200, n + 1)]
    pts = [(z + (R + 0.05) * math.cos(a), y + (R + 0.05) * math.sin(a)) for a in at]
    for (za, ya), (zb, yb) in zip(pts, pts[1:]):
        if min(ya, yb) > s.sill - 0.2 and min(za, zb) > z0 - 0.01 and max(za, zb) < z1 + 0.01:
            x = s.W + 0.12 if (ya + yb) / 2 > s.sill + 1.6 else s.W - 0.4
            m.rod("body", (-x, ya, za), (-x, yb, zb), (0.32, 0.32), M.paint_edged, "arch_lip")
            m.panel("trim", [(-x, ya, za), (-x, yb, zb), (-x + 5.4, yb, zb), (-x + 5.4, ya, za)], M.dark, out=(0, y - (ya + yb) / 2, z - (za + zb) / 2), name="wheel_house")


def edges(m, d, extra=()):
    """The gaps round it, and creases."""
    s = d.size
    sh = M.Shade("zy", -70, 0, 70, 60, facing=0.45)
    if not (d.fixed and d.cabin.coupe):  # (that's all one piece with what's behind it)
        sh.seam([(d.z0 + 0.1, s.belt), (d.z0 + 0.1, s.sill + 1.8), (d.z1 - 0.1, s.sill + 1.8), (d.z1 - 0.1, s.belt)])
    for pts in extra:
        sh.line([(a, b + 0.5) for a, b in pts], (141, 141, 141), 0.5)
        sh.line(pts, (108, 108, 108), 0.5)
    m.decor.append(sh)


def card(m, d, mat=None, arm=None):
    s = d.size
    if d.cabin.coach and not d.front and arm is None:  # (a bus's long walls have no armrest to put a cover on, so they're all cover)
        mat = None
    x, y0, y1 = -s.W + 2.6, max(s.floor + 0.6, max([y + R + 0.5 for y, _, R in d.arches] or [0])), s.belt - 0.1
    z0, z1 = d.z0 + 0.5, min(d.z1 - 0.5, d.z0 + 14)
    m.box("trim", x - 0.5, y0, d.z0 + 0.5, x, y1, d.z1 - 0.5, {"*": M.soft, "east": mat or hide(MAIN)}, name="door_card", split=13)
    zc = (z0 + z1) / 2
    if d.cabin.coach and not d.front:  # there's a wall there, not a door: a heater runs along the bottom of it
        m.box("trim", x, s.floor + 0.2, d.z0 + 0.6, x + 1.0, s.floor + 2.0, d.z1 - 0.6, M.on(M.steel, M.slats((150, 153, 160), (60, 62, 68), 0.75, 0.3)), name="heater", split=13)
        return
    if d.fixed:  # a coupe's: an armrest let into the side for whoever's in the back, and an ashtray in it
        if mat is None:
            m.box("trim", x, y0 + 5.2, d.z0 + 1.0, x + 0.18, y1 - 0.5, d.z1 - 1.0, {"*": hide(MAIN, tone=0.8), "east": hide(INSERT, puff=0.08)}, name="door_insert", split=13)
        m.box("trim", x, y0, d.z0 + 1.4, x + 1.5, y0 + 4.6, d.z1 - 0.6, arm or hide(MAIN), name="armrest", split=13)
        m.box("trim", x + 0.4, y0 + 4.6, zc - 1.0, x + 1.2, y0 + 4.85, zc + 0.8, M.chrome, name="ashtray")
        return
    if mat is None:  # upholstered: with a panel let into it, over the armrest
        m.box("trim", x, y0 + 3.5, d.z0 + 1.6, x + 0.18, y1 - 0.7, d.z1 - 1.6, {"*": hide(MAIN, tone=0.8), "east": hide(INSERT, puff=0.08)}, name="door_insert", split=13)
    m.box("trim", x, y0 + 4.2, zc - 3.4, x + 1.1, y0 + 5.0, zc + 2.8, arm or hide(MAIN), name="armrest")
    m.box("trim", x - 0.1, y0 + 6.0, zc - 3.2, x + 0.4, y0 + 6.5, zc - 1.6, M.chrome, name="inner_handle")
    m.box("trim", x - 0.1, y0 + 0.6, z0 + 0.8, x + 0.2, y0 + 3.0, z0 + 3.2, M.mesh((22, 22, 24), (62, 63, 68)), name="speaker")


def handle(m, d, mat=None, y=None, L=2.6, front=False):
    if d.fixed:
        return
    s = d.size
    y = s.belt - 2.4 if y is None else y
    z = d.z1 - 2.6 if not front else d.z0 + 2.8
    P.handle(m, s.W - 0.15, y, z, L, mat, "body" if mat is None else "trim", side=-1)


def limo(d):
    """The windows' extra pillars, in a long car."""
    if d.cabin.coach and not d.front:
        n = max(1, round((d.z1 - d.z0) / 11.2))
        return tuple(round(d.z0 + (d.z1 - d.z0) * i / n, 2) for i in range(1, n))
    return (d.z0 + 9.0, d.z0 + 18.4, d.z1 - 9.0) if d.z1 - d.z0 > 24 else ()


def full(m, d, seat=None, arm=None, **k):
    upper(m, d, fixed=limo(d), **k)
    card(m, d, seat, arm)


def molding(m, d, y0, y1, mat, bone="trim", out=0.14, z0=None, z1=None):
    b = Side(m, d)
    b.patch(bone, d.z0 + 0.4 if z0 is None else z0, d.z1 - 0.4 if z1 is None else z1, y0, y1, mat, out, sides=(-1,), name="molding", step=13)


def door_plain(m, d):
    s = d.size
    lower(m, d)
    edges(m, d, [[(d.z0, s.mid + 1.6), (d.z1, s.mid + 1.6)]])
    full(m, d)
    molding(m, d, s.mid - 1.6, s.mid - 1.0, M.chrome)
    handle(m, d, M.chrome)


def door_sculpted(m, d):
    """Creased, with a scallop along the bottom and a flush handle."""
    s = d.size
    lower(m, d)
    k = (d.z1 - d.z0) * 0.12
    edges(m, d, [[(d.z0, s.mid - 0.6), (d.z1, s.mid + 1.0)], [(d.z0 + k, s.sill + 3.0), (d.z1 - k, s.sill + 3.6)]])
    full(m, d, frame=SATIN, frame_bone="up_trim", glass=M.glass((64, 78, 90), 130))
    b = Side(m, d)
    b.patch("body", d.z0 + 0.3, d.z1 - 0.3, s.mid + 0.1, s.mid + 0.7, M.paint_edged, 0.3, sides=(-1,), y0b=s.mid + 1.2, y1b=s.mid + 1.9, name="blade", step=13)
    m.box("trim", -s.W + 0.05, s.belt - 2.5, d.z1 - 3.8, -s.W + 0.35, s.belt - 2.0, d.z1 - 1.4, M.brushed((196, 199, 206)), name="handle")


def door_wood(m, d):
    """Timber panels in a lighter frame, as on old estates."""
    s = d.size
    lower(m, d)
    edges(m, d)
    full(m, d, M.leather((118, 82, 50)))
    b = Side(m, d)
    y0, y1 = s.sill + 2.6, s.belt - 1.4
    b.patch("trim", d.z0 + 0.5, d.z1 - 0.5, y0, y1, M.wood((112, 66, 36)), 0.14, sides=(-1,), name="wood_panel", step=13)
    light = M.wood((190, 146, 90))
    for y in (y0, y1 - 0.6, (y0 + y1) / 2 - 0.3):
        b.patch("trim", d.z0 + 0.5, d.z1 - 0.5, y, y + 0.7, light, 0.3, sides=(-1,), name="wood_frame", step=13)
    n = max(2, round((d.z1 - d.z0) / 6))
    for i in range(n + 1):
        z = d.z0 + 0.5 + (d.z1 - d.z0 - 1.7) * i / n
        b.patch("trim", z, z + 0.7, y0, y1, light, 0.34, sides=(-1,), name="wood_frame")
    handle(m, d, M.chrome, s.belt - 1.0)


def door_two_tone(m, d):
    """A contrasting cove between two chrome strips."""
    s = d.size
    lower(m, d)
    edges(m, d)
    full(m, d, M.leather((196, 188, 170), seam=1.5))
    y0, y1 = s.mid - 1.8, s.mid + 1.6
    molding(m, d, y0, y1, M.coat((236, 232, 220)), out=0.1)
    for y in (y0 - 0.25, y1 - 0.15):
        molding(m, d, y, y + 0.45, M.chrome, out=0.24)
    handle(m, d, M.chrome)


def door_tube(m, d):
    """Bent tube and a canvas panel. No glass, no pretences."""
    s = d.size
    y0, y1, x = s.sill + 2.0, s.belt - 0.8, -s.W + 0.6
    z0, z1 = d.z0 + 0.4, d.z1 - 0.4
    zs = [z0 + (z1 - z0) * i / max(1, round((z1 - z0) / 12)) for i in range(max(1, round((z1 - z0) / 12)) + 1)]
    for a, b in ((y0, y0), (y1 - 1.6, y1)):
        m.rod("body", (x, a, z0), (x, b, z1), 0.42, M.paint, "tube_door", square=False)
    for z in zs:
        m.rod("body", (x, y0, z), (x, y1 - 1.6 + 1.6 * (z - z0) / (z1 - z0), z), 0.42, M.paint, "tube_door", square=False)
    for a, b in zip(zs, zs[1:]):
        m.rod("body", (x, y0, a), (x, y1 - 0.8, b), 0.32, M.paint, "tube_door", square=False)
        m.panel("trim", [(x + 0.4, y0, a), (x + 0.4, y0, b), (x + 0.4, y0 + (y1 - y0) * 0.55, b), (x + 0.4, y0 + (y1 - y0) * 0.55, a)], M.cloth((52, 54, 58), (44, 46, 50), 0.5), out=(-1, 0, 0), name="canvas")
    m.box("trim", x - 0.5, y1 - 2.2, z1 - 1.6, x + 0.1, y1 - 1.4, z1 - 0.2, M.steel, name="latch")


def door_armored(m, d):
    """Riveted plate, and a slit to see through."""
    s = d.size
    plate = lambda F, c: dents(F, c)
    lower(m, d, M.on(M.paint, plate))
    edges(m, d)
    c = d.cabin
    lo = (s.eave - s.belt) * 0.42
    h = house(m, c)
    outline = poly(c, d.z0, d.z1, d.front)
    slit = poly(c, d.z0, d.z1, d.front, (lo, 2.0, 2.2, 1.6))
    hole = lambda F: ~inside(slit, F.z, F.y)
    n = max(1, math.ceil((d.z1 - d.z0) / 14))
    for i in range(n):
        piece = clip([(outline[0][0], s.belt - 0.9)] + outline + [(outline[3][0], s.belt - 0.9)], d.z0 + (d.z1 - d.z0) * i / n, d.z0 + (d.z1 - d.z0) * (i + 1) / n)
        if len(piece) >= 3:
            h.side(piece, "up_paint", M.on(M.paint, plate), cut=hole, name="armor", sides=(-1,), out=0.25)
            h.side(piece, "up_trim", M.iron, cut=hole, name="armor", sides=(-1,), out=-0.4, grow=-0.1)
    h.side(slit, "up_trim", M.glass((70, 92, 84), 150), out=-0.2, name="window", sides=(-1,))
    for a, b in zip(slit, slit[1:] + slit[:1]):
        m.rod("up_trim", h.at(*a, 0.3, -1), h.at(*b, 0.3, -1), (0.35, 0.3), M.iron, "slit_frame")
    y0, y1 = s.sill + 2.4, s.belt - 1.4
    b = Side(m, d)
    k = max(2, round((d.z1 - d.z0) / 3.2))
    for i in range(k + 1):
        z = d.z0 + 0.7 + (d.z1 - d.z0 - 1.4) * i / k
        for y in (y0, y1):
            m.box("trim", -b.x(z, y) - 0.2, y - 0.22, z - 0.22, -b.x(z, y) + 0.1, y + 0.22, z + 0.22, M.steel, name="rivet", share="rivet")
    card(m, d, M.flat((74, 78, 72), 0.08))
    m.box("trim", -s.W - 0.35, s.mid + 1.2, d.z1 - 3.4, -s.W + 0.3, s.mid + 2.0, d.z1 - 1.0, M.iron, name="handle")


def dents(F, rgba):
    rgba[..., :3] *= (0.90 + 0.14 * noise(F.P, 2.6, 41))[..., None]
    rgba[noise(F.P, 1.3, 42) > 0.80, :3] *= 0.84


def door_retro(m, d):
    """Rounded over, hinged on the outside, with a body line that sweeps down."""
    s = d.size
    lower(m, d)
    a, b = s.belt - 1.8, s.mid - 0.6
    pts = [(d.z0 + (d.z1 - d.z0) * t, a + (b - a) * t * t) for t in np.linspace(0, 1, 7)]
    edges(m, d, [pts])
    full(m, d, M.leather((150, 116, 78), seam=1.5))
    y = [p[1] for p in pts]
    bd = Side(m, d)
    for (z0, q0), (z1, q1) in zip(pts, pts[1:]):
        bd.patch("trim", z0 + (0.4 if z0 == d.z0 else 0), z1 - (0.4 if z1 == d.z1 else 0), q0 - 0.2, q0 + 0.25, M.chrome, 0.22, sides=(-1,), y0b=q1 - 0.2, y1b=q1 + 0.25, name="sweep")
    for yy in (s.sill + 3.0, s.belt - 1.6):
        m.box("trim", -s.W - 0.3, yy - 0.5, d.z1 - 0.9 if d.front else d.z0 - 0.2, -s.W + 0.4, yy + 0.5, d.z1 + 0.2 if d.front else d.z0 + 0.9, M.chrome, name="hinge")
    handle(m, d, M.chrome, front=d.front)


# ---------------------------------------------------------------- roofs: from the windshield's top to the bulkhead

def roof_skin(m, c, mat=None, bone="body", cut=None, liner=None, lift=0.0, edge=1.4, name="roof", end=None):
    s = c.size
    z0, z1 = c.head[0], c.len if end is None else end
    ze = z0 + 2.2
    n = max(1, math.ceil((z1 - ze) / 12))
    zs = [ze + (z1 - ze) * i / n for i in range(n + 1)]
    mat = mat or M.paint
    pts = [(s.xr, s.eave), (s.xr - edge, s.eave + (s.roof - s.eave) * 0.75 + lift), (s.xr - edge - 3, s.roof + lift), (0, s.roof + lift)]
    m.loft(bone, [(z, pts) for z in zs], mat, cut, name=name, tol=0.45, out=(0, 1, 0))
    x, y, q, b = s.xr, c.head[1], pts[1][1], pts[2][0]
    m.panel(bone, [(-x, y, z0), (x, y, z0), (b, s.roof + lift, ze), (-b, s.roof + lift, ze)], mat, out=(0, 1, -0.2), name=name, grow=0.25)
    for k in (-1, 1):
        m.panel(bone, [(k * x, y, z0), (k * x, s.eave, ze), (k * (x - edge), q, ze)], mat, out=(0, 1, 0), name=name, grow=0.25)
        m.panel(bone, [(k * x, y, z0), (k * (x - edge), q, ze), (k * b, s.roof + lift, ze)], mat, out=(0, 1, 0), name=name, grow=0.25)
    if liner is not False:
        y = s.eave - 0.35
        m.panel("trim", [(-s.xr + 0.5, y, z0 + 0.7), (s.xr - 0.5, y, z0 + 0.7), (s.xr - 0.5, y, z1), (-s.xr + 0.5, y, z1)], liner or hide(INSERT), out=(0, -1, 0), cut=cut, name="headliner")
        m.pair("trim", 2.6, y - 0.4, z0 + 0.6, s.xr - 1.6, y - 0.05, z0 + 2.8, M.flat((140, 139, 136), 0.04), rot=(8, 0, 0), name="sun_visor")
    return pts


def drip(m, c, mat=None):
    s = c.size
    for q in (-1, 1):
        m.rod("trim", (q * (s.xr + 0.05), s.eave - 0.1, c.head[0] + 0.6), (q * (s.xr + 0.05), s.eave - 0.1, c.len), 0.18, mat or M.black, "drip_rail")


def roof_hard(m, c):
    roof_skin(m, c)
    drip(m, c)


def roof_carbon(m, c):
    """Bare carbon, with a stub aerial."""
    roof_skin(m, c, CARBON, "trim")
    drip(m, c)
    m.box("trim", -0.4, c.size.roof - 0.1, c.len - 2.6, 0.4, c.size.roof + 1.2, c.len - 1.4, M.black, rot=(-24, 0, 0), name="aerial")


def roof_ribbed(m, c):
    """Pressed ribs from end to end, with chrome gutters."""
    roof_skin(m, c)
    s = c.size
    drip(m, c, M.chrome)
    for x in (0.2, 0.52):
        for q in (-1, 1):
            m.box("body", q * s.xr * x - 0.5, s.roof - 0.1, c.head[0] + 3.0, q * s.xr * x + 0.5, s.roof + 0.4, c.len - 0.8, M.paint_edged, name="roof_rib", split=14)


def pane(m, c, x0, x1, z0, z1, mat, name="roof_glass", bone="trim"):
    s = c.size
    m.panel(bone, [(x0, s.roof - 0.12, z0), (x1, s.roof - 0.12, z0), (x1, s.roof - 0.12, z1), (x0, s.roof - 0.12, z1)], mat, out=(0, 1, 0), name=name)


def roof_sunroof(m, c):
    """(The pane slides: it's on a leaf bone, which Leaves.java moves.)"""
    s = c.size
    w, z0, z1 = s.xr - 4.6, c.head[0] + 3.4, min(c.head[0] + 9.4, c.len - 1.4)
    roof_skin(m, c, cut=lambda F: (np.abs(F.x) > w) | (F.z < z0) | (F.z > z1))
    pane(m, c, -w, w, z0, z1, M.glass((38, 46, 56), 130, seal=0.5), "sunroof", "leaf_trim")
    m.box("trim", -w - 0.2, s.roof - 0.05, z0 - 0.4, w + 0.2, s.roof + 0.55, z0 + 0.1, M.glass((30, 34, 40), 200, seal=0), rot=(-12, 0, 0), name="wind_deflector")
    drip(m, c)


def roof_glass(m, c):
    """Glass from one end to the other."""
    s = c.size
    w, z0, z1 = s.xr - 2.6, c.head[0] + 2.6, c.len - 0.6
    roof_skin(m, c, cut=lambda F: (np.abs(F.x) > w) | (F.z < z0) | (F.z > z1), liner=False)
    pane(m, c, -w, w, z0, z1, M.glass((36, 46, 58), 120, seal=0.5))
    n = max(1, round((z1 - z0) / 12))
    for i in range(1, n):
        z = z0 + (z1 - z0) * i / n
        m.box("trim", -w, s.roof - 0.4, z - 0.4, w, s.roof + 0.02, z + 0.4, M.black, name="roof_bar", split=15)
    drip(m, c)


def roof_t_top(m, c):
    """Two glass panels either side of a spine."""
    s = c.size
    x0, x1, z0, z1 = 1.6, s.xr - 1.8, c.head[0] + 2.4, min(c.head[0] + 11.0, c.len - 1.6)
    hole = lambda F: ~((np.abs(F.x) > x0) & (np.abs(F.x) < x1) & (F.z > z0) & (F.z < z1))
    roof_skin(m, c, cut=hole)
    for q in (-1, 1):
        a, b = sorted((q * x0, q * x1))
        pane(m, c, a, b, z0, z1, M.glass((52, 60, 66), 150, seal=0.5), "t_top")
        m.box("trim", (a + b) / 2 - 0.8, s.roof - 0.1, z1 - 1.4, (a + b) / 2 + 0.8, s.roof + 0.25, z1 - 0.9, M.chrome, name="t_top_latch")
    drip(m, c, M.chrome)


def vinyl(F, rgba):
    M.leather((206, 206, 208))(F, rgba)
    rgba[..., :3] *= (0.93 + 0.14 * noise(F.P, 0.6, 51))[..., None]


vinyl.decorated = False


def roof_vinyl(m, c):
    """Padded vinyl, seamed, with chrome round its edge."""
    s = c.size
    roof_skin(m, c, vinyl, lift=0.25)
    for q in (-1, 1):
        m.box("body", q * s.xr * 0.42 - 0.14, s.roof + 0.1, c.head[0] + 2.4, q * s.xr * 0.42 + 0.14, s.roof + 0.42, c.len, vinyl, name="vinyl_seam", split=14)
    drip(m, c, M.chrome)


def canvas(F, rgba):
    M.cloth((214, 214, 216), (196, 196, 199), 0.5)(F, rgba)


def roof_soft(m, c):
    """Canvas over bows."""
    s = c.size
    roof_skin(m, c, canvas, lift=0.15, liner=M.cloth((74, 74, 78), (66, 66, 70), 0.5))
    n = max(2, round((c.len - c.head[0]) / 5.5))
    for i in range(1, n + 1):
        z = c.head[0] + 2.2 + (c.len - c.head[0] - 2.8) * i / n
        m.box("body", -s.xr + 3.6, s.roof, z - 0.35, s.xr - 3.6, s.roof + 0.45, z + 0.35, canvas, name="roof_bow", split=15)
        m.rod("trim", (-s.xr + 0.8, s.eave - 0.6, z), (s.xr - 0.8, s.eave - 0.6, z), 0.22, M.steel, "roof_bow")
    m.box("trim", -s.xr + 1.0, s.eave - 0.3, c.head[0] + 0.3, s.xr - 1.0, s.eave + 0.25, c.head[0] + 1.0, M.chrome, name="header_latch", split=15)


def roof_open(m, c):
    """No roof: the top folded down behind the seats."""
    s = c.size
    for i, (dy, dz, w) in enumerate(((0.0, 0.0, 0.0), (0.9, 0.35, 0.4), (1.7, 0.8, 0.9))):
        m.box("body", -s.xb + 0.8 + w, s.belt + dy, c.len - 1.9 + dz, s.xb - 0.8 - w, s.belt + dy + 0.95, c.len + 1.2 - dz * 0.4, canvas, rot=(-4, 0, 0), name="folded_top", split=15)
    for q in (-1, 1):
        m.rod("trim", (q * (s.xb - 0.9), s.belt + 0.2, c.len - 2.6), (q * (s.xb - 1.4), s.belt + 1.9, c.len + 0.6), 0.25, M.steel, "roof_bow")
        m.box("trim", q * s.xb * 0.5 - 0.5, s.belt + 0.1, c.len - 2.1, q * s.xb * 0.5 + 0.5, s.belt + 2.9, c.len - 1.7, M.leather((92, 60, 38)), name="strap")


def roof_targa(m, c):
    """Open, but for a hoop behind the front seats."""
    s = c.size
    z = c.rows[0] + 4.4 if len(c.rows) > 1 else c.len - 1.8
    h = house(m, c)
    x0, x1, y = h.x(s.belt), h.x(s.eave - 1.4), s.eave - 1.2
    for q in (-1, 1):
        m.rod("body", (q * (x0 - 0.7), s.belt - 0.6, z), (q * (x1 - 0.8), y - 1.2, z), (1.5, 0.75), M.paint, "targa_hoop")
        m.rod("body", (q * (x1 - 0.8), y - 1.5, z), (q * (x1 - 3.2), y + 0.2, z), (0.75, 1.5), M.paint, "targa_hoop")
    m.box("body", -x1 + 2.8, y - 0.5, z - 1.5, x1 - 2.8, y + 0.8, z + 1.5, M.paint_edged, name="targa_hoop", split=15)
    m.box("trim", -x1 + 2.0, y - 0.9, z - 1.2, x1 - 2.0, y - 0.45, z + 1.2, M.soft, name="hoop_pad", split=15)
    m.panel("trim", [(-x0 + 1.6, s.belt, z + 1.3), (x0 - 1.6, s.belt, z + 1.3), (x1 - 2.6, y - 0.6, z + 1.0), (-x1 + 2.6, y - 0.6, z + 1.0)], M.glass((90, 110, 124), 80, seal=0.4), out=(0, 0, 1), name="wind_deflector")


def roof_high(m, c):
    """Raised, with a window in its brow: room to stand up, nearly."""
    s = c.size
    H, z0, z1 = 5.6, c.head[0], c.len
    roof = lambda y: s.xr - 0.5 - (y - s.eave) * 0.12
    a = [(z0, s.eave - 0.1), (z0 + 3.4, s.eave + H), (z1, s.eave + H + 0.4), (z1, s.eave - 0.1)]
    yb, yt = s.eave - 0.1, s.eave + H
    for q in (-1, 1):
        pts = [(q * s.xr, y, z) if y < s.eave + 1 else (q * roof(y), y, z) for z, y in a]
        m.panel("body", pts, M.paint, out=(q, 0.1, 0), name="high_roof")
        m.panel("trim", [(q * (roof(yt - 1.4) + 0.22), yt - 1.4, z0 + 4.4), (q * (roof(yt - 1.4) + 0.22), yt - 1.4, z1 - 1.2), (q * (roof(yb + 1.8) + 0.24), yb + 1.8, z1 - 1.2), (q * (roof(yb + 1.8) + 0.24), yb + 1.8, z0 + 3.4)], M.glass((44, 54, 64), 190), out=(q, 0.1, 0), name="high_window")
    x = roof(yt)
    m.panel("body", [(-s.xr, yb, z0), (s.xr, yb, z0), (x, yt, z0 + 3.4), (-x, yt, z0 + 3.4)], M.paint, out=(0, 0.5, -1), name="high_roof")
    m.panel("trim", [(-s.xr + 2.4, yb + 1.5, z0 + 0.72), (s.xr - 2.4, yb + 1.5, z0 + 0.72), (x - 2.0, yt - 1.3, z0 + 2.45), (-x + 2.0, yt - 1.3, z0 + 2.45)], M.glass((44, 54, 64), 190), out=(0, 0.5, -1), name="high_window")
    m.panel("body", [(-x, yt, z0 + 3.4), (x, yt, z0 + 3.4), (x, yt + 0.4, z1), (-x, yt + 0.4, z1)], M.paint, out=(0, 1, 0), name="high_roof")
    m.panel("body", [(-s.xr, yb, z1), (s.xr, yb, z1), (x, yt + 0.4, z1), (-x, yt + 0.4, z1)], M.paint, out=(0, 0, 1), name="high_roof")
    m.panel("trim", [(-x + 0.4, yt - 0.3, z0 + 3.6), (x - 0.4, yt - 0.3, z0 + 3.6), (x - 0.4, yt - 0.3, z1 - 0.2), (-x + 0.4, yt - 0.3, z1 - 0.2)], hide(INSERT), out=(0, -1, 0), name="headliner")
    drip(m, c)


def roof_scoop(m, c):
    """A rally car's: a snorkel up top, and vents along the back."""
    s = c.size
    roof_skin(m, c)
    drip(m, c)
    z = c.head[0] + 3.0
    L = min(5.6, c.len - z - 1.0)
    m.panel("body", [(-2.4, s.roof + 1.9, z), (2.4, s.roof + 1.9, z), (2.8, s.roof, z + L), (-2.8, s.roof, z + L)], M.paint, out=(0, 1, 0), name="roof_scoop")
    for q in (-1, 1):
        m.panel("body", [(q * 2.4, s.roof + 1.9, z), (q * 2.8, s.roof - 0.1, z), (q * 2.8, s.roof - 0.1, z + L)], M.paint, out=(q, 0, 0), name="roof_scoop")
    m.panel("trim", [(-2.8, s.roof - 0.1, z + 0.1), (2.8, s.roof - 0.1, z + 0.1), (2.4, s.roof + 1.85, z + 0.1), (-2.4, s.roof + 1.85, z + 0.1)], HOLE, out=(0, 0, -1), name="scoop_mouth")
    m.box("trim", -2.6, s.roof + 1.8, z - 0.2, 2.6, s.roof + 2.1, z + 0.4, CARBON, name="scoop_lip")
    for q in (-1, 1):
        m.rod("trim", (q * s.xr * 0.7, s.roof - 0.2, c.len - 2.0), (q * s.xr * 0.7, s.roof + 3.2, c.len - 1.2), 0.1, M.black, "aerial")


# ---------------------------------------------------------------- sills

def skirt(m, c, y0, y1, x0, x1, mat, bone="trim", name="skirt", inset=0.0):
    m.pair(bone, x0, y0, inset, x1, y1, c.len - inset, mat, name=name, split=14)


def rocker(m, c):
    s = c.size
    b = Body(m, [D.line(s, 0.0), D.line(s, c.len)], c.arches)
    b.skin(bands=(0,))


def skirts_plain(m, c):
    rocker(m, c)
    s = c.size
    skirt(m, c, s.sill + 1.1, s.sill + 1.5, s.W - 0.2, s.W + 0.12, M.chrome)


def skirts_sport(m, c):
    """Low blades with a winglet at the back."""
    rocker(m, c)
    s = c.size
    skirt(m, c, s.sill - 0.9, s.sill + 0.9, s.W - 0.9, s.W + 0.35, M.paint_edged, "body")
    skirt(m, c, s.sill - 1.15, s.sill - 0.8, s.W - 0.9, s.W + 1.1, CARBON)
    m.pair("trim", s.W + 0.7, s.sill - 0.9, c.len - 4.0, s.W + 1.0, s.sill + 1.5, c.len - 0.6, CARBON, name="skirt_fin")


def skirts_steps(m, c):
    """Round side steps, for climbing up."""
    rocker(m, c)
    s = c.size
    for q in (-1, 1):
        m.rod("trim", (q * (s.W + 1.0), s.sill - 0.6, 1.0), (q * (s.W + 1.0), s.sill - 0.6, c.len - 1.0), 0.62, M.chrome, "side_step", square=False)
        for z in np.linspace(2.0, c.len - 2.0, max(2, round(c.len / 12))):
            m.rod("trim", (q * (s.W - 1.4), s.sill + 0.6, z), (q * (s.W + 1.0), s.sill - 0.6, z), 0.35, M.black, "step_bracket")
            m.box("trim", q * (s.W + 1.0) - 0.7, s.sill - 0.1, z - 1.8, q * (s.W + 1.0) + 0.7, s.sill + 0.12, z + 1.8, M.on(M.rubber, M.slats((60, 60, 64), (28, 28, 30), 0.75, 0.25, vertical=True)), name="step_pad")


def skirts_boards(m, c):
    """Full running boards, ribbed in rubber and edged in chrome."""
    rocker(m, c)
    s = c.size
    skirt(m, c, s.sill - 0.2, s.sill + 0.5, s.W - 1.0, s.W + 2.6, {"*": M.paint_edged}, "body")
    skirt(m, c, s.sill + 0.48, s.sill + 0.68, s.W - 0.4, s.W + 2.3, {"*": M.rubber, "up": M.slats((58, 58, 62), (24, 24, 26), 0.75, 0.4, vertical=True)})
    skirt(m, c, s.sill - 0.1, s.sill + 0.6, s.W + 2.55, s.W + 2.8, M.chrome)


def skirts_rock(m, c):
    """Rock sliders: square tube, welded on."""
    s = c.size
    rocker(m, c)
    steel = M.flat((52, 54, 58), 0.10)
    skirt(m, c, s.sill - 1.2, s.sill + 0.2, s.W - 0.6, s.W + 0.6, steel, inset=0.6)
    for q in (-1, 1):
        m.rod("trim", (q * (s.W + 1.6), s.sill - 0.4, 2.4), (q * (s.W + 1.6), s.sill - 0.4, c.len - 2.4), 0.45, steel, "rock_slider", square=False)
        for a, b in ((0.8, 2.4), (c.len - 0.8, c.len - 2.4)):
            m.rod("trim", (q * (s.W + 0.3), s.sill - 0.4, a), (q * (s.W + 1.6), s.sill - 0.4, b), 0.45, steel, "rock_slider", square=False)


# ---------------------------------------------------------------- cages

def cage(m, c, r, mat, kind, pads=None, bone="body"):
    """`kind`: "bar" (a hoop behind the seats), "half" (that, crossed, and a rail along each door), "full" (round the whole cabin) or
    "rally" (with crossed bars in the doors, and gussets in the corners)."""
    s = c.size
    h = house(m, c)
    lo, hi, fl = s.belt, s.eave - 1.0, s.floor
    xb, xt = s.xb - 2.0, h.x(hi) - 1.4
    zb = c.rows[-1] + 4.6 if len(c.rows) < 3 else c.rows[1] + 4.0
    zb = min(zb, c.len - 1.2)
    zf = c.head[0] + 1.4
    full = kind in ("full", "rally")

    def t(a, b, rr=r, pad=None):
        m.rod(bone, a, b, rr, mat, "roll_cage", square=False)
        if pads is not None and pad:
            a, b = np.array(a, float), np.array(b, float)
            u, v = a + (b - a) * pad[0], a + (b - a) * pad[1]
            m.rod("trim", tuple(u), tuple(v), rr + 0.42, pads, "cage_pad", square=False)

    for q in (-1, 1):
        t((q * xb, fl, zb), (q * xb, lo, zb))
        t((q * xb, lo, zb), (q * xt, hi, zb), pad=(0.25, 0.9))
        if kind in ("bar",):
            t((q * xt, hi, zb), (q * xt, hi - 0.4, zf))
        if full:
            t((q * xt, hi, zb), (q * xt, hi - 0.4, zf), pad=(0.12, 0.88))
            t((q * xt, hi - 0.4, zf), (q * xb, lo - 0.2, 2.2), pad=(0.15, 0.7))
            t((q * xb, lo - 0.2, 2.2), (q * xb, fl, 2.0))
            t((q * xb, fl + 1.0, 2.6), (q * xb, lo - 1.4, zb), r * 0.8)
            t((q * xb, lo - 2.4, 2.4), (q * xb, fl + 2.0, zb), r * 0.8)
        if kind == "half":
            t((q * xb, fl + 4.6, zb), (q * xb, fl + 2.2, 3.4), r * 0.9, pad=(0.2, 0.8))
            t((q * xb, fl + 2.2, 3.4), (q * xb, fl, 2.4), r * 0.9)
    t((-xt, hi, zb), (xt, hi, zb), pad=(0.12, 0.88))
    t((-xb, lo - 0.6, zb), (xb, lo - 0.6, zb), r * 0.8)
    t((-xb, fl + 0.6, zb + 0.1), (xt, hi - 0.4, zb + 0.1), r * 0.8)
    if kind in ("half", "rally"):
        t((xb, fl + 0.6, zb - 0.1), (-xt, hi - 0.4, zb - 0.1), r * 0.8)
    if full:
        t((-xt, hi - 0.4, zf), (xt, hi - 0.4, zf), pad=(0.2, 0.8))
        for a, b in ((-1, 1), (1, -1)):
            t((a * xt, hi, zb), (b * xt, hi - 0.4, zf), r * 0.8)
    if kind == "rally":
        plate = M.on(M.paint_edged, M.dots((24, 25, 28), [(0.5, 0.5)], 0.62))
        t((-xb, lo - 1.0, 2.2), (xb, lo - 1.0, 2.2), r * 0.8)
        for q in (-1, 1):
            up = (q * (xt - 0.05), hi, zb)
            m.panel("body", [up, (q * xt, hi - 0.1, zb - 3.4), (q * (xt + (xb - xt) * 0.22), hi - 2.8, zb)], plate, out=(-q, 0, 0), back=plate, name="gusset")
            m.panel("body", [(q * xt, hi, zb - 0.1), (q * (xt - 3.2), hi, zb - 0.1), (q * (xt + (xb - xt) * 0.22), hi - 2.8, zb - 0.1)], plate, out=(0, 0, -1), back=plate, name="gusset")
            m.panel("body", [(q * xt, hi - 0.4, zf), (q * (xt - 2.8), hi - 0.4, zf), (q * (xt + (xb - xt) * 0.18), hi - 2.4, zf - 1.0)], plate, out=(0, 0, 1), back=plate, name="gusset")
            # A net across the window, for the arms.
            m.panel("trim", [(q * (xb - 0.1), lo + 0.4, zb - 5.4), (q * (xb - 0.1), lo + 0.4, zb - 0.6), (q * (xt + 0.15), hi - 0.9, zb - 0.7), (q * (xt + 0.15), hi - 0.9, zb - 5.0)],
                    M.mesh((20, 20, 22), (196, 34, 32), 1.0, cut=True), out=(-q, 0, 0), name="window_net")
    if kind == "bar":
        for q in (-1, 1):
            m.rod("trim", (q * xt * 0.6, hi - 0.05, zb), (q * xt * 0.98, hi - 0.05, zb), r + 0.35, M.rubber, "cage_pad", square=False)


def cage_bar(m, c):
    cage(m, c, 0.45, M.paint_edged, "bar")


def cage_half(m, c):
    """The hoop, crossed behind the seats, with a low rail along each door."""
    cage(m, c, 0.45, M.paint_edged, "half")


def cage_full(m, c):
    cage(m, c, 0.45, M.paint_edged, "full")


def cage_rally(m, c):
    """Everything braced to everything else, with drilled plates in its corners and a net at each window."""
    cage(m, c, 0.5, M.paint_edged, "rally")


def cage_show(m, c):
    """Chromed, and padded wherever a head could meet it."""
    cage(m, c, 0.42, M.chrome, "full", pads=hide(MAIN, puff=0.08, seam=[("b", 0.9)]), bone="trim")


PARTS = {k: ("cabin", v) for k, v in dict(globals()).items() if k.split("_")[0] in ("windshield", "roof", "skirts", "cage") and "_" in k and callable(v) and k != "roof_skin"}
PARTS |= {k: ("door", v) for k, v in dict(globals()).items() if k.startswith("door_") and callable(v)}
