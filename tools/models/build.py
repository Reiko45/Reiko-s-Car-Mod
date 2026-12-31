"""Builds vehicle models: python3 tools/models/build.py sedan taxi  (or: all). With --look DIR it only draws previews there."""
import argparse
import importlib
import os
import re
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import restomods  # noqa: E402
import view  # noqa: E402

BOOKS = ("cars", "pickups", "vans", "trucks", "big", "works", "machines", "bikes", "trailers", "street", "shops", "tuning", "machining", "booth", "garage", "roadside", "junk", "sewing", "hop", "collection", "sheetbench", "wheelshop", "frametable", "platingshop", "glassbench", "compositeshop", "brakebench", "turbobench", "blowerbench", "fuelbench", "nitrousbench", "coolingbench", "dashbench", "headerbench", "mufflerbench", "motorcyclebench", "keybench", "carvingbench", "springbench", "enginefoundry", "kitbench", "seatbench", "cagebench", "speakerbench", "handbenches")


def models():
    out = {}
    for b in BOOKS:
        out.update(importlib.import_module(b).MODELS)
    return out


def paints():
    """The colour each vehicle comes in, for the previews."""
    out = {}
    java = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/java/com/reiko/cars")
    for f in ("car/CarType.java", "trailer/TrailerType.java"):
        for name, c in re.findall(r"^    ([A-Z_]+)\(.*?0x([0-9A-F]{6})", open(os.path.join(java, f)).read(), re.M):
            out[name.lower()] = c
    return out


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("ids", nargs="+")
    ap.add_argument("--look")
    ap.add_argument("--views", default="front,rear")
    ap.add_argument("--size", default="960x640")
    ap.add_argument("--cols", type=int, default=2)
    ap.add_argument("--color")
    ap.add_argument("--fast", action="store_true", help="skip leaving out hidden faces")
    ap.add_argument("--zoom", type=float, default=1)
    ap.add_argument("--target")
    ap.add_argument("--hide", default="signal_l,signal_r")
    ap.add_argument("--save", action="store_true")
    ap.add_argument("--part", default="1/1", help="2/4: only the second quarter of them, to share the work out")
    o = ap.parse_args()
    known = models()
    ids = list(known) if o.ids == ["all"] else o.ids
    part, parts = (int(x) for x in o.part.split("/"))
    paint = paints()
    for id in ids[part - 1::parts]:
        t = time.time()
        m = restomods.hinge(id, known[id]()).finish(cull=not o.fast)
        print("%-24s %4d cubes %5d faces  %dx%d  %.1fs" % (id, len(m.cubes), m.quads(), m.tw, m.th, time.time() - t), flush=True)
        if o.look:
            size = tuple(int(x) for x in o.size.split("x"))
            views = [v if v in view.VIEWS else tuple(float(x) for x in v.split(":")) for v in o.views.split(",")]
            mesh = m.mesh(hide=o.hide.split(","))
            tg = [float(x) for x in o.target.split(",")] if o.target else None
            view.sheet([view.draw(mesh, v, size, int(o.color or paint.get(id, "2E5EAA"), 16), zoom=o.zoom, target=tg) for v in views], o.cols).save(os.path.join(o.look, id + ".png"))
        if o.save or not o.look:
            m.save()
