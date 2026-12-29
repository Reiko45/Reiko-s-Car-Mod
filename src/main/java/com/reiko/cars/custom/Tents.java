package com.reiko.cars.custom;

import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.custom.Layout.Piece;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Tents on a car's roof: where on it one goes, whether there's room for it there, and where people lie in it. (What becomes of them is in
 * the expedition package, and how they fold out is for {@link Leaves}.)
 *
 * <p>One sort folds out over the car's right side, on its own ladder, and only wants a roof. The rest lie along it, and are as long as
 * a person: those want a long roof, or a pickup's bed behind a short one, with a rack to hold them up over it.
 */
public final class Tents {
    /** How long the ones are that lie along the car, in pixels. (The same as LONG in tools/models/custom_expedition.py.) */
    static final float LONG = 30.0F;
    /** How far one of those can stick out behind the roof, with nothing under it. */
    private static final float OVERHANG = 13.0F;

    /** How far somebody lying down goes past the point they lie at, over their head and down to their feet, and how wide they are, in pixels. */
    public static final float HEAD = 6.2F;
    public static final float FEET = 24.3F;
    private static final float WIDE = 16.0F;
    /** How long they are in one that lies along the car, which is only just as long as they'd be. */
    private static final float SNUG = 0.9F;

    private Tents() {
    }

    public static boolean isTent(@Nullable CustomPart part) {
        return part != null && part.stat("tent") > 0.0F;
    }

    /** The tent on a car with these parts, or null. */
    @Nullable
    public static CustomPart on(Build build) {
        CustomPart part = build.part(PartSlot.ROOF_EXTRA);
        return isTent(part) ? part : null;
    }

    static boolean spreads(CustomPart tent) {
        return tent.stat("spreads") > 0.0F;
    }

    /** Whether there's nothing over the back of it, and it's flat enough to stand a rack on. */
    private static boolean isOpenBed(Build build) {
        return build.has(PartSlot.REAR_BODY, "rear_bed") || build.has(PartSlot.REAR_BODY, "rear_flatbed");
    }

    /** Whether the roof goes on over the back of it. */
    private static boolean isLongRoof(FrameKind frame, Build build) {
        return frame.rearType.isBusFrame() || build.has(PartSlot.REAR_BODY, "rear_wagon") || build.has(PartSlot.REAR_BODY, "rear_panel");
    }

    /** Where {@code tent}'s own zero goes; null if there isn't room for it. */
    @Nullable
    static Place spot(FrameKind frame, Build build, CustomPart tent) {
        List<Place> box = Room.isBox(build) ? Room.places(frame, build, "food_sign") : List.of();
        if (tent.stat("lengthwise") <= 0.0F) {
            List<Place> middle = box.isEmpty() ? frame.places("roof_extra") : box;
            return middle.isEmpty() ? null : middle.getFirst();
        }
        if (!box.isEmpty()) {
            Place top = box.getFirst();
            return at(top, top.z() - LONG / 2.0F);
        }
        if (frame.places("tent").isEmpty()) {
            return null;
        }
        Place head = frame.places("tent").getFirst();
        if (overBed(frame, build)) {
            float z = Math.min(frame.bulkhead - 8.0F, frame.tail + 3.0F - LONG);
            return z < head.z() - 1.0F ? null : at(head, z);
        }
        if (isLongRoof(frame, build)) {
            float spare = frame.tail - 2.0F - LONG - head.z();
            return spare < -6.6F ? null : at(head, head.z() + Math.clamp(spare / 2.0F, 0.0F, 14.0F));
        }
        float end = head.z() + LONG;
        return end > frame.bulkhead + OVERHANG || end > frame.tail + 5.0F ? null : head;
    }

    private static Place at(Place like, float z) {
        return new Place(like.model(), like.x(), like.y(), z, false, false);
    }

    /** Whether one that lies along the car is held up over its bed. */
    static boolean overBed(FrameKind frame, Build build) {
        return isOpenBed(build) && !frame.places("tent_posts").isEmpty();
    }

    /** Half as wide as a tent's floor is on {@code frame}, in pixels. */
    static float width(FrameKind frame) {
        List<Place> size = frame.places("tent_size");
        return size.isEmpty() ? 10.0F : size.getFirst().x();
    }

