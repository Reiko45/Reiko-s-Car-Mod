package com.reiko.cars.custom;

import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.Metalwork.Form;
import com.reiko.cars.custom.Metalwork.Half;
import com.reiko.cars.stripe.Stripes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;

/**
 * How a car that's been cut about goes together. Everything on it is a part made for one of two ordinary frames, the one its front
 * half came off and the one its back half did (often the same), and this bends each one to fit: the windows and all that's round
 * them get shorter, what crosses the cut ends there, the front doors are drawn in or out to meet a back half that's another width
 * or height, and what's between the halves is made by pulling the cut's edge out along the car. What isn't bodywork is only moved.
 *
 * <p>Parts are bent in the car's own pixels, about its middle, before its suspension lifts it.
 */
final class Bodywork {
    /** The parts that only have to be where the engine is. */
    private static final java.util.Set<PartSlot> ON_ENGINE = java.util.EnumSet.of(PartSlot.ENGINE, PartSlot.INTAKE, PartSlot.BOOST, PartSlot.IGNITION, PartSlot.ALTERNATOR,
            PartSlot.TRANSMISSION, PartSlot.CHARGE_PIPES, PartSlot.INTERCOOLER, PartSlot.BLOW_OFF, PartSlot.CRANK_PULLEY, PartSlot.BLOWER_PULLEY, PartSlot.BLOWER_BELT, PartSlot.HEADERS);
    /** How far behind the cowl a front door starts to change shape, and in how many steps it does. */
    private static final float BEND_FROM = 1.4F;
    private static final int STEPS = 6;
    /** How much of a body one more row of seats takes. */
    static final int ROW = 12;
    /** What a pixel more of a car weighs, in kilograms. */
    static final float HEAVY = 4.5F;
    private static final float NEAR = 1.0E-3F;

    final FrameKind front;
    final FrameKind rear;
    final Form form;
    final float nose;
    final float tail;
    /** How far each half's moved from where it was on its own frame, and where the front one ends and the back one starts now. */
    final float frontShift;
    final float rearShift;
    final float cutFront;
    final float cutRear;
    /** Whether the front half's end has to be bent to meet the back one's. */
    private final boolean differ;
    private final float[][] frontSection;
    private final float[][] rearSection;
    /** The parts already bent, by which they are and where. */
    private final Map<String, PartMesh> bent = new ConcurrentHashMap<>();

    Bodywork(FrameKind kind, FrameKind other, Form form) {
        this.form = form;
        this.front = kind;
        this.rear = other;
        float ahead = front.cut - front.nose;
        float behind = rear.tail - rear.cut;
        float length = (form.half() == Half.REAR ? 0.0F : ahead) + (form.half() == Half.FRONT ? 0.0F : behind) + (form.half() == Half.WHOLE ? form.stretch() : 0);
        float middle = form.half() != Half.WHOLE ? 0.0F : (front.nose + front.tail + rear.nose + rear.tail) / 4.0F;
        this.nose = middle - length / 2.0F;
        this.tail = middle + length / 2.0F;
        this.frontShift = form.half() == Half.REAR ? nose - front.cut : nose - front.nose;
        this.rearShift = form.half() == Half.FRONT ? tail - rear.cut : tail - rear.tail;
        this.cutFront = front.cut + frontShift;
        this.cutRear = rear.cut + rearShift;
        this.frontSection = chopped(front, form.chop());
        this.rearSection = chopped(rear, form.rearChop());
        this.differ = form.half() == Half.WHOLE && (front != rear && front.section != rear.section && !java.util.Arrays.deepEquals(front.section, rear.section)
                || form.chop() != form.rearChop());
    }

    // ---------------------------------------------------------------- heights

    /** Where the part of a window that gets shorter starts: above the trunk, too, so its lid's left alone. */
    private static float low(FrameKind kind) {
        return Math.max(kind.belt, kind.deck) + 1.6F;
    }

    /** And where it ends, under the rail along the top of the doors. */
    private static float high(FrameKind kind) {
        return kind.section[7][0] - 0.6F;
    }

    /** The most a frame's roof can come down, in pixels. */
    static int most(FrameKind kind) {
        return Math.clamp(Math.round((high(kind) - low(kind)) * 0.42F), 1, 5);
    }

    private static float chopped(FrameKind kind, int chop, float y) {
        if (chop == 0) {
            return y;
        }
        float low = low(kind);
        float high = high(kind);
        return y <= low ? y : y >= high ? y - chop : low + (y - low) * (high - low - chop) / (high - low);
    }

    private static float[][] chopped(FrameKind kind, int chop) {
        float[][] out = new float[kind.section.length][];
        for (int i = 0; i < out.length; i++) {
            out[i] = new float[] {chopped(kind, chop, kind.section[i][0]), kind.section[i][1]};
        }
        return out;
    }

    /** What the body's outline is where the halves meet. */
    float[][] section() {
        return form.half() == Half.FRONT ? frontSection : rearSection;
    }

    /** {@code to}'s column {@code column} at the height {@code y} is up {@code from}; carried straight on past the ends. */
    static float along(float[][] from, float[][] to, int column, float y) {
        int last = from.length - 1;
        if (y <= from[0][0]) {
            return to[0][column] + (column == 0 ? y - from[0][0] : 0.0F);
        }
        if (y >= from[last][0]) {
            return to[last][column] + (column == 0 ? y - from[last][0] : 0.0F);
        }
        int i = 1;
        while (y > from[i][0]) {
            i++;
        }
        float t = (y - from[i - 1][0]) / Math.max(NEAR, from[i][0] - from[i - 1][0]);
        return to[i - 1][column] + (to[i][column] - to[i - 1][column]) * t;
    }

