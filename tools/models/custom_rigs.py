"""Big rigs' and buses' own parts: tall noses, chrome, sleepers, saddle tanks, bus doors and long decks.

Most go on every frame, as anything does: these only look most at home on a truck. What can't (a sleeper, a coach's tail) is made
for one size: "rear:h" is every back end of a big rig's, and "rear:b" of a bus's."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from body import Body, inside
from cars import end_seams, side_seams, top_seams
from custom_cabin import LINING, SEAL, Side, card, edges, full, glazed, handle, house, lower as door_skin, molding, pillar, poly, posts, scuttle, upper
from custom_front import HOLE, SATIN, arch, badge, back, bulb, hood_y, housing, joint, lamps, lid, pins, sect, shell, side, seams, surround, wheel_y, wrap
from custom_mech import ALU, CAST, HOSE, IRON, cable, coated, gearbox, headers, heights, inline, knuckle, low, motor, names, pipe, pulleys, shifter, solid_axle, stack_at, top, vee
from custom_rear import FRONT, box_back, cab, cab_back, deck, lamps as rear_lamps, span, wrap as rear_wrap
from custom_wheels import ZERO, barrel, hub, rim, round_, wall
from kit import S, grain, noise

POLISH = M.brushed((212, 215, 222), 0.05)
STAINLESS = M.brushed((196, 199, 206), 0.07)
BLACKED = M.flat((30, 31, 34), 0.05)
YELLOW = M.flat((240, 178, 26), 0.04)
CREAM = M.flat((222, 214, 196), 0.04)


def quilt(size=1.5):
    """Stainless sheet, stitched into diamonds and polished."""
    def f(F, rgba):
        a, b = (F.a + F.b) / size, (F.a - F.b) / size
        u, v = np.modf(np.abs(a))[0], np.modf(np.abs(b))[0]
        k = 196 + 34 * np.where((np.floor(a) + np.floor(b)) % 2 == 0, u, 1 - u)
        k = np.where((u < 0.10) | (v < 0.10), 142, k)
        rgba[..., :3] = k[..., None] * np.array([1, 1.005, 1.02])
    return f


def tufted(c, button=(196, 146, 92), wide=1.75, high=2.25):
    """Padded vinyl, buttoned down in diamonds: what every long-haul bunk is done out in."""
    c, button = M.col(c), M.col(button)

    def f(F, rgba):
        a, b = F.a / wide, F.b / high
        u, v = np.mod((a + b) / 2, 1.0), np.mod((a - b) / 2, 1.0)
        puff = np.minimum(np.minimum(u, 1 - u), np.minimum(v, 1 - v)) * 2  # (none along the stitches, one in the middle)
        rgba[..., :3] = c * (0.72 + 0.36 * np.sqrt(puff))[..., None] * (1 + 0.04 * (grain(F.P, 5) - 0.5))[..., None]
        na, nb = np.round(a), np.round(b)
        rgba[((na + nb) % 2 == 0) & (np.abs(a - na) * wide < 0.25) & (np.abs(b - nb) * high < 0.25), :3] = button
    return f


TUFT = tufted((150, 104, 66))
CARPET = M.flat((74, 66, 60), 0.12)


def punched(c=(206, 209, 216), hole=(18, 19, 21), w=1.5, h=0.75):
    """Sheet with rows of slots punched in it, each row half a slot along from the last."""
    c, hole = M.col(c), M.col(hole)

    def f(F, rgba):
        row = np.floor(F.b / h)
        x = (F.a + (row % 2) * w / 2) % w
        y = F.b % h
        rgba[..., :3] = c * (1 + 0.05 * (grain(F.P, 4) - 0.5))[..., None]
        rgba[(x > w * 0.25) & (y > h * 0.34), :3] = hole
    return f


def bullet(m, x, y, z, r=0.42, bone="up_lights", mat=None, base="up_trim", L=1.5, ax=-1):
    """A torpedo-shaped marker lamp on a chrome foot, pointing forward."""
    P.lathe(m, base, (x, y, z), [(ax * -L * 0.6, r * 0.5), (0.0, r * 1.15)] if ax < 0 else [(0.0, r * 1.15), (L * 0.6, r * 0.5)], 8, M.chrome, "marker_lamp")
    P.lathe(m, bone, (x, y, z), [(ax * L * 0.55, r * 0.35), (0.0, r)] if ax < 0 else [(0.0, r), (L * 0.55, r * 0.35)], 8, mat or M.amber_plain, "marker_lamp")
    m.box(bone, x - r * 0.35, y - r * 0.35, z + ax * L * 0.6 - 0.05, x + r * 0.35, y + r * 0.35, z + ax * L * 0.5 + 0.05, mat or M.amber_plain, name="marker_lamp", share="bullet")


# ---------------------------------------------------------------- front ends

def front_rig(m, f):
    """Square shoulders and a tall chrome radiator shell, standing well out from them."""
    s, z = f.size, -f.len
    h = f.deck(z + f.join)
    shell(m, f, [sect(z, s.W - 0.4, h - 0.3, s.sill + 0.2, s.mid, 1.2, 1.0, 0.6, 0.2), sect(z + 0.7, s.W - 0.1, h, s.sill + 0.1, s.mid, 1.2, 1.1, 0.9, 0.2), joint(f)])
    k = s.W / 15
    x, t, d = f.gw + 0.1, f.nose + 1.0 * k, 1.5 * k
    yb = f.lo - 0.7 * k
    ze = z + f.join
    for q in (-1, 1):
        a, c = sorted((q * x, q * (x + 0.85 * k)))
        m.box("trim", a, yb, z - d, c, f.hi + 0.1, z + 0.4, M.chrome, name="radiator_shell")
        m.panel("trim", [(q * (x + 0.85 * k), f.hi + 0.1, z - d), (q * (x - 0.9 * k), t, z - d), (q * (x - 0.9 * k), t, z + 0.6), (q * (x + 0.85 * k), f.hi + 0.1, z + 0.6)], M.chrome, out=(q, 1, 0), name="radiator_shell")
        m.panel("body", [(q * (x - 0.9 * k), t, z + 0.6), (q * (x - 0.9 * k), f.deck(ze) + 0.35, ze), (q * (x + 0.9 * k), f.deck(ze) + 0.1, ze), (q * (x + 0.85 * k), f.hi + 0.1, z + 0.6)], M.paint, out=(q, 1, 0), name="hood_nose")
        for i in range(4):  # studs down it
            y = yb + 0.6 * k + i * (f.hi - yb - 0.8 * k) / 3
            m.box("trim", q * (x + 0.42 * k) - 0.14, y - 0.14, z - d - 0.12, q * (x + 0.42 * k) + 0.14, y + 0.14, z - d + 0.05, M.steel, name="rivet", share="rivet")
    m.panel("trim", [(-x + 0.9 * k, t, z - d), (x - 0.9 * k, t, z - d), (x - 0.9 * k, t, z + 0.6), (-x + 0.9 * k, t, z + 0.6)], M.chrome, out=(0, 1, 0), name="radiator_shell")
    m.panel("body", [(-x + 0.9 * k, t, z + 0.6), (x - 0.9 * k, t, z + 0.6), (x - 0.9 * k, f.deck(ze) + 0.35, ze), (-x + 0.9 * k, f.deck(ze) + 0.35, ze)], M.paint, out=(0, 1, 0), name="hood_nose")
    m.panel("trim", [(-x - 0.85 * k, f.hi + 0.1, z - d), (x + 0.85 * k, f.hi + 0.1, z - d), (x - 0.9 * k, t, z - d), (-x + 0.9 * k, t, z - d)], M.chrome, out=(0, 0, -1), name="radiator_shell")
    m.box("trim", -x, yb, z - d, x, f.lo + 0.05, z + 0.2, M.chrome, name="radiator_shell", split=15)
    # something with wings on top of it
    P.tube(m, "trim", (0, t, z - d * 0.4), (0, t + 0.7 * k, z - d * 0.4), 0.3 * k, M.chrome, 6, "ornament", "ornfoot")
    P.lathe(m, "trim", (0, t + 1.0 * k, z - d * 0.4), [(-1.3 * k, 0.1), (-0.5 * k, 0.36 * k), (0.7 * k, 0.16 * k)], 6, M.chrome, "ornament")
    for q in (-1, 1):
        m.panel("trim", [(0, t + 1.0 * k, z - d * 0.4 - 0.5 * k), (q * 1.7 * k, t + 1.9 * k, z - d * 0.4 + 0.9 * k), (0, t + 1.0 * k, z - d * 0.4 + 0.5 * k)], M.chrome, out=(0, 1, -0.6), back=M.chrome, name="ornament")


def front_aero_rig(m, f):
    """Drawn in, laid back and smoothed over: what fuel bills do to a truck."""
    s, z = f.size, -f.len
    j = f.join
    shell(m, f, [sect(z, s.W * 0.80, f.nose - 1.3, s.sill + 1.0, f.lo, 1.8, 1.4), sect(z + j * 0.30, s.W * 0.90, f.nose - 0.2, s.sill + 0.6, s.mid - 0.8, 2.2, 1.6), sect(z + j * 0.65, s.W * 0.97, (f.nose + f.deck(z + j)) / 2 + 0.2, s.sill + 0.2, s.mid - 0.3, 1.6, 1.3), joint(f)])
    k = s.W / 15
    # a painted brow over the grille, running out over each lamp to the corner
    y0, y1 = f.hi - 0.1, f.nose - 0.9
    m.box("body", -f.gw - 0.6, y0, z - 0.75 * k, f.gw + 0.6, y1, z + 0.3, M.paint_edged, name="brow", split=15)
    for q in (-1, 1):
        m.panel("body", [(q * (f.gw + 0.6), y0, z - 0.75 * k), (q * (f.gw + 0.6), y1, z - 0.75 * k), (q * s.W * 0.81, y1 + 0.4, z + 0.6), (q * s.W * 0.81, y0 + 0.5, z + 0.6)], M.paint_edged, out=(q * 0.3, 0, -1), name="brow")
        m.panel("body", [(q * (f.gw + 0.6), y1, z - 0.75 * k), (q * s.W * 0.81, y1 + 0.4, z + 0.6), (q * s.W * 0.74, y1 + 0.5, z + 0.9), (q * (f.gw + 0.6), y1, z + 0.5)], M.paint_edged, out=(0, 1, 0), name="brow")
        # and an air curtain at each corner
        m.box("trim", q * (s.W * 0.86) - 0.25, f.lo + 0.3, z + 0.35, q * (s.W * 0.86) + 0.25, f.hi - 0.6, z + 1.5, HOLE, rot=(0, -q * 28, 0), name="air_curtain")
    m.rod("trim", (-f.gw - 0.2, y0 - 0.05, z - 0.8 * k), (f.gw + 0.2, y0 - 0.05, z - 0.8 * k), 0.16, M.chrome, "brow_trim")


def front_bus(m, f):
    """Round-topped and plain, with a black band across it and a little step in each corner for whoever cleans the glass."""
    s, z = f.size, -f.len
    h = f.deck(z + f.join)
    shell(m, f, [sect(z, s.W * 0.90, f.nose - 0.7, s.sill + 0.4, f.lo, 1.7, 1.5), sect(z + min(1.3, f.join * 0.35), s.W * 0.965, f.nose + 0.1, s.sill + 0.1, s.mid - 0.5, 2.4, 1.9), sect(z + f.join * 0.7, s.W * 0.99, (f.nose + h) / 2 + 0.15, s.sill, s.mid - 0.2, 1.5, 1.3), joint(f)])
    k = s.W / 15
    w = s.W * 0.86
    m.box("trim", -w, f.lo - 0.9 * k, z - 0.22, w, f.lo - 0.2 * k, z + 0.2, M.black, name="rub_rail", split=15)
    m.box("trim", -w, f.hi + 0.15, z - 0.16, w, f.hi + 0.42, z + 0.2, M.chrome, name="nose_trim", split=15)
    for q in (-1, 1):
        cx = q * s.W * 0.80
        m.box("trim", cx - 1.0 * k, f.lo - 1.6 * k, z - 1.1 * k, cx + 1.0 * k, f.lo - 1.3 * k, z + 0.4, {"*": M.steel, "up": M.tread_plate()}, name="bus_step")
        m.box("lights", *span(q, s.W * 0.80, s.W * 0.87)[:1], f.hi - 0.9 * k, z - 0.25, span(q, s.W * 0.80, s.W * 0.87)[1], f.hi, z + 0.2, M.amber_plain, name="marker_lamp")


def front_coach(m, f):
    """One long curve from the bumper to the glass, with a chrome wing swept round it."""
    s, z = f.size, -f.len
    j = f.join
    shell(m, f, [sect(z, s.W * 0.86, f.nose - 0.5, s.sill + 0.9, f.lo, 0.9, 1.0), sect(z + j * 0.35, s.W * 0.955, f.nose + 0.25, s.sill + 0.4, s.mid - 0.6, 1.4, 1.2), joint(f)])
    k = s.W / 15
    black = M.flat((22, 23, 26), 0.02, edged=False)
    m.box("trim", -s.W * 0.84, f.hi + 0.1, z - 0.14, s.W * 0.84, f.nose - 0.9, z + 0.2, black, name="black_band", split=15)
    pts = [(0.0, f.lo - 0.5 * k, z - 0.75 * k), (s.W * 0.46, f.lo - 0.35 * k, z - 0.55 * k), (s.W * 0.88, f.lo + 0.9 * k, z + 0.25), (s.W * 0.985, f.hi + 0.2, z + j * 0.55), (s.W + 0.12, s.belt - 1.6, z + j)]
    for q in (-1, 1):
        for a, b in zip(pts, pts[1:]):
            m.rod("trim", (q * a[0], *a[1:]), (q * b[0], *b[1:]), (0.32, 0.30), M.chrome, "coach_wing")
    P.tube(m, "trim", (0, f.hi + (f.nose - f.hi) * 0.1, z - 0.3), (0, f.hi + (f.nose - f.hi) * 0.1, z + 0.1), 0.8 * k, M.chrome, 10, "nose_badge", "coachbadge")
    P.roundel(m, "trim", (0, f.hi + (f.nose - f.hi) * 0.1, z - 0.36), 2, -1, 0.55 * k, M.flat((178, 30, 34), 0.03, edged=False), "nose_badge")


# ---------------------------------------------------------------- grilles

def grille_rig(m, f):
    """Two dozen polished bars, as tall as the hole they're in, behind a studded frame."""
    surround(m, f, M.chrome, 0.8, 0.9)
    back(m, f, HOLE)
    n = max(8, round(f.gw * 2 / 0.72))
    for i in range(1, n):
        x = -f.gw + 2 * f.gw * i / n
        m.box("trim", x - 0.13, f.lo + 0.3, -f.len - 0.7, x + 0.13, f.hi - 0.3, -f.len + 0.35, POLISH, name="grille_bar", share="rigbar")
    for y in (f.lo + (f.hi - f.lo) * t for t in (0.33, 0.67)):
        m.box("trim", -f.gw, y - 0.12, -f.len - 0.5, f.gw, y + 0.12, -f.len + 0.2, M.steel, name="grille_bar")


def grille_punched(m, f):
    """Stainless sheet with slots punched in it, and a bright rib down the middle."""
    surround(m, f, M.chrome, 0.5, 0.5)
    back(m, f, punched(), -0.1)
    m.box("trim", -0.3, f.lo, -f.len - 0.55, 0.3, f.hi, -f.len + 0.1, M.chrome, name="grille_bar")
    for q in (-1, 1):
        m.box("trim", q * f.gw * 0.52 - 0.14, f.lo, -f.len - 0.35, q * f.gw * 0.52 + 0.14, f.hi, -f.len + 0.1, M.chrome, name="grille_bar")
    badge(m, f, (24, 26, 30), 1.0)


def grille_shutter(m, f):
    """Angled blades that shut in the cold and open up when it's hot."""
    surround(m, f, SATIN, 0.6, 0.6)
    back(m, f, HOLE)
    n = max(3, round((f.hi - f.lo) / 0.95))
    for i in range(n):
        y = f.lo + (f.hi - f.lo) * (i + 0.5) / n
        for q in (-1, 1):
            a, c = sorted((q * 0.25, q * (f.gw - 0.1)))
            m.box("trim", a, y - 0.42, -f.len - 0.42, c, y + 0.42, -f.len - 0.28, POLISH, rot=(-34, 0, 0), name="shutter", share="shutter%d" % q)
    m.box("trim", -0.3, f.lo, -f.len - 0.7, 0.3, f.hi, -f.len + 0.2, SATIN, name="grille_bar")


# ---------------------------------------------------------------- headlights

@lamps
def lights_pod(m, f, q, x, y, w, h, z):
    """Two square lamps side by side in a chrome pod, out on an arm, with a bullet of amber on top."""
    housing(m, f, q, M.chrome, 0.2)
    k = f.size.W / 15
    a, c = sorted((q * (x - w * 1.06), q * (x + w * 1.10)))
    H = min(h * 0.72, w * 0.62)
    m.rod("trim", (q * x, y, z + 0.5), (q * x, y, z - 1.2 * k), 0.5 * k, M.chrome, "lamp_arm")
    m.box("trim", a, y - H, z - 1.5 * k, c, y + H, z - 0.5 * k, M.chrome, name="lamp_pod")
    m.box("trim", a + 0.25, y - H + 0.25, z - 0.5 * k, c - 0.25, y + H - 0.25, z + 0.1 * k, M.chrome, name="lamp_pod")
    mid = (a + c) / 2
    for e, g, core in ((a + 0.2, mid - 0.12, (255, 250, 225)), (mid + 0.12, c - 0.2, (255, 255, 255))):
        m.box("lights", e, y - H + 0.25, z - 1.62 * k, g, y + H - 0.25, z - 1.3 * k, M.lens((240, 245, 252), ribs=0.5, core=core), name="headlight")
    P.lathe(m, "lights", (mid, y + H + 0.45 * k, z - 0.9 * k), [(-0.9 * k, 0.12), (-0.4 * k, 0.42 * k), (0.8 * k, 0.2 * k)], 8, M.amber_plain, "turn_signal")
    m.box("trim", mid - 0.2, y + H - 0.05, z - 1.0 * k, mid + 0.2, y + H + 0.25 * k, z - 0.6 * k, M.chrome, name="lamp_pod")
    P.signal(m, q, mid - 0.4 * k, y + H + 0.1 * k, z - 1.7 * k, mid + 0.4 * k, y + H + 0.85 * k, z)


@lamps
def lights_swept(m, f, q, x, y, w, h, z):
    """One big clear cover running back round the corner, with a projector and a blade of light in it."""
    k = f.size.W / 15
    xi, xo = x - w, x + w
    side_ = f.size.W * 0.965
    zb = z + min(f.join * 0.62, 4.6 * k)
    dark = M.flat((24, 25, 29), 0.02, edged=False)
    face = lambda o: [(q * xi, f.lo + 0.3, z - o), (q * xo, f.lo + 0.1, z + 0.1 - o), (q * xo, f.hi + 0.1, z + 0.1 - o), (q * xi, f.hi - 0.5, z - o)]
    m.panel("trim", face(0.12), dark, out=(0, 0, -1), name="headlight_housing")
    xs = side_ + 0.35
    m.panel("trim", [(q * xo, f.lo + 0.1, z - 0.02), (q * xs, f.lo + h * 0.9, zb), (q * xs, f.hi + 0.25, zb), (q * xo, f.hi + 0.1, z - 0.02)], dark, out=(q, 0, -0.5), name="headlight_housing")
    r = min(w * 0.42, h * 0.62)
    P.tube(m, "trim", (q * (x - w * 0.35), y, z - 0.1), (q * (x - w * 0.35), y, z - 0.5), r + 0.22, M.chrome, 10, "projector", "projring")
    P.roundel(m, "lights", (q * (x - w * 0.35), y, z - 0.56), 2, -1, r, M.lens((228, 240, 255), core=(255, 255, 255)), "headlight")
    m.box("lights", *sorted((q * (x + w * 0.22), q * (xo - 0.15)))[:1], y - h * 0.4, z - 0.3, sorted((q * (x + w * 0.22), q * (xo - 0.15)))[1], y + h * 0.45, z, M.lens((240, 245, 252), ribs=0.5), name="headlight")
    m.rod("lights", (q * (xi + 0.2), f.lo + 0.5, z - 0.3), (q * (xo - 0.1), f.lo + 0.35, z - 0.2), 0.16, M.glow_white, "light_strip")
    m.rod("lights", (q * xo, f.lo + 0.4, z - 0.15), (q * (side_ + 0.42), f.lo + h * 0.95, zb), 0.17, M.glow_white, "light_strip")
    m.rod("lights", (q * xo, f.hi - 0.5, z - 0.15), (q * (side_ + 0.42), f.hi - 0.2, zb), 0.2, M.amber_plain, "turn_signal")
    m.rod("signal_r" if q > 0 else "signal_l", (q * xo, f.hi - 0.5, z - 0.2), (q * (side_ + 0.47), f.hi - 0.2, zb), 0.28, M.glow_amber, "signal")


