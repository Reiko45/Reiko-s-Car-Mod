"""Construction machines: the excavator, the bulldozer, the wheel loader and the crane.

Their arms, blades, tracks and turning cabs are bones of their own, which the game poses (client/model/MachineModel.java) from
the same sizes as here (construction/ArmGeometry.java): change them together. A bone's pin is its pivot, and it's built
pointing straight ahead (-z) from there, then turned to how it lies when the machine's folded up for the road.
"""
import math

import numpy as np

import mats as M
import parts as P
from body import Body, Cabin
from cars import eye, house, side_seams, top_seams
from kit import Model
from trucks import DARK, HAZARD, STEEL, YELLOW
from works import MESHED, lever

WORN = M.flat((104, 107, 114), 0.16)
CAST = M.flat((58, 60, 65), 0.10)
SHOE = M.flat((66, 67, 71), 0.16)
SOIL = M.flat((84, 82, 80), 0.2)
RAM = M.flat((52, 54, 60), 0.07)
LINK = 5.0


# ---------------------------------------------------------------- shapes

def crate(m, bone, x0, y0, z0, x1, y1, z1, mat, r=1.6, top=None, under=False, walls=True, name="cover"):
    """A box with its upright corners and its top edges taken off."""
    x0, x1 = sorted((x0, x1))

    def ring(y, d):
        a, b, c, e = x0 + d, x1 - d, z0 + d, z1 - d
        return [(a + r, y, c), (b - r, y, c), (b, y, c + r), (b, y, e - r), (b - r, y, e), (a + r, y, e), (a, y, e - r), (a, y, c + r)]
    mid = np.array([(x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2])
    low, high, lid = ring(y0, 0.0), ring(y1 - r, 0.0), ring(y1, r * 0.8)
    for i in range(8):
        j = (i + 1) % 8
        side = (np.array(low[i]) + np.array(low[j])) / 2 - mid
        side[1] = 0
        if walls:
            m.panel(bone, [low[i], low[j], high[j], high[i]], mat, out=side, name=name)
        m.surface(bone, [high[i], high[j], lid[j], lid[i]], mat, out=side + [0, 6, 0], name=name + "_edge", tol=0.4)
    m.panel(bone, lid, top or mat, out=(0, 1, 0), name=name + "_top")
    if under:
        m.panel(bone, low, M.dark, out=(0, -1, 0), name=name + "_under")


class Limb:
    """A moving part, built in its own lie: `a` is along it from its pin, `b` square to that (up, when it's level)."""

    def __init__(self, m, name, pin, paint=True):
        out, up, angle = pin
        self.m, self.name, self.up, self.out = m, name, up, out
        m.bone(name, (0, up, -out), (math.degrees(angle), 0, 0))
        if paint:
            m.bone(name + "_paint", (0, up, -out), (math.degrees(angle), 0, 0))
        self.paint = name + "_paint" if paint else name

    def p(self, x, a, b):
        return (x, self.up + b, -self.out - a)

    def box(self, x0, a0, b0, x1, a1, b1, mat, paint=False, **k):
        x, y, z = self.p(x0, a0, b0)
        u, v, w = self.p(x1, a1, b1)
        return self.m.box(self.paint if paint else self.name, x, y, z, u, v, w, mat, **k)

    def pin(self, a, b, half, r, mat=None, n=10, name="pin"):
        P.tube(self.m, self.name, self.p(-half, a, b), self.p(half, a, b), r, mat or M.chrome, n, name)

    def boss(self, a, b, half, r, mat=None, paint=True, n=12, name="boss"):
        P.tube(self.m, self.paint if paint else self.name, self.p(-half, a, b), self.p(half, a, b), r, mat or M.paint, n, name)

    def plate(self, x, pts, mat, paint=True, thick=0.0, name="plate"):
        """A flat, convex side plate through (a, b) points, at x."""
        self.m.panel(self.paint if paint else self.name, [self.p(x, a, b) for a, b in pts], mat, out=(np.sign(x) or 1, 0, 0), name=name)

    def girder(self, top, foot, half, mat=None, paint=True, name="girder", seams=True):
        """A box girder: its top and bottom edges are (a, b) points, as many of each; `half` its half width at each."""
        mat = mat or M.paint
        bone = self.paint if paint else self.name
        w = half if isinstance(half, (list, tuple)) else [half] * len(top)
        e = 0.7
        for i in range(len(top) - 1):
            (a0, t0), (a1, t1), (c0, f0), (c1, f1) = top[i], top[i + 1], foot[i], foot[i + 1]
            for s in (-1, 1):
                x0, x1 = s * w[i], s * w[i + 1]
                self.m.surface(bone, [self.p(x0, a0, t0 - e), self.p(x1, a1, t1 - e), self.p(x1, c1, f1), self.p(x0, c0, f0)], mat, out=(s, 0, 0), name=name)
                self.m.surface(bone, [self.p(x0, a0, t0 - e), self.p(x1, a1, t1 - e), self.p(x1 - s * e, a1, t1), self.p(x0 - s * e, a0, t0)], mat, out=(s, 1, 0), name=name + "_edge")
            self.m.surface(bone, [self.p(-w[i] + e, a0, t0), self.p(w[i] - e, a0, t0), self.p(w[i + 1] - e, a1, t1), self.p(-w[i + 1] + e, a1, t1)], mat, out=(0, 1, 0), name=name + "_top")
            self.m.surface(bone, [self.p(-w[i], c0, f0), self.p(w[i], c0, f0), self.p(w[i + 1], c1, f1), self.p(-w[i + 1], c1, f1)], mat, out=(0, -1, 0), name=name + "_under")
        for i, (u, v) in ((0, (-1, 0)), (-1, (1, 0))):
            a, t = top[i]
            c, f = foot[i]
            self.m.panel(bone, [self.p(-w[i], a, t - e), self.p(w[i], a, t - e), self.p(w[i], c, f), self.p(-w[i], c, f)], mat, out=(0, 0, -u), name=name + "_end")


def ram(m, name, foot, end, xs, barrel, rod, r=2.0, back=0.0):
    """A hydraulic cylinder (one at each of `xs`) lying from `foot` to `end`, both (out, up): its barrel and its rod are bones apart."""
    ang = math.atan2(end[1] - foot[1], end[0] - foot[0])
    a = Limb(m, "cyl_" + name, (foot[0], foot[1], ang), paint=False)
    b = Limb(m, "rod_" + name, (end[0], end[1], ang + math.pi), paint=False)
    for x in xs:
        P.tube(m, a.name, a.p(x, -back, 0), a.p(x, barrel, 0), r, RAM, 10, "ram")
        P.tube(m, a.name, a.p(x, barrel - 1.4, 0), a.p(x, barrel + 0.2, 0), r + 0.35, M.flat((86, 89, 96), 0.06), 10, "ram_collar")
        P.tube(m, a.name, a.p(x - r * 0.9, 0, 0), a.p(x + r * 0.9, 0, 0), r * 0.95, CAST, 8, "ram_eye")
        m.rod(a.name, a.p(x, 2.0, r + 0.5), a.p(x, barrel - 2.0, r + 0.5), 0.28, M.black, "ram_hose")
        P.tube(m, b.name, b.p(x, 0.6, 0), b.p(x, rod, 0), r * 0.55, M.chrome, 8, "ram_rod")
        P.tube(m, b.name, b.p(x - r * 0.9, 0, 0), b.p(x + r * 0.9, 0, 0), r * 0.85, CAST, 8, "ram_eye")


# ---------------------------------------------------------------- tracks

def cog(c, R, sprocket):
    """The side of a track's sprocket, or of the plain wheel at its other end."""
    def f(F, rgba):
        rr, th = P.polar(F, c)
        k = np.where(rr > R * 0.86, 92.0, np.where(rr > R * 0.78, 48.0, 74.0))
        if sprocket:
            hole = (np.abs(((th / (2 * np.pi) * 9) % 1) - 0.5) < 0.2) & (np.abs(rr - R * 0.58) < R * 0.13)
            k = np.where(hole, 24.0, k)
            bolt = (np.abs(((th / (2 * np.pi) * 9 + 0.5) % 1) - 0.5) < 0.11) & (np.abs(rr - R * 0.36) < 0.3)
            k = np.where(bolt, 150.0, k)
        else:
            k = np.where(np.abs(rr - R * 0.5) < 0.28, 50.0, k)
        k = np.where(rr < R * 0.24, 118.0, k)
        rgba[..., :3] = k[..., None] * np.array([1.0, 1.01, 1.05])
    return f


def track_wheel(m, name, x, y, z, r, w, sprocket):
    m.bone(name, (x, y, z))
    c = np.array([x, y, z], float)
    P.tube(m, name, (x - w / 2, y, z), (x + w / 2, y, z), r - 0.6, CAST, 14, "sprocket")
    for s in (-1, 1):
        P.roundel(m, name, (x + s * (w / 2 + 0.05), y, z), 0, s, r - 0.55, cog(c, r, sprocket), "sprocket_face")
    if sprocket:
        for i in range(12):
            with m.placed((i * 30.0, 0, 0), (x, y, z)):
                m.box(name, x - 1.3, y + r - 0.8, z - 0.75, x + 1.3, y + r + 0.5, z + 0.75, CAST, name="sprocket_tooth", share="tooth")


def tracks(m, base, x, w, front, back, r, paint):
    """Both tracks: x is the middle of each, w how wide, front and back where its end wheels are (z), r out to the ground.
    The links are a pitch apart, and the game runs them round by that much and back."""
    h = w / 2
    for s, n in ((-1, "l"), (1, "r")):
        c = s * x
        a, b = c - h, c + h

        def link(bone, y, z, turn=0.0, about=None):
            """One link: a shoe with a bar across it, lying at (y, z) with its outside up."""
            with m.placed((turn, 0, 0), about or (c, y, z)):
                m.box(bone, a, y - 1.5, z - 2.25, b, y - 0.65, z + 2.25, SHOE, name="track_shoe", share="shoe")
                m.box(bone, a, y - 0.7, z - 1.5, b, y, z - 0.7, SOIL, name="track_bar", share="bar")
                m.box(bone, c - 2.3, y - 2.3, z - 1.9, c + 2.3, y - 1.45, z + 1.9, M.iron, name="track_chain", share="chain")
        run = back - front
        m.bone("track_%s_top" % n, (c, r, 0))
        m.bone("track_%s_bottom" % n, (c, r, 0))
        m.bone("track_%s_front" % n, (c, r, front))
        m.bone("track_%s_back" % n, (c, r, back))
        # Along the top toward the front, down round the front wheel, back along the ground, and up round the back one: as many
        # whole links on each stretch, so that one link on, it's all as it was.
        for i in range(round(run / LINK)):
            link("track_%s_top" % n, 2 * r, back - i * LINK)
            link("track_%s_bottom" % n, 0.0, front + i * LINK, 180.0, (c, 0.0, front + i * LINK))
        k = round(math.pi * r / LINK)
        for i in range(k):
            link("track_%s_front" % n, 2 * r, front, -180.0 * i / k, (c, r, front))
            link("track_%s_back" % n, 2 * r, back, 180.0 - 180.0 * i / k, (c, r, back))
        # what they run on: a dark band inside, so there's no seeing through between two links
        for y in (2 * r - 2.1, 1.5):
            m.box(base, a + 0.6, y, front, b - 0.6, y + 0.6, back, M.dark, name="track_band", split=18)
        m.ring(base, (c, r, front), r - 2.1, r - 1.5, h - 0.6, 8, M.dark, 0, "track_band", start=0, arc=180)
        m.ring(base, (c, r, back), r - 2.1, r - 1.5, h - 0.6, 8, M.dark, 0, "track_band", start=180, arc=180)
        track_wheel(m, "wheel_f" + n, c, r, front, r - 2.0, w - 3.6, False)
        track_wheel(m, "wheel_r" + n, c, r, back, r - 2.0, w - 3.6, True)
        # its frame, with rollers under it and over it
        o = c + s * (h - 1.6)
        crate(m, paint, c - h + 1.6, r - 2.4, front + r * 0.75, c + h - 1.6, r + 2.6, back - r * 0.75, M.paint, 0.8, name="track_frame")
        m.box(base, o - 0.1 if s > 0 else o - 0.2, r - 1.2, front + r + 3, o + 0.2 if s > 0 else o + 0.1, r + 1.4, back - r - 3, M.slats((40, 41, 45), (66, 68, 74), 3.0, 0.6, vertical=True), name="track_guard", split=18)
        k = max(3, int(run / 8.5))
        for i in range(k):
            z = front + r + 0.6 + (run - 2 * r - 1.2) * i / (k - 1)
            P.tube(m, base, (c - h + 1.3, 3.6, z), (c + h - 1.3, 3.6, z), 1.9, CAST, 8, "track_roller")
        for z in (front + run * 0.34, front + run * 0.66):
            P.tube(m, base, (c - h + 1.6, 2 * r - 3.6, z), (c + h - 1.6, 2 * r - 3.6, z), 1.4, CAST, 8, "carrier_roller")
        m.box(base, c - h + 0.9, r - 1.4, front + 1.0, c + h - 0.9, r + 1.4, front + r * 0.8, CAST, name="idler_yoke")


# ---------------------------------------------------------------- the cab

def cab(m, x, z, foot, belt, eave, roof, w, front, back, slant=1.2, sill=None, door=-1, lamps=True, beacon=("beacon_a", "beacon_b"), wall=M.paint):
    """An operator's cab, its middle at (x, z): `front` and `back` are where its ends are from there, and it's glass from the belt
    up (from `sill` at its sides). Returns the height of its roof."""
    sill = sill or belt + 1.2
    mid = front + (back - front) * 0.62
    with m.placed((0, 0, 0), (0, 0, 0), (x, 0, z)):
        # ---- below the glass
        for s in (-1, 1):
            m.panel("body", [(s * w, foot, front + 1.2), (s * w, foot, back), (s * w, belt + 0.1, back), (s * w, belt + 0.1, front + 0.6)], wall, out=(s, 0, 0), name="cab_side")
            m.rod("body", (s * (w - 0.35), foot, front + 0.8), (s * (w - 0.35), belt, front + 0.35), 0.5, wall, "cab_corner")
        m.panel("body", [(-w, foot, front + 1.0), (w, foot, front + 1.0), (w, belt + 0.1, front), (-w, belt + 0.1, front)], wall, out=(0, 0, -1), name="cab_front")
        m.panel("body", [(-w, foot, back), (w, foot, back), (w, belt + 0.1, back), (-w, belt + 0.1, back)], wall, out=(0, 0, 1), name="cab_back")
        c = Cabin(m, (front, belt), (front + slant, eave), (back - 0.5, eave), (back, belt), w, w - 0.5, belt, eave, roof)
        holes = [[(front + 1.9, sill), (front + slant + 1.7, eave - 1.7), (mid - 0.8, eave - 1.7), (mid - 0.8, sill)],
                 [(mid + 0.8, max(sill, belt + 3.4)), (mid + 0.8, eave - 1.7), (back - 2.1, eave - 1.7), (back - 1.8, max(sill, belt + 3.4))]]
        house(m, c, holes, posts=[(mid - 0.8, mid + 0.8)], liner=M.flat((92, 94, 100), 0.05, edged=False), edge=1.8, ends=2.6)
        # ---- its door, on the driver's left (or both)
        for s in ((-1, 1) if door == 0 else (door,)):
            for zz in (front + 1.2, mid - 0.1):
                m.box("trim", s * (w + 0.02) - 0.1, foot + 0.8, zz - 0.18, s * (w + 0.02) + 0.1, belt + 0.8, zz + 0.18, M.dark, name="door_gap")
            m.box("trim", s * (w + 0.3) - 0.35, belt - 2.0, mid - 3.2, s * (w + 0.3) + 0.35, belt - 0.9, mid - 0.9, M.black, name="door_handle")
            m.rod("trim", (s * (w + 1.2), belt - 3.0, front + 2.6), (s * (w + 0.9), eave - 6.0, front + 2.9), 0.4, YELLOW, "grab_bar")
            for y in (belt - 3.0, eave - 6.0):
                m.rod("trim", (s * (w - 0.2), y, front + 2.7), (s * (w + 1.2), y, front + 2.7), 0.35, YELLOW, "grab_bar")
            for y in (belt - 2.6, eave - 4.0):
                m.box("trim", s * (w + 0.2) - 0.35, y - 0.9, mid - 0.4, s * (w + 0.2) + 0.35, y + 0.9, mid + 0.6, M.black, name="door_hinge")
        # ---- roof: a visor, lamps, a beacon each end
        m.box("trim", -w + 0.8, eave + 0.6, front - 1.6, w - 0.8, eave + 1.5, front + slant + 0.8, M.black, rot=(-6, 0, 0), name="visor")
        if lamps:
            for s in (-1, 1):
                for zz, d in ((front + 0.4, -1), (back - 0.2, 1)):
                    m.box("trim", s * (w - 2.4) - 1.8, eave + 1.6, zz - 0.7, s * (w - 2.4) + 1.8, eave + 4.4, zz + 0.7, M.black, name="work_lamp_shell")
                    m.box("lights", s * (w - 2.4) - 1.5, eave + 1.9, zz + d * 0.5 - 0.35, s * (w - 2.4) + 1.5, eave + 4.1, zz + d * 0.5 + 0.35, M.lens((255, 244, 214), ribs=1.0), name="work_lamp")
        for s, b in zip((-1, 1), beacon):
            bx = s * (w - 3.0)
            m.box("trim", bx - 1.6, roof - 0.4, back - 6.6, bx + 1.6, roof + 0.7, back - 3.4, M.black, name="beacon_base")
            P.tube(m, b, (bx, roof + 0.7, back - 5.0), (bx, roof + 3.4, back - 5.0), 1.3, M.lens((250, 166, 30), ribs=0.8), 8, "beacon")
        # a wiper, parked
        m.rod("trim", (w * 0.55, belt + 0.6, front - 0.25), (-w * 0.1, belt + 4.6, front - 0.1), 0.22, M.black, "wiper")
        m.box("trim", w * 0.55 - 0.8, belt + 0.0, front - 0.5, w * 0.55 + 0.8, belt + 1.2, front + 0.1, M.black, name="wiper_motor")
        for s in (-1, 1):
            m.rod("trim", (s * w, eave - 5.0, front + 0.8), (s * (w + 2.4), eave - 6.0, front - 0.6), 0.3, M.black, "mirror_arm")
            m.box("trim", s * (w + 2.7) - 1.2, eave - 10.4, front - 1.2, s * (w + 2.7) + 1.2, eave - 5.4, front - 0.2, {"*": M.black, "south": P.looking}, rot=(0, -s * 8, 0), name="mirror")
        # inside
        m.box("trim", -w + 0.3, foot + 0.4, front + 1.2, w - 0.3, foot + 1.0, back - 0.4, {"*": M.black, "up": M.carpet}, name="floor", split=16)


def desk(m, x, y, z, w, floor, wheel=False, sticks=True, screen=1):
    """What the driver works it with: a seat at (x, y, z), a stick on each armrest, pedals, and a screen."""
    P.seat(m, x, y, z, 8.6, high=13.0, base=2.4, belt=True, side=-1)
    m.box("trim", x - 2.8, floor, z - 2.6, x + 2.8, y - 2.2, z + 2.4, M.black, name="seat_bellows")
    for s in (-1, 1):
        a = x + s * 5.3
        m.box("trim", a - 1.0, floor, z - 5.0, a + 1.0, y + 2.6, z + 3.0, M.flat((52, 54, 59), 0.06), name="side_console")
        m.box("trim", a - 1.1, y + 2.6, z - 5.6, a + 1.1, y + 3.3, z + 3.2, M.leather((40, 41, 45)), name="armrest")
        if sticks:
            lever(m, a, y + 3.2, z - 4.6, 2.6, (30, 31, 34) if s < 0 else (206, 34, 34), lean=10.0)
        m.box("trim", x + s * 1.9 - 1.0, floor + 0.6, z - 13.0, x + s * 1.9 + 1.0, floor + 1.2, z - 9.6, M.slats((70, 72, 78), (30, 31, 34), 0.8, 0.4), rot=(24, 0, 0), name="pedal")
    if screen:
        sx = x + screen * (w - 1.6)
        m.rod("trim", (sx, floor + 1, z - 11.6), (sx, y + 4.0, z - 11.6), 0.4, M.black, "screen_post")
        with m.placed((-12, -screen * 28, 0), (sx, y + 6.0, z - 11.4)):
            m.box("trim", sx - 2.2, y + 4.0, z - 11.9, sx + 2.2, y + 7.6, z - 11.2, M.black, name="screen")
            m.box("lights", sx - 1.9, y + 4.3, z - 11.4, sx + 1.9, y + 7.3, z - 11.0, {"*": M.black, "south": P.gauges("screen")}, name="screen_face")
    if wheel:
        P.steering(m, x, y + 5.4, z - 9.0, 3.2, tilt=36.0, column=4.4)
        m.box("trim", x - 1.6, floor, z - 13.2, x + 1.6, y + 3.4, z - 11.0, M.flat((52, 54, 59), 0.06), rot=(-10, 0, 0), name="steering_pedestal")


def exhaust(m, x, z, y0, y1):
    P.tube(m, "trim", (x, y0 - 0.5, z), (x, y0 + (y1 - y0) * 0.5, z), 1.9, M.flat((44, 45, 49), 0.08), 10, "muffler")
    P.tube(m, "trim", (x, y0 + (y1 - y0) * 0.5, z), (x, y1, z), 0.95, M.chrome, 8, "stack")
    m.box("trim", x - 1.1, y1 - 0.2, z - 1.3, x + 1.1, y1 + 0.2, z + 1.1, M.chrome, rot=(-28, 0, 0), pivot=(x, y1, z + 1.0), name="stack_flap")


def rear_lamp(m, x0, y0, x1, y1, z):
    m.box("trim", x0 - 0.3, y0 - 0.3, z - 0.6, x1 + 0.3, y1 + 0.3, z + 0.3, M.black, name="taillight_bezel")
    h = (y1 - y0) * 0.55
    m.box("lights", x0, y0 + h, z - 0.2, x1, y1, z + 0.7, M.red, name="taillight")
    q = (x0, y0, z - 0.2, x1, y0 + h - 0.2, z + 0.7)
    m.box("trim", *q, M.amber, name="turn_signal")
    P.signal(m, 1 if x0 + x1 > 0 else -1, *q)


def head_lamp(m, x0, y0, x1, y1, z):
    m.box("trim", x0 - 0.3, y0 - 0.3, z - 0.3, x1 + 0.3, y1 + 0.3, z + 0.8, M.black, name="headlight_shell")
    h = (y1 - y0) * 0.3
    m.box("lights", x0, y0 + h, z - 0.7, x1, y1, z + 0.2, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
    q = (x0, y0, z - 0.7, x1, y0 + h - 0.2, z + 0.2)
    m.box("trim", *q, M.amber, name="turn_signal")
    P.signal(m, 1 if x0 + x1 > 0 else -1, *q)


def rail(m, pts, y0, y1, bone="trim", mat=YELLOW, step=(0.5, 1.0)):
    """A handrail through (x, z) points, standing on y0."""
    for x, z in pts:
        m.rod(bone, (x, y0, z), (x, y1, z), 0.42, mat, "rail_post")
    for k in step:
        y = y0 + (y1 - y0) * k
        for (a, b), (c, d) in zip(pts, pts[1:]):
            m.rod(bone, (a, y, b), (c, y, d), 0.38, mat, "rail")


# ---------------------------------------------------------------- the excavator

BOOM_FOOT, BOOM, STICK = (12.0, 29.0), 78.0, 48.0


def digger(reach, height, curl):
    """ArmGeometry.digger: the pins of the boom, the stick and the bucket, each (out, up, angle)."""
    out, up = reach * 16 + 3 - BOOM_FOOT[0], height * 16 + 17 - BOOM_FOOT[1]
    d = min(max(math.hypot(out, up), BOOM - STICK + 1), BOOM + STICK - 0.5)
    line = math.atan2(up, out)
    a = line + math.acos((BOOM ** 2 + d * d - STICK ** 2) / (2 * BOOM * d))
    elbow = along((*BOOM_FOOT, a), BOOM, 0)
    wrist = BOOM_FOOT[0] + d * math.cos(line), BOOM_FOOT[1] + d * math.sin(line)
    return (*BOOM_FOOT, a), (*elbow, math.atan2(wrist[1] - elbow[1], wrist[0] - elbow[0])), (*wrist, math.radians(-100 - 85 * curl))


def along(pin, a, b):
    out, up, t = pin
    return out + a * math.cos(t) - b * math.sin(t), up + a * math.sin(t) + b * math.cos(t)


def excavator():
    m = Model("excavator", "Excavator", [eye(-11, 28, 5)])
    # ---- what it stands on
    tracks(m, "under", 17.6, 10.4, -25.0, 25.0, 7.0, "under_paint")
    crate(m, "under_paint", -9.0, 5.0, -11.0, 9.0, 11.6, 11.0, M.paint, 2.0, under=True, name="car_body")
    for s in (-1, 1):
        for z in (-9.0, 9.0):
            m.rod("under_paint", (s * 7.0, 8.0, z * 0.6), (s * 14.4, 7.4, z * 1.5), (2.2, 2.6), M.paint, "car_body_leg")
    P.tube(m, "under", (0, 11.0, 0), (0, 14.4, 0), 10.6, M.iron, 20, "turntable")
    P.tube(m, "under", (0, 12.0, 0), (0, 13.2, 0), 11.2, M.slats((92, 95, 102), (34, 35, 38), 1.0, 0.5, vertical=True), 20, "turntable_teeth")
    for s in (-1, 1):
        for z in (-14.0, 14.0):
            m.box("under", s * 12.6 - 0.6, 12.6, z - 2.0, s * 12.6 + 0.6, 13.4, z + 2.0, M.black, name="step")
    # ---- the house's floor
    m.box("trim", -19.6, 14.4, -19.0, 19.6, 17.0, 28.0, {"*": DARK, "up": M.tread_plate()}, name="deck", split=16)
    for s in (-1, 1):
        m.box("trim", s * 19.6 - 0.2, 14.8, -17.0, s * 19.6 + 0.2, 16.6, 12.0, HAZARD, name="deck_stripe", split=16)
    # ---- the engine and its counterweight
    k = lambda z, w, y0, y1, c=0.0: (z, [(w, y0), (w, y1 - 3.0), (w - 1.0, y1 - 1.0), (w - 3.4, y1), (0, y1 + c)])
    b = Body(m, [k(8.6, 19.6, 16.8, 36.0, 0.4), k(22.6, 19.6, 16.8, 36.0, 0.4)])
    b.skin()
    b.cap(8.6, out=(0, 0, -1))
    k = lambda z, w, y0, y1: (z, [(w - 1.0, y0), (w, y0 + 1.2), (w, y1 - 2.6), (w - 1.6, y1 - 0.8), (w - 4.0, y1), (0, y1)])
    b = Body(m, [k(22.6, 20.2, 13.6, 34.6), k(27.0, 19.8, 13.6, 34.6), k(30.4, 17.6, 14.0, 34.2), k(32.4, 13.4, 14.8, 33.2)], mat=M.paint)
    b.skin()
    b.cap(22.6, out=(0, 0, -1))
    b.cap(32.4)
    m.box("trim", -11.0, 14.6, 32.2, 11.0, 17.0, 32.8, HAZARD, name="counterweight_stripe")
    m.panel("trim", [(-9.0, 22.6, 32.5), (9.0, 22.6, 32.5), (9.0, 28.6, 32.5), (-9.0, 28.6, 32.5)], M.decal(M.label("R320", (34, 35, 38), None, bold=True)), out=(0, 0, 1), name="badge")
    P.plate(m, 1, 19.9, 33.0, h=2.6)
    side_seams(m, [[(15.0, 17), (15.0, 36)], [(8.9, 33.4), (22.4, 33.4)]])
    top_seams(m, [[(-14, 10.6), (14, 10.6), (14, 21.4), (-14, 21.4), (-14, 10.6)]])
    for s in (-1, 1):
        x = s * 19.6
        face = "east" if s > 0 else "west"
        m.box("trim", x - 0.25, 19.6, 10.0, x + 0.3, 31.6, 14.0, {"*": M.black, face: M.slats((62, 64, 70), (12, 12, 14), 1.0, 0.5)}, name="engine_vent")
        m.box("trim", x - 0.25, 19.6, 16.2, x + 0.3, 31.6, 21.6, {"*": M.black, face: MESHED}, name="engine_vent")
    for s in (-1, 1):
        a, c = sorted((s * 9.4, s * 13.0))
        rear_lamp(m, a, 18.6, c, 21.6, 32.5)
    m.box("trim", -12.0, 36.2, 12.0, -4.0, 37.0, 20.0, {"*": M.black, "up": M.slats((62, 64, 70), (12, 12, 14), 1.0, 0.5)}, name="hood_vent")
    exhaust(m, 12.4, 17.0, 36.2, 45.0)
    P.tube(m, "trim", (6.0, 36.0, 17.0), (6.0, 38.6, 17.0), 2.2, M.black, 10, "air_cap")
    rail(m, [(18.6, 9.6), (18.6, 21.8), (0.0, 21.8)], 36.0, 41.0)
    # ---- the right-hand side: fuel tank, hydraulic tank, steps up to the deck
    crate(m, "body", 6.6, 17.0, -17.4, 19.6, 28.4, -5.0, M.paint, 1.8, name="fuel_tank")
    crate(m, "body", 6.6, 17.0, -5.0, 19.6, 33.0, 8.6, M.paint, 1.8, name="hydraulic_tank")
    P.tube(m, "trim", (13.0, 28.2, -11.0), (13.0, 29.4, -11.0), 1.5, M.flat((40, 150, 70), 0.04), 10, "filler_cap")
    P.tube(m, "trim", (13.0, 32.8, 1.6), (13.0, 33.9, 1.6), 1.5, M.chrome, 10, "filler_cap")
    m.box("trim", 8.6, 28.2, -16.4, 17.8, 28.7, -13.0, {"*": M.black, "up": M.tread_plate()}, name="step")
    m.box("trim", 8.4, 21.6, -18.8, 17.8, 22.4, -17.2, {"*": M.black, "up": M.tread_plate()}, name="step")
    m.box("trim", 19.4, 20.0, -14.6, 19.85, 26.4, -8.0, {"*": M.black, "east": M.slats((62, 64, 70), (12, 12, 14), 1.0, 0.5)}, name="tank_vent")
    m.box("trim", 19.4, 21.0, -2.6, 19.85, 23.0, -0.4, M.on(YELLOW, M.label("!", (24, 24, 26), None)), name="warning")
    rail(m, [(18.4, -16.4), (18.4, -6.4)], 28.4, 35.4)
    m.box("trim", 12.0, 33.0, -5.6, 16.0, 35.4, -4.4, M.black, name="work_lamp_shell")
    m.box("lights", 12.3, 33.3, -6.0, 15.7, 35.1, -5.4, M.lens((255, 244, 214), ribs=1.0), name="work_lamp")
    P.mirror(m, 19.0, 31.0, -16.0, 3.4, 4.6, side=1, shell="trim", mat=M.black, arm=1.4, glow=False)
    # ---- its cab, on the left
    cab(m, -12.2, -6.0, 17.0, 23.0, 46.2, 48.4, 7.3, -13.0, 13.4, sill=28.6)
    desk(m, -11, 28, 5, 6.6, 18.0)
    for s in (-1, 1):  # the tracks' own levers, with their pedals
        m.rod("trim", (-11 + s * 1.6, 19.0, -9.6), (-11 + s * 1.8, 29.6, -8.0), 0.32, M.black, "drive_lever")
        m.box("trim", -11 + s * 1.8 - 0.6, 29.2, -8.5, -11 + s * 1.8 + 0.6, 31.6, -7.4, M.black, name="drive_lever")
    # ---- the boom's foot, and the feet of its rams
    for s in (-1, 1):
        m.panel("body", [(s * 5.4, 17.0, -19.0), (s * 5.4, 17.0, -2.0), (s * 5.4, 30.0, -7.0), (s * 5.4, 33.0, -10.0), (s * 5.4, 33.0, -14.0), (s * 5.4, 24.0, -23.4), (s * 5.4, 20.0, -23.4)], M.paint, out=(s, 0, 0), name="boom_bracket")
        m.panel("body", [(s * 4.5, 17.0, -19.0), (s * 4.5, 17.0, -2.0), (s * 4.5, 30.0, -7.0), (s * 4.5, 33.0, -10.0), (s * 4.5, 33.0, -14.0), (s * 4.5, 24.0, -23.4), (s * 4.5, 20.0, -23.4)], M.dark_paint, out=(-s, 0, 0), name="boom_bracket")
        for (y0, z0), (y1, z1) in zip([(33.0, -14.0), (24.0, -23.4)], [(24.0, -23.4), (20.0, -23.4)]):
            a, c = sorted((s * 4.5, s * 5.4))
            m.panel("body", [(a, y0, z0), (c, y0, z0), (c, y1, z1), (a, y1, z1)], M.paint, out=(0, 0.5, -1), name="boom_bracket_edge")
        a, c = sorted((s * 4.5, s * 5.4))
        m.panel("body", [(a, 33.0, -14.0), (c, 33.0, -14.0), (c, 33.0, -10.0), (a, 33.0, -10.0)], M.paint, out=(0, 1, 0), name="boom_bracket_edge")
    m.box("trim", -4.6, 17.0, -23.0, 4.6, 19.6, -6.0, DARK, name="boom_bracket_floor")
    P.tube(m, "trim", (-6.4, 29.0, -12.0), (6.4, 29.0, -12.0), 1.7, M.chrome, 12, "boom_pin")
    P.tube(m, "trim", (-7.6, 22.5, -21.0), (7.6, 22.5, -21.0), 1.2, M.chrome, 10, "ram_pin")
    # ---- the arm
    boom, stick, bucket = digger(5.0, 0.9, 1.0)
    b = Limb(m, "boom", boom)
    b.girder([(-3.0, 3.4), (14.0, 9.6), (33.0, 15.6), (43.0, 15.8), (60.0, 9.6), (75.0, 4.0)], [(-3.0, -3.4), (14.0, -1.8), (33.0, 1.6), (43.0, 2.8), (60.0, 0.4), (75.0, -3.4)], [4.2, 4.0, 3.8, 3.8, 3.4, 3.0], name="boom")
    b.boss(0, 0, 4.3, 3.9)
    b.boss(78.0, 0.0, 2.2, 3.4)
    for s in (-1, 1):
        b.plate(s * 3.6, [(70.0, 5.6), (79.0, 3.6), (81.4, 0.0), (79.0, -3.6), (70.0, -2.8)], M.paint, name="boom_fork")
        b.plate(s * 2.4, [(70.0, 5.6), (79.0, 3.6), (81.4, 0.0), (79.0, -3.6), (70.0, -2.8)], M.dark_paint, name="boom_fork")
        b.plate(s * 1.9, [(34.0, 14.8), (37.6, 19.6), (42.4, 19.6), (46.0, 14.2)], M.paint, name="ram_lug")
        b.plate(s * 4.0, [(31.4, 3.0), (33.0, -3.2), (37.0, -3.2), (39.0, 3.6)], M.paint, name="ram_lug")
        with m.placed((21.0, 0, 0), b.p(0, 23.0, 6.0)):
            b.plate(s * 4.05, [(13.0, 9.0), (33.0, 9.0), (33.0, 3.0), (13.0, 3.0)], M.decal(M.label("REIKO", (34, 35, 38), None, bold=True)), paint=False, name="badge")
        m.rod("boom", b.p(s * 2.6, 6.0, 7.8), b.p(s * 2.6, 34.0, 16.6), 0.45, M.black, "hose")
        m.rod("boom", b.p(s * 2.6, 34.0, 16.6), b.p(s * 2.6, 46.0, 15.8), 0.45, M.black, "hose")
        m.rod("boom", b.p(s * 2.4, 46.0, 15.8), b.p(s * 2.2, 74.0, 5.4), 0.45, M.black, "hose")
    b.pin(35.0, -1.5, 7.4, 1.3)
    b.pin(40.0, 18.0, 2.6, 1.3)
    b.pin(78.0, 0.0, 4.4, 1.5)
    b.box(-4.4, 50.0, 13.4, -1.6, 51.6, 16.2, M.black, name="work_lamp_shell")
    m.box("boom", *b.p(-4.1, 51.4, 13.7), *b.p(-1.9, 51.9, 15.9), M.lens((255, 244, 214)), name="work_lamp")
    k = Limb(m, "stick", stick)
    k.girder([(-11.0, 6.6), (-3.0, 7.0), (6.0, 6.0), (30.0, 4.2), (45.0, 3.2)], [(-11.0, 2.6), (-3.0, -4.6), (6.0, -4.8), (30.0, -3.4), (45.0, -3.0)], [2.2, 2.2, 2.6, 2.5, 2.3], name="stick")
    k.boss(48.0, 0.0, 2.3, 3.2)
    for s in (-1, 1):
        k.plate(s * 1.8, [(1.0, 5.6), (4.0, 9.4), (8.4, 9.4), (12.0, 5.2)], M.paint, name="ram_lug")
        m.rod("stick", k.p(s * 1.6, 2.0, 7.4), k.p(s * 1.6, 30.0, 5.4), 0.4, M.black, "hose")
    k.pin(-9.0, 4.5, 3.0, 1.3)
    k.pin(6.0, 7.5, 2.4, 1.2)
    k.pin(48.0, 0.0, 4.4, 1.3)
    bucket_of(m, bucket)
    ram(m, "a", (21.0, 22.5), along(boom, 35.0, -1.5), (-6.3, 6.3), 23.0, 22.5, 2.0)
    ram(m, "b", along(boom, 40.0, 18.0), along(stick, -9.0, 4.5), (0,), 31.5, 31.0, 2.2)
    ram(m, "c", along(stick, 6.0, 7.5), along(bucket, -1.0, 7.0), (0,), 34.0, 33.0, 1.9)
    return m


def bucket_of(m, pin):
    """The excavator's bucket: a curved shell between two cheeks, open toward the cab, with teeth on its lip."""
    q = Limb(m, "bucket", pin)
    shell = [(1.0, -7.4), (-0.4, -1.0), (0.6, 5.4), (4.6, 9.0), (10.6, 9.2), (15.4, 5.6), (17.4, -1.6)]
    inner = M.flat((96, 98, 104), 0.18)
    half = 9.0
    for (a0, b0), (a1, b1) in zip(shell, shell[1:]):
        out = np.array([0, (b0 + b1) / 2 - 1.0, -((a0 + a1) / 2 - 8.0)])
        m.panel("bucket_paint", [q.p(-half, a0, b0), q.p(half, a0, b0), q.p(half, a1, b1), q.p(-half, a1, b1)], M.paint, out=out, back=inner, name="bucket_shell")
    for s in (-1, 1):
        m.panel("bucket_paint", [q.p(s * half, a, b) for a, b in shell], M.paint, out=(s, 0, 0), back=inner, name="bucket_cheek")
        m.panel("bucket", [q.p(s * (half + 0.12), a, b) for a, b in ((1.2, -7.4), (0.6, -4.6), (15.4, 0.2), (17.4, -1.6))], WORN, out=(s, 0, 0), name="bucket_edge")
        q.box(s * half - 0.5, 15.0, -4.4, s * half + 0.5, 18.4, 2.0, WORN, name="side_cutter")
        for u in (3.0, 9.0, 14.6):
            m.box("bucket", *q.p(s * 4.6 - 0.5, u, 8.6 - abs(u - 8) * 0.35), *q.p(s * 4.6 + 0.5, u + 3.0, 9.8 - abs(u - 8) * 0.35), WORN, name="wear_strip")
        # the ears it hangs by
        m.panel("bucket_paint", [q.p(s * 3.2, a, b) for a, b in ((-2.8, -2.4), (-3.6, 0.0), (-3.4, 7.0), (-1.0, 9.6), (2.6, 7.6), (1.4, -4.0))], M.paint, out=(s, 0, 0), name="bucket_ear")
        m.panel("bucket_paint", [q.p(s * 2.5, a, b) for a, b in ((-2.8, -2.4), (-3.6, 0.0), (-3.4, 7.0), (-1.0, 9.6), (2.6, 7.6), (1.4, -4.0))], M.dark_paint, out=(-s, 0, 0), name="bucket_ear")
    q.box(-half - 0.2, 15.8, -2.6, half + 0.2, 18.2, -1.4, WORN, name="cutting_edge")
    for i in range(5):
        x = -7.6 + i * 3.8
        with m.placed((-14, 0, 0), q.p(x, 17.6, -2.0)):
            q.box(x - 1.0, 16.6, -3.0, x + 1.0, 19.6, -1.0, CAST, name="tooth")
            q.box(x - 0.65, 19.4, -2.6, x + 0.65, 22.0, -1.5, M.flat((150, 153, 160), 0.1), name="tooth")
    q.pin(-1.0, 7.0, 3.6, 1.2)
    q.pin(0.0, 0.0, 4.0, 1.2)


# ---------------------------------------------------------------- the bulldozer

def bulldozer():
    m = Model("bulldozer", "Bulldozer", [eye(0, 33, 13)])
    tracks(m, "trim", 17.4, 11.2, -25.0, 25.0, 8.0, "body")
    m.box("trim", -11.4, 5.0, -20.0, 11.4, 12.6, 28.0, CAST, name="hull", split=17)
    # ---- a tapered hood with the radiator in front
    k = lambda z, w, y0, y1, c=0.6: (z, [(w, y0), (w, y1 - 3.6), (w - 1.2, y1 - 1.2), (w - 3.6, y1), (0, y1 + c)])
    b = Body(m, [k(-32.0, 10.6, 12.6, 35.4), k(-27.4, 10.8, 12.0, 36.0), k(-27.0, 9.6, 12.0, 35.8), k(0.6, 9.8, 12.0, 38.0)])
    b.skin()
    b.cap(-32.0)
    m.box("trim", -8.6, 14.0, -32.5, 8.6, 32.6, -31.6, {"*": M.black, "north": M.slats((66, 68, 74), (14, 14, 16), 1.5, 0.75)}, name="grille", split=17)
    m.box("trim", -0.5, 14.0, -32.8, 0.5, 32.6, -32.2, DARK, name="grille_bar")
    side_seams(m, [[(-16.0, 13), (-16.0, 37)], [(-6.0, 13), (-6.0, 37)]])
    for s in (-1, 1):
        x = s * 9.75
        face = "east" if s > 0 else "west"
        m.box("trim", x - 0.35, 18.0, -25.4, x + 0.35, 30.6, -17.4, {"*": M.black, face: M.slats((62, 64, 70), (12, 12, 14), 1.0, 0.5)}, name="hood_vent")
        m.box("trim", x - 0.35, 18.0, -14.8, x + 0.35, 30.6, -7.2, {"*": M.black, face: MESHED}, name="hood_vent")
        a, c = sorted((s * 10.4, s * 14.4))
        m.box("trim", s * 12.0 - 0.8, 30.8, -30.6, s * 12.0 + 0.8, 34.0, -29.2, M.black, name="headlight_bracket")
        head_lamp(m, a, 33.6, c, 37.8, -31.0)
        m.rod("trim", (s * 8.4, 34.0, -22.0), (s * 13.0, 36.0, -22.0), 1.6, CAST, "ram_trunnion")
    exhaust(m, 7.5, -17.0, 36.6, 51.0)
    P.tube(m, "trim", (-5.4, 36.0, -15.0), (-5.4, 40.0, -15.0), 1.2, M.black, 8, "air_intake")
    P.tube(m, "trim", (-5.4, 40.0, -15.0), (-5.4, 43.2, -15.0), 2.3, M.black, 10, "air_cap")
    # ---- fenders over the tracks, the platform, the tanks
    for s in (-1, 1):
        a, c = sorted((s * 9.6, s * 23.2))
        crate(m, "body", a, 18.4, -3.0, c, 25.4, 24.0, M.paint, 1.4, name="fender")
        m.panel("body", [(a, 18.6, -3.0), (c, 18.6, -3.0), (c, 17.2, -8.6), (a, 17.2, -8.6)], M.paint, out=(0, 1, -0.2), back=M.dark_paint, name="fender_front")
        m.box("trim", s * 18.4 - 4.2, 25.2, -2.0, s * 18.4 + 4.2, 25.8, 22.6, {"*": M.black, "up": M.tread_plate()}, name="fender_step", split=14)
        m.box("trim", s * 23.2 - 0.2, 19.2, 0.0, s * 23.2 + 0.25, 21.0, 22.0, HAZARD, name="fender_stripe", split=12)
        m.box("trim", s * 23.3 - 0.3, 21.6, 12.4, s * 23.3 + 0.3, 24.0, 18.4, M.slats((62, 64, 70), (12, 12, 14), 1.0, 0.5), name="battery_box")
        m.rod("trim", (s * 22.4, 25.4, -1.6), (s * 21.0, 38.0, -1.4), 0.42, YELLOW, "grab_bar")
        m.rod("trim", (s * 21.0, 38.0, -1.4), (s * 16.0, 40.0, -0.8), 0.42, YELLOW, "grab_bar")
    crate(m, "body", -13.6, 17.0, 24.0, 13.6, 37.0, 31.6, M.paint, 2.0, name="fuel_tank")
    P.tube(m, "trim", (7.0, 36.6, 27.6), (7.0, 38.0, 27.6), 1.5, M.flat((40, 150, 70), 0.04), 10, "filler_cap")
    m.box("trim", -11.4, 18.2, 31.3, 11.4, 20.4, 31.9, HAZARD, name="tank_stripe")
    for s in (-1, 1):
        a, c = sorted((s * 8.4, s * 12.0))
        rear_lamp(m, a, 28.0, c, 32.0, 31.6)
    m.panel("trim", [(-6.0, 24.0, 31.72), (6.0, 24.0, 31.72), (6.0, 28.0, 31.72), (-6.0, 28.0, 31.72)], M.decal(M.label("D8", (34, 35, 38), None, bold=True)), out=(0, 0, 1), name="badge")
    P.plate(m, 1, 22.2, 32.1, h=2.6)
    # ---- the cab
    cab(m, 0, 11.0, 24.0, 31.0, 52.0, 54.4, 12.4, -11.2, 13.0, sill=33.0, door=0)
    m.box("trim", -11.4, 24.6, 0.4, 11.4, 32.4, 2.6, M.flat((52, 54, 59), 0.06), name="dash", split=16)
    m.box("lights", -4.2, 31.4, 2.4, 4.2, 34.8, 3.0, {"*": M.black, "south": P.gauges("round")}, name="gauges")
    m.box("trim", -4.6, 31.0, 1.6, 4.6, 35.2, 2.6, M.black, name="gauge_hood")
    desk(m, 0, 33, 13, 11.0, 25.0, screen=1)
    # ---- the blade on its push arms, and its lift rams
    pin = (-2.0, 10.0, math.asin(0.8 * 16 / 45.0))
    q = Limb(m, "blade", pin)
    for s in (-1, 1):
        a, c = sorted((s * 24.0, s * 27.4))
        m.box("blade_paint", *q.p(a, -2.0, -2.2), *q.p(c, 43.4, 2.4), M.paint_edged, name="push_arm", split=16)
        P.tube(m, "blade", q.p(s * 22.0, 0, 0), q.p(s * 28.0, 0, 0), 2.6, CAST, 10, "push_arm_pin")
        m.rod("blade", q.p(s * 25.7, 24.0, 3.4), q.p(s * 25.7, 43.4, 9.0), 1.1, M.chrome, "tilt_strut")
        m.rod("blade", q.p(s * 25.7, 24.0, 3.4), q.p(s * 25.7, 36.0, 6.8), 1.5, RAM, "tilt_strut")
        m.box("blade_paint", *q.p(s * 25.7 - 1.2, 21.0, 2.0), *q.p(s * 25.7 + 1.2, 25.4, 5.0), M.paint, name="strut_lug")
    curve = [(46.6, -10.0), (44.6, -6.0), (43.6, -1.0), (43.8, 4.0), (45.4, 8.6), (47.0, 11.0)]
    half = 31.6
    face = M.flat((150, 152, 158), 0.14)
    for (a0, b0), (a1, b1) in zip(curve, curve[1:]):
        for x0, x1 in ((-half, -half / 3), (-half / 3, half / 3), (half / 3, half)):
            m.panel("blade_paint", [q.p(x0, a0, b0), q.p(x1, a0, b0), q.p(x1, a1, b1), q.p(x0, a1, b1)], M.paint, out=(0, 0, -1), name="blade_face")
            m.panel("blade_paint", [q.p(x0, a0 - 1.3, b0), q.p(x1, a0 - 1.3, b0), q.p(x1, a1 - 1.3, b1), q.p(x0, a1 - 1.3, b1)], M.dark_paint, out=(0, 0, 1), name="blade_back")
    m.box("blade_paint", *q.p(-half, 45.6, 10.2), *q.p(half, 47.2, 11.8), M.paint_edged, name="blade_top", split=16)
    m.box("blade", *q.p(-half - 0.3, 45.0, -10.0), *q.p(half + 0.3, 47.2, -7.6), WORN, name="cutting_edge", split=16)
    for i in range(12):
        x = -28.6 + i * 5.2
        m.box("blade", *q.p(x - 0.5, 47.1, -9.2), *q.p(x + 0.5, 47.45, -8.3), M.iron, name="edge_bolt")
    for s in (-1, 1):
        for (a0, b0), (a1, b1) in zip(curve, curve[1:]):
            m.panel("blade", [q.p(s * half, a0, b0), q.p(s * half, a1, b1), q.p(s * half, a1 - 1.35, b1), q.p(s * half, a0 - 1.35, b0)], HAZARD, out=(s, 0, 0), name="blade_end")
        m.box("blade", *q.p(s * (half - 1.4) - 1.6, 46.0, -10.0), *q.p(s * (half - 1.4) + 1.6, 47.8, -5.2), WORN, name="end_bit")
    for y in (-6.6, 1.2, 8.0):
        m.box("blade_paint", *q.p(-half + 1.0, 40.0, y - 1.1), *q.p(half - 1.0, 43.4, y + 1.1), M.paint, name="blade_rib", split=16)
    for x in (-18.0, -6.0, 6.0, 18.0):
        m.box("blade_paint", *q.p(x - 0.8, 40.2, -8.0), *q.p(x + 0.8, 43.6, 9.0), M.paint, name="blade_rib")
    for s in (-1, 1):
        m.box("blade_paint", *q.p(s * 12.6 - 1.0, 38.6, 3.6), *q.p(s * 12.6 + 1.0, 43.0, 8.0), M.paint, name="ram_lug")
    ram(m, "a", (22.0, 36.0), along(pin, 40.0, 6.0), (-12.6, 12.6), 11.0, 29.5, 1.8, back=14.5)
    # ---- a ripper behind
    m.box("trim", -10.0, 9.0, 30.6, 10.0, 15.6, 34.4, CAST, name="ripper_mount", split=20)
    for s in (-1, 1):
        m.box("body", s * 8.6 - 1.2, 9.6, 33.6, s * 8.6 + 1.2, 12.6, 42.0, M.paint, name="ripper_arm")
        m.rod("trim", (s * 5.0, 21.0, 31.4), (s * 5.0, 15.2, 39.4), 1.2, RAM, "ripper_ram")
    m.box("body", -14.6, 9.4, 38.6, 14.6, 14.6, 43.0, M.paint_edged, name="ripper_beam", split=15)
    for x in (-10.6, 0.0, 10.6):
        m.box("trim", x - 0.9, 3.6, 39.2, x + 0.9, 17.4, 42.4, WORN, name="ripper_shank")
        m.box("trim", x - 0.7, 1.4, 38.0, x + 0.7, 5.0, 41.4, CAST, rot=(-28, 0, 0), name="ripper_tooth")
    return m


# ---------------------------------------------------------------- the wheel loader

def loader(height, curl):
    """ArmGeometry.loader: the pins of its arms and its bucket."""
    a = math.asin((height * 16 + 6 - 38) / 45.0)
    end = along((14.0, 38.0, a), 45.0, 0.0)
    return (14.0, 38.0, a), (*end, math.radians(42 * curl if curl > 0 else 52 * curl))


def wheel_loader():
    m = Model("wheel_loader", "Wheel Loader", [eye(0, 36, 5)])
    # ---- the back half: the engine under a rounded hood, with a counterweight
    k = lambda z, w, y0, y1, c=0.6: (z, [(w - 1.0, y0), (w, y0 + 1.4), (w, y1 - 4.6), (w - 1.6, y1 - 1.6), (w - 4.6, y1), (0, y1 + c)])
    b = Body(m, [k(14.0, 13.2, 20.0, 42.0), k(30.0, 13.2, 20.0, 41.0), k(41.0, 12.6, 20.6, 38.8), k(43.6, 11.4, 21.6, 37.2, 0.3)])
    b.skin()
    b.cap(43.6)
    m.box("trim", -9.6, 23.0, 43.4, 9.6, 34.4, 44.2, {"*": M.black, "south": MESHED}, name="grille", split=20)
    m.panel("trim", [(-7.0, 34.7, 43.75), (7.0, 34.7, 43.75), (7.0, 36.9, 43.75), (-7.0, 36.9, 43.75)], M.decal(M.label("REIKO L60", (34, 35, 38), None)), out=(0, 0, 1), name="badge")
    P.plate(m, 1, 23.0, 46.4, h=2.6)
    side_seams(m, [[(22.0, 21), (22.0, 42)], [(33.6, 21), (33.6, 40)]])
    top_seams(m, [[(-8.6, 15), (-8.6, 42)], [(8.6, 15), (8.6, 42)]])
    for s in (-1, 1):
        x = s * 13.2
        face = "east" if s > 0 else "west"
        m.box("trim", x - 0.3, 27.0, 23.6, x + 0.3, 35.0, 32.2, {"*": M.black, face: M.slats((62, 64, 70), (12, 12, 14), 1.0, 0.5)}, name="hood_vent")
        m.box("trim", x - 0.3, 29.0, 35.0, x + 0.1, 34.0, 39.8, {"*": M.black, face: MESHED}, name="hood_vent")
    crate(m, "body", -14.6, 10.0, 38.6, 14.6, 21.4, 47.4, M.paint, 2.4, under=True, name="counterweight")
    m.box("trim", -11.6, 12.0, 47.2, 11.6, 14.4, 47.8, HAZARD, name="counterweight_stripe")
    m.rod("trim", (0, 11.6, 49.0), (0, 18.0, 49.0), 0.6, M.chrome, "tow_pin")
    for y in (12.0, 17.0):
        m.box("trim", -2.2, y, 47.0, 2.2, y + 1.2, 50.0, CAST, name="tow_hitch")
    for s in (-1, 1):
        a, c = sorted((s * 9.8, s * 13.4))
        rear_lamp(m, a, 16.4, c, 20.2, 47.4)
    exhaust(m, 7.5, 24.0, 41.4, 54.0)
    P.tube(m, "trim", (-6.4, 41.4, 24.0), (-6.4, 44.6, 24.0), 1.1, M.black, 8, "air_intake")
    P.tube(m, "trim", (-6.4, 44.6, 24.0), (-6.4, 47.4, 24.0), 2.2, M.black, 10, "air_cap")
    m.box("trim", -10.0, 9.0, 3.0, 10.0, 20.4, 40.0, CAST, name="rear_frame", split=19)
    m.box("trim", -15.0, 9.4, 24.0, 15.0, 14.6, 28.0, CAST, name="axle_housing", split=15)
    P.tube(m, "trim", (0, 9.0, 2.0), (0, 24.0, 2.0), 3.2, M.chrome, 12, "bend_pin")
    P.flare(m, 18.6, 12.0, 26.0, 13.6, 0.7, 5.4, 9, 150, M.paint, bone="body")
    for s in (-1, 1):
        m.rod("trim", (s * 6.6, 15.0, 9.0), (s * 7.4, 15.0, -3.4), 1.0, RAM, "steering_ram")
        # the steps up to the cab
        a, c = sorted((s * 13.0, s * 20.4))
        m.box("trim", a, 25.4, -5.0, c, 26.6, 12.6, {"*": M.black, "up": M.tread_plate()}, name="platform")
        for i, (y, z) in enumerate(((9.4, 5.4), (14.6, 6.0), (19.8, 6.6))):
            m.box("trim", s * 17.6 - 2.6, y, z - 1.6, s * 17.6 + 2.6, y + 0.8, z + 1.8, {"*": M.black, "up": M.tread_plate()}, name="step")
        for d in (-2.9, 2.9):
            m.rod("trim", (s * 17.6 + d, 8.6, 4.6), (s * 17.6 + d, 26.0, 7.6), 0.4, DARK, "step_rail")
        rail(m, [(s * 19.8, -4.2), (s * 19.8, 3.0)], 26.4, 38.0)
    # ---- the cab, over the bend
    cab(m, 0, 5.0, 24.0, 33.0, 55.4, 57.8, 11.8, -12.6, 10.6, slant=2.4, sill=35.4, door=-1)
    desk(m, 0, 36, 5, 10.4, 25.0, wheel=True, screen=1)
    # ---- the front half: the arms' tower, the front axle, its lamps
    f = "front"
    m.bone("front", (0, 0, 0))
    m.bone("front_paint", (0, 0, 0))
    m.box(f, -8.0, 9.4, -34.0, 8.0, 18.0, 1.4, CAST, name="front_frame", split=18)
    m.box(f, -15.0, 9.4, -26.0, 15.0, 14.6, -22.0, CAST, name="axle_housing", split=15)
    m.box(f, -5.6, 12.0, 0.0, 5.6, 21.0, 4.6, M.iron, name="bend_yoke")
    tower = [(17.0, -8.0), (17.0, -27.0), (26.0, -23.0), (40.4, -17.4), (41.8, -14.0), (40.4, -10.6), (26.0, -9.0)]
    for s in (-1, 1):
        for x, d, mm in ((5.6, 1, M.paint), (4.4, -1, M.dark_paint)):
            m.panel("front_paint", [(s * x, y, z) for y, z in tower], mm, out=(s * d, 0, 0), name="tower")
        for (y0, z0), (y1, z1) in zip(tower[1:], tower[2:] + tower[:1]):
            a, c = sorted((s * 4.4, s * 5.6))
            m.panel("front_paint", [(a, y0, z0), (c, y0, z0), (c, y1, z1), (a, y1, z1)], M.paint, out=(0, (y0 + y1) / 2 - 29.0, (z0 + z1) / 2 + 14.0), name="tower_edge")
        m.rod(f, (s * 5.6, 32.0, -19.6), (s * 14.6, 38.0, -21.0), 0.8, DARK, "lamp_arm")
        a, c = sorted((s * 12.6, s * 17.0))
        m.box(f, a - 0.3, 36.7, -22.2, c + 0.3, 42.3, -20.4, M.black, name="headlight_shell")
        m.box(f, a, 38.6, -22.6, c, 42.0, -21.8, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
        m.box(f, a, 37.0, -22.6, c, 38.4, -21.8, M.amber, name="turn_signal")
        m.rod(f, (s * 8.0, 17.0, -24.0), (s * 14.0, 25.0, -24.0), 1.0, DARK, "guard_arm")
    P.flare(m, 18.6, 12.0, -24.0, 13.6, 0.7, 5.4, 9, 120, M.paint, bone="front_paint")
    m.box(f, -4.4, 17.6, -24.0, 4.4, 23.0, -9.0, DARK, name="tower_floor")
    P.tube(m, f, (-12.4, 38.0, -14.0), (12.4, 38.0, -14.0), 1.6, M.chrome, 10, "arms_pin")
    P.tube(m, f, (-11.6, 20.0, -4.0), (11.6, 20.0, -4.0), 1.2, M.chrome, 10, "ram_pin")
    # ---- its arms and its bucket
    arms, buck = loader(0.4, 1.0)
    q = Limb(m, "arms", arms)
    top = [(-3.4, 3.6), (8.0, 5.4), (22.0, 6.6), (34.0, 5.0), (45.0, 2.8)]
    low = [(-3.4, -3.0), (8.0, -2.4), (22.0, -1.8), (34.0, -2.4), (45.0, -2.8)]
    for s in (-1, 1):
        for x, d, mm in ((11.2, 1, M.paint), (7.4, -1, M.paint)):
            for (a, c), (e, g) in zip(zip(top, top[1:]), zip(low, low[1:])):
                m.panel("arms_paint", [q.p(s * x, *a), q.p(s * x, *c), q.p(s * x, *g), q.p(s * x, *e)], mm, out=(s * d, 0, 0), name="arm")
        for edge, up in ((top, 1), (low, -1)):
            for a, c in zip(edge, edge[1:]):
                m.panel("arms_paint", [q.p(s * 7.4, *a), q.p(s * 11.2, *a), q.p(s * 11.2, *c), q.p(s * 7.4, *c)], M.paint, out=(0, up, 0), name="arm_edge")
        P.tube(m, "arms_paint", q.p(s * 7.2, 0, 0), q.p(s * 11.4, 0, 0), 4.0, M.paint, 12, "boss")
        P.tube(m, "arms_paint", q.p(s * 7.2, 45, 0), q.p(s * 11.4, 45, 0), 3.4, M.paint, 12, "boss")
        m.panel("arms", [q.p(s * 11.35, 12.0, 4.0), q.p(s * 11.35, 32.0, 4.0), q.p(s * 11.35, 32.0, -0.8), q.p(s * 11.35, 12.0, -0.8)], M.decal(M.label("L60", (34, 35, 38), None, bold=True)), out=(s, 0, 0), name="badge")
        m.panel("arms_paint", [q.p(s * 9.3, 26.0, 0.0), q.p(s * 9.3, 34.0, 0.0), q.p(s * 9.3, 32.0, -5.0), q.p(s * 9.3, 28.0, -5.0)], M.paint, out=(s, 0, 0), name="ram_lug")
    P.tube(m, "arms_paint", q.p(-7.6, 27.0, 2.0), q.p(7.6, 27.0, 2.0), 3.0, M.paint, 12, "cross_tube")
    q.pin(45.0, 0.0, 12.0, 1.4)
    q.pin(30.0, -2.5, 11.4, 1.2)
    loader_bucket(m, buck)
    ram(m, "a", (4.0, 20.0), along(arms, 30.0, -2.5), (-9.3, 9.3), 20.0, 28.5, 2.0, back=8.5)
    ram(m, "b", (20.0, 42.0), along(buck, -1.0, 11.0), (0,), 29.0, 29.0, 2.2)
    # ---- wheels
    for n, s, z in (("wheel_fl", -1, -24), ("wheel_fr", 1, -24), ("wheel_rl", -1, 26), ("wheel_rr", 1, 26)):
        P.wheel(m, n, s * 18.6, 12, z, 12, 9.4, "steel", (240, 178, 22), rim=0.56, tread="lug", disc_brake=False, segs=20, lugs=8)
    return m


def loader_bucket(m, pin):
    q = Limb(m, "bucket", pin)
    half = 28.0
    inner = M.flat((112, 114, 120), 0.18)
    shell = [(10.0, 16.0), (5.6, 13.0), (3.8, 7.0), (3.8, 0.0), (5.4, -4.2), (9.0, -6.0), (22.0, -6.0)]
    for (a0, b0), (a1, b1) in zip(shell, shell[1:]):
        out = np.array([0, (b0 + b1) / 2 - 4.0, -((a0 + a1) / 2 - 13.0)])
        for x0, x1 in ((-half, 0.0), (0.0, half)):
            m.panel("bucket_paint", [q.p(x0, a0, b0), q.p(x1, a0, b0), q.p(x1, a1, b1), q.p(x0, a1, b1)], M.paint, out=out, back=inner, name="bucket_shell")
    for s in (-1, 1):
        m.panel("bucket_paint", [q.p(s * half, a, b) for a, b in shell], M.paint, out=(s, 0, 0), back=inner, name="bucket_cheek")
        m.panel("bucket", [q.p(s * (half + 0.12), a, b) for a, b in ((10.0, 16.0), (8.4, 15.0), (19.6, -5.8), (22.0, -6.0))], WORN, out=(s, 0, 0), name="bucket_edge")
        # the ears it hangs by, either side of each arm
        for x in (6.2, 12.4):
            m.box("bucket_paint", *q.p(s * x - 0.6, -2.4, -3.2), *q.p(s * x + 0.6, 3.8, 4.4), M.paint, name="bucket_ear")
        m.box("bucket_paint", *q.p(s * 3.0 - 0.6, -3.0, 8.4), *q.p(s * 3.0 + 0.6, 4.3, 13.2), M.paint, name="ram_lug")
        m.box("bucket", *q.p(s * (half - 0.4) - 0.7, 18.0, -6.2), *q.p(s * (half - 0.4) + 0.7, 23.2, -2.4), WORN, name="side_cutter")
    q.pin(-1.0, 11.0, 4.0, 1.2)
    m.box("bucket", *q.p(-half - 0.3, 19.4, -6.4), *q.p(half + 0.3, 23.0, -5.4), WORN, name="cutting_edge", split=19)
    m.box("bucket_paint", *q.p(-half, 9.0, 15.2), *q.p(half, 11.6, 17.0), M.paint_edged, name="bucket_lip", split=19)
    for i in range(8):
        x = -25.2 + i * 7.2
        m.box("bucket", *q.p(x - 1.0, 21.6, -6.7), *q.p(x + 1.0, 25.4, -5.2), CAST, name="tooth")
        m.box("bucket", *q.p(x - 0.65, 25.2, -6.4), *q.p(x + 0.65, 27.0, -5.6), M.flat((150, 153, 160), 0.1), name="tooth")


# ---------------------------------------------------------------- the crane

def crane_pins(reach, height, up):
    """ArmGeometry.crane: the boom's pin, its length and its tip."""
    foot = (-16.0, 46.0)
    out = max(reach * 16 - foot[0], 20.0)
    rise = max(height * 16 + 9.0, foot[1] + out * math.tan(math.radians(1 + 34 * up))) - foot[1]
    rise = max(math.sqrt(max(0, 88.0 ** 2 - out * out)), min(rise, math.sqrt(max(0, 316.0 ** 2 - out * out))))
    a = math.atan2(rise, out)
    n = min(max(math.hypot(out, rise), 88.0), 316.0)
    return (*foot, a), n, along((*foot, a), n, 0)


def crane():
    m = Model("crane", "Crane", [eye(-13, 36, -6)])
    # ---- the carrier
    m.box("under", -9.6, 11.6, -44.0, 9.6, 19.6, 46.0, CAST, name="frame", split=18)
    for z in (-28.0, 28.0):
        m.box("under", -14.0, 9.6, z - 2.6, 14.0, 14.4, z + 2.6, M.iron, name="axle_housing", split=14)
        m.box("under", -3.4, 7.8, z - 3.6, 3.4, 16.0, z + 3.6, CAST, name="differential")
    crate(m, "under_paint", -20.6, 19.4, -45.0, 20.6, 25.0, -14.0, M.paint, 1.6, top=M.on(M.paint), name="front_deck")
    crate(m, "under_paint", -20.6, 19.4, 14.0, 20.6, 25.0, 46.0, M.paint, 1.6, name="rear_deck")
    m.box("under_paint", -13.0, 19.4, -14.6, 13.0, 23.0, 14.6, M.paint, name="mid_deck", split=15)
    for z0, z1 in ((-43.0, -15.6), (15.6, 44.0)):
        for s in (-1, 1):
            a, c = sorted((s * 11.0, s * 19.8))
            m.box("under", a, 24.8, z0, c, 25.3, z1, {"*": M.black, "up": M.tread_plate()}, name="deck_plate", split=15)
    for s in (-1, 1):
        x = s * 20.6
        for z0, z1 in ((-43.4, -16.0), (16.0, 44.4)):
            m.box("under", x - 0.2, 20.0, z0, x + 0.25, 21.8, z1, HAZARD, name="deck_stripe", split=14)
        for y in (9.0, 14.4):
            m.box("under", s * 18.6 - 2.2, y, -7.0, s * 18.6 + 2.2, y + 0.9, 0.0, {"*": M.black, "up": M.tread_plate()}, name="step")
        for d in (-6.6, -0.4):
            m.rod("under", (s * 18.6, 8.6, d), (s * 16.6, 22.0, d), 0.45, DARK, "step_rail")
        crate(m, "under_paint", s * 11.0, 9.0, 3.0, s * 19.4, 18.6, 13.0, M.paint, 1.2, under=True, name="fuel_tank" if s > 0 else "battery_box")
        P.tube(m, "under", (s * 19.2, 16.4, 8.0), (s * 20.4, 16.4, 8.0), 1.2, M.flat((40, 150, 70), 0.04) if s > 0 else M.chrome, 8, "filler_cap")
    # outriggers: a box across each end, with a leg that slides out of it and a foot that comes down
    for n, s in (("l", -1), ("r", 1)):
        m.bone("outrigger_" + n, (0, 14, 0))
        m.bone("jack_" + n, (0, 14, 0))
        for z in (-40.4, 41.4):
            a, c = sorted((s * 2.0, s * 20.0))
            m.box("outrigger_" + n, a, 13.0, z - 1.7, c, 16.6, z + 1.7, M.on(YELLOW), name="outrigger_leg", split=18)
            m.box("outrigger_" + n, s * 21.0 - 2.0, 7.4, z - 2.0, s * 21.0 + 2.0, 18.4, z + 2.0, M.on(YELLOW), name="outrigger_post")
            m.box("outrigger_" + n, s * 23.0 - 0.1, 8.4, z - 1.6, s * 23.0 + 0.2, 17.4, z + 1.6, HAZARD, name="outrigger_stripe")
            P.tube(m, "jack_" + n, (s * 21.0, 6.8, z), (s * 21.0, 15.0, z), 1.2, M.chrome, 8, "jack")
            P.tube(m, "jack_" + n, (s * 21.0, 6.0, z), (s * 21.0, 7.2, z), 3.6, WORN, 12, "jack_foot")
    for z in (-40.4, 41.4):
        for y in (12.0, 16.6):
            m.box("under", -19.0, y, z - 2.6, 19.0, y + 1.0, z + 2.6, DARK, name="outrigger_box", split=19)
        for d in (-2.6, 1.7):
            m.box("under", -19.0, 12.6, z + d, 19.0, 17.0, z + d + 0.9, DARK, name="outrigger_box", split=19)
    for s in (-1, 1):
        a, c = sorted((s * 14.0, s * 18.0))
        m.box("under", a - 0.3, 20.2, -45.6, c + 0.3, 24.2, -44.6, M.black, name="headlight_shell")
        m.box("under", a, 21.4, -46.0, c, 24.0, -45.2, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
        m.box("under", a, 20.4, -46.0, c, 21.2, -45.2, M.amber, name="turn_signal")
        m.box("under", a - 0.3, 20.2, 45.6, c + 0.3, 24.2, 46.6, M.black, name="taillight_bezel")
        m.box("under", a, 22.4, 46.2, c, 24.0, 47.0, M.red, name="taillight")
        m.box("under", a, 20.4, 46.2, c, 22.2, 47.0, M.amber, name="turn_signal")
    m.panel("under", [(-7.0, 20.6, -45.12), (7.0, 20.6, -45.12), (7.0, 23.6, -45.12), (-7.0, 23.6, -45.12)], M.decal(M.label("REIKO C35", (34, 35, 38), None)), out=(0, 0, -1), name="badge")
    P.plate(m, 1, 22.2, 46.5, h=2.6, bone="under")
    P.tube(m, "under", (0, 22.6, 0), (0, 26.2, 0), 11.6, M.iron, 20, "turntable")
    P.tube(m, "under", (0, 23.4, 0), (0, 24.6, 0), 12.4, M.slats((92, 95, 102), (34, 35, 38), 1.0, 0.5, vertical=True), 20, "turntable_teeth")
    for n, s, z in (("wheel_fl", -1, -28), ("wheel_fr", 1, -28), ("wheel_rl", -1, 28), ("wheel_rr", 1, 28)):
        P.wheel(m, n, s * 17.6, 11, z, 11, 9.0, "steel", (206, 209, 215), rim=0.58, tread="lug", disc_brake=False, segs=20, lugs=8)
        m.box("under", s * 17.6 - 4.6, 18.6, z - 9.0, s * 17.6 + 4.6, 19.5, z + 9.0, M.dark, name="wheel_well")
    # ---- the house: floor, engine, counterweight, winch
    m.box("trim", -20.6, 26.2, -20.0, 20.6, 28.6, 30.0, {"*": DARK, "up": M.tread_plate()}, name="house_floor", split=16)
    crate(m, "body", 7.0, 28.4, -13.0, 20.4, 42.0, 22.0, M.paint, 2.2, name="engine_cover")
    side_seams(m, [[(5.0, 29), (5.0, 41)]])
    m.box("trim", 20.1, 31.0, -9.6, 20.7, 39.0, 2.6, {"*": M.black, "east": M.slats((62, 64, 70), (12, 12, 14), 1.0, 0.5)}, name="engine_vent", split=16)
    m.box("trim", 20.1, 31.0, 7.4, 20.7, 39.0, 18.6, {"*": M.black, "east": MESHED}, name="engine_vent")
    m.box("trim", 9.0, 41.8, -10.0, 18.4, 42.5, 0.0, {"*": M.black, "up": M.slats((62, 64, 70), (12, 12, 14), 1.0, 0.5)}, name="hood_vent")
    exhaust(m, 16.4, 13.0, 41.6, 52.0)
    k = lambda z, w, y0, y1: (z, [(w - 1.0, y0), (w, y0 + 1.2), (w, y1 - 2.6), (w - 1.6, y1 - 0.8), (w - 4.0, y1), (0, y1)])
    b = Body(m, [k(22.0, 20.8, 25.6, 43.0), k(31.0, 20.4, 25.6, 43.0), k(35.4, 18.2, 26.0, 42.4), k(37.6, 14.4, 26.8, 41.4)])
    b.skin()
    b.cap(22.0, out=(0, 0, -1))
    b.cap(37.6)
    m.box("trim", -12.0, 27.6, 37.4, 12.0, 30.4, 38.0, HAZARD, name="counterweight_stripe")
    m.panel("trim", [(-9.0, 32.6, 37.72), (9.0, 32.6, 37.72), (9.0, 38.6, 37.72), (-9.0, 38.6, 37.72)], M.decal(M.label("C35", (34, 35, 38), None, bold=True)), out=(0, 0, 1), name="badge")
    for s in (-1, 1):
        a, c = sorted((s * 14.6, s * 17.4))
        m.box("trim", a - 0.3, 34.4, 35.6, c + 0.3, 38.6, 36.6, M.black, name="taillight_bezel")
        m.box("lights", a, 34.8, 36.2, c, 38.2, 37.0, M.red, name="taillight")
        m.panel("body", [(s * 6.2, 28.4, -4.0), (s * 6.2, 28.4, 22.0), (s * 6.2, 49.0, 20.0), (s * 6.2, 50.6, 16.0), (s * 6.2, 49.0, 12.0), (s * 6.2, 34.0, -4.0)], M.paint, out=(s, 0, 0), name="boom_bracket")
        m.panel("body", [(s * 5.4, 28.4, -4.0), (s * 5.4, 28.4, 22.0), (s * 5.4, 49.0, 20.0), (s * 5.4, 50.6, 16.0), (s * 5.4, 49.0, 12.0), (s * 5.4, 34.0, -4.0)], M.dark_paint, out=(-s, 0, 0), name="boom_bracket")
        for (y0, z0), (y1, z1) in (((49.0, 20.0), (50.6, 16.0)), ((50.6, 16.0), (49.0, 12.0)), ((49.0, 12.0), (34.0, -4.0)), ((34.0, -4.0), (28.4, -4.0))):
            a, c = sorted((s * 5.4, s * 6.2))
            m.panel("body", [(a, y0, z0), (c, y0, z0), (c, y1, z1), (a, y1, z1)], M.paint, out=(0, 1, (z0 + z1) / 2 - 14.0), name="boom_bracket_edge")
    P.tube(m, "trim", (-7.4, 46.0, 16.0), (7.4, 46.0, 16.0), 1.7, M.chrome, 12, "boom_pin")
    P.tube(m, "trim", (-5.4, 27.6, 2.0), (5.4, 27.6, 2.0), 1.4, M.chrome, 10, "ram_pin")
    P.tube(m, "trim", (-4.6, 46.6, 28.0), (4.6, 46.6, 28.0), 3.2, M.slats((120, 123, 130), (50, 52, 57), 0.8, 0.45, vertical=True), 12, "winch_drum")
    for s in (-1, 1):
        P.tube(m, "trim", (s * 4.6, 46.6, 28.0), (s * 5.6, 46.6, 28.0), 4.2, CAST, 12, "winch_flange")
        m.box("trim", s * 6.2 - 0.6, 42.6, 25.6, s * 6.2 + 0.6, 47.6, 30.4, DARK, name="winch_mount")
    rail(m, [(-19.8, 10.0), (-19.8, 21.6)], 28.4, 42.0)
    # ---- the cab
    cab(m, -14.0, -9.0, 28.4, 34.0, 54.6, 57.0, 6.9, -12.6, 14.0, slant=1.6, sill=37.0)
    desk(m, -13, 36, -6, 5.6, 29.4)
    # ---- the boom, its three sections, the cable and the hook
    pin, length, tip = crane_pins(4.45, 2.55, 0.0)
    q = Limb(m, "boom", pin)
    for x0, a0, b0, x1, a1, b1 in ((-4.6, -4.0, -4.6, 4.6, 88.0, 4.8),):
        m.box("boom_paint", *q.p(x0, a0, b0 + 1.0), *q.p(x1, a1, b1 - 1.0), M.paint, name="boom", split=16)
        m.box("boom_paint", *q.p(x0 + 1.0, a0, b0), *q.p(x1 - 1.0, a1, b1), M.paint, name="boom", split=16)
    q.boss(0, 0, 5.0, 4.4)
    for s in (-1, 1):
        m.panel("boom", [q.p(s * 4.68, 20.0, 2.8), q.p(s * 4.68, 46.0, 2.8), q.p(s * 4.68, 46.0, -2.6), q.p(s * 4.68, 20.0, -2.6)], M.decal(M.label("REIKO", (34, 35, 38), None, bold=True)), out=(s, 0, 0), name="badge")
        q.box(s * 4.7 - 0.2, 78.0, -3.6, s * 4.7 + 0.2, 86.6, 3.8, HAZARD, name="boom_stripe")
        m.panel("boom_paint", [q.p(s * 2.6, 38.0, -4.0), q.p(s * 2.6, 50.0, -4.0), q.p(s * 2.6, 46.4, -6.6), q.p(s * 2.6, 41.6, -6.6)], M.paint, out=(s, 0, 0), name="ram_lug")
    q.pin(44.0, -4.6, 3.4, 1.3)
    q.box(-5.0, 86.4, -5.0, 5.0, 88.4, 5.2, DARK, name="boom_collar")
    for i, h in ((1, 3.7), (2, 2.9), (3, 2.2)):
        t = Limb(m, "fly%d" % i, pin, paint=i < 3)
        end = 88.0 + (1.6, 3.2, 1.0)[i - 1]
        mat = M.paint if i < 3 else M.on(YELLOW)
        m.box(t.paint, *t.p(-h, 10.0, -h), *t.p(h, end, h + 0.2), mat, name="fly%d" % i, split=16)
        t.box(-h - 0.35, end - 1.2, -h - 0.35, h + 0.35, end, h + 0.55, DARK, name="fly_collar")
        if i == 3:
            for s in (-1, 1):
                m.panel("fly3", [t.p(s * 2.5, 84.0, 3.4), t.p(s * 2.5, 90.0, 4.6), t.p(s * 2.5, 92.0, 1.0), t.p(s * 2.5, 90.0, -4.0), t.p(s * 2.5, 85.0, -3.0)], M.on(YELLOW), out=(s, 0, 0), name="boom_head")
            P.tube(m, "fly3", t.p(-2.0, 88.0, 1.6), t.p(2.0, 88.0, 1.6), 2.6, CAST, 12, "sheave")
            P.tube(m, "fly3", t.p(-2.9, 88.0, 1.6), t.p(2.9, 88.0, 1.6), 0.8, M.chrome, 8, "sheave_pin")
    ram(m, "a", (-2.0, 27.0), along(pin, 44.0, -4.0), (0,), 32.0, 31.0, 2.6)
    c = Limb(m, "cable", (tip[0], tip[1], 0.0), paint=False)
    hook = 2.55 * 16
    for s in (-1, 1):
        c.box(s * 0.9 - 0.25, -0.25, -16.0, s * 0.9 + 0.25, 0.25, 0.0, M.flat((40, 41, 45), 0.1), name="cable")
    h = Limb(m, "hook", (tip[0], hook, 0.0), paint=False)
    for s in (-1, 1):
        h.box(s * 2.0 - 0.7, -2.6, 3.4, s * 2.0 + 0.7, 2.6, 9.2, M.on(YELLOW), name="hook_block")
        h.box(s * 2.75 - 0.1, -1.8, 4.4, s * 2.75 + 0.1, 1.8, 8.2, HAZARD, name="hook_block")
    P.tube(m, "hook", h.p(-1.3, 0, 6.6), h.p(1.3, 0, 6.6), 2.2, CAST, 10, "hook_sheave")
    h.box(-0.6, -0.6, 1.8, 0.6, 0.6, 4.0, M.chrome, name="hook_shank")
    for i in range(6):
        t0, t1 = math.radians(100 - i * 45), math.radians(100 - (i + 1) * 45)
        m.rod("hook", h.p(0, 1.5 * math.cos(t0), 0.4 + 1.5 * math.sin(t0)), h.p(0, 1.5 * math.cos(t1), 0.4 + 1.5 * math.sin(t1)), 0.55, M.flat((206, 60, 40), 0.05), "hook")
    return m


MODELS = {f.__name__: f for f in (excavator, bulldozer, wheel_loader, crane)}
