package com.reiko.cars.mufflers;

import static com.reiko.cars.wheels.WheelMaker.BODY;
import static com.reiko.cars.wheels.WheelMaker.DETAIL;
import static com.reiko.cars.wheels.WheelMaker.TRIM;
import static com.reiko.cars.wheels.WheelMaker.hash;
import static com.reiko.cars.wheels.WheelMaker.mix;
import static com.reiko.cars.wheels.WheelMaker.shade;
import static com.reiko.cars.wheels.WheelMaker.smooth;

import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.mufflers.MufflerDesign.Extra;
import com.reiko.cars.mufflers.MufflerDesign.Finish;
import com.reiko.cars.mufflers.MufflerDesign.Metal;
import com.reiko.cars.mufflers.MufflerDesign.Room;
import com.reiko.cars.mufflers.MufflerDesign.Shell;
import com.reiko.cars.sound.Muffling.Kind;
import com.reiko.cars.wheels.WheelMaker;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What mufflers of people's own look like: as wide, as tall and as long as they're drawn, a rib round each wall inside, ends rolled on, and rivets round one that can
 * be opened up to pack it again. All in model pixels about its middle, with the engine off toward -z and the way out toward +z; "up" is the same on end, for stacks.
 */
public final class MufflerShapes {
    /** Which way it lies: along a car, or on end. */
    public static final String BACK = "back";
    public static final String UP = "up";
    private static final int KEPT = 90;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    /** Texels to each of the model's pixels. */
    private static final float FINE = 6.0F;
    /** How far its necks stick out: the pipes on a car are made to meet them there. */
    private static final float NECK = 0.7F;
    /** Half of how thick one is at least that stands round a chimney. */
    private static final float CHIMNEY = 1.85F;
    private static final int ROUND = 10;
    /** What paint goes over. */
    private static final int PRIMED = 0xECECEE;
    private static final int STEEL = 0xA6AAB2;