    // ---------------------------------------------------------------- where a point of either half goes

    /** Where what was at {@code at} on one of the frames is now: {@code ahead} on the front half's, or on the back one's. */
    void bend(boolean ahead, float[] at) {
        FrameKind kind = ahead ? front : rear;
        at[1] = chopped(kind, ahead ? form.chop() : form.rearChop(), at[1]);
        if (ahead && differ) {
            float from = front.cowl + BEND_FROM;
            float t = Math.clamp((at[2] - from) / (front.cut - from), 0.0F, 1.0F);
            if (t > 0.0F) {
                t = t * t * (3.0F - 2.0F * t);
                float y = along(frontSection, rearSection, 0, at[1]);
                float wide = along(frontSection, rearSection, 1, at[1]) / Math.max(1.0F, along(frontSection, frontSection, 1, at[1]));
                at[0] *= 1.0F + (wide - 1.0F) * t;
                at[1] += (y - at[1]) * t;
            }
        }
        at[2] += ahead ? frontShift : rearShift;
    }

    /** Where what's at {@code at} now was on the frame its half came off. (Not quite, where a front door's been drawn in to meet another back half.) */
    private void unbend(boolean ahead, float[] at) {
        FrameKind kind = ahead ? front : rear;
        int chop = ahead ? form.chop() : form.rearChop();
        float low = low(kind);
        float high = high(kind);
        at[1] = chop == 0 || at[1] <= low ? at[1] : at[1] >= high - chop ? at[1] + chop : low + (at[1] - low) * (high - low) / (high - low - chop);
        at[2] -= ahead ? frontShift : rearShift;
    }

    /** What's been painted on {@code from}'s body, on {@code to}'s, which is what that's been cut or welded into; without what was on a half that's gone. */
    static Stripes moved(Stripes stripes, FrameKind from, FrameKind to) {
        Bodywork was = from.bodywork;
        Bodywork is = to.bodywork;
        return stripes.moved(at -> {
            float cut = was == null ? from.cut : was.form.half() == Half.FRONT ? Float.MAX_VALUE : was.form.half() == Half.REAR ? -Float.MAX_VALUE : (was.cutFront + was.cutRear) / 2.0F;
            boolean ahead = at[2] < cut;
            if (was != null) {
                was.unbend(ahead, at);
            }
            if (is != null) {
                if (is.form.half() == (ahead ? Half.REAR : Half.FRONT)) {
                    return null;
                }
                is.bend(ahead, at);
            }
            return at;
        });
    }

    /** Whether something at {@code z} on one of the frames is on the half that was kept. */
    boolean kept(boolean ahead, float z) {
        return ahead ? form.half() != Half.REAR && z < front.cut : form.half() != Half.FRONT && z > rear.cut;
    }

    // ---------------------------------------------------------------- what there's room for

    boolean has(PartSlot slot) {
        boolean ahead = form.half() != Half.REAR;
        boolean behind = form.halves(Half.REAR);
        if (slot.corner() >= 0) {
            return slot.corner() < 2 ? ahead && front.has(slot) : behind && rear.has(slot);
        }
        if (slot.kind == PartKind.DOOR) {
            return slot == PartSlot.DOOR_FL || slot == PartSlot.DOOR_FR ? front.has(slot) : behind && rear.has(slot);
        }
        if (slot == PartSlot.LIGHT_BAR) { // (over the windshield)
            return ahead && front.has(slot);
        }
        if (slot == PartSlot.FIRE_PUMP || slot == PartSlot.WATER_GUN || slot == PartSlot.RESCUE) {
            return behind && rear.has(slot);
        }
        if (slot.kind.group == PartKind.Group.ADDONS || slot == PartSlot.STOP_ARM) {
            return ahead && front.places(slot.id()).stream().anyMatch(place -> place.z() < front.cut)
                    || behind && rear.places(slot.id()).stream().anyMatch(place -> place.z() > rear.cut);
        }
        if (slot.kind == PartKind.ROLLERS || slot.kind == PartKind.TRACK) { // (they're as long as a whole car)
            return form.half() == Half.WHOLE && !com.reiko.cars.wild.Tracks.joined(front, 0.0F, rear, 0.0F).isEmpty();
        }
        if (slot.kind == PartKind.WATER_DRIVE || slot.kind == PartKind.JET || slot.kind == PartKind.SUBWOOFER || slot.kind == PartKind.AMPLIFIER
                || slot.kind == PartKind.HYDRAULIC_PUMPS || slot == PartSlot.SLEEPER || slot.kind == PartKind.SMOKE_MAKER || slot.kind == PartKind.BACKUP_CAMERA || slot == PartSlot.TRUNK_LID || slot.isHome()
                || slot == PartSlot.CAN_RACK || slot == PartSlot.DRAWERS || slot.isShop()) {
            return behind && rear.has(slot);
        }
        if (slot == PartSlot.CAB_LIGHTS || slot == PartSlot.ORNAMENT || slot == PartSlot.SNORKEL || slot.kind.group == PartKind.Group.ELECTRIC) {
            return ahead && front.has(slot);
        }
        return ahead && front.has(slot) || behind && rear.has(slot);
    }