@lamps
def lights_stacked(m, f, q, x, y, w, h, z):
    """One round lamp over another, with an amber one on top: a bus's face."""
    r = min(w * 0.62, h * 0.47)
    housing(m, f, q, M.black, 0.15)
    a, c = sorted((q * (x - w * 0.95), q * (x + w * 0.3)))
    cx = q * (x - w * 0.30)
    m.box("trim", a, f.lo + 0.05, z - 0.12, c, f.hi - 0.05, z + 0.2, STAINLESS, name="lamp_panel")
    for d in (-1, 1):
        bulb(m, cx, y + d * h * 0.5, z - 0.25, r, core=(255, 250, 225) if d < 0 else (255, 255, 255))
    ax, R = q * (x + w * 0.64), min(w * 0.30, h * 0.34)
    for d, mat, name in ((1, M.lens((247, 158, 28), rim=False), "turn_signal"), (-1, M.lens((236, 240, 246), rim=False), "marker_lamp")):
        P.tube(m, "trim", (ax, y + d * h * 0.42, z - 0.3), (ax, y + d * h * 0.42, z + 0.2), R + 0.16, M.black, 8, "lamp_body", "buslamp")
        P.roundel(m, "lights", (ax, y + d * h * 0.42, z - 0.35), 2, -1, R, mat, name)
    P.signal(m, q, ax - R * 0.7, y + h * 0.42 - R * 0.7, z - 0.4, ax + R * 0.7, y + h * 0.42 + R * 0.7, z)


# ---------------------------------------------------------------- bumpers

def drop(s):
    """How low a deep bumper hangs."""
    return s.sill * 0.42 + 0.3


def bumper_front_texas(m, f):
    """A slab of chrome from fender to fender, nearly down to the road, with a row of little amber lamps."""
    s, z = f.size, -f.len
    k = s.W / 15
    y0, y1, w = drop(s), f.lo - 0.35, s.W + 0.35
    zf = z - 1.7 * k
    m.box("trim", -w, y0, zf, w, y1, zf + 0.5, M.chrome, name="bumper", split=15)
    for q in (-1, 1):
        m.panel("trim", [(q * w, y0, zf), (q * w, y1, zf), (q * w, y1, z + 1.2 * k), (q * w, y0 + (y1 - y0) * 0.35, z + 1.2 * k)], M.chrome, out=(q, 0, 0), back=M.steel, name="bumper")
        m.box("trim", q * s.W * 0.5 - 0.5, s.sill + 0.7, zf + 0.4, q * s.W * 0.5 + 0.5, s.sill + 2.2, z + 0.5, M.iron, name="bumper_iron")
        for i in range(4):
            x = q * (s.W * 0.36 + i * s.W * 0.17)
            yy = y0 + (y1 - y0) * 0.24
            P.tube(m, "trim", (x, yy, zf - 0.12), (x, yy, zf + 0.1), 0.42 * k, M.chrome, 8, "marker_lamp", "bumperring")
            P.roundel(m, "lights", (x, yy, zf - 0.18), 2, -1, 0.3 * k, M.amber_plain, "marker_lamp")
        yy = y0 + (y1 - y0) * 0.66
        for x in (0.44, 0.62):
            m.box("lights", q * s.W * x - 0.95 * k, yy - 0.42 * k, zf - 0.14, q * s.W * x + 0.95 * k, yy + 0.42 * k, zf + 0.1, M.lens((250, 246, 226), ribs=0.5), name="fog_lamp")
    m.rod("trim", (-w, y1, zf + 0.25), (w, y1, zf + 0.25), 0.22, M.chrome, "bumper_lip")
    P.plate(m, 0, (y0 + y1) / 2, zf - 0.3)


def bumper_front_moose(m, f):
    """Bars as thick as your leg, right up over the grille, for whatever steps out in the night."""
    s, z = f.size, -f.len
    k = s.W / 15
    y0, y1 = s.sill * 0.72, f.lo - 0.5
    zf = z - 2.6 * k
    m.box("trim", -s.W * 0.92, y0, zf, s.W * 0.92, y1, zf + 1.6 * k, {"*": STAINLESS, "north": M.on(STAINLESS, M.dots((92, 95, 102), [(i / 16, 0.12) for i in range(1, 16)] + [(i / 16, 0.88) for i in range(1, 16)], 0.18))}, name="steel_bumper", split=15)
    tube = lambda a, b, r=0.55: m.rod("trim", a, b, r * k, POLISH, "moose_bar", square=False)
    top_, xi, xo = f.hi + 1.6 * k, s.W * 0.44, s.W * 0.90
    for q in (-1, 1):
        for x0, x1 in ((xi, xi * 0.94), (xi * 0.36, xi * 0.33)):
            tube((q * x0, y1 - 0.2, zf + 0.6 * k), (q * x1, top_, z - 1.5 * k))
        pts = [(xo, y1 - 0.2, zf + 0.8 * k), (xo, f.lo + (f.hi - f.lo) * 0.45, z - 1.7 * k), (xo * 0.84, f.hi + 0.3 * k, z - 1.5 * k), (xi * 0.94, top_, z - 1.5 * k)]
        for a, b in zip(pts, pts[1:]):
            tube((q * a[0], *a[1:]), (q * b[0], *b[1:]))
        m.rod("trim", (q * s.W * 0.5, s.sill + 1.4, z + 0.5), (q * s.W * 0.5, s.sill + 0.8, zf + 1.0), 0.6 * k, M.iron, "bumper_iron")
        m.box("lights", q * s.W * 0.66 - 1.1 * k, (y0 + y1) / 2 - 0.6 * k, zf - 0.14, q * s.W * 0.66 + 1.1 * k, (y0 + y1) / 2 + 0.6 * k, zf + 0.1, M.lens((250, 246, 226), ribs=0.5), name="fog_lamp")
    for t in (0.0, 0.5, 1.0):
        y = f.lo + 0.4 + (top_ - f.lo - 0.4) * t
        zz = zf + 0.6 * k + (z - 1.5 * k - zf - 0.6 * k) * (y - y1) / (top_ - y1)
        x = xi * (1 - 0.06 * (y - y1) / (top_ - y1))
        tube((-x, y, zz), (x, y, zz), 0.45)
    P.plate(m, 0, (y0 + y1) / 2, zf - 0.3)


def bumper_front_bus(m, f):
    """Deep black channel, with two eyes to tow it by."""
    s, z = f.size, -f.len
    k = s.W / 15
    y0, y1 = max(1.6, s.sill - 1.8 * k), f.lo - 0.4
    y1 = max(y1, y0 + 2.2)
    wrap(m, f, y0, y1, 1.2 * k, BLACKED, "trim", back=min(f.join, 3.4 * k))
    zf = z - 1.2 * k
    m.box("trim", -s.W * 0.78, y0 + 0.5, zf - 0.12, s.W * 0.78, y0 + 0.8, zf + 0.1, M.flat((236, 184, 36), 0.04, edged=False), name="bumper_stripe", split=15)
    for q in (-1, 1):
        m.ring("trim", (q * s.W * 0.52, (y0 + y1) / 2, zf - 0.5 * k), 0.35 * k, 0.8 * k, 0.3 * k, 8, M.iron, 0, "tow_eye", "toweye")
        m.box("trim", q * s.W * 0.5 - 0.5, y0 + 0.6, zf + 0.3, q * s.W * 0.5 + 0.5, y1 - 0.6, z + 0.5, M.iron, name="bumper_iron")
    P.plate(m, 0, (y0 + y1) / 2, zf - 0.25)


def bumper_rear_rig(m, r):
    """A chrome bar of red lamps, and a mud flap each side with a chrome weight along the bottom."""
    s, z = r.size, r.len
    k = s.W / 15
    y0, y1 = s.sill + 0.6, s.sill + 0.6 + 2.8 * k
    w = s.W - 0.4
    m.box("trim", -w, y0, z + 0.3, w, y1, z + 1.3, M.chrome, name="light_bar", split=15)
    for q in (-1, 1):
        for i in range(4):
            x = q * (s.W * 0.30 + i * s.W * 0.19)
            P.tube(m, "trim", (x, (y0 + y1) / 2, z + 1.25), (x, (y0 + y1) / 2, z + 1.45), 1.02 * k, M.chrome, 10, "lamp_ring", "barlamp")
            P.roundel(m, "lights", (x, (y0 + y1) / 2, z + 1.52), 2, 1, 0.82 * k, M.lens((214, 26, 26), core=(255, 120, 100)), "taillight")
        a, c = span(q, s.W - 6.4 * k, w)
        yb = max(0.9, y0 - (6.6 if s.heavy else 2.6))
        zf = z - 1.7 if s.id == "h" else z + 0.5  # (ahead of the lamps, on a truck that's all frame there)
        m.box("trim", a, yb, zf, c, y0 + 0.4, zf + 0.25, M.on(M.rubber, M.letters("LONG HAUL" if s.heavy else "", (214, 217, 222))) if s.heavy else M.rubber, name="mud_flap")
        m.box("trim", a, yb - 0.1, zf - 0.08, c, yb + 0.7 * k, zf + 0.35, M.chrome, name="flap_weight")
        m.rod("trim", (q * (s.W - 3.4 * k), y0 + 0.4, zf + 0.1), (q * (s.W - 3.4 * k), y0 + 0.4, z + 0.5), 0.4 * k, M.steel, "flap_hanger")
        m.box("trim", q * s.W * 0.4 - 0.5, y0 + 0.4, z - 0.8, q * s.W * 0.4 + 0.5, y1 - 0.4, z + 0.4, M.iron, name="bumper_iron")
    P.plate(m, 1, (y0 + y1) / 2 - 0.05, z + 1.55)


def bumper_rear_bus(m, r):
    """Black channel to match the one in front, with a step let into it."""
    s, z = r.size, r.len
    k = s.W / 15
    y0, y1 = max(1.6, s.sill - 1.8 * k), s.sill + 2.6 * k
    rear_wrap(m, r, y0, y1, 1.2 * k, BLACKED, "trim", L=3.4 * k)
    zf = z + 1.2 * k
    m.box("trim", -s.W * 0.80, y0 + 0.5, zf - 0.1, s.W * 0.80, y0 + 0.8, zf + 0.12, M.flat((236, 184, 36), 0.04, edged=False), name="bumper_stripe", split=15)
    m.box("trim", -s.W * 0.80, y1 - 0.05, z, s.W * 0.80, y1 + 0.06, zf - 0.1, {"*": M.black, "up": M.tread_plate((110, 113, 119))}, name="bumper_step", split=15)
    for q in (-1, 1):
        a, c = span(q, s.W * 0.62, s.W * 0.80)
        m.box("lights", a, (y0 + y1) / 2 - 0.1, zf - 0.1, c, (y0 + y1) / 2 + 0.7 * k, zf + 0.15, M.red, name="reflector")
        m.box("trim", q * s.W * 0.5 - 0.5, y0 + 0.6, z - 0.6, q * s.W * 0.5 + 0.5, y1 - 0.6, zf - 0.3, M.iron, name="bumper_iron")
    P.plate(m, 1, (y0 + y1) / 2 + 0.2, zf + 0.25)


# ---------------------------------------------------------------- hoods

def hood_butterfly(m, f):
    """Two halves on a long chrome hinge, louvred down each side, with a handle to lift each."""
    a, c, e = lid(m, f)
    n = max(2, math.ceil((c - a) / 14))
    for i in range(n):
        p, q = a + (c - a) * i / n, a + (c - a) * (i + 1) / n
        m.rod("trim", (0, hood_y(f, p) + 0.08, p), (0, hood_y(f, q) + 0.08, q), (0.34, 0.26), M.on(M.chrome, M.slats((230, 232, 238), (120, 124, 132), 1.0, 0.25, vertical=True)), "hood_hinge")
    k = f.size.W / 15
    count = max(3, int((c - a - 2.0) / (1.5 * k)))
    for q in (-1, 1):
        for i in range(count):
            z = a + 1.2 + i * (c - a - 2.4) / max(1, count - 1)
            x = q * e * 0.70
            m.box("body", x - e * 0.18, hood_y(f, z, x) - 0.25, z - 0.36 * k, x + e * 0.18, hood_y(f, z, x) + 0.26, z + 0.26 * k, {"*": M.paint_edged, "south": M.void}, rot=(9, 0, 0), name="louvre", share="louvre")
        z = (a + c) / 2
        m.rod("trim", (q * e * 0.36, hood_y(f, z - 1.4, 0) + 0.32, z - 1.4 * k), (q * e * 0.36, hood_y(f, z + 1.4, 0) + 0.32, z + 1.4 * k), 0.17, M.chrome, "hood_handle")


def hood_cleaners(m, f):
    """Smooth, with a chrome air cleaner as big as a dustbin on each side of it."""
    s = f.size
    a, c, e = lid(m, f)
    top_seams(m, [], faint=[[(q * e * 0.62, -0.8), (q * e * 0.55, a + 0.2)] for q in (-1, 1)])
    k = s.W / 15
    r = 2.05 * k
    z = max(-3.4 * k, a + r + 0.3)
    for q in (-1, 1):
        x, y0, y1 = q * (s.W + r * 0.55), s.belt - 6.4 * k, s.belt + 1.4 * k
        P.tube(m, "trim", (x, y0, z), (x, y1, z), r, M.chrome, 14, "air_cleaner", None)
        for y, rr in ((y0 + 0.3 * k, 1.05), (y1 - 1.7 * k, 1.05), (y1 - 0.2 * k, 1.08)):
            m.ring("trim", (x, y, z), r - 0.1, r * rr, 0.22 * k, 14, STAINLESS, 1, "cleaner_band", "band%s" % rr)
        m.ring("trim", (x, y1 - 0.95 * k, z), r * 0.8, r * 1.015, 0.5 * k, 14, M.dots((26, 27, 30), [(i / 5, j / 3) for i in range(1, 5) for j in (1, 2)], 0.2), 1, "cleaner_screen", "screen")
        P.tube(m, "trim", (x, y0 - 0.8 * k, z), (x, y0, z), r * 0.55, BLACKED, 8, "cleaner_drain", "drain")
        m.rod("trim", (x, y0 + 2.6 * k, z), (q * (s.W - 1.4), y0 + 2.6 * k, z), 0.7 * k, BLACKED, "intake_duct")
        for y in (y0 + 0.8 * k, y1 - 2.4 * k):
            m.rod("trim", (x, y, z), (q * (s.W - 0.6), y, z), (0.3, 0.7 * k), M.chrome, "cleaner_bracket")


# ---------------------------------------------------------------- fenders

def sweep(m, z, R, y, W, zf, zb, yf, yb):
    """A long fender: over the wheel, then running on down to its front and its back ends, where it dies away into the side."""
    r0 = R + 0.7
    arcs = [math.radians(t) for t in np.linspace(-66, 60, 9)]
    pts = [(z + r0 * math.sin(t), y + r0 * math.cos(t)) for t in arcs]
    pts = [(zf, yf)] + [p for p in pts if zf + 0.4 < p[0] < zb - 0.4] + [(zb, yb)]
    xi = W - 0.7
    line = [(zz, yy, W + (0.25 if i in (0, len(pts) - 1) else 2.3), 0.15 if i in (0, len(pts) - 1) else 0.75) for i, (zz, yy) in enumerate(pts)]
    for q in (-1, 1):
        for (za, ya, xa, la), (zb_, yb_, xb, lb) in zip(line, line[1:]):
            n = (0, zb_ - za, ya - yb_)
            ea, eb = min(0.9, (xa - W) * 0.4), min(0.9, (xb - W) * 0.4)
            m.surface("body", [(q * xi, ya + la, za), (q * xi, yb_ + lb, zb_), (q * (xb - eb), yb_ + lb * 0.8, zb_), (q * (xa - ea), ya + la * 0.8, za)], M.paint, out=n, name="sweep_fender", tol=0.3)
            m.surface("body", [(q * (xa - ea), ya + la * 0.8, za), (q * (xb - eb), yb_ + lb * 0.8, zb_), (q * xb, yb_, zb_), (q * xa, ya, za)], M.paint, out=(q, n[1] * 0.4, n[2] * 0.4), name="sweep_fender", tol=0.3)
            m.surface("body", [(q * xa, ya, za), (q * xb, yb_, zb_), (q * (xb + 0.1), yb_ - 1.0, zb_), (q * (xa + 0.1), ya - 1.0, za)], M.paint, out=(q, 0, 0), back=M.black, name="sweep_fender", tol=0.3)
            m.rod("trim", (q * (xa + 0.1), ya - 1.0, za), (q * (xb + 0.1), yb_ - 1.0, zb_), 0.18, M.chrome, "fender_trim")
            m.surface("trim", [(q * xi, ya + la - 0.2, za), (q * xi, yb_ + lb - 0.2, zb_), (q * xb, yb_ - 0.2, zb_), (q * xa, ya - 0.2, za)], M.black, out=(0, -n[1], -n[2]), name="fender_under", tol=0.3)


def fenders_sweep(m, f):
    """Swept from the bumper up over the wheel and away down to the step, edged in chrome."""
    s = f.size
    side(m, f)
    seams(m, f)
    y, R = wheel_y(f), f.R
    zf = max(-f.len + 0.4, -f.axle - R - 3.4)
    zb = min(-0.4, -f.axle + R + 6.0)
    sweep(m, -f.axle, R, y, s.W, zf, zb, y + R * 0.18, s.sill + 0.6 if zb > -f.axle + R else y + R * 0.4)


def rear_sweep(m, r):
    """Half a turn of polished steel over the wheels behind."""
    s = r.size
    y, z, R = s.r, r.axle, r.R + 0.35
    if r.single:
        from custom_front import hugger
        return hugger(m, r, M.chrome, "trim")
    for q in (-1, 1):
        for i in range(10):
            t0, t1 = (math.radians(-80 + 160 * (i + j) / 10) for j in (0, 1))
            at = lambda t, x, rr: (q * x, y + rr * math.cos(t), z + rr * math.sin(t))
            way = (0, math.cos((t0 + t1) / 2), math.sin((t0 + t1) / 2))
            m.panel("trim", [at(t0, s.W - 1.2, R), at(t1, s.W - 1.2, R), at(t1, s.W + 1.1, R), at(t0, s.W + 1.1, R)], M.chrome, out=way, back=M.steel, name="half_fender")
            m.panel("trim", [at(t0, s.W + 1.1, R), at(t1, s.W + 1.1, R), at(t1, s.W + 1.25, R - 0.7), at(t0, s.W + 1.25, R - 0.7)], M.chrome, out=(q, 0, 0), back=M.steel, name="half_fender")


# ---------------------------------------------------------------- windshields

