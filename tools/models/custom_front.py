"""Custom cars, from the nose back to the cowl: front ends, grilles, headlights, bumpers, hoods and fenders. Zero is the
cowl, on the ground; every style of each goes with every style of the others, because they all keep to a Front's openings."""
import copy
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from body import Body
from cars import end_seams, side_seams, top_seams
from kit import S, noise

HOLE = M.flat((20, 21, 23), 0.08, edged=False)
SATIN, CARBON = M.flat((38, 39, 43), 0.05), M.on(M.flat((40, 41, 46), 0.03, edged=False), lambda F, c: weave(F, c))


def weave(F, rgba):
    i, j = np.floor(F.a * S).astype(int), np.floor(F.b * S).astype(int)
    rgba[((i + j) % 4 < 2), :3] = (31, 32, 36)


def sect(z, w, top, sill, mid, edge=1.3, sh=1.0, tuck=1.0, crown=0.35):
    return (z, [(w - tuck, sill), (w - 0.25, sill + 1.6), (w, mid), (w - 0.35, top - sh), (w - edge, top), (0, top + crown)])


def joint(f):
    """The cross-section where the front end meets the fenders and hood."""
    z = -f.len + f.join
    return D.line(f.size, z, deck=f.deck(z))


# ---------------------------------------------------------------- front ends

def shell(m, f, secs, grille=True, extra=None):
    """The skin, its face with the openings cut out of it, and the lamps' buckets."""
    s = f.size
    b = Body(m, secs)
    b.skin()
    z = secs[0][0]

    def cut(F):
        x = np.abs(F.x)
        hole = (F.y > f.y0) & (F.y < f.y1) & (x > f.l0) & (x < f.l1)
        if grille:
            hole |= (F.y > f.lo) & (F.y < f.hi) & (x < f.gw)
        return ~hole if extra is None else ~hole & extra(F)
    p = b.section(z)
    for a, c in zip(p, p[1:]):
        if c[1] - a[1] > 0.05:
            m.panel("body", [(-a[0], a[1], z), (a[0], a[1], z), (c[0], c[1], z), (-c[0], c[1], z)], M.paint, out=(0, 0, -1), cut=cut, name="front_face")
    if f.open:
        buckets(m, f)
    for q in (-1, 1) if not f.open else ():
        a, c = sorted((q * f.l0, q * f.l1))
        m.box("trim", a, f.lo, z + 1.3, c, f.hi, z + 1.6, HOLE, name="headlight_bucket")
        for y in (f.lo, f.hi):
            m.box("trim", a, y - 0.1, z + 0.05, c, y + 0.1, z + 1.5, HOLE, name="headlight_bucket")
        for x in (a, c):
            m.box("trim", x - 0.1, f.lo, z + 0.05, x + 0.1, f.hi, z + 1.5, HOLE, name="headlight_bucket")
    # what the bumper bolts to
    m.box("trim", -s.W * 0.62, s.sill + 0.6, z - 0.25, s.W * 0.62, s.sill + 2.6, z + 0.4, M.iron, name="bumper_beam")
    return b


def buckets(m, f):
    """An open front's lamps stand either side of its nose, each in a painted shell on a bar."""
    z, cy, r = -f.len, (f.y0 + f.y1) / 2, (f.y1 - f.y0) / 2 + 0.32
    for q in (-1, 1):
        cx = q * (f.l0 + f.l1) / 2
        P.lathe(m, "body", (cx, cy, z), [(0.0, r), (0.9, r), (2.2, r * 0.78), (3.1, r * 0.38), (3.35, 0.05)], 12, M.paint, "headlight_bucket")
        m.rod("trim", (cx, cy - r + 0.5, z + 1.4), (cx, cy - r - 1.0, z + 1.6), 0.42, M.chrome, "lamp_stand", square=False)
        m.rod("trim", (cx, cy - r - 1.0, z + 1.6), (q * (f.size.W * 0.82), cy - r - 1.7, z + 2.0), 0.34, M.chrome, "lamp_bar", square=False)


def front_round(m, f):
    s, z = f.size, -f.len
    shell(m, f, [sect(z, s.W * 0.83, f.nose - 0.5, s.sill + 0.4, f.lo, 0.9, 0.8), sect(z + 1.5, s.W * 0.945, f.nose + 0.05, s.sill + 0.1, s.mid - 0.8), joint(f)])
    top_seams(m, [[(-s.W * 0.6, z + 1.6), (s.W * 0.6, z + 1.6)]])


def front_boxy(m, f):
    s, z = f.size, -f.len
    h = f.deck(z + f.join)
    shell(m, f, [sect(z, s.W - 0.5, h - 0.15, s.sill, s.mid, 0.6, 0.5, 0.4, 0.2), sect(z + 0.6, s.W - 0.1, h, s.sill, s.mid, 0.9, 0.8, 0.8, 0.3), joint(f)])
    m.box("body", -s.W + 0.9, f.hi + 0.1, z - 0.5, s.W - 0.9, h - 0.3, z + 0.1, M.paint_edged, name="header_panel", split=15)
    for q in (-1, 1) if not f.open else ():
        a, c = sorted((q * (f.l1 + 0.35), q * (s.W - 0.7)))
        m.box("lights", a, f.lo + 0.2, z - 0.25, c, f.hi - 0.2, z + 0.2, M.amber, name="marker_lamp")
        P.signal(m, q, a, f.lo + 0.2, z - 0.25, c, f.hi - 0.2, z + 0.2)


def front_wedge(m, f):
    """Long, low and creased, with raised tips over the lamps."""
    s, z = f.size, -f.len
    shell(m, f, [sect(z, s.W * 0.90, f.nose - 0.55, s.sill, f.lo, 0.5, 0.5, 0.6, 0.0), sect(z + f.join * 0.5, s.W * 0.965, (f.nose + f.deck(z + f.join)) / 2 - 0.35, s.sill, s.mid - 0.6, 0.8, 0.7, 0.8, 0.1), joint(f)])
    for q in (-1, 1):
        x0, x1 = min(f.l0 - 0.4, s.W * 0.56), s.W * 0.90 - 0.2
        m.panel("body", [(q * x0, f.nose - 0.3, z - 0.1), (q * x1, f.nose - 0.1, z - 0.1), (q * x1, f.deck(z + f.join) + 0.75, z + f.join), (q * x0, f.deck(z + f.join) + 0.75, z + f.join)], M.paint, out=(0, 1, 0), name="blade")
        m.panel("body", [(q * x0, f.nose - 0.9, z - 0.1), (q * x0, f.nose - 0.3, z - 0.1), (q * x0, f.deck(z + f.join) + 0.75, z + f.join), (q * x0, f.deck(z + f.join) - 0.2, z + f.join)], M.dark_paint, out=(-q, 0, 0), name="blade")
        m.panel("body", [(q * x1, f.nose - 0.9, z - 0.1), (q * x1, f.nose - 0.1, z - 0.1), (q * x1, f.deck(z + f.join) + 0.75, z + f.join), (q * x1, f.deck(z + f.join) - 0.6, z + f.join)], M.paint, out=(q, 0, 0), name="blade")


