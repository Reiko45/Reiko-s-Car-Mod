"""Custom cars' parts that open or move: headlights that hide, door hinges, tops that fold or flip over, and a wing that rises.

What moves is on the leaf bones, and com.reiko.cars.custom.Leaves says how: it works out where the hinges are from the shapes here,
so the two have to agree on a few things, which each part below says."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from custom_cabin import LINING, SEAL, canvas, drip, house, pane, roof_skin
from custom_front import HOLE, SATIN, bulb, housing, lamps
from kit import unit

POP = 36.0  # how steep a pod's lid is when it's up, more than when it's down: the same as POP in Leaves.java


# ---------------------------------------------------------------- headlights that hide

def closed(m, f, q, x, w, z, y0):
    """The panel where a lamp would be, with the turn signal in it."""
    a, c = sorted((q * (x - w), q * (x + w)))
    m.box("body", a, f.lo, z + 0.05, c, f.hi, z + 0.45, M.paint, name="headlight_panel")
    m.box("lights", a + 0.3, y0, z - 0.1, c - 0.3, y0 + 0.75, z + 0.2, M.amber, name="turn_signal")
    P.signal(m, q, a + 0.3, y0, z - 0.1, c - 0.3, y0 + 0.75, z + 0.2)


@lamps
def lights_popup(m, f, q, x, y, w, h, z):
    """Pods that tip up out of the nose, made as they are when they're up. The furthest back they go is their lid's back edge, which is
    what they turn about; POP degrees down from here, the lid lies along the nose."""
    closed(m, f, q, x, w, z, f.lo + 0.3)
    a, c = sorted((q * (x - w - 0.25), q * (x + w + 0.1)))
    L, zh = 4.7, z + 5.5
    yh = f.deck(zh) + 0.45
    down = math.atan2(f.deck(zh) - f.deck(z + 0.8), zh - z - 0.8)
    phi = math.radians(POP) - down
    d, n = np.array([0, math.sin(phi), -math.cos(phi)]), np.array([0, math.cos(phi), math.sin(phi)])
    at = lambda xx, u, v: np.array([xx, yh, zh]) + u * d + v * n
    # the hole it comes out of, along the nose
    e = np.array([0, -math.sin(down), -math.cos(down)])
    dark = lambda xx, u: np.array([xx, yh - 0.35, zh]) + u * e
    m.panel("trim", [dark(a + 0.15, 0.2), dark(c - 0.15, 0.2), dark(c - 0.15, L - 0.15), dark(a + 0.15, L - 0.15)], HOLE, out=(0, 1, 0), name="pod_hole")
    # the lid: its top, its edges and its underside
    t = 0.32
    m.panel("leaf_paint", [at(a, 0, t), at(c, 0, t), at(c, L, t), at(a, L, t)], M.paint, out=n, name="pod_lid")
    m.panel("leaf_paint", [at(a, L, t), at(c, L, t), at(c, L + 0.05, -0.1), at(a, L + 0.05, -0.1)], M.paint, out=d, name="pod_lid")
    for xx, s in ((a, -1), (c, 1)):
        m.panel("leaf_paint", [at(xx, 0, 0), at(xx, 0, t), at(xx, L, t), at(xx, L, -0.1)], M.paint, out=(s, 0, 0), name="pod_lid")
    m.panel("leaf_trim", [at(a, 0.1, 0), at(c, 0.1, 0), at(c, L, 0), at(a, L, 0)], M.black, out=-n, name="pod_lid")
    # the pod under it: its cheeks, its face and the lamp
    top = at(0, L - 0.35, 0)
    low = f.deck(top[2]) - 0.7
    for xx, s in ((a + 0.25, -1), (c - 0.25, 1)):
        m.panel("leaf_trim", [at(xx, 0.4, 0), (xx, top[1], top[2]), (xx, low, top[2] + 0.1), (xx, low, zh - 1.2)], M.black, out=(s, 0, 0), name="pod_cheek")
    m.panel("leaf_trim", [(a + 0.25, top[1], top[2]), (c - 0.25, top[1], top[2]), (c - 0.25, low, top[2] + 0.1), (a + 0.25, low, top[2] + 0.1)], SATIN, out=(0, 0, -1), name="pod_face")
    g = 0.5
    m.box("leaf_lights", a + g, low + 0.9, top[2] - 0.12, c - g, top[1] - 0.3, top[2] + 0.3, M.lens((240, 245, 252), ribs=0.5, core=(255, 255, 255)), name="headlight")
    m.box("leaf_trim", a + 0.25, top[1] - 0.3, top[2] - 0.25, c - 0.25, top[1] - 0.05, top[2] + 0.3, M.chrome, name="headlight_rim")


@lamps
def lights_shutter(m, f, q, x, y, w, h, z):
    """A pair behind a shutter that rolls up out of the way, made with it shut. (It's drawn up to its top edge.)"""
    a, c = sorted((q * (x - w), q * (x + w)))
    m.box("trim", a, f.lo, z + 0.95, c, f.hi, z + 1.25, HOLE, name="headlight_housing")
    r = min(w / 2 - 0.15, h - 0.55)
    for d in (-1, 1):
        bulb(m, q * (x + d * w * 0.5), y + 0.35, z + 0.8, r, core=(255, 250, 225) if d < 0 else (255, 255, 255))
    m.box("lights", a + 0.2, f.lo + 0.1, z + 0.1, c - 0.2, f.lo + 0.75, z + 0.7, M.amber, name="turn_signal")
    P.signal(m, q, a + 0.2, f.lo + 0.1, z + 0.1, c - 0.2, f.lo + 0.75, z + 0.7)
    m.box("body", a - 0.2, f.hi - 0.1, z - 0.3, c + 0.2, f.hi + 0.35, z + 0.4, M.paint_edged, name="shutter_box")
    m.box("trim", a, f.lo + 0.78, z - 0.15, c, f.lo + 0.98, z + 0.35, M.chrome, name="shutter_sill")
    m.box("leaf_trim", a + 0.05, f.lo + 0.98, z - 0.1, c - 0.05, f.hi - 0.1, z + 0.12, {"*": M.black, "north": M.slats((66, 68, 74), (17, 17, 19), 0.8, 0.24)}, name="shutter")


# ---------------------------------------------------------------- door hinges: a set for one side's door, on the left. They turn where the door does.

GILT = M.brushed((214, 172, 88))


def strut(m, a, b, k=0.55):
    """A gas strut from a on the car to b on the door, seen with the door shut; it goes with the door."""
    a, b = np.array(a, float), np.array(b, float)
    c = a + (b - a) * k
    m.rod("leaf_trim", a, c, 0.34, M.black, "gas_strut")
    m.rod("leaf_trim", c, b, 0.17, M.chrome, "gas_strut")


def hinges_scissor(m, d):
    """One big pivot at the front, at the belt."""
    s = d.size
    x, y, z = -s.W + 1.5, s.belt - 0.6, d.z0 + 0.5
    m.box("trim", x - 0.35, y - 3.4, z - 0.6, x + 0.9, y + 0.5, z + 0.5, M.steel, name="hinge_plate")
    P.tube(m, "trim", (x - 0.7, y, z), (x + 1.3, y, z), 0.75, GILT, 10, "hinge_pin", "pin")
    m.box("leaf_trim", x - 0.2, y - 0.75, z, x + 0.55, y + 0.25, z + min(8.0, d.z1 - d.z0 - 1.5), GILT, rot=(-4, 0, 0), pivot=(x, y, z), name="hinge_arm")
    strut(m, (x + 0.2, y - 3.0, z + 0.6), (x + 0.2, y - 1.2, z + 5.6))


def hinges_butterfly(m, d):
    """Two pivots up the windshield's pillar, leaning in, so the door goes out and up."""
    s = d.size
    h = house(m, d.cabin)
    z = d.z0 + 0.6
    lo, hi = np.array([-s.W + 1.4, s.belt - 1.6, z]), np.array([-h.x(s.belt + 2.0) + 0.5, s.belt + 1.4, z + 1.2 if d.front else z])
    m.rod("trim", lo, hi, (0.5, 0.5), M.steel, "hinge_plate")
    for p in (lo, hi):
        m.box("trim", p[0] - 0.55, p[1] - 0.5, p[2] - 0.55, p[0] + 0.55, p[1] + 0.5, p[2] + 0.55, GILT, name="hinge_pin", share="butterfly_pin")
    m.rod("leaf_trim", lo + [0.1, 0, 0.3], (-s.W + 1.7, s.belt - 1.0, z + 7.0), (0.5, 0.28), GILT, "hinge_arm")
    strut(m, (-s.W + 1.8, s.belt - 4.4, z + 0.4), (-s.W + 1.8, s.belt - 1.6, z + 5.4))


def hinges_gullwing(m, d):
    """Two hinges along the edge of the roof, and a strut to hold it all up."""
    s = d.size
    zm = (max(d.z0, d.cabin.head[0] if d.front else d.z0) + d.z1) / 2
    x, y = -s.xr + 0.9, s.eave - 0.2
    for z in (zm - 2.2, zm + 2.2):
        m.box("trim", x - 0.2, y - 0.35, z - 0.7, x + 1.9, y + 0.2, z + 0.7, M.steel, name="hinge_plate", share="gull_plate")
        P.tube(m, "trim", (x - 0.2, y, z - 0.75), (x - 0.2, y, z + 0.75), 0.36, GILT, 8, "hinge_pin", "gull_pin")
        m.box("leaf_trim", x - 0.45, y - 2.0, z - 0.45, x + 0.1, y, z + 0.45, GILT, rot=(0, 0, 9), pivot=(x, y, z), name="hinge_arm", share="gull_arm")
    strut(m, (x + 1.4, y - 0.5, zm), (-s.xb + 1.3, s.belt + 1.6, zm))


def hinges_coach(m, d):
    """Stout butts on the back edge."""
    s = d.size
    z = d.z1 - 0.3
    for y in (s.sill + 3.0, s.belt - 1.8):
        m.box("trim", -s.W + 0.7, y - 0.7, z + 0.1, -s.W + 2.4, y + 0.7, z + 0.7, M.steel, name="hinge_plate", share="coach_plate")
        P.tube(m, "trim", (-s.W + 0.35, y - 0.8, z + 0.1), (-s.W + 0.35, y + 0.8, z + 0.1), 0.36, M.chrome, 8, "hinge_pin", "coach_pin")
        m.box("leaf_trim", -s.W + 0.6, y - 0.5, z - 2.6, -s.W + 1.1, y + 0.5, z, M.chrome, name="hinge_arm", share="coach_arm")


# ---------------------------------------------------------------- tops

BACK = 2.4  # how far ahead of the bulkhead a top's roof ends: where the last doors do


def folds(length):
    """How many folds a top that long has. (The same sum as `folds` in Leaves.java.)"""
    return 2 * max(1, math.floor(length / 11 + 0.5))


def rear_window(m, c, paint, trim, mat, glass, pillar=1.7, out=0.0):
    """From the end of the roof down to the bulkhead, with a window in it, and the triangles that close its sides."""
    s = c.size
    z1, zb = c.len - BACK, c.len + 0.5
    y0, y1, ym = s.belt + 0.1, s.roof + out, s.eave + (s.roof - s.eave) * 0.75
    zat = lambda y: zb + (z1 - zb) * (y - y0) / (y1 - y0)
    pts = [(-s.xb, y0), (s.xb, y0), (s.xr, s.eave), (s.xr - 1.4, ym), (s.xr - 4.4, y1), (-s.xr + 4.4, y1), (-s.xr + 1.4, ym), (-s.xr, s.eave)]
    a, b, w0, w1 = y0 + 1.6, s.eave - 0.9, s.xb - pillar - 0.4, s.xr - pillar
    wide = lambda y: w0 + (w1 - w0) * (y - a) / (b - a)
    m.panel(paint, [(x, y, zat(y)) for x, y in pts], mat, out=(0, 0.2, 1), cut=lambda F: ~((F.y > a) & (F.y < b) & (np.abs(F.x) < wide(F.y))), name="top_back")
    m.panel(trim, [(x, y, zat(y) - 0.12) for x, y in ((-w0, a), (w0, a), (w1, b), (-w1, b))], glass, out=(0, 0.2, 1), name="rear_window")
    for q in (-1, 1):
        m.panel(paint, [(q * s.xb, y0, z1), (q * s.xb, y0, zb), (q * s.xr, s.eave, zat(s.eave)), (q * s.xr, s.eave, z1)], mat, out=(q, 0.1, 0), name="top_quarter")
        m.panel(paint, [(q * s.xr, s.eave, z1), (q * s.xr, s.eave, zat(s.eave)), (q * (s.xr - 1.4), ym, zat(ym)), (q * (s.xr - 1.4), ym, z1)], mat, out=(q, 1, 0), name="top_quarter")
    return z1


def roof_folding(m, c):
    """Canvas on bows, up. What's over the seats is on the first leaf bones, in sections that all have to be exactly as long as each
    other, with no face going from one to the next; and the back, with its window, is on the second."""
    s = c.size
    z0, z1 = c.head[0], c.len - BACK
    n = folds(z1 - z0)
    L = (z1 - z0) / n
    ze, yt, ym = z0 + 2.2, s.roof + 0.15, s.eave + (s.roof - s.eave) * 0.75 + 0.15
    pts = [(s.xr, s.eave), (s.xr - 1.4, ym), (s.xr - 4.4, yt), (0, yt)]
    x, y = s.xr, c.head[1]
    m.panel("leaf_paint", [(-x, y, z0), (x, y, z0), (x - 4.4, yt, ze), (-x + 4.4, yt, ze)], canvas, out=(0, 1, -0.2), name="top", grow=0)
    for q in (-1, 1):
        m.panel("leaf_paint", [(q * x, y, z0), (q * x, s.eave, ze), (q * (x - 1.4), ym, ze)], canvas, out=(0, 1, 0), name="top", grow=0)
        m.panel("leaf_paint", [(q * x, y, z0), (q * (x - 1.4), ym, ze), (q * (x - 4.4), yt, ze)], canvas, out=(0, 1, 0), name="top", grow=0)
    lining = M.cloth((74, 74, 78), (66, 66, 70), 0.5)
    for i in range(n):
        a, b = z0 + L * i, z0 + L * (i + 1)
        m.loft("leaf_paint", [(ze if i == 0 else a, pts), (b, pts)], canvas, name="top", tol=0.45, out=(0, 1, 0))
        yy = s.eave - 0.3
        m.panel("leaf_trim", [(-x + 0.4, yy, a + (0.7 if i == 0 else 0.02)), (x - 0.4, yy, a + (0.7 if i == 0 else 0.02)), (x - 0.4, yy, b - 0.02), (-x + 0.4, yy, b - 0.02)], lining, out=(0, -1, 0), name="top_lining", grow=0)
        # the bow at the back of each, and the seam over it
        m.box("leaf_trim", -x + 0.7, yy - 0.55, b - 0.75, x - 0.7, yy - 0.05, b - 0.25, M.steel, name="roof_bow", split=15)
        m.box("leaf_paint", -x + 3.8, yt - 0.05, b - 0.62, x - 3.8, yt + 0.3, b - 0.05, canvas, name="top_seam", split=15)
    m.box("leaf_trim", -x + 1.0, s.eave - 0.3, z0 + 0.25, x - 1.0, s.eave + 0.2, z0 + 0.95, M.chrome, name="header_latch", split=15)
    rear_window(m, c, "tip_paint", "tip_trim", canvas, M.glass((120, 132, 138), 110, seal=0.5), out=0.15)
    # what stays: the well it goes down into, and what it turns on
    m.rod("trim", (-s.xb + 0.9, s.belt + 0.12, c.len - 1.8), (s.xb - 0.9, s.belt + 0.12, c.len - 1.8), (0.25, 0.3), M.black, "top_well")
    for q in (-1, 1):
        m.rod("trim", (q * (s.xb - 0.5), s.belt + 0.12, c.len - 1.9), (q * (s.xb - 0.5), s.belt + 0.12, c.len + 0.9), (0.25, 0.3), M.black, "top_well")
        m.box("trim", q * (s.xb - 1.3) - 0.4, s.belt - 0.6, c.len - 1.6, q * (s.xb - 1.3) + 0.4, s.belt + 0.9, c.len - 0.6, M.steel, name="top_pivot")


def roof_flip(m, c):
    """One pane that turns right over, about an arm behind the seats, to lie on its back on the deck; and a hoop with the rear window
    in it, which stays."""
    s = c.size
    z1 = c.len - BACK - 0.1
    w, a, b = s.xr - 2.4, c.head[0] + 2.4, z1 - 1.0
    hole = lambda F: (np.abs(F.x) > w) | (F.z < a) | (F.z > b)
    roof_skin(m, c, cut=hole, liner=False, bone="leaf_paint", end=z1)
    pane(m, c, -w, w, a, b, M.glass((46, 34, 40), 150, seal=0.5), bone="leaf_trim")
    if z1 - a > 13:
        m.box("leaf_trim", -w, s.roof - 0.4, (a + b) / 2 - 0.35, w, s.roof + 0.02, (a + b) / 2 + 0.35, M.black, name="roof_bar", split=15)
    m.box("leaf_trim", -s.xr + 1.0, s.eave - 0.35, c.head[0] + 0.3, s.xr - 1.0, s.eave + 0.1, c.head[0] + 0.9, M.chrome, name="header_latch", split=15)
    rear_window(m, c, "body", "trim", M.paint, M.glass((60, 72, 84), 120, seal=0.5))
    y = s.eave - 0.5
    m.box("trim", -s.xr + 1.3, y - 0.5, c.len - BACK, s.xr - 1.3, y, c.len - BACK + 0.6, M.soft, name="hoop_pad", split=15)
    over = (s.roof + max(s.belt, 0) + 1.0) / 2
    for q in (-1, 1):  # what it turns on
        P.tube(m, "trim", (q * (s.xr + 0.1), over, c.len + 0.3), (q * (s.xr + 0.8), over, c.len + 0.3), 0.8, M.chrome, 10, "flip_pivot", "pivot")
        m.rod("leaf_trim", (q * (s.xr + 0.5), over, c.len + 0.3), (q * (s.xr - 0.1), s.eave + 0.2, z1 - 0.6), (0.3, 0.6), M.steel, "flip_arm")


# ---------------------------------------------------------------- an active wing

def spoiler_active(m, s):
    """Down in the trunk lid, made so: it comes up on its legs (the first leaf bones), and its plane (the second) stands on end to brake."""
    w = s.W * 0.80
    m.box("trim", -w - 0.35, -0.3, -6.1, w + 0.35, 0.12, -0.4, {"*": SATIN, "up": HOLE}, name="wing_well", split=15)
    for q in (-1, 1):
        x = q * w * 0.5
        m.box("leaf_trim", x - 0.35, -5.4, -4.2, x + 0.35, 0.3, -2.4, M.brushed((196, 199, 206)), name="wing_leg")
        m.box("leaf_trim", x - 0.6, 0.02, -4.5, x + 0.6, 0.3, -2.1, M.black, name="wing_foot")
        a, b = sorted((q * w, q * (w + 0.3)))
        m.box("tip_trim", a, 0.12, -6.0, b, 0.95, -0.45, SATIN, name="wing_end")
    m.box("tip_paint", -w, 0.25, -5.9, w, 0.8, -0.7, M.paint_edged, name="wing", split=15)
    m.box("tip_trim", -w, 0.3, -0.75, w, 0.98, -0.5, M.black, name="gurney", split=15)
    m.box("tip_trim", -w * 0.92, 0.12, -5.6, w * 0.92, 0.26, -1.0, M.black, name="wing_under", split=15)


PARTS = {k: (kind, v) for p, kind in (("lights", "front"), ("hinges", "door"), ("roof", "cabin"), ("spoiler", "tail")) for k, v in dict(globals()).items()
         if k.startswith(p + "_") and k != "roof_skin" and callable(v)}
