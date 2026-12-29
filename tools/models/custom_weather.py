"""Custom cars and the weather: what warms and cools whoever's in one, wipers, a snow tire, and a radiator for the desert.

The heaters and air conditioners bolt to the face of the dashboard in front of the passenger, looking back; zero is the middle of
the foot of their own face. The fan's zero is on top of the dashboard, and the swamp cooler's on the lip of the passenger's window.
Wipers are made for each cabin, from the cowl: only what they turn on, since the game draws the arms (see `Wipers`). `dressed` is
a pair with their arms on, for a picture.
"""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from custom_mech import core, radiator
from custom_wheels import tire

BLACK = M.flat((26, 27, 30), 0.04)
CRINKLE = M.flat((44, 45, 49), 0.14)
GREY = M.flat((92, 95, 101), 0.04)
DARK = M.flat((16, 17, 19), 0.0, edged=False)
RUBBER = M.flat((22, 22, 24), 0.05)
COLD, WARM = (96, 176, 255), (255, 112, 60)


def knob(m, x, y, z, r=0.42, c=None, dot=None):
    P.tube(m, "trim", (x, y, z - 0.05), (x, y, z + 0.38), r, c or BLACK, 10, "climate_knob", "ck%s" % r)
    if dot:
        m.box("trim", x - 0.08, y + r * 0.2, z + 0.36, x + 0.08, y + r * 0.9, z + 0.42, M.flat(dot, 0.0, edged=False), name="climate_knob")


def eyeball(m, x, y, z, r=0.8, ring=M.chrome):
    """A round vent you can point."""
    P.tube(m, "trim", (x, y, z - 0.2), (x, y, z + 0.12), r, ring, 12, "vent_ring", "cvr%s" % r)
    P.roundel(m, "trim", (x, y, z + 0.14), 2, 1, r * 0.84, M.slats((62, 64, 70), (10, 10, 12), 0.42, 0.5), "vent")


def brackets(m, w, h, z=-0.4):
    for q in (-1, 1):
        m.box("trim", q * (w / 2 + 0.12) - 0.12, h * 0.3, z - 0.7, q * (w / 2 + 0.12) + 0.12, h * 0.7, z + 0.2, M.steel, name="climate_bracket", share="cbr")


def climate_heater(m):
    """A black steel box with a fan in it, and two hoses from the engine."""
    w, h = 4.8, 3.0
    m.box("trim", -w / 2, 0.0, -2.9, w / 2, h, 0.5, CRINKLE, name="heater_box")
    brackets(m, w, h)

    def grille(F, rgba):
        dx, dy = F.x + 0.75, F.y - h / 2
        r, t = np.hypot(dx, dy), np.arctan2(dy, dx)
        rgba[..., :3] = (18, 18, 20)
        rgba[(np.mod(t * 4 / (2 * math.pi) + 0.1, 1.0) < 0.5) & (r < 1.0), :3] = (150, 120, 58)  # brass blades, behind
        rgba[np.mod(F.y * 4, 2).astype(int) == 0, :3] = (188, 191, 198)
        rgba[r < 0.3, :3] = (214, 216, 222)
    P.tube(m, "trim", (-0.75, h / 2, 0.45), (-0.75, h / 2, 0.75), 1.34, M.chrome, 14, "heater_ring", "hring")
    P.roundel(m, "trim", (-0.75, h / 2, 0.78), 2, 1, 1.18, grille, "heater_grille")
    # Two flaps that open to let it out at your feet, and its switch.
    for q in (0, 1):
        m.box("trim", 0.95, 0.35 + q * 1.2, 0.5, 2.15, 1.35 + q * 1.2, 0.62, M.chrome, rot=(-24, 0, 0), pivot=(0, 1.35 + q * 1.2, 0.5), name="heater_flap", share="hflap")
    knob(m, -2.08, 0.42, 0.5, 0.26, M.flat((206, 200, 184), 0.02), (200, 40, 34))
    for x in (-1.4, 1.4):
        m.rod("trim", (x, 0.6, -2.7), (x * 1.1, -1.6, -3.4), 0.32, RUBBER, "heater_hose", square=False)


