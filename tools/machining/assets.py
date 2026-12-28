#!/usr/bin/env python3
"""The machine shop's noises and the pictures of a blank: python3 tools/machining/assets.py  (needs numpy, Pillow and ffmpeg).

Both noises loop: everything in them goes round a whole number of times in the length of the clip."""
import os
import subprocess
import tempfile
import wave

import numpy as np
from PIL import Image

ASSETS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/assets/reikocars")
RATE = 44100
rng = np.random.default_rng(11)


def hiss(n, low, high, fall=0.0):
    """Noise between two pitches, `fall` steeper toward the top, that joins up with itself."""
    f = np.fft.rfftfreq(n, 1 / RATE)
    a = np.where((f > low) & (f < high), (np.maximum(f, 1) / low) ** -fall, 0) * rng.normal(1, 0.3, len(f))
    x = np.fft.irfft(a * np.exp(2j * np.pi * rng.random(len(f))), n)
    return x / np.abs(x).max()


def tone(n, pitch, wobble=0.0, times=1):
    """A hum at the nearest pitch that fits."""
    t = np.arange(n) / n
    k = round(pitch * n / RATE)
    return np.sin(2 * np.pi * k * t + wobble * np.sin(2 * np.pi * times * t))


def swell(n, times, deep, at=0.0):
    return 1 - deep * (0.5 + 0.5 * np.sin(2 * np.pi * (times * np.arange(n) / n + at)))


def run():
    """A motor and a train of gears."""
    n = RATE * 2
    x = 0.5 * tone(n, 60) + 0.35 * tone(n, 120, 0.4, 3) + 0.22 * tone(n, 240, 0.5, 5) + 0.1 * tone(n, 487, 0.8, 7) * swell(n, 16, 0.6)
    x += 0.07 * tone(n, 974, 0.9, 7) * swell(n, 16, 0.7) + 0.16 * hiss(n, 180, 2600, 0.6) * swell(n, 16, 0.4)
    return x


def cut():
    """Metal coming off in curls: a hiss that sings, and chatters as the work comes round."""
    n = RATE * 2
    x = 0.65 * hiss(n, 1400, 9000, 0.7) * swell(n, 34, 0.45) + 0.3 * hiss(n, 300, 1400, 0.3) * swell(n, 34, 0.7, 0.2)
    x += 0.16 * tone(n, 1870, 1.4, 9) * swell(n, 34, 0.6) + 0.09 * tone(n, 2810, 1.9, 11) * swell(n, 17, 0.8)
    for i in range(14):  # (a chip lets go)
        at = int(rng.integers(n))
        length = int(RATE * rng.uniform(0.006, 0.02))
        x = np.roll(x, -at)
        x[:length] += rng.normal(0, 0.5, length) * np.exp(-np.linspace(0, 6, length))
        x = np.roll(x, at)
    return x


def save(name, x):
    x = np.int16(x / np.abs(x).max() * 0.8 * 32767)
    with tempfile.NamedTemporaryFile(suffix=".wav") as f:
        with wave.open(f.name, "wb") as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(RATE)
            w.writeframes(x.tobytes())
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", f.name, "-c:a", "libvorbis", "-q:a", "3", "-map_metadata", "-1", "-fflags", "+bitexact",
                        "-flags:a", "+bitexact", os.path.join(ASSETS, "sounds", name + ".ogg")], check=True)


# ---------------------------------------------------------------- a blank: a round bar lying on its side, cut down bit by bit

DARK, MID, LIGHT, SHINE = (74, 80, 88), (128, 136, 145), (176, 183, 190), (226, 231, 236)
OUT = (38, 42, 48)
BLUE, GOLD = (52, 92, 170), (255, 200, 61)


def picture(name, steps):
    """`steps` is how thick it is for each of its three lengths; what's thinner than it was is bright."""
    im = np.zeros((16, 16, 4), np.uint8)
    # It runs from the bottom left to the top right: `u` along it, `v` across.
    for y in range(16):
        for x in range(16):
            u, v = (x + (15 - y)) / 2.0, (x - (15 - y)) / 2.0
            if not 2.0 <= u <= 13.0:
                continue
            i = min(2, int((u - 2.0) / 3.67))
            r = steps[i]
            if abs(v) > r + 0.01:
                continue
            cut_ = r < 3.0
            at = (v + r) / (2 * r)
            c = (LIGHT if cut_ else MID) if at < 0.35 else (SHINE if cut_ else LIGHT) if at < 0.55 else (MID if cut_ else DARK) if at > 0.8 else (LIGHT if cut_ else MID)
            if u > 12.0:
                c = SHINE if cut_ else LIGHT
            im[y, x] = (*c, 255)
    # A dark line round it.
    on = im[..., 3] > 0
    for y in range(16):
        for x in range(16):
            if not on[y, x] and any(0 <= y + a < 16 and 0 <= x + b < 16 and on[y + a, x + b] for a, b in ((0, 1), (1, 0), (0, -1), (-1, 0))):
                im[y, x] = (*OUT, 255)
    Image.fromarray(im).save(os.path.join(ASSETS, "textures/item", name + ".png"), optimize=True)


if __name__ == "__main__":
    save("machine_run", run())
    save("machine_cut", cut())
    picture("machinist_blank", (3.0, 3.0, 3.0))
    picture("machinist_blank_cut", (3.0, 2.2, 1.4))
    picture("machinist_blank_done", (2.2, 2.7, 1.4))
