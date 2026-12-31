package com.reiko.cars.chassis;

import static com.reiko.cars.wheels.WheelMaker.BODY;
import static com.reiko.cars.wheels.WheelMaker.DETAIL;
import static com.reiko.cars.wheels.WheelMaker.TRIM;
import static com.reiko.cars.wheels.WheelMaker.hash;
import static com.reiko.cars.wheels.WheelMaker.mix;
import static com.reiko.cars.wheels.WheelMaker.shade;

import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.chassis.TrailerTest.Weld;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.wheels.WheelMaker;
import com.reiko.cars.wheels.WheelMaker.Patch;
import java.util.ArrayList;
import java.util.List;

/**
 * What a trailer's frame of somebody's own looks like: rails that follow the lines it was drawn with, bars across between them, a tongue or
 * a neck, and the welds that hold it all together.
 */
public final class TrailerShape {
    /** Texels to a pixel, and how long the picture of a rail is, in pixels. */
    private static final float FINE = 4.0F;
    private static final float LONG = 48.0F;
    /** How wide a weld is each way, in pixels. */
    private static final float BEAD = 0.26F;

    private final WheelMaker m = new WheelMaker();
    private final TrailerDesign design;
    private final TrailerTest test;
    private final Metalwork work;
    private final int bone;
    private final boolean bare;
    /** A rail's outside, a channel's inside, what goes across, and flat plate. */
    private final Patch rail;
    private final Patch flat;
    private final Patch cross;
    private final Patch plate;
    private final Patch end;
    private final Patch hole;
    private final Patch tint;
    private final Patch[] welds = new Patch[6];

    /** Its shape, with its joints welded as {@code joints} says. */
    public static PartMesh of(TrailerDesign design, String joints) {
        return new TrailerShape(design, joints).make();
    }

    private TrailerShape(TrailerDesign design, String joints) {
        this.design = design;
        this.test = TrailerTest.of(design);
        this.work = new Metalwork(Metalwork.Form.PLAIN, 0L, 0L, joints);
        // (It isn't painted till it's all in one piece.)
        int finish = work.tacked() > 0 ? FrameDesign.BARE : design.finish;
        this.bare = finish == FrameDesign.BARE;
        this.bone = finish == FrameDesign.CAR_COLOR ? BODY : TRIM;
        Metal metal = design.metal;
        int light = bare ? metal.light : finish == FrameDesign.CAR_COLOR ? 0xEDEEF0 : design.color();
        int dark = bare ? metal.dark : shade(light, 0.86F) & 0xFFFFFF;
        this.rail = m.patch("rail", LONG * FINE, 16, (x, y) -> {
            // Its edges are rolled over, and it's a little darker between them.
            float edge = y == 0 ? 1.12F : y == 1 || y == 14 ? 1.05F : y == 2 ? 0.88F : y == 15 ? 0.84F : y > 11 ? 0.92F : 0.97F;
            return shade(bare ? milled(metal, x, y) : light, edge * (0.97F + 0.04F * hash(x / 2, y, 3)));
        });
        this.flat = m.patch("flat", LONG * FINE, 8, (x, y) -> shade(bare ? milled(metal, x, y + 30) : light, (y == 0 || y == 7 ? 1.06F : 0.98F) * (0.97F + 0.04F * hash(x / 2, y, 4))));
        this.cross = m.patch("cross", LONG * FINE, 8, (x, y) -> shade(bare ? milled(metal, x, y + 60) : mix(light, dark, 0.6F), (y == 0 ? 1.08F : y == 7 ? 0.82F : 0.94F) * (0.96F + 0.05F * hash(x / 2, y, 5))));
        this.plate = m.patch("plate", 24, 24, (x, y) -> shade(mix(light, dark, 0.35F), (x == 0 || y == 0 ? 1.1F : x == 23 || y == 23 ? 0.84F : 0.97F) * (0.96F + 0.06F * hash(x, y, 6))));
        this.end = m.patch("end", 8, 8, (x, y) -> shade(mix(light, dark, 0.5F), 0.93F + 0.08F * hash(x, y, 7)));
        this.hole = m.patch("hole", 8, 8, (x, y) -> {
            float d = (float) Math.hypot(x - 3.5, y - 3.5);
            return d < 2.4F ? 0xFF1B1C1F : d < 3.4F ? shade(mix(light, dark, 0.7F), 0.8F) : shade(mix(light, dark, 0.35F), 0.97F);
        });
        this.tint = m.patch("tint", 32, 6, (x, y) -> FrameShape.tint(metal, x, y, light));
        for (int i = 0; i < welds.length; i++) {
            int quality = i;
            welds[i] = m.patch("weld" + i, 64, 4, (x, y) -> FrameShape.weld(quality, x, y, light, bare));
        }
    }

