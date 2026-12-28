"""The big ones: the semi truck, the city bus and the fire truck."""
import numpy as np

import mats as M
import parts as P
from body import Body, Cabin
from cars import cowl_grille, door_card, eye, interior, looking_glass, mirrored, round_lens, side_seams, top_seams
from kit import Model
from pickups import frame_rails
from trucks import DARK, STEEL, YELLOW, dual_axle, mudflaps, stack, tank
from vans import ALU, tall_mirror

HEADLINER = M.flat((150, 149, 146), 0.04, edged=False)


def semi_truck():
    m = Model("semi_truck", "Semi Truck", [eye(-9, 25, -12), eye(9, 25, -12)])

    def f(z, w, fy, hx, hy, lo=10.2):
        return (z, [(w - 0.6, lo), (w, lo + 2.2), (w, fy - 2.0), (w - 1.6, fy), (hx + 0.8, fy + 1.0), (hx, hy - 2.6), (hx - 2.0, hy), (0, hy + 0.8)])
    b = Body(m, [f(-45.8, 16.0, 19.0, 12.4, 31.0, 11.4), f(-43.6, 17.8, 20.8, 12.6, 31.8), f(-39.0, 18.5, 21.6, 12.8, 32.2), f(-22.0, 18.5, 22.2, 13.6, 33.0)], [(8, -34, 9.7)])
    b.skin()
    b.cap(-45.8)
    for s in (-1, 1):  # the back of the wing, curving in to the cab
        q = lambda z, w, t: [(s * (w - 0.5), 10.0, z), (s * w, 12.2, z), (s * w, t - 1.8, z), (s * (w - 1.5), t, z), (s * 16.4, t + 0.4, z)]
        p0, p1 = q(-22.0, 18.5, 22.2), q(-18.4, 17.4, 17.8)
        for i in range(4):
            m.surface("body", np.array([p0[i], p0[i + 1], p1[i + 1], p1[i]]), M.paint, b.cut, name="wing_tail", out=(s, 0.3 + i * 0.3, 0.2))
    # ---- cab and sleeper in one
    W = 17.0
    cb = Body(m, [(z, [(16.4, 13.4), (W, 15.4), (W, 25.0), (16.9, 32.0), (16.4, 33.2), (0, 33.5)]) for z in (-22.2, 15.2)], [])
    cb.skin(bands=(0, 1, 2, 3))
    cb.cap(-22.2)
    c = Cabin(m, (-22.4, 33.2), (-20.0, 47.4), (14.8, 47.4), (15.2, 33.2), 16.6, 16.0, 33.2, 47.6, 49.0)
    w1 = [(-18.6, 34.8), (-17.8, 45.8), (-5.2, 45.8), (-5.2, 36.6), (-8.0, 34.8)]
    w2 = [(4.6, 37.4), (4.6, 42.6), (11.8, 42.6), (11.8, 37.4)]
    c.frames([w1, w2])
    c.windows([w1])
    c.windows([w2], M.glass((44, 50, 60), 150))
    c.screens(rear=False)
    c.rails([(-20.8, 33.8), (14.9, 33.8)], M.chrome, 0.28, name="belt_molding")
    m.box("trim", -0.4, 33.8, -22.7, 0.4, 47.2, -22.1, M.black, rot=(-9.6, 0, 0), pivot=(0, 33.2, -22.4), name="windshield_divider")
    m.panel("trim", [(-15.6, 47.2, -19.4), (15.6, 47.2, -19.4), (15.6, 47.2, 15.0), (-15.6, 47.2, 15.0)], HEADLINER, out=(0, -1, 0), name="headliner")
    # the roof: a fairing that climbs over the sleeper
    r = lambda z, top, x=16.1: (z, [(x, 47.4), (x - 0.4, max(top - 3.2, 47.5)), (x - 1.4, max(top - 1.0, 47.6)), (x - 4.4, top), (0, top + 0.4)])
    rb = Body(m, [r(-20.2, 47.8, 16.0), r(-16.6, 49.0), r(-9.0, 50.8), r(-2.0, 55.0), r(3.0, 56.6), r(15.0, 56.8)])
    rb.skin(step=14.0)
    m.panel("body", [(-16.9, 13.6, 15.2), (16.9, 13.6, 15.2), (16.6, 33.4, 15.2), (-16.6, 33.4, 15.2)], M.paint, out=(0, 0, 1), name="cab_back")
    c.across((15.2, 33.2), (14.8, 47.4), "body", M.paint, name="cab_back")
    rb.cap(15.0, out=(0, 0, 1))
    for x in (-11, -3.7, 3.7, 11):
        m.box("body", x - 0.5, 20.0, 15.1, x + 0.5, 54.0, 15.6, M.paint, name="cab_back_rib", split=20)
    m.box("trim", -16.0, 13.2, -21.6, 16.0, 14.0, 15.6, DARK, name="cab_underside", split=16)
    side_seams(m, [[(-19.0, 33.4), (-19.0, 16.0), (-3.8, 16.0), (-3.8, 47)], [(2.0, 15.6), (13.6, 15.6), (13.6, 29.8), (2.0, 29.8), (2.0, 15.6)]],
               faint=[[(-19, 27.6), (15, 27.6)], [(-1.2, 14), (-1.2, 50)], [(-44, 17.0), (-24, 17.4)]])
    top_seams(m, [[(0, -46), (0, -23)]], faint=mirrored([(7.4, -46), (8.2, -23)]), light=mirrored([(7.9, -46), (8.7, -23)]))
    # ---- nose: a tall chrome grille, round lamps in pods, a deep bumper
    m.box("trim", -12.2, 13.0, -47.6, 12.2, 32.4, -45.6, M.chrome, name="grille_surround", split=13)
    m.box("trim", -11.0, 14.0, -47.95, 11.0, 31.0, -47.4, {"*": M.black, "north": M.slats((206, 210, 217), (16, 17, 19), 1.375, 0.7, vertical=True)}, name="grille", split=11)
    m.box("trim", -0.5, 14.0, -48.2, 0.5, 31.0, -47.6, M.chrome, name="grille_bar")
    m.box("trim", -12.6, 31.6, -48.0, 12.6, 33.0, -45.0, M.chrome, name="grille_crown", split=13)
    m.box("trim", -2.4, 28.0, -48.4, 2.4, 30.6, -47.8, M.on(M.chrome, M.label("R", (30, 60, 140), None)), name="emblem")
    m.box("trim", -0.5, 33.6, -45.2, 0.5, 34.6, -41.6, M.chrome, name="hood_ornament")
    m.box("trim", -0.35, 34.4, -44.0, 0.35, 35.8, -41.4, M.chrome, rot=(24, 0, 0), name="hood_ornament")
    for s in (-1, 1):
        a, d = sorted((s * 12.8, s * 18.4))
        m.box("trim", a, 12.6, -47.2, d, 18.2, -44.4, M.chrome, name="headlight_pod")
        for k in (0, 1):
            x = a + 1.45 + k * 2.7
            m.ring("trim", (x, 15.4, -47.3), 1.15, 1.45, 0.3, 10, M.chrome, 2, "headlight_ring", "semiring")
            m.panel("lights", [(x - 1.25, 14.15, -47.4), (x + 1.25, 14.15, -47.4), (x + 1.25, 16.65, -47.4), (x - 1.25, 16.65, -47.4)], round_lens(x, 15.4, 1.25), out=(0, 0, -1), name="headlight")
        q = (a + 0.5, 18.2, -46.9, d - 0.5, 19.4, -45.0)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("lights", s * 18.5 - 0.3, 18.4, -42.6, s * 18.5 + 0.4, 19.6, -39.6, M.amber_plain, name="fender_marker")
        m.box("trim", s * 17.2 - 1.5, 5.4, -50.8, s * 17.2 + 1.5, 12.4, -48.2, M.chrome, rot=(0, -s * 20, 0), name="front_bumper")
        m.ring("trim", (s * 11.6, 8.9, -52.3), 1.2, 1.5, 0.3, 10, M.chrome, 2, "fog_ring", "fogring")
        m.panel("lights", [(s * 11.6 - 1.3, 7.6, -52.4), (s * 11.6 + 1.3, 7.6, -52.4), (s * 11.6 + 1.3, 10.2, -52.4), (s * 11.6 - 1.3, 10.2, -52.4)], round_lens(s * 11.6, 8.9, 1.3, (255, 244, 208)), out=(0, 0, -1), name="fog_lamp")
        P.tow_hook(m, s * 7.4, 5.2, -52.0, M.black)
        for i in range(3):
            m.box("trim", s * 13.35 - 0.3, 26.4 - i * 1.5, -42.0 + i, s * 13.35 + 0.3, 27.2 - i * 1.5, -34.0, M.chrome, name="hood_louvre")
        m.box("trim", s * 13.5 - 0.5, 25.8, -25.4, s * 13.5 + 0.8, 27.4, -24.0, M.black, name="hood_latch")
        # air cleaner canisters, twin stacks, steps and tanks
        P.tube(m, "trim", (s * 17.6, 21.0, -25.5), (s * 17.6, 34.0, -25.5), 2.6, M.chrome, 12, "air_cleaner")
        P.tube(m, "trim", (s * 17.6, 33.6, -25.5), (s * 17.6, 35.2, -25.5), 2.9, M.chrome, 12, "air_cleaner_cap")
        P.tube(m, "trim", (s * 17.6, 35.2, -25.5), (s * 17.6, 36.2, -25.5), 1.8, M.chrome, 12, "air_cleaner_cap")
        for y in (22.9, 30.1):
            P.tube(m, "trim", (s * 17.6, y, -25.5), (s * 17.6, y + 0.7, -25.5), 2.8, M.iron, 12, "air_cleaner_band")
        stack(m, s * 18.7, 12.2, 15.0, 67.0, 1.1, (0.4, 0.74))
        for y in (31.0, 52.6):
            m.box("trim", s * 17.4 - 1.0, y, 11.6, s * 17.4 + 1.0, y + 0.8, 12.8, M.chrome, name="stack_bracket")
        tank(m, s * 13.8, 9.8, -18.6, -1.6, 4.2, M.chrome, 3)
        for y in (7.0, 11.6):
            x0, x1 = sorted((s * 14.0, s * 19.0))
            m.box("trim", x0, y, -17.4, x1, y + 0.7, -5.6, {"*": M.chrome, "up": M.tread_plate()}, name="step")
        x0, x1 = sorted((s * 10.4, s * 17.4))
        m.box("trim", x0, 6.4, -0.6, x1, 13.2, 13.6, M.tread_plate(), name="side_box", split=15)
        m.box("trim", s * 17.5 - 0.2, 7.2, 0.4, s * 17.5 + 0.2, 12.6, 12.6, M.alu, name="side_box_door")
        m.box("trim", s * 17.7 - 0.2, 9.4, 5.6, s * 17.7 + 0.4, 10.6, 7.4, M.black, name="side_box_latch")
        for z in (1.0, 5.0, 9.0):
            m.box("lights", s * 17.05 - 0.2, 14.4, z, s * 17.05 + 0.25, 15.2, z + 1.2, M.amber_plain, name="cab_marker")
        # door furniture
        m.rod("trim", (s * 17.6, 18.6, -3.2), (s * 17.6, 38.0, -3.2), 0.32, M.chrome, "grab_rail")
        for y in (18.6, 38.0):
            m.box("trim", s * 17.2 - 0.6, y - 0.4, -3.6, s * 17.2 + 0.6, y + 0.4, -2.8, M.chrome, name="grab_rail_foot")
        # horns, roof
        P.tube(m, "trim", (s * 5.4, 51.4, -17.0), (s * 5.4, 51.4, -9.4), 0.55, M.chrome, 8, "horn")
        P.tube(m, "trim", (s * 5.4, 51.4, -18.6), (s * 5.4, 51.4, -17.0), 1.2, M.chrome, 8, "horn_bell")
        m.box("trim", s * 5.4 - 0.4, 49.4, -14.0, s * 5.4 + 0.4, 51.2, -13.0, M.chrome, name="horn_foot")
        m.box("lights", s * 12.6 - 1.0, 54.6, 14.6, s * 12.6 + 1.0, 55.6, 15.5, M.amber_plain, name="sleeper_marker")
        m.box("lights", s * 9.4 - 1.8, 45.0, 14.8, s * 9.4 + 1.8, 47.4, 15.7, M.lens((255, 244, 214), ribs=1.0), name="deck_lamp")
        m.rod("trim", (s * 15.4, 47.6, -19.0), (s * 15.4, 60.0, -17.6), 0.16, M.black, "antenna")
    m.box("trim", -16.0, 5.4, -52.0, 16.0, 12.4, -48.4, M.chrome, name="front_bumper", split=16)
    m.box("trim", -5.6, 5.8, -52.15, 5.6, 12.0, -51.9, M.on(M.chrome, M.slats((198, 202, 209), (24, 25, 28), 1.5, 1.0)), name="bumper_grille")
    m.box("trim", -14.0, 3.8, -50.0, 14.0, 5.4, -47.4, DARK, name="valance", split=14)
    P.plate(m, 0, 8.9, -52.7, h=3.0)
    P.handle(m, 16.9, 30.0, -7.4, L=2.8, mat=M.chrome, bone="trim")
    tall_mirror(m, 19.6, 31.0, -21.6, h=12.0, w=2.4, arm=3.4, mat=M.chrome)
    cowl_grille(m, 14.2, 33.4, -22.4, d=1.2)
    # visor and roof lamps
    m.box("body", -16.0, 46.6, -24.0, 16.0, 47.3, -19.6, M.paint_edged, rot=(-12, 0, 0), name="visor", split=16)
    for x in (-10.4, -5.2, 0, 5.2, 10.4):
        m.box("trim", x - 1.1, 48.4, -18.6, x + 1.1, 49.4, -16.0, M.chrome, name="marker_base")
        m.box("lights", x - 0.9, 48.6, -18.9, x + 0.9, 49.9, -16.8, M.amber_plain, name="cab_marker")
    # ---- chassis
    frame_rails(m, -46, 50, y=8.6, x=8.0, h=3.6)
    P.well(m, 12.0, 18.0, 8, -34, 9.8)
    for n, s in (("wheel_fl", -1), ("wheel_fr", 1)):
        P.wheel(m, n, s * 15.4, 8, -34, 8, 5.0, "steel", (222, 225, 231), rim=0.62, cap=(206, 209, 215), lugs=10)
    m.rod("trim", (-12.6, 8, -34), (12.6, 8, -34), 1.0, M.iron, "axle")
    dual_axle(m, 24, ("wheel_rl", "wheel_rr"), 8, 8, x=13.9, width=8.0, metal=(222, 225, 231), cap=(206, 209, 215), gmat=M.chrome)
    dual_axle(m, 40, ("wheel_rl2", "wheel_rr2"), 8, 8, x=13.9, width=8.0, metal=(222, 225, 231), cap=(206, 209, 215), gmat=M.chrome)
    mudflaps(m, 50.0, 9.8, 17.8, 1.8, 13.4)
    m.box("trim", -9.4, 12.2, 16.6, 9.4, 13.2, 21.6, M.tread_plate(), name="deck_plate", split=20)
    # the fifth wheel: a greased plate, notched at the back, on its slide
    for s in (-1, 1):
        m.box("trim", s * 8.4 - 1.2, 12.0, 26.0, s * 8.4 + 1.2, 13.4, 38.0, M.iron, name="fifth_wheel_slide")
        m.panel("trim", [(s * 9.0, 12.8, 28.0), (s * 9.0, 12.8, 36.0), (s * 8.0, 16.6, 34.0), (s * 8.0, 16.6, 30.0)], STEEL, out=(s, 0, 0), name="fifth_wheel_mount")
        a, d = sorted((s * 1.6, s * 9.4))
        m.box("trim", a, 16.4, 32.0, d, 17.9, 38.4, M.flat((58, 60, 65), 0.12), name="fifth_wheel_jaw")
        m.box("trim", a, 15.4, 38.2, d, 17.0, 40.6, M.flat((58, 60, 65), 0.12), rot=(18, 0, 0), name="fifth_wheel_ramp")
    m.box("trim", -9.4, 16.4, 27.0, 9.4, 17.9, 32.0, M.flat((58, 60, 65), 0.12), name="fifth_wheel")
    m.box("trim", -6.6, 16.4, 24.4, 6.6, 17.9, 27.0, M.flat((58, 60, 65), 0.12), name="fifth_wheel")
    m.box("trim", -1.5, 16.6, 32.0, 1.5, 17.0, 34.0, M.chrome, name="fifth_wheel_lock")
    m.rod("trim", (-9.4, 15.6, 33.0), (-14.6, 15.6, 33.6), 0.3, M.chrome, "fifth_wheel_handle")
    # air lines, coiled at the back of the cab
    for x, cc in ((-2.4, (40, 90, 200)), (0.0, (206, 34, 34)), (2.4, (30, 140, 70))):
        m.box("trim", x - 0.8, 16.0, 15.0, x + 0.8, 17.6, 16.6, M.chrome, name="air_coupling")
        pts = [(x, 16.8, 16.6), (x * 0.95, 17.2, 18.4), (x * 0.85, 15.8, 20.6), (x * 0.7, 13.4, 21.2)]
        for a, d in zip(pts, pts[1:]):
            m.rod("trim", a, d, 0.35, M.on(M.flat(cc, 0.04), M.slats(cc, tuple(int(v * 0.6) for v in cc), 0.5, 0.25)), "air_line")
    # tail
    m.box("trim", -13.0, 7.6, 48.6, 13.0, 12.6, 49.8, DARK, name="rear_bar", split=13)
    for s in (-1, 1):
        for k, mt in enumerate((M.red, M.reverse, M.red)):
            x = s * (6.4 + k * 2.6)
            m.ring("trim", (x, 10.1, 49.9), 1.0, 1.25, 0.2, 10, M.chrome, 2, "taillight_ring", "tlring")
            m.box("lights", x - 0.95, 9.15, 49.6, x + 0.95, 11.05, 50.05, mt, name="taillight" if k != 1 else "reverse_lamp")
        q = (s * 12.6 - 0.7, 9.0, 49.5, s * 12.6 + 0.7, 11.2, 50.1)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
    # ---- inside
    interior(m, (-21.0, -0.6), 15.8, (-21.0, 35.0), (-9, 31.4, -14.8), y=18.0, wheel_r=4.0, trim=M.wood())
    m.rod("trim", (0.4, 18.4, -14.0), (1.4, 27.6, -11.6), 0.3, M.chrome, "shifter")
    m.box("trim", 0.7, 27.4, -12.4, 2.2, 29.2, -10.9, M.black, name="shift_knob")
    for s in (-1, 1):
        P.seat(m, s * 9, 25, -12, 9.6, high=14.0, side=s, base=4.0, mat=M.leather((92, 48, 38)), insert=M.leather((112, 62, 48), seam=1.5))
        m.box("trim", s * 9 - 2.6, 18.0, -14.4, s * 9 + 2.6, 21.4, -9.6, M.flat((46, 47, 51), 0.06), name="seat_pedestal")
        m.box("trim", s * 8 - 4.0, 45.0, -19.6, s * 8 + 4.0, 45.4, -16.4, HEADLINER, rot=(12, 0, 0), name="sun_visor")
        a, d = sorted((s * 9.4, s * 15.6))
        m.box("trim", a, 18.0, -0.4, d, 47.0, 0.4, M.on(M.slats((62, 66, 84), (46, 49, 64), 1.5, 0.75, vertical=True)), name="bunk_curtain")
    door_card(m, 16.0, -18.6, -4.2, 18.4, 34.0)
    m.box("trim", -15.8, 18.0, 4.0, 15.8, 25.0, 14.5, M.flat((66, 67, 73), 0.06), name="bunk_base", split=16)
    m.box("trim", -15.6, 25.0, 4.0, 15.6, 28.0, 14.5, M.cloth((70, 92, 140), (92, 116, 166), 2.0), name="bunk", split=16)
    m.box("trim", 9.4, 28.0, 5.0, 15.4, 30.0, 14.4, M.cloth((226, 226, 222)), name="pillow")
    m.box("trim", -15.8, 18.0, 14.5, 15.8, 47.0, 15.0, M.leather((92, 88, 84), seam=4.0), name="sleeper_lining", split=16)
    m.door = (17.15, 23.0, -11.4, 5.5)
    return m


