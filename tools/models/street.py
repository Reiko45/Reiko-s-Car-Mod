"""What stands along a road: poles, lamps, traffic lights, signs, the bus stop and its shelter, bins, hydrants, cones, meters,
mailboxes and race flags."""
import math

import numpy as np

import mats as M
import parts as P
from body import Body
from blockkit import CONCRETE, DARK, GALV, HAZ, STEEL, Block, T, cab, face, glow_text, paper, piece, pole, screws, turn

RUB = M.rubber


def street_pole():
    m = Block("street_pole", "Street Pole")
    pole(m, 0, 0, 0, 16, 1.4, GALV, 10, "pole", "pole")
    pole(m, 0, 0, 7.4, 8.6, 1.6, M.flat((128, 132, 138), 0.06), 10, "band", "band")
    return m


def lamp(on):
    m = Block("street_lamp_on" if on else "street_lamp", "Street Lamp")
    pole(m, 0, 0, 0, 4.4, 1.4, GALV, 10, "pole", "pole")
    turn(m, 0, 0, [(3.4, 1.9), (4.6, 1.9), (5.2, 1.2), (5.6, 0.05)], 10, DARK, "cap")
    # the arm, sweeping up and out, with a stay under it
    pts = [(0, 3.9, -1.0), (0, 4.6, -2.6), (0, 4.9, -4.6)]
    for a, b in zip(pts, pts[1:]):
        m.rod(T, a, b, (0.75, 0.7), GALV, "arm")
    m.rod(T, (0, 1.6, -1.2), (0, 4.0, -3.4), 0.35, GALV, "stay")
    m.box(T, -1.0, 0.9, -1.9, 1.0, 2.2, -1.1, DARK, name="stay_foot")
    # a flat, rounded head with cooling fins, its lamp behind a lens
    k = lambda z, w, h: (z, [(w * 0.8, 2.6), (w, 2.9), (w, 3.3), (w * 0.72, 3.4 + h), (0, 3.5 + h)])
    secs = [k(-12.8, 1.7, 0.1), k(-11.6, 2.9, 0.4), k(-7.6, 3.1, 0.7), k(-5.0, 2.0, 1.2), k(-3.8, 1.1, 1.3)]
    m.loft(T, secs, [DARK] * 4, name="head", out=(0, 1, 0))
    b = Body(m, secs)
    b.cap(-12.8, DARK, T, name="head")
    b.cap(-3.8, DARK, T, name="head", out=(0, 0, 1))
    m.panel(T, [(s * w * 0.8, 2.6, z) for s, row in ((1, ((-12.8, 1.7), (-11.6, 2.9), (-7.6, 3.1), (-5.0, 2.0), (-3.8, 1.1))), (-1, ((-3.8, 1.1), (-5.0, 2.0), (-7.6, 3.1), (-11.6, 2.9), (-12.8, 1.7)))) for z, w in row], DARK, out=(0, -1, 0), name="head_floor", grow=0.0)
    for i in range(5):
        m.box(T, -1.5, 3.7, -10.9 + i * 0.95, 1.5, 4.5, -10.65 + i * 0.95, DARK, name="fin")
    P.tube(m, T, (0, 4.0, -6.0), (0, 5.1, -6.0), 0.55, M.flat((44, 60, 90), 0.03), 8, "light_sensor")
    glass = M.lens((255, 244, 206), ribs=0.5) if on else M.lens((196, 200, 204), ribs=0.5)
    m.box("lights" if on else T, -1.9, 2.25, -11.6, 1.9, 2.62, -6.4, glass, name="lens")
    return m


# ---------------------------------------------------------------- traffic lights

def traffic_light(state):
    m = Block("traffic_light_" + state, "Traffic Light")
    pole(m, 0, 0, 0, 0.6, 1.2, DARK, 10, "clamp")
    case = M.flat((38, 40, 44), 0.05)
    # a backplate with a yellow edge
    def back(F, rgba):
        case(F, rgba)
        e = np.minimum(4.0 - np.abs(F.x), np.minimum(F.y, 16.0 - F.y))
        rgba[e < 0.55, :3] = (242, 200, 40)
    m.box(T, -4.0, 0.0, 2.05, 4.0, 16.0, 2.45, {"*": M.flat((214, 174, 30), 0.03), "north": back, "south": case}, name="backplate")
    for i, (name, c) in enumerate((("green", (40, 220, 110)), ("yellow", (255, 190, 40)), ("red", (255, 58, 48)))):
        y = 2.95 + i * 5.05
        cab(m, -2.9, 2.9, y - 2.4, y + 2.4, -1.9, 2.05, 0.7, case, name="housing", bottom=True)
        m.box(T, -3.2, y - 1.6, 0.4, -2.85, y + 1.6, 1.2, M.black, name="door_hinge")
        P.roundel(m, T, (2.3, y - 1.9, -1.95), 2, -1, 0.3, M.flat((120, 124, 130), 0.03), "latch", "latch")
        on = name == state

        def dotted(F, rgba, c=np.array(c), on=on, y=y):
            r = np.hypot(F.x, F.y - y)
            grid = (np.mod(F.x * 4 + 0.5, 2) < 1) & (np.mod(F.y * 4 + 0.5, 2) < 1)
            base = c * (0.92 if on else 0.2)
            k = np.where(grid, 1.22, 0.86) * (1.1 - 0.12 * r)
            rgba[..., :3] = np.clip(base * k[..., None], 0, 255)
            if on:
                rgba[r < 0.8, :3] = np.clip(c * 0.5 + 140, 0, 255)
        P.roundel(m, T, (0, y, -1.94), 2, -1, 2.05, M.black, "lens_rim", "lens_rim")
        P.roundel(m, "lights" if on else T, (0, y, -1.99), 2, -1, 1.75, dotted, "lens_" + name)
        # a tunnel visor: open below, longest at the top
        n = 7
        for j in range(n):
            t0, t1 = [math.radians(-125 + 250 * (j + q) / n) for q in (0, 1)]
            L = lambda t: 1.3 + 1.7 * (0.5 + 0.5 * math.cos(t))
            q = lambda t, z: (2.05 * math.sin(t), y + 2.05 * math.cos(t), z)
            m.panel(T, [q(t0, -1.9), q(t1, -1.9), q(t1, -1.9 - L(t1)), q(t0, -1.9 - L(t0))], case, out=(math.sin((t0 + t1) / 2), math.cos((t0 + t1) / 2), 0), name="visor", grow=0.05)
    return m


