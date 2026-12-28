"""What things are made of: each material paints one face (a kit.Face), and most take a few options and return a painter.
Colours are 0-255. Shading by the world's light is Minecraft's; what's here is the material's own look."""
import numpy as np
from PIL import Image, ImageDraw, ImageFont

from kit import S, grain, noise, smooth


def mat(fn, **kw):
    for k, v in kw.items():
        setattr(fn, k, v)
    return fn


def rgb(hexcode):
    return np.array([hexcode >> 16 & 255, hexcode >> 8 & 255, hexcode & 255], float)


def col(c):
    return rgb(c) if isinstance(c, int) else np.array(c, float)


def edge(F, rgba, hi=1.1, lo=0.84, t=0.5):
    """Catches the light along the top and left edges, and shades the bottom and right ones."""
    if F.w < 1.4 or F.h < 1.4:
        return
    c = rgba[..., :3]
    c[(F.b < t) | (F.a < t)] *= hi
    c[(F.b > F.h - t) | (F.a > F.w - t)] *= lo


# ---------------------------------------------------------------- paint

def _paint(F, rgba, base, gloss=1.0):
    up = F.n[1]
    k = np.ones(F.x.shape)
    if up > 0.6:
        k *= 1.0 + 0.025 * (noise(F.P, 9, 3) - 0.5) * gloss  # sky, a little uneven
    elif up > -0.5:
        # the sky in the upper half of a side, the ground in the lower: a soft step at the waist
        y = F.y
        k *= 0.97 + gloss * (0.05 * smooth(6.0, 14.0, y) - 0.07 * smooth(5.5, 1.5, y))
        k *= 1 + 0.02 * gloss * (noise(F.P, 7, 5) - 0.5)
    else:
        k *= 0.8
    k *= 1 + 0.012 * (grain(F.P, 11) - 0.5)
    rgba[..., :3] = base * k[..., None]


def paint(F, rgba):
    """The bodywork that's dyed: light grey, tinted by the game."""
    _paint(F, rgba, np.array([236, 236, 238.0]))


paint.decorated = True


def paint_edged(F, rgba):
    _paint(F, rgba, np.array([236, 236, 238.0]))
    edge(F, rgba, 1.05, 0.88)


paint_edged.decorated = True


def dark_paint(F, rgba):
    _paint(F, rgba, np.array([190, 190, 193.0]))


dark_paint.decorated = True


def coat(c, gloss=1.0, edged=False):
    """Paint of a fixed colour (in the trim, which isn't dyed)."""
    c = col(c)

    def f(F, rgba):
        _paint(F, rgba, c, gloss)
        if edged:
            edge(F, rgba, 1.08, 0.86)
    return f


# ---------------------------------------------------------------- plain stuff

def flat(c, rough=0.05, edged=True, hi=1.14, lo=0.82, size=None, seed=1):
    """A plain solid: plastic, rubber, cloth, by how rough it is."""
    c = col(c)

    def f(F, rgba):
        k = 1 + rough * 2 * (grain(F.P, seed, size) - 0.5)
        rgba[..., :3] = c * k[..., None]
        if edged:
            edge(F, rgba, hi, lo)
    return f


black = flat((34, 35, 38), 0.05)
plastic = flat((46, 47, 51), 0.05)
soft = flat((58, 59, 64), 0.04)
rubber = flat((27, 27, 29), 0.07)
dark = flat((20, 20, 22), 0.05, edged=False)
void = flat((9, 9, 10), 0.0, edged=False)
steel = flat((122, 125, 131), 0.05)
iron = flat((74, 76, 81), 0.08)
frame = flat((44, 45, 49), 0.08)
gold = flat((214, 170, 70), 0.05)


def brushed(c=(168, 171, 177), k=0.09, along="a", edged=True):
    """Brushed metal: fine streaks."""
    c = col(c)

    def f(F, rgba):
        line = F.b if along == "a" else F.a
        n = np.floor(line * S)
        h = np.modf(np.sin(n * 12.9898 + 4.1) * 43758.5453)[0]
        rgba[..., :3] = c * (1 + k * (np.abs(h) - 0.5) + 0.03 * (grain(F.P, 2) - 0.5))[..., None]
        if edged:
            edge(F, rgba, 1.12, 0.8)
    return f


alu = brushed()


