package com.reiko.cars.custom;

import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.custom.FrameKind.Place;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What goes on a motorcycle's frame of somebody's own design (see {@link FrameDesign}): the ordinary parts of the one it started from,
 * each drawn out, turned or moved to where its {@link BikeStance} has what it's bolted to. Wheels and what goes round them stay round,
 * springs and chains stay straight, and a tank's as long as the backbone it's on.
 *
 * <p>As {@link Shell} does for cars, it makes a {@link FrameKind} like any other, whose places know how to bend what goes on them.
 */
public final class BikeShell {
    public final FrameDesign design;
    public final BikeStance stance;
    /** The ordinary frame it started from. */
    final FrameKind base;
    FrameKind kind;
    com.reiko.cars.chassis.FrameTest test;

    BikeShell(FrameDesign design) {
        this.design = design;
        this.stance = design.stance;
        this.base = FrameKind.of(stance.type);
    }

    /** How something's made to fit. */
    enum Way {
        /** The frame itself, which isn't stretched out of anything. */
        FRAME,
        /** Between what's low down, the engine and the axles, and what's up high, the steering head and the seat. */
        FIELD,
        /** Along the backbone; along the seat; round the back wheel, and off the end of the seat; and only moved with that, or with the back wheel. */
        TANK, SEAT, TAIL, BEHIND, BESIDE,
        /** From one sprocket to the other, from the pivot to the back axle, and down to the ground. */
        CHAIN, ARM, STAND,
        /** Up the fork, and round the front wheel. */
        FORK, FENDER
    }

    /** What a place does to what goes there, which was made to go on {@code was}. */
    private record Bend(BikeShell shell, BikeStance was, Way way) implements FrameKind.Bend {
        @Override
        public PartMesh of(PartMesh mesh) {
            return way == Way.FRAME ? shell.frame("") : shell.bent.computeIfAbsent(new Bent(mesh, was, way), key -> shell.make(mesh, was, way));
        }

        @Override
        public float[] point(float x, float y, float z) {
            float[] at = {x, y, z};
            if (way != Way.FRAME) {
                shell.warp(was, way, null).move(at);
            }
            return at;
        }
    }

    private record Bent(PartMesh mesh, BikeStance was, Way way) {
    }

    /** Where each point goes. */
    private interface Move {
        void move(float[] at);
    }

    private final Map<Bent, PartMesh> bent = new ConcurrentHashMap<>();

    // ---------------------------------------------------------------- where each point of a part goes

