"""What makes a custom car a police car, a fire engine, an ambulance or a tow truck: light bars, sirens, fire pumps and water guns, what's
in the back for whoever's hurt (or under arrest), radar, the gear that lifts other cars, the bodies and bumpers those come with, and the
antennas their lettering is put on with.

A lamp that flashes is on the bone `glow`, in greys: the game tints it (client/emergency/Flashes.java), blue or red or whatever it's been
dyed, by which side of the car it's on, and works out from which way it faces when it lights. A water gun's barrel is on `move` and
`move_paint`, about its place, and swings wherever its gunner looks.

Zero is where each is bolted on: see `places`. Light bars are made for every size of car, about the roof's top at its front edge; bodies and
bumpers as custom_rear.py's and custom_front.py's are; and a pump for each rear, about the bulkhead."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from body import Body
from cars import end_seams, side_seams
from custom_cabin import LINING
from custom_front import wrap as front_wrap
from custom_rear import FRONT, cab_back, span
from custom_rear import wrap as rear_wrap
from custom_rigs import deck_y, trumpet, words
from custom_wiring import bracket
from vans import heart

BLACK = M.flat((36, 37, 41), 0.06)
GREY = M.flat((88, 91, 98), 0.06)
RED = M.flat((200, 34, 32), 0.05)
YELLOW = M.flat((240, 186, 34), 0.05)
WHITE = M.flat((232, 234, 238), 0.03)
ALU = M.brushed((196, 199, 206), 0.06)
TREAD = M.tread_plate((186, 189, 196))
BRASS = M.brushed((206, 164, 74), 0.06)
CANVAS = M.on(M.cloth((214, 200, 160), (196, 180, 138), 0.6), M.slats((222, 208, 168), (168, 152, 112), 1.25, 0.25))
LENS = M.lens((206, 208, 212), ribs=0.5, core=(255, 255, 255))
LED = M.on(M.flat((150, 152, 158), 0.0, edged=False), M.dots((255, 255, 255), [((i + 0.5) / 4, 0.5) for i in range(4)], 0.36))
CLEAR = M.lens((236, 242, 250), ribs=0.5, core=(255, 255, 255))
AMBER = M.lens((247, 158, 28), ribs=0.5, core=(255, 214, 120))


# ---------------------------------------------------------------- light bars: zero is the roof's top, by its front edge

def feet(m, s, w, z=0.0, mat=BLACK, bone="trim", d=0.8):
    """What stands on the roof's edge, and hooks over it."""
    for q in (-1, 1):
        a, b = span(q, w - 1.6, w - 0.6)
        m.box(bone, a, s.eave - s.roof + 0.4, z - d, b, 0.5, z + d, mat, name="bar_foot")


def half(s):
    """Half as wide as the bar goes."""
    return round(s.xr * 0.93, 2)


def lightbar_patrol(m, s):
    """Low, wide and full of LEDs: every window of it has its own four."""
    w, k = half(s), s.W / 15
    d, h = 2.1 * k, 1.7 * k
    feet(m, s, w)
    m.box("trim", -w, 0.4, -d, w, 0.4 + h * 0.28, d, BLACK, name="bar_base", split=15)
    m.box("trim", -w + 0.3, 0.4 + h, -d + 0.2, w - 0.3, 0.5 + h * 1.2, d - 0.2, M.flat((30, 31, 35), 0.03), name="bar_lid", split=15)
    m.box("trim", -w + 0.5, 0.4 + h * 0.25, -d + 0.7, w - 0.5, 0.45 + h, d - 0.7, M.flat((58, 60, 66), 0.03, edged=False), name="bar_core", split=15)
    y0, y1 = 0.4 + h * 0.28, 0.4 + h
    n = 2 * max(3, round((w - 1.4) / 2.6))
    step = 2 * (w - 1.3) / n
    for i in range(n):
        x0 = -(w - 1.3) + i * step + 0.12
        x1 = x0 + step - 0.24
        for q in (-1, 1):
            z = q * (d - 0.35)
            m.box("glow", x0, y0, min(z, z - q * 0.3), x1, y1, max(z, z - q * 0.3), LED, name="led", share="led%.2f%d" % (step, q), only=["north" if q < 0 else "south"])
    for q in (-1, 1):  # round the corners
        for f in (-1, 1):
            m.panel("glow", [(q * (w - 1.2), y0, f * (d - 0.35)), (q * (w - 0.3), y0, f * (d - 1.2)), (q * (w - 0.3), y1, f * (d - 1.2)), (q * (w - 1.2), y1, f * (d - 0.35))], LED, out=(q, 0, f), name="led")
        m.box("glow", *span(q, w - 0.6, w - 0.3)[:1], y0, -d + 1.3, span(q, w - 0.6, w - 0.3)[1], y1, d - 1.3, LED, name="led", only=["east" if q > 0 else "west"])


def dome(m, x, y, z, r, h, share):
    """A turning lamp under a dome: the glass is what the game lights, all round."""
    m.ring("glow", (x, y + h * 0.32, z), 0.0, r, h * 0.32, 14, M.lens((214, 216, 220), ribs=0.5, rim=False), 1, "dome", share, only=["up"])
    m.ring("glow", (x, y + h * 0.80, z), 0.0, r * 0.84, h * 0.17, 14, M.lens((214, 216, 220), ribs=0.5, rim=False), 1, "dome", share + "b", only=["up"])
    P.roundel(m, "glow", (x, y + h * 0.645, z), 1, 1, r * 1.0, M.lens((190, 192, 198), rim=False), "dome", share + "c")
    P.roundel(m, "glow", (x, y + h * 0.97, z), 1, 1, r * 0.86, M.lens((226, 228, 232), core=(255, 255, 255), rim=False), "dome", share + "d")


def lightbar_rotators(m, s):
    """Two big domes on a chrome bar, and a speaker grille between them. 1978 called, in reverse."""
    w, k = half(s), s.W / 15
    feet(m, s, w, mat=M.chrome)
    m.box("trim", -w, 0.4, -2.5 * k, w, 0.4 + 0.9 * k, 2.5 * k, M.chrome, name="bar_base", split=15)
    y = 0.4 + 0.9 * k
    r = min(2.3 * k, w * 0.26)
    for q in (-1, 1):
        x = q * (w - r - 0.3)
        P.tube(m, "trim", (x, y, 0), (x, y + 0.35, 0), r + 0.25, BLACK, 14, "dome_gasket", "domeg")
        dome(m, x, y + 0.35, 0, r, 3.6 * k, "dome%s" % s.id)
    a = w - 2 * r - 0.9
    m.box("trim", -a, y, -2.0 * k, a, y + 2.4 * k, 2.0 * k, M.chrome, name="bar_speaker", split=15)
    for q in (-1, 1):
        z = q * (2.0 * k + 0.02)
        m.box("trim", -a + 0.5, y + 0.4 * k, min(z, z + q * 0.12), a - 0.5, y + 2.0 * k, max(z, z + q * 0.12), M.slats((84, 87, 94), (16, 16, 18), 0.75, 0.34), name="bar_grille", split=15)


def lightbar_gumball(m, s):
    """One big round lamp in the middle of the roof, like Grandpa's black-and-white had."""
    k = s.W / 14
    P.tube(m, "trim", (0, -0.2, 0), (0, 0.5 * k, 0), 2.9 * k, M.chrome, 16, "gumball_base")
    P.tube(m, "trim", (0, 0.5 * k, 0), (0, 0.9 * k, 0), 2.6 * k, BLACK, 16, "gumball_seal")
    dome(m, 0, 0.9 * k, 0, 2.4 * k, 4.4 * k, "gum")


def lightbar_vee(m, s):
    """Seven pods in a V, so that some of them always face you."""
    w, k = half(s), s.W / 15
    feet(m, s, w, z=2.4 * k)
    n = 3
    at = lambda i: (w - 1.7) * i / n
    zz = lambda x: -2.6 * k + abs(x) / (w - 1.7) * 5.0 * k
    for q in (-1, 1):
        m.rod("trim", (0, 0.7, zz(0)), (q * (w - 1.0), 0.7, zz(w - 1.7) + 0.4), (0.9 * k, 0.4), BLACK, "vee_arm")
    r = min(1.5 * k, (w - 1.7) / n * 0.46)
    for i in range(-n, n + 1):
        x = at(i)
        P.tube(m, "trim", (x, 0.9, zz(x)), (x, 1.2, zz(x)), r + 0.15, GREY, 10, "vee_foot", "vfoot%s" % s.id)
        dome(m, x, 1.2, zz(x), r, 2.5 * k, "vee%s" % s.id)
    m.box("trim", -0.9, 0.8, zz(0) + 1.6 * k, 0.9, 1.7, zz(0) + 3.4 * k, BLACK, name="vee_box")


def lightbar_visor(m, s):
    """Up behind the glass, where nobody sees it till it's behind them."""
    w = s.xr * 0.78
    m.box("trim", -w, -1.5, -0.1, w, -0.1, 1.0, BLACK, name="visor_bar", split=15)
    n = 2 * max(3, round(w / 2.2))
    step = 2 * (w - 0.3) / n
    for i in range(n):
        x0 = -w + 0.3 + i * step + 0.12
        if n // 2 - 1 <= i <= n // 2:
            continue  # (the mirror's there)
        m.box("glow", x0, -1.3, -0.22, x0 + step - 0.24, -0.35, -0.08, LED, name="led", share="vled%.2f" % step, only=["north"])
    for q in (-1, 1):
        m.box("trim", q * w * 0.55 - 0.3, -0.2, 0.2, q * w * 0.55 + 0.3, 0.3, 0.8, BLACK, name="visor_clip")


def lightbar_tow(m, s):
    """Amber, with work lamps front and back and a row of arrows that tells everybody which way to go round."""
    w, k = half(s), s.W / 15
    d = 2.0 * k
    feet(m, s, w)
    m.box("trim", -w, 0.4, -d, w, 0.4 + 0.7 * k, d, BLACK, name="bar_base", split=15)
    y = 0.4 + 0.7 * k
    e = w * 0.34
    for q in (-1, 1):  # a long lens each side, and flat ends
        a, b = span(q, w - e, w - 0.2)
        m.box("glow", a, y, -d + 0.2, b, y + 1.9 * k, d - 0.2, LENS, name="tow_lens", split=15)
    a = w - e - 0.3
    m.box("trim", -a, y, -d + 0.5, a, y + 1.7 * k, d - 0.5, GREY, name="bar_core", split=15)
    n = max(4, round(2 * a / 1.9))
    step = 2 * (a - 0.2) / n
    for i in range(n):  # the arrow stick, to the back
        x0 = -a + 0.2 + i * step + 0.14
        m.box("glow", x0, y + 0.3 * k, d - 0.5, x0 + step - 0.28, y + 1.4 * k, d - 0.3, LENS, name="arrow", share="arrow%.2f" % step, only=["south"])
    for x in (-a * 0.55, a * 0.55):
        P.tube(m, "trim", (x, y + 0.85 * k, -d + 0.6), (x, y + 0.85 * k, -d + 0.1), 0.8 * k, M.chrome, 10, "work_lamp", "twl")
        P.roundel(m, "lights", (x, y + 0.85 * k, -d + 0.04), 2, -1, 0.66 * k, CLEAR, "work_lamp", "twlg")


