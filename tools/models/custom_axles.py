"""A third axle, and a fourth, each with the springs it hangs on; and steering for the back wheels as well as the front ones. Zero is the
middle of the axle's line, as it is for custom_mech.py's. Each comes with a cradle that bolts up to the rails, since there's nothing there
for it to hang from on a frame that was made for two."""
import math

import custom_mech as C
import mats as M
import parts as P
from custom_frames import bolt, coated
from custom_mech import ALU, HOSE, IRON, arms, cable, coil, knuckle, solid_axle, top

BRIGHT, DARK = M.brushed((200, 203, 210)), M.flat((52, 54, 60), 0.06)
RED, BLUE, YELLOW, ORANGE, GREEN = (M.flat(c, 0.04) for c in ((206, 40, 36), (36, 92, 206), (240, 196, 30), (232, 112, 26), (44, 140, 72)))
BRAID = M.on(M.steel, M.slats((196, 199, 206), (120, 124, 132), 0.4, 0.4))


def big(s):
    """How much stouter it's made than a car's, for what it's for."""
    return 1.6 if s.r > 10 else 1.25 if s.heavy else 1.0


def rail(s):
    """How far out from the middle the rails it hangs from are, near enough on any frame."""
    return {"h": 6.4, "b": 7.0, "x": 6.6}.get(s.id, 6.0 if s.track < 11 else 6.6)


def high(s):
    """How high over the axle's line its cradle goes."""
    return min(top(s) - 1.6, 3.4 * big(s))


def cradle(m, s, mat, z=4.4, ends=True):
    """Two hangers a side, down from the rails, and a crossmember from one side to the other ahead of the axle and behind it."""
    k, x, y = big(s), rail(s), high(s)
    for q in (-1, 1):
        m.box("trim", q * x - 0.25 * k, y - 1.6 * k, -z - 0.8, q * x + 0.25 * k, y + 1.4 * k, z + 0.8, mat, name="axle_hanger", split=15)
        for d in (-1, 1):
            m.box("trim", q * x - 0.6 * k, y - 2.4 * k, d * z - 0.5, q * x + 0.6 * k, y - 0.6 * k, d * z + 0.5, mat, name="hanger_foot", share="hangerfoot%s" % k)
            for e in (-0.5, 0.7):
                bolt(m, q * (x + 0.3 * k), y + e * k, d * (z - 0.7), 0, 0.26 * k)
        bolt(m, q * (x + 0.3 * k), y + 0.8 * k, 0, 0, 0.26 * k)
    for d in ((-1, 1) if ends else (-1,)):
        m.box("trim", -x, y - 1.3 * k, d * z - 0.4, x, y - 0.1 * k, d * z + 0.4, mat, name="axle_member", split=15)


def chambers(m, s, mat=M.black):
    """Air brakes' pots, on the back of an axle's beam."""
    k = big(s)
    for q in (-1, 1):
        x = q * (s.track - 4.4 * k)
        P.tube(m, "trim", (x, 0.6 * k, 1.0 * k), (x, 0.6 * k, 2.5 * k), 0.85 * k, mat, 10, "brake_pot", "brakepot%s" % k)
        m.ring("trim", (x, 0.6 * k, 1.75 * k), 0.8 * k, 1.0 * k, 0.12 * k, 10, M.steel, 2, "brake_band", "brakeband%s" % k)
        m.rod("trim", (x, 0.3 * k, 1.0 * k), (q * (s.track - 2.6 * k), -0.9 * k, 0.9 * k), 0.16 * k, M.steel, "slack_adjuster")


def leaves(m, s, n, mat, half=6.2):
    """A pack of springs over the axle a side, on hangers of the cradle's."""
    k = big(s)
    x = s.track - 4.6 * (1.15 if s.heavy else 1.0)
    for q in (-1, 1):
        for i in range(n):
            L = half - i * 1.05
            y = 1.0 * k + i * 0.42
            for d in (-1, 1):
                m.rod("trim", (q * x, y, 0), (q * x, y + 1.1 * (L / half) ** 1.6, d * L), (0.19, 0.75), mat, "leaf_spring")
        for d in (-1, 1):
            m.box("trim", q * x - 0.2, -1.4 * k, d * 0.95 - 0.2, q * x + 0.2, 1.4 * k + n * 0.42, d * 0.95 + 0.2, M.steel, name="u_bolt")
            m.box("trim", q * x - 0.7, 1.6 * k, d * half - 0.5, q * x + 0.7, 3.6 * k, d * half + 0.5, M.iron, name="shackle")
        m.box("trim", q * x - 1.0, -1.6 * k, -1.3, q * x + 1.0, -1.1 * k, 1.3, M.iron, name="spring_plate")


