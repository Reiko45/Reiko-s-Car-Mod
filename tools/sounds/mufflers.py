"""Makes the sounds of punching, packing and rolling mufflers shut, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/mufflers.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time, turning
from service import looped
from wheels import around


def muffler_punch():
    """The punch goes through: a thump, the pipe ringing, and the slug dropping out of it."""
    t = time(0.55)
    thump = np.sin(2 * np.pi * turning(118 - 56 * np.clip(t / 0.06, 0, 1))) * np.exp(-t / 0.045)
    snap = noise(t, 1200, 7000) * np.exp(-t / 0.008)
    pipe = ring(t, 0.004, [(540, 0.24), (1320, 0.2), (2480, 0.12)], 0.14)
    slug = ring(t, 0.17, [(4100, 0.12), (6350, 0.08)], 0.03) + ring(t, 0.24, [(4100, 0.07), (6350, 0.05)], 0.03)
    return soft(0.95 * thump + 0.6 * snap) + pipe + slug


def muffler_miss():
    """It comes down on nothing: a dull clank, and no slug."""
    t = time(0.4)
    thump = np.sin(2 * np.pi * turning(92 - 30 * np.clip(t / 0.05, 0, 1))) * np.exp(-t / 0.05)
    return soft(0.9 * thump + 0.35 * noise(t, 200, 1100) * np.exp(-t / 0.03)) + ring(t, 0.0, [(233, 0.24), (391, 0.16)], 0.08)


def muffler_ram():
    """A mallet on the tamper: wood on metal, and what's underneath giving."""
    t = time(0.45)
    knock = np.sin(2 * np.pi * turning(210 - 90 * np.clip(t / 0.03, 0, 1))) * np.exp(-t / 0.035) + 0.5 * np.sin(2 * np.pi * 640 * t) * np.exp(-t / 0.018)
    crunch = noise(t, 700, 5200) * fade(t, 0.012, 0.13) * (0.6 + 0.4 * np.sin(2 * np.pi * 61 * t))
    return soft(knock + 0.4 * crunch) + ring(t, 0.002, [(312, 0.1), (870, 0.06)], 0.1)


def muffler_roll():
    """The can going round against the roller: a motor, bearings, and metal being laid over. It loops."""
    t = around(2.0)
    motor = 0.2 * np.sin(2 * np.pi * 60 * t) + 0.12 * np.sin(2 * np.pi * 120 * t + 0.5 * np.sin(2 * np.pi * 4 * t)) + 0.06 * np.sin(2 * np.pi * 360 * t)
    rub = looped(2.0, [(0, 0), (260, 0.5), (900, 1.0), (2400, 0.5), (6000, 0.12), (9000, 0)], 91) * (0.72 + 0.28 * np.sin(2 * np.pi * 2.5 * t))
    tick = np.zeros_like(t)
    for i in range(5):
        s = np.mod(t - i * 0.4, 2.0)
        tick += np.sin(2 * np.pi * 1740 * s) * np.exp(-s / 0.007) * 0.2
    return soft(motor + 0.3 * rub + tick)


def muffler_creak():
    """Leaning too hard, or hardly at all: it squeals round. It loops."""
    t = around(1.0)
    out = np.zeros_like(t)
    for k, much in ((1, 0.5), (2, 0.36), (3, 0.24), (4, 0.12)):
        out += much * np.sin(2 * np.pi * 417 * k * t + 1.6 * k * np.sin(2 * np.pi * 5 * t))
    grit = looped(1.0, [(0, 0), (900, 0.4), (2800, 1.0), (6400, 0.3), (9000, 0)], 92)
    return soft(out * (0.7 + 0.3 * np.sin(2 * np.pi * 21 * t)) + 0.26 * grit)


# how loud, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "muffler_punch": (0.55, "mufflers.punch", 16, "Punch goes through"),
    "muffler_miss": (0.45, "mufflers.miss", 16, "Punch misses"),
    "muffler_ram": (0.5, "mufflers.ram", 16, "Mallet hits"),
    "muffler_roll": (0.4, "mufflers.roll", 16, "Muffler rolls"),
    "muffler_creak": (0.35, "mufflers.creak", 16, "Metal squeals"),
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
