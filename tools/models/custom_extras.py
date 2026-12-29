"""Custom cars' finishing touches: exhaust tips and underglow.

Tips slip over the end of a tailpipe: zero is that end, and they're built pointing back; "up" is the same one stood on end,
for stacks. Where they go depends on the exhaust, so frames.json lists places for each: see `places`.

Underglow is made for each frame. What shines is on the "glow" bone, in white: the game gives it its color."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from custom_front import CARBON
from custom_mech import heights, low, side_run, stack_at, tail_y, zoomies

SOOT = M.flat((26, 25, 25), 0.10, edged=False)
RIM = M.brushed((206, 209, 216))


def places(f):
    """{exhaust: [(way it points, x, y, z)]}: the ends of its pipes. The same sums as custom_mech.py's exhausts."""
    from custom_rigs import stack_ends
    from custom_rods import pipe_ends
    s = f.size
    if f.rear_engine:
        back = lambda x, sides: [("back", q * 4.8, heights(f) + 0.4, f.tail + 2.0) for q in sides]
    else:
        back = lambda x, sides: [("back", q * x, tail_y(f), f.tail + 1.7) for q in sides]
    return {
        "exhaust_stock": back(4.8, (1,)), "exhaust_straight": back(4.8, (1,)), "exhaust_dual": back(4.8, (-1, 1)), "exhaust_x_pipe": back(4.8, (-1, 1)), "exhaust_titanium": back(3.4, (-1, 1)),
        "exhaust_side": [("back", q * (s.W + 0.3), low(f) + 0.3, side_run(f)[1] + 2.2) for q in (-1, 1)],
        "exhaust_stacks": [("up", q * stack_at(f)[0], s.roof + 5.0, stack_at(f)[1]) for q in (-1, 1)],
        "exhaust_zoomies": [("up", q * e[0], e[1], e[2]) for _, _, e in list(zoomies(f))[1::2] for q in (-1, 1)]} | stack_ends(f) | pipe_ends(f)


# ---------------------------------------------------------------- exhaust tips

def sleeve(m, prof, mat, n=12, c=(0.0, 0.0), end=None, square=2.0, wall=0.2, inner=None, deep=1.4, rim=None, bone="trim", name="tip", start=0.0):
    """A pipe's end: prof is [(z, half its width, half its height)]. `end(x, y)` moves its last ring's z (to cut it on a slant),
    and `square` is 2 for round up to 8 for boxy."""
    ts = [2 * math.pi * i / n + math.radians(start) for i in range(n)]

    def ring(z, a, b, slant=False):
        out = []
        for t in ts:
            u, v = math.cos(t), math.sin(t)
            k = (abs(u) ** square + abs(v) ** square) ** (-1 / square)
            x, y = u * k * a, v * k * b
            out.append((c[0] + x, c[1] + y, z + (end(x, y) if slant and end else 0)))
        return out
    last = len(prof) - 1
    rings = [ring(*p, slant=i == last) for i, p in enumerate(prof)]
    z, a, b = prof[-1]
    lip = ring(z, a - wall, b - wall, True)
    deep = min(deep, z - prof[0][0] - 0.1)
    a, b = (float(np.interp(z - deep, [p[0] for p in prof], [p[k] for p in prof])) for k in (1, 2))  # as wide as it is there
    hole = ring(z - deep, min(a, prof[-1][1]) - wall - 0.06, min(b, prof[-1][2]) - wall - 0.06)
    for i in range(n):
        j = (i + 1) % n
        t = ts[i] + math.pi / n
        d = (math.cos(t), math.sin(t), 0)
        for p, q in zip(rings, rings[1:]):
            m.surface(bone, [p[i], p[j], q[j], q[i]], mat, out=d, name=name, tol=0.3)
        m.surface(bone, [rings[-1][i], rings[-1][j], lip[j], lip[i]], rim or RIM, out=(0, 0, 1), name=name, tol=0.3)
        m.surface(bone, [lip[i], lip[j], hole[j], hole[i]], inner or SOOT, out=(-d[0], -d[1], 0), name=name, tol=0.3)
    m.panel("trim", hole, M.void, out=(0, 0, 1), name=name)


def clamp(m, r=1.5, z=-1.0, c=(0.0, 0.0)):
    m.ring("trim", (c[0], c[1], z), r - 0.12, r + 0.14, 0.3, 10, M.steel, 2, "clamp", "tipclamp%s" % r)
    m.box("trim", c[0] - 0.3, c[1] - r - 0.7, z - 0.28, c[0] + 0.3, c[1] - r, z + 0.28, M.steel, name="clamp")


def tips_chrome(m):
    """Polished, with a rolled edge."""
    sleeve(m, [(-1.6, 1.36, 1.36), (0.6, 1.42, 1.42), (2.0, 1.6, 1.6)], M.chrome, wall=0.3)
    m.ring("trim", (0, 0, 1.9), 1.5, 1.78, 0.2, 12, M.chrome, 2, "tip_edge", "tipedge")


