"""Makes the sounds of bending and welding exhaust headers, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/headers.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time, turning
from service import looped
from wheels import around


def header_bend():
    """A ratchet on a hydraulic bender, and pipe creaking round its former. It loops."""
    t = around(2.0)
    out = np.zeros_like(t)
    for i in range(12):  # (the ratchet: a click for each tooth)
        s = np.mod(t - i / 6.0, 2.0)
        out += (np.sin(2 * np.pi * 1310 * s) + 0.7 * np.sin(2 * np.pi * 2870 * s)) * np.exp(-s / 0.006) * (0.55 if i % 2 else 0.75)
    pump = 0.16 * np.sin(2 * np.pi * 74 * t) + 0.1 * np.sin(2 * np.pi * 148 * t + 0.7 * np.sin(2 * np.pi * 6 * t))
    creak = looped(2.0, [(0, 0), (180, 0.4), (520, 1.0), (1300, 0.6), (2900, 0.2), (6000, 0)], 81) * np.clip(np.sin(2 * np.pi * 3 * t + 0.8 * np.sin(2 * np.pi * t)), 0, 1) ** 2
    groan = 0.14 * np.sin(2 * np.pi * 226 * t + 2.2 * np.sin(2 * np.pi * 3 * t))
    return soft(out * 0.6 + pump + creak * 0.42 + groan)


def header_clunk():
    """Let go: the lever comes back, and the pipe rings as it springs."""
    t = time(0.6)
    thud = np.sin(2 * np.pi * turning(150 - 70 * np.clip(t / 0.08, 0, 1))) * np.exp(-t / 0.05)
    return soft(0.8 * thud + 0.3 * noise(t, 300, 2400) * np.exp(-t / 0.02)) + ring(t, 0.02, [(612, 0.3), (1486, 0.2), (2710, 0.12)], 0.12)


def header_torch():
    """A welding arc: a hum, a crackle on top of it, and gas. It loops."""
    t = around(2.0)
    hum = 0.24 * np.sin(2 * np.pi * 100 * t) + 0.16 * np.sin(2 * np.pi * 200 * t + 0.6 * np.sin(2 * np.pi * 100 * t)) + 0.1 * np.sin(2 * np.pi * 400 * t)
    crackle = looped(2.0, [(0, 0), (1800, 0.3), (4200, 1.0), (8800, 0.8), (14000, 0)], 82) * np.clip(np.sin(2 * np.pi * 100 * t), 0, 1) ** 3
    gas = looped(2.0, [(0, 0), (2500, 0.2), (6500, 1.0), (11000, 0.7), (15000, 0)], 83)
    pops = np.zeros_like(t)
    rng = np.random.default_rng(84)
    for at in rng.uniform(0, 2.0, 46):
        s = np.mod(t - at, 2.0)
        pops += rng.uniform(0.2, 1.0) * np.sin(2 * np.pi * rng.uniform(1500, 5200) * s) * np.exp(-s / 0.003)
    return soft(hum + crackle * 0.6 + gas * 0.12 + pops * 0.42)


def header_burn():
    """Too hot: it drops through with a spit and a sizzle."""
    t = time(0.5)
    return soft(0.9 * noise(t, 900, 9000) * np.exp(-t / 0.045) + 0.4 * noise(t, 3000, 12000) * fade(t, 0.03, 0.35) + 0.5 * np.sin(2 * np.pi * turning(420 - 260 * np.clip(t / 0.1, 0, 1))) * np.exp(-t / 0.05))


# how loud, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "header_bend": (0.45, "headers.bend", 16, "Pipe bends"),
    "header_clunk": (0.55, "headers.clunk", 16, "Pipe springs back"),
    "header_torch": (0.45, "headers.torch", 16, "Welding torch crackles"),
    "header_burn": (0.5, "headers.burn", 16, "Pipe burns through"),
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
