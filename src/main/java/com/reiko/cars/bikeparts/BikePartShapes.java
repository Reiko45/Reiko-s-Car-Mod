package com.reiko.cars.bikeparts;

import static com.reiko.cars.wheels.WheelMaker.BODY;
import static com.reiko.cars.wheels.WheelMaker.DETAIL;
import static com.reiko.cars.wheels.WheelMaker.TRIM;
import static com.reiko.cars.wheels.WheelMaker.hash;
import static com.reiko.cars.wheels.WheelMaker.mix;
import static com.reiko.cars.wheels.WheelMaker.shade;
import static com.reiko.cars.wheels.WheelMaker.smooth;

import com.reiko.cars.bikeparts.BarsDesign.Bend;
import com.reiko.cars.bikeparts.BarsDesign.Brace;
import com.reiko.cars.bikeparts.BarsDesign.Ends;
import com.reiko.cars.bikeparts.BarsDesign.Grips;
import com.reiko.cars.bikeparts.BarsDesign.Spot;
import com.reiko.cars.bikeparts.TankDesign.Cap;
import com.reiko.cars.bikeparts.TankDesign.Form;
import com.reiko.cars.bikeparts.TankDesign.Line;
import com.reiko.cars.bikeparts.TankDesign.Top;
import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.headers.HeaderRoute;
import com.reiko.cars.wheels.WheelMaker;
import com.reiko.cars.wheels.WheelMaker.Patch;
import java.util.LinkedHashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What gas tanks and handlebars of people's own look like. A tank's made along the backbone it goes on: y up from the middle of that, and z back from where it leaves
 * the steering head. A longer backbone has a longer tank. Handlebars are made about the middle of the top clamp, as the fork leans, and fit any motorcycle as they are.
 * Fairings and tails are made by {@link SkinShapes}, and saddles by {@link SaddleShapes}.
 */
public final class BikePartShapes {
    /** What handlebars are asked for by, as there's only one size of them; and an ordinary tank. */
    public static final String BARS = "one";
    public static final String TANK = tank(8.0F);
    /** How far behind the steering head a tank starts. */
    public static final float START = 0.8F;
    private static final int KEPT = 160;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    /** Texels to each of the model's pixels. */
    private static final float FINE = 5.0F;
    private static final int SIDES = 8;
    /** How many pieces there are along a tank, and round half of it. */
    private static final int LONG = 12;
    private static final int ROUND = 9;

    private static final int CHROME = 0xD9DEE5;
    private static final int RUBBER = 0x2C2D31;
    private static final int BLACK = 0x26272B;
    private static final int PRIMED = 0xF1F1F3;
    private static final int LEATHER = 0x7E4E2A;

    private BikePartShapes() {
    }

    /** The word a tank {@code length} long is asked for by. */
    public static String tank(float length) {
        return "t" + Math.clamp(Math.round(length * 16.0F), 60, 400);
    }

