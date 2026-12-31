package com.reiko.cars.turbo;

import com.reiko.cars.blower.Blowers;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.tune.Managed;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleUnaryOperator;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * Turbos that are built up by hand: a core with a wheel at each end of its shaft, what those turn on, what's round them, and a wastegate. They go together on
 * an Engine Stand the way a gearbox does ({@link com.reiko.cars.gears.Cases}), and make boost once they're on a car with charge pipes to blow it down. This is
 * where the parts are turned into the numbers that {@link TurboCurve} wants.
 */
public final class Turbos {
    /** The places there are in a core, in the order it's put together. */
    public static final List<PartSlot> SLOTS = List.of(PartSlot.TURBO_BEARINGS, PartSlot.TURBINE_WHEEL, PartSlot.TURBINE_HOUSING, PartSlot.COMPRESSOR_WHEEL, PartSlot.COMPRESSOR_COVER,
            PartSlot.WASTEGATE);
    /** What a plain one has in it. */
    public static final Map<PartSlot, String> STOCK = Map.of(PartSlot.TURBO_BEARINGS, "turbobearings_journal", PartSlot.TURBINE_WHEEL, "turbinewheel_nickel", PartSlot.COMPRESSOR_WHEEL,
            "compwheel_cast", PartSlot.TURBINE_HOUSING, "turbinehousing_middling", PartSlot.COMPRESSOR_COVER, "compcover_plain", PartSlot.WASTEGATE, "wastegate_internal");
    /** How fast the edge of an ordinary wheel can go, in meters a second. */
    private static final double EDGE = 470.0;
    /** How much slower the edge of the exhaust's wheel goes than the other's, if they're the same size. */
    private static final double INSIDE = 0.9;

    private Turbos() {
    }

    /** What must be in it before {@code slot}'s part can be. */
    public static List<PartSlot> needs(PartSlot slot) {
        return switch (slot) {
            case TURBINE_WHEEL, COMPRESSOR_WHEEL -> List.of(PartSlot.TURBO_BEARINGS);
            case TURBINE_HOUSING -> List.of(PartSlot.TURBINE_WHEEL);
            case COMPRESSOR_COVER -> List.of(PartSlot.COMPRESSOR_WHEEL);
            case WASTEGATE -> List.of(PartSlot.TURBINE_HOUSING);
            default -> List.of();
        };
    }

    /** Why {@code wheel} couldn't turn in {@code core}, or null: what's too big hits the sides, and what's too small lets it all by. */
    @Nullable
    public static Component unfit(CustomPart core, Fitted wheel) {
        return !Sizes.isWheel(wheel.part()) || Sizes.fits(core, wheel) ? null : Component.translatable("custom.reikocars.wheel_size", (int) Sizes.wheel(core, wheel), core.displayName(),
                (int) core.stat("small"), (int) core.stat("large"));
    }

    /** Whether {@code blower} is one that's been built by hand. */
    public static boolean isBuilt(@Nullable Fitted blower) {
        return blower != null && blower.part().isTurboCore();
    }

    /** Whether it has all it needs to turn. */
    public static boolean isWhole(@Nullable Fitted blower) {
        return isBuilt(blower) && blower.isTight() && Engines.isFinished(blower);
    }

    /** Whether the pipes from a blower to the engine have come off, or were never done up. (Ones in one piece can do without.) */
    public static boolean leaks(Build build) {
        Fitted pipes = build.get(PartSlot.CHARGE_PIPES);
        return pipes == null ? isBuilt(build.get(PartSlot.BOOST)) || build.has(PartSlot.BOOST) && Blowers.isHead(build.part(PartSlot.BOOST)) : !pipes.isTight();
    }

    /** Whether there's a turbo on {@code build} that's been built by hand, and nothing's keeping it from making boost. */
    public static boolean blows(Build build) {
        return isWhole(build.get(PartSlot.BOOST)) && !leaks(build);
    }

