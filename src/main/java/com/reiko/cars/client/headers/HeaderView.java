package com.reiko.cars.client.headers;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.interior.Dressed;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.headers.HeaderLayout;
import com.reiko.cars.headers.HeaderRoute;
import com.reiko.cars.headers.HeaderRoute.Pipe;
import com.reiko.cars.headers.HeaderShapes;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * An engine on a Header Bench's screen, with the pipes on one side of it, turned any way round. There's no perspective in it, as on a drawing, so a bend that's
 * dragged stays under the mouse. Lengths are the model's pixels, from the engine's foot: x out to its right, y up, z to its back.
 */
final class HeaderView {
    private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    private static final int SIDES = 10;
    private static final float DEEP = 150.0F;
    /** How much of the depth there is that's kept: enough to say what's in front of what. */
    private static final float FLAT = 0.2F;
    /** How far out there's room for pipes, and how far under an engine's foot. */
    private static final float ROOM = 7.2F;
    private static final float LOW = 1.3F;

    /** Ways to look at it that a button goes round: from in front and to the side, straight at its side, from above, and from its front. */
    private static final float[][] LOOKS = {{-42.0F, 22.0F}, {-90.0F, 0.0F}, {-90.0F, 90.0F}, {0.0F, 0.0F}};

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
        pitch = Mth.clamp(pitch + byPitch, -60.0F, 90.0F);
    }

    void zoom(float by) {
        zoom = Mth.clamp(zoom * by, 0.7F, 3.5F);
    }

    /** Gets ready to draw one of {@code layout} in that much of the screen. */
    void frame(HeaderLayout layout, HeaderRoute route, float x0, float y0, float x1, float y1) {
        PartMesh engine = PartMesh.of("engine_" + layout.family, "one");
        float front = engine.min[2];
        float end = Math.max(engine.max[2], route.outlet[2]) + 0.9F;
        float side = -engine.min[0];
        float top = engine.max[1];
        float[] middle = {(ROOM - side) / 2.0F, (top - LOW) / 2.0F, (front + end) / 2.0F};
        // As big as all there's room for fits, turned like this. (Going by where the pipes are, it'd jump about as they're dragged.)
        float[] box = {ROOM - middle[0], top - middle[1], end - middle[2]};
        double sin = Math.sin(Math.toRadians(yaw));
        double cos = Math.cos(Math.toRadians(yaw));
        double across = Math.abs(box[0] * cos) + Math.abs(box[2] * sin);
        double deep = Math.abs(box[0] * sin) + Math.abs(box[2] * cos);
        double tall = box[1] * Math.cos(Math.toRadians(pitch)) + deep * Math.abs(Math.sin(Math.toRadians(pitch)));
        scale = (float) Math.min((x1 - x0 - 8.0F) / 2.0 / across, (y1 - y0 - 6.0F) / 2.0 / tall) * zoom;
        scale *= 1.0F + 0.16F * Math.abs((float) Math.sin(2.0 * Math.toRadians(yaw))) * Mth.cos(pitch * Mth.DEG_TO_RAD); // (there's nothing in the corners, and they're what sticks out)
        while (!turned.clear()) {
            turned.popPose();
        }
        turned.setIdentity();
        turned.translate((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, 0.0F);
        turned.scale(scale, scale, -scale);
        turned.mulPose(Axis.ZP.rotation((float) Math.PI));
        turned.mulPose(Axis.XP.rotationDegrees(-pitch));
        turned.mulPose(Axis.YP.rotationDegrees(-yaw));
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

    private PoseStack pose(GuiGraphics graphics) {
        PoseStack out = new PoseStack();
        out.last().pose().set(graphics.pose().last().pose()).translate(0.0F, 0.0F, DEEP).scale(1.0F, 1.0F, FLAT).mul(turned.last().pose());
        out.last().normal().set(turned.last().normal());
        return out;
    }

    /** The engine, by itself; darker by {@code by}, so that what's on it stands out. */
    void engine(GuiGraphics graphics, CustomPart engine, float by) {
        int grey = Math.round(255.0F * by);
        mesh(graphics, PartMesh.of(engine.id(), "one"), engine.factoryColor(), 0xFF000000 | grey << 16 | grey << 8 | grey);
    }

    /** A set of headers as they'd come off the bench. */
    void headers(GuiGraphics graphics, CustomPart headers) {
        mesh(graphics, PartMesh.of(headers.shape(), HeaderShapes.MODEL), headers.factoryColor(), -1);
    }

    private void mesh(GuiGraphics graphics, PartMesh mesh, int paint, int tint) {
        PoseStack.Pose last = pose(graphics).last();
        graphics.flush();
        Lighting.setupForEntityInInventory();
        VertexConsumer to = graphics.bufferSource().getBuffer(RenderType.entityCutoutNoCull(Dressed.texture(mesh, null)));
        int painted = net.minecraft.util.FastColor.ARGB32.multiply(0xFF000000 | paint, tint);
        for (int face = 0; face < mesh.faces; face++) {
            int color = mesh.bone(face) == PartMesh.BODY ? painted : tint;
            for (int i = 0; i < 4; i++) {
                int at = face * 12 + i * 3;
                to.addVertex(last, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2]).setColor(color)
                        .setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(last, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
        graphics.flush();
        Lighting.setupFor3DItems();
    }

    /** {@code pipe} in one color, {@code half} as thick as that. */
    void pipe(GuiGraphics graphics, Pipe pipe, float half, int color) {
        PoseStack pose = pose(graphics);
        graphics.flush();
        Lighting.setupForEntityInInventory();
        VertexConsumer to = graphics.bufferSource().getBuffer(RenderType.entityCutoutNoCull(WHITE));
        float[][] way = pipe.way();
        for (int i = 1; i < way.length; i++) {
            tube(pose, to, way[i - 1], way[i], way[Math.max(0, i - 2)], way[Math.min(way.length - 1, i + 1)], half, color);
        }
        graphics.flush();
        Lighting.setupFor3DItems();
    }

    /** A straight piece from {@code a} to {@code b}, its ends cut to meet what comes before and after. */
    private static void tube(PoseStack pose, VertexConsumer to, float[] a, float[] b, float[] before, float[] after, float half, int color) {
        Vector3f p = new Vector3f(a[0], a[1], a[2]);
        Vector3f q = new Vector3f(b[0], b[1], b[2]);
        Vector3f here = new Vector3f(q).sub(p);
        if (here.lengthSquared() < 1.0E-6F) {
            return;
        }
        here.normalize();
        Vector3f first = new Vector3f(q).sub(before[0], before[1], before[2]).normalize();
        Vector3f second = new Vector3f(after[0], after[1], after[2]).sub(p).normalize();
        Vector3f up = Math.abs(here.y) > 0.9F ? new Vector3f(0, 0, 1) : new Vector3f(0, 1, 0);
        PoseStack.Pose last = pose.last();
        for (int k = 0; k < SIDES; k++) {
            for (int c = 0; c < 4; c++) {
                boolean end = c == 1 || c == 2;
                double turn = 2.0 * Math.PI * (k + (c < 2 ? 0 : 1)) / SIDES;
                Vector3f on = end ? second : first;
                Vector3f side = new Vector3f(up).cross(on).normalize();
                Vector3f over = new Vector3f(on).cross(side).normalize();
                Vector3f out = side.mul((float) Math.sin(turn)).add(over.mul((float) Math.cos(turn)));
                Vector3f at = end ? q : p;
                to.addVertex(last, at.x + out.x * half, at.y + out.y * half, at.z + out.z * half).setColor(color).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT).setNormal(last, out.x, out.y, out.z);
            }
        }
    }
}