    /** Bare metal, but plainer than a tube's: there's a lot more of it here. */
    private static int milled(Metal metal, int x, int y) {
        return mix(FrameShape.raw(metal, x, y), mix(metal.dark, metal.light, 0.55F), 0.6F);
    }

    private PartMesh make() {
        if (design.outside) {
            rails(0.0F, 2.0F * test.half, false);
        } else {
            rails(0.0F, 0.9F, true);
            beams();
        }
        ends();
        crossings();
        saddles();
        if (!test.tongue.isEmpty()) {
            tongue();
        }
        if (design.hasNeck()) {
            neck();
        }
        if (design.isPinUnder()) {
            overPin();
        }
        guard();
        for (int i = 0; i < test.welds.size(); i++) {
            weld(test.welds.get(i), i);
        }
        return m.make("trailer_frame", "own-" + design.metal.id() + "-" + (bare ? FrameDesign.BARE : design.finish));
    }

    // ---------------------------------------------------------------- pieces

    /** A face, and if it's there {@code twice}, the same on the other side. */
    private void face(int flags, Patch patch, boolean twice, float[] a, float[] b, float[] c, float[] d, float u0, float v0, float u1, float v1) {
        m.face(bone, flags, patch, a, b, c, d, u0, v0, u1, v1);
        if (twice) {
            m.face(bone, flags, patch, mirror(b), mirror(a), mirror(d), mirror(c), u1, v0, u0, v1);
        }
    }

    private static float[] mirror(float[] at) {
        return new float[] {-at[0], at[1], at[2]};
    }

