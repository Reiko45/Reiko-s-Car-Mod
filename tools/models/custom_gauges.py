"""Custom cars' gauges: what's on their dashboards, and the extra ones to add. A gauge's face is painted without its needle; the game draws
that, where `dial` says, and it moves. custom.py writes those places beside the mesh, as <variant>.dials.json."""
import math

import numpy as np

import mats as M
import parts as P
from covers import MAIN, hide
from custom_front import CARBON
from kit import S, euler

IVORY, BLACK = ((236, 230, 210), (52, 48, 42), (206, 44, 32)), ((20, 21, 25), (232, 234, 238), (255, 96, 36))
WHITE = ((240, 242, 246), (32, 34, 40), (226, 36, 30))
START, SWEEP = 225.0, 270.0  # a needle at nothing points down to the left, and at the most down to the right


def dial(m, what, c, r, style=BLACK, tilt=0.0, yaw=0.0, rim=None, red=0.8, needle=None, depth=0.35, big=False):
    """A round gauge for `what`, its face about `c`, leaned back by `tilt` degrees and turned by `yaw`; `rim` is what its ring's made of.
    `red` is how far round it's marked in red from."""
    c = np.array(c, float)
    ground, ink, point = style

    def face(F, rgba):
        a, b = F.a - F.w / 2, F.h / 2 - F.b
        rr, th = np.hypot(a, b), np.degrees(np.arctan2(b, a))
        rgba[..., :3] = ground
        t = np.mod(START - th, 360) / SWEEP  # how far round
        ring = (rr > r - (0.46 if r > 1.2 else 0.3)) & (rr < r + 0.03) & (t <= 1.02)
        n = 7 if r > 1.4 else 5 if r > 1 else 3
        near = np.abs(t * (n - 1) - np.round(t * (n - 1))) * SWEEP / (n - 1) * np.pi / 180 * rr < 0.13
        rgba[ring & near, :3] = ink
        rgba[ring & (t >= red) & (rr > r - 0.3), :3] = (222, 40, 34)
        if big:
            rgba[(np.abs(a) < 0.5) & (np.abs(b + r * 0.52) < 0.14), :3] = ink
    with m.placed((-tilt, yaw, 0), tuple(c)):
        if rim is not None:
            P.tube(m, "trim", (c[0], c[1], c[2] - depth), (c[0], c[1], c[2] - 0.04), r + 0.24, rim, 10 if r > 0.8 else 8, "gauge", "gauge%.1f" % r)
        P.roundel(m, "lights", tuple(c), 2, 1, r, face, "gauge_face")
    mark(m, what, "needle", c + turned(tilt, yaw) @ (0, 0, 0.06), r * 0.86, tilt, yaw, needle or point)


def turned(tilt, yaw):
    return euler(-tilt, yaw, 0)


def mark(m, what, kind, c, r, tilt, yaw, color):
    if not hasattr(m, "dials"):
        m.dials = []
    R = turned(tilt, yaw)
    if m.place is not None:  # built turned
        R0, a, t = m.place
        R, c = R0 @ R, R0 @ (np.asarray(c) - a) + t
    m.dials.append(dict(what=what, kind=kind, at=[float(v) for v in c], r=float(r), x=[float(v) for v in R[:, 0]], y=[float(v) for v in R[:, 1]],
                        color=int(color[0]) << 16 | int(color[1]) << 8 | int(color[2])))


def digits(m, what, c, h, color, tilt=0.0, yaw=0.0):
    """Figures `h` high, written about `c`."""
    mark(m, what, "digits", np.array(c, float), h, tilt, yaw, color)


def bar(m, what, c, w, h, color, tilt=0.0, yaw=0.0):
    """A bar that fills up, `w` long, from left to right."""
    mark(m, what, "bar%.2f" % h, np.array(c, float), w, tilt, yaw, color)


SEGMENTS = ("abcdef", "bc", "abged", "abgcd", "fgbc", "afgcd", "afgedc", "abc", "abcdefg", "abcdfg")


