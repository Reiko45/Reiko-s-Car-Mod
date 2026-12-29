package com.reiko.cars.client.badge;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.badge.Badge;
import com.reiko.cars.badge.Ink;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * What a badge looks like, made: its picture four times finer than it's drawn, with the metal polished, the enamel let into it and its
 * edges catching the light; by itself, or on the round cap of a wheel. Each is made once, and the ones that haven't been seen for the
 * longest are thrown out.
 */
public final class BadgeArt {
    /** How many pixels of a picture there are along its side. */
    private static final int FINE = 96;
    private static final int KEPT = 160;
    /** How much of a wheel's cap a badge takes up. */
    private static final double ON_CAP = 0.84;
    private static int made;

    /** A badge's picture; {@code cap}: on a wheel's cap, or by itself. */
    private record Kind(String art, boolean cap) {
    }

    private record Made(ResourceLocation id, DynamicTexture picture) {
    }

    private static final Map<Kind, Made> PICTURES = new LinkedHashMap<>(64, 0.75F, true);

    private BadgeArt() {
    }

    /** By itself: as wide or as high as the picture, whichever's more, and in the middle of it. */
    public static ResourceLocation bare(Badge badge) {
        return of(badge, false);
    }

    /** On a round black cap with a bright rim. */
    public static ResourceLocation cap(Badge badge) {
        return of(badge, true);
    }

    private static ResourceLocation of(Badge badge, boolean cap) {
        Kind kind = new Kind(badge.art(), cap);
        Made has = PICTURES.get(kind);
        if (has == null) {
            NativeImage image = new NativeImage(FINE, FINE, true);
            draw(badge, cap, image);
            has = new Made(ReikoCars.id("dynamic/badge/" + made++ + ".png"), new DynamicTexture(image));
            Minecraft.getInstance().getTextureManager().register(has.id, has.picture);
            PICTURES.put(kind, has);
            if (PICTURES.size() > KEPT) {
                var oldest = PICTURES.entrySet().iterator();
                Made gone = oldest.next().getValue();
                oldest.remove();
                Minecraft.getInstance().getTextureManager().release(gone.id);
            }
        }
        return has.id;
    }

    private static void draw(Badge badge, boolean cap, NativeImage image) {
        int[] in = badge.bounds();
        double cx = (in[0] + in[2]) / 2.0;
        double cy = (in[1] + in[3]) / 2.0;
        double half = Math.max(in[2] - in[0], in[3] - in[1]) / 2.0;
        if (cap) {
            // As big as its furthest corner lets it be.
            double far = 1.0;
            for (int i = 0; i < Badge.PIXELS; i++) {
                if (badge.art().charAt(i) != Badge.CLEAR) {
                    double x = Math.abs(i % Badge.SIZE + 0.5 - cx) + 0.3;
                    double y = Math.abs(i / Badge.SIZE + 0.5 - cy) + 0.3;
                    far = Math.max(far, Math.sqrt(x * x + y * y));
                }
            }
            half = far / ON_CAP;
        }
        for (int py = 0; py < FINE; py++) {
            for (int px = 0; px < FINE; px++) {
                double x = (px + 0.5) / FINE * 2.0 - 1.0;
                double y = (py + 0.5) / FINE * 2.0 - 1.0;
                int color = shade(badge, cx + x * half, cy + y * half, (in[1] - cy) / half, (in[3] - cy) / half, y);
                if (cap && color == 0) {
                    color = onCap(x, y);
                }
                image.setPixelRGBA(px, py, color == 0 ? 0 : FastColor.ABGR32.fromArgb32(color));
            }
        }
    }

    /** A wheel's cap at (x, y), -1 to 1: black, with a bright rim. */
    private static int onCap(double x, double y) {
        double r = Math.sqrt(x * x + y * y);
        if (r > 1.0) {
            return 0;
        }
        if (r > 0.89) {
            return metal(0xDDE4EA, 0.5 + y * 0.5 * (r > 0.95 ? 1.0 : -1.0), 1.0);
        }
        return FastColor.ARGB32.opaque(scale(0x24272C, 1.25 - 0.45 * y - 0.25 * r));
    }

    /** The badge's color at (x, y) in its own pixels, or 0 for none. {@code top} and {@code bottom} are where it starts and ends, as {@code at} counts. */
    private static int shade(Badge badge, double x, double y, double top, double bottom, double at) {
        int ix = Mth.floor(x);
        int iy = Mth.floor(y);
        char ink = badge.at(ix, iy);
        if (ink == Badge.CLEAR) {
            return 0;
        }
        double fx = x - ix;
        double fy = y - iy;
        double down = (at - top) / Math.max(0.01, bottom - top);
        boolean metal = Ink.isMetal(ink);
        double edge = 0.26;
        double light = 1.0;
        if (fy < edge) {
            light *= rises(ink, badge.at(ix, iy - 1), true);
        }
        if (fx < edge) {
            light *= rises(ink, badge.at(ix - 1, iy), true);
        }
        if (fy > 1.0 - edge) {
            light *= rises(ink, badge.at(ix, iy + 1), false);
        }
        if (fx > 1.0 - edge) {
            light *= rises(ink, badge.at(ix + 1, iy), false);
        }
        return metal ? metal(Ink.rgb(ink), down, light) : FastColor.ARGB32.opaque(scale(Ink.rgb(ink), (1.08 - 0.2 * down) * light));
    }

    /**
     * How the light catches the edge between {@code ink} and what's {@code next} to it: metal stands up above enamel, and both above the
     * car. {@code lit}: it's the edge toward the light.
     */
    private static double rises(char ink, char next, boolean lit) {
        int here = Ink.isMetal(ink) ? 2 : 1;
        int there = next == Badge.CLEAR ? 0 : Ink.isMetal(next) ? 2 : 1;
        return here == there ? 1.0 : here > there == lit ? here > there ? 1.28 : 1.12 : here > there ? 0.66 : 0.78;
    }

    /** Polished metal in {@code rgb}: the sky in the top of it, then the horizon, then the ground. {@code down}: 0 at its top, 1 at its bottom. */
    private static int metal(int rgb, double down, double light) {
        double bright = down < 0.5 ? 1.18 - 0.55 * down : down < 0.6 ? 0.52 : 0.72 + (down - 0.6);
        return FastColor.ARGB32.opaque(scale(rgb, bright * light));
    }

    private static int scale(int rgb, double by) {
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            out |= Math.clamp(Math.round((rgb >> shift & 255) * by), 0, 255) << shift;
        }
        return out;
    }

    /**
     * Draws {@code picture}, {@code half} blocks from its middle to its edges, about the pose's zero, facing its +z with +y up. {@code thick}
     * is how far it stands off what it's on, with its sides drawn; 0 for flat.
     */
    public static void draw(PoseStack poseStack, MultiBufferSource buffers, ResourceLocation picture, float half, float thick, int light) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(picture));
        PoseStack.Pose pose = poseStack.last();
        if (thick > 0.0F) {
            face(consumer, pose, half, 0.0F, 0xFF5A5A5A, light);
            face(consumer, pose, half, thick * 0.5F, 0xFF787878, light);
        }
        face(consumer, pose, half, thick, -1, light);
    }

    private static void face(VertexConsumer consumer, PoseStack.Pose pose, float half, float z, int color, int light) {
        for (int i = 0; i < 4; i++) {
            float u = i == 0 || i == 1 ? 0.0F : 1.0F;
            float v = i == 1 || i == 2 ? 1.0F : 0.0F;
            consumer.addVertex(pose, (u * 2.0F - 1.0F) * half, (1.0F - v * 2.0F) * half, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
        }
    }
}