def front_shark(m, f):
    """Leans forward over its grille, as muscle cars did."""
    s, z = f.size, -f.len
    shell(m, f, [sect(z, s.W * 0.94, f.nose - 0.3, s.sill, f.lo, 0.8, 0.6), sect(z + 1.2, s.W * 0.975, f.nose + 0.1, s.sill, s.mid), joint(f)])
    w, h = s.W * 0.94, f.hi + 0.05
    # the brow: a long prow, deepest in the middle
    for q in (-1, 1):
        m.panel("body", [(0, f.nose + 0.05, z + 0.4), (q * (w - 0.8), f.nose - 0.25, z + 0.4), (q * (w - 0.8), h + 0.25, z - 1.0), (0, h + 0.3, z - 2.0)], M.paint, out=(0, 1, -0.4), name="brow")
        m.panel("body", [(0, h - 0.35, z - 1.9), (q * (w - 0.8), h - 0.35, z - 0.9), (q * (w - 0.8), h + 0.25, z - 1.0), (0, h + 0.3, z - 2.0)], M.paint, out=(0, 0, -1), name="brow")
        m.panel("trim", [(0, h - 0.35, z - 1.9), (q * (w - 0.8), h - 0.35, z - 0.9), (q * (w - 0.8), h - 0.1, z + 0.1), (0, h - 0.1, z + 0.1)], M.black, out=(0, -1, 0), name="brow_under")
        m.panel("body", [(q * (w - 0.8), h + 0.25, z - 1.0), (q * (w - 0.8), h - 0.35, z - 0.9), (q * (w - 0.7), h - 1.4, z + 0.05), (q * (w - 0.7), f.nose - 0.3, z + 0.4)], M.paint, out=(q, 0, 0), name="brow")


def front_retro(m, f):
    """A tall grille shell in the middle and a round pod for each lamp, as in the forties."""
    s, z = f.size, -f.len
    shell(m, f, [sect(z, s.W * 0.80, f.nose - 0.6, s.sill + 0.6, f.lo, 1.0, 0.9), sect(z + 1.8, s.W * 0.93, f.nose, s.sill + 0.2, s.mid - 0.6, 1.8, 1.4), joint(f)])
    x, t = f.gw - 0.1, f.nose + 0.7
    for q in (-1, 1):
        a, c = sorted((q * x, q * (x + 0.8)))
        m.box("body", a, f.lo - 1.2, z - 1.7, c, f.hi + 0.2, z + 0.4, M.paint_edged, name="grille_shell")
        m.panel("body", [(q * (x + 0.8), f.hi + 0.2, z - 1.7), (q * (x - 1.6), t, z - 1.7), (q * (x - 1.6), f.deck(z + f.join) + 0.6, z + f.join), (q * (x + 0.8), f.deck(z + f.join) + 0.1, z + f.join)], M.paint, out=(q, 1, 0), name="grille_shell")
        if f.open:
            continue
        cx, cy = q * (f.l0 + f.l1) / 2, (f.lo + f.hi) / 2
        R = max((f.l1 - f.l0), (f.hi - f.lo)) / 2 + 0.75
        m.ring("body", (cx, cy, z - 0.4), R - 0.5, R, 1.0, 12, M.paint, 2, "lamp_pod", "pod")
        P.lathe(m, "body", (cx, cy, z), [(0.6, R - 0.05), (f.join * 0.75, R * 0.45)], 12, M.paint, "lamp_pod")
    m.panel("body", [(-x + 1.6, t, z - 1.7), (x - 1.6, t, z - 1.7), (x - 1.6, f.deck(z + f.join) + 0.6, z + f.join), (-x + 1.6, f.deck(z + f.join) + 0.6, z + f.join)], M.paint, out=(0, 1, 0), name="grille_shell")
    m.panel("body", [(-x - 0.8, f.hi + 0.2, z - 1.7), (x + 0.8, f.hi + 0.2, z - 1.7), (x - 1.6, t, z - 1.7), (-x + 1.6, t, z - 1.7)], M.paint, out=(0, 0, -1), name="grille_shell")
    m.box("trim", -0.35, t, z - 1.9, 0.35, t + 0.8, z + 0.6, M.chrome, name="ornament")
    m.box("trim", -0.2, t + 0.5, z + 0.2, 0.2, t + 1.5, z + 1.4, M.chrome, rot=(-20, 0, 0), name="ornament")


def front_bug(m, f):
    """Round and friendly: the middle closed over and rolled down."""
    s, z = f.size, -f.len
    shell(m, f, [sect(z, s.W * 0.80, f.nose - 1.0 + 0.45, s.sill + 0.8, f.lo, 1.6, 1.2), sect(z + 1.3, s.W * 0.91, f.nose + 0.3, s.sill + 0.4, s.mid - 0.8, 2.2, 1.6), sect(z + 3.0, s.W * 0.97, f.deck(z + 3.0) + 0.25, s.sill + 0.1, s.mid - 0.3, 1.9, 1.4), joint(f)])
    # a rolled lip under each lamp
    for q in (-1, 1):
        cx, cy, R = q * (f.l0 + f.l1) / 2, (f.y0 + f.y1) / 2, (f.l1 - f.l0) / 2 + 0.6
        m.ring("body", (cx, cy, z - 0.1), R - 0.45, R + 0.1, 0.5, 12, M.paint, 2, "lamp_ring", "ring")
    end_seams(m, [[(-f.gw, f.hi + 0.3), (-f.gw * 0.8, f.lo - 1.0), (f.gw * 0.8, f.lo - 1.0), (f.gw, f.hi + 0.3)]], sides=-1)


def front_oval(m, f):
    """A long nose drawn in to one chrome-ringed mouth, with a pod faired in for each lamp."""
    s, z = f.size, -f.len
    zj = z + f.join
    shell(m, f, [sect(z, s.W * 0.82, f.nose - 0.7, s.sill + 0.9, f.lo, 1.3, 1.2), sect(z + 1.4, s.W * 0.915, f.nose - 0.05, s.sill + 0.4, s.mid - 0.8, 1.9, 1.5), sect(z + f.join * 0.62, s.W * 0.975, (f.nose + f.deck(zj)) / 2 + 0.15, s.sill + 0.1, s.mid - 0.3, 1.7, 1.2), joint(f)])
    # the mouth: a ring standing out from the face round the grille
    cy, a, b = (f.lo + f.hi) / 2, f.gw + 0.9, (f.hi - f.lo) / 2 + 0.85
    n = 16
    at = lambda i, k, zz: (math.cos(2 * math.pi * i / n) * a * k, cy + math.sin(2 * math.pi * i / n) * b * k, zz)
    for i in range(n):
        d = (math.cos(2 * math.pi * (i + 0.5) / n), math.sin(2 * math.pi * (i + 0.5) / n), 0)
        m.surface("body", [at(i, 1.10, z + 0.15), at(i + 1, 1.10, z + 0.15), at(i + 1, 1.0, z - 1.7), at(i, 1.0, z - 1.7)], M.paint, out=d, name="mouth", tol=0.3)
        m.surface("trim", [at(i, 0.86, z - 0.1), at(i + 1, 0.86, z - 0.1), at(i + 1, 0.94, z - 1.75), at(i, 0.94, z - 1.75)], M.black, out=(-d[0], -d[1], 0), name="mouth", tol=0.3)
        m.rod("trim", at(i, 0.98, z - 1.75), at(i + 1, 0.98, z - 1.75), 0.26, M.chrome, "mouth_ring")
    for q in (-1, 1) if not f.open else ():  # the lamps' pods
        cx, R = q * (f.l0 + f.l1) / 2, max(f.l1 - f.l0, f.hi - f.lo) / 2 + 0.45
        m.ring("trim", (cx, cy, z - 0.35), R - 0.35, R + 0.05, 0.4, 12, M.chrome, 2, "lamp_ring", "ovalring")
        P.lathe(m, "body", (cx, cy + 0.2, z), [(0.0, R), (f.join * 0.9, R * 0.5)], 12, M.paint, "lamp_pod")
    m.rod("trim", (0, f.nose + 0.05, z + 0.6), (0, f.deck(zj) + 0.45, zj), (0.2, 0.16), M.chrome, "hood_strip")
    P.tube(m, "trim", (0, cy + b + 0.2, z - 0.2), (0, cy + b + 0.2, z + 0.9), 0.62, M.gold, 8, "nose_badge", "nosebadge")