def windshield_bowtie(m, c):
    """Two flat panes under a deep polished visor, that dips at each side and comes to a point in the middle."""
    h = glazed(band=0.0)(m, c)
    s = c.size
    k = s.W / 15
    a, b = h.cowl, h.head
    m.rod("trim", (0, a[1], a[0] - 0.1), (0, b[1], b[0] - 0.1), (0.3, 0.35), M.chrome, "center_bar")
    y, z, w = c.head[1] + 0.35, c.head[0] + 0.3, h.xr + 0.1
    H = s.eave - s.belt
    out, low_ = 2.6 * k, H * 0.34
    foot = [(0.0, 0.62), (0.30, 0.66), (0.72, 1.0), (1.0, 0.86)]
    for q in (-1, 1):
        for (t0, d0), (t1, d1) in zip(foot, foot[1:]):
            quad = [(q * w * t0, y, z), (q * w * t1, y, z), (q * w * t1, y - low_ * d1, z - out * (1 - 0.18 * t1)), (q * w * t0, y - low_ * d0, z - out * (1 - 0.18 * t0))]
            m.surface("trim", quad, M.chrome, out=(0, 0.6, -1), back=M.black, name="visor", tol=0.3)
            m.rod("trim", quad[2], quad[3], 0.17, M.chrome, "visor_edge")
        m.panel("trim", [(q * w, y, z), (q * w, y - low_ * 0.86, z - out * 0.82), (q * w, y - low_ * 0.86, z + 0.3), (q * w, y - 0.3, z + 0.3)], M.chrome, out=(q, 0, 0), back=M.black, name="visor")
        for t in (0.24, 0.62):
            x = q * w * t
            bullet(m, x, y - low_ * 0.42, z - out * 0.52 - 0.35, 0.36 * k, "lights", base="trim", L=1.1 * k)
    m.rod("trim", (-w, y, z), (w, y, z), 0.24, M.chrome, "visor_edge")


def windshield_panorama(m, c):
    """One sheet of glass with a black band printed round it, and two long wipers that park upright."""
    scuttle(m, c)
    s = c.size
    black = M.flat((20, 21, 24), 0.02, edged=False)
    h = posts(m, c, bone="trim", mat=black, w=0.7)
    h.across(h.cowl, h.head, "trim", M.glass((110, 134, 152), 78, band=1.2), inset=0.5, out=0.02, name="windshield")
    a, b = np.array([0, h.cowl[1], h.cowl[0]]), np.array([0, h.head[1], h.head[0]])
    t = 0.10
    p = (h.cowl[0] + (h.head[0] - h.cowl[0]) * t, h.cowl[1] + (h.head[1] - h.cowl[1]) * t)
    h.across(h.cowl, p, "trim", black, inset=0.4, out=0.08, name="windshield_band")
    t = 0.92
    p = (h.cowl[0] + (h.head[0] - h.cowl[0]) * t, h.cowl[1] + (h.head[1] - h.cowl[1]) * t)
    h.across(p, h.head, "trim", black, inset=0.4, out=0.08, name="windshield_band")
    d = (b - a) / np.linalg.norm(b - a)
    n = np.array([0, d[2], -d[1]])
    n = n if n[2] < 0 else -n
    H = np.linalg.norm(b - a)
    for q in (-1, 1):
        x = q * h.xb * 0.22
        p, e = a + d * 0.3 + n * 0.3, a + d * H * 0.66 + n * 0.3
        m.rod("trim", p + [x, 0, 0], e + [x + q * 0.3, 0, 0], 0.13, M.black, "wiper")
        m.rod("trim", a + d * H * 0.18 + n * 0.22 + [x + q * 0.7, 0, 0], a + d * H * 0.74 + n * 0.22 + [x + q * 0.7, 0, 0], (0.12, 0.2), M.rubber, "wiper_blade")
        m.rod("trim", a + d * H * 0.46 + n * 0.26 + [x, 0, 0], a + d * H * 0.46 + n * 0.26 + [x + q * 0.7, 0, 0], 0.12, M.black, "wiper")
        m.box("trim", x - 0.35, p[1] - 0.5, p[2] - 0.35, x + 0.35, p[1] + 0.3, p[2] + 0.35, M.black, name="wiper")
    m.box("trim", -2.0, c.head[1] - 2.2, c.head[0] + 0.5, 2.0, c.head[1] - 0.8, c.head[0] + 0.9, {"*": M.black, "south": P.looking}, name="rearview_mirror")


# ---------------------------------------------------------------- doors

def door_rig(m, d):
    """Flat and square, with a peep window low down to see the curb by, a vent window, and a grab bar as tall as the glass."""
    s = d.size
    door_skin(m, d)
    edges(m, d, [[(d.z0, s.mid + 0.4), (d.z1, s.mid + 0.4)]])
    full(m, d, M.leather((92, 40, 38), seam=1.5), bars=(d.z0 + (d.z1 - d.z0) * 0.42,) if d.front else ())
    b = Side(m, d)
    k = s.W / 15
    y0, y1 = s.sill + 2.0, s.sill + 2.0 + 1.8 * k
    b.patch("trim", d.z0 + 0.5, d.z1 - 0.5, y0, y1, quilt(1.25), 0.14, sides=(-1,), name="kick_plate", step=13)
    if d.front and not d.arches:
        za = d.z0 + 1.2
        zb = min(d.z1 - 3.4, za + 4.0 * k)
        yp = y1 + 0.7
        h_ = min(3.0 * k, s.belt - 2.6 - yp)
        if h_ > 1.2:
            b.patch("trim", za - 0.25, zb + 0.25, yp - 0.25, yp + h_ + 0.25, M.chrome, 0.10, sides=(-1,), name="peep_window")
            b.patch("trim", za, zb, yp, yp + h_, M.glass((70, 88, 102), 214), 0.18, sides=(-1,), name="peep_window")
    if d.front:  # the bar, behind the door
        z = d.z1 - 0.4
        m.rod("trim", (-s.W - 0.85, s.belt - 3.4 * k, z), (-s.xb - 1.1, s.belt + (s.eave - s.belt) * 0.55, z), 0.26, M.chrome, "grab_bar", square=False)
        for y, x in ((s.belt - 3.2 * k, -s.W), (s.belt + (s.eave - s.belt) * 0.53, -s.xb)):
            m.rod("trim", (x + 0.5, y, z), (x - 0.95, y, z), 0.24, M.chrome, "grab_bar")
    handle(m, d, M.chrome, s.belt - 2.2, 2.2)


def hinge_line(d):
    """Where a folding door folds."""
    return (d.z0 + d.z1) / 2


LEAVES = {"body": "leaf_paint", "trim": "leaf_trim", "up_paint": "up_leaf_paint", "up_trim": "up_leaf_trim"}


def door_leaf(m, d, first):
    """One of them, or a whole door of the same sort."""
    s = d.size
    door_skin(m, d)
    h, _ = upper(m, d, frame=BLACKED, frame_bone="up_trim", wide=0.6)
    edges(m, d, [])
    b = Side(m, d)
    if not d.arches and d.z1 - d.z0 > 3:  # glass right down to the step
        a, e = d.z0 + 0.7, d.z1 - 0.7
        b.patch("trim", a, e, s.sill + 2.4, s.belt - 1.3, BLACKED, 0.08, sides=(-1,), name="door_glass_frame")
        b.patch("trim", a + 0.35, e - 0.35, s.sill + 2.8, s.belt - 1.6, M.glass((96, 118, 134), 206), 0.16, sides=(-1,), name="door_glass")
    x = -s.W + 1.9
    m.box("trim", x - 0.4, s.floor + 0.6, d.z0 + 0.4, x, s.belt - 0.1, d.z1 - 0.4, SEAL, name="door_card")
    z = d.z1 - 1.0 if first else d.z0 + 1.0
    m.rod("trim", (x + 0.5, s.floor + 3.0, z), (x + 0.5, s.belt - 1.0, z), 0.2, YELLOW, "door_rail", square=False)


def door_school(m, d):
    """In front, two leaves that are nearly all glass, the back one hinged on the other; behind, tin sides with black rails along them,
    and windows that drop halfway."""
    s = d.size
    c = d.cabin
    if d.front:
        z = hinge_line(d)
        if pillar(c, s.eave) + 2.4 > z:  # under a windshield that leans back as far as that there's only room for one
            return door_leaf(m, d, True)
        door_leaf(m, D.Door(d.id, c, d.z0, z, True), True)
        n = len(m.cubes)
        door_leaf(m, D.Door(d.id, c, z, d.z1, False), False)
        for face in m.cubes[n:]:
            face.bone = m.bone(LEAVES[face.bone.name])
        return
    door_skin(m, d)
    full(m, d, CREAM, frame=M.paint, wide=0.9)
    b = Side(m, d)
    n = max(1, round((d.z1 - d.z0) / 11.2))
    H = s.eave - s.belt
    h = house(m, c)
    for i in range(n):  # the sash across each window, and its latches
        a, e = d.z0 + (d.z1 - d.z0) * i / n + 0.7, d.z0 + (d.z1 - d.z0) * (i + 1) / n - 0.7
        m.rod("up_trim", h.at(a, s.belt + H * 0.55, 0.06, -1), h.at(e, s.belt + H * 0.55, 0.06, -1), (0.36, 0.3), M.black, "window_sash")
    cuts = dict(cut=b.cut) if d.arches else {}
    for y in (s.belt - 2.0, s.mid + 0.2, s.sill + 2.6):
        for t in (0.0, 0.42):
            b.patch("trim", d.z0 + 0.3, d.z1 - 0.3, y - 0.32 + t, y - 0.1 + t, M.black, 0.42, sides=(-1,), step=13, name="rub_rail")
        b.patch("trim", d.z0 + 0.3, d.z1 - 0.3, y - 0.4, y + 0.6, M.black, 0.24, sides=(-1,), step=13, name="rub_rail")
    k = max(2, round((d.z1 - d.z0) / 5.6))
    for i in range(k + 1):  # rows of rivets up it
        z = d.z0 + 0.6 + (d.z1 - d.z0 - 1.2) * i / k
        for y in (s.sill + 1.9, s.mid + 1.6, s.belt - 0.9):
            if not any(math.hypot(z - at, y - yy) < R + 0.3 for yy, at, R in d.arches):
                m.box("trim", -b.x(z, y) - 0.12, y - 0.16, z - 0.16, -b.x(z, y) + 0.1, y + 0.16, z + 0.16, M.steel, name="rivet", share="rivet")


def door_coach(m, d):
    """In front, one tall pane in one piece; behind, dark glass from end to end, over doors for everyone's bags."""
    s = d.size
    c = d.cabin
    dark = M.glass((40, 52, 62), 168)
    black = M.flat((22, 23, 26), 0.02, edged=False)
    door_skin(m, d)
    upper(m, d, frame=black, frame_bone="up_trim", glass=dark, wide=0.4, fixed=())
    b = Side(m, d)
    k = s.W / 15
    if d.front:
        edges(m, d)
        if not d.arches:
            b.patch("trim", d.z0 + 0.8, d.z1 - 0.8, s.sill + 2.6, s.belt - 0.9, black, 0.08, sides=(-1,), name="door_glass_frame")
            b.patch("trim", d.z0 + 1.2, d.z1 - 1.2, s.sill + 3.0, s.belt - 1.2, M.glass((64, 82, 96), 210), 0.15, sides=(-1,), name="door_glass")
        card(m, d, M.leather((70, 74, 84)))
        m.rod("trim", (-s.W - 0.5, s.mid - 1.0, d.z1 - 1.0), (-s.W - 0.5, s.belt - 1.0, d.z1 - 1.0), 0.2, M.chrome, "handle", square=False)
        return
    h = house(m, c)
    n = max(1, round((d.z1 - d.z0) / 14.0))
    for i in range(1, n):
        z = d.z0 + (d.z1 - d.z0) * i / n
        m.rod("up_trim", h.at(z, s.belt + 0.9, 0.0, -1), h.at(z, s.eave - 0.6, 0.0, -1), (0.16, 0.2), black, "window_joint")
    y1 = s.mid + 1.4
    seams_ = []
    for i in range(n):  # the baggage doors, clear of any wheel
        a, e = d.z0 + (d.z1 - d.z0) * i / n + 0.3, d.z0 + (d.z1 - d.z0) * (i + 1) / n - 0.3
        if any(at - R - 0.4 < e and at + R + 0.4 > a for _, at, R in d.arches):
            continue
        seams_.append([(a, y1), (a, s.sill + 1.8), (e, s.sill + 1.8), (e, y1), (a, y1)])
        m.box("trim", -s.W - 0.25, y1 - 1.2, (a + e) / 2 - 1.0, -s.W + 0.2, y1 - 0.7, (a + e) / 2 + 1.0, M.chrome, name="bay_latch")
    sh = M.Shade("zy", -70, 0, 70, 60, facing=0.45)
    for pts in seams_:
        sh.seam(pts)
    sh.seam([(d.z0 + 0.1, s.belt), (d.z0 + 0.1, s.sill + 1.8)])
    m.decor.append(sh)
    b.patch("trim", d.z0 + 0.3, d.z1 - 0.3, y1 + 0.3, y1 + 0.8, M.chrome, 0.2, sides=(-1,), step=13, name="coach_strip")
    b.patch("trim", d.z0 + 0.3, d.z1 - 0.3, s.belt - 1.0, s.belt - 0.6, M.chrome, 0.2, sides=(-1,), step=13, name="coach_strip")
    card(m, d, M.leather((70, 74, 84)))


# ---------------------------------------------------------------- side steps

def skirts_rig(m, c):
    """Tread plate to climb up by, one step under another, with a lamp over each."""
    s = c.size
    k = s.W / 15
    L = c.len
    a, b = 1.6, L - 3.0
    if s.heavy:
        ys = [s.sill - 0.6, s.sill - 5.0] if s.id == "h" else [s.sill - 0.4]
    else:
        ys = [s.sill + 0.3]
    for q in (-1, 1):
        for i, y in enumerate(ys):
            d = (2.4 if s.heavy else 2.8) * k
            x0, x1 = sorted((q * (s.W - 1.6), q * (s.W - 1.6 + d)))
            m.box("trim", x0, y - 0.5 * k, a, x1, y, b, {"*": M.chrome, "up": M.tread_plate((196, 199, 205))}, name="cab_step", split=13)
            if i:
                for z in (a + 0.5, (a + b) / 2, b - 0.5):
                    m.box("trim", q * (s.W - 1.2) - 0.25, y - 0.2, z - 0.3, q * (s.W - 1.2) + 0.25, ys[0], z + 0.3, M.chrome, name="step_hanger")
                m.box("trim", *sorted((q * (s.W - 1.7), q * (s.W - 1.5)))[:1], y, a + 0.2, sorted((q * (s.W - 1.7), q * (s.W - 1.5)))[1], ys[0] - 0.4, b - 0.2, quilt(1.25), name="step_panel", split=13)
            for z in ((a + b) / 2 - (b - a) * 0.3, (a + b) / 2 + (b - a) * 0.3):
                m.box("lights", q * (s.W - 1.6 + d) - 0.12, y - 0.4 * k, z - 0.5, q * (s.W - 1.6 + d) + 0.12, y - 0.08, z + 0.5, M.amber_plain, name="marker_lamp")


# ---------------------------------------------------------------- mirrors; zero is where they meet the door, on the left

def mirror_west_coast(m):
    """As tall as the window, in bright steel, on arms braced top and bottom; with a round one under it for what's right beside you."""
    for y, x in ((-2.6, -3.6), (7.6, -3.6)):
        m.rod("trim", (0.5, y * 0.55 + 1.0, 0.6), (x, y, -0.4), 0.2, M.chrome, "mirror_arm", square=False)
        m.rod("trim", (0.5, y * 0.55 + 1.0, 2.6), (x, y, -0.2), 0.16, M.chrome, "mirror_arm", square=False)
    m.rod("trim", (-3.6, -2.7, -0.3), (-3.6, 7.7, -0.3), 0.2, M.chrome, "mirror_arm", square=False)
    m.box("trim", -5.2, 0.2, -0.95, -2.4, 6.8, 0.05, {"*": M.chrome, "north": POLISH}, name="mirror")
    m.box("trim", -5.0, 0.45, 0.0, -2.6, 6.55, 0.12, {"*": M.black, "south": P.looking}, name="mirror_glass")
    P.lathe(m, "trim", (-3.8, -1.4, -0.1), [(-0.9, 0.5), (-0.1, 1.25)], 10, M.chrome, "spot_mirror")
    P.roundel(m, "trim", (-3.8, -1.4, -0.02), 2, 1, 1.15, P.looking, "spot_mirror")
    m.box("lights", -5.35, 3.0, -0.75, -5.1, 4.2, -0.25, M.amber_plain, name="mirror_signal")
    P.signal(m, -1, -5.35, 3.0, -0.75, -5.1, 4.2, -0.25)


def mirror_bus(m):
    """Ears: long black arms reaching out ahead, with a mirror hanging from the end of each."""
    pts = [(0.4, 6.0, 0.4), (-1.6, 8.6, -2.2), (-3.0, 8.8, -5.4), (-3.2, 7.4, -7.0)]
    for a, b in zip(pts, pts[1:]):
        m.rod("trim", a, b, 0.42, BLACKED, "mirror_arm", square=False)
    m.box("trim", 0.0, 5.0, 0.0, 0.7, 7.0, 0.9, BLACKED, name="mirror_foot")
    m.box("trim", -4.6, 1.8, -7.6, -1.9, 7.6, -6.4, BLACKED, name="mirror")
    m.box("trim", -4.35, 3.6, -6.45, -2.15, 7.3, -6.3, {"*": M.black, "south": P.looking}, name="mirror_glass")
    m.box("trim", -4.35, 2.1, -6.45, -2.15, 3.35, -6.3, {"*": M.black, "south": P.looking}, name="mirror_glass")
    m.box("lights", -4.75, 4.0, -7.3, -4.5, 5.4, -6.8, M.amber_plain, name="mirror_signal")
    P.signal(m, -1, -4.75, 4.0, -7.3, -4.5, 5.4, -6.8)


# ---------------------------------------------------------------- on the roof; zero is the middle of it

def roofext_deflector(m, s):
    """A curved shield that lifts the wind up over whatever's towed."""
    w, k = s.xr - 1.0, s.W / 15
    pts = [(-5.6 * k, 0.1), (-4.2 * k, 2.6 * k), (-1.8 * k, 5.4 * k), (1.4 * k, 7.6 * k), (4.6 * k, 8.8 * k)]
    for (z0, y0), (z1, y1) in zip(pts, pts[1:]):
        t0, t1 = 0.86 + 0.14 * y0 / pts[-1][1], 0.86 + 0.14 * y1 / pts[-1][1]
        m.surface("up_paint", [(-w * t0, y0, z0), (w * t0, y0, z0), (w * t1, y1, z1), (-w * t1, y1, z1)], M.paint, out=(0, 0.6, -1), back=M.black, name="deflector", tol=0.4)
        for q in (-1, 1):
            f0, f1 = max(0.0, y0 - 2.6 * k), max(0.0, y1 - 2.6 * k)
            m.panel("up_paint", [(q * w * t0, y0, z0), (q * w * t1, y1, z1), (q * w * t1, f1, z1 + 0.5 * k), (q * w * t0, f0, z0 + (0.5 * k if y0 > 1 else 0.0))], M.paint, out=(q, 0, 0), back=M.black, name="deflector")
            m.rod("up_trim", (q * w * t0, y0, z0), (q * w * t1, y1, z1), 0.2, M.chrome, "deflector_edge")
    m.rod("up_trim", (-w, pts[-1][1], pts[-1][0]), (w, pts[-1][1], pts[-1][0]), 0.22, M.chrome, "deflector_edge")
    for q in (-1, 1):
        for a, b in (((q * w * 0.7, 0, 4.2 * k), (q * w * 0.8, pts[-1][1] - 0.6, pts[-1][0] - 0.2)), ((q * w * 0.7, 0, 0.6 * k), (q * w * 0.8, pts[-1][1] - 0.6, pts[-1][0] - 0.2)), ((q * w * 0.6, 0, 1.6 * k), (q * w * 0.6, pts[2][1], pts[2][0] + 0.2))):
            m.rod("up_trim", a, b, 0.22, M.steel, "deflector_stay")
    for t in (-0.6, -0.2, 0.2, 0.6):
        m.box("up_lights", w * t - 0.4 * k, 4.0 * k - 0.3, -3.35 * k, w * t + 0.4 * k, 4.0 * k + 0.3, -2.7 * k, M.amber_plain, rot=(-40, 0, 0), name="marker_lamp", share="deflamp")


