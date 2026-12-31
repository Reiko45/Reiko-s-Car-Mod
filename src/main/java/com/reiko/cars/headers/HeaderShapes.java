package com.reiko.cars.headers;

import static com.reiko.cars.wheels.WheelMaker.BODY;
import static com.reiko.cars.wheels.WheelMaker.DETAIL;
import static com.reiko.cars.wheels.WheelMaker.TRIM;
import static com.reiko.cars.wheels.WheelMaker.hash;
import static com.reiko.cars.wheels.WheelMaker.mix;
import static com.reiko.cars.wheels.WheelMaker.shade;
import static com.reiko.cars.wheels.WheelMaker.smooth;

import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.headers.HeaderDesign.Finish;
import com.reiko.cars.headers.HeaderDesign.Metal;
import com.reiko.cars.headers.HeaderRoute.Pipe;
import com.reiko.cars.wheels.WheelMaker;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What headers of people's own look like: every pipe bent the way it was drawn, with a weld where each bend starts and stops, and the colors that heat leaves. On a
 * car they're made to fit the engine that's in it and wherever its exhaust or its turbos are, with a pipe under the engine if there's only one of those for both sides.
 *
 * <p>All in model pixels from the engine's foot, as {@link com.reiko.cars.custom.TurboShapes} is: x to its right, y up, z to its back.
 */
public final class HeaderShapes {
    /** One side of the engine they were drawn on, and nothing else: what's on a shelf, or in somebody's hand. */
    public static final String MODEL = "one";
    /** Which sides of an engine an exhaust's on. */
    public static final int RIGHT = 1;
    public static final int LEFT = 2;
    private static final int KEPT = 90;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    /** Texels to each of the model's pixels. */
    private static final float FINE = 6.0F;
    private static final int SIDES = 8;
    /** How wide the pipe is that goes on from where they're joined, half of it; and how low it can go under an engine. */
    private static final float OUT = 0.56F;
    private static final float UNDER = -0.62F;
    /** What paint goes over. */
    private static final int PRIMED = 0xECECEE;
    private static final int STEEL = 0xA6AAB2;

    private HeaderShapes() {
    }

    /** One turbo there is on a car: where it stands on what leads up to it, where the exhaust comes out of it, and whether it's on the engine's left. */
    public record Mount(float[] foot, float[] tail, boolean left) {
    }

    /**
     * What they're to fit.
     *
     * @param family the engine
     * @param exhaust which sides there's an exhaust on: {@link #RIGHT}, {@link #LEFT}, both or neither
     * @param back whether that goes the way the engine's front looks, as in a car with its engine in the back, turned round
     * @param mounts the turbos there are, for headers that lead up to those
     */
    public record Fit(String family, int exhaust, boolean back, List<Mount> mounts) {
        /** All of it as a word, which {@link PartMesh#of} is asked for the shape by. */
        String model() {
            StringBuilder out = new StringBuilder(family).append('.').append(exhaust).append('.').append(back ? 1 : 0);
            for (Mount mount : mounts) {
                out.append('.').append(mount.left ? 1 : 0);
                for (float[] at : new float[][] {mount.foot, mount.tail}) {
                    for (float one : at) {
                        out.append('.').append(Math.round(one * 32.0F));
                    }
                }
            }
            return out.toString();
        }

