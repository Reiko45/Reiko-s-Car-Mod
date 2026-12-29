"""Draws what the Badge Designer stamps: badge shapes, 24 x 24 with a rim, and emblems, 16 x 16 in one color; and the blank badge's icon.
python3 tools/badges/stamps.py [--look OUT.png]

The sheet has a shape or an emblem in each 24 x 24 cell, white where it's filled and red where its rim is. Their order is that of
com.reiko.cars.badge.Stamp."""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../..")
OUT = os.path.join(ROOT, "src/main/resources/assets/reikocars/textures/gui/badge_stamps.png")
ICON = os.path.join(ROOT, "src/main/resources/assets/reikocars/textures/item/badge.png")
CELL, COLS, FINE = 24, 8, 8


def mask(n, draw):
    """`draw` on a canvas of n x n units, true where at least half of a pixel is covered."""
    im = Image.new("L", (n * FINE, n * FINE))
    draw(Pen(im))
    a = np.asarray(im, float).reshape(n, FINE, n, FINE).mean((1, 3))
    return a >= 127


class Pen:
    def __init__(self, im):
        self.d = ImageDraw.Draw(im)

    def poly(self, points, on=True):
        self.d.polygon([(x * FINE, y * FINE) for x, y in points], fill=255 if on else 0)

    def oval(self, x0, y0, x1, y1, on=True):
        self.d.ellipse((x0 * FINE, y0 * FINE, x1 * FINE - 1, y1 * FINE - 1), fill=255 if on else 0)

    def box(self, x0, y0, x1, y1, on=True):
        self.d.rectangle((x0 * FINE, y0 * FINE, x1 * FINE - 1, y1 * FINE - 1), fill=255 if on else 0)

    def line(self, points, w, on=True):
        for (x0, y0), (x1, y1) in zip(points, points[1:]):
            n = math.hypot(x1 - x0, y1 - y0) or 1
            dx, dy = (y1 - y0) / n * w / 2, -(x1 - x0) / n * w / 2
            self.poly([(x0 + dx, y0 + dy), (x1 + dx, y1 + dy), (x1 - dx, y1 - dy), (x0 - dx, y0 - dy)], on)


def curve(f, n=48):
    return [f(i / n) for i in range(n + 1)]


def both(points, mid=12):
    """An outline drawn down its right side, and its mirror image."""
    return points + [(2 * mid - x, y) for x, y in reversed(points)]


def star(cx, cy, out, inn, n=5, turn=-90):
    return [(cx + (out if i % 2 == 0 else inn) * math.cos(math.radians(turn + i * 180 / n)), cy + (out if i % 2 == 0 else inn) * math.sin(math.radians(turn + i * 180 / n)))
            for i in range(2 * n)]


def bez(*p):
    def at(t):
        q = list(p)
        while len(q) > 1:
            q = [(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t) for a, b in zip(q, q[1:])]
        return q[0]
    return curve(at, 16)


# ---- shapes: 24 x 24 ----

SHAPES = {
    "circle": lambda p: p.oval(1, 1, 23, 23),
    "oval": lambda p: p.oval(0, 5, 24, 19),
    "shield": lambda p: p.poly(both([(12, 1), (22, 2), (22, 11)] + bez((22, 11), (21, 19), (12, 23.5)))),
    "crest": lambda p: p.poly(both([(12, 3)] + bez((12, 3), (16, 3.5), (19, 1)) + [(22.5, 4)] + bez((22.5, 4), (20, 8), (22, 13)) + bez((22, 13), (21, 19.5), (12, 23.5)))),
    "square": lambda p: (p.box(4, 1, 20, 23), p.box(1, 4, 23, 20), [p.oval(x, y, x + 7, y + 7) for x in (1, 16) for y in (1, 16)]),
    "diamond": lambda p: p.poly([(12, 0), (24, 12), (12, 24), (0, 12)]),
    "hexagon": lambda p: p.poly([(12, 0.5), (22, 6.2), (22, 17.8), (12, 23.5), (2, 17.8), (2, 6.2)]),
    "triangle": lambda p: p.poly(both([(12, 22.5), (13.5, 21.5), (23.5, 4), (22, 2), (12, 2)])),
    "wings": lambda p: (p.oval(5, 4, 19, 18), [p.poly([(12 + s * x, y) for x, y in ((4, 7), (12, 7), (12, 10), (11, 10), (11, 12), (9, 12), (9, 14), (4, 14))]) for s in (1, -1)]),
    "banner": lambda p: (p.poly([(3.5, 6), (20.5, 6), (20.5, 17), (3.5, 17)]), [p.poly([(12 + s * x, y) for x, y in ((8.5, 8), (12, 8), (10.3, 13.5), (12, 19), (6, 19), (6, 17), (8.5, 17))]) for s in (1, -1)]),
    "burst": lambda p: (p.oval(2, 2, 22, 22), [p.oval(12 + 9.4 * math.cos(math.radians(i * 45 + 22.5)) - 2.8, 12 + 9.4 * math.sin(math.radians(i * 45 + 22.5)) - 2.8,
                                                      12 + 9.4 * math.cos(math.radians(i * 45 + 22.5)) + 2.8, 12 + 9.4 * math.sin(math.radians(i * 45 + 22.5)) + 2.8) for i in range(8)]),
    "plate": lambda p: (p.box(1, 6, 23, 18), p.box(0, 7, 24, 17)),
}

