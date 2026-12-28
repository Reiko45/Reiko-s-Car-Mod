"""What's on a custom motorcycle's fork and tail: handlebars, gauges, mirrors and lamps; and how a whole one goes together."""
import math

import numpy as np

import bike_body as body
import bike_dims as D
import mats as M
import parts as P
from bike_frames import path
from bikes import grips, winker
from cars import round_lens


BLACK, IRON, ALU, GOLD = M.flat((34, 35, 38), 0.05), M.flat((78, 80, 86), 0.08), M.brushed((186, 189, 196), 0.07), M.brushed((214, 170, 74), 0.06)
BRIGHT = M.lens((236, 242, 252), core=(255, 255, 255))


# ---------------------------------------------------------------- handlebars; zero is the middle of the top clamp, in fork space

def ends(m, id, lever=True):
    (x, y, z), _ = D.BARS[id]
    grips(m, "trim", x - 1.6, x + 1.4, y, z, lever, 0.46)


def risers(m, h, mat, x=1.2, z=D.OFF - 0.5):
    for s in (-1, 1):
        P.tube(m, "trim", (s * x, 0.4, z), (s * x, h, z), 0.5, mat, 8, "riser", "riser%s" % h)
        m.box("trim", s * x - 0.6, h - 0.35, z - 0.65, s * x + 0.6, h + 0.45, z + 0.65, mat, name="bar_clamp", share="barclamp")


def bars(id, pts, mat, lift=1.2, r=0.4, cross=None):
    """A bent bar through `pts` on the right, ending at its grip, and the same on the left."""
    def f(m):
        (x, y, z), _ = D.BARS[id]
        risers(m, lift, mat if mat is not BLACK else M.steel)
        run = [(0, lift + 0.1, D.OFF - 0.5), (1.4, lift + 0.1, D.OFF - 0.5)] + list(pts) + [(x - 1.7, y, z), (x - 0.4, y, z)]
        for s in (-1, 1):
            path(m, [(s * a, b, c) for a, b, c in run], r, mat, name="handlebar")
        if cross is not None:
            cy, cz, cx, pad = cross
            m.rod("trim", (-cx, cy, cz), (cx, cy, cz), 0.26, mat, "crossbar")
            if pad:
                m.box("trim", -2.1, cy - 0.65, cz - 0.65, 2.1, cy + 0.65, cz + 0.65, {"*": M.flat((206, 40, 36), 0.04), "south": M.on(M.flat((206, 40, 36), 0.04), M.letters("MOTO", (240, 240, 236)))}, name="bar_pad")
        ends(m, id)
    return "one", f


def bars_clip_on(m):
    """One on each fork leg, below the clamp."""
    (x, y, z), _ = D.BARS["bars_clip_on"]
    for s in (-1, 1):
        P.tube(m, "trim", (s * D.LEGS, -1.7, 0), (s * D.LEGS, -0.7, 0), 1.15, BLACK, 10, "clip_on", "clipon")
        m.rod("trim", (s * (D.LEGS + 0.6), -1.2, 0.3), (s * (x - 0.4), y, z), 0.42, BLACK, "handlebar", square=False)
    ends(m, "bars_clip_on")


# ---------------------------------------------------------------- gauges, on the top clamp

def clock(m, x, y, z, r, shell=M.chrome, kind="round"):
    P.tube(m, "trim", (x, y - 0.8, z), (x, y, z), r, shell, 12, "gauge_shell", "gauge%s" % r)
    P.roundel(m, "lights", (x, y + 0.03, z), 1, 1, r * 0.86, dial(r * 0.86), "gauge")


def dial(r):
    import numpy as np

    def f(F, rgba):
        d = F.P - F.cube.pivot_mid
        M_ = np.linalg.inv(F.cube.R) if hasattr(F.cube, "R") else np.eye(3)
        q = d @ M_.T
        x, y = q[..., 0], q[..., 1]
        rr, th = np.hypot(x, y), np.arctan2(x, y)
        rgba[..., :3] = (22, 23, 26)
        seg = 2 * math.pi / 12
        tick = (rr > r * 0.68) & (rr < r * 0.92) & (np.abs((th + seg / 2) % seg - seg / 2) * rr < 0.12)
        rgba[tick, :3] = (236, 238, 242)
        hand = (np.abs(x * math.cos(0.8) - y * math.sin(0.8)) < 0.13) & (x * math.sin(0.8) + y * math.cos(0.8) > -0.1) & (rr < r * 0.78)
        rgba[hand, :3] = (240, 70, 40)
        rgba[rr < 0.22, :3] = (120, 122, 128)
    return f


