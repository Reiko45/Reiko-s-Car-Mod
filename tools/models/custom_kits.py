"""Custom cars' widebody kits: four of them, each a set of fenders (front and back), bumpers and skirts that go together. The
wheels stand further out with them on (`wide` in partslist.py, the same as WIDE here), and the arches reach out over them.

  riveted   round over-fenders, bolted on, and a chin and diffuser on rods
  boxed     square blisters pressed into the panels, as touring cars wore
  attack    carbon, louvres, canards and a diffuser the size of a table
  trophy    a desert truck's: tall bulges, a skid plate, tube steps and marker lamps
"""
import math

import numpy as np

import custom_dims as D
import custom_front as F
import custom_rear as R
import mats as M
import parts as P
from custom_cabin import rocker
from custom_front import CARBON, HOLE, SATIN

WIDE = {"riveted": 1.5, "boxed": 1.2, "attack": 1.9, "trophy": 1.7}
STAY = M.brushed((196, 199, 206))


def at(y, z, r, deg):
    t = math.radians(deg)
    return y + r * math.cos(t), z + r * math.sin(t)


def bulge(m, z, R0, y, W, wide, top, reach=2.6, lip=0.9, lo=-92, hi=92, n=12, bone="body", mat=None, floor=None, gap=0.0):
    """A round fender standing `wide` out from the body over a wheel: from the body, `reach` past the arch, out to a lip round
    the wheel. `top(z)` is how high the body's shoulder is, which it runs into; `gap` opens the arch that much more."""
    mat = mat or M.paint
    xl = W + wide + 0.45

    def ring(deg):
        a, b, c = (at(y, z, R0 + k + gap, deg) for k in (reach, lip, -0.05))
        t = top(a[1])
        xa = W + 0.06
        if a[0] > t - 0.9:  # over the shoulder: it lies on the top of the wing
            xa, a = W - 0.75, (min(a[0], max(t + 0.18, b[0])), a[1])
        a, b, c = ((max(p[0], floor), p[1]) if floor is not None else p for p in (a, b, c))
        return (xa, *a), (xl - 0.1, *b), (xl, *c)
    for i in range(n):
        d0, d1 = lo + (hi - lo) * i / n, lo + (hi - lo) * (i + 1) / n
        p, q = ring(d0), ring(d1)
        ny, nz = math.cos(math.radians((d0 + d1) / 2)), math.sin(math.radians((d0 + d1) / 2))
        for s in (-1, 1):
            f = lambda v: (s * v[0], v[1], v[2])
            m.surface(bone, [f(p[0]), f(q[0]), f(q[1]), f(p[1])], mat, name="bulge", tol=0.3, out=(s * 0.9, ny * 0.8, nz * 0.8))
            m.surface(bone, [f(p[1]), f(q[1]), f(q[2]), f(p[2])], mat, name="bulge_lip", tol=0.3, out=(s, 0, 0))
    for d, side in ((lo, -1), (hi, 1)):  # its ends, down by the sill
        p = ring(d)
        for s in (-1, 1):
            m.panel(bone, [(s * v[0], v[1], v[2]) for v in p] + [(s * p[0][0], p[2][1], p[2][2])], mat, out=(0, -0.3, side), name="bulge_end")
    P.well(m, W - 0.6, xl - 0.05, y, z, R0 + 0.05 + gap, wall=False, arc=2 * hi)


def studs(m, z, r, y, x, n=9, arc=160, size=0.26, mat=None, top=99.0):
    """A row of bolt heads round an arch."""
    for q in (-1, 1):
        for i in range(n):
            yy, zz = at(y, z, r, -arc / 2 + arc * i / (n - 1))
            if yy < top:
                m.box("trim", q * x - 0.16, yy - size, zz - size, q * x + 0.16, yy + size, zz + size, mat or M.steel, name="stud", share="stud%s" % size)


def shoulder(f):
    return lambda z: f.deck(min(0.0, max(-f.len, z)))


def trunk(r):
    return lambda z: R.deck(r, z)


# ---------------------------------------------------------------- riveted

def fenders_riveted(m, f):
    """Round, bolted on over the panels, with every bolt showing."""
    F.side(m, f)
    F.seams(m, f)
    s, w = f.size, WIDE["riveted"]
    bulge(m, -f.axle, f.R, s.r, s.W, w, shoulder(f), floor=s.sill)
    studs(m, -f.axle, f.R + 2.0, s.r, s.W + 0.62, top=f.deck(-f.axle) - 1.4)


def rear_riveted(m, r):
    s, w = r.size, WIDE["riveted"]
    bulge(m, r.axle, r.R, s.r, s.W, w, trunk(r), floor=s.sill)
    studs(m, r.axle, r.R + 2.0, s.r, s.W + 0.62, top=R.deck(r, r.axle) - 1.4)


