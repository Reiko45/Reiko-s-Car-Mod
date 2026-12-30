package com.reiko.cars.care;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A car's paint, cut up into patches for whoever looks after it: six along and two up on its left and its right, three across its front and
 * its back, and six along by three across of what looks up. Each is a place on the paint and the way that looks, in the model's pixels (x
 * to its right, y up from the ground, z to its back).
 *
 * <p>The ready-made cars' come from {@code skins.json}, which {@code tools/models/skins.py} measures off their models; a custom car's are
 * measured here off its parts, the same way.
 */
public final class Skin {
    public static final int PATCHES = 48;
    private static final int ALONG = 6;
    private static final int ACROSS = 3;
    private static final int LEFT = 0;
    private static final int RIGHT = LEFT + ALONG * 2;
    private static final int FRONT = RIGHT + ALONG * 2;
    private static final int REAR = FRONT + ACROSS;
    private static final int TOP = REAR + ACROSS;
    /** Where the rows on its sides are: the bottom one from the first of these to the second of its height, and the other from there up. */
    private static final float[] ROWS = {0.1F, 0.4F, 0.92F};
    /** Nobody gets at a roof any higher than this from the ground, nor sees it. */
    private static final float OUT_OF_REACH = 31.0F;
    /** About how far apart it looks for paint on a custom car, in pixels, and how many of those there have to be together. */
    private static final float STEP = 1.0F;
    private static final int FEW = 5;

    private static final Map<CarType, Skin> READY = new EnumMap<>(CarType.class);
    private static final Map<Layout, Skin> BUILT = Collections.synchronizedMap(new WeakHashMap<>());

    /** How far the paint reaches: left, right, front, back and up. */
    private final float[] ends;
    /** x, y, z, and the way it looks; null where there's no paint. */
    private final float[][] patches;
    /** The slot whose part each is on, on a custom car; null for its frame. */
    private final PartSlot[] slots;
    /** How far it is from each to the next, in pixels. */
    private final float[] gaps = new float[PATCHES];
    private final int count;

