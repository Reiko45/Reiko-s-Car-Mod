"""The welding tools' flat pictures and sounds: python3 tools/welding/assets.py [folder for a look]

The icons are 16 across, drawn below a letter to a pixel. The mask someone wears is a helmet's picture (64 by 32, here 4 times as fine).
glow.png is the light round an arc, spark.png one end of a spark's streak. The sounds take ffmpeg.
"""
import os
import subprocess
import sys

import numpy as np
from PIL import Image

ASSETS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/assets/reikocars")
RATE = 44100

TONES = {
    "k": (32, 35, 40), "K": (52, 56, 63), "d": (84, 90, 99), "a": (128, 135, 144), "h": (178, 184, 192), "w": (226, 230, 235),
    "r": (196, 52, 40), "R": (228, 92, 62), "m": (134, 30, 28), "y": (238, 186, 60), "Y": (255, 222, 122), "o": (190, 128, 34),
    "g": (28, 74, 52), "G": (62, 132, 92), "b": (38, 78, 150), "B": (76, 126, 204), "n": (24, 48, 98), "c": (176, 104, 62), "C": (214, 146, 96),
}

ICONS = {
    # A red body, a side handle, a guard and the disk.
    "angle_grinder": """
................
..........kkk...
.........kRrrk..
........kRrrrmk.
.......kRrrrmk..
......kRrrrmk...
...kk.krrrmk....
..kKKkdarmk.....
.kKKkkadkk......
.kKk.khdk.......
..k.khwhak......
...kwhahwhk.....
..khhakkahhk....
..khakyykahk....
...khhakhhk.....
....kkkkkk......
""",
    # A power pack on wheels, its lead, and the torch it goes to.
    "welder": """
................
....kkkkkk......
...kd....dk.....
..kkkkkkkkkk....
.kYyyyyyyyyok...
.kyKKKKyyRrok...
.kyKGGKyyyyok...
.kyKKKKyywyok.kk
.kyyyyyyyyyokkhk
.kykykykykyokkwk
.kykykykykyok.kk
.koooooooook.kdk
.kkkkkkkkkkkkKk.
..kak...kakkKk..
..kkk...kkkkk...
................
""",
    # What a welder's held by: an insulated grip on its lead, and jaws with a rod in them.
    "welder_held": """
.............kk.
............kCck
...........kCck.
..........kCck..
.........kCck...
........kCck....
....kkkkCck.....
....kwhkak......
.....kkahak.....
......kyahhk....
.....kyYkkkk....
....kyYokk......
...kyYok........
.kkyYok.........
kKkyok..........
kKKkk...........
""",
    "welding_rod": """
...........kk...
..........kCck..
.........kCck.k.
........kCck.kCk
.......kCck.kCck
......kCck.kCck.
.....kCck.kCck.k
....kCck.kCck.kC
...kCck.kCck.kCc
..kCck.kCck.kCck
.khck.kCck.kCck.
khak.kCck.kCck..
.kk.khck.kCck...
...khak.khck....
....kk.khak.....
........kk......
""",
    "welding_mask": """
................
....kkkkkkkk....
..kkKddddddKkk..
.kKddaaaaaaddKk.
.kKdkkkkkkkkdKk.
.kKkGggggggGkKk.
.kKkgGgggggwkKk.
.kKkggggggwgkKk.
.kKkkkkkkkkkkKk.
.kKKdddddddKKKk.
..kKddddddddKk..
..kKKdddddKKKk..
...kKkkkkkkKk...
...kKKkkkkKKk...
....kkKKKKkk....
......kkkk......
""",
    # A slice across a car: sills, floor, doorposts and roof.
    "body_section": """
................
....kkkkkkkk....
...kwwwwwwwwk...
..kwhkkkkkkhak..
..khk......khak.
.khak......kahk.
.khk........khk.
.khk........khk.
kwhak......kahak
khhak......kahak
khhak......kahak
khhakkkkkkkkahak
khhaaaaaaaaaahak
kahhhhhhhhhhhhdk
.kddddddddddddk.
..kkkkkkkkkkkk..
""",
}


def icon(text):
    """(Held tools are drawn hand end down on the left, as the game holds them.)"""
    img = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(text.strip("\n").splitlines()):
        assert len(row) == 16, row
        for x, c in enumerate(row):
            if c != ".":
                img[y, x] = TONES[c] + (255,)
    return img


