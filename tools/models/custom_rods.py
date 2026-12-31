"""Hot rods and lowriders: what makes a car look like one. Like everything else they go on any frame, but most are at home on two:
the highboy, whose nose is no wider than its grille and whose wheels stand out in the open (an `open` Front or Rear, custom_dims.py),
and the lowrider.

What a set of fenders is on an open frame is here too, for every set there is: wings over the wheels, instead of panels with holes
for them. See `wings`."""
import math

import numpy as np

import custom_dims as D
import custom_front as F
import custom_kits
import custom_rear as R
import mats as M
import parts as P
from body import Body
from cars import side_seams, top_seams
from covers import INSERT, MAIN, hide
from custom_cabin import (LINING, SEAL, card, drip, edges, full, lower as door_skin, molding, roof_skin, scuttle)
from custom_frames import BLACK, bolt, coated, tube
from custom_front import CARBON, HOLE, SATIN, bulb, hood_y, housing, lamps, lid, sect, shell, wheel_y, wrap
from custom_inside import cluster, driver, slab
from custom_mech import (ALU, HOSE, IRON, bottom, cable, fins, headers, heights, joint, low, pipe, pulleys, side_run)
from custom_wheels import PAINT, ZERO, barrel, hub, rim, round_, tire
from kit import S, grain, noise, smooth, unit

BRASS, GOLD = M.brushed((214, 172, 88), 0.06), M.brushed((226, 184, 84), 0.05)
CREAM, WHITE = M.flat((228, 220, 198), 0.03), M.flat((234, 232, 226), 0.03)
NICKEL = M.brushed((206, 209, 216), 0.05)


# ---------------------------------------------------------------- wings: what an open frame has over its wheels

def wing(m, path, ring, mat=None, bone="body", under=None, bead=None, name="wing"):
    """A fender along `path`, (z, y) from its front end over the wheel to its back one, on both sides. `ring` is its cross-section,
    from the body out: how far from the middle, and how high off the path."""
    mat = mat or M.paint
    p = np.array(path, float)
    t = np.gradient(p, axis=0)
    t /= np.linalg.norm(t, axis=1)[:, None]
    n = np.stack([-t[:, 1], t[:, 0]], 1)  # (z, y), away from the wheel
    at = lambda i, j: np.array([ring[j][0], p[i, 1] + n[i, 1] * ring[j][1], p[i, 0] + n[i, 0] * ring[j][1]])
    k = len(ring)
    for i in range(len(p) - 1):
        up = (n[i] + n[i + 1]) / 2
        for q in (-1, 1):
            f = lambda v: (q * v[0], v[1], v[2])
            for j in range(k - 1):
                a, b, c, d = at(i, j), at(i + 1, j), at(i + 1, j + 1), at(i, j + 1)
                w, h = ring[j + 1][0] - ring[j][0], ring[j + 1][1] - ring[j][1]
                m.surface(bone, [f(a), f(b), f(c), f(d)], mat, name=name, tol=0.12, out=(-q * h, up[1] * w, up[0] * w))
            if under is not False:
                a, b = ring[0], ring[-1]
                lo = min(r[1] for r in ring[1:-1]) - 0.35
                e = [(a[0], p[i, 1] + n[i, 1] * lo, p[i, 0] + n[i, 0] * lo), (a[0], p[i + 1, 1] + n[i + 1, 1] * lo, p[i + 1, 0] + n[i + 1, 0] * lo)]
                m.surface("trim", [f(e[0]), f(e[1]), f((b[0] - 0.1, *e[1][1:])), f((b[0] - 0.1, *e[0][1:]))], M.dark, name="wing_under", tol=0.35, out=(0, -up[1], -up[0]))
            if bead:
                m.rod("trim" if bead is not True else bone, f(at(i, k - 1)), f(at(i + 1, k - 1)), 0.24, M.paint_edged if bead is True else bead, "wing_bead")


def over(y, z, r, a, b, n=9):
    """Points round a wheel, from `a` degrees (0 is straight up, forward is less) to `b`."""
    return [(z + r * math.sin(math.radians(t)), y + r * math.cos(math.radians(t))) for t in np.linspace(a, b, n)]


def run(p, d, q, e, n=5):
    """Points on from p, leaving it along d, to q, coming to it along e."""
    L = math.hypot(q[0] - p[0], q[1] - p[1])
    out = []
    for t in np.linspace(0, 1, n + 1)[1:]:
        h = (2 * t ** 3 - 3 * t * t + 1, (t ** 3 - 2 * t * t + t) * L, 3 * t * t - 2 * t ** 3, (t ** 3 - t * t) * L)
        out.append(tuple(h[0] * p[i] + h[1] * d[i] + h[2] * q[i] + h[3] * e[i] for i in (0, 1)))
    return out


PLASTIC = M.flat((46, 47, 51), 0.09)
# How each set of fenders looks there: how far round the wheel it goes, front and back, and whether it runs on to the running boards;
# what it's made of; its edge's bead; and how deep it is at the side.
STYLES = {
    "smooth": dict(), "flared": dict(deep=1.0, more=0.9, bead=True), "wide": dict(a=-78, b=86, tail=False, more=0.7, bead=PLASTIC), "vented": dict(louvres=True),
    "pontoon": dict(deep=3.6, more=0.3), "clad": dict(a=-86, b=92, tail=False, mat=PLASTIC, bone="trim"), "riveted": dict(a=-84, b=90, tail=False, studs=True),
    "boxed": dict(a=-88, b=92, tail=False, deep=2.6, bead=True, n=6), "attack": dict(a=-80, b=84, tail=False, mat=CARBON, bone="trim", louvres=True),
    "trophy": dict(a=-84, b=88, tail=False, bead=PLASTIC, deep=0.8, flaps=True), "sweep": dict(bead=M.chrome), "skirted": dict(deep=4.2, more=0.4, bead=M.chrome),
    "bobbed": dict(a=-46, b=72, tail=False, bead=True, slim=True),
}


def wings(style, m, a, rear):
    """The set `style` on an open front, or an open rear."""
    k = STYLES.get(style, {})
    s, wide = a.size, custom_kits.WIDE.get(style, 0)
    z, r = (a.axle, a.R + 0.35) if rear else (-a.axle, a.R + 0.45)
    y = s.r
    f0, f1 = k.get("a", -96 if rear else -82), k.get("b", 96 if rear else 46)
    tail = k.get("tail", True)
    pts = over(y, z, r, f0, f1 if tail or rear else k.get("b", 86), k.get("n", 9))
    if tail and not rear:  # down and back to the running board
        t = math.radians(f1)
        pts += run(pts[-1], (math.cos(t), -math.sin(t)), (0.0, s.sill - 0.2), (1.0, 0.0))
    if tail and rear:
        t = math.radians(f1)
        pts = [(min(p[0], a.len + 1.4), max(p[1], s.sill)) for p in pts]
    half = D.TREAD[7 if rear else 5] / 2
    outer = s.track + half + 0.45 + k.get("more", 0.0) + wide
    inner = s.track - half - 0.5
    deep = k.get("deep", 1.7)
    if k.get("slim"):
        ring = [(inner + 0.2, -0.7), (inner + 0.5, 0.25), (s.track, 0.75), (outer - 0.4, 0.25), (outer - 0.1, -0.7)]
    elif rear:
        ring = [(s.W - 0.4, -0.5), (s.W + 1.0, 0.35), (s.track + 0.2, 0.95), (outer - 1.0, 0.45), (outer - 0.25, -0.45), (outer, -deep)]
    else:  # low beside the nose, for the lamps to stand over
        ring = [(s.W - 0.8, -3.4), (inner - 0.7, -1.7), (inner + 0.4, 0.25), (s.track + 0.2, 0.95), (outer - 1.0, 0.45), (outer - 0.25, -0.45), (outer, -deep)]
    mat, bone = k.get("mat"), k.get("bone", "body")
    wing(m, pts, ring, mat, bone, bead=k.get("bead"))
    at = lambda deg, x, d: (x, *[(y + (r + d) * math.cos(math.radians(deg))), z + (r + d) * math.sin(math.radians(deg))])
    for q in (-1, 1):
        m.rod("trim", (q * (s.W - 0.6), y + 0.6, z), at(0, q * (inner + 0.6), -0.2), 0.3, M.black, "wing_stay")
        if k.get("louvres"):
            for d in range(-24, 50, 12):
                x, yy, zz = at(d, q * (s.track + 0.2), 0.95)
                m.box("trim", x - 1.1, yy - 0.12, zz - 0.32, x + 1.1, yy + 0.2, zz + 0.3, M.black, rot=(-d, 0, 0), name="wing_louvre", share="winglouvre")
        if k.get("studs"):
            for i in range(9):
                x, yy, zz = at(-72 + 18 * i, q * (outer - 0.62), 0.12)
                m.box("trim", x - 0.24, yy - 0.24, zz - 0.24, x + 0.24, yy + 0.24, zz + 0.24, M.steel, rot=(72 - 18 * i, 0, 0), name="stud", share="wingstud")
        if k.get("flaps"):
            x, yy, zz = at(k["b"], q * (s.track + 0.2), 0.2)
            m.box("trim", x - half - 0.2, 1.2, zz - 0.15, x + half + 0.2, yy + 0.4, zz + 0.15, M.rubber, name="mud_flap")


def opened(id, fn):
    """What makes the fenders `id`, that `fn` makes on every other frame: on an open one, wings."""
    style, rear = id[8:].removesuffix("_rear"), id.endswith("_rear")

    def f(m, a):
        if not a.open:
            fn(m, a)
        elif style == "cycle":
            (F.rear_cycle_open if rear else fn)(m, a)
        elif style == "sides":
            fn(m, a)
        else:
            if not rear and style != "bobbed":
                F.side(m, a)
                F.seams(m, a)
            wings(style, m, a, rear)
    return f


# ---------------------------------------------------------------- fenders on everything else

def fenders_sides(m, f):
    """The sides of the hood and no more: rows of louvres, and on an open frame nothing over the wheels at all."""
    b = F.side(m, f)
    s = f.size
    z0, z1 = -f.len + f.join + 0.8, -0.9
    if not f.open:
        F.arch(m, -f.axle, f.R, wheel_y(f), s.W - 0.3, 0.25, 0.35)
        z0 = max(z0, -f.axle + f.R + 1.2)
    n = int((z1 - z0) / 1.05)
    for i in range(n):
        z = z0 + (z1 - z0) * (i + 0.5) / n
        y1, y0 = f.deck(z) - 1.9, max(s.mid - 2.4, s.sill + 2.6)
        for q in (-1, 1):
            x = b.x(z, (y0 + y1) / 2)
            m.box("body", q * x - 0.24, y0, z - 0.3, q * x + 0.24, y1, z + 0.2, {"*": M.paint_edged, "south": M.void}, rot=(0, q * 14, 0), name="louvre", share="sidelouvre%d" % round(y1 - y0))
    if f.open:
        for q in (-1, 1):  # latches
            for z in (z0 + 1.0, z1 - 1.0):
                m.box("trim", q * (b.x(z, f.deck(z) - 1.0) - 0.1) - 0.3, f.deck(z) - 1.5, z - 0.35, q * (b.x(z, f.deck(z) - 1.0) - 0.1) + 0.3, f.deck(z) - 0.5, z + 0.35, M.chrome, name="hood_latch")


def rear_sides(m, r):
    if r.open:  # just what the wheel's hub shows past: a seam's cover down the body
        for q in (-1, 1):
            m.rod("body", (q * (r.size.W + 0.02), r.size.mid + 1.2, -2.2), (q * (r.size.W - 0.1), r.size.mid + 1.2, r.len - 1.8), (0.24, 0.16), M.paint_edged, "body_line")
        return
    F.arch(m, r.axle, r.R, r.size.r, r.size.W - 0.3, 0.25, 0.35)


def fenders_skirted(m, f):
    """Smooth, with a long spear of chrome down the side; the back wheels are behind skirts."""
    b = F.side(m, f)
    F.seams(m, f)
    s = f.size
    F.arch(m, -f.axle, f.R, wheel_y(f), s.W - 0.3, 0.4, 0.45, M.chrome, "trim")
    z0, z1 = -f.len + f.join + 0.4, 0.0
    y = min(f.deck(z0), s.belt) - 1.9
    e = s.belt - 2.6
    at = lambda z: y + (e - y) * (z - z0) / (z1 - z0)
    d = math.sqrt(max(0.0, (f.R + 0.6) ** 2 - max(0.0, y - wheel_y(f)) ** 2))
    for a, c in ((z0, -f.axle - d), (-f.axle + d, z1)):
        if c - a > 0.8:
            b.patch("trim", a, c, at(a), at(a) + 0.55, M.chrome, 0.2, name="spear", y0b=at(c), y1b=at(c) + 0.55, step=9.0)


def rear_skirted(m, r):
    s = r.size
    y, x, R0 = s.r, s.W + 0.35, r.R
    lo, b = y - 0.9, R0 + 0.55
    F.arch(m, r.axle, R0, y, s.W - 0.3, 0.4, 0.45)

    def cut(F_):
        d = np.hypot(F_.y - y, F_.z - r.axle)
        return (d < b) & (F_.y > lo)
    for q in (-1, 1):
        top = min(y + b, R.deck(r, r.axle) - 1.4)
        ym = y + b * 0.35
        for (y0, x0), (y1, x1) in (((lo, x + 0.5), (ym, x + 1.1)), ((ym, x + 1.1), (top, x - 0.1))):  # bowed out over the wheel
            m.panel("body", [(q * x0, y0, r.axle - b), (q * x0, y0, r.axle + b), (q * x1, y1, r.axle + b), (q * x1, y1, r.axle - b)], M.paint, out=(q, 0, 0), cut=cut, name="fender_skirt")
        w = math.sqrt(b * b - 0.81)
        m.rod("trim", (q * (x + 0.5), lo + 0.05, r.axle - w), (q * (x + 0.5), lo + 0.05, r.axle + w), 0.26, M.chrome, "skirt_edge")
        m.box("trim", q * (x + 0.8) - 0.35, lo + 0.6, r.axle - 0.7, q * (x + 0.8) + 0.45, lo + 1.2, r.axle + 0.7, M.chrome, name="skirt_pull")


