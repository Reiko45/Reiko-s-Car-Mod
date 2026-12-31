package com.reiko.cars.bodykit;

import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.glass.ShapeMaker.Patch;
import com.reiko.cars.glass.Shears;
import java.util.ArrayList;
import java.util.List;

/** Puts a bumper together: a sheet that's bent round the end of the car, as far out as it's wanted at each place, with holes cut in it; or two tubes. */
final class BumperShape {
    /** Where across the board it's bent, on the right. */
    private static final float[] BENDS = {0, 8, 16, 24, 32, 40, 48, 56, 64, 68, 72, 76, 80, 88, 96};
    /** How far behind its surface the back of a hole is, at the most. */
    private static final float DEEP = 0.85F;
    /** Where the tubes of one that's made of those are joined, on each side. */
    private static final float[] UPRIGHTS = {22, 60};

    private final KitDesign design;
    private final KitShapes.Room room;
    private final KitForge forge;
    private final boolean front;
    private final int way;
    private final float corner;
    private final float turn;
    private final float ends;
    private final float swell;
    private final Dial.Section section;
    private final float top;
    private final float down;
    private final float[] all;
    /** Its face, with every bend in it. */
    private final KitSheet face;

    /** How far behind a car a trailer's coupler sits: see CustomCar.hitchOffset. */
    private static final float BALL_OUT = 4.0F;

    BumperShape(KitDesign design, KitShapes.Room room, KitForge forge) {
        this.design = design;
        this.room = room;
        this.forge = forge;
        this.front = design.what == KitDesign.What.FRONT_BUMPER;
        this.way = front ? -1 : 1;
        this.corner = room.wide() * (front ? 0.80F : 0.84F);
        this.turn = Math.clamp(room.join() * 0.55F, 0.9F, 2.6F);
        this.ends = Math.max(room.join(), turn + 0.35F);
        this.section = design.section();
        this.swell = section == Dial.Section.FLAT ? 0.0F : 0.16F * (design.get(Dial.SWELL) + 1);
        this.top = room.top(front);
        this.down = room.down(front);
        this.all = new float[BENDS.length * 2 - 1];
        for (int i = 0; i < BENDS.length; i++) {
            all[BENDS.length - 1 + i] = BENDS[i];
            all[BENDS.length - 1 - i] = -BENDS[i];
        }
        this.face = new KitSheet(forge, corner / KitDesign.CORNER, down, front ? -1 : 1) {
            @Override
            float[] at(float x, float y, float out) {
                return on(x, y, stands(x) + swell * section.at(part(x, y)) + out);
            }

            @Override
            float[] bends() {
                return all;
            }
        };
    }

    /** How far from its top to its bottom {@code y} is, at {@code x}. */
    private float part(float x, float y) {
        float from = design.topAt(x);
        return Math.clamp((y - from) / Math.max(1.0F, design.bottomAt(x) - from), 0.0F, 1.0F);
    }

    /** How far off the car it is there, with nothing for how it's bent from top to bottom. */
    private float stands(float x) {
        return KitShapes.stands(x, design.outAt(x));
    }

    /** Where {@code x} on the board is on the car itself, {@code out} from that. */
    private float[] on(float x, float y, float out) {
        float a = Math.abs(x);
        float px;
        float pz; // (how far back from the very end)
        float nx;
        float nz;
        if (a <= KitDesign.CORNER || room.flat()) {
            px = corner * a / KitDesign.CORNER;
            pz = 0.0F;
            nx = 0.0F;
            nz = 1.0F;
        } else if (a < KitDesign.SIDE) {
            float t = (a - KitDesign.CORNER) / (KitDesign.SIDE - KitDesign.CORNER);
            float w = room.wide();
            px = (1 - t) * (1 - t) * corner + 2 * t * (1 - t) * w + t * t * w;
            pz = t * t * turn;
            float dx = 2 * (1 - t) * (w - corner);
            float dz = 2 * t * turn;
            float length = (float) Math.hypot(dx, dz);
            nx = dz / length;
            nz = dx / length;
        } else {
            float t = (a - KitDesign.SIDE) / (KitDesign.HALF - KitDesign.SIDE);
            px = room.wide();
            pz = turn + (ends - turn) * t;
            nx = 1.0F;
            nz = 0.0F;
        }
        float q = x < 0.0F == front ? 1.0F : -1.0F;
        return new float[] {q * (px + nx * out), top - y * down, way * (room.length() - pz + nz * out)};
    }

