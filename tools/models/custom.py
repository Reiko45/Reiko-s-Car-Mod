"""Builds the parts custom cars are put together from: python3 tools/models/custom.py engine_v8 hood_scoop  (or: all).

    --look OUT.png          only draw them, in every size, on a sheet
    --part 2/4              only the second quarter of them, to share the work out
    --sizes                 only write frames.json (custom_dims.py's sizes, for the game)

Each part is described in custom_*.py: a function of the module it goes on (a front, a cabin, a rear, a size of car, a whole
frame) that returns a Model. A part has these bones: `body` (the paintwork, tinted), `trim`, `lights`, `signal_l` and
`signal_r`, as a whole vehicle has, and `up_paint`, `up_trim` and `up_lights` for what's only there under a roof (window
glass, rear pillars); and `move` and `move_paint` for the piece of it that moves in use (a ramp, a jack's leg, a plow's blade).
What opens about a hinge is on `leaf_paint`, `leaf_trim` and `leaf_lights`, and what turns on that again on `tip_paint` and
`tip_trim`: how they go is for com.reiko.cars.custom.Leaves to say. (`up_leaf_paint` and so on both open and are only there under a roof.)
It's written as a little mesh and a texture of its own, assets/reikocars/custom/<part>/<variant>, which the game puts together
into one model and one texture for each car (client/custom/CustomLook.java). What can be upholstered has another picture beside it,
<variant>.cover.png, which says where on its panels each texel is: see covers.py.
"""
import argparse
import contextlib
import importlib
import json
import math
import os
import struct
import sys
import time

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import bike_dims as B  # noqa: E402
import covers  # noqa: E402
import custom_dims as D  # noqa: E402
import kit  # noqa: E402
import parts as shapes  # noqa: E402
import view  # noqa: E402
from kit import DETAIL, ORDER, S, Face, face_uv  # noqa: E402

BOOKS = ("custom_frames", "custom_mech", "custom_wheels", "custom_front", "custom_cabin", "custom_rear", "custom_bits", "custom_inside", "custom_seats", "custom_shifters", "custom_gauges", "custom_electric", "custom_charms", "custom_kits", "custom_extras", "custom_moving", "custom_sound", "custom_engine", "custom_bike_engine", "custom_trailers", "custom_addons", "custom_wild", "custom_rigs", "custom_wiring", "custom_rods", "custom_weather", "custom_emergency", "custom_campers", "custom_gears", "custom_security", "custom_assist", "custom_brakes", "custom_sheet", "custom_crash", "restomods", "custom_expedition", "custom_setup", "custom_axles", "custom_turbo", "custom_blower", "custom_fuel", "custom_nitrous", "custom_cooling", "custom_workshop",
         "bike_frames", "bike_wheels", "bike_engines", "bike_body", "bike_bits", "bike_electric",
         "toy_frames", "toy_wheels", "toy_engines", "toy_body", "toy_bits",
         "farm_parts")
OUT = os.path.join(kit.ROOT, "src/main/resources/assets/reikocars/custom")
BONES = ("body", "trim", "lights", "signal_l", "signal_r", "up_paint", "up_trim", "up_lights", "glow", "move", "move_paint",
         "leaf_paint", "leaf_trim", "leaf_lights", "tip_paint", "tip_trim", "up_leaf_paint", "up_leaf_trim", "up_leaf_lights")  # numbered in this order in the files
UPPER = ("up_paint", "up_trim", "up_lights", "up_leaf_paint", "up_leaf_trim", "up_leaf_lights")


