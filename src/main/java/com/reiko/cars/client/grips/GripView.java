package com.reiko.cars.client.grips;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.grips.Choice;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.grips.GripForm;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * A steering wheel or a gear lever on a Carving Bench's screen, turned any way round. There's no perspective in it, as on a drawing, so what's dragged stays under the
 * mouse. Lengths are the model's pixels: x to the right of whoever's driving, y up, z towards them.
 */
final class GripView {
    private static final float DEEP = 150.0F;
    /** How much of the depth there is that's kept: enough to say what's in front of what. */
    private static final float FLAT = 0.2F;
    /** How big half of the biggest wheel is. */
    private static final float BIGGEST = 4.5F;
    /** Ways to look at a wheel, and at a lever, that a button goes round: from the driver's seat, from one side, and from behind (or above). */
    private static final float[][] WHEEL_LOOKS = {{0.0F, 0.0F}, {38.0F, 16.0F}, {-32.0F, -8.0F}, {160.0F, 8.0F}};
    private static final float[][] KNOB_LOOKS = {{0.0F, 6.0F}, {-38.0F, 22.0F}, {-90.0F, 4.0F}, {-28.0F, 58.0F}};

    /** How far round it the eye is, to the right, and how far up. */
    private float yaw;
    private float pitch;
    private int look;
    private float zoom = 1.0F;
    private boolean wheel = true;

    private float scale = 6.0F;
    private final PoseStack turned = new PoseStack();
    private final Matrix4f back = new Matrix4f();

    /** Looks at the one or the other, from the driver's seat. */
    void of(boolean wheel) {
        this.wheel = wheel;
        look = 0;
        float[] first = (wheel ? WHEEL_LOOKS : KNOB_LOOKS)[0];
        look(first[0], first[1]);
    }

    void next() {
        float[][] looks = wheel ? WHEEL_LOOKS : KNOB_LOOKS;
        look = (look + 1) % looks.length;
        look(looks[look][0], looks[look][1]);
    }

    void look(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
        zoom = 1.0F;
    }

    void turn(float byYaw, float byPitch) {
        yaw += byYaw;
        pitch = Mth.clamp(pitch + byPitch, -75.0F, 88.0F);
    }

    void zoom(float by) {
        zoom = Mth.clamp(zoom * by, 0.6F, 4.0F);
    }

    /** Gets ready to draw {@code design} in that much of the screen: all of it, or if it's a lever and not {@code whole}, mostly the knob. */
    void frame(GripDesign design, boolean whole, float x0, float y0, float x1, float y1) {
        float middle = 0.0F;
        float back = 0.0F;
        float half;
        if (design.isWheel()) {
            half = Mth.lerp(0.45F, BIGGEST, GripForm.radius(design) + 0.55F);
        } else {
            float[] top = GripForm.top(design);
            float tall = GripForm.tall(design);
            boolean across = design.is(Choice.ACROSS);
            middle = whole ? (top[0] + tall) / 2.0F : top[0] + (across ? 0.5F : tall / 2.0F);
            back = whole ? 0.3F : top[1];
            half = whole ? (top[0] + tall) / 2.0F + 0.5F : 2.2F;
        }
        scale = Math.min(x1 - x0, y1 - y0) / 2.0F / half * zoom;
        while (!turned.clear()) {
            turned.popPose();
        }
        turned.setIdentity();
        turned.translate((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, 0.0F);
        turned.scale(scale, scale, -scale);
        turned.mulPose(Axis.ZP.rotation((float) Math.PI));
        turned.mulPose(Axis.XP.rotationDegrees(-pitch));
        turned.mulPose(Axis.YP.rotationDegrees(180.0F + yaw));
        turned.translate(0.0F, -middle, -back);
        turned.last().pose().invert(this.back);
    }

    /** Whether it's looked at from near enough the front for what's drawn on the screen to be where it seems. */
    boolean isFacing() {
        return Math.abs(Mth.wrapDegrees(yaw)) < 55.0F && Math.abs(pitch) < 50.0F;
    }

    float scale() {
        return scale;
    }

    /** Where a point is on the screen, and how near (more is nearer). */
    Vector3f onScreen(float x, float y, float z) {
        return turned.last().pose().transformPosition(new Vector3f(x, y, z));
    }

    /** Which point that's {@code z} forward is under that place on the screen: x and y. */
    float[] under(double x, double y, float z) {
        Vector3f from = back.transformPosition(new Vector3f((float) x, (float) y, 0.0F));
        Vector3f way = back.transformDirection(new Vector3f(0.0F, 0.0F, 1.0F));
        float far = Math.abs(way.z) < 1.0E-5F ? 0.0F : (z - from.z) / way.z;
        return new float[] {from.x + way.x * far, from.y + way.y * far};
    }

    void draw(GuiGraphics graphics, GripDesign design) {
        PoseStack pose = new PoseStack();
        pose.last().pose().set(graphics.pose().last().pose()).translate(0.0F, 0.0F, DEEP).scale(1.0F, 1.0F, FLAT).mul(turned.last().pose());
        pose.last().normal().set(turned.last().normal());
        graphics.flush();
        Lighting.setupForEntityInInventory();
        PartMesh mesh = GripLook.mesh(GripLook.part(design));
        GripLook.draw(mesh, -1, pose.last(), graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
    }
}
