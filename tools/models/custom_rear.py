"""Custom cars, behind the doors: the back of the body, and its bumpers and lamps. Zero is the bulkhead, on the ground. What
only stands under a roof goes in the up_ bones, so an open car keeps just the lower half.

Lids, hatches and a van's doors are on the leaf_ and up_leaf_ bones, and what lies over the trunk under a hatch (or is the deck, with
no roof) on the tip_ ones: com.reiko.cars.custom.Leaves finds their hinges by where their edges are."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from body import Body, Cabin, clip, inside
from cars import end_seams, side_seams, top_seams
from custom_cabin import LINING, SEAL
from custom_front import CARBON, HOLE, SATIN, sect

FRONT = -2.4  # the doors shut on this


def deck(r, z):
    """How high the edge of the trunk is."""
    b = r.size.belt
    t = min(1.0, max(0.0, z / (r.len * 0.6)))
    return b + (r.deck - b) * t


def hem(r, z):
    """The bottom of what stands above the belt, from z forward: it's tucked in behind the panels under it, whatever slope their edge has."""
    s = r.size
    if r.deck > s.belt - 0.9:
        return [(z, s.belt - 0.9)]
    k = r.len * 0.6
    return [(z, deck(r, z) - 0.8)] + ([(k, r.deck - 0.8)] if z > k + 0.5 else [])


def cab(m, r, head=2.0):
    s = r.size
    return Cabin(m, (FRONT, s.belt), (FRONT, s.eave), (head, s.eave - 0.1), (r.len, s.belt), s.xb, s.xr, s.belt, s.eave, s.roof)


def lower(m, r, z1=None, face=True, round_=0.0, bands=(0, 1, 2, 3), lift=0.0):
    """The sides, with their arch, and the back."""
    s, L = r.size, r.len if z1 is None else z1
    e = L >= r.len
    zs = sorted({FRONT, 0.0} | {round(z, 2) for a in r.axles for z in (a - r.R, a + r.R) if FRONT < z} | ({round(L - 1.6, 2)} if e else {L}))
    secs = [D.line(s, z, deck=deck(r, z) + lift * max(0, z) / r.len) for z in zs if z <= L + 1e-6]
    if e:
        d = r.deck + lift
        secs.append(sect(L, s.W * 0.95 - round_, d - 0.2, s.sill + 0.5, s.mid, 1.0, 0.9))
    whole = r.single or r.open  # with no wheels in its sides
    b = Body(m, secs, [] if whole else [(s.r, a, r.R) for a in r.axles])
    b.skin(bands=bands)
    if not whole:
        for a in r.axles:
            P.well(m, s.W - (5.4 if not s.heavy else 12.0), s.W - 0.3, s.r, a, r.R + 0.1, low=s.sill + 0.4 if s.heavy else None)
    if e and face:
        b.cap(L)
        m.box("trim", -s.W * 0.62, s.sill + 0.8, L - 0.4, s.W * 0.62, s.sill + 2.8, L + 0.25, M.iron, name="bumper_beam")
    for q in (-1, 1):  # what the door latches to
        m.box("trim", q * (s.W - 1.6) - 0.3, s.sill + 1.6, FRONT + 0.05, q * (s.W - 1.6) + 0.3, s.belt, FRONT + 0.6, LINING, name="door_post")
    return b


def lid(m, r, b, z0, z1=99.0, bone="leaf_paint"):
    """The deck, from z0 on back (or to z1)."""
    secs = [(z, p) for z, p in b.secs if z0 + 0.3 < z < z1 - 0.3]
    first = (z0, [tuple(t) for t in b.section(z0)])
    if z1 < b.secs[-1][0]:
        secs.append((z1, [tuple(t) for t in b.section(z1)]))
    m.loft(bone, [first] + secs, [None] * 4 + [M.paint], name="trunk", join=False, out=(0, 1, 0))


INNER = M.flat((38, 39, 43), 0.08)


def tray(m, r, z0):
    """What's in there when it's open: a carpeted floor, its sides, and the back. (Not in a three-wheeler: its wheel is.)"""
    if r.single:
        return
    s, z1 = r.size, r.len - 1.0
    y, x = s.belt - (8.0 if s.tall else 5.7), s.W - 1.6
    m.panel("trim", [(-x, y, z0), (x, y, z0), (x * 0.96, y, z1), (-x * 0.96, y, z1)], M.carpet, out=(0, 1, 0), name="trunk_floor")
    for q in (-1, 1):
        m.panel("trim", [(q * x, y, z0), (q * x, y, z1), (q * x * 0.96, deck(r, z1) - 0.5, z1), (q * x * 0.96, deck(r, z0) - 0.5, z0)], INNER, out=(-q, 0, 0), name="trunk_side")
    m.panel("trim", [(-x, y, z1), (x, y, z1), (x * 0.96, r.deck - 0.5, z1), (-x * 0.96, r.deck - 0.5, z1)], INNER, out=(0, 0, -1), name="trunk_back")


def lining(m, r, z0, z1, x):
    """The underside of a lid."""
    for z0, z1 in [(z0, r.len * 0.6), (r.len * 0.6, z1)] if r.size.heavy and z0 < r.len * 0.6 else [(z0, z1)]:  # (a big one's deck slopes, and then it doesn't)
        m.panel("leaf_trim", [(-x, deck(r, z0) - 0.1, z0), (x, deck(r, z0) - 0.1, z0), (x * 0.95, deck(r, z1) - 0.1, z1), (-x * 0.95, deck(r, z1) - 0.1, z1)], M.on(INNER, M.dots((92, 94, 100), [(i / 6, j) for i in range(1, 6) for j in (0.08, 0.92)], 0.16)), out=(0, -1, 0), name="lid_lining")


def cover(m, r, z0, z1):
    """Over the trunk, under a hatch's glass: it rolls up out of the way."""
    e = r.size.W - 1.2
    y = r.size.belt
    m.box("tip_trim", -e, y - 0.5, z0, e, y - 0.1, z1 + 0.4, M.carpet, name="load_cover", split=15)


def shelf(m, r, z1):
    """What's under the back window: the parcel shelf, and the back of the cabin."""
    s = r.size
    e = s.W - 1.2
    m.box("trim", -e, s.belt - 0.5, -0.6, e, s.belt - 0.1, z1 + 0.4, M.carpet, name="parcel_shelf", split=15)
    m.box("trim", -e + 0.6, s.floor, -0.6, e - 0.6, s.belt - 0.4, -0.2, M.soft, name="bulkhead", split=15)


