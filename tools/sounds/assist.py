"""Makes the sounds of what helps with the driving: cruise control's chimes, the wheel buzzing, and a parked car's. Needs numpy and ffmpeg.

    python3 tools/sounds/assist.py [names...]

Also puts them all in sounds.json, and what the subtitles say in en_us.json.
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, pulses, ring, soft, time, turning


def chime(t, at, hz, rings=0.16):
    """One note of a dashboard's little chime: a struck bar, with hardly any edge to it."""
    return ring(t, at, [(hz, 0.8), (hz * 2.01, 0.22), (hz * 3.98, 0.07)], rings)


def assist_on():
    """Two notes going up."""
    t = time(0.62)
    return (chime(t, 0.0, 880) + chime(t, 0.1, 1175, 0.2)) * fade(t, 0.002, 0.2)


def assist_off():
    """The same two, coming down."""
    t = time(0.6)
    return (chime(t, 0.0, 1047, 0.12) + chime(t, 0.1, 698, 0.18)) * fade(t, 0.002, 0.2)


def assist_tick():
    """A click of a stalk, with a hint of a note."""
    t = time(0.09)
    return ring(t, 0.0, [(1650, 0.5), (3300, 0.15)], 0.014) + noise(t, 1200, 5000) * np.exp(-t / 0.003) * 0.4 + ring(t, 0.004, [(520, 0.4)], 0.01)


def assist_take_over():
    """Three of them, that want something done: twice the same, and one higher."""
    t = time(1.05)
    return sum(chime(t, at, hz, 0.12) for at, hz in ((0.0, 932), (0.17, 932), (0.34, 1245), (0.51, 932), (0.68, 1245))) * fade(t, 0.002, 0.25)


def assist_brake():
    """Hard, quick beeps."""
    t = time(0.78)
    beat = t % 0.13
    on = np.clip(np.minimum(beat / 0.004, (0.085 - beat) / 0.008), 0, 1) * (t < 0.76)
    turn = turning(np.full(len(t), 1480.0))
    return soft((np.sin(2 * np.pi * turn) + 0.45 * np.sin(6 * np.pi * turn) + 0.25 * np.sin(10 * np.pi * turn)) * on, 1.4)


def lane_buzz():
    """A little motor in the rim of the wheel, three times: as tires sound going over a rumble strip."""
    t = time(0.62)
    beat = t % 0.21
    on = np.clip(np.minimum(beat / 0.02, (0.15 - beat) / 0.03), 0, 1)
    hum = pulses(turning(np.full(len(t), 58.0)), 3.0) + 0.5 * np.sin(2 * np.pi * turning(np.full(len(t), 116.0)))
    return soft((hum + noise(t, 90, 900) * 0.35) * on, 1.3) * fade(t, 0.004, 0.05)


def park_found():
    """A sonar's ping, and the wall answering."""
    t = time(0.95)
    ping = lambda at, much: np.sin(2 * np.pi * 1318 * t) * np.exp(-np.clip(t - at, 0, None) / 0.13) * (t >= at) * np.clip((t - at) / 0.004, 0, 1) * much
    return (ping(0.0, 0.8) + ping(0.23, 0.25) + ping(0.46, 0.09) + chime(t, 0.0, 1976, 0.05) * 0.3) * fade(t, 0.002, 0.25)


def summon_there():
    """Here it is: three notes going up, from outside the car."""
    t = time(0.95)
    return (chime(t, 0.0, 784, 0.12) + chime(t, 0.13, 988, 0.12) + chime(t, 0.26, 1568, 0.24)) * fade(t, 0.002, 0.3)


# How loud each file is, how far off it's heard in blocks, and what the subtitles say; None for nothing.
SOUNDS = {
    "assist_on": (0.5, 8, "Dash chimes on"), "assist_off": (0.45, 8, "Dash chimes off"), "assist_tick": (0.35, 6, None),
    "assist_take_over": (0.6, 10, "Car asks its driver to take over"), "assist_brake": (0.6, 12, "Car warns to brake"),
    "lane_buzz": (0.7, 8, "Steering wheel buzzes"), "park_found": (0.45, 8, "Parking sensors ping"), "summon_there": (0.55, 24, "Car chimes"),
}

if __name__ == "__main__":
    for name in sys.argv[1:] or SOUNDS:
        driving.save(name, globals()[name](), SOUNDS[name][0])
    assets = os.path.join(driving.OUT, "..")
    for path, add in (("sounds.json", lambda all_, n, s: all_.__setitem__("car." + n, {
            "sounds": [{"name": "reikocars:" + n, "attenuation_distance": s[1]}]} | ({"subtitle": "subtitles.reikocars.car." + n} if s[2] else {}))),
            ("lang/en_us.json", lambda all_, n, s: s[2] and all_.__setitem__("subtitles.reikocars.car." + n, s[2]))):
        file = os.path.join(assets, path)
        with open(file, encoding="utf-8") as f:
            all_ = json.load(f)
        for name, sound in SOUNDS.items():
            add(all_, name, sound)
        with open(file, "w", encoding="utf-8") as f:
            json.dump(all_, f, indent=2)
            f.write("\n")
