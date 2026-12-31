package com.reiko.cars.custom;

import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.Layout.Rides;
import com.reiko.cars.springs.SpringDesign;
import com.reiko.cars.springs.SpringShapes;

/**
 * What of a motorcycle goes with its wheels as it goes up and down on its springs, what goes with the rest of it, and what's stretched between the two: the legs of a fork slide in
 * and out of each other, along the fork; and whatever's on a swingarm goes round its pivot.
 */
public final class BikeSprings {
    /** How far up the legs the upper tube starts, as a share of the way to the lower clamp: see {@code legs} in tools/models/bike_frames.py. */
    private static final float SPLIT = 0.5F;
    private static final float SPLIT_FLIPPED = 0.42F;

    private BikeSprings() {
    }

    /** Whether {@code piece} is one of those: something between the wheels and the rest, that isn't on a wheel itself. */
    public static boolean moves(Layout layout, Piece piece) {
        return layout.frame != null && layout.frame.isMotorcycle() && piece.slot != null && piece.wheel < 0 && switch (piece.rides) {
            case FRONT_AXLE, REAR_AXLE, SWINGARM, CHAIN -> true;
            default -> false;
        };
    }

    /** Whether all there is of its paint goes with the front wheel. */
    public static boolean isLow(Layout layout, Piece piece) {
        return moves(layout, piece) && piece.rides == Rides.FRONT_AXLE && (piece.slot != PartSlot.FENDERS || !isHigh(layout, piece));
    }

    /** Whether a front fender's up under the clamps, and not round the wheel. */
    private static boolean isHigh(Layout layout, Piece piece) {
        return piece.mesh.min[1] > BikeStance.of(layout.frame).front.radius() - 1.0F;
    }

    /** How much of what the frame does corner {@code corner} of {@code piece}'s face {@code face} does with it: 1 for all of it, 0 for something that stays with the wheel. */
    public static float share(Layout layout, Piece piece, int face, int corner) {
        int i = face * 12 + corner * 3;
        float x = piece.mesh.corners[i];
        float y = piece.mesh.corners[i + 1];
        float z = piece.mesh.corners[i + 2];
        return switch (piece.rides) {
            case FRONT_AXLE -> piece.slot == PartSlot.FENDERS ? isHigh(layout, piece) ? 1.0F : 0.0F : fork(layout, piece, face, x, y, z);
            case SWINGARM -> piece.slot == PartSlot.REAR_SHOCKS ? shocks(layout, piece, piece.mesh.tag(face), x, y, z) : arm(layout, piece, x, y, z);
            // (Ahead of the pivot it's round a sprocket that goes nowhere.)
            case CHAIN -> z + piece.at(2) < BikeStance.of(layout.frame).pivotZ ? 1.0F : 0.0F;
            default -> 0.0F;
        };
    }

    private static float fork(Layout layout, Piece piece, int face, float x, float y, float z) {
        CustomPart part = piece.fitted.part();
        BikeStance is = BikeStance.of(layout.frame);
        float neck = is.neck;
        float more = part.stat("long");
        if (part.design() instanceof SpringDesign) {
            int tag = piece.mesh.tag(face);
            return tag == SpringShapes.LOW ? 0.0F : tag == SpringShapes.HIGH ? 1.0F : clamp((y - 1.0F) / Math.max(1.0F, neck + more - 1.0F));
        }
        // (Drawn for an ordinary frame, and made longer from there: where it is on that is what says which tube it's on.)
        float was = is.ordinary().neck;
        float at = y <= 1.6F ? y : 1.6F + (y - 1.6F) * (was + more - 2.2F) / Math.max(1.0F, neck + more - 2.2F);
        return switch (part.id()) {
            case "fork_springer" -> z > -1.0F ? at < 1.0F ? 0.0F : 1.0F : clamp((at - was - 2.7F) / 2.4F);
            case "fork_girder" -> Math.abs(x) < 1.2F && z < 0.9F && at > was - 0.6F && Math.abs(at - was + 0.5F) > 0.01F ? clamp((at - was + 0.4F) / 4.6F) : at < was - 1.0F ? 0.0F : clamp((z + 0.6F) / (BikeStance.OFF + 1.0F));
            case "fork_upside_down", "fork_cartridge" -> at < (was + more) * SPLIT_FLIPPED - 0.5F ? 0.0F : 1.0F;
            case "fork_long_travel", "fork_adventure" -> {
                float cut = (was + more) * SPLIT;
                boolean guard = z < -0.84F || Math.abs(x) > BikeStance.LEGS + 0.76F;
                yield at < (guard ? cut + 0.6F : cut - 0.5F) ? 0.0F : 1.0F;
            }
            default -> at < (was + more) * SPLIT + 0.3F ? 0.0F : 1.0F;
        };
    }

    private static float arm(Layout layout, Piece piece, float x, float y, float z) {
        CustomPart part = piece.fitted.part();
        if (part.stat("mounts") > 0.0F) {
            return 0.0F;
        }
        BikeStance is = BikeStance.of(layout.frame);
        boolean twin = part.is("swingarm_twin_shock");
        float top = BikeShell.top(is, twin)[1];
        if (twin) {
            float foot = is.rear.radius() + 1.3F;
            return clamp((y - foot) / Math.max(1.0F, top - 0.4F - foot));
        }
        float foot = is.pivotY + 0.8F;
        return Math.abs(x) < 2.4F && z < is.pivotZ + 2.2F && y > foot ? clamp((y - foot) / Math.max(1.0F, top - 0.4F - foot)) : 0.0F;
    }

    /** As far as it is from the arm's end of the spring to the frame's. What isn't sprung goes with one or the other. */
    private static float shocks(Layout layout, Piece piece, int tag, float x, float y, float z) {
        if (tag == SpringShapes.LOW || tag == SpringShapes.HIGH) {
            return tag == SpringShapes.LOW ? 0.0F : 1.0F;
        }
        float[][] ends = BikeShocks.ends(layout.frame, layout.build.part(PartSlot.REAR_SUSPENSION));
        float[] foot = ends[0];
        float[] top = ends[1];
        float up = 0.0F;
        float all = 0.0F;
        float[] at = {Math.abs(x), y, z};
        for (int k = 0; k < 3; k++) {
            up += (at[k] - foot[k]) * (top[k] - foot[k]);
            all += (top[k] - foot[k]) * (top[k] - foot[k]);
        }
        return clamp((up / all - 0.06F) / 0.88F);
    }

    private static float clamp(float share) {
        return Math.clamp(share, 0.0F, 1.0F);
    }
}
