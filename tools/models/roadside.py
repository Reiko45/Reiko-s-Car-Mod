"""Tolls, washes and garage doors."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import (CONCRETE, DARK, GALV, HAZ, STEEL, Block, T, board, bollard, cab, face, glow_text, hose, island, keys, monitor, paper, piece, pole,
                      screws, turn)
from shops import bezel, contactless

YEL = (240, 190, 34)
WHITE = (232, 232, 228)
BLUE = (22, 92, 178)


# ---------------------------------------------------------------- tolls

def toll_booth():
    m = Block("toll_booth", "Toll Booth")
    W, R = M.coat(WHITE, 0.5), M.coat((196, 34, 36), 0.7)
    island(m, 7.5, -7.5, 7.5)
    for x in (-6.6, 6.6):
        bollard(m, x, -6.4, 2.0, 7.0)
    cab(m, -5.2, 5.2, 2.0, 2.7, -3.7, 3.7, 0.8, M.black, top=False, name="plinth")
    cab(m, -5, 5, 2.7, 13.0, -3.5, 3.5, 0.8, W, top=False, name="cabinet")
    cab(m, -5.1, 5.1, 10.6, 11.5, -3.6, 3.6, 0.82, R, top=False, name="stripe")
    # the machine: a lit screen, a keypad, a coin basket, a slot for the card and one for the ticket
    m.box(T, -4.3, 3.1, -3.85, 4.3, 12.6, -3.4, M.flat((58, 61, 67), 0.05), name="panel", split=20)
    bezel(m, -3.6, 3.6, 8.7, 12.3, -4.15, -3.8, 0.4)
    face(m, -3.2, 3.2, 9.1, 11.9, -3.95, glow_text("PAY", 0.375, (90, 240, 130)), "lights", "screen", ao=0)
    face(m, -3.7, -1.3, 4.0, 7.2, -3.89, keys((40, 42, 46), (206, 210, 216), 0.75), name="keypad")
    face(m, 1.9, 3.5, 5.6, 7.2, -3.89, contactless, name="contactless")
    m.box(T, -0.8, 6.6, -4.1, 1.4, 6.9, -3.8, M.chrome, name="card_lip")
    m.box(T, -0.6, 6.9, -4.05, 1.2, 7.1, -3.8, M.void, name="card_slot")
    m.box(T, -0.8, 5.2, -4.1, 1.4, 5.5, -3.8, M.void, name="ticket_slot")
    m.box(T, -0.5, 4.6, -4.25, 1.1, 5.3, -4.15, {"*": paper()}, rot=(18, 0, 0), pivot=(0, 5.3, -4.2), name="ticket")
    for a, b in ((-4.4, -4.0), (4.0, 4.4)):
        m.box(T, a, 7.4, -5.1, b, 8.3, -3.8, M.chrome, name="ledge_end")
    m.box(T, -4.4, 7.4, -5.1, 4.4, 7.8, -3.8, M.chrome, name="ledge")
    m.box("lights", 3.0, 8.0, -3.95, 3.5, 8.5, -3.8, M.flat((70, 230, 120), 0.0, edged=False), name="ready_light")
    m.box(T, 1.9, 3.5, -4.6, 3.8, 5.0, -3.8, M.plastic, name="coin_basket")
    m.panel(T, [(2.1, 5.02, -4.45), (3.6, 5.02, -4.45), (3.6, 5.02, -3.9), (2.1, 5.02, -3.9)], M.void, out=(0, 1, 0), name="coin_basket_in", grow=0.0)
    m.box(T, -3.6, 3.2, 3.4, 3.6, 10.0, 3.7, M.flat((204, 206, 208), 0.04), name="service_door")
    for i in range(5):
        m.box(T, -2.4, 6.0 + i * 0.7, 3.65, 2.4, 6.3 + i * 0.7, 3.85, M.black, name="vent")
    P.roundel(m, T, (2.9, 5.0, 3.72), 2, 1, 0.4, M.chrome, "service_lock")
    # a small roof with a lamp under its edge, and the sign on top
    cab(m, -6, 6, 13.0, 13.9, -5.6, 4.5, 1.0, R, name="roof", bottom=True)
    cab(m, -5.0, 5.0, 13.9, 14.3, -4.4, 3.5, 0.9, R, name="roof")
    m.box("lights", -3.0, 12.8, -5.0, 3.0, 13.02, -4.2, M.flat((255, 250, 230), 0.0, edged=False), name="downlight")
    board(m, "TOLL", (24, 24, 26), YEL, (30, 30, 33), y0=14.4, y1=20.2, x=6.2, z0=-0.75, z1=0.75, posts=(), lamps=False, size=0.4)
    for x in (-3.5, 3.5):
        m.box(T, x - 0.4, 14.2, -0.4, x + 0.4, 14.6, 0.4, M.iron, name="sign_foot")
    return m


def toll_gate(item=False):
    m = Block("toll_gate", "Toll Gate", item)
    Y = M.coat(YEL, 0.6)
    cab(m, -4, 4, 0.0, 1.0, -4, 4, 0.7, HAZ, top=CONCRETE, name="footing")
    for x in (-3.4, 3.4):
        for z in (-3.4, 3.4):
            P.tube(m, T, (x, 1.0, z), (x, 1.4, z), 0.4, M.iron, 6, "anchor", "anchor")
    cab(m, -3, 3, 1.0, 3.0, -3, 3, 0.6, HAZ, top=False, name="housing")
    cab(m, -3, 3, 3.0, 15.0, -3, 3, 0.6, Y, top=False, name="housing")
    m.box(T, -2.3, 3.8, -3.2, 2.3, 11.0, -2.9, Y, name="door")
    for i in range(4):
        m.box(T, -1.6, 4.6 + i * 0.75, -3.35, 1.6, 4.95 + i * 0.75, -3.15, M.black, name="vent")
    P.roundel(m, T, (1.6, 9.6, -3.24), 2, -1, 0.35, M.chrome, "door_lock")
    # a stop disc on the front and back
    def stop(F, rgba):
        r = np.hypot(F.x, F.y - 13.0)
        rgba[..., :3] = (240, 240, 236)
        rgba[r < 1.3, :3] = (206, 34, 34)
        rgba[(np.abs(F.y - 13.0) < 0.3) & (np.abs(F.x) < 0.9), :3] = (240, 240, 236)
    for d in (-1, 1):
        P.roundel(m, T, (0, 13.0, d * 3.04), 2, d, 1.6, stop, "stop_disc")
    for s in (-1, 1):
        for i in range(4):
            m.box(T, *((3.0 * s - 0.2, 5.0 + i * 0.8, -1.6) if s > 0 else (-3.15, 5.0 + i * 0.8, -1.6)), *((3.15, 5.35 + i * 0.8, 1.6) if s > 0 else (-2.8, 5.35 + i * 0.8, 1.6)), M.black, name="side_vent")
    cab(m, -3.4, 3.4, 15.0, 15.7, -3.4, 3.4, 0.7, DARK, name="cap", bottom=True)
    # the bearing the arm turns in: a cheek on each side of it
    for s in (-1, 1):
        a, b = sorted((s * 1.4, s * 2.6))
        m.box(T, -1.6, 15.7, a, 1.6, 17.0, b, DARK, name="cheek")
        P.tube(m, T, (0, 17.0, a), (0, 17.0, b), 1.7, DARK, 14, "cheek_round")
        P.roundel(m, T, (0, 17.0, s * 2.64), 2, s, 0.9, M.chrome, "pivot")
        P.roundel(m, T, (0, 17.0, s * 2.68), 2, s, 0.4, M.iron, "pivot_bolt")
    # flashing ambers at the corners of the cap
    for x in (-2.4, 2.4):
        turn(m, x, -2.4, [(15.7, 0.7), (16.0, 0.7)], 8, M.black, "beacon_foot")
        turn(m, x, -2.4, [(16.0, 0.55), (16.7, 0.55), (17.0, 0.05)], 8, M.flat((255, 170, 30), 0.0, edged=False), "beacon", bone="lights")
    if item:
        def arm(F, rgba):
            k = np.mod(np.floor((F.x + 24) / 3.6), 2) < 0.5
            rgba[..., :3] = np.where(k[..., None], (206, 34, 34), (242, 242, 238))
        m.box(T, -24.0, 15.6, -0.9, 1.4, 18.4, 0.9, arm, name="arm", split=30)
        m.box(T, 1.4, 15.0, -1.2, 4.4, 19.0, 1.2, M.iron, name="counterweight")
    return m


# ---------------------------------------------------------------- washing

def wash_bay():
    m = Block("wash_bay", "Wash Bay")
    Y, B = M.coat(YEL, 0.6), M.coat(BLUE, 0.6)
    island(m, 6, -5, 5, 1.5)
    cab(m, -5, 5, 1.5, 21.0, -3.7, 3.7, 1.0, Y, top=False, name="cabinet", split=30)
    for y0, y1, mat in ((3.0, 3.9, B), (4.2, 4.5, M.flat(WHITE, 0.03))):
        cab(m, -5.1, 5.1, y0, y1, -3.8, 3.8, 1.02, mat, top=False, name="stripe")
    # the timer, the coin slot, the programme dial
    m.box(T, -4.0, 14.6, -4.3, 4.0, 19.8, -3.6, M.black, name="timer")
    face(m, -3.4, 3.4, 15.2, 19.2, -4.5 + 0.12, glow_text("2:00", 0.375, (90, 240, 130)), "lights", "timer_screen", ao=0)
    m.box(T, -3.4, 11.6, -4.0, 3.4, 14.0, -3.6, M.plastic, name="coin_panel")
    m.box(T, -2.6, 12.6, -4.2, -0.4, 13.2, -3.9, M.chrome, name="coin_slot")
    m.box(T, -1.6, 12.7, -4.25, -1.3, 13.1, -4.15, M.void, name="coin_slot")
    face(m, 0.8, 2.6, 11.9, 13.7, -4.04, contactless, name="contactless")
    P.roundel(m, T, (0, 7.8, -3.75), 2, -1, 3.0, dial, "dial")
    P.tube(m, T, (0, 7.8, -4.5), (0, 7.8, -3.7), 0.95, M.black, 12, "knob")
    m.box(T, -0.2, 7.8, -4.75, 0.2, 8.8, -4.45, M.flat((250, 250, 248), 0.0), name="knob_mark")
    m.box(T, -3.6, 5.2, 3.6, 3.6, 18.6, 3.9, M.coat((214, 168, 28), 0.5), name="service_door", split=20)
    for i in range(6):
        m.box(T, -2.4, 13.0 + i * 0.7, 3.85, 2.4, 13.3 + i * 0.7, 4.05, M.black, name="vent")
    cab(m, -5.6, 5.6, 21.0, 22.0, -4.4, 4.4, 1.0, DARK, name="cap", bottom=True)
    pole(m, 0, 0, 22.0, 24.2, 0.9, STEEL, 10, "sign_post")
    board(m, "WASH", (240, 244, 250), BLUE, (232, 234, 238), y0=24.0, y1=31.0, x=7.0, z0=-1.0, z1=1.0, posts=(), lamps=False, size=0.45)
    # a hose reel on the right
    P.tube(m, T, (5.0, 12.0, 0), (5.6, 12.0, 0), 1.2, M.iron, 10, "reel_bracket")
    P.tube(m, T, (5.5, 12.0, 0), (5.9, 12.0, 0), 4.0, M.flat((196, 34, 36), 0.04), 16, "reel_plate")
    for i, r in enumerate((3.3, 3.0)):
        P.tube(m, T, (5.9 + i * 0.7, 12.0, 0), (6.6 + i * 0.7, 12.0, 0), r, coils, 16, "reel_hose")
    P.tube(m, T, (7.3, 12.0, 0), (7.6, 12.0, 0), 4.0, M.flat((196, 34, 36), 0.04), 16, "reel_plate")
    P.tube(m, T, (7.5, 12.0, 0), (8.1, 12.0, 0), 0.6, M.chrome, 8, "reel_hub")
    hose(m, [(6.8, 9.2, -1.8), (6.9, 5.0, -2.4), (6.6, 3.0, -2.8), (4.0, 2.2, -4.1), (-3.6, 2.2, -4.2), (-6.4, 3.0, -3.2), (-6.6, 5.4, -1.6)], 0.4, M.rubber)
    # and the lance in its holster on the left
    m.box(T, -6.6, 5.6, -1.7, -5.0, 11.0, 0.5, M.black, name="holster")
    m.rod(T, (-6.4, 5.4, -1.4), (-6.2, 12.2, -0.6), 0.6, M.black, "lance_grip")
    m.rod(T, (-6.2, 12.0, -0.6), (-6.0, 20.6, 0.2), 0.3, M.chrome, "lance")
    P.tube(m, T, (-6.0, 20.4, 0.2), (-5.96, 21.0, 0.25), 0.45, M.flat(BLUE, 0.03), 8, "lance_tip")
    m.rod(T, (-6.7, 9.0, -1.9), (-6.6, 10.8, -1.7), 0.26, M.chrome, "lance_trigger")
    m.box(T, -6.6, 16.4, -0.6, -5.0, 17.0, 0.6, M.iron, name="lance_clip")
    return m


def coils(F, rgba):
    M.rubber(F, rgba)
    rgba[np.mod(F.x, 0.7) < 0.26, :3] = (60, 60, 64)


def dial(F, rgba):
    """Rinse, soap, wax, dry."""
    x, y = -F.x, F.y - 7.8
    r, t = np.hypot(x, y), np.arctan2(y, x)
    rgba[..., :3] = (240, 242, 244)
    k = np.floor((t + math.pi) / (math.pi / 2)).astype(int) % 4
    c = np.array(((60, 150, 230), (240, 120, 170), (120, 200, 90), (240, 160, 50)), float)
    m = (r > 1.4) & (r < 2.6)
    rgba[m, :3] = c[k][m]
    rgba[(r > 1.3) & (r < 2.7) & (np.minimum(np.abs(x), np.abs(y)) < 0.14), :3] = (240, 242, 244)
    rgba[r > 2.75, :3] = (60, 62, 68)


def wash_post(m, y0, y1, foot):
    B = M.coat(BLUE, 0.7)
    cab(m, -3, 3, y0, y1, -3, 3, 0.8, B, top=False, name="post")
    if foot:
        cab(m, -5, 5, 0.0, 1.0, -5, 5, 1.0, DARK, name="foot")
        for x in (-4.1, 4.1):
            for z in (-4.1, 4.1):
                P.tube(m, T, (x, 1.0, z), (x, 1.4, z), 0.4, M.iron, 6, "anchor", "anchor")
    # the water pipe up the inside, clipped on
    pole(m, -3.7, 0.0, y0 if not foot else 1.0, y1, 0.55, GALV, 10, "pipe", "wpipe")
    for y in (4.0, 12.0):
        m.box(T, -4.4, y - 0.35, -0.75, -2.9, y + 0.35, 0.75, M.iron, name="pipe_clip")


def car_wash_base(far=False, m=None):
    m = m or Block("car_wash_base_far" if far else "car_wash_base", "Car Wash")
    wash_post(m, 1.0, 16.0, True)
    cab(m, -3.1, 3.1, 1.0, 3.0, -3.1, 3.1, 0.82, HAZ, top=False, name="bumper")
    if not far:
        # the terminal: a lit screen, a keypad and a card slot under a hood
        cab(m, -4, 4, 6.0, 14.0, -7, -3, 0.6, M.flat((58, 61, 67), 0.05), name="terminal", bottom=True)
        bezel(m, -3.4, 3.4, 9.7, 13.6, -7.4, -6.9, 0.4)
        face(m, -3.0, 3.0, 10.1, 13.2, -7.15, programme, "lights", "screen", ao=0)
        face(m, -3.0, -0.2, 6.6, 9.0, -7.04, keys((40, 42, 46), (206, 210, 216), 0.75), name="keypad")
        face(m, 1.6, 3.2, 7.6, 9.2, -7.04, contactless, name="contactless")
        m.box(T, 0.4, 6.7, -7.25, 3.2, 7.0, -6.95, M.chrome, name="card_lip")
        m.box(T, 0.6, 7.0, -7.15, 3.0, 7.2, -6.95, M.void, name="card_slot")
        m.box("lights", 0.4, 8.6, -7.15, 1.0, 9.0, -6.95, M.flat((70, 230, 120), 0.0, edged=False), name="ready_light")
        m.panel(T, [(-4.6, 14.6, -8.0), (4.6, 14.6, -8.0), (4.6, 15.4, -3.0), (-4.6, 15.4, -3.0)], DARK, out=(0, 1, -0.2), along=(1, 0, 0), name="hood", back=DARK)
        for s in (-1, 1):
            m.panel(T, [(s * 4.6, 13.6, -8.0), (s * 4.6, 13.6, -3.0), (s * 4.6, 15.4, -3.0), (s * 4.6, 14.6, -8.0)], DARK, out=(s, 0, 0), name="hood_side", back=DARK)
        m.box(T, -4.6, 13.9, -8.05, 4.6, 14.7, -7.8, DARK, name="hood_lip")
    return m


def programme(F, rgba):
    """A car under the spray."""
    i, j = F.a / F.w, F.b / F.h
    rgba[..., :3] = (16, 40, 66)
    rgba[(np.mod(F.a + F.b * 0.4, 1.0) < 0.26) & (j < 0.42) & (np.mod(F.b, 0.75) < 0.5), :3] = (120, 210, 250)
    body = (np.abs(j - 0.7) < 0.1) & (i > 0.15) & (i < 0.85)
    roof = (np.abs(j - 0.54) < 0.09) & (i > 0.32) & (i < 0.68)
    rgba[body | roof, :3] = (240, 244, 248)
    for a in (0.3, 0.7):
        rgba[np.hypot((i - a) * F.w, (j - 0.82) * F.h) < 0.45, :3] = (250, 190, 40)


def nozzle(m, x, y, z, d):
    """A spray nozzle pointing along `d`."""
    e = (x + d[0] * 0.8, y + d[1] * 0.8, z + d[2] * 0.8)
    P.tube(m, T, (x, y, z), e, 0.45, M.black, 8, "nozzle")
    f = (x + d[0] * 1.15, y + d[1] * 1.15, z + d[2] * 1.15)
    P.tube(m, T, e, f, 0.32, M.flat((64, 190, 240), 0.03), 8, "nozzle_tip")


def car_wash_post(m=None):
    m = m or Block("car_wash_post", "Car Wash")
    wash_post(m, 0.0, 16.0, False)
    cab(m, -3.1, 3.1, 11.5, 14.5, -3.1, 3.1, 0.82, M.flat(WHITE, 0.03), top=False, name="band")
    cab(m, -3.15, 3.15, 12.6, 13.4, -3.15, 3.15, 0.83, M.flat((64, 190, 240), 0.03), top=False, name="band")
    nozzle(m, -4.0, 10.0, 0.0, (-1, 0, 0))
    nozzle(m, -4.0, 2.4, 0.0, (-1, 0, 0))
    return m


def words(k):
    """What the k-th beam shows of CAR WASH, the way its two sides have to read."""
    # the four beams make a sign 64 pixels long
    s = "CAR WASH"
    size = 1.25
    w = M.text_width(s) * size

    def f(F, rgba):
        # from the front the first beam is the one on the left; from the back it's on the right
        along = 8 - F.x + 16 * (k - 1)
        u = (along if F.n[2] < 0 else 64 - along) - (64 - w) / 2
        v = (9.0 + 3.5 * size) - F.y
        x = 0.0
        for ch in s:
            rows = M.FONT.get(ch, M.FONT[" "])
            for j, row in enumerate(rows):
                for i, bit in enumerate(row):
                    if bit == "#":
                        on = (u >= x + i * size - 1e-6) & (u < x + (i + 1) * size - 1e-6) & (v >= j * size - 1e-6) & (v < (j + 1) * size - 1e-6)
                        rgba[on, :3] = (244, 246, 248)
            x += (len(rows[0]) + 1) * size
    return f


def beam_body(m, x0, x1, faces):
    B, W = M.flat(BLUE, 0.03, edged=False), (240, 242, 244)

    def side(F, rgba):
        B(F, rgba)
        rgba[((F.y > 14.1) & (F.y < 14.6)) | ((F.y > 3.4) & (F.y < 3.9)), :3] = W
        if faces is not None:
            faces(F, rgba)
    # chamfered along the top and bottom edges
    z, c = 4.5, 1.0
    for s in (-1, 1):
        m.panel(T, [(x0, 2.0 + c, s * z), (x1, 2.0 + c, s * z), (x1, 16.0 - c, s * z), (x0, 16.0 - c, s * z)], side, out=(0, 0, s), along=(1, 0, 0), name="beam_side", grow=0.0)
        m.panel(T, [(x0, 16.0 - c, s * z), (x1, 16.0 - c, s * z), (x1, 16.0, s * (z - c)), (x0, 16.0, s * (z - c))], B, out=(0, 1, s), along=(1, 0, 0), name="beam_edge", grow=0.0)
        m.panel(T, [(x0, 2.0 + c, s * z), (x1, 2.0 + c, s * z), (x1, 2.0, s * (z - c)), (x0, 2.0, s * (z - c))], B, out=(0, -1, s), along=(1, 0, 0), name="beam_edge", grow=0.0)
    m.panel(T, [(x0, 16.0, -3.5), (x1, 16.0, -3.5), (x1, 16.0, 3.5), (x0, 16.0, 3.5)], M.on(M.flat((60, 64, 71), 0.06, edged=False), ribs), out=(0, 1, 0), along=(1, 0, 0), name="beam_top", grow=0.0)
    m.panel(T, [(x0, 2.0, -3.5), (x1, 2.0, -3.5), (x1, 2.0, 3.5), (x0, 2.0, 3.5)], M.flat((60, 64, 71), 0.06, edged=False), out=(0, -1, 0), along=(1, 0, 0), name="beam_foot", grow=0.0)


def ribs(F, rgba):
    rgba[np.mod(F.x + 8, 4.0) < 0.26, :3] *= 1.25


def car_wash_beam(k, m=None):
    m = m or Block("car_wash_beam_%d" % k, "Car Wash")
    beam_body(m, -8, 8, words(k))
    # the spray bar under it, its nozzles, and a strip lamp
    P.tube(m, T, (-8, 1.2, 0), (8, 1.2, 0), 0.5, GALV, 8, "spray_bar")
    for x in (-4.0, 4.0):
        m.box(T, x - 0.3, 1.2, -0.7, x + 0.3, 2.1, 0.7, M.iron, name="spray_clip")
    for x in (-6.0, -2.0, 2.0, 6.0):
        nozzle(m, x, 0.95, 0.0, (0, -1, 0))
    m.box("lights", -7.0, 1.75, -3.0, 7.0, 2.02, -2.2, M.flat((236, 246, 255), 0.0, edged=False), name="lamp")
    m.box("lights", -7.0, 1.75, 2.2, 7.0, 2.02, 3.0, M.flat((236, 246, 255), 0.0, edged=False), name="lamp")
    return m


def car_wash_beam_end(m=None):
    m = m or Block("car_wash_beam_end", "Car Wash")

    def art(F, rgba):
        x, y = F.x + 2.0, F.y - 9.0
        L = (150, 220, 250)
        drop_ = (np.hypot(x, y + 1.2) < 2.6) | ((np.abs(x) < (4.2 - y) * 0.42) & (y > -0.6) & (y < 4.2))
        rgba[drop_, :3] = L
        rgba[(np.hypot(x - 0.4, y + 1.0) < 1.7) & (np.hypot(x + 0.2, y + 0.4) > 1.7), :3] = (244, 250, 255)
    beam_body(m, -8, 4, art)
    m.box(T, 4.0, 1.5, -5.0, 5.0, 16.5, 5.0, DARK, name="end_cap", split=20)
    m.box("lights", 4.95, 6.0, -0.8, 5.15, 12.0, 0.8, M.flat((64, 190, 240), 0.0, edged=False), name="end_light")
    cab(m, -3, 3, 0.0, 2.0, -3, 3, 0.8, M.coat(BLUE, 0.7), top=False, name="post")
    P.tube(m, T, (-3.7, 0.0, 0), (-3.7, 1.2, 0), 0.55, GALV, 10, "pipe")
    P.tube(m, T, (-8, 1.2, 0), (-3.4, 1.2, 0), 0.5, GALV, 8, "spray_bar")
    nozzle(m, -6.0, 0.95, 0.0, (0, -1, 0))
    return m


# ---------------------------------------------------------------- garage doors

def garage_button(pressed):
    m = Block("garage_button_pressed" if pressed else "garage_button", "Garage Button")
    PL = M.flat((206, 206, 200), 0.03)
    cab_front(m, -3.0, 3.0, 3.0, 13.0, 7.0, 8.0, 0.6, PL)
    screws(m, ((0.0, 3.7), (0.0, 12.3)), 6.96, 0.3)
    m.box(T, -1.9, 4.6, 6.75, 1.9, 9.8, 7.05, M.black, name="button_frame")
    z = 6.65 if pressed else 6.0
    c = M.flat((62, 65, 71), 0.04)
    cab_front(m, -1.5, 1.5, 5.0, 9.4, z, 6.9, 0.4, c)

    def mark(F, rgba):
        c(F, rgba)
        x, y = F.x, F.y - 7.2
        rgba[(np.abs(x) < 0.95) & (np.abs(y + 0.35) < 0.75) & (np.mod(F.y, 0.5) < 0.26), :3] = (232, 234, 238)
        rgba[(np.abs(x) < 1.3 - (y - 0.6)) & (y > 0.6) & (y < 1.3) & (np.abs(x) < 1.1), :3] = (232, 234, 238)
    face(m, -1.1, 1.1, 5.4, 9.0, z - 0.03, mark, name="button_mark")
    m.box("lights", -0.6, 10.9, 6.8, 0.6, 11.5, 7.05, M.flat((255, 176, 40) if pressed else (70, 214, 110), 0.0, edged=False), name="light")
    return m


def cab_front(m, x0, x1, y0, y1, z0, z1, r, mat):
    """A plate facing front, the edge round its face cut at an angle."""
    lo = [(x0 + r, y0 + r), (x1 - r, y0 + r), (x1 - r, y1 - r), (x0 + r, y1 - r)]
    hi = [(x0, y0), (x1, y0), (x1, y1), (x0, y1)]
    e = min(r, (z1 - z0) * 0.7)
    m.panel(T, [(a, b, z0) for a, b in lo], mat, out=(0, 0, -1), along=(1, 0, 0), name="plate", grow=0.0)
    for i in range(4):
        a, b, c, d = lo[i], lo[(i + 1) % 4], hi[(i + 1) % 4], hi[i]
        out = ((a[0] + b[0]) / 2 - (x0 + x1) / 2, (a[1] + b[1]) / 2 - (y0 + y1) / 2)
        n = math.hypot(*out)
        m.panel(T, [(*a, z0), (*b, z0), (*c, z0 + e), (*d, z0 + e)], mat, out=(out[0] / n, out[1] / n, -1), name="plate_bevel", grow=0.0)
        m.panel(T, [(*d, z0 + e), (*c, z0 + e), (*c, z1), (*d, z1)], mat, out=(out[0] / n, out[1] / n, 0), name="plate_edge", grow=0.0)


def car_wash_item():
    """The whole gantry, for the inventory."""
    m = Block("car_wash", "Car Wash", True)
    # as the game places them: spans go to the left from the pay post, and the far side is turned round
    for span in range(6):
        far = span == 5
        for level in range(5):
            if level < 4 and span not in (0, 5):
                continue
            if level == 4:
                build = car_wash_beam_end if span in (0, 5) else lambda m: car_wash_beam(span, m)
            else:
                build = car_wash_post if level else lambda m: car_wash_base(far, m)
            piece(m, build, (40 - 16 * span, 16 * level, 0), 180 if far else 0)
    return m


MODELS = {"car_wash_item": car_wash_item, "toll_booth": toll_booth, "toll_gate": toll_gate, "toll_gate_item": lambda: toll_gate(True), "wash_bay": wash_bay, "car_wash_base": car_wash_base,
          "car_wash_base_far": lambda: car_wash_base(True), "car_wash_post": car_wash_post, "car_wash_beam_end": car_wash_beam_end,
          "garage_button": lambda: garage_button(False), "garage_button_pressed": lambda: garage_button(True)}
for k in range(1, 5):
    MODELS["car_wash_beam_%d" % k] = lambda k=k: car_wash_beam(k)
