"""The patterns that can be engraved without drawing one: python3 tools/plating/patterns.py [folder for a look]

Writes data/reikocars/plating/patterns.txt: for each its name, and 32 rows of 32, "#" for what's cut away. Each meets itself again on
every side, so it can go on over a whole hood. Pattern.java reads it.
"""
import os
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "../../src/main/resources/data/reikocars/plating/patterns.txt")
N, FINE = 32, 8
at = (np.arange(N * FINE) + 0.5) / FINE
X, Y = np.meshgrid(at, at)


def wrap(d):
    return (d + N / 2) % N - N / 2


def near(points, wide):
    """1 within `wide` (a number, or one for each point) of the line through `points`, which runs on over the edges."""
    points = np.asarray(points, float)
    wide = np.broadcast_to(wide, len(points))
    out = np.zeros(X.shape, bool)
    for (x0, y0), (x1, y1), w0, w1 in zip(points[:-1], points[1:], wide[:-1], wide[1:]):
        dx, dy = x1 - x0, y1 - y0
        px, py = wrap(X - (x0 + x1) / 2) + dx / 2, wrap(Y - (y0 + y1) / 2) + dy / 2
        t = np.clip((px * dx + py * dy) / max(dx * dx + dy * dy, 1e-9), 0, 1)
        out |= np.hypot(px - t * dx, py - t * dy) < w0 + (w1 - w0) * t
    return out


def disc(x, y, r):
    return np.hypot(wrap(X - x), wrap(Y - y)) < r


def spiral(x, y, r, start, turns, way=1, wide=(1.0, 0.75)):
    t = np.linspace(0, 1, 60)
    a = np.radians(start) + way * t * turns * 2 * np.pi
    far = r * (1 - 0.86 * t)
    return near(np.stack([x + far * np.cos(a), y + far * np.sin(a)], 1), np.interp(t, (0, 1), wide)) | disc(x + far[-1] * np.cos(a[-1]), y + far[-1] * np.sin(a[-1]), 1.25)


def leaf(x, y, long, turn, fat=0.36):
    a = np.radians(turn)
    dx, dy = wrap(X - x), wrap(Y - y)
    u = (dx * np.cos(a) + dy * np.sin(a)) / long
    v = (-dx * np.sin(a) + dy * np.cos(a)) / long
    body = (u > 0) & (u < 1) & (np.abs(v) < fat * np.sin(np.pi * np.clip(u, 0, 1) ** 0.75))
    return body & ~((np.abs(v) * long < 0.42) & (u > 0.22) & (u < 0.8))


def scrolls():
    out = spiral(9, 9, 6.6, 90, 1.55) | spiral(25, 25, 6.6, 90, 1.55) | spiral(24, 8, 6.0, -90, 1.45, -1) | spiral(8, 24, 6.0, -90, 1.45, -1)
    for x, y, turn in ((16.5, 13, 120), (32.5, 29, 120), (15.5, 1, 60), (31.5, 17, 60)):
        out |= leaf(x, y, 5.4, turn) | leaf(x, y, 4.6, turn + 62, 0.3)
    return out


def vines():
    t = np.linspace(0, 1, 60)
    out = np.zeros(X.shape, bool)
    for shift in (0, 16):
        out |= near(np.stack([8 + shift + 4 * np.sin(2 * np.pi * t + shift * np.pi / 16), 32 * t], 1), 0.75)
        for i in range(4):
            y = 4 + i * 8
            side = 1 if i % 2 == 0 else -1
            x = 8 + shift + 4 * np.sin(2 * np.pi * y / 32 + shift * np.pi / 16)
            out |= leaf(x, y, 7.2, 90 - side * 62) | leaf(x, y + 3.4, 4.4, 90 + side * 70, 0.42)
    return out


def flames():
    out = np.zeros(X.shape, bool)
    for x, tall, y in ((4, 25, 31), (12, 18, 31), (20, 28, 31), (28, 16, 31)):
        t = np.linspace(0, 1, 40)
        way = 1 if x % 16 == 4 else -1
        outer = np.stack([x + way * (2.6 * np.sin(t * 5.2) - 1.0 * t), y - tall * t], 1)
        fat = 3.6 * (1 - t) ** 0.72 + 0.35
        out |= near(outer, fat)
        out &= ~near(outer[:26], np.clip(fat[:26] * 0.46 - 0.35, 0.05, None))
    return out


def art(*rows):
    """A picture in the same letters the file has, sixteen across."""
    return np.array([[c == "#" for c in row] for row in rows])


def fine(cut):
    return np.kron(cut, np.ones((FINE, FINE), bool))


def roses():
    rose = art("................", ".....#####......", "...##.....##....", "..#..####...#...", ".##.#....##..#..", ".#.#..##...#.#..", ".#.#.#..##.#.#..", ".#.#.#.#.#.#.##.",
               ".#.#.#..#..#.#.#", ".##.#.##..#.#..#", "#.#..#...#..#.#.", "#..#..###..#.#..", ".#..#.....##....", "..##.#####......", ".........##.....", "...........#....")
    bud = art("............#...", ".....###.....#..", "....#...#...#...", "...#.###.#.#....", "...#.#.#.##.....", "...##...##......", "....#####...###.", ".....###...#..#.",
              "......#...#..#..", "......##.#.##...", "..##..#.##......", ".#..#.#.#.......", ".#...###........", "..##..#.........", "....###.........", "......#.........")
    return fine(np.block([[rose, bud], [bud, rose]]))


