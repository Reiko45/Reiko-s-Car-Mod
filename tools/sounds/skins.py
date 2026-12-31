"""Makes the sounds of rolling a fairing, warming its screen and sewing a saddle's cover, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/skins.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import soft
from service import looped
from wheels import around


def bike_wheel():
    """A sheet going back and forth between two steel wheels: a low rumble that sings a bit. It loops."""
    t = around(2.0)
    roll = looped(2.0, [(0, 0), (70, 0.8), (190, 1.0), (480, 0.5), (1200, 0.18), (3000, 0)], 201)
    stroke = 0.62 + 0.38 * np.abs(np.sin(2 * np.pi * 1.5 * t))
    sing = sum(a * np.sin(2 * np.pi * f * t + 2.2 * np.sin(2 * np.pi * 1.5 * t + p)) for f, a, p in ((311, 0.10, 0.0), (467, 0.07, 1.1), (742, 0.045, 2.3)))
    return soft(roll * 0.62 * stroke + sing * stroke ** 2)


def bike_heat():
    """A heat gun: a little fan and a lot of air. It loops."""
    t = around(2.0)
    air = looped(2.0, [(0, 0), (300, 0.3), (1100, 1.0), (2600, 0.7), (6500, 0.35), (12000, 0)], 202)
    fan = sum(a * np.sin(2 * np.pi * f * t) for f, a in ((236, 0.10), (472, 0.06), (944, 0.03), (1180, 0.02)))
    return soft(air * 0.4 * (0.93 + 0.07 * np.sin(2 * np.pi * 8 * t)) + fan)


def bike_sew():
    """A heavy sewing machine at full tilt: a needle, a foot and a belt, eleven times a second. It loops."""
    t = around(2.0)
    rng = np.random.default_rng(203)
    out = np.zeros_like(t)
    for i in range(22):
        s = np.mod(t - i / 11.0, 2.0)
        out += 0.8 * np.sin(2 * np.pi * (150 - 40 * np.clip(s / 0.03, 0, 1)) * s) * np.exp(-s / 0.012)
        out += rng.uniform(0.35, 0.5) * np.sin(2 * np.pi * rng.uniform(2100, 2500) * s) * np.exp(-s / 0.0035)
        s = np.mod(t - i / 11.0 - 0.042, 2.0)
        out += 0.4 * np.sin(2 * np.pi * rng.uniform(880, 960) * s) * np.exp(-s / 0.006)
    motor = 0.09 * np.sin(2 * np.pi * 118 * t) + 0.05 * np.sin(2 * np.pi * 236 * t) + 0.12 * looped(2.0, [(0, 0), (400, 0.6), (1500, 1.0), (4000, 0)], 204)
    return soft(out * 0.55 + motor)


SOUNDS = {
    "bike_wheel": (0.42, "bikeparts.wheel", 16, "Sheet metal rolls"),
    "bike_heat": (0.36, "bikeparts.heat", 16, "Heat gun blows"),
    "bike_sew": (0.42, "bikeparts.sew", 16, "Sewing machine rattles"),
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
