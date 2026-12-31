package com.reiko.cars.electric.hand;

import static com.reiko.cars.glass.ShapeMaker.DETAIL;
import static com.reiko.cars.glass.ShapeMaker.TRIM;
import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.glass.ShapeMaker.Patch;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;

/**
 * What coils, rotors and battery modules of people's own look like. Coils and rotors are made for each motor housing ({@link Can}), as those that are bought are: there,
 * only their front ends can be seen. By themselves they're whole. A module's zero is the middle of its foot.
 */
public final class HandShapes {
    /** What any of them's asked for by when it's by itself; and a module that lies on its side, with its foot to the left; and one that stands on end, with its foot to the front. */
    public static final String ALONE = "one";
    public static final String SIDE = "side";
    public static final String UP = "up";
    /** How big a module is: wide, tall and deep. */
    public static final float WIDE = 3.6F;
    public static final float TALL = 1.6F;
    public static final float DEEP = 4.2F;

    private static final int KEPT = 90;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    /** Texels to each of the model's pixels. */
    private static final float FINE = 8.0F;
    private static final int STEEL = 0x9A9EA8;
    private static final int IRON = 0x5A5E68;
    private static final int COPPER = 0xCC7642;
    private static final int BLACK = 0x26272B;
    private static final int PAPER = 0xD9CDB0;
    private static final int NORTH = 0xC23B34;
    private static final int SOUTH = 0x3565B5;

    private HandShapes() {
    }

    /**
     * Where a motor housing's cans are: tools/models/custom_electric.py has the same.
     *
     * @param cans   from where to where each of them is, along the shaft
     * @param y      how high up the shaft is
     * @param r      how big round they are
     * @param across whether it lies across a motorcycle's frame
     */
    record Can(float[][] cans, float y, float r, boolean across) {
        static final Can ALONE = new Can(new float[][] {{-2.4F, 2.4F}}, 2.6F, 2.4F, false);

        static Can of(String model) {
            return switch (model) {
                case "electric" -> new Can(new float[][] {{-2.6F, 2.4F}}, 2.6F, 2.4F, false);
                case "electric_dual" -> new Can(new float[][] {{-4.4F, -0.6F}, {0.6F, 4.0F}}, 2.6F, 2.5F, false);
                case "electric_rig" -> new Can(new float[][] {{-5.6F, -2.3F}, {-1.7F, 1.6F}, {2.2F, 5.5F}}, 3.4F, 2.7F, false);
                case "hub_motor" -> new Can(new float[][] {{-2.3F, 2.2F}}, 3.0F, 2.3F, true);
                case "hub_dual" -> new Can(new float[][] {{-3.6F, 3.5F}}, 3.1F, 2.55F, true);
                default -> ALONE;
            };
        }
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of, for the place that {@code model} says. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                HandDesign design = HandDesign.of(shape.substring(shape.indexOf('#') + 1));
                Maker maker = new Maker();
                switch (design == null ? CellDesign.PLAIN : design) {
                    case StatorDesign stator -> maker.stator(stator, Can.of(model), Can.of(model) == Can.ALONE);
                    case RotorDesign rotor -> maker.rotor(rotor, Can.of(model), Can.of(model) == Can.ALONE);
                    case CellDesign cell -> maker.module(cell, model);
                }
                mesh = maker.m.make(shape, model);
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
        private final ShapeMaker m = new ShapeMaker();
        /** How a point as it's drawn is turned to where it goes. */
        private java.util.function.UnaryOperator<float[]> put = p -> p;

        private void quad(int flags, Patch patch, float[] a, float[] b, float[] c, float[] d, float u0, float v0, float u1, float v1, float[] way) {
            float[][] at = {put.apply(a), put.apply(b), put.apply(c), put.apply(d)};
            float[] zero = put.apply(new float[3]);
            float[] to = put.apply(way);
            float[][] uv = {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}};
            List<float[]> out = new java.util.ArrayList<>(4);
            for (int i = 0; i < 4; i++) {
                out.add(new float[] {at[i][0], at[i][1], at[i][2], uv[i][0], uv[i][1]});
            }
            m.face(TRIM, flags, 0, patch, out, to[0] - zero[0], to[1] - zero[1], to[2] - zero[2]);
        }

