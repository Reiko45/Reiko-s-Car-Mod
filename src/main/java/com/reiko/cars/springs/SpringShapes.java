package com.reiko.cars.springs;

import static com.reiko.cars.wheels.WheelMaker.BODY;
import static com.reiko.cars.wheels.WheelMaker.DETAIL;
import static com.reiko.cars.wheels.WheelMaker.TRIM;
import static com.reiko.cars.wheels.WheelMaker.hash;
import static com.reiko.cars.wheels.WheelMaker.shade;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.BikeShocks;
import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.wheels.WheelMaker;
import com.reiko.cars.wheels.WheelMaker.Patch;
import java.util.LinkedHashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What springs, shocks and forks of people's own look like. A car's stand in pairs about the middle of its axle, for each size of axle there is, where the ready-made ones do
 * (tools/models/custom_setup.py); a motorcycle's fork stands on its front axle, for each frame there is (tools/models/bike_frames.py); and what holds the back of one up stands
 * by itself, to be put where it goes (see {@link BikeShocks}).
 */
public final class SpringShapes {
    /** What a face of something for a motorcycle goes with, as its tag: its wheel, or the rest of it. (With neither, it's stretched between them.) */
    public static final int LOW = 1;
    public static final int HIGH = 2;
    /** One by itself and as long as it is with nothing on it, to look at: what a {@link com.reiko.cars.custom.CustomPart}'s picture is of; and one that's wound so far, 0 to {@link #WHOLE}, as {@code wound7}. */
    public static final String SHOWN = "shown";
    public static final String WOUND = "wound";
    public static final int WHOLE = 48;
    /** Millimeters to one of the model's pixels, for how long one by itself is. */
    private static final float REAL = 56.0F;

    /** By the name of a size of axle: how far out its wheels are, how high the top of a shock is over it, and how far out that. (See {@code top} in custom_mech.py.) */
    private static final Map<String, float[]> AXLES = Map.of("n", new float[] {9.9F, 4.8F, 5.9F}, "m", new float[] {11.3F, 5.6F, 6.9F}, "s", new float[] {11.4F, 4.8F, 6.9F}, "l", new float[] {12.6F, 6.6F, 8.0F},
            "c", new float[] {10.2F, 4.6F, 6.1F}, "k", new float[] {13.4F, 5.2F, 6.9F}, "x", new float[] {20.4F, 13.0F, 8.8F}, "h", new float[] {14.2F, 6.0F, 8.8F}, "b", new float[] {15.0F, 5.4F, 9.6F});
    private static final float FOOT = -1.0F;
    private static final int KEPT = 200;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    /** What paint goes over. */
    private static final int PRIMED = 0xECECEE;
    /** Texels to each of the model's pixels. */
    private static final float FINE = 8.0F;

