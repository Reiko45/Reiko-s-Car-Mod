package com.reiko.cars.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.crash.Crack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;

/**
 * The cracks in broken glass, drawn when they're first needed and shared by every car: each pattern as it is when it's new, and as it runs
 * on, always out along the same lines. The middle of the picture's where it was hit, and it reaches the whole of a pane away each way.
 */
final class CrackArt {
    private static final int SIZE = 512;
    private static final CarGlass[] CRACKS = new CarGlass[Crack.PATTERNS * Crack.STAGES];
    private static CarGlass head;

    private CrackArt() {
    }

    static CarGlass of(int pattern, int stage) {
        int index = pattern * Crack.STAGES + stage;
        if (CRACKS[index] == null) {
            CRACKS[index] = glass("pattern_" + pattern + "_" + stage, cracks(pattern, stage));
        }
        return CRACKS[index];
    }

    /** What somebody's head leaves, over the crack that it made. */
    static CarGlass head() {
        if (head == null) {
            head = glass("head", star());
        }
        return head;
    }

    private static CarGlass glass(String name, NativeImage image) {
        ResourceLocation id = ReikoCars.id("dynamic/cracks/" + name);
        Minecraft.getInstance().getTextureManager().register(id, new Fine(image));
        return new CarGlass(id, id);
    }

    /** A picture of thin lines that stay lines from further away, instead of breaking up into dots. */
    private static final class Fine extends DynamicTexture {
        Fine(NativeImage image) {
            super(image);
            bind();
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 3);
            GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
        }

