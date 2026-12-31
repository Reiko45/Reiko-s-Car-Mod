package com.reiko.cars.chassis;

import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.TrailerDesign.Hitch;
import com.reiko.cars.chassis.TrailerDesign.Line;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * What a trailer's frame of somebody's own is like: where its rails, its tongue or its neck go, where those are welded together, what's
 * wrong with it if anything is, what it weighs, how much it bears and how it'd sit on whatever pulls it. Lengths are in pixels and weights in
 * kilograms.
 */
public final class TrailerTest {
    /** How much steel there is in what it takes of one length of tubing, in kilograms. */
    private static final double LENGTH = 12.0;
    /** How wide anything that goes on a road can be, to each side. */
    private static final float WIDEST = 22.2F;
    /** How much of its weight should be on what pulls it: under the first it sways, and over the second it drags that down. */
    private static final float[] ON_BALL = {0.045F, 0.27F};
    private static final float[] ON_FIFTH = {0.09F, 0.64F};

    /** What's wrong with it. It can't be made if it's {@code bad}. {@code where} is which axle, or -1. */
    public record Fault(What what, int where) {
        public enum What {
            /** Its wheels don't fit under it, or beside it on the road. */
            NARROW, WIDE,
            /** There's no room for its springs and wheels, for a truck's fifth wheel, or for the road. */
            LOW_AXLE, LOW_PIN, DRAGS,
            /** It'd fall on its tail. */
            TIPS,
            /** What follows can still be made. */
            SWAYS, HEAVY, BENDS;

            public boolean isBad() {
                return ordinal() < SWAYS.ordinal();
            }

            public String id() {
                return name().toLowerCase(Locale.ROOT);
            }
        }

        public boolean isBad() {
            return what.isBad();
        }

        public Component text() {
            return Component.translatable("chassis.reikocars.trailer_fault." + what.id(), where + 1);
        }
    }

    /**
     * Somewhere it's welded: a bead goes round something that's {@code a} by {@code b} to each side of {@code at}, and flat to {@code axis}
     * (0 is x, 1 is y, 2 is z). It's on the trailer's right, and on its left as well if it's there {@code twice}. One that's not {@code round}
     * is only along two sides of a plate that something else goes on past the ends of, and only marks what's over it.
     */
    public record Weld(float[] at, int axis, float a, float b, boolean twice, boolean round) {
        Weld(float[] at, int axis, float a, float b, boolean twice) {
            this(at, axis, a, b, twice, true);
        }

        /** Corner {@code i} of the four it goes round, {@code out} further out than that and {@code up} along its axis, on one {@code side}. */
        public float[] corner(int i, float out, float up, int side) {
            float u = (i == 0 || i == 3 ? -1.0F : 1.0F) * (a + out);
            float v = (i < 2 ? -1.0F : 1.0F) * (b + out);
            float[] to = at.clone();
            to[axis == 0 ? 1 : 0] += u;
            to[axis == 2 ? 1 : 2] += v;
            to[axis] += up;
            to[0] *= side;
            return to;
        }
    }

    public final TrailerDesign design;
    public final List<Fault> faults = new ArrayList<>();
    public final List<Weld> welds = new ArrayList<>();
    /** What it weighs, and how many lengths of tubing it takes. */
    public final double mass;
    public final int tubing;
    /** How much it bears before it bends, if it's welded as well as can be. */
    public final double bears;
    /** How much of what it weighs, loaded evenly, is on what pulls it. */
    public final float balance;
    /** How far it is between what holds it up, at most. */
    public final float span;
    /** How big its bed is, in square blocks. */
    public final double area;

    /** Half how thick its rails are, or the beams under it; and how far out those beams are, and where they start and end. */
    final float half;
    final float beam;
    final float beamFrom;
    final float beamTo;
    /** Down its tongue, from the coupler back to where it ends under the bed: x, y, z of the middle of the bar on the right. Empty if it has none. */
    final List<float[]> tongue = new ArrayList<>();
    /** How high the top of its neck is, how far out, and how far back what holds that up stands; 0 if it has none. */
    final float neckTop;
    final float neckX;

    public static TrailerTest of(TrailerDesign design) {
        return new TrailerTest(design);
    }

