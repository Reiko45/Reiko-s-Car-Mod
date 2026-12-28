"""Trailers: four on a semi's frame, two on a tow ball, and the big camper. The game draws trailers without any see-through
textures, so their windows are painted glass; each has a lit copy in window_glow for nights at camp."""
import math

import numpy as np

import kit
import mats as M
import parts as P
from body import Body
from trucks import DARK, STEEL, YELLOW
from vans import ALU, box_body

RUB = M.rubber
HAZARD = M.hazard()
PLAIN = M.flat((232, 234, 237), 0.03, edged=False)
WHITE = M.flat((232, 234, 237), 0.04)


# ---------------------------------------------------------------- shared

def Model(id, title):
    m = kit.Model(id, title)
    m.group = "trailer"
    return m


def twin(m, z, y, r, x, width, names, dual=False, metal=(206, 209, 215), lugs=8):
    for n, s in zip(names, (-1, 1)):
        P.wheel(m, n, s * x, y, z, r, width, "steel", metal, rim=0.62, dual=dual, cap=(150, 154, 162), lugs=lugs)
    P.tube(m, "trim", (-x + width / 2, y, z), (x - width / 2, y, z), r * 0.14, M.iron, 8, "axle")


def tape(m, x, y, z0, z1, h=0.9):
    m.pair("trim", x - 0.05, y, z0, x + 0.14, y + h, z1, M.reflector(), name="reflective_tape", split=24)


def tail(m, y0, y1, z, x0=12.0, x1=16.4, front=0.8):
    """A trailer's tail lamps: red, amber and white side by side."""
    for s in (-1, 1):
        a, d = sorted((s * x0, s * x1))
        w = (d - a) / 3
        m.box("trim", a - 0.25, y0 - 0.25, z - front, d + 0.25, y1 + 0.25, z - 0.1, M.black, name="taillight_box")
        for i in range(3):
            q = (a + w * i + 0.1, y0, z - 0.4, a + w * (i + 1) - 0.1, y1, z + 0.12)
            k = i if s > 0 else 2 - i
            if k == 2:
                m.box("trim", *q, M.amber, name="turn_signal")
                P.signal(m, s, *q)
            else:
                m.box("lights", *q, M.red if k == 1 else M.reverse, name="taillight" if k == 1 else "reverse_lamp")


def side_lamps(m, x, y, zs, signal=()):
    for s in (-1, 1):
        for z in zs:
            q = (s * x - 0.3, y, z - 1.2, s * x + 0.3, y + 1.4, z + 1.2)
            m.box("trim", s * x - 0.2, y - 0.25, z - 1.45, s * x + 0.2, y + 1.65, z + 1.45, M.black, name="marker_base")
            m.box("lights", *q, M.amber_plain, name="side_marker")
            if z in signal:
                P.signal(m, s, *q)


def row(m, xs, y, z, mat, back=False):
    for x in xs:
        o = 1 if back else -1
        m.box("trim", x - 1.15, y - 0.25, z - 0.2, x + 1.15, y + 1.15, z + 0.2, M.black, name="marker_base")
        a, d = sorted((z, z + o * 0.45))
        m.box("lights", x - 0.95, y - 0.05, a, x + 0.95, y + 0.95, d, mat, name="marker_lamp")


def semi_frame(m, floor=19.0, guard_top=22.0, z0=-46.0):
    """What every fifth-wheel trailer rides on: two I-beams, the kingpin plate, landing legs, and a slider with two axles."""
    for s in (-1, 1):
        x = s * 8.0
        m.box("trim", x - 0.35, 13.4, z0, x + 0.35, floor - 0.6, 69.0, DARK, name="beam_web", split=30)
        m.box("trim", x - 1.6, 12.8, z0, x + 1.6, 13.5, 69.0, DARK, name="beam_flange", split=30)
        m.box("trim", x - 1.6, floor - 0.7, z0, x + 1.6, floor, 69.0, DARK, name="beam_flange", split=30)
        # landing legs: a square post, its inner leg, a foot, a brace
        m.box("trim", s * 13.0 - 1.3, 5.0, -38.3, s * 13.0 + 1.3, floor, -35.7, DARK, name="landing_leg")
        m.box("trim", s * 13.0 - 0.9, 1.2, -37.9, s * 13.0 + 0.9, 5.4, -36.1, M.iron, name="landing_leg_inner")
        m.box("trim", s * 13.0 - 2.3, 0.0, -39.3, s * 13.0 + 2.3, 1.0, -34.7, M.iron, name="landing_foot")
        m.box("trim", s * 13.0 - 1.1, 0.9, -38.1, s * 13.0 + 1.1, 1.9, -35.9, M.iron, name="landing_foot")
        m.rod("trim", (s * 12.6, 8.0, -36.0), (s * 9.0, 13.2, -27.0), 0.5, DARK, "leg_brace")
        m.rod("trim", (s * 12.0, 8.6, -37.0), (-s * 0.0, 16.0, -37.0), 0.45, DARK, "leg_brace")
        # suspension: leaf springs in hangers, and the mudflaps
        for z in (44, 58):
            for i in range(3):
                m.box("trim", s * 9.4 - 0.9, 9.0 + i * 0.7, z - 6.4 + i * 1.7, s * 9.4 + 0.9, 9.6 + i * 0.7, z + 6.4 - i * 1.7, M.iron, name="leaf_spring")
        for z in (37, 51, 65):
            m.box("trim", s * 9.4 - 1.2, 9.4, z - 1.3, s * 9.4 + 1.2, 13.2, z + 1.3, DARK, name="spring_hanger")
        a, d = sorted((s * 9.8, s * 17.8))
        m.box("trim", a, 2.0, 67.2, d, 14.4, 67.7, RUB, name="mudflap")
        m.box("trim", a, 2.0, 67.6, d, 3.4, 67.95, M.chrome, name="mudflap_weight")
        m.box("trim", a, 14.2, 66.9, d, 15.2, 68.0, DARK, name="mudflap_bracket")
        m.box("trim", s * 11.0 - 1.0, 7.4, 70.0, s * 11.0 + 1.0, guard_top, 71.6, DARK, name="guard_post")
        m.rod("trim", (s * 11.0, 8.6, 70.4), (s * 8.4, 13.4, 64.0), 0.45, DARK, "guard_brace")
    for z in range(-40, 36, 15):
        m.box("trim", -7.8, 14.6, z, 7.8, 17.6, z + 1.0, DARK, name="crossmember")
    m.box("trim", -15.2, 6.0, 70.4, 15.2, 8.2, 71.9, {"*": DARK, "south": M.reflector(size=4.0)}, name="guard", split=16)
    m.box("trim", -12.0, 18.0, -66.0, 12.0, 19.0, -45.0, M.flat((70, 72, 78), 0.12), name="kingpin_plate")
    P.tube(m, "trim", (0, 15.8, -56), (0, 18.1, -56), 1.0, M.chrome, 10, "kingpin")
    P.tube(m, "trim", (0, 15.6, -56), (0, 16.4, -56), 1.4, M.chrome, 10, "kingpin")
    # the crank for the legs, stowed on its hook
    m.rod("trim", (14.2, 12.6, -37.0), (16.6, 12.6, -37.0), 0.35, M.iron, "crank")
    m.rod("trim", (16.6, 12.6, -37.0), (16.6, 8.6, -37.0), 0.35, M.iron, "crank_handle")
    P.tube(m, "trim", (16.2, 8.6, -37.0), (17.8, 8.6, -37.0), 0.5, M.flat((206, 40, 36), 0.03), 6, "crank_grip")
    twin(m, 44, 8, 8, 13.9, 8.0, ("wheel_l1", "wheel_r1"), True, lugs=10)
    twin(m, 58, 8, 8, 13.9, 8.0, ("wheel_l2", "wheel_r2"), True, lugs=10)
    # brake chambers and an air tank
    for z in (39.4, 53.4):
        for s in (-1, 1):
            P.tube(m, "trim", (s * 5.0, 9.6, z), (s * 5.0, 9.6, z + 2.4), 1.3, M.iron, 8, "brake_chamber", "chamber")
    P.tube(m, "trim", (-6.4, 11.0, 30.0), (6.4, 11.0, 30.0), 1.8, STEEL, 10, "air_tank")


def gladhands(m, y, z=-72.0):
    m.box("trim", -5.6, y - 1.6, z - 0.25, 5.6, y + 2.6, z, DARK, name="connection_plate")
    for x, cc in ((-3.8, (206, 34, 34)), (3.8, (40, 90, 200))):
        m.box("trim", x - 1.0, y - 0.6, z - 0.75, x + 1.0, y + 1.4, z - 0.2, M.flat(cc, 0.04), name="gladhand")
        m.box("trim", x - 0.4, y - 1.2, z - 0.8, x + 0.4, y - 0.4, z - 0.2, M.chrome, name="gladhand")
    m.box("trim", -1.3, y - 0.8, z - 0.75, 1.3, y + 1.6, z - 0.2, M.flat((60, 62, 68), 0.04), name="power_socket")


def rivets(z0, z1, y0, y1, step, facing="zy"):
    """Seams with a row of rivets beside each."""
    t = M.Shade(facing, z0, y0, z1, y1, facing=0.5)
    n = int(round((z1 - z0) / step))
    for i in range(1, n):
        z = z0 + (z1 - z0) * i / n
        t.seam([(z, y0), (z, y1)], 0.35)
        for k in range(int((y1 - y0) / 2)):
            t.disc(z - 0.8, y0 + 1 + k * 2, 0.24, (146, 146, 146))
            t.disc(z + 0.8, y0 + 1 + k * 2, 0.24, (146, 146, 146))
    return t


# ---------------------------------------------------------------- box trailer

