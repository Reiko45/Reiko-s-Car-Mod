"""Custom motorcycles' rims, tires, brakes and sprockets: each about its axle, on the middle of the bike. Rims are dyed."""
import math

import numpy as np

import bike_dims as D
import mats as M
import parts as P
from custom_frames import bolt
from custom_wheels import treadface, wall
from kit import S

RIM = 0.72  # of the tire's radius
ZERO = np.zeros(3)
PAINT = M.brushed((236, 236, 238), 0.05, edged=False)
FLAT = M.flat((232, 232, 235), 0.04)
BLACK, IRON, ALU = M.flat((34, 35, 38), 0.05), M.flat((78, 80, 86), 0.08), M.brushed((186, 189, 196), 0.07)


def segments(r):
    return 14 if r < 4 else 18 if r < 6 else 20


# ---------------------------------------------------------------- tires

def tire(kind, letters=None, band=None, wide=1.0, lugs=0.0, bald=False, square=0.58, block=False):
    def f(m, w):
        r, R, h, n = w.r, w.r * RIM, w.w * wide / 2, segments(w.r)
        face = "road" if lugs else kind
        m.ring("trim", ZERO, r - 1.0, r - 0.34, h, n, {"*": M.rubber, "up": treadface(face, h)}, 0, "tire_tread", "shoulder")
        m.ring("trim", ZERO, r - 0.45, r, h * square, n, {"*": M.rubber, "up": treadface(face, h * square)}, 0, "tire_tread", "tread")
        side = wall(r - 0.2, R, letters, band, bald)
        for turn in (0, 180):
            with m.placed((0, turn, 0)):
                P.disc(m, "trim", ZERO, -h, r - 0.4, side, R - 0.12, "wall", "tire_wall")
        if lugs:
            rub = M.flat((33, 33, 35), 0.08)
            for i in range(n):
                with m.placed((-360.0 * (i + 0.5) / n, 0, 0)):
                    k = 0.42 if block else 0.36
                    if i % 2:
                        for s in (-1, 1):
                            m.box("trim", s * h * 0.62 - h * 0.34, r - 0.7, -0.46, s * h * 0.62 + h * 0.34, r - 0.15 + lugs, 0.46, rub, name="knob", share="knobside")
                    else:
                        m.box("trim", -h * k, r - 0.2, -0.5, h * k, r + lugs, 0.5, rub, name="knob", share="knob")
    return "bike_wheel", f


# ---------------------------------------------------------------- rims

def barrel(m, w, bone="body", mat=None, deep=0.55):
    """The hoop the tire's on, open through the middle."""
    R, h, n = w.r * RIM, w.w / 2, 12 if w.r < 4 else 16
    m.ring(bone, ZERO, R - deep, R + 0.06, h * 0.72, n, mat or PAINT, 0, "rim", "barrel")
    for s in (-1, 1):
        m.ring(bone, (s * h * 0.78, 0, 0), R - 0.22, R + 0.14, h * 0.1, n, mat or PAINT, 0, "rim_lip", "lip")
    return R, h


def hub(m, w, mat, size=0.24, wide=0.95, bone="trim"):
    R, h = w.r * RIM, w.w / 2
    P.tube(m, bone, (-h * wide, 0, 0), (h * wide, 0, 0), R * size, mat, 10, "hub", "hub")
    P.tube(m, "trim", (-h - 0.35, 0, 0), (h + 0.35, 0, 0), max(0.32, R * 0.1), M.steel, 8, "axle_spacer", "spacer")


def wires(c, R, n, metal):
    def f(F, rgba):
        rr, th = P.polar(F, c)
        on = np.zeros(rr.shape, bool)
        for lean in (-1, 1):
            seg = 2 * math.pi / n
            a = th + lean * 0.46 * (1 - rr / R)
            on |= np.abs((a + seg / 2) % seg - seg / 2) * rr < 0.13
        rgba[..., :3] = np.array(metal) * (0.85 + 0.2 * np.cos(th * 2)[..., None])
        rgba[..., 3] = np.where(on & (rr < R), 255, 0)
    return f