    /** Why {@code tent} can't go on the roof there is, or null if it can. */
    @Nullable
    static Component refusal(FrameKind frame, Build build, CustomPart tent) {
        if (build.part(PartSlot.ROOF).isConvertible()) {
            return Component.translatable("custom.reikocars.no_roof");
        }
        for (PartSlot other : new PartSlot[] {PartSlot.SLEEPER, PartSlot.JET}) { // (they stand where it would)
            if (build.has(other) && tent.stat("lengthwise") > 0.0F) {
                return Component.translatable("custom.reikocars.in_the_way", frame.slotName(other));
            }
        }
        if (build.has(PartSlot.GADGET_LIGHTS, "glight_beacon")) {
            return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.GADGET_LIGHTS));
        }
        if (spot(frame, build, tent) == null) {
            return Component.translatable("custom.reikocars.short_roof", tent.displayName());
        }
        if (tent.stat("lengthwise") > 0.0F && overBed(frame, build)) {
            if (build.has(PartSlot.ROOF, "roof_high")) { // (the rack's only as tall as an ordinary cab)
                return Component.translatable("custom.reikocars.in_the_way", frame.slotName(PartSlot.ROOF));
            }
            PartSlot tall = tallInBed(build);
            if (tall != null) {
                return Component.translatable("custom.reikocars.in_the_way", frame.slotName(tall));
            }
        }
        return null;
    }

    /** What stands in a truck's bed that's too tall to have a tent over it, or null. */
    @Nullable
    private static PartSlot tallInBed(Build build) {
        if (build.has(PartSlot.FIRE_PUMP)) {
            return PartSlot.FIRE_PUMP;
        }
        if (build.has(PartSlot.TOW_GEAR) && build.part(PartSlot.TOW_GEAR).stat("hoist") > 0.0F && build.part(PartSlot.TOW_GEAR).stat("under") <= 0.0F) {
            return PartSlot.TOW_GEAR;
        }
        return build.has(PartSlot.SPOILER) ? PartSlot.SPOILER : null;
    }

    /** What there is of {@code fitted} on the roof: the tent, how it looks packed, and the rack under it if it needs one. */
    static void pieces(List<Piece> out, FrameKind frame, Build build, Fitted fitted) {
        CustomPart tent = fitted.part();
        Place at = spot(frame, build, tent);
        if (at == null) { // (it only got there because something else has gone, or changed)
            at = frame.places("roof_extra").getFirst();
        }
        float up = build.has(PartSlot.ROOF, "roof_high") && !Room.isBox(build) ? 5.6F : 0.0F;
        out.add(Layout.piece(PartSlot.ROOF_EXTRA, fitted, tent.id(), at, Layout.Rides.BODY, 0, up, 0));
        if (tent.is("roofext_tent") || tent.is("roofext_family") || tent.is("roofext_tarp")) {
            out.add(Layout.piece(PartSlot.ROOF_EXTRA, fitted, tent.id() + PACKED, at, Layout.Rides.BODY, 0, up, 0));
        }
        if (tent.stat("lengthwise") > 0.0F && overBed(frame, build)) {
            out.add(Layout.piece(PartSlot.ROOF_EXTRA, fitted, "roofext_posts", frame.places("tent_posts").getFirst(), Layout.Rides.BODY, 0, 0, 0));
        }
    }

    /** What's after the name of the shape of one that's packed. */
    static final String PACKED = "_packed";

    /** The tent itself, out of a car's pieces, or null. */
    @Nullable
    private static Piece piece(Layout layout) {
        CustomPart tent = on(layout.build);
        return tent == null || layout.frame == null ? null : layout.pieces.stream()
                .filter(piece -> piece.slot == PartSlot.ROOF_EXTRA && piece.mesh.part.equals(tent.id())).findFirst().orElse(null);
    }

    /**
     * Where everyone lies in it: where their head is, x, y and z in the layout's pixels, and which way their feet point, along x (to the
     * right) or z (to the back); and how long they are to fit, as a share of how long people are. Empty if there's no tent.
     */
    public static List<float[]> beds(Layout layout) {
        Piece piece = piece(layout);
        if (piece == null) {
            return List.of();
        }
        CustomPart tent = piece.fitted.part();
        float w = width(layout.frame);
        List<float[]> out = new ArrayList<>();
        switch (tent.id()) {
            case "roofext_tent" -> { // (across the car: on the narrowest there isn't quite room to stretch out)
                float fit = Math.min(1.0F, (4.0F * w - 2.4F) / (HEAD + FEET));
                out.add(bed(layout, piece, 3.0F * w - 1.6F - FEET * fit, 4.3F, 0.1F, 1, 0, fit));
            }
            case "roofext_family" -> { // (two with their feet by the door, and one past their heads: on a narrow car they're a squeeze)
                float fit = Math.min(0.88F, (4.0F * w - 2.4F) / (WIDE + HEAD + FEET));
                float in = 0.8F - w;
                out.add(bed(layout, piece, in + (WIDE + HEAD) * fit, 4.3F, 7.6F, 1, 0, fit));
                out.add(bed(layout, piece, in + (WIDE + HEAD) * fit, 4.3F, 20.6F, 1, 0, fit));
                out.add(bed(layout, piece, in + WIDE / 2.0F * fit, 4.3F, 1.4F + HEAD * fit, 0, 1, fit));
            }
            case "roofext_wedge" -> { // (feet first, under the low end of the lid)
                out.add(bed(layout, piece, -w / 2.0F, 3.8F, LONG - 5.8F, 0, -1, SNUG));
                out.add(bed(layout, piece, w / 2.0F, 3.8F, LONG - 5.8F, 0, -1, SNUG));
            }
            case "roofext_tarp" -> out.add(bed(layout, piece, 0.0F, 4.3F, 7.2F, 0, 1, SNUG));
            default -> {
                out.add(bed(layout, piece, -w / 2.0F, 4.3F, 7.2F, 0, 1, SNUG));
                out.add(bed(layout, piece, w / 2.0F, 4.3F, 7.2F, 0, 1, SNUG));
            }
        }
        return out.subList(0, Math.min(out.size(), (int) tent.stat("tent")));
    }

    private static float[] bed(Layout layout, Piece piece, float x, float y, float z, float right, float back, float fit) {
        float[] at = layout.point(piece, x, y, z);
        return new float[] {at[0], at[1], at[2], right, back, fit};
    }

    /** On the ground at the foot of its ladder, or a step away from it: x, y, z, in the layout's pixels. Null if there's no tent. */
    @Nullable
    public static float[] foot(Layout layout) {
        Piece piece = piece(layout);
        if (piece == null) {
            return null;
        }
        CustomPart tent = piece.fitted.part();
        float w = width(layout.frame);
        float z = switch (tent.id()) {
            case "roofext_tent" -> 0.0F;
            case "roofext_family" -> 14.0F;
            case "roofext_tarp" -> 18.0F;
            case "roofext_wedge" -> LONG - 3.6F;
            default -> 21.9F;
        };
        float[] at = layout.point(piece, (spreads(tent) ? 3.0F * w : w) + 12.0F, 0.0F, z);
        at[1] = 0.0F;
        return at;
    }

    /** Corners and middles of the room a pitched one takes up, in the layout's pixels: if there's a block at any of them, it can't be pitched. */
    public static List<float[]> reaches(Layout layout) {
        Piece piece = piece(layout);
        if (piece == null) {
            return List.of();
        }
        CustomPart tent = piece.fitted.part();
        float w = width(layout.frame);
        float right = spreads(tent) ? 3.0F * w - 1.0F : w - 1.0F;
        float front = tent.is("roofext_tent") ? -7.0F : 1.0F;
        float back = tent.is("roofext_tent") ? 7.0F : LONG - 2.0F;
        List<float[]> out = new ArrayList<>();
        for (float t = 0.0F; t <= 1.0F; t += 0.25F) {
            for (float s = 0.0F; s <= 1.0F; s += 0.5F) {
                float x = 1.0F - w + (right + w - 1.0F) * t;
                float z = front + (back - front) * s;
                out.add(layout.point(piece, x, 3.0F, z));
                // (Not as high at its edges as it is in the middle, and one with a lid that's hinged in front is low there.)
                boolean low = spreads(tent) ? t < 0.3F || t > 0.8F : tent.stat("clam") > 0.0F ? s < 0.4F : tent.is("roofext_tarp") && (t < 0.2F || t > 0.8F);
                out.add(layout.point(piece, x, low ? 6.0F : 12.0F, z));
            }
        }
        return out;
    }
}
