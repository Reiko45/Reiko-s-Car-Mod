package com.reiko.cars.custom;

import com.google.gson.JsonObject;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign.Stance;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * How a motorcycle stands: where its wheels, its steering head, its engine and its seat are, and how far its fork leans. One of the ordinary
 * frames says where it starts, and a {@link com.reiko.cars.chassis.FrameDesign} how much further out, higher or lower each of those is. (The
 * same sums as {@code tools/models/bike_dims.py}.) In model pixels: y up from the ground, z to the back.
 *
 * <p>Nothing on it is ever in the way of anything else: whatever would be is only moved as far as there's room for.
 */
public final class BikeStance {
    /** How far the line it steers about is behind the fork's legs, how far it is from the lower clamp to the top one, and how far out the legs are. */
    public static final float OFF = 1.1F;
    public static final float CLAMP = 3.8F;
    public static final float LEGS = 2.1F;
    /** How far a rider's hips are above the seat's pan. */
    private static final float RIDER = 1.5F;

    /** A wheel, by what its models are called: its radius, and how wide its tire is. */
    public record Wheel(String id, float radius, float width) {
    }

    public static final List<Wheel> FRONTS = List.of(new Wheel("f55", 5.5F, 2.3F), new Wheel("f62", 6.25F, 2.0F), new Wheel("f36", 3.6F, 2.0F));
    public static final List<Wheel> REARS = List.of(new Wheel("r55", 5.5F, 3.2F), new Wheel("x55", 5.5F, 4.4F), new Wheel("r36", 3.6F, 2.2F));
    /** Half the length of the longest engine of each size. */
    private static final float[] HALVES = {2.0F, 2.4F, 3.2F, 3.5F};
    /** How high the backbone has to be over the foot of an engine of each size. */
    private static final float[] TALL = {7.7F, 8.45F, 8.45F, 8.8F};

    /** An ordinary frame, as its file has it. */
    record Base(int front, int rear, float frontAxle, float rearAxle, float rake, float neck, float gearY, float gearZ, float spineY, float spineZ, float seatY, float seatFrom, float seatTo, float climb,
            int bay, boolean hard, String style, int riders, boolean pillion) {
        static Base read(JsonObject whole) {
            JsonObject json = whole.getAsJsonObject("stance");
            float[] axles = FrameKind.floats(whole.get("axles"));
            float[] gear = FrameKind.floats(json.get("gear"));
            float[] spine = FrameKind.floats(json.get("spine"));
            float[] seat = FrameKind.floats(json.get("seat"));
            return new Base(find(FRONTS, json.get("front").getAsString()), find(REARS, json.get("rear").getAsString()), axles[0], axles[1], whole.get("rake").getAsFloat(), json.get("neck").getAsFloat(),
                    gear[0], gear[1], spine[0], spine[1], seat[0], seat[1], seat[2], seat[3], whole.get("bay").getAsInt(), json.get("hard").getAsBoolean(), json.get("style").getAsString(),
                    whole.getAsJsonArray("seats").size(), json.has("pillion"));
        }

        private static int find(List<Wheel> all, String id) {
            for (int i = 0; i < all.size(); i++) {
                if (all.get(i).id.equals(id)) {
                    return i;
                }
            }
            throw new IllegalArgumentException("No such wheel: " + id);
        }
    }

    public final CarType type;
    final Base base;
    public final Wheel front;
    public final Wheel rear;
    /** Where its axles are. They're as high as their wheels' radius. */
    public final float frontAxle;
    public final float rearAxle;
    /** How far its fork leans, in degrees, and how far up it the lower clamp is. */
    public final float rake;
    private final float cos;
    private final float sin;
    public final float neck;
    /** The foot of the gearbox's front: that's the back of the engine. */
    public final float gy;
    public final float gz;
    /** What the swingarm turns about, and where the frame starts under the engine's front. */
    public final float pivotY;
    public final float pivotZ;
    public final float down;
    /** Where the backbone leaves the steering head, and where it ends. */
    public final float backY;
    public final float backZ;
    public final float spineY;
    public final float spineZ;
    /** The seat: how high, from where to where, and how much it climbs. */
    public final float seat;
    public final float seatFrom;
    public final float seatTo;
    public final float climb;
    /** How big an engine there's room for, and whether there's nothing springy at the back. */
    public final int bay;
    public final boolean hard;
    /** Whoever's on it: how high their hips are, and how far back. */
    public final List<float[]> hips;

    public BikeStance(CarType type, int[] sizes) {
        this(type, sizes, moves(type, sizes));
    }