    private static float smooth(float t) {
        t = Math.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private static float along(float[] from, float[] to, float at) {
        int last = from.length - 1;
        if (at <= from[0]) {
            return to[0] + at - from[0];
        }
        if (at >= from[last]) {
            return to[last] + at - from[last];
        }
        int i = 1;
        while (at > from[i]) {
            i++;
        }
        return to[i - 1] + (to[i] - to[i - 1]) * (at - from[i - 1]) / Math.max(1.0E-3F, from[i] - from[i - 1]);
    }

    /** How far back what's low down is, and how high; and the same of what's up high. */
    private record Lines(float[] lowZ, float[] lowY, float[] highZ, float[] highY) {
        static Lines of(BikeStance of) {
            float[] face = of.face();
            float end = Math.max(of.seatTo + 0.5F, of.rearAxle + of.rear.radius());
            return new Lines(new float[] {of.frontAxle, of.down, of.gz, of.pivotZ, of.rearAxle}, new float[] {of.front.radius(), of.gy, of.gy, of.gy, of.rear.radius()},
                    new float[] {face[1], of.backZ, of.seatFrom, of.seatTo, end}, new float[] {face[0], of.backY, of.spineAt(Math.min(of.seatFrom, of.spineZ)), of.pan(of.seatTo), of.pan(of.seatTo)});
        }
    }

    /** How near what's low down and what's up high something has to be to stay as it was made. */
    private static final float LOW = 2.6F;
    private static final float HIGH = 1.6F;

    /** Takes {@code at}, somewhere on the frame of one that stands as {@code was}, to where that is on one that stands as {@code stance}. */
    public static void carry(BikeStance was, BikeStance stance, float[] at) {
        field(was, stance).move(at);
    }

    private Move field(BikeStance was) {
        return field(was, stance);
    }

    private static Move field(BikeStance was, BikeStance stance) {
        Lines from = Lines.of(was);
        Lines to = Lines.of(stance);
        float wider = (stance.rear.width() - was.rear.width()) / 2.0F;
        return at -> {
            float low = along(from.lowZ, from.lowY, at[2]) + LOW;
            float high = Math.max(low + 0.5F, along(from.highZ, from.highY, at[2]) - HIGH);
            float t = Math.clamp((at[1] - low) / (high - low), 0.0F, 1.0F);
            float z = along(from.lowZ, to.lowZ, at[2]) * (1.0F - t) + along(from.highZ, to.highZ, at[2]) * t;
            float up = at[1] - low;
            // (By how far along each line it is, not by where that's gone: a line's ends are at the same share of both.)
            float lowTo = along(from.lowZ, to.lowY, at[2]) + LOW;
            float highTo = Math.max(lowTo + 0.5F, along(from.highZ, to.highY, at[2]) - HIGH);
            at[0] += Math.signum(at[0]) * wider * smooth((Math.abs(at[0]) - 0.8F) / 0.8F) * smooth((at[2] - was.pivotZ) / Math.max(1.0F, was.rearAxle - was.pivotZ - 1.0F));
            at[1] = up <= 0.0F ? lowTo + up : t >= 1.0F ? highTo + at[1] - high : lowTo + (highTo - lowTo) * t;
            at[2] = z;
        };
    }

    /** Lines that go through given points only: before the first and after the last, as high as those are. */
    private static float level(float[] from, float[] to, float at) {
        return at <= from[0] ? to[0] : at >= from[from.length - 1] ? to[to.length - 1] : along(from, to, at);
    }

    private Move seat(BikeStance was) {
        float[] from = {was.seatFrom, was.seatTo};
        float[] to = {stance.seatFrom, stance.seatTo};
        return at -> {
            float z = along(from, to, at[2]);
            at[1] += stance.pan(Math.min(z, stance.seatTo + 1.0F)) - was.pan(Math.min(at[2], was.seatTo + 1.0F));
            at[2] = z;
        };
    }

    /** How much smaller than usual a tank as long as this is: a short one's low and narrow as well. */
    private static float small(float long_) {
        return Math.clamp(long_ / 9.0F, 0.62F, 1.12F);
    }

    private Move tank(BikeStance was) {
        float a = (float) Math.atan2(was.spineY - was.backY, was.spineZ - was.backZ);
        float b = (float) Math.atan2(stance.spineY - stance.backY, stance.spineZ - stance.backZ);
        float k = small(stance.tank()) / small(was.tank());
        float[] from = {0.8F, 0.8F + was.tank()};
        float[] to = {0.8F, 0.8F + stance.tank()};
        return at -> {
            float y = at[1] - was.backY;
            float z = at[2] - was.backZ;
            float s = along(from, to, z * (float) Math.cos(a) + y * (float) Math.sin(a));
            float up = (y * (float) Math.cos(a) - z * (float) Math.sin(a)) * k;
            at[0] *= k;
            at[1] = stance.backY + s * (float) Math.sin(b) + up * (float) Math.cos(b);
            at[2] = stance.backZ + s * (float) Math.cos(b) - up * (float) Math.sin(b);
        };
    }

    /** How far out a back fender is to be clear of the wheel, on its springs or without. */
    private static float gap(BikeStance of) {
        return of.rear.radius() + (of.hard ? 0.75F : of.style().equals("dirt") ? 2.2F : 1.7F);
    }

    private Move tail(BikeStance was) {
        Move seat = seat(was);
        float gap = gap(was);
        float gapTo = gap(stance);
        float wide = (stance.rear.width() + 1.0F) / (was.rear.width() + 1.0F);
        return at -> {
            float y = at[1] - was.rear.radius();
            float z = at[2] - was.rearAxle;
            float r = (float) Math.hypot(y, z);
            float off = smooth((r - gap - 1.8F) / 2.2F);
            float to = r > gap - 0.8F ? gapTo + r - gap : r * gapTo / gap;
            float[] other = at.clone();
            seat.move(other);
            float k = r < 0.01F ? 1.0F : to / r;
            at[0] *= 1.0F + (wide - 1.0F) * (1.0F - off);
            at[1] = (stance.rear.radius() + y * k) * (1.0F - off) + other[1] * off;
            at[2] = (stance.rearAxle + z * k) * (1.0F - off) + other[2] * off;
        };
    }

    private Move behind(BikeStance was) {
        float up = stance.pan(stance.seatTo) - was.pan(was.seatTo);
        float back = stance.seatTo - was.seatTo;
        return at -> {
            at[1] += up;
            at[2] += back;
        };
    }

    private Move beside(BikeStance was) {
        float up = Math.max(stance.pan(stance.seatTo) - was.pan(was.seatTo), stance.rear.radius() - was.rear.radius());
        float back = stance.rearAxle - was.rearAxle;
        float out = (stance.rear.width() - was.rear.width()) / 2.0F;
        return at -> {
            at[0] += out * Math.clamp(at[0] / 2.0F, -1.0F, 1.0F);
            at[1] += up;
            at[2] += back;
        };
    }

    private Move chain(BikeStance was) {
        // (Round each sprocket it's as it was; what's straight between them still is.)
        float from = was.gz + 2.2F + 1.2F;
        float to = was.rearAxle - 2.6F;
        return at -> {
            float t = Math.clamp((at[2] - from) / Math.max(0.5F, to - from), 0.0F, 1.0F);
            at[1] += (stance.gy - was.gy) * (1.0F - t) + (stance.rear.radius() - was.rear.radius()) * t;
            at[2] += (stance.gz - was.gz) * (1.0F - t) + (stance.rearAxle - was.rearAxle) * t;
        };
    }

    /** How high a spring in the middle goes, over the swingarm's pivot. */
    private static float[] spring(BikeStance of, boolean twin) {
        if (twin) {
            float z = of.rearAxle - 3.2F;
            return new float[] {of.pan(Math.min(z, of.seatTo - 1.0F)) - 0.9F, z};
        }
        return new float[] {Math.min(of.pan(of.pivotZ) - 1.2F, of.pivotY + 6.2F), of.pivotZ - 1.4F};
    }

    /** Where the top of what springs its back wheel is bolted on: how far out, how high and how far back. Which of the two sorts it has isn't up to the frame, so it's got both. */
    public float[] springTop(boolean twin) {
        return top(stance, twin);
    }

    /** The same on any motorcycle. */
    static float[] top(BikeStance of, boolean twin) {
        float[] at = spring(of, twin);
        return new float[] {twin ? 2.4F : 0.0F, at[0], at[1]};
    }

    private Move arm(BikeStance was, boolean twin) {
        double a = Math.atan2(was.rear.radius() - was.pivotY, was.rearAxle - was.pivotZ);
        double b = Math.atan2(stance.rear.radius() - stance.pivotY, stance.rearAxle - stance.pivotZ);
        float long_ = (float) Math.hypot(was.rear.radius() - was.pivotY, was.rearAxle - was.pivotZ);
        float to = (float) Math.hypot(stance.rear.radius() - stance.pivotY, stance.rearAxle - stance.pivotZ);
        float[] fromS = {1.0F, long_ - 2.0F};
        float[] toS = {1.0F, to - 2.0F};
        float[] top = spring(was, twin);
        float[] topTo = spring(stance, twin);
        float high = (float) ((top[0] - was.pivotY) * Math.cos(a) - (top[1] - was.pivotZ) * Math.sin(a));
        float wider = (stance.rear.width() - was.rear.width()) / 2.0F;
        return at -> {
            float y = at[1] - was.pivotY;
            float z = at[2] - was.pivotZ;
            float s = along(fromS, toS, (float) (z * Math.cos(a) + y * Math.sin(a)));
            float q = (float) (y * Math.cos(a) - z * Math.sin(a));
            float up = Math.clamp((q - 1.2F) / Math.max(1.0F, high - 1.2F), 0.0F, 1.0F);
            at[0] += Math.signum(at[0]) * wider * smooth((Math.abs(at[0]) - 0.6F) / 0.8F) * Math.clamp((s - 1.5F) / Math.max(1.0F, to - 4.0F), 0.0F, 1.0F) * (1.0F - up);
            float ay = stance.pivotY + (float) (s * Math.sin(b) + q * Math.cos(b));
            float az = stance.pivotZ + (float) (s * Math.cos(b) - q * Math.sin(b));
            at[1] = ay * (1.0F - up) + (at[1] - top[0] + topTo[0]) * up;
            at[2] = az * (1.0F - up) + (at[2] - top[1] + topTo[1]) * up;
        };
    }

    private Move stand(BikeStance was) {
        return at -> {
            at[1] = at[1] < was.gy ? at[1] * stance.gy / was.gy : at[1] + stance.gy - was.gy;
            at[2] += stance.gz - was.gz;
        };
    }

    /** Up the fork, from its axle. {@code more} is how much longer than others this one is. */
    private Move fork(BikeStance was, float more) {
        float[] from = {1.6F, was.neck + more - 0.6F};
        float[] to = {1.6F, stance.neck + more - 0.6F};
        return at -> at[1] = along(from, to, at[1]);
    }

    /** Round the front wheel, or up under the clamps. */
    private Move fender(BikeStance was, boolean high) {
        float up = Math.max(stance.neck - 1.5F, stance.front.radius() + 1.3F) - Math.max(was.neck - 1.5F, was.front.radius() + 1.3F);
        float k = (stance.front.radius() + 0.9F) / (was.front.radius() + 0.9F);
        return at -> {
            at[1] = high ? at[1] + up : at[1] * k;
            at[2] *= high ? 1.0F : k;
        };
    }

    private Move warp(BikeStance was, Way way, @org.jetbrains.annotations.Nullable PartMesh mesh) {
        String part = mesh == null ? "" : mesh.part;
        return switch (way) {
            case TANK -> tank(was);
            case SEAT -> seat(was);
            case TAIL -> tail(was);
            case BEHIND -> behind(was);
            case BESIDE -> mesh != null && mesh.max[0] < 3.6F ? behind(was) : beside(was);
            case CHAIN -> chain(was);
            case ARM -> arm(was, part.endsWith("twin_shock") || part.endsWith("_dual"));
            case STAND -> stand(was);
            case FORK -> fork(was, mesh == null ? 0.0F : longer(part));
            case FENDER -> fender(was, mesh != null && mesh.min[1] > was.front.radius() - 1.0F);
            default -> field(was);
        };
    }

    private static float longer(String part) {
        int mark = part.indexOf('#'); // (somebody's own is as long as they made it)
        CustomPart is = CustomParts.byId(mark < 0 ? part : part.substring(0, mark));
        return is == null ? 0.0F : (mark < 0 ? is : is.with(PartDesign.of(part.substring(mark + 1)))).stat("long");
    }

    // ---------------------------------------------------------------- making it that shape

    /** How far off a face can be before it's worth making two of it, in pixels. */
    private static final float NEAR = 0.05F;

    private PartMesh make(PartMesh mesh, BikeStance was, Way way) {
        Move move = warp(was, way, mesh);
        PartMesh.Maker out = new PartMesh.Maker(mesh);
        for (int face = 0; face < mesh.faces; face++) {
            float[][] corners = new float[4][];
            for (int i = 0; i < 4; i++) {
                int c = face * 12 + i * 3;
                corners[i] = new float[] {mesh.corners[c], mesh.corners[c + 1], mesh.corners[c + 2], mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]};
            }
            face(out, mesh, face, corners, move, 0);
        }
        float[] plate = mesh.plate;
        if (plate != null) {
            float[] at = {0.0F, plate[0], plate[1]};
            move.move(at);
            plate = new float[] {at[1], at[2], plate[2], plate[3]};
        }
        return out.make(plate, mesh.toString()).like(mesh);
    }