def box_trailer():
    m = Model("box_trailer", "Box Trailer")
    W = 17.0
    semi_frame(m)
    m.box("trim", -16.4, 19.0, -71.8, 16.4, 23.8, 71.6, DARK, name="floor", split=36)
    b = box_body(m, W, -72, 71.6, 23.6, 60.0, bev=0.9, step=24.0, cap1=False)
    m.decor.append(rivets(-72, 72, 24, 60, 12.0))
    f = M.Shade("xy", -17, 24, 17, 60, facing=0.6)
    for x in (-8.5, 0, 8.5):
        f.seam([(x, 24), (x, 60)], 0.35)
    m.decor.append(f)
    # rails, corner posts, tape
    for s in (-1, 1):
        a, d = sorted((s * 16.6, s * 17.5))
        m.box("trim", a, 22.0, -72, d, 25.0, 71.8, ALU, name="bottom_rail", split=36)
        m.box("trim", a, 58.6, -72, d, 60.2, 71.8, ALU, name="top_rail", split=36)
        m.box("trim", s * 16.9 - 0.7, 25.0, -72.4, s * 16.9 + 0.7, 59.0, -71.0, ALU, name="corner_post", split=18)
        for i in range(12):
            m.box("trim", s * 17.5 - 0.1, 23.0, -69 + i * 12, s * 17.5 + 0.14, 24.0, -63 + i * 12, M.reflector(size=3.0), name="reflective_tape")
        # skirts between the legs and the wheels
        x = s * 16.6
        m.panel("trim", [(x, 19.0, -30.0), (x, 10.6, -24.0), (x, 9.6, 33.0), (x, 19.0, 34.0)], M.on(M.flat((214, 217, 222), 0.05)), out=(s, 0, 0), back=M.flat((96, 99, 106), 0.06), name="side_skirt")
        for z in (-14, 6, 24):
            m.rod("trim", (s * 16.4, 11.4, z), (s * 9.4, 18.4, z), 0.35, DARK, "skirt_brace")
        m.panel("trim", [(s * 16.72, 16.2, -25.0), (s * 16.72, 17.4, -26.0), (s * 16.72, 17.4, 33.6), (s * 16.72, 16.2, 33.6)], M.flat((34, 92, 178), 0.02), out=(s, 0, 0), name="skirt_stripe")
    m.box("trim", -17.2, 59.6, -72.4, 17.2, 60.8, -70.8, ALU, name="front_rail", split=18)
    # a big graphic along each side
    BLUE, ORANGE = (28, 84, 170), (238, 130, 36)
    t = M.Sheet("zy", -72, 24, 72, 60, facing=0.4)
    t.poly([(-72, 27), (-18, 27), (6, 58), (-6, 58), (-28, 31), (-72, 31)], BLUE)
    t.poly([(-72, 32.6), (-29.6, 32.6), (-9.2, 58), (-13.6, 58), (-32.4, 34.6), (-72, 34.6)], ORANGE)
    t2 = M.Sheet("zy", -72, 24, 72, 60)
    t2.read, t2.about = True, 38.0
    t2.text(38.0, 47.6, "REIKO", BLUE, 1.75, bold=True)
    t2.text(38.0, 35.4, "FREIGHT", ORANGE, 1.0, bold=True)
    for s in (-1, 1):
        x = s * 17.1
        m.panel("trim", [(x, 27.0, -70.8), (x, 58.0, -70.8), (x, 58.0, 6.4), (x, 27.0, 6.4)], M.decal(t), out=(s, 0, 0), name="signwriting", ao=0.5)
        m.panel("trim", [(x, 31.0, 11.0), (x, 54.6, 11.0), (x, 54.6, 65.0), (x, 31.0, 65.0)], M.decal(t2), out=(s, 0, 0), name="signwriting", ao=0.5)
    # ---- front: air lines, a document box, lamps
    gladhands(m, 27.0, -72.05)
    m.box("trim", 9.4, 26.0, -72.9, 13.4, 31.0, -72.0, M.flat((60, 62, 68), 0.05), name="document_box")
    m.box("trim", 10.8, 30.0, -73.0, 12.0, 30.8, -72.8, M.chrome, name="document_box_latch")
    row(m, (-15, 0, 15), 57.6, -72.4, M.amber_plain)
    # ---- the doors
    door = M.paint
    m.panel("body", [(-16.4, 25.0, 71.6), (16.4, 25.0, 71.6), (16.4, 58.4, 71.6), (-16.4, 58.4, 71.6)], door, out=(0, 0, 1), name="doors")
    k = M.Shade("xy", -17, 24, 17, 60, facing=0.6)
    k.seam([(0, 25), (0, 58.4)], 0.6)
    m.decor.append(k)
    for s in (-1, 1):
        m.box("trim", s * 16.7 - 0.9, 24.0, 71.0, s * 16.7 + 0.9, 59.8, 72.6, ALU, name="rear_post", split=18)
        m.box("trim", s * 0.5 - 0.35, 25.2, 71.6, s * 0.5 + 0.35, 58.2, 71.95, RUB, name="door_seal", split=18)
        for x in (4.2, 11.6):
            m.rod("trim", (s * x, 25.0, 72.5), (s * x, 58.4, 72.5), 0.42, M.chrome, "lock_rod")
            for y in (25.4, 33.0, 46.0, 57.6):
                m.box("trim", s * x - 0.9, y - 0.6, 71.6, s * x + 0.9, y + 0.6, 73.0, STEEL, name="lock_rod_guide")
            a, d = sorted((s * x, s * (x - 3.4)))
            m.box("trim", a, 36.4, 72.7, d, 37.4, 73.2, M.chrome, name="lock_handle")
            m.box("trim", s * (x - 3.4) - 0.5, 35.8, 71.6, s * (x - 3.4) + 0.5, 38.0, 73.0, STEEL, name="lock_keeper")
        for y in (28.0, 37.0, 46.0, 55.0):
            a, d = sorted((s * 14.0, s * 17.4))
            m.box("trim", a, y - 0.7, 71.8, d, y + 0.7, 72.9, STEEL, name="hinge")
        a, d = sorted((s * 1.0, s * 15.6))
        m.box("trim", a, 26.0, 71.6, d, 27.0, 71.85, M.reflector(), name="door_tape")
    m.box("trim", -17.4, 58.4, 71.0, 17.4, 60.6, 72.6, ALU, name="rear_header", split=18)
    m.box("trim", -17.4, 22.0, 71.0, 17.4, 25.2, 72.6, ALU, name="rear_sill", split=18)
    m.box("trim", -11.4, 23.2, 72.5, 11.4, 24.4, 72.75, M.reflector(), name="sill_tape", split=12)
    row(m, (-15, -2.4, 0, 2.4, 15), 59.2, 72.7, M.red, back=True)
    tail(m, 19.8, 22.6, 72.7)
    side_lamps(m, 17.4, 20.2, (-60, -20, 20), signal=(-20, 20))
    side_lamps(m, 17.4, 20.2, (66,))
    return m


# ---------------------------------------------------------------- tanker

def tanker_trailer():
    m = Model("tanker_trailer", "Tanker Trailer")
    semi_frame(m)
    c = (0, 41.0, 0)
    prof = [(-71.6, 0.0), (-71.6, 6.0), (-70.4, 11.0), (-68.0, 14.4), (-64.6, 15.6), (-22.0, 15.6), (22.0, 15.6), (64.6, 15.6), (68.0, 14.4), (70.4, 11.0), (71.6, 6.0), (71.6, 0.0)]

    def shell(F, rgba):
        M.paint(F, rgba)
        a = np.arctan2(F.y - 41, np.abs(F.x))
        # a bright line along the shoulder and a dark one below it: polished metal
        k = 1 + 0.16 * np.exp(-((a - 0.75) / 0.16) ** 2) - 0.13 * np.exp(-((a - 0.25) / 0.2) ** 2) - 0.10 * np.exp(-((a + 0.9) / 0.3) ** 2)
        rgba[..., :3] = np.clip(rgba[..., :3] * k[..., None], 0, 255)
        seam = np.min([np.abs(F.z - z) for z in (-43, -22, 0, 22, 43)], axis=0) < 0.2
        rgba[seam & (np.hypot(F.x, F.y - 41) > 15.0), :3] *= 0.78
    P.lathe(m, "body", c, prof, 20, shell, "tank", start=9.0)
    # bands round it, saddles under it
    for z in (-64.0, -32.0, 0.0, 32.0, 64.0):
        m.ring("trim", (0, 41, z), 15.4, 16.1, 0.7, 20, M.chrome, 2, "tank_band", "tband", start=0)
    for z in (-56, -20, 16, 40, 60):
        m.box("trim", -13.0, 19.0, z - 1.2, 13.0, 29.4, z + 1.2, DARK, name="saddle", split=13)
    for s in (-1, 1):
        m.box("trim", s * 12.4 - 1.0, 19.0, -70.0, s * 12.4 + 1.0, 21.6, 71.4, DARK, name="side_beam", split=36)
        # long hose tubes, a valve box with its outlets
        P.tube(m, "trim", (s * 15.2, 21.4, -50), (s * 15.2, 21.4, 12), 1.8, M.flat((150, 153, 160), 0.05), 10, "hose_tube")
        for z in (-50, 12):
            P.tube(m, "trim", (s * 15.2, 21.4, z - 0.5), (s * 15.2, 21.4, z + 0.5), 2.0, M.black, 10, "hose_tube_cap")
        for z in (-36, -4):
            m.box("trim", s * 13.6 - 0.8, 20.6, z - 0.6, s * 13.6 + 0.8, 22.2, z + 0.6, M.iron, name="hose_tube_bracket")
        a, d = sorted((s * 11.0, s * 17.0))
        m.box("trim", a, 16.4, 16.6, d, 26.0, 32.4, M.flat((206, 209, 215), 0.05), name="valve_box")
        m.box("trim", s * 17.1 - 0.15, 17.2, 17.6, s * 17.1 + 0.2, 25.2, 31.4, {"*": M.alu}, name="valve_box_door")
        m.box("trim", s * 17.3 - 0.1, 20.6, 23.6, s * 17.3 + 0.35, 21.8, 25.6, M.black, name="valve_box_latch")
        for i, cc in enumerate(((206, 34, 34), (240, 186, 26), (40, 120, 210))):
            P.tube(m, "trim", (s * (10.0 + i * 2.6), 17.4, 32.4), (s * (10.0 + i * 2.6), 17.4, 34.4), 1.0, M.chrome, 8, "outlet", "tout")
            P.tube(m, "trim", (s * (10.0 + i * 2.6), 17.4, 34.4), (s * (10.0 + i * 2.6), 17.4, 34.9), 0.8, M.flat(cc, 0.03), 8, "outlet_cap", "toutc%d" % i)
        # fenders over the back wheels
        m.box("trim", s * 14.0 - 4.2, 17.6, 35.6, s * 14.0 + 4.2, 18.6, 66.4, {"*": ALU, "up": M.tread_plate()}, name="fender", split=16)
        m.panel("trim", [(s * 16.18, 33.4, 44.0), (s * 16.18, 39.4, 44.0), (s * 16.18, 39.4, 50.0), (s * 16.18, 33.4, 50.0)], placard("zy", 47.0, 36.4, 2.9), out=(s, 0, 0), name="placard", ao=0.5)
    m.panel("trim", [(-3.2, 30.0, 70.9), (3.2, 30.0, 70.9), (3.2, 36.4, 71.9), (-3.2, 36.4, 71.9)], placard("xy", 0.0, 33.2, 2.9), out=(0, 0, 1), name="placard", ao=0.5)
    # signwriting on the two panels nearest the sides
    t = M.Sheet("zy", -72, 26, 72, 56)
    t.read, t.about = True, -16.0
    t.text(-16.0, 41.0, "REIKO FUEL", (200, 34, 36), 0.49, bold=True)
    for s in (-1, 1):
        m.panel("trim", [(s * 15.72, 38.9, -31.0), (s * 15.72, 43.1, -31.0), (s * 15.72, 43.1, -1.0), (s * 15.72, 38.9, -1.0)], M.decal(t), out=(s, 0, 0), name="signwriting", ao=0.4)
    # the catwalk, hatches, handrails
    m.box("trim", -4.6, 56.2, -52.0, 4.6, 57.0, 52.0, {"*": ALU, "up": M.tread_plate()}, name="catwalk", split=26)
    for z in (-38, -13, 13, 38):
        P.tube(m, "trim", (0, 56.8, z), (0, 58.4, z), 3.0, M.chrome, 12, "hatch", "hatch")
        P.tube(m, "trim", (0, 58.4, z), (0, 59.2, z), 2.4, M.flat((206, 209, 215), 0.05), 12, "hatch_lid", "hlid")
        m.box("trim", -3.4, 58.2, z - 0.4, 3.4, 58.9, z + 0.4, M.iron, name="hatch_bar")
        m.box("trim", 2.6, 57.0, z + 3.4, 3.8, 58.4, z + 4.8, M.flat((240, 186, 26), 0.03), name="vent")
    for s in (-1, 1):
        for z in range(-50, 51, 20):
            m.rod("trim", (s * 5.6, 55.4, z), (s * 5.6, 61.0, z), 0.4, YELLOW, "rail_post")
        for y in (58.6, 61.0):
            m.rod("trim", (s * 5.6, y, -50.4), (s * 5.6, y, 50.4), 0.38, YELLOW, "rail")
        # ladder down the back
        m.rod("trim", (s * 3.6 - 9.0, 21.0, 72.6), (s * 3.6 - 9.0, 53.0, 72.2), 0.42, ALU, "ladder_rail")
        m.rod("trim", (s * 3.6 - 9.0, 53.0, 72.2), (s * 3.0 - 6.0, 57.0, 66.0), 0.42, ALU, "ladder_rail")
    for i in range(8):
        m.rod("trim", (-12.6, 23.4 + i * 4.0, 72.5), (-5.4, 23.4 + i * 4.0, 72.5), 0.36, ALU, "ladder_rung")
    m.box("trim", -17.0, 18.6, 69.8, 17.0, 23.8, 72.2, DARK, name="tail_bar", split=17)
    m.box("trim", -11.0, 21.8, 72.1, 11.0, 23.0, 72.4, M.reflector(), name="sill_tape", split=11)
    m.box("trim", -14.4, 19.0, -71.4, 14.4, 24.6, -69.0, DARK, name="front_bulkhead", split=15)
    m.box("trim", -14.0, 24.6, -70.8, 14.0, 26.0, -58.0, {"*": DARK, "up": M.tread_plate()}, name="front_deck", split=14)
    gladhands(m, 21.0, -71.4)
    tape(m, 13.6, 20.0, -66, 66)
    row(m, (-12, 12), 23.0, -71.5, M.amber_plain)
    tail(m, 19.4, 22.4, 72.4)
    side_lamps(m, 13.6, 22.0, (-60, 58), signal=())
    side_lamps(m, 17.1, 26.2, (24.5,), signal=(24.5,))
    return m