    /** {@code moves} is how much further back its back wheel is, higher its seat and its backbone, higher its steering head and further out that is, to make room for what it has. */
    private BikeStance(CarType type, int[] sizes, float[] moves) {
        this.type = type;
        this.base = FrameKind.of(type).stance;
        this.front = FRONTS.get(Math.floorMod(base.front + sizes[Stance.FRONT_WHEEL.ordinal()], FRONTS.size()));
        this.rear = REARS.get(Math.floorMod(base.rear + sizes[Stance.REAR_WHEEL.ordinal()], REARS.size()));
        this.bay = Math.clamp(base.bay + sizes[Stance.ROOM.ordinal()], 1, 4);
        this.hard = base.hard != (sizes[Stance.RIGID.ordinal()] != 0);
        this.rake = base.rake + sizes[Stance.RAKE.ordinal()];
        this.cos = (float) Math.cos(Math.toRadians(rake));
        this.sin = (float) Math.sin(Math.toRadians(rake));
        // The lower clamp, on the line of the fork, as the ordinary one has it; and the axle's where the fork comes to from there.
        double was = Math.toRadians(base.rake);
        float headY = FRONTS.get(base.front).radius + base.neck * (float) Math.cos(was) + half(sizes, Stance.HEAD) + moves[3];
        float headZ = base.frontAxle + base.neck * (float) Math.sin(was) - half(sizes, Stance.REACH) - moves[4];
        this.neck = (headY - front.radius) / cos;
        float a = headZ - neck * sin;
        float b = base.rearAxle + half(sizes, Stance.SWING) + moves[0];
        // (In the middle of where the ordinary one is.)
        float middle = (a - front.radius + b + rear.radius) / 2.0F;
        float shift = (base.frontAxle - FRONTS.get(base.front).radius + base.rearAxle + REARS.get(base.rear).radius) / 2.0F - middle;
        this.frontAxle = a + shift;
        this.rearAxle = b + shift;
        this.gy = base.gearY + half(sizes, Stance.ENGINE);
        this.gz = base.gearZ + shift;
        this.pivotY = gy + 3.2F;
        this.pivotZ = gz + 4.3F;
        this.down = gz - 2.0F * HALVES[bay - 1] - 0.8F;
        float[] back = onFork(neck + 1.7F, OFF + 0.7F);
        this.backY = back[0];
        this.backZ = back[1];
        float higher = half(sizes, Stance.SEAT);
        float perch = half(sizes, Stance.PERCH) + shift;
        // (A lower seat's let down between its rails, and the tank stays about where it was.)
        this.spineY = base.spineY + moves[2] + (higher < 0.0F ? higher * 0.15F : higher);
        this.spineZ = base.spineZ + perch;
        this.seat = base.seatY + moves[1] + higher;
        this.seatFrom = base.seatFrom + perch;
        this.seatTo = base.seatTo + perch + half(sizes, Stance.BENCH);
        this.climb = base.climb;
        List<float[]> hips = new ArrayList<>();
        float long_ = seatTo - seatFrom;
        float usual = base.seatTo - base.seatFrom;
        boolean two = base.riders > 1 && !base.pillion ? long_ > 9.2F : long_ > Math.max(9.9F, usual + 2.2F);
        for (float z : two ? new float[] {seatFrom + 3.6F, seatTo - 1.8F} : new float[] {seatFrom + 4.0F}) {
            hips.add(new float[] {0.0F, pan(z) + RIDER, z});
        }
        if (base.pillion && !two) {
            hips.add(new float[] {0.0F, pan(seatTo) + RIDER + 0.9F, seatTo + 2.4F});
        }
        this.hips = List.copyOf(hips);
    }

    private static float half(int[] sizes, Stance of) {
        return sizes[of.ordinal()] / com.reiko.cars.chassis.FrameDesign.HALF;
    }

    /** {y, z} of a point {@code h} up the fork from the axle, and {@code off} behind it. */
    public float[] onFork(float h, float off) {
        return new float[] {front.radius + h * cos - off * sin, frontAxle + h * sin + off * cos};
    }

    /** The other way about: how far up the fork {@code y}, {@code z} is, and how far behind it. */
    public float[] offFork(float y, float z) {
        float up = y - front.radius;
        float back = z - frontAxle;
        return new float[] {up * cos + back * sin, back * cos - up * sin};
    }

    /** How high the seat's pan is there. */
    public float pan(float z) {
        float t = (z - seatFrom) / (seatTo - seatFrom);
        return seat + climb * (float) Math.pow(Math.max(0.0F, t), 1.4);
    }

