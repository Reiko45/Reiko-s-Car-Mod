"""Custom cars' seats, one to a person; zero is the hips of whoever's in it, and they face -z. What's upholstered on them can be covered
again (see covers.py)."""
import math

import numpy as np

import mats as M
import parts as P
from covers import INSERT, MAIN, THREAD, hide
from custom_front import CARBON

RAIL = M.flat((30, 31, 34), 0.05)
BELT = M.flat((38, 39, 42), 0.08, edged=False)


def quad(m, pts, mat, out, along=None, name="", bone="trim"):
    """A four-cornered piece, in two if it isn't flat."""
    pts = np.array(pts, float)
    n = np.cross(pts[2] - pts[0], pts[3] - pts[1])
    if np.linalg.norm(n) < 1e-6:
        return
    off = np.abs((pts - pts.mean(0)) @ (n / np.linalg.norm(n))).max()
    if off < 0.12:
        m.panel(bone, pts, mat, out=out, along=along, name=name, grow=0.15 + off)
    else:
        m.panel(bone, pts[[0, 1, 2]], mat, out=out, along=along, name=name)
        m.panel(bone, pts[[0, 2, 3]], mat, out=out, along=along, name=name)


def skin(m, rows, mats, up, name, bone="trim", ends=(None, None)):
    """A cushion: `rows` are (t, [(x, d), ...]) from its middle outward and round the back, along y with d back (a seat's back), or along
    z with d up (what's sat on). `mats` is one for each band between points; one that's a function of how far down the row is from
    the first is asked for it, so a pattern runs on from row to row. The first and last points are in the middle."""
    at = (lambda t, x, d: (x, t, d)) if up else (lambda t, x, d: (x, d, t))
    top = rows[-1][0]
    mid = [np.mean([d for _, d in pts]) for _, pts in rows]
    for i, ((t0, p), (t1, q)) in enumerate(zip(rows, rows[1:])):
        core = np.array(at((t0 + t1) / 2, 0, (mid[i] + mid[i + 1]) / 2))
        for j in range(len(p) - 1):
            mat = mats[j]
            if mat is None:
                continue
            if getattr(mat, "runs", False):
                mat = mat(top - t1)
            a, b, c, d = at(t0, *p[j]), at(t0, *p[j + 1]), at(t1, *q[j + 1]), at(t1, *q[j])
            if p[j][0] == 0 and q[j][0] == 0 or p[j + 1][0] == 0 and q[j + 1][0] == 0:  # across the middle, in one piece
                k = 1 if p[j][0] == 0 else 0
                e, f = (b, c) if k else (a, d)
                pts = [(-e[0],) + tuple(e[1:]), e, f, (-f[0],) + tuple(f[1:])]
                quad(m, pts, mat, np.mean(pts, 0) - core, (1, 0, 0), name, bone)
                continue
            for s in (1, -1):
                pts = np.array([a, b, c, d]) * [s, 1, 1]
                quad(m, pts, mat, pts.mean(0) - core * [1, 1, 1], None, name, bone)
    for (t, pts), mat, way in ((rows[0], ends[0], -1), (rows[-1], ends[1], 1)):
        if mat is not None:
            for (x0, d0), (x1, d1) in zip(pts, pts[1:]):
                for s in (1, -1):
                    m.panel(bone, [at(t, 0, np.mean([d for _, d in pts])), at(t, s * x0, d0), at(t, s * x1, d1)], mat, out=at(way, 0, 0) if up else (0, 0, way), name=name)


def runs(zone=INSERT, **k):
    """An insert's material that runs on from one row of a cushion to the next."""
    def f(down):
        base = hide(zone, **k)

        def g(F, rgba):
            base(F, rgba)

        def cover(F):
            out = base.cover(F)
            out[..., 2] = np.clip(out[..., 2].astype(int) + int(round(down * 4)), 0, 255)
            return out
        g.cover = cover
        return g
    f.runs = True
    return f


HIDE, SIDE, EDGE = hide(MAIN, puff=0.10), hide(MAIN, tops=True), hide(MAIN)
PIPING = hide(THREAD)


