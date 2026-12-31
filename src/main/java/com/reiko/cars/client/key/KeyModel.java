package com.reiko.cars.client.key;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.badge.Badge;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.key.Cutting;
import com.reiko.cars.key.KeyDesign;
import com.reiko.cars.key.Keychain;
import com.reiko.cars.key.KeyThing;
import com.reiko.cars.key.Metal;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.jetbrains.annotations.Nullable;

/**
 * A key somebody's made, in the round: its fob, as thick as it is, with its buttons standing out of it, the blade as it was cut, the ring and what hangs on that. It's
 * drawn in points, with the middle of the board at nothing, the blade going up and its front toward whoever's looking.
 */
public final class KeyModel {
    private static final float RING = 6.0F;
    private static final float WIRE = 0.9F;
    private static final float BLADE = 46.0F;
    private static final float BLADE_WIDE = 13.0F;

    /**
     * How what's on the ring hangs, in degrees round to the left: {@code way} is which way from the ring it is, from straight down; {@code upright} how far it's turned
     * itself. {@code key} is how far the key's turned round the ring from straight up, if it's not one piece with its fob.
     */
    public record Hang(float way, float upright, float key) {
        public static final Hang DOWN = new Hang(0.0F, 0.0F, 0.0F);
        /** For a key and a fob on one ring, laid out flat: what else is on that goes beside the fob, not over its buttons. */
        private static final Hang BESIDE = new Hang(-62.0F, -40.0F, 0.0F);
        /** For a key that lies from corner to corner, as things in slots do: beside its fob, the right way up. */
        public static final Hang SLOT = new Hang(135.0F, 45.0F, 0.0F);
        /** For one that hangs on a hook by its ring, upside down; and for a key and a fob that both do. */
        public static final Hang HOOK = new Hang(148.0F, 148.0F, 0.0F);
        public static final Hang BOTH = new Hang(34.0F, 20.0F, 152.0F);
    }

    /** Which button's being pushed in, or -1; and how brightly it's lit. */
    public record Press(int thing, float in) {
        public static final Press NONE = new Press(-1, 0.0F);
    }

    private KeyModel() {
    }

    /** Where its blade ends at the top, and its ring at the bottom (but for what hangs on that). */
    public static float top(KeyDesign design) {
        float top = design.radius(0);
        return switch (design.join) {
            case HIDDEN -> top + 9.0F;
            case RING -> top + 32.0F + BLADE * 0.86F;
            case FLIP -> top + BLADE;
            default -> top + 4.0F + BLADE;
        };
    }

    public static float bottom(KeyDesign design) {
        return design.join == KeyDesign.Join.RING ? KeyDesign.MID_Y - design.bounds()[1] : -design.radius(KeyDesign.HANDLES / 2) - 2.0F * RING + 2.0F;
    }

    /** Where its blade comes out, which is as far as it goes into a lock. */
    public static float shoulder(KeyDesign design) {
        return design.radius(0) + switch (design.join) {
            case HIDDEN -> 2.0F;
            case RING -> 30.0F;
            case FLIP -> 8.0F;
            case BARE -> 2.5F;
            case FIXED -> 4.0F;
        };
    }

    /** Where the middle of the ring is. */
    public static float ring(KeyDesign design) {
        return design.join == KeyDesign.Join.RING ? design.radius(0) + RING : -design.radius(KeyDesign.HANDLES / 2) - RING + 1.5F;
    }

