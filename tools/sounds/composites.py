"""Makes the sounds of working with cloth and resin, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/composites.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time
from service import looped
from wheels import around


def resin_roller():
    """A roller squelching over wet cloth, its axle ticking round. It loops."""
    t = around(2.0)
    r = np.random.default_rng(51)
    wet = looped(2.0, [(0, 0), (160, 0.5), (420, 1.0), (1100, 0.5), (3000, 0.16), (6000, 0)], 52) * (0.65 + 0.35 * np.sin(2 * np.pi * 5 * t + 1.5 * np.sin(2 * np.pi * 1.5 * t)))
    out = wet * 0.55
    for _ in range(46):
        at, high = r.uniform(0, 1.9), r.uniform(420, 1500)
        s = np.maximum(t - at, 0)
        out += np.where(t >= at, np.sin(2 * np.pi * (high * s + high * 5.0 * s * s)) * np.exp(-s / 0.012), 0) * r.uniform(0.08, 0.3)
    return soft(out)


def autoclave_hums():
    """Fans stirring hot air behind a thick door, and a compressor. It loops."""
    t = around(2.0)
    fan = looped(2.0, [(0, 0), (120, 0.7), (380, 1.0), (900, 0.4), (2400, 0.1), (5000, 0)], 53) * (1 + 0.12 * np.sin(2 * np.pi * 11 * t))
    hum = 0.34 * np.sin(2 * np.pi * 50 * t) + 0.22 * np.sin(2 * np.pi * 100 * t + 0.5 * np.sin(2 * np.pi * 3 * t)) + 0.07 * np.sin(2 * np.pi * 450 * t)
    return soft(fan * 0.4 + hum * 0.7)


def autoclave_vents():
    """A valve thrown over, and gas rushing in."""
    t = time(1.3)
    clunk = ring(t, 0.0, [(140, 0.8), (310, 0.5), (920, 0.25), (2300, 0.1)], 0.05)
    rush = noise(t, 1400, 9500) * np.clip((t - 0.05) / 0.06, 0, 1) * np.exp(-np.maximum(t - 0.12, 0) / 0.38)
    whistle = np.sin(2 * np.pi * (2100 * t - 420 * t * t)) * np.exp(-((t - 0.25) / 0.2) ** 2) * 0.05
    return soft(clunk * 0.7 + rush * 0.55 + whistle) * fade(t, 0.002, 0.25)


def panel_pops():
    """A panel coming out of its mold: it creaks, tears loose bit by bit, and pops."""
    t = time(0.8)
    r = np.random.default_rng(54)
    out = np.zeros(len(t))
    for at in np.sort(r.uniform(0.0, 0.42, 16)):
        s = np.maximum(t - at, 0)
        out += np.where(t >= at, np.sin(2 * np.pi * r.uniform(500, 1500) * s) * np.exp(-s / 0.008), 0) * r.uniform(0.15, 0.4)
    peel = noise(t, 700, 5200) * np.clip(t / 0.4, 0, 1) ** 1.6 * (t < 0.44) * 0.35
    pop = ring(t, 0.44, [(210, 1.0), (470, 0.6), (980, 0.3)], 0.045) + noise(t, 300, 3000) * np.where(t >= 0.44, np.exp(-np.maximum(t - 0.44, 0) / 0.02), 0) * 0.5
    return soft(out + peel + pop) * fade(t, 0.005, 0.12)


def saw_trims():
    """A little saw going round very fast, biting into something hard and dry. It loops."""
    t = around(2.0)
    motor = 0.3 * np.sin(2 * np.pi * 410 * t) + 0.24 * np.sin(2 * np.pi * 820 * t + 0.4 * np.sin(2 * np.pi * 8 * t)) + 0.16 * np.sin(2 * np.pi * 2460 * t + 0.8 * np.sin(2 * np.pi * 13 * t))
    dust = looped(2.0, [(0, 0), (1800, 0.2), (4200, 0.9), (7600, 1.0), (11000, 0.4), (15000, 0)], 55) * (0.8 + 0.2 * np.sin(2 * np.pi * 37 * t))
    return soft(motor * 0.5 + dust * 0.4)


def panel_cracks():
    """Carbon fiber letting go: one sharp crack, splinters after it, and bits of it landing."""
    t = time(0.9)
    r = np.random.default_rng(56)
    out = noise(t, 900, 12000) * np.exp(-t / 0.011) * 1.1 + ring(t, 0.0, [(330, 0.7), (760, 0.5), (1650, 0.35)], 0.03)
    for i in range(26):
        at = 0.012 + 0.6 * r.random() ** 2.2
        s = np.maximum(t - at, 0)
        high = r.uniform(1300, 5200)
        out += np.where(t >= at, (np.sin(2 * np.pi * high * s) + 0.6 * np.sin(2 * np.pi * high * 1.71 * s)) * np.exp(-s / r.uniform(0.003, 0.014)), 0) * r.uniform(0.1, 0.42)
    out += noise(t, 2500, 9000) * np.exp(-((t - 0.05) / 0.05) ** 2) * 0.35
    return soft(out) * fade(t, 0.001, 0.2)


# how loud, what it's called, how far it carries in blocks
SOUNDS = {
    "resin_roller": (0.45, "composite.roll", 10),
    "autoclave_hums": (0.5, "composite.autoclave", 14),
    "autoclave_vents": (0.55, "composite.vent", 16),
    "panel_pops": (0.5, "composite.release", 12),
    "saw_trims": (0.42, "composite.trim", 16),
    "panel_cracks": (0.7, "composite.crack", 28),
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
