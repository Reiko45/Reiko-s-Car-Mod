"""Trucks: a conventional cab shared by the flatbed, wrecker, garbage truck, dump truck and mixer."""
import numpy as np

import mats as M
import parts as P
from body import Body, Cabin
from cars import cowl_grille, door_card, eye, interior, looking_glass, side_seams, top_seams, mirrored
from kit import Model
from pickups import frame_rails
from vans import ALU, box_body, markers, tall_mirror

STEEL = M.flat((92, 95, 102), 0.07)
DARK = M.flat((44, 45, 49), 0.08)
YELLOW = M.flat((240, 186, 26), 0.05)
HAZARD = M.hazard()


def tank(m, x, y, z0, z1, r=3.2, mat=None, straps=2, name="fuel_tank"):
    """A round tank lying along the frame, with straps and a cap."""
    P.tube(m, "trim", (x, y, z0), (x, y, z1), r, mat or ALU, 12, name)
    for i in range(straps):
        z = z0 + (z1 - z0) * (i + 0.5) / straps
        P.tube(m, "trim", (x, y, z - 0.4), (x, y, z + 0.4), r + 0.15, M.black, 12, name + "_strap")
    P.tube(m, "trim", (x, y + r - 0.2, z0 + 2.0), (x, y + r + 0.6, z0 + 2.0), 0.9, M.chrome, 8, name + "_cap")


def stack(m, x, z, y0, y1, r=1.0, shield=(0.45, 0.8)):
    """An upright exhaust with a drilled heat shield and a cut-back tip."""
    P.tube(m, "trim", (x, y0, z), (x, y1 - 2.0, z), r, M.chrome, 8, "stack")
    h = y1 - y0
    P.tube(m, "trim", (x, y0 + h * shield[0], z), (x, y0 + h * shield[1], z), r + 0.6, M.mesh((30, 31, 34), (206, 209, 215), 1.0), 8, "stack_shield")
    with m.placed((14, 0, 0), (x, y1 - 2.0, z)):
        P.tube(m, "trim", (x, y1 - 2.2, z), (x, y1, z), r + 0.1, M.chrome, 8, "stack_tip")
        m.box("trim", x - r * 0.6, y1 - 0.2, z - r * 0.6, x + r * 0.6, y1 + 0.08, z + r * 0.6, M.void, name="stack_tip")


def mudflaps(m, z, x0=9.6, x1=17.8, y0=2.0, y1=13.6):
    for s in (-1, 1):
        a, b = sorted((s * x0, s * x1))
        m.box("trim", a, y0, z, b, y1, z + 0.5, M.rubber, name="mudflap")
        m.box("trim", a, y0, z + 0.45, b, y0 + 1.4, z + 0.7, M.chrome, name="mudflap_weight")


def light_bar(m, y, z, half=12.0, d=2.6):
    """The amber bar on a work truck's roof."""
    m.box("trim", -half - 0.6, y, z - d - 0.2, half + 0.6, y + 0.8, z + d + 0.2, M.black, name="light_bar_base", split=13)
    n = 6
    w = 2 * half / n
    for i in range(n):
        mat = M.lens((250, 166, 30), ribs=1.0) if i % 3 != 1 and i != 4 or i in (0, 5) else M.lens((240, 243, 248), ribs=1.0)
        m.box("lights", -half + w * i + 0.12, y + 0.8, z - d, -half + w * (i + 1) - 0.12, y + 3.0, z + d, mat, name="light_bar")
    m.box("trim", -half - 0.5, y + 3.0, z - d + 0.2, half + 0.5, y + 3.35, z + d - 0.2, M.flat((52, 54, 60), 0.03), name="light_bar_top", split=13)
    m.pair("trim", half - 2.0, y - 1.0, z - 1.0, half - 0.6, y, z + 1.0, M.chrome, name="light_bar_foot")


def dual_axle(m, z, names, y=7.0, r=7.0, guard=True, x=13.5, width=9.0, metal=(206, 209, 215), cap=(150, 154, 162), gmat=None):
    for n, s in zip(names, (-1, 1)):
        P.wheel(m, n, s * x, y, z, r, width, "steel", metal, rim=0.62, dual=True, cap=cap, lugs=8)
    m.rod("trim", (-9.4, y, z), (9.4, y, z), 1.0, M.iron, "axle")
    m.box("trim", -2.6, y - 2.4, z - 2.6, 2.6, y + 2.4, z + 2.6, M.iron, name="differential")
    m.box("trim", -1.8, y - 1.6, z - 3.4, 1.8, y + 1.6, z + 3.4, M.iron, name="differential")
    for s in (-1, 1):
        for i in range(3):
            m.box("trim", s * 8.0 - 1.0, y + 1.0 + i * 0.6, z - 7 + i * 1.8, s * 8.0 + 1.0, y + 1.5 + i * 0.6, z + 7 - i * 1.8, M.iron, name="leaf_spring")
    if guard:
        P.flare(m, x + 0.2, y, z, r + 1.5, 0.35, width / 2 - 0.1, 9, 150, gmat or DARK, bone="trim")