def back(m, rows, z1=2.6, shell=None, rake=12.0, insert=None, roll=None, name="seat_back", top=None, foot=None):
    """A seat's back: rows are (y, half the insert's width, half the seat's, how far its bolsters stand out, how far back the insert is)."""
    out = []
    for y, wi, w, crest, z in rows:
        out.append((y, [(0, z), (wi, z), (wi + (w - wi) * 0.52, z - crest), (w, z - crest * 0.5), (w, z1 - 0.5), (w - 0.6, z1), (0, z1)]))
    roll = roll or HIDE
    with m.placed((rake, 0, 0), (0, -0.6, 1.8)):
        skin(m, out, [insert or runs(), roll, roll, shell or SIDE, shell or EDGE, shell or SIDE], True, name, ends=(foot, top or shell or EDGE))
    return out


def cushion(m, rows, y0=-1.9, under=None, insert=None, roll=None, side=None, name="seat", front=None):
    """What's sat on: rows are (z, half the insert's width, half the seat's, how far its bolsters stand up, how high the insert is), from
    the front."""
    out = []
    for z, wi, w, crest, y in rows:
        out.append((z, [(0, y), (wi, y), (wi + (w - wi) * 0.52, y + crest), (w, y + crest * 0.5), (w - 0.1, y0), (0, y0)]))
    roll = roll or HIDE
    skin(m, out, [insert or runs(), roll, roll, side or SIDE, under], False, name, ends=(front or side or EDGE, None))


def rails(m, w=2.9, y=-3.0, top=-1.8):
    m.box("trim", -w, y, -3.4, w, top, 1.6, RAIL, name="seat_frame")
    for q in (-1, 1):
        m.box("trim", q * w - 0.35, y, -4.3, q * w + 0.35, y + 0.5, 2.6, M.steel, name="seat_rail")


def belt(m, x, y0=1.6, y1=11.0, z=2.7, rake=12.0):
    with m.placed((rake, 0, 0), (0, -0.6, 1.8)):
        m.box("trim", x - 0.4, y0, z, x + 0.4, y1, z + 0.15, BELT, name="belt")
        m.box("trim", x - 0.5, y1 - 0.4, z - 0.6, x + 0.5, y1 + 0.4, z + 0.2, M.plastic, name="belt_guide")


def headrest(m, y, w=2.1, h=2.7, z0=0.7, z1=2.3, rake=12.0, posts=True, insert=None):
    """A pillow on two posts."""
    with m.placed((rake, 0, 0), (0, -0.6, 1.8)):
        if posts:
            for q in (-1, 1):
                m.box("trim", q * 1.1 - 0.18, y - 1.2, 1.4, q * 1.1 + 0.18, y + 0.2, 1.76, M.chrome, name="headrest_post", share="post")
        mid = (z0 + z1) / 2
        rows = [(y, w - 0.5, mid - 0.4, mid + 0.4), (y + 0.5, w, z0, z1), (y + h - 0.6, w, z0, z1), (y + h, w - 0.6, mid - 0.4, mid + 0.4)]
        skin(m, [(t, [(0, a), (x - 0.4, a), (x, a + 0.4), (x, b - 0.3), (0, b)]) for t, x, a, b in rows],
             [insert or runs(), EDGE, EDGE, EDGE], True, "headrest", ends=(EDGE, EDGE))


def armrest(m, x, y=3.0, z0=-3.4, z1=2.0, mat=None):
    m.box("trim", x - 0.5, y, z0, x + 0.5, y + 0.85, z1, mat or SIDE, name="armrest")
    m.box("trim", x - 0.42, y + 0.2, z0 - 0.3, x + 0.42, y + 0.7, z0, EDGE, name="armrest")


def harness(m, mat, y1=10.6, z=1.0, rake=14.0, x=1.35, lap=True, buckle=M.steel):
    """A racing harness, done up: straps down from the shoulders to a buckle, and across the hips."""
    with m.placed((rake, 0, 0), (0, -0.6, 1.8)):
        for q in (-1, 1):
            m.panel("trim", [(q * (x - 0.42), y1, z), (q * (x + 0.42), y1, z), (q * 0.85, 2.6, z - 0.5), (q * 0.15, 2.6, z - 0.5)], mat, out=(0, 0, -1), name="harness")
            m.box("trim", q * x - 0.55, y1 - 3.2, z - 0.3, q * x + 0.55, y1 - 2.4, z + 0.05, M.steel, name="harness_slide", share="slide")
        P.tube(m, "trim", (0, 2.4, z - 0.4), (0, 2.4, z - 0.95), 0.75, buckle, 8, "harness_buckle", "buckle")
    if lap:
        for q in (-1, 1):
            m.panel("trim", [(q * 0.4, 2.0, 0.1), (q * 0.4, 1.3, -0.2), (q * 3.0, 0.7, 0.9), (q * 3.0, 1.5, 1.2)], mat, out=(0, 0.6, -1), name="harness")