        @Nullable
        static Fit of(String model) {
            String[] all = model.split("\\.");
            if (all.length < 3 || (all.length - 3) % 7 != 0) {
                return null;
            }
            try {
                List<Mount> mounts = new ArrayList<>();
                for (int i = 3; i < all.length; i += 7) {
                    float[][] at = new float[2][3];
                    for (int k = 0; k < 6; k++) {
                        at[k / 3][k % 3] = Integer.parseInt(all[i + 1 + k]) / 32.0F;
                    }
                    mounts.add(new Mount(at[0], at[1], all[i].equals("1")));
                }
                return new Fit(all[0], Integer.parseInt(all[1]), all[2].equals("1"), List.copyOf(mounts));
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of, for the engine and all that {@code model} says. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                HeaderDesign design = HeaderDesign.of(shape.substring(shape.indexOf('#') + 1));
                mesh = new Maker(design == null ? HeaderDesign.PLAIN : design).make(Fit.of(model)).make(shape, model);
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    /** {@code shape}, made to {@code fit}. */
    public static PartMesh of(String shape, Fit fit) {
        return of(shape, fit.model());
    }

    /** How brightly a face with {@code tag} glows when they're as hot as they get, 0 to 1. */
    public static float shines(int tag) {
        return (tag & 15) / 15.0F;
    }

    // ---- making them ----

    /** Some that are being made. */
    private static final class Maker {
        private final HeaderDesign design;
        private final HeaderPlan plan;
        private final float r;
        private final WheelMaker m = new WheelMaker();
        /** Whether what's being made is on the engine's left, a mirror's image of the right; and whether it's the other way round, back to front. */
        private boolean left;
        private boolean turned;

        private Maker(HeaderDesign design) {
            this.design = design;
            this.plan = design.plan();
            this.r = plan.radius();
        }

        private WheelMaker make(@Nullable Fit fit) {
            Flank flank = fit == null ? Flank.of(plan.layout()) : Flank.of(fit.family);
            if (flank.layout != plan.layout()) {
                flank = Flank.of(plan.layout());
            }
            if (fit == null) {
                bank(new HeaderRoute(plan, flank, flank.outlet(plan.turbo())), !plan.turbo());
            } else if (plan.turbo()) {
                turbos(flank, fit);
            } else {
                boolean both = plan.layout().banks > 1;
                int on = both ? RIGHT | LEFT : RIGHT;
                turned = fit.back;
                HeaderRoute route = new HeaderRoute(plan, flank, flank.outlet(false));
                for (int side = 0; side < plan.layout().banks; side++) {
                    left = side == 1;
                    bank(route, fit.exhaust == 0);
                }
                // From one side to the other, if there's more of one than of the other.
                left = false;
                if (fit.exhaust != 0 && fit.exhaust != on) {
                    left = both ? fit.exhaust == RIGHT : false;
                    across(route.outlet);
                }
                left = false;
            }
            return m;
        }

        // ---- one side of them ----

        private void bank(HeaderRoute route, boolean open) {
            flange(route.flank);
            for (int i = 0; i < route.pipes.size(); i++) {
                pipe(route.pipes.get(i), i);
            }
            joint(route, open);
        }

        /** The plates they're bolted on by. */
        private void flange(Flank flank) {
            WheelMaker.Patch face = m.patch("flange", 8, 8, (x, y) -> {
                boolean edge = x == 0 || y == 0 || x == 7 || y == 7;
                return shade(STEEL, (edge ? 1.08F : 0.86F) + 0.08F * hash(x, y, 3));
            });
            WheelMaker.Patch side = m.patch("flangeside", 8, 2, (x, y) -> shade(STEEL, 0.62F + 0.08F * hash(x, y, 5)));
            WheelMaker.Patch bolt = m.patch("bolt", 3, 3, (x, y) -> shade(0xD9C48A, x == 1 && y == 1 ? 0.7F : 1.0F));
            WheelMaker.Patch boltside = m.patch("boltside", 3, 2, (x, y) -> shade(0x9C8A5C, 0.8F));
            float[] out = {flank.outX, flank.outY, 0.0F};
            float[] up = {-flank.outY, flank.outX, 0.0F};
            float[] along = {0.0F, 0.0F, 1.0F};
            float half = Math.min(r + 0.24F, flank.ports.length < 2 ? 9.0F : (flank.ports[1] - flank.ports[0]) * 0.46F);
            m.tag(0);
            for (int i = 0; i < flank.ports.length; i++) {
                float[] at = {flank.portX, flank.portY, flank.ports[i]};
                slab(TRIM, 0, face, side, at, out, up, along, 0.0F, 0.16F, r + 0.2F, half);
                for (int s = -1; s <= 1; s += 2) {
                    slab(TRIM, DETAIL, bolt, boltside, HeaderRoute.along(at, up, s * (r + 0.12F)), out, up, along, 0.16F, 0.3F, 0.1F, 0.1F);
                }
                if (i > 0) { // (a strip between it and the last one, so it can't warp)
                    float[] mid = {flank.portX, flank.portY, (flank.ports[i] + flank.ports[i - 1]) / 2.0F};
                    slab(TRIM, DETAIL, side, side, mid, out, up, along, 0.0F, 0.1F, 0.18F, (flank.ports[i] - flank.ports[i - 1]) / 2.0F - half + 0.01F);
                }
            }
        }

        /** A flat piece looking {@code out}, from {@code from} to {@code to} that way, {@code tall} up and down and {@code wide} along, from its middle. */
        private void slab(int bone, int flags, WheelMaker.Patch face, WheelMaker.Patch side, float[] at, float[] out, float[] up, float[] along, float from, float to, float tall, float wide) {
            float[][] front = new float[4][];
            float[][] back = new float[4][];
            for (int i = 0; i < 4; i++) {
                float a = i == 0 || i == 3 ? -wide : wide;
                float b = i < 2 ? tall : -tall;
                float[] p = HeaderRoute.along(HeaderRoute.along(at, along, a), up, b);
                front[i] = HeaderRoute.along(p, out, to);
                back[i] = HeaderRoute.along(p, out, from);
            }
            quad(bone, flags, face, front[0], front[1], front[2], front[3], 0, 0, face.width, face.height, out);
            for (int i = 0; i < 4; i++) {
                int j = (i + 1) % 4;
                float[] looks = i == 0 ? up : i == 1 ? along : i == 2 ? HeaderRoute.times(up, -1.0F) : HeaderRoute.times(along, -1.0F);
                quad(bone, flags, side, front[i], front[j], back[j], back[i], 0, 0, side.width, side.height, looks);
            }
        }

        /** A pipe, from its port to where it's joined to the others. */
        private void pipe(Pipe pipe, int number) {
            float[][] way = pipe.way();
            float[] along = lengths(way);
            float whole = along[along.length - 1];
            tube(way, r, r, skin("pipe" + number, whole, seams(pipe, along), 1.0F, 0.42F), 0.0F, s -> Math.round(15.0F - 9.0F * s));
            if (design.finish() == Finish.WRAP) {
                // (The tape's held by a steel tie at each end.)
                tie(way[0], way[1], 0.34F);
                tie(way[way.length - 1], way[way.length - 2], 0.2F);
            }
        }

        private void tie(float[] at, float[] to, float far) {
            float[] on = HeaderRoute.unit(HeaderRoute.minus(to, at));
            band(HeaderRoute.along(at, on, far), HeaderRoute.along(at, on, far + 0.2F), r + 0.09F, "tie", 0xC9CDD4, DETAIL);
        }

        /** How far along {@code way} it is to each place on it. */
        private static float[] lengths(float[][] way) {
            float[] out = new float[way.length];
            for (int i = 1; i < way.length; i++) {
                out[i] = out[i - 1] + HeaderRoute.size(HeaderRoute.minus(way[i], way[i - 1]));
            }
            return out;
        }

        /** Where the welds are along a pipe: at the ends of its longest straight pieces. */
        private static List<Float> seams(Pipe pipe, float[] along) {
            List<Float> out = new ArrayList<>();
            for (int i = 1; i < along.length; i++) {
                if (along[i] - along[i - 1] > 0.7F) {
                    for (float at : new float[] {along[i - 1], along[i]}) {
                        if (at > 0.4F && at < along[along.length - 1] - 0.4F && (out.isEmpty() || at - out.getLast() > 0.5F)) {
                            out.add(at);
                        }
                    }
                }
            }
            return out;
        }

        // ---- where they're joined ----

        private void joint(HeaderRoute route, boolean open) {
            int n = route.pipes.size();
            float[] axis = route.axis;
            float whole = plan.joint();
            float out = outlet();
            List<Float> none = List.of();
            if (plan.pairs()) {
                // Two at a time (or three), and those two again.
                float first = whole * 0.32F;
                float on = whole * 0.56F;
                float last = whole * 0.84F;
                float more = r * 1.24F;
                int half = n / 2;
                WheelMaker.Patch merge = skin("merge", first, none, 0.4F, 0.36F);
                WheelMaker.Patch second = skin("second", on - first, List.of((on - first) * 0.5F), 0.36F, 0.34F);
                WheelMaker.Patch end = skin("mergeend", last - on, none, 0.34F, 0.3F);
                for (int side = 0; side < 2; side++) {
                    float[] mid = {0, 0, 0};
                    for (int seat = side * half; seat < (side + 1) * half; seat++) {
                        float[] slot = HeaderRoute.slot(n, seat, r);
                        mid = new float[] {mid[0] + slot[0] / half, mid[1] + slot[1] / half, 0};
                    }
                    float[] middle = HeaderRoute.along(HeaderRoute.along(route.inlet, route.across, mid[0]), route.up, mid[1] * (more / r));
                    for (int seat = side * half; seat < (side + 1) * half; seat++) {
                        tube(new float[][] {seat(route, seat), HeaderRoute.along(middle, axis, first)}, r, more, merge, 0.0F, s -> 5);
                    }
                    tube(new float[][] {HeaderRoute.along(middle, axis, first), HeaderRoute.along(middle, axis, on)}, more, more, second, 0.0F, s -> 4);
                    tube(new float[][] {HeaderRoute.along(middle, axis, on), HeaderRoute.along(route.inlet, axis, last)}, more, out, end, 0.0F, s -> 4);
                }
                tail(route, last, out, open);
                return;
            }
            float last = whole * 0.66F;
            WheelMaker.Patch merge = skin("merge", last, none, 0.4F, 0.3F);
            for (int seat = 0; seat < n; seat++) {
                tube(new float[][] {seat(route, seat), HeaderRoute.along(route.inlet, axis, last)}, r, out, merge, 0.0F, s -> Math.round(6.0F - 2.0F * s));
            }
            tail(route, last, out, open);
        }

        private float outlet() {
            return Math.max(OUT, r * 1.3F);
        }

        private float[] seat(HeaderRoute route, int seat) {
            float[] slot = HeaderRoute.slot(route.pipes.size(), seat, r);
            return HeaderRoute.along(HeaderRoute.along(route.inlet, route.across, slot[0]), route.up, slot[1]);
        }

        /** The last of what they're joined up in: one round pipe, and what it's clamped on by. */
        private void tail(HeaderRoute route, float from, float out, boolean open) {
            float[] a = HeaderRoute.along(route.inlet, route.axis, from);
            float long_ = plan.joint() - from;
            tube(new float[][] {a, route.outlet}, out, out, skin("tail", long_, List.of(0.06F), 0.3F, 0.26F), 0.0F, s -> 3);
            band(HeaderRoute.along(route.outlet, route.axis, -0.24F), route.outlet, out + 0.2F, "ring", STEEL, 0);
            if (open) {
                hole(HeaderRoute.along(route.outlet, route.axis, 0.012F), route.axis, out - 0.06F);
            }
            // The sensor in it that smells what's been burnt, and its wire.
            float[] side = HeaderRoute.along(HeaderRoute.along(a, route.axis, long_ * 0.35F), route.up, out);
            band(side, HeaderRoute.along(side, route.up, 0.34F), 0.17F, "sensor", 0xB79A54, DETAIL);
            band(HeaderRoute.along(side, route.up, 0.34F), HeaderRoute.along(side, route.up, 0.62F), 0.11F, "wire", 0x2A2C31, DETAIL);
        }

        /** The dark inside of an open end. */
        private void hole(float[] at, float[] axis, float wide) {
            WheelMaker.Patch dark = m.patch("hole", 4, 4, (x, y) -> shade(0x18191C, 0.9F + 0.3F * hash(x, y, 41)));
            float[] up = Math.abs(axis[1]) > 0.9F ? new float[] {1, 0, 0} : new float[] {0, 1, 0};
            float[] side = cross(up, axis);
            for (int i = 0; i < SIDES; i += 2) {
                float[][] p = new float[3][];
                for (int k = 0; k < 3; k++) {
                    double turn = 2.0 * Math.PI * (i + k) / SIDES;
                    p[k] = HeaderRoute.along(HeaderRoute.along(at, side, wide * (float) Math.sin(turn)), up, wide * (float) Math.cos(turn));
                }
                quad(TRIM, 0, dark, at, p[0], p[1], p[2], 0, 0, 4, 4, axis);
            }
        }

        // ---- from there on ----

        /** From this side's outlet to the exhaust on the other: down, under the gearbox, and into that a little further back. */
        private void across(float[] from) {
            float x = from[0];
            float[][] corners = {from, {x, from[1], from[2] + 0.8F}, {x - 1.4F, UNDER, from[2] + 1.9F}, {1.4F - x, UNDER, from[2] + 1.9F}, {-x, from[1], from[2] + 3.0F}, {-x, from[1], from[2] + 3.8F}};
            run("across", corners, OUT * 0.94F, 0.24F, 0.2F, 2);
        }

        /** A plain pipe that goes by {@code corners}. */
        private void run(String name, float[][] corners, float wide, float hot, float cold, int glows) {
            Pipe pipe = HeaderRoute.bent(corners, wide * 2.0F);
            float[] along = lengths(pipe.way());
            tube(pipe.way(), wide, wide, skin(name, along[along.length - 1], seams(pipe, along), hot, cold), 0.0F, s -> glows);
        }

        /** Up to whatever turbos there are, and out of them down to where the exhaust begins. */
        private void turbos(Flank flank, Fit fit) {
            List<Mount> rights = fit.mounts.stream().filter(mount -> !mount.left).toList();
            List<Mount> lefts = fit.mounts.stream().filter(Mount::left).toList();
            boolean both = plan.layout().banks > 1;
            Mount first = rights.isEmpty() ? new Mount(flank.turbo(), new float[] {flank.side + 1.7F, flank.port + 0.2F, 2.6F}, false) : rights.getLast();
            // Where one's collector goes straight up into a turbo; with two on that side, they go up either side of it.
            float[] foot = first.foot.clone();
            boolean split = rights.size() > 1;
            if (split) {
                foot[1] -= 0.75F;
                foot[2] = flank.turbo()[2];
            }
            HeaderRoute right = new HeaderRoute(plan, flank, foot);
            bank(right, false);
            if (split) {
                float[] a = rights.getFirst().foot;
                float[] b = rights.getLast().foot;
                float y = foot[1] + 0.1F;
                run("log", new float[][] {a, {a[0], y, a[2]}, {foot[0], y, foot[2]}, {b[0], y, b[2]}, b}, OUT * 0.92F, 0.34F, 0.34F, 4);
            }
            if (both) {
                left = true;
                if (!lefts.isEmpty()) {
                    float[] at = lefts.getFirst().foot;
                    bank(new HeaderRoute(plan, flank, new float[] {-at[0], at[1], at[2]}), false);
                } else {
                    // Over the top of its own collector, and under the engine to the other one's.
                    HeaderRoute own = new HeaderRoute(plan, flank, new float[] {foot[0], foot[1] - 0.35F, foot[2]});
                    bank(own, false);
                    float[] from = own.outlet;
                    float x = from[0];
                    float over = Math.max(from[1] + 1.0F, 2.2F);
                    run("across", new float[][] {from, {x, over, from[2]}, {x, over, from[2] + 1.6F}, {x - 0.9F, UNDER, from[2] + 2.6F}, {0.9F - x, UNDER, from[2] + 2.6F},
                        {-x, from[1] - 0.5F, from[2] + 1.2F}, {-x, from[1] - 0.2F, from[2] + 0.2F}}, OUT * 0.88F, 0.34F, 0.3F, 4);
                }
                left = false;
            }
            // And down out of the back of each.
            int ends = 0;
            float back = fit.back ? -1.0F : 1.0F;
            for (Mount mount : fit.mounts) {
                left = mount.left;
                float[] tail = {Math.abs(mount.tail[0]), mount.tail[1], mount.tail[2]};
                float[] end = {Flank.EXHAUST_X, Flank.EXHAUST_Y, back * Flank.EXHAUST_Z};
                boolean front = split && mount == rights.getFirst();
                float x = front ? Math.min(Flank.WIDEST, tail[0] + 1.5F) : tail[0];
                float[][] corners = front ? new float[][] {tail, {x, tail[1] - 0.3F, tail[2] + 0.9F}, {x, 0.4F, tail[2] + 1.6F}, {end[0] + 0.3F, end[1], end[2] - back * 1.4F}, end}
                        : fit.back ? new float[][] {tail, {x, tail[1], tail[2] + 1.0F}, {Math.max(x, 6.2F), 0.2F, tail[2] + 0.9F}, {end[0], end[1], end[2] + 1.6F}, end}
                        : new float[][] {tail, {x, tail[1], tail[2] + 1.1F}, {end[0], end[1], end[2] - 1.1F}, end};
                run(front ? "downfront" : "down", corners, OUT * 0.94F, 0.36F, 0.24F, 4);
                band(HeaderRoute.along(tail, new float[] {0, 0, 1}, 0.02F), HeaderRoute.along(tail, new float[] {0, 0, 1}, 0.24F), OUT + 0.16F, "ring", STEEL, 0);
                ends |= mount.left ? LEFT : RIGHT;
            }
            left = false;
            turned = fit.back;
            if (fit.exhaust != 0 && ends != 0 && fit.exhaust != ends) {
                left = ends == LEFT || ends == (LEFT | RIGHT) && fit.exhaust == RIGHT;
                across(new float[] {Flank.EXHAUST_X, Flank.EXHAUST_Y, Flank.EXHAUST_Z});
                left = false;
            }
            turned = false;
        }

        // ---- the skin ----

        /**
         * What a pipe {@code whole} pixels long looks like unrolled: round it across, and along it down. {@code hot} is how hot it gets where it starts and {@code cold}
         * where it ends, 0 to 1; there's a weld at each of {@code seams}.
         */
        private WheelMaker.Patch skin(String name, float whole, List<Float> seams, float hot, float cold) {
            int tall = Math.max(2, Math.round(whole * FINE));
            int seed = name.hashCode();
            Metal metal = design.metal();
            return m.patch(name, SIDES * 2, tall, (x, y) -> {
                float s = (y + 0.5F) / FINE;
                float light = 0.95F + 0.07F * hash(x, y, seed) + 0.03F * hash(x, y / 3, seed + 1);
                if (design.finish() == Finish.WRAP) {
                    // Wound round and round, each turn over half of the last.
                    float turn = (y + x * 5.0F / (SIDES * 2)) % 5.0F;
                    int tape = mix(0xA8957A, 0x6E6254, smooth(0.55F, 1.0F, 1.0F - s / Math.max(1.0F, whole)) * hot);
                    boolean weave = ((x + y) & 1) == 0;
                    return shade(tape, (turn < 1.0F ? 0.66F : turn < 2.0F ? 1.08F : 0.96F) * (weave ? 1.03F : 0.95F) * light);
                }
                float near = 9.0F;
                for (float seam : seams) {
                    near = Math.min(near, Math.abs(s - seam));
                }
                if (design.finish() == Finish.CERAMIC) {
                    // (A weld still stands out under a coat of anything.)
                    return shade(PRIMED, light * (near < 0.1F ? (x + y & 1) == 0 ? 1.04F : 0.84F : 0.98F));
                }
                float heat = hot + (cold - hot) * Math.min(1.0F, s / Math.max(0.5F, whole)) + 0.05F * (hash(x / 2, y / 2, seed + 7) - 0.5F);
                int color = tint(metal, heat);
                if (near < 0.1F) {
                    return shade(mix(metal.color, 0xD8DBE0, 0.35F), (x + y & 1) == 0 ? 1.12F : 0.78F); // (like a row of coins that's fallen over)
                }
                if (near < 0.62F && metal != Metal.MILD) {
                    color = mix(stripes(metal, near / 0.62F), color, smooth(0.35F, 1.0F, near / 0.62F));
                }
                if (metal == Metal.MILD && hash(x / 2, y / 3, seed + 9) > 0.86F - 0.25F * heat) {
                    color = mix(color, 0x80543A, 0.5F);
                }
                return shade(color, light);
            });
        }

        /** The colors on either side of a weld, {@code far} from it, 0 to 1. */
        private static int stripes(Metal metal, float far) {
            int[] all = metal == Metal.TITANIUM ? new int[] {0x6FA6D8, 0x4C6FC0, 0x8A5CB4, 0xC79A52} : new int[] {0x6C6E86, 0x8C6A7C, 0xBE9A62, 0xCDBE98};
            return all[Math.min(3, (int) (far * 4.0F))];
        }

        /** What color heat's left it. */
        static int tint(Metal metal, float heat) {
            int[] hues = switch (metal) {
                case MILD -> new int[] {0x7E8288, 0x76767A, 0x6C6664, 0x685850, 0x6E5848};
                case STAINLESS -> new int[] {0xC2C6CD, 0xC6BEA8, 0xC4A56E, 0x9A7466, 0x77718C};
                case TITANIUM -> new int[] {0xB4ACA8, 0xC0A06A, 0xA470A0, 0x5F68B8, 0x5C93C8};
                case INCONEL -> new int[] {0x9A948C, 0xA08C68, 0x8C6A50, 0x6C5C66, 0x5C6478};
            };
            float at = Math.clamp((heat - 0.22F) / 0.78F, 0.0F, 1.0F) * (hues.length - 1);
            int i = Math.min(hues.length - 2, (int) at);
            return mix(hues[i], hues[i + 1], at - i);
        }

        // ---- putting it together ----

        /** How brightly it glows, {@code share} of the way along. */
        private interface Glow {
            int at(float share);
        }

        /** A pipe along {@code way}, from {@code r0} thick to {@code r1}. */
        private void tube(float[][] way, float r0, float r1, WheelMaker.Patch skin, float starts, Glow glow) {
            int bone = design.finish() == Finish.CERAMIC ? BODY : TRIM;
            float more = design.finish() == Finish.WRAP ? 0.05F : 0.0F;
            float[] along = lengths(way);
            float whole = Math.max(0.01F, along[along.length - 1]);
            float[][] on = new float[way.length][];
            for (int i = 0; i < way.length; i++) {
                on[i] = HeaderRoute.unit(HeaderRoute.minus(way[Math.min(way.length - 1, i + 1)], way[Math.max(0, i - 1)]));
            }
            float[] up = Math.abs(on[0][1]) > 0.9F ? new float[] {0, 0, 1} : new float[] {0, 1, 0};
            float[][][] rings = new float[way.length][SIDES + 1][];
            float[][][] looks = new float[way.length][SIDES + 1][];
            for (int i = 0; i < way.length; i++) {
                up = HeaderRoute.unit(HeaderRoute.minus(up, HeaderRoute.times(on[i], HeaderRoute.dot(up, on[i]))));
                float[] side = cross(up, on[i]);
                float wide = r0 + (r1 - r0) * along[i] / whole + more;
                for (int k = 0; k <= SIDES; k++) {
                    double turn = 2.0 * Math.PI * k / SIDES;
                    float[] way2 = HeaderRoute.along(HeaderRoute.times(side, (float) Math.sin(turn)), up, (float) Math.cos(turn));
                    looks[i][k] = way2;
                    rings[i][k] = HeaderRoute.along(way[i], way2, wide);
                }
            }
            for (int i = 1; i < way.length; i++) {
                if (along[i] - along[i - 1] < 0.01F) {
                    continue;
                }
                float v0 = Math.min(skin.height, (starts + along[i - 1]) * FINE);
                float v1 = Math.min(skin.height, (starts + along[i]) * FINE);
                m.tag(glow.at((along[i] + along[i - 1]) / 2.0F / whole));
                for (int k = 0; k < SIDES; k++) {
                    float[] out = HeaderRoute.along(looks[i][k], looks[i][k + 1], 1.0F);
                    quad(bone, 0, skin, rings[i - 1][k], rings[i - 1][k + 1], rings[i][k + 1], rings[i][k], k * 2.0F, v0, k * 2.0F + 2.0F, v1, out);
                }
            }
            m.tag(0);
        }

        /** A short ring from {@code a} to {@code b}, shut at both ends. */
        private void band(float[] a, float[] b, float wide, String name, int color, int flags) {
            float[] on = HeaderRoute.unit(HeaderRoute.minus(b, a));
            float[] up = Math.abs(on[1]) > 0.9F ? new float[] {0, 0, 1} : new float[] {0, 1, 0};
            up = HeaderRoute.unit(HeaderRoute.minus(up, HeaderRoute.times(on, HeaderRoute.dot(up, on))));
            float[] side = cross(up, on);
            int tall = Math.max(1, Math.round(HeaderRoute.size(HeaderRoute.minus(b, a)) * FINE));
            WheelMaker.Patch round = m.patch(name + "round" + tall, 3, tall, (x, y) -> shade(color, 0.92F + 0.12F * hash(x, y, 51)));
            WheelMaker.Patch end = m.patch(name + "end", 3, 3, (x, y) -> shade(color, 0.76F + 0.1F * hash(x, y, 53)));
            for (int k = 0; k < SIDES; k++) {
                float[][] p = new float[4][];
                float[] looks = {0, 0, 0};
                for (int c = 0; c < 4; c++) {
                    double turn = 2.0 * Math.PI * (k + (c == 1 || c == 2 ? 1 : 0)) / SIDES;
                    float[] way = HeaderRoute.along(HeaderRoute.times(side, (float) Math.sin(turn)), up, (float) Math.cos(turn));
                    looks = HeaderRoute.along(looks, way, 1.0F);
                    p[c] = HeaderRoute.along(c < 2 ? a : b, way, wide);
                }
                quad(TRIM, flags, round, p[0], p[1], p[2], p[3], 0, 0, 3, tall, looks);
                if (k % 2 == 0) {
                    float[] far = HeaderRoute.along(HeaderRoute.times(side, (float) Math.sin(2.0 * Math.PI * (k + 2) / SIDES)), up, (float) Math.cos(2.0 * Math.PI * (k + 2) / SIDES));
                    quad(TRIM, flags, end, a, p[0], p[1], HeaderRoute.along(a, far, wide), 0, 0, 3, 3, HeaderRoute.times(on, -1.0F));
                    quad(TRIM, flags, end, b, p[3], p[2], HeaderRoute.along(b, far, wide), 0, 0, 3, 3, on);
                }
            }
        }

        /** A face that looks more or less {@code looks}, whichever side it's on: turned over, if it'd be looking the other way. */
        private void quad(int bone, int flags, WheelMaker.Patch patch, float[] a, float[] b, float[] c, float[] d, float u0, float v0, float u1, float v1, float[] looks) {
            a = put(a);
            b = put(b);
            c = put(c);
            d = put(d);
            looks = put(looks);
            // (As WheelMaker works out which way one looks: by what's across it one way and the other.)
            float[] way = cross(HeaderRoute.minus(d, b), HeaderRoute.minus(c, a));
            if (HeaderRoute.dot(way, looks) >= 0.0F) {
                m.face(bone, flags, patch, a, b, c, d, u0, v0, u1, v1);
            } else {
                m.face(bone, flags, patch, b, a, d, c, u1, v0, u0, v1);
            }
        }

        private float[] put(float[] at) {
            return new float[] {left ? -at[0] : at[0], at[1], turned ? -at[2] : at[2]};
        }

        private static float[] cross(float[] a, float[] b) {
            return new float[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
        }
    }
}