    /** How high the backbone's middle is there. */
    public float spineAt(float z) {
        return backY + (spineY - backY) * (z - backZ) / (spineZ - backZ);
    }

    /** How long a tank there's room for on it. */
    public float tank() {
        return (float) Math.hypot(spineY - backY, spineZ - backZ) - 1.4F;
    }

    /** How far {@code y}, {@code z} is from the middle of the steering head. */
    public float toHead(float y, float z) {
        float[] at = offFork(y, z);
        float past = Math.max(0.0F, Math.max(neck + 0.4F - at[0], at[0] - neck - CLAMP + 0.4F));
        return (float) Math.hypot(past, at[1] - OFF);
    }

    /** The middle of the bottom of its steering head and of the top: {y, z} of each. */
    public float[][] head() {
        return new float[][] {onFork(neck + 0.7F, OFF), onFork(neck + CLAMP - 0.7F, OFF)};
    }

    /** The back of its headlight, between the clamps. */
    public float[] face() {
        return onFork(neck + CLAMP * 0.5F, -0.6F);
    }

    /** How far behind where it steers its front wheel touches the ground, in pixels: more keeps it going straight, less makes it quick to turn. */
    public float trail() {
        return (front.radius * sin - OFF) / cos;
    }

    public String style() {
        return base.style;
    }

    /** How a motorcycle on {@code frame} stands. */
    public static BikeStance of(FrameKind frame) {
        return frame.bikeShell != null ? frame.bikeShell.stance : ordinary(frame.type);
    }

    /** The one it was before anybody changed anything. */
    BikeStance ordinary() {
        return ordinary(type);
    }

    public static BikeStance ordinary(CarType type) {
        return ORDINARY.computeIfAbsent(type, key -> new BikeStance(key, new int[Stance.values().length], new float[5]));
    }

    private static final Map<CarType, BikeStance> ORDINARY = new ConcurrentHashMap<>();

    // ---------------------------------------------------------------- how far each can go

    /** What there has to be room between: the back wheel and the swingarm's pivot, that and the seat, the backbone and the engine, the front wheel and the lower clamp, the two ends of the backbone, the front wheel and the engine, and the tank's two ends. */
    private static final int BEHIND = 0;
    private static final int UNDER_SEAT = 1;
    private static final int OVER_ENGINE = 2;
    private static final int UNDER_CLAMP = 3;
    private static final int FALLS = 4;
    private static final int AHEAD = 5;
    private static final int TANK = 6;
    private static final int GROUND = 7;
    private static final int BENCH = 8;

    private float[] room() {
        float under = Float.MAX_VALUE;
        for (int i = 0; i <= 12; i++) {
            float z = seatFrom + (seatTo - seatFrom) * i / 12.0F;
            float off = z - rearAxle;
            under = Math.min(under, pan(z) - rear.radius - (float) Math.sqrt(Math.max(0.0F, rear.radius * rear.radius - off * off)));
        }
        return new float[] {rearAxle - rear.radius - pivotZ, under, spineAt(Math.min(gz, spineZ)) - gy, neck - front.radius, backY - spineY, down - frontAxle - front.radius, tank(), gy, seatTo - seatFrom};
    }

    /** How much of each there has to be: as much as the ordinary one has, if that's less than there should be. */
    private float[] least() {
        float[] least = {hard ? -1.1F : -0.3F, hard ? 0.8F : 1.1F, TALL[bay - 1], 2.2F, 0.6F, 0.6F, 5.0F, 1.6F, 6.0F};
        BikeStance ordinary = ordinary();
        float[] own = ordinary.room();
        for (int i = 0; i < least.length; i++) {
            if (own[i] < least[i] && !(i == BEHIND && hard != ordinary.hard) && !(i == OVER_ENGINE && bay != ordinary.bay)) {
                least[i] = own[i] - (i == FALLS ? 0.6F : i == TANK ? 0.4F : 0.0F); // (a little less than that won't hurt)
            }
        }
        return least;
    }

