"""Makes the sounds of field work: soil turning, seed dropping, blades cutting, a baler packing, a combine threshing and a bale landing. Each
lasts a little longer than the time between two of them, so that they run together while a tool's at work. Needs numpy and ffmpeg.

    python3 tools/sounds/farm.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, pulses, ring, rng, soft, time, turning


def farm_soil():
    t = time(0.95)
    slide = noise(t, 90, 700) * (0.55 + 0.45 * np.abs(noise(t, 1, 14)))
    clods = sum(ring(t, at, [(f, 0.8), (f * 2.3, 0.4)], 0.02) * g for at, f, g in zip(rng.uniform(0.02, 0.85, 26), rng.uniform(90, 260, 26), rng.uniform(0.2, 0.8, 26)))
    stones = sum(ring(t, at, [(1900, 0.2), (3300, 0.1)], 0.008) for at in rng.uniform(0.1, 0.8, 4))
    return soft(slide * 1.1 + clods * 0.6 + stones * 0.5) * fade(t, 0.12, 0.3)


def farm_sow():
    t = time(0.8)
    seeds = sum(ring(t, at, [(f, 0.5), (f * 1.7, 0.3)], 0.005) * g for at, f, g in zip(rng.uniform(0.01, 0.74, 60), rng.uniform(1500, 4200, 60), rng.uniform(0.15, 0.6, 60)))
    wheel = pulses(turning(np.full(len(t), 9.0)), 12.0) * noise(t, 400, 1800) * 0.5
    return (seeds + wheel + noise(t, 160, 900) * 0.18) * fade(t, 0.05, 0.2)


def farm_mow():
    t = time(0.9)
    blades = 0.5 * np.sin(2 * np.pi * turning(np.full(len(t), 172.0))) + 0.3 * pulses(turning(np.full(len(t), 86.0)), 3.0)
    swish = noise(t, 1400, 7000) * (0.4 + 0.6 * np.abs(np.sin(2 * np.pi * 11 * t)))
    stems = noise(t, 600, 3000) * np.clip(noise(t, 2, 26), 0, 1) * 1.2
    return soft(blades * 0.45 + swish * 0.42 + stems * 0.6) * fade(t, 0.1, 0.28)


def farm_bale():
    t = time(1.0)
    out = noise(t, 300, 2600) * 0.12
    for at in (0.06, 0.52):  # the plunger, there and back
        out = out + ring(t, at, [(58, 1.0), (91, 0.7), (210, 0.35)], 0.07) + noise(t, 120, 1600) * np.exp(-((t - at - 0.05) / 0.06) ** 2) * 0.7
        out = out + ring(t, at + 0.24, [(340, 0.35), (890, 0.25), (1720, 0.12)], 0.02)
    knot = ring(t, 0.42, [(1240, 0.2), (2700, 0.14)], 0.012)
    return soft(out + knot) * fade(t, 0.02, 0.2)


def farm_harvest():
    t = time(1.05)
    drum = pulses(turning(np.full(len(t), 27.0)), 4.0) * 0.6 + 0.35 * np.sin(2 * np.pi * turning(np.full(len(t), 81.0)))
    chaff = noise(t, 900, 6500) * (0.45 + 0.4 * np.abs(np.sin(2 * np.pi * 6.7 * t))) * 0.6
    grain = sum(ring(t, at, [(f, 0.4)], 0.004) * g for at, f, g in zip(rng.uniform(0.02, 1.0, 70), rng.uniform(1800, 5200, 70), rng.uniform(0.1, 0.45, 70)))
    knife = pulses(turning(np.full(len(t), 15.0)), 16.0) * noise(t, 1600, 5000) * 0.6
    return soft(drum + chaff + grain * 0.7 + knife) * fade(t, 0.12, 0.3)


def farm_bale_drop():
    t = time(0.6)
    thud = ring(t, 0.02, [(52, 1.0), (84, 0.8), (131, 0.35)], 0.07)
    rustle = noise(t, 500, 5200) * np.exp(-np.maximum(t - 0.02, 0) / 0.09) * (t > 0.02) * 0.6
    settle = noise(t, 700, 3800) * np.exp(-((t - 0.24) / 0.06) ** 2) * 0.22
    return soft(thud * 1.3 + rustle + settle) * fade(t, 0.004, 0.2)


# How loud each file is, how far off it's heard in blocks, and what the subtitles say.
SOUNDS = {
    "soil": (0.6, 32, "Soil turns"), "sow": (0.4, 20, "Seed drops"), "mow": (0.55, 36, "Blades cut"), "bale": (0.65, 40, "Baler packs"), "harvest": (0.6, 48, "Crops thresh"), "bale_drop": (0.7, 28, "Bale thuds"),
}

if __name__ == "__main__":
    for name in sys.argv[1:] or SOUNDS:
        driving.save("farm_" + name, globals()["farm_" + name](), SOUNDS[name][0])
    assets = os.path.join(driving.OUT, "..")
    file = os.path.join(assets, "sounds.json")
    with open(file, encoding="utf-8") as f:
        all_ = json.load(f)
    for name, (_, far, says) in SOUNDS.items():
        all_["farm." + name] = {"sounds": [{"name": "reikocars:farm_" + name, "attenuation_distance": far}], "subtitle": "subtitles.reikocars.farm." + name}
    with open(file, "w", encoding="utf-8") as f:
        json.dump(all_, f, indent=2)
        f.write("\n")
