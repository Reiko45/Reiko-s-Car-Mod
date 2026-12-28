"""What the block models are made with: a kit Model saved as a block model instead of an entity's. It's built about the
middle of its block (x and z from -8 to 8, y from 0), its front facing north (-z). It's saved as an OBJ model, which the game
loads with NeoForge's loader: a block's own JSON elements can only be turned by a few set angles, so nothing round. What's on
the "lights" bone glows in the dark; panes with see-through texels go in a layer of their own."""
import json
import math
import os

import numpy as np
from PIL import Image

import kit
import mats as M
import parts as P
from kit import ROOT, S

SIDE = 0.7  # how bright the game draws an upright face, next to one facing up (0.8 north and south, 0.6 east and west)


def lit(n):
    """How bright the game draws a face that looks along `n`: it goes by the nearest of the six directions."""
    a = np.abs(n)
    return (1.0 if n[1] > 0 else 0.5) if a[1] > max(a[0], a[2]) else SIDE


def smooth(n):
    """How bright it should be, for slopes to blend into one another."""
    return n[1] ** 2 * (1.0 if n[1] > 0 else 0.5) + (1 - n[1] ** 2) * SIDE


def held(pts):
    """How a model that isn't the size of a block is held, dropped and shown in a slot: made small enough, and put in the middle."""
    lo, hi = pts.min(0), pts.max(0)
    if lo.min() > -1 and hi.max() < 17 and (hi - lo).max() > 11:
        return None  # the game's own way will do
    f = 16 / max(16.0, (hi - lo).max())
    mid = (lo + hi) / 2 - 8

    def turned(x, y):
        x, y = math.radians(x), math.radians(y)
        rx = np.array([[1, 0, 0], [0, math.cos(x), -math.sin(x)], [0, math.sin(x), math.cos(x)]])
        return rx @ np.array([[math.cos(y), 0, math.sin(y)], [0, 1, 0], [-math.sin(y), 0, math.cos(y)]])
    out = {}
    q = (pts - 8) @ turned(30, 225).T
    s = min(0.9, 15.2 / np.ptp(q[:, :2], axis=0).max())
    c = (q.min(0) + q.max(0)) / 2
    out["gui"] = ((30, 225, 0), (-c[0] * s, -c[1] * s, 0), s)
    for name, rot, at, size in (("ground", (0, 0, 0), (0, 3, 0), 0.25 / 0.8), ("fixed", (0, 0, 0), (0, 0, 0), 0.5 / 0.7), ("thirdperson_righthand", (75, 45, 0), (0, 2.5, 0), 0.375 / 0.8),
                                ("firstperson_righthand", (0, 45, 0), (0, 0, 0), 0.4 / 0.8), ("firstperson_lefthand", (0, 225, 0), (0, 0, 0), 0.4 / 0.8)):
        s = size * f if f < 0.8 else size * 0.8
        off = turned(*rot[:2]) @ (mid * s)
        out[name] = (rot, np.array(at) - off, s)
    return {k: {"rotation": list(r), "translation": [round(float(v), 2) + 0.0 for v in t], "scale": [round(float(s), 3)] * 3} for k, (r, t, s) in out.items()}


