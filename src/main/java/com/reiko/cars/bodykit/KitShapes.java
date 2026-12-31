package com.reiko.cars.bodykit;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.PartMesh;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What grilles, bumpers and spoilers of people's own look like on each front, rear and trunk there is. How big those are is in the list
 * {@code tools/models/custom_bodykit.py} makes; the rest's in {@link GrilleShape}, {@link BumperShape} and {@link WingShape}.
 */
public final class KitShapes {
    private static final int KEPT = 160;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    private static final Map<String, Room> FRONTS = new HashMap<>();
    private static final Map<String, Room> REARS = new HashMap<>();
    private static final Map<String, Room> TAILS = new HashMap<>();

    /**
     * What there is to go by on one sort of front or rear, in the model's pixels: half how wide it is; how high its sills are; how far out its nose or its tail is; how far
     * back along its sides a bumper can go; how low and how high the hole for the grille is, and half how wide; and how it's bent once it's made. On the board it's drawn
     * on, it's all laid out {@code flat}.
     */
    record Room(float wide, float sill, float length, float join, float low, float high, float grille, @Nullable KitForge.Bend bend, boolean flat) {
        /** How far one point on the board is up a bumper; and where the board's top is. */
        float down(boolean front) {
            return Math.max(0.11F, front ? (low - 0.25F - sill + 0.3F) / (KitDesign.BOTTOM - KitDesign.TOP) : 3.9F / (KitDesign.BOTTOM - KitDesign.TOP));
        }

        float top(boolean front) {
            return (front ? low - 0.25F : sill + 3.7F) + KitDesign.TOP * down(front);
        }
    }

    static {
        JsonObject json = CustomParts.json("bodykit").getAsJsonObject();
        json.getAsJsonObject("front").entrySet().forEach(one -> FRONTS.put(one.getKey(), room(one.getValue().getAsJsonObject())));
        json.getAsJsonObject("rear").entrySet().forEach(one -> REARS.put(one.getKey(), room(one.getValue().getAsJsonObject())));
        json.getAsJsonObject("tail").entrySet().forEach(one -> TAILS.put(one.getKey(), room(one.getValue().getAsJsonObject())));
    }

    private KitShapes() {
    }

    private static Room room(JsonObject json) {
        return new Room(json.get("W").getAsFloat(), number(json, "sill"), number(json, "len"), number(json, "join"), number(json, "lo"), number(json, "hi"), number(json, "gw"),
                json.has("bend") ? bend(json.getAsJsonObject("bend")) : null, false);
    }

    private static float number(JsonObject json, String name) {
        return json.has(name) ? json.get(name).getAsFloat() : 0.0F;
    }

    /** One of the grids that say how a nose or a tail is bent. */
    private static KitForge.Bend bend(JsonObject json) {
        float[][] axes = new float[3][3];
        String[] names = {"x", "y", "z"};
        for (int i = 0; i < 3; i++) {
            JsonArray axis = json.getAsJsonObject("axes").getAsJsonArray(names[i]);
            axes[i] = new float[] {axis.get(0).getAsFloat(), axis.get(1).getAsFloat(), axis.get(2).getAsFloat()};
        }
        JsonArray by = json.getAsJsonArray("by");
        float[] moves = new float[by.size()];
        for (int i = 0; i < moves.length; i++) {
            moves[i] = by.get(i).getAsFloat();
        }
        int nx = (int) axes[0][2];
        int ny = (int) axes[1][2];
        return (x, y, z) -> {
            float[] at = {Math.abs(x), y, z};
            int[] cell = new int[3];
            float[] in = new float[3];
            for (int i = 0; i < 3; i++) {
                float along = Math.clamp((at[i] - axes[i][0]) / axes[i][1], 0.0F, axes[i][2] - 1.0F);
                cell[i] = Math.min((int) along, (int) axes[i][2] - 2);
                in[i] = along - cell[i];
            }
            float dx = 0.0F;
            float dy = 0.0F;
            for (int corner = 0; corner < 8; corner++) {
                float share = 1.0F;
                int[] on = new int[3];
                for (int i = 0; i < 3; i++) {
                    int far = corner >> i & 1;
                    share *= far == 1 ? in[i] : 1.0F - in[i];
                    on[i] = cell[i] + far;
                }
                int one = ((on[2] * ny + on[1]) * nx + on[0]) * 2;
                dx += moves[one] * share;
                dy += moves[one + 1] * share;
            }
            return new float[] {x + Math.signum(x) * dx, y + dy, z};
        };
    }

    // ---- the board ----