def roofext_ac(m, s):
    """Cold air, from a box with a fan in it."""
    k = min(1.0, s.W / 15)
    w, L, h = 5.6 * k, 5.2 * k, 2.7 * k
    pts = [(w, 0.0), (w, h * 0.55), (w - 1.1 * k, h), (0, h)]
    zs = [(-L, 0.0), (-L + 1.6 * k, 1.0), (L - 0.9 * k, 1.0), (L, 0.5)]
    m.loft("up_trim", [(z, [(x, y * (0.45 + 0.55 * t)) for x, y in pts]) for z, t in zs], M.flat((226, 227, 230), 0.04), name="roof_ac", tol=0.3)
    for z, t, d in ((-L, 0.45, -1), (L, 0.725, 1)):
        m.panel("up_trim", [(-w, 0, z), (w, 0, z), (w, h * 0.55 * t, z), (w - 1.1 * k, h * t, z), (-w + 1.1 * k, h * t, z), (-w, h * 0.55 * t, z)], M.slats((206, 207, 211), (44, 45, 50), 0.75, 0.3) if d > 0 else M.flat((226, 227, 230), 0.04), out=(0, 0, d), name="roof_ac")

    def fan(F, rgba):
        rr, th = np.hypot(F.x, F.z - 0.6 * k), np.arctan2(F.z - 0.6 * k, F.x)
        rgba[..., :3] = np.where(((th * 3 / math.pi + rr * 0.35) % 1.0 < 0.45) & (rr > 0.7 * k), 128, 62)[..., None]
        rgba[(np.abs(rr % (0.8 * k) - 0.4 * k) < 0.12) | (rr < 0.6 * k), :3] = (196, 198, 204)
    m.ring("up_trim", (0, h, 0.6 * k), 2.5 * k, 2.9 * k, 0.22, 12, M.flat((206, 207, 211), 0.04), 1, "fan_guard", "fanguard")
    P.roundel(m, "up_trim", (0, h + 0.12, 0.6 * k), 1, 1, 2.6 * k, fan, "fan")
    m.box("up_trim", -w - 0.3, -0.25, -L + 0.8, w + 0.3, 0.15, L - 0.2, M.rubber, name="roof_ac_gasket", split=15)


def trumpet(m, x, y, z0, z1, r, mat, bone="up_trim"):
    """A long horn, its bell to the front."""
    L = z1 - z0
    P.lathe(m, bone, (x, y, z0), [(0.0, r), (L * 0.10, r * 0.62), (L * 0.32, r * 0.34), (L, r * 0.26)], 10, mat, "trumpet")
    P.roundel(m, bone, (x, y, z0 + 0.25), 2, -1, r * 0.86, M.void, "trumpet")
    m.ring(bone, (x, y, z0 + 0.1), r * 0.88, r * 1.05, 0.12, 10, mat, 2, "trumpet", "bellrim%s" % r)
    P.tube(m, bone, (x, y, z1 - 0.1), (x, y, z1 + 0.7), r * 0.5, mat, 8, "trumpet", "driver%s" % r)


def roofext_trumpets(m, s):
    """Two long chrome trumpets and a beacon between them, off a truck that crossed the continent every week."""
    k = min(1.05, s.W / 15)
    for q in (-1, 1):
        L = 11.6 if q < 0 else 9.2
        y = 1.7 * k
        trumpet(m, q * 5.0 * k, y, -5.4 * k, (-5.4 + L) * k, 1.35 * k, M.chrome)
        for z in (-3.0, (-5.4 + L) - 1.6):
            m.box("up_trim", q * 5.0 * k - 0.45, 0, z * k - 0.4, q * 5.0 * k + 0.45, y - 0.2, z * k + 0.4, M.chrome, name="horn_foot", share="hornfoot")
    P.tube(m, "up_trim", (0, 0, -1.0), (0, 0.6 * k, -1.0), 1.5 * k, M.chrome, 10, "beacon", "beaconfoot")
    P.tube(m, "up_lights", (0, 0.6 * k, -1.0), (0, 2.2 * k, -1.0), 1.15 * k, M.lens((247, 158, 28), ribs=0.5, rim=False), 10, "beacon", "beaconlens")
    P.roundel(m, "up_lights", (0, 2.22 * k, -1.0), 1, 1, 1.15 * k, M.amber_plain, "beacon")
    m.rod("up_trim", (-5.0 * k, 0.5, 5.8 * k), (5.0 * k, 0.5, 3.4 * k), 0.16, M.flat((196, 120, 60), 0.04), "air_line")


def roofext_train_horns(m, s):
    """Five trumpets off a locomotive, bolted to a frame with their own tank of air."""
    k = min(1.05, s.W / 15)
    red = M.flat((186, 34, 34), 0.05)
    for x, y, L, r in ((-6.0, 1.6, 7.0, 1.35), (-3.0, 1.5, 5.6, 1.2), (0.0, 1.7, 7.8, 1.5), (3.0, 1.5, 4.8, 1.1), (6.0, 1.6, 6.2, 1.3)):
        trumpet(m, x * k, y * k, -4.4 * k, (-4.4 + L) * k, r * k, red)
    for z in (-2.4, 0.4):
        m.box("up_trim", -7.4 * k, 0.0, z * k - 0.4, 7.4 * k, 0.9 * k, z * k + 0.4, M.iron, name="horn_frame", split=15)
    P.tube(m, "up_trim", (-5.6 * k, 1.5 * k, 5.6 * k), (5.6 * k, 1.5 * k, 5.6 * k), 1.4 * k, STAINLESS, 10, "air_tank", None)
    for q in (-1, 1):
        m.box("up_trim", q * 3.6 * k - 0.4, 0, 4.4 * k, q * 3.6 * k + 0.4, 1.0 * k, 6.8 * k, M.iron, name="tank_foot")
    m.rod("up_trim", (0, 1.7 * k, 3.4 * k), (0, 1.7 * k, 4.4 * k), 0.35, M.flat((196, 120, 60), 0.04), "air_line", square=False)


# ---------------------------------------------------------------- along the front of the roof; zero is the cowl

NARROW = {k: v.split("|") for k, v in {
    "A": ".##.|#..#|#..#|####|#..#|#..#|#..#", "B": "###.|#..#|#..#|###.|#..#|#..#|###.", "C": ".##.|#..#|#...|#...|#...|#..#|.##.", "D": "###.|#..#|#..#|#..#|#..#|#..#|###.",
    "E": "####|#...|#...|###.|#...|#...|####", "H": "#..#|#..#|#..#|####|#..#|#..#|#..#", "I": "#|#|#|#|#|#|#", "L": "#...|#...|#...|#...|#...|#...|####", "N": "#..#|##.#|##.#|#.##|#.##|#..#|#..#",
    "O": ".##.|#..#|#..#|#..#|#..#|#..#|.##.", "R": "###.|#..#|#..#|###.|#.#.|#..#|#..#", "S": ".###|#...|#...|.##.|...#|...#|###.", "T": "###|.#.|.#.|.#.|.#.|.#.|.#.",
    "U": "#..#|#..#|#..#|#..#|#..#|#..#|.##.", "V": "#..#|#..#|#..#|#..#|#..#|.##.|.##.", "W": "#...#|#...#|#...#|#.#.#|#.#.#|#.#.#|.#.#.", "Z": "####|...#|..#.|.#..|#...|#...|####",
    "M": "#...#|##.##|#.#.#|#.#.#|#...#|#...#|#...#", "G": ".##.|#..#|#...|#.##|#..#|#..#|.##.", "Y": "#.#|#.#|#.#|.#.|.#.|.#.|.#.", " ": "..|..|..|..|..|..|.."}.items()}


def words(text, fg, bg):
    """Lettering narrow enough for a sign over the road: whole texels to a dot where they fit, and as near as can be where they don't."""
    W = sum(len(NARROW[c][0]) + 1 for c in text) - 1

    def f(F, rgba):
        nv, nu = rgba.shape[:2]
        rgba[..., :3] = bg
        k = min((nu - 1) / W, (nv - 1) / 7)
        k = math.floor(k) if k >= 1 else k
        x, y0 = (nu - W * k) / 2, (nv - 7 * k) / 2
        x, y0 = (math.floor(x), math.floor(y0)) if k >= 1 else (x, y0)
        v, u = np.mgrid[0:nv, 0:nu] + 0.5
        for ch in text:
            for j, row in enumerate(NARROW[ch]):
                for i, bit in enumerate(row):
                    if bit == "#":
                        rgba[(u >= x + i * k) & (u < x + (i + 1) * k) & (v >= y0 + j * k) & (v < y0 + (j + 1) * k), :3] = fg
            x += (len(NARROW[ch][0]) + 1) * k
    return f


def brow(c):
    """The roof's front edge, for what stands on it: half its width, how high it is, and how far back."""
    s = c.size
    return s.xr - 1.4, s.eave + (s.roof - s.eave) * 0.5, c.head[0] + 1.1


def cab_markers(m, c):
    """Five bullets of amber along the front of the roof."""
    w, y, z = brow(c)
    k = min(1.0, c.size.W / 15)
    for t in (-0.92, -0.28, 0.0, 0.28, 0.92):
        dy = (c.size.roof - c.size.eave) * (0.42 if abs(t) < 0.5 else 0.12)
        bullet(m, w * t, y + dy + 0.35 * k, z - 0.1 + (0.5 if abs(t) < 0.5 else 0.0), 0.62 * k, L=2.4 * k)


def cab_strip(m, c):
    """One thin line of amber, let into a black fairing."""
    w, y, z = brow(c)
    k = min(1.0, c.size.W / 15)
    y += (c.size.roof - c.size.eave) * 0.2
    m.box("up_trim", -w, y - 0.6 * k, z - 0.9 * k, w, y + 0.7 * k, z + 1.6, BLACKED, name="light_fairing", split=15)
    m.box("up_lights", -w + 0.5, y - 0.1 * k, z - 1.05 * k, w - 0.5, y + 0.3 * k, z - 0.7 * k, M.glow_amber, name="light_strip", split=15)
    for q in (-1, 1):
        m.panel("up_trim", [(q * w, y - 0.6 * k, z - 0.9 * k), (q * w, y + 0.7 * k, z - 0.9 * k), (q * (w + 1.2), y + 0.2 * k, z + 1.6), (q * (w + 1.2), y - 0.6 * k, z + 1.6)], BLACKED, out=(q, 0, -0.5), name="light_fairing")


def board(m, c, text, fg, bg, bone="up_lights", h=4.0, w=None, out=1.4):
    """A sign standing on the front of the roof."""
    x, y, z = brow(c)
    k = min(1.05, c.size.W / 15)
    w, h = (x * 0.80 if w is None else x * w), h * k
    y0 = y + 0.1
    m.box("up_trim", -w - 0.4, y0, z - out * k + 0.05, w + 0.4, y0 + h, z + 1.8 * k, BLACKED, name="sign_box", split=15)
    n = 2
    m.box(bone, -w, y0 + 0.4 * k, z - out * k - 0.12, w, y0 + h - 0.4 * k, z - out * k + 0.1, {"*": M.black, "north": words(text, fg, bg)}, name="sign")
    return w, y0, h, z, k


def cab_sign(m, c):
    """A box with a lit sign in it, for a bus to say where it's going."""
    w, y0, h, z, k = board(m, c, "DOWNTOWN", (255, 190, 60), (22, 20, 16))
    m.box("up_trim", -w - 0.6, y0 + h - 0.15, z - 1.9 * k, w + 0.6, y0 + h + 0.25, z + 2.0 * k, SATIN, name="sign_hood", split=15)


def cab_warning(m, c):
    """Two amber lamps and two red, either side of a board."""
    w, y0, h, z, k = board(m, c, "SCHOOL BUS", (24, 24, 26), (240, 178, 26), h=3.6, w=0.50, out=1.0)
    x = brow(c)[0]
    m.box("up_trim", -x, y0 - 0.1, z - 0.7 * k, x, y0 + h + 0.2 * k, z + 0.9 * k, BLACKED, name="warning_panel", split=15)
    for q in (-1, 1):
        for t, mat in ((0.68, M.lens((247, 158, 28), core=(255, 220, 130))), (0.90, M.lens((214, 26, 26), core=(255, 120, 100)))):
            r = min(1.35 * k, x * 0.115)
            P.tube(m, "up_trim", (q * x * t, y0 + h / 2, z - 1.2 * k), (q * x * t, y0 + h / 2, z - 0.4 * k), r + 0.3, M.black, 10, "warning_lamp", "warnhood")
            P.roundel(m, "up_lights", (q * x * t, y0 + h / 2, z - 1.26 * k), 2, -1, r, mat, "warning_lamp")


def cab_oversize(m, c):
    """What a truck wears with half a house behind it: a yellow banner, and a beacon at each end."""
    w, y0, h, z, k = board(m, c, "OVERSIZE LOAD", (24, 24, 26), (246, 196, 28), "up_trim", h=3.4, w=0.72, out=1.2)
    x = brow(c)[0]
    for q in (-1, 1):
        P.tube(m, "up_trim", (q * x * 0.92, y0 - 0.2, z + 0.4), (q * x * 0.92, y0 + 0.5 * k, z + 0.4), 1.15 * k, M.black, 10, "beacon", "beaconfoot")
        P.tube(m, "up_lights", (q * x * 0.92, y0 + 0.5 * k, z + 0.4), (q * x * 0.92, y0 + 2.3 * k, z + 0.4), 0.95 * k, M.lens((247, 158, 28), ribs=0.5, rim=False), 10, "beacon", "beaconlens")
        P.roundel(m, "up_lights", (q * x * 0.92, y0 + 2.32 * k, z + 0.4), 1, 1, 0.95 * k, M.amber_plain, "beacon")


# ---------------------------------------------------------------- taillights

@rear_lamps
def taillights_bus(m, r, q, x, y, w, h, z):
    """Big round ones: red for stop, amber over it for turning, and a white one tucked in beside."""
    k = r.size.W / 15
    R = min(w * 0.50, 1.55 * k)
    cx = q * (x + w * 0.35)
    ys = (y - R * 0.95, y + R * 1.15)
    m.box("trim", cx - R - 0.35, ys[0] - R - 0.3, z - 0.3, cx + R + 0.35, ys[1] + R + 0.3, z + 0.12, BLACKED, name="lamp_panel")
    for yy, mat, name in ((ys[0], M.lens((214, 26, 26), core=(255, 120, 100)), "taillight"), (ys[1], M.lens((247, 158, 28), core=(255, 220, 130)), "turn_signal")):
        P.tube(m, "trim", (cx, yy, z + 0.1), (cx, yy, z + 0.45), R + 0.18, M.black, 10, "lamp_body", "buslamp%s" % name)
        P.roundel(m, "lights", (cx, yy, z + 0.5), 2, 1, R, mat, name)
    P.signal(m, q, cx - R * 0.7, ys[1] - R * 0.7, z + 0.3, cx + R * 0.7, ys[1] + R * 0.7, z + 0.55)
    c2, r2 = q * (x - w * 0.55), R * 0.62
    P.tube(m, "trim", (c2, ys[0], z - 0.1), (c2, ys[0], z + 0.3), r2 + 0.18, M.black, 8, "lamp_body", "revlamp")
    P.roundel(m, "lights", (c2, ys[0], z + 0.35), 2, 1, r2, M.lens((236, 240, 246)), "reverse_lamp")


@rear_lamps
def taillights_rig(m, r, q, x, y, w, h, z):
    """Three round reds in a row on a chrome strip, the last of them amber."""
    R = min(w / 3.1, h * 0.62)
    a, c = span(q, x - w - 0.2, x + w + 0.2)
    m.box("trim", a, y - R - 0.35, z - 0.4, c, y + R + 0.35, z + 0.18, M.chrome, name="taillight_housing")
    for i in range(3):
        cx = q * (x + (i - 1) * w * 0.66)
        mat, name = ((M.lens((236, 240, 246)), "reverse_lamp"), (M.lens((214, 26, 26), core=(255, 120, 100)), "taillight"), (M.lens((247, 158, 28), core=(255, 220, 130)), "turn_signal"))[i]
        P.tube(m, "trim", (cx, y, z + 0.1), (cx, y, z + 0.42), R + 0.12, BLACKED, 10, "lamp_body", "riglamp")
        P.roundel(m, "lights", (cx, y, z + 0.48), 2, 1, R, mat, name)
        if i == 2:
            P.signal(m, q, cx - R * 0.7, y - R * 0.7, z + 0.3, cx + R * 0.7, y + R * 0.7, z + 0.52)


# ---------------------------------------------------------------- what's behind the cab: zero is its back wall

def deck_y(s):
    """The top of a big rig's frame."""
    return s.rail + 1.5


def posts_(m, r):
    """The cab's back corners, down to the sill."""
    s = r.size
    b = Body(m, [D.line(s, FRONT), D.line(s, 0.9)])
    b.skin(bands=(0, 1, 2, 3))
    for q in (-1, 1):
        m.box("trim", q * (s.W - 1.6) - 0.3, s.sill + 1.6, FRONT + 0.05, q * (s.W - 1.6) + 0.3, s.belt, FRONT + 0.6, LINING, name="door_post")


def half_round(m, y, z, R, x0, x1, t0, t1, mat, n=8, lip=0.5):
    """A guard over a pair of wheels, from one angle round to another."""
    for i in range(n):
        a, b = (math.radians(t0 + (t1 - t0) * (i + j) / n) for j in (0, 1))
        at = lambda t, x, rr: (x, y + rr * math.cos(t), z + rr * math.sin(t))
        way = (0, math.cos((a + b) / 2), math.sin((a + b) / 2))
        for q in (-1, 1):
            m.panel("trim", [at(a, q * x0, R), at(b, q * x0, R), at(b, q * x1, R), at(a, q * x1, R)], mat, out=way, back=M.steel, name="quarter_fender")
            for x, d in ((x0, -1), (x1, 1)):
                m.panel("trim", [at(a, q * x, R), at(b, q * x, R), at(b, q * x, R - lip), at(a, q * x, R - lip)], mat, out=(q * d, 0, 0), back=M.steel, name="quarter_fender")


LAMPS = 7.8  # how high up a bare deck's lamps hang, under the end of the frame


