package com.reiko.cars.custom;

import com.reiko.cars.axles.Axles;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.cooling.CoolingCurve;
import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.cooling.CoolingText;
import com.reiko.cars.electric.HybridStats;
import com.reiko.cars.electric.PowerPack;
import com.reiko.cars.fuel.FuelSystems;
import com.reiko.cars.fuel.FuelText;
import com.reiko.cars.gears.GearTrain;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.grips.GripShapes;
import com.reiko.cars.setup.Handling;
import com.reiko.cars.tune.Harness;
import com.reiko.cars.turbo.Plumbing;
import com.reiko.cars.turbo.TurboText;
import com.reiko.cars.wheels.Balance;
import com.reiko.cars.wheels.TireDesign;
import com.reiko.cars.wild.Tracks;
import com.reiko.cars.wild.WildStats;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What a custom car can do, worked out from its frame and the parts on it. Speeds are in blocks a tick, as in
 * {@link com.reiko.cars.car.CarType}: an ordinary car does about 0.9, and the fastest finished one 1.3.
 */
public final class BuildStats {
    /** The fastest any custom car goes. */
    public static final double FASTEST = 1.75;

    /** Something between the car and the road: a part it lacks, one that's loose, or one that doesn't go with the rest; and what the place it's in is called. */
    public record Problem(Component where, @Nullable PartSlot slot, Reason reason) {
        public Component text() {
            return Component.translatable("custom.reikocars.problem." + reason.name().toLowerCase(java.util.Locale.ROOT), where);
        }
    }

    public enum Reason {
        MISSING, LOOSE,
        /** An electric motor needs a battery pack where the fuel tank goes, and a single-speed drive. */
        NEEDS_PACK, NEEDS_SINGLE,
        /** There's nothing in its battery case, or nothing looking after what is. */
        EMPTY_PACK, NO_MANAGER,
        /** An engine that burns fuel needs a fuel tank and a gearbox. */
        NEEDS_TANK, NEEDS_GEARS,
        /** What an engine built by hand still needs before it's one. */
        UNFINISHED,
        /** An engine computer that hasn't got the wires it needs on it. */
        NOT_WIRED,
        /** It's half a car, or it's been cut open and not welded up again: at the roof, or in the middle. */
        HALF, ROOF_CUT, FRAME_CUT,
        /** The tubes of a frame of somebody's own design are only tacked together at some of its joints. */
        JOINTS_TACKED,
        /** A tool that's turned by the tractor needs a tongue with a shaft along it; and a drive to all four wheels, a front axle that's driven. */
        NEEDS_SHAFT, NEEDS_DRIVEN_AXLE,
        /** There isn't room under it any more for an axle that's on it. */
        NO_ROOM
    }

    /** What it's all on. */
    public final FrameKind frame;
    /** What its engine makes, all the way up its revs. */
    public final EnginePower engine;
    /** Horsepower at the engine, and what gets to the wheels past the fuel pump, the transmission and the drivetrain. */
    public final double horsepower;
    public final double wheelPower;
    /** The part that's holding the power back, if one is: the fuel pump or the transmission. */
    @Nullable
    public final PartSlot limitedBy;
    /** What there is to say about its turbo or its supercharger, if somebody's built that or what's round it; and about how it's fed, if they've built that. */
    private final List<Component> blown;
    /** The most horsepower the pump and the transmission let through. */
    public final double passes;
    /** Kilograms, with a driver. */
    public final double mass;
    public final double topSpeed;
    /** How fast its gears let it go, and how fast its power would push it. */
    public final double gearSpeed;
    public final double powerSpeed;
    public final double acceleration;
    public final double braking;
    /** How its brakes share the stopping out, and which are whose. */
    public final com.reiko.cars.brakes.Stopping stopping;
    public final double turnRate;
    /** What its springs, its sway bars and the way its wheels are lined up do to the way it drives. */
    public final Handling handling;
    /** What it has more of than two axles, and which of its wheels turn. */
    public final Axles axles;
    /** How well its welds hold it straight: 1, or a little less if they're not very good. */
    public final double stiffness;
    public final double grip;
    /** Grip gained in the wet, and on snow and ice, as shares; and pressed onto the road at speed. */
    public final double wet;
    public final double snow;
    /** How much its wheels shake it at speed, for not being balanced (see {@link Balance#shakes}); and how fast its tires wear for that, and for what they're made of. */
    public final double shake;
    public final double wears;
    /** And how much better it holds on to ice, for the studs in its tires. */
    public final double studs;
    public final double downforce;
    /** How well it does off the road: 0 as badly as any car, 1 as fast as on it. */
    public final double rough;
    public final FuelType fuel;
    public final double fuelPerBlock;
    /** MJ its tank or battery pack holds. */
    public final double tank;
    /** Heat made flat out against what the radiator can shed: over 1.1, it overheats if you keep your foot down. */
    public final double heat;
    /** How well something that's been built by hand cools it at every speed, or null for what comes in one piece, which always cools as much. */
    @Nullable
    public final CoolingCurve cooling;
    /** What the battery holds, and what the alternator puts back against what the car uses. */
    public final double battery;
    public final double charging;
    /** What its alternator makes of that. */
    public final double alternator;
    /** Ticks of nitrous in a full bottle. */
    public final int nitrous;
    /** Whether there's a compressor in it that'll do its tires too: air suspension has one, and so have air lockers. */
    public final boolean airOnBoard;
    /** How many gears its box has, whoever shifts them: 1 in one with a belt. */
    public final int ratios;
    /** The gears its driver can shift for themselves (0 in one that only shifts itself), and whether it's a sequential box. */
    public final int gears;
    public final boolean sequential;
    /** How likely a gear is not to go in, done right: a worn out or badly made box's, 0 to 1. */
    public final double balky;
    /** Whether its shifter's a short one, or its synchros quick ones, which saves a moment at every change. */
    public final boolean quick;
    /** What its gearbox, its driveline and its axle do, for whichever were built up by hand; and how fast each gear of such a gearbox goes at the redline (0 for one that's missing). */
    public final GearTrain train;
    public final double[] tops;
    /** How that works for a driver who shifts it themselves. */
    public final Gearbox.Box box;
    /** What the suspension at each end does while it's driven, if anything. */
    public final Stance.End front;
    public final Stance.End back;
    /** What more pumps in its trunk do for hydraulics: how much harder they throw it, and how much more battery that takes. */
    public final float punch;
    public final float pumpThirst;
    /** What nitrous that somebody's built comes to, or null if there's none, or it isn't all there: see the nitrous package. */
    @Nullable
    public final com.reiko.cars.nitrous.NitrousSpec spray;
    /** The most horsepower its gearbox takes, whether or not the engine makes that; and how much faster than it goes its gears would let it, with more. */
    public final double carries;
    public final double gearRoom;
    /** How much harder it'd pull if its tires held on, and how much harder they'd let it, as shares of what it does. */
    public final double spare;
    private final boolean drivesFront;
    private final boolean drivesRear;
    /** The share of a crash's damage that still gets through. */
    public final double crashShare;
    /** The cage somebody made that's in it, and what it's worth in there, or null if there's none of those: and all that keeps a crash off it but for that. */
    @Nullable
    public final com.reiko.cars.cage.CageFit cage;
    private final double held;
    private final double tough;
    public final int storageRows;
    /** The most rows of storage there can be in anything. */
    public static final int MOST_ROWS = 12;
    /** Whether it has a tow ball, and how well it pulls (0 to 1). */
    public final boolean towBall;
    public final double carry;
    public final float pitch;
    public final float loudness;
    /** What its engine sounds like; and with the valve in its muffler open: the same thing if there isn't one. */
    public final ExhaustNote note;
    public final ExhaustNote openNote;
    /** The same as the packing in its muffler burns out, a step at a time: made when they're asked for. */
    private final ExhaustNote[] burnt = new ExhaustNote[com.reiko.cars.mufflers.MufflerDesign.STEPS + 1];
    private final java.util.function.IntFunction<ExhaustNote> burns;
    /** What plays its radio. */
    public final SoundSystem sound;
    /** All of it in one number: about 100 for an ordinary finished car. */
    public final int score;
    /** On a tractor or a combine: the horsepower it can put into what it's pulling through a field, with the weight and the tires it has. */
    public final double drawbar;
    /** What its tracks, its hull, its monstrous wheels or its jet do for it. */
    public final WildStats wild;
    /** Its battery pack, or null if it has a fuel tank; and what an electric motor does for its engine, or an engine for its electric motor, or null. */
    @Nullable
    public final PowerPack pack;
    @Nullable
    public final HybridStats hybrid;
    public final List<Problem> problems;

