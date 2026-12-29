"""Makes the sounds of a car's security and its dash screen: alarms, a pager, locks being picked, hotwiring, and phones. Needs numpy and ffmpeg.

    python3 tools/sounds/security.py [names...]

The alarm and the phone loop, so they have a whole number of turns of everything in them. Also puts them all in sounds.json.
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, pulses, ring, soft, time, turning


def tone(t, hz, bright=0.35):
    """A small loudspeaker's: a sine with some edge to it."""
    turn = turning(hz if np.ndim(hz) else np.full(len(t), float(hz)))
    return np.sin(2 * np.pi * turn) + bright * np.sin(6 * np.pi * turn) + bright * 0.5 * np.sin(10 * np.pi * turn)


def beep(t, at, long, hz, bright=0.35):
    """One beep, `long` seconds of it, with soft ends."""
    on = np.clip(np.minimum((t - at) / 0.006, (at + long - t) / 0.012), 0, 1)
    return tone(t, hz, bright) * on


def alarm_six():
    """Six tones, one after another, as a car alarm with a siren of its own does: a fast warble, a rising wail, yelps, a two-tone, falling chirps and a buzz."""
    t = time(9.0)
    part = 1.5
    p = t % part
    which = (t / part).astype(int)
    square = lambda phase: np.tanh(4.0 * np.sin(2 * np.pi * phase))
    hz = np.select([which == 0, which == 1, which == 2, which == 3, which == 4],
                   [1700 + 550 * np.sin(2 * np.pi * 8 * p), 800 + 1500 * (p / 0.75 % 1.0), 950 + 1250 * np.abs(np.sin(np.pi * 4 * p)),
                    np.where((p / 0.25).astype(int) % 2 == 0, 1150.0, 1650.0), 2500 - 1500 * (p / 0.1875 % 1.0)], 1350 + 260 * np.sign(np.sin(2 * np.pi * 24 * p)))
    gap = np.clip(np.minimum(p / 0.008, (part - p) / 0.012), 0, 1)
    out = square(turning(hz)) * gap
    # (Off the engine bay's walls, so it isn't so bare.)
    out = out + 0.25 * np.roll(out, 700) + 0.15 * np.roll(out, 1900)
    return soft(out * 0.8, 1.1)


def alarm_chirp():
    t = time(0.24)
    hz = 2300 + 700 * np.exp(-t / 0.03)
    return np.tanh(3 * np.sin(2 * np.pi * turning(hz))) * np.exp(-t / 0.06) * fade(t, 0.002, 0.06) + 0.25 * noise(t, 1500, 6000) * np.exp(-t / 0.01)


def alarm_asks():
    """Three polite notes, and a growl after them."""
    t = time(1.25)
    out = beep(t, 0.0, 0.14, 880, 0.2) + beep(t, 0.2, 0.14, 740, 0.2) + beep(t, 0.4, 0.2, 620, 0.2)
    growl = pulses(turning(np.full(len(t), 92.0)), 3.0) * np.clip(np.minimum((t - 0.72) / 0.05, (1.2 - t) / 0.12), 0, 1)
    return soft(out * 0.8 + growl * 0.7, 1.1) * fade(t, 0.004, 0.05)


def pager():
    t = time(0.9)
    out = sum(beep(t, at + k * 0.42, 0.055, hz, 0.15) for k in range(2) for at, hz in ((0.0, 2050), (0.09, 2050), (0.18, 2650)))
    buzz = pulses(turning(np.full(len(t), 160.0)), 2.0) * 0.18 * ((t % 0.42) < 0.26)
    return (out * 0.7 + buzz) * fade(t, 0.002, 0.05)


def pin_set():
    t = time(0.16)
    return ring(t, 0.0, [(1900, 0.8), (3350, 0.7), (5200, 0.4)], 0.016) + ring(t, 0.012, [(900, 0.4), (2600, 0.3)], 0.03) + noise(t, 2500, 8000) * np.exp(-t / 0.004) * 0.3


def pin_slip():
    t = time(0.34)
    zip_ = noise(t, 1800, 7000) * np.clip(1 - t / 0.09, 0, 1) * (0.6 + 0.4 * np.sin(2 * np.pi * 95 * t))
    fall = sum(ring(t, 0.08 + 0.035 * i, [(1500 - 130 * i, 0.55), (2700 - 210 * i, 0.35)], 0.02) for i in range(4))
    return zip_ * 0.7 + fall


