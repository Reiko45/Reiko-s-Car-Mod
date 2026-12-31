package com.reiko.cars.bikeparts;

import static com.reiko.cars.glass.ShapeMaker.BODY;
import static com.reiko.cars.glass.ShapeMaker.DETAIL;
import static com.reiko.cars.glass.ShapeMaker.TRIM;
import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.bikeparts.SaddleDesign.Behind;
import com.reiko.cars.bikeparts.SaddleDesign.Edge;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.glass.ShapeMaker.Patch;
import com.reiko.cars.interior.Sewn;
import java.util.ArrayList;
import java.util.List;

/** What motorcycle saddles of people's own look like, made as long as the seat of whatever motorcycle they're on (see {@link Fit}). */
final class SaddleShapes extends Smith {
    private static final int GREY = Sewn.PLAIN << 16 | Sewn.PLAIN << 8 | Sewn.PLAIN;
    /** How many pieces there are round half of it. */
    private static final int ROUND = 8;
    /** How far out the seam round the middle of its cover is, against how wide it is there. */
    private static final float SEAM = 0.7F;

    /** How thick or how wide something is, along it. */
    private interface Along {
        float at(float t);
    }

    private final SaddleDesign design;
    private final Fit.Seat fit;

    private SaddleShapes(SaddleDesign design, Fit.Seat fit) {
        this.design = design;
        this.fit = fit;
    }

    static PartMesh make(SaddleDesign design, String shape, String model) {
        SaddleShapes out = new SaddleShapes(design, (Fit.Seat) Fit.of(design, model));
        out.all();
        return out.m.make(shape, model);
    }

    private void all() {
        m.coveredIn(design.cover());
        float step = SaddleDesign.STEP;
        Along wide = design::wide;
        switch (design.behind()) {
            case NOTHING, BACKREST -> pad("pad", 0.0F, 1.0F, design::thick, wide, true);
            case STEP -> {
                // Two of them, and the one behind starts as high as it is further back.
                float sits = design.thick(0.5F);
                pad("pad", 0.0F, step, t -> t <= 0.5F ? design.thick(t) : sits + 0.2F * Curve.smooth(0.5F, step, t), wide, true);
                float high = Math.max(design.thick(0.74F), sits * 0.8F);
                pad("behind", step, 1.0F, t -> t <= 0.74F ? high : design.thick(t), wide, true);
            }
            case HUMP -> {
                float sits = design.thick(0.5F);
                pad("pad", 0.0F, step, t -> t <= 0.5F ? design.thick(t) : sits, wide, true);
                float high = Math.max(design.thick(0.74F), sits * 0.8F);
                pad("hump", step, 1.0F, t -> t <= 0.74F ? high : design.thick(t), wide, false);
                // (Something soft on the front of it.)
                stop(step, high);
            }
        }
        if (design.behind() == Behind.BACKREST) {
            backrest();
        }
        pan();
        switch (design.under()) {
            case COILS -> coils();
            case HAIRPINS -> hairpins();
            default -> {
            }
        }
        edge();
    }

    /** How far along each row of it is: closer together at its ends, where it goes down. */
    private static float[] rows(float from, float to, float long_) {
        float end = Math.min(0.22F, 1.0F / long_);
        float[] near = {0.0F, 0.12F, 0.35F, 0.65F, 1.0F};
        int middle = Math.max(3, Math.round(long_ / 1.3F));
        float[] out = new float[near.length * 2 + middle - 1];
        for (int i = 0; i < near.length; i++) {
            out[i] = near[i] * end;
            out[out.length - 1 - i] = 1.0F - near[i] * end;
        }
        for (int i = 1; i < middle; i++) {
            out[near.length - 1 + i] = end + (1.0F - 2.0F * end) * i / middle;
        }
        for (int i = 0; i < out.length; i++) {
            out[i] = Curve.mix(from, to, out[i]);
        }
        return out;
    }

    /** How much of it there is {@code far} pixels from its nearest end: it's rounded over. */
    private static float ends(float far) {
        float left = 1.0F - Math.clamp(far / 1.0F, 0.0F, 1.0F);
        return (float) Math.sqrt(1.0F - left * left);
    }