def pillar(m, h, outline, holes=(), glass=None):
    """The sides above the belt, with their windows."""
    def cut(F):
        ok = np.ones(F.x.shape, bool)
        for hh in holes:
            ok &= ~inside(hh, F.z, F.y)
        return ok
    z0, z1 = min(p[0] for p in outline), max(p[0] for p in outline)
    n = max(1, math.ceil((z1 - z0) / 14))
    for i in range(n):
        piece = clip(outline, z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n)
        if len(piece) >= 3:
            h.side(piece, "up_paint", M.paint, cut=cut, name="rear_pillar")
            h.side(piece, "up_trim", LINING, out=-0.45, cut=cut, name="pillar_lining", grow=-0.1)
    for hh in holes:
        h.side(hh, "up_trim", glass or M.glass(), out=-0.2, name="quarter_window")
        for a, b in zip(hh, hh[1:] + hh[:1]):
            if abs(a[0] - b[0]) > 0.25 and abs(a[1] - b[1]) > 0.25:
                for q in (-1, 1):
                    m.rod("up_trim", h.at(*a, -0.12, q), h.at(*b, -0.12, q), (0.45, 0.3), SEAL, "window_seal")


def screen(m, h, a, b, glass=None, pillar_w=1.0, name="rear_window", up="up"):
    """The back window, from its foot (z, y) a to its top b, and the pillars either side. `up` is "up_leaf" for one that opens."""
    h.across(a, b, up + "_trim", glass or M.glass(), inset=pillar_w - 0.2, out=-0.12, name=name)
    for q in (-1, 1):
        wa, wb = h.x(a[1]), h.x(b[1])
        m.panel(up + "_paint", [(q * wa, a[1], a[0]), (q * (wa - pillar_w), a[1], a[0]), (q * (wb - pillar_w), b[1], b[0]), (q * wb, b[1], b[0])], M.paint, out=(0, 1, 1), along=(0, b[1] - a[1], b[0] - a[0]), name="rear_pillar")
        m.rod(up + "_paint", (q * (wa - 0.18), a[1], a[0]), (q * (wb - 0.18), b[1], b[0]), 0.3, M.paint, "rear_pillar")
        m.rod(up + "_trim", (q * (wa - pillar_w - 0.2), a[1], a[0]), (q * (wb - pillar_w - 0.2), b[1], b[0]), (0.24, 0.5), SEAL, "window_seal")


def roof_tail(m, r, z1, end=2.2, y1=None):
    """The roof carried on back to z1, where it slopes down over its last `end`."""
    s = r.size
    edge, ze = 1.4, z1 - end
    y1 = s.eave - 0.1 if y1 is None else y1
    pts = [(s.xr, s.eave), (s.xr - edge, s.eave + (s.roof - s.eave) * 0.75), (s.xr - edge - 3, s.roof), (0, s.roof)]
    if ze > 0.3:
        n = max(1, math.ceil(ze / 12))
        m.loft("up_paint", [(ze * i / n, pts) for i in range(n + 1)], M.paint, name="roof", tol=0.45, out=(0, 1, 0))
        m.panel("up_trim", [(-s.xr + 0.5, s.eave - 0.35, 0), (s.xr - 0.5, s.eave - 0.35, 0), (s.xr - 0.5, s.eave - 0.35, z1 - 0.5), (-s.xr + 0.5, s.eave - 0.35, z1 - 0.5)], M.flat((150, 149, 146), 0.04, edged=False), out=(0, -1, 0), name="headliner")
    ze = max(ze, 0.0)
    x, q, b = s.xr, pts[1][1], pts[2][0]
    m.panel("up_paint", [(-x, y1, z1), (x, y1, z1), (b, s.roof, ze), (-b, s.roof, ze)], M.paint, out=(0, 1, 0.2), name="roof", grow=0.25)
    for k in (-1, 1):
        m.panel("up_paint", [(k * x, y1, z1), (k * x, s.eave, ze), (k * (x - edge), q, ze)], M.paint, out=(0, 1, 0), name="roof", grow=0.25)
        m.panel("up_paint", [(k * x, y1, z1), (k * (x - edge), q, ze), (k * b, s.roof, ze)], M.paint, out=(0, 1, 0), name="roof", grow=0.25)


def trunk_seams(m, r, z0, plate=True):
    s = r.size
    w = s.W * 0.80
    top_seams(m, [[(q * w, z0 + 0.6), (q * w, r.len - 0.3)] for q in (-1, 1)])
    end_seams(m, [[(-w, r.deck), (-s.W * 0.42, r.lo - 1.2), (s.W * 0.42, r.lo - 1.2), (w, r.deck)]] if r.lo - 1.2 > s.sill + 3.2 else [], sides=1)
    side_seams(m, [], faint=[[(FRONT, s.belt - 2.4), (r.len - 0.5, r.deck - 2.2)]])


def rear_notchback(m, r):
    s = r.size
    b = lower(m, r)
    g = r.glass
    lid(m, r, b, g - 0.3)
    lining(m, r, g, r.len - 0.4, s.W * 0.84)
    tray(m, r, 0.0)
    shelf(m, r, g)
    top, foot = (2.0, s.eave - 0.1), (g, deck(r, g) + 0.15)
    if g < 3:  # a truck's: an upright window straight behind the seats
        top = (0.6, s.eave - 0.1)
    h = cab(m, r, top[0])
    roof_tail(m, r, top[0], min(2.0, top[0]))
    o = [(FRONT, s.belt - 0.9), (FRONT, s.eave), (0.0, s.eave), top, foot] + hem(r, foot[0])
    pillar(m, h, o, [[(FRONT + 0.9, s.belt + 1.4), (FRONT + 0.9, s.eave - 1.4), (0.2, s.eave - 1.4), (g * 0.5, s.belt + 1.4)]] if g > 5.5 else ())
    screen(m, h, foot, top)
    trunk_seams(m, r, g)


def rear_fastback(m, r):
    """The roof runs down to the tail in one line."""
    s = r.size
    b = lower(m, r)
    g = r.len - 2.6
    lid(m, r, b, g - 0.2)
    tray(m, r, 0.0)
    shelf(m, r, 2.2)
    cover(m, r, 2.7, g)
    top, foot = (2.4, s.eave - 0.1), (g, deck(r, g) + 0.15)
    h = cab(m, r, top[0])
    roof_tail(m, r, top[0], 2.2)
    o = [(FRONT, s.belt - 0.9), (FRONT, s.eave), (0.0, s.eave), top, foot] + hem(r, foot[0])
    y = s.belt + (s.eave - s.belt) * 0.34
    zq = lambda yy: top[0] + (g - top[0]) * (s.eave - yy) / (s.eave - foot[1]) - 2.4
    pillar(m, h, o, [[(FRONT + 0.9, y - 1.6), (FRONT + 0.9, s.eave - 1.4), (max(FRONT + 1.8, zq(s.eave - 1.4)), s.eave - 1.4), (zq(y - 1.6), y - 1.6)]])
    # the glass takes the upper part, with louvres over it; the rest is painted
    k = 0.62
    mid = (foot[0] + (top[0] - foot[0]) * (1 - k), foot[1] + (top[1] - foot[1]) * (1 - k))
    screen(m, h, mid, top, up="up_leaf")
    h.across(foot, mid, "up_leaf_paint", M.paint, name="tailgate")
    trunk_seams(m, r, g)
    m.box("up_leaf_lights", -2.2, mid[1] - 0.9, mid[0] + 0.7, 2.2, mid[1] - 0.5, mid[0] + 1.3, M.glow_red, name="third_brake_light")


