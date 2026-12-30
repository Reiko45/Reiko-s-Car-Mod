package com.reiko.cars.client.glass;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.glass.LampShapes;
import com.reiko.cars.glass.PaneDesign;
import com.reiko.cars.glass.PanePaint;
import com.reiko.cars.glass.Shears;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

/** Panes of glass by themselves: in a hand, on a bench, or held up to a car. */
public final class PaneLook {
    private static final int KEPT = 96;

    /** A picture of the glass, with what goes round it on a strip along the bottom. */
    private record Picture(ResourceLocation id, int width, int height, int all) {
    }

    private record Key(PaneDesign design, Workmanship level) {
    }

    private static final Map<Key, Picture> PICTURES = new LinkedHashMap<>(16, 0.75F, true);
    private static final Map<PaneDesign, List<float[][]>> SHAPES = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<PaneDesign, List<float[][]>> eldest) {
            return size() > KEPT;
        }
    };
    private static int made;

    private PaneLook() {
    }

    private static Picture picture(PaneDesign design, Workmanship level) {
        // (Only a rough one's any different.)
        Key key = new Key(design, level == Workmanship.ROUGH ? level : Workmanship.SOUND);
        Picture there = PICTURES.get(key);
        if (there != null) {
            return there;
        }
        int width = Math.max(PanePaint.TRIM_LONG, Math.round(design.wide * PanePaint.FINE));
        int height = Math.round(design.tall * PanePaint.FINE);
        int all = height + PanePaint.TRIM_WIDE + 1;
        NativeImage image = new NativeImage(width, all, true);
        int[] glass = PanePaint.sheet(design, width, height, design.wide, design.tall, true, key.level);
        int[] trim = PanePaint.trim(design.trim);
        for (int y = 0; y < all; y++) {
            for (int x = 0; x < width; x++) {
                image.setPixelRGBA(x, y, y < height ? glass[y * width + x] : y == height ? 0 : trim[(y - height - 1) * PanePaint.TRIM_LONG + x % PanePaint.TRIM_LONG]);
            }
        }
        ResourceLocation id = ReikoCars.id("dynamic/glass/pane" + made++ + ".png");
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
        Picture picture = new Picture(id, width, height, all);
        PICTURES.put(key, picture);
        if (PICTURES.size() > KEPT) {
            Iterator<Picture> oldest = PICTURES.values().iterator();
            Minecraft.getInstance().getTextureManager().release(oldest.next().id);
            oldest.remove();
        }
        return picture;
    }

    /** What a pane's picture is drawn with, and how far down it the glass goes. */
    static ResourceLocation texture(PaneDesign design, Workmanship level) {
        return picture(design, level).id;
    }

    static float share(PaneDesign design, Workmanship level) {
        Picture picture = picture(design, level);
        return (float) picture.height / picture.all;
    }

    /** The flat pieces a pane goes into, each of up to however many corners, 0 to 1 across and down. */
    private static List<float[][]> pieces(PaneDesign design) {
        return SHAPES.computeIfAbsent(design, key -> {
            Shears shears = new Shears(key.outline.line());
            List<float[][]> out = new ArrayList<>();
            int n = 4;
            for (int i = 0; i < n * n; i++) {
                float x = (float) (i % n) / n;
                float y = (float) (i / n) / n;
                float w = 1.0F / n;
                List<List<float[]>> pieces = new ArrayList<>();
                shears.cut(List.of(new float[] {x, y}, new float[] {x + w, y}, new float[] {x + w, y + w}, new float[] {x, y + w}), pieces, null);
                pieces.forEach(piece -> out.add(piece.toArray(float[][]::new)));
            }
            return out;
        });
    }

    /** Draws one standing up and facing +z, its middle at zero, in a car's pixels. */
    public static void draw(PaneDesign design, Workmanship level, PoseStack pose, MultiBufferSource buffers, int light, int overlay, int paint) {
        Picture picture = picture(design, level);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(picture.id));
        PoseStack.Pose last = pose.last();
        float high = design.bulge * 0.27F * Math.min(3.0F, Math.min(design.wide, design.tall) * 0.45F);
        // Its edge first, so that it's seen through the glass.
        float[][] line = design.outline.line();
        float[][] on = new float[line.length][];
        for (int i = 0; i < line.length; i++) {
            on[i] = new float[] {(line[i][0] - 0.5F) * design.wide, (0.5F - line[i][1]) * design.tall};
        }
        float wide = design.trim == PaneDesign.Trim.FLUSH ? 0.16F : design.trim == PaneDesign.Trim.RIVETS ? 0.95F : 0.5F;
        float[][] turned = new float[on.length][];
        for (int i = 0; i < on.length; i++) {
            turned[i] = new float[] {on[i][0], -on[i][1]}; // (clockwise, as the line is on a sheet)
        }
        float[][] outer = LampShapes.grown(turned, wide);
        float[][] inner = LampShapes.grown(turned, -0.12F);
        int color = design.trim == PaneDesign.Trim.BODY ? 0xFF000000 | paint : -1;
        float along = 0.0F;
        for (int i = 0; i < on.length; i++) {
            int j = (i + 1) % on.length;
            float ex = turned[j][0] - turned[i][0];
            float ey = turned[j][1] - turned[i][1];
            float length = (float) Math.hypot(ex, ey);
            float u0 = along % 12.0F / picture.width;
            float u1 = u0 + Math.min(12.0F, length * PanePaint.FINE) / picture.width;
            along += Math.min(12.0F, length * PanePaint.FINE);
            float v = (float) (picture.height + 1) / picture.all;
            float texel = 1.0F / picture.all;
            for (int side = 0; side < 2; side++) {
                float z = side == 0 ? 0.3F : -0.3F;
                float[][] four = {outer[i], outer[j], inner[j], inner[i]};
                for (int c = 0; c < 4; c++) {
                    vertex(last, consumer, light, overlay, color, four[c][0], -four[c][1], z, c == 0 || c == 3 ? u0 : u1, v + (c < 2 ? 3.0F : 8.0F) * texel, 0.0F, 0.0F, side == 0 ? 1.0F : -1.0F);
                }
            }
            float nx = length < 1.0E-4F ? 0.0F : ey / length;
            float ny = length < 1.0E-4F ? 0.0F : ex / length;
            vertex(last, consumer, light, overlay, color, outer[i][0], -outer[i][1], -0.3F, u0, v, nx, ny, 0.0F);
            vertex(last, consumer, light, overlay, color, outer[j][0], -outer[j][1], -0.3F, u1, v, nx, ny, 0.0F);
            vertex(last, consumer, light, overlay, color, outer[j][0], -outer[j][1], 0.3F, u1, v + 3.0F * texel, nx, ny, 0.0F);
            vertex(last, consumer, light, overlay, color, outer[i][0], -outer[i][1], 0.3F, u0, v + 3.0F * texel, nx, ny, 0.0F);
        }
        float share = (float) picture.height / picture.all;
        for (float[][] piece : pieces(design)) {
            int end = piece.length - 1;
            for (int k = 1; k < end; k += 2) {
                for (int c : new int[] {0, k, k + 1, Math.min(k + 2, end)}) {
                    float u = piece[c][0];
                    float t = piece[c][1];
                    float z = high <= 0.0F ? 0.0F : high * (float) Math.sqrt(Math.max(0.0F, 1.0F - 4.0F * ((u - 0.5F) * (u - 0.5F) + (t - 0.5F) * (t - 0.5F)) * 0.9F));
                    vertex(last, consumer, light, overlay, -1, (u - 0.5F) * design.wide, (0.5F - t) * design.tall, z, u, t * share, 0.0F, 0.0F, 1.0F);
                }
            }
        }
    }

    static void vertex(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color, float x, float y, float z, float u, float v, float nx, float ny, float nz) {
        consumer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