    private static float[] between(float[] a, float[] b) {
        float[] out = new float[a.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = (a[i] + b[i]) / 2.0F;
        }
        return out;
    }

    private static float[] moved(Move move, float[] at) {
        float[] out = {at[0], at[1], at[2]};
        move.move(out);
        return out;
    }

    /** One face, or if it's bent on the way, the two halves of it. */
    private static void face(PartMesh.Maker out, PartMesh mesh, int face, float[][] corners, Move move, int deep) {
        float[][] to = new float[4][];
        for (int i = 0; i < 4; i++) {
            to[i] = moved(move, corners[i]);
        }
        if (deep < 5) {
            float ways = Math.max(off(move, corners, to, 0), off(move, corners, to, 2));
            float other = Math.max(off(move, corners, to, 1), off(move, corners, to, 3));
            if (Math.max(ways, other) > NEAR) {
                // (Across whichever way it's bent more.)
                int k = ways >= other ? 0 : 1;
                float[] p = between(corners[k], corners[k + 1]);
                float[] q = between(corners[k + 2], corners[(k + 3) % 4]);
                face(out, mesh, face, k == 0 ? new float[][] {corners[0], p, q, corners[3]} : new float[][] {corners[0], corners[1], p, q}, move, deep + 1);
                face(out, mesh, face, k == 0 ? new float[][] {p, corners[1], corners[2], q} : new float[][] {q, p, corners[2], corners[3]}, move, deep + 1);
                return;
            }
        }
        for (int i = 0; i < 4; i++) {
            out.corner(to[i], corners[i][3], corners[i][4]);
        }
        out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
    }