    public BuildStats(FrameKind plain, Build build) {
        FrameKind frame = plain.shaped(build.work());
        this.frame = frame;
        boolean bike = frame.bike;
        Sums sums = new Sums(build, frame);
        Fitted engine = build.get(PartSlot.ENGINE);
        CustomPart tankPart = build.part(PartSlot.FUEL_TANK);
        this.fuel = engine != null ? switch ((int) engine.part().stat("fuel")) {
            case 1 -> FuelType.DIESEL;
            case 2 -> FuelType.ELECTRIC;
            default -> FuelType.GASOLINE;
        } : tankPart != null && tankPart.isPack() ? FuelType.ELECTRIC : FuelType.GASOLINE;
        boolean electric = fuel.isElectric();
        this.pack = electric ? PowerPack.of(build) : null;
        this.hybrid = HybridStats.of(build, electric);
        this.tank = tankPart == null || tankPart.isPack() != electric ? 0.0 : electric ? pack.holds : (FuelSystems.holds(build.get(PartSlot.FUEL_TANK)) + stat(build, PartSlot.ROOF_EXTRA, "spare")) * fuel.bucketEnergy;

        // ---- power ----
        this.engine = new EnginePower(engine, build);
        this.horsepower = this.engine.horsepower;
        double power = horsepower;
        PartSlot limit = null;
        double pump = good(build, PartSlot.FUEL_PUMP, "rating");
        if (!electric && pump > 0.0 && power > pump && this.engine.fuel == null) { // (what doesn't get to one that's fed by something built by hand is in its curve already)
            power = pump;
            limit = PartSlot.FUEL_PUMP;
        }
        if (!electric && this.engine.fuel == null && FuelSystems.isAny(build) && power > FuelSystems.passes(build)) {
            power = FuelSystems.passes(build);
            limit = build.has(PartSlot.FUEL_LINES) && FuelSystems.lines(build) <= power ? PartSlot.FUEL_LINES : PartSlot.FUEL_PUMP;
        }
        if (pack != null && pack.modules > 0 && power > pack.push) {
            power = pack.push;
            limit = PartSlot.FUEL_TANK;
        }
        this.train = new GearTrain(build);
        double gearbox = train.hasBox() ? train.clutch : good(build, PartSlot.TRANSMISSION, "rating"); // (one built by hand takes what its clutch holds)
        if (gearbox > 0.0 && power > gearbox) {
            power = gearbox;
            limit = train.hasBox() ? PartSlot.CLUTCH : PartSlot.TRANSMISSION;
        }
        this.limitedBy = limit;
        this.passes = limit == null ? Double.MAX_VALUE : power;
        double loss = train.loss;
        // ---- heat ----
        boolean lit = this.engine.turbo != null && this.engine.plumbing.valve() == Plumbing.Valve.ANTI_LAG; // (fuel that burns in the exhaust isn't going anywhere)
        double hot = engine == null ? 0.0 : power * engine.part().stat("heat", 1.0F) * this.engine.heat * (1.0 + 0.5 * (stat(build, PartSlot.BOOST, "heat") + stat(build, PartSlot.INTAKE, "heat"))) * (lit ? 1.15 : 1.0);
        double rest = electric ? 200.0 : engine != null && engine.part().stat("air") > 0 ? 170.0 : 25.0;
        double better = 1.0 + sums.cool + (build.has(PartSlot.HOOD) || bike ? 0.0 : 0.12);
        CoolingCurve turning = electric || engine == null || !CoolingSystem.isAny(build) ? null : new CoolingCurve(build, hot, 1.0, this.engine.idle, this.engine.peakRpm, good(build, PartSlot.RADIATOR, "cool"), rest, better);
        this.wheelPower = (power - (turning == null ? 0.0 : Math.min(turning.takes, power * 0.4))) * (1.0 - loss); // (what turns a fan doesn't turn the wheels)
        // What an electric motor adds goes through the gearbox too, unless it has wheels of its own to turn.
        double helped = hybrid == null || !hybrid.isHybrid() ? wheelPower : hybrid.across ? wheelPower + hybrid.assist * (1.0 - hybrid.belted)
                + (Math.min(Math.max(gearbox, power), power + hybrid.assist * hybrid.belted) - power) * (1.0 - loss) : Math.min(Math.max(gearbox, power), power + hybrid.assist) * (1.0 - loss);

        // ---- weight and shape ----
        // (What goes on a garden tractor is a small one of its sort.)
        this.mass = frame.mass + sums.mass * (frame.type == com.reiko.cars.car.CarType.GARDEN_TRACTOR_FRAME ? 0.35 : 1.0) + 75.0;
        double bluff = frame.width / 13.0 * frame.highest / 28.8;
        double open = (build.has(PartSlot.FRONT_END) ? 0.0 : 0.08) + (build.has(PartSlot.HOOD) ? 0.0 : 0.02) + (build.has(PartSlot.WINDSHIELD) ? 0.0 : 0.05)
                + (build.isCovered() ? 0.0 : 0.03) + (build.has(PartSlot.REAR_BODY) ? 0.0 : 0.05) + (build.has(PartSlot.FENDERS) ? 0.0 : 0.02)
                + (build.has(PartSlot.DOOR_FL) && build.has(PartSlot.DOOR_FR) ? 0.0 : 0.02);
        if (bike) { // most of it's the rider, sat out in the wind; a fairing's what helps
            bluff = frame.toy == null ? 0.5 : switch (frame.toy) { // (four wheels out in it as well, or right down under it)
                case QUAD -> 0.72;
                case KART -> 0.48;
                case BUGGY -> 0.8;
                case SLED -> 0.58;
            };
            open = 0.0;
        } else if (frame.farm) { // as tall as it is, and as much out in the wind as it was made to be
            bluff /= 1.6;
            open = 0.0;
        }
        double drag = Math.max(bike ? 0.3 : 0.5, bluff * (1.0 + sums.drag + open + 0.004 * (Dial.FRONT_HEIGHT.get(build) + Dial.REAR_HEIGHT.get(build)) / 2.0)) * (1.0 - 0.2 * (frame.shell == null || frame.shell.lines == null ? 0.0 : frame.shell.lines.slips())); // (and lines that let the wind by)

        // ---- going, stopping and turning ----
        this.handling = Handling.of(frame, build, mass);
        this.axles = new Axles(frame, build);
        double tireGrip = 0.0;
        double wears = 0.0;
        double wet = 0.0;
        boolean across = hybrid != null && hybrid.across;
        double snow = Math.max(stat(build, PartSlot.DRIVETRAIN, "snow"), across ? 0.12 : 0.0);
        double studs = 0.0;
        double rough = sums.rough;
        int stands = frame.wheels + 2 * axles.count;
        for (PartSlot tire : PartSlot.ALL_TIRES) {
            boolean extra = tire.isExtra();
            CustomPart part = extra ? build.part(tire) : Tracks.underneath(build, tire.corner());
            if (part != null && (extra ? axles.get(tire.corner() / 2 - 2) != null : frame.standsOn(tire.corner()))) {
                tireGrip += part.stat("grip", 1.0F) * TireDesign.made(build.get(tire)) / stands;
                wears += TireDesign.wears(build.get(tire)) / stands;
                wet += part.stat("wet") / stands;
                snow += part.stat("snow") / stands;
                studs += part.stat("studs") / stands;
            }
        }
        // (Six tires, or eight, hold on a little better than four, and each of them has less to do.)
        tireGrip *= 1.0 + 0.03 * axles.count;
        wears *= (double) frame.wheels / stands;
        this.grip = tireGrip * (1.0 + sums.grip) * (frame.single && !bike ? 0.94 : 1.0); // three tires hold on a little less than four
        this.shake = Balance.shakes(build);
        this.wears = (wears <= 0.0 ? 1.0 : wears) * Balance.wears(build) * handling.wears;
        this.wet = wet;
        this.snow = snow;
        this.studs = studs;
        // (A motorcycle's sprocket's, or a toy's, is geared one way or the other to begin with.)
        double gearing = Dial.GEARING.get(build) + stat(build, PartSlot.DIFFERENTIAL, "ratio");
        double front = Dial.FRONT_HEIGHT.get(build);
        double rear = Dial.REAR_HEIGHT.get(build);
        double height = (front + rear) / 2.0;
        double gears = build.has(PartSlot.TRANSMISSION) ? build.get(PartSlot.TRANSMISSION).part().stat("gears") * (0.5 + 0.5 * build.get(PartSlot.TRANSMISSION).made())
                : 1.0;
        // (With one gear, an electric motor that revs higher goes faster in it.)
        double spins = electric && engine != null && this.engine.redline > 0.0 ? Math.sqrt(this.engine.redline / engine.part().stat("rpm", 9000.0F)) : 1.0;
        this.tops = train.tops(this.engine.redline, frame.rearRadius);
        double tallest = 0.0;
        for (double top : tops) {
            tallest = Math.max(tallest, top);
        }
        this.gearSpeed = train.hasBox() ? tallest : gears * (train.hasAxle() ? GearTrain.STANDARD / train.drive : 1.0 + 0.05 * gearing) * spins;
        double weighs = Math.pow(1200.0 / mass, 0.06);
        java.util.function.DoubleUnaryOperator goes = with -> 0.90 * Math.pow(Math.max(0.0, with) / 150.0 / drag, 0.36) * weighs;
        this.powerSpeed = goes.applyAsDouble(helped);
        double best = Math.max(1.0, horsepower);
        double most = power;
        // With gears of its own, it goes as fast as whichever has the power to push it there: too tall a gear is no use to it.
        java.util.function.DoubleUnaryOperator makes = revs -> Math.min(most, this.engine.power(revs * this.engine.redline)) / Math.max(1.0, most);
        double flat = Math.min(Math.min(FASTEST, gearSpeed), powerSpeed) * handling.rolls;
        for (int i = 0; train.hasBox() && i < 200 && flat > 0.05; i++) {
            if (goes.applyAsDouble(helped * GearTrain.best(flat, tops, makes)) >= flat) {
                break;
            }
            flat *= 0.99;
        }
        this.wild = new WildStats(frame, build, mass, flat);
        this.topSpeed = flat * wild.pace;
        CustomPart turns = build.part(PartSlot.DRIVETRAIN);
        double traction = Math.min(1.0, (stat(build, PartSlot.DRIVETRAIN, "traction") + (train.hasAxle() ? build.get(PartSlot.DIFFERENTIAL).stat("traction") : good(build, PartSlot.DIFFERENTIAL, "traction")))
                * (frame.rearEngine && !(turns != null && turns.isFrontDrive()) ? 1.1 : 1.0)
                + 0.12 * driven(axles, turns != null && !turns.isFrontDrive()));
        // (Against its own weight a motorcycle has far more power than a car. Not all of that gets to the road.)
        double hauls = 1.0 / Math.pow(mass / (bike ? 750.0 : 1300.0), 0.9);
        double geared = (train.hasBox() ? train.pulls(powerSpeed, tops, makes)
                : stat(build, PartSlot.TRANSMISSION, "pull") * this.engine.spread * (train.hasAxle() ? Math.pow(train.drive / GearTrain.STANDARD, 0.4) : 1.0 - 0.035 * gearing))
                * (1.0 + sums.spin) * (this.engine.managed == null ? 1.0 : this.engine.managed.answers());
        java.util.function.DoubleUnaryOperator pulls = with -> 0.012 * Math.pow(Math.max(0.0, with) / 150.0, 0.8) * hauls;
        double pull = pulls.applyAsDouble(helped) * geared;
        double slides = 0.034 * Math.max(0.3, grip) * handling.straight;
        double holds = slides * (across ? Math.min(1.0, traction + 0.22) : traction);
        this.acceleration = Math.min(pull, holds);
        if (hybrid != null) {
            hybrid.perBlock = 36.5 * Math.pow(mass / 1300.0, 0.4) * Math.sqrt(drag);
            if (hybrid.isHybrid()) {
                double alone = hybrid.assist * (1.0 - hybrid.belted);
                double unaided = Math.min(Math.min(FASTEST, gearSpeed), goes.applyAsDouble(wheelPower));
                hybrid.engine = new HybridStats.Going(unaided / Math.max(1.0E-4, flat), Math.min(pulls.applyAsDouble(wheelPower) * geared, slides * traction) / Math.max(1.0E-5, acceleration));
                // An electric motor on its own has all its pull from a standstill, and one gear to do it all in.
                hybrid.motors = alone < 20.0 ? new HybridStats.Going(0.0, 0.0) : new HybridStats.Going(Math.min(flat, Math.min(0.85, goes.applyAsDouble(alone))) / Math.max(1.0E-4, flat),
                        Math.min(1.0, Math.min(pulls.applyAsDouble(alone) * 1.3, slides * (across ? 0.66 : traction)) / Math.max(1.0E-5, acceleration)));
            }
        }
        this.spare = holds / Math.max(pull, 1.0E-4);
        this.spray = electric ? null : com.reiko.cars.nitrous.NitrousSpec.of(build, this.engine);
        this.carries = gearbox > 0.0 ? gearbox : Double.MAX_VALUE;
        this.gearRoom = Math.max(1.0, Math.min(FASTEST * 1.05, gearSpeed) * handling.rolls / Math.max(1.0E-4, flat));
        Fitted shifts = build.get(PartSlot.TRANSMISSION);
        boolean standing = PartSlot.RIMS.stream().allMatch(slot -> !frame.standsOn(slot.corner()) || Tracks.isHeldUp(build, slot.corner()));
        this.front = standing ? moves(build, PartSlot.FRONT_SUSPENSION) : Stance.End.FIXED; // (not up on jack stands)
        this.back = standing ? moves(build, PartSlot.REAR_SUSPENSION) : Stance.End.FIXED;
        this.punch = 1.0F + stat(build, PartSlot.PUMPS, "punch");
        this.pumpThirst = build.has(PartSlot.PUMPS) ? stat(build, PartSlot.PUMPS, "thirst") : 1.0F;
        this.gears = shifts == null ? 0 : (int) shifts.part().stat("speeds");
        this.ratios = shifts == null ? 1 : this.gears > 0 ? this.gears : (int) shifts.part().stat("ratios", 1.0F);
        this.sequential = shifts != null && shifts.part().stat("sequential") > 0.0F;
        this.balky = shifts == null || sequential ? 0.0 : ((shifts.grade() == Grade.JUNK ? 0.08 : 0.0) + 0.04 * shifts.rust() + train.balky)
                * (build.has(PartSlot.SHIFTER) ? 1.0 - build.part(PartSlot.SHIFTER).stat("heft") : 1.0); // (a heavy knob goes in where a light one catches)
        // (A steering wheel can have paddles on it.)
        this.quick = train.quick || Stream.of(PartSlot.SHIFTER, PartSlot.STEERING_WHEEL).anyMatch(slot -> build.has(slot) && build.part(slot).stat("quick") > 0.0F);
        this.box = new Gearbox.Box(this.gears, sequential, balky, quick, train.steps(), train.dogs, train.grabs, train.hasBox() ? Math.max(0.0, 1.0 - train.clutch / Math.max(1.0, horsepower)) : 0.0,
                this.engine.managed == null ? 0.0 : this.engine.managed.tune.launch() / 100.0);
        double brakes = 0.0;
        for (int i = 0; i < 4; i++) {
            // (On two wheels, it's the front one that stops you. A kart's or a snowmobile's one brake does it all.)
            brakes += good(build, PartSlot.BRAKES.get(i), "brake") * (frame.farm ? 0.5 : frame.toy == FrameKind.Toy.KART || frame.toy == FrameKind.Toy.SLED ? 0.85 : frame.isMotorcycle() ? i < 2 ? 0.65 : 0.35 : i < 2 || frame.single ? 0.3 : 0.2);
        }
        for (int i = 4; i < 8; i++) { // (each of the rest has less to do)
            brakes += axles.get(i / 2 - 2) == null ? 0.0 : good(build, PartSlot.ALL_BRAKES.get(i), "brake") * 0.05;
        }
        this.braking = 0.006 + 0.034 * brakes * Math.pow(1300.0 / mass, bike ? 0.1 : 0.3) * Math.max(0.3, grip) * handling.straight;
        this.stopping = new com.reiko.cars.brakes.Stopping(frame, build);
        double steering = Math.max(0.5, good(build, PartSlot.STEERING, "turn"));
        // Riding low, it leans less in a corner; and nose down, the air holds it to the road.
        this.downforce = sums.down + 0.012 * Mth.clamp(rear - front, 0.0, 5.0);
        this.rough = Mth.clamp(rough + 0.02 * height, 0.0, 1.0);
        // A frame that's badly welded together bends as it goes round a corner.
        // One of somebody's own is as stiff as they've made it: twice as stiff as most, it goes where it's pointed a little sooner.
        com.reiko.cars.chassis.FrameTest test = frame.test();
        double welded = build.work().strength(Metalwork.Seam.JOINTS);
        double stiff = test == null ? 1.0 : test.handling(welded);
        this.stiffness = stiff - 0.12 * (1.0 - build.work().strength(Metalwork.Seam.MIDDLE)) - 0.05 * (1.0 - build.work().strength(Metalwork.Seam.ROOF));
        this.turnRate = frame.turnRate * stiffness * Math.min(1.2, steering) * (1.0 + sums.turn - 0.012 * height) * Math.sqrt(Math.max(0.4, grip))
                * Math.pow((bike ? 260.0 : 1300.0) / mass, 0.12) * handling.cornering;

        this.blown = new ArrayList<>(com.reiko.cars.blower.Blowers.isBuilt(build.get(PartSlot.BOOST)) ? com.reiko.cars.blower.BlowerText.onCar(build, this.engine) : TurboText.onCar(build, this.engine));
        this.blown.addAll(FuelText.onCar(build, this.engine));
        this.blown.addAll(com.reiko.cars.nitrous.NitrousText.onCar(build, this));

        // ---- fuel, heat and electrics ----
        double burn = (engine == null ? 1.0 : engine.part().stat("burn", 1.0F) * this.engine.burn * CoolingSystem.burns(build) * (1.0 + this.engine.boost * 0.6) / Math.sqrt(engine.made()))
                * (build.has(PartSlot.TRANSMISSION) ? build.part(PartSlot.TRANSMISSION).stat("burn", 1.0F) : 1.0F)
                * (train.hasBox() ? Mth.clamp(1.0 + 0.35 * (0.6 * flat / Math.max(0.1, gearSpeed) - 0.5), 0.85, 1.2) : 1.0) // (a long top gear turns it over slower, going along)
                * (lit ? 1.35 : 1.0);
        double each = switch (fuel) {
            case GASOLINE -> 1.0;
            case DIESEL -> 3.6;
            case ELECTRIC -> 0.27;
        };
        this.fuelPerBlock = 135.0 * each * burn * Math.pow(Math.max(horsepower, 40.0) / 150.0, 0.35) * Math.pow(mass / 1300.0, 0.4) * Math.sqrt(drag);
        this.cooling = turning == null ? null : new CoolingCurve(build, hot, topSpeed, this.engine.idle, this.engine.peakRpm, good(build, PartSlot.RADIATOR, "cool"), rest, better);
        this.heat = cooling == null ? hot / ((good(build, PartSlot.RADIATOR, "cool") + rest) * better) : cooling.runs(1.0);
        this.blown.addAll(CoolingText.onCar(build, this.cooling));
        this.battery = good(build, PartSlot.BATTERY, "charge");
        double draw = 1.0 + (build.has(PartSlot.FUEL_PUMP, "pump_electric") || build.has(PartSlot.FUEL_PUMP, "pump_high_flow") ? 0.2 : 0.0)
                + (build.has(PartSlot.ROOF_EXTRA, "roofext_lightbar") ? 0.4 : 0.0) + (build.has(PartSlot.HEADLIGHTS, "lights_rally") ? 0.2 : 0.0)
                + (build.has(PartSlot.UNDERGLOW) ? 0.2 : 0.0) + (build.has(PartSlot.CAB_LIGHTS) ? 0.1 : 0.0) + (build.has(PartSlot.ROOF_EXTRA, "roofext_ac") ? 0.4 : 0.0)
                + stat(build, PartSlot.CLIMATE, "current") + stat(build, PartSlot.RADIATOR, "current") + stat(build, PartSlot.INTERCOOLER, "current") + FuelSystems.draws(build)
                + com.reiko.cars.nitrous.NitrousSystems.draws(build) + (electric ? 0.0 : CoolingSystem.draws(build));
        this.alternator = good(build, PartSlot.ALTERNATOR, "charge") * 2.2;
        this.charging = alternator - draw;
        this.airOnBoard = stat(build, PartSlot.DIFFERENTIAL, "compressor") + stat(build, PartSlot.FRONT_SUSPENSION, "compressor") + stat(build, PartSlot.REAR_SUSPENSION, "compressor") > 0.0;
        this.nitrous = electric ? 0 : spray != null ? Math.max(1, (int) (20.0 * spray.lasts(spray.all(com.reiko.cars.nitrous.StageJets.PSI)))) : (int) stat(build, PartSlot.NITROUS, "shots");

        // ---- the rest ----
        CustomPart drive = build.part(PartSlot.DRIVETRAIN);
        boolean combine = frame.type == com.reiko.cars.car.CarType.COMBINE_FRAME;
        boolean four = drive != null && drive.stat("four") > 0.0F;
        this.drivesFront = drive != null && !frame.isMotorcycle() && (frame.farm ? combine || four : frame.toy != null ? drive.is("final_4x4") : across || !drive.isRearDrive());
        this.drivesRear = drive != null && (frame.farm ? !combine || four : across || !drive.isFrontDrive());
        this.drawbar = frame.farm ? wheelPower * holds(build, combine, four) : 0.0;
        // (A frame that's round whoever's in it keeps a good deal of a crash off them; one that isn't strong enough folds up.)
        // (Nor do panels all alike: strong ones hold it off, and flimsy ones let it in.)
        this.cage = com.reiko.cars.cage.CageFit.of(frame, build);
        this.held = sums.armor - (cage == null ? 0.0 : build.part(PartSlot.ROLL_CAGE).stat("armor")) + (test == null ? 0.0 : test.saves(welded));
        this.tough = sums.tough();
        this.crashShare = Math.max(0.35, (1.0 - held - (cage == null ? 0.0 : cage.armor())) * (1.0 - tough));
        this.storageRows = Mth.clamp((int) sums.rows + (int) (stat(build, PartSlot.GRAIN_TANK, "holds") + stat(build, PartSlot.BAGGER, "holds")) / 9, 0, Room.isLivedIn(build) || build.has(PartSlot.PARTS_DRAWERS) ? MOST_ROWS : 6); // (a screen's worth, but for a home, which has a screen of its own)
        boolean rig = frame.rearType.isRigFrame();
        boolean hauler = rig || frame.rearType.isHaulerFrame();
        this.towBall = hauler || build.has(PartSlot.REAR_BODY, "tail_quad_utility")
                || build.has(PartSlot.REAR_BUMPER) && build.part(PartSlot.REAR_BUMPER).design() instanceof com.reiko.cars.bodykit.KitDesign kit && kit.count(com.reiko.cars.bodykit.KitThing.Kind.BALL) > 0 || build.has(PartSlot.REAR_BUMPER, "bumper_rear_steel")
                && (frame.rearType == com.reiko.cars.car.CarType.PICKUP_FRAME || frame.rearType == com.reiko.cars.car.CarType.OFF_ROAD_FRAME
                        || frame.rearType == com.reiko.cars.car.CarType.VAN_FRAME);
        this.carry = Mth.clamp(sums.carry + (rig ? 0.5 : frame.farm ? 0.4 : hauler ? 0.35 : 0.0) + Math.min(0.3, helped / 1500.0), 0.0, 1.0);
        // One that revs higher sounds higher.
        this.pitch = engine == null ? 1.0F : engine.part().stat("redline", 1.0F)
                * (float) Math.sqrt(electric ? spins : this.engine.redline / (1.1 * engine.part().stat("rpm", 6000.0F)));
        this.note = new ExhaustNote(frame, build, this.engine, false);
        this.openNote = stat(build, PartSlot.MUFFLER, "valve") > 0.0F ? new ExhaustNote(frame, build, this.engine, true) : note;
        this.burnt[0] = note;
        this.burns = burnt -> new ExhaustNote(frame, build, this.engine, false, burnt);
        this.loudness = note.loudness;
        this.sound = new SoundSystem(build);
        this.problems = problems(frame, build);
        this.score = problems.stream().anyMatch(problem -> problem.reason() == Reason.MISSING) ? 0
                : frame.farm ? (int) Math.round(45.0 * topSpeed / 0.5 + 55.0 * Math.pow(drawbar / 110.0, 0.6)) : (int) Math.round(40.0 * topSpeed / 0.9 + 25.0 * acceleration / 0.012 + 15.0 * braking / 0.04 + 20.0 * turnRate / 4.0);
    }