def rear_deck(m, r):
    """Nothing but frame: tread plate to stand on, the lines for a trailer's brakes and lights, and a guard over each pair of wheels."""
    s, L = r.size, r.len
    cab_back(m, r)
    posts_(m, r)
    y = deck_y(s)
    z0, z1 = max(1.4, r.sleeper + 0.6), r.arch0 - 0.8
    if z1 - z0 > 2:
        m.box("trim", -s.W + 2.6, y + 0.1, z0, s.W - 2.6, y + 0.6, z1, {"*": M.chrome, "up": M.tread_plate((176, 179, 186))}, name="catwalk", split=15)
    # a post with the air lines and the power cable coiled on it
    zp = z0 + 0.9
    m.rod("trim", (0, y, zp), (0, y + 11.0, zp), 0.3, M.chrome, "line_post", square=False)
    m.box("trim", -2.2, y + 8.6, zp - 0.3, 2.2, y + 9.2, zp + 0.3, M.chrome, name="line_bar")
    for x, c in ((-1.6, (206, 36, 34)), (0.0, (44, 128, 72)), (1.6, (40, 92, 200))):
        mat = M.on(M.flat(c, 0.03, edged=False), M.slats(M.col(c) * 1.1, M.col(c) * 0.55, 0.75, 0.3))
        cable(m, [(x, y + 8.6, zp), (x * 1.3, y + 5.0, zp + 1.6), (x * 1.2, y + 3.4, zp + 3.4), (x, y + 6.8, zp + 1.0)], 0.32, mat)
        m.box("trim", x - 0.4, y + 8.3, zp + 0.2, x + 0.4, y + 9.4, zp + 0.8, M.flat(c, 0.03), name="gladhand", share="glad%s" % x)
    # the guards: a quarter ahead of the first wheels, half of one over each pair, down behind the last
    R, x0, x1 = r.R + 0.25, s.track - D.DUAL - 2.4, s.W + 0.5
    for i, z in enumerate(r.axles):
        t0, t1 = (-74, 62) if i == 0 and len(r.axles) > 1 else (-62, 86) if i else (-74, 86)
        half_round(m, s.r, z, R, x0, x1, t0, t1, M.chrome, 9)
        for q in (-1, 1):
            m.rod("trim", (q * 6.0, y - 1.0, z), (q * (x0 + 0.4), s.r + R - 0.2, z), 0.3, M.steel, "fender_bracket", square=False)
    # the end of the frame, sloped off, with what the lamps are on
    m.box("trim", -s.W * 0.88, LAMPS - 0.5, L - 0.8, s.W * 0.88, LAMPS + r.hi - r.lo + 0.5, L, STAINLESS, name="lamp_bar", split=15)
    for q in (-1, 1):
        m.box("trim", q * 5.4 - 0.5, LAMPS, L - 1.4, q * 5.4 + 0.5, y - 1.0, L - 0.7, IRON, name="lamp_hanger")
    m.box("trim", -s.W * 0.42, s.rail - 2.0, L - 1.2, s.W * 0.42, y, L - 0.7, IRON, name="bumper_beam")
    for q in (-1, 1):
        m.panel("trim", [(q * 6.4, y + 0.1, L - 8.0), (q * 6.4, y - 0.6, L - 0.8), (q * 4.4, y - 0.6, L - 0.8), (q * 4.4, y + 0.1, L - 8.0)], M.tread_plate((120, 123, 129)), out=(0, 1, 0), name="ramp")


def rear_school(m, r):
    """The back of a school bus: a door to get out of in a hurry, a window either side of it, and lamps over the top."""
    s, L = r.size, r.len
    k = s.W / 15
    h, foot, top_ = box_back(m, r, True, "doors")
    at = lambda y: foot[0] + (top_[0] - foot[0]) * (y - foot[1]) / (top_[1] - foot[1])
    y0, y1 = s.belt + 2.0, s.eave - 4.6 * k
    # the door's own frame, right down past the lamps
    w = s.W * 0.36
    end_seams(m, [[(-w, s.eave - 3.6 * k), (-w, s.sill + 4.4), (w, s.sill + 4.4), (w, s.eave - 3.6 * k)]], sides=1)
    m.box("up_leaf_trim", -w + 0.6, s.belt + 4.4, at(s.belt + 4.4) - 0.1, w - 0.6, s.belt + 6.6, at(s.belt + 4.4) + 0.3, words("EMERGENCY", (190, 30, 30), (240, 178, 26)), name="door_sign")
    m.rod("trim", (w - 1.0, r.deck - 2.2, L + 0.6), (w - 3.6, r.deck - 2.2, L + 0.6), 0.24, M.flat((206, 36, 34), 0.03), "handle")
    # rails round it to match the sides
    b = Body(m, [D.line(s, 0.0, deck=deck(r, 0.0)), D.line(s, L, deck=r.deck)], [(s.r, a, r.R) for a in r.axles])
    for y in (s.belt - 2.4, s.mid + 0.2, s.sill + 2.6):
        for a, c in ((0.3, r.arch0 - 0.3), (r.arch1 + 0.3, L - 1.8)):
            if c - a > 1:
                b.patch("trim", a, c, y - 0.4, y + 0.6, M.black, 0.3, name="rub_rail", step=13)
    # and the warning lamps
    xw, yw = s.xr * 0.80, s.eave - 1.7 * k
    z = at(yw) + 0.1
    m.box("up_trim", -xw - 1.9 * k, yw - 1.5 * k, z - 0.3, xw + 1.9 * k, yw + 1.5 * k, z + 0.15, BLACKED, name="warning_panel", split=15)
    m.box("up_trim", -xw * 0.55, yw - 1.15 * k, z, xw * 0.55, yw + 1.15 * k, z + 0.3, words("SCHOOL BUS", (24, 24, 26), (240, 178, 26)), name="sign")
    for q in (-1, 1):
        for x, mat in ((xw * 0.70, M.lens((247, 158, 28), core=(255, 220, 130))), (xw, M.lens((214, 26, 26), core=(255, 120, 100)))):
            P.tube(m, "up_trim", (q * x, yw, z), (q * x, yw, z + 0.7), 1.35 * k, M.black, 10, "warning_lamp", "warnhood")
            P.roundel(m, "up_lights", (q * x, yw, z + 0.76), 2, 1, 1.1 * k, mat, "warning_lamp")


def rear_coach(m, r):
    """A coach's tail: a tall dark window, a grille for the engine to breathe through, and doors to get at it by."""
    s, L = r.size, r.len
    k = s.W / 15
    black = M.flat((22, 23, 26), 0.02, edged=False)
    h, foot, top_ = box_back(m, r, False, "hatch")
    at = lambda y: foot[0] + (top_[0] - foot[0]) * (y - foot[1]) / (top_[1] - foot[1])
    dark = M.glass((40, 52, 62), 190)
    # the sides' glass carries on, and ends on a slant
    o = [(0.8, s.belt + 1.2), (0.8, s.eave - 1.2), (L * 0.52, s.eave - 1.2), (L * 0.40, s.belt + 1.2)]
    h.side(o, "up_trim", black, out=0.03, name="quarter_panel")
    h.side([(z + (0.4 if z < 2 else -0.5), y + (0.4 if y < s.belt + 4 else -0.4)) for z, y in o], "up_trim", dark, out=0.08, name="quarter_window")
    for i in range(3):  # air for the engine
        za = L * 0.58 + i * 1.9 * k
        h.side([(za, s.belt + 3.0), (za, s.eave - 4.0), (za + 1.2 * k, s.eave - 4.0), (za + 1.2 * k, s.belt + 3.0)], "up_trim", M.slats((46, 48, 53), (12, 12, 14), 0.75, 0.3), out=0.08, name="engine_vent")
    b = Body(m, [D.line(s, 0.0, deck=deck(r, 0.0)), D.line(s, L, deck=r.deck)], [(s.r, a, r.R) for a in r.axles])
    b.patch("trim", r.arch1 + 1.0, L - 3.0, s.mid - 2.4, s.mid + 3.0, M.slats((52, 54, 60), (12, 12, 14), 0.75, 0.3), 0.16, name="engine_vent", step=13)
    y1 = s.mid + 1.4
    for a, c in ((0.3, r.arch0 - 0.3), (r.arch1 + 0.3, L - 1.8)):
        b.patch("trim", a, c, y1 + 0.3 if a < 1 else s.belt - 1.0, y1 + 0.8 if a < 1 else s.belt - 0.6, M.chrome, 0.2, name="coach_strip", step=13)
    # the back: louvres between the lamps, and a chrome handle
    g = r.t0 - 0.7
    m.box("trim", -g, r.lo - 2.4, L - 0.2, g, r.hi, L + 0.16, M.slats((60, 62, 68), (12, 12, 14), 1.0, 0.4), name="engine_grille", split=15)
    m.box("trim", -g - 0.3, r.hi, L - 0.2, g + 0.3, r.hi + 0.3, L + 0.24, M.chrome, name="coach_strip", split=15)
    end_seams(m, [[(-s.W * 0.86, r.lo - 2.8), (-s.W * 0.86, s.sill + 4.4), (s.W * 0.86, s.sill + 4.4), (s.W * 0.86, r.lo - 2.8)]], sides=1)
    for q in (-1, 1):
        yy = s.eave - 1.2
        m.box("up_lights", *span(q, s.xr * 0.72, s.xr * 0.92)[:1], yy, at(yy) - 0.1, span(q, s.xr * 0.72, s.xr * 0.92)[1], yy + 0.6, at(yy) + 0.3, M.glow_red, name="marker_lamp")


# ---------------------------------------------------------------- sleepers: behind the cab, as long as there's room for

HEADLINER = M.cloth((206, 200, 186), (196, 189, 174))
# How high the top of each mattress is: the lower one, and the upper one over the cab's roof. (The same as in CustomCar's beds.)
BED = 25.0
UPPER = 3.0


class Bunk:
    """A box to sleep in: z0 to z1, half as wide as w, and as high as `tops` ([(z, y)]) says."""

    IN = 0.45  # how thick its walls are

    def __init__(self, m, r, tops, w=None, edge=1.3, z0=1.2, y0=None, mat=None, bone="body"):
        s = r.size
        self.m, self.r, self.s, self.edge, self.tops = m, r, s, edge, tops
        self.w, self.z0, self.z1 = s.W - 0.15 if w is None else w, z0, r.sleeper
        self.y0 = s.sill + 0.2 if y0 is None else y0
        self.mat, self.bone = mat or M.paint, bone
        zs = sorted({z0, self.z1} | {z for z, _ in tops if z0 < z < self.z1})
        n = 2 if self.z1 - z0 > 13 and len(zs) == 2 else 1
        if n == 2:
            zs = [z0, (z0 + self.z1) / 2, self.z1]
        self.secs = [(z, self.outline(z)) for z in zs]
        m.loft(bone, self.secs, self.mat, name="sleeper", tol=0.3)
        self.line()
        self.cap(z0, -1, LINING if z0 < 2 else self.mat)
        self.cap(self.z1, 1, self.mat)
        m.box("trim", -self.w + 0.6, self.y0 - 0.5, z0 + 0.2, self.w - 0.6, self.y0, self.z1 - 0.2, M.iron, name="sleeper_floor", split=15)
        for q in (-1, 1):  # what it stands on
            for z in (z0 + 2.0, self.z1 - 2.0):
                m.box("trim", q * 5.4 - 0.9, deck_y(s) - 0.2, z - 0.9, q * 5.4 + 0.9, max(self.y0, deck_y(s) + 0.6), z + 0.9, M.rubber, name="sleeper_mount")

    def line(self):
        """What it's like inside: carpet as high as the bed, buttoned vinyl over it, a cupboard, and a lamp to read by."""
        m, s, i, rise = self.m, self.s, self.IN, BED - 1.8
        secs = []
        for z in [k for k, _ in self.secs]:
            w, e, t = self.w - i, self.edge, self.top(z) - i
            secs.append((min(max(z, self.z0 + i), self.z1 - i), [(w, self.y0), (w, rise), (w, t - e), (w - e, t), (0, t)]))
        mats = [CARPET, TUFT, HEADLINER, HEADLINER]
        for (z0, p), (z1, q) in zip(secs, secs[1:]):
            for j, mat in enumerate(mats):
                for k in (-1, 1):
                    quad = [(k * p[j][0], p[j][1], z0), (k * p[j + 1][0], p[j + 1][1], z0), (k * q[j + 1][0], q[j + 1][1], z1), (k * q[j][0], q[j][1], z1)]
                    m.surface("trim", quad, mat, name="sleeper_lining", tol=0.3, out=(-k, 0, 0) if j < 2 else (-k * 0.5, -1, 0))
        for (z, p), d in ((secs[0], 1), (secs[-1], -1)):
            for (y0, y1), mat in (((self.y0, rise), CARPET), ((rise, p[2][1]), TUFT)):
                m.panel("trim", [(-p[0][0], y0, z), (p[0][0], y0, z), (p[0][0], y1, z), (-p[0][0], y1, z)], mat, out=(0, 0, d), name="sleeper_lining")
            m.panel("trim", [(-p[2][0], p[2][1], z), (p[2][0], p[2][1], z), (p[3][0], p[3][1], z), (-p[3][0], p[3][1], z)], TUFT, out=(0, 0, d), name="sleeper_lining")
        w, z = self.w - i, self.z0 + i
        y = min(self.top(z), s.roof) - 1.2
        g = w * 0.86
        for k in (-1, 1):  # a cupboard over the seats, with two doors
            x0, x1 = sorted((k * 0.1, k * g))
            m.box("trim", x0, y - 5.4, z, x1, y, z + 2.4, M.wood((132, 92, 58)), name="cupboard")
            m.box("trim", *sorted((k * 0.8, k * 1.4))[:1], y - 3.4, z + 2.4, sorted((k * 0.8, k * 1.4))[1], y - 2.0, z + 2.7, M.chrome, name="cupboard_handle")
        m.box("trim", -w, BED + 6.6, self.z1 - 5.2, -w + 0.7, BED + 7.6, self.z1 - 3.6, M.chrome, name="reading_lamp")
        m.box("lights", -w + 0.2, BED + 6.0, self.z1 - 5.0, -w + 1.0, BED + 6.6, self.z1 - 3.8, M.lens((255, 226, 170), core=(255, 246, 220)), name="reading_lamp")
        # what somebody in bed sees is kept
        for top in (BED, s.roof + UPPER):
            if top + 6 < self.top(self.z1):
                m.eyes += [np.array((x, top + 5.0, self.z1 - 4.0), float) for x in (-w + 4.0, 0.0, w - 4.0)]
        m.eyes.append(np.array((0.0, BED + 10.0, self.z0 + 4.0), float))

    def top(self, z):
        return float(np.interp(z, [t[0] for t in self.tops], [t[1] for t in self.tops]))

    def outline(self, z):
        w, e, t = self.w, self.edge, self.top(z)
        return [(w - 0.7, self.y0), (w, self.y0 + 1.0), (w, t - e), (w - e * 0.35, t - e * 0.35), (w - e, t), (0, t + 0.2)]

    def cap(self, z, d, mat):
        p = self.outline(z)
        pts = [(x, y, z) for x, y in p[:-1]] + [(-x, y, z) for x, y in p[:-1][::-1]]
        self.m.panel(self.bone if mat is self.mat else "trim", pts, mat, out=(0, 0, d), name="sleeper_end")

    def side(self, z0, z1, y0, y1, mat, out=0.12, bone="trim", name="sleeper_trim", sides=(-1, 1)):
        n = max(1, math.ceil((z1 - z0) / 13))
        for q in sides:
            for i in range(n):
                a, b = z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n
                x = q * (self.w + out)
                self.m.panel(bone, [(x, y0, a), (x, y1, a), (x, y1, b), (x, y0, b)], mat, out=(q, 0, 0), name=name)

    def frame(self, z0, z1, y0, y1, mat=M.chrome, r=0.2, sides=(-1, 1)):
        for q in sides:
            x = q * (self.w + 0.08)
            pts = [(x, y0, z0), (x, y1, z0), (x, y1, z1), (x, y0, z1)]
            for a, b in zip(pts, pts[1:] + pts[:1]):
                self.m.rod("trim", a, b, r, mat, "sleeper_frame")

    def window(self, z0, z1, y0, y1, sides=(-1, 1), glass=None, lit=False):
        self.side(z0, z1, y0, y1, glass or M.glass((58, 72, 84), 226), 0.10, "lights" if lit else "trim", "sleeper_window", sides)
        self.frame(z0, z1, y0, y1, sides=sides)
        for q in sides:  # and from the inside
            x = q * (self.w - self.IN - 0.06)
            self.m.panel("trim", [(x, y0, z0), (x, y1, z0), (x, y1, z1), (x, y0, z1)], M.glass((92, 118, 138), 226), out=(-q, 0, 0), name="sleeper_window")
            pts = [(x, y0, z0), (x, y1, z0), (x, y1, z1), (x, y0, z1)]
            for a, b in zip(pts, pts[1:] + pts[:1]):
                self.m.rod("trim", a, b, 0.22, M.rubber, "sleeper_frame")

    def lamps(self, y, n=4, mat=None, z0=None, z1=None, size=0.42):
        z0, z1 = self.z0 + 1.2 if z0 is None else z0, self.z1 - 1.2 if z1 is None else z1
        for q in (-1, 1):
            for i in range(n):
                z = z0 + (z1 - z0) * i / max(1, n - 1)
                self.m.box("trim", q * self.w - 0.2, y - size - 0.14, z - size - 0.3, q * self.w + 0.22, y + size + 0.14, z + size + 0.3, M.chrome, name="lamp_foot", share="lampfoot")
                self.m.box("lights", q * self.w - 0.2, y - size, z - size - 0.12, q * self.w + 0.42, y + size, z + size + 0.12, mat or M.amber_plain, name="marker_lamp", share="chicken")

    def door(self, z0, z1, y0, y1, sides=(1,)):
        """A hatch into the locker under the bed."""
        sh = M.Shade("zy", -70, 0, 70, 90, facing=0.45)
        sh.seam([(z0, y0), (z0, y1), (z1, y1), (z1, y0), (z0, y0)])
        self.m.decor.append(sh)
        for q in sides:
            self.m.box("trim", q * self.w - 0.1, (y0 + y1) / 2 - 0.35, z1 - 1.7, q * self.w + 0.25, (y0 + y1) / 2 + 0.35, z1 - 0.6, M.chrome, name="locker_latch")

    def visor(self, z, y, name="sleeper_visor"):
        self.m.box("trim", -self.w * 0.9, y - 0.2, z - 0.4, self.w * 0.9, y + 0.2, z + 0.2, M.chrome, name=name, split=15)


def low_bed(b, upper=False, sides=(-1, 1)):
    """The lockers under the bed, on both sides; and the bed across the back, with another over it if it's tall enough."""
    s, m = b.s, b.m
    b.door(b.z0 + 1.2, b.z1 - 1.2, b.y0 + 1.8, b.y0 + 8.0, sides)
    w = b.w - 0.8
    for top in (BED, s.roof + UPPER) if upper else (BED,):
        m.box("trim", -w, top - 3.0, b.z1 - 7.8, w, top - 1.6, b.z1 - 0.4, M.wood((120, 84, 52)), name="bunk", split=16)
        m.box("trim", -w, top - 1.6, b.z1 - 7.6, w, top, b.z1 - 0.5, M.flat((226, 222, 212), 0.03), name="mattress", split=16)
        m.box("trim", -w + 0.6, top, b.z1 - 7.0, -w + 5.2, top + 1.0, b.z1 - 1.1, M.flat((240, 240, 238), 0.03), name="pillow")
        m.box("trim", -w + 9.0, top - 1.2, b.z1 - 7.7, w + 0.1, top + 0.4, b.z1 - 0.45, M.cloth((150, 40, 44), (44, 46, 60)), name="blanket", split=16)


def sleeper_flat(m, r):
    """As low as the cab: a bed, a locker under it, and a little window to see the weather by."""
    s = r.size
    b = Bunk(m, r, [(0, s.roof + 0.2)])
    low_bed(b)
    z = (b.z0 + b.z1) / 2
    b.window(z - 2.6, z + 2.6, s.belt + 4.0, s.eave - 4.2)
    b.side(b.z0 + 0.5, b.z1 - 0.5, s.mid + 1.0, s.mid + 1.5, M.chrome)
    b.lamps(b.y0 + 1.0, 4)
    m.box("trim", -s.W * 0.5, s.belt + 3.0, b.z1 - 0.55, s.W * 0.5, s.eave - 5.0, b.z1 + 0.14, M.glass((58, 72, 84), 226), name="sleeper_window", split=15)
    m.box("body", -s.W + 1.0, s.eave - 1.6, b.z1 - 0.1, s.W - 1.0, s.eave - 1.1, b.z1 + 0.2, M.paint_edged, name="sleeper_rib", split=15)


def sleeper_mid(m, r):
    """Half a head higher than the cab, with a step up to it and a vent in its roof."""
    s = r.size
    b = Bunk(m, r, [(0, s.roof + 0.4), (2.6, s.roof + 2.6), (7.5, s.roof + 6.6), (99, s.roof + 7.4)], edge=1.8)
    low_bed(b)
    b.window(b.z0 + 2.0, b.z1 - 2.2, s.belt + 4.4, s.eave - 3.4)
    b.side(b.z0 + 0.5, b.z1 - 0.5, s.belt - 1.6, s.belt - 1.0, M.dark_paint, 0.1, "body")
    b.side(b.z0 + 0.5, b.z1 - 0.5, s.belt - 0.9, s.belt - 0.6, M.chrome)
    m.box("trim", -3.4, b.top(b.z1 - 5) + 0.1, b.z1 - 7.4, 3.4, b.top(b.z1 - 5) + 1.0, b.z1 - 3.2, M.flat((226, 227, 230), 0.04), name="roof_vent")
    for q in (-1, 1):  # marker lamps where the roof steps up
        bullet(m, q * s.W * 0.55, s.roof + 6.0, 6.2, 0.5, "lights", base="trim", L=1.8)
    m.box("trim", -s.W * 0.42, s.belt + 3.0, b.z1 - 0.55, s.W * 0.42, s.eave - 4.0, b.z1 + 0.14, M.glass((58, 72, 84), 226), name="sleeper_window", split=15)


