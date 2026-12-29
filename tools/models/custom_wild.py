"""What makes a custom car a wild one: tank tracks in place of its wheels, a hull and something to push it through the water,
and jet engines. See `places` for where each is put.

Tracks come in three layers. A track frame (`rollers_*`) is made for each car, its left side, where it stands on the ground; its wheels
(`rollers_*_wheel`) and a belt's links (`track_*`) come in three sizes, and the game sets them round the loop (see Bogie), and runs
them. A jet's fan and a propeller are on `move`, and turn about the piece's own zero."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P

IRON = M.flat((62, 64, 69), 0.08)
BLACK = M.flat((40, 41, 45), 0.07)
STEEL = M.flat((122, 125, 131), 0.07)
RED = M.flat((206, 40, 36), 0.05)
YELLOW = M.flat((238, 186, 32), 0.05)
SILVER = M.brushed((196, 199, 206))
BRASS = M.brushed((206, 164, 82))
PAINT, EDGED = M.paint, M.paint_edged
RUB = M.flat((33, 33, 35), 0.08)
ZERO = (0, 0, 0)


# ---------------------------------------------------------------- tracks

class Link:
    """A belt's size: how wide, how thick, and how long each link is."""

    def __init__(self, id, w, th, pitch):
        self.id, self.w, self.th, self.pitch = id, w, th, pitch


LINKS = {k.id: k for k in (Link("c", 5.0, 0.9, 2.5), Link("l", 6.0, 1.1, 3.0), Link("x", 10.0, 1.7, 4.8))}
# The wheels it goes round, by size: the ends' and the road wheels', out to the ground, for each track frame.
ENDS = {"c": 4.2, "l": 5.0, "x": 9.0}
HUBS = {"c": 6.0, "l": 7.2, "x": 14.0}
ROAD = {"tank": {"c": 3.7, "l": 4.4, "x": 7.2}, "sport": {"c": 2.6, "l": 3.1, "x": 5.0}, "half": {"c": 2.9, "l": 3.5, "x": 5.8}}
RETURN = {"c": 1.9, "l": 2.2, "x": 3.4}


class Bogie:
    """One side's track on one frame: `hull` is the wheels the belt's stretched round, as (z, y, r) out to its outside, going the way
    its top goes, toward the front; `wheels` is every wheel in it, as (what it looks like, z, y)."""

    def __init__(self, f, kind):
        s = f.size
        self.frame, self.kind = f, kind
        id = "x" if f.on is not s else "l" if s.id == "l" else "c"
        self.link = k = LINKS[id]
        self.x = f.on.track if id == "x" else s.W - k.w / 2 + 1.0
        self.hub, R, rr = HUBS[id], ENDS[id], ROAD[kind][id]
        za, zb = f.axles
        if kind == "half":
            up, R = self.hub + 0.16 * R, 0.92 * R
            a, b = zb - {"c": 9.0, "l": 10.6, "x": 17.0}[id], zb + {"c": 7.6, "l": 9.0, "x": 14.5}[id]
            self.hull = [(zb, up, R), (a, rr, rr), (b, rr, rr)]
            self.wheels = [("end", zb, up), ("road", a, rr), ("road", b, rr)] + [("road", a + (b - a) * i / 3, rr) for i in (1, 2)]
            self.lift = 0.0 if id == "x" else {"c": 6.2, "l": 5.6}[id]
            self.up = up
        else:
            a, b = za + R * 0.72, zb - R * 0.72
            gap = 2 * (rr - k.th) + 0.5
            n = max(3, int((b - a) / gap) + 1)
            self.hull = [(zb, self.hub, R), (za, self.hub, R), (a, rr, rr), (b, rr, rr)]
            self.wheels = [("end", zb, self.hub), ("end", za, self.hub)] + [("road", a + (b - a) * i / (n - 1), rr) for i in range(n)]
            if kind == "sport":
                y = self.hub + R - RETURN[id]
                self.wheels += [("return", za + (zb - za) * i / 4, y) for i in (1, 2, 3)]
            self.lift = 0.0 if id == "x" else round(self.hub + R + 1.4 - s.sill, 2)
            self.up = self.hub
        self.R = R
        self.top = self.up + R


BOGIES = {}
for _f in D.FRAMES.values():
    if not _f.single and not _f.size.heavy:
        BOGIES[_f.id] = _f


def belt(b):
    """Where every link goes: (y, z, how far it's tilted), as the game works it out (custom/TrackLoop.java)."""
    hull, k = b.hull, b.link
    legs = []
    n = len(hull)
    for i in range(n):
        (za, ya, ra), (zb, yb, rb) = hull[i], hull[(i + 1) % n]
        dy, dz = yb - ya, zb - za
        L = math.hypot(dy, dz)
        uy, uz = dy / L, dz / L
        sn = (ra - rb) / L
        cs = math.sqrt(1 - sn * sn)
        legs.append((-uz * cs + uy * sn, uy * cs + uz * sn, L * cs))
    total, runs = 0.0, []
    for i in range(n):
        ny, nz, L = legs[i]
        runs.append((i, "line", ny, nz, L))
        my, mz, _ = legs[(i + 1) % n]
        turn = (math.atan2(nz, ny) - math.atan2(mz, my)) % (2 * math.pi)
        runs.append(((i + 1) % n, "arc", math.atan2(nz, ny), 0, turn * hull[(i + 1) % n][2]))
    total = sum(r[4] for r in runs)
    count = round(total / k.pitch)
    out = []
    for j in range(count):
        t = j * total / count
        for at, how, p, q, L in runs:
            if t > L:
                t -= L
                continue
            z, y, r = hull[at]
            if how == "line":
                # from the point of this wheel the straight starts at, along it
                out.append((y + r * p + q * t, z + r * q - p * t, math.degrees(math.atan2(q, p))))
            else:
                a = p - t / r
                out.append((y + r * math.cos(a), z + r * math.sin(a), math.degrees(a)))
            break
    return out