def front_race(m, f):
    """Ducted: gills behind the lamps, canards at the corners, nostrils on top."""
    s, z = f.size, -f.len
    shell(m, f, [sect(z, s.W * 0.88, f.nose - 0.5, s.sill, f.lo, 0.7, 0.6, 0.5), sect(z + 2.0, s.W * 0.975, f.nose + 0.05, s.sill, s.mid - 0.6, 1.0), joint(f)])
    y = (f.nose + f.deck(z + f.join)) / 2
    for q in (-1, 1):
        a, c = sorted((q * 1.6, q * (f.gw - 0.4)))
        m.box("trim", a, y - 0.1, z + 1.9, c, y + 0.55, z + 3.6, {"*": CARBON, "up": M.slats((58, 60, 66), (12, 12, 14), 0.75, 0.25)}, rot=(4, 0, 0), name="nostril")
        for i in range(2):
            yy = s.sill + 2.0 + i * 1.8
            m.panel("trim", [(q * (s.W * 0.88 - 0.4), yy, z + 0.2), (q * (s.W + 0.9), yy + 0.5, z + 1.6), (q * (s.W + 0.9), yy + 1.2, z + 3.6), (q * (s.W * 0.95), yy + 1.0, z + 3.2)], CARBON, out=(0, 1, 0), name="canard")
        for i in range(3):
            zz = z + 1.6 + i * 0.9
            m.box("trim", q * (s.W * 0.965) - 0.35, f.lo + 0.4, zz, q * (s.W * 0.965) + 0.35, f.hi - 0.4, zz + 0.45, HOLE, name="gill")


# ---------------------------------------------------------------- grilles: they fill |x| < gw, lo to hi

def surround(m, f, mat, t=0.35, out=0.3, x=None):
    z, x = -f.len, f.gw if x is None else x
    for y in (f.lo, f.hi):
        m.box("trim", -x - t, y - t / 2, z - out, x + t, y + t / 2, z + 0.5, mat, name="grille_trim")
    for q in (-1, 1):
        m.box("trim", q * x - t / 2, f.lo, z - out, q * x + t / 2, f.hi, z + 0.5, mat, name="grille_trim")


def back(m, f, mat, z=0.35):
    m.box("trim", -f.gw, f.lo, -f.len + z, f.gw, f.hi, -f.len + z + 0.3, {"*": M.black, "north": mat}, name="grille")


def grille_bars(m, f):
    surround(m, f, M.chrome)
    back(m, f, HOLE)
    n = max(2, round((f.hi - f.lo) / 1.1))
    for i in range(1, n):
        y = f.lo + (f.hi - f.lo) * i / n
        m.box("trim", -f.gw, y - 0.18, -f.len - 0.15, f.gw, y + 0.18, -f.len + 0.4, M.chrome, name="grille_bar", share="bar")
    badge(m, f, (40, 70, 140))


def badge(m, f, c, r=0.9):
    y = (f.lo + f.hi) / 2
    r = min(r, (f.hi - f.lo) * 0.36)
    P.tube(m, "trim", (0, y, -f.len - 0.55), (0, y, -f.len + 0.3), r, M.chrome, 10, "badge", "badge")
    P.roundel(m, "trim", (0, y, -f.len - 0.6), 2, -1, r * 0.68, M.flat(c, 0.03, edged=False), "badge")


def grille_mesh(m, f):
    surround(m, f, SATIN, 0.45)
    back(m, f, M.mesh((13, 14, 16), (64, 66, 72), 1.0))
    badge(m, f, (190, 34, 36))


def grille_waterfall(m, f):
    """Upright chrome bars in a heavy frame."""
    surround(m, f, M.chrome, 0.7, 0.7)
    back(m, f, HOLE)
    n = round(f.gw * 2 / 1.0)
    for i in range(1, n):
        x = -f.gw + 2 * f.gw * i / n
        m.box("trim", x - 0.2, f.lo + 0.2, -f.len - 0.4, x + 0.2, f.hi - 0.2, -f.len + 0.4, M.chrome, name="grille_bar", share="upright")
    m.box("trim", -0.45, f.lo - 0.2, -f.len - 0.9, 0.45, f.hi + 0.5, -f.len + 0.3, M.chrome, name="grille_bar")


def grille_split(m, f):
    """Two rounded halves, kidney fashion."""
    z, h = -f.len, f.hi - f.lo
    m.box("body", -f.gw, f.lo - 0.05, z + 0.1, f.gw, f.hi + 0.05, z + 0.4, M.paint, name="grille_panel")
    for q in (-1, 1):
        a, c = sorted((q * 0.35, q * (f.gw * 0.72)))
        m.box("trim", a, f.lo + 0.1, z - 0.5, c, f.hi - 0.1, z + 0.2, M.chrome, name="grille_trim")
        m.box("trim", a + 0.35, f.lo + 0.45, z - 0.6, c - 0.35, f.hi - 0.45, z - 0.2, M.slats((150, 153, 160), (16, 17, 19), 0.75, 0.3, vertical=True), name="grille")


def grille_egg_crate(m, f):
    surround(m, f, M.chrome, 0.4)
    back(m, f, HOLE)
    n = max(2, round((f.hi - f.lo) / 1.3))
    for i in range(1, n):
        y = f.lo + (f.hi - f.lo) * i / n
        m.box("trim", -f.gw, y - 0.12, z0(f), f.gw, y + 0.12, z0(f) + 0.6, M.brushed((206, 209, 216)), name="grille_bar", share="bar")
    k = round(f.gw * 2 / 1.4)
    for i in range(1, k):
        x = -f.gw + 2 * f.gw * i / k
        m.box("trim", x - 0.12, f.lo, z0(f) + 0.03, x + 0.12, f.hi, z0(f) + 0.55, M.brushed((206, 209, 216)), name="grille_bar", share="upright")


def z0(f):
    return -f.len - 0.2


def grille_closed(m, f):
    """A smooth panel with one thin slot: for electric cars, or a clean look."""
    m.box("body", -f.gw - 0.1, f.lo - 0.1, -f.len - 0.15, f.gw + 0.1, f.hi + 0.1, -f.len + 0.4, M.paint, name="grille_panel")
    m.box("lights", -f.gw + 0.4, f.hi - 0.75, -f.len - 0.3, f.gw - 0.4, f.hi - 0.45, -f.len, M.glow_white, name="light_strip")
    m.box("trim", -f.gw * 0.7, f.lo + 0.25, -f.len - 0.25, f.gw * 0.7, f.lo + 0.7, -f.len, HOLE, name="slot")


def grille_billet(m, f):
    """Many thin polished bars, with a pair of fog lamps behind."""
    surround(m, f, M.brushed((206, 209, 216)), 0.4)
    back(m, f, M.slats((214, 217, 224), (22, 23, 26), 0.75, 0.3), 0.0)
    y, r = (f.lo + f.hi) / 2, (f.hi - f.lo) * 0.34
    for q in (-1, 1):
        P.tube(m, "trim", (q * f.gw * 0.55, y, -f.len - 0.5), (q * f.gw * 0.55, y, -f.len), r, M.black, 10, "fog_lamp", "fog")
        P.roundel(m, "lights", (q * f.gw * 0.55, y, -f.len - 0.55), 2, -1, r * 0.85, M.lens((255, 236, 170), ribs=0.5), "fog_lamp")


# ---------------------------------------------------------------- headlights: l0 to l1, lo to hi, on both sides

def lamps(fn):
    def f(m, fr):
        if fr.open:
            fr = copy.copy(fr)
            fr.lo, fr.hi = fr.y0, fr.y1
        for q in (-1, 1):
            fn(m, fr, q, (fr.l0 + fr.l1) / 2, (fr.lo + fr.hi) / 2, (fr.l1 - fr.l0) / 2, (fr.hi - fr.lo) / 2, -fr.len)
    return f


def housing(m, f, q, mat, z=0.35):
    a, c = sorted((q * f.l0, q * f.l1))
    m.box("trim", a, f.lo, -f.len + z, c, f.hi, -f.len + z + 0.4, mat, name="headlight_housing")


