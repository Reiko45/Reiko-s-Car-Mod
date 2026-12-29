"""Custom cars' sound: speakers, subwoofers and amplifiers, and what quiets an engine (or doesn't).

Subwoofers are made for each size of car, about the front edge of their foot in the trunk, and face back. Their cones are on the `tip_`
bones, which com.reiko.cars.custom.Leaves moves with the music; the rest of one goes up out of the trunk in one piece. A speaker wall
lies on its back in there, facing up, and stands on its back edge. What lights up is on the "glow" bone: in white if it can be dyed.

Mufflers are made about their middle, pointing back; "up" is the same one stood on end, for stacks. See `mufflers`."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from custom_front import CARBON
from custom_mech import heights, low, side_run, stack_at, tail_y
from kit import noise

WHITE = M.flat((255, 255, 255), 0.0, edged=False)
FELT = M.flat((52, 53, 58), 0.16, edged=False)
PLY = M.wood((176, 138, 92))
STEEL = M.brushed((188, 191, 198))
WALL = {False: (9.4, 3.2), True: (13.0, 4.0)}  # how long the speaker wall is, lying down, and how thick

# half its width, how tall it is and how deep, in each size of car
BOX = {"n": (5.9, 4.0, 4.0), "c": (5.7, 4.0, 4.0), "k": (5.6, 4.0, 4.0), "m": (7.3, 4.2, 4.2), "s": (7.4, 4.0, 4.0), "l": (8.8, 6.0, 5.0), "h": (10.4, 7.6, 6.0), "b": (10.8, 7.6, 6.0)}


# ---------------------------------------------------------------- drivers

def driver(cap=(26, 27, 30), cone=(58, 60, 66), rim=(150, 153, 160), part="all"):
    """A speaker's face: its basket's rim, the rubber round the cone, the cone, and the cap in the middle."""
    def f(F, rgba):
        c = np.array(F.cube.pivot_mid)
        d = np.linalg.norm(F.P - c, axis=-1) / F.cube.r_out
        y = (F.y - c[1]) / F.cube.r_out
        k = 1 + 0.03 * (noise(F.P, 1.2, 5) - 0.5)
        if part == "basket":
            rgba[..., :3] = np.where((d > 0.86)[..., None], np.array(rim, float) * (1 + 0.22 * y)[..., None], np.array([30, 30, 33.0]) * (1.3 - 0.5 * np.abs(d - 0.8) / 0.2)[..., None])
        else:
            # (hollow: lit from above, so its lower half catches the light)
            rgba[..., :3] = np.array(cone, float) * (0.55 + 0.45 * d - 0.35 * y)[..., None] * k[..., None]
            ring = np.abs(d - 0.93) < 0.09
            rgba[ring, :3] = np.array([92, 94, 100.0]) * (1 + 0.3 * y[ring])[..., None]
            m = d < 0.40
            rgba[m, :3] = np.array(cap, float) * (1.25 + 0.9 * y[m])[..., None]
    return f


def disc(m, bone, c, r, mat, name, share=None, ax=2, sign=1):
    cube = P.roundel(m, bone, c, ax, sign, r, mat, name, share)
    cube.r_out = r
    return cube


def sub(m, x, y, z, r, cap=(26, 27, 30), cone=(58, 60, 66), rim=(150, 153, 160)):
    """One in the back of a box, that moves."""
    disc(m, "trim", (x, y, z + 0.10), r + 0.22, driver(rim=rim, part="basket"), "speaker_basket", "basket%s%s" % (r, rim))
    disc(m, "tip_trim", (x, y, z + 0.24), r * 0.86, driver(cap, cone), "cone", "cone%s%s%s" % (r, cap, cone))


def port(m, x, y, z, r):
    disc(m, "trim", (x, y, z + 0.10), r, driver(cone=(10, 10, 11), cap=(8, 8, 9), rim=(120, 122, 128), part="basket"), "port", "port%s" % r)
    P.roundel(m, "trim", (x, y, z + 0.13), 2, 1, r * 0.82, M.void, "port", "portin%s" % r)


def box(m, w, h, d, mat, front=None, corners=True, y0=0.0):
    m.box("trim", -w, y0, 0, w, h, d, {"*": mat, "south": front or mat}, name="speaker_box", split=15)
    if corners:
        for q in (-1, 1):
            for y in (y0, h):
                m.box("trim", q * (w - 0.45), y - 0.12 if y == y0 else y - 0.5, d - 0.5, q * (w + 0.12), y + 0.5 if y == y0 else y + 0.12, d + 0.14, M.chrome, name="corner", share="corner")


# ---------------------------------------------------------------- subwoofers

def sub_crate(m, s):
    """Plywood, a scrap of carpet, and a cone with a patch on it."""
    w, h, d = BOX[s.id]
    w *= 0.72
    m.box("trim", -w, 0, 0, w, h, d, {"*": M.on(PLY, M.dots((96, 92, 88), [(i / 6, j) for i in range(1, 6) for j in (0.08, 0.92)], 0.16)), "up": M.cloth((126, 74, 58), (110, 62, 50), 1.0)}, name="speaker_box", split=15)
    sub(m, -w * 0.18, h / 2, d, h * 0.40, cap=(120, 96, 60), cone=(96, 84, 68), rim=(110, 104, 98))
    m.box("trim", -w * 0.18 + 0.2, h * 0.62, d + 0.2, -w * 0.18 + 1.3, h * 0.62 + 0.4, d + 0.3, M.flat((196, 192, 180), 0.04), rot=(0, 0, 24), name="tape")
    m.box("trim", w * 0.62 - 0.7, h * 0.5 - 0.7, d, w * 0.62 + 0.7, h * 0.5 + 0.7, d + 0.14, M.flat((60, 58, 56), 0.05), name="terminals")
    m.rod("trim", (w * 0.62, h * 0.5, d + 0.2), (w * 0.9, 0.2, d + 0.5), 0.14, M.flat((190, 40, 36), 0.04), "wire")


def sub_single(m, s):
    w, h, d = BOX[s.id]
    w *= 0.62
    box(m, w, h, d, FELT)
    sub(m, 0, h / 2, d, h * 0.42)
    for q in (-1, 1):
        m.box("trim", q * w * 0.8 - 0.45, 0.4, d, q * w * 0.8 + 0.45, 1.2, d + 0.14, M.chrome, name="badge")


def sub_tube(m, s):
    """A fat tube on its side, facing back, strapped down."""
    w, h, d = BOX[s.id]
    r = h * 0.50
    for x in (-r * 1.25, r * 1.25):
        P.tube(m, "trim", (x, r + 0.1, 0), (x, r + 0.1, d), r, FELT, 12, "bass_tube", "tube%s" % r)
        m.ring("trim", (x, r + 0.1, d * 0.5), r, r + 0.12, 0.35, 12, STEEL, 2, "strap", "strap%s" % r)
        m.ring("trim", (x, r + 0.1, d - 0.1), r, r + 0.14, 0.3, 12, M.chrome, 2, "tube_rim", "rim%s" % r)
    sub(m, -r * 1.25, r + 0.1, d, r * 0.80)
    port(m, r * 1.25, r + 0.1, d, r * 0.62)
    m.box("trim", -r * 2.3, -0.05, 0.3, r * 2.3, 0.25, d - 0.3, M.black, name="tube_board")


def sub_twin(m, s):
    w, h, d = BOX[s.id]
    w *= 0.94
    box(m, w, h, d, FELT)
    for q in (-1, 1):
        sub(m, q * w * 0.46, h / 2, d, min(h * 0.41, w * 0.38), rim=(206, 209, 216))
    m.box("trim", -0.5, 0.5, d, 0.5, h - 0.5, d + 0.12, {"*": M.black, "south": M.on(M.black, M.slats((52, 54, 60), (14, 14, 16), 0.6, 0.25))}, name="vent")


def sub_ported(m, s):
    """One great big cone, and a slot beside it as tall as the box."""
    w, h, d = BOX[s.id]
    w *= 0.94
    box(m, w, h, d, M.flat((38, 39, 44), 0.04), M.brushed((92, 95, 104)))
    r = h * 0.46
    sub(m, -w * 0.30, h / 2, d, r, cap=(196, 40, 36), cone=(40, 41, 46), rim=(206, 209, 216))
    m.box("trim", w * 0.42, 0.5, d, w * 0.86, h - 0.5, d + 0.10, {"*": M.black, "south": M.void}, name="port")
    for y in (0.35, h - 0.35):
        m.box("trim", w * 0.38, y - 0.2, d, w * 0.90, y + 0.2, d + 0.3, M.chrome, name="port_trim")


def sub_quad(m, s):
    w, h, d = BOX[s.id]
    box(m, w, h, d, FELT)
    r = min(w * 0.225, h * 0.40)
    for i in range(4):
        sub(m, w * (-0.75 + 0.5 * i), h * 0.54, d, r, cap=(214, 170, 70), rim=(214, 170, 70))
    m.box("trim", -w * 0.92, 0.18, d, w * 0.92, 0.5, d + 0.2, M.gold, name="trim_strip", split=15)


def sub_glass(m, s):
    """See-through, with mirrors behind and light along every edge."""
    w, h, d = BOX[s.id]
    mirror = lambda F, rgba: rgba.__setitem__((..., slice(0, 3)), np.array([168, 180, 196.0]) * (0.8 + 0.35 * noise(F.P, 3.0, 9))[..., None])
    m.box("trim", -w, 0, 0, w, 0.4, d, M.black, name="speaker_box", split=15)
    m.box("trim", -w, 0.4, 0, w, h - 0.3, 0.25, {"*": M.black, "south": mirror}, name="mirror", split=15)
    glass = M.glass((150, 190, 214), 54, seal=0.0)
    m.panel("trim", [(-w, h - 0.15, 0), (w, h - 0.15, 0), (w, h - 0.15, d), (-w, h - 0.15, d)], glass, out=(0, 1, 0), name="glass")
    for q in (-1, 1):
        m.panel("trim", [(q * w, 0.4, 0), (q * w, 0.4, d), (q * w, h, d), (q * w, h, 0)], glass, out=(q, 0, 0), name="glass")
        x = q * w * 0.48
        P.tube(m, "trim", (x, h / 2, 0.9), (x, h / 2, d - 0.4), h * 0.24, STEEL, 10, "magnet", "magnet")
        sub(m, x, h / 2, d, h * 0.41, cap=(210, 214, 222), cone=(196, 200, 210), rim=(226, 229, 236))
        for z in (0.12, d - 0.05):
            m.rod("glow", (q * (w - 0.08), 0.4, z), (q * (w - 0.08), h, z), 0.17, WHITE, "light")
        m.rod("glow", (q * (w - 0.08), h - 0.08, 0.1), (q * (w - 0.08), h - 0.08, d), 0.17, WHITE, "light")
    m.panel("trim", [(-w, 0.4, d), (w, 0.4, d), (w, h, d), (-w, h, d)], M.glass((150, 190, 214), 40, seal=0.0), out=(0, 0, 1), name="glass")
    for y in (0.42, h - 0.08):
        m.rod("glow", (-w, y, d), (w, y, d), 0.17, WHITE, "light")
    m.box("glow", -0.4, 0.6, d - 0.1, 0.4, h - 0.4, d + 0.1, M.on(WHITE, M.slats((255, 255, 255), (120, 120, 120), 0.7, 0.25)), name="meter", ao=0)


def bubbles(F, rgba):
    """Colored light rising in a tube: red at the foot to violet at the top."""
    t = np.clip(F.y / 6.0, 0, 1)
    c = np.array([[255, 70, 50], [255, 170, 40], [255, 236, 90], [90, 236, 130], [70, 170, 255], [190, 90, 255]], float)
    i = np.clip(t * 5, 0, 4.999)
    k = (i % 1)[..., None]
    rgba[..., :3] = c[i.astype(int)] * (1 - k) + c[i.astype(int) + 1] * k
    rgba[noise(F.P, 0.5, 3) > 0.72, :3] = 255


def sub_jukebox(m, s):
    """Polished wood and chrome, with bubble tubes up the sides and over the top."""
    w, h, d = BOX[s.id]
    wood = M.wood((132, 62, 34))
    m.box("trim", -w, 0, 0, w, h, d - 0.5, wood, name="cabinet", split=15)
    m.box("trim", -w + 1.5, 0.3, d - 0.5, w - 1.5, h - 0.9, d, M.on(M.flat((72, 34, 24), 0.05), M.mesh((52, 26, 20), (120, 82, 46), 0.75)), name="grille_cloth", split=15)
    for q in (-1, 1):
        P.tube(m, "glow", (q * (w - 0.75), 0.3, d - 0.35), (q * (w - 0.75), h - 0.6, d - 0.35), 0.48, bubbles, 8, "bubble_tube", None)
        for y in (0.3, h - 0.7):
            m.box("trim", q * (w - 0.75) - 0.65, y - 0.3, d - 1.0, q * (w - 0.75) + 0.65, y + 0.25, d + 0.28, M.chrome, name="tube_end", share="tubeend")
        sub(m, q * w * 0.40, h * 0.44, d, min(h * 0.33, w * 0.27), cap=(214, 170, 70), cone=(84, 52, 36), rim=(226, 214, 180))
    m.box("glow", -w + 1.4, h - 0.75, d - 0.5, w - 1.4, h - 0.25, d + 0.16, M.on(WHITE, lambda F, c: c.__setitem__((..., slice(0, 3)), np.where((np.mod(np.floor((F.x + 40) / 1.2), 2) > 0)[..., None], [255, 200, 70], [255, 90, 60]))), name="marquee", split=15, ao=0)
    m.box("trim", -w * 0.13, 0.5, d, w * 0.13, h - 1.2, d + 0.22, {"*": M.chrome, "south": M.on(M.chrome, M.slats((226, 229, 236), (96, 98, 106), 0.75, 0.25))}, name="center_grille")


def sub_wall(m, s):
    """Eight cones, a row of horns and lights round the edge. It lies on its back with its foot at the back, so what's up here faces back later."""
    w, h, d = BOX[s.id]
    L, t = WALL[s.tall]
    m.box("trim", -w, 0, 0, w, t, L, {"*": FELT, "up": M.flat((40, 41, 46), 0.05)}, name="speaker_wall", split=15)
    r = min(w * 0.205, L * 0.145)
    black = driver(rim=(196, 199, 206), part="basket")
    for j, z in enumerate((L - r - 0.6, L - 3 * r - 1.3)):
        for i in range(4):
            x = w * (-0.74 + 0.4933 * i)
            disc(m, "trim", (x, t + 0.10, z), r + 0.2, flat(black), "speaker_basket", None, 1)
            disc(m, "tip_trim", (x, t + 0.24, z), r * 0.86, flat(driver((196, 40, 36), (44, 45, 50))), "cone", None, 1)
    z1 = L - 4 * r - 1.9
    for i in range(3):
        x = w * (-0.62 + 0.62 * i)
        m.box("trim", x - w * 0.25, t, 0.4, x + w * 0.25, t + 0.3, z1, {"*": M.chrome, "up": horn}, name="horn")
    for q in (-1, 1):
        m.box("trim", q * w - 0.2, t - 0.6, 0, q * w + 0.2, t + 0.2, L, M.chrome, name="wall_edge")
    m.box("trim", -w, t - 0.6, -0.15, w, t + 0.2, 0.2, M.chrome, name="wall_edge", split=15)


