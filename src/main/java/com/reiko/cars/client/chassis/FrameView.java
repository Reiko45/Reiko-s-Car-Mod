package com.reiko.cars.client.chassis;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameDesign.Joint;
import com.reiko.cars.chassis.FrameDesign.Tube;
import com.reiko.cars.chassis.FrameTest;
import com.reiko.cars.client.custom.CustomLook;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.tuning.Livery;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * How a frame looks on a Frame Table's screen: from straight ahead, from its side, from above, or turned any way there is; and what of it is
 * under the mouse. There's no perspective in any of them, as on a drawing. Lengths are a car's pixels: x to its right, y up, z to its back.
 */
public final class FrameView {
    /** Where it's looked at from. */
    public enum From {
        SIDE(270.0F, 0.0F), TOP(270.0F, 90.0F), FRONT(180.0F, 0.0F), FREE(232.0F, 24.0F);

        final float yaw;
        final float pitch;

        From(float yaw, float pitch) {
            this.yaw = yaw;
            this.pitch = pitch;
        }
    }

    /** What's under the mouse: a joint or a tube (the other's -1), whether it's the one on the car's left, and where it was hit, on its own side. */
    record Hit(int joint, int tube, boolean left, float[] at) {
        static final Hit NOTHING = new Hit(-1, -1, false, null);

        boolean isSomething() {
            return joint >= 0 || tube >= 0;
        }

        boolean isSame(Hit other) {
            return joint == other.joint && tube == other.tube && left == other.left;
        }
    }

    public static final net.minecraft.resources.ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    /** How near the mouse has to be to a joint and to a tube, on the screen. */
    private static final float NEAR_JOINT = 5.0F;
    private static final float NEAR_TUBE = 3.5F;
    private static final int SIDES = 10;
    /** What's how far in front: the body, what fades it, the tubes, and what's written over them. */
    private static final float BODY = 60.0F;
    private static final int FADE = 135;
    private static final float TUBES = 230.0F;
    public static final float OVER = 335.0F;
    /** How much of the depth there is that is kept: enough to say what's in front of what. */
    private static final float FLAT = 0.09F;

    public From from = From.FREE;
    float yaw = From.FREE.yaw;
    float pitch = From.FREE.pitch;
    /** Against as big as fits, and how far it's been pushed aside. */
    private float zoom = 1.0F;
    private float panX;
    private float panY;

    private float x0;
    private float y0;
    private float x1;
    private float y1;
    private float scale = 4.0F;
    private final PoseStack turned = new PoseStack();
    private final Matrix4f back = new Matrix4f();

    public void look(From from) {
        this.from = from;
        this.yaw = from.yaw;
        this.pitch = from.pitch;
        zoom = 1.0F;
        panX = 0.0F;
        panY = 0.0F;
    }

    public void turn(float byYaw, float byPitch) {
        yaw += byYaw;
        pitch = Mth.clamp(pitch + byPitch, -30.0F, 90.0F);
    }

    public void push(float x, float y) {
        panX += x;
        panY += y;
    }

    /** Bigger or smaller about where the mouse is. */
    public void zoom(float by, double mouseX, double mouseY) {
        float was = zoom;
        zoom = Mth.clamp(zoom * by, 0.6F, 8.0F);
        float cx = (x0 + x1) / 2.0F + panX;
        float cy = (y0 + y1) / 2.0F + panY;
        panX += (float) (mouseX - cx) * (1.0F - zoom / was);
        panY += (float) (mouseY - cy) * (1.0F - zoom / was);
    }

    public float scale() {
        return scale;
    }

    /** Gets ready to draw a frame of {@code kind} in that much of the screen. */
    void frame(FrameKind kind, float x0, float y0, float x1, float y1) {
        frame(kind.nose, kind.tail, kind.width, kind.highest, kind.bike ? 10.0F : 5.0F, x0, y0, x1, y1); // (bars can stand well above a motorcycle)
    }

