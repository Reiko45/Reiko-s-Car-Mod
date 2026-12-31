package com.reiko.cars.cage;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How much room there is for a roll cage in each cabin a custom car can have: where its walls, its windshield and its roof are, and who's sat in it. A cage's joints are put
 * down by how far they are from one wall to the other and not by how many pixels, so one that's drawn for a small car goes in a big one just as well.
 *
 * <p>In pixels, x to the car's right, y up from the ground, and z back from its cowl. Read from {@code data/reikocars/custom/cabins.json}, which {@code tools/cages/cabins.py} writes.
 */
public final class CageRoom {
    /** How far a joint goes: out to the wall, up (a half of it to the bottom of the windows), and back (a half of it to just behind the front seats). */
    public static final int ACROSS = 32;
    public static final int UP = 64;
    public static final int ALONG = 64;
    public static final int HALF = 32;
    /** How far the middle of a tube stays in from the panels: below the windows, by the glass, and under the roof. */
    private static final float DOORS = 2.0F;
    private static final float GLASS = 1.1F;
    private static final float CEILING = 1.0F;
    /** And how far back from the cowl it is, how far behind the top of the windshield, how far behind whoever's in front, and how far ahead of the back wall. */
    private static final float COWL = 2.2F;
    private static final float SHIELD = 1.0F;
    private static final float BEHIND = 4.6F;
    private static final float WALL = 1.2F;

    private static final Map<String, CageRoom> ALL = new LinkedHashMap<>();
    /** Every cabin, in the order their numbers go by. New ones go at the end. */
    public static final List<CageRoom> LIST;

