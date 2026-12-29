"""What a car collection's kept with: the storage lift's posts, its deck and the ramps on it, and the key rack. The posts are blocks; the
deck and its ramps move, and are models of their own, made about what they turn on: see StorageLiftRenderer."""
import mats as M
import parts as P
from blockkit import DARK, GALV, HAZ, STEEL, Block, T, hose

GRAPHITE = M.flat((64, 69, 78), 0.04)
ORANGE = M.flat((232, 112, 26), 0.04)
GREASY = M.brushed((150, 154, 161), edged=False)
BRASS = M.flat((206, 160, 60), 0.04)
WOOD = M.wood((122, 82, 48))
DARK_WOOD = M.wood((78, 50, 30))
HOLES = M.slats((150, 154, 161), (22, 23, 26), size=2.0, thick=0.5)

# ---------------------------------------------------------------- the storage lift
#
# A post's a square tube, 8 across, with a slot down the side that faces the deck (north) for the end of a beam to go up and down in.
# On the lift's first post, the way in is to the east.

DECK = 3.0  # how thick a deck is
HALF = 48.0  # half as long as one
RAMP = 12.0  # and how long the ramps at its ends are


def _post(m, y0=0.0, y1=16.0):
    m.box(T, -4.0, y0, 3.2, 4.0, y1, 4.0, GRAPHITE, name="post_back", split=17)
    for s in (-1, 1):
        m.box(T, s * 3.6 - 0.4, y0, -4.0, s * 3.6 + 0.4, y1, 3.2, GRAPHITE, name="post_side", split=17)
        m.box(T, s * 2.6 - 0.6, y0, -4.0, s * 2.6 + 0.6, y1, -3.2, GRAPHITE, name="post_lip", split=17)
    # the ladder its locks drop into, down the back of the slot, and the cable that does the lifting
    m.box(T, -1.4, y0, 2.7, 1.4, y1, 3.2, HOLES, name="lock_ladder", split=17)
    P.tube(m, T, (2.3, y0, 1.0), (2.3, y1, 1.0), 0.3, M.slats((176, 180, 187), (96, 99, 106), size=0.7, thick=0.6), 8, "cable")


def _foot(m, main):
    m.box(T, -7.0, 0.0, -7.0, 7.0, 0.8, 7.0, {"*": GRAPHITE}, name="foot", split=17)
    for x in (-5.7, 5.7):
        for z in (-5.7, 5.7):
            P.tube(m, T, (x, 0.8, z), (x, 1.4, z), 0.55, M.chrome, 6, "anchor", "anchor")
    _post(m, 0.8)
    for s in (-1, 1):
        m.box(T, s * 4.02 - 0.03, 2.0, -3.9, s * 4.02 + 0.03, 9.0, 3.9, HAZ, name="stripes")
        m.panel(T, [(s * 4.0, 0.8, 0.0), (s * 6.6, 0.8, 0.0), (s * 4.0, 5.0, 0.0)], GRAPHITE, out=(0, 0, 1), name="gusset", grow=0.0, back=GRAPHITE)
    if main:
        # the power unit's tank and motor go up the outside of the first post, from here
        m.box(T, -2.6, 7.0, 4.0, 2.6, 15.4, 7.2, M.black, name="oil_tank")
        m.box(T, -2.2, 8.2, 7.18, -1.5, 14.2, 7.26, M.flat((206, 160, 60), 0.02), name="oil_level")
        hose(m, [(1.6, 7.0, 5.6), (1.6, 4.0, 5.8), (1.4, 1.2, 4.6)], 0.35, M.rubber, "oil_hose")


def storage_lift_foot():
    m = Block("storage_lift_foot", "Storage Lift Post, Foot")
    _foot(m, False)
    return m


def storage_lift_main():
    m = Block("storage_lift_main", "Storage Lift, First Post, Foot")
    _foot(m, True)
    return m


def storage_lift_shaft():
    m = Block("storage_lift_shaft", "Storage Lift Post")
    _post(m)
    return m


