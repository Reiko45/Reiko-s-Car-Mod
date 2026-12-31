package com.reiko.cars.client.custom;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.CarGlass;
import com.reiko.cars.client.CarRenderer;
import com.reiko.cars.client.PlateMounts;
import com.reiko.cars.client.badge.BadgeSpots;
import com.reiko.cars.client.interior.Tailor;
import com.reiko.cars.client.paint.PaintShine;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.client.plating.PlateArt;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.custom.TrailerFrame;
import com.reiko.cars.interior.Sewn;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.trailer.TrailerType;
import com.reiko.cars.tuning.Livery;
import com.reiko.cars.wrap.Wrap;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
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
    /** How much of a part's metal the rust's got to at each level: under this much of its pattern shows none. */
    private static final float[] RUST_FROM = {1.0F, 0.56F, 0.44F, 0.33F};
    /** What a rotten panel's pattern has to come to for the rust to be right through it. */
    private static final float HOLES_FROM = 0.735F;
    /** How long after making one it is before there's time for another, in nanoseconds. */
    private static final long BREATHER = 8_000_000L;
    private static int made;
    private static long lastMade;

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

    /**
     * Which of a part's pictures: as it is; rusty all over (what isn't painted); or, for paintwork, which is tinted, the paint
     * itself, faded and holed, and the rust on its own, to go over it untinted. And for what's plated, the metal, tinted, and what's on it
     * that isn't that metal's color, to go over it (see {@link PlateArt}).
     */
    enum Finish { PLAIN, RUSTY, FADED, RUST, PLATED, INLAY }

    private static final List<Finish> RUSTY_PAINT = List.of(Finish.FADED, Finish.RUST);
    private static final List<Finish> PLATE = List.of(Finish.PLATED);
    private static final List<Finish> INLAID = List.of(Finish.PLATED, Finish.INLAY);
    private static final Map<String, SoftReference<PlateArt.Art>> PLATED = new HashMap<>();

    /** Where every picture is. */
    interface Sheets {
        Sheet of(PartMesh mesh, @Nullable Fitted fitted, boolean mirrored, Finish finish);

        default Sheet of(Piece piece, Finish finish) {
            return of(piece.mesh, piece.fitted, piece.isMirrored(), finish);
        }
    }

    public final Layout layout;
    /** How rusty the frame is (each part's own is in the build). */
    final int frameRust;
    private final ResourceLocation texture;
    private final DynamicTexture picture;
    private final Sheets sheets;
    private final Map<Livery, LiverySkin> liveries = new LinkedHashMap<>(8, 0.75F, true);
    private final CustomCarModel model;
    private final CarGlass glass;
    private final BadgeSpots spots;
    @Nullable
    private CarRenderer renderer;
    private long lastUsed;
    private boolean gone;

    /** The look of a car on a clean frame of {@code type} with {@code build} on it. */
    public static CustomLook of(CarType type, Build build) {
        return of(type, build, Rust.CLEAN);
    }

    /**
     * The same, unless it's one nobody's seen yet and another was made only just now: then null, till the next frame or so. A yard
     * full of wrecks comes into sight a car at a time, and not all at once with a jerk.
     */
    @Nullable
    static CustomLook ofIfTime(CarType type, Build build, int frameRust) {
        CustomLook look = OF.get(build);
        boolean seen = look != null && !look.gone;
        return seen || Util.getNanos() - lastMade > BREATHER ? of(type, build, frameRust) : null;
    }

    /** For the dev showcase: see {@link com.reiko.cars.client.stripe.StripeLook#outside}. */
    public static String outside(CarType type, Build build) {
        return com.reiko.cars.client.stripe.StripeLook.outside(of(type, build).model);
    }

    /** The look of a car on {@code type} with {@code build} on it, its frame as rusty as {@code frameRust} says. */
    public static CustomLook of(CarType type, Build build, int frameRust) {
        return of(FrameKind.of(type), build, frameRust);
    }

    /** The look of whatever {@code frame} is, with {@code build} on it. */
    public static CustomLook of(FrameKind frame, Build build, int frameRust) {
        // (Two frames can have equal builds: a look is only right for its own.)
        CustomLook look = OF.get(build);
        if (look == null || look.gone || look.layout.frame == null || look.layout.frame.number != frame.number || look.frameRust != frameRust) {
            List<Integer> key = new ArrayList<>();
            key.add(frame.number << 2 | frameRust);
            add(key, build);
            look = made(key, () -> Layout.of(frame, build), frameRust);
            OF.put(build, look);
        }
        look.lastUsed = Util.getMillis();
        return look;
    }

    /** The look of a trailer on a frame of {@code type} with {@code build} on it. */
    public static CustomLook of(TrailerType type, Build build) {
        CustomLook look = OF.get(build);
        if (look == null || look.gone || look.layout.trailer == null || look.layout.trailer.type != type) {
            List<Integer> key = new ArrayList<>();
            key.add(-2 - type.ordinal());
            add(key, build);
            look = made(key, () -> Layout.of(TrailerFrame.of(type, build), build), Rust.CLEAN);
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
            key.add(seen(engine));
            key.add(engine.part().design() == null ? 0 : engine.part().design().hashCode()); // (one that somebody's cast)
            key.add(engine.plating() == null ? 0 : engine.plating().look().hashCode());
            add(key, engine.inside());
            look = made(key, () -> Layout.of(engine), Rust.CLEAN);
            OF_ENGINE.put(engine, look);
        }
        look.lastUsed = Util.getMillis();
        return look;
    }

    /** What there is about {@code build} that can be seen, but for its paint. */
    private static void add(List<Integer> key, Build build) {
        Metalwork.Form form = build.work().form();
        if (!form.isPlain()) {
            key.add(-1_000_000 - (form.chop() | form.rearChop() << 4 | form.stretch() << 8 | form.half().ordinal() << 14 | (form.rear() == null ? 0 : form.rear().ordinal() + 1) << 16));
            for (FrameDesign design : new FrameDesign[] {form.design(), form.rearDesign()}) {
                if (design != null) { // (somebody's own frame, and how far it's been welded)
                    key.add(design.hashCode());
                    key.add(design.tubes.hashCode());
                    key.add(build.work().joints().hashCode());
                }
            }
            if (form.trailer() != null) {
                key.add(form.trailer().hashCode());
                key.add(form.trailer().code().hashCode());
                key.add(build.work().joints().hashCode());
            }
        }
        for (PartSlot slot : build.slots()) {
            Fitted fitted = build.get(slot);
            key.add(slot.ordinal() << 20 | seen(fitted));
            if (fitted.part().design() != null) {
                key.add(fitted.part().design().hashCode()); // (somebody's own rim or tire)
            }
            if (com.reiko.cars.springs.Clicks.takes(fitted.part())) {
                key.add(-100 - com.reiko.cars.springs.Clicks.of(fitted).preload()); // (that's all there is to see of those)
            } else if ((slot.kind == PartKind.SUSPENSION || slot.kind == PartKind.EXTRA_AXLE || slot.kind == PartKind.SPRINGS) && fitted.setting() != 0) {
                key.add(-100 - fitted.setting()); // how high it rides, or how far back it is
            }
            if (fitted.shape() != null) {
                key.add(-3_000_000 - fitted.shape().number);
            }
            if (fitted.glazing() != null) {
                key.add(-4_000_000 - fitted.glazing().number);
            }
            Upholstery cover = fitted.cover();
            if (cover != null) {
                key.add(-2_000_000 - (cover.fabric().ordinal() | cover.stitch().ordinal() << 4));
                key.add(cover.main());
                key.add(cover.insert());
                key.add(cover.thread());
            }
            if (fitted.plating() != null) {
                key.add(-4_000_000);
                key.add(fitted.plating().look().hashCode());
            }
            if (fitted.isWoven()) {
                key.add(-5_000_000);
                key.add(fitted.composite().look().hashCode());
            }
            add(key, fitted.inside());
        }
    }

    private static int seen(Fitted fitted) {
        return fitted.part().index() << 3 | fitted.rust() << 1 | (fitted.grade() == Grade.JUNK ? 1 : 0);
    }

    private static CustomLook made(List<Integer> key, Supplier<Layout> layout, int frameRust) {
        CustomLook look = LOOKS.get(key);
        if (look == null) {
            dropOld();
            look = new CustomLook(layout.get(), frameRust);
            LOOKS.put(key, look);
            lastMade = Util.getNanos();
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
        PLATED.clear();
        com.reiko.cars.client.plating.PlateSkins.forgetAll();
        com.reiko.cars.client.composite.ClothTexture.forgetAll();
        CustomCarIcons.forgetAll();
        com.reiko.cars.client.interior.Dressed.forgetAll();
        com.reiko.cars.client.sheet.PanelSkins.forgetAll();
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
        if (model.wraps != null) {
            model.wraps.close();
        }
        Minecraft.getInstance().getTextureManager().release(texture);
    }

    /** {@code livery} painted on it, or null for none. */
    @Nullable
    private LiverySkin skin(Livery livery) {
        if (livery.isPlain() && Lettering.of(layout) == null || picture.getPixels() == null) {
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

    private CustomLook(Layout layout, int frameRust) {
        this.layout = layout;
        this.frameRust = frameRust;
        // Every different picture once, tallest first, in rows.
        Map<String, Picture> pictures = new LinkedHashMap<>();
        for (Piece piece : layout.pieces) {
            for (Finish finish : finishes(piece)) {
                pictures.computeIfAbsent(key(piece, finish), key -> finished(piece, finish));
            }
        }
        PartMesh stand = stand(frameRust);
        pictures.put(key(stand, null, false, Finish.PLAIN), picture(stand, null));
        List<String> order = new ArrayList<>(pictures.keySet());
        order.sort(Comparator.comparingInt((String key) -> -pictures.get(key).height));
        long area = pictures.values().stream().mapToLong(picture -> (picture.width + 2L) * (picture.height + 2L)).sum();
        int widest = pictures.values().stream().mapToInt(picture -> picture.width + 2).max().orElse(0); // (a long trailer's frame can be wider than that)
        int width = Math.max(widest, area > 420_000 ? 1024 : area > 100_000 ? 768 : 560);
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
        this.sheets = (mesh, fitted, mirrored, finish) -> {
            int[] at = places.get(key(mesh, fitted, mirrored, finish));
            return new Sheet(at[0], at[1], width, height);
        };
        this.model = new CustomCarModel(layout, frameRust, sheets);
        if (layout.frame != null) {
            model.wraps = new com.reiko.cars.client.wrap.WrapSkins(() -> WrapFaces.of(layout, sheets, image));
        }
        this.spots = BadgeFitting.of(layout, layout.frame != null && layout.frame.bike ? new PlateMounts.Mount[] {null, plate(PartSlot.REAR_BODY, 1.0F)}
                : new PlateMounts.Mount[] {plate(PartSlot.FRONT_BUMPER, -1.0F), plate(PartSlot.REAR_BUMPER, 1.0F)});
    }

    private static boolean isJunk(@Nullable Fitted fitted) {
        return fitted != null && fitted.grade() == Grade.JUNK;
    }

    private static boolean isMetal(@Nullable Fitted fitted) {
        return fitted == null || fitted.part().kind().isMetal();
    }

    /** ({@code fitted} is null for the frame.) */
    private static int rust(int frameRust, @Nullable Fitted fitted) {
        return fitted == null ? frameRust : fitted.rust();
    }

    /** What {@code piece}'s face {@code face} is drawn with, one over the other. */
    static List<Finish> coats(int frameRust, Piece piece, int face) {
        PlateArt.Art art = plated(piece);
        if (art != null && art.faces().get(face)) {
            return art.inlay() == null ? PLATE : INLAID;
        }
        Finish finish = finish(frameRust, piece, piece.mesh.bone(face));
        return finish == Finish.FADED ? RUSTY_PAINT : List.of(finish);
    }

    /** What {@code piece} is like plated, or with its weave to be seen; null if it's painted. */
    @Nullable
    static PlateArt.Art plated(Piece piece) {
        return piece.fitted == null || !piece.fitted.isBare() ? null : plated(piece.mesh, piece.fitted, piece.isMirrored());
    }

    /** What {@code fitted}, which is plated, is like as {@code mesh} has it. */
    public static PlateArt.Art plated(PartMesh mesh, Fitted fitted, boolean mirrored) {
        String key = platedName(mesh, fitted, mirrored);
        SoftReference<PlateArt.Art> kept = PLATED.get(key);
        PlateArt.Art art = kept == null ? null : kept.get();
        if (art == null) {
            Picture picture = picture(mesh, fitted);
            art = fitted.isWoven() ? PlateArt.of(mesh, fitted.part(), mirrored && isLettered(fitted), picture.width, picture.height, picture.texels, fitted.composite().look())
                    : PlateArt.of(mesh, fitted.part(), mirrored && isLettered(fitted), picture.width, picture.height, picture.texels, fitted.plating());
            PLATED.put(key, new SoftReference<>(art));
        }
        return art;
    }

    private static String platedName(PartMesh mesh, Fitted fitted, boolean mirrored) {
        // (Which of its faces are metal, and where its engraving goes, is for this shape of it only.)
        return mesh.key() + (fitted.covering() == null ? "" : "@" + fitted.covering()) + "$" + java.util.Base64.getEncoder().encodeToString(fitted.isWoven() ? fitted.composite().look().bytes() : fitted.plating().look().bytes()) + (!isLettered(fitted) ? "" : (mirrored ? "m" : "") + (mesh.min[0] + mesh.max[0] < 0.0F ? "l" : "")); // (a door that's been cut comes the right way round for its side)
    }

    /** Whether it'd matter if it were seen in a mirror. */
    private static boolean isLettered(Fitted fitted) {
        return fitted.isWoven() ? fitted.composite().isHanded() : fitted.plating().engraving() != null;
    }

    /** What {@code piece}'s faces on {@code bone} are drawn with, if it isn't plated. */
    private static Finish finish(int frameRust, Piece piece, int bone) {
        return rust(frameRust, piece.fitted) == Rust.CLEAN || bone == PartMesh.LIGHTS || bone >= PartMesh.SIGNAL_LEFT && bone <= PartMesh.GLOW ? Finish.PLAIN
                : bone == PartMesh.BODY || bone == PartMesh.MOVE_PAINT ? Finish.FADED : Finish.RUSTY;
    }

    /** Every picture of it {@code piece} needs. */
    private Set<Finish> finishes(Piece piece) {
        Set<Finish> out = EnumSet.noneOf(Finish.class);
        for (int face = 0; face < piece.mesh.faces; face++) {
            out.addAll(coats(frameRust, piece, face));
        }
        return out;
    }

    /** It's worked out once for all the cars with one: a yard full of wrecks has the same few rusty doors on them. */
    private Picture finished(Piece piece, Finish finish) {
        if (finish == Finish.PLATED || finish == Finish.INLAY) {
            PlateArt.Art art = plated(piece);
            return new Picture(art.width(), art.height(), finish == Finish.INLAY ? art.inlay() : art.metal());
        }
        String key = key(piece, finish) + (isMetal(piece.fitted) ? "" : "~");
        SoftReference<Picture> kept = PICTURES.get(key);
        Picture picture = kept == null ? null : kept.get();
        if (picture == null) {
            picture = finish(piece, finish);
            PICTURES.put(key, new SoftReference<>(picture));
        }
        return picture;
    }

    private Picture finish(Piece piece, Finish finish) {
        Picture picture = picture(piece.mesh, piece.fitted);
        int rust = rust(frameRust, piece.fitted);
        return switch (finish) {
            case PLAIN -> isJunk(piece.fitted) ? rusty(picture) : picture;
            case RUSTY -> isMetal(piece.fitted) ? rusted(isJunk(piece.fitted) ? rusty(picture) : picture, rust, finish) : grimy(picture, rust);
            default -> rusted(picture, rust, finish);
        };
    }

    /** What holds up the corners without a wheel: jack stands under a car somebody's working on, cinder blocks under one nobody has for years. */
    static PartMesh stand(int frameRust) {
        return PartMesh.of(frameRust > Rust.CLEAN ? "cinder_blocks" : "jack_stand", "one");
    }

    private String key(Piece piece, Finish finish) {
        return key(piece.mesh, piece.fitted, piece.isMirrored(), finish);
    }

    private String key(PartMesh mesh, @Nullable Fitted fitted, boolean mirrored, Finish finish) {
        if (finish == Finish.PLATED || finish == Finish.INLAY) {
            return platedName(mesh, fitted, mirrored) + finish.ordinal();
        }
        String key = isJunk(fitted) ? name(mesh, fitted) + "!" : name(mesh, fitted);
        return finish == Finish.PLAIN ? key : key + "#" + finish.ordinal() + rust(frameRust, fitted);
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

    /** Which picture's on it, and what that's covered in. */
    private static String name(PartMesh mesh, @Nullable Fitted fitted) {
        Upholstery cover = fitted == null ? null : fitted.covering();
        return cover == null ? mesh.toString() : mesh + "@" + cover;
    }

    /** Its picture, with whatever it's upholstered in on it. */
    private static Picture picture(PartMesh mesh, @Nullable Fitted fitted) {
        String name = name(mesh, fitted);
        SoftReference<Picture> kept = PICTURES.get(name);
        Picture picture = kept == null ? null : kept.get();
        if (picture == null && mesh.before != null) { // (what it was, with whatever's been put in it underneath)
            Picture was = picture(mesh.before, fitted);
            int[] texels = new int[mesh.sheetWidth * mesh.sheetHeight];
            for (int y = 0; y < Math.min(was.height, mesh.before.sheetHeight); y++) {
                System.arraycopy(was.texels, y * was.width, texels, y * mesh.sheetWidth, Math.min(was.width, mesh.sheetWidth));
            }
            int[] below = mesh.below();
            System.arraycopy(below, 0, texels, texels.length - below.length, below.length);
            picture = new Picture(mesh.sheetWidth, mesh.sheetHeight, texels);
            PICTURES.put(name, new SoftReference<>(picture));
        }
        int[] painted = picture != null ? null : mesh.painted(fitted == null ? null : fitted.covering());
        if (painted != null) {
            picture = new Picture(mesh.sheetWidth, mesh.sheetHeight, painted);
            PICTURES.put(name, new SoftReference<>(picture));
        }
        if (picture == null) {
            ResourceLocation id = ReikoCars.id(mesh.picture());
            try (InputStream in = Minecraft.getInstance().getResourceManager().open(id); NativeImage image = NativeImage.read(in)) {
                picture = new Picture(image.getWidth(), image.getHeight(), image.getPixelsRGBA());
            } catch (IOException | RuntimeException e) {
                ReikoCars.LOGGER.warn("Couldn't read the custom car part's picture {}", id, e);
                picture = new Picture(1, 1, new int[] {0xFFFF00FF});
            }
            int[] map = fitted == null || fitted.covering() == null ? null : Tailor.map(mesh.picture());
            if (map != null) {
                picture = new Picture(picture.width, picture.height, Sewn.dress(picture.texels, map, fitted.covering()));
            }
            if (mesh.shape() != null) {
                picture = new Picture(picture.width, picture.height, com.reiko.cars.client.sheet.PanelPaint.on(mesh, picture.width, picture.height, picture.texels));
            }
            PICTURES.put(name, new SoftReference<>(picture));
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

    /**
     * What years of weather leave of a part: rust in patches, darker and flaking in their middles, with a stain round the edges; and
     * in a rotten panel, holes. {@link Finish#FADED} is the paint left round it, chalky, and {@link Finish#RUST} just the rust.
     */
    private static Picture rusted(Picture picture, int level, Finish finish) {
        int[] texels = picture.texels.clone();
        float from = RUST_FROM[level];
        for (int y = 0; y < picture.height; y++) {
            for (int x = 0; x < picture.width; x++) {
                int i = y * picture.width + x;
                int was = texels[i];
                if (was >>> 24 < 255) {
                    texels[i] = finish == Finish.RUST ? 0 : was;
                    continue;
                }
                float patch = Weather.PATCHES[Weather.at(x, y)];
                float rust = Math.clamp((patch - from) * 7.0F, 0.0F, 1.0F);
                if (level == Rust.ROTTEN && finish != Finish.RUSTY && patch > HOLES_FROM) {
                    texels[i] = 0;
                    continue;
                }
                float grit = 0.78F + 0.44F * Weather.GRIT[Weather.at(x, y)];
                float r = was & 255;
                float g = was >> 8 & 255;
                float b = was >> 16 & 255;
                float light = (r + g + b) / 765.0F;
                // Chalky and uneven, and brown for a way round the rust.
                float chalk = (0.94F - 0.05F * level) * (0.93F + 0.14F * Weather.CHALK[Weather.at(x, y)]);
                float stain = finish == Finish.RUST ? 0.0F : 0.3F * Math.clamp((patch - from + 0.12F) * 8.0F, 0.0F, 1.0F);
                r = r * chalk * (1.0F - 0.12F * stain);
                g = g * chalk * (1.0F - 0.55F * stain);
                b = b * chalk * (1.0F - 0.85F * stain);
                if (finish == Finish.RUST) {
                    if (rust < 0.35F + 0.4F * Weather.GRIT[Weather.at(x + 5, y + 9)]) {
                        texels[i] = 0;
                        continue;
                    }
                    rust = 1.0F;
                } else if (finish == Finish.FADED) {
                    rust = 0.0F; // it's drawn over this
                }
                float deep = Math.clamp((patch - from - 0.1F) * 5.0F, 0.0F, 1.0F);
                float shade = (0.5F + 0.62F * light) * grit;
                r += (Mth.lerp(deep, 158.0F, 98.0F) * shade - r) * rust;
                g += (Mth.lerp(deep, 84.0F, 52.0F) * shade - g) * rust;
                b += (Mth.lerp(deep, 42.0F, 33.0F) * shade - b) * rust;
                texels[i] = 0xFF000000 | clamp(b) << 16 | clamp(g) << 8 | clamp(r);
            }
        }
        return new Picture(picture.width, picture.height, texels);
    }

    /** Where the weather gets to first, the same on every part: how rusty, how gritty and how chalky, 0 to 1, for each texel. */
    private static final class Weather {
        private static final int SIZE = 512; // (all but one part's picture is smaller)
        static final float[] PATCHES = new float[SIZE * SIZE];
        static final float[] GRIT = new float[SIZE * SIZE];
        static final float[] CHALK = new float[SIZE * SIZE];

        static {
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    PATCHES[at(x, y)] = 0.5F * smooth(x + 13, y + 5, 14) + 0.32F * smooth(x + 57, y + 23, 6) + 0.18F * smooth(x + 91, y + 37, 2);
                    GRIT[at(x, y)] = hash(x, y);
                    CHALK[at(x, y)] = smooth(x + 201, y + 77, 9);
                }
            }
        }

        static int at(int x, int y) {
            return (y & SIZE - 1) * SIZE + (x & SIZE - 1);
        }
    }

    /** Cloth, leather and plastic don't rust: they get dusty and stained. */
    private static Picture grimy(Picture picture, int level) {
        int[] texels = picture.texels.clone();
        for (int y = 0; y < picture.height; y++) {
            for (int x = 0; x < picture.width; x++) {
                int i = y * picture.width + x;
                int was = texels[i];
                if (was >>> 24 == 0) {
                    continue;
                }
                float patch = 0.6F * smooth(x + 31, y + 3, 9) + 0.4F * smooth(x + 7, y + 71, 3);
                float grime = Math.clamp(0.14F * level + (patch - 0.62F + 0.09F * level) * 2.0F, 0.0F, 0.72F) * (was >>> 24 < 255 ? 0.6F : 1.0F);
                float speck = 0.85F + 0.3F * hash(x, y);
                float r = Mth.lerp(grime, was & 255, 112.0F * speck);
                float g = Mth.lerp(grime, was >> 8 & 255, 100.0F * speck);
                float b = Mth.lerp(grime, was >> 16 & 255, 78.0F * speck);
                int alpha = was >>> 24 < 255 ? clamp((was >>> 24) + 90.0F * grime) : 255;
                texels[i] = alpha << 24 | clamp(b) << 16 | clamp(g) << 8 | clamp(r);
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
                if (plate[2] <= 0.0F) {
                    return null; // (somebody's own, that they've left no room for one on)
                }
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

    /** How near a trailer has to be for its paint's finish to show, in blocks. */
    private static final double COATS_DISTANCE = 48.0;

    /** The renderer that draws cars with this look; {@code frameColor} and the rest are for the car it's about to draw. */
    CarRenderer renderer(EntityRendererProvider.Context context, Build build, int frameColor, Livery livery, double distance, boolean onStands) {
        if (renderer == null) {
            renderer = new CarRenderer(context, layout.frame.type, layout.frame.length(), model, texture, spots);
        }
        model.prepare(build, frameColor, skin(livery), distance, onStands);
        return renderer;
    }

    /** Where its plates and its owner's badges go. */
    BadgeSpots badgeSpots() {
        return spots;
    }

    /** The lamps on it that flash. */
    List<Flashers.Lamp> lamps() {
        return model.lamps();
    }

    /** How its moving pieces are, for the one it's about to draw. */
    void move(CustomCarModel.Moves moves) {
        model.move(moves);
    }

    /**
     * Draws a trailer, in the pose any renderer has its model in: {@code turned} is how far round its wheels are, {@code lit} whether
     * its lights are on, and {@code left} and {@code right} whether that side's blinking.
     */
    void drawTrailer(PoseStack pose, MultiBufferSource buffers, Build build, int frameColor, double distance, boolean onStands, CustomCarModel.Moves moves,
            float turned, boolean lit, boolean left, boolean right, int light) {
        int overlay = OverlayTexture.NO_OVERLAY;
        RenderType solid = RenderType.entityCutoutNoCull(texture);
        drawParts(pose, buffers, build, frameColor, distance, onStands, moves, turned, 0.0F, light);
        if (lit) {
            model.renderLights(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(texture)), LightTexture.FULL_BRIGHT, overlay);
        } else {
            glass.draw(buffers, solid, consumer -> model.renderLights(pose, consumer, light, overlay));
        }
        if (left) {
            model.renderSignal(true, pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(texture)), LightTexture.FULL_BRIGHT, overlay);
        }
        if (right) {
            model.renderSignal(false, pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(texture)), LightTexture.FULL_BRIGHT, overlay);
        }
    }

    /** Draws parts on their own, in the same pose: what's been changed on a ready-made car. {@code steer} is how far round its front wheels are. */
    void drawParts(PoseStack pose, MultiBufferSource buffers, Build build, int frameColor, double distance, boolean onStands, float turned, float steer, int light) {
        drawParts(pose, buffers, build, frameColor, distance, onStands, CustomCarModel.Moves.STILL, turned, steer, light);
    }

    private void drawParts(PoseStack pose, MultiBufferSource buffers, Build build, int frameColor, double distance, boolean onStands, CustomCarModel.Moves moves,
            float turned, float steer, int light) {
        model.prepare(build, frameColor, null, distance, onStands);
        model.move(moves);
        model.pose(turned, steer);
        coated(pose, buffers, RenderType.entityCutoutNoCull(texture), frameColor, null, null, distance < COATS_DISTANCE, light, OverlayTexture.NO_OVERLAY, over -> {
        });
    }

    /** The paint with its finish over it, then a wrap and {@code livery}, and then the trim and the wheels: all but the lights. */
    private void coated(PoseStack pose, MultiBufferSource buffers, RenderType solid, int frameColor, @Nullable Wrap wrap, @Nullable com.reiko.cars.stripe.Stripes stripes, boolean shines, int light, int overlay,
            Consumer<MultiBufferSource> livery) {
        boolean coats = shines && PaintShine.isOn();
        glass.measure(model.shine);
        model.shine.begin(pose.last(), light);
        model.renderPaint(pose, model.shine.paint(buffers.getBuffer(solid)), light, overlay, frameColor);
        MultiBufferSource onTop = com.reiko.cars.client.wrap.WrapLook.draw(wrap, model, pose, buffers, coats, light, overlay);
        com.reiko.cars.client.stripe.StripeLook.draw(stripes, model, pose, buffers, light, overlay);
        glass.measure(model.shine);
        for (PaintShine.Coat coat : PaintShine.Coat.ALL) {
            if (coats && model.wears(coat, frameColor)) {
                model.renderPaint(pose, model.shine.coat(coat, buffers.getBuffer(coat.type)), light, overlay, frameColor);
            }
        }
        livery.accept(onTop);
        glass.draw(buffers, solid, consumer -> model.renderTrim(pose, consumer, light, overlay));
        for (PaintShine.Coat coat : PaintShine.Coat.ALL) {
            if (coats) {
                model.renderWheelCoat(coat, pose, buffers, light, overlay);
            }
        }
    }

    /** How far round its tracks have gone, for the car it's about to draw. */
    void runTracks(float left, float right) {
        model.runTracks(left, right);
    }

    /** The lamps in its back are on. */
    public void light(boolean lampsOn) {
        model.light(lampsOn);
    }

    /** How the car it's about to draw is sitting on its suspension. */
    void sit(com.reiko.cars.custom.Stance stance, com.reiko.cars.offroad.Lean lean, float partialTick) {
        model.sit(stance, lean, partialTick);
    }

    /** How far its back wheels are turned, for the car it's about to draw. */
    void steerBehind(float angle) {
        model.steerBehind(angle);
    }

    /** See {@link CustomCarModel#go}. */
    void go(@Nullable com.reiko.cars.axles.Wheels axles, float partialTick) {
        model.go(axles, partialTick);
    }

    /** Only the wheels for which {@code turns} is true go round, for the car it's about to draw. */
    void turnOnly(boolean[] turns) {
        model.turnOnly(turns);
    }

    /** Draws the car on its own, for a picture of it: standing on {@code pose}'s zero, its front toward -z, in blocks, with as much
     * of it as there'd be from {@code distance} away. */
    public void draw(PoseStack pose, MultiBufferSource buffers, Build build, int frameColor, Livery livery, int light, int overlay, double distance,
            boolean onStands) {
        draw(pose, buffers, build, frameColor, livery, null, null, light, overlay, distance, onStands);
    }

    /** The same, with {@code wrap} on it. */
    void draw(PoseStack pose, MultiBufferSource buffers, Build build, int frameColor, Livery livery, @Nullable Wrap wrap, @Nullable com.reiko.cars.stripe.Stripes stripes, int light, int overlay, double distance,
            boolean onStands) {
        model.prepare(build, frameColor, skin(livery), distance, onStands);
        model.park();
        model.pose(0.0F, 0.0F);
        pose.pushPose();
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
        RenderType solid = RenderType.entityCutoutNoCull(texture);
        coated(pose, buffers, solid, frameColor, wrap, stripes, true, light, overlay,
                onTop -> model.renderLivery(pose, painted -> onTop.getBuffer(RenderType.entityCutoutNoCull(painted)), light, overlay));
        glass.draw(buffers, solid, consumer -> {
            model.renderLights(pose, consumer, light, overlay);
            model.renderBeacons(true, pose, consumer, light, overlay);
            model.renderBeacons(false, pose, consumer, light, overlay);
        });
        model.renderLamps(PartPreview.lamps, pose, buffers, texture, glass, consumer -> consumer, com.reiko.cars.client.glass.Shining::shown, light, overlay);
        if (model.isLitUp()) {
            model.renderSound(1.0F, pose, buffers.getBuffer(solid), LightTexture.FULL_BRIGHT, overlay);
        }
        if (!model.lamps().isEmpty()) {
            model.renderFlashers(Flashers.still(build), pose, buffers, texture, consumer -> consumer, light, overlay);
        }
        if (distance < 22.0) {
            model.renderNeedles(pose, buffers, light, overlay);
        }
        if (build.has(PartSlot.UNDERGLOW)) {
            model.renderGlow(new Underglow(layout, build, 0.0F, 1.0F), pose, buffers.getBuffer(solid), LightTexture.FULL_BRIGHT, overlay);
        }
        pose.popPose();
    }
}
