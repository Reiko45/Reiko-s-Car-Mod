"""The pictures the dash screen, the car key's screen and the lock pick set need: python3 tools/dash/assets.py [picture to look at them in]

The icons are white, and tinted in the game. Each is drawn on a square 64 across, much bigger and then shrunk, so their edges are smooth.
Which one is where goes by its place in ICONS: client/dash/Icon.java has them in the same order.
"""
import json
import math
import os
import sys

from PIL import Image, ImageChops, ImageDraw

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/")
ASSETS = RES + "assets/reikocars/"
SIZE = 64
BIG = 8
ACROSS = 8


class Pen:
    """Draws on a square 64 across, in white; `cut` rubs out."""

    def __init__(self):
        self.image = Image.new("L", (SIZE * BIG, SIZE * BIG), 0)
        self.draw = ImageDraw.Draw(self.image)

    def at(self, points):
        return [(x * BIG, y * BIG) for x, y in points]

    def poly(self, *points, cut=False):
        self.draw.polygon(self.at(points), fill=0 if cut else 255)
        return self

    def dot(self, x, y, r, cut=False):
        self.draw.ellipse([(x - r) * BIG, (y - r) * BIG, (x + r) * BIG, (y + r) * BIG], fill=0 if cut else 255)
        return self

    def ring(self, x, y, r, wide):
        self.draw.ellipse([(x - r) * BIG, (y - r) * BIG, (x + r) * BIG, (y + r) * BIG], outline=255, width=int(wide * BIG))
        return self

    def arc(self, x, y, r, a, b, wide):
        self.draw.arc([(x - r) * BIG, (y - r) * BIG, (x + r) * BIG, (y + r) * BIG], a, b, fill=255, width=int(wide * BIG))
        for angle in (a, b):
            m = r - wide / 2
            self.dot(x + m * math.cos(math.radians(angle)), y + m * math.sin(math.radians(angle)), wide / 2)
        return self

    def box(self, x0, y0, x1, y1, r=0, cut=False):
        self.draw.rounded_rectangle([x0 * BIG, y0 * BIG, x1 * BIG, y1 * BIG], r * BIG, fill=0 if cut else 255)
        return self

    def frame(self, x0, y0, x1, y1, r, wide):
        self.draw.rounded_rectangle([x0 * BIG, y0 * BIG, x1 * BIG, y1 * BIG], r * BIG, outline=255, width=int(wide * BIG))
        return self

    def line(self, *points, wide=6, cut=False):
        fill = 0 if cut else 255
        self.draw.line(self.at(points), fill=fill, width=int(wide * BIG), joint="curve")
        for x, y in points:
            self.dot(x, y, wide / 2, cut)
        return self

    def done(self):
        return self.image.resize((SIZE, SIZE), Image.LANCZOS)


def lock(p):
    p.arc(32, 25, 14, 180, 360, 6).line((21, 25), (21, 34)).line((43, 25), (43, 34)).box(13, 29, 51, 56, 5).dot(32, 40, 4, True).box(30, 41, 34, 49, 1, True)


def unlock(p):
    p.arc(32, 21, 14, 180, 345, 6).line((21, 21), (21, 34)).box(13, 29, 51, 56, 5).dot(32, 40, 4, True).box(30, 41, 34, 49, 1, True)


def power(p):
    p.arc(32, 34, 22, -55, 235, 6).line((32, 9), (32, 32))


def bell(p):
    p.dot(32, 26, 15).box(17, 26, 47, 43).poly((17, 38), (47, 38), (54, 48), (10, 48)).dot(32, 51, 6).box(24, 46, 40, 49, cut=False).dot(32, 11, 4)


def find(p):
    p.ring(27, 27, 18, 6).line((41, 41), (54, 54), wide=8)


def map_(p):
    p.poly((8, 15), (24, 9), (24, 49), (8, 55)).poly((26, 9), (39, 15), (39, 55), (26, 49)).poly((41, 15), (56, 9), (56, 49), (41, 55))


def phone(p):
    p.line((16, 15), (19, 31), (33, 45), (49, 48), wide=9).line((13, 12), (21, 17), wide=12).line((52, 51), (47, 43), wide=12)


def music(p):
    p.line((24, 47), (24, 14), (49, 9), (49, 41), wide=5).poly((24, 12), (49, 7), (49, 18), (24, 23)).dot(17, 48, 9).dot(42, 43, 9)


def camera(p):
    p.box(6, 18, 58, 52, 7).box(21, 11, 43, 22, 4).dot(32, 35, 13, True).ring(32, 35, 9, 4).dot(32, 35, 3)


def shield(p):
    p.poly((32, 6), (54, 14), (54, 32), (49, 45), (32, 58), (15, 45), (10, 32), (10, 14)).line((22, 32), (29, 39), (43, 23), wide=6, cut=True)


def play(p):
    p.poly((18, 9), (54, 32), (18, 55))