class Block(kit.Model):
    def __init__(self, id, title, item=False):
        super().__init__(id, title)
        self.group = "block"
        self.item = item  # only the picture of it in the inventory
        self.particle = None

    def facet(self, c):
        M_ = c.matrix()[:3, :3]
        return tuple(round(smooth(M_[:, i] * s) / lit(M_[:, i] * s), 2) for i in range(3) for s in (1, -1))

    def shade(self, F, rgba):
        if F.cube.bone.top().name != "lights":
            rgba[..., :3] *= smooth(F.n) / lit(F.n)

    def faces(self):
        """(corners in blocks, texture corners 0 to 1, normal, layer) of every face that's kept."""
        out = []
        for c in self.cubes:
            top = c.bone.top().name
            for name, al in c.alpha.items():
                if c.seen is not None and name not in c.seen:
                    continue
                corners, n = kit.FACES[name]
                Mx = c.matrix()
                pts = (np.array([[(c.lo, c.hi)[k][i] for i, k in enumerate(cn)] + [1] for cn in corners]) @ Mx.T)[:, :3]
                nrm = Mx[:3, :3] @ np.array(n, float)
                u1, v1, u2, v2 = kit.face_uv(name, *c.uv, *c.size())
                uv = np.array([[u2, v1], [u1, v1], [u1, v2], [u2, v2]], float) / (self.tw, self.th)
                see = al[al > 0]
                layer = "glass" if len(see) and (see < 250).mean() > 0.3 else "glow" if top == "lights" else "solid"
                if np.cross(pts[1] - pts[0], pts[2] - pts[0]) @ nrm < 0:
                    pts, uv = pts[::-1], uv[::-1]
                b = (pts + (8, 0, 8)) / 16
                out.append((b, uv, nrm, layer))
                if c.only and (getattr(c, "seen_behind", False) or c.seen is None):
                    out.append((b[::-1], uv[::-1], -nrm, layer))
        return out

    def save(self, root=ROOT):
        base = os.path.join(root, "src/main/resources/assets/reikocars")
        kind = "item" if self.item else "block"
        name = "%s_item" % self.id if self.item else self.id
        tex = "reikocars:block/" + name
        im = kit.compact(Image.fromarray(self.tex))
        im.save(os.path.join(base, "textures/block", name + ".png"), optimize=True)
        faces = self.faces()
        glass = [f for f in faces if f[3] == "glass"]
        parts = [("", [f for f in faces if f[3] != "glass"], "minecraft:cutout")] + ([("_glass", glass, "minecraft:translucent")] if glass else [])
        models = []
        for tail, fs, layer in parts:
            self._obj(os.path.join(base, "models", kind, self.id + tail + ".obj"), fs)
            models.append({"loader": "neoforge:obj", "model": "reikocars:models/%s/%s%s.obj" % (kind, self.id, tail), "render_type": layer})
        head = {"parent": "block/block", "textures": {"all": tex, "particle": self.particle or tex}}
        shown = held(np.concatenate([f[0] for f in faces]) * 16)
        if shown:
            head["display"] = shown
        if len(models) == 1:
            head.update(models[0])
        else:
            for q in models:
                q["textures"] = {"all": tex}
            head.update({"loader": "neoforge:composite", "children": {"solid": models[0], "glass": models[1]}, "item_render_order": ["solid", "glass"]})
        with open(os.path.join(base, "models", kind, self.id + ".json"), "w") as f:
            f.write(json.dumps(head, indent=2) + "\n")
        folder = os.path.join(root, "blockbench/blocks")
        os.makedirs(folder, exist_ok=True)
        self._bbmodel(os.path.join(folder, name + ".bbmodel"), im)

    def _obj(self, path, faces):
        lists = {"v": {}, "vt": {}, "vn": {}}

        def ref(k, t):
            t = " ".join(("%.5f" % (x + 0.0)).rstrip("0").rstrip(".") if abs(x) > 5e-6 else "0" for x in t)
            return lists[k].setdefault(t, len(lists[k]) + 1)
        body, now = [], None
        for b, uv, n, layer in sorted(faces, key=lambda f: f[3]):
            if layer != now:
                body.append("usemtl " + ("glow" if layer == "glow" else "plain"))
                now = layer
            k = ref("vn", n)
            body.append("f " + " ".join("%d/%d/%d" % (ref("v", p), ref("vt", t), k) for p, t in zip(b, uv)))
        with open(path, "w") as f:
            f.write("# %s, written by tools/models/build.py %s\nmtllib reikocars:models/block/blocks.mtl\n" % (self.title, self.id))
            for k in ("v", "vt", "vn"):
                f.write("".join("%s %s\n" % (k, t) for t in lists[k]))
            f.write("\n".join(body) + "\n")


# ---------------------------------------------------------------- shapes

T = "trim"


def piece(m, build, to, turn_=0.0):
    """Builds one block of something several blocks big: put in its place, but painted as it is on its own."""
    first = len(m.cubes)
    with m.placed((0, turn_, 0), (0, 0, 0), to):
        build(m)
    R, t = kit.euler(0, turn_, 0), np.array(to, float)

    def home(fn):
        def paint(F, rgba):
            was = F.P, F.n, F.x, F.y, F.z
            F.P, F.n = (F.P - t) @ R, F.n @ R
            F.x, F.y, F.z = F.P[..., 0], F.P[..., 1], F.P[..., 2]
            fn(F, rgba)
            F.P, F.n, F.x, F.y, F.z = was
        return paint
    for c in m.cubes[first:]:
        c.mat = {k: v and home(v) for k, v in c.mat.items()} if isinstance(c.mat, dict) else home(c.mat)


