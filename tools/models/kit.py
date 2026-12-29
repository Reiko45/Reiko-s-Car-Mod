"""The model kit: vehicles are described in Python (cars.py, trucks.py, ...) and this turns each one into its Blockbench
project (blockbench/<id>.bbmodel), its Java layer (client/model/<Name>Model.java) and its texture.

Coordinates are Blockbench's: pixels (16 to a block), x to the car's right, y up from the ground, z to the back (the front
faces -z). The texture has S texels to a pixel. Everything is made of cubes with box UV, so the projects open and edit in
Blockbench as usual; flat pieces ("panels") are cubes with no depth, cut to shape by see-through texels.

Every texel is painted by where it is on the finished model, so lines, lettering and shading run on across cubes, then
shaded by how closed-in it is (ambient occlusion). Faces nobody can see are left out of the Java model.
"""
import base64
import io
import json
import math
import os
import uuid

import numpy as np
from PIL import Image, ImageDraw

from view import Mesh, FACES, euler, face_uv, lib, ptr

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
S = 4  # texels to a pixel

AXES = {  # each face: normal axis and sign, the axis u runs along and which way, the axis v runs along and which way
    "east": (0, 1, 2, -1, 1, -1), "west": (0, -1, 2, 1, 1, -1), "north": (2, -1, 0, -1, 1, -1),
    "south": (2, 1, 0, 1, 1, -1), "up": (1, 1, 0, -1, 2, -1), "down": (1, -1, 0, -1, 2, -1),
}
ORDER = ["east", "north", "west", "south", "up", "down"]


# ---------------------------------------------------------------- noise and small maths

def hash3(ix, iy, iz, seed=0):
    h = (ix.astype(np.int64) * 374761393 + iy.astype(np.int64) * 668265263 + iz.astype(np.int64) * 2147483647 + seed * 1274126177) & 0xFFFFFFFF
    h = ((h ^ (h >> 13)) * 1274126177) & 0xFFFFFFFF
    h = ((h ^ (h >> 16)) * 2246822519) & 0xFFFFFFFF
    return ((h ^ (h >> 13)) & 0xFFFFFF) / float(0x1000000)


MIRROR = False  # set, what's random is the same on both sides of the middle, so left and right can share a texture (custom.py)


def _side(P):
    if not MIRROR:
        return P
    P = P.copy()
    P[..., 0] = np.abs(P[..., 0])
    return P


def grain(P, seed=0, size=None):
    """A random number 0..1 for each texel, by where it is (each `size` pixels across)."""
    P = _side(P)
    q = np.floor(P / (size or 1.0 / S) + 0.01)
    return hash3(q[..., 0], q[..., 1], q[..., 2], seed)


def noise(P, size=4.0, seed=0):
    q = _side(P) / size
    i = np.floor(q)
    f = q - i
    f = f * f * (3 - 2 * f)
    out = 0
    for c in range(8):
        d = np.array([c & 1, c >> 1 & 1, c >> 2 & 1])
        w = np.prod(np.where(d, f, 1 - f), axis=-1)
        j = i + d
        out = out + w * hash3(j[..., 0], j[..., 1], j[..., 2], seed)
    return out


def smooth(a, b, x):
    t = np.clip((x - a) / (b - a), 0, 1)
    return t * t * (3 - 2 * t)


def unit(v):
    v = np.asarray(v, float)
    return v / np.linalg.norm(v)


def angles(R):
    """Blockbench's angles (degrees; x, then y, then z) for a rotation matrix."""
    sy = -R[2, 0]
    if abs(sy) > 0.99999:
        ry = math.copysign(90.0, sy)
        rx = math.degrees(math.atan2(-R[1, 2], R[1, 1]) if sy < 0 else math.atan2(R[0, 1], R[1, 1]))
        if sy < 0:
            rx = math.degrees(math.atan2(-R[0, 1], R[1, 1]))
        return (rx, ry, 0.0)
    return (math.degrees(math.atan2(R[2, 1], R[2, 2])), math.degrees(math.asin(sy)), math.degrees(math.atan2(R[1, 0], R[0, 0])))


# ---------------------------------------------------------------- what a material sees

class Face:
    """One face being painted: P (where each texel is on the model), a and b (pixels from its left and top edges),
    w and h (its size), n (which way it faces on the model), L (where each texel is in the cube's own frame)."""

    def __init__(self, cube, name):
        ax, sg, ua, ud, va, vd = AXES[name]
        lo, hi = cube.lo, cube.hi
        self.cube, self.name = cube, name
        self.w, self.h = hi[ua] - lo[ua], hi[va] - lo[va]
        nu, nv = max(0, math.ceil(self.w * S - 1e-6)), max(0, math.ceil(self.h * S - 1e-6))
        self.nu, self.nv = nu, nv
        a = (np.arange(nu) + 0.5) / S
        b = (np.arange(nv) + 0.5) / S
        self.b, self.a = np.meshgrid(np.minimum(b, max(self.h - 0.01, self.h / 2)), np.minimum(a, max(self.w - 0.01, self.w / 2)), indexing="ij")
        L = np.zeros((nv, nu, 3))
        L[..., ax] = hi[ax] if sg > 0 else lo[ax]
        L[..., ua] = lo[ua] + self.a if ud > 0 else hi[ua] - self.a
        L[..., va] = lo[va] + self.b if vd > 0 else hi[va] - self.b
        self.L = L
        M = cube.matrix()
        self.P = L @ M[:3, :3].T + M[:3, 3]
        n = np.zeros(3)
        n[ax] = sg
        self.n = M[:3, :3] @ n
        self.x, self.y, self.z = self.P[..., 0], self.P[..., 1], self.P[..., 2]


# ---------------------------------------------------------------- cubes and bones

