package com.reiko.cars.client.custom;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.CarGlass;
import com.reiko.cars.client.CarRenderer;
import com.reiko.cars.client.PlateMounts;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.tuning.Livery;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * How one combination of parts looks: its model, and one texture with all its parts' pictures on it. Cars with the same parts
 * share one, whatever they're painted, and the ones that haven't been seen for longest are let go.
 */
public final class CustomLook {
    /** How many to keep; more only while there are more than that in sight. */
    private static final int KEPT = 40;
    /** How many different liveries to keep for each. */
    private static final int LIVERIES = 12;
    private static final Map<List<Integer>, CustomLook> LOOKS = new HashMap<>();
    /** Which look each build has, so it's only worked out once. */
    private static final Map<Build, CustomLook> OF = new WeakHashMap<>();
    private static final Map<Fitted, CustomLook> OF_ENGINE = new WeakHashMap<>();
    private static final Map<String, SoftReference<Picture>> PICTURES = new HashMap<>();
    private static int made;

    /** A part's picture, as ABGR texels. */
    private record Picture(int width, int height, int[] texels) {
    }

    /** Where one picture is on the car's texture. */
    record Sheet(float x, float y, float width, float height) {
        float u(float texel) {
            return (x + texel) / width;
        }

        float v(float texel) {
            return (y + texel) / height;
        }
    }

    /** Where every picture is. */
    interface Sheets {
        Sheet of(PartMesh mesh, @Nullable Fitted fitted);
    }

    public final Layout layout;
    private final ResourceLocation texture;
    private final DynamicTexture picture;
    private final Sheets sheets;
    private final Map<Livery, LiverySkin> liveries = new LinkedHashMap<>(8, 0.75F, true);
    private final CustomCarModel model;
    private final CarGlass glass;
    private final PlateMounts.Mount[] plates;
    @Nullable
    private CarRenderer renderer;
    private long lastUsed;
    private boolean gone;

    /** The look of a car on {@code type} with {@code build} on it. */
    public static CustomLook of(CarType type, Build build) {
        // (Two frames can have equal builds: a look is only right for its own.)
        CustomLook look = OF.get(build);
        if (look == null || look.gone || look.layout.frame.type != type) {
            List<Integer> key = new ArrayList<>();
            key.add(type.ordinal());
            add(key, build);
            look = made(key, () -> Layout.of(FrameKind.of(type), build));
            OF.put(build, look);
        }
        look.lastUsed = Util.getMillis();
        return look;
    }

    /** The look of an engine by itself, with everything that's in it. */
    public static CustomLook of(Fitted engine) {
        CustomLook look = OF_ENGINE.get(engine);
        if (look == null || look.gone) {
            List<Integer> key = new ArrayList<>();
            key.add(-1);
            key.add(engine.part().index() << 1 | (engine.grade() == Grade.JUNK ? 1 : 0));
            add(key, engine.inside());
            look = made(key, () -> Layout.of(engine));
            OF_ENGINE.put(engine, look);
        }
        look.lastUsed = Util.getMillis();
        return look;
    }

    /** What there is about {@code build} that can be seen, but for its paint. */
    private static void add(List<Integer> key, Build build) {
        for (PartSlot slot : build.slots()) {
            Fitted fitted = build.get(slot);
            key.add(slot.ordinal() << 16 | fitted.part().index() << 1 | (fitted.grade() == Grade.JUNK ? 1 : 0));
            if (slot.kind == PartKind.SUSPENSION && fitted.setting() != 0) {
                key.add(-100 - fitted.setting()); // how high it rides
            }
            add(key, fitted.inside());
        }
    }

    private static CustomLook made(List<Integer> key, Supplier<Layout> layout) {
        CustomLook look = LOOKS.get(key);
        if (look == null) {
            dropOld();
            look = new CustomLook(layout.get());
            LOOKS.put(key, look);
        }
        return look;
    }

    private static void dropOld() {
        while (LOOKS.size() >= KEPT) {
            Map.Entry<List<Integer>, CustomLook> oldest = LOOKS.entrySet().stream().min(Comparator.comparingLong(entry -> entry.getValue().lastUsed)).orElseThrow();
            if (Util.getMillis() - oldest.getValue().lastUsed < 3000L) {
                return; // all of them are in sight
            }
            LOOKS.remove(oldest.getKey());
            oldest.getValue().close();
        }
    }

    /** Lets them all go, for when the resource packs change. */
    static void forgetAll() {
        List.copyOf(LOOKS.values()).forEach(CustomLook::close);
        LOOKS.clear();
        OF.clear();
        OF_ENGINE.clear();
        PICTURES.clear();
        CustomCarIcons.forgetAll();
    }

    private void close() {
        gone = true;
        OF.values().removeIf(look -> look == this); // (it'd hold on to its own key)
        OF_ENGINE.values().removeIf(look -> look == this);
        if (renderer != null) {
            renderer.close();
        }
        liveries.values().forEach(LiverySkin::close);
        liveries.clear();
        Minecraft.getInstance().getTextureManager().release(texture);
    }

