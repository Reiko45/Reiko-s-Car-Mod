"""Makes the sounds of gears that are cut and gears that break, and of an engine that knocks, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/gears.py [names...]
"""
import sys

import numpy as np

from driving import fade, noise, ring, save, soft, time


def gear_strip():
    """A bang from under the floor, then the teeth that came off going round and out of the bottom."""
    t = time(1.5)
    r = np.random.default_rng(21)
    out = ring(t, 0.005, [(74, 1.3), (131, 1.0), (262, 0.6), (870, 0.4), (1740, 0.3)], 0.09) + noise(t, 300, 6000) * np.exp(-t / 0.03) * 1.5
    at = 0.09
    while at < 1.15:
        hz = r.uniform(700, 1900)
        out = out + ring(t, at, [(hz, 0.5), (hz * 1.62, 0.35), (hz * 2.71, 0.22), (hz * 0.24, 0.5)], r.uniform(0.016, 0.05)) * r.uniform(0.35, 1.0) * (1 - at / 1.35)
        at += r.uniform(0.025, 0.05) * (1 + 2.6 * at)
    return soft(out, 1.3) * fade(t, 0.001, 0.3)


def knock():
    """Marbles in a tin can: each cylinder that goes off early rings the block."""
    t = time(0.55)
    r = np.random.default_rng(22)
    out = noise(t, 3000, 8000) * 0.02
    for i in range(9):
        at = 0.012 + i * 0.052 + r.uniform(-0.006, 0.006)
        loud = r.uniform(0.45, 1.0) * np.interp(i, (0, 2, 6, 8), (0.7, 1, 1, 0.5))
        out = out + ring(t, at, [(3150 * r.uniform(0.97, 1.03), 0.7), (5900, 0.55), (7700, 0.3), (1480, 0.3)], 0.011) * loud
    return out * fade(t, 0.002, 0.08)


def gear_cut():
    """A cutter getting up to speed, hobbing its way round a gear, and stopping."""
    t = time(1.8)
    speed = np.interp(t, (0, 0.25, 1.35, 1.8), (0.25, 1.0, 1.0, 0.2))
    turns = np.cumsum(speed) / 44100 if len(t) > 44100 * 1.5 else np.cumsum(speed) / (len(t) / 1.8)
    motor = sum(a * np.sin(2 * np.pi * f * turns) for f, a in ((118, 0.4), (236, 0.3), (472, 0.18), (944, 0.1)))
    biting = np.interp(t, (0.2, 0.32, 1.25, 1.4), (0, 1, 1, 0))
    teeth = (0.5 + 0.5 * np.sin(2 * np.pi * 31 * turns)) ** 3
    cut = (noise(t, 900, 4200) * 0.55 + noise(t, 2600, 8000) * 0.35) * teeth * biting + 0.22 * np.sin(2 * np.pi * 1310 * turns + 1.5 * np.sin(2 * np.pi * 31 * turns)) * biting
    return soft(motor * 0.7 + cut, 1.1) * fade(t, 0.06, 0.25)


SOUNDS = {"gear_strip": (gear_strip, 0.95), "knock": (knock, 0.6), "gear_cut": (gear_cut, 0.6)}

if __name__ == "__main__":
    for name in sys.argv[1:] or SOUNDS:
        make, loud = SOUNDS[name]
        save(name, make(), loud)
