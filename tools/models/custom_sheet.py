"""Panels shaped by hand at the Sheet Metal Bench: what a hood and a set of fenders are before anybody's worked them.

    python3 tools/models/custom_sheet.py        writes data/reikocars/custom/sheets.json

The metal itself is made by the game, whatever's been done to it (custom/SheetMesh.java), over the surfaces in sheets.json: a grid of
points for each front's hood, for round each of its wheels, and for round the wheels of each rear; for each door, each cabin's roof, and
each rear's trunk lid, of the three sorts that have one. What's here as a part is only what doesn't change (a car's sides, under the
fenders; a door's window, and the lining of it), and dabs of what the metal's made to look like, high up over the car, where the game
knows to find them: see `dabs`."""
import json
import math
import os

import numpy as np

import custom_cabin as C
import custom_dims as D
import custom_front as F
import custom_rear as R
import custom_rods
import mats as M
from body import Body
from covers import INSERT, hide

# How big a hood's pattern is, across and from the nose back, and a fender's, along the wheel and in from its edge: in pixels, as
# com.reiko.cars.sheet.Panel has them.
HOOD, FENDER = (24, 16), (28, 6)
STEEL = M.brushed((150, 153, 160), 0.07, edged=False)
GAP = M.flat((11, 11, 13), 0.10, edged=False)
UNDER = M.flat((58, 60, 65), 0.10, edged=False)
MESH = M.mesh((14, 15, 17), (60, 62, 68), 0.75)


def dabs(m, w, h, gap=(), more=()):
    """The whole pattern in paint, and then a bit of each thing there is on it, in rows: paint, bare steel, what's dark in a hole, the
    underneath, and wire mesh; and then whatever `more` there is of its own. (SheetMesh.java counts on this order.) `gap` is which of the
    pattern's edges have one between them and the next panel, that wants drawing: "front", "back", "low" and "high", as it's laid out."""
    def round_(F, rgba):
        a, b, line = F.a - F.a.min(), F.b - F.b.min(), 0.27
        near = np.zeros(a.shape, bool)
        for side in gap:
            near |= {"front": a < line, "back": a > a.max() - line, "high": b < line, "low": b > b.max() - line}[side]
        rgba[..., :3] = np.where(near[..., None], rgba[..., :3] * 0.42, rgba[..., :3])
    paint = M.on(M.paint, round_) if gap else M.paint
    for i, (a, b, bone, mat) in enumerate(((w, h, "body", paint), (8, 6, "body", M.paint), (8, 6, "trim", STEEL), (4, 3, "trim", GAP), (8, 6, "trim", UNDER), (8, 6, "trim", MESH), *more)):
        z = -90 + 22 * i
        m.panel(bone, [(0, 200, z), (a, 200, z), (a, 200, z + b), (0, 200, z + b)], mat, out=(0, 1, 0), name="dab", ao=0.0, shades=False, grow=0.0)


def keep_bend(fn):
    """The dabs are above whatever a front's bent to."""
    def f(m, a):
        fn(m, a)
        if m.bend is not None:
            was = m.bend
            m.bend = lambda p: np.where(p[:, 1:2] > 150, p, was(p))
    return f


@keep_bend
def hood_handmade(m, f):
    dabs(m, *HOOD)


@keep_bend
def fenders_handmade(m, f):
    b = F.side(m, f)
    F.seams(m, f)
    if not f.open:
        F.arch(m, -f.axle, f.R, F.wheel_y(f), f.size.W - 0.3, 0.45, 0.45)
    z = -max(1.6, (f.axle - f.R) * 0.5)
    b.patch("lights", z - 0.8, z + 0.6, f.deck(z) - 3.6, f.deck(z) - 3.0, M.amber_plain, 0.16, name="side_repeater", signal=1)
    dabs(m, *FENDER)


@keep_bend
def rear_handmade(m, r):
    if not r.open and not r.single:
        F.arch(m, r.axle, r.R, r.size.r, r.size.W - 0.3, 0.45, 0.45)
    dabs(m, *FENDER)


@keep_bend
def door_handmade(m, d):
    """All there is to a door but its skin: the window, its lining and its edges. The handle goes on the metal, wherever that's got to."""
    C.lower(m, d, bands=())
    C.full(m, d)
    dabs(m, min(d.z1 - d.z0, 40.0), d.size.belt - d.size.sill - 1.6, () if d.fixed else ("front", "back", "low"))