        /** A box, with {@code patch} on its sides and {@code top} on whatever looks up; the bottom's left out. */
        private void box(int flags, float x0, float y0, float z0, float x1, float y1, float z1, Patch patch, Patch top) {
            quad(flags, patch, p(x0, y1, z0), p(x1, y1, z0), p(x1, y0, z0), p(x0, y0, z0), 0, 0, patch.width, patch.height, p(0, 0, -1));
            quad(flags, patch, p(x0, y1, z1), p(x1, y1, z1), p(x1, y0, z1), p(x0, y0, z1), 0, 0, patch.width, patch.height, p(0, 0, 1));
            quad(flags, patch, p(x0, y1, z0), p(x0, y1, z1), p(x0, y0, z1), p(x0, y0, z0), 0, 0, patch.width, patch.height, p(-1, 0, 0));
            quad(flags, patch, p(x1, y1, z0), p(x1, y1, z1), p(x1, y0, z1), p(x1, y0, z0), 0, 0, patch.width, patch.height, p(1, 0, 0));
            quad(flags, top, p(x0, y1, z0), p(x1, y1, z0), p(x1, y1, z1), p(x0, y1, z1), 0, 0, top.width, top.height, p(0, 1, 0));
        }

        /** Round the shaft: a point {@code r} from it, {@code turn} of the way round, at {@code z}. */
        private static float[] round(Can can, float turn, float r, float z) {
            float t = turn * Mth.TWO_PI;
            return new float[] {r * Mth.sin(t), can.y + r * Mth.cos(t), z};
        }

        /** The outside (or, with {@code in}, the inside) of a tube, {@code times} its picture round it. */
        private void skin(Can can, float r, float z0, float z1, int sides, Patch patch, float times, boolean in) {
            for (int i = 0; i < sides; i++) {
                float a = (float) i / sides;
                float b = (float) (i + 1) / sides;
                float t = (a + b) * Mth.PI;
                float s = in ? -1.0F : 1.0F;
                // (Each side's within one time round of the picture, so nothing runs off the end of it.)
                float u0 = a * times - Mth.floor(a * times + 1.0E-4F);
                float u1 = Math.min(1.0F, u0 + times / sides);
                quad(0, patch, round(can, a, r, z0), round(can, b, r, z0), round(can, b, r, z1), round(can, a, r, z1), u0 * patch.width, 0, u1 * patch.width, patch.height,
                        p(s * Mth.sin(t), s * Mth.cos(t), 0));
            }
        }

        /** A flat ring, or a disc with {@code r0} nothing, that looks along {@code way}. */
        private void ring(Can can, float r0, float r1, float z, float way, int sides, Patch patch) {
            for (int i = 0; i < sides; i++) {
                float a = (float) i / sides;
                float b = (float) (i + 1) / sides;
                quad(0, patch, round(can, a, r1, z), round(can, b, r1, z), round(can, b, r0, z), round(can, a, r0, z), a * patch.width, 0, b * patch.width, patch.height, p(0, 0, way));
            }
        }

        /** Something square, {@code turn} of the way round: {@code half} wide each way, and from {@code r0} to {@code r1} out. */
        private void lump(Can can, float turn, float half, float r0, float r1, float z0, float z1, Patch patch, Patch top, float way) {
            float t = turn * Mth.TWO_PI;
            float sx = Mth.sin(t);
            float cy = Mth.cos(t);
            float[][] c = new float[4][];
            float[][] outer = {{-half, r0}, {half, r0}, {half, r1}, {-half, r1}};
            for (int i = 0; i < 4; i++) {
                c[i] = new float[] {outer[i][0] * cy + outer[i][1] * sx, can.y - outer[i][0] * sx + outer[i][1] * cy};
            }
            float far = way < 0 ? z0 : z1;
            float near = way < 0 ? z1 : z0;
            quad(0, top, p(c[3], far), p(c[2], far), p(c[1], far), p(c[0], far), 0, 0, top.width, top.height, p(0, 0, way));
            quad(0, patch, p(c[3], far), p(c[2], far), p(c[2], near), p(c[3], near), 0, 0, patch.width, patch.height, p(sx, cy, 0));
            quad(DETAIL, patch, p(c[0], far), p(c[1], far), p(c[1], near), p(c[0], near), 0, 0, patch.width, patch.height, p(-sx, -cy, 0));
            quad(DETAIL, patch, p(c[0], far), p(c[3], far), p(c[3], near), p(c[0], near), 0, 0, patch.width, patch.height, p(-cy, sx, 0));
            quad(DETAIL, patch, p(c[1], far), p(c[2], far), p(c[2], near), p(c[1], near), 0, 0, patch.width, patch.height, p(cy, -sx, 0));
        }