    void make() {
        if (design.isTubes()) {
            tubes();
        } else {
            sheet();
        }
        KitThings things = new KitThings(design, forge, face, 0.0F);
        for (KitThing thing : design.things) {
            switch (thing.kind()) {
                case HOLE -> {
                }
                case PANEL -> {
                    for (int q = 1; q >= (thing.both() ? -1 : 1); q -= 2) {
                        panel(thing, q);
                    }
                }
                case PLATE -> plate(thing);
                case SPLITTER -> splitter(thing);
                case FINS -> fins(thing);
                case HOOP -> hoop(thing);
                case BALL -> ball(thing.y() < 0.5F * (design.topAt(0.0F) + design.bottomAt(0.0F)));
                default -> things.put(thing);
            }
        }
        if (forge.plate == null) {
            forge.plate = new float[4]; // (nowhere for one, so there isn't one)
        }
    }

    // ---- a sheet ----

    private final List<Shears> holes = new ArrayList<>();

    private void sheet() {
        Skin cover = design.skin(Dial.COVER);
        for (KitThing thing : design.things) {
            if (thing.kind() == KitThing.Kind.HOLE) {
                for (int q = 1; q >= (thing.both() ? -1 : 1); q -= 2) {
                    hole(thing, q);
                }
            }
        }
        float tall = 0.0F;
        for (int i = 0; i < KitDesign.HANDLES; i++) {
            tall = Math.max(tall, design.bottom(i) - design.top(i));
        }
        // One picture for both sides, from the middle out, so whatever it's like it's like that on both.
        Patch patch = forge.sheet(cover, KitDesign.HALF * face.across, Math.min(16.0F, tall * down));
        Patch lip = forge.sheet(cover, KitDesign.HALF * face.across, 1.4F);
        for (List<float[]> cell : cells()) {
            List<List<float[]>> pieces = new ArrayList<>();
            pieces.add(cell);
            for (Shears hole : holes) {
                List<List<float[]>> left = new ArrayList<>();
                for (List<float[]> piece : pieces) {
                    hole.cut(piece, null, left);
                }
                pieces = left;
            }
            float mx = (cell.get(0)[0] + cell.get(2)[0]) / 2.0F;
            float my = (cell.get(0)[1] + cell.get(2)[1]) / 2.0F;
            for (List<float[]> piece : pieces) {
                forge.face(cover, 0, patch, piece.stream().map(at -> KitForge.corner(face.at(at[0], at[1], 0.0F), Math.abs(at[0]) / KitDesign.HALF * patch.width, part(at[0], at[1]) * patch.height)).toList(),
                        face.way(mx, my));
            }
        }
        // Over the top of it and under the bottom, back to the car; and where it stops at the sides.
        for (int i = 0; i + 1 < all.length; i++) {
            float x0 = all[i];
            float x1 = all[i + 1];
            float u0 = Math.abs(x0) / KitDesign.HALF * lip.width;
            float u1 = Math.abs(x1) / KitDesign.HALF * lip.width;
            for (int edge = 0; edge < 2; edge++) {
                float y0 = edge == 0 ? design.topAt(x0) : design.bottomAt(x0);
                float y1 = edge == 0 ? design.topAt(x1) : design.bottomAt(x1);
                float v = edge == 0 ? 0.0F : lip.height * 0.8F;
                forge.face(cover, 0, lip, List.of(KitForge.corner(face.at(x0, y0, 0.0F), u0, v), KitForge.corner(face.at(x1, y1, 0.0F), u1, v),
                        KitForge.corner(on(x1, y1, -behind(x1)), u1, lip.height - v), KitForge.corner(on(x0, y0, -behind(x0)), u0, lip.height - v)), 0, edge == 0 ? 1 : -1, 0);
            }
        }
        for (int q = -1; q <= 1; q += 2) {
            float x = q * KitDesign.HALF;
            float from = design.topAt(x);
            float to = design.bottomAt(x);
            float[] bends = bends();
            for (int i = 0; i + 1 < bends.length; i++) {
                float y0 = KitForge.mix(from, to, bends[i]);
                float y1 = KitForge.mix(from, to, bends[i + 1]);
                forge.quad(cover, KitForge.DETAIL, face.at(x, y0, 0.0F), on(x, y0, -0.3F), on(x, y1, -0.3F), face.at(x, y1, 0.0F), 0, 0, -way);
            }
        }
    }

