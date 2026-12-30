"""Makes the sounds of buffing, plating, engraving and looking after a car's paint, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/shining.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time
from service import looped
from wheels import around


def buffing_wheel():
    """A grinder's motor, and a cotton wheel dragging over metal. It loops."""
    t = around(2.0)
    motor = 0.4 * np.sin(2 * np.pi * 118 * t) + 0.22 * np.sin(2 * np.pi * 236 * t + 0.4 * np.sin(2 * np.pi * 6 * t)) + 0.1 * np.sin(2 * np.pi * 1180 * t)
    cloth = looped(2.0, [(0, 0), (300, 0.3), (900, 1.0), (2600, 0.9), (5200, 0.35), (9000, 0.06), (13000, 0)], 41) * (1 + 0.3 * np.sin(2 * np.pi * 59 * t))
    return soft(motor * 0.55 + cloth * 0.42)


def plating_bath():
    """A transformer humming, and bubbles coming up through something thick. It loops."""
    t = around(2.0)
    r = np.random.default_rng(42)
    hum = 0.3 * np.sin(2 * np.pi * 60 * t) + 0.24 * np.sin(2 * np.pi * 120 * t) + 0.08 * np.sin(2 * np.pi * 360 * t)
    out = hum + looped(2.0, [(0, 0), (900, 0.1), (3000, 0.4), (8000, 0.25), (12000, 0)], 43) * 0.12
    for _ in range(38):
        at, high = r.uniform(0, 1.86), r.uniform(330, 1050)
        s = np.maximum(t - at, 0)
        out += np.where(t >= at, np.sin(2 * np.pi * (high * s + high * 2.2 * s * s)) * np.exp(-s / 0.026), 0) * r.uniform(0.12, 0.42)
    return soft(out)


def graver_cuts():
    """A sharp point pushed through metal, curling it up: a thin scratch that chatters. It loops."""
    t = around(2.0)
    scratch = looped(2.0, [(0, 0), (1400, 0.1), (3200, 0.8), (5600, 1.0), (9000, 0.4), (14000, 0)], 44) * (0.7 + 0.3 * np.sin(2 * np.pi * 31 * t + 2 * np.sin(2 * np.pi * 3 * t)))
    return soft(scratch * 0.5 + 0.1 * np.sin(2 * np.pi * 2350 * t + 3 * np.sin(2 * np.pi * 5 * t)))


def car_polisher():
    """A polisher with a foam pad on it, going round and wobbling. It loops."""
    t = around(2.0)
    motor = 0.42 * np.sin(2 * np.pi * 171 * t) + 0.2 * np.sin(2 * np.pi * 342 * t + 0.8 * np.sin(2 * np.pi * 9 * t)) + 0.12 * np.sin(2 * np.pi * 1540 * t + 0.5 * np.sin(2 * np.pi * 18 * t))
    foam = looped(2.0, [(0, 0), (200, 0.6), (700, 1.0), (1800, 0.4), (4600, 0.1), (8000, 0)], 45) * (1 + 0.35 * np.sin(2 * np.pi * 18 * t))
    return soft(motor * 0.6 + foam * 0.34)


def clay_rubs():
    """Clay pushed back and forth over wet paint."""
    t = time(0.42)
    r = noise(t, 500, 3400) * (np.exp(-((t - 0.09) / 0.05) ** 2) + 0.8 * np.exp(-((t - 0.28) / 0.05) ** 2))
    squeak = np.sin(2 * np.pi * (1250 * t + 420 * t * t)) * np.exp(-((t - 0.28) / 0.035) ** 2) * 0.12
    return (r * 0.8 + squeak) * fade(t, 0.01, 0.08)


def cloth_wipes():
    """A soft cloth over shiny paint: a swish, with a squeak at the end of it."""
    t = time(0.36)
    swish = noise(t, 1800, 8200) * np.exp(-((t - 0.13) / 0.07) ** 2)
    squeak = np.sin(2 * np.pi * (1900 * t + 900 * t * t)) * np.exp(-((t - 0.24) / 0.03) ** 2) * 0.22
    return (swish * 0.6 + squeak) * fade(t, 0.01, 0.08)


def coating_flashes():
    """A coat that's ready: two small glassy notes."""
    t = time(0.7)
    return ring(t, 0.0, [(1568, 0.5), (3136, 0.2)], 0.16) + ring(t, 0.11, [(2093, 0.5), (4186, 0.2)], 0.2)


# how loud, what it's called, how far it carries in blocks
SOUNDS = {
    "buffing_wheel": (0.5, "plating.buff", 14),
    "plating_bath": (0.5, "plating.bath", 12),
    "graver_cuts": (0.4, "plating.grave", 10),
    "car_polisher": (0.5, "care.polisher", 16),
    "clay_rubs": (0.5, "care.clay", 10),
    "cloth_wipes": (0.45, "care.cloth", 10),
    "coating_flashes": (0.4, "care.ready", 10),
}

if __name__ == "__main__":
    for name in sys.argv[1:] or SOUNDS:
        driving.save(name, globals()[name](), SOUNDS[name][0])
    file = os.path.join(driving.OUT, "../sounds.json")
    with open(file, encoding="utf-8") as f:
        every = json.load(f)
    for name, (_, event, far) in SOUNDS.items():
        every[event] = {"sounds": [{"name": "reikocars:" + name, "attenuation_distance": far}], "subtitle": "subtitles.reikocars." + event}
    with open(file, "w", encoding="utf-8") as f:
        f.write(json.dumps(every, indent=2, ensure_ascii=False) + "\n")