    /** How far off its edge from corner {@code i} the middle of that goes. */
    private static float off(Move move, float[][] corners, float[][] to, int i) {
        int j = (i + 1) % 4;
        float most = 0.0F;
        for (float t = 0.25F; t < 0.8F; t += 0.25F) {
            float[] at = new float[3];
            for (int k = 0; k < 3; k++) {
                at[k] = corners[i][k] + (corners[j][k] - corners[i][k]) * t;
            }
            move.move(at);
            for (int k = 0; k < 3; k++) {
                most = Math.max(most, Math.abs(at[k] - to[i][k] - (to[j][k] - to[i][k]) * t));
            }
        }
        return most;
    }

    // ---------------------------------------------------------------- where its parts go

    /** Whose swingarms suit one that started without any. */
    private static com.reiko.cars.car.CarType sprung(com.reiko.cars.car.CarType type) {
        return type == com.reiko.cars.car.CarType.MINI_BIKE_FRAME ? com.reiko.cars.car.CarType.CAFE_FRAME : com.reiko.cars.car.CarType.TOURER_FRAME;
    }

    private static final Map<String, Way> WAYS = Map.ofEntries(Map.entry("frame", Way.FRAME), Map.entry("rear_suspension", Way.ARM), Map.entry("kickstand", Way.STAND), Map.entry("roll_cage", Way.FIELD),
            Map.entry("fuel_tank", Way.TANK), Map.entry("seats", Way.SEAT), Map.entry("rear_body", Way.TAIL), Map.entry("skirts", Way.FIELD), Map.entry("roof_extra", Way.BESIDE), Map.entry("spoiler", Way.BEHIND),
            Map.entry("exhaust", Way.FIELD), Map.entry("drivetrain", Way.CHAIN), Map.entry("pegs", Way.FIELD), Map.entry("underglow", Way.FIELD), Map.entry("front_end_fixed", Way.FIELD),
            Map.entry("front_suspension", Way.FORK), Map.entry("fenders", Way.FENDER));

