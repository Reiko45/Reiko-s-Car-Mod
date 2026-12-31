package com.reiko.cars.custom;

import com.reiko.cars.car.CarType;
import com.reiko.cars.trailer.TrailerType;
import java.util.List;

/**
 * What to put a part on to show it by itself, on the Parts Bench, in JEI or in a machine: a middling sort of frame it goes on, with
 * whatever it needs there, and which of its places to see it in.
 */
public record Showing(PartSlot slot, Layout layout) {
    public static Showing of(CustomPart part) {
        PartKind.Group group = part.kind().group;
        PartSlot first = PartSlot.of(part.kind()).getFirst();
        if (part.isFarm()) {
            return farm(part, first);
        }
        if (group == PartKind.Group.TRAILER) {
            return new Showing(first, Layout.of(trailerFor(part), Build.EMPTY));
        }
        if (first.isInside()) {
            return new Showing(first, Layout.of(FrameKind.of(CarType.MIDSIZE_FRAME), Build.EMPTY)); // (no frame takes those: they go in an engine)
        }
        FrameKind frame = FrameKind.of(part.isBike() ? CarType.CAFE_FRAME
                : part.kind() == PartKind.EXTRA_AXLE ? CarType.MULTI_AXLE_FRAME // (the only one with room, as it comes)
                : part.stat("bed") > 50.0F ? CarType.CABOVER_FRAME : part.stat("truck") > 0.0F || part.stat("rotator") > 0.0F ? CarType.HAULER_FRAME // (what needs a lot of truck)
                : part.stat("lengthwise") > 0.0F || part.kind() == PartKind.DRAWERS || part.kind() == PartKind.WATER_TANK && part.stat("shower") <= 0.0F ? CarType.VAN_FRAME // (or roof, or room in the back)
                : group == PartKind.Group.EXPEDITION ? CarType.OFF_ROAD_FRAME
                : group == PartKind.Group.ADDONS || group == PartKind.Group.WILD || group == PartKind.Group.EMERGENCY ? CarType.PICKUP_FRAME
                : part.stat("bus") > 0.0F || part.kind() == PartKind.STOP_ARM ? CarType.SCHOOL_BUS_FRAME
                : part.stat("rig") > 0.0F ? CarType.LONG_NOSE_FRAME : CarType.MIDSIZE_FRAME);
        if (part.isToyOnly()) {
            return onToy(part);
        }
        if (group == PartKind.Group.WORKSHOP) {
            return new Showing(first, Layout.of(FrameKind.of(CarType.PICKUP_FRAME), Build.EMPTY.with(PartSlot.REAR_BODY, Fitted.tight(CustomParts.get("rear_service")))));
        }
        if (group == PartKind.Group.CAMPER || part.stat("box") > 0.0F) {
            return home(part, first);
        }
        PartSlot slot = PartSlot.of(part.kind()).stream().filter(each -> frame.takes(each, part)).findFirst().orElseThrow();
        // An engine for the ones that bolt to it, pipes for exhaust tips, and whatever else it goes by where it is.
        Build under = Build.EMPTY;
        for (PartSlot need : frame.needs(slot)) {
            String with = switch (need) {
                case ENGINE -> part.isBike() ? "engine_parallel_twin" : "engine_v8";
                case EXHAUST -> "exhaust_stock";
                case STEERING_WHEEL -> part.isBike() ? "bars_street" : null;
                case DASHBOARD -> part.kind().group == PartKind.Group.WIRING ? "dash_basic" : null;
                case REAR_BODY -> part.isBike() ? "tail_classic" : part.kind() == PartKind.SUBWOOFER || part.kind() == PartKind.AMPLIFIER || part.kind() == PartKind.HYDRAULIC_PUMPS || part.kind() == PartKind.TRUNK_LID ? "rear_notchback"
                        : group == PartKind.Group.EXPEDITION ? "rear_wagon" : null;
                case ROLLERS_LEFT, ROLLERS_RIGHT -> "rollers_tank";
                case FRONT_SUSPENSION, REAR_SUSPENSION -> slot.suspension() != null ? "suspension_arms" : null;
                default -> null;
            };
            under = with == null ? under : under.with(need, Fitted.tight(CustomParts.get(with)));
        }
        if (group == PartKind.Group.TURBO) { // (what's between a turbo and an engine goes from one to the other)
            under = Build.EMPTY.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_i4"))).with(PartSlot.BOOST, Engines.stock(CustomParts.get("turbocore_single"), Grade.STOCK))
                    .with(PartSlot.CHARGE_PIPES, Fitted.tight(CustomParts.get("chargepipe_aluminum"))).with(PartSlot.INTERCOOLER, Fitted.tight(CustomParts.get("intercooler_front")));
        }
        if (com.reiko.cars.blower.Blowers.DRIVE.contains(slot)) { // (a belt goes round both pulleys, and is as long as the engine and what's on it say)
            under = com.reiko.cars.blower.Blowers.driven(Build.EMPTY.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_v8")))
                    .with(PartSlot.BOOST, Engines.stock(CustomParts.get("blowercase_big"), Grade.STOCK)), "crankpulley_steel", 6.0, "blowerpulley_steel", 5.0, "blowerbelt_wide").without(slot);
        }
        if (slot == PartSlot.FUEL_LINES) { // (they go from a tank to a pump, and on to a carburetor)
            under = Build.EMPTY.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_i4"))).with(PartSlot.INTAKE, Engines.stock(CustomParts.get("carb_four"), Grade.STOCK))
                    .with(PartSlot.FUEL_PUMP, Fitted.tight(CustomParts.get("pump_electric"))).with(PartSlot.FUEL_TANK, Fitted.tight(CustomParts.get("fueltank_aluminum")));
        }
        if (group == PartKind.Group.NITROUS && !slot.isInside() || slot == PartSlot.NITROUS && part.isOwnBottle()) { // (the lines go from the bottles to every stage there is; and a stage bolts on under what's fed)
            under = Build.EMPTY.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_v8"))).with(PartSlot.INTAKE, Engines.stock(CustomParts.get("carb_four"), Grade.STOCK))
                    .with(PartSlot.NITROUS, Engines.stock(CustomParts.get("nosbottle_aluminum"), Grade.STOCK)).with(PartSlot.NITROUS_STAGE_1, Engines.stock(CustomParts.get("nosstage_plate"), Grade.STOCK))
                    .with(PartSlot.DASHBOARD, Fitted.tight(CustomParts.get("dash_basic"))).without(slot);
        }
        if (slot == PartSlot.COOLANT_HOSES || slot == PartSlot.OIL_COOLER) { // (from a radiator to the engine and back)
            under = Build.EMPTY.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_i4"))).with(PartSlot.RADIATOR, Engines.stock(CustomParts.get("radcore_aluminum"), Grade.STOCK));
        }
        if (slot == PartSlot.DOOR_HINGES) {
            for (PartSlot door : PartSlot.of(PartKind.DOOR)) { // (they're on the doors)
                under = frame.has(door) ? under.with(door, Fitted.tight(CustomParts.get("door_plain"))) : under;
            }
        }
        return new Showing(slot, Layout.of(frame, under));
    }