def flat(face):
    """A driver's face, for one that's lying on its back: its front edge is its top."""
    def f(F, rgba):
        class Turned:
            pass
        G = Turned()
        G.__dict__.update(F.__dict__)
        c = np.array(F.cube.pivot_mid)
        G.cube, G.P = F.cube, F.P
        G.y = c[1] - (F.P[..., 2] - c[2])
        face(G, rgba)
    return f


def horn(F, rgba):
    """A horn's mouth, dark in its throat."""
    u, v = np.abs(F.a / F.w - 0.5) * 2, np.abs(F.b / F.h - 0.5) * 2
    k = np.maximum(u, v)
    rgba[..., :3] = np.array([60, 62, 70.0]) * (0.15 + 1.1 * k ** 1.5)[..., None]
    rgba[k > 0.86, :3] = (206, 209, 216)


# ---------------------------------------------------------------- amplifiers: about the middle of their foot; `u` is -1 for one that hangs under a trunk's lid

def words(s, fg, bg, down=False):
    """Lettering on top of one, to be read from behind the car; or `down` underneath, with the lid it's on up."""
    text = M.label(s, fg, bg, 0.25)

    def f(F, rgba):
        class Turned:
            pass
        G = Turned()
        G.__dict__.update(F.__dict__)
        G.a, G.b, G.w, G.h = F.w - F.a, F.b if down else F.h - F.b, F.w, F.h
        text(G, rgba)
    return f