    /** The share of a crash's damage that gets through from there: a cage somebody made keeps off what its bars are in the way of. */
    public double crashShare(double angle) {
        return cage == null ? crashShare : Math.max(0.35, (1.0 - held - cage.armor(angle)) * (1.0 - tough));
    }

    /** What its engine sounds like with {@code steps} of the packing in its muffler burnt out, of {@link com.reiko.cars.mufflers.MufflerDesign#STEPS}. */
    public ExhaustNote note(int steps) {
        if (burnt[steps] == null) {
            burnt[steps] = burns.apply(steps);
        }
        return burnt[steps];
    }

    /** Whether {@code part} only sees to one end of a car, and there's another at the other. */
    static boolean isOneEnd(CustomPart part) {
        return part.kind() == PartKind.SUSPENSION || part.kind() == PartKind.SPRINGS || part.kind() == PartKind.SHOCKS;
    }

    /** Everything that adds up over the whole car. */
    private static final class Sums {
        double mass;
        double drag;
        double grip;
        double turn;
        double rough;
        double armor;
        double rows;
        double carry;
        double cool;
        double down;
        double spin;
        /** What its panels would weigh in steel; and how much stronger than that they are, all in all, by the same. */
        double shell;
        double stronger;

        /** How much of a crash its panels keep off it, against ones of steel: 0 for those, and below that for worse. */
        double tough() {
            return shell <= 0.0 ? 0.0 : Mth.clamp(0.3 * stronger / shell, -0.15, 0.2);
        }