def mask():
    """Worn: a dark shell over the face and round to the ears, a window to look through, and a band round the head."""
    k = 4
    img = np.zeros((32 * k, 64 * k, 4), float)
    rng = np.random.default_rng(3)

    def fill(x0, y0, x1, y1, color, a=255):
        img[int(y0 * k):int(y1 * k), int(x0 * k):int(x1 * k)] = (*color, a)

    shell, edge, dark = (58, 62, 70), (92, 98, 108), (34, 37, 42)
    # The head's box: right side 0-8, front 8-16, left 16-24, back 24-32, from 8 down to 16; its top is at (8, 0).
    fill(8, 8, 16, 16, shell)
    for x0, x1 in ((3.5, 8), (16, 20.5)):
        fill(x0, 9, x1, 16, shell)
    for x in (3.5, 20.25):
        fill(x, 9, x + 0.25, 16, edge)
    fill(0, 10, 32, 11, dark)                 # the band
    for x0, x1 in ((3.5, 8), (16, 20.5)):     # and what it's hinged on
        fill(x0, 9.5, x1, 12, shell)
    for x in (5, 17.5):
        fill(x, 10, x + 1.5, 11.5, edge)
        fill(x + 0.5, 10.5, x + 1, 11, dark)
    fill(8, 4.5, 16, 8, shell)                # over the brow
    fill(8, 4.5, 16, 4.75, edge)
    fill(8, 8, 16, 8.25, edge)
    fill(8, 15.75, 16, 16, dark)
    fill(8.5, 13.5, 15.5, 13.75, dark)
    fill(8.5, 14.25, 15.5, 14.5, dark)
    fill(16, 0, 24, 8, dark, 0)
    # The window stands out from it, on the box that's a little bigger, 32 further along.
    fill(41, 9.25, 47, 12.75, edge)
    fill(41.25, 9.5, 46.75, 12.5, dark)
    fill(41.5, 9.75, 46.5, 12.25, (26, 70, 48))
    for i in range(10):
        img[int(9.75 * k) + i, int(41.5 * k) + 13 - i:int(41.5 * k) + 16 - i, :3] = (78, 150, 108)
    fill(40, 8, 48, 8.5, shell)
    fill(40, 8.5, 48, 8.75, dark)
    seen = img[..., 3] > 0
    img[..., :3] += (rng.normal(0, 2.2, img.shape[:2]) * seen)[..., None]
    return np.clip(img, 0, 255).astype(np.uint8)


def glow(size=64):
    a = (np.arange(size) + 0.5) / size * 2 - 1
    away = np.hypot(*np.meshgrid(a, a))
    angle = np.arctan2(*np.meshgrid(a, a))
    light = np.clip(1 - away, 0, 1) ** 2.2 + 1.2 * np.exp(-(away / 0.12) ** 2)
    light += 0.35 * np.clip(1 - away, 0, 1) ** 1.5 * np.abs(np.cos(angle * 3)) ** 24
    light = np.clip(light, 0, 1)
    img = np.zeros((size, size, 4), np.uint8)
    img[..., :3] = 255
    img[..., 3] = (light * 255).astype(np.uint8)
    return img


def spark(size=8):
    a = (np.arange(size) + 0.5) / size * 2 - 1
    light = np.clip(1.25 - np.hypot(*np.meshgrid(a, a)) * 1.2, 0, 1)
    img = np.zeros((size, size, 4), np.uint8)
    img[..., :3] = 255
    img[..., 3] = (light * 255).astype(np.uint8)
    return img


def shaped(rng, n, points):
    """Noise that's as loud at each frequency as `points` say, and runs on into itself."""
    f = np.fft.rfftfreq(n, 1 / RATE)
    out = np.fft.irfft(np.fft.rfft(rng.normal(size=n)) * np.interp(f, *zip(*points)), n)
    return out / np.std(out)


def whole(freq, seconds):
    """`freq`, near enough, going round a whole number of times in the loop."""
    return round(freq * seconds) / seconds


