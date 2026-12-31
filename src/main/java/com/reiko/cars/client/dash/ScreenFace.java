package com.reiko.cars.client.dash;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dash.CarDash;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.dashboard.DashFace.Plate;
import com.reiko.cars.dashboard.DashMount;
import com.reiko.cars.dashboard.Room;
import com.reiko.cars.dashboard.Thing;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Where the glass of each dash screen is on its model, in pixels from the middle of its foot, and how many points of what's drawn go on it. The
 * numbers are tools/models/custom_security.py's: they have to match.
 */
public record ScreenFace(float left, float bottom, float wide, float high, float front, int across, int down, @Nullable Plate plate) {
    private static final float TILT = 12.0F * Mth.DEG_TO_RAD;
    /** How far off the glass the picture is. */
    private static final float OFF = 0.05F;

    private static final ScreenFace CLIP = new ScreenFace(-2.2F, -0.7F, 4.4F, 2.6F, 0.9F, 240, 142, null);
    private static final ScreenFace TOUCH = new ScreenFace(-2.7F, -3.3F, 5.4F, 3.2F, 0.8F, 240, 142, null);
    private static final ScreenFace TOWER = new ScreenFace(-2.6F, -4.0F, 5.2F, 5.8F, 0.9F, 240, 268, null);

    /** The one in {@code car}, or null if it hasn't one. One that's part of a dashboard of somebody's own is where they put it, on a {@code plate} of its own. */
    @Nullable
    public static ScreenFace of(CustomCar car) {
        CustomPart part = CarDash.screen(car.build());
        if (part == null) {
            return null;
        }
        if (part.design() instanceof DashDesign) {
            DashMount mount = car.ownDash().mount();
            for (int i = 0; mount != null && i < mount.plates.size(); i++) {
                Thing thing = mount.design.things.get(i);
                if (thing.kind() == Thing.Kind.SCREEN) {
                    Room glass = Room.picks(thing);
                    return new ScreenFace(glass.u0(), glass.v0(), glass.wide(), glass.high(), Room.glassOff(thing), 240, thing.style() == Thing.SCREEN_TALL ? 268 : 142, mount.plates.get(i));
                }
            }
            return null;
        }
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
    Vector3f at(CustomCar car, float u, float v, float off) {
        float x = left + wide * u;
        float y = bottom + high * (1.0F - v);
        float z = front + off;
        if (plate != null) {
            return plate.at(x, y, z);
        }
        Layout.Piece piece = piece(car, PartSlot.DASH_SCREEN);
        if (piece == null) {
            return new Vector3f();
        }
        float cos = Mth.cos(TILT);
        float sin = Mth.sin(TILT);
        float[] at = car.layout().point(piece, x, y * cos + z * sin, z * cos - y * sin);
        return new Vector3f(at[0], at[1], at[2]);
    }

    /** Where in the world it is. */
    public Vec3 middle(CustomCar car) {
        Vector3f at = at(car, 0.5F, 0.5F, OFF);
        return car.spot().toWorld(new float[] {at.x, at.y, at.z});
    }

    /** Where somebody in the car who's looking along {@code way} from {@code eye} is looking on it, in its points; or null if they aren't. */
    @Nullable
    float[] aim(CustomCar car, Vec3 eye, Vec3 way) {
        PartPicker.Spot spot = car.spot();
        Vector3f from = spot.toModel(eye).toVector3f();
        Vector3f along = spot.turn(way).toVector3f().normalize();
        Vector3f corner = at(car, 0.0F, 0.0F, OFF);
        Vector3f right = at(car, 1.0F, 0.0F, OFF).sub(corner);
        Vector3f down = at(car, 0.0F, 1.0F, OFF).sub(corner);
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
    float[][] corners(CustomCar car) {
        float[][] out = new float[4][];
        float[][] uv = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        for (int i = 0; i < 4; i++) {
            Vector3f at = at(car, uv[i][0], uv[i][1], OFF);
            out[i] = new float[] {at.x, at.y, at.z, uv[i][0], 1.0F - uv[i][1]};
        }
        return out;
    }
}
