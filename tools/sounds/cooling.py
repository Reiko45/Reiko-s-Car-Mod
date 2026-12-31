"""Makes the sounds of cooling that's built by hand: a radiator's fan, and a coolant hose bursting; and a Cooling Bench at work. Out of nothing but sums. Needs numpy
and ffmpeg.

    python3 tools/sounds/cooling.py [names...]
"""
import sys

import numpy as np

from driving import RATE, fade, noise, ring, save, soft, time


def cooling_bench_cut():
    """A saw with fine teeth goes through a lot of thin fins, and a tube at a time."""
    t = time(1.4)
    speed = np.interp(t, (0, 0.18, 1.1, 1.4), (0.3, 1.0, 0.9, 0.1))
    turns = np.cumsum(speed) / RATE
    motor = sum(a * np.sin(2 * np.pi * f * turns) for f, a in ((118, 0.4), (236, 0.28), (472, 0.14)))
    biting = np.interp(t, (0.22, 0.3, 0.98, 1.05), (0, 1, 1, 0))
    fins = 0.35 + 0.65 * (np.sin(2 * np.pi * 34 * turns) > -0.2)
    teeth = np.sin(2 * np.pi * 1870 * turns + 1.1 * np.sin(2 * np.pi * 57 * turns)) * 0.25 + noise(t, 2200, 8200) * 0.55
    return soft(motor * 0.5 + teeth * biting * fins, 1.2) * fade(t, 0.04, 0.25)


def cooling_bench_bend():
    """Four taps with a hammer on sheet metal, each a bit higher than the one before."""
    t = time(1.3)
    out = np.zeros(len(t))
    for i, at in enumerate((0.02, 0.28, 0.52, 0.80)):
        up = 1.0 + 0.045 * i
        out = out + ring(t, at, [(640 * up, 0.7), (1490 * up, 0.5), (2630 * up, 0.35), (4100 * up, 0.18)], 0.075) * (0.7 + 0.1 * i)
        s = np.clip(t - at, 0, None)
        out = out + (t >= at) * noise(t, 300, 4000) * np.exp(-s / 0.012) * 0.8
    return soft(out, 1.3) * fade(t, 0.001, 0.2)


def cooling_bench_solder():
    """A stick of solder touches hot brass, runs in, and hisses."""
    t = time(0.75)
    r = np.random.default_rng(5)
    spits = np.repeat(r.random(int(len(t) / 260) + 1) ** 3, 260)[:len(t)]
    hiss = noise(t, 2600, 9800) * (0.25 + 0.75 * spits) * np.interp(t, (0, 0.03, 0.2, 0.75), (0, 1, 0.55, 0))
    run = np.sin(2 * np.pi * np.cumsum(np.interp(t, (0, 0.14), (520, 260))) / RATE) * np.exp(-t / 0.05) * 0.35
    return soft(hiss + run, 1.2) * fade(t, 0.004, 0.2)


def cooling_fan():
    """Blades and a motor, and a lot of air. It loops, so there are whole numbers of everything in it."""
    t = time(2.0)
    chop = 0.72 + 0.28 * np.sin(2 * np.pi * 84 * t)
    out = noise(t, 260, 2400) * 0.55 * chop
    for hz, loud in ((42, 0.10), (84, 0.34), (168, 0.26), (252, 0.13), (504, 0.07), (1176, 0.05)):
        out = out + loud * np.sin(2 * np.pi * hz * t + 0.25 * np.sin(2 * np.pi * 3 * t))
    return out


def cooling_burst():
    """Bang, and then it all comes out: a roar of steam that runs down to a dribble."""
    t = time(2.6)
    bang = noise(t, 80, 3800) * np.exp(-t / 0.035) * 1.9 + np.sin(2 * np.pi * (120 - 60 * np.clip(t / 0.12, 0, 1)) * t) * np.exp(-t / 0.09) * 1.5
    steam = noise(t, 1400, 9000) * np.interp(t, (0, 0.03, 0.5, 1.6, 2.6), (0, 1.0, 0.75, 0.2, 0))
    wet = noise(t, 300, 1300) * np.interp(t, (0, 0.1, 0.9, 2.6), (0, 0.5, 0.3, 0)) * (0.6 + 0.4 * np.sin(2 * np.pi * 13 * t + 3 * np.sin(2 * np.pi * 1.7 * t)))
    return soft(bang + steam * 0.8 + wet, 1.5) * fade(t, 0.0005, 0.4)


SOUNDS = {"cooling_bench_cut": (cooling_bench_cut, 0.55), "cooling_bench_bend": (cooling_bench_bend, 0.6), "cooling_bench_solder": (cooling_bench_solder, 0.45), "cooling_fan": (cooling_fan, 0.45),
          "cooling_burst": (cooling_burst, 0.95)}

if __name__ == "__main__":
    for name in sys.argv[1:] or SOUNDS:
        make, loud = SOUNDS[name]
        save(name, make(), loud)
