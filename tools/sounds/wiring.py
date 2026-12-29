"""Makes the sounds of what's wired up in a custom car: six horns, smoke, bubbles, switches, fuses and what beeps. Needs numpy and ffmpeg.

    python3 tools/sounds/wiring.py [names...]

The ones that loop (LOOPS) have a whole number of turns of everything in them, so the end runs into the beginning. Also puts them
all in sounds.json.
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, pulses, ring, soft, time, turning


def whole(f, seconds):
    return round(f * seconds) / seconds


def reed(t, f, bright, seconds, wobble=0.0):
    """One horn: a diaphragm rattling at ``f`` Hz at the end of a trumpet, which is what makes it ``bright``."""
    f = whole(f, seconds)
    turns = f * t + wobble * np.sin(2 * np.pi * whole(5.3, seconds) * t) / 6
    out = np.zeros(len(t))
    for k in range(1, 15):
        if f * k < 9000:
            out += np.sin(2 * np.pi * k * turns + 0.4 * k * k) * (0.55 + 0.45 * np.cos(k * 1.1)) / k ** (1.35 - bright)
    return out / np.abs(out).max()


def horn_twin():
    t = time(1.0)
    return soft(reed(t, 418, 0.75, 1.0) + 0.9 * reed(t, 502, 0.8, 1.0), 1.1)


def horn_air():
    t = time(2.0)
    return soft(reed(t, 233, 0.9, 2.0) + 0.85 * reed(t, 294, 0.9, 2.0) + 0.4 * reed(t, 117, 0.7, 2.0) + noise(t, 800, 5000) * 0.1, 1.2)


def horn_train():
    """Five chimes, tuned to one another, or near enough."""
    t = time(2.0)
    chimes = sum(a * reed(t, f, 0.85, 2.0, 0.02) for f, a in ((311.1, 1.0), (370.4, 0.95), (415.7, 0.9), (493.4, 0.85), (622.9, 0.7)))
    return soft(chimes * 0.55 + noise(t, 400, 6000) * 0.12, 1.3)


def horn_air_blast():
    """One pull on the cord."""
    t = time(1.1)
    return horn_air()[:len(t)] * fade(t, 0.03, 0.24)


def horn_train_blast():
    """The same, on a locomotive's."""
    t = time(1.7)
    return horn_train()[:len(t)] * fade(t, 0.05, 0.4)


def horn_aooga():
    """A motor winds up, and down again."""
    t = time(1.35)
    hz = 165 + 385 * np.clip((t - 0.06) / 0.2, 0, 1) ** 0.7 - 330 * np.clip((t - 0.52) / 0.75, 0, 1) ** 0.8
    hz = np.where(t < 0.16, 150 + 230 * t / 0.16, hz)
    teeth = turning(hz)
    clack = pulses(teeth, 5.0) + 0.6 * np.sin(2 * np.pi * teeth + 0.8) + 0.45 * np.sin(2 * np.pi * 3 * teeth) + 0.25 * np.sin(2 * np.pi * 5 * teeth)
    gap = 1 - 0.75 * np.exp(-((t - 0.17) / 0.022) ** 2)
    wave = soft(clack * gap, 1.5)
    return (wave - wave.mean()) * fade(t, 0.02, 0.22)


def horn_musical():
    """La Cucaracha, which is what they all know."""
    beat = 0.115
    c, f, a, e, d = 523.3, 698.5, 880.0, 659.3, 587.3
    tune = [(c, 1), (c, 1), (c, 1), (f, 3), (a, 2), (c, 1), (c, 1), (c, 1), (f, 3), (a, 3), (f, 2), (f, 1), (e, 1), (e, 1), (d, 1), (d, 1), (c, 4)]
    out = []
    for hz, long in tune:
        t = time(long * beat)
        out.append((reed(t, hz, 0.8, t[-1] + 1 / driving.RATE) + 0.35 * reed(t, hz / 2, 0.6, t[-1] + 1 / driving.RATE)) * fade(t, 0.006, 0.022))
    return soft(np.concatenate(out), 1.1)


def backup_beep():
    t = time(1.0)
    on = np.clip(t / 0.006, 0, 1) * np.clip((0.5 - t) / 0.01, 0, 1)
    return (np.sin(2 * np.pi * 1240 * t) + 0.35 * np.sin(2 * np.pi * 3720 * t) + 0.2 * np.sin(2 * np.pi * 2480 * t)) * on


def sensor_beep():
    t = time(0.09)
    return (np.sin(2 * np.pi * 1960 * t) + 0.25 * np.sin(2 * np.pi * 5880 * t)) * fade(t, 0.004, 0.012)