def pause(p):
    p.box(14, 10, 27, 54, 3).box(37, 10, 50, 54, 3)


def next_(p):
    p.poly((10, 11), (34, 32), (10, 53)).poly((30, 11), (50, 32), (30, 53)).box(49, 11, 55, 53, 1)


def previous(p):
    p.poly((54, 11), (30, 32), (54, 53)).poly((34, 11), (14, 32), (34, 53)).box(9, 11, 15, 53, 1)


def shuffle(p):
    p.line((8, 18), (20, 18), (38, 45), (48, 45), wide=5).line((8, 45), (20, 45), (38, 18), (48, 18), wide=5).poly((46, 8), (59, 18), (46, 28)).poly((46, 35), (59, 45), (46, 55))


def plus(p):
    p.line((32, 12), (32, 52), wide=8).line((12, 32), (52, 32), wide=8)


def minus(p):
    p.line((12, 32), (52, 32), wide=8)


def compass(p):
    p.ring(32, 32, 26, 4).poly((32, 11), (40, 34), (32, 30), (24, 34)).poly((32, 53), (38, 38), (32, 41), (26, 38))


def pin(p):
    p.dot(32, 25, 18).poly((15, 31), (49, 31), (32, 60)).dot(32, 25, 7, True)


def star(p):
    points = [(32 + (27 if i % 2 == 0 else 11.5) * math.sin(math.pi * i / 5), 34 - (27 if i % 2 == 0 else 11.5) * math.cos(math.pi * i / 5)) for i in range(10)]
    p.poly(*points)


def hang_up(p):
    p.arc(32, 58, 36, 218, 322, 11).line((8, 33), (7, 41), wide=12).line((56, 33), (57, 41), wide=12)


def trash(p):
    p.box(12, 14, 52, 20, 2).box(25, 8, 39, 16, 2).poly((16, 23), (48, 23), (45, 57), (19, 57)).line((27, 30), (28, 50), wide=3, cut=True).line((37, 30), (36, 50), wide=3, cut=True)


def back(p):
    p.line((40, 12), (20, 32), (40, 52), wide=8)


def car(p):
    p.poly((14, 30), (20, 15), (44, 15), (50, 30)).box(8, 28, 56, 46, 5).box(11, 42, 20, 54, 2).box(44, 42, 53, 54, 2).poly((20, 28), (24, 19), (40, 19), (44, 28), cut=True)
    p.dot(17, 37, 3.5, True).dot(47, 37, 3.5, True)


def arrow(p):
    p.poly((32, 5), (54, 57), (32, 46), (10, 57))


def record(p):
    p.ring(32, 32, 25, 4).dot(32, 32, 15)


def talk(p):
    p.box(6, 11, 58, 45, 9).poly((16, 42), (32, 42), (16, 57)).dot(20, 28, 3.6, True).dot(32, 28, 3.6, True).dot(44, 28, 3.6, True)


def add_call(p):
    phone(p)
    p.line((47, 8), (47, 26), wide=5).line((38, 17), (56, 17), wide=5)


def sound(p):
    p.poly((8, 24), (18, 24), (32, 11), (32, 53), (18, 40), (8, 40)).arc(32, 32, 14, -45, 45, 4.5).arc(32, 32, 25, -45, 45, 4.5)


def disc(p):
    p.dot(32, 32, 27).dot(32, 32, 9, True).ring(32, 32, 7, 3).arc(32, 32, 21, 200, 250, 0.1)
    for a in (0,):
        cut = Pen()
        cut.arc(32, 32, 21, 195, 255, 3).arc(32, 32, 21, 15, 75, 3)
        p.image.paste(0, mask=cut.image)
        p.draw = ImageDraw.Draw(p.image)


def flag(p):
    p.line((14, 8), (14, 57), wide=5).poly((16, 9), (54, 9), (45, 22), (54, 35), (16, 35))


def wheel(p):
    p.ring(32, 32, 26, 6).dot(32, 33, 8).line((9, 30), (55, 30), wide=6).line((32, 34), (32, 55), wide=7)


def park(p):
    p.frame(6, 6, 58, 58, 10, 5).box(22, 16, 29, 49, 1).ring(33, 26, 10.5, 6.5).box(16, 14, 22, 50, cut=True)


def call_car(p):
    """The car, and what calls it over."""
    p.poly((17, 40), (22, 28), (42, 28), (47, 40)).box(12, 38, 52, 53, 4).box(14, 50, 22, 59, 2).box(42, 50, 50, 59, 2).poly((22, 38), (25, 31), (39, 31), (42, 38), cut=True)
    p.dot(19, 45, 3, True).dot(45, 45, 3, True).arc(32, 27, 12, 215, 325, 4.5).arc(32, 27, 22, 215, 325, 4.5)


def lane(p):
    p.line((22, 8), (9, 56), wide=5).line((42, 8), (55, 56), wide=5).box(24, 34, 40, 50, 4).box(26, 28, 38, 38, 3)