# ---------------------------------------------------------------- signs

def sign_post(m, top=16.0):
    """A punched steel post, set back behind the sign."""
    def punched(F, rgba):
        GALV(F, rgba)
        u = F.x if abs(F.n[2]) > 0.5 else F.z
        rgba[(np.abs(u) < 0.28) & (np.abs(np.mod(F.y, 1.5) - 0.75) < 0.28), :3] = (58, 60, 64)
    m.box(T, -0.85, 0.0, -0.75, 0.85, top, 0.75, punched, name="post", split=16)


def stop_sign():
    m = Block("stop_sign", "Stop Sign")
    sign_post(m)
    R, k = 7.0, math.tan(math.pi / 8)
    octo = [(R * k, -R), (R, -R * k), (R, R * k), (R * k, R), (-R * k, R), (-R, R * k), (-R, -R * k), (-R * k, -R)]
    cy = 9.0
    red, white = np.array((192, 28, 34)), (240, 240, 236)

    def front(F, rgba):
        a, b = np.abs(F.x), np.abs(F.y - cy)
        d = np.maximum(np.maximum(a, b), (a + b) / math.sqrt(2))
        rgba[..., :3] = red * (1 + 0.03 * np.mod(np.floor(F.a * 4) + np.floor(F.b * 4), 2))[..., None]
        rgba[(d > R - 0.75) & (d < R - 0.25), :3] = white
    s = M.Sheet("xy", -7, 2, 7, 16)
    s.read, s.about = True, 0.0
    s.text(0.0, cy, "STOP", white, 0.49, bold=True)
    m.panel(T, [(a, cy + b, -1.6) for a, b in octo], M.on(front, s), out=(0, 0, -1), along=(1, 0, 0), name="plate", grow=0.0)
    m.panel(T, [(a, cy + b, -1.2) for a, b in octo], GALV, out=(0, 0, 1), along=(1, 0, 0), name="plate_back", grow=0.0)
    for (a, b), (c, e) in zip(octo, octo[1:] + octo[:1]):
        m.panel(T, [(a, cy + b, -1.6), (c, cy + e, -1.6), (c, cy + e, -1.2), (a, cy + b, -1.2)], M.flat((214, 216, 220), 0.03), out=(a + c, b + e, 0), name="plate_edge", grow=0.0)
    for y in (4.4, 13.6):
        m.box(T, -2.4, y - 0.45, -1.2, 2.4, y + 0.45, -0.75, GALV, name="bracket")
        P.roundel(m, T, (0, y, -1.66), 2, -1, 0.35, M.flat((190, 194, 200), 0.03), "bolt", "bolt")
        P.tube(m, T, (0, y, 0.7), (0, y, 1.15), 0.42, M.iron, 6, "nut", "nut")
    return m


def speed_sign():
    m = Block("speed_sign", "Speed Sign")
    sign_post(m)
    white, ink = (240, 240, 236), (20, 20, 22)

    def front(F, rgba):
        a, b = 6.0 - np.abs(F.x), np.minimum(F.y - 3.0, 16.0 - F.y)
        rgba[..., :3] = np.array(white) * (1 - 0.025 * np.mod(np.floor(F.a * 4) + np.floor(F.b * 4), 2))[..., None]
        d = np.minimum(np.minimum(a, b), (a + b - 0.9) / 1.2)
        rgba[(d > 0.35) & (d < 0.8), :3] = ink
    s = M.Sheet("xy", -6, 3, 6, 16)
    s.read, s.about = True, 0.0
    s.text(0.0, 13.35, "SPEED", ink, 0.29, bold=True)
    s.text(0.0, 10.65, "LIMIT", ink, 0.29, bold=True)
    r = 0.8
    ring = [(-6 + r, 3), (6 - r, 3), (6, 3 + r), (6, 16 - r), (6 - r, 16), (-6 + r, 16), (-6, 16 - r), (-6, 3 + r)]
    m.panel(T, [(a, b, -2.0) for a, b in ring], M.on(front, s), out=(0, 0, -1), along=(1, 0, 0), name="plate", grow=0.0)
    m.panel(T, [(a, b, -1.6) for a, b in ring], GALV, out=(0, 0, 1), along=(1, 0, 0), name="plate_back", grow=0.0)
    for (a, b), (c, e) in zip(ring, ring[1:] + ring[:1]):
        m.panel(T, [(a, b, -2.0), (c, e, -2.0), (c, e, -1.6), (a, b, -1.6)], M.flat((214, 216, 220), 0.03), out=(a + c, b + e - 19, 0), name="plate_edge", grow=0.0)
    for y in (4.6, 14.6):
        m.box(T, -2.0, y - 0.45, -1.6, 2.0, y + 0.45, -0.75, GALV, name="bracket")
        P.tube(m, T, (0, y, 0.7), (0, y, 1.15), 0.42, M.iron, 6, "nut", "nut")
    return m


