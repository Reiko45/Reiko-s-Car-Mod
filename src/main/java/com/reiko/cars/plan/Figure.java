package com.reiko.cars.plan;

import com.reiko.cars.config.CarsConfig;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.Worth;
import com.reiko.economy.api.EconomyApi;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * One number a planned car's judged by, and how two cars compare by it.
 *
 * @param value  what it is, to the nearest that's worth saying
 * @param most   what fills its bar
 * @param better 1 if more of it is better, -1 if less is, 0 if that depends
 */
public record Figure(String id, double value, double most, int better) {
    /** What an ordinary finished car does, which gets 100 (see {@link BuildStats#score}): how hard it pulls away and stops, and how fast it turns. */
    private static final double PULLS = 0.012;
    private static final double STOPS = 0.04;
    private static final double TURNS = 4.0;
    /** A range nobody'd measure, for something that burns next to nothing. */
    private static final double FARTHEST = 99_900.0;

    /** Everything there is to say about {@code plan}, whose numbers are {@code stats}. */
    public static List<Figure> of(Blueprint plan, BuildStats stats) {
        List<Figure> out = new ArrayList<>();
        boolean goes = stats.score > 0;
        out.add(new Figure("power", Math.round(stats.horsepower), 900.0, 1));
        out.add(new Figure("weight", Math.round(stats.mass), stats.frame.type.isHeavyFrame() || stats.frame.farm ? 12_000.0 : 4_000.0, -1));
        double speed = goes ? stats.topSpeed * CarsConfig.get(CarsConfig.SPEED) * CarsClientConfig.speedUnit().perBlockPerTick : 0.0;
        out.add(new Figure("speed", Math.round(speed), 1.8 * CarsClientConfig.speedUnit().perBlockPerTick, 1));
        out.add(new Figure("acceleration", goes ? Math.round(100.0 * stats.acceleration / PULLS) : 0.0, 300.0, 1));
        out.add(new Figure("braking", Math.round(100.0 * stats.braking / STOPS), 220.0, 1));
        out.add(new Figure("cornering", Math.round(100.0 * stats.turnRate / TURNS), 200.0, 1));
        out.add(new Figure("off_road", Math.round(100.0 * stats.rough), 100.0, 1));
        if (stats.drawbar > 0.0) {
            out.add(new Figure("drawbar", Math.round(stats.drawbar), 400.0, 1));
        }
        double holds = stats.pack != null ? stats.pack.holds : stats.tank;
        out.add(new Figure("range", goes && stats.fuelPerBlock > 0.0 ? Math.min(FARTHEST, BuildStats.blocks(holds / stats.fuelPerBlock)) : 0.0, 20_000.0, 1));
        out.add(new Figure("price", price(plan), 5_000_000.0, 0));
        return out;
    }

    /** What all its parts are worth new, in cents: what they'd cost, bought. */
    public static long price(Blueprint plan) {
        return Worth.of(plan.frame(), plan.build(), CarCondition.NEW, 0.0F).parts().values().stream().mapToLong(Long::longValue).sum();
    }

    public Component label() {
        return Component.translatable("plan.reikocars.figure." + id);
    }

    /** "212 hp"; for what's only measured against other cars, just how it does, where 100's an ordinary one. */
    public Component text() {
        return text(value);
    }

    private Component text(double value) {
        return switch (id) {
            case "price" -> Component.literal(EconomyApi.get().format(Math.round(value)));
            case "speed" -> Component.literal(number(value) + " ").append(Component.translatable(CarsClientConfig.speedUnit().translationKey));
            case "power", "drawbar", "weight", "off_road" -> Component.translatable("plan.reikocars.figure." + id + ".value", number(value));
            default -> Component.literal(value <= 0.0 ? "-" : number(value));
        };
    }

    /** How far it is from what it was in {@code before}: "+38", or null if it's the same. */
    @org.jetbrains.annotations.Nullable
    public Component change(Figure before) {
        double by = value - before.value;
        return by == 0.0 ? null : Component.literal(by > 0.0 ? "+" : "-").append(id.equals("price") ? text(Math.abs(by)) : Component.literal(number(Math.abs(by))));
    }

    /** 1 if it's better than {@code before} was, -1 if it's worse, and 0 if it's neither. */
    public int against(Figure before) {
        return (int) Math.signum(value - before.value) * better;
    }

    /** How full its bar is, from 0 to 1. */
    public float share() {
        return (float) Math.clamp(value / most, 0.0, 1.0);
    }

    private static String number(double value) {
        return String.format(Locale.ROOT, "%,d", Math.round(value));
    }
}