def structure(m, f, kind):
    """A track's frame, on the left: the beam its wheels hang from, inside, and what holds the car up on it."""
    b = Bogie(f, kind)
    k, x = b.link, -b.x
    q = k.w / 5.0
    inner = x + k.w / 2 + 0.25
    za, zb = f.axles
    a, c = (b.hull[1][0], b.hull[2][0]) if kind == "half" else (za, zb)
    y = b.up if kind != "half" else ROAD[kind][k.id] + 1.2 * q
    m.box("body", inner, y - 0.9 * q, a, inner + 0.8 * q, y + 0.9 * q, c, EDGED, name="track_beam", split=15)
    for z in np.linspace(a + 2 * q, c - 2 * q, max(3, int((c - a) / (5 * q)))):
        m.box("trim", inner + 0.7 * q, y - 0.3 * q, z - 0.3 * q, inner + 0.95 * q, y + 0.3 * q, z + 0.3 * q, M.steel, name="bolt", share="tbolt%s" % k.id)
    # an arm to each wheel on the ground
    for role, z, yy in b.wheels:
        P.tube(m, "trim", (x - 0.6 * q, yy, z), (inner + 0.4 * q, yy, z), 0.45 * q, IRON, 6, "wheel_axle", None)
        if role == "road" and kind != "half":
            m.rod("trim", (inner + 0.35 * q, yy, z), (inner + 0.35 * q, y - 0.6 * q, z - 1.9 * q), (0.45 * q, 0.35 * q), IRON, "swing_arm")
            if kind == "sport":
                m.rod("trim", (inner + 0.8 * q, yy + 0.2, z), (inner + 0.8 * q, y + 0.4 * q, z + 1.4 * q), 0.28 * q, YELLOW, "track_shock", square=False)
    if kind == "half":
        for d in (-1, 1):
            m.rod("body", (inner + 0.4 * q, b.up, zb), (inner + 0.4 * q, y, zb + d * 5.0 * q), (0.7 * q, 0.4 * q), EDGED, "track_strut")
    # to the car: a tube across at each axle, and posts up to its frame
    ax = f.on.track - 2.0
    for z in ((zb,) if kind == "half" else (za, zb)):
        P.tube(m, "trim", (inner, b.up, z), (-min(ax, abs(inner) - 0.4) + 0.6, b.up, z), 1.1 * q, IRON, 8, "track_hub", None)
    if k.id != "x":
        foot = f.size.sill + b.lift + 1.4
        for z in ((zb - 6.4, zb + 5.6) if kind == "half" else (za + 6.6, zb - 6.6)):
            m.rod("trim", (inner + 0.5, y, z), (inner + 1.2, foot, z), (0.7, 0.45), BLACK, "track_post")
            m.box("trim", inner + 0.1, foot - 0.3, z - 1.2, inner + 2.4, foot + 0.2, z + 1.2, BLACK, name="track_post_top")
    if kind != "half":  # a guard along over the top of it, turned down at both ends
        t, e = b.top + 0.85 * q, k.w / 2 + 0.15
        m.box("body", x - e, t, za - 0.4, x + e - 0.2, t + 0.3, zb + 0.4, PAINT, name="track_guard", split=15)
        for z, d in ((za, -1), (zb, 1)):
            z += d * 0.4
            m.surface("body", [(x - e, t + 0.15, z), (x + e - 0.2, t + 0.15, z), (x + e - 0.2, t - 1.5 * q, z + d * 4.0 * q), (x - e, t - 1.5 * q, z + d * 4.0 * q)], PAINT, out=(0, 1, d * 0.4), back=PAINT, name="track_guard")
            m.box("trim", x - e, t - 2.6 * q, z + d * 4.0 * q - 0.12, x + e - 0.2, t - 1.4 * q, z + d * 4.0 * q + 0.12, M.rubber, name="mud_flap")
        if kind == "tank":  # and skirts of plate, hung from it, over the top run only
            n = max(3, round((zb - za) / (6.0 * q)))
            for i in range(n):
                z0, z1 = za + (zb - za) * i / n + 0.12, za + (zb - za) * (i + 1) / n - 0.12
                m.box("body", x - e - 0.3, t - 2.7 * q, z0, x - e + 0.05, t + 0.35, z1, EDGED, name="track_skirt")
                for z in (z0 + 0.7, z1 - 0.7):
                    m.box("trim", x - e - 0.45, t - 0.5, z - 0.22, x - e - 0.25, t - 0.06, z + 0.22, M.steel, name="bolt", share="skbolt")


def on_bogie(kind):
    return "bogie", lambda m, f: structure(m, f, kind)


class Roller:
    """A wheel in a track: what it does there, and how big."""

    def __init__(self, role, id, kind):
        k = LINKS[id]
        self.role, self.k = role, k
        end = ENDS[id] * (0.92 if kind == "half" else 1.0)
        self.r = {"end": end, "road": ROAD[kind][id], "return": RETURN[id]}[role] - k.th
        self.q, self.w = k.w / 5.0, k.w / 2 - 0.35 * k.w / 5.0


def rollers(kind):
    return {"%s_%s" % (role, id): Roller(role, id, kind) for role in ("end", "road") + (("return",) if kind == "sport" else ()) for id in LINKS}


def disc_face(R, metal, holes, at=0.62, size=0.16, rim=0.86, tire=None):
    """A pressed wheel: holes round it, a lip, and a rubber tire on it."""
    base = M.flat(metal, 0.07, edged=False)

    def f(F, rgba):
        rr, th = P.polar(F, ZERO)
        base(F, rgba)
        rgba[..., :3] *= (1 + 0.12 * np.cos(rr / R * 9))[..., None]
        if holes:
            seg = 2 * math.pi / holes
            a = (th + seg / 2) % seg - seg / 2
            d = np.hypot(rr * np.cos(a) - R * at, rr * np.sin(a))
            rgba[d < R * (size + 0.04), :3] *= 0.7
            rgba[d < R * size, :3] = (16, 16, 18)
        if tire:
            rgba[rr > R * rim, :3] = tire
            rgba[np.abs(rr - R * rim) < 0.13, :3] = (20, 20, 22)
    return f


def track_wheel(m, w, kind):
    r, q, h = w.r, w.q, w.w
    if w.role == "return":
        for s in (-1, 1):
            P.tube(m, "trim", (s * h * 0.35, 0, 0), (s * h, 0, 0), r, RUB, 10, "return_roller", "ret")
        P.tube(m, "trim", (-h - 0.2 * q, 0, 0), (h, 0, 0), r * 0.45, STEEL, 8, "roller_pin", None)
        return
    if w.role == "end":  # the sprocket, toothed, and the wheel at the front the belt's kept tight with, which looks like it
        n = 11
        for s in (-1, 1):
            x = s * h * 0.62
            P.disc(m, "body", (x, 0, 0), x - 0.3 * q, r * 0.86, disc_face(r * 0.86, M.PAINT_LIGHT if hasattr(M, "PAINT_LIGHT") else (206, 208, 212), 5, 0.58, 0.18), 0, "sprocket%d" % s, "sprocket")
            P.tube(m, "trim", (x - 0.28 * q, 0, 0), (x + 0.28 * q, 0, 0), r * 0.85, STEEL, 14, "sprocket_rim", "sprim")
            for i in range(n):
                with m.placed((360.0 * i / n, 0, 0)):
                    m.box("trim", x - 0.3 * q, r * 0.82, -0.42 * q, x + 0.3 * q, r + 0.25 * q, 0.42 * q, STEEL, name="sprocket_tooth", share="tooth")
        P.tube(m, "trim", (-h * 0.62 - 0.9 * q, 0, 0), (h * 0.9, 0, 0), r * 0.32, IRON, 10, "sprocket_hub", None)
        for i in range(6):
            t = 2 * math.pi * i / 6
            y, z, e = r * 0.21 * math.cos(t), r * 0.21 * math.sin(t), 0.15 * q
            m.box("trim", -h * 0.62 - 1.05 * q, y - e, z - e, -h * 0.62 - 0.88 * q, y + e, z + e, M.steel, name="bolt", share="spbolt")
        return
    metal = (206, 208, 212)
    holes = {"tank": 6, "sport": 0, "half": 5}[kind]
    for s in (-1, 1):
        x0, x1 = (-h, -h * 0.28) if s < 0 else (h * 0.28, h)
        m.ring("trim", ((x0 + x1) / 2, 0, 0), r - 0.62 * q, r, (x1 - x0) / 2, 14 if kind == "tank" else 10, {"*": M.rubber}, 0, "road_tire", "roadt")
        P.disc(m, "body", ((x0 + x1) / 2, 0, 0), x0 + 0.16 * q, r - 0.55 * q, disc_face(r - 0.55 * q, metal, holes, 0.6, 0.17, 0.93, (60, 61, 66)), 0, "road%d" % s, "road_wheel")
        P.tube(m, "trim", (x0 + 0.3 * q, 0, 0), (x1 - 0.1, 0, 0), r - 0.6 * q, IRON, 10, "road_wheel_back", "rwb%d" % s)
    P.tube(m, "trim", (-h - 0.35 * q, 0, 0), (-h + 0.4 * q, 0, 0), r * 0.30, STEEL, 8, "road_hub", None)
    P.tube(m, "trim", (-h - 0.5 * q, 0, 0), (-h - 0.35 * q, 0, 0), r * 0.18, RED if kind == "sport" else IRON, 8, "road_cap", None)