        private static float[] p(float x, float y, float z) {
            return new float[] {x, y, z};
        }

        private static float[] p(float[] xy, float z) {
            return new float[] {xy[0], xy[1], z};
        }

        private Patch metal(String name, int color, float wide, float tall) {
            return m.patch(name, wide, tall, (x, y) -> shade(color, 0.94F + 0.12F * hash(x, y, name.length()) + 0.05F * Mth.sin(y * 0.9F)));
        }

        private void across(Can can) {
            put = !can.across ? p -> p : p -> new float[] {p[2], p[1], -p[0]};
        }

        // ---- coils ----

        private void stator(StatorDesign design, Can can, boolean alone) {
            across(can);
            float r = can.r - 0.4F;
            float r0 = r * 0.62F;
            int n = design.count();
            int color = design.metal().color;
            boolean flat = design.shape() == StatorDesign.Wire.FLAT;
            // Thin sheets of steel, a lot of them, one on the other; with a groove that a bolt goes down here and there.
            Patch core = m.patch("core", 24, 28, (x, y) -> shade(IRON, ((y & 1) == 0 ? 1.16F : 0.9F) * (x < 2 ? 0.6F : 1.0F) + 0.06F * hash(x, y, 1)));
            // The teeth, from the end: steel, then the slots with paper round them.
            int across = n * 4;
            Patch teeth = m.patch("teeth", across, 8, (x, y) -> {
                boolean slot = y > 1 && (x & 3) >= 2;
                return slot ? shade(PAPER, 0.72F + 0.1F * hash(x, y, 2)) : shade(IRON, 1.08F + 0.08F * hash(x, y, 3));
            });
            // What the wire looks like, over the end of a tooth: as many lines as there are turns, as near as it'll show.
            int lines = Mth.clamp(Math.round(9.0F - design.wire() / 9.0F) + (flat ? -1 : 0), 2, 9);
            Patch wound = m.patch("wound", 8, lines * 2, (x, y) -> {
                float light = (y & 1) == 0 ? 1.12F : flat ? 0.55F : 0.7F;
                float round = flat ? 1.0F : 1.0F - 0.14F * Math.abs(x - 3.5F) / 3.5F;
                return shade(color, light * round + 0.05F * hash(x, y, 4));
            });
            Patch end = m.patch("end", 8, lines + 1, (x, y) -> {
                boolean edge = x == 0 || x == 7;
                return shade(color, edge ? 0.62F : (y & 1) == 0 ? 1.18F : flat ? 0.66F : 0.84F);
            });
            float full = Mth.clamp(design.fill() / design.shape().most, 0.25F, 1.0F);
            float middle = r * (1.0F + 0.62F) / 2.0F;
            float half = Math.min(Mth.PI * middle / n * 0.98F, 0.62F) * (0.55F + 0.45F * full);
            float thick = r * 0.38F * (0.28F + 0.17F * full);
            float proud = (n <= 18 ? 0.72F : n <= 24 ? 0.6F : 0.5F) * (0.75F + 0.25F * full);
            for (float[] each : can.cans) {
                float z0 = each[0] + (alone ? 0.55F : 0.35F);
                float z1 = alone ? each[1] - 0.6F : each[0] + 0.95F;
                skin(can, r, z0, z1, 16, core, 8, false);
                skin(can, r0, z0, z1, 16, core, 8, true);
                ring(can, r0, r, z0, -1, 16, teeth);
                ring(can, r0, r, z1, 1, 16, teeth);
                boolean other = alone || can.across; // (one that lies across is seen from both sides)
                if (can.across && !alone) {
                    z1 = each[1] - 0.35F;
                    skin(can, r, z1 - 0.6F, z1, 16, core, 8, false);
                    ring(can, r0, r, z1, 1, 16, teeth);
                }
                for (int i = 0; i < n; i++) {
                    float turn = (i + 0.5F) / n;
                    lump(can, turn, half, middle - thick, middle + thick, z0 - proud, z0, wound, end, -1);
                    if (other) {
                        lump(can, turn, half, middle - thick, middle + thick, z1, z1 + proud, wound, end, 1);
                    }
                }
                // What joins them up: a ring of it, or three ends that come together; and the three wires out.
                Patch bar = metal("join", mix(color, 0x202020, 0.15F), 24, 3);
                float back = alone ? z1 + proud : z0 - proud;
                float way = alone ? 1.0F : -1.0F;
                if (design.delta()) {
                    skin(can, r * 0.97F, Math.min(back, back + way * 0.2F), Math.max(back, back + way * 0.2F), 16, bar, 1, false);
                    skin(can, r * 0.86F, Math.min(back, back + way * 0.2F), Math.max(back, back + way * 0.2F), 16, bar, 1, true);
                    ring(can, r * 0.86F, r * 0.97F, back + way * 0.2F, way, 16, bar);
                }
                if (alone) {
                    for (int i = 0; i < 3; i++) {
                        float turn = -0.08F + 0.08F * i;
                        int wire = new int[] {0xC23B34, 0xE3B93B, 0x3E8C54}[i];
                        Patch lead = m.patch("lead" + i, 3, 8, (x, y) -> y > 5 ? shade(COPPER, 1.1F) : shade(wire, 0.9F + 0.1F * (x & 1)));
                        lump(can, turn, 0.16F, r * 0.8F, r * 0.8F + 0.32F, z1, z1 + proud + 0.95F, lead, bar, 1);
                    }
                }
            }
        }

