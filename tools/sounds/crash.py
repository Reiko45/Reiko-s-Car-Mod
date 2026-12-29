"""Makes the sounds of a crash, and of the seat belts and airbags that make it one to walk away from, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/crash.py [names...]
"""
import sys

import numpy as np

from driving import RATE, fade, noise, ring, save, soft, time


def after(t, at, decay):
    """1 at ``at`` seconds and dying away from there; nothing before."""
    return np.where(t >= at, np.exp(-np.maximum(t - at, 0) / decay), 0)


def pieces(t, r, starts, ends, count, low, high, decay):
    """Bits of glass coming down: each a small bright ring of its own."""
    out = np.zeros(len(t))
    for at in np.sort(starts + (ends - starts) * r.random(count) ** 1.6):
        f = r.uniform(low, high)
        out += ring(t, at, [(f, 1.0), (f * r.uniform(1.4, 1.8), 0.6), (f * r.uniform(2.1, 2.7), 0.35)], decay * r.uniform(0.5, 1.5)) * r.uniform(0.15, 1.0) * (1.1 - at / t[-1])
    return out


def glass_burst():
    """A side window going: a crack like a shot, a rush, and a thousand little cubes on the road."""
    t = time(1.5)
    r = np.random.default_rng(31)
    shot = noise(t, 900, 12000) * after(t, 0.004, 0.012) * 1.5 + noise(t, 2500, 14000) * after(t, 0.012, 0.09) * 0.7
    return soft(shot + pieces(t, r, 0.01, 0.3, 46, 2600, 7400, 0.035) * 0.25 + pieces(t, r, 0.2, 1.25, 60, 3200, 8800, 0.022) * 0.17, 1.2) * fade(t, 0.001, 0.3)


def glass_crack():
    """A windshield letting go: a tick, and the cracks running off from it."""
    t = time(0.55)
    r = np.random.default_rng(32)
    out = noise(t, 1800, 11000) * after(t, 0.004, 0.006) + ring(t, 0.004, [(1430, 0.5), (3300, 0.4), (5200, 0.25)], 0.02)
    for at in 0.02 + 0.38 * np.sort(r.random(13) ** 1.5):
        out = out + noise(t, 2400, 12000) * after(t, at, 0.0035) * r.uniform(0.2, 0.7) + ring(t, at, [(r.uniform(2600, 5200), 0.25)], 0.012)
    return out * fade(t, 0.001, 0.1)


def crumple(seconds, folds, heavy, seed):
    """Sheet metal folding: a thud from the frame, then each panel groaning and popping as it goes."""
    t = time(seconds)
    r = np.random.default_rng(seed)
    out = ring(t, 0.004, [(52, 1.6 * heavy), (88, 1.2 * heavy), (143, 0.8), (331, 0.4)], 0.09 * heavy) + noise(t, 60, 900) * after(t, 0.004, 0.05 * heavy) * 1.1
    out += noise(t, 1200, 7000) * after(t, 0.004, 0.03) * 0.5
    for at in 0.01 + (seconds * 0.62) * np.sort(r.random(folds) ** 1.7):
        f = r.uniform(240, 880)
        s = np.maximum(t - at, 0)
        bend = np.sin(2 * np.pi * (f * s * (1 + r.uniform(-0.8, 0.5) * s / 0.12))) * np.exp(-s / r.uniform(0.015, 0.05)) * (t >= at)
        tin = ring(t, at, [(f * 2.3, 0.35), (f * 3.9, 0.3), (f * 6.1, 0.2)], 0.03)
        out += (bend * 0.5 + tin + noise(t, 700, 5000) * after(t, at, 0.01) * 0.4) * r.uniform(0.3, 1.0) * (1.15 - at / seconds)
    return soft(out, 1.3) * fade(t, 0.001, seconds * 0.3)


def crumple_light():
    return crumple(0.6, 7, 0.75, 33)


def crumple_heavy():
    return crumple(1.35, 24, 1.3, 34)


def airbag():
    """The charge going off, and the bag snapping full; then it breathing out."""
    t = time(1.3)
    bang = noise(t, 40, 5200) * after(t, 0.003, 0.028) * 1.8 + ring(t, 0.003, [(74, 1.4), (121, 0.9), (260, 0.4)], 0.05)
    snap = noise(t, 500, 7000) * after(t, 0.03, 0.014) * 0.9
    sigh = noise(t, 700, 4200) * np.clip((t - 0.06) / 0.06, 0, 1) * np.exp(-np.maximum(t - 0.06, 0) / 0.32) * 0.3
    return soft(bang + snap + sigh, 1.3) * fade(t, 0.001, 0.4)


def belt_click():
    """The webbing coming off its reel, and the tongue going home."""
    t = time(0.62)
    reel = noise(t, 900, 5200) * np.exp(-((t - 0.17) / 0.09) ** 2) * (0.7 + 0.3 * np.sin(2 * np.pi * 58 * t)) * 0.16
    home = 0.42
    return (reel + ring(t, home, [(1180, 0.6), (2540, 0.5), (4100, 0.35), (420, 0.4)], 0.016) + ring(t, home + 0.022, [(1620, 0.7), (3350, 0.5), (690, 0.4)], 0.02)
            + noise(t, 1500, 8000) * after(t, home + 0.022, 0.006) * 0.5) * fade(t, 0.01, 0.06)


def belt_off():
    """The button, and the reel taking it back in."""
    t = time(0.7)
    button = ring(t, 0.01, [(980, 0.6), (2130, 0.5), (3700, 0.3)], 0.016) + ring(t, 0.05, [(1500, 0.4), (2900, 0.3)], 0.014)
    reel = noise(t, 700, 4600) * np.clip((t - 0.06) / 0.05, 0, 1) * (0.65 + 0.35 * np.sin(2 * np.pi * (40 * t + 38 * t * t))) * 0.22 * (t < 0.55)
    return (button + reel + ring(t, 0.55, [(620, 0.5), (1430, 0.4), (2800, 0.25)], 0.02)) * fade(t, 0.005, 0.08)


def belt_chime():
    """Bing, bing, bing, until you put it on."""
    t = time(1.5)
    return sum(ring(t, at, [(1318, 1.0), (2637, 0.3), (3955, 0.12)], 0.2) for at in (0.005, 0.5, 0.995)) * fade(t, 0.002, 0.1)


SOUNDS = {"glass_burst": (glass_burst, 0.8), "glass_crack": (glass_crack, 0.7), "crumple_light": (crumple_light, 0.75), "crumple_heavy": (crumple_heavy, 0.95),
          "airbag": (airbag, 0.95), "belt_click": (belt_click, 0.55), "belt_off": (belt_off, 0.5), "belt_chime": (belt_chime, 0.35)}

if __name__ == "__main__":
    for name in sys.argv[1:] or SOUNDS:
        make, loud = SOUNDS[name]
        save(name, make(), loud)
