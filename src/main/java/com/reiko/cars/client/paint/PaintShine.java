package com.reiko.cars.client.paint;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * What makes a {@link PaintFinish} look like more than its color. It stands between a model and what it's drawn into, and works out
 * at each corner how the paint there faces the eye: that shades the color itself (metallic goes dark at the edges, color-shift turns
 * to its other color), and says what the panel mirrors, which is drawn over it in one {@link Coat} after another.
 *
 * <p>The game's own shaders draw all of it, so it works wherever they do. What's mirrored isn't the world around but a picture of one
 * ({@code paint_reflections.png}, drawn by {@code tools/paint/assets.py}): sky, hills and ground out in the open, and strip lights
 * under a roof. Panels are flat, and a flat mirror shows next to nothing of it, so each is taken to be a little rounded, the way
 * the whole car is.
 */
public final class PaintShine {
    private static final ResourceLocation REFLECTIONS = ReikoCars.id("textures/misc/paint_reflections.png");
    private static final ResourceLocation FLAKES = ReikoCars.id("textures/misc/paint_flakes.png");
    private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    /** How the reflections' picture is laid out: bands this high, {@link #STEPS} for each sort, from the open to under a roof. */
    private static final float SHEET = 4096.0F;
    private static final float BAND = 128.0F;
    private static final int STEPS = 5;
    private static final int GLEAMS = STEPS;
    private static final int SOFT = STEPS * 2;
    /** What real plating mirrors, sharper than any paint does; and what it does when it's been dulled. */
    private static final int PLATE = STEPS * 3;
    private static final int SATIN = STEPS * 4;
    /** The flakes' picture, across and down. */
    private static final int FLAKES_SIZE = 128;
    /** How rounded a flat panel looks, from the middle of the car to its ends. */
    private static final float ROUND = 0.42F;