def climate_ac(m):
    """The dealer-fitted sort: a brushed face, three vents to point, and a snowflake on it to be proud of."""
    w, h = 5.6, 2.9
    face = M.brushed((178, 181, 188), 0.07)
    m.box("trim", -w / 2, 0.0, -2.9, w / 2, h, 0.3, CRINKLE, name="ac_box")
    m.box("trim", -w / 2 + 0.1, 0.1, 0.3, w / 2 - 0.1, h - 0.1, 0.5, {"*": M.chrome, "south": face}, name="ac_face")
    brackets(m, w, h)
    for x in (-1.85, 0.0, 1.85):
        eyeball(m, x, 1.95, 0.5, 0.72)
    knob(m, -1.95, 0.62, 0.5, 0.36, BLACK, COLD)
    knob(m, 1.95, 0.62, 0.5, 0.36, BLACK, WARM)

    def flake(F, rgba):
        dx, dy = F.x, F.y - 0.62
        rgba[..., :3] = (18, 58, 128)
        t, r = np.arctan2(dy, dx), np.hypot(dx, dy)
        arm = np.abs(np.sin(t * 3)) * r
        rgba[(arm < 0.13) & (r < 0.5), :3] = (232, 244, 255)
        rgba[(np.abs(dx) > 0.62) & (np.abs(dx) < 1.0) & (np.abs(dy) < 0.09), :3] = (232, 244, 255)
    m.box("trim", -1.15, 0.2, 0.5, 1.15, 1.02, 0.6, {"*": M.chrome, "south": flake}, name="ac_badge")


def climate_auto(m):
    """Black glass, a number, and no knobs at all."""
    w, h = 5.4, 2.5
    m.box("trim", -w / 2, 0.0, -2.9, w / 2, h, 0.25, M.black, name="climate_box")
    brackets(m, w, h)

    def screen(F, rgba):
        rgba[..., :3] = (9, 11, 15)
        x, y = F.x, F.y - h / 2
        t = np.clip((x + 2.2) / 4.4, 0, 1)[..., None]
        bar = (np.abs(y + 0.92) < 0.09) & (np.abs(x) < 2.2)
        rgba[bar, :3] = (np.array(COLD) * (1 - t) + np.array(WARM) * t)[bar]
        for cx, c in ((-1.7, COLD), (1.7, WARM)):
            rgba[(np.abs(x - cx) < 0.38) & (np.abs(y - 0.12) < 0.38), :3] = c
            rgba[(np.abs(x - cx) < 0.13) & (np.abs(y - 0.12) < 0.13), :3] = (9, 11, 15)
    m.box("lights", -w / 2 + 0.15, 0.12, 0.25, w / 2 - 0.15, h - 0.12, 0.4, {"*": M.black, "south": M.on(screen, M.letters("20", (236, 246, 255)))}, name="climate_screen")
    m.box("trim", -w / 2, h, -2.6, w / 2, h + 0.55, 0.1, {"*": M.black, "south": M.slats((58, 60, 66), (8, 8, 10), 0.5, 0.5, vertical=True)}, name="climate_vent")


def climate_fan(m):
    """A fan on a stalk, in a cage, with a wire down to the lighter."""
    P.tube(m, "trim", (0, 0.0, 0), (0, 0.3, 0), 0.95, BLACK, 12, "fan_foot")
    m.rod("trim", (0, 0.25, 0), (0, 1.5, -0.35), 0.2, M.chrome, "fan_stalk", square=False)
    with m.placed((12, 0, 0), (0, 0, 0), (0, 2.5, -0.1)):
        P.tube(m, "trim", (0, 0, -1.0), (0, 0, 0.05), 0.5, BLACK, 10, "fan_motor")

        def blades(F, rgba):
            r, t = np.hypot(F.x, F.y - 2.5), np.arctan2(F.y - 2.5, F.x)
            on = np.mod(t * 3 / (2 * math.pi) + r * 0.16, 1.0) < 0.56
            rgba[..., :3] = (212, 222, 226)
            rgba[..., 3] = np.where(on & (r < 1.4) | (r < 0.4), 255, 0)
            rgba[r < 0.4, :3] = (34, 35, 39)
            rgba[on & (r > 1.15) & (r < 1.4), :3] = (120, 190, 200)
        P.roundel(m, "trim", (0, 0, 0.3), 2, 1, 1.5, blades, "fan_blades")
        P.roundel(m, "trim", (0, 0, 0.28), 2, -1, 1.5, blades, "fan_blades")
        for z, r in ((0.62, 0.55), (0.6, 1.05), (0.35, 1.62), (-0.1, 1.5)):
            m.ring("trim", (0, 0, z), r - 0.05, r + 0.05, 0.05, 14, M.chrome, 2, "fan_cage", "fcage%s" % r)
        for i in range(8):
            a = 2 * math.pi * i / 8
            c, s = math.cos(a), math.sin(a)
            m.rod("trim", (0.12 * c, 0.12 * s, 0.68), (1.62 * c, 1.62 * s, 0.35), 0.05, M.chrome, "fan_cage")
        P.tube(m, "trim", (0, 0, 0.6), (0, 0, 0.74), 0.24, M.flat((190, 40, 36), 0.02), 8, "fan_badge")
    m.rod("trim", (0.4, 0.15, -0.6), (1.9, 0.08, -1.4), 0.09, RUBBER, "fan_wire")