        Sums(Build build, FrameKind frame) {
            for (PartSlot slot : build.slots()) {
                Fitted fitted = build.get(slot);
                CustomPart part = fitted.part();
                mass += fitted.mass() - (slot == PartSlot.TRUNK_LID ? part.plain().mass() : 0.0F); // (the lid a rear came with goes, and that was as heavy as a steel one)
                if (com.reiko.cars.composite.Moldable.takes(part)) {
                    shell += part.mass();
                    stronger += fitted.composite() == null ? 0.0 : part.mass() * (fitted.composite().strength() - 1.0);
                }
                drag += part.stat("drag");
                armor += part.stat("armor");
                rows += part.stat("rows");
                down += part.stat("press");
                rough += part.stat("rough") * (isOneEnd(part) || slot.kind == PartKind.ROLLERS || slot.kind == PartKind.TRACK ? 0.5 : 1.0);
                carry += part.stat("carry") * (isOneEnd(part) ? 0.5 : 1.0);
                if (part.kind() != PartKind.TIRE && part.kind() != PartKind.TRACK) {
                    grip += part.stat("grip") * (part.kind() == PartKind.SHOCKS ? 0.5 : 1.0);
                }
                if (part.kind() != PartKind.STEERING) {
                    turn += part.design() instanceof GripDesign grip && grip.isWheel() && GripShapes.model(frame).equals(GripShapes.TRUCK) ? grip.heavyTurn() : part.stat("turn") * (isOneEnd(part) ? 0.5 : 1.0);
                }
                if (part.kind() != PartKind.RADIATOR) {
                    cool += part.stat("cool");
                }
                if (part.kind() == PartKind.RIM && !slot.isExtra()) {
                    spin += part.stat("spin") / 4.0; // (a light wheel's quicker to get going than a heavy one)
                }
                for (Fitted in : fitted.inside().fitted()) {
                    cool += in.part().stat("cool");
                    carry += in.part().stat("carry");
                    spin += in.part().stat("spin");
                    turn += in.part().stat("turn");
                    rough += in.part().stat("rough");
                }
            }
        }
    }