def wheels_of(kind):
    return "roller_" + kind, lambda m, w: track_wheel(m, w, kind)


# A link: its outside is up, at 0, and it goes along z.

def track_rubber(m, k):
    """One endless band, with bars molded on it."""
    h, p, t, q = k.w / 2, k.pitch / 2, k.th, k.w / 5
    m.box("trim", -h, -t, -p - 0.1, h, -0.45 * t, p + 0.1, RUB, name="belt")
    for s in (-1, 1):
        m.box("trim", s * h * 0.5 - h * 0.48, -0.5 * t, -0.2 * p - 0.42 * p, s * h * 0.5 + h * 0.48, 0.18, -0.2 * p + 0.42 * p, M.rubber, rot=(0, s * 14, 0), pivot=(s * h * 0.5, 0, 0), name="belt_bar", share="bbar%d" % s)
    m.box("trim", -0.45 * q, -t - 0.9 * q, -0.4 * p, 0.45 * q, -t + 0.05, 0.4 * p, RUB, name="belt_guide")


def track_steel(m, k):
    """Cast shoes, pinned end to end."""
    h, p, t, q = k.w / 2, k.pitch / 2, k.th, k.w / 5
    cast = M.flat((104, 102, 100), 0.12)
    for s in (-1, 1):
        m.box("trim", s * h * 0.52 - h * 0.40, -t, -p * 0.86, s * h * 0.52 + h * 0.40, -0.1, p * 0.62, cast, name="track_shoe", share="shoe")
        m.box("trim", s * h * 0.52 - h * 0.40, -0.15, -p * 0.5, s * h * 0.52 + h * 0.40, 0.2, -p * 0.12, cast, name="track_grouser", share="grouser")
        m.box("trim", s * h - 0.35 * q, -t * 0.95, -p * 0.2, s * h + 0.1 * q, -t * 0.1, p * 1.05, IRON, name="end_connector", share="connector")
    P.tube(m, "trim", (-h, -t * 0.5, p * 0.9), (h, -t * 0.5, p * 0.9), 0.32 * q ** 0.5, STEEL, 6, "track_pin", None)
    m.rod("trim", (0, -t * 0.9, 0), (0, -t - 1.2 * q, 0), (0.34 * q, 0.5 * p), cast, "guide_horn")


def track_snow(m, k):
    """Belts as wide as they'll go, with a bar of aluminum across every one of them."""
    h, p, t, q = k.w / 2 + 0.35, k.pitch / 2, k.th, k.w / 5
    for x in (-0.66, 0, 0.66):
        m.box("trim", x * h - h * 0.25, -t * 0.75, -p - 0.1, x * h + h * 0.25, -t * 0.4, p + 0.1, M.flat((38, 38, 41), 0.08), name="belt", share="sbelt")
    alu = M.brushed((206, 209, 215))
    m.box("trim", -h, -t * 0.45, -0.42 * p, h, 0.0, 0.42 * p, alu, name="grouser")
    m.box("trim", -h, -0.05, -0.12 * p, h, 0.55 * q ** 0.5, 0.12 * p, {"*": alu, "north": M.slats((206, 209, 215), (150, 153, 160), 0.8, 0.3, vertical=True), "south": alu}, name="grouser_blade")
    for x in (-0.66, 0, 0.66):
        m.box("trim", x * h - 0.24 * q, -0.05, -0.36 * p, x * h + 0.24 * q, 0.14, 0.36 * p, M.steel, name="bolt", share="snbolt")
    m.box("trim", -0.4 * q, -t - 0.8 * q, -0.3 * p, 0.4 * q, -t * 0.7, 0.3 * p, RUB, name="belt_guide")


def track_spiked(m, k):
    """Steel, and then more steel, pointing outward."""
    h, p, t, q = k.w / 2, k.pitch / 2, k.th, k.w / 5
    dark = M.flat((58, 56, 58), 0.12)
    m.box("trim", -h, -t, -p * 0.84, h, -0.1, p * 0.6, dark, name="track_shoe")
    P.tube(m, "trim", (-h - 0.1, -t * 0.5, p * 0.88), (h + 0.1, -t * 0.5, p * 0.88), 0.34 * q ** 0.5, M.flat((150, 60, 40), 0.1), 6, "track_pin", None)
    for x in (-0.72, -0.24, 0.24, 0.72):
        m.box("trim", x * h - 0.36 * q, -0.15, -0.5 * p, x * h + 0.36 * q, 0.15 * q, 0.3 * p, dark, name="spike_foot", share="spfoot")
        m.box("trim", x * h - 0.17 * q, 0.1, -0.1 * p - 0.17 * q, x * h + 0.17 * q, 0.75 * q, -0.1 * p + 0.17 * q, M.flat((206, 208, 214), 0.05), rot=(0, 45, 0), pivot=(x * h, 0, -0.1 * p), name="spike", share="spike")
    m.rod("trim", (0, -t * 0.9, 0), (0, -t - 1.2 * q, 0), (0.34 * q, 0.5 * p), dark, "guide_horn")


# ---------------------------------------------------------------- hulls

HULLS = D.FRAMES


def clear(f):
    """How far out a hull can come beside the wheels, or what's in their place, without rubbing."""
    if f.on is not f.size:
        return f.size.W
    return min(f.size.track - 4.2, f.size.W - 6.4)


def arch_top(f):
    """How high what's hung along the sides has to be to clear the wheels, from the body's own ground."""
    return f.hub + max(f.wheels) + (1.2 if f.on is not f.size else -2.2)


