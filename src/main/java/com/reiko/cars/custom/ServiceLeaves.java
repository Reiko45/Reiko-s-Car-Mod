package com.reiko.cars.custom;

import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.workshop.Boom;
import java.util.function.BiConsumer;
import java.util.function.IntFunction;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * What moves on a truck that's a workshop: its lockers' doors, its parts drawers, the bench that folds down off its tail, the pole its
 * lights go up on, the wheel on its compressor, and its crane. The shapes' own numbers are in tools/models/custom_workshop.py;
 * {@link com.reiko.cars.workshop.Workshop} says how far along each is.
 */
public final class ServiceLeaves {
    /** How far the doors that lift do, in degrees, and how much of a shutter's still showing once it's up. */
    private static final float LIFTS = 104.0F;
    private static final float ROLLED = 0.05F;
    /** How far a drawer comes out, in pixels: {@code OUT}. */
    private static final float PULLED = 3.4F;
    /** How far each of the two pieces that come up out of a mast does: {@code MAST}, and a bit less for the second. */
    private static final float MAST = 11.0F;
    private static final float MAST_2 = 10.0F;
    /** How high what a compressor's wheel turns about is over its foot: see {@code pump_} and {@code shoppower_rotary}. */
    private static final float[] WHEEL = {0.0F, 6.5F, 0.0F};
    private static final float[] WHEEL_COMBO = {0.0F, 6.1F, 0.0F};
    private static final float[] FAN = {-3.0F, 0.0F, 0.0F};

    private ServiceLeaves() {
    }

    /** Gives each piece in {@code layout} that moves what says which leaf each of its faces is on. */
    static void onTruck(Layout layout, BiConsumer<Piece, IntFunction<Leaf>> out) {
        for (Piece piece : layout.pieces) {
            if (piece.slot == null || piece.fitted == null || piece.fitted.part().stat("service") <= 0.0F) {
                continue;
            }
            CustomPart part = piece.fitted.part();
            switch (piece.slot) {
                case REAR_BODY -> lockers(layout, piece, part.stat("shop") > 1.0F, out);
                case PARTS_DRAWERS -> {
                    Leaf first = new Leaf(Opens.PULLS, null, false, (open, pose) -> pose.translate(-PULLED * Leaf.ease(open, 0.0F, 0.7F), 0.0F, 0.0F));
                    Leaf second = new Leaf(Opens.PULLS, null, false, (open, pose) -> pose.translate(-0.55F * PULLED * Leaf.ease(open, 0.3F, 1.0F), 0.0F, 0.0F));
                    byBone(piece, null, first, second, out);
                }
                case WORKBENCH -> {
                    float[] hinge = layout.point(piece, 0.0F, 0.1F, 0.5F);
                    Leaf top = new Leaf(Opens.BENCH, null, false, (open, pose) -> Leaf.turn(pose, hinge, 90.0F * Leaf.ease(open, 0.0F, 0.75F), 1.0F, 0.0F, 0.0F));
                    // (Its legs are hinged at its far end, and drop as it comes down.)
                    float[] far = layout.point(piece, 0.0F, 10.4F, 1.4F);
                    Leaf legs = new Leaf(Opens.BENCH, top, false, (open, pose) -> Leaf.turn(pose, far, -90.0F * Leaf.ease(open, 0.35F, 1.0F), 1.0F, 0.0F, 0.0F));
                    byBone(piece, null, top, legs, out);
                }
                case SHOP_POWER -> {
                    boolean fan = part.is("shoppower_rotary");
                    float[] own = fan ? FAN : part.is("shoppower_combo") ? WHEEL_COMBO : WHEEL;
                    float[] about = layout.point(piece, own[0], own[1], own[2]);
                    Leaf turns = new Leaf(Opens.SPIN, null, false, (turned, pose) -> Leaf.turn(pose, about, 360.0F * turned, fan ? 0.0F : 1.0F, fan ? 1.0F : 0.0F, 0.0F));
                    byBone(piece, turns, null, null, out);
                }
                case WORK_LIGHT -> {
                    if (part.stat("mast") > 0.0F) {
                        Leaf[] up = mast();
                        out.accept(piece, isLamps(piece) ? face -> up[1] : face -> of(piece, face, null, up[0], up[1]));
                    }
                }
                case CRANE -> crane(layout, piece, part, out);
                default -> {
                }
            }
        }
    }