def box_back(m, r, windows, gate):
    """The upper half of a wagon or a van."""
    s = r.size
    b = lower(m, r)
    L = r.len
    top, foot = (L - 1.8, s.eave - 0.1), (L - 0.15, deck(r, L) + 0.1)
    h = cab(m, r, top[0])
    roof_tail(m, r, top[0], 1.8)
    o = [(FRONT, s.belt - 0.9), (FRONT, s.eave), (top[0], s.eave), foot] + hem(r, foot[0])
    holes = []
    if windows:
        z0, z1 = FRONT + 0.9, L - 2.6
        n = max(1, round((z1 - z0) / 11))
        for i in range(n):
            a, c = z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n - (0.9 if i < n - 1 else 0)
            y0 = max(deck(r, a), deck(r, c)) + 0.9
            holes.append([(a, y0), (a, s.eave - 1.0), (c - (0.6 if i == n - 1 else 0), s.eave - 1.0), (c, y0)])
    pillar(m, h, o, holes)
    e = s.W - 1.2
    m.box("trim", -e + 0.4, s.floor + 0.4, -0.6, e - 0.4, s.floor + 0.8, L - 0.6, M.carpet, name="load_floor", split=15)
    if gate == "hatch":
        screen(m, h, foot, top, up="up_leaf")
    else:
        for q in (-1, 1):
            a, c = h.x(foot[1]), h.x(top[1])
            m.panel("up_leaf_paint", [(0, foot[1], foot[0]), (q * a, foot[1], foot[0]), (q * c, top[1], top[0]), (0, top[1], top[0])], M.paint, out=(0, 0.2, 1), back=LINING, name="rear_door")
            y0, y1 = foot[1] + (s.eave - foot[1]) * 0.30, s.eave - 2.0
            t = lambda y: foot[0] + (top[0] - foot[0]) * (y - foot[1]) / (top[1] - foot[1]) + 0.12
            x0, x1 = 1.2, s.xr - 2.2
            m.panel("up_leaf_trim", [(q * x0, y0, t(y0)), (q * x1, y0, t(y0)), (q * x1, y1, t(y1)), (q * x0, y1, t(y1))], M.glass((54, 66, 76), 200), out=(0, 0, 1), name="rear_door_window")
            for y in (r.deck + 1.6, s.eave - 2.4):
                m.box("up_trim", q * h.x(y) - 0.5, y - 0.5, t(y) - 0.4, q * h.x(y) + 0.3, y + 0.5, t(y) + 0.15, M.black, name="hinge")
        m.box("up_leaf_trim", 0.4, r.deck + 0.8, L - 0.3, 1.1, r.deck + 3.2, L + 0.3, M.black, name="handle")
        end_seams(m, [[(0, r.deck), (0, s.eave - 0.4)], [(-s.W * 0.86, r.deck - 0.1), (s.W * 0.86, r.deck - 0.1)]], sides=1)
    side_seams(m, [], faint=[[(FRONT, s.belt - 2.4), (L - 0.5, r.deck - 2.2)]])
    return h, foot, top


def living_floor(m, r, mat, lining, back=True):
    """What's laid over the frame when somebody lives in there (or cooks): boards from wall to wall, a step over the axle, a box over each
    wheel, and something on the walls below the windows. All of it's called home_ something, which the game leaves out of a van that's
    only a van (see custom.py)."""
    s, z0, z1 = r.size, 0.3, r.len - 0.8
    if s.heavy:  # (its floor's over its frame already)
        return
    y, w, a = 11.5, s.W - 1.5, r.axles[0]
    m.box("trim", -w, y - 0.4, z0, w, y, z1, {"*": mat, "down": M.black}, name="home_floor", split=15)
    m.panel("trim", [(-w, s.floor, z0), (w, s.floor, z0), (w, y, z0), (-w, y, z0)], lining, out=(0, 0, -1), name="home_step")
    m.box("trim", 5.8 - s.W, y - 0.1, a - 5.2, s.W - 5.8, 13.3, a + 5.2, mat, name="home_step")
    top = min(s.belt + 0.6, 18.2)
    for q in (-1, 1):
        m.panel("trim", [(q * (s.W - 2.2), y, z0), (q * (s.W - 2.2), y, z1), (q * (s.W - 2.2), top, z1), (q * (s.W - 2.2), top, z0)], lining, out=(-q, 0, 0), name="home_wall")
        m.panel("trim", [(q * (s.W - 2.2), top, z0), (q * (s.W - 2.2), top, z1), (q * (s.W - 0.6), top, z1), (q * (s.W - 0.6), top, z0)], lining, out=(0, 1, 0), name="home_wall")
        x0, x1 = sorted((q * (s.W - 5.9), q * (s.W - 1.0)))
        m.box("trim", x0, y - 0.1, a - r.R - 0.7, x1, s.r + r.R + 1.0, a + r.R + 0.7, {"*": lining, "up": mat, "down": M.black, "east" if q > 0 else "west": M.black}, name="home_wheel_box")
    if back:
        m.panel("trim", [(-w, y, z1), (w, y, z1), (w, r.deck, z1), (-w, r.deck, z1)], lining, out=(0, 0, -1), name="home_wall")


BOARDS = M.planks((150, 108, 66), 2.6)


def rear_wagon(m, r):
    s = r.size
    box_back(m, r, True, "hatch")
    if r.id == "l38":
        living_floor(m, r, BOARDS, LINING)
    w = s.W * 0.78
    end_seams(m, [[(-w, r.deck), (-w, r.lo - 0.6), (w, r.lo - 0.6), (w, r.deck)]] if r.lo - 0.6 > s.sill + 3.2 else [], sides=1)
    for q in (-1, 1):
        m.rod("up_trim", (q * (s.xr - 1.8), s.roof + 0.5, 0.4), (q * (s.xr - 1.8), s.roof + 0.5, r.len - 3.6), 0.22, M.chrome, "roof_rail", square=False)
        for z in (1.0, r.len - 4.2):
            m.box("up_trim", q * (s.xr - 1.8) - 0.3, s.roof - 0.6, z - 0.4, q * (s.xr - 1.8) + 0.3, s.roof + 0.5, z + 0.4, M.chrome, name="roof_rail")
    m.box("up_lights", -2.4, s.eave + 0.3, r.len - 1.7, 2.4, s.eave + 0.8, r.len - 1.2, M.glow_red, name="third_brake_light")