def clocks_single(m):
    m.rod("trim", (0, 0.4, -0.6), (0, 1.6, -1.2), 0.3, M.chrome, "gauge_bracket")
    clock(m, 0, 2.4, -1.4, 1.35)


def clocks_twin(m):
    m.box("trim", -2.2, 0.9, -1.8, 2.2, 1.3, -0.6, BLACK, name="gauge_bracket")
    for s in (-1, 1):
        clock(m, s * 1.5, 2.3, -1.3, 1.3, BLACK)
        m.box("lights", s * 0.0 - 0.2, 1.3, -1.0 + s * 0.35 - 0.2, 0.2, 1.55, -1.0 + s * 0.35 + 0.2, M.flat((60, 220, 130) if s > 0 else (240, 70, 40), 0.02, edged=False), name="warning_light")


def clocks_digital(m):
    with m.placed((14, 0, 0), (0, 1.8, -1.2)):
        m.box("trim", -2.3, 1.2, -2.3, 2.3, 1.9, -0.1, BLACK, name="dash")
        m.box("lights", -2.0, 1.85, -2.05, 2.0, 1.98, -0.35, {"*": M.black, "up": P.screen("map")}, name="display")
    m.rod("trim", (0, 0.4, -0.6), (0, 1.4, -1.0), 0.4, BLACK, "gauge_bracket")


def clocks_race(m):
    """One big rev counter, and a light that says when."""
    m.rod("trim", (0, 0.4, -0.6), (0, 1.6, -1.0), 0.3, ALU, "gauge_bracket")
    clock(m, -0.4, 2.5, -1.3, 1.6, M.flat((172, 28, 30), 0.03))
    P.tube(m, "trim", (1.7, 1.8, -1.6), (1.7, 2.7, -1.6), 0.55, BLACK, 8, "shift_light")
    P.roundel(m, "lights", (1.7, 2.74, -1.6), 1, 1, 0.48, M.flat((250, 180, 40), 0.02, edged=False), "shift_light")


# ---------------------------------------------------------------- mirrors: a right-hand one, from the foot of its stalk; +z is toward the rider

def mirror_bike_round(m):
    m.rod("trim", (0, 0, 0), (0.7, 3.4, 0.4), 0.2, M.chrome, "mirror_stalk", square=False)
    P.tube(m, "trim", (1.4, 4.2, -0.2), (1.4, 4.2, 0.5), 1.45, M.chrome, 12, "mirror")
    P.roundel(m, "trim", (1.4, 4.2, 0.54), 2, 1, 1.2, P.looking, "mirror_glass")


def mirror_bike_teardrop(m):
    m.rod("trim", (0, 0, 0), (0.8, 2.6, 0.2), 0.22, M.chrome, "mirror_stalk", square=False)
    m.panel("trim", [(0.2, 2.6, 0.3), (0.5, 3.8, 0.3), (1.9, 4.6, 0.3), (3.9, 3.9, 0.3), (2.6, 2.6, 0.3), (1.2, 2.2, 0.3)], P.looking, out=(0, 0, 1), name="mirror_glass", back=M.chrome)
    m.panel("trim", [(0.4, 2.7, -0.1), (0.7, 3.7, -0.2), (1.9, 4.3, -0.3), (3.7, 3.8, 0.2), (2.5, 2.7, -0.2), (1.2, 2.4, -0.2)], M.chrome, out=(0, 0, -1), name="mirror")


def mirror_bike_sport(m):
    m.rod("trim", (-0.4, 0.2, -0.6), (1.6, 2.4, -0.8), 0.24, BLACK, "mirror_stalk")
    m.box("body", 0.8, 2.1, -1.2, 4.2, 3.9, -0.2, M.paint_edged, rot=(0, -8, 6), name="mirror")
    m.box("trim", 1.0, 2.3, -0.24, 4.0, 3.7, -0.08, {"*": M.black, "south": P.looking}, rot=(0, -8, 6), pivot=(2.5, 3.0, -0.7), name="mirror_glass")


