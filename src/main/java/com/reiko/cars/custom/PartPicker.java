package com.reiko.cars.custom;

import com.reiko.cars.custom.Layout.Piece;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Finds which parts of a custom car a line of sight goes through, by the shapes they're drawn with. */
public final class PartPicker {
    /** A part the line goes through ({@code slot} is null for the frame), how far along it, and where, in the model's pixels. */
    public record Hit(@Nullable PartSlot slot, double distance, float[] at) {
    }

    private PartPicker() {
    }

    /** {@code point} in the world, in the model's pixels: x to the car's right, y up from the ground, z to its back. */
    public static Vec3 toModel(Entity car, Vec3 point) {
        return turn(car, point.subtract(car.position())).scale(16.0);
    }

    /** A direction in the world, as the model has it. */
    public static Vec3 turn(Entity car, Vec3 way) {
        double yaw = Math.toRadians(car.getYRot());
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        // Forward is (-sin, cos), and the car's left is (cos, sin).
        return new Vec3(-(way.x * cos + way.z * sin), way.y, way.x * sin - way.z * cos);
    }

    /** Where {@code at}, in the model's pixels, is in the world. */
    public static Vec3 toWorld(Entity car, float[] at) {
        double yaw = Math.toRadians(car.getYRot());
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        double left = -at[0] / 16.0;
        double ahead = -at[2] / 16.0;
        return car.position().add(left * cos - ahead * sin, at[1] / 16.0, left * sin + ahead * cos);
    }

    /** Whether the line from {@code eye} along {@code way} goes through the room a car on this frame takes up, parts or no parts. */
    public static boolean through(Entity car, FrameKind frame, Vec3 eye, Vec3 way, double reach) {
        Vec3 from = toModel(car, eye);
        AABB room = new AABB(-frame.width / 2.0 - 3.0, 0.0, frame.nose - 5.0, frame.width / 2.0 + 3.0, frame.roof + 4.0, frame.tail + 5.0);
        return room.contains(from) || room.clip(from, from.add(turn(car, way.normalize()).scale(reach * 16.0))).isPresent();
    }

    /** Every part the line from {@code eye} along {@code way} goes through within {@code reach} blocks, nearest first, each once. */
    public static List<Hit> along(Entity car, Layout layout, Vec3 eye, Vec3 way, double reach) {
        Vec3 from = toModel(car, eye);
        Vec3 along = turn(car, way.normalize());
        double most = reach * 16.0;
        List<Hit> hits = new ArrayList<>();
        float[][] corners = new float[4][3];
        for (Piece piece : layout.pieces) {
            if (!nearBox(layout, piece, from, along, most)) {
                continue;
            }
            double nearest = most;
            boolean found = false;
            for (int face = 0; face < piece.mesh.faces; face++) {
                if (!layout.covered && piece.mesh.isUpper(face) || piece.mesh.bone(face) == PartMesh.SIGNAL_LEFT || piece.mesh.bone(face) == PartMesh.SIGNAL_RIGHT) {
                    continue;
                }
                for (int i = 0; i < 4; i++) {
                    layout.corner(piece, face, i, corners[i]);
                }
                double at = Math.min(cross(from, along, corners[0], corners[1], corners[2]), cross(from, along, corners[0], corners[2], corners[3]));
                if (at < nearest) {
                    nearest = at;
                    found = true;
                }
            }
            if (found) {
                add(hits, new Hit(piece.slot, nearest / 16.0, new float[] {(float) (from.x + along.x * nearest), (float) (from.y + along.y * nearest),
                        (float) (from.z + along.z * nearest)}));
            }
        }
        hits.sort(Comparator.comparingDouble(Hit::distance));
        return hits;
    }

    private static void add(List<Hit> hits, Hit hit) {
        for (int i = 0; i < hits.size(); i++) {
            if (hits.get(i).slot == hit.slot) {
                if (hit.distance < hits.get(i).distance) {
                    hits.set(i, hit);
                }
                return;
            }
        }
        hits.add(hit);
    }

    /** Whether the line passes within a piece's outer sphere: a quick look before going through its faces. */
    private static boolean nearBox(Layout layout, Piece piece, Vec3 from, Vec3 along, double most) {
        float[] middle = layout.middle(piece);
        double dx = middle[0] - from.x;
        double dy = middle[1] - from.y;
        double dz = middle[2] - from.z;
        double at = Math.max(0.0, Math.min(most, dx * along.x + dy * along.y + dz * along.z));
        double ox = dx - along.x * at;
        double oy = dy - along.y * at;
        double oz = dz - along.z * at;
        PartMesh mesh = piece.mesh;
        double radius = Math.sqrt(sq(mesh.max[0] - mesh.min[0]) + sq(mesh.max[1] - mesh.min[1]) + sq(mesh.max[2] - mesh.min[2])) / 2.0 + 1.5;
        return ox * ox + oy * oy + oz * oz <= radius * radius;
    }

    private static double sq(double n) {
        return n * n;
    }

    /** How far along the line it goes through a triangle, from either side; infinity if it doesn't. */
    private static double cross(Vec3 from, Vec3 along, float[] a, float[] b, float[] c) {
        double e1x = b[0] - a[0];
        double e1y = b[1] - a[1];
        double e1z = b[2] - a[2];
        double e2x = c[0] - a[0];
        double e2y = c[1] - a[1];
        double e2z = c[2] - a[2];
        double px = along.y * e2z - along.z * e2y;
        double py = along.z * e2x - along.x * e2z;
        double pz = along.x * e2y - along.y * e2x;
        double det = e1x * px + e1y * py + e1z * pz;
        if (Math.abs(det) < 1.0E-9) {
            return Double.POSITIVE_INFINITY;
        }
        double tx = from.x - a[0];
        double ty = from.y - a[1];
        double tz = from.z - a[2];
        double u = (tx * px + ty * py + tz * pz) / det;
        if (u < -1.0E-6 || u > 1.000001) {
            return Double.POSITIVE_INFINITY;
        }
        double qx = ty * e1z - tz * e1y;
        double qy = tz * e1x - tx * e1z;
        double qz = tx * e1y - ty * e1x;
        double v = (along.x * qx + along.y * qy + along.z * qz) / det;
        if (v < -1.0E-6 || u + v > 1.000001) {
            return Double.POSITIVE_INFINITY;
        }
        double at = (e2x * qx + e2y * qy + e2z * qz) / det;
        return at > 0.0 ? at : Double.POSITIVE_INFINITY;
    }
}