def truck_cab(m, sign=None):
    """A long-nosed cab: a chrome grille between flared wings, a square cab with a sleeper-less back wall."""
    def f(z, w, fy, hx, hy, lo=9.6):
        return (z, [(w - 0.6, lo), (w, lo + 2.4), (w, fy - 1.8), (w - 1.5, fy), (hx + 0.7, fy + 0.9), (hx, hy - 2.0), (hx - 1.8, hy), (0, hy + 0.7)])
    b = Body(m, [f(-53.6, 15.4, 20.2, 11.5, 28.4, 10.4), f(-51.4, 17.2, 22.0, 11.8, 29.4, 9.8), f(-47, 18, 23.2, 12.0, 29.9), f(-31.2, 18, 23.8, 12.6, 31.4)], [(7, -38, 8.8)])
    b.skin()
    b.cap(-53.6)
    for s in (-1, 1):  # behind the wing
        q = lambda z, w, t: [(s * (w - 0.5), 8.8, z), (s * w, 11.0, z), (s * w, t - 1.6, z), (s * (w - 1.4), t, z), (s * 15.4, t + 0.4, z)]
        p0, p1 = q(-31.2, 18, 23.8), q(-25.4, 16.6, 18.8)
        for i in range(4):
            m.surface("body", np.array([p0[i], p0[i + 1], p1[i + 1], p1[i]]), M.paint, b.cut, name="wing_tail", out=(s, 0.3 + i * 0.3, 0.2))
    W = 16.0
    cb = Body(m, [(z, [(15.4, 13.4), (W, 15.4), (W, 24.0), (15.9, 30.8), (15.4, 32.0), (0, 32.3)]) for z in (-31.4, -8.2)], [(7, -38, 8.8)])
    cb.skin(bands=(0, 1, 2, 3))
    cb.cap(-31.4)
    c = Cabin(m, (-31.6, 31.8), (-28.8, 45.2), (-9.0, 45.2), (-8.2, 32.0), 15.6, 14.6, 32.0, 45.4, 47.2)
    w1 = [(-27.0, 33.4), (-27.0, 43.8), (-13.4, 43.8), (-13.4, 33.4)]
    c.frames([w1])
    c.windows([w1])
    c.screens(rear=False)
    c.top(ends=1.6)
    c.rails([(-30.0, 32.7), (-9.4, 32.7)], M.chrome, 0.25, name="belt_molding")
    for s in (-1, 1):
        m.rod("trim", c.at(-28.6, 45.0, 0.2, s), c.at(-9.2, 45.0, 0.2, s), 0.3, M.chrome, "drip_rail")
    m.box("trim", -0.4, 32.4, -31.9, 0.4, 45.0, -31.3, M.black, rot=(-11.8, 0, 0), pivot=(0, 31.8, -31.6), name="windshield_divider")
    # the back wall, with a window
    c.across((-8.2, 32.0), (-9.0, 45.2), "body", M.paint, cut=lambda F: (np.abs(F.x) > 9.0) | (F.y < 35.0) | (F.y > 43.0), name="cab_back")
    c.across((-8.4, 34.6), (-8.95, 43.4), "trim", M.glass(), xa=9.4, xb=9.4, out=-0.1, name="rear_window")
    m.panel("body", [(-15.6, 13.6, -8.2), (15.6, 13.6, -8.2), (15.6, 32.2, -8.2), (-15.6, 32.2, -8.2)], M.paint, out=(0, 0, 1), name="cab_back")
    m.box("trim", -15.0, 13.2, -31.0, 15.0, 14.0, -8.4, DARK, name="cab_underside", split=15)
    side_seams(m, [[(-28.4, 32), (-28.4, 16.0), (-12.2, 16.0), (-12.2, 32)]], faint=[[(-28, 26.6), (-9, 26.6)], [(-52, 18.4), (-31, 18.8)]])
    top_seams(m, [[(0, -53), (0, -32)]], faint=mirrored([(7.0, -53), (7.6, -32)]), light=mirrored([(7.5, -53), (8.1, -32)]))
    # ---- nose
    m.box("trim", -11.4, 13.0, -55.0, 11.4, 29.2, -53.4, M.chrome, name="grille_surround", split=12)
    m.box("trim", -10.4, 14.0, -55.3, 10.4, 28.0, -54.8, {"*": M.black, "north": M.slats((204, 208, 215), (20, 21, 23), 1.5, 0.75, vertical=True)}, name="grille", split=11)
    m.box("trim", -11.8, 28.6, -55.4, 11.8, 30.0, -53.0, M.chrome, name="grille_crown", split=12)
    m.box("trim", -2.2, 30.0, -55.0, 2.2, 31.2, -53.6, M.on(M.chrome, M.label("R", (30, 60, 140), None, size=0.25)), name="emblem")
    for s in (-1, 1):
        a, d = sorted((s * 12.6, s * 16.8))
        m.box("trim", a - 0.2, 12.2, -53.8, d + 0.2, 20.2, -51.6, M.chrome, name="headlight_bezel")
        m.box("lights", a + 0.2, 15.2, -54.1, d - 0.2, 19.7, -53.4, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
        q = (a + 0.2, 12.6, -54.05, d - 0.2, 14.8, -53.4)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("lights", s * 18.0 - 0.3, 19.4, -47.4, s * 18.0 + 0.35, 20.6, -44.4, M.amber_plain, name="fender_marker")
        P.tow_hook(m, s * 9.8, 6.6, -58.2, M.flat((206, 34, 34), 0.03))
        m.box("trim", s * 17.0 - 1.4, 6.0, -57.0, s * 17.0 + 1.4, 12.8, -54.6, M.chrome, rot=(0, -s * 18, 0), name="front_bumper")
        m.box("lights", s * 11.6 - 1.6, 8.4, -58.8, s * 11.6 + 1.6, 10.6, -58.2, M.warm, name="fog_lamp")
        m.box("trim", s * 12.0 - 0.6, 22.8, -33.6, s * 12.0 + 1.0, 24.6, -32.2, M.black, name="hood_latch")
        m.box("trim", s * 12.35 - 0.25, 24.6, -45, s * 12.35 + 0.25, 28.0, -36, M.on(M.black, M.slats((58, 60, 66), (12, 12, 14), 1.0, 0.5)), name="hood_louvre")
        # hood mirrors
        m.rod("trim", (s * 16.6, 23.4, -45.6), (s * 17.4, 27.4, -46.4), 0.22, M.chrome, "hood_mirror_arm")
        m.box("trim", s * 17.4 - 1.3, 27.0, -47.2, s * 17.4 + 1.3, 29.8, -46.0, M.chrome, name="hood_mirror")
        m.box("trim", s * 17.4 - 1.05, 27.2, -46.05, s * 17.4 + 1.05, 29.6, -45.9, {"*": M.black, "south": P.looking}, name="hood_mirror_glass")
        # steps up to the door
        for y, x0, x1 in ((7.6, 13.6, 18.2), (11.4, 13.6, 17.4)):
            a, d = sorted((s * x0, s * x1))
            m.box("trim", a, y, -28.4, d, y + 0.9, -13.0, {"*": ALU, "up": M.tread_plate()}, name="step", split=16)
        a, d = sorted((s * 13.8, s * 14.6))
        m.box("trim", a, 6.8, -28.6, d, 14.0, -12.8, DARK, name="step_back", split=16)
        m.rod("trim", (s * 16.7, 19.0, -30.4), (s * 16.7, 37.0, -30.0), 0.3, M.chrome, "grab_rail")
        m.rod("trim", (s * 16.6, 18.0, -10.4), (s * 16.6, 30.0, -10.4), 0.3, M.chrome, "grab_rail")
        # horns
        P.tube(m, "trim", (s * 5.0, 48.2, -20.0), (s * 5.0, 48.2, -14.0), 0.55, M.chrome, 6, "horn")
    m.box("trim", -15.8, 6.0, -58.4, 15.8, 12.8, -55.4, M.chrome, name="front_bumper", split=16)
    m.box("trim", -9.0, 11.0, -58.6, 9.0, 11.7, -58.3, M.void, name="bumper_slot", split=10)
    m.box("trim", -14.0, 4.6, -56.6, 14.0, 6.0, -53.0, DARK, name="valance", split=14)
    P.plate(m, 0, 8.2, -58.8, h=2.8)
    P.handle(m, 15.9, 28.6, -14.6, L=2.8, mat=M.chrome, bone="trim")
    tall_mirror(m, 19.4, 29.0, -28.2, h=11.0, w=2.2, arm=3.6, mat=M.black)
    cowl_grille(m, 13.4, 32.2, -31.8, d=1.2)
    for x in (-10.0, -5.0, 0, 5.0, 10.0):
        m.box("trim", x - 1.1, 46.4, -28.2, x + 1.1, 47.2, -26.0, M.black, name="marker_base")
        m.box("lights", x - 0.9, 46.6, -28.5, x + 0.9, 47.9, -26.4, M.amber_plain, name="cab_marker")
    light_bar(m, 47.8, -19.0)
    m.rod("trim", (13.4, 46.4, -11.4), (13.4, 58.0, -10.6), 0.18, M.black, "antenna")
    m.rod("trim", (-13.4, 46.4, -11.4), (-13.4, 55.0, -10.6), 0.18, M.black, "antenna")
    stack(m, 16.6, -5.8, 13.0, 53.0)
    m.box("trim", 9.6, 10.4, -6.8, 17.4, 12.8, -4.8, M.iron, name="exhaust_elbow")
    # ---- frame and front axle
    frame_rails(m, -52, 56, y=8.4, x=8.0, h=3.4)
    P.well(m, 11.6, 17.6, 7, -38, 8.9)
    for n, s in (("wheel_fl", -1), ("wheel_fr", 1)):
        P.wheel(m, n, s * 14.5, 7, -38, 7, 5.0, "steel", (206, 209, 215), rim=0.62, cap=(150, 154, 162), lugs=8)
    m.rod("trim", (-11.5, 7, -38), (11.5, 7, -38), 0.9, M.iron, "axle")
    tank(m, -13.6, 10.2, -9.4, 2.0, 3.4)
    m.box("trim", 11.0, 7.0, -3.6, 17.2, 13.2, 2.4, M.tread_plate(), name="battery_box")
    # ---- inside
    interior(m, (-30.4, -10.4), 14.8, (-30.4, 33.6), (-8, 30.6, -24.0), y=17.0, wheel_r=3.8, trim=M.wood())
    m.box("trim", -3.6, 17.0, -30, 3.6, 23.0, -23.0, M.flat((56, 57, 62), 0.06), name="engine_tunnel")
    m.rod("trim", (2.6, 22.8, -25.4), (3.4, 29.0, -21.8), 0.25, M.chrome, "shifter")
    m.box("trim", 2.8, 28.6, -22.4, 4.0, 30.0, -21.2, M.black, name="shift_knob")
    for s in (-1, 1):
        P.seat(m, s * 8, 26, -17, 9.0, high=13.0, side=s, base=4.0)
        m.box("trim", s * 8 - 2.4, 17.0, -19.4, s * 8 + 2.4, 22.6, -14.0, M.flat((46, 47, 51), 0.06), name="seat_pedestal")
        m.box("trim", s * 7 - 3.8, 42.8, -28.0, s * 7 + 3.8, 43.2, -24.8, M.flat((140, 139, 136), 0.04), rot=(12, 0, 0), name="sun_visor")
    door_card(m, 15.0, -28.0, -12.4, 17.4, 32.6)
    m.box("trim", -14.8, 17.0, -10.6, 14.8, 34.4, -10.0, M.leather((58, 59, 64), seam=3.0), name="cab_back_lining", split=15)
    if sign:
        t = M.Sheet("zy", -30, 14, -8, 32)
        t.read, t.about = True, -20.3
        sign(t)
        for s in (-1, 1):
            m.panel("trim", [(s * 16.1, 17.0, -27.8), (s * 16.1, 27.8, -27.8), (s * 16.1, 27.8, -12.8), (s * 16.1, 17.0, -12.8)], M.decal(t), out=(s, 0, 0), name="signwriting", ao=0.5)
    m.door = (16.15, 22.0, -20.3, 5.5)
    return b, c


def tow_sign(t):
    t.text(-20.3, 23.0, "TOW", (30, 30, 33), 0.62, bold=True)
    t.text(-20.0, 23.3, "TOW", (246, 200, 40), 0.62, bold=True)


def tape(m, x, y, z0, z1, h=0.9):
    """Red and white reflective tape along the side."""
    m.pair("trim", x - 0.05, y, z0, x + 0.12, y + h, z1, M.reflector(), name="reflective_tape", split=14)


def rear_lamps(m, y0, y1, z, x0=12.4, x1=17.2):
    for s in (-1, 1):
        a, d = sorted((s * x0, s * x1))
        w = (d - a) / 3
        m.box("trim", a - 0.25, y0 - 0.25, z - 0.8, d + 0.25, y1 + 0.25, z - 0.1, M.black, name="taillight_box")
        for i in range(3):
            q = (a + w * i + 0.12, y0, z - 0.4, a + w * (i + 1) - 0.12, y1, z + 0.1)
            k = i if s > 0 else 2 - i
            if k == 2:
                m.box("trim", *q, M.amber, name="turn_signal")
                P.signal(m, s, *q)
            else:
                m.box("lights", *q, M.red if k == 1 else M.reverse, name="taillight" if k == 1 else "reverse_lamp")


def flatbed():
    m = Model("flatbed", "Flatbed", [eye(-8, 26, -17), eye(8, 26, -17)])
    truck_cab(m, tow_sign)
    dual_axle(m, 26, ("wheel_rl", "wheel_rr"))
    plate = M.tread_plate((140, 143, 150))
    # the deck: tread plate over a frame, with a painted rail each side
    for s in (-1, 1):
        m.box("trim", s * 8 - 1.4, 11.8, -4, s * 8 + 1.4, 16.2, 57.6, DARK, name="subframe", split=16)
        m.box("body", s * 18.0 - 0.5, 16.2, -4, s * 18.0 + 0.5, 20.8, 57.6, M.paint_edged, name="deck_rail", split=13)
        for i in range(7):
            z = 1.0 + i * 8.0
            m.box("trim", s * 18.7 - 0.35, 17.2, z - 1.1, s * 18.7 + 0.35, 19.4, z + 1.1, M.iron, name="stake_pocket")
            m.box("lights", s * 18.62 - 0.2, 17.6, z + 3.2, s * 18.62 + 0.2, 18.4, z + 4.6, M.amber_plain if i < 6 else M.glow_red, name="deck_marker")
    tape(m, 18.6, 16.3, -3.4, 57.0, 0.8)
    m.box("trim", -17.6, 16.2, -4, 17.6, 20.0, 56.4, {"*": DARK, "up": plate, "down": M.iron}, name="deck", split=16)
    m.box("trim", -17.6, 17.6, 56.4, 17.6, 19.6, 58.4, {"*": DARK, "up": plate}, rot=(4, 0, 0), name="deck_tail", split=16)
    # tie-down slots and yellow marks where wheels go
    for x in (-11.8, 11.8):
        for z in (5.0, 21.0, 37.0, 49.0):
            m.box("trim", x - 0.5, 19.9, z - 1.6, x + 0.5, 20.08, z + 1.6, M.void, name="tie_slot")
        for z in (11.0, 45.0):
            m.box("trim", x - 2.4, 19.95, z - 3.2, x + 2.4, 20.2, z + 3.2, M.on(YELLOW, M.slats((240, 186, 26), (196, 146, 14), 1.0, 0.5)), name="wheel_strap")
            m.box("trim", x - 0.6, 20.1, z + 3.0, x + 0.6, 20.7, z + 4.2, M.iron, name="ratchet")
    # a headboard, the cab rack, a winch with its cable out
    m.box("body", -17.8, 20.0, -4.2, 17.8, 30.0, -3.0, M.paint_edged, name="headboard", split=18)
    m.box("trim", -17.9, 29.8, -4.4, 17.9, 30.8, -2.8, M.iron, name="headboard_rail", split=18)
    for s in (-1, 1):
        m.rod("trim", (s * 14.0, 14.0, -5.4), (s * 14.0, 49.4, -5.4), 0.8, DARK, "rack_post")
        m.box("trim", s * 10.0 - 2.3, 49.6, -6.6, s * 10.0 + 2.3, 52.6, -4.8, M.black, name="work_lamp_shell")
        m.box("lights", s * 10.0 - 2.0, 49.9, -5.0, s * 10.0 + 2.0, 52.3, -4.55, M.lens((255, 244, 214), ribs=1.0), name="work_lamp")
    m.box("trim", -14.0, 30.6, -5.6, 14.0, 48.6, -5.2, M.mesh((0, 0, 0), (62, 64, 70), 2.0, cut=True), name="rack_mesh", split=15)
    m.rod("trim", (-14.6, 49.0, -5.4), (14.6, 49.0, -5.4), 0.8, DARK, "rack_top")
    m.box("trim", -7.0, 20.0, -2.6, 7.0, 22.6, 4.0, DARK, name="winch_frame")
    m.pair("trim", 3.4, 22.0, -2.0, 4.4, 28.0, 3.4, M.iron, name="winch_cheek")
    P.tube(m, "trim", (-3.4, 25.0, 0.7), (3.4, 25.0, 0.7), 2.0, M.slats((186, 189, 196), (120, 123, 130), 0.5, 0.25, vertical=True), 10, "winch_drum")
    m.box("trim", 4.4, 22.8, -1.4, 8.8, 27.2, 2.8, M.black, name="winch_motor")
    m.rod("trim", (0, 23.4, 2.2), (0, 20.5, 8.0), 0.2, M.alu, "cable")
    m.rod("trim", (0, 20.4, 8.0), (0, 20.4, 49.4), 0.2, M.alu, "cable")
    m.box("trim", -1.0, 20.0, 49.2, 1.0, 21.6, 51.6, YELLOW, name="hook")
    m.box("trim", -0.5, 20.0, 51.6, 0.5, 20.7, 53.2, M.iron, name="hook")
    # rams under the deck, toolboxes
    for s in (-1, 1):
        P.tube(m, "trim", (s * 4, 14.0, 12), (s * 4, 14.0, 30), 1.6, DARK, 8, "ram_body")
        P.tube(m, "trim", (s * 4, 14.0, 30), (s * 4, 14.0, 44), 0.9, M.chrome, 8, "ram_rod")
        a, d = sorted((s * 11.4, s * 17.6))
        m.box("trim", a, 7.4, 3.2, d, 15.8, 15.6, M.tread_plate(), name="toolbox")
        x = s * 17.7
        m.box("trim", x - 0.2, 8.2, 4.0, x + 0.2, 15.0, 14.8, M.flat((190, 193, 199), 0.04), name="toolbox_door")
        m.box("trim", x - 0.3, 11.0, 8.6, x + 0.5, 12.2, 10.2, M.black, name="toolbox_latch")
    # tail
    m.box("trim", -17.8, 11.6, 57.0, 17.8, 17.2, 58.4, DARK, name="tail_plate", split=18)
    m.box("trim", -10.6, 13.6, 58.3, 10.6, 16.6, 58.6, HAZARD, name="tail_hazard", split=11)
    rear_lamps(m, 13.0, 16.4, 58.9, 11.8, 17.2)
    P.plate(m, 1, 10.0, 59.6, h=2.8)
    m.box("trim", -11.8, 6.0, 57.0, 11.8, 8.6, 59.4, YELLOW, name="lift_bar", split=12)
    for s in (-1, 1):
        m.box("trim", s * 10.4 - 1.4, 5.8, 58.6, s * 10.4 + 1.4, 13.6, 60.4, YELLOW, name="lift_fork")
        m.box("trim", s * 10.4 - 1.5, 8.0, 60.0, s * 10.4 + 1.5, 9.0, 60.6, M.black, name="lift_pad")
    m.box("trim", -2.0, 6.4, 50.0, 2.0, 9.0, 57.2, DARK, name="lift_arm")
    mudflaps(m, 36.4)
    return m


def wrecker():
    m = Model("wrecker", "Wrecker", [eye(-8, 26, -17), eye(8, 26, -17)])
    truck_cab(m, tow_sign)
    dual_axle(m, 20, ("wheel_rl", "wheel_rr"), guard=False)
    # tool bodies along both sides, painted, with doors over the wheels
    b = Body(m, [(z, [(17.4, 9.2), (18, 10.6), (18, 20), (18, 27.0), (17.2, 28.2), (10, 28.4)]) for z in (-4.6, 40.6)], [(7, 20, 8.9)])
    b.skin(bands=(0, 1, 2, 3))
    P.flare(m, 17.9, 7, 20, 8.9, 0.6, 0.5, 12, 180, M.black, bone="trim")
    P.well(m, 8.6, 17.8, 7, 20, 9.0)
    plate = M.tread_plate((196, 199, 205))
    for s in (-1, 1):
        a, d = sorted((s * 9.8, s * 18.3))
        m.box("trim", a, 28.2, -4.8, d, 29.2, 40.8, plate, name="body_top", split=16)
        a, d = sorted((s * 9.8, s * 10.4))
        m.box("body", a, 15.6, -4.6, d, 28.2, 40.6, M.paint, name="body_inner", split=16)
        for z in (-4.6, 40.6):
            a, d = sorted((s * 10, s * 17.6))
            m.panel("body", [(a, 9.4, z), (d, 9.4, z), (d, 28.0, z), (a, 28.0, z)], M.paint, out=(0, 0, np.sign(z)), name="body_end")
        for z0, z1, y0 in ((-3.4, 9.4, 10.6), (10.8, 29.4, 18.4), (30.8, 39.6, 10.6)):
            x = s * 18.1
            m.box("body", x - 0.25, y0, z0, x + 0.25, 26.8, z1, M.paint_edged, name="compartment_door", split=20)
            m.box("trim", x - 0.3, 24.2, (z0 + z1) / 2 - 1.4, x + 0.6, 25.4, (z0 + z1) / 2 + 1.4, M.chrome, name="compartment_latch")
            for zh in (z0 + 0.4, z1 - 1.2):
                m.box("trim", x - 0.3, 21.0, zh, x + 0.45, 22.6, zh + 0.8, M.iron, name="hinge")
    tape(m, 18.05, 9.6, -4.0, 10.6)
    tape(m, 18.05, 9.6, 29.6, 40.0)
    m.box("body", -17.6, 13.0, -5.8, 17.6, 30.0, -4.6, M.paint_edged, name="body_front", split=18)
    m.box("trim", -17.8, 29.8, -6.0, 17.8, 30.8, -4.4, M.iron, name="headboard_rail", split=18)
    m.box("trim", -9.8, 12.0, -4.6, 9.8, 16.0, 40.6, {"*": DARK, "up": M.tread_plate((120, 123, 130))}, name="body_floor", split=16)
    # the mast and its winches
    m.box("trim", -6.0, 16.0, -3.0, 6.0, 31.0, 6.4, M.on(DARK, M.dots((120, 123, 130), [(0.1, 0.1), (0.9, 0.1), (0.1, 0.9), (0.9, 0.9)], 0.4)), name="mast")
    m.pair("trim", 5.6, 26.0, -3.4, 6.4, 34.6, 6.8, M.iron, name="mast_cheek")
    for s in (-1, 1):
        P.tube(m, "trim", (s * 1.2, 33.4, 1.0), (s * 5.4, 33.4, 1.0), 2.3, M.slats((186, 189, 196), (120, 123, 130), 0.5, 0.25, vertical=True), 10, "winch_drum")
        P.tube(m, "trim", (s * 5.2, 33.4, 1.0), (s * 5.6, 33.4, 1.0), 3.0, M.iron, 10, "winch_flange")
        P.tube(m, "trim", (s * 1.0, 33.4, 1.0), (s * 1.3, 33.4, 1.0), 3.0, M.iron, 10, "winch_flange")
        P.tube(m, "trim", (s * 6.4, 31.0, 1.0), (s * 8.4, 31.0, 1.0), 1.6, M.black, 8, "winch_motor")
    # the boom, raised over the back
    with m.placed((-24, 0, 0), (0, 30, 2)):
        m.box("trim", -3.0, 28.0, 2, 3.0, 34.0, 24, M.on(DARK), name="boom", split=22)
        m.box("trim", -2.4, 28.6, 24, 2.4, 33.4, 40, YELLOW, name="boom_extension")
        for s in (-1, 1):
            m.box("trim", s * 3.05 - 0.12, 30.0, 4, s * 3.05 + 0.12, 32.0, 22, HAZARD, name="boom_stripe")
            m.box("trim", s * 2.9 - 0.4, 26.0, 38, s * 2.9 + 0.4, 34.6, 44, M.iron, name="boom_head")
            P.tube(m, "trim", (s * 1.6 - 0.6, 29.0, 41.4), (s * 1.6 + 0.6, 29.0, 41.4), 2.2, M.flat((160, 163, 170), 0.05), 10, "sheave")
            m.box("lights", s * 3.4 - 0.3, 31.6, 39.0, s * 3.4 + 0.3, 33.6, 41.6, M.amber_plain, name="boom_lamp")
            m.rod("trim", (s * 1.4, 35.0, 4), (s * 1.6, 31.4, 41.4), 0.16, M.alu, "cable")
    with m.placed((20, 0, 0), (0, 16, 12)):
        P.tube(m, "trim", (0, 16, 12), (0, 27.4, 12), 1.9, DARK, 8, "ram_body")
        P.tube(m, "trim", (0, 27.4, 12), (0, 36.0, 12), 1.0, M.chrome, 8, "ram_rod")
    # cables down to the hooks
    for s in (-1, 1):
        m.rod("trim", (s * 1.6, 43.6, 40.8), (s * 1.6, 29.6, 40.8), 0.16, M.alu, "cable")
        m.box("trim", s * 1.6 - 1.0, 26.4, 39.9, s * 1.6 + 1.0, 29.8, 41.7, YELLOW, name="hook_block")
        m.box("trim", s * 1.6 - 0.4, 23.8, 40.4, s * 1.6 + 0.4, 26.4, 41.2, M.iron, name="hook")
        m.box("trim", s * 1.6 - 0.4, 23.4, 40.6, s * 1.6 + 0.4, 24.2, 42.6, M.iron, name="hook")
    # chains and cones in the bed
    for i in range(5):
        m.box("trim", -8.6 + i * 1.0, 16.0, 30.0 + (i % 2), -7.9 + i * 1.0, 16.8, 37.0 + (i % 2), M.iron, name="chain", rot=(0, 8 * (i % 3), 0))
    for i in range(3):
        m.box("trim", 5.0, 16.0 + i * 1.5, 31.0, 9.4, 16.8 + i * 1.5, 35.4, M.flat((244, 100, 24), 0.03), name="cone_base")
        m.box("trim", 5.9, 16.8 + i * 1.5, 31.9, 8.5, 18.6 + i * 1.5, 34.5, M.flat((244, 100, 24), 0.03), name="cone")
    m.box("trim", 6.4, 21.0, 32.4, 8.0, 24.4, 34.0, M.on(M.flat((244, 100, 24), 0.03), M.slats((244, 244, 240), (244, 100, 24), 1.5, 0.75)), name="cone")
    # tail
    m.box("trim", -17.8, 9.0, 40.4, 17.8, 28.2, 41.2, M.on(DARK), name="rear_panel", split=18)
    m.box("trim", -10.4, 12.6, 41.1, 10.4, 15.6, 41.5, HAZARD, name="rear_hazard", split=11)
    rear_lamps(m, 17.0, 21.4, 41.7, 12.2, 17.2)
    for s in (-1, 1):
        m.box("lights", s * 15.0 - 2.0, 24.6, 40.9, s * 15.0 + 2.0, 27.2, 41.7, M.lens((255, 244, 214), ribs=1.0), name="work_lamp")
        m.rod("trim", (s * 11.0, 17.4, 42.6), (s * 11.0, 26.6, 42.6), 0.4, M.chrome, "grab_rail")
        m.box("trim", s * 13.6 - 3.6, 8.0, 40.8, s * 13.6 + 3.6, 9.0, 44.0, {"*": DARK, "up": M.tread_plate()}, name="rear_step")
    for i in range(4):
        m.box("trim", -7.4 + i * 4.4, 22.6, 41.1, -5.6 + i * 4.4, 24.4, 41.7, (M.flat((206, 34, 34), 0.02), YELLOW, M.flat((40, 150, 70), 0.02), M.chrome)[i], name="control_lever")
    P.plate(m, 1, 11.0, 41.9, h=2.8)
    # the wheel lift
    m.box("trim", -3.0, 4.8, 38.0, 3.0, 8.2, 56.0, DARK, name="lift_arm")
    m.pair("trim", 2.9, 5.6, 41.0, 3.2, 7.4, 54.0, HAZARD, name="lift_arm_stripe")
    m.box("trim", -14.0, 4.0, 55.0, 14.0, 7.2, 58.0, YELLOW, name="lift_crossbar", split=14)
    for s in (-1, 1):
        for x in (8.4, 12.6):
            m.box("trim", s * x - 0.6, 4.0, 58.0, s * x + 0.6, 7.0, 64.2, M.black, name="lift_fork")
        m.box("trim", s * 10.5 - 2.6, 4.0, 63.4, s * 10.5 + 2.6, 5.2, 64.6, M.black, name="lift_fork_end")
        m.box("lights", s * 14.0 - 0.2, 4.8, 55.6, s * 14.0 + 0.45, 6.4, 57.4, M.glow_red, name="lift_lamp")
    mudflaps(m, 30.4)
    return m


def garbage_truck():
    m = Model("garbage_truck", "Garbage Truck", [eye(-8, 26, -17), eye(8, 26, -17)])
    truck_cab(m)
    dual_axle(m, 30, ("wheel_rl", "wheel_rr"), guard=False)
    W = 17.0
    secs = [(z, [(16.2, 12.2), (W, 13.8), (W, 30), (W, 43.0), (16.2, 46.0), (13.4, 47.8), (0, 48.4)]) for z in (-6.0, 50.0)]
    b = Body(m, secs, [(7, 30, 9.2)])
    b.skin(step=14.0)
    b.cap(-6.0, out=(0, 0, -1))
    b.cap(50.0, out=(0, 0, 1), y0=30)
    P.flare(m, 17.0, 7, 30, 9.2, 0.6, 0.6, 12, 170, M.black, bone="trim")
    P.well(m, 8.6, 16.8, 7, 30, 9.3)
    # ribs, the yellow line, the sign
    for z in (-5.4, 48.0):
        m.pair("trim", 16.6, 13.4, z, 17.7, 43.4, z + 1.4, DARK, name="body_rib", split=16)
    for z, y in ((7.0, 13.4), (18.6, 16.8), (40.0, 16.8)):
        m.pair("trim", 16.6, y, z, 17.7, 29.4, z + 1.4, DARK, name="body_rib", split=16)
    m.pair("trim", 16.6, 29.2, -4.0, 17.6, 30.4, 48.0, DARK, name="body_rib", split=17)
    m.pair("trim", 16.8, 18.0, -4.0, 17.25, 20.2, 48.0, YELLOW, name="stripe", split=18)
    t = M.Sheet("zy", -6, 20, 50, 46)
    t.read, t.about = True, 24.0
    t.text(26.8, 37.4, "RECYCLE", (250, 252, 250), 0.72, bold=True)
    for i in range(3):  # three chasing arrows
        a = np.radians(90 + 120 * i)
        cx, cy, r = 3.6, 36.4, 4.4
        p = lambda th, rr: (cx + rr * np.cos(th), cy + rr * np.sin(th))
        for k in range(4):
            u, v = a - 0.2 - k * 0.29, a - 0.2 - (k + 1) * 0.29
            t.poly([p(u, r), p(v, r), p(v, r - 1.9), p(u, r - 1.9)], (250, 252, 250))
        t.poly([p(a - 1.3, r + 1.1), p(a - 1.95, r - 0.95), p(a - 1.3, r - 3.0)], (250, 252, 250))
    for s in (-1, 1):
        for z0, z1 in ((-3.8, 9.8), (9.8, 26.0), (26.0, 47.9)):
            m.panel("trim", [(s * 17.12, 30.6, z0), (s * 17.12, 43.0, z0), (s * 17.12, 43.0, z1), (s * 17.12, 30.6, z1)], M.on(M.decal(t)), out=(s, 0, 0), name="signwriting", ao=0.5)
    # roof hatch and front bulge over the cab
    m.box("trim", -6.0, 48.0, 8.0, 6.0, 49.2, 18.0, M.on(DARK), name="roof_hatch")
    m.box("trim", -14.0, 46.4, -7.0, 14.0, 47.6, -5.4, M.iron, name="packer_rail", split=14)
    # the tailgate: a hinged hopper that curves out over the back
    sec = [(50.0, 46.6), (53.6, 43.4), (57.4, 37.6), (61.0, 32.6), (63.8, 28.4)]
    for (za, ya), (zb, yb) in zip(sec, sec[1:]):
        m.panel("body", [(-16.4, ya, za), (16.4, ya, za), (16.4, yb, zb), (-16.4, yb, zb)], M.paint, out=(0, 1, 1), name="tailgate")
        for s in (-1, 1):
            m.panel("body", [(s * W, 11.0, za), (s * W, ya - 0.6, za), (s * W, yb - 0.6, zb), (s * W, 11.0, zb)], M.paint, out=(s, 0, 0), name="tailgate_side")
            m.rod("trim", (s * 16.8, ya - 0.2, za), (s * 16.8, yb - 0.2, zb), 0.55, DARK, "tailgate_edge")
    m.box("body", -16.8, 26.6, 62.8, 16.8, 29.0, 64.2, M.paint_edged, name="hopper_brow", split=17)
    m.box("trim", -16.6, 10.6, 50.4, 16.6, 11.4, 64.0, DARK, name="hopper_floor", split=17)
    m.panel("trim", [(-16.4, 11.4, 61.6), (16.4, 11.4, 61.6), (16.4, 27.0, 53.0), (-16.4, 27.0, 53.0)], M.flat((56, 58, 64), 0.1), out=(0, 0, 1), name="hopper_back")
    m.box("trim", -14.4, 22.6, 54.0, 14.4, 25.4, 61.4, STEEL, rot=(-28, 0, 0), name="packer_blade", split=15)
    m.box("trim", -14.4, 21.8, 60.4, 14.4, 22.8, 61.6, YELLOW, rot=(-28, 0, 0), name="packer_blade_edge", split=15)
    for i, (x, y, z, cc, r) in enumerate(((-9, 13.2, 60.6, (40, 42, 46), 10), (-3, 13.0, 61.0, (52, 54, 60), -14), (4, 13.4, 60.4, (36, 92, 60), 24), (10, 13.0, 61.0, (48, 50, 56), 6))):
        m.box("trim", x - 2.6, y - 1.8, z - 2.0, x + 2.6, y + 2.0, z + 2.0, M.flat(cc, 0.1), rot=(r, r * 2, 0), name="trash_bag")
        m.box("trim", x - 0.6, y + 1.8, z - 0.6, x + 0.6, y + 2.8, z + 0.6, M.flat(cc, 0.1), rot=(r, r * 2, 0), pivot=(x, y, z), name="trash_bag_knot")
    m.box("trim", -14.6, 11.0, 63.2, 14.6, 13.4, 65.8, M.on(M.iron), name="hopper_lip", split=15)
    m.box("trim", -14.0, 12.0, 65.7, 14.0, 13.2, 66.0, HAZARD, name="hopper_lip_stripe", split=14)
    for s in (-1, 1):
        a, d = sorted((s * 14.4, s * 17.0))
        m.box("body", a, 10.6, 62.6, d, 28.0, 64.4, M.paint_edged, name="hopper_post")
        x = s * 17.12
        m.panel("trim", [(x, 12.0, 52.0), (x, 26.0, 52.0), (x, 26.0, 62.0), (x, 12.0, 62.0)], HAZARD, out=(s, 0, 0), name="tail_hazard")
        m.rod("trim", (s * 17.8, 28.0, 60.4), (s * 17.8, 37.0, 54.0), 1.0, DARK, "gate_ram", square=False)
        m.rod("trim", (s * 17.8, 37.0, 54.0), (s * 17.8, 43.4, 49.6), 0.55, M.chrome, "gate_ram_rod")
        # steps and grab bars for the crew
        m.box("trim", s * 14.4 - 3.4, 7.6, 62.4, s * 14.4 + 3.4, 8.6, 67.4, {"*": M.iron, "up": M.tread_plate()}, name="crew_step")
        m.rod("trim", (s * 17.6, 22.0, 64.2), (s * 17.6, 36.0, 62.0), 0.4, YELLOW, "grab_bar")
        m.box("lights", s * 15.7 - 1.0, 17.0, 64.2, s * 15.7 + 1.0, 21.0, 64.9, M.red, name="taillight")
        q = (s * 15.7 - 1.0, 21.4, 64.2, s * 15.7 + 1.0, 23.6, 64.9)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("lights", s * 15.7 - 1.0, 14.4, 64.2, s * 15.7 + 1.0, 16.6, 64.9, M.reverse, name="reverse_lamp")
        m.box("lights", s * 13.0 - 1.6, 47.4, 46.6, s * 13.0 + 1.6, 50.2, 49.8, M.amber_plain, name="rear_beacon")
        m.box("trim", s * 13.0 - 1.9, 46.6, 46.3, s * 13.0 + 1.9, 47.6, 50.1, M.black, name="rear_beacon_base")
    P.plate(m, 1, 9.0, 66.1, h=2.6)
    mudflaps(m, 40.4)
    return m


def dump_truck():
    m = Model("dump_truck", "Dump Truck", [eye(-8, 26, -17), eye(8, 26, -17)])
    truck_cab(m)
    dual_axle(m, 24, ("wheel_rl", "wheel_rr"))
    dual_axle(m, 40, ("wheel_rl2", "wheel_rr2"))
    for s in (-1, 1):
        m.box("trim", s * 8 - 1.4, 11.8, -4, s * 8 + 1.4, 16.0, 56.4, DARK, name="subframe", split=16)
        m.box("trim", s * 8 - 2.0, 13.0, 55.6, s * 8 + 2.0, 18.0, 59.4, M.iron, name="hinge")
    P.tube(m, "trim", (-9.8, 17, 58), (9.8, 17, 58), 0.8, M.chrome, 8, "hinge_pin")
    P.tube(m, "trim", (0, 11.6, -2), (0, 16.6, -2), 2.4, DARK, 10, "ram_body")
    rear_lamps(m, 11.6, 15.0, 59.0, 11.8, 17.2)
    m.box("trim", -17.4, 10.8, 57.0, 17.4, 15.6, 58.2, DARK, name="tail_bar", split=18)
    P.plate(m, 1, 9.4, 59.6, h=2.8)
    mudflaps(m, 50.2)
    # the bed: steel sides with ribs, a cab guard, a tailgate on chains
    m.bone("bed", (0, 17, 58))
    side = M.on(M.flat((116, 119, 127), 0.09))
    worn = M.flat((132, 134, 140), 0.16)
    m.box("bed", -17.0, 16.8, -4, 17.0, 18.6, 58, {"*": STEEL, "up": worn, "down": DARK}, name="bed_floor", split=18)
    for s in (-1, 1):
        a, d = sorted((s * 16.2, s * 17.0))
        m.box("bed", a, 18.6, -4, d, 40.0, 58, {"*": side, "east" if s < 0 else "west": worn}, name="bed_side", split=16)
        m.panel("bed", [(s * 16.2, 21.4, -4), (s * 13.6, 18.65, -4), (s * 13.6, 18.65, 57.6), (s * 16.2, 21.4, 57.6)], worn, out=(-s, 1, 0), name="bed_corner")
        for z in (-3.0, 7.2, 17.4, 27.6, 37.8, 48.0, 56.8):
            a, d = sorted((s * 17.0, s * 17.9))
            m.box("bed", a, 17.2, z - 0.8, d, 40.0, z + 0.8, STEEL, name="bed_rib")
        a, d = sorted((s * 15.7, s * 18.0))
        m.box("bed", a, 40.0, -4.4, d, 41.6, 58.2, STEEL, name="bed_top_rail", split=16)
        m.box("bed", s * 17.6 - 0.25, 27.8, -4, s * 17.6 + 0.25, 28.8, 57.6, STEEL, name="bed_belt", split=16)
        for i in range(6):
            m.box("bed", s * 18.0 - 0.1, 40.3, 0.8 + i * 10, s * 18.0 + 0.2, 41.2, 4.2 + i * 10, M.reflector(size=1.7), name="reflective_tape")
        # tarp arms and gate chains
        m.rod("bed", (s * 18.4, 30.0, 26.0), (s * 18.4, 44.6, -3.0), 0.4, ALU, "tarp_arm")
        m.rod("bed", (s * 17.4, 38.6, 58.6), (s * 17.4, 27.0, 59.6), 0.22, M.chrome, "gate_chain")
        m.box("bed", s * 15.4 - 1.4, 38.2, 58.0, s * 15.4 + 1.4, 41.0, 60.0, M.iron, name="gate_hinge")
        m.box("bed", s * 14.0 - 1.0, 18.2, 58.6, s * 14.0 + 1.0, 20.4, 60.2, M.iron, name="gate_latch")
    m.box("bed", -17.0, 18.6, -5.0, 17.0, 46.0, -4.0, {"*": side, "south": worn}, name="bed_front", split=17)
    for x in (-12, -4, 4, 12):
        m.box("bed", x - 0.8, 17.4, -5.9, x + 0.8, 45.8, -5.0, STEEL, name="bed_front_rib")
    guard_over_lights(m, STEEL, side)
    P.tube(m, "bed", (-15.4, 47.4, -4.4), (15.4, 47.4, -4.4), 1.3, M.flat((40, 88, 160), 0.08), 8, "tarp_roll")
    m.box("bed", -16.8, 18.8, 57.4, 16.8, 40.6, 58.6, {"*": side, "north": worn}, name="tailgate", split=17)
    for y in (20.0, 27.6, 38.0):
        m.box("bed", -16.8, y, 58.5, 16.8, y + 1.4, 59.4, STEEL, name="tailgate_rib", split=17)
    m.box("bed", -14.6, 31.4, 58.55, 14.6, 35.4, 58.85, HAZARD, name="tailgate_hazard", split=15)
    m.door = (16.15, 22.0, -20.3, 5.5)
    return m


def guard_over_lights(m, steel, side):
    """The dump bed's cab guard: a shelf over the cab, held clear of the light bar."""
    m.box("bed", -17.0, 46.0, -5.0, 17.0, 53.2, -4.0, {"*": side}, name="bed_front_top", split=17)
    m.box("bed", -16.6, 53.0, -24.0, 16.6, 54.0, -4.0, {"*": steel, "up": side}, name="cab_guard", split=17)
    for x in (-14, -5, 5, 14):
        m.box("bed", x - 0.6, 52.2, -23.6, x + 0.6, 53.0, -4.8, steel, name="cab_guard_rib")
    m.box("bed", -16.8, 52.0, -24.6, 16.8, 54.2, -23.8, steel, name="cab_guard_lip", split=17)


def cement_mixer():
    m = Model("cement_mixer", "Cement Mixer", [eye(-8, 26, -17), eye(8, 26, -17)])
    truck_cab(m)
    dual_axle(m, 26, ("wheel_rl", "wheel_rr"))
    dual_axle(m, 42, ("wheel_rl2", "wheel_rr2"))
    for s in (-1, 1):
        m.box("trim", s * 8 - 1.4, 11.8, -6, s * 8 + 1.4, 16.0, 59.0, DARK, name="subframe", split=16)
    m.box("trim", -17.4, 11.0, 58.4, 17.4, 16.2, 59.8, DARK, name="tail_bar", split=18)
    rear_lamps(m, 12.0, 15.4, 60.4, 11.8, 17.2)
    P.plate(m, 1, 9.4, 60.9, h=2.8)
    mudflaps(m, 52.2)
    # pedestals the drum rides on
    m.box("trim", -7.4, 16.0, -6.4, 7.4, 27.0, 0.0, STEEL, name="front_pedestal")
    P.tube(m, "trim", (0, 32.0, -5.4), (0, 32.0, 0.6), 4.0, M.iron, 10, "gearbox")
    for s in (-1, 1):
        a = s * 8.4
        m.rod("trim", (s * 9.6, 15.6, 41.4), (a, 35.4, 47.0), 1.1, STEEL, "rear_pedestal")
        m.rod("trim", (s * 9.6, 15.6, 53.4), (a, 35.4, 48.4), 1.1, STEEL, "rear_pedestal")
        P.tube(m, "trim", (s * 6.2, 34.4, 46.4), (s * 6.2, 34.4, 49.2), 1.7, M.chrome, 10, "roller")
        m.box("trim", s * 7.0 - 1.4, 32.4, 45.6, s * 7.0 + 1.4, 35.2, 50.0, M.iron, name="roller_mount")
    m.box("trim", -9.6, 24.2, 46.4, 9.6, 26.0, 49.0, STEEL, name="cross_beam", split=20)
    # hopper and chute
    hop = M.flat((66, 69, 76), 0.08)
    for s in (-1, 1):
        m.panel("trim", [(s * 5.4, 53.6, 47.6), (s * 5.4, 53.6, 57.0), (s * 2.6, 45.0, 54.6), (s * 2.6, 45.0, 50.4)], hop, out=(s, 0, 0), name="hopper")
        m.rod("trim", (s * 8.6, 35.4, 48.4), (s * 5.0, 49.4, 52.4), 0.6, STEEL, "hopper_stay")
    m.panel("trim", [(-5.4, 53.6, 57.0), (5.4, 53.6, 57.0), (2.6, 45.0, 54.6), (-2.6, 45.0, 54.6)], hop, out=(0, 0, 1), name="hopper")
    m.panel("trim", [(-5.4, 53.6, 47.6), (5.4, 53.6, 47.6), (2.6, 45.0, 50.4), (-2.6, 45.0, 50.4)], hop, out=(0, 0, -1), name="hopper")
    for s in (-1, 1):
        m.box("trim", s * 5.4 - 0.35, 53.2, 47.2, s * 5.4 + 0.35, 54.1, 57.4, M.iron, name="hopper_rim")
    for z in (47.4, 57.2):
        m.box("trim", -5.6, 53.2, z - 0.35, 5.6, 54.1, z + 0.35, M.iron, name="hopper_rim")
    with m.placed((24, 0, 0), (0, 32, 53)):
        m.box("trim", -3.4, 31.0, 53.0, 3.4, 31.6, 71.0, ALU, name="chute", split=18)
        m.pair("trim", 3.2, 31.0, 53.0, 3.8, 33.6, 71.0, ALU, name="chute_side", split=18)
        m.box("trim", -4.0, 30.4, 60.0, 4.0, 31.0, 61.2, M.iron, name="chute_band")
        m.box("trim", -4.0, 30.4, 69.8, 4.0, 31.0, 71.2, YELLOW, name="chute_lip")
    m.rod("trim", (0, 17.0, 57.6), (0, 28.4, 61.6), 0.9, DARK, "chute_ram")
    m.rod("trim", (0, 25.0, 60.4), (0, 28.6, 61.8), 0.55, M.chrome, "chute_ram_rod")
    # ladder up to the hopper, a water tank, a hose, spare chutes on the wing
    for x in (12.6, 17.2):
        m.rod("trim", (x, 15.6, 52.4), (x, 50.4, 52.4), 0.35, YELLOW, "ladder")
    for i in range(8):
        m.rod("trim", (12.6, 18.4 + i * 4.0, 52.4), (17.2, 18.4 + i * 4.0, 52.4), 0.3, YELLOW, "ladder_rung")
    m.box("trim", 9.0, 45.6, 48.6, 17.8, 46.4, 53.2, {"*": M.iron, "up": M.tread_plate()}, name="platform")
    for z in (48.8, 53.0):
        m.rod("trim", (17.4, 46.4, z), (17.4, 53.4, z), 0.3, YELLOW, "platform_rail")
    m.rod("trim", (17.4, 53.4, 48.8), (17.4, 53.4, 53.0), 0.3, YELLOW, "platform_rail")
    P.tube(m, "trim", (-13.0, 16.4, -2.6), (-13.0, 38.4, -2.6), 3.6, M.flat((44, 108, 196), 0.05), 12, "water_tank")
    P.tube(m, "trim", (-13.0, 38.4, -2.6), (-13.0, 39.4, -2.6), 2.4, M.flat((36, 92, 170), 0.05), 12, "water_tank_top")
    P.tube(m, "trim", (-13.0, 21.0, -2.6), (-13.0, 21.8, -2.6), 3.75, M.black, 12, "water_tank_strap")
    P.tube(m, "trim", (-13.0, 33.0, -2.6), (-13.0, 33.8, -2.6), 3.75, M.black, 12, "water_tank_strap")
    m.ring("trim", (-17.2, 27.4, -2.6), 1.6, 2.8, 0.7, 10, M.flat((206, 60, 40), 0.05), 0, "hose_reel", "reel")
    # the drum
    m.bone("drum_mount", (0, 35, 24), rot=(-9.82, 0, 0))
    m.bone("drum", (0, 35, 24), parent="drum_mount")
    red, white = np.array((206, 44, 40.0)), np.array((240, 241, 243.0))

    def swirl(F, rgba):
        t = np.arctan2(F.y - 35, F.x) / (2 * np.pi)
        k = np.mod(t * 2 + (F.z - 24) / 15.0, 1.0)
        rgba[..., :3] = np.where((k < 0.3)[..., None], red, white)
        rgba[(k > 0.3) & (k < 0.36), :3] = (150, 152, 158)
        g = np.sin(F.x * 1.7 + F.z * 0.9) * np.sin(F.z * 1.3 - F.y)
        rgba[..., :3] *= (1 - 0.05 * np.clip(g, 0, 1))[..., None]
    c = (0, 35, 0)
    P.lathe(m, "drum", c, [(-1.6, 0.0), (-1.6, 5.4), (3.0, 8.6), (11.0, 11.4), (26.0, 11.8), (38.0, 8.6), (46.0, 5.8)], 16, swirl, "drum", start=11.25)
    P.lathe(m, "drum", c, [(46.0, 6.6), (49.0, 6.6)], 16, M.chrome, "drum_track", start=11.25)
    P.lathe(m, "drum", c, [(46.0, 5.8), (46.0, 6.6)], 16, M.iron, "drum_track", start=11.25)
    P.lathe(m, "drum", c, [(49.0, 6.6), (49.0, 5.2), (51.4, 5.0), (51.4, 3.4)], 16, M.iron, "drum_mouth", start=11.25)
    P.lathe(m, "drum", c, [(49.6, 3.4), (49.6, 0.0)], 16, M.void, "drum_mouth", start=11.25)
    m.door = (16.15, 22.0, -20.3, 5.5)
    return m


MODELS = {f.__name__: f for f in (flatbed, wrecker, garbage_truck, dump_truck, cement_mixer)}