def bulb(m, x, y, z, r, rim=None, c=(240, 245, 252), n=12, depth=0.6, core=(255, 255, 255)):
    m.ring("trim", (x, y, z), r - 0.05, r + 0.3, depth / 2 + 0.12, n, rim or M.chrome, 2, "headlight_rim", "rim%.2f" % r)
    P.roundel(m, "lights", (x, y, z - depth / 2), 2, -1, r, M.lens(c, core=core), "headlight")


@lamps
def lights_round(m, f, q, x, y, w, h, z):
    r = min(w, h) + 0.15
    housing(m, f, q, SATIN)
    bulb(m, q * x, y, z - 0.2, r)
    k = min(0.5, w * 0.25)
    a, c = sorted((q * (x + w - k * 2), q * (x + w)))
    m.box("lights", a, f.lo + 0.1, z - 0.05, c, f.lo + 0.9, z + 0.4, M.amber, name="turn_signal")
    P.signal(m, q, a, f.lo + 0.1, z - 0.05, c, f.lo + 0.9, z + 0.4)


@lamps
def lights_quad(m, f, q, x, y, w, h, z):
    r = min(w / 2 - 0.15, h - 0.1)
    housing(m, f, q, M.mesh((13, 14, 16), (54, 56, 62), 1.0))
    for d in (-1, 1):
        bulb(m, q * (x + d * w * 0.5), y, z - 0.15, r, core=(255, 250, 225) if d < 0 else (255, 255, 255))
    a, c = sorted((q * (x - w), q * (x + w)))
    m.box("trim", a, f.lo - 0.1, z - 0.3, c, f.lo + 0.2, z + 0.3, M.chrome, name="headlight_trim")


@lamps
def lights_square(m, f, q, x, y, w, h, z):
    a, c = sorted((q * (x - w), q * (x + w)))
    m.box("trim", a, f.lo, z - 0.2, c, f.hi, z + 0.5, M.chrome, name="headlight_trim")
    s = w * 0.42
    e, g = sorted((q * (x - w + 0.3), q * (x + w - s * 0.8)))
    m.box("lights", e, f.lo + 0.3, z - 0.35, g, f.hi - 0.3, z + 0.2, M.lens((240, 245, 252), ribs=0.5, core=(255, 255, 255)), name="headlight")
    e, g = sorted((q * (x + w - s * 0.7), q * (x + w - 0.25)))
    m.box("lights", e, f.lo + 0.3, z - 0.33, g, f.hi - 0.3, z + 0.2, M.amber, name="turn_signal")
    P.signal(m, q, e, f.lo + 0.3, z - 0.33, g, f.hi - 0.3, z + 0.2)


@lamps
def lights_led(m, f, q, x, y, w, h, z):
    """Dark housings with thin bright lines."""
    a, c = sorted((q * (x - w), q * (x + w)))
    m.box("trim", a, f.lo, z - 0.05, c, f.hi, z + 0.5, M.flat((26, 27, 31), 0.02), name="headlight_housing")
    m.box("lights", a + 0.2, f.hi - 0.55, z - 0.25, c - 0.2, f.hi - 0.2, z + 0.2, M.glow_white, name="light_strip")
    e, g = sorted((q * (x + w - 0.5), q * (x + w - 0.15)))
    m.box("lights", e, f.lo + 0.3, z - 0.25, g, f.hi - 0.2, z + 0.2, M.glow_white, name="light_strip")
    n = 3
    for i in range(n):
        cx = q * (x - w + 0.75 + i * (2 * w - 1.6) / n)
        m.box("lights", cx - 0.35, y - h * 0.45, z - 0.2, cx + 0.35, y + h * 0.2, z + 0.2, M.lens((222, 236, 255), core=(255, 255, 255), rim=False), name="headlight", share="led")
    m.box("lights", a + 0.2, f.lo + 0.15, z - 0.2, c - 0.2, f.lo + 0.4, z + 0.2, M.amber_plain, name="turn_signal")
    P.signal(m, q, a + 0.2, f.lo + 0.15, z - 0.2, c - 0.2, f.lo + 0.4, z + 0.2)


@lamps
def lights_slant(m, f, q, x, y, w, h, z):
    """Narrow and angry: cut on a slant, running back into the fender."""
    pts = lambda dz, g: [(q * (x - w + g), f.lo + 0.2 + g, z - dz), (q * (x + w - g), f.lo + h * 0.7 + g, z - dz), (q * (x + w - g), f.hi - g, z - dz), (q * (x - w + g), f.lo + h * 1.05 - g, z - dz)]
    m.box("body", *sorted((q * (x - w), q * (x + w)))[:1], f.lo, z + 0.1, sorted((q * (x - w), q * (x + w)))[1], f.hi, z + 0.5, M.paint, name="headlight_panel")
    m.panel("trim", pts(0.05, 0.0), M.flat((24, 25, 28), 0.02, edged=False), out=(0, 0, -1), name="headlight_housing")
    m.panel("lights", pts(0.25, 0.3), M.lens((232, 240, 252), ribs=0.5), out=(0, 0, -1), name="headlight")
    a, b = np.array(pts(0.35, 0.0)[3]), np.array(pts(0.35, 0.0)[2])
    m.rod("lights", a, b, 0.15, M.glow_white, "light_strip")
    a, b = np.array(pts(0.35, 0.0)[0]), np.array(pts(0.35, 0.0)[1])
    m.rod("lights", a, b, 0.13, M.amber_plain, "turn_signal")
    m.rod("signal_r" if q > 0 else "signal_l", a - [0, 0, 0.1], b - [0, 0, 0.1], 0.24, M.glow_amber, "signal")


@lamps
def lights_rally(m, f, q, x, y, w, h, z):
    """Big spots stood out on brackets, with stone guards."""
    housing(m, f, q, M.black, 0.1)
    r = min(w, h) + 0.55
    m.rod("trim", (q * x, y, z + 0.3), (q * x, y, z - 0.8), 0.4, M.steel, "lamp_bracket")
    P.lathe(m, "trim", (q * x, y, z), [(-1.5, r), (-0.5, r * 0.6)], 12, M.black, "lamp_shell")
    bulb(m, q * x, y, z - 1.6, r, M.black, (255, 246, 214), 12, 0.5)
    for d in (-0.45, 0.45):
        m.box("trim", q * x + d * r - 0.1, y - r * 0.9, z - 2.05, q * x + d * r + 0.1, y + r * 0.9, z - 1.9, M.steel, name="stone_guard", share="guard")
        m.box("trim", q * x - r * 0.9, y + d * r - 0.1, z - 2.1, q * x + r * 0.9, y + d * r + 0.1, z - 1.95, M.steel, name="stone_guard", share="guardb")


# ---------------------------------------------------------------- bumpers: below the openings, wrapped round the corners

def wrap(m, f, y0, y1, out, mat, bone="body", name="bumper", back=None, w=None, th=0.7, close=True):
    """A band round the nose, y0 to y1, standing `out` from it."""
    s, z = f.size, -f.len
    a = s.W * 0.80 if w is None else w
    c = s.W + 0.25
    ze = z + f.join if back is None else z + back
    m.box(bone, -a, y0, z - out, a, y1, z - out + th, mat, name=name, split=15)
    zc = z + min(2.4, f.join * 0.6)
    for q in (-1, 1):
        quad = [(q * a, y0, z - out), (q * a, y1, z - out), (q * c, y1, zc), (q * c, y0, zc)]
        m.panel(bone, quad, mat, out=(q, 0, -1), name=name)
        m.panel(bone, [(q * c, y0, zc), (q * c, y1, zc), (q * c, y1, ze), (q * c, y0, ze)], mat, out=(q, 0, 0), name=name)
        if close:
            for y, d in ((y0, -1), (y1, 1)):
                m.panel(bone, [(q * a, y, z - out), (q * c, y, zc), (q * c, y, ze), (q * (c - 1.6), y, ze), (q * (a - 0.6), y, z + 0.4)], mat, out=(0, d, 0), name=name)