def mirror_bike_bar_end(m):
    """On the end of the bar; it comes to the grip instead."""
    m.rod("trim", (0, 0, 0), (0.9, 0, 0), 0.42, ALU, "mirror_stalk")
    m.rod("trim", (0.7, 0, 0), (1.0, -1.5, -0.2), 0.2, ALU, "mirror_stalk")
    P.tube(m, "trim", (1.0, -2.4, -0.3), (1.0, -2.4, 0.2), 1.2, BLACK, 12, "mirror")
    P.roundel(m, "trim", (1.0, -2.4, 0.24), 2, 1, 1.02, P.looking, "mirror_glass")


# ---------------------------------------------------------------- lamps

def bucket(m, r, z0, z1, mat, x=0.0, y=0.0, bone="trim"):
    """A round shell with a lens at z0, coming to a point behind."""
    P.lathe(m, bone, (x, y, 0), [(z0, r), (z0 + (z1 - z0) * 0.55, r * 0.92), (z1, r * 0.4)], 12, mat, "headlight_shell")
    m.ring(bone, (x, y, z0 + 0.15), r - 0.12, r + 0.22, 0.3, 12, M.chrome if mat is not BLACK else BLACK, 2, "headlight_ring", "hring%s" % r)
    k = r - 0.02
    m.panel("lights", [(x - k, y - k, z0), (x + k, y - k, z0), (x + k, y + k, z0), (x - k, y + k, z0)], round_lens(x, y, k), out=(0, 0, -1), name="headlight")


def ears(m, mat, y=0.0, z=-0.8):
    for s in (-1, 1):
        m.rod("trim", (s * 1.2, y, z), (s * D.LEGS, y, 0.6), (0.4, 0.22), mat, "headlight_bracket")


def front_winkers(m, x=3.4, y=-1.6, z=-0.4, stalk=1.6):
    for s in (-1, 1):
        winker(m, s, x, y, z, stalk=stalk)


def lamp_round(m):
    bucket(m, 1.95, -3.5, 0.0, M.chrome)
    ears(m, M.chrome)
    front_winkers(m)


def lamp_bates(m):
    """A little old one."""
    bucket(m, 1.4, -3.4, -0.3, M.chrome)
    m.rod("trim", (0, -1.4, -1.8), (0, -2.0, 0.4), 0.32, M.chrome, "headlight_bracket")
    P.tube(m, "trim", (0, 1.2, -2.0), (0, 1.7, -2.0), 0.3, M.chrome, 6, "beam_switch")
    front_winkers(m, 3.0, -1.8)


def lamp_twin(m):
    """Two, side by side, like something on the bottom of the sea."""
    for s in (-1, 1):
        bucket(m, 1.25, -3.5, -0.6, BLACK, s * 1.35)
    m.box("trim", -2.4, -0.4, -1.6, 2.4, 0.4, -0.4, BLACK, name="headlight_bracket")
    front_winkers(m, 3.6, -1.4)


def lamp_square(m):
    m.box("trim", -2.1, -1.6, -3.3, 2.1, 1.6, -0.6, BLACK, name="headlight_shell")
    m.box("trim", -2.25, -1.75, -3.45, 2.25, 1.75, -3.1, M.chrome, name="headlight_ring")
    m.box("lights", -1.9, -1.4, -3.58, 1.9, 1.4, -3.4, M.lens((236, 242, 252), ribs=0.75, core=(255, 255, 255)), name="headlight")
    ears(m, BLACK)
    front_winkers(m)


def lamp_led(m):
    """Three slits and a stare."""
    m.box("trim", -2.0, -1.5, -3.0, 2.0, 1.5, -0.6, BLACK, name="headlight_shell")
    for y, w in ((0.85, 1.7), (0.0, 1.4), (-0.85, 1.0)):
        m.box("lights", -w, y - 0.26, -3.18, w, y + 0.26, -2.9, M.flat((244, 250, 255), 0.0, edged=False), name="headlight", share="ledbar%s" % w)
    ears(m, BLACK)
    for s in (-1, 1):  # thin strips for turn signals
        m.box("trim", s * 2.35 - 0.2, -1.4, -2.6, s * 2.35 + 0.2, 1.4, -1.6, BLACK, name="blinker")
        a, b = sorted((s * 2.2, s * 2.5))
        m.box("trim", a, -1.2, -2.7, b, 1.2, -2.55, M.amber_plain, name="blinker")
        P.signal(m, s, a, -1.2, -2.7, b, 1.2, -2.55)