def fenders_bobbed(m, f):
    """Cut short: a round lip over the wheel and nothing after it."""
    F.side(m, f)
    F.seams(m, f)
    bob(m, -f.axle, f.R, wheel_y(f), f.size.W)


def rear_bobbed(m, r):
    bob(m, r.axle, r.R, r.size.r, r.size.W)


def bob(m, z, R0, y, W):
    ring = [(W - 0.4, 0.5), (W + 0.6, 0.75), (W + 1.7, 0.45), (W + 2.3, -0.3), (W + 2.35, -0.8)]
    wing(m, over(y, z, R0 + 0.15, -58, 74, 8), ring, bead=True)


# ---------------------------------------------------------------- front ends

def radiator_shell(m, f, pts, mat, bone, out, zb, bead=None, name="grille_shell"):
    """What a grille stands in: `pts` is its outline up the right side, bottom to top, `out` how far ahead of the nose it is, and zb
    how far back it runs into it."""
    z = -f.len
    zf = z - out
    back = [(x + 0.25, min(y + max(0.0, f.deck(zb) - f.nose), f.deck(zb) + 0.55 - 0.02 * x)) for x, y in pts]
    m.loft(bone, [(zf, pts), (zb, back)], mat, name=name, tol=0.3, join=False)
    ring = pts + [(-x, y) for x, y in reversed(pts) if x > 1e-6]
    hole = lambda F_: ~((np.abs(F_.x) < f.gw) & (F_.y > f.lo) & (F_.y < f.hi))
    m.panel(bone, [(x, y, zf) for x, y in ring], mat, out=(0, 0, -1), cut=hole, name=name)
    m.panel("trim", [(x * 0.96, y + (0.3 if y < f.lo else -0.2), z + 0.5) for x, y in ring], HOLE, out=(0, 0, 1), cut=hole, name=name)
    # the sides of the hole, back to the grille, and a bright edge round it
    for q in (-1, 1):
        a, c = sorted((q * (f.gw - 0.1), q * (f.gw + 0.12)))
        m.box("trim", a, f.lo, zf + 0.06, c, f.hi, z + 0.3, M.black, name=name)
        m.rod("trim", (q * f.gw, f.lo, zf - 0.02), (q * f.gw, f.hi, zf - 0.02), 0.2, bead or M.chrome, "shell_bead")
    for y in (f.lo, f.hi):
        m.box("trim", -f.gw, y - 0.12, zf + 0.06, f.gw, y + 0.1, z + 0.3, M.black, name=name)
        m.rod("trim", (-f.gw, y, zf - 0.02), (f.gw, y, zf - 0.02), 0.2, bead or M.chrome, "shell_bead")


def behind(f, round_=0.80):
    """The rest of a nose that has a radiator shell in the middle of it."""
    s, z = f.size, -f.len
    if f.open:
        return [sect(z, s.W * 0.84, f.nose - 0.3, s.sill + 0.4, f.lo + 1.0, 1.6, 1.4), F.joint(f)]
    return [sect(z, s.W * round_, f.nose - 0.7, s.sill + 0.6, f.lo, 1.2, 1.0), sect(z + 1.8, s.W * 0.94, f.nose - 0.05, s.sill + 0.2, s.mid - 0.6, 1.8, 1.4), F.joint(f)]


def front_deuce(m, f):
    """A tall painted radiator shell, round at the shoulders."""
    z = -f.len
    shell(m, f, behind(f))
    g, t = f.gw, f.hi
    radiator_shell(m, f, [(g + 0.55, f.lo - 1.3), (g + 0.95, f.lo + 1.2), (g + 0.95, t - 1.9), (g + 0.4, t - 0.1), (g - 1.0, t + 0.95), (0, t + 1.35)], M.paint, "body", 1.1, z + f.join * 0.9)
    P.tube(m, "trim", (0, t + 0.62, z - 1.3), (0, t + 0.62, z - 1.05), 0.42, M.flat((40, 70, 150), 0.03), 10, "nose_badge", "deucebadge")
    m.rod("trim", (0, t + 1.36, z - 0.9), (0, f.deck(z + f.join) + 0.55, z + f.join * 0.9), 0.14, M.chrome, "hood_strip")


def front_brass(m, f):
    """A square radiator of polished brass, with its cap on top."""
    z = -f.len
    shell(m, f, behind(f, 0.84))
    g, t = f.gw, f.hi
    radiator_shell(m, f, [(g + 0.8, f.lo - 1.2), (g + 0.8, t + 0.2), (g + 0.55, t + 1.2), (0, t + 1.5)], BRASS, "trim", 1.2, z + min(1.6, f.join * 0.5), BRASS)
    P.tube(m, "trim", (0, t + 1.4, z - 0.3), (0, t + 1.9, z - 0.3), 0.75, BRASS, 8, "radiator_cap")
    P.tube(m, "trim", (0, t + 1.9, z - 0.3), (0, t + 2.2, z - 0.3), 1.0, BRASS, 8, "radiator_cap")
    P.roundel(m, "trim", (0, t + 0.75, z - 1.27), 2, -1, 0.42, M.flat((150, 40, 34), 0.04), "nose_badge")
    for q in (-1, 1):  # seams, soldered
        m.box("trim", q * (g + 0.35) - 0.1, f.lo - 1.0, z - 1.27, q * (g + 0.35) + 0.1, t + 1.0, z - 1.17, M.flat((166, 128, 60), 0.05), name="solder")


def front_track(m, f):
    """Hammered to a round nose with one oval mouth, for the dirt."""
    s, z = f.size, -f.len
    W = s.W
    shell(m, f, [sect(z, W * (0.84 if f.open else 0.80), f.nose - 0.6, s.sill + 1.0, f.lo, 1.8, 1.6), sect(z + 1.5, W * 0.92, f.nose, s.sill + 0.5, s.mid - 0.6, 2.4, 2.0), F.joint(f)])
    n, cy = 14, (f.lo + f.hi) / 2
    a0, b0, a1, b1 = min(W * 0.80, f.gw + 1.6), (f.nose - s.sill) / 2 - 0.35, f.gw * 0.86, (f.hi - f.lo) / 2 * 0.90
    y0 = (f.nose - 0.35 + s.sill + 1.0) / 2 + 0.1

    def at(i, a, b, y, zz, k=2.6):
        t = 2 * math.pi * i / n
        c, d = math.cos(t), math.sin(t)
        return (math.copysign(abs(c) ** (2 / k), c) * a, y + math.copysign(abs(d) ** (2 / k), d) * b, zz)
    rings = ((a0, b0, y0, z + 0.1), ((a0 * 0.7 + a1 * 0.3), (b0 * 0.75 + b1 * 0.25), (y0 + cy) / 2, z - 1.5), (a1 + 0.35, b1 + 0.35, cy, z - 2.5))
    for p, q in zip(rings, rings[1:]):
        for i in range(n):
            d = at(i + 0.5, 1, 1, 0, 0)
            m.surface("body", [at(i, *p), at(i + 1, *p), at(i + 1, *q), at(i, *q)], M.paint, out=(d[0], d[1], -0.5), name="track_nose", tol=0.3)
    for i in range(n):
        d = at(i + 0.5, 1, 1, 0, 0)
        m.surface("trim", [at(i, a1, b1, cy, z - 2.5), at(i + 1, a1, b1, cy, z - 2.5), at(i + 1, a1, b1, cy, z - 0.2), at(i, a1, b1, cy, z - 0.2)], M.black, out=(-d[0], -d[1], 0), name="track_nose", tol=0.3)
        m.rod("body", at(i, a1 + 0.2, b1 + 0.2, cy, z - 2.5), at(i + 1, a1 + 0.2, b1 + 0.2, cy, z - 2.5), 0.3, M.paint_edged, "nose_lip")
    for q in (-1, 1):  # straps to hold it on
        m.box("trim", q * (a0 - 0.1) - 0.3, y0 - 0.5, z - 0.6, q * (a0 - 0.1) + 0.3, y0 + 0.5, z + 2.0, M.leather((104, 62, 34)), name="nose_strap")
        m.box("trim", q * (a0 + 0.1) - 0.28, y0 - 0.32, z + 0.2, q * (a0 + 0.1) + 0.28, y0 + 0.32, z + 0.8, BRASS, name="nose_strap")


def front_boulevard(m, f):
    """Wide, flat and crisp: a chrome brow from side to side, over fenders that come to an edge."""
    s, z = f.size, -f.len
    zj = z + f.join
    k = 0.92 if f.open else 1.0
    w = s.W * k
    shell(m, f, [sect(z, w - 0.45, f.nose - 0.15, s.sill + 0.2, s.mid - 0.4, 0.6, 0.5, 0.6, 0.2), sect(z + 0.9, w - 0.05, f.nose + 0.1, s.sill, s.mid, 0.8, 0.7, 0.9, 0.3), F.joint(f)])
    e = w - 0.55
    m.box("trim", -e, f.hi + 0.02, z - 0.55, e, f.hi + 0.42, z + 0.04, M.chrome, name="brow", split=15)
    m.box("trim", -e, f.lo - 0.42, z - 0.4, e, f.lo - 0.02, z + 0.3, M.chrome, name="brow", split=15)
    for q in (-1, 1):
        a, c = sorted((q * (e - 0.45), q * e))
        m.box("trim", a, f.lo - 0.4, z - 0.45, c, f.hi + 0.3, z + 0.3, M.chrome, name="brow")
        # the edge along the top of each fender
        x0, x1, y0, y1 = w - 1.9, w - 0.5, f.nose - 0.05, f.deck(zj)
        m.panel("body", [(q * x0, y0, z + 0.1), (q * x1, y0 + 0.75, z - 0.35), (q * x1, y1 + 0.5, zj), (q * x0, y1 + 0.1, zj)], M.paint, out=(-q * 0.4, 1, 0), name="fender_crest")
        m.panel("body", [(q * (w - 0.15), y0 - 0.9, z + 0.05), (q * x1, y0 + 0.75, z - 0.35), (q * x1, y1 + 0.5, zj), (q * (w - 0.1), y1 - 0.9, zj)], M.paint, out=(q, 0.4, 0), name="fender_crest")
        m.panel("body", [(q * x0, y0 - 0.7, z - 0.02), (q * (w - 0.15), y0 - 0.9, z - 0.02), (q * x1, y0 + 0.75, z - 0.35), (q * x0, y0, z + 0.1)], M.paint, out=(0, 0, -1), name="fender_crest")
        m.rod("trim", (q * x1, y0 + 0.86, z - 0.3), (q * x1, y1 + 0.6, zj), (0.13, 0.17), M.chrome, "crest_trim")
    m.rod("trim", (0, f.nose + 0.05, z + 0.1), (0, f.nose + 0.42, z + 0.9), (0.24, 0.16), M.chrome, "hood_strip")
    m.rod("trim", (0, f.nose + 0.42, z + 0.9), (0, f.deck(zj) + 0.4, zj), (0.24, 0.16), M.chrome, "hood_strip")


# ---------------------------------------------------------------- grilles

def grille_deuce(m, f):
    """Fine upright bars leaning out to a post in the middle."""
    z, n = -f.len, max(4, round(f.gw / 0.62))
    F.back(m, f, HOLE, 0.45)
    for q in (-1, 1):
        for i in range(n):
            x = f.gw * (i + 0.5) / n
            zz = z - 0.75 * (1 - x / f.gw)
            m.box("trim", q * x - 0.13, f.lo + 0.1, zz - 0.12, q * x + 0.13, f.hi - 0.1, zz + 0.5, M.chrome, name="grille_bar", share="deucebar")
        for y in (0.33, 0.67):
            yy = f.lo + (f.hi - f.lo) * y
            m.rod("trim", (0, yy, z - 0.5), (q * f.gw, yy, z + 0.2), (0.1, 0.12), NICKEL, "grille_cross")
    m.box("body", -0.34, f.lo - 0.05, z - 1.05, 0.34, f.hi + 0.05, z + 0.2, M.paint_edged, name="grille_post")
    F.surround(m, f, M.chrome, 0.28, 0.1)


def grille_tube(m, f):
    """Fat chrome tubes from side to side, bowed out, with a bullet in the middle."""
    z, h = -f.len, f.hi - f.lo
    F.back(m, f, HOLE)
    F.surround(m, f, M.chrome, 0.3, 0.15)
    n = max(2, min(5, round(h / 1.45)))
    for i in range(n):
        y = f.lo + h * (i + 0.5) / n
        r = min(0.42, h / n * 0.32)
        for q in (-1, 1):
            m.rod("trim", (0, y, z - 0.75), (q * f.gw * 0.6, y, z - 0.55), r, M.chrome, "grille_tube", square=False)
            m.rod("trim", (q * f.gw * 0.6, y, z - 0.55), (q * f.gw, y, z + 0.1), r, M.chrome, "grille_tube", square=False)
    y, r = (f.lo + f.hi) / 2, min(1.35, h * 0.40)
    P.lathe(m, "trim", (0, y, z), [(-2.4, 0.12), (-2.0, r * 0.55), (-1.2, r * 0.92), (-0.5, r)], 12, M.chrome, "grille_bullet")
    m.ring("trim", (0, y, z - 0.6), r, r + 0.28, 0.18, 12, M.black, 2, "grille_bullet", "bulletring")


def grille_tooth(m, f):
    """A row of great chrome teeth."""
    z, h = -f.len, f.hi - f.lo
    F.back(m, f, M.flat((44, 14, 16), 0.05, edged=False))
    F.surround(m, f, M.chrome, 0.45, 0.5)
    n = max(5, round(f.gw * 2 / 1.35))
    for i in range(n):
        x = -f.gw + 2 * f.gw * (i + 0.5) / n
        w = f.gw / n * 0.72
        m.box("trim", x - w, f.lo + 0.15, z - 0.95, x + w, f.hi - 0.15, z + 0.2, M.chrome, rot=(6, 0, 0), name="grille_tooth", share="tooth")
        m.box("trim", x - w * 0.62, f.lo + h * 0.18, z - 1.25, x + w * 0.62, f.hi - h * 0.14, z - 0.4, M.chrome, rot=(6, 0, 0), name="grille_tooth", share="toothface")