def hull_boat(m, f):
    """A tub under the whole car: a bow ahead of the bumper, a flat bottom, and a rubbing strake along the sills."""
    s = f.size
    y, deep, x = s.sill, 2.0, clear(f)
    w = s.W * (0.62 if f.single or s.id == "c" else 0.86)
    n, t = f.nose, f.tail
    base = y - deep
    # The bow: from the chin out and up to a stem.
    bow = [(n - 9.6, 0.25, y + 4.2, y + 5.0), (n - 8.0, w * 0.36, y + 1.8, y + 4.4), (n - 5.4, w * 0.70, y - 0.2, y + 3.3), (n - 2.4, w * 0.94, base + 0.6, y + 2.0), (n + 0.6, w, base + 0.1, y + 1.0),
           (n + 3.4, min(w, x + 1.5), base, y + 0.6)]
    sec = [(z, [(0, lo), (r * 0.62, lo + 0.25 * (hi - lo)), (r, hi - 0.35), (r, hi), (0, hi + 0.1)]) for z, r, lo, hi in bow]
    m.loft("body", sec, [PAINT, PAINT, M.flat((236, 234, 226), 0.04), PAINT], name="bow", tol=0.4)
    # Its deck, of wood: a color of its own, whatever the car's is.
    deck = [(z, [(0, hi - 0.1), (max(0.1, r - 0.45), hi - 0.1), (max(0.1, r - 0.45), hi + 0.16), (0, hi + 0.26)]) for z, r, lo, hi in bow]
    m.loft("trim", deck, [None, M.flat((150, 106, 62), 0.05), M.planks((186, 138, 86), 2.0), None], name="bow_deck", tol=0.4, out=(0, 1, 0))
    m.rod("trim", (0, bow[0][2] - 0.3, bow[0][0] - 0.3), (0, bow[3][2], bow[3][0]), 0.32, M.chrome, "stem")
    # The bottom, keel and all.
    m.box("body", -x, base, n + 3.2, x, y - 0.1, t - 1.0, EDGED, name="hull_tub", split=15)
    m.box("trim", -0.6, base - 0.6, n + 4.0, 0.6, base, t - 2.0, M.flat((232, 230, 222), 0.05), name="keel", split=15)
    for q in (-1, 1):
        m.box("trim", q * x * 0.6 - 0.35, base - 0.3, n + 6.0, q * x * 0.6 + 0.35, base, t - 2.0, M.flat((232, 230, 222), 0.05), name="bilge_keel", split=15)
        # the strake along the side, between the wheels
        a, b = f.axles[0] + s.R + 1.0, f.axles[1] - s.R - 1.0
        if f.on is not s:
            a, b = f.cowl, f.bulk
        m.box("body", q * (s.W + 0.35) - 0.55, y - 0.2, a, q * (s.W + 0.35) + 0.55, y + 1.7, b, PAINT, name="strake", split=15)
        m.box("trim", q * (s.W + 0.95) - 0.25, y + 0.5, a - 0.1, q * (s.W + 0.95) + 0.25, y + 1.1, b + 0.1, M.rubber, name="rub_rail", split=15)
        m.box("trim", q * s.W * 0.5 - 0.5, y + 1.5, n - 2.6, q * s.W * 0.5 + 0.5, y + 2.3, n - 1.8, M.chrome, name="cleat")
    # The transom, with drain plugs in it. Do them up.
    tw = min(w, x + 1.0) * (0.6 if f.single else 1.0)
    m.box("body", -tw, base + 0.2, t - 1.2, tw, y + 1.2, t - 0.1, PAINT, name="transom")
    for q in (-1, 1):
        P.tube(m, "trim", (q * tw * 0.7, base + 1.0, t - 0.2), (q * tw * 0.7, base + 1.0, t + 0.2), 0.4, BRASS, 8, "drain_plug", "plug")


def float_line(f):
    """Where a float runs along each side: how high."""
    s = f.size
    return max(s.mid + 0.8, arch_top(f) + 2.4)


def hull_pontoons(m, f):
    """A pair of aluminum floats off a party barge, on brackets along both sides."""
    s = f.size
    y, r = float_line(f), 2.5
    x = s.W + 0.9 + r
    n, t = f.nose - 2.0, f.tail + 2.0
    skin = M.on(M.brushed((198, 201, 208)), M.slats((206, 209, 216), (160, 163, 170), 6.0, 0.35))
    for q in (-1, 1):
        prof = [(n - 4.4, 0.4), (n - 3.0, r * 0.62), (n - 0.6, r), (t - 0.4, r), (t + 0.6, r * 0.9), (t + 0.8, 0.0)]
        P.lathe(m, "trim", (q * x, y, 0), prof[:3], 12, M.brushed((186, 189, 196)), "float_nose")
        k = max(2, round((t - n) / 14))
        for i in range(k):
            a, b = n - 0.6 + (t - 0.4 - n + 0.6) * i / k, n - 0.6 + (t - 0.4 - n + 0.6) * (i + 1) / k
            P.lathe(m, "trim", (q * x, y, 0), [(a, r), (b, r)], 12, skin, "float")
        P.lathe(m, "trim", (q * x, y, 0), prof[3:], 12, M.brushed((186, 189, 196)), "float_end")
        for z in np.linspace(n + 3.0, t - 4.0, max(3, k + 1)):  # bands round it, and what they hang from
            m.ring("trim", (q * x, y, z), r, r + 0.22, 0.4, 12, BLACK, 2, "float_band", "fband")
            m.rod("trim", (q * (x - r + 0.4), y + 0.2, z), (q * (s.W - 2.6), max(s.sill + 0.6, y - 4.2), z), (0.55, 0.45), BLACK, "float_bracket")
        m.box("body", q * x - 1.2, y + r - 0.12, n + 1.0, q * x + 1.2, y + r + 0.22, t - 2.0, EDGED, name="float_deck", split=15)
        m.box("trim", q * x - 0.3, y - r - 0.5, n, q * x + 0.3, y - r + 0.1, t - 1.0, BLACK, name="float_keel", split=15)


def hull_collar(m, f):
    """An inflatable tube all the way round, laced on, with a rope to hang on to."""
    s = f.size
    ys, r = float_line(f), 1.9
    yf = s.sill + 2.2 if f.on is s else s.sill + 1.0
    orange = M.on(M.flat((240, 104, 32), 0.06, edged=False), M.slats((244, 110, 36), (206, 80, 20), 5.0, 0.22, vertical=True))
    white = M.flat((238, 236, 228), 0.05, edged=False)
    w, n, t = s.W + 0.3 + r, f.nose - 1.6 - r, f.tail + 1.2 + r
    kn = 0.55 if f.single or s.id == "c" else 0.80
    side = [(w, ys, f.axles[0] - 1.0), (w, ys, f.axles[1] + 1.0)]
    front = [(w * 0.99, ys * 0.72 + yf * 0.28, n + 6.6), (w * 0.90, (ys + yf) / 2 - 0.4, n + 2.6), (w * kn * 0.8, yf + 0.2, n + 0.2), (0, yf, n - 0.3)]
    kt = 0.5 if f.single else 0.86
    back = [(w * (0.97 if not f.single else 0.8), ys * 0.8 + yf * 0.2, t - 4.4), (w * kt, (ys + yf) / 2, t - 1.2), (w * kt * 0.6, yf + 0.3, t), (0, yf, t + 0.1)]
    line = list(reversed(front)) + side + back
    for q in (-1, 1):
        for i, (a, b) in enumerate(zip(line, line[1:])):
            tube(m, [(q * a[0], a[1], a[2]), (q * b[0], b[1], b[2])], r, white if i in (2, 6) else orange, 10, "collar")
        for a in line[1:-1]:
            ball(m, (q * a[0], a[1], a[2]), r, orange, "collar_joint")
        for a, b in zip(line, line[1:]):  # the rope
            m.rod("trim", (q * (a[0] + (r + 0.1) * (a[0] > 0.1)), a[1] + 0.3, a[2]), (q * (b[0] + (r + 0.1) * (b[0] > 0.1)), b[1] + 0.3, b[2]), 0.2, M.flat((226, 220, 200), 0.1), "grab_rope")
        k = max(3, round((side[1][2] - side[0][2]) / 6))
        for i in range(k):
            z = side[0][2] + (side[1][2] - side[0][2]) * (i + 0.5) / k
            m.box("trim", q * w - r - 0.12, ys - 0.5, z - 0.5, q * w + r + 0.12, ys + 0.5, z + 0.5, white, name="collar_patch", share="patch")
        P.tube(m, "trim", (q * w, ys + r - 0.1, side[0][2] + 1.4), (q * w, ys + r + 0.5, side[0][2] + 1.4), 0.45, BLACK, 8, "valve", "valve")


def tube(m, pts, r, mat, n, name):
    """A fat round tube from one point to another, any way it points."""
    a, b = (np.array(p, float) for p in pts)
    L = np.linalg.norm(b - a)
    d = (b - a) / L
    u = np.cross(d, (0, 1, 0) if abs(d[1]) < 0.9 else (0, 0, 1))
    u /= np.linalg.norm(u)
    v = np.cross(d, u)
    for i in range(n):
        t0, t1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n
        p, q = (u * math.cos(t) + v * math.sin(t) for t in (t0, t1))
        m.panel("trim", [a + p * r, a + q * r, b + q * r, b + p * r], mat, out=p + q, name=name)