def climate_swamp(m):
    """A chrome barrel hung in the window, full of water and wood shavings: the wind blows in at one end, and out at you cooler."""
    y, r, L = 1.75, 1.7, 3.4
    P.tube(m, "trim", (1.95, y, -L), (1.95, y, L), r, M.brushed((206, 209, 214), 0.05), 16, "cooler_barrel")
    for z in (-L * 0.62, 0.0, L * 0.62):
        m.ring("trim", (1.95, y, z), r - 0.02, r + 0.1, 0.14, 16, M.chrome, 2, "cooler_band", "cband")
    # A scoop at the front, for the wind; a cone behind.
    m.ring("trim", (1.95, y, -L - 0.2), r - 0.28, r + 0.12, 0.24, 16, M.chrome, 2, "cooler_scoop", "cscoop")
    P.roundel(m, "trim", (1.95, y, -L - 0.12), 2, -1, r - 0.2, M.slats((150, 153, 160), (14, 15, 17), 0.62, 0.42), "cooler_mouth")
    P.roundel(m, "trim", (1.95, y, L + 0.02), 2, 1, r - 0.1, M.on(M.flat((186, 190, 196), 0.03), M.dots((70, 74, 80), [(0.5, 0.5)], 0.16)), "cooler_end")
    # The hatch into the car, over the glass, and a strap to the gutter; a tap to fill it by.
    m.box("trim", -0.55, 0.5, -1.7, 0.6, 2.9, 1.7, {"*": M.chrome, "west": M.slats((180, 183, 190), (14, 14, 16), 0.6, 0.5)}, name="cooler_hatch")
    m.box("trim", -0.35, -0.5, -2.2, 0.1, 0.6, 2.2, RUBBER, name="cooler_hook")
    P.tube(m, "trim", (1.95, y + r - 0.05, 1.0), (1.95, y + r + 0.35, 1.0), 0.34, M.gold, 8, "cooler_cap")
    m.box("trim", 1.95 + r * 0.8, y - 0.8, -2.2, 1.95 + r + 0.06, y + 0.8, 2.2, {"*": M.chrome, "east": M.on(M.flat((26, 92, 150), 0.02), M.letters("COOL", (240, 246, 250)))}, name="cooler_badge")


# ---------------------------------------------------------------- the desert, and snow

def radiator_desert(m):
    """All copper, two fans, a bottle for what boils over, and a canvas bag of water hung in the wind."""
    radiator(m, 13.0, 5.6, 1.9, core((196, 118, 66), (92, 50, 28)), M.flat((186, 142, 70), 0.06), 2)
    m.box("trim", -7.9, 0.8, -0.9, -6.6, 4.2, 0.9, {"*": M.flat((214, 220, 214), 0.03), "south": tide, "north": tide}, name="coolant_bottle")
    P.tube(m, "trim", (-7.25, 4.2, 0), (-7.25, 4.7, 0), 0.42, M.flat((206, 170, 30), 0.03), 8, "coolant_cap")
    m.rod("trim", (-7.0, 4.4, 0.2), (-5.2, 5.5, 0.4), 0.14, RUBBER, "coolant_hose")
    canvas = M.cloth((190, 160, 112), (170, 140, 96), 0.6)
    m.box("trim", -2.3, 0.9, -2.2, 2.3, 4.0, -1.2, {"*": canvas, "north": M.on(canvas, M.letters("H2O", (150, 44, 30)))}, name="water_bag")
    m.rod("trim", (-2.1, 4.0, -1.7), (0, 5.4, -1.1), 0.12, M.flat((150, 120, 80), 0.1), "water_bag_rope")
    m.rod("trim", (2.1, 4.0, -1.7), (0, 5.4, -1.1), 0.12, M.flat((150, 120, 80), 0.1), "water_bag_rope")


def tide(F, rgba):
    rgba[..., :3] = np.where((F.y < 3.1)[..., None], (92, 206, 96), (206, 214, 208))
    for y in (1.6, 2.4, 3.2):
        rgba[(np.abs(F.y - y) < 0.09) & (F.x > -7.1), :3] = (60, 66, 62)


# ---------------------------------------------------------------- wipers