def slab(m, u, x0, y0, z0, x1, y1, z1, mat, name, bone="trim", **k):
    if isinstance(mat, dict) and u < 0:
        mat = {{"up": "down"}.get(key, key): v for key, v in mat.items()}
    m.box(bone, x0, min(u * y0, u * y1), z0, x1, max(u * y0, u * y1), z1, mat, name=name, **k)


def fins(c, gap):
    return M.slats(c, gap, 0.75, 0.25)


def amp_small(m, u):
    slab(m, u, -2.2, 0, -1.3, 2.2, 0.9, 1.3, {"*": M.flat((44, 45, 50), 0.05), "up": M.on(fins((66, 68, 75), (32, 33, 37)), words("AMP", (214, 217, 224), (32, 33, 37), u < 0))}, "amplifier")
    slab(m, u, -1.8, 0.2, 1.3, -1.2, 0.7, 1.45, M.gold, "terminal")
    slab(m, u, 1.2, 0.2, 1.3, 1.8, 0.7, 1.45, M.flat((190, 40, 36), 0.04), "terminal")


def amp_four(m, u):
    c = M.brushed((176, 180, 190))
    slab(m, u, -3.7, 0, -1.6, 3.7, 1.0, 1.6, {"*": c, "up": fins((206, 210, 220), (120, 124, 134))}, "amplifier")
    slab(m, u, -1.9, 1.0, -1.05, 1.9, 1.12, 1.05, {"*": c, "up": words("4CH", (30, 32, 36), (206, 210, 220), u < 0)}, "amplifier")
    for x in (-3.0, -2.2, 2.2, 3.0):
        slab(m, u, x - 0.25, 0.25, 1.6, x + 0.25, 0.75, 1.75, M.gold, "terminal", share="terminal")