    private float[] bends() {
        return swell > 0.0F ? section.bends() : new float[] {0.0F, 1.0F};
    }

    /** How far in under the car's skin it goes: further round the corners, where some are a lot rounder than others. */
    private static float behind(float x) {
        return Math.abs(x) < KitDesign.CORNER ? 0.5F : 1.5F;
    }

    /** Its face in flat pieces, corners on the board: from the left, and from the top down. */
    private List<List<float[]>> cells() {
        List<List<float[]>> out = new ArrayList<>();
        float[] bends = bends();
        for (int i = 0; i + 1 < all.length; i++) {
            float x0 = all[i];
            float x1 = all[i + 1];
            for (int j = 0; j + 1 < bends.length; j++) {
                out.add(List.of(new float[] {x0, KitForge.mix(design.topAt(x0), design.bottomAt(x0), bends[j])}, new float[] {x1, KitForge.mix(design.topAt(x1), design.bottomAt(x1), bends[j])},
                        new float[] {x1, KitForge.mix(design.topAt(x1), design.bottomAt(x1), bends[j + 1])}, new float[] {x0, KitForge.mix(design.topAt(x0), design.bottomAt(x0), bends[j + 1])}));
            }
        }
        return out;
    }

    /** Cuts an opening in it, and puts whatever's wanted across that. */
    private void hole(KitThing thing, int q) {
        float[][] raw = kept(face.pointed(thing.line(design.own, q)));
        if (raw.length < 3) {
            return;
        }
        Shears shears = new Shears(raw);
        if (shears.bands().isEmpty()) {
            return;
        }
        holes.add(shears);
        // What's across it doesn't follow every bend there is from top to bottom, only the one from side to side.
        float my = thing.y();
        KitSheet inner = new KitSheet(forge, face.across, face.down, face.side) {
            @Override
            float[] at(float x, float y, float out) {
                return on(x, y, stands(x) + swell * section.at(BumperShape.this.part(x, my)) + out);
            }

            @Override
            float[] bends() {
                return all;
            }
        };
        float deep = DEEP;
        for (float[] at : raw) {
            deep = Math.min(deep, stands(at[0]) + swell * section.at(part(at[0], my)) - (Math.abs(at[0]) > KitDesign.CORNER ? 0.0F : 0.05F));
        }
        float back = -Math.max(0.16F, deep);
        Skin cover = design.skin(Dial.COVER);
        KitSheet.Out zero = (x, y) -> 0.0F;
        if (thing.skin() != cover) {
            // A lip round it.
            float[][] outer = face.grown(raw, 0.2F);
            face.ring(thing.skin(), 0, outer, face, zero, outer, face, (x, y) -> 0.1F, -1.0F, 0.0F);
            face.ring(thing.skin(), 0, outer, face, (x, y) -> 0.1F, raw, face, (x, y) -> 0.13F, 0.0F, 1.0F);
            face.ring(thing.skin(), 0, raw, face, (x, y) -> 0.13F, raw, inner, (x, y) -> back, 1.0F, 0.0F);
        } else {
            face.ring(cover, 0, raw, face, zero, raw, inner, (x, y) -> back, 1.0F, 0.0F);
        }
        float w = shears.right - shears.left;
        float h = shears.bottom - shears.top;
        inner.sheet(shears, back, ShapeMaker.TRIM, inner.dark(), shears.left, shears.top, w, h);
        float ahead = Math.max(back + 0.06F, -0.18F);
        inner.fill(raw, shears, new KitSheet.Across(thing.fill(), List.of(), design.skin(Dial.MESH), KitShapes.pitch(design), KitShapes.thick(design), ahead, back));
    }