    /** The same for anything that goes from {@code nose} to {@code tail}, as far as {@code width} to each side and up to {@code roof}, with that much {@code over} it. */
    void frame(float nose, float tail, float width, float roof, float over, float x0, float y0, float x1, float y1) {
        frame(nose, tail, width, 0.0F, roof, over, x0, y0, x1, y1);
    }

    /** The same, of what there is from {@code floor} up. */
    public void frame(float nose, float tail, float width, float floor, float roof, float over, float x0, float y0, float x1, float y1) {
        this.x0 = x0;
        this.y0 = y0;
        this.x1 = x1;
        this.y1 = y1;
        float long_ = tail - nose + 5.0F;
        float wide = width * 2.0F + 6.0F;
        float high = roof - floor + over;
        float across = from == From.FRONT ? wide : long_;
        float up = from == From.TOP ? wide : from == From.FREE ? high + wide * 0.35F : high;
        scale = Math.min((x1 - x0) / across, (y1 - y0) / up) * zoom;
        while (!turned.clear()) {
            turned.popPose();
        }
        turned.setIdentity();
        turned.translate((x0 + x1) / 2.0F + panX, (y0 + y1) / 2.0F + panY, 0.0F);
        turned.scale(scale, scale, -scale);
        turned.mulPose(Axis.ZP.rotation((float) Math.PI));
        turned.mulPose(Axis.XP.rotationDegrees(-pitch));
        turned.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        turned.translate(0.0F, -(floor + roof) / 2.0F, -(nose + tail) / 2.0F);
        turned.last().pose().invert(back);
    }

    /** Where a point of the car is on the screen, and how near (more is nearer). */
    public Vector3f onScreen(float x, float y, float z) {
        return turned.last().pose().transformPosition(new Vector3f(x, y, z));
    }

    public Vector3f onScreen(float[] at) {
        return onScreen(at[0], at[1], at[2]);
    }

    /** Which of the car's three ways is most nearly straight away from whoever's looking: 0 across it, 1 up, 2 along it. */
    public int away() {
        Vector3f way = back.transformDirection(new Vector3f(0.0F, 0.0F, 1.0F));
        float x = Math.abs(way.x);
        float y = Math.abs(way.y);
        float z = Math.abs(way.z);
        return x >= y && x >= z ? 0 : y >= z ? 1 : 2;
    }

    /** What point of the car is under the mouse, of those that are as far {@link #away} as {@code through}. */
    public float[] under(double mouseX, double mouseY, float[] through) {
        Vector3f a = back.transformPosition(new Vector3f((float) mouseX, (float) mouseY, 0.0F));
        Vector3f way = back.transformDirection(new Vector3f(0.0F, 0.0F, 1.0F));
        int axis = away();
        float t = (through[axis] - a.get(axis)) / way.get(axis);
        float[] out = {a.x + way.x * t, a.y + way.y * t, a.z + way.z * t};
        out[axis] = through[axis];
        return out;
    }

    // ---------------------------------------------------------------- what's under the mouse

