"""Suspension in pieces: the arms that hold the wheels, the springs and shocks that go in them, sway bars for one end at a time, and more to
steer with. Zero is the middle of the axle's line, as it is for custom_mech.py's; every spring and shock stands where a one-piece
suspension has its own (custom_mech.shock), so any of them goes in any arms. The spring sits on seats that are part of it."""
import math

import custom_mech as C
import mats as M
import parts as P
from custom_frames import coated
from custom_mech import ALU, HOSE, IRON, arms, cable, coil, knuckle, solid_axle, top

FOOT = -1.0  # where a shock's bottom end is
TOPS = {"n": 5.9, "m": 6.9, "s": 6.9, "l": 8.0, "c": 6.1, "k": 6.9, "x": 8.8, "h": 8.8, "b": 9.6}  # how far out its top is, as custom_mech.shock has it
BRIGHT, DARK = M.brushed((200, 203, 210)), M.flat((52, 54, 60), 0.06)
RED, BLUE, YELLOW, PINK = (M.flat(c, 0.04) for c in ((206, 40, 36), (36, 92, 206), (240, 196, 30), (236, 74, 158)))


def leg(s, q, y, z=0.0):
    """Where the middle of a shock is, `y` over the axle, on side `q`."""
    x, xt, h = s.track - 3.2, TOPS[s.id], top(s)
    return (q * (x + (xt - x) * (y - FOOT) / (h - FOOT)), y, z)


def ring(m, s, q, y, r, mat, half=0.15, name="spring_seat"):
    x, _, z = leg(s, q, y)
    P.tube(m, "trim", (x, y - half, z), (x, y + half, z), r, mat, 8, name, "%s%s" % (name, r))


# ---------------------------------------------------------------- what holds the wheels

def mounts(m, s, mat, tower=True):
    """Where a shock goes: a tab at its foot, and a cup over its head."""
    for q in (-1, 1):
        x = q * (s.track - 3.2)
        for z in (-0.62, 0.62):
            m.box("trim", x - 0.45, FOOT - 0.8, z - 0.12, x + 0.45, FOOT + 0.45, z + 0.12, mat, name="shock_tab", share="shocktab")
        m.rod("trim", (x, FOOT, -0.8), (x, FOOT, 0.8), 0.2, M.steel, "shock_bolt")
        if tower:
            ring(m, s, q, top(s) + 0.25, 1.5, mat, 0.22, "shock_tower")


def suspension_arms(m, s):
    mat = coated((70, 74, 82), 0.06)
    arms(m, 4.6, s.track - 2.4, -1.0, -1.5, mat, 2.4, 0.38)
    arms(m, 5.4, s.track - 2.6, 2.0, 1.8, mat, 1.7, 0.30)
    for q in (-1, 1):  # what ties each lower arm's two legs together
        x = 4.6 + (s.track - 7.0) * 0.45
        m.rod("trim", (q * x, -1.2, -1.45), (q * x, -1.2, 1.45), 0.26, mat, "arm_brace", square=False)
    knuckle(m, s, ALU)
    mounts(m, s, mat)


def suspension_struts(m, s):
    mat = coated((58, 60, 66), 0.08)
    for q in (-1, 1):  # one flat pressed arm, like an L
        a, b = (q * 4.8, -1.1, 0.4), (q * (s.track - 2.4), -1.5, 0.0)
        m.rod("trim", a, b, (0.3, 0.8), mat, "control_arm")
        m.rod("trim", (q * 5.0, -1.1, 3.2), (q * (s.track - 4.4), -1.4, 0.4), (0.26, 0.55), mat, "control_arm")
        for z in (0.4, 3.2):
            P.tube(m, "trim", (q * 4.8, -1.1, z - 0.45), (q * 4.8, -1.1, z + 0.45), 0.55, M.rubber, 6, "bushing", "bush")
        m.box("trim", q * (s.track - 2.9) - 0.6, 0.2, -0.75, q * (s.track - 2.9) + 0.6, 2.0, 0.75, IRON, name="strut_clamp")
        for y in (0.6, 1.5):
            m.rod("trim", (q * (s.track - 2.9), y, -0.95), (q * (s.track - 2.9), y, 0.95), 0.16, M.steel, "strut_bolt")
    knuckle(m, s)
    mounts(m, s, mat)