# ---------------------------------------------------------------------------------------------------- city bus

def led(text, size=1.0, color=(255, 176, 32), c0=0.0, y0=0.0):
    """A dot-matrix sign: lit dots on black."""
    lab = M.label(text, color, None, size=size, bold=False)

    def f(F, rgba):
        rgba[..., :3] = (16, 16, 18)
        rgba[..., 3] = 255
        lab(F, rgba)
    return f


def city_bus():
    m = Model("city_bus", "City Bus", [eye(-10, 18, -49), eye(-8, 18, -30), eye(8, 18, -30), eye(-8, 18, 2), eye(8, 18, 18), eye(0, 18, 44)])
    W = 16.0
    side = lambda z, d=0.0: (z, [(W - 0.8 - d, 4.8), (W - d, 6.6), (W - d, 13.0), (W - d, 18.8), (W - 0.1 - d, 20.2)])
    b = Body(m, [side(-62.0, 1.5), side(-60.8, 0.5), side(-58.6), side(60.4), side(62.0, 0.6)], [(7, -40, 8.7), (7, 36, 8.7)])
    doors = ((-56.0, -45.2), (23.8, 32.4))
    plain = b.cut
    b.cut = lambda F: plain(F) & ~((F.x > 0) & np.any([(F.z > z0) & (F.z < z1) for z0, z1 in doors], axis=0) & (F.y > 5.8))
    b.skin()
    b.cap(-62.0)
    b.cap(62.0, out=(0, 0, 1))
    c = Cabin(m, (-61.6, 20.0), (-60.0, 45.4), (61.2, 45.4), (62.0, 20.0), 15.9, 15.5, 20.0, 45.8, 52.0)
    panes = [(-56.0, -45.2), (-44.0, -31.6), (-30.4, -16.0), (-14.8, -0.4), (0.8, 15.2), (16.4, 23.0), (23.8, 32.4), (33.6, 45.6), (46.8, 58.6)]
    holes = [[(a, 21.2), (a, 44.6), (d, 44.6), (d, 21.2)] for a, d in panes]
    holes.append([(-59.8, 21.2), (-58.8, 44.6), (-57.2, 44.6), (-57.2, 21.2)])
    band = M.coat((26, 27, 31), 1.0)
    c.frames(holes, mat=band)
    for h in holes:
        door = any(abs(h[0][0] - z0) < 0.1 for z0, _ in doors)
        c.side(h, "trim", M.glass((98, 122, 140), 70), out=-0.2, name="window", sides=(-1,) if door else (-1, 1))
    # opening top lights
    for a, d in panes[1:6] + panes[7:]:
        c.rails([(a, 38.6), (d, 38.6)], M.black, 0.22, out=0.0, name="window_bar")
    c.screens(rear=False, pillar=1.0)
    # ---- the roof
    top = lambda z, dx=0.0, dy=0.0: (z, [(15.6 - dx, 45.2), (15.5 - dx, 49.0 - dy), (14.4 - dx, 51.2 - dy), (12.0 - dx, 52.0 - dy), (0, 52.4 - dy)])
    rb = Body(m, [top(-60.4, 0.8, 0.8), top(-58.8), top(60.0), top(61.4, 0.6, 0.6)])
    rb.skin(step=15.0)
    rb.cap(-60.4)
    rb.cap(61.4, out=(0, 0, 1))
    m.panel("trim", [(-15.3, 49.4, -59.4), (15.3, 49.4, -59.4), (15.3, 49.4, 60.4), (-15.3, 49.4, 60.4)], M.flat((214, 214, 210), 0.03, edged=False), out=(0, -1, 0), name="headliner")
    for s in (-1, 1):
        m.panel("trim", [(s * 15.2, 45.4, -59.4), (s * 15.2, 49.6, -59.4), (s * 15.2, 49.6, 60.4), (s * 15.2, 45.4, 60.4)], M.flat((206, 206, 202), 0.03, edged=False), out=(-s, 0, 0), name="cornice")
        # adverts along the cornice
        for i, cc in enumerate(((214, 60, 50), (40, 120, 200), (240, 186, 40), (60, 160, 90), (150, 70, 170))):
            z = -36.0 + i * 18.0
            m.box("trim", s * 15.0 - 0.12, 45.6, z - 5.6, s * 15.0 + 0.12, 48.8, z + 5.6, M.flat(cc, 0.03), name="advert")
            m.box("trim", s * 14.9 - 0.1, 46.4, z - 4.6, s * 14.9 + 0.1, 47.0, z + 1.6, M.flat((244, 244, 240), 0.02), name="advert_text")
        m.box("lights", s * 8.6 - 0.9, 48.9, -52.0, s * 8.6 + 0.9, 49.45, 54.0, M.lens((250, 250, 244), rim=False), name="ceiling_light", split=27)
    # destination signs: front, kerb side and back
    m.box("trim", -13.4, 45.4, -61.6, 13.4, 51.2, -59.6, M.black, name="sign_box", split=14)
    m.box("lights", -12.6, 46.0, -61.75, 12.6, 50.6, -61.2, {"*": M.black, "north": led("12 CITY", 0.62)}, name="destination_sign")
    m.box("lights", 15.55, 46.0, -43.6, 15.75, 49.6, -32.0, {"*": M.black, "east": led("12", 0.5)}, name="side_sign")
    m.box("lights", 6.4, 40.8, 61.4, 11.4, 44.4, 61.9, {"*": M.black, "south": led("12", 0.5)}, name="rear_sign")
    # ---- stripes along the skirt
    BLUE, SKY = (24, 72, 168), (90, 170, 230)
    stripe = M.Sheet("zy", -62, 4, 62, 21, facing=0.4)
    stripe.poly([(-62, 15.6), (62, 15.6), (62, 18.6), (-62, 18.6)], BLUE)
    stripe.poly([(-62, 14.4), (62, 14.4), (62, 15.0), (-62, 15.0)], SKY)
    stripe.poly([(44, 4), (62, 4), (62, 20.4), (52, 20.4)], BLUE)
    stripe.poly([(40.6, 4), (42.8, 4), (50.6, 20.4), (48.6, 20.4)], SKY)
    b.patch("trim", -58.6, 60.4, 5.2, 20.0, M.decal(stripe), 0.1, cut=b.cut, step=13, name="stripe")
    side_seams(m, [], faint=[[(z, 5), (z, 20)] for z in (-30, -16, -1, 14, 46)] + [[(-28, 7.4), (-18, 7.4), (-18, 13.4), (-28, 13.4), (-28, 7.4)], [(2, 7.4), (12, 7.4), (12, 13.4), (2, 13.4), (2, 7.4)]])
    # ---- nose
    m.box("trim", -10.0, 13.6, -62.5, 10.0, 18.6, -61.8, {"*": M.black, "north": M.on(M.flat((24, 25, 28), 0.03))}, name="front_panel")
    m.box("trim", -2.6, 14.8, -62.75, 2.6, 17.4, -62.3, M.on(M.chrome, M.label("R", (24, 72, 168), None)), name="badge")
    m.pair("trim", 3.4, 15.8, -62.7, 9.4, 16.4, -62.3, M.chrome, name="front_trim")
    for s in (-1, 1):
        a, d = sorted((s * 9.4, s * 14.6))
        m.box("trim", a - 0.2, 8.6, -62.5, d + 0.2, 13.4, -61.4, M.black, name="headlight_bezel")
        for k in (0, 1):
            x = a + 1.35 + k * 2.5
            m.panel("lights", [(x - 1.2, 9.0, -62.6), (x + 1.2, 9.0, -62.6), (x + 1.2, 11.4, -62.6), (x - 1.2, 11.4, -62.6)], round_lens(x, 10.2, 1.2), out=(0, 0, -1), name="headlight")
        q = (a + 0.2, 11.8, -62.75, d - 0.2, 13.0, -61.8)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("trim", s * 14.8 - 1.4, 3.8, -62.6, s * 14.8 + 1.4, 8.0, -60.0, M.plastic, rot=(0, -s * 24, 0), name="front_bumper")
        m.box("lights", s * 11.6 - 1.4, 5.0, -63.6, s * 11.6 + 1.4, 6.6, -63.1, M.warm, name="fog_lamp")
        # mirrors on long arms, hung ahead of the screen
        pts = [(s * 13.6, 48.6, -61.0), (s * 15.4, 48.8, -64.4), (s * 17.0, 46.6, -64.8)]
        for p, q2 in zip(pts, pts[1:]):
            m.rod("trim", p, q2, 0.4, M.black, "mirror_arm")
        m.box("trim", s * 17.2 - 1.3, 37.4, -65.4, s * 17.2 + 1.3, 46.8, -63.8, M.black, name="mirror")
        m.box("trim", s * 17.2 - 1.05, 40.6, -63.85, s * 17.2 + 1.05, 46.4, -63.65, {"*": M.black, "south": P.looking}, name="mirror_glass")
        m.box("trim", s * 17.2 - 1.05, 37.8, -63.85, s * 17.2 + 1.05, 40.2, -63.65, {"*": M.black, "south": P.looking}, name="mirror_glass")
        m.box("lights", s * 12.6 - 0.9, 51.5, -60.2, s * 12.6 + 0.9, 52.5, -58.8, M.amber_plain, name="roof_marker")
        for z in (-20.0, 4.0, 48.0):
            m.box("lights", s * W - 0.2, 12.2, z - 0.9, s * W + 0.3, 13.2, z + 0.9, M.amber_plain, name="side_marker")
    m.box("trim", -13.6, 3.8, -63.4, 13.6, 8.0, -61.4, M.plastic, name="front_bumper", split=14)
    P.plate(m, 0, 11.0, -62.7, h=2.8)
    # ---- the kerb-side doors: two folding leaves each, glass nearly to the step
    for z0, z1 in doors:
        mid = (z0 + z1) / 2
        for a, d in ((z0 + 0.2, mid - 0.1), (mid + 0.1, z1 - 0.2)):
            x = 15.75
            m.panel("trim", [(x - 0.1, 7.4, a), (x - 0.1, 44.4, a), (x - 0.1, 44.4, d), (x - 0.1, 7.4, d)], M.glass((98, 122, 140), 70, seal=0.3), out=(1, 0, 0), name="door_glass")
            for zz in (a, d - 0.8):
                m.box("trim", x - 0.4, 6.2, zz, x + 0.4, 45.2, zz + 0.8, M.black, name="door_frame", split=20)
            for y0, y1 in ((6.2, 7.6), (24.6, 25.6), (43.8, 45.2)):
                m.box("trim", x - 0.4, y0, a, x + 0.4, y1, d, M.black, name="door_frame")
            m.rod("trim", (x - 0.8, 15.0, (a + d) / 2), (x - 0.8, 24.6, (a + d) / 2), 0.25, YELLOW, "door_handle")
        m.box("trim", 11.0, 5.4, z0, 15.9, 6.4, z1, {"*": M.iron, "up": M.tread_plate((110, 112, 118))}, name="door_step")
        m.box("trim", 15.4, 6.0, z0 + 0.4, 16.1, 6.6, z1 - 0.4, YELLOW, name="door_step_edge")
        m.box("trim", 15.2, 45.0, z0, 16.0, 46.4, z1, M.black, name="door_header")
        m.box("lights", 15.9, 45.2, mid - 1.6, 16.15, 46.2, mid + 1.6, M.glow_amber, name="door_lamp")
    # ---- tail
    m.panel("trim", [(-13.0, 27.0, 62.0), (13.0, 27.0, 62.0), (12.8, 44.0, 61.4), (-12.8, 44.0, 61.4)], M.glass((40, 46, 56), 160, seal=1.0), out=(0, 0, 1), name="rear_window", grow=0.0)
    c.across((62.0, 20.0), (61.2, 45.4), "body", M.paint, cut=lambda F: (np.abs(F.x) > 12.4) | (F.y < 27.6) | (F.y > 43.4), name="rear_wall", out=-0.1)
    m.box("trim", -11.0, 9.6, 61.8, 11.0, 22.4, 62.7, {"*": M.black, "south": M.slats((58, 60, 66), (12, 12, 14), 1.6, 0.8)}, name="engine_grille", split=12)
    m.pair("trim", 10.8, 9.2, 61.8, 11.6, 22.8, 62.9, M.black, name="engine_grille_frame")
    m.box("trim", -3.0, 23.0, 62.0, 3.0, 24.4, 62.5, M.black, name="engine_latch")
    P.plate(m, 1, 25.6, 62.8, h=2.6, x=0)
    m.box("trim", -13.6, 3.8, 61.6, 13.6, 8.2, 63.4, M.plastic, name="rear_bumper", split=14)
    m.box("trim", -11.0, 5.2, 63.3, 11.0, 6.4, 63.6, M.reflector(), name="bumper_tape")
    for s in (-1, 1):
        m.box("trim", s * 14.6 - 1.4, 3.8, 60.4, s * 14.6 + 1.4, 8.2, 62.8, M.plastic, rot=(0, s * 24, 0), name="rear_bumper")
        a, d = sorted((s * 12.4, s * 15.0))
        m.box("trim", a - 0.2, 9.2, 61.6, d + 0.2, 25.0, 62.6, M.black, name="taillight_bezel")
        for y0, y1, mt, name in ((20.6, 24.6, M.red, "taillight"), (12.8, 16.2, M.reverse, "reverse_lamp"), (9.6, 12.4, M.red, "taillight")):
            m.box("lights", a, y0, 62.0, d, y1, 62.95, mt, name=name)
        q = (a, 16.6, 62.0, d, 20.2, 62.95)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("lights", s * 12.0 - 1.2, 49.6, 61.0, s * 12.0 + 1.2, 50.8, 61.8, M.red, name="high_brake_lamp")
    # ---- on the roof
    m.box("trim", -11.4, 51.8, -13.0, 11.4, 55.0, 13.0, M.flat((228, 230, 233), 0.04), name="air_conditioner", split=13)
    m.box("trim", -10.4, 55.0, -12.0, 10.4, 55.6, 12.0, M.flat((214, 216, 220), 0.04), name="air_conditioner_top", split=13)
    for s in (-1, 1):
        m.panel("trim", [(s * 5.4 - 4.2, 55.7, -4.6), (s * 5.4 + 4.2, 55.7, -4.6), (s * 5.4 + 4.2, 55.7, 4.6), (s * 5.4 - 4.2, 55.7, 4.6)], fan(s * 5.4, 0.0, 4.0), out=(0, 1, 0), name="fan")
        m.box("trim", s * 11.45 - 0.15, 52.4, -11.0, s * 11.45 + 0.15, 54.4, 11.0, M.slats((150, 153, 158), (30, 31, 34), 0.8, 0.4), name="air_conditioner_vent", split=11)
    m.box("trim", -10.0, 51.8, 36.0, 10.0, 54.0, 56.0, M.flat((228, 230, 233), 0.04), name="roof_pod", split=11)
    m.box("trim", -8.8, 54.0, 37.0, 8.8, 54.5, 55.0, M.flat((214, 216, 220), 0.04), name="roof_pod_top", split=11)
    for z in (-38.0, 24.0):
        m.box("trim", -5.4, 52.0, z - 4.4, 5.4, 52.9, z + 4.4, M.black, name="roof_hatch")
        m.box("trim", -4.6, 52.8, z - 3.6, 4.6, 53.3, z + 3.6, M.glass((52, 60, 72), 190), name="roof_hatch_glass")
    # ---- wheels
    P.well(m, 9.8, 15.8, 7, -40, 8.8)
    P.well(m, 9.8, 15.8, 7, 36, 8.8)
    for a, z in (("f", -40), ("r", 36)):
        P.flare(m, 15.95, 7, z, 8.7, 0.6, 0.35, 12, 180, M.black, bone="trim")
        for n, s in (("l", -1), ("r", 1)):
            P.wheel(m, "wheel_%s%s" % (a, n), s * 13.2, 7, z, 7, 4.8, "steel", (206, 209, 215), rim=0.62, cap=(150, 154, 162), lugs=8)
        m.rod("trim", (-11.0, 7, z), (11.0, 7, z), 1.0, M.iron, "axle")
    m.box("trim", -14.6, 4.6, -30.6, 14.6, 5.6, 26.6, DARK, name="underside", split=20)
    m.box("trim", -14.6, 4.6, 45.4, 14.6, 5.6, 61.0, DARK, name="underside", split=20)
    m.box("trim", -14.6, 4.6, -60.6, 14.6, 5.6, -49.4, DARK, name="underside", split=20)
    # ---- inside
    speck = M.flat((92, 96, 104), 0.14, edged=False)
    m.box("trim", -15.2, 7.4, -60.0, 15.2, 8.2, 61.0, {"*": M.black, "up": speck}, name="floor", split=20)
    for s in (-1, 1):
        m.box("trim", s * 13.0 - 2.4, 8.2, -48.6, s * 13.0 + 2.4, 16.4, -31.4, M.flat((104, 107, 114), 0.05), name="wheel_box")
        m.box("trim", s * 13.0 - 2.4, 8.2, 27.4 if s < 0 else 32.8, s * 13.0 + 2.4, 16.4, 44.6, M.flat((104, 107, 114), 0.05), name="wheel_box")
        m.panel("trim", [(s * 15.3, 8.0, -57.0), (s * 15.3, 21.0, -57.0), (s * 15.3, 21.0, 60.0), (s * 15.3, 8.0, 60.0)], M.flat((176, 178, 182), 0.04, edged=False), out=(-s, 0, 0), name="wall_lining",
                cut=lambda F, s=s: ~((s > 0) & np.any([(F.z > z0) & (F.z < z1) for z0, z1 in doors], axis=0)))
    # the driver's place
    tone = M.flat((50, 51, 56), 0.05)
    m.box("trim", -14.8, 8.0, -60.6, 6.0, 21.0, -58.6, tone, name="dash_front", split=11)
    m.box("trim", -14.8, 19.2, -59.6, 6.0, 21.6, -55.4, {"*": tone, "south": M.leather((62, 63, 69))}, name="dash", split=11)
    m.box("trim", -13.4, 21.4, -57.6, -6.6, 23.0, -55.0, tone, name="binnacle")
    m.box("lights", -13.0, 19.6, -55.5, -7.0, 22.6, -54.8, {"*": M.black, "south": P.gauges("round")}, name="gauges")
    m.box("lights", -5.4, 19.8, -55.5, -1.2, 22.0, -55.2, {"*": M.black, "south": P.screen()}, name="route_screen")
    P.steering(m, -10, 20.6, -51.6, 4.0, tilt=48.0, column=4.4)
    m.box("trim", -13.0, 8.2, -51.6, -7.0, 14.4, -45.6, tone, name="driver_pedestal")
    P.seat(m, -10, 18, -49, 8.4, high=14.0, side=-1, base=3.6, mat=M.cloth((58, 66, 92), (70, 80, 110)))
    m.box("trim", -15.0, 8.2, -43.4, -4.6, 24.0, -42.6, tone, name="driver_screen")
    m.panel("trim", [(-15.0, 24.0, -43.0), (-4.6, 24.0, -43.0), (-4.6, 44.0, -43.0), (-15.0, 44.0, -43.0)], M.glass((150, 176, 190), 60), out=(0, 0, 1), name="driver_screen_glass")
    m.box("trim", 1.0, 8.2, -58.0, 4.6, 21.8, -54.6, M.flat((186, 190, 196), 0.05), name="fare_box")
    m.box("trim", 1.4, 21.8, -57.6, 4.2, 23.0, -55.0, M.black, name="fare_box_top")
    m.box("lights", 1.8, 20.0, -54.7, 3.8, 21.2, -54.45, M.flat((60, 220, 130), 0.02), name="fare_box_light")
    # seats in two rows, poles, rails and a stop button by each
    blue = M.cloth((44, 78, 160), (72, 112, 196), 1.0)
    shell = M.flat((60, 62, 68), 0.05)
    for z in (-30, -14, 2, 18):
        for s in (-1, 1):
            for x in (s * 5.4, s * 11.2):
                m.box("trim", x - 2.7, 15.2, z - 4.4, x + 2.7, 16.0, z + 2.2, shell, name="seat_shell")
                m.box("trim", x - 2.5, 16.0, z - 4.2, x + 2.5, 18.0, z + 1.6, blue, name="bus_seat")
                with m.placed((-10, 0, 0), (x, 17, z + 1.8)):
                    m.box("trim", x - 2.5, 17.4, z + 1.0, x + 2.5, 30.4, z + 2.2, blue, name="bus_seat_back")
                    m.box("trim", x - 2.7, 16.0, z + 2.1, x + 2.7, 31.0, z + 2.8, shell, name="seat_shell")
                    m.rod("trim", (x - 2.4, 31.6, z + 2.3), (x + 2.4, 31.6, z + 2.3), 0.32, YELLOW, "seat_grip")
            m.box("trim", s * 8.3 - 1.0, 8.2, z - 1.8, s * 8.3 + 1.0, 15.3, z + 0.6, M.alu, name="seat_leg")
            m.rod("trim", (s * 2.4, 8.2, z + 5.4), (s * 2.4, 49.4, z + 5.4), 0.4, YELLOW, "pole")
            m.box("trim", s * 2.4 - 0.6, 27.0, z + 4.7, s * 2.4 + 0.6, 29.2, z + 5.4, M.on(M.flat((206, 34, 34), 0.02)), name="stop_button")
    for s in (-1, 1):
        m.rod("trim", (s * 2.4, 46.4, -38.0), (s * 2.4, 46.4, 38.0), 0.35, YELLOW, "ceiling_rail")
        for i in range(8):
            z = -34.0 + i * 9.4
            m.box("trim", s * 2.4 - 0.2, 43.4, z - 0.3, s * 2.4 + 0.2, 46.4, z + 0.3, M.black, name="strap")
            m.box("trim", s * 2.4 - 0.3, 41.2, z - 1.0, s * 2.4 + 0.3, 43.4, z + 1.0, M.black, name="strap_handle")
    # the back bench over the engine
    m.box("trim", -15.0, 8.2, 41.0, 15.0, 15.4, 60.6, M.flat((104, 107, 114), 0.05), name="engine_box", split=15)
    for i in range(5):
        x = -11.2 + i * 5.6
        m.box("trim", x - 2.6, 15.4, 39.8, x + 2.6, 18.0, 45.8, blue, name="bus_seat")
        with m.placed((-10, 0, 0), (x, 17, 46.0)):
            m.box("trim", x - 2.6, 17.4, 45.2, x + 2.6, 31.0, 46.8, blue, name="bus_seat_back")
            m.box("trim", x - 2.7, 16.0, 46.6, x + 2.7, 31.4, 47.2, shell, name="seat_shell")
    m.box("trim", -15.0, 15.4, 48.0, 15.0, 27.0, 60.6, M.flat((92, 95, 102), 0.05), name="parcel_shelf", split=15)
    m.door = (16.05, 9.8, -20.0, 3.8)
    return m