def chrome(F, rgba):
    """Bright trim: the sky, a dark horizon and the ground, by which way it faces."""
    if F.n[1] > 0.6:
        v = 236 - 16 * smooth(0, max(F.h, 0.6), F.b)
    elif F.n[1] < -0.6:
        v = np.full(F.x.shape, 96.0)
    else:
        t = F.b / max(F.h, 1e-3)
        v = np.interp(t, [0, 0.28, 0.46, 0.56, 0.72, 1.0], [246, 226, 178, 118, 168, 206])
        v = v + 10 * np.sin(F.a * 0.9)
    v = v * (1 + 0.04 * (grain(F.P, 4) - 0.5))
    rgba[..., :3] = v[..., None] * np.array([0.985, 1.0, 1.02])


def tread_plate(c=(150, 153, 159)):
    """Diamond plate."""
    c = col(c)

    def f(F, rgba):
        i, j = np.floor(F.a * S).astype(int), np.floor(F.b * S).astype(int)
        m = ((i + j * 2) % 8 == 0) | ((i + j * 2) % 8 == 1) & (j % 2 == 0)
        m2 = ((i - j * 2) % 8 == 4)
        k = np.where(m, 1.2, np.where(m2, 1.12, 0.94)) * (1 + 0.05 * (grain(F.P, 8) - 0.5))
        rgba[..., :3] = c * k[..., None]
        edge(F, rgba, 1.1, 0.8)
    return f


def leather(c, seam=None, piping=None):
    c = col(c)

    def f(F, rgba):
        k = 1 + 0.10 * (noise(F.P, 1.6, 9) - 0.5) + 0.05 * (grain(F.P, 5) - 0.5)
        rgba[..., :3] = c * k[..., None]
        edge(F, rgba, 1.16, 0.78)
        if seam and F.w > seam * 1.5 and F.h > 2:
            g = (F.a - F.w / 2) % seam
            rgba[..., :3][(g < 0.5) & (F.b > 0.5) & (F.b < F.h - 0.5)] *= 0.72
            rgba[..., :3][(g >= 0.5) & (g < 1.0) & (F.b > 0.5) & (F.b < F.h - 0.5)] *= 1.12
        if piping is not None and F.w > 3 and F.h > 3:
            m = (np.minimum(np.minimum(F.a, F.w - F.a), np.minimum(F.b, F.h - F.b)) - 0.75)
            rgba[..., :3][np.abs(m) < 0.25] = col(piping)
    return f


def cloth(c, c2=None, size=1.0):
    c = col(c)
    c2 = c * 0.86 if c2 is None else col(c2)

    def f(F, rgba):
        i = (np.floor(F.a / size) + np.floor(F.b / size)).astype(int) % 2
        k = 1 + 0.08 * (grain(F.P, 6) - 0.5)
        rgba[..., :3] = np.where(i[..., None] == 0, c, c2) * k[..., None]
        edge(F, rgba, 1.12, 0.8)
    return f


carpet = flat((40, 41, 46), 0.18, edged=False)


def wood(c=(120, 82, 48)):
    c = col(c)

    def f(F, rgba):
        long = F.a if F.w >= F.h else F.b
        across = F.b if F.w >= F.h else F.a
        n = noise(np.stack([across * 3.2, long * 0.35, F.P.sum(-1) * 0.02], -1), 1.0, 21)
        rgba[..., :3] = c * (0.8 + 0.42 * n)[..., None]
        edge(F, rgba, 1.1, 0.8)
    return f


def planks(c=(150, 112, 70), size=3.0, axis="a"):
    c = col(c)

    def f(F, rgba):
        t = F.a if axis == "a" else F.b
        long = F.b if axis == "a" else F.a
        i = np.floor(t / size)
        n = noise(np.stack([t * 3, long * 0.4 + i * 13.7, i * 7.1], -1), 1.0, 31)
        k = 0.82 + 0.3 * n + 0.1 * (np.modf(np.abs(np.sin(i * 7.77)) * 971.3)[0] - 0.5)
        k = np.where(t % size < 0.5, k * 0.6, k)
        rgba[..., :3] = c * k[..., None]
    return f


# ---------------------------------------------------------------- glass and lamps