def placard(axes, a0, b0, r):
    """A flammable-goods diamond: red, with a flame and its number."""
    t = M.Sheet(axes, a0 - r, b0 - r, a0 + r, b0 + r, facing=0.2)
    t.poly([(a0, b0 + r), (a0 + r, b0), (a0, b0 - r), (a0 - r, b0)], (244, 244, 240))
    k = r - 0.35
    t.poly([(a0, b0 + k), (a0 + k, b0), (a0, b0 - k), (a0 - k, b0)], (206, 34, 34))
    t.poly([(a0 - 0.8, b0 + 0.1), (a0 - 0.6, b0 + 1.1), (a0, b0 + 2.0), (a0 + 0.7, b0 + 1.0), (a0 + 0.8, b0 + 0.1)], (244, 244, 240))
    t.rect(a0 - 0.9, b0 - 0.5, a0 + 0.9, b0 - 0.2, (244, 244, 240))
    t.rect(a0 - 0.25, b0 - 1.8, a0 + 0.5, b0 - 0.8, (244, 244, 240))
    return M.decal(t)


# ---------------------------------------------------------------- car hauler

def car_hauler():
    m = Model("car_hauler", "Car Hauler")
    semi_frame(m, floor=18.0)
    deck = M.tread_plate((150, 153, 160))
    # the gooseneck, stepping up over the fifth wheel, with a tapered nose
    k = lambda z, d=0.0: (z, [(16.4 - d, 18.6), (17.0 - d, 19.4), (17.0 - d, 24.0), (17.0 - d, 28.8), (16.4 - d, 30.0), (0, 30.2)])
    b = Body(m, [k(-72, 1.6), k(-70.4), k(-48)])
    b.skin()
    b.cap(-72)
    b.cap(-48, out=(0, 0, 1))
    m.box("trim", -16.2, 18.0, -71.4, 16.2, 18.8, -48, DARK, name="gooseneck_floor", split=17)
    m.box("trim", -14.4, 30.0, -70.0, 14.4, 30.5, -52.4, deck, name="gooseneck_deck", split=15)
    # the headboard with a window to see through, and its lamps
    m.box("body", -17.0, 30.0, -52.0, 17.0, 44.0, -50.4, {"*": M.paint_edged}, name="headboard", split=17)
    m.box("trim", -12.4, 33.4, -52.2, 12.4, 41.6, -50.2, {"*": M.black, "north": M.mesh((24, 25, 28), (92, 95, 101), 1.5), "south": M.mesh((24, 25, 28), (92, 95, 101), 1.5)}, name="headboard_mesh", split=13)
    m.box("trim", -17.3, 43.8, -52.3, 17.3, 45.0, -50.1, STEEL, name="headboard_rail", split=18)
    for s in (-1, 1):
        m.panel("body", [(s * 16.6, 30.0, -50.4), (s * 16.6, 40.0, -50.4), (s * 16.6, 30.0, -43.6)], M.paint, out=(s, 0, 0), name="headboard_gusset")
        # chains hung on the headboard's back
        for i in range(3):
            m.box("trim", s * 14.6 - 0.35 + s * i * 0.9, 33.0, -50.3, s * 14.6 + 0.35 + s * i * 0.9, 41.0 - i, -49.8, M.on(M.slats((150, 153, 160), (60, 62, 68), 0.75, 0.45)), name="chain")
        # the deck's side beams
        m.box("body", s * 16.2 - 0.8, 14.0, -48, s * 16.2 + 0.8, 22.0, 71.0, M.paint_edged, name="side_beam", split=30)
        m.box("trim", s * 16.6 - 0.9, 21.8, -48, s * 16.6 + 0.9, 22.9, 71.0, STEEL, name="rub_rail", split=30)
        for z in range(-44, 70, 12):
            m.box("trim", s * 17.1 - 0.25, 18.6, z - 0.9, s * 17.1 + 0.35, 21.6, z + 0.9, M.iron, name="stake_pocket")
        # side rails on posts, low enough to open a door over
        for z in (-46.6, -23.2, 0.2, 23.6, 47.0, 69.6):
            m.box("trim", s * 16.4 - 0.55, 22.6, z - 0.55, s * 16.4 + 0.55, 31.0, z + 0.55, STEEL, name="rail_post")
        m.box("trim", s * 16.4 - 0.7, 30.6, -47.2, s * 16.4 + 0.7, 32.0, 70.2, STEEL, name="top_rail", split=30)
        m.rod("trim", (s * 16.4, 26.6, -47.0), (s * 16.4, 26.6, 70.0), 0.4, STEEL, "mid_rail")
        # tie-downs, a strap on a ratchet by each wheel
        for z in (-40, -6, 22, 60):
            a, d = sorted((s * 11.4, s * 14.6))
            m.box("trim", a, 21.9, z - 1.6, d, 22.5, z + 1.6, YELLOW, name="strap")
            m.box("trim", s * 13.6 - 0.8, 22.4, z - 1.0, s * 13.6 + 0.8, 23.6, z + 1.0, M.iron, name="ratchet")
        for z in range(-36, 70, 21):
            m.box("trim", s * 8.2 - 0.9, 21.95, z - 0.5, s * 8.2 + 0.9, 22.3, z + 0.5, M.iron, name="tie_ring")
        # the ramps, folded up at the back
        for x in (6.6, 13.4):
            m.box("trim", s * x - 0.5, 22.0, 70.2, s * x + 0.5, 46.0, 72.0, STEEL, name="ramp_rail", split=24)
        for i in range(8):
            a, d = sorted((s * 7.0, s * 13.0))
            m.box("trim", a, 23.4 + i * 2.9, 70.6, d, 24.4 + i * 2.9, 71.7, {"*": STEEL, "south": M.tread_plate()}, name="ramp_rung")
        m.rod("trim", (s * 10.0, 22.4, 70.0), (s * 10.0, 34.0, 69.6), 0.5, M.chrome, "ramp_ram")
        P.tube(m, "trim", (s * 6.0, 22.0, 71.1), (s * 14.0, 22.0, 71.1), 0.8, M.iron, 8, "ramp_hinge")
        # a toolbox under the deck
        a, d = sorted((s * 11.0, s * 16.8))
        m.box("trim", a, 6.6, -24.0, d, 13.8, -6.0, M.tread_plate(), name="toolbox", split=18)
        m.box("trim", s * 16.9 - 0.15, 7.4, -23.2, s * 16.9 + 0.2, 13.0, -6.8, M.alu, name="toolbox_door")
        for z in (-19.4, -10.6):
            m.box("trim", s * 17.1 - 0.1, 11.2, z - 0.8, s * 17.1 + 0.4, 12.4, z + 0.8, M.black, name="toolbox_latch")
    m.box("trim", -15.4, 18.0, -48, 15.4, 21.9, 70.6, {"*": DARK, "up": deck}, name="deck", split=30)
    for s in (-1, 1):  # painted lines to line the wheels up with
        m.box("trim", s * 11.0 - 0.3, 21.9, -47, s * 11.0 + 0.3, 21.98, 70, YELLOW, name="deck_line", split=30)
    # winch on the gooseneck
    m.box("trim", -9.4, 30.4, -69.0, 9.4, 36.0, -58.6, {"*": M.flat((178, 181, 188), 0.05), "south": M.slats((150, 153, 160), (60, 62, 68), 1.0, 0.5)}, name="winch_box", split=19)
    m.box("trim", -9.8, 35.8, -69.4, 9.8, 36.8, -58.2, M.tread_plate(), name="winch_lid", split=20)
    for x in (-5, 5):
        m.box("trim", x - 0.8, 34.6, -58.4, x + 0.8, 36.0, -57.9, M.black, name="winch_latch")
    P.tube(m, "trim", (-4.0, 32.6, -55.6), (4.0, 32.6, -55.6), 1.8, M.slats((186, 189, 196), (120, 123, 130), 0.5, 0.25, vertical=True), 10, "winch_drum")
    for s in (-1, 1):
        m.box("trim", s * 4.6 - 0.6, 30.4, -57.6, s * 4.6 + 0.6, 35.0, -53.6, M.iron, name="winch_cheek")
    gladhands(m, 24.0, -72.05)
    tape(m, 17.0, 15.0, -46, 70)
    row(m, (-15.4, -2.4, 0, 2.4, 15.4), 44.9, -52.2, M.amber_plain)
    m.box("trim", -16.9, 14.0, 70.2, 16.9, 21.8, 71.8, {"*": DARK}, name="tail_board", split=17)
    m.box("trim", -10.8, 19.6, 71.7, 10.8, 21.4, 72.0, HAZARD, name="tail_hazard", split=11)
    tail(m, 17.6, 20.6, 72.4)
    side_lamps(m, 17.1, 23.2, (-60,), signal=())
    side_lamps(m, 17.0, 16.6, (-20, 20, 62), signal=(-20, 20))
    return m


# ---------------------------------------------------------------- campers

def pane(curtain=(196, 170, 128), bar=None):
    """Painted glass: dark, with the sky across it and curtains drawn back inside."""
    def f(F, rgba):
        a, b = F.a / max(F.w, 1e-6), F.b / max(F.h, 1e-6)
        base = np.array((54, 70, 86.0)) * (1.18 - 0.4 * b)[..., None]
        d = (F.a - F.b * 0.6)
        base = np.where(((np.mod(d, 7.0) < 1.6) | (np.abs(np.mod(d, 7.0) - 2.5) < 0.3))[..., None], base * 1.32 + 10, base)
        side = np.minimum(a, 1 - a) * F.w
        w = np.minimum(F.w * 0.2, 2.6) * (0.7 + 0.5 * np.abs(b - 0.45))
        fold = 0.62 + 0.2 * (np.mod(side, 0.8) < 0.4)
        base = np.where((side < w)[..., None], np.array(curtain) * fold[..., None], base)
        rgba[..., :3] = np.clip(base, 0, 255)
        rgba[..., 3] = 255
        e = np.minimum(np.minimum(F.a, F.w - F.a), np.minimum(F.b, F.h - F.b))
        rgba[e < 0.3, :3] = (26, 27, 30)
        if bar is not None:
            rgba[np.abs(b - bar) * F.h < 0.25, :3] = (40, 42, 46)
    return f