    /** {@code line} with whatever's past the edges of the sheet pushed back onto it. */
    private float[][] kept(float[][] line) {
        List<float[]> out = new ArrayList<>();
        for (float[] at : line) {
            float x = Math.clamp(at[0], 2.0F - KitDesign.HALF, KitDesign.HALF - 2.0F);
            float y = Math.clamp(at[1], design.topAt(x) + 1.2F, Math.max(design.topAt(x) + 1.2F, design.bottomAt(x) - 1.2F));
            float[] last = out.isEmpty() ? null : out.getLast();
            if (last == null || Math.abs(last[0] - x) + Math.abs(last[1] - y) > 0.05F) {
                out.add(new float[] {x, y});
            }
        }
        return out.toArray(float[][]::new);
    }

    /** A piece of something else on it, that follows every bend. */
    private void panel(KitThing thing, int q) {
        float[][] line = design.isTubes() ? thing.line(design.own, q) : kept(thing.line(design.own, q));
        if (line.length < 3) {
            return;
        }
        Shears shears = new Shears(line);
        float w = Math.max(0.1F, shears.right - shears.left);
        float h = Math.max(0.1F, shears.bottom - shears.top);
        Patch patch = forge.sheet(thing.skin(), w * face.across, h * face.down);
        // (Each a little further out than the one it's over.)
        float out = 0.07F + 0.035F * design.things.indexOf(thing) / 4.0F;
        for (List<float[]> cell : design.isTubes() ? face.bent(List.of(new float[] {shears.left, shears.top}, new float[] {shears.right, shears.top}, new float[] {shears.right, shears.bottom},
                new float[] {shears.left, shears.bottom})) : cells()) {
            List<List<float[]>> pieces = new ArrayList<>();
            shears.cut(cell, pieces, null);
            for (Shears hole : holes) {
                List<List<float[]>> left = new ArrayList<>();
                for (List<float[]> piece : pieces) {
                    hole.cut(piece, null, left);
                }
                pieces = left;
            }
            for (List<float[]> piece : pieces) {
                float mx = (float) piece.stream().mapToDouble(at -> at[0]).average().orElse(0.0);
                float my = (float) piece.stream().mapToDouble(at -> at[1]).average().orElse(0.0);
                forge.face(thing.skin(), 0, patch, piece.stream().map(at -> KitForge.corner(face.at(at[0], at[1], out), (at[0] - shears.left) / w * patch.width, (at[1] - shears.top) / h * patch.height)).toList(),
                        face.way(mx, my));
            }
        }
        float[][] round = face.pointed(line);
        face.ring(thing.skin(), KitForge.DETAIL, round, face, (x, y) -> out, round, face, (x, y) -> design.isTubes() ? -0.05F : 0.0F, -1.0F, 0.0F);
    }

    // ---- two tubes ----

