package com.reiko.cars.client.dash;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Where the glass of each dash screen is on its model, in pixels from the middle of its foot, and how many points of what's drawn go on it. The
 * numbers are tools/models/custom_security.py's: they have to match.
 */
public record ScreenFace(float left, float bottom, float wide, float high, float front, int across, int down) {
    private static final float TILT = 12.0F * Mth.DEG_TO_RAD;
    /** How far off the glass the picture is. */
    private static final float OFF = 0.05F;

    private static final ScreenFace CLIP = new ScreenFace(-2.2F, -0.7F, 4.4F, 2.6F, 0.9F, 240, 142);
    private static final ScreenFace TOUCH = new ScreenFace(-2.7F, -3.3F, 5.4F, 3.2F, 0.8F, 240, 142);
    private static final ScreenFace TOWER = new ScreenFace(-2.6F, -4.0F, 5.2F, 5.8F, 0.9F, 240, 268);

    /** The one on that part. */
    public static ScreenFace of(CustomPart part) {
        return switch ((int) part.stat("screen")) {
            case 1 -> CLIP;
            case 3 -> TOWER;
            default -> TOUCH;
        };
    }

    @Nullable
    static Layout.Piece piece(CustomCar car, PartSlot slot) {
        for (Layout.Piece piece : car.layout().pieces) {
            if (piece.slot == slot) {
                return piece;
            }
        }
        return null;
    }

    /** Where a point on it is in the car's layout: {@code u} from 0 at the left to 1, {@code v} from 0 at the top to 1. */
    Vector3f at(Layout layout, Layout.Piece piece, float u, float v, float off) {
        float x = left + wide * u;
        float y = bottom + high * (1.0F - v);
        float z = front + off;
        float cos = Mth.cos(TILT);
        float sin = Mth.sin(TILT);
        float[] at = layout.point(piece, x, y * cos + z * sin, z * cos - y * sin);
        return new Vector3f(at[0], at[1], at[2]);
    }

    /** Where somebody in the car who's looking along {@code way} from {@code eye} is looking on it, in its points; or null if they aren't. */
    @Nullable
    float[] aim(CustomCar car, Vec3 eye, Vec3 way) {
        Layout.Piece piece = piece(car, PartSlot.DASH_SCREEN);
        if (piece == null) {
            return null;
        }
        PartPicker.Spot spot = car.spot();
        Vector3f from = spot.toModel(eye).toVector3f();
        Vector3f along = spot.turn(way).toVector3f().normalize();
        Vector3f corner = at(car.layout(), piece, 0.0F, 0.0F, OFF);
        Vector3f right = at(car.layout(), piece, 1.0F, 0.0F, OFF).sub(corner);
        Vector3f down = at(car.layout(), piece, 0.0F, 1.0F, OFF).sub(corner);
        Vector3f normal = new Vector3f(right).cross(down);
        float into = along.dot(normal);
        if (Math.abs(into) < 1.0E-5F) {
            return null;
        }
        float far = new Vector3f(corner).sub(from).dot(normal) / into;
        if (far <= 0.0F || far > 60.0F) {
            return null;
        }
        Vector3f on = new Vector3f(along).mul(far).add(from).sub(corner);
        float u = on.dot(right) / right.lengthSquared();
        float v = on.dot(down) / down.lengthSquared();
        return u < -0.02F || v < -0.02F || u > 1.02F || v > 1.02F ? null : new float[] {Mth.clamp(u, 0.0F, 0.999F) * across, Mth.clamp(v, 0.0F, 0.999F) * down()};
    }

    /** Its four corners, for a picture to go on: each {@code x, y, z, u, v}, from the top left down and round. */
    float[][] corners(Layout layout, Layout.Piece piece) {
        float[][] out = new float[4][];
        float[][] uv = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        for (int i = 0; i < 4; i++) {
            Vector3f at = at(layout, piece, uv[i][0], uv[i][1], OFF);
            out[i] = new float[] {at.x, at.y, at.z, uv[i][0], 1.0F - uv[i][1]};
        }
        return out;
    }
}