    /** {@code livery} painted on it, or null for none. */
    @Nullable
    private LiverySkin skin(Livery livery) {
        if (livery.isPlain() || picture.getPixels() == null) {
            return null;
        }
        LiverySkin skin = liveries.get(livery);
        if (skin == null) {
            skin = new LiverySkin(layout, sheets, picture.getPixels(), livery);
            liveries.put(livery, skin);
            if (liveries.size() > LIVERIES) {
                Iterator<LiverySkin> oldest = liveries.values().iterator();
                oldest.next().close();
                oldest.remove();
            }
        }
        return skin;
    }

    private CustomLook(Layout layout) {
        this.layout = layout;
        // Every different picture once, tallest first, in rows.
        Map<String, Picture> pictures = new LinkedHashMap<>();
        for (Piece piece : layout.pieces) {
            boolean junk = piece.fitted != null && piece.fitted.grade() == Grade.JUNK;
            pictures.computeIfAbsent(key(piece.mesh, junk), key -> junk ? rusty(picture(piece.mesh)) : picture(piece.mesh));
        }
        PartMesh stand = PartMesh.of("jack_stand", "one");
        pictures.put(key(stand, false), picture(stand));
        List<String> order = new ArrayList<>(pictures.keySet());
        order.sort(Comparator.comparingInt((String key) -> -pictures.get(key).height));
        long area = pictures.values().stream().mapToLong(picture -> (picture.width + 2L) * (picture.height + 2L)).sum();
        int width = area > 420_000 ? 1024 : area > 100_000 ? 768 : 560;
        Map<String, int[]> places = new HashMap<>();
        int x = 0;
        int y = 0;
        int row = 0;
        for (String key : order) {
            Picture picture = pictures.get(key);
            if (x + picture.width + 2 > width) {
                x = 0;
                y += row;
                row = 0;
            }
            places.put(key, new int[] {x + 1, y + 1});
            x += picture.width + 2;
            row = Math.max(row, picture.height + 2);
        }
        int height = y + row;
        NativeImage image = new NativeImage(width, Math.max(1, height), true);
        pictures.forEach((key, picture) -> paste(image, picture, places.get(key)[0], places.get(key)[1]));
        this.texture = ReikoCars.id("dynamic/custom/" + made++ + ".png");
        this.picture = new DynamicTexture(image);
        Minecraft.getInstance().getTextureManager().register(texture, picture);
        this.glass = new CarGlass(texture);
        this.sheets = (mesh, fitted) -> {
            int[] at = places.get(key(mesh, fitted != null && fitted.grade() == Grade.JUNK));
            return new Sheet(at[0], at[1], width, height);
        };
        this.model = new CustomCarModel(layout, sheets);
        this.plates = new PlateMounts.Mount[] {plate(PartSlot.FRONT_BUMPER, -1.0F), plate(PartSlot.REAR_BUMPER, 1.0F)};
    }

    private static String key(PartMesh mesh, boolean junk) {
        return junk ? mesh + "!" : mesh.toString();
    }

    /** With its edges run out a texel all round, so a face that ends at the picture's edge doesn't catch its neighbor's. */
    private static void paste(NativeImage image, Picture picture, int left, int top) {
        for (int y = -1; y <= picture.height; y++) {
            for (int x = -1; x <= picture.width; x++) {
                int from = Math.clamp(y, 0, picture.height - 1) * picture.width + Math.clamp(x, 0, picture.width - 1);
                image.setPixelRGBA(left + x, top + y, picture.texels[from]);
            }
        }
    }

    private static Picture picture(PartMesh mesh) {
        SoftReference<Picture> kept = PICTURES.get(mesh.toString());
        Picture picture = kept == null ? null : kept.get();
        if (picture == null) {
            ResourceLocation id = ReikoCars.id(mesh.picture());
            try (InputStream in = Minecraft.getInstance().getResourceManager().open(id); NativeImage image = NativeImage.read(in)) {
                picture = new Picture(image.getWidth(), image.getHeight(), image.getPixelsRGBA());
            } catch (IOException | RuntimeException e) {
                ReikoCars.LOGGER.warn("Couldn't read the custom car part's picture {}", id, e);
                picture = new Picture(1, 1, new int[] {0xFFFF00FF});
            }
            PICTURES.put(mesh.toString(), new SoftReference<>(picture));
        }
        return picture;
    }

    /** A junk part's: dull, and rusty in patches. */
    private static Picture rusty(Picture picture) {
        int[] texels = picture.texels.clone();
        for (int y = 0; y < picture.height; y++) {
            for (int x = 0; x < picture.width; x++) {
                int i = y * picture.width + x;
                int was = texels[i];
                if (was >>> 24 < 255) {
                    continue;
                }
                float patch = 0.65F * smooth(x, y, 7) + 0.35F * smooth(x + 91, y + 37, 3);
                float rust = Math.clamp((patch - 0.46F) * 5.0F, 0.0F, 0.85F);
                float speck = 0.8F + 0.4F * hash(x, y);
                float r = (was & 255) * 0.82F;
                float g = (was >> 8 & 255) * 0.8F;
                float b = (was >> 16 & 255) * 0.76F;
                float shade = 0.45F + (r + g + b) / 3.0F / 255.0F;
                r += (138.0F * shade * speck - r) * rust;
                g += (74.0F * shade * speck - g) * rust;
                b += (38.0F * shade * speck - b) * rust;
                texels[i] = 0xFF000000 | clamp(b) << 16 | clamp(g) << 8 | clamp(r);
            }
        }
        return new Picture(picture.width, picture.height, texels);
    }

