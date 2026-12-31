"""Makes the sounds of welding, gluing, carving and covering seats, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/seats.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time, turning
from service import looped
from wheels import around


def seat_weld():
    """A welding arc: bacon in a very hot pan, over the hum of what feeds it. It loops."""
    t = around(2.0)
    fry = looped(2.0, [(0, 0), (900, 0.2), (2400, 0.8), (5200, 1.0), (9000, 0.6), (14000, 0)], 101)
    rng = np.random.default_rng(102)
    snaps = np.zeros_like(t)
    for at in np.sort(rng.uniform(0, 2.0, 160)):
        s = np.mod(t - at, 2.0)
        snaps += rng.uniform(0.2, 1.0) * np.sin(2 * np.pi * rng.uniform(1500, 5200) * s) * np.exp(-s / rng.uniform(0.0008, 0.003))
    hum = 0.16 * np.sin(2 * np.pi * 100 * t) + 0.09 * np.sin(2 * np.pi * 200 * t) + 0.05 * np.sin(2 * np.pi * 300 * t)
    beat = 0.75 + 0.25 * np.sign(np.sin(2 * np.pi * 100 * t))
    return soft(fry * 0.42 * beat + snaps * 0.34 + hum)


def seat_glue():
    """Something thick being squeezed out of a bottle. It loops."""
    t = around(2.0)
    wet = looped(2.0, [(0, 0), (180, 0.6), (520, 1.0), (1400, 0.5), (3200, 0.12), (6000, 0)], 103)
    rng = np.random.default_rng(104)
    pops = np.zeros_like(t)
    for at in np.sort(rng.uniform(0, 2.0, 16)):
        s = np.mod(t - at, 2.0)
        pops += rng.uniform(0.3, 1.0) * np.sin(2 * np.pi * (rng.uniform(220, 420) + 900 * s) * s) * np.exp(-s / rng.uniform(0.01, 0.03))
    return soft(wet * 0.34 * (0.7 + 0.3 * np.sin(2 * np.pi * 2 * t)) + pops * 0.3)


def seat_carve():
    """A long toothed knife going back and forth in foam: dry, and a bit squeaky. It loops."""
    t = around(2.0)
    stroke = np.abs(np.sin(2 * np.pi * 2.5 * t)) ** 0.7
    dry = looped(2.0, [(0, 0), (500, 0.3), (1500, 1.0), (3400, 0.8), (7000, 0.25), (11000, 0)], 105)
    teeth = 0.55 + 0.45 * np.sin(2 * np.pi * 46 * t + 6.0 * np.sin(2 * np.pi * 2.5 * t))
    squeak = 0.07 * np.sin(2 * np.pi * 1240 * t + 9.0 * np.sin(2 * np.pi * 2.5 * t)) * stroke ** 4
    return soft(dry * 0.5 * teeth * (0.12 + 0.88 * stroke) + squeak)


def seat_stretch():
    """A cover being pulled over an edge. It loops."""
    t = around(2.0)
    rng = np.random.default_rng(106)
    creak = np.zeros_like(t)
    for at in np.sort(rng.uniform(0, 2.0, 90)):  # (it sticks and slips)
        s = np.mod(t - at, 2.0)
        creak += rng.uniform(0.25, 1.0) * np.sin(2 * np.pi * rng.uniform(180, 460) * s) * np.exp(-s / rng.uniform(0.008, 0.024))
    slide = looped(2.0, [(0, 0), (260, 0.7), (900, 1.0), (2200, 0.4), (5000, 0)], 107)
    return soft(creak * 0.4 + slide * 0.26)


def seat_clip():
    """A steel ring, pinched shut with pliers."""
    t = time(0.3)
    snap = noise(t, 1400, 9000) * np.exp(-t / 0.004) + 0.7 * noise(t - 0.045, 700, 5200) * np.exp(-np.clip(t - 0.045, 0, 1) / 0.008) * (t > 0.045)
    return soft(0.8 * snap + 0.3 * np.sin(2 * np.pi * turning(210 - 90 * np.clip(t / 0.03, 0, 1))) * np.exp(-t / 0.02)) + ring(t, 0.045, [(2380, 0.1), (3710, 0.07), (5160, 0.04)], 0.05)


def seat_tear():
    """Cloth, giving way."""
    t = time(0.55)
    rip = noise(t, 900, 7600) * fade(t, 0.02, 0.2) * (0.45 + 0.55 * (np.sin(2 * np.pi * turning(70 + 190 * np.clip(t / 0.35, 0, 1))) > 0))
    return soft(0.8 * rip * np.exp(-np.clip(t - 0.28, 0, 1) / 0.05) + 0.3 * noise(t, 200, 1200) * np.exp(-t / 0.03))


SOUNDS = {
    "seat_weld": (0.4, "seats.weld", 16, "Welding torch crackles"),
    "seat_glue": (0.4, "seats.glue", 16, "Glue squeezes out"),
    "seat_carve": (0.42, "seats.carve", 16, "Knife cuts foam"),
    "seat_stretch": (0.4, "seats.stretch", 16, "Cover stretches"),
    "seat_clip": (0.5, "seats.clip", 16, "Clip snaps shut"),
    "seat_tear": (0.5, "seats.tear", 16, "Cover tears"),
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