    private void tubes() {
        Skin skin = design.skin(Dial.COVER);
        float thick = 0.32F + 0.06F * design.get(Dial.GAUGE);
        for (int edge = 0; edge < 2; edge++) {
            List<float[]> path = new ArrayList<>();
            for (float x : all) {
                path.add(face.at(x, edge == 0 ? design.topAt(x) : design.bottomAt(x), 0.0F));
            }
            path.addFirst(on(-KitDesign.HALF, edge == 0 ? design.topAt(-KitDesign.HALF) : design.bottomAt(-KitDesign.HALF), -0.9F));
            path.addLast(on(KitDesign.HALF, edge == 0 ? design.topAt(KitDesign.HALF) : design.bottomAt(KitDesign.HALF), -0.9F));
            forge.tube(skin, 0, 8, thick, path);
        }
        for (float at : UPRIGHTS) {
            for (int q = -1; q <= 1; q += 2) {
                float x = q * at;
                float from = design.topAt(x);
                float to = design.bottomAt(x);
                forge.tube(skin, 0, 6, thick * 0.82F, List.of(face.at(x, from, 0.0F), face.at(x, KitForge.mix(from, to, 0.35F), -0.02F), face.at(x, KitForge.mix(from, to, 0.65F), -0.02F), face.at(x, to, 0.0F)));
                forge.tube(Skin.BLACK, KitForge.DETAIL, 6, thick * 0.8F, List.of(face.at(x, KitForge.mix(from, to, 0.3F), -0.05F), on(x, KitForge.mix(from, to, 0.42F), -0.6F)));
            }
        }
    }

    // ---- what only goes on a bumper ----

    /** Somewhere for a license plate, that's always flat. */
    private void plate(KitThing thing) {
        float half = 3.4F / face.across;
        float high = 1.9F / face.down;
        float out = -9.0F;
        for (float x = -half; x <= half + 0.01F; x += half / 2.0F) {
            for (float y = thing.y() - high; y <= thing.y() + high + 0.01F; y += high / 4.0F) {
                float at = Math.clamp(y, design.topAt(x), design.bottomAt(x));
                out = Math.max(out, stands(x) + swell * section.at(part(x, at)));
            }
        }
        float[] o = on(0.0F, thing.y(), out + 0.1F);
        o = new float[] {0.0F, o[1], o[2]};
        KitForge.Spot spot = KitForge.Spot.of(o, new float[] {0.0F, 0.0F, way});
        forge.box(spot, Skin.BLACK, 0, -3.3F, 3.3F, -1.8F, 1.8F, -0.4F, 0.08F);
        Patch blank = forge.maker.patch("license", 24.0F, 12.0F, (x, y) -> ShapeMaker.shade(0xF2F2EC, x == 0 || y == 0 || x == 23 || y == 11 ? 0.8F : 1.0F));
        forge.face(ShapeMaker.TRIM, 0, blank, List.of(KitForge.corner(spot.at(-3.0F, 1.5F, 0.12F), 0, 0), KitForge.corner(spot.at(3.0F, 1.5F, 0.12F), 24, 0), KitForge.corner(spot.at(3.0F, -1.5F, 0.12F), 24, 12),
                KitForge.corner(spot.at(-3.0F, -1.5F, 0.12F), 0, 12)), 0, 0, way);
        float[] at = forge.bent(0.0F, o[1], o[2] + way * 0.14F);
        forge.plate = new float[] {at[1], at[2], 6.0F, 3.0F};
    }