def amp_tube(m, u):
    """Four glass tubes with a glow in them, on a polished chassis."""
    slab(m, u, -3.4, 0, -1.5, 3.4, 0.6, 1.5, {"*": M.wood((120, 66, 36)), "up": M.chrome}, "amplifier")
    for i, x in enumerate((-2.5, -0.9, 0.9, 2.5)):
        a, b = (x, u * 0.6, 0.2), (x, u * 1.55, 0.2)
        P.tube(m, "glow", a, (x, u * 1.2, 0.2), 0.34, M.flat((255, 150, 50), 0.0, edged=False), 6, "filament", "filament")
        P.tube(m, "trim", (x, u * 1.2, 0.2), b, 0.40, M.flat((206, 214, 224), 0.03), 6, "tube_top", "tubetop")
        P.tube(m, "trim", (x, u * 0.6, 0.2), (x, u * 0.72, 0.2), 0.5, M.black, 6, "tube_socket", "socket")
    slab(m, u, -0.6, 0.6, -1.3, 0.6, 1.3, -0.5, M.black, "transformer")


def amp_mono(m, u):
    slab(m, u, -3.9, 0, -1.7, 3.9, 1.3, 1.7, {"*": M.flat((30, 31, 35), 0.05), "up": M.on(fins((54, 56, 62), (18, 18, 20)), words("MONO", (232, 60, 50), (24, 25, 28), u < 0))}, "amplifier")
    for q in (-1, 1):
        slab(m, u, q * 3.9 - 0.25, 0.1, -1.8, q * 3.9 + 0.25, 1.4, 1.8, M.flat((176, 34, 36), 0.05), "end_plate")
    slab(m, u, -0.9, 0.3, 1.7, 0.9, 1.0, 1.85, {"*": M.black, "south": M.flat((70, 170, 255), 0.02)}, "display", "lights")


