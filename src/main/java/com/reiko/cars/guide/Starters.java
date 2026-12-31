package com.reiko.cars.guide;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Cars to build before any other: few parts, none of them dear, and nothing about them that takes explaining. */
public final class Starters {
    /** One of them, in its color; its name and a line about it are {@code starter.reikocars.<id>} and {@code .about}. */
    public record Starter(String id, CarType type, int color, Build build) {
        public Blueprint plan(String name) {
            return new Blueprint(name, "", type, build, color, Livery.PLAIN);
        }
    }

    private static List<Starter> all;

    private Starters() {
    }

    public static synchronized List<Starter> all() {
        if (all == null) {
            all = List.of(
                    make("kart", CarType.YARD_KART_FRAME, 0xC8322B, Map.of()),
                    make("runabout", CarType.MICRO_FRAME, 0xF2B233, Map.of(PartSlot.TRANSMISSION, "transmission_auto3")),
                    make("compact", CarType.COMPACT_FRAME, 0x4C7FB8, Map.of(PartSlot.TRANSMISSION, "transmission_auto3", PartSlot.DRIVETRAIN, "drive_front", PartSlot.HOOD, "hood_flat", PartSlot.ROOF, "roof_hard")),
                    make("pickup", CarType.PICKUP_FRAME, 0x4F7A4A, Map.of(PartSlot.TRANSMISSION, "transmission_auto3")));
        }
        return all;
    }

    /** Whatever's needed, the parts in {@code first} before any other; then the rest of a car. */
    private static Starter make(String id, CarType type, int color, Map<PartSlot, String> first) {
        FrameKind frame = FrameKind.of(type);
        Build build = Planner.finish(frame, Build.EMPTY).build();
        build = Planner.dress(frame, build, color).build();
        for (Map.Entry<PartSlot, String> each : new java.util.TreeMap<>(first).entrySet()) {
            Planner.Try tried = Planner.fit(frame, build, List.of(each.getKey()), CustomParts.get(each.getValue()), Grade.STOCK, color);
            build = tried.build();
        }
        List<PartSlot> without = new ArrayList<>(List.of(PartSlot.SWAY_BARS, PartSlot.CHARM, PartSlot.GAUGES, PartSlot.SHIFTER, PartSlot.MIRRORS, PartSlot.SKIRTS));
        for (PartSlot slot : without) { // (for another day)
            build = build.without(slot);
        }
        return new Starter(id, type, color, build);
    }
}
