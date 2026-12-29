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
    private final Map<Piece, Leaf> whole = new IdentityHashMap<>();
    private final Map<Piece, Leaf[]> first = new IdentityHashMap<>();
    private final Map<Piece, Leaf> second = new IdentityHashMap<>();
    /** The windows of a door that go down into it, when what's over them is a top that folds. */
    private final Map<Piece, Leaf> windows = new IdentityHashMap<>();
    /** Where a folding top's folds are: its front edge, and how far it is from one to the next. */
    private float foldFrom;
    private float fold = 1.0F;

    Leaves(Layout layout) {
        this.layout = layout;
        if (layout.frame == null || layout.frame.bike) {
            return;
        }
        for (Piece piece : layout.pieces) {
            if (piece.slot != null && piece.slot.kind == PartKind.DOOR) {
                Leaf door = door(piece);
                doors.put(piece.slot, door);
                whole.put(piece, door);
                if (layout.folds()) {
                    Leaf window = window(piece, door);
                    if (window != null) {
                        windows.put(piece, window);
                    }
                }
            }
        }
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
                    if (door != null) {
                        first.put(piece, new Leaf[] {door});
                    }
                }
                case HEADLIGHTS -> lights(piece);
                case ROOF -> top(piece);
                case SPOILER -> wing(piece);
                default -> {
                }
            }
        }
    }

    /** What {@code piece}'s face {@code face} is on, or null for the car itself. */
    @Nullable
    Leaf of(Piece piece, int face) {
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
            return second.get(piece);
        }
        return whole.get(piece);
    }

    boolean opens(Piece piece) {
        return whole.containsKey(piece) || first.containsKey(piece);
    }

    /** Which of a piece's {@code many} leaves a face is on: headlights have one on each side, and a top one for every fold. */
    private int part(Piece piece, int face, int many) {
        float[] corners = piece.mesh.corners;
        int i = face * 12;
        if (piece.slot == PartSlot.HEADLIGHTS) {
            return corners[i] + corners[i + 6] < 0.0F ? 0 : 1;
        }
        float z = (corners[i + 2] + corners[i + 5] + corners[i + 8] + corners[i + 11]) / 4.0F;
        return Math.clamp((int) ((z - foldFrom) / fold), 0, many - 1);
    }

    // ---- doors ----

    /** How far each sort of door opens, in degrees. */
    private static final float SWINGS = 64.0F;
    private static final float LIFTS = 76.0F;

    private Leaf door(Piece piece) {
        // Its edges: how far out it is at the bottom and at the top, and its front and back.
        float[] at = new float[3];
        float front = Float.MAX_VALUE;
        float back = -Float.MAX_VALUE;
        float top = -Float.MAX_VALUE;
        float out = 0.0F;
        for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
            layout.corner(piece, corner / 4, corner % 4, at);
            top = Math.max(top, at[1]);
            out = Math.max(out, Math.abs(at[0]));
            // (Its skin, not the frame of its window, which leans back.)
            front = Math.min(front, at[2]);
            back = Math.max(back, at[2]);
        }
        float eave = 0.0F;
        for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
            layout.corner(piece, corner / 4, corner % 4, at);
            if (at[1] > top - 0.6F) {
                eave = Math.max(eave, Math.abs(at[0]));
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
                yield (open, pose) -> Leaf.turn(pose, edge, (behind ? -side : side) * SWINGS * Leaf.ease(open, 0.0F, 1.0F), 0.0F, 1.0F, 0.0F);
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

    /** The faces of {@code piece} on its leaf bone {@code leaf}: their smallest and largest x, y and z on the car, or null if there are none. */
    @Nullable
    private float[][] bounds(Piece piece, int leaf) {
        float[][] out = {{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE}, {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE}};
        float[] at = new float[3];
        boolean any = false;
        for (int face = 0; face < piece.mesh.faces; face++) {
            if (piece.mesh.leaf(face) == leaf) {
                any = true;
                for (int i = 0; i < 4; i++) {
                    layout.corner(piece, face, i, at);
                    for (int axis = 0; axis < 3; axis++) {
                        out[0][axis] = Math.min(out[0][axis], at[axis]);
                        out[1][axis] = Math.max(out[1][axis], at[axis]);
                    }
                }
            }
        }
        return any ? out : null;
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

    private void top(Piece piece) {
        float[][] box = bounds(piece, 1);
        if (box == null) {
            return;
        }
        FrameKind frame = layout.frame;
        float slides = piece.fitted.part().stat("slides");
        if (slides > 0.0F) { // a sunroof: up at the back, and away over the roof
            float pane = box[1][2] - box[0][2];
            float back = Math.clamp(frame.bulkhead + 1.0F - box[1][2], 0.0F, pane * 0.86F); // (no further than there's roof for)
            float tilt = 3.0F + 7.0F * (1.0F - back / (pane * 0.86F));
            first.put(piece, new Leaf[] {new Leaf(Opens.TOP, null, false, (open, pose) -> {
                pose.translate(0.0F, 0.55F * Leaf.ease(open, 0.0F, 0.3F), back * Leaf.ease(open, 0.2F, 1.0F));
                Leaf.turn(pose, new float[] {0.0F, box[1][1], box[1][2]}, tilt * Leaf.ease(open, 0.0F, 0.3F), 1.0F, 0.0F, 0.0F);
            })});
            return;
        }
        float belt = frame.belt + layout.rise(frame.bulkhead);
        if (piece.fitted.part().stat("flips") > 0.0F) { // right over, to lie on its back behind
            float over = (box[1][1] + belt + 1.0F) / 2.0F; // (the same sum as roof_flip's in custom_moving.py)
            float[] arm = {0.0F, over, frame.bulkhead + 1.0F};
            first.put(piece, new Leaf[] {new Leaf(Opens.TOP, null, false, (open, pose) -> Leaf.turn(pose, arm, 180.0F * Leaf.ease(open, WINDOWS, 1.0F), 1.0F, 0.0F, 0.0F))});
            return;
        }
        // Canvas on bows: it goes up in folds, one behind another, and down behind the seats with its back crumpled under it.
        int folds = folds(piece.mesh);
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
        first.put(piece, sections);
        float[][] window = bounds(piece, 2);
        if (window != null) {
            float tall = window[1][1] - belt;
            float back = window[1][2];
            second.put(piece, new Leaf(Opens.TOP, null, false, (open, pose) -> {
                float t = Leaf.ease(open, 0.5F, 1.0F);
                float squash = 1.0F - 0.88F * t;
                pose.translate(0.0F, belt, back).scale(1.0F, squash, 1.0F - 0.35F * t).translate(0.0F, -belt, -back);
            }));
        }
    }

    /** How many folds a top has: as many as it takes for each to be about 5.5 pixels long, and an even number. (The same sum as {@code folds} in custom_moving.py.) */
    private int folds(PartMesh mesh) {
        float from = Float.MAX_VALUE;
        float to = -Float.MAX_VALUE;
        for (int face = 0; face < mesh.faces; face++) {
            if (mesh.leaf(face) == 1) {
                for (int i = 0; i < 4; i++) {
                    from = Math.min(from, mesh.corners[face * 12 + i * 3 + 2]);
                    to = Math.max(to, mesh.corners[face * 12 + i * 3 + 2]);
                }
            }
        }
        int folds = 2 * Math.max(1, Math.round((to - from) / 11.0F));
        foldFrom = from;
        fold = (to - from) / folds;
        return folds;
    }

    // ---- wings ----

    /** How far an active wing rises, in pixels, and how far it leans into the wind up there. */
    private static final float RISES = 4.2F;

    private void wing(Piece piece) {
        float[][] box = bounds(piece, 1);
        if (box == null) {
            return;
        }
        Leaf up = new Leaf(Opens.WING, null, false, (open, pose) -> {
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