def bumper_front_riveted(m, f):
    """A smooth face over a wide chin on rods."""
    s, z, w = f.size, -f.len, WIDE["riveted"]
    y0, y1 = s.sill - 0.2, f.lo - 0.2
    F.wrap(m, f, y0, y1, 0.8, M.paint)
    m.box("trim", -s.W * 0.40, y0 + 0.6, z - 0.95, s.W * 0.40, y0 + 2.0, z - 0.5, {"*": M.black, "north": M.mesh((12, 12, 14), (52, 54, 60), 1.0)}, name="intake")
    for q in (-1, 1):
        a, c = sorted((q * s.W * 0.52, q * s.W * 0.76))
        m.box("trim", a, y0 + 0.6, z - 0.92, c, y1 - 0.5, z - 0.5, {"*": SATIN, "north": HOLE}, name="brake_duct")
        P.tube(m, "trim", ((a + c) / 2, y0 + 1.7, z - 1.05), ((a + c) / 2, y0 + 1.7, z - 0.6), 0.72, M.chrome, 10, "fog_lamp", "fog")
        P.roundel(m, "lights", ((a + c) / 2, y0 + 1.7, z - 1.1), 2, -1, 0.58, M.lens((255, 240, 190)), "fog_lamp")
        m.rod("trim", (q * s.W * 0.46, y0 + 0.1, z - 2.0), (q * s.W * 0.44, y1 - 0.2, z - 0.7), 0.13, STAY, "chin_stay")
        m.rod("trim", (q * s.W * 0.84, y0 + 0.1, z - 0.9), (q * s.W * 0.80, y1 - 0.4, z - 0.4), 0.13, STAY, "chin_stay")
        # the corner runs out to meet the fender
        zf = -f.axle - f.R - 0.6
        m.panel("body", [(q * (s.W + 0.2), y0, z + 1.0), (q * (s.W + 0.2), y1, z + 1.0), (q * (s.W + w + 0.3), y1 - 0.6, zf), (q * (s.W + w + 0.3), y0, zf)], M.paint, out=(q, 0, -1), name="bumper")
    F.wrap(m, f, y0 - 0.4, y0, 2.3, M.black, "trim", "chin", back=3.4)
    P.plate(m, 0, y1 - 1.2, z - 1.25)


def ends(m, c, y0, y1, x):
    """The three-cornered ends of a skirt that leans out."""
    w = c.size.W + 0.05
    for q in (-1, 1):
        for z, d in ((0.0, -1), (c.len, 1)):
            m.panel("body", [(q * w, y0, z), (q * w, y1, z), (q * x, y0, z)], M.paint, out=(0, 0, d), name="skirt")


def skirts_riveted(m, c):
    """A flat blade out to the arches' width, bolted along its top."""
    rocker(m, c)
    s, w = c.size, WIDE["riveted"]
    y = s.sill
    for q in (-1, 1):
        m.panel("body", [(q * (s.W + 0.05), y + 1.9, 0), (q * (s.W + 0.05), y + 1.9, c.len), (q * (s.W + w * 0.7), y + 0.2, c.len), (q * (s.W + w * 0.7), y + 0.2, 0)], M.paint, out=(q, 1, 0), name="skirt")
        for i in range(max(3, round(c.len / 4))):
            zz = 1.4 + (c.len - 2.8) * i / (max(3, round(c.len / 4)) - 1)
            m.box("trim", q * (s.W + 0.28) - 0.18, y + 1.3, zz - 0.24, q * (s.W + 0.28) + 0.18, y + 1.75, zz + 0.24, M.steel, name="stud", share="skstud")
        for zz in (3.0, c.len - 3.0):
            m.rod("trim", (q * (s.W + w), y - 0.3, zz), (q * (s.W + 0.2), y + 1.4, zz + (1.2 if zz < 5 else -1.2)), 0.12, STAY, "skirt_stay")
    ends(m, c, y + 0.2, y + 1.9, s.W + w * 0.7)
    m.pair("trim", s.W - 0.8, y - 0.5, 0, s.W + w + 0.5, y - 0.1, c.len, M.black, name="skirt_blade", split=14)
    m.pair("body", s.W - 0.6, y - 0.2, 0, s.W + w * 0.7, y + 0.25, c.len, M.paint_edged, name="skirt", split=14)
    m.pair("trim", s.W + w + 0.1, y - 0.45, c.len - 3.6, s.W + w + 0.4, y + 1.7, c.len - 0.4, M.black, name="skirt_fin")


def widen(m, r, y0, y1, w, mat=None):
    """The back bumper's sides, out to meet wide fenders."""
    s, z = r.size, r.len
    zf = min(z - 1.2, r.axle + r.R + 0.5)
    for q in (-1, 1):
        m.panel("body", [(q * (s.W + 0.2), y0, z - 0.8), (q * (s.W + 0.2), y1, z - 0.8), (q * (s.W + w + 0.3), y1 - 0.4, zf), (q * (s.W + w + 0.3), y0, zf)], mat or M.paint, out=(q, 0, 1), name="bumper")


