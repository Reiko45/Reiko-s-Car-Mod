"""Pickups and the off-roader."""
import numpy as np

import mats as M
import parts as P
from body import Body, Cabin
from cars import (STEEL, cowl_grille, door_card, end_seams, eye, house, interior, lids, looking_glass, mirrored, round_lens, sec, side_seams,
                  tail_lamp, top_seams, turn_box, underpin)
from kit import Model

LINER = M.on(M.flat((38, 39, 42), 0.12), M.slats((46, 47, 51), (32, 33, 36), 1.5, 0.75))


def frame_rails(m, z0, z1, y=5.0, x=6.0, h=1.8):
    """The ladder frame under a truck."""
    for s in (-1, 1):
        m.box("trim", s * x - 0.7, y, z0, s * x + 0.7, y + h, z1, M.frame, name="frame_rail", split=14)
    n = max(2, int((z1 - z0) / 14))
    for i in range(n + 1):
        z = z0 + 1 + (z1 - z0 - 2) * i / n
        m.box("trim", -x, y + 0.2, z - 0.5, x, y + h - 0.3, z + 0.5, M.frame, name="cross_member")
    m.rod("trim", (0, y + 0.6, z0 + 10), (0, y + 0.6, z1 - 10), 0.55, M.iron, "drive_shaft")


def truck_bed(m, W, z0, z1, floor, top, tub, liner=None, rail=M.black, wall=1.5, tie=True, gate=None):
    """A pickup's bed: ribbed floor, lined walls, wheel tubs, rails on top and a tailgate. tub: (z, half length, top)."""
    liner = liner or M.flat((44, 45, 49), 0.1)
    ribs = M.slats((60, 61, 66), (40, 41, 45), 1.5, 0.9, vertical=True)
    x = W - wall
    m.box("trim", -x, floor - 0.8, z0, x, floor, z1 - 0.6, {"*": liner, "up": ribs, "down": M.iron}, name="bed_floor", split=13)
    for s in (-1, 1):
        a, b = sorted((s * x, s * (x + 0.4)))
        m.box("trim", a, floor, z0, b, top - 0.2, z1 - 0.6, {"*": liner, "east" if s < 0 else "west": M.on(M.flat((50, 51, 56), 0.1), M.slats((58, 59, 64), (44, 45, 50), 3.0, 2.2, vertical=True))}, name="bed_side", split=13)
        a, b = sorted((s * (x - 0.2), s * (W - 0.3)))
        m.box("trim", a, top - 0.4, z0 - 0.2, b, top + 0.35, z1 - 0.5, rail, name="bed_rail", split=13)
        zc, h, ty = tub
        a, b = sorted((s * (x - 3.6), s * x))
        m.box("trim", a, floor, zc - h, b, ty, zc + h, liner, name="wheel_tub")
        for t in (-1, 1):
            m.box("trim", a, floor, zc + t * h - 1.2, b, ty - 1.6, zc + t * h + 1.2, liner, name="wheel_tub")
        if tie:
            for z in (z0 + 2.4, z1 - 4.0):
                m.box("trim", s * x - s * 0.3 - 0.25, top - 2.2, z - 0.6, s * x - s * 0.3 + 0.25, top - 1.2, z + 0.6, M.chrome, name="tie_down")
    m.box("trim", -x, floor, z0 - 0.1, x, top - 0.1, z0 + 0.5, {"*": liner, "south": M.on(M.flat((50, 51, 56), 0.1), M.slats((58, 59, 64), (44, 45, 50), 3.0, 2.2, vertical=True))}, name="bed_front", split=13)
    m.box("trim", -x, top - 0.5, z0 - 0.3, x, top + 0.3, z0 + 0.7, rail, name="bed_rail", split=13)
    # the tailgate: painted behind, lined inside
    g = gate or x - 0.2
    m.box("trim", -g, floor - 0.2, z1 - 1.0, g, top - 0.2, z1 - 0.5, liner, name="tailgate_liner", split=13)
    m.box("trim", -g, top - 0.4, z1 - 1.1, g, top + 0.3, z1 + 0.05, rail, name="tailgate_cap", split=13)