def turn(m, x, z, prof, n, mat, name="", bone=T, start=0.0):
    """A turned shape standing at (x, z): prof is [(y, radius), ...], going up."""
    with m.placed((-90, 0, 0), (0, 0, 0), (x, 0, z)):
        P.lathe(m, bone, (0, 0, 0), prof, n, mat, name, start or 180.0 / n)


def pole(m, x, z, y0, y1, r, mat, n=8, name="pole", share=None, bone=T):
    P.tube(m, bone, (x, y0, z), (x, y1, z), r, mat, n, name, share)


def cab(m, x0, x1, y0, y1, z0, z1, r, mat, top=None, corner=None, name="cabinet", bone=T, bottom=False, split=99):
    """An upright box with its upright edges cut off at an angle, `r` pixels in. `mat` may be a dict of n, s, e, w."""
    pick = (lambda k: mat.get(k, mat.get("*"))) if isinstance(mat, dict) else (lambda k: mat)
    for k, a, b, out in (("n", (x0 + r, z0), (x1 - r, z0), (0, 0, -1)), ("s", (x0 + r, z1), (x1 - r, z1), (0, 0, 1)),
                         ("w", (x0, z0 + r), (x0, z1 - r), (-1, 0, 0)), ("e", (x1, z0 + r), (x1, z1 - r), (1, 0, 0))):
        if pick(k) is not None:
            m.panel(bone, [(a[0], y0, a[1]), (b[0], y0, b[1]), (b[0], y1, b[1]), (a[0], y1, a[1])], pick(k), out=out, name=name, grow=0.0)
    for sx, sz in ((-1, -1), (1, -1), (1, 1), (-1, 1)):
        cx, cz = (x0 if sx < 0 else x1), (z0 if sz < 0 else z1)
        a, b = (cx - sx * r, cz), (cx, cz - sz * r)
        m.panel(bone, [(a[0], y0, a[1]), (b[0], y0, b[1]), (b[0], y1, b[1]), (a[0], y1, a[1])], corner or pick("*") or pick("w"), out=(sx, 0, sz), name=name + "_corner", grow=0.0)
    ring = [(x0 + r, z0), (x1 - r, z0), (x1, z0 + r), (x1, z1 - r), (x1 - r, z1), (x0 + r, z1), (x0, z1 - r), (x0, z0 + r)]
    if top is not False:
        m.panel(bone, [(x, y1, z) for x, z in ring], top or pick("*") or pick("n"), out=(0, 1, 0), name=name + "_top", grow=0.0)
    if bottom:
        m.panel(bone, [(x, y0, z) for x, z in ring], top or pick("*") or pick("n"), out=(0, -1, 0), name=name + "_bottom", grow=0.0)


CONCRETE = M.flat((166, 166, 160), 0.10)
STEEL = M.flat((122, 125, 131), 0.05)
DARK = M.flat((52, 54, 59), 0.06)
GALV = M.flat((150, 154, 160), 0.08)
HAZ = M.hazard(size=2.0)


def island(m, x, z0, z1, h=2.0):
    """A concrete kerb with yellow and black round it."""
    cab(m, -x, x, 0.0, h - 0.5, z0, z1, 1.2, HAZ, top=CONCRETE, name="island")
    cab(m, -x + 0.4, x - 0.4, h - 0.5, h, z0 + 0.4, z1 - 0.4, 1.1, CONCRETE, name="island")


def bollard(m, x, z, y0=2.0, y1=10.0, r=0.62):
    n = int((y1 - y0) / 2)
    for i in range(n):
        a, b = y0 + (y1 - y0) * i / n, y0 + (y1 - y0) * (i + 1) / n
        m.ring(T, (x, (a + b) / 2, z), 0, r, (b - a) / 2, 8, M.flat((242, 196, 24), 0.04) if i % 2 == 0 else M.black, 1, "bollard", "bollard%d" % (i % 2), only=["up"])
    turn(m, x, z, [(y1, r), (y1 + 0.35, r * 0.72), (y1 + 0.5, 0.05)], 8, M.flat((242, 196, 24), 0.04), "bollard_cap")
    pole(m, x, z, y0, y0 + 0.4, r + 0.4, M.iron, 8, "bollard_foot", "bolfoot")


