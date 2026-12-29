package com.reiko.cars.gears;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Dial;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What a car's gearbox, driveline and axle do with its engine's power, for whichever of them were built up by hand ({@link Cases}): the
 * speed each gear's good for, how much the clutch holds, what's lost on the way, and how hard every part of it has to work. What comes in one piece does what its
 * numbers say, as it always did, and never breaks.
 *
 * <p>A gear's speed is the engine's redline, geared down by the pair of gears it goes through and then by the axle's. So an engine that revs higher goes
 * faster in every gear, and a diesel wants taller ones. With stock gears and an ordinary engine it all comes to what the one-piece box
 * with as many gears does.
 */
public final class GearTrain {
    /** Blocks a tick for every turn a minute, geared one to one, on ordinary wheels. */
    private static final double ROAD = 6.0E-4;
    /** How big an ordinary wheel is, in pixels from its middle. */
    private static final double WHEEL = 5.0;
    /** What an ordinary axle turns down by. */
    public static final double STANDARD = Teeth.RING / (double) Teeth.PINION;
    /** Reverse, whatever else is in the box. */
    private static final double REVERSE = 3.4;
    /** Makes a five-speed built with stock parts pull as the one-piece one does. */
    private static final double EVEN = 1.42;
    /** The revs an engine's held at while the clutch takes up the slack pulling away, as a share of its redline. */
    private static final double TAKES_UP = 0.45;
    /** The gear, by its ratio, that what's behind it is rated in: in a lower one there's more twist for the same power. */
    private static final double RATED = 1.4;

    /** One part of it, in the slot of the car's that it's built into, and how hard it's worked: over 1, it's more than it's made for. */
    public record Load(PartSlot in, PartSlot slot, double load) {
    }

    @Nullable
    private final Fitted box;
    @Nullable
    private final Fitted line;
    @Nullable
    private final Fitted axle;
    /** Each gear's ratio, first to last; 0 for one that isn't there. Empty for a gearbox in one piece. */
    private final double[] ratios;
    /** And the axle's. */
    public final double drive;
    /** Power lost on the way to the wheels, as a share. */
    public final double loss;
    /** The horsepower the clutch holds before it slips; and how worn it is, 0 to 1. */
    public final double clutch;
    public final double worn;
    /** How suddenly it takes hold, 0 to 1. */
    public final double grabs;
    /** How loud the gears are, 0 to 1. */
    public final double whine;
    public final boolean quick;
    /** Whether its gears go in without the clutch. */
    public final boolean dogs;
    public final double balky;

    public GearTrain(Build build) {
        this.box = built(build, PartSlot.TRANSMISSION);
        this.line = built(build, PartSlot.DRIVETRAIN);
        this.axle = built(build, PartSlot.DIFFERENTIAL);
        double lost = line == null ? build.has(PartSlot.DRIVETRAIN) ? build.part(PartSlot.DRIVETRAIN).stat("loss") : 0.0
                : line.part().stat("loss") + lost(line, PartSlot.JOINTS) + lost(line, PartSlot.TRANSFER_CASE);
        double loud = 0.0;
        if (axle == null) {
            CustomPart diff = build.part(PartSlot.DIFFERENTIAL);
            this.drive = STANDARD / Math.max(0.4, 1.0 + 0.05 * (Dial.GEARING.get(build) + (diff == null ? 0.0 : diff.stat("ratio"))));
        } else {
            Fitted pinion = axle.inside().get(PartSlot.RING_PINION);
            this.drive = pinion == null ? STANDARD : Teeth.ratio(pinion.part(), Teeth.in(axle.part(), PartSlot.RING_PINION, pinion));
            lost += lost(axle, PartSlot.RING_PINION) - 0.006; // (an ordinary one's is in what every car loses)
            loud += pinion == null ? 0.0 : 0.4 * pinion.part().stat("whine");
        }
        if (box == null) {
            this.ratios = new double[0];
            this.clutch = Double.MAX_VALUE;
            this.worn = this.grabs = this.balky = 0.0;
            this.quick = this.dogs = false;
        } else {
            Build in = box.inside();
            this.ratios = new double[(int) box.part().stat("speeds")];
            int there = 0;
            double gears = 0.0;
            for (int i = 0; i < ratios.length; i++) {
                Fitted pair = in.get(PartSlot.GEARS.get(i));
                if (pair != null) {
                    ratios[i] = Teeth.ratio(pair.part(), Teeth.in(box.part(), PartSlot.GEARS.get(i), pair));
                    lost += pair.part().stat("loss") / ratios.length / Math.max(0.6, pair.made());
                    gears += pair.part().stat("whine");
                    there++;
                }
            }
            lost += lost(box, PartSlot.GEAR_BEARINGS);
            loud += there == 0 ? 0.0 : gears / there;
            Fitted disc = in.get(PartSlot.CLUTCH);
            Fitted plate = in.get(PartSlot.PRESSURE_PLATE);
            this.worn = disc == null ? 0.0 : disc.setting() / 100.0;
            this.clutch = disc == null || plate == null ? 0.0 : disc.good("bites") * plate.good("clamps") * (1.0 - 0.5 * worn * worn);
            this.grabs = disc == null ? 0.0 : Math.min(1.0, disc.part().stat("grabs") + (plate == null ? 0.0 : 0.3 * (plate.part().stat("clamps") - 1.0)));
            Fitted synchros = in.get(PartSlot.SYNCHROS);
            this.quick = synchros != null && synchros.part().stat("quick") > 0.0F;
            this.dogs = synchros != null && synchros.part().stat("dogs") > 0.0F;
            double tired = synchros == null ? 1.0 : synchros.setting() / 100.0;
            this.balky = synchros == null ? 0.5 : dogs ? 0.0 : (synchros.grade() == Grade.JUNK ? 0.06 : 0.0) + 0.04 * synchros.rust() + 0.25 * Math.max(0.0, tired - 0.4);
        }
        this.loss = Mth.clamp(lost, 0.0, 0.5);
        this.whine = Math.min(1.0, loud);
    }

