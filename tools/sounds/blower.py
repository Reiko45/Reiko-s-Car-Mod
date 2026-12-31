"""Makes the sounds of superchargers that are built by hand, and of what goes wrong with them; and a Blower Bench at work. (The whine of one while it's driven is
part of the engine's own voice: com.reiko.cars.sound.EngineSynth.) Out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/blower.py [names...]
"""
import sys

import numpy as np

from driving import RATE, fade, noise, ring, save, soft, time


def blower_squeal():
    """A belt that can't hold on: rubber over steel, and everybody turns round to look."""
    t = time(0.9)
    hz = np.interp(t, (0, 0.12, 0.6, 0.9), (1180, 1660, 1580, 1230)) * (1 + 0.012 * np.sin(2 * np.pi * 31 * t))
    turns = np.cumsum(hz) / RATE
    cry = sum(a * np.sin(2 * np.pi * k * turns) for k, a in ((1, 0.8), (2, 0.55), (3, 0.3), (4, 0.18), (5, 0.1)))
    chatter = 0.72 + 0.28 * np.sin(2 * np.pi * 58 * t)
    loud = np.interp(t, (0, 0.05, 0.62, 0.9), (0, 1, 0.85, 0))
    return soft((cry * chatter + noise(t, 1200, 5200) * 0.4) * loud, 1.6) * fade(t, 0.01, 0.12)


def blower_belt_snap():
    """Crack, and then what's left of it goes round and hits everything there is to hit."""
    t = time(1.1)
    out = noise(t, 300, 7500) * np.exp(-t / 0.012) * 2.0 + np.sin(2 * np.pi * np.cumsum(np.interp(t, (0, 0.04, 1.1), (330, 130, 90))) / RATE) * np.exp(-t / 0.05) * 1.2
    r = np.random.default_rng(17)
    at, gap = 0.07, 0.055
    while at < 0.8:
        slap = np.clip((t - at) / 0.001, 0, 1) * np.exp(-np.clip(t - at, 0, None) / 0.014) * (t >= at)
        out = out + (noise(t, 220, 2400) * 0.9 + 0.5 * np.sin(2 * np.pi * r.uniform(180, 320) * t)) * slap * (1 - at) * r.uniform(0.6, 1.0)
        at += gap
        gap *= 1.16
    whirr = np.sin(2 * np.pi * np.cumsum(np.interp(t, (0, 1.1), (620, 120))) / RATE) * np.exp(-t / 0.4) * 0.12
    return soft(out + whirr, 1.5) * fade(t, 0.0005, 0.2)


def blower_clutch():
    """A magnet takes hold of a pulley: clack."""
    t = time(0.16)
    return soft(ring(t, 0.0, [(760, 0.8), (1870, 0.5), (3300, 0.3)], 0.012) + ring(t, 0.018, [(540, 0.6), (1420, 0.4)], 0.02) + noise(t, 900, 6000) * np.exp(-t / 0.004) * 0.7, 1.2) * fade(t, 0.0005, 0.05)


def blower_scrape():
    """Two rotors that ought never to meet, meeting: once each time round."""
    t = time(0.75)
    beat = np.clip(np.sin(2 * np.pi * 27 * t), 0, 1) ** 1.5
    metal = sum(np.sin(2 * np.pi * f * t + 2.2 * np.sin(2 * np.pi * 27 * t)) * a for f, a in ((1310, 0.5), (2140, 0.4), (3370, 0.28), (4790, 0.15)))
    return soft((metal + noise(t, 1800, 8200) * 0.9) * (0.12 + beat) * np.interp(t, (0, 0.06, 0.5, 0.75), (0, 1, 0.7, 0)), 1.4) * fade(t, 0.005, 0.15)


def blower_seize():
    """It screeches, it groans, and it stops: all in a second."""
    t = time(1.3)
    speed = np.interp(t, (0, 0.55, 0.72, 1.3), (1.0, 0.45, 0.0, 0.0))
    turns = np.cumsum(speed) / RATE
    screech = sum(a * np.sin(2 * np.pi * f * turns + 1.5 * np.sin(2 * np.pi * 41 * turns)) for f, a in ((2350, 0.6), (3480, 0.4), (1190, 0.5), (590, 0.4)))
    on = np.interp(t, (0, 0.03, 0.6, 0.72), (0, 1, 1, 0))
    clunk = ring(t, 0.70, [(150, 1.0), (390, 0.8), (870, 0.5), (1960, 0.3)], 0.10) * 1.5
    return soft((screech + noise(t, 900, 7000) * 0.7) * on + clunk + noise(t, 80, 700) * np.clip((t - 0.7) / 0.002, 0, 1) * np.exp(-np.clip(t - 0.7, 0, None) / 0.06) * 1.2, 1.5) * fade(t, 0.002, 0.25)


def blower_backfire():
    """All the fuel in it goes off at once, the wrong side of the valves."""
    t = time(1.5)
    crack = noise(t, 150, 6500) * np.exp(-t / 0.022) * 2.2
    boom = np.sin(2 * np.pi * np.cumsum(np.interp(t, (0, 0.08, 1.5), (150, 62, 38))) / RATE) * np.exp(-t / 0.17) * 1.9
    roar = noise(t, 60, 900) * np.exp(-t / 0.25) * 0.9
    lid = ring(t, 0.05, [(640, 0.4), (1510, 0.3), (2750, 0.2)], 0.09)
    return soft(crack + boom + roar + lid, 1.9) * fade(t, 0.0005, 0.4)


def blower_bench_cut():
    """A long slow cut along a rotor, the bar turning a little under it all the way."""
    t = time(1.9)
    speed = np.interp(t, (0, 0.25, 1.5, 1.9), (0.3, 1.0, 1.0, 0.1))
    turns = np.cumsum(speed) / RATE
    motor = sum(a * np.sin(2 * np.pi * f * turns) for f, a in ((94, 0.5), (188, 0.35), (376, 0.2), (940, 0.1)))
    biting = np.interp(t, (0.25, 0.4, 1.35, 1.5), (0, 1, 1, 0))
    tooth = 0.6 + 0.4 * np.sin(2 * np.pi * 47 * turns)
    return soft(motor * 0.7 + (noise(t, 1500, 7000) * 0.5 + 0.25 * np.sin(2 * np.pi * 1240 * turns + 1.4 * np.sin(2 * np.pi * 47 * turns))) * biting * tooth, 1.1) * fade(t, 0.05, 0.3)


def blower_bench_turn():
    """A pair of rotors, gone a bit further round by hand: oil, and the tick of a gear."""
    t = time(0.2)
    return (ring(t, 0.012, [(1450, 0.5), (2900, 0.25)], 0.009) + ring(t, 0.085, [(1240, 0.4), (2610, 0.2)], 0.010) + noise(t, 260, 1100) * np.sin(np.pi * np.clip(t / 0.2, 0, 1)) * 0.22) * fade(t, 0.002, 0.04)


SOUNDS = {"blower_squeal": (blower_squeal, 0.7), "blower_belt_snap": (blower_belt_snap, 0.95), "blower_clutch": (blower_clutch, 0.5), "blower_scrape": (blower_scrape, 0.75),
          "blower_seize": (blower_seize, 0.7), "blower_backfire": (blower_backfire, 0.98), "blower_bench_cut": (blower_bench_cut, 0.55), "blower_bench_turn": (blower_bench_turn, 0.35)}

if __name__ == "__main__":
    for name in sys.argv[1:] or SOUNDS:
        make, loud = SOUNDS[name]
        save(name, make(), loud)
