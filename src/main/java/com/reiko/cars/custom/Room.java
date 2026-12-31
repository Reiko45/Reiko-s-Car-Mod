package com.reiko.cars.custom;

import com.reiko.cars.bikeparts.Fit;
import com.reiko.cars.bikeparts.SaddleDesign;
import com.reiko.cars.custom.FrameKind.Place;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * The room there is in the back of a van, a bus or a box body, for what makes a home of it, or a shop: whether there is any, what fits in
 * it, and where in it people lie, sit and stand. (What they do there is in the home package.) It's the same room whatever's in it: each
 * part is made for one of a few of them, and has its own bit of wall.
 */
public final class Room {
    /** Everything that goes in one, or on its outside. */
    public static final List<PartSlot> SLOTS = Arrays.stream(PartSlot.values()).filter(PartSlot::isHome).toList();
    /** What stands on its floor; and what else does, in the back of a car, and wants the same bit of it. */
    private static final List<PartSlot> INSIDE = List.of(PartSlot.BED, PartSlot.KITCHEN, PartSlot.CUPBOARDS, PartSlot.NOOK);
    private static final List<PartSlot> FLOOR = List.of(PartSlot.SUBWOOFER, PartSlot.AMPLIFIER, PartSlot.PUMPS, PartSlot.RESCUE);
    /** How far behind the back of a row of seats the first thing in a room can be, in pixels. */
    private static final float CLEAR = 1.0F;

    private Room() {
    }

    /** What the places in the room that this rear body has are called after their slots: nothing, or for a box, which is a room of its own, "_box". Null if it hasn't any. */
    @Nullable
    static String ending(Build build) {
        CustomPart rear = build.part(PartSlot.REAR_BODY);
        return rear == null || rear.stat("room") <= 0.0F ? null : rear.stat("box") > 0.0F ? "_box" : "";
    }

    /** The places called {@code name} in the room this car has, or none. */
    static List<Place> places(FrameKind frame, Build build, String name) {
        String ending = ending(build);
        return ending == null || frame.bike ? List.of() : frame.places(name + ending);
    }

    /** Whether there's anything in it, so whoever rode in the back doesn't any more. */
    public static boolean isLivedIn(Build build) {
        return SLOTS.stream().anyMatch(build::has);
    }

    /** Whether it's a box, with a roof of its own. */
    static boolean isBox(Build build) {
        return build.has(PartSlot.REAR_BODY) && build.part(PartSlot.REAR_BODY).stat("box") > 0.0F;
    }

    /** How high the roof behind the seats is, before the suspension lifts it: the box's, if there is one. */
    static float roof(FrameKind frame, Build build) {
        List<Place> top = isBox(build) ? places(frame, build, "food_sign") : List.of();
        return top.isEmpty() ? frame.roof : top.getFirst().y();
    }

    /** Where {@code part} goes on the roof: over the room if it's a sign, or if there's a box there, in the way of anything else. Null if it's where it is on any other car. */
    @Nullable
    static List<Place> overhead(FrameKind frame, Build build, CustomPart part) {
        List<Place> top = part.stat("sign") > 0.0F || isBox(build) ? places(frame, build, "food_sign") : List.of();
        return top.isEmpty() ? null : top;
    }

    /** Why {@code part} can't go in it, or null if it can. */
    @Nullable
    static Component refusal(FrameKind frame, Build build, PartSlot slot, CustomPart part) {
        if (places(frame, build, slot.id()).isEmpty()) {
            return Component.translatable("custom.reikocars.no_room", part.displayName(), build.part(PartSlot.REAR_BODY).displayName());
        }
        if (!isBox(build) && !build.isCovered()) {
            return Component.translatable("custom.reikocars.no_roof");
        }
        PartSlot side = side(frame, slot);
        if (side != null && !build.has(side)) {
            return Component.translatable("custom.reikocars.needs_first", frame.slotName(side));
        }
        for (PartSlot other : FLOOR) {
            if (build.has(other) && shares(slot, other, build.part(other))) {
                return Component.translatable("custom.reikocars.in_the_way", frame.slotName(other));
            }
        }
        if (slot == PartSlot.BED) {
            if (part.stat("beds") > spots(frame, build)) {
                return Component.translatable("custom.reikocars.no_headroom", part.displayName());
            }
        }
        return null;
    }