def glow_text(text, size, color, bg=(12, 14, 16)):
    lab = M.label(text, color, None, size=size)

    def f(F, rgba):
        rgba[..., :3] = bg
        rgba[..., 3] = 255
        lab(F, rgba)
    return f


def face(m, x0, x1, y0, y1, z, mat, bone=T, name="face", d=-1, ao=1.0):
    """A flat piece facing front (d -1) or back (d 1). Its lettering reads upright from that side."""
    def upright(F, rgba):
        was = F.a, F.b, F.w, F.h
        F.a, F.b, F.w, F.h = (x1 - F.x if d < 0 else F.x - x0), y1 - F.y, x1 - x0, y1 - y0
        mat(F, rgba)
        F.a, F.b, F.w, F.h = was
    m.panel(bone, [(x0, y0, z), (x1, y0, z), (x1, y1, z), (x0, y1, z)], upright, out=(0, 0, d), name=name, along=(1, 0, 0), grow=0.0, ao=ao)


def screws(m, spots, z, r=0.3, d=-1):
    for x, y in spots:
        P.roundel(m, T, (x, y, z), 2, d, r, M.flat((176, 180, 187), 0.04), "screw", "screw")


def hose(m, pts, r, mat, name="hose", bone=T):
    for a, b in zip(pts, pts[1:]):
        m.rod(bone, a, b, r, mat, name)


def monitor(m, x, y, z, w=5.4, h=3.7, turn_=0.0, screen=None, back=(40, 42, 46)):
    """A flat screen on a stand, facing the clerk (south); its back to the front."""
    with m.placed((0, turn_, 0), (x, y, z)):
        P.tube(m, T, (x, y, z), (x, y + 0.25, z), 1.3, M.black, 10, "monitor_foot")
        m.box(T, x - 0.35, y, z - 0.25, x + 0.35, y + 1.4, z + 0.25, M.black, name="monitor_stand")
        m.box(T, x - w / 2, y + 1.0, z - 0.35, x + w / 2, y + 1.0 + h, z + 0.25, {"*": M.flat(back, 0.04)}, name="monitor")
        m.box(T, x - w / 2 + 1.0, y + 1.7, z - 0.7, x + w / 2 - 1.0, y + h + 0.2, z - 0.3, M.on(M.flat(back, 0.04), ), name="monitor_back")
        face(m, x - w / 2 + 0.3, x + w / 2 - 0.3, y + 1.4, y + 0.7 + h, z + 0.3, screen or ui((40, 110, 190)), "lights", "monitor_screen", 1, ao=0)


def ui(c=(40, 110, 190), rows=5):
    """A computer screen: a title bar, a list, a picture."""
    c = np.array(c)

    def f(F, rgba):
        i, j = F.a / F.w, F.b / F.h
        rgba[..., :3] = (226, 232, 238)
        rgba[j < 0.18, :3] = c
        k = np.floor((j - 0.24) / 0.76 * rows)
        text = (i > 0.08) & (i < 0.35 + 0.17 * ((k * 7) % 3) / 2) & (np.mod((j - 0.24) / 0.76 * rows, 1) < 0.5) & (j > 0.24)
        rgba[text, :3] = (120, 132, 146)
        rgba[(i > 0.62) & (i < 0.93) & (j > 0.3) & (j < 0.68), :3] = c * 0.8
        rgba[(i > 0.62) & (i < 0.93) & (j > 0.76) & (j < 0.9), :3] = (90, 190, 110)
    return f


def keys(c=(56, 58, 63), k=(96, 99, 106), size=0.75):
    def f(F, rgba):
        rgba[..., :3] = c
        on = (np.mod(F.a, size) < size - 0.25) & (np.mod(F.b, size) < size - 0.25) & (F.a < F.w - 0.1) & (F.b < F.h - 0.1)
        rgba[on, :3] = k
    return f


def keyboard(m, x, y, z, w=5.0, d=1.9):
    with m.placed((4, 0, 0), (x, y, z)):
        m.box(T, x - w / 2, y, z - d / 2, x + w / 2, y + 0.35, z + d / 2, {"*": M.black, "up": keys()}, name="keyboard")
    m.box(T, x + w / 2 + 0.5, y, z - 0.5, x + w / 2 + 1.2, y + 0.4, z + 0.6, M.black, name="mouse")


