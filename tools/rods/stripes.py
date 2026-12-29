"""Pinstripes for the ready-made hot rods and lowriders: python3 tools/rods/stripes.py [folder for a look [car...]]

Each design is drawn here as a player would pull it, seen from one side of the car, and laid on the outside of the car the game wrote to
run/stripes (./gradlew runClient -Pshowcase=hotrods:outsides -Pclean; again whenever one of these cars gets other parts). What comes out is the
same code players share, in data/reikocars/custom/stripes.json.

Places are in the models' pixels: from the left (LEFT) z along, which is to the car's back, and y up; from above (TOP) z along and x to its
right; from the front and the back x and y.
"""
import base64
import json
import math
import os
import sys
import zlib

import numpy as np
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
OUTSIDES = os.path.join(HERE, "../../run/stripes")
OUT = os.path.join(HERE, "../../src/main/resources/data/reikocars/custom/stripes.json")
LEFT, RIGHT, TOP, FRONT, BACK = range(5)
ENAMEL, LEAF, GLOW = range(3)
FINE = 32
CELL = 0.25
HALF = 80.0


def uvd(view, x, y, z):
    return (x, y, z) if view in (FRONT, BACK) else (z, x, y) if view == TOP else (z, y, x)


def xyz(view, u, v, d):
    return (u, v, d) if view in (FRONT, BACK) else (v, d, u) if view == TOP else (d, v, u)