def amp_rack(m, u):
    """Four on a chrome rack, with a fan at each end."""
    for q in (-1, 1):
        for z in (-1.75, 1.75):
            m.rod("trim", (-5.4, u * 0.2, z), (5.4, u * 0.2, z), 0.18, M.chrome, "rack")
        for k in (0, 1):
            x0 = q * (0.15 + k * 2.65)
            a, b = sorted((x0, x0 + q * 2.45))
            slab(m, u, a, 0.3, -1.6, b, 1.35, 1.6, {"*": M.flat((34, 35, 40), 0.05), "up": fins((78, 82, 92), (28, 29, 33)) if k == 0 else fan}, "amplifier")
            slab(m, u, a + 0.4, 0.5, 1.6, b - 0.4, 0.9, 1.72, M.flat((90, 230, 120), 0.02), "power_lamp", "lights")
    m.rod("trim", (-4.8, u * 0.8, 1.9), (4.8, u * 0.8, 1.9), 0.2, M.flat((196, 36, 34), 0.04), "power_cable")


def fan(F, rgba):
    d, t = np.hypot(F.a - F.w / 2, F.b - F.h / 2), np.arctan2(F.b - F.h / 2, F.a - F.w / 2)
    rgba[..., :3] = (52, 54, 60)
    r = min(F.w, F.h) / 2 - 0.15
    m = d < r
    rgba[m, :3] = np.where((np.mod(t[m] * 5 / (2 * np.pi) + d[m] * 0.25, 1.0) < 0.55)[..., None], [104, 108, 118], [14, 14, 16])
    rgba[d < r * 0.3, :3] = (150, 154, 164)


# ---------------------------------------------------------------- speakers: "pod", up in the corner of the windshield; or in a front door, on the left

def grille(m, bone_ring, c, r, ax, sign, face, ring=M.black):
    disc(m, bone_ring, np.array(c) + np.eye(3)[ax] * sign * 0.05, r + 0.2, ring, "speaker_ring", None, ax, sign)
    disc(m, "trim", np.array(c) + np.eye(3)[ax] * sign * 0.12, r, face, "speaker", None, ax, sign)


def speaker(face, shell, ring=M.black, tweeter=None, glow=False):
    """One in each place: a pod on a stalk, turned to the driver, or set into the door."""
    def f(m, d=None):
        bone = "glow" if glow else "trim"
        if d is None:
            m.box("trim", -0.35, -2.4, -0.5, 0.35, -0.6, 0.1, M.black, name="speaker_stalk")
            with m.placed((0, -24, 0), (0, 0, 0)):
                P.tube(m, "trim", (0, 0, -0.9), (0, 0, 0.0), 1.15, shell, 8, "speaker_pod", "pod")
                grille(m, bone, (0, 0, 0.02), 0.95, 2, 1, face, ring)
            return
        s = d.size
        x, y, z = -s.W + 2.6, s.floor + 2.7, d.z0 + 3.0
        m.box("trim", x, y - 1.75, z - 1.75, x + 0.25, y + 1.75, z + 1.75, shell, name="speaker_plate")
        grille(m, bone, (x + 0.26, y, z), 1.4, 0, 1, face, ring)
        if tweeter is not None:
            P.roundel(m, "trim", (x + 0.3, y + 3.9, z - 1.1), 0, 1, 0.55, tweeter, "tweeter")
    return f