def door(p):
    """A car's door, open."""
    p.poly((14, 30), (30, 9), (47, 9), (47, 55), (14, 55)).poly((22, 29), (33, 15), (41, 15), (41, 29), cut=True).box(33, 36, 42, 40, 1, True).line((53, 14), (53, 50), wide=4)


def trunk(p):
    """The car from its side, its trunk up."""
    p.poly((5, 40), (16, 36), (24, 25), (39, 25), (46, 36), (57, 37), (59, 49), (5, 49)).dot(18, 50, 7).dot(46, 50, 7).dot(18, 50, 3, True).dot(46, 50, 3, True)
    p.poly((22, 35), (27, 29), (37, 29), (41, 35), cut=True).line((45, 33), (57, 15), wide=5)


def top(p):
    """The car from its side, its top on its way down."""
    p.poly((4, 38), (17, 35), (44, 35), (57, 37), (59, 49), (5, 49)).dot(18, 50, 7).dot(46, 50, 7).dot(18, 50, 3, True).dot(46, 50, 3, True).line((18, 35), (26, 23), wide=4)
    p.arc(40, 34, 20, 215, 320, 4.5).poly((52, 12), (61, 24), (47, 25))


def lights(p):
    """A headlight, and what comes out of it."""
    p.dot(24, 32, 18).box(24, 10, 44, 54, cut=True).box(23, 14, 28, 50, 2)
    for i in range(4):
        p.line((35, 16 + i * 10.5), (57, 13 + i * 12.5), wide=5)


ICONS = [lock, unlock, power, bell, find, map_, phone, music, camera, shield, play, pause, next_, previous, shuffle, plus, minus, compass, pin, star, hang_up, trash, back,
         car, arrow, record, talk, add_call, sound, disc, flag, wheel, park, call_car, lane, door, trunk, top, lights]

TONES = {"k": (30, 32, 37), "K": (54, 57, 64), "d": (88, 93, 102), "a": (134, 140, 150), "h": (184, 190, 198), "w": (232, 236, 240),
         "b": (92, 58, 36), "B": (128, 84, 52), "n": (62, 38, 24), "y": (226, 178, 70)}

# A leather roll with three picks and a tension wrench in it.
PICKS = """
.w..............
.hw...w...ww....
..h..w...h.h....
..a..h..h.......
..a..a..a....ww.
..a..a..a....h..
..a..a..a....a..
.kkkkkkkkkkkkkk.
kBBBBBBBBBBBBBBk
kBnBBnBBnBBBBnBk
kBBBBBBBBBBBBBBk
kyyyyyyyyyyyyyyk
kBBBBBBBBBBBBBBk
kbbbbbbbbbbbbbbk
kbnnnnnnnnnnnnbk
.kkkkkkkkkkkkkk.
"""


def flat(text):
    rows = text.strip("\n").split("\n")
    out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, letter in enumerate(row):
            if letter != ".":
                out.putpixel((x, y), TONES[letter] + (255,))
    return out


def atlas():
    down = 5
    out = Image.new("RGBA", (SIZE * ACROSS, SIZE * down), (255, 255, 255, 0))
    for i, make in enumerate(ICONS):
        pen = Pen()
        make(pen)
        icon = Image.new("RGBA", (SIZE, SIZE), (255, 255, 255, 0))
        icon.putalpha(pen.done())
        out.paste(icon, (i % ACROSS * SIZE, i // ACROSS * SIZE))
    return out


if __name__ == "__main__":
    os.makedirs(ASSETS + "textures/gui", exist_ok=True)
    icons = atlas()
    icons.save(ASSETS + "textures/gui/dash_icons.png", optimize=True)
    with open(ASSETS + "textures/gui/dash_icons.png.mcmeta", "w") as f:
        f.write(json.dumps({"texture": {"blur": True}}) + "\n")
    picks = flat(PICKS)
    picks.save(ASSETS + "textures/item/lock_picks.png", optimize=True)
    with open(ASSETS + "models/item/lock_picks.json", "w") as f:
        f.write(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/lock_picks"}}, indent=2) + "\n")
    with open(RES + "data/reikocars/recipe/lock_picks.json", "w") as f:
        f.write(json.dumps({"type": "minecraft:crafting_shaped", "category": "equipment", "key": {"I": {"tag": "c:nuggets/iron"}, "L": {"tag": "c:leathers"}},
                            "pattern": ["III", "LLL"], "result": {"count": 1, "id": "reikocars:lock_picks"}}, indent=2) + "\n")
    if len(sys.argv) > 1:
        look = Image.new("RGBA", (icons.width, icons.height + 140), (28, 34, 44, 255))
        look.alpha_composite(icons)
        look.alpha_composite(picks.resize((128, 128), Image.NEAREST), (6, icons.height + 6))
        look.save(sys.argv[1])