def paper(lines=(120, 128, 140), head=None):
    def f(F, rgba):
        rgba[..., :3] = (242, 242, 238)
        on = (np.mod(F.b, 0.75) < 0.26) & (F.b > 1.0) & (F.a > 0.4) & (F.a < F.w - 0.4 - 0.5 * (np.floor(F.b / 0.75) % 2))
        rgba[on, :3] = lines
        if head is not None:
            rgba[(F.b < 0.75) & (F.b > 0.25) & (F.a > 0.4) & (F.a < F.w * 0.7), :3] = head
    return f


def desk(m, front, trim, top=(232, 232, 228), z0=-4.0, z1=5.0, y=12.0, tz=(-5.0, 5.5), panels=3, topmat=None):
    """A counter: a rounded front with panels let into it, a kick, and a worktop that hangs over."""
    F_, L = M.coat(front, 0.6), M.flat(trim, 0.04)
    cab(m, -7, 7, 0.9, y - 1.0, z0, z1, 1.4, F_, top=False, name="desk")
    m.box(T, -6.2, 0.0, z0 + 0.6, 6.2, 1.0, z1 - 0.4, M.black, name="kick")
    w = 11.2 / panels
    for i in range(panels):
        a = -5.6 + w * i + 0.35
        b = a + w - 0.7
        for q in ((a, 2.0, b, 2.35), (a, y - 4.0, b, y - 3.65), (a, 2.0, a + 0.35, y - 3.65), (b - 0.35, 2.0, b, y - 3.65)):
            m.box(T, q[0], q[1], z0 - 0.22, q[2], q[3], z0 + 0.1, M.coat(tuple(int(min(255, v * 1.18 + 8)) for v in front), 0.6), name="desk_moulding")
    cab(m, -7.12, 7.12, y - 2.9, y - 2.1, z0 - 0.12, z1 + 0.1, 1.42, L, name="desk_stripe")
    cab(m, -7.5, 7.5, y - 1.0, y, tz[0], tz[1], 1.6, M.flat(tuple(int(v * 0.8) for v in top), 0.04) if topmat is None else topmat, top=topmat or M.flat(top, 0.05), name="desk_top", bottom=True)
    # the clerk's side: drawers and a gap for their knees
    m.box(T, -4.0, 1.2, z1 - 0.1, 1.2, y - 1.6, z1 + 0.12, M.void, name="knee_hole")
    for i in range(3):
        a = 2.0 + i * 2.9
        m.box(T, 1.9, a, z1 - 0.1, 6.0, a + 2.6, z1 + 0.25, F_, name="drawer")
        m.box(T, 3.2, a + 1.6, z1 + 0.2, 4.7, a + 1.95, z1 + 0.6, M.chrome, name="drawer_handle")