    @Nullable
    private static Fitted built(Build build, PartSlot slot) {
        Fitted fitted = build.get(slot);
        return fitted != null && fitted.part().isCase() ? fitted : null;
    }

    /** What's lost in the part in {@code slot}: more in a rough one. */
    private static double lost(Fitted in, PartSlot slot) {
        Fitted fitted = in.inside().get(slot);
        return fitted == null ? 0.0 : fitted.part().stat("loss") / Math.max(0.5, fitted.quality());
    }

    /** Whether the gearbox was built up by hand, or the axle; and whether any of it was. */
    public boolean hasBox() {
        return box != null;
    }

    public boolean hasAxle() {
        return axle != null;
    }

    public boolean isBuilt() {
        return box != null || line != null || axle != null;
    }

    // ---- its gears ----

    /** Each gear's ratio, through the gearbox alone: 0 for one that's missing. */
    public double[] ratios() {
        return ratios.clone();
    }

    /** How fast it goes in each gear at {@code redline}, in blocks a tick, on wheels that are {@code radius} pixels from the middle to the road; 0 for one that's missing. */
    public double[] tops(double redline, double radius) {
        double[] out = new double[ratios.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = ratios[i] <= 0.0 ? 0.0 : ROAD * redline * Mth.clamp(radius / WHEEL, 0.8, 1.7) / (ratios[i] * drive);
        }
        return out;
    }

    static double most(double[] tops) {
        double most = 0.0;
        for (double top : tops) {
            most = Math.max(most, top);
        }
        return most;
    }

    /** Those as shares of the tallest gear's, with reverse's on the end: what {@link com.reiko.cars.custom.Gearbox} goes by. Null for a box in one piece. */
    @Nullable
    public double[] steps() {
        if (box == null) {
            return null;
        }
        double tallest = Double.MAX_VALUE;
        for (double ratio : ratios) {
            tallest = ratio > 0.0 ? Math.min(tallest, ratio) : tallest;
        }
        double[] out = new double[ratios.length + 1];
        for (int i = 0; i < ratios.length; i++) {
            out[i] = ratios[i] <= 0.0 ? 0.0 : tallest / ratios[i];
        }
        out[ratios.length] = Math.min(1.0, tallest / REVERSE);
        return out;
    }

    /** The share of the engine's best that's there at {@code speed}, in whichever gear has the most of it: {@code power} is that at a share of the redline. */
    public static double best(double speed, double[] tops, DoubleUnaryOperator power) {
        double best = 0.0;
        double lowest = Double.MAX_VALUE;
        for (double top : tops) {
            lowest = top > 0.0 ? Math.min(lowest, top) : lowest;
        }
        for (double top : tops) {
            if (top > 0.0 && speed <= top) {
                best = Math.max(best, power.applyAsDouble(top == lowest ? Math.max(TAKES_UP, speed / top) : speed / top));
            }
        }
        return best;
    }

    /** The gear that is, from 1. */
    public static int gearFor(double speed, double[] tops, DoubleUnaryOperator power) {
        int best = 1;
        double most = -1.0;
        for (int i = 0; i < tops.length; i++) {
            double makes = tops[i] <= 0.0 || speed > tops[i] ? -0.5 : power.applyAsDouble(speed / tops[i]);
            if (makes > most) {
                most = makes;
                best = i + 1;
            }
        }
        return best;
    }