def rear_panel(m, r):
    """Closed in, for tools or deliveries."""
    s = r.size
    h, foot, top = box_back(m, r, False, "doors")
    if r.id == "l38":
        living_floor(m, r, BOARDS, LINING)
    y0, y1 = s.belt + 2.0, s.eave - 2.0
    for q in (-1, 1):  # pressed panels
        for a, c in ((1.0, r.len / 2 - 0.6), (r.len / 2 + 0.6, r.len - 4.0)):
            if c - a > 2:
                for p0, p1 in (((a, y0), (c, y0)), ((c, y0), (c, y1)), ((c, y1), (a, y1)), ((a, y1), (a, y0))):
                    m.rod("up_paint", h.at(*p0, 0.02, q), h.at(*p1, 0.02, q), (0.35, 0.16), M.dark_paint, "panel_rib")


def rear_round(m, r):
    """One curve from the roof to the bumper, with a small window and a louvred lid."""
    s = r.size
    b = lower(m, r, round_=s.W * 0.05)
    L, H = r.len, s.eave - s.belt
    pts = [(2.0, s.eave - 0.1), (max(3.2, L * 0.42), s.belt + H * 0.60), (max(4.6, L * 0.72), s.belt + H * 0.22), (L - 0.4, r.deck - 0.4)]
    shelf(m, r, pts[1][0])
    h = cab(m, r, pts[0][0])
    roof_tail(m, r, 2.0, 2.0)
    o = [(FRONT, s.belt - 0.9), (FRONT, s.eave), (0.0, s.eave)] + pts + hem(r, L - 0.4)
    pillar(m, h, o, [[(FRONT + 0.9, s.belt + 1.6), (FRONT + 0.9, s.eave - 1.4), (0.6, s.eave - 1.4), (pts[1][0] - 1.4, s.belt + H * 0.42), (pts[1][0] - 1.0, s.belt + 1.6)]])
    for i, (a, c) in enumerate(zip(pts[1:], pts)):
        if i == 0:
            screen(m, h, a, c, pillar_w=2.6)
        else:
            h.across(a, c, "up_leaf_paint", M.paint, name="rear_curve")
            for q in (-1, 1):
                m.rod("up_leaf_paint", h.at(*a, -0.15, q), h.at(*c, -0.15, q), 0.32, M.paint, "rear_curve")
    a, c = pts[2], pts[1]
    for i in range(4):
        t = 0.18 + i * 0.2
        z, y = a[0] + (c[0] - a[0]) * t, a[1] + (c[1] - a[1]) * t
        m.box("up_leaf_paint", -s.W * 0.40, y - 0.05, z - 0.3, s.W * 0.40, y + 0.45, z + 0.35, {"*": M.paint_edged, "south": M.void}, name="louvre", share="louvre")
    # with the roof off, the deck closes over
    lid(m, r, b, 0.0, pts[1][0] + 0.4, "body")
    lid(m, r, b, pts[1][0] + 0.4, bone="tip_paint")
    tray(m, r, 0.0)


def rear_boat(m, r):
    """A boat's tail turned over: the roof runs back to a point, with a spine down the middle and glass either side."""
    s, L = r.size, r.len
    b = lower(m, r)
    lid(m, r, b, 0.0, 1.8, "body")
    lid(m, r, b, 1.8, bone="tip_paint")
    tray(m, r, 0.0)
    shelf(m, r, 1.0)
    h = cab(m, r, 2.0)
    roof_tail(m, r, 2.0, 2.0)
    top, y1 = 2.0, s.eave - 0.1
    ze, ye = L - 0.9, r.deck + 0.45  # where it comes to its point
    xt, xe = h.x(y1), 0.9
    foot = lambda t: (s.xb + (xe - s.xb) * t ** 1.35, deck(r, (ze - 0.4) * t) + 0.12, (ze - 0.4) * t)  # along the deck, bowed out
    crest = lambda t: (xt + (xe - xt) * t, y1 + (ye - y1) * t ** 0.94, top + (ze - top) * t)  # along the roof's edge
    n = 4
    for q in (-1, 1):
        flip = lambda p: (q * p[0], p[1], p[2])
        m.panel("up_paint", [flip(p) for p in ((s.xb, s.belt + 0.1, FRONT), (h.x(s.eave), s.eave, FRONT), (h.x(s.eave), s.eave, 0.0), crest(0), foot(0))], M.paint, out=(q, 0.2, 0), back=LINING, name="boat_side")
        for i in range(n):
            a, c = i / n, (i + 1) / n
            m.surface("up_leaf_paint", [flip(foot(a)), flip(crest(a)), flip(crest(c)), flip(foot(c))], M.paint, out=(q, 0.5, 0.2), back=LINING, name="boat_side", tol=0.3)
            m.rod("up_leaf_paint", flip(crest(a)), flip(crest(c)), 0.3, M.paint, "boat_edge")
            # the glass, from the edge in to the spine
            e = 0.55
            if i < n - 1:
                u, v = crest(a), crest(c)
                m.surface("up_leaf_trim", [(q * (u[0] - 0.4), u[1] - 0.05, u[2]), (q * e, u[1] + 0.25, u[2]), (q * e, v[1] + 0.25, v[2]), (q * (v[0] - 0.4), v[1] - 0.05, v[2])], M.glass(), out=(q * 0.1, 1, 0.8), name="rear_window", tol=0.3)
            else:
                u, v = crest(a), crest(c)
                m.surface("up_leaf_paint", [(q * u[0], u[1], u[2]), (0, u[1] + 0.35, u[2]), (0, v[1] + 0.35, v[2]), (q * v[0], v[1], v[2])], M.paint, out=(q * 0.1, 1, 0.8), name="boat_tail", tol=0.3)
    for i in range(n):
        u, v = crest(i / n), crest((i + 1) / n)
        m.rod("up_leaf_paint", (0, u[1] + 0.3, u[2]), (0, v[1] + 0.3, v[2]), (0.32, 0.6), M.paint, "boat_spine")
    a, c = crest(0.75), crest(1.0)
    m.rod("up_leaf_trim", (-a[0] + 0.3, a[1] + 0.1, a[2]), (a[0] - 0.3, a[1] + 0.1, a[2]), (0.24, 0.4), SEAL, "window_seal")
    m.panel("up_leaf_paint", [(-c[0], c[1], c[2]), (c[0], c[1], c[2]), (0.5, r.deck - 0.1, L), (-0.5, r.deck - 0.1, L)], M.paint, out=(0, 0.2, 1), name="boat_tail")
    m.box("up_leaf_lights", -0.6, c[1] - 0.1, c[2] - 0.2, 0.6, c[1] + 0.3, c[2] + 0.45, M.glow_red, name="third_brake_light")
    side_seams(m, [], faint=[[(FRONT, s.belt - 2.4), (L - 0.5, r.deck - 2.2)]])


