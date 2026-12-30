package com.reiko.cars.custom;

import com.reiko.cars.car.CarType;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.tuning.Upgrades;
import com.reiko.cars.setup.Handling;
import com.reiko.cars.wheels.Balance;
import com.reiko.cars.wheels.TireDesign;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What a ready-made car can do with other parts in it: what it did when it was new, more or less by how what's in it now compares with
 * what it came with. So a sedan with a V8 is still a sedan, and a car whose own parts all go back in is just what it was.
 */
public final class RestomodStats {
    /** The fastest any of them goes, in blocks a tick; and against how fast it was, whatever's under its hood. */
    private static final double FASTEST = 1.7;
    private static final double FASTER = 1.6;
    /** Quickest off the line on ordinary tires, which is all they hold on to. */
    private static final double HOLDS = 0.031;
    /**
     * What a battery pack that goes where a fuel tank was holds, against the gasoline that was in it; the other way round it's as much
     * tank as that pack makes room for.
     */
    private static final double PACK = 0.27 * 0.65;

    /** What's in it makes, and what it came with did. */
    public final EnginePower engine;
    public final double horsepower;
    public final double stockHorsepower;
    public final FuelType fuel;
    /** MJ its tank or battery holds, and what it burns of it each block. */
    public final double tank;
    public final double fuelPerBlock;
    /** Kilograms. */
    public final double mass;
    public final double topSpeed;
    public final double acceleration;
    public final double braking;
    public final double turnRate;
    /** How well it holds the road, and by how much better in the wet and on snow and ice, all against what it was. */
    public final double grip;
    public final double wet;
    public final double snow;
    public final double studs;
    /** How much better or worse it does off the road than it did: 1 would make any car as fast there as on it. */
    public final double rough;
    /** What its tires are for, or null if most of them are what it came with. */
    @Nullable
    public final Upgrades.Tires tires;
    /** How much better or worse it pulls a trailer, how fast its tires and its engine wear, and how high it sounds, against what it was. */
    public final double carry;
    public final double tireWear;
    public final double engineWear;
    public final double oilWear;
    /** How much its wheels shake it at speed, for not being balanced: see {@link com.reiko.cars.wheels.Balance}. */
    public final double shake;
    /** What its springs, and the way its wheels are lined up, do to the way it drives. */
    public final Handling handling;
    public final float pitch;
    /** Everything between it and the road. */
    public final List<BuildStats.Problem> problems;

