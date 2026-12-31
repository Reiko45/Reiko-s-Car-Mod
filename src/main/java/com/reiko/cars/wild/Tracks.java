package com.reiko.cars.wild;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Tank tracks on a custom car. Each side has a track frame, which takes the place of both its wheels (or of the back one, on a
 * half-track), and a belt that goes round it. What shape each makes on each frame is in frames.json, worked out in
 * {@code tools/models/custom_wild.py}.
 */
public final class Tracks {
    private Tracks() {
    }

    /** A wheel in a track: what it does there ({@code end}, {@code road} or {@code return}), where, and how big it is round. In pixels. */
    public record Wheel(String role, float z, float y, float radius) {
    }

    /** Where one link of the belt is: how high, how far back, and how far it's tipped over from lying flat on top, in degrees. */
    public record Link(float y, float z, float tilt) {
    }

    /** One side's track on one frame. */
    public static final class Loop {
        /** {@code tank}, {@code sport} or {@code half}: what the track frame's id ends with. Or {@code skid}, for a snowmobile's. */
        public final String kind;
        /** How far out from the car's middle it runs, how wide it is, how high its axle and its top are, and how far it holds the body up. */
        public final float x;
        public final float width;
        public final float hub;
        public final float top;
        public final float lift;
        /** Which size of links and wheels it takes. */
        public final String size;
        public final List<Wheel> wheels;
        /** Where the belt touches the ground: the front and the back of it. */
        public final float front;
        public final float back;
        /** How long it is all round, and how many links that takes. */
        public final float length;
        public final int links;
        private final float pitch;
        /** The wheels it's stretched round, (z, y, radius) each, the way its top goes: toward the front. */
        private final float[][] hull;
        /** From each of those to the next: the way the straight between them faces (y, z), and how long that is; then how far the belt goes round the next. */
        private final double[][] runs;

        Loop(String kind, JsonObject json) {
            this(kind, json.get("x").getAsFloat(), json.get("width").getAsFloat(), json.get("hub").getAsFloat(), json.get("top").getAsFloat(), json.get("lift").getAsFloat(),
                    json.get("size").getAsString(), json.get("pitch").getAsFloat(), hull(json), wheels(json));
        }

        private static float[][] hull(JsonObject json) {
            JsonArray round = json.getAsJsonArray("hull");
            float[][] hull = new float[round.size()][];
            for (int i = 0; i < hull.length; i++) {
                JsonArray at = round.get(i).getAsJsonArray();
                hull[i] = new float[] {at.get(0).getAsFloat(), at.get(1).getAsFloat(), at.get(2).getAsFloat()};
            }
            return hull;
        }

        private static List<Wheel> wheels(JsonObject json) {
            List<Wheel> wheels = new ArrayList<>();
            for (JsonElement element : json.getAsJsonArray("wheels")) {
                JsonArray at = element.getAsJsonArray();
                wheels.add(new Wheel(at.get(0).getAsString(), at.get(1).getAsFloat(), at.get(2).getAsFloat(), at.get(3).getAsFloat()));
            }
            return wheels;
        }

        private Loop(String kind, float x, float width, float hub, float top, float lift, String size, float pitch, float[][] hull, List<Wheel> wheels) {
            this.kind = kind;
            this.x = x;
            this.width = width;
            this.hub = hub;
            this.top = top;
            this.lift = lift;
            this.size = size;
            this.pitch = pitch;
            this.hull = hull;
            float front = Float.MAX_VALUE;
            float back = -Float.MAX_VALUE;
            for (float[] round : hull) {
                if (round[1] - round[2] < 0.1F) { // (it stands on this one)
                    front = Math.min(front, round[0]);
                    back = Math.max(back, round[0]);
                }
            }
            this.front = front;
            this.back = back;
            this.wheels = List.copyOf(wheels);
            this.runs = new double[hull.length][];
            for (int i = 0; i < hull.length; i++) {
                float[] a = hull[i];
                float[] b = hull[(i + 1) % hull.length];
                double dy = b[1] - a[1];
                double dz = b[0] - a[0];
                double far = Math.hypot(dy, dz);
                double sin = (a[2] - b[2]) / far;
                double cos = Math.sqrt(1.0 - sin * sin);
                runs[i] = new double[] {-dz / far * cos + dy / far * sin, dy / far * cos + dz / far * sin, far * cos, 0.0};
            }
            double all = 0.0;
            for (int i = 0; i < runs.length; i++) {
                double[] next = runs[(i + 1) % runs.length];
                double turn = Math.atan2(runs[i][1], runs[i][0]) - Math.atan2(next[1], next[0]);
                runs[i][3] = (turn % (2.0 * Math.PI) + 2.0 * Math.PI) % (2.0 * Math.PI) * hull[(i + 1) % hull.length][2];
                all += runs[i][2] + runs[i][3];
            }
            this.length = (float) all;
            this.links = Math.max(3, Math.round(length / pitch));
        }

