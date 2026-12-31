package com.reiko.cars.cage;

import static com.reiko.cars.glass.ShapeMaker.BODY;
import static com.reiko.cars.glass.ShapeMaker.DETAIL;
import static com.reiko.cars.glass.ShapeMaker.TRIM;
import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.cage.CageDesign.Bar;
import com.reiko.cars.cage.CageDesign.Joint;
import com.reiko.cars.cage.CageDesign.Spot;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.glass.ShapeMaker.Patch;
import com.reiko.cars.interior.Sewn;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;

/** What roll cages of people's own look like: tubes, bent round where they're bent, a bead of weld wherever one's joined to another, plates under their feet, and whatever's on them. */
public final class CageShapes {
    /** One by itself, in the cabin it was measured for. */
    public static final String SHOWN = "one";
    /** Texels to each of the model's pixels. */
    private static final float FINE = 4.0F;
    /** How long a piece of tube's picture is, in texels, and how far that is round it. */
    private static final int LONG = 96;
    private static final int ROUND = 16;
    private static final int KEPT = 90;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    private static final int GREY = Sewn.PLAIN << 16 | Sewn.PLAIN << 8 | Sewn.PLAIN;
    private static final int PAINT = 0xECECEE;

    private CageShapes() {
    }

    /** One bar as it goes through the car, on one side of it: every point of it, its bends rounded off; and which of those are the ends of its straight pieces, two by two. */
    public record Path(int bar, boolean left, float half, List<float[]> line, List<float[]> straight) {
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                CageDesign found = CageDesign.of(shape.substring(shape.indexOf('#') + 1));
                CageDesign design = found == null ? CageDesign.plain() : found;
                CageRoom room = CageRoom.of(model);
                Maker maker = new Maker(design, room == null ? design.room() : room);
                maker.all();
                mesh = maker.m.make(shape, model);
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    // ---- which way they go ----

