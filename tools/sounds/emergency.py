"""Makes the sounds of police cars, fire engines and ambulances built by hand: five sirens and all their tunes, a radar's and a monitor's
beeps, and what's shut on whoever's in the back. Needs numpy and ffmpeg.

    python3 tools/sounds/emergency.py [names...]

The sirens loop: each has a whole number of sweeps in it, and of turns of what's sweeping. The growler and the hand siren are recorded at
full speed, and the game lowers them while they wind up and down (client/emergency/SirenPlayer.java).
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, pulses, ring, soft, time, turning
from wiring import reed, whole


def speaker(hz, t, harsh=0.9):
    """A square-ish tone that slides, through a horn speaker that has no bottom end. It ends on a whole turn."""
    turns = turning(hz)
    turns = turns * np.round(turns[-1] + hz[-1] / driving.RATE) / (turns[-1] + hz[-1] / driving.RATE)
    out = sum(np.sin(2 * np.pi * k * turns + 0.3 * k) * (0.55 + 0.45 * np.cos(k * 0.7)) / k ** (1.5 - 0.5 * harsh) for k in range(1, 10))
    return soft(out / np.abs(out).max() * 1.5, 1.2)


def sweep(t, seconds, up=0.5):
    """0 up to 1 and back again, every so many seconds: up for `up` of it."""
    u = (t / seconds) % 1.0
    s = np.where(u < up, u / up, (1 - u) / (1 - up))
    return s * s * (3 - 2 * s)


def siren_wail():
    t = time(4.6)
    return speaker(560 + 940 * sweep(t, 4.6, 0.42) ** 0.85, t)


def siren_yelp():
    t = time(1.28)
    return speaker(620 + 860 * sweep(t, 0.32, 0.55), t)


def siren_phaser():
    t = time(0.96)
    u = (t / 0.08) % 1.0
    return speaker(1650 - 950 * np.sqrt(u), t, 1.0)


def tones(beat, loops=2):
    """An A and the D over it, by turns, from two trumpets."""
    s = beat * 2 * loops
    t = time(s)
    first = np.floor(t / beat) % 2 == 0
    edge = np.minimum(1, np.minimum(t % beat, beat - t % beat) / 0.012)
    return soft(np.where(first, reed(t, 440, 0.85, s), reed(t, 587.3, 0.85, s)) * edge + noise(t, 900, 5000) * 0.05, 1.2)


def siren_hi_lo():
    return tones(0.62)


def siren_hi_lo_quick():
    return tones(0.3, 3)


def chopped(seconds, hz, ports, rough):
    """Air let through a drum with holes in it that's going round inside another."""
    t = time(seconds)
    f = whole(hz, seconds)
    turns = f * t + 0.002 * f * np.sin(2 * np.pi * whole(1.5, seconds) * t)
    tone = sum(np.sin(2 * np.pi * k * turns + 0.5 * k * k) / k ** 1.05 for k in range(1, 12))
    under = sum(np.sin(2 * np.pi * k * turns / ports + 0.8 * k) / k for k in range(1, 5))
    wind = noise(t, 500, 4200)
    n = int(0.05 * driving.RATE)  # its hiss runs into itself
    ramp = np.linspace(0, 1, n)
    wind[:n] = wind[:n] * ramp + wind[-n:] * (1 - ramp)
    return soft(tone / np.abs(tone).max() + 0.32 * under / np.abs(under).max() + wind * rough, 1.5)


def siren_growl():
    return chopped(2.0, 740, 12, 0.22)


def siren_crank():
    return chopped(1.5, 520, 8, 0.3)


def siren_rumble():
    """What goes on under the electronic one's tunes: more pushed than heard."""
    t = time(1.28)
    f = 92 + 74 * sweep(t, 0.32, 0.55)
    turns = turning(f)
    turns = turns * np.round(turns[-1]) / turns[-1]
    return soft(np.sin(2 * np.pi * turns) + 0.55 * np.sin(4 * np.pi * turns + 0.4) + 0.2 * np.sin(6 * np.pi * turns), 1.8)


def radar_beep():
    t = time(0.16)
    return (np.sin(2 * np.pi * 1870 * t) + 0.3 * np.sin(2 * np.pi * 3740 * t)) * fade(t, 0.004, 0.03) * 0.7


def plate_alert():
    t = time(0.42)
    on = (t % 0.14) < 0.09
    return (np.sin(2 * np.pi * np.where(t < 0.14, 1320, np.where(t < 0.28, 1570, 1980)) * t)) * on * fade(t, 0.004, 0.05) * 0.7


def monitor_beep():
    t = time(0.13)
    return np.sin(2 * np.pi * 988 * t) * fade(t, 0.004, 0.05) * 0.6


def cell_shut():
    t = time(0.7)
    clang = ring(t, 0.02, [(214, 0.9), (497, 0.7), (871, 0.5), (1630, 0.4), (2870, 0.2)], 0.16)
    bolt = ring(t, 0.24, [(320, 0.7), (980, 0.5), (2300, 0.3)], 0.035)
    return soft(clang + bolt + noise(t, 600, 4000) * np.exp(-np.maximum(t - 0.02, 0) / 0.02) * (t > 0.02) * 0.4, 1.1) * fade(t, 0.002, 0.2)


def stretcher():
    """Wheels fold, and it locks."""
    t = time(0.6)
    legs = sum(ring(t, at, [(560, 0.4), (1410, 0.35), (2650, 0.2)], 0.022) for at in (0.03, 0.09, 0.17))
    return soft(legs + ring(t, 0.34, [(180, 0.9), (610, 0.6), (1500, 0.4)], 0.04) + noise(t, 900, 5000) * np.exp(-((t - 0.2) / 0.1) ** 2) * 0.12, 1.1) * fade(t, 0.002, 0.15)


def deck_move():
    """Oil pushing a ton of steel deck."""
    t = time(2.6)
    pump = pulses(turning(34 + 3 * np.sin(2 * np.pi * 0.7 * t)), 3.0) * 0.5
    whine = np.sin(2 * np.pi * turning(410 + 60 * np.clip(t / 0.3, 0, 1) - 40 * np.clip((t - 2.2) / 0.4, 0, 1))) * 0.25
    return soft(pump + whine + noise(t, 200, 1800) * 0.25, 1.2) * fade(t, 0.1, 0.3) + ring(t, 2.3, [(86, 0.9), (240, 0.5), (720, 0.3)], 0.07) * fade(t, 0.01, 0.1)


# How loud each file is, how far off it's heard in blocks, and what the subtitles say; None for nothing.
SOUNDS = {
    "siren_wail": (0.7, 96, "Siren wails"), "siren_yelp": (0.7, 96, "Siren yelps"), "siren_phaser": (0.65, 96, "Siren warbles"),
    "siren_hi_lo": (0.75, 96, "Two-tone horns sound"), "siren_hi_lo_quick": (0.75, 96, "Two-tone horns sound"), "siren_growl": (0.8, 128, "Siren growls"),
    "siren_crank": (0.7, 80, "Hand siren winds up"), "siren_rumble": (0.9, 48, None), "radar_beep": (0.35, 6, "Radar beeps"),
    "plate_alert": (0.4, 8, "Plate reader chirps"), "monitor_beep": (0.3, 10, "Heart monitor beeps"), "cell_shut": (0.7, 24, "Cell door clangs"),
    "stretcher": (0.6, 16, "Stretcher locks in"), "deck_move": (0.65, 24, "Deck slides"),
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