def glass(tint=(104, 128, 146), alpha=88, seal=0.75, band=0.0, streak=True, seal_color=(16, 17, 19)):
    """See-through, with a dark seal round it, a sheen, and (for a windscreen) a shaded band along its top."""
    tint = col(tint)

    def f(F, rgba):
        a = np.full(F.x.shape, float(alpha))
        c = np.broadcast_to(tint, F.x.shape + (3,)).copy()
        if streak and F.w > 3 and F.h > 3:
            t = (F.a * 0.72 + F.b) / (F.h + F.w * 0.72)
            for at, wide, more in ((0.30, 0.05, 30), (0.39, 0.018, 24), (0.72, 0.03, 18)):
                m = np.abs(t - at) < wide
                a[m] += more
                c[m] = c[m] * 0.6 + 255 * 0.4
        if band:
            m = F.b < band
            a[m] = 190
            c[m] = (22, 30, 38)
        rgba[..., :3] = c
        rgba[..., 3] = a
        if seal:
            shape = getattr(F.cube, "shape", None)
            if shape is not None:
                ok = shape(F)
                rim = np.zeros_like(ok)
                k = max(1, int(round(seal * S)))
                pad = np.pad(ok, k)
                for dx in range(-k, k + 1):
                    for dy in range(-k, k + 1):
                        if abs(dx) + abs(dy) <= k:
                            rim |= ~pad[k + dy:pad.shape[0] - k + dy, k + dx:pad.shape[1] - k + dx]
                m = ok & rim
            else:
                m = np.minimum(np.minimum(F.a, F.w - F.a), np.minimum(F.b, F.h - F.b)) < seal
            rgba[m, :3] = seal_color
            rgba[m, 3] = 255
    return f


def lens(c=(236, 242, 248), ribs=0.0, core=None, rim=True):
    """A lamp's lens: bright in the middle."""
    c = col(c)

    def f(F, rgba):
        d = np.hypot((F.a - F.w / 2) / max(F.w / 2, 0.5), (F.b - F.h / 2) / max(F.h / 2, 0.5))
        k = 1.06 - 0.22 * smooth(0.2, 1.2, d)
        if ribs:
            k = k * np.where(np.floor(F.a * S / max(1, round(ribs * S))).astype(int) % 2 == 0, 1.0, 0.86)
        rgba[..., :3] = c * k[..., None]
        if core is not None:
            rgba[..., :3][d < 0.5] = col(core)
        if rim and F.w > 1.6 and F.h > 1.6:
            m = np.minimum(np.minimum(F.a, F.w - F.a), np.minimum(F.b, F.h - F.b)) < 0.5
            rgba[..., :3][m] *= 0.62
    return f


headlight = lens((238, 243, 250))
warm = lens((255, 240, 205))
amber = lens((247, 158, 28), ribs=0.5)
amber_plain = lens((247, 158, 28), rim=False)


def red(F, rgba):
    lens((206, 26, 26), ribs=0.0)(F, rgba)
    i = (np.floor(F.a * S) + np.floor(F.b * S)).astype(int) % 2
    rgba[..., :3] *= np.where(i == 0, 1.08, 0.94)[..., None]


reverse = lens((232, 236, 240), ribs=0.5)
glow_red = flat((236, 34, 34), 0.03, edged=False)
glow_white = flat((250, 252, 255), 0.0, edged=False)
glow_amber = flat((255, 176, 40), 0.0, edged=False)