DETAIL = 1.5  # pixels: nothing thicker than this in two directions is drawn from far away
DETAILED = ("body", "trim", "lights", "bed", "ladder", "drum_mount", "screed", "fork", "under", "front", "boom", "stick", "bucket", "arms", "blade", "hook")


def painted(bone):
    """Whether what's on a bone is dyed the vehicle's colour: the body, and a construction machine's painted moving parts."""
    return bone == "body" or bone.endswith("_paint")


class Bone:
    def __init__(self, name, pivot=(0, 0, 0), rot=(0, 0, 0), parent=None):
        self.name, self.pivot, self.rot, self.parent = name, tuple(float(v) for v in pivot), tuple(float(v) for v in rot), parent
        self.uuid = str(uuid.uuid5(uuid.NAMESPACE_OID, "bone" + name))

    def matrix(self):
        m = np.eye(4)
        if any(self.rot):
            r = euler(*self.rot)
            m[:3, :3] = r
            m[:3, 3] = np.array(self.pivot) - r @ np.array(self.pivot)
        return self.parent.matrix() @ m if self.parent else m

    def top(self):
        return self.parent.top() if self.parent else self


class Cube:
    def __init__(self, bone, lo, hi, mat, name="", pivot=(0, 0, 0), R=None, only=None, share=None, ao=1.0, shades=True):
        self.bone, self.mat, self.name = bone, mat, name
        self.lo, self.hi = np.minimum(lo, hi).astype(float), np.maximum(lo, hi).astype(float)
        self.pivot = np.asarray(pivot, float)
        self.R = np.eye(3) if R is None else np.asarray(R, float)
        self.only = only  # the faces it has; None for all
        self.share = share  # cubes with the same key (and size) share one piece of the texture
        self.ao, self.shades = ao, shades
        self.seen = None
        self.turn = None

    def local(self):
        """The cube's own frame to its bone's."""
        m = np.eye(4)
        m[:3, :3] = self.R
        m[:3, 3] = self.pivot - self.R @ self.pivot
        return m

    def matrix(self):
        return self.bone.matrix() @ self.local()

    def size(self):
        return self.hi - self.lo


def compact(im, n=255):
    """The picture with a palette of its own `n` colours (and clear), which is less than half the file: a model's few materials
    are shaded into thousands of colours, most of them hardly apart. Rare ones count for more than their share, so lamps and
    lettering keep theirs."""
    a = np.array(im.convert("RGBA"))
    on = a[..., 3] > 0
    u, inv, count = np.unique(a[on], axis=0, return_inverse=True, return_counts=True)
    scale = np.array([1, 1.2, 0.8, 1.5], np.float32)  # how well the eye tells each apart
    x, w = u * scale, count ** 0.3
    centers = x[[np.argmax(count)]]
    near = ((x - centers[0]) ** 2).sum(1)
    while len(centers) < min(n, len(x)):  # start from the ones worst served so far
        centers = np.vstack([centers, x[np.argmax(near * w)]])
        near = np.minimum(near, ((x - centers[-1]) ** 2).sum(1))
    for _ in range(12):
        k = ((x ** 2).sum(1)[:, None] + (centers ** 2).sum(1)[None] - 2 * x @ centers.T).argmin(1)
        total = np.zeros_like(centers)
        np.add.at(total, k, x * w[:, None])
        share = np.bincount(k, w, len(centers))
        centers = np.where(share[:, None] > 0, total / np.maximum(share, 1e-9)[:, None], centers)
    colours = np.clip(np.round(centers / scale), 0, 255).astype(np.uint8)
    order = np.argsort(colours[:, :3] @ [0.3, 0.6, 0.1] + (colours[:, 3] < 255) * 1000.0)
    index = np.zeros(on.shape, np.uint8)
    index[on] = np.argsort(order)[k][inv.ravel()] + 1
    out = Image.fromarray(index)
    out.putpalette(bytes(3) + colours[order][:, :3].tobytes())
    out.info["transparency"] = bytes(1) + colours[order][:, 3].tobytes()
    return out


