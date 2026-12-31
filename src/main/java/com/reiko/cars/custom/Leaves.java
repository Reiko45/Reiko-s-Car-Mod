package com.reiko.cars.custom;

import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.Leaf.Opens;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * What opens on a car with these parts, and which of its faces go with it. Where things are hinged is worked out from where they
 * are on this car, so it's right whatever its size, however high it sits, and whatever's been done to it.
 *
 * <p>A part's faces are on its leaf if it's a door, or on one of its shape's leaf bones ({@link PartMesh#leaf}).
 */
final class Leaves {
    /** How a car's doors open: what its door hinges' {@code swing} says, or 0 with none on. */
    static final int SWING = 0;
    static final int SCISSOR = 1;
    static final int BUTTERFLY = 2;
    static final int GULLWING = 3;
    /** Hinged at the back: both doors of a car with two, and the back ones of one with four. */
    static final int COACH = 4;

    private final Layout layout;
    /** The leaf of a whole piece; and of the faces on its first and second leaf bones, for each side or fold of it. */
    private final Map<PartSlot, Leaf> doors = new EnumMap<>(PartSlot.class);
    /** The back half of each door that folds in two, and where it folds. */
    private final Map<PartSlot, Leaf> backs = new EnumMap<>(PartSlot.class);
    private final Map<PartSlot, Float> folds = new EnumMap<>(PartSlot.class);
    private final Map<Piece, Leaf> whole = new IdentityHashMap<>();
    private final Map<Piece, Leaf[]> first = new IdentityHashMap<>();
    private final Map<Piece, Leaf> second = new IdentityHashMap<>();
    /** What goes up with a tent, and then the ladder that comes down from it: both on its second leaf bone, one above the roof and the other below. */
    private final Map<Piece, Leaf> ladders = new IdentityHashMap<>();
    /** What a rack of cans swings out of the way on. */
    @Nullable
    Leaf rack;
    /** On a farm: for each piece, which leaf each of its faces is on. */
    private final Map<Piece, java.util.function.IntFunction<Leaf>> chosen = new IdentityHashMap<>();
    /** The windows of a door that go down into it, when what's over them is a top that folds. */
    private final Map<Piece, Leaf> windows = new IdentityHashMap<>();
    /** The trunk's lid, or its hatch; null if it hasn't one. */
    @Nullable
    private Leaf lid;
    /** The front edge of a lid that stands up when it's open, or a long way ahead of everything: what comes up out of the trunk comes up behind it. */
    private float stands = -Float.MAX_VALUE;
    @Nullable
    private Leaf engine;
    /** Where a folding top's folds are: its front edge, and how far it is from one to the next. */
    private float foldFrom;
    private float fold = 1.0F;

    Leaves(Layout layout) {
        this.layout = layout;
        if (layout.trailer != null && layout.trailer.type.isImplement()) {
            FarmLeaves.onImplement(layout, chosen::put);
        }
        if (layout.frame == null || layout.frame.bike) {
            return;
        }
        if (layout.frame.farm) {
            FarmLeaves.onCar(layout, chosen::put);
        }
        ServiceLeaves.onTruck(layout, chosen::put);
        for (PartSlot slot : PartSlot.DOORS) {
            if ((slot == PartSlot.DOOR_RL || slot == PartSlot.DOOR_RR) && layout.frame.rearType.isBusFrame()) {
                continue; // that's the bus's whole side
            }
            // (One on a car that's been cut through is in two pieces, and there may be some that doesn't move with it.)
            List<Piece> bits = layout.pieces.stream().filter(piece -> piece.slot == slot).toList();
            List<Piece> moving = bits.stream().filter(piece -> !piece.still).toList();
            Leaf door = moving.isEmpty() ? null : door(moving);
            if (door != null) {
                doors.put(slot, door);
            }
            Leaf fold = door == null || !isFolding(moving) ? null : fold(moving, door);
            if (fold != null) {
                backs.put(slot, fold);
            }
            for (Piece piece : bits) {
                Leaf on = piece.still ? null : door;
                if (on != null) {
                    whole.put(piece, on);
                }
                if (on != null && fold != null) {
                    first.put(piece, new Leaf[] {fold});
                }
                if (layout.folds()) {
                    Leaf window = window(piece, on);
                    if (window != null) {
                        windows.put(piece, window);
                    }
                }
            }
        }
        // (First: things are on it.)
        List<Piece> own = layout.pieces.stream().filter(piece -> piece.slot == PartSlot.TRUNK_LID && !piece.still).toList();
        if (!own.isEmpty()) {
            lid = lid(own);
            own.forEach(piece -> whole.put(piece, lid));
        }
        layout.pieces.stream().filter(piece -> own.isEmpty() && piece.slot == PartSlot.REAR_BODY && (piece.fitted == null || piece.fitted.part().stat("shop") <= 0.0F) && bounds(List.of(piece), 1, 2) != null).findFirst().ifPresent(this::trunk);
        top(layout.pieces.stream().filter(piece -> piece.slot == PartSlot.ROOF).toList());
        for (Piece piece : layout.pieces) {
            if (piece.slot == null || piece.fitted == null) {
                continue;
            }
            switch (piece.slot) {
                case MIRRORS -> { // on whichever front door is on its side, if they're both there
                    Leaf door = doors.get(layout.middle(piece)[0] < 0.0F ? PartSlot.DOOR_FL : PartSlot.DOOR_FR);
                    if (door != null) {
                        whole.put(piece, door);
                    }
                }
                case DOOR_HINGES -> {
                    boolean right = layout.middle(piece)[0] > 0.0F;
                    Leaf door = doors.get(piece.mesh.model.endsWith("f") ? right ? PartSlot.DOOR_FR : PartSlot.DOOR_FL : right ? PartSlot.DOOR_RR : PartSlot.DOOR_RL);
                    if (door != null && !piece.still) {
                        first.put(piece, new Leaf[] {door});
                    }
                }
                case HEADLIGHTS -> lights(piece);
                case SPOILER -> {
                    boolean up = layout.build.part(PartSlot.REAR_BODY) != null && layout.build.part(PartSlot.REAR_BODY).stat("opens") >= DOORS
                            || layout.build.has(PartSlot.REAR_BODY, "rear_wagon"); // on the roof, not on the lid
                    if (lid != null && !up) {
                        whole.put(piece, lid);
                    }
                    wing(piece, up ? null : lid);
                }
                case SPEAKERS -> {
                    if (!piece.mesh.model.equals("pod")) {
                        PartSlot door = layout.middle(piece)[0] < 0.0F ? PartSlot.DOOR_FL : PartSlot.DOOR_FR;
                        Leaf back = backs.get(door);
                        whole.put(piece, back != null && layout.middle(piece)[2] > folds.get(door) ? back : doors.get(door));
                    }
                }
                case CLIMATE -> { // (what hangs in a window goes with its door)
                    if (piece.fitted.part().stat("dry") > 0.0F) {
                        Leaf back = backs.get(PartSlot.DOOR_FR);
                        Leaf door = back != null && layout.middle(piece)[2] > folds.get(PartSlot.DOOR_FR) ? back : doors.get(PartSlot.DOOR_FR);
                        if (door != null) {
                            whole.put(piece, door);
                        }
                    }
                }
                case SUBWOOFER -> subwoofer(piece);
                case ENGINE, INTAKE, BOOST, IGNITION, ALTERNATOR, CHARGE_PIPES, BLOW_OFF, CRANK_PULLEY, BLOWER_PULLEY, BLOWER_BELT, HEADERS -> {
                    Leaf engine = engine();
                    if (engine != null) {
                        whole.put(piece, engine);
                    }
                    if (piece.slot == PartSlot.ENGINE) { // (what's on its leaf bones comes off, and that's all it does)
                        first.put(piece, new Leaf[] {new Leaf(Opens.PLUGS, engine, true, STILL)});
                        second.put(piece, new Leaf(Opens.BELT, engine, true, STILL));
                    }
                }
                case HOOD -> {
                    if (OpenState.opens(piece.fitted.part())) {
                        whole.put(piece, hood());
                    }
                }
                case STOP_ARM -> { // made flat against the side, hinged at its front
                    float[] hinge = layout.point(piece, 0.0F, 0.0F, 0.0F);
                    first.put(piece, new Leaf[] {new Leaf(Opens.STOP_ARM, null, false,
                            (open, pose) -> Leaf.turn(pose, hinge, -88.0F * Leaf.ease(open, 0.0F, 1.0F), 0.0F, 1.0F, 0.0F))});
                }
                case COUNTER -> hatch(piece);
                case AWNING -> awning(piece);
                case ROOF_EXTRA -> {
                    if (Tents.isTent(piece.fitted.part())) {
                        tent(piece);
                    }
                }
                case DRAWERS -> drawer(piece);
                case CAN_RACK -> rack(piece);
                case AMPLIFIER -> {
                    if (lid != null && piece.mesh.model.equals("under")) {
                        whole.put(piece, lid);
                    }
                }
                default -> {
                }
            }
        }
        for (Piece piece : layout.pieces) {
            if (piece.slot == PartSlot.ROOF && piece.fitted != null && piece.fitted.glazing() != null && piece.fitted.glazing().opens()) {
                tipping(piece);
            }
        }
    }

