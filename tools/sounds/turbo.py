"""Makes the sounds of turbos that are built by hand: the whistle of one spinning up, what lets go when the driver does, and what goes wrong; and a Turbo Bench at
work. Out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/turbo.py [names...]
"""
import sys

import numpy as np

from driving import RATE, fade, noise, ring, save, soft, time


def turbo_whine():
    """A wheel going round faster than anything ought to: a thin whistle with a breath of air behind it. It loops, and it's bent to how fast that is."""
    t = time(2.0)  # (whole numbers of everything in it, so the end meets the beginning)
    out = np.zeros(len(t))
    for hz, loud in ((1900, 0.5), (3800, 0.22), (2850, 0.10), (5700, 0.06)):
        out += loud * np.sin(2 * np.pi * hz * t + 0.7 * np.sin(2 * np.pi * 3 * t) + 0.3 * np.sin(2 * np.pi * 11 * t))
    air = noise(t, 1500, 5200)  # (which runs on into itself, the way it's made)
    return out + 0.10 * air


def turbo_flutter():
    """Nothing to let it out: the air's chopped up by the wheel on its way back through it. Stu-tu-tu-tu."""
    t = time(0.85)
    out = np.zeros(len(t))
    at, gap = 0.0, 0.052
    i = 0
    while at < 0.72:
        k = np.clip((t - at) / 0.004, 0, 1) * np.exp(-np.clip(t - at, 0, None) / 0.021) * (t >= at)
        loud = (1 - at / 0.85) ** 1.2
        out += k * loud * (noise(t, 500, 2600) * 0.8 + 0.5 * np.sin(2 * np.pi * (520 - 160 * at) * t))
        at += gap
        gap *= 1.07
        i += 1
    return soft(out, 1.4) * fade(t, 0.001, 0.1)


def turbo_recirculate():
    """Round again, behind closed doors: a short puff."""
    t = time(0.45)
    breath = np.clip(t / 0.02, 0, 1) * np.exp(-t / 0.10)
    return noise(t, 300, 1700) * breath * fade(t, 0.002, 0.12)


def turbo_blow_off():
    """Pssshhh, straight out, with a bit of a chirp where the valve opens."""
    t = time(0.9)
    breath = np.clip(t / 0.012, 0, 1) * (0.65 * np.exp(-t / 0.13) + 0.35 * np.exp(-t / 0.3))
    chirp = np.sin(2 * np.pi * np.cumsum(np.interp(t, (0, 0.08, 0.9), (2600, 1700, 1100))) / RATE) * np.exp(-t / 0.05) * 0.35
    return soft((noise(t, 1400, 7800) + 0.5 * noise(t, 500, 1600)) * breath * 1.2 + chirp, 1.3) * fade(t, 0.001, 0.2)


def turbo_bang():
    """Fuel going off in the exhaust, where it has no business to be."""
    t = time(0.38)
    crack = noise(t, 200, 5200) * np.exp(-t / 0.018) * 1.6
    thump = np.sin(2 * np.pi * np.cumsum(np.interp(t, (0, 0.05, 0.38), (190, 95, 60))) / RATE) * np.exp(-t / 0.07) * 1.3
    return soft(crack + thump + noise(t, 100, 900) * np.exp(-t / 0.09) * 0.6, 1.8) * fade(t, 0.0005, 0.12)


def turbo_pipe_off():
    """A hose lets go of its pipe: a pop, and all the air at once."""
    t = time(1.1)
    pop = np.sin(2 * np.pi * np.cumsum(np.interp(t, (0, 0.03, 1.1), (420, 170, 120))) / RATE) * np.exp(-t / 0.03) * 1.6
    rush = noise(t, 350, 4200) * np.clip(t / 0.006, 0, 1) * (np.exp(-t / 0.07) + 0.4 * np.exp(-t / 0.35))
    flap = 1 + 0.6 * np.sin(2 * np.pi * 34 * t) * np.exp(-t / 0.5)
    return soft(pop + rush * flap, 1.4) * fade(t, 0.0005, 0.3)


def turbo_burst():
    """A wheel comes apart at a hundred thousand revs: one great bang, then the bits, then nothing."""
    t = time(1.6)
    r = np.random.default_rng(31)
    out = noise(t, 200, 8000) * np.exp(-t / 0.02) * 1.8 + ring(t, 0.0, [(410, 0.9), (1130, 0.8), (2470, 0.6), (4310, 0.4)], 0.13)
    whine = np.sin(2 * np.pi * np.cumsum(np.interp(t, (0, 0.9, 1.6), (3400, 500, 90))) / RATE) * np.exp(-t / 0.3) * 0.35
    at = 0.05
    while at < 1.0:
        hz = r.uniform(1500, 5200)
        out = out + ring(t, at, [(hz, 0.5), (hz * 1.47, 0.35), (hz * 2.13, 0.2)], r.uniform(0.012, 0.05)) * r.uniform(0.2, 0.8) * (1 - at / 1.1)
        at += r.uniform(0.02, 0.06) * (1 + 2 * at)
    return soft(out + whine, 1.4) * fade(t, 0.0005, 0.35)


def turbo_bench_cut():
    """A little lathe takes a wheel down to size."""
    t = time(1.6)
    speed = np.interp(t, (0, 0.2, 1.2, 1.6), (0.3, 1.0, 1.0, 0.15))
    turns = np.cumsum(speed) / RATE
    motor = sum(a * np.sin(2 * np.pi * f * turns) for f, a in ((172, 0.4), (344, 0.28), (688, 0.16), (1720, 0.08)))
    biting = np.interp(t, (0.22, 0.3, 1.08, 1.18), (0, 1, 1, 0))
    curl = 0.7 + 0.3 * np.sin(2 * np.pi * 17 * turns)
    return soft(motor * 0.6 + (noise(t, 2400, 9000) * 0.5 + 0.2 * np.sin(2 * np.pi * 2150 * turns + np.sin(2 * np.pi * 23 * turns))) * biting * curl, 1.1) * fade(t, 0.05, 0.25)


def turbo_bench_grind():
    """A touch of a little grinding bit, on one side."""
    t = time(0.42)
    buzz = sum(np.sin(2 * np.pi * f * t) / (i + 1) for i, f in enumerate((410, 820, 1230, 1640))) * 0.25
    touch = np.interp(t, (0.05, 0.09, 0.26, 0.33), (0, 1, 1, 0))
    return (buzz * np.interp(t, (0, 0.04, 0.34, 0.42), (0.2, 1, 1, 0)) + noise(t, 3200, 9500) * touch * 0.8) * fade(t, 0.01, 0.06)


SOUNDS = {"turbo_whine": (turbo_whine, 0.5), "turbo_flutter": (turbo_flutter, 0.8), "turbo_recirculate": (turbo_recirculate, 0.6), "turbo_blow_off": (turbo_blow_off, 0.85),
          "turbo_bang": (turbo_bang, 0.95), "turbo_pipe_off": (turbo_pipe_off, 0.95), "turbo_burst": (turbo_burst, 0.98), "turbo_bench_cut": (turbo_bench_cut, 0.55),
          "turbo_bench_grind": (turbo_bench_grind, 0.45)}

if __name__ == "__main__":
    for name in sys.argv[1:] or SOUNDS:
        make, loud = SOUNDS[name]
        save(name, make(), loud)
