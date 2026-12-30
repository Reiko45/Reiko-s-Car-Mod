"""What the paint finishes shine with, and the paint booth's flat pictures and its hiss: python3 tools/paint/assets.py [folder for a look]

paint_reflections.png is what a shiny panel mirrors. Across it is all the way round the horizon; up it are 25 bands, each from
straight down to straight up: MIRROR (chrome paint), GLEAM (a clear coat), SOFT (metallic and pearl), PLATE (what's been plated in a tank)
and SATIN (the same, dulled), each from out in the open to under a roof in five steps. A mirror's gray leaves the paint under it as it is; on the others that's black. paint_flakes.png is
the glitter in metallic paints. PaintShine.java knows this layout.

The rest is a paint booth's walls and lights, the Spray Gun's icon, and the sound it makes (which takes ffmpeg).
"""
import os
import subprocess
import sys

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "../../src/main/resources/assets/reikocars/textures/misc")
W, H, STEPS = 256, 128, 5

yaw = (np.arange(W) + 0.5) / W * 2 * np.pi
up = (np.arange(H) + 0.5) / H * 2 - 1  # -1 straight down (the first row), 1 straight up
YAW, UP = np.meshgrid(yaw, up)
ELEV = np.degrees(np.arcsin(UP))


def ramp(x, *stops):
    """Colors run through `stops`: (x, (r, g, b)), ..."""
    xs = [s[0] for s in stops]
    return np.stack([np.interp(x, xs, [s[1][i] for s in stops]) for i in range(3)], -1)


def waves(seed, most, x=YAW, start=1):
    """A line that wanders between 0 and 1 and meets itself again all the way round."""
    rng = np.random.default_rng(seed)
    total = sum(np.sin(x * k + rng.uniform(0, 6.28)) / k ** 0.8 * rng.uniform(0.6, 1) for k in range(start, most))
    return (total - total.min()) / np.ptp(total)


def blob(at, elev, wide, tall, edge=0.35):
    """1 in the middle of a rounded box in the sky, 0 outside it."""
    dx = np.abs((np.degrees(YAW) - at + 180) % 360 - 180) * np.cos(np.radians(elev)) / wide
    dy = np.abs(ELEV - elev) / tall
    return np.clip((1 - np.maximum(dx, dy)) / edge, 0, 1)


def blur(a, across, along):
    """Softened by so many degrees; round the horizon it runs on into itself."""
    for size, axis, mode in ((across / 360 * W, 1, "wrap"), (along / 180 * H, 0, "edge")):
        n = int(size * 3) + 1
        k = np.exp(-0.5 * (np.arange(-n, n + 1) / max(size, 0.3)) ** 2)
        pad = [(0, 0)] * a.ndim
        pad[axis] = (n, n)
        a = np.apply_along_axis(lambda v: np.convolve(v, k / k.sum(), "valid"), axis, np.pad(a, pad, mode=mode))
    return a


SUN = 62, 48
STRIPS = [(at, elev, wide, 4.0) for at in (0, 90, 180, 270) for elev, wide in ((34, 30), (58, 34))]


def mirrors():
    # Out of doors: a pale horizon under a blue sky, with hills along it; the ground's dark there and pales toward your feet.
    hills = 1.5 + 5.5 * waves(4, 14)
    sky = ramp(ELEV, (0, (0.9, 0.92, 0.94)), (12, (0.66, 0.74, 0.84)), (34, (0.44, 0.56, 0.76)), (90, (0.24, 0.34, 0.56)))
    cloud = np.clip(waves(9, 9) * 1.5 - 0.65 - np.abs(ELEV - 24 - 7 * waves(2, 6)) / 16, 0, 1)[..., None]
    sky = sky + (1 - sky) * cloud * 0.5
    sky = np.maximum(sky, blob(*SUN, 11, 11, 0.7)[..., None])
    ground = ramp(ELEV, (-90, (0.6, 0.58, 0.55)), (-35, (0.42, 0.4, 0.38)), (-8, (0.2, 0.19, 0.19)), (0, (0.1, 0.1, 0.11)), (10, (0.12, 0.14, 0.15)))
    out = np.where((ELEV > hills)[..., None], sky, ground)
    # Under a roof: gray walls and strip lights.
    room = ramp(ELEV, (-90, (0.42, 0.42, 0.43)), (-25, (0.3, 0.3, 0.32)), (-3, (0.12, 0.12, 0.13)), (3, (0.36, 0.37, 0.39)), (30, (0.3, 0.31, 0.33)), (90, (0.4, 0.41, 0.43)))
    for strip in STRIPS:
        room = np.maximum(room, blob(*strip, 0.3)[..., None])
    return blur(out, 0.9, 0.9), blur(room, 0.9, 0.7)


