package com.reiko.cars.custom;

import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.trailer.TrailerType;
import java.util.function.BiConsumer;
import java.util.function.IntFunction;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * What moves on a tractor, on a combine harvester, and on what they pull: the arms of a hitch, a loader, a mowing deck, a harvester's
 * header and the reel on it, an implement coming up out of the ground with its wings folding, a baler opening. The shapes' own numbers
 * are in tools/models/farm_*.py; {@link com.reiko.cars.farm} says how far along each is.
 */
public final class FarmLeaves {
    /** How far the arms of a hitch pick up what's on them, in pixels, and how far a tool on wheels comes up between those. */
    static final float CARRIED = 9.0F;
    static final float DRAWN = 7.5F;
    /** How far a loader's arms go up, in degrees; and how far other things in front do, in pixels. */
    private static final float ARMS = 52.0F;
    private static final float HEADER = 8.0F;
    private static final float BLADE = 6.0F;
    private static final float DECK = 2.6F;
    /** How far an unloading auger swings out, a wing folds, a round baler opens and a sprayer's arms go up. */
    private static final float SWINGS = 90.0F;
    private static final float FOLDS = 82.0F;
    private static final float GAPES = 64.0F;
    private static final float BOOMS = 84.0F;
    /** Where a combine's header hangs, and its reel's axle is: {@code HEAD_Z} and {@code REEL} in farm_front.py. */
    private static final float HEAD = -32.4F;
    private static final float[] REEL = {0.0F, 12.0F, HEAD - 9.0F};
    /** What an unloading auger turns about: {@code AUGER} in farm_cabs.py. */
    private static final float[] AUGER = {-10.4F, 41.0F, 13.6F};
    /** How high an implement's bar is, and where its wings are hinged to it. */
    private static final float BAR = 12.0F;
    private static final float HINGE = 40.2F;
    /** A round baler's chamber: how high its middle is, how far back, and how big round. */
    private static final float[] ROUND = {24.6F, 7.0F, 13.0F};

    private FarmLeaves() {
    }

    private static Leaf.Motion turns(float[] about, float degrees, float x, float y, float z) {
        return (open, pose) -> Leaf.turn(pose, about, degrees * Leaf.ease(open, 0.0F, 1.0F), x, y, z);
    }

    /** All the way round, as many times as it's said to: {@code way} is 1 or -1. */
    private static Leaf spins(Opens what, @Nullable Leaf on, float[] about, float way, float x, float y, float z) {
        return new Leaf(what, on, false, (turned, pose) -> Leaf.turn(pose, about, way * 360.0F * turned, x, y, z));
    }

    private static boolean onLeft(Piece piece, int face) {
        float[] corners = piece.mesh.corners;
        return corners[face * 12] + corners[face * 12 + 6] < 0.0F;
    }

    private static boolean isTip(Piece piece, int face) {
        return piece.mesh.leaf(face) == 2;
    }

    // ---- a tractor, or a combine ----

    /** Gives each piece in {@code layout} that moves what says which leaf each of its faces is on. */
    static void onCar(Layout layout, BiConsumer<Piece, IntFunction<Leaf>> out) {
        FrameKind frame = layout.frame;
        float k = frame.farmScale();
        for (Piece piece : layout.pieces) {
            if (piece.slot == null || !layout.movesAsLeaf(piece)) {
                continue;
            }
            CustomPart part = piece.fitted.part();
            Leaf moves = switch (piece.slot) {
                case EXHAUST -> cap(layout, piece);
                case TOW_GEAR -> new Leaf(Opens.HITCH, null, false, turns(new float[] {0.0F, frame.rearWheel - 3.4F * k, frame.rearAxle + 2.6F * k}, -26.0F, 1.0F, 0.0F, 0.0F));
                case BELLY -> new Leaf(Opens.DECK, null, false, (up, pose) -> pose.translate(0.0F, DECK * k * Leaf.ease(up, 0.0F, 1.0F), 0.0F));
                case AUGER -> new Leaf(Opens.AUGER, null, false, turns(AUGER, -SWINGS, 0.0F, 1.0F, 0.0F));
                case PLOW -> new Leaf(Opens.FRONT_TOOL, null, false, part.stat("ahead") == 3.0F
                        ? turns(new float[] {0.0F, frame.belt - k, frame.cowl - k}, ARMS, 1.0F, 0.0F, 0.0F)
                        : part.stat("header") > 0.0F ? (up, pose) -> {
                            float t = Leaf.ease(up, 0.0F, 1.0F);
                            pose.translate(0.0F, HEADER * t, 0.0F);
                            Leaf.turn(pose, new float[] {0.0F, 8.0F, HEAD}, 5.0F * t, 1.0F, 0.0F, 0.0F);
                        } : (up, pose) -> {
                            float t = Leaf.ease(up, 0.0F, 1.0F);
                            pose.translate(0.0F, BLADE * k * t, 0.0F);
                            Leaf.turn(pose, new float[] {0.0F, 4.0F, frame.nose}, 5.0F * t, 1.0F, 0.0F, 0.0F);
                        });
                default -> null;
            };
            if (moves == null) {
                continue;
            }
            float[] reel = part.stat("header") == 3.0F ? new float[] {0.0F, REEL[1] - 3.0F, REEL[2] + 1.0F} : REEL;
            Leaf tips = piece.slot == PartSlot.PLOW && part.stat("ahead") == 3.0F ? bucket(frame, moves) : piece.slot == PartSlot.PLOW ? spins(Opens.REEL, moves, reel, -1.0F, 1.0F, 0.0F, 0.0F) : moves;
            out.accept(piece, face -> isTip(piece, face) ? tips : piece.mesh.moves(face) ? moves : null);
        }
    }

