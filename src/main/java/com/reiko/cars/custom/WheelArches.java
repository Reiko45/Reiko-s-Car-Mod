package com.reiko.cars.custom;

import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.custom.Layout.Piece;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Cuts arches in a car's body for the wheels of more axles than it was made for ({@link AxleRoom}): right through whatever there is of its sides
 * there, with the edge turned in, and a well behind each to keep what the wheel throws up out of the car. Fenders that go over the back
 * wheels go over those as well.
 *
 * <p>It's done to each panel where it is on the car, after any bending, so it's no matter whose body it is or how long it's been made.
 */
final class WheelArches {
    /** In how many straight pieces an arch goes round. */
    private static final int STEPS = 12;
    /** How far in its edge is turned. */
    private static final float LIP = 0.7F;
    private static final float NEAR = 1.0E-3F;
    private static final int KEPT = 400;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);

    /** The opening for one pair of wheels: how far back its middle is, how high, and how big it is round. It's open all the way down. */
    private record Arch(float z, float y, float r) {
        @Override
        public String toString() {
            return Math.round(z * 100.0F) + "," + Math.round(y * 100.0F) + "," + Math.round(r * 100.0F);
        }

        /** Whether anything between {@code from} and {@code to} could be in it. */
        boolean near(float from, float to) {
            return to > z - r && from < z + r;
        }

        /** The planes round it, {how much of y, how much of z, how far out}: what's inside all of them is in it. */
        float[][] planes() {
            float[][] out = new float[STEPS + 2][];
            out[0] = new float[] {0.0F, 1.0F, z + r};
            out[1] = new float[] {0.0F, -1.0F, r - z};
            float reach = r * (float) Math.cos(Math.PI / STEPS / 2.0);
            for (int i = 0; i < STEPS; i++) {
                double way = Math.PI * (i + 0.5) / STEPS;
                float up = (float) Math.sin(way);
                float back = (float) Math.cos(way);
                out[i + 2] = new float[] {up, back, reach + up * y + back * z};
            }
            return out;
        }
    }

    private WheelArches() {
    }

    /** What's on {@code layout}, with arches in it for its extra axles. */
    static List<Piece> cut(Layout layout, List<Piece> pieces) {
        FrameKind frame = layout.frame;
        AxleRoom room = AxleRoom.of(frame);
        if (!room.hasArches()) {
            return pieces;
        }
        List<Arch> extra = new ArrayList<>();
        for (int i = 0; i < AxleRoom.MOST; i++) {
            if (!Float.isNaN(layout.extraAxle(i))) {
                extra.add(new Arch(layout.extraAxle(i), room.middle, room.arch));
            }
        }
        List<Arch> all = new ArrayList<>(extra);
        for (Place rim : frame.places(PartSlot.RIM_RL.id())) {
            all.add(new Arch(rim.z(), room.middle, room.arch));
        }
        List<Piece> out = new ArrayList<>();
        for (Piece piece : pieces) {
            out.add(isPanel(piece) ? cut(piece, extra, room.inside, piece.slot == null || piece.slot.kind != PartKind.SEATS) : piece);
            if (piece.slot == PartSlot.FENDERS && piece.mesh.part.endsWith("_rear")) {
                for (Arch arch : extra) {
                    Piece over = piece.moved(0.0F, 0.0F, arch.z - frame.places(PartSlot.RIM_RL.id()).getFirst().z());
                    out.add(cut(over, all.stream().filter(other -> other != arch).toList(), room.inside, false));
                }
            }
        }
        float outer = Math.min(frame.width - 0.35F, frame.rearTrack + frame.rearWheel * 0.4F);
        for (int i = 0; i < AxleRoom.MOST; i++) {
            float z = layout.extraAxle(i);
            if (!Float.isNaN(z) && outer > room.inside + 1.0F) {
                PartSlot slot = PartSlot.EXTRA_AXLES.get(i);
                Arch arch = new Arch(z, room.middle, room.arch);
                if (!layout.build.has(PartSlot.REAR_BODY) && pieces.stream().noneMatch(piece -> piece.slot != null && piece.slot.kind != PartKind.SEATS && isPanel(piece) && cut(piece, List.of(arch), room.inside, true) != piece)) {
                    continue; // (there's nothing over it yet for a well to be in)
                }
                Piece well = Layout.piece(slot, layout.build.get(slot), well(room.arch, room.inside, outer), new Place("one", 0.0F, room.middle, z, false, false), Layout.Rides.BODY);
                out.add(cut(well, all.stream().filter(other -> !other.toString().equals(arch.toString())).toList(), room.inside - 1.0F, false));
            }
        }
        return out;
    }

    /** Whether it's part of the car's skin, or what that hangs on: what's cut for a wheel to go through. */
    private static boolean isPanel(Piece piece) {
        if (piece.rides != Layout.Rides.BODY || piece.wheel >= 0) {
            return false;
        }
        return piece.slot == null || switch (piece.slot.kind) {
            case EXHAUST_TIPS, MIRRORS, ROOF_EXTRA, STOP_ARM -> false;
            case HULL, COUNTER, SEATS -> true; // (a seat that's as wide as the car goes up against the well)
            default -> piece.slot.kind.group == PartKind.Group.EXTERIOR || piece.slot.isShop();
        };
    }

    /** {@code piece} without what's in any of {@code arches}, further out than {@code inside}; with its edge {@code turned} in, for metal. */
    private static Piece cut(Piece piece, List<Arch> arches, float inside, boolean turned) {
        float[] low = piece.raw(piece.mesh.min[0], piece.mesh.min[1], piece.mesh.min[2]);
        float[] high = piece.raw(piece.mesh.max[0], piece.mesh.max[1], piece.mesh.max[2]);
        List<Arch> on = arches.stream().filter(arch -> arch.near(Math.min(low[2], high[2]), Math.max(low[2], high[2])) && Math.min(low[1], high[1]) < arch.y + arch.r).toList();
        if (on.isEmpty() || Math.max(Math.abs(low[0]), Math.abs(high[0])) < inside) {
            return piece;
        }
        String name = piece.mesh.key() + "^" + piece.where() + "/" + on + "/" + Math.round(inside * 100.0F) + turned;
        PartMesh made;
        synchronized (MADE) {
            made = MADE.get(name);
        }
        if (made == null) {
            made = make(piece, on, inside, turned, name);
            synchronized (MADE) {
                MADE.put(name, made);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
        }
        return made == piece.mesh ? piece : piece.shaped(made);
    }

    /** A corner of a face that's being cut: where it is on the part (x, y, z), and on its picture (u, v). */
    private static float[] between(float[] a, float[] b, float t) {
        float[] out = new float[a.length];
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] + (b[i] - a[i]) * t;
        }
        return out;
    }

    private static PartMesh make(Piece piece, List<Arch> arches, float inside, boolean turned, String name) {
        PartMesh mesh = piece.mesh;
        PartMesh.Maker maker = new PartMesh.Maker(mesh);
        boolean any = false;
        for (int face = 0; face < mesh.faces; face++) {
            List<float[]> whole = new ArrayList<>(4);
            for (int c = 0; c < 4; c++) {
                int i = face * 12 + c * 3;
                float[] at = {mesh.corners[i], mesh.corners[i + 1], mesh.corners[i + 2], mesh.uvs[face * 8 + c * 2], mesh.uvs[face * 8 + c * 2 + 1]};
                if (whole.isEmpty() || !same(whole.getLast(), at) && !(c == 3 && same(whole.getFirst(), at))) {
                    whole.add(at);
                }
            }
            List<List<float[]>> left = new ArrayList<>(List.of(whole));
            boolean hit = false;
            for (Arch arch : arches) {
                float[][] planes = arch.planes();
                for (int side = -1; side <= 1; side += 2) {
                    List<List<float[]>> next = new ArrayList<>();
                    for (List<float[]> bit : left) {
                        List<float[]> gone = take(piece, bit, planes, side, inside, next);
                        if (gone != null) {
                            hit = true;
                            if (turned && piece.normalX(face) * side > 0.35F) {
                                turn(piece, face, gone, planes, side, maker);
                            }
                        }
                    }
                    left = next;
                }
            }
            any |= hit;
            for (List<float[]> bit : left) {
                emit(maker, mesh, face, bit, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
        return any ? maker.make(mesh.plate, name) : mesh;
    }

    private static boolean same(float[] a, float[] b) {
        return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) + Math.abs(a[2] - b[2]) < NEAR;
    }

    /** Takes what's inside all of {@code planes}, on one {@code side} of the car, out of {@code bit}, and gives that back, or null if there's nothing; what's left goes in {@code out}. */
    @Nullable
    private static List<float[]> take(Piece piece, List<float[]> bit, float[][] planes, int side, float inside, List<List<float[]>> out) {
        List<List<float[]>> cuts = new ArrayList<>();
        List<float[]> rest = bit;
        for (int p = -1; p < planes.length; p++) {
            float[] over = new float[rest.size()];
            boolean in = false;
            boolean past = false;
            for (int i = 0; i < over.length; i++) {
                over[i] = over(piece, rest.get(i), p < 0 ? null : planes[p], side, inside);
                in |= over[i] < -NEAR;
                past |= over[i] > NEAR;
            }
            if (!in) { // none of it's in there at all
                out.add(bit);
                return null;
            }
            if (!past) {
                continue;
            }
            List<float[]> kept = new ArrayList<>();
            List<float[]> off = new ArrayList<>();
            for (int i = 0; i < over.length; i++) {
                int j = (i + 1) % over.length;
                if (over[i] <= NEAR) {
                    kept.add(rest.get(i));
                }
                if (over[i] >= -NEAR) {
                    off.add(rest.get(i));
                }
                if (over[i] > NEAR && over[j] < -NEAR || over[i] < -NEAR && over[j] > NEAR) {
                    float[] at = between(rest.get(i), rest.get(j), over[i] / (over[i] - over[j]));
                    kept.add(at);
                    off.add(at);
                }
            }
            if (off.size() > 2) {
                cuts.add(off);
            }
            rest = kept;
        }
        if (rest.size() < 3) {
            out.add(bit);
            return null;
        }
        out.addAll(cuts);
        return rest;
    }

    /** How far past a plane of an arch a corner of a face is (or, for no plane, how much nearer the car's middle than its wells). */
    private static float over(Piece piece, float[] at, @Nullable float[] plane, int side, float inside) {
        float[] on = piece.raw(at[0], at[1], at[2]);
        return plane == null ? inside - on[0] * side : plane[0] * on[1] + plane[1] * on[2] - plane[2];
    }

    /** Turns in the edge of the hole that {@code gone} came out of. */
    private static void turn(Piece piece, int face, List<float[]> gone, float[][] planes, int side, PartMesh.Maker maker) {
        float way = -side * LIP * (piece.raw(1.0F, 0.0F, 0.0F)[0] - piece.raw(0.0F, 0.0F, 0.0F)[0]);
        for (int i = 0; i < gone.size(); i++) {
            float[] a = gone.get(i);
            float[] b = gone.get((i + 1) % gone.size());
            for (float[] plane : planes) {
                if (Math.abs(over(piece, a, plane, side, 0.0F)) < NEAR * 4.0F && Math.abs(over(piece, b, plane, side, 0.0F)) < NEAR * 4.0F && !same(a, b)) {
                    float[] in = {b[0] + way, b[1], b[2], b[3], b[4]};
                    float[] back = {a[0] + way, a[1], a[2], a[3], a[4]};
                    float flip = piece.raw(0.0F, 0.0F, 1.0F)[2] < piece.raw(0.0F, 0.0F, 0.0F)[2] ? -1.0F : 1.0F;
                    emit(maker, piece.mesh, face, List.of(a, b, in, back), 0.0F, -plane[0], -plane[1] * flip);
                    break;
                }
            }
        }
    }

    /** Adds a flat shape with any number of corners to the part, in as many faces as it takes. */
    private static void emit(PartMesh.Maker maker, PartMesh mesh, int face, List<float[]> bit, float nx, float ny, float nz) {
        for (int i = 1; i + 1 < bit.size(); i += 2) {
            float[][] corners = {bit.getFirst(), bit.get(i), bit.get(i + 1), bit.get(Math.min(i + 2, bit.size() - 1))};
            for (float[] at : corners) {
                maker.corner(new float[] {at[0], at[1], at[2]}, at[3], at[4]);
            }
            maker.face(mesh, face, nx, ny, nz);
        }
    }

    // ---------------------------------------------------------------- what's behind an arch

    private static final int SHEET = 32;
    private static final Map<String, PartMesh> WELLS = new java.util.concurrent.ConcurrentHashMap<>();

    /** Both sides' wells for an arch {@code r} round, from {@code inside} out to {@code outer}; about the middle of the axle. */
    private static PartMesh well(float r, float inside, float outer) {
        String model = Math.round(r * 100.0F) + "_" + Math.round(inside * 100.0F) + "_" + Math.round(outer * 100.0F);
        return WELLS.computeIfAbsent(model, key -> {
            float round = r - 0.12F;
            List<float[]> quads = new ArrayList<>();
            List<float[]> ways = new ArrayList<>();
            for (int side = -1; side <= 1; side += 2) {
                float a = side * inside;
                float b = side * outer;
                for (int i = 0; i < STEPS; i++) {
                    double from = Math.PI * i / STEPS;
                    double to = Math.PI * (i + 1) / STEPS;
                    float y0 = round * (float) Math.sin(from);
                    float z0 = round * (float) Math.cos(from);
                    float y1 = round * (float) Math.sin(to);
                    float z1 = round * (float) Math.cos(to);
                    float up = (float) Math.sin((from + to) / 2.0);
                    float back = (float) Math.cos((from + to) / 2.0);
                    // Its inside, and its outside, that's seen from in the car; and the wall at the end of it.
                    for (int way = -1; way <= 1; way += 2) {
                        quads.add(new float[] {a, y0, z0, b, y0, z0, b, y1, z1, a, y1, z1});
                        ways.add(new float[] {0.0F, way * up, way * back});
                    }
                    for (int way = -1; way <= 1; way += 2) {
                        quads.add(new float[] {a, 0.0F, z0, a, y0, z0, a, y1, z1, a, 0.0F, z1});
                        ways.add(new float[] {way, 0.0F, 0.0F});
                    }
                }
                for (int end = -1; end <= 1; end += 2) { // straight down from its ends
                    for (int way = -1; way <= 1; way += 2) {
                        quads.add(new float[] {a, 0.0F, end * round, b, 0.0F, end * round, b, -r * 0.3F, end * round, a, -r * 0.3F, end * round});
                        ways.add(new float[] {0.0F, 0.0F, way});
                    }
                }
            }
            int faces = quads.size();
            float[] corners = new float[faces * 12];
            float[] normals = new float[faces * 3];
            float[] uvs = new float[faces * 8];
            byte[] bones = new byte[faces];
            java.util.Arrays.fill(bones, (byte) PartMesh.TRIM);
            for (int face = 0; face < faces; face++) {
                System.arraycopy(quads.get(face), 0, corners, face * 12, 12);
                System.arraycopy(ways.get(face), 0, normals, face * 3, 3);
                for (int c = 0; c < 4; c++) {
                    uvs[face * 8 + c * 2] = c == 0 || c == 3 ? 2.0F : SHEET - 2.0F;
                    uvs[face * 8 + c * 2 + 1] = (face % 6) * 4.0F + (c < 2 ? 1.0F : 5.0F);
                }
            }
            return PartMesh.made("axle_well", model, SHEET, SHEET, corners, normals, uvs, bones, new byte[faces], WheelArches::liner);
        });
    }

    /** A well's picture: black liner, with a little of the road on it. */
    private static int[] liner() {
        int[] out = new int[SHEET * SHEET];
        java.util.Random random = new java.util.Random(5L);
        for (int i = 0; i < out.length; i++) {
            int at = 30 + random.nextInt(9) + (i / SHEET % 8 == 0 ? 7 : 0);
            int dust = random.nextInt(14) == 0 ? 10 : 0;
            out[i] = 0xFF000000 | at + 2 << 16 | at + dust / 2 << 8 | at + dust; // (ABGR)
        }
        return out;
    }
}