@keep_bend
def roof_handmade(m, c):
    """A roof's rails and its visors. The lining goes in with the metal, since a hole has to go through both."""
    s, z0 = c.size, c.head[0]
    y = s.eave - 0.35
    C.drip(m, c)
    m.pair("trim", 2.6, y - 0.4, z0 + 0.6, s.xr - 1.6, y - 0.05, z0 + 2.8, M.flat((140, 139, 136), 0.04), rot=(8, 0, 0), name="sun_visor")
    long = min(c.len - z0, 48.0)
    dabs(m, 2 * s.xr, long, more=((2 * s.xr - 1, long, "trim", hide(INSERT)),))


def lid_handmade(fn):
    @keep_bend
    def f(m, r):
        pts = fn(r)
        dabs(m, pts[0, -1, 0] - pts[0, 0, 0], pts[-1, 0, 2] - pts[0, 0, 2], ("front", "back", "high"))
    return f


PARTS = {"hood_handmade": ("front", hood_handmade), "fenders_handmade": ("front", fenders_handmade), "fenders_handmade_rear": ("rear", rear_handmade),
         "door_handmade": ("door", door_handmade), "roof_handmade": ("cabin", roof_handmade)}


# ---------------------------------------------------------------- the surfaces they're worked from

def hood(f):
    """From the nose back, and across: the same surface `custom_front.lid` has."""
    s = f.size
    a, c, e = -f.len + f.join, -0.5, s.W - (1.0 if s.tall else 1.3)
    pts = [[(x, F.hood_y(f, z, x) if abs(x) < s.W - 1.3 else f.deck(z), z) for x in np.linspace(-e, e, 13)] for z in np.linspace(a, c, 9)]
    return np.array(pts, float), (0, 1, 0)


def around(secs, y, z, R, W, sill, top, lo, hi):
    """Round a wheel's opening: along it from its front end over the top to its back one, and out from its edge as far as there's
    panel. `secs` are the body's cross-sections, and `top` how high its side goes, at a z."""
    b = Body(None, secs)
    ts = [math.radians(t) for t in np.linspace(-98, 98, 29)]
    reach = []
    for t in ts:
        far = 0.0
        for d in np.arange(0.1, 4.6, 0.1):
            yy, zz = y + (R + d) * math.cos(t), z + (R + d) * math.sin(t)
            if yy > top(zz) - 0.25 or yy < sill + 0.1 or not lo < zz < hi:
                break
            far = d
        reach.append(max(0.8, far))
    reach = np.array([min(reach[max(0, i - 1):i + 2]) for i in range(len(reach))])
    reach = np.convolve(np.pad(reach, 2, "edge"), [0.1, 0.2, 0.4, 0.2, 0.1], "valid")
    rows = []
    for v in np.linspace(0, 1, 7):
        row = []
        for t, far in zip(ts, reach):
            d = far * v
            yy, zz = y + (R + d) * math.cos(t), z + (R + d) * math.sin(t)
            x = b.x(zz, min(yy, top(zz) - 0.3))
            x = max(x, x + (W + 0.17 - x) * min(1.0, (1.5 - d) / 0.9))  # over the lip that's there already
            row.append((x + 0.05, yy, zz))
        rows.append(row)
    return np.array(rows, float), (1, 0, 0)


def guard(s, z, R, half, front):
    """A wheel out in the open has a guard over it: along it, and in from its outer edge."""
    more = 0.45
    outer, inner = s.track + half + more, s.track - half - 0.5
    ring = [(outer, -1.7), (outer - 0.25, -0.45), (outer - 1.0, 0.45), (s.track + 0.2, 0.95), (inner + 0.4, 0.25), (inner - 0.4, -1.2)]
    along = np.cumsum([0] + [math.dist(a, b) for a, b in zip(ring, ring[1:])])
    a, b = (-82, 84) if front else (-94, 94)
    rows = []
    for v in np.linspace(0, along[-1], 7):
        x, d = np.interp(v, along, [p[0] for p in ring]), np.interp(v, along, [p[1] for p in ring])
        rows.append([(x, s.r + (R + d) * math.cos(t), z + (R + d) * math.sin(t)) for t in np.radians(np.linspace(a, b, 29))])
    return np.array(rows, float), "round"