# ---------------------------------------------------------------- sirens

def horn_speaker(m, x, y, z, w, h, d):
    """A square siren speaker, its mouth to the front."""
    m.box("trim", x - w * 0.35, y + h * 0.15, z + d * 0.3, x + w * 0.35, y + h * 0.85, z + d, BLACK, name="speaker_driver")
    m.box("trim", x - w / 2, y, z, x + w / 2, y + h, z + d * 0.5, BLACK, name="speaker_bell")
    m.box("trim", x - w / 2 + 0.25, y + 0.25, z - 0.06, x + w / 2 - 0.25, y + h - 0.25, z + 0.1, M.slats((70, 72, 78), (10, 10, 11), 0.5, 0.2), name="speaker_grille")


def siren_electronic(m):
    """A hundred watts of wail, yelp and phaser, in a box behind the grille."""
    for q in (-1, 1):
        horn_speaker(m, q * 1.75, 0.0, -0.9, 3.0, 2.3, 1.8)
    m.box("trim", -3.4, -0.35, -0.6, 3.4, 0.0, 0.8, M.steel, name="speaker_bracket")


def siren_two_tone(m):
    """Two trumpets a fourth apart. The rest of the world knows what it means."""
    bracket(m)
    for x, L, r, y in ((-1.1, 6.2, 1.15, 1.5), (1.2, 4.8, 1.0, 1.5)):
        trumpet(m, x, y, -3.0, -3.0 + L, r, RED, "trim")
    m.box("trim", -2.0, -0.2, -0.4, 2.0, 0.5, 0.6, M.steel, name="horn_foot")
    P.tube(m, "trim", (0, 0.9, 3.2), (0, 0.9, 5.4), 0.95, GREY, 10, "siren_compressor")
    m.rod("trim", (0, 0.4, 0.4), (0, 0.6, 3.4), 0.3, M.steel, "horn_stay", square=False)


def siren_growler(m):
    """A chrome drum with a fan in it that takes ten seconds to wind up and a minute to forgive you."""
    bracket(m)
    P.lathe(m, "trim", (0, 2.3, 0), [(-3.0, 1.9), (-2.7, 2.1), (-0.6, 2.1), (-0.2, 1.7), (2.2, 1.55), (3.0, 0.7)], 14, M.chrome, "growler")
    P.roundel(m, "trim", (0, 2.3, 3.0), 2, 1, 0.75, M.chrome, "growler", "grb")

    def fins(F, rgba):
        r, t = np.hypot(F.x, F.y - 2.3), np.arctan2(F.y - 2.3, F.x)
        rgba[..., :3] = np.where((np.floor(t / (2 * math.pi) * 12) % 2 == 0)[..., None], (206, 209, 216), (20, 20, 22))
        rgba[(r < 0.6) | (r > 1.68), :3] = (226, 229, 235)
    P.roundel(m, "trim", (0, 2.3, -3.02), 2, -1, 1.95, fins, "growler_mouth")
    m.box("trim", -0.7, -0.3, -1.6, 0.7, 0.5, 1.6, M.chrome, name="growler_foot")
    m.box("trim", -1.3, -0.4, -2.0, 1.3, 0.0, 2.0, M.chrome, name="growler_foot")


def siren_rumbler(m):
    """Two bass drivers under the nose. Mirrors shake before anybody hears a thing."""
    m.box("trim", -5.2, -0.3, -2.0, 5.2, 0.1, 2.2, BLACK, name="rumbler_plate")
    for q in (-1, 1):
        P.tube(m, "trim", (q * 2.7, -0.3, 0), (q * 2.7, -2.4, 0), 2.2, GREY, 14, "rumbler", "rumb")
        P.roundel(m, "trim", (q * 2.7, -2.45, 0), 1, -1, 1.9, M.slats((58, 60, 66), (12, 12, 13), 0.75, 0.3), "rumbler_grille", "rumbg")
        horn_speaker(m, q * 2.6, -0.2, -3.0, 2.4, 1.8, 1.6)


def siren_hand(m):
    """Turn the handle. Turn it faster. No battery, no wires, no volume knob."""
    bracket(m)
    P.tube(m, "trim", (0, 2.2, -1.5), (0, 2.2, 0.5), 1.9, RED, 12, "hand_siren")
    P.roundel(m, "trim", (0, 2.2, -1.56), 2, -1, 1.5, M.slats((214, 60, 54), (20, 20, 22), 0.75, 0.36), "hand_siren_mouth")
    P.tube(m, "trim", (0, 2.2, 0.5), (0, 2.2, 1.7), 1.1, M.steel, 10, "hand_gearbox")
    m.box("trim", -0.4, -0.3, -0.8, 0.4, 0.6, 0.2, M.steel, name="hand_foot")
    m.box("trim", -1.2, -0.4, -1.4, 1.2, 0.0, 0.8, M.steel, name="hand_foot")
    m.rod("move", (0, 2.2, 1.7), (0, 2.2, 2.3), 0.3, M.steel, "crank", square=False)
    m.rod("move", (0, 2.2, 2.2), (0, 4.4, 2.2), 0.28, M.steel, "crank")
    m.rod("move", (0, 4.2, 2.1), (0, 4.2, 3.6), 0.42, M.wood((150, 106, 62)), "crank_handle", square=False)


# ---------------------------------------------------------------- the back of a work truck: zero is the bulkhead

TRUCKS = ("l22", "l31", "l38", "l49", "h38", "h62", "h68")  # which rears are long enough for the big bodies
SHORT = ("l22", "l31", "l38", "h38")  # and which not too long for an ambulance
ROLL = ("h62", "h68")  # and which can carry a car
NO_SKID = ("t19", "b30", "b38")


def goes(id, arg):
    """Whether this part's made for that rear."""
    if id in ("rear_pumper", "rear_wrecker", "pumper_midship", "rear_service", "rear_rollup"):
        return arg.id in TRUCKS
    if id == "rear_ambulance":
        return arg.id in SHORT
    if id == "rear_rollback":
        return arg.id in ROLL
    if id == "pumper_skid":
        return arg.id not in NO_SKID
    if id in ("rescue_stretcher", "rescue_life_support"):
        return not arg.single and arg.len >= 21
    return True


def shut(y, *more):
    """A roll-up door, brushed, with its bar along the bottom."""
    return M.on(M.slats((206, 209, 215), (150, 153, 160), 0.75, 0.25), *more)


class Truck:
    """A body on a bare frame: walls down past the wheels, that arches are cut out of."""

    def __init__(self, m, r, W, z0):
        self.m, self.r, self.s, self.W, self.z0 = m, r, r.size, W, z0
        s = r.size
        cab_back(m, r)
        if s.id == "h":
            from custom_rigs import posts_
            posts_(m, r)
        else:
            Body(m, [D.line(s, FRONT), D.line(s, 0.9)]).skin(bands=(0, 1, 2, 3))
            for q in (-1, 1):
                m.box("trim", q * (s.W - 1.6) - 0.3, s.sill + 1.6, FRONT + 0.05, q * (s.W - 1.6) + 0.3, s.belt, FRONT + 0.6, LINING, name="door_post")
        self.low = s.sill + (0.6 if s.id != "h" else -3.0)
        self.over = s.r + r.R + 0.7  # just over the wheels
        self.k = s.W / 15
        if r.sleeper:
            y = deck_y(s)
            m.box("trim", -s.W + 2.6, y + 0.1, 1.4, s.W - 2.6, y + 0.6, z0 - 0.2, {"*": M.steel, "up": TREAD}, name="catwalk", split=15)

    def wall(self, z0, z1, y0, y1, mat=M.paint, bone="body", x=None, name="side", back=LINING):
        """Both sides, flat, with the wheels' arches cut out."""
        s, r, W = self.s, self.r, self.W if x is None else x
        keep = lambda F: np.all([np.hypot(F.y - s.r, F.z - a) > r.R for a in r.axles], axis=0)
        n = max(1, math.ceil((z1 - z0) / 16 - 1e-6))
        for i in range(n):
            a, c = z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n
            low = max(y0, s.r)
            cut = keep if any(a < q + r.R and c > q - r.R for q in r.axles) and y0 < s.r + r.R else None
            for q in (-1, 1):
                self.m.panel(bone, [(q * W, y0, a), (q * W, y1, a), (q * W, y1, c), (q * W, y0, c)], mat, out=(q, 0, 0), cut=cut, back=back, name=name)

    def arches(self, mat=M.chrome):
        m, s, r = self.m, self.s, self.r
        for a in r.axles:
            P.well(m, self.W - (5.4 if not s.heavy else 12.0), self.W - 0.1, s.r, a, r.R + 0.05, low=self.low)
            P.flare(m, self.W - 0.1, s.r, a, r.R, 0.45, 0.35, 12, 2 * math.degrees(math.acos(max(-1.0, min(1.0, (self.low - s.r) / r.R)))), mat, bone="trim")

    def end(self, z, y0, y1, out, mat=M.paint, bone="body", w=None, name="end"):
        w = self.W if w is None else w
        for a, c in ((-w, 0), (0, w)):
            self.m.panel(bone, [(a, y0, z), (c, y0, z), (c, y1, z), (a, y1, z)], mat, out=(0, 0, out), back=LINING, name=name)

    def flat(self, y, z0, z1, mat, bone="trim", w=None, up=1, name="deck"):
        w = self.W if w is None else w
        n = max(1, math.ceil((z1 - z0) / 16 - 1e-6))
        for i in range(n):
            a, c = z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n
            for x0, x1 in ((-w, 0), (0, w)):
                self.m.panel(bone, [(x0, y, a), (x1, y, a), (x1, y, c), (x0, y, c)], mat, out=(0, up, 0), back=M.steel, name=name)

    def runs(self, z0, z1):
        """Where there's wall all the way down: between the arches."""
        r, out, at = self.r, [], z0
        for a in r.axles:
            out.append((at, a - r.R - 0.7))
            at = a + r.R + 0.7
        return [(a, c) for a, c in out + [(at, z1)] if c - a > 2.4]

    def doors(self, z0, z1, y0, y1, mat, each=9.0, latch=True, sides=(-1, 1), name="locker"):
        """A row of locker doors, each in a frame of its own."""
        m, W = self.m, self.W
        n = max(1, round((z1 - z0) / each))
        for i in range(n):
            a, c = z0 + (z1 - z0) * i / n + 0.25, z0 + (z1 - z0) * (i + 1) / n - 0.25
            for q in sides:
                x0, x1 = span(q, W - 0.1, W + 0.12)
                m.box("trim", x0, y0, a, x1, y1, c, M.chrome, name="locker_frame", split=15)
                x0, x1 = span(q, W, W + 0.2)
                m.box("trim", x0, y0 + 0.35, a + 0.35, x1, y1 - 0.35, c - 0.35, mat, name=name, split=15)
                if latch:
                    x0, x1 = span(q, W + 0.1, W + 0.42)
                    m.box("trim", x0, y0 + 0.9, (a + c) / 2 - 1.1, x1, y0 + 1.35, (a + c) / 2 + 1.1, M.chrome, name="locker_bar", share="lbar")

    def frame_end(self, y1):
        """The end of the frame under the back, for a bumper."""
        s, L = self.s, self.r.len
        self.m.box("trim", -s.W * 0.42, max(s.sill - 2.0, s.rail - 2.0), L - 1.2, s.W * 0.42, y1, L - 0.5, M.iron, name="bumper_beam", split=15)