def web():
    out = np.zeros(X.shape, bool)
    dx, dy = X - 16, Y - 16
    r, a = np.hypot(dx, dy), np.arctan2(dy, dx)
    spokes = 8
    part = (a / (2 * np.pi) * spokes) % 1
    out |= (np.minimum(part, 1 - part) * 2 * np.pi / spokes * r < 0.62)
    sag = r * (1 + 0.16 * (1 - (2 * part - 1) ** 2))
    for ring in (4.4, 8.4, 12.6, 17.2):
        out |= np.abs(sag - ring) < 0.6
    return out


def diamonds():
    u, v = (X + Y) % 16, (X - Y) % 16
    lines = (np.minimum(u, 16 - u) < 0.8) | (np.minimum(v, 16 - v) < 0.8)
    ring = np.maximum(np.abs(u - 8), np.abs(v - 8))
    return lines | ((ring < 4.6) & (ring > 3.0)) | (ring < 1.2)


def greek_key():
    key = ["################", "#..............#", "#.############.#", "#.#..........#.#", "#.#.########.#.#", "#.#.#......#.#.#", "#.#.#.####.#.#.#",
           "#.#.#....#.#.#.#", "#.#.######.#.#.#", "#.#........#.#.#", "#.##########.#.#", "#............#.#", "##############.#", "...............#", "################", "................"]
    return fine(np.tile(art(*key), (2, 2)))


def waves():
    out = np.zeros(X.shape, bool)
    done = np.zeros(X.shape, bool)
    for row in range(8, -1, -1):
        for i in range(-1, 3):
            r = np.hypot(X - (i * 16 + (8 if row % 2 else 0) + 0), Y - row * 8 + 0)
            inside = (r < 8.6) & (Y <= row * 8 + 0.01) & ~done
            out |= inside & ((np.abs(r - 8.0) < 0.62) | (np.abs(r - 5.2) < 0.62) | (np.abs(r - 2.4) < 0.62))
            done |= inside
    return out


def stars():
    out = np.zeros(X.shape, bool)
    for x, y, r in ((8, 8, 6.9), (24, 24, 6.9), (24, 8, 3.4), (8, 24, 3.4)):
        dx, dy = wrap(X - x), wrap(Y - y)
        a = (np.arctan2(dx, -dy) / (2 * np.pi) * 5) % 1
        a = np.abs(a - 0.5) * 2  # 1 at a point, 0 between two
        edge = 0.42 * r / (0.42 + (1 - 0.42) * (1 - a) * 1.0) * 1.0
        out |= np.hypot(dx, dy) < edge * (0.42 + 0.58 * a) ** 0.3
    return out


def skulls():
    skull = art("................", "....########....", "...##########...", "..############..", "..############..", "..##..####..##..", "..#....##....#..", "..#....##....#..",
           "..##..####..##..", "...####..####...", "....########....", "....#.#..#.#....", "....########....", ".....######.....", "................", "................")
    bones = art("................", "..##........##..", ".####......####.", "..####....####..", "....###..###....", "......####......", ".......##.......", "......####......",
             "....###..###....", "..####....####..", ".####......####.", "..##........##..", "................", "................", "................", "................")
    return fine(np.block([[skull, bones], [bones, skull]]))


def bolts():
    out = np.zeros(X.shape, bool)
    for x, y in ((8, 0), (24, 16)):
        for dy in range(-1, 1):
            shape = [(3, 1), (-4, 15), (0.5, 15), (-3, 29), (5.5, 11.5), (1, 11.5), (5, 1)]
            px, py = X - x, Y - y - dy * 32
            inside = np.zeros(X.shape, bool)
            for (x0, y0), (x1, y1) in zip(shape, shape[1:] + shape[:1]):
                cross = (y0 > py) != (y1 > py)
                inside ^= cross & (px < (x1 - x0) * (py - y0) / ((y1 - y0) or 1e-9) + x0)
            out |= inside
    return out


def scales():
    u, v = X % 8, Y % 16
    out = np.zeros(X.shape, bool)
    for row in range(-1, 9):
        for i in range(-1, 5):
            r = np.hypot((X - i * 8 - (4 if row % 2 else 0)) * 1.0, (Y - row * 4))
            out |= (np.abs(r - 4.0) < 0.6) & (Y >= row * 4)
    return out


def checkers():
    return ((X // 8).astype(int) + (Y // 8).astype(int)) % 2 == 0


ALL = [scrolls, vines, roses, flames, waves, greek_key, diamonds, web, stars, skulls, bolts, scales, checkers]


def cells(cut):
    return cut.reshape(N, FINE, N, FINE).mean((1, 3)) >= 0.5


def main():
    lines = []
    looks = []
    for pattern in ALL:
        cut = cells(pattern())
        looks.append(cut)
        lines += [pattern.__name__] + ["".join("#" if c else "." for c in row) for row in cut]
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w") as out:
        out.write("\n".join(lines) + "\n")
    if len(sys.argv) > 1:
        from PIL import Image
        rows = [np.concatenate([np.pad(np.tile(c, (2, 2)), 3, constant_values=True) for c in looks[i:i + 5] + [np.zeros((32, 32), bool)] * max(0, 5 - len(looks[i:i + 5]))], 1) for i in range(0, len(looks), 5)]
        sheet = np.concatenate(rows)
        Image.fromarray(np.where(sheet, 60, 225).astype(np.uint8)).resize((sheet.shape[1] * 3, sheet.shape[0] * 3), 0).save(os.path.join(sys.argv[1], "patterns.png"))


if __name__ == "__main__":
    main()