def lamp_enduro(m):
    """A small one in a plastic mask."""
    m.panel("body", [(-2.3, -2.2, -2.6), (2.3, -2.2, -2.6), (3.0, 1.0, -2.0), (1.9, 3.6, -1.0), (-1.9, 3.6, -1.0), (-3.0, 1.0, -2.0)], M.paint, out=(0, 0.3, -1), name="headlight_mask", back=BLACK)
    m.box("trim", -1.6, -1.6, -2.95, 1.6, 0.5, -1.8, BLACK, name="headlight_shell")
    m.box("lights", -1.4, -1.4, -3.1, 1.4, 0.3, -2.9, BRIGHT, name="headlight")
    for s in (-1, 1):
        m.box("trim", s * D.LEGS - 0.2, -0.4, -2.0, s * D.LEGS + 0.2, 0.4, 0.4, M.rubber, name="mask_strap")
    front_winkers(m, 3.4, -1.4, -0.6, 1.4)


# the back one: zero is where the tail puts it; it faces +z

def back_winkers(m, x=2.8, y=-0.4, z=-0.2, stalk=1.8):
    for s in (-1, 1):
        winker(m, s, x, y, z, front=False, stalk=stalk)


def brakelight_round(m):
    """A beehive."""
    for i, r in enumerate((1.25, 1.0, 0.7)):
        P.tube(m, "lights", (0, 0, 0.2 + i * 0.38), (0, 0, 0.62 + i * 0.38), r, M.flat((206, 24, 26), 0.03), 10, "taillight", "beehive%s" % r)
    P.tube(m, "trim", (0, 0, -0.5), (0, 0, 0.25), 1.4, M.chrome, 12, "taillight_shell")
    back_winkers(m)


def brakelight_tombstone(m):
    m.box("trim", -1.35, -1.3, -0.5, 1.35, 0.9, 0.3, M.chrome, name="taillight_shell")
    m.box("trim", -0.95, 0.9, -0.5, 0.95, 1.3, 0.3, M.chrome, name="taillight_shell")
    m.box("lights", -1.1, -1.1, 0.2, 1.1, 0.8, 0.75, M.red, name="taillight")
    m.box("lights", -0.75, 0.75, 0.2, 0.75, 1.1, 0.7, M.red, name="taillight")
    back_winkers(m)


def brakelight_cat_eye(m):
    """Drawn out to a point each side."""
    steps = [(0, 0.62, 0.62), (0.7, 0.55, 0.55), (1.3, 0.4, 0.4), (1.9, 0.2, 0.2), (2.4, 0.06, 0.0)]
    for s in (-1, 1):
        for (x0, h0, z0), (x1, h1, z1) in zip(steps, steps[1:]):
            m.rod("lights", (s * x0, 0, z0 - 0.3), (s * x1, 0, z1 - 0.3), ((h0 + h1) / 2, 0.3), M.flat((206, 24, 26), 0.03), "taillight")
            m.rod("trim", (s * x0, 0, z0 - 0.7), (s * x1, 0, z1 - 0.7), ((h0 + h1) / 2 + 0.24, 0.3), M.chrome, "taillight_shell")
    back_winkers(m, 3.2)


def brakelight_led(m):
    m.box("trim", -1.9, -0.45, -0.5, 1.9, 0.5, 0.2, BLACK, name="taillight_shell")
    m.box("lights", -1.7, -0.3, 0.1, 1.7, 0.35, 0.36, M.glow_red, name="taillight")
    for s in (-1, 1):
        m.box("trim", s * 2.5 - 0.7, -0.2, -0.3, s * 2.5 + 0.7, 0.3, 0.1, BLACK, name="blinker")
        a, b = sorted((s * 1.95, s * 3.1))
        m.box("trim", a, -0.1, 0.05, b, 0.2, 0.2, M.amber_plain, name="blinker")
        P.signal(m, s, a, -0.1, 0.05, b, 0.2, 0.2)


def brakelight_twin(m):
    """Two round ones."""
    for s in (-1, 1):
        P.tube(m, "trim", (s * 1.2, 0, -0.5), (s * 1.2, 0, 0.35), 1.0, BLACK, 10, "taillight_shell", "twinshell")
        P.roundel(m, "lights", (s * 1.2, 0, 0.4), 2, 1, 0.84, M.red, "taillight")
    m.box("trim", -0.6, -0.4, -0.5, 0.6, 0.4, 0.0, BLACK, name="taillight_bracket")
    back_winkers(m, 3.0)