def door(d):
    """Down from the window, and along from the front: a left door's skin, as `custom_cabin.lower` has it. A wheel under it's cut out of it."""
    s = d.size
    b = Body(None, [D.line(s, d.z0), D.line(s, d.z1)])
    low = s.sill + 1.6
    n = max(20, math.ceil((d.z1 - d.z0) / 1.1)) if d.arches else 20
    zs = np.linspace(d.z0, d.z1, n + 1)
    feet = []
    for y, z, R in d.arches:  # (it's cut straight up at either end of one, so there have to be two points right there)
        half = math.sqrt(R * R - (y - low) ** 2)
        for at, way in ((z - half, 1), (z + half, -1)):
            if d.z0 < at < d.z1:
                i = int(np.argmin(np.abs(zs - at)))
                i = min(max(i, 1), n - 1)
                zs[i] = at
                feet.append((i, way))
    bottom = [max(low, C.over(d, z)) for z in zs]
    for i, way in feet:
        zs[i - way] = zs[i] - 0.02 * way
        bottom[i], bottom[i - way] = max(low, C.over(d, zs[i] + 0.05 * way)), low
    rows = []
    for v in np.linspace(0, 1, 15):
        rows.append([(-b.x(z, y) if v else -(s.W - (1.0 if s.tall else 1.3)), y, z) for z, y in ((z, s.belt + (low_ - s.belt) * v) for z, low_ in zip(zs, bottom))])
    more = {"fit": True}
    if not d.fixed:
        more["grip"] = [round((d.z1 - 2.6 - d.z0) / (d.z1 - d.z0), 3), round(2.2 / (s.belt - low), 3)]
    return np.array(rows, float), (-1, 0, 0), more


def roof(c):
    """From the top of the windshield back, and across: what `custom_cabin.roof_skin` has."""
    s = c.size
    z0, z1 = c.head[0], c.len
    ze, up = z0 + 2.2, s.roof - s.eave
    half = [s.xr, s.xr - 1.4, s.xr - 2.9, s.xr - 4.4, *np.linspace(s.xr - 4.4, 0, 9)[1:]]
    high = lambda x: s.eave + (up * 0.75 * (s.xr - x) / 1.4 if x > s.xr - 1.4 else up * (0.75 + 0.25 * min(1.0, (s.xr - 1.4 - x) / 3.0)))
    xs = [-x for x in half] + half[-2::-1]
    n = min(36, max(18, round((z1 - ze) / 1.6)))
    rows = [[(x, c.head[1], z0) for x in xs]] + [[(x, high(abs(x)), z) for x in xs] for z in np.linspace(ze, z1, n)]
    return np.array(rows, float), (0, 1, 0), {"fit": True, "lined": round((s.eave - 0.35) * 100)}


def flat_lid(r):
    """A notchback's trunk lid, from the back window to the tail: what `custom_rear.lid` has."""
    s, z0 = r.size, r.glass - 0.3
    ks = sorted({z0, r.len} | {z for z in (r.len * 0.6, r.len - 1.6) if z > z0 + 0.6})
    n = [max(1, round((b - a) / (r.len - z0) * 16)) for a, b in zip(ks, ks[1:])]
    zs = [ks[0]] + [a + (b - a) * (i + 1) / k for a, b, k in zip(ks, ks[1:], n) for i in range(k)]
    rows = []
    for z in zs:
        t = min(1.0, max(0.0, (z - r.len + 1.6) / 1.6))
        w, y = s.W - (1.0 if s.tall else 1.3), R.deck(r, z)
        w, y, mid = w + (s.W * 0.95 - 0.9 - w) * t, y - 0.2 * t, 0.2 if s.tall else 0.35
        rows.append([(w * q, y + mid * (1 - abs(q)), z) for q in np.linspace(-1, 1, 25)])
    return np.array(rows, float)


def round_lid(secs):
    """And one that swells up, going by its cross-sections."""
    rows = []
    for z, p in secs:
        # (Six lots of points across half of it, which have every corner of it among them.)
        half = [np.array(p[0]) + (np.array(p[1]) - np.array(p[0])) * i / 2 for i in range(2)] + [np.array(p[1]) + (np.array(p[2]) - np.array(p[1])) * i / 4 for i in range(4)] \
            + [np.array(p[2]) + (np.array(p[3]) - np.array(p[2])) * i / 6 for i in range(7)]
        rows.append([(-x, y, z) for x, y in half] + [(x, y, z) for x, y in half[-2::-1]])
    return np.array(rows, float)


