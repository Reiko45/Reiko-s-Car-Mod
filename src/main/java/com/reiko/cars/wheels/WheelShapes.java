package com.reiko.cars.wheels;

import static com.reiko.cars.wheels.WheelMaker.BODY;
import static com.reiko.cars.wheels.WheelMaker.DETAIL;
import static com.reiko.cars.wheels.WheelMaker.TRIM;
import static com.reiko.cars.wheels.WheelMaker.at;
import static com.reiko.cars.wheels.WheelMaker.hash;
import static com.reiko.cars.wheels.WheelMaker.mix;
import static com.reiko.cars.wheels.WheelMaker.shade;
import static com.reiko.cars.wheels.WheelMaker.smooth;

import com.reiko.cars.custom.PartMesh;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What rims and tires of people's own look like, for each size of wheel there is on a car (they go by the tire's radius, in the
 * model's pixels). They're made as {@code tools/models/custom_wheels.py} makes the ones that come with the mod: about the axle, for the left side.
 */
public final class WheelShapes {
    private static final int KEPT = 160;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    /** Four texels to each of the model's pixels. */
    private static final float FINE = 4.0F;
    /** What paint goes over. */
    private static final int PRIMED = 0xECECEE;
    /** How far out from the middle of a wheel the brakes there are reach. */
    private static final float BRAKES = 1.3F;
    private static final float[] DEEP = {0.12F, 0.45F, 0.9F, 1.35F, 1.8F};

    private WheelShapes() {
    }

