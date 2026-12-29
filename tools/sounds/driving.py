"""Makes the sounds of shifting gears, of working a car's suspension and of sliding tires, out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/driving.py [names...]
"""
import os
import subprocess
import sys

import numpy as np

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/assets/reikocars/sounds/")
RATE = 44100
rng = np.random.default_rng(1946)


def time(seconds):
    return np.arange(int(seconds * RATE)) / RATE


def noise(t, low, high):
    """Hiss with nothing in it below ``low`` Hz or above ``high``."""
    spectrum = np.fft.rfft(rng.standard_normal(len(t)))
    f = np.fft.rfftfreq(len(t), 1 / RATE)
    spectrum *= 1 / (1 + (low / np.maximum(f, 1)) ** 6) / (1 + (f / high) ** 6)
    out = np.fft.irfft(spectrum, len(t))
    return out / np.abs(out).max()


def ring(t, at, freqs, decay):
    """Something struck at ``at`` seconds: ``freqs`` are (Hz, how loud), the high ones dying away first."""
    s = np.maximum(t - at, 0)
    out = sum(a * np.sin(2 * np.pi * f * s) * np.exp(-s / (decay * (300 / f) ** 0.4)) for f, a in freqs)
    return np.where(t >= at, out * np.minimum(1, s * 2000), 0)


def fade(t, up, down):
    return np.clip(t / up, 0, 1) * np.clip((t[-1] - t) / down, 0, 1)


def turning(hz):
    """How many times something's gone round, turning ``hz`` times a second (which may change)."""
    return np.cumsum(np.broadcast_to(hz, hz.shape)) / RATE


def pulses(turns, sharp):
    """A thump for each turn, more of a crack the ``sharp``er it is."""
    return np.exp(-sharp * (turns % 1.0)) - (1 - np.exp(-sharp)) / sharp


def soft(x, drive=1.0):
    return np.tanh(x * drive)


def gear_shift():
    t = time(0.26)
    slide = noise(t, 1200, 4200) * np.exp(-((t - 0.03) / 0.018) ** 2) * 0.35
    first = ring(t, 0.012, [(410, 0.4), (1260, 0.35), (2310, 0.2)], 0.018)
    home = ring(t, 0.075, [(128, 1.0), (236, 0.7), (640, 0.4), (1480, 0.25)], 0.035)
    return slide + first * 0.6 + home + noise(t, 300, 2500) * np.exp(-np.maximum(t - 0.075, 0) / 0.012) * (t > 0.075) * 0.4


def gear_grind():
    t = time(0.62)
    teeth = turning(118 - 46 * t / t[-1] + 7 * np.sin(2 * np.pi * 13 * t))
    hit = pulses(teeth, 9.0) * (0.75 + 0.25 * np.sin(2 * np.pi * 17 * t))
    body = sum(a * np.convolve(hit, np.exp(-time(0.02) / d) * np.sin(2 * np.pi * f * time(0.02)))[:len(t)] for f, a, d in
               ((760, 1.0, 0.004), (1730, 0.9, 0.003), (2900, 0.6, 0.002)))
    rasp = noise(t, 1500, 5200) * np.clip(hit, 0, 1)
    return soft(body / np.abs(body).max() * 1.2 + rasp * 0.7, 1.6) * fade(t, 0.02, 0.16) + ring(t, 0.5, [(150, 0.8), (520, 0.4)], 0.03)


def stall():
    t = time(1.05)
    speed = 21 * np.exp(-t * 1.5) * (t < 0.86)
    chug = pulses(turning(speed), 5.0) * (t < 0.86)
    low = np.convolve(chug, np.exp(-time(0.05) / 0.012) * np.sin(2 * np.pi * 74 * time(0.05)))[:len(t)]
    out = low / np.abs(low).max() * (1 - 0.35 * t / t[-1])
    out += noise(t, 80, 700) * np.clip(chug, 0, 1) * 0.5
    return soft(out * 1.4) * fade(t, 0.01, 0.1) + ring(t, 0.84, [(92, 0.9), (210, 0.5), (690, 0.25)], 0.05)


