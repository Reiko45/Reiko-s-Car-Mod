"""The upholstery roll's pictures, one for each pattern: a cardboard core, then in layers the game tints, the cloth's main color, its insert
and its thread. python3 tools/custom/rolls.py"""
import json
import os
import sys

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "../models"))

from covers import STITCHES, stitched  # noqa: E402

ASSETS = os.path.join(HERE, "../../src/main/resources/assets/reikocars")
N = 32


def layers(kind):
    """(core, main, insert, thread), each N x N x 4."""
    out = np.zeros((4, N, N, 4))
    core, main, insert, thread = out

    def put(layer, x, y, k):
        layer[y, x] = (*[np.clip(255 * k, 0, 255)] * 3, 255)
    # The roll across the top, its near end on the left, and a length hanging off it.
    for y in range(3, 15):
        t = (y - 3) / 11
        k = 0.62 + 0.42 * np.sin(np.pi * min(1.0, 0.18 + t * 0.95)) - (0.12 if y == 14 else 0)
        for x in range(6, 30):
            put(main, x, y, k * (0.86 if x == 29 else 1.0))
    for y in range(3, 15):
        for x in range(1, 12):
            r = np.hypot((x - 6) / 5.0, (y - 8.5) / 5.8)
            if r <= 1.0:
                d = r * 5.4
                if d < 1.6:
                    core[y, x] = (0, 0, 0, 0)
                    c = (70, 46, 28) if d < 0.9 else (196, 158, 104)
                    core[y, x] = (*c, 255)
                    main[y, x] = 0
                else:
                    put(main, x, y, 0.5 if int(d) % 2 else 0.78)
    x0, x1, y0, y1 = 9, 29, 14, 30
    for y in range(y0, y1):
        for x in range(x0, x1):
            edge = min(x - x0, x1 - 1 - x, y1 - 1 - y)
            put(main, x, y, (0.7 if y == y0 else 0.94) * (0.84 if edge == 0 else 1.0))
    a, b = np.meshgrid(np.arange(x0 + 2, x1 - 2) - 19, np.arange(0, y1 - 2 - y0 - 1))
    k, t, m = stitched(kind, a * (1 if kind != "buttons" else 1), b)
    for j in range(a.shape[0]):
        for i in range(a.shape[1]):
            x, y = x0 + 2 + i, y0 + 1 + j
            if m[j, i] > 0.5:
                put(main, x, y, 0.98 * k[j, i])
                continue
            main[y, x] = 0
            put(insert, x, y, 0.96 * k[j, i] * (0.8 if j == 0 else 1.0))
            if t[j, i] > 0.5:
                put(thread, x, y, 1.0)
    return out


if __name__ == "__main__":
    folder = os.path.join(ASSETS, "textures/item/upholstery")
    os.makedirs(folder, exist_ok=True)
    models = os.path.join(ASSETS, "models/item")
    overrides = []
    names = ("core", "main", "insert", "thread")
    for n, kind in enumerate(STITCHES):
        for name, im in zip(names, layers(kind)):
            if name == "core" and n:
                continue
            Image.fromarray(im.astype(np.uint8)).save(os.path.join(folder, name + ("" if name == "core" else "_" + kind) + ".png"), optimize=True)
        json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/upholstery/core",
                                                                     **{"layer%d" % (i + 1): "reikocars:item/upholstery/%s_%s" % (names[i + 1], kind) for i in range(3)}}},
                  open(os.path.join(models, "upholstery_%s.json" % kind), "w"), indent=2)
        overrides.append({"predicate": {"reikocars:stitch": n / 8}, "model": "reikocars:item/upholstery_" + kind})
    json.dump({"parent": "reikocars:item/upholstery_plain", "overrides": overrides}, open(os.path.join(models, "upholstery.json"), "w"), indent=2)
    if len(sys.argv) > 1:  # a look at them
        sheet = Image.new("RGBA", (N * 8 * 4 + 40, N * 8), (120, 124, 130, 255))
        tints = ((0x2A2B2F, 0x2A2B2F, 0xD8322E), (0x7A1F22, 0xD8C49A, 0xE8D8A8), (0xC9A46A, 0x5A3A22, 0xF0E0C0), (0x2F5D8C, 0xE8E8EA, 0x20242C)) * 2
        for n, (kind, tint) in enumerate(zip(STITCHES, tints)):
            im = Image.new("RGBA", (N, N))
            for layer, c in zip(layers(kind), (0xFFFFFF, *tint)):
                rgb = np.array([c >> 16 & 255, c >> 8 & 255, c & 255, 255]) / 255
                im = Image.alpha_composite(im, Image.fromarray((layer * rgb).astype(np.uint8)))
            im = im.resize((N * 4, N * 4), 0)
            sheet.alpha_composite(im, (n % 4 * (N * 4 + 10), n // 4 * N * 4))
        sheet.save(sys.argv[1])