    /** A tray under it, sticking out in front. */
    private void splitter(KitThing thing) {
        Skin skin = thing.skin();
        float far = 0.55F + 0.45F * (thing.shape() + 1);
        float thick = 0.24F;
        List<Float> xs = new ArrayList<>();
        for (float x : all) {
            if (Math.abs(x) < thing.w() - 0.5F) {
                xs.add(x);
            }
        }
        xs.addFirst((float) -thing.w());
        xs.addLast((float) thing.w());
        Patch patch = forge.sheet(skin, 24.0F, far + 1.5F);
        Patch lip = forge.sheet(skin, 24.0F, thick);
        for (int i = 0; i + 1 < xs.size(); i++) {
            float x0 = xs.get(i);
            float x1 = xs.get(i + 1);
            float y0 = design.bottomAt(x0) + 0.3F;
            float y1 = design.bottomAt(x1) + 0.3F;
            float t = thick / down;
            // It comes in at the ends, if it goes as far as the corners.
            float r0 = far * reach(x0, thing.w());
            float r1 = far * reach(x1, thing.w());
            float base0 = stands(x0) + swell * section.at(1.0F);
            float base1 = stands(x1) + swell * section.at(1.0F);
            float u0 = Math.abs(x0) / KitDesign.HALF * patch.width;
            float u1 = Math.abs(x1) / KitDesign.HALF * patch.width;
            for (int side = 0; side < 2; side++) {
                float d = side == 0 ? 0.0F : t;
                forge.face(skin, 0, patch, List.of(KitForge.corner(on(x0, y0 + d, base0 + r0), u0, 0), KitForge.corner(on(x1, y1 + d, base1 + r1), u1, 0), KitForge.corner(on(x1, y1 + d, -0.5F), u1, patch.height),
                        KitForge.corner(on(x0, y0 + d, -0.5F), u0, patch.height)), 0, side == 0 ? 1 : -1, 0);
            }
            forge.face(skin, 0, lip, List.of(KitForge.corner(on(x0, y0, base0 + r0), u0, 0), KitForge.corner(on(x1, y1, base1 + r1), u1, 0), KitForge.corner(on(x1, y1 + t, base1 + r1), u1, lip.height),
                    KitForge.corner(on(x0, y0 + t, base0 + r0), u0, lip.height)), face.way((x0 + x1) / 2.0F, y0));
        }
        for (int q = -1; q <= 1; q += 2) {
            float x = q * thing.w();
            float y = design.bottomAt(x) + 0.3F;
            float base = stands(x) + swell * section.at(1.0F);
            float reach = base + far * reach(x, thing.w());
            forge.quad(skin, KitForge.DETAIL, on(x, y, -0.5F), on(x, y, reach), on(x, y + thick / down, reach), on(x, y + thick / down, -0.5F), KitForge.minus(on(x, y, 0.0F), on(x - q, y, 0.0F)));
            if (thing.style() == 1) { // held up by rods
                for (float at : new float[] {thing.w() * 0.34F, thing.w() * 0.62F}) {
                    float rx = q * at;
                    float ry = design.bottomAt(rx);
                    float up = KitForge.mix(ry, design.topAt(rx), 0.62F);
                    forge.tube(Skin.BRUSHED, KitForge.DETAIL, 5, 0.09F, List.of(on(rx, ry + 0.2F, stands(rx) + swell * section.at(1.0F) + far * reach(rx, thing.w()) * 0.78F), face.at(rx, up, -0.05F)));
                }
            } else if (thing.style() == 2) { // with a fence at each end
                float in = q * (thing.w() - 1.0F);
                float iy = design.bottomAt(in);
                float r = stands(in) + swell * section.at(1.0F) + far * reach(in, thing.w());
                float high = 1.3F / down;
                forge.quad(skin, 0, on(in, iy - high * 0.4F, -0.3F), on(in, iy - high, r - far * 0.55F), on(in, iy + 0.4F, r), on(in, iy + 0.4F, -0.3F), KitForge.minus(on(x, y, 0.0F), on(x - q, y, 0.0F)));
                forge.quad(skin, 0, on(in, iy - high * 0.4F, -0.3F), on(in, iy - high, r - far * 0.55F), on(in, iy + 0.4F, r), on(in, iy + 0.4F, -0.3F), KitForge.minus(on(x - q, y, 0.0F), on(x, y, 0.0F)));
            }
        }
    }

    /** How much of its reach a tray has at {@code x}: less toward its ends, and less round the corners. */
    private static float reach(float x, float wide) {
        float a = Math.abs(x);
        return Math.min(1.0F, 0.35F + (wide - a) / 14.0F) * (a <= KitDesign.CORNER ? 1.0F : KitForge.mix(1.0F, 0.4F, Math.min(1.0F, (a - KitDesign.CORNER) / 12.0F)));
    }