def bags(m, s, y0, y1, z=0.0, x=None, mat=M.rubber, r=1.4):
    """An air bag a side: three fat rings between two plates."""
    k = big(s)
    x = x or s.track - 4.8 * (1.1 if s.heavy else 1.0)
    each = (y1 - y0) / 3
    for q in (-1, 1):
        for i in range(3):
            P.tube(m, "trim", (q * x, y0 + each * i + 0.06, z), (q * x, y0 + each * (i + 1) - 0.06, z), r * k, mat, 10, "air_bag", "xbag%s%s" % (r, k))
        for y in (y0, y1):
            P.tube(m, "trim", (q * x, y - 0.2, z), (q * x, y + 0.2, z), (r + 0.1) * k, ALU, 10, "air_bag_plate", "xbagplate%s%s" % (r, k))
    return x


def pumpkin(m, s, c, cover, k=None, through=True):
    """The differential: its nose out in front, its cover behind, and with a shaft on `through` it to the next."""
    k = k or big(s)
    P.lathe(m, "trim", (0, 0, 0), [(-2.2 * k, 0.9 * k), (-1.0 * k, 1.9 * k), (0.9 * k, 2.0 * k), (1.5 * k, 1.5 * k)], 10, c, "axle_center")
    P.roundel(m, "trim", (0, 0, 1.55 * k), 2, 1, 1.55 * k, cover, "axle_cover")
    for i in range(8):
        t = 2 * math.pi * (i + 0.5) / 8
        bolt(m, 1.25 * k * math.cos(t), 1.25 * k * math.sin(t), 1.65 * k, 2, 0.22 * k)
    if through:  # what splits the drive between this one and the next, on top
        P.tube(m, "trim", (0, 1.5 * k, -2.6 * k), (0, 1.5 * k, 2.2 * k), 0.95 * k, c, 8, "power_divider", "divider%s" % k)
        flange(m, (0, 1.5 * k, 2.4 * k), 1, k)
        flange(m, (0, 1.5 * k, -2.8 * k), -1, k)
        for d in (-1, 1):
            m.rod("trim", (0, 1.5 * k, d * 3.2 * k), (0, 1.9 * k, d * 7.2), 0.5 * k, M.steel, "prop_shaft", square=False)
    else:
        flange(m, (0, 0, -2.4 * k), -1, k)
        m.rod("trim", (0, 0, -2.8 * k), (0, 0.6 * k, -7.2), 0.5 * k, M.steel, "prop_shaft", square=False)


def flange(m, at, d, k):
    x, y, z = at
    P.tube(m, "trim", (x, y, z - 0.18 * k), (x, y, z + 0.18 * k), 0.95 * k, M.steel, 8, "shaft_flange", "xflange%s" % k)
    for a in (-0.42, 0.42):
        m.box("trim", x - 0.55 * k, y + (a - 0.14) * k, z + d * 0.18 * k, x + 0.55 * k, y + (a + 0.14) * k, z + d * 0.75 * k, M.iron, name="shaft_yoke", share="xyoke%s" % k)