    static {
        try (InputStream in = Skin.class.getResourceAsStream("/data/reikocars/care/skins.json")) {
            if (in == null) {
                throw new IOException("Missing from the mod: skins.json");
            }
            for (Map.Entry<String, JsonElement> entry : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().entrySet()) {
                JsonObject car = entry.getValue().getAsJsonObject();
                float[][] patches = new float[PATCHES][];
                for (int i = 0; i < PATCHES; i++) {
                    JsonElement patch = car.getAsJsonArray("spots").get(i);
                    patches[i] = patch.isJsonNull() ? null : floats(patch.getAsJsonArray());
                }
                READY.put(CarType.valueOf(entry.getKey().toUpperCase(Locale.ROOT)), new Skin(floats(car.getAsJsonArray("ends")), patches, new PartSlot[PATCHES]));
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

    private Skin(float[] ends, float[][] patches, PartSlot[] slots) {
        this.ends = ends;
        this.patches = patches;
        this.slots = slots;
        int there = 0;
        for (int i = 0; i < PATCHES; i++) {
            there += patches[i] == null ? 0 : 1;
            float nearest = 40.0F;
            for (int j = 0; j < PATCHES && patches[i] != null; j++) {
                if (j != i && patches[j] != null && beside(i, j)) {
                    nearest = Math.min(nearest, away(i, patches[j][0], patches[j][1], patches[j][2]));
                }
            }
            gaps[i] = Math.max(6.0F, nearest);
        }
        count = there;
    }

    /** {@code car}'s, or null if there's no paint on it to look after: a trailer, or a construction machine. */
    @Nullable
    public static Skin of(CarEntity car) {
        Skin skin = car instanceof CustomCar custom ? BUILT.computeIfAbsent(custom.layout(), Skin::measure) : READY.get(car.carType());
        return skin == null || skin.count == 0 ? null : skin;
    }

    // ---------------------------------------------------------------- a custom car's

    private static Skin measure(Layout layout) {
        // Points all over its paint: x, y, z, which way it looks there, and the slot it's on.
        List<float[]> paint = new ArrayList<>();
        float[] ends = {-1.0F, 1.0F, -1.0F, 1.0F, 1.0F};
        float[][] c = new float[4][3];
        for (Piece piece : layout.pieces) {
            if (piece.wheel >= 0 || piece.track >= 0 || piece.slot != null && piece.slot.kind.group != PartKind.Group.EXTERIOR && !layout.frame.bike) {
                continue;
            }
            for (int face = 0; face < piece.mesh.faces; face++) {
                if (piece.mesh.bone(face) != PartMesh.BODY || layout.hides(piece, face)) {
                    continue;
                }
                for (int i = 0; i < 4; i++) {
                    layout.corner(piece, face, i, c[i]);
                    ends[0] = Math.min(ends[0], c[i][0]);
                    ends[1] = Math.max(ends[1], c[i][0]);
                    ends[2] = Math.min(ends[2], c[i][2]);
                    ends[3] = Math.max(ends[3], c[i][2]);
                    ends[4] = Math.max(ends[4], c[i][1]);
                }
                int across = Mth.clamp((int) Math.ceil(Math.max(length(c[0], c[1]), length(c[3], c[2])) / STEP), 1, 40);
                int down = Mth.clamp((int) Math.ceil(Math.max(length(c[0], c[3]), length(c[1], c[2])) / STEP), 1, 40);
                for (int i = 0; i < across * down; i++) {
                    float s = (i % across + 0.5F) / across;
                    float t = (i / across + 0.5F) / down;
                    float[] at = new float[7];
                    for (int k = 0; k < 3; k++) {
                        at[k] = Mth.lerp(t, Mth.lerp(s, c[0][k], c[1][k]), Mth.lerp(s, c[3][k], c[2][k]));
                    }
                    at[3] = piece.normalX(face);
                    at[4] = piece.normalY(face);
                    at[5] = piece.normalZ(face);
                    at[6] = piece.slot == null ? -1 : piece.slot.ordinal();
                    paint.add(at);
                }
            }
        }
        return new Measure(layout, paint, ends).skin();
    }

    private static float length(float[] a, float[] b) {
        return Mth.sqrt(Mth.square(a[0] - b[0]) + Mth.square(a[1] - b[1]) + Mth.square(a[2] - b[2]));
    }

    /** Sorts all the paint there is on a custom car into its patches, and picks a place in the middle of each. */
    private static final class Measure {
        private final Layout layout;
        private final List<float[]> paint;
        private final float[] ends;
        private final float[][] patches = new float[PATCHES][];
        private final PartSlot[] slots = new PartSlot[PATCHES];

        Measure(Layout layout, List<float[]> paint, float[] ends) {
            this.layout = layout;
            this.paint = paint;
            this.ends = ends;
        }

        private float along(float z) {
            return (z - ends[2]) / (ends[3] - ends[2]);
        }

        private float across(float x) {
            return (x - ends[0]) / (ends[1] - ends[0]);
        }

        /** Whether that's behind a wheel, where no hand gets to. */
        private boolean behindWheel(float[] at) {
            for (int wheel = 0; wheel < 4; wheel++) {
                float[] hub = layout.hub(wheel);
                if (Mth.square(at[2] - hub[2]) + Mth.square(at[1] - hub[1]) < Mth.square(hub[1] + 0.5F) && !layout.frame.bike) {
                    return true;
                }
            }
            return false;
        }

        Skin skin() {
            List<List<float[]>> here = new ArrayList<>();
            for (int i = 0; i < PATCHES; i++) {
                here.add(new ArrayList<>());
            }
            float wide = ends[1] - ends[0];
            float longest = ends[3] - ends[2];
            for (float[] at : paint) {
                int i = Mth.clamp((int) (along(at[2]) * ALONG), 0, ALONG - 1);
                int j = Mth.clamp((int) (across(at[0]) * ACROSS), 0, ACROSS - 1);
                float up = at[1] / ends[4];
                float deep = Math.min(at[0] - ends[0], ends[1] - at[0]);
                if (Math.abs(at[3]) > 0.5F && up > ROWS[0] && up <= ROWS[2] && (at[3] < 0.0F) == (at[0] < (ends[0] + ends[1]) / 2.0F) && deep < wide * 0.4F && !behindWheel(at)) {
                    here.get((at[3] < 0.0F ? LEFT : RIGHT) + (up > ROWS[1] ? ALONG : 0) + i).add(at);
                } else if (Math.abs(at[5]) > 0.5F && (at[5] < 0.0F ? at[2] - ends[2] : ends[3] - at[2]) < longest * 0.25F) {
                    here.get((at[5] < 0.0F ? FRONT : REAR) + j).add(at);
                } else if (at[4] > 0.6F && up > 0.3F && at[1] < OUT_OF_REACH) {
                    here.get(TOP + i * ACROSS + j).add(at);
                }
            }
            for (int i = 0; i < PATCHES; i++) {
                pick(i, here.get(i));
            }
            return new Skin(ends, patches, slots);
        }

        /** The place in the middle of {@code patch}: the one on its paint that's nearest to that, of those with enough paint round them. */
        private void pick(int patch, List<float[]> on) {
            if (on.size() < FEW) {
                return;
            }
            float high = 0.0F;
            for (float[] at : on) {
                high = Math.max(high, at[1]);
            }
            float roof = high;
            if (patch >= TOP) {
                on.removeIf(at -> at[1] < roof - 3.0F); // (what's under the rest isn't what anybody sees)
            }
            float[] middle = middle(patch, on, high);
            on.sort(java.util.Comparator.comparingDouble(at -> Mth.square(at[0] - middle[0]) + Mth.square(at[1] - middle[1]) + Mth.square(at[2] - middle[2])));
            for (int k = 0; k < on.size(); k += Math.max(1, on.size() / 40)) {
                float[] at = on.get(k);
                float[] way = new float[3];
                int near = 0;
                for (float[] other : on) {
                    if (length(other, at) < 3.0F) {
                        near++;
                        way[0] += other[3];
                        way[1] += other[4];
                        way[2] += other[5];
                    }
                }
                if (near >= FEW) {
                    float size = Math.max(1.0E-4F, Mth.sqrt(way[0] * way[0] + way[1] * way[1] + way[2] * way[2]));
                    patches[patch] = new float[] {at[0], at[1], at[2], way[0] / size, way[1] / size, way[2] / size};
                    slots[patch] = at[6] < 0.0F ? null : PartSlot.values()[(int) at[6]];
                    return;
                }
            }
        }

        private float[] middle(int patch, List<float[]> on, float high) {
            if (patch < FRONT) {
                float row = (patch % (ALONG * 2)) < ALONG ? (ROWS[0] + ROWS[1]) / 2.0F : (ROWS[1] + 0.62F) / 2.0F;
                return new float[] {median(on, 0), row * ends[4], Mth.lerp((patch % ALONG + 0.5F) / ALONG, ends[2], ends[3])};
            }
            int j = (patch - FRONT) % ACROSS;
            float x = Mth.lerp((j + 0.5F) / ACROSS, ends[0], ends[1]);
            return patch < TOP ? new float[] {x, median(on, 1), patch < REAR ? ends[2] : ends[3]}
                    : new float[] {x, high, Mth.lerp(((patch - TOP) / ACROSS + 0.5F) / ALONG, ends[2], ends[3])};
        }

        private static float median(List<float[]> on, int axis) {
            float[] all = new float[on.size()];
            for (int i = 0; i < all.length; i++) {
                all[i] = on.get(i)[axis];
            }
            Arrays.sort(all);
            return all[all.length / 2];
        }
    }

    // ---------------------------------------------------------------- what's asked of it

    /** How many patches it has. */
    public int count() {
        return count;
    }

    public boolean has(int patch) {
        return patches[patch] != null;
    }

    /** Where {@code patch} is, in x, y and z, and then the way it looks. (Not for changing.) */
    public float[] at(int patch) {
        return patches[patch];
    }

    public Vec3 out(int patch) {
        return new Vec3(patches[patch][3], patches[patch][4], patches[patch][5]);
    }

    /** How far it is to the next one, in pixels. */
    public float gap(int patch) {
        return gaps[patch];
    }

    /** The slot of the part {@code patch} is on; null on a custom car's frame, and on a ready-made car. */
    @Nullable
    public PartSlot slot(int patch) {
        return slots[patch];
    }

    private float away(int patch, double x, double y, double z) {
        float[] at = patches[patch];
        return Mth.sqrt((float) (Mth.square(at[0] - x) + Mth.square(at[1] - y) + Mth.square(at[2] - z)));
    }

    /** Whether they look much the same way, so that one hand can be on both. */
    public boolean beside(int a, int b) {
        return patches[a][3] * patches[b][3] + patches[a][4] * patches[b][4] + patches[a][5] * patches[b][5] > 0.3F;
    }

    /** How much of a hand that's at (x, y, z), over {@code on}, is on {@code patch}: 1 for all of it, 0 for none. */
    public float under(int patch, int on, double x, double y, double z) {
        return patches[patch] == null || !beside(patch, on) ? 0.0F : Mth.clamp(1.6F - away(patch, x, y, z) / gaps[patch], 0.0F, 1.0F);
    }

    // ---------------------------------------------------------------- what's on it at any place

    /** Which of its sides {@code patch} is on (left, right, front, back, top), and how far along that and up or across it, in cells: for a map. */
    public static int[] cell(int patch) {
        return patch < RIGHT ? new int[] {0, patch % ALONG, 1 - patch / ALONG} : patch < FRONT ? new int[] {1, (patch - RIGHT) % ALONG, 1 - (patch - RIGHT) / ALONG}
                : patch < REAR ? new int[] {2, patch - FRONT, 0} : patch < TOP ? new int[] {3, patch - REAR, 0}
                : new int[] {4, (patch - TOP) / ACROSS, (patch - TOP) % ACROSS};
    }

    /** {@code values}, one for each patch, with whatever's about where there isn't one: for {@link #blend}. */
    public float[] filled(float[] values) {
        float[] out = values.clone();
        float all = 0.0F;
        for (int i = 0; i < PATCHES; i++) {
            all += patches[i] == null ? 0.0F : values[i] / Math.max(1, count);
        }
        int[] starts = {LEFT, RIGHT, FRONT, REAR, TOP, PATCHES};
        for (int side = 0; side < 5; side++) {
            float sum = 0.0F;
            int there = 0;
            for (int i = starts[side]; i < starts[side + 1]; i++) {
                sum += patches[i] == null ? 0.0F : values[i];
                there += patches[i] == null ? 0 : 1;
            }
            for (int i = starts[side]; i < starts[side + 1]; i++) {
                out[i] = patches[i] != null ? values[i] : there == 0 ? all : sum / there;
            }
        }
        return out;
    }

    /** What {@code values} (from {@link #filled}) come to at a place on the car, in pixels, that looks along (nx, ny, nz). */
    public float blend(float[] values, float x, float y, float z, float nx, float ny, float nz) {
        float side = nx * nx;
        float end = nz * nz;
        float top = ny > 0.0F ? ny * ny : 0.0F;
        float all = side + end + top;
        if (all < 1.0E-3F) {
            return 0.0F;
        }
        float along = (z - ends[2]) / (ends[3] - ends[2]) * ALONG - 0.5F;
        float across = (x - ends[0]) / (ends[1] - ends[0]) * ACROSS - 0.5F;
        float out = 0.0F;
        if (side > 0.0F) {
            float up = Mth.clamp((y / ends[4] - 0.25F) / 0.27F, 0.0F, 1.0F);
            int from = nx < 0.0F ? LEFT : RIGHT;
            out += side * Mth.lerp(up, row(values, from, ALONG, along), row(values, from + ALONG, ALONG, along));
        }
        if (end > 0.0F) {
            out += end * row(values, nz < 0.0F ? FRONT : REAR, ACROSS, across);
        }
        if (top > 0.0F) {
            float i = Mth.clamp(along, 0.0F, ALONG - 1.0F);
            int first = Math.min(ALONG - 2, (int) i);
            out += top * Mth.lerp(i - first, row(values, TOP + first * ACROSS, ACROSS, across), row(values, TOP + (first + 1) * ACROSS, ACROSS, across));
        }
        return out / all;
    }

    private static float row(float[] values, int from, int size, float at) {
        float in = Mth.clamp(at, 0.0F, size - 1.0F);
        int first = Math.min(size - 2, (int) in);
        return Mth.lerp(in - first, values[from + first], values[from + first + 1]);
    }
}