def suspension_multilink(m, s):
    """Five thin links a side to a cradle between them."""
    x1 = s.track - 2.4
    m.box("trim", -4.6, -1.5, -2.8, 4.6, -0.7, -2.0, BRIGHT, name="cradle")
    m.box("trim", -4.6, -1.5, 2.0, 4.6, -0.7, 2.8, BRIGHT, name="cradle")
    for q in (-1, 1):
        m.box("trim", q * 4.4 - 0.4, -1.5, -2.8, q * 4.4 + 0.4, 2.5, -2.0, BRIGHT, name="cradle_post")
        m.box("trim", q * 4.4 - 0.4, -1.5, 2.0, q * 4.4 + 0.4, 2.5, 2.8, BRIGHT, name="cradle_post")
        for y0, z0, y1, z1 in ((-1.1, -2.4, -1.5, -0.3), (-1.1, 2.4, -1.5, 0.3), (2.1, -2.4, 1.7, -0.3), (2.1, 2.4, 1.7, 0.3), (0.4, 2.4, 0.1, 1.5)):
            m.rod("trim", (q * 4.7, y0, z0), (q * x1, y1, z1), 0.24, ALU, "link", square=False)
            for x, y, z in ((q * 4.7, y0, z0), (q * (x1 - 0.1), y1, z1)):
                m.box("trim", x - 0.34, y - 0.34, z - 0.34, x + 0.34, y + 0.34, z + 0.34, BLUE, name="link_joint", share="linkjoint")
    knuckle(m, s, ALU)
    mounts(m, s, BRIGHT)


def suspension_four_link(m, s):
    """A solid axle on four bars, with a fifth across the back to keep it from side to side."""
    paint = YELLOW
    solid_axle(m, s, 0.95, DARK)
    P.tube(m, "trim", (0, 0, -1.2), (0, 0, 1.2), 1.7, DARK, 10, "axle_center", None)
    for q in (-1, 1):
        for y0, z1, y1, x1 in ((-0.8, 7.6, -0.2, 4.4), (1.0, 6.4, 1.6, 3.2)):
            for d in ((-1, 1) if y0 < 0 else (1,)):
                m.rod("trim", (q * (s.track - 4.2), y0, d * 0.7), (q * x1, y1, d * z1), 0.36, paint, "link", square=False)
                P.tube(m, "trim", (q * x1 - 0.5, y1, d * z1), (q * x1 + 0.5, y1, d * z1), 0.55, M.rubber, 6, "link_end", "linkend")
    m.rod("trim", (-(s.track - 3.4), 0.9, -1.5), (4.4, 1.8, -1.5), 0.3, paint, "panhard_bar", square=False)
    mounts(m, s, DARK)


def suspension_stance(m, s):
    """Arms with a threaded sleeve in the middle of each, to wind the wheel in."""
    x1 = s.track - 2.4
    for y0, y1, w, r in ((-1.0, -1.5, 2.2, 0.34), (2.1, 1.8, 1.6, 0.3)):
        for q in (-1, 1):
            for z in (-w, w):
                a, b = (q * 4.8, y0, z), (q * x1, y1, z * 0.18)
                at = lambda t: tuple(a[i] + (b[i] - a[i]) * t for i in range(3))
                m.rod("trim", a, at(0.36), r, PINK, "control_arm", square=False)
                m.rod("trim", at(0.36), at(0.62), r * 0.62, M.chrome, "arm_thread", square=False)
                m.rod("trim", at(0.44), at(0.52), r * 1.35, M.gold, "arm_nut")
                m.rod("trim", at(0.62), b, r, PINK, "control_arm", square=False)
                P.tube(m, "trim", (q * 4.8, y0, z - 0.4), (q * 4.8, y0, z + 0.4), 0.5, M.black, 6, "bushing", "bush")
            m.box("trim", q * x1 - 0.5, y1 - 0.45, -0.6, q * x1 + 0.5, y1 + 0.45, 0.6, BRIGHT, name="ball_joint")
    knuckle(m, s, BRIGHT)
    mounts(m, s, PINK)


