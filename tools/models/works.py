"""Slow machines: the farm tractor and the road paver."""
import numpy as np

import mats as M
import parts as P
from body import Body
from cars import eye, round_lens, side_seams, top_seams
from kit import Model
from trucks import DARK, STEEL, YELLOW

HAZARD = M.hazard()
MESHED = M.mesh((14, 15, 17), (84, 87, 93), 1.0)


def lever(m, x, y, z, h, knob, lean=-8.0, bone="trim"):
    m.box(bone, x - 0.7, y, z - 0.9, x + 0.7, y + 0.4, z + 0.9, M.black, name="lever_boot")
    with m.placed((lean, 0, 0), (x, y, z)):
        m.rod(bone, (x, y, z), (x, y + h, z), 0.25, M.chrome, "lever")
        m.box(bone, x - 0.7, y + h - 0.2, z - 0.7, x + 0.7, y + h + 1.3, z + 0.7, M.flat(knob, 0.03), name="lever_knob")


def farm_tractor():
    m = Model("farm_tractor", "Farm Tractor", [eye(0, 24, 9)])
    gold = M.coat((246, 200, 34))
    # ---- a rounded hood
    b = Body(m, [
        (-28.6, [(3.9, 12.2), (4.6, 13.4), (4.6, 17.6), (3.6, 19.4), (0, 19.9)]),
        (-27.0, [(5.4, 11.8), (6.0, 13.2), (6.0, 18.4), (4.9, 20.8), (0, 21.5)]),
        (-22.0, [(5.8, 11.8), (6.4, 13.2), (6.4, 19.4), (5.2, 21.8), (0, 22.5)]),
        (-5.0, [(6.2, 11.8), (6.8, 13.2), (6.8, 20.8), (5.6, 23.2), (0, 23.9)])])
    b.skin()
    b.cap(-28.6)
    m.panel("body", [(-6.6, 12, -5.0), (6.6, 12, -5.0), (6.6, 22.6, -5.0), (-6.6, 22.6, -5.0)], M.paint, out=(0, 0, 1), name="firewall")
    top_seams(m, mirrored_line(3.4, -27.4, 4.0, -5.4))
    side_seams(m, [[(-8.4, 12), (-8.4, 23)]])
    for s in (-1, 1):
        x = s * 6.45
        m.box("trim", x - 0.3, 14.0, -21.0, x + 0.3, 17.8, -10.6, {"*": M.black, "east" if s > 0 else "west": MESHED}, name="hood_vent")
        m.panel("trim", [(s * 6.42, 18.4, -26.6), (s * 6.42, 19.2, -26.6), (s * 7.0, 20.4, -8.8), (s * 7.0, 19.0, -8.8)], gold, out=(s, 0, 0), name="hood_stripe")
        m.box("trim", s * 6.8 - 0.3, 13.4, -7.6, s * 6.8 + 0.4, 14.8, -6.4, M.black, name="hood_latch")
        a, d = sorted((s * 1.9, s * 4.5))
        m.box("trim", a - 0.15, 16.0, -28.9, d + 0.15, 18.4, -28.2, M.black, name="headlight_bezel")
        m.box("lights", a + 0.05, 16.2, -29.05, d - 0.05, 18.2, -28.5, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
    m.box("trim", -4.0, 12.4, -29.0, 4.0, 15.8, -28.2, {"*": M.black, "north": MESHED}, name="grille")
    m.box("trim", -1.3, 16.2, -29.0, 1.3, 18.2, -28.4, M.on(M.gold, M.label("R", (36, 92, 44), None)), name="emblem")
    # ---- engine, frame, front axle
    m.box("trim", -4.4, 6.0, -27.4, 4.4, 12.4, 4.0, M.flat((58, 60, 65), 0.1), name="engine", split=16)
    for s in (-1, 1):
        for i in range(4):
            m.box("trim", s * 4.9 - 0.7, 9.4, -20.4 + i * 3.4, s * 4.9 + 0.7, 12.6, -18.2 + i * 3.4, M.iron, name="cylinder")
        m.box("trim", s * 4.6 - 0.4, 6.4, -24.0, s * 4.6 + 0.4, 8.4, 2.0, DARK, name="frame", split=16)
        P.tube(m, "trim", (s * 4.4, 8.4, -6.6), (s * 5.9, 8.4, -6.6), 1.2, M.flat((206, 60, 40) if s > 0 else (240, 240, 236), 0.04), 8, "oil_filter")
    P.tube(m, "trim", (0, 9.6, -28.0), (0, 9.6, -27.2), 2.4, M.black, 12, "fan_belt")
    m.box("trim", -9.0, 4.2, -19.0, 9.0, 6.2, -17.0, M.on(gold), name="front_axle", split=18)
    m.box("trim", -2.2, 5.0, -20.4, 2.2, 8.4, -15.6, DARK, name="axle_pivot")
    m.rod("trim", (-6.4, 6.2, -15.6), (6.4, 6.2, -15.6), 0.35, M.chrome, "steering_ram")
    for i in range(9):  # suitcase weights
        x = -7.2 + i * 1.8
        m.box("trim", x - 0.8, 3.0 + 0.35 * (abs(i - 4) > 3), -32.6, x + 0.8, 9.0, -28.8, M.flat((50, 52, 57), 0.12), name="weight")
        m.box("trim", x - 0.5, 9.0, -31.8, x + 0.5, 9.9, -30.6, M.iron, name="weight_grip")
    m.box("trim", -5.0, 6.8, -29.2, 5.0, 9.4, -27.0, DARK, name="weight_bracket")
    m.rod("trim", (0, 5.6, -34.0), (0, 7.4, -34.0), 0.4, M.chrome, "tow_pin")
    m.box("trim", -1.2, 5.2, -34.8, 1.2, 5.8, -32.4, M.iron, name="tow_eye")
    # ---- stack and air intake
    P.tube(m, "trim", (6.0, 22.0, -13.0), (6.0, 24.4, -13.0), 1.3, M.iron, 8, "stack_base")
    P.tube(m, "trim", (6.0, 24.4, -13.0), (6.0, 33.0, -13.0), 1.7, M.flat((44, 45, 49), 0.08), 10, "muffler")
    P.tube(m, "trim", (6.0, 33.0, -13.0), (6.0, 41.4, -13.0), 0.85, M.chrome, 8, "stack")
    m.box("trim", 5.0, 41.2, -14.2, 7.0, 41.6, -12.0, M.chrome, rot=(-28, 0, 0), pivot=(6, 41.2, -12.0), name="stack_flap")
    P.tube(m, "trim", (-6.0, 22.0, -12.0), (-6.0, 30.0, -12.0), 1.0, M.black, 8, "air_intake")
    P.tube(m, "trim", (-6.0, 30.0, -12.0), (-6.0, 33.4, -12.0), 2.1, M.glass((150, 168, 176), 150, seal=0.4), 10, "air_bowl")
    P.tube(m, "trim", (-6.0, 33.4, -12.0), (-6.0, 34.2, -12.0), 2.3, M.black, 10, "air_cap")
    # ---- dash, wheel, floor
    m.box("body", -6.8, 13.0, -5.0, 6.8, 24.2, 0.0, M.paint_edged, name="fuel_tank")
    P.tube(m, "trim", (-4.2, 24.0, -3.0), (-4.2, 25.0, -3.0), 1.0, M.black, 8, "fuel_cap")
    with m.placed((-20, 0, 0), (0, 24, -1)):
        m.box("body", -4.8, 23.0, -3.2, 4.8, 28.2, 0.2, M.paint_edged, name="dash_pod")
        m.box("lights", -4.2, 24.2, 0.0, 4.2, 27.6, 0.45, {"*": M.black, "south": P.gauges("round")}, name="gauges")
    P.steering(m, 0, 30.0, 1.6, 3.8, tilt=45.0, column=6.4)
    m.box("trim", -9.2, 16.4, 0.0, 9.2, 17.6, 20.0, {"*": DARK, "up": M.tread_plate()}, name="platform", split=20)
    m.box("trim", -3.4, 13.0, 0.0, 3.4, 18.4, 7.0, M.flat((66, 68, 74), 0.08), name="gear_tunnel")
    for px in (-6.6, -4.8, 5.8):
        m.box("trim", px - 0.8, 18.6, -0.2, px + 0.8, 21.0, 0.3, M.black, rot=(-25, 0, 0), name="pedal")
        m.rod("trim", (px, 17.6, 1.8), (px, 19.2, 0.4), 0.22, M.iron, "pedal_arm")
    for x, kc in ((-1.6, (206, 34, 34)), (1.6, (30, 30, 34))):
        lever(m, x, 18.4, 4.4, 6.4, kc)
    for i, kc in enumerate(((240, 186, 26), (40, 120, 210), (240, 120, 30))):
        lever(m, 8.0, 22.0, 6.4 + i * 1.7, 3.4, kc)
    m.box("trim", 7.0, 17.6, 5.0, 9.0, 22.0, 12.0, M.flat((66, 68, 74), 0.08), name="side_console")
    # ---- the seat
    hide = M.leather((236, 190, 36))
    m.box("trim", -2.0, 17.6, 7.0, 2.0, 21.4, 11.4, M.black, name="seat_bellows")
    P.seat(m, 0, 24, 9, 9.0, high=10.0, head=False, belt=False, base=2.4, mat=hide, insert=M.leather((246, 206, 60), seam=1.5), posts=False)
    for s in (-1, 1):
        m.box("trim", s * 5.0 - 0.7, 27.0, 5.4, s * 5.0 + 0.7, 28.0, 11.4, M.black, name="armrest")
    # ---- fenders over the big wheels
    P.flare(m, 13.0, 11, 13, 12.2, 0.7, 4.4, 12, 176)
    for s in (-1, 1):
        x = s * 9.0
        m.panel("body", [(x, 16.4, 0.0), (x, 24.4, 0.0), (x, 24.4, 26.0), (x, 16.4, 26.0)], M.paint, out=(-s, 0, 0), cut=lambda F: np.hypot(F.y - 11, F.z - 13) < 12.6, name="fender_wall", back=M.dark_paint)
        m.box("lights", s * 14.4 - 1.6, 17.6, 24.2, s * 14.4 + 1.6, 19.2, 25.6, M.red, name="taillight")
        m.box("trim", s * 14.4 - 1.9, 15.4, 23.8, s * 14.4 + 1.9, 19.5, 25.2, M.black, name="taillight_box")
        q = (s * 14.4 - 1.6, 15.7, 24.2, s * 14.4 + 1.6, 17.3, 25.6)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        q = (s * 15.6 - 1.2, 22.4, 3.6, s * 15.6 + 1.2, 23.8, 4.8)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.rod("trim", (s * 10.4, 23.8, 9.0), (s * 10.4, 27.4, 10.4), 0.35, M.chrome, "fender_rail")
        m.rod("trim", (s * 10.4, 27.4, 10.4), (s * 10.4, 27.4, 15.6), 0.35, M.chrome, "fender_rail")
        m.rod("trim", (s * 10.4, 27.4, 15.6), (s * 10.4, 23.8, 17.0), 0.35, M.chrome, "fender_rail")
        # a step up to the platform
        a, d = sorted((s * 7.6, s * 11.0))
        for y in (7.4, 12.0):
            m.box("trim", a, y, -3.2, d, y + 0.8, 0.8, {"*": M.black, "up": M.tread_plate()}, name="step")
        m.box("trim", s * 7.8 - 0.4, 7.4, -3.2, s * 7.8 + 0.4, 16.8, -2.4, M.black, name="step_hanger")
        # the roll bar
        m.rod("trim", (s * 9.8, 17.0, 19.4), (s * 9.8, 45.4, 19.4), 0.9, M.black, "roll_bar")
        m.rod("trim", (s * 9.8, 40.0, 19.2), (s * 9.8, 45.4, 12.0), 0.5, M.black, "roll_bar_brace")
        m.box("trim", s * 9.8 - 1.3, 21.0, 18.0, s * 9.8 + 1.3, 22.6, 20.8, M.iron, name="roll_bar_clamp")
        # lamps under the roof, facing both ways
        for z, zs in ((-4.6, -1), (21.4, 1)):
            m.box("trim", s * 8.6 - 1.7, 42.6, z - 0.7, s * 8.6 + 1.7, 45.0, z + 0.7, M.black, name="work_lamp_shell")
            m.box("lights", s * 8.6 - 1.45, 42.8, z + zs * 0.5 - 0.35, s * 8.6 + 1.45, 44.8, z + zs * 0.5 + 0.35, M.lens((255, 244, 214), ribs=1.0), name="work_lamp")
    m.rod("trim", (-9.8, 44.8, 19.4), (9.8, 44.8, 19.4), 0.8, M.black, "roll_bar")
    # ---- the roof
    k = lambda z, dx=0.0, dy=0.0: (z, [(12.6 - dx, 45.0), (13.4 - dx, 45.6), (13.2 - dx, 46.8 - dy), (11.4 - dx, 47.8 - dy), (0, 48.3 - dy)])
    rb = Body(m, [k(-5.0, 1.4, 0.8), k(-3.0), k(19.6), k(21.6, 1.4, 0.8)])
    rb.skin()
    rb.cap(-5.0)
    rb.cap(21.6, out=(0, 0, 1))
    m.panel("trim", [(-12.8, 45.1, -4.8), (12.8, 45.1, -4.8), (12.8, 45.1, 21.4), (-12.8, 45.1, 21.4)], M.flat((78, 80, 86), 0.05), out=(0, -1, 0), name="roof_lining")
    m.box("trim", -1.7, 48.0, 7.4, 1.7, 49.0, 10.6, M.black, name="beacon_base")
    P.tube(m, "lights", (0, 49.0, 9.0), (0, 51.6, 9.0), 1.3, M.lens((250, 166, 30), ribs=0.8), 8, "beacon")
    # ---- the back: axle, hitch, links, power take-off, an orange slow-vehicle triangle
    m.box("trim", -10.0, 8.8, 10.0, 10.0, 13.2, 16.0, M.on(M.flat((58, 60, 65), 0.1)), name="axle_housing", split=20)
    m.box("trim", -5.4, 8.2, 2.0, 5.4, 16.4, 19.0, M.flat((66, 68, 74), 0.1), name="transmission", split=18)
    for s in (-1, 1):
        m.rod("trim", (s * 6.0, 8.6, 15.0), (s * 7.4, 7.0, 28.6), 0.7, M.iron, "lower_link")
        m.rod("trim", (s * 6.6, 7.8, 23.0), (s * 5.4, 16.6, 19.4), 0.4, M.chrome, "lift_rod")
        P.tube(m, "trim", (s * 7.4 - 0.7, 7.0, 28.8), (s * 7.4 + 0.7, 7.0, 28.8), 1.1, M.chrome, 8, "link_ball")
        m.rod("trim", (s * 5.4, 16.6, 19.4), (s * 4.6, 15.6, 14.0), 0.6, M.iron, "lift_arm")
        for i in range(2):
            P.tube(m, "trim", (s * (2.4 + i * 1.9), 14.6, 18.8), (s * (2.4 + i * 1.9), 14.6, 20.2), 0.7, M.flat(((206, 34, 34), (40, 120, 210))[i], 0.03), 8, "hydraulic_port")
    m.rod("trim", (0, 15.6, 18.6), (0, 13.8, 27.6), 0.6, M.iron, "top_link")
    P.tube(m, "trim", (0, 11.0, 18.8), (0, 11.0, 21.6), 0.8, M.chrome, 8, "pto")
    m.box("trim", -2.2, 12.4, 18.8, 2.2, 13.0, 21.4, YELLOW, name="pto_guard")
    m.box("trim", -2.0, 5.6, 8.0, 2.0, 6.8, 27.4, M.iron, name="drawbar", split=20)
    m.rod("trim", (0, 4.8, 26.2), (0, 9.0, 26.2), 0.45, M.chrome, "drawbar_pin")
    m.panel("trim", [(-3.6, 34.4, 20.5), (3.6, 34.4, 20.5), (3.6, 41.0, 20.5), (-3.6, 41.0, 20.5)], triangle(0, 34.6, 6.2), out=(0, 0, 1), back=M.flat((60, 62, 68), 0.05), name="slow_sign", cut=lambda F: np.abs(F.x) < (41.0 - F.y) * 0.62 + 0.5)
    m.rod("trim", (0, 40.0, 20.2), (0, 44.6, 19.6), 0.3, M.black, "slow_sign_post")
    m.box("trim", -8.0, 13.4, 18.4, -3.4, 17.0, 21.0, M.on(M.flat((206, 34, 34), 0.05)), name="toolbox")
    # ---- wheels
    yel = (240, 194, 34)
    for n, s in (("wheel_fl", -1), ("wheel_fr", 1)):
        P.wheel(m, n, s * 9.0, 5, -18, 5, 3.8, "steel", yel, rim=0.6, tread="lug", disc_brake=False, segs=14, lugs=6)
    for n, s in (("wheel_rl", -1), ("wheel_rr", 1)):
        P.wheel(m, n, s * 13.2, 11, 13, 11, 6.4, "steel", yel, rim=0.6, tread="lug", disc_brake=False, segs=20, lugs=8)
    m.door = (6.9, 15.8, -15.8, 1.8)
    return m


def triangle(x, y, h):
    def f(F, rgba):
        k = (y + h - F.y) * 0.62
        d = np.minimum(k - np.abs(F.x - x), F.y - y)
        rgba[..., :3] = np.where((d < 0.75)[..., None], (206, 34, 34), (255, 120, 24))
        rgba[..., 3] = 255
    return f


def mirrored_line(xa, za, xb, zb):
    return [[(xa, za), (xb, zb)], [(-xa, za), (-xb, zb)]]


def asphalt(F, rgba):
    """Hot, loose asphalt."""
    from kit import hash3
    c = np.floor(np.stack([F.x, F.y, F.z], -1) * 2.0).astype(int)
    n = hash3(c[..., 0], c[..., 1], c[..., 2], 5)
    rgba[..., :3] = (np.array((46, 46, 50)) * (0.72 + 0.62 * n[..., None] ** 1.5))
    rgba[..., 3] = 255


def road_paver():
    m = Model("road_paver", "Road Paver", [eye(0, 33, 14)])
    worn = M.flat((108, 111, 118), 0.16)
    # ---- the hopper: two wings that fold in, steel inside
    for s in (-1, 1):
        o0, o1 = s * 17.0, s * 19.6  # its foot and its lip
        m.panel("body", [(o0, 11.0, -39.0), (o1, 23.4, -39.6), (o1, 23.4, -17.0), (o0, 11.0, -17.0)], M.paint, out=(s, -0.2, 0), name="hopper_wing")
        m.panel("trim", [(o0 - s * 0.7, 11.0, -38.8), (o1 - s * 0.7, 23.4, -39.2), (o1 - s * 0.7, 23.4, -17.0), (o0 - s * 0.7, 11.0, -17.0)], worn, out=(-s, 0.2, 0), name="hopper_wing")
        m.panel("trim", [(s * 16.6, 13.8, -38.4), (s * 12.0, 10.95, -38.4), (s * 12.0, 10.95, -17.0), (s * 16.6, 13.8, -17.0)], worn, out=(-s, 1, 0), name="hopper_slope")
        a, d = sorted((s * 18.4, s * 20.4))
        m.box("trim", a, 23.0, -40.0, d, 24.2, -16.6, DARK, name="wing_lip", split=13)
        m.panel("body", [(o0 - s * 0.7, 11.0, -39.0), (o0, 11.0, -39.0), (o1, 23.4, -39.6), (o1 - s * 0.7, 23.4, -39.6)], M.paint, out=(0, 0, -1), name="wing_edge")
        for z in (-36.0, -28.4, -20.8):
            m.panel("trim", [(o0 + s * 0.5, 12.0, z), (o1 + s * 0.45, 22.6, z), (o1 + s * 0.45, 22.6, z + 1.2), (o0 + s * 0.5, 12.0, z + 1.2)], DARK, out=(s, 0, 0), name="wing_rib")
        m.panel("trim", [(s * 18.18, 16.2, -34.4), (s * 18.78, 19.2, -34.4), (s * 18.78, 19.2, -21.2), (s * 18.18, 16.2, -21.2)], HAZARD, out=(s, 0, 0), name="wing_stripe")
        m.rod("trim", (s * 14.0, 8.4, -30.0), (s * 18.4, 14.4, -27.8), 0.8, DARK, "wing_ram")
        m.rod("trim", (s * 17.0, 12.6, -28.4), (s * 18.8, 15.4, -27.4), 0.45, M.chrome, "wing_ram_rod")
        # rollers that push the dump truck along
        m.box("trim", s * 12.6 - 1.0, 4.4, -42.0, s * 12.6 + 1.0, 8.0, -35.0, DARK, name="roller_arm")
        P.tube(m, "trim", (s * 8.6, 5.6, -42.6), (s * 16.4, 5.6, -42.6), 2.5, M.flat((62, 64, 70), 0.14), 12, "push_roller")
        P.tube(m, "trim", (s * 8.2, 5.6, -42.6), (s * 16.8, 5.6, -42.6), 0.8, M.chrome, 8, "push_roller_pin")
    m.box("trim", -10.0, 4.8, -40.4, 10.0, 7.4, -38.4, DARK, name="roller_beam", split=20)
    m.box("body", -17.0, 10.6, -39.6, 17.0, 15.6, -38.6, M.paint_edged, name="hopper_front", split=17)
    m.box("trim", -16.6, 14.8, -40.0, 16.6, 16.0, -38.2, M.rubber, name="hopper_flap", split=17)
    m.box("trim", -16.8, 10.2, -38.6, 16.8, 11.0, -17.0, worn, name="hopper_floor", split=17)
    m.box("body", -17.0, 11.0, -17.6, 17.0, 24.4, -16.2, {"*": M.paint, "north": worn}, name="hopper_back", split=17)
    m.box("trim", -17.0, 22.6, -17.9, 17.0, 24.2, -17.5, HAZARD, name="hopper_back_stripe", split=17)
    # asphalt heaped in it, running down to two conveyors
    H = [(-16.4, 13.0), (-9.6, 17.6), (-3.4, 14.8), (3.4, 15.4), (9.8, 18.2), (16.4, 13.0)]
    for (x0, y0), (x1, y1) in zip(H, H[1:]):
        m.panel("trim", [(x0, y0, -34.6), (x1, y1, -34.6), (x1, y1 + 1.4, -24.0), (x0, y0 + 1.4, -24.0)], asphalt, out=(0, 1, 0), name="asphalt")
        m.panel("trim", [(x0, y0, -34.6), (x1, y1, -34.6), (x1, 11.2, -38.4), (x0, 11.2, -38.4)], asphalt, out=(0, 1, -1), name="asphalt")
        m.panel("trim", [(x0, y0 + 1.4, -24.0), (x1, y1 + 1.4, -24.0), (x1, 12.6, -17.6), (x0, 12.6, -17.6)], asphalt, out=(0, 1, 1), name="asphalt")
    for s in (-1, 1):
        a, d = sorted((s * 1.0, s * 7.6))
        m.box("trim", a, 11.0, -19.4, d, 13.8, -16.4, M.slats((120, 123, 130), (40, 41, 45), 1.0, 0.6), name="conveyor")
    m.panel("trim", [(-2.8, 12.4, -39.85), (2.8, 12.4, -39.85), (2.8, 14.4, -39.85), (-2.8, 14.4, -39.85)], M.black, out=(0, 0, -1), name="plate_back")
    P.plate(m, 0, 13.0, -40.1, h=2.8)
    # ---- the engine under its hood
    b = Body(m, [(-16.4, [(13.4, 10.0), (14.0, 11.4), (14.0, 24.6), (12.6, 27.2), (0, 27.9)]), (2.6, [(13.4, 10.0), (14.0, 11.4), (14.0, 24.6), (12.6, 27.2), (0, 27.9)]), ])
    b.skin()
    b.cap(-16.4)
    side_seams(m, [[(-6.0, 11), (-6.0, 27)]], faint=[[(-15.4, 23.4), (1.6, 23.4)]])
    top_seams(m, [[(-12, -6), (12, -6)]], faint=[[(0, -16), (0, 2)]])
    for s in (-1, 1):
        x = s * 14.0
        m.box("trim", x - 0.25, 13.6, -14.8, x + 0.3, 21.6, -7.4, {"*": M.black, "east" if s > 0 else "west": M.slats((62, 64, 70), (12, 12, 14), 1.0, 0.5)}, name="hood_vent")
        m.box("trim", x - 0.25, 13.6, -4.6, x + 0.3, 21.6, 1.2, {"*": M.black, "east" if s > 0 else "west": MESHED}, name="hood_vent")
        m.box("trim", x - 0.2, 24.6, -7.4, x + 0.6, 25.6, -5.0, M.chrome, name="hood_handle")
    P.tube(m, "trim", (-9.4, 27.4, -10.4), (-9.4, 36.0, -10.4), 2.0, M.flat((44, 45, 49), 0.08), 10, "muffler")
    P.tube(m, "trim", (-9.4, 36.0, -10.4), (-9.4, 44.4, -10.4), 0.95, M.chrome, 8, "stack")
    m.box("trim", -10.5, 44.2, -11.8, -8.3, 44.6, -9.3, M.chrome, rot=(-28, 0, 0), pivot=(-9.4, 44.2, -9.4), name="stack_flap")
    P.tube(m, "trim", (9.0, 27.4, -10.4), (9.0, 33.0, -10.4), 1.1, M.black, 8, "air_intake")
    P.tube(m, "trim", (9.0, 33.0, -10.4), (9.0, 36.0, -10.4), 2.2, M.black, 10, "air_cap")
    # ---- the back half, its fenders and its deck
    m.box("body", -14.0, 10.0, 2.6, 14.0, 26.2, 22.6, M.paint, name="body_rear", split=14)
    for s in (-1, 1):
        a, d = sorted((s * 14.0, s * 21.0))
        m.box("body", a, 18.6, -1.6, d, 20.0, 21.6, M.paint_edged, name="fender", split=16)
        m.panel("body", [(a, 19.9, -1.6), (d, 19.9, -1.6), (d, 14.6, -5.4), (a, 14.6, -5.4)], M.paint, out=(0, 1, -1), back=M.dark_paint, name="fender_front")
        m.box("trim", s * 20.6 - 0.5, 17.4, -1.4, s * 20.6 + 0.5, 18.8, 21.4, HAZARD, name="fender_lip", split=16)
        m.box("trim", s * 19.2 - 0.3, 26.4, 2.0, s * 19.2 + 0.3, 27.9, 26.0, HAZARD, name="deck_edge", split=16)
        for z in (3.4, 13.6, 24.4):
            m.rod("trim", (s * 18.4, 28.0, z), (s * 18.4, 37.0, z), 0.5, YELLOW, "rail_post")
        for y in (32.6, 37.0):
            m.rod("trim", (s * 18.4, y, 3.0), (s * 18.4, y, 24.8), 0.45, YELLOW, "rail")
        a, d = sorted((s * 17.4, s * 22.0))
        m.box("trim", a, 20.4, 22.4, d, 21.4, 26.4, {"*": M.black, "up": M.tread_plate()}, name="step")
        m.box("trim", s * 17.8 - 0.4, 20.4, 22.8, s * 17.8 + 0.4, 26.4, 23.6, M.black, name="step_hanger")
        # the roof's posts
        for z in (2.6, 25.4):
            m.rod("trim", (s * 16.4, 28.0, z), (s * 16.4, 50.0, z), 0.7, M.black, "canopy_post")
        m.rod("trim", (s * 16.4, 44.0, 2.8), (s * 16.4, 49.8, 8.8), 0.4, M.black, "canopy_brace")
        m.rod("trim", (s * 16.4, 44.0, 25.2), (s * 16.4, 49.8, 19.2), 0.4, M.black, "canopy_brace")
        # lights
        for z, zs in ((-1.4, -1), (27.4, 1)):
            m.box("trim", s * 12.6 - 2.3, 46.8, z - 0.7, s * 12.6 + 2.3, 49.4, z + 0.7, M.black, name="work_lamp_shell")
            m.box("lights", s * 12.6 - 2.0, 47.1, z + zs * 0.5 - 0.35, s * 12.6 + 2.0, 49.1, z + zs * 0.5 + 0.35, M.lens((255, 244, 214), ribs=1.0), name="work_lamp")
        a, d = sorted((s * 8.6, s * 13.0))
        m.box("trim", a - 0.2, 24.5, -17.2, d + 0.2, 27.9, -15.8, M.black, name="headlight_shell")
        m.box("lights", a, 25.6, -17.5, d, 27.7, -16.6, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
        q = (a, 24.6, -17.5, d, 25.4, -16.6)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        a, d = sorted((s * 8.8, s * 13.2))
        m.box("trim", a - 0.2, 16.6, 22.2, d + 0.2, 23.4, 23.2, M.black, name="taillight_bezel")
        m.box("lights", a, 19.8, 22.7, d, 23.2, 23.5, M.red, name="taillight")
        q = (a, 16.8, 22.7, d, 19.4, 23.5)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
    m.box("trim", -19.0, 26.2, 2.0, 19.0, 28.0, 26.0, {"*": DARK, "up": M.tread_plate()}, name="deck", split=19)
    P.plate(m, 1, 20.5, 23.3, h=2.8)
    m.box("trim", -6.0, 11.6, 22.4, 6.0, 17.6, 23.0, {"*": M.black, "south": M.slats((62, 64, 70), (12, 12, 14), 1.0, 0.5)}, name="rear_vent")
    # ---- the controls
    with m.placed((-16, 0, 0), (0, 28, 5)):
        m.box("trim", -7.4, 27.6, 3.0, 7.4, 36.4, 7.6, M.flat((58, 60, 65), 0.06), name="console", split=15)
        m.box("trim", -7.0, 28.6, 7.4, 7.0, 35.8, 7.9, M.black, name="console_face", split=14)
        m.box("lights", -6.4, 31.4, 7.7, -0.6, 35.2, 8.15, {"*": M.black, "south": P.screen("map")}, name="console_screen")
        m.box("lights", 0.4, 31.8, 7.7, 6.4, 35.2, 8.15, {"*": M.black, "south": P.gauges("round")}, name="console_gauges")
        for i in range(6):
            cc = ((206, 34, 34), (40, 170, 80), (240, 186, 26), (40, 120, 210), (230, 232, 236), (240, 120, 30))[i]
            m.box("trim", -5.8 + i * 2.1, 29.2, 7.8, -4.6 + i * 2.1, 30.4, 8.3, M.flat(cc, 0.03), name="button")
    P.steering(m, 0, 38.0, 11.0, 3.8, tilt=40.0, column=5.2)
    for s in (-1, 1):
        a, d = sorted((s * 7.6, s * 11.0))
        m.box("trim", a, 28.0, 9.6, d, 34.4, 17.6, M.flat((58, 60, 65), 0.06), name="side_console")
        lever(m, s * 9.3, 34.4, 11.6, 3.6, (206, 34, 34) if s < 0 else (30, 30, 34))
        lever(m, s * 9.3, 34.4, 14.4, 3.0, (240, 186, 26))
    m.box("trim", -2.6, 28.0, 11.6, 2.6, 30.4, 16.6, M.black, name="seat_bellows")
    P.seat(m, 0, 33, 14, 9.4, high=12.0, head=False, base=2.6, posts=False)
    # ---- the roof
    k = lambda z, dx=0.0, dy=0.0: (z, [(17.6 - dx, 49.2), (18.4 - dx, 49.9), (18.2 - dx, 51.2 - dy), (16.2 - dx, 52.2 - dy), (0, 52.8 - dy)])
    rb = Body(m, [k(-1.6, 1.6, 0.9), k(0.6), k(25.6), k(27.8, 1.6, 0.9)])
    rb.skin()
    rb.cap(-1.6)
    rb.cap(27.8, out=(0, 0, 1))
    m.panel("trim", [(-17.8, 49.3, -1.4), (17.8, 49.3, -1.4), (17.8, 49.3, 27.6), (-17.8, 49.3, 27.6)], M.flat((78, 80, 86), 0.05), out=(0, -1, 0), name="roof_lining")
    for s, bone in ((-1, "beacon_a"), (1, "beacon_b")):
        m.box("trim", s * 11.0 - 2.0, 52.2, 8.0, s * 11.0 + 2.0, 53.4, 12.0, M.black, name="beacon_base")
        P.tube(m, bone, (s * 11.0, 53.4, 10.0), (s * 11.0, 56.6, 10.0), 1.5, M.lens((250, 166, 30), ribs=0.8), 8, "beacon")
    # ---- running gear
    for s in (-1, 1):
        m.box("trim", s * 9.0 - 2.0, 5.0, -36.0, s * 9.0 + 2.0, 10.4, 22.0, DARK, name="frame", split=20)
    m.box("trim", -7.0, 5.8, -20.0, 7.0, 10.0, 16.0, M.iron, name="belly", split=18)
    m.rod("trim", (-10.4, 5, -24), (10.4, 5, -24), 0.9, M.iron, "axle")
    m.rod("trim", (-11.4, 9, 10), (11.4, 9, 10), 1.2, M.iron, "axle")
    for n, s in (("wheel_fl", -1), ("wheel_fr", 1)):
        P.wheel(m, n, s * 12.6, 5, -24, 5, 4.6, "steel", (74, 76, 82), rim=0.62, disc_brake=False, segs=14, lugs=6)
    for n, s in (("wheel_rl", -1), ("wheel_rr", 1)):
        P.wheel(m, n, s * 14.8, 9, 10, 9, 6.4, "steel", (240, 194, 34), rim=0.6, tread="lug", disc_brake=False, segs=18, lugs=8)
    # ---- the screed, on its two arms: augers, a hot plate, a walkway
    m.bone("screed", (0, 10, 18))
    sc = "screed"
    for s in (-1, 1):
        a, d = sorted((s * 18.4, s * 20.2))
        m.box(sc, a, 7.0, -4.0, d, 10.0, 30.0, DARK, name="tow_arm", split=17)
        m.box(sc, s * 20.2 - 0.2, 7.8, 0.0, s * 20.2 + 0.15, 9.2, 28.0, HAZARD, name="tow_arm_stripe", split=14)
        P.tube(m, sc, (s * 17.6, 8.5, -2.6), (s * 21.0, 8.5, -2.6), 1.6, M.chrome, 10, "tow_pin")
        a, d = sorted((s * 24.0, s * 25.0))
        m.box(sc, a, 0.0, 25.6, d, 11.0, 37.4, M.on(DARK), name="screed_end")
        m.box(sc, s * 25.0 - 0.1, 6.4, 27.0, s * 25.0 + 0.15, 9.8, 36.0, HAZARD, name="screed_end_stripe")
        for x in (8.0, 20.0):
            P.tube(m, sc, (s * x, 9.0, 31.4), (s * x, 14.0, 31.4), 1.0, M.chrome, 8, "screed_jack")
            m.box(sc, s * x - 1.4, 13.6, 30.0, s * x + 1.4, 14.6, 32.8, M.black, name="screed_crank")
        for x in (12.0, 23.4):
            m.rod(sc, (s * x, 10.4, 38.6), (s * x, 18.4, 38.6), 0.4, YELLOW, "walkway_post")
    P.tube(m, sc, (-22.4, 3.8, 25.6), (22.4, 3.8, 25.6), 0.7, M.iron, 8, "auger_shaft")
    n = 26
    for i in range(n):
        x = -21.6 + i * 43.2 / (n - 1)
        t = i * 60 * (1 if x < 0 else -1)
        with m.placed((t, 0, 0), (x, 3.8, 25.6)):
            m.box(sc, x - 0.25, 4.3, 24.0, x + 0.25, 6.6, 27.2, M.flat((150, 153, 160), 0.12), rot=(0, 0, 14 if x < 0 else -14), name="auger_flight", share="flight")
    m.box(sc, -23.4, 5.4, 22.8, 23.4, 7.2, 28.2, {"*": DARK, "north": HAZARD}, name="auger_hood", split=16)
    m.box(sc, -24.0, 0.0, 28.0, 24.0, 2.0, 36.0, STEEL, name="screed_plate", split=16)
    m.box(sc, -24.0, 2.0, 28.2, 24.0, 9.0, 34.8, M.on(YELLOW), name="screed_body", split=16)
    m.box(sc, -23.8, 4.6, 34.7, 23.8, 6.8, 35.1, HAZARD, name="screed_stripe", split=16)
    m.box(sc, -24.0, 9.0, 34.0, 24.0, 10.2, 39.4, {"*": DARK, "up": M.tread_plate()}, name="walkway", split=16)
    for y in (14.2, 18.4):
        m.rod(sc, (-23.8, y, 38.6), (23.8, y, 38.6), 0.4, YELLOW, "walkway_rail")
    for x in (-15.0, 0.0, 15.0):
        m.box(sc, x - 3.0, 9.0, 28.8, x + 3.0, 11.4, 33.6, M.flat((66, 68, 74), 0.06), name="burner_box")
        m.box(sc, x - 1.0, 9.8, 33.5, x + 1.0, 10.8, 33.8, M.flat((255, 120, 30), 0.03), name="burner_glow")
    m.door = (14.05, 17.6, 12.4, 0.0)
    return m


MODELS = {f.__name__: f for f in (farm_tractor, road_paver)}
