"""Makes the sounds of bending, sawing and welding roll cages, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/cages.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time, turning
from service import looped
from wheels import around


def cage_pump():
    """One stroke of a hydraulic hand pump: a valve clicks, oil goes through, and the handle knocks."""
    t = time(0.5)
    click = noise(t, 1800, 7000) * np.exp(-t / 0.004)
    oil = noise(t, 260, 1500) * fade(t, 0.05, 0.16) * (t < 0.36) * np.clip((0.36 - t) / 0.12, 0, 1)
    low = np.sin(2 * np.pi * turning(74 + 40 * np.clip(t / 0.3, 0, 1))) * fade(t, 0.03, 0.12)
    knock = np.sin(2 * np.pi * 168 * (t - 0.36)) * np.exp(-np.clip(t - 0.36, 0, 1) / 0.03) * (t > 0.36)
    return soft(0.5 * click + 0.6 * oil + 0.4 * low + 0.5 * knock) + ring(t, 0.36, [(1420, 0.05), (2260, 0.03)], 0.06)


def cage_creak():
    """A thick steel tube being pushed round a die: it groans, and ticks now and then. It loops."""
    t = around(2.0)
    rng = np.random.default_rng(201)
    wobble = 0.8 * np.sin(2 * np.pi * 1.5 * t) + 0.5 * np.sin(2 * np.pi * 3.5 * t + 1.0)
    groan = sum(much * np.sin(2 * np.pi * hz * t + k * wobble * 2.2) for k, (hz, much) in enumerate(((92, 0.5), (185, 0.34), (277.5, 0.24), (462.5, 0.12)), 1))
    grain = 0.55 + 0.45 * np.sign(np.sin(2 * np.pi * 37 * t + wobble * 3.0))
    ticks = np.zeros_like(t)
    for at in np.sort(rng.uniform(0, 2.0, 11)):
        s = np.mod(t - at, 2.0)
        ticks += rng.uniform(0.2, 0.8) * (np.sin(2 * np.pi * rng.uniform(900, 1700) * s) + 0.5 * np.sin(2 * np.pi * rng.uniform(2400, 3900) * s)) * np.exp(-s / 0.012)
    rub = looped(2.0, [(0, 0), (240, 0.6), (700, 1.0), (1800, 0.35), (4200, 0)], 202)
    return soft(0.5 * groan * grain + 0.3 * rub * grain + 0.22 * ticks)


def cage_saw():
    """A hole saw going through the end of a tube: a motor, and a lot of small teeth. It loops."""
    t = around(2.0)
    motor = 0.3 * np.sin(2 * np.pi * 118 * t) + 0.2 * np.sin(2 * np.pi * 236 * t + 0.5) + 0.12 * np.sin(2 * np.pi * 354 * t)
    round_ = 0.6 + 0.4 * np.sin(2 * np.pi * 7 * t)
    teeth = np.maximum(0, np.sin(2 * np.pi * 147 * t)) ** 3
    chips = looped(2.0, [(0, 0), (900, 0.2), (2100, 0.9), (3900, 1.0), (7200, 0.4), (12000, 0)], 203)
    sings = 0.06 * np.sin(2 * np.pi * 1870 * t + 2.0 * np.sin(2 * np.pi * 7 * t)) + 0.04 * np.sin(2 * np.pi * 3115 * t)
    return soft(motor + chips * (0.25 + 0.75 * teeth) * round_ * 0.6 + sings * round_)


def cage_grab():
    """The saw's teeth digging in: a bang, and the motor stops dead."""
    t = time(0.5)
    bang = noise(t, 300, 5200) * np.exp(-t / 0.02) + np.sin(2 * np.pi * turning(150 - 80 * np.clip(t / 0.1, 0, 1))) * np.exp(-t / 0.06)
    drop = 0.4 * np.sin(2 * np.pi * turning(118 * np.clip(1 - t / 0.2, 0, 1))) * (t < 0.2)
    return soft(bang + drop) + ring(t, 0.004, [(640, 0.2), (1130, 0.13), (1980, 0.09), (3260, 0.05)], 0.12)


def cage_weld():
    """A welding arc: bacon in a very hot pan, over the hum of what feeds it. It loops."""
    t = around(2.0)
    fry = looped(2.0, [(0, 0), (1100, 0.25), (2800, 0.9), (5600, 1.0), (9500, 0.55), (14000, 0)], 204)
    rng = np.random.default_rng(205)
    snaps = np.zeros_like(t)
    for at in np.sort(rng.uniform(0, 2.0, 190)):
        s = np.mod(t - at, 2.0)
        snaps += rng.uniform(0.2, 1.0) * np.sin(2 * np.pi * rng.uniform(1700, 5600) * s) * np.exp(-s / rng.uniform(0.0008, 0.0026))
    hum = 0.18 * np.sin(2 * np.pi * 120 * t) + 0.1 * np.sin(2 * np.pi * 240 * t) + 0.05 * np.sin(2 * np.pi * 360 * t)
    beat = 0.72 + 0.28 * np.sign(np.sin(2 * np.pi * 120 * t))
    return soft(fry * 0.42 * beat + snaps * 0.32 + hum)


def cage_clink():
    """A steel tube, put down on a steel bench."""
    t = time(0.7)
    hit = noise(t, 1500, 9000) * np.exp(-t / 0.003)
    again = noise(t - 0.09, 1500, 8000) * np.exp(-np.clip(t - 0.09, 0, 1) / 0.003) * (t > 0.09)
    return soft(0.5 * hit + 0.25 * again) + ring(t, 0.001, [(728, 0.2), (1964, 0.14), (3760, 0.08), (6010, 0.04)], 0.16) + ring(t, 0.09, [(728, 0.09), (1964, 0.07)], 0.1)


SOUNDS = {
    "cage_pump": (0.45, "cages.pump", 16, "Pump pushes"),
    "cage_creak": (0.38, "cages.creak", 16, "Steel tube bends"),
    "cage_saw": (0.4, "cages.saw", 16, "Hole saw cuts"),
    "cage_grab": (0.5, "cages.grab", 16, "Saw grabs"),
    "cage_weld": (0.4, "cages.weld", 16, "Welding torch crackles"),
    "cage_clink": (0.45, "cages.clink", 16, "Tube clinks"),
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