    /** The same for an off-road toy's: the first that has it, of a quad, a kart, a buggy and a snowmobile; and its wheels and tires on whichever they're made for. */
    private static Showing onToy(CustomPart part) {
        CarType type = part.id().endsWith("_beach") || part.is("arms_beam") || part.is("engine_flat_four") ? CarType.BEACH_BUGGY_FRAME : switch (Integer.numberOfTrailingZeros((int) part.stat("fits"))) {
            case 1 -> CarType.KART_FRAME;
            case 2 -> CarType.SANDRAIL_FRAME;
            case 3 -> CarType.SLED_FRAME;
            default -> part.is("engine_kart") || part.is("tire_quad_slick") ? CarType.KART_FRAME : part.is("engine_sled_twin") || part.id().startsWith("flyscreen_") ? CarType.SLED_FRAME
                    : part.id().contains("_utility") || part.id().startsWith("cargo_") ? CarType.UTILITY_QUAD_FRAME : CarType.QUAD_FRAME;
        };
        FrameKind frame = FrameKind.of(type);
        // (Of its wheels, a back one, if they aren't all alike.)
        List<PartSlot> goes = PartSlot.of(part.kind()).stream().filter(each -> frame.takes(each, part)).toList();
        PartSlot slot = part.kind() == PartKind.SUSPENSION ? goes.getFirst() : goes.getLast();
        Build under = Build.EMPTY;
        for (PartSlot need : frame.needs(slot)) {
            String with = switch (need) {
                case ENGINE -> type == CarType.KART_FRAME ? "engine_kart" : type == CarType.SLED_FRAME ? "engine_fan_twin" : frame.turned ? "engine_flat_four" : "engine_thumper";
                case STEERING_WHEEL -> frame.toy.isAstride() ? "bars_street" : "wheel_buggy";
                case REAR_BODY -> type == CarType.KART_FRAME ? "tail_kart_race" : type == CarType.SLED_FRAME ? "tail_sled_short" : frame.toy == FrameKind.Toy.BUGGY ? "tail_buggy_cage" : "tail_quad_sport";
                case ROLLERS_LEFT -> "skid_trail";
                default -> null;
            };
            under = with == null ? under : under.with(need, Fitted.tight(CustomParts.get(with)));
        }
        return new Showing(slot, Layout.of(frame, under));
    }

