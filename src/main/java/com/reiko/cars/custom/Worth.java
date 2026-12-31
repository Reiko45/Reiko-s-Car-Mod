package com.reiko.cars.custom;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.wash.Dirt;
import com.reiko.cars.paint.Paint;
import java.util.EnumMap;
import java.util.Map;

/**
 * What a custom car is worth, in cents: what its frame and every part on it would cost new (a race one more than a junk one), less
 * for the wear on each, then more or less for how good a car they add up to, and less for dirt. A dealership pays a share of it,
 * which its owner sets.
 *
 * @param parts   what's on it, new, for each of the Parts Bench's pages ({@link PartKind.Group#FRAMES} is the bare frame)
 * @param wear    what wear, dents and broken glass take off that
 * @param build   what being a good car adds, or what not running takes off
 * @param dirt    what dirt takes off
 * @param care    what a shine on its paint adds
 */
public record Worth(Map<PartKind.Group, Long> parts, long wear, long build, long dirt, long care) {
    /** What a worn-out part is still worth, against a new one: as for any trade-in. */
    public static final double WORN_OUT = 0.4;
    /** What a body section that's been let in is worth, in dollars. */
    private static final double SECTION = 9.0;
    /** What upholstery somebody's sewn for it adds to a part, in dollars. */
    private static final double COVER = 14.0;
    /** What a car that won't run is worth against its parts: somebody has to finish it, or take it to bits. */
    public static final double UNFINISHED = 0.6;
    /** What one that was a wreck once and has been restored is worth, against a new one like it: there's a story to it. */
    public static final double RESTORED = 1.15;

    public static Worth of(CustomCar car) {
        return of(car.carType(), car.build(), car.frameRust(), car.past() == Past.RESTORED, car.condition(), car.dirt()).cared(car.care()).lit(car.service().isLit());
    }

    private Worth cared(com.reiko.cars.care.Care care) {
        return new Worth(parts, wear, build, dirt, Math.round(total() * (care.worth() - 1.0)));
    }

    /** What a check engine light that's on takes off: nobody pays full price for one of those. */
    private static final double LIT = 0.05;

    private Worth lit(boolean is) {
        return !is ? this : new Worth(parts, wear - Math.round(total() * LIT), build, dirt, care);
    }

    public static Worth of(CarType frame, Build build, CarCondition condition, float dirt) {
        return of(frame, build, Rust.CLEAN, false, condition, dirt);
    }

    public static Worth of(CarType frame, Build build, int frameRust, boolean restored, CarCondition condition, float dirt) {
        double each = 100.0 * CarsConfig.get(CarsConfig.PARTS_VALUE);
        Map<PartKind.Group, Double> parts = new EnumMap<>(PartKind.Group.class);
        Metalwork work = build.work();
        double bare = frameValue(work.form().design(), frame);
        if (work.form().rear() != null) {
            bare = (bare + frameValue(work.form().rearDesign(), work.form().rear())) / 2.0; // half of each
        }
        bare = (bare * (work.form().half() == Metalwork.Half.WHOLE ? 1.0 : 0.5) + work.form().stretch() / Metalwork.SECTION * SECTION) * Rust.worth(frameRust) * each;
        java.util.Set<PartSlot> offcuts = com.reiko.cars.welding.Welding.offcuts(FrameKind.of(frame).shaped(work), build);
        parts.put(PartKind.Group.FRAMES, bare);
        double worn = bare * left(condition.body());
        for (PartSlot slot : build.slots()) {
            if (offcuts.contains(slot)) {
                continue; // (what's left of a part that's gone with the other half)
            }
            Fitted fitted = build.get(slot);
            for (Fitted part : fitted.parts()) { // (an engine built by hand is a good many)
                double value = part(part) * each;
                parts.merge(part.part().group(), value, Double::sum);
                worn += value * left(shape(slot, condition));
            }
        }
        double total = parts.values().stream().mapToDouble(Double::doubleValue).sum();
        double built = worn * share(new BuildStats(FrameKind.of(frame), build)) * (restored ? RESTORED : 1.0) * welds(work);
        double dirty = built * Dirt.tradeInShare(dirt);
        Map<PartKind.Group, Long> rounded = new EnumMap<>(PartKind.Group.class);
        parts.forEach((group, value) -> rounded.put(group, Math.round(value)));
        return new Worth(rounded, Math.round(worn - total), Math.round(built - worn), Math.round(dirty - built), 0L);
    }