    /** A loader's bucket, on the ends of its arms: kept level as they go up, and turned right over to tip it. */
    private static Leaf bucket(FrameKind frame, Leaf arms) {
        return new Leaf(Opens.REEL, arms, false, (tipped, pose) -> Leaf.turn(pose, bucketEnd(frame), -ARMS * tipped, 1.0F, 0.0F, 0.0F));
    }

    /** Where a loader's arms hold its bucket, with it down: {@code loader} in farm_front.py. */
    private static float[] bucketEnd(FrameKind frame) {
        return new float[] {0.0F, 4.4F * frame.farmScale(), frame.farmEnd() - 1.6F};
    }

    /** Where a loader's bucket is now, from where it is with it down, in the layout's pixels; or null if there's no loader. */
    @Nullable
    public static Matrix4f bucket(CustomCar car, float partialTick) {
        if (!car.gear().hasLoader()) {
            return null;
        }
        FrameKind frame = car.frame();
        float k = frame.farmScale();
        Leaf arms = new Leaf(Opens.FRONT_TOOL, null, false, turns(new float[] {0.0F, frame.belt - k, frame.cowl - k}, ARMS, 1.0F, 0.0F, 0.0F));
        return bucket(frame, arms).pose(what -> car.gear().of(what, partialTick));
    }

