package com.reiko.cars.custom;

import com.reiko.cars.custom.Layout.Piece;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Finds which parts of a custom car, or of an engine on its stand, a line of sight goes through, by the shapes they're drawn with. */
public final class PartPicker {
    /** A part the line goes through ({@code slot} is null for the frame), how far along it, and where, in the model's pixels. */
    public record Hit(@Nullable PartSlot slot, double distance, float[] at) {
    }

    private PartPicker() {
    }

    /** Where each of a car's leaves is now, worked out the first time it's asked for. */
    public static final class Poses {
        private final Leaf.Openings openings;
        private final java.util.Map<Leaf, java.util.Optional<Matrix4f>> known = new java.util.IdentityHashMap<>();
        private final Vector3f point = new Vector3f();

        public Poses(Leaf.Openings openings) {
            this.openings = openings;
        }

        /** From where {@code leaf} is made to where it is; null if it's out of sight. */
        @Nullable
        public Matrix4f of(Leaf leaf) {
            return known.computeIfAbsent(leaf, it -> java.util.Optional.ofNullable(it.pose(openings))).orElse(null);
        }

        public boolean isSeen(Leaf leaf) {
            return of(leaf) != null;
        }

        /** Moves {@code at}, a point on {@code leaf}, to where it is. */
        public void move(Leaf leaf, float[] at) {
            of(leaf).transformPosition(point.set(at[0], at[1], at[2]));
            at[0] = point.x;
            at[1] = point.y;
            at[2] = point.z;
        }
    }

    /**
     * Where a model stands in the world, and which way it faces: its own zero is at {@code at}, {@code yaw} is as an entity's, and a
     * pixel of it is {@code pixel} blocks. An engine on a stand is also rolled over by {@code roll} degrees, about a line {@code axis}
     * pixels up from its zero, which is what's at {@code at} then. A car that's been raised, dropped or leaned over on its suspension
     * has its body moved by {@code body}, in its own pixels ({@link Stance#body}); null if it hasn't.
     */
    public record Spot(Vec3 at, float yaw, double pixel, float roll, float axis, @Nullable Matrix4f body) {
        public Spot(Vec3 at, float yaw, double pixel, float roll, float axis) {
            this(at, yaw, pixel, roll, axis, null);
        }

        public static Spot of(Entity car) {
            float lean = car instanceof CustomCar bike ? bike.lean(1.0F) : 0.0F; // (a motorcycle's, to its right; a car hasn't any)
            return new Spot(car.position(), car.getYRot(), 1.0 / 16.0, -lean, 0.0F, car instanceof CustomCar custom ? custom.stance().body(1.0F) : null);
        }

        /** The same car's wheels, which stay on the ground. */
        public Spot wheels() {
            return body == null ? this : new Spot(at, yaw, pixel, roll, axis);
        }

        /** {@code point} in the world, in the model's pixels: x to its right, y up from its foot, z to its back. */
        public Vec3 toModel(Vec3 point) {
            Vec3 in = level(point.subtract(at)).scale(1.0 / pixel).add(0.0, axis, 0.0);
            return body == null ? in : new Vec3(body.invertAffine(new Matrix4f()).transformPosition(in.toVector3f()));
        }

        /** A direction in the world, as the model has it. */
        public Vec3 turn(Vec3 way) {
            Vec3 in = level(way);
            return body == null ? in : new Vec3(body.invertAffine(new Matrix4f()).transformDirection(in.toVector3f()));
        }

        private Vec3 level(Vec3 way) {
            double yaw = Math.toRadians(this.yaw);
            double sin = Math.sin(yaw);
            double cos = Math.cos(yaw);
            // Forward is (-sin, cos), and its left is (cos, sin).
            double x = -(way.x * cos + way.z * sin);
            double z = way.x * sin - way.z * cos;
            if (roll == 0.0F) {
                return new Vec3(x, way.y, z);
            }
            double over = Math.toRadians(-roll);
            return new Vec3(x * Math.cos(over) - way.y * Math.sin(over), x * Math.sin(over) + way.y * Math.cos(over), z);
        }

        /** Where {@code at}, in the model's pixels, is in the world. */
        public Vec3 toWorld(float[] at) {
            Vec3 on = body == null ? new Vec3(at[0], at[1], at[2]) : new Vec3(body.transformPosition(new Vector3f(at[0], at[1], at[2])));
            return this.at.add(out(on.x, on.y - axis, on.z).scale(pixel));
        }

        /** A direction the model has, in the world. */
        public Vec3 turned(double x, double y, double z) {
            if (body == null) {
                return out(x, y, z);
            }
            Vector3f way = body.transformDirection(new Vector3f((float) x, (float) y, (float) z));
            return out(way.x, way.y, way.z);
        }

        private Vec3 out(double x, double y, double z) {
            double over = Math.toRadians(roll);
            double rolledX = roll == 0.0F ? x : x * Math.cos(over) - y * Math.sin(over);
            double rolledY = roll == 0.0F ? y : x * Math.sin(over) + y * Math.cos(over);
            double yaw = Math.toRadians(this.yaw);
            double sin = Math.sin(yaw);
            double cos = Math.cos(yaw);
            return new Vec3(-rolledX * cos + z * sin, rolledY, -rolledX * sin - z * cos);
        }
    }

    /** {@code point} in the world, in the model's pixels: x to the car's right, y up from the ground, z to its back. */
    public static Vec3 toModel(Entity car, Vec3 point) {
        return Spot.of(car).toModel(point);
    }

