package com.reiko.cars.custom;

import com.reiko.cars.ReikoCars;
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
    private static final int UP_PAINT = 5;
    private static final int GLOW_IN_FILE = 8;
    private static final int MOVE_PAINT_IN_FILE = 10;
    /** What each of the files' bones is, from the first; and which of the part's leaves it's on, 0 for none: see {@link #leaf}. */
    private static final int[] BONES = {BODY, TRIM, LIGHTS, SIGNAL_LEFT, SIGNAL_RIGHT, BODY, TRIM, LIGHTS, GLOW, MOVE, MOVE_PAINT, BODY, TRIM, LIGHTS, BODY, TRIM,
            BODY, TRIM, LIGHTS};
    private static final int[] LEAVES = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 2, 2, 1, 1, 1};
    /** What opens but is only there under a roof: a hatch. */
    private static final int UP_LEAF = 16;
    /** What glows in colors of its own, and takes no dye. */
    private static final Set<String> OWN_COLORS = Set.of("underglow_rainbow", "sub_jukebox", "amp_tube");

    private static final Map<String, PartMesh> LOADED = new ConcurrentHashMap<>();

    public final String part;
    public final String model;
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
    /** Whether each face is small enough to leave out from far away. */
    private final boolean[] details;
    /** Its smallest and largest x, y and z. */
    public final float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
    public final float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
    /** Whether any of it takes paint. */
    public final boolean painted;
    /** Where a bumper's license plate goes: how high, how far back, how wide and how tall; or null. */
    @Nullable
    public final float[] plate;

    private PartMesh(String part, String model, DataInputStream in) throws IOException {
        this.part = part;
        this.model = model;
        this.sheetWidth = in.readUnsignedShort();
        this.sheetHeight = in.readUnsignedShort();
        int groups = in.readUnsignedByte();
        float[] corners = new float[0];
        float[] normals = new float[0];
        float[] uvs = new float[0];
        byte[] bones = new byte[0];
        boolean[] details = new boolean[0];
        int faces = 0;
        boolean painted = false;
        for (int group = 0; group < groups; group++) {
            byte bone = in.readByte();
            boolean detail = in.readBoolean();
            int count = in.readUnsignedShort();
            corners = java.util.Arrays.copyOf(corners, (faces + count) * 12);
            normals = java.util.Arrays.copyOf(normals, (faces + count) * 3);
            uvs = java.util.Arrays.copyOf(uvs, (faces + count) * 8);
            bones = java.util.Arrays.copyOf(bones, faces + count);
            details = java.util.Arrays.copyOf(details, faces + count);
            painted |= BONES[bone] == BODY || bone == MOVE_PAINT_IN_FILE || bone == GLOW_IN_FILE && !OWN_COLORS.contains(part);
            for (int face = faces; face < faces + count; face++) {
                bones[face] = bone;
                details[face] = detail;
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
        this.details = details;
        this.painted = painted;
        ByteBuffer rest = ByteBuffer.wrap(in.readAllBytes());
        this.plate = rest.remaining() < 8 ? null
                : new float[] {rest.getShort() / 128.0F, rest.getShort() / 128.0F, rest.getShort() / 128.0F, rest.getShort() / 128.0F};
    }

    /** The part called {@code part}, as it's made for the size called {@code model} ("one" for a part that fits everything). */
    public static PartMesh of(String part, String model) {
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

    private static String folder() {
        return "/assets/" + ReikoCars.MODID + "/custom/";
    }

    /** Where its picture is among the mod's assets. */
    public String picture() {
        return "custom/" + part + "/" + model + ".png";
    }

    /** The bone face {@code face} is on, {@link #BODY} to {@link #MOVE_PAINT}. */
    public int bone(int face) {
        return BONES[bones[face]];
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
        return bones[face] >= UP_PAINT && bones[face] < GLOW_IN_FILE || bones[face] >= UP_LEAF;
    }

    public boolean isDetail(int face) {
        return details[face];
    }

    /** The middle of it, along x, y or z. */
    public float middle(int axis) {
        return (min[axis] + max[axis]) / 2.0F;
    }

    @Override
    public String toString() {
        return part + "/" + model;
    }
}
