"""What hangs from a custom car's mirror. Zero is where it's tied on, and all of it swings about that; what's painted takes any color."""
import math

import numpy as np

import mats as M
import parts as P
from custom_shifters import ball, skull, spun
from kit import S, grain

STRING = M.flat((196, 190, 176), 0.06, edged=False)
GOLD = M.gold


def cord(m, y, x=0.0, z=0.0, y0=0.0, mat=STRING, x0=None):
    m.rod("move", (x if x0 is None else x0, y0, z), (x, y, z), 0.09, mat, "cord", ends=False)


def fuzz(c, k=0.16):
    """Plush: every texel a bit lighter or darker than the next."""
    def f(F, rgba):
        g = grain(F.P, 7, 0.5)
        rgba[..., :3] = np.array(c) * (1 - k + 2 * k * g[..., None])
    return f


def furry_paint(F, rgba):
    fuzz((214, 214, 214), 0.11)(F, rgba)


def pips(n, ink=(250, 250, 250), under=furry_paint):
    at = {1: [(0, 0)], 2: [(-1, -1), (1, 1)], 3: [(-1, -1), (0, 0), (1, 1)], 4: [(-1, -1), (1, 1), (-1, 1), (1, -1)],
          5: [(-1, -1), (1, 1), (-1, 1), (1, -1), (0, 0)], 6: [(-1, -1), (1, 1), (-1, 1), (1, -1), (-1, 0), (1, 0)]}[n]

    def f(F, rgba):
        under(F, rgba)
        i, j = np.floor((F.a - F.w / 2) * S / 1.0 + 0.5).astype(int), np.floor((F.b - F.h / 2) * S + 0.5).astype(int)
        for x, y in at:
            rgba[(np.abs(i - x * 2) < 1) & (np.abs(j - y * 2) < 1), :3] = ink
    return f


def charm_dice(m):
    """Fuzzy ones, in whatever color you dye them."""
    for x, y, turn, z in ((-0.95, -2.9, 14, 0.1), (0.95, -3.8, -11, -0.1)):
        cord(m, y + 0.9, x, z, x0=0)
        faces = {"*": pips(4), "north": pips(5), "south": pips(3), "up": pips(1), "down": pips(6), "west": pips(2)}
        m.box("move_paint", x - 0.88, y - 0.88, z - 0.88, x + 0.88, y + 0.88, z + 0.88, faces, rot=(6, turn * 2, turn), name="die")
        # The spots are white whatever color the dice are: a second skin with only them on it.
        def clear(n):
            def f(F, rgba):
                rgba[..., 3] = 0
                k = np.zeros_like(rgba)
                k[..., 3] = 255
                pips(n, (250, 250, 250), lambda F, r: None)(F, k)
                on = k[..., 0] > 200
                rgba[on] = (250, 250, 250, 255)
            return f
        m.box("move", x - 0.93, y - 0.93, z - 0.93, x + 0.93, y + 0.93, z + 0.93, {k: clear(n) for k, n in (("east", 4), ("west", 2), ("north", 5), ("south", 3), ("up", 1), ("down", 6))},
              rot=(6, turn * 2, turn), name="spots", shades=False)


def charm_spruce(m):
    """A cardboard spruce that smells of one."""
    cord(m, -1.4)

    def tree(F, rgba):
        F_b = -F.y - 1.4  # down from its tip
        a = np.abs(F.x)
        w = np.where(F_b < 1.2, F_b * 0.9 + 0.1, np.where(F_b < 2.4, (F_b - 0.8) * 0.85 + 0.35, np.where(F_b < 3.7, (F_b - 1.9) * 0.9 + 0.5, 0.35)))
        rgba[..., :3] = (206, 206, 206)
        rgba[a > w - 0.3, :3] = (166, 166, 166)
        rgba[a > w, 3] = 0
        rgba[F_b > 4.3, 3] = 0
    m.panel("move_paint", [(-2.2, -1.4, 0), (2.2, -1.4, 0), (2.2, -5.9, 0), (-2.2, -5.9, 0)], tree, out=(0, 0, 1), along=(1, 0, 0), name="air_freshener")
    m.box("move", -0.35, -5.95, -0.07, 0.35, -5.2, 0.07, M.flat((92, 62, 38), 0.05), name="trunk")


