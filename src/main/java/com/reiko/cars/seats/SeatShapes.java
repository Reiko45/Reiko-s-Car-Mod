package com.reiko.cars.seats;

import static com.reiko.cars.glass.ShapeMaker.DETAIL;
import static com.reiko.cars.glass.ShapeMaker.TRIM;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.glass.ShapeMaker.Patch;
import com.reiko.cars.interior.Sewn;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;

/**
 * What seats of people's own look like: a frame of tubes, foam on that, and a cover on the foam. A cushion's put together out of rows of the same few points: over the middle
 * of it, up its sides and round the back.
 */
public final class SeatShapes {
    /** One by itself, or a whole bench; and, for the workshop, one that's only a frame, and one that's got its foam on. */
    public static final String SHOWN = "one";
    public static final String FRAME = "frame";
    public static final String BARE = "foam";
    /** How far down the floor is from the hips on most cars. */
    private static final float FLOOR = 3.0F;
    /** Texels to each of the model's pixels; and for what's sewn on it, which is finer. */
    private static final float FINE = 4.0F;
    private static final int BADGE = 34;
    private static final int KEPT = 120;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    private static final int GREY = Sewn.PLAIN << 16 | Sewn.PLAIN << 8 | Sewn.PLAIN;

    private SeatShapes() {
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                SeatDesign design = SeatDesign.of(shape.substring(shape.indexOf('#') + 1));
                Maker maker = new Maker(design == null ? SeatDesign.PLAIN : design, model);
                maker.all();
                mesh = maker.m.make(shape, model);
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    /**
     * What one's called that's made for a place in a car: {@code drop} is how far the floor's down from the hips, and {@code reach}, for a bench, how far it is from the
     * middle of whoever's in it to where it meets their neighbor's. On the right of the car a seat's the other way round, and what's to be read on it has to be too.
     */
    public static String model(SeatDesign design, float drop, float reach, boolean right) {
        return (right ? "r" : "l") + Math.round(drop * 8.0F) + (design.isBench() ? "b" + Math.round(reach * 32.0F) : "");
    }

    // ---- making one ----

    private static float[] corner(float[] at, float u, float v) {
        return new float[] {at[0], at[1], at[2], u, v};
    }

    private static float[] sum(float[] a, float[] b, float by) {
        return new float[] {a[0] + b[0] * by, a[1] + b[1] * by, a[2] + b[2] * by};
    }

    private static float[] less(float[] a, float[] b) {
        return sum(a, b, -1.0F);
    }

    private static float[] cross(float[] a, float[] b) {
        return new float[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static float dot(float[] a, float[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    private static float length(float[] a) {
        return (float) Math.sqrt(dot(a, a));
    }

    private static float[] unit(float[] a) {
        float length = Math.max(1.0E-6F, length(a));
        return new float[] {a[0] / length, a[1] / length, a[2] / length};
    }

    /**
     * One row of a cushion: where the middle of its front is, which way that looks, how wide it is from there, how wide its middle panel is, how far its sides stand out,
     * how thick it is, and how much smaller it's getting, for the rounded ends of it.
     */
    private record Row(float[] at, float[] out, float half, float panel, float side, float thick, float gone) {
        /** The points round one side of it, from the middle of the front to the middle of the back: how far across, and how far out. If it's cut off flat, that's where. */
        private float[][] points(float cut) {
            float middle = -thick / 2.0F;
            float share = Math.max(0.0F, 1.0F - gone / Math.max(0.01F, thick / 2.0F));
            float narrow = Math.max(0.0F, 1.0F - gone / half);
            float[][] all;
            if (cut > 0.0F) {
                all = new float[][] {{0, 0}, {cut, 0}, {cut, 0}, {cut, 0}, {cut, 0}, {cut, middle}, {cut, -thick}, {0, -thick}};
                narrow = 1.0F;
            } else {
                float wide = half - panel;
                all = new float[][] {{0, 0}, {panel, 0}, {panel + wide * 0.36F, side * 0.78F}, {panel + wide * 0.68F, side}, {half - 0.03F, side * 0.55F - 0.1F}, {half, Math.min(middle, side * 0.2F - 0.4F)},
                        {half - 0.35F, -thick}, {0, -thick}};
            }
            for (float[] each : all) {
                each[0] *= narrow;
                each[1] = middle + (each[1] - middle) * share;
            }
            return all;
        }

        private float[] on(float side, float[] point) {
            return new float[] {at[0] + side * point[0], at[1] + out[1] * point[1], at[2] + out[2] * point[1]};
        }
    }

    private static final class Maker {
        private final SeatDesign design;
        private final ShapeMaker m = new ShapeMaker();
        private final boolean right;
        private final boolean car;
        private final boolean frame;
        private final boolean bare;
        /** How far down the floor is. */
        private final float floor;
        /** How far across a bench goes on the side where somebody else is, or 0 if it isn't one. */
        private final float reach;
        /** Which of the two halves of one that's shown whole this is: how far off to the side it goes, and whether it's the other way round. */
        private float aside;
        private float flip = 1.0F;

        private Maker(SeatDesign design, String model) {
            this.design = design;
            this.frame = model.equals(FRAME);
            this.bare = model.equals(BARE);
            this.car = !frame && !bare && !model.equals(SHOWN) && model.length() > 1;
            this.right = car && model.charAt(0) == 'r';
            float floor = FLOOR;
            float reach = design.isBench() ? SeatForm.APART : 0.0F;
            if (car) {
                int bench = model.indexOf('b');
                try {
                    floor = Integer.parseInt(model.substring(1, bench < 0 ? model.length() : bench)) / 8.0F;
                    reach = bench < 0 ? 0.0F : Integer.parseInt(model.substring(bench + 1)) / 32.0F;
                } catch (NumberFormatException e) {
                    floor = FLOOR;
                }
            }
            this.floor = Math.max(2.4F, floor);
            this.reach = reach;
        }

        private void all() {
            if (!frame && !bare) {
                m.coveredIn(design.cover());
            }
            if (car || reach <= 0.0F) {
                seat();
                return;
            }
            for (int side = -1; side <= 1; side += 2) {
                aside = side * reach;
                flip = -side;
                seat();
            }
        }

        private void seat() {
            frame();
            if (!frame) {
                back();
                lap();
                head();
                arms();
                if (!bare) {
                    if (design.is(Pick.SLOTS)) {
                        slots();
                    }
                    if (design.is(Pick.HARNESS)) {
                        harness();
                    }
                    if (design.hasBadge()) {
                        badge();
                    }
                }
            }
        }

        // ---- putting faces on it ----

        private void face(int flags, Patch patch, float[] way, float[]... corners) {
            List<float[]> out = new ArrayList<>();
            for (float[] corner : corners) {
                out.add(new float[] {aside + flip * corner[0], corner[1], corner[2], corner[3], corner[4]});
            }
            m.face(TRIM, flags, 0, patch, out, flip * way[0], way[1], way[2]);
        }

        private float lit(int seed, int x, int y) {
            return 0.985F + 0.03F * ShapeMaker.hash(x, y, seed);
        }

        /** Something that's covered: grey, {@code light} as it's told, and {@code zone} of the cover, {@code a} across and {@code b} along. */
        private interface Over {
            float light(int x, int y);
        }

        private interface Where {
            int at(int x, int y);
        }

        private Patch cover(String name, float wide, float high, Over light, Where where) {
            if (bare) {
                Foam foam = design.foam();
                return m.patch(name, wide, high, (x, y) -> SeatPaint.foam(foam, x, y, light.light(x, y)));
            }
            return m.patch(name, wide, high, (x, y) -> shade(GREY, light.light(x, y)), where::at);
        }

        private Patch plate(String name, float wide, float high) {
            Tube tube = design.tube();
            int color = design.tubeColor();
            return m.patch(name, wide, high, (x, y) -> SeatPaint.plate(tube, color, x, y, 1.0F));
        }

        private Patch flat(String name, int rgb) {
            return m.patch(name, 8, 8, (x, y) -> shade(rgb, 0.95F + 0.08F * ShapeMaker.hash(x, y, 5)));
        }

        // ---- cushions ----

        /** A cushion of {@code rows}, the first at its foot, and called {@code name}. {@code shell}: its back's a shell of what the frame is. */
        private void cushion(String name, List<Row> rows, float[] along, boolean shell, boolean seam, boolean plain) {
            int n = rows.size();
            float[] run = new float[n];
            float widest = 0.0F;
            float most = 0.0F;
            for (int i = 0; i < n; i++) {
                run[i] = i == 0 ? 0.0F : run[i - 1] + length(less(rows.get(i).at, rows.get(i - 1).at));
                widest = Math.max(widest, rows.get(i).panel);
                most = Math.max(most, rows.get(i).half);
            }
            float cut = seam ? reach : 0.0F;
            int high = Math.round(run[n - 1] * FINE);
            int middle = Math.round(widest * FINE) + 1;
            int wide = Math.max(middle, Math.round(cut * FINE)) + 1;
            int all = middle + wide;
            // (A bench's pattern goes out from where its halves meet, so it's the same on both.)
            int zero = cut > 0.0F ? middle + Math.round(cut * FINE) : middle;
            Patch panel = cover(name + "_panel", all, high, (x, y) -> {
                float edge = Math.min(1.0F, (Math.min(x + 1, cut > 0.0F ? 99 : all - x) + 0.5F) / 7.0F);
                float end = Math.min(1.0F, Math.min(y + 1.5F, high - y + 0.5F) / 6.0F);
                return (0.84F + 0.18F * edge) * (0.88F + 0.12F * end) * lit(31, x, y);
            }, (x, y) -> Sewn.at(plain ? Sewn.MAIN : Sewn.INSERT, x - zero, y));
            int round = Math.round((most * 0.7F + 3.4F) * FINE);
            Patch side = cover(name + "_side", round, high, (x, y) -> (x < 2 ? 0.74F + 0.1F * x : 0.94F + 0.08F * (float) Math.sin(Math.min(1.0F, x / 9.0F) * Math.PI)) * lit(32, x, y),
                    (x, y) -> Sewn.at(x == 1 && Math.floorMod(y, 4) != 3 && !plain ? Sewn.THREAD : Sewn.MAIN, x + 10, y));
            int deep = Math.round((most + Math.max(most, cut)) * FINE) + 2;
            int half = Math.round(most * FINE) + 1;
            Patch rear = shell && !bare ? plate(name + "_shell", deep, high)
                    : cover(name + "_rear", deep, high, (x, y) -> (0.86F + 0.06F * Math.min(1.0F, Math.min(x, deep - x) / 8.0F)) * lit(33, x, y), (x, y) -> Sewn.at(Sewn.MAIN, x - half, y));
            Patch edge = shell && !bare ? plate(name + "_rim", 14, high) : side;
            for (int i = 0; i + 1 < n; i++) {
                Row a = rows.get(i);
                Row b = rows.get(i + 1);
                float va = high - run[i] * FINE;
                float vb = high - run[i + 1] * FINE;
                for (int s = -1; s <= 1; s += 2) {
                    float stop = s > 0 ? cut : 0.0F;
                    float[][] p = a.points(stop);
                    float[][] q = b.points(stop);
                    // (Which way's out: the way it looks in the middle, and round from there.)
                    float turn = Math.signum(dot(cross(new float[] {s, 0, 0}, along), rows.get(n / 2).out));
                    float gone = 0.0F;
                    float gone2 = 0.0F;
                    for (int k = 0; k < 7; k++) {
                        float[] p0 = a.on(s, p[k]);
                        float[] p1 = a.on(s, p[k + 1]);
                        float[] q0 = b.on(s, q[k]);
                        float[] q1 = b.on(s, q[k + 1]);
                        float[] way = cross(sum(less(p1, p0), less(q1, q0), 1.0F), sum(less(q0, p0), less(q1, p1), 1.0F));
                        if (length(way) < 1.0E-4F) {
                            continue;
                        }
                        way = new float[] {way[0] * turn, way[1] * turn, way[2] * turn};
                        float far = (float) Math.hypot(p[k + 1][0] - p[k][0], p[k + 1][1] - p[k][1]);
                        float far2 = (float) Math.hypot(q[k + 1][0] - q[k][0], q[k + 1][1] - q[k][1]);
                        if (k == 0) {
                            face(0, panel, way, corner(p0, middle + s * p[0][0] * FINE, va), corner(p1, middle + s * p[1][0] * FINE, va), corner(q1, middle + s * q[1][0] * FINE, vb),
                                    corner(q0, middle + s * q[0][0] * FINE, vb));
                            continue;
                        }
                        if (k == 6) {
                            face(0, rear, way, corner(p0, half + s * p[6][0] * FINE, va), corner(p1, half + s * p[7][0] * FINE, va), corner(q1, half + s * q[7][0] * FINE, vb),
                                    corner(q0, half + s * q[6][0] * FINE, vb));
                            continue;
                        }
                        boolean out = shell && !bare && k >= 4;
                        float u0 = out ? (k - 4) * 6.0F : gone * FINE;
                        float u1 = out ? (k - 3) * 6.0F : (gone + far) * FINE;
                        float u2 = out ? (k - 4) * 6.0F : gone2 * FINE;
                        float u3 = out ? (k - 3) * 6.0F : (gone2 + far2) * FINE;
                        face(0, out ? edge : side, way, corner(p0, u0, va), corner(p1, u1, va), corner(q1, u3, vb), corner(q0, u2, vb));
                        gone += far;
                        gone2 += far2;
                    }
                }
            }
            // The ends of it, flat, where it's rounded down to nearly nothing.
            for (int end = 0; end < 2; end++) {
                Row row = rows.get(end == 0 ? 0 : n - 1);
                float v = end == 0 ? high - 1 : 1;
                float[] way = {0, along[1] * (end == 0 ? -1 : 1), along[2] * (end == 0 ? -1 : 1)};
                for (int s = -1; s <= 1; s += 2) {
                    float[][] p = row.points(s > 0 ? cut : 0.0F);
                    float low = p[6][1];
                    for (int k = 0; k < 6; k++) {
                        float[] a = row.on(s, p[k]);
                        float[] b = row.on(s, p[k + 1]);
                        float[] c = row.on(s, new float[] {p[k + 1][0], low});
                        float[] d = row.on(s, new float[] {p[k][0], low});
                        face(0, rear, way, corner(a, half + s * p[k][0] * FINE, v), corner(b, half + s * p[k + 1][0] * FINE, v), corner(c, half + s * p[k + 1][0] * FINE, v),
                                corner(d, half + s * p[k][0] * FINE, v));
                    }
                }
            }
            if (!bare && design.is(Pick.PIPING)) {
                for (int s = -1; s <= 1; s += 2) {
                    if (s > 0 && cut > 0.0F) {
                        continue;
                    }
                    List<float[]> line = new ArrayList<>();
                    List<float[]> inner = new ArrayList<>();
                    for (Row row : rows) {
                        float[][] p = row.points(0.0F);
                        line.add(row.on(s, new float[] {p[3][0], p[3][1] + 0.04F}));
                        inner.add(row.on(s, new float[] {p[1][0], p[1][1] + 0.05F}));
                    }
                    cord(line);
                    if (design.get(Pick.PIPING) == Pick.DOUBLE) {
                        cord(inner);
                    }
                }
            }
        }

        private void cord(List<float[]> line) {
            tube(DETAIL, flat("piping", design.get(Pick.PIPING_COLOR)), line, 0.11F, 4);
        }

        private float lean() {
            return SeatForm.rake(design) * Mth.DEG_TO_RAD;
        }

        private float[] up() {
            return new float[] {0, (float) Math.cos(lean()), (float) Math.sin(lean())};
        }

        private float[] out() {
            return new float[] {0, (float) Math.sin(lean()), -(float) Math.cos(lean())};
        }

        private float[] on(float x, float up, float out) {
            return SeatForm.onBack(design, x, up, out);
        }

        private Row backRow(float up, float gone) {
            float tall = SeatForm.tall(design);
            float at = up / tall;
            float half = SeatForm.half(design, at);
            float wide = Math.min(half - 0.9F, SeatForm.sideWide(design));
            return new Row(on(0, up, SeatForm.lumbar(design, at)), out(), half, half - wide, SeatForm.side(design, at), SeatForm.thick(design) + SeatForm.lumbar(design, at), gone);
        }

        private void back() {
            float tall = SeatForm.tall(design);
            float r = SeatForm.thick(design) / 2.0F;
            List<Row> rows = new ArrayList<>();
            rows.add(backRow(0.0F, 0.6F * r));
            rows.add(backRow(0.3F * r, 0.2F * r));
            int n = 11;
            for (int i = 0; i <= n; i++) {
                rows.add(backRow(Mth.lerp((float) i / n, 0.8F * r, tall - r), 0.0F));
            }
            rows.add(backRow(tall - 0.5F * r, 0.14F * r));
            rows.add(backRow(tall - 0.14F * r, 0.48F * r));
            rows.add(backRow(tall, 0.86F * r));
            cushion("back", rows, up(), design.get(Pick.BACK) == Pick.SHELL, true, false);
        }

        private Row lapRow(float ahead, float gone) {
            float half = SeatForm.lapHalf(design, ahead);
            float y = SeatForm.lapHigh(design, ahead);
            float wide = Math.min(half - 0.9F, SeatForm.sideWide(design) + 0.1F);
            // (Its sides start from nothing under the back.)
            float side = SeatForm.lapSide(design) * Mth.clamp((ahead + SeatForm.BEHIND) / 1.6F, 0.0F, 1.0F);
            return new Row(new float[] {0, y, -ahead}, new float[] {0, 1, 0}, half, half - wide, side, y - SeatForm.UNDER, gone);
        }

        private void lap() {
            float front = SeatForm.ahead(design);
            float r = 0.95F;
            List<Row> rows = new ArrayList<>();
            int n = 7;
            for (int i = 0; i <= n; i++) {
                rows.add(lapRow(Mth.lerp((float) i / n, -SeatForm.BEHIND, front - r), 0.0F));
            }
            rows.add(lapRow(front - 0.5F * r, 0.13F * r));
            rows.add(lapRow(front - 0.14F * r, 0.45F * r));
            rows.add(lapRow(front, 0.8F * r));
            cushion("lap", rows, new float[] {0, 0, -1}, false, true, false);
        }

        private void head() {
            int head = design.get(Pick.HEAD);
            float foot = SeatForm.headFoot(design);
            float half = SeatForm.headHalf(design);
            float tall = SeatForm.headTall(design);
            if (head == Pick.NO_HEAD) {
                return;
            }
            float thick = SeatForm.thick(design);
            if (head == Pick.HOOP) { // just a bent tube, with somewhere for your head to go through if it has to
                List<float[]> line = new ArrayList<>();
                for (float[] at : new float[][] {{-half, 0}, {-half, 0.55F}, {-half * 0.92F, 0.85F}, {-half * 0.6F, 1.0F}, {half * 0.6F, 1.0F}, {half * 0.92F, 0.85F}, {half, 0.55F}, {half, 0}}) {
                    line.add(on(at[0], foot + at[1] * (tall + 0.6F), -thick * 0.45F));
                }
                tube(0, pipe(), line, 0.25F, 6);
                return;
            }
            if (head == Pick.ROLL) {
                List<float[]> line = new ArrayList<>();
                float[][] ends = {{-1.0F, 0.35F}, {-0.96F, 0.8F}, {-0.86F, 1.0F}, {0.86F, 1.0F}, {0.96F, 0.8F}, {1.0F, 0.35F}};
                float r = SeatForm.rollRound(design);
                for (float[] end : ends) {
                    line.add(on(end[0] * (half + 0.5F), foot + 0.4F, r * 0.75F));
                }
                Patch hide = cover("roll", 34, 14, (x, y) -> (0.8F + 0.2F * (0.5F + 0.5F * (float) Math.cos(y / 14.0F * Mth.TWO_PI))) * lit(36, x, y), (x, y) -> Sewn.at(Sewn.INSERT, x - 17, y));
                float[] big = new float[ends.length];
                for (int i = 0; i < big.length; i++) {
                    big[i] = r * ends[i][1];
                }
                tube(0, hide, line, big, 9);
                if (!bare) {
                    for (int s = -1; s <= 1; s += 2) { // what holds it there
                        List<float[]> strap = new ArrayList<>();
                        for (float[] at : new float[][] {{foot - 0.2F, r * 1.75F}, {foot + 0.75F, r * 1.72F}, {SeatForm.tall(design) + 0.15F, 0.1F}, {SeatForm.tall(design) + 0.15F, -thick - 0.1F}, {foot, -thick - 0.1F}}) {
                            strap.add(on(s * half * 0.62F, at[0], at[1]));
                        }
                        ribbon(DETAIL, flat("strap", 0x2A2620), strap, 0.42F);
                    }
                }
                return;
            }
            boolean winged = head == Pick.WINGED;
            boolean built = head == Pick.BUILT_IN;
            float deep = winged ? 1.25F : Math.min(1.5F, thick * 0.9F);
            float r = deep / 2.0F;
            float shoulders = Math.max(half, Math.min(SeatForm.half(design, 1.0F) - 0.5F, half + 1.2F));
            List<Row> rows = new ArrayList<>();
            int n = 5;
            for (int i = 0; i <= n + 5; i++) {
                float at = i < 2 ? i * 0.35F * r : i <= n + 2 ? Mth.lerp((i - 2.0F) / n, 0.9F * r, tall - r) : i == n + 3 ? tall - 0.5F * r : i == n + 4 ? tall - 0.14F * r : tall;
                float gone = i == 0 ? built ? 0.0F : 0.6F * r : i == 1 ? built ? 0.0F : 0.2F * r : i <= n + 2 ? 0.0F : i == n + 3 ? 0.14F * r : i == n + 4 ? 0.48F * r : 0.84F * r;
                float share = at / tall;
                float wide = built ? Mth.lerp(Mth.clamp(share * 1.7F, 0.0F, 1.0F), shoulders, half) : half * (1.0F - 0.1F * (2.0F * share - 1.0F) * (2.0F * share - 1.0F)) + (winged ? 0.55F : 0.0F);
                float edge = winged ? 0.95F : 0.55F;
                rows.add(new Row(on(0, foot + at, built ? -0.12F : 0.1F), out(), wide, wide - edge, winged ? 1.7F - 0.5F * share : 0.12F, deep, gone));
            }
            cushion("head", rows, up(), winged && design.get(Pick.BACK) == Pick.SHELL, false, false);
            if (!built) {
                for (int s = -1; s <= 1; s += 2) {
                    float x = s * half * 0.55F;
                    tube(DETAIL, m.patch("post", 16, 8, (u, v) -> SeatPaint.tube(Tube.CHROME, Tube.CHROME.rgb, u, v, (v + 0.5F) / 8.0F)), List.of(on(x, SeatForm.tall(design) - 0.6F, -thick * 0.5F), on(x, foot + 0.6F, -thick * 0.5F)),
                            0.17F, 6);
                }
            }
        }

        private void arms() {
            int arms = design.get(Pick.ARMS);
            if (arms == Pick.NO_ARMS) {
                return;
            }
            for (int s = -1; s <= 1; s += 2) {
                if (s < 0 && arms == Pick.ONE_ARM) {
                    continue;
                }
                boolean fold = s > 0 && reach > 0.0F; // (a bench's is in the middle of it, half on either side)
                float x = fold ? reach - 0.55F : s * (Math.max(SeatForm.half(design, 0.3F), SeatForm.lapHalf(design, 0.0F)) + 0.42F);
                List<Row> rows = new ArrayList<>();
                float r = 0.42F;
                float from = fold ? -3.4F : -1.6F; // (that one comes out of the back)
                float to = 4.3F;
                float[][] at = {{from, 0.5F * r}, {from + 0.3F, 0.0F}, {(from + to) / 2, 0.0F}, {to - 0.5F, 0.0F}, {to - 0.2F, 0.2F * r}, {to, 0.7F * r}};
                for (float[] each : at) {
                    rows.add(new Row(new float[] {x, 3.35F, -each[0]}, new float[] {0, 1, 0}, 0.55F, 0.3F, 0.02F, 2.0F * r, each[1]));
                }
                cushion("arm" + (fold ? "_fold" : ""), rows, new float[] {0, 0, -1}, false, false, true);
                if (!fold) {
                    tube(0, pipe(), List.of(new float[] {x, 2.9F, 1.6F}, new float[] {x, 0.2F, 1.9F}, new float[] {x - Math.signum(x) * 0.8F, -1.6F, 1.9F}), 0.24F, 6);
                    tube(0, pipe(), List.of(new float[] {x, 2.7F, -2.6F}, new float[] {x, -0.4F, -2.2F}, new float[] {x - Math.signum(x) * 0.7F, -1.6F, -2.0F}), 0.24F, 6);
                }
            }
        }

        // ---- tubes ----

        private Patch pipe() {
            Tube tube = design.tube();
            int color = design.tubeColor();
            return m.patch("pipe", 56, 8, (x, y) -> SeatPaint.tube(tube, color, x, y, (y + 0.5F) / 8.0F));
        }

        private void tube(int flags, Patch patch, List<float[]> line, float r, int sides) {
            float[] all = new float[line.size()];
            java.util.Arrays.fill(all, r);
            tube(flags, patch, line, all, sides);
        }

        /** A tube along {@code line}, as thick as {@code r} says at each of its points. Its picture goes along it, and round it once from the top. */
        private void tube(int flags, Patch patch, List<float[]> line, float[] r, int sides) {
            int n = line.size();
            float[][][] rings = new float[n][][];
            float[][] ways = new float[n][];
            float[] side = null;
            for (int i = 0; i < n; i++) {
                float[] way = unit(less(line.get(Math.min(n - 1, i + 1)), line.get(Math.max(0, i - 1))));
                ways[i] = way;
                // (Each ring's turned as little as it can be from the one before.)
                float[] from = side != null ? side : Math.abs(way[1]) > 0.8F ? new float[] {0, 0, -1} : new float[] {0, 1, 0};
                side = unit(sum(from, way, -dot(from, way)));
                float[] other = cross(way, side);
                rings[i] = new float[sides][];
                for (int k = 0; k < sides; k++) {
                    double turn = 2.0 * Math.PI * k / sides;
                    rings[i][k] = sum(sum(line.get(i), side, r[i] * (float) Math.cos(turn)), other, r[i] * (float) Math.sin(turn));
                }
            }
            float at = 0.0F;
            for (int i = 0; i + 1 < n; i++) {
                float far = length(less(line.get(i + 1), line.get(i))) * FINE;
                if (at + far > patch.width) {
                    at = 0.0F;
                }
                float to = Math.min(patch.width, at + far);
                float[] middle = sum(line.get(i), less(line.get(i + 1), line.get(i)), 0.5F);
                for (int k = 0; k < sides; k++) {
                    int next = (k + 1) % sides;
                    float v0 = (float) k / sides * patch.height;
                    float v1 = (k + 1.0F) / sides * patch.height;
                    float[] mid = {0, 0, 0};
                    for (float[] each : new float[][] {rings[i][k], rings[i][next], rings[i + 1][k], rings[i + 1][next]}) {
                        mid = sum(mid, each, 0.25F);
                    }
                    face(flags, patch, less(mid, middle), corner(rings[i][k], at, v0), corner(rings[i][next], at, v1), corner(rings[i + 1][next], to, v1), corner(rings[i + 1][k], to, v0));
                }
                at = to;
            }
            for (int end = 0; end < 2; end++) {
                int i = end == 0 ? 0 : n - 1;
                float[][] corners = new float[sides][];
                for (int k = 0; k < sides; k++) {
                    corners[k] = corner(rings[i][k], 1, 1);
                }
                face(flags, patch, new float[] {ways[i][0] * (end == 0 ? -1 : 1), ways[i][1] * (end == 0 ? -1 : 1), ways[i][2] * (end == 0 ? -1 : 1)}, corners);
            }
        }

        /** Webbing along {@code line}, {@code wide} across the seat. */
        private void ribbon(int flags, Patch patch, List<float[]> line, float wide) {
            float at = 0.0F;
            for (int i = 0; i + 1 < line.size(); i++) {
                float[] a = line.get(i);
                float[] b = line.get(i + 1);
                float far = length(less(b, a)) * FINE;
                at = at + far > patch.height ? 0.0F : at;
                float to = Math.min(patch.height, at + far);
                float[] along = unit(less(b, a));
                float[] side = Math.abs(along[0]) > 0.7F ? new float[] {0, wide / 2.0F, 0} : new float[] {wide / 2.0F, 0, 0};
                float[] way = cross(along, side);
                way = way[2] > 0.0F && i < 2 || way[1] < 0.0F && Math.abs(way[1]) > Math.abs(way[2]) ? new float[] {-way[0], -way[1], -way[2]} : way;
                face(flags, patch, way, corner(sum(a, side, -1), 0, at), corner(sum(a, side, 1), patch.width, at), corner(sum(b, side, 1), patch.width, to), corner(sum(b, side, -1), 0, to));
                at = to;
            }
        }

        private void box(int flags, Patch patch, float x0, float y0, float z0, float x1, float y1, float z1) {
            float[][] at = {{x0, y0, z0}, {x1, y1, z1}};
            for (int axis = 0; axis < 3; axis++) {
                int a = (axis + 1) % 3;
                int b = (axis + 2) % 3;
                for (int end = 0; end < 2; end++) {
                    float[][] corners = new float[4][];
                    for (int k = 0; k < 4; k++) {
                        float[] corner = new float[3];
                        corner[axis] = at[end][axis];
                        corner[a] = at[k == 1 || k == 2 ? 1 : 0][a];
                        corner[b] = at[k >= 2 ? 1 : 0][b];
                        corners[k] = corner(corner, Math.min(patch.width, (corner[a] - at[0][a]) * FINE), Math.min(patch.height, (corner[b] - at[0][b]) * FINE));
                    }
                    float[] way = new float[3];
                    way[axis] = end == 0 ? -1 : 1;
                    face(flags, patch, way, corners);
                }
            }
        }

        // ---- the frame ----

        private void frame() {
            boolean open = frame || bare || design.get(Pick.BACK) == Pick.OPEN;
            float deep = SeatForm.thick(design);
            if (open && !(bare && design.get(Pick.BACK) == Pick.SHELL)) {
                float out = frame ? -deep * 0.5F : -deep - 0.16F;
                List<float[]> hoop = new ArrayList<>();
                for (float[] at : SeatForm.hoop(design, reach)) {
                    hoop.add(on(at[0], at[1], out));
                }
                // Down to the pan at either end.
                hoop.add(0, new float[] {hoop.get(0)[0], SeatForm.UNDER - 0.1F, hoop.get(0)[2] - 0.5F});
                float[] last = hoop.get(hoop.size() - 1);
                hoop.add(new float[] {last[0], SeatForm.UNDER - 0.1F, last[2] - 0.5F});
                tube(0, pipe(), hoop, SeatForm.PIPE, 6);
                for (float[] brace : SeatForm.braces(design, reach)) {
                    tube(0, pipe(), List.of(on(brace[0], brace[1], out), on(brace[2], brace[3], out)), 0.2F, 5);
                }
                if (design.get(Pick.BRACE) == Pick.NET) {
                    net(out);
                }
            }
            pan();
            switch (design.get(Pick.BASE)) {
                case Pick.BRACKETS -> brackets();
                case Pick.PEDESTAL -> pedestal();
                case Pick.COILS -> coils();
                case Pick.LEGS -> legs();
                default -> rails();
            }
        }

        /** Wires across it, to and fro. */
        private void net(float out) {
            Patch wires = m.patch("net", 48, 48, (x, y) -> {
                int a = Math.floorMod(x + y, 6);
                int b = Math.floorMod(x - y, 6);
                return a == 0 || b == 0 ? shade(design.tubeColor(), a == 0 ? 1.12F : 0.88F) : 0;
            });
            float tall = SeatForm.tall(design);
            for (int i = 0; i < 6; i++) {
                float low = Mth.lerp(i / 6.0F, 0.04F, 0.97F);
                float high = Mth.lerp((i + 1) / 6.0F, 0.04F, 0.97F);
                float[][] at = new float[4][];
                for (int k = 0; k < 4; k++) {
                    float up = k < 2 ? low : high;
                    float half = SeatForm.half(design, up) - 0.45F;
                    float x = k == 0 || k == 3 ? -half : reach > 0.0F ? reach : half;
                    at[k] = corner(on(x, up * tall, out), Mth.clamp(24 + x * FINE * 0.9F, 0, 48), Mth.clamp(48 - up * 46.0F, 0, 48));
                }
                face(0, wires, new float[] {0, 0, 1}, at);
            }
        }

        private void pan() {
            float back = SeatForm.lapHalf(design, -SeatForm.BEHIND) - 0.4F;
            float front = SeatForm.lapHalf(design, SeatForm.ahead(design)) - 0.4F;
            float y = SeatForm.UNDER - 0.12F;
            float z0 = SeatForm.BEHIND - 0.3F;
            float z1 = -SeatForm.ahead(design) + 0.6F;
            // A loop of the same tube, under the edge of what's sat on.
            float inner = reach > 0.0F ? reach - SeatForm.PIPE : 0.0F;
            List<float[]> loop = new ArrayList<>(List.of(new float[] {inner > 0.0F ? inner : back, y, z0}, new float[] {-back + 0.5F, y, z0}, new float[] {-back, y, z0 - 0.6F}, new float[] {-front, y, z1 + 0.8F},
                    new float[] {-front + 0.7F, y, z1}, new float[] {inner > 0.0F ? inner : front - 0.7F, y, z1}));
            if (inner > 0.0F) {
                loop.add(new float[] {inner, y, z0});
            } else {
                loop.addAll(List.of(new float[] {front, y, z1 + 0.8F}, new float[] {back, y, z0 - 0.6F}, new float[] {back - 0.5F, y, z0}));
            }
            tube(0, pipe(), loop, SeatForm.PIPE, 6);
            float far = inner > 0.0F ? inner : Math.min(back, front) - 0.1F;
            float near = -Math.min(back, front) + 0.1F;
            if (frame) {
                // What the foam sits on: springs, to and fro.
                Patch wire = m.patch("wire", 24, 4, (x, v) -> shade(0x9AA1AB, 0.8F + 0.1F * v));
                for (int i = 0; i < 5; i++) {
                    float x = Mth.lerp((i + 0.5F) / 5.0F, near, far);
                    List<float[]> line = new ArrayList<>();
                    for (int k = 0; k <= 12; k++) {
                        line.add(new float[] {x + (k % 2 == 0 ? 0.32F : -0.32F) * (k == 0 || k == 12 ? 0 : 1), y + 0.1F, Mth.lerp(k / 12.0F, z0, z1)});
                    }
                    tube(DETAIL, wire, line, 0.08F, 4);
                }
            } else {
                box(0, plate("pan", 48, 40), near, SeatForm.UNDER - SeatForm.PAN, z1 + 0.3F, far, SeatForm.UNDER + 0.05F, z0 - 0.2F);
            }
        }

        private float base() {
            return SeatForm.UNDER - 0.35F;
        }

        /** How wide apart what it stands on is. */
        private float stance() {
            return Math.min(SeatForm.lapHalf(design, 0.0F), 3.8F) - 0.75F;
        }

        private void rails() {
            Patch steel = m.patch("rail", 40, 8, (x, y) -> shade(y == 3 && x % 4 == 0 ? 0x2C2F34 : 0x8E949D, 0.92F + 0.08F * ShapeMaker.hash(x, y, 41)));
            float y = -Math.max(floor, 3.0F);
            for (int s = -1; s <= 1; s += 2) {
                float x = s * stance();
                box(0, steel, x - 0.36F, y, -4.4F, x + 0.36F, y + 0.4F, 2.9F);
                box(0, steel, x - 0.2F, y + 0.4F, -4.0F, x + 0.2F, y + 0.7F, 2.4F);
                for (float z : new float[] {-2.8F, 1.6F}) { // what's between those and the pan, however far that is
                    if (base() - y > 0.7F) {
                        box(0, flat("riser", 0x2B2E33), x - 0.28F, y + 0.7F, z - 0.45F, x + 0.28F, base() + 0.2F, z + 0.45F);
                    }
                }
            }
        }

        private void brackets() {
            float y = -Math.max(floor, 2.6F);
            Patch side = plate("bracket", 32, 32);
            Patch hole = flat("hole", 0x141518);
            for (int s = -1; s <= 1; s += 2) {
                float x = s * (stance() + 0.62F);
                box(0, side, Math.min(x, x + s * 0.16F), y, -3.0F, Math.max(x, x + s * 0.16F), SeatForm.UNDER + 0.7F, 1.8F);
                box(0, side, Math.min(x, x - s * 0.9F), y, -3.0F, Math.max(x, x - s * 0.9F), y + 0.16F, 1.8F);
                for (float z : new float[] {-2.2F, -0.6F, 1.0F}) {
                    float at = x + s * 0.18F;
                    face(DETAIL, hole, new float[] {s, 0, 0}, corner(new float[] {at, SeatForm.UNDER - 0.15F, z - 0.32F}, 0, 0), corner(new float[] {at, SeatForm.UNDER - 0.15F, z + 0.32F}, 8, 0),
                            corner(new float[] {at, SeatForm.UNDER + 0.42F, z + 0.32F}, 8, 8), corner(new float[] {at, SeatForm.UNDER + 0.42F, z - 0.32F}, 0, 8));
                }
            }
        }

        private void pedestal() {
            float y = -Math.max(floor, 2.7F);
            float z = -0.6F;
            tube(0, pipe(), List.of(new float[] {0, y, z}, new float[] {0, y + 0.22F, z}, new float[] {0, y + 0.3F, z}, new float[] {0, base() - 0.2F, z}, new float[] {0, base() + 0.2F, z}),
                    new float[] {2.3F, 2.2F, 0.75F, 0.7F, 1.6F}, 12);
        }

        private void coils() {
            float y = -Math.max(floor, 3.2F);
            Patch wire = m.patch("coil", 24, 4, (x, v) -> shade(0xA8AFB9, 0.78F + 0.12F * v));
            box(0, plate("foot", 40, 36), -stance() - 0.5F, y, -3.4F, stance() + 0.5F, y + 0.25F, 2.0F);
            for (int s = -1; s <= 1; s += 2) {
                for (float z : new float[] {-2.4F, 1.2F}) {
                    List<float[]> line = new ArrayList<>();
                    int n = 20;
                    for (int i = 0; i <= n; i++) {
                        double turn = i * Math.PI * 2.0 / 7.0;
                        line.add(new float[] {s * (stance() - 0.3F) + 0.55F * (float) Math.cos(turn), Mth.lerp((float) i / n, y + 0.3F, base() + 0.2F), z + 0.55F * (float) Math.sin(turn)});
                    }
                    tube(0, wire, line, 0.13F, 4);
                }
            }
        }

        private void legs() {
            float y = -Math.max(floor, 3.2F);
            for (int s = -1; s <= 1; s += 2) {
                for (float z : new float[] {-SeatForm.ahead(design) + 1.4F, 1.5F}) {
                    float x = s * (stance() + 0.1F);
                    float out = z < 0 ? -0.5F : 0.5F;
                    float[] top = {x, base() + 0.35F, z};
                    float[] foot = {x + s * 0.45F, y, z + out};
                    List<float[]> line = new ArrayList<>();
                    for (float at : new float[] {0.0F, 0.2F, 0.32F, 0.44F, 0.9F, 1.0F}) {
                        line.add(sum(top, less(foot, top), at));
                    }
                    tube(0, pipe(), line, new float[] {0.42F, 0.45F, 0.28F, 0.42F, 0.2F, 0.24F}, 7);
                }
            }
        }

        // ---- what's on the front of it ----

        /** A flat bit on the front of the back, with its middle {@code x} across and {@code up} it. */
        private void on(int flags, Patch patch, float x, float up, float out, float wide, float high, boolean mirrored) {
            float u0 = mirrored ? patch.width : 0;
            float u1 = patch.width - u0;
            face(flags, patch, out < 0.0F ? new float[] {0, 0, 1} : out(), corner(on(x - wide / 2, up - high / 2, out), u0, patch.height), corner(on(x + wide / 2, up - high / 2, out), u1, patch.height),
                    corner(on(x + wide / 2, up + high / 2, out), u1, 0), corner(on(x - wide / 2, up + high / 2, out), u0, 0));
        }

        private void slots() {
            int which = design.get(Pick.SLOTS);
            float up = SeatForm.slotsUp(design);
            boolean round = which == Pick.FOUR_HOLES;
            boolean wide = which == Pick.WIDE_SLOT;
            int w = wide ? 60 : 24;
            int h = round ? 24 : 16;
            int ring = design.get(Pick.TUBE) == Tube.STEEL.ordinal() ? 0xB4BAC3 : design.tubeColor();
            Patch hole = m.patch("slot", w, h, (x, y) -> {
                float dx = Math.max(0.0F, Math.abs(x + 0.5F - w / 2.0F) - (w - h) / 2.0F);
                float far = (float) Math.hypot(dx, y + 0.5F - h / 2.0F) / (h / 2.0F);
                return far > 1.0F ? 0 : far > 0.72F ? shade(ring, y < h / 2 ? 1.1F : 0.8F) : shade(0x0E0F11, 1.0F);
            });
            float lift = SeatForm.lumbar(design, up / SeatForm.tall(design)) + 0.05F;
            if (wide) {
                on(DETAIL, hole, 0, up, lift, 3.9F, 1.05F, false);
                return;
            }
            for (int s = -1; s <= 1; s += 2) {
                on(DETAIL, hole, s * SeatForm.SLOT, up, lift, round ? 1.05F : 1.4F, round ? 1.05F : 0.95F, false);
                if (round) {
                    on(DETAIL, hole, s * SeatForm.SLOT, up - 1.35F, lift, 1.05F, 1.05F, false);
                }
            }
        }

        private void harness() {
            int color = design.get(Pick.HARNESS_COLOR);
            Patch web = m.patch("web", 8, 40, (x, y) -> shade(color, (x == 0 || x == 7 ? 0.72F : x == 1 || x == 6 ? 1.08F : 0.96F) * (y % 2 == 0 ? 1.0F : 0.92F)));
            Patch steel = flat("buckle", 0xC2C8D0);
            float tall = SeatForm.tall(design);
            boolean holes = design.is(Pick.SLOTS);
            float top = SeatForm.slotsUp(design) - (design.get(Pick.SLOTS) == Pick.FOUR_HOLES ? 1.35F : 0.0F);
            float lap = SeatForm.lapHigh(design, 1.4F) + 0.22F;
            float x1 = Math.min(SeatForm.half(design, 0.1F), SeatForm.lapHalf(design, -1.0F)) - 0.5F;
            for (int s = -1; s <= 1; s += 2) {
                List<float[]> strap = new ArrayList<>();
                if (!holes) { // over the top, then
                    strap.add(on(s * SeatForm.SLOT, tall * 0.8F, -SeatForm.thick(design) - 0.12F));
                    strap.add(on(s * SeatForm.SLOT, tall + 0.12F, -SeatForm.thick(design) * 0.5F));
                }
                for (float up : new float[] {top, 0.62F * tall, 0.42F * tall, 0.27F * tall}) {
                    if (up <= top) {
                        strap.add(on(s * (0.7F + 0.65F * up / top), up, SeatForm.lumbar(design, up / tall) + 0.16F));
                    }
                }
                strap.add(new float[] {s * 0.62F, lap + 0.9F, 0.9F});
                strap.add(new float[] {s * 0.42F, lap + 0.05F, -1.0F});
                ribbon(0, web, strap, 0.95F);
                ribbon(0, web, List.of(new float[] {s * x1, lap + 0.75F, 1.7F}, new float[] {s * (x1 - 0.5F), lap + 0.12F, 0.2F}, new float[] {s * 0.5F, lap + 0.08F, -1.3F}), 0.85F);
                on(DETAIL, steel, s * (0.7F + 0.65F * 0.72F), top * 0.72F, SeatForm.lumbar(design, 0.6F) + 0.24F, 1.15F, 0.6F, false);
            }
            // Round, with a cam to turn.
            tube(0, steel, List.of(new float[] {0, lap - 0.05F, -1.35F}, new float[] {0, lap + 0.28F, -1.35F}), 0.8F, 8);
            box(DETAIL, flat("cam", color), -0.6F, lap + 0.28F, -1.55F, 0.6F, lap + 0.42F, -1.15F);
        }

        private void badge() {
            Patch sewn = m.patch("badge", BADGE, BADGE, (x, y) -> SeatPaint.badge(design, x, y, BADGE));
            float tall = SeatForm.tall(design);
            int at = design.badgeAt();
            boolean over = right != flip < 0.0F;
            if (at == Pick.AT_HEAD) {
                float big = Math.min(2.6F, Math.min(SeatForm.headTall(design) * 0.72F, SeatForm.headHalf(design) * 1.5F));
                on(DETAIL, sewn, 0, SeatForm.headFoot(design) + SeatForm.headTall(design) * 0.52F, (design.get(Pick.HEAD) == Pick.BUILT_IN ? -0.12F : 0.1F) + 0.05F, big, big, !over);
            } else if (at == Pick.AT_SHOULDERS) {
                float up = tall * (design.is(Pick.SLOTS) ? 0.6F : 0.74F);
                on(DETAIL, sewn, 0, up, SeatForm.lumbar(design, up / tall) + 0.06F, 3.4F, 3.4F, !over);
            } else {
                on(DETAIL, sewn, 0, tall * 0.66F, -SeatForm.thick(design) - (design.get(Pick.BACK) == Pick.OPEN ? 0.62F : 0.07F), 4.2F, 4.2F, over);
            }
        }
    }
}
