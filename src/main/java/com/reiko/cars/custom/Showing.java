package com.reiko.cars.custom;

import com.reiko.cars.car.CarType;
import com.reiko.cars.trailer.TrailerType;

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
                : part.stat("bed") > 50.0F ? CarType.CABOVER_FRAME : part.stat("truck") > 0.0F || part.stat("rotator") > 0.0F ? CarType.HAULER_FRAME // (what needs a lot of truck)
                : group == PartKind.Group.ADDONS || group == PartKind.Group.WILD || group == PartKind.Group.EMERGENCY ? CarType.PICKUP_FRAME
                : part.stat("bus") > 0.0F || part.kind() == PartKind.STOP_ARM ? CarType.SCHOOL_BUS_FRAME
                : part.stat("rig") > 0.0F ? CarType.LONG_NOSE_FRAME : CarType.MIDSIZE_FRAME);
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
                case REAR_BODY -> part.isBike() ? "tail_classic" : part.kind() == PartKind.SUBWOOFER || part.kind() == PartKind.AMPLIFIER || part.kind() == PartKind.HYDRAULIC_PUMPS ? "rear_notchback" : null;
                case ROLLERS_LEFT, ROLLERS_RIGHT -> "rollers_tank";
                default -> null;
            };
            under = with == null ? under : under.with(need, Fitted.tight(CustomParts.get(with)));
        }
        if (slot == PartSlot.DOOR_HINGES) {
            for (PartSlot door : PartSlot.of(PartKind.DOOR)) { // (they're on the doors)
                under = frame.has(door) ? under.with(door, Fitted.tight(CustomParts.get("door_plain"))) : under;
            }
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