def fins(m, xs, y0, y1, za, zb, mat=None):
    for x in xs:
        m.panel("trim", [(x, y0, za), (x, y0, zb), (x, y1, zb - 0.5), (x, y1, za + 1.4)], mat or M.plastic, out=(1, 0, 0), name="diffuser_fin", back=mat or M.plastic)


def bumper_rear_riveted(m, r):
    """Cut away over a flat black diffuser on rods."""
    s, z, w = r.size, r.len, WIDE["riveted"]
    y0, y1 = s.sill + 1.0, s.sill + 3.9
    R.wrap(m, r, y0, y1, 0.8, M.paint)
    if not r.single:
        widen(m, r, y0, y1, w)
    m.panel("trim", [(-s.W * 0.80, s.sill - 0.4, z - 3.6), (s.W * 0.80, s.sill - 0.4, z - 3.6), (s.W * 0.80, y0 + 0.3, z + 1.7), (-s.W * 0.80, y0 + 0.3, z + 1.7)], M.black, out=(0, -0.6, 1), name="diffuser")
    fins(m, [q * s.W * k for q in (-1, 1) for k in (0.24, 0.50, 0.78)], s.sill - 0.7, y0 + 0.5, z - 2.8, z + 1.9)
    for q in (-1, 1):
        m.rod("trim", (q * s.W * 0.37, y0 + 0.2, z + 1.5), (q * s.W * 0.37, y1 - 0.5, z + 0.9), 0.13, STAY, "diffuser_stay")
        a, c = R.span(q, s.W * 0.62, s.W * 0.80)
        m.box("lights", a, y1 - 1.3, z + 0.5, c, y1 - 0.7, z + 0.95, M.red, name="reflector")
    P.plate(m, 1, y1 - 1.5, z + 1.15)


# ---------------------------------------------------------------- boxed

def box_flare(m, z, R0, y, W, wide, top, sill):
    """A square blister: a flat face with the wheel cut out of it, and a bevel all round back to the panel."""
    xl, b = W + wide + 0.35, 1.5
    t = min(top(z - 3), top(z + 3))
    y1 = min(y + R0 + 1.2, t - 0.1)
    L, k = R0 + 1.3, 2.6
    face = [(z - L, sill), (z - L, y1 - k), (z - L + k, y1), (z + L - k, y1), (z + L, y1 - k), (z + L, sill)]
    outer = [(z - L - b, sill), (z - L - b, y1 - k + 0.8), (z - L + k - 0.8, min(y1 + b, t)), (z + L - k + 0.8, min(y1 + b, t)), (z + L + b, y1 - k + 0.8), (z + L + b, sill)]
    cut = lambda F: np.hypot(F.y - y, F.z - z) >= R0
    for q in (-1, 1):
        m.panel("body", [(q * xl, b_, a) for a, b_ in face], M.paint, out=(q, 0, 0), cut=cut, name="blister")
        for (p0, p1), (o0, o1) in zip(zip(face, face[1:]), zip(outer, outer[1:])):
            over = o0[1] > t - 0.9 and o1[1] > t - 0.9
            x = W - 0.7 if over else W + 0.05
            x0, x1 = (W - 0.4 if o[1] > t - 1.2 else W + 0.05 for o in (o0, o1))
            m.surface("body", [(q * xl, p0[1], p0[0]), (q * xl, p1[1], p1[0]), (q * (x if over else x1), o1[1], o1[0]), (q * (x if over else x0), o0[1], o0[0])], M.paint, name="blister",
                      tol=0.3, out=(q * 0.6, (p0[1] + p1[1]) / 2 - y, (p0[0] + p1[0]) / 2 - z))
    P.flare(m, xl - 0.12, y, z, R0, 0.35, 0.3, 12, 186)
    P.well(m, W - 0.6, xl - 0.05, y, z, R0 + 0.05, wall=False, arc=184)


def fenders_boxed(m, f):
    """Square-shouldered blisters, with a crease running out of each."""
    s, w = f.size, WIDE["boxed"]
    b = F.side(m, f)
    F.seams(m, f)
    box_flare(m, -f.axle, f.R, s.r, s.W, w, shoulder(f), s.sill)
    z = -max(1.2, (f.axle - f.R - 2.4) * 0.5)
    if f.axle - f.R > 4.5:
        b.patch("trim", z - 1.1, z + 0.9, s.mid - 0.6, s.mid + 1.2, M.slats((58, 60, 65), (12, 12, 14), 0.75, 0.3), 0.14, name="side_vent")


def rear_boxed(m, r):
    s = r.size
    box_flare(m, r.axle, r.R, s.r, s.W, WIDE["boxed"], trunk(r), s.sill)