    /** How far a window in the roof tips up, in degrees. */
    private static final float TIPPED = 24.0F;

    /** The windows somebody's cut in a roof that open: each is hinged along its front edge. */
    private void tipping(Piece piece) {
        Map<Integer, float[][]> boxes = new java.util.HashMap<>();
        float[] at = new float[3];
        for (int face = 0; face < piece.mesh.faces; face++) {
            if (GlassMesh.tips(piece.mesh, face)) {
                float[][] box = boxes.computeIfAbsent(GlassMesh.window(piece.mesh, face), key -> new float[][] {{0.0F, 0.0F, Float.MAX_VALUE}});
                for (int i = 0; i < 4; i++) {
                    layout.corner(piece, face, i, at);
                    if (at[2] < box[0][2] - 0.01F) {
                        box[0] = at.clone();
                    }
                }
            }
        }
        if (boxes.isEmpty()) {
            return;
        }
        Map<Integer, Leaf> windows = new java.util.HashMap<>();
        boxes.forEach((which, box) -> windows.put(which, new Leaf(Opens.TOP, null, false,
                (open, pose) -> Leaf.turn(pose, box[0], -TIPPED * Leaf.ease(open, 0.0F, 1.0F), 1.0F, 0.0F, 0.0F))));
        // (What else opens on it goes on doing that.)
        Leaf[] others = first.get(piece);
        chosen.put(piece, face -> GlassMesh.tips(piece.mesh, face) ? windows.get(GlassMesh.window(piece.mesh, face))
                : others != null && piece.mesh.leaf(face) == 1 ? others.length == 1 ? others[0] : others[part(piece, face, others.length)] : null);
    }

    /** What {@code piece}'s face {@code face} is on, or null for the car itself. */
    @Nullable
    Leaf of(Piece piece, int face) {
        java.util.function.IntFunction<Leaf> on = chosen.get(piece);
        if (on != null) {
            return on.apply(face);
        }
        if (piece.mesh.isUpper(face)) {
            Leaf window = windows.get(piece);
            if (window != null) {
                return window;
            }
        }
        int leaf = piece.mesh.leaf(face);
        if (leaf == 1) {
            Leaf[] of = first.get(piece);
            if (of != null) {
                return of.length == 1 ? of[0] : of[part(piece, face, of.length)];
            }
        } else if (leaf == 2 && second.containsKey(piece)) {
            return ladders.containsKey(piece) && isBelow(piece, face) ? ladders.get(piece) : second.get(piece);
        }
        return whole.get(piece);
    }

    /** An engine with all that's bolted to it, which leans about its crankshaft; null if there isn't one, or it's electric and never does. */
    @Nullable
    Leaf engine() {
        if (engine == null) {
            Piece block = layout.pieces.stream().filter(piece -> piece.slot == PartSlot.ENGINE).findFirst().orElse(null);
            if (block == null || block.fitted == null || block.fitted.part().stat("fuel") == 2.0F) {
                return null;
            }
            float[] crank = layout.point(block, 0.0F, 2.0F, 0.0F);
            engine = new Leaf(Opens.ENGINE, null, false, (lean, pose) -> {
                pose.translate(0.0F, -0.12F * Math.abs(lean), 0.0F);
                Leaf.turn(pose, crank, -EngineRock.DEGREES * lean, 0.0F, 0.0F, 1.0F);
            });
        }
        return engine;
    }