class Part(kit.Model):
    fixed = UPPER
    wells = ()  # what the wheels' boxes take up of the room it's in (custom_dims.py's wheel_rooms)
    hole = None  # where a counter's hole goes in it (custom_dims.py's HOLES)
    bend = None  # what its corners go through once it's painted (custom_dims.py's bends)
    small = 1.0  # how big it is, against how big it's drawn (custom_turbo.py's SMALL)

    def __init__(self, id):
        super().__init__(id, id)

    def _group(self, c):
        """(What opens throws no shadow on the car, nor hides any of it: it isn't always there.)"""
        name = c.bone.top().name
        return name[:4] if name[:4] in ("leaf", "tip_") else "leaf" if name.startswith("up_leaf") else super()._group(c)

    def finish(self, rays=32, cull=True, reach=9.0, strength=0.62):
        kit.MIRROR = True
        try:
            super().finish(rays, cull, reach, strength)
        finally:
            kit.MIRROR = False
        self._sheet()
        return self

    def _sheet(self):
        """Packs the faces that are drawn, each once, into a texture as small as it goes; and lists them."""
        faces, blocks, byshape = [], [], {}
        for c in self.cubes:
            size = c.size()
            M = c.matrix()
            detail = sorted(size)[1] * self.small < DETAIL
            # what's only there when somebody lives in the back, and what isn't then (the poles down the middle of a coach)
            detail = int(detail) | (4 if c.name.startswith("home_") else 8 if c.name == "aisle_pole" else 0)
            detail |= 16 if c.name.startswith("home_") or c.name in ("box_lining", "box_ceiling") else 0
            for name in ORDER:
                if name not in c.alpha or (c.seen is not None and name not in c.seen):
                    continue
                F = Face(c, name)
                u1, v1, u2, v2 = [t * S for t in face_uv(name, *c.uv, *size)]
                x, y = int(round(min(u1, u2))), int(round(min(v1, v2)))
                if name in ("up", "down"):
                    x, y = int(round(u1)), int(round(c.uv[1] * S))
                block = self.tex[y:y + F.nv, x:x + F.nu]
                if self.wells and (not self.id.startswith("rear_") or c.name in ("home_floor", "home_wall", "home_step", "load_floor", "box_lining")):
                    block = block.copy()
                    for x0, x1, z, half, top in self.wells:
                        block[(np.abs(F.x) > x0) & (np.abs(F.x) < x1) & (np.abs(F.z - z) < half) & (F.y < top), 3] = 0
                if not (block[..., 3] > 0).any():
                    continue
                mat = c.mat.get(name, c.mat.get("*")) if isinstance(c.mat, dict) else c.mat
                cover = mat.cover(F) * (block[..., 3:] > 0) if hasattr(mat, "cover") else np.zeros(block.shape[:2] + (3,), np.uint8)
                block = np.concatenate([block, cover], -1)
                uv = np.array([[u2, v1], [u1, v1], [u1, v2], [u2, v2]], float) - [x, y]
                k, flip = self._same(block, blocks, byshape)
                if flip & 1:
                    uv[:, 0] = F.nu - uv[:, 0]
                if flip & 2:
                    uv[:, 1] = F.nv - uv[:, 1]
                corners, n = view.FACES[name]
                pts = np.array([[(c.lo, c.hi)[q][i] for i, q in enumerate(cn)] + [1] for cn in corners])
                faces.append((c.bone.top().name, detail, (pts @ M.T)[:, :3], M[:3, :3] @ np.array(n, float), uv, k))
        items = sorted(((i, (b.shape[1], b.shape[0])) for i, b in enumerate(blocks)), key=lambda kv: (-kv[1][1], -kv[1][0]))
        area = sum(w * h for _, (w, h) in items)
        wide = max([w for _, (w, h) in items] + [16])
        best = None
        for k in (0.8, 1.0, 1.25, 1.6):
            W = max(wide, 16 * math.ceil(math.sqrt(area) * k / 16))
            places = kit.pack(items, W, 100000)
            H = max(places[i][1] + h for i, (w, h) in items)
            if best is None or W * H < best[0] * best[1]:
                best = (W, H, places)
        W, H, places = best
        self.sheet, self.cover = np.zeros((H, W, 4), np.uint8), np.zeros((H, W, 3), np.uint8)
        for i, b in enumerate(blocks):
            x, y = places[i]
            self.sheet[y:y + b.shape[0], x:x + b.shape[1]] = b[..., :4]
            self.cover[y:y + b.shape[0], x:x + b.shape[1]] = b[..., 4:]
        # (What hangs from the mirror is made bigger than it is, so that there are texels enough for faces and spots.)
        size = 0.68 if self.id.startswith("charm_") else self.small
        self.faces = [(bone, detail, p * size, n, uv + places[k]) for bone, detail, p, n, uv, k in faces]
        if self.bend is not None:
            self.faces = [(bone, detail, *piece) for bone, detail, p, n, uv in self.faces for piece in self._bent(p, n, uv)]
        if self.hole is not None:
            self.faces = [out for face in self.faces for out in self._knocked(*face)]

    def _knocked(self, bone, detail, p, n, uv):
        """A face of a side that a counter's hole may be cut in, in as many pieces as that takes: what's in the hole is marked with
        a 2 in `detail`, and the game leaves it out when there's a counter there."""
        room, back = D.ROOMS[self.hole[0]], self.hole[1]
        (z0, z1), y0, y1 = room.hole, room.y0, room.y1
        side = np.abs(p[:, 0]).min() > room.size.W * 0.62 and (self.id.startswith("door_") or p[:, 0].min() > 0)
        if not side or "leaf" in bone:
            return [(bone, detail, p, n, uv)]
        rest, out = [(p, uv)], []
        for axis, at, keep in ((2, z0 + back, 1), (2, z1 + back, -1), (1, y0, 1), (1, y1, -1)):
            inside = []
            for q, t in rest:
                for sign, piece in self._halves(q, t, axis, at):
                    (inside if sign == keep else out).append(piece)
            rest = inside
        return [(bone, int(detail), q, n, t) for q, t in out] + [(bone, int(detail) | 2, q, n, t) for q, t in rest]

    @staticmethod
    def _halves(p, uv, axis, at):
        """A rectangle cut in two across `axis`: along whichever way of its own is nearer to that. One on a slant goes whole."""
        v = p[:, axis] - at
        if v.min() > -0.02:
            return [(1, (p, uv))]
        if v.max() < 0.02:
            return [(-1, (p, uv))]
        for a, b, c, d in ((0, 1, 2, 3), (1, 2, 3, 0)):  # from edge a-d to edge b-c
            if abs(v[a] - v[d]) < 0.05 and abs(v[b] - v[c]) < 0.05:
                t = v[a] / (v[a] - v[b])
                new = lambda w: (w[a] + (w[b] - w[a]) * t, w[d] + (w[c] - w[d]) * t)
                out = []
                for one in (True, False):
                    q, s = p.copy(), uv.copy()
                    (i, j) = (b, c) if one else (a, d)
                    q[i], q[j] = new(p)
                    s[i], s[j] = new(uv)
                    out.append(((1 if v[a] > 0 else -1) if one else (1 if v[b] > 0 else -1), (q, s)))
                return out
        return [(1 if v.mean() > 0 else -1, (p, uv))]

    def _bent(self, p, n, uv, deep=0):
        """A face bent into shape: in as many flat pieces as it takes to look round."""
        at = self.bend(np.concatenate([p, [(p[0] + p[1]) / 2, (p[3] + p[2]) / 2, (p[1] + p[2]) / 2, (p[0] + p[3]) / 2]]))
        a, b = (max(np.linalg.norm(at[i] - (at[c] + at[d]) / 2) for i, c, d in e) for e in (((4, 0, 1), (5, 3, 2)), ((6, 1, 2), (7, 0, 3))))
        if max(a, b) < 0.05 or deep > 7:
            new = np.cross(at[2] - at[0], at[3] - at[1])
            L = np.linalg.norm(new)
            if L < 1e-9:
                return []
            return [(at[:4], new / L * (1 if np.cross(p[2] - p[0], p[3] - p[1]) @ n > 0 else -1), uv)]
        mid = lambda v, i, j: (v[i] + v[j]) / 2
        if a >= b:
            cut = lambda v: (np.array([v[0], mid(v, 0, 1), mid(v, 3, 2), v[3]]), np.array([mid(v, 0, 1), v[1], v[2], mid(v, 3, 2)]))
        else:
            cut = lambda v: (np.array([v[0], v[1], mid(v, 1, 2), mid(v, 0, 3)]), np.array([mid(v, 0, 3), mid(v, 1, 2), v[2], v[3]]))
        return [piece for q, t in zip(cut(p), cut(uv)) for piece in self._bent(q, n, t, deep + 1)]

    @staticmethod
    def _same(block, blocks, byshape):
        """The block that looks like this one (turned over, perhaps), so the two share it; or this one, added."""
        b = block.astype(np.int16)
        mine = byshape.setdefault(block.shape, [])
        for flip in (0, 1, 2, 3):
            f = b[:, ::-1] if flip & 1 else b
            f = f[::-1] if flip & 2 else f
            for i, other in mine:
                d = np.abs(f - other)
                if d[..., 4:].any():
                    continue  # (its cover's sewn another way)
                if d[..., 3].max() < 9 and d[..., :3][other[..., 3] > 0].mean() < 5:
                    return i, flip
        blocks.append(block)
        mine.append((len(blocks) - 1, b))
        return len(blocks) - 1, 0

    def picture(self, cover=None):
        """As a view.Mesh, in `cover` (what `covers.dress` takes), or in what it comes in."""
        m = view.Mesh()
        m.tex = covers.dress(self.sheet, self.cover, *(cover or factory(self.id))) if self.cover.any() else self.sheet
        for bone, _, p, n, uv in self.faces:
            m.pos.append(p)
            m.nrm.append(n)
            m.uv.append(uv)
            m.tint.append(kit.painted(bone))
            m.bone.append(bone)
        return m

    def write(self, path):
        """The mesh: for each bone its name's number, whether it's small detail (1), goes when there's a counter there (2), or is only there when somebody lives in the back (4), or when nobody does (8), and whether the lamps in there light it (16), and its faces: four corners in 1/128 pixels
        and texels (in 1/8s), and the way it faces. A bumper's ends with where its license plate goes: how high, how far back, how
        wide and how tall. What its gauges' needles go on is beside it, in <variant>.dials.json (custom_gauges.py)."""
        os.makedirs(os.path.dirname(path), exist_ok=True)
        kit.compact(Image.fromarray(self.sheet)).save(path + ".png", optimize=True)
        if self.cover.any():
            Image.fromarray(self.cover).save(path + ".cover.png", optimize=True)
        elif os.path.exists(path + ".cover.png"):
            os.remove(path + ".cover.png")
        dials = path + ".dials.json"
        if getattr(self, "dials", None):
            json.dump([{k: [round(q, 3) for q in v] if isinstance(v, list) else round(v, 3) if isinstance(v, float) else v for k, v in d.items()} for d in self.dials],
                      open(dials, "w"), separators=(",", ":"))
        elif os.path.exists(dials):
            os.remove(dials)
        groups = {}
        for bone, detail, p, n, uv in self.faces:
            groups.setdefault((BONES.index(bone), int(detail)), []).append((p, n, uv))
        out = [struct.pack(">HHB", self.sheet.shape[1], self.sheet.shape[0], len(groups))]
        for (bone, detail), fs in sorted(groups.items()):
            out.append(struct.pack(">BBH", bone, int(detail), len(fs)))
            for p, n, uv in fs:
                out.append(struct.pack(">12h", *np.clip(np.round(p * 128), -32768, 32767).astype(int).ravel()))
                out.append(struct.pack(">3b", *np.round(n * 127).astype(int)))
                out.append(struct.pack(">8H", *np.clip(np.round(uv * 8), 0, 65535).astype(int).ravel()))
        for y, z, w, h in [p for p in self.plates if p][:1]:
            if self.bend is not None:
                _, y, z = self.bend(np.array([[0, y, z]], float))[0]
            out.append(struct.pack(">4h", *(int(round(v * 128)) for v in (y, z, w, h))))
        open(path + ".mesh", "wb").write(b"".join(out))