def pickup_truck():
    m = Model("pickup_truck", "Pickup Truck", [eye(-6, 10, -1), eye(6, 10, -1)])
    W = 15.0
    b = Body(m, [
        (-29.8, [(13.4, 6.2), (14.2, 7.4), (14.6, 11.4), (14.5, 15.6), (13.9, 16.6), (0, 16.9)]),
        sec(-28.4, 14.9, 17.4, sill=5.6, mid=11, sh=1.2, edge=1.0), sec(-20, W, 17.8, sill=5.0, mid=11, sh=1.2, edge=1.0), sec(-9.6, W, 18.2, sill=5.0, mid=11, sh=1.2, edge=1.0),
        sec(-9.5, W, 18.0, sill=5.0, mid=11, sh=1.2, edge=1.0), sec(7.7, W, 18.0, sill=5.0, mid=11, sh=1.2, edge=1.0), sec(7.9, W, 17.6, sill=5.0, mid=11, sh=1.2, edge=1.0),
        sec(18, W, 17.6, sill=5.4, mid=11, sh=1.2, edge=1.0), sec(28.6, W, 17.6, sill=5.8, mid=11, sh=1.2, edge=1.0),
        (29.7, [(14.0, 6.4), (14.6, 7.6), (14.75, 11.4), (14.5, 16.4), (14.0, 17.5), (0, 17.6)]),
    ], [(6, -20, 7.2), (6, 18, 7.2)])
    # two-tone, the classic way: a darker band between two chrome strips
    t = M.Shade("zy", -40, 0, 40, 60, facing=0.45)
    t.rect(-31, 8.2, 31, 13.0, (74, 74, 74))
    m.decor.append(t)
    b.skin(bands=(0, 1, 2, 3))
    lids(m, b, -9.6, 99)
    b.cap(-29.8)
    b.cap(29.7, y1=17.4)
    c = Cabin(m, (-10.6, 18.2), (-5.4, 30.3), (6.6, 30.3), (7.7, 18.2), 14.0, 12.2, 18.0, 30.4, 32.0)
    w1 = [(-7.6, 19.2), (-7.6, 25.2), (-5.6, 29.0), (4.6, 29.0), (4.6, 19.2)]
    house(m, c, [w1], M.chrome, [(-9.2, 18.7), (6.6, 18.7)], ends=1.4)
    c.side([(-6.4, 19.0), (-6.4, 29.1), (-5.8, 29.1), (-5.8, 19.0)], "trim", M.chrome, out=0.0, name="vent_window_post")
    for s in (-1, 1):  # drip rails
        m.rod("trim", c.at(-5.4, 30.1, 0.2, s), c.at(6.6, 30.1, 0.2, s), 0.25, M.chrome, "drip_rail")
    # the cab's back wall, under the window
    m.box("trim", -13.4, 6.0, 7.2, 13.4, 18.2, 7.7, M.flat((60, 61, 66), 0.06), name="cab_back", split=14)
    c.across((7.7, 18.2), (6.6, 30.3), "trim", M.flat((60, 61, 66), 0.04, edged=False), inset=1.2, out=-0.6, cut=lambda F: (np.abs(F.x) < 0.5) & (F.y > 18.8) & (F.y < 29.4), name="slider_post")
    side_seams(m, [[(-8.8, 18), (-8.8, 11), (-8.2, 6.4), (5.8, 6.4), (6.0, 18)], [(7.8, 18), (7.8, 5)], [(-26.8, 17.4), (-26.8, 8)]], faint=[[(-29, 15.4), (29.5, 15.4)]])
    top_seams(m, mirrored([(13.2, -10), (13.2, -28.6)]), faint=mirrored([(5.4, -10), (5.4, -28.4)]), light=mirrored([(5.9, -10), (5.9, -28.4)]))
    end_seams(m, [[(-12.2, 17.4), (-12.2, 8.4), (12.2, 8.4), (12.2, 17.4)]], faint=[[(-10, 15.6), (10, 15.6)], [(-10, 10.2), (10, 10.2)], [(-10, 15.6), (-10, 10.2)], [(10, 15.6), (10, 10.2)]], sides=1)
    for y in (12.9, 7.9):
        b.patch("trim", -29.4, 29.4, y, y + 0.45, M.chrome, 0.12, name="side_molding", step=12, cut=b.cut)
    underpin(m, W, [(6, -20, 6, 7.2), (6, 18, 6, 7.2)], x=13.0, width=4.2, style="steel", inner=10.0, metal=(206, 208, 214), cap=(224, 226, 232), flare=0.4, axle=10)
    frame_rails(m, -27, 29)
    # nose: a chrome egg-crate grille with square lamps
    m.box("trim", -14.2, 9.6, -30.3, 14.2, 16.2, -29.4, M.chrome, name="grille_surround", split=15)
    def crate(F, rgba):
        rgba[..., :3] = (20, 20, 22)
        k = (np.mod(F.x + 60, 2.0) < 0.5) | (np.mod(F.y - 0.2, 1.75) < 0.5)
        rgba[k, :3] = (196, 200, 208)
    m.box("trim", -8.6, 10.2, -30.5, 8.6, 15.6, -30.0, {"*": M.chrome, "north": crate}, name="grille", split=18)
    m.box("trim", -2.0, 12.0, -30.8, 2.0, 13.8, -30.3, M.on(M.flat((34, 66, 150), 0.02), M.label("R", (236, 238, 242), None)), name="badge")
    for s in (-1, 1):
        m.box("trim", s * 11.4 - 2.3, 10.2, -30.45, s * 11.4 + 2.3, 15.6, -30.0, M.black, name="headlight_bezel")
        m.box("lights", s * 11.4 - 2.0, 12.4, -30.65, s * 11.4 + 2.0, 15.3, -30.2, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
        b0 = (s * 11.4 - 2.0, 10.5, -30.62, s * 11.4 + 2.0, 12.0, -30.2)
        m.box("trim", *b0, M.amber, name="turn_signal")
        P.signal(m, s, *b0)
        # side marker, tow hooks
        m.box("trim", s * 14.85 - 0.2, 13.6, -27.8, s * 14.85 + 0.2, 14.6, -25.6, M.amber, name="side_marker")
        P.tow_hook(m, s * 7.5, 4.6, -31.2, M.flat((206, 34, 34), 0.03))
        m.box("trim", s * 14.2 - 1.3, 6.2, -31.0, s * 14.2 + 1.3, 8.9, -30.2, M.chrome, rot=(0, -s * 14, 0), name="front_bumper")
    m.box("trim", -13.2, 6.2, -31.6, 13.2, 8.9, -30.4, M.chrome, name="front_bumper", split=14)
    m.box("trim", -12.8, 7.3, -31.75, 12.8, 7.8, -31.5, M.rubber, name="bumper_strip", split=14)
    m.box("trim", -12.0, 4.4, -30.4, 12.0, 6.2, -29.0, M.black, name="valance", split=13)
    P.plate(m, 0, 6.6, -31.95)
    cowl_grille(m, 12.8, 18.3, -10.2)
    m.pair("trim", 3.2, 17.6, -11.6, 3.8, 18.4, -11.0, M.black, name="washer_jet")
    # the bed
    truck_bed(m, W, 8.4, 29.7, 10.2, 17.6, (18, 5.6, 13.4))
    m.box("trim", -12.0, 13.4, 29.6, 12.0, 14.0, 30.0, M.chrome, name="gate_strip", split=12)
    m.box("trim", -1.8, 14.6, 29.6, 1.8, 15.8, 30.1, M.black, name="gate_handle")
    gate = M.Sheet("xy", -12, 9, 12, 14, sides=1, facing=0.5)
    gate.read = True
    gate.text(0, 11.6, "REIKO", (206, 209, 216), 0.42, bold=True)
    m.decor.append(gate)
    tail_lamp(m, 12.9, 9.4, 14.6, 16.6, 30.1, M.chrome, turn=(0.62, 0.92), back=(0.05, 0.28), d=0.7)
    for s in (-1, 1):
        m.box("trim", s * 14.2 - 1.3, 6.2, 30.2, s * 14.2 + 1.3, 8.6, 31.2, M.chrome, rot=(0, s * 14, 0), name="rear_bumper")
        m.box("trim", s * 9.0 - 4.4, 6.2, 30.6, s * 9.0 + 4.4, 8.6, 32.0, {"*": M.chrome, "up": M.tread_plate()}, name="rear_bumper")
    m.box("trim", -4.6, 5.4, 30.6, 4.6, 7.4, 32.2, {"*": M.black, "up": M.tread_plate((70, 72, 78))}, name="step_bumper")
    P.plate(m, 1, 8.8, 31.0, h=2.6)
    m.box("trim", -0.8, 4.2, 30.0, 0.8, 5.4, 33.4, M.iron, name="hitch")
    m.ring("trim", (0, 6.0, 33.0), 0, 0.75, 0.7, 8, M.chrome, 1, "ball_hitch", "hitch")
    P.exhaust(m, 10.6, 4.4, 27.0, 0.8, 3.0)
    P.handle(m, 14.8, 14.4, 4.0, mat=M.chrome, bone="trim")
    m.pair("trim", 14.2, 4.6, -11.0, 15.2, 5.6, 8.6, M.black, name="rocker", split=12)
    for s in (-1, 1):
        P.mirror(m, s * 14.0, 19.0, -8.0, 3.2, 3.0, 1.4, s, shell="trim", mat=M.chrome, glow=False)
    m.box("body", -0.35, 31.8, -2.4, 0.35, 32.6, -0.8, M.paint, name="antenna")
    m.rod("trim", (13.4, 18.0, -11.4), (13.9, 27.4, -9.4), 0.13, M.chrome, "antenna")
    m.box("lights", -3.0, 29.9, 7.0, 3.0, 30.7, 7.7, M.red, name="cargo_lamp")
    # inside: a bench seat in plaid
    def plaid(F, rgba):
        u, v = np.mod(F.a, 3.0), np.mod(F.b, 3.0)
        rgba[..., :3] = (126, 104, 82)
        rgba[(u < 1.0), :3] = (104, 82, 62)
        rgba[(v < 1.0), :3] = np.array(rgba[(v < 1.0), :3]) * 0.8
        rgba[(np.abs(u - 2) < 0.26) | (np.abs(v - 2) < 0.26), :3] = (160, 60, 44)
    vinyl = M.leather((96, 76, 58))
    interior(m, (-9.4, 7.0), 12.8, (-10.0, 19.6), (-6, 17.8, -6.0), y=7.0, tone=M.leather((78, 62, 48)), wheel_r=3.2)
    P.bench(m, -11.8, 11.8, 10, -1, high=13.0, heads=(-6, 6), mat=vinyl, insert=plaid, base=3.0)
    door_card(m, 13.0, -8.4, 6.0, 7.6, 18.8, vinyl)
    m.rod("trim", (1.4, 7.6, -7.0), (2.0, 14.0, -5.0), 0.25, M.chrome, "shifter")
    m.box("trim", 1.5, 13.6, -5.4, 2.6, 14.8, -4.4, M.black, name="shift_knob")
    looking_glass(m, -5.6, 28.4)
    m.door = (15.1, 10.6, -1.6, 5)
    return m


def heavy_pickup():
    m = Model("heavy_pickup", "Heavy Pickup", [eye(x, 15, z) for x in (-7, 7) for z in (-8, 4)])
    W = 16.4
    k = dict(sill=7.6, mid=14, sh=1.3, edge=1.0, tuck=0.9)
    b = Body(m, [
        (-34.0, [(14.2, 9.0), (15.2, 10.2), (15.8, 14.4), (15.7, 20.2), (15.0, 21.4), (0, 22.2)]),
        sec(-32.2, 16.2, 22.4, **{**k, "sill": 8.4, "crown": 0.9}), sec(-24, W, 22.9, crown=1.1, **k), sec(-15.0, W, 23.2, crown=1.2, **k),
        sec(-14.9, W, 23.0, **k), sec(11.7, W, 23.0, **k), sec(11.9, W, 21.8, **k), sec(22, W, 21.8, **{**k, "sill": 8.0}), sec(32.6, W, 21.8, **{**k, "sill": 8.4}),
        (33.8, [(15.2, 9.0), (15.9, 10.4), (16.1, 14.4), (15.9, 20.6), (15.3, 21.7), (0, 21.8)]),
    ], [(8, -24, 9.4), (8, 22, 9.4)])
    b.skin(bands=(0, 1, 2, 3))
    lids(m, b, -15.0, 99)
    b.cap(-34.0)
    b.cap(33.8, y1=21.6)
    c = Cabin(m, (-16.2, 23.2), (-10.4, 36.3), (10.6, 36.3), (11.7, 23.2), 15.2, 13.2, 23.0, 36.4, 38.0)
    w1 = [(-13.0, 24.4), (-13.0, 29.0), (-10.2, 35.0), (-2.6, 35.0), (-2.6, 24.4)]
    w2 = [(-1.0, 24.4), (-1.0, 35.0), (9.2, 35.0), (9.2, 24.4)]
    house(m, c, [w1, w2], M.chrome, [(-14.4, 23.8), (10.6, 23.8)], [(-2.5, -1.1)], ends=1.6)
    m.box("trim", -14.6, 9.0, 11.2, 14.6, 23.2, 11.7, M.flat((60, 61, 66), 0.06), name="cab_back", split=15)
    c.across((11.7, 23.2), (10.6, 36.3), "trim", M.flat((40, 41, 45), 0.04, edged=False), inset=1.2, out=-0.6, cut=lambda F: (np.abs(np.abs(F.x) - 4.2) < 0.4) & (F.y > 23.8) & (F.y < 35.4), name="slider_post")
    side_seams(m, [[(-13.8, 23), (-13.8, 14), (-13.0, 9.0), (-1.8, 9.0), (-1.8, 23)], [(-1.8, 9.0), (9.8, 9.0), (10.0, 23)], [(11.8, 22), (11.8, 7)], [(-30.8, 22), (-30.8, 11)]],
               faint=[[(-33, 18.8), (33.5, 18.8)], [(-13, 11.6), (10, 11.6)]])
    top_seams(m, mirrored([(14.4, -15.4), (14.4, -32.6)]), faint=mirrored([(8.0, -15.4), (7.2, -33)]), light=mirrored([(8.5, -15.4), (7.7, -33)]))
    end_seams(m, [[(-13.4, 21.8), (-13.4, 11.2), (13.4, 11.2), (13.4, 21.8)]], faint=[[(-11, 13.0), (11, 13.0)], [(-11, 19.4), (11, 19.4)]], sides=1)
    # arches: black, wide and bolted on
    for z in (-24, 22):
        P.flare(m, 16.5, 8, z, 9.4, 1.1, 0.9, 13, 200, M.flat((30, 31, 34), 0.06), bone="trim")
        P.well(m, 11.0, 16.2, 8, z, 9.5)
        P.suspension(m, 8, z, 11)
        for s in (-1, 1):  # leaf springs, shocks
            for i in range(3):
                m.box("trim", s * 9 - 0.8, 9.2 + i * 0.5, z - 6 + i * 1.4, s * 9 + 0.8, 9.6 + i * 0.5, z + 6 - i * 1.4, M.iron, name="leaf_spring")
            m.rod("trim", (s * 10.2, 7.6, z + 1.4), (s * 9.4, 15.0, z + 3.4), 0.55, M.flat((206, 40, 36), 0.03), "shock")
    for z, a, d in ((-24, "wheel_fl", "wheel_fr"), (22, "wheel_rl", "wheel_rr")):
        for n, s in ((a, -1), (d, 1)):
            P.wheel(m, n, s * 14.5, 8, z, 8, 6.0, "eight", (196, 199, 206), rim=0.56, tread="lug", cap=(224, 226, 232), lugs=8)
    frame_rails(m, -31, 33, y=8.0, x=6.6, h=2.0)
    # nose: a tall chrome grille with crossbars, stacked lamps
    m.box("trim", -10.4, 12.2, -34.7, 10.4, 21.2, -33.6, M.chrome, name="grille_surround", split=11)
    for y0, y1 in ((12.9, 15.4), (15.9, 18.0), (18.5, 20.6)):
        m.box("trim", -9.6, y0, -34.95, 9.6, y1, -34.5, {"*": M.black, "north": M.mesh((14, 14, 16), (150, 154, 162), 1.0)}, name="grille", split=10)
    m.box("trim", -3.2, 15.5, -35.4, 3.2, 18.4, -34.6, M.on(M.chrome, M.label("HD", (28, 29, 33), None, bold=True)), name="badge")
    for s in (-1, 1):
        a, d = sorted((s * 10.6, s * 15.4))
        m.box("trim", a, 12.0, -34.5, d, 21.2, -33.6, M.black, name="headlight_bezel")
        m.box("lights", a + 0.3, 17.0, -34.75, d - 0.3, 20.9, -34.2, M.lens((240, 245, 252), core=(255, 255, 255)), name="headlight")
        m.box("lights", a + 0.3, 14.3, -34.72, d - 0.3, 16.7, -34.2, M.lens((228, 235, 245), ribs=0.75), name="headlight")
        q = (a + 0.3, 12.3, -34.7, d - 0.3, 14.0, -34.2)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.box("trim", s * 16.2 - 0.2, 17.6, -33.0, s * 16.2 + 0.25, 18.8, -30.4, M.amber, name="side_marker")
        m.box("trim", s * 15.2 - 1.8, 7.8, -35.4, s * 15.2 + 1.8, 11.6, -34.4, M.chrome, rot=(0, -s * 16, 0), name="front_bumper")
        m.box("lights", s * 9.4 - 1.4, 8.7, -36.45, s * 9.4 + 1.4, 10.6, -36.1, M.warm, name="fog_lamp")
        P.tow_hook(m, s * 6.2, 7.0, -35.6, M.flat((206, 34, 34), 0.03))
    m.box("trim", -13.8, 7.8, -36.2, 13.8, 11.6, -34.8, M.chrome, name="front_bumper", split=14)
    m.box("trim", -13.4, 10.0, -36.35, 13.4, 10.5, -36.1, M.rubber, name="bumper_strip", split=14)
    m.box("trim", -5.8, 8.2, -36.4, 5.8, 9.4, -36.1, M.void, name="bumper_slot")
    m.box("trim", -13.0, 6.0, -35.0, 13.0, 7.8, -32.0, M.black, name="valance", split=13)
    P.plate(m, 0, 7.4, -36.6)
    # a hood with two scoops
    for s in (-1, 1):
        m.box("body", s * 5.4 - 2.4, 23.3, -26.4, s * 5.4 + 2.4, 24.5, -19.6, M.paint_edged, rot=(-2, 0, 0), name="hood_scoop")
        m.box("trim", s * 5.4 - 2.0, 23.5, -26.7, s * 5.4 + 2.0, 24.3, -26.2, M.void, name="hood_scoop_mouth")
    cowl_grille(m, 14.0, 23.4, -15.6)
    # roof lamps, as big trucks have
    for i in range(5):
        x = (i - 2) * 4.6
        m.box("trim", x - 1.1, 37.4, -9.4, x + 1.1, 38.2, -7.2, M.black, name="marker_base")
        m.box("lights", x - 0.9, 37.7, -9.6, x + 0.9, 38.8, -7.6, M.amber_plain, name="roof_marker")
    m.box("trim", -1.6, 38.0, 6.0, 1.6, 38.9, 9.4, M.black, name="antenna")
    # the bed, with a tread-plate toolbox behind the cab
    truck_bed(m, W, 12.6, 33.8, 13.4, 21.8, (22, 7.6, 17.6))
    tp = M.tread_plate((196, 199, 205))
    m.box("trim", -15.2, 18.6, 13.2, 15.2, 23.4, 17.6, tp, name="toolbox", split=16)
    m.box("trim", -15.6, 23.4, 13.0, 15.6, 24.2, 17.9, tp, name="toolbox_lid", split=16)
    for s in (-1, 1):
        m.box("trim", s * 9.0 - 0.9, 21.8, 17.5, s * 9.0 + 0.9, 23.8, 18.1, M.black, name="toolbox_latch")
    m.box("trim", -2.2, 18.4, 33.7, 2.2, 19.8, 34.2, M.black, name="gate_handle")
    gate = M.Sheet("xy", -13, 11, 13, 18, sides=1, facing=0.5)
    gate.read = True
    gate.text(0, 15.0, "HEAVY DUTY", (206, 209, 216), 0.36, bold=True)
    m.decor.append(gate)
    tail_lamp(m, 14.0, 12.0, 15.9, 20.4, 34.3, M.chrome, turn=(0.64, 0.94), back=(0.05, 0.28), d=0.7)
    for s in (-1, 1):
        m.box("trim", s * 10.6 - 5.4, 8.0, 34.2, s * 10.6 + 5.4, 11.0, 36.0, {"*": M.chrome, "up": M.tread_plate()}, name="rear_bumper")
        m.box("trim", s * 13.0 - 1.2, 9.0, 35.9, s * 13.0 + 1.2, 10.0, 36.2, M.red, name="reflector")
        P.exhaust(m, s * 12.6, 6.6, 34.6, 1.0, 3.6)
    m.box("trim", -5.2, 6.8, 34.2, 5.2, 9.4, 36.2, {"*": M.black, "up": M.tread_plate((70, 72, 78))}, name="step_bumper")
    P.plate(m, 1, 10.9, 35.4, h=2.6)
    m.box("trim", -1.1, 5.4, 33.0, 1.1, 6.8, 37.4, M.iron, name="hitch")
    m.ring("trim", (0, 7.6, 36.8), 0, 0.9, 0.9, 8, M.chrome, 1, "ball_hitch", "hitch")
    # running boards, tow mirrors, handles
    for s in (-1, 1):
        m.box("trim", s * 16.4 - 1.5, 5.6, -12.4, s * 16.4 + 1.5, 6.6, 11.0, {"*": M.black, "up": M.tread_plate((96, 98, 104))}, name="running_board", split=12)
        for z in (-9, 7.6):
            m.rod("trim", (s * 16.0, 6.2, z), (s * 12.0, 8.6, z), 0.4, M.black, "running_board_bracket")
        for y in (25.0, 28.6):
            m.rod("trim", (s * 14.6, y, -11.6), (s * 18.2, y, -12.0), 0.3, M.black, "mirror_arm")
        m.box("trim", s * 18.9 - 1.5, 23.8, -12.8, s * 18.9 + 1.5, 29.8, -11.4, M.black, name="mirror")
        m.box("trim", s * 18.9 - 1.2, 26.2, -11.45, s * 18.9 + 1.2, 29.4, -11.3, {"*": M.black, "south": P.looking}, name="mirror_glass")
        m.box("trim", s * 18.9 - 1.2, 24.2, -11.45, s * 18.9 + 1.2, 25.8, -11.3, {"*": M.black, "south": P.looking}, name="mirror_glass")
        m.box("lights", s * 18.9 - 1.0, 26.0, -12.95, s * 18.9 + 1.0, 26.8, -12.7, M.amber_plain, name="mirror_lamp")
    P.handle(m, 16.2, 18.6, -4.6, L=3.0, mat=M.chrome, bone="trim")
    P.handle(m, 16.2, 18.6, 7.8, L=3.0, mat=M.chrome, bone="trim")
    badge = M.on(M.black, M.label("4X4", (226, 228, 234), None))
    b.patch("trim", 26.6, 32.2, 18.6, 20.8, badge, 0.12, name="badge")
    # inside
    tan = M.leather((122, 92, 64))
    interior(m, (-14.6, 11.0), 13.8, (-15.4, 25.0), (-7, 22.8, -12.6), y=11.0, console=(-11.6, -1.0), wheel_r=3.2, trim=M.wood())
    for s in (-1, 1):
        P.seat(m, s * 7, 15, -8, 8.4, side=s, mat=tan, base=3.6)
    P.bench(m, -12.6, 12.6, 15, 4, high=12.5, heads=(-7, 7), mat=tan, base=3.6)
    for z0, z1 in ((-13.4, -2.4), (-1.0, 10.0)):
        door_card(m, 14.2, z0, z1, 11.6, 23.8, tan)
    looking_glass(m, -11.0, 34.4)
    m.door = (16.5, 15.0, -7.8, 5.5)
    return m


def electric_pickup():
    m = Model("electric_pickup", "Electric Pickup", [eye(x, 12, z) for x in (-7, 7) for z in (-6, 4)])
    W = 15.2
    k = dict(sill=6.0, mid=12.4, sh=1.6, edge=1.4, tuck=1.1)
    b = Body(m, [
        (-34.0, [(11.8, 6.8), (13.0, 8.2), (13.6, 12.0), (13.4, 17.0), (12.6, 18.2), (0, 18.7)]),
        (-32.2, [(13.6, 6.4), (14.5, 8.0), (14.9, 12.2), (14.6, 18.0), (13.6, 19.4), (0, 19.9)]),
        sec(-27, 15.1, 20.2, **k), sec(-22, W, 20.5, **k), sec(-14.4, W, 20.8, **k), sec(-14.3, W, 20.5, **k), sec(11.3, W, 20.8, **k), sec(11.5, W, 20.4, **k), sec(21, W, 20.4, **k), sec(32.4, 15.1, 20.4, **{**k, "sill": 6.8}),
        (33.8, [(13.6, 7.6), (14.4, 9.0), (14.8, 12.4), (14.5, 18.6), (13.7, 20.2), (0, 20.4)]),
    ], [(7, -22, 8.2), (7, 21, 8.2)])
    b.skin(bands=(0, 1, 2, 3))
    lids(m, b, -14.4, 99)
    b.cap(-34.0)
    b.cap(33.8, y1=20.0)
    c = Cabin(m, (-15.6, 20.8), (-7.6, 33.6), (8.8, 33.6), (11.4, 21.0), 14.0, 11.9, 20.8, 33.7, 35.0)
    w1 = [(-12.6, 22.0), (-7.0, 32.3), (-1.6, 32.3), (-1.6, 22.0)]
    w2 = [(-0.2, 22.0), (-0.2, 32.3), (8.0, 32.3), (9.6, 26.0), (9.6, 22.0)]
    house(m, c, [w1, w2], M.black, [(-13.4, 21.6), (10.4, 21.6)], [(-1.5, -0.3)], hole=(8.6, -5.6, 7.0), ends=1.5)
    m.box("trim", -13.4, 8.0, 10.8, 13.4, 21.0, 11.3, M.flat((60, 61, 66), 0.06), name="cab_back", split=14)
    side_seams(m, [[(-13.0, 21), (-13.0, 13), (-12.2, 7.4), (-0.9, 7.4), (-0.9, 21)], [(-0.9, 7.4), (9.6, 7.4), (10.4, 21)], [(11.4, 20.6), (11.4, 6)], [(-28.6, 20), (-28.6, 11), (-33, 10)]],
               faint=[[(-28, 16.6), (33, 16.9)], [(-12, 9.4), (10, 9.4)]])
    top_seams(m, mirrored([(12.8, -14.8), (12.8, -28), (10.4, -33)]) + [[(-10.4, -33), (10.4, -33)]], faint=mirrored([(6.8, -15), (6.0, -33)]), light=mirrored([(7.3, -15), (6.5, -33)]))
    end_seams(m, [[(-12.2, 20.4), (-12.2, 9.4), (12.2, 9.4), (12.2, 20.4)]], sides=1)
    for z in (-22, 21):
        P.flare(m, 15.2, 7, z, 8.2, 0.9, 0.6, 12, 196, M.flat((30, 31, 34), 0.06), bone="trim")
    underpin(m, W, [(7, -22, 7, 8.2), (7, 21, 7, 8.2)], x=13.2, width=4.8, style="blade", inner=10.4, metal=(150, 154, 162), cap=(60, 62, 68), flare=None, axle=10)
    m.box("trim", -10.0, 5.4, -13.0, 10.0, 7.4, 12.0, {"*": M.alu, "down": M.flat((60, 62, 68), 0.06)}, name="battery_pack", split=13)
    # nose: smooth, with a light bar right across
    m.box("trim", -13.0, 14.6, -34.5, 13.0, 17.6, -33.6, M.flat((24, 25, 29), 0.02), name="face_panel", split=13)
    m.box("lights", -12.6, 16.5, -34.75, 12.6, 17.2, -34.3, M.glow_white, name="light_bar", split=13)
    for s in (-1, 1):
        a, d = sorted((s * 8.6, s * 12.7))
        m.box("lights", a, 14.9, -34.72, d, 16.2, -34.3, M.lens((236, 243, 252), ribs=1.0, core=(255, 255, 255)), name="headlight")
        m.box("trim", s * 8.4 - 1.0, 7.2, -35.0, s * 8.4 + 1.0, 8.6, -34.0, M.flat((230, 150, 30), 0.03), name="tow_eye")
    b.patch("lights", -33.6, -31.8, 14.8, 17.0, M.amber, 0.2, y0b=15.2, y1b=17.4, name="turn_signal", signal=1)
    m.box("trim", -2.6, 14.9, -34.85, 2.6, 16.2, -34.4, M.on(M.flat((40, 42, 47), 0.02), M.label("EV", (230, 233, 238), None)), name="badge")
    m.box("trim", -13.2, 6.0, -35.0, 13.2, 10.2, -33.2, M.plastic, name="front_bumper", split=14)
    m.box("trim", -7.0, 10.4, -34.6, 7.0, 12.8, -33.4, {"*": M.black, "north": M.slats((56, 58, 64), (14, 14, 16), 0.75, 0.4)}, name="intake")
    m.box("trim", -9.0, 5.2, -34.6, 9.0, 6.0, -31.0, M.alu, name="skid_plate")
    P.plate(m, 0, 9.0, -35.25, h=2.6)
    cowl_grille(m, 13.0, 20.9, -15.2)
    b.patch("trim", -30.4, -28.2, 14.0, 16.2, M.flat((34, 36, 41), 0.02), 0.08, sides=(-1,), name="charge_port")
    # bed, with a cover rolled half open
    truck_bed(m, W, 12.0, 33.8, 12.4, 20.4, (21, 6.6, 15.4), rail=M.plastic)
    m.box("trim", -12.8, 20.3, 12.4, 12.8, 21.4, 14.8, M.black, name="cover_box", split=13)
    m.box("trim", -12.6, 20.4, 14.6, 12.6, 20.8, 19.0, {"*": M.black, "up": M.slats((58, 60, 66), (28, 29, 32), 1.5, 1.1)}, name="bed_cover", split=13)
    m.box("lights", -13.4, 17.2, 33.4, 13.4, 18.0, 34.3, M.red, name="light_bar", split=14)
    m.box("lights", -13.2, 17.45, 33.8, 13.2, 17.75, 34.4, M.glow_red, name="light_bar_core", split=14)
    turn_box(m, 12.2, 14.4, 33.4, 13.8, 16.8, 34.15, bone="lights")
    m.pair("lights", 12.2, 12.6, 33.4, 13.8, 14.2, 34.15, M.reverse, name="reverse_lamp")
    b.patch("lights", 30.6, 33.7, 17.1, 18.1, M.red, 0.18, name="taillight")
    gate = M.Sheet("xy", -12, 9, 12, 17, sides=1, facing=0.5)
    gate.read = True
    gate.text(0, 13.4, "REIKO EV", (40, 42, 47), 0.42, bold=True)
    m.decor.append(gate)
    m.box("trim", -13.6, 6.4, 33.2, 13.6, 9.6, 35.4, {"*": M.plastic, "up": M.tread_plate((70, 72, 78))}, name="rear_bumper", split=14)
    P.plate(m, 1, 10.4, 34.4, h=2.6)
    m.box("trim", -0.9, 5.0, 33.4, 0.9, 6.4, 36.4, M.iron, name="hitch")
    m.ring("trim", (0, 7.0, 36.0), 0, 0.8, 0.8, 8, M.chrome, 1, "ball_hitch", "hitch")
    m.pair("trim", 9.4, 7.4, 35.3, 11.6, 8.2, 35.6, M.red, name="reflector")
    m.pair("trim", 14.4, 5.6, -12.4, 15.5, 7.0, 11.6, M.plastic, name="rock_rail", split=12)
    for z in (-3.6, 7.4):
        P.handle(m, 15.0, 17.6, z, L=3.0, mat=M.black, bone="trim")
    for s in (-1, 1):
        P.mirror(m, s * 14.0, 22.2, -11.4, 3.2, 2.4, 1.5, s, shell="trim", mat=M.black)
        m.box("trim", s * 9.8 - 0.4, 34.6, -5.6, s * 9.8 + 0.4, 35.8, 7.6, M.black, name="roof_rail")
    # inside: tan and walnut
    tan = M.leather((176, 142, 104))
    interior(m, (-13.4, 10.6), 12.8, (-14.6, 22.2), (-7, 20.2, -10.4), y=8.6, console=(-9.6, 0.6), gauge="screen", trim=M.wood(), wheel_r=2.8)
    m.box("lights", -3.8, 20.6, -10.8, 3.8, 24.8, -10.4, {"*": M.plastic, "south": P.screen("map")}, rot=(-6, 0, 0), name="big_screen")
    for s in (-1, 1):
        P.seat(m, s * 7, 12, -6, 8.0, side=s, mat=tan, insert=M.leather((160, 126, 90), seam=1.0))
    P.bench(m, -12.0, 12.0, 12, 4, high=12.0, heads=(-7, 7), mat=tan, insert=M.leather((160, 126, 90), seam=1.0))
    for z0, z1 in ((-12.6, -1.6), (-0.2, 10.0)):
        door_card(m, 13.0, z0, z1, 9.2, 21.4, tan)
    looking_glass(m, -8.2, 31.8)
    m.door = (15.3, 12.6, -6.4, 5.5)
    return m


def off_roader():
    m = Model("off_roader", "Off-Roader", [eye(x, 11, z) for x in (-6, 6) for z in (-3, 11)])
    W = 13.8
    k = dict(sill=6.8, mid=12.4, sh=0.9, edge=0.7, tuck=0.6)
    b = Body(m, [
        (-28.4, [(12.2, 8.0), (12.8, 9.0), (13.2, 13.0), (13.1, 17.2), (12.7, 18.0), (0, 18.4)]),
        sec(-27.6, 13.6, 18.6, crown=0.4, **k), sec(-18, W, 18.9, crown=0.5, **k), sec(-10.9, W, 19.2, crown=0.5, **k), sec(-10.8, W, 19.0, **k), sec(5, W, 19.0, **k), sec(17, W, 19.0, **k), sec(27.0, W, 19.0, **{**k, "sill": 7.4}),
        (27.8, [(13.0, 8.0), (13.5, 9.0), (13.7, 12.6), (13.6, 18.2), (13.1, 19.0), (0, 19.0)]),
    ], [(7, -18, 8.6), (7, 17, 8.6)])
    b.skin(bands=(0, 1, 2, 3))
    lids(m, b, -10.9, 27.0)
    b.cap(-28.4)
    b.cap(27.8)
    c = Cabin(m, (-11.8, 19.2), (-9.2, 31.6), (26.2, 31.6), (27.4, 19.0), 13.3, 12.3, 19.0, 31.7, 33.0)
    w1 = [(-9.4, 20.4), (-8.0, 30.4), (1.8, 30.4), (1.8, 20.4)]
    w2 = [(3.8, 20.4), (3.8, 30.4), (13.6, 30.4), (13.6, 20.4)]
    w3 = [(15.6, 20.4), (15.6, 30.4), (24.4, 30.4), (24.4, 20.4)]
    house(m, c, [w1, w2, w3], M.black, [(-10.6, 19.7), (26.6, 19.7)], ends=1.2)
    for s in (-1, 1):
        m.rod("trim", c.at(-9.2, 31.5, 0.2, s), c.at(26.2, 31.5, 0.2, s), 0.3, M.black, "gutter")
    side_seams(m, [[(-9.8, 19), (-9.8, 8.0), (2.6, 8.0), (2.6, 19)], [(2.8, 8.0), (9.8, 8.0), (14.6, 14.0), (14.6, 19)], [(-26.4, 18.8), (-26.4, 9)]], faint=[[(-28, 16.2), (27.5, 16.2)]])
    top_seams(m, mirrored([(12.0, -11.4), (12.0, -27.8)]))
    end_seams(m, [[(-11.8, 19), (-11.8, 9.4), (11.8, 9.4), (11.8, 19)]], sides=1)
    # rivets along the panels
    riv = M.Shade("zy", -40, 0, 40, 60, facing=0.45)
    for z in np.arange(-26, 27.5, 2.0):
        riv.rect(z, 17.4, z + 0.3, 17.7, (92, 92, 92))
    m.decor.append(riv)
    for z in (-18, 17):
        P.flare(m, 14.6, 7, z, 8.6, 1.0, 1.7, 13, 200, M.flat((32, 33, 36), 0.08), bone="trim")
        P.well(m, 9.4, 13.6, 7, z, 8.7)
        P.suspension(m, 7, z, 10)
        for s in (-1, 1):
            m.rod("trim", (s * 9.6, 6.4, z + 1.2), (s * 8.8, 13.6, z + 3.0), 0.5, M.flat((236, 180, 30), 0.03), "shock")
    for z, a, d in ((-18, "wheel_fl", "wheel_fr"), (17, "wheel_rl", "wheel_rr")):
        for n, s in ((a, -1), (d, 1)):
            P.wheel(m, n, s * 13.5, 7, z, 7, 5.8, "steel", (58, 60, 66), rim=0.56, tread="lug", cap=(40, 41, 45), lugs=6)
    frame_rails(m, -26, 27, y=6.6, x=5.6)
    # nose: slots between round lamps
    m.box("trim", -12.4, 11.0, -29.0, 12.4, 17.6, -28.2, M.flat((34, 35, 39), 0.05), name="grille_panel", split=13)
    for i in range(7):
        x = (i - 3) * 1.9
        m.box("trim", x - 0.55, 11.8, -29.2, x + 0.55, 17.0, -28.8, M.void, name="grille_slot")
        m.box("trim", x - 0.95, 11.6, -29.3, x - 0.6, 17.2, -28.8, M.iron, name="grille_bar")
    m.box("trim", 6.25, 11.6, -29.3, 6.6, 17.2, -28.8, M.iron, name="grille_bar")
    for s in (-1, 1):
        m.ring("trim", (s * 9.6, 14.8, -29.1), 1.9, 2.4, 0.4, 12, M.black, 2, "headlight_ring", "hring")
        m.panel("lights", [(s * 9.6 - 2, 12.8, -29.3), (s * 9.6 + 2, 12.8, -29.3), (s * 9.6 + 2, 16.8, -29.3), (s * 9.6 - 2, 16.8, -29.3)], round_lens(s * 9.6, 14.8, 2.0), out=(0, 0, -1), name="headlight")
        # indicators on the wings, brush bar, shackles
        q = (s * 12.4 - 0.9, 18.6, -27.0, s * 12.4 + 0.9, 19.9, -25.4)
        m.box("trim", *q, M.amber, name="turn_signal")
        P.signal(m, s, *q)
        m.rod("trim", (s * 12.0, 10.4, -31.6), (s * 12.0, 17.8, -30.8), 0.5, M.black, "brush_bar")
        m.rod("trim", (s * 5.0, 10.4, -31.6), (s * 5.0, 18.4, -30.8), 0.5, M.black, "brush_bar")
        m.ring("trim", (s * 9.4, 7.6, -33.4), 0.5, 1.0, 0.35, 8, M.flat((236, 180, 30), 0.03), 0, "shackle", "shackle")
    m.rod("trim", (-12.0, 17.9, -30.8), (12.0, 17.9, -30.8), 0.5, M.black, "brush_bar")
    m.box("trim", -15.0, 7.2, -33.0, 15.0, 10.4, -29.4, M.flat((40, 41, 45), 0.08), name="front_bumper", split=15)
    m.pair("trim", 14.4, 8.0, -32.2, 16.4, 10.4, -28.2, M.flat((40, 41, 45), 0.08), rot=(0, -24, 0), name="front_bumper")
    # winch
    m.box("trim", -4.4, 10.4, -32.4, 4.4, 11.4, -29.6, M.iron, name="winch_plate")
    m.rod("trim", (-2.6, 11.9, -31.0), (2.6, 11.9, -31.0), 0.9, M.slats((206, 208, 214), (150, 152, 158), 0.5, 0.25, vertical=True), "winch_drum", square=False)
    m.pair("trim", 2.6, 10.9, -32.2, 4.2, 13.0, -29.8, M.black, name="winch_motor")
    m.box("trim", -2.2, 8.0, -33.4, 2.2, 9.6, -32.9, M.alu, name="fairlead")
    m.box("trim", -0.5, 6.8, -34.0, 0.5, 8.6, -33.2, M.flat((206, 34, 34), 0.03), name="winch_hook")
    P.plate(m, 0, 8.8, -33.25, w=5.4, h=2.4, x=-6.4)
    # hood: a raised middle, latches, a spare set of hinges
    m.box("body", -6.6, 18.9, -25.0, 6.6, 20.1, -13.6, M.paint_edged, rot=(-1.6, 0, 0), name="hood_bulge", split=13)
    m.pair("trim", 11.4, 17.8, -24.6, 12.9, 19.4, -23.4, M.black, name="hood_latch")
    m.box("trim", -5.6, 20.0, -15.6, 5.6, 20.4, -14.2, {"*": M.black, "up": M.slats((52, 54, 60), (14, 14, 16), 1.0, 0.5, vertical=True)}, name="hood_vent")
    cowl_grille(m, 12.4, 19.3, -11.4)
    # snorkel up the right-hand pillar
    m.box("trim", 13.8, 15.4, -16.4, 14.8, 18.6, -12.4, M.black, name="snorkel")
    m.rod("trim", (14.4, 17.6, -12.8), (14.1, 20.0, -11.8), 0.65, M.black, "snorkel")
    m.rod("trim", (14.2, 19.6, -12.0), (13.2, 33.4, -9.4), 0.65, M.black, "snorkel")
    m.box("trim", 11.9, 33.2, -11.2, 14.5, 36.2, -8.0, {"*": M.black, "north": M.slats((60, 62, 68), (10, 10, 12), 0.75, 0.4)}, name="snorkel_head")
    # roof rack: rails, slats, a light bar, cans and a crate
    for s in (-1, 1):
        for y in (34.0, 36.0):
            m.rod("trim", (s * 11.4, y, -7.6), (s * 11.4, y, 25.0), 0.35, M.black, "roof_rack")
        for z in (-7.6, 3.2, 14.0, 25.0):
            m.box("trim", s * 11.4 - 0.4, 32.4, z - 0.4, s * 11.4 + 0.4, 36.2, z + 0.4, M.black, name="rack_post")
    for y in (34.0, 36.0):
        for z in (-7.6, 25.0):
            m.rod("trim", (-11.4, y, z), (11.4, y, z), 0.35, M.black, "roof_rack")
    for i in range(8):
        z = -5.0 + i * 4.0
        m.box("trim", -11.2, 33.7, z - 0.5, 11.2, 34.1, z + 0.5, M.plastic, name="rack_slat", split=12)
    m.box("trim", -9.0, 34.6, -9.6, 9.0, 37.0, -8.2, M.black, name="lamp_bar", split=9)
    for i in range(6):
        x = (i - 2.5) * 2.9
        m.box("lights", x - 1.25, 34.9, -9.85, x + 1.25, 36.7, -9.5, M.lens((250, 246, 226), core=(255, 255, 255)), name="roof_lamp")
    m.box("trim", -10.0, 34.1, 12.0, -1.0, 38.4, 22.0, {"*": M.planks((130, 98, 62), 1.5), "up": M.planks((140, 106, 68), 1.5)}, name="crate")
    m.box("trim", -10.2, 35.6, 13.4, -0.8, 36.2, 20.6, M.black, name="crate_strap")
    for z in (12.8, 16.4):
        m.box("trim", 3.0, 34.1, z, 9.0, 39.4, z + 3.0, M.on(M.flat((62, 82, 52), 0.05), M.dots((44, 60, 38), [(0.3, 0.35), (0.5, 0.5), (0.7, 0.65), (0.7, 0.35), (0.3, 0.65)], 0.6)), name="jerry_can")
        m.box("trim", 4.4, 39.4, z + 0.9, 7.6, 40.1, z + 2.1, M.flat((48, 64, 40), 0.05), name="jerry_can_handle")
    # tail: a spare wheel, ladder, square lamps
    spare(m, 2.6, 17.6, 30.0)
    for s in (-1, 1):
        m.rod("trim", (-10.6 + s * 1.3, 12.0, 29.0), (-10.6 + s * 1.3, 36.0, 27.2), 0.3, M.black, "ladder")
    for i in range(5):
        y = 14.6 + i * 4.4
        z = 29.0 - (y - 12) * 0.075
        m.rod("trim", (-11.9, y, z), (-9.3, y, z), 0.3, M.black, "ladder")
    tail_lamp(m, 11.9, 11.6, 13.4, 18.0, 28.5, M.black, turn=(0.66, 0.96), back=(0.04, 0.3), d=0.8)
    m.box("trim", -15.0, 7.2, 27.8, 15.0, 10.4, 30.4, {"*": M.flat((40, 41, 45), 0.08), "up": M.tread_plate((84, 86, 92))}, name="rear_bumper", split=15)
    for s in (-1, 1):
        m.ring("trim", (s * 9.4, 8.6, 30.9), 0.5, 1.0, 0.35, 8, M.flat((236, 180, 30), 0.03), 0, "shackle", "shackle")
        m.box("trim", s * 13.0 - 1.2, 8.4, 30.3, s * 13.0 + 1.2, 9.2, 30.6, M.red, name="reflector")
    P.plate(m, 1, 8.8, 30.75, h=2.4)
    P.handle(m, 13.6, 15.0, 0.6, mat=M.black, bone="trim")
    P.handle(m, 13.6, 15.0, 12.6, mat=M.black, bone="trim")
    m.pair("trim", 12.8, 5.2, -9.0, 15.0, 6.2, 8.2, {"*": M.black, "up": M.tread_plate((84, 86, 92))}, name="rock_slider", split=9)
    m.pair("trim", 13.8, 18.4, -9.6, 14.2, 19.2, -8.6, M.black, name="door_hinge")
    m.pair("trim", 13.8, 9.4, -9.9, 14.2, 10.6, -8.9, M.black, name="door_hinge")
    for s in (-1, 1):
        P.mirror(m, s * 13.2, 20.6, -8.8, 3.0, 2.8, 1.4, s, shell="trim", mat=M.black, glow=False)
    # inside
    canvas = M.cloth((104, 96, 74), (92, 85, 64), 0.5)
    vinyl = M.leather((70, 66, 56))
    interior(m, (-10.4, 26.0), 12.6, (-11.2, 20.8), (-6, 18.8, -7.4), y=7.4, console=(-7.6, 3.0), wheel_r=3.0, trim=M.black)
    m.rod("trim", (-0.8, 8.0, -5.4), (-0.4, 14.0, -4.0), 0.22, M.chrome, "transfer_lever")
    for s in (-1, 1):
        P.seat(m, s * 6, 11, -3, 7.8, side=s, mat=vinyl, insert=canvas)
    P.bench(m, -11.4, 11.4, 11, 11, high=11.5, heads=(-6, 6), mat=vinyl, insert=canvas)
    for z0, z1 in ((-9.4, 2.4), (3.8, 14.0)):
        door_card(m, 12.8, z0, z1, 8.0, 19.6, vinyl)
    m.box("trim", -12.4, 7.4, 17.0, 12.4, 8.0, 27.0, M.tread_plate((96, 98, 104)), name="cargo_floor", split=13)
    m.box("trim", 4.0, 8.0, 19.0, 11.0, 13.6, 25.0, M.flat((46, 60, 88), 0.05), name="cooler")
    m.box("trim", 3.8, 13.6, 18.8, 11.2, 14.8, 25.2, M.flat((226, 228, 232), 0.04), name="cooler_lid")
    for s in (-1, 1):  # roll cage
        m.rod("trim", (s * 11.2, 8, 3.0), (s * 11.0, 30.8, 3.0), 0.5, M.black, "roll_cage")
        m.rod("trim", (s * 11.0, 30.8, -7.0), (s * 11.0, 30.8, 24.0), 0.5, M.black, "roll_cage")
    m.rod("trim", (-11.0, 30.8, 3.0), (11.0, 30.8, 3.0), 0.5, M.black, "roll_cage")
    looking_glass(m, -8.8, 29.6)
    m.door = (13.9, 12.2, -3.6, 5)
    return m


def spare(m, x, y, z):
    """A spare wheel on the tailgate, facing back."""
    r, h = 6.2, 2.1
    m.ring("trim", (x, y, z), r - 1.1, r, h - 0.3, 20, {"*": M.rubber, "up": P._tread("lug", h - 0.3)}, 2, "spare_tread", "spare_tread")
    m.ring("trim", (x, y, z), 3.6, r - 0.5, h, 20, M.rubber, 2, "spare_tyre", "spare_tyre")
    m.ring("trim", (x, y, z), 0.0, 3.7, h - 0.7, 12, M.flat((58, 60, 66), 0.06), 2, "spare_rim", "spare_rim")
    m.ring("trim", (x, y, z), 2.9, 3.7, h - 0.2, 12, M.flat((74, 76, 82), 0.06), 2, "spare_lip", "spare_lip")
    m.box("trim", x - 1.3, y - 1.3, z + 1.0, x + 1.3, y + 1.3, z + 2.2, M.black, rot=(0, 0, 45), name="spare_hub")
    for i in range(6):
        t = np.radians(60 * i)
        m.box("trim", x + 2.1 * np.cos(t) - 0.3, y + 2.1 * np.sin(t) - 0.3, z + 1.2, x + 2.1 * np.cos(t) + 0.3, y + 2.1 * np.sin(t) + 0.3, z + 1.8, M.chrome, name="lug_nut", share="spare_nut")
    m.box("trim", x - 2.4, y - 2.0, z - 2.6, x + 2.4, y + 2.0, z - 1.0, M.black, name="spare_carrier")


MODELS = {f.__name__: f for f in (pickup_truck, heavy_pickup, electric_pickup, off_roader)}