# ---------------------------------------------------------------- the ones that have always been here

def seat_cloth(m):
    rails(m)
    cushion(m, [(-4.6, 2.2, 3.2, 0.1, -0.9), (-4.0, 2.4, 3.6, 0.4, -0.1), (-1.0, 2.4, 3.7, 0.5, -0.3), (1.9, 2.3, 3.5, 0.5, -0.1)])
    back(m, [(-0.8, 2.3, 3.4, 0.5, 1.4), (1.2, 2.4, 3.6, 0.8, 1.1), (4.5, 2.4, 3.6, 0.9, 1.0), (8.4, 2.4, 3.5, 0.7, 1.3), (10.2, 2.1, 3.1, 0.3, 1.5), (10.9, 1.7, 2.4, 0.0, 1.8)])
    headrest(m, 11.7)
    belt(m, -3.4)


def seat_leather(m):
    """Stitched and bolstered, with a badge pressed into the headrest."""
    rails(m)
    cushion(m, [(-4.8, 2.3, 3.3, 0.1, -0.9), (-4.2, 2.6, 3.8, 0.5, 0.0), (-1.0, 2.5, 3.9, 0.7, -0.2), (1.9, 2.4, 3.6, 0.6, -0.1)])
    back(m, [(-0.8, 2.4, 3.5, 0.6, 1.4), (1.2, 2.5, 3.8, 1.0, 1.0), (4.5, 2.5, 3.8, 1.1, 0.9), (8.6, 2.5, 3.7, 0.9, 1.2), (10.4, 2.2, 3.3, 0.4, 1.5), (11.2, 1.8, 2.6, 0.0, 1.8)])
    headrest(m, 12.0, 2.3, 2.9)
    with m.placed((12, 0, 0), (0, -0.6, 1.8)):
        P.roundel(m, "trim", (0, 13.4, 2.36), 2, 1, 0.6, M.chrome, "badge")
    for q in (-1, 1):
        armrest(m, q * 4.15)
    belt(m, -3.5)


RED = M.flat((186, 34, 36), 0.05, edged=False)
YELLOW = M.flat((240, 196, 30), 0.05, edged=False)


def seat_race(m):
    """A shell with a harness."""
    rails(m, 2.7)
    cushion(m, [(-4.7, 2.3, 3.4, 0.2, -0.7), (-4.0, 2.4, 3.7, 1.0, 0.0), (-1.0, 2.3, 3.8, 1.6, -0.3), (1.9, 2.3, 3.6, 1.5, -0.2)], side=CARBON, roll=CARBON)
    back(m, [(-0.8, 2.2, 3.5, 1.2, 1.4), (1.4, 2.3, 3.8, 1.7, 1.2), (5.0, 2.1, 3.5, 1.5, 1.1), (7.0, 2.3, 3.8, 1.6, 1.2), (9.6, 2.5, 4.1, 1.7, 1.3), (11.2, 1.9, 3.1, 0.7, 1.5), (12.0, 1.8, 2.7, 0.5, 1.5), (14.0, 1.7, 2.5, 0.5, 1.4), (14.8, 1.3, 1.9, 0.0, 1.7)],
         shell=CARBON, rake=14, roll=CARBON)
    harness(m, YELLOW)
    with m.placed((14, 0, 0), (0, -0.6, 1.8)):
        for q in (-1, 1):
            m.box("trim", q * 1.35 - 0.6, 10.9, 1.05, q * 1.35 + 0.6, 11.5, 2.75, M.black, name="harness_slot", share="slot")