def ball(m, c, r, mat, name):
    """What fills a bend between two of them."""
    c = np.array(c, float)
    for i in range(8):
        for j in range(-2, 2):
            a = [2 * math.pi * (i + k) / 8 for k in (0, 1)]
            e = [math.pi / 4 * (j + k) for k in (0, 1)]
            f = lambda A, E: c + r * 0.985 * np.array([math.cos(E) * math.cos(A), math.sin(E), math.cos(E) * math.sin(A)])
            pts = [f(a[0], e[0]), f(a[1], e[0]), f(a[1], e[1]), f(a[0], e[1])]
            m.surface("trim", pts, mat, out=tuple(np.mean(pts, 0) - c), name=name, tol=0.5)


def hull_drums(m, f):
    """Eight oil drums, some planks, and all the rope there was."""
    s = f.size
    y, r = float_line(f) + 0.4, 3.0
    x = s.W + 0.7 + r
    n, t = f.nose + 0.5, f.tail - 0.5
    k = max(3, min(6, round((t - n) / 11.5)))
    L = min(9.6, (t - n) / k - 0.9)
    coats = ((52, 98, 168), (176, 62, 42), (72, 120, 74), (206, 158, 40))

    def drum(c):
        base = M.flat(c, 0.12, edged=False)

        def g(F, rgba):
            base(F, rgba)
            u = (F.z - F.z.min()) / max(1e-6, F.z.max() - F.z.min())
            for a in (0.33, 0.67):
                rgba[np.abs(u - a) < 0.03, :3] *= 1.25
                rgba[np.abs(u - a - 0.045) < 0.02, :3] *= 0.75
            rust = np.sin(F.x * 3.1) + np.sin(F.y * 2.3 + F.z) + np.sin(F.z * 1.7)
            rgba[rust > 1.75, :3] = (122, 74, 46)
        return g
    wood, rope = M.wood((156, 116, 72)), M.flat((198, 168, 116), 0.14)
    for q in (-1, 1):
        for i in range(k):
            z = n + (t - n) * (i + 0.5) / k
            c = coats[(i + (q > 0) * 2) % 4]
            P.lathe(m, "trim", (q * x, y, z), [(-L / 2, r), (L / 2, r)], 12, drum(c), "drum")
            for d in (-1, 1):
                P.roundel(m, "trim", (q * x, y, z + d * L / 2), 2, d, r - 0.12, M.flat([v * 0.86 for v in c], 0.1, edged=False), "drum_end")
                m.ring("trim", (q * x, y, z + d * (L / 2 - 0.15)), r - 0.1, r + 0.22, 0.2, 12, M.flat([v * 0.8 for v in c], 0.1), 2, "drum_rim", "drim%d" % (coats.index(c)))
                m.ring("trim", (q * x, y, z + d * L * 0.27), r + 0.02, r + 0.35, 0.26, 12, rope, 2, "drum_rope", "drope")
            m.box("trim", q * x + q * 0.8 - 0.4, y + r * 0.45, z + L / 2 - 0.05, q * x + q * 0.8 + 0.4, y + r * 0.45 + 0.8, z + L / 2 + 0.15, STEEL, name="drum_bung")
        for e, w in ((y + r + 0.15, 1.3), (y - r - 0.85, 1.0)):  # planks along the top and the bottom of them
            m.box("trim", q * x - w, e, n - 0.8, q * x + w, e + 0.7, t + 0.8, wood, name="plank", split=15)
    for i in range(k):  # and across, under the car
        z = n + (t - n) * (i + 0.5) / k
        if min(abs(z - a) for a in f.axles) > 6.4:
            m.box("trim", -x - 0.6, s.sill - 1.1, z - 1.0, x + 0.6, s.sill - 0.4, z + 1.0, wood, name="plank", split=15)
            for q in (-1, 1):
                m.rod("trim", (q * (x - r - 0.05), s.sill - 0.6, z), (q * (x - r - 0.05), y, z), 0.3, rope, "lashing")


# ---------------------------------------------------------------- what pushes it through the water: zero is the propeller's middle

def screw(m, n, r, mat, pitch=28.0, bone="move", hub=0.55):
    """A propeller, about z."""
    P.lathe(m, bone, ZERO, [(-1.0, hub * 0.8), (-0.6, hub), (0.5, hub), (1.4, 0.12)], 8, mat, "prop_hub")
    for i in range(n):
        with m.placed((0, 0, 360.0 * i / n)):
            for a, b, wa, wb, tw in ((hub * 0.7, r * 0.5, 0.45, 0.85, 1.35), (r * 0.48, r * 0.8, 0.85, 0.95, 1.0), (r * 0.78, r, 0.95, 0.5, 0.8)):
                t = math.radians(pitch * tw)
                c, s = math.cos(t), math.sin(t)
                k = r / 2.6
                pts = [(-wa * k * c, a, -wa * k * s), (wa * k * c, a, wa * k * s), (wb * k * c, b, wb * k * s), (-wb * k * c, b, -wb * k * s)]
                m.surface(bone, pts, mat, out=(-s, 0, c), back=mat, name="prop_blade", tol=0.5)


def strut(m, up, back=-3.2, mat=None):
    """What holds a propeller out behind, and the shaft it's on."""
    mat = mat or SILVER
    P.tube(m, "trim", (0, 0, -1.0), (0, 0, -7.0), 0.36, M.steel, 8, "prop_shaft")
    P.tube(m, "trim", (0, 0, back + 1.4), (0, 0, back - 1.0), 0.75, mat, 8, "shaft_bearing")
    for q in (-1, 1):
        m.rod("trim", (0, 0.3, back), (q * 1.9, up, back - 0.6), (0.28, 0.7), mat, "shaft_strut")
    m.box("trim", -2.6, up - 0.1, back - 1.8, 2.6, up + 0.35, back + 0.6, mat, name="strut_plate")


def drive_prop(m):
    """One bronze screw, and a rudder behind it."""
    strut(m, 3.2)
    screw(m, 3, 2.5, BRASS)
    m.box("trim", -0.22, -2.4, 2.0, 0.22, 2.9, 4.6, EDGED if False else M.flat((226, 224, 214), 0.05), name="rudder")
    P.tube(m, "trim", (0, -2.5, 2.3), (0, 3.4, 2.3), 0.3, M.steel, 6, "rudder_post")
    m.box("trim", -0.5, 3.0, -4.6, 0.5, 3.5, 2.8, SILVER, name="rudder_arm")


def drive_twin(m):
    """The left one of a pair: four blades, in a ring."""
    strut(m, 3.0, mat=BLACK)
    screw(m, 4, 2.1, M.brushed((214, 216, 222)), 32.0)
    m.ring("trim", (0, 0, 0), 2.35, 2.75, 1.1, 14, YELLOW, 2, "prop_ring", "kort")
    m.box("trim", -0.5, 2.6, -1.0, 0.5, 3.6, 1.0, YELLOW, name="ring_mount")
    for a in (0, 90):
        with m.placed((0, 0, a)):
            m.box("trim", -2.4, -0.14, 1.3, 2.4, 0.14, 1.6, BLACK, name="prop_guard")