    private static int clamp(float value) {
        return Math.clamp((int) value, 0, 255);
    }

    private static float smooth(int x, int y, int size) {
        int x0 = Math.floorDiv(x, size);
        int y0 = Math.floorDiv(y, size);
        float tx = (float) Math.floorMod(x, size) / size;
        float ty = (float) Math.floorMod(y, size) / size;
        tx = tx * tx * (3 - 2 * tx);
        ty = ty * ty * (3 - 2 * ty);
        float top = hash(x0, y0) + (hash(x0 + 1, y0) - hash(x0, y0)) * tx;
        float bottom = hash(x0, y0 + 1) + (hash(x0 + 1, y0 + 1) - hash(x0, y0 + 1)) * tx;
        return top + (bottom - top) * ty;
    }

    private static float hash(int x, int y) {
        long h = x * 0xC2B2AE3D27D4EB4FL + y * 0x165667B19E3779F9L + 77L;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h & 0xFFFFFF) / (float) 0x1000000;
    }

    /** Where the license plate goes on a bumper: where its shape says, or on whatever's furthest out in the middle of it. */
    @Nullable
    private PlateMounts.Mount plate(PartSlot slot, float out) {
        for (Piece piece : layout.pieces) {
            float[] plate = piece.slot == slot ? piece.mesh.plate : null;
            if (plate != null) {
                float[] at = layout.point(piece, 0.0F, plate[0], plate[1]);
                return new PlateMounts.Mount(at[1], at[2] + 0.1F * out, plate[2], plate[3] - 0.2F);
            }
        }
        float far = -Float.MAX_VALUE;
        float low = Float.MAX_VALUE;
        float high = -Float.MAX_VALUE;
        float[][] at = new float[4][3];
        for (Piece piece : layout.pieces) {
            if (piece.slot != slot) {
                continue;
            }
            for (int face = 0; face < piece.mesh.faces; face++) {
                float left = Float.MAX_VALUE;
                float right = -Float.MAX_VALUE;
                for (int i = 0; i < 4; i++) {
                    layout.corner(piece, face, i, at[i]);
                    left = Math.min(left, at[i][0]);
                    right = Math.max(right, at[i][0]);
                }
                if (right < -2.0F || left > 2.0F) {
                    continue;
                }
                for (float[] corner : at) {
                    float reach = corner[2] * out;
                    if (reach > far + 0.4F) {
                        low = Float.MAX_VALUE;
                        high = -Float.MAX_VALUE;
                    }
                    if (reach > far - 0.4F) {
                        low = Math.min(low, corner[1]);
                        high = Math.max(high, corner[1]);
                    }
                    far = Math.max(far, reach);
                }
            }
        }
        return far == -Float.MAX_VALUE ? null : new PlateMounts.Mount((low + high) / 2.0F, (far + 0.1F) * out, 6.0F, 2.8F);
    }

    /** The renderer that draws cars with this look; {@code frameColor} and the rest are for the car it's about to draw. */
    CarRenderer renderer(EntityRendererProvider.Context context, Build build, int frameColor, Livery livery, double distance, boolean onStands) {
        if (renderer == null) {
            renderer = new CarRenderer(context, layout.frame.type, model, texture, plates);
        }
        model.prepare(build, frameColor, skin(livery), distance, onStands);
        return renderer;
    }

    /** Only the wheels for which {@code turns} is true go round, for the car it's about to draw. */
    void turnOnly(boolean[] turns) {
        model.turnOnly(turns);
    }

    /** Draws the car on its own, for a picture of it: standing on {@code pose}'s zero, its front toward -z, in blocks, with as much
     * of it as there'd be from {@code distance} away. */
    public void draw(PoseStack pose, MultiBufferSource buffers, Build build, int frameColor, Livery livery, int light, int overlay, double distance,
            boolean onStands) {
        model.prepare(build, frameColor, skin(livery), distance, onStands);
        model.pose(0.0F, 0.0F);
        pose.pushPose();
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
        RenderType solid = RenderType.entityCutoutNoCull(texture);
        model.renderPaint(pose, buffers.getBuffer(solid), light, overlay, -1);
        model.renderLivery(pose, painted -> buffers.getBuffer(RenderType.entityCutoutNoCull(painted)), light, overlay);
        glass.draw(buffers, solid, consumer -> model.renderTrim(pose, consumer, light, overlay));
        glass.draw(buffers, solid, consumer -> model.renderLights(pose, consumer, light, overlay));
        if (build.has(PartSlot.UNDERGLOW)) {
            model.renderGlow(new Underglow(layout, build, 0.0F, 1.0F), pose, buffers.getBuffer(solid), LightTexture.FULL_BRIGHT, overlay);
        }
        pose.popPose();
    }
}