    private TrailerTest(TrailerDesign design) {
        this.design = design;
        this.half = switch (design.gauge) {
            case THIN -> 0.6F;
            case STANDARD -> 0.8F;
            case HEAVY -> 1.0F;
            case BOX -> 1.2F;
        };
        float front = design.front();
        float back = design.back();
        this.beam = design.outside ? 0.0F : design.seat(0);
        float from = front;
        float to = back;
        if (!design.outside) { // (they only go as far as there's a bed over them)
            while (from < 0.0F && design.widthAt(from) < beam + half + 0.6F) {
                from += 0.5F;
            }
            while (to > 0.0F && design.widthAt(to) < beam + half + 0.6F) {
                to -= 0.5F;
            }
        }
        this.beamFrom = from;
        this.beamTo = to;
        this.neckTop = design.hasNeck() ? Math.max(30.6F, design.floorAt(front) + 3.0F) : 0.0F;
        this.neckX = design.hasNeck() ? Mth.clamp(design.widthAt(front) - 0.9F, 1.5F, design.outside ? 6.0F : Math.max(4.0F, beam)) : 0.0F;
        if (design.hitch == Hitch.BALL) {
            tongue();
        }

        // ---- how it's balanced, with as much on every bit of its bed ----
        double sum = 0.0;
        double along = 0.0;
        double wide = 0.0;
        for (int i = 0; i < 40; i++) {
            float z = front + (i + 0.5F) * design.length / 40.0F;
            double w = design.widthAt(z);
            sum += w;
            along += w * z;
            wide = Math.max(wide, w);
        }
        this.area = sum / 40.0 * 2.0 / 16.0 * design.length / 16.0;
        float middle = (float) (along / sum);
        float pivot = pivot();
        this.balance = (pivot - middle) / Math.max(1.0F, pivot - design.coupler());

        // ---- what it weighs, and what it bears ----
        double[] kilos = {5.5, 8.5, 15.0, 24.0}; // a meter of steel rail
        double rail = kilos[design.gauge.ordinal()];
        double steel = 12.0 + 6.0 * design.axleCount();
        double around = around();
        if (design.outside) {
            steel += around / 16.0 * rail + crossings().length * wide * 2.0 / 16.0 * rail * 0.45;
        } else {
            steel += 2.0 * (beamTo - beamFrom) / 16.0 * rail + around / 16.0 * kilos[0] + crossings().length * wide * 2.0 / 16.0 * 3.0;
        }
        double ahead = 0.0;
        for (int i = 1; i < tongue.size(); i++) {
            ahead += distance(tongue.get(i - 1), tongue.get(i));
        }
        if (design.hasNeck()) {
            ahead = design.reach + (neckTop - design.floorAt(front) + design.deep()) * 1.5 + 6.0;
        }
        steel += 2.0 * ahead / 16.0 * rail;
        this.mass = steel * design.metal.heavy / 7850.0;
        this.tubing = (int) Math.ceil(steel / LENGTH);
        float held = design.isPinUnder() ? design.coupler() : front;
        this.span = Math.max(24.0F, Math.max(design.axle(0) - held, 1.6F * (back - design.axle(design.axleCount() - 1))));
        double[] limits = {1500.0, 3400.0, 8200.0, 16500.0};
        this.bears = limits[design.gauge.ordinal()] * design.metal.yield / 235.0 * Mth.clamp(76.0 / span, 0.55, 1.7);

        weld();
        check(wide);
    }