# For each: where along the glass its arms turn, as a share of its half width (as `Wipers.Shield.blades` has them, the other way round).
PIVOTS = {"chrome": (0.80, -0.08), "single": (0.0,), "winter": (0.80, -0.08), "heavy": (0.84, 0.23, -0.38)}
METAL = {"chrome": M.chrome, "single": M.flat((30, 31, 34), 0.03), "winter": RUBBER, "heavy": M.flat((52, 54, 60), 0.05)}


def feet(kind, c, m):
    s = c.size
    mat = METAL[kind]
    y = s.belt + 0.1
    wide = s.xb - 1.4
    for i, share in enumerate(PIVOTS[kind]):
        x = share * wide
        r = 0.62 if kind in ("single", "heavy") else 0.44
        P.tube(m, "trim", (x, y, -0.15), (x, y + (0.7 if kind in ("single", "heavy") else 0.5), -0.3), r, mat, 10, "wiper_spindle", "wsp")
        P.tube(m, "trim", (x, y + 0.45, -0.24), (x, y + 0.85, -0.34), r * 0.55, M.chrome if kind != "winter" else RUBBER, 8, "wiper_nut", "wspn")
        if kind == "heavy":  # each with a motor of its own
            m.box("trim", x - 1.1, y - 0.1, -0.62, x + 1.1, y + 0.42, 0.35, M.flat((38, 39, 43), 0.05), name="wiper_motor", share="wmotor")
        if kind == "winter":
            m.ring("trim", (x, y + 0.2, -0.2), r - 0.1, r + 0.25, 0.14, 8, RUBBER, 1, "wiper_boot", "wboot")
    if kind == "single":
        m.box("trim", -1.9, y - 0.1, -0.6, 1.9, y + 0.34, 0.4, M.flat((38, 39, 43), 0.05), name="wiper_motor")
    # And the washers' jets, between them.
    for q in (-1, 1):
        x = q * wide * 0.42
        m.box("trim", x - 0.26, y - 0.1, -0.5, x + 0.26, y + 0.3, -0.1, M.chrome if kind == "chrome" else BLACK, name="washer_jet", share="wjet")


def blade(m, kind, x, y, L, lean):
    """An arm and its blade, up against the glass, for the picture."""
    mat = METAL[kind]
    with m.placed((0, 0, lean), (0, 0, 0), (x, y, 0)):
        m.box("trim", -0.2, 0.0, 0.05, 0.2, L * 0.62, 0.35, mat, name="wiper_arm")
        m.box("trim", -0.55, -0.4, 0.0, 0.55, 0.6, 0.6, mat, name="wiper_nut")
        thick = 0.42 if kind == "winter" else 0.24
        m.box("trim", -thick, L * 0.18, -0.25, thick, L, 0.08, RUBBER if kind != "chrome" else M.chrome, name="wiper_frame")
        m.box("trim", -0.1, L * 0.16, -0.5, 0.1, L * 1.01, -0.2, RUBBER, name="wiper_blade")
        if kind in ("chrome", "heavy"):
            for t in (0.36, 0.62, 0.86):
                m.box("trim", -0.34, L * t - 0.18, 0.0, 0.34, L * t + 0.18, 0.3, mat, name="wiper_clip", share="wclip")


def dressed(m, id):
    kind = id[6:]
    xs, L, lean = {"chrome": ((-3.0, 1.6), 6.4, -52), "winter": ((-3.0, 1.6), 6.4, -52), "single": ((0.0,), 7.4, -30), "heavy": ((-4.2, -0.6, 3.0), 6.2, -40)}[kind]
    for x in xs:
        blade(m, kind, x, 0.0, L, lean)


def wipers(kind):
    return "cabin", lambda m, c: feet(kind, c, m)


# ---------------------------------------------------------------- where it all goes

def places(f):
    """{slot: [...]}, as in custom_dims.places."""
    s, c = f.size, f.cabin
    at = lambda x, y, z, v="": (v, round(float(x), 3), round(float(y), 3), round(float(z), 3), False, False)
    edge = s.W - 2.4  # (the end of the dashboard)
    return {"climate": [at((2.0 + edge) / 2, s.belt - 3.6, f.cowl + 4.3)], "climate_fan": [at(edge * 0.62, s.belt + 0.3, f.cowl + 2.9)],
            "climate_swamp": [at(s.xb + 0.15, s.belt + 0.6, f.cowl + D.DOORS[c.id + "f"].z1 * 0.68)], "wipers": [at(0, 0, f.cowl, c.id)]}


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.startswith("climate_") and callable(v)}
PARTS |= {"wiper_" + k: wipers(k) for k in PIVOTS}
PARTS |= {"radiator_desert": ("one", radiator_desert), "tire_snow": tire("flake", letters=(176, 214, 246), wide=1.02, lugs=0.16, square=0.2)}