def seat_tuck(m):
    """Low-backed, buttoned and pleated, with chrome piping."""
    rails(m, 3.2)
    cushion(m, [(-4.7, 3.1, 3.9, 0.0, -0.8), (-4.2, 3.4, 4.3, 0.2, 0.1), (-1.0, 3.4, 4.4, 0.2, 0.0), (2.0, 3.3, 4.2, 0.2, 0.0)])
    back(m, [(-0.8, 3.2, 4.1, 0.2, 1.3), (1.5, 3.4, 4.4, 0.4, 1.0), (5.5, 3.4, 4.4, 0.4, 1.0), (8.2, 3.1, 4.0, 0.2, 1.3), (9.3, 2.4, 3.1, 0.0, 1.8)], rake=14, z1=2.9)
    m.box("trim", -4.2, -1.1, -4.95, 4.2, -0.8, -4.65, M.chrome, name="seat_trim")
    with m.placed((14, 0, 0), (0, -0.6, 1.8)):
        for q in (-1, 1):
            m.rod("trim", (q * 4.42, 0.4, 2.3), (q * 4.42, 7.0, 2.3), 0.16, M.chrome, "seat_trim")


def seat_crate(m):
    """An actual crate, with a blanket on it."""
    slats = M.on(M.wood((156, 116, 72)), M.slats((112, 80, 46), (164, 124, 78), 1.25, 0.25))
    m.box("trim", -3.4, -3.0, -4.0, 3.4, -0.6, 2.2, slats, name="crate")
    m.box("trim", -3.7, -0.6, -4.2, 3.7, 0.0, 2.4, {"*": hide(INSERT), "up": hide(INSERT)}, name="blanket")
    m.panel("trim", [(-3.0, -0.1, -4.26), (1.2, -0.1, -4.26), (1.0, -2.3, -4.4), (-2.8, -1.9, -4.4)], hide(INSERT), out=(0, 0, -1), name="blanket")
    m.box("trim", -3.4, 0.0, 1.8, 3.4, 7.6, 2.8, slats, rot=(10, 0, 0), pivot=(0, 0, 2.2), name="crate_back")


# ---------------------------------------------------------------- and buckets

def seat_sport(m):
    """One piece from hips to head, deep at the sides, with holes for a harness and a hoop of piping."""
    rails(m)
    cushion(m, [(-4.9, 2.1, 3.4, 0.2, -0.9), (-4.2, 2.3, 3.8, 0.9, 0.0), (-1.0, 2.2, 3.9, 1.5, -0.3), (1.9, 2.2, 3.7, 1.3, -0.1)], roll=hide(MAIN, puff=0.10, tops=True))
    back(m, [(-0.8, 2.2, 3.5, 1.1, 1.4), (1.2, 2.3, 3.9, 1.8, 1.0), (4.4, 2.1, 3.7, 1.9, 0.8), (7.0, 2.3, 3.8, 1.5, 1.0), (9.2, 2.4, 3.9, 1.3, 1.2), (10.8, 1.9, 3.0, 0.6, 1.4), (11.6, 1.7, 2.6, 0.4, 1.4), (13.8, 1.7, 2.5, 0.4, 1.2), (14.6, 1.3, 1.9, 0.0, 1.6)],
         roll=hide(MAIN, puff=0.10, tops=True), rake=13)
    with m.placed((13, 0, 0), (0, -0.6, 1.8)):
        for q in (-1, 1):
            m.box("trim", q * 1.2 - 0.62, 10.5, 0.95, q * 1.2 + 0.62, 11.3, 2.7, {"*": M.plastic, "north": M.black}, name="harness_slot", share="slot")
        m.box("trim", -1.0, 6.6, 2.62, 1.0, 7.4, 2.76, M.chrome, name="badge")
    P.tube(m, "trim", (3.8, 0.0, 1.7), (4.35, 0.0, 1.7), 0.9, M.plastic, 8, "recliner", "recliner")
    belt(m, -3.5, rake=13)