def bus_art(s, c, white, y):
    """A little bus, facing left."""
    s.rect(-3.6, y - 1.7, 3.6, y + 2.0, white)
    s.rect(-3.2, y + 2.0, 3.2, y + 2.4, white)
    for i in range(4):
        s.rect(-3.0 + i * 1.65, y + 0.2, -1.7 + i * 1.65, y + 1.5, c)
    s.rect(-3.6, y - 0.9, -3.1, y - 0.4, (250, 200, 60))
    for x in (-2.0, 2.0):
        s.disc(x, y - 1.8, 0.95, c)
        s.disc(x, y - 1.8, 0.6, white)


def bus_stop_sign():
    m = Block("bus_stop_sign", "Bus Stop Sign")
    BLUE, WHITE = (28, 92, 184), (240, 242, 244)
    turn(m, 0, 0, [(0, 2.2), (0.35, 2.2), (0.7, 1.2), (1.3, 0.9)], 10, DARK, "foot")
    pole(m, 0, 0, 0.6, 31.0, 0.75, GALV, 10, "pole", "bpole")
    turn(m, 0, 0, [(30.6, 1.0), (31.2, 1.0), (31.5, 0.6), (31.6, 0.05)], 10, DARK, "cap")
    r = 1.0

    def plate(x, y0, y1, z0, z1, mat, back, name, r=r):
        ring = [(-x + r, y0), (x - r, y0), (x, y0 + r), (x, y1 - r), (x - r, y1), (-x + r, y1), (-x, y1 - r), (-x, y0 + r)]
        m.panel(T, [(a, b, z0) for a, b in ring], mat, out=(0, 0, -1), along=(1, 0, 0), name=name, grow=0.0)
        m.panel(T, [(a, b, z1) for a, b in ring], back, out=(0, 0, 1), along=(1, 0, 0), name=name + "_back", grow=0.0)
        for (a, b), (c, e) in zip(ring, ring[1:] + ring[:1]):
            m.panel(T, [(a, b, z0), (c, e, z0), (c, e, z1), (a, b, z1)], M.flat((214, 216, 220), 0.03), out=(a + c, b + e - y0 - y1, 0), name=name + "_edge", grow=0.0)
    s = M.Sheet("xy", -6, 17.5, 6, 31)
    s.read, s.about = True, 0.0
    bus_art(s, BLUE, WHITE, 26.4)
    s.text(0.0, 21.9, "BUS", WHITE, 0.36, bold=True)
    s.text(0.0, 19.2, "STOP", WHITE, 0.3, bold=True)

    def blue(F, rgba):
        rgba[..., :3] = np.array(BLUE) * (1 + 0.03 * np.mod(np.floor(F.a * 4) + np.floor(F.b * 4), 2))[..., None]
        a, b = 6.0 - np.abs(F.x), np.minimum(F.y - 17.5, 31.0 - F.y)
        d = np.minimum(np.minimum(a, b), (a + b - 1.0) / 1.2)
        rgba[(d > 0.3) & (d < 0.7), :3] = WHITE
    plate(6.0, 17.5, 31.0, -1.0, -0.65, M.on(blue, s), M.on(blue, s), "plate")
    plate(5.0, 15.5, 17.25, -0.9, -0.6, M.flat((240, 240, 236), 0.02), GALV, "strip", 0.4)
    # the timetable, in a glazed case
    m.box(T, -2.9, 6.8, -1.6, 2.9, 15.2, -0.7, M.flat((52, 54, 59), 0.05), name="timetable_case", split=20)

    def table(F, rgba):
        rgba[..., :3] = (244, 244, 240)
        rgba[F.y > 13.6, :3] = BLUE
        rows = np.mod(F.y, 0.75) < 0.26
        for x0 in (-2.0, -0.7, 0.6):
            rgba[rows & (F.x > x0) & (F.x < x0 + 0.85) & ((F.y < 9.0) | ((F.y > 12.5) & (F.y < 13.2))), :3] = (130, 138, 150)
        glare = (np.mod(F.x + F.y * 0.7, 9.0) < 0.9)
        rgba[glare, :3] = np.clip(rgba[glare, :3] * 0.7 + 85, 0, 255)
    face(m, -2.4, 2.4, 7.3, 14.7, -1.75 + 0.0, table, name="timetable")
    m.box(T, -2.9, 6.8, -1.75, -2.4, 15.2, -1.55, M.black, name="timetable_rim")
    m.box(T, 2.4, 6.8, -1.75, 2.9, 15.2, -1.55, M.black, name="timetable_rim")
    m.box(T, -2.4, 14.7, -1.75, 2.4, 15.2, -1.55, M.black, name="timetable_rim")
    m.box(T, -2.4, 6.8, -1.75, 2.4, 7.3, -1.55, M.black, name="timetable_rim")
    for y in (8.4, 13.6, 20.0, 28.6):
        pole(m, 0, 0, y - 0.4, y + 0.4, 1.0, M.iron, 10, "clamp", "bclamp")
    return m


# ---------------------------------------------------------------- the bus shelter: three wide, two high

FR = M.flat((58, 61, 67), 0.05)
SLAT = M.wood((168, 116, 66))


def pane_mat(F, rgba):
    M.glass((150, 184, 196), 70, seal=0.0, streak=True)(F, rgba)