    /** How well it gets away and keeps going, geared this way, against an ordinary car's 1: {@code flat} is the speed its power's good for. */
    public double pulls(double flat, double[] tops, DoubleUnaryOperator power) {
        double sum = 0.0;
        int shifts = 0;
        double far = flat * 0.65;
        for (int i = 0; i < 40; i++) {
            double speed = far * (i + 0.5) / 40.0;
            sum += best(speed, tops, power) * (1.25 - 0.5 * (i + 0.5) / 40.0); // (it's getting away that counts for the most)
        }
        for (double top : tops) {
            shifts += top > 0.0 && top < far ? 1 : 0;
        }
        return EVEN * sum / 40.0 * (1.0 - shifts * (isSequential() ? 0.004 : dogs ? 0.010 : quick ? 0.016 : 0.025));
    }

    public boolean isSequential() {
        return box != null && box.part().stat("sequential") > 0.0F;
    }

    // ---- what it does to it ----

    /**
     * How hard each part of it that was built up works with {@code horsepower} going through it, in a gear with this {@code ratio} (gear {@code gear} of its own
     * box, from 1; or 0 for some other box's). The clutch is what gives first, and it only slips: no more than it holds gets to the rest.
     */
    public List<Load> loads(double horsepower, double ratio, int gear) {
        List<Load> out = new ArrayList<>();
        double through = Math.min(horsepower, clutch);
        double twist = Mth.clamp(Math.sqrt(ratio / RATED), 0.75, 1.55);
        if (box != null) {
            double cool = chills(box, PartSlot.GEAR_COVER);
            load(out, PartSlot.TRANSMISSION, box, PartSlot.GEAR_BEARINGS, through, cool, true);
            load(out, PartSlot.TRANSMISSION, box, PartSlot.GEAR_SHAFTS, through * twist, cool, false);
            if (gear > 0 && gear <= ratios.length) {
                PartSlot slot = PartSlot.GEARS.get(gear - 1);
                Fitted pair = box.inside().get(slot);
                if (pair != null) {
                    // A little gear has fewer teeth to share the work out between.
                    load(out, PartSlot.TRANSMISSION, box, slot, through, cool * Math.pow(Teeth.in(box.part(), slot, pair) / 25.0, 0.35), false);
                }
            }
        }
        if (line != null) {
            load(out, PartSlot.DRIVETRAIN, line, PartSlot.PROP_SHAFT, through * twist, 1.0, false);
            load(out, PartSlot.DRIVETRAIN, line, PartSlot.JOINTS, through * twist, 1.0, false);
            load(out, PartSlot.DRIVETRAIN, line, PartSlot.TRANSFER_CASE, through * twist, 1.0, false);
        }
        if (axle != null) {
            double cool = chills(axle, PartSlot.DIFF_COVER);
            double down = Math.sqrt(drive / STANDARD);
            Fitted pinion = axle.inside().get(PartSlot.RING_PINION);
            double small = pinion == null ? 1.0 : Math.pow(Teeth.in(axle.part(), PartSlot.RING_PINION, pinion) / (double) Teeth.PINION, 0.4);
            load(out, PartSlot.DIFFERENTIAL, axle, PartSlot.RING_PINION, through * twist, cool * small, true);
            load(out, PartSlot.DIFFERENTIAL, axle, PartSlot.CARRIER, through * twist * down, cool, true);
            load(out, PartSlot.DIFFERENTIAL, axle, PartSlot.AXLE_SHAFTS, through * twist * down, 1.0, false);
        }
        return out;
    }

    private static double chills(Fitted in, PartSlot cover) {
        CustomPart part = in.inside().part(cover);
        return part == null ? 1.0 : 1.0 + part.stat("chills");
    }

    private static void load(List<Load> out, PartSlot in, Fitted built, PartSlot slot, double through, double helped, boolean held) {
        Fitted fitted = built.inside().get(slot);
        if (fitted == null) {
            return;
        }
        double holds = fitted.good("holds") * helped;
        if (held) { // (it's only as strong as the case round it)
            holds = Math.min(holds, built.good("holds") * helped);
        }
        out.add(new Load(in, slot, holds <= 0.0 ? 0.0 : through / holds));
    }

    /** The part that works hardest, or null if none of it was built up. */
    @Nullable
    public Load hardest(double horsepower, double ratio, int gear) {
        Load worst = null;
        for (Load load : loads(horsepower, ratio, gear)) {
            worst = worst == null || load.load > worst.load ? load : worst;
        }
        return worst;
    }

    /** The most horsepower it takes in its first gear without anything in it being asked too much: what it's good for. */
    public double goodFor() {
        double first = ratios.length == 0 ? 2.8 : ratios[0] > 0.0 ? ratios[0] : RATED;
        Load worst = hardest(100.0, first, ratios.length == 0 ? 0 : 1);
        double most = worst == null || worst.load <= 0.0 ? Double.MAX_VALUE : 100.0 / worst.load;
        for (int gear = 2; gear <= ratios.length; gear++) {
            Load other = ratios[gear - 1] <= 0.0 ? null : hardest(100.0, ratios[gear - 1], gear);
            most = other == null || other.load <= 0.0 ? most : Math.min(most, 100.0 / other.load);
        }
        return most;
    }
}