def seat_rally(m):
    """A deep carbon shell with a wing either side of your head, on side plates full of holes."""
    plate = M.on(M.brushed((150, 153, 160)), M.dots((34, 35, 38), [(i / 5, 0.5) for i in range(1, 5)], 0.42))
    for q in (-1, 1):
        m.box("trim", q * 3.9 - 0.15, -3.0, -3.6, q * 3.9 + 0.15, -0.6, 2.4, plate, name="side_plate")
    m.box("trim", -3.8, -3.0, -3.2, 3.8, -2.5, 2.0, RAIL, name="seat_frame")
    cushion(m, [(-5.2, 2.2, 3.4, 0.4, -0.5), (-4.4, 2.3, 3.7, 1.5, 0.1), (-1.0, 2.2, 3.7, 2.3, -0.4), (1.9, 2.2, 3.6, 2.2, -0.2)], side=CARBON, roll=CARBON)
    back(m, [(-0.8, 2.1, 3.5, 1.9, 1.4), (1.6, 2.2, 3.7, 2.4, 1.2), (4.8, 2.0, 3.5, 1.7, 1.1), (6.8, 2.2, 3.9, 2.2, 1.2), (9.4, 2.4, 4.2, 2.6, 1.3), (10.6, 2.1, 3.6, 1.6, 1.4), (11.4, 1.9, 3.3, 1.4, 1.5)], shell=CARBON, rake=14, roll=CARBON, z1=2.8)
    with m.placed((14, 0, 0), (0, -0.6, 1.8)):
        # The head's part: a pad, and the wings, lined.
        m.box("trim", -2.5, 11.3, 1.5, 2.5, 15.2, 2.8, {"*": CARBON, "north": hide(INSERT)}, name="headrest")
        for q in (-1, 1):
            out, inn = ("east", "west") if q > 0 else ("west", "east")
            m.box("trim", q * 2.75 - 0.35, 11.5, -2.0, q * 2.75 + 0.35, 14.9, 2.8, {"*": CARBON, inn: hide(INSERT)}, rot=(0, q * 9, 0), pivot=(q * 2.75, 13, 2.6), name="head_wing")
            m.box("trim", q * 1.35 - 0.6, 10.5, 1.1, q * 1.35 + 0.6, 11.2, 2.9, M.black, name="harness_slot", share="slot")
    harness(m, RED, 10.4, 0.95)


def seat_lowback(m):
    """A little round-backed bucket off a hot rod, piped, with a chrome strip round its shell."""
    rails(m, 2.4)
    cushion(m, [(-4.5, 2.2, 3.1, 0.1, -0.9), (-3.9, 2.6, 3.7, 0.5, 0.1), (-1.0, 2.7, 3.9, 0.8, -0.1), (1.9, 2.5, 3.7, 0.9, 0.0)])
    back(m, [(-0.8, 2.5, 3.7, 1.0, 1.2), (1.2, 2.7, 4.0, 1.3, 1.0), (3.8, 2.7, 3.9, 1.1, 1.0), (6.0, 2.4, 3.4, 0.6, 1.2), (7.5, 1.7, 2.4, 0.1, 1.6), (8.0, 1.0, 1.5, 0.0, 1.9)], rake=16, z1=2.8)
    with m.placed((16, 0, 0), (0, -0.6, 1.8)):
        hoop = [(3.95, -0.4), (4.1, 1.2), (4.0, 3.8), (3.5, 6.0), (2.5, 7.6), (1.5, 8.15), (0, 8.3)]
        for (x0, y0), (x1, y1) in zip(hoop, hoop[1:]):
            for q in (-1, 1):
                m.rod("trim", (q * x0, y0, 2.35), (q * x1, y1, 2.35), 0.17, M.chrome, "seat_trim")