    /** {@code turbo} with wheels {@code exhaust} and {@code intake} millimeters across, both balanced as well as that, and its wastegate wound up by {@code more} psi. */
    public static Fitted sized(Fitted turbo, double exhaust, double intake, Sizes.Balanced balanced, int more) {
        Build inside = turbo.inside();
        Fitted out = inside.get(PartSlot.TURBINE_WHEEL);
        Fitted in = inside.get(PartSlot.COMPRESSOR_WHEEL);
        return turbo.withInside(inside.with(PartSlot.TURBINE_WHEEL, out.withSetting(Sizes.setting(Sizes.WHEEL.nearest(exhaust), balanced)))
                .with(PartSlot.COMPRESSOR_WHEEL, in.withSetting(Sizes.setting(Sizes.WHEEL.nearest(intake), balanced)))).withSetting(more);
    }

    /** Charge pipes or an intercooler, made {@code inches} wide or thick. */
    public static Fitted sized(Fitted part, double inches) {
        Sizes sizes = Sizes.of(part.part());
        return sizes == null ? part : part.withSetting(Sizes.setting(sizes.nearest(inches), Sizes.Balanced.FACTORY));
    }

    // ---- what it's set to ----

    /** The psi {@code turbo}'s wastegate holds it at as it came. */
    public static double springs(Fitted turbo) {
        Fitted gate = turbo.inside().get(PartSlot.WASTEGATE);
        return gate == null ? 0.0 : gate.part().stat("springs");
    }

    /** How many more psi than that it can be wound up by. */
    public static int adds(Fitted turbo) {
        Fitted gate = turbo.inside().get(PartSlot.WASTEGATE);
        return gate == null ? 0 : (int) gate.part().stat("adds");
    }

    /** The psi it's told to stop at: by the dial on it, or by a computer that sees to that, which goes as far up as the wastegate does. */
    public static double asks(Fitted turbo, @Nullable Managed managed) {
        double more = managed != null && managed.setsBoost() ? adds(turbo) * Math.max(0, managed.tune.boost()) / managed.computer.stat("boosts") : turbo.setting();
        return springs(turbo) + Mth.clamp(more, 0.0, adds(turbo));
    }

    // ---- in numbers ----

    /** {@code turbo}, on {@code engine} if it's on one, told to stop at {@code asks} psi. */
    public static TurboSpec spec(Fitted turbo, @Nullable CustomPart engine, double asks) {
        Build inside = turbo.inside();
        CustomPart core = turbo.part();
        Fitted bearings = inside.get(PartSlot.TURBO_BEARINGS);
        Fitted exhaust = inside.get(PartSlot.TURBINE_WHEEL);
        Fitted intake = inside.get(PartSlot.COMPRESSOR_WHEEL);
        Fitted housing = inside.get(PartSlot.TURBINE_HOUSING);
        Fitted cover = inside.get(PartSlot.COMPRESSOR_COVER);
        Fitted gate = inside.get(PartSlot.WASTEGATE);
        double out = Sizes.wheel(core, exhaust);
        double in = Sizes.wheel(core, intake);
        // (Two ways round are only any use to cylinders that take turns.)
        boolean split = housing != null && housing.part().is("turbinehousing_twin_scroll") && engine != null && !Engines.isRotary(engine) && engine.stat("cylinders") < 4.0F;
        double wakes = stat(bearings, "eats") * stat(exhaust, "eats") * (split ? 1.0 : stat(housing, "eats")) / (made(exhaust, 0.3) * made(housing, 0.15) * made(turbo, 0.1));
        double drag = stat(bearings, "rubs") / made(bearings, 0.5) * balanced(exhaust).rubs * balanced(intake).rubs;
        int count = Math.max(1, (int) core.stat("turbos"));
        return new TurboSpec(count, in, out, stat(housing, "passage"), wakes, stat(intake, "flows") * stat(cover, "flows") * made(intake, 0.25), stat(exhaust, "passes") * made(housing, 0.1),
                stat(exhaust, "heavy"), stat(intake, "heavy"), drag, Math.min(holds(intake), holds(exhaust) / (INSIDE * out / in)), stat(cover, "surges"), Math.max(1.0, asks),
                count * stat(gate, "lets") * made(gate, 1.0));
    }