    /** Whether what's in {@code home} would stand just where {@code part} does, in {@code slot}. */
    private static boolean shares(PartSlot home, PartSlot slot, CustomPart part) {
        return switch (slot) {
            case SUBWOOFER, AMPLIFIER -> home == PartSlot.BED;
            case PUMPS -> INSIDE.contains(home);
            default -> INSIDE.contains(home) && part.stat("aid") > 1.0F; // (a stretcher or a cell; there's always somewhere for a locker)
        };
    }

    /** What there is in it that {@code part} can't go in {@code slot} for, or null. */
    @Nullable
    static PartSlot inTheWay(Build build, PartSlot slot, CustomPart part) {
        return INSIDE.stream().filter(home -> build.has(home) && shares(home, slot, part)).findFirst().orElse(null);
    }

    /** The side of a bus that what's in {@code slot} is let into, or hung on; null if it isn't, or it's not a bus. */
    @Nullable
    private static PartSlot side(FrameKind frame, PartSlot slot) {
        if (!frame.rearType.isBusFrame()) {
            return null;
        }
        return slot == PartSlot.COUNTER || slot == PartSlot.MENU_BOARD ? PartSlot.DOOR_RR : slot == PartSlot.AWNING ? PartSlot.DOOR_RL : null;
    }

    /** What has to come out of it before what's in {@code slot} can come off, or null. */
    @Nullable
    static PartSlot restsOn(FrameKind frame, Build build, PartSlot slot) {
        for (PartSlot home : SLOTS) {
            if (build.has(home) && (slot == side(frame, home) || slot == PartSlot.ROOF && !isBox(build))) {
                return home;
            }
        }
        return null;
    }

    /** How many beds there's height for, one over another. */
    private static int spots(FrameKind frame, Build build) {
        return places(frame, build, "bed_spots").size();
    }

    /** How many can sleep in it. */
    static int beds(FrameKind frame, Build build) {
        return build.has(PartSlot.BED) ? Math.min((int) build.part(PartSlot.BED).stat("beds"), spots(frame, build)) : 0;
    }

    /**
     * Everyone's hips, and how far they're laid back, out of {@code all} of the frame's seats: those in the back go when it's lived in, and
     * whatever there is to sit on in there takes their place. One of those that faces the back has 1 for its fifth number.
     */
    static List<float[]> seats(FrameKind frame, Build build, List<float[]> all) {
        if (frame.type.isBike() && build.has(PartSlot.SEATS) && build.part(PartSlot.SEATS).design() instanceof SaddleDesign saddle) {
            BikeStance stance = BikeStance.of(frame);
            return all.stream().map(hips -> { // (a fat saddle's a high one)
                float[] up = hips.clone();
                up[1] += Fit.lift(saddle, stance, hips[2]);
                return up;
            }).toList();
        }
        if (!isLivedIn(build)) {
            return all;
        }
        float front = front(frame, build);
        List<float[]> out = new ArrayList<>(all.stream().filter(hips -> hips[2] < front - CLEAR).toList());
        if (build.has(PartSlot.NOOK) && build.part(PartSlot.NOOK).stat("sits") > 0.0F) {
            for (Place seat : places(frame, build, "nook_seats")) {
                out.add(new float[] {seat.x(), seat.y(), seat.z(), 0.0F, seat.model().equals("back") ? 1.0F : 0.0F});
            }
        }
        return out;
    }

    /** Where it starts, back from the car's middle. */
    static float front(FrameKind frame, Build build) {
        List<Place> front = places(frame, build, "home_front");
        return front.isEmpty() ? Float.MAX_VALUE : front.getFirst().z();
    }

    /** Whether a seat whose hips are {@code z} back has gone, for what's in the room. */
    static boolean isGone(FrameKind frame, Build build, float z) {
        return isLivedIn(build) && z >= front(frame, build) - CLEAR;
    }

    /** The points called {@code name} in the room {@code layout}'s car has: x, y, z of each, where the suspension has it. None if it hasn't one. */
    public static List<float[]> points(Layout layout, String name) {
        return layout.frame == null ? List.of()
                : places(layout.frame, layout.build, name).stream().map(at -> new float[] {at.x(), at.y() + layout.rise(at.z()), at.z()}).toList();
    }

    /** How wide and how high the menu board's writing can be, in pixels; null if there's no such place. */
    @Nullable
    public static float[] board(Layout layout) {
        List<Place> face = layout.frame == null ? List.of() : places(layout.frame, layout.build, "menu_face");
        if (face.isEmpty()) {
            return null;
        }
        String[] size = face.getFirst().model().split("x");
        return new float[] {Float.parseFloat(size[0]), Float.parseFloat(size[1])};
    }
}