def bumper_front_chrome(m, f):
    """A polished blade with overriders."""
    s, z = f.size, -f.len
    y = s.sill + 1.4
    wrap(m, f, y, y + 1.9, 1.2, M.chrome, "trim", back=2.6)
    for q in (-1, 1):
        m.box("trim", q * s.W * 0.42 - 0.5, y - 0.5, z - 1.7, q * s.W * 0.42 + 0.5, y + 2.5, z - 0.9, M.chrome, name="overrider")
        m.box("trim", q * s.W * 0.42 - 0.25, y, z - 1.85, q * s.W * 0.42 + 0.25, y + 2.0, z - 1.6, M.rubber, name="overrider")
        m.box("trim", q * s.W * 0.5 - 0.5, y + 0.4, z - 0.8, q * s.W * 0.5 + 0.5, y + 1.4, z + 0.6, M.iron, name="bumper_iron")
    P.plate(m, 0, y + 0.9, z - 1.5)


def bumper_front_smooth(m, f):
    """Body-coloured, all in one with the nose."""
    s, z = f.size, -f.len
    y0, y1 = s.sill - 0.3, f.lo - 0.25
    wrap(m, f, y0, y1, 0.7, M.paint)
    m.box("trim", -s.W * 0.5, y0 + 0.5, z - 0.85, s.W * 0.5, y0 + 1.9, z - 0.4, {"*": M.black, "north": M.mesh((12, 12, 14), (52, 54, 60), 1.0)}, name="intake")
    for q in (-1, 1):
        a, c = sorted((q * s.W * 0.58, q * s.W * 0.74))
        m.box("lights", a, y0 + 0.7, z - 0.85, c, y0 + 1.7, z - 0.4, M.lens((255, 246, 220), ribs=0.5), name="fog_lamp")
    m.box("trim", -s.W * 0.80, y0 - 0.25, z - 1.0, s.W * 0.80, y0 + 0.1, z + 1.0, M.black, name="splitter", split=15)
    P.plate(m, 0, (y0 + y1) / 2 + 0.4, z - 1.05)


def bumper_front_sport(m, f):
    """One big mouth, corner ducts and a carbon splitter."""
    s, z = f.size, -f.len
    y0, y1 = s.sill - 0.4, f.lo - 0.2
    wrap(m, f, y0 + 0.5, y1, 0.8, M.paint)
    m.box("trim", -s.W * 0.46, y0 + 0.8, z - 0.95, s.W * 0.46, y1 - 0.6, z - 0.5, {"*": M.black, "north": M.mesh((11, 11, 13), (46, 48, 54), 1.0)}, name="intake")
    for q in (-1, 1):
        m.panel("trim", [(q * s.W * 0.52, y0 + 0.8, z - 0.85), (q * s.W * 0.78, y0 + 0.8, z - 0.85), (q * s.W * 0.78, y1 - 0.4, z - 0.85), (q * s.W * 0.60, y1 - 0.6, z - 0.85)], HOLE, out=(0, 0, -1), name="brake_duct")
        m.box("trim", q * s.W * 0.68 - 0.12, y0 + 0.9, z - 1.0, q * s.W * 0.68 + 0.12, y1 - 0.6, z - 0.7, M.black, name="duct_vane")
        m.rod("trim", (q * s.W * 0.45, y0 + 0.2, z - 2.0), (q * s.W * 0.38, y1 - 0.2, z - 0.6), 0.12, M.steel, "splitter_stay")
    wrap(m, f, y0, y0 + 0.45, 2.2, CARBON, "trim", "splitter", back=2.6)
    P.plate(m, 0, y1 - 1.6, z - 1.3, x=0)


def bumper_front_steel(m, f):
    """A square channel with a winch, hooks and a hoop over it."""
    s, z = f.size, -f.len
    y = s.sill + 0.9
    m.box("trim", -s.W - 0.2, y, z - 2.6, s.W + 0.2, y + 2.6, z - 0.6, M.flat((44, 45, 49), 0.09), name="steel_bumper", split=15)
    m.box("trim", -2.6, y + 0.4, z - 2.9, 2.6, y + 2.2, z - 2.5, M.flat((60, 62, 68), 0.05), name="fairlead")
    P.tube(m, "trim", (-2.2, y + 1.3, z - 2.95), (2.2, y + 1.3, z - 2.95), 0.55, M.on(M.steel, M.slats((150, 153, 160), (92, 95, 101), 0.5, 0.25, vertical=True)), 8, "winch", "winch")
    m.box("trim", -0.5, y + 0.4, z - 3.6, 0.5, y + 1.2, z - 3.2, M.flat((206, 40, 36), 0.05), name="winch_hook")
    for q in (-1, 1):
        P.tow_hook(m, q * s.W * 0.55, y + 0.4, z - 2.7, M.flat((206, 40, 36), 0.05))
        m.rod("trim", (q * s.W * 0.42, y + 2.4, z - 1.6), (q * s.W * 0.36, f.hi + 0.8, z - 1.2), 0.42, M.black, "bull_bar", square=False)
        m.box("lights", q * s.W * 0.78 - 0.9, y + 0.8, z - 2.8, q * s.W * 0.78 + 0.9, y + 1.8, z - 2.5, M.lens((240, 246, 255), ribs=0.5, core=(255, 255, 255)), name="work_lamp")
        for x in (0.3, 0.5, 0.95):
            m.box("trim", q * s.W * x - 0.2, y + 2.55, z - 1.8, q * s.W * x + 0.2, y + 2.8, z - 1.4, M.steel, name="bolt", share="bolt")
    m.rod("trim", (-s.W * 0.37, f.hi + 0.8, z - 1.2), (s.W * 0.37, f.hi + 0.8, z - 1.2), 0.42, M.black, "bull_bar", square=False)
    P.plate(m, 0, y + 1.3, z - 2.95, x=s.W * 0.42 if s.W > 12 else 0)


def bumper_front_tube(m, f):
    """Bent tube, as buggies and rat rods wear."""
    s, z = f.size, -f.len
    steel = M.brushed((186, 189, 196))
    for y, w, o in ((s.sill + 0.8, 0.62, 1.2), (f.lo - 0.4, 0.70, 1.8)):
        m.rod("trim", (-s.W * w, y, z - o), (s.W * w, y, z - o), 0.5, steel, "tube_bumper", square=False)
        for q in (-1, 1):
            m.rod("trim", (q * s.W * w, y, z - o), (q * (s.W - 0.2), y, z + 1.6), 0.5, steel, "tube_bumper", square=False)
    for q in (-1, 1):
        for x in (0.25, 0.62):
            m.rod("trim", (q * s.W * x, s.sill + 0.8, z - 1.2), (q * s.W * (x + 0.05), f.lo - 0.4, z - 1.8), 0.4, steel, "tube_bumper", square=False)
        m.rod("trim", (q * s.W * 0.4, s.sill + 1.6, z + 0.4), (q * s.W * 0.4, s.sill + 0.9, z - 1.2), 0.4, M.black, "tube_bumper")
    P.plate(m, 0, (s.sill + f.lo) / 2 + 0.2, z - 1.9)


