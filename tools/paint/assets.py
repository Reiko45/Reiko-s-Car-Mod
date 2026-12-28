"""What the paint finishes shine with: python3 tools/paint/assets.py [folder for a look]

paint_reflections.png is what a shiny panel mirrors. Across it is all the way round the horizon; up it are 15 bands, each from
straight down to straight up: MIRROR (chrome), GLEAM (a clear coat) and SOFT (metallic and pearl), each from out in the open to
under a roof in five steps. A mirror's gray leaves the paint under it as it is; on the others that's black. paint_flakes.png is
the glitter in metallic paints. PaintShine.java knows this layout.
"""
import os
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


def main():
    mirror, gleam = mirrors(), gleams()
    soft = [blur(g, 16, 13) * k for g, k in zip(gleam, (1.5, 2.2))]
    bands = []
    for out, room in (mirror, gleam, soft):
        bands += [out + (room - out) * i / (STEPS - 1) for i in range(STEPS)]
    sheet = np.zeros((2048, W, 3), np.uint8)
    all_ = (np.clip(np.concatenate(bands), 0, 1) * 255).round().astype(np.uint8)
    sheet[:len(all_)] = all_
    os.makedirs(OUT, exist_ok=True)
    Image.fromarray(sheet).save(os.path.join(OUT, "paint_reflections.png"), optimize=True)
    Image.fromarray(flakes()).save(os.path.join(OUT, "paint_flakes.png"), optimize=True)
    if len(sys.argv) > 1:
        look = np.concatenate([np.concatenate([(np.clip(b[::-1], 0, 1) * 255).astype(np.uint8) for b in pair], 1) for pair in (mirror, gleam, soft)])
        Image.fromarray(look).resize((W * 4, H * 6)).save(os.path.join(sys.argv[1], "paint.png"))


if __name__ == "__main__":
    main()