def strokes(d, value):
    """What the game draws for one of these (com.reiko.cars.client.interior.Needles), as flat quads: for the icons."""
    at, x, y, r = np.array(d["at"]), np.array(d["x"]), np.array(d["y"]), d["r"]
    kind = d["kind"]
    p = lambda u, v: at + x * u + y * v
    if kind == "needle":
        a = math.radians(START - SWEEP * value)
        c, s = math.cos(a), math.sin(a)
        w = 0.05 + r * 0.07
        return [[p(c * u - s * v, s * u + c * v) for u, v in ((-0.2 * r, -w), (r, -w * 0.5), (r, w * 0.5), (-0.2 * r, w))]]
    if kind == "lamp":
        return [[p(-r, -r), p(r, -r), p(r, r), p(-r, r)]]
    if kind.startswith("bar"):
        h = float(kind[3:]) / 2
        return [[p(-r / 2, -h), p(-r / 2 + r * value, -h), p(-r / 2 + r * value, h), p(-r / 2, h)]]
    out, text = [], str(int(value))
    w, t, step = 0.27 * r, 0.075 * r, 0.76 * r
    for i, ch in enumerate(text):
        cx = (i - (len(text) - 1) / 2) * step
        for seg in SEGMENTS[int(ch)]:
            u0, v0, u1, v1 = {"a": (-w, r / 2 - 2 * t, w, r / 2), "g": (-w, -t, w, t), "d": (-w, -r / 2, w, -r / 2 + 2 * t), "f": (-w, 0, -w + 2 * t, r / 2), "b": (w - 2 * t, 0, w, r / 2),
                              "e": (-w, -r / 2, -w + 2 * t, 0), "c": (w - 2 * t, -r / 2, w, 0)}[seg]
            out.append([p(cx + u0, v0), p(cx + u1, v0), p(cx + u1, v1), p(cx + u0, v1)])
    return out


# ---------------------------------------------------------------- to add: zero is on the dashboard's top, in its middle

def gauges_triple(m):
    """Oil, water and volts, in a hooded pod."""
    m.box("trim", -3.3, -0.3, 1.9, 3.3, 1.9, 3.3, M.soft, rot=(-8, 0, 0), pivot=(0, 0, 3), name="gauge_pod")
    m.box("trim", -3.45, 1.7, 1.9, 3.45, 2.05, 3.75, M.soft, rot=(-8, 0, 0), pivot=(0, 0, 3), name="gauge_pod")
    for x, what in ((-2.15, "oil"), (0, "temp"), (2.15, "volts")):
        dial(m, what, (x, 0.78, 3.62), 0.78, BLACK, 8, 0, M.chrome, red=0.8 if what == "temp" else 2)


def gauges_tach(m):
    """A rev counter as big as a plate, strapped to the dash, with a light on it that says when to change up."""
    m.box("trim", -0.5, -0.3, 2.0, 0.5, 0.6, 3.0, M.black, name="tach_foot")
    dial(m, "rpm", (0, 1.65, 3.6), 1.55, WHITE, 6, 0, M.chrome, red=0.82, depth=1.5, big=True)
    m.box("trim", -2.75, 0.9, 2.5, -1.85, 1.9, 3.4, M.black, name="shift_light")
    m.box("trim", -2.65, 1.0, 3.4, -1.95, 1.8, 3.5, M.flat((110, 28, 24), 0.03), name="shift_light")
    mark(m, "shift", "lamp", np.array((-2.3, 1.4, 3.56)), 0.36, 0, 0, (255, 60, 40))


def gauges_under(m):
    """Three round ones in a chromed panel, hung under the dash."""
    m.box("trim", -3.2, -6.3, 2.2, 3.2, -4.4, 3.8, {"*": M.brushed((170, 173, 180)), "south": M.brushed((196, 199, 206), 0.06)}, name="gauge_panel")
    for q in (-1, 1):
        m.box("trim", q * 2.9 - 0.25, -4.4, 2.4, q * 2.9 + 0.25, -4.0, 3.4, M.steel, name="gauge_bracket")
    for x, what in ((-2.05, "fuel"), (0, "oil"), (2.05, "temp")):
        dial(m, what, (x, -5.35, 4.0), 0.72, IVORY, 0, 0, M.chrome, red=0.8 if what == "temp" else 2)


def gauges_led(m):
    """Figures in light: how fast, a bar for the engine, and little ones for the rest."""
    def glass(F, rgba):
        rgba[..., :3] = (12, 13, 17)
        rgba[(F.b < 0.3) | (F.a < 0.3) | (F.a > F.w - 0.3) | (F.b > F.h - 0.3), :3] = (34, 36, 42)
    m.box("trim", -3.6, -0.3, 2.3, 3.6, 2.4, 3.3, M.black, rot=(-10, 0, 0), pivot=(0, 0, 3.3), name="led_box")
    m.box("trim", -3.4, -0.1, 3.3, 3.4, 2.2, 3.42, {"*": M.black, "south": glass}, rot=(-10, 0, 0), pivot=(0, 0, 3.3), name="led_glass")
    with m.placed((-10, 0, 0), (0, 0, 3.3)):
        digits(m, "speed", (-1.5, 1.02, 3.5), 1.25, (110, 255, 140))
        bar(m, "rpm", (0, 1.92, 3.5), 5.8, 0.28, (255, 176, 40))
        for i, (what, color) in enumerate((("temp", (255, 90, 70)), ("fuel", (90, 190, 255)), ("boost", (214, 120, 255)))):
            bar(m, what, (1.65, 1.35 - i * 0.45, 3.5), 2.4, 0.24, color)