def cab_back(m, r):
    """The back wall of a pickup's cab, with its window."""
    s = r.size
    h = cab(m, r, 0.6)
    top, foot = (0.4, s.eave - 0.1), (0.7, s.belt + 0.1)
    roof_tail(m, r, 0.4, 0.4)
    pillar(m, h, [(FRONT, s.belt - 0.9), (FRONT, s.eave), (0.4, s.eave), foot, (foot[0], s.belt - 0.9)])
    screen(m, h, foot, top, M.glass((86, 104, 118), 110), 2.0)
    for x in (-s.W * 0.27, s.W * 0.27):
        m.box("up_trim", x - 0.2, s.belt + 0.4, 0.35, x + 0.2, s.eave - 0.6, 0.95, SEAL, name="slider_frame")
    m.box("body", -s.W + 1.1, s.floor, 0.4, s.W - 1.1, s.belt + 0.2, 0.9, M.paint, name="cab_back", split=15)
    m.box("trim", -s.W + 1.4, s.floor, -0.1, s.W - 1.4, s.belt, 0.4, M.soft, name="bulkhead", split=15)
    m.box("up_lights", -1.6, s.eave - 0.9, 0.7, 1.6, s.eave - 0.3, 1.1, M.glow_red, name="third_brake_light")
    return h


def rear_bed(m, r):
    """A pickup's box."""
    s, L = r.size, r.len
    cab_back(m, r)
    b = lower(m, r)
    fl = s.floor + (2.2 if s.tall else 1.6)
    x, z0 = s.W - 2.2, 1.6
    liner = M.flat((62, 64, 69), 0.10)
    m.box("trim", -x, fl - 0.4, z0, x, fl, L - 1.0, {"*": liner, "up": M.slats((74, 76, 82), (52, 54, 59), 1.5, 0.75, vertical=True)}, name="bed_floor", split=15)
    for q in (-1, 1):
        zs = [z0, L * 0.6, L - 1.0]
        for a, c in zip(zs, zs[1:]):
            da, dc = deck(r, a), deck(r, c)
            m.panel("trim", [(q * x, fl, a), (q * x, da, a), (q * x, dc, c), (q * x, fl, c)], liner, out=(-q, 0, 0), name="bed_wall")
            m.panel("body", [(q * x, da, a), (q * (s.W - 1.0), da, a), (q * (s.W - 1.0), dc, c), (q * x, dc, c)], M.paint, out=(0, 1, 0), name="bed_rail")
            m.rod("trim", (q * (x + 0.3), da + 0.15, a), (q * (x + 0.3), dc + 0.15, c), (0.2, 0.6), M.black, "bed_cap")
        h = min(s.r + r.R + 0.3, deck(r, r.axle) - 0.8)
        lo, hi = max(z0 + 0.2, r.arch0), min(L - 1.4, r.arch1)
        if r.single:
            m.box("trim", -4.6 if q < 0 else 0, fl, lo, 0 if q < 0 else 4.6, h, hi, liner, name="wheel_box")
            continue
        if h > fl + 0.2 and not r.open:
            m.box("trim", *sorted((q * (x - 2.6), q * x))[:1], fl, lo, sorted((q * (x - 2.6), q * x))[1], h, hi, liner, name="wheel_box", split=15)
    m.box("trim", -x, fl, z0 - 0.3, x, s.belt, z0, liner, name="bed_front", split=15)
    m.box("trim", -x, fl, L - 1.3, x, r.deck - 0.3, L - 0.9, liner, name="tailgate", split=15)
    m.box("body", -s.W * 0.9, r.deck - 0.35, L - 1.3, s.W * 0.9, r.deck + 0.12, L - 0.1, M.paint_edged, name="tailgate_top", split=15)
    m.box("trim", -1.6, r.hi - 0.9, L - 0.05, 1.6, r.hi - 0.1, L + 0.25, M.black, name="handle")
    w = s.W * 0.86
    end_seams(m, [[(-w, r.deck), (-w, s.sill + 3.6), (w, s.sill + 3.6), (w, r.deck)]], sides=1)
    side_seams(m, [[(0.95, s.belt), (0.95, s.sill)]], faint=[[(1.2, s.belt - 2.4), (L - 0.5, r.deck - 2.2)]])


def rear_flatbed(m, r):
    """A timber deck with a headboard, and nothing round the wheels but air."""
    s, L = r.size, r.len
    h = cab_back(m, r)
    b = Body(m, [D.line(s, FRONT), D.line(s, 0.9)])
    b.skin(bands=(0, 1, 2, 3))
    for q in (-1, 1):
        m.box("trim", q * (s.W - 1.6) - 0.3, s.sill + 1.6, FRONT + 0.05, q * (s.W - 1.6) + 0.3, s.belt, FRONT + 0.6, LINING, name="door_post")
    y = s.r + r.R + 0.7
    z0, w = 1.8, s.W + 0.4
    m.box("trim", -w + 0.5, y - 0.9, z0, w - 0.5, y - 0.1, L, {"*": M.black, "up": M.planks((150, 112, 70), 2.0, "a")}, name="flatbed", split=15)
    m.box("trim", -w + 0.4, y - 0.12, z0, w - 0.4, y + 0.06, L - 0.3, {"*": M.wood((150, 112, 70)), "up": M.planks((158, 118, 74), 2.0, "a")}, name="flatbed", split=15)
    for q in (-1, 1):
        m.box("body", *sorted((q * (w - 0.5), q * w))[:1], y - 1.3, z0, sorted((q * (w - 0.5), q * w))[1], y + 0.3, L, M.paint_edged, name="bed_edge", split=13)
        for i in range(max(2, round(L / 6))):
            z = z0 + 1.2 + i * (L - z0 - 2.4) / max(1, round(L / 6) - 1)
            m.box("trim", q * w - 0.15, y - 1.0, z - 0.5, q * w + 0.35, y + 0.1, z + 0.5, M.steel, name="stake_pocket")
        # mudguards
        x = s.W - 2.6 if not r.open else s.track + 0.6
        m.box("trim", q * x - 2.0, y - 1.3, r.arch0 + 0.4, q * x + 2.0, y - 0.9, r.arch1 - 0.4, M.black, name="mudguard", split=15)
        m.box("trim", q * x - 2.0, min(s.sill + 0.6, s.r - 2.0), r.arch1 - 0.6, q * x + 2.0, y - 0.9, r.arch1 - 0.3, M.rubber, name="mud_flap")
    top = s.eave - 1.6
    for x in np.linspace(-w + 1.0, w - 1.0, 5):
        m.box("body", x - 0.4, y, z0, x + 0.4, top, z0 + 0.8, M.paint_edged, name="headboard", share="hb")
    for yy in (y + 1.0, (y + top) / 2, top - 0.5):
        m.box("body", -w + 0.6, yy - 0.4, z0 - 0.05, w - 0.6, yy + 0.4, z0 + 0.75, M.paint_edged, name="headboard", split=15)
    lo = min(r.lo - 0.4, y - 1.0)
    m.box("body", -s.W * 0.92, lo, L - 0.8, s.W * 0.92, max(r.hi + 0.4, y + 0.3), L, M.paint, name="tail_board", split=15)
    m.box("trim", -s.W * 0.5, s.sill + 0.8, L - 1.2, s.W * 0.5, lo, L - 0.6, M.iron, name="bumper_beam")