    /** Fins under the back of it, on a tray that comes up out from under the car. */
    private void fins(KitThing thing) {
        Skin skin = thing.skin();
        int count = thing.shape() + 2;
        float wide = thing.w() / 2.0F * face.across;
        float tall = thing.h() * down;
        float bottom = top - design.bottomAt(0.0F) * down;
        float out = stands(0.0F) + swell * section.at(1.0F);
        float z = room.length();
        float y1 = bottom + 0.15F;
        float y0 = Math.max(room.flat() ? y1 - 9.0F : 0.9F, y1 - tall * 0.62F);
        float in = 3.6F;
        KitForge.Spot spot = new KitForge.Spot(new float[] {0, 0, 0}, new float[] {1, 0, 0}, new float[] {0, 1, 0}, new float[] {0, 0, way});
        forge.quad(skin, 0, spot.at(-wide, y1, z + out - 0.12F), spot.at(wide, y1, z + out - 0.12F), spot.at(wide, y0, z - in), spot.at(-wide, y0, z - in), 0, -0.3F, way);
        for (int i = 0; i < count; i++) {
            float x = count == 1 ? 0.0F : -wide + 2.0F * wide * i / (count - 1);
            KitForge.Spot at = new KitForge.Spot(spot.at(x, 0, 0), new float[] {0, 0, way}, new float[] {0, 1, 0}, new float[] {1, 0, 0});
            forge.plate(at, skin, 0, new float[][] {{z - in, y0 + 0.1F}, {z + out - 0.2F, y1 + 0.05F}, {z + out + 0.22F, y1 - 0.12F}, {z + out + 0.1F, y0 - 0.12F}, {z - in * 0.5F, y0 - 0.12F}}, -0.09F, 0.09F, true);
        }
    }

    /** A hoop of tube up over whatever's behind it. */
    private void hoop(KitThing thing) {
        float thick = 0.42F;
        float wide = thing.w() / 2.0F;
        float at = Math.clamp(thing.y(), design.topAt(wide), design.bottomAt(wide));
        float[] foot = face.at(wide, at, 0.0F);
        float[] side = face.at(-wide, at, 0.0F);
        float high = thing.h() * down;
        float half = Math.abs(foot[0]);
        float y = foot[1];
        float z = face.at(0.0F, Math.clamp(thing.y(), design.topAt(0.0F), design.bottomAt(0.0F)), 0.0F)[2];
        float ahead = Math.max(Math.abs(z), Math.abs(foot[2])) + 0.55F;
        List<float[]> path = new ArrayList<>();
        // From a foot on the bumper, up, and over the middle.
        float[][] half1 = switch (thing.shape()) {
            case 1 -> new float[][] {{1.0F, 0.12F}, {0.97F, 0.45F}, {0.86F, 0.72F}, {0.64F, 0.92F}, {0.34F, 1.0F}};
            case 2 -> new float[][] {{1.0F, 0.12F}, {0.9F, 0.5F}, {0.76F, 0.9F}, {0.68F, 1.0F}};
            default -> new float[][] {{1.0F, 0.12F}, {1.0F, 0.72F}, {0.97F, 0.88F}, {0.9F, 0.97F}, {0.78F, 1.0F}};
        };
        path.add(side[0] < 0.0F ? side : foot);
        for (float[] each : half1) {
            path.add(new float[] {-half * each[0], y + high * each[1], way * ahead});
        }
        for (int i = half1.length - 1; i >= 0; i--) {
            path.add(new float[] {half * half1[i][0], y + high * half1[i][1], way * ahead});
        }
        path.add(side[0] < 0.0F ? foot : side);
        forge.tube(thing.skin(), 0, 8, thick, path);
        if (thing.style() > 0) {
            float across = y + high * 0.42F;
            float in = half * (thing.shape() == 2 ? 0.93F : 0.98F);
            forge.tube(thing.skin(), 0, 7, thick * 0.75F, List.of(new float[] {-in, across, way * ahead}, new float[] {0, across, way * ahead}, new float[] {in, across, way * ahead}));
            for (int q = -1; q <= 1; q += 2) {
                float x = q * half * 0.38F;
                forge.tube(thing.skin(), 0, 7, thick * 0.7F, List.of(new float[] {x, y, way * (ahead - 0.35F)}, new float[] {x, y + high * 0.15F, way * ahead}, new float[] {x, y + high * 0.99F, way * ahead}));
            }
        }
    }

