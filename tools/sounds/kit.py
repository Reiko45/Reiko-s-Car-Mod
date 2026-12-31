"""Makes the sounds of making a body kit, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/kit.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time
from service import looped
from wheels import around


def kit_cut():
    """A cutting torch: a hard hiss with a scream in it, and sparks that spit. It loops."""
    t = around(2.0)
    hiss = looped(2.0, [(0, 0), (900, 0.1), (2600, 0.55), (5200, 1.0), (9000, 0.8), (14000, 0.3)], 91)
    roar = looped(2.0, [(0, 0), (60, 0.6), (180, 1.0), (520, 0.5), (1200, 0)], 92)
    arc = np.sin(2 * np.pi * 1180 * t + 1.4 * np.sin(2 * np.pi * 9 * t)) * (0.7 + 0.3 * np.sin(2 * np.pi * 31 * t))
    rng = np.random.default_rng(93)
    spit = np.zeros_like(t)
    for at in np.sort(rng.uniform(0.0, 1.95, 26)):
        s = np.maximum(t - at, 0)
        spit += np.where(t >= at, np.exp(-s / 0.005), 0) * rng.uniform(0.3, 1.0)
    crackle = looped(2.0, [(0, 0), (1800, 0.6), (4200, 1.0), (12000, 0.4)], 94) * np.minimum(spit, 1.2)
    return soft(hiss * 0.3 + roar * 0.17 + arc * 0.045 + crackle * 0.32)


def kit_gun():
    """A rivet gun hammering: air behind it, and steel on steel some thirty times a second. It loops."""
    t = around(1.0)
    beat = 28.0
    turn = np.mod(t * beat, 1.0) / beat
    knock = sum(k * np.sin(2 * np.pi * hz * turn) * np.exp(-turn / d) for hz, k, d in ((240, 0.7, 0.010), (910, 0.55, 0.006), (2350, 0.45, 0.004), (4100, 0.25, 0.003)))
    air = looped(1.0, [(0, 0), (500, 0.3), (1800, 1.0), (5200, 0.7), (11000, 0.2)], 95) * (0.45 + 0.55 * np.exp(-turn / 0.012))
    body = 0.16 * np.sin(2 * np.pi * beat * t) + 0.14 * np.sin(2 * np.pi * beat * 4 * t)
    return soft(knock * 0.8 + air * 0.17 + body)


def kit_rivet():
    """It's in: a last knock, and the sheet ringing after it."""
    t = time(0.42)
    clack = noise(t, 1400, 7000) * np.exp(-t / 0.006) * 0.6
    return soft(clack + ring(t, 0.0, [(520, 0.55), (1330, 0.45), (2210, 0.35), (3870, 0.2)], 0.05) + ring(t, 0.035, [(196, 0.35), (410, 0.25)], 0.07)) * fade(t, 0.001, 0.12)


def kit_done():
    """All of it lifted off the bench and set down on its edge: a sheet of steel that wobbles."""
    t = time(1.0)
    wob = 1.0 + 0.035 * np.sin(2 * np.pi * 7.5 * t) * np.exp(-t / 0.35)
    turning = np.cumsum(wob) / len(t) * 1.0
    sheet = sum(k * np.sin(2 * np.pi * hz * turning) * np.exp(-t / d) for hz, k, d in ((148, 0.5, 0.30), (331, 0.42, 0.24), (587, 0.32, 0.17), (1012, 0.2, 0.10), (1760, 0.12, 0.06)))
    set_down = noise(t, 300, 3200) * np.exp(-t / 0.012) * 0.5
    second = ring(t, 0.17, [(420, 0.3), (980, 0.22), (2140, 0.12)], 0.05)
    return soft((sheet + set_down + second) * fade(t, 0.002, 0.3))


# how loud, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "kit_cut": (0.4, "kit.cut", 16, "Cutting torch hisses"),
    "kit_gun": (0.42, "kit.gun", 16, "Rivet gun hammers"),
    "kit_rivet": (0.5, "kit.rivet", 14, "Rivet snaps tight"),
    "kit_done": (0.5, "kit.done", 14, "Sheet metal is set down"),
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