def factory(id):
    """What a part comes covered in: tools/custom/partslist.py says."""
    sys.path.insert(1, os.path.join(kit.ROOT, "tools/custom"))
    import partslist
    return partslist.cover(id)


def books():
    """Every part: its id, the kind of thing it's made for (see variants), and what makes it."""
    out = {}
    for b in BOOKS:
        if os.path.exists(os.path.join(os.path.dirname(os.path.abspath(__file__)), b + ".py")):
            book = importlib.import_module(b)
            out.update(book.PARTS)
            for id, fn in getattr(book, "ALSO", {}).items():  # what a motorcycle has too, in another shape for each off-road toy's frame
                kind, bike = out[id]
                out[id] = (kind + "+toy", lambda m, what, bike=bike, toy=fn: (toy if hasattr(what, "astride") else bike)(m, what))
    opened = importlib.import_module("custom_rods").opened  # (what a set of fenders is where the wheels are out in the open)
    return {id: (kind, opened(id, fn)) if id.startswith("fenders_") and not id.startswith("fenders_handmade") else (kind, fn) for id, (kind, fn) in out.items()}


def variants(kind):
    """What a part is made once for: everything (one size fits all), or each front, cabin, rear, size of car, axle, tail, frame
    or wheel, or way it points; or, for what goes inside an engine, each sort of block it fits, with "one" for how it looks by itself.
    What goes in an electric motor's made for each housing the same way. Or, for a motorcycle's, each of their frames (or those with springs behind), engines (or those that burn something) or wheels, and
    for exhausts both: the back half's made for the frame, and the front half for the engine. "rear:h" is only the ones of that size.
    What off-road toys have is in toy_bits.py."""
    if "+" in kind:
        return {k: arg for one in kind.split("+") for k, arg in variants(one).items()}
    kind, _, size = kind.partition(":")
    if kind.startswith("toy") or kind.startswith("ski"):
        import toy_bits
        return toy_bits.variants(kind, size)
    if size:
        return {k: arg for k, arg in variants(kind).items() if arg.size.id == size}
    farm = importlib.import_module("farm_parts").variants(kind)
    if farm:
        return farm
    if kind in ("engine", "piston", "diesel", "rotary", "head", "cast"):
        import custom_engine
        if kind == "cast":  # a block somebody's cast themselves: each shape there is to stretch to size
            return {"one": None} | custom_engine.CASTABLE
        fits = {"engine": lambda f: True, "piston": lambda f: f.kind != "rotary", "diesel": lambda f: f.diesel, "rotary": lambda f: f.kind == "rotary", "head": lambda f: f.kind != "rotary"}[kind]
        return {"one": None} | {k: f for k, f in (custom_engine.FAMILIES | (custom_engine.DIESELS if kind in ("diesel", "head") else {})).items() if fits(f)}
    if kind.startswith("bikes"):  # and each of a motorcycle's engines, built the same way
        import custom_bike_engine
        return {"one": None} | custom_bike_engine.VARIANTS[kind]
    if kind in ("trailer", "tball", "tfifth", "taxles"):
        import custom_trailers
        return {"trailer": custom_trailers.TRAILERS, "tball": custom_trailers.TBALL, "tfifth": custom_trailers.TFIFTH, "taxles": custom_trailers.TAXLES}[kind]
    if kind in ("bogie", "hull", "link") or kind.startswith("roller_"):
        import custom_wild
        return custom_wild.rollers(kind[7:]) if kind.startswith("roller_") else {"bogie": custom_wild.BOGIES, "hull": custom_wild.HULLS, "link": custom_wild.LINKS}[kind]
    if kind in ("square", "hold", "deep"):
        import custom_expedition
        return {"square": custom_expedition.SQUARE, "hold": custom_expedition.HOLDS, "deep": custom_expedition.DEEP}[kind]
    if kind == "motor":
        import custom_electric
        return {"one": None} | custom_electric.MOTORS
    if kind in ("gearcase", "teeth", "drive"):  # for each length of gearbox, with each lot of teeth, or in each frame; and as they are on the stand
        import custom_gears
        return {"gearcase": custom_gears.LENGTHS, "teeth": custom_gears.GEARS, "drive": {"one": None} | D.FRAMES}[kind]
    if kind in ("piped", "water"):  # what they're bent from as well; and what's out in front of the car besides
        import custom_turbo
        return {"piped": custom_turbo.PIPED, "water": custom_turbo.WATER}[kind]
    if kind in ("cased", "rotored", "cutfrom"):  # for each case a supercharger's built up from; and what rotors and belts are cut from
        import custom_blower
        return custom_blower.VARIANTS[kind]
    if kind.startswith("fuel_"):  # which way it faces, and what there's one of for each cylinder
        import custom_fuel
        return custom_fuel.VARIANTS[kind]
    if kind.startswith("nos_"):  # what's bent in the game, what there's one of for each cylinder, and how each looks in its place
        import custom_nitrous
        return custom_nitrous.VARIANTS[kind]
    if kind.startswith("cool_"):  # and what's cut to size in the game besides
        import custom_cooling
        return custom_cooling.VARIANTS[kind]
    if kind == "ready":
        import restomods
        return {id: id for id in restomods.TYPES}
    return {"one": {"one": None}, "room": D.ROOMS, "nook": {k: r for k, r in D.ROOMS.items() if r.nook}, "box": {k: D.REARS[k] for k in D.BOXED}, "front": D.FRONTS, "cabin": D.CABINS, "door": D.DOORS, "rear": D.REARS,
            "size": D.SIZES, "steer": {k: s for k, s in D.AXLES.items() if k not in "td"}, "axle": D.AXLES, "tail": {k: s for k, s in D.AXLES.items() if k != "d"}, "way": {"back": None, "up": None},
            "mount": {"floor": 1, "under": -1}, "camera": {"cam": "cam", "screen": "screen"}, "alarm": {"led": "led", "box": "box"}, "cruise": {"stalk": "stalk", "nose": "nose"}, "stalk": {"stalk": "stalk"}, "foot": {"foot": "foot"}, "balance": {"foot": "foot", "knob": "knob"}, "park": {"eye": "eye", "panel": "panel"}, "speaker": {"pod": None} | {k: d for k, d in D.DOORS.items() if d.front},
            "frame": D.FRAMES, "wheel": {str(r): r for r in D.WHEELS},
            "cell": {"one": 14.0, "tall": 22.4},  # (under a roof; and out in the open, as high as the cab in front of it)
            "module": {"one": None, "side": "side", "up": "up"}, "onbike": {"one": None, "bike": "bike"},  # (a battery's modules, coolers and ports, on a car and on a motorcycle)
            "bike": B.FRAMES, "sprung": {k: f for k, f in B.FRAMES.items() if not f.hard}, "bike_engine": B.ENGINES, "bike_gas": B.GAS, "bike_wheel": B.WHEELS,
            "bike_pipes": B.FRAMES | B.GAS, "shock": {"one": 1.0, "mono": 1.28}}[kind]  # (one of a pair, or a fatter one by itself)