def face(cone, cap, mesh=False, k=0.40):
    def f(F, rgba):
        c = np.array(F.cube.pivot_mid)
        d = np.linalg.norm(F.P - c, axis=-1) / F.cube.r_out
        y = (F.y - c[1]) / F.cube.r_out
        rgba[..., :3] = np.array(cone, float) * (0.6 + 0.45 * d - 0.3 * y)[..., None]
        rgba[np.abs(d - 0.92) < 0.08, :3] = np.array([40, 41, 45.0])
        rgba[d < k, :3] = np.array(cap, float) * (1.0 + 0.4 * y[d < k])[..., None]
        if mesh:
            rgba[(np.mod(np.floor(F.a / 0.25) + np.floor(F.b / 0.25), 2) > 0), :3] *= 0.45
    return f


speaker_paper = speaker(face((150, 132, 104), (96, 84, 66)), M.flat((74, 66, 58), 0.08))
speaker_coaxial = speaker(face((56, 58, 64), (196, 200, 210), k=0.30), M.black, M.brushed((150, 154, 164)))
speaker_component = speaker(face((206, 176, 60), (30, 31, 34)), CARBON, M.gold, M.gold)
speaker_lit = speaker(face((40, 41, 46), (226, 230, 238), k=0.34), M.black, WHITE, glow=True)


def speaker_horn(m, d=None):
    """Chrome horns: one in the corner, and a square one in the door."""
    if d is None:
        m.box("trim", -0.35, -2.4, -0.5, 0.35, -0.6, 0.1, M.black, name="speaker_stalk")
        with m.placed((0, -24, 0), (0, 0, 0)):
            P.lathe(m, "trim", (0, 0, 0), [(-1.6, 0.45), (-0.6, 0.55), (0.3, 1.35)], 8, M.chrome, "horn")
            P.roundel(m, "trim", (0, 0, -0.5), 2, 1, 0.6, M.void, "horn")
        return
    s = d.size
    x, y, z = -s.W + 2.6, s.floor + 2.7, d.z0 + 3.4
    m.box("trim", x, y - 1.6, z - 2.3, x + 0.3, y + 1.6, z + 2.3, {"*": M.chrome, "east": horn}, name="horn")
    P.roundel(m, "trim", (x + 0.3, y + 3.9, z - 1.4), 0, 1, 0.55, M.gold, "tweeter")


# ---------------------------------------------------------------- mufflers

def muffler_stock(m):
    c = M.flat((132, 134, 140), 0.08)
    m.box("trim", -2.0, -0.9, -2.6, 2.0, 0.9, 2.6, c, name="muffler")
    m.box("trim", -1.7, -1.2, -2.4, 1.7, 1.2, 2.4, c, name="muffler")
    ends(m, 0.5, M.flat((104, 96, 90), 0.08), 2.6)


def ends(m, r, mat, L):
    for q in (-1, 1):
        P.tube(m, "trim", (0, 0, q * L), (0, 0, q * (L + 0.7)), r, mat, 8, "muffler_neck", "neck%s" % r)


def muffler_silencer(m):
    """Twice the size, welded round the middle."""
    c = M.brushed((168, 172, 180), 0.04)
    m.box("trim", -2.7, -1.1, -3.4, 2.7, 1.1, 3.4, c, name="muffler")
    m.box("trim", -2.3, -1.5, -3.2, 2.3, 1.5, 3.2, c, name="muffler")
    for z in (-1.6, 1.6):
        m.box("trim", -2.78, -1.58, z - 0.2, 2.78, 1.58, z + 0.2, M.steel, name="muffler_band")
    ends(m, 0.55, M.steel, 3.4)


def muffler_turbo(m):
    c = M.flat((160, 163, 170), 0.06)
    m.box("trim", -2.1, -0.95, -2.4, 2.1, 0.95, 2.4, M.on(c, M.slats((160, 163, 170), (112, 115, 122), 1.2, 0.3)), name="muffler")
    m.box("trim", -1.7, -1.2, -2.2, 1.7, 1.2, 2.2, c, name="muffler")
    ends(m, 0.6, c, 2.4)


def muffler_chambered(m):
    """A flat welded box, painted, with its name stamped underneath."""
    c = M.flat((40, 41, 45), 0.06)
    m.box("trim", -2.2, -1.0, -2.3, 2.2, 1.0, 2.3, {"*": c, "down": M.on(c, M.label("V40", (214, 217, 224), (40, 41, 45), 0.25))}, name="muffler")
    for z in (-2.3, -0.8, 0.8, 2.3):
        m.box("trim", -2.3, -1.1, z - 0.12, 2.3, 1.1, z + 0.12, M.iron, name="weld")
    ends(m, 0.65, M.steel, 2.3)