def rear_pumper(m, r):
    """Lockers down both sides, a bed of hose on top, a ladder, and a step at the back to hang on by. The gap behind the cab is for a pump."""
    s, L = r.size, r.len
    z0 = r.sleeper + 1.6
    t = Truck(m, r, s.W, z0)
    k, W, low, over = t.k, t.W, t.low, t.over
    top = round(s.belt + (s.eave - s.belt) * 0.38, 2)
    zb = bay(r)[1]
    # the bay the pump stands in: a step along the bottom of it, and a rail over the top
    m.box("trim", -W, low, z0, W, low + 0.8, zb, {"*": M.chrome, "up": TREAD}, name="pump_step", split=15)
    for q in (-1, 1):
        a, c = span(q, W - 1.0, W)
        m.box("body", a, low, z0, c, top, z0 + 0.8, M.paint_edged, name="pump_post", split=15)
    t.wall(zb, L, low, top)
    t.end(zb, low, top, -1, ALU, "trim")
    t.end(L, low, top, 1)
    t.arches()
    # lockers: tall ones where there's room, and low ones over the wheels
    for a, c in t.runs(zb + 0.2, L - 0.3):
        t.doors(a, c, low + 0.6, top - 0.9, shut(0), 10.0)
    for a in r.axles[:1]:
        a0, a1 = a - r.R - 0.4, r.axles[-1] + r.R + 0.4
        if top - over > 3.0:
            t.doors(max(a0, zb + 0.3), min(a1, L - 0.4), over + 0.5, top - 0.9, shut(0), 11.0, latch=False)
    # on top: a rim round a bed of folded hose, with a divider in it
    hw = W - 3.4 * k
    t.flat(top, zb, L, TREAD, name="body_top")
    for q in (-1, 1):
        a, c = span(q, hw - 0.4, hw)
        m.box("trim", a, top, zb, c, top + 2.8 * k, L, ALU, name="hose_bed", split=15)
    m.box("trim", -hw, top, zb, hw, top + 2.8 * k, zb + 0.4, ALU, name="hose_bed", split=15)
    for x0, x1, mat in ((-hw + 0.4, -0.3, CANVAS), (0.3, hw - 0.4, M.slats((232, 196, 60), (186, 148, 34), 1.25, 0.25))):
        m.box("trim", x0, top, zb + 0.4, x1, top + 2.2 * k, L - 0.3, mat, name="hose", split=15)
        m.box("trim", x0 + 0.4, top - 2.0 * k, L - 0.3, x0 + 2.0, top + 1.6 * k, L + 0.12, mat, name="hose")
    m.box("trim", -0.3, top, zb + 0.4, 0.3, top + 3.2 * k, L - 0.2, ALU, name="hose_divider", split=15)
    m.box("trim", x1 - 1.6, top - 2.8 * k, L - 0.1, x1 - 0.8, top - 2.0 * k, L + 0.3, BRASS, name="hose_nozzle")
    # a ladder on the right, on its hooks
    xl = W - 1.7 * k
    for z in (zb + 2.0, L - 2.4):
        m.box("trim", xl - 0.5, top, z - 0.4, xl + 0.5, top + 0.8, z + 0.4, M.black, name="ladder_hook")
    for y in (top + 1.0, top + 1.0 + 2.6 * k):
        m.rod("trim", (xl, y, zb + 0.6), (xl, y, L + 0.6), 0.34, ALU, "ladder")
    n = max(5, round((L - zb) / 2.4))
    for i in range(n):
        z = zb + 1.4 + (L - zb - 1.6) * i / (n - 1)
        m.rod("trim", (xl, top + 1.0, z), (xl, top + 1.0 + 2.6 * k, z), 0.2, ALU, "ladder_rung", share="rung")
    for x in (-(W - 1.7 * k),):  # a pike pole and a suction hose on the left
        P.tube(m, "trim", (x, top + 1.2 * k, zb + 1.0), (x, top + 1.2 * k, L - 1.4), 0.9 * k, M.on(M.rubber, M.slats((44, 45, 49), (20, 20, 22), 0.75, 0.3)), 10, "suction_hose")
        for z in (zb + 1.0, L - 1.4):
            m.ring("trim", (x, top + 1.2 * k, z), 0.5 * k, 1.05 * k, 0.5, 10, M.chrome, 2, "suction_ring", "sring")
    # the back: chevrons, a roll-up door, rails and a step
    e = r.t0 - 0.5
    y0 = min(r.lo - 0.6, over + 0.4)
    m.box("trim", -e, low + 1.0, L - 0.1, e, top - 1.0, L + 0.16, M.chrome, name="locker_frame", split=15)
    m.box("trim", -e + 0.4, low + 1.4, L, e - 0.4, top - 2.2 * k, L + 0.24, shut(0), name="locker", split=15)
    for q in (-1, 1):
        a, c = span(q, e + 0.1, W - 0.2)
        for y, yy in ((low, r.lo - 0.4), (r.hi + 0.4, top)):
            if yy - y > 1.0:
                m.panel("trim", [(a, y, L + 0.03), (c, y, L + 0.03), (c, yy, L + 0.03), (a, yy, L + 0.03)], chevrons(q), out=(0, 0, 1), name="chevrons")
        x = q * (W - 0.9)
        m.rod("trim", (x, top - 0.6, L + 0.9), (x, r.hi + 0.9, L + 0.9), 0.26, M.chrome, "grab_rail", square=False)
        lamp(m, x - q * 0.4, top - 1.5, L + 0.02, 1.1, 0.75, 1)
    m.box("trim", -W + 0.6, low - 0.5, L - 0.6, W - 0.6, low + 0.3, L + 0.7, {"*": M.chrome, "up": TREAD}, name="tailboard", split=15)
    t.frame_end(low)


def bay(r):
    """Where a pumper's pump stands: from here to here."""
    z0 = r.sleeper + 1.6
    return z0, z0 + (7.0 if r.size.id == "l" else 9.0)


def chevrons(q=0, c1=(206, 34, 34), c2=(244, 206, 44), size=3.0):
    """Stripes up to the middle, as what stops in the road wears on its back."""
    c1, c2 = M.col(c1), M.col(c2)

    def f(F, rgba):
        k = np.mod(np.abs(F.x) + F.y + 60, size * 2) < size
        rgba[..., :3] = np.where(k[..., None], c1, c2)
        rgba[..., :3] *= np.where((np.floor(F.a * 4) + np.floor(F.b * 4)).astype(int) % 2 == 0, 1.0, 0.94)[..., None]
    return f


def lamp(m, x, y, z, w, h, d, mat=LENS):
    """A flashing lamp on a wall that faces front (-1) or back (1)."""
    m.box("trim", x - w - 0.2, y - h - 0.2, min(z, z + d * 0.25), x + w + 0.2, y + h + 0.2, max(z, z + d * 0.25), M.chrome, name="flasher_rim", share="frim%s" % w)
    m.box("glow", x - w, y - h, min(z + d * 0.2, z + d * 0.45), x + w, y + h, max(z + d * 0.2, z + d * 0.45), mat, name="flasher", share="flash%s" % w)


def side_lamp(m, q, x, y, z, w, h, mat=LENS):
    """And on one that faces the side."""
    a, c = span(q, x, x + 0.25)
    m.box("trim", a, y - h - 0.2, z - w - 0.2, c, y + h + 0.2, z + w + 0.2, M.chrome, name="flasher_rim", share="srim%s" % w)
    a, c = span(q, x + 0.2, x + 0.45)
    m.box("glow", a, y - h, z - w, c, y + h, z + w, mat, name="flasher", share="sflash%s" % w)


