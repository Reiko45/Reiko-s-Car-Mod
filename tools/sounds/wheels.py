"""Makes the sounds of making a wheel by hand, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/wheels.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import RATE, fade, noise, pulses, ring, soft, time, turning
from service import looped


def around(seconds):
    """Time for something that loops: everything in it has to go round a whole number of times."""
    return np.arange(int(seconds * RATE)) / RATE


def wheel_burner():
    """A blower, and a gas flame that roars and flutters. It loops."""
    t = around(2.0)
    roar = looped(2.0, [(0, 0), (40, 0.5), (110, 1.6), (260, 1.0), (700, 0.5), (1800, 0.2), (5000, 0.05), (9000, 0)], 21)
    flutter = 1 + 0.22 * np.sin(2 * np.pi * 7 * t) * np.sin(2 * np.pi * 3 * t + 1) + 0.12 * np.sin(2 * np.pi * 19 * t)
    fan = 0.18 * np.sin(2 * np.pi * 146 * t) + 0.08 * np.sin(2 * np.pi * 292 * t)
    return soft(roar * 0.55 * flutter + fan)


def wheel_pour():
    """Something heavy and thin running into a hole in sand: a rush, that spits. It loops."""
    t = around(2.0)
    r = np.random.default_rng(22)
    out = looped(2.0, [(0, 0), (120, 0.5), (300, 1.1), (900, 0.8), (2600, 0.45), (7000, 0.18), (12000, 0)], 23) * 0.42
    for _ in range(46):
        at = r.uniform(0, 1.9)
        out += np.where(t >= at, np.exp(-np.maximum(t - at, 0) / 0.006), 0) * r.standard_normal(len(t)) * r.uniform(0.2, 0.9)
    return soft(out)


def wheel_steam():
    """Steam in a pipe, on its way round a hot plate. It loops."""
    t = around(2.0)
    hiss = looped(2.0, [(0, 0), (700, 0.05), (1800, 0.5), (4200, 1.0), (8200, 0.8), (13000, 0.2), (16000, 0)], 24)
    knock = sum(ring(t, a, [(230, 0.5), (610, 0.4), (1320, 0.2)], 0.03) for a in (0.31, 0.9, 1.52))
    return hiss * 0.45 * (1 + 0.15 * np.sin(2 * np.pi * 5 * t)) + knock * 0.35


def wheel_turn():
    """A gear motor under a table, and rubber dragged over steel. It loops."""
    t = around(2.0)
    motor = 0.5 * np.sin(2 * np.pi * 98 * t) + 0.3 * np.sin(2 * np.pi * 196 * t + np.sin(2 * np.pi * 4 * t)) + 0.14 * np.sin(2 * np.pi * 587 * t + 0.8 * np.sin(2 * np.pi * 8 * t))
    rub = looped(2.0, [(0, 0), (260, 0.4), (640, 1.0), (1500, 0.4), (3600, 0.1), (8000, 0)], 25) * (0.5 + 0.5 * np.sin(2 * np.pi * 1.5 * t) ** 8)
    return soft(motor * 0.7 + rub * 0.4)


def wheel_spin():
    """A wheel going round fast on a shaft, with nothing touching it but the air. It loops."""
    t = around(2.0)
    air = looped(2.0, [(0, 0), (90, 0.6), (280, 1.0), (900, 0.5), (2400, 0.16), (6000, 0)], 26) * (1 + 0.45 * np.sin(2 * np.pi * 7 * t))
    whine = 0.22 * np.sin(2 * np.pi * 420 * t) + 0.12 * np.sin(2 * np.pi * 841 * t) + 0.16 * np.sin(2 * np.pi * 70 * t)
    return soft(air * 0.4 + whine)


def tire_bead():
    """A tire's edge going out against its rim all at once: a bang with a ring to it."""
    t = time(0.6)
    bang = noise(t, 60, 1600) * np.exp(-t / 0.028) * 1.2 + np.sin(2 * np.pi * turning(95 * np.exp(-t / 0.12) + 48)) * np.exp(-t / 0.07) * 1.3
    return soft(bang + ring(t, 0.004, [(412, 0.45), (688, 0.35), (1130, 0.25), (1890, 0.12)], 0.11)) * fade(t, 0.001, 0.2)


def tire_air():
    """A short squirt from an air hose."""
    t = time(0.32)
    return noise(t, 1600, 7600) * fade(t, 0.02, 0.16) * (0.8 + 0.2 * np.sin(2 * np.pi * 38 * t)) + ring(t, 0.0, [(900, 0.15), (2100, 0.12)], 0.02)


def tire_hiss():
    """The valve's pin pushed in: air out, with less and less behind it."""
    t = time(1.4)
    return noise(t, 2300, 10000) * np.exp(-t / 0.6) * fade(t, 0.01, 0.4) + ring(t, 0.0, [(2600, 0.2), (4100, 0.14)], 0.02)


def tire_burst():
    """Far too much air, all at once."""
    t = time(1.5)
    crack = noise(t, 200, 9000) * np.exp(-t / 0.018) * 1.6
    boom = np.sin(2 * np.pi * turning(120 * np.exp(-t / 0.08) + 38)) * np.exp(-t / 0.18) * 1.6 + noise(t, 40, 420) * np.exp(-t / 0.16)
    flaps = sum(noise(t, 160, 1400) * np.exp(-((t - at) / 0.022) ** 2) * k for at, k in ((0.2, 0.4), (0.29, 0.32), (0.4, 0.24), (0.53, 0.16)))
    return soft(crack + boom + flaps, 1.4) * fade(t, 0.0005, 0.5) + ring(t, 0.02, [(512, 0.2), (1270, 0.12)], 0.14) * fade(t, 0.001, 0.5)


def weight_clip():
    """A tap, and another, with a small hammer on a lump of steel."""
    t = time(0.42)
    return sum(ring(t, at, [(1480, 0.5), (2930, 0.4), (5120, 0.25), (690, 0.35)], 0.03) * k + np.where(t >= at, np.exp(-np.maximum(t - at, 0) / 0.004), 0) * noise(t, 900, 6000) * 0.5 * k
               for at, k in ((0.004, 0.7), (0.19, 1.0)))


# how loud, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "wheel_burner": (0.55, "wheels.burner", 14, "Burner roars"),
    "wheel_pour": (0.6, "wheels.pour", 14, "Metal pours"),
    "wheel_steam": (0.45, "wheels.steam", 14, "Steam hisses"),
    "wheel_turn": (0.5, "wheels.turn", 14, "Tire machine turns"),
    "wheel_spin": (0.5, "wheels.spin", 14, "Wheel spins"),
    "tire_bead": (0.9, "wheels.bead", 20, "Tire pops onto its rim"),
    "tire_air": (0.45, "wheels.air", 12, "Air goes in"),
    "tire_hiss": (0.45, "wheels.hiss", 12, "Air hisses out"),
    "tire_burst": (0.98, "wheels.burst", 32, "Tire bursts"),
    "weight_clip": (0.6, "wheels.clip", 14, "Weight is tapped on"),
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