        // ---- rotors ----

        private void rotor(RotorDesign design, Can can, boolean alone) {
            across(can);
            float r = (can.r - 0.4F) * 0.575F;
            int n = design.count();
            float deep = 0.1F + 0.03F * design.thick();
            int color = design.magnets().color;
            Patch shaft = metal("shaft", STEEL, 8, 8);
            Patch steel = m.patch("steel", 16, 20, (x, y) -> shade(IRON, ((y & 1) == 0 ? 1.18F : 0.96F) + 0.05F * hash(x, y, 5)));
            // A magnet, seen from outside: bright steel plating with a dab of paint on it for which way up it is.
            Patch[] poles = new Patch[2];
            for (int i = 0; i < 2; i++) {
                int dab = i == 0 ? NORTH : SOUTH;
                poles[i] = m.patch("pole" + i, 12, 24, (x, y) -> {
                    if (x == 0 || x == 11 || y == 0 || y == 23 || (y & 7) == 7) {
                        return shade(color, 0.55F);
                    }
                    boolean painted = (y & 7) >= 2 && (y & 7) <= 4 && x >= 4 && x <= 7;
                    return painted ? shade(dab, 1.05F) : shade(color, 0.96F + 0.12F * hash(x, y, 6) + 0.1F * (1.0F - Math.abs(x - 5.5F) / 5.5F));
                });
            }
            Patch bars = m.patch("bars", 8, 24, (x, y) -> {
                int at = x + y / 5 & 7; // (they lie a little askew, so it doesn't hum)
                return at < 3 ? shade(color, at == 1 ? 1.15F : 0.95F) : shade(IRON, ((y & 1) == 0 ? 1.1F : 0.92F));
            });
            Patch weave = m.patch("weave", 16, 16, (x, y) -> shade(design.sleeve().color, ((x / 2 + y / 2) % 4 < 2 ? 1.75F : 1.0F) + 0.1F * hash(x, y, 7)));
            Patch band = metal("band", design.sleeve().color, 16, 6);
            int sides = design.isCage() ? 16 : n * Math.max(1, 16 / n);
            int holes = Math.max(3, n / 2);
            Patch face = m.patch("face", 48, 8, (x, y) -> {
                float at = (x + 0.5F) / 48.0F * holes;
                boolean hole = y >= 3 && y <= 5 && Math.abs(at - Mth.floor(at) - 0.5F) < 0.24F;
                return hole ? shade(BLACK, 0.8F) : shade(STEEL, 0.9F + 0.08F * hash(x, y, 8) - (y == 0 ? 0.2F : 0.0F));
            });
            for (float[] each : can.cans) {
                float z0 = each[0] + (alone ? 0.4F : 0.05F);
                float z1 = alone ? each[1] - 0.3F : each[0] + 0.95F;
                body(design, can, r, deep, sides, z0, z1, steel, poles, bars, weave, band, face, alone);
                Can own = new Can(can.cans, can.y, can.r, can.across);
                skin(own, 0.34F, z0 - 0.9F, z0, 8, shaft, 1, false);
                ring(own, 0.0F, 0.34F, z0 - 0.9F, -1, 8, shaft);
                if (alone) {
                    skin(own, 0.34F, z1, z1 + 1.1F, 8, shaft, 1, false);
                    ring(own, 0.0F, 0.34F, z1 + 1.1F, 1, 8, shaft);
                } else if (can.across) {
                    body(design, can, r, deep, sides, each[1] - 0.95F, each[1] - 0.05F, steel, poles, bars, weave, band, face, false);
                }
            }
        }