    /** Something that's as thick and as wide as that from {@code from} to {@code to}, in the cover, or painted. */
    private void pad(String name, float from, float to, Along thick, Along wide, boolean covered) {
        float start = fit.z(design, from);
        float long_ = (fit.z(design, to) - start);
        float[] rows = rows(from, to, long_);
        float corners = design.corners();
        float most = 0.0F;
        for (float t : rows) {
            most = Math.max(most, thick.at(t) * 0.9F + wide.at(t));
        }
        int across = Math.round(long_ * FINE);
        int high = Math.max(8, Math.round(most * FINE * fit.k()));
        for (int side = 1; side >= -1; side -= 2) {
            int which = side;
            ShapeOf shape = (t, s) -> {
                float far = Math.min(t - from, to - t) / (to - from) * long_;
                float full = ends(far);
                float tall = thick.at(t) * (0.42F + 0.58F * full);
                return Curve.slice(tall, wide.at(t) * (0.84F + 0.16F * full), 0.0F, 90.0F, -62.0F, corners, s);
            };
            Patch skin;
            if (covered) {
                skin = m.patch(name + side, across, high, (x, y) -> {
                    float t = Curve.mix(from, to, (x + 0.5F) / across);
                    float s = (y + 0.5F) / high;
                    float[] at = shape.at(t, s);
                    float off = seam(at[0], s, t, from, to, long_, wide);
                    float light = 1.04F - 0.2F * Curve.smooth(0.35F, 1.0F, s) - 0.13F * Math.max(0.0F, 1.0F - Math.abs(off) / 0.3F);
                    return shade(GREY, light * (0.985F + 0.03F * hash(x, y, 41)));
                }, (x, y) -> {
                    float t = Curve.mix(from, to, (x + 0.5F) / across);
                    float s = (y + 0.5F) / high;
                    float[] at = shape.at(t, s);
                    float off = seam(at[0], s, t, from, to, long_, wide);
                    int zone = Math.abs(off) < 0.12F && Math.floorMod(x + y, 4) != 3 ? Sewn.THREAD : off > 0.0F ? Sewn.INSERT : Sewn.MAIN;
                    // (The pattern goes straight across the middle of it, and down each side.)
                    return Sewn.at(zone, Math.round(which * (zone == Sewn.INSERT ? at[0] * fit.k() * FINE : y)), x);
                });
            } else {
                skin = m.patch(name + side, across, high, (x, y) -> shade(PRIMED, 0.985F + 0.03F * hash(x, y, 3)));
            }
            int bone = bone(!covered);
            for (int i = 1; i < rows.length; i++) {
                for (int j = 0; j < ROUND; j++) {
                    float s0 = (float) j / ROUND;
                    float s1 = (float) (j + 1) / ROUND;
                    float[] a = on(shape, rows[i - 1], s0, side);
                    float[] b = on(shape, rows[i], s0, side);
                    float[] c = on(shape, rows[i], s1, side);
                    float[] d = on(shape, rows[i - 1], s1, side);
                    float[] way = Way.cross(Way.minus(c, a), Way.minus(d, b));
                    float[] in = {0.0F, (a[1] + c[1]) / 2.0F - (j < ROUND / 2 ? 2.0F : j < ROUND - 1 ? 0.0F : -1.0F), (a[2] + c[2]) / 2.0F};
                    float[] out = Way.minus(Way.mix(a, c, 0.5F), in);
                    if (Way.dot(way, out) < 0.0F) {
                        way = new float[] {-way[0], -way[1], -way[2]};
                    }
                    float u0 = (rows[i - 1] - from) / (to - from) * across;
                    float u1 = (rows[i] - from) / (to - from) * across;
                    quad(bone, 0, skin, a, b, c, d, u0, s0 * high, u1, s1 * high, way);
                }
            }
            // Its ends.
            for (int end = 0; end < 2; end++) {
                float t = end == 0 ? from : to;
                List<float[]> all = new ArrayList<>();
                for (int j = 0; j <= ROUND; j++) {
                    all.add(corner(on(shape, t, (float) j / ROUND, side), end == 0 ? 0.5F : across - 0.5F, (float) j / ROUND * high));
                }
                float[] foot = on(shape, t, 1.0F, side);
                all.add(corner(new float[] {0.0F, foot[1], foot[2]}, end == 0 ? 0.5F : across - 0.5F, high - 0.5F));
                m.face(bone, 0, 0, skin, all, 0, 0, end == 0 ? -1 : 1);
            }
        }
    }

    private interface ShapeOf {
        float[] at(float t, float s);
    }

    private float[] on(ShapeOf shape, float t, float s, int side) {
        float[] at = shape.at(t, s);
        return flip(fit.at(design, t, at[0], at[1]), side);
    }