        /**
         * The same on a frame that's been cut about, with its front end {@code ahead} further back than it was and its back end
         * {@code behind}, {@code x} out from the middle, holding the body {@code lift} up. A longer one gets more wheels.
         */
        public Loop reach(float ahead, float behind, float x, float lift) {
            float[][] hull = new float[this.hull.length][];
            for (int i = 0; i < hull.length; i++) {
                hull[i] = new float[] {move(this.hull[i][0], ahead, behind), this.hull[i][1], this.hull[i][2]};
            }
            List<Wheel> wheels = new ArrayList<>();
            Wheel last = null;
            for (Wheel wheel : this.wheels) {
                Wheel next = new Wheel(wheel.role, move(wheel.z, ahead, behind), wheel.y, wheel.radius);
                if (last != null && !isHalf() && wheel.role.equals("road") && last.role.equals("road")) {
                    int more = (int) ((next.z - last.z) / (2.0F * wheel.radius + 2.6F)) - 1;
                    for (int i = 1; i <= more; i++) {
                        wheels.add(new Wheel("road", last.z + (next.z - last.z) * i / (more + 1), wheel.y, wheel.radius));
                    }
                }
                wheels.add(next);
                last = next;
            }
            return new Loop(kind, x, width, hub, top, lift, size, pitch, hull, wheels);
        }

        /** Where what was at {@code z} along it is on one that's {@link #reach}ed: near its ends it's only moved, and between them it's spread out. */
        public float move(float z, float ahead, float behind) {
            if (isHalf()) {
                return z + behind;
            }
            float from = hull[1][0] + END * hull[1][2];
            float to = hull[0][0] - END * hull[0][2];
            return z + ahead + (behind - ahead) * Math.clamp((z - from) / (to - from), 0.0F, 1.0F);
        }

        /** How much of each end only moves, in the radius of the wheel there. */
        private static final float END = 1.0F;

        /** Where the belt is, {@code along} pixels round it from the top of its back wheel. */
        public Link at(double along) {
            double left = (along % length + length) % length;
            for (int i = 0; i < runs.length; i++) {
                double[] run = runs[i];
                if (left <= run[2]) {
                    float[] from = hull[i];
                    return new Link((float) (from[1] + from[2] * run[0] + run[1] * left), (float) (from[0] + from[2] * run[1] - run[0] * left),
                            (float) Math.toDegrees(Math.atan2(run[1], run[0])));
                }
                left -= run[2];
                if (left <= run[3]) {
                    float[] round = hull[(i + 1) % hull.length];
                    double angle = Math.atan2(run[1], run[0]) - left / round[2];
                    return new Link((float) (round[1] + round[2] * Math.cos(angle)), (float) (round[0] + round[2] * Math.sin(angle)), (float) Math.toDegrees(angle));
                }
                left -= run[3];
            }
            return at(0.0);
        }

        public boolean isHalf() {
            return kind.equals("half") || kind.equals("skid");
        }
    }

    /** Every shape of track {@code json}, a frame's in frames.json, has room for: none on most. */
    public static Map<String, Loop> read(JsonObject json) {
        if (!json.has("tracks")) {
            return Map.of();
        }
        Map<String, Loop> out = new java.util.HashMap<>();
        json.getAsJsonObject("tracks").entrySet().forEach(entry -> out.put(entry.getKey(), new Loop(entry.getKey(), entry.getValue().getAsJsonObject())));
        return Map.copyOf(out);
    }