def rear_ambulance(m, r):
    """A room on wheels: taller than its cab, white inside, with double doors, a side door, and a lamp in every corner."""
    s, L = r.size, r.len
    t = Truck(m, r, s.W + 0.8, 1.6)
    k, W, low, over, z0 = t.k, t.W, t.low, t.over, 1.6
    top = s.roof + 5.0 * k
    t.wall(z0, L, low, top - 1.0 * k)
    t.arches(M.black)
    # the front, up over the cab, with a slope to it
    m.panel("body", [(-W, s.eave - 3.0, z0), (W, s.eave - 3.0, z0), (W, top - 1.0 * k, z0), (-W, top - 1.0 * k, z0)], M.paint, out=(0, 0, -1), back=LINING, name="box_front")
    for q in (-1, 1):
        a, c = span(q, s.xb - 0.4, W)
        m.panel("body", [(a, low, z0), (c, low, z0), (c, s.eave - 3.0, z0), (a, s.eave - 3.0, z0)], M.paint, out=(0, 0, -1), back=LINING, name="box_front")
    e = 1.0 * k
    for a, c in ((z0, (z0 + L) / 2), ((z0 + L) / 2, L)):  # a roof with its edges rounded off
        for q in (-1, 1):
            m.panel("body", [(q * W, top - e, a), (q * (W - e), top, a), (q * (W - e), top, c), (q * W, top - e, c)], M.paint, out=(q, 1, 0), back=LINING, name="box_edge")
            x0, x1 = span(q, 0, W - e)
            m.panel("body", [(x0, top, a), (x1, top, a), (x1, top, c), (x0, top, c)], M.paint, out=(0, 1, 0), back=LINING, name="box_roof")
    for z, d in ((z0, -1), (L, 1)):
        m.panel("body", [(-W, top - e, z), (W, top - e, z), (W - e, top, z), (-W + e, top, z)], M.paint, out=(0, 0, d), back=LINING, name="box_edge")
    # inside: a floor over the wheels, white walls, cupboards down one side and a bench down the other
    fl = over + 0.3
    t.flat(fl, z0 + 0.2, L - 0.4, M.on(M.flat((150, 156, 164), 0.05), M.dots((130, 136, 144), [(i / 12, j / 12) for i in range(12) for j in range(12)], 0.12)), w=W - 0.5, name="box_floor")
    m.box("trim", -W + 0.4, fl, z0 + 0.2, W - 0.4, s.eave - 3.0, z0 + 0.7, WHITE, name="box_bulkhead", split=15)
    m.box("trim", -W + 0.4, fl, z0 + 0.8, -W + 4.2 * k, fl + 5.0 * k, L - 2.0, WHITE, name="cupboard", split=15)
    m.box("trim", -W + 0.4, top - 7.0 * k, z0 + 0.8, -W + 3.6 * k, top - 1.6 * k, L - 2.0, {"*": WHITE, "east": M.on(M.flat((214, 220, 228), 0.02), M.slats((214, 220, 228), (150, 158, 168), 5.0, 0.3, vertical=True))}, name="cupboard", split=15)
    m.box("trim", W - 4.4 * k, fl, z0 + 1.0, W - 0.5, fl + 4.2 * k, L - 2.4, {"*": WHITE, "up": M.leather((44, 86, 168))}, name="bench", split=15)
    for z in (L * 0.35, L * 0.72):
        m.box("lights", -2.2, top - 0.6, z - 1.2, 2.2, top - 0.35, z + 1.2, M.glow_white, name="box_lamp")
    # the back: a frame, and two doors in it with a window each
    w, y0, y1 = W - 2.4 * k, fl - 0.6, top - 3.0 * k
    m.panel("body", [(-W, low, L), (W, low, L), (W, top - e, L), (-W, top - e, L)], M.paint, out=(0, 0, 1), back=LINING, name="box_back",
            cut=lambda F: (np.abs(F.x) > w) | (F.y > y1) | (F.y < y0))
    for q in (-1, 1):
        d0, d1 = span(q, 0.08, w - 0.1)
        wy0, wy1, wx0, wx1 = y0 + (y1 - y0) * 0.52, y1 - 1.6 * k, 2.0 * k, w - 2.2 * k
        m.panel("leaf_paint", [(d0, y0 + 0.1, L + 0.05), (d1, y0 + 0.1, L + 0.05), (d1, y1 - 0.1, L + 0.05), (d0, y1 - 0.1, L + 0.05)], M.paint, out=(0, 0, 1), back=WHITE, name="box_door",
                cut=lambda F: ~((np.abs(F.x) > wx0) & (np.abs(F.x) < wx1) & (F.y > wy0) & (F.y < wy1)))
        a, c = span(q, wx0, wx1)
        m.panel("leaf_trim", [(a, wy0, L + 0.04), (c, wy0, L + 0.04), (c, wy1, L + 0.04), (a, wy1, L + 0.04)], M.glass((60, 76, 90), 170), out=(0, 0, 1), name="box_window")
        a, c = span(q, 0.1, w - 0.2)
        m.panel("leaf_trim", [(a, y0 + 0.5, L + 0.1), (c, y0 + 0.5, L + 0.1), (c, wy0 - 1.6 * k, L + 0.1), (a, wy0 - 1.6 * k, L + 0.1)], chevrons(), out=(0, 0, 1), name="box_chevrons")
        for y in (y0 + 2.0, y1 - 2.0):
            a, c = span(q, w - 0.5, w + 0.5)
            m.box("trim", a, y - 0.6, L, c, y + 0.6, L + 0.35, M.chrome, name="hinge")
        lamp(m, q * (W - 1.5 * k), top - 2.1 * k, L + 0.02, 1.0 * k, 0.75 * k, 1)
        lamp(m, q * (W - 1.6 * k), top - 2.1 * k, z0 - 0.02, 1.1 * k, 0.8 * k, -1)
        for z in (z0 + 2.0 * k, L - 2.0 * k):
            side_lamp(m, q, W, top - 2.4 * k, z, 1.3 * k, 0.8 * k)
        # a flat blue stripe's worth of heart, and what it is
        sh = M.Sheet("zy", -10, 10, 80, 70)
        sh.read, sh.about = True, L / 2
        heart(sh, L * 0.72, s.belt + (top - s.belt) * 0.52, 0.95 * k, (34, 92, 204))
        a, c = L * 0.72 - 5 * k, L * 0.72 + 5 * k
        ym = s.belt + (top - s.belt) * 0.52
        m.panel("trim", [(q * (W + 0.06), ym - 4.4 * k, a), (q * (W + 0.06), ym + 4.4 * k, a), (q * (W + 0.06), ym + 4.4 * k, c), (q * (W + 0.06), ym - 4.4 * k, c)], M.decal(sh), out=(q, 0, 0), name="heart", ao=0.5)
    m.box("leaf_trim", 0.3, (y0 + y1) / 2 - 1.4, L, 1.0, (y0 + y1) / 2 + 0.6, L + 0.5, M.chrome, name="box_handle")
    # the side door's on the curb side; lockers low down
    x = W + 0.05
    dz0, dz1 = z0 + 0.9, min(z0 + 8.6 * k, r.arch0 + 2.0)
    side_seams(m, [[(dz0, over + 0.6), (dz0, top - 4.6 * k), (dz1, top - 4.6 * k), (dz1, over + 0.6)]])
    m.box("trim", W - 0.05, s.belt + 3.0 * k, dz0 + 1.2, W + 0.12, top - 5.8 * k, dz1 - 1.2, {"*": M.rubber, "east": M.glass((60, 76, 90), 255, seal=0.4)}, name="side_window")
    m.box("trim", W, s.belt + 0.4, dz1 - 1.9, W + 0.45, s.belt + 1.1, dz1 - 0.4, M.chrome, name="box_handle")
    for a, c in t.runs(z0 + 0.4, L - 0.4):
        t.doors(a, c, low + 0.5, over - 0.6, M.on(M.brushed((206, 209, 215))), 11.0)
    m.box("trim", -W - 0.25, over + 0.0, z0 + 0.3, -W + 0.02, over + 0.6, L - 0.3, M.chrome, name="rub_rail", split=15)
    m.box("trim", -W + 0.6, low - 0.4, L - 0.6, W - 0.6, low + 0.4, L + 0.9, {"*": M.chrome, "up": TREAD}, name="tailboard", split=15)
    m.panel("trim", [(-W + 0.4, low + 0.4, L + 0.04), (W - 0.4, low + 0.4, L + 0.04), (W - 0.4, fl - 0.7, L + 0.04), (-W + 0.4, fl - 0.7, L + 0.04)], chevrons(), out=(0, 0, 1), name="chevrons",
            cut=lambda F: (np.abs(F.x) < r.t0 - 0.3) | (np.abs(F.x) > r.t1 + 0.3) | (F.y < r.lo - 0.3) | (F.y > r.hi + 0.3))
    t.frame_end(low)


def rear_wrecker(m, r):
    """Steel boxes full of chains, a tread plate deck between them, and holes to hang things from. A boom goes on the back."""
    s, L = r.size, r.len
    z0 = r.sleeper + 1.6
    t = Truck(m, r, s.W + 0.2, z0)
    k, W, low, over = t.k, t.W, t.low, t.over
    top, deck, xi = s.belt + 1.6 * k, over + 0.2, W - 5.0 * k
    t.wall(z0, L, low, top)
    t.arches(M.black)
    t.flat(deck, z0, L, TREAD, w=xi + 0.1, name="deck")
    for q in (-1, 1):
        a, c = span(q, xi, W)
        for za, zc in ((z0, (z0 + L) / 2), ((z0 + L) / 2, L)):
            m.panel("body", [(a, top, za), (c, top, za), (c, top, zc), (a, top, zc)], M.paint, out=(0, 1, 0), back=M.steel, name="box_top")
            m.panel("trim", [(q * xi, deck, za), (q * xi, top, za), (q * xi, top, zc), (q * xi, deck, zc)], TREAD, out=(-q, 0, 0), name="box_inner")
        for z, d in ((z0, -1), (L, 1)):
            m.panel("body", [(a, low, z), (c, low, z), (c, top, z), (a, top, z)], M.paint, out=(0, 0, d), back=M.steel, name="box_end")
        # a rail with chains hung over it
        x = q * (W - 1.0)
        m.rod("trim", (x, top + 1.6, z0 + 1.0), (x, top + 1.6, L - 1.4), 0.3, M.chrome, "box_rail", square=False)
        for i in range(3):
            z = z0 + 1.2 + (L - z0 - 2.8) * i / 2
            m.rod("trim", (x, top, z), (x, top + 1.6, z), 0.26, M.chrome, "box_rail", square=False)
        side_lamp(m, q, W, top - 1.6, L - 2.2, 1.1, 0.6)
        lamp(m, q * (W - 1.8 * k), top - 1.3, L + 0.02, 0.9 * k, 0.55, 1)
        m.box("trim", q * (xi + 0.3) - 0.2, top - 3.0, L - 5.4, q * (xi + 0.3) + 0.2, top + 2.2, L - 4.6, M.black, name="chain_post")
        for i in range(3):
            m.ring("trim", (q * (xi - 0.3), top - 0.6 - i * 1.0, L - 5.0), 0.35, 0.75, 0.2, 8, M.steel, i % 2 * 2, "chain", "wchain%d" % (i % 2))
    for a, c in t.runs(z0 + 0.3, L - 4.4):
        t.doors(a, c, low + 0.6, top - 0.6, M.paint_edged, 10.0)
    a0, a1 = max(z0 + 0.4, r.axles[0] - r.R), min(L - 4.4, r.axles[-1] + r.R)
    if top - over > 2.8:
        t.doors(a0, a1, over + 0.4, top - 0.6, M.paint_edged, 9.0)
    # headboard, to keep whatever slips out of the cab
    for x in (-xi, xi):
        m.box("trim", x - 0.5, deck, z0 + 0.1, x + 0.5, s.eave - 1.0, z0 + 1.0, M.black, name="headboard", split=15)
    for y in (top + 1.0, s.eave - 1.6):
        m.box("trim", -xi, y - 0.5, z0 + 0.1, xi, y + 0.5, z0 + 1.0, M.black, name="headboard", split=15)
    m.panel("trim", [(-xi, top + 1.4, z0 + 0.55), (xi, top + 1.4, z0 + 0.55), (xi, s.eave - 2.0, z0 + 0.55), (-xi, s.eave - 2.0, z0 + 0.55)], M.mesh((0, 0, 0), (92, 95, 102), 1.5, cut=True), out=(0, 0, 1), name="headboard_mesh")
    # the tail board
    m.box("trim", -xi, deck - 1.4, L - 0.6, xi, deck + 0.1, L, M.steel, name="deck_edge", split=15)
    m.box("body", -xi - 0.2, low + 1.6, L - 0.5, xi + 0.2, deck - 0.2, L - 0.05, M.paint, name="tail_panel", split=15)
    for q in (-1, 1):  # what the lamps are on
        a, c = span(q, r.t0 - 0.5, xi + 0.1)
        m.box("body", a, deck, L - 1.6, c, max(top, r.hi + 0.5), L - 0.03, M.paint_edged, name="lamp_post")
    t.frame_end(low + 1.6)


DECK = 1.0  # how thick a rollback's deck is


def deck_top(r):
    """How high a rollback's deck is."""
    return round(r.size.r + r.R + 0.9 + DECK, 2)