    /** How far inside the seam round its middle a place on the cover is, in pixels. */
    private static float seam(float x, float s, float t, float from, float to, float long_, Along wide) {
        float in = wide.at(t) * SEAM - x;
        float end = Math.min(t - from, to - t) / (to - from) * long_ - 0.9F;
        return s > 0.55F ? -1.0F : Math.min(in, end);
    }

    /** A pad on the front of the hump. */
    private void stop(float t, float high) {
        float wide = design.wide(t + 0.03F) * 0.74F;
        float low = design.thick(0.5F) * 0.8F;
        float tall = high * 0.86F - low;
        if (tall < 0.5F) {
            return;
        }
        float back = 0.05F;
        cushion("stop", fit.at(design, t, 0.0F, low), wide * fit.k(), tall * fit.k(), 0.35F, back, -1);
    }

    /** A flat cushion that stands up, {@code wide} each way from the middle of its foot and {@code tall}, and looks forward: {@code lean} of its height back at the top. */
    private void cushion(String name, float[] foot, float wide, float tall, float thick, float lean, int look) {
        int across = Math.max(6, Math.round(wide * 2.0F * FINE));
        int high = Math.max(5, Math.round(tall * FINE));
        Patch front = m.patch(name, across, high, (x, y) -> {
            float in = Math.min(Math.min(x, across - 1 - x), Math.min(y, high - 1 - y));
            return shade(GREY, (in < 1.0F ? 0.86F : in < 3.0F ? 0.95F : 1.03F) * (0.985F + 0.03F * hash(x, y, 42)));
        }, (x, y) -> {
            float in = Math.min(Math.min(x, across - 1 - x), Math.min(y, high - 1 - y));
            return Sewn.at(in < 3.0F ? Sewn.MAIN : in < 4.0F ? Math.floorMod(x + y, 4) == 3 ? Sewn.MAIN : Sewn.THREAD : Sewn.INSERT, x - across / 2, y);
        });
        Patch rest = m.patch(name + "_side", 8, 8, (x, y) -> shade(GREY, 0.9F), (x, y) -> Sewn.at(Sewn.MAIN, x, y));
        int columns = 6;
        int rows = 4;
        float[][][] at = new float[columns + 1][rows + 1][];
        for (int i = 0; i <= columns; i++) {
            float a = 2.0F * i / columns - 1.0F;
            for (int j = 0; j <= rows; j++) {
                float b = 2.0F * j / rows - 1.0F;
                float puff = (1.0F - a * a * a * a) * (1.0F - b * b * b * b);
                float shrink = 1.0F - 0.12F * Math.abs(b * b * b);
                float y = foot[1] + tall * (b + 1.0F) / 2.0F * (1.0F - 0.06F * a * a);
                at[i][j] = new float[] {a * wide * shrink, y, foot[2] + (y - foot[1]) * lean + look * (thick + puff * 0.4F)};
            }
        }
        for (int i = 0; i < columns; i++) {
            for (int j = 0; j < rows; j++) {
                quad(TRIM, 0, front, at[i][j + 1], at[i + 1][j + 1], at[i + 1][j], at[i][j], (float) i / columns * across, high - (j + 1.0F) / rows * high, (i + 1.0F) / columns * across, high - (float) j / rows * high,
                        new float[] {0, 0, look});
            }
        }
        // Round its edge, back to what it's on; and the back of it.
        List<float[]> rim = new ArrayList<>();
        for (int i = 0; i <= columns; i++) {
            rim.add(at[i][0]);
        }
        for (int j = 1; j <= rows; j++) {
            rim.add(at[columns][j]);
        }
        for (int i = columns - 1; i >= 0; i--) {
            rim.add(at[i][rows]);
        }
        for (int j = rows - 1; j > 0; j--) {
            rim.add(at[0][j]);
        }
        List<float[]> behind = new ArrayList<>();
        float middle = foot[1] + tall / 2.0F;
        for (int i = 0; i < rim.size(); i++) {
            float[] a = rim.get(i);
            float[] b = rim.get((i + 1) % rim.size());
            float[] c = {b[0], b[1], b[2] - look * thick * 1.6F};
            float[] d = {a[0], a[1], a[2] - look * thick * 1.6F};
            quad(TRIM, 0, rest, a, b, c, d, 0, 0, 8, 8, new float[] {(a[0] + b[0]) / wide, (a[1] + b[1] - 2.0F * middle) / tall, 0});
            behind.add(corner(d, 4, 4));
        }
        m.face(TRIM, 0, 0, rest, behind, 0, 0, -look);
    }

