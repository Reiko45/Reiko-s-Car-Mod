"""Makes the sounds of a workshop on the back of a truck, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/shop.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time
from service import looped
from wheels import around


def shop_engine():
    """A one-cylinder engine turning a compressor over: a thump, a clatter and a whirr. It loops."""
    t = around(2.0)
    beat = 14.0  # to the second
    phase = (t * beat) % 1.0
    thump = np.exp(-phase / 0.16) * np.sin(2 * np.pi * 74 * t) + 0.5 * np.exp(-((phase - 0.5) % 1.0) / 0.1) * np.sin(2 * np.pi * 121 * t)
    clatter = looped(2.0, [(0, 0), (900, 0.1), (2400, 0.8), (4600, 0.5), (9000, 0.1), (12000, 0)], 61) * np.exp(-phase / 0.07)
    whirr = 0.16 * np.sin(2 * np.pi * 233 * t + 0.6 * np.sin(2 * np.pi * beat * t)) + 0.08 * np.sin(2 * np.pi * 466 * t)
    return soft(thump * 0.62 + clatter * 0.32 + whirr)


def shop_starts():
    """A starter cranks it over, it catches, and picks up."""
    t = time(1.5)
    cranks = np.sin(2 * np.pi * 96 * t) * (0.55 + 0.45 * np.sin(2 * np.pi * 7.5 * t)) * (t < 0.62)
    s = np.maximum(t - 0.55, 0)
    turns = 5 * s + 5.5 * s * s
    runs = np.exp(-(turns % 1.0) / 0.2) * np.sin(2 * np.pi * 70 * t) * (t > 0.55) * np.minimum(1, s / 0.12)
    rattle = noise(t, 1500, 5200) * np.exp(-(turns % 1.0) / 0.08) * (t > 0.55)
    return soft((cranks * 0.42 + noise(t, 300, 1600) * 0.12 * (t < 0.62) + runs * 0.75 + rattle * 0.25) * fade(t, 0.02, 0.25))


def shop_welds():
    """A welder's arc, struck twice: it spits and fizzes."""
    t = time(1.25)
    r = np.random.default_rng(62)
    arc = noise(t, 700, 9500) * (0.35 + 0.65 * (r.uniform(0, 1, t.size // 220 + 1).repeat(220)[:t.size] > 0.42))
    on = ((t > 0.03) & (t < 0.5)) | ((t > 0.62) & (t < 1.12))
    hum = np.sin(2 * np.pi * 120 * t) + 0.6 * np.sin(2 * np.pi * 240 * t) + 0.3 * np.sin(2 * np.pi * 600 * t)
    ticks = sum(ring(t, at, [(5200, 0.3), (7900, 0.15)], 0.01) for at in (0.03, 0.62, 0.55, 1.15))
    return soft((arc * 0.55 + hum * 0.16) * on * fade(t, 0.004, 0.06) + ticks)


def shop_pump():
    """A fuel pump runs up, and it goes gurgling down a hose."""
    t = time(1.7)
    motor = np.sin(2 * np.pi * (150 * t + 40 * np.minimum(t, 0.4))) * 0.34 + np.sin(2 * np.pi * (450 * t + 120 * np.minimum(t, 0.4))) * 0.08
    flow = noise(t, 260, 1500) * (0.6 + 0.4 * np.sin(2 * np.pi * 9 * t + 2 * np.sin(2 * np.pi * 2.3 * t)))
    clunk = ring(t, 1.5, [(410, 0.5), (980, 0.25)], 0.05)
    return soft((motor + flow * 0.42) * fade(t, 0.12, 0.2) * (t < 1.56) + clunk)


def shop_reel():
    """A hose pulled off its reel, over the ratchet, and let back on."""
    t = time(1.3)
    out = np.zeros_like(t)
    r = np.random.default_rng(63)
    at = 0.02
    while at < 1.2:
        out += ring(t, at, [(1850 + r.uniform(-120, 120), 0.32), (3300, 0.16)], 0.012)
        at += 0.045 if at < 0.55 else 0.028 + 0.03 * (at - 0.55)
    return soft(out + noise(t, 200, 900) * 0.16 * fade(t, 0.05, 0.3))


def impact_wrench():
    """An impact wrench runs a bolt down, and hammers it tight."""
    t = time(0.62)
    spins = np.minimum(t / 0.05, 1) * (t < 0.55)
    air = noise(t, 1800, 9800) * 0.34 * spins
    whine = np.sin(2 * np.pi * (520 * t + 500 * np.minimum(t, 0.16))) * 0.2 * spins
    hits = sum(ring(t, 0.17 + i * 0.027, [(980, 0.42), (2260, 0.3), (4100, 0.14)], 0.013) for i in range(14))
    return soft((air + whine) * fade(t, 0.01, 0.06) + hits)


def crane_winds():
    """A crane's winch and its hydraulics, under a load."""
    t = time(1.05)
    groan = np.sin(2 * np.pi * 88 * t + 0.7 * np.sin(2 * np.pi * 4 * t)) * 0.36 + np.sin(2 * np.pi * 264 * t) * 0.12 + np.sin(2 * np.pi * 703 * t) * 0.07
    links = sum(ring(t, 0.06 + i * 0.16, [(640, 0.2), (1490, 0.13)], 0.03) for i in range(6))
    return soft((groan + noise(t, 1200, 3600) * 0.09) * fade(t, 0.08, 0.12) + links)


# how loud, what it's called, how far it carries in blocks, and how it's put into words
SOUNDS = {
    "shop_engine": (0.5, "shop.engine", 24, "Compressor runs"),
    "shop_starts": (0.6, "shop.start", 20, "Compressor starts"),
    "shop_welds": (0.6, "shop.weld", 18, "Welder crackles"),
    "shop_pump": (0.5, "shop.pump", 14, "Fuel is pumped"),
    "shop_reel": (0.5, "shop.reel", 14, "Hose reel ratchets"),
    "impact_wrench": (0.6, "shop.impact", 22, "Impact wrench rattles"),
    "crane_winds": (0.55, "shop.crane", 22, "Crane winds"),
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