    /** How wide a tire of radius {@code r} is. (The same as {@code TREAD} in custom_dims.py.) */
    public static float tread(float r) {
        return r < 5.5F ? 3.6F : r < 6.5F ? 4.4F : r < 7.5F ? 5.0F : r < 10.0F ? 5.2F : 9.6F;
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of, for the size of wheel called {@code model}. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                WheelDesign design = WheelDesign.of(shape.substring(shape.indexOf('#') + 1));
                float r = radius(model);
                mesh = design instanceof TireDesign tire ? tire(tire, r).make(shape, model) : rim(design instanceof RimDesign rim ? rim : RimDesign.PLAIN, r).make(shape, model);
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    /** How far toward the middle of the car the brake behind a rim of {@code design} has to sit, for its spokes to clear that. */
    public static float inset(RimDesign design, String model) {
        Rim rim = new Rim(design, radius(model));
        return Math.max(0.0F, Math.max(rim.middle, rim.edge) + rim.thick + 0.1F + BRAKES);
    }

    private static float radius(String model) {
        try {
            return Float.parseFloat(model);
        } catch (NumberFormatException e) {
            return 6.0F;
        }
    }

    // ---------------------------------------------------------------- rims

    /** What a rim's front, edge and insides are done in. */
    private static WheelMaker.Painter metal(int color, int seed, float light) {
        // Brushed: streaks along it, and a glint that comes and goes.
        return (x, y) -> shade(color, light * (0.93F + 0.09F * hash(x / 3, y, seed) + 0.04F * hash(x, y, seed + 1)));
    }

    private static WheelMaker.Painter cast(int seed, float light) {
        return (x, y) -> shade(PRIMED, light * (0.95F + 0.05F * hash(x, y, seed)));
    }

    /** Everything about a rim that its pieces need to know. */
    private static final class Rim {
        final RimDesign design;
        final WheelMaker m = new WheelMaker();
        /** How big it is, how big its hub is, half its width, and what to make small things bigger by. */
        final float big;
        final float hub;
        final float half;
        final float k;
        /** Where its face is at the edge, and in the middle, and how thick it is. */
        final float edge;
        final float middle;
        final float thick;
        final float reach;

        Rim(RimDesign design, float r) {
            this.design = design;
            this.big = design.size().rim(r);
            this.half = tread(r) / 2.0F;
            this.k = (float) Math.pow(r / 5.0F, 0.7);
            this.hub = big * (design.cap() == RimDesign.Cap.LUGS ? 0.34F : 0.3F);
            this.edge = -half + DEEP[design.depth()] * k;
            this.middle = Math.clamp(edge + 0.45F * design.curve() * k, -half - 0.7F * k, half * 0.2F);
            this.thick = 0.32F * k + 0.1F;
            this.reach = big - 0.2F;
        }

        /** Where the face is, {@code out} from the axle. */
        float x(float out) {
            float t = Math.clamp((out - hub) / (reach - hub), 0.0F, 1.0F);
            return middle + (edge - middle) * t * t;
        }

        int front() {
            return design.face() == RimDesign.Face.PAINTED ? BODY : TRIM;
        }

        int side() {
            return design.face() == RimDesign.Face.POLISHED ? TRIM : BODY;
        }

        /** The front of it, with its edges a little lighter where they've been rounded off. */
        WheelMaker.Painter face(int wide, int seed) {
            boolean paint = design.face() == RimDesign.Face.PAINTED;
            int metal = design.metal().shine;
            boolean turned = design.face() == RimDesign.Face.MACHINED;
            return (x, y) -> {
                boolean rim = wide > 3 && (x == 0 || x == wide - 1);
                if (paint) {
                    return shade(PRIMED, (rim ? 1.06F : 0.97F) * (0.96F + 0.05F * hash(x, y, seed)));
                }
                // Turned on a lathe, it has rings in it; polished, only a gleam.
                float light = turned ? (y % 2 == 0 ? 0.9F : 1.0F) + 0.06F * hash(x / 2, y, seed) : 0.94F + 0.12F * hash(x / 4, y / 3, seed);
                return shade(metal, rim ? light * 1.07F : light);
            };
        }

        WheelMaker.Painter sides(int tall, int seed) {
            boolean polished = design.face() == RimDesign.Face.POLISHED;
            int metal = design.metal().raw;
            return (x, y) -> shade(polished ? metal : PRIMED, (0.82F - 0.3F * y / Math.max(1, tall)) * (0.95F + 0.07F * hash(x, y, seed)));
        }
    }

    /** One place along a spoke: how far out, how far round, how far to the side of that, and half how wide it is there. */
    private record Station(float out, double turn, float aside, float half) {
    }

    /** A spoke through {@code stations}, its front {@code sunk} below the rest. */
    private static void spoke(Rim rim, String name, float sunk, boolean ridge, double turn, Station... stations) {
        for (int i = 0; i + 1 < stations.length; i++) {
            Station from = stations[i];
            Station to = stations[i + 1];
            int wide = Math.max(2, Math.round((from.half + to.half) * FINE));
            int tall = Math.max(2, Math.round((to.out - from.out) * FINE));
            int deep = Math.max(1, Math.round(rim.thick * FINE));
            WheelMaker.Patch front = rim.m.patch(name + i, wide, tall, rim.face(wide, 11 + i));
            WheelMaker.Patch side = rim.m.patch(name + "side" + i, tall, deep, rim.sides(deep, 23));
            float x0 = rim.x(from.out) + sunk;
            float x1 = rim.x(to.out) + sunk;
            float[] a = at(x1, to.out, turn + to.turn, to.aside - to.half);
            float[] b = at(x1, to.out, turn + to.turn, to.aside + to.half);
            float[] c = at(x0, from.out, turn + from.turn, from.aside + from.half);
            float[] d = at(x0, from.out, turn + from.turn, from.aside - from.half);
            if (ridge) {
                // Down the middle of it, a crease that stands out a little.
                float up = 0.16F * rim.k;
                float[] top = at(x1 - (i + 2 == stations.length ? 0.0F : up), to.out, turn + to.turn, to.aside);
                float[] foot = at(x0 - up, from.out, turn + from.turn, from.aside);
                rim.m.face(rim.front(), 0, front, a, top, foot, d, 0.0F, 0.0F, wide / 2.0F, tall);
                rim.m.face(rim.front(), 0, front, top, b, c, foot, wide / 2.0F, 0.0F, wide, tall);
            } else {
                rim.m.face(rim.front(), 0, front, a, b, c, d);
            }
            float back = rim.thick;
            rim.m.face(rim.side(), 0, side, a, d, behind(d, back), behind(a, back));
            rim.m.face(rim.side(), 0, side, c, b, behind(b, back), behind(c, back));
            rim.m.face(rim.side(), DETAIL, rim.m.patch(name + "back" + i, wide, tall, cast(5, 0.5F)), behind(b, back), behind(a, back), behind(d, back), behind(c, back));
        }
    }

    private static float[] behind(float[] at, float much) {
        return new float[] {at[0] + much, at[1], at[2]};
    }

    /** A ring of the face, from {@code in} to {@code out}, with its own edges if they show. */
    private static void plate(Rim rim, String name, int n, float in, float out, boolean inner, boolean outer) {
        int wide = Math.max(2, Math.round((float) (2.0 * Math.PI * out / n) * FINE));
        int tall = Math.max(2, Math.round((out - in) * FINE));
        rim.m.band(rim.front(), 0, rim.m.patch(name, wide, tall, rim.face(0, 31)), n, rim.x(out), out, rim.x(in), in);
        int deep = Math.max(1, Math.round(rim.thick * FINE));
        if (inner) {
            rim.m.band(rim.side(), 0, rim.m.patch(name + "in", wide, deep, rim.sides(deep, 37)), n, rim.x(in), in, rim.x(in) + rim.thick, in);
        }
        if (outer) {
            rim.m.band(rim.side(), 0, rim.m.patch(name + "out", wide, deep, rim.sides(deep, 41)), n, rim.x(out), out, rim.x(out) + rim.thick, out);
        }
    }

    private static WheelMaker rim(RimDesign design, float r) {
        Rim rim = new Rim(design, r);
        WheelMaker m = rim.m;
        float big = rim.big;
        int n = r < 6.5F ? 12 : 16;
        hoop(rim, r, n);

        int count = design.count();
        double each = 2.0 * Math.PI / count;
        // As fat as it's drawn, but never so fat that they run together at the hub.
        float fat = Math.min(big * (0.05F + 0.024F * design.width()) * (float) Math.pow(5.0 / count, 0.3), (float) (0.92 * Math.PI * rim.hub / count));
        float root = rim.hub * 0.8F;
        float half = (root + rim.reach) / 2.0F;
        for (int i = 0; i < count; i++) {
            double turn = each * i;
            switch (design.spokes()) {
                case STRAIGHT -> spoke(rim, "spoke", 0.0F, design.width() > 1, turn, new Station(root, 0, 0, fat), new Station(half, 0, 0, fat * 0.92F), new Station(rim.reach, 0, 0, fat));
                case STAR -> spoke(rim, "spoke", 0.0F, true, turn, new Station(root, 0, 0, fat * 1.35F), new Station(half, 0, 0, fat * 0.95F), new Station(rim.reach, 0, 0, fat * 0.62F));
                case TWIN -> {
                    for (int s = -1; s <= 1; s += 2) {
                        spoke(rim, "spoke", 0.0F, false, turn, new Station(root, 0, s * fat * 0.62F, fat * 0.42F), new Station(half, 0, s * fat * 0.7F, fat * 0.42F),
                                new Station(rim.reach, 0, s * fat * 0.85F, fat * 0.46F));
                    }
                }
                case SPLIT -> {
                    float fork = root + (rim.reach - root) * 0.4F;
                    spoke(rim, "stem", 0.0F, false, turn, new Station(root, 0, 0, fat), new Station(fork + 0.25F, 0, 0, fat * 0.9F));
                    for (int s = -1; s <= 1; s += 2) {
                        spoke(rim, "fork", 0.02F, false, turn, new Station(fork, 0, s * fat * 0.45F, fat * 0.5F), new Station(rim.reach, s * each * 0.24, 0, fat * 0.55F));
                    }
                }
                case MESH -> {
                    for (int s = -1; s <= 1; s += 2) {
                        spoke(rim, "spoke" + s, s < 0 ? 0.0F : 0.12F * rim.k, false, turn, new Station(root, -s * each * 0.42, 0, fat * 0.46F), new Station(half, 0, 0, fat * 0.44F),
                                new Station(rim.reach, s * each * 0.34, 0, fat * 0.46F));
                    }
                }
                case TURBINE -> spoke(rim, "spoke", 0.0F, false, turn, new Station(root, 0, 0, fat * 1.1F), new Station(root + (half - root) * 0.7F, each * 0.18, 0, fat),
                        new Station(half + (rim.reach - half) * 0.35F, each * 0.5, 0, fat * 0.9F), new Station(rim.reach, each * 1.05, 0, fat * 0.8F));
                case HOLES -> spoke(rim, "web", 0.0F, false, turn, new Station(big * 0.47F, 0, 0, (float) (Math.PI * big * 0.47F / count) * (0.36F + 0.11F * design.width())),
                        new Station(big * 0.8F, 0, 0, (float) (Math.PI * big * 0.8F / count) * (0.36F + 0.11F * design.width())));
                case FAN -> {
                    for (int j = 0; j < 2; j++) {
                        spoke(rim, "vane", 0.0F, false, turn + each * j / 2.0, new Station(big * 0.4F, 0, 0, fat * 0.42F), new Station(big * 0.66F, each * 0.1, 0, fat * 0.42F),
                                new Station(rim.reach, each * 0.3, 0, fat * 0.42F));
                    }
                }
                case DISH -> {
                    // A dimple pressed into it for each, near the edge.
                    float x = rim.x(big * 0.72F) - 0.05F;
                    float e = big * (0.05F + 0.012F * design.width());
                    m.face(rim.front(), DETAIL, m.patch("dimple", e * 2 * FINE, e * 3 * FINE, (u, v) -> shade(design.face() == RimDesign.Face.PAINTED ? PRIMED : design.metal().shine, v < 2 ? 0.55F : 0.72F)),
                            at(x, big * 0.72F + e * 1.5F, turn, -e), at(x, big * 0.72F + e * 1.5F, turn, e), at(x, big * 0.72F - e * 1.5F, turn, e), at(x, big * 0.72F - e * 1.5F, turn, -e));
                }
            }
        }
        int round = Math.max(n, count * 2 > 20 ? count : count * 2);
        switch (design.spokes()) {
            case HOLES -> {
                plate(rim, "inner", round, root, big * 0.49F, false, true);
                plate(rim, "outer", round, big * 0.78F, rim.reach, true, false);
            }
            case DISH -> {
                plate(rim, "inner", n, root, big * 0.6F, false, false);
                plate(rim, "outer", n, big * 0.6F, rim.reach, false, false);
            }
            case FAN -> plate(rim, "inner", n, root, big * 0.42F, false, true);
            default -> {
            }
        }
        middle(rim);
        return m;
    }

    /** What the tire sits on, and the edge of it. */
    private static void hoop(Rim rim, float r, int n) {
        RimDesign design = rim.design;
        WheelMaker m = rim.m;
        float in = rim.big - 0.3F * Math.min(1.4F, rim.k);
        float out = rim.big + 0.05F;
        float flat = (float) (2.0 * Math.PI * out / n) * FINE;
        boolean shiny = design.lip() == RimDesign.Lip.POLISHED;
        int shine = design.metal().shine;
        float lip = Math.max(0.1F, rim.edge + 0.05F + rim.half);
        // In front of the face, where it shows; and behind it, where it's dark, and darker further in.
        m.band(shiny ? TRIM : BODY, 0, m.patch("lip", flat, lip * FINE, shiny ? (x, y) -> shade(shine, (y % 3 == 0 ? 1.05F : 0.9F) + 0.05F * hash(x, y, 3)) : cast(3, 0.82F)), n, -rim.half, in, rim.edge + 0.05F, in);
        float deep = rim.half - rim.edge;
        m.band(BODY, 0, m.patch("barrel", flat, deep * FINE, (x, y) -> shade(PRIMED, (0.62F - 0.36F * y / (deep * FINE)) * (0.94F + 0.08F * hash(x, y, 7)))), n, rim.edge, in, rim.half, in);
        m.band(shiny ? TRIM : BODY, 0, m.patch("edge", flat, Math.max(1.0F, (out - in) * FINE), shiny ? metal(shine, 9, 1.08F) : cast(9, 1.0F)), n, -rim.half, out, -rim.half, in);
        m.band(BODY, 0, m.patch("outside", flat, rim.half * 2.0F * FINE, (x, y) -> shade(PRIMED, (y < 2 || y > rim.half * 2.0F * FINE - 3 ? 0.9F : 0.66F) * (0.94F + 0.08F * hash(x, y, 8)))), n, rim.half, out,
                -rim.half, out);
        m.band(BODY, DETAIL, m.patch("rear", flat, Math.max(1.0F, (out - in) * FINE), cast(10, 0.7F)), n, rim.half, in, rim.half, out);
        if (design.lip() == RimDesign.Lip.BEADLOCK) {
            // A ring as big as the tire's edge, with a bolt at every corner of it.
            float x = -rim.half - 0.34F * rim.k;
            float wide = rim.big + 0.42F * rim.k;
            float hole = rim.big - 0.34F * rim.k;
            int color = 0xFF000000 | design.accent().getTextureDiffuseColor();
            float tall = (wide - hole) * FINE;
            m.band(TRIM, 0, m.patch("bead", flat, tall, (u, v) -> shade(color, (v == 0 || v >= tall - 1 ? 1.12F : 0.95F) + 0.05F * hash(u, v, 13))), n, x, wide, x, hole);
            m.band(TRIM, 0, m.patch("beadside", flat, 0.4F * rim.k * FINE, (u, v) -> shade(color, 0.72F)), n, x, wide, x + 0.4F * rim.k, wide);
            m.band(TRIM, 0, m.patch("beadin", flat, 0.4F * rim.k * FINE, (u, v) -> shade(color, 0.6F)), n, x, hole, x + 0.4F * rim.k, hole);
            float e = 0.14F * rim.k;
            for (int i = 0; i < n; i++) {
                m.peg(TRIM, DETAIL, m.patch("bolt", 2, 2, (u, v) -> shade(0xDADDE3, u == 0 && v == 0 ? 1.1F : 0.92F)), m.patch("boltside", 2, 1, (u, v) -> shade(0x9A9DA5, 0.85F)),
                        x - 0.2F * rim.k, x, (wide + hole) / 2.0F, 2.0 * Math.PI * (i + 0.5) / n, e, e);
            }
        }
    }

    /** The hub, and what's on it. */
    private static void middle(Rim rim) {
        RimDesign design = rim.design;
        WheelMaker m = rim.m;
        float k = rim.k;
        int accent = 0xFF000000 | design.accent().getTextureDiffuseColor();
        float x = rim.middle - 0.03F;
        drum(rim, "hub", rim.front(), 10, x, rim.hub, 0.0F, x + rim.thick + 0.5F * k, rim.hub, rim.face(0, 51), rim.sides(6, 53));
        int nuts = design.count() < 4 ? 3 : design.count() % 4 == 0 ? 4 : 5;
        float e = 0.13F * k;
        if (design.cap() != RimDesign.Cap.CENTER_LOCK && design.cap() != RimDesign.Cap.KNOCK_OFF) {
            float out = rim.hub * (design.cap() == RimDesign.Cap.LUGS ? 0.66F : 0.8F);
            for (int i = 0; i < nuts; i++) {
                m.peg(TRIM, DETAIL, m.patch("nut", 2, 2, (u, v) -> shade(0xD8DBE2, u == 0 && v == 0 ? 1.12F : 0.9F)), m.patch("nutside", 2, 1, (u, v) -> shade(0x8E9199, 0.85F)),
                        x - 0.2F * k, x, out, 2.0 * Math.PI * (i + 0.5) / nuts, e, e);
            }
        }
        switch (design.cap()) {
            case LUGS -> drum(rim, "bore", TRIM, 8, x - 0.08F * k, rim.hub * 0.36F, 0.0F, x, rim.hub * 0.36F, (u, v) -> shade(v < 2 ? accent : 0xFF26282C, 0.95F), (u, v) -> shade(accent, 0.7F));
            case FLAT -> {
                float wide = rim.hub * 0.58F;
                drum(rim, "cap", TRIM, 10, x - 0.32F * k, wide * 0.92F, 0.0F, x, wide, (u, v) -> shade(accent, (v < 1 ? 1.12F : 0.96F) + 0.04F * hash(u, v, 61)), (u, v) -> shade(design.metal().shine, 0.85F));
            }
            case BULLET -> {
                float wide = rim.hub * 0.62F;
                WheelMaker.Painter chrome = (u, v) -> shade(design.metal().shine, 1.05F - 0.12F * v + 0.05F * hash(u, v, 63));
                drum(rim, "bullet", TRIM, 10, x - 0.5F * k, wide * 0.86F, wide * 0.5F, x, wide, chrome, chrome);
                drum(rim, "point", TRIM, 10, x - 1.0F * k, wide * 0.5F, 0.0F, x - 0.5F * k, wide * 0.52F, (u, v) -> shade(accent, 1.0F), chrome);
            }
            case KNOCK_OFF -> {
                WheelMaker.Painter nut = (u, v) -> shade(accent, 0.94F + 0.08F * hash(u, v, 65));
                drum(rim, "nutbase", TRIM, 8, x - 0.4F * k, rim.hub * 0.4F, 0.0F, x, rim.hub * 0.5F, nut, (u, v) -> shade(accent, 0.72F));
                for (int i = 0; i < 3; i++) {
                    m.peg(TRIM, 0, m.patch("ear", 3, 6, (u, v) -> shade(accent, v < 1 ? 1.15F : 0.98F)), m.patch("earside", 3, 2, (u, v) -> shade(accent, 0.68F)), x - 0.55F * k, x - 0.2F * k,
                            rim.hub * 0.5F, 2.0 * Math.PI * i / 3, rim.hub * 0.13F, rim.hub * 0.42F);
                }
            }
            case CENTER_LOCK -> {
                drum(rim, "lock", TRIM, 6, x - 0.42F * k, rim.hub * 0.56F, 0.0F, x, rim.hub * 0.6F, (u, v) -> shade(v > 4 ? 0xFF1E2023 : accent, 0.98F), (u, v) -> shade(accent, 0.75F));
            }
        }
    }

    /** A flat-ended drum about the axle, {@code n} flats round: its end from {@code out} in to {@code hole}, and its side back to {@code wide} at {@code x1}. */
    private static void drum(Rim rim, String name, int bone, int n, float x0, float out, float hole, float x1, float wide, WheelMaker.Painter end, WheelMaker.Painter side) {
        float flat = (float) (2.0 * Math.PI * out / n) * FINE;
        rim.m.band(bone, 0, rim.m.patch(name, flat, Math.max(2.0F, (out - hole) * FINE), end), n, x0, out, x0, hole);
        rim.m.band(bone, 0, rim.m.patch(name + "side", flat, Math.max(1.0F, (x1 - x0) * FINE), side), n, x0, out, x1, wide);
    }

    // ---------------------------------------------------------------- tires

    private static final int RUBBER = 0x25262A;

    /** How many times its pattern goes round a tire, and how many flats it's made of for each. */
    private static int[] rounds(float r) {
        return r < 6.5F ? new int[] {8, 2} : r < 7.5F ? new int[] {9, 2} : r < 10.0F ? new int[] {10, 2} : new int[] {9, 3};
    }

    private static WheelMaker tire(TireDesign design, float r) {
        WheelMaker m = new WheelMaker();
        TreadPattern tread = design.tread();
        float q = (float) Math.pow(r / 6.0F, 0.7);
        float half = tread(r) * design.wide() / 2.0F;
        float deep = (design.depth() == TireDesign.Depth.SHALLOW ? 0.16F : design.depth() == TireDesign.Depth.DEEP ? 0.55F : 0.32F) * q;
        float top = r + (design.depth() == TireDesign.Depth.DEEP ? 0.12F * q : 0.0F);
        float flat = half - 0.3F * q;
        float shoulder = r - deep - 0.42F * q;
        int[] rounds = rounds(r);
        int n = rounds[0] * rounds[1];
        int size = TreadPattern.SIZE;
        // Two texels to a square, so there's grain in the rubber: the bottom of the grooves, a slice or two through the blocks, and their tops.
        int fine = 2;
        WheelMaker.Patch floor = m.patch("floor", 8, 8, (x, y) -> shade(0x131416, 0.9F + 0.2F * hash(x, y, 71)));
        WheelMaker.Patch walls = m.patch("walls", size * fine, size * fine, (x, y) -> tread.is(x / fine, y / fine) ? shade(RUBBER, 0.62F + 0.06F * hash(x, y, 73)) : 0);
        WheelMaker.Patch tops = m.patch("tops", size * fine, size * fine, (x, y) -> {
            int cx = x / fine;
            int cy = y / fine;
            if (!tread.is(cx, cy)) {
                return 0;
            }
            if (design.studs() && x % fine == 0 && y % fine == 0 && (cx * 5 + cy * 3) % 11 == 0 && cx > 1 && cx < size - 2) {
                return 0xFFE6E8EE;
            }
            // Worn a little lighter along the edges of each block.
            boolean edge = x % fine == 0 && cx > 0 && !tread.is(cx - 1, cy) || y % fine == 0 && !tread.is(cx, cy - 1);
            return shade(RUBBER, (edge ? 1.5F : 1.16F) + 0.16F * hash(x, y, 77));
        });
        int slices = design.depth().ordinal();
        for (int i = 0; i < n; i++) {
            double from = 2.0 * Math.PI * i / n;
            double to = 2.0 * Math.PI * (i + 1) / n;
            float v0 = (float) (i % rounds[1]) / rounds[1] * size * fine;
            float v1 = v0 + (float) size * fine / rounds[1];
            strip(m, floor, -flat, flat, top - deep, from, to, 0.0F, 8.0F, 8.0F);
            for (int j = 1; j <= slices; j++) {
                strip(m, walls, -flat, flat, top - deep * j / (slices + 1), from, to, v0, v1, size * fine);
            }
            strip(m, tops, -flat, flat, top, from, to, v0, v1, size * fine);
            // Over the shoulders, where the grooves at the edge come out.
            for (int s = -1; s <= 1; s += 2) {
                boolean left = s < 0;
                int column = left ? 0 : size - 1;
                WheelMaker.Patch notched = m.patch("shoulder" + s, 4, size * fine, (x, y) -> x < 3 && !tread.is(column, y / fine) ? 0 : shade(RUBBER, (x == 0 ? 1.12F : 0.98F) + 0.12F * hash(x, y, 79)));
                m.face(TRIM, 0, notched, at(s * flat, top, from), at(s * half, shoulder, from), at(s * half, shoulder, to), at(s * flat, top, to), 0.0F, v0, 4.0F, v1);
                m.face(TRIM, 0, floor, at(s * flat, top - deep, from), at(s * (half - 0.04F), shoulder, from), at(s * (half - 0.04F), shoulder, to), at(s * flat, top - deep, to), 0.0F, 0.0F, 2.0F, 8.0F);
            }
        }
        wall(m, design, r, half, shoulder, n);
        return m;
    }

    private static void strip(WheelMaker m, WheelMaker.Patch patch, float x0, float x1, float out, double from, double to, float v0, float v1, float wide) {
        m.face(TRIM, 0, patch, at(x0, out, from), at(x1, out, from), at(x1, out, to), at(x0, out, to), 0.0F, v0, wide, v1);
    }

    /** The side of it that shows, unrolled, with whatever's written on it; and the other, with nothing. */
    private static void wall(WheelMaker m, TireDesign design, float r, float half, float shoulder, int n) {
        float rim = design.size().rim(r) - 0.1F;
        float fine = r > 10.0F ? 6.0F : 12.0F; // (finer than the rest of it, to be read)
        int tall = Math.max(3, Math.round((shoulder - rim) * fine));
        int round = Math.round((float) (Math.PI * (shoulder + rim)) * fine / 2.0F) * 2;
        String text = design.name().isEmpty() ? design.wall() == TireDesign.Wall.PLAIN || design.wall() == TireDesign.Wall.WHITEWALL ? "" : "HANDMADE" : design.name();
        // As big as there's room for, twice round.
        int wide = WheelLetters.width(text);
        int big = Math.max(1, Math.min(Math.round(tall * 0.62F / WheelLetters.HEIGHT), (int) (round * 0.45F / Math.max(1, wide))));
        int from = Math.max(0, (tall - big * WheelLetters.HEIGHT) / 2);
        int start = round / 4 - wide * big / 2;
        TireDesign.Wall wall = design.wall();
        WheelMaker.Patch side = m.patch("side", round, tall, (x, y) -> {
            float t = (float) y / tall; // 0 at the tread
            int along = x % (round / 2);
            if (along >= start && y >= from && WheelLetters.is(text, (along - start) / big, (y - from) / big)) {
                return shade(wall.letters, 0.97F + 0.05F * hash(x, y, 83));
            }
            if (wall == TireDesign.Wall.WHITEWALL ? t > 0.34F && t < 0.8F && text.isEmpty() || t > 0.68F && t < 0.94F && !text.isEmpty() : wall.band != 0 && t > 0.8F && t < 0.9F) {
                return shade(wall.band, 0.98F + 0.04F * hash(x, y, 85));
            }
            // It bulges in the middle, and has a rib where it meets the rim.
            float light = 0.86F + 0.26F * smooth(0.0F, 0.35F, t) - 0.2F * smooth(0.6F, 1.0F, t);
            return shade(RUBBER, (Math.abs(t - 0.9F) < 0.05F ? light * 0.75F : light) * (0.97F + 0.07F * hash(x, y, 87)));
        });
        int flats = n * 2;
        float bulge = half + 0.05F;
        for (int i = 0; i < flats; i++) {
            double a = 2.0 * Math.PI * i / flats;
            double b = 2.0 * Math.PI * (i + 1) / flats;
            m.face(TRIM, 0, side, at(-half, shoulder, a), at(-half, shoulder, b), at(-bulge + 0.2F, rim, b), at(-bulge + 0.2F, rim, a), (float) round * i / flats, 0.0F, (float) round * (i + 1) / flats, tall);
        }
        m.band(TRIM, 0, m.patch("inside", 6, 8, (x, y) -> shade(RUBBER, 0.9F - 0.03F * y + 0.06F * hash(x, y, 89))), n, half, rim, half, shoulder);
    }
}