    /** Whether the engine sits behind the back axle. */
    boolean hasEngineBehind() {
        return front.rearEngine;
    }

    /** Which frame's engine bay it uses, and how far what's in that has moved: the front half's, or if that kept its engine at the back, the back half's. */
    private boolean engineAhead() {
        return !front.rearEngine || !rear.rearEngine;
    }

    private float engineShift() {
        return !front.rearEngine ? frontShift : rear.rearEngine ? rearShift : rear.rearAxle + rearShift - front.rearAxle;
    }

    /** The same for its fuel tank, which is wherever the engine isn't. */
    private boolean tankAhead() {
        return front.rearEngine || rear.rearEngine;
    }

    private float tankShift() {
        return front.rearEngine ? frontShift : rear.rearEngine ? tail - front.tail : rearShift;
    }

    // ---------------------------------------------------------------- the frame's own lists of places

    /** Where the places called {@code name} are now, out of both frames' own. */
    List<Place> places(String name, List<Place> ahead, List<Place> behind) {
        if (form.half() == Half.WHOLE) {
            if (name.startsWith("rollers_")) {
                return behind;
            }
            if (name.equals("mufflers")) {
                return shifted(behind, rearShift);
            }
            if (name.equals("engine")) {
                return shifted(engineAhead() ? ahead : behind, engineShift());
            }
            if (name.equals("fuel_tank") || name.equals("generator")) {
                return shifted(tankAhead() ? ahead : behind, tankShift());
            }
            if (isPack(name)) {
                return shifted(ahead, frontShift);
            }
            if (name.equals("charge_port")) {
                return socket(ahead, behind);
            }
            if (name.equals("roof_extra") || name.equals("tent")) {
                List<Place> out = new ArrayList<>();
                for (Place place : ahead) {
                    float[] at = overhead(place.x(), place.y(), place.z());
                    out.add(new Place(place.model(), at[0], at[1], at[2], place.mirrored(), place.turned(), place.tilt()));
                }
                return out;
            }
        }
        List<Place> out = new ArrayList<>();
        for (boolean side : new boolean[] {true, false}) {
            for (Place place : side ? ahead : behind) {
                if (kept(side, place.z())) {
                    out.add(moved(side, place, place.z()));
                }
            }
        }
        return List.copyOf(out);
    }

    /** Where it's plugged in: the one place, on whichever end brought its own; or, if that's been cut off both, as far back as the front end goes. */
    private List<Place> socket(List<Place> ahead, List<Place> behind) {
        for (boolean side : new boolean[] {true, false}) {
            for (Place place : side ? ahead : behind) {
                if (kept(side, place.z())) {
                    return List.of(moved(side, place, place.z()));
                }
            }
        }
        return ahead.stream().map(place -> moved(true, place, front.cut - 2.0F)).toList();
    }

    private Place moved(boolean side, Place place, float z) {
        float[] at = {place.x(), place.y(), z};
        bend(side, at);
        return new Place(place.model(), at[0], at[1], at[2], place.mirrored(), place.turned(), place.tilt());
    }

    /** Whether that's the place of a battery pack, or of something in or on one: they're all under the front seats. */
    private static boolean isPack(String name) {
        return name.equals("battery_pack") || name.equals("hybrid_pack") || name.startsWith("modules_") || name.startsWith("pack_");
    }

    private static List<Place> shifted(List<Place> places, float by) {
        return places.stream().map(place -> new Place(place.model(), place.x(), place.y(), place.z() + by, place.mirrored(), place.turned(), place.tilt())).toList();
    }

    /** Where something on the roof goes: down with it, and in its middle, wherever that is now. */
    private float[] overhead(float x, float y, float z) {
        float[] at = {x, y, z};
        if (form.half() != Half.WHOLE) {
            bend(z < front.cut, at);
            return at;
        }
        // Halfway between as far behind the windshield as it was, and as far ahead of the back window.
        at[2] = (z + frontShift + rear.bulkhead + rearShift - (front.bulkhead - z)) / 2.0F;
        at[1] = at[2] < cutFront - 4.0F ? y - form.chop() : y - front.roof + rear.roof - form.rearChop();
        return at;
    }

    /** Each pillar that holds the roof up, halfway up its window: x on the car's right, y, z. */
    float[][] posts() {
        List<float[]> out = new ArrayList<>();
        for (boolean side : new boolean[] {true, false}) {
            for (float[] post : (side ? front : rear).posts) {
                if (kept(side, post[2])) {
                    float[] at = post.clone();
                    bend(side, at);
                    out.add(at);
                }
            }
        }
        return out.toArray(float[][]::new);
    }

    /** How high a seated player's eyes, the top of their head and their neck are over their hips, in pixels. */
    static final float EYES = 16.3F;
    private static final float HEAD = 20.3F;
    static final float NECK = 12.7F;