def drive_jet(m):
    """Sucks the water in underneath, and throws it out at the back."""
    P.lathe(m, "trim", ZERO, [(-6.0, 2.4), (-1.6, 2.4), (0.6, 1.9), (2.4, 1.5)], 12, SILVER, "jet_body")
    for z in (-5.4, -1.6, 0.6):
        m.ring("trim", (0, 0, z), 2.0, 2.85, 0.3, 12, BLACK, 2, "jet_flange", "jfl")
    m.ring("trim", (0, 0, 2.6), 1.2, 1.75, 0.5, 12, RED, 2, "jet_nozzle", "jnoz")
    P.roundel(m, "trim", (0, 0, 2.35), 2, 1, 1.3, M.void, "jet_mouth")
    screw(m, 5, 1.2, M.steel, 40.0, hub=0.4)
    for q in (-1, 1):  # the bucket that turns it back on itself, up out of the way
        m.box("trim", q * 1.95 - 0.18, -0.6, 0.4, q * 1.95 + 0.18, 1.6, 3.4, BLACK, name="bucket_arm")
        m.rod("trim", (q * 2.6, 1.8, -4.6), (q * 2.2, 0.4, 2.2), 0.24, M.chrome, "steer_ram")
    m.box("trim", -2.1, 1.5, 2.2, 2.1, 2.0, 4.0, BLACK, rot=(-24, 0, 0), pivot=(0, 1.7, 2.4), name="bucket")
    m.box("trim", -2.6, -2.9, -6.2, 2.6, -1.9, -2.4, {"*": BLACK, "down": M.slats((150, 153, 160), (18, 18, 20), 0.9, 0.45)}, name="intake_grate")


def drive_paddle(m):
    """A riverboat's wheel, about x."""
    R, h, n = 4.6, 8.2, 8
    white, red = M.flat((232, 228, 216), 0.06), M.flat((188, 44, 36), 0.08)
    P.tube(m, "move", (-h - 0.8, 0, 0), (h + 0.8, 0, 0), 0.5, IRON, 8, "paddle_shaft")
    for x in (-h + 0.6, 0, h - 0.6):
        for r in (R * 0.62, R - 0.2):
            m.ring("move", (x, 0, 0), r - 0.28, r, 0.22, 16, white, 0, "paddle_ring", "pring%.1f" % r)
        for i in range(n):
            with m.placed((360.0 * i / n, 0, 0), (0, 0, 0)):
                m.box("move", x - 0.2, 0.4, -0.22, x + 0.2, R, 0.22, white, name="paddle_spoke", share="pspoke")
    for i in range(n):
        with m.placed((360.0 * i / n, 0, 0)):
            m.box("move", -h, R - 1.7, -0.62, h, R + 0.3, -0.22, red, name="paddle_board", share="pboard", split=17)
    for q in (-1, 1):
        x = q * (h + 0.9)
        m.rod("trim", (x, 0.4, 0.4), (x, 1.4, -6.4), (0.7, 0.4), M.wood((150, 108, 66)), "paddle_arm")
        m.box("trim", x - 0.55, -0.9, -0.9, x + 0.55, 0.9, 0.9, IRON, name="paddle_bearing")
        m.rod("trim", (x, 0.6, -0.6), (x, 6.4, -5.8), 0.3, M.chrome, "paddle_stay")


def drive_outboard(m):
    """Clamp it on and pull the cord."""
    screw(m, 3, 1.9, BLACK, 30.0, hub=0.5)
    P.lathe(m, "trim", ZERO, [(-3.4, 0.1), (-2.4, 0.75), (-0.9, 0.8)], 8, M.flat((226, 228, 232), 0.04), "gear_case")
    m.box("trim", -0.32, -2.3, -2.2, 0.32, -0.5, -0.9, M.flat((226, 228, 232), 0.04), name="skeg")
    m.box("trim", -0.6, 0.4, -2.6, 0.6, 7.4, -0.6, M.flat((226, 228, 232), 0.04), name="leg")
    m.box("trim", -1.5, 2.2, -2.9, 1.5, 2.6, 0.9, M.flat((206, 208, 214), 0.04), name="cavitation_plate")
    # the powerhead
    red = M.on(M.flat((198, 32, 34), 0.03), M.slats((206, 36, 38), (236, 236, 236), 3.4, 0.5))
    m.box("trim", -2.1, 7.2, -4.4, 2.1, 8.4, 1.4, BLACK, name="powerhead_pan")
    m.box("body", -2.3, 8.3, -4.7, 2.3, 12.2, 1.7, EDGED, name="cowl")
    m.box("body", -1.9, 12.1, -4.2, 1.9, 13.2, 1.0, EDGED, name="cowl")
    for q in (-1, 1):
        m.box("trim", q * 2.32 - 0.06, 9.4, -4.0, q * 2.32 + 0.06, 10.6, 1.0, M.label("90 HP", (240, 240, 240), (28, 28, 32)), name="cowl_badge")
    m.box("trim", -1.2, 11.0, 1.6, 1.2, 12.0, 1.95, M.slats((20, 20, 22), (90, 92, 98), 0.5, 0.25), name="cowl_vent")
    m.rod("trim", (0, 9.2, -4.6), (0, 10.0, -9.4), 0.4, BLACK, "tiller", square=False)
    m.box("trim", -1.9, 4.4, -4.8, 1.9, 8.0, -2.6, SILVER, name="clamp_bracket")
    for q in (-1, 1):
        P.tube(m, "trim", (q * 1.1, 6.6, -4.8), (q * 1.1, 6.6, -6.2), 0.3, M.steel, 6, "clamp_screw", "cscrew")


# ---------------------------------------------------------------- jets: zero is the middle of the fan, in line with the nozzle

HOT = (120, 92, 84)


def scorched(z0, z1, cold=(196, 199, 206), hot=HOT):
    """Bare metal that's blue and brown where it's been hot: from z0 on, all the way by z1."""
    base = M.brushed(cold, 0.06, edged=False)

    def f(F, rgba):
        base(F, rgba)
        t = np.clip((F.z - z0) / (z1 - z0), 0, 1)[..., None]
        k = (0.5 + 0.5 * np.sin(F.z * 1.7 + 0.6 * np.sin(F.x * 2)))[..., None]
        rgba[..., :3] = rgba[..., :3] * (1 - t) + t * (np.array(hot) * (0.78 + 0.22 * k) + np.array([-18, 0, 44.0]) * (1 - k) * 0.7)
    return f


def fan(m, n, r, hub, mat=None, pitch=38.0, z=0.0, spiral=True):
    """A jet's fan, and the cone in the middle of it with a white swirl on."""
    mat = mat or M.flat((84, 88, 96), 0.05)

    def cone(F, rgba):
        M.flat((44, 46, 52), 0.04, edged=False)(F, rgba)
        a = np.arctan2(F.y, F.x)
        rr = np.hypot(F.x, F.y)
        rgba[np.abs(((a / (2 * math.pi) + rr / hub * 0.55) % 1.0) - 0.5) < 0.09, :3] = (238, 238, 238)
    P.lathe(m, "move", (0, 0, z), [(-hub * 1.5, 0.05), (-hub * 0.9, hub * 0.62), (0.2, hub)], 10, cone if spiral else mat, "spinner")
    t = math.radians(pitch)
    for i in range(n):
        with m.placed((0, 0, 360.0 * i / n)):
            for a, b, k in ((hub * 0.9, r * 0.62, 1.25), (r * 0.6, r, 0.8)):
                w0, w1 = 0.26 * r * 1.0, 0.30 * r
                c, s = math.cos(t * k), math.sin(t * k)
                pts = [(-w0 * s, a, z - w0 * c), (w0 * s, a, z + w0 * c), (w1 * s, b, z + w1 * c), (-w1 * s, b, z - w1 * c)]
                m.surface("move", pts, mat, out=(-c, 0, s), back=mat, name="fan_blade", tol=0.5)