    /** Whether {@code piece} is what's on top of a mast, all of which goes up. */
    private static boolean isLamps(Piece piece) {
        return piece.mesh.part.endsWith("_ext");
    }

    private static void byBone(Piece piece, @Nullable Leaf move, @Nullable Leaf leaf, @Nullable Leaf tip, BiConsumer<Piece, IntFunction<Leaf>> out) {
        out.accept(piece, face -> of(piece, face, move, leaf, tip));
    }

    @Nullable
    private static Leaf of(Piece piece, int face, @Nullable Leaf move, @Nullable Leaf leaf, @Nullable Leaf tip) {
        return piece.mesh.leaf(face) == 2 ? tip : piece.mesh.leaf(face) == 1 ? leaf : piece.mesh.moves(face) ? move : null;
    }

    /** Every door on one side's hinged along the one line, under the edge of the box's top; and shutters roll up into there. */
    private static void lockers(Layout layout, Piece piece, boolean shutters, BiConsumer<Piece, IntFunction<Leaf>> out) {
        float[] at = new float[3];
        float top = -Float.MAX_VALUE;
        float wide = 0.0F;
        for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
            if (piece.mesh.leaf(corner / 4) == 1) {
                layout.corner(piece, corner / 4, corner % 4, at);
                top = Math.max(top, at[1]);
                wide = Math.max(wide, Math.abs(at[0]));
            }
        }
        Leaf[] sides = new Leaf[2];
        for (int side = 0; side < 2; side++) {
            float way = side == 0 ? -1.0F : 1.0F;
            float[] hinge = {way * (wide - 0.3F), top, 0.0F};
            float edge = top;
            sides[side] = new Leaf(Opens.LOCKERS, null, false, shutters
                    ? (open, pose) -> pose.translate(0.0F, edge, 0.0F).scale(1.0F, 1.0F - (1.0F - ROLLED) * Leaf.ease(open, 0.0F, 1.0F), 1.0F).translate(0.0F, -edge, 0.0F)
                    : (open, pose) -> Leaf.turn(pose, hinge, way * LIFTS * Leaf.ease(open, 0.0F, 1.0F), 0.0F, 0.0F, 1.0F));
        }
        out.accept(piece, face -> piece.mesh.leaf(face) != 1 ? null : piece.mesh.corners[face * 12] + piece.mesh.corners[face * 12 + 6] < 0.0F ? sides[0] : sides[1]);
    }

    private static Leaf[] mast() {
        Leaf first = new Leaf(Opens.MAST, null, false, (up, pose) -> pose.translate(0.0F, MAST * Leaf.ease(up, 0.0F, 0.55F), 0.0F));
        return new Leaf[] {first, new Leaf(Opens.MAST, first, false, (up, pose) -> pose.translate(0.0F, MAST_2 * Leaf.ease(up, 0.45F, 1.0F), 0.0F))};
    }

    // ---- cranes ----

    /** What a crane's made of, from its turntable to the end of its boom. */
    private record Crane(Leaf turret, Leaf boom, Leaf first, Leaf second, Leaf third) {
    }

    private static Crane crane(Boom boom, float[] foot) {
        float[] pivot = {foot[0], foot[1] + Boom.PIVOT, foot[2]};
        Leaf turret = new Leaf(Opens.CRANE_TURN, null, false, (degrees, pose) -> Leaf.turn(pose, pivot, degrees, 0.0F, 1.0F, 0.0F));
        Leaf arm = new Leaf(Opens.CRANE_LIFT, turret, false, (degrees, pose) -> Leaf.turn(pose, pivot, degrees, 1.0F, 0.0F, 0.0F));
        if (boom.jib() > 0.0F) {
            float[] elbow = {foot[0], pivot[1] + Boom.JIB, foot[2] - boom.arm()};
            Leaf jib = new Leaf(Opens.CRANE_ELBOW, arm, false, (degrees, pose) -> Leaf.turn(pose, elbow, -degrees, 1.0F, 0.0F, 0.0F));
            Leaf half = new Leaf(Opens.CRANE_REACH, jib, false, (reach, pose) -> pose.translate(0.0F, 0.0F, reach / 2.0F));
            return new Crane(turret, arm, jib, half, new Leaf(Opens.CRANE_REACH, half, false, (reach, pose) -> pose.translate(0.0F, 0.0F, reach / 2.0F)));
        }
        Leaf[] stages = new Leaf[3];
        for (int i = 0; i < 3; i++) {
            stages[i] = i >= boom.stages() ? stages[i - 1] : new Leaf(Opens.CRANE_REACH, i == 0 ? arm : stages[i - 1], false, (reach, pose) -> pose.translate(0.0F, 0.0F, -reach / boom.stages()));
        }
        return new Crane(turret, arm, stages[0], stages[1], stages[2]);
    }

    private static void crane(Layout layout, Piece piece, CustomPart part, BiConsumer<Piece, IntFunction<Leaf>> out) {
        if (piece.mesh.part.equals("crane_legs")) {
            float drop = layout.point(piece, 0.0F, -1.3F, 0.0F)[1];
            Leaf legs = new Leaf(Opens.CRANE_LEGS, null, false, (down, pose) -> pose.translate(0.0F, -drop * Leaf.ease(down, 0.0F, 1.0F), 0.0F));
            byBone(piece, null, legs, null, out);
            return;
        }
        Crane crane = crane(Boom.of(part), layout.point(piece, 0.0F, 0.0F, 0.0F));
        if (piece.mesh.part.endsWith("_ext")) {
            byBone(piece, null, crane.second, crane.third, out);
        } else {
            byBone(piece, crane.turret, crane.boom, crane.first, out);
        }
    }

    /** Where the foot of the crane on {@code car} is, in its layout's pixels; or null if it hasn't one. */
    @Nullable
    public static float[] craneFoot(Layout layout) {
        for (Piece piece : layout.pieces) {
            if (piece.slot == PartSlot.CRANE && !piece.mesh.part.equals("crane_legs")) {
                return layout.point(piece, 0.0F, 0.0F, 0.0F);
            }
        }
        return null;
    }

    /** Where the rope comes off the end of its boom, in the layout's pixels, with it as {@code openings} says. */
    @Nullable
    public static Vector3f craneTip(Layout layout, Leaf.Openings openings) {
        CustomPart part = layout.build.part(PartSlot.CRANE);
        float[] foot = part == null ? null : craneFoot(layout);
        if (foot == null) {
            return null;
        }
        Boom boom = Boom.of(part);
        Matrix4f pose = crane(boom, foot).third.pose(openings);
        float[] end = boom.end();
        return pose.transformPosition(new Vector3f(foot[0], foot[1] + end[0], foot[2] + end[1]));
    }

    /** Where the lamps on a truck are, in its layout's pixels, with its mast as {@code openings} says. */
    @Nullable
    public static Vector3f lamps(Layout layout, Leaf.Openings openings) {
        for (Piece piece : layout.pieces) {
            if (piece.slot == PartSlot.WORK_LIGHT) {
                boolean mast = piece.fitted.part().stat("mast") > 0.0F;
                float[] at = layout.point(piece, 0.0F, mast ? 14.0F : 12.0F, 0.0F);
                Vector3f out = new Vector3f(at);
                return mast ? mast()[1].pose(openings).transformPosition(out) : out;
            }
        }
        return null;
    }
}
