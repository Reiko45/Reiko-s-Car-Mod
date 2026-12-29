"""Makes the sounds of monster trucks, tank tracks, cars that swim and jets, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/wild.py [names...]

The loops come round without a seam: their hiss is made of whole waves, and whatever repeats does so a whole number of times.
"""
import sys

import numpy as np

import driving
from driving import fade, noise, pulses, ring, soft, time


def crunch():
    """A roof folding up: a groan of sheet metal, and pops as each panel buckles."""
    t = time(1.05)
    out = noise(t, 180, 1500) * np.exp(-t / 0.22) * 0.7
    rng = np.random.default_rng(7)
    for i in range(16):
        at = 0.01 + 0.62 * rng.random() ** 1.6
        f = 170 * 2 ** (2.6 * rng.random())
        out += ring(t, at, [(f, 0.6), (f * 1.53, 0.45), (f * 2.71, 0.3), (f * 4.1, 0.15)], 0.02 + 0.03 * rng.random()) * (0.9 - 0.6 * at)
    bend = np.sin(2 * np.pi * np.cumsum(210 - 110 * t + 25 * np.sin(2 * np.pi * 9 * t)) / driving.RATE)
    out += soft(bend * 2.5) * np.exp(-((t - 0.3) / 0.2) ** 2) * 0.22 * (0.6 + 0.4 * noise(t, 20, 60))
    out += ring(t, 0.0, [(54, 1.3), (83, 0.9)], 0.11)
    return soft(out, 1.5) * fade(t, 0.001, 0.25)


def tracks():
    """Links going over the wheels and slapping down, one after another; no two quite alike."""
    t = time(1.6)
    out = np.zeros(len(t))
    rng = np.random.default_rng(11)
    links = 20
    for i in range(links):
        at = (i + 0.12 * rng.random()) * t.shape[0] / driving.RATE / links
        f = 380 * (1 + 0.25 * rng.random())
        hit = ring(t, 0.0, [(f, 0.7), (f * 2.76, 0.5), (f * 5.4, 0.25), (92, 0.9)], 0.02 + 0.012 * rng.random())
        out += np.roll(hit * np.minimum(1, (t[-1] - t) / 0.1), int(at * driving.RATE)) * (0.65 + 0.35 * rng.random())
    squeak = np.sin(2 * np.pi * np.round(1180 * t[-1]) / t[-1] * t + 3 * np.sin(2 * np.pi * 5 / t[-1] * t))
    out += squeak * np.maximum(0, np.sin(2 * np.pi * 5 / t[-1] * t)) ** 6 * 0.09
    return soft(out + noise(t, 60, 420) * 0.45, 1.1)


def wash():
    """Water going by a hull."""
    t = time(3.0)
    whole = 2 * np.pi * t / (len(t) / driving.RATE)
    lap = 0.72 + 0.16 * np.sin(4 * whole) + 0.12 * np.sin(7 * whole + 1.1)
    return (noise(t, 260, 1900) * lap + noise(t, 1800, 7000) * (1.35 - lap) * 0.4 + noise(t, 60, 220) * 0.35) * 0.8


def jet_light():
    """The igniters clicking, and then it catches: a whump, and a rush."""
    t = time(1.5)
    out = np.zeros(len(t))
    for i in range(5):
        out += ring(t, 0.02 + i * 0.075, [(2400, 0.3), (5100, 0.2)], 0.004)
    s = np.maximum(t - 0.42, 0)
    out += np.where(t > 0.42, np.sin(2 * np.pi * (46 * s + 9 * (1 - np.exp(-s * 9)))) * np.exp(-s / 0.2) * 1.5 * np.minimum(1, s * 90), 0)
    out += noise(t, 90, 2600) * np.where(t > 0.42, np.minimum(1, s * 40) * (np.exp(-s / 0.3) + 0.22), 0) * 1.2
    return soft(out, 1.3) * fade(t, 0.002, 0.5)


def whole(f, seconds):
    return round(f * seconds) / seconds


def jet_whine():
    """The fans going round: a stack of thin, high notes that beat against each other."""
    t = time(2.0)
    long = len(t) / driving.RATE
    out = np.zeros(len(t))
    for f, a in ((1310, 1.0), (1316, 0.7), (2621, 0.5), (3275, 0.35), (3290, 0.3), (655, 0.4), (5240, 0.12)):
        f = whole(f, long)
        out += a * np.sin(2 * np.pi * f * t + 0.6 * np.sin(2 * np.pi * 3 / long * t))
    return out * 0.3 + noise(t, 2500, 7500) * 0.4 + noise(t, 300, 900) * 0.2


def jet_roar():
    """What comes out of the back: mostly low, tearing at the edges."""
    t = time(3.0)
    long = len(t) / driving.RATE
    tear = noise(t, 14, 60)
    low = noise(t, 45, 260)
    out = low * 1.0 + noise(t, 200, 1100) * (0.5 + 0.45 * tear) + noise(t, 900, 4800) * np.clip(0.18 + 0.5 * tear, 0, 1) * 0.55
    return soft(out + 0.15 * np.sin(2 * np.pi * whole(62, long) * t), 1.7)


def jet_pulse():
    """A pulse jet: one bang after another, fifty a second."""
    t = time(2.0)
    long = len(t) / driving.RATE
    turns = whole(50, long) * t + 0.06 * np.sin(2 * np.pi * 4 / long * t)
    bang = pulses(turns, 7.0)
    return soft(bang * 1.6 + 0.6 * pulses(turns * 2, 4.0) + noise(t, 200, 3200) * np.clip(bang + 0.25, 0, 1) * 0.7, 1.3)


LOUD = {"crunch": 0.9, "tracks": 0.7, "wash": 0.6, "jet_light": 0.9, "jet_whine": 0.45, "jet_roar": 0.85, "jet_pulse": 0.75}

if __name__ == "__main__":
    for name in sys.argv[1:] or LOUD:
        driving.save(name, globals()[name](), LOUD[name])