    /**
     * How someone fits under a roof that's low, or lower than it was: how far their seat's sunk into the floor, how far it's slid
     * forward, and for what that doesn't do, how many degrees it's laid back. (Their head stays level.)
     */
    private static float[] slouch(FrameKind kind, int chop, float[] hips) {
        float need = chop - (kind.roof - hips[1] - HEAD);
        if (need <= 0.0F) {
            return new float[3];
        }
        float sink = Math.clamp(hips[1] - kind.floor - 1.4F, 0.0F, need * 0.45F);
        double lean = Math.acos(1.0 - (need - sink) / NECK);
        // Far enough forward for the back of their head to miss the back window; but not over the wheel, or the row in front.
        float back = NECK * (float) Math.sin(lean);
        float over = hips[2] + back + 5.0F - kind.bulkhead;
        boolean behind = kind.upright.stream().anyMatch(seat -> seat[2] < hips[2] - 1.0F);
        float slide = Math.clamp(over, Math.min(2.5F, back * 0.6F), behind ? 3.0F : 6.0F);
        return new float[] {sink, slide, (float) Math.toDegrees(lean)};
    }

    /** Someone's hips on a frame that hasn't been cut, {@code at} if they'd sit up straight: x, y, z, and how far they're laid back, in degrees. */
    static float[] seated(FrameKind kind, float[] at) {
        float[] slouch = slouch(kind, 0, at);
        return new float[] {at[0], at[1] - slouch[0], at[2] - slouch[1], slouch[2]};
    }

    /** The seats of a frame that hasn't been cut, where everyone's hips are. */
    static List<Piece> seated(FrameKind kind, List<Piece> seats) {
        return seats.stream().map(piece -> placed(piece, seated(kind, new float[] {piece.at(0), piece.at(1), piece.at(2)}), kind.reclined)).toList();
    }

    /** Someone's hips on one of the frames, {@code at}, where they are now: x, y, z, and how far they're laid back, in degrees. */
    private float[] seat(boolean ahead, float[] at) {
        float[] slouch = slouch(ahead ? front : rear, ahead ? form.chop() : form.rearChop(), at);
        float[] out = {at[0], at[1], at[2], 0.0F};
        bend(ahead, out);
        out[1] -= slouch[0];
        out[2] -= slouch[1];
        out[3] = slouch[2];
        return out;
    }

    /** Everyone's hips, and how far they're laid back: the front half's row, a row for every foot or so between the halves, and the back half's. */
    List<float[]> seats() {
        List<float[]> out = new ArrayList<>();
        for (boolean side : new boolean[] {true, false}) {
            for (float[] seat : (side ? front : rear).upright) {
                if (kept(side, seat[2])) {
                    out.add(seat(side, seat));
                }
            }
            if (side && form.half() == Half.WHOLE) {
                List<float[]> row = List.copyOf(out);
                for (float back : rows()) {
                    for (float[] seat : row) {
                        out.add(new float[] {seat[0], seat[1], seat[2] + back, seat[3]});
                    }
                }
            }
        }
        return List.copyOf(out);
    }

    /** How far behind the front seats each row between the halves is. */
    private float[] rows() {
        float[] out = new float[form.stretch() / ROW];
        if (out.length == 0) {
            return out;
        }
        float first = last(front, true) + frontShift;
        float next = last(rear, false);
        // Spread out evenly up to the next row there is, or up to the back of the cabin.
        float step = next == Float.MAX_VALUE ? (float) form.stretch() / out.length : (next + rearShift - first) / (out.length + 1);
        for (int i = 0; i < out.length; i++) {
            out[i] = step * (i + 1);
        }
        return out;
    }

    /** The row nearest the cut, ahead of it or behind. */
    private static float last(FrameKind kind, boolean ahead) {
        float out = ahead ? -Float.MAX_VALUE : Float.MAX_VALUE;
        for (float[] seat : kind.upright) {
            if (seat[2] < kind.cut == ahead) {
                out = ahead ? Math.max(out, seat[2]) : Math.min(out, seat[2]);
            }
        }
        return out;
    }

    // ---------------------------------------------------------------- the parts

    /** Whether what's in {@code slot} (or the frame, for null) is bent with the car; anything else is only moved. */
    private static boolean bends(@Nullable PartSlot slot) {
        return slot == null || slot.kind.group == PartKind.Group.EXTERIOR && slot != PartSlot.ROOF_EXTRA && slot != PartSlot.MIRRORS && slot != PartSlot.SPOILER && slot != PartSlot.STOP_ARM
                || slot == PartSlot.ROLL_CAGE || slot == PartSlot.EXHAUST || slot == PartSlot.DRIVETRAIN || slot == PartSlot.UNDERGLOW
                || slot == PartSlot.HULL || slot.isHome() || slot == PartSlot.SNORKEL;
    }

