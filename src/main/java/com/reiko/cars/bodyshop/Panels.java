package com.reiko.cars.bodyshop;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.car.CarDamage.Zone;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Where the spots of {@link PanelWork} are on one car: on its paintwork, in the model's pixels (x to its right, y up from the ground, z to
 * its back). The ready-made cars' come from {@code panels.json}, which {@code tools/models/panels.py} measures off their models; a
 * custom car's are measured here off its parts, the same way.
 */
public final class Panels {
    /** How high the middle of each row is, of the car's height; and where they start and end. (As in panels.py, like the rest.) */
    private static final float[] ROWS = {0.25F, 0.43F};
    private static final float[] SPAN = {0.11F, 0.37F, 0.62F};
    /** About how far apart it looks for paint, in pixels, and how many of those there have to be together. */
    private static final float STEP = 0.8F;
    private static final int FEW = 5;

    private static final Map<CarType, Panels> READY = new EnumMap<>(CarType.class);
    private static final Map<Layout, Panels> BUILT = Collections.synchronizedMap(new WeakHashMap<>());

    /** How far the paintwork reaches from the middle: to its front, back, left and right; and up from the ground. */
    private final float front;
    private final float rear;
    private final float left;
    private final float right;
    public final float top;
    /** Where each spot is; null where there's no metal. */
    private final float[][] spots;
    /** Which part of a custom car each of those is on; null for its frame, and for a ready-made car. */
    private final com.reiko.cars.custom.PartSlot[] slots = new com.reiko.cars.custom.PartSlot[PanelWork.SPOTS];

