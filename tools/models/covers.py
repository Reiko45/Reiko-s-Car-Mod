"""Upholstery: what of a part can be covered again, in any fabric, pattern and colors a player likes.

A material made with `hide` paints a face in plain light grey, with only its shading on it, and says of each of its texels which
part of the cover it is (its main color, its insert or its thread) and where it is on the panel, in texels from the panel's middle
and from its top. custom.py writes that beside the part's picture, as <variant>.cover.png, and the game sews the cover on from the two
(com.reiko.cars.client.interior.Tailor, which has the same sums as `dress` here; this one's for previews and inventory icons).
"""
import numpy as np

from kit import S

MAIN, INSERT, THREAD = 1, 2, 3
GREY = 200.0  # how bright a plain texel in no shade is painted

FABRICS = ("cloth", "leather", "suede", "velvet", "flake", "plaid", "fur", "scales")
STITCHES = ("plain", "pleats", "ribs", "diamonds", "buttons", "biscuits", "hexes", "stripes")


def hide(zone=MAIN, tops=False, puff=0.0, tone=1.0, seam=None, rows=None):
    """A cover's material. `tops`: with a line of topstitching just inside its edges. `puff`: how much it swells, darker toward its
    edges. `seam`: a list of lines of thread across it, each ("a" or "b", how far from its middle or its top, in pixels)."""
    def f(F, rgba):
        k = np.full(F.x.shape, tone)
        if puff and F.w > 1.2 and F.h > 1.2:
            d = np.minimum(np.minimum(F.a / F.w, 1 - F.a / F.w) * F.w, np.minimum(F.b / F.h, 1 - F.b / F.h) * F.h)
            k = k * (1 - puff * np.clip(1 - d / 1.6, 0, 1) ** 1.6)
        if min(F.w, F.h) >= 1.4:
            k = np.where((F.b < 0.25) | (F.a < 0.25), k * 1.08, k)
            k = np.where((F.b > F.h - 0.25) | (F.a > F.w - 0.25), k * 0.86, k)
        rgba[..., :3] = GREY * k[..., None]

    def cover(F):
        out = np.zeros(F.x.shape + (3,), np.uint8)
        a, b = np.floor((F.a - F.w / 2) * S + 1e-6).astype(int), np.floor(F.b * S + 1e-6).astype(int)
        z = np.full(F.x.shape, zone)
        if tops and F.w > 2.4 and F.h > 2.4:
            i, j = np.floor(F.a * S).astype(int), b
            ri, rj = F.nu - 1 - i, F.nv - 1 - j
            d = np.minimum(np.minimum(i, ri), np.minimum(j, rj))
            on = np.where(np.minimum(i, ri) < np.minimum(j, rj), j, i) % 4 != 3
            z = np.where((d == 2) & on, THREAD, z)
        for way, at in seam or ():
            line, along = (a, b) if way == "a" else (b, a)
            z = np.where((line == int(round(at * S))) & (along % 4 != 3), THREAD, z)
        out[..., 0], out[..., 1], out[..., 2] = z, np.clip(a + 128, 0, 255), np.clip(b, 0, 255)
        return out
    f.cover = cover
    return f


def hash2(x, y, seed=0):
    """0..1 for each texel, the same as Tailor's."""
    h = (x.astype(np.int64) * 374761393 + y.astype(np.int64) * 668265263 + seed * 1274126177) & 0xFFFFFFFF
    h = ((h ^ (h >> 13)) * 1274126177) & 0xFFFFFFFF
    h = h ^ (h >> 16)
    return (h & 0xFFFF) / 65536.0


def soft(x, y, size, seed=0):
    i, j = np.floor_divide(x, size), np.floor_divide(y, size)
    u, v = (x - i * size) / size, (y - j * size) / size
    u, v = u * u * (3 - 2 * u), v * v * (3 - 2 * v)
    top = hash2(i, j, seed) * (1 - u) + hash2(i + 1, j, seed) * u
    low = hash2(i, j + 1, seed) * (1 - u) + hash2(i + 1, j + 1, seed) * u
    return top * (1 - v) + low * v


def stitched(kind, a, b):
    """The pattern an insert's sewn in: how light it is, how much of its thread shows, and how much of the main color does."""
    k, t, m = np.ones(a.shape), np.zeros(a.shape), np.zeros(a.shape)
    if kind in ("pleats", "ribs"):
        x, y = (a + 3, b) if kind == "pleats" else (b, a)
        g = np.mod(x, 6)
        k = np.array([0.62, 0.92, 1.06, 1.1, 1.02, 0.84])[g]
        t = np.where((g == 0) & (np.mod(y, 4) != 3), 0.8, 0.0)
    elif kind in ("diamonds", "buttons"):
        n = 10 if kind == "diamonds" else 14
        u, v = np.mod(a + b, n), np.mod(a - b, n)
        near = np.minimum(np.minimum(u, n - u), np.minimum(v, n - v))
        # Each one's a cushion: lit along its top edges, and shaded along the bottom ones.
        over, under = np.minimum(u, n - v), np.minimum(n - u, v)
        k = 1.0 + np.where(over < 3, 0.10, 0.0) - np.where(under < 3, 0.12, 0.0)
        if kind == "diamonds":
            k = np.where(near == 0, 0.7, k)
            t = np.where((near == 0) & (np.mod(b, 3) != 2), 0.85, 0.0)
        else:
            k = np.where(near == 0, 0.55, np.where(near == 1, 0.78, k * 1.04))
            on = lambda da, db: (np.mod(a + da + b + db, n) == 0) & (np.mod(a + da - b - db, n) == 0)
            button = on(0, 0) | on(1, 0) | on(0, 1) | on(1, 1) | on(-1, 0) | on(0, -1)
            t = np.where(button, 1.0, 0.0)
            k = np.where(button, 1.0, k)
    elif kind == "biscuits":
        u, v = np.mod(a + 4, 8), np.mod(b, 8)
        line = (u == 0) | (v == 0)
        k = np.where(line, 0.66, np.where((u == 1) | (v == 1), 1.1, np.where((u == 7) | (v == 7), 0.86, 1.0)))
        t = np.where(line & (np.mod(a + b, 4) != 3), 0.75, 0.0)
    elif kind == "hexes":
        # Rows of hexagons, 8 across and 12 to a pair of rows.
        r = np.floor_divide(b, 6)
        x, y = np.mod(a + 4 + np.where(np.mod(r, 2) == 1, 4, 0), 8), np.mod(b, 6)
        roof = np.where(x < 4, 3 - x, x - 4) // 2  # how far down the slope of its top is, 0 or 1
        line = (y == roof) & (y < 2) | (x == 0) & (y >= 2)
        k = np.where(line, 0.64, np.where((y == roof + 1) | (x == 1), 1.1, np.where((y == 5) | (x == 7), 0.88, 1.0)))
        t = np.where(line, 0.6, 0.0)
    elif kind == "stripes":
        d = np.abs(a * 2 + 1) // 2
        m = np.where((d >= 2) & (d < 6), 1.0, 0.0)
        line = (d == 1) | (d == 6)
        t = np.where(line & (np.mod(b, 4) != 3), 0.8, 0.0)
        k = np.where(line, 0.84, 1.0)
    return k, t, m