    public RestomodStats(FrameKind frame, Build build) {
        CarType type = frame.type;
        Build stock = frame.stock;
        Fitted in = build.get(PartSlot.ENGINE);
        EnginePower was = new EnginePower(stock.get(PartSlot.ENGINE), stock);
        this.engine = new EnginePower(in, build);
        this.horsepower = engine.horsepower;
        this.stockHorsepower = was.horsepower;
        double power = Math.max(0.02, horsepower / stockHorsepower);
        double heavy = type.mass();
        this.mass = heavy + mass(build) - mass(stock);
        double light = heavy / mass;

        this.fuel = in == null ? type.fuel() : switch ((int) in.part().stat("fuel")) {
            case 1 -> FuelType.DIESEL;
            case 2 -> FuelType.ELECTRIC;
            default -> FuelType.GASOLINE;
        };
        double gasoline = type.isElectric() ? type.tankCapacity() / PACK : type.tankBuckets * FuelType.GASOLINE.bucketEnergy;
        this.tank = fuel == type.fuel() ? type.tankCapacity() : fuel.isElectric() ? gasoline * PACK
                : gasoline * fuel.bucketEnergy / FuelType.GASOLINE.bucketEnergy;
        this.fuelPerBlock = type.fuelPerBlock * thirst(in, engine) / thirst(stock.get(PartSlot.ENGINE), was) * Math.pow(Math.max(0.3, power), 0.35) * Math.pow(1.0 / light, 0.4);

        double hold = 0.0;
        double held = 0.0;
        double wears = 0.0;
        double wet = 0.0;
        double snow = 0.0;
        double studs = 0.0;
        double rough = 0.0;
        for (PartSlot slot : PartSlot.TIRES) {
            CustomPart tire = build.part(slot);
            CustomPart old = stock.part(slot);
            hold += (tire == null ? 0.2 : tire.stat("grip", 1.0F) * TireDesign.made(build.get(slot))) / 4.0;
            wears += TireDesign.wears(build.get(slot)) / 4.0;
            held += old.stat("grip", 1.0F) / 4.0;
            wet += (stat(tire, "wet") - stat(old, "wet")) / 4.0;
            snow += (stat(tire, "snow") - stat(old, "snow")) / 4.0;
            studs += (stat(tire, "studs") - stat(old, "studs")) / 4.0;
        }
        double turn = 0.0;
        double high = 0.0;
        double carry = 0.0;
        double springs = 0.0;
        for (PartSlot slot : new PartSlot[] {PartSlot.FRONT_SUSPENSION, PartSlot.REAR_SUSPENSION}) {
            CustomPart part = build.part(slot);
            CustomPart old = stock.part(slot);
            turn += (stat(part, "turn") - stat(old, "turn")) / 2.0;
            high += (stat(part, "lift") - stat(old, "lift")) / 2.0;
            carry += (stat(part, "carry") - stat(old, "carry")) / 2.0;
            springs += (stat(part, "grip") - stat(old, "grip")) / 2.0;
        }
        for (PartSlot slot : build.slots()) { // (and what's in suspension that came without)
            if (slot.suspension() != null) {
                CustomPart part = build.part(slot);
                turn += stat(part, "turn") / 2.0;
                high += stat(part, "lift") / 2.0;
                carry += stat(part, "carry") / 2.0;
                springs += stat(part, "grip") / 2.0;
            }
        }
        this.handling = Handling.of(frame, build, mass);
        for (PartSlot slot : build.slots()) {
            rough += build.part(slot).stat("rough") * (BuildStats.isOneEnd(build.part(slot)) ? 0.5 : 1.0);
        }
        for (PartSlot slot : stock.slots()) {
            rough -= stock.part(slot).stat("rough") * (slot.kind == PartKind.SUSPENSION ? 0.5 : 1.0);
        }
        this.grip = hold / held * (1.0 + springs);
        this.wet = wet;
        this.snow = snow;
        this.studs = studs;
        this.rough = rough + 0.02 * high;
        this.tires = tires(build, stock);
        this.carry = Mth.clamp(carry + (in == null ? 0.0 : stat(in.part(), "carry") - stat(stock.part(PartSlot.ENGINE), "carry")) + 0.15 * (power - 1.0), -1.0, 1.0);

        this.topSpeed = Math.min(type.topSpeed * Math.pow(power, 0.36) * Math.pow(light, 0.06) * (1.0 - 0.01 * Math.max(0.0, high)), Math.max(type.topSpeed, Math.min(FASTEST, type.topSpeed * FASTER))) * handling.rolls;
        this.acceleration = Math.min(type.acceleration * Math.pow(power, 0.8) * Math.pow(light, 0.9), Math.max(type.acceleration, HOLDS) * grip * handling.straight);
        this.braking = type.braking * grip * Math.pow(light, 0.3) * handling.straight;
        this.turnRate = type.turnRate * Math.sqrt(Math.max(0.1, grip)) * (1.0 + turn - 0.012 * high) * Math.pow(light, 0.12) * handling.cornering;
        this.shake = Balance.shakes(build);
        this.tireWear = (0.6 + 0.4 * hold) / (0.6 + 0.4 * held) * wears * Balance.wears(build) * handling.wears;
        this.engineWear = engine.wear / was.wear;
        this.oilWear = in != null && Engines.leaksOil(in) ? 6.0 : 1.0;
        this.pitch = in == null ? 1.0F : (float) (sound(in.part(), engine) / sound(stock.part(PartSlot.ENGINE), was));

        List<BuildStats.Problem> problems = new ArrayList<>(BuildStats.problems(frame, build));
        for (PartSlot rim : PartSlot.RIMS) {
            if (build.has(rim) && !build.get(rim).isTight()) {
                problems.add(new BuildStats.Problem(frame.slotName(rim), rim, BuildStats.Reason.LOOSE));
            }
        }
        this.problems = List.copyOf(problems);
    }

    private static double mass(Build build) {
        return build.fitted().stream().mapToDouble(Fitted::mass).sum();
    }

    private static double stat(@Nullable CustomPart part, String name) {
        return part == null ? 0.0 : part.stat(name);
    }

    /** What an engine burns against an ordinary one of the same power, and how much energy there is in what it burns. */
    private static double thirst(@Nullable Fitted engine, EnginePower power) {
        if (engine == null) {
            return 1.0;
        }
        double each = switch ((int) engine.part().stat("fuel")) {
            case 1 -> 3.6;
            case 2 -> 0.27;
            default -> 1.0;
        };
        return each * engine.part().stat("burn", 1.0F) * power.burn * (1.0 + power.boost * 0.6) / Math.sqrt(engine.made());
    }

    private static double sound(CustomPart engine, EnginePower power) {
        return engine.stat("redline", 1.0F) * (engine.stat("fuel") == 2.0F ? 1.0 : Math.sqrt(power.redline / (1.1 * engine.stat("rpm", 6000.0F))));
    }

    /** What most of its tires are for; null if that's what it came on. */
    @Nullable
    private static Upgrades.Tires tires(Build build, Build stock) {
        int[] count = new int[Upgrades.Tires.values().length];
        int same = 0;
        for (PartSlot slot : PartSlot.TIRES) {
            CustomPart tire = build.part(slot);
            if (tire == null || tire == stock.part(slot)) {
                same++;
            } else {
                count[CustomCar.kindOf(tire).ordinal()]++;
            }
        }
        Upgrades.Tires most = null;
        for (Upgrades.Tires kind : Upgrades.Tires.values()) {
            if (count[kind.ordinal()] > (most == null ? same - 1 : count[most.ordinal()])) {
                most = kind;
            }
        }
        return most;
    }

    /** What share of its speed it keeps off the road, if it kept {@code before} when it was new. */
    public double offRoad(double before) {
        return rough >= 0.0 ? before + (1.0 - before) * Math.min(1.0, rough) : Math.max(Math.min(before, CarsConfig.get(CarsConfig.OFF_ROAD_SPEED)), before * (1.0 + rough));
    }

    public boolean canRun() {
        return problems.isEmpty();
    }
}