    /** {@code blade} is what's cut into it (see {@link Cutting#profile}), and {@code paint} the color of the car it's for. */
    public static void draw(KeyDesign design, String blade, @Nullable Badge badge, int paint, Hang hang, Press press, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float half = design.thick.points / 2.0F;
        fob(design, half, press, new KeyPen(pose, buffers, RenderType.entityCutoutNoCull(KeyArt.of(design, paint, badge)), light, overlay));
        KeyPen pen = new KeyPen(pose, buffers, KeyPen.SOLID, light, overlay);
        sides(design, half, paint, pen);
        for (int i = 0; i < design.things.size(); i++) {
            KeyThing thing = design.things.get(i);
            if (thing.kind() == KeyThing.Kind.BUTTON || thing.kind() == KeyThing.Kind.BADGE) {
                float rises = thing.rises() * (press.thing() == i ? 1.0F - 0.75F * press.in() : 1.0F);
                if (rises > 0.0F) {
                    float[][] line = around(thing, 1.0F);
                    int color = KeyPen.shade(thing.kind() == KeyThing.Kind.BADGE ? 0x9AA0A8 : thing.a().rgb, 0.8F);
                    for (int j = 0; j < line.length; j++) {
                        float[] a = line[j];
                        float[] b = line[(j + 1) % line.length];
                        pen.quad(color, b[0], b[1], half, a[0], a[1], half, a[0], a[1], half + rises, b[0], b[1], half + rises);
                    }
                }
            }
        }
        float top = design.radius(0);
        Metal metal = design.metal;
        switch (design.join) {
            case BARE -> {
                pen.box(-8.0F, top - 2.0F, -half * 0.96F, 8.0F, top + 2.5F, half * 0.96F, KeyPen.shade(metal.at(0.2F), 0.95F));
                blade(pen, design, blade, 0.0F, top + 2.5F, BLADE, BLADE_WIDE, Math.min(1.3F, half * 0.9F));
            }
            case FIXED -> {
                float deep = Math.min(half * 0.8F, 3.4F);
                pen.box(-9.0F, top - 4.0F, -deep, 9.0F, top + 1.6F, deep, shell(design, paint, 0.72F));
                pen.box(-7.6F, top + 1.6F, -Math.min(deep, 2.0F), 7.6F, top + 4.0F, Math.min(deep, 2.0F), KeyPen.shade(metal.at(0.1F), 0.9F));
                blade(pen, design, blade, 0.0F, top + 4.0F, BLADE, BLADE_WIDE, Math.min(1.3F, half * 0.8F));
            }
            case FLIP -> {
                float x = -4.0F;
                float deep = Math.max(1.6F, half * 0.72F);
                pen.disc(x, top - 1.0F, 8.0F, -deep, deep, 20, KeyPen.shade(metal.at(0.1F), 0.92F), KeyPen.shade(metal.at(0.1F), 0.8F));
                pen.disc(x, top - 1.0F, 3.6F, deep, deep + 0.8F, 14, KeyPen.shade(metal.at(0.1F), 1.2F), KeyPen.shade(metal.at(0.1F), 0.7F));
                pen.box(x - 5.6F, top + 4.0F, -1.5F, x + 5.6F, top + 8.0F, 1.5F, KeyPen.shade(metal.at(0.1F), 0.86F));
                blade(pen, design, blade, x, top + 8.0F, BLADE - 8.0F, BLADE_WIDE * 0.86F, 1.2F);
            }
            case HIDDEN -> {
                pen.box(-7.0F, top - 4.0F, -half * 0.7F, 7.0F, top + 2.0F, half * 0.7F, shell(design, paint, 0.6F));
                pen.box(-5.2F, top + 2.0F, -0.9F, 5.2F, top + 7.4F, 0.9F, KeyPen.shade(metal.at(0.8F), 1.0F));
                pen.box(-3.4F, top + 7.4F, -0.9F, 3.4F, top + 9.0F, 0.9F, KeyPen.shade(metal.at(1.0F), 0.95F));
            }
            case RING -> {
                // The key by itself: a round head with a hole in it for the ring, on which the fob hangs too.
                pose.pushPose();
                if (hang.key() != 0.0F) {
                    pose.translate(0.0F, ring(design), -half - 1.6F);
                    pose.mulPose(Axis.ZP.rotationDegrees(hang.key()));
                    pose.translate(0.0F, -ring(design), 0.0F);
                }
                pen = new KeyPen(pose, buffers, KeyPen.SOLID, light, overlay);
                float head = top + 21.0F;
                float[] line = new float[36];
                for (int i = 0; i < 18; i++) {
                    double way = Math.PI * 2.0 * i / 18;
                    line[i * 2] = 11.0F * (float) Math.cos(way);
                    line[i * 2 + 1] = head + 10.0F * (float) Math.sin(way);
                }
                pen.slab(0.0F, head, line, -1.2F, 1.2F, KeyPen.solid(metal.at(0.1F)), KeyPen.shade(metal.at(0.1F), 0.8F));
                pen.disc(0.0F, head - 5.0F, 2.6F, -1.3F, 1.3F, 12, 0xFF1C1F24, 0xFF1C1F24);
                pen.disc(0.0F, head + 3.0F, 5.0F, -1.45F, 1.45F, 14, KeyPen.shade(metal.at(0.1F), 0.86F), KeyPen.shade(metal.at(0.1F), 0.7F));
                blade(pen, design, blade, 0.0F, head + 9.0F, BLADE * 0.86F, BLADE_WIDE * 0.9F, 1.2F);
                pose.popPose();
                pen = new KeyPen(pose, buffers, KeyPen.SOLID, light, overlay);
                hang = hang == Hang.DOWN ? Hang.BESIDE : hang;
            }
        }
        ring(pen, design, half);
        if (design.charm != Keychain.NONE) {
            pose.pushPose();
            pose.translate(0.0F, ring(design), half + 2.5F);
            pose.mulPose(Axis.ZP.rotationDegrees(hang.way()));
            pose.translate(0.0F, -RING, 0.0F);
            KeyPen chain = new KeyPen(pose, buffers, KeyPen.SOLID, light, overlay);
            int steel = KeyPen.solid(design.ring.at(0.5F));
            for (int i = 0; i < 3; i++) {
                chain.ring(0.0F, -1.2F - i * 2.6F, 1.5F, 0.4F, KeyPen.shade(steel, i % 2 == 0 ? 1.0F : 0.82F));
            }
            pose.translate(0.0F, -8.0F, 0.0F);
            // It hangs from its top, however it's turned: so when that's not the way the chain goes, it's its middle that's at the end of that.
            float turned = hang.upright() - hang.way();
            if (Math.abs(turned) > 1.0F) {
                pose.translate(0.0F, -8.0F, 0.0F);
                pose.mulPose(Axis.ZP.rotationDegrees(turned));
                pose.translate(0.0F, 8.0F, 0.0F);
            }
            pose.scale(1.25F, 1.25F, 1.25F);
            Charms.draw(new KeyPen(pose, buffers, KeyPen.SOLID, light, overlay), design.charm, design.charmColor);
            pose.popPose();
        }
    }