    /** What there is of a part that would be {@code ahead} on the front half's frame, and {@code behind} on the back one's. */
    List<Piece> join(@Nullable PartSlot slot, @Nullable CustomPart part, List<Piece> ahead, List<Piece> behind) {
        List<Piece> out = new ArrayList<>();
        if (form.half() == Half.WHOLE) {
            if (ON_ENGINE.contains(slot) || slot == PartSlot.ASSIST_MOTOR && part.stat("across") <= 0.0F) {
                (engineAhead() ? ahead : behind).forEach(piece -> out.add(piece.moved(0.0F, 0.0F, engineShift())));
                return out;
            }
            if (slot == PartSlot.FUEL_TANK && part.isSaddle()) { // (they hang under a semi's own frame rails, wherever its engine is)
                behind.forEach(piece -> out.add(piece.moved(0.0F, 0.0F, rearShift)));
                return out;
            }
            if (slot != null && (slot.kind == PartKind.TANK || slot.kind == PartKind.PACK_MODULE || slot.kind == PartKind.PACK_MANAGER || slot.kind == PartKind.PACK_COOLER
                    || slot.kind == PartKind.HYBRID_PACK) && (part.isPack() || slot.kind != PartKind.TANK)) {
                ahead.forEach(piece -> out.add(piece.moved(0.0F, 0.0F, frontShift)));
                return out;
            }
            if (slot == PartSlot.FUEL_TANK || slot == PartSlot.GENERATOR) {
                (tankAhead() ? ahead : behind).forEach(piece -> out.add(piece.moved(0.0F, 0.0F, tankShift())));
                return out;
            }
            if (slot == PartSlot.CHARGE_PORT) { // (just the one, wherever that is)
                for (boolean side : new boolean[] {true, false}) {
                    for (Piece piece : side ? ahead : behind) {
                        if (kept(side, piece.at(2))) {
                            return List.of(at(piece, side, piece.at(2)));
                        }
                    }
                }
                return ahead.stream().map(piece -> at(piece, true, front.cut - 2.0F)).toList();
            }
            if (slot == PartSlot.MUFFLER) { // (its pipes come to it from the front, wherever that's got to)
                behind.forEach(piece -> out.add(piece.moved(0.0F, 0.0F, rearShift)));
                return out;
            }
            if (slot == PartSlot.ROOF_EXTRA && !ahead.isEmpty()) { // (with none of it ahead, it's over the room in the back, and goes where that does)
                for (Piece piece : ahead) {
                    float[] at = overhead(0.0F, front.roof, piece.at(2));
                    out.add(piece.moved(0.0F, at[1] - front.roof, at[2] - piece.at(2)));
                }
                return out;
            }
        } else if (ON_ENGINE.contains(slot)) { // (it all goes with the engine, even if some of it reaches past the cut)
            if ((form.half() == Half.FRONT) != front.rearEngine) {
                (form.half() == Half.FRONT ? ahead : behind).forEach(piece -> out.add(piece.moved(0.0F, 0.0F, form.half() == Half.FRONT ? frontShift : rearShift)));
            }
            return out;
        }
        boolean bends = bends(slot);
        if (slot == PartSlot.SEATS) {
            return seats(ahead, behind);
        }
        boolean door = slot != null && (slot.kind == PartKind.DOOR || slot == PartSlot.DOOR_HINGES);
        // What's let into a door for another row of seats is part of the car: only the door that was there opens.
        boolean apart = door && form.half() == Half.WHOLE && form.stretch() >= ROW;
        for (boolean side : new boolean[] {true, false}) {
            for (Piece piece : side ? ahead : behind) {
                if (slot == PartSlot.EXHAUST && form.half() == Half.WHOLE && piece.mesh.part.endsWith("_can")) { // (as a muffler is)
                    if (!side) {
                        out.add(piece.moved(0.0F, 0.0F, rearShift));
                    }
                    continue;
                }
                if (bends) {
                    boolean first = slot == PartSlot.DOOR_HINGES ? piece.mesh.model.endsWith("f") : slot == PartSlot.DOOR_FL || slot == PartSlot.DOOR_FR;
                    PartMesh mesh = bent(piece, side, apart ? Pull.NONE : Pull.WITH);
                    if (mesh.faces > 0) {
                        Piece made = piece.with(mesh);
                        out.add(apart && side != first ? made.still() : made);
                    }
                    if (apart && !side) {
                        PartMesh between = bent(piece, false, Pull.ONLY);
                        if (between.faces > 0) {
                            out.add(piece.with(between).still());
                        }
                    }
                    continue;
                }
                float[] at = piece.raw(piece.mesh.middle(0), piece.mesh.middle(1), piece.mesh.middle(2));
                if (kept(side, at[2])) {
                    // (What hangs from the mirror goes where that does, and all else by its foot.)
                    float foot = slot == PartSlot.CHARM ? piece.at(1) : at[1] - (piece.mesh.max[1] - piece.mesh.min[1]) / 2.0F;
                    float[] to = {at[0], foot, at[2]};
                    bend(side, to);
                    out.add(piece.moved(to[0] - at[0], to[1] - foot, to[2] - at[2]));
                }
            }
        }
        return slot == PartSlot.ROOF && !out.isEmpty() ? folded(out) : out;
    }

    /** {@code piece} where its own place is now, if that were at {@code z} on the end that's {@code ahead} or the other one. */
    private Piece at(Piece piece, boolean ahead, float z) {
        float[] to = {piece.at(0), piece.at(1), z};
        bend(ahead, to);
        return piece.moved(to[0] - piece.at(0), to[1] - piece.at(1), to[2] - piece.at(2));
    }

    /** Whether what's between the halves is made along with a part's own shape on the back one, or without it, or is all there is. */
    private enum Pull {
        WITH, NONE, ONLY
    }

    private PartMesh bent(Piece piece, boolean ahead, Pull pull) {
        return bent.computeIfAbsent(piece.mesh.key() + "@" + piece.where() + (ahead ? "<" : ">") + pull.ordinal(), key -> bend(piece, ahead, pull));
    }

