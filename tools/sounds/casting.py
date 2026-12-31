"""Makes the sounds of casting an engine block and boring it, out of nothing but sums. Needs numpy and ffmpeg. (The burner and the pour are the Wheel Foundry's.)

    python3 tools/sounds/casting.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import noise, ring, soft, time, turning
from service import looped
from wheels import around


def casting_shakeout():
    """The box comes open, and a block is knocked out of the sand: three blows of a hammer, the thump of it, and sand running off."""
    t = time(1.7)
    out = np.zeros_like(t)
    for at, much in ((0.02, 0.8), (0.3, 1.0), (0.56, 0.7)):
        s = t - at
        on = s >= 0
        blow = np.where(on, np.sin(2 * np.pi * 172 * s) * np.exp(-np.clip(s, 0, None) / 0.04) + 0.5 * np.sin(2 * np.pi * 418 * s) * np.exp(-np.clip(s, 0, None) / 0.07), 0)
        out += much * 0.6 * blow
    out += ring(t, 0.3, [(388, 0.3), (902, 0.22), (1655, 0.14)], 0.2) * 0.8
    s = np.clip(t - 0.8, 0, None)
    thump = np.where(t >= 0.8, np.sin(2 * np.pi * turning(92 - 40 * np.clip(s / 0.1, 0, 1))) * np.exp(-s / 0.11), 0)
    sand = noise(t, 1400, 8500) * (0.10 + 0.5 * np.exp(-((t - 0.95) / 0.22) ** 2) + 0.18 * np.exp(-((t - 0.4) / 0.2) ** 2)) * np.clip((1.7 - t) / 0.5, 0, 1)
    return soft(out + 1.1 * thump + 0.6 * sand)


def casting_bore():
    """A boring bar going round in a cylinder: a slow gear whine, and the hiss of a long clean cut, once for each turn. It loops."""
    t = around(2.0)
    hum = 0.2 * np.sin(2 * np.pi * 58 * t) + 0.12 * np.sin(2 * np.pi * 116 * t + 0.5 * np.sin(2 * np.pi * 3 * t)) + 0.07 * np.sin(2 * np.pi * 348 * t + 0.9 * np.sin(2 * np.pi * 6 * t))
    cut = looped(2.0, [(0, 0), (700, 0.35), (1900, 1.0), (3800, 0.7), (7600, 0.25), (12000, 0)], 141) * (0.6 + 0.4 * np.sin(2 * np.pi * 6 * t))
    ringing = 0.05 * np.sin(2 * np.pi * 1210 * t + 1.6 * np.sin(2 * np.pi * 6 * t))
    return soft(hum + 0.34 * cut + ringing)


def casting_chatter():
    """Fed too fast: the bar hammers against the wall, and howls. It loops."""
    t = around(2.0)
    beat = np.clip(np.sin(2 * np.pi * 94 * t), 0, 1) ** 4
    howl = np.sin(2 * np.pi * 745 * t + 2.0 * np.sin(2 * np.pi * 94 * t)) + 0.6 * np.sin(2 * np.pi * 1490 * t + 1.4 * np.sin(2 * np.pi * 94 * t))
    grit = looped(2.0, [(0, 0), (1200, 0.5), (3200, 1.0), (6500, 0.6), (11000, 0)], 142)
    return soft((0.55 * howl + 0.6 * grit) * beat * (0.8 + 0.2 * np.sin(2 * np.pi * 5 * t)) + 0.2 * np.sin(2 * np.pi * 94 * t))


# how loud, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "casting_shakeout": (0.6, "casting.shakeout", 20, "Engine block breaks out of its mold"),
    "casting_bore": (0.42, "casting.bore", 16, "Boring bar cuts"),
    "casting_chatter": (0.5, "casting.chatter", 16, "Boring bar chatters"),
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
