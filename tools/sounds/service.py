"""Makes the sounds of servicing a car, and of one that wants it, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/service.py [names...]
"""
import sys

import numpy as np

from driving import RATE, fade, noise, pulses, ring, save, soft, time, turning


def looped(seconds, points, seed):
    """Noise as loud at each frequency as ``points`` say, that runs on into itself."""
    n = int(seconds * RATE)
    r = np.random.default_rng(seed)
    f = np.fft.rfftfreq(n, 1 / RATE)
    out = np.fft.irfft(np.fft.rfft(r.standard_normal(n)) * np.interp(f, *zip(*points)), n)
    return out / np.std(out)


def ratchet():
    """The pawl going over its teeth, slower at each end of the swing."""
    t = time(0.4)
    at = np.linspace(0, 1, 11)
    out = sum(ring(t, 0.02 + 0.33 * (0.5 - 0.5 * np.cos(np.pi * (0.08 + 0.84 * a))), [(1850, 0.5), (3120, 0.45), (5400, 0.35), (760, 0.25)], 0.009) for a in at)
    return out + noise(t, 1800, 7000) * 0.05 * fade(t, 0.05, 0.1)


def glug(t, at, hz, seconds):
    s = np.maximum(t - at, 0)
    return np.where(t >= at, np.sin(2 * np.pi * turning(hz * (1 + 0.9 * np.clip(s / seconds, 0, 1)))) * np.exp(-s / (seconds * 0.45)) * np.clip(s / 0.006, 0, 1), 0)


def oil_pour():
    """Thick, out of a narrow neck: it gulps."""
    t = time(1.9)
    r = np.random.default_rng(5)
    out = noise(t, 200, 1500) * 0.16
    at = 0.08
    while at < 1.65:
        out = out + glug(t, at, np.full(len(t), r.uniform(150, 215)), 0.12) * r.uniform(0.6, 1.0)
        at += r.uniform(0.13, 0.2)
    return out * fade(t, 0.05, 0.25)


def oil_drain():
    """A rush of it into a wide pan, thinning out to a dribble."""
    t = time(5.0)
    r = np.random.default_rng(6)
    pan = np.clip(1 - t / 5.2, 0, 1) ** 0.7
    out = (noise(t, 260, 2100) * 0.55 + noise(t, 90, 420) * 0.5) * pan * (0.8 + 0.2 * np.interp(t, np.linspace(0, 5, 60), r.uniform(-1, 1, 60)))
    for at in np.sort(r.uniform(0.05, 4.6, 75)):
        out = out + glug(t, at, np.full(len(t), r.uniform(240, 620)), r.uniform(0.03, 0.07)) * r.uniform(0.1, 0.35)
    return (out + ring(t, 0.03, [(310, 0.35), (740, 0.25), (1300, 0.12)], 0.09)) * fade(t, 0.03, 0.8)


def belt_squeal():
    """A belt that slips on its pulleys, once round every so often worse. It loops."""
    n = int(1.5 * RATE)
    t = np.arange(n) / RATE
    wobble = 0.004 * np.sin(2 * np.pi * 14 * t / 1.5) + 0.002 * np.sin(2 * np.pi * 38 * t / 1.5)
    out = sum(a * np.sin(2 * np.pi * (round(f * 1.5) / 1.5) * t + f * wobble * 2.2 + k) for k, (f, a) in enumerate(((1180, 0.45), (2360, 1.0), (3540, 0.5), (4720, 0.35), (7080, 0.16))))
    chirp = 0.55 + 0.45 * np.clip(np.sin(2 * np.pi * 14 * t / 1.5), -0.6, 1)
    return soft(out * 0.6, 1.4) * chirp + 0.12 * looped(1.5, ((0, 0), (1500, 0.2), (3000, 1), (6000, 0.5), (22050, 0)), 7)


def belt_snap():
    t = time(0.9)
    crack = noise(t, 900, 9000) * np.exp(-t / 0.018) * 1.6 + ring(t, 0.002, [(190, 1.0), (430, 0.6)], 0.03)
    flap = sum(noise(t, 200, 2600) * np.exp(-np.maximum(t - at, 0) / 0.012) * (t > at) * loud for at, loud in ((0.09, 0.9), (0.15, 0.75), (0.215, 0.6), (0.30, 0.45), (0.40, 0.3), (0.53, 0.2)))
    return soft(crack + flap, 1.2) * fade(t, 0.001, 0.2)


def brake_grind():
    """Bare metal on a disc, with a groan in it. It loops."""
    n = int(1.2 * RATE)
    t = np.arange(n) / RATE
    grit = looped(1.2, ((0, 0), (150, 0.4), (500, 1), (1300, 0.8), (3400, 0.5), (7000, 0.15), (22050, 0)), 11)
    turn = 0.62 + 0.38 * np.sin(2 * np.pi * 6 * t / 1.2) + 0.15 * np.sin(2 * np.pi * 31 * t / 1.2)
    groan = pulses(162 * t / 1.2, 3.0) * 0.8 + 0.5 * np.sin(2 * np.pi * 243 * t / 1.2)
    return soft(grit * 0.45 * turn + groan * 0.45, 1.3)


def tone(t, at, hz, seconds):
    s = t - at
    return np.where((s >= 0) & (s < seconds), (np.sin(2 * np.pi * hz * s) + 0.25 * np.sin(6 * np.pi * hz * s)) * np.clip(s / 0.004, 0, 1) * np.clip((seconds - s) / 0.008, 0, 1), 0)


def scanner_beep():
    t = time(0.07)
    return tone(t, 0.0, 2350, 0.055)


def scanner_good():
    t = time(0.3)
    return tone(t, 0.0, 1760, 0.09) + tone(t, 0.11, 2637, 0.15)


def scanner_bad():
    t = time(0.42)
    return soft(tone(t, 0.0, 660, 0.13) + tone(t, 0.18, 466, 0.2), 1.8)


def check_engine():
    """The chime a dashboard makes."""
    t = time(1.3)
    return ring(t, 0.005, [(988, 1.0), (1976, 0.35), (2964, 0.15)], 0.32) + ring(t, 0.34, [(784, 1.0), (1568, 0.35), (2352, 0.15)], 0.36)


SOUNDS = {"ratchet": (ratchet, 0.6), "oil_pour": (oil_pour, 0.7), "oil_drain": (oil_drain, 0.65), "belt_squeal": (belt_squeal, 0.5), "belt_snap": (belt_snap, 0.85),
          "brake_grind": (brake_grind, 0.7), "scanner_beep": (scanner_beep, 0.4), "scanner_good": (scanner_good, 0.45), "scanner_bad": (scanner_bad, 0.5),
          "check_engine": (check_engine, 0.55)}

if __name__ == "__main__":
    for name in sys.argv[1:] or SOUNDS:
        make, loud = SOUNDS[name]
        save(name, make(), loud)