LIDS = {"trunk": flat_lid, "trunk_coupe": lambda r: round_lid(custom_rods.coupe_lid(r, 16)), "trunk_turtle": lambda r: round_lid(custom_rods.turtle_lid(r, 16))}
PARTS |= {k.replace("trunk", "trunk_handmade"): ("rear", lid_handmade(fn)) for k, fn in LIDS.items()}


def grid(pts, out, bend, about=None, **flags):
    """As it's written: its points from edge to edge, in hundredths of a pixel, and whether it's inside out."""
    v, u, _ = pts.shape
    if bend is not None:
        pts = bend(pts.reshape(-1, 3)).reshape(pts.shape)
    j, i = v // 2, u // 2
    n = np.cross(pts[j, i + 1] - pts[j, i - 1], pts[j + 1, i] - pts[j - 1, i])
    if out == "round":
        out = pts[j, i] - np.array([pts[j, i, 0], *about])
    return {"u": u, "v": v, "flip": bool(n @ np.array(out, float) < 0)} | flags | {"at": [int(round(q * 100)) for q in pts.ravel()]}


def sheets():
    data = {"hood": {}, "front": {}, "rear": {}, "door": {}, "roof": {}} | {k: {} for k in LIDS}
    for f in D.FRONTS.values():
        if f.flat:
            continue
        s = f.size
        data["hood"][f.id] = [grid(*hood(f), f.bend)]
        if f.open:
            data["front"][f.id] = [grid(*guard(s, -f.axle, f.R + 0.45, D.TREAD[5] / 2, True), f.bend, (s.r, -f.axle), guard=True, both=True)]
        else:
            zs = sorted({-f.len, -f.len + f.join, -f.axle, 0.0, 6.0})
            secs = [D.line(s, z, deck=f.deck(min(0.0, z))) for z in zs]
            pts, out = around(secs, F.wheel_y(f), -f.axle, f.R, s.W, s.sill, lambda z, f=f: f.deck(min(0.0, z)), -f.len + 0.6, 3.0)
            data["front"][f.id] = [grid(pts, out, f.bend, both=True)]
    for r in D.REARS.values():
        s, out = r.size, []
        for z in r.axles:
            if r.single:
                y, R1 = s.r, r.R + 0.9
                pts = np.array([[(x, y + R1 * math.cos(t), z + R1 * math.sin(t)) for t in np.radians(np.linspace(28, 106, 29))] for x in np.linspace(-2.9, 2.9, 7)])
                out.append(grid(pts, "round", None, (y, z), guard=True))
            elif r.open:
                out.append(grid(*guard(s, z, r.R + 0.35, D.TREAD[7] / 2, False), r.bend, (s.r, z), guard=True, both=True))
            else:
                zs = sorted({R.FRONT - 4.0, 0.0, r.len * 0.6, r.len})
                secs = [D.line(s, q, deck=R.deck(r, q)) for q in zs]
                pts, way = around(secs, s.r, z, r.R, s.W, s.sill, lambda q, r=r: R.deck(r, q), -5.0, r.len - 0.4)
                out.append(grid(pts, way, r.bend, both=True))
        data["rear"][r.id] = out
        for k, fn in LIDS.items():
            data[k][r.id] = [grid(fn(r), (0, 1, 0), r.bend, fit=True)]
    for d in D.DOORS.values():
        pts, out, more = door(d)
        data["door"][d.id] = [grid(pts, out, d.bend, **more)]
    for c in D.CABINS.values():
        pts, out, more = roof(c)
        data["roof"][c.id] = [grid(pts, out, c.bend, **more)]
    path = os.path.join(D.kit.ROOT if hasattr(D, "kit") else os.path.join(os.path.dirname(os.path.abspath(__file__)), "../.."), "src/main/resources/data/reikocars/custom/sheets.json")
    text = json.dumps(data, separators=(",", ":")).replace("]}],", "]}],\n")
    open(path, "w").write(text + "\n")
    print("sheets.json", len(text), {k: len(v) for k, v in data.items()})


# What the inventory's pictures are of: the car each panel's off, and what's been done to it. A door has its window in, and a roof its rails on.
SAMPLES = {"hood_handmade": ("hood", "m15"), "fenders_handmade": ("front", "m15"), "door_handmade": ("door", "m27f"), "roof_handmade": ("roof", "m27"), "trunk_handmade": ("trunk", "m16")}