def tips_slash(m):
    """Cut on a slant."""
    sleeve(m, [(-1.6, 1.36, 1.36), (0.0, 1.5, 1.5), (2.2, 1.5, 1.5)], M.brushed((198, 201, 208)), end=lambda x, y: y * 0.75, deep=2.6, wall=0.24)
    clamp(m)


def tips_twin(m):
    """Two out of every pipe."""
    m.box("trim", -2.1, -1.36, -1.7, 2.1, 1.36, 0.2, M.brushed((190, 193, 200)), name="tip_box")
    for q in (-1, 1):
        sleeve(m, [(0.1, 1.02, 1.02), (2.2, 1.12, 1.12)], M.chrome, c=(q * 1.2, 0), wall=0.22, n=10)


def tips_shotgun(m):
    """One over the other."""
    m.box("trim", -1.36, -2.0, -1.7, 1.36, 2.0, 0.2, M.flat((62, 64, 70), 0.06), name="tip_box")
    for q in (-1, 1):
        sleeve(m, [(0.1, 1.0, 1.0), (2.6, 1.0, 1.0)], M.flat((78, 80, 86), 0.06), c=(0, q * 1.08), wall=0.2, n=10, end=lambda x, y, q=q: 0.35 * q)


def burnt(F, rgba):
    """Titanium that's been hot: straw, purple and blue toward the end."""
    M.brushed((192, 188, 184), 0.07)(F, rgba)
    stops = [(-1.6, (196, 192, 188)), (0.0, (206, 178, 118)), (0.8, (178, 104, 120)), (1.5, (104, 78, 178)), (2.2, (60, 126, 206)), (3.0, (120, 190, 214))]
    z = [a for a, _ in stops]
    c = np.stack([np.interp(F.z, z, [k[i] for _, k in stops]) for i in range(3)], -1)
    rgba[..., :3] = rgba[..., :3] / 190.0 * c


def tips_titanium(m):
    """Burnt blue at the end."""
    sleeve(m, [(-1.6, 1.38, 1.38), (0.2, 1.46, 1.46), (2.9, 1.62, 1.62)], burnt, rim=M.flat((72, 128, 206), 0.05), wall=0.16)
    for i in range(6):  # a weld bead
        t = math.radians(i * 60)
        m.box("trim", 1.46 * math.cos(t) - 0.16, 1.46 * math.sin(t) - 0.16, 0.0, 1.46 * math.cos(t) + 0.16, 1.46 * math.sin(t) + 0.16, 0.34, M.flat((206, 122, 60), 0.05), name="weld", share="weld")


def tips_carbon(m):
    """A carbon sleeve over polished steel."""
    sleeve(m, [(-1.2, 1.56, 1.56), (2.2, 1.56, 1.56)], CARBON, wall=0.2, rim=M.black)
    sleeve(m, [(-1.7, 1.36, 1.36), (2.7, 1.24, 1.24)], M.chrome, wall=0.2)


def tips_square(m):
    """Wide, flat and boxed in, as if part of the bumper."""
    sleeve(m, [(-1.6, 1.4, 1.38), (0.2, 2.3, 1.3), (2.3, 2.6, 1.3)], RIM, square=6.0, n=12, start=15.0, wall=0.3, inner=M.dark, end=lambda x, y: y * 0.3)
    m.box("trim", -2.2, -0.12, 1.2, 2.2, 0.12, 1.5, M.black, name="tip_bar")


def tips_fishtail(m):
    """Spread out flat like a fish's."""
    chrome = M.on(M.chrome, lambda F, c: c.__setitem__((np.mod(F.x + 0.2, 0.9) < 0.18) & (F.z > 0.8) & (np.abs(F.n[1]) > 0.6), (120, 124, 134, 255)))
    sleeve(m, [(-1.6, 1.36, 1.36), (0.4, 1.7, 1.2), (3.0, 3.1, 0.8)], chrome, square=3.0, n=12, start=15.0, wall=0.24, end=lambda x, y: 0.9 - 0.12 * x * x)


def tips_megaphone(m):
    """A long cone, open wide."""
    sleeve(m, [(-1.6, 1.36, 1.36), (0.0, 1.38, 1.38), (4.0, 2.2, 2.2)], M.brushed((214, 176, 92), 0.05), wall=0.18, deep=3.4, rim=M.gold)
    m.ring("trim", (0, 0, 3.95), 2.1, 2.34, 0.16, 12, M.gold, 2, "tip_edge", "megaedge")
    clamp(m)