    Hit at(FrameDesign design, float cowl, double mouseX, double mouseY) {
        if (mouseX < x0 || mouseY < y0 || mouseX >= x1 || mouseY >= y1) {
            return Hit.NOTHING;
        }
        Hit out = Hit.NOTHING;
        float best = Float.MAX_VALUE;
        for (int i = 0; i < design.joints.size(); i++) {
            Joint joint = design.joints.get(i);
            for (int side = 1; side >= (joint.isMiddle() ? 1 : -1); side -= 2) {
                Vector3f on = onScreen(joint.px() * side, joint.py(), joint.pz() + cowl);
                float far = (float) Math.hypot(on.x - mouseX, on.y - mouseY);
                // (Of two in one place, the nearer one; seen from its side, that's the same as the other.)
                float worse = far - on.z * 0.002F;
                if (far < NEAR_JOINT && worse < best) {
                    best = worse;
                    out = new Hit(i, -1, side < 0 && from != From.SIDE, new float[] {joint.px(), joint.py(), joint.pz() + cowl});
                }
            }
        }
        if (out.isSomething()) {
            return out;
        }
        for (int i = 0; i < design.tubes.size(); i++) {
            Tube tube = design.tubes.get(i);
            for (int side = 1; side >= -1; side -= 2) {
                float[] a = point(design, cowl, tube.a(), 1);
                float[] b = point(design, cowl, tube.b(), tube.across() ? -1 : 1);
                Vector3f p = onScreen(a[0] * side, a[1], a[2]);
                Vector3f q = onScreen(b[0] * side, b[1], b[2]);
                float dx = q.x - p.x;
                float dy = q.y - p.y;
                float long_ = dx * dx + dy * dy;
                float t = long_ < 0.01F ? 0.0F : Mth.clamp((float) ((mouseX - p.x) * dx + (mouseY - p.y) * dy) / long_, 0.0F, 1.0F);
                float far = (float) Math.hypot(p.x + dx * t - mouseX, p.y + dy * t - mouseY);
                float near = Mth.lerp(t, p.z, q.z);
                float worse = Math.max(0.0F, far - design.half(tube.gauge()) * scale) - near * 0.01F;
                if (far < Math.max(NEAR_TUBE, design.half(tube.gauge()) * scale + 1.0F) && worse < best) {
                    best = worse;
                    out = new Hit(-1, i, side < 0 && from != From.SIDE, new float[] {Mth.lerp(t, a[0], b[0]), Mth.lerp(t, a[1], b[1]), Mth.lerp(t, a[2], b[2])});
                }
            }
        }
        return out;
    }

    static float[] point(FrameDesign design, float cowl, int joint, int side) {
        Joint is = design.joints.get(joint);
        return new float[] {is.px() * side, is.py(), is.pz() + cowl};
    }

    // ---------------------------------------------------------------- drawing

    /** What to draw with so it comes out where it is, {@code near} that much in front. */
    public PoseStack pose(GuiGraphics graphics, float near) {
        PoseStack out = new PoseStack();
        out.last().pose().set(graphics.pose().last().pose()).translate(0.0F, 0.0F, near).scale(1.0F, 1.0F, FLAT).mul(turned.last().pose());
        out.last().normal().set(turned.last().normal());
        return out;
    }

    /** Lines on the floor, or on the paper: one to a block, all the way across. */
    public void grid(GuiGraphics graphics, int color, int strong) {
        if (from == From.FREE) {
            for (int i = -3; i <= 3; i++) {
                line(graphics, new float[] {i * 16.0F, 0.0F, -64.0F}, new float[] {i * 16.0F, 0.0F, 64.0F}, 0.6F, i == 0 ? strong : color);
            }
            for (int i = -4; i <= 4; i++) {
                line(graphics, new float[] {-48.0F, 0.0F, i * 16.0F}, new float[] {48.0F, 0.0F, i * 16.0F}, 0.6F, color);
            }
            return;
        }
        Vector3f zero = onScreen(0.0F, 0.0F, 0.0F);
        float step = scale * 16.0F / (scale > 9.0F ? 4.0F : 1.0F);
        for (float x = zero.x - (float) Math.floor((zero.x - x0) / step) * step; x < x1; x += step) {
            graphics.fill(Math.round(x), (int) y0, Math.round(x) + 1, (int) y1, color);
        }
        for (float y = zero.y - (float) Math.floor((zero.y - y0) / step) * step; y < y1; y += step) {
            graphics.fill((int) x0, Math.round(y), (int) x1, Math.round(y) + 1, color);
        }
        // The ground, or the middle of the car.
        graphics.fill((int) x0, Math.round(zero.y), (int) x1, Math.round(zero.y) + 1, strong);
        if (from == From.FRONT) {
            graphics.fill(Math.round(zero.x), (int) y0, Math.round(zero.x) + 1, (int) y1, strong);
        }
    }