def bumper_front_split(m, f):
    """Two small quarter bumpers, and a painted valance between."""
    s, z = f.size, -f.len
    wrap(m, f, s.sill, f.lo - 0.3, 0.3, M.paint, back=2.8)
    y = s.sill + 1.6
    for q in (-1, 1):
        a, c = sorted((q * s.W * 0.46, q * s.W * 0.82))
        m.box("trim", a, y, z - 1.2, c, y + 1.4, z - 0.3, M.chrome, name="quarter_bumper")
        m.panel("trim", [(q * s.W * 0.82, y, z - 1.2), (q * s.W * 0.82, y + 1.4, z - 1.2), (q * (s.W + 0.4), y + 1.4, z + 1.8), (q * (s.W + 0.4), y, z + 1.8)], M.chrome, out=(q, 0, -1), name="quarter_bumper")
        cx = q * s.W * 0.32
        P.tube(m, "trim", (cx, y, z - 0.7), (cx, y, z - 0.2), 0.8, M.chrome, 10, "fog_lamp", "fog")
        P.roundel(m, "lights", (cx, y, z - 0.75), 2, -1, 0.66, M.lens((255, 236, 170)), "fog_lamp")
    m.box("trim", -s.W * 0.2, s.sill + 0.5, z - 0.45, s.W * 0.2, s.sill + 1.3, z, M.slats((46, 48, 53), (12, 12, 14), 0.75, 0.25), name="intake")


def bumper_front_plow(m, f):
    """A deep wedge of steel plate."""
    s, z = f.size, -f.len
    y0, y1, w = s.sill - 0.6, f.lo + 0.1, s.W + 0.8
    plate = M.on(M.flat((118, 121, 127), 0.12), M.hazard((214, 172, 30), (40, 40, 43), 2.5))
    grey = M.flat((92, 95, 100), 0.12)
    for q in (-1, 1):
        m.panel("trim", [(0, y0, z - 4.2), (q * w, y0, z - 0.6), (q * w, y1, z - 0.2), (0, y1, z - 2.0)], M.on(M.flat((118, 121, 127), 0.12), lambda F, c: rust(F, c)), out=(q * 0.4, 0, -1), name="plow")
        m.panel("trim", [(0, y0 - 0.02, z - 4.3), (q * w, y0 - 0.02, z - 0.7), (q * w, y0 + 0.9, z - 0.7), (0, y0 + 0.9, z - 3.95)], plate, out=(q * 0.4, 0, -1), name="plow_edge")
        m.panel("trim", [(q * w, y0, z - 0.6), (q * w, y1, z - 0.2), (q * w, y1, z + 1.6), (q * w, y0, z + 1.6)], grey, out=(q, 0, 0), name="plow_side")
        m.box("trim", q * s.W * 0.4 - 0.5, y0 + 1.6, z - 2.0, q * s.W * 0.4 + 0.5, y0 + 2.6, z + 0.4, M.iron, name="plow_arm")
        for i in range(3):
            t = 0.25 + i * 0.3
            m.box("trim", q * w * t - 0.22, y1 - 0.7, z - 2.0 + 1.8 * t - 0.45, q * w * t + 0.22, y1 - 0.25, z - 2.0 + 1.8 * t + 0.1, M.steel, name="rivet", share="rivet")
    m.box("trim", -0.4, y0, z - 4.45, 0.4, y1 + 0.2, z - 1.8, grey, rot=(0, 0, 0), name="plow_ridge")


def rust(F, rgba):
    on = noise(F.P, 2.2, 33) > 0.62
    rgba[on, :3] = rgba[on, :3] * np.array([0.92, 0.70, 0.54])


# ---------------------------------------------------------------- hoods: from the front end back to the cowl

def lid(m, f, mat=None, bone="body", cut=None, name="hood"):
    s = f.size
    n = 2 if f.len > 17 else 1
    a, c = -f.len + f.join, -0.5
    zs = [a + (c - a) * i / n for i in range(n + 1)]
    m.loft(bone, [(z, D.line(s, z, deck=f.deck(z))[1]) for z in zs], [None] * 4 + [mat or M.paint], cut, name=name, out=(0, 1, 0))
    e = s.W - (1.0 if s.tall else 1.3)
    m.loft("trim", [(z, [(e - 0.4, f.deck(z) - 0.35), (0, f.deck(z) - 0.05)]) for z in zs], M.flat((58, 60, 65), 0.10, edged=False), cut, name="hood_under", out=(0, -1, 0))
    return a, c, e


def hood_y(f, z, x=0.0):
    e = f.size.W - 1.3
    return f.deck(z) + (0.2 if f.size.tall else 0.35) * (1 - abs(x) / e)


def creases(m, f, x0=0.55, x1=0.45):
    a = -f.len + f.join
    w = f.size.W
    top_seams(m, [], faint=[[(q * w * x0, -0.8), (q * w * x1, a + 0.2)] for q in (-1, 1)], light=[[(q * w * x0 + 0.5 * q, -0.8), (q * w * x1 + 0.5 * q, a + 0.2)] for q in (-1, 1)])


def hood_flat(m, f):
    lid(m, f)
    creases(m, f)


def lump(m, f, z0, z1, w0, w1, h0, h1, mat=None, bone="body", front=None, back=None, name="scoop", taper=0.8):
    """A raised box on the hood from z0 (front) to z1, w and h at each end."""
    y0, y1 = hood_y(f, z0), hood_y(f, z1)
    mat = mat or M.paint
    b = [(w0, y0 - 0.3, z0), (w1, y1 - 0.3, z1)]
    t = [(w0 * taper, y0 + h0, z0), (w1 * taper, y1 + h1, z1)]
    m.panel(bone, [(-t[0][0], t[0][1], z0), (t[0][0], t[0][1], z0), (t[1][0], t[1][1], z1), (-t[1][0], t[1][1], z1)], mat, out=(0, 1, 0), name=name)
    for q in (-1, 1):
        m.panel(bone, [(q * b[0][0], b[0][1], z0), (q * t[0][0], t[0][1], z0), (q * t[1][0], t[1][1], z1), (q * b[1][0], b[1][1], z1)], mat, out=(q, 0.3, 0), name=name)
    for (bw, by, z), (tw, ty, _), mt, d in ((b[0], t[0], front, -1), (b[1], t[1], back, 1)):
        if ty - by > 0.35:
            m.panel("trim" if mt else bone, [(-bw, by, z), (bw, by, z), (tw, ty, z), (-tw, ty, z)], mt or mat, out=(0, 0, d), name=name)


def hood_scoop(m, f):
    """A forward-facing scoop."""
    a, c, e = lid(m, f)
    creases(m, f, 0.62, 0.55)
    z0 = a + (c - a) * 0.22
    lump(m, f, z0, c - 0.4, e * 0.42, e * 0.36, 1.7, 0.3, front=HOLE)
    y = hood_y(f, z0) + 1.7
    m.box("body", -e * 0.42 * 0.8 - 0.2, y - 0.3, z0 - 0.35, e * 0.42 * 0.8 + 0.2, y + 0.12, z0 + 0.5, M.paint_edged, name="scoop_lip")
    m.box("trim", -0.15, y - 1.7, z0 - 0.1, 0.15, y - 0.2, z0 + 0.4, M.black, name="scoop_vane")


def hood_cowl(m, f):
    """Rises to the windshield, open at the back."""
    a, c, e = lid(m, f)
    lump(m, f, a + 0.8, c + 0.1, e * 0.30, e * 0.46, 0.15, 1.7, back=HOLE, taper=0.86)
    creases(m, f, 0.68, 0.62)


def hood_dome(m, f):
    """A long, soft power bulge with a stripe of vents down each side."""
    a, c, e = lid(m, f)
    mid = a + (c - a) * 0.45
    lump(m, f, a + 0.2, mid, e * 0.34, e * 0.42, 0.1, 1.15, taper=0.72)
    lump(m, f, mid, c, e * 0.42, e * 0.40, 1.15, 0.5, taper=0.72)
    for q in (-1, 1):
        for i in range(3):
            z = mid + 0.6 + i * 1.1
            if z < c - 0.8:
                x = q * e * 0.60
                m.box("trim", x - 0.9, hood_y(f, z, x) - 0.15, z, x + 0.9, hood_y(f, z, x) + 0.12, z + 0.5, M.black, name="hood_vent", share="vent")