# ---------------------------------------------------------------- springs

def springs(m, s, mat, turns=5, r=1.0, wire=0.24, seat=None, drop=0.3, foot=1.0, close=0.0):
    """A pair, standing round where the shocks go; `close` is how much closer together its bottom turns are wound."""
    a, b = FOOT + foot, top(s) - drop
    for q in (-1, 1):
        for i in range(turns):
            t = (i + 0.5) / turns
            t = t ** (1.0 + close)
            x, y, _ = leg(s, q, a + (b - a) * t)
            m.ring("trim", (x, y, 0), r - wire, r + wire * 0.6, wire, 6, mat, 1, "spring", "setupcoil%s%s" % (r, wire), start=30.0 * (i % 2), only=["up", "north", "south"])
        for y in (a - 0.1, b + 0.1):
            ring(m, s, q, y, r + 0.25, seat or M.black)


SPRINGS = {
    "soft": dict(mat=M.flat((196, 200, 206), 0.05), turns=6, wire=0.20, r=1.05), "touring": dict(mat=M.flat((48, 50, 56), 0.05)),
    "sport": dict(mat=RED, turns=4), "race": dict(mat=YELLOW, turns=5, r=0.86, wire=0.28, seat=BLUE, drop=0.9),
    "progressive": dict(mat=BLUE, turns=7, close=0.7), "long": dict(mat=M.flat((44, 140, 72), 0.05), turns=8, r=1.1, drop=0.0),
    "load": dict(mat=M.flat((196, 108, 34), 0.06), turns=4, r=1.15, wire=0.36, seat=IRON),
}


# ---------------------------------------------------------------- shocks

def shocks(m, s, tube, rod=M.chrome, r=0.46, boot=None, share=0.6):
    """A tube below, and its rod out of the top of that."""
    h = top(s)
    mid = FOOT + (h - FOOT) * share
    for q in (-1, 1):
        m.rod("trim", leg(s, q, FOOT), leg(s, q, mid), r, tube, "shock", square=False)
        m.rod("trim", leg(s, q, mid), leg(s, q, h), r * 0.45, rod, "shock_rod", square=False)
        ring(m, s, q, mid, r + 0.12, boot or M.black, 0.16, "shock_collar")
        ring(m, s, q, h - 0.05, 0.62, M.rubber, 0.2, "shock_bush")


def shocks_oil(m, s):
    shocks(m, s, M.flat((62, 64, 70), 0.06))


def shocks_gas(m, s):
    shocks(m, s, YELLOW, r=0.5, boot=M.steel)


def knob(m, s, q, mat):
    """What there is to click round, at the foot of one."""
    x = q * (s.track - 3.2)
    P.tube(m, "trim", (x, FOOT + 0.35, 0.45), (x, FOOT + 0.35, 1.25), 0.38, M.on(mat, M.slats(M.col((230, 230, 230)), M.col((90, 90, 96)), 0.3, 0.12, vertical=True)), 8, "shock_knob", None)


def shocks_adjustable(m, s):
    shocks(m, s, RED, r=0.5, boot=BRIGHT)
    for q in (-1, 1):
        knob(m, s, q, M.black)


