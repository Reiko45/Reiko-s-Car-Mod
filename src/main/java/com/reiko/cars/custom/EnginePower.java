package com.reiko.cars.custom;

import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What an engine makes, and what making it does to it: worked out from its block, everything in it, and what's bolted to it and
 * how that's set.
 *
 * <p>An engine in one piece, and a block with stock parts of one grade in it, are the same engine: they make the horsepower
 * they're said to, at the revs they're said to, plus what the intake, the ignition, the exhaust and a turbo or supercharger add.
 * Other parts move that: more squeeze, bigger valves and a longer stroke make more; a wilder camshaft makes it higher up, where
 * only light valves and strong rods can go; and the pressure of it all has to be less than the weakest part can take.
 *
 * <p>An electric motor's the same with other parts: thicker windings and a tougher rotor make more, a lighter rotor turns faster, and
 * it's the current that has to be less than its windings, its inverter and its cooling can take.
 */
public final class EnginePower {
    /** Torque in Nm is this much horsepower, over the revs a minute. */
    private static final double NM = 7121.0;
    /** Where an ordinary engine's torque peaks, as a share of the revs its power does. */
    private static final double FLAT = 0.68;
    /** How far past its peak a stock engine turns before its valves float. */
    private static final double STOCK_REVS = 1.10;
    /** The pressure a stock engine takes, against what an ordinary one makes. */
    private static final double STOCK_STRONG = 1.65;
    /** How much more than it can take an engine gets away with, wearing out fast: past this, something breaks. */
    public static final double BREAKS = 1.12;
    /** About how many psi of boost it is that doubles what an engine makes. */
    static final double PSI = 22.0;
    /** How much each part's grade counts, of the whole engine's. */
    private static final PartSlot[] MAKES = {PartSlot.CRANKSHAFT, PartSlot.RODS, PartSlot.PISTONS, PartSlot.HEADS, PartSlot.CAMSHAFT, PartSlot.VALVETRAIN, PartSlot.TIMING};
    private static final double[] SHARES = {0.10, 0.05, 0.20, 0.20, 0.15, 0.05, 0.05};
    private static final PartSlot[] ROTARY_MAKES = {PartSlot.CRANKSHAFT, PartSlot.PISTONS, PartSlot.GASKETS, PartSlot.CAMSHAFT};
    private static final double[] ROTARY_SHARES = {0.10, 0.25, 0.10, 0.25};
    private static final PartSlot[] MOTOR_MAKES = {PartSlot.STATOR, PartSlot.ROTOR, PartSlot.INVERTER};
    private static final double[] MOTOR_SHARES = {0.35, 0.25, 0.15};
    /** How far up its revs an ordinary electric motor's torque lasts: past that it's its power that stays the same. */
    private static final double CORNER = 0.45;

    /** Horsepower at the flywheel, at its best; and the revs a minute it's made at. */
    public final double horsepower;
    public final double peakRpm;
    /** How fast it can be turned, and how slowly it ticks over. */
    public final double redline;
    public final double idle;
    /** What the turbo or supercharger adds, as a share of what the engine makes without it. */
    public final double boost;
    /** What it's squeezed to, against 1: "9.5". 0 for an electric motor. */
    public final double compression;
    /** The pressure in it against what its weakest part takes: over 1, it wears out fast, and past {@link #BREAKS}, something breaks. */
    public final double strain;
    /** The most boost it'd take before that, in psi, as it's built and set. */
    public final double goodFor;
    /** What gives first: one of the parts in it. Null for an engine in one piece. */
    @Nullable
    public final PartSlot weakest;
    /** How near it is to knocking: over 1, it is, and loses power and wears for it. */
    public final double knock;
    /** How much it burns and how hot it runs, against how it came; how fast it wears; how lumpy it idles, 0 to 1. */
    public final double burn;
    public final double heat;
    public final double wear;
    public final double lope;
    /** How well it pulls over all its revs, not only at its best: 1 for an ordinary one. */
    public final double spread;
    /** How well it brakes, for an electric motor, against an ordinary one. */
    public final double regen;

