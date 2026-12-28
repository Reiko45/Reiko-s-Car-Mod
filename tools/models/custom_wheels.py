"""Rims and tires: one corner's, on the left, about its axle; the ones on the right are these turned about. Rims are dyed."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from kit import S, grain, noise, smooth

RIM = 0.66  # of the tire's radius
ZERO = np.zeros(3)
PAINT = (236, 236, 238)


# ---------------------------------------------------------------- tires

def wall(r, R, letters=None, band=None, bald=False):
    """The sidewall, with raised lettering, or a white band."""
    def f(F, rgba):
        rr, th = P.polar(F, ZERO)
        t = (rr - R) / (r - R)
        k = 30 + 7 * smooth(0.75, 0.4, t) - 5 * smooth(0.35, 0.0, t)
        k[np.abs(t - 0.86) < 0.07] -= 8
        rgba[..., :3] = (k * (1 + 0.06 * (grain(F.P, 3) - 0.5)))[..., None] * np.array([1, 1, 1.04])
        if band:
            on = (t > band[0]) & (t < band[1])
            rgba[on, :3] = np.array(band[2], float) * (1 + 0.03 * (grain(F.P, 5)[on] - 0.5))[:, None]
        if letters is not None:
            on = (np.abs(t - 0.5) < 0.2) & (np.modf(np.abs(th) / math.pi * 1.5 + 0.2)[0] < 0.5) & (np.floor(th * r * S * 0.7).astype(int) % 3 != 0)
            rgba[on, :3] = letters
        if bald:
            crack = noise(F.P, 0.9, 31) > 0.72
            rgba[crack, :3] = (62, 58, 52)
    return f


def treadface(kind, half):
    def f(F, rgba):
        wide = F.w < F.h * 0.9
        x = (F.a - F.w / 2) if wide else (F.b - F.h / 2)
        y = F.b if wide else F.a
        ax = np.abs(x)
        k = np.full(F.x.shape, 35.0)
        q = np.floor(y * S).astype(int)
        if kind == "road":
            k[np.abs(ax - half * 0.4) < 0.2] = 14
            k[(ax > half * 0.55) & (q % 3 == 0)] = 18
        elif kind == "sport":
            k[np.abs(ax - half * 0.25) < 0.2] = 14
            k[(np.floor((y + ax * 1.2) * S).astype(int) % 5 == 0) & (ax > half * 0.35)] = 16
        elif kind == "slick":
            k += 4 * np.cos(ax / half * 1.4)
        elif kind == "bald":
            k = 44 + 16 * noise(F.P, 1.2, 13)
            k[(noise(F.P, 0.8, 17) > 0.74)] = 74  # the cords
        elif kind == "terrain":
            k[(np.floor((y + ax) * S / 2).astype(int) % 3 == 0)] = 14
            k[ax < 0.2] = 14
        elif kind == "snow":
            k[(q % 2 == 0)] = 20
            k[np.abs(ax - half * 0.5) < 0.2] = 12
            k[(np.floor(y * S / 2).astype(int) % 3 == 1) & (np.abs(ax - half * 0.72) < 0.14)] = 190  # studs
        rgba[..., :3] = (k * (1 + 0.05 * (grain(F.P, 9) - 0.5)))[..., None] * np.array([1, 1, 1.04])
    return f


def tire(kind, letters=None, band=None, wide=1.0, lugs=0.0, square=0.3, bald=False):
    def f(m, r):
        R, h = r * RIM, D.TREAD[r] * wide / 2
        n = 16 if r < 6.5 else 20
        m.ring("trim", ZERO, r - 1.1, r, h - square, n, {"*": M.rubber, "up": treadface("road" if kind == "mud" else kind, h - square)}, 0, "tire_tread", "tread")
        w = wall(r, R, letters, band, bald)
        P.disc(m, "trim", ZERO, -h, r - 0.12, w, R - 0.1, "wall", "tire_wall")
        P.roundel(m, "trim", (h, 0, 0), 0, 1, r - 0.12, w, "tire_wall")
        if lugs:
            for i in range(n):
                with m.placed((-360.0 * (i + 0.5) / n, 0, 0)):
                    s = 1 if i % 2 else -1
                    m.box("trim", s * h * 0.42 - h * 0.52, r - 0.1, -0.6, s * h * 0.42 + h * 0.52, r + lugs, 0.6, M.flat((33, 33, 35), 0.08), name="tire_lug", share="lug%d" % s)
                    m.box("trim", s * h - 0.18, r - 1.1, -0.45, s * h + 0.18, r + lugs, 0.45, M.flat((33, 33, 35), 0.08), name="tire_lug", share="sidelug%d" % s)
    return "wheel", f


# ---------------------------------------------------------------- rims

def barrel(m, r, deep, bone="body", mat=None, lip=None):
    R, h = r * RIM, D.TREAD[r] / 2
    n = 12 if r < 6.5 else 16
    m.ring(bone, ZERO, R - 0.35, R + 0.05, h - 0.05, n, mat or M.brushed(PAINT, 0.05, edged=False), 0, "rim", "barrel")
    if lip:
        m.ring("trim", (-h - 0.05, 0, 0), R - 0.3, R + 0.25, 0.14, n, lip, 0, "rim_lip", "lip")


def lugs(m, r, x, n=5, mat=None, size=0.18):
    R = r * RIM
    for i in range(n):
        t = 2 * math.pi * (i + 0.5) / n
        a, b, e = 0.36 * R * math.cos(t), 0.36 * R * math.sin(t), size * r / 5
        m.box("trim", x - 0.2 * r / 5, a - e, b - e, x + 0.05, a + e, b + e, mat or M.flat((212, 214, 220), 0.02, edged=False), name="lug_nut", share="nut")


def hub(m, r, x, mat, out=0.3, size=0.2):
    q = size * r * RIM
    m.box("trim", x - out, -q, -q, x + 0.2, q, q, mat, name="center_cap", share="hub")
    m.box("trim", x - out - 0.02, -q * 0.7, -q * 0.7, x + 0.1, q * 0.7, q * 0.7, mat, rot=(45, 0, 0), pivot=(x - out, 0, 0), name="center_cap", share="hub2")


def spoked(style, deep, cap, lip=None, two=True, lug=None, n=5, metal=PAINT, bone="body"):
    """A cast wheel: its face cut out to a pattern, with a second behind for thickness."""
    def f(m, r):
        k = (r / 5) ** 0.7
        R, x = r * RIM, -D.TREAD[r] / 2 + deep * k
        barrel(m, r, deep, bone, None if bone == "body" else M.chrome, lip)
        fc, bh = P._spokes(style, ZERO, R, metal)
        P.disc(m, bone, ZERO, x, R, fc, 0, "face", "rim_face")
        if two:
            P.disc(m, bone, ZERO, x + 0.35, R, bh, 0, "face2", "rim_face")
        hub(m, r, x, cap)
        lugs(m, r, x, n, lug)
    return "wheel", f


def hubcap(m, r):
    """A painted steel wheel behind a chrome cap."""
    x = -D.TREAD[r] / 2 + 0.4 * (r / 5) ** 0.7
    R = r * RIM
    barrel(m, r, 0.4, lip=M.chrome)
    P.disc(m, "body", ZERO, x, R, P._spokes("steel", ZERO, R, PAINT)[0], 0, "face", "rim_face")

    def cap(F, rgba):
        rr, th = P.polar(F, ZERO)
        M.chrome(F, rgba)
        q = R * 0.58
        rgba[..., :3] = np.where(np.cos(th - 0.7) > 0, 232, 188)[..., None] - (34 * (np.abs(rr - q * 0.75) < 0.16))[..., None] * 1.0
        rgba[rr < q * 0.35, :3] = (176, 34, 32)
    P.disc(m, "trim", ZERO, x - 0.45, R * 0.58, cap, 0, "cap", "hubcap")
    m.ring("trim", (x - 0.2, 0, 0), R * 0.5, R * 0.57, 0.24, 12, M.chrome, 0, "hubcap", "capside")


def wire(m, r):
    """Laced spokes, and a knock-off nut."""
    R, h = r * RIM, D.TREAD[r] / 2
    barrel(m, r, 0.4, "trim", M.chrome, M.chrome)

    def lace(phase, count=18):
        def f(F, rgba):
            rr, th = P.polar(F, ZERO)
            M.chrome(F, rgba)
            seg = 2 * math.pi / count
            t = th + phase * 0.35 * (rr / R)
            d = np.abs((t + seg / 2) % seg - seg / 2) * rr
            rgba[..., :3] = 214 if phase > 0 else 168
            rgba[..., 3] = np.where((d < 0.14) & (rr < R) | (rr > R * 0.9) & (rr < R) | (rr < R * 0.22), 255, 0)
        return f
    P.disc(m, "trim", ZERO, -h + 0.5, R, lace(1), 0, "lace", "wire_spokes")
    P.disc(m, "trim", ZERO, -h + 1.1, R, lace(-1), 0, "lace2", "wire_spokes")
    P.tube(m, "body", (-h - 0.1, 0, 0), (-h + 1.2, 0, 0), R * 0.24, M.brushed(PAINT, 0.04), 8, "wire_hub", "wirehub")
    for t in (0, 60, 120):
        m.box("trim", -h - 0.35, -R * 0.36, -0.22, -h - 0.1, R * 0.36, 0.22, M.chrome, rot=(t, 0, 0), pivot=(0, 0, 0), name="knock_off", share="knock")


def turbofan(m, r):
    """A flat, vaned cover, as on racing cars of the eighties."""
    R, h = r * RIM, D.TREAD[r] / 2
    barrel(m, r, 0.1, lip=M.brushed((206, 209, 216)))

    def fan(F, rgba):
        rr, th = P.polar(F, ZERO)
        seg = 2 * math.pi / 20
        q = (th + rr * 0.10) % seg
        k = np.where((rr > R * 0.42) & (rr < R * 0.92), np.where(q < seg * 0.42, 0.42, 1.0), 0.98)
        k = np.where(np.abs(rr - R * 0.42) < 0.13, 0.7, k)
        rgba[..., :3] = np.array(PAINT) * k[..., None]
    P.disc(m, "body", ZERO, -h + 0.02, R, fan, 0, "fan", "rim_face")
    hub(m, r, -h, M.flat((206, 170, 60), 0.03), 0.45, 0.24)


def beadlock(m, r):
    """A ring bolted round the edge to grip the tire."""
    R, h = r * RIM, D.TREAD[r] / 2
    spoked("steel", 0.9, M.black, None, False, n=6)[1](m, r)
    n = 12 if r < 6.5 else 16
    m.ring("trim", (-h - 0.15, 0, 0), R - 0.35, R + 0.5, 0.22, n, M.flat((52, 54, 60), 0.05), 0, "beadlock_ring", "bead")
    for i in range(n):
        t = 2 * math.pi * (i + 0.5) / n
        a, b = (R + 0.08) * math.cos(t), (R + 0.08) * math.sin(t)
        m.box("trim", -h - 0.52, a - 0.2, b - 0.2, -h - 0.3, a + 0.2, b + 0.2, M.flat((214, 216, 222), 0.02, edged=False), name="beadlock_bolt", share="beadbolt")


PARTS = {
    "tire_worn": tire("bald", bald=True), "tire_standard": tire("road"), "tire_whitewall": tire("road", band=(0.22, 0.62, (228, 226, 218))),
    "tire_sport": tire("sport", letters=(214, 216, 220), wide=1.04, square=0.22), "tire_slick": tire("slick", letters=(236, 190, 40), wide=1.12, square=0.15),
    "tire_all_terrain": tire("terrain", letters=(206, 208, 212), wide=1.04, lugs=0.18), "tire_mud": tire("mud", wide=1.08, lugs=0.45),
    "tire_winter": tire("snow", wide=0.94),
    "rim_steel": spoked("steel", 0.5, M.flat((60, 62, 68), 0.05), None, False),
    "rim_hubcap": ("wheel", hubcap), "rim_wire": ("wheel", wire), "rim_turbofan": ("wheel", turbofan), "rim_beadlock": ("wheel", beadlock),
    "rim_five_spoke": spoked("five", 0.6, M.flat((40, 41, 45), 0.03)),
    "rim_ten_spoke": spoked("ten", 0.5, M.flat((40, 41, 45), 0.03)),
    "rim_mesh": spoked("mesh", 0.6, M.gold, M.chrome),
    "rim_muscle": spoked("torq", 1.1, M.chrome, M.chrome),
    "rim_deep_dish": spoked("three", 1.6, M.flat((180, 32, 34), 0.03), M.chrome, n=4),
    "rim_forged": spoked("twin", 0.35, M.flat((206, 40, 38), 0.03), lug=M.flat((60, 100, 220), 0.03, edged=False)),
}