def hood_vented(m, f):
    """Two big heat extractors."""
    a, c, e = lid(m, f)
    z0, z1 = a + (c - a) * 0.30, a + (c - a) * 0.78
    for q in (-1, 1):
        x0, x1 = sorted((q * e * 0.20, q * e * 0.64))
        x = (x0 + x1) / 2
        y = hood_y(f, (z0 + z1) / 2, x)
        tilt = math.degrees(math.atan2(f.size.belt - f.nose, f.len))
        m.box("trim", x0, y - 0.15, z0, x1, y + 0.14, z1, {"*": M.black, "up": M.slats((52, 54, 60), (12, 12, 14), 1.25, 0.75)}, rot=(-tilt, 0, 0), name="hood_vent")
        m.box("trim", x0 - 0.2, y - 0.1, z0 - 0.3, x1 + 0.2, y + 0.42, z0 + 0.2, CARBON, rot=(-tilt, 0, 0), pivot=(x, y, (z0 + z1) / 2), name="hood_vent")
    pins(m, f, a, e)


def pins(m, f, a, e):
    for q in (-1, 1):
        z = a + 1.0
        y = hood_y(f, z, e * 0.8)
        P.tube(m, "trim", (q * e * 0.8, y - 0.1, z), (q * e * 0.8, y + 0.2, z), 0.6, M.chrome, 8, "hood_pin", "pin")
        m.box("trim", q * e * 0.8 - 0.1, y + 0.1, z - 0.35, q * e * 0.8 + 0.1, y + 0.6, z + 0.35, M.steel, name="hood_pin", share="pinclip")


def hood_louvered(m, f):
    """Rows and rows of pressed louvres, and leather straps."""
    a, c, e = lid(m, f)
    n = max(3, int((c - a - 2.0) / 1.0))
    for q in (-1, 1):
        for i in range(n):
            z = a + 1.4 + i * (c - a - 2.4) / (n - 1)
            for x in (0.22, 0.55):
                xx = q * e * x
                m.box("body", xx - e * 0.13, hood_y(f, z, xx) - 0.2, z - 0.3, xx + e * 0.13, hood_y(f, z, xx) + 0.24, z + 0.22, {"*": M.paint_edged, "south": M.void}, rot=(9, 0, 0), name="louvre", share="louvre")
        z = a + (c - a) * 0.5
        m.box("trim", q * (e - 0.6) - 0.5, hood_y(f, z, e - 0.6) - 1.6, z - 0.5, q * (e - 0.6) + 0.9, hood_y(f, z, e - 0.6) + 0.25, z + 0.5, M.leather((104, 62, 34)), name="hood_strap")
        m.box("trim", q * (e - 0.6) - 0.3, hood_y(f, z, e - 0.6) + 0.1, z - 0.3, q * (e - 0.6) + 0.3, hood_y(f, z, e - 0.6) + 0.4, z + 0.3, M.gold, name="buckle")


def hole_of(f):
    """Where a cut-out hood is open: over the engine, wherever a frame puts it."""
    room = f.len - 3.4
    zc = -max(5.6, min(room / 2 + 0.6, 9.4))
    return max(-f.len + f.join + 0.6, zc - 5.0), min(-1.0, zc + 3.6), f.size.W * 0.30


def hood_cutout(m, f):
    """Open in the middle, for what won't fit under a hood."""
    z0, z1, w = hole_of(f)
    a, c, e = lid(m, f, cut=lambda F: (np.abs(F.x) > w) | (F.z < z0) | (F.z > z1))
    for q in (-1, 1):
        m.rod("trim", (q * w, hood_y(f, z0, w), z0), (q * w, hood_y(f, z1, w), z1), (0.35, 0.3), M.chrome, "hood_edge")
    for z in (z0, z1):
        m.box("trim", -w - 0.3, hood_y(f, z) - 0.45, z - 0.3, w + 0.3, hood_y(f, z) + 0.2, z + 0.3, M.chrome, name="hood_edge")
    pins(m, f, a, e)


def hood_carbon(m, f):
    a, c, e = lid(m, f, CARBON, "trim")
    lump(m, f, a + (c - a) * 0.35, c - 0.3, e * 0.34, e * 0.30, 0.75, 0.2, CARBON, "trim", front=HOLE)
    pins(m, f, a, e)


# ---------------------------------------------------------------- fenders: the sides, from the front end to the cowl; and what goes round the back wheels

def side(m, f, cut=True, mat=None, step=12.0):
    s = f.size
    z0 = -f.len + f.join
    if f.open:  # its wheels are out past them
        b = Body(m, [D.line(s, z, deck=f.deck(z)) for z in (z0, 0.0)])
        b.skin(bands=(0, 1, 2, 3), step=step)
        return b
    zs = [z0, -f.axle - f.R, -f.axle + f.R, 0.0]
    b = Body(m, [D.line(s, z, deck=f.deck(z)) for z in sorted({round(z, 2) for z in zs if z0 - 1e-6 <= z <= 0})], [(wheel_y(f), -f.axle, f.R)] if cut else ())
    b.skin(bands=(0, 1, 2, 3), step=step)
    P.well(m, s.W - 5.4, s.W - 0.3, wheel_y(f), -f.axle, f.R + 0.1, low=s.sill + 0.4 if s.heavy else None)
    # the inner fender's top edge, that the hood closes on
    return b


def wheel_y(f):
    return f.size.r


def seams(m, f):
    s = f.size
    side_seams(m, [[(-0.1, s.sill), (-0.1, s.belt)]], faint=[[(-f.len + f.join, f.deck(-f.len + f.join) - 2.2), (-0.2, s.belt - 2.4)]])


def hugger(m, r, mat=None, bone="body"):
    """The back "fender" of a car with one back wheel: a guard behind it, under the tail."""
    m.bend = None  # it goes with the wheel
    y, z, R, h = r.size.r, r.axle, r.R + 0.9, 2.9
    for i in range(6):
        t0, t1 = (math.radians(28 + 78 * (i + k) / 6) for k in (0, 1))
        at = lambda t, x, rr: (x, y + rr * math.cos(t), z + rr * math.sin(t))
        way = (0, math.cos((t0 + t1) / 2), math.sin((t0 + t1) / 2))
        m.panel(bone, [at(t0, -h, R), at(t1, -h, R), at(t1, h, R), at(t0, h, R)], mat or M.paint, out=way, name="hugger")
        for q in (-1, 1):
            m.panel(bone, [at(t0, q * h, R), at(t1, q * h, R), at(t1, q * h, R - 0.9), at(t0, q * h, R - 0.9)], mat or M.paint, out=(q, 0, 0), name="hugger")
    for q in (-1, 1):
        m.rod("trim", (q * (h + 0.1), y, z), at_(y, z, R - 0.4, 96, q * (h + 0.1)), 0.2, M.steel, "fender_stay")


def at_(y, z, r, deg, x):
    t = math.radians(deg)
    return x, y + r * math.cos(t), z + r * math.sin(t)


def arch(m, z, R, y, x, thick, half, mat=None, bone="body", out=0.0, arc=196):
    P.flare(m, x, y, z, R, thick, half, 11, arc, mat, bone, out)


def fenders_smooth(m, f):
    b = side(m, f)
    seams(m, f)
    arch(m, -f.axle, f.R, wheel_y(f), f.size.W - 0.3, 0.45, 0.45)
    z = -max(1.6, (f.axle - f.R) * 0.5)
    b.patch("lights", z - 0.8, z + 0.6, f.deck(z) - 3.6, f.deck(z) - 3.0, M.amber_plain, 0.16, name="side_repeater", signal=1)


def rear_smooth(m, r):
    arch(m, r.axle, r.R, r.size.r, r.size.W - 0.3, 0.45, 0.45)