    /** A canvas top that's another length folds in other places, and no face can be on both sides of a fold. */
    private List<Piece> folded(List<Piece> top) {
        float[] folds = Leaves.folds(top);
        if (folds == null || form.stretch() == 0 && front == rear) {
            return top;
        }
        List<Piece> out = new ArrayList<>();
        for (Piece piece : top) {
            out.add(piece.with(bent.computeIfAbsent(piece.mesh.key() + "/" + out.size(), key -> {
                PartMesh mesh = piece.mesh;
                PartMesh.Maker made = new PartMesh.Maker(mesh);
                for (int face = 0; face < mesh.faces; face++) {
                    List<Corner> rest = new ArrayList<>(4);
                    for (int i = 0; i < 4; i++) {
                        rest.add(new Corner(mesh.corners[face * 12 + i * 3], mesh.corners[face * 12 + i * 3 + 1], mesh.corners[face * 12 + i * 3 + 2], mesh.uvs[face * 8 + i * 2],
                                mesh.uvs[face * 8 + i * 2 + 1]));
                    }
                    for (int fold = 1; fold < folds[2] && mesh.leaf(face) == 1 && !rest.isEmpty(); fold++) {
                        put(made, piece, face, side(rest, 2, folds[0] + folds[1] * fold, true));
                        rest = side(rest, 2, folds[0] + folds[1] * fold, false);
                    }
                    put(made, piece, face, rest);
                }
                return made.make(null);
            })));
        }
        return out;
    }

    /** The seats, where everyone's hips are. */
    private List<Piece> seats(List<Piece> ahead, List<Piece> behind) {
        List<Piece> out = new ArrayList<>();
        for (boolean side : new boolean[] {true, false}) {
            for (Piece piece : side ? ahead : behind) {
                if (kept(side, piece.at(2))) {
                    float[] to = seat(side, new float[] {piece.at(0), piece.at(1), piece.at(2)});
                    out.add(placed(piece, to, bent));
                }
            }
            if (side && form.half() == Half.WHOLE) {
                List<Piece> row = List.copyOf(out);
                for (float back : rows()) {
                    row.forEach(piece -> out.add(piece.moved(0.0F, 0.0F, back)));
                }
            }
        }
        return out;
    }

    /** A seat with whoever's in it at {@code hips}, and its back as far over as theirs. What they sit on stays as it was. */
    private static Piece placed(Piece seat, float[] hips, Map<String, PartMesh> made) {
        return hips[3] == 0.0F ? seat.moved(hips[0] - seat.at(0), hips[1] - seat.at(1), hips[2] - seat.at(2)) : laidBack(seat, hips, made);
    }

    private static Piece laidBack(Piece seat, float[] hips, Map<String, PartMesh> meshes) {
        return seat.with(meshes.computeIfAbsent(seat.mesh.key() + "@" + seat.where() + "~" + hips[3], key -> {
            PartMesh mesh = seat.mesh;
            PartMesh.Maker made = new PartMesh.Maker(mesh);
            for (int face = 0; face < mesh.faces; face++) {
                for (int i = 0; i < 4; i++) {
                    int corner = seat.isMirrored() ? 3 - i : i;
                    float[] at = seat.raw(mesh.corners[face * 12 + corner * 3], mesh.corners[face * 12 + corner * 3 + 1], mesh.corners[face * 12 + corner * 3 + 2]);
                    float up = at[1] - seat.at(1);
                    float back = at[2] - seat.at(2);
                    double over = Math.toRadians(hips[3]) * Math.clamp((up - 0.8F) / 2.4F, 0.0F, 1.0F);
                    at[0] += hips[0] - seat.at(0);
                    at[1] = hips[1] + up * (float) Math.cos(over) - back * (float) Math.sin(over);
                    at[2] = hips[2] + up * (float) Math.sin(over) + back * (float) Math.cos(over);
                    made.corner(at, mesh.uvs[face * 8 + corner * 2], mesh.uvs[face * 8 + corner * 2 + 1]);
                }
                made.face(mesh, face, seat.normalX(face), seat.normalY(face), seat.normalZ(face));
            }
            return made.make(null);
        }));
    }

    // ---------------------------------------------------------------- bending one

    /** A corner on its way: where it is, and its place in the picture. */
    record Corner(float x, float y, float z, float u, float v) {
        float axis(int axis) {
            return axis == 1 ? y : z;
        }

        Corner towards(Corner to, float t) {
            return new Corner(x + (to.x - x) * t, y + (to.y - y) * t, z + (to.z - z) * t, u + (to.u - u) * t, v + (to.v - v) * t);
        }
    }