class Model:
    def __init__(self, id, title, seats=()):
        self.id, self.title = id, title
        self.bones, self.cubes = {}, []
        self.group = "car"
        self.eyes = [np.array(s, float) for s in seats]  # where riders' eyes are: what they see is kept
        self.decor = []  # painted over all the bodywork: fn(F, rgba)
        self.plates, self.door, self.stripes = [None, None], None, []
        self.place = None  # (rotation, about, to): where what's being built goes

    # ---- building

    def add(self, c):
        if self.place is not None:
            R, about, to = self.place
            p = R @ (c.pivot - about) + to
            c.lo, c.hi = c.lo - c.pivot + p, c.hi - c.pivot + p
            c.R = R @ c.R
            c.pivot = p
        self.cubes.append(c)
        return c

    def placed(self, rot=(0, 0, 0), about=(0, 0, 0), to=None):
        """With this, what's built goes in turned by `rot` about a point, which is moved to `to`."""
        model = self

        class Placing:
            def __enter__(self):
                self.was = model.place
                R, a, t = euler(*rot), np.array(about, float), np.array(about if to is None else to, float)
                if self.was is not None:
                    R0, a0, t0 = self.was
                    R, t = R0 @ R, R0 @ (t - a0) + t0
                model.place = (R, a, t)

            def __exit__(self, *e):
                model.place = self.was
        return Placing()

    def bone(self, name, pivot=(0, 0, 0), rot=(0, 0, 0), parent=None):
        if name not in self.bones:
            self.bones[name] = Bone(name, pivot, rot, self.bones[parent] if isinstance(parent, str) else parent)
        return self.bones[name]

    def box(self, bone, x0, y0, z0, x1, y1, z1, mat, rot=None, pivot=None, name="", only=None, share=None, split=None, ao=1.0, shades=True):
        b = self.bone(bone)
        lo, hi = np.minimum((x0, y0, z0), (x1, y1, z1)).astype(float), np.maximum((x0, y0, z0), (x1, y1, z1)).astype(float)
        R = None
        if rot is not None and any(rot):
            R = euler(*rot)
            pivot = (lo + hi) / 2 if pivot is None else pivot
        else:
            pivot = (0, 0, 0)
        pieces = [(lo, hi)]
        if split:
            for ax in range(3):
                out = []
                for a, c in pieces:
                    k = max(1, math.ceil((c[ax] - a[ax]) / split - 1e-6))
                    cuts = [round((a[ax] + (c[ax] - a[ax]) * i / k) * S) / S if 0 < i < k else (a[ax], c[ax])[i > 0] for i in range(k + 1)]
                    for i in range(k):
                        p, q = a.copy(), c.copy()
                        p[ax], q[ax] = cuts[i], cuts[i + 1]
                        out.append((p, q))
                pieces = out
        for a, c in pieces:
            self.add(Cube(b, a, c, mat, name, pivot, R, only, share, ao, shades))
        return self.cubes[-1]

    def pair(self, bone, x0, y0, z0, x1, y1, z1, mat, rot=None, pivot=None, **k):
        """The same box on both sides of the middle."""
        self.box(bone, x0, y0, z0, x1, y1, z1, mat, rot, pivot, **k)
        r2 = None if rot is None else (rot[0], -rot[1], -rot[2])
        p2 = None if pivot is None else (-pivot[0], pivot[1], pivot[2])
        self.box(bone, -x1, y0, z0, -x0, y1, z1, mat, r2, p2, **k)

    def panel(self, bone, pts, mat, out=None, cut=None, along=None, name="", grow=0.6 / S, back=None, ao=1.0, shades=True, share=None):
        """A flat, convex piece with corners `pts`, facing `out` (a direction, or by default away from the model's middle).
        `cut(F)` says which texels to keep. `back` paints its other side, a hair behind this one (without it, both sides show
        the same texture: the game draws faces from behind too)."""
        pts = np.array(pts, float)
        keep = [0]
        for i in range(1, len(pts)):
            if min(np.linalg.norm(pts[i] - pts[j]) for j in keep) > 1e-3:
                keep.append(i)
        pts = pts[keep]
        if len(pts) < 3:
            return None
        n = np.zeros(3)
        for i in range(len(pts)):
            n += np.cross(pts[i], pts[(i + 1) % len(pts)])
        if np.linalg.norm(n) < 0.02:
            return None
        n = unit(n)
        mid = pts.mean(0)
        hint = np.asarray(out, float) if out is not None else mid - np.array([0, 9, np.clip(mid[2], -14, 14)])
        if n @ hint < 0:
            n = -n
        # its own frame: it faces -z there, with its rows of texels level
        ez = -n
        if along is not None:
            ex = np.asarray(along, float)
        else:
            # rows of texels run along its longest edge, so that edge is clean (level pieces that are square count as level)
            e = np.roll(pts, -1, 0) - pts
            L = np.linalg.norm(e, axis=1)
            flat = np.cross([0, 1, 0], ez) if abs(n[1]) < 0.93 else np.array([1.0, 0, 0])
            ex = e[int(np.argmax(L * (1 + 0.15 * np.abs(e @ unit(flat)) / np.maximum(L, 1e-6))))]
            if ex @ flat < 0:
                ex = -ex
            if ex @ ez > 0.9:
                ex = flat
        ex = unit(ex - ez * (ex @ ez))
        ey = np.cross(ez, ex)
        R = np.stack([ex, ey, ez], 1)
        q = (pts - mid) @ R
        lo, hi = q[:, :2].min(0), q[:, :2].max(0)
        sides = []
        area = sum(q[i, 0] * q[(i + 1) % len(q), 1] - q[(i + 1) % len(q), 0] * q[i, 1] for i in range(len(q)))
        for i in range(len(q)):
            a, c = q[i, :2], q[(i + 1) % len(q), :2]
            d = unit(c - a)
            nn = np.array([d[1], -d[0]]) * (1 if area > 0 else -1)
            sides.append((nn, nn @ a))

        def shape(F):
            l = F.L[..., :2] - F.cube.pivot[:2]
            ok = np.ones(l.shape[:2], bool)
            for nn, c in sides:
                ok &= l @ nn <= c + grow
            return ok & cut(F) if cut is not None else ok

        b = self.bone(bone)
        lo3, hi3 = np.array([lo[0], lo[1], 0.0]) + mid, np.array([hi[0], hi[1], 0.0 if back is None else 0.06]) + mid
        cube = Cube(b, lo3, hi3, mat if back is None else {"north": mat, "south": back}, name, mid, R, ["north"] if back is None else ["north", "south"], share, ao, shades)
        cube.shape = shape
        return self.add(cube)

    def loft(self, bone, sections, mats, cut=None, skip=(), join=True, sides=(1, -1), name="", tol=0.2, back=None, out=None, grow=0.6 / S):
        """A skin over cross-sections: each is (z, [(x, y), ...]) for the right-hand half, all with as many points.
        `mats` is one material or one for each band between points (None leaves a band out)."""
        bands = len(sections[0][1]) - 1
        for i in range(len(sections) - 1):
            z0, p = sections[i]
            z1, q = sections[i + 1]
            for j in range(bands):
                mat = mats[j] if isinstance(mats, (list, tuple)) else mats
                if mat is None or (i, j) in skip or (None, j) in skip:
                    continue
                quad = np.array([(p[j][0], p[j][1], z0), (p[j + 1][0], p[j + 1][1], z0), (q[j + 1][0], q[j + 1][1], z1), (q[j][0], q[j][1], z1)], float)
                if join and p[j + 1][0] == 0 and q[j + 1][0] == 0 and p[j][1] == p[j + 1][1] and q[j][1] == q[j + 1][1]:
                    quad[1, 0], quad[2, 0] = -quad[0, 0], -quad[3, 0]
                    self.surface(bone, quad, mat, cut, name, tol, back, out, grow)
                    continue
                for s in sides:
                    self.surface(bone, quad * [s, 1, 1], mat, cut, name, tol, back, out, grow)

    def surface(self, bone, quad, mat, cut=None, name="", tol=0.2, back=None, out=None, grow=0.6 / S):
        """A four-cornered piece: one panel if it's flat enough, or two."""
        quad = np.asarray(quad, float)
        n = np.cross(quad[2] - quad[0], quad[3] - quad[1])
        if np.linalg.norm(n) < 1e-6:
            return
        n = unit(n)
        off = (quad - quad.mean(0)) @ n
        if np.abs(off).max() <= tol:
            self.panel(bone, quad, mat, out, cut, name=name, back=back, grow=grow + np.abs(off).max())
        else:
            self.panel(bone, quad[[0, 1, 2]], mat, out, cut, name=name, back=back, grow=grow)
            self.panel(bone, quad[[0, 2, 3]], mat, out, cut, name=name, back=back, grow=grow)

    def rod(self, bone, a, b, r, mat, name="", square=True, ends=True, share=None, roll=0.0):
        """A bar from a to b, 2r thick."""
        a, b = np.asarray(a, float), np.asarray(b, float)
        L = np.linalg.norm(b - a)
        ex = unit(b - a)  # along the bar is its x, which packs small
        h = np.array([0, 1, 0]) if abs(ex[1]) < 0.9 else np.array([0, 0, 1.0])
        ez = unit(np.cross(ex, h))
        ey = np.cross(ez, ex)
        R = np.stack([ex, ey, ez], 1)
        if roll:
            R = R @ euler(roll, 0, 0)
        mid = (a + b) / 2
        ry, rz = (r, r) if np.isscalar(r) else r
        self.add(Cube(self.bone(bone), mid - [L / 2, ry, rz], mid + [L / 2, ry, rz], mat, name, mid, R, None, share))
        if not square:
            k = L / 2 - 0.04  # so the ends of the two don't lie in the same plane
            self.add(Cube(self.bone(bone), mid - [k, ry, rz], mid + [k, ry, rz], mat, name, mid, R @ euler(45, 0, 0), None, share))

    def ring(self, bone, c, r0, r1, half, n, mat, axis=0, name="", share=None, start=0.0, arc=360.0, only=None):
        """A ring of n blocks about an axis (0 x, 1 y, 2 z) from radius r0 to r1, `half` either side."""
        c = np.asarray(c, float)
        for i in range(n):
            t = start + arc * (i + 0.5) / n
            L = r1 * math.tan(math.radians(arc / n / 2)) * 2
            lo, hi = np.array([-L / 2, r0, -half]), np.array([L / 2, r1, half])  # radial is +y, around is x, the axis z
            spin = euler(0, 0, t)
            R = {0: euler(0, 90, 0) @ spin, 1: euler(90, 0, 0) @ spin, 2: spin}[axis]
            self.add(Cube(self.bone(bone), c + lo, c + hi, mat, name, c, R, only, share))

    # ---- finishing

    def _texture_layout(self):
        """Turns cubes so their thinnest way is z (which packs smallest), then packs them; sets each cube's uv."""
        rects = {}
        for c in self.cubes:
            w, h, d = c.size()
            m = min(w, h, d)
            cost = lambda w, h, d: 2 * (w + d) * (h + d)
            if d > m + 1e-6 and not getattr(c, "shape", None) and cost(w, h, d) > 1.35 * cost(max(w, h), min(max(d, m), max(m, d)), m) and cost(w, h, d) > 14:
                mid = (c.lo + c.hi) / 2
                if w <= h:
                    T = euler(0, 90, 0)  # x <- z
                    size = np.array([d, h, w])
                else:
                    T = euler(90, 0, 0)  # y <- z
                    size = np.array([w, d, h])
                self._turn(c, T, size, mid)
        for i, c in enumerate(self.cubes):
            w, h, d = c.size()
            key = (c.share, tuple(np.round(c.size(), 3)), self.facet(c)) if c.share else i
            c.key = key
            if key not in rects:
                # room for every texel of every face, wherever its corner rounds to
                right, low = 2 * (w + d), h + d
                for name in ORDER:
                    u1, v1, u2, v2 = face_uv(name, 0, 0, w, h, d)
                    fw, fh = abs(u2 - u1), abs(v2 - v1)
                    if fw > 1e-6 and fh > 1e-6:
                        right = max(right, (round(min(u1, u2) * S) + math.ceil(fw * S - 1e-6)) / S)
                        low = max(low, (round(min(v1, v2) * S) + math.ceil(fh * S - 1e-6)) / S)
                rects[key] = (math.ceil(right - 1e-6), math.ceil(low - 1e-6))
        items = sorted(rects.items(), key=lambda kv: (-kv[1][1], -kv[1][0]))
        area = sum(w * h for _, (w, h) in items)
        for W, H in [(64, 64), (128, 64), (128, 128), (256, 128), (256, 256), (512, 256), (512, 512), (1024, 512), (1024, 1024), (2048, 1024)]:
            if W * H < area:
                continue
            places = pack(items, W, H)
            if places:
                break
        else:
            raise SystemExit("%s: doesn't fit" % self.id)
        self.tw, self.th = W, H
        for c in self.cubes:
            c.uv = places[c.key]

    def facet(self, c):
        """What sets apart cubes that share a texture, besides their size."""
        return None

    def shade(self, F, rgba):
        """A last touch to each face's texture."""

    @staticmethod
    def _turn(c, T, size, mid):
        # the cube keeps its place: a new frame F' = F * T, with the box re-measured in it
        M = c.local()
        centre = M[:3, :3] @ mid + M[:3, 3]
        R = c.R @ T
        c.turn = {"x": None}
        back = {}
        for name, (ax, sg, *_rest) in AXES.items():
            n = np.zeros(3)
            n[ax] = sg
            o = T @ n  # this face of the turned cube was which face of the cube as given
            a = int(np.argmax(np.abs(o)))
            back[name] = next(k for k, v in AXES.items() if v[0] == a and v[1] == int(np.sign(o[a])))
        if c.only:
            c.only = [k for k in back if back[k] in c.only]
        if isinstance(c.mat, dict):
            c.mat = {k: c.mat.get(back[k], c.mat.get("*")) for k in back}
        aligned = np.allclose(c.R, np.eye(3))
        c.R = R
        if aligned:
            c.pivot = np.zeros(3)  # so that all a bone's turned cubes can share a part
            m = R.T @ centre
        else:
            m = R.T @ (centre - c.pivot) + c.pivot
        c.lo, c.hi = m - size / 2, m + size / 2

    def _paint(self):
        tex = np.zeros((self.th * S, self.tw * S, 4), float)
        jobs = []
        done = set()
        for c in self.cubes:
            w, h, d = c.size()
            c.alpha = {}
            first = c.key not in done
            done.add(c.key)
            for name in ORDER:
                F = Face(c, name)
                if F.nu == 0 or F.nv == 0:
                    continue
                if c.only and name not in c.only:
                    continue
                mat = c.mat.get(name, c.mat.get("*")) if isinstance(c.mat, dict) else c.mat
                if mat is None:
                    continue
                rgba = np.zeros((F.nv, F.nu, 4))
                rgba[..., 3] = 255
                res = mat(F, rgba)
                rgba = rgba if res is None else res
                if painted(c.bone.top().name) and getattr(mat, "decorated", False):
                    for fn in self.decor:
                        r2 = fn(F, rgba)
                        rgba = rgba if r2 is None else r2
                shape = getattr(c, "shape", None)
                if shape is not None:
                    rgba[..., 3] = np.where(shape(F), rgba[..., 3], 0)
                c.alpha[name] = rgba[..., 3]
                if first:
                    u, v = c.uv
                    u1, v1, u2, v2 = face_uv(name, u, v, w, h, d)
                    x, y = int(round(min(u1, u2) * S)), int(round(min(v1, v2) * S))
                    if name in ("up", "down"):
                        x, y = int(round(u1 * S)), int(round(v * S))
                    jobs.append((c, F, rgba, x, y))
        return tex, jobs

    GROUPS = ("body", "trim", "lights")

    def _group(self, c):
        t = c.bone.top().name
        return "car" if t in self.GROUPS or t in getattr(self, "fixed", ()) else t

    def _boxes(self, group):
        """The cubes of one moving part, as the C code takes them, with their cut-outs."""
        dt = np.dtype([("inv", np.float32, 12), ("lo", np.float32, 3), ("hi", np.float32, 3), ("mo", np.int32), ("res", np.int32)])
        rows, masks, off = [], [], 0
        for c in self.cubes:
            if self._group(c) != group or not c.shades:
                continue
            al = [a for a in c.alpha.values()]
            if al and all((a[a > 0] < 255).mean() > 0.3 if (a > 0).any() else True for a in al):
                continue  # glass
            M = np.linalg.inv(c.matrix())
            lo, hi = c.lo.copy(), c.hi.copy()
            thin = hi - lo < 0.04
            cut = any((a == 0).any() for a in al) or (c.only is not None and len(c.only) < 6)
            mo = -1
            if cut:
                mo = off
                for f in range(6):
                    ax, sg = f // 2, (-1, 1)[f % 2]
                    name = next(k for k, v in AXES.items() if v[0] == ax and v[1] == sg)
                    i, j = [k for k in range(3) if k != ax]
                    ma, mb = max(1, math.ceil((hi[i] - lo[i]) * S - 1e-3)), max(1, math.ceil((hi[j] - lo[j]) * S - 1e-3))
                    m = np.zeros((ma, mb), np.uint8)
                    src = c.alpha.get(name)
                    if src is None and thin.any():
                        opp = next(k for k, v in AXES.items() if v[0] == ax and v[1] == -sg)
                        src, name = c.alpha.get(opp), opp
                    if src is not None and src.size:
                        _, _, ua, ud, va, vd = AXES[name]
                        g = src[:, ::ud][::vd, :] > 127  # now [v up, u up]
                        g = g.T if ua == i else g
                        m[:min(ma, g.shape[0]), :min(mb, g.shape[1])] = g[:ma, :mb]
                    masks.append(m.ravel())
                    off += m.size
            r = np.zeros((), dt)
            r["inv"], r["lo"], r["hi"], r["mo"], r["res"] = M[:3].ravel(), lo - 0.01 * thin, hi + 0.01 * thin, mo, S
            rows.append(r)
        return np.array(rows, dt), np.concatenate(masks) if masks else np.zeros(1, np.uint8)

    def _occlusion(self, pts, nrm, boxes, mask, rays, reach):
        pts, nrm = np.ascontiguousarray(pts, np.float32), np.ascontiguousarray(nrm, np.float32)
        out = np.ones(len(pts), np.float32)
        if len(boxes) and len(pts):
            import ctypes
            lib().ao(len(pts), ptr(pts), ptr(nrm), len(boxes), boxes.ctypes.data_as(ctypes.c_void_p), ptr(mask, ctypes.c_uint8), rays, ctypes.c_float(reach), ptr(out))
        return out

    def finish(self, rays=40, cull=True, reach=9.0, strength=0.62):
        self._texture_layout()
        tex, jobs = self._paint()
        groups = {self._group(c) for c in self.cubes}
        for g in groups:
            mine = [j for j in jobs if self._group(j[0]) == g and j[0].ao > 0]
            if not mine or g.startswith("signal"):
                continue
            boxes, mask = self._boxes(g)
            pts = np.concatenate([(F.P + F.n * 0.22).reshape(-1, 3) for _, F, *_ in mine])
            nrm = np.concatenate([np.repeat(F.n[None], F.nu * F.nv, 0) for _, F, *_ in mine])
            keep = np.concatenate([r[..., 3].ravel() > 0 for _, _, r, *_ in mine])
            occ = np.ones(len(pts), np.float32)
            occ[keep] = self._occlusion(pts[keep], nrm[keep], boxes, mask, rays, reach)
            at = 0
            for c, F, rgba, x, y in mine:
                k = F.nu * F.nv
                o = occ[at:at + k].reshape(F.nv, F.nu)
                at += k
                o = np.clip(o, 0, 1) ** 0.8
                rgba[..., :3] *= (1 - strength * c.ao * (1 - o))[..., None]
        for c, F, rgba, x, y in jobs:
            if F.n[1] < -0.7 and c.ao > 0:
                rgba[..., :3] *= 0.82
            self.shade(F, rgba)
            v = np.clip(np.round(rgba), 0, 255)
            tex[y:y + F.nv, x:x + F.nu] = v
        self.tex = tex.astype(np.uint8)
        if cull:
            self._cull(groups)
        return self

    def _cull(self, groups):
        """Which faces can be seen at all: from outside, or by a rider."""
        for g in groups:
            cubes = [c for c in self.cubes if self._group(c) == g]
            if g.startswith("signal") or not cubes:
                continue
            boxes, mask = self._boxes(g)
            pts, nrm, own = [], [], []
            for c in cubes:
                c.seen = set()
                for name, al in c.alpha.items():
                    F = Face(c, name)
                    ok = np.argwhere(al > 0)
                    if not len(ok):
                        continue
                    # scattered over the face: evenly spaced ones can all land behind the same bar
                    k = min(len(ok), 14 if len(ok) < 200 else 36)
                    pick = ok[np.random.RandomState(len(ok)).permutation(len(ok))[:k]]
                    p = F.P[pick[:, 0], pick[:, 1]] + F.n * 0.06
                    pts.append(p)
                    nrm.append(np.repeat(F.n[None], k, 0))
                    own += [(c, name)] * k
                    if c.only:  # a panel is seen from its other side too
                        pts.append(F.P[pick[:, 0], pick[:, 1]] - F.n * 0.06)
                        nrm.append(np.repeat(-F.n[None], k, 0))
                        own += [(c, name, "behind")] * k
            if not pts:
                continue
            pts, nrm = np.concatenate(pts), np.concatenate(nrm)
            far = 400.0
            free = self._occlusion_any(pts, nrm, boxes, mask, 96, far)
            for (c, name, *behind), f in zip(own, free):
                if f:
                    c.seen.add(name)
                    if behind:
                        c.seen_behind = True
            if g == "car" and self.eyes:
                rest = [i for i, (c, name, *_) in enumerate(own) if name not in c.seen]
                for eye in self.eyes:
                    if not rest:
                        break
                    d = eye - pts[rest]
                    L = np.linalg.norm(d, axis=1)
                    front = (d * nrm[rest]).sum(1) > 0
                    hit = self._occlusion_dir(pts[rest], d / L[:, None], boxes, mask, L)
                    for i, h, f in zip(rest, hit, front):
                        if f and not h:
                            own[i][0].seen.add(own[i][1])
                    rest = [i for i in rest if own[i][1] not in own[i][0].seen]
        self.cubes = [c for c in self.cubes if c.seen is None or c.seen]

    def _occlusion_any(self, pts, nrm, boxes, mask, rays, far):
        import ctypes
        out = np.zeros(len(pts), np.uint8)
        p, n = np.ascontiguousarray(pts, np.float32), np.ascontiguousarray(nrm, np.float32)
        lib().escapes(len(p), ptr(p), ptr(n), len(boxes), boxes.ctypes.data_as(ctypes.c_void_p), ptr(mask, ctypes.c_uint8), rays, None, ptr(out, ctypes.c_uint8))
        return out

    def _occlusion_dir(self, pts, dirs, boxes, mask, L):
        import ctypes
        out = np.zeros(len(pts), np.uint8)
        p, n, L = np.ascontiguousarray(pts, np.float32), np.ascontiguousarray(dirs, np.float32), np.ascontiguousarray(L, np.float32)
        lib().escapes(len(p), ptr(p), ptr(n), len(boxes), boxes.ctypes.data_as(ctypes.c_void_p), ptr(mask, ctypes.c_uint8), 1, ptr(L), ptr(out, ctypes.c_uint8))
        return out == 0

    # ---- out

    def mesh(self, pose=None, hide=("signal_l", "signal_r"), only=None):
        m = Mesh()
        m.tex = self.tex
        for c in self.cubes:
            top = c.bone.top().name
            if top in hide or (only and top not in only):
                continue
            M = c.matrix()
            if pose and top in pose:
                b = c.bone.top()
                r = euler(*pose[top])
                P = np.eye(4)
                P[:3, :3] = r
                P[:3, 3] = np.array(b.pivot) - r @ np.array(b.pivot)
                M = P @ M
            w, h, d = c.size()
            for name, (corners, n) in FACES.items():
                if name not in c.alpha or (c.seen is not None and name not in c.seen):
                    continue
                pts = np.array([[(c.lo, c.hi)[k][i] for i, k in enumerate(cn)] + [1] for cn in corners])
                m.pos.append((pts @ M.T)[:, :3])
                m.nrm.append(M[:3, :3] @ np.array(n, float))
                u1, v1, u2, v2 = [t * S for t in face_uv(name, *c.uv, w, h, d)]
                m.uv.append([[u2, v1], [u1, v1], [u1, v2], [u2, v2]])
                m.tint.append(painted(top))
        m.pos, m.nrm, m.uv, m.tint = np.array(m.pos), np.array(m.nrm), np.array(m.uv), np.array(m.tint)
        return m

    def quads(self):
        return sum(len(c.seen if c.seen is not None else c.alpha) for c in self.cubes)

    def save(self, root=ROOT):
        kind = "trailer" if self.group == "trailer" else "car"
        base = os.path.join(root, "src/main/resources/assets/reikocars/textures/entity", kind, self.id + ".png")
        im = compact(Image.fromarray(self.tex))
        im.save(base, optimize=True)
        self._bbmodel(os.path.join(root, "blockbench", self.id + ".bbmodel"), im)
        self._java(os.path.join(root, "src/main/java/com/reiko/cars/client/model"))

    def _bbmodel(self, path, im):
        buf = io.BytesIO()
        im.save(buf, "PNG", optimize=True)
        els, tree, nodes = [], [], {}

        def node(b):
            if b.name not in nodes:
                g = {"name": b.name, "origin": [r4(v) for v in b.pivot], "color": 0, "uuid": b.uuid, "export": True, "mirror_uv": False,
                     "isOpen": False, "locked": False, "visibility": not b.name.startswith("signal"), "autouv": 0, "children": []}
                if any(b.rot):
                    g["rotation"] = [r4(v) for v in b.rot]
                nodes[b.name] = g
                (node(b.parent)["children"] if b.parent else tree).append(g)
            return nodes[b.name]

        for b in self.bones.values():
            node(b)
        for i, c in enumerate(self.cubes):
            w, h, d = c.size()
            uid = str(uuid.uuid5(uuid.NAMESPACE_OID, "%s/%d" % (self.id, i)))
            u, v = c.uv
            e = {"name": c.name or "cube", "box_uv": True, "rescale": False, "locked": False, "render_order": "default", "allow_mirror_modeling": True,
                 "from": [r4(x) for x in c.lo], "to": [r4(x) for x in c.hi], "autouv": 0, "color": 0, "origin": [r4(x) for x in c.pivot],
                 "uv_offset": [u, v], "faces": {n: {"uv": [r4(t) for t in face_uv(n, u, v, w, h, d)], "texture": 0} for n in ("north", "east", "south", "west", "up", "down")},
                 "type": "cube", "uuid": uid}
            rot = angles(c.R)
            if any(abs(a) > 1e-4 for a in rot):
                e["rotation"] = [r4(a) for a in rot]
            els.append(e)
            node(c.bone)["children"].append(uid)
        name = self.id + ".png"
        doc = {"meta": {"format_version": "4.10", "model_format": "modded_entity", "box_uv": True}, "name": self.id, "model_identifier": "",
               "modded_entity_entity_class": "", "modded_entity_version": "1.17", "modded_entity_flip_y": True, "visible_box": [1, 1, 0],
               "variable_placeholders": "", "variable_placeholder_buttons": [], "timeline_setups": [], "unhandled_root_fields": {},
               "resolution": {"width": self.tw, "height": self.th}, "elements": els, "outliner": tree,
               "textures": [{"path": "", "name": name, "folder": "", "namespace": "", "id": "0", "width": self.tw * S, "height": self.th * S,
                             "uv_width": self.tw, "uv_height": self.th, "particle": False, "layers_enabled": False, "sync_to_project": "",
                             "render_mode": "default", "render_sides": "auto", "frame_time": 1, "frame_order_type": "loop", "frame_order": "",
                             "frame_interpolate": False, "visible": True, "internal": True, "saved": False,
                             "uuid": str(uuid.uuid5(uuid.NAMESPACE_OID, name)), "relative_path": "",
                             "source": "data:image/png;base64," + base64.b64encode(buf.getvalue()).decode()}]}
        json.dump(doc, open(path, "w"), separators=(",", ":"))

    def _java(self, folder):
        cls = "".join(w.capitalize() for w in self.id.split("_")) + "Model"
        tops = [b for b in self.bones.values() if b.parent is None]
        by = {}
        for c in self.cubes:
            by.setdefault(c.bone.name, []).append(c)
        methods, calls = [], []
        n = [0]
        SETS = {}
        paths = {}

        def faces(c):
            have = c.seen if c.seen is not None else set(c.alpha)
            have = {k for k in have if k in c.alpha}
            if len(have) == 6:
                return ""
            # model space has x and y the other way round
            names = {"east": "WEST", "west": "EAST", "north": "NORTH", "south": "SOUTH", "up": "DOWN", "down": "UP"}
            bits = "".join(k for k, j in (("N", "north"), ("S", "south"), ("W", "east"), ("E", "west"), ("D", "up"), ("U", "down")) if j in have)
            SETS[bits] = ", ".join("Direction." + names[j] for j in ("north", "south", "east", "west", "up", "down") if j in have)
            return bits

        def cubes_code(cs, pivot):
            out = []
            for c in cs:
                x, y, z = -(c.hi[0] - pivot[0]), -(c.hi[1] - pivot[1]), c.lo[2] - pivot[2]
                w, h, d = c.size()
                f = faces(c)
                out.append("            .texOffs(%d, %d).addBox(%s, %s)" % (*c.uv, ", ".join(fl(v) for v in (x, y, z, w, h, d)), f if f else "CubeDeformation.NONE"))
            return "\n".join(out)

        def pose(pivot, parent, rot):
            o = (-pivot[0], 24 - pivot[1], pivot[2]) if parent is None else (-(pivot[0] - parent[0]), -(pivot[1] - parent[1]), pivot[2] - parent[2])
            if any(abs(a) > 1e-4 for a in rot):
                r = (-math.radians(rot[0]), -math.radians(rot[1]), math.radians(rot[2]))
                return "PartPose.offsetAndRotation(%s, %s)" % (", ".join(fl(v) for v in o), ", ".join(fl(v) for v in r))
            return "PartPose.offset(%s)" % ", ".join(fl(v) for v in o)

        def emit(b, parent_var, parent_pivot, lines):
            cs = by.get(b.name, [])
            kids = [k for k in self.bones.values() if k.parent is b]
            # small parts go in a "detail" part of their own, which the game leaves out far away
            small = [c for c in cs if sorted(c.size())[1] < DETAIL] if b.top().name.removesuffix("_paint") in DETAILED else []
            for var, name, mine, up, at in ((b.name, b.name, [c for c in cs if c not in small], parent_var, pose(b.pivot, parent_pivot, b.rot)),
                                            (b.name + "_detail", "detail", small, b.name, "PartPose.ZERO")):
                if name == "detail" and not mine:
                    continue
                straight = [c for c in mine if np.allclose(c.R, np.eye(3), atol=1e-7)]
                turned = {}
                for c in mine:
                    if c not in straight:
                        turned.setdefault((tuple(np.round(c.pivot, 4)), tuple(np.round(angles(c.R), 4))), []).append(c)
                paths[var] = paths.get(up, "root") + ".getChild(\"%s\")" % name
                need = turned or name != "detail" and (kids or small)
                code = "CubeListBuilder.create()" + ("\n" + cubes_code(straight, b.pivot) if straight else "")
                lines.append("        %s%s.addOrReplaceChild(\"%s\", %s, %s);" % ("PartDefinition %s = " % var if need else "", up, name, code, at))
                for (pv, rot), group in turned.items():
                    n[0] += 1
                    lines.append("        %s.addOrReplaceChild(\"r%d\", CubeListBuilder.create()\n%s, %s);" % (var, n[0], cubes_code(group, pv), pose(pv, b.pivot, rot)))
            for k in kids:
                emit(k, b.name, b.pivot, lines)

        for b in tops:
            lines = []
            emit(b, "root", None, lines)
            # no method may be too long for Java: a bone's turned cubes go in batches
            chunks, cur, size = [], [], 0
            for ln in lines:
                k = ln.count("addBox") + 1
                if size + k > 330 and cur:
                    chunks.append(cur)
                    cur, size = [], 0
                cur.append(ln)
                size += k
            chunks.append(cur)
            for i, ch in enumerate(chunks):
                name = b.name + ("" if i == 0 else "_%d" % (i + 1))
                text = "\n".join(ch)
                head = ""
                if i:
                    have = set()
                    for ln in chunks[0:i]:
                        for x in ln:
                            if x.strip().startswith("PartDefinition "):
                                have.add(x.split()[1])
                    used = [v for v in have if ("        %s.add" % v) in text or ("= %s.add" % v) in text]
                    for v in used:
                        head += "        PartDefinition %s = %s;\n" % (v, paths[v])
                methods.append("    private static void %s(PartDefinition root) {\n%s%s\n    }" % (camel(name), head, text))
                calls.append("        %s(root);" % camel(name))
        sets = "".join("    private static final Set<Direction> %s = EnumSet.of(%s);\n" % kv for kv in sorted(SETS.items()))
        doc = """package com.reiko.cars.client.model;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;

/**
 * %s: the same model as {@code blockbench/%s.bbmodel}. Both are written, with the texture
 * {@code textures/entity/%s/%s.png}, by {@code tools/models/build.py %s}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link %s} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class %s {
%s
    private %s() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
%s
        return LayerDefinition.create(mesh, %d, %d);
    }

%s
}
""" % (self.title, self.id, "trailer" if self.group == "trailer" else "car", self.id, self.id, "TrailerModel" if self.group == "trailer" else "CarModel",
            cls, sets, cls, "\n".join(calls), self.tw, self.th, "\n\n".join(methods))
        open(os.path.join(folder, cls + ".java"), "w").write(doc)