def over_rev():
    t = time(1.0)
    hz = 186 + 74 * np.exp(-((t - 0.16) / 0.13) ** 2) - 46 * t
    scream = sum(pulses(turning(hz * k), 4.0) * a for k, a in ((1, 1.0), (2.003, 0.6), (0.5, 0.5), (3.01, 0.25)))
    return soft(scream * (1 + 0.25 * np.sin(2 * np.pi * 31 * t)) + noise(t, 900, 4500) * 0.35, 1.2) * fade(t, 0.03, 0.45)


def air_up():
    t = time(0.95)
    motor = pulses(turning(np.full(len(t), 58.0) * np.clip(0.6 + t * 4, 0, 1)), 3.0) + 0.4 * np.sin(2 * np.pi * turning(np.full(len(t), 348.0)))
    return (motor * 0.45 + noise(t, 700, 3200) * 0.4) * fade(t, 0.12, 0.3)


def air_out():
    t = time(0.85)
    return noise(t, 1100, 7500) * (0.25 + np.exp(-t / 0.16)) * fade(t, 0.008, 0.45) + ring(t, 0.004, [(320, 0.5), (980, 0.3)], 0.012)


def pump(t, low, high, rise):
    hz = low + (high - low) * np.clip(t / rise, 0, 1)
    return 0.6 * pulses(turning(hz), 3.0) + 0.35 * np.sin(2 * np.pi * turning(hz * 6.02)) + 0.2 * np.sin(2 * np.pi * turning(hz * 11.1))


def pump_up():
    t = time(0.62)
    return (pump(t, 96, 128, 0.2) + noise(t, 500, 2600) * 0.18) * fade(t, 0.03, 0.16) + ring(t, 0.005, [(260, 0.5), (1400, 0.3)], 0.012) + ring(t, 0.52, [(210, 0.4), (900, 0.2)], 0.014)


def hop():
    t = time(0.55)
    push = pump(t, 90, 210, 0.13) * np.exp(-((t - 0.09) / 0.075) ** 2) * 1.3
    clank = ring(t, 0.004, [(175, 0.9), (430, 0.6), (1120, 0.45), (2480, 0.25)], 0.03)
    heave = ring(t, 0.05, [(62, 1.0), (97, 0.6)], 0.09)
    rattle = ring(t, 0.21, [(540, 0.25), (1730, 0.2)], 0.02) + ring(t, 0.26, [(610, 0.18), (1980, 0.14)], 0.02)
    return soft(push + clank + heave + rattle + noise(t, 1500, 6000) * np.exp(-t / 0.05) * 0.25, 1.1) * fade(t, 0.001, 0.12)


def door_open():
    t = time(0.42)
    latch = ring(t, 0.006, [(620, 0.6), (1510, 0.45), (2870, 0.2)], 0.012) + ring(t, 0.045, [(340, 0.6), (980, 0.35)], 0.02)
    swing = noise(t, 220, 1100) * np.exp(-((t - 0.17) / 0.09) ** 2) * 0.22
    stay = ring(t, 0.31, [(210, 0.35), (720, 0.2)], 0.016)
    return latch + swing + stay


def door_shut():
    t = time(0.5)
    thud = ring(t, 0.02, [(74, 1.0), (118, 0.8), (190, 0.4)], 0.05) + noise(t, 60, 620) * np.exp(-np.maximum(t - 0.02, 0) / 0.035) * (t > 0.02) * 0.8
    latch = ring(t, 0.028, [(880, 0.3), (1940, 0.22)], 0.012) + ring(t, 0.06, [(1240, 0.16), (2650, 0.1)], 0.01)
    glass = ring(t, 0.03, [(410, 0.12), (1320, 0.06)], 0.05)
    return soft(thud * 1.2 + latch + glass) * fade(t, 0.004, 0.15)