def board(m, text, fg, bg, edge, y0=21.0, y1=30.0, x=8.5, z0=5.75, z1=6.75, size=None, posts=((-6.75, 7.4), (6.75, 7.4)), py0=0.0, py1=31.0, lamps=True, sub=None, bold=True, art=None, art2=None, dy=0.0):
    """A sign on two posts, with lamps over it: rounded corners, a frame, lettering on both sides."""
    for px, pz in posts:
        pole(m, px, pz, py0, py1, 0.62, GALV, 8, "post", "signpost")
        turn(m, px, pz, [(py1, 0.72), (py1 + 0.35, 0.5), (py1 + 0.6, 0.05)], 8, GALV, "post_cap")
        for yy in (y0 + 1.6, y1 - 1.6):
            m.box(T, px - 0.9, yy - 0.4, z1 - 0.1, px + 0.9, yy + 0.4, pz + 0.75, M.iron, name="clamp")
    r = 1.0
    zm = (z0 + z1) / 2
    edge_m, bg_m = M.flat(edge, 0.04), M.flat(bg, 0.03, edged=False)
    ring = [(-x + r, y0), (x - r, y0), (x, y0 + r), (x, y1 - r), (x - r, y1), (-x + r, y1), (-x, y1 - r), (-x, y0 + r)]
    k = 0.55
    inner = [(-x + r + k * 0.5, y0 + k), (x - r - k * 0.5, y0 + k), (x - k, y0 + r + k * 0.5), (x - k, y1 - r - k * 0.5), (x - r - k * 0.5, y1 - k), (-x + r + k * 0.5, y1 - k), (-x + k, y1 - r - k * 0.5), (-x + k, y0 + r + k * 0.5)]
    for d, z in ((-1, z0), (1, z1)):
        def paintwork(F, rgba, d=d):
            bg_m(F, rgba)
            a = np.abs(F.x)
            inside = (a < x - k) & (F.y > y0 + k) & (F.y < y1 - k) & (a + np.abs(F.y - (y0 + y1) / 2) < x + (y1 - y0) / 2 - r - k * 0.6)
            t = np.zeros(rgba.shape)
            edge_m(F, t)
            rgba[~inside] = t[~inside]
            rgba[..., 3] = 255
        m.panel(T, [(a, b, z) for a, b in ring], paintwork, out=(0, 0, d), along=(1, 0, 0), name="sign", grow=0.0)
        pic = art if d < 0 else (art2 or art)
        s = M.Sheet("xy", -x, y0, x, y1)
        s.read, s.about = True, 0.0
        if pic is not None:
            pic(s)
        elif d < 0 or art2 is None:
            yy = (y0 + y1) / 2 + dy
            k2 = size or min((2 * x - 3.0) / M.text_width(text, bold), (y1 - y0 - (3.6 if sub is None else 5.2)) / 7)
            if d > 0 and posts:  # behind, it has to fit between the posts
                k2 = min(k2, 2 * (posts[1][0] - 1.1) / M.text_width(text, bold))
            if k2 >= 0.249:
                s.text(0.0, yy + (0.9 if sub else 0.0), text, fg, k2, bold=bold)
            if sub:
                s.text(0.0, y0 + 1.9, sub, fg, 0.25)
        m.panel(T, [(-x + 1, y0 + 0.7, z + d * 0.04), (x - 1, y0 + 0.7, z + d * 0.04), (x - 1, y1 - 0.7, z + d * 0.04), (-x + 1, y1 - 0.7, z + d * 0.04)], M.decal(s), out=(0, 0, d), along=(1, 0, 0), name="signwriting", ao=0.3)
    for (a, b), (c, e) in zip(ring, ring[1:] + ring[:1]):
        m.panel(T, [(a, b, z0), (c, e, z0), (c, e, z1), (a, b, z1)], edge_m, out=((a + c) / 2, (b + e) / 2 - (y0 + y1) / 2, 0), name="sign_edge", grow=0.0)
    if lamps:
        for lx in (-4.5, 4.5):
            m.rod(T, (lx, y1 - 0.1, zm), (lx, y1 + 1.0, zm - 0.6), 0.22, M.black, "sign_lamp_arm")
            m.rod(T, (lx, y1 + 1.0, zm - 0.6), (lx, y1 + 0.9, z0 - 1.6), 0.22, M.black, "sign_lamp_arm")
            with m.placed((-38, 0, 0), (lx, y1 + 0.8, z0 - 1.8)):
                turn(m, lx, z0 - 1.8, [(y1 - 0.1, 0.95), (y1 + 0.9, 0.45), (y1 + 1.2, 0.05)], 8, M.black, "sign_lamp")
                P.roundel(m, "lights", (lx, y1 - 0.05, z0 - 1.8), 1, -1, 0.8, M.flat((255, 240, 200), 0.0, edged=False), "sign_lamp_bulb")


# ---------------------------------------------------------------- things that lie about a workshop

def tyre(m, c, ax, r, half, metal=(176, 180, 187), n=16, spokes=5):
    """A loose wheel with its tyre, its axle along `ax`."""
    i, j = [k for k in range(3) if k != ax]

    def side(F, rgba):
        d, e = F.P[..., i] - c[i], F.P[..., j] - c[j]
        q, t = np.hypot(d, e), np.arctan2(e, d)
        M.rubber(F, rgba)
        rgba[np.abs(q - r * 0.84) < 0.13, :3] = (52, 52, 56)
        rim = q < r * 0.66
        s = np.abs(np.sin(t * spokes / 2))
        rgba[rim, :3] = (34, 35, 39)
        on = rim & ((s < 0.42) | (q > r * 0.55) | (q < r * 0.2))
        rgba[on, :3] = np.array(metal) * (1.12 - 0.25 * (q / r))[..., None][on]
        rgba[q < r * 0.1, :3] = (60, 62, 68)
    m.ring(T, c, 0, r, half, n, M.rubber, ax, "tyre", "tyre%s%.1f%.1f" % (ax, r, half), only=["up"])
    for d in (-1, 1):
        p = list(c)
        p[ax] += d * half
        P.roundel(m, T, tuple(p), ax, d, r, side, "tyre_side")