def mesh(c=(24, 25, 28), c2=(70, 72, 78), size=1.0, cut=False):
    """Honeycomb grille."""
    c, c2 = col(c), col(c2)

    def f(F, rgba):
        i = np.floor(F.a / (size / 2)).astype(int)
        j = np.floor(F.b / (size / 2)).astype(int)
        hole = (i + (j // 2) % 2 * 1) % 2 == 0
        hole &= j % 2 == 0
        rgba[..., :3] = np.where(hole[..., None], c, c2)
        if cut:
            rgba[..., 3] = np.where(hole, 0, 255)
    return f


def slats(c=(180, 183, 190), gap=(14, 14, 16), size=1.5, thick=0.5, vertical=False):
    c, gap = col(c), col(gap)

    def f(F, rgba):
        t = (F.a if vertical else F.b) % size
        rgba[..., :3] = np.where((t < thick)[..., None], c, gap)
    return f


# ---------------------------------------------------------------- drawing on things

class Sheet:
    """A drawing in the model's own space, laid on whatever faces its way: `axes` picks the two directions it's drawn in
    ("zy" for the sides, "xy" for front and back, "xz" for tops), and `ox`, `oy` where its middle is. Draw on `.d` in
    pixels through `.p`; what's left clear shows what's under it."""

    RES = 8

    def __init__(self, axes, a0, b0, a1, b1, facing=0.35, sides=None, near=None):
        self.axes, self.a0, self.b0, self.a1, self.b1 = axes, a0, b0, a1, b1
        self.im = Image.new("RGBA", (int((a1 - a0) * self.RES), int((b1 - b0) * self.RES)), (0, 0, 0, 0))
        self.d = ImageDraw.Draw(self.im)
        self.facing, self.sides, self.near = facing, sides, near

    def p(self, a, b):
        return ((a - self.a0) * self.RES, (self.b1 - b) * self.RES)

    def line(self, pts, color, width=0.5):
        q = [self.p(*t) for t in pts]
        self.d.line(q, fill=tuple(color) + ((255,) if len(color) == 3 else ()), width=max(1, int(round(width * self.RES))), joint="curve")

    def poly(self, pts, color):
        self.d.polygon([self.p(*t) for t in pts], fill=tuple(color) + ((255,) if len(color) == 3 else ()))

    def rect(self, a0, b0, a1, b1, color):
        x0, y0 = self.p(min(a0, a1), max(b0, b1))
        x1, y1 = self.p(max(a0, a1), min(b0, b1))
        self.d.rectangle([x0, y0, x1 - 1, y1 - 1], fill=tuple(color) + ((255,) if len(color) == 3 else ()))

    def disc(self, a, b, r, color):
        x, y = self.p(a, b)
        r *= self.RES
        self.d.ellipse([x - r, y - r, x + r, y + r], fill=tuple(color) + ((255,) if len(color) == 3 else ()))

    def text(self, a, b, s, color, size=1.0, bold=False):
        """Pixel lettering, `size` pixels to a font dot, its middle at (a, b)."""
        w = text_width(s, bold) * size
        x = a - w / 2
        top = b + 3.5 * size
        for ch in s:
            rows = FONT.get(ch, FONT[" "])
            for j, row in enumerate(rows):
                for i, bit in enumerate(row):
                    if bit == "#":
                        self.rect(x + i * size, top - (j + 1) * size, x + (i + 1 + (0.5 if bold else 0)) * size, top - j * size, color)
            x += (len(rows[0]) + 1 + (0.5 if bold else 0)) * size

    def __call__(self, F, rgba):
        ax = {"x": 0, "y": 1, "z": 2}
        i, j = ax[self.axes[0]], ax[self.axes[1]]
        k = 3 - i - j
        side = np.sign(F.n[k])
        if abs(F.n[k]) < self.facing or (self.sides is not None and side != self.sides):
            return
        a = F.P[..., i].copy()
        # read the right way round from whichever side it's on
        flip = getattr(self, "read", False) and ((self.axes == "zy" and side < 0) or (self.axes == "xy" and side < 0))
        if self.axes == "zy" and side > 0 and getattr(self, "read", False):
            flip = True
        if self.axes == "zy" and side < 0 and getattr(self, "read", False):
            flip = False
        if flip:
            a = 2 * getattr(self, "about", 0.0) - a
        b = F.P[..., j]
        if self.near is not None:
            ok = (F.P[..., k] * side >= self.near[0]) & (F.P[..., k] * side <= self.near[1])
        else:
            ok = np.ones(a.shape, bool)
        x = np.floor((a - self.a0) * self.RES).astype(int)
        y = np.floor((self.b1 - b) * self.RES).astype(int)
        W, H = self.im.size
        ok &= (x >= 0) & (y >= 0) & (x < W) & (y < H)
        if not ok.any():
            return
        if not hasattr(self, "arr") or self.arr is None:
            self.arr = np.array(self.im, float)
        t = self.arr[np.clip(y, 0, H - 1), np.clip(x, 0, W - 1)]
        al = np.where(ok, t[..., 3] / 255, 0)[..., None]
        rgba[..., :3] = rgba[..., :3] * (1 - al) + t[..., :3] * al


class Shade(Sheet):
    """The same, but what's drawn darkens or lightens what's there: grey 128 leaves it alone, 0 is black, 255 double."""

    def seam(self, pts, width=0.5, dark=58, light=138):
        """A gap between panels: dark, with a lit edge just behind and below it."""
        self.line([(a + 0.5, b - 0.12) for a, b in pts], (light,) * 3, width)
        self.line(pts, (dark,) * 3, width)

    def __call__(self, F, rgba):
        t = np.full(rgba.shape, 128.0)
        t[..., 3] = 255
        Sheet.__call__(self, F, t)
        rgba[..., :3] *= t[..., :3] / 128


FONT_ROWS = {
    "A": ".###.|#...#|#...#|#####|#...#|#...#|#...#", "B": "####.|#...#|#...#|####.|#...#|#...#|####.", "C": ".####|#....|#....|#....|#....|#....|.####",
    "D": "####.|#...#|#...#|#...#|#...#|#...#|####.", "E": "#####|#....|#....|####.|#....|#....|#####", "F": "#####|#....|#....|####.|#....|#....|#....",
    "G": ".####|#....|#....|#..##|#...#|#...#|.####", "H": "#...#|#...#|#...#|#####|#...#|#...#|#...#", "I": "###|.#.|.#.|.#.|.#.|.#.|###",
    "J": "..###|...#.|...#.|...#.|...#.|#..#.|.##..", "K": "#...#|#..#.|#.#..|##...|#.#..|#..#.|#...#", "L": "#....|#....|#....|#....|#....|#....|#####",
    "M": "#...#|##.##|#.#.#|#.#.#|#...#|#...#|#...#", "N": "#...#|##..#|#.#.#|#.#.#|#..##|#...#|#...#", "O": ".###.|#...#|#...#|#...#|#...#|#...#|.###.",
    "P": "####.|#...#|#...#|####.|#....|#....|#....", "Q": ".###.|#...#|#...#|#...#|#.#.#|#..#.|.##.#", "R": "####.|#...#|#...#|####.|#.#..|#..#.|#...#",
    "S": ".####|#....|#....|.###.|....#|....#|####.", "T": "#####|..#..|..#..|..#..|..#..|..#..|..#..", "U": "#...#|#...#|#...#|#...#|#...#|#...#|.###.",
    "V": "#...#|#...#|#...#|#...#|#...#|.#.#.|..#..", "W": "#...#|#...#|#...#|#.#.#|#.#.#|##.##|#...#", "X": "#...#|#...#|.#.#.|..#..|.#.#.|#...#|#...#",
    "Y": "#...#|#...#|.#.#.|..#..|..#..|..#..|..#..", "Z": "#####|....#|...#.|..#..|.#...|#....|#####", "0": ".###.|#...#|#..##|#.#.#|##..#|#...#|.###.",
    "1": ".#.|##.|.#.|.#.|.#.|.#.|###", "2": ".###.|#...#|....#|..##.|.#...|#....|#####", "3": "####.|....#|....#|.###.|....#|....#|####.",
    "4": "#..#.|#..#.|#..#.|#####|...#.|...#.|...#.", "5": "#####|#....|####.|....#|....#|#...#|.###.", "6": ".###.|#....|#....|####.|#...#|#...#|.###.",
    "7": "#####|....#|...#.|..#..|..#..|..#..|..#..", "8": ".###.|#...#|#...#|.###.|#...#|#...#|.###.", "9": ".###.|#...#|#...#|.####|....#|....#|.###.",
    " ": "...|...|...|...|...|...|...", "-": "...|...|...|###|...|...|...", ".": ".|.|.|.|.|.|#", "$": "..#..|.####|#.#..|.###.|..#.#|####.|..#..",
    "/": "....#|....#|...#.|..#..|.#...|#....|#....", "&": ".##..|#..#.|#.#..|.#...|#.#.#|#..#.|.##.#", "'": "#|#|.|.|.|.|.", ":": ".|.|#|.|#|.|.", "!": "#|#|#|#|#|.|#",
    "+": ".....|..#..|..#..|#####|..#..|..#..|.....",
}
FONT = {k: v.split("|") for k, v in FONT_ROWS.items()}


def text_width(s, bold=False):
    return sum(len(FONT.get(c, FONT[" "])[0]) + 1 + (0.5 if bold else 0) for c in s) - 1


def label(s, fg, bg, size=None, under=None, bold=False):
    """A face with lettering across it, on `bg` (None: over what's there already)."""
    fg = col(fg)

    def f(F, rgba):
        if under is not None:
            under(F, rgba)
        elif bg is not None:
            rgba[..., :3] = col(bg)
        w = text_width(s, bold)
        k = size or min((F.w - 1) / w, (F.h - 1) / 7)
        x0, y0 = F.w / 2 - w * k / 2, F.h / 2 - 3.5 * k
        x = x0
        for ch in s:
            rows = FONT.get(ch, FONT[" "])
            for j, row in enumerate(rows):
                for i, bit in enumerate(row):
                    if bit == "#":
                        m = (F.a >= x + i * k - 1e-6) & (F.a < x + (i + 1 + (0.5 if bold else 0)) * k - 1e-6) & (F.b >= y0 + j * k - 1e-6) & (F.b < y0 + (j + 1) * k - 1e-6)
                        rgba[m, :3] = fg
            x += (len(rows[0]) + 1 + (0.5 if bold else 0)) * k
    return f


def letters(s, fg):
    """Small lettering, a whole number of texels to each dot so that it's sharp, along whichever way the face is longer."""
    fg = col(fg)
    w = text_width(s)

    def f(F, rgba):
        nv, nu = rgba.shape[:2]
        turn = nv > nu * 1.3
        L, H = (nv, nu) if turn else (nu, nv)
        k = min((L - 1) // w, (H - 1) // 7)
        if k < 1:
            return
        x, y0 = (L - w * k) // 2, (H - 7 * k) // 2
        for ch in s:
            rows = FONT.get(ch, FONT[" "])
            for j, row in enumerate(rows):
                for i, bit in enumerate(row):
                    if bit == "#":
                        a, b = slice(x + i * k, x + (i + 1) * k), slice(y0 + j * k, y0 + (j + 1) * k)
                        if turn:  # read from the car's right side
                            rgba[slice(nv - a.stop, nv - a.start), b, :3] = fg
                        else:
                            rgba[b, a, :3] = fg
            x += (len(rows[0]) + 1) * k
    return f


def plate(F, rgba):
    """A number plate's blank: the game writes the number."""
    rgba[..., :3] = (236, 236, 228)
    if F.w > 2 and F.h > 1.5:
        m = np.minimum(np.minimum(F.a, F.w - F.a), np.minimum(F.b, F.h - F.b)) < 0.5
        rgba[m, :3] = (120, 128, 150)


def hazard(c1=(242, 196, 24), c2=(24, 24, 26), size=2.0):
    c1, c2 = col(c1), col(c2)

    def f(F, rgba):
        m = np.floor((F.a + F.b) / size).astype(int) % 2 == 0
        rgba[..., :3] = np.where(m[..., None], c1, c2) * (1 + 0.05 * (grain(F.P, 3) - 0.5))[..., None]
    return f


def reflector(c1=(206, 30, 30), c2=(236, 236, 236), size=3.0):
    c1, c2 = col(c1), col(c2)

    def f(F, rgba):
        t = F.a if F.w >= F.h else F.b
        m = np.floor(t / size).astype(int) % 2 == 0
        rgba[..., :3] = np.where(m[..., None], c1, c2)
        rgba[..., :3] *= np.where((np.floor(F.a * S) + np.floor(F.b * S)).astype(int) % 2 == 0, 1.0, 0.92)[..., None]
    return f


def on(base, *more):
    """A material with others drawn over it."""
    def f(F, rgba):
        r = base(F, rgba)
        rgba = rgba if r is None else r
        for m in more:
            r = m(F, rgba)
            rgba = rgba if r is None else r
        return rgba
    f.decorated = getattr(base, "decorated", False)
    return f


def dots(c, at, r=0.3):
    """Rivets or bolts at the given (a, b) spots (fractions of the face)."""
    c = col(c)

    def f(F, rgba):
        for u, v in at:
            m = np.maximum(np.abs(F.a - u * F.w), np.abs(F.b - v * F.h)) < r
            rgba[m, :3] = c
    return f


def decal(*sheets):
    """Only the drawings, with the rest left clear: signwriting that sits on the paint."""
    def f(F, rgba):
        t = np.zeros(rgba.shape)
        t[..., :3] = -1000.0
        for s in sheets:
            s(F, t)
        rgba[:] = t
        rgba[..., 3] = np.where(t[..., 0] > -500, 255, 0)
        rgba[..., :3] = np.clip(rgba[..., :3], 0, 255)
    return f