def kingpins(m, s, mat, arm=True, z=1.9):
    """What a wheel that steers turns on: a fork at each end of the axle, a pin down through it, and a bar from one side to the other."""
    k = big(s)
    x = s.track - 2.5 * k
    for q in (-1, 1):
        for y in (-1.5, 1.1):
            m.box("trim", q * x - 0.9 * k, y * k, -0.9 * k, q * x + 0.5 * k, (y + 0.5) * k, 0.9 * k, mat, name="axle_fork")
        P.tube(m, "trim", (q * x, -1.9 * k, 0), (q * x, 2.0 * k, 0), 0.42 * k, M.chrome, 8, "kingpin", "kingpin%s" % k)
        P.tube(m, "trim", (q * x, 0, 0), (q * (s.track - 0.6), 0, 0), 0.8 * k, M.steel, 8, "hub", None)
        if arm:
            m.rod("trim", (q * x, -0.7 * k, 0.3), (q * (x - 0.5 * k), -0.7 * k, z * k), (0.24 * k, 0.4 * k), mat, "steering_arm")
    if arm:
        m.rod("trim", (-(x - 0.5 * k), -0.7 * k, z * k), (x - 0.5 * k, -0.7 * k, z * k), 0.3 * k, M.steel, "tie_rod", square=False)


def boots(m, s):
    """A joint a side that the drive goes round the corner through, in its rubber."""
    k = big(s)
    for q in (-1, 1):
        for i, r in enumerate((1.5, 1.25, 1.0, 0.8)):
            x = s.track - 3.0 * k - i * 0.55 * k
            P.tube(m, "trim", (q * (x - 0.24 * k), 0, 0), (q * (x + 0.24 * k), 0, 0), r * k, M.rubber, 10, "axle_boot", "xboot%s%s" % (r, k))


# ---------------------------------------------------------------- the axles

def xaxle_tag(m, s):
    """A square beam under leaf springs. Nothing on it but brakes."""
    k = big(s)
    paint = coated((46, 48, 54), 0.08)
    cradle(m, s, paint)
    m.box("trim", -(s.track - 2.4), -0.9 * k, -0.85 * k, s.track - 2.4, 0.9 * k, 0.85 * k, paint, name="axle_beam", split=13)
    for q in (-1, 1):
        P.tube(m, "trim", (q * (s.track - 2.6), 0, 0), (q * (s.track - 0.6), 0, 0), 0.8 * k, M.steel, 8, "hub", None)
        m.box("trim", q * (s.track - 2.3) - 0.3, -1.4 * k, -1.4 * k, q * (s.track - 2.3) + 0.3, 1.4 * k, 1.4 * k, IRON, name="axle_flange")
    leaves(m, s, 4, M.flat((78, 60, 48), 0.12), 5.6)
    chambers(m, s)


def xaxle_lift(m, s):
    """A beam on trailing arms: two bags over it to carry, and two more ahead of it, in yellow, that pick it up."""
    k = big(s)
    paint = coated((60, 64, 72), 0.07)
    cradle(m, s, paint)
    P.tube(m, "trim", (-(s.track - 2.2), 0, 0), (s.track - 2.2, 0, 0), 0.95 * k, paint, 10, "axle_beam", None)
    for q in (-1, 1):
        m.box("trim", q * (s.track - 2.2) - 0.3, -1.4 * k, -1.4 * k, q * (s.track - 2.2) + 0.3, 1.4 * k, 1.4 * k, IRON, name="axle_flange")
        x = rail(s) + 0.2
        m.rod("trim", (q * x, 1.2 * k, -5.0), (q * (x + 1.0), -0.7 * k, 0.6), (0.5 * k, 0.6 * k), paint, "trailing_arm")
        P.tube(m, "trim", (q * x - 0.8 * k, 1.2 * k, -5.0), (q * x + 0.8 * k, 1.2 * k, -5.0), 0.85 * k, M.rubber, 8, "arm_bush", "armbush%s" % k)
        m.box("trim", q * (x + 1.0) - 1.0 * k, -1.2 * k, 0.4, q * (x + 1.0) + 1.0 * k, -0.7 * k, 4.0, paint, name="bag_seat")
    x = rail(s) + 1.2
    bags(m, s, -0.6 * k, 2.6 * k, 3.0, x, r=1.3)
    bags(m, s, 0.8 * k, 3.0 * k, -2.6, max(2.6, x - 4.4), YELLOW, r=1.0)
    m.box("trim", -(x - 3.0), 0.3 * k, -3.6, x - 3.0, 0.8 * k, -1.6, paint, name="lift_plate")
    P.tube(m, "trim", (-2.6 * k, 2.6 * k, 2.4), (2.6 * k, 2.6 * k, 2.4), 0.95 * k, BLUE, 10, "air_tank", "xairtank%s" % k)
    for q in (-1, 1):
        cable(m, [(q * 2.4 * k, 3.4 * k, 2.4), (q * 3.4 * k, 3.6 * k, 2.8), (q * (x - 0.6), 3.0 * k, 3.0)], 0.14 * k, M.flat((40, 120, 220), 0.03, edged=False))
        cable(m, [(q * 1.4 * k, 3.4 * k, 2.2), (q * 1.8 * k, 3.6 * k, 0.0), (q * max(2.6, x - 4.4), 3.3 * k, -2.6)], 0.14 * k, M.flat((226, 60, 40), 0.03, edged=False))
    chambers(m, s)


