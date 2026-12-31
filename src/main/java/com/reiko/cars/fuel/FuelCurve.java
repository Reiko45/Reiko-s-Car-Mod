package com.reiko.cars.fuel;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import java.util.function.DoubleUnaryOperator;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What a carburetor or a fuel injection that's been built by hand does for the engine it's on, at every speed that turns at with the pedal down: how much of the air
 * it wants gets by, and how rich or lean what goes with it is.
 *
 * <p>Throats that are too small choke it at the top of its revs. Ones that are too big let the air dawdle at the bottom of them, and it has to hurry to pull fuel out
 * of a carburetor. The jets say how much fuel there is with it: there's one for low revs, one for all the rest, and one that lets air in at the top
 * ({@link Jets}). Injectors see to all that by themselves, as long as they're big enough, and there's enough coming down the line to them; when there isn't, it
 * all goes lean, and a lean engine that's worked hard doesn't last.
 */
public final class FuelCurve {
    /** What there isn't enough of. */
    public enum Limit {
        INJECTORS, RAIL, BOWL, PUMP, LINES, PRESSURE
    }

    private static final int STEPS = 48;
    /** The furthest out it's ever said to be, in steps of a computer's map. */
    private static final double FURTHEST = 16.0;
    /** The hurry the air has to be in to pull fuel past a throttle's plate evenly, against all that gets by. */
    private static final double LAZY_PLATE = 0.10;

    public final boolean carbureted;
    public final boolean diesel;
    /** The horsepower's worth of air that gets by with no boost, and how wide what it goes through is, in millimeters. */
    public final double air;
    public final double bore;
    /** How much it burns, against one that comes in one piece; how lumpy it makes it; and how much later it knocks. */
    public final double burns;
    public final double lope;
    public final double cools;
    /** How much it stumbles when somebody stamps on the pedal, 0 to 1. */
    public final double stumbles;
    /** The first there isn't enough of, if something runs out: how much of what's wanted there is at the worst, and the revs it starts at. */
    @Nullable
    public final Limit limit;
    public final double enough;
    public final double shortFrom;
    /** The most fuel that gets to it, and the most it asks for, in horsepower's worth. */
    public final double fed;
    public final double asks;
    /** The revs above which it's choking, and those below which the air's too slow; or 0. */
    public final double chokesFrom;
    public final double lazyBelow;
    /** The most pressure there is in the lines, in bar. */
    public final double bar;
    /** What an injector's asked for, against what it is: over the turndown of its sort, it's too big to idle well. */
    public final double oversize;
    /** What it's jetted for, against what this engine would like, with its boost: {@code [idle, main, air]}; null for anything but carburetors. */
    @Nullable
    public final double[] wanted;

    private final double redline;
    private final double[] lets = new double[STEPS + 1];
    private final double[] rich = new double[STEPS + 1];

