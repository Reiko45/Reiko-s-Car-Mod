"""Makes the sounds of fuel systems that are built by hand: a carburetor coughing, an engine that's run dry in a corner, a fuel pump humming; and a Fuel Bench at
work. Out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/fuel.py [names...]
"""
import sys

import numpy as np

from driving import RATE, fade, noise, ring, save, soft, time


def fuel_bench_bore():
    """A boring head goes round in brass, slow and heavy, and out the other side."""
    t = time(1.5)
    speed = np.interp(t, (0, 0.2, 1.15, 1.5), (0.3, 1.0, 0.92, 0.1))
    turns = np.cumsum(speed) / RATE
    motor = sum(a * np.sin(2 * np.pi * f * turns) for f, a in ((96, 0.5), (192, 0.3), (384, 0.16), (1010, 0.05)))
    biting = np.interp(t, (0.25, 0.35, 1.0, 1.08), (0, 1, 1, 0))
    chatter = 0.6 + 0.4 * np.sin(2 * np.pi * 26 * turns) ** 2
    return soft(motor * 0.6 + (noise(t, 1500, 6200) * 0.45 + 0.22 * np.sin(2 * np.pi * 1320 * turns + 1.4 * np.sin(2 * np.pi * 31 * turns))) * biting * chatter, 1.2) * fade(t, 0.05, 0.25)


def fuel_bench_weld():
    """A long bead along a seam: a fizz with a ripple in it."""
    t = time(1.7)
    r = np.random.default_rng(7)
    ripple = 0.65 + 0.35 * np.sin(2 * np.pi * 9.5 * t)
    spits = np.repeat(r.random(int(len(t) / 180) + 1) ** 5, 180)[:len(t)]
    hum = 0.3 * np.sign(np.sin(2 * np.pi * 100 * t)) * np.exp(-((t - 0.85) / 0.9) ** 4)
    return soft((noise(t, 900, 9000) * (0.35 + 1.3 * spits) + hum * 0.5) * ripple, 1.3) * fade(t, 0.03, 0.25)


def fuel_bench_screw():
    """Half a turn of a little brass screw."""
    t = time(0.22)
    out = np.zeros(len(t))
    for at in (0.01, 0.055, 0.10):
        out = out + ring(t, at, [(3100, 0.5), (4700, 0.3), (1650, 0.4)], 0.008)
    return out * fade(t, 0.001, 0.05) + noise(t, 2000, 6000) * 0.08 * np.exp(-t / 0.05)


def fuel_bench_spray():
    """Injectors all ticking at once, and what comes out of them hissing into glass."""
    t = time(1.8)
    out = noise(t, 2800, 9500) * 0.28 * np.interp(t, (0, 0.1, 1.5, 1.8), (0, 1, 1, 0))
    at = 0.03
    while at < 1.55:
        out = out + ring(t, at, [(2300, 0.5), (3900, 0.4), (6100, 0.2)], 0.005) * 0.7
        at += 0.045
    fill = np.sin(2 * np.pi * np.cumsum(np.interp(t, (0, 1.6, 1.8), (420, 960, 990))) / RATE) * 0.10 * np.interp(t, (0, 0.2, 1.5, 1.8), (0, 1, 1, 0))
    return soft(out + fill, 1.1) * fade(t, 0.01, 0.15)


def fuel_bench_dab():
    """One spot of weld, and the bubbles stop."""
    t = time(0.5)
    r = np.random.default_rng(3)
    spits = np.repeat(r.random(int(len(t) / 150) + 1) ** 4, 150)[:len(t)]
    fizz = noise(t, 1100, 9000) * (0.4 + 1.4 * spits) * np.interp(t, (0, 0.02, 0.22, 0.30), (0, 1, 1, 0))
    hiss = noise(t, 3000, 9000) * 0.3 * np.interp(t, (0.24, 0.28, 0.5), (0, 1, 0))
    return soft(fizz + hiss, 1.3) * fade(t, 0.005, 0.08)


def fuel_cough():
    """Back up through the carburetor: puh-PAH."""
    t = time(0.7)
    out = np.zeros(len(t))
    for at, loud in ((0.0, 0.55), (0.17, 1.0)):
        s = np.clip(t - at, 0, None)
        on = t >= at
        out += loud * on * (noise(t, 250, 3200) * np.exp(-s / 0.028) * 1.5 + np.sin(2 * np.pi * (150 - 70 * np.clip(s / 0.1, 0, 1)) * s) * np.exp(-s / 0.06) * 1.2)
        out += loud * on * noise(t, 1200, 5200) * np.exp(-s / 0.12) * 0.25  # (out by the horns, with a breath after it)
    return soft(out, 1.6) * fade(t, 0.0005, 0.2)


def fuel_starves():
    """Every other cylinder's got nothing to burn: it flutters down, and catches again."""
    t = time(1.1)
    out = np.zeros(len(t))
    at, i = 0.0, 0
    r = np.random.default_rng(11)
    while at < 0.95:
        s = np.clip(t - at, 0, None)
        out += (t >= at) * r.uniform(0.35, 1.0) * (np.sin(2 * np.pi * 88 * s) * np.exp(-s / 0.03) + noise(t, 200, 1500) * np.exp(-s / 0.018) * 0.5)
        at += 0.055 + 0.045 * np.sin(np.pi * min(1.0, at / 0.9)) + (0.05 if i % 3 == 2 else 0.0)
        i += 1
    suck = noise(t, 500, 2600) * 0.22 * np.interp(t, (0, 0.3, 0.7, 1.1), (0, 1, 1, 0))
    return soft(out + suck, 1.4) * fade(t, 0.002, 0.2)


def fuel_pump():
    """A little motor in a can. It loops, so there are whole numbers of everything in it."""
    t = time(2.0)
    out = np.zeros(len(t))
    for hz, loud in ((120, 0.45), (240, 0.3), (480, 0.16), (1440, 0.10), (2160, 0.05)):
        out += loud * np.sin(2 * np.pi * hz * t + 0.35 * np.sin(2 * np.pi * 6 * t))
    return out + 0.05 * noise(t, 700, 2600)


SOUNDS = {"fuel_bench_bore": (fuel_bench_bore, 0.55), "fuel_bench_weld": (fuel_bench_weld, 0.55), "fuel_bench_screw": (fuel_bench_screw, 0.4), "fuel_bench_spray": (fuel_bench_spray, 0.5),
          "fuel_bench_dab": (fuel_bench_dab, 0.5), "fuel_cough": (fuel_cough, 0.9), "fuel_starves": (fuel_starves, 0.8), "fuel_pump": (fuel_pump, 0.4)}

if __name__ == "__main__":
    for name in sys.argv[1:] or SOUNDS:
        make, loud = SOUNDS[name]
        save(name, make(), loud)
