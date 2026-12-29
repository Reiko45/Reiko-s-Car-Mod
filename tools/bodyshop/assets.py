"""The body shop tools' flat pictures and sounds: python3 tools/bodyshop/assets.py [folder for a look]

The icons are 16 across, drawn below a letter to a pixel, held tools hand end down on the left. spot_ring.png marks a spot on a car that
wants doing. The sounds take ffmpeg.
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
    "r": (196, 52, 40), "R": (228, 92, 62), "m": (134, 30, 28), "n": (92, 60, 32), "b": (140, 94, 52), "B": (182, 130, 78), "l": (212, 164, 108),
    "p": (214, 138, 128), "P": (236, 178, 166), "q": (170, 98, 92), "s": (120, 58, 38), "S": (160, 82, 52), "c": (38, 78, 150), "C": (76, 126, 204), "g": (62, 132, 92),
}

ICONS = {
    # A body man's hammer: a wide flat face one way, a long pick the other, on a thin handle.
    "body_hammer": """
......kkkkk.....
.....kwhhak.....
.....khhadk..kk.
......kadkkkkdhk
.......kKdaahhhk
.......kadhhkkk.
......kBnkakk...
.....kBbnkkk....
....kBbnk.kk....
...kBbnk........
..kBbnk.........
.krbnk..........
krRmk...........
krmk............
.kk.............
................
""",
    # A tin of it with its lid off, a tube of hardener's worth of pink in it, and the spreader stood in that.
    "body_filler": """
.........kkkk...
........kCCCck..
.......kCCCck...
......kCCCck....
..kkkkCCCckkk...
.kPPPpCCckpPPk..
kPPpppCckpppPPk.
kaqPPPPPPPPPqhk.
khaqqqqqqqqqadk.
khhaaaaaaaaaddk.
krRRRRRRRRRRrmk.
krRwwwwwwwwRrmk.
krRwkwkkwkwRrmk.
krRRRRRRRRRRrmk.
.kdaaaaaaaaddk..
..kkkkkkkkkkk...
""",
    # A wooden block with a grip along its top and paper wrapped round its foot.
    "sanding_block": """
................
................
......kkkkkkk...
....kkllBBBBbk..
...klBBBBBbbnk..
..klBBbbbbnnk...
..kBbnnnnnkkk...
.kkkkkkkkkkBbkk.
klllBBBBBBBBbbnk
kBBBBBBbbbbbbnnk
kwhhhhhhhhhaaadk
kSSsSSSsSSsSSssk
ksSSsSsSSSsSsssk
.kkkkkkkkkkkkkk.
................
................
""",
    # A spray can.
    "touch_up_paint": """
......kkk.......
.....kwhak......
.....kkhkk......
....khhhadk.....
...khwhhaadk....
...kkkkkkkkk....
...kRRRRrrmk....
...krRwwwrmk....
...krwCCcwmk....
...krwCCcwmk....
...krwggcwmk....
...krRwwwrmk....
...kRRRRrrmk....
...kRRrrrmmk....
...kdaaaaddk....
....kkkkkkk.....
""",
}


def icon(text):
    img = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(text.strip("\n").splitlines()):
        assert len(row) == 16, row
        for x, c in enumerate(row):
            if c != ".":
                img[y, x] = TONES[c] + (255,)
    return img


def ring(size=64):
    """A ring, broken in four, with a dot in the middle and a dark edge, so it shows on any paint."""
    a = (np.arange(size) + 0.5) / size * 2 - 1
    x, y = np.meshgrid(a, a)
    away = np.hypot(x, y)
    gap = np.minimum(np.abs(x), np.abs(y)) < 0.14

    def band(low, high):
        soft = 2.2 / size
        return np.clip((away - low) / soft, 0, 1) * np.clip((high - away) / soft, 0, 1)

    light = np.maximum(band(0.7, 0.88) * ~gap, band(-1, 0.13))
    dark = np.maximum(band(0.62, 0.96) * ~gap, band(-1, 0.21))
    img = np.zeros((size, size, 4))
    img[..., :3] = (light * 235 + 20)[..., None]
    img[..., 3] = np.maximum(light, dark * 0.55) * 255
    return img.astype(np.uint8)


def shaped(rng, n, points):
    """Noise that's as loud at each frequency as `points` say, and runs on into itself."""
    f = np.fft.rfftfreq(n, 1 / RATE)
    out = np.fft.irfft(np.fft.rfft(rng.normal(size=n)) * np.interp(f, *zip(*points)), n)
    return out / np.std(out)