def shelter_common(m, slot, upper):
    y1 = 13.0 if upper else 16.0
    y0 = 0.0 if upper else 1.5
    # the back wall: a post at each joint, glass in clips
    m.box(T, -8.0, 0.0, 6.4, -7.1, y1, 7.8, FR, name="post", split=16)
    if slot == 0:
        m.box(T, 7.1, 0.0, 6.4, 8.0, y1, 7.8, FR, name="post", split=16)
    x1 = 7.1 if slot == 0 else 8.0
    m.panel(T, [(-7.1, y0, 7.1), (x1, y0, 7.1), (x1, y1, 7.1), (-7.1, y1, 7.1)], pane_mat, out=(0, 0, 1), along=(1, 0, 0), name="glass", grow=0.0)
    end = 1 if slot == 0 else -1 if slot == 2 else 0
    if end:
        a, d = sorted((end * 7.0, end * 8.0))
        m.box(T, a, 0.0, -7.6, d, y1, -6.4, FR, name="front_post", split=16)
        m.panel(T, [(end * 7.5, y0, -6.4), (end * 7.5, y0, 6.4), (end * 7.5, y1, 6.4), (end * 7.5, y1, -6.4)], pane_mat, out=(end, 0, 0), along=(0, 0, 1), name="glass", grow=0.0)
    for y in ((2.4, 11.0) if upper else (3.4, 13.6)):
        for x in ([-6.9] + ([6.9 - 0.4] if slot == 0 else [])):
            m.box(T, x - 0.2, y - 0.5, 6.85, x + 0.6, y + 0.5, 7.35, M.chrome, name="glass_clip")
    if not upper:
        m.box(T, -8.0, 0.0, 6.2, 8.0, 1.5, 7.9, FR, name="rail", split=16)
        # frosted dots along the glass so nobody walks into it
        def dots(F, rgba):
            a = F.x if abs(F.n[2]) > 0.5 else F.z
            r = np.hypot(np.mod(a, 2.0) - 1.0, F.y - 11.65)
            rgba[..., :3] = (236, 242, 244)
            rgba[..., 3] = np.where(r < 0.6, 255, 0)
        m.panel(T, [(-7.0, 10.9, 7.16), (x1 - 0.1, 10.9, 7.16), (x1 - 0.1, 12.3, 7.16), (-7.0, 12.3, 7.16)], dots, out=(0, 0, 1), along=(1, 0, 0), name="glass_dots", grow=0.0)
        if end:
            m.box(T, a, 0.0, -6.4, d, 1.5, 6.4, FR, name="end_rail", split=16)
        # the bench: three slats on cast feet
        for i, z in enumerate((2.0, 3.5, 5.0)):
            m.box(T, -8.0, 6.5, z - 0.6, 8.0, 7.3, z + 0.6, SLAT, name="seat_slat", split=16)
        for x in (-5.4, 5.4):
            m.rod(T, (x, 0.3, 2.0), (x, 6.2, 2.6), (0.5, 0.45), FR, "leg")
            m.rod(T, (x, 0.3, 5.2), (x, 6.2, 4.6), (0.5, 0.45), FR, "leg")
            m.box(T, x - 0.6, 5.9, 1.4, x + 0.6, 6.55, 5.6, FR, name="seat_bracket")
            m.box(T, x - 0.8, 0.0, 1.4, x + 0.8, 0.5, 5.8, FR, name="leg_foot")
        for x in ((0.0,) if slot == 1 else ()):
            m.rod(T, (x, 7.3, 1.8), (x, 10.0, 2.0), 0.35, FR, "armrest")
            m.rod(T, (x, 10.0, 2.0), (x, 10.0, 5.4), 0.4, FR, "armrest")
            m.rod(T, (x, 10.0, 5.4), (x, 7.3, 5.6), 0.35, FR, "armrest")
    else:
        m.box(T, -8.0, 13.0, 6.2, 8.0, 14.0, 7.9, FR, name="top_rail", split=16)
        if end:
            m.box(T, a, 13.0, -6.4, d, 14.0, 6.4, FR, name="end_top", split=16)
        # a thin roof, sloping back to a gutter, with a lit sign along the front
        roof = M.flat((70, 74, 81), 0.06)
        m.panel(T, [(-8, 15.4, -9.8), (8, 15.4, -9.8), (8, 14.9, 8.0), (-8, 14.9, 8.0)], M.on(roof, seams), out=(0, 1, 0), along=(1, 0, 0), name="roof", grow=0.0)
        m.panel(T, [(-8, 14.0, -9.8), (8, 14.0, -9.8), (8, 14.0, 8.0), (-8, 14.0, 8.0)], M.flat((214, 217, 221), 0.03, edged=False), out=(0, -1, 0), along=(1, 0, 0), name="ceiling", grow=0.0)
        m.panel(T, [(-8, 14.0, 8.0), (8, 14.0, 8.0), (8, 14.9, 8.0), (-8, 14.9, 8.0)], roof, out=(0, 0, 1), along=(1, 0, 0), name="roof_edge", grow=0.0)
        if end:
            m.panel(T, [(end * 8, 14.0, -9.8), (end * 8, 14.0, 8.0), (end * 8, 14.9, 8.0), (end * 8, 15.4, -9.8)], roof, out=(end, 0, 0), name="roof_edge", grow=0.0)
        BLUE = (28, 92, 184)

        def header(F, rgba):
            rgba[..., :3] = np.array(BLUE) * (1 + 0.03 * np.mod(np.floor(F.a * 4), 2))[..., None]
            rgba[(F.y > 15.0) | (F.y < 11.4), :3] = (232, 234, 238)
        m.panel(T, [(-8, 11.0, -9.75), (8, 11.0, -9.75), (8, 15.4, -9.75), (-8, 15.4, -9.75)], header, out=(0, 0, -1), along=(1, 0, 0), name="header", grow=0.0)
        m.panel(T, [(-8, 11.0, -8.75), (8, 11.0, -8.75), (8, 14.0, -8.75), (-8, 14.0, -8.75)], M.flat((214, 217, 221), 0.03, edged=False), out=(0, 0, 1), along=(1, 0, 0), name="header_back", grow=0.0)
        m.panel(T, [(-8, 11.0, -9.75), (8, 11.0, -9.75), (8, 11.0, -8.75), (-8, 11.0, -8.75)], roof, out=(0, -1, 0), along=(1, 0, 0), name="header_foot", grow=0.0)
        if end:
            m.panel(T, [(end * 8, 11.0, -9.75), (end * 8, 11.0, -8.75), (end * 8, 14.0, -8.75), (end * 8, 14.0, -9.75)], M.flat(BLUE, 0.03), out=(end, 0, 0), name="header_end", grow=0.0)
        m.box(T, -6.4, 13.5, -4.4, 6.4, 14.0, -1.6, M.flat((150, 154, 160), 0.05), name="lamp_tray")
        m.box("lights", -6.0, 13.3, -4.0, 6.0, 13.6, -2.0, M.lens((250, 250, 240), ribs=0.0), name="lamp")