def bumper_front_boxed(m, f):
    """Square, deep and stepped, with a rubber strip and driving lamps let into it."""
    s, z, w = f.size, -f.len, WIDE["boxed"]
    y0, y1 = s.sill - 0.6, f.lo - 0.2
    F.wrap(m, f, y0 + 1.9, y1, 1.2, M.paint)
    F.wrap(m, f, y0, y0 + 1.9, 0.9, M.paint, name="air_dam")
    F.wrap(m, f, y0 + 1.75, y0 + 2.05, 1.45, M.black, "trim", "bumper_strip")
    F.wrap(m, f, y0 - 0.3, y0, 1.7, M.black, "trim", "chin", back=2.4)
    for k in (-1, 0, 1):
        m.box("trim", k * s.W * 0.34 - s.W * 0.145, y0 + 0.35, z - 1.05, k * s.W * 0.34 + s.W * 0.145, y0 + 1.5, z - 0.6, {"*": M.black, "north": M.slats((44, 46, 51), (10, 10, 12), 0.75, 0.3)}, name="intake")
    for q in (-1, 1):
        a, c = sorted((q * s.W * 0.56, q * s.W * 0.76))
        m.box("trim", a - 0.1, y0 + 0.3, z - 1.02, c + 0.1, y0 + 1.6, z - 0.6, M.black, name="fog_lamp")
        m.box("lights", a, y0 + 0.4, z - 1.15, c, y0 + 1.5, z - 0.9, M.lens((250, 232, 150), ribs=0.5), name="fog_lamp")
        zf = -f.axle - f.R - 1.4
        if zf > z + 1.2:
            m.panel("body", [(q * (s.W + 0.2), y0, z + 1.0), (q * (s.W + 0.2), y1, z + 1.0), (q * (s.W + w), y1, zf), (q * (s.W + w), y0, zf)], M.paint, out=(q, 0, -1), name="bumper")
    P.plate(m, 0, y0 + 2.9 if y1 - y0 > 4.2 else y1 - 1.0, z - 1.65)


def skirts_boxed(m, c):
    """A square sill, stepped out flush with the blisters."""
    rocker(m, c)
    s, w = c.size, WIDE["boxed"]
    y = s.sill
    m.pair("body", s.W - 0.6, y - 0.5, 0, s.W + w + 0.1, y + 1.5, c.len, M.paint_edged, name="skirt", split=14)
    for q in (-1, 1):
        m.panel("body", [(q * (s.W + 0.05), y + 2.3, 0), (q * (s.W + 0.05), y + 2.3, c.len), (q * (s.W + w + 0.1), y + 1.45, c.len), (q * (s.W + w + 0.1), y + 1.45, 0)], M.paint, out=(q * 0.6, 1, 0), name="skirt")
    ends(m, c, y + 1.45, y + 2.3, s.W + w + 0.1)
    m.pair("trim", s.W + w, y + 0.35, 0.6, s.W + w + 0.24, y + 0.75, c.len - 0.6, M.black, name="skirt_strip", split=14)
    m.pair("trim", s.W - 0.6, y - 0.75, 0, s.W + w - 0.2, y - 0.45, c.len, M.black, name="skirt_edge", split=14)


def bumper_rear_boxed(m, r):
    """Square, with a rubber strip and a slot for the exhaust."""
    s, z, w = r.size, r.len, WIDE["boxed"]
    y0, y1 = s.sill - 0.2, s.sill + 4.1
    R.wrap(m, r, y0 + 1.7, y1, 1.2, M.paint)
    R.wrap(m, r, y0, y0 + 1.7, 0.9, M.paint, name="valance")
    R.wrap(m, r, y0 + 1.55, y0 + 1.85, 1.45, M.black, "trim", "bumper_strip")
    m.box("trim", -s.W * 0.56, y0 - 0.1, z + 0.5, s.W * 0.56, y0 + 1.1, z + 1.02, {"*": M.black, "south": M.slats((40, 42, 47), (12, 12, 14), 1.5, 0.3, vertical=True)}, name="exhaust_slot")
    if not r.single:
        widen(m, r, y0, y1, w)
    for q in (-1, 1):
        a, c = R.span(q, s.W * 0.60, s.W * 0.80)
        m.box("lights", a, y0 + 0.5, z + 0.6, c, y0 + 1.1, z + 1.05, M.red, name="reflector")
    P.plate(m, 1, y1 - 1.2, z + 1.65)


# ---------------------------------------------------------------- attack

def louvres(m, z, y, x0, x1, n, step=0.95):
    for q in (-1, 1):
        a, c = sorted((q * x0, q * x1))
        for i in range(n):
            zz = z + (i - (n - 1) / 2) * step
            m.box("trim", a, y(zz) - 0.3, zz - 0.36, c, y(zz) + 0.22, zz + 0.3, CARBON, rot=(16, 0, 0), name="louvre", share="klouvre")