def lit(curtain=(255, 196, 118), bar=None):
    """The same window with the lamps on."""
    def f(F, rgba):
        a, b = F.a / max(F.w, 1e-6), F.b / max(F.h, 1e-6)
        r = np.hypot((a - 0.55) * F.w, (b - 0.3) * F.h) / max(F.w, F.h)
        base = np.array((255, 226, 158.0)) * (1.04 - 0.3 * np.clip(r * 1.6, 0, 1))[..., None]
        side = np.minimum(a, 1 - a) * F.w
        w = np.minimum(F.w * 0.2, 2.6) * (0.7 + 0.5 * np.abs(b - 0.45))
        fold = 0.8 + 0.16 * (np.mod(side, 0.8) < 0.4)
        base = np.where((side < w)[..., None], np.array(curtain) * fold[..., None], base)
        rgba[..., :3] = np.clip(base, 0, 255)
        rgba[..., 3] = 255
        e = np.minimum(np.minimum(F.a, F.w - F.a), np.minimum(F.b, F.h - F.b))
        rgba[e < 0.3, :3] = (60, 44, 26)
        if bar is not None:
            rgba[np.abs(b - bar) * F.h < 0.25, :3] = (96, 70, 40)
    return f


def side_window(m, s, x, z0, z1, y0, y1, curtain=(196, 170, 128), bar=0.42, bone="trim", glow=True):
    m.box(bone, s * x - 0.4, y0 - 0.7, z0 - 0.7, s * x + 0.35, y1 + 0.7, z1 + 0.7, M.black, name="window_frame", split=30)
    m.panel(bone, [(s * (x + 0.42), y0, z0), (s * (x + 0.42), y1, z0), (s * (x + 0.42), y1, z1), (s * (x + 0.42), y0, z1)], pane(curtain, bar), out=(s, 0, 0), name="window", along=(0, 0, 1), grow=0.0)
    if glow:
        m.panel("window_glow", [(s * (x + 0.5), y0, z0), (s * (x + 0.5), y1, z0), (s * (x + 0.5), y1, z1), (s * (x + 0.5), y0, z1)], lit(tuple(min(255, int(c * 1.3)) for c in curtain), bar), out=(s, 0, 0), name="glow_window", along=(0, 0, 1), grow=0.0, ao=0, shades=False)


def end_window(m, d, z, x0, x1, y0, y1, lean=0.0, curtain=(196, 170, 128)):
    """A window in the front (d -1) or back (d 1) wall."""
    with m.placed((lean, 0, 0), ((x0 + x1) / 2, y0, z)):
        a, c = sorted((z - d * 0.4, z + d * 0.35))
        m.box("trim", x0 - 0.7, y0 - 0.7, a, x1 + 0.7, y1 + 0.7, c, M.black, name="window_frame", split=30)
        for bone, dz, mt in (("trim", 0.42, pane(curtain)), ("window_glow", 0.5, lit(tuple(min(255, int(v * 1.3)) for v in curtain)))):
            zz = z + d * dz
            m.panel(bone, [(x0, y0, zz), (x1, y0, zz), (x1, y1, zz), (x0, y1, zz)], mt, out=(0, 0, d), name="window" if bone == "trim" else "glow_window", along=(1, 0, 0), grow=0.0, ao=1.0 if bone == "trim" else 0, shades=bone == "trim")


def roof_kit(m, y, ac, fan, vent):
    """On a camper's roof: air conditioners, a fan hatch, a vent pipe, seams."""
    for z in ac:
        k = lambda zz, d, h: (zz, [(6.2 - d, y - 0.4), (6.2 - d, y + h * 0.6), (4.8 - d, y + h), (0, y + h + 0.2)])
        sh = [k(z, 1.8, 2.6), k(z + 2.6, 0.2, 4.6), k(z + 11.4, 0.0, 4.8), k(z + 14, 1.0, 3.6)]
        m.loft("trim", sh, [WHITE] * 3, name="air_conditioner", out=(0, 1, 0))
        q = Body(m, sh)
        q.cap(z, WHITE, "trim", name="air_conditioner", out=(0, 0, -1))
        q.cap(z + 14, WHITE, "trim", name="air_conditioner", out=(0, 0, 1))
        for s in (-1, 1):
            m.box("trim", s * 6.1 - 0.15, y + 0.5, z + 3.6, s * 6.1 + 0.2, y + 2.6, z + 11.0, M.slats((150, 153, 158), (30, 31, 34), 0.7, 0.35), name="air_conditioner_vent")
    for z in fan:
        m.box("trim", -4.2, y - 0.2, z - 4.2, 4.2, y + 1.2, z + 4.2, M.black, name="fan_vent")
        m.box("trim", -3.8, y + 1.4, z - 3.8, 3.8, y + 2.2, z + 3.8, M.flat((72, 80, 90), 0.03), rot=(5, 0, 0), name="fan_vent_lid")
    for x, z in vent:
        P.tube(m, "trim", (x, y - 0.4, z), (x, y + 2.8, z), 0.75, M.black, 8, "plumbing_vent")
        P.tube(m, "trim", (x, y + 2.6, z), (x, y + 3.3, z), 1.2, M.black, 8, "plumbing_vent_cap")