def seams(F, rgba):
    rgba[np.abs(np.mod(F.x + 8, 4.0) - 2.0) < 0.14, :3] *= 1.2


def shelter_item():
    """The whole shelter, for the inventory."""
    m = Block("bus_shelter", "Bus Shelter", True)
    for slot in range(3):
        for upper in (False, True):
            piece(m, lambda m: shelter(slot, upper, m), (16 - 16 * slot, 16 * upper, 0))
    return m


def shelter(slot, upper, m=None):
    m = m or Block("bus_shelter_%s_%d" % ("upper" if upper else "lower", slot), "Bus Shelter")
    shelter_common(m, slot, upper)
    if slot == 0 and not upper:
        # a route map in a case on the end wall
        m.box(T, 5.9, 2.8, -4.2, 7.3, 14.2, 3.2, FR, name="map_case", split=16)

        def city(F, rgba):
            rgba[..., :3] = (236, 236, 228)
            z, y = F.z + 0.5, F.y - 8.2
            rgba[F.y > 12.2, :3] = (28, 92, 184)
            low = F.y < 12.0
            rgba[low & ((np.mod(z, 1.5) < 0.26) | (np.mod(y, 1.5) < 0.26)), :3] = (208, 210, 206)
            rgba[low & (np.hypot(z - 1.6, y + 3.0) < 1.3), :3] = (150, 200, 140)
            for (c, f) in (((206, 40, 40), y - 0.6 * z - 1.0), ((36, 110, 200), y + 1.8 - 1.2 * np.sin(z)), ((240, 170, 30), z - 0.7)):
                rgba[low & (np.abs(f) < 0.3), :3] = c
            for a, b in ((-1.6, 0.0), (0.6, 1.4), (0.7, -2.4), (2.0, 2.2)):
                rgba[low & (np.hypot(z - a, y - b) < 0.42), :3] = (30, 32, 36)
        m.panel(T, [(5.84, 3.4, -3.6), (5.84, 3.4, 2.6), (5.84, 13.6, 2.6), (5.84, 13.6, -3.6)], city, out=(-1, 0, 0), along=(0, 0, 1), name="map", grow=0.0)
    return m


# ---------------------------------------------------------------- bins, hydrants, cones

def trash_can():
    m = Block("trash_can", "Trash Can")
    G, D = M.flat((44, 122, 62), 0.05), M.flat((32, 92, 46), 0.05)
    # a wheelie bin: a tapering body with ribs, a domed lid
    lo, hi = 3.7, 4.6
    q = lambda x, z, y: (x * (lo + (hi - lo) * (y - 1.4) / 12.0), y, z * (lo + (hi - lo) * (y - 1.4) / 12.0))
    c = 0.76
    ring = [(-c, -1), (c, -1), (1, -c), (1, c), (c, 1), (-c, 1), (-1, c), (-1, -c)]
    s = M.Sheet("xy", -4, 4, 4, 11)
    s.read = False
    for k in range(3):  # recycling arrows
        a = math.radians(90 + 120 * k)
        p = lambda r, t: (r * math.cos(a + t), 7.8 + r * math.sin(a + t))
        s.poly([p(1.5, 0.75), p(2.15, 0.6), p(2.15, -0.2), p(2.7, -0.2), p(1.75, -0.85), p(0.9, -0.2), p(1.4, -0.2)], (232, 236, 232))

    def ribbed(F, rgba):
        G(F, rgba)
        rgba[np.abs(np.mod(F.y, 4.0) - 1.6) < 0.16, :3] *= 0.72
    for (a, b), (d, e) in zip(ring, ring[1:] + ring[:1]):
        front = b == e == -1
        m.panel(T, [q(a, b, 1.4), q(d, e, 1.4), q(d, e, 13.4), q(a, b, 13.4)], M.on(ribbed, s) if front else ribbed, out=(a + d, -0.1, b + e), name="body", grow=0.05)
    m.panel(T, [q(a, b, 1.4) for a, b in ring], D, out=(0, -1, 0), name="floor", grow=0.0)
    cab(m, -5.0, 5.0, 12.7, 13.6, -5.0, 5.0, 1.2, D, top=False, name="rim", bottom=True)
    # the lid
    k = lambda z, y, w: (z, [(w, 13.6), (w, 13.9), (w - 0.9, y), (0, y + 0.15)])
    secs = [k(-5.4, 13.9, 4.9), k(-4.6, 14.6, 5.0), k(3.6, 15.0, 5.0), k(4.9, 14.5, 4.8)]
    m.loft(T, secs, [G] * 3, name="lid", out=(0, 1, 0))
    b = Body(m, secs)
    b.cap(-5.4, G, T, name="lid")
    b.cap(4.9, G, T, name="lid", out=(0, 0, 1))
    m.box(T, -2.4, 13.4, -5.75, 2.4, 13.9, -5.2, D, name="lid_lip")
    P.tube(m, T, (-4.0, 14.2, 5.3), (4.0, 14.2, 5.3), 0.5, D, 8, "handle_bar")
    for x in (-3.8, 0.0, 3.8):
        m.box(T, x - 0.5, 13.4, 4.4, x + 0.5, 14.6, 5.6, D, name="hinge")
    P.tube(m, T, (-4.4, 1.7, 3.6), (4.4, 1.7, 3.6), 0.35, M.iron, 8, "axle")
    for x in (-5.0, 5.0):
        m.ring(T, (x, 1.7, 3.6), 0, 1.7, 0.5, 14, RUB, 0, "wheel", "bin_wheel", only=["up"])
        for d in (-1, 1):
            P.roundel(m, T, (x + d * 0.5, 1.7, 3.6), 0, d, 1.7, RUB, "wheel", "bin_wheel_side")
            P.roundel(m, T, (x + d * 0.54, 1.7, 3.6), 0, d, 0.9, M.flat((150, 154, 160), 0.04), "wheel_hub", "bin_wheel_hub")
    m.box(T, -2.6, 0.0, -3.6, 2.6, 1.4, -2.6, D, name="foot")
    return m