def rear_rollback(m, r):
    """A flat steel deck as long as a car, that tips and slides for whoever's not driving home. With a winch at the front of it."""
    s, L = r.size, r.len
    z0 = 2.2
    t = Truck(m, r, s.W + 0.6, z0)
    W, y = t.W, deck_top(r)
    for q in (-1, 1):  # the frame under it
        x = q * W * 0.42
        m.box("trim", x - 0.9, y - DECK - 2.2, z0 + 0.4, x + 0.9, y - DECK, L - 4.0, M.iron, name="deck_beam", split=15)
        a, c = span(q, W - 0.9, W)
        m.box("body", a, y - 1.6, z0, c, y + 0.9, L, M.paint_edged, name="deck_rail", split=15)
        for i in range(6):
            z = z0 + 2.4 + i * (L - z0 - 5.0) / 5
            m.box("lights", *span(q, W - 0.02, W + 0.2)[:1], y - 1.0, z - 0.5, span(q, W - 0.02, W + 0.2)[1], y - 0.4, z + 0.5, AMBER, name="marker_lamp", share="rbmark")
        x = q * (W - 2.6)
        for za, zc in ((z0 + 0.4, r.arch0 - 1.0),):
            m.box("body", *span(q, W - 6.0, W - 0.3)[:1], max(s.sill - 3.0, 6.0), za, span(q, W - 6.0, W - 0.3)[1], y - DECK - 0.4, min(zc, za + 13.0), M.paint_edged, name="toolbox", split=15)
            m.box("trim", *span(q, W - 0.35, W - 0.12)[:1], max(s.sill - 3.0, 6.0) + 0.8, za + 0.8, span(q, W - 0.35, W - 0.12)[1], y - DECK - 1.2, min(zc, za + 13.0) - 0.8, ALU, name="locker", split=15)
        for z in (r.arch1 + 0.6,):
            m.box("trim", x - 2.4, 3.0, z, x + 2.4, y - DECK - 0.4, z + 0.3, M.rubber, name="mud_flap")
        m.box("trim", x - 2.6, y - DECK - 0.5, r.arch0, x + 2.6, y - DECK - 0.1, r.arch1, M.black, name="mudguard", split=15)
        lamp(m, q * (W - 1.6), y - 0.5, L + 0.02, 1.0, 0.45, 1)
    ribs = M.on(M.flat((112, 116, 124), 0.10), M.slats((116, 120, 128), (82, 85, 92), 3.0, 0.4, vertical=False))
    for a, c in ((z0, (z0 + L) / 2), ((z0 + L) / 2, L - 3.0)):
        m.box("trim", -W + 0.9, y - DECK, a, W - 0.9, y, c, {"*": M.steel, "up": ribs}, name="flatbed", split=15)
    m.panel("trim", [(-W + 0.9, y, L - 3.0), (W - 0.9, y, L - 3.0), (W - 0.9, y - 0.9, L + 0.4), (-W + 0.9, y - 0.9, L + 0.4)], M.on(M.steel, M.hazard((230, 180, 40), (60, 62, 68), 2.5)), out=(0, 1, 0), back=M.steel, name="deck_tail")
    m.panel("trim", [(-W + 0.9, y - DECK, L - 3.0), (W - 0.9, y - DECK, L - 3.0), (W - 0.9, y - 1.3, L + 0.4), (-W + 0.9, y - 1.3, L + 0.4)], M.steel, out=(0, -1, 0), name="deck_tail")
    # the headboard and the winch at its foot
    top = s.eave - 2.0
    for x in (-W + 1.6, -W * 0.4, W * 0.4, W - 1.6):
        m.box("trim", x - 0.6, y, z0 + 0.2, x + 0.6, top, z0 + 1.4, M.black, name="headboard", split=15)
    for yy in (y + 2.0, (y + top) / 2, top - 0.5):
        m.box("trim", -W + 1.0, yy - 0.5, z0 + 0.2, W - 1.0, yy + 0.5, z0 + 1.4, M.black, name="headboard", split=15)
    for q in (-1, 1):
        m.box("lights", q * (W - 2.6) - 1.2, top - 0.1, z0 + 0.3, q * (W - 2.6) + 1.2, top + 1.5, z0 + 1.3, CLEAR, name="work_lamp")
        lamp(m, q * W * 0.36, top - 1.7, z0 + 1.35, 1.2, 0.55, 1)
    P.tube(m, "trim", (-3.0, y + 1.6, z0 + 3.4), (3.0, y + 1.6, z0 + 3.4), 1.1, M.on(M.steel, M.slats((168, 171, 178), (104, 107, 114), 0.45, 0.25, vertical=True)), 12, "winch_drum")
    for q in (-1, 1):
        P.tube(m, "trim", (q * 3.0, y + 1.6, z0 + 3.4), (q * 3.5, y + 1.6, z0 + 3.4), 1.6, BLACK, 12, "winch_flange", "rbfl")
        m.box("trim", q * 3.8 - 0.3, y, z0 + 2.0, q * 3.8 + 0.3, y + 2.4, z0 + 4.8, M.iron, name="winch_cheek")
    m.box("trim", 4.1, y + 0.6, z0 + 2.4, 6.4, y + 2.6, z0 + 4.4, RED, name="winch_motor")
    m.box("trim", -s.W * 0.88, 7.3, L - 5.0, s.W * 0.88, 7.8 + r.hi - r.lo + 0.5, L - 4.2, ALU, name="lamp_bar", split=15)
    m.box("trim", -s.W * 0.42, s.rail - 2.0, L - 4.6, s.W * 0.42, y - DECK, L - 4.0, M.iron, name="bumper_beam", split=15)


# ---------------------------------------------------------------- bumpers

def bumper_front_push(m, f):
    """A smooth bumper with a steel frame ahead of it, for moving what won't move. The lamps in it flash."""
    s, z = f.size, -f.len
    k = s.W / 14
    y = s.sill + 1.0
    front_wrap(m, f, y, y + 2.6, 1.0, M.flat((46, 47, 51), 0.05), "trim")
    steel, x, zz = M.flat((26, 27, 30), 0.05), s.W * 0.40, z - 2.9 * k
    top = min(f.hi + 0.6, y + 9.6 * k)
    for q in (-1, 1):
        m.rod("trim", (q * x, y - 0.4, zz), (q * x, top - 1.6, zz), (0.7, 0.9), steel, "push_upright")
        m.rod("trim", (q * x, top - 1.6, zz), (q * x * 0.82, top, zz + 0.5), (0.7, 0.9), steel, "push_upright")
        m.rod("trim", (q * x, y + 1.0, zz), (q * x, y + 1.0, z + 0.3), (0.6, 0.6), steel, "push_arm")
        m.box("trim", q * x - 0.55, y + 0.6, zz - 1.15, q * x + 0.55, top - 2.2, zz - 0.8, M.rubber, name="push_rubber")
        # wings round the lamps
        m.rod("trim", (q * x, y + 2.4, zz), (q * s.W * 0.84, y + 2.4, z - 1.2), 0.42, steel, "push_wing", square=False)
        m.rod("trim", (q * x, top - 2.4, zz), (q * s.W * 0.84, y + 2.4, z - 1.2), 0.42, steel, "push_wing", square=False)
        lamp(m, q * x * 0.48, y + 3.4 * k + 0.6, zz - 0.2, 1.3 * k, 0.55 * k, -1, LED)
    for yy in (y + 0.4, y + 3.4 * k + 0.6, top - 1.7):
        m.box("trim", -x, yy - 0.6, zz - 0.35, x, yy + 0.6, zz + 0.45, steel, name="push_bar", split=15)
    P.plate(m, 0, y + 0.8, zz - 0.55, w=5.4, h=2.4)


def bumper_front_fire(m, f):
    """Chrome, as deep as a doorstep, with tread plate on top, a trough for a hose and a lamp in each corner."""
    s, z = f.size, -f.len
    k = s.W / 14
    y0, y1 = s.sill + 0.4, s.sill + 0.4 + 3.6 * k
    d, w = 4.6 * k, s.W + 0.3
    c = 2.0 * k  # its corners, cut off
    pts = [(-w, z + 1.6), (-w, z - d + c), (-w + c, z - d), (w - c, z - d), (w, z - d + c), (w, z + 1.6)]
    for (xa, za), (xb, zb) in zip(pts, pts[1:]):
        out = ((xa + xb) / 2, 0, -1 if abs(za - zb) < 0.01 or abs(xa - xb) > 0.01 else 0)
        if abs(za - zb) < 0.01:
            out = (0, 0, -1)
        m.panel("trim", [(xa, y0, za), (xa, y1, za), (xb, y1, zb), (xb, y0, zb)], M.chrome, out=out, back=M.steel, name="fire_bumper")
    for q in (-1, 1):
        half_ = [(0, z + 1.6), (0, z - d), (q * (w - c), z - d), (q * w, z - d + c), (q * w, z + 1.6)]
        m.panel("trim", [(x, y1, zz) for x, zz in half_], TREAD, out=(0, 1, 0), name="fire_bumper_top")
        m.panel("trim", [(x, y0, zz) for x, zz in half_], M.steel, out=(0, -1, 0), name="fire_bumper_foot")
        lamp(m, q * (w - c - 1.7 * k), (y0 + y1) / 2, z - d - 0.02, 1.3 * k, 0.7 * k, -1)
        P.tow_hook(m, q * s.W * 0.36, y0 + 0.7, z - d - 0.3, M.chrome)
    m.box("trim", -3.4 * k, y1, z - d + 0.7, 3.4 * k, y1 + 0.9, z - 0.8, ALU, name="hose_trough", split=15)
    m.box("trim", -3.0 * k, y1 + 0.5, z - d + 1.0, 3.0 * k, y1 + 1.4, z - 1.1, CANVAS, name="hose")
    m.box("trim", 1.4 * k, y1 + 1.3, z - d + 1.2, 2.4 * k, y1 + 1.9, z - 1.4, BRASS, name="hose_nozzle")
    m.box("trim", -2.2 * k, y0 + 0.5, z - d - 0.1, 2.2 * k, y1 - 0.5, z - d + 0.1, M.slats((60, 62, 68), (14, 14, 16), 0.75, 0.3), name="siren_grille")
    P.plate(m, 0, y0 + 1.2, z - d - 0.45, w=5.0, h=2.0)


def bumper_rear_chevron(m, r):
    """A step across the back in red and yellow stripes, with a lamp in each corner."""
    s, z = r.size, r.len
    y0, k = s.sill + 0.6, s.W / 14
    y1 = y0 + 2.6 * k
    m.box("trim", -s.W - 0.1, y0, z + 0.1, s.W + 0.1, y1, z + 2.4 * k, {"*": BLACK, "up": TREAD, "south": chevrons(size=2.0)}, name="chevron_bumper", split=15)
    for q in (-1, 1):
        lamp(m, q * (s.W - 1.8 * k), (y0 + y1) / 2, z + 2.4 * k, 1.1 * k, 0.55 * k, 1)
        m.box("trim", q * s.W * 0.42 - 0.6, y0 - 0.5, z - 0.8, q * s.W * 0.42 + 0.6, y0 + 0.8, z + 1.0, M.iron, name="bumper_iron")
        P.tow_hook(m, q * s.W * 0.5, y0, z + 2.4 * k, M.chrome)
    P.plate(m, 1, (y0 + y1) / 2, z + 2.4 * k + 0.4, w=5.4, h=2.4)


# ---------------------------------------------------------------- fire pumps, and what they squirt with