    private MufflerShapes() {
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of, lying the way {@code model} says. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                MufflerDesign design = MufflerDesign.of(shape.substring(shape.indexOf('#') + 1));
                mesh = new Maker(design == null ? MufflerDesign.plain() : design, model.equals(UP)).make().make(shape, model);
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    /** One that's being made. */
    private static final class Maker {
        private final MufflerDesign design;
        private final boolean up;
        private final WheelMaker m = new WheelMaker();
        /** Half of how wide, tall and long it is; and how thick its pipe is, from its middle. */
        private final float w;
        private final float h;
        private final float half;
        private final float r;
        private final float[][] outline;
        /** How far round it is to each corner, and all the way. */
        private final float[] round;

        private Maker(MufflerDesign design, boolean up) {
            this.design = design;
            this.up = up;
            // (Round a chimney a thin one's drawn as fat as it takes to be seen: it goes round the pipe there, not on the end of it.)
            float least = up ? CHIMNEY : 0.0F;
            this.w = Math.max(design.wide() / MufflerDesign.INCHES / 2.0F, design.shell() == Shell.ROUND ? least : least * 1.15F);
            this.h = Math.max(design.tall() / MufflerDesign.INCHES / 2.0F, least);
            this.half = design.length() * 0.5F / MufflerDesign.INCHES / 2.0F;
            this.r = design.inches() / MufflerDesign.INCHES / 2.0F;
            this.outline = outline();
            this.round = new float[outline.length + 1];
            for (int i = 0; i < outline.length; i++) {
                float[] a = outline[i];
                float[] b = outline[(i + 1) % outline.length];
                round[i + 1] = round[i] + (float) Math.hypot(b[0] - a[0], b[1] - a[1]);
            }
        }

        /** What it looks like from its end: corners from the top, clockwise. */
        private float[][] outline() {
            if (design.shell() == Shell.BOX) {
                float c = Math.min(0.4F, h * 0.34F);
                return new float[][] {{-w + c, h}, {w - c, h}, {w, h - c}, {w, -h + c}, {w - c, -h}, {-w + c, -h}, {-w, -h + c}, {-w, h - c}};
            }
            // (An oval's two halves of a circle with a flat between them; a round one has no flat.)
            float flat = design.shell() == Shell.ROUND ? 0.0F : Math.max(0.0F, w - h);
            int each = 6;
            float[][] out = new float[flat > 0.01F ? 2 * each + 2 : 2 * each][];
            int at = 0;
            for (int side = 0; side < 2; side++) {
                for (int i = 0; i <= each; i++) {
                    if (flat <= 0.01F && i == each) {
                        continue;
                    }
                    double turn = Math.PI * (side + (double) i / each);
                    out[at++] = new float[] {(side == 0 ? flat : -flat) + h * (float) Math.sin(turn), h * (float) Math.cos(turn)};
                }
            }
            return out;
        }

        private WheelMaker make() {
            body();
            end(-1.0F);
            end(1.0F);
            ribs();
            if (design.isPacked()) {
                rivets();
            }
            plate();
            if (design.extra() == Extra.VALVE) {
                valve();
            } else if (design.extra() == Extra.WHISTLE) {
                whistle();
            }
            return m;
        }

        /** Corner {@code i} of it at {@code z}, {@code more} further out than it is. */
        private float[] corner(int i, float more, float z) {
            float[] at = outline[i % outline.length];
            return new float[] {at[0] * (w + more) / w, at[1] * (h + more) / h, z};
        }

        /** All the way round it from {@code z0} to {@code z1}, that much further out than it is at each, with {@code skin} on it from {@code v0} to {@code v1}. */
        private void loft(int bone, int flags, WheelMaker.Patch skin, float z0, float more0, float z1, float more1, float v0, float v1) {
            float whole = round[outline.length];
            for (int i = 0; i < outline.length; i++) {
                float[] a = corner(i, more0, z0);
                float[] b = corner(i + 1, more0, z0);
                float[] c = corner(i + 1, more1, z1);
                float[] d = corner(i, more1, z1);
                float[] looks = {a[0] / w / w + b[0] / w / w, a[1] / h / h + b[1] / h / h, (more0 - more1) * Math.signum(z1 - z0) * 3.0F};
                quad(bone, flags, skin, a, b, c, d, round[i] / whole * skin.width, v0, round[i + 1] / whole * skin.width, v1, looks);
            }
        }

        // ---- the shell ----

        private boolean isPainted() {
            return design.finish() == Finish.PAINTED;
        }

        private void body() {
            int tall = Math.max(2, Math.round(2.0F * half * FINE));
            int wide = Math.round(round[outline.length] * FINE);
            WheelMaker.Patch skin = m.patch("shell", wide, tall, (x, y) -> skin(x, y, wide, tall));
            loft(isPainted() ? BODY : TRIM, 0, skin, -half + 0.2F, 0.0F, half - 0.2F, 0.0F, 0.2F * FINE, tall - 0.2F * FINE);
        }

        /** What color the shell is at a texel, {@code x} round it from the top and {@code y} along it from the engine's end. */
        private int skin(int x, int y, int wide, int tall) {
            float s = (y + 0.5F) / FINE;
            float near = 9.0F; // (how far from the closest wall, or end)
            float at = 0.0F;
            for (Room room : design.rooms()) {
                at += room.length() * 0.5F / MufflerDesign.INCHES;
                near = Math.min(near, Math.abs(s - at));
            }
            near = Math.min(near, s);
            Metal metal = design.metal();
            // Which way it looks: brighter up, darker down, as something shiny is.
            float turn = (x + 0.5F) / wide;
            float shine = 0.5F + 0.5F * (float) Math.cos(turn * 2.0 * Math.PI);
            if (isPainted()) {
                return shade(PRIMED, 0.95F + 0.05F * hash(x, y, 11) + (near < 0.12F ? -0.1F : 0.0F));
            }
            if (design.finish() == Finish.BLACK) {
                return shade(0x2A2B2F, 0.9F + 0.16F * hash(x, y, 13) + (near < 0.12F ? 0.25F : 0.0F));
            }
            boolean polished = design.finish() == Finish.POLISHED;
            if (metal == Metal.CARBON) {
                // Twill: each thread goes over two and under two, and one over from the row before.
                boolean over = ((x + y) & 3) < 2;
                int thread = over ? 0x3A3D43 : 0x202226;
                return shade(thread, 0.92F + 0.1F * hash(x, y, 17) + (polished ? 0.5F * smooth(0.86F, 1.0F, shine) + 0.12F * shine : 0.0F));
            }
            float light = polished ? 0.84F + 0.2F * shine + 0.16F * smooth(0.8F, 0.95F, shine) - 0.14F * smooth(0.42F, 0.5F, shine) * (1.0F - smooth(0.5F, 0.62F, shine)) + 0.02F * hash(x, y, 19)
                    : 0.9F + 0.08F * hash(x / 7, y, 21) + 0.05F * hash(x, y, 23);
            int color = metal.color;
            if (metal == Metal.ALUMINIZED) {
                light = polished ? light * 0.94F : 0.88F + 0.13F * hash(x / 2, y / 2, 25) + 0.04F * hash(x, y, 27);
            } else if (metal == Metal.TITANIUM) {
                // Straw, purple and blue where the heat comes in, and a little of it by each weld.
                float heat = Math.max(1.0F - s / (0.45F * tall / FINE), 0.0F) + 0.08F * (hash(x / 3, y / 2, 29) - 0.5F);
                color = mix(color, tint(heat), smooth(0.05F, 0.4F, heat) * 0.85F);
                if (near < 0.4F) {
                    color = mix(tint(1.0F - near / 0.4F), color, smooth(0.2F, 1.0F, near / 0.4F));
                }
            }
            return shade(near < 0.09F ? mix(color, 0x6E7076, 0.4F) : color, near < 0.09F ? (x & 1) == 0 ? 1.0F : 0.76F : light);
        }

        /** What color titanium goes, for how hot it's been, 0 to 1. */
        private static int tint(float heat) {
            int[] hues = {0xC3B08C, 0xC79A52, 0x9A62A8, 0x4C6FC0, 0x5C93C8};
            float at = Math.clamp(heat, 0.0F, 1.0F) * (hues.length - 1);
            int i = Math.min(hues.length - 2, (int) at);
            return mix(hues[i], hues[i + 1], at - i);
        }

        /** What its ends and ribs are of: the same as the rest, but for carbon fiber, which there's no rolling. */
        private int plain() {
            return isPainted() ? PRIMED : design.finish() == Finish.BLACK ? 0x2A2B2F : design.metal() == Metal.CARBON ? Metal.TITANIUM.color : design.metal().color;
        }

        /** One end: the seam that's rolled round it, the plate it's rolled onto, and the neck out of that. */
        private void end(float way) {
            int bone = isPainted() ? BODY : TRIM;
            int color = plain();
            boolean hot = way < 0.0F && design.metal().ordinal() >= Metal.TITANIUM.ordinal() && !isPainted() && design.finish() != Finish.BLACK;
            WheelMaker.Patch seam = m.patch("seam" + (hot ? "hot" : ""), 40, 3, (x, y) -> shade(hot ? mix(color, tint(0.75F), 0.55F) : color, (y == 1 ? 1.08F : 0.84F) + 0.05F * hash(x, y, 31)));
            float out = 0.09F;
            loft(bone, 0, seam, way * (half - 0.26F), 0.0F, way * (half - 0.18F), out, 0, 1);
            loft(bone, 0, seam, way * (half - 0.18F), out, way * half, out * 0.8F, 1, 2);
            loft(bone, DETAIL, seam, way * half, out * 0.8F, way * (half - 0.05F), -0.1F, 2, 3);
            WheelMaker.Patch plate = m.patch("endplate" + (hot ? "hot" : ""), Math.round(2.0F * w * FINE), Math.round(2.0F * h * FINE), (x, y) -> {
                float far = (float) Math.hypot(((x + 0.5F) / FINE - w), (y + 0.5F) / FINE - h);
                int to = hot ? mix(tint(1.0F - 0.6F * Math.min(1.0F, far / Math.max(w, 0.1F))), color, 0.3F) : color;
                boolean pressed = Math.abs(far - r - 0.34F) < 0.1F;
                return shade(far < r + 0.14F ? mix(to, 0x74767C, 0.3F) : to, (pressed ? 0.98F : 0.84F) + 0.07F * hash(x, y, 33));
            });
            // (A fan of it from the middle: two sides at a time.)
            float z = way * (half - 0.05F);
            int n = outline.length;
            for (int i = 0; i < n; i += 2) {
                float[][] p = {{0, 0, z}, corner(i, -0.1F, z), corner(i + 1, -0.1F, z), corner(i + 2, -0.1F, z)};
                fan(bone, plate, p, way);
            }
            neck(0.0F, r, way * (half - 0.08F), way * (half + NECK), way);
        }

        /** Four corners of an end plate, with whatever of its picture is there: each corner's place in it goes by where it is. */
        private void fan(int bone, WheelMaker.Patch plate, float[][] p, float way) {
            // (A face takes a square of its picture; this one's round enough that nobody can tell.)
            float u0 = Float.MAX_VALUE;
            float v0 = Float.MAX_VALUE;
            float u1 = 0.0F;
            float v1 = 0.0F;
            for (float[] at : p) {
                float u = Math.clamp((at[0] + w) * FINE, 0.0F, plate.width);
                float v = Math.clamp((h - at[1]) * FINE, 0.0F, plate.height);
                u0 = Math.min(u0, u);
                u1 = Math.max(u1, u);
                v0 = Math.min(v0, v);
                v1 = Math.max(v1, v);
            }
            quad(bone, 0, plate, p[0], p[1], p[2], p[3], u0, v0, Math.max(u1, u0 + 1.0F), Math.max(v1, v0 + 1.0F), new float[] {0, 0, way});
        }

        /** A pipe from {@code z0} to {@code z1} at {@code x}, open at the end that looks {@code way}. */
        private void neck(float x, float wide, float z0, float z1, float way) {
            boolean hot = way < 0.0F;
            WheelMaker.Patch skin = m.patch("neck" + wide + hot, 20, 5, (u, v) -> shade(hot ? mix(STEEL, 0xA98A5E, 0.45F) : STEEL, (v == 0 ? 0.6F : 0.92F) + 0.09F * hash(u, v, 35)));
            WheelMaker.Patch dark = m.patch("hole", 4, 4, (u, v) -> shade(0x18191C, 0.9F + 0.3F * hash(u, v, 41)));
            for (int i = 0; i < ROUND; i++) {
                float[] a = ring(x, wide, i, z0);
                float[] b = ring(x, wide, i + 1, z0);
                quad(TRIM, 0, skin, a, b, ring(x, wide, i + 1, z1), ring(x, wide, i, z1), i * 2.0F, 0, i * 2.0F + 2.0F, 5, new float[] {a[0] + b[0] - 2.0F * x, a[1] + b[1], 0});
                if (i % 2 == 0) {
                    quad(TRIM, 0, dark, new float[] {x, 0, z1}, ring(x, wide - 0.05F, i, z1), ring(x, wide - 0.05F, i + 1, z1), ring(x, wide - 0.05F, i + 2, z1), 0, 0, 4, 4, new float[] {0, 0, way});
                }
            }
        }

        private static float[] ring(float x, float wide, int i, float z) {
            double turn = 2.0 * Math.PI * i / ROUND;
            return new float[] {x + wide * (float) Math.sin(turn), wide * (float) Math.cos(turn), z};
        }

        // ---- what's on it ----

        /** A rib round it at each wall there is inside: a strap round carbon fiber. */
        private void ribs() {
            int color = plain();
            boolean strap = design.metal() == Metal.CARBON;
            WheelMaker.Patch rib = m.patch("rib", 40, 2, (x, y) -> shade(color, (y == 0 ? 1.06F : 0.82F) + 0.05F * hash(x, y, 43)));
            float at = -half;
            for (int i = 0; i + 1 < design.rooms().size(); i++) {
                at += design.rooms().get(i).length() * 0.5F / MufflerDesign.INCHES;
                float wide = strap ? 0.13F : 0.08F;
                int bone = isPainted() ? BODY : TRIM;
                loft(bone, DETAIL, rib, at - wide, 0.01F, at, 0.06F, 0, 1);
                loft(bone, DETAIL, rib, at, 0.06F, at + wide, 0.01F, 1, 2);
            }
        }

        /** What holds the tail end on, so that it can come off again. */
        private void rivets() {
            WheelMaker.Patch head = m.patch("rivet", 2, 2, (x, y) -> shade(0xD9DCE2, 0.86F + 0.14F * hash(x, y, 45)));
            float z = half - 0.42F;
            int n = outline.length;
            for (int i = 0; i < n; i++) {
                float[] a = corner(i, 0.0F, z);
                float[] b = corner(i + 1, 0.0F, z);
                float far = (float) Math.hypot(b[0] - a[0], b[1] - a[1]);
                int many = Math.max(1, Math.round(far / 0.9F));
                if (far < 0.4F || far < 0.7F && i % 2 == 1) {
                    continue;
                }
                float[] on = {(b[0] - a[0]) / far, (b[1] - a[1]) / far, 0};
                float[] out = {-on[1], on[0], 0};
                if (out[0] * (a[0] + b[0]) + out[1] * (a[1] + b[1]) < 0.0F) {
                    out = new float[] {on[1], -on[0], 0};
                }
                for (int k = 0; k < many; k++) {
                    float t = (k + 0.5F) / many;
                    float[] mid = {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, z};
                    box(DETAIL, head, head, mid, on, new float[] {0, 0, 1}, out, 0.08F, 0.08F, 0.0F, 0.06F);
                }
            }
        }

        /** A box standing on {@code at}: {@code a} by {@code b} from its middle each way, from {@code from} to {@code to} out. */
        private void box(int flags, WheelMaker.Patch top, WheelMaker.Patch side, float[] at, float[] on, float[] along, float[] out, float a, float b, float from, float to) {
            float[][] low = new float[4][];
            float[][] high = new float[4][];
            for (int i = 0; i < 4; i++) {
                float x = i == 0 || i == 3 ? -a : a;
                float y = i < 2 ? -b : b;
                low[i] = new float[3];
                high[i] = new float[3];
                for (int k = 0; k < 3; k++) {
                    float p = at[k] + on[k] * x + along[k] * y;
                    low[i][k] = p + out[k] * from;
                    high[i][k] = p + out[k] * to;
                }
            }
            quad(TRIM, flags, top, high[0], high[1], high[2], high[3], 0, 0, top.width, top.height, out);
            for (int i = 0; i < 4; i++) {
                int j = (i + 1) % 4;
                float s = i == 0 || i == 3 ? -1.0F : 1.0F;
                float[] way = i % 2 == 0 ? along : on;
                quad(TRIM, flags, side, high[i], high[j], low[j], low[i], 0, 0, side.width, side.height, new float[] {way[0] * s, way[1] * s, way[2] * s});
            }
        }

        /** What it's made by and which way it goes, on a plate underneath: there for whoever puts it up on a lift. */
        private void plate() {
            int wide = 10;
            int tall = 7;
            WheelMaker.Patch face = m.patch("nameplate", wide, tall, (x, y) -> {
                boolean edge = x == 0 || y == 0 || x == wide - 1 || y == tall - 1;
                boolean arrow = y == 4 && x >= 2 && x <= 7 || x == 6 && (y == 3 || y == 5);
                boolean name = y == 2 && x >= 2 && x <= 7 && x != 4;
                return shade(arrow ? 0xB02A2A : name ? 0x33363C : 0xD6D9DF, edge ? 0.8F : 1.0F);
            });
            WheelMaker.Patch side = m.patch("nameplateside", 4, 1, (x, y) -> shade(0x9EA2AA, 0.9F));
            box(DETAIL, face, side, new float[] {0, -h, -half * 0.18F}, new float[] {0, 0, 1}, new float[] {1, 0, 0}, new float[] {0, -1, 0},
                    Math.min(0.75F, half * 0.4F), Math.min(0.5F, w * 0.45F), 0.0F, 0.04F);
        }

        /** The way round all of it: a second pipe out of the back, and the little motor that opens it. */
        private void valve() {
            float x = Math.min(w - 0.42F, r + 0.62F);
            float thick = Math.min(0.36F, h * 0.5F);
            neck(x, thick, half - 0.08F, half + NECK * 0.8F, 1.0F);
            WheelMaker.Patch motor = m.patch("motor", 6, 5, (u, v) -> shade(v == 2 && u > 0 && u < 5 ? 0x8C6A2A : 0x2C2E34, 0.9F + 0.16F * hash(u, v, 47)));
            WheelMaker.Patch side = m.patch("motorside", 6, 3, (u, v) -> shade(0x25272C, 0.9F + 0.14F * hash(u, v, 49)));
            float[] at = {x, thick, half + 0.28F};
            box(0, motor, side, at, new float[] {1, 0, 0}, new float[] {0, 0, 1}, new float[] {0, 1, 0}, 0.34F, 0.2F, 0.05F, 0.42F);
            WheelMaker.Patch wire = m.patch("wire", 2, 5, (u, v) -> shade(0xB8322C, 0.85F + 0.2F * hash(u, v, 51)));
            box(DETAIL, wire, wire, new float[] {x, h + 0.02F, half * 0.4F}, new float[] {1, 0, 0}, new float[] {0, 0, 1}, new float[] {0, 1, 0}, 0.05F, half * 0.6F, 0.0F, 0.06F);
        }

        /** The plate somebody's welded across the way out, with a slot in it. */
        private void whistle() {
            WheelMaker.Patch brass = m.patch("whistle", 11, 11, (x, y) -> {
                boolean slot = Math.abs(y - 5) <= 1 && x > 1 && x < 9;
                return slot ? 0xFF141518 : shade(0xC59A45, 0.9F + 0.16F * hash(x, y, 53));
            });
            WheelMaker.Patch side = m.patch("whistleside", 20, 1, (x, y) -> shade(0xA37D34, 0.86F + 0.12F * hash(x, y, 55)));
            float wide = r + 0.17F;
            float z0 = half + NECK - 0.16F;
            float z1 = half + NECK + 0.02F;
            for (int i = 0; i < ROUND; i++) {
                float[] a = ring(0, wide, i, z0);
                float[] b = ring(0, wide, i + 1, z0);
                quad(TRIM, 0, side, a, b, ring(0, wide, i + 1, z1), ring(0, wide, i, z1), i * 2.0F, 0, i * 2.0F + 2.0F, 1, new float[] {a[0] + b[0], a[1] + b[1], 0});
            }
            // (The front of it in strips from the top down, each as wide as it's round there: a fan would bend the slot.)
            float[][] rows = {{1.0F, 0.0F}, {0.81F, 0.588F}, {0.309F, 0.951F}, {-0.309F, 0.951F}, {-0.81F, 0.588F}, {-1.0F, 0.0F}};
            for (float way : new float[] {-1.0F, 1.0F}) {
                float z = way < 0.0F ? z0 : z1;
                for (int i = 0; i + 1 < rows.length; i++) {
                    float[] p = rows[i];
                    float[] q = rows[i + 1];
                    float most = Math.max(p[1], q[1]);
                    quad(TRIM, 0, brass, new float[] {-p[1] * wide, p[0] * wide, z}, new float[] {p[1] * wide, p[0] * wide, z}, new float[] {q[1] * wide, q[0] * wide, z},
                            new float[] {-q[1] * wide, q[0] * wide, z}, 5.5F - 5.5F * most, 5.5F - 5.5F * p[0], 5.5F + 5.5F * most, 5.5F - 5.5F * q[0], new float[] {0, 0, way});
                }
            }
        }

        // ---- putting it together ----

        /** A face that looks more or less {@code looks}, whichever way round its corners are. */
        private void quad(int bone, int flags, WheelMaker.Patch patch, float[] a, float[] b, float[] c, float[] d, float u0, float v0, float u1, float v1, float[] looks) {
            a = put(a);
            b = put(b);
            c = put(c);
            d = put(d);
            looks = put(looks);
            float x = (d[1] - b[1]) * (c[2] - a[2]) - (d[2] - b[2]) * (c[1] - a[1]);
            float y = (d[2] - b[2]) * (c[0] - a[0]) - (d[0] - b[0]) * (c[2] - a[2]);
            float z = (d[0] - b[0]) * (c[1] - a[1]) - (d[1] - b[1]) * (c[0] - a[0]);
            if (x * looks[0] + y * looks[1] + z * looks[2] >= 0.0F) {
                m.face(bone, flags, patch, a, b, c, d, u0, v0, u1, v1);
            } else {
                m.face(bone, flags, patch, b, a, d, c, u1, v0, u0, v1);
            }
        }

        private float[] put(float[] at) {
            return up ? new float[] {at[0], at[2], -at[1]} : at;
        }
    }
}