    private static int shell(KeyDesign design, int paint, float light) {
        return KeyPen.shade(design.finish == com.reiko.cars.dashboard.Finish.PAINTED ? paint : design.color.rgb, light);
    }

    /** The ring, through a lug at the foot of the fob; or between the fob and the key, if they're two. */
    private static void ring(KeyPen pen, KeyDesign design, float half) {
        float at = ring(design);
        float lug = design.join == KeyDesign.Join.RING ? design.radius(0) : -design.radius(KeyDesign.HANDLES / 2);
        float deep = Math.min(half, 2.2F);
        int color = design.join == KeyDesign.Join.BARE ? KeyPen.shade(design.metal.at(0.0F), 0.86F) : 0xFF2A2D33;
        pen.box(-3.4F, lug - 1.6F, -deep, 3.4F, lug + 1.6F, deep, color);
        pen.ring(0.0F, at, RING, WIRE, KeyPen.solid(design.ring.at(0.4F)));
        pen.ring(0.0F, at + 0.5F, RING - 0.3F, WIRE * 0.7F, KeyPen.shade(design.ring.at(0.7F), 0.86F)); // (it goes round twice, so it holds)
    }

    // ---- the fob ----

    private static void fob(KeyDesign design, float half, Press press, KeyPen pen) {
        float bevel = Math.min(1.5F, half * 0.55F);
        float[][] line = design.outline();
        int n = line.length;
        for (int side = 1; side >= -1; side -= 2) {
            for (int i = 0; i < n; i += 2) {
                float[] a = line[i];
                float[] b = line[(i + 1) % n];
                float[] c = line[(i + 2) % n];
                float[] ai = inset(a, bevel);
                float[] bi = inset(b, bevel);
                float[] ci = inset(c, bevel);
                float[] middle = {KeyDesign.MID_X, KeyDesign.MID_Y};
                texture(pen, side, side * half, side * half, side * half, side * half, middle, ci, bi, ai);
                texture(pen, side, side * half, side * (half - bevel), side * (half - bevel), side * half, ai, a, b, bi);
                texture(pen, side, side * half, side * (half - bevel), side * (half - bevel), side * half, bi, b, c, ci);
            }
        }
        for (int i = 0; i < design.things.size(); i++) {
            KeyThing thing = design.things.get(i);
            boolean round = thing.kind() == KeyThing.Kind.STONE;
            if (thing.kind() != KeyThing.Kind.BUTTON && !round && thing.kind() != KeyThing.Kind.BADGE || thing.rises() == 0.0F) {
                continue;
            }
            float z = half + thing.rises() * (press.thing() == i ? 1.0F - 0.75F * press.in() : 1.0F);
            float[][] top = around(thing, round ? 0.55F : 1.0F);
            float[][] foot = around(thing, 1.0F);
            float[] middle = {thing.midX(), thing.midY()};
            for (int j = 0; j < top.length; j++) {
                int k = (j + 1) % top.length;
                float[] a = {top[j][0] + KeyDesign.MID_X, KeyDesign.MID_Y - top[j][1]};
                float[] b = {top[k][0] + KeyDesign.MID_X, KeyDesign.MID_Y - top[k][1]};
                texture(pen, 1, z, z, z, z, middle, b, a, a);
                if (round) {
                    float[] c = {foot[j][0] + KeyDesign.MID_X, KeyDesign.MID_Y - foot[j][1]};
                    float[] d = {foot[k][0] + KeyDesign.MID_X, KeyDesign.MID_Y - foot[k][1]};
                    texture(pen, 1, z, half, half, z, a, c, d, b);
                }
            }
        }
    }