def rear_tube(m, r):
    """No panels: tube, a firewall, and whatever's behind it there to see."""
    s, L = r.size, r.len
    for q in (-1, 1):
        m.box("trim", q * (s.W - 1.6) - 0.3, s.sill + 1.6, FRONT + 0.05, q * (s.W - 1.6) + 0.3, s.belt, FRONT + 0.6, LINING, name="door_post")
    b = Body(m, [D.line(s, FRONT), D.line(s, 0.2)])
    b.skin(bands=(0, 1, 2, 3))
    m.box("trim", -s.W + 1.2, s.floor, -0.3, s.W - 1.2, s.belt, 0.2, M.brushed((160, 163, 170)), name="firewall", split=15)
    h = cab(m, r, 0.4)
    roof_tail(m, r, 0.4, 0.4)
    pillar(m, h, [(FRONT, s.belt - 0.9), (FRONT, s.eave), (0.2, s.eave), (0.2, s.belt - 0.9)])
    screen(m, h, (0.2, s.belt), (0.2, s.eave - 0.1), M.mesh((0, 0, 0), (70, 72, 78), 1.0, cut=True), 1.2)
    t = lambda a, c, rr=0.5: m.rod("body", a, c, rr, M.paint, "tube", square=False)
    x, y1 = s.W - 1.2, r.deck - 0.8
    xe = s.W * 0.80
    for q in (-1, 1):
        t((q * x, s.belt - 0.6, 0.2), (q * xe, y1, L - 0.8))
        t((q * (s.W - 5.6), s.rail + 1.0, 0.2), (q * xe * 0.7, s.sill + 2.0, L - 0.8))
        t((q * xe, y1, L - 0.8), (q * xe * 0.7, s.sill + 2.0, L - 0.8))
        t((q * x, s.belt - 0.6, 0.2), (q * xe * 0.7, s.sill + 2.0, L - 0.8), 0.35)
        m.rod("up_paint", h.at(0.2, s.eave - 0.8, -0.6, q), (q * xe, y1, L - 0.8), 0.45, M.paint, "tube", square=False)
    t((-xe, y1, L - 0.8), (xe, y1, L - 0.8))
    t((-xe * 0.7, s.sill + 2.0, L - 0.8), (xe * 0.7, s.sill + 2.0, L - 0.8))
    m.box("trim", -s.W * 0.86, r.lo - 0.1, L - 0.7, s.W * 0.86, r.hi + 0.1, L, SATIN, name="lamp_panel", split=15)
    m.box("trim", -s.W * 0.42, s.sill + 1.0, L - 0.9, s.W * 0.42, s.sill + 2.8, L - 0.2, M.iron, name="bumper_beam")


# ---------------------------------------------------------------- taillights: t0 to t1 across, lo to hi, at the back

def lamps(fn):
    def f(m, r):
        for q in (-1, 1):
            fn(m, r, q, (r.t0 + r.t1) / 2, (r.lo + r.hi) / 2, (r.t1 - r.t0) / 2, (r.hi - r.lo) / 2, r.len)
    return f


def span(q, a, b):
    return sorted((q * a, q * b))


@lamps
def taillights_block(m, r, q, x, y, w, h, z):
    a, c = span(q, x - w, x + w)
    m.box("trim", a - 0.15, r.lo + 0.2, z - 0.5, c + 0.15, r.hi - 0.1, z + 0.2, M.black, name="taillight_housing")
    a, c = span(q, x - w * 0.2, x + w)
    m.box("lights", a, r.lo + 0.4, z - 0.2, c, r.hi - 0.3, z + 0.45, M.red, name="taillight")
    a, c = span(q, x - w, x - w * 0.25)
    m.box("lights", a, r.lo + 0.4, z - 0.2, c, y, z + 0.42, M.reverse, name="reverse_lamp")
    m.box("lights", a, y + 0.05, z - 0.2, c, r.hi - 0.3, z + 0.42, M.amber, name="turn_signal")
    P.signal(m, q, a, y + 0.05, z - 0.2, c, r.hi - 0.3, z + 0.42)


@lamps
def taillights_round(m, r, q, x, y, w, h, z):
    """Two rings each side, afterburner fashion."""
    R = min(w * 0.46, h * 0.92)
    for k, d in enumerate((-1, 1)):
        cx = q * (x + d * w * 0.5)
        m.ring("trim", (cx, y, z + 0.1), R - 0.05, R + 0.28, 0.4, 10, M.chrome, 2, "taillight_rim", "trim")
        P.roundel(m, "lights", (cx, y, z + 0.4), 2, 1, R, M.lens((214, 26, 26), core=(255, 120, 100)), "taillight")
        P.roundel(m, "lights", (cx, y, z + 0.5), 2, 1, R * 0.4, M.reverse if d < 0 else M.amber_plain, "reverse_lamp" if d < 0 else "turn_signal")
        if d > 0:
            P.signal(m, q, cx - R * 0.6, y - R * 0.6, z + 0.2, cx + R * 0.6, y + R * 0.6, z + 0.5)


def taillights_bar(m, r):
    """One thin line of light from side to side."""
    z, y = r.len, r.hi - 0.7
    m.box("trim", -r.t1 - 0.4, y - 0.7, z - 0.4, r.t1 + 0.4, y + 0.6, z + 0.25, M.flat((26, 27, 31), 0.02), name="taillight_housing", split=15)
    m.box("lights", -r.t1 - 0.2, y - 0.3, z - 0.2, r.t1 + 0.2, y + 0.25, z + 0.45, M.glow_red, name="light_strip", split=15)
    for q in (-1, 1):
        a, c = span(q, r.t0 + (r.t1 - r.t0) * 0.45, r.t1)
        m.box("lights", a, r.lo + 0.5, z - 0.2, c, y - 0.8, z + 0.35, M.red, name="taillight")
        a, c = span(q, r.t0, r.t0 + (r.t1 - r.t0) * 0.4)
        m.box("lights", a, r.lo + 0.5, z - 0.2, c, y - 0.8, z + 0.33, M.amber, name="turn_signal")
        P.signal(m, q, a, r.lo + 0.5, z - 0.2, c, y - 0.8, z + 0.33)