    public void line(GuiGraphics graphics, float[] a, float[] b, float wide, int color) {
        Vector3f p = onScreen(a);
        Vector3f q = onScreen(b);
        com.reiko.cars.client.machining.Ink.line(graphics, p.x, p.y, q.x, q.y, wide, color);
    }

    /** The body it's for, on {@code design} without its tubes, and faded into {@code paper} by {@code fade} (0 to 255). */
    void body(GuiGraphics graphics, FrameDesign bare, Build build, int color, int paper, int fade) {
        body(graphics, CustomLook.of(bare.type(), build), build, color, 0.0F, paper, fade);
    }

    /** Anything with {@code build} on it, {@code back} further back than it'd be. */
    public void body(GuiGraphics graphics, CustomLook look, Build build, int color, float back, int paper, int fade) {
        PoseStack pose = pose(graphics, BODY);
        pose.translate(0.0F, 0.0F, back);
        pose.scale(16.0F, 16.0F, 16.0F);
        graphics.flush();
        Lighting.setupForEntityInInventory();
        look.draw(pose, graphics.bufferSource(), build, color, Livery.PLAIN, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 10.0, false);
        graphics.flush();
        Lighting.setupFor3DItems();
        if (fade > 0) {
            graphics.fill((int) x0, (int) y0, (int) x1, (int) y1, FADE, fade << 24 | paper & 0xFFFFFF);
            graphics.flush();
        }
    }

    /** All its tubes, in the color {@code colors} says for each; and moved by {@code moved} (x, y, z for each joint, on the right), {@code twisted} the other way on the left. */
    void tubes(GuiGraphics graphics, FrameDesign design, float cowl, IntUnaryOperator colors, @Nullable float[] moved, boolean twisted) {
        PoseStack pose = pose(graphics, TUBES);
        graphics.flush();
        Lighting.setupForEntityInInventory();
        VertexConsumer to = graphics.bufferSource().getBuffer(RenderType.entityCutoutNoCull(WHITE));
        for (int i = 0; i < design.tubes.size(); i++) {
            Tube tube = design.tubes.get(i);
            for (int side = 1; side >= -1; side -= 2) {
                float[] a = moved(design, cowl, tube.a(), side, moved, twisted);
                float[] b = moved(design, cowl, tube.b(), tube.across() ? -side : side, moved, twisted);
                tube(pose, to, a, b, design.half(tube.gauge()), tube.gauge().isSquare() ? 4 : SIDES, colors.applyAsInt(i));
            }
        }
        graphics.flush();
        Lighting.setupFor3DItems();
    }

    private static float[] moved(FrameDesign design, float cowl, int joint, int side, @Nullable float[] moved, boolean twisted) {
        float[] out = point(design, cowl, joint, side);
        if (moved != null) {
            int other = twisted && side < 0 ? -1 : 1;
            out[0] += moved[joint * 3] * side * other;
            out[1] += moved[joint * 3 + 1] * other;
            out[2] += moved[joint * 3 + 2] * other;
        }
        return out;
    }

    /** What holds the springs, the engine and the seats to it. */
    void legs(GuiGraphics graphics, FrameTest test, int color) {
        PoseStack pose = pose(graphics, TUBES);
        Lighting.setupForEntityInInventory();
        VertexConsumer to = graphics.bufferSource().getBuffer(RenderType.entityCutoutNoCull(WHITE));
        for (FrameTest.Leg leg : test.legs) {
            for (int side = 1; side >= -1; side -= 2) {
                tube(pose, to, new float[] {leg.from()[0] * side, leg.from()[1], leg.from()[2]}, new float[] {leg.to()[0] * side, leg.to()[1], leg.to()[2]}, 0.2F, 6, color);
            }
        }
        graphics.flush();
        Lighting.setupFor3DItems();
    }