def muffler_glasspack(m):
    """Long, thin and cherry red."""
    P.tube(m, "trim", (0, 0, -3.2), (0, 0, 3.2), 1.05, M.flat((186, 32, 34), 0.05), 10, "muffler", "glasspack")
    for z in (-3.0, 3.0):
        m.ring("trim", (0, 0, z), 1.0, 1.15, 0.25, 10, M.chrome, 2, "muffler_band", "gpband")
    ends(m, 0.7, M.steel, 3.2)


def muffler_race(m):
    P.tube(m, "trim", (0, 0, -2.0), (0, 0, 2.4), 1.35, M.brushed((206, 209, 216)), 10, "muffler", "racecan")
    m.box("trim", -0.9, -1.45, -0.4, 0.9, -1.3, 0.8, {"*": M.gold, "down": M.label("R", (30, 30, 32), (214, 170, 70), 0.25)}, name="badge")
    for z in (-1.9, 2.3):
        m.ring("trim", (0, 0, z), 1.3, 1.5, 0.2, 10, M.black, 2, "muffler_band", "rcband")
    ends(m, 0.8, M.brushed((176, 179, 186)), 2.2)


def muffler_carbon(m):
    P.tube(m, "trim", (0, 0, -2.3), (0, 0, 2.3), 1.4, CARBON, 10, "muffler", "carboncan")
    for z in (-2.3, 2.3):
        m.ring("trim", (0, 0, z), 0.6, 1.52, 0.25, 10, M.brushed((196, 156, 190)), 2, "muffler_band", "ccband")
    ends(m, 0.75, M.brushed((178, 160, 190)), 2.4)


def muffler_valved(m):
    """A can with a little motor on it, and a bypass."""
    c = M.brushed((184, 187, 194))
    m.box("trim", -2.1, -1.0, -2.5, 1.3, 1.0, 2.3, c, name="muffler")
    P.tube(m, "trim", (2.1, 0, -2.6), (2.1, 0, 2.6), 0.62, c, 8, "bypass", "bypass")
    m.box("trim", 1.4, 0.4, 0.2, 2.9, 1.5, 1.7, M.black, name="valve_motor")
    m.rod("trim", (2.1, 1.3, 0.9), (0.2, 1.2, -1.6), 0.13, M.flat((196, 40, 36), 0.04), "wire")
    ends(m, 0.6, c, 2.5)


def muffler_delete(m):
    P.tube(m, "trim", (0, 0, -2.8), (0, 0, 2.8), 0.66, M.brushed((176, 179, 186)), 8, "pipe", "deletepipe")
    for z in (-2.3, 2.3):
        m.box("trim", -1.0, -0.35, z - 0.25, 1.0, 0.35, z + 0.25, M.iron, name="clamp")
        m.box("trim", -0.35, 0.5, z - 0.25, 0.35, 1.0, z + 0.25, M.iron, name="clamp")


def muffler_whistler(m):
    c = M.flat((176, 112, 72), 0.07)
    P.tube(m, "trim", (0, 0, -2.4), (0, 0, 2.0), 1.15, c, 10, "muffler", "whistler")
    m.box("trim", -1.3, -0.12, 2.0, 1.3, 0.12, 3.1, M.gold, name="whistle_plate")
    P.tube(m, "trim", (0, 0, 2.0), (0, 0, 2.9), 0.8, M.steel, 8, "muffler_neck", "whistleneck")
    ends(m, 0.6, M.steel, 2.4)


# ---------------------------------------------------------------- where they all go

def mufflers(f):
    """{exhaust: [(way it points, x, y, z)]}: the same sums as custom_mech.py's exhausts. Out at the back if there's room behind the axle for one."""
    from custom_rigs import stack_mufflers
    s = f.size
    if f.rear_engine:
        under = lambda x, sides: [("back", q * 4.8, heights(f) + 0.2, f.tail - 3.4) for q in sides]
    elif f.rear.len - f.rear.axle >= 10.5:
        under = lambda x, sides: [("back", q * x, tail_y(f), f.tail - 3.8) for q in sides]
    else:
        under = lambda x, sides: [("back", q * x, low(f), f.axles[1] - 9.6) for q in sides]
    return {"exhaust_stock": under(4.8, (1,)), "exhaust_straight": under(4.8, (1,)), "exhaust_dual": under(4.8, (-1, 1)), "exhaust_x_pipe": under(4.8, (-1, 1)),
            "exhaust_titanium": under(3.4, (-1, 1)),
            "exhaust_side": [("back", q * (s.W + 0.3), low(f) + 0.3, side_run(f)[0] + 4.4) for q in (-1, 1)],
            "exhaust_stacks": [("up", q * stack_at(f)[0], s.belt + 5.0, stack_at(f)[1]) for q in (-1, 1)]} | stack_mufflers(f)