        @Override
        public void setFilter(boolean blur, boolean mipmap) {
            RenderSystem.assertOnRenderThreadOrInit();
            bind();
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        }
    }

    private static NativeImage blank() {
        NativeImage image = new NativeImage(SIZE, SIZE, true);
        image.fillRect(0, 0, SIZE, SIZE, 0);
        return image;
    }

    /** How far each stage's long cracks have got, of the way they're going in the end; how many of them have started; and how far out its rings go. */
    private static final float[] RUN = {0.10F, 0.42F, 0.78F, 1.0F};
    private static final float[] STARTED = {0.55F, 0.4F, 0.72F, 1.0F};
    private static final float[] RINGS = {0.045F, 0.075F, 0.15F, 0.42F};

    private static NativeImage cracks(int pattern, int stage) {
        NativeImage image = blank();
        java.util.Random random = new java.util.Random(4711L + pattern * 977L);
        float middle = SIZE / 2.0F;
        int rays = 17 + random.nextInt(6);
        float[] angles = new float[rays];
        for (int r = 0; r < rays; r++) {
            angles[r] = (r + random.nextFloat() * 0.7F) * Mth.TWO_PI / rays;
        }
        // The long ones: each wanders off its own way, now and then with a branch, and the earlier it started the further it is by now.
        for (int r = 0; r < rays; r++) {
            java.util.Random own = new java.util.Random(pattern * 7919L + r * 104729L);
            float turn = own.nextFloat();
            float whole = SIZE * (0.3F + own.nextFloat() * 0.42F);
            float length = turn < STARTED[stage] ? whole * RUN[stage] * (1.1F - 0.35F * turn) : SIZE * RINGS[stage] * (0.6F + 0.7F * turn);
            run(image, own, middle, middle, angles[r], length, whole, 0.085F, 1.0F);
        }
        // The rings, from one of those to the next.
        float out = SIZE * RINGS[stage];
        for (float radius = SIZE * 0.014F; radius < out; radius *= 1.34F) {
            for (int r = 0; r < rays; r++) {
                java.util.Random own = new java.util.Random(pattern * 31L + r * 131L + (long) (radius * 17.0F));
                if (own.nextFloat() < 0.24F + 0.5F * radius / out) {
                    continue;
                }
                float a0 = angles[r];
                float a1 = r + 1 < rays ? angles[r + 1] : angles[0] + Mth.TWO_PI;
                float from = radius * (0.9F + own.nextFloat() * 0.26F);
                float to = radius * (0.9F + own.nextFloat() * 0.26F);
                int steps = (int) (radius * (a1 - a0)) + 2;
                for (int i = 0; i <= steps; i++) {
                    float t = i / (float) steps;
                    float angle = a0 + (a1 - a0) * t;
                    float at = Mth.lerp(t, from, to) - Mth.sin(t * Mth.PI) * radius * 0.05F;
                    line(image, middle + Mth.cos(angle) * at, middle + Mth.sin(angle) * at, 205 - (int) (90 * radius / out));
                }
            }
        }
        // Where it was hit: ground to powder.
        haze(image, middle, middle, SIZE * (0.011F + 0.003F * stage), 235, pattern);
        haze(image, middle, middle, SIZE * RINGS[stage] * 0.55F, 34 + 12 * stage, pattern + 7);
        return edged(image);
    }

    private static void run(NativeImage image, java.util.Random random, float x, float y, float angle, float length, float whole, float wander, float strong) {
        float bend = (random.nextFloat() - 0.5F) * 0.006F;
        for (float gone = 0.0F; gone < length; gone += 0.7F) {
            if (random.nextFloat() < 0.045F) {
                angle += (random.nextFloat() - 0.5F) * wander * 6.0F; // a kink
            }
            angle += bend;
            x += Mth.cos(angle) * 0.7F;
            y += Mth.sin(angle) * 0.7F;
            line(image, x, y, (int) (strong * (gone < SIZE * 0.02F ? 240 : 225 - gone / whole * 80)));
            if (strong > 0.8F && random.nextFloat() < 0.0035F) {
                run(image, new java.util.Random(random.nextLong()), x, y, angle + (random.nextBoolean() ? 0.55F : -0.55F), (length - gone) * 0.45F, whole * 0.5F, wander, 0.7F);
            }
        }
    }

    /** A dot of a crack: bright where it catches the light, and dark just beside that. */
    private static void line(NativeImage image, float x, float y, int alpha) {
        dot(image, x + 1.0F, y + 1.0F, alpha * 2 / 5, 0x283038);
        dot(image, x, y, alpha, 0xF4F8FA);
    }

    private static void dot(NativeImage image, float x, float y, int alpha, int rgb) {
        int ix = Mth.floor(x);
        int iy = Mth.floor(y);
        if (ix < 0 || iy < 0 || ix >= SIZE || iy >= SIZE || image.getPixelRGBA(ix, iy) >>> 24 >= alpha) {
            return;
        }
        image.setPixelRGBA(ix, iy, alpha << 24 | (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16 & 0xFF);
    }

    private static void haze(NativeImage image, float x, float y, float radius, int alpha, int seed) {
        java.util.Random random = new java.util.Random(seed * 53L);
        for (int iy = Mth.floor(y - radius); iy <= y + radius; iy++) {
            for (int ix = Mth.floor(x - radius); ix <= x + radius; ix++) {
                float away = Mth.sqrt(Mth.square(ix - x) + Mth.square(iy - y)) / radius;
                if (away < 1.0F) {
                    dot(image, ix, iy, (int) (alpha * (1.0F - away * away) * (0.45F + 0.55F * random.nextFloat())), 0xEEF2F4);
                }
            }
        }
    }

    /** A head's: a bulge as big as one, crazed all over, with rings close round it. */
    private static NativeImage star() {
        NativeImage image = blank();
        java.util.Random random = new java.util.Random(88L);
        float middle = SIZE / 2.0F;
        float size = SIZE * 0.085F;
        for (float radius = size * 0.12F; radius < size * 1.5F; radius += size * (0.1F + random.nextFloat() * 0.06F)) {
            float phase = random.nextFloat() * Mth.TWO_PI;
            for (float angle = 0.0F; angle < Mth.TWO_PI; angle += 0.8F / radius) {
                float at = radius * (1.0F + 0.05F * Mth.sin(angle * 5.0F + phase) + 0.03F * Mth.sin(angle * 11.0F - phase));
                if (Mth.sin(angle * 3.0F + phase * 7.0F) > (radius > size ? 0.2F : -0.7F)) {
                    line(image, middle + Mth.cos(angle) * at, middle + Mth.sin(angle) * at * 0.92F, radius > size ? 150 : 215);
                }
            }
        }
        for (int r = 0; r < 34; r++) {
            float angle = (r + random.nextFloat()) * Mth.TWO_PI / 34;
            run(image, random, middle, middle, angle, size * (0.9F + random.nextFloat() * 0.9F), size * 2.0F, 0.1F, 0.8F);
        }
        haze(image, middle, middle, size * 1.05F, 120, 5);
        return edged(image);
    }

    /** With nothing on its edges, as the picture goes round again past them. */
    private static NativeImage edged(NativeImage image) {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < 2; j++) {
                image.setPixelRGBA(i, j, 0);
                image.setPixelRGBA(i, SIZE - 1 - j, 0);
                image.setPixelRGBA(j, i, 0);
                image.setPixelRGBA(SIZE - 1 - j, i, 0);
            }
        }
        return image;
    }
}