    /** What a trailer goes on, on the end of a bent bar from under the car: right where a trailer's coupler is, however high the bumper's up. */
    private void ball(boolean over) {
        float y = top - design.bottomAt(0.0F) * down + 0.35F;
        float out = room.length() + stands(0.0F) + swell * section.at(1.0F);
        float far = Math.max(out + 1.1F, room.length() + BALL_OUT);
        float high = (room.flat() ? y + 3.6F : com.reiko.cars.trailer.TrailerType.BALL_HEIGHT) - 1.0F;
        if (over) {
            tongue(high);
            return;
        }
        float low = Math.min(y, high - 1.3F);
        KitForge.Spot spot = new KitForge.Spot(new float[] {0, y, 0}, new float[] {1, 0, 0}, new float[] {0, 1, 0}, new float[] {0, 0, way});
        forge.box(spot, Skin.BLACK, 0, -0.75F, 0.75F, -0.85F, 0.15F, out - 2.4F, out + 0.3F);
        List<float[]> neck = new ArrayList<>();
        neck.add(new float[] {0.0F, y - 0.35F, way * (out - 0.2F)});
        neck.add(new float[] {0.0F, KitForge.mix(y - 0.35F, low, 0.6F), way * KitForge.mix(out, far, 0.55F)});
        neck.add(new float[] {0.0F, low + 0.25F, way * (far - 0.35F)});
        neck.add(new float[] {0.0F, low + 0.9F, way * far});
        neck.add(new float[] {0.0F, high, way * far});
        forge.tube(Skin.BLACK, 0, 8, 0.42F, neck);
        knob(high, far);
    }

    /** The ball on a tongue that lies on top of it, so there's room for a license plate below; it goes down in front of a high one. */
    private void tongue(float high) {
        float bulge = 0.0F;
        for (float part = 0.0F; part <= 1.0F; part += 0.125F) {
            bulge = Math.max(bulge, section.at(part));
        }
        float y = top - design.topAt(0.0F) * down;
        float out = room.length() + stands(0.0F) + swell * bulge;
        float far = Math.max(out + 1.1F, room.length() + BALL_OUT);
        float flat = Math.min(y, high - 0.45F);
        KitForge.Spot spot = new KitForge.Spot(new float[] {0, 0, 0}, new float[] {1, 0, 0}, new float[] {0, 1, 0}, new float[] {0, 0, way});
        if (y - flat > 0.4F) {
            forge.box(spot, Skin.BLACK, 0, -0.9F, 0.9F, y, y + 0.4F, out - 1.6F, out + 0.45F);
            forge.box(spot, Skin.BLACK, 0, -0.9F, 0.9F, flat, y + 0.02F, out + 0.05F, out + 0.45F);
            forge.box(spot, Skin.BLACK, 0, -0.9F, 0.9F, flat, flat + 0.4F, out + 0.4F, far + 0.8F);
        } else {
            forge.box(spot, Skin.BLACK, 0, -0.9F, 0.9F, flat, flat + 0.4F, out - 1.6F, far + 0.8F);
        }
        forge.tube(Skin.BLACK, 0, 8, 0.36F, List.of(new float[] {0.0F, flat - 0.35F, way * far}, new float[] {0.0F, Math.max(high, flat + 0.45F), way * far}));
        knob(high, far);
    }

    private void knob(float high, float far) {
        KitForge.Spot up = new KitForge.Spot(new float[] {0.0F, high - 0.05F, way * far}, new float[] {1, 0, 0}, new float[] {0, 0, way}, new float[] {0, 1, 0});
        forge.turned(up, Skin.CHROME, 0, 8, new float[][] {{0.5F, 0.0F}, {0.42F, 0.3F}, {0.68F, 0.55F}, {0.78F, 1.0F}, {0.6F, 1.45F}, {0.0F, 1.7F}});
    }
}