# ---- emblems: 16 x 16 ----


def wing(p):
    for k, (y, x) in enumerate(((3, 0.2), (6, 2.2), (9, 4.6), (12, 7.4))):
        p.poly([(x, y), (15.6, y - 0.2), (15.6, y + 2.2), (x + 2.6, y + 2.0)])


def gear(p):
    for i in range(8):
        a = math.radians(i * 45)
        c, s = math.cos(a), math.sin(a)
        p.line([(8 + 4 * c, 8 + 4 * s), (8 + 8 * c, 8 + 8 * s)], 3)
    p.oval(2.2, 2.2, 13.8, 13.8)
    p.oval(5, 5, 11, 11, False)


def steering(p):
    p.oval(0.5, 0.5, 15.5, 15.5)
    p.oval(2.6, 2.6, 13.4, 13.4, False)
    p.box(2, 7, 14, 9)
    p.box(7, 8, 9, 14)
    p.oval(5.6, 5.6, 10.4, 10.4)


def piston(p):
    p.box(3, 1, 13, 7)
    p.box(3, 3, 13, 4, False)
    p.poly([(6.5, 7), (9.5, 7), (9.5, 12), (6.5, 12)])
    p.oval(4.5, 10, 11.5, 16)
    p.oval(7, 12, 9, 14, False)


def wrench(p):
    p.line([(4, 12), (12, 4)], 3)
    for x, y, dx, dy in ((12, 4, 1, -1), (4, 12, -1, 1)):
        p.oval(x - 3.6, y - 3.6, x + 3.6, y + 3.6)
        p.line([(x, y), (x + 5 * dx, y + 5 * dy)], 2.6, False)


def flag(p):
    p.box(1, 1, 2, 16)
    for i in range(4):
        for j in range(3):
            if (i + j) % 2 == 0:
                p.box(3 + i * 3, 1 + j * 3, 6 + i * 3, 4 + j * 3)
    p.box(2, 1, 15, 1.6)
    p.box(2, 9.4, 15, 10)


def skull(p):
    p.oval(1.5, 0.5, 14.5, 11.5)
    p.box(4, 9, 12, 14.5)
    p.oval(3.6, 4.4, 7, 8.4, False)
    p.oval(9, 4.4, 12.4, 8.4, False)
    p.poly([(8, 8.6), (9.2, 10.6), (6.8, 10.6)], False)
    p.box(6, 12, 7, 15, False)
    p.box(9, 12, 10, 15, False)


def cat(p):
    p.poly([(1, 0.5), (6, 4), (10, 4), (15, 0.5), (15.4, 8), (12.4, 13), (8, 15.5), (3.6, 13), (0.6, 8)])
    p.poly([(3, 7), (6.6, 8.6), (4, 9.6)], False)
    p.poly([(13, 7), (9.4, 8.6), (12, 9.6)], False)
    p.box(7, 11, 9, 12, False)


def bull(p):
    p.poly(both(bez((11, 6), (15, 6), (15.5, 0.5)) + bez((15.5, 0.5), (17, 7), (11.6, 9)) + [(11, 12), (10, 15.5), (8, 15.5)] + [(8, 4)], 8))
    p.box(4.6, 7, 6, 8.4, False)
    p.box(10, 7, 11.4, 8.4, False)
    p.box(6, 12.6, 7, 13.8, False)
    p.box(9, 12.6, 10, 13.8, False)


