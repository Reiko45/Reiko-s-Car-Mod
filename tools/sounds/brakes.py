"""Makes the sounds of making brakes, and of brakes that have had enough, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/brakes.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time, turning
from service import looped
from wheels import around


def brake_turn():
    """A lathe's motor, and a tool taking a long curl of metal off a disc. It loops."""
    t = around(2.0)
    motor = 0.3 * np.sin(2 * np.pi * 96 * t) + 0.16 * np.sin(2 * np.pi * 192 * t + 0.5 * np.sin(2 * np.pi * 4 * t)) + 0.08 * np.sin(2 * np.pi * 388 * t)
    curl = looped(2.0, [(0, 0), (900, 0.15), (2300, 0.9), (4100, 1.0), (7600, 0.5), (12000, 0)], 71) * (0.7 + 0.3 * np.sin(2 * np.pi * 7.5 * t))
    sing = 0.1 * np.sin(2 * np.pi * 1840 * t + 0.8 * np.sin(2 * np.pi * 7.5 * t))
    return soft(motor + curl * 0.34 + sing)


def brake_drill():
    """In, through, and out again: a bite, a whine that drops as it takes hold, and a ping off the disc."""
    t = time(0.55)
    bite = fade(t, 0.02, 0.22) * np.where(t < 0.3, 1, np.exp(-np.maximum(t - 0.3, 0) / 0.05))
    whine = 0.36 * np.sin(2 * np.pi * turning(980 - 330 * np.clip(t / 0.24, 0, 1) + 420 * np.clip((t - 0.26) / 0.1, 0, 1)))
    grit = noise(t, 1200, 7800) * (0.5 + 0.4 * np.sin(2 * np.pi * 54 * t))
    return soft((whine + grit * 0.7) * bite) + ring(t, 0.3, [(1430, 0.24), (2610, 0.2), (4180, 0.12)], 0.09)


def brake_bore():
    """A boring bar going down into a block of alloy: low, and it chatters. It loops."""
    t = around(2.0)
    bar = 0.4 * np.sin(2 * np.pi * 61 * t) + 0.22 * np.sin(2 * np.pi * 122 * t + 0.9 * np.sin(2 * np.pi * 9 * t)) + 0.1 * np.sin(2 * np.pi * 305 * t)
    chips = looped(2.0, [(0, 0), (500, 0.4), (1500, 1.0), (3300, 0.7), (6200, 0.2), (9000, 0)], 72) * np.clip(np.sin(2 * np.pi * 18 * t), 0, 1) ** 0.6
    return soft(bar + chips * 0.42)


def brake_click():
    """A knob going round by one notch."""
    t = time(0.12)
    return ring(t, 0.004, [(2150, 0.5), (3870, 0.35), (820, 0.4)], 0.009) + ring(t, 0.03, [(1720, 0.2), (3100, 0.14)], 0.007)


def brake_shudder():
    """A disc that isn't flat, going round between its pads: a soft thud every time the high spot comes by. It loops."""
    t = around(1.0)
    out = np.zeros_like(t)
    for i in range(7):
        s = np.mod(t - i / 7, 1.0)
        out += np.sin(2 * np.pi * (74 * s + 0.6 * (1 - np.exp(-s / 0.02)))) * np.exp(-s / 0.045) * (1.0 if i % 2 == 0 else 0.8)
    rub = looped(1.0, [(0, 0), (120, 0.6), (420, 1.0), (1100, 0.4), (2600, 0.1), (5000, 0)], 73) * (0.55 + 0.45 * np.sin(2 * np.pi * 7 * t))
    return soft(out * 0.9 + rub * 0.16)


def brake_fade():
    """Pads that have gone to glass on a red hot disc: a hollow groan and a hiss, and not much stopping. It loops."""
    t = around(2.0)
    groan = 0.3 * np.sin(2 * np.pi * 143 * t + 1.6 * np.sin(2 * np.pi * 3 * t)) + 0.18 * np.sin(2 * np.pi * 214 * t + 1.1 * np.sin(2 * np.pi * 5 * t))
    hiss = looped(2.0, [(0, 0), (1400, 0.1), (3800, 0.8), (7200, 1.0), (11000, 0.4), (15000, 0)], 74)
    rasp = looped(2.0, [(0, 0), (250, 0.5), (700, 1.0), (1900, 0.3), (4000, 0)], 75) * (0.6 + 0.4 * np.sin(2 * np.pi * 11 * t))
    return soft(groan + hiss * 0.12 + rasp * 0.3)


# how loud, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "brake_turn": (0.45, "brakes.turn", 16, "Disc is turned"),
    "brake_drill": (0.55, "brakes.drill", 16, "Disc is drilled"),
    "brake_bore": (0.5, "brakes.bore", 16, "Caliper is bored"),
    "brake_click": (0.4, "brakes.click", 10, "Knob clicks"),
    "brake_shudder": (0.6, "brakes.shudder", 20, "Warped disc shudders"),
    "brake_fade": (0.5, "brakes.fade", 24, "Hot brakes groan"),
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