    private final boolean electric;
    /** Its curve, without its boost and its bolt-ons: where the torque peaks, how fast it falls away, and where the power would peak. */
    private final double flat;
    private final double fall;
    private final double peak;
    private final double most;
    private final double extra;
    private final int blows;
    private final double corner;

    /** An engine and what's bolted to it: {@code build} is a car's, or empty for one on a stand. {@code engine} may be null. */
    public EnginePower(@Nullable Fitted engine, Build build) {
        CustomPart part = engine == null ? null : engine.part();
        this.electric = part != null && part.stat("fuel") == 2.0F;
        boolean diesel = part != null && Engines.isDiesel(part);
        boolean built = part != null && part.isBlock();
        boolean rotary = built && Engines.isRotary(part);
        Build inside = engine == null ? Build.EMPTY : engine.inside();

        // ---- what's bolted to it ----
        Fitted blower = electric ? null : build.get(PartSlot.BOOST);
        int spark = electric || diesel ? 0 : Dial.TIMING.get(build);
        int mixture = electric ? 0 : Dial.MIXTURE.get(build);
        this.boost = blower == null ? 0.0 : blower.good("power") * (1.0 + 0.1 * blower.setting());
        this.blows = blower == null ? 0 : blower.part().is("supercharger_roots") ? 1 : blower.part().is("supercharger_centrifugal") ? 2 : 3;
        this.extra = electric ? 0.0 : good(build, PartSlot.INTAKE) + good(build, PartSlot.IGNITION) + good(build, PartSlot.EXHAUST) + good(build, PartSlot.MUFFLER)
                + (build.has(PartSlot.EXHAUST_TIPS) ? build.part(PartSlot.EXHAUST_TIPS).stat("power") : 0.0)
                + (build.has(PartSlot.EXHAUST) || engine == null ? 0.0 : 0.02);
        double tuned = (1.0 + 0.012 * spark - 0.001 * spark * spark) * (1.0 + 0.015 * mixture - 0.0075 * mixture * mixture);

        // ---- what's in it ----
        double quality = part == null ? 0.0 : engine.quality();
        double makes = 1.0;
        double shift = 1.0;
        double squeeze = 0.0;
        double flat = FLAT;
        double revs = STOCK_REVS;
        double strong = Math.max(STOCK_STRONG, STOCK_STRONG * quality);
        PartSlot weak = null;
        double burns = 1.0;
        double wears = part == null ? 1.0 : engine.wear();
        double lumps = 0.0;
        double corner = CORNER;
        double brakes = 1.0;
        double amps = 1.0;
        if (built && electric) {
            int current = Dial.CURRENT.get(build.has(PartSlot.ENGINE) ? build : Build.EMPTY.with(PartSlot.ENGINE, engine));
            double sum = 0.0;
            quality = 0.0;
            for (int i = 0; i < MOTOR_MAKES.length; i++) {
                Fitted in = inside.get(MOTOR_MAKES[i]);
                quality += in == null ? 0.0 : in.quality() * MOTOR_SHARES[i];
                sum += MOTOR_SHARES[i];
            }
            quality += engine.quality() * (1.0 - sum);
            strong = Double.MAX_VALUE;
            wears = 0.0;
            revs = 1.0;
            for (PartSlot slot : Engines.slots(part)) {
                Fitted in = inside.get(slot);
                if (in == null) {
                    continue;
                }
                float power = in.part().stat("power");
                makes += power > 0.0F ? in.good("power") : power;
                amps += Math.max(0.0F, power);
                revs += in.part().stat("revs");
                burns *= in.part().stat("burn", 1.0F);
                corner *= 1.0 + in.part().stat("corner");
                brakes += in.part().stat("regen");
                wears += in.wear() / Engines.slots(part).size();
                double holds = in.good("strong");
                if (holds > 0.0 && holds < strong) {
                    strong = holds;
                    weak = slot;
                }
            }
            strong = weak == null ? STOCK_STRONG : strong;
            makes *= 1.0 + 0.05 * current;
            amps *= 1.0 + 0.05 * current;
            burns *= 1.0 + 0.02 * current;
        } else if (built) {
            PartSlot[] slots = rotary ? ROTARY_MAKES : MAKES;
            double[] shares = rotary ? ROTARY_SHARES : SHARES;
            double sum = 0.0;
            quality = 0.0;
            wears = 0.0;
            for (int i = 0; i < slots.length; i++) {
                Fitted in = inside.get(slots[i]);
                quality += in == null ? 0.0 : in.quality() * shares[i];
                sum += shares[i];
            }
            quality += engine.quality() * (1.0 - sum);
            double breathes = 1.0;
            for (Fitted in : inside.fitted()) {
                float power = in.part().stat("power");
                breathes += power > 0.0F ? in.good("power") : power;
                shift += in.part().stat("peak");
                squeeze += in.part().stat("squeeze");
                burns *= in.part().stat("burn", 1.0F);
                lumps = Math.max(lumps, in.part().stat("lope"));
            }
            makes = breathes * (1.0 + stat(inside, PartSlot.CRANKSHAFT, "stroke")) * (1.0 + 0.03 * squeeze) * (1.0 + 0.5 * (shift - 1.0));
            flat = stat(inside, PartSlot.CAMSHAFT, "flat") > 0.0 ? stat(inside, PartSlot.CAMSHAFT, "flat") : FLAT;
            // What floats, stretches or flies apart first.
            double pan = stat(inside, PartSlot.OIL_PAN, "revs");
            revs = Math.min(Math.min(STOCK_REVS + stat(inside, rotary ? PartSlot.GASKETS : PartSlot.VALVETRAIN, "revs")
                    + stat(inside, PartSlot.TIMING, "revs"), 1.20 + stat(inside, PartSlot.PISTONS, "revs")),
                    Math.min(rotary ? 9.0 : 1.22 + stat(inside, PartSlot.RODS, "revs"), 1.25 + stat(inside, PartSlot.CRANKSHAFT, "revs"))) + pan;
            strong = Double.MAX_VALUE;
            for (PartSlot slot : Engines.slots(part)) {
                Fitted in = inside.get(slot);
                double holds = in == null ? 0.0 : in.good(slot == PartSlot.GASKETS ? "seals" : "strong");
                if (holds > 0.0 && holds < strong) {
                    strong = holds;
                    weak = slot;
                }
            }
            strong = weak == null ? STOCK_STRONG : strong;
            Fitted pistons = inside.get(PartSlot.PISTONS);
            Fitted crank = inside.get(PartSlot.CRANKSHAFT);
            wears = (pistons == null ? 1.0 : pistons.wear() * 0.6) + (crank == null ? 0.4 : crank.wear() * 0.4);
            wears *= stat(inside, PartSlot.OIL_PAN, "oils") > 0.0 ? stat(inside, PartSlot.OIL_PAN, "oils") : 1.0;
        }

        // ---- the pressure of it all ----
        this.compression = part == null || electric ? 0.0 : (diesel ? 17.0 : 9.5) + squeeze;
        this.knock = part == null || electric || diesel ? 0.0
                : Math.max(0.0, 0.45 + 0.8 * boost + 0.09 * squeeze + 0.035 * spark - 0.05 * mixture - (build.has(PartSlot.IGNITION, "ignition_race") ? 0.08 : 0.0));
        double knocking = Math.max(0.0, knock - 1.0);
        double pressure = (1.0 + boost) * (1.0 + 0.035 * squeeze) * (1.0 + 0.01 * spark) * (1.0 + knocking);
        // (An electric motor in one piece never minds: nobody can turn it up.)
        this.strain = part == null || electric && !built ? 0.0 : electric ? amps / strong : pressure / strong;
        this.goodFor = part == null || electric ? 0.0 : Math.max(0.0, strong * (1.0 + boost) / pressure - 1.0) * PSI;
        this.weakest = weak;

        // ---- its curve ----
        double rpm = part == null ? 1.0 : part.stat("rpm", 6000.0F);
        this.flat = flat;
        this.fall = 1.0 / ((1.0 - flat) * (3.0 - flat));
        this.peak = rpm * shift;
        this.redline = part == null ? 0.0 : electric && !built ? rpm : rpm * revs;
        this.corner = corner;
        this.regen = electric ? Math.max(0.2, brakes) : 0.0;
        this.idle = part == null || electric ? 0.0 : (diesel ? 650.0 : 800.0) + 250.0 * lumps;
        this.peakRpm = Math.min(peak, redline);
        double whole = part == null ? 0.0 : part.stat("hp") * quality * makes * tuned * (1.0 - 0.6 * knocking);
        this.most = whole;
        this.horsepower = part == null ? 0.0 : power(peakRpm);
        this.lope = lumps;

        this.burn = burns * (1.0 - 0.015 * squeeze) * (1.0 + 0.06 * mixture);
        this.heat = electric ? amps : (1.0 - 0.05 * mixture) * (1.0 + 0.01 * spark) * (1.0 + knocking);
        this.wear = wears * (1.0 + 20.0 * Math.max(0.0, strain - 1.0) + 8.0 * knocking);
        this.spread = !built || electric ? 1.0 : spread(flat, fall, redline / peak) / spread(FLAT, 1.0 / ((1.0 - FLAT) * (3.0 - FLAT)), STOCK_REVS);
    }