    /**
     * What there's room for on a car whose front half came off {@code front} and its back half off {@code rear}, each moved back by
     * so much: a half-track goes by the back alone, and one that goes the whole way needs both to be about as big.
     */
    public static Map<String, Loop> joined(FrameKind front, float ahead, FrameKind rear, float behind) {
        Map<String, Loop> out = new java.util.HashMap<>();
        rear.tracks.forEach((kind, loop) -> {
            Loop other = front.tracks.get(kind);
            if (loop.isHalf()) {
                out.put(kind, loop.reach(behind, behind, loop.x, loop.lift));
            } else if (other != null && loop.size.equals("x") == other.size.equals("x")) {
                float from = front.frontAxle + ahead - rear.frontAxle; // (from where this one's front end was, on its own frame)
                out.put(kind, loop.reach(from, behind, Math.max(loop.x, other.x), Math.max(loop.lift, other.lift)));
            }
        });
        return Map.copyOf(out);
    }

    /** Where {@code side}'s (0 left, 1 right) track frame goes, and its belt. */
    public static PartSlot rollers(int side) {
        return side == 0 ? PartSlot.ROLLERS_LEFT : PartSlot.ROLLERS_RIGHT;
    }

    public static PartSlot belt(int side) {
        return side == 0 ? PartSlot.TRACK_LEFT : PartSlot.TRACK_RIGHT;
    }

    /** Which side a track's slot is on. */
    public static int side(PartSlot slot) {
        return slot == PartSlot.ROLLERS_LEFT || slot == PartSlot.TRACK_LEFT ? 0 : 1;
    }

    static String kind(CustomPart rollers) {
        return isSkid(rollers) ? "skid" : rollers.id().substring("rollers_".length());
    }

    /** A snowmobile's: there's one, down the middle, that goes in the left one's place. */
    public static boolean isSkid(CustomPart rollers) {
        return rollers.id().startsWith("skid_");
    }

    public static boolean isHalf(CustomPart rollers) {
        return rollers.is("rollers_half") || isSkid(rollers);
    }

    /** The shape {@code rollers} makes on {@code frame}, or null if there's no room. */
    @Nullable
    public static Loop loop(FrameKind frame, CustomPart rollers) {
        return frame.tracks.get(kind(rollers));
    }

    /** The track on {@code side}, belt or no belt; null if there's none. */
    @Nullable
    public static Loop loop(FrameKind frame, Build build, int side) {
        CustomPart rollers = build.part(rollers(side));
        return rollers == null ? null : loop(frame, rollers);
    }

    /** Whether there's any part of a track on it. */
    public static boolean any(Build build) {
        return build.has(PartSlot.ROLLERS_LEFT) || build.has(PartSlot.ROLLERS_RIGHT);
    }

    /** Whether there's a track in place of the wheel at {@code corner} (0 front left, 1 front right, 2 rear left, 3 rear right). */
    public static boolean covers(Build build, int corner) {
        CustomPart rollers = corner < 0 || corner > 3 ? null : build.part(rollers(corner % 2));
        return rollers != null && (corner >= 2 || !isHalf(rollers));
    }

    /** Whether {@code corner} stands on something: a wheel with a tire on, or a track. */
    public static boolean isHeldUp(Build build, int corner) {
        return covers(build, corner) ? build.has(belt(corner % 2)) : build.has(PartSlot.ALL_RIMS.get(corner)) && build.has(PartSlot.ALL_TIRES.get(corner));
    }

    /** What {@code corner} grips the road with: a tire, or a track; null if there's neither. */
    @Nullable
    public static CustomPart underneath(Build build, int corner) {
        return covers(build, corner) ? build.part(belt(corner % 2)) : build.part(PartSlot.ALL_TIRES.get(corner));
    }

    /** Whether it runs on tracks alone, and steers by them. */
    public static boolean isFull(Build build) {
        return covers(build, 0) && covers(build, 1);
    }
}