def floor_(r):
    """How high the floor of a pickup's bed is behind that cab."""
    s = r.size
    return deck_y(s) if s.id == "h" else s.floor + (2.2 if s.tall else 1.6)


def skid(r):
    """Where a skid pump stands: half its width, how high it is from and to, and from where to where."""
    s = r.size
    w = min(s.W - 5.0, 8.6) if s.id != "h" else 11.0
    y0 = floor_(r)
    y1 = max(s.belt + 4.4, s.r + r.R + 7.6)
    z0 = 2.4 + r.sleeper + (4.6 if s.id == "h" else 0.0)
    return w, y0, y1, z0, min(r.len - 2.0, z0 + (13.0 if s.id != "h" else 17.0))


def dial(m, x, y, z, r, ax, d):
    c = (0, 0, 0)
    P.tube(m, "trim", (x, y, z), (x + (d * 0.3 if ax == 0 else 0), y, z + (d * 0.3 if ax == 2 else 0)), r + 0.15, M.chrome, 10, "gauge_rim", "grim%s%s" % (ax, r))

    def face(F, rgba):
        a, b = F.a - F.w / 2, F.b - F.h / 2
        rgba[..., :3] = (240, 242, 245)
        rr, t = np.hypot(a, b), np.arctan2(b, a)
        rgba[(rr > r * 0.7) & (np.floor(t / math.pi * 8) % 2 == 0), :3] = (60, 62, 68)
        rgba[(np.abs(a - b) < 0.2) & (a < 0.1), :3] = (210, 40, 36)
    P.roundel(m, "trim", (x + (d * 0.34 if ax == 0 else 0), y, z + (d * 0.34 if ax == 2 else 0)), ax, d, r, face, "gauge", "gface%s%s" % (ax, r))


def outlet(m, x, y, z, d, r=0.85, cap=True):
    """A brass coupling for a hose, out of the side."""
    P.tube(m, "trim", (x, y, z), (x + d * 1.0, y, z), r, BRASS, 10, "outlet", "outl%s" % r)
    if cap:
        P.tube(m, "trim", (x + d * 0.9, y, z), (x + d * 1.4, y, z), r + 0.2, M.chrome, 10, "outlet_cap", "outc%s" % r)


def pumper_skid(m, r):
    """A white tank, a little engine and pump on the back of it, and a reel of red hose: it drops into anything with a bed."""
    w, y0, y1, z0, z1 = skid(r)
    s = r.size
    m.box("trim", -w - 0.6, y0, z0, w + 0.6, y0 + 0.8, z1, M.iron, name="skid", split=15)
    zt = z0 + (z1 - z0) * 0.60
    tank = M.on(M.flat((226, 230, 236), 0.05), M.slats((230, 234, 240), (196, 202, 212), 2.5, 0.25))
    m.box("trim", -w, y0 + 0.8, z0 + 0.4, w, y1 - 0.8, zt, tank, name="water_tank", split=15)
    m.box("trim", -w + 0.6, y1 - 0.8, z0 + 0.9, w - 0.6, y1 - 0.2, zt - 0.5, tank, name="water_tank", split=15)
    P.tube(m, "trim", (-w * 0.55, y1 - 0.4, z0 + 2.2), (-w * 0.55, y1 + 0.5, z0 + 2.2), 1.2, RED, 12, "tank_lid")
    m.box("trim", w * 0.86, y0 + 2.0, zt, w * 0.96, y1 - 2.0, zt + 0.18, M.on(M.flat((120, 180, 226), 0.0), M.slats((130, 190, 236), (60, 110, 160), 1.0, 0.16)), name="tank_sight")
    # the pump, its engine and a reel
    zp = (zt + z1) / 2
    hz = max(1.2, (z1 - zt) / 2 - 0.6)
    m.box("trim", -w + 0.4, y0 + 0.8, zp - hz, -w * 0.18, y1 - 4.6, zp + hz, RED, name="pump_engine")
    P.tube(m, "trim", (-w * 0.60, y1 - 4.6, zp), (-w * 0.60, y1 - 3.6, zp), min(1.6, hz), BLACK, 10, "pump_filter")
    R = min(3.0, (y1 - y0 - 1.6) / 2, hz + 1.0)
    yr = y1 - R - 0.4
    P.tube(m, "trim", (0.2, yr, zp), (w - 0.6, yr, zp), R * 0.86, M.on(M.flat((196, 40, 38), 0.03), M.slats((206, 46, 42), (138, 22, 22), 0.75, 0.3, vertical=True)), 14, "hose_reel")
    for x in (0.0, w - 0.4):
        P.tube(m, "trim", (x - 0.2, yr, zp), (x + 0.2, yr, zp), R, M.chrome, 14, "reel_flange", "rflange")
        m.box("trim", x - 0.35, y0 + 0.8, zp - 0.5, x + 0.35, yr, zp + 0.5, BLACK, name="reel_stand")
    m.box("trim", -w * 0.95, y1 - 3.4, z1 - 0.9, -w * 0.14, y1 - 0.6, z1 - 0.5, ALU, name="pump_panel")
    for i, x in enumerate((-w * 0.72, -w * 0.36)):
        dial(m, x, y1 - 2.0, z1 - 0.55, 0.85, 2, 1)
    m.box("trim", -w * 0.8, y0 + 1.4, zp + hz - 0.1, -w * 0.5, y0 + 2.8, z1 + 0.2, BRASS, name="outlet")
    m.box("trim", 0.4, y0 + 0.8, z1 - 1.2, w - 0.8, y0 + 1.6, z1 - 0.4, M.steel, name="skid_step")


def pumper_midship(m, r):
    """The works: a pump the engine drives, a wall of gauges each side, and couplings enough to water a village. It stands in a pumper body's gap."""
    s = r.size
    z0, z1 = bay(r)
    k, W = s.W / 15, s.W - 0.15
    low = s.sill + (0.6 if s.id != "h" else -3.0) + 0.85
    top = round(s.belt + (s.eave - s.belt) * 0.38, 2)
    a, c = z0 + 0.85, z1 - 0.05
    zm = (a + c) / 2
    m.box("trim", -W, low, a, W, top + 1.2 * k, c, {"*": BLACK, "up": TREAD, "east": ALU, "west": ALU}, name="pump_panel", split=15)
    for q in (-1, 1):
        x = q * W
        h = top - low
        dial(m, x, low + h * 0.86, zm - 1.6 * k, 1.05 * k, 0, q)
        dial(m, x, low + h * 0.86, zm + 1.6 * k, 1.05 * k, 0, q)
        for i in range(4):
            dial(m, x, low + h * 0.66, a + (c - a) * (i + 0.5) / 4, 0.55 * k, 0, q)
        for i, col_ in enumerate(((206, 40, 36), (44, 128, 72), (240, 186, 34), (40, 92, 200))):  # its valves' handles
            z = a + (c - a) * (i + 0.5) / 4
            m.box("trim", *span(q, W, W + 0.9)[:1], low + h * 0.50, z - 0.12, span(q, W, W + 0.9)[1], low + h * 0.50 + 0.25, z + 0.12, M.chrome, name="valve")
            m.box("trim", *span(q, W + 0.7, W + 1.1)[:1], low + h * 0.50 - 0.2, z - 0.45, span(q, W + 0.7, W + 1.1)[1], low + h * 0.50 + 0.45, z + 0.45, M.flat(col_, 0.03), name="valve_grip")
        for dz in (-1.7 * k, 1.7 * k):
            outlet(m, x, low + h * 0.32, zm + dz, q, 0.8 * k)
        outlet(m, x, low + h * 0.12 + 0.3, zm, q, 1.25 * k)
        m.box("trim", *span(q, W, W + 0.3)[:1], top - 0.1, a + 0.4, span(q, W, W + 0.3)[1], top + 0.7 * k, c - 0.4, CLEAR, name="panel_lamp")
    # the hoses that lie across the top
    for i, col_ in enumerate(((206, 60, 44), (240, 196, 60))):
        z = a + 0.8 + i * (c - a - 1.0) / 2
        m.box("trim", -W + 1.4, top + 1.2 * k, z, W - 1.4, top + 2.4 * k, z + (c - a - 1.4) / 2, M.slats(col_, tuple(v * 0.7 for v in col_), 1.0, 0.3), name="crosslay", split=15)
    P.tube(m, "trim", (0, top + 1.0 * k, zm), (0, top + 3.2 * k, zm), 1.1 * k, M.chrome, 12, "gun_riser")


def monitor(m, L, r, big):
    """A water gun: what stays still, and the barrel (on `move`), about where it swings, two pixels up."""
    P.tube(m, "trim", (0, -1.8, 0), (0, -0.9, 0), 1.5 * big, M.chrome, 12, "gun_flange")
    P.tube(m, "trim", (0, -0.9, 0), (0, 0.3, 0), 1.0 * big, RED, 12, "gun_swivel")
    m.box("move", -1.2 * big, -0.8 * big, -1.0 * big, 1.2 * big, 0.8 * big, 1.0 * big, RED, name="gun_body")
    for q in (-1, 1):
        P.tube(m, "move", (q * 1.1 * big, 0, 0), (q * 1.6 * big, 0, 0), 0.7 * big, M.chrome, 10, "gun_trunnion", "gtr%s" % big)
    P.lathe(m, "move", (0, 0, 0), [(-L, r * 1.25), (-L + 1.0, r * 1.35), (-L + 1.6, r * 0.8), (-L * 0.45, r), (-1.0, r * 1.15)], 12, M.chrome, "gun_barrel")
    P.roundel(m, "move", (0, 0, -L + 0.15), 2, -1, r * 1.1, M.void, "gun_mouth")
    m.ring("move", (0, 0, -L + 0.4), r * 1.05, r * 1.45, 0.5, 12, RED, 2, "gun_nozzle", "gnoz%s" % big)
    for q in (-1, 1):
        m.rod("move", (q * 0.8 * big, 0.2, 0.8 * big), (q * 1.5 * big, 0.6, 3.6 * big), 0.26, BLACK, "gun_handle", square=False)
    m.rod("move", (-1.5 * big, 0.6, 3.6 * big), (1.5 * big, 0.6, 3.6 * big), 0.26, BLACK, "gun_handle", square=False)


def gun_deck(m):
    """A brass-lunged monitor on a pipe up out of the pump, to see over the cab: whoever's on it can knock a chicken off a barn at fifty paces."""
    monitor(m, 8.6, 0.95, 1.2)
    P.tube(m, "trim", (0, -14.0, 0), (0, -1.8, 0), 0.9, M.chrome, 12, "gun_riser")
    for y in (-12.0, -6.4):
        P.tube(m, "trim", (0, y, 0), (0, y + 1.0, 0), 1.25, RED, 12, "gun_coupling", "gcoup")


def gun_bumper(m):
    """Out on the front bumper, and aimed from the seat."""
    monitor(m, 6.0, 0.7, 0.85)


# ---------------------------------------------------------------- in the back, for whoever's hurt or under arrest: zero is the floor behind the bulkhead

def bed_len(r):
    return min(25.0, r.len - 1.6)


