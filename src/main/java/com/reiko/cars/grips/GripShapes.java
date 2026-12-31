package com.reiko.cars.grips;

import static com.reiko.cars.glass.ShapeMaker.DETAIL;
import static com.reiko.cars.glass.ShapeMaker.TRIM;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.glass.ShapeMaker.Patch;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;

/**
 * What steering wheels and gear levers of people's own look like. A wheel's model has its zero in the middle of the rim, and leans back from whoever's driving, on a
 * column into the dashboard; a lever's is on the floor, where it tips. What turns with the wheel, or tips with the lever, is on the bone for what moves.
 */
public final class GripShapes {
    /** The ones there are of a wheel: in a car, in a truck or a bus, where it lies flatter, in a kart or a buggy, on its stem, and by itself, facing you. (A knob's always {@link #CAR}.) */
    public static final String CAR = "one";
    public static final String TRUCK = "truck";
    public static final String TOY = "toy";
    public static final String BARE = "bare";
    /** What moves by itself, by its number in the files. */
    private static final int MOVE = 9;
    /** How far a wheel leans back in each, in degrees. */
    private static final float LEANS = 22.0F;
    private static final float TRUCK_LEANS = 44.0F;
    /** Texels to each of the model's pixels. */
    private static final float FINE = 15.0F;
    private static final int KEPT = 120;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    private static final int PLASTIC = 0x24262A;