def fenders_flared(m, f):
    side(m, f)
    seams(m, f)
    arch(m, -f.axle, f.R, wheel_y(f), f.size.W, 1.0, 0.9)
    arch(m, -f.axle, f.R + 0.8, wheel_y(f), f.size.W - 0.4, 0.7, 0.7)


def rear_flared(m, r):
    arch(m, r.axle, r.R, r.size.r, r.size.W, 1.0, 0.9)
    arch(m, r.axle, r.R + 0.8, r.size.r, r.size.W - 0.4, 0.7, 0.7)


def rivets(m, z, R, y, x, n=9, arc=170):
    for q in (-1, 1):
        for i in range(n):
            t = math.radians(-arc / 2 + arc * i / (n - 1))
            cy, cz = y + (R + 1.05) * math.cos(t), z + (R + 1.05) * math.sin(t)
            m.box("trim", q * x - 0.15, cy - 0.2, cz - 0.2, q * x + 0.15, cy + 0.2, cz + 0.2, M.steel, name="rivet", share="rivet")


def fenders_wide(m, f):
    """Bolt-on wide arches."""
    side(m, f)
    seams(m, f)
    arch(m, -f.axle, f.R, wheel_y(f), f.size.W + 0.5, 1.6, 1.1)
    rivets(m, -f.axle, f.R, wheel_y(f), f.size.W + 1.6)


def rear_wide(m, r):
    arch(m, r.axle, r.R, r.size.r, r.size.W + 0.5, 1.6, 1.1)
    rivets(m, r.axle, r.R, r.size.r, r.size.W + 1.6)


def fenders_vented(m, f):
    """Louvred over the wheel, with an extractor behind it."""
    b = side(m, f)
    seams(m, f)
    s = f.size
    arch(m, -f.axle, f.R, wheel_y(f), s.W - 0.1, 0.7, 0.6)
    for q in (-1, 1):
        for i in range(4):
            z = -f.axle - 2.4 + i * 1.6
            if -f.len + f.join + 0.4 < z < -1.2:
                m.box("trim", q * (s.W - 1.3) - 0.9, f.deck(z) - 0.35, z - 0.35, q * (s.W - 1.3) + 0.5, f.deck(z) + 0.2, z + 0.3, M.black, rot=(12, 0, 0), name="fender_louvre", share="flouvre")
    z1 = -f.axle + f.R + 0.5
    if z1 < -1.4:
        b.patch("trim", z1, -0.8, s.sill + 2.4, f.deck(-1) - 2.4, M.slats((52, 54, 60), (10, 10, 12), 1.0, 0.4), 0.18, name="fender_vent")
    else:
        b.patch("trim", -1.6, -0.5, f.deck(-1) - 4.0, f.deck(-1) - 1.6, M.slats((52, 54, 60), (10, 10, 12), 1.0, 0.4), 0.18, name="fender_vent")


def rear_vented(m, r):
    s = r.size
    arch(m, r.axle, r.R, s.r, s.W - 0.1, 0.7, 0.6)


def pontoon(m, z, R, y, W, s, back):
    """A round, separate fender standing out over the wheel, with its tail running back (or forward, for `back` -1)."""
    for q in (-1, 1):
        for i in range(8):
            t0, t1 = (math.radians(-84 + 168 * (i + k) / 8) for k in (0, 1))
            r0 = R + 0.9
            at = lambda t, x, r: (q * x, y + r * math.cos(t), z + r * math.sin(t))
            m.panel("body", [at(t0, W - 0.8, r0 + 0.5), at(t1, W - 0.8, r0 + 0.5), at(t1, W + 1.9, r0), at(t0, W + 1.9, r0)], M.paint, out=(q * 0.2, math.cos((t0 + t1) / 2), math.sin((t0 + t1) / 2)), name="pontoon")
            m.panel("body", [at(t0, W + 1.9, r0), at(t1, W + 1.9, r0), at(t1, W + 2.3, R - 0.1), at(t0, W + 2.3, R - 0.1)], M.paint, out=(q, 0, 0), name="pontoon")
    P.well(m, W - 0.6, W + 2.0, y, z, R + 0.2, wall=False)


def fenders_pontoon(m, f):
    side(m, f)
    pontoon(m, -f.axle, f.R, wheel_y(f), f.size.W, f.size, 1)


def rear_pontoon(m, r):
    pontoon(m, r.axle, r.R, r.size.r, r.size.W, r.size, -1)


def cycle(m, z, r, y, track, tread, mat=None):
    """A narrow guard that follows the wheel."""
    R = r + 0.9
    for q in (-1, 1):
        x = q * track
        for i in range(7):
            t0, t1 = (math.radians(-70 + 150 * (i + k) / 7) for k in (0, 1))
            at = lambda t, dx, rr: (x + dx, y + rr * math.cos(t), z + rr * math.sin(t))
            h = tread / 2 + 0.35
            m.panel("body", [at(t0, -h, R), at(t1, -h, R), at(t1, h, R), at(t0, h, R)], M.paint, out=(0, math.cos((t0 + t1) / 2), math.sin((t0 + t1) / 2)), name="cycle_fender")
            for d in (-1, 1):
                m.panel("body", [at(t0, d * h, R), at(t1, d * h, R), at(t1, d * h, R - 0.5), at(t0, d * h, R - 0.5)], M.paint, out=(d, 0, 0), name="cycle_fender")
        m.rod("trim", (x - q * (tread / 2 + 0.2), y, z), (x - q * (tread / 2 + 0.2), y + R, z), 0.2, M.steel, "fender_stay")


def fenders_cycle(m, f):
    """No sides at all: just a guard over each wheel, and the engine in the open."""
    s = f.size
    cycle(m, -f.axle, 5 if not s.tall else s.r + 0.6, wheel_y(f), s.track, s.tread)
    z0 = -f.len + f.join
    for q in (-1, 1):  # a slim rail for the hood to rest on
        m.rod("trim", (q * (s.W - 1.5), f.deck(z0) - 0.5, z0), (q * (s.W - 1.5), s.belt - 0.5, 0), 0.35, M.chrome, "hood_rail", square=False)


def rear_cycle(m, r):
    s = r.size
    arch(m, r.axle, r.R, s.r, s.W - 0.3, 0.3, 0.35, M.chrome, "trim")


def rear_cycle_open(m, r):
    """The same guard the front ones have, over wheels out in the open."""
    cycle(m, r.axle, r.R - 1.1, r.size.r, r.size.track, D.TREAD[7])


def cladding(m, z, R, y, x):
    plastic = M.flat((46, 47, 51), 0.09)
    arch(m, z, R, y, x + 0.3, 1.5, 0.75, plastic, "trim", arc=200)


def fenders_clad(m, f):
    """Tough plastic round the arches and along the bottom."""
    b = side(m, f)
    seams(m, f)
    s = f.size
    cladding(m, -f.axle, f.R, wheel_y(f), s.W)
    z = -f.axle + f.R + 0.2
    if z < -0.8:
        b.patch("trim", z, 0, s.sill, s.sill + 2.8, M.flat((46, 47, 51), 0.09), 0.3, name="cladding")


def rear_clad(m, r):
    cladding(m, r.axle, r.R, r.size.r, r.size.W)


PARTS = {k: ("front", v) for k, v in dict(globals()).items() if k.split("_")[0] in ("front", "grille", "lights", "hood", "fenders", "bumper") and callable(v) and k not in ("hood_y",)}


def behind(fn, single):
    """What a set of fenders has behind; on a car with one back wheel, a guard over that."""
    return lambda m, r: hugger(m, r, *single) if r.single else fn(m, r)


SINGLE = {"cycle": (M.chrome, "trim"), "clad": (M.flat((46, 47, 51), 0.09), "trim")}
PARTS |= {"fenders_%s_rear" % k[5:]: ("rear", behind(v, SINGLE.get(k[5:], ()))) for k, v in dict(globals()).items() if k.startswith("rear_") and callable(v) and k != "rear_cycle_open"}