    private static double good(Build build, PartSlot slot) {
        Fitted fitted = build.get(slot);
        return fitted == null ? 0.0 : fitted.good("power");
    }

    private static double stat(Build build, PartSlot slot, String name) {
        CustomPart part = build.part(slot);
        return part == null ? 0.0 : part.stat(name);
    }

    /** Horsepower at the flywheel, turning at {@code rpm} with the pedal down: none past its redline. */
    public double power(double rpm) {
        if (rpm <= 0.0 || most <= 0.0 || rpm > redline * 1.0001) {
            return 0.0;
        }
        double r = rpm / peak;
        if (electric) {
            return most * Math.min(1.0, r / corner); // all its torque from nothing, then all its power
        }
        return most * shape(r, flat, fall);
    }

    /** Its power turning at {@code r} of the revs that peaks at, against what the engine itself makes there. */
    private double shape(double r, double flat, double fall) {
        double torque = Math.max(0.0, 1.0 - fall * (r - flat) * (r - flat));
        return r * torque * (3.0 - flat) / 2.0 * (1.0 + extra + boost * blown(r));
    }

    /** How much of its boost there is, turning at {@code r} of the revs its power peaks at. */
    private double blown(double r) {
        return switch (blows) {
            case 1 -> 1.0; // geared to the crank: all of it, always
            case 2 -> Math.min(1.0, r); // the same, but it's a fan
            default -> { // a turbo has to spool up
                double t = Mth.clamp((r - 0.22) / 0.33, 0.0, 1.0);
                yield t * t * (3.0 - 2.0 * t);
            }
        };
    }

