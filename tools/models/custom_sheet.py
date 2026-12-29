"""Panels shaped by hand at the Sheet Metal Bench: what a hood and a set of fenders are before anybody's worked them.

    python3 tools/models/custom_sheet.py        writes data/reikocars/custom/sheets.json

The metal itself is made by the game, whatever's been done to it (custom/SheetMesh.java), over the surfaces in sheets.json: a grid of
points for each front's hood, for round each of its wheels, and for round the wheels of each rear. What's here as a part is only what
doesn't change (a car's sides, under the fenders), and dabs of what the metal's made to look like, high up over the car, where the
game knows to find them: see `dabs`."""
import json
import math
import os

import numpy as np

import custom_dims as D
import custom_front as F
import custom_rear as R
import custom_rods
import mats as M
from body import Body

# How big a hood's pattern is, across and from the nose back, and a fender's, along the wheel and in from its edge: in pixels, as
# com.reiko.cars.sheet.Panel has them.
HOOD, FENDER = (24, 16), (28, 6)
STEEL = M.brushed((150, 153, 160), 0.07, edged=False)
GAP = M.flat((11, 11, 13), 0.10, edged=False)
UNDER = M.flat((58, 60, 65), 0.10, edged=False)
MESH = M.mesh((14, 15, 17), (60, 62, 68), 0.75)


def dabs(m, w, h):
    """The whole pattern in paint, and then a bit of each thing there is on it, in rows: paint, bare steel, what's dark in a hole, the
    underneath, and wire mesh. (SheetMesh.java counts on this order.)"""
    for i, (a, b, bone, mat) in enumerate(((w, h, "body", M.paint), (8, 6, "body", M.paint), (8, 6, "trim", STEEL), (4, 3, "trim", GAP), (8, 6, "trim", UNDER), (8, 6, "trim", MESH))):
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


PARTS = {"hood_handmade": ("front", hood_handmade), "fenders_handmade": ("front", fenders_handmade), "fenders_handmade_rear": ("rear", rear_handmade)}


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
    data = {"hood": {}, "front": {}, "rear": {}}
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
    path = os.path.join(D.kit.ROOT if hasattr(D, "kit") else os.path.join(os.path.dirname(os.path.abspath(__file__)), "../.."), "src/main/resources/data/reikocars/custom/sheets.json")
    text = json.dumps(data, separators=(",", ":")).replace("]}],", "]}],\n")
    open(path, "w").write(text + "\n")
    print("sheets.json", len(text), {k: len(v) for k, v in data.items()})


def sample(id):
    """One of them with something done to it, as the inventory has it: a hood with a spear down it and a scoop, or a fender with a flare."""
    import json as j

    import view
    data = j.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/data/reikocars/custom/sheets.json")))
    hood = id == "hood_handmade"
    g = data["hood" if hood else "front"]["m15"][0]
    pts = np.array(g["at"], float).reshape(g["v"], g["u"], 3) / 100
    v, u = np.meshgrid(np.linspace(0, 1, 49), np.linspace(0, 1, 73), indexing="ij")

    def at(grid, v, u):
        a, b = v * (grid.shape[0] - 1), u * (grid.shape[1] - 1)
        i, k = np.minimum(a.astype(int), grid.shape[0] - 2), np.minimum(b.astype(int), grid.shape[1] - 2)
        fa, fb = (a - i)[..., None], (b - k)[..., None]
        return (grid[i, k] * (1 - fb) + grid[i, k + 1] * fb) * (1 - fa) + (grid[i + 1, k] * (1 - fb) + grid[i + 1, k + 1] * fb) * fa

    out = at(pts, v, u)
    if hood:
        x = np.abs(u - 0.5) * 24
        out[..., 1] += np.clip(1.7 - np.abs(x - 6 + 3 * v), 0, 1.7) * 0.9 + 1.1 * np.clip(1 - (x / 3.4) ** 2, 0, 1) ** 2
        box = (x < 2.8) & (v > 0.3) & (v < 0.78)
        out[..., 1] += np.where(box, 2.6 * (1 - 0.75 * np.clip((v - 0.3) / 0.48, 0, 1)), 0)
    else:
        lip = 1 - v
        out[..., 0] += np.sign(out[..., 0]) * 2.6 * np.clip(1 - (1 - lip) * 1.7, 0, 1) * np.sin(np.pi * np.clip(u, 0.03, 0.97)) ** 0.5
    m = view.Mesh()
    m.tex = np.zeros((4, 8, 4), np.uint8) + np.array([232, 236, 240, 255], np.uint8)
    m.tex[:, 4:] = (26, 28, 32, 255)
    for a in range(out.shape[0] - 1):
        for b in range(out.shape[1] - 1):
            q = np.array([out[a, b], out[a, b + 1], out[a + 1, b + 1], out[a + 1, b]])
            n = np.cross(q[1] - q[0], q[3] - q[0])
            n = n / max(1e-6, np.linalg.norm(n)) * (-1 if g["flip"] else 1)
            q = q[::-1] if g["flip"] else q
            mouth = hood and n[2] < -0.8 and abs(q[:, 0].mean()) < 2.6
            m.pos.append(q)
            m.nrm.append(n)
            m.uv.append(np.array([[6.0 if mouth else 2.0, 2.0]] * 4))
            m.tint.append(not mouth)
            m.bone.append("body")
    m.pos, m.nrm, m.uv, m.tint = np.array(m.pos), np.array(m.nrm), np.array(m.uv), np.array(m.tint)
    return m


if __name__ == "__main__":
    sheets()