# ---------------------------------------------------------------- lights for underneath

def lit(m, f, a, b, mat=None):
    """A strip of diodes in a channel from a to b."""
    from custom_extras import WHITE, dotted
    m.rod("trim", a, b, 0.34, M.brushed((180, 183, 190)), "strip")
    a, b = np.array(a, float), np.array(b, float)
    d = (b - a) / np.linalg.norm(b - a)
    m.rod("glow", a + d * 0.2 - (0, 0.24, 0), b - d * 0.2 - (0, 0.24, 0), 0.24, dotted if mat is None else WHITE, "diodes")


def underglow(tubes):
    def f(m, f):
        """Under the engine on both sides, and under the seat, shining on the back wheel."""
        y, z = f.gear
        for s in (-1, 1):
            lit(m, f, (s * 2.5, y - 0.5, f.down + 0.6), (s * 2.5, y - 0.5, f.pivot[1] - 0.6), tubes)
        q = f.s1 - 1.0
        lit(m, f, (-1.5, f.pan(q) - 1.0, q), (1.5, f.pan(q) - 1.0, q), tubes)
        m.box("trim", -1.0, f.pivot[0] + 0.6, f.pivot[1] - 1.2, 0.6, f.pivot[0] + 1.8, f.pivot[1] + 0.2, M.flat((52, 54, 60), 0.06), name="transformer")
    return "bike", f


PARTS = {
    "underglow_bike_neon": underglow(True), "underglow_bike_rainbow": underglow(None),
    "bars_ape": bars("bars_ape", [(3.4, 1.8, 0.2), (5.2, 6.6, 0.6), (5.8, 10.6, 1.8)], M.chrome), "bars_mini_ape": bars("bars_mini_ape", [(3.2, 1.7, 0.4), (4.8, 4.6, 0.6), (5.4, 6.8, 1.6)], M.chrome),
    "bars_drag": bars("bars_drag", [(5.4, 2.2, 0.6)], M.chrome, 1.9), "bars_pullback": bars("bars_pullback", [(3.0, 2.2, 0.2), (5.0, 4.8, 0.8), (6.0, 5.0, 2.4)], M.chrome),
    "bars_clip_on": ("one", bars_clip_on), "bars_clubman": bars("bars_clubman", [(3.0, 1.2, -1.4), (4.6, 0.6, -1.8), (5.4, -1.2, -0.2)], M.chrome, 0.9),
    "bars_motocross": bars("bars_motocross", [(3.2, 1.8, 0.4), (5.0, 4.3, 0.8)], M.flat((36, 96, 200), 0.04), 1.4, 0.44, (3.4, 0.7, 4.3, True)),
    "bars_street": bars("bars_street", [(3.2, 1.8, 0.4), (5.2, 3.3, 0.9)], BLACK, 1.3, 0.42), "bars_z": bars("bars_z", [(2.4, 1.5, 0.6), (2.6, 7.2, 1.2), (5.6, 7.6, 1.4)], BLACK, 1.1, 0.42),
    "clocks_single": ("one", clocks_single), "clocks_twin": ("one", clocks_twin), "clocks_digital": ("one", clocks_digital), "clocks_race": ("one", clocks_race),
    "mirror_bike_round": ("one", mirror_bike_round), "mirror_bike_teardrop": ("one", mirror_bike_teardrop), "mirror_bike_sport": ("one", mirror_bike_sport), "mirror_bike_bar_end": ("one", mirror_bike_bar_end),
    "lamp_round": ("one", lamp_round), "lamp_bates": ("one", lamp_bates), "lamp_twin": ("one", lamp_twin), "lamp_square": ("one", lamp_square), "lamp_led": ("one", lamp_led), "lamp_enduro": ("one", lamp_enduro),
    "brakelight_round": ("one", brakelight_round), "brakelight_tombstone": ("one", brakelight_tombstone), "brakelight_cat_eye": ("one", brakelight_cat_eye), "brakelight_led": ("one", brakelight_led),
    "brakelight_twin": ("one", brakelight_twin),
}


# ---------------------------------------------------------------- a whole one, for a look at it: the same sums as Layout.java's