@lamps
def taillights_tall(m, r, q, x, y, w, h, z):
    """Upright stacks at the corners, on chrome."""
    a, c = span(q, x + w * 0.35, x + w)
    y0, y1 = r.lo - 1.0, r.hi + 0.3
    m.box("trim", a - 0.2, y0, z - 0.5, c + 0.2, y1, z + 0.35, M.chrome, name="taillight_housing")
    k = (y1 - y0 - 0.4) / 3
    for i, (mat, name) in enumerate(((M.reverse, "reverse_lamp"), (M.amber, "turn_signal"), (M.red, "taillight"))):
        lo = y0 + 0.2 + k * i
        m.box("lights", a, lo, z - 0.2, c, lo + k - 0.12, z + 0.6, mat, name=name)
        if i == 1:
            P.signal(m, q, a, lo, z - 0.2, c, lo + k - 0.12, z + 0.6)


@lamps
def taillights_fin(m, r, q, x, y, w, h, z):
    """Tail fins, each with a bullet lamp or two."""
    s, d = r.size, r.deck
    x1 = s.W - 1.6
    L = min(r.len * 0.7, 12.0)
    top = d + 3.6
    for dx in (-0.35, 0.35):
        m.panel("body", [(q * x1 + dx, d - 0.6, z - L), (q * x1 + dx, d - 0.6, z), (q * x1 + dx, top, z + 0.9)], M.paint, out=(dx, 0, 0), name="fin")
    m.rod("body", (q * x1, d - 0.5, z - L), (q * x1, top, z + 0.9), (0.3, 0.42), M.paint, "fin")
    m.panel("body", [(q * x1 - 0.42, d - 0.8, z), (q * x1 + 0.42, d - 0.8, z), (q * x1 + 0.42, top, z + 0.9), (q * x1 - 0.42, top, z + 0.9)], M.paint, out=(0, 0, 1), name="fin")
    for yy in (d + 0.4, d + 1.9):
        P.lathe(m, "lights", (q * x1, yy, z + 0.3), [(0.0, 0.7), (1.0, 0.55), (1.9, 0.1)], 8, M.lens((226, 28, 28), rim=False), "bullet_lamp")
    m.box("trim", *span(q, x - w, x + w)[:1], y - h * 0.45, z - 0.3, span(q, x - w, x + w)[1], y + h * 0.45, z + 0.2, M.chrome, name="taillight_housing")
    a, c = span(q, x - w + 0.25, x)
    m.box("lights", a, y - h * 0.3, z - 0.2, c, y + h * 0.3, z + 0.35, M.reverse, name="reverse_lamp")
    a, c = span(q, x + 0.1, x + w - 0.25)
    m.box("lights", a, y - h * 0.3, z - 0.2, c, y + h * 0.3, z + 0.35, M.amber, name="turn_signal")
    P.signal(m, q, a, y - h * 0.3, z - 0.2, c, y + h * 0.3, z + 0.35)


@lamps
def taillights_smoked(m, r, q, x, y, w, h, z):
    """Dark lenses with red hooks of light behind them."""
    a, c = span(q, x - w, x + w)
    m.box("trim", a, r.lo + 0.3, z - 0.4, c, r.hi - 0.2, z + 0.2, M.flat((30, 22, 24), 0.03), name="taillight_housing")
    y0, y1 = r.lo + 0.6, r.hi - 0.5
    for x0, x1, a0, a1 in ((x - w + 0.3, x + w - 0.3, y1 - 0.4, y1), (x + w - 0.7, x + w - 0.3, y0, y1), (x - w * 0.1, x + w - 0.3, y0, y0 + 0.4)):
        a, c = span(q, x0, x1)
        m.box("lights", a, a0, z, c, a1, z + 0.4, M.glow_red, name="light_strip")
    a, c = span(q, x - w + 0.4, x - w * 0.2)
    m.box("lights", a, y0, z, c, y0 + 0.5, z + 0.36, M.amber_plain, name="turn_signal")
    P.signal(m, q, a, y0, z, c, y0 + 0.5, z + 0.36)


@lamps
def taillights_trailer(m, r, q, x, y, w, h, z):
    """Whatever was in the box of spares: bare lamps, bolted on, one of them crooked."""
    m.box("trim", q * x - w * 0.7, y - h * 0.6, z - 0.2, q * x + w * 0.7, y + h * 0.6, z + 0.25, M.steel, rot=(0, 0, 5 if q > 0 else 0), name="lamp_bracket")
    for dx, mat in ((0.38, M.red), (-0.32, M.amber)):
        cx = q * (x + dx * w)
        P.tube(m, "trim", (cx, y, z + 0.2), (cx, y, z + 0.7), h * 0.52, M.black, 8, "lamp_body", "lampbody")
        P.roundel(m, "lights", (cx, y, z + 0.75), 2, 1, h * 0.44, mat, "taillight" if dx > 0 else "turn_signal")
        if dx < 0:
            P.signal(m, q, cx - h * 0.3, y - h * 0.3, z + 0.4, cx + h * 0.3, y + h * 0.3, z + 0.75)
    m.rod("trim", (q * x, y - h * 0.5, z + 0.1), (q * (x - w * 0.8), r.size.sill + 2.4, z - 0.1), 0.13, M.flat((206, 170, 40), 0.03), "wire")


# ---------------------------------------------------------------- back bumpers

def wrap(m, r, y0, y1, out, mat, bone="body", name="bumper", L=None, w=None, th=0.7):
    s, z = r.size, r.len
    a = s.W * 0.84 if w is None else w
    c = s.W + 0.25
    ze = r.axle + r.R + 0.4 if L is None else z - L
    m.box(bone, -a, y0, z + out - th, a, y1, z + out, mat, name=name, split=15)
    zc = z - 1.2
    ze = min(ze, zc - 0.3)
    for q in (-1, 1):
        m.panel(bone, [(q * a, y0, z + out), (q * a, y1, z + out), (q * c, y1, zc), (q * c, y0, zc)], mat, out=(q, 0, 1), name=name)
        m.panel(bone, [(q * c, y0, zc), (q * c, y1, zc), (q * c, y1, ze), (q * c, y0, ze)], mat, out=(q, 0, 0), name=name)
        for y, d in ((y0, -1), (y1, 1)):
            m.panel(bone, [(q * a, y, z + out), (q * c, y, zc), (q * c, y, ze), (q * (c - 1.6), y, ze), (q * (a - 0.6), y, z - 0.2)], mat, out=(0, d, 0), name=name)