def grind(seconds=1.6):
    rng = np.random.default_rng(6)
    n = int(seconds * RATE)
    t = np.arange(n) / RATE
    bite = 1 + 0.25 * np.sin(2 * np.pi * whole(7, seconds) * t) + 0.18 * np.sin(2 * np.pi * whole(17, seconds) * t + 1)
    out = 0.55 * shaped(rng, n, ((0, 0), (900, 0.05), (2600, 0.7), (4300, 1), (7500, 0.55), (12000, 0.2), (22050, 0))) * bite
    wobble = 0.6 * np.sin(2 * np.pi * whole(5, seconds) * t)
    for freq, loud in ((182, 0.5), (364, 0.55), (728, 0.3), (1092, 0.22), (2184, 0.2), (3276, 0.16)):
        out += loud * np.sin(2 * np.pi * whole(freq, seconds) * t + wobble * freq / 364)
    return out


def arc(seconds=1.8):
    """A transformer's hum under a crackle that never quite repeats."""
    rng = np.random.default_rng(9)
    n = int(seconds * RATE)
    t = np.arange(n) / RATE
    crackle = np.zeros(n)
    at = 0.0
    while at < seconds:
        at += rng.exponential(1 / 95)
        size = int(RATE * rng.uniform(0.002, 0.009))
        start = int(at * RATE)
        where = (start + np.arange(size)) % n
        crackle[where] += rng.uniform(0.25, 1.0) ** 2 * np.exp(-np.arange(size) / size * 5)
    out = shaped(rng, n, ((0, 0), (400, 0.15), (1400, 0.8), (3500, 1), (8000, 0.8), (14000, 0.35), (22050, 0))) * (0.12 + 1.5 * crackle)
    for freq, loud in ((120, 0.16), (240, 0.12), (360, 0.07), (600, 0.04)):
        out += loud * np.sin(2 * np.pi * whole(freq, seconds) * t)
    return out


def meet(seconds=0.9):
    rng = np.random.default_rng(4)
    n = int(seconds * RATE)
    t = np.arange(n) / RATE
    out = np.zeros(n)
    for start, loud, tune in ((0.0, 1.0, 1.0), (0.11, 0.55, 1.22)):
        s = np.clip(t - start, 0, None)
        on = t >= start
        for freq, part, dies in ((148, 1.0, 9), (311, 0.7, 8), (523, 0.5, 10), (871, 0.35, 13), (1420, 0.25, 17), (2310, 0.16, 24)):
            out += on * loud * part * np.exp(-s * dies) * np.sin(2 * np.pi * freq * tune * s)
        out += on * loud * 0.8 * np.exp(-s * 60) * shaped(rng, n, ((0, 0.4), (1500, 1), (6000, 0.6), (22050, 0)))
    return out * np.clip((seconds - t) / 0.1, 0, 1)


def save(name, sound, loud=0.7):
    data = (sound / np.abs(sound).max() * loud * 32767).astype("<i2").tobytes()
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "s16le", "-ar", str(RATE), "-ac", "1", "-i", "-", "-map_metadata", "-1", "-fflags", "+bitexact",
                    "-c:a", "libvorbis", "-q:a", "3", os.path.join(ASSETS, "sounds", name + ".ogg")], input=data, check=True)


def main():
    pictures = {"textures/item/" + name: icon(text) for name, text in ICONS.items()}
    pictures["textures/item/angle_grinder"] = pictures["textures/item/angle_grinder"].transpose(1, 0, 2)
    pictures["textures/models/armor/welding_mask_layer_1"] = mask()
    pictures["textures/misc/glow"] = glow()
    pictures["textures/particle/metal_spark"] = spark()
    for name, img in pictures.items():
        path = os.path.join(ASSETS, name + ".png")
        os.makedirs(os.path.dirname(path), exist_ok=True)
        Image.fromarray(img).save(path, optimize=True)
    save("angle_grinder", grind(), 0.55)
    save("welder_arc", arc(), 0.7)
    save("halves_meet", meet())
    if len(sys.argv) > 1:
        look = Image.new("RGBA", (6 * 200, 200 + 400), (139, 139, 139, 255))
        for i, name in enumerate(ICONS):
            big = Image.fromarray(pictures["textures/item/" + name]).resize((192, 192), 0)
            look.alpha_composite(big, (i * 200 + 4, 4))
        look.alpha_composite(Image.fromarray(pictures["textures/models/armor/welding_mask_layer_1"]).resize((768, 384), 0), (4, 208))
        look.save(os.path.join(sys.argv[1], "welding.png"))


if __name__ == "__main__":
    main()