def sleeper_high(m, r):
    """Tall enough to stand up in, with a bunk over the other one, and glass in the front of the roof to wake up to."""
    s = r.size
    H = s.roof + 15.0
    b = Bunk(m, r, [(0, s.roof + 0.4), (1.4, s.roof + 1.6), (9.5, H - 1.4), (12.0, H), (99, H)], edge=2.2)
    low_bed(b, True)
    z = (b.z0 + b.z1) / 2
    b.window(b.z0 + 2.0, b.z1 - 2.4, s.belt + 4.6, s.eave - 4.0)
    b.window(max(b.z0 + 8.2, z), b.z1 - 1.8, s.roof + 4.6, H - 4.4)
    b.side(b.z0 + 0.5, b.z1 - 0.5, s.belt - 2.4, s.belt - 1.0, M.dark_paint, 0.1, "body")
    b.side(b.z0 + 0.5, b.z1 - 0.5, s.belt - 0.8, s.belt - 0.5, M.chrome)
    b.side(b.z0 + 0.5, b.z1 - 0.5, s.belt - 3.1, s.belt - 2.8, M.chrome)
    # the pane in the slope over the cab
    t = lambda k_: (1.4 + 8.1 * k_, s.roof + 1.6 + (H - 1.4 - s.roof - 1.6) * k_ + 0.34)
    (za, ya), (zb, yb) = t(0.34), t(0.76)
    for q in (-1, 1):
        x0, x1 = sorted((q * 1.0, q * s.W * 0.66))
        m.panel("trim", [(x0, ya, za), (x1, ya, za), (x1, yb, zb), (x0, yb, zb)], M.glass((58, 72, 84), 226), out=(0, 0.6, -1), name="sleeper_window")
        bullet(m, q * s.W * 0.80, H - 1.6, 9.0, 0.55, "lights", base="trim", L=2.0)
        bullet(m, q * s.W * 0.30, H - 0.6, 10.2, 0.55, "lights", base="trim", L=2.0)
    m.box("trim", -s.W * 0.42, s.belt + 3.0, b.z1 - 0.55, s.W * 0.42, s.eave - 3.0, b.z1 + 0.14, M.glass((58, 72, 84), 226), name="sleeper_window", split=15)


def sleeper_aero(m, r):
    """All one shape with the wind: its roof runs up from the cab's in a curve, and its sides reach back to close the gap to the trailer."""
    s = r.size
    H = s.roof + 11.4
    b = Bunk(m, r, [(0, s.roof + 0.3), (2.6, s.roof + 3.6), (5.4, s.roof + 6.6), (9.0, s.roof + 9.4), (13.6, H - 0.4), (99, H)], edge=3.0)
    low_bed(b)
    b.window(b.z0 + 2.4, b.z1 - 3.4, s.belt + 5.0, s.eave - 4.8)
    g = 3.4
    for q in (-1, 1):
        x = q * (b.w - 0.1)
        m.panel("body", [(x, b.y0 + 0.6, b.z1), (x, H - 3.2, b.z1), (q * (b.w + 0.3), H - 3.8, b.z1 + g), (q * (b.w + 0.3), b.y0 + 1.4, b.z1 + g)], M.paint, out=(q, 0, 0), back=M.black, name="side_extender")
        m.box("trim", q * (b.w + 0.3) - 0.2, b.y0 + 1.4, b.z1 + g - 0.1, q * (b.w + 0.3) + 0.2, H - 3.8, b.z1 + g + 0.9, M.rubber, name="side_extender", split=15)
        b.side(b.z0 + 0.4, b.z1 - 0.3, b.y0 + 0.6, b.y0 + 1.6, SATIN, 0.1, sides=(q,))
        m.box("lights", *span(q, b.w * 0.55, b.w * 0.86)[:1], H - 3.3, 7.6, span(q, b.w * 0.55, b.w * 0.86)[1], H - 2.8, 8.2, M.amber_plain, name="marker_lamp")
    b.lamps(b.y0 + 2.4, 2)


def sleeper_show(m, r):
    """Quilted stainless and more lamps than a fairground: built to be looked at on a Saturday."""
    s = r.size
    H = s.roof + 4.4
    b = Bunk(m, r, [(0, s.roof + 0.3), (3.4, H), (99, H)], edge=1.4)
    low_bed(b)
    b.side(b.z0 + 0.3, b.z1 - 0.3, b.y0 + 0.9, b.y0 + 3.0, quilt(1.4), 0.12)
    b.side(b.z0 + 0.3, b.z1 - 0.3, H - 3.6, H - 1.7, quilt(1.4), 0.12)
    z = (b.z0 + b.z1) / 2
    b.window(z - 3.2, z + 3.2, s.belt + 4.2, s.belt + 9.4)
    b.lamps(b.y0 + 1.95, 7)
    b.lamps(H - 2.65, 7)
    b.lamps(s.belt - 1.0, 5, M.glow_red)
    pts = [(-b.w + 0.7, b.y0 + 1.0), (b.w - 0.7, b.y0 + 1.0), (b.w - 0.7, H - 1.4), (-b.w + 0.7, H - 1.4)]
    m.panel("trim", [(x, y, b.z1 + 0.12) for x, y in pts], quilt(1.8), out=(0, 0, 1), name="stainless_back")
    for q in (-1, 1):  # a grab rail each side, and a lamp for the trailer's plate
        m.rod("trim", (q * (b.w - 2.0), b.y0 + 4.0, b.z1 + 0.9), (q * (b.w - 2.0), s.eave - 2.0, b.z1 + 0.9), 0.26, M.chrome, "grab_bar", square=False)
        for y in (b.y0 + 4.4, s.eave - 2.4):
            m.rod("trim", (q * (b.w - 2.0), y, b.z1), (q * (b.w - 2.0), y, b.z1 + 0.9), 0.22, M.chrome, "grab_bar")
        P.tube(m, "trim", (q * 5.0, H - 3.4, b.z1 + 0.1), (q * 5.0, H - 3.4, b.z1 + 1.0), 1.4, M.chrome, 10, "work_lamp", "sleeperlamp")
        P.roundel(m, "lights", (q * 5.0, H - 3.4, b.z1 + 1.06), 2, 1, 1.2, M.lens((240, 246, 255), core=(255, 255, 255)), "work_lamp")
    for t in (-0.78, -0.39, 0.0, 0.39, 0.78):
        bullet(m, b.w * t, H + 0.6, 3.8, 0.55, "lights", base="trim", L=2.0)


def sleeper_studio(m, r):
    """A little apartment: its own front door, a big window, a stove's chimney, an awning rolled up, and cold air on the roof."""
    s = r.size
    H = s.roof + 13.0
    b = Bunk(m, r, [(0, s.roof + 0.4), (1.2, s.roof + 3.0), (5.0, H), (99, H)], edge=1.6)
    low_bed(b, True, (-1,))
    # the door, on the right, with its step
    za, zb = b.z0 + 1.4, b.z0 + 7.4
    sh = M.Shade("zy", -70, 0, 70, 90, facing=0.45)
    sh.seam([(za, b.y0 + 1.2), (za, s.eave + 2.0), (zb, s.eave + 2.0), (zb, b.y0 + 1.2)])
    m.decor.append(sh)
    b.window(za + 1.0, zb - 1.0, s.belt + 5.0, s.eave - 0.4, sides=(1,))
    m.box("trim", b.w - 0.1, s.belt - 1.0, zb - 1.6, b.w + 0.4, s.belt + 1.4, zb - 0.8, M.chrome, name="handle")
    m.box("trim", b.w - 1.4, b.y0 - 3.6, za + 0.4, b.w + 0.5, b.y0 - 3.1, zb - 0.4, {"*": M.chrome, "up": M.tread_plate()}, name="cab_step")
    for z in (za + 0.8, zb - 0.8):
        m.box("trim", b.w - 1.0, b.y0 - 3.2, z - 0.2, b.w - 0.5, b.y0 + 0.4, z + 0.2, M.chrome, name="step_hanger")
    b.window(zb + 1.8, b.z1 - 1.4, s.belt + 3.6, s.eave + 1.0, sides=(1,), glass=M.glass((255, 214, 150), 236), lit=True)
    b.window(b.z0 + 3.0, b.z1 - 2.0, s.belt + 4.2, s.eave + 1.6, sides=(-1,), glass=M.glass((255, 214, 150), 236), lit=True)
    b.window(b.z0 + 6.6, b.z1 - 2.0, s.roof + 4.0, H - 3.4)
    b.side(b.z0 + 0.4, b.z1 - 0.4, s.mid - 1.0, s.mid + 2.6, M.dark_paint, 0.1, "body")
    for y in (s.mid - 1.3, s.mid + 2.6):
        b.side(b.z0 + 0.4, b.z1 - 0.4, y, y + 0.3, M.chrome, 0.16)
    # an awning, rolled up along the right side; the cold air, the chimney and a dish
    P.tube(m, "trim", (b.w + 0.6, H - 3.0, b.z0 + 6.0), (b.w + 0.6, H - 3.0, b.z1 - 0.6), 0.7, M.slats((226, 222, 210), (176, 44, 42), 1.5, 0.75, vertical=True), 8, "awning", None)
    with m.placed((0, 0, 0), (0, 0, 0), (0, H - r.size.roof + 0.1, b.z1 - 6.0)):
        with m.placed((0, 0, 0), (0, 0, 0), (0, s.roof, 0)):
            solid(roofext_ac)(m, s)
    P.tube(m, "trim", (-s.W * 0.66, H, b.z1 - 3.0), (-s.W * 0.66, H + 3.0, b.z1 - 3.0), 0.55, STAINLESS, 8, "chimney", "chimney")
    P.lathe(m, "trim", (-s.W * 0.66, H + 3.0, b.z1 - 3.0), [(-1.0, 1.1), (1.0, 1.1)], 8, M.steel, "chimney_cap")
    b.lamps(b.y0 + 1.0, 4)


class Solid:
    """A model that puts what a part draws in the roof's bones in the ordinary ones: for something that has a roof of its own."""
    SAME = {"up_paint": "body", "up_trim": "trim", "up_lights": "lights"}

    def __init__(self, m):
        self._m = m

    def __getattr__(self, name):
        got = getattr(self._m, name)
        if name in ("box", "rod", "ring", "panel", "surface", "loft"):
            return lambda bone, *a, **k: got(self.SAME.get(bone, bone), *a, **k)
        return got


def solid(fn):
    return lambda m, *a: fn(Solid(m), *a)


def rack(m, r, z=1.5):
    s = r.size
    return s.W - 1.4, deck_y(s) + 0.1, s.eave + 0.6, z


def sleeper_rack(m, r):
    """Steel posts and mesh to keep the load out of the cab, hung with chains and binders."""
    s = r.size
    w, y0, y1, z = rack(m, r)
    steel = coated((46, 48, 53), 0.08)
    for x in (-w, -w * 0.36, w * 0.36, w):
        m.box("trim", x - 0.6, y0, z, x + 0.6, y1, z + 1.2, steel, name="rack_post", share="rackpost", split=15)
    for y in (y0 + 0.6, (y0 + y1) / 2, y1 - 0.6):
        m.box("trim", -w - 0.6, y - 0.6, z - 0.02, w + 0.6, y + 0.6, z + 1.22, steel, name="rack_rail", split=15)
    m.panel("trim", [(-w, (y0 + y1) / 2, z + 0.5), (w, (y0 + y1) / 2, z + 0.5), (w, y1, z + 0.5), (-w, y1, z + 0.5)], M.mesh((0, 0, 0), (92, 95, 102), 1.5, cut=True), out=(0, 0, 1), back=M.mesh((0, 0, 0), (92, 95, 102), 1.5, cut=True), name="rack_mesh")
    chain_ = M.on(M.steel, M.slats((170, 173, 180), (70, 72, 78), 0.75, 0.4))
    for i, x in enumerate(np.linspace(-w * 0.86, w * 0.86, 9)):
        if abs(abs(x) - w * 0.36) > 1.0:
            m.box("trim", x - 0.32, y0 + 2.0 + (i % 3) * 0.9, z + 1.2, x + 0.32, (y0 + y1) / 2 - 0.4, z + 1.7, chain_, name="chain", share="chain%d" % (i % 3))
    for q in (-1, 1):
        m.box("trim", q * w * 0.68 - 2.2, y0 + 0.4, z + 1.2, q * w * 0.68 + 2.2, y0 + 1.6, z + 2.8, M.flat((206, 40, 36), 0.06), name="chain_tray")
        m.box("lights", q * w * 0.66 - 1.4, y1 - 1.1, z + 1.2, q * w * 0.66 + 1.4, y1 - 0.1, z + 1.6, M.lens((240, 246, 255), ribs=0.5, core=(255, 255, 255)), name="work_lamp")


def sleeper_rack_show(m, r):
    """Polished sheet from side to side with a window in it, two lockers, and a lamp in each corner."""
    s = r.size
    w, y0, y1, z = rack(m, r)
    x0, ya, yb = s.W * 0.42, s.belt + 2.4, s.eave - 3.0
    hole = lambda F: ~((np.abs(F.x) < x0) & (F.y > ya) & (F.y < yb))
    e = 2.0
    pts = [(-w, y0), (w, y0), (w, y1 - e), (w - e, y1), (-w + e, y1), (-w, y1 - e)]
    for zz, d, mat in ((z, -1, STAINLESS), (z + 0.9, 1, M.on(POLISH, M.dots((120, 123, 130), [(i / 20, j) for i in range(1, 20) for j in (0.02, 0.98)], 0.16)))):
        m.panel("trim", [(x, y, zz) for x, y in pts], mat, cut=hole, out=(0, 0, d), name="rack_sheet")
    for a, b in zip(pts, pts[1:] + pts[:1]):
        m.rod("trim", (*a, z + 0.45), (*b, z + 0.45), (0.5, 0.5), M.chrome, "rack_edge")
    hole_ = [(-x0, ya), (x0, ya), (x0, yb), (-x0, yb)]
    for a, b in zip(hole_, hole_[1:] + hole_[:1]):
        m.rod("trim", (*a, z + 0.45), (*b, z + 0.45), (0.5, 0.36), M.chrome, "rack_edge")
    for i in range(5):
        x = -x0 + 2 * x0 * (i + 0.5) / 5
        m.rod("trim", (x, ya, z + 0.45), (x, yb, z + 0.45), 0.2, M.chrome, "rack_bar", square=False)
    for q in (-1, 1):
        a, c = span(q, 2.0, w - 0.8)
        m.box("trim", a, y0 + 0.4, z + 0.9, c, y0 + 8.6, z + 4.6, {"*": M.tread_plate((206, 209, 216)), "south": quilt(1.6)}, name="rack_locker")
        m.box("trim", (a + c) / 2 - 0.9, y0 + 6.0, z + 4.55, (a + c) / 2 + 0.9, y0 + 6.8, z + 4.9, M.chrome, name="locker_latch")
        for yy in (y1 - 2.6, y0 + 10.4):
            P.tube(m, "trim", (q * (w - 2.4), yy, z + 0.8), (q * (w - 2.4), yy, z + 1.5), 1.35, M.chrome, 10, "work_lamp", "racklamp")
            P.roundel(m, "lights", (q * (w - 2.4), yy, z + 1.56), 2, 1, 1.1, M.lens((240, 246, 255), core=(255, 255, 255)) if yy > s.belt else M.red, "work_lamp")


# ---------------------------------------------------------------- saddle tanks: under the doors, either side

def saddles(r):
    """Where there's room for one, on the left and on the right: (side, front, back). Behind a cabover's wheels, and ahead of the battery box."""
    if r.id == "h62":
        return (-1, 0.8, 18.0), (1, 11.2, 22.4)
    return (-1, -19.4, -1.0), (1, -19.4, -1.0)


def tank_saddle(m, r):
    """Two drums of polished aluminium, strapped to the frame, with a step on each."""
    s = r.size
    R = 4.1
    x, y = s.W - 4.3, s.rail - 4.3
    for q, a, b in saddles(r):
        P.tube(m, "trim", (q * x, y, a), (q * x, y, b), R, M.on(POLISH, lambda F, c: gleam(F, c, y)), 18, "saddle_tank", None)
        for z in (a, b):
            P.lathe(m, "trim", (q * x, y, z), [(0.0, R), (0.5, R * 0.86)] if z == b else [(-0.5, R * 0.86), (0.0, R)], 18, POLISH, "saddle_tank")
            P.roundel(m, "trim", (q * x, y, z + (0.5 if z == b else -0.5)), 2, 1 if z == b else -1, R * 0.86, POLISH, "saddle_tank")
        n = 2 if b - a < 14 else 3
        for i in range(n):
            z = a + (b - a) * (i + 0.5) / n
            m.ring("trim", (q * x, y, z), R - 0.05, R + 0.16, 0.45, 18, STAINLESS, 2, "tank_strap", "saddlestrap")
            m.box("trim", q * (x - R) - 0.4, y - 1.6, z - 0.7, q * (x - R) + 0.4 + 0.0, y + 3.4, z + 0.7, IRON, name="tank_bracket")
        P.tube(m, "trim", (q * (x + 1.6), y + R * 0.86, b - 3.0), (q * (x + 1.9), y + R * 0.86 + 0.8, b - 3.0), 0.85, M.chrome, 8, "fuel_cap", "saddlecap")
        for yy, o in ((y - 1.4, 0.95), (y + 2.2, 0.55)):
            m.box("trim", *span(q, x + R * 0.80, x + R + o)[:1], yy - 0.2, a + 2.0, span(q, x + R * 0.80, x + R + o)[1], yy + 0.25, min(b - 5.0, a + 8.0), {"*": M.chrome, "up": M.tread_plate((206, 209, 216))}, name="tank_step")


def gleam(F, rgba, y):
    """The sky and the ground, in a polished drum."""
    t = np.clip((F.y - y) / 4.0, -1, 1)
    k = np.interp(t, [-1, -0.45, -0.08, 0.02, 0.5, 1], [0.62, 0.80, 0.98, 0.66, 0.98, 1.10])
    rgba[..., :3] = np.clip(rgba[..., :3] * k[..., None], 0, 255)


def tank_saddle_square(m, r):
    """Two square steel ones, painted to match, stepped down the side in tread plate."""
    s = r.size
    x0, x1, y0, y1 = s.W - 8.6, s.W - 0.4, s.rail - 8.6, s.rail - 0.2
    for q, a, b in saddles(r):
        lo, hi = span(q, x0, x1)
        m.box("body", lo, y0 + 0.4, a, hi, y1 - 0.4, b, M.paint_edged, name="saddle_tank", split=14)
        m.box("body", lo + 0.4, y0, a + 0.4, hi - 0.4, y1, b - 0.4, M.paint_edged, name="saddle_tank", split=14)
        for z in (a + (b - a) * 0.2, a + (b - a) * 0.8):
            m.box("trim", lo - 0.14, y0 - 0.14, z - 0.5, hi + 0.14, y1 + 0.14, z + 0.5, STAINLESS, name="tank_strap", share="sqstrap")
        P.tube(m, "trim", (q * (x1 - 1.6), y1 - 0.2, b - 2.6), (q * (x1 - 1.6), y1 + 0.7, b - 2.6), 0.85, M.chrome, 8, "fuel_cap", "saddlecap")
        for i, yy in enumerate((y0 + 1.6, y0 + 5.0)):
            m.box("trim", *span(q, x1 - 0.1, x1 + 1.3 - i * 0.4)[:1], yy, a + 1.6, span(q, x1 - 0.1, x1 + 1.3 - i * 0.4)[1], yy + 0.5, b - 1.6, {"*": BLACKED, "up": M.tread_plate()}, name="tank_step", split=14)


