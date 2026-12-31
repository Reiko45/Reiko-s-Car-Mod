package com.reiko.cars.client.seats;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.seats.SeatDesign;
import com.reiko.cars.seats.SeatShapes;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * A seat on a Seat Bench's screen, turned any way round. There's no perspective in it, as on a drawing, so what's dragged stays under the mouse. Lengths are the model's
 * pixels: its zero is the hips of whoever'd be in it, who faces -z.
 */
final class SeatView {
    private static final float DEEP = 150.0F;
    /** How much of the depth there is that's kept: enough to say what's in front of what. */
    private static final float FLAT = 0.2F;
    /** Ways to look at one that a button goes round: from the front and a bit to the side, straight on, from the side, and from behind. */
    private static final float[][] LOOKS = {{38.0F, 14.0F}, {0.0F, 2.0F}, {90.0F, 2.0F}, {150.0F, 14.0F}};

    /** How far round it the eye is, from in front, and how far up. */
    private float yaw = LOOKS[0][0];
    private float pitch = LOOKS[0][1];
    private int look;
    private float zoom = 1.0F;

    private float scale = 6.0F;
    private final PoseStack turned = new PoseStack();

    void next() {
        look = (look + 1) % LOOKS.length;
        look(LOOKS[look][0], LOOKS[look][1]);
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

    /** Gets ready to draw {@code design} in that much of the screen, as big as fits however far round it's turned. */
    void frame(SeatDesign design, float x0, float y0, float x1, float y1) {
        PartMesh whole = PartMesh.of(SeatLook.part(design).shape(), SeatShapes.SHOWN);
        float middle = (whole.min[1] + whole.max[1]) / 2.0F;
        float along = (whole.min[2] + whole.max[2]) / 2.0F;
        float round = (float) Math.hypot(Math.max(-whole.min[0], whole.max[0]), whole.max[2] - along);
        // (The corners of it that are furthest round are neither all the way up nor all the way down.)
        float tall = (whole.max[1] - whole.min[1]) * Mth.cos(pitch * Mth.DEG_TO_RAD) + 1.3F * round * Math.abs(Mth.sin(pitch * Mth.DEG_TO_RAD));
        scale = zoom * Math.min((y1 - y0) / tall, (x1 - x0) / (2.0F * round));
        while (!turned.clear()) {
            turned.popPose();
        }
        turned.setIdentity();
        turned.translate((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, 0.0F);
        turned.scale(scale, scale, -scale);
        turned.mulPose(Axis.ZP.rotation((float) Math.PI));
        turned.mulPose(Axis.XP.rotationDegrees(-pitch));
        turned.mulPose(Axis.YP.rotationDegrees(yaw));
        turned.translate(0.0F, -middle, -along);
    }

    /** Whether it's looked at from anywhere but behind it, so there's something to take hold of. */
    boolean isFacing() {
        return Math.abs(Mth.wrapDegrees(yaw)) < 105.0F && pitch > -40.0F;
    }

    /** Where a point is on the screen, and how near (more is nearer). */
    Vector3f onScreen(float[] at) {
        return turned.last().pose().transformPosition(new Vector3f(at[0], at[1], at[2]));
    }

    /** @param model what there is of it to see: all of it, the foam, or the bare frame */
    void draw(GuiGraphics graphics, SeatDesign design, String model) {
        PoseStack pose = new PoseStack();
        pose.last().pose().set(graphics.pose().last().pose()).translate(0.0F, 0.0F, DEEP).scale(1.0F, 1.0F, FLAT).mul(turned.last().pose());
        pose.last().normal().set(turned.last().normal());
        graphics.flush();
        Lighting.setupForEntityInInventory();
        SeatLook.draw(PartMesh.of(SeatLook.part(design).shape(), model), null, -1, pose.last(), graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
    }

    static String model(int layer) {
        return layer == 0 ? SeatShapes.SHOWN : layer == 1 ? SeatShapes.BARE : SeatShapes.FRAME;
    }
}