def make(id, kind, fn, variant, **k):
    import custom_blower
    import custom_cooling
    import custom_fuel
    import custom_nitrous
    import custom_turbo
    m = Part(id)
    m.small = 1.0 / custom_turbo.BIG if id.startswith(custom_turbo.SMALL + custom_blower.SMALL + custom_fuel.SMALL + custom_nitrous.SMALL + custom_cooling.SMALL) else 1.0
    arg = variants(kind)[variant]
    kind = kind.partition(":")[0]
    m.bend = D.BENDS.get((kind, variant)) or (getattr(arg, "bend", None) if kind not in ("frame", "drive") else None)
    if kind != "rear" or id in ("rear_panel", "rear_wagon"):
        m.hole = D.HOLES.get((kind, variant))
    m.wells = D.wheel_rooms(id, kind, variant)
    shapes.SNUG = True
    try:
        for z, what in [(0.0, arg)] if arg is None else D.goes(id, kind, variant, arg):
            with m.placed((0, 0, 0), (0, 0, 0), (0, 0, z)) if z else contextlib.nullcontext():
                fn(m) if arg is None else fn(m, what)
    finally:
        shapes.SNUG = False
    if m.bend is not None:
        for d in getattr(m, "dials", ()):
            d["at"] = [float(v) for v in m.bend(np.array([d["at"]]))[0]]
    return m.finish(**k)


