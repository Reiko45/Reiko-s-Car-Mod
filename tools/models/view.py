"""Previews: draws a .bbmodel (box UV, any cube or group rotation) the way Minecraft lights an entity, without the game.

    python3 view.py out.png blockbench/sedan.bbmodel [--color 2E5EAA] [--views front,rear,side,top] [--size 640x400]
"""
import argparse
import base64
import ctypes
import io
import json
import os
import subprocess
import tempfile

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
_lib = None


def lib():
    global _lib
    if _lib is None:
        out = os.path.join(tempfile.gettempdir(), "reikocars_native.so")
        src = os.path.join(HERE, "native.c")
        if not os.path.exists(out) or os.path.getmtime(out) < os.path.getmtime(src):
            subprocess.run(["gcc", "-O3", "-march=native", "-ffast-math", "-w", "-fopenmp", "-shared", "-fPIC", src, "-o", out + ".tmp", "-lm"], check=True)
            os.replace(out + ".tmp", out)
        _lib = ctypes.CDLL(out)
    return _lib


def ptr(a, t=ctypes.c_float):
    return a.ctypes.data_as(ctypes.POINTER(t))


def euler(rx, ry, rz):
    """Rotation matrix for Blockbench's angles in degrees (x first, then y, then z)."""
    x, y, z = np.radians([rx, ry, rz])
    cx, sx, cy, sy, cz, sz = np.cos(x), np.sin(x), np.cos(y), np.sin(y), np.cos(z), np.sin(z)
    X = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    Y = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    Z = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return Z @ Y @ X


def about(pivot, rot):
    m = np.eye(4)
    if any(rot):
        r = euler(*rot)
        m[:3, :3] = r
        m[:3, 3] = np.asarray(pivot) - r @ np.asarray(pivot)
    return m


# corners of each face (as indices into x0/x1, y0/y1, z0/z1), in the order (u2,v1) (u1,v1) (u1,v2) (u2,v2)
FACES = {
    "east": ([(1, 1, 0), (1, 1, 1), (1, 0, 1), (1, 0, 0)], (1, 0, 0)),
    "north": ([(0, 1, 0), (1, 1, 0), (1, 0, 0), (0, 0, 0)], (0, 0, -1)),
    "west": ([(0, 1, 1), (0, 1, 0), (0, 0, 0), (0, 0, 1)], (-1, 0, 0)),
    "south": ([(1, 1, 1), (0, 1, 1), (0, 0, 1), (1, 0, 1)], (0, 0, 1)),
    "up": ([(0, 1, 1), (1, 1, 1), (1, 1, 0), (0, 1, 0)], (0, 1, 0)),
    "down": ([(0, 0, 0), (1, 0, 0), (1, 0, 1), (0, 0, 1)], (0, -1, 0)),
}


def face_uv(name, u, v, w, h, d):
    return {
        "east": (u, v + d, u + d, v + d + h), "north": (u + d, v + d, u + d + w, v + d + h),
        "west": (u + d + w, v + d, u + d + w + d, v + d + h), "south": (u + d + w + d, v + d, u + d + w + d + w, v + d + h),
        "up": (u + d, v, u + d + w, v + d), "down": (u + d + w, v + d, u + d + w + w, v),
    }[name]


class Mesh:
    """Quads: positions (n,4,3), normals (n,3), uvs (n,4,2) in texels, and whether each is tinted by the paint."""

    def __init__(self):
        self.pos, self.nrm, self.uv, self.tint, self.bone = [], [], [], [], []
        self.tex = None


def load(path, pose=None, hide=("signal_l", "signal_r")):
    d = json.load(open(path))
    els = {e["uuid"]: e for e in d["elements"]}
    t = d["textures"][0]
    tex = np.array(Image.open(io.BytesIO(base64.b64decode(t["source"].split(",", 1)[1]))).convert("RGBA"))
    su, sv = tex.shape[1] / d["resolution"]["width"], tex.shape[0] / d["resolution"]["height"]
    mesh = Mesh()
    mesh.tex = tex
    pose = pose or {}

    def walk(items, m, top):
        for c in items:
            if isinstance(c, dict):
                if top is None and c["name"] in hide:
                    continue
                rot = np.array(c.get("rotation", [0, 0, 0]), float) + np.array(pose.get(c["name"], [0, 0, 0]), float)
                walk(c["children"], m @ about(c["origin"], rot), top or c["name"])
            else:
                e = els[c]
                em = m @ about(e.get("origin", [0, 0, 0]), e.get("rotation", [0, 0, 0]))
                a, b = np.array(e["from"], float), np.array(e["to"], float)
                w, h, dd = b - a
                inf = e.get("inflate", 0)
                a, b = a - inf, b + inf
                u, v = e["uv_offset"]
                for name, (corners, n) in FACES.items():
                    pts = np.array([[(a, b)[k][i] for i, k in enumerate(cn)] + [1] for cn in corners])
                    mesh.pos.append((pts @ em.T)[:, :3])
                    mesh.nrm.append(em[:3, :3] @ np.array(n, float))
                    u1, v1, u2, v2 = face_uv(name, u, v, w, h, dd)
                    mesh.uv.append([[u2 * su, v1 * sv], [u1 * su, v1 * sv], [u1 * su, v2 * sv], [u2 * su, v2 * sv]])
                    mesh.tint.append(top == "body")
                    mesh.bone.append(top)

    walk(d["outliner"], np.eye(4), None)
    mesh.pos, mesh.nrm, mesh.uv = np.array(mesh.pos), np.array(mesh.nrm), np.array(mesh.uv)
    mesh.tint = np.array(mesh.tint)
    return mesh