def xaxle_steer(m, s):
    """A beam with a kingpin at each end, set ahead of its wheels so that they trail; and a damper across it, so they don't shimmy."""
    k = big(s)
    paint = coated((38, 74, 132), 0.06)
    cradle(m, s, paint, ends=False)
    m.box("trim", -(s.track - 3.0 * k), -0.7 * k, -0.9 * k, s.track - 3.0 * k, 0.7 * k, 0.7 * k, paint, name="axle_beam", split=13)
    kingpins(m, s, paint)
    bags(m, s, 0.8 * k, 3.4 * k, 0.6)
    for q in (-1, 1):
        x = rail(s)
        m.rod("trim", (q * x, 1.4 * k, -4.6), (q * (x + 0.6), 0.2 * k, 0.0), 0.42 * k, paint, "trailing_arm", square=False)
    P.tube(m, "trim", (-2.8 * k, 0.1 * k, 2.4 * k), (1.0 * k, 0.1 * k, 2.4 * k), 0.55 * k, YELLOW, 8, "steering_damper", "xdamper%s" % k)
    m.rod("trim", (1.0 * k, 0.1 * k, 2.4 * k), (3.4 * k, 0.1 * k, 2.4 * k), 0.24 * k, M.chrome, "damper_rod", square=False)
    m.box("trim", 3.2 * k, -0.9 * k, 2.1 * k, 3.7 * k, 0.4 * k, 2.7 * k, M.iron, name="damper_clamp")
    m.box("trim", -3.2 * k, 0.0, 0.6 * k, -2.7 * k, 0.5 * k, 2.7 * k, paint, name="damper_tab")


def xaxle_drive(m, s):
    """What's at the back of a big truck, once more: a fat housing, and a box on it that sends half the drive on."""
    k = big(s)
    paint = coated((126, 34, 30), 0.07)
    cradle(m, s, coated((46, 48, 54), 0.08))
    solid_axle(m, s, 1.05 * k, paint)
    pumpkin(m, s, paint, IRON)
    leaves(m, s, 5, M.flat((62, 64, 70), 0.10), 6.0)
    chambers(m, s)


def xaxle_drive_steer(m, s):
    """The same, with a joint in each end; and a ram a side to turn them."""
    k = big(s)
    paint = coated((58, 60, 66), 0.08)
    cradle(m, s, paint)
    P.tube(m, "trim", (-(s.track - 4.6 * k), 0, 0), (s.track - 4.6 * k, 0, 0), 1.05 * k, paint, 8, "axle_housing", None)
    pumpkin(m, s, paint, ORANGE)
    boots(m, s)
    kingpins(m, s, ORANGE)
    for q in (-1, 1):
        P.tube(m, "trim", (q * 1.6 * k, -0.7 * k, 2.9 * k), (q * (s.track - 5.4 * k), -0.7 * k, 2.9 * k), 0.55 * k, M.black, 8, "steering_ram", None)
        m.rod("trim", (q * (s.track - 5.4 * k), -0.7 * k, 2.9 * k), (q * (s.track - 3.2 * k), -0.7 * k, 2.1 * k), 0.24 * k, M.chrome, "ram_rod", square=False)
        cable(m, [(q * 2.2 * k, -0.2 * k, 3.1 * k), (q * 2.8 * k, 1.8 * k, 3.6 * k), (q * 3.2 * k, high(s), 4.0)], 0.15 * k, BRAID)
        coil(m, q * (s.track - 5.2 * k), 1.0 * k, top(s) - 0.4, 0, 1.15 * k, ORANGE, 5, 0.0, 0.26 * k)
        m.rod("trim", (q * (s.track - 5.2 * k), 0.6 * k, 0), (q * (s.track - 5.2 * k), top(s), 0), 0.42 * k, M.black, "shock", square=False)