    /** Torque at the flywheel, in newton meters. */
    public double torque(double rpm) {
        return rpm <= 0.0 ? 0.0 : power(rpm) * NM / rpm;
    }

    /** Its most torque, and the revs it's made at. */
    public double[] mostTorque() {
        double[] best = new double[2];
        for (int i = 1; i <= 100; i++) {
            double rpm = Math.max(1.0, redline * i / 100.0);
            if (torque(rpm) > best[0]) {
                best = new double[] {torque(rpm), rpm};
            }
        }
        return best;
    }

    /** The power over the top half of the revs, where it's driven, as a share of the best, for a curve that ends at {@code revs}. */
    private double spread(double flat, double fall, double revs) {
        double sum = 0.0;
        for (int i = 0; i <= 10; i++) {
            sum += shape(revs * (0.5 + 0.05 * i), flat, fall);
        }
        return sum / 11.0 / shape(Math.min(1.0, revs), flat, fall);
    }

    /** Whether something in it's about to break, worked hard. */
    public boolean isOverstrained() {
        return strain > BREAKS;
    }

    public boolean isKnocking() {
        return knock > 1.0;
    }

    /** What the turbo or supercharger on {@code build} is set to blow, in psi. */
    static double psi(Build build) {
        Fitted blower = build.get(PartSlot.BOOST);
        if (blower == null) {
            return 0.0;
        }
        double psi = switch (blower.part().id()) {
            case "turbo_twin" -> 12.0;
            case "supercharger_roots" -> 10.0;
            case "supercharger_centrifugal" -> 9.0;
            default -> 8.0;
        };
        return psi * blower.quality() * (1.0 + 0.1 * blower.setting());
    }
}