    private FuelCurve(Fitted engine, Build build, Fitted intake, DoubleUnaryOperator makes, DoubleUnaryOperator boost, DoubleUnaryOperator psi, boolean draws, double redline) {
        CustomPart body = intake.part();
        Build inside = intake.inside();
        int cylinders = Math.max(1, (int) engine.part().stat("cylinders", 4.0F));
        this.redline = Math.max(1.0, redline);
        this.carbureted = body.isCarburetor();
        this.diesel = Engines.isDiesel(engine.part());
        this.bore = FuelSystems.bore(intake);
        Fitted hole = inside.get(carbureted ? PartSlot.THROATS : PartSlot.THROTTLE);
        CustomPart horns = inside.part(PartSlot.AIR_HORNS);
        this.air = FuelSystems.air(body, hole.part(), bore, cylinders) * Math.pow(hole.quality(), 0.1);
        this.cools = body.stat("calms");
        double most = 0.0;
        double boosted = 0.0;
        for (int i = 1; i <= STEPS; i++) {
            most = Math.max(most, makes.applyAsDouble(this.redline * i / STEPS));
            boosted = Math.max(boosted, boost.applyAsDouble(this.redline * i / STEPS));
        }

        // ---- what's in it ----
        Fitted injectors = inside.get(PartSlot.INJECTORS);
        double cc = injectors == null ? 0.0 : FuelSizes.big(null, injectors) * Math.pow(injectors.quality(), 0.08);
        int count = injectors == null ? 0 : FuelSystems.injectors(body, cylinders);
        CustomPart regulator = inside.part(PartSlot.REGULATOR);
        boolean follows = regulator != null && regulator.stat("follows") > 0.0F;
        boolean squeezes = body.stat("squeezes") > 0.0F; // (a pump of its own on the end of the rail sees to that)
        double feeds = inside.has(PartSlot.FUEL_RAIL) ? inside.get(PartSlot.FUEL_RAIL).good("feeds") : Double.MAX_VALUE;
        double bowl = inside.has(PartSlot.FLOAT_BOWL) ? inside.part(PartSlot.FLOAT_BOWL).stat("feeds") * Math.pow(inside.get(PartSlot.FLOAT_BOWL).quality(), 0.4) : 0.0;
        FuelSizes.Matched matched = FuelSizes.matched(injectors);
        double set = FuelSystems.pressure(intake);
        double reaches = FuelSystems.pushes(build);
        double pipe = FuelSystems.lines(build);
        double thirst = Engines.isRotary(engine.part()) ? 1.15 : 1.0;
        double[] wanted = carbureted ? Jets.wanted(engine.part(), bore, boosted) : null;
        double fussy = carbureted ? inside.part(PartSlot.JETS).stat("fussy", 1.0F) : 0.0;
        double[] off = carbureted ? FuelSystems.jets(intake).off(wanted) : new double[3];
        this.wanted = wanted;
        double signal = carbureted ? hole.part().stat("signal", 0.2F) : LAZY_PLATE;
        double lazy = carbureted ? 0.30 : 0.12;
        double sprays = (1.0 + (injectors == null ? 0.0 : injectors.part().stat("power"))) * matched.makes;

        // ---- at every speed it turns ----
        Limit least = null;
        double worst = 1.0;
        double from = 0.0;
        double given = 0.0;
        double wants = 0.0;
        double chokes = 0.0;
        double dawdles = 0.0;
        double tight = 0.0;
        for (int i = 0; i <= STEPS; i++) {
            double revs = (double) i / STEPS;
            double rpm = this.redline * revs;
            double power = makes.applyAsDouble(rpm);
            double up = boost.applyAsDouble(rpm);
            double pushed = Math.max(0.0, psi.applyAsDouble(rpm)) / FuelSystems.PSI;
            double through = air * (1.0 + 0.7 * up);
            double hurry = power / through;
            double by = Math.pow(1.0 + Math.pow(hurry, 5.0), -0.2);
            double slow = lazy * Math.pow(Math.max(0.0, 1.0 - hurry / signal), 1.5);
            if (by < 0.90 && chokes <= 0.0) {
                chokes = rpm;
            }
            if (slow > 0.035 && revs > 0.12) {
                dawdles = rpm;
            }
            double high = smooth((revs - 0.35) / 0.45);
            double sings = horns == null ? 1.0 : 1.0 + horns.stat("bottom") * (1.0 - high) + horns.stat("top") * high;
            double makesOf = power * by * (1.0 - slow) * sings * sprays;

            // How much of that there's fuel for.
            double need = Math.max(1.0E-3, makesOf * thirst);
            double pressure = carbureted ? set + (draws ? 0.0 : pushed) : Math.min(reaches, set + (follows ? pushed : 0.0));
            double across = squeezes ? set : pressure - pushed;
            double[] has = {
                    carbureted ? Double.MAX_VALUE : FuelSystems.feeds(cc, count, across, diesel),
                    carbureted ? Double.MAX_VALUE : feeds,
                    carbureted ? bowl * through : Double.MAX_VALUE,
                    FuelSystems.pumps(build, Math.min(pressure, reaches)),
                    pipe,
                    carbureted && pressure > reaches ? need * Math.max(0.05, 1.0 - (pressure - reaches) / 0.4) : !carbureted && set > reaches + 0.01 ? FuelSystems.feeds(cc, count, across, diesel) : Double.MAX_VALUE};
            int first = 0;
            for (int j = 1; j < has.length; j++) {
                first = has[j] < has[first] || j == 5 && has[j] <= has[first] ? j : first;
            }
            double share = has[first] / need;
            tight = Math.max(tight, pressure);
            given = Math.max(given, Math.min(has[first], 9999.0));
            wants = Math.max(wants, need);
            if (share < 0.985 && from <= 0.0) {
                from = rpm;
            }
            if (share < worst && share < 0.985) {
                worst = share;
                least = Limit.values()[first];
            }

            double runs = 0.0;
            if (carbureted) {
                double idles = 1.0 - smooth((revs - 0.18) / 0.24);
                runs = (idles * off[0] + (1.0 - idles) * off[1] + smooth((revs - 0.55) / 0.40) * off[2]) * fussy;
            }
            if (share < 1.0) {
                if (diesel) { // what doesn't get there doesn't burn, and that's all there is to it
                    by *= Math.pow(1.0 + Math.pow(1.0 / share, 12.0), -1.0 / 12.0) / Math.pow(2.0, -1.0 / 12.0);
                } else {
                    runs += Math.log(share) / Jets.STEP;
                }
            }
            this.lets[i] = by * (1.0 - slow) * sings * sprays;
            this.rich[i] = Mth.clamp(runs, -FURTHEST, FURTHEST);
        }
        this.limit = least;
        this.enough = worst;
        this.shortFrom = from;
        this.fed = given;
        this.asks = wants;
        this.chokesFrom = chokes;
        this.lazyBelow = dawdles;
        this.bar = tight;

        // ---- and what comes of it ----
        double each = count <= 0 ? 0.0 : wants / count;
        this.oversize = count <= 0 ? 0.0 : FuelSystems.feeds(cc, 1, set, diesel) / Math.max(1.0, each);
        double toobig = injectors == null ? 0.0 : Mth.clamp(oversize / Math.max(1.0, injectors.part().stat("turndown")) - 1.0, 0.0, 1.0);
        double cruise = Mth.clamp((richAt(this.redline * 0.25) + richAt(this.redline * 0.4)) / 2.0, -10.0, 10.0);
        double jetted = !carbureted ? 1.0 : cruise > 0.0 ? 1.0 + 0.03 * cruise : 1.0 + 0.015 * cruise + 0.05 * Math.max(0.0, -cruise - 4.0);
        this.burns = body.stat("burn", 1.0F) * hole.part().stat("burn", 1.0F) * burn(inside, PartSlot.SQUIRTER) * burn(inside, PartSlot.INJECTORS) * jetted * (1.0 + 0.15 * toobig);
        double rough = carbureted ? Mth.clamp((Math.abs(off[0]) * fussy - 2.0) * 0.05, 0.0, 0.3) : 0.35 * toobig;
        this.lope = Math.min(1.0, hole.part().stat("lope") + rough + matched.lope);
        CustomPart squirter = inside.part(PartSlot.SQUIRTER);
        double slack = air * (1.0 + 0.7 * boosted) / Math.max(1.0, most);
        this.stumbles = squirter == null ? 0.0 : Mth.clamp(0.45 + 0.8 * Math.max(0.0, slack - 1.25) - squirter.stat("squirts"), 0.0, 1.0);
    }

