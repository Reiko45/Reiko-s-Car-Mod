"""Paints the ambulance's emblem: a blue heart on its white roof, side and back-door plates.

The ambulance used to carry a red cross, which is a protected emblem (the Geneva Conventions,
and in the US 18 U.S.C. 706): only the Red Cross and armed forces' medical services may use it,
in games too. The Star of Life, the red crescent and the red crystal are restricted the same way,
so the mod uses its own design instead.

Writes the game texture and the copy embedded in blockbench/ambulance.bbmodel.
Run from the repository root: python3 tools/ambulance/emblem.py
"""
import base64
import io
import json

from PIL import Image

TEXTURE = "src/main/resources/assets/reikocars/textures/entity/car/ambulance.png"
BBMODEL = "blockbench/ambulance.bbmodel"

PLATE = (244, 245, 247, 255)   # the white of the decal plates
BLUE = (37, 92, 196, 255)
SHADE = (26, 66, 146, 255)     # the lower edge and tip
SHINE = (120, 160, 232, 255)   # a highlight on the left lobe

# B = blue, S = shade, H = highlight, . = plate
HEART_10 = [
    ".BBB..BBB.",
    "BHBBBBBBBB",
    "BBBBBBBBBB",
    "BBBBBBBBBB",
    "SBBBBBBBBS",
    ".SBBBBBBS.",
    "..SBBBBS..",
    "...SBBS...",
    "....SS....",
]
HEART_7 = [
    ".BB.BB.",
    "BHBBBBB",
    "BBBBBBB",
    "SBBBBBS",
    ".SBBBS.",
    "..SBS..",
    "...S...",
]
HEART_5 = [
    ".B.B.",
    "BHBBB",
    "SBBBS",
    ".SBS.",
    "..S..",
]

# (left, top, width, height) of each old cross, which is cleared to the plate first, and
# where the heart goes. The roof faces up with the front of the ambulance at the bottom of
# its patch of texture, so the roof heart is flipped to point its tip toward the back.
DECALS = [
    {"clear": (215, 161, 10, 10), "at": (215, 161), "art": HEART_10, "flip": True},   # roof
    {"clear": (366, 191, 7, 7), "at": (366, 191), "art": HEART_7, "flip": False},     # right side
    {"clear": (175, 195, 7, 7), "at": (175, 195), "art": HEART_7, "flip": False},     # left side
    {"clear": (382, 215, 4, 4), "at": (381, 215), "art": HEART_5, "flip": False},     # back doors
    {"clear": (200, 216, 4, 4), "at": (199, 216), "art": HEART_5, "flip": False},
]

COLORS = {"B": BLUE, "S": SHADE, "H": SHINE}


def paint(img):
    for decal in DECALS:
        x0, y0, w, h = decal["clear"]
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                img.putpixel((x, y), PLATE)
        rows = list(reversed(decal["art"])) if decal["flip"] else decal["art"]
        ax, ay = decal["at"]
        for dy, row in enumerate(rows):
            for dx, ch in enumerate(row):
                if ch in COLORS:
                    img.putpixel((ax + dx, ay + dy), COLORS[ch])
    return img


def main():
    img = paint(Image.open(TEXTURE).convert("RGBA"))
    img.save(TEXTURE)

    with open(BBMODEL) as f:
        model = json.load(f)
    buf = io.BytesIO()
    img.save(buf, format="PNG")
    model["textures"][0]["source"] = "data:image/png;base64," + base64.b64encode(buf.getvalue()).decode()
    with open(BBMODEL, "w") as f:
        json.dump(model, f)
    print("painted", len(DECALS), "emblems")


if __name__ == "__main__":
    main()