def tips_cannon(m):
    """The size of a drainpipe. It adds nothing but noise."""
    m.ring("trim", (0, 0, -1.4), 0.6, 2.2, 0.2, 12, M.brushed((180, 183, 190)), 2, "tip_can", "canback")
    sleeve(m, [(-1.4, 2.2, 2.2), (2.6, 2.2, 2.2), (3.2, 2.0, 2.0)], M.brushed((206, 209, 216)), wall=0.3, deep=2.0, n=14)
    for z in (-0.9, 2.2):
        m.ring("trim", (0, 0, z), 2.12, 2.32, 0.16, 14, M.chrome, 2, "can_band", "canband")
    m.box("trim", -1.1, 1.95, -0.2, 1.1, 2.35, 1.3, M.flat((206, 36, 32), 0.04), name="can_badge")


HOT = M.lens((255, 128, 34), core=(255, 226, 150), rim=False)


def tips_flame(m):
    """Black pipe with a spark plug in it. Lift off at high revs and stand clear."""
    sleeve(m, [(-1.7, 1.4, 1.4), (1.2, 1.52, 1.52), (2.8, 1.8, 1.8)], M.flat((42, 42, 46), 0.08), wall=0.22, rim=M.flat((214, 96, 34), 0.10), inner=M.flat((120, 48, 24), 0.18, edged=False), deep=2.0)
    P.roundel(m, "lights", (0, 0, 1.0), 2, 1, 1.05, HOT, "tip_glow")
    P.tube(m, "trim", (0, 1.4, 0.4), (0, 2.5, 0.4), 0.3, M.flat((238, 238, 232), 0.03), 6, "spark_plug", "tipplug")
    P.tube(m, "trim", (0, 2.4, 0.4), (0, 2.9, 0.4), 0.2, M.steel, 6, "spark_plug", "tipplug2")
    m.rod("trim", (0, 2.8, 0.4), (0, 2.0, -1.5), 0.16, M.flat((216, 40, 34), 0.04), "spark_wire")
    m.box("trim", -0.55, 1.3, -1.7, 0.55, 2.1, -1.0, M.flat((216, 40, 34), 0.04), name="spark_coil")


def tips_dragon(m):
    """A brass dragon's head. It breathes fire when you lift off."""
    brass, dark = M.brushed((204, 158, 70), 0.08), M.brushed((150, 108, 48), 0.10)
    sleeve(m, [(-1.6, 1.36, 1.36), (0.4, 1.6, 1.5)], brass, wall=0.3, n=10)
    scales = M.on(brass, M.dots((142, 102, 44), [((i + 0.5 * (j % 2) + 0.25) / 4, (j + 0.5) / 4) for i in range(4) for j in range(4)], 0.22))
    m.box("trim", -1.7, 0.1, 0.2, 1.7, 1.9, 2.4, scales, name="dragon_head")
    m.box("trim", -1.2, 0.3, 2.2, 1.2, 1.4, 5.0, scales, rot=(-4, 0, 0), name="dragon_snout")
    m.box("trim", -1.1, -1.7, 0.6, 1.1, -1.0, 4.4, dark, rot=(14, 0, 0), name="dragon_jaw")
    P.roundel(m, "lights", (0, -0.2, 0.9), 2, 1, 0.9, HOT, "tip_glow")
    m.box("trim", -1.3, -1.4, 0.2, 1.3, 0.6, 0.7, M.void, name="dragon_throat")
    for q in (-1, 1):
        m.box("lights", q * 1.5 - 0.35, 1.15, 1.5, q * 1.5 + 0.35, 1.65, 2.1, M.lens((255, 60, 30), core=(255, 220, 120), rim=False), name="dragon_eye")
        m.box("trim", q * 0.7 - 0.25, 1.3, 4.3, q * 0.7 + 0.25, 1.7, 4.9, dark, name="dragon_nostril")
        m.rod("trim", (q * 1.1, 1.7, 0.9), (q * 1.9, 3.0, -0.9), 0.3, dark, "dragon_horn")
        m.rod("trim", (q * 1.9, 3.0, -0.9), (q * 1.8, 3.6, -2.2), 0.18, dark, "dragon_horn")
        m.panel("trim", [(q * 1.6, 1.4, 0.5), (q * 1.6, -0.8, 0.5), (q * 3.0, 0.9, -1.6)], brass, out=(q, 0, 0.4), back=dark, name="dragon_frill")
        for z in (3.0, 3.8, 4.6):
            m.box("trim", q * 0.95 - 0.14, -0.25, z - 0.14, q * 0.95 + 0.14, 0.4, z + 0.14, M.flat((240, 236, 222), 0.03), name="dragon_tooth", share="tooth")
            if z < 4.4:
                m.box("trim", q * 0.85 - 0.14, -1.5, z - 0.5, q * 0.85 + 0.14, -0.8, z - 0.22, M.flat((240, 236, 222), 0.03), name="dragon_tooth", share="tooth2")
    m.box("trim", -0.15, 1.8, 0.0, 0.15, 2.8, 2.0, dark, rot=(14, 0, 0), name="dragon_crest")