def shell(m, prof, mat, n=14, bone="trim", name="jet_case", inside=None):
    """A turned case; `inside` is what's seen looking in at its ends."""
    P.lathe(m, bone, ZERO, prof, n, mat, name)
    if inside is not None:
        for (z0, r0), (z1, r1) in (prof[:2], prof[-2:]):
            for i in range(n):
                t0, t1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n
                k = 0.93
                pts = [(r0 * k * math.cos(t0), r0 * k * math.sin(t0), z0), (r0 * k * math.cos(t1), r0 * k * math.sin(t1), z0),
                       (r1 * k * math.cos(t1), r1 * k * math.sin(t1), z1), (r1 * k * math.cos(t0), r1 * k * math.sin(t0), z1)]
                d = (t0 + t1) / 2
                m.panel("trim", pts, inside, out=(-math.cos(d), -math.sin(d), 0), name=name + "_in")


def lip(m, z, r, t=0.35, mat=None, half=0.3, n=14, name="jet_lip"):
    m.ring("trim", (0, 0, z), r - t, r, half, n, mat or M.chrome, 2, name, None)


def cradle(m, foot, zs, r, w=4.2, mat=None):
    """The legs a jet stands on, `foot` below its middle."""
    mat = mat or BLACK
    for z in zs:
        m.ring("trim", (0, 0, z), r, r + 0.3, 0.45, 14, mat, 2, "jet_band", None)
        for q in (-1, 1):
            m.rod("trim", (q * r * 0.72, -r * 0.72, z), (q * w, -foot, z), (0.45, 0.6), mat, "jet_leg")
            m.rod("trim", (q * r * 0.72, -r * 0.72, z), (-q * w, -foot, z), (0.2, 0.3), mat, "jet_brace")
        m.box("trim", -w - 0.9, -foot - 0.25, z - 1.1, w + 0.9, -foot + 0.25, z + 1.1, mat, name="jet_foot")
    for q in (-1, 1):
        m.box("trim", q * w - 0.5, -foot - 0.35, min(zs) - 1.6, q * w + 0.5, -foot + 0.1, max(zs) + 1.6, mat, name="jet_rail")


def plumbing(m, r, z0, z1, n=5, seed=1):
    """Pipes and boxes over a bare engine's case."""
    rnd = np.random.RandomState(seed)
    kinds = (M.flat((196, 120, 60), 0.05, edged=False), M.steel, M.flat((206, 172, 60), 0.05, edged=False), BLACK)
    for i in range(n):
        a = math.radians(200 + 320 * i / n) if i < n - 1 else math.radians(90)
        x, y = math.cos(a) * (r + 0.25), math.sin(a) * (r + 0.25)
        a0, a1 = z0 + rnd.uniform(0, 1.2), z1 - rnd.uniform(0, 1.6)
        m.rod("trim", (x, y, a0), (x, y, a1), 0.2, kinds[i % 4], "jet_pipe")
        if i % 2 == 0:
            z = (a0 + a1) / 2
            m.box("trim", x - 0.7, y - 0.55, z - 1.0, x + 0.7, y + 0.55, z + 1.0, kinds[(i + 1) % 4], name="jet_box")


FOOT = {"pulse": 3.4, "turbojet": 4.6, "twin": 3.6, "turbofan": 6.2, "fighter": 5.0}


def jet_pulse(m):
    """A pipe with a flap at the front of it. Nothing else to go wrong; nothing at all to stop it being heard."""
    steel = scorched(-3.0, 8.0, (150, 146, 144))
    shell(m, [(-7.6, 1.5), (-6.6, 1.9), (-3.2, 1.9), (0.4, 1.0), (8.6, 1.0), (10.4, 1.35)], steel, 12, inside=M.void)
    m.ring("trim", (0, 0, -7.4), 1.0, 1.75, 0.5, 12, SILVER, 2, "valve_head", None)
    P.roundel(m, "trim", (0, 0, -7.7), 2, -1, 1.4, M.on(M.flat((120, 122, 128), 0.05, edged=False), M.dots((20, 20, 22), [(0.5 + 0.3 * math.cos(a), 0.5 + 0.3 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 9)[:-1]], 0.3)), "valve_plate")
    P.tube(m, "trim", (0, 1.8, -5.0), (0, 3.0, -5.0), 0.32, M.chrome, 6, "spark_plug")
    m.rod("trim", (0, 2.9, -5.0), (1.2, 0.8, -7.0), 0.13, RED, "plug_wire")
    m.rod("trim", (-1.7, 0.6, -6.4), (-3.4, -3.0, -5.0), 0.22, M.flat((206, 172, 60), 0.05, edged=False), "fuel_pipe")
    cradle(m, FOOT["pulse"], (-4.8, 5.6), 1.95, 3.0)
    m.ring("trim", (0, 0, 5.6), 1.0, 2.0, 0.3, 12, BLACK, 2, "heat_ring", None)


def jet_turbojet(m):
    """Off a trainer that didn't need it any more: a case, a mouth and a noise."""
    shell(m, [(-5.6, 3.1), (-5.0, 3.3), (-2.4, 3.2), (-1.4, 2.7), (2.4, 2.7), (4.0, 2.4), (7.6, 1.9)], scorched(1.0, 7.0), 14, inside=M.void)
    lip(m, -5.6, 3.35)
    fan(m, 11, 2.9, 0.95, z=-3.2)
    P.roundel(m, "trim", (0, 0, -1.6), 2, -1, 3.0, M.void, "jet_throat")
    P.roundel(m, "trim", (0, 0, 5.4), 2, 1, 2.0, M.flat((60, 34, 26), 0.05, edged=False), "jet_throat")
    P.lathe(m, "trim", ZERO, [(5.4, 0.9), (8.0, 0.1)], 8, scorched(4, 7), "tail_cone")
    plumbing(m, 2.75, -1.2, 3.6)
    for z in (-1.4, 2.4):
        m.ring("trim", (0, 0, z), 2.7, 3.05, 0.25, 14, STEEL, 2, "jet_flange", None)
    cradle(m, FOOT["turbojet"], (-3.6, 3.0), 3.25)


def jet_twin(m):
    """The left one of a pair of little ones, in a painted pod."""
    shell(m, [(-6.0, 1.9), (-5.2, 2.3), (-0.6, 2.4), (3.4, 2.0), (5.0, 1.6)], PAINT, 12, "body", "jet_pod", inside=M.void)
    shell(m, [(4.6, 1.35), (7.0, 1.2)], scorched(3, 6), 12, inside=M.void)
    lip(m, -6.0, 2.1, 0.4)
    fan(m, 9, 1.85, 0.7, z=-4.4)
    P.roundel(m, "trim", (0, 0, -3.2), 2, -1, 2.0, M.void, "jet_throat")
    P.roundel(m, "trim", (0, 0, 5.6), 2, 1, 1.2, M.flat((60, 34, 26), 0.05, edged=False), "jet_throat")
    m.box("body", -0.5, -FOOT["twin"], -3.4, 0.5, -1.8, 2.6, EDGED, name="jet_pylon")
    m.box("trim", -1.6, -FOOT["twin"] - 0.25, -3.8, 1.6, -FOOT["twin"] + 0.25, 3.0, BLACK, name="jet_foot")
    m.box("trim", 0.4, -0.6, -2.2, 3.4, 0.4, 1.4, BLACK, name="jet_tie")  # across to the other one
    m.ring("trim", (0, 0, 0.4), 2.2, 2.52, 0.18, 12, M.flat((232, 232, 234), 0.03), 2, "jet_stripe", None)


