package com.reiko.cars.client.wrap;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.client.model.CarModel;
import com.reiko.cars.client.paint.PaintShine;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.wrap.Sketch;
import com.reiko.cars.wrap.Wrap;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/** Draws the wraps on cars: over their paint, under everything else on them, with a shine of their own. */
public final class WrapLook {
    /** How long it takes for one to be rolled out over a car, from its nose to its tail, in ticks. */
    private static final float ROLLED_OUT = 34.0F;

    /** A wrap that's being drawn, shown on {@code car} instead of its own. */
    static final class Trial {
        final CarEntity car;
        final Sketch sketch;
        /** Where the car was drawn last, from its model's blocks to the screen. */
        final Matrix4f pose = new Matrix4f();
        /** Where the wrap goes on it: null until it's been drawn. */
        @Nullable
        WrapMap map;

        Trial(CarEntity car, Sketch sketch) {
            this.car = car;
            this.sketch = sketch;
        }
    }

    @Nullable
    private static Trial trial;

    private WrapLook() {
    }

    /** Has {@code trial}'s car wear its sketch while {@code draw} draws it. */
    static void trying(Trial trial, Runnable draw) {
        WrapLook.trial = trial;
        try {
            draw.run();
        } finally {
            WrapLook.trial = null;
        }
    }

    /** What {@code car} has on, as this player sees it. */
    @Nullable
    private static WrapSkin on(CarEntity car, WrapSkins wraps) {
        if (trial != null && trial.car == car) {
            return wraps.of(trial.sketch);
        }
        return CarsClientConfig.drawnWraps() ? wraps.of(car.wrap()) : null;
    }

    /**
     * Draws the wrap {@code car} has on, if it has one, where its paint's just been drawn. Gives what everything else that lies on the paint
     * is to be drawn into: {@code buffers}, or on a wrapped car, those a hair higher.
     */
    public static MultiBufferSource draw(CarEntity car, CarModel model, float partialTick, PoseStack pose, MultiBufferSource buffers, boolean shines, int light, int overlay,
            UnaryOperator<VertexConsumer> bend) {
        if (trial != null && trial.car == car) {
            trial.pose.set(pose.last().pose());
            trial.map = model.wraps == null ? null : model.wraps.map();
        }
        WrapSkin skin = model.wraps == null ? null : on(car, model.wraps);
        if (skin == null) {
            return buffers;
        }
        float upTo = Float.MAX_VALUE;
        float rolled = car.tickCount + partialTick - car.wrappedAt();
        if (trial == null && rolled < ROLLED_OUT) {
            WrapMap.Bounds bounds = skin.map.bounds();
            upTo = Mth.lerp(rolled / ROLLED_OUT, bounds.nose() - 1.0F, bounds.tail() + 2.0F) / 16.0F;
        }
        draw(skin, model, pose, buffers, shines, upTo, light, overlay, bend);
        return Over.of(buffers);
    }

    /** The same for a picture of a car with {@code wrap} on it. */
    public static MultiBufferSource draw(@Nullable Wrap wrap, CarModel model, PoseStack pose, MultiBufferSource buffers, boolean shines, int light, int overlay) {
        WrapSkin skin = model.wraps == null || wrap == null || !CarsClientConfig.drawnWraps() ? null : model.wraps.of(wrap);
        if (skin == null) {
            return buffers;
        }
        draw(skin, model, pose, buffers, shines, Float.MAX_VALUE, light, overlay, UnaryOperator.identity());
        return Over.of(buffers);
    }

    private static void draw(WrapSkin skin, CarModel model, PoseStack pose, MultiBufferSource buffers, boolean shines, float upTo, int light, int overlay,
            UnaryOperator<VertexConsumer> bend) {
        PaintShine shine = model.shine;
        shine.sheet(skin.map.width, skin.map.height);
        // Its own colors are on it already: what's drawn over them is what the finish does to white.
        int paint = Paint.of(0xFFFFFF, skin.finish(), null);
        shine.use(paint);
        model.renderWrap(skin, pose, bend.apply(skin.into(shine.paint(buffers.getBuffer(Over.of(RenderType.entityCutoutNoCull(skin.texture)))))), upTo, light, overlay);
        for (PaintShine.Coat coat : PaintShine.Coat.ALL) {
            if (shines && skin.finish() != PaintFinish.MATTE && PaintShine.wears(paint, coat)) {
                model.renderWrap(skin, pose, bend.apply(skin.into(shine.coat(coat, buffers.getBuffer(Over.of(coat.type))))), upTo, light, overlay);
            }
        }
    }

    // ---- ready-made cars ----

    /** The ones there are, by their texture. */
    private static final Map<ResourceLocation, WrapSkins> READY_MADE = new HashMap<>();

    /** The wraps for a ready-made car, whose {@code model} is drawn with {@code texture}. */
    public static WrapSkins readyMade(CarModel model, ResourceLocation texture) {
        WrapSkins skins = onPicture(model, texture);
        WrapSkins before = READY_MADE.put(texture, skins);
        if (before != null) {
            before.close(); // (the renderers are all made again for new resource packs)
        }
        return skins;
    }

    private static WrapSkins onPicture(CarModel model, ResourceLocation texture) {
        return new WrapSkins(() -> {
            try (NativeImage picture = NativeImage.read(Minecraft.getInstance().getResourceManager().open(texture))) {
                float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
                model.eachPaintedFace((group, corners) -> {
                    float[] at = places(corners);
                    for (int i = 0; i < 12; i++) {
                        box[i % 3] = Math.min(box[i % 3], at[i]);
                        box[i % 3 + 3] = Math.max(box[i % 3 + 3], at[i]);
                    }
                });
                WrapMap.Bounds bounds = new WrapMap.Bounds(Math.max(-box[0], box[3]), box[1], box[4], box[2], box[5]);
                WrapMap.Builder builder = new WrapMap.Builder(picture, bounds);
                model.eachPaintedFace((group, corners) -> {
                    float[] uv = new float[8];
                    for (int c = 0; c < 4; c++) {
                        uv[c * 2] = corners[c * 8 + 3] * picture.getWidth();
                        uv[c * 2 + 1] = corners[c * 8 + 4] * picture.getHeight();
                    }
                    builder.add(group, places(corners), uv, -corners[5], -corners[6], corners[7], corners);
                });
                return builder.build();
            } catch (IOException e) {
                ReikoCars.LOGGER.warn("Couldn't read {} to put a wrap on it", texture, e);
                return null;
            }
        });
    }

    /** From the model's blocks, y down, to its pixels, y up from the ground. */
    private static float[] places(float[] corners) {
        float[] out = new float[12];
        for (int c = 0; c < 4; c++) {
            out[c * 3] = -corners[c * 8] * 16.0F;
            out[c * 3 + 1] = 24.0F - corners[c * 8 + 1] * 16.0F;
            out[c * 3 + 2] = corners[c * 8 + 2] * 16.0F;
        }
        return out;
    }
}