    /** A direction in the world, as the model has it. */
    public static Vec3 turn(Entity car, Vec3 way) {
        return Spot.of(car).turn(way);
    }

    /** Where {@code at}, in the model's pixels, is in the world. */
    public static Vec3 toWorld(Entity car, float[] at) {
        return Spot.of(car).toWorld(at);
    }

    /** Whether the line from {@code eye} along {@code way} goes through the room a car on this frame takes up, parts or no parts. */
    public static boolean through(Entity car, FrameKind frame, Vec3 eye, Vec3 way, double reach) {
        Vec3 from = toModel(car, eye);
        AABB room = new AABB(-frame.width / 2.0 - 3.0, 0.0, frame.nose - 5.0, frame.width / 2.0 + 3.0, frame.roof + 4.0, frame.tail + 5.0);
        return room.contains(from) || room.clip(from, from.add(turn(car, way.normalize()).scale(reach * 16.0))).isPresent();
    }

    /** The same for a trailer on {@code frame}, its tongue and all. */
    public static boolean through(Entity trailer, TrailerFrame frame, Vec3 eye, Vec3 way, double reach) {
        Vec3 from = toModel(trailer, eye);
        AABB room = new AABB(-frame.width - 3.0, 0.0, Math.min(frame.nose, frame.coupler) - 5.0, frame.width + 3.0, frame.floor + frame.tall, frame.tail + 5.0);
        return room.contains(from) || room.clip(from, from.add(turn(trailer, way.normalize()).scale(reach * 16.0))).isPresent();
    }

    /** Every part the line from {@code eye} along {@code way} goes through within {@code reach} blocks, nearest first, each once. */
    public static List<Hit> along(Entity car, Layout layout, Vec3 eye, Vec3 way, double reach) {
        return along(Spot.of(car), layout, eye, way, reach, car instanceof Workpiece piece ? piece : null);
    }

    public static List<Hit> along(Spot spot, Layout layout, Vec3 eye, Vec3 way, double reach) {
        return along(spot, layout, eye, way, reach, null);
    }

    private static List<Hit> along(Spot spot, Layout layout, Vec3 eye, Vec3 way, double reach, @Nullable Workpiece on) {
        Vec3 bodyFrom = spot.toModel(eye);
        Vec3 bodyAlong = spot.turn(way.normalize());
        Vec3 wheelsFrom = spot.wheels().toModel(eye);
        Vec3 wheelsAlong = spot.wheels().turn(way.normalize());
        double most = reach / spot.pixel;
        List<Hit> hits = new ArrayList<>();
        float[][] corners = new float[4][3];
        Poses poses = new Poses(on == null ? Leaf.Openings.SHUT : on.openings());
        for (Piece piece : layout.pieces) {
            Vec3 from = piece.wheel >= 0 ? wheelsFrom : bodyFrom;
            Vec3 along = piece.wheel >= 0 ? wheelsAlong : bodyAlong;
            float up = on == null || piece.slot == null ? 0.0F : on.raised(piece.slot);
            if (!nearBox(layout, piece, from, along, most, on != null && layout.opens(piece))) {
                continue;
            }
            double nearest = most;
            boolean found = false;
            for (int face = 0; face < piece.mesh.faces; face++) {
                if (layout.hides(piece, face) || piece.mesh.bone(face) == PartMesh.SIGNAL_LEFT || piece.mesh.bone(face) == PartMesh.SIGNAL_RIGHT
                        || piece.slot == PartSlot.COUPLER && piece.mesh.moves(face)) {
                    continue; // (a coupler's is the ball it goes on, which is the truck's)
                }
                Leaf leaf = layout.leaf(piece, face);
                if (leaf != null && !poses.isSeen(leaf)) {
                    continue;
                }
                for (int i = 0; i < 4; i++) {
                    layout.corner(piece, face, i, corners[i]);
                    corners[i][1] += piece.mesh.moves(face) && leaf == null ? up : 0.0F;
                    if (leaf != null) {
                        poses.move(leaf, corners[i]);
                    }
                }
                double at = Math.min(cross(from, along, corners[0], corners[1], corners[2]), cross(from, along, corners[0], corners[2], corners[3]));
                if (at < nearest) {
                    nearest = at;
                    found = true;
                }
            }
            if (found) {
                add(hits, new Hit(piece.slot, nearest * spot.pixel, new float[] {(float) (from.x + along.x * nearest), (float) (from.y + along.y * nearest),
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
    private static boolean nearBox(Layout layout, Piece piece, Vec3 from, Vec3 along, double most, boolean opens) {
        float[] middle = layout.middle(piece);
        double dx = middle[0] - from.x;
        double dy = middle[1] - from.y;
        double dz = middle[2] - from.z;
        double at = Math.max(0.0, Math.min(most, dx * along.x + dy * along.y + dz * along.z));
        double ox = dx - along.x * at;
        double oy = dy - along.y * at;
        double oz = dz - along.z * at;
        PartMesh mesh = piece.mesh;
        double radius = Math.sqrt(sq(mesh.max[0] - mesh.min[0]) + sq(mesh.max[1] - mesh.min[1]) + sq(mesh.max[2] - mesh.min[2])) / 2.0 * (opens ? 3.0 : 1.0) + 1.5; // (an open door's still within a door's length of where it was)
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