def together(pieces):
    """One view.Mesh from [(mesh, (x, y, z)[, turned over[, turned about[, leaned back, in degrees]]])]."""
    out, y = view.Mesh(), 0
    W = max(m.tex.shape[1] for m, *_ in pieces)
    tex = []
    for m, at, *how in pieces:
        mirror, about, tilt = (list(how) + [False, False, 0])[:3]
        s = np.array([-1 if mirror != about else 1, 1, -1 if about else 1])
        lean = view.euler(tilt, 0, 0).T
        for p, n, uv, t in zip(m.pos, m.nrm, m.uv, m.tint):
            out.pos.append(p * s @ lean + np.array(at))
            out.nrm.append(n * s @ lean)
            out.uv.append(uv + np.array([0, y]))
            out.tint.append(t)
        pad = np.zeros((m.tex.shape[0], W, 4), np.uint8)
        pad[:, :m.tex.shape[1]] = m.tex
        tex.append(pad)
        y += m.tex.shape[0]
    out.tex = np.concatenate(tex)
    out.pos, out.nrm, out.uv, out.tint = np.array(out.pos), np.array(out.nrm), np.array(out.uv), np.array(out.tint)
    return out


def assemble(frame, parts, known, rays=12, skip=(), up=lambda slot: 0.0):
    """A whole car's pieces for `together`: `parts` is {slot: part}, with one for every wheel at rim, tire and brakes. `up` is how much
    higher than it's made what's in a slot is."""
    import custom_extras
    import custom_kits
    import custom_mech
    f = D.FRAMES[frame]
    at, out = D.places(f), []
    at["exhaust_tips"] = [p + (False, False) for p in custom_extras.places(f).get(parts.get("exhaust"), ())]
    parts = dict(parts, frame="frame")
    for k in ("rim", "tire", "brakes"):
        if k in parts:
            v = parts.pop(k)
            parts |= {k + "_" + c[0]: v for c in D.CORNERS}
    if parts.get("fenders"):
        parts["fenders_rear"] = parts["fenders"] + "_rear"
    if "door" in parts:
        v = parts.pop("door")
        parts |= {k: v for k in ("door_fl", "door_fr", "door_rl", "door_rr")}
    opened = parts.get("roof") in ("roof_open", "roof_targa", "roof_folding", "roof_flip", None)
    cache = {}
    for slot, id in parts.items():
        if slot in ("intake", "boost", "ignition", "alternator", "transmission"):
            v, x, y, z, m, t = at["engine"][0]
            dx, dy, dz = D.on_engine(custom_mech.ENGINES[parts["engine"]], slot, id, parts.get("boost") == "supercharger_roots")
            spots = [(v, x + (-dx if t else dx), y + dy, z + (-dz if t else dz), m, t)]
        else:
            if slot == "fuel_tank" and id.startswith("pack"):
                slot = "battery_pack"
            if slot == "differential" and parts.get("drivetrain") == "drive_front":
                slot = "front_differential"
            spots = at.get(slot, ())
        wide = custom_kits.WIDE.get(str(parts.get("fenders"))[8:], 0) if slot[-3:] in ("_fl", "_fr", "_rl", "_rr") and slot[:4] != "door" else 0
        for v, x, y, z, m, t in spots:
            v = v or "one"
            x += wide * np.sign(x) * (abs(x) > 4)
            if (id, v) not in cache:
                cache[id, v] = make(id, *known[id], v, rays=rays).picture()
            mesh = cache[id, v]
            if opened and any(b in UPPER for b in mesh.bone):
                keep = [i for i, b in enumerate(mesh.bone) if b not in UPPER]
                new = view.Mesh()
                new.tex = mesh.tex
                for n in ("pos", "nrm", "uv", "tint", "bone"):
                    setattr(new, n, [getattr(mesh, n)[i] for i in keep])
                mesh = cache[id, v] = new
            out.append((mesh, (x, y + up(slot), z), m, t))
    return out