    /** The flap on top of a stack, that the exhaust holds open: it's hinged at its back. */
    @Nullable
    private static Leaf cap(Layout layout, Piece piece) {
        float[] at = new float[3];
        float[] hinge = {0.0F, 0.0F, -Float.MAX_VALUE};
        for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
            if (piece.mesh.moves(corner / 4)) {
                layout.corner(piece, corner / 4, corner % 4, at);
                if (at[2] > hinge[2]) {
                    hinge = at.clone();
                }
            }
        }
        float[] on = {hinge[0], hinge[1], hinge[2] - 0.8F};
        return hinge[2] == -Float.MAX_VALUE ? null : new Leaf(Opens.RAIN_CAP, null, false, (open, pose) -> Leaf.turn(pose, on, 62.0F * open, 1.0F, 0.0F, 0.0F));
    }

    // ---- what they pull and carry ----

    static void onImplement(Layout layout, BiConsumer<Piece, IntFunction<Leaf>> out) {
        TrailerFrame frame = layout.trailer;
        float[] hitch = {0.0F, TrailerType.DRAWBAR_HEIGHT, frame.coupler};
        Leaf all = switch (frame.type) {
            case THREE_POINT_BAR_FRAME -> new Leaf(Opens.IMPLEMENT, null, false, (up, pose) -> {
                float t = Leaf.ease(up, 0.0F, 1.0F);
                pose.translate(0.0F, CARRIED * t, 0.0F);
                Leaf.turn(pose, hitch, 3.0F * t, 1.0F, 0.0F, 0.0F);
            });
            case DRAWN_BAR_FRAME -> new Leaf(Opens.IMPLEMENT, null, false,
                    turns(hitch, (float) -Math.toDegrees(Math.atan(DRAWN / (frame.axles[0] - frame.coupler))), 1.0F, 0.0F, 0.0F));
            default -> null; // (a chassis rides as high as it does)
        };
        Leaf[] wings = {wing(all, -1.0F), wing(all, 1.0F)};
        for (Piece piece : layout.pieces) {
            if (piece.wheel >= 0 || piece.slot == PartSlot.JACK || piece.slot == PartSlot.AXLE_1) {
                continue;
            }
            CustomPart part = piece.fitted == null ? null : piece.fitted.part();
            if (piece.slot == PartSlot.WINGS) {
                out.accept(piece, face -> onLeft(piece, face) ? wings[0] : wings[1]);
            } else if (piece.slot == PartSlot.TOOL) {
                boolean out2 = piece.mesh.model.equals("wing");
                IntFunction<Leaf> on = tool(frame, piece, part, out2 ? piece.isMirrored() ? wings[0] : wings[1] : all, out2);
                out.accept(piece, on);
            } else if (piece.slot == PartSlot.FINISHER && part.stat("firms") == 1.0F) {
                boolean carried = frame.type.isCarried();
                Leaf rolls = spins(Opens.WORKS, all, new float[] {0.0F, carried ? 3.6F : 3.8F, carried ? 13.6F : 21.0F}, -1.0F, 1.0F, 0.0F, 0.0F);
                out.accept(piece, face -> isTip(piece, face) ? rolls : all);
            } else if (all != null) {
                out.accept(piece, face -> all);
            }
        }
    }

    private static Leaf wing(@Nullable Leaf on, float side) {
        return new Leaf(Opens.WINGS, on, false, turns(new float[] {side * HINGE, BAR + 1.4F, 0.0F}, side * FOLDS, 0.0F, 0.0F, 1.0F));
    }

    /** A tool, on whatever {@code on} is (null for a chassis); {@code out}: it's the bit of one on a wing. */
    private static IntFunction<Leaf> tool(TrailerFrame frame, Piece piece, CustomPart part, @Nullable Leaf on, boolean out) {
        switch ((int) part.stat("tool")) {
            case 3 -> { // tines, on a shaft along the bar
                Leaf turns = spins(Opens.WORKS, on, new float[] {0.0F, 4.2F, 3.0F}, -2.0F, 1.0F, 0.0F, 0.0F);
                return face -> isTip(piece, face) ? turns : on;
            }
            case 7 -> { // wheels, each on its own axle, set at an angle to the way it's going
                float from = out ? 40.4F : 0.5F - frame.width;
                float to = out ? 71.6F : frame.width - 0.5F;
                int many = Math.round((to - from) / 11.0F);
                float pitch = (to - from) / many;
                Leaf[] wheels = new Leaf[many];
                for (int i = 0; i < many; i++) {
                    float x = from + pitch * (i + 0.5F);
                    float set = (float) Math.toRadians(x >= 0.0F ? 40.0 : -40.0);
                    float z = 2.0F - (out ? 0.0F : Math.abs(x) * 0.10F);
                    float mirror = piece.isMirrored() ? -1.0F : 1.0F;
                    wheels[i] = spins(Opens.WORKS, on, new float[] {x * mirror, 6.0F, z}, -1.0F, (float) Math.cos(set), 0.0F, (float) -Math.sin(set) * mirror);
                }
                return face -> {
                    float middle = (piece.mesh.corners[face * 12] + piece.mesh.corners[face * 12 + 6]) / 2.0F;
                    return isTip(piece, face) ? wheels[Math.clamp((int) ((middle - from) / pitch), 0, many - 1)] : on;
                };
            }
            case 9 -> { // a weight that falls
                Leaf falls = new Leaf(Opens.GAPE, on, false, (down, pose) -> pose.translate(0.0F, -9.0F * down, 0.0F));
                return face -> piece.mesh.moves(face) ? falls : on;
            }
            case 10, 11 -> { // a pickup's teeth, and the back of a round one
                Leaf teeth = spins(Opens.WORKS, on, new float[] {0.0F, 3.4F, -20.0F}, 1.0F, 1.0F, 0.0F, 0.0F);
                Leaf gate = new Leaf(Opens.GAPE, on, false, turns(new float[] {0.0F, ROUND[0] + ROUND[2], ROUND[1]}, -GAPES, 1.0F, 0.0F, 0.0F));
                return face -> isTip(piece, face) ? teeth : piece.mesh.moves(face) ? gate : on;
            }
            case 12 -> {
                Leaf plate = spins(Opens.WORKS, on, new float[] {0.0F, 8.0F, 26.0F}, 2.0F, 0.0F, 1.0F, 0.0F);
                return face -> isTip(piece, face) ? plate : on;
            }
            case 13 -> {
                Leaf[] booms = new Leaf[2];
                for (int i = 0; i < 2; i++) {
                    float side = i * 2.0F - 1.0F;
                    booms[i] = new Leaf(Opens.WINGS, on, false, turns(new float[] {side * 13.0F, 11.0F, 25.0F}, side * BOOMS, 0.0F, 0.0F, 1.0F));
                }
                return face -> piece.mesh.moves(face) ? booms[onLeft(piece, face) ? 0 : 1] : on;
            }
            default -> {
                return face -> on;
            }
        }
    }
}