    /** What a frame of {@code type} is worth, in dollars; or one that somebody's designed: what's in it, and a bit for the work. */
    public static double frameValue(@org.jetbrains.annotations.Nullable com.reiko.cars.chassis.FrameDesign design, CarType type) {
        return design == null ? CustomParts.frameValue(type.id()) : FrameKind.of(design).test().value();
    }

    /**
     * What the parts that have been swapped on a ready-made car add to what it's worth, or take off it (one that's been stripped is worth
     * that much less), in cents.
     */
    public static double swapped(Restomod car) {
        return CarsConfig.get(CarsConfig.PARTS_VALUE) * 100.0 * (parts(car.build(), car.car.condition()) - parts(car.frame().stock, car.car.condition()));
    }

    private static double parts(Build build, CarCondition condition) {
        return build.slots().stream().mapToDouble(slot -> build.get(slot).parts().stream().mapToDouble(Worth::part).sum() * left(shape(slot, condition))).sum();
    }

    /**
     * What one part is worth, in dollars, before any wear: less if it's rusty, and more if it's been made well by hand, or has a finish
     * on it that costs something.
     */
    public static double part(Fitted fitted) {
        double paint = fitted.plating() != null ? fitted.plating().value() : fitted.rust() == Rust.CLEAN ? Paint.finish(fitted.color()).value : 0.0;
        return fitted.part().value(fitted.grade()) * Rust.worth(fitted.rust()) * fitted.craft().level().worth + paint + (fitted.cover() == null ? 0.0 : COVER) + (fitted.glazing() == null ? 0.0 : fitted.glazing().worth())
                + (fitted.composite() == null ? 0.0 : fitted.composite().value(fitted.part()));
    }

    /** What its welds do to a car's worth: a good job adds something, and one nobody'd trust their neck to takes some off. */
    private static double welds(Metalwork work) {
        double out = 1.0;
        for (Metalwork.Seam seam : Metalwork.Seam.values()) {
            out *= work.isWelded(seam) ? 0.92 + 0.14 * work.strength(seam) : 1.0;
        }
        int[] ground = work.ground();
        return ground[1] == 0 ? out : out * (0.97 + 0.03 * ground[0] / ground[1]);
    }

    private static double left(float shape) {
        return WORN_OUT + (1.0 - WORN_OUT) * shape;
    }

    /** What shape the part in {@code slot} is in, from 1 as new down to 0: what a car's condition keeps count of covers all of them. */
    public static float shape(PartSlot slot, CarCondition condition) {
        CarDamage damage = condition.damage();
        return switch (slot.kind) {
            case ENGINE -> Math.min(condition.engine(), 0.5F + 0.5F * condition.oil());
            case INTAKE, BOOST, IGNITION, ALTERNATOR, EXHAUST, RADIATOR, PUMP, TRANSMISSION, DRIVETRAIN, DIFFERENTIAL, CHARGE_PIPES, INTERCOOLER, BLOW_OFF, CRANK_PULLEY, BLOWER_PULLEY, BLOWER_BELT, FUEL_LINES, HEADERS, NITROUS_STAGE, WATER_PUMP, COOLANT_HOSES, OIL_COOLER -> condition.engine();
            case TIRE -> condition.tires();
            case BRAKE -> condition.brakes();
            case WINDSHIELD -> 1.0F - damage.window(CarDamage.WINDSHIELD) / 2.0F;
            case HEADLIGHTS -> whole(damage, CarDamage.FRONT_LEFT, CarDamage.FRONT_RIGHT);
            case TAILLIGHTS -> whole(damage, CarDamage.REAR_LEFT, CarDamage.REAR_RIGHT);
            default -> slot.kind.group == PartKind.Group.EXTERIOR || slot.kind == PartKind.RIM ? condition.body() : 1.0F;
        };
    }

    private static float whole(CarDamage damage, int left, int right) {
        return (damage.lightBroken(left) ? 0.0F : 0.5F) + (damage.lightBroken(right) ? 0.0F : 0.5F);
    }

    /** What a car these are the makings of is worth against its parts: from a tenth less for a rust bucket to half as much again. */
    private static double share(BuildStats stats) {
        return !stats.canRun() ? UNFINISHED : switch (stats.letter()) {
            case "S" -> 1.5;
            case "A" -> 1.35;
            case "B" -> 1.2;
            case "C" -> 1.1;
            case "D" -> 1.0;
            default -> 0.9;
        };
    }

    /** All of it, in cents. */
    public long total() {
        return Math.max(0, parts.values().stream().mapToLong(Long::longValue).sum() + wear + build + dirt + care);
    }
}
