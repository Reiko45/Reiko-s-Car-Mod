"""What a crash is survived with: seat belts, and airbags.

A set of belts goes on every seat there is, and is made for one on the left (the other side's turned over): zero's where the seat's is, on
the cushion, with -x out toward the door. The game draws a belt across whoever has it on (see `BeltLayer`), so these are what's left
showing without one: the reel on the floor, the ring on the pillar, and the buckle. Airbags show as the box that sets them off, low down
in front of whoever's beside the driver; zero's the middle of its foot, looking back.
"""
import custom_dims as D
import mats as M
import parts as P

WEB = M.flat((38, 40, 46), 0.05, edged=False)
RED = M.flat((186, 34, 36), 0.05, edged=False)
BLACK = M.flat((26, 27, 30), 0.04)
GREY = M.flat((92, 95, 101), 0.04)
YELLOW = M.flat((246, 200, 32), 0.03)
BUTTON = M.flat((214, 38, 34), 0.0, edged=False)


def buckle(m, x, web=BLACK):
    """On its stalk, by your hip."""
    m.box("trim", x - 0.2, -1.4, 0.2, x + 0.2, 1.0, 0.9, web, rot=(-14, 0, 0), pivot=(x, -1.4, 0.5), name="belt_stalk")
    m.box("trim", x - 0.36, 0.7, -0.36, x + 0.36, 2.3, 0.5, BLACK, rot=(-14, 0, 0), pivot=(x, 0.7, 0.2), name="belt_buckle")
    m.box("trim", x - 0.26, 2.25, -0.26, x + 0.26, 2.42, 0.4, BUTTON, rot=(-14, 0, 0), pivot=(x, 0.7, 0.2), name="belt_button")


def three_point(m, tight):
    x = -4.45
    # The reel at the bottom of the pillar, and the webbing up to its ring and hanging back down, with the tongue on it.
    m.box("trim", x - 0.55, -2.6, 2.0, x + 0.55, -0.6, 3.5, GREY if tight else BLACK, name="belt_reel")
    if tight:
        P.tube(m, "trim", (x, -1.6, 1.0), (x, -1.6, 2.0), 0.5, M.chrome, 10, "belt_charge", "bch")
        m.box("trim", x - 0.3, -0.62, 2.4, x + 0.3, -0.42, 3.1, YELLOW, name="belt_plug")
    m.box("trim", x - 0.1, -0.6, 2.35, x + 0.06, 12.4, 3.15, WEB, name="belt_web")
    m.box("trim", x + 0.1, 3.2, 2.3, x + 0.24, 12.4, 3.0, WEB, name="belt_web")
    m.box("trim", x - 0.3, 12.0, 2.1, x + 0.42, 13.2, 3.4, M.chrome if tight else BLACK, name="belt_ring")
    m.box("trim", x + 0.02, 5.0, 2.05, x + 0.34, 6.7, 3.2, M.chrome, name="belt_tongue")
    buckle(m, 3.95)


def belts_three(m):
    three_point(m, False)


def belts_tension(m):
    """With a charge on each reel that winds it in."""
    three_point(m, True)


def belts_harness(m):
    """Four straps to a turn-buckle, thrown back over the seat out of the way."""
    with m.placed((13, 0, 0), (0, -0.6, 1.8)):
        for q in (-1, 1):
            m.box("trim", q * 1.7 - 0.5, 5.6, 0.62, q * 1.7 + 0.5, 11.9, 0.8, RED, name="harness")
            m.box("trim", q * 1.7 - 0.5, 11.8, 0.62, q * 1.7 + 0.5, 12.0, 3.3, RED, name="harness")
            m.box("trim", q * 1.7 - 0.64, 8.6, 0.5, q * 1.7 + 0.64, 9.5, 0.84, M.chrome, name="harness_slide", share="hslide")
            m.box("trim", q * 1.7 - 0.3, 4.9, 0.56, q * 1.7 + 0.3, 5.7, 0.8, M.chrome, name="harness_tongue", share="htongue")
    for q in (-1, 1):
        m.box("trim", q * 3.95 - 0.12, -1.6, -0.6, q * 3.95 + 0.12, 1.5, 0.4, RED, name="harness")
        m.box("trim", q * 3.95 - 0.24, 1.3, -0.5, q * 3.95 + 0.24, 2.1, 0.3, M.chrome, name="harness_tongue", share="htongue2")
    P.tube(m, "trim", (0, 0.42, -2.6), (0, 0.72, -2.6), 0.85, M.steel, 10, "harness_buckle", "hbuckle")
    m.box("trim", -0.2, 0.7, -3.3, 0.2, 0.86, -1.9, BUTTON, name="harness_lever")