def plates():
    """What real plating mirrors: the same world, but every bit of it sharp, and nothing gray about it."""
    hills = 1.2 + 6.0 * waves(4, 22)
    far = 2.6 + 4.2 * waves(15, 30)
    sky = ramp(ELEV, (0, (1.0, 0.99, 0.95)), (9, (0.86, 0.91, 0.97)), (24, (0.55, 0.68, 0.87)), (50, (0.27, 0.41, 0.66)), (90, (0.13, 0.22, 0.42)))
    cloud = np.clip(waves(9, 13) * 1.9 - 0.8 - np.abs(ELEV - 26 - 8 * waves(2, 9)) / 13, 0, 1)[..., None]
    sky = sky + (1 - sky) * cloud * 0.75
    sky = np.maximum(sky, blob(*SUN, 10, 10, 0.6)[..., None])
    ground = ramp(ELEV, (-90, (0.78, 0.74, 0.68)), (-50, (0.55, 0.51, 0.46)), (-24, (0.32, 0.29, 0.26)), (-7, (0.13, 0.12, 0.12)), (0, (0.03, 0.03, 0.04)), (12, (0.05, 0.06, 0.07)))
    out = np.where((ELEV > hills)[..., None], sky, np.where((ELEV > far)[..., None], np.array([0.36, 0.42, 0.5]), ground))
    room = ramp(ELEV, (-90, (0.5, 0.49, 0.48)), (-35, (0.33, 0.33, 0.34)), (-4, (0.05, 0.05, 0.06)), (1, (0.05, 0.05, 0.06)), (3, (0.5, 0.52, 0.55)), (24, (0.27, 0.28, 0.31)), (50, (0.17, 0.18, 0.21)), (90, (0.34, 0.35, 0.38)))
    for strip in STRIPS:
        room = np.maximum(room, blob(*strip, 0.18)[..., None])
    return blur(out, 0.5, 0.45), blur(room, 0.5, 0.4)


def gleams():
    glow = np.where(ELEV > 1, np.interp(ELEV, (0, 20, 50, 90), (0.62, 0.42, 0.24, 0.2)), np.interp(ELEV, (-90, -20, 1), (0.05, 0.03, 0.1)))
    out = glow[..., None] * np.array([0.93, 0.97, 1.0])
    out = np.maximum(out, blob(*SUN, 13, 13, 0.75)[..., None] * np.array([1.0, 0.98, 0.93]))
    room = np.repeat(np.interp(ELEV, (-90, -5, 5, 90), (0.03, 0.03, 0.12, 0.16))[..., None], 3, -1)
    for strip in STRIPS:
        room = np.maximum(room, blob(*strip, 0.35)[..., None])
    return blur(out, 1.2, 1.2), blur(room, 1.0, 0.8)


def flakes(size=128):
    """Specks of every brightness, a few of them bright, each a bit off white its own way."""
    rng = np.random.default_rng(11)
    bright = rng.random((size, size)) ** 7
    tint = 1 - 0.3 * rng.random((size, size, 3))
    return (bright[..., None] * tint * 255).astype(np.uint8)


def wall(size=64):
    """A sheet of white enamelled steel: a seam all round, a shallow groove down the middle, and screws down the sides."""
    rng = np.random.default_rng(5)
    a, b = np.meshgrid(np.arange(size), np.arange(size))
    shade = 232 + 5 * (0.5 - b / size) + rng.normal(0, 0.8, (size, size))
    shade += np.where(np.isin(a, (31,)), -20, 0) + np.where(np.isin(a, (32,)), 10, 0)
    shade[(a == 0) | (b == 0)] = 246
    shade[(a == size - 1) | (b == size - 1)] = 186
    shade[(a == 1) | (b == 1)] += 4
    for x in (5, 26, 37, 58):
        for y in (6, 57):
            shade[y:y + 2, x:x + 2] = 172
            shade[y, x] = 206
    return np.clip(shade[..., None] * np.array([0.985, 0.995, 1.0]), 0, 255).astype(np.uint8)


def lamp(size=64):
    """Three tubes behind glass in a white frame."""
    img = wall(size).astype(float)
    a, b = np.meshgrid(np.arange(size), np.arange(size))
    glass = (a >= 7) & (a < size - 7) & (b >= 5) & (b < size - 5)
    rim = (a >= 6) & (a < size - 6) & (b >= 4) & (b < size - 4) & ~glass
    img[rim] = (120, 126, 134)
    away = np.min([np.abs(a - x) for x in (17.5, 31.5, 45.5)], axis=0)
    light = np.interp(away, (0, 2.5, 3.5, 7), (255, 255, 238, 216))
    ends = (b < 8) | (b >= size - 8)
    light = np.where(ends & (away < 3.5), 168, light)
    img[glass] = (light[..., None] * np.array([0.965, 0.985, 1.0]))[glass]
    return np.clip(img, 0, 255).astype(np.uint8)