    /** Something to lean on, on two posts. */
    private void backrest() {
        float k = fit.k();
        float[] foot = fit.at(design, 1.0F, 0.0F, 0.0F);
        float wide = Math.max(1.7F, design.wide(0.95F) * 0.86F) * k;
        float from = foot[1] + design.thick(1.0F) * k + 0.7F * k;
        for (int side = -1; side <= 1; side += 2) {
            float x = side * wide * 0.72F;
            rod(TRIM, 0, "post", CHROME, true, 0.24F, new float[] {x, foot[1] + 0.2F, foot[2] - 0.6F}, new float[] {x, foot[1] + 0.3F, foot[2] + 0.45F}, new float[] {x, from + 1.0F, foot[2] + 0.75F},
                    new float[] {x, from + 3.4F * k, foot[2] + 1.15F});
        }
        cushion("rest", new float[] {0.0F, from, foot[2] + 0.35F}, wide * 1.08F, 3.4F * k, 0.4F, 0.18F, -1);
    }

    /** What it's all built on. */
    private void pan() {
        float[] rows = rows(0.0F, 1.0F, fit.z(design, 1.0F) - fit.z(design, 0.0F));
        for (int i = 1; i < rows.length; i++) {
            float[][] at = new float[4][];
            for (int n = 0; n < 2; n++) {
                float t = rows[i - 1 + n];
                float out = design.wide(t) * (n + i - 1 == 0 || n + i - 1 == rows.length - 1 ? 0.7F : 0.8F);
                at[n * 2] = fit.at(design, t, out, 0.12F);
                at[n * 2 + 1] = fit.at(design, t, out * 0.94F, -0.26F);
            }
            for (int side = -1; side <= 1; side += 2) {
                plate(TRIM, 0, "pan", BLACK, new float[] {side, 0, 0}, flip(at[0], side), flip(at[2], side), flip(at[3], side), flip(at[1], side));
            }
            plate(TRIM, 0, "pan", BLACK, new float[] {0, -1, 0}, flip(at[1], -1), at[1], at[3], flip(at[3], -1));
        }
    }

    /** On two coils at the back, and a hinge at the front. */
    private void coils() {
        float k = fit.k();
        nose();
        float t = 0.82F;
        float[] top = fit.at(design, t, design.wide(t) * 0.55F, -0.2F);
        float foot = fit.pan(top[2]) - 0.5F;
        int turns = 4;
        int steps = turns * 8;
        for (int side = -1; side <= 1; side += 2) {
            float[][] way = new float[steps + 1][];
            for (int i = 0; i <= steps; i++) {
                double turn = 2.0 * Math.PI * i / 8.0;
                float up = (float) i / steps;
                float r = (0.62F + 0.2F * (float) Math.sin(Math.PI * up)) * k;
                way[i] = new float[] {side * top[0] + r * (float) Math.cos(turn), Curve.mix(foot, top[1], up), top[2] + r * (float) Math.sin(turn)};
            }
            rod(TRIM, 0, "coil", CHROME, true, 0.15F * k, way);
            box(TRIM, 0, "coilfoot", BLACK, side * top[0] - 0.8F * k, foot - 0.2F, top[2] - 0.8F * k, side * top[0] + 0.8F * k, foot + 0.05F, top[2] + 0.8F * k);
        }
        rod(TRIM, DETAIL, "coilbar", BLACK, false, 0.22F, new float[] {-top[0], foot - 0.1F, top[2]}, new float[] {top[0], foot - 0.1F, top[2]});
    }

    /** On two springs bent like a hairpin. */
    private void hairpins() {
        float k = fit.k();
        nose();
        for (int side = -1; side <= 1; side += 2) {
            float x = side * design.wide(0.7F) * 0.62F * k;
            float[] top = fit.at(design, 0.92F, 0.0F, -0.32F);
            float[] near = fit.at(design, 0.5F, 0.0F, -0.32F);
            float low = fit.pan(top[2]) - 0.15F;
            float back = top[2] + 0.2F;
            rod(TRIM, 0, "hairpin", CHROME, true, 0.2F * k, new float[] {x, near[1], near[2]}, new float[] {x, Curve.mix(near[1], top[1], 0.7F), Curve.mix(near[2], top[2], 0.7F)}, new float[] {x, top[1] - 0.05F, back},
                    new float[] {x, (top[1] + low) / 2.0F, back + 0.75F * k}, new float[] {x, low, back}, new float[] {x, fit.pan(near[2] + 1.0F) - 0.1F, near[2] + 1.0F});
        }
    }