    /**
     * What goes over the paint, in the order it does. Each only lands where the paint itself did, holes and all, by having to be
     * exactly as far away.
     */
    public enum Coat {
        /** Matte: evens the panel out, highlights and all. */
        DULL(RenderType.create("reikocars_paint_dull", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false,
                RenderType.CompositeState.builder().setShaderState(RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(WHITE, false, false)).setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL).setLightmapState(RenderStateShard.LIGHTMAP).setOverlayState(RenderStateShard.OVERLAY)
                        .setDepthTestState(RenderStateShard.EQUAL_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false))),
        /** Chrome: brightens or darkens the panel by what it mirrors. */
        MIRROR(RenderType.create("reikocars_paint_mirror", DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, 1536, false, false,
                RenderType.CompositeState.builder().setShaderState(RenderStateShard.RENDERTYPE_CRUMBLING_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(REFLECTIONS, true, false)).setTransparencyState(RenderStateShard.CRUMBLING_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL).setDepthTestState(RenderStateShard.EQUAL_DEPTH_TEST)
                        .setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false))),
        /** The light a clear coat throws back. */
        GLEAM(added("reikocars_paint_gleam", REFLECTIONS, true)),
        /** Metal in the paint, catching the light. */
        GLITTER(added("reikocars_paint_glitter", FLAKES, false));

        public static final List<Coat> ALL = List.of(values());

        public final RenderType type;

        Coat(RenderType type) {
            this.type = type;
        }

        private static RenderType added(String name, ResourceLocation picture, boolean smooth) {
            return RenderType.create(name, DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false,
                    RenderType.CompositeState.builder().setShaderState(RenderStateShard.RENDERTYPE_EYES_SHADER)
                            .setTextureState(new RenderStateShard.TextureStateShard(picture, smooth, false)).setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY)
                            .setCullState(RenderStateShard.NO_CULL).setDepthTestState(RenderStateShard.EQUAL_DEPTH_TEST)
                            .setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false));
        }
    }

    /** Whether {@code paint} has {@code coat} over it. */
    public static boolean wears(int paint, Coat coat) {
        return switch (Paint.finish(paint)) {
            case STANDARD -> false;
            case MATTE -> coat == Coat.DULL;
            case CHROME, PLATED, SATIN -> coat == Coat.MIRROR || coat == Coat.GLEAM;
            case METALLIC, FLAKE -> coat == Coat.GLEAM || coat == Coat.GLITTER;
            case GLOSS, CANDY, PEARL, SHIFT, WOVEN, WOVEN_SATIN -> coat == Coat.GLEAM;
        };
    }

    /** Whether this player wants coats drawn at all. */
    public static boolean isOn() {
        return CarsClientConfig.paintReflections();
    }

    // Where the middle of what's drawn is, and how far it reaches from there, in its own space; and how many texels its texture has.
    private final Vector3f middle = new Vector3f();
    private final Vector3f reach = new Vector3f(1.0F);
    private float sheetWidth = 256.0F;
    private float sheetHeight = 256.0F;

    // For what's being drawn just now.
    private final Vector3f middleThere = new Vector3f();
    private final Matrix3f rounding = new Matrix3f();
    private final Matrix3f scratch = new Matrix3f();
    /** Seen flat, as on a screen, where down is up and everything's looked at from straight ahead. */
    private boolean flat;
    /** How far it is from out in the open to under a roof, in steps. */
    private int step;
    /** How brightly it's lit, 0 to 1, for what the game doesn't light by itself. */
    private float lit = 1.0F;
    private int paint;
    private PaintFinish finish = PaintFinish.STANDARD;
    /** How far it's been polished by hand, if it has: plain paint shines then too, and what shines already does so more. */
    @org.jetbrains.annotations.Nullable
    private com.reiko.cars.client.care.Glow glow;
    /** How good it is, if it's plating: 0 to 1. */
    private float quality;
    private float red;
    private float green;
    private float blue;
    private float red2;
    private float green2;
    private float blue2;
    /** How a color-shift's color goes round the wheel to its second one: where it starts, and how far. */
    private final float[] from = new float[3];
    private final float[] to = new float[3];

    // At the corner that's being worked out: what it mirrors, and how squarely it faces the eye (1) or how edge on it is (0).
    private final Vector3f normal = new Vector3f();
    private final Vector3f mirrored = new Vector3f();
    private float facing;
    /** How near it is to mirroring the brightest of the sky, 0 to 1. */
    private float glance;

    /** Says what's going to be drawn: a box about a middle, in the space it's drawn in, in blocks. */
    public PaintShine shape(float x, float y, float z, float width, float height, float length) {
        middle.set(x, y, z);
        reach.set(Math.max(0.1F, width / 2.0F), Math.max(0.1F, height / 2.0F), Math.max(0.1F, length / 2.0F));
        return this;
    }

    /** Says how big its texture is, in texels: a flake is one of those. */
    public void sheet(float width, float height) {
        sheetWidth = width;
        sheetHeight = height;
    }

    /** The same texture as {@code other} draws from. */
    public void sheet(PaintShine other) {
        sheet(other.sheetWidth, other.sheetHeight);
    }

    /** Gets ready to draw it at {@code pose}, in {@code light}. */
    public void begin(PoseStack.Pose pose, int light) {
        glow = null;
        Matrix4f projection = RenderSystem.getProjectionMatrix();
        flat = projection.m33() == 1.0F && projection.m23() == 0.0F;
        Matrix4f matrix = pose.pose();
        matrix.transformPosition(middle, middleThere);
        // From a place on it to which way, and how much, a rounded body would lean there.
        matrix.get3x3(rounding);
        float size = (float) Math.cbrt(Math.abs(rounding.determinant()));
        rounding.invert(scratch);
        rounding.scale(ROUND / (size * reach.x), ROUND / (size * reach.y), ROUND / (size * reach.z)).mul(scratch);
        int sky = LightTexture.sky(light);
        step = flat ? STEPS - 1 : STEPS - 1 - Math.round(Mth.clamp((sky - 3) / 11.0F, 0.0F, 1.0F) * (STEPS - 1));
        ClientLevel level = Minecraft.getInstance().level;
        if (flat || level == null) {
            lit = 1.0F;
        } else {
            float block = LightTexture.getBrightness(level.dimensionType(), LightTexture.block(light));
            lit = Mth.clamp(Math.max(block, LightTexture.getBrightness(level.dimensionType(), sky) * level.getSkyDarken(1.0F)) * 1.1F, 0.04F, 1.0F);
        }
    }

    /** Says how far the paint's been polished by hand, for a car (after {@link #begin}). */
    public void polished(@org.jetbrains.annotations.Nullable com.reiko.cars.client.care.Glow glow) {
        this.glow = glow;
    }

    /** Whether what's drawn next has {@code coat} over it for being polished, whatever its paint. */
    public boolean isPolished(Coat coat) {
        return glow != null && coat == Coat.GLEAM;
    }

    /** The paint on whatever's drawn next. */
    public void use(int paint) {
        if (paint == this.paint) {
            return;
        }
        this.paint = paint;
        finish = Paint.finish(paint);
        quality = Paint.quality(paint);
        red = (paint >> 16 & 255) / 255.0F;
        green = (paint >> 8 & 255) / 255.0F;
        blue = (paint & 255) / 255.0F;
        var second = Paint.second(paint);
        if (second != null) {
            int rgb = Paint.rgb(second);
            red2 = (rgb >> 16 & 255) / 255.0F;
            green2 = (rgb >> 8 & 255) / 255.0F;
            blue2 = (rgb & 255) / 255.0F;
            hue(red, green, blue, from);
            hue(red2, green2, blue2, to);
            // A gray has no place on the wheel of its own: it takes the other's. Then the short way round.
            from[0] = from[1] < 0.12F ? to[0] : from[0];
            to[0] = to[1] < 0.12F ? from[0] : to[0];
            to[0] -= Math.round(to[0] - from[0]);
        }
    }

    /** What's to be drawn into for the paint itself, on its way to {@code target}. */
    public VertexConsumer paint(VertexConsumer target) {
        return under.to(target, null);
    }

    /** What's to be drawn into for one coat over it. Whatever hasn't got that coat is left out. */
    public VertexConsumer coat(Coat coat, VertexConsumer target) {
        return over.to(target, coat);
    }

    // ---- how a corner looks ----

    /** Works out how the corner at (x, y, z), of a face that looks along (nx, ny, nz), lies to the eye. */
    private void look(float x, float y, float z, float nx, float ny, float nz) {
        float vx = 0.0F;
        float vy = 0.0F;
        float vz = 1.0F;
        if (!flat) { // (the eye's at zero)
            float away = Mth.invSqrt(x * x + y * y + z * z + 1.0E-6F);
            vx = -x * away;
            vy = -y * away;
            vz = -z * away;
        }
        rounding.transform(x - middleThere.x, y - middleThere.y, z - middleThere.z, normal);
        if (nx * vx + ny * vy + nz * vz < 0.0F && normal.x * nx + normal.y * ny + normal.z * nz < 0.0F) {
            normal.negate(); // the inside of it
        }
        normal.add(nx, ny, nz).normalize();
        float dot = normal.x * vx + normal.y * vy + normal.z * vz;
        facing = Math.min(1.0F, Math.abs(dot));
        mirrored.set(2.0F * dot * normal.x - vx, 2.0F * dot * normal.y - vy, 2.0F * dot * normal.z - vz);
        if (flat) {
            mirrored.y = -mirrored.y;
        }
        glance = Mth.clamp(mirrored.x * 0.28F + mirrored.y * 0.9F + mirrored.z * 0.33F, 0.0F, 1.0F);
    }

    /** The paint's own color at that corner, as ARGB. */
    private int shade() {
        float edge = 1.0F - facing;
        float shine = glance * glance;
        shine *= shine;
        return switch (finish) {
            case STANDARD -> Paint.rgb(paint) | 0xFF000000;
            case GLOSS -> vivid(red, green, blue, 1.18F, 0.94F, 0.0F);
            case MATTE -> vivid(red, green, blue, 0.88F, 0.94F, 0.05F * edge);
            case METALLIC -> vivid(red, green, blue, 1.05F, 0.46F + 0.52F * facing + 0.42F * shine, 0.1F * shine);
            case FLAKE -> vivid(red, green, blue, 1.12F, 0.55F + 0.36F * facing + 0.2F * shine, 0.0F);
            case CANDY -> vivid(red, green, blue, 1.4F, 0.2F + 0.95F * facing * facing + 0.3F * shine, 0.0F);
            case PEARL -> {
                float share = 0.72F * smooth((edge - 0.16F) / 0.66F);
                yield vivid(Mth.lerp(share, red, red2), Mth.lerp(share, green, green2), Mth.lerp(share, blue, blue2), 1.05F, 0.86F + 0.2F * facing, 0.12F * shine);
            }
            case CHROME -> {
                float most = Math.max(red, Math.max(green, blue));
                float least = Math.min(red, Math.min(green, blue));
                float color = most <= 0.0F ? 0.0F : (most - least) / most;
                float gray = 0.4F + 0.6F * (0.3F * red + 0.59F * green + 0.11F * blue);
                float up = (0.6F + 0.4F * most) / Math.max(0.05F, most);
                yield pack(Mth.lerp(color, gray, red * up), Mth.lerp(color, gray, green * up), Mth.lerp(color, gray, blue * up));
            }
            case PLATED, SATIN -> metal(paint, quality) | 0xFF000000;
            case WOVEN, WOVEN_SATIN -> {
                // The threads that go along: dark from the side, where the ones across them are light, and the other way about from straight on.
                float most = Math.max(red, Math.max(green, blue));
                float much = 0.75F - 0.42F * most * most;
                yield vivid(red, green, blue, 1.0F, 1.0F + much * (1.7F * facing * facing - 0.85F) + 0.2F * shine, 0.0F);
            }
            case SHIFT -> {
                float share = smooth((edge - 0.04F) / 0.58F);
                float bright = 0.62F + 0.45F * facing + 0.25F * shine;
                int rgb = Mth.hsvToRgb(Mth.positiveModulo(Mth.lerp(share, from[0], to[0]), 1.0F), Mth.clamp(Mth.lerp(share, from[1], to[1]) * 1.05F, 0.0F, 1.0F),
                        Mth.clamp(Mth.lerp(share, from[2], to[2]), 0.0F, 1.0F));
                yield pack((rgb >> 16 & 255) / 255.0F * bright, (rgb >> 8 & 255) / 255.0F * bright, (rgb & 255) / 255.0F * bright);
            }
        };
    }

    /** What {@code coat} is tinted at that corner, as ARGB. */
    private int coatShade(Coat coat) {
        float edge = 1.0F - facing;
        float rim = edge * edge * edge;
        return switch (coat) {
            case DULL -> shade() & 0xFFFFFF | 0xA0000000;
            case MIRROR -> -1;
            case GLEAM -> switch (finish) {
                case CHROME -> gray(0.16F);
                case PLATED -> gray((0.1F + 0.3F * (1.0F - green) + 0.4F * rim) * (0.35F + 0.65F * quality)); // (dark chrome's as bright as any where it shines)
                case SATIN -> gray((0.12F + 0.2F * (1.0F - green)) * (0.35F + 0.65F * quality));
                case WOVEN -> gray((0.24F + 0.72F * rim) * (0.45F + 0.55F * quality));
                case WOVEN_SATIN -> gray(0.09F + 0.22F * rim);
                case METALLIC -> tinted(0.55F, 0.3F + 0.35F * rim);
                case FLAKE -> tinted(0.25F, 0.2F + 0.6F * rim);
                case CANDY -> tinted(0.35F, 0.34F + 0.6F * rim);
                case PEARL -> pack((0.4F + 0.6F * red2) * (0.4F + 0.35F * edge) * lit, (0.4F + 0.6F * green2) * (0.4F + 0.35F * edge) * lit,
                        (0.4F + 0.6F * blue2) * (0.4F + 0.35F * edge) * lit);
                case SHIFT -> gray(0.24F + 0.5F * rim);
                default -> gray(0.29F + 0.7F * rim);
            };
            case GLITTER -> {
                float bright = finish == PaintFinish.FLAKE ? 0.4F + 0.9F * glance * glance : 0.12F + 0.4F * glance * glance;
                yield tinted(0.5F, bright);
            }
        };
    }

    /** Metal of this color as it's drawn, under what it mirrors: that makes near enough twice as much of it where it's bright, and next to nothing where it isn't. */
    public static int metal(int rgb, float quality) {
        float r = (rgb >> 16 & 255) / 255.0F;
        float g = (rgb >> 8 & 255) / 255.0F;
        float b = (rgb & 255) / 255.0F;
        return vivid(r, g, b, 0.8F + 0.25F * quality, 0.62F + 0.12F * quality, 0.0F) & 0xFFFFFF;
    }

    private static int brighter(int color, float by) {
        return pack((color >> 16 & 255) / 255.0F * by, (color >> 8 & 255) / 255.0F * by, (color & 255) / 255.0F * by);
    }

    private int gray(float bright) {
        return pack(bright * lit, bright * lit, bright * lit);
    }

    /** White with {@code color} of the paint's own color in it. */
    private int tinted(float color, float bright) {
        bright *= lit;
        return pack(Mth.lerp(color, 1.0F, red) * bright, Mth.lerp(color, 1.0F, green) * bright, Mth.lerp(color, 1.0F, blue) * bright);
    }

    /** A color with {@code much} times as much color in it, {@code bright} times as bright, and then so much white in it. */
    private static int vivid(float r, float g, float b, float much, float bright, float white) {
        float gray = 0.3F * r + 0.59F * g + 0.11F * b;
        r = Math.max(0.0F, gray + (r - gray) * much) * bright;
        g = Math.max(0.0F, gray + (g - gray) * much) * bright;
        b = Math.max(0.0F, gray + (b - gray) * much) * bright;
        return pack(r + (1.0F - r) * white, g + (1.0F - g) * white, b + (1.0F - b) * white);
    }

    private static int pack(float r, float g, float b) {
        return FastColor.ARGB32.color(255, Mth.clamp((int) (r * 255.0F), 0, 255), Mth.clamp((int) (g * 255.0F), 0, 255), Mth.clamp((int) (b * 255.0F), 0, 255));
    }

    private static float smooth(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /** A color as its place on the wheel, how much color it has and how bright it is, each 0 to 1. */
    private static void hue(float r, float g, float b, float[] out) {
        float most = Math.max(r, Math.max(g, b));
        float range = most - Math.min(r, Math.min(g, b));
        out[0] = range <= 0.0F ? 0.0F : (most == r ? (g - b) / range : most == g ? 2.0F + (b - r) / range : 4.0F + (r - g) / range) / 6.0F;
        out[1] = most <= 0.0F ? 0.0F : range / most;
        out[2] = most;
    }

    // ---- what it's drawn into ----

    private final Layer under = new Layer();
    private final Layer over = new Layer();

    /** Takes whole faces, four corners at a time, and passes them on as the paint, or as a coat over it. (Models only send whole corners.) */
    private final class Layer implements VertexConsumer {
        private final float[] at = new float[32];
        private final float[] uv = new float[8];
        private VertexConsumer target;
        @org.jetbrains.annotations.Nullable
        private Coat coat;
        private int count;

        Layer to(VertexConsumer target, @org.jetbrains.annotations.Nullable Coat coat) {
            this.target = target;
            this.coat = coat;
            this.count = 0;
            return this;
        }

        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
            if (coat == null) {
                if (finish != PaintFinish.STANDARD) {
                    look(x, y, z, nx, ny, nz);
                }
                int shown = shade();
                if (glow != null && finish == PaintFinish.STANDARD) {
                    // (Its color comes up deeper, the way a gloss coat makes it.)
                    float up = glow.at(x, y, z, nx, ny, nz);
                    shown = vivid(red, green, blue, 1.0F + 0.32F * up, 1.0F - 0.14F * up, 0.0F);
                }
                target.addVertex(x, y, z, shown, u, v, overlay, light, nx, ny, nz);
                return;
            }
            if (!wears(paint, coat) && !(isPolished(coat) && finish == PaintFinish.STANDARD)) {
                return;
            }
            int f = count * 8;
            at[f] = x;
            at[f + 1] = y;
            at[f + 2] = z;
            at[f + 3] = u;
            at[f + 4] = v;
            at[f + 5] = nx;
            at[f + 6] = ny;
            at[f + 7] = nz;
            if (++count == 4) {
                count = 0;
                face(overlay, light);
            }
        }

        private void face(int overlay, int light) {
            int band = step + (coat != Coat.MIRROR ? finish == PaintFinish.METALLIC || finish == PaintFinish.PEARL || finish == PaintFinish.SATIN || finish == PaintFinish.WOVEN_SATIN ? SOFT : GLEAMS
                    : finish == PaintFinish.SATIN || finish == PaintFinish.PLATED && quality < 0.42F ? SATIN : finish == PaintFinish.PLATED && quality > 0.72F ? PLATE : 0);
            float polish = isPolished(coat) && !finish.isMetal() ? glow.at((at[0] + at[16]) / 2.0F, (at[1] + at[17]) / 2.0F, (at[2] + at[18]) / 2.0F, at[5], at[6], at[7]) : 0.0F;
            if (polish > 0.5F || polish > 0.0F && finish == PaintFinish.STANDARD) {
                band = step + PLATE; // (it's a mirror now: there's a skyline in it, and clouds)
            }
            float slideU = 0.0F;
            float slideV = 0.0F;
            if (coat == Coat.GLITTER) {
                // Each flake lies its own way, so as the eye moves others light up: another part of the picture, every few degrees.
                look((at[0] + at[16]) / 2.0F, (at[1] + at[17]) / 2.0F, (at[2] + at[18]) / 2.0F, at[5], at[6], at[7]);
                int turn = Mth.floor(mirrored.x * 11.0F) * 73856093 ^ Mth.floor(mirrored.y * 11.0F) * 19349663 ^ Mth.floor(mirrored.z * 11.0F) * 83492791;
                slideU = turn >> 8 & FLAKES_SIZE - 1;
                slideV = turn >> 16 & FLAKES_SIZE - 1;
            }
            for (int i = 0; i < 4; i++) {
                int f = i * 8;
                look(at[f], at[f + 1], at[f + 2], at[f + 5], at[f + 6], at[f + 7]);
                float u = 0.0F;
                float v = 0.0F;
                if (coat == Coat.GLITTER) {
                    u = (at[f + 3] * sheetWidth + slideU) / FLAKES_SIZE;
                    v = (at[f + 4] * sheetHeight + slideV) / FLAKES_SIZE;
                } else if (coat != Coat.DULL) {
                    u = (float) Mth.atan2(mirrored.x, mirrored.z) / Mth.TWO_PI;
                    u = i == 0 ? u : u - Math.round(u - uv[0]); // the short way round from the first corner
                    v = (band * BAND + 1.0F + (Mth.clamp(mirrored.y, -1.0F, 1.0F) * 0.5F + 0.5F) * (BAND - 2.0F)) / SHEET;
                }
                uv[i * 2] = u;
                uv[i * 2 + 1] = v;
                int color = coatShade(coat);
                if (isPolished(coat) && !finish.isMetal()) {
                    float up = glow.at(at[f], at[f + 1], at[f + 2], at[f + 5], at[f + 6], at[f + 7]);
                    float edge = 1.0F - facing;
                    float rim = edge * edge * edge;
                    // (Straight on, some of the paint's own color is in what it mirrors, or a red car would turn pink under a blue sky.)
                    color = finish == PaintFinish.STANDARD ? tinted(0.62F * (1.0F - rim), (0.3F + 0.75F * rim) * up) : brighter(color, 1.0F + 0.2F * up);
                }
                // (Only the dull coat is lit by the game, and that the way the panel under it is.)
                target.addVertex(at[f], at[f + 1], at[f + 2], color, u, v, overlay, light, at[f + 5], at[f + 6], at[f + 7]);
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
