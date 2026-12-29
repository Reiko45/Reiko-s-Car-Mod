package com.reiko.cars.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.climate.Glass;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * What's on a car's windows, over the glass: fog on the inside, frost, and mud (see {@link Glass}). The model's glass is drawn again with
 * a texture made from the car's own for each. The windshield's is cut up into little squares, so that the fog can clear from the
 * bottom up, as it does over a heater's vents; the frost grow in from its edges; and the wipers leave their two (or one, or three)
 * clean fans in the mud.
 */
final class GlassFilm {
    private enum Kind {
        FOG(0.94F), FROST(0.98F), MESS(0.94F);

        final float most;

        Kind(float most) {
            this.most = most;
        }
    }

    /** About how big those squares are, in blocks, and the most of them each way. */
    private static final float CELL = 0.085F;
    private static final int CELLS = 22;

    private final ResourceLocation source;
    private final CarGlass glass;
    @Nullable
    private final Wipers wipers;
    private final CarGlass[] films = new CarGlass[Kind.values().length];
    private final ResourceLocation[] textures = new ResourceLocation[Kind.values().length];
    private final boolean[] failed = new boolean[Kind.values().length];
    private final Map<CarEntity, Shown> shown = new WeakHashMap<>();
    private final Panes panes = new Panes();
    private boolean closed;

    GlassFilm(ResourceLocation source, CarGlass glass, @Nullable Wipers wipers) {
        this.source = source;
        this.glass = glass;
        this.wipers = wipers;
    }

    /** What's drawn on a car, catching up with what's really on it: the server only says that in steps. */
    private static final class Shown {
        final float[] is = new float[4];
        int tick = Integer.MIN_VALUE;

        void step(CarEntity car, float... to) {
            int ticks = car.tickCount - tick;
            boolean jump = tick == Integer.MIN_VALUE || ticks < 0 || ticks > 40;
            tick = car.tickCount;
            for (int i = 0; i < 4; i++) {
                for (int k = 0; k < (jump ? 0 : ticks); k++) {
                    is[i] += (to[i] - is[i]) * 0.2F;
                }
                if (jump || Math.abs(to[i] - is[i]) < 0.004F) {
                    is[i] = to[i];
                }
            }
        }
    }

    /** Over whatever glass {@code draw} draws, for a model whose pose is {@code modelPose}. */
    void draw(CarEntity car, Matrix4f modelPose, MultiBufferSource buffers, Consumer<VertexConsumer> draw) {
        Glass on = car.climate().glass();
        float thick = CarsClientConfig.windowFog();
        Shown is = shown.get(car);
        if (is == null) {
            if (on.fog() + on.frost() + on.mess() + on.rest() <= 0.0F) {
                return;
            }
            shown.put(car, is = new Shown());
        }
        is.step(car, on.fog(), on.frost(), on.mess(), on.rest());
        float fog = is.is[0];
        float frost = is.is[1];
        float mess = is.is[2];
        float rest = is.is[3];
        if (fog + frost + mess + rest <= 0.0F || thick <= 0.0F || closed) {
            return;
        }
        panes.start(modelPose);
        draw.accept(panes);
        Wipers.Shield shield = wipers == null ? null : wipers.shield();
        Wipers.Blade[] blades = shield == null ? new Wipers.Blade[0] : shield.blades(Wipers.Style.of(car));
        for (Kind kind : Kind.values()) {
            if (switch (kind) {
                case FOG -> fog;
                case FROST -> frost;
                case MESS -> mess + rest;
            } <= 0.0F || !load(kind)) {
                continue;
            }
            for (int q = 0; q < panes.count; q++) {
                boolean front = shield != null && panes.isOn(q, shield);
                panes.cut(q, front ? shield : null, (u, v) -> {
                    float alpha = switch (kind) {
                        case FOG -> front ? clears(fog, v / shield.height()) : fog * 1.15F;
                        case FROST -> front ? frost * 1.9F - 0.95F * inside(u / shield.width(), v / shield.height()) : frost * 1.3F;
                        case MESS -> front && Arrays.stream(blades).anyMatch(blade -> blade.reaches(u, v)) ? mess * 1.1F : rest * 1.1F;
                    };
                    return Mth.clamp(alpha, 0.0F, 1.0F) * kind.most * thick;
                }, films[kind.ordinal()], buffers);
            }
        }
    }

    /** How thick {@code fog} is so far {@code up} the windshield: with half of it gone, the bottom half's clear. */
    private static float clears(float fog, float up) {
        float edge = (1.0F - fog) * 1.3F - 0.3F;
        return Mth.clamp((up - edge) / 0.3F, 0.0F, 1.0F) * Math.min(1.0F, 0.4F + fog * 0.8F);
    }

    /** How far in from the nearest edge, 0 to 1. */
    private static float inside(float u, float v) {
        return Mth.clamp(2.0F * Math.min(Math.min(u, 1.0F - u) * 1.6F, Math.min(v, 1.0F - v)), 0.0F, 1.0F);
    }