    /** What has to move to make room for wheels, an engine and a back end like that, with nothing else changed. */
    private static float[] moves(CarType type, int[] sizes) {
        int[] key = new int[4];
        boolean plain = true;
        for (int i = 0; i < 4; i++) {
            key[i] = sizes[Stance.ROOM.ordinal() + i];
            plain &= key[i] == 0;
        }
        if (plain) {
            return new float[5];
        }
        return MOVES.computeIfAbsent(List.of(type.ordinal(), key[0], key[1], key[2], key[3]), all -> {
            int[] only = new int[Stance.values().length];
            System.arraycopy(key, 0, only, Stance.ROOM.ordinal(), 4);
            float[] moves = new float[5];
            for (int step = 0; step < 24; step++) {
                BikeStance is = new BikeStance(type, only, moves);
                float[] room = is.room();
                float[] least = is.least();
                float[] more = new float[room.length];
                boolean fits = true;
                for (int i = 0; i < more.length; i++) {
                    more[i] = Math.max(0.0F, least[i] - room[i]);
                    fits &= more[i] < 0.001F;
                }
                if (fits) {
                    break;
                }
                moves[0] += more[BEHIND];
                moves[1] += Math.max(more[UNDER_SEAT], more[OVER_ENGINE]);
                moves[2] += Math.max(more[OVER_ENGINE], more[UNDER_SEAT] * 0.6F);
                moves[3] += more[UNDER_CLAMP] * is.cos + more[FALLS];
                moves[4] += more[AHEAD] + more[TANK] * 0.7F;
            }
            return moves;
        });
    }

    private static final Map<List<Integer>, float[]> MOVES = new ConcurrentHashMap<>();

    /** Whether everything on it has room. */
    private boolean isPossible() {
        float[] room = room();
        float[] least = least();
        for (int i = 0; i < room.length; i++) {
            if (room[i] < least[i] - 0.004F) {
                return false;
            }
        }
        return rake > 14.5F && rake < 58.5F && neck < 25.0F && tank() < 18.0F && seatTo < rearAxle + 5.0F && seatTo - seatFrom < 17.0F && backY - spineY < 9.5F && rearAxle - frontAxle < 48.0F
                && pan(pivotZ) - pivotY > 3.0F && seat < 21.0F;
    }

    /** The furthest {@code of} could go on anything. */
    private static int[] ends(CarType type, Stance of) {
        Base base = FrameKind.of(type).stance;
        return switch (of) {
            case RAKE -> new int[] {-26, 32};
            case HEAD -> new int[] {-10, 24};
            case REACH -> new int[] {-10, 28};
            case ENGINE -> new int[] {-6, 8};
            case SEAT -> new int[] {-10, 12};
            case PERCH -> new int[] {-8, 14};
            case BENCH -> new int[] {-10, 18};
            case SWING -> new int[] {-6, 22};
            case ROOM -> new int[] {1 - base.bay, 4 - base.bay};
            case FRONT_WHEEL -> new int[] {0, FRONTS.size() - 1};
            case REAR_WHEEL -> new int[] {0, REARS.size() - 1};
            case RIGID -> new int[] {0, 1};
        };
    }

    /** {@code sizes}, each as near as it can be on a motorcycle that starts as {@code type}. */
    public static int[] fitting(CarType type, int[] sizes) {
        int[] wanted = java.util.Arrays.copyOf(sizes, Stance.values().length);
        for (Stance stance : Stance.values()) {
            int[] ends = ends(type, stance);
            int i = stance.ordinal();
            wanted[i] = stance == Stance.FRONT_WHEEL || stance == Stance.REAR_WHEEL ? Math.floorMod(wanted[i], ends[1] + 1) : Math.clamp(wanted[i], ends[0], ends[1]);
        }
        if (new BikeStance(type, wanted).isPossible()) {
            return wanted;
        }
        int[] out = new int[wanted.length];
        System.arraycopy(wanted, Stance.ROOM.ordinal(), out, Stance.ROOM.ordinal(), out.length - Stance.ROOM.ordinal());
        // (One might only have room once another's out of its way.)
        for (int round = 0; round < 3; round++) {
            for (int i = 0; i < Stance.ROOM.ordinal(); i++) {
                while (out[i] != wanted[i]) {
                    int step = Integer.signum(wanted[i] - out[i]);
                    out[i] += step;
                    if (!new BikeStance(type, out).isPossible()) {
                        out[i] -= step;
                        break;
                    }
                }
            }
        }
        return out;
    }

    /** The least and the most {@code of} can be, with everything else as {@code sizes} has it. */
    public static int[] range(CarType type, int[] sizes, Stance of) {
        int[] ends = ends(type, of);
        if (of.isWheel()) {
            return ends;
        }
        int[] now = sizes.clone();
        int i = of.ordinal();
        int[] out = {now[i], now[i]};
        for (int end = 0; end < 2; end++) {
            int step = end == 0 ? -1 : 1;
            now[i] = sizes[i] + step;
            while (now[i] >= ends[0] && now[i] <= ends[1] && new BikeStance(type, now).isPossible()) {
                out[end] = now[i];
                now[i] += step;
            }
        }
        return out;
    }
}