def servo():
    t = time(0.42)
    hz = 205 * np.clip(t / 0.06, 0.4, 1) + 30 * np.clip((t - 0.28) / 0.1, 0, 1)
    whirr = 0.5 * np.sin(2 * np.pi * turning(hz)) + 0.35 * np.sin(2 * np.pi * turning(hz * 3.02)) + 0.3 * pulses(turning(hz * 0.5), 4.0)
    return (whirr + noise(t, 900, 3600) * 0.2) * fade(t, 0.02, 0.1) + ring(t, 0.36, [(260, 0.8), (930, 0.45)], 0.016)


def top_motor():
    t = time(3.7)
    load = 1 + 0.14 * np.sin(2 * np.pi * t / 3.7) - 0.1 * np.exp(-((t - 1.9) / 0.25) ** 2)
    whine = pump(t, 58, 74, 0.35) * 0.55 + 0.25 * np.sin(2 * np.pi * turning(142 * load)) + 0.18 * np.sin(2 * np.pi * turning(431 * load))
    cloth = noise(t, 260, 1500) * (np.exp(-((t - 1.2) / 0.3) ** 2) + np.exp(-((t - 2.5) / 0.35) ** 2)) * 0.22
    clicks = ring(t, 0.02, [(420, 0.7), (1270, 0.4)], 0.016) + ring(t, 0.8, [(300, 0.4), (840, 0.25)], 0.02) + ring(t, 3.3, [(150, 0.9), (380, 0.55), (1050, 0.3)], 0.03)
    return (whine + noise(t, 500, 2400) * 0.1) * np.clip(np.minimum(t / 0.1, (3.45 - t) / 0.25), 0, 1) + cloth + clicks


def looped(wave, over):
    """``wave`` with its last ``over`` seconds faded into its first, so it can go round and round."""
    n = int(over * RATE)
    k = np.linspace(0, 1, n)
    out = wave[:-n].copy()
    out[:n] = out[:n] * np.sqrt(k) + wave[-n:] * np.sqrt(1 - k)
    return out


def tire_screech():
    """Four tires, none of them quite in tune: each sticks and slips a thousand times a second, and never at quite the same rate."""
    t = time(3.4)
    out = np.zeros(len(t))
    for hz, loud in ((905, 1.0), (1012, 0.8), (1187, 0.55), (790, 0.45)):
        drift = noise(t, 0.4, 5) * 0.045 + noise(t, 12, 45) * 0.014
        turns = turning(hz * (1 + drift))
        howl = np.sin(2 * np.pi * turns) + 0.5 * np.sin(4 * np.pi * turns + 0.6) + 0.28 * np.sin(6 * np.pi * turns + 1.9) + 0.12 * np.sin(8 * np.pi * turns)
        out += loud * howl * (0.62 + 0.38 * noise(t, 0.5, 9)) * (0.85 + 0.15 * noise(t, 40, 130))
    scrub = noise(t, 350, 2600) * 0.9 + noise(t, 90, 420) * 0.6
    return looped(soft(out / np.abs(out).max() * 1.5 + scrub * 0.32, 1.1), 0.4)


LOUD = {"tire_screech": 0.6, "gear_shift": 0.7, "gear_grind": 0.75, "stall": 0.85, "over_rev": 0.8, "air_up": 0.5, "air_out": 0.6, "pump_up": 0.6, "hop": 0.85,
        "door_open": 0.6, "door_shut": 0.75, "servo": 0.45, "top_motor": 0.5}


def save(name, wave, loud):
    wave = wave / np.abs(wave).max() * loud
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "f32le", "-ar", str(RATE), "-ac", "1", "-i", "-", "-map_metadata", "-1", "-fflags", "+bitexact",
                    "-flags:a", "+bitexact", "-c:a", "libvorbis", "-q:a", "4", OUT + name + ".ogg"], input=wave.astype("<f4").tobytes(), check=True)
    print("%-12s %.2f s  %.3f rms" % (name, len(wave) / RATE, np.sqrt((wave ** 2).mean())))


if __name__ == "__main__":
    for name in sys.argv[1:] or LOUD:
        save(name, globals()[name](), LOUD[name])