    /** {@code piece}'s shape on the car, as far as it's on the half that's {@code ahead} or the other one, bent to fit. */
    private PartMesh bend(Piece piece, boolean ahead, Pull pull) {
        PartMesh.Maker out = new PartMesh.Maker(piece.mesh);
        FrameKind kind = ahead ? front : rear;
        if (ahead ? form.half() == Half.REAR : form.half() == Half.FRONT) {
            return out.make(null);
        }
        int chop = ahead ? form.chop() : form.rearChop();
        // A frame with a cage of its own, on one that has nothing for it to join up to: that comes off.
        boolean trimmed = piece.slot == null && form.half() == Half.WHOLE && front.hasCage() != rear.hasCage() && kind.hasCage();
        List<float[]> cuts = new ArrayList<>(); // {axis, where}
        if (ahead && differ) {
            float from = front.cowl + BEND_FROM;
            for (int i = 0; i < STEPS; i++) {
                cuts.add(new float[] {2, from + (front.cut - from) * i / STEPS});
            }
        }
        if (chop > 0) {
            cuts.add(new float[] {1, low(kind)});
            cuts.add(new float[] {1, high(kind)});
        }
        for (int face = 0; face < piece.mesh.faces; face++) {
            List<Corner> whole = corners(piece, face);
            if (!ahead && form.half() == Half.WHOLE && form.stretch() > 0 && pull != Pull.NONE) {
                pull(out, piece, face, whole);
            }
            if (pull == Pull.ONLY) {
                continue;
            }
            List<List<Corner>> parts = new ArrayList<>();
            List<Corner> rest = side(whole, 2, kind.cut, ahead);
            if (rest.size() < 3) {
                continue;
            }
            if (trimmed) {
                rest = side(rest, 1, kind.belt + 0.6F, true);
                if (rest.size() < 3) {
                    continue;
                }
            }
            parts.add(rest);
            for (float[] cut : cuts) {
                List<List<Corner>> next = new ArrayList<>();
                for (List<Corner> part : parts) {
                    for (boolean under : new boolean[] {true, false}) {
                        List<Corner> bit = side(part, (int) cut[0], cut[1], under);
                        if (bit.size() >= 3) {
                            next.add(bit);
                        }
                    }
                }
                parts = next;
            }
            for (List<Corner> part : parts) {
                add(out, piece, face, part, ahead);
            }
        }
        if (!ahead && form.stretch() >= ROW && pull != Pull.NONE && piece.slot != null && piece.slot.kind == PartKind.DOOR) {
            pillars(out, piece);
        }
        float[] plate = piece.mesh.plate;
        if (plate != null) {
            float[] at = piece.raw(0.0F, plate[0], plate[1]);
            if (!kept(ahead, at[2])) {
                return out.make(null);
            }
            bend(ahead, at);
            plate = new float[] {at[1], at[2], plate[2], plate[3]};
        }
        return out.make(plate);
    }

    /** A track's frame, {@code beams}, made for the back half's own frame, spread out along this car's {@code loop}. */
    Piece reach(Piece beams, com.reiko.cars.wild.Tracks.Loop loop) {
        return reach(beams, loop, rear.tracks.get(loop.kind), front.frontAxle + frontShift - rear.frontAxle, rearShift, bent);
    }

    /** The same, along {@code loop} that was made out of {@code from}, by moving its front end {@code ahead} back and its back end {@code behind}. */
    static Piece reach(Piece beams, com.reiko.cars.wild.Tracks.Loop loop, com.reiko.cars.wild.Tracks.Loop from, float ahead, float behind, Map<String, PartMesh> bent) {
        float out = (loop.x - from.x) * (beams.track == 0 ? -1.0F : 1.0F);
        return beams.with(bent.computeIfAbsent(beams.mesh.key() + "@" + beams.where(), key -> {
            PartMesh mesh = beams.mesh;
            PartMesh.Maker made = new PartMesh.Maker(mesh);
            for (int face = 0; face < mesh.faces; face++) {
                for (int i = 0; i < 4; i++) {
                    int corner = beams.isMirrored() ? 3 - i : i;
                    float[] at = beams.raw(mesh.corners[face * 12 + corner * 3], mesh.corners[face * 12 + corner * 3 + 1], mesh.corners[face * 12 + corner * 3 + 2]);
                    at[0] += out;
                    at[2] = from.move(at[2], ahead, behind);
                    made.corner(at, mesh.uvs[face * 8 + corner * 2], mesh.uvs[face * 8 + corner * 2 + 1]);
                }
                made.face(mesh, face, beams.normalX(face), beams.normalY(face), beams.normalZ(face));
            }
            return made.make(null);
        }));
    }