# The Spray Gun, 16 across: its body, and the cup on top of it, which the game tints with what's in it.
GUN = """
................
.....kkkk.......
....kwllgk......
....kwllgk......
....kwllgk......
....kllggk......
.....kggk.......
.okkkkhhkkkkk...
yyhhhhhhhhhhak..
yohaaaaaaaaadk..
.okkkkkdkhaadk..
......kk.khadk..
.......k.khadk..
..........khadk.
..........khadk.
...........kkk..
"""
TONES = {"k": (38, 41, 46), "h": (222, 226, 231), "a": (170, 175, 183), "d": (112, 117, 126), "y": (236, 190, 74), "o": (166, 120, 36),
         "w": (255, 255, 255), "l": (232, 232, 232), "g": (186, 186, 186)}


def gun():
    rows = GUN.strip().splitlines()
    body, cup = np.zeros((16, 16, 4), np.uint8), np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                (cup if c in "wlg" else body)[y, x] = TONES[c] + (255,)
    return body, cup


def hiss(seconds=0.62, rate=44100):
    """Air and paint out of a small hole: noise with the bottom taken out of it, quick to start and quick to stop."""
    rng = np.random.default_rng(2)
    n = int(seconds * rate)
    f = np.fft.rfftfreq(n, 1 / rate)
    shape = np.interp(f, (0, 900, 2600, 5200, 9000, 15000, 22050), (0, 0.02, 0.5, 1.0, 0.8, 0.3, 0.05))
    noise = np.fft.irfft(np.fft.rfft(rng.normal(size=n)) * shape, n)
    t = np.arange(n) / rate
    noise *= np.clip(t / 0.03, 0, 1) * np.clip((seconds - t) / 0.16, 0, 1) ** 1.5 * (1 + 0.12 * np.sin(2 * np.pi * 31 * t))
    noise[:int(0.012 * rate)] += 0.5 * np.sin(2 * np.pi * 210 * t[:int(0.012 * rate)]) * np.std(noise)  # the trigger
    return (noise / np.abs(noise).max() * 0.6 * 32767).astype("<i2")


def booth():
    assets = os.path.join(OUT, "../..")
    for name, img in (("booth_wall", wall()), ("booth_light", lamp())):
        Image.fromarray(img).save(os.path.join(assets, "textures/block", name + ".png"), optimize=True)
    for name, img in zip(("spray_gun", "spray_gun_cup"), gun()):
        Image.fromarray(img).save(os.path.join(assets, "textures/item", name + ".png"), optimize=True)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "s16le", "-ar", "44100", "-ac", "1", "-i", "-", "-map_metadata", "-1", "-fflags", "+bitexact",
                    "-c:a", "libvorbis", "-q:a", "3", os.path.join(assets, "sounds/spray.ogg")], input=hiss().tobytes(), check=True)


def main():
    mirror, gleam, plate = mirrors(), gleams(), plates()
    soft = [blur(g, 16, 13) * k for g, k in zip(gleam, (1.5, 2.2))]
    satin = [blur(p, 22, 15) * 0.8 + 0.12 for p in plate]
    bands = []
    for out, room in (mirror, gleam, soft, plate, satin):
        bands += [out + (room - out) * i / (STEPS - 1) for i in range(STEPS)]
    sheet = np.zeros((4096, W, 3), np.uint8)
    all_ = (np.clip(np.concatenate(bands), 0, 1) * 255).round().astype(np.uint8)
    sheet[:len(all_)] = all_
    os.makedirs(OUT, exist_ok=True)
    Image.fromarray(sheet).save(os.path.join(OUT, "paint_reflections.png"), optimize=True)
    Image.fromarray(flakes()).save(os.path.join(OUT, "paint_flakes.png"), optimize=True)
    booth()
    if len(sys.argv) > 1:
        look = np.concatenate([np.concatenate([(np.clip(b[::-1], 0, 1) * 255).astype(np.uint8) for b in pair], 1) for pair in (mirror, gleam, soft, plate, satin)])
        Image.fromarray(look).resize((W * 4, H * 10)).save(os.path.join(sys.argv[1], "paint.png"))


if __name__ == "__main__":
    main()