    /** Every place there is on it. (The same sums as {@code places} in bike_dims.py.) */
    Map<String, List<Place>> places() {
        BikeStance is = stance;
        BikeStance was = is.ordinary();
        Map<String, List<Place>> out = new LinkedHashMap<>();
        for (String name : base.placeNames()) {
            List<Place> all = new ArrayList<>();
            for (Place place : base.places(name)) {
                all.add(placed(name, place, was));
            }
            out.put(name, List.copyOf(all));
        }
        if (is.hard) {
            out.remove("rear_suspension");
        } else if (was.hard) {
            BikeStance other = new BikeStance(sprung(is.type), new int[FrameDesign.Stance.values().length]);
            out.put("rear_suspension", List.of(new Place(other.type.id(), 0.0F, 0.0F, 0.0F, false, false, 0.0F, new Bend(this, other, Way.ARM))));
        }
        return out;
    }

    private Place placed(String name, Place place, BikeStance was) {
        BikeStance is = stance;
        Way way = WAYS.get(name);
        if (way != null) {
            Bend bend = new Bend(this, was, way);
            return way == Way.FORK || way == Way.FENDER ? new Place(place.model(), 0.0F, is.front.radius(), is.frontAxle, false, false, is.rake, bend)
                    : new Place(place.model(), 0.0F, 0.0F, 0.0F, false, false, 0.0F, bend);
        }
        float x = place.x();
        if (name.startsWith("taillights_") || name.startsWith("headlights_")) {
            float[] at = {x, place.y(), place.z()};
            warp(was, name.startsWith("taillights_") ? Way.TAIL : Way.FIELD, null).move(at);
            return new Place(place.model(), at[0], at[1], at[2], place.mirrored(), place.turned(), place.tilt());
        }
        float[] at;
        String model = place.model();
        float tilt = place.tilt();
        switch (name) {
            case "steering" -> {
                at = is.onFork(is.neck, 0.0F);
                tilt = is.rake;
            }
            case "steering_wheel", "dashboard" -> {
                at = is.onFork(is.neck + BikeStance.CLAMP, 0.0F);
                tilt = is.rake;
            }
            case "headlights", "front_end" -> at = is.face();
            case "engine", "transmission" -> at = new float[] {is.gy, is.gz};
            case "radiator" -> at = new float[] {is.gy + 8.4F, is.style().equals("sport") ? Math.min(is.gz - 7.4F, is.down - 0.6F) : is.down - 0.6F};
            case "battery" -> at = new float[] {is.pivotY + 1.6F, is.gz + (is.style().equals("mini") ? 1.4F : 2.0F)};
            case "nitrous" -> at = new float[] {is.pivotY + 1.8F, is.pivotZ + 0.8F};
            case "fuel_pump" -> at = new float[] {is.spineAt(is.spineZ - 1.6F) - 0.8F, is.spineZ - 1.6F};
            case "brakes_fl", "rim_fl", "tire_fl" -> {
                at = new float[] {is.front.radius(), is.frontAxle};
                model = is.front.id();
                tilt = tilt == 0.0F ? 0.0F : is.rake;
            }
            case "brakes_rl", "rim_rl", "tire_rl", "differential" -> {
                at = new float[] {is.rear.radius(), is.rearAxle};
                model = is.rear.id();
            }
            default -> {
                if (name.startsWith("mirrors_")) { // (on the bars, wherever those are)
                    float[] from = was.offFork(place.y(), place.z());
                    at = is.onFork(from[0] - was.neck + is.neck, from[1]);
                } else {
                    float[] point = {x, place.y(), place.z()};
                    field(was).move(point);
                    at = new float[] {point[1], point[2]};
                }
            }
        }
        return new Place(model, x, at[0], at[1], place.mirrored(), place.turned(), tilt);
    }