    /** The corners of {@code piece}'s face {@code face}, where they are on the car it's for, the right way round. */
    static List<Corner> corners(Piece piece, int face) {
        List<Corner> whole = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) {
            int corner = piece.isMirrored() ? 3 - i : i;
            float[] at = piece.raw(piece.mesh.corners[face * 12 + corner * 3], piece.mesh.corners[face * 12 + corner * 3 + 1], piece.mesh.corners[face * 12 + corner * 3 + 2]);
            whole.add(new Corner(at[0], at[1], at[2], piece.mesh.uvs[face * 8 + corner * 2], piece.mesh.uvs[face * 8 + corner * 2 + 1]));
        }
        return whole;
    }

    /** What there is of {@code face} on one side of a flat cut across {@code axis}: {@code under} it, or over. */
    static List<Corner> side(List<Corner> face, int axis, float cut, boolean under) {
        boolean in = false;
        boolean over = false;
        for (Corner corner : face) {
            float by = under ? cut - corner.axis(axis) : corner.axis(axis) - cut;
            in |= by > NEAR;
            over |= by < -NEAR;
        }
        if (!over) {
            // (One that lies right in the cut is on neither side, or it'd be there twice.)
            return in ? face : List.of();
        }
        if (!in) {
            return List.of();
        }
        List<Corner> out = new ArrayList<>(face.size() + 1);
        for (int i = 0; i < face.size(); i++) {
            Corner from = face.get(i);
            Corner to = face.get((i + 1) % face.size());
            float a = under ? cut - from.axis(axis) : from.axis(axis) - cut;
            float b = under ? cut - to.axis(axis) : to.axis(axis) - cut;
            if (a >= 0.0F) {
                out.add(from);
            }
            if (a > 0.0F && b < 0.0F || a < 0.0F && b > 0.0F) {
                out.add(from.towards(to, a / (a - b)));
            }
        }
        return out;
    }

    private void add(PartMesh.Maker out, Piece piece, int face, List<Corner> part, boolean ahead) {
        float[][] at = new float[part.size()][];
        for (int i = 0; i < at.length; i++) {
            Corner corner = part.get(i);
            at[i] = new float[] {corner.x, corner.y, corner.z};
            bend(ahead, at[i]);
        }
        put(out, piece, face, part, at);
    }

    private static void put(PartMesh.Maker out, Piece piece, int face, List<Corner> part) {
        put(out, piece, face, part, part.stream().map(corner -> new float[] {corner.x, corner.y, corner.z}).toArray(float[][]::new));
    }

    /** One face, or as few four-cornered ones as it takes, with its corners {@code at} those places; a last corner that's left over is there twice. */
    static void put(PartMesh.Maker out, Piece piece, int face, List<Corner> part, float[][] at) {
        for (int i = 1; i + 1 < at.length; i += 2) {
            int last = Math.min(i + 2, at.length - 1);
            int[] corners = {0, i, i + 1, last};
            for (int corner : corners) {
                out.corner(at[corner], part.get(corner).u, part.get(corner).v);
            }
            out.face(piece.mesh, face, piece.normalX(face), piece.normalY(face), piece.normalZ(face));
        }
    }

    /** The line a flat cut across the car at {@code z} makes on a face: where it goes in, and where it comes out; or null if it misses. */
    @Nullable
    private static Corner[] edge(List<Corner> face, float z) {
        Corner[] out = new Corner[2];
        for (int i = 0; i < face.size(); i++) {
            Corner from = face.get(i);
            Corner to = face.get((i + 1) % face.size());
            float a = from.z - z;
            float b = to.z - z;
            if (a >= 0.0F != b >= 0.0F) {
                out[a >= 0.0F ? 0 : 1] = from.towards(to, a / (a - b));
            }
        }
        return out[0] == null || out[1] == null ? null : out;
    }

    /** What's between the halves: the cut edge of {@code face} on the back one, pulled out along the car to the front one. */
    private void pull(PartMesh.Maker out, Piece piece, int face, List<Corner> whole) {
        Corner[] edge = edge(whole, rear.cut);
        if (edge == null) {
            return;
        }
        // (Its picture's from a little further forward, clear of the window's own frame.)
        Corner[] seen = null;
        for (float ahead = 4.0F; seen == null; ahead -= 1.0F) {
            seen = ahead <= 0.0F ? edge : edge(whole, rear.cut - ahead);
        }
        float[] a = {edge[0].x, edge[0].y, rear.cut};
        float[] b = {edge[1].x, edge[1].y, rear.cut};
        bend(false, a);
        bend(false, b);
        if (Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) < 0.02F) {
            return;
        }
        // The way round that has it looking the way the face did.
        float turn = -(b[1] - a[1]) * piece.normalX(face) + (b[0] - a[0]) * piece.normalY(face);
        Corner one = seen[turn > 0.0F ? 0 : 1];
        Corner two = seen[turn > 0.0F ? 1 : 0];
        float[] first = turn > 0.0F ? a : b;
        float[] second = turn > 0.0F ? b : a;
        out.corner(new float[] {first[0], first[1], cutRear}, one.u, one.v);
        out.corner(new float[] {second[0], second[1], cutRear}, two.u, two.v);
        out.corner(new float[] {second[0], second[1], cutFront}, two.u, two.v);
        out.corner(new float[] {first[0], first[1], cutFront}, one.u, one.v);
        out.face(piece.mesh, face, piece.normalX(face), piece.normalY(face), 0.0F);
    }

    /** A long window needs something to hold it: a pillar between every two rows of seats, in the door's own paint. */
    private void pillars(PartMesh.Maker out, Piece piece) {
        int paint = -1;
        boolean window = false;
        for (int face = 0; face < piece.mesh.faces; face++) {
            if (piece.mesh.isUpper(face) && piece.mesh.bone(face) == PartMesh.BODY) {
                paint = face;
            } else if (piece.mesh.isUpper(face)) {
                window = true;
            }
        }
        if (paint < 0 || !window) {
            return;
        }
        float side = piece.raw(piece.mesh.middle(0), 0.0F, 0.0F)[0] < 0.0F ? -1.0F : 1.0F;
        float u = 0.0F;
        float v = 0.0F;
        for (int i = 0; i < 4; i++) {
            u += piece.mesh.uvs[paint * 8 + i * 2] / 4.0F;
            v += piece.mesh.uvs[paint * 8 + i * 2 + 1] / 4.0F;
        }
        int count = Math.round((float) form.stretch() / ROW);
        float[] foot = rearSection[6];
        float[] top = rearSection[7];
        for (int i = 0; i < count; i++) {
            float z = cutFront + 1.2F + (cutRear - cutFront - 1.2F) * i / count;
            for (float over : new float[] {0.16F, -0.5F}) {
                float[][] at = {{side * (foot[1] + over), foot[0] - 0.4F, z - 0.8F}, {side * (top[1] + over), top[0] + 0.1F, z - 0.8F},
                        {side * (top[1] + over), top[0] + 0.1F, z + 0.8F}, {side * (foot[1] + over), foot[0] - 0.4F, z + 0.8F}};
                boolean flip = side > 0.0F == over > 0.0F;
                for (int k = 0; k < 4; k++) {
                    out.corner(at[flip ? k : 3 - k], u, v);
                }
                out.face(piece.mesh, paint, over > 0.0F ? side : -side, 0.0F, 0.0F);
            }
        }
    }
}