# ---------------------------------------------------------------- headlights

@lamps
def lights_bullet(m, f, q, x, y, w, h, z):
    """Chrome shells like bullets, hooded, standing well out of the nose."""
    r = min(w, h) + 0.45
    if not f.open:
        housing(m, f, q, SATIN)
        m.rod("trim", (q * x, y - r * 0.5, z + 0.5), (q * x, y - 0.1, z - 1.0), 0.4, M.chrome, "lamp_stand", square=False)
    P.lathe(m, "trim", (q * x, y, z), [(-2.2, r + 0.1), (-1.2, r), (0.4, r * 0.72), (1.4, r * 0.25)], 12, M.chrome, "bullet")
    bulb(m, q * x, y, z - 2.2, r - 0.1, core=(255, 250, 232))
    n = 7  # half a lid over the glass
    for i in range(n):
        t0, t1 = (math.radians(8 + 164 * (i + k) / n) for k in (0, 1))
        a = lambda t, zz, rr: (q * x + rr * math.cos(t), y + rr * math.sin(t), zz)
        m.panel("trim", [a(t0, z - 2.1, r + 0.2), a(t1, z - 2.1, r + 0.2), a(t1, z - 3.5, r * 0.98), a(t0, z - 3.5, r * 0.98)], M.chrome, out=(math.cos((t0 + t1) / 2), math.sin((t0 + t1) / 2), 0), name="lamp_visor")
    P.signal(m, q, q * x - 0.4, y - r - 0.75, z - 1.9, q * x + 0.4, y - r - 0.05, z - 1.2)
    m.box("lights", q * x - 0.4, y - r - 0.75, z - 1.9, q * x + 0.4, y - r - 0.05, z - 1.2, M.amber, name="turn_signal")


@lamps
def lights_frenched(m, f, q, x, y, w, h, z):
    """Sunk into the metal, at the end of a tunnel leaded in smooth."""
    r = min(w, h) - 0.1
    if not f.open:
        a, c = sorted((q * (x - w), q * (x + w)))
        m.panel("body", [(a, f.lo, z + 0.02), (c, f.lo, z + 0.02), (c, f.hi, z + 0.02), (a, f.hi, z + 0.02)], M.paint, out=(0, 0, -1), cut=lambda F_: np.hypot(F_.x - q * x, F_.y - y) > r + 0.1, name="headlight_panel")
    n = 12
    for i in range(n):
        t0, t1 = (2 * math.pi * (i + k) / n for k in (0, 1))
        a = lambda t, zz, rr: (q * x + rr * math.cos(t), y + rr * math.sin(t), zz + 0.35 * math.sin(t))
        d = (math.cos((t0 + t1) / 2), math.sin((t0 + t1) / 2))
        m.surface("body", [a(t0, z + 0.05, r + 0.55), a(t1, z + 0.05, r + 0.55), a(t1, z - 0.85, r + 0.18), a(t0, z - 0.85, r + 0.18)], M.paint, out=(*d, -0.6), name="lamp_tunnel", tol=0.3)
        m.surface("body", [a(t0, z - 0.85, r + 0.18), a(t1, z - 0.85, r + 0.18), a(t1, z + 0.9, r - 0.05), a(t0, z + 0.9, r - 0.05)], M.dark_paint, out=(-d[0], -d[1], -0.2), name="lamp_tunnel", tol=0.3)
    P.roundel(m, "lights", (q * x, y, z + 0.75), 2, -1, r, M.lens((240, 245, 252), core=(255, 255, 255)), "headlight")
    P.roundel(m, "lights", (q * x, y - r * 0.05, z + 0.60), 2, -1, r * 0.24, M.amber, "turn_signal")
    P.signal(m, q, q * x - r * 0.24, y - r * 0.29, z + 0.45, q * x + r * 0.24, y + r * 0.19, z + 0.62)


@lamps
def lights_brass(m, f, q, x, y, w, h, z):
    """Brass lanterns off a carriage, with a chimney and a bail."""
    r = min(w, h) + 0.05
    if not f.open:
        housing(m, f, q, SATIN)
    m.rod("trim", (q * x, y - r - 0.5, z + 0.7), (q * x, y - r - 0.5, z - 0.8), 0.34, BRASS, "lamp_stand", square=False)
    P.tube(m, "trim", (q * x, y, z - 1.5), (q * x, y, z + 0.4), r + 0.12, BRASS, 12, "lantern", "lantern")
    m.ring("trim", (q * x, y, z - 1.75), r - 0.3, r + 0.36, 0.28, 12, BRASS, 2, "lantern_rim", "lanternrim")
    P.roundel(m, "lights", (q * x, y, z - 1.78), 2, -1, r - 0.18, M.lens((255, 222, 150), core=(255, 250, 220)), "headlight")
    P.tube(m, "trim", (q * x, y + r, z - 0.7), (q * x, y + r + 0.9, z - 0.7), 0.55, BRASS, 8, "lantern_chimney", "chimney")
    P.tube(m, "trim", (q * x, y + r + 0.9, z - 0.7), (q * x, y + r + 1.15, z - 0.7), 0.85, BRASS, 8, "lantern_chimney")
    P.tube(m, "trim", (q * x, y - r - 0.8, z - 0.5), (q * x, y - r + 0.1, z - 0.5), 0.6, BRASS, 8, "lantern_font", "font")
    top = y + r + 2.2
    for d in (-1, 1):
        m.rod("trim", (q * x + d * (r + 0.15), y + 0.4, z - 0.4), (q * x + d * 0.6, top, z - 0.4), 0.12, BRASS, "lantern_bail")
    m.rod("trim", (q * x - 0.6, top, z - 0.4), (q * x + 0.6, top, z - 0.4), 0.12, BRASS, "lantern_bail")
    m.box("lights", q * (x + r + 0.12) - 0.2, y - 0.5, z - 0.9, q * (x + r + 0.12) + 0.2, y + 0.5, z + 0.0, M.amber, name="turn_signal")
    P.signal(m, q, q * (x + r + 0.12) - 0.2, y - 0.5, z - 0.9, q * (x + r + 0.12) + 0.2, y + 0.5, z)


# ---------------------------------------------------------------- bumpers

def nerf(m, W, y, z, d):
    """Two bent bars, and a plate between; d is -1 at the front and 1 at the back."""
    for q in (-1, 1):
        a = lambda x, yy, zz: (q * W * x, yy, z + d * zz)
        pts = [a(0.30, y + 0.5, -0.8), a(0.30, y + 0.3, 1.4), a(0.34, y + 2.4, 2.1), a(0.60, y + 2.4, 2.1), a(0.64, y + 0.3, 1.4), a(0.64, y + 0.5, -0.8)]
        pipe(m, pts, 0.42, M.chrome, "nerf_bar")
        m.rod("trim", a(0.32, y + 0.3, 1.5), a(0.62, y + 0.3, 1.5), 0.3, M.chrome, "nerf_bar", square=False)
    m.rod("trim", (-W * 0.32, y + 0.35, z + d * 1.1), (W * 0.32, y + 0.35, z + d * 1.1), 0.34, M.chrome, "spreader_bar", square=False)
    P.plate(m, 0 if d < 0 else 1, y + 1.4, z + d * 1.5)


def bumper_front_nerf(m, f):
    nerf(m, f.size.W * (1.15 if f.open else 1.0), min(f.lo - 2.9, f.size.sill + 1.0), -f.len, -1)


def bumper_rear_nerf(m, r):
    nerf(m, r.size.W, r.size.sill + 0.9, r.len, 1)


def dagmars(m, W, y, z, d, back):
    """A deep blade with two great cones on it."""
    for q in (-1, 1):
        prof = [(3.7, 0.18), (3.2, 0.62), (2.2, 1.12), (0.8, 1.42), (-0.2, 1.42)]
        P.lathe(m, "trim", (q * W * 0.42, y + 1.3, z + d * 1.0), [(d * a, r) for a, r in prof], 12, M.chrome, "bullet")
        P.lathe(m, "trim", (q * W * 0.42, y + 1.3, z + d * 1.0), [(d * 4.15, 0.12), (d * 3.95, 0.4), (d * 3.55, 0.52)], 8, M.rubber, "bullet_tip")


def bumper_front_bullet(m, f):
    s, z = f.size, -f.len
    y = s.sill + 0.9
    wrap(m, f, y, y + 2.5, 1.5, M.chrome, "trim", back=3.2)
    wrap(m, f, y + 1.05, y + 1.4, 1.62, M.dark, "trim", "bumper_groove", back=3.1, close=False)
    dagmars(m, s.W, y, z, -1, 0)
    for q in (-1, 1):
        m.box("trim", q * s.W * 0.42 - 0.6, y + 0.4, z - 1.0, q * s.W * 0.42 + 0.6, y + 1.8, z + 0.5, M.iron, name="bumper_iron")
    P.plate(m, 0, y + 1.3, z - 1.75, w=5.0 if s.W < 9 else 6.0)


def bumper_front_pan(m, f):
    """No bumper: a painted pan rolled under, with the plate let into it."""
    s, z = f.size, -f.len
    y0, y1 = s.sill - 0.2, f.lo - 0.2
    wrap(m, f, y0 + 1.1, y1, 0.45, M.paint, name="roll_pan")
    w = s.W * 0.80
    m.panel("body", [(-w, y0 + 1.1, z - 0.45), (w, y0 + 1.1, z - 0.45), (w * 0.97, y0, z + 0.7), (-w * 0.97, y0, z + 0.7)], M.paint, out=(0, -0.6, -1), name="roll_pan")
    y = (y0 + y1) / 2 + 0.5
    m.box("trim", -3.3, y - 1.0, z - 0.5, 3.3, y + 1.0, z - 0.42, M.black, name="plate_recess")
    P.plate(m, 0, y, z - 0.55, h=min(3.0, y1 - y0))


def bumper_rear_pan(m, r):
    s, z = r.size, r.len
    y0, y1 = s.sill - 0.1, s.sill + 3.7
    R.wrap(m, r, y0 + 1.1, y1, 0.45, M.paint, name="roll_pan", L=3.0)
    w = s.W * 0.84
    m.panel("body", [(-w, y0 + 1.1, z + 0.45), (w, y0 + 1.1, z + 0.45), (w * 0.97, y0, z - 0.7), (-w * 0.97, y0, z - 0.7)], M.paint, out=(0, -0.6, 1), name="roll_pan")
    y = (y0 + y1) / 2 + 0.4
    m.box("trim", -3.3, y - 1.3, z + 0.42, 3.3, y + 1.3, z + 0.5, M.black, name="plate_recess")
    P.plate(m, 1, y, z + 0.55, h=2.6)
    for q in (-1, 1):
        P.roundel(m, "trim", (q * s.W * 0.62, y0 + 1.6, z + 0.5), 2, 1, 0.75, M.void, "pipe_hole")


def bumper_rear_continental(m, r):
    """The spare outside, stood up on a long back bumper."""
    s, z = r.size, r.len
    y = s.sill + 1.0
    R.wrap(m, r, y, y + 2.1, 4.9, M.chrome, "trim", L=3.4)
    m.box("body", -s.W * 0.78, y + 1.6, z - 0.2, s.W * 0.78, y + 2.25, z + 4.3, M.paint_edged, name="gravel_pan", split=15)
    rr = min(5.0, (r.deck - y) * 0.52 + 0.6)
    cy = y + 2.0 + rr * 0.86
    P.tube(m, "body", (0, cy, z + 0.9), (0, cy, z + 3.4), rr, M.paint, 18, "spare_cover", "contic")
    m.ring("trim", (0, cy, z + 3.45), rr - 0.25, rr + 0.2, 0.22, 18, M.chrome, 2, "spare_ring", "contir")
    m.ring("trim", (0, cy, z + 0.95), rr - 0.2, rr + 0.18, 0.2, 18, M.chrome, 2, "spare_ring", "contir2")
    P.lathe(m, "trim", (0, cy, z + 3.4), [(0.0, rr * 0.52), (0.35, rr * 0.48), (0.62, rr * 0.26), (0.75, rr * 0.1)], 14, M.chrome, "hubcap")
    P.roundel(m, "trim", (0, cy, z + 4.17), 2, 1, rr * 0.12, M.flat((176, 34, 32), 0.03), "hubcap")
    for q in (-1, 1):
        m.rod("trim", (q * s.W * 0.5, y + 1.0, z - 0.6), (q * s.W * 0.5, y + 1.0, z + 4.3), 0.5, M.iron, "bumper_iron")
    P.plate(m, 1, y + 1.0, z + 5.0, h=2.0)


# ---------------------------------------------------------------- hoods

def hood_center(m, f):
    """In two halves, on a long hinge down the middle, with a pair of handles each side."""
    a, c, e = lid(m, f)
    y = lambda z: hood_y(f, z) + 0.16
    m.rod("trim", (0, y(a), a + 0.1), (0, y(c), c - 0.1), 0.2, M.chrome, "piano_hinge", square=False)
    n = max(5, round((c - a) / 1.3))
    for i in range(n):
        z = a + (c - a) * (i + 0.5) / n
        m.box("trim", -0.6, y(z) - 0.12, z - 0.07, 0.6, y(z) + 0.05, z + 0.07, M.dark, name="hinge_knuckle", share="hingeknuckle")
    for q in (-1, 1):
        for t in (0.24, 0.76):
            z = a + (c - a) * t
            yy = f.deck(z)
            m.box("trim", q * (e - 0.4) - 0.3, yy - 0.15, z - 1.0, q * (e - 0.4) + 0.3, yy + 0.25, z + 1.0, M.chrome, name="hood_handle", share="hoodhandle")
            m.rod("trim", (q * (e - 0.35), yy + 0.55, z - 0.8), (q * (e - 0.35), yy + 0.55, z + 0.8), 0.18, M.chrome, "hood_handle", square=False)


