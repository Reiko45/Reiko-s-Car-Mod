"""Makes the sounds of nitrous that's built by hand: solenoids that click, the roar of a spray, a purge, a backfire, a bottle that lets go; and a Nitrous Bench at
work. Out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/nitrous.py [names...]
"""
import sys

import numpy as np

from driving import RATE, fade, noise, ring, save, soft, time


def nitrous_bench_roll():
    """A sheet goes round between three rollers: a groan with a rumble under it, and a tick for every turn of the handle."""
    t = time(1.6)
    speed = np.interp(t, (0, 0.2, 1.3, 1.6), (0.4, 1.0, 0.9, 0.1))
    turns = np.cumsum(speed) / RATE
    rumble = sum(a * np.sin(2 * np.pi * f * turns + 0.6 * np.sin(2 * np.pi * 5 * turns)) for f, a in ((58, 0.5), (116, 0.35), (174, 0.2)))
    groan = 0.3 * np.sin(2 * np.pi * 310 * turns + 2.2 * np.sin(2 * np.pi * 7.5 * turns)) * np.clip(np.sin(2 * np.pi * 2.5 * turns), 0, 1) ** 2
    out = rumble * 0.7 + groan + noise(t, 500, 2600) * 0.16 * (0.5 + 0.5 * np.sin(2 * np.pi * 11 * turns) ** 2)
    for at in (0.12, 0.42, 0.71, 1.0, 1.28):
        out = out + ring(t, at, [(840, 0.35), (1930, 0.25), (3300, 0.12)], 0.02)
    return soft(out, 1.2) * fade(t, 0.04, 0.25)


def nitrous_bench_pump():
    """One stroke of a hand pump: down with a grunt, and the valve clicks shut."""
    t = time(0.34)
    push = noise(t, 180, 1300) * np.exp(-((t - 0.09) / 0.055) ** 2) * 0.8
    oil = np.sin(2 * np.pi * np.cumsum(np.interp(t, (0, 0.18, 0.34), (190, 290, 280))) / RATE) * np.exp(-((t - 0.1) / 0.06) ** 2) * 0.35
    return soft(push + oil + ring(t, 0.19, [(1450, 0.5), (2600, 0.35), (720, 0.4)], 0.014), 1.2) * fade(t, 0.004, 0.08)


def nitrous_solenoid():
    """A plunger the size of a thumb, pulled up all at once."""
    t = time(0.12)
    return ring(t, 0.004, [(980, 0.7), (2150, 0.6), (3700, 0.35), (420, 0.5)], 0.010) + noise(t, 900, 6000) * 0.35 * np.exp(-t / 0.006) * fade(t, 0.001, 0.04)


def _gas(t, low, high):
    """Gas going by something: it's never quite even."""
    r = np.random.default_rng(19)
    knots = np.linspace(0, t[-1], 14)
    return noise(t, low, high) * np.interp(t, knots, r.uniform(0.82, 1.0, 14))


def nitrous_spray():
    """What it sounds like under the hood: a roar with a whistle in it. It's played again before it's over, so it comes up and dies away softly."""
    t = time(1.3)
    whistle = 0.10 * np.sin(2 * np.pi * np.cumsum(2350 + 60 * np.sin(2 * np.pi * 3.1 * t)) / RATE)
    out = _gas(t, 900, 5200) * 0.8 + noise(t, 120, 520) * 0.45 + whistle
    return soft(out, 1.1) * fade(t, 0.05, 0.28)


def nitrous_purge():
    """PSSSHHH: out of a nozzle no wider than a straw, into the open."""
    t = time(0.9)
    out = _gas(t, 2600, 11000) + noise(t, 700, 2600) * 0.3
    return soft(out * np.interp(t, (0, 0.012, 0.09, 0.62, 0.9), (0, 1.25, 0.95, 0.9, 0)), 1.2) * fade(t, 0.001, 0.12)


def nitrous_backfire():
    """All that was waiting in the intake, at once: a crack, and a boom that rolls off."""
    t = time(1.1)
    boom = np.sin(2 * np.pi * (46 * t + 26 * (1 - np.exp(-t / 0.07)) * 0.6)) * np.exp(-t / 0.20) * 1.4
    crack = noise(t, 500, 8000) * np.exp(-t / 0.018) * 1.8 + noise(t, 150, 1800) * np.exp(-t / 0.10) * 1.1
    after = noise(t, 200, 1400) * np.exp(-np.maximum(t - 0.08, 0) / 0.28) * (t > 0.05) * 0.35
    return soft(boom + crack + after, 1.9) * fade(t, 0.0004, 0.3)


def nitrous_burst():
    """A disc lets go: a clang, and then everything in the bottle on its way out, slower and slower."""
    t = time(2.4)
    pop = noise(t, 300, 7000) * np.exp(-t / 0.014) * 1.6 + ring(t, 0.001, [(620, 0.8), (1480, 0.6), (2540, 0.35)], 0.09)
    left = np.interp(t, (0, 0.02, 0.5, 2.4), (0, 1.0, 0.8, 0.0)) ** 1.3
    return soft(pop + (_gas(t, 1500, 9000) + noise(t, 250, 900) * 0.4) * left, 1.4) * fade(t, 0.0005, 0.3)


SOUNDS = {"nitrous_bench_roll": (nitrous_bench_roll, 0.55), "nitrous_bench_pump": (nitrous_bench_pump, 0.55), "nitrous_solenoid": (nitrous_solenoid, 0.6), "nitrous_spray": (nitrous_spray, 0.6),
          "nitrous_purge": (nitrous_purge, 0.75), "nitrous_backfire": (nitrous_backfire, 0.95), "nitrous_burst": (nitrous_burst, 0.85)}

if __name__ == "__main__":
    for name in sys.argv[1:] or SOUNDS:
        make, loud = SOUNDS[name]
        save(name, make(), loud)