def xaxle_beam(m, s):
    """A cast beam a side that rocks on a pin through its middle, fore and aft, with an axle through each of its ends' rubber."""
    k = big(s)
    cast = coated((74, 82, 62), 0.10)
    cradle(m, s, coated((46, 48, 54), 0.08))
    solid_axle(m, s, 1.1 * k, cast)
    pumpkin(m, s, cast, YELLOW)
    x = s.track - 4.4 * (1.1 if s.heavy else 1.0)
    for q in (-1, 1):
        pts = [(-6.4, 0.5), (-3.2, -1.2), (0.0, -1.8), (3.2, -1.2), (6.4, 0.5)]
        for (z0, y0), (z1, y1) in zip(pts, pts[1:]):
            m.rod("trim", (q * x, y0 * k, z0), (q * x, y1 * k, z1), (0.75 * k, 0.62 * k), cast, "walking_beam")
        for z, y in (pts[0], pts[-1]):
            P.tube(m, "trim", (q * x - 0.75 * k, y * k, z), (q * x + 0.75 * k, y * k, z), 0.95 * k, M.rubber, 10, "beam_bush", "beambush%s" % k)
            P.tube(m, "trim", (q * x - 0.85 * k, y * k, z), (q * x + 0.85 * k, y * k, z), 0.4 * k, M.steel, 8, "beam_pin", "beampin%s" % k)
        m.box("trim", q * x - 1.0 * k, -2.6 * k, -1.5 * k, q * x + 1.0 * k, -0.6 * k, 1.5 * k, IRON, name="beam_saddle")
        for d in (-1, 1):  # the saddle's legs, up either side of the axle to the cradle
            m.rod("trim", (q * x, -1.0 * k, d * 1.6 * k), (q * rail(s), high(s) - 0.4 * k, d * 2.6), 0.5 * k, cast, "saddle_leg")
        m.rod("trim", (q * 2.2 * k, 2.2 * k, 0.4), (q * rail(s), high(s), 4.2), 0.34 * k, YELLOW, "torque_rod", square=False)