def smoke_hiss():
    t = time(2.0)
    return noise(t, 900, 5200) * (0.75 + 0.1 * np.sin(2 * np.pi * 3 * t)) + noise(t, 120, 500) * 0.35 + 0.08 * np.sin(2 * np.pi * 118 * t)


def bubble_pops():
    t = time(2.0)
    out = 0.12 * np.sin(2 * np.pi * 96 * t) + 0.05 * noise(t, 200, 900)
    rng = np.random.default_rng(7)
    for at in np.sort(rng.uniform(0.05, 1.85, 26)):
        s = np.maximum(t - at, 0)
        hz = rng.uniform(420, 980)
        out += np.where(t >= at, np.sin(2 * np.pi * (hz * s + hz * 3.5 * s * s)) * np.exp(-s / 0.022) * np.minimum(1, s * 900), 0) * rng.uniform(0.35, 0.9)
    return out


def switch_click():
    t = time(0.07)
    return ring(t, 0.002, [(1850, 0.6), (3420, 0.45), (760, 0.5)], 0.006) + ring(t, 0.016, [(2300, 0.35), (980, 0.4)], 0.005)


def switch_beep():
    t = time(0.08)
    return np.sin(2 * np.pi * (1180 * t + 1500 * t * t)) * fade(t, 0.004, 0.03)


def fuse_blow():
    t = time(0.5)
    crack = noise(t, 900, 9000) * np.exp(-t / 0.012) * 1.4 + ring(t, 0.001, [(210, 0.9), (640, 0.6)], 0.02)
    fizz = noise(t, 2600, 9000) * np.exp(-np.maximum(t - 0.03, 0) / 0.11) * (0.35 + 0.65 * (noise(t, 30, 140) > 0.12)) * 0.45
    return soft(crack + fizz, 1.4) * fade(t, 0.0005, 0.1)


def fuse_in():
    t = time(0.12)
    return ring(t, 0.004, [(1320, 0.5), (2750, 0.4)], 0.008) + ring(t, 0.05, [(820, 0.7), (1940, 0.45), (3600, 0.2)], 0.01)


def breaker_trip():
    t = time(0.18)
    return ring(t, 0.002, [(340, 1.0), (1130, 0.7), (2480, 0.4)], 0.014) + ring(t, 0.03, [(520, 0.4), (1720, 0.3)], 0.012)


def wire_join():
    t = time(0.22)
    snip = noise(t, 2200, 8000) * np.exp(-((t - 0.02) / 0.006) ** 2) * 0.6 + ring(t, 0.024, [(2900, 0.35), (1500, 0.3)], 0.008)
    twist = noise(t, 1500, 5200) * np.exp(-((t - 0.12) / 0.03) ** 2) * (0.5 + 0.5 * np.sin(2 * np.pi * 46 * t)) * 0.35
    return snip + twist


def door_pop():
    """A coil throws the latch, and the door jumps off it."""
    t = time(0.4)
    clunk = ring(t, 0.004, [(150, 0.9), (420, 0.7), (1240, 0.45), (2600, 0.2)], 0.028)
    return soft(clunk + ring(t, 0.05, [(96, 0.7), (300, 0.3)], 0.05) + noise(t, 250, 1400) * np.exp(-((t - 0.13) / 0.07) ** 2) * 0.22, 1.1) * fade(t, 0.001, 0.1)


# How loud each file is, how far off it's heard in blocks, and what the subtitles say; None for nothing.
SOUNDS = {
    "horn_twin": (0.75, 48, "Car honks"), "horn_air": (0.85, 80, "Air horn blasts"), "horn_train": (0.9, 128, "Train horn blares"),
    "horn_air_blast": (0.85, 16, "Air horn blasts"), "horn_train_blast": (0.9, 16, "Train horn blares"),
    "horn_aooga": (0.8, 48, "Aooga!"), "horn_musical": (0.75, 56, "Car plays a tune"), "backup_beep": (0.55, 28, "Backing vehicle beeps"),
    "sensor_beep": (0.4, 8, None), "smoke_hiss": (0.5, 24, "Smoke machine hisses"), "bubble_pops": (0.5, 20, "Bubbles pop"),
    "switch_click": (0.6, 10, "Switch clicks"), "switch_beep": (0.4, 10, "Button beeps"), "fuse_blow": (0.85, 20, "Fuse blows"),
    "fuse_in": (0.6, 10, "Fuse clicks in"), "breaker_trip": (0.75, 16, "Breaker trips"), "wire_join": (0.6, 12, "Wire snips"),
    "door_pop": (0.75, 20, "Car door pops open"),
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
            json.dump(all_, f, indent=2, ensure_ascii=path.startswith("lang"))
            f.write("\n")