    /** On a middling tractor, a combine, or what's pulled behind one. */
    private static Showing farm(CustomPart part, PartSlot first) {
        for (TrailerType type : new TrailerType[] {TrailerType.THREE_POINT_BAR_FRAME, TrailerType.DRAWN_BAR_FRAME, TrailerType.FIELD_CHASSIS_FRAME}) {
            if (part.group() == PartKind.Group.IMPLEMENT && TrailerFrame.of(type).has(first) && TrailerFrame.of(type).goesOn(part)) {
                return new Showing(first, Layout.of(TrailerFrame.of(type), Build.EMPTY));
            }
        }
        for (CarType type : new CarType[] {CarType.UTILITY_TRACTOR_FRAME, CarType.ROW_CROP_FRAME, CarType.GARDEN_TRACTOR_FRAME, CarType.COMBINE_FRAME}) {
            FrameKind frame = FrameKind.of(type);
            PartSlot slot = PartSlot.of(part.kind()).stream().filter(each -> frame.takes(each, part)).findFirst().orElse(null);
            if (slot != null) {
                Build under = frame.needs(slot).contains(PartSlot.ENGINE) || slot == PartSlot.TRANSMISSION ? Build.EMPTY.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_diesel_i4"))) : Build.EMPTY;
                return new Showing(slot, Layout.of(frame, under));
            }
        }
        throw new IllegalStateException(part.id() + " goes on nothing");
    }

    /** What goes in a home, in the sort that has the most room for it. */
    private static Showing home(CustomPart part, PartSlot slot) {
        boolean bus = part.kind() == PartKind.NOOK;
        Build under = slot == PartSlot.REAR_BODY ? Build.EMPTY : Build.EMPTY.with(PartSlot.REAR_BODY, Fitted.tight(CustomParts.get(bus ? "rear_school" : "rear_panel")));
        return new Showing(slot, Layout.of(FrameKind.of(bus ? CarType.SCHOOL_BUS_FRAME : slot == PartSlot.REAR_BODY ? CarType.HAULER_FRAME : CarType.VAN_FRAME), under));
    }

    /** A trailer to see {@code part} on: a short one if it's any use there. */
    private static TrailerFrame trailerFor(CustomPart part) {
        TrailerFrame tandem = TrailerFrame.of(TrailerType.TANDEM_TRAILER_FRAME);
        return tandem.goesOn(part) ? tandem : TrailerFrame.of(TrailerType.GOOSENECK_TRAILER_FRAME);
    }
}