def fire_hydrant():
    m = Block("fire_hydrant", "Fire Hydrant")
    R, W = M.coat((204, 32, 34), 0.8), M.flat((206, 210, 216), 0.05)
    turn(m, 0, 0, [(0, 3.9), (0.9, 3.9), (1.0, 3.6)], 14, R, "flange")
    P.roundel(m, T, (0, 1.0, 0), 1, 1, 3.7, R, "flange_top")
    for i in range(6):
        a = math.radians(60 * i + 30)
        P.tube(m, T, (3.1 * math.cos(a), 1.0, 3.1 * math.sin(a)), (3.1 * math.cos(a), 1.6, 3.1 * math.sin(a)), 0.45, M.iron, 6, "bolt", "hyd_bolt")
    turn(m, 0, 0, [(1.0, 2.8), (2.0, 2.6), (9.4, 2.6), (9.8, 3.3), (10.9, 3.3), (11.2, 2.9), (12.2, 2.4), (12.9, 1.5), (13.2, 1.0)], 14, R, "barrel")
    turn(m, 0, 0, [(8.3, 2.7), (9.2, 2.7)], 14, M.flat((236, 236, 232), 0.03), "band")
    for i in range(8):
        a = math.radians(45 * i + 22.5)
        m.box(T, 3.1 * math.cos(a) - 0.35, 9.9, 3.1 * math.sin(a) - 0.35, 3.1 * math.cos(a) + 0.35, 11.2, 3.1 * math.sin(a) + 0.35, M.iron, name="bonnet_bolt", share="bonbolt")
    pole(m, 0, 0, 13.1, 14.0, 0.75, W, 5, "nut")
    # the pumper in front, and a hose outlet each side, capped and chained
    def outlet(ax, s, r, y, reach, tip):
        a = lambda d: (s * d, y, 0) if ax == 0 else (0, y, s * d)
        P.tube(m, T, a(2.2), a(reach), r * 0.86, R, 12, "outlet")
        P.tube(m, T, a(reach - 0.5), a(reach), r, R, 12, "outlet_collar")
        P.tube(m, T, a(reach), a(tip), r * 0.94, W, 12, "cap")
        P.tube(m, T, a(tip), a(tip + 0.55), 0.5, W, 5, "cap_nut")
    outlet(2, -1, 2.0, 6.2, 4.4, 5.2)
    outlet(0, -1, 1.45, 6.8, 4.5, 5.1)
    outlet(0, 1, 1.45, 6.8, 4.5, 5.1)
    for s in (-1, 1):
        m.rod(T, (s * 4.8, 5.4, 0.2), (s * 3.6, 4.0, 1.2), 0.16, M.iron, "chain")
        m.rod(T, (s * 3.6, 4.0, 1.2), (s * 2.2, 4.8, 1.6), 0.16, M.iron, "chain")
    return m


def traffic_cone():
    m = Block("traffic_cone", "Traffic Cone")
    OR, WH = M.flat((242, 104, 22), 0.05, edged=False), M.flat((238, 240, 242), 0.03, edged=False)
    cab(m, -6.0, 6.0, 0.0, 0.9, -6.0, 6.0, 1.4, RUB, name="base")
    turn(m, 0, 0, [(0.9, 4.9), (1.5, 4.5)], 12, RUB, "base_ring")
    r = lambda y: 4.3 - (y - 1.4) * (4.3 - 1.1) / 13.4
    turn(m, 0, 0, [(1.4, r(1.4)), (4.0, r(4.0))], 12, OR, "cone")
    turn(m, 0, 0, [(4.0, r(4.0)), (7.1, r(7.1))], 12, WH, "band")
    turn(m, 0, 0, [(7.1, r(7.1)), (9.6, r(9.6))], 12, OR, "cone")
    turn(m, 0, 0, [(9.6, r(9.6)), (11.8, r(11.8))], 12, WH, "band")
    turn(m, 0, 0, [(11.8, r(11.8)), (14.8, r(14.8)), (15.2, 0.75), (15.2, 0.4), (14.2, 0.35)], 12, OR, "cone")
    return m


# ---------------------------------------------------------------- meters, mailboxes, flags