def hood_peaked(m, f):
    """Nosed and leaded smooth, but for one long ridge down the middle."""
    s, a, c = f.size, -f.len + f.join, -0.5
    e, n = s.W - (1.0 if s.tall else 1.3), 4
    zs = [a + (c - a) * i / n for i in range(n + 1)]
    h = lambda z: 1.35 * math.sin(math.pi * min(1.0, 0.94 * (z - a) / (c - a)))
    m.loft("body", [(z, [(e, f.deck(z)), (e * 0.5, hood_y(f, z, e * 0.5) + h(z) * 0.22), (0.3, hood_y(f, z) + h(z) * 0.85), (0, hood_y(f, z) + h(z))]) for z in zs], M.paint, name="hood", out=(0, 1, 0), tol=0.05, grow=1.2 / S)
    m.loft("trim", [(z, [(e - 0.4, f.deck(z) - 0.35), (0, f.deck(z) - 0.05)]) for z in zs], M.flat((58, 60, 65), 0.10, edged=False), name="hood_under", out=(0, -1, 0))


# ---------------------------------------------------------------- windshield, doors and top

def windshield_duvall(m, c):
    """Two raked panes that meet in a point, in a polished frame, for an open car."""
    scuttle(m, c)
    s = c.size
    y0, w = s.belt + 0.15, s.xb - 0.5
    H = min(6.6, (s.eave - s.belt) * 0.66)
    foot = lambda t: np.array([w * t, y0, -0.1 + 4.6 * t ** 1.5])
    head = lambda t: np.array([w * 0.86 * t, y0 + H, 3.0 + 4.0 * t ** 1.5])
    frame = M.brushed((214, 217, 224), 0.04)
    n = 3
    for q in (-1, 1):
        g = lambda v: (q * v[0], v[1], v[2])
        for i in range(n):
            a, b = i / n, (i + 1) / n
            m.surface("trim", [g(foot(a)), g(foot(b)), g(head(b)), g(head(a))], M.glass((132, 164, 180), 76, seal=0.0), out=(q * 0.5, 0.5, -1), name="windshield", tol=0.4)
            m.rod("trim", g(foot(a)), g(foot(b)), (0.34, 0.3), frame, "windshield_frame")
            m.rod("trim", g(head(a)), g(head(b)), (0.3, 0.26), frame, "windshield_frame")
        m.rod("trim", g(foot(1)), g(head(1)), (0.34, 0.3), frame, "windshield_frame")
        m.box("trim", q * w - 0.5, y0 - 0.35, foot(1)[2] - 0.8, q * w + 0.5, y0 + 0.35, foot(1)[2] + 0.8, frame, name="windshield_foot")
    m.rod("trim", foot(0), head(0), (0.42, 0.42), frame, "center_post")
    m.box("trim", -1.7, y0 + H - 1.9, head(0)[2] + 0.4, 1.7, y0 + H - 0.7, head(0)[2] + 0.8, {"*": M.chrome, "south": P.looking}, rot=(-8, 0, 0), name="rearview_mirror")


def door_shaved(m, d):
    """Everything that stuck out is gone, handles and all: it opens with a button nobody can see."""
    s = d.size
    door_skin(m, d)
    edges(m, d, [[(d.z0, s.mid + 0.4), (d.z1, s.mid + 0.4)]])
    full(m, d, frame=M.paint_edged, glass=M.glass((96, 116, 112), 104))


def door_cut(m, d):
    """Cut down to a low sweep, with a padded roll along the top instead of a window."""
    s = d.size
    door_skin(m, d)
    edges(m, d)
    card(m, d)
    n = max(3, round((d.z1 - d.z0) / 3.2))
    x = -s.W + 1.5
    for i in range(n):
        z0, z1 = d.z0 + 0.2 + (d.z1 - d.z0 - 0.4) * i / n, d.z0 + 0.2 + (d.z1 - d.z0 - 0.4) * (i + 1) / n
        m.rod("trim", (x, s.belt + 0.1, z0), (x, s.belt + 0.1, z1), (0.62, 0.95), hide(MAIN), "door_roll", square=False)
    m.rod("trim", (-s.W + 0.05, s.belt - 0.9, d.z0 + 0.3), (-s.W + 0.05, s.belt - 0.9, d.z1 - 0.3), 0.15, M.chrome, "door_trim")
    if not d.fixed:
        m.box("trim", -s.W + 2.2, s.belt - 1.0, d.z1 - 4.4, -s.W + 2.7, s.belt - 0.6, d.z1 - 1.6, M.leather((104, 62, 34)), name="door_strap")
        P.handle(m, s.W - 0.15, s.belt - 2.6, d.z1 - 2.6, 2.2, M.chrome, "trim", side=-1)


def padded(F_, rgba):
    """Stuffed canvas, cream, a little loose."""
    M.cloth((232, 224, 204), (222, 213, 190), 0.5)(F_, rgba)
    rgba[..., :3] *= (0.93 + 0.12 * noise(F_.P, 2.2, 61))[..., None]


def roof_carson(m, c):
    """A thick padded top in cream canvas, that lifts off in one piece."""
    s = c.size
    roof_skin(m, c, padded, "trim", lift=0.7, liner=hide(INSERT))
    z0 = c.head[0]
    for q in (-1, 1):  # fat round edges
        m.rod("trim", (q * (s.xr - 0.1), s.eave + 0.15, z0 + 0.5), (q * (s.xr - 0.1), s.eave + 0.15, c.len), 0.62, padded, "top_roll", square=False)
        m.rod("trim", (q * (s.xr + 0.42), s.eave - 0.15, z0 + 0.6), (q * (s.xr + 0.42), s.eave - 0.15, c.len), 0.13, M.leather((104, 62, 34)), "top_piping")
        m.box("trim", q * (s.xr - 2.8) - 0.09, s.roof + 0.62, z0 + 2.4, q * (s.xr - 2.8) + 0.09, s.roof + 0.82, c.len, M.leather((196, 186, 160)), name="top_seam", split=14)
    m.rod("trim", (-s.xr + 0.2, s.eave + 0.1, z0 + 0.15), (s.xr - 0.2, s.eave + 0.1, z0 + 0.15), 0.55, padded, "top_roll", square=False)
    m.box("trim", -s.xr + 1.0, s.eave - 0.55, z0 - 0.1, s.xr - 1.0, s.eave - 0.2, z0 + 0.6, M.chrome, name="header_latch", split=15)


# ---------------------------------------------------------------- behind the doors

def domed(r, z0, h, w=0.84, n=6, last=-0.2):
    """The cross-sections of a lid that swells up over the trunk: h(t) is how high its middle stands off the deck, t from its front edge to its back."""
    s, L = r.size, r.len - 0.25
    secs = []
    for i in range(n + 1):
        t = i / n
        z = z0 + (L - z0) * t
        y, k = R.deck(r, z), h(t)
        x = s.W * w * (1 - 0.10 * t * t)
        secs.append((z, [(x, y + 0.05 + last * t), (x * 0.86, y + 0.12 + k * 0.62), (x * 0.52, y + 0.2 + k * 0.94), (0, y + 0.25 + k)]))
    return secs


def dome(m, secs, bone="leaf_paint"):
    """Such a lid, closed at both ends."""
    m.loft(bone, secs, M.paint, name="trunk", tol=0.05, out=(0, 1, 0), grow=1.2 / S)
    for (z, p), d in ((secs[0], -1), (secs[-1], 1)):
        ring = p + [(-x, y) for x, y in reversed(p[:-1])]
        if max(y for _, y in p) - p[0][1] > 0.3:
            m.panel(bone, [(x, y, z) for x, y in ring], M.paint, out=(0, 0, d), name="trunk")


def coupe_glass(r):
    """Where the foot of a coupe's back window is."""
    return min(max(4.6, r.len * 0.30), 9.0)


def coupe_lid(r, n=6):
    """A lid that rolls down to the bumper."""
    return domed(r, coupe_glass(r) + 0.4, lambda t: (0.15 + 1.5 * math.sin(math.pi * min(1.0, 0.10 + t * 0.86))) * (0.75 if r.size.heavy else 1.0), n=n)


def turtle_lid(r, n=6):
    """And a high round one, straight behind the seats."""
    return domed(r, 2.6, lambda t: (0.5 + 1.9 * math.sin(math.pi * min(1.0, 0.16 + t * 0.80))) * (0.75 if r.size.heavy else 1.0), n=n)


def beside(m, r, b, z0):
    """What's left of the deck either side of such a lid."""
    zs = [z0] + [z for z, _ in b.secs if z > z0 + 0.3]
    m.loft("body", [(z, [tuple(b.section(z)[4]), (r.size.W * 0.68, b.section(z)[4][1] - 0.02)]) for z in zs], M.paint, name="deck_side", out=(0, 1, 0), tol=0.05, grow=1.2 / S)


def rear_coupe(m, r):
    """Upright glass no bigger than a letterbox, and a lid that rolls down to the bumper."""
    s, L = r.size, r.len
    b = R.lower(m, r, round_=s.W * 0.03)
    H = s.eave - s.belt
    g = coupe_glass(r)
    pts = [(1.7, s.eave - 0.1), (2.7, s.belt + H * 0.80), (g - 0.5, s.belt + H * 0.36), (g, R.deck(r, g) + 0.15)]
    R.shelf(m, r, g - 0.6)
    h = R.cab(m, r, pts[0][0])
    R.roof_tail(m, r, 1.7, 1.7)
    o = [(R.FRONT, s.belt - 0.9), (R.FRONT, s.eave), (0.0, s.eave)] + pts + R.hem(r, g)
    R.pillar(m, h, o, [[(R.FRONT + 1.0, s.belt + 1.7), (R.FRONT + 1.0, s.eave - 1.9), (0.7, s.eave - 1.9), (1.6, s.belt + H * 0.55), (1.6, s.belt + 1.7)]])
    for a, c, big in ((pts[1], pts[0], 0), (pts[2], pts[1], 1), (pts[3], pts[2], 0)):
        if big:
            R.screen(m, h, a, c, pillar_w=s.W * 0.42)
            for q in (-1, 1):
                x = h.x(a[1]) - s.W * 0.42
                m.rod("up_trim", (q * x, a[1] + 0.2, a[0] - 0.02), (q * (x - (h.x(a[1]) - h.x(c[1]))), c[1] - 0.2, c[0] - 0.02), 0.16, M.chrome, "window_trim")
        else:
            h.across(a, c, "up_paint", M.paint, name="rear_curve")
        for q in (-1, 1):
            m.rod("up_paint", h.at(*a, -0.15, q), h.at(*c, -0.15, q), 0.34, M.paint, "rear_curve")
    R.lid(m, r, b, 0.0, g + 0.4, "body")
    R.tray(m, r, 0.0)
    dome(m, coupe_lid(r))
    R.lining(m, r, g + 0.8, L - 0.8, s.W * 0.76)
    beside(m, r, b, g + 0.4)
    for q in (-1, 1):
        m.box("trim", q * s.W * 0.55 - 0.55, R.deck(r, g) + 0.2, g + 0.1, q * s.W * 0.55 + 0.55, R.deck(r, g) + 1.0, g + 1.2, M.chrome, name="lid_hinge", share="lidhinge")
    m.box("leaf_trim", -0.8, R.deck(r, L) + 0.2, L - 0.5, 0.8, R.deck(r, L) + 0.7, L + 0.12, M.chrome, name="lid_handle")
    side_seams(m, [], faint=[[(R.FRONT, s.belt - 2.4), (L - 0.5, r.deck - 2.2)]])


def rear_turtle(m, r):
    """A roadster's: a high round deck straight behind the seats, and under a roof, a little cab with an oval window."""
    s, L = r.size, r.len
    b = R.lower(m, r, round_=s.W * 0.03)
    h = R.cab(m, r, 0.9)
    top, foot = (0.9, s.eave - 0.1), (1.5, s.belt + 0.2)
    R.roof_tail(m, r, 0.9, 0.9)
    R.pillar(m, h, [(R.FRONT, s.belt - 0.9), (R.FRONT, s.eave), (0.0, s.eave), top, foot, (foot[0], s.belt - 0.9)])
    cy, a, bb = (top[1] + foot[1]) / 2 + 0.6, s.W * 0.42, (top[1] - foot[1]) * 0.26
    oval = lambda F_: (F_.x / a) ** 2 + ((F_.y - cy) / bb) ** 2
    h.across(foot, top, "up_paint", M.paint, cut=lambda F_: oval(F_) > 1, name="cab_back")
    h.across(foot, top, "up_trim", LINING, out=-0.4, cut=lambda F_: oval(F_) > 1, name="cab_lining")
    h.across(foot, top, "up_trim", M.glass(), out=-0.2, cut=lambda F_: oval(F_) <= 1.02, name="rear_window")
    zc = lambda y: foot[0] + (top[0] - foot[0]) * (y - foot[1]) / (top[1] - foot[1])
    n = 14
    for i in range(n):
        t0, t1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n
        p, q = (math.cos(t0) * a, cy + math.sin(t0) * bb), (math.cos(t1) * a, cy + math.sin(t1) * bb)
        m.rod("up_trim", (*p, zc(p[1]) + 0.06), (*q, zc(q[1]) + 0.06), 0.18, M.chrome, "window_ring")
    m.box("body", -s.W + 1.1, s.floor, 0.4, s.W - 1.1, s.belt + 0.2, 0.9, M.paint, name="cab_back", split=15)
    m.box("trim", -s.W + 1.4, s.floor, -0.1, s.W - 1.4, s.belt, 0.4, M.soft, name="bulkhead", split=15)
    R.lid(m, r, b, 0.0, 2.6, "body")
    R.tray(m, r, 1.0)
    beside(m, r, b, 2.6)
    dome(m, turtle_lid(r))
    R.lining(m, r, 3.2, L - 0.8, s.W * 0.76)
    for x in (-0.42, 0.42):  # straps over it, and a handle
        z = 2.9
        m.box("trim", s.W * x - 0.5, R.deck(r, z) + 0.3, z - 0.5, s.W * x + 0.5, R.deck(r, z) + 1.3, z + 0.5, M.chrome, name="lid_hinge", share="lidhinge")
    m.box("leaf_trim", -0.8, R.deck(r, L) + 0.2, L - 0.5, 0.8, R.deck(r, L) + 0.7, L + 0.12, M.chrome, name="lid_handle")
    side_seams(m, [], faint=[[(R.FRONT, s.belt - 2.4), (L - 0.5, r.deck - 2.2)]])