class Car:
    """The outside of one, as how far out it is at each place on each side."""

    def __init__(self, name):
        self.name = name
        size = int(2 * HALF / CELL)
        self.deep = {view: np.full((size, size), np.nan) for view in range(5)}
        self.lean = {view: np.zeros((size, size)) for view in range(5)}
        for line in open(os.path.join(OUTSIDES, name + ".txt")):
            numbers = line.split()
            view = int(numbers[0])
            at = np.array(numbers[1:], float).reshape(3, 3)
            normal = np.cross(at[1] - at[0], at[2] - at[0])
            normal /= max(1e-9, np.linalg.norm(normal))
            self.fill(view, [uvd(view, *corner) for corner in at], abs(normal[1]) if view != TOP else abs(normal[1]) ** 3)

    def fill(self, view, corners, lean):
        (u0, v0, d0), (u1, v1, d1), (u2, v2, d2) = corners
        area = (u1 - u0) * (v2 - v0) - (v1 - v0) * (u2 - u0)
        if abs(area) < 1e-6:
            return
        a = [max(0, int((min(c) + HALF) / CELL - 1)) for c in ((u0, u1, u2), (v0, v1, v2))]
        b = [int((max(c) + HALF) / CELL + 2) for c in ((u0, u1, u2), (v0, v1, v2))]
        v, u = np.mgrid[a[1]:b[1], a[0]:b[0]]
        u = (u + 0.5) * CELL - HALF
        v = (v + 0.5) * CELL - HALF
        s = ((u - u0) * (v2 - v0) - (v - v0) * (u2 - u0)) / area
        t = ((u1 - u0) * (v - v0) - (v1 - v0) * (u - u0)) / area
        within = (s >= -0.02) & (t >= -0.02) & (s + t <= 1.02)
        d = d0 + (d1 - d0) * s + (d2 - d0) * t
        there = self.deep[view][a[1]:b[1], a[0]:b[0]]
        nearer = d < there if view in (LEFT, FRONT) else d > there
        put = within & (np.isnan(there) | nearer)
        there[put] = d[put]
        self.lean[view][a[1]:b[1], a[0]:b[0]][put] = lean

    def at(self, view, u, v):
        i, j = int((u + HALF) / CELL), int((v + HALF) / CELL)
        side = self.deep[view]
        return side[j, i] if 0 <= j < side.shape[0] and 0 <= i < side.shape[1] else np.nan

    def picture(self, view, lines=(), k=9, grid=True, paint=(70, 78, 92)):
        side = self.deep[view]
        on = np.argwhere(~np.isnan(side))
        (j0, i0), (j1, i1) = on.min(0) - 6, on.max(0) + 7
        part, lean = side[j0:j1, i0:i1], self.lean[view][j0:j1, i0:i1]
        shade = np.where(np.isnan(part), 0, 0.72 + 0.5 * lean)[..., None] * np.array(paint)
        shade[np.isnan(part)] = (188, 192, 198)
        up = view != TOP
        big = Image.fromarray(np.clip(shade, 0, 255).astype(np.uint8)).resize(((i1 - i0) * k // 4 * 2, (j1 - j0) * k // 4 * 2), 0)
        scale = big.width / ((i1 - i0) * CELL)
        u0, v0 = i0 * CELL - HALF, j0 * CELL - HALF
        draw = ImageDraw.Draw(big)
        place = lambda u, v: ((u - u0) * scale, (v - v0) * scale)
        if grid:
            for n in range(-80, 81, 4):
                c = (255, 90, 90) if n == 0 else (120, 126, 138) if n % 20 else (205, 170, 90)
                draw.line([place(n, v0), place(n, v0 + 200)], fill=c)
                draw.line([place(u0, n), place(u0 + 300, n)], fill=c)
        for line in lines:
            for flip in ([False, True] if line["mirrored"] and view in (TOP, FRONT, BACK) else [False]):
                if line["view"] != view:
                    continue
                pts = [uvd(view, -p[0] if flip else p[0], p[1], p[2])[:2] for p in line["points"]]
                ribbon(draw, [place(*p) for p in pts], line["width"] / FINE * scale, line["color"])
        return big.transpose(Image.FLIP_TOP_BOTTOM) if up else big


def ribbon(draw, pts, wide, color):
    c = (color >> 16, color >> 8 & 255, color & 255)
    length = sum(math.dist(a, b) for a, b in zip(pts, pts[1:]))
    if length < wide / 2:
        r = wide * 0.85
        draw.ellipse([pts[0][0] - r, pts[0][1] - r, pts[0][0] + r, pts[0][1] + r], fill=c)
        return
    pointed = min(wide * 7, length * 0.4)
    gone = 0
    for a, b in zip(pts, pts[1:]):
        d = math.dist(a, b)
        n = max(1, int(d))
        for i in range(n + 1):
            t = i / n
            at = gone + d * t
            q = min(1, min(at, length - at) / pointed)
            r = wide / 2 * (0.06 + 0.94 * (1 - (1 - q) ** 2))
            x, y = a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t
            draw.ellipse([x - r, y - r, x + r, y + r], fill=c)
        gone += d


# ---- pulling a brush ----

def smooth(places, step=0.35):
    """A curve through all of {@code places}, in small steps."""
    if len(places) < 2:
        return [tuple(p) for p in places]
    p = [np.array(q, float) for q in places]
    p = [2 * p[0] - p[1]] + p + [2 * p[-1] - p[-2]]
    out = []
    for i in range(1, len(p) - 2):
        a, b, c, d = p[i - 1:i + 3]
        # (With knots as far apart as the places are, or it'd loop where they're close.)
        t0 = 0.0
        t1 = t0 + max(1e-6, np.linalg.norm(b - a) ** 0.5)
        t2 = t1 + max(1e-6, np.linalg.norm(c - b) ** 0.5)
        t3 = t2 + max(1e-6, np.linalg.norm(d - c) ** 0.5)
        n = max(2, int(np.linalg.norm(c - b) / step) + 1)
        for k in range(n):
            t = t1 + (t2 - t1) * k / n
            a1 = (t1 - t) / (t1 - t0) * a + (t - t0) / (t1 - t0) * b
            a2 = (t2 - t) / (t2 - t1) * b + (t - t1) / (t2 - t1) * c
            a3 = (t3 - t) / (t3 - t2) * c + (t - t2) / (t3 - t2) * d
            b1 = (t2 - t) / (t2 - t0) * a1 + (t - t0) / (t2 - t0) * a2
            b2 = (t3 - t) / (t3 - t1) * a2 + (t - t1) / (t3 - t1) * a3
            out.append(tuple((t2 - t) / (t2 - t1) * b1 + (t - t1) / (t2 - t1) * b2))
    return out + [tuple(p[-2])]


def simpler(points, off=0.035):
    if len(points) < 3:
        return points
    a, b = np.array(points[0]), np.array(points[-1])
    way = b - a
    rest = np.array(points[1:-1]) - a
    t = np.clip(rest @ way / max(1e-9, way @ way), 0, 1)
    away = np.linalg.norm(rest - t[:, None] * way, axis=1)
    i = int(away.argmax())
    if away[i] <= off:
        return [points[0], points[-1]]
    return simpler(points[:i + 2], off)[:-1] + simpler(points[i + 1:], off)


class Design:
    def __init__(self, car):
        self.car = car
        self.lines = []

    def pen(self, view, color, width, sort=ENAMEL, mirrored=True):
        return Pen(self, view, color, width, sort, mirrored)


class Pen:
    def __init__(self, design, view, color, width, sort, mirrored):
        self.design, self.view, self.color, self.width, self.sort, self.mirrored = design, view, color, int(round(width * FINE)), sort, mirrored

    def with_(self, width=None, color=None):
        return Pen(self.design, self.view, self.color if color is None else color, self.width / FINE if width is None else width, self.sort, self.mirrored)

    def line(self, *places):
        """One pull through {@code places} (u and v of each), wherever there's anything to paint on."""
        self.pull(smooth(places) if len(places) > 1 else places)

    def pull(self, way):
        runs = [[]]
        for u, v in way:
            d = self.design.car.at(self.view, u, v)
            if np.isnan(d) or runs[-1] and abs(d - runs[-1][-1][2]) > 1.6:
                if runs[-1]:
                    runs.append([])
                if np.isnan(d):
                    continue
            runs[-1].append((u, v, d))
        first = True
        for run in runs:
            if len(run) == 0 or len(run) < 4 and len(way) > 1:
                continue
            points = [xyz(self.view, *p) for p in simpler(run)]
            self.design.lines.append({"view": self.view, "color": self.color, "sort": self.sort, "width": self.width, "mirrored": self.mirrored, "joined": not first, "points": points})
            first = False

    def curl(self, u, v, heading, length, k0, k1):
        """One pull that starts at a place, going {@code heading} degrees, and turns evenly more: from k0 to k1 degrees a pixel."""
        n = max(4, int(length / 0.3))
        way = [(u, v)]
        h = math.radians(heading)
        for i in range(n):
            h += math.radians(k0 + (k1 - k0) * (i + 0.5) / n) * length / n
            u, v = u + math.cos(h) * length / n, v + math.sin(h) * length / n
            way.append((u, v))
        self.pull(way)

    def dot(self, u, v):
        self.pull([(u, v)])

    def dots(self, u, v, du, dv, n=3, fade=0.72):
        pen = self
        for _ in range(n):
            pen.dot(u, v)
            u, v = u + du, v + dv
            du, dv = du * 0.85, dv * 0.85
            pen = pen.with_(max(0.13, pen.width / FINE * fade))


def flourish(pen, u, v, heading, size, halves=(1, -1), second=None, dots=True, tail=1.0):
    """The striper's own: a spear with leaves, scrolls and flicks to both sides of it, {@code heading} the way its point goes."""
    a = math.radians(heading)
    c, s = math.cos(a) * size, math.sin(a) * size
    second = second or pen
    for half in halves:
        at = lambda *p: [(u + t * c - w * half * s, v + t * s + w * half * c) for t, w in p]
        pen.line(*at((-0.05, 0.03), (0.18, 0.26), (0.62, 0.36), (1.1, 0.17), (1.75, 0.03)))
        second.line(*at((0.2, 0.05), (0.42, 0.17), (0.72, 0.17), (1.05, 0.04)))
        pen.line(*at((-0.02, 0.1), (-0.12, 0.42), (0.12, 0.74), (0.46, 0.72), (0.56, 0.52), (0.42, 0.44), (0.33, 0.52)))
        second.line(*at((0.1, 0.88), (0.5, 0.88), (0.92, 0.6), (1.2, 0.34), (1.62, 0.22)))
        pen.line(*at((-0.12, 0.04), (-0.4 * tail, 0.13), (-0.8 * tail, 0.4), (-1.2 * tail, 0.42), (-1.5 * tail, 0.3)))
        second.line(*at((-0.14, 0.32), (-0.42 * tail, 0.46), (-0.72 * tail, 0.72), (-1.0 * tail, 0.78)))
    at = lambda t, w: (u + t * c - w * s, v + t * s + w * c)
    second.line(at(-0.15, 0), at(-0.9 * tail, 0), at(-1.9 * tail, 0))
    if dots:
        x, y = at(1.88, 0)
        pen.dots(x, y, 0.14 * c, 0.14 * s)


def scallops(pen, u0, u1, v, high, n, lean=0.0):
    """Long points one under another, all the same way: from u0 to u1."""
    for i in range(n):
        top = v - i * high
        far = u1 - (u1 - u0) * 0.18 * i
        pen.line((u0, top), (u0 + (far - u0) * 0.5, top - high * 0.06 + lean * 0.5), (far, top - high * 0.5 + lean))
        pen.line((far, top - high * 0.5 + lean), (u0 + (far - u0) * 0.5, top - high * 0.86 + lean * 0.5), (u0, top - high * 0.92))


def flames(pen, top, licks, end, inner=None):
    """The outline of a row of flames: {@code top} and {@code end} are where its first and last line start, at the front; {@code licks} the tip of each,
    and how far back the notch under it goes."""
    for one, by in ((pen, 0.0), (inner, 0.55)) if inner else ((pen, 0.0),):
        tips = [(u - by * 3.2, v) for u, v, _ in licks]
        (u0, v0), (u1, v1) = top, tips[0]
        one.line((u0, v0 - by), (u0 + (u1 - u0) * 0.4, v0 - by + 0.1), (u0 + (u1 - u0) * 0.75, v1 + (v0 - v1) * 0.35 - by * 0.6), (u1, v1))
        for i in range(len(licks) - 1):
            (u1, v1), (u2, v2) = tips[i], tips[i + 1]
            notch = licks[i][2] - by
            v = (v1 + v2) / 2
            round_ = (v1 - v2) * 0.21 + by * 0.75
            one.line((u1, v1), (notch + (u1 - notch) * 0.62, v1 - (v1 - v2) * 0.16 + by * 0.35), (notch + (u1 - notch) * 0.24, v + round_ * 1.25), (notch + 0.75, v + round_ * 0.85),
                     (notch, v), (notch + 0.75, v - round_ * 0.85), (notch + (u2 - notch) * 0.24, v - round_ * 1.1), (notch + (u2 - notch) * 0.62, v2 + (v1 - v2) * 0.2 - by * 0.45), (u2, v2))
        (u0, v0), (u1, v1) = end, tips[-1]
        one.line((u1, v1), (u0 + (u1 - u0) * 0.7, v1 - (v1 - v0) * 0.35 + by * 0.5), (u0 + (u1 - u0) * 0.35, v0 + by), (u0, v0 + by))


BRIGHT = 0xE2382A
CREAM, WHITE, BLACK, RED, MAROON, ORANGE, YELLOW, TEAL, SKY, NAVY, LILAC = 0xF4EEE0, 0xFFFFFF, 0x17181B, 0xB3201F, 0x7A1426, 0xF26A1B, 0xF6B21B, 0x1F9E97, 0x6FB7E8, 0x14234F, 0xB79BE6
GOLD, SILVER = 0xE8B93E, 0xDDE2E8


def highboy_frame(d):
    side = d.pen(LEFT, CREAM, 0.3)
    fine = d.pen(LEFT, ORANGE, 0.16)
    side.line((-4.5, 13.0), (4, 13.2), (11.2, 13.0), (15.0, 13.4), (22, 12.7), (27.5, 12.0))
    fine.line((-4.5, 12.3), (4, 12.5), (11.2, 12.3), (15.0, 12.6), (22, 12.0), (27.5, 11.3))
    flourish(d.pen(LEFT, CREAM, 0.24), 5.5, 9.4, 0, 2.7, second=fine)
    top = d.pen(TOP, CREAM, 0.3)
    top.line((-26, 5.2), (-18, 6.6), (-8, 8.4), (-6.8, 8.6))
    d.pen(TOP, ORANGE, 0.16).line((-26, 4.6), (-18, 6.0), (-8, 7.8), (-6.8, 8.0))
    flourish(d.pen(TOP, CREAM, 0.26), -14, 0, 180, 3.0, halves=(1,), second=d.pen(TOP, ORANGE, 0.18))
    flourish(d.pen(TOP, CREAM, 0.26), 21.5, 0, 0, 2.7, halves=(1,), second=d.pen(TOP, ORANGE, 0.18), tail=0.7)
    flourish(d.pen(BACK, CREAM, 0.24), 0, 12.3, -90, 1.9, halves=(1,), second=d.pen(BACK, ORANGE, 0.17), tail=0.5)


def deuce_coupe(d):
    out = d.pen(LEFT, RED, 0.34)
    inner = d.pen(LEFT, ORANGE, 0.2)
    flames(out, (-24, 12.7), [(-8.5, 11.9, -18.5), (-2.5, 9.7, -16.5), (4.4, 7.6, -17.5), (-5.5, 5.6, 0)], (-24, 4.7), inner)
    back = d.pen(LEFT, RED, 0.26)
    back.line((12.4, 12.6), (18, 13.0), (24, 12.6), (28, 11.9))
    d.pen(LEFT, BLACK, 0.15).line((12.4, 12.0), (18, 12.4), (24, 12.0), (28, 11.3))
    top = d.pen(TOP, RED, 0.34)
    in2 = d.pen(TOP, ORANGE, 0.2)
    for pen, by in ((top, 0.0), (in2, 0.55)):
        pen.line((-27 - by, 5.0 - by), (-20, 5.0 - by), (-13, 6.6 - by), (-7.5 - by * 2, 7.6 - by * 0.3))
        pen.line((-7.5 - by * 2, 7.6 - by * 0.3), (-14, 5.4 + by * 0.5), (-19.5, 3.6 + by), (-20.6 - by, 2.7), (-19.5, 1.9 + by * 0.5 - by), (-15, 2.2 - by), (-10.6 - by * 2, 3.2 - by * 0.2))
        pen.line((-10.6 - by * 2, 3.2 - by * 0.2), (-15, 1.3 + by * 0.3), (-18.4 - by, 0.0))
    flourish(d.pen(TOP, RED, 0.26), 21.5, 0, 0, 2.8, halves=(1,), second=d.pen(TOP, BLACK, 0.17), tail=0.7)
    flourish(d.pen(BACK, RED, 0.24), 0, 12.6, -90, 2.2, halves=(1,), second=d.pen(BACK, BLACK, 0.16), tail=0.3)


def t_bucket(d):
    gold = d.pen(LEFT, GOLD, 0.34, LEAF)
    thin = d.pen(LEFT, LILAC, 0.17)
    gold.line((-6.0, 13.2), (4, 13.4), (13, 13.3), (21, 12.9), (27.6, 12.4))
    gold.with_(0.28).line((-6.0, 6.0), (4, 5.6), (12, 5.6), (20, 5.2), (27.6, 5.4))
    thin.line((-6.0, 12.6), (4, 12.8), (13, 12.7), (21, 12.3), (27.4, 11.8))
    thin.line((-6.0, 6.6), (4, 6.2), (12, 6.2), (20, 5.8), (27.4, 6.0))
    flourish(gold.with_(0.26), 10.5, 9.4, 180, 3.3, second=thin)
    flourish(gold.with_(0.24), 14.5, 9.4, 0, 3.1, second=thin)
    flourish(d.pen(BACK, GOLD, 0.28, LEAF), 0, 10.2, -90, 2.4, halves=(1,), second=d.pen(BACK, LILAC, 0.17), tail=0.7)


def rat_rod(d):
    red = d.pen(LEFT, BRIGHT, 0.28)
    bone = d.pen(LEFT, CREAM, 0.16)
    flourish(red, 5.0, 9.6, 180, 3.0, second=bone)
    red.line((12.4, 12.4), (18, 12.9), (24, 12.4), (28, 11.8))
    bone.line((12.4, 11.8), (18, 12.3), (24, 11.8), (28, 11.2))
    flourish(d.pen(TOP, BRIGHT, 0.3), 21.0, 0, 0, 2.9, halves=(1,), second=d.pen(TOP, CREAM, 0.17), tail=0.6)
    flourish(d.pen(TOP, BRIGHT, 0.3), 5.2, 0, 180, 3.4, halves=(1,), second=d.pen(TOP, CREAM, 0.17), tail=0.7)
    flourish(d.pen(BACK, BRIGHT, 0.26), 0, 11.6, -90, 2.3, halves=(1,), second=d.pen(BACK, CREAM, 0.16), tail=0.6)


def lakes_roadster(d):
    side = d.pen(LEFT, RED, 0.26)
    side.line((-6.0, 12.6), (4, 12.8), (13, 12.6), (20, 12.2), (27.5, 11.4))
    side.with_(0.15).line((-6.0, 12.0), (4, 12.2), (13, 12.0), (20, 11.6), (27.5, 10.8))
    top = d.pen(TOP, RED, 0.26)
    top.line((-26, 5.0), (-18, 6.4), (-8, 8.2), (-6.8, 8.4))
    top.with_(0.15).line((-26, 4.4), (-18, 5.8), (-8, 7.6), (-6.8, 7.8))
    flourish(top.with_(0.24), -14.5, 0, 180, 2.6, halves=(1,), second=d.pen(TOP, MAROON, 0.16))
    flourish(d.pen(BACK, RED, 0.24), 0, 11.5, -90, 2.0, halves=(1,), second=d.pen(BACK, MAROON, 0.16), tail=0.7)
    for z in (-24,):
        fender = d.pen(TOP, RED, 0.2)
        fender.line((-28.4, 13.4), (-24, 13.4), (-20.5, 13.4))


def lead_sled(d):
    silver = d.pen(LEFT, SILVER, 0.36, LEAF)
    sky = d.pen(LEFT, SKY, 0.18)
    silver.line((-35, 11.0), (-22, 11.3), (-8, 11.7), (6, 11.7), (15, 11.0), (24, 10.4), (33, 11.2), (39.6, 11.2))
    sky.line((-33, 10.3), (-22, 10.6), (-8, 11.0), (6, 11.0), (15, 10.3), (24, 9.7), (33, 10.5), (38.5, 10.5))
    flourish(silver.with_(0.28), -7.5, 7.6, 180, 3.4, second=sky)
    silver.with_(0.28).line((-1.0, 7.6), (4, 7.9), (9, 7.2), (14.6, 7.4))
    sky.line((-1.0, 7.0), (4, 7.3), (9, 6.6), (13.6, 6.8))
    flourish(silver.with_(0.24), 24, 7.2, 180, 2.4, second=sky)
    top = d.pen(TOP, SILVER, 0.36, LEAF)
    sky = d.pen(TOP, SKY, 0.18)
    for pen, by in ((top.with_(0.3), 0.0), (sky, 0.7)):
        pen.line((-37 + by, 9.6 - by), (-28, 10.4 - by), (-20, 10.6 - by), (-17.2, 10.6 - by))
        pen.line((-37 + by, 8.0 - by), (-30, 6.8 - by), (-24 - by * 2, 3.8 - by * 0.3))
        pen.line((-24 - by * 2, 3.8 - by * 0.3), (-29, 4.4 + by * 0.3), (-37 + by, 3.4 + by * 0.2))
    flourish(top.with_(0.32), -24.5, 0, 180, 4.0, halves=(1,), second=sky)
    for pen, by in ((top.with_(0.3), 0.0), (sky, 0.7)):
        pen.line((24, 10.6 - by), (31, 10.4 - by), (39 - by, 9.2 - by))
        pen.line((24, 8.8 - by * 0.2), (31, 7.4), (38 - by * 3, 5.6))
    flourish(top.with_(0.32), 32.5, 0, 0, 3.6, halves=(1,), second=sky, tail=0.9)


def lowrider_frame(d):
    gold = d.pen(LEFT, GOLD, 0.36, LEAF)
    cream = d.pen(LEFT, CREAM, 0.18)
    orange = d.pen(LEFT, ORANGE, 0.16)
    for pen, by in ((gold, 0.0), (cream, 0.65), (orange, 1.15)):
        pen.line((-39, 11.3 - by), (-22, 11.4 - by), (-8, 12.2 - by), (6, 12.3 - by), (15, 11.2 - by), (24, 10.5 - by), (33, 11.4 - by), (39.6, 11.4 - by))
    flourish(gold.with_(0.26), -17.5, 7.6, 180, 2.7, second=cream, tail=0.8)
    flourish(gold.with_(0.26), 24.2, 6.9, 180, 2.6, second=cream, tail=0.8)
    flourish(gold.with_(0.24), 36.4, 7.4, 180, 1.5, second=cream, dots=False)
    top = d.pen(TOP, GOLD, 0.36, LEAF)
    cream = d.pen(TOP, CREAM, 0.18)
    orange = d.pen(TOP, ORANGE, 0.17)
    # Panels on the hood, one in another, with their front corners turned in.
    for pen, by in ((top, 0.0), (cream, 0.7), (orange, 1.25)):
        pen.line((-17.4 - by, 0.6), (-17.4 - by, 5.5), (-17.6 - by, 9.4 - by), (-19 - by, 10.6 - by), (-26, 10.8 - by), (-33 + by, 10.6 - by), (-35.2 + by, 9.0 - by))
        pen.line((-35.2 + by, 9.0 - by), (-35.4 + by, 7.2), (-33.4 + by, 6.2), (-32.6 + by, 4.4), (-34.2 + by, 2.4), (-36 + by, 0.6))
    flourish(top.with_(0.32), -24.0, 0, 180, 3.9, halves=(1,), second=cream)
    for pen, by in ((top, 0.0), (cream, 0.7), (orange, 1.25)):
        pen.line((24 + by, 0.6), (24 + by, 6.0), (24.4 + by, 9.8 - by), (26 + by, 11.0 - by), (32, 11.2 - by), (37 - by, 10.8 - by), (38.6 - by, 9.0 - by))
        pen.line((38.6 - by, 9.0 - by), (38.4 - by, 6.6), (36.6 - by, 5.4), (36.6 - by, 3.4), (38.4 - by, 2.0), (38.8 - by, 0.6))
    flourish(top.with_(0.3), 31, 0, 180, 3.0, halves=(1,), second=cream, tail=0.8)
    for pen, by in ((top, 0.0), (cream, 0.7), (orange, 1.25)):
        pen.line((-3.0 + by, 0.6), (-3.0 + by, 4.0), (-2.6 + by, 6.4 - by), (-1.0 + by, 7.4 - by), (5, 7.6 - by), (11 - by, 7.4 - by), (12.6 - by, 6.4 - by), (13.0 - by, 4.0), (13.0 - by, 0.6))
    flourish(top.with_(0.3), 6.2, 0, 180, 3.0, halves=(1,), second=cream, tail=0.8)


ALL = [highboy_frame, deuce_coupe, t_bucket, rat_rod, lakes_roadster, lead_sled, lowrider_frame]
PAINT = {"highboy_frame": (43, 122, 153), "deuce_coupe": (236, 170, 32), "t_bucket": (84, 30, 140), "rat_rod": (66, 68, 62), "lakes_roadster": (226, 214, 188),
         "lead_sled": (24, 50, 92), "lowrider_frame": (170, 18, 50)}


def packed(lines):
    """The same bytes Stripes.packed() makes."""
    out = bytearray()

    def write(number):
        while number & ~127:
            out.append(number & 127 | 128)
            number >>= 7
        out.append(number)

    write(len(lines))
    before = None
    for line in lines:
        kind = (line["color"], line["sort"], line["width"])
        out.append(line["view"] | line["sort"] << 3 | line["mirrored"] * 32 | line["joined"] * 64 | (kind == before) * 128)
        if kind != before:
            out.extend((line["color"] >> 16, line["color"] >> 8 & 255, line["color"] & 255, line["width"]))
        before = kind
        write(len(line["points"]))
        last = (0, 0, 0)
        for point in line["points"]:
            here = tuple(int(math.floor(c * FINE + 0.5)) for c in point)
            for a, b in zip(here, last):
                by = a - b
                write(by << 1 if by >= 0 else -by * 2 - 1)
            last = here
    squeeze = zlib.compressobj(9, zlib.DEFLATED, -15)
    return b"\x01" + squeeze.compress(bytes(out)) + squeeze.flush()


def code(lines):
    body = packed(lines)
    check = zlib.crc32(body) & 0xFFFF
    return "RKP1-" + base64.urlsafe_b64encode(bytes((check >> 8, check & 255)) + body).decode().rstrip("=")


def main(look=None, only=()):
    old = json.load(open(OUT)) if os.path.exists(OUT) else {}
    for make in ALL:
        name = make.__name__
        if only and name not in only:
            continue
        design = Design(Car(name))
        make(design)
        old[name] = code(design.lines)
        print(name, len(design.lines), "lines", sum(len(line["points"]) for line in design.lines), "places", len(old[name]), "letters")
        if look:
            views = [design.car.picture(view, design.lines, grid=False, paint=PAINT[name], k=12) for view in (LEFT, TOP, BACK)]
            out = Image.new("RGB", (max(v.width for v in views), sum(v.height for v in views) + 10))
            y = 0
            for v in views:
                out.paste(v, (0, y))
                y += v.height + 5
            out.save(os.path.join(look, f"stripes_{name}.png"))
    with open(OUT, "w") as f:
        f.write(json.dumps(old, indent=2) + "\n")


if __name__ == "__main__" and len(sys.argv) > 1 and sys.argv[1] == "--grid":
    for name in sys.argv[3:]:
        car = Car(name)
        pictures = [car.picture(view) for view in (LEFT, TOP, FRONT, BACK)]
        out = Image.new("RGB", (max(pictures[0].width, pictures[1].width), pictures[0].height + pictures[1].height + 10 + max(p.height for p in pictures[2:])))
        out.paste(pictures[0], (0, 0))
        out.paste(pictures[1], (0, pictures[0].height + 5))
        out.paste(pictures[2], (0, pictures[0].height + pictures[1].height + 10))
        out.paste(pictures[3], (pictures[2].width + 10, pictures[0].height + pictures[1].height + 10))
        out.save(os.path.join(sys.argv[2], f"grid_{name}.png"))
        print(name, out.size)
elif __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else None, sys.argv[2:])