def xaxle_portal(m, s):
    """Its tube's up over the hubs' middles, with a case of gears down to each, and coils as tall as the tire."""
    k = big(s)
    up = 1.9 * k
    dark = coated((50, 52, 58), 0.06)
    cradle(m, s, dark)
    P.tube(m, "trim", (-(s.track - 3.0 * k), up, 0), (s.track - 3.0 * k, up, 0), 0.95 * k, dark, 8, "axle_housing", None)
    with m.placed((0, 0, 0), (0, 0, 0), (0, up, 0)):
        pumpkin(m, s, dark, GREEN, through=False)
    for q in (-1, 1):
        x = q * (s.track - 2.4 * k)
        m.box("trim", x - 0.85 * k, -1.7 * k, -1.7 * k, x + 0.7 * k, 3.6 * k, 1.7 * k, GREEN, name="portal_box")
        for i in range(6):
            y, z = (-1.3 + 2.2 * (i // 2)) * k, (-1.3 + 2.6 * (i % 2)) * k
            m.box("trim", x + q * 0.7 * k - 0.12, y - 0.2 * k, z - 0.2 * k, x + q * 0.7 * k + 0.12, y + 0.2 * k, z + 0.2 * k, M.steel, name="portal_bolt", share="xportalbolt%s" % k)
        P.tube(m, "trim", (x, 0, 0), (q * (s.track - 0.6), 0, 0), 0.9 * k, M.steel, 8, "hub", None)
        m.rod("trim", (x, 0.6 * k, 1.7 * k), (x - q * 0.6 * k, 0.6 * k, 2.6 * k), (0.26 * k, 0.5 * k), GREEN, "steering_arm")
        xs = q * (s.track - 5.0 * k)
        m.rod("trim", (xs, up + 0.8 * k, 0), (xs * 0.92, top(s) + 1.6, 0), 0.36 * k, M.chrome, "shock_rod", square=False)
        coil(m, xs * 0.98, up + 1.0 * k, top(s) + 1.3, 0, 1.1 * k, M.flat((232, 234, 238), 0.04), 7, xs * 0.05, 0.22 * k)
        for d in (-1, 1):
            m.rod("trim", (xs * 0.96, up - 0.6 * k, d * 0.9), (q * rail(s), up - 0.2, d * 6.2), 0.4 * k, GREEN, "link", square=False)
            P.tube(m, "trim", (q * rail(s) - 0.6, up - 0.2, d * 6.2), (q * rail(s) + 0.6, up - 0.2, d * 6.2), 0.62 * k, M.rubber, 8, "link_end", "xlinkend%s" % k)
    m.rod("trim", (-(s.track - 3.0 * k), 0.6 * k, 2.6 * k), (s.track - 3.0 * k, 0.6 * k, 2.6 * k), 0.32 * k, M.steel, "tie_rod", square=False)


def xaxle_sport(m, s):
    """Two forged wishbones a side, a coilover through them, and a little differential on a cradle of tubes."""
    k = big(s)
    gold = M.brushed((214, 168, 62))
    x0, y = 4.4 * k, high(s)
    for q in (-1, 1):
        for z in (-3.4, 3.4):
            m.rod("trim", (q * x0, -1.2 * k, z), (q * x0, y, z), 0.3 * k, BRIGHT, "cradle_tube", square=False)
        for yy in (-1.2 * k, y):
            m.rod("trim", (q * x0, yy, -3.8), (q * x0, yy, 3.8), 0.32 * k, BRIGHT, "cradle_tube", square=False)
        m.box("trim", q * rail(s) - 0.9 * k, y - 0.1, -1.4, q * rail(s) + 0.9 * k, y + 0.5 * k, 1.4, BRIGHT, name="cradle_plate")
    for z in (-3.4, 3.4):
        for yy in (-1.2 * k, y):
            m.rod("trim", (-x0, yy, z), (x0, yy, z), 0.3 * k, BRIGHT, "cradle_tube", square=False)
    arms(m, x0, s.track - 2.4, -1.0 * k, -1.5 * k, gold, 2.6, 0.36 * k)
    arms(m, x0 + 0.4, s.track - 2.6, 1.9 * k, 1.8 * k, gold, 1.8, 0.28 * k)
    knuckle(m, s, BRIGHT)
    P.lathe(m, "trim", (0, 0, 0), [(-2.2 * k, 0.8 * k), (-1.0 * k, 1.5 * k), (0.8 * k, 1.6 * k), (1.5 * k, 1.2 * k)], 10, C.fins((150, 153, 160)), "axle_center")
    P.roundel(m, "trim", (0, 0, 1.55 * k), 2, 1, 1.25 * k, gold, "axle_cover")
    flange(m, (0, 0, -2.4 * k), -1, k)
    m.rod("trim", (0, 0, -2.8 * k), (0, 0.4 * k, -7.2), 0.55 * k, M.mesh((34, 35, 39), (52, 54, 60), 0.5), "prop_shaft", square=False)
    for q in (-1, 1):
        m.rod("trim", (q * 1.5 * k, 0, 0), (q * (s.track - 2.6), 0, 0), 0.34 * k, M.steel, "half_shaft", square=False)
        for x, r in ((2.0 * k, 0.95), (2.6 * k, 0.75), (s.track - 3.4 * k, 0.95), (s.track - 4.0 * k, 0.75)):
            P.tube(m, "trim", (q * (x - 0.25), 0, 0), (q * (x + 0.25), 0, 0), r * k, M.rubber, 8, "axle_boot", "xsboot%s%s" % (r, k))
    C.shock(m, s, BLUE, BRIGHT, top(s), 0.85, 6, gold)


# ---------------------------------------------------------------- steering for all of them

def pump(m, x, y, z, k, mat):
    m.box("trim", x - 1.3 * k, y - 0.7 * k, z - 0.8 * k, x + 1.3 * k, y + 0.9 * k, z + 0.8 * k, mat, name="valve_block")
    for i in range(3):
        P.tube(m, "trim", (x + (i - 1) * 0.8 * k, y + 0.9 * k, z), (x + (i - 1) * 0.8 * k, y + 1.5 * k, z), 0.3 * k, M.steel, 6, "valve", "xvalve%s" % k)


def steering_crab(m, s):
    """An ordinary rack with a ram along the back of it, in orange."""
    C.steering(m, s, ORANGE, BRIGHT)
    P.tube(m, "trim", (-3.0, 0.9, 2.6), (1.4, 0.9, 2.6), 0.62, DARK, 8, "steering_ram", None)
    m.rod("trim", (1.4, 0.9, 2.6), (4.4, 0.6, 2.6), 0.26, M.chrome, "ram_rod", square=False)
    m.box("trim", 4.1, -0.8, 2.2, 4.8, 1.0, 3.0, ORANGE, name="ram_clamp")
    cable(m, [(-2.4, 1.5, 2.6), (-3.0, 3.0, 3.2), (-4.4, 3.6, 5.0)], 0.15, BRAID)
    cable(m, [(0.8, 1.5, 2.6), (0.2, 3.2, 3.4), (-3.6, 3.9, 5.2)], 0.15, BRAID)


def steering_crab_rear(m, s):
    """And at the back: a ram across the axle that turns both of its wheels, and the valves that say how far."""
    k = big(s)
    y, x = -0.6 * k, s.track - 2.4
    P.tube(m, "trim", (-3.4 * k, y, 2.6 * k), (3.4 * k, y, 2.6 * k), 0.72 * k, ORANGE, 8, "steering_ram", None)
    for q in (-1, 1):
        P.tube(m, "trim", (q * 3.2 * k, y, 2.6 * k), (q * 3.6 * k, y, 2.6 * k), 0.9 * k, DARK, 8, "ram_cap", "xramcap%s" % k)
        m.rod("trim", (q * 3.6 * k, y, 2.6 * k), (q * 5.2 * k, y, 2.6 * k), 0.34 * k, M.chrome, "ram_rod", square=False)
        m.rod("trim", (q * 5.2 * k, y, 2.6 * k), (q * x, y + 0.2, 1.8 * k), 0.28 * k, M.steel, "tie_rod")
        m.box("trim", q * x - 0.45 * k, y - 0.4 * k, 1.3 * k, q * x + 0.45 * k, y + 0.7 * k, 2.2 * k, ORANGE, name="tie_rod_end")
        cable(m, [(q * 2.6 * k, y + 0.7 * k, 2.6 * k), (q * 2.4 * k, 1.6 * k, 3.4 * k), (q * 0.8 * k, 2.4 * k, 3.2 * k)], 0.15 * k, BRAID)
    pump(m, 0.0, 2.2 * k, 3.0 * k, k, ALU)


def rams(m, s, z, mat):
    """One ram for each wheel, out from the middle."""
    k = big(s)
    x = s.track - 2.4
    for q in (-1, 1):
        a, b = (q * 1.0 * k, -0.5 * k, z), (q * x, -0.5 * k, 1.8 * k)
        mid = [a[i] + (b[i] - a[i]) * 0.56 for i in range(3)]
        m.rod("trim", a, mid, 0.66 * k, mat, "steering_ram", square=False)
        m.rod("trim", mid, b, 0.32 * k, M.chrome, "ram_rod", square=False)
        m.box("trim", b[0] - 0.5 * k, b[1] - 0.5 * k, b[2] - 0.5 * k, b[0] + 0.5 * k, b[1] + 0.5 * k, b[2] + 0.5 * k, IRON, name="ram_end", share="xramend%s" % k)
        for t in (0.12, 0.46):
            p = [a[i] + (b[i] - a[i]) * t for i in range(3)]
            cable(m, [(p[0], p[1] + 0.6 * k, p[2]), (p[0] * 0.8, 1.6 * k, z + 0.5), (q * 0.6 * k, 2.2 * k, z + 0.3)], 0.17 * k, BRAID)
    m.box("trim", -1.3 * k, -1.2 * k, z - 0.6 * k, 1.3 * k, 0.2 * k, z + 0.6 * k, mat, name="ram_bracket")


def steering_heavy_all(m, s):
    """No rack: a ram a side, and a box for the shaft from the wheel to turn."""
    k = big(s)
    rams(m, s, 2.9 * k, YELLOW)
    m.box("trim", -5.8, -0.4, 2.6 * k, -3.8, 2.2, 2.6 * k + 2.2, IRON, name="steering_box")
    m.rod("trim", (-4.8, 1.8, 3.6 * k), (-6.0, 4.8, 8.0), 0.3, M.steel, "steering_shaft")
    pump(m, 0.0, 2.0 * k, 3.0 * k, k, DARK)


def steering_heavy_all_rear(m, s):
    k = big(s)
    rams(m, s, 2.9 * k, YELLOW)
    P.tube(m, "trim", (-1.8 * k, 2.6 * k, 3.4 * k), (1.8 * k, 2.6 * k, 3.4 * k), 0.95 * k, DARK, 10, "ram_tank", "xramtank%s" % k)
    P.tube(m, "trim", (1.8 * k, 2.6 * k, 3.4 * k), (2.2 * k, 2.6 * k, 3.4 * k), 0.5 * k, YELLOW, 8, "tank_cap", "xtankcap%s" % k)


def corner(m, s):
    """A motor stood on end over each wheel's knuckle, with a ring of teeth under it: there's nothing between one side and the other but a wire."""
    k = big(s)
    x = s.track - 2.9 * k
    y = min(top(s) - 2.6, 3.2 * k)
    for q in (-1, 1):
        m.ring("trim", (q * x, 2.3 * k, 0), 0.7 * k, 1.35 * k, 0.28 * k, 12, M.gold, 1, "steer_ring", "xsteerring%s" % k)
        for i in range(12):
            t = 2 * math.pi * i / 12
            m.box("trim", q * x + 1.4 * k * math.cos(t) - 0.14 * k, 2.08 * k, 1.4 * k * math.sin(t) - 0.14 * k, q * x + 1.4 * k * math.cos(t) + 0.14 * k, 2.52 * k, 1.4 * k * math.sin(t) + 0.14 * k,
                  M.gold, name="steer_tooth", share="xsteertooth%s" % k)
        P.tube(m, "trim", (q * x, 2.7 * k, 0), (q * x, y + 1.4 * k, 0), 0.95 * k, C.fins((58, 62, 72)), 10, "steer_motor", None)
        P.tube(m, "trim", (q * x, y + 1.4 * k, 0), (q * x, y + 1.7 * k, 0), 1.05 * k, C.HV, 10, "steer_motor_cap", "xmotorcap%s" % k)
        m.box("trim", q * (x - 1.2 * k) - 0.3 * k, 1.8 * k, -0.9 * k, q * (x - 1.2 * k) + 0.3 * k, y + 1.0 * k, 0.9 * k, BRIGHT, name="motor_bracket")
        cable(m, [(q * x, y + 1.8 * k, 0), (q * (x - 1.4 * k), y + 2.2 * k, 1.2), (q * 3.2, y + 0.6 * k, 2.6), (0, y, 2.8)], 0.17 * k, C.HV)
    m.box("trim", -1.4 * k, y - 0.7 * k, 2.2, 1.4 * k, y + 0.5 * k, 3.4, M.flat((236, 238, 242), 0.03), name="steer_box")
    m.box("trim", -0.9 * k, y + 0.5 * k, 2.4, 0.9 * k, y + 0.62 * k, 3.2, BLUE, name="steer_label")


def steering_corner(m, s):
    corner(m, s)


def steering_corner_rear(m, s):
    corner(m, s)


PARTS = {id: ("axle", fn) for id, fn in dict(globals()).items() if id.startswith("xaxle_") or id.startswith("steering_") and id.endswith("_rear")}
PARTS |= {id: ("steer", fn) for id, fn in dict(globals()).items() if id in ("steering_crab", "steering_heavy_all", "steering_corner")}