    /**
     * What the intake on {@code build} makes of {@code engine}, or null if it isn't one that's been built by hand and has all it needs. That engine {@code makes} so much
     * at each speed with nothing in its way; it has so much more for its {@code boost} there, as a share; and so many {@code psi} of it. {@code draws} if the blower
     * sits under the intake, and pulls through it, instead of blowing into it.
     */
    @Nullable
    public static FuelCurve of(@Nullable Fitted engine, Build build, DoubleUnaryOperator makes, DoubleUnaryOperator boost, DoubleUnaryOperator psi, boolean draws, double redline) {
        Fitted intake = build.get(PartSlot.INTAKE);
        return engine == null || Engines.isMotor(engine.part()) || !FuelSystems.isWhole(intake) || FuelSystems.refusal(engine.part(), intake.part()) != null ? null
                : new FuelCurve(engine, build, intake, makes, boost, psi, draws, redline);
    }

    private static double burn(Build inside, PartSlot slot) {
        CustomPart part = inside.part(slot);
        return part == null ? 1.0 : part.stat("burn", 1.0F);
    }

    private static double smooth(double t) {
        double c = Mth.clamp(t, 0.0, 1.0);
        return c * c * (3.0 - 2.0 * c);
    }

    private double at(double[] list, double rpm) {
        double at = Mth.clamp(rpm / redline, 0.0, 1.0) * STEPS;
        int i = Math.min(STEPS - 1, (int) at);
        return list[i] + (list[i + 1] - list[i]) * (at - i);
    }

    /** What the engine makes for the air it gets at {@code rpm}, against what it would with nothing in the way. */
    public double letsAt(double rpm) {
        return at(lets, rpm);
    }

    /** How many steps too rich it is at {@code rpm} with the pedal down, as a computer's maps have steps: below 0, too lean. */
    public double richAt(double rpm) {
        return at(rich, rpm);
    }

    /** Whether there isn't enough fuel getting to it somewhere up its revs. */
    public boolean isStarved() {
        return limit != null;
    }

    /** The three places up its revs that somebody looks at to jet one, as shares of the redline: where the idle jet, the main jet, and the air jet have the most to say. */
    public static final double[] PLACES = {0.18, 0.5, 0.97};

    /** How rich it is at one of those. */
    public double richAt(int place) {
        return richAt(redline * PLACES[place]);
    }
}
