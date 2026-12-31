"""Makes the sounds of carving, oiling, wrapping and stitching steering wheels and shift knobs, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/grips.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time, turning
from service import looped
from wheels import around


def grip_carve():
    """A chisel paring wood on something that's turning: a hiss that comes and goes with every time round. It loops."""
    t = around(2.0)
    hiss = looped(2.0, [(0, 0), (700, 0.2), (1900, 0.9), (3600, 1.0), (7000, 0.5), (12000, 0)], 91)
    low = looped(2.0, [(0, 0), (160, 0.5), (420, 1.0), (900, 0.3), (1600, 0)], 92)
    beat = 0.62 + 0.38 * np.sin(2 * np.pi * 7 * t + 0.6 * np.sin(2 * np.pi * t))
    hum = 0.07 * np.sin(2 * np.pi * 118 * t) + 0.04 * np.sin(2 * np.pi * 236 * t)
    return soft(hiss * 0.42 * beat + low * 0.4 * beat ** 2 + hum)


def grip_chip():
    """A lump goes that shouldn't have."""
    t = time(0.35)
    return soft(0.8 * noise(t, 500, 5200) * np.exp(-t / 0.014) + 0.6 * np.sin(2 * np.pi * turning(520 - 300 * np.clip(t / 0.04, 0, 1))) * np.exp(-t / 0.03)) + ring(t, 0.03, [(1240, 0.1), (2110, 0.06)], 0.05)


def grip_rub():
    """A rag going back and forth. It loops."""
    t = around(2.0)
    cloth = looped(2.0, [(0, 0), (240, 0.5), (800, 1.0), (1900, 0.6), (4200, 0.18), (8000, 0)], 93)
    stroke = np.abs(np.sin(2 * np.pi * 1.5 * t)) ** 0.8
    squeak = 0.05 * np.sin(2 * np.pi * 880 * t + 3.0 * np.sin(2 * np.pi * 3 * t)) * np.clip(np.sin(2 * np.pi * 1.5 * t), 0, 1) ** 6
    return soft(cloth * 0.55 * (0.2 + 0.8 * stroke) + squeak)


def grip_wrap():
    """Hide being pulled tight: it creaks. It loops."""
    t = around(2.0)
    creak = np.zeros_like(t)
    rng = np.random.default_rng(94)
    for at in np.sort(rng.uniform(0, 2.0, 70)):  # (it sticks and slips)
        s = np.mod(t - at, 2.0)
        creak += rng.uniform(0.25, 1.0) * np.sin(2 * np.pi * rng.uniform(260, 620) * s) * np.exp(-s / rng.uniform(0.006, 0.02))
    slide = looped(2.0, [(0, 0), (300, 0.6), (1100, 1.0), (2600, 0.4), (6000, 0)], 95)
    return soft(creak * 0.45 + slide * 0.22)


def grip_stitch():
    """A needle through leather, and the thread after it."""
    t = time(0.4)
    pop = np.sin(2 * np.pi * turning(300 - 160 * np.clip(t / 0.03, 0, 1))) * np.exp(-t / 0.018)
    zip_ = noise(t, 1600, 6800) * fade(t, 0.03, 0.2) * (0.6 + 0.4 * np.sin(2 * np.pi * 60 * t))
    return soft(0.8 * pop + 0.4 * noise(t, 400, 2600) * np.exp(-t / 0.012) + 0.34 * zip_)


# how loud, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "grip_carve": (0.45, "grips.carve", 16, "Chisel carves"),
    "grip_chip": (0.55, "grips.chip", 16, "Chip breaks off"),
    "grip_rub": (0.4, "grips.rub", 16, "Rag rubs"),
    "grip_wrap": (0.4, "grips.wrap", 16, "Leather creaks"),
    "grip_stitch": (0.5, "grips.stitch", 16, "Needle goes through leather"),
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