def hit(seed, seconds=0.42):
    """A small hammer on a big thin panel: a click, the hammer's ring, and the panel booming a little."""
    rng = np.random.default_rng(seed)
    n = int(seconds * RATE)
    t = np.arange(n) / RATE
    tune = rng.uniform(0.94, 1.06)
    out = 1.3 * np.exp(-t * 260) * shaped(rng, n, ((0, 0.2), (1500, 1), (5000, 0.9), (12000, 0.4), (22050, 0)))
    for freq, loud, dies in ((172, 0.75, 17), (263, 0.6, 21), (415, 0.5, 24), (688, 0.42, 30), (1130, 0.34, 36), (1890, 0.25, 40), (3340, 0.3, 26), (5210, 0.18, 30)):
        out += loud * np.exp(-t * dies) * np.sin(2 * np.pi * freq * tune * t + rng.uniform(0, 6))
    return out * np.clip((seconds - t) / 0.05, 0, 1)


def spread(seconds=0.5):
    """A plastic spreader dragged through something thick, and over metal."""
    rng = np.random.default_rng(12)
    n = int(seconds * RATE)
    t = np.arange(n) / RATE
    over = np.sin(np.pi * np.clip(t / seconds, 0, 1)) ** 0.7
    scrape = shaped(rng, n, ((0, 0), (300, 0.25), (1200, 1), (2600, 0.7), (6000, 0.2), (22050, 0))) * (0.7 + 0.3 * np.sin(2 * np.pi * 31 * t))
    wet = shaped(rng, n, ((0, 0.2), (180, 1), (600, 0.5), (1500, 0), (22050, 0))) * np.clip(np.sin(2 * np.pi * 9 * t), 0, 1) ** 3
    return (0.6 * scrape + 0.7 * wet) * over


def sand(seconds=1.2):
    """Paper going to and fro over filler: a rush each way, the way back softer."""
    rng = np.random.default_rng(21)
    n = int(seconds * RATE)
    t = np.arange(n) / RATE
    stroke = np.abs(np.sin(2 * np.pi * 2.5 * t / 1.0)) ** 0.8 * (0.75 + 0.25 * np.sign(np.sin(2 * np.pi * 2.5 * t)))
    rush = shaped(rng, n, ((0, 0), (700, 0.1), (2200, 0.7), (4600, 1), (8000, 0.75), (13000, 0.3), (22050, 0)))
    grit = shaped(rng, n, ((0, 0), (200, 0.5), (500, 0.6), (1100, 0.2), (22050, 0)))
    return (rush + 0.35 * grit) * (0.12 + stroke)


def save(name, sound, loud=0.7):
    data = (sound / np.abs(sound).max() * loud * 32767).astype("<i2").tobytes()
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "s16le", "-ar", str(RATE), "-ac", "1", "-i", "-", "-map_metadata", "-1", "-fflags", "+bitexact",
                    "-c:a", "libvorbis", "-q:a", "3", os.path.join(ASSETS, "sounds", name + ".ogg")], input=data, check=True)


def main():
    pictures = {"textures/item/" + name: icon(text) for name, text in ICONS.items()}
    pictures["textures/misc/spot_ring"] = ring()
    for name, img in pictures.items():
        Image.fromarray(img).save(os.path.join(ASSETS, name + ".png"), optimize=True)
    for i in range(3):
        save(f"body_hammer{i + 1}", hit(40 + i))
    save("filler_spread", spread(), 0.5)
    save("sanding", sand(), 0.55)
    if len(sys.argv) > 1:
        look = Image.new("RGBA", (5 * 200, 200), (139, 139, 139, 255))
        for i, name in enumerate(pictures):
            look.alpha_composite(Image.fromarray(pictures[name]).resize((192, 192), 0), (i * 200 + 4, 4))
        look.save(os.path.join(sys.argv[1], "bodyshop.png"))


if __name__ == "__main__":
    main()
