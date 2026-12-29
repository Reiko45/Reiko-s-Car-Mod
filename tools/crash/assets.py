"""Draws the Airbag Charge's picture (a letter to a pixel, 16 across), and the cloth of airbags and belts: python3 tools/crash/assets.py.

The belts and airbags themselves are parts: their shapes are in tools/models/custom_crash.py. Their sounds are in tools/sounds/crash.py.
"""
import math
import os
import random

from PIL import Image

TEXTURES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/assets/reikocars/textures/")
COLORS = {"k": 0x1E1F23, "s": 0xC9CDD4, "S": 0xF2F4F7, "d": 0x8A8F99, "D": 0x5E636D, "y": 0xF6C820, "Y": 0xFFE46A, "o": 0xC4931A, "w": 0xECEBE4, "W": 0xFFFFFF,
          "g": 0xC9C8C0, "r": 0xD62A26}
CHARGE = """
................
.........yy.....
........yYo.....
........yo......
...kkkkkykkkk...
..kSsssssssddk..
.kSsddddddddDDk.
.kSskkkkkkkkDDk.
.kSswWwgwWwgDDk.
.ksswwggwwggDDk.
.ksswWwgwWwgDDk.
.kdskkkkkkkkDDk.
.kddDDDDDDDDDDk.
..kDDDrrDDDDDk..
...kkkkkkkkkk...
................
"""


def airbag(n=64):
    """A round of woven nylon, with the seams it's sewn along and a dusting of the powder it's packed in."""
    r = random.Random(3)
    im = Image.new("RGBA", (n, n))
    for y in range(n):
        for x in range(n):
            far = math.hypot(x + 0.5 - n / 2, y + 0.5 - n / 2) / (n / 2)
            v = 238 + (2 if (x + y) % 2 else -3) + r.randint(-3, 3)
            if abs(far - 0.42) < 0.02 or abs(far - 0.86) < 0.02:
                v -= 26 if (int(math.degrees(math.atan2(y - n / 2, x - n / 2)) / 5) % 2) else 12  # (stitches)
            v -= int(10 * max(0.0, far - 0.8) / 0.2)
            im.putpixel((x, y), (v, v, max(0, v - 5), 255))
    return im


def belt(w=8, h=16):
    """Webbing, white so it can be any color: ribs along it, closer at the edges."""
    im = Image.new("RGBA", (w, h))
    for y in range(h):
        for x in range(w):
            v = 255 if x in (0, w - 1) else 214 if x % 2 else 236
            v -= 14 if (x + y) % 4 == 0 else 0
            im.putpixel((x, y), (v, v, v, 255))
    return im


if __name__ == "__main__":
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(CHARGE.strip("\n").split("\n")):
        for x, c in enumerate(row):
            if c != ".":
                rgb = COLORS[c]
                im.putpixel((x, y), (rgb >> 16, rgb >> 8 & 255, rgb & 255, 255))
    im.save(TEXTURES + "item/airbag_charge.png", optimize=True)
    airbag().save(TEXTURES + "entity/airbag.png", optimize=True)
    belt().save(TEXTURES + "entity/seat_belt.png", optimize=True)