    private static float[] inset(float[] at, float by) {
        float dx = at[0] - KeyDesign.MID_X;
        float dy = at[1] - KeyDesign.MID_Y;
        float k = 1.0F - by / Math.max(by + 1.0F, (float) Math.hypot(dx, dy));
        return new float[] {KeyDesign.MID_X + dx * k, KeyDesign.MID_Y + dy * k};
    }

    /** Four places on the board with what's painted there on them, each this far forward. */
    private static void texture(KeyPen pen, int side, float za, float zb, float zc, float zd, float[] a, float[] b, float[] c, float[] d) {
        float[][] at = {a, b, c, d};
        float[] z = {za, zb, zc, zd};
        float[] normal = {0.0F, 0.0F, side};
        if (za != zb) { // (it slopes: outward, from the first to the second)
            float ox = b[0] - a[0];
            float oy = a[1] - b[1];
            float far = Math.max(1.0E-4F, (float) Math.hypot(ox, oy));
            float drop = Math.abs(za - zb);
            float long_ = (float) Math.hypot(far, drop);
            normal = new float[] {ox / far * drop / long_, oy / far * drop / long_, side * far / long_};
        }
        for (int i = 0; i < 4; i++) {
            float u = (at[i][0] + (side > 0 ? 0.0F : KeyDesign.WIDE)) / (KeyDesign.WIDE * 2.0F);
            pen.corner(at[i][0] - KeyDesign.MID_X, KeyDesign.MID_Y - at[i][1], z[i], u, at[i][1] / KeyDesign.TALL, -1, normal[0], normal[1], normal[2]);
        }
    }

    /** All round {@code thing}, {@code share} of the way out: right of the board's middle and up from it, going round to the right from the top. */
    private static float[][] around(KeyThing thing, float share) {
        float cx = thing.midX() - KeyDesign.MID_X;
        float cy = KeyDesign.MID_Y - thing.midY();
        if (thing.isRound() || thing.kind() == KeyThing.Kind.BADGE) {
            int sides = thing.kind() == KeyThing.Kind.STONE ? 8 : 20;
            float r = thing.w() / 2.0F * share;
            float[][] out = new float[sides][];
            for (int i = 0; i < sides; i++) {
                double way = Math.PI * 2.0 * (i + 0.5) / sides;
                out[i] = new float[] {cx + r * (float) Math.sin(way), cy + r * (float) Math.cos(way)};
            }
            return out;
        }
        float round = thing.kind() != KeyThing.Kind.BUTTON ? 0.0F : thing.style() == KeyThing.BUTTON_PILL ? thing.h() / 2.0F : 2.2F;
        float w = thing.w() / 2.0F * share - round;
        float h = thing.h() / 2.0F * share - round;
        int steps = round == 0.0F ? 1 : 5;
        float[][] out = new float[steps * 4][];
        for (int corner = 0; corner < 4; corner++) {
            float sx = corner < 2 ? 1.0F : -1.0F;
            float sy = corner == 0 || corner == 3 ? 1.0F : -1.0F;
            for (int i = 0; i < steps; i++) {
                double way = Math.PI / 2.0 * (corner + (steps == 1 ? 0.5 : i / (steps - 1.0)));
                out[corner * steps + i] = new float[] {cx + sx * w + round * (float) Math.sin(way), cy + sy * h + round * (float) Math.cos(way)};
            }
        }
        return out;
    }

    /** All round its edge. */
    private static void sides(KeyDesign design, float half, int paint, KeyPen pen) {
        float bevel = Math.min(1.5F, half * 0.55F);
        float z = half - bevel;
        int color = design.join == KeyDesign.Join.BARE ? KeyPen.shade(design.metal.at(0.3F), 0.9F) : design.rim > 0 ? KeyPen.shade(design.rimColor.rgb, 0.9F) : shell(design, paint, 0.86F);
        float[][] line = design.outline();
        for (int i = 0; i < line.length; i++) {
            float[] a = line[i];
            float[] b = line[(i + 1) % line.length];
            float ax = a[0] - KeyDesign.MID_X;
            float ay = KeyDesign.MID_Y - a[1];
            float bx = b[0] - KeyDesign.MID_X;
            float by = KeyDesign.MID_Y - b[1];
            pen.quad(color, bx, by, -z, ax, ay, -z, ax, ay, z, bx, by, z);
        }
    }