    private static float distance(float[] a, float[] b) {
        return (float) Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    /**
     * Something with four sides that goes from one ring of corners to the next: each has the outside top one first, then the inside top one,
     * the inside bottom one and the outside bottom one, looked at on the trailer's right.
     */
    private void sweep(List<float[][]> rings, Patch side, Patch top, int flags, boolean twice, int seed) {
        float at = 0.0F;
        for (int i = 1; i < rings.size(); i++) {
            float[][] from = rings.get(i - 1);
            float[][] to = rings.get(i);
            float all = Math.max(distance(from[0], to[0]), distance(from[2], to[2]));
            int parts = Math.max(1, (int) Math.ceil(all / LONG));
            for (int part = 0; part < parts; part++) {
                float[][] a = part == 0 ? from : between(from, to, (float) part / parts);
                float[][] b = part == parts - 1 ? to : between(from, to, (float) (part + 1) / parts);
                float long_ = all / parts * FINE;
                float room = side.width - long_;
                float u = room <= 0.0F ? 0.0F : (at * FINE + 53.0F * seed) % room;
                float v = u + Math.min(long_, side.width);
                face(flags, side, twice, b[0], a[0], a[3], b[3], v, 0.0F, u, side.height);
                face(flags, side, twice, a[1], b[1], b[2], a[2], u, 0.0F, v, side.height);
                face(flags, top, twice, a[1], a[0], b[0], b[1], u, 0.0F, v, top.height, true);
                face(flags, top, twice, b[2], b[3], a[3], a[2], u, 0.0F, v, top.height, true);
                at += all / parts;
            }
        }
        float[][] first = rings.getFirst();
        float[][] last = rings.getLast();
        face(flags, end, twice, first[0], first[1], first[2], first[3], 0.0F, 0.0F, 8.0F, 8.0F);
        face(flags, end, twice, last[1], last[0], last[3], last[2], 0.0F, 0.0F, 8.0F, 8.0F);
    }

    /** One whose picture lies the other way: along from a to d, and across from a to b. */
    private void face(int flags, Patch patch, boolean twice, float[] a, float[] b, float[] c, float[] d, float u0, float v0, float u1, float v1, boolean turned) {
        m.face(bone, flags, patch, d, a, b, c, u0, v0, u1, v1);
        if (twice) {
            m.face(bone, flags, patch, mirror(a), mirror(d), mirror(c), mirror(b), u1, v0, u0, v1);
        }
    }

    private static float[][] between(float[][] a, float[][] b, float t) {
        float[][] out = new float[a.length][3];
        for (int i = 0; i < a.length; i++) {
            for (int k = 0; k < 3; k++) {
                out[i][k] = a[i][k] + (b[i][k] - a[i][k]) * t;
            }
        }
        return out;
    }

    /** A box, and if it's there {@code twice}, another on the other side. */
    private void box(Patch patch, int flags, boolean twice, float x0, float y0, float z0, float x1, float y1, float z1) {
        float wide = Math.min(patch.width, (x1 - x0) * FINE);
        float long_ = Math.min(patch.width, (z1 - z0) * FINE);
        float high = Math.min(patch.height, Math.max(3.0F, (y1 - y0) * FINE));
        face(flags, patch, twice, p(x0, y1, z1), p(x1, y1, z1), p(x1, y0, z1), p(x0, y0, z1), 0.0F, 0.0F, wide, high);
        face(flags, patch, twice, p(x1, y1, z0), p(x0, y1, z0), p(x0, y0, z0), p(x1, y0, z0), 0.0F, 0.0F, wide, high);
        face(flags, patch, twice, p(x1, y1, z1), p(x1, y1, z0), p(x1, y0, z0), p(x1, y0, z1), 0.0F, 0.0F, long_, high);
        face(flags, patch, twice, p(x0, y1, z0), p(x0, y1, z1), p(x0, y0, z1), p(x0, y0, z0), 0.0F, 0.0F, long_, high);
        face(flags, patch, twice, p(x0, y1, z0), p(x1, y1, z0), p(x1, y1, z1), p(x0, y1, z1), 0.0F, 0.0F, wide, Math.min(patch.height, (z1 - z0) * FINE));
        face(flags, patch, twice, p(x0, y0, z1), p(x1, y0, z1), p(x1, y0, z0), p(x0, y0, z0), 0.0F, 0.0F, wide, Math.min(patch.height, (z1 - z0) * FINE));
    }

    private static float[] p(float x, float y, float z) {
        return new float[] {x, y, z};
    }

    /** A bar from one point to the next of {@code at}, {@code wide} and {@code high} to each side of those. */
    private void bar(List<float[]> at, float wide, float high, boolean twice, int seed) {
        List<float[][]> rings = new ArrayList<>();
        for (int i = 0; i < at.size(); i++) {
            float[] before = at.get(Math.max(0, i - 1));
            float[] here = at.get(i);
            float[] after = at.get(Math.min(at.size() - 1, i + 1));
            float[] side = across(before, here, after, wide);
            float[] down = down(before, here, after, high);
            rings.add(ring(here, side, down));
        }
        sweep(rings, rail, flat, 0, twice, seed);
    }

    /** The four corners round {@code at}, {@code side} in from it and out, and {@code down} from it and up. */
    private static float[][] ring(float[] at, float[] side, float[] down) {
        float[][] out = new float[4][3];
        for (int k = 0; k < 3; k++) {
            out[0][k] = at[k] - side[k] - down[k];
            out[1][k] = at[k] + side[k] - down[k];
            out[2][k] = at[k] + side[k] + down[k];
            out[3][k] = at[k] - side[k] + down[k];
        }
        return out;
    }

    /** What's {@code by} in from {@code here}, square to a line that goes from {@code before} through it to {@code after}, seen from above. */
    private static float[] across(float[] before, float[] here, float[] after, float by) {
        float[] a = way(here[0] - before[0], here[2] - before[2], after[0] - here[0], after[2] - here[2]);
        return new float[] {-a[1] * a[2] * by, 0.0F, a[0] * a[2] * by};
    }

    /** And what's {@code by} under it, seen from the side. */
    private static float[] down(float[] before, float[] here, float[] after, float by) {
        float s0 = (float) Math.hypot(here[0] - before[0], here[2] - before[2]);
        float s1 = (float) Math.hypot(after[0] - here[0], after[2] - here[2]);
        float[] a = way(s0, here[1] - before[1], s1, after[1] - here[1]);
        float back = a[1] * a[2] * by;
        // (As far as it leans, it does so along the way that's going.)
        float[] along = way(here[0] - before[0], here[2] - before[2], after[0] - here[0], after[2] - here[2]);
        return new float[] {along[0] * back, -a[0] * a[2] * by, along[1] * back};
    }

    /** Halfway between two ways there are, and how much longer something square to it is that has to reach as far as both. */
    private static float[] way(float ax, float ay, float bx, float by) {
        float a = (float) Math.hypot(ax, ay);
        float b = (float) Math.hypot(bx, by);
        if (a < 1.0E-4F) {
            return new float[] {bx / Math.max(1.0E-4F, b), by / Math.max(1.0E-4F, b), 1.0F};
        }
        if (b < 1.0E-4F) {
            return new float[] {ax / a, ay / a, 1.0F};
        }
        float x = ax / a + bx / b;
        float y = ay / a + by / b;
        float both = (float) Math.hypot(x, y);
        if (both < 0.2F) {
            return new float[] {ax / a, ay / a, 1.0F};
        }
        return new float[] {x / both, y / both, Math.min(1.7F, 2.0F / both)};
    }

    // ---------------------------------------------------------------- its rails

    /** The rails round its edge, or if it's only an {@code edge} on what lies across its beams, not so deep. */
    private void rails(float in, float wide, boolean edge) {
        float[] cuts = design.cuts();
        List<float[]> line = new ArrayList<>();
        for (float z : cuts) {
            line.add(new float[] {design.widthAt(z) - in, design.floorAt(z), z});
        }
        if (!edge) { // (it's not as deep where there's a fifth wheel under it)
            for (float z : new float[] {design.coupler() - 13.0F, design.coupler() + 12.0F}) {
                step(line, z);
            }
        }
        List<float[][]> rings = new ArrayList<>();
        for (int i = 0; i < line.size(); i++) {
            float[] before = line.get(Math.max(0, i - 1));
            float[] here = line.get(i);
            float[] after = line.get(Math.min(line.size() - 1, i + 1));
            float z = i > 0 && after == here || i + 1 < line.size() && after[2] - here[2] < 0.05F ? here[2] - 0.02F : here[2] + 0.02F;
            float deep = edge ? Math.min(design.deep(), 2.2F) : here[1] - test.bottomAt(z);
            float[] side = across(before, here, after, wide);
            float[] down = down(before, here, after, deep);
            float[][] ring = new float[4][];
            ring[0] = here.clone();
            ring[1] = new float[] {Math.max(0.05F, here[0] + side[0]), here[1], here[2] + side[2]};
            ring[2] = new float[] {Math.max(0.05F, here[0] + side[0] + down[0]), here[1] + down[1], here[2] + side[2] + down[2]};
            ring[3] = new float[] {Math.max(0.1F, here[0] + down[0]), here[1] + down[1], here[2] + down[2]};
            rings.add(ring);
        }
        sweep(rings, rail, flat, 0, true, 1);
    }

    /** Puts two points where one line's as good as cut across at {@code z}, for something about it to change there all at once. */
    private void step(List<float[]> line, float z) {
        if (!design.isPinUnder() || z <= design.front() + 0.5F || z >= design.back() - 0.5F) {
            return;
        }
        for (float at : new float[] {z - 0.02F, z + 0.02F}) {
            int i = 0;
            while (i < line.size() && line.get(i)[2] < at) {
                i++;
            }
            line.add(i, new float[] {design.widthAt(at), design.floorAt(at), at});
        }
    }

    /** The two beams under a bed that has its wheels there. */
    private void beams() {
        List<Float> zs = new ArrayList<>();
        zs.add(test.beamFrom);
        for (float z : design.cuts()) {
            if (z > test.beamFrom + 0.5F && z < test.beamTo - 0.5F) {
                zs.add(z);
            }
        }
        for (float z : new float[] {design.coupler() - 13.0F, design.coupler() + 12.0F}) {
            if (design.isPinUnder() && z > test.beamFrom + 0.5F && z < test.beamTo - 0.5F) {
                zs.add(z - 0.02F);
                zs.add(z + 0.02F);
            }
        }
        zs.add(test.beamTo);
        zs.sort(null);
        List<float[]> line = new ArrayList<>();
        zs.forEach(z -> line.add(new float[] {test.beam + test.half, design.floorAt(z) - TrailerDesign.JOIST, z}));
        List<float[][]> rings = new ArrayList<>();
        for (int i = 0; i < line.size(); i++) {
            float[] here = line.get(i);
            float[] before = line.get(Math.max(0, i - 1));
            float[] after = line.get(Math.min(line.size() - 1, i + 1));
            float z = i + 1 < line.size() && after[2] - here[2] < 0.05F || i == line.size() - 1 ? here[2] - 0.02F : here[2] + 0.02F;
            float[] down = down(before, here, after, Math.max(test.isOverPin(z) ? 0.1F : 0.6F, here[1] - test.bottomAt(z)));
            float[][] ring = new float[4][];
            ring[0] = here;
            ring[1] = new float[] {here[0] - 2.0F * test.half, here[1], here[2]};
            ring[2] = new float[] {ring[1][0], here[1] + down[1], here[2] + down[2]};
            ring[3] = new float[] {here[0], here[1] + down[1], here[2] + down[2]};
            rings.add(ring);
        }
        sweep(rings, rail, flat, 0, true, 2);
    }

    /** What closes its front and its back. */
    private void ends() {
        float deep = design.outside ? design.deep() : Math.min(design.deep(), 2.2F);
        float thick = design.outside ? 2.0F * test.half : 0.9F;
        for (int i = 0; i < 2; i++) {
            float z = i == 0 ? design.front() : design.back();
            float x = design.widthAt(z) - thick * 0.6F;
            float top = design.floorAt(z) - 0.05F;
            float low = Math.max(top - deep + 0.1F, design.outside ? test.bottomAt(z) + 0.05F : 0.0F);
            box(rail, 0, false, -x, low, i == 0 ? z - 0.05F : z - thick, x, top, i == 0 ? z + thick : z + 0.05F);
        }
    }

    private void crossings() {
        float high = design.outside ? test.crossHigh() : TrailerDesign.JOIST;
        for (float z : test.crossings()) {
            float x = design.outside ? design.widthAt(z) - 1.2F * test.half : design.widthAt(z) - 0.5F;
            float top = design.floorAt(z) - 0.1F;
            box(cross, 0, false, -x, Math.max(top - high, design.outside && test.isOverPin(z) ? test.bottomAt(z) + 0.05F : 0.0F), z - 0.6F, x, top, z + 0.6F);
        }
        if (!design.outside) { // and a few between the beams, to keep those upright
            int n = Math.max(2, Math.round((test.beamTo - test.beamFrom) / 26.0F));
            for (int i = 0; i <= n; i++) {
                float z = test.beamFrom + 1.6F + (test.beamTo - test.beamFrom - 3.2F) * i / n;
                float top = design.floorAt(z) - TrailerDesign.JOIST - 0.2F;
                box(cross, 0, false, -test.beam, Math.max(top - 2.0F, test.bottomAt(z) + 0.1F), z - 0.5F, test.beam, top, z + 0.5F);
            }
        }
    }

    /** The plates its springs are bolted to. */
    private void saddles() {
        for (int i = 0; i < design.axleCount(); i++) {
            float z = design.axle(i);
            float x = test.railAt(z);
            float y = design.floorAt(z) - design.deep();
            box(plate, 0, true, x - test.half - 0.25F, y - 0.3F, z - 4.6F, x + test.half + 0.25F, y + 0.02F, z + 4.6F);
        }
    }

    private void tongue() {
        float high = test.tongueHalf();
        bar(test.tongue, 1.0F, high, true, 3);
        // A plate across the top where they come together, and one across the bed where they end.
        float z = design.coupler();
        float y = test.tongue.getFirst()[1] + high;
        float wide = 2.6F;
        box(plate, 0, false, -wide, y - 0.02F, z + 3.4F, wide, y + 0.35F, z + 9.6F);
        box(plate, 0, false, -wide, y - 2.0F * high - 0.35F, z + 3.4F, wide, y - 2.0F * high + 0.02F, z + 9.6F);
        float[] last = test.tongue.getLast();
        if (design.outside) {
            box(cross, 0, false, 0.3F - test.railAt(last[2]), last[1] - high, last[2] - 0.7F, test.railAt(last[2]) - 0.3F, last[1] + high - 0.1F, last[2] + 0.7F);
        } else {
            box(cross, 0, false, -test.beam, last[1] - high, last[2] - 0.7F, test.beam, last[1] + high, last[2] + 0.7F);
        }
        // Somewhere to hook its safety chains.
        for (int side = -1; side <= 1; side += 2) {
            float x = side * 2.2F;
            m.face(bone, DETAIL, hole, p(x + 0.9F, y - 2.0F * high, z + 6.2F), p(x - 0.9F, y - 2.0F * high, z + 6.2F), p(x - 0.9F, y - 2.0F * high - 1.6F, z + 6.2F), p(x + 0.9F, y - 2.0F * high - 1.6F, z + 6.2F));
            m.face(bone, DETAIL, hole, p(x - 0.9F, y - 2.0F * high, z + 6.5F), p(x + 0.9F, y - 2.0F * high, z + 6.5F), p(x + 0.9F, y - 2.0F * high - 1.6F, z + 6.5F), p(x - 0.9F, y - 2.0F * high - 1.6F, z + 6.5F));
        }
    }

    /** What goes up in front of the bed, and forward over the back of a truck. */
    private void neck() {
        float front = design.front();
        float x = test.neckX;
        float top = test.neckTop;
        float low = design.floorAt(front) - design.deep();
        float pin = design.coupler();
        // Up from under the bed, over the corner and along to the kingpin.
        box(rail, 0, true, x - 1.2F, low, front - 3.1F, x + 1.2F, top - 3.1F, front - 0.1F);
        bar(List.of(p(2.6F, top - 1.6F, pin - 3.0F), p(3.0F, top - 1.6F, pin + 4.0F), p(x, top - 1.6F, front - 4.5F), p(x, top - 1.6F, front + 0.4F)), 1.2F, 1.6F, true, 5);
        box(plate, 0, false, -4.6F, top - 3.5F, pin - 4.4F, 4.6F, top - 3.1F, pin + 5.4F);
        box(plate, 0, false, -4.4F, top - 0.02F, pin - 4.0F, 4.4F, top + 0.3F, pin + 5.0F);
        box(cross, 0, false, -x, top - 3.0F, front - 2.6F, x, top - 0.6F, front - 0.8F);
        box(cross, 0, false, -x, low + 0.4F, front - 2.4F, x, low + 2.4F, front - 0.9F);
        // A gusset in the corner on each side: from the riser, out under the neck.
        float reach = Math.min(8.0F, design.reach * 0.35F);
        for (int side = -1; side <= 1; side += 2) {
            float at = side * x;
            for (int way = -1; way <= 1; way += 2) {
                float gx = at + way * 0.25F;
                float[] a = p(gx, top - 3.0F, front - 3.0F - reach);
                float[] b = p(gx, top - 3.0F, front - 2.8F);
                float[] c = p(gx, top - 3.0F - reach, front - 2.8F);
                if (way > 0) {
                    m.face(bone, 0, plate, b, a, a, c);
                } else {
                    m.face(bone, 0, plate, a, b, c, c);
                }
            }
            m.face(bone, 0, plate, p(at + 0.25F, top - 3.0F, front - 3.0F - reach), p(at - 0.25F, top - 3.0F, front - 3.0F - reach), p(at - 0.25F, top - 3.0F - reach, front - 2.8F), p(at + 0.25F, top - 3.0F - reach, front - 2.8F));
        }
        // And its feet, back along under the bed's edge.
        if (design.outside) {
            float to = front + Math.min(12.0F, design.length * 0.2F);
            box(cross, 0, true, x - 0.9F, low + 0.2F, front - 0.2F, x + 0.9F, low + 2.0F, to);
        }
    }

    /** The plate a truck's fifth wheel slides under. */
    private void overPin() {
        float pin = design.coupler();
        float z0 = Math.max(design.front() + 0.5F, pin - 12.0F);
        float z1 = pin + 11.2F;
        float x = Math.min(11.4F, design.width(z0, z1, false) - 0.6F);
        float low = TrailerDesign.PIN_HIGH + 0.75F;
        box(plate, 0, false, -x, low, z0, x, low + 0.5F, z1);
        // What's between that and the floor, if it's higher than it has to be.
        float floor = design.floor(z0, z1, false) - (design.outside ? 0.4F : TrailerDesign.JOIST);
        if (floor > low + 1.2F) {
            box(rail, 0, true, x - 1.4F, low + 0.45F, z0 + 0.6F, x, floor, z1 - 0.6F);
            box(cross, 0, false, 1.4F - x, low + 0.45F, z0 + 0.6F, x - 1.4F, floor, z0 + 1.8F);
            box(cross, 0, false, 1.4F - x, low + 0.45F, z1 - 1.8F, x - 1.4F, floor, z1 - 0.6F);
        }
    }

    /** A bar low down across the back of a high one, for a car not to go under. */
    private void guard() {
        float back = design.back();
        float low = design.floorAt(back) - design.deep();
        if (low < 12.0F || design.axle(design.axleCount() - 1) + design.wheel > back - 3.0F) {
            return;
        }
        float x = Math.min(design.outside ? design.widthAt(back) * 0.6F : test.beam, 8.0F);
        box(cross, 0, true, x - 0.6F, 6.6F, back - 2.4F, x + 0.6F, low + 0.2F, back - 1.2F);
        float wide = Math.min(design.widthAt(back) - 0.6F, 15.0F);
        box(rail, 0, false, -wide, 5.6F, back - 2.6F, wide, 7.4F, back - 1.0F);
    }

    // ---------------------------------------------------------------- its welds

    private void weld(Weld weld, int index) {
        int state = work.cell(Metalwork.Seam.JOINTS, index);
        if (work.isSmooth(Metalwork.Seam.JOINTS, index)) {
            return;
        }
        Patch patch = welds[state == Metalwork.SOUND ? Metalwork.GOOD : state];
        for (int side = 1; side >= (weld.twice() ? -1 : 1); side -= 2) {
            for (int i = weld.round() ? 0 : 1; i < 4; i += weld.round() ? 1 : 2) {
                float all = i % 2 == 0 ? 2.0F * weld.a() : 2.0F * weld.b();
                int parts = Math.max(state == Metalwork.CUT ? 3 : 1, Math.round(all / 1.6F));
                for (int part = 0; part < parts; part++) {
                    if (state == Metalwork.CUT && part % 3 != 1) {
                        continue; // only tacked: a spot here and there
                    }
                    float w = BEAD * (state == Metalwork.POOR ? 0.6F + 0.9F * hash(index, i * 40 + part, 51) : 1.0F);
                    float t0 = (float) part / parts;
                    float t1 = (float) (part + 1) / parts;
                    float u = (index * 7 + i * 13 + part * 6.4F) % 57.0F;
                    // A bead's a ridge, so there are two slopes to it: one up from this piece, and one down onto that.
                    strip(patch, weld, side, i, t0, t1, 0.0F, w, w * 0.75F, 0.0F, u);
                    strip(patch, weld, side, i, t0, t1, 0.0F, -w, w * 0.75F, 0.0F, u);
                    if (bare && state != Metalwork.CUT && state != Metalwork.POOR && (weld.axis() != 1 || !weld.round())) {
                        strip(tint, weld, side, i, t0, t1, 0.015F, w, 0.015F, w + 0.9F, u % 24.0F);
                        if (weld.round()) {
                            strip(tint, weld, side, i, t0, t1, 0.015F, -w, 0.015F, -w - 0.9F, u % 24.0F);
                        }
                    }
                }
            }
        }
    }

    /** A bit of edge {@code i} of what's round a weld, from {@code out0} from the metal and {@code up0} along from the joint to {@code out1} and {@code up1}. */
    private void strip(Patch patch, Weld weld, int side, int i, float t0, float t1, float out0, float up0, float out1, float up1, float u) {
        float[] a = between(weld.corner(i, out0, up0, side), weld.corner((i + 1) % 4, out0, up0, side), t0);
        float[] b = between(weld.corner(i, out0, up0, side), weld.corner((i + 1) % 4, out0, up0, side), t1);
        float[] c = between(weld.corner(i, out1, up1, side), weld.corner((i + 1) % 4, out1, up1, side), t1);
        float[] d = between(weld.corner(i, out1, up1, side), weld.corner((i + 1) % 4, out1, up1, side), t0);
        // (Whichever way round it is, it looks away from the middle.)
        float[] middle = weld.at().clone();
        middle[0] *= side;
        float nx = (d[1] - b[1]) * (c[2] - a[2]) - (d[2] - b[2]) * (c[1] - a[1]);
        float ny = (d[2] - b[2]) * (c[0] - a[0]) - (d[0] - b[0]) * (c[2] - a[2]);
        float nz = (d[0] - b[0]) * (c[1] - a[1]) - (d[1] - b[1]) * (c[0] - a[0]);
        float[] away = {(a[0] + c[0]) / 2.0F - middle[0], (a[1] + c[1]) / 2.0F - middle[1], (a[2] + c[2]) / 2.0F - middle[2]};
        away[weld.axis()] = 0.0F;
        float wide = Math.min(patch.width - u, 8.0F);
        if (nx * away[0] + ny * away[1] + nz * away[2] >= 0.0F) {
            m.face(bone, DETAIL, patch, a, b, c, d, u, 0.0F, u + wide, patch.height);
        } else {
            m.face(bone, DETAIL, patch, b, a, d, c, u + wide, 0.0F, u, patch.height);
        }
    }

    private static float[] between(float[] a, float[] b, float t) {
        return new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }
}
