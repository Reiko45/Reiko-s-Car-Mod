package com.reiko.cars.client.bikeparts;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.bikeparts.BikePartDesign;
import com.reiko.cars.bikeparts.TankDesign;
import com.reiko.cars.client.custom.CustomLook;
import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.tuning.Livery;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * A motorcycle on a Motorcycle Bench's screen, from as near as shows what's being drawn for it, turned any way round. There's no perspective in it, as on a drawing,
 * so whatever's dragged stays under the mouse. Lengths are the motorcycle's pixels: x to its right, y up, z to its back.
 */
final class BikePartView {
    private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    private static final float DEEP = 140.0F;
    /** How much of the depth there is that's kept: enough to say what's in front of what. */
    private static final float FLAT = 0.12F;
    /** Ways to look at it that a button goes round: from in front and to the side, straight at its side, from above, from its front, and from where whoever's riding sits. */
    private static final float[][] LOOKS = {{232.0F, 24.0F}, {270.0F, 0.0F}, {270.0F, 89.0F}, {180.0F, 0.0F}, {20.0F, 34.0F}};

    /**
     * Where something's fitted on a motorcycle: what it's measured from there, and how far that leans back, in degrees.
     *
     * @param length how long the backbone it's on is
     */
    record Seat(float y, float z, float lean, float length) {
        static Seat of(BikePartDesign design, FrameKind frame, Build build) {
            PartSlot slot = design instanceof TankDesign ? PartSlot.FUEL_TANK : PartSlot.STEERING_WHEEL;
            Layout layout = Layout.of(frame, build.with(slot, Fitted.tight(CustomParts.get(design.part()).with(design))));
            Layout.Piece piece = layout.pieces.stream().filter(each -> each.slot == slot).findFirst().orElseThrow();
            float[] at = layout.point(piece, 0.0F, 0.0F, 0.0F);
            float[] behind = layout.point(piece, 0.0F, 0.0F, 8.0F);
            return new Seat(at[1], at[2], (float) Math.toDegrees(Math.atan2(at[1] - behind[1], behind[2] - at[2])), BikeStance.of(frame).tank());
        }

        /** Where {@code at} of the part is on the motorcycle. */
        float[] on(float[] at) {
            float[] way = turned(at);
            return new float[] {way[0], way[1] + y, way[2] + z};
        }

        private float[] turned(float[] way) {
            float cos = Mth.cos(lean * Mth.DEG_TO_RAD);
            float sin = Mth.sin(lean * Mth.DEG_TO_RAD);
            return new float[] {way[0], way[1] * cos - way[2] * sin, way[1] * sin + way[2] * cos};
        }

        /** The other way about: where on the part a point of the motorcycle is. */
        float[] off(float[] at) {
            float cos = Mth.cos(lean * Mth.DEG_TO_RAD);
            float sin = Mth.sin(lean * Mth.DEG_TO_RAD);
            float up = at[1] - y;
            float back = at[2] - z;
            return new float[] {at[0], up * cos + back * sin, back * cos - up * sin};
        }
    }

    float yaw = LOOKS[0][0];
    float pitch = LOOKS[0][1];
    private int look;
    private float zoom = 1.0F;
    private float scale = 6.0F;
    private final PoseStack turned = new PoseStack();
    private final Matrix4f back = new Matrix4f();