def cot(m, r, x=0.0, sheet=(238, 240, 244), pad=(44, 86, 168)):
    """A stretcher on its own wheels, with its head to the front."""
    L, z0 = bed_len(r), 0.8
    y = 4.4
    yellow = M.flat((244, 196, 40), 0.04)
    for q in (-1, 1):
        m.rod("trim", (x + q * 3.6, y - 0.4, z0), (x + q * 3.6, y - 0.4, z0 + L), 0.34, yellow, "cot_rail", square=False)
        for a, c in ((z0 + L * 0.18, z0 + L * 0.62), (z0 + L * 0.82, z0 + L * 0.38)):
            m.rod("trim", (x + q * 3.2, y - 0.5, a), (x + q * 3.2, 1.2, c), 0.28, yellow, "cot_leg", square=False)
        for z in (z0 + L * 0.16, z0 + L * 0.84):
            P.tube(m, "trim", (x + q * 3.2 - 0.35, 0.8, z), (x + q * 3.2 + 0.35, 0.8, z), 0.8, M.rubber, 8, "cot_wheel", "cotw")
            m.rod("trim", (x + q * 3.2, 0.8, z), (x + q * 3.2, 1.6, z), 0.3, M.steel, "cot_wheel", square=False)
        m.rod("trim", (x + q * 3.7, y + 2.4, z0 + L * 0.36), (x + q * 3.7, y + 2.4, z0 + L * 0.66), 0.2, M.chrome, "cot_side", square=False)
        for z in (z0 + L * 0.36, z0 + L * 0.66):
            m.rod("trim", (x + q * 3.7, y, z), (x + q * 3.7, y + 2.4, z), 0.2, M.chrome, "cot_side", square=False)
    m.box("trim", x - 3.4, y - 0.3, z0 + 0.2, x + 3.4, y + 0.9, z0 + L - 0.2, M.flat(pad, 0.04), name="cot_pad", split=15)
    m.box("trim", x - 2.8, y + 0.9, z0 + 0.6, x + 2.8, y + 2.0, z0 + 5.0, M.flat(sheet, 0.02), name="cot_pillow")
    m.box("trim", x - 3.45, y + 0.4, z0 + L * 0.68, x + 3.45, y + 1.15, z0 + L - 0.6, M.on(M.flat((206, 214, 226), 0.04), M.slats((206, 214, 226), (180, 190, 206), 2.0, 0.3)), name="cot_blanket", split=15)
    for z in (z0 + L * 0.34, z0 + L * 0.60):
        m.box("trim", x - 3.5, y + 0.86, z - 0.4, x + 3.5, y + 1.0, z + 0.4, BLACK, name="cot_strap")


def rescue_stretcher(m, r):
    """Room for one, lying down. Strap them in: the driver's in a hurry."""
    cot(m, r)


def rescue_life_support(m, r):
    """A stretcher with a wall of machines that go beep, two bottles of oxygen and a drip."""
    cot(m, r, 0.0, pad=(196, 44, 44))
    L = bed_len(r)
    x = min(r.size.W - 4.4, 6.4)
    m.box("trim", -x - 1.4, 0, 0.6, -x + 1.6, 8.6, 8.6, WHITE, name="machine_rack")

    def trace(F, rgba):
        rgba[..., :3] = (12, 26, 20)
        u = F.a / F.w
        v = F.b / F.h
        y = 0.5 + np.where(np.abs(np.mod(u * 3, 1) - 0.5) < 0.08, 0.32 * np.sign(np.mod(u * 3, 1) - 0.5), 0.0)
        rgba[np.abs(v - y) < 0.07, :3] = (80, 246, 120)
    m.box("lights", -x + 1.55, 5.0, 1.2, -x + 1.75, 8.0, 5.0, trace, name="monitor")
    m.box("trim", -x + 1.55, 5.0, 5.6, -x + 1.75, 8.0, 8.0, M.on(GREY, M.dots((226, 60, 50), [(0.25, 0.3), (0.75, 0.3)], 0.35), M.dots((70, 210, 110), [(0.25, 0.7), (0.75, 0.7)], 0.35)), name="monitor_keys")
    m.box("trim", -x - 1.2, 8.6, 1.0, -x + 1.4, 10.4, 4.0, M.flat((240, 150, 40), 0.04), name="shock_box")
    for z in (10.2, 12.6):
        P.tube(m, "trim", (-x, 0.2, z), (-x, 7.4, z), 1.05, M.flat((52, 132, 84), 0.04), 12, "oxygen", "oxy")
        P.tube(m, "trim", (-x, 7.4, z), (-x, 8.4, z), 0.5, BRASS, 8, "oxygen_valve", "oxyv")
    m.rod("trim", (x * 0.72, 0, 3.0), (x * 0.72, 13.0, 3.0), 0.22, M.chrome, "drip_stand", square=False)
    m.box("trim", x * 0.72 - 0.9, 10.2, 2.7, x * 0.72 + 0.9, 12.8, 3.3, M.glass((190, 220, 240), 200), name="drip_bag")


def rescue_first_aid(m):
    """A white locker of bandages, splints and good intentions. It sees to everybody aboard, a little at a time."""
    m.box("trim", -4.0, 0.0, 0.8, 4.0, 6.6, 4.2, WHITE, name="aid_locker")

    def door(F, rgba):
        rgba[..., :3] = (238, 240, 243)
        rgba[np.abs(F.a - F.w / 2) < 0.14, :3] = (150, 156, 166)
    sh = M.Sheet("xy", -5, 0, 5, 8, sides=1)
    heart(sh, 0.0, 3.6, 0.46, (34, 92, 204))
    m.box("trim", -3.8, 0.3, 4.15, 3.8, 6.3, 4.35, {"*": WHITE, "south": M.on(door, sh)}, name="aid_door")
    for q in (-1, 1):
        m.box("trim", q * 0.6 - 0.2, 2.6, 4.3, q * 0.6 + 0.2, 4.0, 4.6, M.chrome, name="aid_handle")
    m.box("trim", -3.2, 6.6, 1.2, 0.4, 8.4, 3.8, M.flat((206, 44, 42), 0.04), name="aid_bag")
    m.box("trim", -2.0, 8.4, 2.2, -0.8, 8.8, 2.8, BLACK, name="aid_bag_handle")
    P.tube(m, "trim", (1.4, 7.3, 2.5), (3.6, 7.3, 2.5), 0.7, WHITE, 10, "bandage")


def rescue_cell(m, h):
    """A bench, a floor drain, and bars. Nobody's ever said it was comfortable."""
    w, d = 6.8, 11.0
    steel = M.brushed((150, 154, 162), 0.08)
    m.box("trim", -w, 0, 0.6, w, 0.5, 0.6 + d, M.tread_plate((120, 124, 132)), name="cell_floor")
    m.box("trim", -w, 0.5, 0.6, w, h, 1.0, steel, name="cell_wall", split=15)
    m.box("trim", -w + 0.4, 0.5, 1.0, w - 0.4, 4.6, 4.8, steel, name="cell_bench")
    for q in (-1, 1):
        for i in range(6):
            z = 1.0 + (d - 0.8) * (i + 0.5) / 6
            m.rod("trim", (q * w, 0.5, z), (q * w, h, z), 0.24, M.steel, "cell_bar", square=False, share="cbar")
        for y in (0.7, h - 0.2):
            m.rod("trim", (q * w, y, 0.8), (q * w, y, 0.6 + d), 0.32, M.steel, "cell_frame")
    for i in range(9):
        x = -w + 2 * w * (i + 0.5) / 9
        m.rod("trim", (x, 0.5, 0.6 + d), (x, h, 0.6 + d), 0.24, M.steel, "cell_bar", square=False, share="cbar")
    if h > 20:  # (with nothing else over it, it has a lid)
        for i in range(8):
            x = -w + 2 * w * (i + 0.5) / 8
            m.rod("trim", (x, h - 0.2, 0.8), (x, h - 0.2, 0.6 + d), 0.24, M.steel, "cell_bar", square=False, share="clid")
        m.rod("trim", (-w, h - 0.2, 0.8), (w, h - 0.2, 0.8), 0.32, M.steel, "cell_frame")
    for y in (0.7, 7.3, h - 0.2):
        m.rod("trim", (-w, y, 0.6 + d), (w, y, 0.6 + d), 0.32, M.steel, "cell_frame")
    m.box("trim", 1.6, 6.3, 0.4 + d, 3.6, 8.3, 1.0 + d, BRASS, name="cell_lock")


# ---------------------------------------------------------------- radar, on the dashboard: zero is its top

def screen_(lines, bg=(10, 16, 30)):
    def f(F, rgba):
        rgba[..., :3] = bg
        for a0, b0, a1, b1, c in lines:
            rgba[(F.a > a0 * F.w) & (F.a < a1 * F.w) & (F.b > b0 * F.h) & (F.b < b1 * F.h), :3] = c
    return f


def radar_gun(m):
    """A box that hums at 35 gigahertz, and a red number everybody's afraid of."""
    m.box("trim", -2.0, 0.2, -0.6, 2.0, 2.0, 1.0, BLACK, name="radar_box")
    m.box("trim", -1.6, 0.0, -0.4, 1.6, 0.3, 0.8, GREY, name="radar_foot")
    for x0, x1, c in ((-1.8, -0.7, (255, 60, 40)), (-0.55, 0.55, (255, 60, 40)), (0.7, 1.8, (80, 240, 110))):
        m.box("lights", x0, 0.7, 0.95, x1, 1.6, 1.08, M.on(M.flat((20, 10, 10), 0.0, edged=False), screen_([(0.12, 0.12, 0.38, 0.88, c), (0.58, 0.12, 0.84, 0.88, c)], (24, 12, 12))), name="radar_digits")
    P.tube(m, "trim", (0, 2.9, -2.4), (0, 2.9, 0.4), 1.05, GREY, 12, "radar_horn")
    P.roundel(m, "trim", (0, 2.9, -2.46), 2, -1, 0.95, BLACK, "radar_horn")
    m.box("trim", -0.3, 1.9, -1.0, 0.3, 2.4, -0.4, GREY, name="radar_neck")


def radar_plates(m):
    """A laptop on an arm that reads every plate it sees, and knows who hasn't paid."""
    m.rod("trim", (0, 0, 0.4), (0, 1.0, 1.2), 0.35, BLACK, "laptop_arm")
    m.box("trim", -2.7, 1.0, 0.2, 2.7, 1.4, 3.6, {"*": BLACK, "up": M.on(GREY, M.slats((74, 77, 84), (38, 39, 43), 0.5, 0.2))}, name="laptop")
    m.panel("trim", [(-2.7, 1.4, 0.2), (2.7, 1.4, 0.2), (2.7, 5.0, -0.9), (-2.7, 5.0, -0.9)], BLACK, out=(0, 0.3, 1), back=BLACK, name="laptop_lid")
    blue, white, green = (52, 120, 230), (230, 234, 240), (76, 220, 120)
    m.panel("lights", [(-2.45, 1.62, 0.18), (2.45, 1.62, 0.18), (2.45, 4.8, -0.80), (-2.45, 4.8, -0.80)],
            screen_([(0.06, 0.06, 0.94, 0.2, blue), (0.08, 0.3, 0.5, 0.5, white), (0.08, 0.58, 0.6, 0.66, green), (0.08, 0.74, 0.44, 0.82, white), (0.66, 0.3, 0.92, 0.82, (60, 74, 96))]), out=(0, 0.3, 1), name="laptop_screen")
    P.tube(m, "trim", (3.4, 0.6, -1.6), (3.4, 0.6, 0.4), 0.7, WHITE, 10, "plate_camera")
    P.roundel(m, "trim", (3.4, 0.6, -1.66), 2, -1, 0.5, M.void, "plate_camera")