SLOTS = {"fork": "front_suspension", "clamps": "steering", "swingarm": "rear_suspension", "bars": "steering_wheel", "clocks": "dashboard", "lamp": "headlights", "brakelight": "taillights",
         "mudguard": "fenders", "tail": "rear_body", "tank": "fuel_tank", "pack": "fuel_tank", "saddle": "seats", "panel": "skirts", "bags": "roof_extra", "sissy": "spoiler", "guard": "roll_cage",
         "kickstand": "kickstand", "pegs": "pegs", "fairing": "front_end", "engine": "engine", "gearbox": "transmission", "intake": "intake", "ignition": "ignition", "stator": "alternator",
         "turbo": "boost", "pipes": "exhaust", "chain": "drivetrain", "belt": "drivetrain", "radiator": "radiator", "battery": "battery", "nitrous": "nitrous", "pump": "fuel_pump",
         "mirror": "mirrors", "rim": "rim", "tire": "tire", "brake": "brakes", "sprocket": "differential", "underglow": "underglow"}


def places(f):
    """Everything in bike_dims.places, and the lamps', which depend on the tail they're on or the fairing they're in."""
    out = D.places(f)
    for tail in body.TAILS:
        y, z, tilt = body.lamp(f, tail)
        out["taillights_" + tail] = [("", 0, y, z, False, False, tilt)]
    for fairing in body.FIXED:
        y, z = body.prow(f, fairing)
        out["headlights_" + fairing] = [("", 0, y, z + 3.2, False, False, 0)]
    return out


def pipe_ends(f, pipes):
    """Where an exhaust's pipes end on a frame."""
    import bike_engines
    import kit
    return [("back", *p) for p in getattr(bike_engines, pipes)(kit.Model(pipes, pipes), f)]


def pieces(f, parts):
    """[(id, variant, x, y, z, turned over, turned about, leaned back)] for frame f with `parts` on it."""
    at = places(f)
    by = {SLOTS[p.split("_")[0]]: p for p in parts}
    engine = D.ENGINES.get(by.get("engine"))
    fairing, long = by.get("front_end"), D.LONG.get(by.get("front_suspension"), 0.0)
    out = [("bike_frame", *at["frame"][0], "body")]
    for slot, id in by.items():
        if slot in ("engine", "intake", "ignition", "alternator", "boost"):
            _, x, y, z, *how = at["engine"][0]
            out.append((id, "one" if slot == "engine" else engine.id, x, y, z - engine.half, *how, "body"))
        elif slot == "exhaust":
            out.append((id, *at[slot][0], "body"))
            _, x, y, z, *how = at["engine"][0]
            if engine is not None and engine.ports:
                out.append((id, engine.id, x, y, z - engine.half, *how, "body"))
        elif slot in ("rim", "tire", "brakes"):
            out += [(id, *q, r) for c, r in (("fl", "front"), ("rl", "rear")) for q in at[slot + "_" + c]]
        elif slot == "mirrors":
            out += [(id, *q, "fork") for q in at[("mirrors_end_" if id.endswith("bar_end") else "mirrors_") + by["steering_wheel"]]]
        elif slot == "taillights":
            out += [(id, *q, "body") for q in at["taillights_" + by["rear_body"]]]
        elif slot == "headlights" and fairing in body.FIXED:
            out += [(id, *q, "body") for q in at["headlights_" + fairing]]
        elif slot == "front_end" and fairing in body.FIXED:
            out += [(id, *q, "body") for q in at["front_end_fixed"]]
        else:
            rides = {"front_suspension": "front", "fenders": "front", "steering": "fork", "steering_wheel": "fork", "dashboard": "fork", "headlights": "fork", "front_end": "fork",
                     "differential": "rear", "rear_suspension": "rear"}.get(slot, "body")
            out += [(id, *q, rides) for q in at.get(slot, ())]
    # A longer fork sets the wheel further forward, and lifts the front of everything else.
    up = lambda z: long * f.cos * (f.b - z) / (f.b - f.face[1])
    lift = {"front": lambda z: 0.0, "rear": lambda z: 0.0, "fork": lambda z: up(f.face[1]), "body": lambda z: up(0.0 if z == 0 else z)}
    return [(id, v or "one", x, y + lift[r](z), z - (long * f.sin if r == "front" else 0.0), a, b, t) for id, v, x, y, z, a, b, t, r in out]