def vice(m, x, y, z, c=(52, 92, 160)):
    """A bench vice, its jaws to the front."""
    B = M.coat(c, 0.7)
    turn(m, x, z, [(y, 1.7), (y + 0.4, 1.7), (y + 0.9, 1.1)], 10, B, "vice_base")
    m.box(T, x - 1.1, y + 0.8, z - 1.4, x + 1.1, y + 2.0, z + 1.6, B, name="vice_body")
    m.box(T, x - 1.5, y + 1.6, z - 1.0, x + 1.5, y + 3.0, z - 0.2, B, name="vice_jaw")
    m.box(T, x - 1.5, y + 1.6, z - 2.6, x + 1.5, y + 3.0, z - 1.8, B, name="vice_jaw")
    m.box(T, x - 1.5, y + 2.2, z - 1.8, x + 1.5, y + 3.05, z - 1.65, M.steel, name="vice_plate")
    m.box(T, x - 1.5, y + 2.2, z - 1.15, x + 1.5, y + 3.05, z - 1.0, M.steel, name="vice_plate")
    m.box(T, x - 0.6, y + 1.1, z - 2.8, x + 0.6, y + 1.7, z - 1.0, M.steel, name="vice_slide")
    P.tube(m, T, (x, y + 1.4, z - 3.4), (x, y + 1.4, z - 2.6), 0.35, M.chrome, 8, "vice_screw")
    m.rod(T, (x - 1.3, y + 1.0, z - 3.2), (x + 1.3, y + 1.8, z - 3.2), 0.2, M.chrome, "vice_bar")


def wrench(m, x, y, z, L=4.0, turn_=0.0, r=0.42, rot=None, mat=None):
    """A combination spanner: lying down, or `rot` to hang it."""
    mat = mat or M.chrome
    with m.placed(rot or (0, turn_, 0), (x, y, z)):
        m.box(T, x - 0.32, y, z - L / 2 + 0.5, x + 0.32, y + 0.3, z + L / 2 - 0.5, mat, name="wrench")
        m.box(T, x - 0.75, y, z + L / 2 - 0.8, x + 0.75, y + 0.36, z + L / 2, mat, name="wrench_ring")
        for d in (-1, 1):
            m.box(T, *sorted((x + d * 0.35, x + d * 0.85))[:1], y, z - L / 2 - 0.4, max(x + d * 0.35, x + d * 0.85), y + 0.36, z - L / 2 + 0.7, mat, name="wrench_jaw")


def toolbox(m, x, y, z, w=5.0, d=2.8, h=2.6, c=(196, 34, 34), turn_=0.0):
    R = M.coat(c, 0.7)
    with m.placed((0, turn_, 0), (x, y, z)):
        m.box(T, x - w / 2, y, z - d / 2, x + w / 2, y + h * 0.62, z + d / 2, R, name="toolbox")
        pr = lambda q: (q, [(d / 2, y + h * 0.62), (d / 2 - 0.1, y + h * 0.8), (d / 2 - 0.8, y + h), (0, y + h)])
        for s in (-1, 1):
            m.panel(T, [(x - w / 2, y + h * 0.62, z + s * d / 2), (x + w / 2, y + h * 0.62, z + s * d / 2), (x + w / 2, y + h, z + s * (d / 2 - 0.8)), (x - w / 2, y + h, z + s * (d / 2 - 0.8))], R, out=(0, 0.5, s), along=(1, 0, 0), name="toolbox_lid", grow=0.0)
            m.panel(T, [(x + s * w / 2, y + h * 0.62, z - d / 2), (x + s * w / 2, y + h * 0.62, z + d / 2), (x + s * w / 2, y + h, z + d / 2 - 0.8), (x + s * w / 2, y + h, z - d / 2 + 0.8)], R, out=(s, 0, 0), name="toolbox_lid", grow=0.0)
            m.box(T, x + s * w * 0.3 - 0.35, y + h * 0.4, z - d / 2 - 0.2, x + s * w * 0.3 + 0.35, y + h * 0.78, z - d / 2 + 0.1, M.chrome, name="toolbox_latch")
            m.rod(T, (x + s * w * 0.28, y + h - 0.1, z), (x + s * w * 0.28, y + h + 0.6, z), 0.22, M.black, "toolbox_handle")
        m.panel(T, [(x - w / 2, y + h, z - d / 2 + 0.8), (x + w / 2, y + h, z - d / 2 + 0.8), (x + w / 2, y + h, z + d / 2 - 0.8), (x - w / 2, y + h, z + d / 2 - 0.8)], R, out=(0, 1, 0), name="toolbox_top", grow=0.0)
        m.rod(T, (x - w * 0.3, y + h + 0.6, z), (x + w * 0.3, y + h + 0.6, z), 0.3, M.black, "toolbox_handle")