# ---------------------------------------------------------------- taillights

@R.lamps
def taillights_teardrop(m, r, q, x, y, w, h, z):
    """Glass drops in chrome, each with a blue dot in it."""
    k, x = min(w, h * 0.82, 1.35), x + w * 0.35
    cy = y + h - k * 0.9
    drop = lambda g, zz: [(q * x + g * k * math.sin(t), cy + g * k * math.cos(t), zz) for t in np.radians(np.linspace(-112, 112, 9))] + [(q * x, cy - k * (g * 1.3 + 0.75), zz)]
    m.panel("trim", drop(1.25, z + 0.28), M.chrome, out=(0, 0, 1), name="taillight_rim")
    m.panel("lights", drop(0.98, z + 0.46), M.red, out=(0, 0, 1), name="taillight")
    P.roundel(m, "lights", (q * x, cy + 0.05, z + 0.55), 2, 1, k * 0.26, M.flat((60, 110, 240), 0.0, edged=False), "blue_dot")
    for a, b in zip(drop(1.25, z - 0.1), drop(1.25, z - 0.1)[1:]):
        m.panel("trim", [a, b, (b[0], b[1], z + 0.28), (a[0], a[1], z + 0.28)], M.chrome, out=(a[0] + b[0] - 2 * q * x, a[1] + b[1] - 2 * cy, 0), name="taillight_rim")
    m.box("lights", q * (x - k * 1.9) - 0.42, cy - 0.42, z - 0.1, q * (x - k * 1.9) + 0.42, cy + 0.42, z + 0.3, M.amber, name="turn_signal")
    P.signal(m, q, q * (x - k * 1.9) - 0.42, cy - 0.42, z - 0.1, q * (x - k * 1.9) + 0.42, cy + 0.42, z + 0.3)


@R.lamps
def taillights_triple(m, r, q, x, y, w, h, z):
    """Three round ones a side, in a chrome frame right across."""
    s = r.size
    x1, k = r.t1, 3
    p = min((x1 - s.W * 0.20) / k, 2 * h - 0.2)
    rr = p / 2 - 0.12
    a, c = R.span(q, x1 - p * k - 0.25, x1 + 0.3)
    yy = y + 0.1
    m.box("trim", a, yy - p / 2 - 0.22, z - 0.3, c, yy + p / 2 + 0.22, z + 0.14, M.flat((38, 39, 43), 0.05), name="taillight_panel")
    for t in (yy - p / 2 - 0.26, yy + p / 2 + 0.06):
        m.box("trim", a, t, z - 0.3, c, t + 0.22, z + 0.34, M.chrome, name="taillight_trim")
    m.box("trim", *R.span(q, x1 + 0.15, x1 + 0.4)[:1], yy - p / 2 - 0.26, z - 0.3, R.span(q, x1 + 0.15, x1 + 0.4)[1], yy + p / 2 + 0.28, z + 0.34, M.chrome, name="taillight_trim")
    for i in range(k):
        cx = q * (x1 - p * (i + 0.5))
        m.ring("trim", (cx, yy, z + 0.3), rr - 0.22, rr + 0.02, 0.2, 12, M.chrome, 2, "taillight_rim", "triplerim")
        P.roundel(m, "lights", (cx, yy, z + 0.42), 2, 1, rr - 0.12, M.red if i != 1 else M.reverse, "taillight" if i != 1 else "reverse_lamp")
        if i != 1:
            P.roundel(m, "trim", (cx, yy, z + 0.47), 2, 1, rr * 0.26, M.chrome, "taillight_bullet")
    cx = q * (x1 - p * 0.5)
    P.signal(m, q, cx - rr * 0.7, yy - rr * 0.7, z + 0.1, cx + rr * 0.7, yy + rr * 0.7, z + 0.5)


@R.lamps
def taillights_lantern(m, r, q, x, y, w, h, z):
    """A pair of brass lanterns with red glass."""
    k, x = min(w * 0.72, h * 0.62, 1.2), x + w * 0.3
    m.rod("trim", (q * x, y - h * 0.8, z - 0.4), (q * x, y - h * 0.8, z + 1.2), 0.26, BRASS, "lantern_arm")
    a, c = R.span(q, x - k, x + k)
    y0, y1 = y - h * 0.8, y + h * 0.55
    m.box("trim", a, y0, z + 0.2, c, y0 + 0.4, z + 0.2 + 2 * k, BRASS, name="lantern")
    m.box("trim", a, y1 - 0.3, z + 0.2, c, y1, z + 0.2 + 2 * k, BRASS, name="lantern")
    for xx in (a + 0.12, c - 0.12):
        for zz in (z + 0.32, z + 0.08 + 2 * k):
            m.rod("trim", (xx, y0 + 0.3, zz), (xx, y1 - 0.2, zz), 0.13, BRASS, "lantern_post")
    m.box("lights", a + 0.2, y0 + 0.4, z + 0.4, c - 0.2, y1 - 0.3, z + 2 * k, M.red, name="taillight")
    P.tube(m, "trim", (q * x, y1, z + 0.2 + k), (q * x, y1 + 0.55, z + 0.2 + k), k * 0.6, BRASS, 8, "lantern_chimney", "tailchimney")
    P.tube(m, "trim", (q * x, y1 + 0.55, z + 0.2 + k), (q * x, y1 + 0.78, z + 0.2 + k), k * 0.85, BRASS, 8, "lantern_chimney")
    m.box("lights", q * (x - k - 0.9) - 0.4, y - 0.4, z - 0.1, q * (x - k - 0.9) + 0.4, y + 0.4, z + 0.32, M.amber, name="turn_signal")
    P.signal(m, q, q * (x - k - 0.9) - 0.4, y - 0.4, z - 0.1, q * (x - k - 0.9) + 0.4, y + 0.4, z + 0.32)


def mirror_peep(m):
    """A little round one on a bent arm, clamped to the door's top."""
    m.box("trim", -0.35, -0.9, -0.5, 0.45, 0.15, 0.5, M.chrome, name="mirror_clamp")
    pipe(m, [(0.0, 0.0, 0), (-1.1, 0.5, -0.1), (-1.6, 1.6, -0.2), (-1.4, 2.5, -0.2)], 0.17, M.chrome, "mirror_arm")
    P.lathe(m, "trim", (-1.4, 3.3, 0), [(-0.75, 0.2), (-0.45, 0.72), (0.0, 0.98), (0.25, 0.98)], 12, M.chrome, "mirror")
    P.roundel(m, "trim", (-1.4, 3.3, 0.28), 2, 1, 0.9, P.looking, "mirror_glass")


# ---------------------------------------------------------------- rims

def spokes(R0, R1, count, twist, light, dark, wide=0.13):
    """Round wire laced from a hub to a rim: see-through between."""
    def f(F_, rgba):
        rr, th = P.polar(F_, ZERO)
        seg = 2 * math.pi / count
        k = np.clip((rr - R0) / (R1 - R0), 0, 1)
        d = np.full(rr.shape, 9.0)
        for s in (-1, 1):
            t = th + s * twist * seg * k
            d = np.minimum(d, np.abs((t + seg / 2) % seg - seg / 2) * rr)
        rgba[..., :3] = np.where(d[..., None] < wide * 0.55, np.array(light, float), np.array(dark, float))
        rgba[..., 3] = np.where(d < wide, 255, 0)
    return f


def cone(m, bone, x0, r0, x1, r1, mat, n=12, name="wire_spokes", grow=0.6 / S):
    """A cone about the axle, from (x0, r0) at the hub to (x1, r1) at the rim."""
    for i in range(n):
        t0, t1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n
        a = lambda t, x, r: (x, r * math.cos(t), r * math.sin(t))
        m.panel(bone, [a(t0, x0, r0), a(t1, x0, r0), a(t1, x1, r1), a(t0, x1, r1)], mat, out=(-1, 0, 0), name=name, grow=grow)


def knock_off(m, r, x, mat, wings=2, chip=None):
    """The nut in the middle, with ears to hit it by."""
    q = rim(r) * 0.2
    P.tube(m, "trim", (x - 0.55, 0, 0), (x + 0.3, 0, 0), q, mat, 8, "knock_off", "knock%s" % wings)
    if wings:
        for i in range(wings):
            with m.placed((360.0 * i / wings, 0, 0)):
                m.box("trim", x - 0.72, 0, -q * 0.36, x - 0.34, q * 2.5, q * 0.36, mat, rot=(0, 0, -9), pivot=(x - 0.5, 0, 0), name="knock_ear", share="knockear")
    P.roundel(m, "trim", (x - 0.6, 0, 0), 0, -1, q * 0.72, chip or mat, "knock_off")


FACE = -1.42  # what's further in than this is behind the brakes


def laced(count, twist, wire, lip, nut, bone="trim", wings=2, chip=None, deep=1.9, wide=0.17, hub_mat=None):
    """A wire wheel: two cones of spokes, that stand out to the hub on a narrow one and in from a deep lip on a wide one."""
    def f(m, r):
        R0, h = rim(r), D.TREAD[r] / 2
        k = (r / 5) ** 0.8
        n = 12 if r < 6.5 else 16
        barrel(m, r, 0.4, "trim" if bone == "trim" else bone, lip if bone == "trim" else None, lip)
        light, dark = wire
        e = min(FACE, deep * k - h)  # where they meet the rim
        x = min(-h + 0.3, e - 0.75 * k)  # and the hub
        cone(m, bone, x, R0 * 0.20, e, R0 * 0.97, spokes(R0 * 0.2, R0, count, twist, light, dark, wide * k), n, grow=0.02)
        cone(m, bone, min(FACE, x + 0.9 * k), R0 * 0.24, e + 0.08, R0 * 0.97, spokes(R0 * 0.2, R0, count, -twist * 0.8, dark, dark, wide * k), n, grow=0.02)
        P.tube(m, "trim", (x - 0.2 * k, 0, 0), (0, 0, 0), R0 * 0.21, hub_mat or lip, 8, "wire_hub", "lacedhub")
        knock_off(m, r, x - 0.15 * k, nut, wings, chip)
    return "wheel", f


BRIGHT, SHADE = (226, 229, 236), (140, 144, 154)


def salt(m, r):
    """A plain spun disc over the whole wheel."""
    R0, h = rim(r), D.TREAD[r] / 2
    barrel(m, r, 0.2, lip=M.brushed((214, 217, 224)))

    def spun(F_, rgba):
        rr, th = P.polar(F_, ZERO)
        k = 0.86 + 0.10 * np.cos(2 * th - 0.9) + 0.035 * np.sin(rr * 26)
        k = np.where(np.abs(rr - R0 * 0.88) < 0.09, 0.62, k)
        rgba[..., :3] = np.array([232, 234, 240.0]) * k[..., None]
    n = 16
    cone(m, "trim", -h - 0.75, 0.02, -h - 0.1, R0 * 0.98, spun, n, "moon_disc")
    for i in range(3):
        t = 2 * math.pi * (i + 0.25) / 3
        a, b = R0 * 0.8 * math.cos(t), R0 * 0.8 * math.sin(t)
        m.box("trim", -h - 0.42, a - 0.17, b - 0.17, -h - 0.1, a + 0.17, b + 0.17, M.flat((90, 93, 100), 0.03), name="disc_screw", share="discscrew")


def artillery(m, r):
    """Twelve turned spokes of hickory in a steel rim, as cannons had, and the first cars."""
    R0, h = rim(r), D.TREAD[r] / 2
    k = (r / 5) ** 0.7
    barrel(m, r, 0.6)
    x = min(FACE - 0.05, 0.75 * k - h)
    wood = M.wood((196, 142, 82))
    m.ring("trim", (x + 0.1, 0, 0), R0 * 0.86, R0 * 0.99, 0.42 * k, 12 if r < 6.5 else 16, wood, 0, "felloe", "felloe")
    n = 10
    for i in range(n):
        t = 2 * math.pi * i / n
        a = lambda q: (x, q * R0 * math.cos(t), q * R0 * math.sin(t))
        m.rod("trim", a(0.24), a(0.58), 0.30 * k, wood, "wood_spoke", share="spokein", square=False, roll=0.0)
        m.rod("trim", a(0.56), a(0.88), 0.22 * k, wood, "wood_spoke", share="spokeout", square=False)
    P.tube(m, "trim", (x - 0.45 * k, 0, 0), (x + 0.6 * k, 0, 0), R0 * 0.32, M.flat((52, 54, 60), 0.05), 10, "wheel_hub", "artilleryhub")
    P.tube(m, "trim", (x - 1.0 * k, 0, 0), (x - 0.45 * k, 0, 0), R0 * 0.19, BRASS, 10, "hub_cap", "artillerycap")
    for i in range(6):
        t = 2 * math.pi * (i + 0.5) / 6
        a, b, e = R0 * 0.26 * math.cos(t), R0 * 0.26 * math.sin(t), 0.12 * k
        m.box("trim", x - 0.62 * k, a - e, b - e, x - 0.4 * k, a + e, b + e, M.steel, name="hub_bolt", share="hubbolt")


def smoothie(m, r):
    """A plain painted steel wheel, with a trim ring and half a moon in the middle."""
    R0, h = rim(r), D.TREAD[r] / 2
    k = (r / 5) ** 0.7
    barrel(m, r, 0.5, lip=M.chrome)

    def face(F_, rgba):
        rr, _ = P.polar(F_, ZERO)
        M.brushed(PAINT, 0.03, edged=False)(F_, rgba)
        rgba[..., :3] *= (0.96 - 0.12 * smooth(0.55, 0.72, rr / R0) + 0.12 * smooth(0.72, 0.84, rr / R0))[..., None]
    x = min(FACE, 1.3 * k - h)
    cone(m, "body", x - 0.4, R0 * 0.3, x, R0 * 0.80, face, 16, "rim_face")
    cone(m, "trim", x - 0.05, R0 * 0.78, -h - 0.02, R0 * 0.99, M.chrome, 16, "trim_ring")
    cone(m, "trim", x - 1.05 * k, 0.02, x - 0.82 * k, R0 * 0.26, M.chrome, 10, "baby_moon")
    cone(m, "trim", x - 0.82 * k, R0 * 0.26, x - 0.3 * k, R0 * 0.40, M.chrome, 10, "baby_moon")


