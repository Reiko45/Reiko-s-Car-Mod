package com.reiko.cars.client.care;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.care.Care;
import com.reiko.cars.care.Care.Product;
import com.reiko.cars.care.Skin;
import com.reiko.cars.client.CarTextures;
import com.reiko.cars.client.model.CarModel;
import com.reiko.cars.wash.Dirt;
import java.io.IOException;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What lies on paint that's being looked after: wax drying to a haze, ceramic coating with a rainbow in it, and beads of water on a car
 * that's had either and is out in the rain. The car's paint is drawn again over itself, in squares small enough to be more here than there.
 */
public final class CareLook {
    /** Each twice: for squares a hair off the paint, and for whole faces with holes in them, that only land where the paint itself did. */
    private static final RenderType[] WAX = {film("wax_haze", false), film("wax_haze", true)};
    private static final RenderType[] COATING = {film("coating_sheen", false), film("coating_sheen", true)};
    private static final RenderType[] BEADS = {film("water_beads", false), film("water_beads", true)};
    /** How big a square is, at most, in blocks; and how far off the paint they are. */
    private static final float SQUARE = 0.3F;
    private static final float OFF = 0.003F;
    /** How many pixels of the car a picture covers. */
    private static final float WIDE = 24.0F;

    /** How wet each car is that's been out in the rain, 0 to 1, and when that was. */
    private static final Map<CarEntity, float[]> WET = new WeakHashMap<>();

    private final ResourceLocation texture;
    /** How many of the car's texels are see-through, above and to the left of each; null until it's wanted. */
    private int[] holes;
    private int wide;
    private int high;

    /** For a car that's drawn with {@code texture}. */
    public CareLook(ResourceLocation texture) {
        this.texture = texture;
    }