def brain(m, w, h, bags):
    """The box that decides, with a yellow plug for each bag, and what's printed on it."""
    m.box("trim", -w / 2, 0.0, -2.4, w / 2, h, 0.0, M.flat((150, 153, 158), 0.05), name="airbag_box")
    for q in (-1, 1):
        m.box("trim", q * (w / 2 + 0.3) - 0.3, 0.0, -1.8, q * (w / 2 + 0.3) + 0.3, 0.3, -0.6, M.steel, name="airbag_foot", share="abfoot")

    def label(F, rgba):
        rgba[..., :3] = (244, 226, 60)
        rgba[(abs(F.y - h * 0.5) < 0.12) & (abs(F.x) < w * 0.3), :3] = (30, 30, 34)
        rgba[(abs(F.y - h * 0.24) < 0.08) & (abs(F.x) < w * 0.22), :3] = (30, 30, 34)
    m.box("trim", -w * 0.34, h * 0.12, 0.0, w * 0.34, h * 0.72, 0.06, label, name="airbag_label")
    for i in range(bags):
        x = (i - (bags - 1) / 2) * 0.95
        m.box("trim", x - 0.34, h, -1.5, x + 0.34, h + 0.62, -0.7, YELLOW, name="airbag_plug", share="abplug")
        m.box("trim", x - 0.12, h + 0.6, -1.25, x + 0.12, h + 1.5, -0.95, YELLOW, name="airbag_wire", share="abwire")


def folded(m, x0, x1, y0, y1):
    """A bag, folded up behind its cover."""
    m.box("trim", x0, y0, -1.6, x1, y1, 0.2, BLACK, name="airbag_cover")
    n = 5
    for i in range(n):
        y = y0 + (y1 - y0) * (i + 0.5) / n
        m.box("trim", x0 + 0.3, y - 0.13, 0.2, x1 - 0.3, y + 0.13, 0.42, M.flat((228, 228, 222), 0.03), name="airbag_fold", share="abfold")


def airbag_driver(m):
    brain(m, 2.6, 1.5, 1)


def airbag_front(m):
    brain(m, 2.6, 1.5, 2)
    folded(m, -3.2, 3.2, -1.9, -0.3)


def airbag_curtains(m):
    brain(m, 3.6, 1.7, 4)
    folded(m, -3.4, 3.4, -1.9, -0.3)
    for q in (-1, 1):
        P.tube(m, "trim", (q * 2.7, 0.5, -2.2), (q * 2.7, 0.5, 0.3), 0.5, M.chrome, 10, "airbag_gas", "abgas")


def places(f):
    """{slot: [...]}, as in custom_dims.places."""
    s, c = f.size, f.cabin
    x = D.seat_x(s)
    edge = s.W - 2.4
    return {"seat_belts": [("", q * x, s.seat, f.cowl + z, q > 0, False) for z in c.rows for q in (-1, 1)],
            "airbags": [("", round((2.0 + edge) / 2, 3), round(s.belt - 5.6, 3), f.cowl + 4.1, False, False)]}


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.startswith(("belts_", "airbag_")) and callable(v)}


# ---------------------------------------------------------------- for a picture

def coil(m, x, y, r, mat, w=1.5, turns=2):
    for i in range(turns):
        m.ring("trim", (x, y, 0), r - 0.62 * i - 0.42, r - 0.62 * i, w, 18, mat, 2, "belt_coil", "coil%s%d" % (r, i))


def dressed(m, id):
    """Belts, rolled up, as they come out of the box."""
    if id == "belts_harness":
        for i, (x, y) in enumerate(((-3.4, 3.4), (3.4, 3.4))):
            coil(m, x, y, 2.6, RED)
            m.box("trim", x - 0.35, y - 6.4, -0.75, x + 0.35, y - 2.4, 0.75, RED, rot=(0, 0, 38 if x < 0 else -38), pivot=(x, y - 2.4, 0), name="harness")
        P.tube(m, "trim", (0, -3.0, -0.9), (0, -3.0, 0.9), 1.9, M.steel, 14, "harness_buckle", "hb")
        P.tube(m, "trim", (0, -3.0, 0.9), (0, -3.0, 1.2), 1.2, BUTTON, 14, "harness_lever", "hl")
        return
    tight = id == "belts_tension"
    coil(m, -1.8, 1.6, 4.0, WEB, 2.0, 3)
    m.box("trim", -1.2, 5.2, -1.0, 4.2, 5.6, 1.0, WEB, name="belt_web")
    m.box("trim", 3.8, 1.0, -1.0, 4.2, 5.6, 1.0, WEB, name="belt_web")
    m.box("trim", 3.3, -1.4, -1.3, 4.7, 1.2, 1.3, M.chrome, name="belt_tongue")
    m.box("trim", 3.0, -5.6, -1.2, 5.0, -2.0, 1.2, BLACK, name="belt_buckle")
    m.box("trim", 3.3, -2.1, -0.9, 4.7, -1.7, 0.9, BUTTON, name="belt_button")
    m.box("trim", -3.2, -4.8, -1.4, 0.4, -2.6, 1.4, GREY if tight else BLACK, name="belt_reel")
    if tight:
        P.tube(m, "trim", (-4.8, -3.7, 0), (-3.2, -3.7, 0), 0.9, M.chrome, 12, "belt_charge", "bc2")
        m.box("trim", -2.2, -2.6, -0.8, -0.8, -1.8, 0.8, YELLOW, name="belt_plug")