def fan(x, z, r):
    def f(F, rgba):
        d, t = np.hypot(F.x - x, F.z - z), np.arctan2(F.z - z, F.x - x)
        rgba[..., :3] = (214, 216, 220)
        rgba[..., 3] = 255
        rgba[d < r, :3] = (26, 27, 30)
        blade = np.mod(t * 7 / (2 * np.pi) + d * 0.08, 1.0) < 0.6
        rgba[(d < r - 0.4) & blade, :3] = (92, 95, 101)
        rgba[(np.mod(d, 1.0) < 0.25) & (d < r), :3] = (168, 171, 177)
        rgba[d < 0.9, :3] = (150, 153, 158)
    return f


# ---------------------------------------------------------------------------------------------------- fire truck

def dial(x, y, r, z=None):
    """A pressure gauge's face, in the x or z direction."""
    def f(F, rgba):
        a = (F.z - x)
        d, t = np.hypot(a, F.y - y), np.arctan2(F.y - y, a)
        rgba[..., :3] = (206, 209, 215)
        rgba[d < r, :3] = (246, 246, 242)
        rgba[(d < r) & (d > r - 0.45) & (np.mod(t, 0.52) < 0.2), :3] = (40, 40, 44)
        rgba[(d < r * 0.8) & (np.abs(np.mod(t - 2.2 + np.pi, 2 * np.pi) - np.pi) < 0.28), :3] = (206, 34, 34)
        rgba[d < 0.35, :3] = (30, 30, 34)
        rgba[d > r, 3] = 0
    return f