def horse(p):
    p.poly([(6, 0.4), (7.6, 2.4), (10.4, 3), (12.4, 5.2), (15.2, 9.4), (14.4, 11.6), (12, 11.8), (9.6, 9.8), (9, 10.4), (10.8, 13), (11.4, 16), (1.4, 16), (1.6, 10), (3, 5), (4.6, 2.6)])
    p.box(9, 5, 10, 6, False)
    p.line([(4.6, 4.6), (3.8, 9), (4, 13)], 0.9, False)


def eagle(p):
    for s in (1, -1):
        p.poly([(8 + s * x, y) for x, y in ((1, 5), (3.6, 1.4), (8, 0.8), (7.8, 5), (6.6, 5.2), (6.8, 8), (5.2, 8), (5, 10.4), (3.4, 10.2), (1.4, 11.6))])
    p.oval(5.8, 2.4, 10.2, 7)
    p.poly([(6, 5), (10, 5), (10, 11), (12, 15.6), (8, 14), (4, 15.6), (6, 11)])
    p.box(8.4, 4, 9.4, 5, False)


def snake(p):
    p.line(bez((3, 14.6), (15, 15), (13, 10)) + bez((13, 10), (10, 7), (5, 8)) + bez((4, 8), (0.5, 5), (6, 3)) + [(10, 3)], 2.6)
    p.oval(8.6, 0.8, 13.6, 5.4)
    p.box(11, 2, 12, 3, False)
    p.line([(13, 3.4), (16, 4.4)], 0.9)


def flame(p):
    p.poly(bez((9, 0), (9.5, 4), (13, 7)) + bez((13, 7), (16, 13), (8, 16)) + bez((8, 16), (0.5, 14), (2.5, 8.4)) + bez((2.5, 8.4), (3.4, 9), (5, 9.6)) + bez((5, 9.6), (4, 4), (9, 0)))
    p.poly(bez((8.2, 8.4), (11.6, 11), (10, 14)) + bez((10, 14), (8, 15.4), (6.2, 13.8)) + bez((6.2, 13.8), (5.8, 11), (8.2, 8.4)), False)


def sun(p):
    p.oval(4.4, 4.4, 11.6, 11.6)
    for i in range(8):
        c, s = math.cos(math.radians(i * 45)), math.sin(math.radians(i * 45))
        p.line([(8 + 4.8 * c, 8 + 4.8 * s), (8 + 8 * c, 8 + 8 * s)], 1.8)


def snow(p):
    for i in range(3):
        c, s = math.cos(math.radians(i * 60 + 90)), math.sin(math.radians(i * 60 + 90))
        p.line([(8 - 8 * c, 8 - 8 * s), (8 + 8 * c, 8 + 8 * s)], 1.7)
        for e in (1, -1):
            x, y = 8 + 5 * c * e, 8 + 5 * s * e
            for t in (35, -35):
                b = math.atan2(s * e, c * e) + math.radians(t)
                p.line([(x, y), (x + 3.4 * math.cos(b), y + 3.4 * math.sin(b))], 1.4)