    private SpringShapes() {
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of, for the size called {@code model}. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                SpringDesign design = SpringDesign.of(shape.substring(shape.indexOf('#') + 1));
                mesh = new Maker(design == null ? SpringDesign.plain(What.SPRINGS) : design, model).make().make(shape, model);
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    /** One that's being made. */
    private static final class Maker {
        private final SpringDesign design;
        private final String model;
        private final boolean shown;
        private final WheelMaker m = new WheelMaker();

        private Maker(SpringDesign design, String model) {
            this.design = design;
            this.model = model;
            this.shown = model.equals(SHOWN) || model.startsWith(WOUND);
        }

        private WheelMaker make() {
            switch (design.what) {
                case SPRINGS -> {
                    if (shown) {
                        float high = tall();
                        coil(new float[] {0.0F, 0.0F, 0.0F}, new float[] {0.0F, high, 0.0F}, 1.0F);
                    } else {
                        for (int side = -1; side <= 1; side += 2) {
                            float[] foot = leg(side, FOOT + 1.0F, 0.0F);
                            float[] top = leg(side, axle()[1] - 0.3F, 0.0F);
                            coil(foot, top, 1.0F);
                            seat(foot, -0.1F);
                            seat(top, 0.1F);
                        }
                    }
                }
                case SHOCKS -> {
                    if (shown) {
                        shock(new float[] {0.0F, 0.0F, 0.0F}, new float[] {0.0F, 4.6F + 0.45F * design.get(Pick.STROKE), 0.0F}, 1.0F);
                    } else {
                        for (int side = -1; side <= 1; side += 2) {
                            shock(leg(side, FOOT, 0.0F), leg(side, axle()[1], 0.0F), side);
                        }
                    }
                }
                case FORK -> fork();
                case COILOVER -> coilover(model.equals("mono") ? 1.28F : 1.0F);
            }
            return m;
        }

        // ---- a way to make round things ----

        /** A face that's to be seen from the way {@code out} points: its corners from the picture's top left, one way round or the other. */
        private void quad(int bone, int flags, Patch patch, float[] a, float[] b, float[] c, float[] d, float[] out, float u0, float v0, float u1, float v1) {
            float[] way = cross(new float[] {c[0] - a[0], c[1] - a[1], c[2] - a[2]}, new float[] {d[0] - b[0], d[1] - b[1], d[2] - b[2]});
            // (Clockwise from outside, the two diagonals turn the way a screw goes in.)
            if (way[0] * out[0] + way[1] * out[1] + way[2] * out[2] < 0.0F) {
                m.face(bone, flags, patch, a, b, c, d, u0, v0, u1, v1);
            } else {
                m.face(bone, flags, patch, b, a, d, c, u0, v0, u1, v1);
            }
        }

        /** A tube from {@code a} up to {@code b}, in {@code n} flats, with {@code side} round it (all the way, if it's {@code around}, or again on each flat) and {@code cap} on its ends, if there's any. */
        private void tube(int bone, int flags, Patch side, boolean around, @Nullable Patch cap, float[] a, float[] b, float ra, float rb, int n) {
            float[] up = unit(new float[] {b[0] - a[0], b[1] - a[1], b[2] - a[2]});
            float[] right = Math.abs(up[0]) > 0.9F ? new float[] {0.0F, 1.0F, 0.0F} : new float[] {1.0F, 0.0F, 0.0F};
            right = unit(less(right, up));
            float[] back = cross(right, up);
            for (int i = 0; i < n; i++) {
                double from = 2.0 * Math.PI * (i + 0.5) / n;
                double to = 2.0 * Math.PI * (i + 1.5) / n;
                double mid = (from + to) / 2.0;
                float u0 = around ? (float) side.width * i / n : 0.0F;
                float u1 = around ? (float) side.width * (i + 1) / n : side.width;
                float[] out = round(new float[3], right, back, 1.0F, mid);
                quad(bone, flags, side, round(b, right, back, rb, from), round(b, right, back, rb, to), round(a, right, back, ra, to), round(a, right, back, ra, from), out, u0, 0.0F, u1, side.height);
            }
            if (cap != null) {
                cap(bone, flags, cap, a, right, back, ra, n, new float[] {-up[0], -up[1], -up[2]});
                cap(bone, flags, cap, b, right, back, rb, n, up);
            }
        }

        /** A flat end, in slices of two corners each. */
        private void cap(int bone, int flags, Patch patch, float[] at, float[] right, float[] back, float r, int n, float[] out) {
            if (r <= 0.02F) {
                return;
            }
            for (int i = 0; i < n; i += 2) {
                float[][] p = new float[3][];
                for (int k = 0; k < 3; k++) {
                    p[k] = round(at, right, back, r, 2.0 * Math.PI * (i + k + 0.5) / n);
                }
                quad(bone, flags | DETAIL, patch, p[0], p[1], p[2], at, out, 0.0F, 0.0F, patch.width, patch.height);
            }
        }

        private static float[] round(float[] at, float[] right, float[] back, float r, double turn) {
            float c = r * (float) Math.cos(turn);
            float s = r * (float) Math.sin(turn);
            return new float[] {at[0] + right[0] * c + back[0] * s, at[1] + right[1] * c + back[1] * s, at[2] + right[2] * c + back[2] * s};
        }

        private static float[] cross(float[] a, float[] b) {
            return new float[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
        }

        private static float[] unit(float[] a) {
            float size = Math.max(1.0E-5F, (float) Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]));
            return new float[] {a[0] / size, a[1] / size, a[2] / size};
        }

        /** {@code a} without as much of it as goes along {@code up}. */
        private static float[] less(float[] a, float[] up) {
            float along = a[0] * up[0] + a[1] * up[1] + a[2] * up[2];
            return new float[] {a[0] - up[0] * along, a[1] - up[1] * along, a[2] - up[2] * along};
        }

        private static float[] on(float[] a, float[] b, float t) {
            return new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
        }

        private static float[] moved(float[] at, float x, float y, float z) {
            return new float[] {at[0] + x, at[1] + y, at[2] + z};
        }

        // ---- what things are made of ----

        /** Something round, lit from one side: brightest a third of the way round, dark behind. */
        private static float lit(int x, int width) {
            return 0.84F + 0.2F * (float) Math.max(0.0, Math.sin(Math.PI * (x + 0.5) / width * 1.0));
        }

        private Patch plain(String name, int rgb, float wide, float tall, float light) {
            return m.patch(name, Math.max(2.0F, wide * FINE), Math.max(2.0F, tall * FINE), (x, y) -> shade(rgb, light * (0.94F + 0.09F * hash(x, y, name.hashCode()))));
        }

        private int metal() {
            return switch (design.get(Pick.FINISH)) {
                case Pick.CHROME -> 0xE4E8EF;
                case Pick.BLACK -> 0x2C2E33;
                case Pick.GOLD -> 0xE0B04A;
                default -> 0xB4B8C0;
            };
        }

        /** The metal of whatever slides or shows, with a streak of light down it. */
        private Patch rod(String name, int rgb, float tall) {
            boolean bright = design.get(Pick.FINISH) == Pick.CHROME || rgb == 0xDDE1E8;
            return m.patch(name, 8, Math.max(4.0F, tall * FINE), (x, y) -> shade(rgb, (bright ? x == 2 ? 1.12F : x > 5 ? 0.72F : 0.96F : lit(x, 8)) * (0.97F + 0.05F * hash(0, y, 7))));
        }

        /** Painted metal, whichever color that's painted. */
        private Patch painted(String name, float tall) {
            int high = Math.max(4, Math.round(tall * FINE));
            return m.patch(name, 8, high, (x, y) -> shade(PRIMED, (y == 0 || y == high - 1 ? 0.82F : 0.98F) * (0.97F + 0.04F * hash(x, y, 11))));
        }

        private Patch rubber(String name, float tall) {
            return m.patch(name, 6, Math.max(2.0F, tall * FINE), (x, y) -> shade(0x2A2B2E, 0.9F + 0.2F * hash(x, y, 13)));
        }

        // ---- springs ----

        private float[] axle() {
            return AXLES.getOrDefault(model, AXLES.get("m"));
        }

        /** Where the middle of a shock is, {@code y} over the axle, on side {@code q}. */
        private float[] leg(int q, float y, float z) {
            float[] axle = axle();
            float x = axle[0] - 3.2F;
            return new float[] {q * (x + (axle[2] - x) * (y - FOOT) / (axle[1] - FOOT)), y, z};
        }

        private float tall() {
            return design.coil().free / REAL;
        }

        private void seat(float[] at, float up) {
            tube(TRIM, 0, plain("seat", 0x303238, 0.5F, 0.3F, 0.9F), false, plain("seattop", 0x303238, 0.8F, 0.8F, 1.0F), moved(at, 0.0F, up - 0.14F, 0.0F), moved(at, 0.0F, up + 0.14F, 0.0F), wide(0.0F) + 0.2F, wide(0.0F) + 0.2F, 8);
        }

        /** How far out the middle of the wire is, {@code t} of the way up. */
        private float wide(float t) {
            float r = SpringSums.width(design.get(Pick.WIDTH)) / 110.0F;
            return r * switch (design.get(Pick.FORM)) {
                case Pick.BARREL -> 0.72F + 0.32F * (float) Math.sin(Math.PI * t);
                case Pick.WAISTED -> 1.0F - 0.28F * (float) Math.sin(Math.PI * t);
                case Pick.CONE -> 1.12F - 0.5F * t;
                default -> 1.0F;
            };
        }

        /** A coil that stands between {@code foot} and {@code top}, in the part's paint. */
        private void coil(float[] foot, float[] top, float much) {
            float turns = design.what == What.SPRINGS ? SpringSums.turns(design.get(Pick.TURNS)) + 1.8F : 7.5F;
            int all = Math.round(turns * (shown ? 16 : 8));
            int done = model.startsWith(WOUND) ? Math.max(1, Math.round((float) all * Math.min(WHOLE, Integer.parseInt(model.substring(WOUND.length()))) / WHOLE)) : all;
            float thick = design.what == What.SPRINGS ? SpringSums.wire(design.get(Pick.WIRE)) / 110.0F * 0.9F : 0.13F + 0.0035F * design.get(Pick.RATE);
            helix(foot, top, turns, all, done, thick * much, design.get(Pick.WOUND), t -> design.what == What.SPRINGS ? wide(t) : much * 0.74F, shown ? 8 : 4);
        }

        private interface Wide {
            float at(float t);
        }

        private void helix(float[] foot, float[] top, float turns, int all, int done, float thick, int wound, Wide wide, int n) {
            float[] up = unit(new float[] {top[0] - foot[0], top[1] - foot[1], top[2] - foot[2]});
            float[] right = unit(less(new float[] {1.0F, 0.0F, 0.0F}, up));
            float[] back = cross(right, up);
            // (The brightest side of the wire's the top of it, wherever it goes.)
            int round = 12;
            Patch wire = m.patch("wire", 6, round * 2, (x, y) -> shade(PRIMED, 0.8F + 0.24F * (float) Math.sin(Math.PI * (y % round + 0.5) / round) - (y >= round ? 0.1F : 0.0F) + 0.03F * hash(x, y, 3)));
            float[][] before = null;
            float[] was = null;
            for (int i = 0; i <= done; i++) {
                float s = (float) i / all;
                double turn = 2.0 * Math.PI * turns * s;
                float t = SpringSums.climbs(s, turns, wound);
                float r = wide.at(t);
                float[] at = round(on(foot, top, t), right, back, r, turn);
                float[] out = unit(round(new float[3], right, back, 1.0F, turn));
                float[][] ring = new float[n][];
                for (int k = 0; k < n; k++) {
                    double a = 2.0 * Math.PI * (k + 0.5) / n;
                    float c = thick * (float) Math.cos(a);
                    float h = thick * (float) Math.sin(a);
                    ring[k] = new float[] {at[0] + out[0] * c + up[0] * h, at[1] + out[1] * c + up[1] * h, at[2] + out[2] * c + up[2] * h};
                }
                if (before != null) {
                    float[] middle = on(was, at, 0.5F);
                    for (int k = 0; k < n; k++) {
                        int l = (k + 1) % n;
                        float[] face = on(on(before[k], ring[l], 0.5F), on(before[l], ring[k], 0.5F), 0.5F);
                        double a = 2.0 * Math.PI * (k + 1.0) / n;
                        float light = (float) Math.sin(a);
                        float v = (1.0F - light) / 2.0F * (wire.height - 2.0F);
                        boolean inside = Math.cos(a) < -0.5;
                        quad(BODY, inside ? DETAIL : 0, wire, before[k], ring[k], ring[l], before[l], new float[] {face[0] - middle[0], face[1] - middle[1], face[2] - middle[2]}, 0.0F, v, wire.width, Math.min(wire.height, v + 2.0F));
                    }
                } else {
                    end(ring, at, new float[] {-back[0], -back[1], -back[2]});
                }
                before = ring;
                was = at;
            }
            float[] ahead = round(new float[3], right, back, 1.0F, 2.0 * Math.PI * turns * done / all + Math.PI / 2.0);
            end(before, was, ahead);
        }

        /** Where it's been cut off. */
        private void end(float[][] ring, float[] at, float[] out) {
            Patch cut = plain("cut", design.what == What.SPRINGS ? design.steel().rgb : 0x8B8F98, 0.3F, 0.3F, 1.0F);
            for (int k = 0; k < ring.length; k += 2) {
                quad(TRIM, DETAIL, cut, ring[k], ring[k + 1], ring[(k + 2) % ring.length], at, out, 0.0F, 0.0F, cut.width, cut.height);
            }
        }

        // ---- shocks ----

        /** One shock from its foot to its top: a tube, with its rod out of the top of that. {@code side} is which way's out. */
        private void shock(float[] foot, float[] top, float side) {
            int make = design.get(Pick.MAKE);
            float r = 0.46F * (float) Math.pow(DamperSums.bore(design.get(Pick.BODY)) / 36.0F, 0.75);
            float share = make == Pick.TWIN_TUBE ? 0.58F : make == Pick.BYPASS ? 0.7F : 0.64F;
            float[] mid = on(foot, top, share);
            float long_ = top[1] - foot[1];
            int n = shown ? 14 : 8;
            tube(BODY, 0, painted("tube", long_ * share), false, null, on(foot, top, 0.05F), mid, r, r, n);
            tube(TRIM, 0, rod("rod", 0xDDE1E8, long_ * (1.0F - share)), true, null, mid, top, r * 0.42F, r * 0.42F, shown ? 8 : 6);
            tube(TRIM, 0, rod("collar", metal(), 0.35F), true, plain("collartop", metal(), 0.6F, 0.6F, 0.9F), on(foot, top, share - 0.02F), on(foot, top, share + 0.035F), r + 0.1F, r + 0.1F, n);
            eye(foot, r);
            eye(top, r * 0.9F);
            cover(foot, top, share, r, n);
            if (make == Pick.BOTTLE) {
                bottle(foot, top, r, side);
            } else if (make == Pick.BYPASS) {
                for (int i = 0; i < 3; i++) {
                    float z = i == 0 ? r + 0.2F : i == 1 ? -r - 0.2F : (r + 0.12F) * 0.7F;
                    float x = i == 2 ? side * (r + 0.12F) * 0.75F : 0.0F;
                    float[] a = moved(on(foot, top, 0.14F + 0.06F * i), x, 0.0F, z);
                    float[] b = moved(on(foot, top, i == 1 ? 0.5F : 0.6F), x, 0.0F, z);
                    tube(TRIM, 0, rod("pipe", metal(), long_ * 0.45F), true, null, a, b, 0.17F, 0.17F, 6);
                    tube(TRIM, DETAIL, plain("screw", 0xC8443A, 0.3F, 0.3F, 1.0F), false, plain("screwtop", 0xC8443A, 0.3F, 0.3F, 1.1F), moved(b, 0.0F, -0.1F, 0.0F), moved(b, 0.0F, 0.3F, 0.0F), 0.24F, 0.24F, 6);
                }
            }
            knobs(on(foot, top, 0.1F), r);
        }

        /** The rubber bush at an end of one, with a bolt through it. */
        private void eye(float[] at, float r) {
            tube(TRIM, 0, rubber("eye", 0.5F), false, plain("eyeend", 0x3A3C41, 0.5F, 0.5F, 1.0F), moved(at, 0.0F, 0.0F, -0.45F), moved(at, 0.0F, 0.0F, 0.45F), Math.max(0.36F, r * 0.8F), Math.max(0.36F, r * 0.8F), 8);
            tube(TRIM, DETAIL, plain("bolt", 0xB4B8C0, 0.2F, 0.2F, 0.9F), false, plain("boltend", 0xC8CCD3, 0.3F, 0.3F, 1.05F), moved(at, 0.0F, 0.0F, -0.6F), moved(at, 0.0F, 0.0F, 0.6F), 0.17F, 0.17F, 6);
        }

        /** What there is to click round, at the foot of it: one, or one over the other. */
        private void knobs(float[] at, float r) {
            for (int i = 0; i < design.get(Pick.KNOBS); i++) {
                int rgb = i == 0 ? 0xD8322C : 0x2F72EA;
                Patch side = m.patch("knob" + i, 6, 4, (x, y) -> shade(rgb, x % 2 == 0 ? 1.05F : 0.62F));
                float y = 0.55F * i + 0.1F;
                tube(TRIM, 0, side, false, plain("knobtop" + i, rgb, 0.4F, 0.4F, 1.1F), moved(at, 0.0F, y, r * 0.8F), moved(at, 0.0F, y, r + 0.42F), 0.22F, 0.22F, 8);
            }
        }

        private void cover(float[] foot, float[] top, float share, float r, int n) {
            int rgb = design.color(Pick.COVER_COLOR).rgb;
            switch (design.get(Pick.COVER)) {
                case Pick.BOOTS -> bellows(on(foot, top, share), on(foot, top, 0.95F), r * 0.72F, r * 1.08F, n, rgb);
                case Pick.SHROUD -> tube(TRIM, 0, shroud(rgb, (top[1] - foot[1]) * 0.45F), true, plain("shroudtop", rgb, 0.7F, 0.7F, 1.0F), on(foot, top, 0.5F), on(foot, top, 0.94F), r + 0.2F, r + 0.2F, n);
                case Pick.GUARD -> {
                    float[] a = moved(on(foot, top, 0.08F), 0.0F, 0.0F, -r - 0.18F);
                    float[] b = moved(on(foot, top, share), 0.0F, 0.0F, -r - 0.18F);
                    plate(a, b, r + 0.16F, rgb);
                }
                default -> {
                }
            }
        }

        private Patch shroud(int rgb, float tall) {
            int high = Math.max(6, Math.round(tall * FINE));
            return m.patch("shroud", 24, high, (x, y) -> shade(rgb, (y < 2 ? 1.12F : y >= high - 1 ? 0.7F : 0.92F) * (0.82F + 0.3F * (float) Math.max(0.0, Math.sin(Math.PI * 2.0 * x / 24.0)))));
        }

        /** Rubber that folds up as it's pushed together. */
        private void bellows(float[] a, float[] b, float in, float out, int n, int rgb) {
            float long_ = (float) Math.hypot(b[1] - a[1], Math.hypot(b[0] - a[0], b[2] - a[2]));
            int folds = Math.clamp(Math.round(long_ / 0.42F), 3, 14);
            Patch light = m.patch("fold", 4, 3, (x, y) -> shade(rgb, y == 2 ? 1.12F : 0.95F));
            Patch dark = m.patch("foldunder", 4, 3, (x, y) -> shade(rgb, y == 0 ? 0.8F : 0.58F));
            for (int i = 0; i < folds; i++) {
                float[] low = on(a, b, (float) i / folds);
                float[] middle = on(a, b, (i + 0.5F) / folds);
                float[] high = on(a, b, (i + 1.0F) / folds);
                tube(TRIM, 0, dark, false, null, low, middle, in, out, n);
                tube(TRIM, 0, light, false, null, middle, high, out, in, n);
            }
        }

        /** A flat plate in front, from {@code a} up to {@code b}. */
        private void plate(float[] a, float[] b, float half, int rgb) {
            float tall = b[1] - a[1];
            Patch front = plain("guard", rgb, half * 2.0F, tall, 1.0F);
            Patch edge = plain("guardedge", rgb, 0.2F, tall, 0.72F);
            float deep = 0.12F;
            for (int s = -1; s <= 1; s += 2) {
                quad(TRIM, 0, front, moved(b, -half, 0.0F, s * deep), moved(b, half, 0.0F, s * deep), moved(a, half, 0.0F, s * deep), moved(a, -half, 0.0F, s * deep), new float[] {0.0F, 0.0F, s}, 0.0F, 0.0F, front.width, front.height);
                quad(TRIM, 0, edge, moved(b, s * half, 0.0F, -deep), moved(b, s * half, 0.0F, deep), moved(a, s * half, 0.0F, deep), moved(a, s * half, 0.0F, -deep), new float[] {s, 0.0F, 0.0F}, 0.0F, 0.0F, edge.width, edge.height);
                float[] end = s < 0 ? a : b;
                quad(TRIM, DETAIL, edge, moved(end, -half, 0.0F, -deep), moved(end, half, 0.0F, -deep), moved(end, half, 0.0F, deep), moved(end, -half, 0.0F, deep), new float[] {0.0F, s, 0.0F}, 0.0F, 0.0F, edge.width, 2.0F);
            }
        }

        /** Its gas in a bottle of its own, on the end of a hose. */
        private void bottle(float[] foot, float[] top, float r, float side) {
            float tall = (top[1] - foot[1]) * 0.42F;
            float[] a = moved(on(foot, top, 0.3F), -side * 1.3F, 0.0F, 1.7F);
            float[] b = moved(a, 0.0F, tall, 0.0F);
            tube(BODY, 0, painted("bottle", tall), false, null, a, b, 0.52F, 0.52F, shown ? 12 : 8);
            for (int i = 0; i < 2; i++) {
                float[] at = i == 0 ? a : b;
                tube(TRIM, 0, rod("bottlecap", metal(), 0.3F), true, plain("bottletop", metal(), 0.6F, 0.6F, 1.0F), moved(at, 0.0F, -0.14F, 0.0F), moved(at, 0.0F, 0.14F, 0.0F), 0.6F, 0.6F, shown ? 12 : 8);
            }
            Patch braid = m.patch("hose", 6, 8, (x, y) -> shade(0xC0C4CC, (x + y) % 2 == 0 ? 1.0F : 0.66F));
            float[][] way = {moved(b, 0.0F, 0.1F, 0.0F), moved(b, side * 0.1F, 0.8F, -0.3F), moved(on(foot, top, 0.62F), -side * r, 0.0F, r + 0.3F), moved(on(foot, top, 0.55F), 0.0F, 0.0F, r * 0.8F)};
            for (int i = 0; i + 1 < way.length; i++) {
                tube(TRIM, 0, braid, false, null, way[i], way[i + 1], 0.13F, 0.13F, 5);
            }
        }

        // ---- forks ----

        private BikeStance stance() {
            for (CarType type : CarType.values()) {
                if (type.id().equals(model)) {
                    return BikeStance.ordinary(type);
                }
            }
            return BikeStance.ordinary(CarType.TOURER_FRAME);
        }

        /** Two legs, from the axle up through both clamps. */
        private void fork() {
            float neck = shown ? 11.0F : stance().neck;
            float more = (design.get(Pick.LONG) - Pick.USUAL_LONG) / 2.0F;
            boolean flipped = design.is(Pick.FLIP);
            float k = (float) Math.pow(DamperSums.tube(design.get(Pick.TUBE)) / 41.0F, 0.9);
            float thin = 0.62F * k;
            float fat = 0.9F * k;
            float top = neck + BikeStance.CLAMP + 0.5F + more;
            float cut = (neck + more) * (flipped ? 0.44F : 0.5F);
            int n = shown ? 14 : 10;
            for (int side = -1; side <= 1; side += 2) {
                float x = side * BikeStance.LEGS;
                float[] foot = {x, -0.2F, 0.0F};
                float[] mid = {x, cut, 0.0F};
                float[] head = {x, top, 0.0F};
                if (flipped) {
                    // The thick ends are held by the clamps, and the thin ones slide up into them.
                    m.tag(LOW);
                    tube(TRIM, 0, rod("slider", metal(), cut), true, null, foot, moved(mid, 0.0F, 2.6F, 0.0F), thin, thin, n);
                    m.tag(HIGH);
                    tube(BODY, 0, painted("outer", top - cut), false, null, mid, head, fat, fat, n);
                    tube(TRIM, 0, rubber("seal", 0.4F), false, plain("sealend", 0x2A2B2E, 0.6F, 0.6F, 0.8F), moved(mid, 0.0F, -0.15F, 0.0F), moved(mid, 0.0F, 0.35F, 0.0F), fat + 0.1F, fat + 0.1F, n);
                } else {
                    m.tag(LOW);
                    tube(BODY, 0, painted("outer", cut), false, null, foot, mid, fat, fat, n);
                    tube(TRIM, 0, rubber("seal", 0.4F), false, plain("sealend", 0x2A2B2E, 0.6F, 0.6F, 0.8F), moved(mid, 0.0F, -0.3F, 0.0F), moved(mid, 0.0F, 0.2F, 0.0F), fat + 0.1F, fat + 0.1F, n);
                    m.tag(HIGH);
                    tube(TRIM, 0, rod("slider", metal(), top - cut + 2.6F), true, null, moved(mid, 0.0F, -2.6F, 0.0F), head, thin, thin, n);
                }
                m.tag(LOW);
                shoe(x, side, flipped);
                m.tag(HIGH);
                tube(TRIM, 0, rod("cap", 0xDDE1E8, 0.3F), true, plain("captop", 0xC8CCD3, 0.5F, 0.5F, 1.0F), head, moved(head, 0.0F, 0.3F, 0.0F), (flipped ? fat : thin) * 0.84F, (flipped ? fat : thin) * 0.84F, 8);
                for (int i = 0; i < design.get(Pick.KNOBS); i++) {
                    int rgb = i == 0 ? 0x2F72EA : 0xD8322C;
                    tube(TRIM, 0, m.patch("forkknob" + i, 4, 3, (u, v) -> shade(rgb, u % 2 == 0 ? 1.05F : 0.7F)), false, plain("forkknobtop" + i, rgb, 0.3F, 0.3F, 1.1F), moved(head, 0.0F, 0.3F + 0.26F * i, 0.0F),
                            moved(head, 0.0F, 0.56F + 0.26F * i, 0.0F), 0.42F - 0.16F * i, 0.42F - 0.16F * i, 8);
                }
                m.tag(0);
                int rgb = design.color(Pick.COVER_COLOR).rgb;
                float under = neck + more - 0.55F;
                switch (design.get(Pick.COVER)) {
                    case Pick.BOOTS -> bellows(flipped ? new float[] {x, 1.0F, 0.0F} : mid, flipped ? mid : new float[] {x, under, 0.0F}, thin + 0.12F, fat + 0.22F, 8, rgb);
                    case Pick.SHROUD -> {
                        m.tag(HIGH);
                        tube(TRIM, 0, shroud(rgb, under - cut), true, plain("shroudend", rgb, 0.8F, 0.8F, 0.6F), new float[] {x, flipped ? cut - 1.2F : cut + 0.9F, 0.0F}, new float[] {x, under, 0.0F}, fat + 0.2F, fat + 0.2F, n);
                    }
                    case Pick.GUARD -> {
                        m.tag(LOW);
                        plate(new float[] {x, 0.4F, -fat - 0.2F}, new float[] {x, cut + 0.3F, -fat - 0.2F}, fat + 0.08F, rgb);
                    }
                    default -> {
                    }
                }
                m.tag(0);
            }
            m.tag(LOW);
            tube(TRIM, 0, plain("axle", 0x9A9DA4, 0.4F, 1.0F, 0.95F), false, plain("axleend", 0xC8CCD3, 0.4F, 0.4F, 1.05F), new float[] {-BikeStance.LEGS - 0.7F, 0.0F, 0.0F}, new float[] {BikeStance.LEGS + 0.7F, 0.0F, 0.0F}, 0.34F, 0.34F, 8);
            m.tag(0);
        }

        /** What holds the axle, at the foot of a leg; and what the caliper's bolted to. */
        private void shoe(float x, int side, boolean flipped) {
            Patch metal = plain("shoe", flipped ? 0x33363C : 0xB4B8C0, 1.4F, 1.6F, 0.95F);
            box(x - 0.72F, -0.85F, -0.78F, x + 0.72F, 0.9F, 0.78F, metal);
            box(x - 0.28F, 0.9F, 0.5F, x + 0.28F, 3.0F, 1.4F, metal);
        }

        private void box(float x0, float y0, float z0, float x1, float y1, float z1, Patch patch) {
            float[][] p = new float[8][];
            for (int i = 0; i < 8; i++) {
                p[i] = new float[] {(i & 1) == 0 ? x0 : x1, (i & 2) == 0 ? y0 : y1, (i & 4) == 0 ? z0 : z1};
            }
            int[][] faces = {{2, 3, 1, 0, 0, 0, -1}, {6, 7, 5, 4, 0, 0, 1}, {2, 6, 4, 0, -1, 0, 0}, {3, 7, 5, 1, 1, 0, 0}, {2, 3, 7, 6, 0, 1, 0}, {0, 1, 5, 4, 0, -1, 0}};
            for (int[] f : faces) {
                quad(TRIM, 0, patch, p[f[0]], p[f[1]], p[f[2]], p[f[3]], new float[] {f[4], f[5], f[6]}, 0.0F, 0.0F, patch.width, patch.height);
            }
        }

        // ---- a spring with a shock in the middle of it ----

        private void coilover(float k) {
            float tall = BikeShocks.TALL;
            int make = design.get(Pick.MAKE);
            float r = 0.4F * k * (float) Math.pow(DamperSums.bore(design.get(Pick.BODY)) / 36.0F, 0.6);
            float[] foot = {0.0F, 0.0F, 0.0F};
            float[] top = {0.0F, tall, 0.0F};
            int n = shown ? 14 : 8;
            m.tag(LOW);
            tube(TRIM, 0, rod("tube", metal(), 3.2F), true, null, new float[] {0.0F, 0.2F, 0.0F}, new float[] {0.0F, 3.3F, 0.0F}, r, r, n);
            float seat = 0.74F * k + 0.16F;
            // The rings its spring stands on screw up and down.
            Patch thread = m.patch("thread", 8, 6, (x, y) -> shade(0xC8CCD3, y % 2 == 0 ? 1.0F : 0.55F));
            tube(TRIM, 0, thread, false, null, new float[] {0.0F, 0.45F, 0.0F}, new float[] {0.0F, 1.35F, 0.0F}, r + 0.05F, r + 0.05F, n);
            tube(TRIM, 0, rod("ring", metal(), 0.22F), true, plain("ringtop", metal(), 0.8F, 0.8F, 0.9F), new float[] {0.0F, 0.85F, 0.0F}, new float[] {0.0F, 1.1F, 0.0F}, seat, seat, n);
            eye(foot, 0.42F * k);
            knobs(new float[] {0.0F, 0.15F, 0.0F}, r);
            m.tag(0);
            tube(TRIM, 0, rod("rod", 0xDDE1E8, 2.4F), true, null, new float[] {0.0F, 3.1F, 0.0F}, new float[] {0.0F, tall - 0.4F, 0.0F}, r * 0.45F, r * 0.45F, 6);
            coil(new float[] {0.0F, 1.18F, 0.0F}, new float[] {0.0F, tall - 0.72F, 0.0F}, k);
            m.tag(HIGH);
            tube(TRIM, 0, rod("ring", metal(), 0.22F), true, plain("ringtop", metal(), 0.8F, 0.8F, 0.9F), new float[] {0.0F, tall - 0.66F, 0.0F}, new float[] {0.0F, tall - 0.42F, 0.0F}, seat, seat, n);
            eye(top, 0.42F * k);
            int rgb = design.color(Pick.COVER_COLOR).rgb;
            switch (design.get(Pick.COVER)) {
                case Pick.SHROUD -> tube(TRIM, 0, shroud(rgb, 2.4F), true, plain("shroudtop", rgb, 0.8F, 0.8F, 0.9F), new float[] {0.0F, tall - 2.9F, 0.0F}, new float[] {0.0F, tall - 0.5F, 0.0F}, seat + 0.14F, seat + 0.14F, n);
                case Pick.BOOTS -> {
                    m.tag(0);
                    bellows(new float[] {0.0F, 1.15F, 0.0F}, new float[] {0.0F, tall - 0.7F, 0.0F}, seat - 0.04F, seat + 0.18F, n, rgb);
                }
                case Pick.GUARD -> {
                    m.tag(LOW);
                    plate(new float[] {0.0F, 0.5F, -seat - 0.2F}, new float[] {0.0F, 3.4F, -seat - 0.2F}, seat, rgb);
                }
                default -> {
                }
            }
            if (make == Pick.BOTTLE || make == Pick.MONO_TUBE) {
                // Its bottle's piggyback on the top of it; or there's only a long cap for the gas.
                m.tag(HIGH);
                float z = make == Pick.BOTTLE ? seat + 0.62F : 0.0F;
                if (make == Pick.BOTTLE) {
                    float[] a = {0.0F, tall - 2.7F, z};
                    float[] b = {0.0F, tall - 0.4F, z};
                    tube(TRIM, 0, rod("tube", metal(), 3.2F), true, null, a, b, 0.42F * k, 0.42F * k, n);
                    for (float[] at : new float[][] {a, b}) {
                        tube(TRIM, 0, rod("bottlecap", 0x3A3C41, 0.25F), true, plain("bottletop", 0x3A3C41, 0.5F, 0.5F, 1.0F), moved(at, 0.0F, -0.12F, 0.0F), moved(at, 0.0F, 0.12F, 0.0F), 0.48F * k, 0.48F * k, n);
                    }
                    box(-0.24F, tall - 0.75F, 0.2F, 0.24F, tall - 0.35F, z, plain("bridge", metal(), 0.5F, 0.8F, 0.85F));
                }
            } else if (make == Pick.BYPASS) {
                m.tag(LOW);
                for (int s = -1; s <= 1; s += 2) {
                    tube(TRIM, 0, rod("pipe", 0xC8CCD3, 2.0F), true, null, new float[] {s * (r + 0.12F), 1.2F, 0.0F}, new float[] {s * (r + 0.12F), 3.0F, 0.0F}, 0.13F, 0.13F, 6);
                }
            }
            m.tag(0);
        }
    }
}
