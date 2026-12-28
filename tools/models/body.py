"""Car bodies: a skin lofted over cross-sections, with arches, windows, seams and trim cut and drawn on it."""
import math

import numpy as np

import mats as M
import parts as P
from kit import S, euler, unit


class Body:
    """The lower body. `secs` is a list of (z, [(x, y), ...]) half sections from the sill up to the top edge (all with as
    many points); between them it's straight."""

    def __init__(self, m, secs, arches=(), mat=None):
        self.m, self.secs, self.arches, self.mat = m, [(float(z), [tuple(map(float, p)) for p in pts]) for z, pts in secs], list(arches), mat or M.paint

    def section(self, z):
        s = self.secs
        if z <= s[0][0]:
            return np.array(s[0][1])
        for (z0, p), (z1, q) in zip(s, s[1:]):
            if z <= z1:
                t = (z - z0) / (z1 - z0) if z1 > z0 else 1
                return np.array(p) * (1 - t) + np.array(q) * t
        return np.array(s[-1][1])

    def x(self, z, y):
        """How far out the side is at a height; above its shoulder, as far out as the shoulder."""
        p = self.section(z)
        for i, (a, b) in enumerate(zip(p, p[1:])):
            if i and b[1] - a[1] < 0.5 * abs(b[0] - a[0]) and a[1] > (p[0][1] + max(p[:, 1])) / 2:
                return a[0]
            if min(a[1], b[1]) <= y <= max(a[1], b[1]) and abs(b[1] - a[1]) > 1e-6:
                return a[0] + (b[0] - a[0]) * (y - a[1]) / (b[1] - a[1])
        return p[0][0] if y < p[0][1] else p[-1][0]

    def cut(self, F):
        ok = np.ones(F.x.shape, bool)
        for y, z, R in self.arches:
            ok &= np.hypot(F.y - y, F.z - z) >= R
        return ok

    def skin(self, bands=None, mats=None, step=13.0):
        """Builds it, in pieces no longer than `step` so dents show."""
        secs = []
        for (z0, p), (z1, q) in zip(self.secs, self.secs[1:]):
            n = max(1, math.ceil((z1 - z0) / step - 1e-6))
            for i in range(n):
                t = i / n
                secs.append((z0 + (z1 - z0) * t, [((1 - t) * a[0] + t * b[0], (1 - t) * a[1] + t * b[1]) for a, b in zip(p, q)]))
        secs.append(self.secs[-1])
        k = len(secs[0][1]) - 1
        use = [(mats[j] if mats else self.mat) if bands is None or j in bands else None for j in range(k)]
        self.m.loft("body", secs, use, self.cut, name="side")

    def cap(self, z, mat=None, bone="body", y0=-99, y1=99, name="cap", out=None, dz=0.0):
        """Closes an end, strip by strip."""
        p = self.section(z)
        for a, b in zip(p, p[1:]):
            lo, hi = max(a[1], y0), min(b[1], y1)
            if hi - lo < 0.05:
                continue
            xa = a[0] + (b[0] - a[0]) * (lo - a[1]) / max(b[1] - a[1], 1e-6)
            xb = a[0] + (b[0] - a[0]) * (hi - a[1]) / max(b[1] - a[1], 1e-6)
            self.m.panel(bone, [(-xa, lo, z + dz), (xa, lo, z + dz), (xb, hi, z + dz), (-xb, hi, z + dz)], mat or self.mat, out=(0, 0, -1 if z < 0 else 1) if out is None else out, name=name)

    def patch(self, bone, z0, z1, y0, y1, mat, out=0.14, sides=(-1, 1), name="patch", signal=0, cut=None, y0b=None, y1b=None, step=99.0):
        """A piece laid over the side from z0 to z1 and y0 to y1 (y0b, y1b at the z1 end), standing `out` off it."""
        zs = sorted({z0, z1} | {z for z, _ in self.secs if z0 < z < z1} | {z0 + step * i for i in range(1, 99) if z0 + step * i < z1 - 0.1})
        y0b = y0 if y0b is None else y0b
        y1b = y1 if y1b is None else y1b
        lerp = lambda a, b, z: a + (b - a) * (z - z0) / (z1 - z0)
        for za, zb in zip(zs, zs[1:]):
            a0, a1, b0, b1 = lerp(y0, y0b, za), lerp(y1, y1b, za), lerp(y0, y0b, zb), lerp(y1, y1b, zb)
            ys = sorted({0.0, 1.0} | {round((p[1] - a0) / (a1 - a0), 4) for p in self.section((za + zb) / 2) if a0 + 0.2 < p[1] < a1 - 0.2 and a1 > a0})
            for u, v in zip(ys, ys[1:]):
                qa0, qa1, qb0, qb1 = a0 + (a1 - a0) * u, a0 + (a1 - a0) * v, b0 + (b1 - b0) * u, b0 + (b1 - b0) * v
                quad = np.array([(self.x(za, qa0), qa0, za), (self.x(za, qa1), qa1, za), (self.x(zb, qb1), qb1, zb), (self.x(zb, qb0), qb0, zb)])
                n = unit(np.cross(quad[2] - quad[0], quad[3] - quad[1]))
                n = n if n[0] > 0 else -n
                quad = quad + n * out
                for s in sides:
                    self.m.surface(bone, quad * [s, 1, 1], mat, cut, name=name, tol=0.35, out=n * [s, 1, 1])
                    if signal:
                        q2 = quad + n * 0.1
                        self.m.panel("signal_r" if s > 0 else "signal_l", q2 * [s, 1, 1], M.glow_amber, out=n * [s, 1, 1], name="signal", ao=0, shades=False, grow=0.4)