    /** How much smaller than drawn a tank as long as this is, up and across: a short one's low and narrow as well. */
    public static float small(float length) {
        return Math.clamp(length / Form.LONG, 0.62F, 1.12F);
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of, for the backbone that {@code model} says. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                String code = shape.substring(shape.indexOf('#') + 1);
                if (ShapedDesign.isOne(code)) {
                    ShapedDesign design = ShapedDesign.read(code);
                    mesh = design instanceof SaddleDesign saddle ? SaddleShapes.make(saddle, shape, model) : SkinShapes.make(design == null ? FairingDesign.plain() : design, shape, model);
                } else {
                    Maker maker = new Maker();
                    if (code.startsWith(BarsDesign.LETTER)) {
                        BarsDesign design = BarsDesign.of(code);
                        maker.bars(design == null ? BarsDesign.plain() : design);
                    } else {
                        TankDesign design = TankDesign.of(code);
                        maker.tank(design == null ? TankDesign.plain() : design, length(model));
                    }
                    mesh = maker.m.make(shape, model);
                }
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    private static float length(String model) {
        try {
            return model.startsWith("t") ? Integer.parseInt(model.substring(1)) / 16.0F : 8.0F;
        } catch (NumberFormatException e) {
            return 8.0F;
        }
    }

    // ---- making them ----

    /** One that's being made. */
    private static final class Maker {
        private final WheelMaker m = new WheelMaker();

        // ---- tanks ----

        private TankDesign tank;
        private float length;
        private float k;

        /** A point {@code t} of the way along it, {@code x} out and {@code y} up, as it's drawn. */
        private float[] on(float t, float x, float y) {
            return new float[] {x * k, y * k, START + t * length};
        }

        /** The skin on the right, {@code out} from it. */
        private float[] skin(float t, float turn, float out) {
            float[] at = tank.form().skin(t, turn);
            float[] here = on(t, at[0], at[1]);
            if (out == 0.0F) {
                return here;
            }
            float[] a = tank.form().skin(t, turn + 3.0F);
            float[] b = tank.form().skin(t, turn - 3.0F);
            float[] way = Way.unit(new float[] {a[1] - b[1], b[0] - a[0], 0.0F});
            return Way.along(here, way, out);
        }

        private void tank(TankDesign design, float length) {
            this.tank = design;
            this.length = length;
            this.k = small(length);
            boolean painted = design.finish() == TankDesign.Finish.PAINT;
            int bone = painted ? BODY : TRIM;
            int wide = Math.round(length * FINE);
            int tall = Math.round(6.4F * k * FINE);
            int metal = design.metal().color;
            Patch skin = m.patch("tank", wide, tall, (x, y) -> {
                float down = (y + 0.5F) / tall;
                // (Where its halves are welded together, low on each side.)
                float seam = Math.abs(down - 0.9F) * tall;
                if (painted) {
                    float light = 1.0F - 0.1F * smooth(0.62F, 1.0F, down) + 0.018F * (hash(x, y, 3) - 0.5F);
                    return shade(PRIMED, seam < 0.8F ? light * 0.84F : light);
                }
                return seam < 0.8F ? shade(metal, (x & 1) == 0 ? 0.98F : 0.68F) : metal(metal, design.finish() == TankDesign.Finish.POLISHED, down, x, y);
            });
            float[] turns = new float[ROUND + 1];
            for (int i = 0; i <= ROUND; i++) {
                turns[i] = Form.round((float) i / ROUND);
            }
            for (int i = 0; i < LONG; i++) {
                float t0 = (float) i / LONG;
                float t1 = (float) (i + 1) / LONG;
                float[] middle = on((t0 + t1) / 2.0F, 0.0F, design.form().belly((t0 + t1) / 2.0F));
                for (int side = 1; side >= -1; side -= 2) {
                    for (int j = 0; j < ROUND; j++) {
                        float[] a = flip(skin(t0, turns[j], 0.0F), side);
                        float[] b = flip(skin(t1, turns[j], 0.0F), side);
                        float[] c = flip(skin(t1, turns[j + 1], 0.0F), side);
                        float[] d = flip(skin(t0, turns[j + 1], 0.0F), side);
                        quad(bone, 0, skin, a, b, c, d, t0 * wide, (float) j / ROUND * tall, t1 * wide, (float) (j + 1) / ROUND * tall, Way.minus(Way.mix(a, c, 0.5F), middle));
                    }
                }
                // Its underside, where nobody looks.
                float[] a = skin(t0, turns[ROUND], 0.0F);
                float[] b = skin(t1, turns[ROUND], 0.0F);
                quad(bone, 0, skin, flip(a, -1), flip(b, -1), b, a, t0 * wide, tall - 2.0F, t1 * wide, tall, new float[] {0.0F, -1.0F, 0.0F});
            }
            for (int end = 0; end < 2; end++) {
                for (int j = 0; j < ROUND; j++) {
                    float[] a = skin(end, turns[j], 0.0F);
                    float[] b = skin(end, turns[j + 1], 0.0F);
                    if (a[1] - b[1] > 0.02F) {
                        quad(bone, 0, skin, flip(a, -1), a, b, flip(b, -1), 1.0F, (float) j / ROUND * tall, wide / 3.0F, (float) (j + 1) / ROUND * tall, new float[] {0.0F, 0.0F, end == 0 ? -1.0F : 1.0F});
                    }
                }
            }
            cap();
            top();
            if (design.sides().isChrome()) {
                over("chromeside", 0.09F, 0.56F, 34.0F, -24.0F, 0.06F, (x, y, w, h) -> {
                    float edge = edge(x, y, w, h, 5.0F);
                    return edge < 0.0F ? 0 : edge < 1.0F ? shade(CHROME, 0.62F) : metal(CHROME, true, 0.12F + 0.76F * (y + 0.5F) / h, x, y);
                });
            }
            if (design.sides().isRubber()) {
                over("kneepad", 0.6F, 0.9F, 30.0F, -30.0F, 0.09F, (x, y, w, h) -> {
                    float edge = edge(x, y, w, h, 3.0F);
                    return edge < 0.0F ? 0 : shade(RUBBER, edge < 1.0F ? 1.5F : (y & 1) == 0 ? 1.25F : 0.72F);
                });
            }
        }

        /** What a patch over the side of it looks like: {@code w} by {@code h} texels. */
        private interface Cover {
            int at(int x, int y, int w, int h);
        }

        /** Something on each side, from {@code t0} to {@code t1} along and {@code high} to {@code low} round, {@code out} from the skin. */
        private void over(String name, float t0, float t1, float high, float low, float out, Cover cover) {
            int wide = Math.max(4, Math.round((t1 - t0) * length * FINE));
            int tall = Math.max(4, Math.round((high - low) / 57.0F * 3.0F * k * FINE));
            Patch patch = m.patch(name, wide, tall, (x, y) -> cover.at(x, y, wide, tall));
            int along = Math.max(3, Math.round((t1 - t0) * LONG));
            for (int i = 0; i < along; i++) {
                for (int j = 0; j < 4; j++) {
                    float a0 = high + (low - high) * j / 4.0F;
                    float a1 = high + (low - high) * (j + 1) / 4.0F;
                    float s0 = t0 + (t1 - t0) * i / along;
                    float s1 = t0 + (t1 - t0) * (i + 1) / along;
                    for (int side = 1; side >= -1; side -= 2) {
                        quad(TRIM, 0, patch, flip(skin(s0, a0, out), side), flip(skin(s1, a0, out), side), flip(skin(s1, a1, out), side), flip(skin(s0, a1, out), side), (float) i / along * wide, j / 4.0F * tall,
                                (float) (i + 1) / along * wide, (j + 1) / 4.0F * tall, new float[] {side, 0.0F, 0.0F});
                    }
                }
            }
        }

        /** How far in from its edge a texel is, with corners rounded off by {@code r}; less than 0 is outside. */
        private static float edge(int x, int y, int w, int h, float r) {
            r = Math.min(r, Math.min(w, h) / 2.0F);
            float dx = Math.min(x + 0.5F, w - x - 0.5F);
            float dy = Math.min(y + 0.5F, h - y - 0.5F);
            return dx < r && dy < r ? r - (float) Math.hypot(r - dx, r - dy) : Math.min(dx, dy);
        }

        private static final float CAP = 0.32F;

        private void cap() {
            Form form = tank.form();
            float slope = (form.at(Line.TOP, CAP + 0.06F) - form.at(Line.TOP, CAP - 0.06F)) * k / (0.12F * length);
            float[] up = Way.unit(new float[] {0.0F, 1.0F, -slope});
            float lift = tank.top() == Top.CONSOLE ? 0.5F : 0.0F;
            switch (tank.cap()) {
                case FLIP -> flip(on(CAP, 0.0F, form.height(CAP, 0.0F) + lift), up, 0.72F);
                case TWIN -> {
                    float x = Math.max(1.0F, form.at(Line.WIDE, CAP) * 0.5F);
                    float h = form.height(CAP, x);
                    for (int side = -1; side <= 1; side += 2) {
                        flip(on(CAP, side * x, h), up, 0.64F);
                    }
                }
                case FLUSH -> {
                    float[] at = on(CAP, 0.0F, form.height(CAP, 0.0F) + lift);
                    band(Way.along(at, up, -0.4F), Way.along(at, up, 0.14F), 0.95F, "flush", 0x9BA1AB, 0, true);
                    for (int i = 0; i < 6; i++) {
                        double turn = 2.0 * Math.PI * i / 6.0;
                        float[] bolt = Way.along(Way.along(at, new float[] {1, 0, 0}, 0.72F * (float) Math.sin(turn)), Way.cross(up, new float[] {1, 0, 0}), 0.72F * (float) Math.cos(turn));
                        band(Way.along(bolt, up, 0.12F), Way.along(bolt, up, 0.2F), 0.1F, "capbolt", 0x3A3D44, DETAIL, true);
                    }
                    band(Way.along(at, up, 0.12F), Way.along(at, up, 0.19F), 0.4F, "caplock", 0x4A4E57, 0, true);
                }
                case MONZA -> {
                    float[] at = on(CAP, 0.0F, form.height(CAP, 0.0F) + lift);
                    band(Way.along(at, up, -0.4F), Way.along(at, up, 0.24F), 1.0F, "monzaneck", 0xA9AFB8, 0, true);
                    band(Way.along(at, up, 0.24F), Way.along(at, up, 0.52F), 0.9F, "monza", CHROME, 0, true);
                    float[] back = Way.cross(new float[] {1, 0, 0}, up);
                    // The lever it's snapped open by, and what it hinges on.
                    box("monzalever", Way.along(Way.along(at, up, 0.6F), back, 0.35F), new float[] {1, 0, 0}, up, back, 0.2F, 0.09F, 0.9F, 0xC9CED6, 0);
                    box("monzahinge", Way.along(Way.along(at, up, 0.36F), back, -0.95F), new float[] {1, 0, 0}, up, back, 0.42F, 0.16F, 0.2F, 0x8C929C, DETAIL);
                }
            }
        }

        /** A chrome cap that flips up. */
        private void flip(float[] at, float[] up, float r) {
            band(Way.along(at, up, -0.4F), Way.along(at, up, 0.18F), r + 0.1F, "capneck", 0xAEB4BD, 0, true);
            band(Way.along(at, up, 0.18F), Way.along(at, up, 0.44F), r, "cap", CHROME, 0, true);
            band(Way.along(at, up, 0.44F), Way.along(at, up, 0.54F), r * 0.55F, "captop", CHROME, DETAIL, true);
        }

        /** What runs along the top. */
        private void top() {
            switch (tank.top()) {
                case NONE -> {
                }
                case STRIP -> ridge("strip", 0.5F, 0.94F, 0.34F, 0.1F, (x, y, w, h) -> metal(CHROME, true, 0.2F + 0.3F * y / h, x, y), CHROME);
                case STRAP -> {
                    Cover hide = (x, y, w, h) -> {
                        boolean stitch = (y == 0 || y == h - 1) && x % 3 != 0;
                        return stitch ? shade(0xD9C39A, 0.95F) : shade(LEATHER, 0.9F + 0.18F * hash(x / 2, y, 21));
                    };
                    ridge("strap", 0.01F, tank.cap() == Cap.TWIN ? 0.97F : 0.21F, 0.42F, 0.12F, hide, LEATHER);
                    if (tank.cap() != Cap.TWIN) {
                        ridge("strapback", 0.44F, 0.97F, 0.42F, 0.12F, hide, LEATHER);
                    }
                }
                case CONSOLE -> {
                    ridge("console", 0.1F, 0.7F, 0.95F, 0.5F, (x, y, w, h) -> metal(CHROME, true, 0.16F + 0.3F * y / h, x, y), CHROME);
                    // A clock in it, that says how much gas there is: what's right is the one on the bars.
                    float t = tank.cap() == Cap.TWIN ? 0.3F : 0.52F;
                    float[] at = on(t, 0.0F, tank.form().height(t, 0.0F));
                    float[] up = {0.0F, 1.0F, 0.0F};
                    band(Way.along(at, up, 0.3F), Way.along(at, up, 0.5F / k + 0.12F), 0.66F, "clock", 0xC4CAD2, 0, false);
                    Patch dial = m.patch("dial", 11, 11, (x, y) -> {
                        float r = (float) Math.hypot(x - 5, y - 5);
                        boolean needle = Math.abs((x - 5) - (5 - y) * 0.8F) < 0.8F && y <= 5 && r < 4.2F;
                        return r > 5.4F ? 0 : needle ? shade(0xE0462E, 1.0F) : r > 3.9F && (x + y) % 3 == 0 ? shade(0xF2EFE4, 1.0F) : shade(0x1E2024, 1.0F);
                    });
                    float[] c = Way.along(at, up, 0.5F / k + 0.14F);
                    quad(TRIM, 0, dial, new float[] {c[0] - 0.6F, c[1], c[2] - 0.6F}, new float[] {c[0] + 0.6F, c[1], c[2] - 0.6F}, new float[] {c[0] + 0.6F, c[1], c[2] + 0.6F}, new float[] {c[0] - 0.6F, c[1], c[2] + 0.6F}, 0, 0, 11,
                            11, up);
                }
            }
        }

        /** Something flat along the top, {@code half} as wide as that and {@code high}, from {@code t0} to {@code t1}. */
        private void ridge(String name, float t0, float t1, float half, float high, Cover cover, int edge) {
            int wide = Math.max(3, Math.round((t1 - t0) * length * FINE));
            int tall = Math.max(3, Math.round(half * 2.0F * FINE));
            Patch face = m.patch(name, wide, tall, (x, y) -> cover.at(x, y, wide, tall));
            Patch side = m.patch(name + "side", 4, 2, (x, y) -> shade(edge, 0.66F + 0.08F * hash(x, y, 31)));
            int along = Math.max(2, Math.round((t1 - t0) * LONG));
            float x = half / k;
            for (int i = 0; i < along; i++) {
                float s0 = t0 + (t1 - t0) * i / along;
                float s1 = t0 + (t1 - t0) * (i + 1) / along;
                float y0 = tank.form().height(s0, 0.0F) + high / k;
                float y1 = tank.form().height(s1, 0.0F) + high / k;
                quad(TRIM, 0, face, on(s0, -x, y0), on(s1, -x, y1), on(s1, x, y1), on(s0, x, y0), (float) i / along * wide, 0, (float) (i + 1) / along * wide, tall, new float[] {0, 1, 0});
                for (int s = -1; s <= 1; s += 2) {
                    float d0 = tank.form().height(s0, x) - 0.1F;
                    float d1 = tank.form().height(s1, x) - 0.1F;
                    quad(TRIM, 0, side, on(s0, s * x, y0), on(s1, s * x, y1), on(s1, s * x, d1), on(s0, s * x, d0), 0, 0, 4, 2, new float[] {s, 0, 0});
                }
            }
            for (int end = 0; end < 2; end++) {
                float t = end == 0 ? t0 : t1;
                float y0 = tank.form().height(t, 0.0F) + high / k;
                float d = tank.form().height(t, x) - 0.1F;
                quad(TRIM, 0, side, on(t, -x, y0), on(t, x, y0), on(t, x, d), on(t, -x, d), 0, 0, 4, 2, new float[] {0, 0, end == 0 ? -1 : 1});
            }
        }

        // ---- handlebars ----

        private BarsDesign bars;

        private void bars(BarsDesign design) {
            this.bars = design;
            Bend bend = design.bend();
            float r = design.half();
            boolean painted = design.finish() == BarsDesign.Finish.PAINT;
            int metal = switch (design.finish()) {
                case CHROME -> CHROME;
                case BLACK -> BLACK;
                case PAINT -> PRIMED;
                case BRUSHED -> design.metal().color;
            };
            boolean shiny = design.finish() == BarsDesign.Finish.CHROME;
            // What holds it: two posts out of the top clamp, and a cap over each.
            int posts = design.finish() == BarsDesign.Finish.BLACK ? 0x8D929B : shiny ? CHROME : 0x9BA0A9;
            float high = bend.high();
            for (int side = -1; side <= 1; side += 2) {
                float[] foot = {side * Bend.APART, 0.35F, Bend.BACK};
                band(foot, new float[] {side * Bend.APART, high, Bend.BACK}, 0.5F, "riser" + bend.lift(), posts, 0, false);
                box("barclamp", new float[] {side * Bend.APART, high + 0.02F, Bend.BACK}, new float[] {1, 0, 0}, new float[] {0, 1, 0}, new float[] {0, 0, 1}, 0.56F, r + 0.16F, r + 0.22F, posts, 0);
            }
            // The tube, all of it in one go from one grip to the other.
            float[][] right = bend.corners();
            int n = right.length;
            float[][] all = new float[2 * (n - 1)][];
            for (int i = 1; i < n; i++) {
                all[n - 2 + i] = right[i];
                all[n - 1 - i] = flip(right[i], -1);
            }
            float[][] way = HeaderRoute.bent(all, r * 1.7F).way();
            float whole = 0.0F;
            for (int i = 1; i < way.length; i++) {
                whole += Way.size(Way.minus(way[i], way[i - 1]));
            }
            int tall = Math.max(4, Math.round(whole * FINE * 0.7F));
            Patch skin = m.patch("bar", SIDES * 2, tall, (x, y) -> painted ? shade(PRIMED, 0.96F + 0.05F * hash(x, y, 7)) : metal(metal, shiny, around(x), y, x));
            tube(way, r, skin, painted ? BODY : TRIM, tall / whole);
            if (design.brace() != Brace.NONE) {
                brace(right, r, metal, shiny, painted);
            }
            for (int side = -1; side <= 1; side += 2) {
                grip(side);
            }
        }

        /** How far down the outside of a pipe texel {@code x} round it is, 0 (the top) to 1. */
        private static float around(int x) {
            float turn = (x + 0.5F) / (SIDES * 2) * 2.0F;
            return turn > 1.0F ? 2.0F - turn : turn;
        }

        /** A bar across from one side to the other, as high as there's room for it. */
        private void brace(float[][] right, float r, int metal, boolean shiny, boolean painted) {
            float[] a = Way.mix(right[2], right[3], 0.82F);
            if (Way.size(Way.minus(right[3], right[2])) < 1.5F) {
                a = right[3];
            }
            float[] b = flip(a, -1);
            Patch skin = m.patch("brace", SIDES * 2, Math.max(4, Math.round(a[0] * 2.0F * FINE * 0.7F)), (x, y) -> painted ? shade(PRIMED, 0.95F) : metal(metal, shiny, around(x), y, x));
            tube(new float[][] {b, a}, r * 0.66F, skin, painted ? BODY : TRIM, FINE * 0.7F);
            for (int side = -1; side <= 1; side += 2) {
                box("bracelug", flip(a, side), new float[] {1, 0, 0}, new float[] {0, 1, 0}, new float[] {0, 0, 1}, 0.3F, r + 0.12F, r + 0.12F, 0x8D929B, DETAIL);
            }
            if (bars.brace() == Brace.PADDED) {
                float half = Math.min(2.3F, a[0] * 0.62F);
                box("barpad", new float[] {0.0F, a[1], a[2]}, new float[] {1, 0, 0}, new float[] {0, 1, 0}, new float[] {0, 0, 1}, half, 0.62F, 0.62F, 0xC9302C, 0);
                Patch band = m.patch("barpadband", 6, 3, (x, y) -> shade(0xF1EEE6, 0.96F));
                float z = a[2] + 0.64F;
                quad(TRIM, DETAIL, band, new float[] {-half * 0.7F, a[1] + 0.2F, z}, new float[] {half * 0.7F, a[1] + 0.2F, z}, new float[] {half * 0.7F, a[1] - 0.2F, z}, new float[] {-half * 0.7F, a[1] - 0.2F, z}, 0, 0, 6, 3, new float[] {0, 0, 1});
            }
        }

        /** A grip with all that's by it, on one side. */
        private void grip(int side) {
            Bend bend = bars.bend();
            float[] on = flip(bend.points(), side);
            float[] middle = flip(bend.at(Spot.GRIP), side);
            float r = bars.half();
            boolean fat = bars.grips() == Grips.FOAM;
            float wide = r + (fat ? 0.3F : 0.16F);
            float[] in = Way.along(middle, on, -Bend.IN);
            float[] out = Way.along(middle, on, Bend.OUT);
            int tall = Math.round((Bend.IN + Bend.OUT) * FINE);
            Patch skin = m.patch("grip", SIDES * 2, tall, (x, y) -> switch (bars.grips()) {
                case RUBBER -> shade(RUBBER, y % 3 == 0 ? 0.6F : 1.12F);
                case LEATHER -> {
                    int wound = (y * 2 + x) % 7;
                    yield shade(LEATHER, wound == 0 ? 0.55F : 0.92F + 0.14F * hash(x, y, 9));
                }
                case WAFFLE -> shade(RUBBER, x % 2 == 0 || y % 2 == 0 ? 1.3F : 0.6F);
                case FOAM -> shade(0x34363B, 0.86F + 0.4F * hash(x, y, 13));
            });
            tube(new float[][] {in, out}, wide, skin, TRIM, FINE);
            band(Way.along(in, on, -0.12F), Way.along(in, on, 0.14F), wide + 0.14F, "gripflange", 0x232428, 0, true);
            // The end of it.
            switch (bars.ends()) {
                case PLAIN -> band(out, Way.along(out, on, 0.32F), r + 0.06F, "barend", CHROME, 0, true);
                case WEIGHTS -> {
                    band(out, Way.along(out, on, 0.16F), r - 0.04F, "endneck", 0x4A4D55, DETAIL, true);
                    band(Way.along(out, on, 0.14F), Way.along(out, on, 0.86F), wide + 0.05F, "endweight", 0x9FA5AF, 0, true);
                }
                case STREAMERS -> {
                    band(out, Way.along(out, on, 0.24F), wide, "streamerend", 0xF1EEE6, 0, true);
                    int[] colors = {0xF25C8A, 0x4FB0F0, 0xFFD23F, 0xF1EEE6, 0x7BD15C};
                    float[] from = Way.along(out, on, 0.2F);
                    for (int i = 0; i < colors.length; i++) {
                        int color = colors[i];
                        Patch ribbon = m.patch("ribbon" + i, 2, 9, (x, y) -> shade(color, 0.86F + 0.16F * hash(x, y, 17)));
                        float z = (i - 2) * 0.24F;
                        float far = 0.5F + 0.22F * (i % 3);
                        float[] a = {from[0], from[1] + 0.05F, from[2] + z - 0.1F};
                        float[] b = {from[0], from[1] + 0.05F, from[2] + z + 0.1F};
                        float[] c = {from[0] + side * far, from[1] - 0.7F, from[2] + z * 1.5F + 0.2F};
                        float[] d = {from[0] + side * (far + 0.1F), from[1] - 2.3F - 0.3F * (i % 2), from[2] + z * 1.8F + 0.5F};
                        float[] half = {0.0F, 0.0F, 0.11F};
                        quad(TRIM, DETAIL, ribbon, a, b, Way.along(c, half, 1.0F), Way.along(c, half, -1.0F), 0, 0, 2, 3, new float[] {side, 0.4F, 0});
                        quad(TRIM, DETAIL, ribbon, Way.along(c, half, -1.0F), Way.along(c, half, 1.0F), Way.along(d, half, 1.0F), Way.along(d, half, -1.0F), 0, 3, 2, 9, new float[] {side, 0.1F, 0});
                    }
                }
            }
            // The switches, with a little pot of brake fluid on them, and the lever in front.
            float[] front = Way.unit(Way.minus(new float[] {0, 0, -1}, new float[] {on[0] * -on[2], on[1] * -on[2], on[2] * -on[2]}));
            float[] up = Way.cross(front, on);
            up = up[1] < 0.0F ? new float[] {-up[0], -up[1], -up[2]} : up;
            float[] box = Way.along(in, on, -0.5F);
            box("switchbox", box, on, up, front, 0.38F, r + 0.24F, r + 0.24F, 0x2B2D32, 0);
            box("switch", Way.along(Way.along(box, front, -r - 0.26F), up, 0.12F), on, up, front, 0.14F, 0.12F, 0.1F, side > 0 ? 0xC9302C : 0xE7B93C, DETAIL);
            band(Way.along(Way.along(box, front, 0.55F), up, 0.2F), Way.along(Way.along(box, front, 0.55F), up, 0.95F), 0.36F, "fluidpot", 0x3A3D44, 0, true);
            float[][] lever = {Way.along(Way.along(in, on, -0.55F), front, r + 0.24F), Way.along(Way.along(in, on, 0.35F), front, 1.15F), Way.along(Way.along(Way.along(out, on, -0.5F), front, 1.35F), up, -0.1F),
                Way.along(Way.along(Way.along(out, on, -0.1F), front, 1.1F), up, -0.1F)};
            Patch arm = m.patch("lever", SIDES * 2, 14, (x, y) -> metal(bars.finish() == BarsDesign.Finish.BLACK ? 0x4C4F57 : CHROME, true, around(x), y, x));
            tube(lever, 0.17F, arm, TRIM, 14 / 4.4F);
        }

        // ---- the skin ----

        /** What bare metal looks like, {@code down} of the way from the top of something round to the bottom: polished, it's a mirror for the sky and the ground. */
        private static int metal(int color, boolean shiny, float down, int x, int y) {
            if (!shiny) {
                return shade(color, 1.03F - 0.2F * down + 0.1F * (hash(0, y, 5) - 0.5F) + 0.05F * (hash(x / 3, y, 6) - 0.5F));
            }
            float light = down < 0.42F ? 1.12F - 0.3F * smooth(0.12F, 0.42F, down) : down < 0.52F ? 0.5F : 0.6F + 0.42F * smooth(0.52F, 0.92F, down);
            int sky = mix(color, 0xFFFFFF, down < 0.2F ? 0.4F : 0.0F);
            return shade(sky, light + 0.03F * (hash(x, y, 8) - 0.5F));
        }

        // ---- putting it together ----

        /** A pipe along {@code way}, half as thick as {@code r}. */
        private void tube(float[][] way, float r, Patch skin, int bone, float fine) {
            float[][][] rings = new float[way.length][SIDES + 1][];
            float[][][] looks = new float[way.length][SIDES + 1][];
            float[] up = {0.0F, 1.0F, 0.0F};
            float along = 0.0F;
            float[] lengths = new float[way.length];
            for (int i = 0; i < way.length; i++) {
                float[] on = Way.unit(Way.minus(way[Math.min(way.length - 1, i + 1)], way[Math.max(0, i - 1)]));
                if (i == 0 && Math.abs(on[1]) > 0.9F) {
                    up = new float[] {0.0F, 0.0F, 1.0F};
                }
                up = Way.unit(Way.along(up, on, -Way.dot(up, on)));
                float[] side = Way.cross(up, on);
                along += i == 0 ? 0.0F : Way.size(Way.minus(way[i], way[i - 1]));
                lengths[i] = along;
                for (int k = 0; k <= SIDES; k++) {
                    double turn = 2.0 * Math.PI * k / SIDES;
                    float[] out = Way.along(new float[] {side[0] * (float) Math.sin(turn), side[1] * (float) Math.sin(turn), side[2] * (float) Math.sin(turn)}, up, (float) Math.cos(turn));
                    looks[i][k] = out;
                    rings[i][k] = Way.along(way[i], out, r);
                }
            }
            for (int i = 1; i < way.length; i++) {
                if (lengths[i] - lengths[i - 1] < 0.01F) {
                    continue;
                }
                float v0 = Math.min(skin.height, lengths[i - 1] * fine);
                float v1 = Math.min(skin.height, lengths[i] * fine);
                for (int k = 0; k < SIDES; k++) {
                    quad(bone, 0, skin, rings[i - 1][k], rings[i - 1][k + 1], rings[i][k + 1], rings[i][k], k * 2.0F, v0, k * 2.0F + 2.0F, v1, Way.along(looks[i][k], looks[i][k + 1], 1.0F));
                }
            }
        }

        /** A short round piece from {@code a} to {@code b}, shut at the end that shows, or at both. */
        private void band(float[] a, float[] b, float r, String name, int color, int flags, boolean both) {
            float[] on = Way.unit(Way.minus(b, a));
            float[] up = Math.abs(on[1]) > 0.9F ? new float[] {0.0F, 0.0F, 1.0F} : new float[] {0.0F, 1.0F, 0.0F};
            up = Way.unit(Way.along(up, on, -Way.dot(up, on)));
            float[] side = Way.cross(up, on);
            int tall = Math.max(1, Math.round(Way.size(Way.minus(b, a)) * FINE));
            int n = r > 0.6F ? 12 : SIDES;
            Patch round = m.patch(name + "round", n * 2, tall, (x, y) -> shade(color, 0.86F + 0.2F * (float) Math.abs(Math.cos(Math.PI * 2.0 * (x + 0.5F) / (n * 2))) + 0.05F * hash(x, y, 51)));
            Patch end = m.patch(name + "end", 5, 5, (x, y) -> shade(color, 1.04F - 0.05F * hash(x, y, 53)));
            for (int k = 0; k < n; k++) {
                float[][] p = new float[4][];
                float[] looks = {0, 0, 0};
                for (int c = 0; c < 4; c++) {
                    float[] way = round(side, up, k + (c == 1 || c == 2 ? 1 : 0), n);
                    looks = Way.along(looks, way, 1.0F);
                    p[c] = Way.along(c < 2 ? a : b, way, r);
                }
                quad(TRIM, flags, round, p[0], p[1], p[2], p[3], k * 2, 0, k * 2 + 2, tall, looks);
                if (k % 2 == 0) {
                    float[] far = round(side, up, k + 2, n);
                    if (both) {
                        quad(TRIM, flags, end, a, p[0], p[1], Way.along(a, far, r), 0, 0, 5, 5, new float[] {-on[0], -on[1], -on[2]});
                    }
                    quad(TRIM, flags, end, b, p[3], p[2], Way.along(b, far, r), 0, 0, 5, 5, on);
                }
            }
        }

        private static float[] round(float[] side, float[] up, int k, int n) {
            double turn = 2.0 * Math.PI * k / n;
            return Way.along(new float[] {side[0] * (float) Math.sin(turn), side[1] * (float) Math.sin(turn), side[2] * (float) Math.sin(turn)}, up, (float) Math.cos(turn));
        }

        /** A box about {@code at}: {@code wide}, {@code tall} and {@code deep}, half of each, along the three ways it's turned. */
        private void box(String name, float[] at, float[] x, float[] y, float[] z, float wide, float tall, float deep, int color, int flags) {
            Patch face = m.patch(name, 5, 5, (u, v) -> shade(color, (u == 0 || v == 0 || u == 4 || v == 4 ? 1.1F : 0.94F) + 0.06F * hash(u, v, 61)));
            float[][] ways = {x, y, z};
            float[] half = {wide, tall, deep};
            for (int i = 0; i < 3; i++) {
                float[] u = ways[(i + 1) % 3];
                float[] v = ways[(i + 2) % 3];
                float a = half[(i + 1) % 3];
                float b = half[(i + 2) % 3];
                for (int s = -1; s <= 1; s += 2) {
                    float[] middle = Way.along(at, ways[i], s * half[i]);
                    quad(TRIM, flags, face, Way.along(Way.along(middle, u, -a), v, b), Way.along(Way.along(middle, u, a), v, b), Way.along(Way.along(middle, u, a), v, -b), Way.along(Way.along(middle, u, -a), v, -b), 0, 0, 5, 5,
                            new float[] {ways[i][0] * s, ways[i][1] * s, ways[i][2] * s});
                }
            }
        }

        private static float[] flip(float[] at, int side) {
            return new float[] {at[0] * side, at[1], at[2]};
        }

        /** A face that looks more or less {@code looks}, whichever side it's on: turned over, if it'd be looking the other way. */
        private void quad(int bone, int flags, Patch patch, float[] a, float[] b, float[] c, float[] d, float u0, float v0, float u1, float v1, float[] looks) {
            // (As WheelMaker works out which way one looks: by what's across it one way and the other.)
            float[] way = Way.cross(Way.minus(d, b), Way.minus(c, a));
            if (Way.dot(way, looks) >= 0.0F) {
                m.face(bone, flags, patch, a, b, c, d, u0, v0, u1, v1);
            } else {
                m.face(bone, flags, patch, b, a, d, c, u1, v0, u0, v1);
            }
        }
    }

    // ---- where other things go on them ----

    /** Where a mirror's stalk goes on handlebars, on the right; or one that goes on the end of them. From the middle of the top clamp, as the fork leans. */
    public static float[] mirror(BarsDesign design, boolean end) {
        Bend bend = design.bend();
        float[] on = bend.points();
        float[] middle = bend.at(Spot.GRIP);
        if (end) {
            return Way.along(middle, on, Bend.OUT + (design.ends() == Ends.WEIGHTS ? 0.8F : 0.3F));
        }
        float[] in = Way.along(middle, on, -Bend.IN - 0.95F);
        in[1] += design.half() * 0.6F;
        return in;
    }

    /** The word for a tank that goes on a motorcycle that stands like {@code stance}. */
    public static String fits(BikeStance stance) {
        return tank(stance.tank());
    }

    /** How far the backbone falls from level towards the back, in degrees. */
    public static float falls(BikeStance stance) {
        return (float) Math.toDegrees(Math.atan2(stance.backY - stance.spineY, stance.spineZ - stance.backZ));
    }

    @Nullable
    public static TankDesign tank(@Nullable com.reiko.cars.custom.CustomPart part) {
        return part != null && part.design() instanceof TankDesign design ? design : null;
    }
}