    /** What {@link #of} has to be asked for to have one laid out flat, as it's drawn: a point on the board is {@link #point} of the model's pixels each way. */
    public static final String BOARD = "board";
    private static final float BUMPER = 3.9F / (KitDesign.BOTTOM - KitDesign.TOP);
    /** How high one point on the board is for a spoiler, in the model's pixels. */
    static final float HIGH = 0.135F;

    public static float point(KitDesign.What what) {
        return what == KitDesign.What.GRILLE ? 0.06F : what == KitDesign.What.SPOILER ? HIGH : BUMPER;
    }

    /** How high the top of the board is there, in the model's pixels. */
    public static float boardTop(KitDesign.What what) {
        return what == KitDesign.What.GRILLE ? KitDesign.TALL * 0.06F : what == KitDesign.What.SPOILER ? KitDesign.DECK * HIGH : room(what, BOARD).top(what == KitDesign.What.FRONT_BUMPER);
    }

    /** How far out of the car {@code out} steps put a bumper, {@code x} from the middle of the board. */
    public static float stands(float x, float out) {
        float side = Math.clamp((Math.abs(x) - KitDesign.CORNER) / (KitDesign.SIDE - KitDesign.CORNER), 0.0F, 1.0F);
        return KitForge.mix(0.32F + 0.22F * out, 0.12F + 0.1F * out, side);
    }

    /** Where the opening somebody's drawn is on a grille's board: its left edge, and how wide it is. With more than one, it's the last, which isn't turned over. */
    public static float[] opening(KitDesign design) {
        int count = design.get(Dial.COUNT) + 1;
        float left = count == 1 ? -KitDesign.HALF : KitDesign.HALF - KitDesign.HALF * 2.0F / count + 2.0F;
        return new float[] {left, KitDesign.HALF - left};
    }

    /** Where the plates at the ends of a spoiler are on the board, seen from the side: how far back they start, how high they go, and how far back and how low they end. */
    public static float[] plates(KitDesign design) {
        return new WingShape(design, room(design.what, BOARD), new KitForge(0, null)).plateBox();
    }

    // ---- what somebody's design comes to, in the model's pixels ----

    /** How far it is from one bar to the next, and how wide each is. */
    public static float pitch(KitDesign design) {
        return 0.45F + 0.22F * design.get(Dial.PITCH);
    }

    public static float thick(KitDesign design) {
        return 0.12F + 0.085F * design.get(Dial.THICK);
    }

    /** How wide a spoiler is, against the car it's on. */
    public static float width(KitDesign design) {
        float wide = 0.62F + 0.066F * design.get(Dial.WIDTH);
        return design.mount() == Dial.Mount.DECK ? Math.min(0.9F, wide) : wide;
    }

    /** How high over the trunk the back edge of one is, {@code x} from the middle on the board; how long it is from front to back; and how far back that edge is. */
    public static float height(KitDesign design, float x) {
        return (KitDesign.DECK - design.topAt(x)) * HIGH;
    }

    public static float chord(KitDesign design, float x) {
        return design.bottomAt(x) * CHORD;
    }

    public static float sweep(KitDesign design, float x) {
        return swept(design.outAt(x));
    }

    /** How long one step of that is; and how far behind the edge of the trunk {@code out} steps put the back of a spoiler. */
    public static final float CHORD = 0.125F;

    public static float swept(float out) {
        return -0.35F + (out - 3.0F) * 0.3F;
    }

    // ---- making them ----