L0 = np.array([0.2, 1.0, -0.7]) / np.linalg.norm([0.2, 1.0, -0.7])
L1 = np.array([-0.2, 1.0, 0.7]) / np.linalg.norm([-0.2, 1.0, 0.7])

VIEWS = {  # yaw (0 looks at the front), pitch
    "front": (-35, 18), "rear": (145, 22), "side": (-90, 4), "top": (-60, 60), "nose": (0, 6), "tail": (180, 6),
    "side_r": (90, 4), "front_r": (35, 18), "low": (-40, -12), "above": (0, 89),
}


def draw(mesh, view="front", size=(640, 400), color=0xFFFFFF, bg=(150, 176, 205), ss=2, zoom=1.0, target=None, fov=28, span=None, center=None, raw=False):
    yaw, pitch = VIEWS[view] if isinstance(view, str) else view
    w, h = size[0] * ss, size[1] * ss
    pos = mesh.pos.reshape(-1, 3)
    lo, hi = pos.min(0), pos.max(0)
    c = (lo + hi) / 2 if target is None else np.asarray(target, float)
    ya, pa = np.radians(yaw), np.radians(pitch)
    back = np.array([np.sin(ya) * np.cos(pa), np.sin(pa), -np.cos(ya) * np.cos(pa)])  # from the target to the eye
    right = np.cross([0, 1, 0], back) if abs(back[1]) < 0.999 else np.array([-np.cos(ya), 0, -np.sin(ya)])
    right = right / np.linalg.norm(right)
    up = np.cross(back, right)
    f = 0.5 * h / np.tan(np.radians(fov / 2))
    q = pos - c
    X, Y, Z = q @ right, q @ up, q @ back
    if span is None:
        # far enough back to fit
        dist = np.max(np.maximum(np.abs(X) * f / (w * 0.47), np.abs(Y) * f / (h * 0.46)) + Z) / zoom
    else:
        dist = span
    depth = dist - Z
    sx, sy = w / 2 + X * f / depth, h / 2 - Y * f / depth
    P = np.stack([sx, sy, depth], 1).reshape(-1, 4, 3)
    n = mesh.nrm
    lit = np.minimum(1, (np.maximum(0, n @ L0) + np.maximum(0, n @ L1)) * 0.6 + 0.4)
    tint = np.ones((len(n), 3))
    tint[mesh.tint] = np.array([color >> 16 & 255, color >> 8 & 255, color & 255]) / 255
    col = lit[:, None] * tint
    order = np.argsort(-P[:, :, 2].mean(1))
    tri = np.concatenate([P[order][:, [0, 1, 2]], P[order][:, [0, 2, 3]]], 1).reshape(-1, 3, 3)
    uv = mesh.uv[order]
    tuv = np.concatenate([uv[:, [0, 1, 2]], uv[:, [0, 2, 3]]], 1).reshape(-1, 3, 2)
    tcol = np.repeat(col[order], 2, 0)
    rgb = np.empty((h, w, 3), np.float32)
    g = np.linspace(1.08, 0.92, h)[:, None, None]
    rgb[:] = np.array(bg) * g
    z = np.zeros((h, w), np.float32)
    tri, tuv, tcol = (np.ascontiguousarray(a, np.float32) for a in (tri, tuv, tcol))
    tex = np.ascontiguousarray(mesh.tex)
    for p in (0, 1):
        lib().raster(len(tri), ptr(tri), ptr(tuv), ptr(tcol), ptr(tex, ctypes.c_uint8), tex.shape[1], tex.shape[0], ptr(rgb), ptr(z), w, h, p)
    if raw:
        return rgb, z
    img = Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8))
    return img.resize(size, Image.LANCZOS) if ss > 1 else img


def sheet(images, cols):
    w, h = images[0].size
    rows = (len(images) + cols - 1) // cols
    out = Image.new("RGB", (w * cols, h * rows))
    for i, im in enumerate(images):
        out.paste(im, (i % cols * w, i // cols * h))
    return out


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("out")
    ap.add_argument("models", nargs="+")
    ap.add_argument("--color", default="B0B0B0")
    ap.add_argument("--views", default="front,rear")
    ap.add_argument("--size", default="640x400")
    ap.add_argument("--cols", type=int, default=2)
    ap.add_argument("--zoom", type=float, default=1)
    ap.add_argument("--target")
    o = ap.parse_args()
    size = tuple(int(x) for x in o.size.split("x"))
    views = [v if v in VIEWS else tuple(float(x) for x in v.split(":")) for v in o.views.split(",")]
    ims = []
    for i, m in enumerate(o.models):
        mesh = load(m)
        cs = o.color.split(",")
        ims += [draw(mesh, v, size, int(cs[i % len(cs)], 16), zoom=o.zoom, target=[float(x) for x in o.target.split(",")] if o.target else None) for v in views]
    sheet(ims, o.cols).save(o.out)