def charm_catcher(m):
    """A hoop of willow with a web in it, and feathers."""
    cord(m, -0.8)
    m.ring("move", (0, -2.2, 0), 1.2, 1.48, 0.14, 10, M.wood((132, 92, 56)), 2, "hoop", "hoop")

    def web(F, rgba):
        a, b = F.a - F.w / 2, F.b - F.h / 2
        rr, th = np.hypot(a, b), np.arctan2(b, a)
        on = (np.abs(np.sin(th * 4)) * rr < 0.24) | (np.abs(rr - 0.62) < 0.12)
        rgba[..., :3] = (226, 220, 206)
        rgba[~on, 3] = 0
        rgba[rr < 0.26, :] = (70, 190, 200, 255)
    P.roundel(m, "move", (0, -2.2, 0), 2, 1, 1.22, web, "web")
    for x, L, c in ((-0.95, 2.0, (236, 232, 222)), (0, 2.6, (196, 70, 52)), (0.95, 2.0, (236, 232, 222))):
        y = -2.2 - math.sqrt(1.4 ** 2 - x * x)
        cord(m, y - 0.6, x, 0, y)
        m.box("move", x - 0.18, y - 0.75, -0.18, x + 0.18, y - 0.45, 0.18, M.flat((60, 178, 190), 0.03), name="bead", share="bead")

        def feather(F, rgba, c=c):
            rgba[..., :3] = np.array(c) * (0.9 + 0.14 * (np.floor(F.b * S).astype(int) % 2))[..., None]
            rgba[F.b > F.h * 0.72, :3] = (54, 46, 42)
            w = np.minimum(F.b * 1.2 + 0.12, np.minimum(0.42, (F.h - F.b) * 0.8 + 0.1))
            rgba[np.abs(F.a - F.w / 2) > w, 3] = 0
        m.panel("move", [(x - 0.45, y - 0.7, 0), (x + 0.45, y - 0.7, 0), (x + 0.45, y - 0.7 - L, 0), (x - 0.45, y - 0.7 - L, 0)], feather, out=(0, 0, 1), along=(1, 0, 0), name="feather")


def charm_disco(m):
    """A mirror ball."""
    cord(m, -1.6, mat=M.steel)
    m.box("move", -0.25, -1.75, -0.25, 0.25, -1.4, 0.25, M.chrome, name="cap")

    def tiles(F, rgba):
        i, j = np.floor(F.a * S / 2).astype(int), np.floor(F.b * S / 2).astype(int)
        g = grain(np.stack([np.floor(F.x * 2) / 2, np.floor(F.y * 2) / 2, np.floor(F.z * 2) / 2], -1), 11, 0.5)
        rgba[..., :3] = np.array((168, 178, 194)) * (0.62 + 0.76 * g[..., None])
        pink = g > 0.8
        rgba[pink, :3] = (255, 214, 246)
        rgba[(g > 0.66) & ~pink, :3] = (196, 236, 255)
    ball(m, "move", (0, -3.3, 0), 1.6, tiles, 10, name="disco_ball")


def charm_skull(m):
    cord(m, -1.5, mat=M.steel)
    skull(m, "move", (0, -3.2, 0), 1.15, eyes=(255, 170, 40))


def charm_lantern(m):
    """A little lantern that's really lit."""
    iron = M.flat((58, 62, 72), 0.06)
    for i in range(3):
        m.box("move", -0.16 if i % 2 else -0.05, -0.2 - i * 0.45 - 0.5, -0.05 if i % 2 else -0.16, 0.16 if i % 2 else 0.05, -0.2 - i * 0.45, 0.05 if i % 2 else 0.16, iron, name="chain")

    def glow(F, rgba):
        d = np.hypot((F.a - F.w / 2) / F.w, (F.b - F.h * 0.55) / F.h)
        rgba[..., :3] = np.where((d < 0.2)[..., None], (255, 250, 214), np.where((d < 0.36)[..., None], (255, 214, 110), (232, 142, 48)))
        rgba[(F.a < 0.27) | (F.a > F.w - 0.27) | (F.b < 0.27) | (F.b > F.h - 0.27), :3] = (58, 62, 72)
    m.box("move", -0.55, -2.0, -0.55, 0.55, -1.55, 0.55, iron, name="lantern")
    m.box("move", -0.8, -2.3, -0.8, 0.8, -2.0, 0.8, iron, name="lantern")
    m.box("move", -1.0, -4.3, -1.0, 1.0, -2.3, 1.0, glow, name="lantern")
    m.box("move", -0.8, -4.5, -0.8, 0.8, -4.3, 0.8, iron, name="lantern")