def seat_bomber(m):
    """Riveted aluminum out of a warplane, drilled for lightness, with a strapped-on pad."""
    holes = [(x, y) for y in (0.18, 0.36, 0.54, 0.72) for x in (0.24, 0.5, 0.76)]
    alu = M.brushed((176, 180, 186), 0.07)
    drilled = M.on(alu, M.dots((26, 27, 30), holes, 0.42))
    for q in (-1, 1):
        m.rod("trim", (q * 2.9, -3.0, -3.4), (q * 2.9, -1.4, -2.4), 0.3, M.steel, "seat_leg")
        m.rod("trim", (q * 2.9, -3.0, 2.0), (q * 2.9, -1.4, 1.2), 0.3, M.steel, "seat_leg")
    m.box("trim", -3.5, -1.5, -4.3, 3.5, -1.1, 2.0, alu, name="seat_pan")
    m.rod("trim", (-3.5, -1.3, -4.4), (3.5, -1.3, -4.4), 0.32, M.chrome, "seat_roll", square=False)
    for q in (-1, 1):
        m.panel("trim", [(q * 3.5, -1.3, -4.3), (q * 3.5, -1.3, 2.4), (q * 3.75, 2.4, 2.4), (q * 3.75, 1.6, 0.4), (q * 3.6, -0.2, -3.6)], alu, out=(q, 0, 0), back=alu, name="seat_side")
        for z in (-3.0, -1.4, 0.2, 1.6):
            m.box("trim", q * 3.55 - 0.16, -1.0, z - 0.16, q * 3.55 + 0.2, -0.68, z + 0.16, M.steel, name="rivet", share="rivet")
    with m.placed((14, 0, 0), (0, -0.6, 1.8)):
        rows = [(-0.8, 3.5), (2.0, 3.8), (7.0, 3.8), (9.4, 3.1), (10.6, 1.9)]
        skin(m, [(y, [(0, 1.9), (w, 1.9), (w, 2.3), (0, 2.3)]) for y, w in rows], [alu, alu, alu], True, "seat_back", ends=(None, alu))
        m.panel("trim", [(-3.2, 1.0, 2.42), (3.2, 1.0, 2.42), (3.2, 8.2, 2.42), (-3.2, 8.2, 2.42)], drilled, out=(0, 0, 1), name="seat_back")
        for y, w in ((-0.2, 3.3), (2.2, 3.55), (4.6, 3.55), (7.0, 3.5)):
            for q in (-1, 1):
                m.box("trim", q * w - 0.16, y - 0.16, 1.7, q * w + 0.16, y + 0.16, 1.95, M.steel, name="rivet", share="rivet")
        rows = [(0.2, 2.2, 1.6), (0.9, 2.7, 1.1), (6.6, 2.7, 1.1), (8.4, 2.1, 1.3), (8.9, 1.5, 1.7)]
        skin(m, [(y, [(0, z), (w - 0.5, z), (w, z + 0.4), (w, 1.9)]) for y, w, z in rows], [runs(), EDGE, EDGE], True, "seat_pad", ends=(EDGE, EDGE))
        for y in (2.0, 6.0):
            m.box("trim", -3.85, y - 0.35, 0.95, 3.85, y + 0.35, 2.36, {"north": M.leather((84, 52, 30)), "east": M.leather((84, 52, 30)), "west": M.leather((84, 52, 30))}, name="strap", only=["north", "east", "west"])
            m.box("trim", 1.0, y - 0.5, 0.8, 1.9, y + 0.5, 1.0, M.gold, name="strap_buckle", share="sbuckle")
    rows = [(-4.0, 2.4, -0.7), (-3.4, 3.0, 0.0), (0.8, 3.0, 0.0), (1.6, 2.7, -0.3)]
    skin(m, [(z, [(0, y), (w - 0.5, y), (w, y - 0.4), (w, -1.1)]) for z, w, y in rows], [runs(), EDGE, EDGE], False, "seat_pad", ends=(EDGE, None))


def seat_captain(m):
    """An armchair, on a post that turns."""
    P.tube(m, "trim", (0, -3.0, -0.8), (0, -1.6, -0.8), 1.6, M.chrome, 10, "seat_post", "post")
    m.box("trim", -3.2, -2.2, -3.6, 3.2, -1.7, 1.8, RAIL, name="seat_frame")
    cushion(m, [(-5.0, 2.8, 3.8, 0.0, -0.8), (-4.4, 3.1, 4.2, 0.4, 0.2), (-1.0, 3.1, 4.3, 0.5, 0.1), (2.0, 3.0, 4.1, 0.4, 0.1)], y0=-1.8)
    back(m, [(-0.8, 2.8, 3.9, 0.4, 1.2), (1.4, 3.0, 4.2, 0.8, 0.8), (5.0, 3.0, 4.2, 0.8, 0.7), (9.0, 3.0, 4.2, 1.1, 0.8), (11.4, 2.9, 4.1, 1.2, 0.9), (12.8, 2.5, 3.6, 0.6, 1.1), (13.8, 1.8, 2.6, 0.0, 1.7)], z1=3.1)
    for q in (-1, 1):
        x = q * 4.15
        m.box("trim", x - 0.55, 2.6, -3.6, x + 0.55, 3.7, 2.2, hide(MAIN, puff=0.1, tops=True), name="armrest")
        m.box("trim", x - 0.45, 2.8, -4.1, x + 0.45, 3.5, -3.6, M.wood((122, 74, 40)), name="armrest")
        m.rod("trim", (x, 0.2, -2.4), (x, 2.7, -2.4), 0.24, M.chrome, "armrest_post")
        m.rod("trim", (x, 0.2, 1.0), (x, 2.7, 1.0), 0.24, M.chrome, "armrest_post")
    belt(m, -3.9, z=3.15)


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.startswith("seat_") and callable(v)}
