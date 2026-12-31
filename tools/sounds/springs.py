"""Makes the sounds of springs wound and dropped in oil, and of shocks filled, bled and charged, and of clicking them round on a car; out of nothing but sums. Needs numpy
and ffmpeg.

    python3 tools/sounds/springs.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time, turning
from service import looped
from wheels import around


def spring_wind():
    """A crank going round and hot wire creaking down onto the mandrel. It loops."""
    t = around(2.0)
    creak = np.zeros_like(t)
    rng = np.random.default_rng(131)
    for at in np.sort(rng.uniform(0, 2.0, 46)):  # (it gives a little at a time)
        s = np.mod(t - at, 2.0)
        creak += rng.uniform(0.3, 1.0) * np.sin(2 * np.pi * rng.uniform(170, 380) * s) * np.exp(-s / rng.uniform(0.01, 0.035))
    pawl = np.zeros_like(t)
    for i in range(12):
        s = np.mod(t - i / 6, 2.0)
        pawl += (np.sin(2 * np.pi * 1900 * s) * 0.6 + np.sin(2 * np.pi * 3150 * s) * 0.4) * np.exp(-s / 0.006)
    glow = looped(2.0, [(0, 0), (90, 0.6), (300, 1.0), (900, 0.3), (2400, 0)], 132)
    return soft(creak * 0.5 + pawl * 0.32 + glow * 0.12)


def spring_quench():
    """Red-hot steel goes into oil: a gulp, a roar of bubbles, and it settles."""
    t = time(2.2)
    r = np.random.default_rng(133)
    spits = np.repeat(r.random(int(len(t) / 420) + 1) ** 2, 420)[:len(t)]
    hiss = noise(t, 900, 7600) * (0.4 + 0.6 * spits) * np.interp(t, (0, 0.05, 0.35, 1.2, 2.2), (0, 1, 0.8, 0.28, 0))
    bubbles = np.zeros_like(t)
    for at in np.sort(r.uniform(0.08, 1.7, 60)):
        s = np.clip(t - at, 0, None)
        hz = r.uniform(180, 520)
        bubbles += (t >= at) * (1 - at / 2.0) * np.sin(2 * np.pi * (hz * s + hz * 3 * s * s)) * np.exp(-s / 0.028)
    gulp = np.sin(2 * np.pi * turning(np.interp(t, (0, 0.16), (240, 90)))) * np.exp(-t / 0.09)
    return soft(hiss * 0.75 + bubbles * 0.35 + gulp * 0.8, 1.2) * fade(t, 0.004, 0.4)


def spring_pour():
    """Oil running into a tube. It loops."""
    t = around(2.0)
    rng = np.random.default_rng(134)
    glug = np.zeros_like(t)
    for i in range(10):
        s = np.mod(t - i / 5 - rng.uniform(0, 0.05), 2.0)
        hz = rng.uniform(210, 300)
        glug += np.sin(2 * np.pi * (hz * s + 420 * s * s)) * np.exp(-s / 0.045)
    run = looped(2.0, [(0, 0), (260, 0.4), (900, 1.0), (2100, 0.55), (4200, 0.1), (7000, 0)], 135)
    return soft(glug * 0.55 + run * 0.18)


def spring_pump():
    """A rod goes all the way in, through oil with air still in it."""
    t = time(0.5)
    push = noise(t, 300, 2400) * np.exp(-((t - 0.14) / 0.09) ** 2)
    r = np.random.default_rng(136)
    froth = np.zeros_like(t)
    for at in np.sort(r.uniform(0.06, 0.3, 14)):
        s = np.clip(t - at, 0, None)
        froth += (t >= at) * np.sin(2 * np.pi * r.uniform(420, 980) * s) * np.exp(-s / 0.012)
    return soft(push * 0.8 + froth * 0.3 + ring(t, 0.3, [(210, 0.6), (640, 0.3)], 0.03)) * fade(t, 0.01, 0.1)


def spring_gas():
    """Gas going in through a needle: thin, and steady. It loops."""
    t = around(2.0)
    hiss = looped(2.0, [(0, 0), (1500, 0.1), (3800, 0.7), (6200, 1.0), (9800, 0.6), (15000, 0)], 137)
    whistle = 0.07 * np.sin(2 * np.pi * 2650 * t + 1.4 * np.sin(2 * np.pi * 2 * t))
    return soft(hiss * 0.34 + whistle)


def spring_boing():
    """A coil let go of. It says what you'd think it says."""
    t = time(1.1)
    wobble = 1 + 0.12 * np.sin(2 * np.pi * 17 * t) * np.exp(-t / 0.35)
    hz = np.interp(t, (0, 0.08, 1.1), (150, 215, 190)) * wobble
    turns = turning(hz)
    tone = sum(a * np.sin(2 * np.pi * n * turns) * np.exp(-t / d) for n, a, d in ((1, 1.0, 0.34), (2.02, 0.5, 0.26), (3.07, 0.34, 0.18), (5.2, 0.18, 0.1)))
    return soft(tone * 0.9 + noise(t, 700, 4200) * np.exp(-t / 0.01) * 0.5, 1.2) * fade(t, 0.002, 0.3)


def spring_click():
    """One notch of a knob: small, and quite sure of itself."""
    t = time(0.12)
    return soft(ring(t, 0.004, [(2350, 0.7), (3900, 0.5), (980, 0.4)], 0.008) + noise(t, 1800, 7000) * np.exp(-t / 0.003) * 0.5)


def spring_snap():
    """A coil that's had enough: a crack, and what's left of it ringing against the car."""
    t = time(1.3)
    crack = noise(t, 200, 9000) * np.exp(-t / 0.012) * 1.8 + np.sin(2 * np.pi * turning(np.interp(t, (0, 0.1), (190, 70)))) * np.exp(-t / 0.07) * 1.3
    left = ring(t, 0.05, [(410, 0.6), (873, 0.4), (1490, 0.25)], 0.22) + ring(t, 0.24, [(430, 0.35), (905, 0.25)], 0.12) + ring(t, 0.37, [(420, 0.2), (890, 0.14)], 0.1)
    return soft(crack + left, 1.3) * fade(t, 0.001, 0.3)


# how loud, what it's called, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "spring_wind": (0.45, "springs.wind", 16, "Spring wound"),
    "spring_quench": (0.6, "springs.quench", 24, "Hot steel goes in oil"),
    "spring_pour": (0.4, "springs.pour", 12, "Oil runs in"),
    "spring_pump": (0.45, "springs.pump", 12, "Shock pumped"),
    "spring_gas": (0.35, "springs.gas", 12, "Gas hisses"),
    "spring_boing": (0.6, "springs.boing", 24, "Spring goes boing"),
    "spring_click": (0.4, "springs.click", 8, "Shock clicks round"),
    "spring_snap": (0.8, "springs.snap", 40, "Spring snaps"),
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
