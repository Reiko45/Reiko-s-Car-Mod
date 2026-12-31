package com.reiko.cars.custom;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.casting.Stretch;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;

/**
 * One part's shape, as {@code tools/models/custom.py} bakes it: flat four-cornered faces, each on one of a car's bones. Kept in
 * the model's own pixels, about the part's own zero (see {@link FrameKind}). Read from the mod's jar, so a server knows the
 * shapes too. The picture on it is the {@code .png} beside it.
 */
public final class PartMesh {
    // The bones, in the order the files number them. The "up" ones are only there under a closed roof.
    public static final int BODY = 0;
    public static final int TRIM = 1;
    public static final int LIGHTS = 2;
    public static final int SIGNAL_LEFT = 3;
    public static final int SIGNAL_RIGHT = 4;
    /** Underglow, and what lights up in a sound system: it shines, in its paint's color. */
    public static final int GLOW = 5;
    /** What moves on its own: a gate, a jack's leg, a plow's blade. And the same, in the part's paint. */
    public static final int MOVE = 6;
    public static final int MOVE_PAINT = 7;
    /** The little lamps in lights of somebody's own, each lit as its {@link #tag} says; and the glass in front of them. */
    public static final int LAMP = 8;
    public static final int LENS = 9;
    private static final int UP_PAINT = 5;
    private static final int GLOW_IN_FILE = 8;
    private static final int MOVE_PAINT_IN_FILE = 10;
    /** What each of the files' bones is, from the first; and which of the part's leaves it's on, 0 for none: see {@link #leaf}. */
    private static final int[] BONES = {BODY, TRIM, LIGHTS, SIGNAL_LEFT, SIGNAL_RIGHT, BODY, TRIM, LIGHTS, GLOW, MOVE, MOVE_PAINT, BODY, TRIM, LIGHTS, BODY, TRIM,
            BODY, TRIM, LIGHTS, LAMP, LENS};
    private static final int[] LEAVES = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 2, 2, 1, 1, 1, 0, 0};
    /** What opens but is only there under a roof: a hatch. */
    private static final int UP_LEAF = 16;
    private static final int LAMP_IN_FILE = 19;
    /** What glows in colors of its own, and takes no dye. */
    private static final Set<String> OWN_COLORS = Set.of("underglow_rainbow", "sub_jukebox", "amp_tube", "bumper_front_push", "bumper_front_fire", "bumper_rear_chevron",
            "worklight_scene", "worklight_mast_ext", "worklight_balloon_ext");

    private static final Map<String, PartMesh> LOADED = new ConcurrentHashMap<>();

    public final String part;
    public final String model;
    private final String name;
    /** Tells it from every other one, for what's kept by which it is: other shapes of the same part have its picture, and so its {@link #name}. */
    private String key;
    /** What it was worked into, for what's made at a Sheet Metal Bench: that shows in its picture (see {@link SheetMesh}). */
    @Nullable
    com.reiko.cars.sheet.PanelShape shape;
    /** The picture's size, in texels. */
    public final int sheetWidth;
    public final int sheetHeight;
    public final int faces;
    /** Each face's four corners: x, y, z, twelve to a face. */
    public final float[] corners;
    /** The way each face looks: x, y, z. */
    public final float[] normals;
    /** Each corner's place in the picture, in texels: u, v, eight to a face. */
    public final float[] uvs;
    /** Which bone each face is on, by its number in the file. */
    private final byte[] bones;
    /** Whether each face is small enough to leave out from far away ({@link #DETAIL}), is only there without a counter ({@link #PLUG}), or only with somebody living in the back or with nobody. */
    private final byte[] flags;
    /** What there is to know about each face besides, for a shape that has something to say: see {@link #tag}. */
    @Nullable
    private final int[] tags;
    private static final int DETAIL = 1;
    private static final int PLUG = 2;
    private static final int LIVED_IN = 4;
    private static final int EMPTY = 8;
    private static final int INDOORS = 16;
    /** Its smallest and largest x, y and z. */
    public final float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
    public final float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
    /** Whether any of it takes paint. */
    public final boolean painted;
    /** Where a bumper's license plate goes: how high, how far back, how wide and how tall (0 if there's to be none); or null if that isn't said. */
    @Nullable
    public final float[] plate;
    /** What paints its picture, for one that isn't among the mod's own: a rim or a tire somebody's made. */
    @Nullable
    private java.util.function.Supplier<int[]> painter;
    /** Where on that there's upholstery, for one that has any, as {@link com.reiko.cars.interior.Sewn} has it; and what it came in. */
    @Nullable
    private java.util.function.Supplier<int[]> hides;
    @Nullable
    private com.reiko.cars.interior.Upholstery cover;
    /** For one with other glass in it, or windows cut in it (see {@link GlassMesh}): what it was before, whose picture's at the top of its own; and what paints the rest of that. */
    @Nullable
    public final PartMesh before;
    @Nullable
    private java.util.function.Supplier<int[]> below;
    /** Which of its faces are glass, once somebody's asked {@link GlassMesh#glass}. */
    @Nullable
    volatile boolean[] glass;

    private PartMesh(String part, String model, DataInputStream in) throws IOException {
        this.name = part + "/" + model;
        this.key = name;
        this.part = part;
        this.model = model;
        this.sheetWidth = in.readUnsignedShort();
        this.sheetHeight = in.readUnsignedShort();
        int groups = in.readUnsignedByte();
        float[] corners = new float[0];
        float[] normals = new float[0];
        float[] uvs = new float[0];
        byte[] bones = new byte[0];
        byte[] flags = new byte[0];
        int faces = 0;
        boolean painted = false;
        for (int group = 0; group < groups; group++) {
            byte bone = in.readByte();
            byte flag = in.readByte();
            int count = in.readUnsignedShort();
            corners = java.util.Arrays.copyOf(corners, (faces + count) * 12);
            normals = java.util.Arrays.copyOf(normals, (faces + count) * 3);
            uvs = java.util.Arrays.copyOf(uvs, (faces + count) * 8);
            bones = java.util.Arrays.copyOf(bones, faces + count);
            flags = java.util.Arrays.copyOf(flags, faces + count);
            painted |= BONES[bone] == BODY || bone == MOVE_PAINT_IN_FILE || bone == GLOW_IN_FILE && !OWN_COLORS.contains(part);
            for (int face = faces; face < faces + count; face++) {
                bones[face] = bone;
                flags[face] = flag;
                for (int i = 0; i < 12; i++) {
                    float at = in.readShort() / 128.0F;
                    corners[face * 12 + i] = at;
                    min[i % 3] = Math.min(min[i % 3], at);
                    max[i % 3] = Math.max(max[i % 3], at);
                }
                for (int i = 0; i < 3; i++) {
                    normals[face * 3 + i] = in.readByte() / 127.0F;
                }
                for (int i = 0; i < 8; i++) {
                    uvs[face * 8 + i] = in.readUnsignedShort() / 8.0F;
                }
            }
            faces += count;
        }
        this.faces = faces;
        this.corners = corners;
        this.normals = normals;
        this.uvs = uvs;
        this.bones = bones;
        this.flags = flags;
        this.tags = null;
        this.before = null;
        this.painted = painted;
        ByteBuffer rest = ByteBuffer.wrap(in.readAllBytes());
        this.plate = rest.remaining() < 8 ? null
                : new float[] {rest.getShort() / 128.0F, rest.getShort() / 128.0F, rest.getShort() / 128.0F, rest.getShort() / 128.0F};
    }

    /** One that's {@code like} another, with its picture, but {@code made} differently. */
    private PartMesh(PartMesh like, Maker made, @Nullable float[] plate, String name) {
        this.name = name;
        this.key = name;
        this.part = like.part;
        this.model = like.model;
        this.sheetWidth = made.sheet == null ? like.sheetWidth : made.sheet[0];
        this.sheetHeight = made.sheet == null ? like.sheetHeight : made.sheet[1];
        this.before = made.sheet == null ? like.before : like;
        this.below = made.sheet == null ? like.below : made.below;
        this.faces = made.faces;
        this.corners = java.util.Arrays.copyOf(made.corners, faces * 12);
        this.normals = java.util.Arrays.copyOf(made.normals, faces * 3);
        this.uvs = java.util.Arrays.copyOf(made.uvs, faces * 8);
        this.bones = java.util.Arrays.copyOf(made.bones, faces);
        this.flags = java.util.Arrays.copyOf(made.flags, faces);
        this.tags = like.tags == null && made.sheet == null ? null : java.util.Arrays.copyOf(made.tags, faces);
        this.painted = like.painted;
        this.shape = like.shape;
        this.painter = like.painter;
        this.hides = like.hides;
        this.cover = like.cover;
        this.plate = plate;
        for (int i = 0; i < corners.length; i++) {
            min[i % 3] = Math.min(min[i % 3], corners[i]);
            max[i % 3] = Math.max(max[i % 3], corners[i]);
        }
    }

    /** One that isn't in the mod's jar, with everything there is to know about it. */
    private PartMesh(String part, String model, int sheetWidth, int sheetHeight, float[] corners, float[] normals, float[] uvs, byte[] bones, byte[] flags,
            @Nullable int[] tags, @Nullable float[] plate, java.util.function.Supplier<int[]> painter) {
        this.name = part + "/" + model;
        this.key = name;
        this.part = part;
        this.model = model;
        this.sheetWidth = sheetWidth;
        this.sheetHeight = sheetHeight;
        this.faces = bones.length;
        this.corners = corners;
        this.normals = normals;
        this.uvs = uvs;
        this.bones = bones;
        this.flags = flags;
        this.tags = tags;
        this.painter = painter;
        this.before = null;
        this.plate = plate;
        boolean painted = false;
        for (byte bone : bones) {
            painted |= BONES[bone] == BODY;
        }
        this.painted = painted;
        for (int i = 0; i < corners.length; i++) {
            min[i % 3] = Math.min(min[i % 3], corners[i]);
            max[i % 3] = Math.max(max[i % 3], corners[i]);
        }
    }

    public static PartMesh made(String part, String model, int sheetWidth, int sheetHeight, float[] corners, float[] normals, float[] uvs, byte[] bones, byte[] flags,
            java.util.function.Supplier<int[]> painter) {
        return made(part, model, sheetWidth, sheetHeight, corners, normals, uvs, bones, flags, null, painter);
    }

    /** The same, with something more to know about each face. */
    public static PartMesh made(String part, String model, int sheetWidth, int sheetHeight, float[] corners, float[] normals, float[] uvs, byte[] bones, byte[] flags,
            @Nullable int[] tags, java.util.function.Supplier<int[]> painter) {
        return made(part, model, sheetWidth, sheetHeight, corners, normals, uvs, bones, flags, tags, null, painter);
    }

    /** And with somewhere for a license plate, as {@link #plate} has it. */
    public static PartMesh made(String part, String model, int sheetWidth, int sheetHeight, float[] corners, float[] normals, float[] uvs, byte[] bones, byte[] flags,
            @Nullable int[] tags, @Nullable float[] plate, java.util.function.Supplier<int[]> painter) {
        return new PartMesh(part, model, sheetWidth, sheetHeight, corners, normals, uvs, bones, flags, tags, plate, painter);
    }

    private static final java.util.concurrent.atomic.AtomicInteger MADE = new java.util.concurrent.atomic.AtomicInteger();

    /** This one, which is {@code mesh} in another shape, with a key of its own: two that are bent differently mustn't be taken for each other. */
    PartMesh like(PartMesh mesh) {
        key = mesh.key + "%" + MADE.incrementAndGet();
        return this;
    }

    /** Which one it is, of all there are: two with the same picture that are bent differently have two. */
    public String key() {
        return key;
    }

    /** Whether it's a rim or a tire of somebody's own, whose picture isn't a file. */
    public boolean isMade() {
        return painter != null;
    }

    /** Its picture, as ABGR texels, if it's one that somebody's made; or null, if it's a file among the mod's assets. */
    @Nullable
    public int[] painted() {
        return painted(null);
    }

    /** The same, upholstered in {@code cover}; or in what it came in, if that's null. */
    @Nullable
    public int[] painted(@Nullable com.reiko.cars.interior.Upholstery cover) {
        if (painter == null) {
            return null;
        }
        return hides == null ? painter.get() : com.reiko.cars.interior.Sewn.dress(painter.get(), hides.get(), cover == null ? this.cover : cover);
    }

    /** Whether it's one somebody's made that can be covered again, and so looks like what it's covered in. */
    public boolean isUpholstered() {
        return hides != null;
    }

    /** This one, upholstered in {@code cover} wherever {@code hides} says. (Its picture's plain grey there.) */
    public PartMesh upholstered(java.util.function.Supplier<int[]> hides, com.reiko.cars.interior.Upholstery cover) {
        this.hides = hides;
        this.cover = cover;
        return this;
    }

    /** Makes a part another shape, a face at a time: its four corners, and then what's the same all over it. */
    static final class Maker {
        private final PartMesh like;
        private int faces;
        private float[] corners;
        private float[] normals;
        private float[] uvs;
        private byte[] bones;
        private byte[] flags;
        private int[] tags;
        private int corner;
        /** For one with more on its picture than it had: how big that is now, and what's below what was there. */
        @Nullable
        private int[] sheet;
        @Nullable
        private java.util.function.Supplier<int[]> below;

        Maker(PartMesh like) {
            this.like = like;
            int room = like.faces + 16;
            corners = new float[room * 12];
            normals = new float[room * 3];
            uvs = new float[room * 8];
            bones = new byte[room];
            flags = new byte[room];
            tags = new int[room];
        }

        void corner(float[] at, float u, float v) {
            if (faces == bones.length) {
                int room = faces * 2;
                corners = java.util.Arrays.copyOf(corners, room * 12);
                normals = java.util.Arrays.copyOf(normals, room * 3);
                uvs = java.util.Arrays.copyOf(uvs, room * 8);
                bones = java.util.Arrays.copyOf(bones, room);
                flags = java.util.Arrays.copyOf(flags, room);
                tags = java.util.Arrays.copyOf(tags, room);
            }
            System.arraycopy(at, 0, corners, faces * 12 + corner * 3, 3);
            uvs[faces * 8 + corner * 2] = u;
            uvs[faces * 8 + corner * 2 + 1] = v;
            corner++;
        }

        /** The part's own picture's at the top of one {@code width} by {@code height} now, and what {@code below} paints is under it. */
        void onSheet(int width, int height, java.util.function.Supplier<int[]> below) {
            this.sheet = new int[] {width, height};
            this.below = below;
        }

        /** What there is to know about the face that's just been done: see {@link PartMesh#tag}. */
        void tag(int tag) {
            tags[faces - 1] = tag;
        }

        /** Done with the four corners of one that's as face {@code face} of {@code of} is, which looked along {@code x}, {@code y}, {@code z}. */
        void face(PartMesh of, int face, float x, float y, float z) {
            tags[faces] = of.tag(face);
            face(of.bones[face], plain ? of.flags[face] & ~PLUG : of.flags[face], x, y, z);
        }

        /** Whether what's being made is a bit of a body's side that's always there, though what it's like is cut out where a counter goes. */
        boolean plain;

        /** Done with the four corners of one on {@code bone}, by its number in the files, that's looking more or less along {@code x}, {@code y}, {@code z}. */
        void face(int bone, int flag, float x, float y, float z) {
            corner = 0;
            if (faces == bones.length) {
                throw new IllegalStateException("A face with no corners");
            }
            bones[faces] = (byte) bone;
            flags[faces] = (byte) flag;
            // The way it looks now, by its corners, unless it's too thin to say.
            int i = faces * 12;
            float ax = corners[i + 6] - corners[i];
            float ay = corners[i + 7] - corners[i + 1];
            float az = corners[i + 8] - corners[i + 2];
            float bx = corners[i + 9] - corners[i + 3];
            float by = corners[i + 10] - corners[i + 4];
            float bz = corners[i + 11] - corners[i + 5];
            float nx = ay * bz - az * by;
            float ny = az * bx - ax * bz;
            float nz = ax * by - ay * bx;
            float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (length > 1.0E-4F) {
                float way = nx * x + ny * y + nz * z < 0.0F ? -length : length;
                x = nx / way;
                y = ny / way;
                z = nz / way;
            }
            normals[faces * 3] = x;
            normals[faces * 3 + 1] = y;
            normals[faces * 3 + 2] = z;
            faces++;
        }

        PartMesh make(@Nullable float[] plate) {
            return new PartMesh(like, this, plate, like.toString()).like(like);
        }

        /** The same, under a name of its own: another shape of the part has the same picture, but isn't the same. */
        PartMesh make(@Nullable float[] plate, String name) {
            return new PartMesh(like, this, plate, name);
        }
    }

    /** The part called {@code part}, as it's made for the size called {@code model} ("one" for a part that fits everything); see {@link CustomPart#shape}. */
    public static PartMesh of(String part, String model) {
        if (part.indexOf('#') > 0) {
            if (part.startsWith(com.reiko.cars.glass.LampDesign.LETTER, part.indexOf('#') + 1)) {
                return com.reiko.cars.glass.LampShapes.of(part, model);
            }
            if (part.startsWith(com.reiko.cars.brakes.BrakeDesign.LETTER, part.indexOf('#') + 1)) {
                return com.reiko.cars.brakes.BrakeShapes.of(part, model);
            }
            if (part.startsWith(com.reiko.cars.dashboard.DashDesign.LETTER, part.indexOf('#') + 1)) {
                return com.reiko.cars.dashboard.DashShapes.of(part, model);
            }
            if (part.startsWith(com.reiko.cars.bikeparts.TankDesign.LETTER, part.indexOf('#') + 1) || part.startsWith(com.reiko.cars.bikeparts.BarsDesign.LETTER, part.indexOf('#') + 1)
                    || com.reiko.cars.bikeparts.ShapedDesign.isOne(part.substring(part.indexOf('#') + 1))) {
                return com.reiko.cars.bikeparts.BikePartShapes.of(part, model);
            }
            if (part.startsWith(com.reiko.cars.headers.HeaderDesign.LETTER, part.indexOf('#') + 1)) {
                return com.reiko.cars.headers.HeaderShapes.of(part, model);
            }
            if (part.startsWith(com.reiko.cars.mufflers.MufflerDesign.LETTER, part.indexOf('#') + 1)) {
                return com.reiko.cars.mufflers.MufflerShapes.of(part, model);
            }
            if (part.startsWith(com.reiko.cars.speaker.BoxDesign.LETTER, part.indexOf('#') + 1)) {
                return com.reiko.cars.speaker.BoxShapes.of(part, model);
            }
            if (part.startsWith(com.reiko.cars.grips.GripDesign.LETTER, part.indexOf('#') + 1)) {
                return com.reiko.cars.grips.GripShapes.of(part, model);
            }
            if (part.startsWith(com.reiko.cars.seats.SeatDesign.LETTER, part.indexOf('#') + 1)) {
                return com.reiko.cars.seats.SeatShapes.of(part, model);
            }
            if (part.startsWith(com.reiko.cars.cage.CageDesign.LETTER, part.indexOf('#') + 1)) {
                return com.reiko.cars.cage.CageShapes.of(part, model);
            }
            if (part.startsWith(com.reiko.cars.casting.BlockDesign.LETTER, part.indexOf('#') + 1)) {
                com.reiko.cars.casting.BlockDesign block = com.reiko.cars.casting.BlockDesign.of(part.substring(part.indexOf('#') + 1));
                return of(com.reiko.cars.casting.BlockDesign.PART, block == null ? "one" : block.stretch().of(block.family()));
            }
            if (part.startsWith(com.reiko.cars.springs.SpringDesign.COIL, part.indexOf('#') + 1) || part.startsWith(com.reiko.cars.springs.SpringDesign.OIL, part.indexOf('#') + 1)) {
                return com.reiko.cars.springs.SpringShapes.of(part, model);
            }
            if (part.startsWith(com.reiko.cars.electric.hand.HandDesign.COILS, part.indexOf('#') + 1) || part.startsWith(com.reiko.cars.electric.hand.HandDesign.CELLS, part.indexOf('#') + 1)) {
                return com.reiko.cars.electric.hand.HandShapes.of(part, model);
            }
            if (part.startsWith(com.reiko.cars.bodykit.KitDesign.LETTER, part.indexOf('#') + 1)) {
                return com.reiko.cars.bodykit.KitShapes.of(part, model);
            }
            return com.reiko.cars.wheels.WheelShapes.of(part, model);
        }
        if (model.indexOf(Stretch.MARK) > 0) { // (on an engine that's been cast to somebody's own size)
            return stretched(part, model);
        }
        return LOADED.computeIfAbsent(part + "/" + model, key -> {
            try (DataInputStream in = new DataInputStream(new BufferedInputStream(CustomParts.open(folder() + key + ".mesh")))) {
                return new PartMesh(part, model, in);
            } catch (IOException e) {
                ReikoCars.LOGGER.error("Couldn't read the custom car part {}", key, e);
                try {
                    return new PartMesh(part, model, new DataInputStream(new java.io.ByteArrayInputStream(new byte[] {0, 1, 0, 1, 0})));
                } catch (IOException impossible) {
                    throw new java.io.UncheckedIOException(impossible);
                }
            }
        });
    }

    /** How many of those there are, before the ones that nobody's looked at lately are forgotten. */
    private static final int KEPT = 600;
    private static final Map<String, PartMesh> STRETCHED = new ConcurrentHashMap<>();

    /** The part called {@code part}, made for the size its {@code model} says before the mark, and stretched by what it says after that. */
    private static PartMesh stretched(String part, String model) {
        String key = part + "/" + model;
        PartMesh there = STRETCHED.get(key);
        if (there != null) {
            return there;
        }
        Stretch by = Stretch.in(model);
        PartMesh mesh = of(part, Stretch.plain(model));
        // (Down at its end a motorcycle's exhaust still has to meet the rest of the pipe, wherever its ports have gone.)
        boolean joins = mesh.model.startsWith("engine_") && (part.startsWith("pipes_") || part.startsWith("toy_headers"));
        Maker out = new Maker(mesh);
        for (int face = 0; face < mesh.faces; face++) {
            for (int i = 0; i < 4; i++) {
                int c = face * 12 + i * 3;
                float y = mesh.corners[c + 1];
                float share = joins ? Math.clamp((y - JOINED) / (by.axis() + 1.0F - JOINED), 0.0F, 1.0F) : 1.0F;
                out.corner(new float[] {mesh.corners[c] * (1.0F + (by.x() - 1.0F) * share), by.up(y), mesh.corners[c + 2] * (1.0F + (by.z() - 1.0F) * share)},
                        mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]);
            }
            out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
        }
        if (STRETCHED.size() > KEPT) {
            STRETCHED.clear();
        }
        PartMesh made = out.make(mesh.plate);
        PartMesh other = STRETCHED.putIfAbsent(key, made);
        return other == null ? made : other;
    }

    /** How high an engine's own pipes are where the rest of the exhaust starts. */
    private static final float JOINED = 1.0F;

    private static String folder() {
        return "/assets/" + ReikoCars.MODID + "/custom/";
    }

    @Nullable
    public com.reiko.cars.sheet.PanelShape shape() {
        return shape;
    }

    /** Where its picture is among the mod's assets. */
    public String picture() {
        return "custom/" + part + "/" + model + ".png";
    }

    /** The bone face {@code face} is on, {@link #BODY} to {@link #MOVE_PAINT}. */
    public int bone(int face) {
        return BONES[bones[face]];
    }

    /** Whatever else there is to know about face {@code face}; for a {@link #LAMP}, that's what {@link com.reiko.cars.glass.LampDesign#tag} says, and for a brake, see {@link com.reiko.cars.brakes.BrakeShapes#shines}. */
    public int tag(int face) {
        return tags == null ? 0 : tags[face];
    }

    /** The bone face {@code face} is on, by its number in the files. */
    int fileBone(int face) {
        return bones[face];
    }

    int flags(int face) {
        return flags[face];
    }

    /** What's under the picture it had {@link #before}, as wide as its whole one, as ABGR texels. */
    public int[] below() {
        return below.get();
    }

    /** Whether face {@code face} is on a piece that moves on its own. */
    public boolean moves(int face) {
        return bones[face] > GLOW_IN_FILE && bones[face] <= MOVE_PAINT_IN_FILE;
    }

    /**
     * Which of the part's own leaves face {@code face} is on, 1 or 2: what opens of it, by itself (a pair of headlights' pods; the folds
     * of a top, and its back window; a wing, and the plane of it that tips up), or 0 if it isn't on one. What they do is for {@link Leaves}.
     */
    public int leaf(int face) {
        return LEAVES[bones[face]];
    }

    /** Whether face {@code face} is only there under a closed roof. */
    public boolean isUpper(int face) {
        return bones[face] >= UP_PAINT && bones[face] < GLOW_IN_FILE || bones[face] >= UP_LEAF && bones[face] < LAMP_IN_FILE;
    }

    public boolean isDetail(int face) {
        return (flags[face] & DETAIL) != 0;
    }

    /** Whether face {@code face} is a bit of a body's side that's cut out of it where a counter goes. */
    public boolean isPlug(int face) {
        return (flags[face] & PLUG) != 0;
    }

    /** Whether a face is one of the walls, or the floor, of a room to live in: what its lamps light. */
    public boolean isIndoors(int face) {
        return (flags[face] & INDOORS) != 0;
    }

    /** Whether a face isn't there, going by whether somebody {@code lives} in the back: a floor laid over the frame, or poles for passengers. */
    public boolean isGone(int face, boolean lives) {
        return (flags[face] & (lives ? EMPTY : LIVED_IN)) != 0;
    }

    /** The middle of it, along x, y or z. */
    public float middle(int axis) {
        return (min[axis] + max[axis]) / 2.0F;
    }

    @Override
    public String toString() {
        return name;
    }
}
