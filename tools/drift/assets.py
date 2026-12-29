"""Draws tire smoke and skid marks. Needs numpy and Pillow.

    python3 tools/drift/assets.py
"""
import json
import os

import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/assets/reikocars/")
PUFFS = 4


def noise(rng, size, step):
    """Smooth lumps about ``step`` pixels across, 0 to 1, that go on over the edges."""
    n = size // step
    grid = rng.random((n, n))
    at = np.arange(size) / step
    i = at.astype(int)
    f = at - i
    f = f * f * (3 - 2 * f)
    a = grid[i % n][:, i % n]
    b = grid[i % n][:, (i + 1) % n]
    c = grid[(i + 1) % n][:, i % n]
    d = grid[(i + 1) % n][:, (i + 1) % n]
    return (a * (1 - f) + b * f) * (1 - f[:, None]) + (c * (1 - f) + d * f) * f[:, None]


def puff(seed):
    """A round billow: a few balls of smoke run together, lit from above."""
    rng = np.random.default_rng(seed)
    size = 32
    y, x = np.mgrid[0:size, 0:size] + 0.5
    thick = np.zeros((size, size))
    for _ in range(9):
        angle, out = rng.random() * 2 * np.pi, rng.random() ** 0.5 * 7.5
        r = 6 + rng.random() * 5
        d = np.hypot(x - 16 - np.cos(angle) * out, y - 16 - np.sin(angle) * out)
        thick = np.maximum(thick, np.clip(1 - d / r, 0, 1) ** 0.9)
    thick *= 0.7 + 0.3 * noise(rng, size, 4)
    thick *= np.clip((15.6 - np.hypot(x - 16, y - 16)) / 8, 0, 1)
    shade = 0.80 + 0.20 * np.clip(thick * 1.1 + (16 - y) / 40, 0, 1)
    alpha = np.round(np.clip(thick * 1.15, 0, 1) * 24) / 24
    grey = np.round(shade * 255 / 5) * 5
    out = np.dstack([grey, grey, np.minimum(grey + 2, 255), alpha * 255]).clip(0, 255)
    return Image.fromarray(out.astype(np.uint8), "RGBA")


def skid():
    """Rubber off a tire's tread, all but white (it's tinted as it's drawn): darkest in its grooves' edges, and worn through in places."""
    rng = np.random.default_rng(7)
    wide, long = 16, 64
    across = np.array([0.30, 0.72, 0.95, 1.0, 0.86, 0.42, 0.90, 1.0, 1.0, 0.90, 0.42, 0.86, 1.0, 0.95, 0.72, 0.30])
    lumps = noise(rng, long, 8)[:, :wide]
    grain = rng.random((long, wide))
    streaks = rng.random(wide) * 0.16
    alpha = across * (0.74 + 0.26 * lumps) * (0.86 + 0.14 * grain) * (1 - streaks)
    alpha *= np.where(grain > 0.97, 0.55, 1.0)
    out = np.zeros((long, wide, 4))
    out[..., :3] = 235 + 20 * grain[..., None]
    out[..., 3] = np.round(alpha * 24) / 24 * 255
    return Image.fromarray(out.clip(0, 255).astype(np.uint8), "RGBA")


if __name__ == "__main__":
    os.makedirs(RES + "textures/particle", exist_ok=True)
    os.makedirs(RES + "particles", exist_ok=True)
    for i in range(PUFFS):
        puff(40 + i).save(RES + "textures/particle/tire_smoke_%d.png" % i, optimize=True)
    with open(RES + "particles/tire_smoke.json", "w") as f:
        f.write(json.dumps({"textures": ["reikocars:tire_smoke_%d" % i for i in range(PUFFS)]}, indent=2) + "\n")
    skid().save(RES + "textures/misc/skid_mark.png", optimize=True)