def parking_meter(expired):
    m = Block("parking_meter_expired" if expired else "parking_meter", "Parking Meter")
    turn(m, 0, 0, [(0, 2.2), (0.35, 2.2), (0.7, 1.3), (1.2, 0.95)], 10, DARK, "foot")
    pole(m, 0, 0, 0.6, 13.2, 0.75, GALV, 10, "post", "mpost")
    turn(m, 0, 0, [(12.8, 0.9), (13.3, 1.6), (14.0, 1.6)], 10, DARK, "collar")
    BL, LT = M.coat((48, 62, 84), 0.7), M.flat((206, 210, 216), 0.05)
    cab(m, -3.0, 3.0, 14.0, 20.0, -2.4, 2.4, 0.9, BL, name="body", bottom=True)
    cab(m, -3.12, 3.12, 19.2, 19.7, -2.52, 2.52, 0.92, M.flat((242, 190, 40), 0.03), name="stripe", top=False)
    # an arched head with a window on both sides
    n, prev = 9, None
    arc = [(3.0 * math.cos(math.pi * i / n), 20.0 + 3.0 * math.sin(math.pi * i / n) * 0.92) for i in range(n + 1)]
    for (a, b), (c, d) in zip(arc, arc[1:]):
        m.panel(T, [(a, b, -1.9), (c, d, -1.9), (c, d, 1.9), (a, b, 1.9)], LT, out=(a + c, b + d - 40, 0), name="head", grow=0.05)

    def dial(F, rgba, sgn):
        x, y = F.x * -sgn, F.y - 20.2
        LT(F, rgba)
        r = np.hypot(x, y / 0.92)
        rgba[r < 2.6, :3] = (30, 32, 36)
        rgba[(r < 2.3) & (y > 0.0), :3] = (240, 240, 234)
        th = np.degrees(np.arctan2(y, x))
        rgba[(r > 1.75) & (r < 2.2) & (y > 0) & (np.mod(th, 22.5) < 6), :3] = (40, 42, 46)
        rgba[(r > 1.5) & (r < 2.2) & (th > 0) & (th < 40), :3] = (206, 40, 40)
        if expired:
            rgba[(np.abs(x) < 1.7) & (y > 0.2) & (y < 1.7), :3] = (214, 36, 36)
            lab = M.label("0", (250, 250, 250), None, size=0.2)
        else:
            t = math.radians(118)
            along, across = x * math.cos(t) + y * math.sin(t), -x * math.sin(t) + y * math.cos(t)
            rgba[(along > 0) & (along < 2.0) & (np.abs(across) < 0.2), :3] = (206, 30, 30)
            rgba[r < 0.45, :3] = (40, 42, 46)
    for d in (-1, 1):
        m.panel(T, [(a, b, d * 1.9) for a, b in arc], lambda F, rgba, d=d: dial(F, rgba, d), out=(0, 0, d), along=(1, 0, 0), name="window", grow=0.0)
        m.box(T, -2.6, 16.5, min(d * 2.2, d * 2.6), 2.6, 19.0, max(d * 2.2, d * 2.6), M.black, name="display_case")
        face(m, -2.375, 2.375, 16.65, 18.9, d * 2.65, glow_text("EXP" if expired else "PAY", 0.25, (255, 70, 60) if expired else (90, 240, 130)), "lights", "display", d, ao=0)
    face(m, -2.2, -0.2, 14.15, 16.35, -2.46, M.label("P", (250, 250, 250), (30, 90, 190), size=0.25, bold=True), name="badge")
    m.box(T, 0.3, 15.6, -2.65, 2.1, 16.0, -2.35, M.on(M.flat((186, 190, 197), 0.03)), name="coin_slot")
    m.box(T, 1.0, 15.7, -2.7, 1.3, 15.9, -2.6, M.void, name="coin_slot")
    m.box(T, 0.4, 14.4, -2.6, 2.0, 15.1, -2.35, M.black, name="coin_return")
    m.box(T, 0.6, 14.5, -2.75, 1.8, 14.7, -2.5, M.chrome, name="coin_return_flap")
    P.tube(m, T, (3.0, 16.4, 0), (3.6, 16.4, 0), 0.7, M.chrome, 8, "lock")
    turn(m, 0, 0, [(22.4, 1.3), (22.9, 1.2), (23.3, 0.7)], 8, DARK, "cap")
    turn(m, 0, 0, [(23.2, 0.55), (23.7, 0.5), (24.0, 0.05)], 8, M.flat((255, 60, 50) if expired else (70, 214, 110), 0.0, edged=False), "lamp", bone="lights")
    return m