    /** Whatever tubes {@code draws} wants, {@code near} that much in front. */
    public void layer(GuiGraphics graphics, float near, java.util.function.Consumer<Tubes> draws) {
        PoseStack pose = pose(graphics, near);
        graphics.flush();
        Lighting.setupForEntityInInventory();
        VertexConsumer to = graphics.bufferSource().getBuffer(RenderType.entityCutoutNoCull(WHITE));
        draws.accept((a, b, half, color) -> tube(pose, to, a, b, half, SIDES, color));
        graphics.flush();
        Lighting.setupFor3DItems();
    }

    /** Somewhere to draw round tubes. */
    public interface Tubes {
        void tube(float[] a, float[] b, float half, int color);
    }

    /** One tube that isn't there yet. */
    void tube(GuiGraphics graphics, float[] a, float[] b, float half, boolean square, int color) {
        Lighting.setupForEntityInInventory();
        tube(pose(graphics, TUBES), graphics.bufferSource().getBuffer(RenderType.entityCutoutNoCull(WHITE)), a, b, half, square ? 4 : SIDES, color);
        graphics.flush();
        Lighting.setupFor3DItems();
    }

    public static void tube(PoseStack pose, VertexConsumer to, float[] a, float[] b, float half, int sides, int color) {
        Vector3f way = new Vector3f(b[0] - a[0], b[1] - a[1], b[2] - a[2]);
        float long_ = way.length();
        if (long_ < 1.0E-3F) {
            return;
        }
        way.div(long_);
        Vector3f out = Math.abs(way.y) < 0.9F ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f side = way.cross(out, new Vector3f()).normalize();
        side.cross(way, out).normalize();
        float r = sides == 4 ? half * 1.35F : half;
        float more = half * 0.5F;
        PoseStack.Pose last = pose.last();
        for (int i = 0; i < sides; i++) {
            float from = (i - 0.5F) * Mth.TWO_PI / sides;
            float till = (i + 0.5F) * Mth.TWO_PI / sides;
            float mid = i * Mth.TWO_PI / sides;
            float[][] at = new float[4][];
            for (int k = 0; k < 4; k++) {
                float angle = k == 0 || k == 3 ? from : till;
                float along = k < 2 ? -more : long_ + more;
                float c = Mth.cos(angle) * r;
                float s = Mth.sin(angle) * r;
                at[k] = new float[] {a[0] + way.x * along + out.x * c + side.x * s, a[1] + way.y * along + out.y * c + side.y * s, a[2] + way.z * along + out.z * c + side.z * s};
            }
            for (int k = 0; k < 4; k++) {
                float angle = sides == 4 ? mid : k == 0 || k == 3 ? from : till;
                float c = Mth.cos(angle);
                float s = Mth.sin(angle);
                put(to, last, at[k], color, out.x * c + side.x * s, out.y * c + side.y * s, out.z * c + side.z * s);
            }
            for (int end = 0; end < 2; end++) { // (what closes it off)
                float[] middle = new float[3];
                for (int k = 0; k < 3; k++) {
                    middle[k] = (end == 0 ? a[k] : b[k]) + way.get(k) * (end == 0 ? -more : more);
                }
                int sign = end == 0 ? -1 : 1;
                float[][] cap = {middle, at[end == 0 ? 0 : 3], at[end == 0 ? 1 : 2], middle};
                for (float[] corner : cap) {
                    put(to, last, corner, color, way.x * sign, way.y * sign, way.z * sign);
                }
            }
        }
    }

    private static void put(VertexConsumer to, PoseStack.Pose pose, float[] at, int color, float nx, float ny, float nz) {
        to.addVertex(pose, at[0], at[1], at[2]).setColor(0xFF000000 | color).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, nx, ny, nz);
    }
}