def starter_crank():
    """Turns over and over, and doesn't catch."""
    t = time(1.35)
    going = np.clip(np.minimum(t / 0.05, (1.24 - t) / 0.05), 0, 1)
    chug = 0.5 + 0.5 * np.sin(2 * np.pi * 7.5 * t - 1.2)
    whine = 0.5 * np.sin(2 * np.pi * turning(410 + 70 * chug)) + 0.35 * np.sin(2 * np.pi * turning(825 + 140 * chug)) + 0.25 * noise(t, 600, 3200)
    low = pulses(turning(np.full(len(t), 30.0)), 3.0) * chug
    return soft((whine * (0.55 + 0.45 * chug) + low * 0.6) * going + ring(t, 0.0, [(300, 0.7), (1100, 0.4)], 0.02) + ring(t, 1.25, [(240, 0.6), (900, 0.3)], 0.03), 1.2) * fade(t, 0.002, 0.06)


def engine_dies():
    """Coughs twice and stops."""
    t = time(1.1)
    speed = 34 * np.exp(-t * 2.3)
    chug = pulses(turning(speed), 5.0)
    low = np.convolve(chug, np.exp(-time(0.05) / 0.011) * np.sin(2 * np.pi * 82 * time(0.05)))[:len(t)]
    out = low / np.abs(low).max() * np.clip(1.05 - t / 0.9, 0, 1) + noise(t, 90, 800) * np.clip(chug, 0, 1) * 0.45 * np.clip(1 - t / 0.8, 0, 1)
    return soft(out * 1.4) * fade(t, 0.008, 0.2) + ring(t, 0.86, [(105, 0.6), (260, 0.3), (720, 0.15)], 0.05)


def dash_chime():
    t = time(1.1)
    return sum(ring(t, at, [(hz, 0.8), (hz * 2.01, 0.25), (hz * 3.0, 0.1)], 0.22) for at, hz in ((0.0, 784), (0.28, 659))) * fade(t, 0.002, 0.3)


def wire_spark():
    t = time(0.42)
    rng = np.random.default_rng(11)
    out = np.zeros(len(t))
    for at in np.sort(rng.uniform(0.0, 0.3, 16)):
        out += noise(t, 1800, 9000) * np.exp(-np.clip(t - at, 0, None) / rng.uniform(0.002, 0.008)) * (t >= at) * rng.uniform(0.4, 1.0)
    hum = np.tanh(3 * np.sin(2 * np.pi * 120 * t)) * noise(t, 500, 4000) * np.exp(-t / 0.12)
    return soft(out * 0.7 + hum * 0.5, 1.3) * fade(t, 0.001, 0.12)


def phone_ring():
    """A little tune, and a rest; it loops."""
    t = time(2.4)
    notes = ((0.0, 988), (0.12, 1319), (0.24, 1568), (0.36, 1319), (0.6, 988), (0.72, 1319), (0.84, 1976), (0.96, 1568))
    out = sum(ring(t, at, [(hz, 0.75), (hz * 2, 0.22), (hz * 4.02, 0.08)], 0.085) for at, hz in notes)
    return out * fade(t, 0.001, 0.2)


def phone_end():
    t = time(0.62)
    return sum(beep(t, at, 0.12, 480, 0.12) for at in (0.0, 0.2, 0.4)) * 0.7


def phone_up():
    t = time(0.4)
    return beep(t, 0.0, 0.09, 700, 0.1) + beep(t, 0.12, 0.2, 1050, 0.1) * np.exp(-np.clip(t - 0.12, 0, None) / 0.1)


def screen_tap():
    t = time(0.07)
    return ring(t, 0.0, [(1250, 0.7), (2500, 0.2)], 0.012) + noise(t, 900, 3500) * np.exp(-t / 0.004) * 0.25


def dashcam_saves():
    t = time(0.42)
    return beep(t, 0.0, 0.07, 1760, 0.1) + beep(t, 0.1, 0.2, 2349, 0.1) * np.exp(-np.clip(t - 0.1, 0, None) / 0.09)


# How loud each file is, how far off it's heard in blocks, and what the subtitles say; None for nothing.
SOUNDS = {
    "alarm_six": (0.42, 64, "Car alarm wails"), "alarm_chirp": (0.55, 32, "Car alarm chirps"), "alarm_asks": (0.7, 16, "Car alarm warns"),
    "pager": (0.6, 16, "Key beeps"), "pin_set": (0.5, 8, "Lock clicks"), "pin_slip": (0.6, 10, "Lock pick slips"),
    "starter_crank": (0.75, 24, "Starter turns over"), "engine_dies": (0.75, 24, "Engine dies"), "dash_chime": (0.5, 10, "Dash chimes"),
    "wire_spark": (0.7, 16, "Wires spark"), "phone_ring": (0.6, 16, "Car phone rings"), "phone_end": (0.45, 8, "Call ends"), "phone_up": (0.45, 8, "Call connects"),
    "screen_tap": (0.35, 6, None), "dashcam_saves": (0.45, 8, "Dashcam beeps"),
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
            json.dump(all_, f, indent=2, ensure_ascii=False)
            f.write("\n")
