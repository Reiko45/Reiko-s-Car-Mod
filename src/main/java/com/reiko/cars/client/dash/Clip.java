package com.reiko.cars.client.dash;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.reiko.cars.ReikoCars;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.PointerBuffer;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/** Something a dashcam's saved, being played back. */
final class Clip implements AutoCloseable {
    private static final ResourceLocation PICTURE = ReikoCars.id("dynamic/dashcam_clip");
    private static final long LARGEST = 48L << 20;

    final Path file;
    private final byte[][] frames;
    /** When each one's done with, in milliseconds from the start. */
    private final int[] till;
    private final int wide;
    private final int high;
    private DynamicTexture texture;
    private int shown = -1;
    private long started = Util.getMillis();
    private long stopped = -1L;

    private Clip(Path file, byte[][] frames, int[] till, int wide, int high) {
        this.file = file;
        this.frames = frames;
        this.till = till;
        this.wide = wide;
        this.high = high;
    }

    /** Reads it; null if that can't be done. Takes a moment: not for the game's own thread. */
    @Nullable
    static Clip read(Path file) {
        ByteBuffer raw = null;
        try {
            if (Files.size(file) > LARGEST) {
                return null;
            }
            byte[] bytes = Files.readAllBytes(file);
            raw = MemoryUtil.memAlloc(bytes.length).put(bytes).flip();
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer delays = stack.mallocPointer(1);
                IntBuffer x = stack.mallocInt(1);
                IntBuffer y = stack.mallocInt(1);
                IntBuffer z = stack.mallocInt(1);
                IntBuffer channels = stack.mallocInt(1);
                ByteBuffer pixels = STBImage.stbi_load_gif_from_memory(raw, delays, x, y, z, channels, 4);
                if (pixels == null) {
                    return null;
                }
                int w = x.get(0);
                int h = y.get(0);
                int count = z.get(0);
                IntBuffer stays = MemoryUtil.memIntBufferSafe(delays.get(0), count);
                byte[][] frames = new byte[count][];
                int[] till = new int[count];
                int at = 0;
                for (int i = 0; i < count; i++) {
                    byte[] frame = new byte[w * h];
                    for (int p = 0; p < frame.length; p++) {
                        int from = (i * w * h + p) * 4;
                        // (Back to a number each: it's a quarter of the size, and they're all ones it can be.)
                        frame[p] = nearest(pixels.get(from) & 255, pixels.get(from + 1) & 255, pixels.get(from + 2) & 255);
                    }
                    frames[i] = frame;
                    at += stays == null ? 200 : Math.max(20, stays.get(i));
                    till[i] = at;
                }
                STBImage.stbi_image_free(pixels);
                if (stays != null) {
                    STBImage.nstbi_image_free(delays.get(0));
                }
                return count == 0 ? null : new Clip(file, frames, till, w, h);
            }
        } catch (IOException | RuntimeException e) {
            ReikoCars.LOGGER.warn("Couldn't read {}", file, e);
            return null;
        } finally {
            if (raw != null) {
                MemoryUtil.memFree(raw);
            }
        }
    }

    private static byte nearest(int r, int g, int b) {
        return (byte) ((r * 5 + 127) / 255 * 42 + (g * 6 + 127) / 255 * 6 + (b * 5 + 127) / 255);
    }

    float length() {
        return till[till.length - 1] / 1000.0F;
    }

    /** How far into it it is, in seconds. */
    float at() {
        long at = stopped >= 0L ? stopped : Util.getMillis() - started;
        return at % till[till.length - 1] / 1000.0F;
    }

    boolean isStopped() {
        return stopped >= 0L;
    }

    void playOrStop() {
        if (stopped >= 0L) {
            started = Util.getMillis() - stopped;
            stopped = -1L;
        } else {
            stopped = Math.round(at() * 1000.0F);
        }
    }

    void to(float share) {
        long at = (long) (share * (till[till.length - 1] - 1));
        if (stopped >= 0L) {
            stopped = at;
        } else {
            started = Util.getMillis() - at;
        }
    }

    void show(Canvas canvas, float x, float y, float w, float h) {
        if (texture == null) {
            texture = new DynamicTexture(wide, high, false);
            texture.setFilter(true, false);
            Minecraft.getInstance().getTextureManager().register(PICTURE, texture);
        }
        int at = Math.round(at() * 1000.0F);
        int frame = 0;
        while (frame < till.length - 1 && till[frame] <= at) {
            frame++;
        }
        if (frame != shown) {
            shown = frame;
            NativeImage image = texture.getPixels();
            for (int p = 0; p < wide * high; p++) {
                int color = Gif.color(frames[frame][p] & 255);
                image.setPixelRGBA(p % wide, p / wide, 0xFF000000 | (color & 255) << 16 | color & 0xFF00 | color >> 16 & 255);
            }
            canvas.flush();
            texture.upload();
        }
        draw(canvas, PICTURE, x, y, w, h);
    }

    /** All of a texture, in a box of that size. */
    static void draw(Canvas canvas, ResourceLocation texture, float x, float y, float w, float h) {
        canvas.flush();
        RenderSystem.disableBlend();
        canvas.graphics.pose().pushPose();
        canvas.graphics.pose().translate(x, y, 0.0F);
        canvas.graphics.pose().scale(w / 256.0F, h / 256.0F, 1.0F);
        canvas.graphics.blit(texture, 0, 0, 0.0F, 0.0F, 256, 256, 256, 256);
        canvas.graphics.pose().popPose();
        RenderSystem.enableBlend();
    }

    @Override
    public void close() {
        if (texture != null) {
            Minecraft.getInstance().getTextureManager().release(PICTURE);
            texture = null;
        }
    }
}