def oil_can(m, x, y, z, c=(238, 178, 30)):
    m.box(T, x - 1.2, y, z - 0.8, x + 1.2, y + 2.6, z + 0.8, M.on(M.coat(c, 0.7)), name="oil_can")
    face(m, x - 0.9, x + 0.9, y + 0.5, y + 1.9, z - 0.83, oil_mark, name="oil_label")
    m.box(T, x - 1.0, y + 2.6, z - 0.6, x + 0.1, y + 3.0, z + 0.6, M.coat(c, 0.7), name="oil_can_top")
    P.tube(m, T, (x + 0.7, y + 2.5, z), (x + 0.7, y + 3.3, z), 0.4, M.black, 8, "oil_cap")


def oil_mark(F, rgba):
    rgba[..., :3] = (178, 30, 30)
    x, y = F.a - F.w / 2, F.b
    rgba[(np.hypot(x, y - 0.85) < 0.42) | ((np.abs(x) < (y - 0.1) * 0.55) & (y < 0.9)), :3] = (250, 250, 248)


def volts(F, rgba):
    """Plus, a bolt, minus."""
    rgba[..., :3] = (240, 190, 40)
    x, y = F.a - F.w / 2, F.b - F.h / 2
    k = (np.abs(x - 0.95) < 0.36) & (np.abs(y) < 0.13) | (np.abs(x + 0.95) < 0.36) & (np.abs(y) < 0.13) | (np.abs(x + 0.95) < 0.13) & (np.abs(y) < 0.36)
    rgba[k | (np.abs(x + y * 0.5) < 0.18), :3] = (30, 30, 32)


def battery(m, x, y, z, w=3.6, d=2.2, h=2.4):
    m.box(T, x - w / 2, y, z - d / 2, x + w / 2, y + h, z + d / 2, M.black, name="battery")
    m.box(T, x - w / 2 - 0.1, y + h - 0.5, z - d / 2 - 0.1, x + w / 2 + 0.1, y + h, z + d / 2 + 0.1, M.plastic, name="battery_lid")
    face(m, x - w / 2 + 0.4, x + w / 2 - 0.4, y + 0.4, y + h - 0.8, z - d / 2 - 0.04, volts, name="battery_label")
    for s, c in ((-1, (206, 34, 34)), (1, (40, 90, 190))):
        P.tube(m, T, (x + s * w * 0.32, y + h, z), (x + s * w * 0.32, y + h + 0.6, z), 0.38, M.flat(c, 0.03), 8, "battery_post")


def plan(c=(34, 84, 160)):
    """A blueprint with a car drawn on it."""
    def f(F, rgba):
        i, j = F.a / F.w, F.b / F.h
        rgba[..., :3] = c
        rgba[(np.mod(F.a, 1.0) < 0.26) | (np.mod(F.b, 1.0) < 0.26), :3] = np.array(c) * 1.18
        body = (np.abs(j - 0.6) < 0.13) & (i > 0.12) & (i < 0.88)
        roof = (np.abs(j - 0.4) < 0.09) & (i > 0.3) & (i < 0.7)
        inner = ((np.abs(j - 0.6) < 0.07) & (i > 0.17) & (i < 0.83)) | ((np.abs(j - 0.42) < 0.06) & (i > 0.35) & (i < 0.65))
        rgba[(body | roof) & ~inner, :3] = (226, 236, 250)
        for a in (0.29, 0.71):
            rgba[np.hypot((i - a) * F.w, (j - 0.74) * F.h) < 0.55, :3] = (226, 236, 250)
    return f
