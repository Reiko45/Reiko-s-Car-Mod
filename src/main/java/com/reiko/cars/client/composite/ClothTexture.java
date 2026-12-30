package com.reiko.cars.client.composite;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.composite.Bed;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.paint.Paint;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** Pictures of cloth for the screens of the Layup Table: a piece of each sort to pick from, and one laid out in a mold. */
public final class ClothTexture {
    /** How many texels across a piece is, and how many there are to a square of a {@link Bed}. */
    public static final int SIZE = 48;
    public static final int FINE = 8;
    private static final int KEPT = 48;
    /** What a mold's coated in, so that nobody takes it for a part. */
    static final int TOOLING = 0xD9652B;
    private static final Map<Composite, ResourceLocation> PIECES = new LinkedHashMap<>(32, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Composite, ResourceLocation> eldest) {
            if (size() > KEPT) {
                Minecraft.getInstance().getTextureManager().release(eldest.getValue());
                return true;
            }
            return false;
        }
    };
    private static int made;

    private ClothTexture() {
    }

    /** A square piece of {@code cloth}. */
    public static ResourceLocation piece(Composite cloth) {
        return PIECES.computeIfAbsent(cloth.look(), look -> {
            NativeImage image = new NativeImage(SIZE, SIZE, false);
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    float light = 1.12F - 0.24F * (x + y) / (SIZE * 2.0F);
                    image.setPixelRGBA(x, y, abgr(WeaveArt.dimmed(WeaveArt.color(look, (x + 0.5F) * 0.25F, (y + 0.5F) * 0.25F), light), 255));
                }
            }
            return register(image);
        });
    }

    /** How big a picture of all of {@code bed} is, with {@code margin} squares round it. */
    static int across(Bed bed, float margin) {
        return Math.round((bed.columns + margin * 2.0F) * FINE);
    }

    static int down(Bed bed, float margin) {
        return Math.round((bed.rows + margin * 2.0F) * FINE);
    }

    /** Whether there's any panel at a place on {@code bed}, in squares: straight across its holes. */
    static boolean covers(Bed bed, float x, float y) {
        int c = Mth.floor(x);
        int r = Mth.floor(y);
        return bed.has(c, r) && bed.has(c - 1, r) && bed.has(c + 1, r) && bed.has(c, r - 1) && bed.has(c, r + 1) || bed.covers(x / bed.columns, y / bed.rows);
    }

    /** {@code cloth}, laid over all of {@code bed}. */
    static ResourceLocation sheet(Bed bed, Composite cloth) {
        NativeImage image = new NativeImage(across(bed, 0.0F), down(bed, 0.0F), false);
        Composite look = cloth.look();
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                image.setPixelRGBA(x, y, abgr(WeaveArt.color(look, x * 0.25F, y * 0.25F), 255));
            }
        }
        return register(image);
    }

    /** The mold itself, {@code margin} squares past the panel all round, with a hole where that goes: for what lies in it to be seen through. */
    static ResourceLocation mold(Bed bed, float margin, int color) {
        int wide = across(bed, margin);
        int tall = down(bed, margin);
        boolean[] in = new boolean[wide * tall];
        for (int i = 0; i < in.length; i++) {
            in[i] = covers(bed, (i % wide + 0.5F) / FINE - margin, (i / wide + 0.5F) / FINE - margin);
        }
        NativeImage image = new NativeImage(wide, tall, true);
        for (int y = 0; y < tall; y++) {
            for (int x = 0; x < wide; x++) {
                if (in[y * wide + x]) {
                    continue;
                }
                // A lip round the panel, lit from the upper left; and a flange beyond that.
                boolean lit = at(in, wide, tall, x - 3, y - 3) || at(in, wide, tall, x - 2, y - 2);
                boolean shaded = at(in, wide, tall, x + 3, y + 3) || at(in, wide, tall, x + 2, y + 2);
                boolean edge = at(in, wide, tall, x - 1, y) || at(in, wide, tall, x + 1, y) || at(in, wide, tall, x, y - 1) || at(in, wide, tall, x, y + 1);
                float light = 0.93F + 0.07F * WeaveArt.noise(x * 0.07F, y * 0.07F, 21) - 0.05F * WeaveArt.hash(x, y, 22);
                light = edge ? 0.55F : lit ? 1.22F : shaded ? 0.76F : light;
                boolean rim = x < 2 || y < 2;
                boolean foot = x >= wide - 2 || y >= tall - 2;
                light *= rim ? 1.2F : foot ? 0.65F : 1.0F;
                image.setPixelRGBA(x, y, abgr(WeaveArt.dimmed(color, light), 255));
            }
        }
        return register(image);
    }

    private static boolean at(boolean[] in, int wide, int tall, int x, int y) {
        return x >= 0 && y >= 0 && x < wide && y < tall && in[y * wide + x];
    }

    /** What's come out of a mold, before anybody's cut round it: the panel, in {@code cloth} or painted {@code paint}, and ragged cloth sticking out all round. */
    static ResourceLocation raw(Bed bed, float margin, Composite cloth, boolean painted, int paint) {
        int wide = across(bed, margin);
        int tall = down(bed, margin);
        Composite look = cloth.look();
        NativeImage image = new NativeImage(wide, tall, true);
        for (int y = 0; y < tall; y++) {
            for (int x = 0; x < wide; x++) {
                float c = (x + 0.5F) / FINE - margin;
                float r = (y + 0.5F) / FINE - margin;
                boolean in = covers(bed, c, r);
                int color = WeaveArt.color(look, x * 0.25F, y * 0.25F);
                if (in) {
                    float light = 1.12F - 0.25F * (float) (x + y) / (wide + tall);
                    image.setPixelRGBA(x, y, abgr(WeaveArt.dimmed(painted ? Paint.rgb(paint) : color, light), 255));
                    continue;
                }
                float ragged = 0.65F + 0.75F * WeaveArt.noise(x * 0.11F, y * 0.11F, 31) + 0.35F * WeaveArt.hash(x / 2, y / 2, 32);
                if (near(bed, c, r, ragged)) {
                    image.setPixelRGBA(x, y, abgr(WeaveArt.dimmed(color, 0.72F), 255));
                }
            }
        }
        return register(image);
    }

    private static boolean near(Bed bed, float x, float y, float far) {
        for (int i = 0; i < 12; i++) {
            float angle = i * Mth.TWO_PI / 12.0F;
            if (covers(bed, x + Mth.cos(angle) * far, y + Mth.sin(angle) * far)) {
                return true;
            }
        }
        return false;
    }

    private static int abgr(int rgb, int alpha) {
        return alpha << 24 | (rgb & 255) << 16 | rgb & 0xFF00 | rgb >> 16 & 255;
    }

    private static ResourceLocation register(NativeImage image) {
        ResourceLocation id = ReikoCars.id("dynamic/cloth/" + made++);
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
        return id;
    }

    static void release(@Nullable ResourceLocation id) {
        if (id != null) {
            Minecraft.getInstance().getTextureManager().release(id);
        }
    }

    /** Lets them all go, for when the resource packs change. */
    public static void forgetAll() {
        Iterator<ResourceLocation> all = PIECES.values().iterator();
        while (all.hasNext()) {
            release(all.next());
            all.remove();
        }
    }
}