    /** Where the ends of an exhaust's pipes are. */
    Map<String, List<Place>> pipes(Map<String, List<Place>> own) {
        Move move = field(stance.ordinary());
        Map<String, List<Place>> out = new HashMap<>();
        own.forEach((name, places) -> out.put(name, places.stream().map(place -> {
            float[] at = {place.x(), place.y(), place.z()};
            move.move(at);
            return new Place(place.model(), at[0], at[1], at[2], place.mirrored(), place.turned(), place.tilt());
        }).toList()));
        return out;
    }

    /** How wide and how tall one is, in blocks: its bars are as high as its steering head is. */
    public float across() {
        return base.type.width;
    }

    public float tall() {
        return Math.max(1.0F, base.type.height + (stance.head()[1][0] - stance.ordinary().head()[1][0] + kind.roof - base.roof) / 32.0F);
    }

    private final Map<String, PartMesh> frames = java.util.Collections.synchronizedMap(new LinkedHashMap<>(4, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, PartMesh> eldest) {
            return size() > 4;
        }
    });

    /** The frame itself, every tube of it, its joints welded as {@code joints} says (see {@link Metalwork#joints}). */
    PartMesh frame(String joints) {
        PartMesh made = frames.get(joints);
        if (made == null) {
            PartMesh shape = com.reiko.cars.chassis.FrameShape.of(kind, joints);
            made = shape.like(shape);
            frames.put(joints, made);
        }
        return made;
    }
}