# ---------------------------------------------------------------- underglow

WHITE = M.flat((255, 255, 255), 0.0, edged=False)


def dotted(F, rgba):
    """A strip of diodes."""
    along = F.a if F.w >= F.h else F.b
    k = np.mod(along, 1.0)
    rgba[..., :3] = np.where((np.abs(k - 0.5) < 0.3)[..., None], 255, 150)


def under(f, x, z, up=0.0):
    """A place under the edge of the body: the sill's height there, `up` from it, wherever the body's bent to."""
    m, at = (f.front, f.cowl) if z < f.cowl else (f.cabin, f.cowl) if z < f.bulk else (f.rear, f.bulk)
    p = np.array([[x, f.size.sill, z - at]], float)
    x, y, z = (p if m.bend is None else m.bend(p))[0] + [0, 0, at]
    return np.array([x, y + up, z])


def runs(f):
    """Where the lights go, each from one point to another: along both sills, and across the nose and the tail."""
    s = f.size
    a, b = f.cowl - f.front.axle + f.front.R + 1.0, f.bulk + (1.0 if f.single else f.rear.axle - f.rear.R - 1.0)
    x = s.W - 1.9
    out = []
    n = max(1, round((b - a) / 13))
    for q in (-1, 1):
        zs = [a + (b - a) * i / n for i in range(n + 1)]
        out += [(under(f, q * x, u, -0.45), under(f, q * x, v, -0.45)) for u, v in zip(zs, zs[1:])]
    for z, w in ((f.nose + 1.8, s.W * 0.66), (f.tail - 1.8, s.W * 0.66)):
        out.append((under(f, -w, z, -0.45), under(f, w, z, -0.45)))
    return out


def tubes(m, f):
    """Glass tubes, in clips, with a transformer."""
    for a, b in runs(f):
        d = (b - a) / np.linalg.norm(b - a)
        m.rod("glow", a + d * 0.5, b - d * 0.5, 0.3, WHITE, "tube", square=False)
        for p in (a, b - d * 0.7):
            m.rod("trim", p, p + d * 0.7, 0.4, M.black, "tube_end")
        k = max(1, round(np.linalg.norm(b - a) / 7))
        for i in range(k):
            c = a + (b - a) * (i + 0.5) / k
            m.box("trim", c[0] - 0.42, c[1] - 0.1, c[2] - 0.42, c[0] + 0.42, c[1] + 0.8, c[2] + 0.42, M.steel, name="tube_clip", share="tubeclip")
    boxed(m, f)


def boxed(m, f, c=(206, 40, 36)):
    """What it runs off, on the frame."""
    x, y, z = f.size.W * 0.5, f.size.rail - 0.6, f.cowl + 5.0
    m.box("trim", x - 1.6, y - 0.9, z - 1.4, x + 1.6, y + 0.6, z + 1.4, M.flat((52, 54, 60), 0.06), name="transformer")
    m.box("trim", x - 1.0, y - 1.0, z - 0.9, x + 1.0, y - 0.8, z + 0.3, M.flat(c, 0.04), name="transformer_label")


def strips(m, f):
    """Diodes in an aluminium channel."""
    for a, b in runs(f):
        d = (b - a) / np.linalg.norm(b - a)
        side = np.array([d[2], 0, -d[0]])
        m.rod("trim", a + (0, 0.25, 0), b + (0, 0.25, 0), (0.28, 0.55), M.brushed((180, 183, 190)), "strip")
        # what shines faces down, and a sliver of it out
        w = 0.42
        for off, up in ((side * w, 0.0), (-side * w, 0.0)):
            m.panel("glow", [a + off + (0, -0.08, 0), b + off + (0, -0.08, 0), b + off + (0, 0.22, 0), a + off + (0, 0.22, 0)], dotted, out=off, name="diodes", ao=0, shades=False)
        m.panel("glow", [a + side * w + (0, -0.08, 0), b + side * w + (0, -0.08, 0), b - side * w + (0, -0.08, 0), a - side * w + (0, -0.08, 0)], dotted, out=(0, -1, 0), name="diodes", ao=0, shades=False)
    boxed(m, f, (50, 120, 206))


def underglow_neon(m, f):
    """Neon: steady."""
    tubes(m, f)


def underglow_pulse(m, f):
    tubes(m, f)


def underglow_chase(m, f):
    strips(m, f)


def underglow_rainbow(m, f):
    strips(m, f)


def underglow_rev(m, f):
    strips(m, f)


PARTS = {k: ("way", v) for k, v in dict(globals()).items() if k.startswith("tips_") and callable(v)}
PARTS |= {k: ("frame", v) for k, v in dict(globals()).items() if k.startswith("underglow_") and callable(v)}