    static {
        // (Not by way of CustomParts: there's a cage among those, which wants to know what cabins there are.)
        JsonObject json;
        try (var in = new java.io.InputStreamReader(CageRoom.class.getResourceAsStream("/data/reikocars/custom/cabins.json"), java.nio.charset.StandardCharsets.UTF_8)) {
            json = com.google.gson.JsonParser.parseReader(in).getAsJsonObject();
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        json.entrySet().forEach(entry -> ALL.put(entry.getKey(), new CageRoom(entry.getKey(), ALL.size(), entry.getValue().getAsJsonObject())));
        LIST = List.copyOf(ALL.values());
    }

    public final String id;
    public final int number;
    /** From the cowl to the back wall. */
    public final float length;
    /** How far back each row of seats' hips are, how high, and how far out. */
    public final float[] rows;
    public final float seat;
    public final float out;
    /** The middle of the steering wheel. */
    public final float[] wheel;
    /** The top of the windshield: how far back, and how high. */
    public final float[] windshield;
    public final float[] doorway;
    public final float floor;
    public final float belt;
    public final float eave;
    public final float roof;
    /** Half as wide as the windows' foot, and as their top; and as the body. */
    public final float low;
    public final float high;
    public final float wide;
    /** How high a tube goes, and how far back; and the middle of that. */
    public final float top;
    public final float back;
    public final float middle;
    /** Whether there's a wall behind the last of it, and not more of the cabin. */
    public final boolean walled;

    private CageRoom(String id, int number, JsonObject json) {
        this.id = id;
        this.number = number;
        this.length = json.get("long").getAsFloat();
        this.rows = floats(json, "rows");
        float[] seat = floats(json, "seat");
        this.out = seat[0];
        this.seat = seat[1];
        this.wheel = floats(json, "wheel");
        this.windshield = floats(json, "windshield");
        this.doorway = floats(json, "doorway");
        this.floor = json.get("floor").getAsFloat();
        this.belt = json.get("belt").getAsFloat();
        this.eave = json.get("eave").getAsFloat();
        this.roof = json.get("roof").getAsFloat();
        this.low = json.get("low").getAsFloat();
        this.high = json.get("high").getAsFloat();
        this.wide = json.get("wide").getAsFloat();
        this.top = eave - CEILING;
        float wall = length - WALL;
        float last = rows.length < 3 ? rows[rows.length - 1] + BEHIND : rows[1] + 4.0F;
        this.back = rows.length == 1 ? wall : Math.min(last, wall);
        this.middle = Math.min(rows[0] + BEHIND, wall - 1.0F);
        this.walled = back > wall - 1.0F;
    }

    private static float[] floats(JsonObject json, String name) {
        JsonArray all = json.getAsJsonArray(name);
        float[] out = new float[all.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = all.get(i).getAsFloat();
        }
        return out;
    }

    /** Which cabin {@code frame} has, or null if a cage of somebody's own doesn't go in one: a motorcycle, a buggy or a tractor. */
    @Nullable
    public static CageRoom of(FrameKind frame) {
        if (frame.bike || frame.toy != null || frame.farm) {
            return null;
        }
        List<FrameKind.Place> places = frame.places(PartSlot.ROLL_CAGE.id());
        return places.isEmpty() ? null : ALL.get(places.getFirst().model());
    }

    @Nullable
    public static CageRoom of(String id) {
        return ALL.get(id);
    }

    /** What to call it: the cars that have it. */
    public Component displayName() {
        return Component.translatable("cage.reikocars.cabin." + id);
    }

    // ---- where things are ----

    /** How high {@code up} is. */
    public float y(int up) {
        return up <= HALF ? Mth.lerp(up / (float) HALF, floor, belt) : Mth.lerp((up - HALF) / (float) HALF, belt, top);
    }

    /** How far out from the middle a tube can go, that high. */
    public float outer(float y) {
        float t = Mth.clamp((y - belt) / (top - belt), 0.0F, 1.0F);
        return Mth.lerp(t, low - DOORS, Mth.lerp((top - belt) / (eave - belt), low, high) - GLASS);
    }

    /** How far forward one can go, that high. */
    public float front(float y) {
        return Mth.lerp(Mth.clamp((y - belt) / (top - belt), 0.0F, 1.0F), COWL, windshield[0] + SHIELD);
    }

    public float z(int along, float y) {
        return along <= HALF ? Mth.lerp(along / (float) HALF, front(y), middle) : Mth.lerp((along - HALF) / (float) HALF, middle, back);
    }

    /** Where a joint is, on the car's right or its left. */
    public float[] at(CageDesign.Joint joint, boolean left) {
        float y = y(up(joint));
        float x = outer(y) * joint.across() / ACROSS;
        return new float[] {left ? -x : x, y, z(joint.along(), y)};
    }

    /** With no wall behind it to bolt a foot to, one that's on that goes down to the floor. */
    private int up(CageDesign.Joint joint) {
        return !walled && joint.along() == ALONG && joint.up() < HALF ? 0 : joint.up();
    }

    /** The nearest there can be a joint to {@code at}, on whichever side that's on. */
    public CageDesign.Joint nearest(float[] at) {
        float y = Mth.clamp(at[1], floor, top);
        int up = Math.round(y <= belt ? (y - floor) / (belt - floor) * HALF : HALF + (y - belt) / (top - belt) * HALF);
        y = y(up);
        int across = Mth.clamp(Math.round(Math.abs(at[0]) / outer(y) * ACROSS), 0, ACROSS);
        float front = front(y);
        float along = at[2] <= middle ? (at[2] - front) / (middle - front) * HALF : HALF + (at[2] - middle) / (back - middle) * HALF;
        return new CageDesign.Joint(across, up, Mth.clamp(Math.round(along), 0, ALONG));
    }

    // ---- who's in the way ----

    /** A box somebody or something is in: its least corner, and its most. */
    public record Box(float x0, float y0, float z0, float x1, float y1, float z1, boolean wheel) {
        /** Whether a tube {@code half} thick each way from {@code a} to {@code b} goes through it. */
        boolean isCrossed(float[] a, float[] b, float half) {
            float from = 0.0F;
            float to = 1.0F;
            float[] low = {x0, y0, z0};
            float[] high = {x1, y1, z1};
            for (int axis = 0; axis < 3; axis++) {
                float d = b[axis] - a[axis];
                float l = low[axis] - half - a[axis];
                float h = high[axis] + half - a[axis];
                if (Math.abs(d) < 1.0E-5F) {
                    if (l > 0.0F || h < 0.0F) {
                        return false;
                    }
                    continue;
                }
                from = Math.max(from, Math.min(l / d, h / d));
                to = Math.min(to, Math.max(l / d, h / d));
            }
            return from < to;
        }
    }

    /** Where everybody's heads are: {x, y, z} of the middle of each. */
    public List<float[]> heads() {
        List<float[]> out = new ArrayList<>();
        for (float z : rows) {
            for (int side = -1; side <= 1 && z < back + 2.0F; side += 2) {
                out.add(new float[] {side * this.out, headTop() - 2.6F, z});
            }
        }
        return out;
    }

    private float headTop() {
        return Math.min(roof - 2.6F, seat + 17.0F);
    }

    /** Everybody who can sit in it, as boxes: legs, body and head; and the steering wheel. */
    public List<Box> people() {
        List<Box> out = new ArrayList<>();
        for (int row = 0; row < rows.length; row++) {
            float z = rows[row];
            float feet = row == 0 ? Math.max(COWL + 1.2F, z - 7.0F) : Math.max(z - 7.0F, rows[row - 1] + BEHIND + 0.7F);
            for (int side = -1; side <= 1 && z < back + 2.0F; side += 2) {
                float x = side * this.out;
                out.add(new Box(x - 2.4F, seat - 0.6F, feet, x + 2.4F, seat + 2.4F, z, false));
                out.add(new Box(x - 2.3F, seat + 0.6F, z - 1.8F, x + 2.3F, seat + 11.0F, z + 1.8F, false));
                out.add(new Box(x - 1.8F, seat + 11.0F, z - 1.4F, x + 1.8F, headTop(), z + 1.4F, false));
            }
        }
        out.add(new Box(wheel[0] - 2.2F, wheel[1] - 1.9F, wheel[2] - 1.4F, wheel[0] + 2.2F, wheel[1] + 1.9F, wheel[2] + 0.8F, true));
        return out;
    }
}