    private static RenderType film(String picture, boolean exactly) {
        return RenderType.create("reikocars_" + picture + (exactly ? "_whole" : ""), DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true,
                RenderType.CompositeState.builder().setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(ReikoCars.id("textures/misc/" + picture + ".png"), true, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY).setCullState(RenderStateShard.NO_CULL).setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY).setLayeringState(exactly ? RenderStateShard.NO_LAYERING : RenderStateShard.VIEW_OFFSET_Z_LAYERING)
                        .setDepthTestState(exactly ? RenderStateShard.EQUAL_DEPTH_TEST : RenderStateShard.LEQUAL_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false));
    }

    /** How wet {@code car} is: it gets so in a few seconds of rain, and dries in half a minute. */
    static float wet(CarEntity car, float partialTick) {
        float now = car.tickCount + partialTick;
        float[] is = WET.computeIfAbsent(car, key -> new float[] {Dirt.rainedOn(car) ? 1.0F : 0.0F, now});
        float gone = Mth.clamp(now - is[1], 0.0F, 40.0F);
        if (gone > 4.0F) {
            is[0] = Mth.clamp(is[0] + (Dirt.rainedOn(car) || car.isInWater() ? gone / 80.0F : -gone / 600.0F), 0.0F, 1.0F);
            is[1] = now;
        }
        return is[0];
    }

    /** Whether any of the texture between those corners (0 to 1 across and down it) is see-through. */
    private boolean hasHoles(float u0, float v0, float u1, float v1) {
        if (holes == null) {
            try (NativeImage image = CarTextures.readForLayer(texture)) {
                wide = image.getWidth();
                high = image.getHeight();
                holes = new int[(wide + 1) * (high + 1)];
                for (int y = 0; y < high; y++) {
                    int row = 0;
                    for (int x = 0; x < wide; x++) {
                        row += image.getPixelRGBA(x, y) >>> 24 < 26 ? 1 : 0;
                        holes[(y + 1) * (wide + 1) + x + 1] = holes[y * (wide + 1) + x + 1] + row;
                    }
                }
            } catch (IOException | RuntimeException e) {
                ReikoCars.LOGGER.warn("Couldn't see where the holes in {} are", texture, e);
                wide = high = 1;
                holes = new int[4];
            }
        }
        int x0 = Mth.clamp((int) Math.floor(u0 * wide + 0.02F), 0, wide);
        int x1 = Mth.clamp((int) Math.ceil(u1 * wide - 0.02F), 0, wide);
        int y0 = Mth.clamp((int) Math.floor(v0 * high + 0.02F), 0, high);
        int y1 = Mth.clamp((int) Math.ceil(v1 * high - 0.02F), 0, high);
        return holes[y1 * (wide + 1) + x1] - holes[y0 * (wide + 1) + x1] - holes[y1 * (wide + 1) + x0] + holes[y0 * (wide + 1) + x0] > 0;
    }

    /** Draws it, with {@code paint} drawing the car's paint into what it's given. */
    public void draw(CarEntity car, CarModel model, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay, java.util.function.Consumer<VertexConsumer> paint) {
        Care care = car.care();
        Skin skin = care.isNone() ? null : Skin.of(car);
        if (skin == null) {
            return;
        }
        long now = car.level().getGameTime();
        for (Product product : Product.values()) {
            float[] film = care.drying() <= 0.0F ? null : film(care, product, now);
            if (film != null) {
                cover(skin, film, new Glow.Place(model, pose.last()), buffers, product == Product.WAX ? WAX : COATING, light, overlay, paint);
            }
        }
        float wet = care.keepsOff() <= 0.03F ? 0.0F : wet(car, partialTick);
        if (wet > 0.02F) {
            float[] beads = new float[Skin.PATCHES];
            for (int i = 0; i < beads.length; i++) {
                beads[i] = care.coatOf(i) == null ? 0.0F : wet * Math.min(1.0F, 0.35F + care.coat(i));
            }
            cover(skin, beads, new Glow.Place(model, pose.last()), buffers, BEADS, light, overlay, paint);
        }
    }

    private void cover(Skin skin, float[] values, Glow.Place place, MultiBufferSource buffers, RenderType[] with, int light, int overlay, java.util.function.Consumer<VertexConsumer> paint) {
        for (int pass = 0; pass < 2; pass++) {
            paint.accept(new Squares(skin, values, place, buffers.getBuffer(with[pass]), light, overlay, pass == 1));
        }
    }

    /** How much there is to see of {@code product} drying on each patch, or null for none of it: wax whitens as it dries, and coating catches the light when it's ready. */
    @Nullable
    private static float[] film(Care care, Product product, long now) {
        float[] out = null;
        for (int i = 0; i < Skin.PATCHES; i++) {
            if (care.film(i) > 0.0F && care.filmOf(i) == product) {
                float dry = Mth.clamp(care.age(i, now) / (float) Math.max(1, product.ready()), 0.0F, 1.0F);
                out = out == null ? new float[Skin.PATCHES] : out;
                out[i] = Mth.sqrt(care.film(i)) * (0.3F + 0.7F * dry * dry);
            }
        }
        return out;
    }

    /** Takes the car's paint four corners at a time, cuts that into squares, and draws each as much as there's of it there. */
    private final class Squares implements VertexConsumer {
        private final Skin skin;
        private final float[] values;
        private final Glow.Place place;
        private final VertexConsumer to;
        private final int light;
        private final int overlay;
        /** Faces with holes in them, whole; or the others, in squares. */
        private final boolean whole;
        private final float[] in = new float[24];
        private float u0;
        private float v0;
        private float u1;
        private float v1;
        private int count;

        Squares(Skin skin, float[] values, Glow.Place place, VertexConsumer to, int light, int overlay, boolean whole) {
            this.whole = whole;
            this.skin = skin;
            this.values = skin.filled(values);
            this.place = place;
            this.to = to;
            this.light = light;
            this.overlay = overlay;
        }

        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
            int f = count * 6;
            in[f] = x;
            in[f + 1] = y;
            in[f + 2] = z;
            in[f + 3] = nx;
            in[f + 4] = ny;
            in[f + 5] = nz;
            u0 = count == 0 ? u : Math.min(u0, u);
            u1 = count == 0 ? u : Math.max(u1, u);
            v0 = count == 0 ? v : Math.min(v0, v);
            v1 = count == 0 ? v : Math.max(v1, v);
            if (++count == 4) {
                count = 0;
                if (hasHoles(u0, v0, u1, v1) == whole) {
                    cut();
                }
            }
        }

        private float length(int a, int b) {
            return Mth.sqrt(Mth.square(in[a * 6] - in[b * 6]) + Mth.square(in[a * 6 + 1] - in[b * 6 + 1]) + Mth.square(in[a * 6 + 2] - in[b * 6 + 2]));
        }

        private float mix(int k, float s, float t) {
            return Mth.lerp(t, Mth.lerp(s, in[k], in[6 + k]), Mth.lerp(s, in[18 + k], in[12 + k]));
        }

        private void cut() {
            // Which way the picture lies: flat on whatever side of the car this is.
            place.find(in[0], in[1], in[2], in[3], in[4], in[5]);
            float nx = Math.abs(place.way.x);
            float nz = Math.abs(place.way.z);
            boolean side = nx > Math.abs(place.way.y) && nx >= nz;
            boolean end = !side && nz > Math.abs(place.way.y);
            int across = whole ? 1 : Mth.clamp((int) Math.ceil(Math.max(length(0, 1), length(3, 2)) / SQUARE), 1, 24);
            int down = whole ? 1 : Mth.clamp((int) Math.ceil(Math.max(length(0, 3), length(1, 2)) / SQUARE), 1, 24);
            float off = whole ? 0.0F : OFF;
            float[] corners = new float[(across + 1) * (down + 1) * 6];
            for (int j = 0; j <= down; j++) {
                for (int i = 0; i <= across; i++) {
                    int c = (j * (across + 1) + i) * 6;
                    float s = i / (float) across;
                    float t = j / (float) down;
                    float x = mix(0, s, t);
                    float y = mix(1, s, t);
                    float z = mix(2, s, t);
                    corners[c + 5] = place.blend(skin, values, x, y, z, mix(3, s, t), mix(4, s, t), mix(5, s, t));
                    corners[c] = x + in[3] * off;
                    corners[c + 1] = y + in[4] * off;
                    corners[c + 2] = z + in[5] * off;
                    corners[c + 3] = (side ? place.at.z : place.at.x) / WIDE;
                    corners[c + 4] = -(side || end ? place.at.y : place.at.z) / WIDE;
                }
            }
            int[] round = {0, 1, across + 2, across + 1};
            for (int j = 0; j < down; j++) {
                for (int i = 0; i < across; i++) {
                    int first = j * (across + 1) + i;
                    float most = 0.0F;
                    for (int k : round) {
                        most = Math.max(most, corners[(first + k) * 6 + 5]);
                    }
                    for (int k = 0; k < 4 && most > 0.02F; k++) {
                        int c = (first + round[k]) * 6;
                        int alpha = Mth.clamp(Math.round(corners[c + 5] * 255.0F), 0, 255);
                        to.addVertex(corners[c], corners[c + 1], corners[c + 2], alpha << 24 | 0xFFFFFF, corners[c + 3], corners[c + 4], overlay, light, in[3], in[4], in[5]);
                    }
                }
            }
        }

        // Models only send whole corners; anything else is ignored.
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int alpha) {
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
}
