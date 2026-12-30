package com.reiko.cars.client.assist;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.reiko.cars.assist.ParkAssist;
import com.reiko.cars.assist.Route;
import com.reiko.cars.assist.Space;
import com.reiko.cars.client.custom.DriverControls;
import com.reiko.cars.custom.CustomCar;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** What a car that's parking itself shows its driver on the ground: the spaces it's found, the one it'd take, and the way it's going to get into it. */
public final class AssistMarks {
    /** Flat colors on the ground, that hide nothing behind them from what's drawn later. */
    private static final RenderType FLAT = RenderType.create("reikocars_assist_marks", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, true,
            RenderType.CompositeState.builder().setShaderState(RenderStateShard.POSITION_COLOR_SHADER).setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setLayeringState(RenderStateShard.POLYGON_OFFSET_LAYERING).setWriteMaskState(RenderStateShard.COLOR_WRITE).setCullState(RenderStateShard.NO_CULL).createCompositeState(false));
    private static final float LIFT = 0.035F;
    private static final int CHOSEN = 0x4FC3F7;
    private static final int GOING = 0x6EE7A0;
    private static final int OTHER = 0xDDE6EE;
    private static final int BACKWARDS = 0xFFB74D;

    private final VertexConsumer consumer;
    private final Matrix4f pose;
    private final Vec3 eye;
    /** What's being drawn on: its middle, and which way's along it and which to its left. */
    private Vec3 at = Vec3.ZERO;
    private Vec3 along = Vec3.ZERO;
    private Vec3 left = Vec3.ZERO;

    private AssistMarks(VertexConsumer consumer, Matrix4f pose, Vec3 eye) {
        this.consumer = consumer;
        this.pose = pose;
        this.eye = eye;
    }

    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = DriverControls.driving(minecraft);
        if (car == null || car.assists().park().doing() == ParkAssist.Doing.OFF || minecraft.options.hideGui) {
            return;
        }
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        AssistMarks marks = new AssistMarks(buffers.getBuffer(FLAT), event.getPoseStack().last().pose(), event.getCamera().getPosition());
        marks.draw(car.assists().park(), minecraft.level.getGameTime() % 24000L + event.getPartialTick().getGameTimeDeltaPartialTick(false));
        buffers.endBatch(FLAT);
    }

    private void draw(ParkAssist park, float time) {
        Space chosen = park.chosen();
        float pulse = 0.5F + 0.5F * Mth.sin(time * 0.25F);
        if (park.doing() == ParkAssist.Doing.LOOKING) {
            for (Space space : park.spaces()) {
                if (space != chosen) {
                    space(space, OTHER, 0.55F, 0.06F, false);
                }
            }
        }
        if (chosen != null) {
            boolean looking = park.doing() == ParkAssist.Doing.LOOKING;
            space(chosen, looking ? CHOSEN : GOING, looking ? 0.75F + 0.25F * pulse : 0.9F, park.doing() == ParkAssist.Doing.THINKING ? 0.08F + 0.2F * pulse : 0.2F, true);
        }
        Route route = park.route();
        if (route != null) {
            route(route, park.left(), time);
        }
    }

    private void space(Space space, int color, float edge, float fill, boolean signed) {
        double yaw = Math.toRadians(space.yaw());
        at = space.at();
        along = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
        left = new Vec3(along.z, 0.0, -along.x);
        double l = space.length() / 2.0;
        double w = Math.min(space.width(), 3.4) / 2.0;
        double t = signed ? 0.13 : 0.09;
        quad(-l, -w, l, w, color, fill);
        if (signed) {
            quad(-l, -w, l, -w + t, color, edge);
            quad(-l, w - t, l, w, color, edge);
            quad(-l, -w + t, -l + t, w - t, color, edge);
            quad(l - t, -w + t, l, w - t, color, edge);
            // A P, the right way up for whoever's looking at it.
            if (at.subtract(eye).dot(along) < 0.0) {
                along = along.scale(-1.0);
                left = left.scale(-1.0);
            }
            double s = 0.16;
            quad(-1.0, 0.5 - s, 1.0, 0.5 + s, color, edge);
            quad(1.0 - s * 2.0, -0.34, 1.0, 0.5 - s, color, edge);
            quad(-s, -0.34, s, 0.5 - s, color, edge);
            quad(-s, -0.34 - s * 2.0, 1.0, -0.34, color, edge);
            return;
        }
        // The others have only their corners.
        double c = 0.9;
        for (int end = -1; end <= 1; end += 2) {
            for (int side = -1; side <= 1; side += 2) {
                quad(end * l, side * w, end * (l - c), side * (w - t), color, edge);
                quad(end * l, side * w, end * (l - t), side * (w - c), color, edge);
            }
        }
    }

    /** What's left of the way there, with light running along it: another color where it's backing up. */
    private void route(Route route, double togo, float time) {
        List<Route.Point> points = route.points;
        double step = route.length() / points.size();
        int from = Mth.clamp(points.size() - (int) (togo / step), 0, points.size());
        for (int i = from; i + 1 < points.size(); i++) {
            Route.Point a = points.get(i);
            Route.Point b = points.get(i + 1);
            if (a.gear() != b.gear()) {
                continue;
            }
            float wave = 0.5F + 0.5F * Mth.sin((float) (i * step * 2.2) - time * 0.45F);
            float in = Math.min(1.0F, (i - from) / 4.0F);
            float alpha = (0.28F + 0.45F * wave * wave) * in;
            int color = a.gear() > 0 ? GOING : BACKWARDS;
            double half = 0.17;
            corner(a, half, color, alpha);
            corner(a, -half, color, alpha);
            corner(b, -half, color, alpha);
            corner(b, half, color, alpha);
        }
    }

    private void corner(Route.Point point, double aside, int color, float alpha) {
        // (To its left: with angles turning to the left from south, that's east when it's pointed south.)
        point(new Vec3(point.x() + Math.cos(point.angle()) * aside, point.y() + LIFT, point.z() - Math.sin(point.angle()) * aside), color, alpha);
    }

    private void quad(double u0, double v0, double u1, double v1, int color, float alpha) {
        point(on(u0, v0), color, alpha);
        point(on(u0, v1), color, alpha);
        point(on(u1, v1), color, alpha);
        point(on(u1, v0), color, alpha);
    }

    private Vec3 on(double u, double v) {
        return at.add(along.scale(u)).add(left.scale(v)).add(0.0, LIFT, 0.0);
    }

    private void point(Vec3 to, int color, float alpha) {
        consumer.addVertex(pose, (float) (to.x - eye.x), (float) (to.y - eye.y), (float) (to.z - eye.z)).setColor(Math.round(alpha * 255.0F) << 24 | color);
    }
}