def shocks_race(m, s):
    """A bottle each, on the end of a braided hose."""
    shocks(m, s, BRIGHT, r=0.52, boot=BLUE, share=0.68)
    for q in (-1, 1):
        knob(m, s, q, BLUE)
        x = q * (s.track - 5.0)
        P.tube(m, "trim", (x, 0.6, 2.3), (x, 3.4, 2.3), 0.62, BLUE, 8, "shock_bottle", "racebottle")
        for y in (0.55, 3.45):
            P.tube(m, "trim", (x, y - 0.12, 2.3), (x, y + 0.12, 2.3), 0.72, BRIGHT, 8, "bottle_cap", "racebottlecap")
        cable(m, [(x, 3.5, 2.3), (x, 4.2, 1.9), leg(s, q, 2.6, 0.9), leg(s, q, 1.6, 0.4)], 0.14, M.on(M.steel, M.slats((196, 199, 206), (120, 124, 132), 0.4, 0.4)))


def shocks_bypass(m, s):
    """Pipes down the sides of a fat tube, each with a screw in it."""
    green = M.flat((52, 160, 78), 0.05)
    shocks(m, s, BRIGHT, r=0.62, boot=green, share=0.72)
    h = top(s)
    for q in (-1, 1):
        for i, (z, lo, hi) in enumerate(((0.86, 0.12, 0.62), (-0.86, 0.2, 0.52), (0.62, 0.3, 0.66))):
            y0, y1 = FOOT + (h - FOOT) * lo, FOOT + (h - FOOT) * hi
            out = 0.5 * q if i == 2 else 0.0
            a, b = leg(s, q, y0, z), leg(s, q, y1, z)
            m.rod("trim", (a[0] + out, *a[1:]), (b[0] + out, *b[1:]), 0.19, BRIGHT, "bypass_tube", square=False)
            m.box("trim", b[0] + out - 0.26, y1 - 0.26, z - 0.26, b[0] + out + 0.26, y1 + 0.26, z + 0.26, green, name="bypass_screw", share="bypassscrew")


# ---------------------------------------------------------------- sway bars

def sway_bar_blade(m, s):
    """A straight bar with a flat blade on each end of it, and a dial to say how far each has been turned."""
    x, y = s.track - 3.4, -0.2
    m.rod("trim", (-x + 1.2, y, -2.8), (x - 1.2, y, -2.8), 0.42, BRIGHT, "sway_bar", square=False)
    for q in (-1, 1):
        m.rod("trim", (q * (x - 1.1), y, -2.8), (q * x, y - 0.5, -0.8), (0.12, 0.55), BLUE, "sway_blade")
        P.tube(m, "trim", (q * (x - 1.9), y, -2.8), (q * (x - 1.0), y, -2.8), 0.66, M.on(BLUE, M.slats(M.col((240, 240, 240)), M.col((36, 92, 206)), 0.35, 0.1, vertical=True)), 8, "blade_dial", None)
        m.rod("trim", (q * x, y - 0.8, -0.8), (q * x, y + 1.4, -0.8), 0.2, M.steel, "drop_link")
        m.box("trim", q * 4.6 - 0.6, y - 0.5, -3.4, q * 4.6 + 0.6, y + 0.6, -2.2, M.black, name="sway_bush")


# ---------------------------------------------------------------- steering

def steering_ratio(m, s):
    """A rack with a little box on it, for the gears that swap."""
    C.steering(m, s, BRIGHT, M.gold)
    y = -0.6
    m.box("trim", 1.2, y - 0.9, 1.5, 3.4, y + 1.5, 3.4, BLUE, name="ratio_box")
    m.box("trim", 1.4, y - 0.7, 3.4, 3.2, y + 1.3, 3.6, M.gold, name="ratio_cover")
    for x in (1.7, 2.9):
        for yy in (y - 0.4, y + 1.0):
            P.tube(m, "trim", (x, yy, 3.6), (x, yy, 3.72), 0.16, M.steel, 6, "ratio_bolt", "ratiobolt")


