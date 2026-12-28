package com.reiko.cars.client.dyno;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.dyno.DynoBlock;
import com.reiko.cars.dyno.DynoBlockEntity;
import com.reiko.cars.dyno.DynoRun;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/** The screen on a dyno's console: the graph as it's made, with the run before it behind, and the numbers over it. */
public final class DynoRenderer implements BlockEntityRenderer<DynoBlockEntity> {
    /** The screen's middle, up from the bottom of the console, its face's place toward the front, and its size, in blocks. */
    private static final float SCREEN_Y = 23.0F / 16.0F;
    private static final float SCREEN_DEPTH = 4.0F / 16.0F + 0.004F;
    private static final float WIDE = 12.4F / 16.0F;
    private static final float HIGH = 8.4F / 16.0F;
    /** The screen in its own dots: this many across. */
    private static final float DOTS = 124.0F;
    private static final float DOT = WIDE / DOTS;
    private static final float TALL = HIGH / DOT;

    private final Font font;

    public DynoRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(DynoBlockEntity dyno, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction facing = dyno.getBlockState().getValue(DynoBlock.FACING);
        pose.pushPose();
        pose.translate(0.5F, SCREEN_Y, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        pose.translate(-WIDE / 2.0F, HIGH / 2.0F, SCREEN_DEPTH);
        pose.scale(DOT, -DOT, DOT); // dots from the top left corner, down
        DynoRun run = dyno.run();
        if (run == null) {
            text(pose, buffers, Component.translatable("display.reikocars.dyno").getString(), DOTS / 2.0F, TALL / 2.0F - 9.0F, 1.0F, DynoGraph.INK, 0.5F);
            text(pose, buffers, Component.translatable("display.reikocars.dyno.ready").getString(), DOTS / 2.0F, TALL / 2.0F + 5.0F, 0.6F, DynoGraph.MUTED, 0.5F);
            pose.popPose();
            return;
        }
        float top = 21.0F;
        float bottom = TALL - 5.0F;
        float left = 4.0F;
        float right = DOTS - 4.0F;
        DynoRun before = dyno.before();
        float most = DynoGraph.top(run, before);
        float revs = Math.max(run.redline(), before == null ? 0.0F : before.redline());
        VertexConsumer quads = buffers.getBuffer(RenderType.debugQuads());
        Matrix4f at = pose.last().pose();
        for (int i = 0; i <= 4; i++) {
            float y = bottom - (bottom - top) * i / 4.0F;
            quad(quads, at, left, y - 0.2F, right, y - 0.2F, 0.4F, i == 0 ? DynoGraph.AXIS : DynoGraph.GRID, 0.0F);
        }
        if (before != null) {
            curve(quads, at, before, false, 1.0, left, right, top, bottom, most, revs, DynoGraph.TORQUE_BEFORE, 0.7F, 0.02F);
            curve(quads, at, before, true, 1.0, left, right, top, bottom, most, revs, DynoGraph.POWER_BEFORE, 0.7F, 0.02F);
        }
        double progress = dyno.progress(partialTick);
        curve(quads, at, run, false, progress, left, right, top, bottom, most, revs, DynoGraph.TORQUE, 1.3F, 0.04F);
        curve(quads, at, run, true, progress, left, right, top, bottom, most, revs, DynoGraph.POWER, 1.3F, 0.06F);
        if (!run.blew()) { // (all the lines first: lettering goes in another buffer, which ends this one)
            swatch(quads, at, 4.0F, 5.5F, DynoGraph.POWER);
            swatch(quads, at, 64.0F, 5.5F, DynoGraph.TORQUE);
        }
        // Two numbers over it: now, while it's running, and the best it made after.
        int point = dyno.isRunning() ? Math.max(0, (int) Math.round(Math.min(progress, dyno.needle(partialTick)) * (DynoRun.POINTS - 1))) : run.peakPower();
        int twist = dyno.isRunning() ? point : run.peakTorque();
        if (run.blew()) {
            text(pose, buffers, Component.translatable("display.reikocars.dyno.blew").getString(), DOTS / 2.0F, 4.0F, 1.0F, DynoGraph.CRITICAL, 0.5F);
        } else if (point >= 0) {
            text(pose, buffers, Math.round(run.power()[point]) + " hp", 9.0F, 3.0F, 1.0F, DynoGraph.INK, 0.0F);
            text(pose, buffers, Math.round(run.torque(Math.max(twist, 0))) + " Nm", 69.0F, 3.0F, 1.0F, DynoGraph.INK, 0.0F);
            text(pose, buffers, PartText.rpm(run.rpm(point)) + " rpm", 9.0F, 12.5F, 0.6F, DynoGraph.MUTED, 0.0F);
            text(pose, buffers, PartText.rpm(run.rpm(Math.max(twist, 0))) + " rpm", 69.0F, 12.5F, 0.6F, DynoGraph.MUTED, 0.0F);
        }
        pose.popPose();
    }

    private static void swatch(VertexConsumer quads, Matrix4f at, float x, float y, int color) {
        quad(quads, at, x, y, x + 3.0F, y, 1.6F, color, 0.02F);
    }

    private static void curve(VertexConsumer quads, Matrix4f at, DynoRun run, boolean power, double progress, float left, float right, float top,
            float bottom, float most, float revs, int color, float thick, float out) {
        float lastX = 0.0F;
        float lastY = 0.0F;
        boolean started = false;
        for (int i = run.first(); i < run.reached() && (double) i / (DynoRun.POINTS - 1) <= progress + 1.0E-6; i++) {
            float x = left + (right - left) * run.rpm(i) / revs;
            float y = bottom - (bottom - top) * (power ? run.power()[i] : run.torque(i)) / most;
            if (started) {
                quad(quads, at, lastX, lastY, x, y, thick, color, out);
            }
            started = true;
            lastX = x;
            lastY = y;
        }
    }

    /** A straight line {@code thick} dots thick, {@code out} dots in front of the glass. */
    private static void quad(VertexConsumer quads, Matrix4f at, float x0, float y0, float x1, float y1, float thick, int color, float out) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float length = Math.max(0.001F, (float) Math.sqrt(dx * dx + dy * dy));
        float nx = -dy / length * thick / 2.0F;
        float ny = dx / length * thick / 2.0F;
        float ex = dx / length * 0.15F; // joined up at the corners
        float ey = dy / length * 0.15F;
        float z = 0.1F + out;
        quads.addVertex(at, x0 - ex - nx, y0 - ey - ny, z).setColor(color);
        quads.addVertex(at, x0 - ex + nx, y0 - ey + ny, z).setColor(color);
        quads.addVertex(at, x1 + ex + nx, y1 + ey + ny, z).setColor(color);
        quads.addVertex(at, x1 + ex - nx, y1 + ey - ny, z).setColor(color);
    }

    /** {@code text} at (x, y), {@code align} of it to the left of there. */
    private void text(PoseStack pose, MultiBufferSource buffers, String text, float x, float y, float scale, int color, float align) {
        pose.pushPose();
        pose.translate(x, y, 0.25F);
        pose.scale(scale, scale, scale);
        font.drawInBatch(text, -font.width(text) * align, 0.0F, color, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0,
                LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    /** The console is two blocks tall, so keep drawing while its top half is on screen. */
    @Override
    public AABB getRenderBoundingBox(DynoBlockEntity dyno) {
        return new AABB(dyno.getBlockPos()).expandTowards(0.0, 1.0, 0.0);
    }
}
