"""Makes the sounds of cutting glass and making lights, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/glass.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time, turning
from service import looped
from wheels import around


def glass_cut():
    """A small grinder let into sheet metal, all the way round a line, and the bit it's cut dropping out."""
    t = time(1.75)
    bite = fade(t, 0.06, 0.35) * np.where(t < 1.45, 1, np.exp(-np.maximum(t - 1.45, 0) / 0.05))
    whine = 0.3 * np.sin(2 * np.pi * turning(610 + 40 * np.sin(2 * np.pi * 2.1 * t))) + 0.2 * np.sin(2 * np.pi * turning(1230 + 70 * np.sin(2 * np.pi * 1.7 * t)))
    rasp = noise(t, 1500, 8200) * (0.55 + 0.25 * np.sin(2 * np.pi * 31 * t))
    drop = ring(t, 1.5, [(310, 0.6), (742, 0.5), (1310, 0.35), (2210, 0.2)], 0.07)
    return soft((whine + rasp * 0.8) * bite) + drop


def glass_slide():
    """A pane eased into its rubber: it squeaks a little."""
    t = time(0.75)
    squeak = np.sin(2 * np.pi * turning(920 + 260 * np.sin(2 * np.pi * 1.6 * t) + 40 * np.sin(2 * np.pi * 23 * t))) * np.exp(-((t - 0.3) / 0.13) ** 2) * 0.45
    return (squeak + noise(t, 500, 2600) * 0.3 * np.exp(-((t - 0.34) / 0.2) ** 2)) * fade(t, 0.03, 0.2)


def glass_set():
    """And pressed home: a knock, and the glass rings to it."""
    t = time(0.7)
    thud = np.sin(2 * np.pi * turning(130 * np.exp(-t / 0.05) + 62)) * np.exp(-t / 0.05) + noise(t, 90, 900) * np.exp(-t / 0.02) * 0.6
    return soft(thud * 1.1) + ring(t, 0.012, [(1870, 0.32), (2960, 0.24), (4310, 0.15), (6100, 0.08)], 0.16) * fade(t, 0.002, 0.3)


def glass_suck():
    """Two rubber cups pressed on, and their levers thrown."""
    t = time(0.6)
    out = noise(t, 120, 900) * (np.exp(-((t - 0.07) / 0.03) ** 2) + np.exp(-((t - 0.26) / 0.03) ** 2)) * 0.9
    return out + ring(t, 0.14, [(980, 0.3), (2140, 0.2)], 0.02) + ring(t, 0.34, [(930, 0.34), (2050, 0.22)], 0.02)


def glass_out():
    """It lets go all at once: a pop, and a pane in somebody's hands."""
    t = time(0.6)
    pop = np.sin(2 * np.pi * turning(210 + 520 * np.exp(-t / 0.03))) * np.exp(-t / 0.045) * 1.1
    return soft(pop + noise(t, 200, 2200) * np.exp(-t / 0.018) * 0.7) + ring(t, 0.05, [(1640, 0.24), (2710, 0.18), (3980, 0.1)], 0.14) * fade(t, 0.002, 0.25)


def glass_wheel():
    """A pane held to a wet wheel. It loops."""
    t = around(2.0)
    wheel = 0.34 * np.sin(2 * np.pi * 173 * t) + 0.16 * np.sin(2 * np.pi * 346 * t + 0.7 * np.sin(2 * np.pi * 5 * t))
    grit = looped(2.0, [(0, 0), (900, 0.2), (2400, 0.9), (5200, 1.0), (9800, 0.4), (14000, 0)], 61) * (0.8 + 0.2 * np.sin(2 * np.pi * 11 * t))
    water = looped(2.0, [(0, 0), (300, 0.25), (1100, 0.6), (3000, 0.3), (7000, 0)], 62)
    return soft(wheel + grit * 0.45 + water * 0.2)


def lamp_seal():
    """Sealant out of an air gun, along a seam. It loops."""
    t = around(2.0)
    air = looped(2.0, [(0, 0), (500, 0.1), (1500, 0.7), (4200, 1.0), (9000, 0.4), (13000, 0)], 63) * (0.75 + 0.25 * np.sin(2 * np.pi * 14 * t))
    goo = looped(2.0, [(0, 0), (90, 0.7), (240, 1.0), (640, 0.3), (1600, 0)], 64) * (0.5 + 0.5 * np.sin(2 * np.pi * 6 * t) ** 2)
    return soft(air * 0.35 + goo * 0.6)


def lamp_click():
    """A plug pushed home, and a light coming on with a tick."""
    t = time(0.35)
    return ring(t, 0.0, [(1350, 0.5), (2900, 0.35), (640, 0.4)], 0.018) + ring(t, 0.13, [(3300, 0.4), (5200, 0.22)], 0.012) + noise(t, 60, 180) * np.exp(-((t - 0.18) / 0.06) ** 2) * 0.3


# how loud, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "glass_cut": (0.6, "glass.cut", 18, "Hole is cut in metal"),
    "glass_slide": (0.4, "glass.slide", 12, "Pane slides in"),
    "glass_set": (0.6, "glass.set", 16, "Glass is pressed home"),
    "glass_suck": (0.5, "glass.suck", 12, "Suction cups stick"),
    "glass_out": (0.6, "glass.out", 14, "Glass pops out"),
    "glass_wheel": (0.45, "glass.wheel", 14, "Glass is ground"),
    "lamp_seal": (0.4, "glass.seal", 12, "Sealant goes on"),
    "lamp_click": (0.5, "glass.click", 12, "Lights are plugged in"),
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
