package com.reiko.cars.nitrous;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.fuel.FuelSizes;
import com.reiko.cars.fuel.FuelSystems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What the nitrous on a car comes to, when it's been built by hand and it's all there: how much is in the bottles, what gets by on the way to the engine, and what
 * each stage sprays. Everything's counted in horsepower: a jet lets by so many horsepower's worth of nitrous, and so many of fuel for it, and it's when those two
 * don't agree that it runs lean or rich.
 *
 * <p>Nitrous pushes itself along: how hard depends on nothing but how warm the bottle is. At {@link #RIGHT} degrees it's as it ought to be. A cold bottle sprays
 * less, with the same fuel, and runs rich; a hot one sprays more, and runs lean, which is how pistons melt.
 */
public final class NitrousSpec {
    /** How long a pound of it lasts, in seconds for one horsepower. */
    public static final double LASTS = 160.0;
    /** How warm a bottle wants to be, in degrees Celsius. */
    public static final double RIGHT = 32.0;
    /** The pounds to the square inch at freezing, and how fast that goes up with every degree. */
    private static final double FREEZING = 450.0;
    private static final double RISES = 0.0234;
    /** A pound of it takes this many degrees with it, out of a bottle that holds just that. */
    private static final double CHILLS = 14.0;
    /** The most steps too rich or too lean there's any sense in counting. */
    private static final double FAR = 14.0;

    /** What's in the way of all that a set of jets would spray. */
    public enum Limit {
        NOZZLE, SOLENOID, FUEL_SOLENOID, VALVE, LINES, PUMP, INJECTORS;

        public String id() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /**
     * One stage: which it is; whether it has no fuel of its own; its nozzles; how wide the jets are that nitrous and fuel come through, in thousandths of an inch;
     * the most it sprays, and that its solenoids let by; and how much more or less of it burns than from any other.
     */
    public record Stage(int index, CustomPart part, boolean dry, int nozzles, double nitrous, double fuel, double most, double lets, double feeds, double burns) {
        /** What its jets would let by, in horsepower, with nothing in the way. */
        public double asks(double psi) {
            return StageJets.sprays(nitrous, psi) * nozzles;
        }

        double sprays(double psi) {
            return Math.min(Math.min(asks(psi), most), lets * strong(psi));
        }

        double fuel(double bar) {
            return Math.min(StageJets.feeds(fuel, bar) * nozzles, feeds);
        }

        /** What's in the way in this one, or null. */
        @Nullable
        Limit limit(double bar) {
            double asks = asks(StageJets.PSI);
            return asks > lets * 1.02 && lets <= most ? Limit.SOLENOID : asks > most * 1.02 ? Limit.NOZZLE : !dry && StageJets.feeds(fuel, bar) * nozzles > feeds * 1.02 ? Limit.FUEL_SOLENOID : null;
        }
    }

    /** What's going into an engine: how much power it makes of it, how many steps too rich that is by itself, how much nitrous goes with it, and what's in the way of more. */
    public record Shot(double horsepower, double rich, double uses, @Nullable Limit limit) {
        public static final Shot NONE = new Shot(0.0, 0.0, 0.0, null);
    }

    public final Fitted bottles;
    public final BottleShape shape;
    public final double pounds;
    public final List<Stage> stages;
    public final ShotPlan plan;
    /** The pressure in the fuel lines, in bar, and how much fuel there is to be had from them over what the engine takes; and over what its injectors give it. */
    public final double bar;
    public final double fuel;
    public final double injects;
    public final boolean diesel;
    /** What the valves on the bottles and the lines from them let by, in horsepower. */
    public final double valves;
    public final double lines;
    /** The psi the disc in a bottle's valve goes at, and that the lines do. */
    public final double bursts;
    public final double holds;
    /** How many ticks the lines take to fill, and how long what's in them stays liquid, against ordinary ones. */
    public final double fills;
    public final double keeps;
    /** The share of a bottle that its siphon doesn't reach, with the car pulling away. */
    public final double leaves;
    public final boolean shuts;
    public final boolean blanket;
    public final boolean heater;
    public final boolean purges;
    /** What it takes from the battery to hold all of its solenoids open. */
    public final double clicks;

    private NitrousSpec(Build build, EnginePower engine) {
        this.bottles = build.get(PartSlot.NITROUS);
        this.shape = BottleShape.of(bottles);
        this.pounds = shape.pounds();
        this.plan = ShotPlan.of(build);
        this.bar = NitrousSystems.bar(build);
        CustomPart motor = build.part(PartSlot.ENGINE);
        this.diesel = motor != null && Engines.isDiesel(motor);
        double supply = Math.min(FuelSystems.pumps(build, bar), FuelSystems.isAny(build) ? FuelSystems.lines(build) : Double.MAX_VALUE);
        this.fuel = Math.max(0.0, supply - engine.horsepower);
        this.injects = Math.max(0.0, Math.min(supply, injectors(build)) - engine.horsepower);
        Build in = bottles.inside();
        CustomPart valve = in.part(PartSlot.BOTTLE_VALVE);
        CustomPart warmer = in.part(PartSlot.BOTTLE_WARMER);
        this.valves = valve.stat("lets") * shape.count();
        this.shuts = valve.stat("shuts") > 0.0F;
        this.leaves = in.part(PartSlot.SIPHON).stat("leaves");
        this.blanket = warmer != null && warmer.stat("keeps") > 0.0F;
        this.heater = warmer != null && warmer.stat("warms") > 0.0F;
        this.bursts = shape.bursts(bottles.part());
        Fitted line = build.get(PartSlot.NITROUS_LINES);
        this.lines = LineSize.lets(line.setting());
        this.holds = line.part().stat("bars");
        this.fills = LineSize.fills(line.setting(), line.part().stat("slow", 1.0F), 45.0);
        this.keeps = line.part().stat("keeps", 1.0F);
        this.purges = build.has(PartSlot.PURGE) && build.get(PartSlot.PURGE).isTight();
        List<Stage> stages = new ArrayList<>();
        for (int i = 0; i < PartSlot.STAGES.size(); i++) {
            Fitted stage = build.get(PartSlot.STAGES.get(i));
            if (NitrousSystems.isWhole(stage) && stage.isTight()) {
                stages.add(stage(i, stage, motor, bar));
            }
        }
        this.stages = List.copyOf(stages);
        this.clicks = PartSlot.STAGES.stream().map(build::get).filter(java.util.Objects::nonNull).flatMap(stage -> stage.inside().fitted().stream()).mapToDouble(each -> each.part().stat("current")).sum();
    }

    private static Stage stage(int index, Fitted stage, @Nullable CustomPart engine, double bar) {
        CustomPart part = stage.part();
        Fitted jets = stage.inside().get(PartSlot.STAGE_JETS);
        int nozzles = NitrousSystems.nozzles(part, engine);
        CustomPart fuel = stage.inside().part(PartSlot.STAGE_FUEL_SOLENOID);
        double[] wide = StageJets.isSet(jets.setting()) ? new double[] {StageJets.of(jets.setting()).nitrous(), StageJets.of(jets.setting()).fuel()} : StageJets.factory(part.stat("most"), nozzles, bar);
        return new Stage(index, part, NitrousSystems.isDry(part), nozzles, wide[0], wide[1], part.stat("most"), stage.inside().part(PartSlot.NITROUS_SOLENOID).stat("lets"),
                fuel == null ? 0.0 : fuel.stat("lets"), 1.0 + part.stat("spreads") + jets.part().stat("mist"));
    }

    /** What's on {@code build}, or null if it's a kit, or it isn't all there. */
    @Nullable
    public static NitrousSpec of(Build build, EnginePower engine) {
        if (!isReady(build)) {
            return null;
        }
        NitrousSpec out = new NitrousSpec(build, engine);
        return out.stages.isEmpty() ? null : out;
    }

    /** Whether there's all there has to be between a bottle and an engine, short of anything to spray it. */
    private static boolean isReady(Build build) {
        Fitted lines = build.get(PartSlot.NITROUS_LINES);
        Fitted button = build.get(PartSlot.NITROUS_CONTROLLER);
        return NitrousSystems.isWhole(build.get(PartSlot.NITROUS)) && build.get(PartSlot.NITROUS).isTight() && lines != null && lines.isTight() && button != null && button.isTight()
                && build.has(PartSlot.ENGINE) && build.part(PartSlot.ENGINE).stat("fuel") != 2.0F;
    }

    /** What the injectors on {@code build} feed all told, in horsepower: as much as anybody wants, for what comes in one piece. */
    private static double injectors(Build build) {
        Fitted intake = build.get(PartSlot.INTAKE);
        Fitted injectors = intake == null || !intake.part().isInjection() ? null : intake.inside().get(PartSlot.INJECTORS);
        CustomPart engine = build.part(PartSlot.ENGINE);
        return injectors == null || engine == null ? Double.MAX_VALUE
                : FuelSystems.feeds(FuelSizes.big(null, injectors), FuelSystems.injectors(intake.part(), NitrousSystems.cylinders(engine)), FuelSystems.inLines(build, 0.0), Engines.isDiesel(engine));
    }

    // ---- how hard it pushes ----

    /** The pounds to the square inch in a bottle at {@code degrees} Celsius. */
    public static double psi(double degrees) {
        return FREEZING * Math.exp(RISES * degrees);
    }

    /** How warm one is that has {@code psi} in it. */
    public static double degrees(double psi) {
        return Math.log(Math.max(1.0, psi) / FREEZING) / RISES;
    }

    /** How much more gets through any hole with {@code psi} behind it than ought to. */
    public static double strong(double psi) {
        return Math.sqrt(Math.max(0.0, psi) / StageJets.PSI);
    }

    /** How many degrees colder the bottles get for every pound that comes out of them. */
    public double chills() {
        return CHILLS / Math.max(1.0, pounds) * (blanket ? 0.7 : 1.0);
    }

    // ---- what it sprays ----

    /** All of its stages, wide open, with the bottles at {@code psi}. */
    public Shot all(double psi) {
        double[] opens = {1.0, 1.0, 1.0};
        return at(psi, opens);
    }

    /** One of them by itself, by its number. */
    public Shot only(int stage, double psi) {
        double[] opens = new double[PartSlot.STAGES.size()];
        opens[stage] = 1.0;
        return at(psi, opens);
    }

    /** Whether {@code shot} runs lean because there's no more fuel to be had, rather than for its jets. */
    public boolean needsFuel(Shot shot) {
        return shot.limit == Limit.PUMP || shot.limit == Limit.INJECTORS;
    }

    /** What goes in with each stage open as far as {@code opens} has it, 0 to 1, by its number. */
    public Shot at(double psi, double[] opens) {
        double wet = 0.0;
        double dry = 0.0;
        double fed = 0.0;
        double burns = 0.0;
        Limit limit = null;
        for (Stage stage : stages) {
            double open = opens[stage.index];
            if (open <= 0.0) {
                continue;
            }
            double sprays = stage.sprays(psi) * open;
            if (stage.dry) {
                dry += sprays;
            } else {
                wet += sprays;
                fed += stage.fuel(bar) * open;
            }
            burns += sprays * stage.burns;
            limit = limit == null ? stage.limit(bar) : limit;
        }
        double wants = wet + dry;
        if (wants <= 0.0) {
            return Shot.NONE;
        }
        // Whatever the bottles and the lines won't let by, every stage goes short of.
        double pipe = Math.min(valves, lines) * strong(psi);
        double gets = Math.min(1.0, pipe / wants);
        if (gets < 0.98) {
            limit = valves < lines ? Limit.VALVE : Limit.LINES;
        }
        // And the same for fuel: a pump that's only just enough for the engine has none to spare.
        if (fed > fuel * 1.01) {
            fed = fuel;
            limit = Limit.PUMP;
        }
        double adds = diesel ? dry * gets : Math.min(dry * gets, injects);
        if (adds < dry * gets * 0.98) {
            limit = injects < fuel ? Limit.INJECTORS : Limit.PUMP;
        }
        double nitrous = wants * gets;
        double rich = Mth.clamp(((fed + adds) / nitrous - 1.0) / StageJets.STEP, -FAR, FAR);
        return new Shot(burns * gets * worth(rich), rich, nitrous, limit);
    }

    /**
     * What goes in with the engine {@code share} of the way to its redline, going all the way up in {@code ticks}, with the key held from the start: what a dyno sees of what
     * the controller's set to do.
     */
    public Shot along(double share, double ticks) {
        if (!plan.allows(share)) {
            return Shot.NONE;
        }
        double since = (share - plan.from() / (double) ShotPlan.REDLINE) * ticks;
        double[] opens = new double[PartSlot.STAGES.size()];
        for (int i = 0; i < stages.size(); i++) {
            opens[stages.get(i).index] = plan.opens(i, since);
        }
        return at(StageJets.PSI, opens);
    }

    /** How much of a shot turns into power that's so many steps too rich, or too lean: too much fuel puts it out, and with too little there's oxygen left over. */
    private static double worth(double rich) {
        return Math.max(0.25, 1.0 - (rich > 0.0 ? 0.0055 : 0.0035) * rich * rich);
    }

    /** How many seconds the bottles last, spraying that. */
    public double lasts(Shot shot) {
        return shot.uses <= 0.0 ? 0.0 : pounds * LASTS / shot.uses;
    }

    // ---- what that does to an engine ----

    /** What {@code engine} makes at {@code rpm} for a shot to be measured against: it isn't let be next to nothing, for all that it is just off idle. */
    private static double against(EnginePower engine, double rpm) {
        return Math.max(engine.power(rpm), engine.horsepower * 0.16);
    }

    /** How many steps too rich what's in the cylinders is all told: what {@code shot} brings counts double, being all in one place. */
    public static double mixture(EnginePower engine, Shot shot, double rpm) {
        double share = Math.min(1.0, 2.0 * shot.horsepower / (against(engine, rpm) + shot.horsepower));
        return engine.richAt(rpm) * (1.0 - share) + shot.rich * share;
    }

    /** How near it is to knocking, spraying that: over 1, it does. */
    public static double knocks(EnginePower engine, Shot shot, double rpm) {
        if (engine.compression <= 0.0 || engine.compression > 15.0) {
            return 0.0;
        }
        return Math.max(0.0, engine.knockAt(rpm) + 0.42 * shot.horsepower / against(engine, rpm) - 0.035 * mixture(engine, shot, rpm));
    }

    /** How hard {@code shot} presses on the weakest part of {@code engine} at {@code rpm}, against what that takes: the slower it's turning, the harder. */
    public static double strains(EnginePower engine, Shot shot, double rpm) {
        return engine.pressedAt(rpm) * (1.0 + 1.3 * shot.horsepower / against(engine, rpm)) * (1.0 + 0.8 * Math.max(0.0, knocks(engine, shot, rpm) - 1.0));
    }

    /**
     * What's likeliest to go in {@code engine} spraying that at {@code rpm}, or null if it takes it: too little fuel melts a piston, knocking hammers one to bits, and
     * the rest is down to how much it's been built to take.
     */
    @Nullable
    public static EnginePower.Risk risk(EnginePower engine, Shot shot, double rpm) {
        if (shot.horsepower <= 0.0) {
            return null;
        }
        double over = strains(engine, shot, rpm) - EnginePower.BREAKS;
        double lean = engine.compression > 15.0 ? 0.0 : (-mixture(engine, shot, rpm) - 3.0) * 0.075;
        double knock = (knocks(engine, shot, rpm) - 1.12) * 0.7;
        double worst = Math.max(over, Math.max(lean, knock));
        if (worst <= 0.0) {
            return null;
        }
        PartSlot pistons = engine.weakest == null ? null : PartSlot.PISTONS;
        return worst == lean ? new EnginePower.Risk(lean, pistons, EnginePower.Cause.LEAN, rpm) : worst == knock ? new EnginePower.Risk(knock, pistons, EnginePower.Cause.KNOCK, rpm)
                : new EnginePower.Risk(over, engine.weakest, EnginePower.Cause.PRESSURE, rpm);
    }

    /** The most of a shot that {@code engine} is good for at {@code rpm} before anything's near breaking, in horsepower, mixed as it ought to be. */
    public static double takes(EnginePower engine, double rpm) {
        double low = 0.0;
        double high = 2000.0;
        for (int i = 0; i < 24; i++) {
            double middle = (low + high) / 2.0;
            if (risk(engine, new Shot(middle, 0.0, middle, null), rpm) == null) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return low;
    }

    /** The slowest {@code engine} may be turning for {@code shot} not to be more than it takes, as a share of its redline; or 1 if there's no such thing. */
    public static double safeFrom(EnginePower engine, Shot shot) {
        for (int i = 4; i <= ShotPlan.REDLINE; i++) {
            if (risk(engine, shot, engine.redline * i / ShotPlan.REDLINE) == null) {
                return i / (double) ShotPlan.REDLINE;
            }
        }
        return 1.0;
    }
}
