"""The garage doors' faces: the game draws the doors itself, panel by panel, and dyes them, so these are only pictures, in greys.

    python3 doors.py [--look OUT.png]
"""
import sys

import numpy as np
from PIL import Image

import kit

N = 64  # pixels to a block
Y, X = np.mgrid[0:N, 0:N]
TEX = kit.ROOT + "/src/main/resources/assets/reikocars/textures/"


def noise(k, seed):
    r = np.random.default_rng(seed)
    a = r.normal(0, 1, (N // k, N // k))
    return np.kron(a, np.ones((k, k)))


def sheet(v, rough=1.2, seed=3):
    """A blank panel with the slight unevenness of pressed steel."""
    return np.full((N, N), float(v)) + noise(2, seed) * rough + noise(8, seed + 1) * rough


def press(a, x0, y0, x1, y1, steps, floor=None):
    """Press a panel in: each step is (pixels in, light from above, left, right, below)."""
    for n, up, left, right, down in steps:
        for _ in range(n):
            inside = (X >= x0) & (X < x1) & (Y >= y0) & (Y < y1)
            t, l, r, b = Y - y0, X - x0, x1 - 1 - X, y1 - 1 - Y
            m = np.minimum(np.minimum(t, b), np.minimum(l, r)) == 0
            pick = np.where(t == 0, up, np.where(b == 0, down, np.where(l == 0, left, right)))
            a[inside & m] = pick[inside & m]
            x0, y0, x1, y1 = x0 + 1, y0 + 1, x1 - 1, y1 - 1
    if floor is not None:
        inside = (X >= x0) & (X < x1) & (Y >= y0) & (Y < y1)
        a[inside] = floor + (noise(2, 9) * 1.2)[inside]
    return x0, y0, x1, y1


def joint(a):
    """Where one panel of the door meets the next: a lip above, a dark gap and a shadow below."""
    a[0:2] = 250
    a[2:4] = 238
    a[-7:-5] = 214
    a[-5:-3] = 188
    a[-3:-1] = 140
    a[-1] = 104


FRAME = ((1, 168, 178, 246, 250), (1, 176, 186, 242, 248), (2, 196, 202, 236, 242))  # sunk edges, then
FIELD = ((2, 250, 246, 188, 178), (1, 244, 240, 196, 188))  # a field raised back out


def sectional():
    a = sheet(228)
    joint(a)
    x0, y0, x1, y1 = press(a, 7, 11, 57, 50, FRAME, 224)
    press(a, x0 + 3, y0 + 3, x1 - 3, y1 - 3, FIELD, 232)
    return a, None


def back():
    a = sheet(200, seed=11)
    a[0:3] = 184
    a[-4:-1] = 150
    a[-1] = 120
    for x in (0, N - 8):  # a stile at each side, screwed on
        a[:, x:x + 8] = 184 + noise(2, 12)[:, x:x + 8]
        a[:, x + (7 if x == 0 else 0)] = 152
        for y in (6, 30, 54):
            a[y:y + 3, x + 2:x + 5] = 236
            a[y + 3, x + 2:x + 5] = 146
    for y, v in ((27, 216), (28, 222), (29, 222), (30, 214), (31, 204), (32, 190), (33, 166), (34, 160)):  # a rib across
        a[y, 8:N - 8] = v
    # ribbed insulation above and below
    for y in list(range(8, 25, 4)) + list(range(39, 57, 4)):
        a[y, 10:N - 10] -= 14
        a[y + 1, 10:N - 10] += 8
    return a, None


def window(side):
    a = sheet(228) if side == "front" else back()[0]
    if side == "front":
        joint(a)
    hole = np.zeros((N, N), bool)
    for x0, x1 in ((9, 31), (33, 55)):
        a[12:52, x0 - 2:x1 + 2] = 236 if side == "front" else 206
        press(a, x0 - 2, 12, x1 + 2, 52, ((1, 252, 246, 184, 176), (2, 240, 238, 224, 226), (1, 160, 172, 246, 250)) if side == "front" else ((1, 220, 214, 160, 150), (2, 206, 204, 190, 190), (1, 140, 150, 220, 224)))
        hole |= (X >= x0 + 2) & (X < x1 - 2) & (Y >= 16) & (Y < 48)
    # a glazing bar across each
    for x0, x1 in ((9, 31), (33, 55)):
        a[31:34, x0 + 2:x1 - 2] = np.array((240, 226, 180) if side == "front" else (212, 196, 154))[:, None]
        hole[31:34, x0:x1] = False
    return a, hole


def shutter():
    """Eight curved slats, each lit from above, hooked into the next."""
    a = np.zeros((N, N))
    prof = np.array((150, 214, 240, 246, 236, 222, 204, 176), float)
    a += prof[Y % 8][:, :]
    a += noise(2, 21) * 1.5
    for x, y in ((5, 0), (58, 0)):
        for k in range(8):
            a[k * 8 + 3:k * 8 + 5, x:x + 2] = 186
    return a, None


def glass():
    a = np.zeros((N, N, 4), np.uint8)
    a[..., :3] = (56, 68, 82)
    a[..., 3] = 255
    d = X + Y
    for lo, hi, c in ((36, 46, (104, 122, 144)), (50, 53, (92, 108, 128)), (84, 91, (88, 104, 124))):
        a[(d >= lo) & (d < hi), :3] = c
    a[Y < 6, :3] = np.clip(a[Y < 6, :3].astype(int) + 14, 0, 255)
    return a


def picture(a):
    a, hole = a
    v = np.clip(a, 0, 255).astype(np.uint8)
    out = np.dstack([v, v, v, np.full((N, N), 255, np.uint8)])
    if hole is not None:
        out[hole] = 0
    return out


ALL = {"entity/garage/sectional": lambda: picture(sectional()), "entity/garage/sectional_back": lambda: picture(back()), "entity/garage/sectional_window": lambda: picture(window("front")),
       "entity/garage/sectional_window_back": lambda: picture(window("back")), "entity/garage/shutter": lambda: picture(shutter()), "entity/garage/glass": glass,
       "block/garage_door": lambda: picture(sectional()), "block/garage_door_back": lambda: picture(back()), "block/roller_shutter": lambda: picture(shutter())}

if __name__ == "__main__":
    pics = {k: Image.fromarray(f()) for k, f in ALL.items()}
    if "--look" in sys.argv:
        o = Image.new("RGB", (6 * 330, 330), (120, 150, 190))
        for i, p in enumerate(list(pics.values())[:6]):
            p = p.resize((320, 320), 0)
            o.paste(p, (i * 330, 5), p)
        o.save(sys.argv[sys.argv.index("--look") + 1])
    else:
        for k, p in pics.items():
            p.save(TEX + k + ".png")
