package com.reiko.cars.client.stripe;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.model.CarModel;
import com.reiko.cars.stripe.Stripes;
import java.util.function.UnaryOperator;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/** Draws the lines painted on cars by hand: over their paint and any wrap, and under the shine, the dirt and everything else that lies on those. */
public final class StripeLook {
    /** From further than this nobody could see one, in blocks. */
    private static final double FURTHEST = 56.0;

    /** Nearer the eye than what they're on, but not there for anything drawn after them: a clear coat or a layer of dust goes on them as on the paint. */
    private static final RenderType PAINTED = RenderType.create("reikocars_stripes", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false,
            RenderType.CompositeState.builder().setShaderState(RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER)
                    .setTextureState(new RenderStateShard.TextureStateShard(ReikoCars.id("textures/misc/white.png"), false, false))
                    .setTransparencyState(RenderStateShard.NO_TRANSPARENCY).setCullState(RenderStateShard.NO_CULL).setLightmapState(RenderStateShard.LIGHTMAP)
                    .setOverlayState(RenderStateShard.OVERLAY).setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setLayeringState(new RenderStateShard.LayeringStateShard("reikocars_on_top", () -> {
                        RenderSystem.polygonOffset(-1.0F, -10.0F);
                        RenderSystem.enablePolygonOffset();
                    }, () -> {
                        RenderSystem.polygonOffset(0.0F, 0.0F);
                        RenderSystem.disablePolygonOffset();
                    })).createCompositeState(false));

    private StripeLook() {
    }

    /** The lines on {@code car}, and what's just being painted on it, over the paint that's just been drawn. */
    public static void draw(CarEntity car, CarModel model, double away, PoseStack pose, MultiBufferSource buffers, int light, int overlay, UnaryOperator<VertexConsumer> bend) {
        if (model.wraps == null) {
            return;
        }
        StripeHands.Pull pull = StripeHands.on(car);
        if (pull != null) {
            StripeMap map = model.wraps.stripes().map();
            if (map != null) {
                pull.seen(map, model, pose);
                StripeMesh fresh = pull.mesh(map);
                draw(model.wraps.stripes().of(car.stripes()), model, pose, buffers, light, overlay, bend);
                draw(fresh, model, pose, buffers, light, overlay, bend);
                return;
            }
        }
        if (away < FURTHEST * FURTHEST && !car.stripes().isNone()) {
            draw(model.wraps.stripes().of(car.stripes()), model, pose, buffers, light, overlay, bend);
        }
    }

    /** The same for a picture of a car with {@code stripes} on it. */
    public static void draw(@Nullable Stripes stripes, CarModel model, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (model.wraps != null && stripes != null && !stripes.isNone()) {
            draw(model.wraps.stripes().of(stripes), model, pose, buffers, light, overlay, UnaryOperator.identity());
        }
    }

    private static void draw(@Nullable StripeMesh mesh, CarModel model, PoseStack pose, MultiBufferSource buffers, int light, int overlay, UnaryOperator<VertexConsumer> bend) {
        if (mesh == null || mesh.faces() == 0) {
            return;
        }
        VertexConsumer target = bend.apply(new Plain(model.shine.paint(buffers.getBuffer(PAINTED))));
        model.onGroups(mesh.groups(), pose, group -> mesh.draw(group, pose.last(), model.shine, target, light, overlay));
    }

    /** Whatever part of the paint's picture it's over, it's drawn with plain white. */
    private record Plain(VertexConsumer target) implements VertexConsumer {
        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
            target.addVertex(x, y, z, color, 0.5F, 0.5F, overlay, light, nx, ny, nz);
        }

        // (Only whole vertices come this way.)
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }

    /** A copy of where {@code pose} is. */
    static Matrix4f copy(PoseStack pose) {
        return new Matrix4f(pose.last().pose());
    }
}
