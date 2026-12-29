"""The Sheet Metal Bench: a heavy steel table with an English wheel standing over it, and a man's tools hung along its front."""
import math

import mats as M
import parts as P
from blockkit import Block

T = "trim"
GREEN, IRON, STEEL = M.coat((44, 92, 78), 0.6), M.flat((48, 51, 58), 0.07), M.brushed((176, 181, 189))
TOP = 13.0


def sheet_metal_bench():
    m = Block("sheet_metal_bench", "Sheet Metal Bench")
    wood, brass = M.wood((150, 104, 58)), M.flat((206, 164, 78), 0.05)
    # the table: four legs with feet, a shelf low down, and a thick plate on top
    for x in (-1, 1):
        for z in (-1, 1):
            m.box(T, *(min(x * 7.6, x * 6.2), 0.0, min(z * 7.4, z * 6.0)), *(max(x * 7.6, x * 6.2), 11.6, max(z * 7.4, z * 6.0)), GREEN, name="leg")
            m.box(T, *(min(x * 7.9, x * 5.9), 0.0, min(z * 7.7, z * 5.7)), *(max(x * 7.9, x * 5.9), 0.5, max(z * 7.7, z * 5.7)), IRON, name="foot")
    m.box(T, -7.0, 2.6, -6.6, 7.0, 3.1, 6.6, GREEN, name="shelf")
    for z in (-7.3, 6.5):
        m.box(T, -6.4, 10.0, z, 6.4, 11.6, z + 0.8, GREEN, name="rail")
    for x in (-7.5, 6.7):
        m.box(T, x, 10.0, -6.2, x + 0.8, 11.6, 6.2, GREEN, name="rail")
    m.box(T, -8.0, 11.6, -8.0, 8.0, TOP, 8.0, {"*": IRON, "up": M.brushed((128, 133, 141), 0.12)}, name="top")
    # on the shelf: spare sheets leaning back, a sandbag, and two anvil wheels for other curves
    for i, c in enumerate(((150, 155, 163), (184, 106, 62), (196, 201, 208))):
        m.box(T, -6.2, 3.1, 4.6 - i * 0.55, 5.4 - i * 1.3, 9.2 - i * 0.8, 4.85 - i * 0.55, M.brushed(c, 0.08), rot=(-7, 0, 0), pivot=(0, 3.1, 4.6 - i * 0.55), name="spare")
    m.box(T, -5.8, 3.1, -5.6, -0.8, 4.9, -1.4, M.leather((132, 84, 46)), name="sandbag")
    m.box(T, -5.2, 4.9, -5.0, -1.4, 5.4, -2.0, M.leather((144, 94, 54)), name="sandbag_top")
    for i, x in enumerate((1.6, 4.4)):
        P.tube(m, T, (x, 4.2, -3.6), (x + 1.7, 4.2, -3.6), 1.1 - 0.1 * i, M.chrome, 12, "anvil")
    # tools on hooks along the front: a hammer, snips, a mallet
    z = -7.6
    m.box(T, -6.0, 10.6, z, 6.0, 11.1, z + 0.3, brass, name="hooks")
    m.box(T, -4.9, 6.4, z - 0.3, -4.4, 10.8, z + 0.2, wood, name="hammer")
    m.box(T, -5.9, 10.2, z - 0.5, -3.5, 11.0, z + 0.3, STEEL, name="hammer_head")
    m.box(T, 3.7, 6.8, z - 0.3, 4.3, 10.6, z + 0.2, wood, name="mallet")
    m.box(T, 2.8, 9.8, z - 0.8, 5.2, 11.2, z + 0.4, M.leather((156, 104, 60)), name="mallet_head")
    for s in (-1, 1):
        m.box(T, s * 0.3 - 0.2, 6.6, z - 0.2, s * 0.3 + 0.2, 9.2, z + 0.1, M.flat((190, 44, 36)), rot=(0, 0, s * 9), pivot=(0, 9.2, z), name="snips_grip")
        m.box(T, s * 0.15 - 0.2, 9.0, z - 0.2, s * 0.15 + 0.2, 11.0, z + 0.1, STEEL, rot=(0, 0, s * -4), pivot=(0, 9.2, z), name="snips_blade")
    # the English wheel: its frame up from the back and over, the big wheel under the end of it, and the little one in the table
    m.box(T, -1.7, TOP, 5.0, 1.7, 14.2, 8.0, GREEN, name="frame_foot")
    m.box(T, -1.0, 14.2, 5.7, 1.0, 22.6, 7.7, GREEN, name="post")
    m.box(T, -1.0, 21.4, -1.6, 1.0, 23.4, 7.7, GREEN, name="arm")
    m.box(T, -0.9, 19.4, 3.6, 0.9, 21.4, 5.7, GREEN, rot=(45, 0, 0), pivot=(0, 21.4, 5.7), name="brace")
    P.tube(m, T, (0, 23.4, 0), (0, 24.6, 0), 0.5, M.chrome, 10, "screw")
    m.rod(T, (-1.6, 24.4, 0), (1.6, 24.4, 0), 0.25, IRON, "screw_bar")
    for s in (-1, 1):
        m.box(T, min(s * 0.95, s * 1.25), 16.0, -0.8, max(s * 0.95, s * 1.25), 21.4, 0.8, IRON, name="fork")
    P.tube(m, T, (-0.85, 17.2, 0), (0.85, 17.2, 0), 2.6, STEEL, 18, "wheel")
    P.tube(m, T, (-1.5, 17.2, 0), (1.5, 17.2, 0), 0.45, M.chrome, 8, "axle")
    m.box(T, -1.5, TOP, -0.9, 1.5, TOP + 0.35, 0.9, IRON, name="cradle")
    # clamps, and a rule along the front edge
    for x in (-6.6, 6.6):
        m.box(T, x - 0.6, TOP, -7.4, x + 0.6, TOP + 0.9, -5.4, M.flat((196, 60, 40)), name="clamp")
        m.rod(T, (x, TOP + 0.6, -6.4), (x, TOP + 2.0, -6.4), 0.25, M.chrome, "clamp_screw")
    m.box(T, -5.4, TOP, -7.8, 5.4, TOP + 0.08, -7.2, M.slats((226, 208, 122), (90, 78, 30), size=1.0, thick=0.85, vertical=True), name="rule")
    return m


MODELS = {"sheet_metal_bench": sheet_metal_bench}