def trunk(f, rear):
    """Where a subwoofer stands behind `rear`, and an amplifier: ((y, z), (which way up, y, z)). None if there's nowhere: a three-wheeler has its wheel in there."""
    if f.single:
        return None
    s, r = f.size, f.rear
    w, h, d = BOX[s.id]
    tall = s.belt - (8.0 if s.tall else 5.7)  # the trunk's floor
    if f.rear_engine:  # between the seats and the engine
        return (tall if rear != "rear_tube" else s.belt - 4.0, f.bulk + 0.4), ("floor", s.belt - 0.1 if rear == "rear_tube" else tall + h + 0.1, f.bulk + 2.4)
    if rear == "rear_notchback":
        z = max(r.glass + 0.3, r.len - 12.0)
        mid = min(r.glass + (r.len - r.glass) * 0.68, r.len - 2.2)
        return (tall, f.bulk + z), ("under", s.belt + (r.deck - s.belt) * min(1.0, mid / (r.len * 0.6)) - 0.12, f.bulk + mid)
    if rear in ("rear_bed", "rear_flatbed"):
        y = s.floor + (2.2 if s.tall else 1.6) if rear == "rear_bed" else s.r + r.R + 0.76
        return (y, f.bulk + 3.0), ("floor", y, f.bulk + 3.0 + d + 2.4)
    if rear == "rear_deck":  # on its catwalk, or in the sleeper that's stood there
        return (s.rail + 1.0, f.bulk + 1.6), ("floor", s.rail + 1.0, f.bulk + 1.6 + d + 2.2)
    if rear == "rear_tube":
        return (tall, f.bulk + 1.0), ("floor", tall, f.bulk + 1.0 + d + 2.2)
    if rear in ("rear_wagon", "rear_panel", "rear_school"):
        y = s.floor + 0.8
        return (y, f.tail - d - 1.6), ("floor", y, f.tail - d - 4.0)
    if rear == "rear_round":
        z = max(max(3.2, r.len * 0.42) + 0.4, r.len - d - 2.6)
        return (tall - 1.0, f.bulk + z), ("floor", tall, f.bulk + z - 2.2)
    return (tall, f.bulk + max(3.4, r.len - d - 1.6)), ("floor", tall, f.bulk + max(1.6, r.len - d - 4.0))


def wall(f, rear):
    """And where a speaker wall lies: ahead of the tail, over the engine if that's there."""
    if f.single:
        return None
    s, r = f.size, f.rear
    long = WALL[s.tall][0]
    y = trunk(f, rear)[0][0]
    if f.rear_engine:
        y = r.deck - 3.4 if rear != "rear_tube" else r.deck - 0.2
    return y, f.bulk + max(1.7 if rear in ("rear_bed", "rear_flatbed") else 0.8, r.len - long - 1.2)


REARS = ("rear_notchback", "rear_fastback", "rear_wagon", "rear_panel", "rear_round", "rear_boat", "rear_bed", "rear_flatbed", "rear_tube", "rear_coupe", "rear_turtle")
# And which sizes of frame have a rear body of their own: big rigs, and buses.
OWN = {"h": ("rear_deck",), "b": ("rear_school", "rear_coach")}


def places(f):
    """For custom_dims.places."""
    s, out = f.size, {}
    for rear in REARS + OWN.get(s.id, ()):
        at = trunk(f, rear)
        if at:
            (y, z), (way, ay, az) = at
            out["subwoofer_" + rear] = [(s.id, 0, y, z, False, False)]
            out["amplifier_" + rear] = [(way, 0, ay, az, False, False)]
            y, z = wall(f, rear)
            out["speaker_wall_" + rear] = [(s.id, 0, y, z, False, False)]
    y = s.belt + 3.1
    x = s.xb + (s.xr - s.xb) * (y - s.belt) / (s.eave - s.belt)
    out["speakers"] = [("pod", q * (x - 1.9), y, f.cowl + (y - s.belt) / (s.eave - s.belt) * f.cabin.head[0] + 2.2, q < 0, False) for q in (-1, 1)]
    return out


PARTS = {k: ("size", v) for k, v in dict(globals()).items() if k.startswith("sub_") and callable(v)}
PARTS |= {k: ("mount", v) for k, v in dict(globals()).items() if k.startswith("amp_") and callable(v)}
PARTS |= {k: ("speaker", v) for k, v in dict(globals()).items() if k.startswith("speaker_") and callable(v)}
PARTS |= {k: ("way", v) for k, v in dict(globals()).items() if k.startswith("muffler_") and callable(v)}