def wire(hoop=M.chrome, bone="trim", spokes=(214, 217, 223), n=18, fat=False):
    def f(m, w):
        R, h = barrel(m, w, bone, hoop)
        hub(m, w, M.chrome if not fat else M.brushed((214, 170, 74), 0.06), 0.22)
        for s in (-1, 1):
            if fat:
                for i in range(12):
                    t = math.pi * 2 * i / 12
                    a = (s * h * 0.62, R * 0.2 * math.cos(t), R * 0.2 * math.sin(t))
                    q = t + 0.35 * (1 if i % 2 else -1)
                    m.rod("trim", a, (s * h * 0.2, (R - 0.3) * math.cos(q), (R - 0.3) * math.sin(q)), 0.13, M.chrome, "fat_spoke", share="fatspoke")
            else:
                P.disc(m, "trim", ZERO, s * h * 0.42, R - 0.25, wires(ZERO, R, n, spokes), 0, "wire", "spokes")
            m.ring("trim", (s * h * 0.8, 0, 0), R * 0.16, R * 0.3, 0.14, 12, M.chrome, 0, "hub_flange", "flange")
    return "bike_wheel", f


def cast(n, wide=0.075, thick=0.34, split=13, twist=0.0, bone="body", mat=None):
    def f(m, w):
        R, h = barrel(m, w)
        coat = mat or FLAT
        hub(m, w, coat, 0.26, 0.92, bone)
        for i in range(n):
            with m.placed((360.0 * i / n, 0, 0)):
                for s in ((-1, 1) if split else (0,)):
                    m.box(bone, -h * thick, R * 0.14, -R * wide, h * thick, R - 0.3, R * wide, coat, rot=(s * split + twist, 0, 0), pivot=(0, R * 0.12, 0), name="spoke", share="spoke")
    return "bike_wheel", f


def solid(m, w):
    """A dished disc, with a ring of rivets."""
    R, h = barrel(m, w)
    hub(m, w, M.chrome, 0.2, 1.0)

    def face(F, rgba):
        rr, th = P.polar(F, ZERO)
        PAINT(F, rgba)
        rgba[..., :3] *= (0.86 + 0.18 * np.cos((rr / R) * 5.0))[..., None]
        seg = 2 * math.pi / 14
        q = np.hypot(rr - R * 0.8, ((th + seg / 2) % seg - seg / 2) * R * 0.8)
        rgba[q < 0.24, :3] = (150, 152, 158)
    for s in (-1, 1):
        P.disc(m, "body", ZERO, s * h * 0.6, R - 0.1, face, 0, "face", "rim_face")


def billet(m, w):
    """Cut from a solid block: curved blades, polished."""
    R, h = barrel(m, w, "trim", M.chrome)
    hub(m, w, M.chrome, 0.26)
    for i in range(6):
        with m.placed((60.0 * i, 0, 0)):
            m.rod("body", (0, R * 0.18, 0), (0, R * 0.55, R * 0.26), (h * 0.42, 0.34), FLAT, "blade", share="blade1")
            m.rod("body", (0, R * 0.52, R * 0.24), (0, R - 0.2, R * 0.14), (h * 0.42, 0.34), FLAT, "blade", share="blade2")


def carbon(m, w):
    weave = M.on(M.flat((38, 39, 43), 0.03), woven)
    R, h = w.r * RIM, w.w / 2
    m.ring("trim", ZERO, R - 0.5, R + 0.06, h * 0.72, 16, weave, 0, "rim", "barrel")
    for s in (-1, 1):  # a pinstripe round it takes the dye
        m.ring("body", (s * h * 0.76, 0, 0), R - 0.2, R + 0.12, h * 0.1, 16, PAINT, 0, "rim_stripe", "lip")
    hub(m, w, M.brushed((214, 170, 74), 0.06), 0.22, 0.9)
    for i in range(7):
        with m.placed((360.0 * i / 7, 0, 0)):
            m.box("trim", -h * 0.36, R * 0.14, -R * 0.07, h * 0.36, R - 0.3, R * 0.07, weave, rot=(9, 0, 0), pivot=(0, R * 0.12, 0), name="spoke", share="spoke")


def woven(F, rgba):
    i, j = np.floor(F.a * S).astype(int), np.floor(F.b * S).astype(int)
    rgba[((i + j) % 4 < 2), :3] *= 1.35