    /** How much of its power a tractor gets into the ground: the tires that drive it, what's in its hubs, the weight on it, and whether its front wheels help. */
    private static double holds(Build build, boolean combine, boolean four) {
        double bite = 0.0;
        double heavy = 0.0;
        for (int i = 0; i < 4; i++) {
            boolean drives = i < 2 == combine;
            bite += drives ? (stat(build, PartSlot.TIRES.get(i), "bite") + stat(build, PartSlot.RIMS.get(i), "bite")) / 2.0 : 0.0;
            heavy += stat(build, PartSlot.RIMS.get(i), "weight") * 0.5;
        }
        heavy += stat(build, PartSlot.FRONT_BUMPER, "weight") * 2.0;
        return Mth.clamp(0.35 + 0.55 * bite + (four ? 0.2 : 0.0) + stat(build, PartSlot.REAR_SUSPENSION, "hubs") + Math.min(0.2, 0.05 * heavy) + stat(build, PartSlot.DIFFERENTIAL, "bites"), 0.1, 1.5);
    }

    /** How many of the axles past its second the engine turns, in a car whose {@code back} wheels it does. */
    private static int driven(Axles axles, boolean back) {
        int out = 0;
        for (int i = 0; i < AxleRoom.MOST; i++) {
            out += axles.isDriven(i, back) ? 1 : 0;
        }
        return out;
    }