class Cabin:
    """What's above the belt: a windscreen, side windows leaning in to the roof, and a rear window. All flat.
    cowl, head, tail, deck: the (z, y) of the windscreen's foot and top, and the rear window's top and foot.
    xb and xr: half its width at the belt (height `belt`) and at the roof's edge (height `eave`)."""

    def __init__(self, m, cowl, head, tail, deck, xb, xr, belt, eave, roof, crown=0.5):
        self.m = m
        self.cowl, self.head, self.tail, self.deck = cowl, head, tail, deck
        self.xb, self.xr, self.belt, self.eave, self.roof, self.crown = xb, xr, belt, eave, roof, crown

    def x(self, y):
        return self.xb + (self.xr - self.xb) * (y - self.belt) / (self.eave - self.belt)

    def at(self, z, y, out=0.0, s=1):
        n = unit((self.eave - self.belt, self.xb - self.xr, 0))
        return np.array([(self.x(y) + n[0] * out) * s, y + n[1] * out, z])

    def side(self, pts, bone, mat, out=0.0, cut=None, name="", sides=(-1, 1), back=None, grow=0.6 / S):
        for s in sides:
            self.m.panel(bone, [self.at(z, y, out, s) for z, y in pts], mat, out=(s, 0.2, 0), cut=cut, name=name, back=back, grow=grow)

    def outline(self):
        return [self.cowl, self.head, self.tail, self.deck]

    def frames(self, holes, mat=None, liner=None, step=14.0):
        """The painted pillars and rails, with the windows (convex outlines in z, y) cut out; and their lining inside."""
        def cut(F):
            ok = np.ones(F.x.shape, bool)
            for h in holes:
                ok &= ~inside(h, F.z, F.y)
            return ok
        o = self.outline()
        foot = 1.0  # its foot goes down into the body, out of sight
        o = [o[0], o[1], o[2], o[3], (o[3][0] - 0.2, o[3][1] - foot), (o[0][0] + 0.2, o[0][1] - foot)]
        z0, z1 = min(p[0] for p in o), max(p[0] for p in o)
        n = max(1, math.ceil((z1 - z0) / step))
        for i in range(n):
            piece = clip(o, z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n)
            if len(piece) >= 3:
                self.side(piece, "body", mat or M.paint, cut=cut, name="pillars")
        lining = liner or M.flat((112, 112, 114), 0.05, edged=False)
        self.side(o, "trim", lining, out=-0.45, cut=cut, name="pillar_lining", grow=-0.1)
        # An edge cut on a slant is a flight of steps, which the driver sees from very close: a straight bar covers each
        for h in holes:
            for a, b in zip(h, h[1:] + h[:1]):
                if abs(a[0] - b[0]) > 0.25 and abs(a[1] - b[1]) > 0.25:
                    d = unit((b[0] - a[0], b[1] - a[1]))
                    n = np.array([-d[1], d[0]])
                    n = n * np.sign(n @ (np.mean(h, 0) - a)) * 0.38  # over the glass's own dark edge
                    self.bar(a + n, b + n, -0.22, (0.56, 0.36), M.flat((22, 23, 26), 0.03, edged=False), "window_seal")
        for a, b, k in ((self.cowl, self.head, 1), (self.deck, self.tail, -1)):
            if abs(a[0] - b[0]) > 0.25 and any(min(z for z, _ in h) < max(a[0], b[0]) + 6 and max(z for z, _ in h) > min(a[0], b[0]) - 6 for h in holes):
                self.bar((a[0] + 0.35 * k, a[1]), (b[0] + 0.35 * k, b[1]), -0.6, (0.42, 0.3), lining, "pillar_trim")

    def bar(self, a, b, out, r, mat, name):
        """A bar along each side from (z, y) a to b: r is half its width along the side, and half its depth."""
        for s in (-1, 1):
            self.m.rod("trim", self.at(a[0], a[1], out, s), self.at(b[0], b[1], out, s), r, mat, name)

    def windows(self, holes, mat=None, out=-0.2):
        for h in holes:
            self.side(h, "trim", mat or M.glass(), out=out, name="window", grow=0.6 / S)

    def across(self, a, b, bone, mat, xa=None, xb=None, out=0.0, name="", inset=0.0, cut=None, grow=0.6 / S, back=None):
        """A piece across the car from (z, y) a up to b, as wide as the cabin there less `inset` a side."""
        d = unit((0, b[1] - a[1], b[0] - a[0]))
        n = np.cross((1, 0, 0), d)
        n = n if n[1] > 0 or (abs(n[1]) < 1e-6) else -n
        if abs(n[1]) < 0.02:
            n = np.array([0, 0, np.sign(a[0] or -1)])
        wa, wb = (self.x(a[1]) if xa is None else xa) - inset, (self.x(b[1]) if xb is None else xb) - inset
        o = n * out
        return self.m.panel(bone, [(-wa, a[1] + o[1], a[0] + o[2]), (wa, a[1] + o[1], a[0] + o[2]), (wb, b[1] + o[1], b[0] + o[2]), (-wb, b[1] + o[1], b[0] + o[2])], mat, out=n, name=name, cut=cut, grow=grow, back=back)

    def screens(self, front=None, rear=None, pillar=1.0, wide=None):
        """The windscreen and rear window, with the pillars' painted edges beside them."""
        for a, b, g, name in ((self.cowl, self.head, front or M.glass(band=2.0), "windshield"), (self.deck, self.tail, rear or M.glass(), "rear_window")):
            if g is not False:
                self.across(a, b, "trim", g, inset=pillar - 0.2, out=-0.12, name=name)
            def edges(F, a=a, b=b):
                t = (F.y - a[1]) / (b[1] - a[1])
                return np.abs(F.x) > self.x(a[1]) + (self.x(b[1]) - self.x(a[1])) * t - pillar
            for s in (-1, 1):
                wa, wb = self.x(a[1]), self.x(b[1])
                if g is not False:
                    self.m.rod("trim", (s * (wa - pillar - 0.2), a[1], a[0]), (s * (wb - pillar - 0.2), b[1], b[0]), (0.24, 0.5), M.flat((22, 23, 26), 0.03, edged=False), "window_seal")
                self.m.panel("body", [(s * wa, a[1], a[0]), (s * (wa - pillar), a[1], a[0]), (s * (wb - pillar), b[1], b[0]), (s * wb, b[1], b[0])], M.paint,
                             out=(0, 1, -1 if name == "windshield" else 1), along=(0, b[1] - a[1], b[0] - a[0]), name=name + "_pillar")
                # rounded over where it meets the side
                self.m.rod("body", (s * (wa - 0.18), a[1], a[0]), (s * (wb - 0.18), b[1], b[0]), 0.3, M.paint, name + "_pillar")

    def top(self, mat=None, liner=None, edge=1.4, step=12.0, bone="body", ends=2.2, hole=None, glass=None):
        """The roof: a gentle crown, rounded over at its edges. `hole` (half width, z from, z to) is glazed."""
        z0, z1 = self.head[0], self.tail[0]
        ze, zl = z0 + ends, z1 - ends
        n = max(1, math.ceil((zl - ze) / step))
        zs = [ze + (zl - ze) * i / n for i in range(n + 1)]
        q, b = self.eave + (self.roof - self.eave) * 0.75, self.xr - edge - 3
        cut = None
        if hole:
            hx, h0, h1 = hole
            cut = lambda F: (np.abs(F.x) > hx) | (F.z < h0) | (F.z > h1)
        mat = mat or M.paint
        self.m.loft(bone, [(z, [(self.xr, self.eave), (self.xr - edge, q), (b, self.roof), (0, self.roof)]) for z in zs], mat, cut, name="roof", tol=0.45, out=(0, 1, 0))
        for z, zi, y in ((z0, ze, self.head[1]), (z1, zl, self.tail[1])):
            # each end slopes down across the car, with the corners folded over
            x = self.xr
            self.m.panel(bone, [(-x, y, z), (x, y, z), (b, self.roof, zi), (-b, self.roof, zi)], mat, out=(0, 1, 0), name="roof", grow=0.25)
            for s in (-1, 1):
                self.m.panel(bone, [(s * x, y, z), (s * x, self.eave, zi), (s * (x - edge), q, zi)], mat, out=(0, 1, 0), name="roof", grow=0.25)
                self.m.panel(bone, [(s * x, y, z), (s * (x - edge), q, zi), (s * b, self.roof, zi)], mat, out=(0, 1, 0), name="roof", grow=0.25)
        if liner is not False:
            y = self.eave - 0.35
            self.m.panel("trim", [(-self.xr + 0.5, y, z0 + 0.7), (self.xr - 0.5, y, z0 + 0.7), (self.xr - 0.5, y, z1 - 0.7), (-self.xr + 0.5, y, z1 - 0.7)],
                         liner or M.flat((150, 149, 146), 0.04, edged=False), out=(0, -1, 0), cut=cut, name="headliner")
        if hole:
            y = self.roof - 0.12
            self.m.panel("trim", [(-hx, y, h0), (hx, y, h0), (hx, y, h1), (-hx, y, h1)], glass or M.glass((38, 46, 56), 150, seal=0.5), out=(0, 1, 0), name="glass_roof")

    def rails(self, pts, mat, r=0.3, out=0.1, bone="trim", name="rail", sides=(-1, 1)):
        """A strip along the side through (z, y) points."""
        for s in sides:
            for a, b in zip(pts, pts[1:]):
                self.m.rod(bone, self.at(a[0], a[1], out, s), self.at(b[0], b[1], out, s), r, mat, name)


def inside(poly, z, y, grow=0.0):
    q = np.array(poly, float)
    area = sum(q[i, 0] * q[(i + 1) % len(q), 1] - q[(i + 1) % len(q), 0] * q[i, 1] for i in range(len(q)))
    ok = np.ones(z.shape, bool)
    for i in range(len(q)):
        a, b = q[i], q[(i + 1) % len(q)]
        d = unit(b - a)
        n = np.array([d[1], -d[0]]) * (1 if area > 0 else -1)
        ok &= (z - a[0]) * n[0] + (y - a[1]) * n[1] <= grow
    return ok


def clip(poly, z0, z1):
    """The part of a convex (z, y) outline between z0 and z1."""
    def half(p, keep, z):
        out = []
        for i in range(len(p)):
            a, b = p[i], p[(i + 1) % len(p)]
            if keep(a[0]):
                out.append(a)
            if keep(a[0]) != keep(b[0]):
                t = (z - a[0]) / (b[0] - a[0])
                out.append((z, a[1] + (b[1] - a[1]) * t))
        return out
    p = half([tuple(map(float, t)) for t in poly], lambda z: z >= z0 - 1e-9, z0)
    return half(p, lambda z: z <= z1 + 1e-9, z1) if p else p