    static {
        try (InputStream in = Panels.class.getResourceAsStream("/data/reikocars/bodyshop/panels.json")) {
            if (in == null) {
                throw new IOException("Missing from the mod: panels.json");
            }
            for (Map.Entry<String, JsonElement> entry : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().entrySet()) {
                JsonObject car = entry.getValue().getAsJsonObject();
                float[] ends = floats(car.getAsJsonArray("ends"));
                float[][] spots = new float[PanelWork.SPOTS][];
                for (int i = 0; i < spots.length; i++) {
                    JsonElement spot = car.getAsJsonArray("spots").get(i);
                    spots[i] = spot.isJsonNull() ? null : floats(spot.getAsJsonArray());
                }
                READY.put(CarType.valueOf(entry.getKey().toUpperCase(java.util.Locale.ROOT)), new Panels(ends, spots));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static float[] floats(JsonArray from) {
        float[] out = new float[from.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = from.get(i).getAsFloat();
        }
        return out;
    }

    private Panels(float[] ends, float[][] spots) {
        this.front = ends[0];
        this.rear = ends[1];
        this.left = ends[2];
        this.right = ends[3];
        this.top = ends[4];
        this.spots = spots;
    }

    /** {@code car}'s, or null if there's nothing on it to work on by hand: a motorcycle, or a construction machine. */
    @Nullable
    public static Panels of(CarEntity car) {
        return car instanceof CustomCar custom ? custom.frame().bike ? null : BUILT.computeIfAbsent(custom.layout(), Panels::measure) : READY.get(car.carType());
    }

    // ---------------------------------------------------------------- a custom car's

    private static Panels measure(Layout layout) {
        // Points all over its paint: x, y, z and which way it looks there.
        java.util.List<float[]> paint = new java.util.ArrayList<>();
        float[] ends = {1.0F, 1.0F, 1.0F, 1.0F, 1.0F};
        float[][] c = new float[4][3];
        for (Piece piece : layout.pieces) {
            if (piece.wheel >= 0 || piece.track >= 0 || piece.slot != null && piece.slot.kind.group != PartKind.Group.EXTERIOR) {
                continue;
            }
            for (int face = 0; face < piece.mesh.faces; face++) {
                if (piece.mesh.bone(face) != PartMesh.BODY || layout.hides(piece, face)) {
                    continue;
                }
                for (int i = 0; i < 4; i++) {
                    layout.corner(piece, face, i, c[i]);
                    ends[0] = Math.max(ends[0], -c[i][2]);
                    ends[1] = Math.max(ends[1], c[i][2]);
                    ends[2] = Math.max(ends[2], -c[i][0]);
                    ends[3] = Math.max(ends[3], c[i][0]);
                    ends[4] = Math.max(ends[4], c[i][1]);
                }
                int across = Mth.clamp((int) Math.ceil(Math.max(length(c[0], c[1]), length(c[3], c[2])) / STEP), 1, 40);
                int down = Mth.clamp((int) Math.ceil(Math.max(length(c[0], c[3]), length(c[1], c[2])) / STEP), 1, 40);
                for (int i = 0; i < across; i++) {
                    for (int j = 0; j < down; j++) {
                        float s = (i + 0.5F) / across;
                        float t = (j + 0.5F) / down;
                        float[] at = new float[7];
                        for (int k = 0; k < 3; k++) {
                            at[k] = Mth.lerp(t, Mth.lerp(s, c[0][k], c[1][k]), Mth.lerp(s, c[3][k], c[2][k]));
                        }
                        at[3] = piece.normalX(face);
                        at[4] = piece.normalY(face);
                        at[5] = piece.normalZ(face);
                        at[6] = piece.slot == null ? -1.0F : piece.slot.ordinal();
                        paint.add(at);
                    }
                }
            }
        }
        float longest = ends[0] + ends[1];
        float widest = ends[2] + ends[3];
        float[][] spots = new float[PanelWork.SPOTS][];
        int[] on = new int[PanelWork.SPOTS];
        for (int i = 0; i < spots.length; i++) {
            Zone zone = PanelWork.zone(i);
            boolean end = zone == Zone.FRONT || zone == Zone.REAR;
            float sign = zone == Zone.FRONT || zone == Zone.LEFT ? -1.0F : 1.0F;
            int row = PanelWork.row(i);
            int columns = PanelWork.columns(zone);
            float middle = (PanelWork.column(i) + 0.5F) / columns;
            float reach = end ? Mth.clamp(longest / 16.0F * 0.22F, 0.35F, 1.1F) * 16.0F * 0.55F : 6.0F;
            reach = layout.frame.farm ? end ? 14.0F : widest / 2.0F : reach; // (a tractor's sides are its hood's, a long way in from its fenders)
            java.util.List<float[]> here = new java.util.ArrayList<>();
            for (float[] at : paint) {
                float deep = ends[zone.ordinal()] - (end ? at[2] : at[0]) * sign;
                float v = at[1] / ends[4];
                float across = Math.abs((end ? (ends[2] + at[0]) / widest : (ends[0] + at[2]) / longest) - middle);
                float looks = (end ? at[5] : at[3]) * sign;
                boolean behind = false;
                for (int wheel = 0; !end && wheel < 4; wheel++) {
                    float[] hub = layout.hub(wheel);
                    behind |= Mth.square(at[2] - hub[2]) + Mth.square(at[1] - hub[1]) < Mth.square(hub[1] + 1.0F); // (nobody can get at that)
                }
                if (!behind && deep < reach && v > SPAN[row] && v < SPAN[row + 1] && across < 0.42F / columns && (looks > 0.5F || end && row == 1 && at[4] > 0.6F)) {
                    float far = Mth.square(across * (end ? widest : longest)) + Mth.square((v - ROWS[row]) * ends[4]) + Mth.square(deep * 0.8F);
                    here.add(new float[] {at[0], at[1], at[2], far, at[6]});
                }
            }
            here.sort(java.util.Comparator.comparingDouble(at -> at[3]));
            for (int k = 0; k < here.size() && spots[i] == null; k += Math.max(1, here.size() / 60)) {
                float[] at = here.get(k);
                if (here.stream().filter(other -> Mth.square(other[0] - at[0]) + Mth.square(other[1] - at[1]) + Mth.square(other[2] - at[2]) < 2.25F).count() >= FEW) {
                    spots[i] = new float[] {at[0], at[1], at[2]};
                    on[i] = (int) at[4];
                }
            }
        }
        Panels out = new Panels(ends, spots);
        for (int i = 0; i < spots.length; i++) {
            out.slots[i] = spots[i] == null || on[i] < 0 ? null : com.reiko.cars.custom.PartSlot.values()[on[i]];
        }
        return out;
    }

    private static float length(float[] a, float[] b) {
        return Mth.sqrt(Mth.square(a[0] - b[0]) + Mth.square(a[1] - b[1]) + Mth.square(a[2] - b[2]));
    }

    // ---------------------------------------------------------------- what's asked of it

    public boolean has(int spot) {
        return spots[spot] != null;
    }

    /** Where {@code spot} is: x, y, z. (Not for changing.) */
    public float[] at(int spot) {
        return spots[spot];
    }

    /** Which part of a custom car {@code spot} is on, or null if that's not known: it's on its frame, or it's no custom car. */
    @Nullable
    public com.reiko.cars.custom.PartSlot slot(int spot) {
        return slots[spot];
    }

    /** Whether there's anything to work on on {@code zone}. */
    public boolean has(Zone zone) {
        for (int i = PanelWork.first(zone); i < PanelWork.first(zone) + PanelWork.count(zone); i++) {
            if (has(i)) {
                return true;
            }
        }
        return false;
    }

    /** The nearest spot on the same side as {@code spot} where there's metal, or -1. */
    int nearest(int spot) {
        Zone zone = PanelWork.zone(spot);
        int out = -1;
        int best = Integer.MAX_VALUE;
        for (int i = PanelWork.first(zone); i < PanelWork.first(zone) + PanelWork.count(zone); i++) {
            int away = Math.abs(PanelWork.column(i) - PanelWork.column(spot)) * 2 + Math.abs(PanelWork.row(i) - PanelWork.row(spot)) * 3;
            if (has(i) && away < best) {
                best = away;
                out = i;
            }
        }
        return out;
    }

    /** Which way the metal at {@code spot} looks, near enough. */
    public Vec3 out(int spot) {
        Zone zone = PanelWork.zone(spot);
        boolean hood = PanelWork.row(spot) == 1;
        return switch (zone) {
            case FRONT -> hood ? new Vec3(0.0, 0.6, -0.8) : new Vec3(0.0, 0.0, -1.0);
            case REAR -> hood ? new Vec3(0.0, 0.6, 0.8) : new Vec3(0.0, 0.0, 1.0);
            case LEFT -> new Vec3(-1.0, 0.0, 0.0);
            case RIGHT -> new Vec3(1.0, 0.0, 0.0);
        };
    }

    /** How far from its middle a spot still reaches, in pixels. */
    public float size(int spot) {
        Zone zone = PanelWork.zone(spot);
        float wide = zone == Zone.FRONT || zone == Zone.REAR ? left + right : front + rear;
        return Math.max(6.0F, wide / PanelWork.columns(zone) * 0.62F);
    }

    /**
     * A side's value at one place on the car, blended smoothly from what it is at each of its spots.
     *
     * @param values one for each of {@link PanelWork#SPOTS}
     * @param x, y, z the place, in the model's pixels
     */
    public float blend(Zone zone, float[] values, float x, float y, float z) {
        int columns = PanelWork.columns(zone);
        float u = (zone == Zone.FRONT || zone == Zone.REAR ? (left + x) / (left + right) : (front + z) / (front + rear)) * columns - 0.5F;
        float v = smooth(Mth.clamp((y / top - ROWS[0]) / (ROWS[1] - ROWS[0]), 0.0F, 1.0F));
        int column = Mth.clamp(Mth.floor(u), 0, columns - 2);
        float s = smooth(Mth.clamp(u - column, 0.0F, 1.0F));
        int i = PanelWork.first(zone) + column;
        return Mth.lerp(v, Mth.lerp(s, values[i], values[i + 1]), Mth.lerp(s, values[i + columns], values[i + columns + 1]));
    }

    /** How far a place on {@code zone} is from the middle of the spot it's in: 0 there, up to 1 halfway to the next. */
    public float between(Zone zone, float x, float y, float z) {
        int columns = PanelWork.columns(zone);
        float u = (zone == Zone.FRONT || zone == Zone.REAR ? (left + x) / (left + right) : (front + z) / (front + rear)) * columns - 0.5F;
        float v = Mth.clamp((y / top - ROWS[0]) / (ROWS[1] - ROWS[0]), 0.0F, 1.0F);
        float s = Mth.clamp(u, 0.0F, columns - 1.0F);
        s -= Mth.floor(s);
        return 1.0F - (1.0F - 4.0F * s * (1.0F - s)) * (1.0F - 2.0F * v * (1.0F - v));
    }

    private static float smooth(float t) {
        return t * t * (3.0F - 2.0F * t);
    }

    /** For a car there's no measuring: {@link #blend} over a box this far to its front, back, left and right, and this high, with nothing on it to work on. */
    public static Panels box(float front, float rear, float left, float right, float top) {
        return new Panels(new float[] {front, rear, left, right, top}, new float[PanelWork.SPOTS][]);
    }
}