def fenders_attack(m, f):
    """Louvred over the wheel, and open behind it to let the air out."""
    s, w = f.size, WIDE["attack"]
    F.side(m, f)
    F.seams(m, f)
    z = -f.axle
    bulge(m, z, f.R, s.r, s.W, w, shoulder(f), reach=2.2, lip=0.7, lo=-92, hi=52, floor=s.sill)
    P.flare(m, s.W + w + 0.3, s.r, z, f.R, 0.4, 0.25, 12, 150, CARBON, "trim")
    top = lambda zz: max(f.deck(zz), s.r + f.R + 0.6) + 0.15
    high = f.deck(z) > s.r + f.R + 2.4  # the wing stands well above the wheel: they're in its top, not the fender's
    louvres(m, z, top, s.W - 2.8 if high else s.W - 1.6, s.W - 0.5 if high else s.W + w - 0.1, 5)
    zb = min(z + f.R + 2.4, -0.1)
    for q in (-1, 1):  # the vane behind, standing clear of the panel
        a, b = at(s.r, z, f.R + 0.7, 52), (s.sill + 0.4, zb)
        m.panel("trim", [(q * (s.W + w + 0.4), a[0], a[1]), (q * (s.W + w + 0.4), s.sill, min(z + f.R + 0.8, zb)), (q * (s.W + 0.7), s.sill, zb), (q * (s.W + 0.4), a[0], min(a[1] + 1.4, zb))], CARBON, out=(q, 0, 0.3), back=CARBON, name="fender_vane")
        for k in (0.3, 0.6, 0.9):
            yy = s.sill + (a[0] - s.sill) * k
            m.rod("trim", (q * (s.W + 0.1), yy, zb - 0.3), (q * (s.W + w * 0.8), yy, z + f.R + 0.6), (0.12, 0.3), M.black, "vane_strut")


def rear_attack(m, r):
    s, w = r.size, WIDE["attack"]
    bulge(m, r.axle, r.R, s.r, s.W, w, trunk(r), reach=2.6, lip=0.7, floor=s.sill)
    P.flare(m, s.W + w + 0.3, s.r, r.axle, r.R, 0.4, 0.25, 12, 170, CARBON, "trim")
    for q in (-1, 1):  # an intake in its leading edge
        y, z = at(s.r, r.axle, r.R + 1.4, -58)
        m.box("trim", q * (s.W + w * 0.55) - w * 0.42, y - 1.5, z - 0.6, q * (s.W + w * 0.55) + w * 0.42, y + 1.0, z + 0.5, {"*": CARBON, "north": HOLE}, rot=(-24, 0, 0), name="brake_intake")


def bumper_front_attack(m, f):
    """All opening, with two canards a side and a splitter you could serve tea on."""
    s, z, w = f.size, -f.len, WIDE["attack"]
    y0, y1 = s.sill - 0.5, f.lo - 0.2
    F.wrap(m, f, y1 - 1.1, y1, 0.9, M.paint)
    F.wrap(m, f, y0 + 0.3, y1 - 1.0, 0.45, CARBON, "trim")
    m.box("trim", -s.W * 0.50, y0 + 0.6, z - 0.75, s.W * 0.50, y1 - 1.2, z - 0.3, {"*": M.black, "north": M.mesh((10, 10, 12), (58, 60, 66), 1.0)}, name="intake")
    for q in (-1, 1):
        m.box("body", q * s.W * 0.54 - 0.35, y0 + 0.2, z - 1.0, q * s.W * 0.54 + 0.35, y1 - 0.9, z - 0.3, M.paint_edged, name="duct_post")
        a, c = sorted((q * s.W * 0.60, q * s.W * 0.78))
        m.box("trim", a, y0 + 0.7, z - 0.7, c, y1 - 1.3, z - 0.3, HOLE, name="brake_duct")
        zf = -f.axle - f.R - 0.4
        for k, y in ((0, y0 + 1.5), (1, y1 - 0.5)):  # canards
            pts = [(q * (s.W * 0.80), y - 0.7, z - 0.7), (q * (s.W + w + 0.6), y - 0.1, z + 0.6), (q * (s.W + w + 0.6), y + 1.0, max(z + 1.8, zf - 0.2)), (q * (s.W + 0.1), y + 1.0, max(z + 1.8, zf - 0.2))]
            m.panel("trim", pts, CARBON, out=(0, 1, -0.2), back=CARBON, name="canard")
            for i in range(3):  # (a slanted edge is stepped: a round one over it isn't)
                m.rod("trim", pts[i], pts[i + 1], 0.13, CARBON, "canard_edge")
        end = [(q * (s.W + w + 0.9), y0 - 0.5, z - 2.2), (q * (s.W + w + 0.9), y0 - 0.5, z + 2.6), (q * (s.W + w + 0.9), y0 + 1.7, z + 2.6), (q * (s.W + w + 0.9), y0 + 0.7, z - 1.4)]
        m.panel("trim", end, CARBON, out=(q, 0, 0), back=CARBON, name="splitter_end")
        for i in (2, 3):
            m.rod("trim", end[i], end[(i + 1) % 4], 0.13, CARBON, "splitter_edge")
        for x in (0.30, 0.66):
            m.rod("trim", (q * s.W * x, y0 - 0.2, z - 2.6), (q * s.W * x, y1 - 0.8, z - 0.8), 0.13, STAY, "splitter_stay")
    m.box("trim", -(s.W + w + 1.0), y0 - 0.6, z - 2.9, s.W + w + 1.0, y0 - 0.2, z + 3.0, CARBON, name="splitter", split=15)
    m.box("trim", s.W * 0.40 - 0.4, y0 + 0.2, z - 1.6, s.W * 0.40 + 0.4, y0 + 0.5, z - 0.4, M.flat((216, 36, 34), 0.04), name="tow_strap")
    m.box("trim", s.W * 0.40 - 0.4, y0 - 0.6, z - 3.1, s.W * 0.40 + 0.4, y0 + 0.5, z - 2.9, M.flat((216, 36, 34), 0.04), name="tow_strap")
    P.plate(m, 0, y1 - 1.7, z - 1.15)


