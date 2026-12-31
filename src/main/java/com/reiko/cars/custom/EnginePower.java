package com.reiko.cars.custom;

import com.reiko.cars.blower.BlowerCurve;
import com.reiko.cars.blower.Blowers;
import com.reiko.cars.fuel.FuelCurve;
import com.reiko.cars.fuel.FuelSystems;
import com.reiko.cars.tune.Managed;
import com.reiko.cars.tune.Table;
import com.reiko.cars.turbo.BoostCurve;
import com.reiko.cars.turbo.Plumbing;
import com.reiko.cars.turbo.Spool;
import com.reiko.cars.turbo.TurboCurve;
import com.reiko.cars.turbo.Turbos;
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
 *
 * <p>With an engine computer in the car it's the maps in that which say when the spark comes and how much fuel there is, at every speed it turns
 * at ({@link Managed}), and not one setting for all of them. Then where it knocks and how hard it's pressed are what they are at the worst of its revs.
 *
 * <p>A turbo that's been built by hand has a curve of its own, for how big its wheels are ({@link TurboCurve}), and takes a while to spin up on the road.
 * So has a supercharger, for its rotors and its pulleys ({@link BlowerCurve}); that's there at once, and takes some of the engine's power to turn.
 *
 * <p>So has a carburetor, or a fuel injection ({@link FuelCurve}): how much of the air gets by, and how rich it is, at every speed it turns at. What's true of an engine
 * with a computer is true of one with those: it's judged by the worst of its revs.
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
    private static final PartSlot[] MAKES = {PartSlot.CRANKSHAFT, PartSlot.RODS, PartSlot.PISTONS, PartSlot.HEADS, PartSlot.CAMSHAFT, PartSlot.VALVETRAIN, PartSlot.TIMING, PartSlot.BARRELS};
    private static final double[] SHARES = {0.10, 0.05, 0.20, 0.20, 0.15, 0.05, 0.05, 0.10};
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
    /** What a turbo that's been built by hand does on it, or null for any other sort or none; and what's between the blower and the engine, if anything. */
    @Nullable
    public final TurboCurve turbo;
    /** The same of a supercharger that's been built by hand. */
    @Nullable
    public final BlowerCurve supercharger;
    public final Plumbing plumbing;
    /** What a carburetor or a fuel injection that's been built by hand does for it, or null for any other sort. */
    @Nullable
    public final FuelCurve fuel;
    /** What it's squeezed to, against 1: "9.5". 0 for an electric motor. */
    public final double compression;
    /** The pressure in it against what its weakest part takes: over 1, it wears out fast, and past {@link #BREAKS}, something breaks. */
    public final double strain;
    /** The most boost it'd take before that, in psi, as it's built and set. */
    public final double goodFor;
    /** What gives first: one of the parts in it, or {@link PartSlot#ENGINE} for a block that somebody's cast. Null for an engine in one piece. */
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

    /** The computer that runs it, or null if nothing's been put in the way of what it came with. */
    @Nullable
    public final Managed managed;
    /** The revs its own parts are good for, whatever a computer lets it turn to; and those it's hardest on itself at. */
    public final double safeRevs;
    public final double worstRpm;

    /** What could go: how far past what it takes that is, the part, why, and the revs it's at. {@code part} is null for an engine in one piece. */
    public record Risk(double over, @Nullable PartSlot part, Cause cause, double rpm) {
    }

    /** Why an engine goes. */
    public enum Cause {
        /** More pressure than it's built for; the mixture going off by itself; too little fuel; or turning too fast. */
        PRESSURE, KNOCK, LEAN, REVS
    }

    private final boolean electric;
    /** What the dials on its ignition and its fuel pump are set to, for as long as there's no computer that sees to that. */
    private final int spark;
    private final int mixture;
    private final double squeezed;
    private final double coolSpark;
    @Nullable
    private final PartSlot flies;
    @Nullable
    private final PartSlot burnsThrough;
    /** Its curve, without its boost and its bolt-ons: where the torque peaks, how fast it falls away, and where the power would peak. */
    private final double flat;
    private final double fall;
    private final double peak;
    private final double most;
    /** Whichever of those it has. */
    @Nullable
    private final BoostCurve curve;
    private final double extra;
    private final int blows;
    /** What headers that somebody's made do for it at each speed it turns at, or null if it hasn't any; and how well those are made. */
    @Nullable
    private final com.reiko.cars.headers.HeaderFlow headers;
    private final double headersMade;
    /** How hot its boost is, against an ordinary turbo's with nothing to cool it; and what there is to knock for, with the exhaust backing up. */
    private final double hot;
    private final double backs;
    /** The psi it's set to, for one in one piece. */
    private final double set;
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
        this.managed = Managed.of(engine, build);
        int spark = electric || diesel || managed != null ? 0 : Dial.TIMING.get(build);
        int mixture = electric || managed != null && !FuelSystems.isCarbureted(build) ? 0 : Dial.MIXTURE.get(build);
        this.spark = spark;
        this.mixture = mixture;
        boolean belted = Blowers.isBuilt(blower);
        this.plumbing = blower == null ? Plumbing.NONE : belted ? Blowers.plumbing(build) : Turbos.plumbing(build);
        double blown = blower == null || belted || Turbos.isBuilt(blower) || Turbos.leaks(build) ? 0.0 : blower.good("power") * turnedUp(blower, managed);
        this.blows = blower == null ? 0 : blower.part().is("supercharger_roots") ? 1 : blower.part().is("supercharger_centrifugal") ? 2 : 3;
        this.extra = electric ? 0.0 : good(build, PartSlot.INTAKE) + good(build, PartSlot.IGNITION) + good(build, PartSlot.EXHAUST) + MufflerPipes.power(build, part)
                + (build.has(PartSlot.EXHAUST_TIPS) ? build.part(PartSlot.EXHAUST_TIPS).stat("power") : 0.0)
                + (build.has(PartSlot.EXHAUST) || engine == null ? 0.0 : 0.02)
                - (belted && !Blowers.isHead(blower.part()) && !Blowers.blows(build) ? Blowers.DEAD_WEIGHT : 0.0); // (it's in the way, if it isn't turning)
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
        PartSlot fast = null;
        PartSlot thin = null;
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
                if (!Engines.slots(part).contains(slots[i])) {
                    continue; // (only a motorcycle's has barrels, and a two-stroke has no valves)
                }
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
            makes = breathes * (1.0 + stat(inside, PartSlot.CRANKSHAFT, "stroke")) * (1.0 + stat(inside, PartSlot.BARRELS, "bore")) * (1.0 + 0.03 * squeeze) * (1.0 + 0.5 * (shift - 1.0));
            flat = stat(inside, PartSlot.CAMSHAFT, "flat") > 0.0 ? stat(inside, PartSlot.CAMSHAFT, "flat") : FLAT;
            // What floats, stretches or flies apart first.
            double pan = stat(inside, PartSlot.OIL_PAN, "revs");
            revs = Math.min(Math.min(STOCK_REVS + stat(inside, rotary ? PartSlot.GASKETS : PartSlot.VALVETRAIN, "revs")
                    + stat(inside, PartSlot.TIMING, "revs"), 1.20 + stat(inside, PartSlot.PISTONS, "revs") + stat(inside, PartSlot.BARRELS, "revs")),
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
            if (engine.good("strong") > 0.0 && engine.good("strong") < strong) { // (what it's cast from, if somebody's cast it: a foundry's own never crack first)
                strong = engine.good("strong");
                weak = PartSlot.ENGINE;
            }
            strong = weak == null ? STOCK_STRONG : strong;
            fast = rotary ? PartSlot.GASKETS : Engines.isTwoStroke(part) ? PartSlot.RODS : 1.22 + stat(inside, PartSlot.RODS, "revs") < STOCK_REVS + 0.06 + stat(inside, PartSlot.VALVETRAIN, "revs") ? PartSlot.RODS : PartSlot.VALVETRAIN;
            thin = inside.has(PartSlot.GASKETS) && inside.has(PartSlot.PISTONS) && inside.get(PartSlot.GASKETS).good("seals") < inside.get(PartSlot.PISTONS).good("strong")
                    ? PartSlot.GASKETS : PartSlot.PISTONS;
            Fitted pistons = inside.get(PartSlot.PISTONS);
            Fitted crank = inside.get(PartSlot.CRANKSHAFT);
            wears = (pistons == null ? 1.0 : pistons.wear() * 0.6) + (crank == null ? 0.4 : crank.wear() * 0.4);
            wears *= stat(inside, PartSlot.OIL_PAN, "oils") > 0.0 ? stat(inside, PartSlot.OIL_PAN, "oils") : 1.0;
        }

        // ---- its curve ----
        double rpm = part == null ? 1.0 : part.stat("rpm", 6000.0F);
        this.flat = flat;
        this.fall = 1.0 / ((1.0 - flat) * (3.0 - flat));
        this.peak = rpm * shift;
        com.reiko.cars.headers.HeaderDesign pipes = part == null || electric ? null : HeaderPipes.of(build);
        this.headers = pipes == null ? null : pipes.flow(part.stat("litres", 2.0F), peak);
        this.headersMade = pipes == null ? 1.0 : build.get(PartSlot.HEADERS).quality();
        this.safeRevs = part == null ? 0.0 : electric && !built ? rpm : rpm * revs;
        this.redline = safeRevs * (managed == null ? 1.0 : managed.limit());
        this.corner = corner;
        this.regen = electric ? Math.max(0.2, brakes) : 0.0;
        this.weakest = weak;
        this.flies = fast;
        this.burnsThrough = thin;

        // ---- the pressure of it all ----
        this.compression = part == null || electric ? 0.0 : (diesel ? 17.0 : 9.5) + squeeze;
        this.squeezed = squeeze;
        this.coolSpark = part == null || electric || diesel ? Double.NaN : 0.45 + 0.09 * squeeze - (build.has(PartSlot.IGNITION, "ignition_race") ? 0.08 : 0.0) - com.reiko.cars.cooling.CoolingSystem.calms(build); // (a cool one knocks later)
        double whole = part == null ? 0.0 : part.stat("hp") * quality * makes;
        boolean fed = FuelSystems.isWhole(build.get(PartSlot.INTAKE));
        double alone = whole * (managed == null && !fed ? tuned : 1.0);
        this.turbo = blower == null ? null : Turbos.curve(engine, build, managed, turning -> alone * plain(turning / peak, this.flat, fall) * (1.0 + extra + headed(turning)), redline, PSI);
        this.supercharger = !belted ? null : Blowers.curve(engine, build, turning -> alone * plain(turning / peak, this.flat, fall) * (1.0 + extra + headed(turning)), redline);
        this.curve = turbo != null ? turbo : supercharger;
        if (curve != null) {
            this.boost = curve.mostWorth();
            this.hot = 0.35 + 0.65 * curve.warmth();
            this.backs = 0.5 * curve.backsUp();
            this.set = curve.mostPsi();
        } else {
            this.set = blown <= 0.0 ? 0.0 : psi(build);
            double pushed = Math.max(0.0, set - plumbing.drops(alone * (1.0 + blown)));
            // (Without anything to cool it, it's what it always was.)
            this.boost = !plumbing.isCooled() || set <= 0.0 ? blown : plumbing.worth(pushed, Plumbing.ORDINARY, alone * (1.0 + blown), set / blown);
            this.hot = !plumbing.isCooled() ? 1.0 : 0.35 + 0.65 * plumbing.warm(pushed, Plumbing.ORDINARY, alone * (1.0 + blown));
            this.backs = 0.0;
        }
        this.fuel = !fed ? null : FuelCurve.of(engine, build, turning -> whole * shape(turning / peak, this.flat, fall), turning -> boost * blown(turning / peak), this::psiAt, blower != null && Blowers.isOnTop(blower.part()), redline);
        this.lope = Math.max(managed == null ? lumps : Math.max(lumps, managed.lope()), fuel == null ? 0.0 : fuel.lope);
        this.idle = part == null || electric ? 0.0 : (diesel ? 650.0 : 800.0) + 250.0 * lope;
        if (managed == null && fuel == null) {
            this.knock = Double.isNaN(coolSpark) ? 0.0 : Math.max(0.0, coolSpark + 0.8 * boost * hot + backs + 0.035 * spark - 0.05 * mixture);
            double knocking = Math.max(0.0, knock - 1.0);
            double pressure = (1.0 + boost) * (1.0 + 0.035 * squeeze) * (1.0 + 0.01 * spark) * (1.0 + knocking);
            // (An electric motor in one piece never minds: nobody can turn it up.)
            this.strain = part == null || electric && !built ? 0.0 : electric ? amps / strong : pressure / strong;
            this.goodFor = part == null || electric ? 0.0 : Math.max(0.0, strong * (1.0 + boost) / pressure - 1.0) * perShare();
            this.most = whole * tuned * (1.0 - 0.6 * knocking);
            this.worstRpm = Math.min(peak, redline);
            this.peakRpm = curve == null && headers == null ? Math.min(peak, redline) : bestRevs();
            this.burn = burns * (1.0 - 0.015 * squeeze) * (1.0 + 0.06 * mixture) * sips();
            this.heat = electric ? amps : (1.0 - 0.05 * mixture) * (1.0 + 0.01 * spark) * (1.0 + knocking) * keepsCool(pipes);
        } else {
            // At every speed it turns at with the pedal down: the worst of them is what it's judged by.
            this.most = whole;
            double knocks = 0.0;
            double presses = 0.0;
            double at = redline;
            double best = 0.0;
            double bestAt = redline;
            double warms = 0.0;
            for (int i = 6; i <= 40; i++) {
                double turning = redline * i / 40.0;
                knocks = Math.max(knocks, knockAt(turning));
                if (pressureAt(turning) > presses) {
                    presses = pressureAt(turning);
                    at = turning;
                }
                if (power(turning) > best) {
                    best = power(turning);
                    bestAt = turning;
                }
                warms += (1.0 - 0.05 * richAt(turning)) * (1.0 + 0.01 * earlyAt(turning)) * (1.0 + Math.max(0.0, knockAt(turning) - 1.0)) / 35.0;
            }
            this.knock = knocks;
            this.strain = presses / strong;
            this.goodFor = Math.max(0.0, strong * (1.0 + boost) / presses - 1.0) * perShare();
            this.worstRpm = at;
            this.peakRpm = bestAt;
            this.burn = burns * (1.0 - 0.015 * squeeze) * (managed == null ? 1.0 : managed.burns()) * (1.0 + 0.06 * mixture) * (fuel == null ? 1.0 : fuel.burns) * sips();
            this.heat = Math.max(0.5, warms) * (managed == null ? 1.0 : managed.runsHot()) * keepsCool(pipes);
        }
        this.horsepower = part == null ? 0.0 : power(peakRpm);
        this.wear = wears * (1.0 + 20.0 * Math.max(0.0, strain - 1.0) + 8.0 * Math.max(0.0, knock - 1.0) + 10.0 * Math.max(0.0, redline / Math.max(1.0, safeRevs) - 1.0));
        this.spread = (curve != null ? spreadBuilt() : !built || electric ? 1.0 : spread(flat, fall, redline / peak) / spread(FLAT, 1.0 / ((1.0 - FLAT) * (3.0 - FLAT)), STOCK_REVS)) * spreadFed() * spreadHeaded();
    }

    /** How much more it drinks for having to turn a supercharger that's been built by hand. */
    private double sips() {
        return supercharger == null ? 1.0 : 1.0 + supercharger.blower.sips();
    }


    /** How hot everything round it runs, with what headers let out: what's wrapped up or coated keeps it in the pipes. */
    private static double keepsCool(@Nullable com.reiko.cars.headers.HeaderDesign headers) {
        return headers == null ? 1.0 : 1.0 - 0.07 * (1.0 - headers.warm());
    }

    /** What headers of somebody's own add at {@code rpm}, as a share of what the engine makes by itself: better made, they add more, and are no more in the way. */
    private double headed(double rpm) {
        if (headers == null) {
            return 0.0;
        }
        double gain = headers.gain(rpm);
        return gain > 0.0 ? gain * headersMade : gain / Math.max(0.5, headersMade);
    }

    /** What the headers on it do, or null if it hasn't any of somebody's own. */
    @Nullable
    public com.reiko.cars.headers.HeaderFlow headers() {
        return headers;
    }

    /** What a blower's set to, against how it came: by the dial on it, or by a computer that sees to that. */
    private static double turnedUp(Fitted blower, @Nullable Managed managed) {
        return managed != null && managed.setsBoost() ? 1.0 + managed.tune.boost() / 100.0 : 1.0 + 0.1 * blower.setting();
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
        return most * shape(r, flat, fall) * (managed == null && fuel == null ? 1.0 : tunedAt(rpm));
    }

    // ---- with a computer running it, or something built by hand feeding it, at each speed it turns ----

    /** How much of its boost is up at {@code rpm} with the pedal down, as a row of the maps. */
    public double loadAt(double rpm) {
        return Managed.load(boost <= 0.0 ? 0.0 : blown(rpm / peak));
    }

    /** How far up the maps {@code rpm} is, as a share of the revs it's good for. */
    public double mapAt(double rpm) {
        return safeRevs <= 0.0 ? 0.0 : rpm / safeRevs;
    }

    /** How many steps too rich carburetors that somebody's built make it with the pedal half way, which is what's to be seen on its plugs; 0 with anything else. */
    public double cruises() {
        return fuel == null || !fuel.carbureted ? 0.0 : richAt(redline * 0.5);
    }

    /** Steps richer than the factory had it at {@code rpm}, with the pedal down. (There's nothing a computer can do about what goes down a carburetor.) */
    public double richAt(double rpm) {
        double set = managed == null || fuel != null && fuel.carbureted ? mixture : managed.fuel(mapAt(rpm), loadAt(rpm));
        return fuel == null ? managed == null ? 0.0 : set : set + fuel.richAt(rpm);
    }

    private double knockAt(double rpm, double early) {
        return Double.isNaN(coolSpark) ? 0.0 : Math.max(0.0, coolSpark + (0.8 * boost * hot + backs) * blown(rpm / peak) + 0.035 * early - 0.05 * richAt(rpm) + (managed == null ? 0.0 : managed.knocks(mapAt(rpm), loadAt(rpm))) - (fuel == null ? 0.0 : fuel.cools));
    }

    /** Degrees earlier than the factory had it at {@code rpm}, less what the computer's taken back if it's one that does. */
    public double earlyAt(double rpm) {
        if (managed == null) {
            return fuel == null ? 0.0 : spark;
        }
        double early = managed.spark(mapAt(rpm), loadAt(rpm));
        return managed.saved(early, knockAt(rpm, early));
    }

    /** How near to knocking it is at {@code rpm}: over 1, it is. */
    public double knockAt(double rpm) {
        return managed == null && fuel == null ? knock : knockAt(rpm, earlyAt(rpm));
    }

    /** What presses on everything in it at {@code rpm}, against an ordinary engine with no boost. */
    private double pressureAt(double rpm) {
        return (1.0 + boost * blown(rpm / peak)) * (1.0 + 0.035 * squeezed) * (1.0 + 0.01 * Math.max(-10.0, earlyAt(rpm))) * (1.0 + Math.max(0.0, knockAt(rpm) - 1.0));
    }

    /** The pressure in it at {@code rpm}, with the pedal down, against what its weakest part takes: at the worst of its revs that's its {@link #strain}. */
    public double pressedAt(double rpm) {
        return strain <= 0.0 ? 0.0 : strain * pressureAt(rpm) / Math.max(1.0E-6, managed == null && fuel == null ? pressureAt(peak) : pressureAt(worstRpm));
    }

    /** What the maps make of it at {@code rpm}, against what the factory's do; and what gets by its carburetor. Past what its valves can follow, less and less. */
    private double tunedAt(double rpm) {
        double revs = mapAt(rpm);
        return (managed == null ? dialed(spark, richAt(rpm)) : managed.makes(revs, loadAt(rpm), earlyAt(rpm), richAt(rpm))) * (fuel == null ? 1.0 : fuel.letsAt(rpm)) * (1.0 - 0.6 * Math.min(1.0, Math.max(0.0, knockAt(rpm) - 1.0))) * Math.max(0.3, 1.0 - 1.5 * Math.max(0.0, revs - 1.0));
    }

    /** What it makes with its spark so many degrees early, and so many steps rich, with nobody but whoever's got the screwdriver to see to that. */
    private static double dialed(double early, double rich) {
        return (1.0 + 0.012 * early - 0.001 * early * early) * Math.max(0.1, 1.0 + 0.016 * rich - 0.008 * rich * rich);
    }

    /** The boost there is at {@code rpm}, as a share of what's asked for. */
    public double boostAt(double rpm) {
        return boost <= 0.0 ? 0.0 : blown(rpm / peak);
    }

    /**
     * What's likeliest to go in it, worked hard, or null if it takes all it's given. Without a computer that's only ever its weakest part, for the pressure. With
     * one, it's also the pistons or the gaskets that knocking hammers to bits, a piston melted for want of fuel, or whatever flies apart past its redline.
     */
    @Nullable
    public Risk risk() {
        Risk worst = isOverstrained() ? new Risk(strain - BREAKS, weakest, Cause.PRESSURE, worstRpm) : null;
        if (managed == null && fuel == null) {
            return worst;
        }
        if (worst != null) {
            double rich = richAt(worstRpm);
            Cause cause = rich < -2.0 && boost > 0.0 ? Cause.LEAN : knockAt(worstRpm) > 1.05 ? Cause.KNOCK : Cause.PRESSURE;
            worst = new Risk(worst.over, weakest == null ? null : cause == Cause.LEAN ? PartSlot.PISTONS : cause == Cause.KNOCK ? burnsThrough : weakest, cause, worstRpm);
        }
        for (int i = 6; i <= 40; i++) {
            double rpm = redline * i / 40.0;
            double hammers = (knockAt(rpm) - 1.18) * 0.8;
            double melts = !Double.isNaN(coolSpark) && loadAt(rpm) > Table.FULL ? (-richAt(rpm) - 4.0) * 0.06 * (loadAt(rpm) - Table.FULL) : 0.0;
            if (hammers > 0.0 && (worst == null || hammers > worst.over)) {
                worst = new Risk(hammers, burnsThrough, richAt(rpm) < -3.0 ? Cause.LEAN : Cause.KNOCK, rpm);
            }
            if (melts > 0.0 && (worst == null || melts > worst.over)) {
                worst = new Risk(melts, burnsThrough == null ? null : PartSlot.PISTONS, Cause.LEAN, rpm);
            }
        }
        double flying = (redline / Math.max(1.0, safeRevs) - 1.03) * 2.5;
        return flying > 0.0 && (worst == null || flying > worst.over) ? new Risk(flying, flies, Cause.REVS, redline) : worst;
    }

    /** Its power turning at {@code r} of the revs that peaks at, against what the engine itself makes there. */
    private double shape(double r, double flat, double fall) {
        if (curve != null) {
            return plain(r, flat, fall) * (1.0 + extra + headed(r * peak) + curve.worthAt(r * peak)) * curve.leavesAt(r * peak);
        }
        return plain(r, flat, fall) * (1.0 + extra + headed(r * peak) + boost * blown(r));
    }

    /** What that'd be with ready-made pipes on it. */
    private double unheaded(double r, double flat, double fall) {
        return curve != null || headers == null ? shape(r, flat, fall) : plain(r, flat, fall) * (1.0 + extra + boost * (blows == 3 ? spools(r) : blown(r)));
    }

    /** How much more there is over all the revs it's driven at than what headers do for it at its best would say: long pipes help where it isn't, and short ones only there. */
    private double spreadHeaded() {
        if (headers == null || curve != null) { // (for a turbo or a supercharger that's built up by hand, that's in what's been worked out already)
            return 1.0;
        }
        double has = 0.0;
        double most = 0.0;
        double had = 0.0;
        double hadMost = 0.0;
        for (int i = 0; i <= 14; i++) {
            double r = redline / peak * (0.3 + 0.05 * i);
            has += shape(r, flat, fall);
            most = Math.max(most, shape(r, flat, fall));
            had += unheaded(r, flat, fall);
            hadMost = Math.max(hadMost, unheaded(r, flat, fall));
        }
        return Mth.clamp(has / most / (had / hadMost), 0.9, 1.12);
    }

    /** The same with nothing bolted to it. */
    private static double plain(double r, double flat, double fall) {
        double torque = Math.max(0.0, 1.0 - fall * (r - flat) * (r - flat));
        return r * torque * (3.0 - flat) / 2.0;
    }

    /** How much of its boost there is, turning at {@code r} of the revs its power peaks at. */
    private double blown(double r) {
        if (turbo != null) {
            return turbo.boost <= 0.0 ? 0.0 : turbo.worthAt(r * peak) / turbo.boost;
        }
        if (supercharger != null) {
            return supercharger.most <= 0.0 ? 0.0 : supercharger.psiAt(r * peak) / supercharger.most;
        }
        return switch (blows) {
            case 1 -> 1.0; // geared to the crank: all of it, always
            case 2 -> Math.min(1.0, r); // the same, but it's a fan
            default -> spools(headers == null ? r : r / headers.wakes); // a turbo has to spool up
        };
    }

    /** How much of an ordinary turbo's boost is up, turning at {@code r} of the revs its engine's power peaks at. */
    private static double spools(double r) {
        double t = Mth.clamp((r - 0.22) / 0.33, 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    /** About how many psi there are to each engine's worth of boost. */
    private double perShare() {
        return curve == null || curve.mostWorth() < 0.05 ? PSI : curve.mostPsi() / curve.mostWorth();
    }

    /** The revs its power's best at, with a blower that has ideas of its own about that. */
    private double bestRevs() {
        double best = 0.0;
        double at = redline;
        for (int i = 20; i <= 100; i++) {
            if (power(redline * i / 100.0) > best) {
                best = power(redline * i / 100.0);
                at = redline * i / 100.0;
            }
        }
        return at;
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
            sum += unheaded(revs * (0.5 + 0.05 * i), flat, fall);
        }
        return sum / 11.0 / unheaded(Math.min(1.0, revs), flat, fall);
    }

    /** The same with a turbo or a supercharger that's been built by hand, against the same boost from an ordinary one: what wakes up late has less of it to drive with, and what's there from the
     * start has more. */
    private double spreadBuilt() {
        double sum = 0.0;
        double plain = 0.0;
        double most = 0.0;
        double plainMost = 0.0;
        for (int i = 0; i <= 14; i++) {
            double r = redline / peak * (0.3 + 0.05 * i);
            double has = shape(r, flat, fall);
            double would = plain(r, flat, fall) * (1.0 + extra + boost * spools(r));
            sum += has;
            plain += would;
            most = Math.max(most, has);
            plainMost = Math.max(plainMost, would);
        }
        return most <= 0.0 || plain <= 0.0 ? 1.0 : Mth.clamp(sum / most / (plain / plainMost), 0.4, 1.4);
    }

    /** How well what's been built to feed it does that low down, where it's driven, against how well it does it at its best. */
    private double spreadFed() {
        if (fuel == null) {
            return 1.0;
        }
        double sum = 0.0;
        for (int i = 0; i < 12; i++) {
            double rpm = redline * (0.25 + 0.06 * i);
            sum += fuel.letsAt(rpm) * dialed(0.0, managed == null || fuel.carbureted ? richAt(rpm) : fuel.richAt(rpm)) / 12.0;
        }
        return Mth.clamp(sum / Math.max(0.2, fuel.letsAt(peakRpm) * dialed(0.0, managed == null || fuel.carbureted ? richAt(peakRpm) : fuel.richAt(peakRpm))), 0.6, 1.25);
    }

    /** Whether something in it's about to break, worked hard. */
    public boolean isOverstrained() {
        return strain > BREAKS;
    }

    public boolean isKnocking() {
        return knock > 1.0;
    }

    /** The boost there is at {@code rpm} with the pedal down, in psi, once it's had time to come up. */
    public double psiAt(double rpm) {
        return curve != null ? curve.psiAt(rpm) : boost <= 0.0 ? 0.0 : set * boostAt(rpm);
    }

    /** The most boost there is anywhere, in psi. */
    public double mostPsi() {
        return set;
    }

    /** What it makes at {@code rpm} with its turbo spun up as far as {@code spool} has it, against what it would once that's had time to come up. */
    public double spooled(double rpm, Spool spool) {
        return turbo == null ? 1.0 : spool.share(turbo, rpm, extra);
    }

    /**
     * How hard it pulls just now against how it does on the whole, for a car that shifts for itself: less than it might while its turbo's still waking up, and a
     * bit more once it has.
     */
    public double surges(double rpm, Spool spool) {
        if (turbo == null) {
            return 1.0;
        }
        double all = 0.0;
        for (int i = 0; i < 6; i++) {
            all += turbo.worthAt(redline * (0.5 + 0.1 * i)) / 6.0;
        }
        double full = turbo.psiAt(rpm);
        double now = turbo.worthAt(rpm) * (full <= 0.01 ? 0.0 : Math.min(1.0, spool.psi() / full));
        return Mth.clamp((1.0 + extra + now) / (1.0 + extra + all), 0.35, 1.12);
    }

    /** What the turbo or supercharger on {@code build} is set to blow, in psi. */
    public static double psi(Build build) {
        Fitted blower = build.get(PartSlot.BOOST);
        if (blower == null) {
            return 0.0;
        }
        if (Turbos.isBuilt(blower)) {
            return Turbos.asks(blower, Managed.of(build.get(PartSlot.ENGINE), build));
        }
        if (Blowers.isBuilt(blower)) { // (nobody sets that: it's the pulleys that do)
            return new EnginePower(build.get(PartSlot.ENGINE), build).mostPsi();
        }
        double psi = switch (blower.part().id()) {
            case "turbo_twin" -> 12.0;
            case "supercharger_roots" -> 10.0;
            case "supercharger_centrifugal" -> 9.0;
            default -> 8.0;
        };
        return psi * blower.quality() * turnedUp(blower, Managed.of(build.get(PartSlot.ENGINE), build));
    }
}