def bumper_rear_chrome(m, r):
    s, z = r.size, r.len
    y = s.sill + 1.6
    wrap(m, r, y, y + 1.9, 1.2, M.chrome, "trim", L=3.4)
    for q in (-1, 1):
        m.box("trim", q * s.W * 0.42 - 0.5, y - 0.5, z + 0.9, q * s.W * 0.42 + 0.5, y + 2.5, z + 1.7, M.chrome, name="overrider")
        m.box("trim", q * s.W * 0.42 - 0.25, y, z + 1.6, q * s.W * 0.42 + 0.25, y + 2.0, z + 1.85, M.rubber, name="overrider")
        m.box("trim", q * s.W * 0.5 - 0.5, y + 0.4, z - 0.6, q * s.W * 0.5 + 0.5, y + 1.4, z + 0.8, M.iron, name="bumper_iron")
    P.plate(m, 1, y + 0.9, z + 1.5)


def bumper_rear_smooth(m, r):
    s, z = r.size, r.len
    y0, y1 = s.sill - 0.2, s.sill + 3.7
    wrap(m, r, y0, y1, 0.7, M.paint)
    m.box("trim", -s.W * 0.62, y0 + 0.1, z + 0.4, s.W * 0.62, y0 + 1.1, z + 0.85, M.black, name="valance", split=15)
    for q in (-1, 1):
        a, c = span(q, s.W * 0.62, s.W * 0.8)
        m.box("lights", a, y0 + 1.6, z + 0.4, c, y0 + 2.1, z + 0.85, M.red, name="reflector")
    P.plate(m, 1, y0 + 2.4, z + 1.05)


def bumper_rear_sport(m, r):
    """With a finned carbon diffuser."""
    s, z = r.size, r.len
    y0, y1 = s.sill + 0.8, s.sill + 3.8
    wrap(m, r, y0, y1, 0.8, M.paint)
    m.panel("trim", [(-s.W * 0.66, s.sill - 0.8, z - 3.4), (s.W * 0.66, s.sill - 0.8, z - 3.4), (s.W * 0.66, y0 + 0.6, z + 1.0), (-s.W * 0.66, y0 + 0.6, z + 1.0)], CARBON, out=(0, -0.6, 1), name="diffuser")
    for i in range(5):
        x = s.W * (-0.5 + 0.25 * i)
        m.panel("trim", [(x, s.sill - 1.0, z - 2.6), (x, s.sill - 1.0, z + 1.6), (x, y0 + 0.6, z + 1.4), (x, y0 + 0.6, z - 0.4)], M.plastic, out=(1, 0, 0), name="diffuser_fin", back=M.plastic)
    m.box("lights", -0.8, y0 + 0.1, z + 0.6, 0.8, y0 + 0.7, z + 1.1, M.glow_red, name="rain_light")
    P.plate(m, 1, y1 - 1.3, z + 1.15)


def bumper_rear_steel(m, r):
    """Square steel with a tow ball, steps and hooks."""
    s, z = r.size, r.len
    y = s.sill + 0.8
    m.box("trim", -s.W - 0.2, y, z + 0.1, s.W + 0.2, y + 2.4, z + 2.0, {"*": M.flat((44, 45, 49), 0.09), "up": M.tread_plate((110, 113, 119))}, name="steel_bumper", split=15)
    m.box("trim", -1.2, y - 0.8, z - 0.6, 1.2, y + 0.4, z + 2.8, M.iron, name="hitch")
    P.tube(m, "trim", (0, y + 0.4, z + 2.3), (0, y + 0.9, z + 2.3), 0.3, M.chrome, 8, "tow_ball", "ball0")
    P.tube(m, "trim", (0, y + 0.9, z + 2.3), (0, y + 1.7, z + 2.3), 0.62, M.chrome, 8, "tow_ball", "ball1")
    for q in (-1, 1):
        P.tow_hook(m, q * s.W * 0.6, y + 0.6, z + 2.5, M.flat((206, 40, 36), 0.05))
        m.box("lights", q * s.W * 0.84 - 0.8, y + 0.7, z + 1.9, q * s.W * 0.84 + 0.8, y + 1.6, z + 2.2, M.red, name="reflector")
    P.plate(m, 1, y + 1.2, z + 2.2, x=-s.W * 0.32, frame=False)


def bumper_rear_tube(m, r):
    s, z = r.size, r.len
    steel = M.brushed((186, 189, 196))
    for y, w, o in ((s.sill + 0.9, 0.62, 1.0), (s.sill + 3.3, 0.72, 1.7)):
        m.rod("trim", (-s.W * w, y, z + o), (s.W * w, y, z + o), 0.5, steel, "tube_bumper", square=False)
        for q in (-1, 1):
            m.rod("trim", (q * s.W * w, y, z + o), (q * (s.W - 0.2), y, z - 1.6), 0.5, steel, "tube_bumper", square=False)
    for q in (-1, 1):
        m.rod("trim", (q * s.W * 0.4, s.sill + 0.9, z + 1.0), (q * s.W * 0.44, s.sill + 3.3, z + 1.7), 0.4, steel, "tube_bumper", square=False)
        m.rod("trim", (q * s.W * 0.4, s.sill + 1.8, z - 0.4), (q * s.W * 0.4, s.sill + 1.0, z + 1.0), 0.4, M.black, "tube_bumper")
    P.plate(m, 1, s.sill + 2.1, z + 1.8)


def bumper_rear_split(m, r):
    """Quarter bumpers and a painted pan."""
    s, z = r.size, r.len
    wrap(m, r, s.sill, s.sill + 3.6, 0.3, M.paint)
    y = s.sill + 1.7
    for q in (-1, 1):
        a, c = span(q, s.W * 0.46, s.W * 0.86)
        m.box("trim", a, y, z + 0.3, c, y + 1.4, z + 1.2, M.chrome, name="quarter_bumper")
        m.panel("trim", [(q * s.W * 0.86, y, z + 1.2), (q * s.W * 0.86, y + 1.4, z + 1.2), (q * (s.W + 0.4), y + 1.4, z - 1.8), (q * (s.W + 0.4), y, z - 1.8)], M.chrome, out=(q, 0, 1), name="quarter_bumper")
    P.plate(m, 1, y + 0.5, z + 0.75)


PARTS = {k: ("rear", v) for k, v in dict(globals()).items() if k.split("_")[0] in ("rear", "taillights") and callable(v)}
PARTS |= {k: ("rear", v) for k, v in dict(globals()).items() if k.startswith("bumper_rear_") and callable(v)}