# ---------------------------------------------------------------- stacks

def stack_top(f, more=0.0):
    return f.size.roof + (9.0 if f.size.heavy else 7.0) + more


def riser(m, f, q, x, z, r, y1, mat, elbow=None):
    """From the engine, under the floor and out to the foot of a stack, and up it."""
    y = low(f)
    z0 = max(f.cowl + 2.0, f.engine + 7.0) if f.flat else f.cowl + 2.0
    s = f.size
    zt = f.bulk + 1.6
    pts = [(q * 4.8, heights(f) + 0.6, f.engine + 5.4), (q * 4.8, y, z0), (q * 4.8, y, zt - 1.6)] + ([(q * 4.8, y, z - 1.6)] if z - zt > 1 else [])
    pipe(m, pts, 0.55, STAINLESS)
    pipe(m, [pts[-1], (q * x, y + 1.6, z), (q * x, s.sill + 3.0 if s.heavy else s.belt - 1.0, z)], 0.62 if r < 1.2 else 0.95, elbow or M.chrome)
    P.tube(m, "trim", (q * x, s.sill + 2.6 if s.heavy else s.belt - 1.4, z), (q * x, y1, z), r, mat, 14, "stack", None)


SLOTS = M.dots((44, 45, 50), [(i / 4, j / 11 + 0.045) for i in range(1, 4) for j in range(11)], 0.24)


def mitred(m, x, y, z, r, mat, out, h=None):
    """The end of a pipe, cut on a slant, and dark inside."""
    n, h = 14, r * 1.15 if h is None else h
    at = lambda i, rr, dy=0.0: (x + rr * math.cos(2 * math.pi * i / n), y + h * (1 - out * math.cos(2 * math.pi * i / n)) + dy, z + rr * math.sin(2 * math.pi * i / n))
    foot = lambda i: (x + r * math.cos(2 * math.pi * i / n), y - 0.05, z + r * math.sin(2 * math.pi * i / n))
    for i in range(n):
        d = (math.cos(2 * math.pi * (i + 0.5) / n), 0, math.sin(2 * math.pi * (i + 0.5) / n))
        m.surface("trim", [foot(i), at(i, r), at(i + 1, r), foot(i + 1)], mat, out=d, back=M.void, name="stack_end", tol=0.6)
        m.rod("trim", at(i, r), at(i + 1, r), 0.12, M.chrome, "stack_rim")
    P.roundel(m, "trim", (x, y + 0.05, z), 1, 1, r * 0.98, M.void, "stack_end")


def exhaust_mitre_stacks(m, f):
    """As thick as drainpipes, chrome from the frame up, and cut on a slant at the top."""
    headers(m, f, STAINLESS, 0.55, (-1, 1))
    (x, z), r = stack_at(f), 1.55 if f.size.heavy else 1.25
    y1 = stack_top(f)
    for q in (-1, 1):
        riser(m, f, q, x, z, r, y1, M.on(M.chrome, M.slats((236, 238, 243), (150, 154, 162), 6.0, 0.25)))
        mitred(m, q * x, y1, z, r, M.chrome, q)


def exhaust_turnout_stacks(m, f):
    """Shielded halfway up, and curled over at the top to blow away behind."""
    headers(m, f, STAINLESS, 0.5, (-1, 1))
    (x, z), s = stack_at(f), f.size
    y1 = stack_top(f, -4.0)
    for q in (-1, 1):
        riser(m, f, q, x, z, 0.95, y1, M.chrome)
        ya = s.belt - 1.0
        P.tube(m, "trim", (q * x, ya, z), (q * x, min(y1 - 5.0, ya + 15.0), z), 1.4, M.on(M.chrome, SLOTS), 12, "stack_shield", None)
        for (y0_, z0_), (y_, z_), last in turnout(y1, z):
            P.tube(m, "trim", (q * x, y0_, z0_), (q * x, y_, z_), 0.95, M.chrome, 12, "stack", None)
        P.roundel(m, "trim", (q * x, y_, z_ + 0.03), 2, 1, 0.8, M.void, "stack_end")


def turnout(y, z):
    """The bend at the top of one: [(from, to, whether that's the end)]."""
    R = 2.6
    at = lambda t: (y + R * math.sin(t), z + R * (1 - math.cos(t)))
    ts = [math.radians(a) for a in (0, 22.5, 45, 67.5, 90)]
    out = [(at(a), at(b), False) for a, b in zip(ts, ts[1:])]
    e = out[-1][1]
    return out + [(e, (e[0], e[1] + 1.4), True)]


def exhaust_single_stack(m, f):
    """One, on the right, black below a dented heat shield, with a flap on top to keep the rain out."""
    headers(m, f, M.flat((104, 88, 78), 0.12), 0.5, (1,))
    (x, z), s = stack_at(f), f.size
    y1 = stack_top(f, -2.0)
    riser(m, f, 1, x, z, 0.9, y1, M.flat((58, 60, 66), 0.10), M.flat((74, 66, 60), 0.12))
    ya = s.belt - 2.0
    P.tube(m, "trim", (x, ya, z), (x, ya + 13.0, z), 1.7, M.flat((66, 68, 74), 0.10), 12, "muffler", None)
    P.tube(m, "trim", (x, ya + 1.0, z), (x, ya + 12.0, z), 1.95, M.on(STAINLESS, SLOTS), 12, "stack_shield", None)
    P.roundel(m, "trim", (x, y1 + 0.02, z), 1, 1, 0.75, M.void, "stack_end")
    m.box("trim", x - 1.0, y1 + 0.2, z - 1.1, x + 1.0, y1 + 0.42, z + 1.0, M.steel, rot=(38, 0, 0), pivot=(x, y1 + 0.2, z + 1.0), name="rain_cap")
    m.box("trim", x - 0.4, y1 - 0.4, z + 0.8, x + 0.4, y1 + 0.5, z + 1.4, M.iron, name="rain_cap")


def exhaust_quad_stacks(m, f):
    """Two each side, one taller than the other. Nobody needs four."""
    headers(m, f, STAINLESS, 0.55, (-1, 1))
    (x, z), r = stack_at(f), 1.2 if f.size.heavy else 1.0
    for q in (-1, 1):
        for i in (0, 1):
            y1 = stack_top(f, 1.0 - 4.0 * i)
            riser(m, f, q, x, z + i * 3.0, r, y1, M.on(M.chrome, M.slats((236, 238, 243), (150, 154, 162), 5.0, 0.25)))
            mitred(m, q * x, y1, z + i * 3.0, r, M.chrome, q)


def stack_ends(f):
    """Where each of those ends, for custom_extras.places."""
    x, z = stack_at(f)
    y1 = stack_top(f, -4.0)
    e = turnout(y1, z)[-1][1]
    r, rq = 1.55 if f.size.heavy else 1.25, 1.2 if f.size.heavy else 1.0
    return {"exhaust_mitre_stacks": [("up", q * x, stack_top(f) + r * 1.15, z) for q in (-1, 1)],
            "exhaust_turnout_stacks": [("back", q * x, e[0], e[1]) for q in (-1, 1)],
            "exhaust_single_stack": [("up", x, stack_top(f, -2.0), z)],
            "exhaust_quad_stacks": [("up", q * x, stack_top(f, 1.0 - 4.0 * i) + rq * 1.15, z + i * 3.0) for i in (0, 1) for q in (-1, 1)]}


def stack_mufflers(f):
    """And where there's room for a muffler on them, for custom_sound.mufflers."""
    x, z = stack_at(f)
    y = f.size.belt + 5.0
    return {"exhaust_mitre_stacks": [("up", q * x, y, z) for q in (-1, 1)], "exhaust_turnout_stacks": [("up", q * x, y, z) for q in (-1, 1)],
            "exhaust_single_stack": [("up", x, y - 0.5, z)], "exhaust_quad_stacks": [("up", q * x, y, z) for q in (-1, 1)]}


# ---------------------------------------------------------------- engines, for the frames with a bay that big

def engine_big_six(m):
    """Fifteen litres, six pots each as big as a bucket, and as tall as a chest of drawers."""
    yellow = coated((214, 158, 34), 0.08)
    inline(m, 6, yellow, coated((196, 144, 30), 0.08), M.flat((40, 41, 45), 0.05), 14.4, 5.8, 1.8, True, names("SIX"))
    for i in range(6):  # injectors' lines, and a filter each end
        z = -5.6 + i * 2.2
        m.rod("trim", (-1.9, 8.1, z), (-3.3, 6.4, z + 0.4), 0.13, M.steel, "injector_line")
    for z in (-4.6, -2.4, 3.4):
        filter_(m, -4.0, 2.0, z, 3.0, 0.95, (236, 238, 240))
    turbo_(m, 3.9, 6.6, 1.6, 1.7)


def filter_(m, x, y, z, h, r, color):
    """A filter hanging from the block by its head."""
    P.tube(m, "trim", (x, y, z), (x, y + h, z), r, M.flat(color, 0.04), 10, "filter", "filter%s%s" % (h, r))
    x0, x1 = sorted((x + math.copysign(r * 0.8, x), math.copysign(1.6, x)))
    m.box("trim", x0, y + h - 0.02, z - r * 0.8, x1, y + h + 0.5, z + r * 0.8, IRON, name="filter_head")


def turbo_(m, x, y, z, r):
    P.tube(m, "trim", (x, y, z - r * 0.4), (x, y, z + r * 0.4), r, CAST, 12, "turbo", None)
    P.tube(m, "trim", (x, y, z + r * 0.4), (x, y, z + r * 1.4), r * 0.42, M.steel, 8, "turbo", None)
    P.tube(m, "trim", (x, y, z + r * 1.4), (x, y, z + r * 2.0), r * 0.86, IRON, 12, "turbo", None)
    m.rod("trim", (x, y - r * 0.5, z + r * 1.7), (x - 1.2, y - 2.0, z + r * 1.7), 0.5, IRON, "turbo_flange")
    pipe(m, [(x, y + r * 0.6, z), (x - 0.6, y + r * 1.1, z - 1.6), (x - 2.4, y + r * 1.0, z - 4.6)], 0.62, POLISH, "charge_pipe")


def engine_long_v8(m):
    """A diesel V8, wide and heavy, with a turbo sitting down in the middle of it."""
    red = coated((176, 38, 34), 0.08)
    vee(m, 8, red, coated((186, 188, 194), 0.07), M.flat((176, 38, 34), 0.05), 10.8, 9.6, 45.0, names("V8"), 1.4, 0)
    P.tube(m, "trim", (0, 6.6, 1.2), (0, 6.6, 2.6), 1.5, CAST, 12, "turbo", None)
    P.tube(m, "trim", (0, 6.6, 2.6), (0, 6.6, 3.8), 0.6, M.steel, 8, "turbo", None)
    P.tube(m, "trim", (0, 6.6, 3.8), (0, 6.6, 4.8), 1.3, IRON, 12, "turbo", None)
    for q in (-1, 1):
        for z in (-3.4, 0.4):
            filter_(m, q * 4.5, 0.7, z, 2.6, 0.9, (236, 238, 240))


def engine_screamer(m):
    """Fires on every turn of the crank, and lets everybody know: a blower down in the valley, and green paint over the oil."""
    green = coated((92, 134, 104), 0.09)
    vee(m, 8, green, green, M.flat((78, 116, 90), 0.05), 10.2, 9.0, 32.0, None, 0.8, 0)
    m.box("trim", -1.9, 5.0, -3.8, 1.9, 7.4, 3.6, M.on(ALU, M.slats((178, 181, 187), (122, 125, 131), 0.75, 0.3)), name="blower")
    m.box("trim", -1.5, 7.4, -2.6, 1.5, 8.0, 2.4, BLACKED, name="blower_intake")
    for x in (-0.9, 0.9):
        P.tube(m, "trim", (x, 6.2, -4.5), (x, 6.2, -3.8), 0.85, M.steel, 8, "blower_gear", "blowgear")
    for q in (-1, 1):
        filter_(m, q * 4.3, 0.5, 2.4, 2.4, 0.85, (236, 184, 36))


def engine_electric_rig(m):
    """Three motors in a row on one shaft, orange cables as thick as your arm, and no noise at all."""
    for i, z in enumerate((-5.6, -1.7, 2.2)):
        motor(m, z, z + 3.3, 3.4, 2.7, 0.0, (150, 153, 160) if i != 1 else (120, 124, 132))
        for q in (-1, 1):
            cable(m, [(q * 1.4, 6.0, z + 1.6), (q * 1.8, 7.0, z + 1.6), (q * 1.2, 7.4, 0.0)], 0.34, M.flat((240, 126, 24), 0.03, edged=False))
    m.box("trim", -2.6, 6.8, -4.0, 2.6, 8.2, 4.0, {"*": M.brushed((206, 209, 216)), "up": M.on(M.brushed((206, 209, 216)), M.letters("1000V", (206, 40, 36)))}, name="inverter")
    m.box("trim", -2.4, 0.2, -5.4, 2.4, 0.8, 5.4, M.iron, name="motor_cradle")


# ---------------------------------------------------------------- behind the engine

def transmission_13_speed(m):
    """Two gearboxes, one behind the other, and a lever with a switch on it to split them."""
    gearbox(m, 8.2, coated((112, 116, 124), 0.09), 5.8, ribs=True)
    m.box("trim", -1.5, 4.3, 3.0, 1.5, 5.0, 8.4, coated((112, 116, 124), 0.09), name="transmission_top")
    m.box("trim", 2.0, 1.2, 4.0, 3.4, 3.4, 7.0, IRON, name="power_takeoff")
    shifter(m, 7.4, 7.4)
    m.box("trim", -0.75, 11.8, 7.4, 0.75, 13.2, 8.7, M.black, name="shift_knob")
    m.box("trim", -0.85, 12.3, 7.7, -0.6, 12.9, 8.2, M.flat((206, 40, 36), 0.03), name="splitter_switch")
    cable(m, [(0.3, 11.8, 8.0), (0.5, 8.0, 8.4), (0.8, 5.0, 8.0)], 0.12, HOSE)


def transmission_auto_bus(m):
    """Six gears and a big wet clutch in one cast lump, with a cooler on its side. It never minds stopping again."""
    gearbox(m, 7.0, ALU, 6.0, ribs=False, pan=True)
    P.tube(m, "trim", (0, 2.7, 1.6), (0, 2.7, 4.0), 2.9, ALU, 14, "torque_converter", None)
    m.box("trim", 2.2, 1.0, 4.4, 3.2, 4.0, 8.0, M.on(M.black, M.slats((62, 64, 70), (28, 29, 32), 0.75, 0.3)), name="oil_cooler")
    m.box("trim", -2.6, 3.6, 5.0, -1.6, 4.8, 7.4, M.black, name="valve_body")
    cable(m, [(-2.1, 4.8, 6.0), (-2.6, 6.0, 4.0), (-1.6, 6.6, 1.4)], 0.14, HOSE)


# ---------------------------------------------------------------- springs and brakes

def suspension_long_haul(m, s):
    """A beam each side to hang the axle from, with a bag of air as big as a drum on the end of it."""
    solid_axle(m, s, 1.05)
    x, h = s.track - 4.8, min(top(s), 4.6)
    k = 1.0 if s.r < 10 else 1.6
    for q in (-1, 1):
        m.rod("trim", (q * x, 1.4, -6.6), (q * x, -1.1, 1.0), (0.42, 0.95), IRON, "trailing_beam")
        m.rod("trim", (q * x, -1.1, 1.0), (q * x, -0.9, 5.4), (0.42, 0.95), IRON, "trailing_beam")
        m.box("trim", q * x - 0.7, 0.4, -7.4, q * x + 0.7, 3.4, -5.8, IRON, name="beam_hanger")
        for d in (-1, 1):
            m.box("trim", q * x - 1.0, -1.8, d * 1.0 - 0.2, q * x + 1.0, 1.3, d * 1.0 + 0.2, M.steel, name="u_bolt")
        for i in range(3):
            P.tube(m, "trim", (q * x, -0.5 + i * (h + 0.3) / 3, 4.2), (q * x, -0.5 + (i + 0.94) * (h + 0.3) / 3, 4.2), 1.75 * k ** 0.5, M.rubber, 12, "air_bag", None)
        P.tube(m, "trim", (q * x, h - 0.2, 4.2), (q * x, h + 0.3, 4.2), 1.85 * k ** 0.5, M.steel, 12, "air_bag_top", None)
        m.rod("trim", (q * (x - 1.3), -0.6, 1.4), (q * (x - 1.8), h, -0.8), 0.42, M.flat((52, 88, 168), 0.05), "shock", square=False)
        cable(m, [(q * x, h + 0.3, 4.2), (q * (x - 1.4), h + 0.7, 3.2), (q * 3.2, 2.6, 2.4)], 0.14, HOSE)
    P.tube(m, "trim", (-2.8, 2.4, 2.6), (2.8, 2.4, 2.6), 0.95, STAINLESS, 10, "air_tank", None)


def brake_air(m):
    """A drum a hand's breadth deep, a can of air to push its shoes apart, and a lever between."""
    drum = M.on(M.flat((84, 78, 72), 0.12), M.slats((96, 88, 80), (66, 60, 55), 1.0, 0.5, vertical=True))
    P.tube(m, "trim", (-1.2, 0, 0), (0.9, 0, 0), 3.05, drum, 16, "brake_drum", "airdrum")
    m.box("trim", 0.9, -2.5, -2.5, 1.1, 2.5, 2.5, M.iron, name="backing_plate")
    P.tube(m, "trim", (1.4, 1.2, 3.4), (1.4, 1.2, 5.0), 1.15, BLACKED, 10, "brake_chamber", "chamber0")
    P.tube(m, "trim", (1.4, 1.2, 5.0), (1.4, 1.2, 6.2), 1.0, BLACKED, 10, "brake_chamber", "chamber1")
    m.ring("trim", (1.4, 1.2, 4.9), 1.0, 1.32, 0.2, 10, M.steel, 2, "brake_chamber", "chamberband")
    m.rod("trim", (1.4, 1.2, 3.4), (1.4, 0.6, 1.4), 0.18, M.steel, "push_rod")
    m.box("trim", 1.1, -0.6, 0.8, 1.7, 1.2, 1.6, M.iron, name="slack_adjuster")
    for i in range(8):
        t = 2 * math.pi * i / 8
        m.box("trim", -1.36, 1.5 * math.cos(t) - 0.2, 1.5 * math.sin(t) - 0.2, -1.1, 1.5 * math.cos(t) + 0.2, 1.5 * math.sin(t) + 0.2, M.steel, name="bolt", share="drumbolt")


# ---------------------------------------------------------------- wheels

def rim_ten_hole(m, r):
    """Polished aluminium with ten round holes and a chrome hat: the back ones dished right in, on a truck."""
    R, h, q = rim(r), D.TREAD[r] / 2, r / 8
    x = -h + 1.15 * q
    barrel(m, r, 1.15, lip=M.chrome)

    def face(F, rgba):
        rr, th = P.polar(F, ZERO)
        rgba[..., :3] = (232 + 16 * np.cos(2 * th + 0.8))[..., None] * np.array([1, 1.0, 1.01])
        seg = 2 * math.pi / 10
        a = (th + seg / 2) % seg - seg / 2
        d = np.hypot(rr * np.cos(a) - R * 0.77, rr * np.sin(a))
        rgba[d < R * 0.135, :3] *= 0.70
        rgba[d < R * 0.10, :3] = (18, 18, 20)
        rgba[np.abs(rr - R * 0.60) < 0.10, :3] *= 0.80
        rgba[np.abs(rr - R * 0.95) < 0.10, :3] *= 0.78
    P.disc(m, "body", ZERO, x, R, face, 0, "face", "rim_face")
    for a, b, k in ((x + 0.1, x - 0.75 * q, 0.33), (x - 0.75 * q, x - 1.3 * q, 0.24)):
        P.tube(m, "trim", (a, 0, 0), (b, 0, 0), R * k, M.chrome, 12, "hub_cap", "hathub%s" % k)
    for i in range(10):
        t = 2 * math.pi * (i + 0.5) / 10
        e = 0.20 * q
        a, b = R * 0.47 * math.cos(t), R * 0.47 * math.sin(t)
        m.box("trim", x - 0.7 * q, a - e, b - e, x + 0.05, a + e, b + e, M.chrome, name="lug_cover", share="lugcover")