def sample(id):
    """One of them with something done to it, as the inventory has it: a hood with a spear down it and a scoop, a fender with a flare, a door
    with a crease and a bead along it, a roof with ribs and a scoop, or a trunk lid with its tail turned up."""
    import json as j

    import view
    data = j.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/data/reikocars/custom/sheets.json")))
    kind, size = SAMPLES[id]
    g = data[kind][size][0]
    pts = np.array(g["at"], float).reshape(g["v"], g["u"], 3) / 100
    v, u = np.meshgrid(np.linspace(0, 1, 49), np.linspace(0, 1, 73), indexing="ij")

    def at(grid, v, u):
        a, b = v * (grid.shape[0] - 1), u * (grid.shape[1] - 1)
        i, k = np.minimum(a.astype(int), grid.shape[0] - 2), np.minimum(b.astype(int), grid.shape[1] - 2)
        fa, fb = (a - i)[..., None], (b - k)[..., None]
        return (grid[i, k] * (1 - fb) + grid[i, k + 1] * fb) * (1 - fa) + (grid[i + 1, k] * (1 - fb) + grid[i + 1, k + 1] * fb) * fa

    out = at(pts, v, u)
    x = np.abs(u - 0.5) * 24
    scoop = None  # half as wide as a scoop is, and where along the pattern it starts and ends
    if kind == "hood":
        out[..., 1] += np.clip(1.7 - np.abs(x - 6 + 3 * v), 0, 1.7) * 0.9 + 1.1 * np.clip(1 - (x / 3.4) ** 2, 0, 1) ** 2
        scoop = (2.8, 0.3, 0.78)
    elif kind == "front":
        lip = 1 - v
        out[..., 0] += np.sign(out[..., 0]) * 2.6 * np.clip(1 - (1 - lip) * 1.7, 0, 1) * np.sin(np.pi * np.clip(u, 0.03, 0.97)) ** 0.5
    elif kind == "door":  # (its outside is to the left)
        out[..., 0] -= 1.5 * np.clip(1 - np.abs(v - 0.45 + 0.12 * u) / 0.26, 0, 1) + 0.6 * np.clip(1 - np.abs(v - 0.86) / 0.05, 0, 1)
    elif kind == "roof":
        for middle in (3.4, 7.4):
            out[..., 1] += 0.75 * np.clip(1.5 - np.abs(x - middle), 0, 1) * np.clip((0.5 - np.abs(v - 0.5)) * 12, 0, 1)
        scoop = (2.3, 0.1, 0.42)
    else:
        out[..., 1] += 2.7 * np.clip((v - 0.72) / 0.28, 0, 1) ** 2 + 0.9 * np.clip(1 - np.abs(x - 5.5) / 1.6, 0, 1) * np.clip((0.86 - v) * 8, 0, 1)
    if scoop:
        half, a, b = scoop
        out[..., 1] += np.where((x < half) & (v > a) & (v < b), 2.6 * (1 - 0.75 * np.clip((v - a) / (b - a), 0, 1)), 0)
    m = view.Mesh()
    m.tex = np.zeros((4, 8, 4), np.uint8) + np.array([232, 236, 240, 255], np.uint8)
    m.tex[:, 4:] = (26, 28, 32, 255)
    for a in range(out.shape[0] - 1):
        for b in range(out.shape[1] - 1):
            q = np.array([out[a, b], out[a, b + 1], out[a + 1, b + 1], out[a + 1, b]])
            n = np.cross(q[1] - q[0], q[3] - q[0])
            n = n / max(1e-6, np.linalg.norm(n)) * (-1 if g["flip"] else 1)
            q = q[::-1] if g["flip"] else q
            mouth = scoop and n[2] < -0.8 and x[a, b:b + 2].mean() < scoop[0] - 0.2 and scoop[1] - 0.05 < v[a, b] < scoop[1] + 0.05
            m.pos.append(q)
            m.nrm.append(n)
            m.uv.append(np.array([[6.0 if mouth else 2.0, 2.0]] * 4))
            m.tint.append(not mouth)
            m.bone.append("body")
    m.pos, m.nrm, m.uv, m.tint = np.array(m.pos), np.array(m.nrm), np.array(m.uv), np.array(m.tint)
    return m


if __name__ == "__main__":
    sheets()