    /** Goes on to the next way there is of looking at it. */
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
        pitch = Mth.clamp(pitch + byPitch, -60.0F, 89.0F);
    }

    void zoom(float by) {
        zoom = Mth.clamp(zoom * by, 0.45F, 3.5F);
    }

    /** Gets ready to draw what's {@code half} as wide, as high and as long as that about {@code middle}, in that much of the screen. */
    void frame(float[] middle, float[] half, float x0, float y0, float x1, float y1) {
        double sin = Math.abs(Math.sin(Math.toRadians(yaw)));
        double cos = Math.abs(Math.cos(Math.toRadians(yaw)));
        double across = Math.max(half[0], half[2]) * 0.35 + 0.65 * (half[0] * cos + half[2] * sin);
        double tall = half[1] * Math.cos(Math.toRadians(pitch)) + (half[0] * sin + half[2] * cos) * Math.abs(Math.sin(Math.toRadians(pitch)));
        scale = (float) Math.min((x1 - x0) / 2.0 / across, (y1 - y0) / 2.0 / tall) * zoom;
        while (!turned.clear()) {
            turned.popPose();
        }
        turned.setIdentity();
        turned.translate((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, 0.0F);
        turned.scale(scale, scale, -scale);
        turned.mulPose(Axis.ZP.rotation((float) Math.PI));
        turned.mulPose(Axis.XP.rotationDegrees(-pitch));
        turned.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        turned.translate(-middle[0], -middle[1], -middle[2]);
        turned.last().pose().invert(back);
    }

    float scale() {
        return scale;
    }

    /** Where a point is on the screen, and how near (more is nearer). */
    Vector3f onScreen(float[] at) {
        return turned.last().pose().transformPosition(new Vector3f(at[0], at[1], at[2]));
    }

    /** {@code at} moved by that much of the screen, and by {@code nearer} towards whoever's looking. */
    float[] moved(float[] at, double x, double y, float nearer) {
        Vector3f way = back.transformDirection(new Vector3f((float) x, (float) y, nearer * scale));
        return new float[] {at[0] + way.x, at[1] + way.y, at[2] + way.z};
    }

    /** Whether the motorcycle's right is the side that's nearer: 1 if it is, or -1. */
    int near() {
        return onScreen(new float[] {1.0F, 0.0F, 0.0F}).z >= onScreen(new float[] {-1.0F, 0.0F, 0.0F}).z ? 1 : -1;
    }

    private PoseStack pose(GuiGraphics graphics) {
        PoseStack out = new PoseStack();
        out.last().pose().set(graphics.pose().last().pose()).translate(0.0F, 0.0F, DEEP).scale(1.0F, 1.0F, FLAT).mul(turned.last().pose());
        out.last().normal().set(turned.last().normal());
        return out;
    }

    /** All of a motorcycle on {@code frame}, whose frame's painted {@code color}. */
    void bike(GuiGraphics graphics, FrameKind frame, Build build, int color) {
        PoseStack pose = pose(graphics);
        pose.scale(16.0F, 16.0F, 16.0F);
        graphics.flush();
        Lighting.setupForEntityInInventory();
        CustomLook.of(frame, build, 0).draw(pose, graphics.bufferSource(), build, color, Livery.PLAIN, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 6.0, false);
        graphics.flush();
        Lighting.setupFor3DItems();
    }

    /** {@code part} by itself while it's being pulled about, where it'd be: only its shape, in two colors. */
    void sketch(GuiGraphics graphics, CustomPart part, String model, Seat seat, int color, int trim) {
        PartMesh mesh = PartMesh.of(part.shape(), model);
        PoseStack pose = pose(graphics);
        pose.translate(0.0F, seat.y, seat.z);
        pose.mulPose(Axis.XP.rotationDegrees(seat.lean));
        PoseStack.Pose last = pose.last();
        graphics.flush();
        Lighting.setupForEntityInInventory();
        VertexConsumer to = graphics.bufferSource().getBuffer(RenderType.entityCutoutNoCull(WHITE));
        boolean painted = false;
        for (int face = 0; face < mesh.faces; face++) {
            painted |= mesh.bone(face) == PartMesh.BODY;
        }
        for (int face = 0; face < mesh.faces; face++) {
            int is = 0xFF000000 | (mesh.bone(face) == PartMesh.BODY || !painted ? color : trim);
            for (int i = 0; i < 4; i++) {
                int at = face * 12 + i * 3;
                to.addVertex(last, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2]).setColor(FastColor.ARGB32.opaque(is)).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT).setNormal(last, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
        graphics.flush();
        Lighting.setupFor3DItems();
    }
}