def rim_spoke_hub(m, r):
    """Cast in one with its hub: six fat spokes that clamp the rim on with a wedge each. Never quite true."""
    R, h, q = rim(r), D.TREAD[r] / 2, r / 8
    x = -h + 0.7 * q
    barrel(m, r, 0.7, "trim", STAINLESS, STAINLESS)

    def dark(F, rgba):
        rr, _ = P.polar(F, ZERO)
        rgba[..., :3] = 34
        rgba[rr > R * 0.86, :3] = (150, 153, 160)
    P.disc(m, "trim", ZERO, x + 1.1 * q, R, dark, 0, "dark", "rim_face")
    P.tube(m, "body", (x - 0.7 * q, 0, 0), (x + 1.0 * q, 0, 0), R * 0.34, M.brushed((236, 236, 238), 0.05), 12, "spoke_hub", "spokehub")
    P.tube(m, "trim", (x - 1.0 * q, 0, 0), (x - 0.7 * q, 0, 0), R * 0.22, M.flat((196, 38, 36), 0.05), 10, "hub_cap", "oilcap")
    for i in range(6):
        with m.placed((60.0 * i, 0, 0)):
            m.box("body", x - 0.35 * q, R * 0.25, -R * 0.13, x + 0.8 * q, R * 0.86, R * 0.13, M.brushed((236, 236, 238), 0.05), name="wheel_spoke", share="castspoke")
            m.box("trim", x - 0.6 * q, R * 0.72, -R * 0.10, x - 0.1, R * 0.95, R * 0.10, IRON, name="rim_wedge", share="wedge")
            m.box("trim", x - 0.85 * q, R * 0.76, -0.2 * q, x - 0.5 * q, R * 0.76 + 0.4 * q, 0.2 * q, M.steel, name="bolt", share="wedgebolt")


def rim_bus(m, r):
    """Painted steel with a ring of slots, a trim ring, and a hub that comes out to meet you."""
    R, h, q = rim(r), D.TREAD[r] / 2, r / 8
    x = -h + 0.9 * q
    barrel(m, r, 0.9, lip=M.chrome)

    def face(F, rgba):
        rr, th = P.polar(F, ZERO)
        M.brushed((236, 236, 238), 0.04, edged=False)(F, rgba)
        seg = 2 * math.pi / 8
        a = np.abs((th + seg / 2) % seg - seg / 2) / seg
        on = (rr > R * 0.66) & (rr < R * 0.82) & (a < 0.30)
        rgba[on, :3] = (18, 18, 20)
        rgba[np.abs(rr - R * 0.56) < 0.12, :3] *= 0.76
        rgba[np.abs(rr - R * 0.90) < 0.12, :3] *= 0.78
    P.disc(m, "body", ZERO, x, R, face, 0, "face", "rim_face")
    P.tube(m, "trim", (x + 0.1, 0, 0), (x - 0.9 * q, 0, 0), R * 0.30, BLACKED, 12, "hub_cap", "bushub")
    P.tube(m, "trim", (x - 0.9 * q, 0, 0), (x - 1.1 * q, 0, 0), R * 0.20, M.flat((196, 170, 60), 0.05), 10, "hub_cap", "bushubcap")
    for i in range(10):
        t = 2 * math.pi * i / 10
        a, b, e = R * 0.43 * math.cos(t), R * 0.43 * math.sin(t), 0.17 * q
        m.box("trim", x - 0.35 * q, a - e, b - e, x + 0.05, a + e, b + e, M.steel, name="lug_nut", share="nut")


def tread_(kind, half):
    def f(F, rgba):
        wide = F.w < F.h * 0.9
        x = (F.a - F.w / 2) if wide else (F.b - F.h / 2)
        y = F.b if wide else F.a
        ax = np.abs(x)
        q = np.floor(y * S).astype(int)
        k = np.full(F.x.shape, 36.0)
        if kind == "rib":
            for c in (0.2, 0.6):
                k[np.abs(ax - half * c) < 0.22] = 13
            k[(q % 4 == 0) & (ax > half * 0.72)] = 20
        else:
            k[(q % 5 < 2)] = 13
            k[ax < 0.24] = 13
        rgba[..., :3] = (k * (1 + 0.05 * (grain(F.P, 9) - 0.5)))[..., None] * np.array([1, 1, 1.04])
    return f


def tire_highway(m, r):
    """Five straight ribs, and a thin white line round the side: for going a very long way in one direction."""
    R, h, n = rim(r), D.TREAD[r] / 2, round_(r)
    m.ring("trim", ZERO, r - 1.1, r, h - 0.25, n, {"*": M.rubber, "up": tread_("rib", h - 0.25)}, 0, "tire_tread", "tread")
    w = wall(r, R, None, (0.66, 0.74, (206, 206, 200)))
    P.disc(m, "trim", ZERO, -h, r - 0.12, w, R - 0.1, "wall", "tire_wall")
    P.roundel(m, "trim", (h, 0, 0), 0, 1, r - 0.12, w, "tire_wall")


def tire_drive(m, r):
    """Deep square blocks, for the wheels that do the pushing."""
    R, h, n, q = rim(r), D.TREAD[r] / 2, round_(r), max(0.8, r / 8)
    m.ring("trim", ZERO, r - 1.1, r - 0.15, h - 0.2, n, {"*": M.rubber, "up": tread_("block", h - 0.2)}, 0, "tire_tread", "tread")
    w = wall(r, R, (206, 206, 200))
    P.disc(m, "trim", ZERO, -h, r - 0.2, w, R - 0.1, "wall", "tire_wall")
    P.roundel(m, "trim", (h, 0, 0), 0, 1, r - 0.2, w, "tire_wall")
    blocks = M.flat((34, 34, 36), 0.08)
    for i in range(n):
        with m.placed((-360.0 * (i + 0.5) / n, 0, 0)):
            for s_ in (-1, 1):
                m.box("trim", *sorted((s_ * 0.14, s_ * (h - 0.05)))[:1], r - 0.4, -0.62 * q, sorted((s_ * 0.14, s_ * (h - 0.05)))[1], r + 0.22 * q, 0.62 * q, blocks, name="tire_block", share="block%d" % s_)


# ---------------------------------------------------------------- inside

def seat_air_ride(m):
    """High-backed, with an armrest each side, riding on a bellows of its own."""
    hide = M.leather((66, 58, 54), piping=(150, 118, 84))
    P.seat(m, 0, 0, 0, 8.2, depth=7.0, high=13.6, mat=hide, insert=M.leather((124, 90, 62), seam=1.25), rake=13, side=-1, posts=False)
    for q in (-1, 1):
        m.box("trim", q * 4.6 - 0.55, 3.1, -3.4, q * 4.6 + 0.55, 4.0, 2.2, hide, rot=(-4, 0, 0), name="armrest")
        m.box("trim", q * 4.4 - 0.25, 1.6, 1.4, q * 4.4 + 0.25, 3.3, 2.0, M.steel, name="armrest")
    for i in range(3):
        m.box("trim", -2.4 + i * 0.12, -3.2 + i * 0.8, -2.6, 2.4 - i * 0.12, -2.5 + i * 0.8, 1.6, M.rubber, name="seat_bellows")
    m.box("trim", -2.9, -3.6, -3.2, 2.9, -3.1, 2.2, M.iron, name="seat_base")


def seat_bus(m):
    """Green vinyl on bent tube, taped up where somebody picked at it."""
    vinyl = M.on(M.leather((62, 92, 66)), M.dots((206, 208, 204), [(0.78, 0.30)], 0.5))
    m.box("trim", -4.1, -1.7, -4.2, 4.1, 0.0, 2.4, M.leather((62, 92, 66), seam=4.1), name="bus_seat")
    m.box("trim", -4.1, -0.8, 1.9, 4.1, 9.6, 3.6, {"*": M.leather((62, 92, 66)), "north": vinyl}, rot=(9, 0, 0), pivot=(0, 0, 2.6), name="bus_seat_back")
    for q in (-1, 1):
        for z in (-3.4, 1.8):
            m.rod("trim", (q * 3.6, -4.6, z), (q * 3.6, -1.7, z), 0.22, M.steel, "seat_leg", square=False)
    m.rod("trim", (-3.6, 9.7, 4.6), (3.6, 9.7, 4.6), 0.24, M.steel, "grab_rail", square=False)


def seat_coach(m):
    """Deep, soft and patterned, with a white cloth over the headrest, a footrest, and a net for your book."""
    def pattern(F, rgba):
        M.cloth((48, 58, 104), (42, 50, 92), 0.5)(F, rgba)
        i, j = np.floor(F.a / 0.75).astype(int), np.floor(F.b / 0.75).astype(int)
        on = (i * 7 + j * 13) % 11
        rgba[on == 0, :3], rgba[on == 5, :3], rgba[on == 8, :3] = (206, 66, 58), (226, 178, 60), (62, 150, 170)
    P.seat(m, 0, 0, 0, 7.8, depth=6.8, high=13.2, mat=M.cloth((48, 58, 104), (42, 50, 92), 0.5), insert=pattern, rake=14, head=False, belt=False)
    with m.placed((14, 0, 0), (0, -0.6, 1.8)):
        m.box("trim", -3.0, 10.6, 0.6, 3.0, 14.0, 2.7, {"*": pattern, "north": M.cloth((236, 236, 232), (222, 222, 218), 0.5), "up": M.cloth((236, 236, 232), (222, 222, 218), 0.5)}, name="headrest")
        m.box("trim", -2.8, 3.0, 2.6, 2.8, 6.0, 2.9, M.mesh((30, 32, 40), (92, 96, 108), 0.75), name="seat_net")
    m.box("trim", 3.9, 2.4, -3.0, 4.7, 3.2, 2.0, M.black, name="armrest")
    m.rod("trim", (-3.0, -3.8, 4.2), (3.0, -3.8, 4.2), 0.28, M.steel, "footrest", square=False)


def wheel_rig(m):
    """Nearly as wide as your shoulders, laid flat, with four thin chrome spokes and a knob to spin it by."""
    P.steering(m, 0, 0, 0, 4.0, tilt=42, mat=M.wood((104, 58, 32)), spokes=(45, 135, 225, 315), hub=M.chrome)
    t = math.radians(42)
    a = math.radians(150)
    x, y = 4.0 * math.cos(a), 4.0 * math.sin(a)
    P.tube(m, "trim", (x, y * math.cos(t) + 0.2, -y * math.sin(t) + 0.3), (x, y * math.cos(t) + 1.0, -y * math.sin(t) + 1.2), 0.62, M.flat((236, 232, 220), 0.04), 8, "spinner_knob", "spinner")


def wheel_bus(m):
    """Big, thin and black, with the horn in the middle, set like a tabletop."""
    P.steering(m, 0, 0, 0, 4.3, tilt=54, mat=M.black, spokes=(20, 160, 270), hub=M.flat((206, 178, 60), 0.05))


def dash_rig(m, s):
    """Wrapped round the driver: walnut, a wall of chrome-ringed dials, rows of switches, and two big knobs for the brakes."""
    from custom_inside import dial, driver, slab
    x, y = slab(m, s, M.leather((58, 44, 38)), M.leather((44, 34, 30)))
    d = driver(s)
    walnut = M.wood((116, 66, 34))
    k = min(1.0, s.W / 15)
    a, b = d - 5.0 * k, min(d + 9.4 * k, x - 1.0)
    a = max(a, -x + 0.3)
    m.box("trim", a, y - 4.0, 4.1, b, y + 0.1, 4.5, walnut, name="wood_panel", split=15)
    m.box("trim", b - 0.2, y - 5.0, 4.0, b + 3.4 * k, y - 0.2, 4.9, walnut, rot=(0, 24, 0), pivot=(b, y, 4.3), name="wood_panel")
    for dx in (-1.9, 1.9):
        P.tube(m, "trim", (d + dx * k, y - 1.5, 4.4), (d + dx * k, y - 1.5, 4.8), 1.45 * k, M.chrome, 12, "dial", "bigdial")
        P.roundel(m, "lights", (d + dx * k, y - 1.5, 4.85), 2, 1, 1.2 * k, dial, "dial")
    n = int((b - d - 3.8 * k) / (1.55 * k))
    for i in range(n):
        for j in (0, 1):
            cx, cy = d + (4.4 + i * 1.55) * k, y - 0.9 - j * 1.6 * k
            P.tube(m, "trim", (cx, cy, 4.4), (cx, cy, 4.65), 0.68 * k, M.chrome, 8, "dial", "smalldial")
            P.roundel(m, "lights", (cx, cy, 4.7), 2, 1, 0.52 * k, dial, "dial")
    for i in range(int((b - a - 1.0) / 0.9)):
        m.box("trim", a + 0.8 + i * 0.9 - 0.14, y - 3.7, 4.45, a + 0.8 + i * 0.9 + 0.14, y - 3.1, 4.95, M.chrome, rot=(16, 0, 0), name="toggle", share="toggle")
    for dx, c in ((0.9, (236, 190, 40)), (2.4, (206, 40, 36))):
        m.box("trim", b + dx * k - 0.5 * k, y - 3.4, 4.4, b + dx * k + 0.5 * k, y - 2.4, 5.7 - dx * 0.3, M.flat(c, 0.04), rot=(0, 24, 0), pivot=(b, y, 4.3), name="brake_knob")
    m.box("trim", min(b + 3.6 * k, x - 3.0), y - 3.0, 4.1, x - 0.6, y - 0.8, 4.4, walnut, name="glove_box")


def dash_bus(m, s):
    """A steel console with a speedometer, a door lever, a panel of lit switches, and a box for the fares."""
    from custom_inside import dial, driver, slab
    grey = M.flat((92, 96, 104), 0.05)
    x, y = slab(m, s, grey, M.flat((70, 73, 80), 0.05), z1=3.6)
    d = driver(s)
    k = min(1.0, s.W / 15)
    m.box("trim", max(d - 4.6 * k, -x + 0.2), y - 3.2, 3.4, d + 4.6 * k, y + 1.2, 4.3, grey, rot=(-10, 0, 0), name="console")
    P.tube(m, "trim", (d, y - 0.8, 4.3), (d, y - 0.8, 4.7), 1.7 * k, M.black, 12, "dial", "busdial")
    P.roundel(m, "lights", (d, y - 0.8, 4.76), 2, 1, 1.45 * k, dial, "dial")
    for i in range(6):
        for j in (0, 1):
            q = -1 if i < 3 else 1
            cx = d + q * (2.5 + (i % 3) * 0.85) * k
            m.box("lights", cx - 0.3 * k, y - 0.6 - j * 1.1, 4.25, cx + 0.3 * k, y + 0.1 - j * 1.1, 4.6, (M.glow_amber, M.glow_red, M.flat((70, 210, 90), 0.02), M.flat((90, 170, 255), 0.02))[(i + j) % 4], name="lit_switch")
    # the lever that works the door
    m.rod("trim", (d + 5.4 * k, y - 0.6, 3.0), (d + 6.6 * k, y + 1.0, 5.6), 0.24, M.chrome, "door_lever", square=False)
    m.box("trim", d + 6.2 * k, y + 0.8, 5.2, d + 7.2 * k, y + 1.7, 6.1, M.black, name="door_lever")
    # and the fare box
    xf = min(x - 3.4, d + 12.0 * k)
    m.box("trim", xf - 1.5 * k, y - 3.4, 3.4, xf + 1.5 * k, y + 2.6 * k, 5.6, M.brushed((150, 153, 160)), name="fare_box")
    m.box("trim", xf - 1.1 * k, y + 0.4, 5.5, xf + 1.1 * k, y + 2.2 * k, 5.75, M.glass((150, 170, 180), 150), name="fare_box")
    m.box("trim", xf - 0.7 * k, y + 2.6 * k, 4.0, xf + 0.7 * k, y + 3.0 * k, 5.0, {"*": M.black, "up": M.slats((60, 62, 68), (12, 12, 14), 0.75, 0.4)}, name="fare_box")


# ---------------------------------------------------------------- on a bus's side; zero is where it's bolted on, on the left

def stop_sign(F, rgba):
    x, y = F.a - F.w / 2, F.b - F.h / 2
    R = F.h / 2
    d = np.maximum(np.maximum(np.abs(x), np.abs(y)), (np.abs(x) + np.abs(y)) / math.sqrt(2))
    rgba[..., :3] = (198, 28, 32)
    rgba[(d > R * 0.86), :3] = (240, 240, 240)
    rgba[..., 3] = np.where(d > R * 0.985, 0, 255)


def stop_sign_letters(F, rgba):
    stop_sign(F, rgba)
    keep = rgba[..., 3].copy()
    M.letters("STOP", (240, 240, 240))(F, rgba)
    rgba[..., 3] = keep


def stoparm(lit):
    def f(m):
        # (built folded flat against the side, its hinge at zero: the game swings what's on the leaf bones out)
        m.box("trim", -0.5, -1.6, -0.6, 0.2, 1.6, 0.6, BLACKED, name="arm_hinge")
        P.tube(m, "trim", (-0.5, -2.0, 0), (-0.5, 2.0, 0), 0.4, M.steel, 8, "arm_hinge", "armpin")
        for y in (-0.9, 0.9):
            m.rod("leaf_trim", (-0.6, y, 0.2), (-0.6, y, 3.4), (0.2, 0.3), BLACKED, "stop_arm")
        for x, d in ((-0.86, -1), (-0.62, 1)):
            m.panel("leaf_trim", [(x, -3.6, 3.0), (x, 3.6, 3.0), (x, 3.6, 10.2), (x, -3.6, 10.2)], stop_sign_letters, out=(d, 0, 0), name="stop_sign")
        if lit:
            for y in (-2.5, 2.5):
                for x, d in ((-1.05, -1), (-0.45, 1)):
                    P.tube(m, "leaf_trim", (-0.74, y, 6.6), (x, y, 6.6), 0.72, BLACKED, 8, "warning_lamp", "armlamp")
                    P.roundel(m, "leaf_lights", (x + d * 0.04, y, 6.6), 0, d, 0.56, M.lens((226, 28, 28), core=(255, 130, 110)), "warning_lamp")
    return f


SPLIT = {"front_": "front", "grille_": "front", "lights_": "front", "hood_": "front", "fenders_": "front", "bumper_front_": "front", "bumper_rear_": "rear", "taillights_": "rear",
         "windshield_": "cabin", "door_": "door", "skirts_": "cabin", "roofext_": "size", "dash_": "size", "exhaust_": "frame", "rim_": "wheel", "tire_": "wheel", "suspension_": "axle",
         "mirror_": "one", "engine_": "one", "transmission_": "one", "brake_": "one", "seat_": "one", "wheel_": "one", "cab_": "cabin",
         "tank_": "rear:h", "sleeper_": "rear:h", "rear_deck": "rear:h", "rear_school": "rear:b", "rear_coach": "rear:b"}
OTHERS = ("cab_back", "stop_sign")
PARTS = {k: (kind, v) for start, kind in SPLIT.items() for k, v in list(globals().items())
         if k.startswith(start) and callable(v) and getattr(v, "__module__", "") == __name__ and k not in OTHERS}
PARTS |= {k: ("front", globals()[k]) for k in ("lights_pod", "lights_swept", "lights_stacked")} | {k: ("rear", globals()[k]) for k in ("taillights_bus", "taillights_rig")}
PARTS |= {"fenders_sweep_rear": ("rear", rear_sweep), "stoparm_sign": ("one", stoparm(False)), "stoparm_lit": ("one", stoparm(True))}