def camel(s):
    p = s.split("_")
    return p[0] + "".join(w[:1].upper() + w[1:] for w in p[1:])


def r4(v):
    v = round(float(v), 4)
    return 0.0 if v == 0 else v


def fl(v):
    v = round(float(v), 4)
    if v == 0:
        v = 0.0
    s = ("%.4f" % v).rstrip("0")
    return (s + "0" if s.endswith(".") else s) + "F"


def pack(items, W, H):
    """Skyline packing; None if it doesn't fit."""
    sky = [(0, 0, W)]
    out = {}
    for key, (w, h) in items:
        best = None
        for i, (x, y, _) in enumerate(sky):
            if x + w > W:
                break
            top, j, left = y, i, w
            while left > 0:
                top = max(top, sky[j][1])
                left -= sky[j][2] - max(0, x - sky[j][0])
                j += 1
            if top + h <= H and (best is None or (top + h, x) < best[:2]):
                best = (top + h, x, top)
        if best is None:
            return None
        _, x, y = best
        out[key] = (x, y)
        new = []
        for sx, sy, sw in sky:
            if sx + sw <= x or sx >= x + w:
                new.append((sx, sy, sw))
                continue
            if sx < x:
                new.append((sx, sy, x - sx))
            if sx + sw > x + w:
                new.append((x + w, sy, sx + sw - x - w))
        new.append((x, y + h, w))
        new.sort()
        sky = []
        for s in new:
            if sky and sky[-1][1] == s[1] and sky[-1][0] + sky[-1][2] == s[0]:
                sky[-1] = (sky[-1][0], s[1], sky[-1][2] + s[2])
            else:
                sky.append(s)
    return out