    boolean opens(Piece piece) {
        return chosen.containsKey(piece) || whole.containsKey(piece) || first.containsKey(piece) || second.containsKey(piece);
    }

    /** Which of a piece's {@code many} leaves a face is on: headlights and a van's doors have one on each side, and a top one for every fold. */
    private int part(Piece piece, int face, int many) {
        float[] corners = piece.mesh.corners;
        int i = face * 12;
        if (piece.slot == PartSlot.HEADLIGHTS || piece.slot == PartSlot.REAR_BODY) {
            return corners[i] + corners[i + 6] < 0.0F ? 0 : 1;
        }
        float z = (corners[i + 2] + corners[i + 5] + corners[i + 8] + corners[i + 11]) / 4.0F;
        return Math.clamp((int) ((z - foldFrom) / fold), 0, many - 1);
    }

    // ---- doors ----

    /** How far each sort of door opens, in degrees. */
    private static final float SWINGS = 64.0F;
    private static final float LIFTS = 76.0F;
    /** And each half of one that folds. */
    private static final float DOUBLES = 81.0F;

    /** Whether a door folds in half, as a bus's do: not with hinges of some other sort on it, nor with a window that goes down into it. */
    private boolean isFolding(List<Piece> bits) {
        return bits.getFirst().fitted.part().stat("folding") > 0.0F && !layout.build.has(PartSlot.DOOR_HINGES) && !layout.folds() && bounds(bits, 1, 1) != null;
    }

    /** The back half of one that does: it folds up flat behind the front half. */
    private Leaf fold(List<Piece> bits, Leaf front) {
        float[][] box = bounds(bits, 1, 1);
        PartSlot slot = bits.getFirst().slot;
        float side = slot == PartSlot.DOOR_FL || slot == PartSlot.DOOR_RL ? -1.0F : 1.0F;
        // (On the inside, so that's how they come together.)
        float[] edge = {side * (Math.max(-box[0][0], box[1][0]) - 1.9F), 0.0F, box[0][2]};
        folds.put(slot, box[0][2]);
        return new Leaf(front.what, front, false, (open, pose) -> Leaf.turn(pose, edge, -side * 2.0F * DOUBLES * Leaf.ease(open, 0.0F, 1.0F), 0.0F, 1.0F, 0.0F));
    }

    private Leaf door(List<Piece> bits) {
        // Its edges: how far out it is at the bottom and at the top, and its front and back.
        Piece piece = bits.getFirst();
        float[][] box = {{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE}, {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE}};
        bits.forEach(bit -> spread(box, bit, face -> true));
        // (Its skin, not the frame of its window, which leans back.)
        float front = box[0][2];
        float back = box[1][2];
        float top = box[1][1];
        float out = Math.max(-box[0][0], box[1][0]);
        float eave = 0.0F;
        float[] at = new float[3];
        for (Piece bit : bits) {
            for (int corner = 0; corner < bit.mesh.faces * 4; corner++) {
                layout.corner(bit, corner / 4, corner % 4, at);
                if (at[1] > top - 0.6F) {
                    eave = Math.max(eave, Math.abs(at[0]));
                }
            }
        }
        float side = piece.slot == PartSlot.DOOR_FL || piece.slot == PartSlot.DOOR_RL ? -1.0F : 1.0F;
        float middle = (front + back) / 2.0F;
        float belt = layout.frame.belt + layout.rise(middle);
        CustomPart hinges = layout.build.part(PartSlot.DOOR_HINGES);
        // (Some doors have hinges of their own that say.)
        int swing = (int) (hinges == null ? piece.fitted.part() : hinges).stat("swing");
        boolean fore = piece.slot == PartSlot.DOOR_FL || piece.slot == PartSlot.DOOR_FR;
        Opens what = Opens.door(piece.slot);
        float[] foot = {side * (out - 1.0F), belt, front + 0.4F};
        return new Leaf(what, null, false, switch (swing) {
            // Up on end beside the windshield, leaning out a little.
            case SCISSOR -> (open, pose) -> {
                float t = Leaf.ease(open, 0.0F, 1.0F);
                pose.translate(side * 1.2F * Leaf.ease(open, 0.0F, 0.3F), 0.0F, 0.0F);
                Leaf.turn(pose, foot, side * 7.0F * t, 0.0F, 0.0F, -1.0F);
                Leaf.turn(pose, foot, -LIFTS * t, 1.0F, 0.0F, 0.0F);
            };
            // Out and up at once.
            case BUTTERFLY -> (open, pose) -> {
                float t = Leaf.ease(open, 0.0F, 1.0F);
                pose.translate(side * 1.0F * Leaf.ease(open, 0.0F, 0.3F), 0.0F, 0.0F);
                Leaf.turn(pose, foot, side * 46.0F * t, 0.0F, 1.0F, 0.0F);
                Leaf.turn(pose, foot, -56.0F * t, 1.0F, 0.0F, 0.0F);
            };
            // Up from the edge of the roof.
            case GULLWING -> {
                float[] rail = {side * (eave - 0.5F), top, middle};
                yield (open, pose) -> {
                    float t = Leaf.ease(open, 0.0F, 1.0F);
                    pose.translate(side * 0.7F * Leaf.ease(open, 0.0F, 0.2F), 0.3F * t, 0.0F);
                    Leaf.turn(pose, rail, side * 88.0F * t, 0.0F, 0.0F, 1.0F);
                };
            }
            default -> {
                boolean behind = swing == COACH && (hinges == null ? fore : !fore || !layout.frame.has(PartSlot.DOOR_RL));
                float[] edge = {side * (out - 0.5F), belt, behind ? back - 0.4F : front + 0.4F};
                float far = isFolding(bits) ? DOUBLES : SWINGS;
                yield (open, pose) -> Leaf.turn(pose, edge, (behind ? -side : side) * far * Leaf.ease(open, 0.0F, 1.0F), 0.0F, 1.0F, 0.0F);
            }
        });
    }