        private void body(RotorDesign design, Can can, float r, float deep, int sides, float z0, float z1, Patch steel, Patch[] poles, Patch bars, Patch weave, Patch band, Patch face, boolean whole) {
            int n = design.count();
            if (design.isCage()) {
                skin(can, r, z0 + 0.25F, z1 - 0.25F, sides, bars, sides, false);
                Patch end = metal("cagering", design.magnets().color, 24, 4);
                for (float z : new float[] {z0, z1 - 0.25F}) { // the rings the bars are joined by
                    skin(can, r * 1.03F, z, z + 0.25F, sides, end, 2, false);
                }
                ring(can, 0.3F, r * 1.03F, z0, -1, sides, face);
                ring(can, 0.3F, r * 1.03F, z1, 1, sides, face);
            } else {
                float in = r - deep;
                skin(can, in, z0, z1, sides, steel, 8, false);
                ring(can, 0.3F, in, z0, -1, sides, face);
                ring(can, 0.3F, in, z1, 1, sides, face);
                int each = sides / n;
                Patch edge = m.patch("magnetend", 8, 3, (x, y) -> shade(design.magnets().color, 0.75F + 0.1F * hash(x, y, 9)));
                for (int i = 0; i < n; i++) {
                    float a = (i + 0.06F) / n;
                    float b = (i + 0.94F) / n;
                    for (int k = 0; k < each; k++) {
                        float t0 = a + (b - a) * k / each;
                        float t1 = a + (b - a) * (k + 1) / each;
                        float t = (t0 + t1) * Mth.PI;
                        Patch pole = poles[i & 1];
                        quad(0, pole, round(can, t0, r, z0 + 0.06F), round(can, t1, r, z0 + 0.06F), round(can, t1, r, z1 - 0.06F), round(can, t0, r, z1 - 0.06F), (float) k / each * 12.0F, 0,
                                (float) (k + 1) / each * 12.0F, 24, p(Mth.sin(t), Mth.cos(t), 0));
                        for (int s = -1; s <= 1; s += 2) {
                            float z = s < 0 ? z0 + 0.06F : z1 - 0.06F;
                            quad(0, edge, round(can, t0, r, z), round(can, t1, r, z), round(can, t1, in, z), round(can, t0, in, z), 0, 0, 8, 3, p(0, 0, s));
                        }
                    }
                    for (float[] side : new float[][] {{a, -1}, {b, 1}}) {
                        float t = side[0] * Mth.TWO_PI;
                        quad(DETAIL, edge, round(can, side[0], r, z0 + 0.06F), round(can, side[0], r, z1 - 0.06F), round(can, side[0], in, z1 - 0.06F), round(can, side[0], in, z0 + 0.06F), 0, 0, 8, 3,
                                p(side[1] * Mth.cos(t), -side[1] * Mth.sin(t), 0));
                    }
                }
            }
            // What holds it all on. (It stops short of the ends, so there's something to be seen of what's under it.)
            float long_ = z1 - z0;
            switch (design.sleeve()) {
                case NONE -> {
                }
                case STEEL -> {
                    for (float at : whole ? new float[] {0.2F, 0.5F, 0.8F} : new float[] {0.5F}) {
                        float z = z0 + long_ * at;
                        float half = whole ? 0.2F : 0.14F;
                        skin(can, r + 0.05F, z - half, z + half, 16, band, 4, false);
                        ring(can, r - 0.02F, r + 0.05F, z - half, -1, 16, band);
                        ring(can, r - 0.02F, r + 0.05F, z + half, 1, 16, band);
                    }
                }
                case CARBON -> {
                    float a = z0 + (whole ? 0.62F : 0.3F);
                    float b = z1 - (whole ? 0.62F : 0.12F);
                    skin(can, r + 0.07F, a, b, 16, weave, 8, false);
                    ring(can, r - 0.02F, r + 0.07F, a, -1, 16, band);
                    ring(can, r - 0.02F, r + 0.07F, b, 1, 16, band);
                }
            }
        }