def charm_creeper(m):
    """Stuffed, and quite harmless."""
    cord(m, -0.9)
    green = fuzz((92, 176, 78), 0.2)

    def face(F, rgba):
        green(F, rgba)
        i, j = np.floor(F.a / F.w * 8).astype(int), np.floor(F.b / F.h * 8).astype(int)
        on = (np.isin(i, (1, 2, 5, 6)) & np.isin(j, (2, 3))) | (np.isin(i, (3, 4)) & np.isin(j, (4, 5))) | (np.isin(i, (2, 3, 4, 5)) & (j == 5)) | (np.isin(i, (2, 5)) & np.isin(j, (5, 6)))
        rgba[on, :3] = (22, 28, 22)
    m.box("move", -1.05, -3.0, -1.0, 1.05, -0.9, 1.0, {"*": green, "south": face}, name="creeper")
    m.box("move", -0.55, -4.6, -0.35, 0.55, -3.0, 0.35, green, name="creeper")
    for q in (-1, 1):
        for z in (-0.55, 0.55):
            m.box("move", q * 0.4 - 0.36, -5.1, z - 0.4, q * 0.4 + 0.36, -4.5, z + 0.4, green, name="creeper", share="foot")


def charm_bee(m):
    cord(m, -1.6)

    def fur(F, rgba):
        fuzz((236, 176, 50), 0.12)(F, rgba)
        rgba[np.floor((F.z + 1.7) / 0.62).astype(int) % 2 == 1, :3] = (64, 44, 30)

    def face(F, rgba):
        fuzz((236, 176, 50), 0.12)(F, rgba)
        for x in (0.22, 0.78):
            rgba[(np.abs(F.a / F.w - x) < 0.14) & (F.b > F.h * 0.3) & (F.b < F.h * 0.68), :3] = (30, 24, 28)
        rgba[(np.abs(F.a / F.w - 0.18) < 0.05) & (F.b > F.h * 0.3) & (F.b < F.h * 0.46), :3] = (170, 210, 220)
    m.box("move", -1.15, -3.9, -1.6, 1.15, -1.8, 1.6, {"*": fur, "south": face}, name="bee")

    def wing(F, rgba):
        rgba[..., :3] = (214, 232, 240)
        rgba[..., 3] = 170
    for q in (-1, 1):
        m.panel("move", [(q * 0.3, -1.75, -0.9), (q * 0.3, -1.75, 0.7), (q * 2.3, -1.1, 0.3), (q * 2.3, -1.1, -1.3)], wing, out=(0, 1, 0), name="wing")
        m.box("move", q * 0.55 - 0.1, -2.3, 1.55, q * 0.55 + 0.1, -2.1, 2.1, M.flat((40, 30, 30), 0.03), name="feeler")


def charm_horseshoe(m):
    """Points up, to keep the luck in."""
    cord(m, -1.5, -0.95, x0=0)
    cord(m, -1.5, 0.95, x0=0)
    iron = M.brushed((156, 160, 170), 0.08)
    at = [(-0.95, -1.4), (-1.3, -2.4), (-1.15, -3.4), (-0.6, -4.1), (0.6, -4.1), (1.15, -3.4), (1.3, -2.4), (0.95, -1.4)]
    for (x0, y0), (x1, y1) in zip(at, at[1:]):
        m.rod("move", (x0, y0, 0), (x1, y1, 0), (0.34, 0.2), iron, "horseshoe")
    for x, y in ((-1.2, -2.4), (1.2, -2.4), (-0.9, -3.6), (0.9, -3.6)):
        m.box("move", x - 0.12, y - 0.12, -0.26, x + 0.12, y + 0.12, 0.26, M.black, name="nail_hole", share="hole")