def skirts_attack(m, c):
    """A carbon floor's edge, with vanes standing on it."""
    rocker(m, c)
    s, w = c.size, WIDE["attack"]
    y = s.sill
    m.pair("trim", s.W - 1.0, y - 0.7, 0, s.W + w + 1.0, y - 0.3, c.len, CARBON, name="skirt_floor", split=14)
    m.pair("body", s.W - 0.6, y - 0.3, 0, s.W + 0.5, y + 1.5, c.len, M.paint_edged, name="skirt", split=14)
    n = max(2, round(c.len / 9))
    for q in (-1, 1):
        for i in range(n):
            z = 2.0 + (c.len - 6.0) * i / (n - 1)
            m.panel("trim", [(q * (s.W + 0.5), y - 0.3, z), (q * (s.W + w + 0.9), y - 0.3, z + 1.8), (q * (s.W + w + 0.9), y + 1.1, z + 2.4), (q * (s.W + 0.5), y + 1.5, z + 0.8)], CARBON, out=(0, 0, -1), back=CARBON, name="skirt_vane")
        m.panel("trim", [(q * (s.W + w + 0.95), y - 0.6, c.len - 5.0), (q * (s.W + w + 0.95), y - 0.6, c.len - 0.2), (q * (s.W + w + 0.95), y + 2.6, c.len - 0.2), (q * (s.W + w + 0.95), y + 1.8, c.len - 1.6)], CARBON, out=(q, 0, 0), back=CARBON, name="skirt_fin")


def bumper_rear_attack(m, r):
    """What's left of one, over a diffuser on stilts."""
    s, z, w = r.size, r.len, WIDE["attack"]
    y0, y1 = s.sill + 2.2, s.sill + 4.0
    R.wrap(m, r, y0, y1, 0.8, M.paint)
    W = s.W + (0 if r.single else w)
    if not r.single:
        widen(m, r, y0, y1, w)
    for q in (-1, 1):  # the crash bar, in plain sight
        m.box("trim", q * s.W * 0.42 - 0.5, s.sill + 0.9, z - 1.0, q * s.W * 0.42 + 0.5, s.sill + 2.0, z + 0.8, STAY, name="crash_bar")
    m.box("trim", -s.W * 0.7, s.sill + 0.9, z + 0.4, s.W * 0.7, s.sill + 1.9, z + 0.9, STAY, name="crash_bar", split=15)
    m.panel("trim", [(-W, s.sill - 1.0, z - 4.2), (W, s.sill - 1.0, z - 4.2), (W, s.sill + 0.7, z + 3.0), (-W, s.sill + 0.7, z + 3.0)], CARBON, out=(0, 1, -0.2), back=CARBON, name="diffuser")
    fins(m, [q * W * k for q in (-1, 1) for k in (0.20, 0.45, 0.70)], s.sill - 1.2, s.sill + 1.0, z - 3.4, z + 3.0, CARBON)
    for q in (-1, 1):
        m.panel("trim", [(q * W, s.sill - 1.2, z - 3.8), (q * W, s.sill - 1.2, z + 3.1), (q * W, s.sill + 2.2, z + 3.1), (q * W, s.sill + 1.6, z - 1.0)], CARBON, out=(q, 0, 0), back=CARBON, name="diffuser_end")
        m.rod("trim", (q * W * 0.58, s.sill + 0.7, z + 2.6), (q * W * 0.55, y0 + 0.5, z + 0.8), 0.13, STAY, "diffuser_stay")
    m.box("lights", -0.9, s.sill + 1.0, z + 0.8, 0.9, s.sill + 1.8, z + 1.15, M.glow_red, name="rain_light")
    m.box("trim", -s.W * 0.52 - 0.4, y0 - 0.9, z + 0.8, -s.W * 0.52 + 0.4, y0 + 0.2, z + 1.5, M.flat((216, 36, 34), 0.04), name="tow_strap")
    P.plate(m, 1, y1 - 0.2, z + 1.15, h=2.6)


