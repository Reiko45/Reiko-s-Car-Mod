"""Makes the sounds of building speaker boxes: a jigsaw, glue, a drill, a port being cut and blown over, and air getting out. Out of nothing but sums. Needs numpy and ffmpeg.

    python3 tools/sounds/speaker.py [names...]
"""
import json
import os
import sys

import numpy as np

import driving
from driving import fade, noise, ring, soft, time, turning
from service import looped
from wheels import around


def speaker_saw():
    """A jigsaw going round a hole: a motor, and teeth that go up and down through the board. It loops."""
    t = around(2.0)
    teeth = looped(2.0, [(0, 0), (500, 0.2), (1500, 0.8), (3200, 1.0), (6500, 0.6), (12000, 0)], 101)
    board = looped(2.0, [(0, 0), (110, 0.6), (300, 1.0), (800, 0.4), (1500, 0)], 102)
    beat = 0.5 + 0.5 * np.sin(2 * np.pi * 46 * t)
    motor = sum(a * np.sin(2 * np.pi * hz * t + 0.8 * np.sin(2 * np.pi * 46 * t)) for hz, a in [(92, 0.2), (184, 0.16), (368, 0.1), (736, 0.07), (1104, 0.04)])
    return soft(teeth * 0.3 * beat ** 1.5 + board * 0.3 * beat + motor * 0.8)


def speaker_glue():
    """Glue out of a nozzle: it's thick, and there's air in it. It loops."""
    t = around(2.0)
    slide = looped(2.0, [(0, 0), (150, 0.8), (420, 1.0), (1100, 0.4), (2600, 0.1), (5000, 0)], 103)
    out = slide * 0.3 * (0.7 + 0.3 * np.sin(2 * np.pi * 3 * t))
    rng = np.random.default_rng(104)
    for at in np.sort(rng.uniform(0, 2.0, 26)):  # (bubbles)
        s = np.mod(t - at, 2.0)
        hz = rng.uniform(260, 700)
        out += rng.uniform(0.15, 0.5) * np.sin(2 * np.pi * (hz * s + hz * 3.0 * s * s)) * np.exp(-s / rng.uniform(0.01, 0.03))
    return soft(out)


def speaker_drill():
    """A cordless drill with a screw on the end of it, going in. It loops."""
    t = around(1.0)
    whine = sum(a * np.sin(2 * np.pi * hz * t + 0.5 * np.sin(2 * np.pi * 34 * t)) for hz, a in [(410, 0.3), (820, 0.22), (1230, 0.13), (2460, 0.08), (3280, 0.04)])
    gears = looped(1.0, [(0, 0), (700, 0.3), (2100, 1.0), (4800, 0.5), (9000, 0)], 105)
    bite = looped(1.0, [(0, 0), (180, 0.7), (520, 1.0), (1200, 0.2), (2400, 0)], 106)
    return soft(whine * 0.9 + gears * 0.13 * (0.6 + 0.4 * np.sin(2 * np.pi * 34 * t)) + bite * 0.2)


def speaker_flush():
    """A screw's head comes up against the board."""
    t = time(0.22)
    return soft(0.8 * np.sin(2 * np.pi * turning(330 - 190 * np.clip(t / 0.04, 0, 1))) * np.exp(-t / 0.03) + 0.4 * noise(t, 700, 4200) * np.exp(-t / 0.01))


def speaker_strip():
    """One turn too many: the board gives up, and the driver jumps about in what's left of the screw."""
    t = time(0.5)
    out = 0.9 * noise(t, 350, 3800) * np.exp(-t / 0.04) + ring(t, 0.02, [(620, 0.3), (1340, 0.2)], 0.05)
    for at in (0.12, 0.19, 0.25, 0.32):
        s = np.maximum(t - at, 0)
        out = out + (t >= at) * 0.55 * noise(t, 1500, 7500) * np.exp(-s / 0.012)
    return soft(out)


def speaker_trim():
    """A fine saw going round the end of a plastic pipe, which rings a bit. It loops."""
    t = around(2.0)
    rasp = looped(2.0, [(0, 0), (900, 0.3), (2600, 1.0), (5200, 0.7), (11000, 0)], 107)
    pipe = looped(2.0, [(0, 0), (240, 0.2), (420, 1.0), (600, 0.3), (840, 0.7), (1100, 0.1), (3000, 0)], 108)
    stroke = np.abs(np.sin(2 * np.pi * 2.5 * t)) ** 0.7
    return soft((rasp * 0.3 + pipe * 0.34) * (0.12 + 0.88 * stroke))


def speaker_tone():
    """A port that's being blown over, like the neck of a jug: a hollow note, and breath. It loops, and it's played faster or slower to be higher or lower."""
    t = around(2.0)
    note = np.sin(2 * np.pi * 110 * t) + 0.32 * np.sin(2 * np.pi * 220 * t) + 0.16 * np.sin(2 * np.pi * 330 * t) + 0.05 * np.sin(2 * np.pi * 550 * t)
    breath = looped(2.0, [(0, 0), (90, 0.4), (110, 1.0), (140, 0.3), (400, 0.12), (1200, 0.08), (3000, 0)], 109)
    return soft(note * 0.55 + breath * 0.14)


def speaker_hiss():
    """Air getting out through a crack. It loops."""
    t = around(2.0)
    air = looped(2.0, [(0, 0), (1200, 0.2), (3000, 0.8), (5200, 1.0), (8000, 0.7), (14000, 0.1), (16000, 0)], 110)
    whistle = 0.12 * np.sin(2 * np.pi * 2900 * t + 5.0 * np.sin(2 * np.pi * 4 * t))
    return soft(air * 0.34 * (0.85 + 0.15 * np.sin(2 * np.pi * 5 * t)) + whistle)


def speaker_stop():
    """A thumbful of sealer goes on, and that's the end of that."""
    t = time(0.28)
    return soft(0.6 * noise(t, 200, 1500) * fade(t, 0.02, 0.12) + 0.6 * np.sin(2 * np.pi * turning(240 - 120 * np.clip(t / 0.08, 0, 1))) * np.exp(-t / 0.05))


# how loud, how far it carries in blocks, what the subtitles say
SOUNDS = {
    "speaker_saw": (0.45, "speaker.saw", 16, "Jigsaw buzzes"),
    "speaker_glue": (0.4, "speaker.glue", 16, "Glue squeezes out"),
    "speaker_drill": (0.4, "speaker.drill", 16, "Drill whirs"),
    "speaker_flush": (0.5, "speaker.flush", 16, "Screw goes home"),
    "speaker_strip": (0.55, "speaker.strip", 16, "Screw strips"),
    "speaker_trim": (0.4, "speaker.trim", 16, "Port is trimmed"),
    "speaker_tone": (0.45, "speaker.tone", 16, "Port hums"),
    "speaker_hiss": (0.35, "speaker.hiss", 16, "Air leaks"),
    "speaker_stop": (0.5, "speaker.stop", 16, "Leak is sealed"),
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