def woven(kind, a, b):
    """The fabric itself: how light each texel is, how much white glints on it, and how much of the other color's woven in."""
    k, w, o = np.ones(a.shape), np.zeros(a.shape), np.zeros(a.shape)
    h = hash2(a, b, 3)
    if kind == "cloth":
        k = 0.96 + 0.08 * np.mod(a + b, 2) + 0.08 * (h - 0.5)
    elif kind == "leather":
        k = 1.0 + 0.16 * (soft(a, b, 5, 1) - 0.5) + 0.07 * (h - 0.5)
        w = np.where(soft(a + 31, b + 7, 7, 2) > 0.72, 0.05, 0.0)
    elif kind == "suede":
        k = 0.93 + 0.13 * (soft(a, b, 3, 4) - 0.5) + 0.10 * (soft(a + 9, b, 9, 5) - 0.5) + 0.03 * (h - 0.5)
    elif kind == "velvet":
        k = 0.94 + 0.34 * (soft(a, np.floor_divide(b, 3), 4, 6) - 0.5) + 0.05 * (h - 0.5)
    elif kind == "flake":
        k = 1.0 + 0.10 * (soft(a, b, 6, 7) - 0.5)
        w = np.where(h > 0.93, 0.62, np.where(h > 0.84, 0.24, 0.0))
        k = np.where(h < 0.12, k * 0.8, k)
    elif kind == "plaid":
        x, y = np.mod(a + 8, 16), np.mod(b, 16)
        o = 0.5 * ((x < 6).astype(float) + (y < 6))
        k = 0.95 + 0.1 * np.mod(a + b, 2)
        w = np.where((x == 10) | (y == 10), 0.34, 0.0)
    elif kind == "fur":
        k = 0.9 + 0.5 * (soft(a * 2, b, 3, 8) - 0.5) + 0.24 * (hash2(a, np.floor_divide(b, 2), 9) - 0.5)
        w = np.where(hash2(a, np.floor_divide(b, 3), 10) > 0.86, 0.16, 0.0)
    elif kind == "scales":
        r = np.floor_divide(b, 3)
        x, y = np.mod(a + np.where(np.mod(r, 2) == 1, 2, 0), 4), np.mod(b, 3)
        rim = (y == 2) & (x != 0) & (x != 3) | (y == 1) & ((x == 0) | (x == 3))
        k = np.where(rim, 0.66, np.where(y == 0, 1.12, 1.0)) * (0.92 + 0.2 * hash2(np.floor_divide(a + np.where(np.mod(r, 2) == 1, 2, 0), 4), r, 11))
        o = np.where(np.mod(np.floor_divide(a + 64, 9) + np.floor_divide(b, 10), 2) == 0, 0.22, 0.0)
    return k, w, o


def dress(texels, cover, fabric, stitch, main, insert, thread):
    """A part's picture with a cover sewn on: `texels` (h, w, 4) and `cover` (h, w, 3), both as they're written."""
    out = texels.astype(float).copy()
    on = cover[..., 0] > 0
    if not on.any():
        return texels
    z, a, b = cover[on, 0].astype(int), cover[on, 1].astype(int) - 128, cover[on, 2].astype(int)
    main, insert, thread = (np.array([c >> 16 & 255, c >> 8 & 255, c & 255], float) for c in (main, insert, thread))
    shade = out[on, :3].mean(1) / GREY
    k, white, other = woven(fabric, a, b)
    sk, st, sm = stitched(stitch, a, b)
    ins = (z == INSERT)[:, None]
    own = np.where(ins, insert * (1 - sm[:, None]) + main * sm[:, None], main)
    not_own = np.where(ins, main, insert)
    c = own * (1 - other[:, None]) + not_own * other[:, None]
    c = c * k[:, None]
    c = c + (255 - c) * white[:, None]
    c = np.where(ins, c * sk[:, None], c)
    line = np.where(z == THREAD, 1.0, np.where(ins[:, 0], st, 0.0))[:, None]
    c = c * (1 - line) + thread * (0.94 + 0.12 * hash2(a, b, 12))[:, None] * line
    out[on, :3] = c * shade[:, None]
    return np.clip(np.round(out), 0, 255).astype(np.uint8)