# ---------------------------------------------------------------- trophy

def markers(m, z, y, x, n=3):
    """Little amber lamps along the top of a fender."""
    for q in (-1, 1):
        for i in range(n):
            zz = z + (i - (n - 1) / 2) * 1.7
            m.box("trim", q * x - 0.5, y - 0.2, zz - 0.5, q * x + 0.5, y + 0.2, zz + 0.5, M.black, name="marker_foot", share="mfoot")
            m.box("lights", q * x - 0.35, y + 0.1, zz - 0.35, q * x + 0.35, y + 0.6, zz + 0.35, M.amber_plain, name="marker_lamp", share="mlamp")


def flaps(m, z, R0, y, W, wide, sill):
    for q in (-1, 1):
        m.box("trim", q * (W + wide * 0.4) - wide * 0.5 - 1.2, sill - 1.4, z + R0 + 0.1, q * (W + wide * 0.4) + wide * 0.5 + 0.5, y + 1.0, z + R0 + 0.45, M.rubber, name="mud_flap")


def fenders_trophy(m, f):
    """Tall fibreglass bulges with a ridge round each and lamps on top."""
    s, w = f.size, WIDE["trophy"]
    F.side(m, f)
    F.seams(m, f)
    bulge(m, -f.axle, f.R, s.r, s.W, w, shoulder(f), reach=3.0, lip=1.5, n=14, floor=s.sill)
    P.flare(m, s.W + w + 0.45, s.r, -f.axle, f.R, 0.7, 0.4, 12, 184, M.flat((44, 45, 49), 0.09), "trim")
    markers(m, -f.axle, max(min(f.deck(-f.axle), s.r + f.R + 2.5), s.r + f.R + 1.5) + 0.2, s.W + w * 0.45)


def rear_trophy(m, r):
    s, w = r.size, WIDE["trophy"]
    bulge(m, r.axle, r.R, s.r, s.W, w, trunk(r), reach=3.0, lip=1.5, n=14, floor=s.sill)
    P.flare(m, s.W + w + 0.45, s.r, r.axle, r.R, 0.7, 0.4, 12, 184, M.flat((44, 45, 49), 0.09), "trim")
    if r.axle + r.R < r.len - 0.8:
        flaps(m, r.axle, r.R, s.r, s.W, w, s.sill)


def bumper_front_trophy(m, f):
    """A skid plate up the front, bent tube and four lamps."""
    s, z, w = f.size, -f.len, WIDE["trophy"]
    alu = M.on(M.brushed((186, 189, 196)), M.dots((22, 23, 26), [(x / 6, k) for x in range(1, 6) for k in (0.3, 0.72)], 0.4))
    y0, y1 = s.sill - 0.9, f.lo - 0.2
    tube = lambda a, b, r=0.48: m.rod("trim", a, b, r, M.black, "tube_bumper", square=False)
    F.wrap(m, f, y1 - 1.6, y1, 0.3, M.paint, back=2.8)
    m.panel("trim", [(-s.W * 0.46, y0, z + 1.8), (s.W * 0.46, y0, z + 1.8), (s.W * 0.52, y1 - 1.2, z - 1.3), (-s.W * 0.52, y1 - 1.2, z - 1.3)], alu, out=(0, -0.5, -1), back=M.black, name="skid_plate")
    tube((-s.W * 0.66, y1 - 0.9, z - 1.5), (s.W * 0.66, y1 - 0.9, z - 1.5))
    tube((-s.W * 0.40, y1 + 1.9, z - 1.1), (s.W * 0.40, y1 + 1.9, z - 1.1), 0.42)
    for q in (-1, 1):
        tube((q * s.W * 0.66, y1 - 0.9, z - 1.5), (q * (s.W + w * 0.7), y1 - 0.5, z + 1.8))
        tube((q * s.W * 0.66, y1 - 0.9, z - 1.5), (q * s.W * 0.50, y0 + 0.4, z + 1.2))
        tube((q * s.W * 0.54, y1 - 0.9, z - 1.5), (q * s.W * 0.40, y1 + 1.9, z - 1.1), 0.42)
        m.rod("trim", (q * s.W * 0.4, y0 + 1.6, z + 1.8), (q * s.W * 0.4, y1 - 0.9, z - 1.2), 0.4, M.iron, "bumper_iron")
        for x in (0.20, 0.56) if s.W > 12 else (0.50,):
            c = (q * s.W * x, y1 + 0.6, z - 1.5)
            P.tube(m, "trim", (c[0], c[1], c[2] - 0.5), (c[0], c[1], c[2] + 0.5), 1.05, M.black, 10, "desert_lamp", "desert")
            P.roundel(m, "lights", (c[0], c[1], c[2] - 0.56), 2, -1, 0.9, M.lens((255, 236, 160), core=(255, 255, 240)), "desert_lamp")
    P.plate(m, 0, y1 - 2.6, z - 1.75, h=2.6)


