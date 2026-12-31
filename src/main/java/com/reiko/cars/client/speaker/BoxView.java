package com.reiko.cars.client.speaker;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxShapes;
import com.reiko.cars.speaker.BoxShapes.Plane;
import com.reiko.cars.speaker.BoxThing;
import com.reiko.cars.speaker.BoxTuning;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * A speaker box on a Speaker Bench's screen, turned any way round. There's no perspective in it, as on a drawing, so what's dragged stays under the mouse. Lengths are the
 * model's pixels: x to the right of whoever's looking at its speakers, y up, and z towards them.
 */
final class BoxView {
    private static final float DEEP = 150.0F;
    /** How much of the depth there is that's kept: enough to say what's in front of what. */
    private static final float FLAT = 0.2F;
    /** Ways to look at it that a button goes round: from a bit to one side, straight on, from the other side, from behind, and from over it. */
    private static final float[][] LOOKS = {{-27.0F, 15.0F}, {0.0F, 0.0F}, {38.0F, 24.0F}, {152.0F, 22.0F}, {0.0F, 88.0F}};
    private static final float[][] UP_LOOKS = {{-27.0F, 46.0F}, {0.0F, 88.0F}, {38.0F, 30.0F}, {152.0F, 40.0F}, {0.0F, 0.0F}};

    /** How far round it the eye is, to the right, and how far up. */
    private float yaw = LOOKS[0][0];
    private float pitch = LOOKS[0][1];
    private int look;
    private float zoom = 1.0F;
    private boolean up;

    private final PoseStack turned = new PoseStack();
    private final Matrix4f back = new Matrix4f();

    /** Looks at where the speakers are, if they weren't there before. */
    void of(BoxDesign design) {
        if (design.isUp() != up) {
            up = design.isUp();
            show(0);
        }
    }

    void next() {
        show((look + 1) % LOOKS.length);
    }

    void show(int which) {
        look = which;
        float[] way = (up ? UP_LOOKS : LOOKS)[which];
        look(way[0], way[1]);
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

    /** Gets ready to draw {@code design} in that much of the screen. */
    void frame(BoxDesign design, float x0, float y0, float x1, float y1) {
        // (A little one's a bit smaller than a big one, but there's always enough of it to see.)
        float cos = Math.abs(Mth.cos(yaw * Mth.DEG_TO_RAD));
        float sin = Math.abs(Mth.sin(yaw * Mth.DEG_TO_RAD));
        float over = Math.abs(Mth.sin(pitch * Mth.DEG_TO_RAD));
        float across = design.wide() * cos + design.deep() * sin;
        float high = design.tall() * Mth.cos(pitch * Mth.DEG_TO_RAD) + (design.deep() * cos + design.wide() * sin) * over;
        float scale = Math.min((x1 - x0) / (across + 2.0F), (y1 - y0) / (high + 2.0F)) * zoom;
        while (!turned.clear()) {
            turned.popPose();
        }
        turned.setIdentity();
        turned.translate((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, 0.0F);
        turned.scale(scale, scale, -scale);
        turned.mulPose(Axis.ZP.rotation((float) Math.PI));
        turned.mulPose(Axis.XP.rotationDegrees(-pitch));
        turned.mulPose(Axis.YP.rotationDegrees(180.0F + yaw));
        turned.translate(0.0F, -design.tall() / 2.0F, -design.deep() / 2.0F);
        turned.last().pose().invert(this.back);
    }

    /** The board {@code kind}'s on: with speakers inside, they're on one further in. */
    private static Plane board(BoxDesign design, BoxThing.Kind kind) {
        Plane face = BoxShapes.face(design);
        if (kind != BoxThing.Kind.CONE || design.kind() != BoxTuning.BANDPASS) {
            return face;
        }
        return new Plane(face.at(0.0F, 0.0F, -BoxShapes.inset(design)), face.right(), face.up(), face.out());
    }

    /** Whether the side everything's on is turned enough this way for what's drawn on the screen to be where it seems. */
    boolean isFacing(BoxDesign design) {
        float[] out = BoxShapes.face(design).out();
        Vector3f way = turned.last().pose().transformDirection(new Vector3f(out[0], out[1], out[2]));
        return way.z / way.length() > 0.45F;
    }

    /** Where a point of the model is on the screen, and how near (more is nearer). */
    Vector3f onScreen(float x, float y, float z) {
        return turned.last().pose().transformPosition(new Vector3f(x, y, z));
    }

    /** Where a place on the board {@code kind}'s on is on the screen: in centimeters, as {@link BoxThing}s have it. */
    Vector3f onScreen(BoxDesign design, BoxThing.Kind kind, float x, float y) {
        float[] at = board(design, kind).at(x * BoxDesign.PIXELS, y * BoxDesign.PIXELS, 0.0F);
        return onScreen(at[0], at[1], at[2]);
    }

    /** And which place on it is under that place on the screen. */
    float[] under(BoxDesign design, BoxThing.Kind kind, double x, double y) {
        Plane plane = board(design, kind);
        Vector3f from = back.transformPosition(new Vector3f((float) x, (float) y, 0.0F));
        Vector3f way = back.transformDirection(new Vector3f(0.0F, 0.0F, 1.0F));
        float[] out = plane.out();
        float[] zero = plane.zero();
        float along = way.x * out[0] + way.y * out[1] + way.z * out[2];
        float far = Math.abs(along) < 1.0E-6F ? 0.0F : ((zero[0] - from.x) * out[0] + (zero[1] - from.y) * out[1] + (zero[2] - from.z) * out[2]) / along;
        float px = from.x + way.x * far - zero[0];
        float py = from.y + way.y * far - zero[1];
        float pz = from.z + way.z * far - zero[2];
        return new float[] {(px * plane.right()[0] + py * plane.right()[1] + pz * plane.right()[2]) / BoxDesign.PIXELS,
                (px * plane.up()[0] + py * plane.up()[1] + pz * plane.up()[2]) / BoxDesign.PIXELS};
    }

    /** Draws it, with its cones {@code out} that many pixels. */
    void draw(GuiGraphics graphics, BoxDesign design, float out) {
        PoseStack pose = new PoseStack();
        pose.last().pose().set(graphics.pose().last().pose()).translate(0.0F, 0.0F, DEEP).scale(1.0F, 1.0F, FLAT).mul(turned.last().pose());
        pose.last().normal().set(turned.last().normal());
        graphics.flush();
        Lighting.setupForEntityInInventory();
        BoxLook.draw(BoxLook.mesh(BoxLook.part(design)), design, out, -1, pose.last(), graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
    }
}