    /** Which of its wheels comes apart first, spun too fast. */
    public static PartSlot gives(Fitted turbo) {
        Fitted exhaust = turbo.inside().get(PartSlot.TURBINE_WHEEL);
        Fitted intake = turbo.inside().get(PartSlot.COMPRESSOR_WHEEL);
        double ratio = Sizes.wheel(turbo.part(), exhaust) / Sizes.wheel(turbo.part(), intake);
        return holds(intake) <= holds(exhaust) / (INSIDE * ratio) ? PartSlot.COMPRESSOR_WHEEL : PartSlot.TURBINE_WHEEL;
    }

    /** How fast a wheel like {@code part}, {@code mm} across, can turn when it's as well balanced as it came, in revs a minute. */
    public static double burstsAt(CustomPart part, double mm) {
        double around = Math.PI * mm * 1.3 / 1000.0 * (part.kind() == PartKind.TURBINE_WHEEL ? INSIDE : 1.0);
        return EDGE * part.stat("edge", 1.0F) * Sizes.Balanced.FACTORY.limit * 60.0 / around;
    }

    /** How fast the edge of {@code wheel} can go before it lets go, in meters a second. */
    public static double holds(@Nullable Fitted wheel) {
        return EDGE * stat(wheel, "edge") * balanced(wheel).limit * made(wheel, 0.3);
    }

    /** What there is between the blower on {@code build} and its engine. */
    public static Plumbing plumbing(Build build) {
        Fitted pipes = build.get(PartSlot.CHARGE_PIPES);
        if (pipes == null || !pipes.isTight()) {
            return Plumbing.NONE;
        }
        Fitted cooler = build.get(PartSlot.INTERCOOLER);
        boolean cooled = cooler != null && cooler.isTight();
        double thick = cooled ? Sizes.core(cooler) / 3.0 : 0.0;
        CustomPart valve = build.part(PartSlot.BLOW_OFF);
        return new Plumbing(Sizes.pipe(pipes), pipes.part().stat("bursts"), cooled ? Math.min(0.96, cooler.part().stat("soaks") * Math.pow(cooler.quality(), 0.15)) : 0.0,
                cooled ? cooler.part().stat("core") * Math.pow(thick, 0.8) * cooler.quality() : 0.0, cooled ? cooler.part().stat("litres") * thick : 0.0,
                valve == null || !build.get(PartSlot.BLOW_OFF).isTight() ? Plumbing.Valve.NONE : Plumbing.Valve.values()[(int) valve.stat("lets_go") & 3]);
    }

    /** What the turbo that's been built by hand on {@code build} does for an engine that {@code makes} so much by itself; or null if there isn't one that works. */
    @Nullable
    public static TurboCurve curve(@Nullable Fitted engine, Build build, @Nullable Managed managed, DoubleUnaryOperator makes, double redline, double doubles) {
        if (engine == null || !blows(build)) {
            return null;
        }
        Fitted turbo = build.get(PartSlot.BOOST);
        TurboSpec spec = spec(turbo, engine.part(), asks(turbo, managed));
        // (Short pipes that keep their heat get it going sooner.)
        com.reiko.cars.headers.HeaderDesign headers = com.reiko.cars.custom.HeaderPipes.of(build);
        return new TurboCurve(headers == null ? spec : spec.waking(headers.flow(engine.part().stat("litres", 2.0F), redline).wakes), plumbing(build), makes, redline, doubles);
    }

    private static Sizes.Balanced balanced(@Nullable Fitted wheel) {
        return wheel == null ? Sizes.Balanced.FACTORY : Sizes.balanced(wheel.setting());
    }

    private static double made(@Nullable Fitted fitted, double matters) {
        return fitted == null ? 1.0 : Math.pow(Math.max(0.3, fitted.quality()), matters);
    }

    /** A part's number called {@code name}, which is 1 if it hasn't one or isn't there. */
    private static double stat(@Nullable Fitted fitted, String name) {
        return fitted == null ? 1.0 : fitted.part().stat(name, 1.0F);
    }

    /** Whether {@code part} has anything to do with one: it, what's in it, or the way from it to the engine. */
    public static boolean isPart(CustomPart part) {
        return part.group() == PartKind.Group.TURBO;
    }
}