    private void nose() {
        float[] at = fit.at(design, 0.12F, 0.0F, -0.2F);
        box(TRIM, 0, "hinge", BLACK, -0.7F * fit.k(), fit.pan(at[2]) - 0.5F, at[2] - 0.45F, 0.7F * fit.k(), at[1] + 0.05F, at[2] + 0.45F);
    }

    /** What goes along the edge of it. */
    private void edge() {
        Edge edge = design.edge();
        if (edge == Edge.PLAIN) {
            return;
        }
        int color = design.color(SaddleDesign.EDGE_COLOR);
        float to = design.behind() == Behind.HUMP ? SaddleDesign.STEP - 0.03F : 0.97F;
        float from = 0.03F;
        float long_ = (to - from) * (fit.z(design, 1.0F) - fit.z(design, 0.0F));
        for (int side = -1; side <= 1; side += 2) {
            if (edge == Edge.PIPING) {
                float[][] way = new float[13][];
                for (int i = 0; i < way.length; i++) {
                    float t = Curve.mix(from, to, i / 12.0F);
                    float[] at = rim(t, 0.76F);
                    way[i] = flip(fit.at(design, t, at[0], at[1]), side);
                }
                rod(TRIM, 0, "piping", color, false, 0.15F, way);
            } else if (edge == Edge.STUDS) {
                int many = Math.max(4, Math.round(long_ / 1.05F));
                Patch stud = m.patch("stud", 4, 4, (x, y) -> shade(color, y == 0 ? 1.3F : 1.0F - 0.08F * y));
                for (int i = 0; i <= many; i++) {
                    float t = Curve.mix(from, to, (float) i / many);
                    float[] at = rim(t, 0.76F);
                    float[] on = flip(fit.at(design, t, at[0], at[1]), side);
                    float[] tip = {on[0] + side * 0.24F, on[1], on[2]};
                    float r = 0.27F;
                    float[][] round = {{on[0], on[1] + r, on[2]}, {on[0], on[1], on[2] + r}, {on[0], on[1] - r, on[2]}, {on[0], on[1], on[2] - r}};
                    for (int n = 0; n < 4; n++) {
                        float[] a = round[n];
                        float[] b = round[(n + 1) % 4];
                        m.face(TRIM, DETAIL, 0, stud, List.of(corner(a, 0, n % 3 == 0 ? 1 : 4), corner(b, 4, n % 3 == 0 ? 1 : 4), corner(tip, 2, 0)), side, a[1] + b[1] - 2.0F * on[1], a[2] + b[2] - 2.0F * on[2]);
                    }
                }
            } else {
                int wide = Math.round(long_ * FINE);
                int high = 13;
                Patch strips = m.patch("fringe", wide, high, (x, y) -> y == 0 ? shade(color, 0.8F) : y > 1 && Math.floorMod(x, 3) == 2 || y > high - 4 + 3 * hash(x / 3, 0, 9) ? 0 : shade(color, 1.02F - 0.02F * y + 0.12F * (hash(x / 3, 1, 9) - 0.5F)));
                int pieces = 8;
                for (int i = 0; i < pieces; i++) {
                    float t0 = Curve.mix(from, to, (float) i / pieces);
                    float t1 = Curve.mix(from, to, (float) (i + 1) / pieces);
                    float[] a = rim(t0, 0.8F);
                    float[] b = rim(t1, 0.8F);
                    float[] p = flip(fit.at(design, t0, a[0] + 0.06F, a[1]), side);
                    float[] q = flip(fit.at(design, t1, b[0] + 0.06F, b[1]), side);
                    float[] r = {q[0] + side * 0.35F, q[1] - high / FINE, q[2]};
                    float[] s = {p[0] + side * 0.35F, p[1] - high / FINE, p[2]};
                    for (int look = -1; look <= 1; look += 2) {
                        quad(TRIM, 0, strips, p, q, r, s, (float) i / pieces * wide, 0, (float) (i + 1) / pieces * wide, high, new float[] {side * look, 0, 0});
                    }
                }
            }
        }
    }

    /** Where the edge is: just out from the cover, {@code s} of the way down it. */
    private float[] rim(float t, float s) {
        float thick = design.behind() == Behind.STEP && t > SaddleDesign.STEP && t < 0.74F ? design.thick(0.74F) : design.thick(t);
        float[] at = Curve.slice(thick, design.wide(t), 0.0F, 90.0F, -62.0F, design.corners(), s);
        at[0] += 0.05F;
        return at;
    }
}