    private GripShapes() {
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                GripDesign design = GripDesign.of(shape.substring(shape.indexOf('#') + 1));
                boolean wheel = design == null ? shape.startsWith(GripDesign.WHEEL) : design.isWheel();
                Maker maker = new Maker(design == null ? GripDesign.plain(wheel) : design, model);
                if (wheel) {
                    maker.wheel();
                } else {
                    maker.lever();
                }
                mesh = maker.m.make(shape, model);
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    /** Which of those a wheel is in {@code frame}. */
    public static String model(com.reiko.cars.custom.FrameKind frame) {
        return frame.toy != null ? TOY : frame.type.isRigFrame() || frame.type.isBusFrame() ? TRUCK : CAR;
    }

    /** How far a wheel leans back from whoever's driving in {@code model}, in degrees: what it turns about points that far up from straight at them. */
    public static float leans(String model) {
        return switch (model) {
            case TRUCK -> TRUCK_LEANS;
            case TOY -> 90.0F;
            case BARE -> 0.0F;
            default -> LEANS;
        };
    }

    /** Where a point in a wheel's own plane is in {@code model}. */
    public static float[] put(String model, float x, float y, float z) {
        float lean = leans(model) * Mth.DEG_TO_RAD;
        float cos = (float) Math.cos(lean);
        float sin = (float) Math.sin(lean);
        return new float[] {x, y * cos + z * sin, z * cos - y * sin};
    }

    /** How many times further round a steering wheel goes than a car's wheels do. */
    public static final float ROUND = 3.2F;

    // ---- making one ----

    /** A corner of a face: where, and then its place in the picture. */
    private static float[] corner(float[] at, float u, float v) {
        return new float[] {at[0], at[1], at[2], u, v};
    }

    private static float[] sum(float[] a, float[] b, float by) {
        return new float[] {a[0] + b[0] * by, a[1] + b[1] * by, a[2] + b[2] * by};
    }

    private static float[] cross(float[] a, float[] b) {
        return new float[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static float[] unit(float[] a) {
        float length = Math.max(1.0E-6F, (float) Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]));
        return new float[] {a[0] / length, a[1] / length, a[2] / length};
    }

    private static final class Maker {
        private final GripDesign design;
        private final String model;
        private final boolean wheel;
        private final ShapeMaker m = new ShapeMaker();
        /** What it's all on: what moves, unless the whole of it turns with something else. */
        private int bone;
        /** How much nearer to the driver than usual it is. */
        private final float out;

        private Maker(GripDesign design, String model) {
            this.design = design;
            this.model = model;
            this.wheel = design.isWheel();
            this.bone = model.equals(TOY) ? TRIM : MOVE;
            // (A kart's stem ends where a flat wheel's middle would be: a deep one's further out on it.)
            this.out = wheel && model.equals(TOY) ? back() - 0.25F : 0.0F;
        }

        /** Where a point is in the model: a wheel's are in its own plane till then. */
        private float[] put(float[] at) {
            return wheel ? GripShapes.put(model, at[0], at[1], at[2] + out) : at;
        }

        /** How far behind the rim the back of what's in the middle is. */
        private float back() {
            return GripForm.dish(design) + (design.get(Choice.HUB) == Choice.RELEASE ? 0.7F : 0.12F);
        }

        private void face(int flags, Patch patch, float[] way, float[]... corners) {
            List<float[]> out = new ArrayList<>();
            for (float[] corner : corners) {
                out.add(corner(put(corner), corner[3], corner[4]));
            }
            m.face(bone, flags, 0, patch, out, put(way));
        }

        private Patch stuff(String name, Stuff stuff, DashColor color, float wide, float high) {
            return m.patch(name, wide * FINE, high * FINE, (x, y) -> GripPaint.stuff(stuff, color, x, y, 1.0F));
        }

        private Patch flat(String name, int rgb) {
            return m.patch(name, 8, 8, (x, y) -> shade(rgb, 0.96F + 0.06F * ShapeMaker.hash(x, y, 5)));
        }

        // ---- what they're both put together out of ----

        /** A box along three ways of its own: half as far each way as it goes, with {@code patch} spread over every side of it. */
        private void box(int flags, Patch patch, float[] middle, float[] x, float[] y, float[] z) {
            float[][] ways = {x, y, z};
            for (int k = 0; k < 3; k++) {
                float[] a = ways[(k + 1) % 3];
                float[] b = ways[(k + 2) % 3];
                for (int s = -1; s <= 1; s += 2) {
                    float[] on = sum(middle, ways[k], s);
                    float[] way = {ways[k][0] * s, ways[k][1] * s, ways[k][2] * s};
                    face(flags, patch, way, corner(sum(sum(on, a, -1), b, -1), 0, 0), corner(sum(sum(on, a, 1), b, -1), patch.width, 0),
                            corner(sum(sum(on, a, 1), b, 1), patch.width, patch.height), corner(sum(sum(on, a, -1), b, 1), 0, patch.height));
                }
            }
        }

        private void box(int flags, Patch patch, float x0, float y0, float z0, float x1, float y1, float z1) {
            box(flags, patch, new float[] {(x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2}, new float[] {(x1 - x0) / 2, 0, 0}, new float[] {0, (y1 - y0) / 2, 0}, new float[] {0, 0, (z1 - z0) / 2});
        }

        /** Something turned about a line from {@code from} along {@code up}: {@code rings} has how far along each is, and how far out. The picture goes round it once and along all of it. */
        private void turned(int flags, Patch patch, float[] from, float[] up, int sides, float[][] rings) {
            float[] a = unit(cross(Math.abs(up[1]) > 0.9F ? new float[] {0, 0, 1} : new float[] {0, 1, 0}, up));
            float[] b = cross(up, a);
            float all = 0.0F;
            for (int i = 1; i < rings.length; i++) {
                all += Math.hypot(rings[i][0] - rings[i - 1][0], rings[i][1] - rings[i - 1][1]);
            }
            float at = 0.0F;
            for (int i = 1; i < rings.length; i++) {
                float next = at + (float) Math.hypot(rings[i][0] - rings[i - 1][0], rings[i][1] - rings[i - 1][1]);
                float along = rings[i][0] - rings[i - 1][0];
                float out = rings[i][1] - rings[i - 1][1];
                for (int k = 0; k < sides; k++) {
                    float[] p = way(a, b, k, sides);
                    float[] q = way(a, b, k + 1, sides);
                    float[] mid = way(a, b, k + 0.5F, sides);
                    // (It looks away from the line, or along it where it's flat.)
                    float[] way = sum(new float[] {mid[0] * along, mid[1] * along, mid[2] * along}, up, -out);
                    float u0 = (float) k / sides * patch.width;
                    float u1 = (k + 1.0F) / sides * patch.width;
                    float v0 = (1.0F - at / all) * patch.height;
                    float v1 = (1.0F - next / all) * patch.height;
                    face(flags, patch, way, corner(on(from, up, p, rings[i - 1]), u0, v0), corner(on(from, up, q, rings[i - 1]), u1, v0), corner(on(from, up, q, rings[i]), u1, v1),
                            corner(on(from, up, p, rings[i]), u0, v1));
                }
                at = next;
            }
        }

        private static float[] way(float[] a, float[] b, float k, int sides) {
            double turn = 2.0 * Math.PI * k / sides;
            return sum(new float[] {a[0] * (float) Math.cos(turn), a[1] * (float) Math.cos(turn), a[2] * (float) Math.cos(turn)}, b, (float) Math.sin(turn));
        }

        private static float[] on(float[] from, float[] up, float[] out, float[] ring) {
            return sum(sum(from, up, ring[0]), out, ring[1]);
        }

        /** A flat round piece with all of {@code patch} on it, {@code right} way being its picture's right and {@code over} its top. */
        private void disc(int flags, Patch patch, float[] middle, float[] way, float[] right, float[] over, float r, int sides) {
            float[][] corners = new float[sides][];
            for (int k = 0; k < sides; k++) {
                double turn = 2.0 * Math.PI * (k + 0.5) / sides;
                float x = (float) Math.sin(turn);
                float y = (float) Math.cos(turn);
                corners[k] = corner(sum(sum(middle, right, x * r), over, y * r), (0.5F + 0.5F * x) * patch.width, (0.5F - 0.5F * y) * patch.height);
            }
            face(flags, patch, way, corners);
        }

        private void rod(int flags, Patch patch, float[] from, float[] to, float r, int sides) {
            float[] way = {to[0] - from[0], to[1] - from[1], to[2] - from[2]};
            float length = (float) Math.sqrt(way[0] * way[0] + way[1] * way[1] + way[2] * way[2]);
            turned(flags, patch, from, unit(way), sides, new float[][] {{0, r}, {length, r}});
        }

        // ---- a wheel ----

        private static final float[] AHEAD = {0, 0, 1};
        private static final float[] RIGHT = {1, 0, 0};
        private static final float[] UP = {0, 1, 0};

        private void wheel() {
            float top = GripForm.openTop(design);
            float bottom = GripForm.openBottom(design);
            if (top > 0.0F && bottom > 0.0F) {
                rim(top, 180.0F - bottom, false);
                rim(180.0F + bottom, 360.0F - top, false);
            } else if (top > 0.0F) {
                rim(top, 360.0F - top, false);
            } else if (bottom > 0.0F) {
                rim(bottom - 180.0F, 180.0F - bottom, false);
            } else {
                rim(-180.0F, 180.0F, true);
            }
            for (int i = 0; i < Choice.SPOKE_PLACES; i++) {
                if (design.hasSpoke(i)) {
                    spoke(i * GripForm.SPOKE_STEP);
                    if (i > 0 && i < Choice.SPOKE_PLACES - 1) {
                        spoke(-i * GripForm.SPOKE_STEP);
                    }
                }
            }
            hub();
            buttons();
            if (design.is(Choice.PADDLES)) {
                paddle(1);
                paddle(-1);
            }
            if (design.is(Choice.SPINNER)) {
                spinner();
            }
            column();
        }

        /** The middle of the rim, {@code degrees} round. */
        private float[] middle(float degrees) {
            float r = GripForm.radius(design, degrees);
            return new float[] {r * (float) Math.sin(degrees * Mth.DEG_TO_RAD), r * (float) Math.cos(degrees * Mth.DEG_TO_RAD), 0.0F};
        }

        /** Which way's out from the middle of the rim there: straight off it, whatever shape it is. */
        private float[] outward(float degrees) {
            float[] a = middle(degrees - 1.0F);
            float[] b = middle(degrees + 1.0F);
            return unit(new float[] {-(b[1] - a[1]), b[0] - a[0], 0.0F});
        }

        /** How far it is from the middle of the rim to its outside {@code degrees} round the wheel, {@code along} in pixels from where it starts, and {@code round} the rim itself: 0's the outside, 90 the front. */
        private float thick(float degrees, float along, float round) {
            float r = GripForm.tube(design);
            float far = Math.abs(Mth.wrapDegrees(degrees));
            float turn = round * Mth.DEG_TO_RAD;
            switch (design.get(Choice.GRIP)) {
                case Choice.THUMBS -> {
                    float near = Math.max(0.0F, 1.0F - Math.abs(far - 58.0F) / 15.0F);
                    r *= 1.0F + 0.42F * near * near * (3.0F - 2.0F * near) * (0.65F - 0.35F * (float) Math.cos(turn));
                }
                case Choice.FINGERS -> {
                    if (far > 34.0F && far < 146.0F) {
                        // (On the back and the inside, where they'd be.)
                        float back = Math.max(0.0F, 0.35F - 0.65F * (float) Math.sin(turn) - 0.3F * (float) Math.cos(turn));
                        r *= 1.0F + 0.26F * back * (float) Math.cos(far * 0.42F);
                    }
                }
                case Choice.TWISTED -> r *= 1.0F + 0.15F * (float) Math.cos(3.0F * turn - along * 3.4F);
                case Choice.BEADED -> r *= 0.72F + 0.5F * (float) Math.sqrt(Math.abs(Math.sin(along * Math.PI / 0.62F)));
                default -> {
                }
            }
            int zone = design.zone(GripForm.zone(degrees));
            return zone == Choice.BARE ? r : r + design.covering(zone).thick;
        }

        /** The rim from one place round it to another. */
        private void rim(float from, float to, boolean whole) {
            int grip = design.get(Choice.GRIP);
            int n = Math.max(12, Math.round((to - from) / 360.0F * (grip == Choice.BEADED ? 150 : grip == Choice.TWISTED ? 110 : grip == Choice.FINGERS ? 84 : 60)));
            int sides = grip == Choice.FACETED ? 6 : grip == Choice.TWISTED ? 12 : 10;
            float[] degrees = new float[n + 1];
            float[] along = new float[n + 1];
            for (int i = 0; i <= n; i++) {
                degrees[i] = Mth.lerp((float) i / n, from, to);
                if (i > 0) {
                    float[] a = middle(degrees[i - 1]);
                    float[] b = middle(degrees[i]);
                    along[i] = along[i - 1] + (float) Math.hypot(b[0] - a[0], b[1] - a[1]);
                }
            }
            float round = 2.0F * Mth.PI * (GripForm.tube(design) + 0.04F) * FINE;
            Patch patch = m.patch("rim" + Math.round(from), along[n] * FINE, round, (x, y) -> rimAt(x, y, degrees, along, Math.round(round)));
            float fine = patch.width / along[n];
            float[][][] all = new float[n + 1][][];
            for (int i = 0; i <= n; i++) {
                all[i] = ring(degrees[whole && i == n ? 0 : i], whole && i == n ? 0.0F : along[i], sides, 1.0F, 0.0F);
            }
            for (int i = 0; i < n; i++) {
                bridge(patch, all[i], all[i + 1], along[i] * fine, along[i + 1] * fine, middle((degrees[i] + degrees[i + 1]) / 2.0F));
            }
            if (!whole) {
                for (int end = 0; end < 2; end++) {
                    int i = end == 0 ? 0 : n;
                    float way = end == 0 ? -1.0F : 1.0F;
                    float[] on = middle(degrees[i]);
                    float r = GripForm.tube(design);
                    float[][] last = all[i];
                    float u = end == 0 ? 0.5F : patch.width - 0.5F;
                    for (float[] step : new float[][] {{0.55F, 0.86F}, {0.9F, 0.5F}}) { // (rounded off)
                        float[][] next = ring(degrees[i], along[i], sides, step[1], way * step[0] * r);
                        bridge(patch, last, next, u, u, on);
                        last = next;
                    }
                    float[][] corners = new float[sides][];
                    for (int k = 0; k < sides; k++) {
                        corners[k] = corner(last[k], u, (k + 0.5F) / sides * patch.height);
                    }
                    float[] out = outward(degrees[i]);
                    face(0, patch, new float[] {out[1] * way, -out[0] * way, 0.0F}, corners);
                }
            }
        }

        /** Once round the rim, at one place on it: {@code share} as far out as it'd be, and {@code on} along it from there. */
        private float[][] ring(float degrees, float along, int sides, float share, float on) {
            float[] middle = middle(degrees);
            float[] out = outward(degrees);
            float[] forward = {out[1], -out[0], 0.0F};
            float[][] ring = new float[sides][];
            for (int k = 0; k < sides; k++) {
                float round = 360.0F * (k + 0.5F) / sides;
                float r = thick(degrees, along, round) * share;
                float cos = (float) Math.cos(round * Mth.DEG_TO_RAD);
                float sin = (float) Math.sin(round * Mth.DEG_TO_RAD);
                ring[k] = new float[] {middle[0] + out[0] * r * cos + forward[0] * on, middle[1] + out[1] * r * cos + forward[1] * on, r * sin};
            }
            return ring;
        }

        private void bridge(Patch patch, float[][] a, float[][] b, float u0, float u1, float[] middle) {
            int sides = a.length;
            for (int k = 0; k < sides; k++) {
                int next = (k + 1) % sides;
                float v0 = (k + 0.5F) / sides * patch.height;
                float v1 = (k + 1.5F) / sides * patch.height;
                float[] way = {(a[k][0] + b[next][0]) / 2 - middle[0], (a[k][1] + b[next][1]) / 2 - middle[1], (a[k][2] + b[next][2]) / 2};
                if (v1 > patch.height) { // (over where the picture starts again)
                    float[] p = {(a[k][0] + a[next][0]) / 2, (a[k][1] + a[next][1]) / 2, (a[k][2] + a[next][2]) / 2};
                    float[] q = {(b[k][0] + b[next][0]) / 2, (b[k][1] + b[next][1]) / 2, (b[k][2] + b[next][2]) / 2};
                    face(0, patch, way, corner(a[k], u0, v0), corner(b[k], u1, v0), corner(q, u1, patch.height), corner(p, u0, patch.height));
                    face(0, patch, way, corner(p, u0, 0), corner(q, u1, 0), corner(b[next], u1, v1 - patch.height), corner(a[next], u0, v1 - patch.height));
                } else {
                    face(0, patch, way, corner(a[k], u0, v0), corner(b[k], u1, v0), corner(b[next], u1, v1), corner(a[next], u0, v1));
                }
            }
        }

        /** What color the rim is at a texel of its picture. */
        private int rimAt(int x, int y, float[] degrees, float[] along, int high) {
            float at = (x + 0.5F) / FINE;
            int i = 1;
            while (i < along.length - 1 && along[i] < at) {
                i++;
            }
            float t = Mth.clamp((at - along[i - 1]) / Math.max(1.0E-4F, along[i] - along[i - 1]), 0.0F, 1.0F);
            float round = Mth.lerp(t, degrees[i - 1], degrees[i]);
            float far = Math.abs(Mth.wrapDegrees(round));
            float pixels = GripForm.radius(design, round) * Mth.DEG_TO_RAD * FINE; // texels to a degree
            // The mark at the top of it.
            int mark = design.get(Choice.MARK);
            float half = mark == 0 ? 0.0F : mark == 1 ? 2.2F : 5.5F;
            if (far * pixels < half) {
                return shade(design.color(Choice.MARK_COLOR).rgb, far * pixels > half - 1.0F ? 0.8F : 1.0F);
            }
            int zone = GripForm.zone(far);
            int which = design.zone(zone);
            float light = 0.95F + 0.05F * (float) Math.cos(2.0 * Math.PI * (y + 0.5) / high - 1.2);
            if (which == Choice.BARE) {
                return GripPaint.stuff(design.stuff(), design.stuffColor(), x, y, light);
            }
            // Where one thing it's wrapped in stops and the next starts, it's turned under and sewn down.
            for (int end = 0; end < 2; end++) {
                int other = zone + (end == 0 ? -1 : 1);
                if (other >= 0 && other < Choice.ZONES && design.zone(other) != which) {
                    float off = Math.abs(far - (end == 0 ? GripForm.zoneStart(zone) : GripForm.zoneEnd(zone))) * pixels;
                    if (off < 1.0F) {
                        return shade(design.coverColor(which).rgb, 0.45F);
                    }
                    if (off >= 2.0F && off < 3.0F && design.stitch() != Choice.NO_STITCH && design.covering(which).isSewn()) {
                        return y % 3 == 0 ? shade(design.coverColor(which).rgb, 0.6F) : shade(design.thread().rgb, 1.0F);
                    }
                }
            }
            if (design.covering(which).isSewn()) {
                int sewn = GripPaint.stitch(design.stitch(), design.thread().rgb, x, y - Math.round(high * 0.44F)); // (up the inside, and round to the front a bit)
                if (sewn != 0) {
                    return sewn;
                }
            }
            return GripPaint.covering(design.covering(which), design.coverColor(which), x, y, light);
        }

        /** One of the spokes, from the middle out to the rim. */
        private void spoke(float degrees) {
            float sin = (float) Math.sin(degrees * Mth.DEG_TO_RAD);
            float cos = (float) Math.cos(degrees * Mth.DEG_TO_RAD);
            float[] side = {cos, -sin, 0.0F};
            float deep = GripForm.dish(design);
            float start = GripForm.hub(design) * 0.55F;
            float end = GripForm.radius(design, degrees) - GripForm.tube(design) * 0.55F;
            // Along flat for a bit, then up to the rim.
            float[][] line = {{start, -deep}, {start + (end - start) * 0.42F, -deep * 0.93F}, {end, -0.03F}};
            int style = design.get(Choice.SPOKES);
            float wide = 0.2F + 0.09F * design.get(Choice.SPOKES_WIDE);
            Stuff stuff = design.stuff(Choice.SPOKES_STUFF);
            DashColor color = design.color(Choice.SPOKES_COLOR);
            if (style == Choice.BANJO) {
                Patch wire = stuff("wire", stuff, color, 0.3F, 1.0F);
                int n = 4;
                for (int i = 0; i < n; i++) {
                    float off = (i - (n - 1) / 2.0F) * wide * 0.62F;
                    for (int k = 1; k < line.length; k++) {
                        rod(i % 3 == 0 ? 0 : DETAIL, wire, point(sin, cos, side, line[k - 1], off * (k == 1 ? 0.8F : 1.0F)), point(sin, cos, side, line[k], off), 0.05F, 5);
                    }
                }
                bar(stuff("clip", stuff, color, 1.0F, 0.2F), sin, cos, side, new float[][] {{end - 0.3F, line[2][1] - deep * 0.06F}, {end - 0.18F, line[2][1] - deep * 0.03F}}, new float[] {wide * 1.15F, wide * 1.15F}, 0.0F, 0.07F);
                return;
            }
            float[] wides = style == Choice.TAPERED ? new float[] {wide * 1.7F, wide * 1.15F, wide * 0.7F} : new float[] {wide, wide, wide};
            if (style == Choice.TWIN) {
                Patch patch = stuff("twin", stuff, color, end - start, wide);
                float[] thin = {wide * 0.3F, wide * 0.3F, wide * 0.3F};
                bar(patch, sin, cos, side, line, thin, wide * 0.95F, 0.055F);
                bar(patch, sin, cos, side, line, thin, -wide * 0.95F, 0.055F);
                return;
            }
            float length = end - start;
            float across = wides[0] * 2.0F * FINE;
            Patch patch = m.patch("spoke" + Math.round(length * FINE), length * FINE, across, (x, y) -> {
                float t = (x + 0.5F) / FINE;
                float v = (y + 0.5F - across / 2.0F) / FINE;
                if (style == Choice.DRILLED) {
                    float pitch = Math.max(0.42F, wide * 1.9F);
                    int holes = Math.max(1, (int) ((length - 0.75F) / pitch));
                    for (int i = 0; i < holes; i++) {
                        float off = (float) Math.hypot(t - 0.62F - pitch * (i + 0.5F) - (length - 0.95F - holes * pitch) / 2.0F, v);
                        float r = wide * (0.62F - 0.03F * i);
                        if (off < r) {
                            return off > r - 0.07F ? shade(stuff.isColored() ? color.rgb : stuff.rgb, 0.55F) : 0;
                        }
                    }
                } else if (style == Choice.SLOTTED) {
                    float in = Math.max(Math.max(0.68F - t, t - (length - 0.3F)), Math.abs(v) - wide * 0.42F);
                    if (in < 0.0F) {
                        return in > -0.07F ? shade(stuff.isColored() ? color.rgb : stuff.rgb, 0.55F) : 0;
                    }
                }
                return GripPaint.stuff(stuff, color, x, y, 1.0F);
            });
            bar(patch, sin, cos, side, line, wides, 0.0F, 0.06F);
        }

        private static float[] point(float sin, float cos, float[] side, float[] at, float off) {
            return new float[] {sin * at[0] + side[0] * off, cos * at[0] + side[1] * off, at[1]};
        }

        /** A flat bar out from the middle, bent wherever {@code line} is: how far out each place is, and how far forward. It's {@code wides} wide at each, half of it, and {@code thin} thick. */
        private void bar(Patch patch, float sin, float cos, float[] side, float[][] line, float[] wides, float off, float thin) {
            float all = line[line.length - 1][0] - line[0][0];
            float most = 0.0F;
            for (float wide : wides) {
                most = Math.max(most, wide);
            }
            for (int k = 1; k < line.length; k++) {
                float[] a = line[k - 1];
                float[] b = line[k];
                float[] along = unit(new float[] {sin * (b[0] - a[0]), cos * (b[0] - a[0]), b[1] - a[1]});
                float[] over = unit(cross(side, along));
                if (over[2] < 0.0F) {
                    over = new float[] {-over[0], -over[1], -over[2]};
                }
                float u0 = (a[0] - line[0][0]) / all * patch.width;
                float u1 = (b[0] - line[0][0]) / all * patch.width;
                float[][] on = {point(sin, cos, side, a, off - wides[k - 1]), point(sin, cos, side, b, off - wides[k]), point(sin, cos, side, b, off + wides[k]), point(sin, cos, side, a, off + wides[k - 1])};
                float mid = patch.height / 2.0F;
                float v0 = mid * wides[k - 1] / most;
                float v1 = mid * wides[k] / most;
                for (int s = -1; s <= 1; s += 2) {
                    face(0, patch, new float[] {over[0] * s, over[1] * s, over[2] * s}, corner(sum(on[0], over, thin * s), u0, mid - v0), corner(sum(on[1], over, thin * s), u1, mid - v1),
                            corner(sum(on[2], over, thin * s), u1, mid + v1), corner(sum(on[3], over, thin * s), u0, mid + v0));
                    int p = s < 0 ? 0 : 3;
                    int q = s < 0 ? 1 : 2;
                    float edge = s < 0 ? 0.5F : patch.height - 0.5F;
                    face(DETAIL, patch, new float[] {side[0] * s, side[1] * s, 0.0F}, corner(sum(on[p], over, -thin), u0, edge), corner(sum(on[q], over, -thin), u1, edge),
                            corner(sum(on[q], over, thin), u1, edge), corner(sum(on[p], over, thin), u0, edge));
                }
            }
        }

        /** What's in the middle. */
        private void hub() {
            float r = GripForm.hub(design);
            float z = -GripForm.dish(design);
            Stuff stuff = design.stuff(Choice.SPOKES_STUFF);
            DashColor color = design.color(Choice.SPOKES_COLOR);
            Patch metal = stuff("hub", stuff, color, 2.4F, 0.8F);
            Patch face = m.patch("face", GripPaint.FACE, GripPaint.FACE, (x, y) -> GripPaint.hubFace(design, x, y));
            Patch chrome = m.patch("chrome", 24, 6, (x, y) -> shade(0xC9CDD3, 0.86F + 0.24F * Math.abs((x % 12) / 6.0F - 1.0F)));
            float[] zero = {0, 0, 0};
            switch (design.get(Choice.HUB)) {
                case Choice.PAD -> {
                    // A cushion with its corners rounded off, covered in what the rim is, and the badge in the middle of it.
                    int which = design.zone(2) == Choice.BARE ? Choice.FIRST : design.zone(2);
                    Covering covering = design.covering(which);
                    DashColor skin = design.coverColor(which);
                    boolean sewn = design.stitch() != Choice.NO_STITCH;
                    int size = Math.round(r * 2.2F * FINE);
                    Patch pad = m.patch("pad", size, size, (x, y) -> {
                        float edge = square((x + 0.5F) / size * 2.0F - 1.0F, (y + 0.5F) / size * 2.0F - 1.0F);
                        return sewn && Math.abs(edge - 0.8F) < 0.028F && (x + y) % 4 < 3 ? shade(design.thread().rgb, 1.0F) : GripPaint.covering(covering == Covering.FUR ? Covering.LEATHER : covering, skin, x, y, edge > 0.9F ? 0.86F : 1.0F);
                    });
                    float[][] rings = {{z - 0.1F, 0.95F}, {z + 0.14F, 1.0F}, {z + 0.3F, 0.88F}};
                    int n = 20;
                    for (int i = 1; i < rings.length; i++) {
                        for (int k = 0; k < n; k++) {
                            float[] p = squared(k, n);
                            float[] q = squared(k + 1, n);
                            float a = rings[i - 1][1] * r;
                            float b = rings[i][1] * r;
                            face(0, pad, new float[] {p[0] + q[0], p[1] + q[1], i == 1 ? 0.0F : 1.4F}, padded(p, a, rings[i - 1][0], r, pad), padded(q, a, rings[i - 1][0], r, pad), padded(q, b, rings[i][0], r, pad),
                                    padded(p, b, rings[i][0], r, pad));
                        }
                    }
                    float[][] corners = new float[n][];
                    for (int k = 0; k < n; k++) {
                        corners[k] = padded(squared(k, n), rings[2][1] * r, rings[2][0], r, pad);
                    }
                    face(0, pad, AHEAD, corners);
                    turned(DETAIL, chrome, zero, AHEAD, 16, new float[][] {{z + 0.3F, r * 0.5F}, {z + 0.37F, r * 0.48F}, {z + 0.37F, r * 0.42F}});
                    disc(DETAIL, face, new float[] {0, 0, z + 0.365F}, AHEAD, RIGHT, UP, r * 0.43F, 16);
                }
                case Choice.CAP -> {
                    turned(0, metal, zero, AHEAD, 18, new float[][] {{z - 0.12F, r}, {z + 0.06F, r}, {z + 0.12F, r * 0.92F}, {z + 0.14F, 0.0F}});
                    Patch screw = m.patch("screw", 7, 7, (x, y) -> Math.hypot(x - 3, y - 3) > 3.4 ? shade(0x3A3D43, 1.0F) : shade(0xB9BDC4, Math.abs(x - y) <= 0 ? 0.4F : 1.0F));
                    for (int i = 0; i < 6; i++) {
                        double turn = Math.PI * (i + 0.5) / 3.0;
                        float sx = (float) Math.sin(turn) * r * 0.76F;
                        float sy = (float) Math.cos(turn) * r * 0.76F;
                        turned(DETAIL, screw, new float[] {sx, sy, z + 0.1F}, AHEAD, 8, new float[][] {{0.0F, r * 0.11F}, {0.09F, r * 0.11F}});
                        disc(DETAIL, screw, new float[] {sx, sy, z + 0.19F}, AHEAD, RIGHT, UP, r * 0.11F, 8);
                    }
                    turned(DETAIL, chrome, zero, AHEAD, 16, new float[][] {{z + 0.1F, r * 0.58F}, {z + 0.22F, r * 0.56F}, {z + 0.22F, r * 0.48F}});
                    disc(0, face, new float[] {0, 0, z + 0.215F}, AHEAD, RIGHT, UP, r * 0.5F, 16);
                }
                case Choice.RELEASE -> {
                    // A collar to pull back, and it's off.
                    Patch collar = m.patch("collar", 48, 10, (x, y) -> shade(x % 4 < 1 ? 0x17181B : 0xB3202A, y < 2 || y > 7 ? 0.8F : 1.0F));
                    turned(0, collar, zero, AHEAD, 12, new float[][] {{z - 0.72F, 0.5F * r / 0.86F}, {z - 0.7F, 0.62F * r / 0.86F}, {z - 0.34F, 0.62F * r / 0.86F}, {z - 0.3F, 0.48F * r / 0.86F}, {z - 0.08F, 0.48F * r / 0.86F}});
                    turned(0, metal, zero, AHEAD, 6, new float[][] {{z - 0.1F, r}, {z + 0.1F, r}, {z + 0.12F, 0.0F}});
                    turned(DETAIL, chrome, zero, AHEAD, 16, new float[][] {{z + 0.1F, r * 0.64F}, {z + 0.24F, r * 0.62F}, {z + 0.24F, r * 0.54F}});
                    disc(0, face, new float[] {0, 0, z + 0.23F}, AHEAD, RIGHT, UP, r * 0.56F, 16);
                }
                default -> {
                    turned(0, metal, zero, AHEAD, 18, new float[][] {{z - 0.14F, r * 0.96F}, {z + 0.04F, r}, {z + 0.12F, r * 0.9F}, {z + 0.14F, r * 0.7F}});
                    turned(0, chrome, zero, AHEAD, 18, new float[][] {{z + 0.1F, r * 0.82F}, {z + 0.26F, r * 0.78F}, {z + 0.26F, r * 0.68F}, {z + 0.2F, r * 0.66F}});
                    disc(0, face, new float[] {0, 0, z + 0.23F}, AHEAD, RIGHT, UP, r * 0.7F, 18);
                }
            }
        }

        /** How far out from the middle of a square with its corners rounded off that is: 1 at the edge. */
        private static float square(float x, float y) {
            return (float) Math.pow(Math.pow(Math.abs(x), 4.0) + Math.pow(Math.abs(y), 4.0), 0.25);
        }

        private static float[] squared(int k, int n) {
            double turn = 2.0 * Math.PI * k / n;
            float x = (float) Math.sin(turn);
            float y = (float) Math.cos(turn);
            float by = 1.0F / square(x, y);
            return new float[] {x * by, y * by * 0.86F};
        }

        private static float[] padded(float[] way, float out, float z, float r, Patch pad) {
            return new float[] {way[0] * out, way[1] * out, z, (0.5F + 0.5F * way[0] * out / r) * pad.width, (0.5F - 0.5F * way[1] / 0.86F * out / r) * pad.height};
        }

        private static final int[] CAPS = {0xE0402F, 0x2F7BE0, 0xF2B62B, 0x3DB65C};

        /** Buttons for thumbs, on a pod each side of the middle. */
        private void buttons() {
            if (!design.is(Choice.BUTTONS)) {
                return;
            }
            boolean two = design.get(Choice.BUTTONS) == 2;
            Patch pod = flat("pod", PLASTIC);
            for (int s = -1; s <= 1; s += 2) {
                float[] at = GripForm.button(design, s < 0 ? 0 : 1);
                box(0, pod, new float[] {at[0] - s * 0.12F, 0, at[2] - 0.13F}, new float[] {0.32F, 0, 0}, new float[] {0, two ? 0.42F : 0.24F, 0}, new float[] {0, 0, 0.09F});
            }
            for (int i = 0; i < 4; i++) {
                if (GripForm.hasButton(design, i)) {
                    float[] at = GripForm.button(design, i);
                    Patch cap = flat("cap" + i, CAPS[i]);
                    turned(DETAIL, cap, new float[] {at[0], at[1], at[2] - 0.05F}, AHEAD, 8, new float[][] {{0.0F, at[3]}, {0.09F, at[3] * 0.92F}, {0.11F, 0.0F}});
                }
            }
        }

        /** One to pull with your fingertips, behind the rim. */
        private void paddle(int s) {
            float z = -GripForm.PADDLE_BACK - GripForm.dish(design) * 0.4F;
            Stuff stuff = design.stuff(Choice.SPOKES_STUFF).sort == Stuff.Sort.CARBON ? Stuff.CARBON : Stuff.ALUMINUM;
            float r = GripForm.radius(design, 90.0F);
            float[][] shape = {{0.3F, -0.16F}, {0.3F, 0.16F}, {r * 0.62F, 0.34F}, {r * 0.8F, 0.98F}, {r * 0.97F, 0.86F}, {r * 1.02F, 0.1F}, {r * 0.92F, -0.62F}, {r * 0.74F, -0.6F}};
            float left = 0.3F;
            Patch patch = m.patch("paddle", (r * 1.02F - left) * FINE, 1.7F * FINE, (x, y) -> {
                int color = GripPaint.stuff(stuff, DashColor.BLACK, x, y, 1.0F);
                // (A plus on one, and a minus on the other: painted the one way, as it's the side that says.)
                return color;
            });
            for (int side = -1; side <= 1; side += 2) {
                // (It isn't all one hollowless piece: the arm and the blade are two that are.)
                for (int[] piece : new int[][] {{0, 1, 2, 7}, {2, 3, 4, 5, 6, 7}}) {
                    float[][] corners = new float[piece.length][];
                    for (int i = 0; i < piece.length; i++) {
                        float[] at = shape[piece[i]];
                        corners[i] = new float[] {at[0] * s, at[1], z + side * 0.05F, (at[0] - left) * FINE, (1.0F - at[1]) * FINE * 0.95F};
                    }
                    face(0, patch, new float[] {0, 0, side}, corners);
                }
            }
            for (int i = 0; i < shape.length; i++) {
                float[] a = shape[i];
                float[] b = shape[(i + 1) % shape.length];
                float[] way = {(b[1] - a[1]) * -s, b[0] - a[0], 0.0F};
                face(DETAIL, patch, way, new float[] {a[0] * s, a[1], z - 0.05F, 1, 1}, new float[] {b[0] * s, b[1], z - 0.05F, 4, 1}, new float[] {b[0] * s, b[1], z + 0.05F, 4, 3}, new float[] {a[0] * s, a[1], z + 0.05F, 1, 3});
            }
            Patch sign = flat("sign", s > 0 ? 0xD8322B : 0xE8E8E8);
            box(DETAIL, sign, new float[] {r * 0.88F * s, 0.62F, z + 0.055F}, new float[] {0.11F, 0, 0}, new float[] {0, 0.028F, 0}, new float[] {0, 0, 0.01F});
            if (s > 0) {
                box(DETAIL, sign, new float[] {r * 0.88F * s, 0.62F, z + 0.055F}, new float[] {0.028F, 0, 0}, new float[] {0, 0.11F, 0}, new float[] {0, 0, 0.01F});
            }
        }

        /** A ball on a post, for going round and round with one hand. */
        private void spinner() {
            float degrees = -Math.max(48.0F, GripForm.openTop(design) + 10.0F);
            float[] at = middle(degrees);
            float r = GripForm.tube(design);
            Patch post = m.patch("post", 12, 6, (x, y) -> shade(0xC9CDD3, 0.86F + 0.24F * Math.abs((x % 12) / 6.0F - 1.0F)));
            turned(DETAIL, post, new float[] {at[0], at[1], 0}, AHEAD, 8, new float[][] {{r * 0.6F, r + 0.09F}, {r + 0.1F, r + 0.06F}, {r + 0.12F, 0.13F}, {r + 0.34F, 0.13F}});
            Patch ball = stuff("spinner", design.stuff(), design.stuffColor(), 2.0F, 1.0F);
            float[][] rings = new float[7][];
            for (int i = 0; i < rings.length; i++) {
                double turn = Math.PI * (i / 6.0 - 0.5);
                rings[i] = new float[] {r + 0.62F + 0.32F * (float) Math.sin(turn), Math.max(0.01F, 0.42F * (float) Math.cos(turn))};
            }
            turned(0, ball, new float[] {at[0], at[1], 0}, AHEAD, 10, rings);
        }

        /** What it's all on, that doesn't turn with it. */
        private void column() {
            if (model.equals(BARE)) {
                return;
            }
            int was = bone;
            bone = TRIM;
            float z = -back();
            Patch plastic = m.patch("column", 30, 40, (x, y) -> shade(PLASTIC, 0.94F + 0.1F * ShapeMaker.hash(x, y, 6)));
            float[] zero = {0, 0, 0};
            if (model.equals(TOY)) {
                turned(0, plastic, zero, AHEAD, 10, new float[][] {{z - 0.4F, 0.5F}, {z, 0.5F}});
            } else {
                turned(0, plastic, zero, AHEAD, 10, new float[][] {{model.equals(TRUCK) ? -6.0F : -4.4F, 0.58F}, {z - 0.12F, 0.62F}, {z, 0.5F}, {z, 0.0F}});
                Patch stalk = flat("stalk", 0x17181B);
                for (int s = -1; s <= 1; s += 2) {
                    rod(DETAIL, stalk, new float[] {s * 0.4F, 0.05F, z - 0.55F}, new float[] {s * 2.0F, 0.3F, z - 0.4F}, 0.085F, 6);
                    rod(DETAIL, stalk, new float[] {s * 1.9F, 0.28F, z - 0.41F}, new float[] {s * 2.35F, 0.36F, z - 0.37F}, 0.13F, 6);
                }
            }
            bone = was;
        }

        // ---- a gear lever ----

        private void lever() {
            bone = TRIM;
            float h = GripForm.base(design);
            Stuff base = design.stuff(Choice.BASE_STUFF);
            DashColor color = design.color(Choice.BASE_COLOR);
            Patch wood = stuff("base", base, color, 5.6F, 2.8F);
            float w = design.get(Choice.BASE) == Choice.TOWER ? 1.2F : 1.35F;
            float back = design.get(Choice.BASE) == Choice.TOWER ? 1.9F : 3.0F;
            float front = design.get(Choice.BASE) == Choice.PLATE ? -1.7F : -2.6F;
            // Narrower at the top than at the floor, with its edges taken off.
            float[][] rings = {{-0.2F, 0.0F}, {h - 0.22F, 0.06F}, {h, 0.22F}};
            for (int i = 1; i < rings.length; i++) {
                float[] a = {-w + rings[i - 1][1], w - rings[i - 1][1], front + rings[i - 1][1], back - rings[i - 1][1], rings[i - 1][0]};
                float[] b = {-w + rings[i][1], w - rings[i][1], front + rings[i][1], back - rings[i][1], rings[i][0]};
                int[][] sides = {{0, 2, 1, 2, 0, -1}, {1, 2, 1, 3, 1, 0}, {1, 3, 0, 3, 0, 1}, {0, 3, 0, 2, -1, 0}};
                for (int[] side : sides) {
                    boolean along = side[4] != 0;
                    float u0 = ((along ? a[side[1]] : a[side[0]]) - (along ? front : -w)) * FINE;
                    float u1 = ((along ? a[side[3]] : a[side[2]]) - (along ? front : -w)) * FINE;
                    float v0 = (h - a[4]) * FINE;
                    float v1 = (h - b[4]) * FINE;
                    face(0, wood, new float[] {side[4], i == 1 ? 0.05F : 0.9F, side[5]}, new float[] {a[side[0]], a[4], a[side[1]], u0, v0}, new float[] {a[side[2]], a[4], a[side[3]], u1, v0},
                            new float[] {b[side[2]], b[4], b[side[3]], u1, v1}, new float[] {b[side[0]], b[4], b[side[1]], u0, v1});
                }
            }
            float in = 0.22F;
            Patch top = m.patch("top", (back - front) * FINE, w * 2.0F * FINE, (x, y) -> GripPaint.stuff(base, color, x, y + 40, 1.03F));
            face(0, top, UP, new float[] {-w + in, h, front + in, 2, 2}, new float[] {w - in, h, front + in, 2, top.height - 2}, new float[] {w - in, h, back - in, top.width - 2, top.height - 2},
                    new float[] {-w + in, h, back - in, top.width - 2, 2});
            foot(h);
            bone = MOVE;
            float[] at = GripForm.top(design);
            Patch rod = stuff("lever", design.stuff(Choice.LEVER_STUFF), DashColor.SILVER, 1.0F, 4.0F);
            float[] foot = {0, h - 0.3F, 0};
            float[] bend = {0, h + (at[0] - h) * 0.5F, at[1] * 0.28F};
            float[] end = {0, at[0], at[1]};
            float lean = at[2] * Mth.DEG_TO_RAD;
            float[] up = {0, (float) Math.cos(lean), (float) Math.sin(lean)};
            rod(0, rod, foot, bend, 0.19F, 8);
            rod(0, rod, bend, end, 0.17F, 8);
            knob(end, up);
        }

        /** What's round the lever where it comes up. */
        private void foot(float h) {
            DashColor color = design.color(Choice.BOOT_COLOR);
            Patch chrome = m.patch("trim", 24, 8, (x, y) -> shade(0xC4C8CF, 0.86F + 0.2F * Math.abs((x % 12) / 6.0F - 1.0F)));
            float[] zero = {0, 0, 0};
            switch (design.get(Choice.BOOT)) {
                case Choice.GATE -> {
                    // A polished plate with slots cut in it.
                    Patch gate = m.patch("gate", 40, 40, (x, y) -> {
                        int u = x - 20;
                        int v = y - 20;
                        boolean slot = Math.abs(v) <= 1 && Math.abs(u) <= 11 || (Math.abs(u) <= 1 || Math.abs(Math.abs(u) - 10) <= 1) && Math.abs(v) <= 13;
                        boolean screw = Math.hypot(Math.abs(u) - 16, Math.abs(v) - 16) < 1.8;
                        return slot ? 0xFF08090A : shade(screw ? 0x5B6068 : 0xCDD1D7, 0.9F + 0.1F * ShapeMaker.hash(x / 6, y, 9));
                    });
                    box(0, gate, -1.05F, h, -1.05F, 1.05F, h + 0.12F, 1.05F);
                }
                case Choice.BELLOWS -> {
                    Patch rubber = m.patch("bellows", 40, 36, (x, y) -> shade(color.rgb, (y % 9 < 3 ? 0.7F : 1.0F) * (0.92F + 0.08F * ShapeMaker.hash(x, y, 12))));
                    turned(0, rubber, zero, UP, 12, new float[][] {{h, 1.02F}, {h + 0.22F, 1.05F}, {h + 0.36F, 0.78F}, {h + 0.56F, 0.84F}, {h + 0.7F, 0.58F}, {h + 0.9F, 0.64F}, {h + 1.04F, 0.4F}, {h + 1.24F, 0.44F}, {h + 1.4F, 0.2F}});
                }
                case Choice.OPEN -> turned(0, chrome, zero, UP, 14, new float[][] {{h, 0.8F}, {h + 0.1F, 0.78F}, {h + 0.12F, 0.52F}, {h + 0.3F, 0.46F}, {h + 0.44F, 0.24F}, {h + 0.46F, 0.0F}});
                default -> {
                    box(0, chrome, -1.1F, h, -1.1F, 1.1F, h + 0.14F, 1.1F);
                    // Gathered in, in folds.
                    Patch hide = m.patch("boot", 34, 34, (x, y) -> {
                        int fold = Math.abs(x - 17);
                        int sewn = design.stitch() == Choice.NO_STITCH || design.sewn() <= 0.0F ? 0 : GripPaint.stitch(Choice.STRAIGHT, design.thread().rgb, y, fold - 13);
                        return sewn != 0 && fold - 13 != 0 ? sewn : GripPaint.covering(Covering.LEATHER, color, x, y, (y % 11 < 2 ? 0.7F : 1.0F) * (1.0F - fold * 0.006F));
                    });
                    float[][] rings = {{h + 0.12F, 1.0F}, {h + 0.55F, 0.92F}, {h + 0.62F, 0.72F}, {h + 1.1F, 0.66F}, {h + 1.17F, 0.46F}, {h + 1.7F, 0.38F}, {h + 1.95F, 0.2F}};
                    for (int i = 1; i < rings.length; i++) {
                        float a = rings[i - 1][1];
                        float b = rings[i][1];
                        float y0 = rings[i - 1][0];
                        float y1 = rings[i][0];
                        float v0 = (1.0F - (y0 - h) / 1.95F) * 34;
                        float v1 = (1.0F - (y1 - h) / 1.95F) * 34;
                        for (int k = 0; k < 4; k++) {
                            float sin = k % 2 == 0 ? 0 : 2 - k;
                            float cos = k % 2 == 0 ? 1 - k : 0;
                            face(0, hide, new float[] {sin, (a - b) * 0.8F, cos}, new float[] {sin * a - cos * a, y0, cos * a + sin * a, 17 - 17 * a, v0}, new float[] {sin * a + cos * a, y0, cos * a - sin * a, 17 + 17 * a, v0},
                                    new float[] {sin * b + cos * b, y1, cos * b - sin * b, 17 + 17 * b, v1}, new float[] {sin * b - cos * b, y1, cos * b + sin * b, 17 - 17 * b, v1});
                        }
                    }
                }
            }
        }

        /** How far out a knob's side is {@code turn} degrees round it, as a share of how far it'd be if it were round. */
        private static float[][] section(int section) {
            return switch (section) {
                case Choice.SQUARE -> polygon(4, 0.24F, 1.1F);
                case Choice.HEXAGON -> polygon(6, 0.0F, 1.08F);
                case Choice.OCTAGON -> polygon(8, 0.0F, 1.05F);
                case Choice.TRIANGLE -> polygon(3, 0.22F, 1.22F);
                case Choice.FLUTED -> {
                    float[][] out = new float[24][];
                    for (int i = 0; i < out.length; i++) {
                        out[i] = new float[] {i * 15.0F, i % 3 == 0 ? 0.84F : 1.02F};
                    }
                    yield out;
                }
                default -> polygon(14, 0.0F, 1.0F);
            };
        }

        /** The corners of one with {@code n} sides, with {@code cut} of each taken off its corners. */
        private static float[][] polygon(int n, float cut, float out) {
            float each = 360.0F / n;
            if (cut <= 0.0F) {
                float[][] all = new float[n][];
                for (int i = 0; i < n; i++) {
                    all[i] = new float[] {(i + 0.5F) * each, out};
                }
                return all;
            }
            float[][] all = new float[n * 2][];
            float half = each / 2.0F;
            float flat = out * (float) Math.cos(half * Mth.DEG_TO_RAD);
            for (int i = 0; i < n; i++) {
                float off = half * (1.0F - cut);
                float r = flat / (float) Math.cos(off * Mth.DEG_TO_RAD);
                all[i * 2] = new float[] {i * each - off, r};
                all[i * 2 + 1] = new float[] {i * each + off, r};
            }
            return all;
        }

        /** The knob, with its foot at {@code foot} on a lever that comes up along {@code up}. */
        private void knob(float[] foot, float[] up) {
            float tall = GripForm.tall(design);
            boolean across = design.is(Choice.ACROSS);
            Patch metal = stuff("collar", design.stuff(Choice.COLLAR), DashColor.SILVER, 2.0F, 0.4F);
            float neck = 0.26F;
            float[] from;
            float[] line;
            if (across) {
                // It sits on the end of the lever, and lies from side to side.
                float r = GripForm.round(design, 0.0F);
                turned(0, metal, foot, up, 10, new float[][] {{-0.16F, 0.24F}, {-0.1F, 0.32F}, {0.24F, 0.32F}, {0.3F, 0.26F}});
                from = sum(foot, up, 0.2F + r * 0.8F);
                line = RIGHT;
            } else {
                float r = Math.min(0.62F, Math.max(neck, GripForm.round(design, 0.0F) * 0.72F));
                turned(0, metal, foot, up, 12, new float[][] {{-0.34F, 0.22F}, {-0.28F, r}, {-0.06F, r}, {0.0F, r * 0.92F}, {0.02F, 0.1F}});
                from = foot;
                line = up;
            }
            float[] a = across ? up : RIGHT;
            float[] b = unit(cross(line, a));
            float[][] section = section(design.get(Choice.SECTION));
            int steps = design.get(Choice.TWIST) > 0 ? 21 : 14;
            float twist = design.get(Choice.TWIST) * (section.length > 8 ? 24.0F : 32.0F);
            float most = 0.0F;
            for (int i = 0; i <= steps; i++) {
                most = Math.max(most, GripForm.round(design, (float) i / steps));
            }
            float round = 2.0F * Mth.PI * most * FINE * 0.94F;
            Patch patch = m.patch("knob", round, tall * FINE, (x, y) -> knobAt(x, y, Math.round(round), tall));
            for (int s = across ? -1 : 1; s <= 1; s += 2) {
                float[][] before = null;
                for (int i = 0; i <= steps; i++) {
                    float t = (float) i / steps;
                    float[][] ring = new float[section.length][];
                    float r = GripForm.round(design, t);
                    int zone = design.zone(GripForm.knobZone(t));
                    r += zone == Choice.BARE ? 0.0F : design.covering(zone).thick;
                    for (int k = 0; k < section.length; k++) {
                        double turn = (section[k][0] + twist * t * s) * Mth.DEG_TO_RAD;
                        float far = r * section[k][1];
                        ring[k] = sum(sum(sum(from, line, tall * t * s), a, far * (float) Math.sin(turn)), b, far * (float) Math.cos(turn));
                    }
                    if (before != null) {
                        float[] middle = sum(from, line, tall * (t - 0.5F / steps) * s);
                        float slope = GripForm.round(design, t) - GripForm.round(design, (i - 1.0F) / steps);
                        for (int k = 0; k < section.length; k++) {
                            int next = (k + 1) % section.length;
                            float u0 = section[k][0] / 360.0F * patch.width;
                            float u1 = section[next][0] / 360.0F * patch.width;
                            u1 = u1 < u0 ? u1 + patch.width : u1;
                            float v0 = (1.0F - (i - 1.0F) / steps) * patch.height;
                            float v1 = (1.0F - t) * patch.height;
                            float[] way = unit(new float[] {(before[k][0] + ring[next][0]) / 2 - middle[0], (before[k][1] + ring[next][1]) / 2 - middle[1], (before[k][2] + ring[next][2]) / 2 - middle[2]});
                            way = sum(way, line, -slope * s);
                            spread(patch, way, before[k], ring[k], ring[next], before[next], u0, u1, v0, v1);
                        }
                    }
                    before = ring;
                }
                float r = GripForm.round(design, 1.0F);
                float[] end = sum(from, line, tall * s);
                float[] out = {line[0] * s, line[1] * s, line[2] * s};
                // (Its corners go up to the very end, so what's on top is let into that.)
                float[][] corners = new float[section.length][];
                for (int k = 0; k < section.length; k++) {
                    corners[k] = corner(before[k], section[k][0] / 360.0F * (patch.width - 1), 0.5F);
                }
                face(0, patch, out, corners);
                Patch face = m.patch("top_face", GripPaint.FACE, GripPaint.FACE, (x, y) -> GripPaint.knobFace(design, x, y));
                float flat = Math.max(0.1F, r * 0.93F * least(section));
                if (design.get(Choice.KNOB_FACE) != Choice.PLAIN) {
                    // It's read by whoever's sitting behind it.
                    float[] right = across ? new float[] {0, 0, -s} : RIGHT;
                    float[] over = across ? up : new float[] {0, up[2], -up[1]};
                    turned(DETAIL, metal, end, out, 16, new float[][] {{-0.02F, flat * 1.02F}, {0.045F, flat}, {0.045F, flat * 0.9F}});
                    disc(0, face, sum(end, out, 0.04F), out, right, over, flat * 0.93F, 16);
                }
            }
        }

        private static float least(float[][] section) {
            float least = 9.0F;
            for (int k = 0; k < section.length; k++) {
                float[] a = section[k];
                float[] b = section[(k + 1) % section.length];
                least = Math.min(least, Math.min(a[1], a[1] * (float) Math.cos(Math.abs(Mth.wrapDegrees(b[0] - a[0])) / 2.0F * Mth.DEG_TO_RAD)));
            }
            return least;
        }

        /** A face of a knob, cut in two if it goes over where its picture starts again. */
        private void spread(Patch patch, float[] way, float[] a, float[] b, float[] c, float[] d, float u0, float u1, float v0, float v1) {
            if (u0 < 0.0F) {
                u0 += patch.width;
                u1 += patch.width;
            }
            if (u1 <= patch.width + 0.01F) {
                face(0, patch, way, corner(a, u0, v0), corner(b, u0, v1), corner(c, u1, v1), corner(d, u1, v0));
                return;
            }
            float t = (patch.width - u0) / (u1 - u0);
            float[] low = {Mth.lerp(t, a[0], d[0]), Mth.lerp(t, a[1], d[1]), Mth.lerp(t, a[2], d[2])};
            float[] high = {Mth.lerp(t, b[0], c[0]), Mth.lerp(t, b[1], c[1]), Mth.lerp(t, b[2], c[2])};
            if (t > 0.01F) {
                face(0, patch, way, corner(a, u0, v0), corner(b, u0, v1), corner(high, patch.width, v1), corner(low, patch.width, v0));
            }
            face(0, patch, way, corner(low, 0, v0), corner(high, 0, v1), corner(c, u1 - patch.width, v1), corner(d, u1 - patch.width, v0));
        }

        /** What color a knob is at a texel of its picture: round it, and down from its top. */
        private int knobAt(int x, int y, int wide, float tall) {
            float up = 1.0F - (y + 0.5F) / (tall * FINE);
            int zone = GripForm.knobZone(up);
            int which = design.zone(zone);
            if (which == Choice.BARE) {
                return GripPaint.stuff(design.stuff(), design.stuffColor(), y, x, 1.0F); // (the grain runs up it)
            }
            float light = 1.0F;
            for (int end = 0; end < 2; end++) {
                int other = zone + (end == 0 ? -1 : 1);
                if (other >= 0 && other < Choice.KNOB_ZONES && design.zone(other) != which) {
                    float off = Math.abs(up - (zone + end) / (float) Choice.KNOB_ZONES) * tall * FINE;
                    if (off < 1.0F) {
                        return shade(design.coverColor(which).rgb, 0.45F);
                    }
                    if (off >= 2.0F && off < 3.0F && design.stitch() != Choice.NO_STITCH && design.covering(which).isSewn()) {
                        return x % 3 == 0 ? shade(design.coverColor(which).rgb, 0.6F) : shade(design.thread().rgb, 1.0F);
                    }
                }
            }
            if (design.covering(which).isSewn()) {
                // Up two sides of it, where whoever's driving sees one.
                for (float at : new float[] {0.08F, 0.58F}) {
                    int sewn = GripPaint.stitch(design.stitch(), design.thread().rgb, y, x - Math.round(wide * at));
                    if (sewn != 0) {
                        return sewn;
                    }
                }
            }
            return GripPaint.covering(design.covering(which), design.coverColor(which), y, x, light);
        }
    }
}
