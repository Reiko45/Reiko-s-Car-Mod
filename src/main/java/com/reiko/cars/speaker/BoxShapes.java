package com.reiko.cars.speaker;

import static com.reiko.cars.glass.ShapeMaker.DETAIL;
import static com.reiko.cars.glass.ShapeMaker.TRIM;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.glass.ShapeMaker.Patch;
import com.reiko.cars.speaker.BoxThing.Kind;
import com.reiko.cars.wheels.WheelLetters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;

/**
 * What speaker boxes of people's own look like. The model has its zero under the middle of the box's front edge (the one that's nearest the seats), with its speakers looking
 * back, or up. Their cones are on the bone for what comes out of a trunk that's up on its rack, and what glows is on the one for that.
 */
public final class BoxShapes {
    /** The only one there is of each. */
    public static final String MODEL = "one";
    /** What moves with the bass, and what shines, by their numbers in the files. */
    private static final int CONES = 15;
    private static final int GLOW = 8;
    /** What see-through faces are tagged with, for whoever has to draw them after the rest. */
    public static final int GLASS = 1;
    /** Texels to each of the model's pixels: for boards, and for speakers. */
    static final float FINE = 8.0F;
    static final float SHARP = 15.0F;
    /** A speaker's soft edge goes from here in, as a share of what size it's called. */
    static final float ROLL_OUT = 0.9F;
    /** How far a cone comes out with the bass, in pixels: whatever's in front has to be further than that. */
    private static final float THROW = 0.55F;
    private static final int SIDES = 28;
    private static final int KEPT = 90;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);

    private BoxShapes() {
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                BoxDesign design = BoxDesign.of(shape.substring(shape.indexOf('#') + 1));
                mesh = new Maker(design == null ? BoxDesign.plain() : design).box().make(shape, model);
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    /** Half of what size its speakers are called, in pixels. */
    static float called(BoxDesign design) {
        return Woofer.INCHES[design.get(BoxChoice.SIZE)] * 2.54F * BoxDesign.PIXELS / 2.0F;
    }

    /** Where a speaker's soft edge stops and its cone starts: the further that goes, the more there is of it. */
    static float rollIn(BoxDesign design) {
        return switch (design.model()) {
            case THRIFT -> 0.79F;
            case STREET -> 0.76F;
            default -> 0.69F;
        };
    }

    /** How big what's in the middle of it is. */
    static float cap(BoxDesign design) {
        return switch (design.get(BoxChoice.CAP)) {
            case BoxChoice.FLAT -> 0.46F;
            case BoxChoice.BULLET -> 0.2F;
            default -> 0.32F;
        };
    }

    // ---- where its front is ----

    /**
     * A flat place with something on it, somewhere in the model: where its zero is, and which ways are right, up and out for whoever's looking at it.
     */
    public record Plane(float[] zero, float[] right, float[] up, float[] out) {
        public float[] at(float x, float y, float z) {
            return new float[] {zero[0] + right[0] * x + up[0] * y + out[0] * z, zero[1] + right[1] * x + up[1] * y + out[1] * z, zero[2] + right[2] * x + up[2] * y + out[2] * z};
        }

        float[] way(float x, float y, float z) {
            return new float[] {right[0] * x + up[0] * y + out[0] * z, right[1] * x + up[1] * y + out[1] * z, right[2] * x + up[2] * y + out[2] * z};
        }

        Plane in(float by) {
            return new Plane(at(0.0F, 0.0F, -by), right, up, out);
        }
    }

    /** The board that everything's on, with its zero in the middle of its bottom edge. */
    public static Plane face(BoxDesign design) {
        if (design.isUp()) {
            return new Plane(new float[] {0.0F, design.tall(), design.deep() - design.slant()}, new float[] {1, 0, 0}, new float[] {0, 0, -1}, new float[] {0, 1, 0});
        }
        float high = design.faceHigh() * BoxDesign.PIXELS;
        float up = design.tall() / high;
        float lean = design.slant() / high;
        return new Plane(new float[] {0.0F, 0.0F, design.deep()}, new float[] {1, 0, 0}, new float[] {0, up, -lean}, new float[] {0, lean, up});
    }

    private static float room(BoxDesign design) {
        return design.isUp() ? design.tall() : design.deep() - design.slant();
    }

    /** How far behind the front the board with its speakers on is, in pixels: not at all, unless there's a chamber in front of them. */
    public static float inset(BoxDesign design) {
        return room(design) * design.inset();
    }

    // ---- making one ----

    private static float[] corner(float[] at, float u, float v) {
        return new float[] {at[0], at[1], at[2], u, v};
    }

    private static final class Maker {
        private final BoxDesign design;
        private final ShapeMaker m = new ShapeMaker();
        private final Plane face;
        private final float wide;
        private final float tall;
        private final float deep;
        private final float slant;
        private final float wall;
        private final float high;
        private final boolean clear;
        private final boolean band;
        /** How far behind the front the board with its speakers is; and how far in there's anything at all to see. */
        private final float inset;
        private final float room;

        private Maker(BoxDesign design) {
            this.design = design;
            this.face = face(design);
            this.wide = design.wide();
            this.tall = design.tall();
            this.deep = design.deep();
            this.slant = design.slant();
            this.wall = Math.max(0.2F, design.wall() * BoxDesign.PIXELS);
            this.high = design.faceHigh() * BoxDesign.PIXELS;
            this.clear = design.wood().isClear();
            this.band = design.kind() == BoxTuning.BANDPASS;
            this.room = room(design);
            this.inset = inset(design);
        }

        private ShapeMaker box() {
            outside();
            if (band) {
                window();
            }
            if (clear) {
                inside();
            }
            Plane board = band ? face.in(inset) : face;
            for (BoxThing thing : design.things()) {
                float x = thing.x() * BoxDesign.PIXELS;
                float y = thing.y() * BoxDesign.PIXELS;
                switch (thing.kind()) {
                    case CONE -> speaker(board, x, y);
                    case PORT -> port(x, y);
                    case TWEETER -> tweeter(x, y);
                    case LETTERS -> letters(x, y);
                }
            }
            corners();
            lights(board);
            plug();
            return m;
        }

        /** A point in a box with straight sides, where it is in this one: it's less deep the higher up you go. */
        private float[] lean(float x, float y, float z) {
            return new float[] {x, y, z * (1.0F - slant / deep * Mth.clamp(y / tall, 0.0F, 1.0F))};
        }

        private void put(int bone, int flags, Patch patch, float[] way, float[]... corners) {
            m.face(bone, flags, 0, patch, List.of(corners), way);
        }

        // ---- boards ----

        /** The six sides of it, with their edges taken off. */
        private void outside() {
            int cover = design.get(BoxChoice.COVER);
            float c = clear ? 0.05F : cover == BoxChoice.BARE || cover == BoxChoice.TREAD ? 0.09F : cover == BoxChoice.GLOSS ? 0.16F : 0.24F;
            float x = wide / 2.0F;
            float[] low = {-x, 0.0F, 0.0F};
            float[] top = {x, tall, deep};
            for (int axis = 0; axis < 3; axis++) {
                for (int s = 0; s < 2; s++) {
                    boolean front = design.isUp() ? axis == 1 && s == 1 : axis == 2 && s == 1;
                    if (axis == 1 && s == 0 && !clear) {
                        bottom(low, top, c);
                        continue;
                    }
                    side(low, top, axis, s == 1, c, front);
                }
            }
            if (clear) {
                return;
            }
            Patch edge = m.patch("edge", 64, 4, (u, v) -> design.get(BoxChoice.COVER) == BoxChoice.BARE ? BoxPaint.end(design.wood(), u, v + 1, 0.95F) : skinAt(false, u + 8, v + 8, 128, 128, 1.06F));
            // Along each of the twelve edges, and across each of the eight corners.
            for (int axis = 0; axis < 3; axis++) {
                int a = (axis + 1) % 3;
                int b = (axis + 2) % 3;
                for (int k = 0; k < 4; k++) {
                    boolean onA = (k & 1) != 0;
                    boolean onB = (k & 2) != 0;
                    float[][] p = new float[4][3];
                    for (int i = 0; i < 4; i++) {
                        boolean end = i == 1 || i == 2;
                        boolean over = i >= 2;
                        p[i][axis] = end ? top[axis] - c : low[axis] + c;
                        p[i][a] = onA ? top[a] - (over ? c : 0.0F) : low[a] + (over ? c : 0.0F);
                        p[i][b] = onB ? top[b] - (over ? 0.0F : c) : low[b] + (over ? 0.0F : c);
                    }
                    float[] way = new float[3];
                    way[a] = onA ? 1.0F : -1.0F;
                    way[b] = onB ? 1.0F : -1.0F;
                    put(TRIM, 0, edge, way, corner(leaned(p[0]), 0, 0), corner(leaned(p[1]), 64, 0), corner(leaned(p[2]), 64, 4), corner(leaned(p[3]), 0, 4));
                }
            }
            for (int k = 0; k < 8; k++) {
                float[][] p = new float[3][3];
                float[] way = new float[3];
                for (int i = 0; i < 3; i++) {
                    boolean far = (k >> i & 1) != 0;
                    way[i] = far ? 1.0F : -1.0F;
                    for (int n = 0; n < 3; n++) {
                        float in = n == i ? 0.0F : c;
                        p[n][i] = far ? top[i] - in : low[i] + in;
                    }
                }
                put(TRIM, DETAIL, edge, way, corner(leaned(p[0]), 0, 0), corner(leaned(p[1]), 4, 0), corner(leaned(p[2]), 2, 4));
            }
        }

        private float[] leaned(float[] at) {
            return lean(at[0], at[1], at[2]);
        }

        private int skinAt(boolean front, int x, int y, int w, int h, float light) {
            int argb = BoxPaint.skin(design, front, x, y, w, h);
            return light == 1.0F ? argb : shade(argb, light, argb >>> 24);
        }

        private void bottom(float[] low, float[] top, float c) {
            Patch patch = m.patch("bottom", 32, 32, (x, y) -> BoxPaint.wood(design.wood(), x, y, 0.55F));
            put(TRIM, DETAIL, patch, new float[] {0, -1, 0}, corner(lean(low[0] + c, 0, low[2] + c), 0, 0), corner(lean(top[0] - c, 0, low[2] + c), 32, 0), corner(lean(top[0] - c, 0, top[2] - c), 32, 32),
                    corner(lean(low[0] + c, 0, top[2] - c), 0, 32));
        }

        /** One side of it: the way it looks is along {@code axis}. Its picture's the right way up for whoever's looking at that. */
        private void side(float[] low, float[] top, int axis, boolean far, float c, boolean front) {
            // Which of the other two goes across it, and which up; and whether across is backward.
            int across = axis == 0 ? 2 : 0;
            int up = axis == 1 ? 2 : 1;
            boolean flips = axis == 0 ? far : axis == 2 && !far;
            boolean over = axis != 1; // (up is up; and on the top and the bottom, away)
            float w = (top[across] - low[across]) * FINE;
            float h = (axis == 2 && far && !design.isUp() ? high : top[up] - low[up]) * FINE;
            int wideAs = Math.max(1, Math.round(w));
            int highAs = Math.max(1, Math.round(h));
            Patch patch = m.patch("side" + axis + far, wideAs, highAs, (x, y) -> front && isHole(x, y, wideAs, highAs) ? 0 : skinAt(front, x, y, wideAs, highAs, 1.0F));
            float[][] out = new float[4][];
            for (int i = 0; i < 4; i++) {
                boolean right = i == 1 || i == 2;
                boolean high = i >= 2;
                float[] at = new float[3];
                at[axis] = far ? top[axis] : low[axis];
                at[across] = right != flips ? top[across] - c : low[across] + c;
                at[up] = high == over ? top[up] - c : low[up] + c;
                out[i] = corner(leaned(at), right ? patch.width - c * FINE : c * FINE, high ? c * FINE : patch.height - c * FINE);
            }
            float[] way = new float[3];
            way[axis] = far ? 1.0F : -1.0F;
            m.face(TRIM, 0, clear ? GLASS : 0, patch, List.of(out), way);
            if (clear) { // and the inside of it, from the other side of the box
                for (float[] each : out) {
                    each[axis] -= way[axis] * wall;
                }
                m.face(TRIM, 0, GLASS, patch, List.of(out), -way[0], -way[1], -way[2]);
            }
        }

        /** Whether there's nothing there but a hole for something: {@code x} and {@code y} are texels on the front. */
        private boolean isHole(int x, int y, int w, int h) {
            float cx = ((x + 0.5F) / w - 0.5F) * design.across();
            float cy = (1.0F - (y + 0.5F) / h) * design.faceHigh();
            if (band) {
                float edge = EDGE / BoxDesign.PIXELS;
                return Math.abs(cx) < design.across() / 2.0F - edge && cy > edge && cy < design.faceHigh() - edge;
            }
            return isCut(cx, cy, false);
        }

        /** The same, in centimeters: for its ports, or for the speakers too. */
        private boolean isCut(float cx, float cy, boolean ports) {
            for (BoxThing thing : design.things()) {
                float dx = Math.abs(cx - thing.x());
                float dy = Math.abs(cy - thing.y());
                if (thing.kind() == Kind.CONE && !ports && Math.hypot(dx, dy) < Woofer.hole(design.get(BoxChoice.SIZE)) / 2.0F + 0.2F) {
                    return true;
                }
                if (thing.kind() == Kind.PORT && (design.is(BoxChoice.SLOT) ? dx < design.portWide() / 2.0F + 0.3F && dy < design.portTall() / 2.0F + 0.3F : Math.hypot(dx, dy) < design.portWide() / 2.0F + 0.4F)) {
                    return true;
                }
            }
            return false;
        }

        /** How wide the board round a window is, in pixels. */
        private static final float EDGE = 0.62F;

        /** In front of speakers that are inside: a pane with the ports in it, and what's behind that. */
        private void window() {
            float x = wide / 2.0F - EDGE;
            float y0 = EDGE;
            float y1 = high - EDGE;
            int w = Math.max(1, Math.round(x * 2.0F * FINE));
            int h = Math.max(1, Math.round((y1 - y0) * FINE));
            Patch pane = m.patch("pane", w, h, (u, v) -> {
                float cx = ((u + 0.5F) / w - 0.5F) * x * 2.0F / BoxDesign.PIXELS;
                float cy = (y1 - (v + 0.5F) / h * (y1 - y0)) / BoxDesign.PIXELS;
                int edge = Math.min(Math.min(u, w - 1 - u), Math.min(v, h - 1 - v));
                return isCut(cx, cy, true) ? 0x01000000 : edge < 1 ? shade(0xE6F7FC, 1.0F, 130) : shade(0xD6ECF4, 1.0F, Math.floorMod(u + v, 57) < 6 || Math.floorMod(u + v, 57) == 10 ? 66 : 34);
            });
            m.face(TRIM, 0, GLASS, pane, List.of(corner(face.at(-x, y0, -0.12F), 0, h), corner(face.at(x, y0, -0.12F), w, h), corner(face.at(x, y1, -0.12F), w, 0), corner(face.at(-x, y1, -0.12F), 0, 0)), face.out());
            // The walls of what's behind it, and the board with the speakers.
            Plane board = face.in(inset);
            Patch dark = m.patch("dark", 32, 32, (u, v) -> clear ? shade(design.wood().rgb, 1.0F, 40) : shade(0x202226, 0.7F + 0.4F * ShapeMaker.hash(u, v, 81)));
            float[][] around = {{-x, y0}, {x, y0}, {x, y1}, {-x, y1}};
            if (!clear) {
                for (int i = 0; i < 4; i++) {
                    float[] a = around[i];
                    float[] b = around[(i + 1) % 4];
                    put(TRIM, 0, dark, face.way(i == 1 ? -1 : i == 3 ? 1 : 0, i == 0 ? 1 : i == 2 ? -1 : 0, 0), corner(face.at(a[0], a[1], 0), 0, 0), corner(face.at(b[0], b[1], 0), 32, 0),
                            corner(board.at(b[0], b[1], 0), 32, 32), corner(board.at(a[0], a[1], 0), 0, 32));
                }
            }
            board(board, clear ? wide / 2.0F - wall : x, clear ? wall : y0, clear ? high - wall : y1);
        }

        /** The board that speakers inside are on, {@code half} as far across, and from {@code y0} up to {@code y1}. */
        private void board(Plane board, float half, float y0, float y1) {
            int w = Math.max(1, Math.round(half * 2.0F * FINE));
            int h = Math.max(1, Math.round((y1 - y0) * FINE));
            Patch patch = m.patch("board", w, h, (u, v) -> {
                float cx = ((u + 0.5F) / w - 0.5F) * half * 2.0F / BoxDesign.PIXELS;
                float cy = (y1 - (v + 0.5F) / h * (y1 - y0)) / BoxDesign.PIXELS;
                for (BoxThing thing : design.things()) {
                    if (thing.kind() == Kind.CONE && Math.hypot(cx - thing.x(), cy - thing.y()) < Woofer.hole(design.get(BoxChoice.SIZE)) / 2.0F + 0.2F) {
                        return 0;
                    }
                }
                return clear ? shade(0xF4F6F8, 0.9F + 0.05F * ShapeMaker.hash(u, v, 82)) : shade(design.color(BoxChoice.COLOR).rgb, 0.75F + 0.12F * ShapeMaker.hash(u, v, 83));
            });
            for (int s = -1; s <= 1; s += 2) {
                float z = s < 0 ? -wall : 0.0F;
                put(TRIM, 0, patch, board.way(0, 0, s), corner(board.at(-half, y0, z), 0, h), corner(board.at(half, y0, z), w, h), corner(board.at(half, y1, z), w, 0), corner(board.at(-half, y1, z), 0, 0));
                if (!clear) {
                    break;
                }
            }
        }

        /** What there is to see in one you can see through: what it's stuffed with, and what holds it up. */
        private void inside() {
            int stuffed = design.get(BoxChoice.STUFFING);
            float x = wide / 2.0F - wall - 0.05F;
            if (stuffed > 0) {
                Patch fluff = m.patch("fluff", 64, 32, (u, v) -> shade(0xF1EFE8, 0.66F + 0.36F * com.reiko.cars.grips.GripPaint.smooth(u / 2.6F, v / 2.2F, 84) + 0.1F * ShapeMaker.hash(u, v, 85)));
                int tufts = Math.max(3, Math.round(wide * 0.8F));
                for (int i = 0; i < tufts; i++) {
                    float big = 0.7F + 0.6F * ShapeMaker.hash(i, 3, 86);
                    float far = 0.7F + 0.6F * ShapeMaker.hash(i, 4, 86);
                    straight(TRIM, DETAIL, fluff, Mth.lerp((float) i / tufts, -x, x), wall, wall + 0.05F, Mth.lerp((i + 1.0F) / tufts, -x, x), Math.min(tall - wall, wall + (tall - 2.0F * wall) * 0.2F * stuffed * big),
                            wall + Math.max(0.5F, deep * 0.1F) * far);
                }
            }
            Patch brace = m.patch("brace", 16, 32, (u, v) -> shade(0xBFE2EE, u < 1 || u > 14 ? 1.15F : 1.0F));
            for (int i = 0; i < design.get(BoxChoice.BRACES); i++) {
                float at = (i + 1.0F) / (design.get(BoxChoice.BRACES) + 1.0F) * 2.0F - 1.0F;
                float z = deep * 0.2F;
                straight(TRIM, DETAIL, brace, at * x - 0.12F, wall, z, at * x + 0.12F, tall - wall, z + 0.7F);
            }
        }

        /** A plain box, along the model's own ways, and leaning with the rest of it. */
        private void straight(int bone, int flags, Patch patch, float x0, float y0, float z0, float x1, float y1, float z1) {
            float[] low = {x0, y0, z0};
            float[] top = {x1, y1, z1};
            for (int axis = 0; axis < 3; axis++) {
                int a = (axis + 1) % 3;
                int b = (axis + 2) % 3;
                for (int s = 0; s < 2; s++) {
                    float[][] p = new float[4][];
                    for (int i = 0; i < 4; i++) {
                        float[] at = new float[3];
                        at[axis] = s == 0 ? low[axis] : top[axis];
                        at[a] = i == 1 || i == 2 ? top[a] : low[a];
                        at[b] = i >= 2 ? top[b] : low[b];
                        boolean flat = a != 1; // (its picture's grain goes along whatever isn't up)
                        p[i] = corner(leaned(at), (flat ? i == 1 || i == 2 : i >= 2) ? patch.width : 0, (flat ? i >= 2 : i == 1 || i == 2) ? 0 : patch.height);
                    }
                    float[] way = new float[3];
                    way[axis] = s == 0 ? -1.0F : 1.0F;
                    put(bone, flags, patch, way, p);
                }
            }
        }

        // ---- speakers ----

        /**
         * Something round on {@code on}, turned about its middle: {@code rings} has how far out of the board each is, and how far from the middle. The picture's as if looked at from
         * right in front, {@code fine} texels to the pixel, unless {@code round}, when it goes round it once and along it all.
         */
        private void turned(int bone, int flags, Patch patch, Plane on, float x, float y, int sides, boolean round, boolean inward, float[]... rings) {
            float all = 0.0F;
            for (int i = 1; i < rings.length; i++) {
                all += Math.hypot(rings[i][0] - rings[i - 1][0], rings[i][1] - rings[i - 1][1]);
            }
            float at = 0.0F;
            for (int i = 1; i < rings.length; i++) {
                float[] a = rings[i - 1];
                float[] b = rings[i];
                float next = at + (float) Math.hypot(b[0] - a[0], b[1] - a[1]);
                for (int k = 0; k < sides; k++) {
                    double t0 = 2.0 * Math.PI * k / sides;
                    double t1 = 2.0 * Math.PI * (k + 1) / sides;
                    double mid = (t0 + t1) / 2.0;
                    // (It looks to the left of the way the rings go, in or out.)
                    float out = b[0] - a[0];
                    float along = -(b[1] - a[1]);
                    float turn = inward ? -1.0F : 1.0F;
                    float[] way = on.way((float) Math.cos(mid) * out * turn, (float) Math.sin(mid) * out * turn, along * turn);
                    List<float[]> corners = new ArrayList<>(4);
                    corners.add(at(patch, on, x, y, t0, a, round, k / (float) sides, at / all));
                    corners.add(at(patch, on, x, y, t1, a, round, (k + 1.0F) / sides, at / all));
                    if (b[1] > 0.0F) {
                        corners.add(at(patch, on, x, y, t1, b, round, (k + 1.0F) / sides, next / all));
                    }
                    corners.add(at(patch, on, x, y, t0, b, round, k / (float) sides, next / all));
                    if (a[1] <= 0.0F) {
                        corners.remove(1);
                    }
                    m.face(bone, flags, 0, patch, corners, way);
                }
                at = next;
            }
        }

        private static float[] at(Patch patch, Plane on, float x, float y, double turn, float[] ring, boolean round, float share, float along) {
            float cos = (float) Math.cos(turn) * ring[1];
            float sin = (float) Math.sin(turn) * ring[1];
            float[] at = on.at(x + cos, y + sin, ring[0]);
            return round ? corner(at, share * patch.width, along * patch.height)
                    : corner(at, Mth.clamp(patch.width / 2.0F + cos * SHARP, 0.0F, patch.width), Mth.clamp(patch.height / 2.0F - sin * SHARP, 0.0F, patch.height));
        }

        private void speaker(Plane on, float x, float y) {
            float r = called(design);
            float frame = Woofer.across(design.get(BoxChoice.SIZE)) * BoxDesign.PIXELS / 2.0F;
            float half = frame * SHARP;
            int across = Math.round(half * 2.0F);
            Patch front = m.patch("speaker", across, across, (u, v) -> {
                float dx = u + 0.5F - across / 2.0F;
                float dy = v + 0.5F - across / 2.0F;
                return BoxPaint.speaker(design, (float) Math.hypot(dx, dy) / SHARP / r, dx, dy);
            });
            float thick = 0.2F;
            float out = ROLL_OUT * r;
            turned(TRIM, 0, front, on, x, y, SIDES, false, false, new float[] {0.0F, frame}, new float[] {thick - 0.06F, frame}, new float[] {thick, frame - 0.07F}, new float[] {thick, out + 0.02F}, new float[] {-0.3F, out + 0.02F});
            // What moves: a skirt behind its soft edge, for when it's out, that edge, the cone, and what's in the middle of it.
            float in = rollIn(design) * r;
            float cap = cap(design) * r;
            float roll = (out - in) * 0.62F;
            float sinks = (in - cap) * (design.get(BoxChoice.CAP) == BoxChoice.FLAT ? 0.34F : 0.62F);
            float[][] moves = new float[7][];
            moves[0] = new float[] {-THROW, out - 0.05F};
            for (int i = 0; i <= 4; i++) {
                moves[i + 1] = new float[] {0.02F + roll * Mth.sin(Mth.PI * i / 4.0F), out - 0.05F + (in - out + 0.05F) * (0.5F - 0.5F * Mth.cos(Mth.PI * i / 4.0F))};
            }
            moves[6] = new float[] {-sinks, cap};
            turned(CONES, 0, front, on, x, y, SIDES, false, false, moves);
            float[][] middle = switch (design.get(BoxChoice.CAP)) {
                case BoxChoice.FLAT -> new float[][] {{-sinks, cap}, {-sinks + 0.1F * r, cap * 0.94F}, {-sinks + 0.16F * r, cap * 0.6F}, {-sinks + 0.18F * r, 0.0F}};
                case BoxChoice.BULLET -> new float[][] {{-sinks, cap}, {-sinks + 0.2F * r, cap * 0.92F}, {-sinks + 0.36F * r, cap * 0.62F}, {-sinks + 0.46F * r, 0.0F}};
                default -> new float[][] {{-sinks, cap}, {-sinks + 0.12F * r, cap * 0.86F}, {-sinks + 0.2F * r, cap * 0.52F}, {-sinks + 0.23F * r, 0.0F}};
            };
            if (design.get(BoxChoice.CAP) == BoxChoice.BULLET) {
                int rgb = design.color(BoxChoice.CAP_COLOR).rgb;
                turned(CONES, 0, m.patch("bullet", 32, 16, (u, v) -> shade(rgb, 0.78F + 0.022F * v + (u == 6 || u == 7 ? 0.4F : u > 18 && u < 24 ? 0.12F : 0.0F))), on, x, y, 16, true, false, middle);
            } else {
                turned(CONES, 0, front, on, x, y, 20, false, false, middle);
            }
            if (clear || band) {
                back(on, x, y, r);
            }
            if (design.is(BoxChoice.GRILLE)) {
                Patch grille = m.patch("grille", across, across, (u, v) -> {
                    float dx = u + 0.5F - across / 2.0F;
                    float dy = v + 0.5F - across / 2.0F;
                    return BoxPaint.grille(design, (float) Math.hypot(dx, dy) * 2.0F / across, dx, dy);
                });
                float up = THROW + roll + 0.16F;
                turned(TRIM, 0, grille, on, x, y, SIDES, false, true, new float[] {0.05F, frame + 0.03F}, new float[] {up - 0.06F, frame + 0.03F});
                turned(TRIM, 0, grille, on, x, y, SIDES, false, false, new float[] {0.05F, frame + 0.05F}, new float[] {up - 0.1F, frame + 0.05F}, new float[] {up, frame - 0.1F}, new float[] {up + 0.12F, r * 0.5F}, new float[] {up + 0.16F, 0.0F});
            }
        }

        /** Behind a speaker, where there's any seeing it: its basket and its magnet. */
        private void back(Plane on, float x, float y, float r) {
            float far = design.model().deep(design.get(BoxChoice.SIZE)) * BoxDesign.PIXELS;
            float magnet = r * (design.model() == Woofer.THRIFT ? 0.4F : design.model() == Woofer.STREET ? 0.52F : 0.66F);
            float thick = Math.min(far * 0.45F, magnet * 0.9F);
            Patch basket = m.patch("basket", 96, 24, (u, v) -> v < 13 && u % 16 > 4 && v > 3 ? shade(0x15161A, 1.0F) : v < 15 ? shade(0x3A3D43, 1.0F + 0.1F * ShapeMaker.hash(u, v, 91)) : v == 18 || v == 19
                    ? shade(design.color(BoxChoice.RING).rgb, 0.9F) : shade(0x24262B, 1.0F + 0.3F * (u % 16 < 2 ? 1 : 0)));
            turned(TRIM, 0, basket, on, x, y, 16, true, true, new float[] {-wall * (clear ? 1.0F : 0.5F), r * 0.93F}, new float[] {-(far - thick), magnet * 0.8F}, new float[] {-(far - thick), magnet}, new float[] {-far, magnet},
                    new float[] {-far - 0.05F, magnet * 0.3F}, new float[] {-far - 0.05F, 0.0F});
        }

        private void tweeter(float x, float y) {
            float r = 4.6F * BoxDesign.PIXELS;
            int across = Math.round(r * 2.0F * SHARP);
            Patch patch = m.patch("tweeter", across, across, (u, v) -> {
                float dx = u + 0.5F - across / 2.0F;
                float dy = v + 0.5F - across / 2.0F;
                float far = (float) Math.hypot(dx, dy) * 2.0F / across;
                return far > 0.62F ? shade(design.color(BoxChoice.RING).rgb, far > 0.9F ? 0.8F : 1.0F - 0.1F * (dx + dy) / across) : far > 0.5F ? shade(0x15161A, 1.0F)
                        : shade(design.color(BoxChoice.CAP_COLOR).rgb, 0.85F + 0.4F * Math.max(0.0F, 1.0F - (float) Math.hypot(dx + across * 0.09F, dy + across * 0.1F) / across * 6.0F));
            });
            turned(TRIM, DETAIL, patch, face, x, y, 16, false, false, new float[] {0.0F, r}, new float[] {0.12F, r * 0.96F}, new float[] {0.14F, r * 0.62F}, new float[] {0.02F, r * 0.5F}, new float[] {0.16F, r * 0.34F}, new float[] {0.22F, 0.0F});
        }

        // ---- ports ----

        /** How far into it a port can be seen to go. */
        private float portGoes() {
            return Math.max(0.6F, Math.min(design.portLong() * BoxDesign.PIXELS, (band ? inset : room) - wall - 0.5F));
        }

        private void port(float x, float y) {
            int rgb = design.color(BoxChoice.PORT_COLOR).rgb;
            float goes = portGoes();
            boolean lit = design.light() == BoxChoice.INSIDE;
            Patch end = lit ? m.patch("lit", 8, 8, (u, v) -> shade(design.color(BoxChoice.LIGHT_COLOR).rgb, 1.0F)) : m.patch("black", 8, 8, (u, v) -> 0xFF08080A);
            Patch tube = m.patch("tube", 32, 24, (u, v) -> v < 5 ? shade(rgb, 1.08F - 0.04F * v) : shade(lit ? ShapeMaker.mix(rgb, design.color(BoxChoice.LIGHT_COLOR).rgb, 0.3F + 0.02F * v) : rgb, lit ? 0.75F : Math.max(0.12F, 0.72F - 0.035F * (v - 5))));
            if (design.is(BoxChoice.SLOT)) {
                float w = design.portWide() * BoxDesign.PIXELS / 2.0F;
                float h = design.portTall() * BoxDesign.PIXELS / 2.0F;
                float lip = BoxThing.LIP * BoxDesign.PIXELS;
                for (int k = 0; k < 4; k++) { // its rim, and then the four sides of the way in
                    float sx = k == 0 ? 1 : k == 1 ? -1 : 0;
                    float sy = k == 2 ? 1 : k == 3 ? -1 : 0;
                    float[][] rings = {{0.0F, lip}, {0.1F, lip}, {0.12F, 0.0F}, {-goes, 0.0F}};
                    float at = 0.0F;
                    for (int i = 1; i < rings.length; i++) {
                        float[] a = rings[i - 1];
                        float[] b = rings[i];
                        float next = i == 1 ? 1.0F : i == 2 ? 5.0F : 24.0F;
                        float[][] p = new float[4][];
                        for (int c = 0; c < 4; c++) {
                            float[] ring = c < 2 ? a : b;
                            float side = c == 1 || c == 2 ? 1.0F : -1.0F;
                            float px = sx != 0 ? sx * (w + ring[1]) : side * (w + ring[1]);
                            float py = sy != 0 ? sy * (h + ring[1]) : side * (h + ring[1]);
                            p[c] = corner(face.at(x + px, y + py, ring[0]), side > 0 ? 32 : 0, c < 2 ? at : next);
                        }
                        float[] way = i == 1 ? face.way(sx, sy, 0) : i == 2 ? face.out() : face.way(-sx, -sy, 0);
                        put(TRIM, 0, tube, way, p);
                        at = next;
                    }
                }
                put(lit ? GLOW : TRIM, 0, end, face.out(), corner(face.at(x - w, y - h, -goes), 0, 0), corner(face.at(x + w, y - h, -goes), 8, 0), corner(face.at(x + w, y + h, -goes), 8, 8), corner(face.at(x - w, y + h, -goes), 0, 8));
                if (clear || band) {
                    float[] a = {x - w - 0.08F, y - h - 0.08F};
                    float[] b = {x + w + 0.08F, y + h + 0.08F};
                    float[][] around = {{a[0], a[1]}, {b[0], a[1]}, {b[0], b[1]}, {a[0], b[1]}};
                    for (int i = 0; i < 4; i++) {
                        float[] p = around[i];
                        float[] q = around[(i + 1) % 4];
                        put(TRIM, 0, shell(rgb), face.way(i == 1 ? 1 : i == 3 ? -1 : 0, i == 0 ? -1 : i == 2 ? 1 : 0, 0), corner(face.at(p[0], p[1], -0.1F), 0, 0), corner(face.at(q[0], q[1], -0.1F), 32, 0),
                                corner(face.at(q[0], q[1], -goes), 32, 16), corner(face.at(p[0], p[1], -goes), 0, 16));
                    }
                }
                return;
            }
            float r = design.portWide() * BoxDesign.PIXELS / 2.0F;
            float lip = r + BoxThing.LIP * BoxDesign.PIXELS;
            turned(TRIM, 0, tube, face, x, y, 24, true, false, new float[] {0.0F, lip}, new float[] {0.1F, lip - 0.03F}, new float[] {0.12F, r + 0.06F}, new float[] {-0.04F, r}, new float[] {-goes, r});
            turned(lit ? GLOW : TRIM, 0, end, face, x, y, 16, true, false, new float[] {-goes, r}, new float[] {-goes, 0.0F});
            if (clear || band) {
                turned(TRIM, 0, shell(rgb), face, x, y, 20, true, true, new float[] {-0.1F, r + 0.07F}, new float[] {-goes, r + 0.07F}, new float[] {-goes, r});
            }
        }

        private Patch shell(int rgb) {
            return m.patch("shell", 32, 16, (u, v) -> shade(rgb, 0.8F + 0.12F * Mth.cos(u / 32.0F * 2.0F * Mth.PI)));
        }

        // ---- what's on the outside ----

        private void letters(float x, float y) {
            float[] half = BoxThing.half(design, Kind.LETTERS);
            float w = half[0] * BoxDesign.PIXELS;
            float h = half[1] * BoxDesign.PIXELS;
            // (A texel to each square of a letter.)
            int high = Math.round(half[1] * 2.0F * WheelLetters.HEIGHT / BoxThing.plate(design));
            int across = Math.round(half[0] * 2.0F * WheelLetters.HEIGHT / BoxThing.plate(design)) / 2 * 2 + WheelLetters.width(design.letters()) % 2;
            Patch patch = m.patch("letters", across, high, (u, v) -> BoxPaint.plate(design, u, v, across, high));
            put(TRIM, 0, patch, face.out(), corner(face.at(x - w, y - h, 0.07F), 0, high), corner(face.at(x + w, y - h, 0.07F), across, high), corner(face.at(x + w, y + h, 0.07F), across, 0), corner(face.at(x - w, y + h, 0.07F), 0, 0));
        }

        private void corners() {
            int kind = design.get(BoxChoice.CORNERS);
            int rgb = design.color(BoxChoice.CORNER_COLOR).rgb;
            float x = wide / 2.0F;
            float[] low = {-x, 0.0F, 0.0F};
            float[] top = {x, tall, deep};
            float over = 0.05F;
            if (kind == BoxChoice.CAPS) {
                float size = Math.min(1.3F, Math.min(tall, deep - slant) * 0.3F);
                int n = Math.round(size * 12.0F);
                // Rounded off, on each of the three sides, and with a screw in it.
                Patch patch = m.patch("corner", n, n, (u, v) -> {
                    float far = (float) Math.hypot(u + 0.5F, v + 0.5F) / n;
                    float screw = (float) Math.hypot(u + 0.5F - n * 0.42F, v + 0.5F - n * 0.42F);
                    return far > 1.0F ? 0 : screw < 1.0F ? shade(rgb, 0.35F) : screw < 2.0F ? shade(rgb, 0.75F) : far > 0.93F || u == 0 || v == 0 ? shade(rgb, 1.2F) : BoxPaint.metal(rgb, u, v);
                });
                for (int k = 0; k < 8; k++) {
                    for (int axis = 0; axis < 3; axis++) {
                        int a = (axis + 1) % 3;
                        int b = (axis + 2) % 3;
                        float[][] p = new float[4][];
                        for (int i = 0; i < 4; i++) {
                            float[] at = new float[3];
                            at[axis] = (k >> axis & 1) != 0 ? top[axis] + over : low[axis] - over;
                            float u = i == 1 || i == 2 ? size : -over;
                            float v = i >= 2 ? size : -over;
                            at[a] = (k >> a & 1) != 0 ? top[a] - u : low[a] + u;
                            at[b] = (k >> b & 1) != 0 ? top[b] - v : low[b] + v;
                            p[i] = corner(leaned(at), Math.max(0.0F, u) / size * n, Math.max(0.0F, v) / size * n);
                        }
                        float[] way = new float[3];
                        way[axis] = (k >> axis & 1) != 0 ? 1.0F : -1.0F;
                        put(TRIM, DETAIL, patch, way, p);
                    }
                }
            } else if (kind == BoxChoice.EDGED) {
                float size = Math.min(0.55F, Math.min(tall, deep - slant) * 0.14F);
                Patch patch = m.patch("edging", 96, 8, (u, v) -> u % 24 == 12 && (v == 4 || v == 3) ? shade(rgb, 0.4F) : v == 0 || v == 7 ? shade(rgb, v == 0 ? 1.22F : 0.8F) : BoxPaint.metal(rgb, u, v));
                for (int axis = 0; axis < 3; axis++) {
                    int a = (axis + 1) % 3;
                    int b = (axis + 2) % 3;
                    for (int k = 0; k < 4; k++) {
                        for (int side = 0; side < 2; side++) { // (on both of the sides that meet there)
                            int flat = side == 0 ? a : b;
                            int other = side == 0 ? b : a;
                            boolean onFlat = (k >> side & 1) != 0;
                            boolean onOther = (k >> 1 - side & 1) != 0;
                            float[][] p = new float[4][];
                            for (int i = 0; i < 4; i++) {
                                float[] at = new float[3];
                                at[axis] = i == 1 || i == 2 ? top[axis] + over : low[axis] - over;
                                at[flat] = onFlat ? top[flat] + over : low[flat] - over;
                                float in = i >= 2 ? size : -over;
                                at[other] = onOther ? top[other] - in : low[other] + in;
                                p[i] = corner(leaned(at), i == 1 || i == 2 ? 96 : 0, i >= 2 ? 8 : 0);
                            }
                            float[] way = new float[3];
                            way[flat] = onFlat ? 1.0F : -1.0F;
                            put(TRIM, DETAIL, patch, way, p);
                        }
                    }
                }
            }
        }

        private void lights(Plane board) {
            int light = design.light();
            if (light == BoxChoice.NO_LIGHT) {
                return;
            }
            int rgb = design.color(BoxChoice.LIGHT_COLOR).rgb;
            Patch glow = m.patch("glow", 8, 8, (u, v) -> shade(rgb, 1.0F));
            if (light == BoxChoice.RINGS) {
                float r = Woofer.across(design.get(BoxChoice.SIZE)) * BoxDesign.PIXELS / 2.0F;
                for (BoxThing thing : design.things()) {
                    if (thing.kind() == Kind.CONE) {
                        turned(GLOW, 0, glow, board, thing.x() * BoxDesign.PIXELS, thing.y() * BoxDesign.PIXELS, SIDES, true, false, new float[] {0.0F, r + 0.13F}, new float[] {0.1F, r + 0.1F}, new float[] {0.1F, r - 0.02F});
                    }
                }
                return;
            }
            // A strip all the way round: on the front, or inside, along the back of the box or round what's behind the window.
            boolean inside = light == BoxChoice.INSIDE;
            if (inside && !clear && !band) {
                return; // (it's what's at the end of the port)
            }
            Plane on = inside ? face.in(band ? inset - 0.06F : room - wall - 0.06F) : face;
            float in = inside ? (band && !clear ? EDGE : wall) + 0.05F : 0.3F;
            float w = 0.22F;
            float x = wide / 2.0F - in;
            float y0 = in;
            float y1 = high - in;
            float z = inside ? 0.05F : 0.06F;
            float[][] strips = {{-x, y0, x, y0 + w}, {-x, y1 - w, x, y1}, {-x, y0 + w, -x + w, y1 - w}, {x - w, y0 + w, x, y1 - w}};
            for (float[] s : strips) {
                put(GLOW, 0, glow, on.out(), corner(on.at(s[0], s[1], z), 0, 0), corner(on.at(s[2], s[1], z), 8, 0), corner(on.at(s[2], s[3], z), 8, 8), corner(on.at(s[0], s[3], z), 0, 8));
            }
        }

        /** Where the wires go in: a cup in its left side with a red post and a black one. */
        private void plug() {
            float half = Math.min(0.62F, tall * 0.2F);
            float y = Math.min(tall * 0.35F, 2.0F);
            float z = (deep - slant) * 0.35F;
            Patch cup = m.patch("cup", 20, 20, (u, v) -> {
                float dx = u + 0.5F - 10.0F;
                float dy = v + 0.5F - 10.0F;
                float far = (float) Math.hypot(dx, dy);
                return far > 10.0F ? 0 : far > 8.3F ? shade(0x3A3C41, 1.1F - dy * 0.02F) : Math.hypot(Math.abs(dx) - 3.4F, dy) < 1.9F ? shade(dx < 0 ? 0xC3221E : 0x050506, Math.hypot(Math.abs(dx) - 3.4F, dy) < 0.9F ? 1.5F : 1.0F)
                        : shade(0x17181B, 1.0F);
            });
            float x = -wide / 2.0F - 0.04F;
            put(TRIM, DETAIL, cup, new float[] {-1, 0, 0}, corner(new float[] {x, y - half, z - half}, 0, 20), corner(new float[] {x, y - half, z + half}, 20, 20), corner(new float[] {x, y + half, z + half}, 20, 0),
                    corner(new float[] {x, y + half, z - half}, 0, 0));
        }
    }
}