def gauges_nixie(m):
    """Glowing wires in glass tubes, on a walnut block with brass feet."""
    wood = M.wood((104, 62, 32))
    m.box("trim", -2.9, 0.0, 1.9, 2.9, 0.9, 3.7, wood, name="nixie_block")
    for q in (-1, 1):
        for z in (2.2, 3.3):
            m.box("trim", q * 2.6 - 0.25, -0.3, z - 0.2, q * 2.6 + 0.25, 0.0, z + 0.25, M.gold, name="nixie_foot", share="foot")

    def tube(F, rgba):
        rgba[..., :3] = (74, 44, 30)
        rgba[..., 3] = 120
        i, j = np.floor(F.a * S).astype(int), np.floor(F.b * S).astype(int)
        rgba[(i + j) % 2 == 0, :3] = (58, 36, 28)
        rgba[(F.a < 0.3), :3] = (196, 190, 184)
        rgba[(F.b < 0.25), :3] = (150, 140, 132)
    for x in (-1.8, 0, 1.8):
        m.box("trim", x - 0.7, 0.9, 2.2, x + 0.7, 1.2, 3.4, M.gold, name="nixie_base", share="nbase")
        m.box("trim", x - 0.62, 1.2, 2.3, x + 0.62, 2.9, 3.3, tube, name="nixie_tube", share="tube")
        m.box("trim", x - 0.2, 2.9, 2.6, x + 0.2, 3.15, 3.0, M.flat((150, 140, 132), 0.03), name="nixie_tip", share="tip")
    for i, x in enumerate((-1.8, 0, 1.8)):
        digits(m, "speed%d" % (2 - i), (x, 2.05, 3.34), 1.4, (255, 132, 40))  # (on the glass: seen through it they hardly glow)


def gauges_brass(m):
    """A ship's clock and compass, in brass, on a turned stand."""
    brass = M.flat((206, 160, 72), 0.06)
    for x, what in ((-1.75, "time"), (1.75, "compass")):
        m.box("trim", x - 1.0, -0.3, 2.0, x + 1.0, 0.2, 3.6, M.wood((92, 52, 30)), name="clock_stand")
        dial(m, what, (x, 1.45, 3.5), 1.28, IVORY, 10, 0, brass, red=2, depth=0.9, needle=(28, 40, 84) if what == "time" else (206, 44, 32))


def gauges_pillar(m, c):
    """Boost, oil and nitrous, in pods up the windshield's pillar beside the driver."""
    from custom_cabin import house
    s, h = c.size, house(m, c)
    foot, head = np.array((-s.xb + 1.0, s.belt + 0.6, 1.6)), np.array((-h.x(s.eave - 1.0) + 0.9, s.eave - 1.0, c.head[0] + 0.5))
    lean = math.degrees(math.atan2(head[2] - foot[2], head[1] - foot[1]))
    for t, what in ((0.1, "boost"), (0.32, "oil"), (0.54, "nitrous")):
        p = foot + (head - foot) * t + (0.8, 0.1, 1.9)
        with m.placed((-10, 24, 0), tuple(p)):
            m.box("trim", p[0] - 1.0, p[1] - 1.0, p[2] - 1.0, p[0] + 1.0, p[1] + 1.0, p[2] - 0.35, M.soft, name="gauge_pod")
            m.box("trim", p[0] - 0.5, p[1] - 0.5, p[2] - 1.9, p[0] + 0.5, p[1] + 0.5, p[2] - 1.0, M.soft, name="gauge_pod")
            dial(m, what, tuple(p), 0.8, WHITE if what != "nitrous" else ((28, 60, 150), (236, 240, 248), (255, 220, 60)), rim=M.black, red=2)
    a, b = foot + (0.2, 0, 0.2), foot + (head - foot) * 0.62 + (0.2, 0, 0.2)
    m.rod("trim", tuple(a), tuple(b), (0.8, 0.5), M.soft, "gauge_pillar")


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.startswith("gauges_") and callable(v)}
PARTS["gauges_pillar"] = ("cabin", gauges_pillar)
