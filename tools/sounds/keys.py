"""Makes the sound of a key being cut, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/keys.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import soft
from service import looped
from wheels import around


def key_wheel():
    """A small cutting wheel: a motor that whines, and teeth that sing on metal. It loops. (The game has it lower and louder while it bites.)"""
    t = around(2.0)
    whine = 0.24 * np.sin(2 * np.pi * 412 * t + 0.4 * np.sin(2 * np.pi * 6 * t)) + 0.13 * np.sin(2 * np.pi * 824 * t) + 0.08 * np.sin(2 * np.pi * 1648 * t + 0.6 * np.sin(2 * np.pi * 11 * t))
    hum = 0.2 * np.sin(2 * np.pi * 103 * t)
    teeth = looped(2.0, [(0, 0), (900, 0.1), (2400, 0.7), (3900, 1.2), (5600, 0.7), (9000, 0.35), (13000, 0)], 91) * (0.72 + 0.28 * np.sin(2 * np.pi * 34 * t))
    sing = 0.1 * np.sin(2 * np.pi * 3110 * t) * (0.6 + 0.4 * np.sin(2 * np.pi * 17 * t))
    return soft(whine + hum + teeth * 0.24 + sing)


# how loud, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "key_wheel": (0.36, "key.wheel", 14, "Key is cut"),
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