    private static double distance(float[] a, float[] b) {
        return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    /** How far it is right round its edge. */
    private double around() {
        float[] cuts = design.cuts();
        double out = 2.0 * (design.widthAt(design.front()) + design.widthAt(design.back()));
        for (int i = 1; i < cuts.length; i++) {
            out += 2.0 * distance(new float[] {design.widthAt(cuts[i - 1]), design.floorAt(cuts[i - 1]), cuts[i - 1]}, new float[] {design.widthAt(cuts[i]), design.floorAt(cuts[i]), cuts[i]});
        }
        return out;
    }

    /** The middle of its axles. */
    public float pivot() {
        float out = 0.0F;
        for (int i = 0; i < design.axleCount(); i++) {
            out += design.axle(i) / design.axleCount();
        }
        return out;
    }

    // ---------------------------------------------------------------- where everything goes

    /** How far out the middle of its rail is on the right, or of the beam under it. */
    float railAt(float z) {
        return design.outside ? Math.max(half * 0.6F, design.widthAt(z) - half) : beam;
    }

    /** How high the bottom of its frame is: as deep as its rails go, but not over a fifth wheel. */
    float bottomAt(float z) {
        float floor = design.floorAt(z);
        float low = floor - design.deep();
        return isOverPin(z) ? Math.max(low, Math.min(TrailerDesign.PIN_HIGH + 0.8F, floor - 0.6F)) : low;
    }

    /** Whether there's a truck's fifth wheel under it there. */
    boolean isOverPin(float z) {
        return design.isPinUnder() && Math.abs(z - design.coupler() + 0.5F) < 12.5F;
    }

    /** Where bars go across from one side to the other, or joists over its beams. */
    float[] crossings() {
        float from = design.front() + (design.outside ? 2.0F * half + 0.6F : 1.2F);
        float to = design.back() - (design.outside ? 2.0F * half + 0.6F : 1.2F);
        int n = Math.max(1, Math.round((to - from) / (design.outside ? 10.0F : 8.0F)));
        float[] out = new float[n - 1];
        for (int i = 1; i < n; i++) {
            out[i - 1] = from + (to - from) * i / n;
        }
        return out;
    }

    private void tongue() {
        float front = design.front();
        float coupler = design.coupler();
        // It goes in as far as the bed's wide enough for its bars to end on something.
        float ends = design.outside ? front + 7.0F : Math.max(front, beamFrom) + 5.0F;
        float x;
        if (design.outside) {
            while (ends < front + 0.45F * design.length && railAt(ends) < 6.0F) {
                ends += 0.5F;
            }
            x = Math.min(railAt(ends) * 0.86F, 10.0F);
        } else {
            x = beam;
        }
        float start = coupler + 1.0F;
        float level = Math.min(coupler + 15.0F, front - 1.0F);
        float[] zs = {start, level, front, ends};
        for (float z : zs) {
            float t = (z - start) / (ends - start);
            float y = z < front - 0.5F ? TrailerDesign.BALL_HIGH - 0.7F : design.outside ? design.floorAt(z) - design.deep() / 2.0F : design.floorAt(z) - TrailerDesign.JOIST - tongueHalf() - 0.1F;
            tongue.add(new float[] {1.0F + (x - 1.0F) * t, y, z});
        }
    }

    /** Half how high its tongue's bars are. */
    float tongueHalf() {
        return design.gauge == Gauge.THIN ? 0.9F : design.gauge == Gauge.STANDARD ? 1.1F : 1.4F;
    }

    /** How high the top of its tongue is {@code z} back; or of its neck, or its bed. What stands on it there does so at that. */
    public float standAt(float z) {
        if (z >= design.front() || tongue.isEmpty() && !design.hasNeck()) {
            return design.floorAt(z);
        }
        if (design.hasNeck()) {
            return neckTop;
        }
        for (int i = 1; i < tongue.size(); i++) {
            float[] a = tongue.get(i - 1);
            float[] b = tongue.get(i);
            if (z <= b[2]) {
                return Mth.lerp(Mth.clamp((z - a[2]) / (b[2] - a[2]), 0.0F, 1.0F), a[1], b[1]) + tongueHalf();
            }
        }
        return tongue.getLast()[1] + tongueHalf();
    }

    private void weld() {
        float front = design.front();
        float back = design.back();
        float deep = design.deep();
        float high = tongueHalf();
        if (!tongue.isEmpty()) {
            // Where its two bars come together, and where they go under the bed.
            welds.add(new Weld(new float[] {0.0F, tongue.getFirst()[1] + high, design.coupler() + 6.5F}, 1, 2.6F, 3.1F, false));
            float[] in = tongue.get(2);
            welds.add(new Weld(new float[] {in[0], in[1], front - 0.02F}, 2, 1.0F, high, true));
        }
        if (design.hasNeck()) {
            welds.add(new Weld(new float[] {neckX, neckTop - 3.2F, front - 1.6F}, 1, 1.2F, 1.5F, true));
            welds.add(new Weld(new float[] {neckX, bottomAt(front) + deep, front - 1.6F}, 1, 1.2F, 1.5F, true));
        }
        // Its corners, on the ends of what goes across there.
        float thick = design.outside ? half : 0.45F;
        float edge = design.outside ? deep : Math.min(deep, 2.2F);
        boolean pointed = design.widthAt(front) < 4.0F; // (then it's all one, at the tip)
        welds.add(new Weld(new float[] {pointed ? 0.0F : design.widthAt(front) - 2.0F * thick, design.floorAt(front) - edge / 2.0F, front + thick}, 0, edge / 2.0F, thick, !pointed));
        welds.add(new Weld(new float[] {design.widthAt(back) - 2.0F * thick, design.floorAt(back) - edge / 2.0F, back - thick}, 0, edge / 2.0F, thick, true));
        for (int i = 0; i < design.axleCount(); i++) {
            float z = design.axle(i);
            welds.add(new Weld(new float[] {design.outside ? railAt(z) : beam, design.floorAt(z) - deep, z}, 1, half, 4.6F, true, false));
        }
        // Where its floor turns a corner, its rails are cut there and put together again.
        int bends = 0;
        List<TrailerDesign.Dot> dots = design.dots(Line.FLOOR);
        for (int i = 1; i + 1 < dots.size() && bends < 4; i++) {
            float z = front + dots.get(i).pz();
            float before = (dots.get(i).pat() - dots.get(i - 1).pat()) / (dots.get(i).pz() - dots.get(i - 1).pz());
            float after = (dots.get(i + 1).pat() - dots.get(i).pat()) / (dots.get(i + 1).pz() - dots.get(i).pz());
            if (!dots.get(i).smooth() && Math.abs(Math.atan(after) - Math.atan(before)) > 0.2 && (design.outside || z > beamFrom && z < beamTo)) {
                float rail = design.outside ? deep : deep - TrailerDesign.JOIST;
                welds.add(new Weld(new float[] {railAt(z), design.floorAt(z) - (design.outside ? 0.0F : TrailerDesign.JOIST) - rail / 2.0F, z}, 2, half, rail / 2.0F, true));
                bends++;
            }
        }
        // And one of the bars that go across, about the middle.
        float[] across = crossings();
        if (design.length >= 60 && across.length > 0) {
            float z = across[across.length / 2 - (across.length > 3 ? 1 : 0)];
            float x = design.outside ? design.widthAt(z) - 2.0F * half : beam + half;
            welds.add(new Weld(new float[] {x, design.floorAt(z) - (design.outside ? 0.1F + crossHigh() / 2.0F : TrailerDesign.JOIST / 2.0F), z}, 0, design.outside ? crossHigh() / 2.0F : TrailerDesign.JOIST / 2.0F, 0.6F, true));
        }
    }

    /** How high the bars that go across are. */
    float crossHigh() {
        return Math.min(2.0F, design.deep() - 0.4F);
    }

    // ---------------------------------------------------------------- what's wrong

    private void check(double wide) {
        float r = design.wheel;
        if (design.outside ? design.seat(0) < 3.0F : design.inner() < 3.6F) {
            fault(Fault.What.NARROW, -1);
        }
        if (Math.max(wide, design.track() + design.tread() / 2.0F + (design.outside ? 0.9F : 0.0F)) > WIDEST) {
            fault(Fault.What.WIDE, -1);
        }
        for (int i = 0; i < design.axleCount(); i++) {
            float z = design.axle(i);
            if (design.drop(i) < 1.2F || !design.outside && design.floor(z - r, z + r, false) - TrailerDesign.JOIST < 2.0F * r + 0.3F) {
                fault(Fault.What.LOW_AXLE, i);
                break;
            }
        }
        float pin = design.coupler();
        if (design.isPinUnder() && design.floor(Math.max(design.front(), pin - 12.0F), pin + 11.5F, false) < TrailerDesign.OVER_PIN) {
            fault(Fault.What.LOW_PIN, -1);
        }
        if (design.floor(design.front(), design.back(), false) - design.deep() < 2.0F) {
            fault(Fault.What.DRAGS, -1);
        }
        float[] share = design.hitch == Hitch.BALL ? ON_BALL : ON_FIFTH;
        if (balance < 0.0F) {
            fault(Fault.What.TIPS, -1);
        } else if (balance < share[0]) {
            fault(Fault.What.SWAYS, -1);
        } else if (balance > share[1]) {
            fault(Fault.What.HEAVY, -1);
        }
        if (bears < area * 170.0) {
            fault(Fault.What.BENDS, -1);
        }
    }

    private void fault(Fault.What what, int where) {
        faults.add(new Fault(what, where));
    }

    public boolean has(Fault.What what) {
        return faults.stream().anyMatch(fault -> fault.what == what);
    }

    /** How much of its load should be on what pulls it: at least, and at most. */
    public float[] rightly() {
        return (design.hitch == Hitch.BALL ? ON_BALL : ON_FIFTH).clone();
    }

    /** Whether it could be made and pulled. */
    public boolean isSound() {
        return faults.stream().noneMatch(Fault::isBad);
    }

    /** How much more it sways than one that's balanced as it should be: 0 if it is, to 1. */
    public double sways() {
        float least = rightly()[0];
        return Mth.clamp((least - balance) / least, 0.0F, 1.0F);
    }

    /** How much of what it could carry it can, with that much of it on what pulls it. */
    public double carries() {
        float most = (design.hitch == Hitch.BALL ? ON_BALL : ON_FIFTH)[1];
        return balance <= most ? 1.0 : Math.max(0.35, most / balance);
    }

    /** What there is to say about it, with its joints {@code welded} that well. */
    public List<Component> lines(double welded) {
        List<Component> out = new ArrayList<>();
        out.add(Component.translatable("chassis.reikocars.trailer_line.size", blocks(design.length), blocks(design.width() * 2.0F), design.axleCount()));
        out.add(Component.translatable("chassis.reikocars.trailer_line.metal", design.metal.displayName(), Math.round(mass)));
        out.add(Component.translatable("chassis.reikocars.trailer_line.bears", String.format(Locale.ROOT, "%,d", Math.round(bears(welded) / 50.0) * 50)));
        return out;
    }

    /** How much it bears with its joints {@code welded} that well, 0 to 1. */
    public double bears(double welded) {
        return bears * (0.55 + 0.45 * welded);
    }

    static String blocks(float pixels) {
        return String.format(Locale.ROOT, "%.1f", pixels / 16.0F);
    }

    // ---------------------------------------------------------------- putting it right

    /** {@code design} with as little about it changed as it takes to be made: higher where something has to go under it, wider or narrower, or its axles somewhere else. */
    public static TrailerDesign righted(TrailerDesign design) {
        TrailerDesign out = design;
        for (int tries = 0; tries < 60; tries++) {
            List<Fault> faults = of(out).faults;
            if (faults.isEmpty()) {
                return out;
            }
            TrailerDesign was = out;
            out = righted(out, faults.getFirst().what);
            if (out.equals(was)) {
                return out;
            }
        }
        return out;
    }

    /** {@code design} with its axles, all together, where as much of its load's on what pulls it as should be. */
    public static TrailerDesign balanced(TrailerDesign design) {
        float best = design.hitch == Hitch.BALL ? 0.12F : 0.24F;
        TrailerDesign out = design;
        float off = Math.abs(of(design).balance - best);
        for (int by = -design.length * 2; by <= design.length * 2; by += 2) {
            TrailerDesign moved = moved(design, by);
            float now = Math.abs(of(moved).balance - best);
            if (now < off - 1.0E-4F) {
                out = moved;
                off = now;
            }
        }
        return out;
    }

    private static TrailerDesign righted(TrailerDesign design, Fault.What what) {
        return switch (what) {
            case NARROW -> design.dual ? design.wheels(design.wheel, false, false) : shifted(design, Line.PLAN, 1);
            case WIDE -> shifted(design, Line.PLAN, -1);
            case LOW_AXLE, LOW_PIN, DRAGS -> shifted(shifted(design, Line.FLOOR, 1), Line.ROOF, 1);
            case TIPS, SWAYS -> moved(design, 2);
            case HEAVY -> moved(design, -2);
            case BENDS -> design.of(Gauge.values()[Math.min(Gauge.BOX.ordinal(), design.gauge.ordinal() + 1)]);
        };
    }

    private static TrailerDesign shifted(TrailerDesign design, Line line, int by) {
        return design.with(line, design.dots(line).stream().map(dot -> new TrailerDesign.Dot(dot.z(), dot.at() + by, dot.smooth())).toList());
    }

    private static TrailerDesign moved(TrailerDesign design, int by) {
        int[] axles = design.axlesAt();
        for (int i = 0; i < axles.length; i++) {
            axles[i] += by;
        }
        return design.axles(axles);
    }
}