def camp(m, x, y, z0, z1, reach, cloth, floor, door, chairs, table):
    """The camp that folds out on the kerb side: an awning on two legs with a string of lights, folding steps, chairs, a
    table and a cooler."""
    (c1, c2), X = cloth, x + reach
    # the rolled-up awning's case, on the wall
    m.box("trim", x, y - 1.7, z0 - 0.6, x + 2.2, y + 0.8, z1 + 0.6, WHITE, name="awning_case", split=30)
    for z in (z0 - 1.0, z1 + 0.2):
        m.box("trim", x - 0.1, y - 2.0, z, x + 2.6, y + 1.1, z + 0.9, M.black, name="awning_cap")
    m.bone("awning", (x, y, 0))

    def canvas(F, rgba):
        k = np.mod(np.floor((F.z - z0) / 4.0), 2) == 0
        rgba[..., :3] = np.where(k[..., None], np.array(c1), np.array(c2)) * (1 - 0.05 * (np.mod(F.x * 4, 2) < 1))[..., None]
        rgba[..., 3] = 255
        rgba[np.mod(F.z - z0, 4.0) < 0.2, :3] *= 0.9

    def scallop(F, rgba):
        canvas(F, rgba)
        t = (np.mod(F.z - z0, 4.0) - 2.0) / 2.0
        rgba[F.y < y - 3.9 + 1.5 * t ** 2, 3] = 0
    n = max(1, round((z1 - z0) / 30))
    for i in range(n):
        a, d = z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n
        mid = x + reach * 0.5
        for xa, ya, xb, yb in ((x + 0.4, y, mid, y - 0.9), (mid, y - 0.9, X, y - 0.9)):
            m.panel("awning", [(xa, ya, a), (xb, yb, a), (xb, yb, d), (xa, ya, d)], canvas, out=(0, 1, 0), name="canvas", along=(0, 0, 1), grow=0.1)
        m.panel("awning", [(X + 0.15, y - 0.9, a), (X + 0.15, y - 4.0, a), (X + 0.15, y - 4.0, d), (X + 0.15, y - 0.9, d)], scallop, out=(1, 0, 0), name="valance", along=(0, 0, 1), grow=0.0)
    m.rod("awning", (X - 0.3, y - 1.3, z0), (X - 0.3, y - 1.3, z1), 0.5, M.alu, "awning_bar")
    for z in (z0 + 0.6, z1 - 0.6):
        m.rod("awning", (x + 0.4, y - 0.5, z), (X - 0.2, y - 1.4, z), 0.3, M.alu, "awning_rafter")
        m.rod("awning", (X - 0.3, 0.4, z), (X - 0.3, y - 1.2, z), 0.42, M.alu, "awning_leg")
        m.rod("awning", (X - 0.3, y * 0.62, z), (X - reach * 0.3, y - 1.1, z), 0.25, M.alu, "awning_brace")
        m.box("awning", X - 1.5, 0.0, z - 1.0, X + 0.9, 0.5, z + 1.0, M.black, name="awning_foot")
    # string lights: a sagging wire with coloured bulbs
    m.bone("camp_lights", (x, y, 0))
    wire, bulbs = M.flat((34, 35, 38), 0.03), [(255, 214, 120), (255, 120, 90), (120, 220, 150), (110, 190, 255), (255, 180, 70)]
    step = 8.0
    k = int((z1 - z0) // step)
    pts = [z0 + 1.0 + (z1 - z0 - 2.0) * i / k for i in range(k + 1)]
    for i, (a, d) in enumerate(zip(pts, pts[1:])):
        yy = y - 4.3
        m.rod("camp_lights", (X - 0.4, yy, a), (X - 0.4, yy - 0.8, (a + d) / 2), 0.12, wire, "lights_wire")
        m.rod("camp_lights", (X - 0.4, yy - 0.8, (a + d) / 2), (X - 0.4, yy, d), 0.12, wire, "lights_wire")
        for j, (z, dy) in enumerate(((a + (d - a) * 0.12, 0.2), (a + (d - a) * 0.5, 0.8))):
            cc = bulbs[(i * 2 + j) % len(bulbs)]
            m.box("camp_lights", X - 0.75, yy - dy - 0.5, z - 0.35, X - 0.05, yy - dy, z + 0.35, M.black, name="bulb_cap", ao=0)
            m.box("camp_lights", X - 0.95, yy - dy - 1.7, z - 0.55, X + 0.15, yy - dy - 0.4, z + 0.55, M.flat(cc, 0.02, hi=1.2), name="bulb", ao=0)
    # folding steps
    d0, d1 = door
    m.bone("steps", (x, floor, 0))
    n = 2 if floor < 15 else 3
    for i in range(n):
        yy = floor - (i + 1) * (floor - 1.0) / (n + 0.4) + 0.4
        a = x + i * 4.0
        m.box("steps", a, yy - 0.8, d0, a + 4.4, yy, d1, {"*": M.black, "up": M.tread_plate()}, name="tread")
    for z in (d0 + 0.2, d1 - 0.7):
        m.rod("steps", (x, floor - 1.0, z + 0.25), (x + n * 4.0, 1.2, z + 0.25), 0.4, M.iron, "stringer")
    # chairs and table, opening up from the ground
    m.bone("chairs", (0, 0, 0))
    for (cx, cz, cc) in chairs:
        weave = M.cloth(cc, tuple(int(v * 0.8) for v in cc), 0.5)
        m.box("chairs", cx - 0.2, 6.6, cz - 3.0, cx + 6.4, 7.4, cz + 3.0, weave, name="chair_seat")
        with m.placed((0, 0, 10), (cx, 7.0, cz)):
            m.box("chairs", cx - 0.7, 7.0, cz - 3.0, cx, 15.6, cz + 3.0, weave, name="chair_back")
        for s in (-1, 1):
            zz = cz + s * 3.3
            m.rod("chairs", (cx + 6.4, 0.2, zz), (cx - 0.4, 8.2, zz), 0.28, M.alu, "chair_leg")
            m.rod("chairs", (cx + 0.2, 0.2, zz), (cx + 6.0, 10.8, zz), 0.28, M.alu, "chair_leg")
            m.rod("chairs", (cx - 0.2, 7.4, zz), (cx - 1.8, 15.8, zz), 0.28, M.alu, "chair_post")
            m.box("chairs", cx - 0.8, 10.6, zz - 0.5, cx + 6.6, 11.2, zz + 0.5, M.black, name="chair_arm")
        P.tube(m, "chairs", (cx + 5.4, 11.2, cz - 3.3), (cx + 5.4, 12.6, cz - 3.3), 0.6, M.flat((206, 60, 48), 0.03), 8, "cup", "cup")
    tx0, tx1, tz0, tz1 = table
    m.box("chairs", tx0, 9.0, tz0, tx1, 9.7, tz1, M.planks((178, 134, 84), 1.6), name="table_top")
    for z in (tz0 + 0.8, tz1 - 0.8):
        m.rod("chairs", (tx0 + 0.6, 0.2, z), (tx1 - 0.6, 9.0, z), 0.3, M.alu, "table_leg")
        m.rod("chairs", (tx1 - 0.6, 0.2, z), (tx0 + 0.6, 9.0, z), 0.3, M.alu, "table_leg")
    mx, mz = (tx0 + tx1) / 2, (tz0 + tz1) / 2
    P.tube(m, "chairs", (mx, 9.7, mz), (mx, 10.4, mz), 1.1, M.flat((40, 110, 70), 0.03), 8, "lantern_base")
    P.tube(m, "chairs", (mx, 10.4, mz), (mx, 12.2, mz), 0.85, M.flat((255, 224, 150), 0.02, edged=False), 8, "lantern_glass")
    P.tube(m, "chairs", (mx, 12.2, mz), (mx, 12.9, mz), 1.1, M.flat((40, 110, 70), 0.03), 8, "lantern_top")
    P.tube(m, "chairs", (tx0 + 1.6, 9.7, tz0 + 1.8), (tx0 + 1.6, 10.9, tz0 + 1.8), 0.6, M.flat((228, 230, 233), 0.03), 8, "mug")
    m.box("chairs", tx1 - 3.0, 9.7, tz1 - 3.0, tx1 - 0.6, 10.1, tz1 - 0.8, M.on(M.flat((206, 60, 48), 0.03)), name="book")
    # a cooler and a doormat
    qx, qz = x + 7.0, door[1] + 5.0
    m.box("chairs", qx, 0.0, qz, qx + 5.0, 4.0, qz + 7.0, M.flat((44, 108, 196), 0.04), name="cooler")
    m.box("chairs", qx - 0.25, 4.0, qz - 0.25, qx + 5.25, 5.0, qz + 7.25, WHITE, name="cooler_lid")
    m.box("chairs", qx + 1.8, 5.0, qz + 2.4, qx + 3.2, 5.5, qz + 4.6, M.black, name="cooler_handle")
    m.box("chairs", x + n * 4.0 + 1.0, 0.0, d0 - 1.0, x + n * 4.0 + 8.0, 0.35, d1 + 1.0, M.cloth((150, 60, 48), (190, 150, 96), 1.0), name="doormat")


def camper_door(m, x, z0, z1, y0, y1, curtain):
    """A camper's front door, on the kerb side: a raised panel, a window with a blind, a lock and a grab handle."""
    m.box("trim", x - 0.1, y0 - 0.6, z0 - 0.6, x + 0.2, y1 + 0.6, z1 + 0.6, ALU, name="door_frame", split=20)
    m.box("body", x - 0.1, y0, z0, x + 0.4, y1, z1, M.paint_edged, name="door", split=20)
    side_window(m, 1, x + 0.35, z0 + 2.0, z1 - 2.0, y1 - 10.6, y1 - 2.4, curtain, bar=None)
    m.box("trim", x + 0.3, y0 + 11.0, z0 + 0.8, x + 1.0, y0 + 13.4, z0 + 2.0, M.black, name="door_lock")
    m.box("trim", x + 0.9, y0 + 11.4, z0 + 0.9, x + 1.2, y0 + 12.0, z0 + 2.8, M.chrome, name="door_handle")
    m.rod("trim", (x + 1.4, y0 + 8.0, z1 + 1.6), (x + 1.4, y0 + 18.0, z1 + 1.6), 0.35, M.chrome, "grab_handle")
    for y in (y0 + 8.0, y0 + 18.0):
        m.box("trim", x - 0.1, y - 0.5, z1 + 1.1, x + 1.6, y + 0.5, z1 + 2.1, M.chrome, name="grab_handle_foot")
    m.box("trim", x - 0.1, y1 + 1.0, z0 + 3.0, x + 0.9, y1 + 3.0, z1 - 3.0, M.black, name="porch_light_base")
    m.box("lights", x + 0.3, y1 + 1.3, z0 + 3.4, x + 1.3, y1 + 2.7, z1 - 3.4, M.warm, name="porch_light")


def back_ladder(m, x0, x1, y0, y1, z):
    for x in (x0, x1):
        m.rod("trim", (x, y0, z + 1.6), (x, y1 + 0.8, z + 1.6), 0.4, M.alu, "ladder_rail")
        m.rod("trim", (x, y1 + 0.8, z + 1.6), (x, y1 + 0.8, z - 3.0), 0.4, M.alu, "ladder_rail")
        for y in (y0 + 2, (y0 + y1) / 2, y1 - 3):
            m.rod("trim", (x, y, z), (x, y, z + 1.6), 0.3, M.alu, "ladder_foot")
    n = int((y1 - y0) // 4.4)
    for i in range(n):
        y = y0 + 2.4 + i * (y1 - y0 - 3) / n
        m.rod("trim", (x0, y, z + 1.6), (x1, y, z + 1.6), 0.34, M.alu, "ladder_rung")


def spare_on_back(m, x, y, z, r=5.6):
    m.ring("trim", (x, y, z + 1.5), r * 0.6, r, 1.5, 16, RUB, 2, "spare_tyre", "sptyre")
    P.roundel(m, "trim", (x, y, z + 2.2), 2, 1, r * 0.62, M.flat((206, 209, 215), 0.04), "spare_rim")
    P.roundel(m, "trim", (x, y, z + 2.32), 2, 1, r * 0.24, M.flat((150, 154, 162), 0.04), "spare_hub")
    for i in range(5):
        a = 2 * math.pi * i / 5
        m.box("trim", x + 2.2 * math.cos(a) - 0.3, y + 2.2 * math.sin(a) - 0.3, z + 2.0, x + 2.2 * math.cos(a) + 0.3, y + 2.2 * math.sin(a) + 0.3, z + 2.6, M.chrome, name="lug_nut", share="splug")


def ball_hitch(m, zc, x0, z1, ball=True):
    """The A-frame tongue of a bumper-pull: its coupler, jack, safety chains; and the pickup's ball mount."""
    for s in (-1, 1):
        m.rod("trim", (s * x0, 10.0, z1 + 2.0), (s * 1.2, 10.0, zc + 5.4), (1.5, 0.9), DARK, "tongue_rail")
        m.rod("trim", (s * 1.8, 8.6, zc + 7.0), (s * 2.4, 6.4, zc + 1.8), 0.22, M.chrome, "safety_chain")
        m.rod("trim", (s * 2.4, 6.4, zc + 1.8), (s * 1.4, 7.4, zc - 2.0), 0.22, M.chrome, "safety_chain")
    m.box("trim", -1.7, 8.6, zc + 1.8, 1.7, 11.6, zc + 8.4, DARK, name="coupler_neck")
    m.box("trim", -2.0, 9.8, zc - 3.0, 2.0, 12.4, zc + 4.0, M.flat((178, 181, 188), 0.06), name="coupler")
    m.box("trim", -2.3, 8.8, zc - 2.4, 2.3, 10.2, zc + 2.4, M.flat((178, 181, 188), 0.06), name="coupler")
    m.box("trim", -0.5, 12.2, zc - 1.0, 0.5, 13.0, zc + 3.4, M.flat((206, 40, 36), 0.03), rot=(-10, 0, 0), name="coupler_latch")
    # the jack
    P.tube(m, "trim", (0, 4.0, zc + 6.0), (0, 21.6, zc + 6.0), 1.2, M.black, 10, "jack_post")
    P.tube(m, "trim", (0, 1.0, zc + 6.0), (0, 4.2, zc + 6.0), 0.8, M.chrome, 8, "jack_tube")
    m.box("trim", -2.2, 0.0, zc + 3.8, 2.2, 0.8, zc + 8.2, M.iron, name="jack_foot")
    m.box("trim", -1.5, 21.4, zc + 4.4, 1.5, 23.4, zc + 7.6, M.black, name="jack_head")
    m.rod("trim", (0, 23.0, zc + 7.4), (0, 23.0, zc + 10.4), 0.3, M.chrome, "jack_crank")
    P.tube(m, "trim", (0, 23.0, zc + 10.0), (0, 25.2, zc + 10.0), 0.55, RUB, 6, "jack_knob")
    m.bone("ball_mount", (0, 10, zc))
    P.tube(m, "ball_mount", (0, 8.6, zc), (0, 10.8, zc), 1.35, M.chrome, 10, "ball")
    P.tube(m, "ball_mount", (0, 7.4, zc), (0, 8.8, zc), 0.8, M.chrome, 8, "ball_neck")
    m.box("ball_mount", -1.6, 6.0, zc - 3.0, 1.6, 7.6, zc + 2.0, M.iron, name="ball_bar")
    m.box("ball_mount", -1.0, 6.0, zc - 11.0, 1.0, 7.6, zc - 2.8, M.iron, name="ball_shank")
    m.rod("ball_mount", (-2.0, 6.8, zc - 7.6), (2.0, 6.8, zc - 7.6), 0.35, M.chrome, "ball_pin")


def light_axles(m, y, r, zs, x, W, width=5.0, fender=None):
    for i, z in enumerate(zs):
        twin(m, z, y, r, x, width, ("wheel_l%d" % (i + 1), "wheel_r%d" % (i + 1)), lugs=6)
        for s in (-1, 1):
            for j in range(3):
                m.box("trim", s * 10.2 - 0.8, y + 0.9 + j * 0.6, z - 5.4 + j * 1.5, s * 10.2 + 0.8, y + 1.4 + j * 0.6, z + 5.4 - j * 1.5, M.iron, name="leaf_spring")


def jacks(m, spots, top, bone="jacks"):
    m.bone(bone, (0, top, 0))
    for x, z in spots:
        for s in (-1, 1):
            P.tube(m, bone, (s * x, 0.8, z), (s * x, top * 0.6, z), 0.7, M.chrome, 8, "jack", "stab")
            m.box(bone, s * x - 1.1, top * 0.5, z - 1.1, s * x + 1.1, top, z + 1.1, M.black, name="jack_tube")
            m.box(bone, s * x - 2.0, 0.0, z - 2.0, s * x + 2.0, 0.9, z + 2.0, M.iron, name="jack_pad")


def camper():
    m = Model("camper", "Camper")
    CUR = (84, 150, 150)
    p = lambda W, y0, yt: [(W - 0.9, y0), (W, y0 + 1.2), (W, 30.0), (W, yt - 2.0), (W - 1.0, yt - 0.5), (W - 3.4, yt), (0, yt + 0.4)]
    b = Body(m, [(-44.6, p(15.2, 15.6, 36.4)), (-43.4, p(16.2, 13.6, 41.0)), (-41.0, p(16.8, 12.4, 44.6)), (-37.0, p(17.0, 12.0, 47.0)), (-33.0, p(17.0, 12.0, 47.6)), (42.6, p(17.0, 12.0, 47.6)), (44.0, p(16.4, 12.6, 46.6))], [(6, 4, 7.2), (6, 18, 7.2)])
    b.skin(step=26.0)
    b.cap(-44.6)
    b.cap(44.0, out=(0, 0, 1))
    m.box("trim", -16.0, 11.2, -42.0, 16.0, 12.2, 43.4, DARK, name="underside", split=30)
    for s in (-1, 1):
        m.box("trim", s * 12.0 - 1.0, 8.6, -44, s * 12.0 + 1.0, 11.4, 44, DARK, name="frame_rail", split=30)
        m.rod("trim", (s * 16.4, 47.0, -36), (s * 16.4, 47.0, 43.0), 0.3, ALU, "roof_rail")
        m.box("trim", s * 16.9 - 0.4, 11.4, -40.0, s * 16.9 + 0.25, 12.4, -3.6, ALU, name="skirt_rail", split=30)
        m.box("trim", s * 16.9 - 0.4, 11.4, 25.6, s * 16.9 + 0.25, 12.4, 43.0, ALU, name="skirt_rail", split=30)
    # stripes: three bands that sweep up at the back
    bands = [((196, 92, 44), 17.0, 19.4), ((232, 164, 66), 20.0, 21.6), ((44, 128, 132), 22.2, 24.6)]
    t = M.Sheet("zy", -46, 10, 46, 48, facing=0.4)
    for cc, y0, y1 in bands:
        t.poly([(-46, y0), (22, y0), (38, y0 + 16), (46, y0 + 20), (46, y1 + 20.6), (37, y1 + 16.6), (20.6, y1), (-46, y1)], cc)
    b.patch("trim", -41.0, 42.6, 16.4, 46.0, M.decal(t), 0.09, step=26, name="stripe", cut=b.cut)
    f = M.Sheet("xy", -17, 10, 17, 48, facing=0.4)
    for cc, y0, y1 in bands:
        f.rect(-17, y0, 17, y1, cc)
    m.panel("trim", [(-15.0, 16.6, -44.75), (15.0, 16.6, -44.75), (15.0, 25.0, -44.75), (-15.0, 25.0, -44.75)], M.decal(f), out=(0, 0, -1), name="stripe", ao=0.5)
    sg = M.Sheet("zy", -46, 10, 46, 48)
    sg.read, sg.about = True, -29.0
    sg.text(-29.0, 28.2, "WANDER", (44, 128, 132), 0.5, bold=True)
    for s in (-1, 1):
        m.panel("trim", [(s * 17.1, 26.0, -40.0), (s * 17.1, 30.2, -40.0), (s * 17.1, 30.2, -18.0), (s * 17.1, 26.0, -18.0)], M.decal(sg), out=(s, 0, 0), name="signwriting", ao=0.5)
    m.box("trim", -14.8, 13.8, -45.1, 14.8, 16.6, -44.2, M.tread_plate(), name="stone_guard", split=15)
    # ---- windows
    end_window(m, -1, -44.7, -11.0, 11.0, 27.4, 34.6, 0.0, CUR)
    end_window(m, 1, 44.1, 0.4, 12.6, 31.6, 39.6, 0.0, CUR)
    side_window(m, -1, 17.0, -34.0, -20.0, 31.4, 41.0, CUR)
    side_window(m, -1, 17.0, 6.0, 24.0, 31.4, 41.0, CUR)
    side_window(m, 1, 17.0, -34.0, -22.0, 31.4, 41.0, CUR)
    side_window(m, 1, 17.0, 10.0, 26.0, 31.4, 41.0, CUR)
    camper_door(m, 17.0, -11.4, -0.6, 13.4, 42.4, CUR)
    for s, z0, z1, y0, y1 in ((-1, -37, -21, 13.6, 22.4), (1, -37, -21, 13.6, 22.4), (1, 28.6, 40.0, 13.6, 22.4), (-1, 28.6, 40.0, 13.6, 22.4)):
        x = s * 17.05
        for a, d, e, g in ((z0, z1, y0, y0 + 0.4), (z0, z1, y1 - 0.4, y1), (z0, z0 + 0.4, y0, y1), (z1 - 0.4, z1, y0, y1)):
            m.box("trim", x - 0.15, e, a, x + 0.2, g, d, ALU, name="hatch_frame", split=20)
        m.box("trim", x - 0.1, y0 + 1.0, (z0 + z1) / 2 - 1.0, x + 0.35, y0 + 2.2, (z0 + z1) / 2 + 1.0, M.black, name="hatch_latch")
    # water, power and a vent on the left
    for z, cc in ((-6.0, (228, 230, 233)), (-1.0, (40, 42, 46))):
        m.box("trim", -17.35, 24.6, z - 1.6, -16.9, 27.8, z + 1.6, M.flat(cc, 0.03), name="hookup")
    m.box("trim", -17.3, 26.0, 29.0, -16.9, 32.0, 38.0, M.slats((214, 216, 220), (120, 122, 126), 1.0, 0.6), name="fridge_vent")
    roof_kit(m, 47.8, (-6,), (24,), ((-8, 12),))
    # ---- tongue: propane bottles in a tray, a battery box
    ball_hitch(m, -64.0, 11.0, -44.0)
    for s in (-1, 1):
        P.tube(m, "trim", (s * 3.8, 12.0, -50.6), (s * 3.8, 20.0, -50.6), 3.0, PLAIN, 12, "propane", "propane")
        P.tube(m, "trim", (s * 3.8, 20.0, -50.6), (s * 3.8, 21.2, -50.6), 2.1, PLAIN, 12, "propane_shoulder", "propshoulder")
        P.tube(m, "trim", (s * 3.8, 21.2, -50.6), (s * 3.8, 22.8, -50.6), 0.7, M.gold, 8, "propane_valve", "propvalve")
        m.box("trim", s * 3.8 - 1.7, 21.2, -51.0, s * 3.8 + 1.7, 23.4, -50.2, WHITE, name="propane_collar")
    m.box("trim", -7.4, 11.4, -53.8, 7.4, 12.2, -47.4, DARK, name="propane_tray")
    m.box("trim", -0.7, 12.0, -51.0, 0.7, 24.4, -50.2, M.iron, name="propane_strap")
    m.box("trim", -3.0, 12.0, -47.4, 3.0, 16.0, -45.4, M.black, name="battery_box")
    # ---- axles, bumper, tail
    light_axles(m, 6, 6, (4, 18), 14.4, 17.0, 5.0)
    P.well(m, 11.0, 16.9, 6, 4, 7.3, wall=False)
    P.well(m, 11.0, 16.9, 6, 18, 7.3, wall=False)
    for z in (4, 18):
        P.flare(m, 16.8, 6, z, 7.2, 0.5, 0.6, 10, 165, M.black, bone="trim")
    m.box("trim", -17.0, 8.0, 44.2, 17.0, 11.2, 47.0, M.flat((60, 62, 68), 0.08), name="bumper", split=17)
    m.box("trim", -16.4, 9.0, 46.9, 16.4, 10.2, 47.2, M.reflector(), name="bumper_tape", split=17)
    spare_on_back(m, 5.0, 21.4, 44.0)
    back_ladder(m, -13.0, -8.0, 24.0 - 11.0, 47.0, 44.0)
    for s in (-1, 1):
        a, d = sorted((s * 13.2, s * 16.0))
        m.box("trim", a - 0.3, 12.8, 43.6, d + 0.3, 22.4, 44.5, M.black, name="taillight_bezel")
        m.box("lights", a, 18.6, 44.0, d, 22.0, 44.9, M.red, name="taillight")
        q = (a, 15.6, 44.0, d, 18.2, 44.9)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("lights", a, 13.1, 44.0, d, 15.2, 44.9, M.reverse, name="reverse_lamp")
    row(m, (-13, -2.4, 0, 2.4, 13), 44.0, 44.1, M.red, back=True)
    row(m, (-10, 10), 38.6, -43.6, M.amber_plain)
    side_lamps(m, 17.1, 44.0, (-36,))
    side_lamps(m, 17.1, 14.2, (-39.4, 41.4))
    m.bone("window_glow")
    camp(m, 17.0, 46.0, -30.0, 30.0, 28.0, ((36, 128, 138), (240, 236, 222)), 13.0, (-11.0, -1.0), ((32.6, -22.0, (46, 120, 66)), (32.6, 14.0, (52, 92, 168))), (32.0, 40.0, -9.0, 1.0))
    jacks(m, ((12.0, -40.0), (12.0, 38.0)), 9.0)
    return m


def fifth_wheel_camper():
    m = Model("fifth_wheel_camper", "Fifth-Wheel Camper")
    CUR = (150, 66, 62)
    top = lambda W, y0, yt: [(W - 0.9, y0), (W, y0 + 1.2), (W, 42.0), (W, yt - 2.2), (W - 1.0, yt - 0.6), (W - 3.6, yt), (0, yt + 0.4)]
    b = Body(m, [(-73.0, top(14.4, 33.0, 53.0)), (-71.4, top(15.8, 30.4, 58.0)), (-68.0, top(16.7, 27.6, 61.6)), (-63.0, top(17.0, 26.2, 63.6)), (-30.0, top(17.0, 26.0, 64.0))])
    b.skin(step=34.0)
    b.cap(-73.0)
    lo = Body(m, [(-30.0, top(17.0, 16.0, 64.0)), (70.6, top(17.0, 16.0, 64.0)), (72.0, top(16.4, 16.6, 63.0))], [(7, 44, 8.6), (7, 58, 8.6)])
    lo.skin(step=34.0)
    lo.cap(-30.0, y1=27.0)
    lo.cap(72.0, out=(0, 0, 1))
    m.box("trim", -16.0, 25.2, -68.0, 16.0, 26.3, -30.0, DARK, name="overhang_floor", split=20)
    m.box("trim", -16.0, 15.2, -29.6, 16.0, 16.2, 71.6, DARK, name="underside", split=34)
    # ---- the pin box, kingpin, legs
    m.panel("trim", [(-6.0, 26.0, -40.0), (6.0, 26.0, -40.0), (6.0, 19.0, -48.0), (-6.0, 19.0, -48.0)], DARK, out=(0, 0, 1), name="pin_box")
    m.box("trim", -6.0, 19.0, -64.0, 6.0, 26.0, -48.0, DARK, name="pin_box", split=16)
    m.box("trim", -11.6, 18.0, -65.0, 11.6, 19.0, -47.0, M.flat((70, 72, 78), 0.12), name="kingpin_plate")
    P.tube(m, "trim", (0, 15.8, -56), (0, 18.1, -56), 1.0, M.chrome, 10, "kingpin")
    P.tube(m, "trim", (0, 15.6, -56), (0, 16.4, -56), 1.4, M.chrome, 10, "kingpin")
    for s in (-1, 1):
        m.box("trim", s * 13 - 1.3, 5.0, -36.3, s * 13 + 1.3, 26.0, -33.7, M.black, name="landing_leg", split=21)
        m.box("trim", s * 13 - 0.9, 1.0, -35.9, s * 13 + 0.9, 5.4, -34.1, M.chrome, name="landing_leg_inner")
        m.box("trim", s * 13 - 2.2, 0.0, -37.2, s * 13 + 2.2, 1.0, -32.8, M.iron, name="landing_foot")
        m.box("trim", s * 11.0 - 1.0, 12.0, -29.0, s * 11.0 + 1.0, 15.4, 71.0, DARK, name="frame_rail", split=34)
        m.rod("trim", (s * 16.4, 63.3, -62.0), (s * 16.4, 63.3, 71.0), 0.3, ALU, "roof_rail")
    m.box("trim", -11.8, 20.0, -35.6, 11.8, 21.6, -34.4, M.black, name="leg_crossbar", split=24)
    m.box("trim", 9.0, 20.4, -37.2, 12.0, 24.6, -36.0, M.iron, name="leg_motor")
    # ---- swooshes
    t = M.Sheet("zy", -74, 14, 74, 66, facing=0.4)
    for cc, o in (((120, 34, 40), 0.0), ((186, 60, 58), 3.6), ((96, 100, 108), 6.8)):
        w = 2.8 if o < 5 else 1.6
        t.poly([(-62.6 + o * 0.6, 34 + o), (-46, 34 + o), (-24, 19 + o), (30, 19 + o), (74, 29 + o * 1.3), (74, 29 + o * 1.3 + w), (30, 19 + o + w), (-22.6, 19 + o + w), (-45, 34 + o + w), (-62.6 + (o + w) * 0.6, 34 + o + w)], cc)
    b.patch("trim", -62.9, -30.0, 28.0, 45.0, M.decal(t), 0.09, step=34, name="stripe")
    lo.patch("trim", -30.0, 70.6, 18.0, 42.0, M.decal(t), 0.09, step=34, name="stripe", cut=lo.cut)
    sg = M.Sheet("zy", -74, 14, 74, 66)
    sg.read, sg.about = True, -47.4
    sg.text(-47.4, 57.6, "GRAND WANDER", (120, 34, 40), 0.42, bold=True)
    for s in (-1, 1):
        m.panel("trim", [(s * 17.1, 55.8, -62.9), (s * 17.1, 59.4, -62.9), (s * 17.1, 59.4, -31.0), (s * 17.1, 55.8, -31.0)], M.decal(sg), out=(s, 0, 0), name="signwriting", ao=0.5)
    m.box("trim", -13.8, 31.0, -73.5, 13.8, 34.6, -72.6, M.tread_plate(), name="stone_guard", split=14)
    # ---- windows and the door
    end_window(m, -1, -73.1, -10.6, 10.6, 38.4, 49.6, 0.0, CUR)
    end_window(m, 1, 72.1, -13.0, 3.0, 40.0, 50.0, 0.0, CUR)
    for s, z0, z1, y0, y1 in ((-1, -61, -47, 43, 52.6), (1, -61, -47, 43, 52.6), (-1, -16, -4, 39, 51), (-1, 46, 62, 39, 51), (1, 5, 22, 39, 51), (1, 42, 57, 39, 51)):
        side_window(m, s, 17.0, z0, z1, y0, y1, CUR)
    camper_door(m, 17.0, -27.4, -16.6, 17.6, 54.6, CUR)
    for s, z0, z1, y0, y1 in ((-1, -27, -8, 17.6, 25.0), (1, -10, 6, 17.6, 25.0), (1, 12, 28, 17.6, 25.0)):
        x = s * 17.12
        for a, d, e, g in ((z0, z1, y0, y0 + 0.4), (z0, z1, y1 - 0.4, y1), (z0, z0 + 0.4, y0, y1), (z1 - 0.4, z1, y0, y1)):
            m.box("trim", x - 0.15, e, a, x + 0.2, g, d, ALU, name="hatch_frame", split=20)
        m.box("trim", x - 0.1, y0 + 1.0, (z0 + z1) / 2 - 1.0, x + 0.35, y0 + 2.2, (z0 + z1) / 2 + 1.0, M.black, name="hatch_latch")
    m.box("trim", -17.35, 29.0, 36.4, -16.9, 32.2, 39.6, WHITE, name="hookup")
    m.box("trim", -17.35, 29.0, 41.4, -16.9, 32.2, 44.6, M.black, name="hookup")
    roof_kit(m, 64.2, (-52, 10), (44, -26), ((8, 34), (-8, 58)))
    # ---- the slide-out room, with its own window and a little awning of its own
    m.bone("slide", (-17, 0, 0))
    m.box("slide", -21.0, 25.0, 0.4, -17.0, 58.0, 31.6, M.paint_edged, name="slide_room", split=34)
    m.box("slide", -21.3, 24.4, 0.0, -17.0, 25.4, 32.0, M.dark_paint, name="slide_edge", split=32)
    m.box("slide", -21.3, 57.6, 0.0, -17.0, 58.6, 32.0, M.dark_paint, name="slide_edge", split=32)
    for z in (0.0, 31.2):
        m.box("slide", -21.3, 25.2, z, -20.6, 57.8, z + 0.8, M.dark_paint, name="slide_edge", split=20)
    m.box("slide", -21.3, 37.4, 7.4, -20.8, 51.2, 24.6, M.black, name="window_frame", split=20)
    m.panel("slide", [(-21.4, 38.0, 8.0), (-21.4, 50.6, 8.0), (-21.4, 50.6, 24.0), (-21.4, 38.0, 24.0)], pane(CUR, 0.42), out=(-1, 0, 0), along=(0, 0, 1), grow=0.0, name="window")
    m.panel("trim", [(-16.9, 60.2, -1.0), (-21.8, 59.0, -1.0), (-21.8, 59.0, 33.0), (-16.9, 60.2, 33.0)], M.flat((236, 236, 232), 0.03), out=(0, 1, 0), name="slide_topper")
    m.box("trim", -22.2, 58.7, -1.4, -21.4, 59.5, 33.4, ALU, name="slide_topper_bar", split=36)
    # ---- axles, bumper, tail
    light_axles(m, 7, 7, (44, 58), 14.6, 17.0, 5.0)
    for z in (44, 58):
        P.well(m, 11.0, 16.9, 7, z, 8.7, wall=False)
        P.flare(m, 16.8, 7, z, 8.6, 0.5, 0.6, 10, 165, M.black, bone="trim")
    m.box("trim", -17.0, 12.0, 72.2, 17.0, 15.6, 75.0, M.flat((60, 62, 68), 0.08), name="bumper", split=17)
    m.box("trim", -16.4, 13.2, 74.9, 16.4, 14.4, 75.2, M.reflector(), name="bumper_tape", split=17)
    back_ladder(m, 7.0, 12.6, 18.0, 63.2, 72.0)
    for s in (-1, 1):
        a, d = sorted((s * 13.4, s * 16.0))
        m.box("trim", a - 0.3, 17.4, 71.6, d + 0.3, 29.6, 72.5, M.black, name="taillight_bezel")
        m.box("lights", a, 24.4, 72.0, d, 29.2, 72.9, M.red, name="taillight")
        q = (a, 20.8, 72.0, d, 24.0, 72.9)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("lights", a, 17.8, 72.0, d, 20.4, 72.9, M.reverse, name="reverse_lamp")
    row(m, (-13, -2.4, 0, 2.4), 60.2, 72.1, M.red, back=True)
    side_lamps(m, 17.1, 60.4, (-28,))
    side_lamps(m, 17.1, 17.4, (68,), signal=(68,))
    m.bone("window_glow")
    camp(m, 17.0, 60.0, -10.0, 50.0, 31.0, ((150, 42, 50), (240, 236, 222)), 17.0, (-27.0, -17.0), ((36.6, -2.0, (46, 120, 66)), (36.6, 34.0, (150, 42, 50))), (36.0, 44.0, 11.0, 21.0))
    jacks(m, ((12.0, 66.0),), 16.0)
    return m


# ---------------------------------------------------------------- livestock

def straw(F, rgba):
    """Straw over boards."""
    from kit import hash3
    M.planks((128, 104, 72), 4.0)(F, rgba)
    for k, (dx, dz) in enumerate(((1.0, 0.35), (0.4, 1.0), (0.9, -0.6))):
        c = np.floor(F.x * 4 * dx + F.z * 4 * dz).astype(int)
        e = np.floor((F.x * dz - F.z * dx) * 0.9).astype(int)
        on = hash3(c, e, np.zeros_like(c) + k, 9) > 0.8
        rgba[on, :3] = np.array((214, 184, 98)) * (0.86 + 0.1 * k)


def gate(m, pivot, x, y1, z, n):
    """The back gate, which swings down for a ramp: a ribbed panel with cleats, hinges, latches and lift springs."""
    m.bone("ramp", pivot)
    y0 = pivot[1]
    rib = M.flat((186, 189, 196), 0.06)
    m.box("ramp", -x, y0, z, x, y1, z + 0.8, {"*": rib, "north": M.tread_plate((120, 123, 130)), "south": M.on(rib)}, name="ramp_deck", split=18)
    for s in (-1, 1):
        m.box("ramp", s * x - 0.6, y0, z - 0.1, s * x + 0.6, y1, z + 1.8, STEEL, name="ramp_side", split=18)
        m.box("ramp", s * x * 0.33 - 0.5, y0 + 0.4, z + 0.7, s * x * 0.33 + 0.5, y1 - 0.4, z + 1.5, STEEL, name="ramp_stile", split=18)
        m.box("ramp", s * (x - 3) - 1.8, y1 - 3.6, z + 1.4, s * (x - 3) + 1.8, y1 - 2.4, z + 2.3, M.chrome, name="ramp_latch")
        m.box("ramp", s * (x - 3) - 0.5, y1 - 5.0, z + 1.2, s * (x - 3) + 0.5, y1 - 2.4, z + 2.1, M.chrome, name="ramp_latch")
        P.tube(m, "ramp", (s * (x - 4), y0 + 0.2, z + 0.6), (s * (x - 1), y0 + 0.2, z + 0.6), 0.8, M.iron, 8, "ramp_hinge", "rhinge")
        for i in range(n):  # cleats on the inside, to walk up
            y = y0 + 3 + i * (y1 - y0 - 4) / n
            a, d = sorted((s * 0.6, s * (x - 1.4)))
            m.box("ramp", a, y, z - 0.45, d, y + 0.7, z + 0.05, M.iron, name="ramp_cleat")
    for i in range(3):
        y = y0 + 0.4 + i * (y1 - y0 - 1.4) / 2
        m.box("ramp", -x, y, z + 0.7, x, y + 1.0, z + 1.6, STEEL, name="ramp_rib", split=18)


def livestock_trailer():
    m = Model("livestock_trailer", "Livestock Trailer")
    W = 16.0
    # ---- a rounded nose
    p = lambda w, y0, yt: [(w - 0.6, y0), (w, y0 + 0.8), (w, 27.0), (w, yt - 1.6), (w - 1.8, yt), (0, yt + 0.4)]
    b = Body(m, [(-45.0, p(10.6, 14.6, 39.0)), (-43.8, p(13.2, 13.0, 41.0)), (-41.6, p(15.4, 12.2, 42.4)), (-39.4, p(16.0, 12.0, 43.0)), (-36.6, p(16.0, 12.0, 43.0))])
    b.skin()
    b.cap(-45.0)
    m.panel("trim", [(-15.4, 13.8, -36.6), (15.4, 13.8, -36.6), (15.4, 42.6, -36.6), (-15.4, 42.6, -36.6)], M.on(M.flat((168, 171, 178), 0.06)), out=(0, 0, 1), name="nose_lining")
    # ---- sides: solid below, rails with gaps above, on posts
    for s in (-1, 1):
        def band(y0, y1, name, th=0.9):
            a, d = sorted((s * (W - th), s * W))
            m.box("body", a, y0, -36.8, d, y1, 40.0, M.paint_edged, name=name, split=26)
        band(12.0, 23.0, "side_panel")
        for y in (25.6, 30.2, 34.8):
            band(y, y + 2.2, "slat")
        band(39.4, 42.6, "top_rail")
        for z in (-36.4, -21.4, -6.4, 8.6, 23.6, 38.4):
            m.box("body", s * 16.2 - 0.6, 12.0, z - 0.9, s * 16.2 + 0.6, 42.6, z + 0.9, M.paint_edged, name="post", split=31)
            m.box("trim", s * 15.0 - 0.3, 14.0, z - 0.7, s * 15.0 + 0.3, 42.6, z + 0.7, M.flat((150, 153, 160), 0.06), name="post_inner", split=31)
        m.box("trim", s * 16.1 - 0.4, 21.8, -36.4, s * 16.1 + 0.5, 23.2, 39.0, ALU, name="rub_rail", split=26)
        # a side door for a farmer, with its handle
        for a, d, e, g in ((-20.4, -7.6, 13.0, 13.5), (-20.4, -7.6, 21.0, 21.5), (-20.4, -19.9, 13.0, 21.5), (-8.1, -7.6, 13.0, 21.5)):
            m.box("trim", s * 16.05 - 0.15, e, a, s * 16.05 + 0.15, g, d, M.black, name="hatch_frame")
        m.box("trim", s * 16.2 - 0.2, 16.8, -10.2, s * 16.2 + 0.4, 17.8, -8.6, M.chrome, name="hatch_latch")
        # fenders: a shared one over both wheels, tread plate
        a, d = sorted((s * 14.4, s * 17.8))
        m.box("trim", a, 12.6, -2.6, d, 13.6, 20.6, {"*": ALU, "up": M.tread_plate()}, name="fender", split=24)
        m.panel("trim", [(a, 13.55, -2.6), (d, 13.55, -2.6), (d, 7.4, -6.6), (a, 7.4, -6.6)], ALU, out=(0, 1, -1), name="fender")
        m.panel("trim", [(a, 13.55, 20.6), (d, 13.55, 20.6), (d, 7.4, 24.6), (a, 7.4, 24.6)], ALU, out=(0, 1, 1), name="fender")
        m.box("trim", s * 11.6 - 1.0, 8.6, -44, s * 11.6 + 1.0, 11.8, 40, DARK, name="frame_rail", split=30)
        m.box("trim", s * 17.7 - 0.1, 12.7, 6.0, s * 17.7 + 0.2, 13.4, 12.0, M.reflector(), name="reflective_tape")
    # ---- roof: a shallow arch of ribbed sheets with bows inside
    k = lambda z: (z, [(16.6, 42.4), (16.6, 43.2), (12.0, 44.6), (0, 45.2)])
    roof = Body(m, [k(-38.4), k(1.4), k(41.2)])
    roof.skin(step=26.0)
    roof.cap(-38.4, out=(0, 0, -1))
    roof.cap(41.2, out=(0, 0, 1))
    m.panel("trim", [(-16.2, 42.4, -38.2), (16.2, 42.4, -38.2), (16.2, 42.4, 41.0), (-16.2, 42.4, 41.0)], M.slats((160, 163, 170), (120, 123, 130), 15.0, 14.0), out=(0, -1, 0), name="roof_lining")
    for z in range(-30, 40, 14):
        m.box("body", -12.0, 44.4, z - 0.5, 12.0, 45.5, z + 0.5, M.paint, name="roof_rib", split=24)
    for z in (-16, 12):
        m.box("trim", -4.0, 45.0, z - 4.0, 4.0, 46.6, z + 4.0, M.black, name="roof_vent")
        m.box("trim", -4.6, 46.8, z - 4.6, 4.6, 47.5, z + 4.6, ALU, rot=(4, 0, 0), name="roof_vent_lid")
    m.box("trim", -15.4, 11.8, -40, 15.4, 14.0, 39.8, {"*": DARK, "up": straw}, name="floor", split=30)
    # ---- nose: vents, a tack box, a window, spare
    for s in (-1, 1):
        a, d = sorted((s * 2.8, s * 8.8))
        m.box("trim", a, 31.0, -45.4, d, 36.6, -44.8, {"*": M.black, "north": M.slats((150, 153, 160), (30, 31, 34), 1.1, 0.55)}, name="nose_vent")
    m.box("trim", -10.4, 14.8, -45.5, 10.4, 19.0, -44.6, M.tread_plate(), name="stone_guard", split=11)
    m.box("trim", -5.6, 11.6, -51.0, 5.6, 17.4, -45.6, M.tread_plate(), name="toolbox")
    m.box("trim", -5.9, 17.3, -51.3, 5.9, 18.2, -45.5, ALU, name="toolbox_lid")
    m.box("trim", -0.9, 16.0, -51.5, 0.9, 17.6, -51.0, M.black, name="toolbox_latch")
    logo = M.Sheet("xy", -11, 19, 11, 31)
    logo.read, logo.about = True, 0.0
    dark, pale = (46, 42, 40), (244, 244, 240)
    logo.disc(0, 25.0, 3.9, (40, 104, 62))
    logo.disc(0, 25.0, 3.4, pale)
    logo.poly([(-3.0, 26.6), (-1.2, 26.9), (1.2, 26.9), (3.0, 26.6), (2.6, 25.5), (1.6, 25.6), (1.3, 23.6), (-1.3, 23.6), (-1.6, 25.6), (-2.6, 25.5)], dark)
    logo.rect(-0.5, 24.4, 0.5, 27.0, pale)  # the blaze
    logo.rect(-1.6, 22.5, 1.6, 24.4, (232, 164, 150))
    for q in (-1, 1):
        logo.rect(q * 0.85 - 0.25, 23.2, q * 0.85 + 0.25, 23.7, dark)
        logo.rect(q * 1.0 - 0.25, 25.2, q * 1.0 + 0.25, 25.7, pale)
    m.panel("trim", [(-4.0, 21.0, -45.12), (4.0, 21.0, -45.12), (4.0, 29.0, -45.12), (-4.0, 29.0, -45.12)], M.decal(logo), out=(0, 0, -1), name="cow_sign", ao=0.5)
    ball_hitch(m, -58.0, 10.6, -44.0)
    light_axles(m, 6, 6, (2, 16), 14.4, 17.0, 4.8)
    # ---- back frame, lamps, gate
    for s in (-1, 1):
        m.box("body", s * 16.0 - 1.0, 12.0, 39.4, s * 16.0 + 1.0, 43.4, 41.2, M.paint_edged, name="rear_post", split=32)
        m.box("trim", s * 16.3 - 0.9, 14.6, 41.1, s * 16.3 + 0.9, 24.4, 41.5, M.black, name="taillight_bezel")
        m.box("lights", s * 16.3 - 0.7, 19.6, 41.2, s * 16.3 + 0.7, 24.0, 41.9, M.red, name="taillight")
        q = (s * 16.3 - 0.7, 16.8, 41.2, s * 16.3 + 0.7, 19.3, 41.9)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("lights", s * 16.3 - 0.7, 15.0, 41.2, s * 16.3 + 0.7, 16.5, 41.9, M.reverse, name="reverse_lamp")
    m.box("body", -15.0, 40.6, 39.4, 15.0, 43.4, 41.2, M.paint_edged, name="rear_header", split=30)
    m.box("trim", -15.4, 10.6, 39.4, 15.4, 14.0, 41.4, DARK, name="rear_sill", split=31)
    m.box("trim", -14.0, 11.4, 41.3, 14.0, 12.6, 41.6, M.reflector(), name="sill_tape", split=14)
    row(m, (-2.4, 0, 2.4), 41.4, 41.2, M.red, back=True)
    side_lamps(m, 16.2, 40.2, (-33, 34))
    gate(m, (0, 14, 40), 14.6, 40.2, 40.0, 5)
    return m


def semi_livestock_trailer():
    m = Model("semi_livestock_trailer", "Semi Livestock Trailer")
    W = 17.0
    semi_frame(m)
    m.box("trim", -16.4, 19.0, -71.6, 16.4, 24.0, 71.0, {"*": DARK, "up": straw}, name="floor", split=36)
    # ---- walls of punched aluminium: rows of oval holes between posts
    rows = (32.0, 37.4, 42.8, 48.2, 53.6)

    def holes(F):
        z = np.mod(F.z + 72.0, 12.0) - 6.0
        open_ = np.zeros(F.z.shape, bool)
        for y in rows:
            for c in (-2.55, 2.55):
                dz = np.maximum(np.abs(z - c) - 0.95, 0)
                open_ |= np.hypot(dz, F.y - y) < 1.35
        return ~open_
    for s in (-1, 1):
        for i in range(6):
            a, d = -72.0 + 143.0 * i / 6, -72.0 + 143.0 * (i + 1) / 6
            m.panel("body", [(s * W, 24.0, a), (s * W, 59.6, a), (s * W, 59.6, d), (s * W, 24.0, d)], M.paint, out=(s, 0, 0), cut=holes, name="wall", grow=0.0)
            m.panel("trim", [(s * (W - 0.8), 24.0, a), (s * (W - 0.8), 59.6, a), (s * (W - 0.8), 59.6, d), (s * (W - 0.8), 24.0, d)], M.flat((150, 153, 160), 0.05, edged=False), out=(-s, 0, 0), cut=holes, name="wall_lining", grow=0.0)
        for i in range(13):
            z = min(-72.0 + i * 12.0, 70.4) + (0.6 if i == 0 else 0)
            m.box("body", s * 17.1 - 0.35, 24.0, z - 0.7, s * 17.1 + 0.45, 59.6, z + 0.7, M.paint_edged, name="post", split=36)
        a, d = sorted((s * 16.6, s * 17.6))
        m.box("trim", a, 22.0, -72, d, 25.0, 71.0, ALU, name="bottom_rail", split=36)
        m.box("trim", s * 17.3 - 0.4, 28.0, -72, s * 17.3 + 0.4, 29.2, 71.0, ALU, name="rub_rail", split=36)
        m.box("trim", a, 58.6, -72, d, 60.2, 71.0, ALU, name="top_rail", split=36)
        for i in range(12):
            m.box("trim", s * 17.6 - 0.1, 23.0, -69 + i * 12, s * 17.6 + 0.14, 24.0, -63 + i * 12, M.reflector(size=3.0), name="reflective_tape")
    # a stripe along the plain foot of each wall, and signwriting
    t = M.Sheet("zy", -72, 24, 72, 29, facing=0.4)
    t.read, t.about = True, 0.0
    t.text(0.0, 26.5, "REIKO LIVESTOCK", (46, 90, 52), 0.36, bold=True)
    for s in (-1, 1):
        a, d = sorted((s * 17.0, s * 17.62))
        m.box("trim", a, 25.0, -25.0, d, 28.1, 25.0, M.flat((236, 238, 240), 0.03), name="sign_board", split=26)
        m.panel("trim", [(s * 17.68, 25.1, -24.8), (s * 17.68, 27.9, -24.8), (s * 17.68, 27.9, 24.8), (s * 17.68, 25.1, 24.8)], M.decal(t), out=(s, 0, 0), name="signwriting", ao=0.4)
    # ---- roof with ribs and vents
    k = lambda z: (z, [(17.2, 59.6), (17.2, 60.4), (13.0, 61.6), (0, 62.0)])
    roof = Body(m, [k(-72.4), k(0.0), k(73.0)])
    roof.skin(step=37.0)
    roof.cap(-72.4, out=(0, 0, -1))
    roof.cap(73.0, out=(0, 0, 1))
    m.panel("trim", [(-16.8, 59.6, -72.0), (16.8, 59.6, -72.0), (16.8, 59.6, 72.6), (-16.8, 59.6, 72.6)], M.flat((150, 153, 160), 0.05), out=(0, -1, 0), name="roof_lining")
    for z in range(-60, 72, 12):
        m.box("body", -13.0, 61.4, z - 0.5, 13.0, 62.4, z + 0.5, M.paint, name="roof_rib", split=26)
    # ---- front wall, with vents and a ladder
    m.box("body", -17.0, 24.0, -72.0, 17.0, 60.0, -71.2, M.paint_edged, name="front_wall", split=36)
    for s in (-1, 1):
        a, d = sorted((s * 4.0, s * 13.6))
        m.box("trim", a, 42.0, -72.4, d, 54.0, -71.8, {"*": M.black, "north": M.slats((178, 181, 188), (30, 31, 34), 1.5, 0.8)}, name="front_vent")
        m.box("trim", s * 16.7 - 0.6, 24.0, -72.5, s * 16.7 + 0.6, 60.0, -71.2, ALU, name="corner_post", split=18)
    gladhands(m, 27.0, -72.05)
    row(m, (-15, 0, 15), 57.6, -72.5, M.amber_plain)
    # ---- back frame, gate, lamps
    for s in (-1, 1):
        m.box("body", s * 16.2 - 0.9, 24.0, 70.6, s * 16.2 + 0.9, 60.0, 73.0, M.paint_edged, name="rear_post", split=36)
    m.box("body", -15.4, 58.2, 70.6, 15.4, 60.4, 73.0, M.paint_edged, name="rear_header", split=31)
    m.box("trim", -17.2, 21.8, 70.6, 17.2, 24.0, 72.4, ALU, name="rear_sill", split=18)
    m.box("trim", -11.4, 22.3, 72.3, 11.4, 23.5, 72.6, M.reflector(), name="sill_tape", split=12)
    row(m, (-15.6, -2.4, 0, 2.4, 15.6), 58.8, 73.1, M.red, back=True)
    tail(m, 19.0, 21.4, 72.7)
    side_lamps(m, 17.5, 20.0, (-60, -20, 20, 66), signal=(-20, 20))
    gate(m, (0, 24, 72), 15.0, 58.0, 72.0, 7)
    return m


MODELS = {f.__name__: f for f in (box_trailer, tanker_trailer, car_hauler, camper, fifth_wheel_camper, livestock_trailer, semi_livestock_trailer)}