def split_rim(m, w):
    """Pressed steel, in two halves, as a mini bike or a scooter has."""
    R, h = barrel(m, w)
    hub(m, w, IRON, 0.3)
    n = 5

    def face(F, rgba):
        rr, th = P.polar(F, ZERO)
        FLAT(F, rgba)
        seg = 2 * math.pi / n
        hole = np.hypot(rr - R * 0.6, ((th + seg / 2) % seg - seg / 2) * R * 0.6) < R * 0.2
        rgba[..., 3] = np.where(hole, 0, 255)
    for s in (-1, 1):
        P.disc(m, "body", ZERO, s * h * 0.45, R - 0.1, face, 0, "face", "rim_face")
        for i in range(n):
            t = 2 * math.pi * (i + 0.5) / n
            m.box("trim", s * h * 0.45 - 0.2, R * 0.42 * math.cos(t) - 0.2, R * 0.42 * math.sin(t) - 0.2, s * h * 0.45 + 0.2, R * 0.42 * math.cos(t) + 0.2, R * 0.42 * math.sin(t) + 0.2,
                  M.steel, name="lug_nut", share="lug")


# ---------------------------------------------------------------- brakes: the front one leans back with the fork, its calipers behind the legs

def rotor(m, x, r, wave=False, holes=True, carrier=M.flat((52, 54, 60), 0.04)):
    def f(F, rgba):
        rr, th = P.polar(F, ZERO)
        k = 176 + 14 * np.cos(th * 2)
        if holes:
            hole = (np.floor((th + rr * 0.5) * 6 / math.pi * 2).astype(int) % 2 == 0) & (np.abs(rr - r * 0.78) < 0.26)
            k[hole] = 60
        rgba[..., :3] = k[..., None]
        if wave:
            rgba[..., 3] = np.where(rr < r * (0.94 + 0.06 * np.cos(th * 10)), 255, 0)
    P.disc(m, "trim", ZERO, x, r, f, r * 0.55, "rotor", "brake_disc")
    P.disc(m, "trim", ZERO, x + 0.05 * np.sign(x), r * 0.6, carrier, r * 0.2, "carrier", "brake_disc")


def caliper(m, w, x, r, mat, big=1.0):
    """On the back of the fork leg, or over the swingarm."""
    a = (0.62, 0.62) if w.front else (0.55, -0.72)
    y, z = r * a[0] * 1.15, r * a[1] * 1.15
    s = np.sign(x)
    m.box("trim", x - 0.55, y - 1.15 * big, z - 0.62 * big, x + 0.55, y + 1.15 * big, z + 0.62 * big, mat, rot=(-38 if w.front else 48, 0, 0), name="brake_caliper", share="caliper%d" % s)
    if w.front:
        m.rod("trim", (x, y + 0.8, z - 0.2), (s * D.LEGS, y + 0.6, 0.4), 0.3, IRON, "caliper_bracket")
        m.rod("trim", (x, y + 1.0, z), (s * (D.LEGS - 0.4), y + 5.0, 1.0), 0.12, BLACK, "brake_line")
    else:
        m.rod("trim", (x, y, z - 0.4), (x + 0.3 * s, 0.6, z - 1.0), 0.28, IRON, "caliper_bracket")


def drum(m, w):
    h, r = w.w / 2, w.r * 0.42
    x = -h * 0.72 if w.front else h * 0.72
    s = np.sign(x)
    P.tube(m, "trim", (x - s * 0.2, 0, 0), (x + s * 0.55, 0, 0), r, M.on(ALU, M.slats((180, 183, 190), (96, 98, 104), 0.5, 0.25)), 14, "brake_drum", "drum")
    P.tube(m, "trim", (x + s * 0.5, 0, 0), (x + s * 0.8, 0, 0), r * 0.7, ALU, 12, "brake_plate", "drumplate")
    m.rod("trim", (x + s * 0.8, r * 0.5, 0), (x + s * 0.8, r * 0.5 + 0.3, -1.3), 0.16, M.steel, "brake_arm")
    m.rod("trim", (x + s * 0.7, -r * 0.4, 0.2), (x + s * 0.7, 0.5 if w.front else -0.2, 2.4 if w.front else -3.2), 0.2, IRON, "torque_arm")
    m.rod("trim", (x + s * 0.8, r * 0.5 + 0.3, -1.3), (s * D.LEGS, r + 3.6, 0.8) if w.front else (x + s * 0.8, 0.4, -5.0), 0.1, BLACK, "brake_cable")


