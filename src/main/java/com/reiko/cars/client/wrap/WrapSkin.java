package com.reiko.cars.client.wrap;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.wrap.View;
import com.reiko.cars.wrap.Wrap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** One wrap on one shape of car: a texture of its own, and which of the car's faces have any of it on them. */
public final class WrapSkin {
    private static int made;

    final WrapMap map;
    final ResourceLocation texture;
    private final DynamicTexture picture;
    /** Whether there's anything on each face. */
    private final boolean[] shown;
    private PaintFinish finish = PaintFinish.STANDARD;
    /** What's on it now. */
    private final byte[] pixels = new byte[View.PIXELS];
    private final int[] colors = new int[Wrap.COLORS + 1];

    WrapSkin(WrapMap map) {
        this.map = map;
        this.shown = new boolean[map.faces];
        this.texture = ReikoCars.id("dynamic/wrap/" + made++ + ".png");
        this.picture = new DynamicTexture(new NativeImage(map.width, map.height, true));
        Minecraft.getInstance().getTextureManager().register(texture, picture);
    }

    void close() {
        Minecraft.getInstance().getTextureManager().release(texture);
    }

    /** What its faces are on. */
    public Iterable<WrapMap.Group> groups() {
        return map.groups();
    }

    PaintFinish finish() {
        return finish;
    }

    /** Puts {@code pixels} on it, in {@code palette}'s colors (by their number, from 1), doing over only the faces where something's changed. */
    void show(byte[] pixels, IntUnaryOperator palette, PaintFinish finish) {
        boolean all = finish != this.finish && (finish == PaintFinish.MATTE || this.finish == PaintFinish.MATTE);
        this.finish = finish;
        boolean[] recolored = new boolean[Wrap.COLORS + 1];
        boolean any = false;
        for (int i = 1; i <= Wrap.COLORS; i++) {
            int color = palette.applyAsInt(i);
            recolored[i] = color != colors[i];
            any |= recolored[i];
            colors[i] = color;
        }
        // The smallest box on each view that has every change in it.
        int[][] changed = new int[View.ALL.length][];
        for (View view : View.ALL) {
            int[] box = {Integer.MAX_VALUE, Integer.MAX_VALUE, -1, -1};
            int start = view.start();
            if (all) {
                box = new int[] {0, 0, view.width - 1, view.height - 1};
            } else if (any || !Arrays.equals(pixels, start, start + view.width * view.height, this.pixels, start, start + view.width * view.height)) {
                for (int i = 0; i < view.width * view.height; i++) {
                    if (pixels[start + i] != this.pixels[start + i] || recolored[pixels[start + i]]) {
                        box[0] = Math.min(box[0], i % view.width);
                        box[1] = Math.min(box[1], i / view.width);
                        box[2] = Math.max(box[2], i % view.width);
                        box[3] = Math.max(box[3], i / view.width);
                    }
                }
            }
            changed[view.ordinal()] = box;
        }
        System.arraycopy(pixels, 0, this.pixels, 0, View.PIXELS);
        NativeImage image = picture.getPixels();
        List<Integer> drawn = new ArrayList<>();
        for (int face = 0; face < map.faces; face++) {
            int[] box = changed[map.view(face).ordinal()];
            int c = face * 4;
            if (box[2] >= map.covers[c] && box[0] <= map.covers[c + 2] && box[3] >= map.covers[c + 1] && box[1] <= map.covers[c + 3]) {
                draw(face, image);
                drawn.add(face);
            }
        }
        if (drawn.size() > 60) {
            picture.upload();
        } else if (!drawn.isEmpty()) {
            picture.bind();
            for (int face : drawn) {
                int[] at = map.patches;
                image.upload(0, at[face * 4], at[face * 4 + 1], at[face * 4], at[face * 4 + 1], at[face * 4 + 2], at[face * 4 + 3], false, false);
            }
        }
    }

    private void draw(int face, NativeImage image) {
        int left = map.patches[face * 4];
        int top = map.patches[face * 4 + 1];
        boolean flat = finish == PaintFinish.MATTE;
        boolean any = false;
        for (int y = top; y < top + map.patches[face * 4 + 3]; y++) {
            for (int x = left; x < left + map.patches[face * 4 + 2]; x++) {
                int at = y * map.width + x;
                int pixel = map.pixels[at];
                int number = pixel < 0 ? Wrap.CLEAR : pixels[pixel];
                if (number == Wrap.CLEAR) {
                    image.setPixelRGBA(x, y, 0);
                    continue;
                }
                any = true;
                int color = colors[number];
                int under = map.under[at];
                int b = under >> 16 & 255;
                int g = under >> 8 & 255;
                int r = under & 255;
                if (flat) { // the light on it evened out
                    b = (b * 2 + 225 * 3) / 5;
                    g = (g * 2 + 225 * 3) / 5;
                    r = (r * 2 + 225 * 3) / 5;
                }
                image.setPixelRGBA(x, y, 0xFF000000 | b * (color & 255) / 255 << 16 | g * (color >> 8 & 255) / 255 << 8 | r * (color >> 16 & 255) / 255);
            }
        }
        shown[face] = any;
    }

    /**
     * What to draw it into for it to end up in {@code target}. It's written out as the paint under it is, so that whatever's done to that on the way
     * (it's bent, on a wreck) is done to it too; and this then finds its own picture's place for it.
     */
    VertexConsumer into(VertexConsumer target) {
        this.target = target;
        return onto;
    }

    private VertexConsumer target;
    private int drawing;
    private final VertexConsumer onto = new VertexConsumer() {
        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
            float[] shifts = map.shifts;
            int f = drawing * 4;
            target.addVertex(x, y, z, color, u * shifts[f] + shifts[f + 2], v * shifts[f + 1] + shifts[f + 3], overlay, light, nx, ny, nz);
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
    };

    /** Writes out the faces of {@code group} that have any of it on them; those that start more than {@code upTo} back (in blocks) aren't there yet. */
    public void draw(WrapMap.Group group, PoseStack.Pose pose, VertexConsumer consumer, float upTo, int light, int overlay) {
        Matrix4f matrix = pose.pose();
        Matrix3f normals = pose.normal();
        Vector3f point = new Vector3f();
        Vector3f normal = new Vector3f();
        float[] at = map.vertices;
        for (int face : map.faces(group)) {
            int f = face * 32;
            if (!shown[face] || Math.min(at[f + 2], at[f + 18]) > upTo) {
                continue;
            }
            drawing = face;
            normals.transform(at[f + 5], at[f + 6], at[f + 7], normal);
            for (int corner = 0; corner < 4; corner++, f += 8) {
                matrix.transformPosition(at[f], at[f + 1], at[f + 2], point);
                consumer.addVertex(point.x, point.y, point.z, -1, at[f + 3], at[f + 4], overlay, light, normal.x, normal.y, normal.z);
            }
        }
    }
}