def charm_beads(m):
    """Three strings of them, from a parade, in whatever color you dye them."""
    shine = M.coat((222, 222, 222), 0.4)
    for wide, L, z in ((1.25, 4.2, 0.25), (0.85, 5.2, 0.0), (0.5, 3.3, -0.25)):
        a = np.linspace(0, math.pi, 400)
        at = np.stack([wide * np.cos(a) * np.sin(a) ** 0.6, -L * np.sin(a)], 1)
        far = np.concatenate([[0], np.cumsum(np.linalg.norm(np.diff(at, axis=0), axis=1))])
        n = int(far[-1] / 0.52)
        for i in range(n):
            x, y = (np.interp((i + 0.5) / n * far[-1], far, at[:, k]) for k in (0, 1))
            m.box("move_paint", x - 0.21, y - 0.21, z - 0.21, x + 0.21, y + 0.21, z + 0.21, shine, name="bead", share="bead")


def charm_pearl(m):
    """An ender pearl in a net of gold wire. It never falls."""
    cord(m, -1.4, mat=GOLD)

    def eye(F, rgba):
        g = grain(F.P, 3, 0.5)
        rgba[..., :3] = np.array((22, 96, 88)) * (0.7 + 0.7 * g[..., None])
        d = np.hypot(F.x, F.y + 2.9)
        rgba[(d < 0.6) & (F.z > 0), :3] = (120, 232, 206)
        rgba[(d < 0.3) & (F.z > 0), :3] = (10, 34, 34)
    ball(m, "move", (0, -2.9, 0), 1.35, eye, 8, name="pearl")
    for a in range(0, 180, 60):
        with m.placed((0, a, 0), (0, -2.9, 0)):
            m.ring("move", (0, -2.9, 0), 1.4, 1.55, 0.1, 10, GOLD, 2, "net", "net")
    m.box("move", -0.2, -5.4, -0.2, 0.2, -4.4, 0.2, GOLD, name="tassel")


def charm_axolotl(m):
    """Pink, frilly, and pleased to be going anywhere."""
    cord(m, -1.7)
    pink, dark = fuzz((244, 178, 200), 0.08), M.flat((206, 78, 132), 0.06, edged=False)

    def face(F, rgba):
        pink(F, rgba)
        i, j = np.floor(F.a / F.w * 8).astype(int), np.floor(F.b / F.h * 5).astype(int)
        rgba[np.isin(i, (0, 7)) & (j == 2), :3] = (30, 22, 30)
        rgba[np.isin(i, (2, 3, 4, 5)) & (j == 3), :3] = (206, 110, 146)
    m.box("move", -1.25, -3.1, -0.2, 1.25, -1.7, 1.3, {"*": pink, "south": face}, name="axolotl")
    m.box("move", -0.75, -4.9, -0.7, 0.75, -3.1, 0.5, pink, name="axolotl")
    m.box("move", -0.12, -6.0, -1.0, 0.12, -4.4, 0.3, dark, name="tail")

    def frill(F, rgba):
        rgba[..., :3] = (206, 78, 132)
        rgba[(np.floor(F.b * S).astype(int) % 3 == 2) & (F.a > F.w * 0.4), 3] = 0
    for q in (-1, 1):
        m.panel("move", [(q * 1.2, -1.6, 0.3), (q * 2.2, -1.2, 0.0), (q * 2.2, -3.2, 0.0), (q * 1.2, -3.1, 0.3)], frill, out=(0, 0, 1), along=(q, 0, 0), name="frill")
        m.box("move", q * 0.75 - 0.05, -3.7, 0.0, q * 0.75 + 0.75 * q, -3.35, 0.5, pink, name="paw")
        m.box("move", q * 0.5 - 0.2, -5.2, 0.2, q * 0.5 + 0.2, -4.8, 0.7, pink, name="paw", share="paw")


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.startswith("charm_") and callable(v)}