def disc(twin=False, mat=IRON, r=0.52, wave=False, big=1.0):
    def f(m, w):
        h = w.w / 2
        x = h * 0.72 + 0.26
        R = w.r * (r if w.front else r * 0.78)
        for s in ((-1, 1) if twin and w.front else (-1,) if w.front else (1,)):
            rotor(m, s * x, R, wave)
            caliper(m, w, s * x, R, mat, big if w.front else 0.8)
    return "bike_wheel", f


# ---------------------------------------------------------------- the back sprocket, on the left; it turns with the wheel

def sprocket(size, mat, holes=5):
    def f(m, w):
        r = w.r * size
        x = -(w.w / 2 + 0.38)

        def face(F, rgba):
            rr, th = P.polar(F, ZERO)
            mat(F, rgba)
            n = max(18, int(round(r * 9)))
            tooth = rr < r * (0.955 + 0.045 * np.sign(np.cos(th * n)))
            seg = 2 * math.pi / holes
            gap = (np.abs(rr - r * 0.55) < r * 0.17) & (np.abs((th + seg / 2) % seg - seg / 2) * r * 0.55 < r * 0.24)
            rgba[..., 3] = np.where(tooth & ~gap, 255, 0)
        P.disc(m, "trim", ZERO, x, r, face, r * 0.2, "sprocket", "sprocket")
        P.disc(m, "trim", ZERO, x + 0.14, r, face, r * 0.2, "sprocket", "sprocket")
        for i in range(holes):
            t = 2 * math.pi * (i + 0.5) / holes
            bolt(m, x - 0.05, r * 0.36 * math.cos(t), r * 0.36 * math.sin(t), 0, 0.2)
    return "bike_wheel", f


SPROCKETS = {"sprocket_standard": 0.42, "sprocket_short": 0.52, "sprocket_tall": 0.33}  # against the wheel: the chain goes round them

PARTS = {
    "rim_bike_wire": wire(), "rim_bike_colored": wire(None, "body"), "rim_bike_fat_spoke": wire(None, "body", fat=True),
    "rim_bike_mag": cast(7, 0.06, 0.4, 0), "rim_bike_cast": cast(5, 0.07, 0.34, 13), "rim_bike_race": cast(3, 0.085, 0.3, 17), "rim_bike_star": cast(6, 0.13, 0.3, 0),
    "rim_bike_solid": ("bike_wheel", solid), "rim_bike_billet": ("bike_wheel", billet), "rim_bike_carbon": ("bike_wheel", carbon), "rim_bike_split": ("bike_wheel", split_rim),
    "tire_bike_street": tire("road"), "tire_bike_whitewall": tire("road", band=(0.14, 0.58, (232, 230, 222))), "tire_bike_sport": tire("sport"), "tire_bike_slick": tire("slick", (222, 196, 60)),
    "tire_bike_vintage": tire("terrain", (150, 150, 146), square=0.8), "tire_bike_dual_sport": tire("terrain", lugs=0.16, block=True), "tire_bike_knobby": tire("mud", lugs=0.5),
    "tire_bike_worn": tire("bald", bald=True),
    "brake_bike_drum": ("bike_wheel", drum), "brake_bike_disc": disc(), "brake_bike_twin": disc(True, M.flat((150, 153, 160), 0.05)),
    "brake_bike_radial": disc(True, M.flat((206, 40, 36), 0.03), 0.56, True, 1.15),
    "sprocket_standard": sprocket(SPROCKETS["sprocket_standard"], M.steel), "sprocket_short": sprocket(SPROCKETS["sprocket_short"], M.brushed((214, 170, 74), 0.06), 6),
    "sprocket_tall": sprocket(SPROCKETS["sprocket_tall"], M.flat((52, 54, 60), 0.05), 4),
}