        // ---- battery modules ----

        private void module(CellDesign design, String model) {
            put = switch (model) {
                case SIDE -> p -> new float[] {p[1], -p[0], p[2]};
                case UP -> p -> new float[] {p[2], p[0], p[1]};
                default -> p -> p;
            };
            int plus = design.plus().color;
            int minus = design.minus().color;
            float w = WIDE / 2.0F;
            float d = DEEP / 2.0F;
            Patch tray = m.patch("tray", 20, 5, (x, y) -> shade(BLACK, (x % 5 == 4 ? 0.7F : 1.15F) + 0.08F * hash(x, y, 10)));
            Patch floor = m.patch("floor", 16, 16, (x, y) -> shade(BLACK, 0.8F + 0.1F * hash(x, y, 11)));
            // What the cells stand in, and what holds them at the top: the gap between them's cut in that.
            box(0, -w, 0.0F, -d, w, 0.34F, d, tray, floor);
            float top = 1.38F;
            float tab = 0.05F + 0.012F * design.strap();
            Patch copper = metal("strap", COPPER, 16, 4);
            switch (design.form()) {
                case CYLINDERS -> {
                    int nx = Mth.clamp(Math.round(6.4F - design.size() * 0.082F - design.gap() * 0.02F), 2, 5);
                    int nz = Mth.clamp(Math.round(nx * DEEP / WIDE), 3, 6);
                    float px = (WIDE - 0.3F) / nx;
                    float pz = (DEEP - 0.3F) / nz;
                    float r = Math.min(px, pz) / 2.0F * Mth.clamp(1.03F - 0.011F * design.gap(), 0.6F, 1.0F);
                    // A cell: its jacket's the color of what's in it, with a ring of the other round the foot; and a cap with a button on it.
                    Patch jacket = m.patch("jacket", 6, 12, (x, y) -> shade(y >= 10 ? minus : plus, (x == 1 || x == 2 ? 1.2F : x == 5 ? 0.78F : 1.0F) * (y == 0 ? 0.7F : 1.0F)));
                    Patch cap = m.patch("cap", 8, 8, (x, y) -> {
                        float off = (float) Mth.length(x - 3.5F, y - 3.5F);
                        return shade(off < 1.6F ? 0xE6E9EE : off < 2.3F ? 0x6C7079 : off < 3.4F ? 0xC4C9D1 : plus, 1.0F);
                    });
                    for (int i = 0; i < nx; i++) {
                        for (int k = 0; k < nz; k++) {
                            cylinder(-WIDE / 2.0F + 0.15F + (i + 0.5F) * px, -DEEP / 2.0F + 0.15F + (k + 0.5F) * pz, r, 0.3F, top, jacket, cap);
                        }
                    }
                    for (int k = 0; k < nz; k++) { // one strap to a row
                        float z = -DEEP / 2.0F + 0.15F + (k + 0.5F) * pz;
                        box(DETAIL, -w + 0.3F, top, z - 0.1F, w - 0.3F, top + tab, z + 0.1F, copper, copper);
                    }
                }
                case POUCHES -> {
                    int n = Mth.clamp(Math.round(14.0F - design.size() * 0.2F - design.gap() * 0.06F), 3, 11);
                    float each = (DEEP - 0.5F) / n;
                    float half = each / 2.0F * Mth.clamp(0.94F - 0.012F * design.gap(), 0.45F, 0.94F);
                    // Silver bags, with a crimped edge.
                    Patch bag = m.patch("bag", 24, 9, (x, y) -> {
                        boolean edge = x == 0 || x == 23 || y == 0 || y == 8;
                        float shine = 0.9F + 0.16F * Mth.sin(x * 0.55F + y * 0.3F) * 0.5F + 0.08F * hash(x, y, 12);
                        return shade(edge ? 0xA9AFB8 : 0xCDD2DA, shine);
                    });
                    Patch lip = m.patch("lip", 24, 3, (x, y) -> x >= 2 && x <= 7 ? shade(plus, 1.1F) : x >= 16 && x <= 21 ? shade(minus, 1.2F) : shade(0xB9BEC7, 0.95F));
                    for (int i = 0; i < n; i++) {
                        float z = -DEEP / 2.0F + 0.25F + (i + 0.5F) * each;
                        box(i % 2 == 0 ? 0 : DETAIL, -w + 0.16F, 0.3F, z - half, w - 0.16F, top, z + half, bag, lip);
                    }
                    for (int s = -1; s <= 1; s += 2) {
                        box(0, s * 1.05F - 0.24F, top, -d + 0.3F, s * 1.05F + 0.24F, top + tab, d - 0.3F, copper, copper);
                    }
                    ends(plus, top);
                }
                case BRICKS -> {
                    int n = Mth.clamp(Math.round(7.6F - design.size() * 0.1F - design.gap() * 0.02F), 2, 6);
                    float each = (DEEP - 0.1F) / n;
                    float half = each / 2.0F * Mth.clamp(0.98F - 0.006F * design.gap(), 0.7F, 0.98F);
                    Patch brick = m.patch("brick", 28, 9, (x, y) -> {
                        boolean label = x >= 9 && x <= 18 && y >= 3 && y <= 5;
                        return shade(label ? 0xE6E3D8 : y >= 7 ? minus : plus, (x == 0 || x == 27 || y == 0 ? 0.72F : 1.0F) + 0.06F * hash(x, y, 13));
                    });
                    Patch lid = m.patch("lid", 28, 8, (x, y) -> {
                        boolean vent = Math.abs(x - 13.5F) < 2.6F && Math.abs(y - 3.5F) < 1.1F;
                        return shade(vent ? 0x3A3D44 : 0xC9CDD4, x == 0 || x == 27 || y == 0 || y == 7 ? 0.7F : 0.95F + 0.06F * hash(x, y, 14));
                    });
                    for (int i = 0; i < n; i++) {
                        float z = -DEEP / 2.0F + 0.05F + (i + 0.5F) * each;
                        box(0, -w + 0.04F, 0.3F, z - half, w - 0.04F, top, z + half, brick, lid);
                        // Over to the next, on one side and then on the other.
                        int s = i % 2 == 0 ? -1 : 1;
                        float z1 = i == n - 1 ? z + 0.2F : z + each + 0.2F;
                        box(DETAIL, s * 1.15F - 0.22F, top, z - 0.2F, s * 1.15F + 0.22F, top + tab, z1, copper, copper);
                    }
                }
            }
            // The two it's joined to the rest by.
            Patch red = metal("red", 0xC8302A, 4, 3);
            Patch dark = metal("dark", BLACK, 4, 3);
            box(0, -1.42F, top, d - 0.62F, -0.78F, TALL, d - 0.1F, red, copper);
            box(0, 0.78F, top, d - 0.62F, 1.42F, TALL, d - 0.1F, dark, copper);
        }

