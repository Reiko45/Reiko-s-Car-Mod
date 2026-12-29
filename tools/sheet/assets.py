"""The sheets' flat pictures and the Sheet Metal Bench's sounds: python3 tools/sheet/assets.py [folder for a look]

The sounds take ffmpeg.
"""
import os
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../sounds"))
from driving import RATE, fade, noise, ring, save, time  # noqa: E402

ASSETS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/assets/reikocars")

# A sheet lying down with one corner turned up: k its edge, then from its darkest to its lightest.
SHEET = """
................
................
.........kkkk...
......kkkhwwk...
...kkkaahhhwhk..
.kkaaaaaaahhwk..
kbaaaaaahhaahhk.
kbbaaahhhaaaahk.
.kbbahhhaaaaaahk
.kcbbhaaaaaaabbk
..kcbbaaaaabbkk.
..kccbbaabbkk...
...kccbbkkk.....
....kkkk........
................
................
"""
METALS = {
    "steel_sheet": {"k": (52, 56, 64), "c": (98, 104, 113), "b": (124, 130, 139), "a": (150, 156, 165), "h": (182, 188, 196), "w": (226, 230, 235)},
    "copper_sheet": {"k": (84, 38, 24), "c": (138, 68, 42), "b": (166, 86, 54), "a": (196, 108, 68), "h": (226, 142, 98), "w": (250, 198, 160)},
    "alloy_sheet": {"k": (84, 90, 100), "c": (140, 148, 160), "b": (168, 176, 187), "a": (196, 203, 212), "h": (220, 226, 233), "w": (247, 249, 252)},
}


def icon(tones):
    img = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(SHEET.strip("\n").splitlines()):
        assert len(row) == 16, row
        for x, c in enumerate(row):
            if c != ".":
                img[y, x] = tones[c] + (255,)
    return img


def looped(seconds, points, seed):
    n = int(seconds * RATE)
    f = np.fft.rfftfreq(n, 1 / RATE)
    out = np.fft.irfft(np.fft.rfft(np.random.default_rng(seed).standard_normal(n)) * np.interp(f, *zip(*points)), n)
    return out / np.std(out)


def roll():
    """A sheet going back and forth between two steel wheels: a low rumble and a thin singing, that runs on into itself."""
    n = 2 * RATE
    t = np.arange(n) / RATE
    rumble = looped(2.0, ((0, 0), (60, 0.6), (140, 1.0), (320, 0.5), (700, 0.12), (22050, 0)), 11)
    sing = looped(2.0, ((0, 0), (1500, 0.0), (1900, 0.8), (2050, 0.2), (3150, 0.7), (3300, 0.1), (5200, 0.25), (22050, 0)), 12)
    turn = 0.72 + 0.28 * np.sin(2 * np.pi * 4 * t)
    return rumble * turn + 0.34 * sing * (0.6 + 0.4 * np.sin(2 * np.pi * 2.5 * t + 1))


def snip():
    """Two bites of a big pair of snips through thin metal."""
    t = time(0.62)
    out = np.zeros(len(t))
    for at, loud in ((0.03, 1.0), (0.29, 0.85)):
        bite = np.clip((t - at) / 0.15, 0, 1) * (t < at + 0.17) * (t > at)
        out += noise(t, 1800, 9000) * bite * 0.8 * loud
        out += ring(t, at + 0.17, [(2450, 0.7), (3900, 0.5), (6100, 0.3), (430, 0.6)], 0.03) * loud
    return out


def press():
    """A brake coming down on a sheet: a thump, the metal giving, and a little ring from it."""
    t = time(0.7)
    out = ring(t, 0.02, [(95, 1.2), (180, 0.7), (640, 0.3)], 0.07)
    out += ring(t, 0.05, [(520, 0.4), (1130, 0.35), (1870, 0.3), (3050, 0.16)], 0.16)
    give = np.exp(-np.maximum(t - 0.03, 0) / 0.05) * (t > 0.03)
    return out + noise(t, 300, 3200) * give * 0.5


def main():
    look = []
    for name, tones in METALS.items():
        im = Image.fromarray(icon(tones))
        im.save(os.path.join(ASSETS, "textures/item", name + ".png"), optimize=True)
        with open(os.path.join(ASSETS, "models/item", name + ".json"), "w") as f:
            f.write('{\n  "parent": "minecraft:item/generated",\n  "textures": {\n    "layer0": "reikocars:item/%s"\n  }\n}\n' % name)
        look.append(im.resize((192, 192), 0))
    save("sheet_roll", roll(), 0.5)
    save("sheet_snip", snip(), 0.6)
    save("sheet_press", press(), 0.75)
    if len(sys.argv) > 1:
        sheet = Image.new("RGBA", (600, 200), (139, 139, 139, 255))
        for i, im in enumerate(look):
            sheet.alpha_composite(im, (i * 200 + 4, 4))
        sheet.save(os.path.join(sys.argv[1], "sheets.png"))


if __name__ == "__main__":
    main()