def jet_turbofan(m):
    """Off an airliner. The mouth's as wide as the car's roof."""
    shell(m, [(-6.4, 4.6), (-5.6, 5.1), (-1.6, 5.2), (2.4, 4.7), (4.2, 4.2)], PAINT, 18, "body", "nacelle", inside=M.flat((70, 72, 78), 0.04, edged=False))
    lip(m, -6.4, 4.9, 0.55, M.chrome, 0.45, 18)
    fan(m, 16, 4.55, 1.35, M.flat((96, 100, 110), 0.05), z=-4.2)
    P.roundel(m, "trim", (0, 0, -2.6), 2, -1, 4.7, M.flat((24, 24, 27), 0.03, edged=False), "jet_throat")
    P.roundel(m, "trim", (0, 0, 3.0), 2, 1, 4.3, M.flat((34, 34, 38), 0.03, edged=False), "bypass")
    shell(m, [(2.6, 2.9), (5.4, 2.6), (7.6, 2.0)], scorched(3, 7), 14, inside=M.void)
    P.lathe(m, "trim", ZERO, [(6.0, 1.3), (9.6, 0.1)], 10, scorched(4, 8), "tail_cone")
    P.roundel(m, "trim", (0, 0, 6.2), 2, 1, 2.2, M.flat((60, 34, 26), 0.05, edged=False), "jet_throat")
    m.ring("trim", (0, 0, 0.6), 4.95, 5.12, 0.2, 18, M.flat((40, 41, 46), 0.03), 2, "cowl_seam", None)
    for q in (-1, 1):
        m.box("trim", q * 5.05 - 0.12, -0.5, -4.6, q * 5.05 + 0.12, 0.8, -1.8, M.hazard((214, 40, 36), (240, 240, 240)), name="keep_clear")
    f = FOOT["turbofan"]
    m.box("trim", -1.3, -f, -3.2, 1.3, -4.6, 3.0, BLACK, name="jet_pylon")
    for z in (-3.0, 2.6):
        for q in (-1, 1):
            m.rod("trim", (q * 3.5, -3.6, z), (q * 4.6, -f, z), (0.5, 0.7), BLACK, "jet_leg")
        m.box("trim", -5.6, -f - 0.25, z - 1.1, 5.6, -f + 0.25, z + 1.1, BLACK, name="jet_foot")


def jet_fighter(m):
    """With an afterburner. Somebody signed for it; nobody will say who."""
    olive = M.flat((92, 96, 90), 0.08)
    shell(m, [(-7.0, 2.9), (-6.2, 3.2), (-2.8, 3.3), (-1.8, 2.9), (3.0, 3.0), (3.8, 3.4), (7.4, 3.4)], M.on(olive, M.slats((92, 96, 90), (66, 69, 65), 2.6, 0.2)), 16, inside=M.void)
    lip(m, -7.0, 3.15, 0.4, SILVER, 0.35, 16)
    fan(m, 13, 2.9, 1.0, M.flat((120, 124, 134), 0.05), z=-4.8, spiral=False)
    P.roundel(m, "trim", (0, 0, -3.2), 2, -1, 3.0, M.void, "jet_throat")
    # The nozzle: petals, one over the other, that have seen some heat.
    n = 16
    for i in range(n):
        t0, t1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1.12) / n
        o = 0.12 * (i % 2)
        r0, r1 = 3.35 + o, 2.55 + o
        pts = [(r0 * math.cos(t0), r0 * math.sin(t0), 7.2), (r0 * math.cos(t1), r0 * math.sin(t1), 7.2), (r1 * math.cos(t1), r1 * math.sin(t1), 11.2), (r1 * math.cos(t0), r1 * math.sin(t0), 11.2)]
        d = (t0 + t1) / 2
        m.surface("trim", pts, scorched(5.5, 11.0, (120, 118, 122), (92, 70, 66)), out=(math.cos(d), math.sin(d), 0.3), back=M.flat((40, 30, 28), 0.08), name="petal", tol=0.4)
    P.roundel(m, "trim", (0, 0, 6.6), 2, 1, 3.3, M.on(M.flat((46, 34, 32), 0.05, edged=False), M.dots((210, 110, 50), [(0.5 + k * math.cos(a), 0.5 + k * math.sin(a)) for k in (0.18, 0.34) for a in np.linspace(0, 2 * math.pi, 13)[:-1]], 0.2)), "flame_holder")
    plumbing(m, 3.0, -1.6, 3.0, 7, 5)
    m.box("trim", -1.6, 2.8, -1.4, 1.6, 4.0, 2.2, M.flat((62, 64, 66), 0.06), name="gearbox")
    for q in (-1, 1):
        m.box("trim", q * 3.3 - 0.1, -0.7, 4.2, q * 3.3 + 0.1, 0.7, 7.0, M.label("DANGER", (236, 236, 236), (190, 36, 32)), name="danger")
    cradle(m, FOOT["fighter"], (-4.4, 5.0), 3.42, 4.4)


# ---------------------------------------------------------------- where it all goes

def loops(f):
    """For frames.json: the shape of each track on a frame, or nothing if it takes none."""
    if f.id not in BOGIES:
        return {}
    out = {}
    for kind in ("tank", "sport", "half"):
        b = Bogie(f, kind)
        r = lambda *v: [round(float(x), 3) for x in v]
        out[kind] = {"x": round(b.x, 3), "hub": round(b.up, 3), "lift": b.lift, "top": round(b.top, 3), "size": b.link.id, "pitch": b.link.pitch, "thick": b.link.th, "width": b.link.w,
                     "hull": [r(*h) for h in b.hull], "wheels": [[role] + r(z, y, Roller(role, b.link.id, kind).r) for role, z, y in b.wheels]}
    return out


def places(f):
    s, r = f.size, f.rear
    top = r.deck if r.bend is None else float(r.bend(np.array([[0, r.deck, r.len]], float))[0][1])
    out = {"hull": [(f.id, 0, 0, 0, False, False)], "jet": [("", 0, round(top + 0.3, 2), round(f.tail - 1.6, 2), False, False)]}
    y = s.sill
    out["water_drive"] = [("", 0, y, f.tail + 3.4, False, False)]
    out["twin_drive"] = [("", q * s.W * (0.26 if f.single else 0.42), y, f.tail + 3.0, q > 0, False) for q in (-1, 1)]
    out["paddle_drive"] = [("", 0, y + 4.2, f.tail + 6.8, False, False)]
    if f.id in BOGIES:
        out["rollers_left"], out["rollers_right"] = [(f.id, 0, 0, 0, False, False)], [(f.id, 0, 0, 0, True, False)]
    return out


PARTS = {
    "rollers_tank": on_bogie("tank"), "rollers_sport": on_bogie("sport"), "rollers_half": on_bogie("half"),
    "rollers_tank_wheel": wheels_of("tank"), "rollers_sport_wheel": wheels_of("sport"), "rollers_half_wheel": wheels_of("half"),
    "track_rubber": ("link", track_rubber), "track_steel": ("link", track_steel), "track_snow": ("link", track_snow), "track_spiked": ("link", track_spiked),
    "hull_boat": ("hull", hull_boat), "hull_pontoons": ("hull", hull_pontoons), "hull_collar": ("hull", hull_collar), "hull_drums": ("hull", hull_drums),
    "waterdrive_prop": ("one", drive_prop), "waterdrive_twin": ("one", drive_twin), "waterdrive_jet": ("one", drive_jet), "waterdrive_paddle": ("one", drive_paddle),
    "waterdrive_outboard": ("one", drive_outboard),
    "jet_pulse": ("one", jet_pulse), "jet_turbojet": ("one", jet_turbojet), "jet_twin": ("one", jet_twin), "jet_turbofan": ("one", jet_turbofan),
    "jet_fighter": ("one", jet_fighter),
}