# ---------------------------------------------------------------- tow gear, at the tail: as custom_addons.py's

def tow_wheel_lift(m):
    """Just the arm, from under the back: it'll go on what has no room for a boom."""
    from custom_addons import YELLOW as Y, cradle_arm
    cradle_arm(m, M.black)
    m.box("trim", -3.0, 3.0, -6.4, 3.0, 6.8, -1.0, M.iron, name="lift_box")
    for q in (-1, 1):
        m.rod("trim", (q * 2.2, 6.0, -2.4), (q * 1.2, 4.4, 5.0), 0.55, M.chrome, "lift_ram", square=False)
        m.box("trim", q * 10.6 - 0.8, 4.6, 11.4, q * 10.6 + 0.8, 7.4, 13.0, Y, name="lift_post")
        m.box("lights", q * 10.6 - 0.6, 7.4, 11.6, q * 10.6 + 0.6, 8.6, 12.8, AMBER, name="lift_lamp")


def tow_rotator(m):
    """Fifty tons of boom on a turntable, and two winches: it picks up what picks other things up."""
    from custom_addons import CABLE, drum
    P.tube(m, "trim", (0, 13.0, -17.0), (0, 15.6, -17.0), 7.2, BLACK, 18, "turntable")
    P.tube(m, "body", (0, 15.6, -17.0), (0, 17.6, -17.0), 6.4, M.paint, 18, "turntable_ring")
    for q in (-1, 1):
        m.box("body", q * 4.4 - 1.0, 17.6, -21.4, q * 4.4 + 1.0, 27.4, -14.2, M.paint_edged, name="rotator_cheek", split=15)
        m.rod("trim", (q * 3.0, 19.0, -13.6), (q * 2.4, 30.0, -3.0), 1.0, M.chrome, "rotator_ram", square=False)
        P.tube(m, "trim", (q * 5.4, 25.4, -18.4), (q * 5.8, 25.4, -18.4), 1.7, M.chrome, 12, "rotator_pin", "rpin")
    a, c, e = (0, 25.4, -18.4), (0, 36.0, 0.4), (0, 40.8, 9.0)
    m.rod("body", a, c, (2.3, 1.9), M.paint, "rotator_boom")
    m.rod("trim", (0, 34.2, -2.8), e, (1.7, 1.4), M.chrome, "rotator_slide")
    m.rod("body", (0, 28.0, -13.6), (0, 30.4, -9.4), (2.5, 2.1), M.on(M.paint, M.hazard((240, 186, 34), (30, 30, 33), 2.0)), "rotator_band")
    P.tube(m, "trim", (-2.0, 41.4, 9.6), (2.0, 41.4, 9.6), 1.5, M.iron, 12, "boom_sheave")
    for q in (-1, 1):
        m.rod("trim", (q * 1.0, 41.0, 11.0), (q * 1.0, 22.6, 11.0), 0.2, CABLE, "boom_cable")
        m.ring("trim", (q * 1.0, 20.8, 11.0), 0.8, 1.6, 0.35, 10, RED, 0, "boom_hook", "rhook", start=-60, arc=250)
        m.box("trim", q * 1.0 - 0.7, 21.8, 10.2, q * 1.0 + 0.7, 23.2, 11.8, YELLOW, name="boom_block")
    drum(m, 21.0, -21.6, 2.6, 1.3, CABLE)
    drum(m, 24.6, -22.4, 2.6, 1.3, CABLE, "winch_drum")
    # what it lifts by, and legs it stands on while it does
    m.box("trim", -1.8, 2.8, -10.0, 1.8, 5.4, 9.0, YELLOW, name="lift_arm", split=15)
    m.box("trim", -11.6, 2.6, 11.8, 11.6, 4.8, 13.8, YELLOW, name="lift_crossbar", split=15)
    for q in (-1, 1):
        m.box("trim", q * 8.0 - 0.9, 3.0, 9.6, q * 8.0 + 0.9, 7.0, 16.0, M.iron, name="lift_fork")
        m.box("trim", q * 11.4 - 1.5, 6.2, -5.6, q * 11.4 + 1.5, 13.2, -2.4, YELLOW, name="outrigger", split=15)
        m.box("trim", q * 11.4 - 0.9, 3.4, -4.9, q * 11.4 + 0.9, 6.4, -3.1, M.chrome, name="outrigger_leg")
        m.box("trim", q * 11.4 - 2.0, 2.8, -6.0, q * 11.4 + 2.0, 3.5, -2.0, M.iron, name="outrigger_foot")
        lamp(m, q * 4.4, 26.4, -14.2, 0.9, 0.6, 1)


# ---------------------------------------------------------------- lettering, and the antenna that comes with it: zero is the foot of the windshield, on the right

def whip(m, h, tip=None, coil=True):
    P.tube(m, "trim", (0, -0.4, 0), (0, 0.3, 0), 0.55, BLACK, 8, "antenna_foot")
    m.box("trim", -0.35, -0.4, 0.0, 0.35, -0.1, 1.3, M.steel, name="antenna_bracket")  # (to the firewall: a fender hides it)
    if coil:
        P.tube(m, "trim", (0, 0.3, 0), (0, 1.8, 0), 0.32, M.on(M.steel, M.slats((180, 183, 190), (70, 72, 78), 0.3, 0.12)), 8, "antenna_coil")
    m.rod("trim", (0, 1.0, 0), (0, h, h * 0.10), 0.12, BLACK, "antenna")
    if tip is not None:
        m.box("trim", -0.35, h - 0.2, h * 0.10 - 0.35, 0.35, h + 0.5, h * 0.10 + 0.35, tip, name="antenna_tip")


def graphics_police(m):
    """White doors, a badge on each, and a number on the roof for the helicopter you haven't got."""
    whip(m, 15.0)


def graphics_fire(m):
    """A white belt all the way round with gold either side of it, and your company's number."""
    whip(m, 11.0, RED)


def graphics_rescue(m):
    """Checks in blue and yellow, hearts, and the word backward on the hood so that mirrors read it right."""
    whip(m, 12.0, M.flat((40, 92, 214), 0.03))


def graphics_tow(m):
    """Diagonal stripes, a phone number, and 24 HOURS in letters nobody can miss."""
    whip(m, 9.0, YELLOW)
    m.box("trim", -0.5, 0.2, 0.7, 0.5, 1.2, 1.7, BLACK, name="cb_box")


# ---------------------------------------------------------------- where it all goes

def places(f):
    """{slot: [...]}, as in custom_dims.places."""
    s, fr, c, r = f.size, f.front, f.cabin, f.rear
    at = lambda x, y, z, turned=False, mirrored=False, v="": (v, round(float(x), 3), round(float(y), 3), round(float(z), 3), mirrored, turned)
    front = lambda x, y, z: (fr.bend(np.array([[x, y, z]], float))[0] if fr.bend is not None else (x, y, z))
    k = s.W / 15
    out = {"beacon_bar": [at(0, s.roof, f.cowl + c.head[0] + (8.6 if c.coach else 3.4 * k + 0.4), v=s.id)],
           "visor_bar": [at(0, c.head[1] - 0.2, f.cowl + c.head[0] + 0.5, v=s.id)]}
    # sirens: on the left fender, as an air horn's on the right one; behind the grille's foot; and under the nose
    x, y, z = front(-s.W * 0.72, fr.deck(-3.4), -3.4)
    out["siren"] = [at(x, y, z + f.cowl)]
    if fr.open:  # beside the hood, bolted to the firewall
        out["siren"] = [at(-s.W * 0.94, s.belt - 0.6, f.cowl - 3.4)]
    if fr.flat:
        out["siren"] = [at(-s.xr * 0.55, s.roof - 0.1, f.cowl + c.head[0] + (14.6 if c.coach else 11.2))]
    x, y, z = front(0, fr.lo - 1.0, -fr.len)
    out["siren_front"] = [at(x, y, z + f.cowl - 0.4)]
    out["siren_under"] = [at(0, s.sill + 0.4, f.nose + 5.4)]
    # pumps, and guns on them
    if goes("pumper_skid", r):  # (a frame with no such place takes no pump, and so no gun)
        out["fire_pump"] = [at(0, 0, f.bulk, v=r.id)]
        w, y0, y1, z0, z1 = skid(r)
        out["gun_skid"] = [at(0, s.roof + 2.6, f.bulk + z0 + 5.0)]
    if goes("pumper_midship", r):
        z0, z1 = bay(r)
        out["gun_midship"] = [at(0, s.roof + 2.6, f.bulk + (z0 + z1) / 2 + 0.4)]
    x, y, z = front(0, s.sill + 0.4 + 3.6 * s.W / 14, -fr.len)
    out["gun_bumper"] = [at(0, y + 2.8, z + f.cowl - 2.4)]
    # what's in the back: on the floor of a wagon or a van, or up in an ambulance's box
    out["rescue"] = [at(0, s.floor + 0.8, f.bulk, v=r.id)]
    out["rescue_box"] = [at(0, s.r + r.R + 1.0, f.bulk + 1.6, v=r.id)]
    out["radar"] = [at(s.W * 0.30, s.belt + 0.3, f.cowl + 3.4)]
    x, y, z = front(s.W * 0.80, s.belt, -1.0)
    out["graphics"] = [at(x, y + 0.1, z + f.cowl)]
    if fr.open:  # on the cowl's side, ahead of the door
        out["graphics"] = [at(s.W * 0.985, s.belt - 1.4, f.cowl + 0.75)]
    if fr.flat:
        out["graphics"] = [at(s.xr * 0.80, s.roof - 0.5, f.cowl + c.head[0] + 2.0)]
    if r.id in ROLL:
        out["rollback"] = [at(0, deck_top(r), f.bulk + 5.8)]
    return out


KINDS = {"lightbar": "size", "siren": "one", "rear": "rear", "pumper": "rear", "gun": "one", "rescue": "one", "radar": "one", "tow": "one", "graphics": "one"}
PARTS = {k: (KINDS[k.split("_")[0]], v) for k, v in dict(globals()).items() if k.split("_")[0] in KINDS and callable(v) and k not in ("rear_wrap",)}
PARTS |= {k: ("front" if "front" in k else "rear", v) for k, v in dict(globals()).items() if k.startswith("bumper_") and callable(v)}
PARTS |= {k: ("rear", globals()[k]) for k in ("rescue_stretcher", "rescue_life_support")}
PARTS["rescue_cell"] = ("cell", rescue_cell)