def fire_truck():
    m = Model("fire_truck", "Fire Truck", [eye(-8, 26, -40), eye(8, 26, -40), eye(-7, 26, -24), eye(7, 26, -24)])
    W = 18.0
    WHITE, GOLD, RED = (242, 243, 245), (236, 190, 60), (200, 30, 34)
    # ---- a flat-faced crew cab
    k = lambda z, d=0.0: (z, [(W - 0.9 - d, 9.4), (W - d, 11.2), (W - d, 20.0), (W - d, 28.4), (W - 0.4 - d, 30.4)])
    b = Body(m, [k(-60.6, 2.6), k(-59.2, 0.7), k(-56.6), k(-16.0)], [(7, -40, 8.8)])
    b.skin()
    b.cap(-60.6)
    b.cap(-16.0, out=(0, 0, 1))
    c = Cabin(m, (-60.2, 30.2), (-58.4, 48.2), (-16.6, 48.2), (-16.0, 30.2), 17.6, 17.0, 30.2, 48.6, 53.4)
    w1 = [(-56.8, 31.8), (-56.0, 47.0), (-43.0, 47.0), (-43.0, 31.8)]
    w2 = [(-38.6, 31.8), (-38.6, 47.0), (-20.4, 47.0), (-20.4, 31.8)]
    c.frames([w1, w2])
    c.windows([w1, w2])
    c.screens(rear=False)
    c.top(ends=2.6, edge=2.4)
    c.across((-16.0, 30.2), (-16.6, 48.2), "body", M.paint, name="cab_back")
    m.box("trim", -0.45, 30.6, -60.5, 0.45, 48.0, -59.9, M.black, rot=(-5.7, 0, 0), pivot=(0, 30.2, -60.2), name="windshield_divider")
    m.box("trim", -16.6, 9.2, -59.8, 16.6, 10.2, -49.2, DARK, name="cab_underside", split=17)
    m.box("trim", -16.6, 9.2, -31.0, 16.6, 10.2, -16.4, DARK, name="cab_underside", split=17)
    side_seams(m, [[(-57.6, 31), (-57.6, 17.4), (-49.4, 17.4)], [(-41.4, 31), (-41.4, 17.4), (-30.6, 17.4)], [(-39.8, 31), (-39.8, 17.4)], [(-19.0, 31), (-19.0, 12.0), (-31.0, 12.0)]], faint=[])
    # ---- signwriting: a reflective band that kicks up at the back of the cab, with gold lines
    band = M.Sheet("zy", -62, 8, 60, 46, facing=0.4)
    band.poly([(-62, 24.2), (-26, 24.2), (-18, 36.8), (60, 36.8), (60, 43.0), (-22.4, 43.0), (-30.4, 28.4), (-62, 28.4)], WHITE)
    band.line([(-62, 23.4), (-25.6, 23.4), (-17.6, 36.0), (60, 36.0)], GOLD, 0.6)
    band.line([(-62, 29.2), (-30.8, 29.2), (-22.9, 43.8), (60, 43.8)], GOLD, 0.6)
    words = M.Sheet("zy", -62, 8, 60, 46)
    words.read, words.about = True, 26.0
    words.text(26.0, 39.9, "FIRE RESCUE", RED, 0.62, bold=True)
    b.patch("trim", -56.6, -16.2, 22.6, 28.4, M.decal(band), 0.1, step=14, name="band")
    c.side([(-20.0, 30.6), (-16.3, 30.6), (-16.6, 43.9), (-20.0, 43.9)], "trim", M.decal(band), out=0.1, name="band")
    shield = M.Sheet("zy", -62, 8, 60, 31)
    z0, y0, r0 = -25.4, 17.0, 4.6  # a Maltese cross on the door
    for t in range(4):
        a = np.pi / 2 * t
        u, v = np.array((np.cos(a), np.sin(a))), np.array((-np.sin(a), np.cos(a)))
        pt = lambda p, q: (z0 + u[0] * p + v[0] * q, y0 + u[1] * p + v[1] * q)
        shield.poly([pt(0, -0.9), pt(r0, -r0 * 0.62), pt(r0 * 0.9, 0), pt(r0, r0 * 0.62), pt(0, 0.9)], GOLD)
    shield.disc(z0, y0, 2.3, RED)
    shield.disc(z0, y0, 1.6, WHITE)
    for s in (-1, 1):
        m.panel("trim", [(s * 18.12, 12.0, -30.6), (s * 18.12, 22.2, -30.6), (s * 18.12, 22.2, -20.0), (s * 18.12, 12.0, -20.0)], M.decal(shield), out=(s, 0, 0), name="signwriting", ao=0.5)
    # ---- nose
    m.box("trim", -10.8, 12.8, -61.6, 10.8, 24.6, -60.2, M.chrome, name="grille_surround", split=11)
    m.box("trim", -9.8, 13.6, -61.95, 9.8, 23.8, -61.4, {"*": M.black, "north": M.slats((206, 210, 217), (16, 17, 19), 1.4, 0.7)}, name="grille", split=10)
    m.box("trim", -2.4, 17.0, -62.3, 2.4, 20.6, -61.8, M.on(M.gold, M.label("R", (180, 24, 28), None)), name="emblem")
    fd = M.Sheet("xy", -18, 24, 18, 31)
    fd.read, fd.about = True, 0.0
    fd.text(0, 27.0, "FIRE", GOLD, 0.5, bold=True)
    m.panel("trim", [(-10, 25.0, -60.75), (10, 25.0, -60.75), (10, 29.2, -60.75), (-10, 29.2, -60.75)], M.decal(fd), out=(0, 0, -1), name="signwriting", ao=0.5)
    for s in (-1, 1):
        a, d = sorted((s * 11.2, s * 15.8))
        m.box("trim", a, 13.0, -61.3, d, 24.4, -59.6, M.chrome, name="lamp_cluster")
        for kx in (0, 1):
            x = a + 1.2 + kx * 2.2
            m.panel("lights", [(x - 1.05, 13.6, -61.45), (x + 1.05, 13.6, -61.45), (x + 1.05, 15.7, -61.45), (x - 1.05, 15.7, -61.45)], round_lens(x, 14.65, 1.05), out=(0, 0, -1), name="headlight")
            m.panel("lights", [(x - 1.05, 16.0, -61.45), (x + 1.05, 16.0, -61.45), (x + 1.05, 18.1, -61.45), (x - 1.05, 18.1, -61.45)], round_lens(x, 17.05, 1.05), out=(0, 0, -1), name="headlight")
        q = (a + 0.2, 18.6, -61.6, d - 0.2, 20.6, -60.4)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("beacon_a" if s < 0 else "beacon_b", a + 0.2, 21.0, -61.65, d - 0.2, 23.9, -60.4, M.lens((236, 40, 40), ribs=1.0), name="front_flasher")
        m.box("trim", s * 17.4 - 1.6, 4.8, -64.0, s * 17.4 + 1.6, 11.8, -60.6, M.chrome, rot=(0, -s * 22, 0), name="front_bumper")
        P.tow_hook(m, s * 9.6, 4.8, -65.6, M.black)
        # corner rails, steps, a grab bar by each door
        m.rod("trim", (s * 18.5, 14.0, -57.4), (s * 18.5, 30.6, -57.4), 0.32, M.chrome, "grab_rail")
        m.rod("trim", (s * 18.5, 18.0, -40.6), (s * 18.5, 30.0, -40.6), 0.32, M.chrome, "grab_rail")
        for z0, z1 in ((-58.0, -50.0), (-30.4, -18.6)):
            a2, d2 = sorted((s * 14.8, s * 18.9))
            m.box("trim", a2, 6.6, z0, d2, 7.6, z1, {"*": ALU, "up": M.tread_plate()}, name="cab_step")
            m.box("trim", s * 15.0 - 0.3, 7.4, z0 + 0.4, s * 15.0 + 0.3, 10.0, z1 - 0.4, DARK, name="cab_step_back")
        m.box("beacon_a" if s < 0 else "beacon_b", s * 17.2 - 0.6, 49.2, -31.0, s * 17.2 + 0.6, 51.4, -26.4, M.lens((236, 40, 40), ribs=1.0), name="side_flasher")
        m.box("trim", s * 17.0 - 0.5, 48.8, -31.4, s * 17.0 + 0.5, 51.8, -26.0, M.chrome, name="side_flasher_bezel")
        m.box("lights", s * 17.3 - 0.4, 49.2, -48.6, s * 17.3 + 0.5, 51.4, -42.4, M.lens((250, 250, 244), ribs=1.0), name="scene_light")
        m.box("trim", s * 17.0 - 0.4, 48.8, -49.0, s * 17.0 + 0.4, 51.8, -42.0, M.chrome, name="scene_light_bezel")
        for z in (-44.8, -21.8):
            m.box("trim", s * 18.0 - 0.1, 21.4, z, s * 18.0 + 0.5, 22.8, z + 2.8, M.chrome, name="door_handle")
    m.box("trim", -16.2, 4.8, -65.6, 16.2, 11.8, -60.2, {"*": M.chrome, "up": M.tread_plate()}, name="front_bumper", split=17)
    m.box("trim", -16.0, 11.7, -65.0, 16.0, 12.3, -60.4, M.tread_plate(), name="bumper_deck", split=16)
    P.plate(m, 0, 8.4, -66.0, h=2.8)
    # the mechanical siren on one side of the plate, the loudspeaker on the other
    P.tube(m, "trim", (-9.6, 8.6, -67.4), (-9.6, 8.6, -65.4), 2.6, M.chrome, 12, "siren")
    P.tube(m, "trim", (-9.6, 8.6, -67.9), (-9.6, 8.6, -67.3), 2.0, M.on(M.chrome, M.slats((214, 218, 224), (20, 20, 22), 1.0, 0.5, vertical=True)), 12, "siren")
    P.tube(m, "trim", (-9.6, 8.6, -68.3), (-9.6, 8.6, -67.8), 0.8, M.chrome, 8, "siren_cap")
    m.box("trim", 7.0, 6.0, -65.9, 12.4, 11.0, -65.4, {"*": M.black, "north": M.mesh((16, 17, 19), (96, 99, 105), 0.75)}, name="loudspeaker")
    tall_mirror(m, 19.6, 32.0, -59.0, h=11.0, w=2.4, arm=3.0, mat=M.black)
    m.box("trim", -14.6, 29.2, -61.0, 14.6, 30.3, -60.0, {"*": M.black, "north": M.on(M.black, M.slats((40, 41, 45), (12, 12, 14), 1.0, 0.5, vertical=True))}, name="cowl", split=15)
    # ---- light bar and air horns
    m.box("trim", -16.0, 53.4, -56.6, 16.0, 54.4, -49.4, M.black, name="light_bar_base", split=16)
    red, clear = M.lens((236, 40, 40), ribs=1.0), M.lens((244, 246, 250), ribs=1.0)
    for i, mt in enumerate((red, red, clear, red)):
        x = 0.4 + i * 3.85
        for s in (-1, 1):
            a, d = sorted((s * x, s * (x + 3.6)))
            m.box("beacon_a" if s < 0 else "beacon_b", a, 54.4, -56.0, d, 57.0, -50.0, mt, name="beacon")
    m.box("trim", -15.8, 57.0, -55.6, 15.8, 57.4, -50.4, M.flat((52, 54, 60), 0.03), name="light_bar_top", split=16)
    for s in (-1, 1):
        P.tube(m, "trim", (s * 6.0, 54.8, -46.0), (s * 6.0, 54.8, -38.0), 0.5, M.chrome, 8, "horn")
        P.tube(m, "trim", (s * 6.0, 54.8, -47.4), (s * 6.0, 54.8, -46.0), 1.1, M.chrome, 8, "horn_bell")
        m.box("trim", s * 6.0 - 0.4, 53.2, -42.4, s * 6.0 + 0.4, 54.6, -41.4, M.chrome, name="horn_foot")
        m.box("trim", s * 13.0 - 0.6, 53.2, -44.0, s * 13.0 + 0.6, 53.8, -20.0, M.chrome, name="roof_rail", split=24)
    m.box("trim", -7.0, 53.2, -33.0, 7.0, 55.4, -21.0, M.flat((228, 230, 233), 0.04), name="cab_air_conditioner")
    m.box("trim", -6.0, 53.8, -33.2, 6.0, 55.0, -32.8, M.slats((150, 153, 158), (30, 31, 34), 0.6, 0.3), name="cab_air_conditioner_vent")
    m.rod("trim", (15.0, 53.0, -18.6), (15.0, 66.0, -17.0), 0.18, M.black, "antenna")
    # ---- the pump panel: brushed steel, dials, levers, outlets and hose
    plate = M.brushed((190, 193, 199))
    m.box("trim", -17.0, 10.0, -15.8, 17.0, 43.6, -4.2, {"*": DARK, "up": M.tread_plate()}, name="pump_house", split=17)
    for s in (-1, 1):
        x = s * 17.3
        m.box("trim", x - 0.4, 10.4, -15.6, x + 0.4, 43.4, -4.4, plate, name="pump_panel", split=17)
        for i, (z, y, r) in enumerate(((-12.6, 32.4, 1.7), (-8.0, 32.4, 1.7), (-13.4, 28.2, 1.2), (-10.2, 28.2, 1.2), (-7.0, 28.2, 1.2))):
            m.panel("trim", [(s * 17.85, y - r, z - r), (s * 17.85, y + r, z - r), (s * 17.85, y + r, z + r), (s * 17.85, y - r, z + r)], dial(z, y, r), out=(s, 0, 0), name="gauge")
        for i, cc in enumerate(((206, 34, 34), (240, 186, 26), (40, 120, 210), (40, 150, 70), (240, 120, 30))):
            z = -14.2 + i * 2.1
            m.rod("trim", (s * 17.6, 25.0, z), (s * 18.8, 24.6, z), 0.22, M.chrome, "valve_rod")
            m.box("trim", s * 18.9 - 0.45, 24.0, z - 0.55, s * 18.9 + 0.45, 25.2, z + 0.55, M.flat(cc, 0.03), name="valve_handle")
        for z, y in ((-13.0, 20.4), (-7.6, 20.4)):
            P.tube(m, "trim", (s * 17.4, y, z), (s * 18.9, y - 0.0, z), 1.4, M.chrome, 10, "outlet")
            P.tube(m, "trim", (s * 18.9, y, z), (s * 19.4, y, z), 1.0, M.flat((206, 34, 34), 0.03), 8, "outlet_cap")
        P.tube(m, "trim", (s * 17.4, 14.6, -9.8), (s * 19.0, 14.6, -9.8), 2.9, M.chrome, 14, "intake")
        P.tube(m, "trim", (s * 19.0, 14.6, -9.8), (s * 19.5, 14.6, -9.8), 2.2, YELLOW, 12, "intake_cap")
        m.box("lights", s * 17.8 - 0.2, 34.8, -14.8, s * 17.8 + 0.3, 35.6, -5.2, M.lens((250, 250, 244)), name="panel_light")
    # crosslay hose folded over the top of the pump
    for i in range(5):
        cc = ((236, 200, 60), (206, 44, 40), (236, 200, 60), (206, 44, 40), (236, 200, 60))[i]
        m.box("trim", -16.8, 43.6, -14.8 + i * 2.0, 16.8, 45.4 + (i % 2) * 0.4, -13.1 + i * 2.0, M.on(M.cloth(cc), M.slats(cc, tuple(int(v * 0.72) for v in cc), 0.9, 0.45)), name="crosslay_hose", split=17)
        for s in (-1, 1):
            m.box("trim", s * 17.6 - 0.8, 38.6, -14.8 + i * 2.0, s * 17.6 + 0.8, 45.0, -13.1 + i * 2.0, M.on(M.cloth(cc), M.slats(cc, tuple(int(v * 0.72) for v in cc), 0.9, 0.45, vertical=True)), name="crosslay_hose")
    # ---- the body: roll-up shutters over the wheels
    bb = Body(m, [(z, [(17.4, 10.0), (W, 11.2), (W, 26.0), (W, 43.0), (17.2, 44.0)]) for z in (-4.0, 56.4)], [(7, 26, 8.8), (7, 41, 8.8)])
    bb.skin()
    bb.patch("trim", -3.8, 56.2, 35.9, 43.0, M.decal(band), 0.1, step=16, name="band")
    m.box("body", -17.4, 42.6, -4.0, 17.4, 44.0, 56.4, M.paint_edged, name="body_top", split=18)
    bb.cap(-4.0, out=(0, 0, -1))
    bb.cap(56.4, out=(0, 0, 1))
    shutter = M.slats((196, 199, 205), (142, 145, 152), 1.25, 0.95)
    for s in (-1, 1):
        for z0, z1, y0 in ((-2.6, 14.2, 13.0), (16.4, 32.4, 18.4), (34.4, 50.0, 18.4)):
            x = s * 18.05
            m.box("trim", x - 0.2, y0, z0, x + 0.2, 35.0, z1, shutter, name="shutter", split=17)
            for zz in (z0 - 0.5, z1 - 0.3):
                m.box("trim", x - 0.2, y0 - 0.4, zz, x + 0.45, 35.4, zz + 0.8, ALU, name="shutter_frame", split=24)
            m.box("trim", x - 0.2, 34.8, z0 - 0.5, x + 0.45, 35.8, z1 + 0.5, ALU, name="shutter_frame", split=18)
            m.box("trim", x - 0.2, y0 - 0.6, z0 - 0.5, x + 0.45, y0 + 0.4, z1 + 0.5, ALU, name="shutter_frame", split=18)
            m.box("trim", x + s * 0.45 - 0.25, y0 + 1.2, (z0 + z1) / 2 - 3.0, x + s * 0.45 + 0.25, y0 + 1.9, (z0 + z1) / 2 + 3.0, M.black, name="shutter_bar")
        for z0, z1 in ((-3.8, 24.8), (24.8, 55.8)):
            x = s * 18.14
            m.panel("trim", [(x, 36.9, z0), (x, 42.9, z0), (x, 42.9, z1), (x, 36.9, z1)], M.decal(words), out=(s, 0, 0), name="signwriting", ao=0.5)
        m.box("beacon_b" if s < 0 else "beacon_a", s * 18.0 - 0.3, 28.0, 51.6, s * 18.0 + 0.6, 33.0, 55.0, M.lens((236, 40, 40), ribs=1.0), name="side_flasher")
        m.box("trim", s * 18.0 - 0.3, 27.6, 51.2, s * 18.0 + 0.35, 33.4, 55.4, M.chrome, name="side_flasher_bezel")
        m.box("lights", s * 18.0 - 0.2, 14.4, 52.0, s * 18.0 + 0.4, 15.8, 54.6, M.glow_red, name="side_marker")
        m.box("trim", s * 18.0 - 0.1, 10.6, -3.6, s * 18.0 + 0.15, 11.8, 14.6, M.reflector(), name="reflective_tape", split=19)
        # running board, hose racks up top
        a, d = sorted((s * 14.6, s * 19.0))
        m.box("trim", a, 8.6, -15.6, d, 9.8, 15.4, {"*": ALU, "up": M.tread_plate()}, name="running_board", split=16)
        m.box("trim", s * 17.4 - 0.5, 44.0, -3.6, s * 17.4 + 0.5, 46.6, 56.0, M.tread_plate(), name="hose_bed_side", split=20)
    P.flare(m, 18.0, 7, 26, 8.8, 0.6, 0.4, 10, 165, M.chrome, bone="trim")
    P.flare(m, 18.0, 7, 41, 8.8, 0.6, 0.4, 10, 165, M.chrome, bone="trim")
    P.flare(m, 18.0, 7, -40, 8.8, 0.6, 0.4, 12, 180, M.chrome, bone="trim")
    for z in (-40, 26, 41):
        P.well(m, 8.8 if z > 0 else 11.6, 17.8, 7, z, 8.9)
    # hose folded in the bed, either side of the ladder
    for s in (-1, 1):
        for i in range(4):
            cc = ((206, 44, 40), (236, 200, 60), (206, 44, 40), (240, 240, 232))[i]
            x = s * (9.6 + i * 1.9)
            hose = M.on(M.cloth(cc), M.slats(cc, tuple(int(v * 0.72) for v in cc), 0.9, 0.45))
            m.box("trim", x - 0.85, 44.0, -2.6, x + 0.85, 46.0 + (i % 2) * 0.4, 52.4, hose, name="hose", split=20)
            P.tube(m, "trim", (x - 0.8, 45.0, 53.0), (x + 0.8, 45.0, 53.0), 1.4, hose, 8, "hose_end")
    m.box("trim", -7.0, 44.0, -2.0, 7.0, 44.4, 50.0, M.tread_plate(), name="body_deck", split=18)
    # ---- the tail: chevrons, a ladder, a tailboard
    chev = M.Sheet("xy", -18, 10, 18, 44)
    for i in range(-3, 9):
        y = 6.0 + i * 5.2
        for s in (-1, 1):
            chev.poly([(0, y + 13.0), (s * 18, y - 5.0), (s * 18, y - 2.4), (0, y + 15.6)], (244, 214, 40))
    m.panel("trim", [(-17.2, 12.0, 56.6), (17.2, 12.0, 56.6), (17.2, 36.0, 56.6), (-17.2, 36.0, 56.6)], chevrons(chev), out=(0, 0, 1), name="chevrons")
    m.box("trim", -17.6, 5.6, 56.0, 17.6, 8.0, 62.6, {"*": M.chrome, "up": M.tread_plate()}, name="tailboard", split=18)
    m.box("trim", -16.8, 6.0, 62.5, 16.8, 7.6, 62.8, M.reflector(), name="tailboard_tape", split=17)
    for s in (-1, 1):
        a, d = sorted((s * 12.6, s * 17.0))
        m.box("trim", a - 0.2, 12.2, 56.4, d + 0.2, 25.4, 57.3, M.black, name="taillight_bezel")
        m.box("lights", a, 19.0, 56.8, d, 25.0, 57.6, M.red, name="taillight")
        q = (a, 15.6, 56.8, d, 18.6, 57.6)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("lights", a, 12.6, 56.8, d, 15.2, 57.6, M.reverse, name="reverse_lamp")
        m.box("beacon_a" if s < 0 else "beacon_b", a, 37.4, 56.4, d, 42.2, 57.7, M.lens((236, 40, 40), ribs=1.0), name="rear_flasher")
        m.box("trim", a - 0.3, 37.0, 56.3, d + 0.3, 42.6, 57.0, M.chrome, name="rear_flasher_bezel")
        m.rod("trim", (s * 11.4, 12.0, 58.4), (s * 11.4, 30.0, 58.4), 0.4, M.chrome, "grab_rail")
        m.rod("trim", (s * 3.8, 9.0, 58.0), (s * 3.8, 48.6, 58.0), 0.4, M.alu, "rear_ladder")
        m.rod("trim", (s * 3.8, 48.6, 58.0), (s * 3.8, 48.6, 53.4), 0.4, M.alu, "rear_ladder")
    for i in range(9):
        m.rod("trim", (-3.8, 11.6 + i * 4.0, 58.0), (3.8, 11.6 + i * 4.0, 58.0), 0.35, M.alu, "rear_ladder_rung")
    P.plate(m, 1, 9.9, 57.4, x=0, h=2.6)
    for s in (-1, 1):
        m.box("trim", s * 13.4 - 4.0, 2.0, 50.6, s * 13.4 + 4.0, 10.2, 51.1, M.rubber, name="mudflap")
    # ---- chassis
    frame_rails(m, -60, 55, y=8.4, x=7.4, h=3.2)
    for n, s in (("wheel_fl", -1), ("wheel_fr", 1)):
        P.wheel(m, n, s * 14.9, 7, -40, 7, 5.0, "steel", (222, 225, 231), rim=0.62, cap=(206, 209, 215), lugs=10)
    m.rod("trim", (-12, 7, -40), (12, 7, -40), 0.9, M.iron, "axle")
    dual_axle(m, 26, ("wheel_rl", "wheel_rr"), guard=False, x=13.3, width=8.6, metal=(222, 225, 231), cap=(206, 209, 215))
    dual_axle(m, 41, ("wheel_rl2", "wheel_rr2"), guard=False, x=13.3, width=8.6, metal=(222, 225, 231), cap=(206, 209, 215))
    # ---- inside the cab
    interior(m, (-59.0, -17.0), 16.4, (-58.6, 32.4), (-8, 29.6, -50.4), y=17.0, wheel_r=4.0)
    m.box("trim", -5.0, 17.0, -58, 5.0, 25.4, -34.0, M.flat((56, 57, 62), 0.06), name="engine_cover", split=12)
    m.box("trim", -3.4, 25.4, -52.0, 3.4, 27.0, -44.0, M.black, name="radio_console")
    m.box("lights", -2.6, 26.95, -51.0, 2.6, 27.15, -47.0, {"*": M.black, "up": M.dots((255, 90, 40), [(0.2, 0.25), (0.5, 0.25), (0.8, 0.25), (0.2, 0.7), (0.5, 0.7), (0.8, 0.7)], 0.5)}, name="switch_panel")
    hide = M.leather((52, 53, 58))
    for s in (-1, 1):
        P.seat(m, s * 9, 26, -40, 8.4, high=14.0, side=s, base=4.0, mat=hide)
        m.box("trim", s * 9 - 2.6, 17.0, -42.4, s * 9 + 2.6, 22.6, -37.4, M.flat((46, 47, 51), 0.06), name="seat_pedestal")
        P.seat(m, s * 8, 26, -24, 8.4, high=14.0, side=s, base=4.0, mat=hide)
        m.box("trim", s * 8 - 4.0, 17.0, -27.0, s * 8 + 4.0, 22.6, -20.4, M.flat((46, 47, 51), 0.06), name="seat_pedestal")
        # an air tank on the back of each crew seat
        P.tube(m, "trim", (s * 14.6, 27.0, -20.0), (s * 14.6, 37.0, -20.0), 1.5, YELLOW, 8, "air_tank")
        m.box("trim", s * 8 - 4.2, 46.4, -58.2, s * 8 + 4.2, 46.8, -54.8, HEADLINER, rot=(8, 0, 0), name="sun_visor")
        # helmets on the shelf at the back
        m.box("trim", s * 6 - 2.0, 40.2, -20.2, s * 6 + 2.0, 42.6, -17.6, M.flat((206, 30, 34) if s < 0 else (240, 186, 26), 0.04), name="helmet")
        m.box("trim", s * 6 - 2.7, 39.8, -21.4, s * 6 + 2.7, 40.4, -17.0, M.flat((206, 30, 34) if s < 0 else (240, 186, 26), 0.04), name="helmet_brim")
    m.box("trim", -14.0, 39.0, -21.6, 14.0, 39.8, -16.6, M.alu, name="helmet_shelf", split=14)
    m.box("trim", -16.6, 17.0, -17.0, 16.6, 48.0, -16.5, M.leather((92, 94, 99), seam=4.0), name="cab_back_lining", split=17)
    door_card(m, 17.0, -57.4, -42.4, 17.4, 31.0)
    # ---- the ladder: four sections that run out of one another
    P.tube(m, "trim", (0, 43.8, 50.6), (0, 45.0, 50.6), 6.4, M.iron, 14, "turntable")
    al = M.flat((206, 209, 215), 0.05)
    parent = None
    for name, py, xo, xi, y0, y1, z0, z1 in (("ladder", 45, 7.6, 6.6, 45.0, 47.5, -1, 55), ("ladder_fly1", 47.5, 6.6, 5.7, 47.5, 49.5, 1, 53), ("ladder_fly2", 49.5, 5.9, 5.1, 49.5, 51.5, 0, 52),
                                              ("ladder_fly3", 51.5, 5.3, 4.6, 51.5, 53.5, -1, 51), ("ladder_fly4", 53.5, 4.8, 4.1, 53.5, 55.5, -2, 50)):
        m.bone(name, (0, py, 55), parent=parent)
        parent = "ladder"
        for s in (-1, 1):
            a, d = sorted((s * xi, s * xo))
            m.box(name, a, y0, z0, d, y0 + 0.6, z1, al, name="rail", split=19)
            m.box(name, a, y1 - 0.6, z0, d, y1, z1, al, name="rail", split=19)
            mid = s * (xi + xo) / 2
            m.panel(name, [(mid + s * 0.2, y0 + 0.5, z0), (mid + s * 0.2, y1 - 0.5, z0), (mid + s * 0.2, y1 - 0.5, z1), (mid + s * 0.2, y0 + 0.5, z1)], braces(y0 + 0.5, y1 - 0.5), out=(s, 0, 0), name="rail_brace", grow=0.0)
        n = int((z1 - z0) // 4)
        for i in range(n):
            z = z0 + 2 + i * 4
            m.box(name, -xi, y0 + 0.2, z - 0.4, xi, y0 + 0.9, z + 0.4, al, name="rung")
        for s in (-1, 1):
            m.box(name, s * (xi + xo) / 2 - 0.6, y0 - 0.0, z0 - 0.4, s * (xi + xo) / 2 + 0.6, y1, z0 + 0.6, M.flat((206, 30, 34), 0.03), name="ladder_foot")
    m.box("ladder_fly4", -3.6, 53.4, -3.2, 3.6, 54.8, -1.6, M.black, name="ladder_tip")
    m.box("ladder_fly4", -1.0, 54.6, -4.8, 1.0, 56.0, -1.8, M.chrome, name="ladder_nozzle")
    m.door = (18.05, 18.6, -26.0, 5.0)
    return m


def braces(y0, y1):
    """The zigzag between a ladder's rails: only the bars are there."""
    def f(F, rgba):
        h = y1 - y0
        t = np.mod(F.z, 4.0) / 4.0
        y = y0 + h * np.abs(2 * t - 1)
        rgba[..., :3] = (186, 189, 196)
        rgba[..., 3] = np.where(np.abs(F.y - y) < 0.42, 255, 0)
    return f


def chevrons(sheet):
    base = M.flat((206, 30, 34), 0.02)

    def f(F, rgba):
        base(F, rgba)
        sheet(F, rgba)
    return f


MODELS = {f.__name__: f for f in (semi_truck, city_bus, fire_truck)}