def steering_angle(m, s):
    """Bent tie rods, long knuckle arms and spacers on the rack, all in pink."""
    y, x = -0.6, s.track - 2.4
    P.tube(m, "trim", (-4.0, y, 2.8), (4.0, y, 2.8), 0.62, DARK, 8, "steering_rack", None)
    for q in (-1, 1):
        P.tube(m, "trim", (q * 4.0, y, 2.8), (q * 4.7, y, 2.8), 0.82, M.gold, 8, "rack_spacer", "rackspacer")
        m.rod("trim", (q * 4.7, y, 2.8), (q * (x - 1.6), y - 0.1, 3.3), 0.28, PINK, "tie_rod", square=False)
        m.rod("trim", (q * (x - 1.6), y - 0.1, 3.3), (q * x, y + 0.2, 2.6), 0.28, PINK, "tie_rod", square=False)
        m.box("trim", q * x - 0.35, y - 0.3, 0.6, q * x + 0.35, y + 0.6, 2.9, PINK, name="steering_arm")
        P.tube(m, "trim", (q * x, y - 0.5, 2.6), (q * x, y + 0.8, 2.6), 0.36, M.steel, 6, "rod_end", "rodend")
    m.rod("trim", (-4.4, y + 0.6, 3.0), (-6.0, y + 5.4, 8.0), 0.28, M.steel, "steering_shaft")


def motor(m, x, y, z):
    P.tube(m, "trim", (x - 1.4, y, z), (x + 1.0, y, z), 0.85, C.fins((150, 153, 160)), 10, "steer_motor", None)
    P.tube(m, "trim", (x + 1.0, y, z), (x + 1.3, y, z), 0.92, C.HV, 10, "steer_motor_cap", "steermotorcap")


def steering_four_wheel(m, s):
    C.steering(m, s, ALU, M.iron)
    motor(m, 1.4, 0.9, 2.6)


def steering_four_wheel_rear(m, s):
    """What's at the back: a short rack behind the axle that's turned by a motor, with no shaft to it."""
    y, x = -0.6, s.track - 2.4
    P.tube(m, "trim", (-3.0, y, 2.6), (3.0, y, 2.6), 0.6, ALU, 8, "steering_rack", None)
    motor(m, 0.4, 0.8, 2.7)
    for q in (-1, 1):
        P.tube(m, "trim", (q * 3.0, y, 2.6), (q * 4.4, y, 2.6), 0.72, M.on(M.rubber, M.slats((44, 44, 48), (20, 20, 22), 0.5, 0.25, vertical=True)), 8, "rack_boot", "rackboot")
        m.rod("trim", (q * 4.4, y, 2.6), (q * x, y + 0.2, 1.8), 0.24, M.steel, "tie_rod")
        m.box("trim", q * x - 0.4, y - 0.3, 1.4, q * x + 0.4, y + 0.6, 2.2, M.iron, name="tie_rod_end")
    cable(m, [(0.0, 1.5, 2.7), (-1.6, 2.4, 1.6), (-3.4, 2.6, -1.0)], 0.13, C.HV)


PARTS = {id: ("axle", fn) for id, fn in dict(globals()).items() if id.startswith(("suspension_", "shocks_"))}
PARTS |= {"springs_" + k: ("axle", lambda m, s, a=a: springs(m, s, **a)) for k, a in SPRINGS.items()}
PARTS |= {"sway_bar_front": ("axle", lambda m, s: C.sway_bar(m, s, 0.34, BLUE, M.rubber)), "sway_bar_rear": ("axle", lambda m, s: C.sway_bar(m, s, 0.38, RED, M.rubber)),
          "sway_bar_blade": ("axle", sway_bar_blade), "steering_ratio": ("steer", steering_ratio), "steering_angle": ("steer", steering_angle),
          "steering_four_wheel": ("steer", steering_four_wheel), "steering_four_wheel_rear": ("axle", steering_four_wheel_rear)}