def cheater(m, r):
    """A slick with a pie crust for a shoulder, and a white line."""
    h = D.TREAD[r] * 1.14 / 2
    tire("slick", band=(0.44, 0.66, (228, 226, 218)), wide=1.14, square=0.1)[1](m, r)
    n = round_(r) * 2
    for i in range(n):
        with m.placed((-360.0 * (i + 0.5) / n, 0, 0)):
            for s in (-1, 1):
                m.box("trim", s * h - 0.1, r - 0.62, -0.2 * r / 5, s * h + 0.14, r - 0.06, 0.2 * r / 5, M.flat((44, 44, 47), 0.05), name="pie_crust", share="piecrust%d" % s)


# ---------------------------------------------------------------- the engine, and what goes on it

def engine_flathead(m):
    """A V8 with its valves down in the block: two flat ribbed heads, studded all over, and a hose out of the middle of each."""
    L, green = 7.8, coated((66, 104, 78), 0.08)
    bottom(m, L, 6.2, 3.6, green, top=4.6)
    m.box("trim", -2.0, 3.4, -L / 2 + 0.3, 2.0, 4.4, L / 2 - 0.3, green, name="valley")
    for s in (-1, 1):
        with m.placed((0, 0, -s * 45), (0, 1.4, 0)):
            m.box("trim", -1.9, 2.0, -L / 2 + 0.1, 1.9, 4.5, L / 2 - 0.1, green, name="cylinder_bank")
            m.box("trim", -2.0, 4.5, -L / 2, 2.0, 5.1, L / 2, {"*": ALU, "up": M.on(ALU, fins((200, 203, 210), (118, 121, 128), 0.55))}, name="cylinder_head")
            for i in range(6):  # its ribs
                m.box("trim", -1.7 + i * 0.68 - 0.11, 5.1, -L / 2 + 0.4, -1.7 + i * 0.68 + 0.11, 5.5, L / 2 - 0.4, NICKEL, name="head_fin", share="headfin")
            for i in range(4):
                z = -L / 2 + (i + 0.5) * L / 4
                for x in (-1.85, 1.85):
                    bolt(m, x, 5.2, z - 0.8, 1, 0.22, M.chrome)
                m.rod("leaf_trim", (0.0, 5.1, z + 0.5), (0.0, 6.1, z + 0.5), 0.2, WHITE, "spark_plug")  # (drawn by the game in a car, one by one)
            P.tube(m, "trim", (0, 5.1, -0.6), (0, 6.1, -0.6), 0.55, ALU, 8, "water_neck", "waterneck")
        # out of the middle of each head and forward to the radiator
        c = math.radians(45)
        x, y = s * (6.1 - 1.4) * math.sin(c), 1.4 + (6.1 - 1.4) * math.cos(c)
        pipe(m, [(x, y, -0.6), (x * 0.95, y + 0.7, -1.4), (x * 0.72, y + 1.0, -L / 2 - 0.6), (x * 0.6, y + 1.0, -L / 2 - 2.2)], 0.42, HOSE, "radiator_hose")
        for i in range(3):  # three pipes for four cylinders: the middle two share one
            z = -2.6 + i * 2.6
            m.box("trim", s * 3.0 - 0.6, 2.0, z - 0.55, s * 3.0 + 0.6, 3.0, z + 0.55, M.iron, name="exhaust_port")
    P.tube(m, "trim", (-1.2, 4.4, -L / 2 + 0.8), (-1.2, 5.6, -L / 2 + 0.8), 0.7, M.chrome, 8, "oil_filler")
    P.tube(m, "trim", (-1.2, 5.6, -L / 2 + 0.8), (-1.2, 6.0, -L / 2 + 0.8), 0.5, M.black, 8, "oil_cap", "oil_cap")


def intake_triple(m):
    """Three carburetors in a row, a chrome hat on each."""
    m.box("trim", -1.7, 0, -3.3, 1.7, 0.55, 3.3, NICKEL, name="intake_manifold")
    for z in (-2.2, 0.0, 2.2):
        m.box("trim", -0.95, 0.55, z - 0.8, 0.95, 1.5, z + 0.8, M.flat((202, 178, 118), 0.07), name="carburetor")
        m.box("trim", 0.95, 0.7, z - 0.45, 1.4, 1.25, z + 0.45, M.flat((190, 166, 108), 0.07), name="float_bowl")
        P.tube(m, "trim", (0, 1.5, z), (0, 2.0, z), 0.92, M.slats((230, 228, 218), (150, 148, 140), 0.4), 10, "air_cleaner", "triplehat")
        P.tube(m, "trim", (0, 2.0, z), (0, 2.25, z), 1.05, NICKEL, 10, "air_cleaner")
        bolt(m, 0, 2.36, z, 1, 0.2, M.chrome)
    m.rod("trim", (-1.25, 1.2, -2.8), (-1.25, 1.2, 2.8), 0.12, M.chrome, "linkage")
    for z in (-2.2, 0.0, 2.2):
        m.rod("trim", (-1.25, 1.2, z), (-0.9, 1.0, z + 0.3), 0.1, M.chrome, "linkage")
    m.rod("trim", (1.5, 1.0, -2.6), (1.5, 1.0, 2.6), 0.13, M.flat((190, 40, 40), 0.03), "fuel_line")


def intake_scoop(m):
    """A bug catcher: a great polished scoop with three butterflies in its mouth."""
    m.box("trim", -2.1, 0, -2.6, 2.1, 0.6, 2.8, NICKEL, name="intake_manifold")
    y0, w = 0.6, 2.6
    top = [(-3.4, 3.7), (-1.0, 4.1), (1.4, 3.6), (3.2, 1.6)]  # (z, y) back over the top
    for (z0, a), (z1, b) in zip(top, top[1:]):
        m.panel("trim", [(-w, a, z0), (w, a, z0), (w, b, z1), (-w, b, z1)], NICKEL, out=(0, 1, 0.2), name="scoop")
    for q in (-1, 1):
        m.panel("trim", [(q * w, y0, -3.4)] + [(q * w, y, z) for z, y in top] + [(q * w, y0, 3.2)], NICKEL, out=(q, 0, 0), name="scoop")
    m.panel("trim", [(-w, y0, 3.2), (w, y0, 3.2), (w, 1.6, 3.2), (-w, 1.6, 3.2)], NICKEL, out=(0, 0, 1), name="scoop")
    m.box("trim", -w + 0.2, y0 + 0.2, -2.9, w - 0.2, 3.6, -2.6, HOLE, name="scoop_mouth")
    for x in (-1.62, 0.0, 1.62):
        P.roundel(m, "trim", (x, 2.15, -3.0), 2, -1, 0.74, M.brushed((206, 168, 92)), "butterfly")
        m.ring("trim", (x, 2.15, -3.15), 0.72, 0.92, 0.2, 10, M.black, 2, "butterfly", "butterflyring")
    m.rod("trim", (-2.4, 2.15, -3.2), (2.4, 2.15, -3.2), 0.12, M.chrome, "butterfly_shaft")
    for q in (-1, 1):
        m.rod("trim", (q * w, y0 + 0.2, -3.4), (q * w, 3.7, -3.4), 0.2, M.chrome, "scoop_lip")
    m.rod("trim", (-w, 3.7, -3.4), (w, 3.7, -3.4), 0.2, M.chrome, "scoop_lip")


# ---------------------------------------------------------------- pipes

def exhaust_lakes(m, f):
    """Chrome pipes down the side under the doors, with a cap on the end that comes off for the drag strip."""
    s = f.size
    headers(m, f, M.chrome, 0.42, (-1, 1))
    y, x = low(f) + 0.1, s.W + 0.55
    a, b = side_run(f)
    ze = f.engine
    for q in (-1, 1):
        pipe(m, [(q * 4.8, heights(f) + 0.6, ze + 5.4), (q * (s.W - 1.8), y, a - 2.4), (q * x, y, a)], 0.5, M.chrome)
        P.lathe(m, "trim", (q * x, y, 0), [(a, 0.5), (a + 1.6, 0.95), (b - 0.6, 0.95)], 10, M.chrome, "lake_pipe")
        P.tube(m, "trim", (q * x, y, b - 0.6), (q * x, y, b + 0.2), 1.12, M.chrome, 10, "lake_cap", "lakecap")
        P.roundel(m, "trim", (q * x, y, b + 0.24), 2, 1, 0.8, M.brushed((150, 153, 160)), "lake_cap")
        for i in range(3):
            t = 2 * math.pi * i / 3 + 0.5
            m.box("trim", q * x + 0.92 * math.cos(t) - 0.16, y + 0.92 * math.sin(t) - 0.16, b + 0.18, q * x + 0.92 * math.cos(t) + 0.16, y + 0.92 * math.sin(t) + 0.16, b + 0.42, M.steel, name="cap_bolt", share="capbolt")
        for z in (a + 2.4, b - 2.2):
            m.box("trim", q * (x - 0.9) - 0.9, y - 0.2, z - 0.35, q * (x - 0.9) + 0.9, y + 0.25, z + 0.35, M.chrome, name="exhaust_hanger")


def cone_end(f):
    """Where the great cones of the headers start and end, on the right."""
    back, long = (5.0, 3.2) if f.rear_engine else (9.0, 4.6)
    end = np.array([min(f.size.W + 1.4, f.on.track - 1.0), max(1.6, low(f) + 0.6), f.engine + back])
    return end, end + [0.5, -0.1, long]