def skirts_trophy(m, c):
    """Tube steps, triangulated, with a plate to tread on."""
    rocker(m, c)
    s, w = c.size, WIDE["trophy"]
    y, x = s.sill - 0.5, s.W + w
    n = max(2, round(c.len / 7))
    for q in (-1, 1):
        t = lambda a, b, r=0.45: m.rod("trim", a, b, r, M.black, "tube_step", square=False)
        t((q * x, y, 1.2), (q * x, y, c.len - 1.2))
        t((q * (s.W - 0.4), y + 0.6, 0.2), (q * x, y, 1.2))
        t((q * (s.W - 0.4), y + 0.6, c.len - 0.2), (q * x, y, c.len - 1.2))
        for i in range(n):
            a, b = 1.2 + (c.len - 2.4) * i / n, 1.2 + (c.len - 2.4) * (i + 1) / n
            t((q * x, y, a), (q * (s.W - 0.4), y + 0.6, (a + b) / 2), 0.3)
            t((q * (s.W - 0.4), y + 0.6, (a + b) / 2), (q * x, y, b), 0.3)
    m.pair("trim", s.W + 0.1, y + 0.35, 1.6, x - 0.2, y + 0.6, c.len - 1.6, M.tread_plate((120, 123, 129)), name="step_plate", split=14)


def bumper_rear_trophy(m, r):
    """Bent tube round a skid plate, with a dust light."""
    s, z, w = r.size, r.len, WIDE["trophy"]
    y0, y1 = s.sill - 0.4, s.sill + 3.8
    t = lambda a, b, rr=0.48: m.rod("trim", a, b, rr, M.black, "tube_bumper", square=False)
    alu = M.on(M.brushed((186, 189, 196)), M.dots((22, 23, 26), [(x / 6, k) for x in range(1, 6) for k in (0.3, 0.72)], 0.4))
    out = s.W + (0 if r.single else w * 0.7)
    t((-s.W * 0.70, y1 - 0.8, z + 1.3), (s.W * 0.70, y1 - 0.8, z + 1.3))
    t((-s.W * 0.52, y0 + 1.3, z + 0.7), (s.W * 0.52, y0 + 1.3, z + 0.7))
    m.panel("trim", [(-s.W * 0.44, y0, z - 2.8), (s.W * 0.44, y0, z - 2.8), (s.W * 0.48, y0 + 1.3, z + 0.6), (-s.W * 0.48, y0 + 1.3, z + 0.6)], alu, out=(0, -1, 0.4), back=M.black, name="skid_plate")
    for q in (-1, 1):
        t((q * s.W * 0.70, y1 - 0.8, z + 1.3), (q * out, y1 - 0.5, z - 1.8))
        t((q * s.W * 0.70, y1 - 0.8, z + 1.3), (q * s.W * 0.52, y0 + 1.3, z + 0.7), 0.42)
        t((q * s.W * 0.36, y1 - 0.8, z + 1.3), (q * s.W * 0.36, y0 + 1.3, z + 0.7), 0.42)
        m.rod("trim", (q * s.W * 0.36, y0 + 1.8, z - 0.6), (q * s.W * 0.36, y0 + 1.6, z + 0.6), 0.4, M.iron, "bumper_iron")
        P.tow_hook(m, q * s.W * 0.52, y0 + 1.0, z + 1.5, M.flat((206, 40, 36), 0.05))
        a, c = R.span(q, s.W * 0.42, s.W * 0.66)
        m.box("lights", a, y1 - 0.2, z + 1.0, c, y1 + 0.6, z + 1.5, M.amber_plain, name="dust_light")
    P.plate(m, 1, y0 + 2.6, z + 1.35)


PARTS = {k: ("front", v) for k, v in dict(globals()).items() if (k.startswith("fenders_") or k.startswith("bumper_front_")) and callable(v)}
PARTS |= {k: ("cabin", v) for k, v in dict(globals()).items() if k.startswith("skirts_") and callable(v)}
PARTS |= {k: ("rear", v) for k, v in dict(globals()).items() if k.startswith("bumper_rear_") and callable(v)}
PARTS |= {"fenders_%s_rear" % k: ("rear", F.behind(globals()["rear_" + k], (M.black, "trim") if k in ("attack", "trophy") else ())) for k in WIDE}