    /** Every bar of {@code design} in {@code room}, on both sides. */
    public static List<Path> paths(CageDesign design, CageRoom room) {
        // Where a bar's bent it cuts the corner; and what's welded on there has to end where it is.
        Map<Spot, float[]> bends = new HashMap<>();
        List<Path> out = new ArrayList<>();
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < design.bars.size(); i++) {
                Bar bar = design.bars.get(i);
                for (Bar one : design.isPair(bar) ? List.of(bar, bar.other()) : List.of(bar)) {
                    List<float[]> points = new ArrayList<>();
                    for (Spot spot : one.spots()) {
                        points.add(room.at(design.joints.get(spot.joint()), spot.left()));
                    }
                    float round = 5.6F * design.half(bar.brace());
                    if (pass == 0) {
                        for (int k = 1; k < points.size() - 1; k++) {
                            List<float[]> arc = arc(points.get(k - 1), points.get(k), points.get(k + 1), round);
                            Spot spot = one.spots().get(k);
                            bends.putIfAbsent(plainly(design, spot), arc.get(arc.size() / 2));
                        }
                    } else {
                        for (int k : new int[] {0, points.size() - 1}) {
                            float[] bent = bends.get(plainly(design, one.spots().get(k)));
                            if (bent != null) {
                                points.set(k, bent);
                            }
                        }
                        List<float[]> line = new ArrayList<>();
                        List<float[]> straight = new ArrayList<>();
                        line.add(points.getFirst());
                        straight.add(points.getFirst());
                        for (int k = 1; k < points.size() - 1; k++) {
                            List<float[]> arc = arc(points.get(k - 1), points.get(k), points.get(k + 1), round);
                            line.addAll(arc);
                            straight.add(arc.getFirst());
                            straight.add(arc.getLast());
                        }
                        line.add(points.getLast());
                        straight.add(points.getLast());
                        out.add(new Path(i, one != bar, design.half(bar.brace()), line, straight));
                    }
                }
            }
        }
        return out;
    }

    private static Spot plainly(CageDesign design, Spot spot) {
        return spot.left() && design.joints.get(spot.joint()).isMiddle() ? spot.other() : spot;
    }

    /** The way round a corner at {@code b}, with a bend that big if there's room for it. */
    private static List<float[]> arc(float[] a, float[] b, float[] c, float round) {
        float[] in = less(a, b);
        float[] out = less(c, b);
        float one = length(in);
        float two = length(out);
        if (one < 0.01F || two < 0.01F) {
            return List.of(b);
        }
        in = times(in, 1.0F / one);
        out = times(out, 1.0F / two);
        float cos = Mth.clamp(dot(in, out), -1.0F, 1.0F);
        double angle = Math.PI - Math.acos(cos); // how far it turns
        if (angle < 0.05) {
            return List.of(b);
        }
        // (It takes no more than under half of either piece.)
        float cut = Math.min(round * (float) Math.tan(angle / 2.0), 0.46F * Math.min(one, two));
        int n = Math.max(2, (int) Math.ceil(angle / 0.3));
        List<float[]> all = new ArrayList<>();
        // Round a circle that touches both.
        float r = cut / (float) Math.tan(angle / 2.0);
        float[] middle = unit(sum(in, out, 1.0F));
        float far = (float) Math.sqrt(r * r + cut * cut);
        float[] center = sum(b, middle, far);
        float[] from = less(sum(b, in, cut), center);
        float[] to = less(sum(b, out, cut), center);
        for (int i = 0; i <= n; i++) {
            float t = (float) i / n;
            double whole = Math.sin(angle);
            float p = whole < 1.0E-3 ? 1.0F - t : (float) (Math.sin((1.0 - t) * angle) / whole);
            float q = whole < 1.0E-3 ? t : (float) (Math.sin(t * angle) / whole);
            all.add(sum(sum(center, from, p), to, q));
        }
        return all;
    }

    // ---- sums ----

    static float[] sum(float[] a, float[] b, float by) {
        return new float[] {a[0] + b[0] * by, a[1] + b[1] * by, a[2] + b[2] * by};
    }

    static float[] less(float[] a, float[] b) {
        return sum(a, b, -1.0F);
    }

    static float[] times(float[] a, float by) {
        return new float[] {a[0] * by, a[1] * by, a[2] * by};
    }

    static float[] cross(float[] a, float[] b) {
        return new float[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    static float dot(float[] a, float[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static float length(float[] a) {
        return (float) Math.sqrt(dot(a, a));
    }

    static float[] unit(float[] a) {
        return times(a, 1.0F / Math.max(1.0E-6F, length(a)));
    }

    static float[] between(float[] a, float[] b, float t) {
        return sum(a, less(b, a), t);
    }

    private static float[] corner(float[] at, float u, float v) {
        return new float[] {at[0], at[1], at[2], u, v};
    }

    // ---- making one ----

    private static final class Maker {
        private final CageDesign design;
        private final CageRoom room;
        private final ShapeMaker m = new ShapeMaker();
        /** Which bone the metal's on: what's painted takes the part's paint. */
        private final int metal;

        private Maker(CageDesign design, CageRoom room) {
            this.design = design;
            this.room = room;
            this.metal = design.isPainted() ? BODY : TRIM;
        }

        private void all() {
            if (design.is(Pick.PADS)) {
                m.coveredIn(design.cover());
            }
            CageTest test = CageTest.of(design, room);
            List<Path> paths = paths(design, room);
            for (Path path : paths) {
                tube(metal, 0, m.patch("tube", ROUND, LONG, this::metal), pieces(path.line), path.half, path.half > 0.4F ? 10 : 8, true);
                pads(path);
                if (design.is(Pick.GUSSETS) && path.half >= design.half(false)) {
                    plates(path);
                }
            }
            beads(paths);
            feet(test);
            if (design.is(Pick.NETS)) {
                net(-1.0F);
                net(1.0F);
            }
        }

        private int metal(int x, int y) {
            float round = (x + 0.5F) / ROUND;
            float up = 0.5F + 0.5F * (float) Math.cos(round * 2.0 * Math.PI);
            return switch (design.get(Pick.FINISH)) {
                case Pick.PAINTED -> shade(PAINT, 0.985F + 0.03F * hash(x, y, 3));
                case Pick.CHROMED -> shade(up > 0.62F ? mix(0xAEBBCB, 0xFFFFFF, (up - 0.62F) * 2.4F) : up > 0.45F ? 0x3C434D : mix(0x59616C, 0xA9B2BE, up * 1.6F), 1.0F);
                // (Drawn tube has long, faint streaks down it.)
                default -> shade(design.metal().light, (0.72F + 0.2F * up) * (0.95F + 0.07F * hash(x, y / 14, 21) + 0.04F * hash(x, y, 22)));
            };
        }

        /** The same line with no piece longer than its picture. */
        private static List<float[]> pieces(List<float[]> line) {
            float most = LONG / FINE;
            List<float[]> out = new ArrayList<>();
            out.add(line.getFirst());
            for (int i = 1; i < line.size(); i++) {
                float[] a = line.get(i - 1);
                float[] b = line.get(i);
                int n = Math.max(1, (int) Math.ceil(length(less(b, a)) / most));
                for (int k = 1; k <= n; k++) {
                    out.add(between(a, b, (float) k / n));
                }
            }
            return out;
        }

        /** A tube along {@code line}. Its picture goes round it from the top, or, standing up, from the front. */
        private void tube(int bone, int flags, Patch patch, List<float[]> line, float r, int sides, boolean closed) {
            int n = line.size();
            float[][][] rings = new float[n][][];
            float[] side = null;
            float[][] ways = new float[n][];
            for (int i = 0; i < n; i++) {
                float[] way = unit(less(line.get(Math.min(n - 1, i + 1)), line.get(Math.max(0, i - 1))));
                ways[i] = way;
                float[] from = side != null ? side : Math.abs(way[1]) > 0.8F ? new float[] {0, 0, -1} : new float[] {0, 1, 0};
                side = unit(sum(from, way, -dot(from, way)));
                float[] other = cross(way, side);
                rings[i] = new float[sides][];
                for (int k = 0; k < sides; k++) {
                    double turn = 2.0 * Math.PI * k / sides;
                    rings[i][k] = sum(sum(line.get(i), side, r * (float) Math.cos(turn)), other, r * (float) Math.sin(turn));
                }
            }
            float at = 0.0F;
            for (int i = 0; i + 1 < n; i++) {
                float[] a = line.get(i);
                float[] b = line.get(i + 1);
                float far = length(less(b, a)) * FINE;
                at = at + far > patch.height ? 0.0F : at;
                float to = Math.min(patch.height, at + far);
                float[] way = unit(less(b, a));
                float[] up = Math.abs(way[1]) > 0.8F ? new float[] {0, 0, -1} : new float[] {0, 1, 0};
                up = unit(sum(up, way, -dot(up, way)));
                float[] over = cross(way, up);
                for (int k = 0; k < sides; k++) {
                    int next = (k + 1) % sides;
                    float[] out = unit(sum(sum(less(rings[i][k], a), less(rings[i][next], a), 1.0F), sum(less(rings[i + 1][k], b), less(rings[i + 1][next], b), 1.0F), 1.0F));
                    float middle = (float) (Math.atan2(dot(out, over), dot(out, up)) / (2.0 * Math.PI));
                    float u = (middle - (float) Math.floor(middle)) * patch.width;
                    float half = patch.width / (float) sides / 2.0F;
                    float u0 = Mth.clamp(u - half, 0.0F, patch.width);
                    float u1 = Mth.clamp(u + half, 0.0F, patch.width);
                    m.face(bone, flags, 0, patch, List.of(corner(rings[i][k], u0, at), corner(rings[i][next], u1, at), corner(rings[i + 1][next], u1, to), corner(rings[i + 1][k], u0, to)), out);
                }
                at = to;
            }
            for (int end = 0; end < 2 && closed; end++) {
                int i = end == 0 ? 0 : n - 1;
                List<float[]> corners = new ArrayList<>();
                for (int k = 0; k < sides; k++) {
                    corners.add(corner(rings[i][k], 1, 1));
                }
                m.face(bone, flags, 0, patch, corners, times(ways[i], end == 0 ? -1.0F : 1.0F));
            }
        }

        // ---- where they're welded ----

        /** A bead round the end of each bar that's welded to another, where it meets the outside of that. */
        private void beads(List<Path> paths) {
            Patch bead = m.patch("bead", ROUND, 3, (x, y) -> {
                float ripple = 0.8F + 0.3F * (x % 2) + 0.1F * hash(x, y, 31);
                return design.isPainted() ? shade(PAINT, 0.9F + 0.12F * (x % 2)) : shade(design.get(Pick.FINISH) == Pick.CHROMED ? 0xB8C2CF : 0x8D8F94, ripple);
            });
            // (What's bare has a bit of color either side, where it got hot.)
            Patch heat = design.get(Pick.FINISH) != Pick.BARE ? null : m.patch("heat", ROUND, 4, (x, y) -> {
                int[] tints = {0x4E5F96, 0x8A6A8C, 0xB08D57, design.metal().light};
                return shade(tints[Mth.clamp(y, 0, 3)], 0.78F + 0.14F * hash(x, y, 32));
            });
            for (Path path : paths) {
                for (int end = 0; end < 2; end++) {
                    float[] at = end == 0 ? path.line.getFirst() : path.line.getLast();
                    float[] next = end == 0 ? path.line.get(1) : path.line.get(path.line.size() - 2);
                    float[] way = unit(less(next, at));
                    float other = 0.0F;
                    for (Path one : paths) {
                        for (int i = 1; one != path && i < one.line.size(); i++) {
                            if (CageTest.far(one.line.get(i - 1), one.line.get(i), at) < 0.75F) {
                                other = Math.max(other, one.half);
                            }
                        }
                    }
                    if (other > 0.0F && length(less(next, at)) > other + 1.0F) {
                        float[] from = sum(at, way, other * 0.86F);
                        tube(metal, DETAIL, bead, List.of(from, sum(from, way, 0.26F)), path.half + 0.1F, 8, true);
                        if (heat != null) {
                            tube(TRIM, DETAIL, heat, List.of(sum(from, way, 0.26F), sum(from, way, 1.2F)), path.half + 0.015F, 8, false);
                        }
                    }
                }
            }
        }

        /** A plate under each foot, with a bolt in each corner. */
        private void feet(CageTest test) {
            Patch plate = m.patch("foot", 12, 12, (x, y) -> design.isPainted() ? shade(PAINT, 0.94F + 0.05F * hash(x, y, 33)) : shade(design.get(Pick.FINISH) == Pick.CHROMED ? 0xC9D2DD : design.metal().dark, 0.92F + 0.12F * hash(x, y, 34)));
            Patch bolt = m.patch("bolt", 4, 4, (x, y) -> shade(0xA9AEB6, 0.8F + 0.3F * hash(x, y, 35)));
            for (int i = 0; i < design.joints.size(); i++) {
                Joint joint = design.joints.get(i);
                for (int side = 0; side < (joint.isMiddle() ? 1 : 2); side++) {
                    if (!test.isFoot(i, side == 1)) {
                        continue;
                    }
                    float[] at = room.at(joint, side == 1);
                    boolean floor = at[1] < room.floor + 0.01F;
                    float half = 1.15F;
                    float thick = 0.24F;
                    if (floor) {
                        float x = Mth.clamp(at[0], -room.low + 1.4F, room.low - 1.4F);
                        box(metal, 0, plate, x - half, at[1], at[2] - half, x + half, at[1] + thick, at[2] + half);
                        for (int k = 0; k < 4; k++) {
                            float bx = x + (k % 2 == 0 ? -0.8F : 0.8F);
                            float bz = at[2] + (k < 2 ? -0.8F : 0.8F);
                            box(TRIM, DETAIL, bolt, bx - 0.17F, at[1] + thick, bz - 0.17F, bx + 0.17F, at[1] + thick + 0.18F, bz + 0.17F);
                        }
                    } else {
                        boolean back = joint.along() > CageRoom.HALF;
                        float z = at[2] + (back ? 0.1F : -0.1F);
                        float y = Math.max(at[1], room.floor + half);
                        float x = Mth.clamp(at[0], -room.low + 1.4F, room.low - 1.4F);
                        box(metal, 0, plate, x - half, y - half, z - thick / 2, x + half, y + half, z + thick / 2);
                        for (int k = 0; k < 4; k++) {
                            float bx = x + (k % 2 == 0 ? -0.8F : 0.8F);
                            float by = y + (k < 2 ? -0.8F : 0.8F);
                            float near = z + (back ? -1 : 1) * thick / 2;
                            float far = near + (back ? -0.18F : 0.18F);
                            box(TRIM, DETAIL, bolt, bx - 0.17F, by - 0.17F, Math.min(near, far), bx + 0.17F, by + 0.17F, Math.max(near, far));
                        }
                    }
                }
            }
        }

        private void box(int bone, int flags, Patch patch, float x0, float y0, float z0, float x1, float y1, float z1) {
            float[][] at = {{x0, y0, z0}, {x1, y1, z1}};
            for (int axis = 0; axis < 3; axis++) {
                int a = (axis + 1) % 3;
                int b = (axis + 2) % 3;
                for (int end = 0; end < 2; end++) {
                    List<float[]> corners = new ArrayList<>();
                    for (int k = 0; k < 4; k++) {
                        float[] corner = new float[3];
                        corner[axis] = at[end][axis];
                        corner[a] = at[k == 1 || k == 2 ? 1 : 0][a];
                        corner[b] = at[k >= 2 ? 1 : 0][b];
                        corners.add(corner(corner, Math.min(patch.width, (corner[a] - at[0][a]) * FINE), Math.min(patch.height, (corner[b] - at[0][b]) * FINE)));
                    }
                    float[] way = new float[3];
                    way[axis] = end == 0 ? -1 : 1;
                    m.face(bone, flags, 0, patch, corners, way);
                }
            }
        }

        // ---- what's on them ----

        /** A plate across the inside of each of its bends. */
        private void plates(Path path) {
            boolean drilled = design.get(Pick.GUSSETS) == Pick.DRILLED;
            Patch sheet = m.patch("gusset", 16, 16, (x, y) -> {
                // (A hole in the thick of it, and two small ones out along its arms.)
                boolean hole = drilled && (Math.hypot(x - 5.0, y - 5.0) < 2.3 || Math.hypot(x - 10.0, y - 3.4) < 1.3 || Math.hypot(x - 3.4, y - 10.0) < 1.3);
                return hole ? 0 : design.isPainted() ? shade(PAINT, 0.95F + 0.04F * hash(x, y, 36)) : shade(design.get(Pick.FINISH) == Pick.CHROMED ? 0xC9D2DD : design.metal().light, 0.8F + 0.12F * hash(x, y, 37));
            });
            List<float[]> straight = path.straight;
            for (int i = 1; i + 2 < straight.size(); i += 2) {
                float[] in = straight.get(i);
                float[] out = straight.get(i + 1);
                float[] before = unit(less(straight.get(i - 1), in));
                float[] after = unit(less(straight.get(i + 2), out));
                float turn = -dot(before, after); // (1 for straight on)
                if (turn > 0.86F || Math.min(length(less(straight.get(i - 1), in)), length(less(straight.get(i + 2), out))) < 1.0F) {
                    continue;
                }
                float[] a = sum(in, before, 1.0F);
                float[] b = sum(out, after, 1.0F);
                // (The corner itself, inside the tube.)
                float[] c = sum(between(in, out, 0.5F), unit(less(between(in, out, 0.5F), between(a, b, 0.5F))), 0.5F * length(less(between(in, out, 0.5F), between(a, b, 0.5F))));
                float[] way = unit(cross(less(a, c), less(b, c)));
                for (int face = -1; face <= 1; face += 2) {
                    float[] off = times(way, 0.09F * face);
                    m.face(metal, 0, 0, sheet, List.of(corner(sum(c, off, 1), 0, 0), corner(sum(a, off, 1), 15, 0), corner(sum(b, off, 1), 0, 15)), times(way, face));
                }
            }
        }

        /** Something soft round it: all along each straight piece, or only where somebody's head is near. */
        private void pads(Path path) {
            if (!design.is(Pick.PADS)) {
                return;
            }
            Patch hide = m.patch("pad", 24, LONG, (x, y) -> {
                float up = 0.5F + 0.5F * (float) Math.cos((x + 0.5F) / 24.0F * 2.0 * Math.PI);
                return shade(GREY, (0.84F + 0.18F * up) * (0.98F + 0.03F * hash(x, y, 38)) * (x == 11 || x == 13 ? 0.86F : 1.0F));
            }, (x, y) -> Sewn.at(x == 12 && y % 4 != 3 ? Sewn.THREAD : Sewn.MAIN, x - 12, y));
            boolean all = design.get(Pick.PADS) == Pick.ALL_OVER;
            for (int i = 0; i + 1 < path.straight.size(); i += 2) {
                float[] a = path.straight.get(i);
                float[] b = path.straight.get(i + 1);
                float long_ = length(less(b, a));
                float in = 0.9F / Math.max(1.0F, long_);
                float from = 1.0F;
                float to = 0.0F;
                if (all && long_ < 6.4F) {
                    continue;
                }
                if (all) {
                    // (Not down by the floor, where there's nobody to hit it.)
                    from = in;
                    to = 1.0F - in;
                    float low = Mth.lerp(0.45F, room.floor, room.belt);
                    if (a[1] < low && b[1] < low) {
                        continue;
                    }
                    if (Math.abs(b[1] - a[1]) > 0.01F) {
                        float t = Mth.clamp((low - a[1]) / (b[1] - a[1]), 0.0F, 1.0F);
                        from = a[1] < low ? Math.max(from, t) : from;
                        to = b[1] < low ? Math.min(to, t) : to;
                    }
                } else {
                    for (float t = in; t <= 1.0F - in; t += 0.5F / Math.max(1.0F, long_)) {
                        float[] at = between(a, b, t);
                        for (float[] head : room.heads()) {
                            if (length(less(at, head)) < 6.4F) {
                                from = Math.min(from, t);
                                to = Math.max(to, t);
                            }
                        }
                    }
                }
                if ((to - from) * long_ > 1.6F) {
                    tube(TRIM, 0, hide, pieces(List.of(between(a, b, from), between(a, b, to))), path.half + 0.46F, 10, true);
                }
            }
        }

        /** Webbing across the window beside whoever's in front, for their arms. */
        private void net(float side) {
            int rgb = design.get(Pick.NET_COLOR);
            Patch web = m.patch("net", 22, 42, (x, y) -> {
                boolean edge = x < 2 || x > 19 || y < 2 || y > 39;
                boolean strap = x % 5 < 2 || y % 5 < 2;
                return !edge && !strap ? 0 : shade(edge ? 0x1D1E22 : rgb, (x % 5 < 2 && y % 5 < 2 ? 1.08F : 0.94F) * (0.94F + 0.1F * hash(x, y, 39)));
            });
            float low = room.belt + 0.5F;
            float high = room.top - 0.5F;
            float back = room.middle - 0.8F;
            float wide = Math.min(5.2F, back - room.front(high) - 1.0F);
            float[][] at = {{side * (room.outer(low) + 0.1F), low, back - wide}, {side * (room.outer(low) + 0.1F), low, back}, {side * (room.outer(high) + 0.1F), high, back}, {side * (room.outer(high) + 0.1F), high, back - wide}};
            for (int face = -1; face <= 1; face += 2) {
                float off = 0.02F * face;
                m.face(TRIM, 0, 0, web, List.of(corner(new float[] {at[0][0] + off, at[0][1], at[0][2]}, 0, 42), corner(new float[] {at[1][0] + off, at[1][1], at[1][2]}, 22, 42),
                        corner(new float[] {at[2][0] + off, at[2][1], at[2][2]}, 22, 0), corner(new float[] {at[3][0] + off, at[3][1], at[3][2]}, 0, 0)), face, 0, 0);
            }
        }
    }
}