def _top(m, y=0.0):
    _post(m, y, y + 15.2)
    m.box(T, -4.4, y + 15.2, -4.4, 4.4, y + 16.0, 4.4, ORANGE, name="cap")
    P.tube(m, T, (1.6, y + 13.4, 1.0), (3.0, y + 13.4, 1.0), 1.5, STEEL, 12, "sheave")
    for s in (-1, 1):
        m.box(T, s * 4.02 - 0.03, y + 11.4, -4.0, s * 4.02 + 0.03, y + 12.6, 4.0, ORANGE, name="band")
    m.box(T, -4.0, y + 11.4, 3.99, 4.0, y + 12.6, 4.05, ORANGE, name="band")


def storage_lift_top():
    m = Block("storage_lift_top", "Storage Lift Post, Top")
    _top(m)
    return m


def _controls(m, y=0.0):
    """The motor on its pump, and the box with its buttons, facing whoever's about to drive on."""
    P.tube(m, T, (0, y - 0.6, 5.6), (0, y + 0.4, 5.6), 1.7, STEEL, 12, "pump")
    P.tube(m, T, (0, y + 0.4, 5.6), (0, y + 6.0, 5.6), 1.55, ORANGE, 14, "motor")
    for k in range(6):
        m.ring(T, (0, y + 1.0 + 0.8 * k, 5.6), 1.5, 1.75, 0.16, 14, ORANGE, 1, "motor_fin", "motor_fin")
    P.tube(m, T, (0, y + 6.0, 5.6), (0, y + 6.5, 5.6), 1.4, M.black, 14, "motor_cap", None, 0.0)
    m.box(T, 4.0, y + 1.0, -2.2, 5.6, y + 8.0, 2.2, M.flat((242, 196, 24), 0.04), name="button_box")
    for dy, c in ((6.4, (52, 170, 80)), (4.6, (206, 30, 26)), (2.8, (40, 42, 46))):
        P.tube(m, T, (5.6, y + dy, 0), (6.0, y + dy, 0), 0.65, M.flat(c, 0.03), 10, "button")
        P.roundel(m, T, (6.02, y + dy, 0), 0, 1, 0.6, M.flat(c, 0.03), "button_top")
    m.box("lights", 5.58, y + 7.3, -1.7, 5.68, y + 7.6, -1.1, M.flat((70, 230, 120), 0.0, edged=False), name="power_light")
    hose(m, [(4.6, y + 1.0, 1.4), (4.7, y - 2.0, 2.6), (2.0, y - 1.0, 4.8)], 0.25, M.rubber, "flex")


def storage_lift_controls():
    """The second block of the first post: what works it's at a handy height."""
    m = Block("storage_lift_controls", "Storage Lift, First Post, Controls")
    _post(m)
    _controls(m, 0.6)
    return m


def _deck(m, long=HALF, across=33.0, inner=24.0, y=0.0):
    """Half a deck, from the lift's middle out along z: a beam at the end that goes in the posts, rails, two runways and a pan between them."""
    m.box(T, -across, y + 0.1, long - 9.8, across, y + 2.6, long - 6.2, GREASY, name="beam", split=16)
    for s in (-1, 1):
        m.box(T, s * (inner - 0.6) - 0.6, y, 0.0, s * (inner - 0.6) + 0.6, y + DECK + 0.5, long, ORANGE, name="rail", split=16)
        # the runways its wheels go on
        a, b = sorted((s * 7.0, s * (inner - 1.2)))
        m.box(T, a, y + 1.4, 0.0, b, y + DECK, long, {"*": M.tread_plate((158, 161, 168))}, name="runway", split=16)
    m.box(T, -7.0, y + 1.0, 0.0, 7.0, y + 2.3, long, {"*": M.slats((150, 154, 160), (104, 108, 115), size=1.75, thick=0.6)}, name="pan", split=16)
    # what holds it all up, seen from under it
    for i in range(max(1, int(long / 12))):
        z = 5.0 + 11.5 * i
        if z < long - 11.0:
            m.box(T, -inner + 1.2, y + 0.1, z - 0.8, inner - 1.2, y + 1.4, z + 0.8, GRAPHITE, name="joist", split=16)
    m.box(T, -inner + 1.2, y + 0.4, long - 0.9, inner - 1.2, y + DECK, long, HAZ, name="edge", split=16)