def exhaust_headers(m, f):
    """Four pipes a side sweeping down off the engine into one great open cone, and that's all there is of it."""
    y, ze = heights(f) + 3.8, f.engine
    end, tip = cone_end(f)
    out = end[0]
    for q in (-1, 1):
        g = lambda p: (q * p[0], p[1], p[2])
        for i in range(4):
            z = ze - 3.3 + i * 2.1
            e = end + [0.35 * (i % 2) - 0.2, 0.35 * (i // 2) - 0.2, 0]
            pipe(m, [g((4.5, y, z)), g((6.0, y - 0.1, min(z + 0.3, e[2] - 1.0))), g((out - 1.4, y - 2.2, min(z + 1.6, e[2] - 0.5))), g(e)], 0.5, M.chrome, "header")
            m.box("trim", q * 4.5 - 0.25, y - 0.7, z - 0.7, q * 4.5 + 0.25, y + 0.7, z + 0.7, M.iron, name="port_flange", share="flange")
        P.tube(m, "trim", g(end), g(tip), 1.0, M.chrome, 10, "collector", None, r0=0.7)
        m.rod("trim", g(end - [0, 0, 0.3]), g(end + (tip - end) * 0.25), 1.0, M.chrome, "collector", square=False)
        P.roundel(m, "trim", (q * tip[0], tip[1], tip[2] - 0.5), 2, 1, 0.75, M.void, "collector")


def pipe_ends(f):
    """For custom_extras.places: the ends of these two."""
    end, tip = cone_end(f)
    return {"exhaust_lakes": [("back", q * (f.size.W + 0.55), low(f) + 0.1, side_run(f)[1] + 0.2) for q in (-1, 1)],
            "exhaust_headers": [("back", q * float(tip[0]), float(tip[1]), float(tip[2])) for q in (-1, 1)]}


# ---------------------------------------------------------------- underneath

def suspension_dropped(m, s):
    """A drilled and plated beam with its middle dropped, one spring across the car, and hairpins to hold it square."""
    k = 1.7 if s.r > 10 else 1.0
    x = s.track - 2.2 * k ** 0.5
    drop, up = 1.9 * k, 2.6 * k
    beam = coated((206, 209, 216), 0.03, holes=1.7)
    for q in (-1, 1):
        pts = [(q * x, 0.6, 0), (q * (x - 1.1), 0.3, 0), (q * (x - 2.8), -drop, 0), (0, -drop - 0.15, 0)]
        for a, b in zip(pts, pts[1:]):
            m.rod("trim", a, b, (0.62 * k, 0.4 * k), beam, "dropped_axle")
        P.tube(m, "trim", (q * x, -1.3, 0), (q * x, 1.7, 0), 0.62, NICKEL, 8, "king_pin", "kingpin")
        P.tube(m, "trim", (q * x, 0, 0), (q * (s.track - 0.6), 0, 0), 0.75, M.steel, 8, "hub", "hub")
        # a leaf spring right across, humped in the middle
        for i in range(4):
            r = 1 - 0.2 * i
            y0, y1 = 0.2 + 0.32 * i, up * 0.78 + 0.32 * i
            m.rod("trim", (0, y1 + 0.35, 0), (q * (x - 3.0) * r * 0.55, y1, 0), (0.15, 0.6), M.flat((52, 54, 60), 0.08), "cross_spring")
            m.rod("trim", (q * (x - 3.0) * r * 0.55, y1, 0), (q * (x - 3.0) * r, y1 + (y0 - y1) * r, 0), (0.15, 0.6), M.flat((52, 54, 60), 0.08), "cross_spring")
        m.rod("trim", (q * (x - 3.0), 0.4, 0), (q * (x - 2.2), -0.9, 0), 0.26, M.chrome, "spring_shackle")
        # hairpins
        e = (q * (x - 4.4), 0.1, 8.2 * k)
        for y in (-0.8, 0.9):
            m.rod("trim", (q * (x - 1.3), y, 0.3), e, 0.24 * k, M.chrome, "hairpin", square=False)
        P.tube(m, "trim", (e[0] - 0.6, e[1], e[2]), (e[0] + 0.6, e[1], e[2]), 0.5, M.steel, 8, "hairpin_end", "hairpinend")
        # and a round friction shock on an arm
        m.rod("trim", (q * (x - 1.6), -0.4, -0.8), (q * (x - 4.4), 1.9, -1.5), 0.2, M.chrome, "friction_shock")
        P.tube(m, "trim", (q * (x - 4.6), 1.9, -1.9), (q * (x - 4.6), 1.9, -1.1), 0.62, NICKEL, 10, "friction_shock", "frictiondisc")
    m.box("trim", -1.1 * k, up * 0.78 + 0.2, -0.9, 1.1 * k, up * 0.78 + 1.9, 0.9, M.chrome, name="spring_clamp")


def diff_quick_change(m):
    """Its ratio's in a pair of gears behind a plate on the back, off with six nuts."""
    P.lathe(m, "trim", (0, 0, 0), [(-2.0, 0.9), (-1.1, 1.8), (0.8, 2.0)], 10, ALU, "differential")
    P.roundel(m, "trim", (0, 0, -2.0), 2, -1, 0.95, ALU, "differential")
    m.box("trim", -1.75, -1.35, 0.6, 1.75, 1.75, 1.9, NICKEL, name="gear_case")
    m.box("trim", -1.5, -1.65, 1.6, 1.5, 1.95, 2.5, {"*": NICKEL, "south": M.on(NICKEL, M.slats((206, 209, 216), (136, 139, 146), 0.55, 0.28))}, name="gear_cover")
    m.box("trim", -1.0, 0.0, 2.45, 1.0, 0.62, 2.62, M.on(M.flat((176, 34, 36), 0.03), M.letters("QC", (240, 240, 236))), name="gear_badge")
    for x in (-1.25, 1.25):
        for y in (-1.3, 0.15, 1.6):
            bolt(m, x, y, 2.62, 2, 0.22, GOLD)
    for s in (-1, 1):
        P.tube(m, "trim", (s * 1.6, 0, 0), (s * 2.6, 0, 0), 1.05, ALU, 10, "differential", "qcarm")
        for i in range(3):
            m.box("trim", s * (1.85 + i * 0.3) - 0.07, -1.2, -1.2, s * (1.85 + i * 0.3) + 0.07, 1.2, 1.2, NICKEL, name="diff_fin", share="qcfin")


def cylinders(m, x, z, mat, h=2.6):
    P.tube(m, "trim", (x, 0.5, z), (x, 0.5 + h, z), 0.8, mat, 10, "pump_can", "pumpcan%s" % h)
    P.tube(m, "trim", (x, 0.5 + h, z), (x, 0.8 + h, z), 0.62, M.steel, 8, "pump_can")


def pumps(m, n, tank, case, cells, lit=None):
    """A rack of `n` hydraulic pumps, their tanks stood up, and the batteries they empty."""
    w = n * 2.5 + 0.6
    m.box("trim", -w / 2 - 0.4, 0, -1.7, w / 2 + 0.4, 0.4, 1.7 + cells * 0.0, coated((150, 153, 160), 0.05), name="pump_rack")
    for i in range(n):
        x = -w / 2 + 0.3 + 2.5 * (i + 0.5)
        m.box("trim", x - 0.85, 0.4, -1.2, x + 0.85, 1.9, 0.5, case, name="pump_block")
        P.tube(m, "trim", (x, 1.9, -0.35), (x, 3.6, -0.35), 0.86, tank, 12, "pump_tank", "pumptank_up")
        P.tube(m, "trim", (x, 3.6, -0.35), (x, 3.9, -0.35), 0.98, case, 12, "pump_tank")
        P.tube(m, "trim", (x, 1.15, 0.5), (x, 1.15, 1.6), 0.62, M.flat((34, 35, 39), 0.05), 8, "pump_motor", "pumpmotor_b")
        bolt(m, x, 1.15, 1.7, 2, 0.3, GOLD)
        m.box("trim", x - 0.45, 2.0, 0.55, x + 0.45, 2.7, 1.1, M.on(M.flat((176, 34, 36), 0.04), M.dots((240, 220, 90), [(0.5, 0.5)], 0.2)), name="solenoid", share="solenoid")
        cable(m, [(x - 0.4, 1.6, -1.2), (x - 0.7, 0.9, -2.2), (x - 1.1, 0.2, -2.8)], 0.17, M.on(M.steel, M.slats((196, 199, 206), (120, 124, 132), 0.4, 0.4)))
        if lit:
            m.ring("glow", (x, 2.9, -0.35), 0.86, 0.98, 0.16, 12, lit, 1, "pump_light", "pumplight")
    for i in range(cells):
        x = -w / 2 + (w / cells) * (i + 0.5)
        e = min(1.15, w / cells / 2 - 0.1)
        m.box("trim", x - e, 0.2, 1.95, x + e, 2.3, 3.7, M.flat((38, 39, 44), 0.05), name="hop_battery", share="hopbattery")
        m.box("trim", x - e, 2.3, 1.95, x + e, 2.5, 3.7, M.flat((180, 34, 36), 0.04), name="hop_battery", share="hopbatterytop")
        for d, c in ((-0.45, (206, 34, 36)), (0.45, (40, 40, 44))):
            m.box("trim", x + d * e - 0.18, 2.5, 2.3, x + d * e + 0.18, 2.75, 2.66, M.flat(c, 0.03), name="terminal", share="hopterm%d" % c[0])
    m.rod("trim", (-w / 2, 2.85, 2.5), (w / 2, 2.85, 2.5), 0.15, M.flat((206, 34, 36), 0.03), "battery_cable")


# ---------------------------------------------------------------- inside

def wheel_chain(m):
    """Chain, welded link by link into a ring."""
    n, R0 = 14, 2.7
    with m.placed((-25, 0, 0)):
        for i in range(n):
            t0, t1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1.25) / n
            a, b = (R0 * math.sin(t0), R0 * math.cos(t0), 0), (R0 * math.sin(t1), R0 * math.cos(t1), 0)
            m.rod("trim", a, b, (0.34, 0.14) if i % 2 else (0.14, 0.34), M.chrome, "chain_link")
        for t in (90, -90, 180):
            t = math.radians(t)
            m.rod("trim", (0, 0, 0), (2.6 * math.sin(t), 2.6 * math.cos(t), 0), (0.28, 0.12), M.chrome, "wheel_spoke")
        P.tube(m, "trim", (0, 0, -0.5), (0, 0, 0.35), 0.75, M.chrome, 10, "wheel_hub", "chainhub")
        P.roundel(m, "trim", (0, 0, 0.4), 2, 1, 0.5, M.flat((24, 25, 28), 0.03), "wheel_hub")
        P.tube(m, "trim", (0, 0, -4.4), (0, 0, -0.5), 0.36, M.chrome, 8, "steering_column", "chaincolumn")


def wheel_banjo(m):
    """A thin cream rim on bunches of wire, like the strings of a banjo."""
    n, R0 = 18, 3.1
    with m.placed((-26, 0, 0)):
        m.ring("trim", (0, 0, 0), R0 - 0.2, R0 + 0.2, 0.2, n, CREAM, 2, "wheel_rim", "banjorim")
        for t in (90, -90, 180):
            for d in (-0.34, -0.11, 0.11, 0.34):
                c, s = math.cos(math.radians(t)), math.sin(math.radians(t))
                a, b = (s * 0.7 + c * d, c * 0.7 - s * d, 0), (s * (R0 - 0.1) + c * d * 1.5, c * (R0 - 0.1) - s * d * 1.5, 0)
                m.rod("trim", a, b, 0.07, M.chrome, "wheel_spoke")
        P.lathe(m, "trim", (0, 0, 0), [(-0.3, 0.95), (0.3, 0.8), (0.55, 0.3)], 12, CREAM, "wheel_hub")
        P.roundel(m, "trim", (0, 0, 0.6), 2, 1, 0.36, M.flat((176, 34, 32), 0.03), "wheel_hub")
        P.tube(m, "trim", (0, 0, -4.4), (0, 0, -0.3), 0.42, CREAM, 8, "steering_column", "banjocolumn")


def turned(F_, rgba):
    """Aluminum swirled all over with a wire brush in a drill."""
    p = 0.62
    u, v = F_.a / p, F_.b / (p * 0.82)
    row = np.floor(v)
    u = u + 0.5 * (row % 2)
    du, dv = u - np.floor(u) - 0.5, v - row - 0.5
    r, t = np.hypot(du, dv), np.arctan2(dv, du)
    rgba[..., :3] = np.array([196, 199, 206.0]) * (0.90 + 0.13 * np.cos(2 * t - 0.8) * smooth(0.0, 0.3, r) + 0.03 * np.sin(r * 40))[..., None]


def ivory(F_, rgba):
    """A little dial: ivory, with a needle."""
    x, y = (F_.a / F_.w - 0.5) * 2, (0.5 - F_.b / F_.h) * 2
    r, t = np.hypot(x, y), np.arctan2(x, y)
    rgba[..., :3] = (236, 228, 202)
    rgba[(r > 0.72) & (np.abs(np.sin(t * 4)) < 0.35), :3] = (60, 52, 46)
    rgba[(np.abs(x * 0.8 - y * 0.6) < 0.2) & (x * 0.6 + y * 0.8 > -0.05), :3] = (190, 40, 34)


def dash_engine_turned(m, s):
    """A sheet of turned metal, and a dial for everything there is."""
    x, y1 = slab(m, s, M.on(turned), hide(MAIN), h=4.8)
    dx = driver(s)
    m.box("trim", -x, y1 - 0.05, 0.9, x, y1 + 0.3, 4.6, hide(MAIN), name="dash_pad", split=15)
    m.rod("trim", (-x, y1 - 4.6, 4.3), (x, y1 - 4.6, 4.3), 0.16, M.chrome, "dash_strip")
    cluster(m, dx, y1 - 3.1, 4.3, 5.0, 2.6, turned)
    for i, k in enumerate((0.24, 0.42, 0.60)):
        P.tube(m, "trim", (s.W * k, y1 - 2.0, 4.1), (s.W * k, y1 - 2.0, 4.5), 0.85, M.chrome, 10, "dash_dial", "dashdial")
        P.roundel(m, "lights", (s.W * k, y1 - 2.0, 4.55), 2, 1, 0.7, ivory, "dash_dial")
    for i in range(4):
        m.box("trim", -0.95 + i * 0.62, y1 - 3.9, 4.2, -0.75 + i * 0.62, y1 - 3.3, 4.75, M.chrome, name="toggle", share="toggle")


# ---------------------------------------------------------------- ornaments: what stands on the end of the hood. Zero is where it's bolted, the front to -z

def base(m, w=0.42, z0=-0.7, z1=1.0, mat=M.chrome):
    m.box("trim", -w, -0.6, z0, w, 0.18, z1, mat, name="ornament")


def feathered(m, q, root, tip, w, mat, n=4, name="wing"):
    """A wing: a fan of feathers, from its root out and back to its tip."""
    root, tip = np.array(root, float), np.array(tip, float)
    for i in range(n):
        t = i / (n - 1)
        e = root + (tip - root) * (1 - 0.42 * t) + [0, -0.5 * t * w, 0.75 * t * w]
        a = root + [0, -0.1 * t, 0.28 * t * w]
        m.rod("trim", (q * a[0], a[1], a[2]), (q * e[0], e[1], e[2]), (0.09 + 0.02 * i, 0.2 * w), mat, name)


def ornament_ram(m):
    c = M.chrome
    base(m)
    m.rod("trim", (0, 0.1, 0.5), (0, 1.0, -0.1), (0.42, 0.42), c, "ram_neck", square=False)
    m.rod("trim", (0, 1.35, -0.1), (0, 0.75, -1.5), (0.40, 0.36), c, "ram_head", square=False)
    m.box("trim", -0.3, 0.42, -1.75, 0.3, 0.86, -1.3, c, rot=(24, 0, 0), name="ram_nose")
    for q in (-1, 1):  # horns, curled right round
        p = [(q * (0.40 + 0.055 * i), 1.35 + 0.72 * math.sin(math.radians(90 + 42 * i)) * (1 - 0.05 * i) - 0.42, 0.25 + 0.72 * -math.cos(math.radians(90 + 42 * i)) * (1 - 0.05 * i)) for i in range(8)]
        for i, (a, b) in enumerate(zip(p, p[1:])):
            m.rod("trim", a, b, 0.27 - 0.022 * i, c, "ram_horn", square=False)


def ornament_lady(m):
    c = M.chrome
    base(m, 0.36, -0.4, 0.9)
    m.rod("trim", (0, 0.1, 0.4), (0, 1.3, -0.35), (0.24, 0.24), c, "lady", square=False)
    m.rod("trim", (0, 0.1, 0.8), (0, 0.9, -0.1), (0.16, 0.34), c, "lady_gown")
    m.rod("trim", (0, 1.25, -0.35), (0, 2.0, -0.85), (0.28, 0.24), c, "lady", square=False)
    m.box("trim", -0.24, 2.0, -1.25, 0.24, 2.5, -0.75, c, rot=(12, 0, 0), name="lady_head")
    m.box("trim", -0.17, 2.2, -0.9, 0.17, 2.62, -0.45, c, name="lady_hair")
    for q in (-1, 1):
        m.rod("trim", (q * 0.24, 1.85, -0.75), (q * 0.7, 1.5, 0.1), 0.12, c, "lady_arm")
        feathered(m, q, (0.2, 1.75, -0.4), (1.7, 2.5, 1.7), 1.0, c)


def ornament_rocket(m):
    c, red = M.chrome, M.flat((196, 36, 34), 0.03)
    base(m, 0.3, -0.5, 1.2)
    m.rod("trim", (0, 0.1, 0.4), (0, 0.8, 0.4), (0.12, 0.5), c, "ornament")
    P.lathe(m, "trim", (0, 1.15, 0), [(-2.6, 0.03), (-2.0, 0.28), (-0.9, 0.48), (0.8, 0.46), (1.9, 0.30)], 10, c, "rocket")
    P.roundel(m, "trim", (0, 1.15, 1.92), 2, 1, 0.24, M.void, "rocket")
    P.lathe(m, "trim", (0, 1.15, 0), [(-1.0, 0.50), (-0.7, 0.52)], 10, red, "rocket")
    for i in range(4):
        with m.placed((0, 0, 45 + 90 * i), (0, 1.15, 0)):
            m.panel("trim", [(0, 1.55, 0.7), (0, 2.15, 1.9), (0, 2.15, 2.5), (0, 1.45, 1.9)], red, out=(1, 0, 0), name="rocket_fin")


def ornament_swan(m):
    c = M.chrome
    base(m, 0.36, -0.6, 1.0)
    P.lathe(m, "trim", (0, 0.75, 0), [(-1.0, 0.2), (-0.5, 0.52), (0.5, 0.58), (1.2, 0.3), (1.6, 0.06)], 8, c, "swan")
    pipe(m, [(0, 0.95, -0.7), (0, 1.5, -1.25), (0, 2.05, -1.1), (0, 2.45, -1.35)], 0.17, c, "swan_neck")
    m.box("trim", -0.2, 2.28, -1.95, 0.2, 2.68, -1.25, c, rot=(-14, 0, 0), name="swan_head")
    m.box("trim", -0.12, 2.2, -2.3, 0.12, 2.42, -1.9, M.flat((226, 140, 40), 0.03), rot=(-14, 0, 0), name="swan_bill")
    for q in (-1, 1):
        feathered(m, q, (0.42, 0.95, -0.4), (0.9, 1.9, 1.6), 0.95, c)


def ornament_eagle(m):
    c, g = GOLD, M.flat((236, 232, 220), 0.03)
    base(m, 0.42, -0.6, 0.9, GOLD)
    P.lathe(m, "trim", (0, 1.0, 0), [(-0.9, 0.32), (-0.2, 0.48), (0.8, 0.32), (1.6, 0.12)], 8, c, "eagle")
    m.rod("trim", (0, 0.1, 0.1), (0, 0.8, 0.1), 0.2, c, "eagle_leg")
    m.box("trim", -0.27, 1.05, -1.6, 0.27, 1.6, -0.85, g, name="eagle_head")
    m.box("trim", -0.11, 1.0, -1.95, 0.11, 1.32, -1.55, M.flat((236, 172, 40), 0.03), rot=(-18, 0, 0), name="eagle_beak")
    for q in (-1, 1):
        feathered(m, q, (0.3, 1.2, -0.5), (2.3, 2.3, 0.6), 1.3, c, 5)
    m.panel("trim", [(-0.2, 0.95, 1.3), (0.2, 0.95, 1.3), (0.7, 0.9, 2.5), (-0.7, 0.9, 2.5)], g, out=(0, 1, 0), name="eagle_tail")


def ornament_dragon(m):
    """The one from the End."""
    c = M.on(M.flat((40, 34, 52), 0.06), M.slats((52, 44, 66), (30, 25, 40), 0.4, 0.25))
    eye = M.flat((214, 96, 250), 0.0, edged=False)
    base(m, 0.42, -0.6, 1.2)
    m.rod("trim", (0, 0.9, -0.5), (0, 0.95, 1.1), (0.42, 0.46), c, "dragon")
    pipe(m, [(0, 1.1, -0.4), (0, 1.75, -1.0), (0, 1.95, -1.5)], 0.24, c, "dragon_neck")
    m.box("trim", -0.34, 1.75, -2.2, 0.34, 2.25, -1.45, c, name="dragon_head")
    m.box("trim", -0.24, 1.72, -2.65, 0.24, 2.0, -2.15, c, name="dragon_snout")
    pipe(m, [(0, 0.95, 1.0), (0, 0.8, 1.9), (0, 1.1, 2.6)], 0.15, c, "dragon_tail")
    for q in (-1, 1):
        m.box("glow", q * 0.26 - 0.1, 2.0, -2.24, q * 0.26 + 0.1, 2.12, -2.14, eye, name="dragon_eye", share="dragoneye")
        m.rod("trim", (q * 0.2, 2.2, -1.6), (q * 0.26, 2.55, -1.2), 0.08, M.flat((150, 150, 156), 0.04), "dragon_horn")
        m.rod("trim", (q * 0.3, 1.2, -0.1), (q * 1.7, 2.1, 0.1), 0.12, c, "dragon_arm")
        m.panel("trim", [(q * 0.3, 1.2, -0.1), (q * 1.7, 2.1, 0.1), (q * 1.9, 1.45, 1.5), (q * 1.0, 1.0, 1.6), (q * 0.35, 1.0, 1.0)], M.flat((74, 60, 96), 0.08), out=(0, 1, 0), name="dragon_wing")
        m.rod("trim", (q * 1.7, 2.1, 0.1), (q * 1.9, 1.45, 1.5), 0.08, c, "dragon_arm")
        m.rod("trim", (q * 0.3, 0.7, 0.6), (q * 0.4, 0.1, 0.5), 0.13, c, "dragon_leg")


def pixels(rows, key):
    """A little picture, a letter for each pixel, on whichever face is asked."""
    def f(F_, rgba):
        h, w = len(rows), len(rows[0])
        i = np.clip((F_.b / F_.h * h).astype(int), 0, h - 1)
        j = np.clip((F_.a / F_.w * w).astype(int), 0, w - 1)
        table = np.array([[key[ch] for ch in row] for row in rows], float)
        rgba[..., :3] = table[i, j]
    return f


CREEP = {"g": (96, 190, 84), "l": (132, 214, 116), "d": (62, 146, 58), "k": (18, 26, 18)}


def ornament_creeper(m):
    skin = pixels(("glgdgglg", "dgglggdg", "ggdggglg", "glggdggg", "gdgglgdg", "ggglgggd", "lgdggdgg", "ggglgglg"), CREEP)
    face = pixels(("glgdgglg", "dgglggdg", "gkkggkkg", "gkkggkkg", "gggkkggd", "ggkkkkgg", "ggkkkkgg", "ggkggkgg"), CREEP)
    base(m, 0.6, -0.8, 0.8)
    m.box("trim", -0.42, 0.62, -0.3, 0.42, 1.7, 0.3, skin, name="creeper_body")
    m.box("trim", -0.68, 1.7, -0.68, 0.68, 3.06, 0.68, {"*": skin, "north": face}, name="creeper_head")
    for q in (-1, 1):
        for z in (-0.46, 0.46):
            m.box("trim", q * 0.24 - 0.22, 0.16, z - 0.26, q * 0.24 + 0.22, 0.66, z + 0.26, skin, name="creeper_foot", share="creeperfoot")


def ornament_skull(m):
    bone, k = M.flat((228, 222, 200), 0.06), M.flat((22, 20, 22), 0.0, edged=False)
    base(m, 0.5, -0.6, 0.8)
    m.box("trim", -0.72, 0.75, -0.7, 0.72, 2.0, 0.8, bone, name="skull")
    m.box("trim", -0.58, 1.9, -0.5, 0.58, 2.2, 0.6, bone, name="skull")
    m.box("trim", -0.46, 0.15, -0.72, 0.46, 0.8, 0.1, bone, name="skull_jaw")
    for q in (-1, 1):
        m.box("glow", q * 0.34 - 0.2, 1.1, -0.76, q * 0.34 + 0.2, 1.52, -0.6, M.flat((250, 90, 40), 0.0, edged=False), name="skull_eye", share="skulleye")
        m.box("trim", q * 0.34 - 0.25, 1.05, -0.73, q * 0.34 + 0.25, 1.57, -0.62, k, name="skull_socket", share="skullsocket")
        # crossed bones behind it
        m.rod("trim", (q * -1.1, 0.25, 0.75), (q * 1.1, 1.5, 0.75), 0.15, bone, "crossbone")
        for y, x in ((0.25, -1.1), (1.5, 1.1)):
            m.box("trim", q * x - 0.24, y - 0.24, 0.55, q * x + 0.24, y + 0.24, 0.95, bone, name="crossbone", share="knuckle")
    m.box("trim", -0.1, 0.86, -0.75, 0.1, 1.06, -0.6, k, name="skull_nose")
    for i in range(4):
        m.box("trim", -0.33 + i * 0.2, 0.42, -0.76, -0.27 + i * 0.2, 0.78, -0.6, k, name="skull_tooth", share="skulltooth")


def ornament_axolotl(m):
    pink, deep = M.flat((250, 176, 206), 0.04), M.flat((216, 84, 140), 0.04)
    base(m, 0.44, -0.6, 1.2)
    m.box("trim", -0.44, 0.35, -0.4, 0.44, 0.95, 1.2, pink, name="axolotl")
    m.box("trim", -0.7, 0.45, -1.5, 0.7, 1.25, -0.4, {"*": pink, "north": pixels(("pppppppp", "pppppppp", "kppppppk", "kppppppk", "ppddddpp", "pppppppp"), {"p": (250, 176, 206), "k": (30, 24, 34), "d": (206, 96, 140)})}, name="axolotl_head")
    m.panel("trim", [(0, 0.5, 1.2), (0, 1.35, 1.5), (0, 1.2, 2.6), (0, 0.4, 2.3)], deep, out=(1, 0, 0), name="axolotl_tail")
    m.panel("trim", [(0, 0.9, -0.3), (0, 1.3, 0.2), (0, 1.3, 1.1), (0, 0.9, 1.2)], deep, out=(1, 0, 0), name="axolotl_fin")
    for q in (-1, 1):
        for i, (y, z) in enumerate(((1.6, -0.5), (1.05, -0.2), (0.5, -0.3))):  # gills
            m.rod("trim", (q * 0.68, 0.72 + 0.16 * (1 - i), -0.75), (q * 1.45, y, z), (0.16, 0.12), deep, "axolotl_gill")
        for z in (-0.1, 0.9):
            m.rod("trim", (q * 0.4, 0.5, z), (q * 0.95, 0.15, z + 0.3), 0.13, pink, "axolotl_leg")


# ---------------------------------------------------------------- where it all goes

LIFT = {"front_retro": 0.7, "front_deuce": 0.72, "front_boulevard": 0.6}


def places(f):
    """For custom_dims.places: hydraulic pumps where a subwoofer stands, or behind that in a trunk that's long enough for both; and
    ornaments, on the end of the nose, if it has one: a hair higher on front ends that are."""
    from custom_sound import BOX, OWN, REARS, trunk
    out = {}
    for rear in REARS + OWN.get(f.size.id, ()):
        at = trunk(f, rear)
        if at:
            y, z = at[0]
            room = f.tail - 1.2 - (z + BOX[f.size.id][2]) > 6.6 and not f.rear_engine
            out["pumps_" + rear] = [("", 0, y, z + (BOX[f.size.id][2] + 3.0 if room else 2.9), False, False)]
    n = f.front
    if n.len > 12:
        z = f.nose + n.join - 1.3
        for id, up in {"": 0.38, **LIFT}.items():
            if id == "front_retro" and n.join < 3.2:
                up = 2.1
            out["ornament" + (id and "_" + id)] = [("", 0, n.deck(-n.len + n.join - 1.3) + up - (1.1 if n.size.id == "c" else 0.0), z, False, False)]
    return out


ORNAMENTS = {k: ("one", v) for k, v in dict(globals()).items() if k.startswith("ornament_") and callable(v)}


def one(fn, *a, **k):
    return ("one", lambda m: fn(m, *a, **k))


FRONTS = ("front_deuce", "front_brass", "front_track", "front_boulevard", "grille_deuce", "grille_tube", "grille_tooth", "lights_bullet", "lights_frenched", "lights_brass", "bumper_front_nerf",
          "bumper_front_bullet", "bumper_front_pan", "hood_center", "hood_peaked", "fenders_sides", "fenders_skirted", "fenders_bobbed")
REARS = ("rear_coupe", "rear_turtle", "taillights_teardrop", "taillights_triple", "taillights_lantern", "bumper_rear_nerf", "bumper_rear_pan", "bumper_rear_continental")
PARTS = {k: ("front", globals()[k]) for k in FRONTS} | {k: ("rear", globals()[k]) for k in REARS}
PARTS |= {"fenders_%s_rear" % k: ("rear", F.behind(globals()["rear_" + k], ())) for k in ("sides", "skirted", "bobbed")}
PARTS |= {"windshield_duvall": ("cabin", windshield_duvall), "roof_carson": ("cabin", roof_carson), "door_shaved": ("door", door_shaved), "door_cut": ("door", door_cut)}
PARTS |= {
    "rim_wire_hundred": laced(18, 1.0, (BRIGHT, SHADE), M.chrome, M.chrome, chip=M.flat((40, 70, 150), 0.03)),
    "rim_wire_lace": laced(18, 1.0, ((244, 244, 246), (176, 177, 182)), M.chrome, M.chrome, "body", chip=M.flat((206, 170, 60), 0.03)),
    "rim_wire_gold": laced(18, 1.0, ((250, 214, 120), (176, 128, 48)), GOLD, GOLD, wings=3, chip=M.flat((150, 30, 34), 0.03)),
    "rim_wire_thirties": laced(16, 0.9, ((240, 240, 242), (170, 171, 176)), None, M.chrome, "body", wings=0, deep=1.0, wide=0.2),
    "rim_salt": ("wheel", salt), "rim_artillery": ("wheel", artillery), "rim_smoothie": ("wheel", smoothie),
    "tire_thin_white": tire("road", band=(0.36, 0.60, (230, 228, 220)), wide=0.84, square=0.35), "tire_redline": tire("sport", band=(0.42, 0.66, (206, 34, 32)), wide=0.98, square=0.24),
    "tire_cheater": ("wheel", cheater), "tire_balloon": tire("road", band=(0.06, 0.74, (232, 228, 214)), wide=0.80, square=0.62),
}
PARTS |= {
    "engine_flathead": one(engine_flathead), "intake_triple": one(intake_triple), "intake_scoop": one(intake_scoop), "exhaust_lakes": ("frame", exhaust_lakes), "exhaust_headers": ("frame", exhaust_headers),
    "suspension_dropped": ("axle", suspension_dropped), "diff_quick_change": one(diff_quick_change), "mirror_peep": one(mirror_peep),
    "wheel_chain": one(wheel_chain), "wheel_banjo": one(wheel_banjo), "dash_engine_turned": ("size", dash_engine_turned),
    "pumps_double": one(pumps, 2, M.brushed((206, 209, 216)), NICKEL, 2), "pumps_quad": one(pumps, 4, M.chrome, GOLD, 4),
    "pumps_show": one(pumps, 4, GOLD, M.chrome, 4, M.flat((90, 220, 255), 0.0, edged=False)),
}
PARTS |= ORNAMENTS