    /** The one that's looked at when it isn't on a car. */
    public static String model(KitDesign.What what) {
        return switch (what) {
            case GRILLE, FRONT_BUMPER -> "m15";
            case REAR_BUMPER -> "m16";
            case SPOILER -> "m";
        };
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of, for the front, the rear or the size of car called {@code model}. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                int mark = shape.indexOf('#');
                KitDesign design = KitDesign.of(shape.substring(mark + 1));
                KitDesign.What what = KitDesign.What.of(shape.substring(0, mark));
                mesh = make(design == null ? KitDesign.plain(what == null ? KitDesign.What.GRILLE : what) : design, shape, model);
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    /** Whether there's any room for {@code what} on {@code model}. */
    public static boolean goesOn(KitDesign.What what, String model) {
        return rooms(what).containsKey(model);
    }

    private static Map<String, Room> rooms(KitDesign.What what) {
        return switch (what) {
            case GRILLE, FRONT_BUMPER -> FRONTS;
            case REAR_BUMPER -> REARS;
            case SPOILER -> TAILS;
        };
    }

    static Room room(KitDesign.What what, String model) {
        if (model.equals(BOARD)) {
            return switch (what) {
                case GRILLE -> new Room(12.0F, 0.0F, 0.0F, 1.0F, 0.0F, KitDesign.TALL * 0.06F, KitDesign.HALF * 0.06F, null, true);
                case FRONT_BUMPER -> new Room(KitDesign.CORNER * BUMPER / 0.8F, 0.0F, 0.0F, 1.0F, 3.85F, 8.0F, 6.0F, null, true);
                case REAR_BUMPER -> new Room(KitDesign.CORNER * BUMPER / 0.84F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, null, true);
                case SPOILER -> new Room(KitDesign.HALF * HIGH, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, null, true);
            };
        }
        Map<String, Room> rooms = rooms(what);
        return rooms.containsKey(model) ? rooms.get(model) : rooms.get(model(what));
    }

    private static PartMesh make(KitDesign design, String shape, String model) {
        Room room = room(design.what, model);
        KitForge forge = new KitForge(design.accent(), room.bend);
        switch (design.what) {
            case GRILLE -> new GrilleShape(design, room, forge).make();
            case FRONT_BUMPER, REAR_BUMPER -> new BumperShape(design, room, forge).make();
            case SPOILER -> new WingShape(design, room, forge).make();
        }
        return forge.make(shape, model);
    }

    /**
     * Where on {@code mesh}, looking from the front ({@code way} -1) or from behind (1), there's a flat enough bit for something small to be let into it, as near as can be
     * to ({@code x}, {@code y}): that, and how far along the car it is, all in the part's own pixels; or null if there's nothing there to let it into.
     */
    @Nullable
    public static float[] socket(PartMesh mesh, float x, float y, int way) {
        float[] best = null;
        float least = Float.MAX_VALUE;
        float ahead = way * (way > 0 ? mesh.max[2] : mesh.min[2]);
        for (int i = 0; i < 5; i++) {
            float dx = (i + 1) / 2 * 0.55F * (i % 2 == 0 ? -1.0F : 1.0F);
            for (float dy = -4.0F; dy < 4.05F; dy += 0.5F) {
                float cost = Math.abs(dy) * 0.12F + Math.abs(dx) * 0.2F;
                float z = cost >= least ? Float.NaN : surface(mesh, x + dx, y + dy, way);
                if (Float.isNaN(z)) {
                    continue;
                }
                float in = z;
                float out = z;
                for (int k = 0; k < 4 && !Float.isNaN(in); k++) {
                    float at = surface(mesh, x + dx + (k < 2 ? 0.45F - 0.9F * k : 0.0F), y + dy + (k < 2 ? 0.0F : 0.45F - 0.9F * (k - 2)), way);
                    in = Float.isNaN(at) ? at : Math.min(in, at);
                    out = Math.max(out, at);
                }
                cost += (out - in) * 2.0F + Math.max(0.0F, ahead - z * way) * 0.5F; // (better on the front of it than on something behind)
                if (cost < least) {
                    least = cost;
                    best = new float[] {x + dx, y + dy, z};
                }
            }
        }
        return best;
    }

    /**
     * How far along the car the outermost bit of {@code mesh} is at ({@code x}, {@code y}), looking from the front ({@code way} -1) or from behind (1), in the part's own
     * pixels: for whatever's to be let into it. Not a number if there's nothing there.
     */
    public static float surface(PartMesh mesh, float x, float y, int way) {
        float best = Float.NaN;
        for (int face = 0; face < mesh.faces; face++) {
            float nz = mesh.normals[face * 3 + 2];
            if (nz * way < 0.5F) {
                continue;
            }
            boolean in = true;
            int turn = 0;
            for (int i = 0; i < 4 && in; i++) {
                int a = face * 12 + i * 3;
                int b = face * 12 + (i + 1) % 4 * 3;
                float side = (mesh.corners[b] - mesh.corners[a]) * (y - mesh.corners[a + 1]) - (mesh.corners[b + 1] - mesh.corners[a + 1]) * (x - mesh.corners[a]);
                if (Math.abs(side) > 1.0E-4F) {
                    int which = side > 0.0F ? 1 : -1;
                    in = turn == 0 || turn == which;
                    turn = which;
                }
            }
            if (in && turn != 0) {
                float z = mesh.corners[face * 12 + 2] - (mesh.normals[face * 3] * (x - mesh.corners[face * 12]) + mesh.normals[face * 3 + 1] * (y - mesh.corners[face * 12 + 1])) / nz;
                if (Float.isNaN(best) || z * way > best * way) {
                    best = z;
                }
            }
        }
        return best;
    }
}
