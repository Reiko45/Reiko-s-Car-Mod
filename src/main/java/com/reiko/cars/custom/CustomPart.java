package com.reiko.cars.custom;

import com.reiko.cars.interior.Upholstery;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * One part of a custom car: which kind it is, what it weighs in kilograms, what it's worth new in dollars (to each grade), and its
 * numbers, each by name; and what it comes covered in, if any of it is. What the names mean is in {@code tools/custom/partslist.py}, which the game's list of parts is made from.
 */
public record CustomPart(int index, String id, PartKind kind, float mass, List<Float> values, Map<String, Float> stats,
        @Nullable Upholstery cover) {
    /** What one made to {@code grade} is worth new, in dollars. */
    public float value(Grade grade) {
        return values.get(grade.ordinal());
    }

    /** Its number called {@code name}, or 0 if it hasn't one. */
    public float stat(String name) {
        return stat(name, 0.0F);
    }

    public float stat(String name, float otherwise) {
        return stats.getOrDefault(name, otherwise);
    }

    /** "V8 Engine". */
    public Component displayName() {
        return Component.translatable("item.reikocars." + id);
    }

    /** "The one with the rumble." */
    public Component about() {
        return Component.translatable("item.reikocars." + id + ".about");
    }

    public boolean is(String other) {
        return id.equals(other);
    }

    /** Made for a motorcycle: it goes on nothing else, and nothing else goes on one. */
    public boolean isBike() {
        return stat("bike") > 0.0F;
    }

    /** Made for a tractor, a combine, or what they work a field with: it goes on nothing else. */
    public boolean isFarm() {
        return id.startsWith("farm_");
    }

    /** Whether it's a car's part that goes on a tractor just as well: what's under the hood, and a few things round the driver. */
    public boolean isForTractors() {
        return !isBike() && !isElectric() && stat("rig") <= 0.0F && switch (kind) {
            case ENGINE, INTAKE, BOOST, IGNITION, ALTERNATOR, TRANSMISSION, RADIATOR, BATTERY, PUMP, NITROUS, DIFFERENTIAL, BRAKE, STEERING_WHEEL, ORNAMENT -> true;
            case SHIFTER -> !id.equals("shifter_column"); // (a tractor's column has nothing round it to hang one on)
            case PLOW -> !isFarm();
            default -> false;
        };
    }

    /** What holds a motorcycle's front wheel, rather than its back one. */
    public boolean isFork() {
        return id.startsWith("fork_");
    }

    /** A fairing that's bolted to the frame, and stays where it is when the bars turn. */
    boolean isFixed() {
        return stat("fixed") > 0.0F;
    }

    /** A drive with only one speed, for an electric motor. */
    public boolean isSingleSpeed() {
        return is("transmission_single") || is("gearbox_single");
    }

    /** What its kind is called: "Steering Wheels", or on a motorcycle, "Handlebars". */
    public Component kindName() {
        return isBlock() ? Component.translatable("part_kind.reikocars.engine_block") : !isBike() && isPack() ? Component.translatable("part_kind.reikocars.battery_pack")
                : !isBike() && kind == PartKind.ENGINE && stat("fuel") == 2.0F ? Component.translatable("part_kind.reikocars.electric_motor") : isBike() ? kind.bikeName() : isFarm() ? kind.farmName() : kind.displayName();
    }

    /** A battery pack, which goes where the fuel tank would. */
    public boolean isPack() {
        return id.startsWith("pack_");
    }

    /** A roof that leaves the car open over the seats: what's drawn only under a roof goes. */
    public boolean isOpenRoof() {
        return is("roof_open") || is("roof_targa") || isConvertible();
    }

    /** A roof that folds away, or goes over the back, at the touch of a button: up, the car's as good as closed. */
    public boolean isConvertible() {
        return stat("folds") > 0.0F || stat("flips") > 0.0F;
    }

    /** A semi's fuel tanks: one hung on each side of its frame, under the doors, with steps on them. */
    public boolean isSaddle() {
        return stat("saddle") > 0.0F;
    }

    /** A windshield that's too low to hold a closed roof up. */
    public boolean isLowWindshield() {
        return is("windshield_low") || is("windshield_aero") || is("windshield_duvall");
    }

    /** A bare engine block, to build an engine in; not one that comes in one piece. */
    public boolean isBlock() {
        return kind == PartKind.ENGINE && stats.containsKey("scale");
    }

    /** Whether it's got anything to do with driving on electricity, or partly. */
    public boolean isElectric() {
        return kind.group == PartKind.Group.ELECTRIC || kind == PartKind.STATOR || kind == PartKind.ROTOR || kind == PartKind.INVERTER || kind == PartKind.MOTOR_COOLING
                || isPack() || isSingleSpeed() || stat("fuel") == 2.0F || stat("assist") > 0.0F || stat("solar") > 0.0F;
    }

    /** Which page of the Parts Bench it's on. */
    public PartKind.Group group() {
        if (isBike()) {
            return kind.group == PartKind.Group.EXTERIOR || kind == PartKind.SEATS || kind == PartKind.TANK && !isPack() ? PartKind.Group.BIKE_BODY : PartKind.Group.BIKE;
        }
        if (isFarm()) {
            return switch (kind) {
                case COUPLER, JACK, AXLE, TRAILER_LIGHTS -> PartKind.Group.IMPLEMENT;
                case TOW_GEAR, PLOW -> PartKind.Group.FARM_TOOLS;
                case LIGHT_BAR -> PartKind.Group.FARM_BODY;
                default -> kind.group == PartKind.Group.EXTERIOR || kind.group == PartKind.Group.INTERIOR ? PartKind.Group.FARM_BODY
                        : kind.group == PartKind.Group.MECHANICAL || kind.group == PartKind.Group.WHEELS ? PartKind.Group.FARM : kind.group;
            };
        }
        // (What an electric motor's built up from is with what engines are: it goes on the same stand.)
        return isBlock() ? PartKind.Group.ENGINE : stat("duty") > 0.0F ? PartKind.Group.EMERGENCY : isElectric() && kind.group != PartKind.Group.ENGINE ? PartKind.Group.ELECTRIC : kind.group;
    }

    /** What it's painted when it's new. */
    public int factoryColor() {
        return (int) stat("paint", Fitted.PRIMER);
    }

    /** Whether any of it's upholstered, and can be covered again. */
    public boolean isCovered() {
        return cover != null;
    }

    /** Whether what dye does to it is change the color of its light: underglow, rock lights, and speakers that light up; or of its smoke. */
    public boolean isLight() {
        return kind == PartKind.UNDERGLOW || stat("lit") == 1.0F || stat("tint") > 0.0F;
    }

    @Override
    public boolean equals(Object other) {
        return this == other;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id;
    }
}
