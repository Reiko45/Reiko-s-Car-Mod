"""Makes the sounds of making a dashboard, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/dash.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time
from service import looped
from wheels import around


def dash_saw():
    """A jigsaw going through a sheet: a small fast motor, and teeth that rasp on every stroke. It loops."""
    t = around(2.0)
    stroke = 23.0
    motor = 0.26 * np.sin(2 * np.pi * 184 * t + 0.7 * np.sin(2 * np.pi * stroke * t)) + 0.13 * np.sin(2 * np.pi * 368 * t) + 0.07 * np.sin(2 * np.pi * 736 * t)
    down = np.clip(np.sin(2 * np.pi * stroke * t), 0, 1) ** 0.7
    teeth = looped(2.0, [(0, 0), (700, 0.3), (1700, 1.0), (3600, 0.8), (6400, 0.35), (10000, 0)], 81) * (0.25 + 0.75 * down)
    board = 0.2 * np.sin(2 * np.pi * stroke * 5 * t) * (0.4 + 0.6 * down)
    return soft(motor + teeth * 0.42 + board)


def dash_plug():
    """A plug pushed home: it slides, and then a catch snaps over."""
    t = time(0.16)
    slide = noise(t, 1500, 5200) * np.exp(-((t - 0.02) / 0.014) ** 2) * 0.22
    return slide + ring(t, 0.05, [(1240, 0.5), (2480, 0.4), (3920, 0.22), (460, 0.4)], 0.010) + ring(t, 0.062, [(820, 0.3), (1960, 0.2)], 0.012)


def dash_spark():
    """One in the wrong place: a crackle, and a buzz that's cut short."""
    t = time(0.34)
    rng = np.random.default_rng(83)
    crack = np.zeros_like(t)
    for at in np.sort(rng.uniform(0.0, 0.2, 16)):
        s = np.maximum(t - at, 0)
        crack += np.where(t >= at, np.exp(-s / 0.0035), 0) * rng.uniform(0.4, 1.0)
    buzz = np.sign(np.sin(2 * np.pi * 120 * t)) * np.exp(-t / 0.06) * 0.22
    return soft((noise(t, 2200, 12000) * crack * 0.9 + buzz) * fade(t, 0.001, 0.1))


# how loud, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "dash_saw": (0.42, "dash.saw", 16, "Jigsaw cuts"),
    "dash_plug": (0.5, "dash.plug", 10, "Plug clicks in"),
    "dash_spark": (0.45, "dash.spark", 12, "Wires spark"),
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