    /** Lets its textures go: nothing's drawn with it again. */
    void close() {
        for (Kind kind : Kind.values()) {
            if (textures[kind.ordinal()] != null) {
                CarTextures.release(new ResourceLocation[] {textures[kind.ordinal()]});
                textures[kind.ordinal()] = null;
            }
        }
        closed = true;
    }

    // ---- the textures ----

    private boolean load(Kind kind) {
        int at = kind.ordinal();
        if (textures[at] != null) {
            return true;
        }
        if (failed[at]) {
            return false;
        }
        try (NativeImage image = CarTextures.readForLayer(source)) {
            int w = image.getWidth();
            int h = image.getHeight();
            NativeImage film = new NativeImage(w, h, true);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int alpha = image.getPixelRGBA(x, y) >>> 24;
                    if (alpha == 0 || alpha == 255) {
                        continue;
                    }
                    film.setPixelRGBA(x, y, switch (kind) {
                        case FOG -> fog(x, y);
                        case FROST -> frost(x, y);
                        case MESS -> mud(x, y);
                    });
                }
            }
            ResourceLocation id = ReikoCars.id("dynamic/" + kind.name().toLowerCase(java.util.Locale.ROOT) + "/" + source.getPath().replace('/', '_').replace(".png", ""));
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(film));
            textures[at] = id;
            films[at] = new CarGlass(source, id);
            return true;
        } catch (IOException | RuntimeException e) {
            ReikoCars.LOGGER.warn("Couldn't make the {} for {}", kind, source, e);
            failed[at] = true;
            return false;
        }
    }

    /** Even, with a little of the cloudiness breath leaves, and the odd drip run down through it. */
    private static int fog(int x, int y) {
        float cloud = 0.88F + 0.08F * CarGrime.smooth(x, y, 7, 5) + 0.04F * CarGrime.hash(x, y, 6);
        return rgba(214, 221, 227, cloud);
    }

    /** Ferns of ice: spokes out from the middle of each, with a glint here and there. */
    private static int frost(int x, int y) {
        int size = 11;
        float best = Float.MAX_VALUE;
        float fern = 0.0F;
        int cx = Math.floorDiv(x, size);
        int cy = Math.floorDiv(y, size);
        for (int i = cx - 1; i <= cx + 1; i++) {
            for (int k = cy - 1; k <= cy + 1; k++) {
                float dx = x - (i + 0.15F + 0.7F * CarGrime.hash(i, k, 21)) * size;
                float dy = y - (k + 0.15F + 0.7F * CarGrime.hash(i, k, 22)) * size;
                float far = dx * dx + dy * dy;
                if (far < best) {
                    best = far;
                    float r = Mth.sqrt(far);
                    double turn = Math.atan2(dy, dx) / (Math.PI * 2.0) * 7.0 + CarGrime.hash(i, k, 23);
                    float spoke = (float) Math.abs(turn - Math.floor(turn) - 0.5) * 2.0F;
                    // (The little barbs go off to each side of a spoke, every third texel out.)
                    fern = Math.max(spoke * spoke, ((int) r) % 3 == 0 ? 0.62F * spoke : 0.0F);
                }
            }
        }
        float ice = 0.72F + 0.28F * fern;
        boolean glint = CarGrime.hash(x, y, 24) > 0.985F;
        int tone = (int) (212 + 40 * fern);
        return glint ? rgba(255, 255, 255, 1.0F) : rgba(tone, Math.min(255, tone + 8), 252, ice);
    }

    /** Splashes, with a dry film between them. */
    private static int mud(int x, int y) {
        float blotch = 0.5F * CarGrime.smooth(x, y, 6, 31) + 0.32F * CarGrime.smooth(x, y, 3, 32) + 0.18F * CarGrime.hash(x, y, 33);
        float tone = 0.6F * CarGrime.smooth(x, y, 5, 34) + 0.4F * CarGrime.hash(x, y, 35);
        boolean splash = blotch > 0.47F;
        return rgba((int) (92 + 52 * tone), (int) (72 + 44 * tone), (int) (48 + 34 * tone), splash ? 0.82F + 0.18F * tone : 0.24F + 0.14F * tone);
    }

    private static int rgba(int r, int g, int b, float alpha) {
        return Math.round(alpha * 255) << 24 | b << 16 | g << 8 | r; // NativeImage is ABGR
    }

    // ---- the glass there is ----

    /** How much of it there is at a spot on the windshield, from its bottom corner. */
    private interface Much {
        float at(float u, float v);
    }

    /** Collects the glass out of what's drawn, four vertices to a face. */
    private final class Panes implements VertexConsumer {
        private float[] floats = new float[32 * 32];
        private int[] ints = new int[12 * 32];
        private final Matrix4f toModel = new Matrix4f();
        private final Vector3f scratch = new Vector3f();
        private final float[] cell = new float[32];
        private final int[] cellInts = new int[12];
        private int vertices;
        int count;

        void start(Matrix4f modelPose) {
            toModel.set(modelPose).invert();
            vertices = 0;
            count = 0;
        }

        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
            if ((count + 1) * 32 > floats.length) {
                floats = Arrays.copyOf(floats, floats.length * 2);
                ints = Arrays.copyOf(ints, ints.length * 2);
            }
            int f = count * 32 + vertices * 8;
            floats[f] = x;
            floats[f + 1] = y;
            floats[f + 2] = z;
            floats[f + 3] = u;
            floats[f + 4] = v;
            floats[f + 5] = normalX;
            floats[f + 6] = normalY;
            floats[f + 7] = normalZ;
            int n = count * 12 + vertices * 3;
            ints[n] = -1;
            ints[n + 1] = overlay;
            ints[n + 2] = light;
            if (++vertices < 4) {
                return;
            }
            vertices = 0;
            int at = count * 32;
            float u0 = Math.min(Math.min(floats[at + 3], floats[at + 11]), Math.min(floats[at + 19], floats[at + 27]));
            float u1 = Math.max(Math.max(floats[at + 3], floats[at + 11]), Math.max(floats[at + 19], floats[at + 27]));
            float v0 = Math.min(Math.min(floats[at + 4], floats[at + 12]), Math.min(floats[at + 20], floats[at + 28]));
            float v1 = Math.max(Math.max(floats[at + 4], floats[at + 12]), Math.max(floats[at + 20], floats[at + 28]));
            if (glass.isGlass(u0, v0, u1, v1)) {
                count++;
            }
        }

        /** Whether face {@code q} is some of the windshield. */
        boolean isOn(int q, Wipers.Shield shield) {
            for (int i = 0; i < 4; i++) {
                int f = q * 32 + i * 8;
                toModel.transformPosition(floats[f], floats[f + 1], floats[f + 2], scratch).sub(shield.origin());
                float u = scratch.dot(shield.across());
                float v = scratch.dot(shield.up());
                if (Math.abs(scratch.dot(shield.out())) > 0.07F || u < -0.05F || v < -0.05F || u > shield.width() + 0.05F || v > shield.height() + 0.05F) {
                    return false;
                }
            }
            return true;
        }

        /** Draws face {@code q}: in one, or cut up if it's on the windshield, with as {@code much} on it at each corner of that. */
        void cut(int q, @Nullable Wipers.Shield shield, Much much, CarGlass film, MultiBufferSource buffers) {
            int across = shield == null ? 1 : cells(q, 0, 8);
            int up = shield == null ? 1 : cells(q, 8, 16);
            float[][] corner = new float[(across + 1) * (up + 1)][];
            boolean any = false;
            for (int k = 0; k <= up; k++) {
                for (int i = 0; i <= across; i++) {
                    float[] at = between(q, i / (float) across, k / (float) up);
                    if (shield == null) {
                        at[8] = much.at(0.0F, 0.0F);
                    } else {
                        toModel.transformPosition(at[0], at[1], at[2], scratch).sub(shield.origin());
                        at[8] = much.at(scratch.dot(shield.across()), scratch.dot(shield.up()));
                    }
                    any |= at[8] > 0.0F;
                    // (Just this side of the glass, whichever side that is: the camera's at zero.)
                    at[0] *= 0.998F;
                    at[1] *= 0.998F;
                    at[2] *= 0.998F;
                    corner[k * (across + 1) + i] = at;
                }
            }
            if (!any) {
                return;
            }
            for (int k = 0; k < up; k++) {
                for (int i = 0; i < across; i++) {
                    int a = k * (across + 1) + i;
                    int[] of = {a, a + 1, a + across + 2, a + across + 1};
                    if (corner[of[0]][8] + corner[of[1]][8] + corner[of[2]][8] + corner[of[3]][8] <= 0.0F) {
                        continue;
                    }
                    for (int c = 0; c < 4; c++) {
                        System.arraycopy(corner[of[c]], 0, cell, c * 8, 8);
                        cellInts[c * 3] = Math.round(corner[of[c]][8] * 255.0F) << 24 | 0xFFFFFF;
                        cellInts[c * 3 + 1] = ints[q * 12 + 1];
                        cellInts[c * 3 + 2] = ints[q * 12 + 2];
                    }
                    film.drawGlassQuad(buffers, cell, 0, cellInts, 0);
                }
            }
        }

        private int cells(int q, int a, int b) {
            int f = q * 32;
            float dx = floats[f + b] - floats[f + a];
            float dy = floats[f + b + 1] - floats[f + a + 1];
            float dz = floats[f + b + 2] - floats[f + a + 2];
            return Mth.clamp(Mth.ceil(Mth.sqrt(dx * dx + dy * dy + dz * dz) / CELL), 1, CELLS);
        }

        /** A vertex in the middle of face {@code q}: {@code s} of the way from its first corner to its second, and {@code t} from those to the other two. */
        private float[] between(int q, float s, float t) {
            float[] out = new float[9];
            int f = q * 32;
            for (int i = 0; i < 8; i++) {
                out[i] = Mth.lerp(t, Mth.lerp(s, floats[f + i], floats[f + 8 + i]), Mth.lerp(s, floats[f + 24 + i], floats[f + 16 + i]));
            }
            return out;
        }

        // Models only send whole vertices; anything else is ignored.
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
        public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
            return this;
        }
    }
}