EMBLEMS = {
    "star": lambda p: p.poly(star(8, 8.6, 8.6, 3.5)),
    "bolt": lambda p: p.poly([(9.5, 0), (2, 9), (7, 9), (5, 16), (14, 6), (8.6, 6), (12.4, 0)]),
    "crown": lambda p: (p.poly([(0.6, 3), (4.4, 7.6), (8, 1.4), (11.6, 7.6), (15.4, 3), (13.8, 11), (2.2, 11)]), p.box(2, 12, 14, 14), [p.oval(x - 1.1, y - 1.1, x + 1.1, y + 1.1) for x, y in ((1, 2.6), (8, 1.4), (15, 2.6))]),
    "flame": flame,
    "wing_left": wing,
    "gear": gear,
    "steering": steering,
    "piston": piston,
    "wrench": wrench,
    "flag": flag,
    "horse": horse,
    "bull": bull,
    "cat": cat,
    "eagle": eagle,
    "snake": snake,
    "skull": skull,
    "mountain": lambda p: (p.poly([(0, 14.5), (5.6, 3), (8.6, 8.6), (10.6, 5.6), (16, 14.5)]), p.poly([(5.6, 4.8), (3.9, 8.2), (5.2, 7.4), (6, 8.8), (7.4, 8.2)], False)),
    "wave": lambda p: [p.line(curve(lambda t, y=y: (t * 16, y + 1.6 * math.sin(t * math.tau * 1.5))), 2.2) for y in (4, 8, 12)],
    "heart": lambda p: p.poly(both(bez((8, 4), (10, -0.4), (14, 1.4)) + bez((14, 1.4), (19, 6), (8, 15)), 8)),
    "paw": lambda p: (p.oval(4, 7.4, 12, 15), [p.oval(x - 1.7, y - 2.2, x + 1.7, y + 2.2) for x, y in ((2, 7), (5.6, 3), (10.4, 3), (14, 7))]),
    "sun": sun,
    "snow": snow,
    "chevrons": lambda p: [p.poly([(8, y), (15, y + 6), (15, y + 9), (8, y + 3), (1, y + 9), (1, y + 6)]) for y in (0.5, 6.5)],
    "diamonds": lambda p: [p.poly([(x, y - 4), (x + 3.4, y), (x, y + 4), (x - 3.4, y)]) for x, y in ((8, 4), (4.2, 11), (11.8, 11))],
}


def rim(m):
    """The outermost pixels of a shape."""
    q = np.pad(m, 1)
    return m & ~(q[:-2, 1:-1] & q[2:, 1:-1] & q[1:-1, :-2] & q[1:-1, 2:])


def sheet():
    cells = []
    for draw in SHAPES.values():
        m = mask(24, draw)
        m |= m[:, ::-1]
        edge = rim(m)
        inner = rim(m & ~edge)
        cells.append(np.where(m, np.where(edge, 2, 1), 0))
    for draw in EMBLEMS.values():
        m = np.zeros((24, 24), int)
        m[4:20, 4:20] = mask(16, draw)
        cells.append(m)
    rows = -(-len(cells) // COLS)
    out = np.zeros((rows * CELL, COLS * CELL, 4), np.uint8)
    for i, c in enumerate(cells):
        y, x = i // COLS * CELL, i % COLS * CELL
        out[y:y + CELL, x:x + CELL][c == 1] = (255, 255, 255, 255)
        out[y:y + CELL, x:x + CELL][c == 2] = (255, 0, 0, 255)
    return Image.fromarray(out)


def icon():
    """A blank badge: a bright metal disc with nothing on it yet."""
    out = np.zeros((16, 16, 4), np.uint8)
    disc = mask(16, lambda p: p.oval(1, 1, 15, 15))
    field = mask(16, lambda p: p.oval(3, 3, 13, 13))
    for y in range(16):
        for x in range(16):
            if not disc[y, x]:
                continue
            t = (y - 1) / 13
            v = 1.0 - 0.35 * t if t < 0.55 else 0.6 + 0.5 * (t - 0.55)
            if field[y, x]:
                v = 0.62 + 0.25 * t + (0.12 if (x + y) in (12, 13) else 0)
            elif x + y < 12:
                v = 1.08
            out[y, x] = [min(255, int(c * v)) for c in (226, 232, 238)] + [255]
    edge = rim(disc)
    out[edge, :3] = (out[edge, :3] * 0.62).astype(np.uint8)
    return Image.fromarray(out)


if __name__ == "__main__":
    im = sheet()
    if "--look" in sys.argv:
        big = im.resize((im.width * 5, im.height * 5), Image.NEAREST)
        back = Image.new("RGBA", big.size, (40, 60, 90, 255))
        back.alpha_composite(big)
        d = ImageDraw.Draw(back)
        for i in range(0, back.width, CELL * 5):
            d.line((i, 0, i, back.height), fill=(90, 110, 140, 255))
        for i in range(0, back.height, CELL * 5):
            d.line((0, i, back.width, i), fill=(90, 110, 140, 255))
        back.save(sys.argv[sys.argv.index("--look") + 1])
    else:
        im.save(OUT)
        icon().save(ICON)
        print("%d shapes, %d emblems, %dx%d" % (len(SHAPES), len(EMBLEMS), im.width, im.height))
