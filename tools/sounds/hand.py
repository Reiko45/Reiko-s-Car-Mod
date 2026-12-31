"""Makes the sounds of winding electric motors and making battery cells, out of nothing but sums. Needs numpy and ffmpeg. (What's heated is over the Wheel Foundry's burner.)

    python3 tools/sounds/hand.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import noise, ring, soft, time, turning
from service import looped
from wheels import around


def hand_wind():
    """A crank going round with a ratchet on it, a gear that whirs, and wire running through felt. It loops."""
    t = around(2.0)
    felt = looped(2.0, [(0, 0), (900, 0.25), (2600, 1.0), (5200, 0.8), (9000, 0.3), (13000, 0)], 171) * (0.75 + 0.25 * np.sin(2 * np.pi * 4 * t))
    whir = 0.12 * np.sin(2 * np.pi * 176 * t + 0.8 * np.sin(2 * np.pi * 8 * t)) + 0.08 * np.sin(2 * np.pi * 352 * t + 1.1 * np.sin(2 * np.pi * 16 * t)) + 0.04 * np.sin(2 * np.pi * 1056 * t)
    clicks = np.zeros_like(t)
    for i in range(32):
        s = np.mod(t - i / 16.0, 2.0)
        clicks += (0.8 if i % 8 else 1.2) * np.exp(-s / 0.0035) * np.sin(2 * np.pi * (2300 + 170 * (i % 3)) * s)
    return soft(0.26 * felt + whir + 0.3 * clicks)


def hand_magnet():
    """A magnet snaps down onto steel."""
    t = time(0.6)
    snap = noise(t, 1200, 9000) * np.exp(-t / 0.004)
    thud = np.sin(2 * np.pi * turning(240 - 90 * np.clip(t / 0.05, 0, 1))) * np.exp(-t / 0.035)
    return soft(0.9 * snap + 0.8 * thud + ring(t, 0.004, [(1870, 0.35), (2960, 0.24), (4410, 0.13), (6230, 0.07)], 0.11))


def hand_roll():
    """Foil and paper going round onto a roll: a rustle, and a crackle in it. It loops."""
    t = around(2.0)
    rustle = looped(2.0, [(0, 0), (500, 0.15), (1800, 0.6), (4200, 1.0), (8000, 0.7), (14000, 0)], 172) * (0.7 + 0.3 * np.sin(2 * np.pi * 3 * t))
    crackle = np.zeros_like(t)
    rng = np.random.default_rng(173)
    for at in rng.uniform(0, 2.0, 60):
        s = np.mod(t - at, 2.0)
        crackle += rng.uniform(0.2, 1.0) * np.exp(-s / rng.uniform(0.002, 0.006)) * np.sin(2 * np.pi * rng.uniform(2400, 6200) * s)
    hum = 0.09 * np.sin(2 * np.pi * 96 * t) + 0.05 * np.sin(2 * np.pi * 288 * t + 0.6 * np.sin(2 * np.pi * 6 * t))
    return soft(0.34 * rustle + 0.2 * crackle + hum)


def hand_fill():
    """Something thin running into something narrow, and glugging. It loops."""
    t = around(2.0)
    run = looped(2.0, [(0, 0), (600, 0.3), (1700, 1.0), (3600, 0.6), (7000, 0.2), (11000, 0)], 174)
    glug = np.zeros_like(t)
    rng = np.random.default_rng(175)
    for i in range(18):
        at, high = i / 9.0 + rng.uniform(-0.03, 0.03), rng.uniform(380, 640)
        s = np.mod(t - at, 2.0)
        glug += rng.uniform(0.5, 1.0) * np.sin(2 * np.pi * high * s * (1 + 2.2 * np.minimum(s, 0.12))) * np.exp(-s / 0.035)
    return soft(0.2 * run + 0.42 * glug)


def hand_weld():
    """A spot welder: a hard mains buzz, and a sizzle on top. It loops."""
    t = around(1.0)
    buzz = sum(np.sin(2 * np.pi * 100 * k * t + k) / k ** 0.9 for k in range(1, 12))
    sizzle = looped(1.0, [(0, 0), (1800, 0.2), (4000, 0.8), (7500, 1.0), (13000, 0.4), (16000, 0)], 176) * (0.55 + 0.45 * np.abs(np.sin(2 * np.pi * 100 * t)))
    return soft(0.26 * buzz + 0.34 * sizzle)


# how loud, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "hand_wind": (0.42, "hand.wind", 16, "Wire winds onto a coil"),
    "hand_magnet": (0.6, "hand.magnet", 16, "Magnet snaps on"),
    "hand_roll": (0.36, "hand.roll", 16, "Foil rolls up"),
    "hand_fill": (0.4, "hand.fill", 16, "Battery cell fills"),
    "hand_weld": (0.38, "hand.weld", 16, "Spot welder buzzes"),
}

if __name__ == "__main__":
    for name in sys.argv[1:] or SOUNDS:
        driving.save(name, globals()[name](), SOUNDS[name][0])
    file = os.path.join(driving.OUT, "../sounds.json")
    with open(file, encoding="utf-8") as f:
        every = json.load(f)
    for name, (_, event, far, _) in SOUNDS.items():
        every[event] = {"sounds": [{"name": "reikocars:" + name, "attenuation_distance": far}], "subtitle": "subtitles.reikocars." + event}
    with open(file, "w", encoding="utf-8") as f:
        f.write(json.dumps(every, indent=2, ensure_ascii=False) + "\n")
