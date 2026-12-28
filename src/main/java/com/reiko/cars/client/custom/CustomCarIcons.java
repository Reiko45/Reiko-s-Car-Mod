package com.reiko.cars.client.custom;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.custom.TrailerFrame;
import com.reiko.cars.custom.TrailerStats;
import com.reiko.cars.trailer.TrailerType;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

/**
 * Custom cars' and trailers' pictures for the inventory. A whole car's far too much to draw again every frame in every slot that has one, so
 * each is drawn once, the size it's shown at, and kept.
 */
public final class CustomCarIcons {
    private static final int KEPT = 200;
    /** Drawn this many times too big, and shrunk, for smooth edges. */
    private static final int FINER = 4;
    /** How many to draw in one frame, at most. */
    private static final int AT_ONCE = 3;

    /** What there's to draw: a car on {@code car}, or if that's null a trailer on {@code trailer}. */
    record Subject(@Nullable CarType car, @Nullable TrailerType trailer, Build build, int rust, int color, Livery livery) {
        static Subject of(CarType type, Build build, int rust, int color, Livery livery) {
            return new Subject(type, null, build, rust, color, livery);
        }

        static Subject of(TrailerType type, Build build, int color) {
            return new Subject(null, type, build, Rust.CLEAN, color, Livery.PLAIN);
        }

        CustomLook look() {
            return car != null ? CustomLook.of(car, build, rust) : CustomLook.of(trailer, build);
        }

        /** How long and high it is, and how far back its middle is from its own zero, in blocks. */
        float length() {
            return car != null ? car.length : trailer.length;
        }

        float height() {
            return car != null ? car.height : new TrailerStats(TrailerFrame.of(trailer), build).height;
        }

        float middle() {
            return car != null ? (FrameKind.of(car).nose + FrameKind.of(car).tail) / 32.0F : (TrailerFrame.of(trailer).nose + TrailerFrame.of(trailer).tail) / 32.0F;
        }
    }

    private record Key(Subject subject, int size) {
    }

    private static final Map<Key, ResourceLocation> ICONS = new LinkedHashMap<>(64, 0.75F, true);
    private static final Deque<Key> WANTED = new ArrayDeque<>();
    private static int made;

    private CustomCarIcons() {
    }

    /** The picture of one like this, or null if it isn't drawn yet: it will be by the next frame or so. */
    @Nullable
    static ResourceLocation of(Subject subject) {
        Key key = new Key(subject, (int) Math.max(16, 16 * Minecraft.getInstance().getWindow().getGuiScale()));
        ResourceLocation icon = ICONS.get(key);
        if (icon == null && WANTED.size() < 100 && !WANTED.contains(key)) {
            WANTED.add(key);
        }
        return icon;
    }

    static void forgetAll() {
        ICONS.values().forEach(Minecraft.getInstance().getTextureManager()::release);
        ICONS.clear();
        WANTED.clear();
    }

    /** Draws the ones asked for last frame, before this one starts. */
    public static void beforeFrame(RenderFrameEvent.Pre event) {
        for (int i = 0; i < AT_ONCE && !WANTED.isEmpty(); i++) {
            Key key = WANTED.poll();
            ResourceLocation id = ReikoCars.id("dynamic/custom_icon/" + made++ + ".png");
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(draw(key)));
            ICONS.put(key, id);
        }
        Iterator<ResourceLocation> oldest = ICONS.values().iterator();
        while (ICONS.size() > KEPT) {
            Minecraft.getInstance().getTextureManager().release(oldest.next());
            oldest.remove();
        }
    }

    private static NativeImage draw(Key key) {
        Minecraft minecraft = Minecraft.getInstance();
        int big = key.size * FINER;
        RenderTarget target = new TextureTarget(big, big, true, Minecraft.ON_OSX);
        target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        target.clear(Minecraft.ON_OSX);
        target.bindWrite(true);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0.0F, 1.0F, 1.0F, 0.0F, 1000.0F, 3000.0F), VertexSorting.ORTHOGRAPHIC_Z);
        Matrix4fStack view = RenderSystem.getModelViewStack();
        view.pushMatrix();
        view.identity();
        view.translate(0.0F, 0.0F, -2000.0F);
        RenderSystem.applyModelViewMatrix();
        FogRenderer.setupNoFog();
        Lighting.setupForEntityInInventory();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        pose.translate(0.5F, 0.5F, 0.0F);
        Subject subject = key.subject;
        pose(pose, subject.length(), subject.height(), subject.middle(), 0.97F, 38.0F);
        subject.look().draw(pose, buffers, subject.build, subject.color, subject.livery, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 12.0, false);
        buffers.endBatch();
        NativeImage image = new NativeImage(big, big, false);
        RenderSystem.bindTexture(target.getColorTextureId());
        image.downloadTexture(0, false);
        image.flipY();
        view.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
        target.destroyBuffers();
        minecraft.getMainRenderTarget().bindWrite(true);
        NativeImage small = shrink(image, key.size);
        image.close();
        return small;
    }

    /**
     * Sets {@code pose} up to draw a car on a screen (where y goes down): its middle on zero, turned {@code yaw} degrees and seen a
     * little from above, {@code size} across from end to end.
     */
    public static void pose(PoseStack pose, FrameKind frame, float size, float yaw) {
        pose(pose, frame.type.length, frame.type.height, (frame.nose + frame.tail) / 32.0F, size, yaw);
    }

    /** The same for one that long and high, with its middle that far back from its own zero, in blocks. */
    static void pose(PoseStack pose, float length, float height, float middle, float size, float yaw) {
        float scale = size / Math.max(2.4F, length * 0.94F);
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.ZP.rotation((float) Math.PI));
        pose.mulPose(Axis.XP.rotationDegrees(-22.0F));
        pose.translate(0.0F, -height * 0.5F, 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        pose.translate(0.0F, 0.0F, -middle);
    }

    private static NativeImage shrink(NativeImage big, int size) {
        NativeImage small = new NativeImage(size, size, false);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int a = 0;
                int r = 0;
                int g = 0;
                int b = 0;
                for (int i = 0; i < FINER * FINER; i++) {
                    int texel = big.getPixelRGBA(x * FINER + i % FINER, y * FINER + i / FINER);
                    int alpha = texel >>> 24;
                    a += alpha;
                    r += (texel & 255) * alpha;
                    g += (texel >> 8 & 255) * alpha;
                    b += (texel >> 16 & 255) * alpha;
                }
                small.setPixelRGBA(x, y, a == 0 ? 0 : a / (FINER * FINER) << 24 | b / a << 16 | g / a << 8 | r / a);
            }
        }
        return small;
    }
}