    private static Stance.End moves(Build build, PartSlot slot) {
        float reach = stat(build, slot, "reach");
        return reach <= 0.0F ? Stance.End.FIXED : new Stance.End(reach, stat(build, slot, "sink"), stat(build, slot, "hops") > 0.0F);
    }

    private static double good(Build build, PartSlot slot, String name) {
        Fitted fitted = build.get(slot);
        return fitted == null ? 0.0 : fitted.good(name);
    }

    private static float stat(Build build, PartSlot slot, String name) {
        CustomPart part = build.part(slot);
        return part == null ? 0.0F : part.stat(name);
    }

    /** What keeps it from driving: every part it can't do without that's missing, loose or the wrong sort. */
    static List<Problem> problems(FrameKind frame, Build build) {
        List<Problem> out = new ArrayList<>();
        if (frame.isHalf()) {
            // Whatever else it wants for, it'll have when it's a car.
            return List.of(new Problem(Component.translatable("entity.reikocars." + frame.type.id()), null, Reason.HALF));
        }
        for (Metalwork.Seam seam : Metalwork.Seam.values()) {
            if (com.reiko.cars.welding.Seams.isOpen(frame, build, seam)) {
                out.add(seam == Metalwork.Seam.JOINTS ? new Problem(Component.literal(Integer.toString(build.work().tacked())), null, Reason.JOINTS_TACKED) : new Problem(Component.empty(), null, seam == Metalwork.Seam.ROOF ? Reason.ROOF_CUT : Reason.FRAME_CUT));
            }
        }
        CustomPart engine = build.part(PartSlot.ENGINE);
        boolean electric = engine != null && engine.stat("fuel") == 2.0F;
        boolean diesel = engine != null && engine.stat("fuel") == 1.0F;
        for (PartSlot slot : PartSlot.values()) {
            Fitted fitted = build.get(slot);
            // (An axle past the second needs nothing until it's there; and then it needs its wheels.)
            boolean needed = slot.isExtra() ? slot.kind == PartKind.EXTRA_AXLE ? fitted != null : slot.kind != PartKind.BRAKE && build.has(slot.extraAxle()) : slot.core || switch (slot.kind) {
                case RIM, TIRE -> !Tracks.covers(build, slot.corner());
                case ROLLERS, TRACK -> frame.toy != null || Tracks.any(build); // (it's all a snowmobile has)
                case BATTERY, PUMP, INTAKE -> !electric;
                case IGNITION -> !electric && !diesel;
                case SPRINGS, SHOCKS -> Handling.isBuilt(build, slot.suspension() == PartSlot.FRONT_SUSPENSION); // (the rest come with their own)
                default -> false;
            };
            if (!needed || !frame.has(slot)) {
                if (slot.kind == PartKind.EXTRA_AXLE && fitted != null) { // (there was, before somebody cut it short)
                    out.add(new Problem(fitted.part().displayName(), slot, Reason.NO_ROOM));
                }
                continue;
            }
            if (fitted == null) {
                out.add(new Problem(frame.slotName(slot), slot, slot == PartSlot.FUEL_TANK && electric ? Reason.NEEDS_PACK : Reason.MISSING));
            } else if (engine != null && slot == PartSlot.FUEL_TANK && fitted.part().isPack() != electric) {
                out.add(new Problem(frame.slotName(slot), slot, electric ? Reason.NEEDS_PACK : Reason.NEEDS_TANK));
            } else if (engine != null && slot == PartSlot.TRANSMISSION && fitted.part().isSingleSpeed() != electric) {
                out.add(new Problem(frame.slotName(slot), slot, electric ? Reason.NEEDS_SINGLE : Reason.NEEDS_GEARS));
            } else if (slot.kind == PartKind.EXTRA_AXLE && Float.isNaN(AxleRoom.places(frame, build)[PartSlot.EXTRA_AXLES.indexOf(slot)])) {
                out.add(new Problem(fitted.part().displayName(), slot, Reason.NO_ROOM));
            } else if ((slot.core || slot.suspension() != null || slot.isExtra()) && !fitted.isTight()) {
                out.add(new Problem(frame.slotName(slot), slot, Reason.LOOSE));
            } else if (slot == PartSlot.FUEL_TANK && electric && fitted.part().stat("modules") > 0.0F && PartSlot.MODULES.stream().noneMatch(build::has)) {
                out.add(new Problem(fitted.part().displayName(), PartSlot.MODULE_1, Reason.EMPTY_PACK));
            } else if (slot == PartSlot.FUEL_TANK && electric && fitted.part().stat("modules") > 0.0F && !build.has(PartSlot.PACK_MANAGER)) {
                out.add(new Problem(fitted.part().displayName(), PartSlot.PACK_MANAGER, Reason.NO_MANAGER));
            } else if (fitted.part().isCase()) {
                Engines.problems(fitted).forEach(problem -> out.add(new Problem(Component.translatable("custom.reikocars.in_case", problem.where(), fitted.part().displayName()), slot, problem.reason())));
            } else if (slot == PartSlot.ENGINE) {
                Engines.problems(fitted).forEach(problem -> out.add(new Problem(Engines.slotName(fitted.part(), problem.slot()), problem.slot(), Reason.UNFINISHED)));
            }
        }
        Fitted computer = build.get(PartSlot.ENGINE_COMPUTER);
        if (engine != null && !electric && computer != null && !Harness.missing(computer.tune(), computer.part(), engine).isEmpty()) {
            out.add(new Problem(computer.part().displayName(), PartSlot.ENGINE_COMPUTER, Reason.NOT_WIRED));
        }
        CustomPart drive = build.part(PartSlot.DRIVETRAIN);
        if (frame.farm && drive != null && drive.stat("four") > 0.0F && frame.type != com.reiko.cars.car.CarType.COMBINE_FRAME && build.has(PartSlot.FRONT_SUSPENSION)
                && build.part(PartSlot.FRONT_SUSPENSION).stat("drives") <= 0.0F) {
            out.add(new Problem(drive.displayName(), PartSlot.FRONT_SUSPENSION, Reason.NEEDS_DRIVEN_AXLE));
        }
        return List.copyOf(out);
    }