def storage_lift_deck():
    m = Block("storage_lift_deck", "Storage Lift Deck (half)")
    _deck(m)
    return m


def _ramps(m, long=RAMP, inner=22.0):
    """What a car goes up on to it, from what they turn on out along z; the lift tips them down to the floor, or up to stop a car rolling off."""
    for s in (-1, 1):
        a, b = sorted((s * 8.0, s * inner))
        m.box(T, a, -0.75, 0.2, b, 0.0, long - 0.5, {"*": M.tread_plate((158, 161, 168))}, name="ramp", split=17)
        m.box(T, a, -0.72, long - 1.3, b, 0.04, long, HAZ, name="ramp_lip", split=17)
        for x in (a + 1.0, (a + b) / 2, b - 1.0):
            m.box(T, x - 0.3, -1.4, 0.4, x + 0.3, -0.7, long - 3.0, GRAPHITE, name="ramp_rib")
    P.tube(m, T, (-inner, -0.6, 0), (inner, -0.6, 0), 0.55, GREASY, 8, "ramp_pin")


def storage_lift_ramp():
    m = Block("storage_lift_ramp", "Storage Lift Ramps")
    _ramps(m)
    return m


def storage_lift_item():
    """The picture of it: small, with its deck up."""
    m = Block("storage_lift", "Storage Lift", item=True)
    for sx in (-1, 1):
        for sz in (-1, 1):
            with m.placed((0, 90 * -sx, 0), (0, 0, 0), (sx * 17.0, 0, sz * 19.0)):
                m.box(T, -4.6, 0.0, -4.6, 4.6, 0.9, 4.6, GRAPHITE, name="foot")
                for y in (0.9, 12.0, 24.0):
                    _post(m, y, y + 12.0 if y > 1 else 12.0)
                m.box(T, -4.4, 36.0, -4.4, 4.4, 37.0, 4.4, ORANGE, name="cap")
    for s in (0, 180):
        with m.placed((0, s, 0), (0, 0, 0), (0, 21.0, 0)):
            _deck(m, 27.0, 17.0, 13.0)
    return m


# ---------------------------------------------------------------- the key rack

HOOKS = [(-4.8 + 3.2 * i, 12.6 - 4.1 * j) for j in range(3) for i in range(4)]


def key_rack():
    """A board with a dozen brass hooks, each with a number over it: see KeyRackBlock for where they are."""
    m = Block("key_rack", "Key Rack")
    m.box(T, -7.0, 1.5, 7.2, 7.0, 14.5, 8.0, WOOD, name="board", split=17)
    for s in (-1, 1):
        m.box(T, s * 7.0 - 0.5, 1.0, 6.6, s * 7.0 + 0.5, 15.0, 8.0, DARK_WOOD, name="frame", split=17)
    for y in (1.0, 14.2):
        m.box(T, -6.5, y, 6.6, 6.5, y + 0.8, 8.0, DARK_WOOD, name="frame", split=17)
    for i, (x, y) in enumerate(HOOKS):
        x = -x  # (seen from the north, left's to the east)
        m.box(T, x - 0.95, y + 0.1, 7.1, x + 0.95, y + 1.15, 7.22, BRASS, name="plate")
        m.box(T, x - 0.12, y - 0.35, 5.9, x + 0.12, y - 0.1, 7.2, BRASS, name="hook")
        m.box(T, x - 0.12, y - 0.35, 5.7, x + 0.12, y + 0.35, 5.95, BRASS, name="hook_tip")
    return m


MODELS = {f.__name__: f for f in (storage_lift_foot, storage_lift_main, storage_lift_shaft, storage_lift_top, storage_lift_controls, storage_lift_deck, storage_lift_ramp,
                                  storage_lift_item, key_rack)}