def assemble_trailer(id, parts, known, rays=12):
    """The same for a trailer: `parts` is {slot: part}, with "axles", "rims" and "tires" for all it has room for."""
    import custom_trailers as T
    t = T.TRAILERS[id]
    at, out, cache = T.places(t), [], {}
    parts = dict(parts, frame="trailer_frame")
    n = parts.pop("count", len(t.axles))
    for k, slots in (("axles", ("axle_1", "axle_2", "axle_3")), ("rims", ("rim_fl", "rim_fr", "rim_rl", "rim_rr", "rim_3l", "rim_3r")), ("tires", ("tire_fl", "tire_fr", "tire_rl", "tire_rr", "tire_3l", "tire_3r"))):
        if k in parts:
            v = parts.pop(k)
            parts |= {s: v for i, s in enumerate(slots) if s in at and i // (len(slots) // 3) < n}
    for slot, part in parts.items():
        for v, x, y, z, m, a in at[slot]:
            v = v + "_%d" % n if slot == "trailer_fenders" else v or "one"
            if (part, v) not in cache:
                cache[part, v] = make(part, *known[part], v, rays=rays).picture()
            out.append((cache[part, v], (x, y, z), m, a))
    return out


def assemble_bike(frame, parts, known, rays=12, cache=None):
    """The same for a motorcycle: `parts` is a list of ids."""
    import bike_bits
    f = B.FRAMES[frame]
    cache = {} if cache is None else cache
    out = []
    for id, v, *at in bike_bits.pieces(f, parts):
        if (id, v) not in cache:
            cache[id, v] = make(id, *known[id], v, rays=rays).picture()
        x, y, z, mirrored, turned, tilt = at
        out.append((cache[id, v], (x, y, z), mirrored, turned, tilt))
    return out


def assemble_toy(frame, parts, known, rays=12, cache=None):
    """The same for an off-road toy: `parts` is a list of ids."""
    import toy_bits
    cache = {} if cache is None else cache
    out = []
    for id, v, *at in toy_bits.pieces(toy_bits.D.TOYS[frame], parts):
        if (id, v) not in cache:
            cache[id, v] = make(id, *known[id], v, rays=rays).picture()
        x, y, z, mirrored, turned, tilt = at
        out.append((cache[id, v], (x, y, z), mirrored, turned, tilt))
    return out


def assemble_farm(frame, parts, known, rays=12, cache=None, up=lambda slot: 0.0):
    """The same for a tractor or a combine, or (when `frame` is one of theirs) for what one pulls: `parts` is {slot: part}, with one for every
    wheel at rim, tire and brakes ("rim_front" and so on for those in front, where they differ)."""
    import farm_dims as FD
    import farm_wheels
    import custom_mech
    pulled = frame in FD.IMPLEMENTS
    t = (FD.IMPLEMENTS if pulled else FD.TRACTORS)[frame]
    at = FD.implement_places(t) if pulled else FD.places(t)
    cache, out = {} if cache is None else cache, []
    parts = dict(parts, frame="farm_imp_frame" if pulled else "farm_frame")
    for k in ("rim", "tire", "brakes"):
        front, rear = parts.pop(k + "_front", None) or parts.get(k), parts.pop(k, None)
        for c in ("fl", "fr", "rl", "rr"):
            v = front if c[0] == "f" else rear
            if v and k + "_" + c in at:
                parts[k + "_" + c] = v
    if "door" in parts:
        parts["door_fl"] = parts["door_fr"] = parts.pop("door")
    engines = custom_mech.ENGINES | farm_wheels.ENGINES
    for slot, id in parts.items():
        if slot in ("intake", "boost", "ignition", "alternator", "transmission"):
            v, x, y, z, m, a = at["engine"][0]
            dx, dy, dz = D.on_engine(engines[parts["engine"]], slot, id, parts.get("boost") == "supercharger_roots")
            spots = [(v, x + dx, y + dy, z + dz, m, a)]
        else:
            spots = list(at.get("snow_plow" if slot == "plow" and not id.startswith("farm_") else slot, ()))
        if slot == "axle_front" or slot == "front_suspension" and id == "farm_axle_tight":
            pass
        for v, x, y, z, m, a in spots:
            if slot[-3:] in ("_fl", "_fr") and slot[:4] != "door" and parts.get("front_suspension") == "farm_axle_tight":
                x = math.copysign(t.tight, x)
            v = v or "one"
            more = [(x, m)]
            if slot.startswith("tire_") and parts.get("rim" + slot[4:]) == "farm_rim_dual":
                w = FD.WHEELS[v]
                more.append((x + math.copysign(w.w + FD.DUAL, x), m))
            if slot == "tool" and parts.get("wings"):
                out += [(piece, (0, y, z), mirrored, False) for mirrored in (False, True) for piece in [_made(cache, known, id, "wing", rays)]]
            for xx, mm in more:
                out.append((_made(cache, known, id, v, rays), (xx, y + up(slot), z), mm, a))
    return out


def _made(cache, known, id, v, rays):
    if (id, v) not in cache:
        cache[id, v] = make(id, *known[id], v, rays=rays).picture()
    return cache[id, v]


def sizes():
    """frames.json: what the game needs to know of all this; and trailers.json (custom_trailers.py)."""
    import custom_trailers
    custom_trailers.sizes()
    import custom_blower
    import custom_assist
    import custom_cooling
    import custom_extras
    import custom_fuel
    import custom_gears
    import custom_mech
    import custom_nitrous
    import custom_turbo
    import custom_wild
    import custom_sound
    frames = {}
    for f in D.FRAMES.values():
        s, c, r = f.size, f.cabin, f.rear
        frames[f.id] = {
            "size": s.id, "bay": f.bay, "lift": f.lift, "wheels": list(f.wheels), "radius": f.on.r, "rear_engine": f.rear_engine, "nose": f.nose, "tail": f.tail, "cowl": f.cowl, "bulkhead": f.bulk,
            "axles": [f.axles[0], round(sum(f.back) / len(f.back), 2)], "width": s.W, "belt": s.belt, "eave": s.eave, "roof": s.roof, "floor": s.floor, "track": f.on.track,
            "hood": [f.front.nose, s.belt, f.front.len], "seats": [[q * round(D.seat_x(s), 2), s.seat, round(f.cowl + z, 2)] for z in c.rows for q in (-1, 1)],
            "deck": r.deck, "sleeper": r.sleeper, "doors": 2 * min(2, len(c.rows)), "cut": D.cut(f)[0], "section": D.cut(f)[1], "posts": D.posts(f), "places": {k: [[v, round(x, 3), round(y, 3), round(z, 3), int(m), int(t)] for v, x, y, z, m, t in ps] for k, ps in (D.places(f) | custom_assist.sensors(f)).items()},
            "tips": {k: [[v, round(x, 3), round(y, 3), round(z, 3), 0, 0] for v, x, y, z in ps] for k, ps in custom_extras.places(f).items()},
            "mufflers": {k: [[v, round(x, 3), round(y, 3), round(z, 3), 0, 0] for v, x, y, z in ps] for k, ps in custom_sound.mufflers(f).items()}} | D.joins(f)
        if custom_wild.loops(f):
            frames[f.id]["tracks"] = custom_wild.loops(f)
    import bike_bits
    import bike_engines
    for f in B.FRAMES.values():
        spots = lambda ps: [[v, *(round(float(q), 3) for q in (x, y, z)), int(m), int(t), *([round(tilt, 3)] if tilt else [])] for v, x, y, z, m, t, tilt in ps]
        frames[f.id] = {
            "bike": True, "bay": f.bay, "wheels": [f.rf, f.rr], "axles": [f.a, f.b], "nose": f.nose, "tail": f.tail, "width": 4.2, "rake": f.rake, "head": round(f.face[1], 3),
            "neck": [round(q, 3) for q in f.on_fork(f.neck, B.OFF)], "pivot": [round(q, 3) for q in f.pivot], "belt": round(f.sy, 3), "roof": round(f.hips[0][0] + 12.0, 3), "floor": round(f.gear[0], 3),
            "seats": [[0, round(y, 3), round(z, 3)] for y, z in f.hips], "places": {k: spots(ps) for k, ps in bike_bits.places(f).items()},
            "tips": {k: spots([(v, x, y, z, 0, 0, 0) for v, x, y, z in bike_bits.pipe_ends(f, k)]) for k in bike_engines.PARTS if k.startswith("pipes_")},
            # What a frame of somebody's own starts from (see BikeStance.java).
            "stance": {"front": f.front.id, "rear": f.rear.id, "neck": f.neck, "gear": list(f.gear), "spine": list(f.spine), "seat": [f.sy, f.s0, f.s1, f.climb], "tank": round(f.tank, 3),
                       "hard": f.hard, "style": f.style} | ({"pillion": f.hips[1][1]} if len(f.hips) > 1 and f.s1 < f.hips[1][1] else {})}
    import toy_bits
    import toy_dims
    import toy_engines
    for t in toy_dims.TOYS.values():
        skid = toy_dims.SKIDS.get(t.id)
        frames[t.id] = {
            "toy": t.style, "bay": t.bay, "wheels": [t.rf, skid.hub if skid else t.rr], "axles": [t.a, t.b], "track": t.track, "rear_track": t.rtrack, "nose": t.nose, "tail": t.tail,
            "width": round(t.track + (t.front.w / 2 if t.front else 1.6), 3), "rail": t.rail, "rake": t.rake, "head": round(t.stem[1], 3), "neck": [*(round(q, 3) for q in t.stem), 0 if t.astride else t.seats[0][0]],
            "pivot": list(t.gear), "turned": t.turned, "belt": round(t.sy if t.astride else t.stem[0], 3), "roof": round(max(t.top if t.style == "buggy" else 0, t.hips[0][1] + 12.0), 3), "floor": t.floor,
            "seats": [[round(q, 3) for q in hips] for hips in t.hips], "places": {k: spots(ps) for k, ps in toy_bits.places(t).items()},
            "tips": {k: spots([(v, x, y, z, 0, 0, 0) for v, x, y, z in toy_bits.pipe_ends(t, k)]) for k in toy_engines.PIPES}}
        if skid:
            frames[t.id]["tracks"] = {"skid": skid.loop()}
    import farm_dims as FD
    import farm_wheels
    for t in FD.TRACTORS.values():
        frames[t.id] = {
            "farm": True, "bay": t.bay, "wheels": [t.f.r, t.b.r], "wide": [t.f.w, t.b.w], "axles": [t.a, t.z], "nose": t.nose, "tail": t.tail if not t.combine else FD.BODY[1] + 6.0, "cowl": t.cowl, "bulkhead": t.cowl, "front": round(t.end, 3),
            "width": round(t.wide, 3), "tight": t.tight, "belt": t.yc, "roof": t.roof, "floor": t.floor, "track": t.tf, "rear_track": round(t.tr, 3), "hood": [t.yn, t.yc, round(t.cowl - t.nose, 3)], "seats": [[0, t.hips[0], t.hips[1]]], "doors": 2,
            "lift": 0.0, "places": {k: [[v, round(x, 3), round(y, 3), round(z, 3), int(m), int(a)] for v, x, y, z, m, a in ps] for k, ps in FD.places(t).items()},
            "tips": {k: [[v, round(x, 3), round(y, 3), round(z, 3), 0, 0] for v, x, y, z in ps] for k, ps in FD.tips(t).items()}}
    import custom_bike_engine as BE
    import custom_engine as E
    cast = {k: {"size": list(E.SIZES.get(k) or custom_mech.ENGINES["engine_" + k]), "crank": [f.axis, 0.0]} for k, f in E.CASTABLE.items()} | {
        k: {"size": [f.like.top, f.like.wide, f.like.half, 0], "crank": [f.axis, f.cz], "bike": True} for k, f in BE.CASTABLE.items()}
    data = {"frames": frames, "cast": cast, "engines": {k: [e.top, e.wide, e.half, 0] for k, e in B.ENGINES.items()} | {k: list(v) for k, v in farm_wheels.ENGINES.items()} | {k: list(v) for k, v in custom_mech.ENGINES.items()} | {
        k.replace("engine_", "block_"): list(v) for k, v in custom_mech.ENGINES.items()} | {"block_" + k: [e.top, e.wide, e.half, 0] for k, e in ((k, B.ENGINES["engine_" + k]) for k in [*BE.FAMILIES, "hub_motor", "hub_dual"])} | {
        "block_handmade": list(custom_mech.ENGINES["engine_v8"])} | {k: [round(q, 3) for q in v] for k, v in (custom_gears.SIZES | custom_turbo.SIZES | custom_blower.SIZES | custom_fuel.SIZES | custom_nitrous.SIZES | custom_cooling.SIZES).items()}}
    text = json.dumps(data)
    path = os.path.join(kit.ROOT, "src/main/resources/data/reikocars/custom/frames.json")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w").write(text.replace('}, "', '},\n"') + "\n")
    print("frames.json", len(text))


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("ids", nargs="*")
    ap.add_argument("--look")
    ap.add_argument("--views", default="front,rear")
    ap.add_argument("--size", default="480x360")
    ap.add_argument("--color", default="B03A2E")
    ap.add_argument("--only", help="only these variants")
    ap.add_argument("--part", default="1/1")
    ap.add_argument("--sizes", action="store_true")
    o = ap.parse_args()
    known = books()
    if o.sizes:
        sizes()
        sys.exit()
    ids = list(known) if o.ids == ["all"] else [k for i in o.ids for k in known if k == i or i.endswith("*") and k.startswith(i[:-1])]
    jobs = [(i, v) for i in ids for v, arg in variants(known[i][0]).items() if (not o.only or v in o.only.split(",")) and (arg is None or D.goes(i, known[i][0], v, arg))]
    part, parts = (int(x) for x in o.part.split("/"))
    ims, faces, texels = [], 0, 0
    for id, v in jobs[part - 1::parts]:
        t = time.time()
        m = make(id, *known[id], v)
        faces += len(m.faces)
        texels += m.sheet.shape[0] * m.sheet.shape[1]
        print("%-28s %-14s %4d faces %4dx%-4d %.1fs" % (id, v, len(m.faces), m.sheet.shape[1], m.sheet.shape[0], time.time() - t), flush=True)
        if o.look:
            w, h = (int(x) for x in o.size.split("x"))
            mesh = together([(m.picture(), (0, 0, 0))])
            for vw in o.views.split(","):
                vw = vw if vw in view.VIEWS else tuple(float(x) for x in vw.split(":"))
                ims.append(view.draw(mesh, vw, (w, h), int(o.color, 16)))
        else:
            m.write(os.path.join(OUT, id, v))
    if o.look:
        n = len(o.views.split(","))
        cols = max(n, n * round(math.sqrt(len(ims) / n * 1.0)) or n)
        view.sheet(ims, min(cols, 6)).save(o.look)
    print("%d parts, %d faces, %.2fM texels" % (len(jobs[part - 1::parts]), faces, texels / 1e6))
