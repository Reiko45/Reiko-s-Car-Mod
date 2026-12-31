package com.reiko.cars.client.dashboard;

import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.dashboard.Reading;
import com.reiko.cars.dashboard.Thing;
import com.reiko.cars.dashboard.Warning;
import java.util.Locale;
import net.minecraft.util.Mth;

/** A dashboard that isn't in any car, showing what it does all the same: on the bench's screen, where its switches can be flipped and it can be given some gas; and still, in a picture. */
final class TryOut implements DashState {
    /** What it's like when nobody touches it: for pictures. Its engine's running, and it's going along. */
    static final TryOut STILL = still();

    private static final double[] GEARS = {0.18, 0.34, 0.52, 0.74, 1.0};
    private static final double REDLINE = 6.5;

    private boolean on = true;
    private boolean gas;
    private double pace;
    private double revs = 0.9;
    private int gear;
    private int ticks;
    private float partial;
    private float heat = 0.45F;
    /** What's been flipped, by where it is in the design, and how far over each thing's got. */
    private final boolean[] flipped = new boolean[DashDesign.MOST];
    private final float[] was = new float[DashDesign.MOST];
    private final float[] now = new float[DashDesign.MOST];
    private int climate;

    private static TryOut still() {
        TryOut out = new TryOut();
        out.pace = 0.46;
        out.gear = 2;
        out.revs = 3.9;
        out.ticks = 40;
        return out;
    }

    /** As if it were at the top of a gear, with a few things switched on: for a picture that shows a bit of everything. */
    static TryOut lively(DashDesign design) {
        TryOut out = still();
        for (int i = 0; i < design.things.size(); i++) {
            Thing thing = design.things.get(i);
            if (thing.kind() == Thing.Kind.SWITCH && i % 3 == 1) {
                out.flipped[i] = true;
                out.was[i] = out.now[i] = 1.0F;
            }
        }
        out.ticks = 23;
        return out;
    }

    void tick() {
        ticks++;
        double goes = on && gas ? 1.0 : 0.0;
        pace += on ? (goes - pace) * (gas ? 0.013 : 0.02) : -pace * 0.03;
        while (gear < GEARS.length - 1 && gas && pace > GEARS[gear] * 0.9) {
            gear++;
        }
        while (gear > 0 && pace < GEARS[gear - 1] * 0.62) {
            gear--;
        }
        double turning = !on ? 0.0 : Math.max(gas && pace < 0.02 ? 2.2 : 0.9, pace / GEARS[gear] * REDLINE * 1.02);
        revs += (turning - revs) * 0.34;
        heat += ((on ? gas ? 0.7F : 0.45F : 0.2F) - heat) * 0.01F;
        for (int i = 0; i < now.length; i++) {
            was[i] = now[i];
            now[i] += Math.clamp((flipped[i] ? 1.0F : 0.0F) - now[i], -0.34F, 0.34F);
        }
    }

    TryOut at(float partialTick) {
        partial = partialTick;
        return this;
    }

    void gas(boolean down) {
        gas = down;
    }

    boolean isGas() {
        return gas;
    }

    void turnKey() {
        on = !on;
    }

    /** Works thing {@code index}; whether it's on, now. */
    boolean flip(DashDesign design, int index) {
        Thing thing = design.things.get(index);
        if (thing.kind() == Thing.Kind.SWITCH && thing.job() == com.reiko.cars.dashboard.Job.CLIMATE) {
            climate = (climate + 1) % 3;
            flipped[index] = climate != 0;
        } else {
            flipped[index] = !flipped[index];
        }
        return flipped[index];
    }

    /** The design's things aren't the ones they were. */
    void forget() {
        java.util.Arrays.fill(flipped, false);
        java.util.Arrays.fill(now, 0.0F);
        java.util.Arrays.fill(was, 0.0F);
        climate = 0;
    }

    @Override
    public boolean isOn() {
        return on;
    }

    private static boolean miles() {
        return CarsClientConfig.speedUnit() == CarsClientConfig.SpeedUnit.MPH;
    }

    @Override
    public double speed() {
        return pace * topSpeed();
    }

    @Override
    public double topSpeed() {
        return miles() ? 130.0 : 210.0;
    }

    @Override
    public String unit() {
        return miles() ? "MPH" : "KMH";
    }

    @Override
    public double revs() {
        return revs;
    }

    @Override
    public double redline() {
        return REDLINE;
    }

    @Override
    public double share(Reading reading) {
        return switch (reading) {
            case CLOCK -> 10.15 / 12.0;
            case COMPASS -> 0.12 + 0.02 * Math.sin(time() * 0.4);
            case OUTSIDE -> 0.59;
            default -> !on ? 0.0 : switch (reading) {
                case FUEL -> 0.7;
                case TEMP -> heat;
                case OIL -> 0.3 + 0.4 * revs / REDLINE;
                case VOLTS -> 0.7;
                case BOOST -> gas ? Math.clamp(revs / REDLINE * 1.2 - 0.2, 0.0, 0.9) : 0.12;
                case NITROUS -> 0.85;
                case BRAKES -> 0.25;
                default -> 0.0;
            };
        };
    }

    @Override
    public String says(Reading reading) {
        return switch (reading) {
            case SPEED -> Long.toString(Math.round(speed()));
            case RPM -> Long.toString(Math.round(revs * 20.0) * 50L);
            case OIL -> Long.toString(Math.round(share(reading) * 80.0));
            case VOLTS -> String.format(Locale.ROOT, "%.1f", 10.0 + 6.0 * share(reading));
            case OUTSIDE -> miles() ? "70" : "21";
            case CLOCK -> "10:09";
            case COMPASS -> "NE";
            case GEAR -> Integer.toString(gear + 1);
            case ODOMETER -> "12407";
            case TEMP -> miles() ? "194" : "90";
            case BRAKES -> miles() ? "320" : "160";
            default -> Long.toString(Math.round(share(reading) * 100.0));
        };
    }

    @Override
    public boolean warns(Warning warning) {
        return switch (warning) {
            // (All of them for a moment after the key's turned, as a car does it.)
            case LEFT, RIGHT -> ticks % 24 < 12;
            case SHIFT -> revs > REDLINE * 0.92;
            case LIGHTS -> true;
            default -> ticks < 30;
        };
    }

    @Override
    public float over(int index) {
        return Mth.lerp(partial, was[index], now[index]);
    }

    @Override
    public boolean isLit(int index) {
        return on && flipped[index];
    }

    @Override
    public float blows() {
        return climate == 1 ? 1.0F : climate == 2 ? -1.0F : 0.0F;
    }

    @Override
    public double time() {
        return (ticks + partial) / 20.0;
    }

    @Override
    public boolean paintsScreen() {
        return true;
    }
}