    /** The first of {@code problems}, and how many more there are. */
    public static Component message(List<Problem> problems) {
        return problems.size() == 1 ? problems.getFirst().text()
                : Component.translatable("custom.reikocars.problem.and_more", problems.getFirst().text(), problems.size() - 1);
    }

    public boolean canRun() {
        return problems.isEmpty();
    }

    /** Whether the engine turns wheel {@code wheel}: 0 front left, 1 front right, 2 rear left, 3 rear right. */
    public boolean drives(int wheel) {
        return wheel < 2 ? drivesFront : drivesRear;
    }

    /** Its class, its power and weight, and its top speed, in words: for its tooltip and the panel you get working on it. */
    public List<Component> lines() {
        List<Component> out = new ArrayList<>();
        if (score > 0) {
            out.add(Component.translatable("custom.reikocars.class", letter(), score));
        }
        if (horsepower > 0.0) {
            out.add(limitedBy == null ? Component.translatable("custom.reikocars.power", Math.round(horsepower), Math.round(mass))
                    : Component.translatable("custom.reikocars.power_limited", Math.round(horsepower), Math.round(mass), frame.slotName(limitedBy),
                            Math.round(wheelPower)));
        } else {
            out.add(Component.translatable("custom.reikocars.weight", Math.round(mass)));
        }
        if (drawbar > 0.0 && score > 0) {
            out.add(Component.translatable("custom.reikocars.drawbar", Math.round(drawbar)));
        }
        if (axles.count > 0) {
            out.add(Component.translatable("custom.reikocars.wheels", axles.wheels(frame, drivesFront, drivesRear)));
        }
        if (score > 0) {
            CarsClientConfig.SpeedUnit unit = CarsClientConfig.speedUnit();
            out.add(Component.translatable("custom.reikocars.speed", Math.round(topSpeed * CarsConfig.get(CarsConfig.SPEED) * unit.perBlockPerTick),
                    Component.translatable(unit.translationKey)));
            if (pack != null && pack.isBuilt()) {
                out.add(Component.translatable("custom.reikocars.pack_line", pack.modules, pack.room, Math.round(pack.holds / 1000.0), Math.round(pack.push)));
            }
            if (pack != null && fuelPerBlock > 0.0) {
                out.add(Component.translatable("custom.reikocars.range", blocks(pack.holds / fuelPerBlock)));
            }
            if (hybrid != null && hybrid.isHybrid()) {
                out.add(hybrid.goesAlone() ? Component.translatable("custom.reikocars.hybrid", Math.round(hybrid.assist), blocks(hybrid.blocksAlone()))
                        : Component.translatable("custom.reikocars.hybrid_mild", Math.round(hybrid.assist)));
            } else if (hybrid != null) {
                out.add(Component.translatable("custom.reikocars.extended", blocks(hybrid.tank * HybridStats.EXTENDS / Math.max(1.0, fuelPerBlock))));
            }
            if (heat > 1.1 && cooling == null) { // (there's more to say about that, below)
                out.add(Component.translatable("custom.reikocars.runs_hot"));
            }
            out.addAll(blown);
            if (!fuel.isElectric() && battery > 0.0 && charging < 0.0) {
                out.add(Component.translatable("custom.reikocars.drains_battery"));
            }
            if (note.voice != null) {
                out.add(Component.translatable("custom.reikocars.sounds", note.words(), note.decibels()));
            }
            if (sound.isFitted()) {
                out.add(Component.translatable("custom.reikocars.sound_system", Math.round(sound.watts()), sound.decibels()));
            }
        }
        return out;
    }

    /** A distance to tell somebody: to the nearest ten blocks, or hundred if it's a long way. */
    public static long blocks(double far) {
        long to = far < 1000.0 ? 10 : 100;
        return Math.round(far / to) * to;
    }

    /** From F, a rust bucket, to S. */
    public String letter() {
        return score <= 0 ? "-" : score < 82 ? "F" : score < 90 ? "D" : score < 112 ? "C" : score < 140 ? "B" : score < 175 ? "A" : "S";
    }
}