    // ---- the blade ----

    /** From ({@code x}, {@code y}) up, as it's been cut. */
    static void blade(KeyPen pen, KeyDesign design, String profile, float x, float y, float length, float wide, float half) {
        int n = Cutting.SAMPLES - 1;
        float h = wide / 2.0F;
        Metal metal = design.metal;
        for (int i = 0; i < n; i++) {
            float y0 = y + length * 0.94F * i / n;
            float y1 = y + length * 0.94F * (i + 1) / n;
            float a = Cutting.deep(profile, i) * wide;
            float b = Cutting.deep(profile, i + 1) * wide;
            int face = KeyPen.solid(metal.at(i / (float) n));
            int side = KeyPen.shade(face, 0.82F);
            float ra = h;
            float rb = h;
            float la = -h;
            float lb = -h;
            if (design.cut == KeyDesign.Cut.EDGE) {
                ra -= a;
                rb -= b;
            } else if (design.cut == KeyDesign.Cut.DOUBLE) {
                ra -= a * 0.55F;
                rb -= b * 0.55F;
                la += a * 0.55F;
                lb += b * 0.55F;
            }
            band(pen, x + la, x + ra, x + lb, x + rb, y0, y1, half, face, side);
            if (design.cut == KeyDesign.Cut.GROOVE) {
                // Milled down the middle of it, to one side and the other.
                float ca = (Cutting.deep(profile, i) - 0.28F) * wide * 0.8F;
                float cb = (Cutting.deep(profile, i + 1) - 0.28F) * wide * 0.8F;
                for (int s = 1; s >= -1; s -= 2) {
                    float z = s * (half + 0.06F);
                    groove(pen, s, x + ca, x + cb, y0, y1, wide * 0.17F, z, KeyPen.shade(face, 0.42F));
                    groove(pen, s, x + ca + s * wide * 0.05F, x + cb + s * wide * 0.05F, y0, y1, wide * 0.07F, z + s * 0.04F, KeyPen.shade(face, 0.66F));
                }
            } else {
                // A groove along it, on the side that isn't cut.
                float from = design.cut == KeyDesign.Cut.EDGE ? -h * 0.62F : -h * 0.12F;
                for (int s = 1; s >= -1; s -= 2) {
                    groove(pen, s, x + from, x + from, y0, y1, h * 0.12F, s * (half + 0.05F), KeyPen.shade(face, 0.6F));
                }
            }
        }
        float last = Cutting.deep(profile, n) * wide;
        float y0 = y + length * 0.94F;
        int face = KeyPen.solid(metal.at(1.0F));
        float right = design.cut == KeyDesign.Cut.EDGE ? h - last : design.cut == KeyDesign.Cut.DOUBLE ? h - last * 0.55F : h;
        float left = design.cut == KeyDesign.Cut.DOUBLE ? -right : -h;
        float tip = left + (right - left) * 0.42F;
        band(pen, x + left, x + right, x + tip - 1.2F, x + tip + 1.2F, y0, y + length, half, face, KeyPen.shade(face, 0.82F));
    }

    /** From {@code y0} up to {@code y1}: this far left and right at the one, and at the other. */
    private static void band(KeyPen pen, float la, float ra, float lb, float rb, float y0, float y1, float half, int face, int side) {
        pen.quad(face, la, y0, half, ra, y0, half, rb, y1, half, lb, y1, half);
        pen.quad(face, ra, y0, -half, la, y0, -half, lb, y1, -half, rb, y1, -half);
        pen.quad(side, ra, y0, half, ra, y0, -half, rb, y1, -half, rb, y1, half);
        pen.quad(side, la, y0, -half, la, y0, half, lb, y1, half, lb, y1, -half);
    }

    private static void groove(KeyPen pen, int side, float a, float b, float y0, float y1, float wide, float z, int color) {
        if (side > 0) {
            pen.quad(color, a - wide, y0, z, a + wide, y0, z, b + wide, y1, z, b - wide, y1, z);
        } else {
            pen.quad(color, a + wide, y0, z, a - wide, y0, z, b - wide, y1, z, b + wide, y1, z);
        }
    }

    /** The color of a car, for a key that's for none. */
    static int usual() {
        return ShapeMaker.mix(0x808080, 0x5088C8, 0.6F);
    }
}