    /**
     * A door's window, going down into it. There's seldom as much door under the glass as there is glass, so it doesn't slide all the way
     * down in one piece, out through the bottom of the car: what would be inside the door isn't there. Its top edge comes down along the
     * slope it stands at, as far as the top of the door. (A front one also has a corner that's further down, inside the door for good.)
     * Null if there's no glass in it.
     */
    @Nullable
    private Leaf window(Piece piece, Leaf door) {
        float[] at = new float[3];
        float front = Float.MAX_VALUE;
        float back = -Float.MAX_VALUE;
        float high = -Float.MAX_VALUE;
        for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
            layout.corner(piece, corner / 4, corner % 4, at);
            front = Math.min(front, at[2]);
            back = Math.max(back, at[2]);
            high = piece.mesh.isUpper(corner / 4) ? Math.max(high, at[1]) : high;
        }
        float sill = layout.frame.belt + layout.rise((front + back) / 2.0F) - 1.0F;
        if (high <= sill) {
            return null;
        }
        // How far out it can come for each bit it comes down, with none of it any further out than the door is.
        float out = 0.0F;
        for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
            layout.corner(piece, corner / 4, corner % 4, at);
            if (at[1] < sill + 1.0F) {
                out = Math.max(out, Math.abs(at[0]));
            }
        }
        float slope = 1.0F;
        for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
            layout.corner(piece, corner / 4, corner % 4, at);
            if (piece.mesh.isUpper(corner / 4) && at[1] >= sill + 1.0F) {
                slope = Math.min(slope, (out - Math.abs(at[0])) / (at[1] - sill));
            }
        }
        float lean = (piece.slot == PartSlot.DOOR_FL || piece.slot == PartSlot.DOOR_RL ? -1.0F : 1.0F) * Math.max(slope, 0.0F);
        return new Leaf(Opens.TOP, door, WINDOWS, (open, pose) -> {
            float t = Leaf.ease(open, 0.0F, WINDOWS);
            // (x moves out by as much as the slope does, for as far as each bit of it's come down.)
            pose.translate(0.0F, sill, 0.0F).mul(new Matrix4f().m10(lean * t).m11(1.0F - t)).translate(0.0F, -sill, 0.0F);
        });
    }

    // ---- headlights ----

    /** The faces of {@code piece} on its leaf bone {@code leaf} that are there on this car: their smallest and largest x, y and z on it, or null if there are none. */
    @Nullable
    private float[][] bounds(Piece piece, int leaf) {
        return bounds(List.of(piece), leaf, leaf);
    }

    /** The same of all of {@code pieces}, on any of its leaf bones {@code from} to {@code to}. */
    @Nullable
    private float[][] bounds(List<Piece> pieces, int from, int to) {
        float[][] out = {{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE}, {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE}};
        for (Piece piece : pieces) {
            spread(out, piece, face -> piece.mesh.leaf(face) >= from && piece.mesh.leaf(face) <= to && !layout.hides(piece, face));
        }
        return out[0][0] == Float.MAX_VALUE ? null : out;
    }

    /** Makes {@code box} hold all of {@code piece}'s faces that are {@code wanted}. */
    private void spread(float[][] box, Piece piece, java.util.function.IntPredicate wanted) {
        float[] at = new float[3];
        for (int face = 0; face < piece.mesh.faces; face++) {
            if (wanted.test(face)) {
                for (int i = 0; i < 4; i++) {
                    layout.corner(piece, face, i, at);
                    for (int axis = 0; axis < 3; axis++) {
                        box[0][axis] = Math.min(box[0][axis], at[axis]);
                        box[1][axis] = Math.max(box[1][axis], at[axis]);
                    }
                }
            }
        }
    }

    /** The corner of {@code piece}'s first leaf that's furthest back. */
    private float[] furthestBack(Piece piece) {
        float[] at = new float[3];
        float[] best = {0.0F, 0.0F, -Float.MAX_VALUE};
        for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
            if (piece.mesh.leaf(corner / 4) == 1) {
                layout.corner(piece, corner / 4, corner % 4, at);
                if (at[2] > best[2]) {
                    best = new float[] {0.0F, at[1], at[2]};
                }
            }
        }
        return best;
    }

    /** How steep the lid of a pod is when it's up. (The same as {@code POP} in custom_moving.py.) */
    private static final float POP = 36.0F;

    /** (They're made as they are when they're up.) */
    private void lights(Piece piece) {
        float[][] box = bounds(piece, 1);
        if (box == null) {
            return;
        }
        boolean shutters = piece.fitted.part().stat("shutters") > 0.0F;
        // Pods tip back about the back edge of their lids, till those lie along the nose; shutters roll up over the lamps.
        float[] edge = furthestBack(piece);
        Leaf.Motion motion = shutters
                ? (open, pose) -> pose.translate(0.0F, box[1][1], 0.0F).scale(1.0F, 1.0F - 0.94F * Leaf.ease(open, 0.0F, 1.0F), 1.0F).translate(0.0F, -box[1][1], 0.0F)
                : (open, pose) -> Leaf.turn(pose, edge, -POP * (1.0F - Leaf.ease(open, 0.0F, 1.0F)), 1.0F, 0.0F, 0.0F);
        first.put(piece, new Leaf[] {new Leaf(Opens.LIGHT_L, null, false, motion), new Leaf(Opens.LIGHT_R, null, false, motion)});
    }

    // ---- tops ----

    /** The windows are down by this far through a top's going down, and it starts to fold only then. */
    private static final float WINDOWS = 0.2F;

    /** ({@code bits} is one piece, or on a car that's been cut through, the front and the back of it.) */
    private void top(List<Piece> bits) {
        float[][] box = bounds(bits, 1, 1);
        if (box == null) {
            return;
        }
        Piece piece = bits.getFirst();
        FrameKind frame = layout.frame;
        float slides = piece.fitted.part().stat("slides");
        if (slides > 0.0F) { // a sunroof: up at the back, and away over the roof
            float pane = box[1][2] - box[0][2];
            float back = Math.clamp(frame.bulkhead + 1.0F - box[1][2], 0.0F, pane * 0.86F); // (no further than there's roof for)
            float tilt = 3.0F + 7.0F * (1.0F - back / (pane * 0.86F));
            open(bits, new Leaf[] {new Leaf(Opens.TOP, null, false, (open, pose) -> {
                pose.translate(0.0F, 0.55F * Leaf.ease(open, 0.0F, 0.3F), back * Leaf.ease(open, 0.2F, 1.0F));
                Leaf.turn(pose, new float[] {0.0F, box[1][1], box[1][2]}, tilt * Leaf.ease(open, 0.0F, 0.3F), 1.0F, 0.0F, 0.0F);
            })});
            return;
        }
        float belt = frame.belt + layout.rise(frame.bulkhead);
        if (piece.fitted.part().stat("flips") > 0.0F) { // right over, to lie on its back behind
            float over = (box[1][1] + belt + 1.0F) / 2.0F; // (the same sum as roof_flip's in custom_moving.py)
            float[] arm = {0.0F, over, frame.bulkhead + 1.0F};
            open(bits, new Leaf[] {new Leaf(Opens.TOP, null, false, (open, pose) -> Leaf.turn(pose, arm, 180.0F * Leaf.ease(open, WINDOWS, 1.0F), 1.0F, 0.0F, 0.0F))});
            return;
        }
        // Canvas on bows: it goes up in folds, one behind another, and down behind the seats with its back crumpled under it.
        float[] made = folds(bits);
        int folds = (int) made[2];
        foldFrom = made[0];
        fold = made[1];
        float[] zero = layout.point(piece, 0.0F, 0.0F, 0.0F);
        float length = fold;
        float height = box[1][1];
        float rear = box[1][2];
        Leaf[] sections = new Leaf[folds];
        for (int i = 0; i < folds; i++) {
            int behind = folds - 1 - i; // how many there are between it and the back
            float from = zero[2] + foldFrom + length * i;
            float eave = height - 1.8F;
            sections[i] = new Leaf(Opens.TOP, null, false, (open, pose) -> {
                float t = Leaf.ease(open, WINDOWS, 0.72F);
                float angle = (float) Math.toRadians(87.0F * t);
                // Its back edge: how far it's come back, and up, with those behind it folded as they are.
                float along = length * (float) Math.cos(angle);
                float z = rear - along * behind;
                float y = eave + (behind % 2 == 0 ? 0.0F : length * (float) Math.sin(angle));
                float drop = Leaf.ease(open, 0.5F, 1.0F);
                y += (belt - length * 0.55F - eave) * drop;
                z += (frame.bulkhead + 0.4F - rear) * drop - behind * 0.35F * t;
                pose.translate(0.0F, y, z).rotateX(behind % 2 == 0 ? angle : -angle).translate(0.0F, -eave, -(from + length));
            });
        }
        open(bits, sections);
        float[][] window = bounds(bits, 2, 2);
        if (window != null) {
            float tall = window[1][1] - belt;
            float back = window[1][2];
            Leaf crumples = new Leaf(Opens.TOP, null, false, (open, pose) -> {
                float t = Leaf.ease(open, 0.5F, 1.0F);
                float squash = 1.0F - 0.88F * t;
                pose.translate(0.0F, belt, back).scale(1.0F, squash, 1.0F - 0.35F * t).translate(0.0F, -belt, -back);
            });
            bits.forEach(bit -> second.put(bit, crumples));
        }
    }

    private void open(List<Piece> bits, Leaf[] sections) {
        bits.forEach(bit -> first.put(bit, sections));
    }

    /**
     * How a canvas top folds: where the first one starts, how far it is from each to the next, and how many there are: as many as it takes
     * for each to be about 5.5 pixels long, and an even number (the same sum as {@code folds} in custom_moving.py). Null if it isn't one.
     */
    @Nullable
    static float[] folds(List<Piece> top) {
        CustomPart part = top.getFirst().fitted == null ? null : top.getFirst().fitted.part();
        if (part == null || part.stat("slides") > 0.0F || part.stat("flips") > 0.0F) {
            return null;
        }
        float from = Float.MAX_VALUE;
        float to = -Float.MAX_VALUE;
        for (Piece piece : top) {
            PartMesh mesh = piece.mesh;
            for (int face = 0; face < mesh.faces; face++) {
                if (mesh.leaf(face) == 1) {
                    for (int i = 0; i < 4; i++) {
                        from = Math.min(from, mesh.corners[face * 12 + i * 3 + 2]);
                        to = Math.max(to, mesh.corners[face * 12 + i * 3 + 2]);
                    }
                }
            }
        }
        if (from > to) {
            return null;
        }
        int folds = 2 * Math.max(1, Math.round((to - from) / 11.0F));
        return new float[] {from, (to - from) / folds, folds};
    }

    // ---- trunks ----

    /** How a trunk opens: what the rear body's {@code opens} says, or 0 if it doesn't. */
    private static final int LID = 1;
    private static final int HATCH = 2;
    private static final int DOORS = 3;

    /** The corner of {@code piece}'s leaf {@code leaf} that's furthest back (or if not, furthest to the front) of those as high as any, or as far forward. */
    private float[] edge(Piece piece, int leaf, boolean highest) {
        float[] at = new float[3];
        float[] best = {0.0F, -Float.MAX_VALUE, Float.MAX_VALUE};
        for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
            if (piece.mesh.leaf(corner / 4) == leaf && !layout.hides(piece, corner / 4)) {
                layout.corner(piece, corner / 4, corner % 4, at);
                if (highest ? at[1] > best[1] + 0.05F : at[2] < best[2] - 0.05F || at[2] < best[2] + 0.05F && at[1] > best[1]) {
                    best = new float[] {0.0F, at[1], at[2]};
                }
            }
        }
        return best;
    }

    /** A trunk lid somebody's made, which is hinged where the one before it was: along the front of it, as high as it is there. */
    private Leaf lid(List<Piece> bits) {
        float[] hinge = {0.0F, -Float.MAX_VALUE, Float.MAX_VALUE};
        float[] at = new float[3];
        for (Piece bit : bits) {
            for (int corner = 0; corner < bit.mesh.faces * 4; corner++) {
                layout.corner(bit, corner / 4, corner % 4, at);
                if (at[2] < hinge[2] - 0.05F || at[2] < hinge[2] + 0.05F && at[1] > hinge[1]) {
                    hinge = new float[] {0.0F, at[1], at[2]};
                }
            }
        }
        float[] about = hinge;
        stands = hinge[2];
        return new Leaf(Opens.TRUNK, null, false, (open, pose) -> Leaf.turn(pose, about, -80.0F * Leaf.ease(open, 0.0F, 0.6F), 1.0F, 0.0F, 0.0F));
    }

    private void trunk(Piece piece) {
        int opens = (int) piece.fitted.part().stat("opens");
        float[][] box = bounds(piece, 1);
        float[][] cover = bounds(piece, 2);
        if (opens == DOORS) {
            if (box != null) {
                Leaf[] two = new Leaf[2];
                for (int i = 0; i < 2; i++) {
                    float side = i * 2 - 1.0F;
                    float[] hinge = {side * box[1][0], 0.0F, box[1][2]};
                    two[i] = new Leaf(Opens.TRUNK, null, false, (open, pose) -> Leaf.turn(pose, hinge, side * 112.0F * Leaf.ease(open, 0.0F, 0.6F), 0.0F, 1.0F, 0.0F));
                }
                first.put(piece, two);
            }
            return;
        }
        if (opens == HATCH && layout.covered && box != null) { // up from its top edge, till it's a roof over what's in there
            float[] hinge = edge(piece, 1, true);
            float[] back = furthestBack(piece);
            double slope = Math.atan2(hinge[1] - back[1], back[2] - hinge[2]);
            float angle = (float) (Math.toDegrees(slope) + 5.0 + 22.0 * Math.cos(slope));
            lid = new Leaf(Opens.TRUNK, null, false, (open, pose) -> Leaf.turn(pose, hinge, -angle * Leaf.ease(open, 0.0F, 0.6F), 1.0F, 0.0F, 0.0F));
            first.put(piece, new Leaf[] {lid});
            if (cover != null) { // and what's under its glass rolls up out of the way
                float from = cover[0][2];
                second.put(piece, new Leaf(Opens.TRUNK, null, true, (open, pose) ->
                        pose.translate(0.0F, 0.0F, from).scale(1.0F, 1.0F, 1.0F - 0.97F * Leaf.ease(open, 0.0F, 0.4F)).translate(0.0F, 0.0F, -from)));
            }
            return;
        }
        if ((opens == LID || opens == HATCH) && (box != null || cover != null)) { // (with no roof over it, a hatch's deck is a lid like any other)
            float[] hinge = box == null ? edge(piece, 2, false) : edge(piece, 1, false);
            if (cover != null && cover[0][2] < hinge[2]) {
                hinge = edge(piece, 2, false);
            }
            float[] about = hinge;
            stands = hinge[2];
            lid = new Leaf(Opens.TRUNK, null, false, (open, pose) -> Leaf.turn(pose, about, -80.0F * Leaf.ease(open, 0.0F, 0.6F), 1.0F, 0.0F, 0.0F));
            if (box != null) {
                first.put(piece, new Leaf[] {lid});
            }
            if (cover != null) {
                second.put(piece, lid);
            }
        }
    }

    /**
     * A subwoofer rides up out of the trunk on a rack till it can be seen over the back, clear of the lid, and leans back a little; one that
     * lies flat stands up. Its cones go in and out with the bass.
     */
    private void subwoofer(Piece piece) {
        float[] foot = layout.point(piece, 0.0F, 0.0F, 0.0F);
        float up = Math.max(2.5F, layout.frame.deck + layout.rise(foot[2]) + 0.5F - foot[1]);
        com.reiko.cars.speaker.BoxDesign box = piece.fitted.part().design() instanceof com.reiko.cars.speaker.BoxDesign own ? own : null;
        boolean flat = piece.fitted.part().stat("flat") > 0.0F;
        float leaning = 14.0F;
        float[] out = flat ? new float[] {0.0F, 1.0F, 0.0F} : new float[] {0.0F, 0.0F, 1.0F};
        if (box != null) {
            // One of somebody's own may be as big as the trunk is: under a roof it comes up only as far as that, and leans back, or stands up, only if there's room for it to.
            float room = Trunk.headroom(layout.frame, layout.build, box);
            up = Math.min(up, Math.max(0.0F, room - 0.3F));
            flat = box.isUp() && box.deep() + up < box.tall() + room;
            leaning = box.isUp() ? 0.0F : Math.min(leaning, (float) Math.toDegrees(Math.asin(Math.clamp((room - up - 0.1F) / box.deep(), 0.0F, 1.0F))));
            out = com.reiko.cars.speaker.BoxShapes.face(box).out();
        }
        boolean rears = flat;
        float leans = leaning;
        float[] throwing = out;
        float raised = up;
        float deep = piece.mesh.max[2];
        float[] heel = {0.0F, foot[1], foot[2] + deep};
        // Its front, once it's up: on a flat one, that's its foot's.
        float front = flat ? heel[2] : foot[2];
        float want = flat ? Math.min(layout.frame.tail - piece.mesh.max[1] - 0.8F, heel[2]) : foot[2];
        float back = Math.max(want, stands + 2.6F) - front;
        Leaf rack = new Leaf(Opens.TRUNK, null, false, (open, pose) -> {
            float t = Leaf.ease(open, 0.4F, rears ? 0.75F : 1.0F);
            pose.translate(0.0F, raised * t, back * t);
            Leaf.turn(pose, heel, rears ? 84.0F * Leaf.ease(open, 0.6F, 1.0F) : -leans * Leaf.ease(open, 0.7F, 1.0F), 1.0F, 0.0F, 0.0F);
        });
        whole.put(piece, rack);
        second.put(piece, new Leaf(Opens.CONES, rack, false, (open, pose) -> pose.translate(throwing[0] * THROW * open, throwing[1] * THROW * open, throwing[2] * THROW * open)));
    }

    /** How far a subwoofer's cones come out, in pixels. */
    private static final float THROW = 0.55F;

    // ---- hoods, and what's under them ----

    private static final Leaf.Motion STILL = (open, pose) -> {
    };
    /** How far the whole nose of a big rig tips forward, in degrees. */
    static final float NOSE_DOWN = 44.0F;
    @Nullable
    private Leaf hood;
    /** Where that's hinged: how far out its edges are there, how high and how far back that is; and how far forward it goes. */
    @Nullable
    float[] hoodHinge;

    /** Up from its back edge, by the windshield; or on a big rig, from the front one. */
    private Leaf hood() {
        if (hood == null) {
            List<Piece> bits = layout.pieces.stream().filter(piece -> piece.slot == PartSlot.HOOD).toList();
            float[][] box = {{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE}, {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE}};
            bits.forEach(bit -> spread(box, bit, face -> !layout.hides(bit, face)));
            boolean tips = layout.frame.type.isHeavyFrame();
            float[] hinge = {box[1][0], box[0][1], tips ? box[0][2] : box[1][2], box[0][2]};
            float[] at = new float[3];
            for (Piece bit : bits) { // (as high as it is at that edge)
                for (int corner = 0; corner < bit.mesh.faces * 4 && !tips; corner++) {
                    layout.corner(bit, corner / 4, corner % 4, at);
                    if (at[2] > box[1][2] - 0.4F) {
                        hinge[1] = Math.max(hinge[1], at[1]);
                    }
                }
            }
            hoodHinge = hinge;
            hood = new Leaf(Opens.HOOD, null, false, (open, pose) -> Leaf.turn(pose, hinge, (tips ? -NOSE_DOWN : Leaf.HOOD_UP) * Leaf.ease(open, 0.0F, 1.0F), 1.0F, 0.0F, 0.0F));
        }
        return hood;
    }

    // ---- counters and awnings ----

    /** What shuts a counter's made shut: it swings up from its top edge till it's a roof over whoever's buying, or a shutter goes up into its box. */
    private void hatch(Piece piece) {
        float[][] box = bounds(piece, 1);
        if (box == null) {
            return;
        }
        float[] hinge = {box[0][0], box[1][1], 0.0F};
        first.put(piece, new Leaf[] {new Leaf(Opens.HATCH, null, false, piece.fitted.part().stat("shutter") > 0.0F
                ? (open, pose) -> pose.translate(0.0F, hinge[1], 0.0F).scale(1.0F, 1.0F - 0.95F * Leaf.ease(open, 0.0F, 1.0F), 1.0F).translate(0.0F, -hinge[1], 0.0F)
                : (open, pose) -> Leaf.turn(pose, hinge, LIFTS_TO * Leaf.ease(open, 0.0F, 1.0F), 0.0F, 0.0F, 1.0F))});
    }

    /** How far a counter's hatch swings, in degrees: not quite level, so the rain runs off. */
    private static final float LIFTS_TO = 82.0F;

    /** An awning's made all the way out: it rolls back to the wall. What stands under it, on the ground, comes out after it, and is put away before. */
    private void awning(Piece piece) {
        float[][] cloth = bounds(piece, 1);
        if (cloth == null) {
            return;
        }
        float wall = cloth[1][0];
        first.put(piece, new Leaf[] {new Leaf(Opens.AWNING, null, false, (open, pose) ->
                pose.translate(wall, 0.0F, 0.0F).scale(0.02F + 0.98F * Leaf.ease(open, 0.0F, 0.7F), 1.0F, 1.0F).translate(-wall, 0.0F, 0.0F))});
        float[][] camp = bounds(piece, 2);
        if (camp != null) {
            float z = (camp[0][2] + camp[1][2]) / 2.0F;
            float x = (camp[0][0] + camp[1][0]) / 2.0F;
            float up = layout.rise(z);
            second.put(piece, new Leaf(Opens.AWNING, null, false, (open, pose) -> {
                float t = Math.max(0.002F, Leaf.ease(open, 0.5F, 1.0F));
                pose.translate(x + (wall - x) * (1.0F - t), 0.0F, z).scale(t).translate(-x, -up, -z);
            }));
        }
    }

    // ---- tents, drawers, and racks of cans ----

    /** How steep the lid of one that opens like a clam is, in degrees, and how high it's hinged; and how far one that goes straight up does. (See custom_expedition.py.) */
    private static final float CLAM = 33.0F;
    private static final float CLAM_HINGE = 6.6F;
    private static final float LIFT = 11.8F;
    /** As good as nothing: what isn't out yet is this much of its size. */
    private static final float NOTHING = 0.002F;

    private static float grown(float t) {
        return NOTHING + (1.0F - NOTHING) * t;
    }

    /** Whether a face hangs below the roof a tent's on. */
    private static boolean isBelow(Piece piece, int face) {
        float[] corners = piece.mesh.corners;
        return Math.max(Math.max(corners[face * 12 + 1], corners[face * 12 + 4]), Math.max(corners[face * 12 + 7], corners[face * 12 + 10])) < 0.5F;
    }

    /** Tents are made pitched: what's canvas grows up out of where it stands, and what's stiff folds over, opens like a clam or goes straight up. */
    private void tent(Piece piece) {
        CustomPart part = piece.fitted.part();
        if (piece.mesh.part.endsWith(Tents.PACKED)) {
            whole.put(piece, new Leaf(Opens.TENT, null, 0.1F, STILL));
            return;
        }
        if (!piece.mesh.part.equals(part.id())) {
            return; // (the rack that holds it up)
        }
        float[] zero = layout.point(piece, 0.0F, 0.0F, 0.0F);
        float w = Tents.width(layout.frame);
        float up;
        Leaf.Motion canvas;
        if (Tents.spreads(part)) {
            float edge = zero[0] + w;
            float floor = zero[1] + 2.5F;
            float[] hinge = {edge, zero[1] + 4.0F, 0.0F};
            canvas = (open, pose) -> pose.translate(edge, floor, 0.0F).scale(grown(Leaf.ease(open, 0.12F, 0.6F)), grown(Leaf.ease(open, 0.2F, 0.85F)), 1.0F).translate(-edge, -floor, 0.0F);
            second.put(piece, new Leaf(Opens.TENT, null, false, (open, pose) -> Leaf.turn(pose, hinge, 180.0F * (1.0F - Leaf.ease(open, 0.06F, 0.6F)), 0.0F, 0.0F, 1.0F)));
        } else {
            boolean clam = part.stat("clam") > 0.0F;
            float floor = zero[1] + (clam ? CLAM_HINGE : part.is("roofext_tarp") ? 1.8F : 2.6F);
            float[] hinge = {0.0F, floor, zero[2]};
            canvas = (open, pose) -> {
                float t = Leaf.ease(open, 0.05F, 0.72F);
                float high = clam ? (float) (Math.tan(Math.toRadians(CLAM * t)) / Math.tan(Math.toRadians(CLAM))) : t;
                pose.translate(zero[0], floor, 0.0F).scale(grown(Leaf.ease(open, 0.04F, 0.12F)), grown(high), 1.0F).translate(-zero[0], -floor, 0.0F);
            };
            second.put(piece, new Leaf(Opens.TENT, null, false, (open, pose) -> {
                float t = Leaf.ease(open, 0.05F, 0.72F);
                if (clam) {
                    Leaf.turn(pose, hinge, CLAM * (1.0F - t), 1.0F, 0.0F, 0.0F);
                } else {
                    pose.translate(0.0F, LIFT * (t - 1.0F), 0.0F);
                }
            }));
        }
        first.put(piece, new Leaf[] {new Leaf(Opens.TENT, null, 0.05F, 2.0F, canvas)});
        // Down from the roof to the ground, however high that is on this car.
        float foot = 0.0F;
        float near = Float.MAX_VALUE;
        float far = -Float.MAX_VALUE;
        for (int face = 0; face < piece.mesh.faces; face++) {
            if (piece.mesh.leaf(face) == 2 && isBelow(piece, face)) {
                for (int i = 0; i < 4; i++) {
                    foot = Math.min(foot, piece.mesh.corners[face * 12 + i * 3 + 1]);
                    near = Math.min(near, piece.mesh.corners[face * 12 + i * 3 + 2]);
                    far = Math.max(far, piece.mesh.corners[face * 12 + i * 3 + 2]);
                }
            }
        }
        if (foot < 0.0F) {
            float reach = zero[1] / -foot;
            float x = zero[0] + (Tents.spreads(part) ? 3.0F * w : w);
            float z = zero[2] + (near + far) / 2.0F;
            ladders.put(piece, new Leaf(Opens.TENT, null, 0.701F, 2.0F, (open, pose) -> {
                float there = grown(Leaf.ease(open, 0.7F, 0.74F));
                pose.translate(x, zero[1], z).scale(there, reach * grown(Leaf.ease(open, 0.7F, 1.0F)), there).translate(-x, -zero[1], -z);
            }));
        }
    }

    /** Drawers are made drawn: in they go, with their lid down first, or the table at the end of them folded up. */
    private void drawer(Piece piece) {
        float[][] box = bounds(piece, 0);
        float[][] drawn = bounds(piece, 1);
        if (box == null || drawn == null) {
            return;
        }
        float out = drawn[0][2] - box[0][2]; // (its front end's level with the box's when it's in)
        Leaf slide = new Leaf(Opens.DRAWERS, null, false, (open, pose) -> pose.translate(0.0F, 0.0F, out * (Leaf.ease(open, 0.3F, 0.8F) - 1.0F)));
        first.put(piece, new Leaf[] {slide});
        float[][] lid = bounds(piece, 2);
        if (lid == null) {
            return;
        }
        if (lid[1][2] - lid[0][2] > lid[1][1] - lid[0][1]) { // a table
            float[] hinge = {0.0F, lid[0][1] + 0.1F, lid[0][2]};
            second.put(piece, new Leaf(Opens.DRAWERS, slide, false, (open, pose) -> Leaf.turn(pose, hinge, 90.0F * (Leaf.ease(open, 0.8F, 1.0F) - 1.0F), 1.0F, 0.0F, 0.0F)));
        } else { // (it shuts over what stands there, as deep as its rim is)
            float[] hinge = {0.0F, lid[0][1], lid[0][2]};
            float rim = lid[1][2] - lid[0][2] - 0.4F;
            second.put(piece, new Leaf(Opens.DRAWERS, slide, false, (open, pose) -> {
                float shut = 1.0F - Leaf.ease(open, 0.8F, 1.0F);
                pose.translate(0.0F, rim * shut, 0.0F);
                Leaf.turn(pose, hinge, 90.0F * shut, 1.0F, 0.0F, 0.0F);
            }));
        }
    }

    /** It hangs from its left end, and swings out when there's something to come out past it. */
    private void rack(Piece piece) {
        float[][] box = bounds(piece, 1);
        if (box != null) {
            float[] hinge = {box[0][0] + 0.7F, 0.0F, box[0][2] + 1.2F};
            rack = new Leaf(Opens.TRUNK, null, false, (open, pose) -> Leaf.turn(pose, hinge, -118.0F * Leaf.ease(open, 0.0F, 0.6F), 0.0F, 1.0F, 0.0F));
            first.put(piece, new Leaf[] {rack});
        }
    }

    // ---- wings ----

    /** How far an active wing rises, in pixels, and how far it leans into the wind up there. */
    private static final float RISES = 4.2F;

    private void wing(Piece piece, @Nullable Leaf on) {
        float[][] box = bounds(piece, 1);
        if (box == null) {
            return;
        }
        Leaf up = new Leaf(Opens.WING, on, false, (open, pose) -> {
            float t = Leaf.ease(open, 0.0F, 1.0F);
            pose.translate(0.0F, RISES * t, 0.6F * t);
        });
        first.put(piece, new Leaf[] {up});
        float[][] plane = bounds(piece, 2);
        if (plane != null) {
            float[] axle = {0.0F, (plane[0][1] + plane[1][1]) / 2.0F, (plane[0][2] + plane[1][2]) / 2.0F + 0.6F};
            second.put(piece, new Leaf(Opens.FLAP, up, false, (open, pose) -> Leaf.turn(pose, axle, -52.0F * Leaf.ease(open, 0.0F, 1.0F), 1.0F, 0.0F, 0.0F)));
        }
    }
}