        /** What squeezes bags together, at each end. */
        private void ends(int color, float top) {
            Patch plate = m.patch("plate", 24, 9, (x, y) -> shade(color, (x < 2 || x > 21 || y == 0 ? 0.75F : 1.0F) + 0.05F * hash(x, y, 15)));
            for (int s = -1; s <= 1; s += 2) {
                float z = s * (DEEP / 2.0F - 0.12F);
                box(0, -WIDE / 2.0F, 0.0F, z - 0.12F, WIDE / 2.0F, top + 0.06F, z + 0.12F, plate, plate);
            }
        }

        /** One that stands on its end, with six sides to it. */
        private void cylinder(float x, float z, float r, float y0, float y1, Patch side, Patch cap) {
            int n = 6;
            List<float[]> top = new java.util.ArrayList<>();
            for (int i = 0; i < n; i++) {
                float a = i * Mth.TWO_PI / n;
                float b = (i + 1) * Mth.TWO_PI / n;
                float[] p0 = p(x + r * Mth.cos(a), y1, z + r * Mth.sin(a));
                float[] p1 = p(x + r * Mth.cos(b), y1, z + r * Mth.sin(b));
                float t = (a + b) / 2.0F;
                quad(DETAIL, side, p0, p1, p(p1[0], y0, p1[2]), p(p0[0], y0, p0[2]), i, 0, i + 1, side.height, p(Mth.cos(t), 0, Mth.sin(t)));
                float[] at = put.apply(p0);
                top.add(new float[] {at[0], at[1], at[2], 4.0F + 3.9F * Mth.cos(a), 4.0F + 3.9F * Mth.sin(a)});
            }
            float[] zero = put.apply(new float[3]);
            float[] up = put.apply(p(0, 1, 0));
            m.face(TRIM, 0, 0, cap, top, up[0] - zero[0], up[1] - zero[1], up[2] - zero[2]);
        }
    }
}