def mailbox(up):
    m = Block("mailbox_flag_up" if up else "mailbox", "Mailbox")
    WD = M.wood((142, 100, 60))
    m.box(T, -1.1, 0.0, -1.1, 1.1, 9.8, 1.1, WD, name="post", split=20)
    m.rod(T, (0, 6.4, -0.8), (0, 9.4, -4.0), (0.6, 0.5), WD, "brace")
    m.rod(T, (0, 6.4, 0.8), (0, 9.4, 4.0), (0.6, 0.5), WD, "brace")
    m.box(T, -2.2, 9.7, -5.8, 2.2, 10.5, 5.8, WD, name="plank")
    BL = (36, 84, 168)
    w, y0, ys = 3.0, 10.5, 13.0
    n = 9
    arc = [(w, y0)] + [(w * math.cos(math.pi * i / n), ys + 2.75 * math.sin(math.pi * i / n)) for i in range(n + 1)] + [(-w, y0)]
    t = M.Sheet("zy", -7, 10.5, 7, 16, facing=0.6)
    t.rect(-7, 11.3, 7, 12.0, (206, 36, 40))
    t.rect(-7, 12.0, 7, 12.6, (238, 240, 242))
    t2 = M.Sheet("zy", -7, 10.5, 7, 16, facing=0.6)
    t2.read, t2.about = True, 1.6
    tin = M.on(M.coat(BL, 1.0), t)

    def ribs(F, rgba):
        tin(F, rgba)
        for z in (-6.3, 5.9):
            rgba[np.abs(F.z - z) < 0.2, :3] = np.clip(rgba[np.abs(F.z - z) < 0.2, :3] * 1.2 + 14, 0, 255)
    for (a, b), (c, d) in zip(arc, arc[1:]):
        m.panel(T, [(a, b, -6.9), (c, d, -6.9), (c, d, 6.9), (a, b, 6.9)], ribs, out=((a + c) / 2, (b + d) / 2 - 12, 0), along=(0, 0, 1), name="box", grow=0.05)
    m.panel(T, [(-w, y0, -6.9), (w, y0, -6.9), (w, y0, 6.9), (-w, y0, 6.9)], M.coat(BL), out=(0, -1, 0), name="box_floor", grow=0.0)
    m.panel(T, [(a, b, 6.9) for a, b in arc], M.coat(BL), out=(0, 0, 1), along=(1, 0, 0), name="box_back", grow=0.0)
    big = [(a * 1.05, (b - 12.6) * 1.05 + 12.6) for a, b in arc]
    s = M.Sheet("xy", -3, 10, 3, 16)
    s.read = True
    s.poly([(-1.5, 12.0), (1.5, 12.0), (1.5, 14.0), (-1.5, 14.0)], (238, 240, 242))
    s.line([(-1.5, 14.0), (0, 12.8), (1.5, 14.0)], (120, 134, 160), 0.26)
    m.panel(T, [(a, b, -7.3) for a, b in big], M.on(M.coat((44, 96, 186)), s), out=(0, 0, -1), along=(1, 0, 0), name="door", grow=0.0)
    for (a, b), (c, d) in zip(big, big[1:] + big[:1]):
        m.panel(T, [(a, b, -7.3), (c, d, -7.3), (c, d, -6.8), (a, b, -6.8)], M.coat((44, 96, 186)), out=((a + c) / 2, (b + d) / 2 - 12.6, 0), name="door_edge", grow=0.0)
    m.box(T, -0.5, 14.6, -7.9, 0.5, 15.2, -7.2, M.chrome, name="latch")
    m.box(T, -0.35, 14.9, -7.9, 0.35, 15.6, -7.55, M.chrome, name="latch")
    P.tube(m, T, (-2.4, 10.7, -7.4), (2.4, 10.7, -7.4), 0.28, M.chrome, 6, "hinge")
    # the flag on its pivot: down along the box, or standing up
    P.tube(m, T, (3.0, 12.3, 2.9), (3.7, 12.3, 2.9), 0.55, M.chrome, 8, "pivot")
    red = M.flat((222, 40, 36), 0.03)
    with m.placed((0, 0, 0) if not up else (90, 0, 0), (3.5, 12.3, 2.9)):
        m.box(T, 3.35, 12.0, -3.7, 3.65, 12.6, 3.2, red, name="flag_arm")
        m.box(T, 3.35, 12.6, -3.7, 3.65, 14.5, -0.4, red, name="flag")
    return m


def race_flag():
    m = Block("race_flag", "Race Flag")
    turn(m, 0, 0, [(0, 3.4), (0.7, 3.4), (1.2, 2.6), (1.6, 1.0)], 12, RUB, "base")
    pole(m, 0, 0, 1.2, 15.6, 0.42, M.flat((214, 217, 222), 0.03), 8, "pole", "fpole")
    turn(m, 0, 0, [(15.4, 0.6), (15.8, 0.6), (16.0, 0.05)], 8, M.gold, "finial")
    # the board the race writes a number on
    cab(m, -2.6, 2.6, 4.0, 7.5, -1.0, 1.0, 0.35, M.flat((242, 242, 238), 0.02), name="number_board", bottom=True)
    # a chequered flag, rippling
    def check(F, rgba):
        a = F.x if abs(F.n[2]) > 0.2 else F.a
        k = (np.floor((F.x - 0.4) / 1.25) + np.floor((F.y - 9.0) / 1.25)).astype(int) % 2 == 0
        rgba[..., :3] = np.where(k[..., None], (240, 240, 238), (26, 26, 28))
    xs = [0.4, 1.65, 2.9, 4.15, 5.4, 6.65, 7.9]
    z = lambda x: 0.75 * math.sin((x - 0.4) * 0.85) * min(1, (x - 0.4) / 2)
    y = lambda x: -0.12 * (x - 0.4)
    for a, b in zip(xs, xs[1:]):
        m.panel(T, [(a, 9.1 + y(a), z(a)), (b, 9.1 + y(b), z(b)), (b, 15.2 + y(b), z(b)), (a, 15.2 + y(a), z(a))], check, out=(0, 0, -1), along=(b - a, y(b) - y(a), z(b) - z(a)), name="flag", grow=0.0)
    for yy in (9.6, 14.8):
        pole(m, 0, 0, yy - 0.2, yy + 0.2, 0.62, M.gold, 8, "flag_ring", "fring")
    return m


MODELS = {}
for f in (street_pole, stop_sign, speed_sign, bus_stop_sign, trash_can, fire_hydrant, traffic_cone, race_flag):
    MODELS[f.__name__] = f
MODELS.update({"street_lamp": lambda: lamp(False), "street_lamp_on": lambda: lamp(True), "parking_meter": lambda: parking_meter(False),
               "parking_meter_expired": lambda: parking_meter(True), "mailbox": lambda: mailbox(False), "mailbox_flag_up": lambda: mailbox(True)})
for c in ("red", "yellow", "green"):
    MODELS["traffic_light_" + c] = lambda c=c: traffic_light(c)
MODELS["bus_shelter_item"] = shelter_item
for u in (False, True):
    for i in range(3):
        MODELS["bus_shelter_%s_%d" % ("upper" if u else "lower", i)] = lambda i=i, u=u: shelter(i, u)
