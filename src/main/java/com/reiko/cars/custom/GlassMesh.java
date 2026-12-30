package com.reiko.cars.custom;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.glass.Glazing;
import com.reiko.cars.glass.Glazing.Cut;
import com.reiko.cars.glass.Glazing.Pane;
import com.reiko.cars.glass.Glazing.Side;
import com.reiko.cars.glass.PaneDesign;
import com.reiko.cars.glass.PanePaint;
import com.reiko.cars.glass.Shears;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import org.jetbrains.annotations.Nullable;

/**
 * Makes the shapes of parts somebody's put glass in (see {@link Glazing}). A window that's cut goes right through whatever there is of the part
 * there, skin and lining, and the pane's made to follow the metal round it; what's put in a window that was there already is only another
 * picture on it. That's all done on the part by itself, so a car that's been chopped has its windows bent with the rest.
 */
public final class GlassMesh {
    /** How far in from the skin a window's cut, in pixels. What's further in than that is another part of the car. */
    private static final float DEEP = 3.6F;
    /** How far off a smooth curve the metal can be where somebody wants one. */
    private static final float SMOOTH = 0.95F;
    /** How far the metal can fall away under one, a pixel for every pixel across. */
    private static final float STEEPEST = 1.9F;
    /** Set in the {@link PartMesh#tag} of all that's been put in, with which window it is above; and of what tips up. */
    private static final int OWN = 1;
    private static final int TIPS = 2;
    /** Set in the tag of what was glass already, in one that's had something put in it. */
    private static final int GLASS_BEFORE = 4;
    private static final int WHICH = 8;
    private static final int KEPT = 240;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);

    private GlassMesh() {
    }

    /** {@code mesh} with {@code glazing} in it. */
    public static PartMesh of(PartMesh mesh, Glazing glazing) {
        if (glazing.isPlain()) {
            return mesh;
        }
        String name = mesh + "~" + glazing.number;
        synchronized (MADE) {
            PartMesh made = MADE.get(name);
            if (made == null) {
                made = new Work(mesh, glazing).make(name);
                MADE.put(name, made);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return made;
        }
    }

    /** Which of the windows cut in {@code mesh} face {@code face} is part of, or -1. */
    public static int window(PartMesh mesh, int face) {
        int tag = mesh.before == null ? 0 : mesh.tag(face);
        return (tag & OWN) == 0 ? -1 : tag / WHICH;
    }

    /** Whether face {@code face} is one of the windows the part came with. */
    static boolean isGlass(PartMesh mesh, int face) {
        return mesh.before == null ? glass(mesh)[face] : (mesh.tag(face) & GLASS_BEFORE) != 0;
    }

    /** Whether face {@code face} tips up. */
    static boolean tips(PartMesh mesh, int face) {
        return mesh.before != null && (mesh.tag(face) & TIPS) != 0;
    }

    // ---------------------------------------------------------------- which faces are glass

    private static final Map<String, boolean[]> GLASS = new ConcurrentHashMap<>();
    private static final Map<String, SoftReference<int[]>> TEXELS = new ConcurrentHashMap<>();

    /** A part's own picture, as ARGB: read out of the mod, so that a server has it too. */
    private static int[] texels(PartMesh raw) {
        SoftReference<int[]> kept = TEXELS.get(raw.toString());
        int[] out = kept == null ? null : kept.get();
        if (out != null) {
            return out;
        }
        int[] painted = raw.painted();
        out = new int[raw.sheetWidth * raw.sheetHeight];
        if (painted != null) {
            for (int i = 0; i < out.length; i++) {
                out[i] = PanePaint.abgr(painted[i]);
            }
        } else {
            Arrays.fill(out, 0xFFFFFFFF);
            try (InputStream in = CustomParts.open("/assets/" + ReikoCars.MODID + "/" + raw.picture())) {
                BufferedImage image = ImageIO.read(in);
                image.getRGB(0, 0, Math.min(raw.sheetWidth, image.getWidth()), Math.min(raw.sheetHeight, image.getHeight()), out, 0, raw.sheetWidth);
            } catch (IOException | RuntimeException e) {
                ReikoCars.LOGGER.warn("Couldn't read the custom car part's picture {}", raw.picture(), e);
            }
        }
        TEXELS.put(raw.toString(), new SoftReference<>(out));
        return out;
    }

    private static int texel(PartMesh raw, int[] texels, float u, float v) {
        return texels[Math.clamp((int) v, 0, raw.sheetHeight - 1) * raw.sheetWidth + Math.clamp((int) u, 0, raw.sheetWidth - 1)];
    }

    /** Whether there's anything of {@code mesh}'s at ({@code u}, {@code v}) of its picture: what's round a window has a hole in it, more often than not. */
    static boolean isThere(PartMesh mesh, float u, float v) {
        PartMesh raw = raw(mesh);
        return v >= raw.sheetHeight || texel(raw, texels(raw), u, v) >>> 24 > 0;
    }

    /** Which of its faces are glass, for a part as it came: the ones with a picture that can be seen through. */
    public static boolean[] glass(PartMesh mesh) {
        PartMesh raw = raw(mesh);
        return GLASS.computeIfAbsent(raw.toString(), key -> {
            boolean[] out = new boolean[raw.faces];
            int[] texels = texels(raw);
            for (int face = 0; face < raw.faces; face++) {
                int clear = 0;
                for (int k = 0; k < 9; k++) {
                    float a = (k % 3 + 0.5F) / 3.0F;
                    float b = (k / 3 + 0.5F) / 3.0F;
                    float u = 0.0F;
                    float v = 0.0F;
                    for (int c = 0; c < 4; c++) {
                        float share = (c == 0 || c == 3 ? 1.0F - a : a) * (c < 2 ? 1.0F - b : b);
                        u += raw.uvs[face * 8 + c * 2] * share;
                        v += raw.uvs[face * 8 + c * 2 + 1] * share;
                    }
                    int alpha = texel(raw, texels, u, v) >>> 24;
                    clear += alpha > 0 && alpha < 255 ? 1 : 0;
                }
                out[face] = clear >= 5;
            }
            return out;
        });
    }

    // ---------------------------------------------------------------- where a window goes

    /** The metal under a window: a curve as near to it as makes no odds. {@code no} says why there can't be one there, if there can't. */
    private static final class Ground {
        final Side side;
        final boolean flip;
        /** The middle of the window, along the two axes of its sheet; and what's to its right and down from there, on that. */
        final float x;
        final float y;
        final float rx;
        final float ry;
        final float dx;
        final float dy;
        final float[] curve = new float[6];
        int bone;
        @Nullable
        String no;

        Ground(PartMesh mesh, Side side, boolean flip, float x, float y, int turn) {
            this.side = side;
            this.flip = flip;
            this.x = x;
            this.y = y;
            double over = turn * Math.PI / 4.0;
            float cos = (float) Math.cos(over);
            float sin = (float) Math.sin(over);
            // (On the sheet, x is to the right for somebody looking at it from outside, and y is down.)
            this.rx = cos;
            this.ry = sin;
            this.dx = -sin;
            this.dy = cos;
        }

        /** Where a point of the part is: across the window from its middle, down from there, and how far out. */
        float[] on(float[] at, int i) {
            float px = at[i + side.rightAxis()] * side.rightWay() * (flip ? -1.0F : 1.0F) - x;
            float py = at[i + side.downAxis()] * side.downWay() - y;
            return new float[] {px * rx + py * ry, px * dx + py * dy, at[i + side.axis] * side.way};
        }

        /** And back again. */
        float[] off(float s, float t, float out) {
            float[] at = new float[3];
            at[side.rightAxis()] = (s * rx + t * dx + x) * side.rightWay() * (flip ? -1.0F : 1.0F);
            at[side.downAxis()] = (s * ry + t * dy + y) * side.downWay();
            at[side.axis] = out * side.way;
            return at;
        }

        /** A direction of the window's, as the part has it. */
        float[] way(float s, float t, float out) {
            float[] at = new float[3];
            at[side.rightAxis()] = (s * rx + t * dx) * side.rightWay() * (flip ? -1.0F : 1.0F);
            at[side.downAxis()] = (s * ry + t * dy) * side.downWay();
            at[side.axis] = out * side.way;
            return at;
        }

        float level(float s, float t) {
            return curve[0] + curve[1] * s + curve[2] * t + curve[3] * s * s + curve[4] * s * t + curve[5] * t * t;
        }
    }

    /** What's between a part's edges at {@code share} thousandths, along the axis to a window's right or down from it. */
    private static float place(PartMesh mesh, int axis, int way, int share) {
        float at = mesh.min[axis] + (mesh.max[axis] - mesh.min[axis]) * share / Cut.FULL;
        return at * way;
    }

    private static Ground ground(PartMesh mesh, Cut cut) {
        Side side = cut.side();
        boolean flip = cut.pane().flip();
        return new Ground(mesh, side, flip, place(raw(mesh), side.rightAxis(), side.rightWay() * (flip ? -1 : 1), cut.across()),
                place(raw(mesh), side.downAxis(), side.downWay(), cut.along()), cut.turn());
    }

    private static PartMesh raw(PartMesh mesh) {
        return mesh.before == null ? mesh : mesh.before;
    }

    /** A cut for {@code pane} in {@code mesh} with its middle at {@code at}, one of the part's own points. */
    public static Cut cut(PartMesh mesh, Pane pane, Side side, float[] at, int turn) {
        PartMesh raw = raw(mesh);
        int[] share = new int[2];
        for (int i = 0; i < 2; i++) {
            int axis = i == 0 ? side.rightAxis() : side.downAxis();
            share[i] = Math.round((at[axis] - raw.min[axis]) / Math.max(0.01F, raw.max[axis] - raw.min[axis]) * Cut.FULL);
        }
        return new Cut(pane, side, share[0], share[1], turn);
    }

    /** Why {@code cut} can't be made in {@code mesh} (which may have some in it already), as the end of a translation key; or null if it can. */
    @Nullable
    public static String refusal(PartMesh mesh, Cut cut) {
        return survey(mesh, cut, true).no;
    }

    /** The line round where {@code cut} would be in {@code mesh}, each point of it one of the part's own. */
    public static float[][] line(PartMesh mesh, Cut cut) {
        Ground ground = survey(mesh, cut, true);
        PaneDesign design = cut.pane().design();
        float[][] line = design.outline.line();
        float[][] out = new float[line.length][];
        for (int i = 0; i < line.length; i++) {
            float s = (line[i][0] - 0.5F) * design.wide;
            float t = (line[i][1] - 0.5F) * design.tall;
            out[i] = ground.off(s, t, ground.level(s, t) + 0.12F);
        }
        return out;
    }

    /** The pane itself there, four corners at a time: each of the part's own points, and then its place on the pane. */
    public static float[][] sheet(PartMesh mesh, Cut cut) {
        Ground ground = survey(mesh, cut, true);
        PaneDesign design = cut.pane().design();
        float[][] line = design.outline.line();
        float[][] edge = new float[line.length][];
        for (int i = 0; i < line.length; i++) {
            edge[i] = new float[] {(line[i][0] - 0.5F) * design.wide, (line[i][1] - 0.5F) * design.tall};
        }
        Shears shears = new Shears(edge);
        List<float[]> out = new ArrayList<>();
        int n = 4;
        for (int i = 0; i < n * n; i++) {
            float x0 = ((float) (i % n) / n - 0.5F) * design.wide;
            float y0 = ((float) (i / n) / n - 0.5F) * design.tall;
            float x1 = x0 + (float) design.wide / n;
            float y1 = y0 + (float) design.tall / n;
            List<List<float[]>> pieces = new ArrayList<>();
            shears.cut(List.of(new float[] {x0, y0}, new float[] {x1, y0}, new float[] {x1, y1}, new float[] {x0, y1}), pieces, null);
            for (List<float[]> piece : pieces) {
                int last = piece.size() - 1;
                for (int k = 1; k < last; k += 2) {
                    for (int c : new int[] {0, k, k + 1, Math.min(k + 2, last)}) {
                        float[] at = piece.get(c);
                        float[] on = ground.off(at[0], at[1], ground.level(at[0], at[1]) + 0.1F);
                        out.add(new float[] {on[0], on[1], on[2], at[0] / design.wide + 0.5F, at[1] / design.tall + 0.5F});
                    }
                }
            }
        }
        return out.toArray(float[][]::new);
    }

    /** Whether face {@code face}'s a bit of the skin a window can be cut in, seen from {@code side}. */
    private static boolean isSkin(PartMesh mesh, int face, Side side) {
        int bone = mesh.bone(face);
        return (bone == PartMesh.BODY || bone == PartMesh.MOVE_PAINT) && window(mesh, face) < 0 && mesh.normals[face * 3 + side.axis] * side.way > 0.3F;
    }

    /** Goes over the metal where {@code cut} would be. {@code strict}: whether it all has to be there. */
    private static Ground survey(PartMesh mesh, Cut cut, boolean strict) {
        Ground ground = ground(mesh, cut);
        PaneDesign design = cut.pane().design();
        float w = design.wide / 2.0F;
        float h = design.tall / 2.0F;
        // What's near it of the skin: four corners each, as the window has them.
        List<float[]> skin = new ArrayList<>();
        List<Integer> bones = new ArrayList<>();
        PartMesh raw = raw(mesh);
        int[] texels = texels(raw);
        for (int face = 0; face < mesh.faces; face++) {
            if (!isSkin(mesh, face, cut.side())) {
                continue;
            }
            float[] four = new float[20]; // (and then where each is in the picture)
            float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
            for (int c = 0; c < 4; c++) {
                float[] at = ground.on(mesh.corners, face * 12 + c * 3);
                System.arraycopy(at, 0, four, c * 3, 3);
                System.arraycopy(mesh.uvs, face * 8 + c * 2, four, 12 + c * 2, 2);
                box[0] = Math.min(box[0], at[0]);
                box[1] = Math.min(box[1], at[1]);
                box[2] = Math.max(box[2], at[0]);
                box[3] = Math.max(box[3], at[1]);
            }
            if (box[2] > -w - 1.0F && box[0] < w + 1.0F && box[3] > -h - 1.0F && box[1] < h + 1.0F) {
                skin.add(four);
                bones.add(mesh.fileBone(face));
            }
        }
        List<float[]> found = new ArrayList<>();
        int asked = 0;
        int[] bone = {0};
        for (float[] at : design.outline.line()) {
            asked++;
            float s = (at[0] - 0.5F) * design.wide;
            float t = (at[1] - 0.5F) * design.tall;
            float level = height(raw, texels, skin, bones, s, t, bone);
            if (level != -Float.MAX_VALUE) {
                found.add(new float[] {s, t, level});
            }
        }
        for (int i = 0; i < 121; i++) {
            float u = (i % 11 + 0.5F) / 11.0F;
            float v = (i / 11 + 0.5F) / 11.0F;
            if (design.outline.holds(u, v)) {
                asked++;
                float s = (u - 0.5F) * design.wide;
                float t = (v - 0.5F) * design.tall;
                float level = height(raw, texels, skin, bones, s, t, bone);
                if (level != -Float.MAX_VALUE) {
                    found.add(new float[] {s, t, level});
                }
            }
        }
        ground.bone = bone[0];
        if (found.size() < (strict ? asked : asked * 0.6F) || found.size() < 6) {
            ground.no = found.size() < asked * 0.3F ? "no_metal" : "off_edge";
            fit(ground, found, w, h);
            return ground;
        }
        fit(ground, found, w, h);
        float worst = 0.0F;
        for (float[] at : found) {
            worst = Math.max(worst, Math.abs(ground.level(at[0], at[1]) - at[2]));
        }
        if (strict && worst > SMOOTH) {
            ground.no = "bent";
        } else if (strict && Math.hypot(ground.curve[1], ground.curve[2]) > STEEPEST) {
            ground.no = "steep";
        }
        return ground;
    }

    /** How far out the skin is at ({@code s}, {@code t}), and which bone it's on. */
    private static float height(PartMesh raw, int[] texels, List<float[]> skin, List<Integer> bones, float s, float t, int[] bone) {
        float best = -Float.MAX_VALUE;
        for (int i = 0; i < skin.size(); i++) {
            float[] four = skin.get(i);
            float level = Math.max(over(raw, texels, four, 1, 2, s, t), over(raw, texels, four, 2, 3, s, t));
            if (level > best) {
                best = level;
                bone[0] = bones.get(i);
            }
        }
        return best;
    }

    /** The same, for the half of a face with corners 0, {@code b} and {@code c}. Where there's a hole in its picture, it isn't there. */
    private static float over(PartMesh raw, int[] texels, float[] at, int b, int c, float s, float t) {
        int i = b * 3;
        int j = c * 3;
        float whole = (at[i] - at[0]) * (at[j + 1] - at[1]) - (at[j] - at[0]) * (at[i + 1] - at[1]);
        if (Math.abs(whole) < 1.0E-5F) {
            return -Float.MAX_VALUE;
        }
        float v = ((s - at[0]) * (at[j + 1] - at[1]) - (at[j] - at[0]) * (t - at[1])) / whole;
        float w = ((at[i] - at[0]) * (t - at[1]) - (s - at[0]) * (at[i + 1] - at[1])) / whole;
        if (v < -1.0E-3F || w < -1.0E-3F || v + w > 1.001F) {
            return -Float.MAX_VALUE;
        }
        float down = at[13] + v * (at[13 + b * 2] - at[13]) + w * (at[13 + c * 2] - at[13]);
        if (down < raw.sheetHeight && texel(raw, texels, at[12] + v * (at[12 + b * 2] - at[12]) + w * (at[12 + c * 2] - at[12]), down) >>> 24 == 0) {
            return -Float.MAX_VALUE;
        }
        return at[2] + v * (at[i + 2] - at[2]) + w * (at[j + 2] - at[2]);
    }

    /** The smoothest curve that comes near all of {@code found}: least squares, with a little weight on being flat, in case there's not enough to go on. */
    private static void fit(Ground ground, List<float[]> found, float w, float h) {
        if (found.isEmpty()) {
            return;
        }
        double[][] sums = new double[6][7];
        double size = Math.max(w, h);
        for (float[] at : found) {
            double s = at[0] / size;
            double t = at[1] / size;
            double[] each = {1.0, s, t, s * s, s * t, t * t};
            for (int i = 0; i < 6; i++) {
                for (int j = 0; j < 6; j++) {
                    sums[i][j] += each[i] * each[j];
                }
                sums[i][6] += each[i] * at[2];
            }
        }
        for (int i = 1; i < 6; i++) {
            sums[i][i] += 1.0E-3 * found.size();
        }
        for (int i = 0; i < 6; i++) {
            int best = i;
            for (int j = i + 1; j < 6; j++) {
                best = Math.abs(sums[j][i]) > Math.abs(sums[best][i]) ? j : best;
            }
            double[] row = sums[best];
            sums[best] = sums[i];
            sums[i] = row;
            if (Math.abs(row[i]) < 1.0E-9) {
                continue;
            }
            for (int j = 0; j < 6; j++) {
                if (j != i) {
                    double by = sums[j][i] / row[i];
                    for (int k = i; k < 7; k++) {
                        sums[j][k] -= by * row[k];
                    }
                }
            }
        }
        for (int i = 0; i < 6; i++) {
            double value = Math.abs(sums[i][i]) < 1.0E-9 ? 0.0 : sums[i][6] / sums[i][i];
            ground.curve[i] = (float) (value / (i == 0 ? 1.0 : i < 3 ? size : size * size));
        }
    }

    // ---------------------------------------------------------------- making one

    /** One of the little pictures that go under the part's own. */
    private static final class Patch {
        final int width;
        final int height;
        final Supplier<int[]> painter;
        int left;
        int top;

        Patch(int width, int height, Supplier<int[]> painter) {
            this.width = width;
            this.height = height;
            this.painter = painter;
        }
    }

    /** A face on its way: its corners, each x, y, z and then its place in {@code patch}, or in the part's own picture for null; and which way it looks, more or less. */
    private record Face(int bone, int flags, int tag, @Nullable Patch patch, List<float[]> corners, float[] way) {
    }

    private static final class Work {
        private final PartMesh mesh;
        private final Glazing glazing;
        private List<Face> faces = new ArrayList<>();
        private final Map<String, Patch> patches = new LinkedHashMap<>();

        Work(PartMesh mesh, Glazing glazing) {
            this.mesh = mesh;
            this.glazing = glazing;
        }

        PartMesh make(String name) {
            boolean[] glass = GlassMesh.glass(mesh);
            for (int face = 0; face < mesh.faces; face++) {
                List<float[]> corners = new ArrayList<>(4);
                for (int c = 0; c < 4; c++) {
                    int i = face * 12 + c * 3;
                    corners.add(new float[] {mesh.corners[i], mesh.corners[i + 1], mesh.corners[i + 2], mesh.uvs[face * 8 + c * 2], mesh.uvs[face * 8 + c * 2 + 1]});
                }
                faces.add(new Face(mesh.fileBone(face), mesh.flags(face), glass[face] ? GLASS_BEFORE : 0, null, corners, new float[] {mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]}));
            }
            if (glazing.glass != null) {
                reglaze(glazing.glass);
            }
            // (Each is measured up on the part as it came: they never overlap, unless it's on a car it wasn't cut for.)
            for (int i = 0; i < glazing.cuts.size(); i++) {
                Ground ground = survey(mesh, glazing.cuts.get(i), false);
                if (ground.no == null) {
                    window(ground, glazing.cuts.get(i), i);
                }
            }
            return finish(name);
        }

        private PartMesh finish(String name) {
            int wide = mesh.sheetWidth;
            for (Patch patch : patches.values()) {
                wide = Math.max(wide, patch.width + 2);
            }
            int width = wide;
            int x = 0;
            int y = 0;
            int row = 0;
            for (Patch patch : patches.values()) {
                if (x + patch.width + 2 > width) {
                    x = 0;
                    y += row;
                    row = 0;
                }
                patch.left = x + 1;
                patch.top = y + 1;
                x += patch.width + 2;
                row = Math.max(row, patch.height + 2);
            }
            int below = y + row;
            List<Patch> all = List.copyOf(patches.values());
            PartMesh.Maker out = new PartMesh.Maker(mesh);
            out.onSheet(width, mesh.sheetHeight + below, () -> paint(all, width, below));
            for (Face face : faces) {
                float u = face.patch == null ? 0.0F : face.patch.left;
                float v = face.patch == null ? 0.0F : face.patch.top + mesh.sheetHeight;
                int n = face.corners.size();
                for (int i = 1; i + 1 < n; i += 2) {
                    int[] at = {0, i, i + 1, Math.min(i + 2, n - 1)};
                    for (int c : at) {
                        float[] corner = face.corners.get(c);
                        out.corner(corner, corner[3] + u, corner[4] + v);
                    }
                    out.face(face.bone, face.flags, face.way[0], face.way[1], face.way[2]);
                    out.tag(face.tag);
                }
            }
            return out.make(mesh.plate, name);
        }

        private static int[] paint(List<Patch> patches, int width, int height) {
            int[] out = new int[width * height];
            for (Patch patch : patches) {
                int[] own = patch.painter.get();
                for (int y = -1; y <= patch.height; y++) {
                    for (int x = -1; x <= patch.width; x++) {
                        out[(patch.top + y) * width + patch.left + x] = own[Math.clamp(y, 0, patch.height - 1) * patch.width + Math.clamp(x, 0, patch.width - 1)];
                    }
                }
            }
            return out;
        }

        /** Every face a bit of glass that's all one, by the corners they share. */
        private List<List<Face>> panes() {
            boolean[] glass = GlassMesh.glass(mesh);
            Map<Long, Integer> corners = new HashMap<>();
            int[] group = new int[mesh.faces];
            Arrays.setAll(group, i -> i);
            for (int face = 0; face < mesh.faces; face++) {
                for (int c = 0; c < 4 && glass[face]; c++) {
                    long key = 0L;
                    for (int k = 0; k < 3; k++) {
                        key = key * 100_003L + Math.round(mesh.corners[face * 12 + c * 3 + k] * 12.0F);
                    }
                    Integer other = corners.putIfAbsent(key, face);
                    if (other != null) {
                        group[root(group, face)] = root(group, other);
                    }
                }
            }
            Map<Integer, List<Face>> out = new LinkedHashMap<>();
            for (int face = 0; face < mesh.faces; face++) {
                if (glass[face]) {
                    out.computeIfAbsent(root(group, face), key -> new ArrayList<>()).add(faces.get(face));
                }
            }
            return List.copyOf(out.values());
        }

        private static int root(int[] group, int face) {
            while (group[face] != face) {
                face = group[face] = group[group[face]];
            }
            return face;
        }

        /** Puts another glass in every window it came with. */
        private void reglaze(Pane pane) {
            Map<Face, Face> instead = new java.util.IdentityHashMap<>();
            int count = 0;
            for (List<Face> window : panes()) {
                float[] way = new float[3];
                float[] middle = new float[3];
                for (Face face : window) {
                    float size = size(face.corners);
                    for (int k = 0; k < 3; k++) {
                        way[k] += face.way[k] * size;
                        middle[k] += (face.corners.get(0)[k] + face.corners.get(2)[k]) / 2.0F / window.size();
                    }
                }
                // (One with two sides looks both ways: then it's out from the middle of the part.)
                float total = 0.0F;
                for (Face face : window) {
                    total += size(face.corners);
                }
                if (Math.sqrt(way[0] * way[0] + way[1] * way[1] + way[2] * way[2]) < total * 0.3F) {
                    float[] flat = window.getFirst().way;
                    float out = 0.0F;
                    for (int k = 0; k < 3; k++) {
                        out += flat[k] * (middle[k] - mesh.middle(k));
                    }
                    for (int k = 0; k < 3; k++) {
                        way[k] = out < 0.0F ? -flat[k] : flat[k];
                    }
                }
                Side side = Side.of(way[0], way[1], way[2]);
                Ground ground = new Ground(mesh, side == null ? Side.TOP : side, pane.flip(), 0.0F, 0.0F, 0);
                float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
                for (Face face : window) {
                    for (float[] corner : face.corners) {
                        float[] at = ground.on(corner, 0);
                        box[0] = Math.min(box[0], at[0]);
                        box[1] = Math.min(box[1], at[1]);
                        box[2] = Math.max(box[2], at[0]);
                        box[3] = Math.max(box[3], at[1]);
                    }
                }
                float wide = Math.max(0.5F, box[2] - box[0]);
                float tall = Math.max(0.5F, box[3] - box[1]);
                for (Face face : window) {
                    // (Its picture's as fine as it was, and what's painted on it round the edge stays: only the glass is another.)
                    float[] in = {Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
                    float[][] at = new float[4][];
                    for (int c = 0; c < 4; c++) {
                        float[] corner = face.corners.get(c);
                        float[] on = ground.on(corner, 0);
                        at[c] = new float[] {corner[3], corner[4], (on[0] - box[0]) / wide, (on[1] - box[1]) / tall};
                        in[0] = Math.min(in[0], corner[3]);
                        in[1] = Math.min(in[1], corner[4]);
                        in[2] = Math.max(in[2], corner[3]);
                        in[3] = Math.max(in[3], corner[4]);
                    }
                    int left = Math.clamp((int) Math.floor(in[0]), 0, mesh.sheetWidth - 1);
                    int top = Math.clamp((int) Math.floor(in[1]), 0, mesh.sheetHeight - 1);
                    int w = Math.clamp((int) Math.ceil(in[2]) - left, 1, mesh.sheetWidth - left);
                    int h = Math.clamp((int) Math.ceil(in[3]) - top, 1, mesh.sheetHeight - top);
                    Patch patch = new Patch(w, h, () -> {
                        int[] texels = texels(mesh);
                        PanePaint.Sheet sheet = new PanePaint.Sheet(pane.design(), wide, tall, false, pane.craft().level());
                        int[] out = new int[w * h];
                        for (int i = 0; i < out.length; i++) {
                            int x = i % w;
                            int y = i / w;
                            int was = texels[(top + y) * mesh.sheetWidth + left + x];
                            if (was >>> 24 == 0 || was >>> 24 == 255) {
                                out[i] = PanePaint.abgr(was);
                                continue;
                            }
                            float[] place = place(at, left + x + 0.5F, top + y + 0.5F);
                            out[i] = PanePaint.abgr(sheet.at(x, y, Math.clamp(place[0], 0.0F, 0.9999F), Math.clamp(place[1], 0.0F, 0.9999F)));
                        }
                        return out;
                    });
                    patches.put("window" + count++, patch);
                    instead.put(face, new Face(face.bone, face.flags, face.tag, patch,
                            face.corners.stream().map(corner -> new float[] {corner[0], corner[1], corner[2], corner[3] - left, corner[4] - top}).toList(), face.way));
                }
            }
            faces.replaceAll(face -> instead.getOrDefault(face, face));
        }

        /** Where on the window ({@code u}, {@code v}) of a face's picture is, going by its corners: each has its place in the picture, and then on the window. */
        private static float[] place(float[][] at, float u, float v) {
            float[] best = {0.5F, 0.5F};
            float least = Float.MAX_VALUE;
            for (int i = 1; i < 3; i++) {
                float[] a = at[0];
                float[] b = at[i];
                float[] c = at[i + 1];
                float whole = (b[0] - a[0]) * (c[1] - a[1]) - (c[0] - a[0]) * (b[1] - a[1]);
                if (Math.abs(whole) < 1.0E-4F) {
                    continue;
                }
                float p = ((u - a[0]) * (c[1] - a[1]) - (c[0] - a[0]) * (v - a[1])) / whole;
                float q = ((b[0] - a[0]) * (v - a[1]) - (u - a[0]) * (b[1] - a[1])) / whole;
                float off = Math.max(Math.max(-p, -q), p + q - 1.0F);
                if (off < least) {
                    least = off;
                    best = new float[] {a[2] + p * (b[2] - a[2]) + q * (c[2] - a[2]), a[3] + p * (b[3] - a[3]) + q * (c[3] - a[3])};
                }
            }
            return best;
        }

        private static float size(List<float[]> corners) {
            float[] a = corners.get(0);
            float[] b = corners.get(1);
            float[] c = corners.get(2);
            float[] d = corners.get(3);
            float[] p = {c[0] - a[0], c[1] - a[1], c[2] - a[2]};
            float[] q = {d[0] - b[0], d[1] - b[1], d[2] - b[2]};
            return (float) Math.sqrt(sq(p[1] * q[2] - p[2] * q[1]) + sq(p[2] * q[0] - p[0] * q[2]) + sq(p[0] * q[1] - p[1] * q[0])) / 2.0F;
        }

        private static float sq(float n) {
            return n * n;
        }

        /** Cuts {@code cut} out of the metal, and puts its pane in. */
        private void window(Ground ground, Cut cut, int which) {
            PaneDesign design = cut.pane().design();
            float[][] line = design.outline.line();
            float[][] edge = new float[line.length][];
            for (int i = 0; i < line.length; i++) {
                edge[i] = new float[] {(line[i][0] - 0.5F) * design.wide, (line[i][1] - 0.5F) * design.tall};
            }
            Shears shears = new Shears(edge);
            List<Face> left = new ArrayList<>();
            float deep = 0.5F;
            for (Face face : faces) {
                List<float[]> on = new ArrayList<>(face.corners.size());
                for (float[] corner : face.corners) {
                    float[] at = ground.on(corner, 0);
                    on.add(new float[] {at[0], at[1], at[2], corner[0], corner[1], corner[2], corner[3], corner[4]});
                }
                float[] box = Shears.box(on);
                if ((face.tag & OWN) != 0 || box[2] <= shears.left || box[0] >= shears.right || box[3] <= shears.top || box[1] >= shears.bottom || on.stream().allMatch(at -> depth(ground, at) > DEEP)) {
                    left.add(face);
                    continue;
                }
                List<List<float[]>> in = new ArrayList<>();
                List<List<float[]>> out = new ArrayList<>();
                if (box[2] - box[0] < 0.02F || box[3] - box[1] < 0.02F) { // (edge on: it's either in the way or it isn't)
                    boolean inside = design.outline.holds(((box[0] + box[2]) / 2.0F) / design.wide + 0.5F, ((box[1] + box[3]) / 2.0F) / design.tall + 0.5F);
                    (inside ? in : out).add(on);
                } else {
                    shears.cut(on, in, out);
                }
                for (List<float[]> piece : in) {
                    float mean = 0.0F;
                    for (float[] at : piece) {
                        mean += depth(ground, at) / piece.size();
                    }
                    if (mean > DEEP) {
                        out.add(piece);
                    } else {
                        deep = Math.max(deep, mean + 0.12F);
                    }
                }
                if (in.isEmpty() || out.size() == 1 && out.getFirst() == on) {
                    left.add(face);
                    continue;
                }
                for (List<float[]> piece : out) {
                    left.add(new Face(face.bone, face.flags, face.tag, face.patch, piece.stream().map(at -> Arrays.copyOfRange(at, 3, 8)).toList(), face.way));
                }
            }
            faces = left;
            int tag = OWN | which * WHICH;
            int paint = ground.bone;
            // (Its trim's on whatever goes with that: a door that folds, or what's only there under a roof.)
            int rest = switch (paint) {
                case 0 -> 1;
                case 5 -> 6;
                case 10 -> 9;
                case 11 -> 12;
                case 14 -> 15;
                case 16 -> 17;
                default -> 1;
            };
            boolean tips = design.opens && cut.side() == Side.TOP;
            glass(ground, cut, shears, tag | (tips ? TIPS : 0), rest);
            round(ground, design, edge, tag, paint, rest, deep, tips);
        }

        private static float depth(Ground ground, float[] at) {
            return ground.level(at[0], at[1]) - at[2];
        }

        /** How far under the metal's own level the glass is. */
        private static final float SUNK = 0.06F;

        private void glass(Ground ground, Cut cut, Shears shears, int tag, int bone) {
            PaneDesign design = cut.pane().design();
            int w = Math.max(2, Math.round(design.wide * PanePaint.FINE));
            int h = Math.max(2, Math.round(design.tall * PanePaint.FINE));
            Patch patch = patches.computeIfAbsent("pane" + design.code() + cut.pane().craft().level(),
                    key -> new Patch(w, h, () -> PanePaint.sheet(design, w, h, design.wide, design.tall, true, cut.pane().craft().level())));
            float half = Math.min(design.wide, design.tall) * 0.45F;
            float high = design.bulge * 0.27F * Math.min(3.0F, half);
            int across = high > 0.0F ? Math.clamp(design.wide, 6, 14) : steps(ground.curve[3], design.wide);
            int down = high > 0.0F ? Math.clamp(design.tall, 6, 14) : steps(ground.curve[5], design.tall);
            if (Math.abs(ground.curve[4]) * design.wide * design.tall > 0.4F) {
                across = Math.max(across, 4);
                down = Math.max(down, 4);
            }
            float left = -design.wide / 2.0F;
            float top = -design.tall / 2.0F;
            for (int j = 0; j < down; j++) {
                for (int i = 0; i < across; i++) {
                    float x0 = left + (float) design.wide * i / across;
                    float x1 = left + (float) design.wide * (i + 1) / across;
                    float y0 = top + (float) design.tall * j / down;
                    float y1 = top + (float) design.tall * (j + 1) / down;
                    List<List<float[]>> pieces = new ArrayList<>();
                    shears.cut(List.of(new float[] {x0, y0}, new float[] {x1, y0}, new float[] {x1, y1}, new float[] {x0, y1}), pieces, null);
                    for (List<float[]> piece : pieces) {
                        faces.add(new Face(bone, 0, tag, patch, piece.stream().map(at -> {
                            float u = at[0] / design.wide + 0.5F;
                            float v = at[1] / design.tall + 0.5F;
                            float in = high <= 0.0F ? 0.0F : 1.0F - Math.min(1.0F, design.outline.toEdge(u, v, design.wide, design.tall) / half);
                            float[] on = ground.off(at[0], at[1], ground.level(at[0], at[1]) - SUNK + high * (float) Math.sqrt(Math.max(0.0F, 1.0F - in * in)));
                            return new float[] {on[0], on[1], on[2], u * w, v * h};
                        }).toList(), ground.way(0.0F, 0.0F, 1.0F)));
                    }
                }
            }
        }

        /** Into how many a pane has to go to look as bent as it is. */
        private static int steps(float curve, int wide) {
            return Math.clamp((int) Math.ceil(Math.sqrt(Math.abs(curve) * wide * wide / 4.0F / 0.09F)), 1, 10);
        }

        /** What goes round it: up from the metal, over, and down through it. */
        private void round(Ground ground, PaneDesign design, float[][] line, int tag, int paint, int rest, float deep, boolean tips) {
            Patch patch = patches.computeIfAbsent("trim" + design.trim, key -> new Patch(PanePaint.TRIM_LONG, PanePaint.TRIM_WIDE, () -> PanePaint.trim(design.trim)));
            Patch dark = patches.computeIfAbsent("edge", key -> new Patch(2, 2, () -> new int[] {PanePaint.EDGE, PanePaint.EDGE, PanePaint.EDGE, PanePaint.EDGE}));
            float wide = switch (design.trim) {
                case FLUSH -> 0.16F;
                case RUBBER -> 0.34F;
                case RIVETS -> 0.95F;
                default -> 0.52F;
            };
            float high = switch (design.trim) {
                case FLUSH -> 0.05F;
                case RUBBER, RIVETS -> 0.16F;
                default -> 0.26F;
            };
            float lap = design.trim == PaneDesign.Trim.FLUSH ? 0.1F : 0.16F; // (over the glass)
            float[][] outer = grown(line, wide);
            float[][] middle = grown(line, wide - Math.min(0.2F, wide * 0.4F));
            float[][] inner = grown(line, -lap);
            int bone = design.trim == PaneDesign.Trim.BODY ? paint : rest;
            float along = 0.0F;
            int n = line.length;
            for (int i = 0; i < n; i++) {
                int j = (i + 1) % n;
                float ex = line[j][0] - line[i][0];
                float ey = line[j][1] - line[i][1];
                float length = (float) Math.hypot(ex, ey);
                float u = along % 12.0F;
                float w = Math.min(12.0F, length * PanePaint.FINE);
                along += w;
                strip(ground, bone, tag, patch, outer, -0.55F, middle, high, i, j, u, u + w, 0.0F, 3.0F, ground.way(ey, -ex, length * 0.5F));
                strip(ground, bone, tag, patch, middle, high, inner, high, i, j, u, u + w, 3.0F, 8.0F, ground.way(0.0F, 0.0F, 1.0F));
                strip(ground, rest, tag, dark, inner, high, inner, -SUNK - 0.1F, i, j, 0.0F, 2.0F, 0.0F, 2.0F, ground.way(-ey, ex, 0.0F));
                // What's behind the glass: the hole's own edge, through to the inside, and a lip round that.
                strip(ground, rest, tag, dark, line, 0.0F, line, -deep, i, j, 0.0F, 2.0F, 0.0F, 2.0F, ground.way(-ey, ex, 0.0F));
                strip(ground, rest, tag, dark, line, -deep, outer, -deep, i, j, 0.0F, 2.0F, 0.0F, 2.0F, ground.way(0.0F, 0.0F, -1.0F));
                if (tips) { // (a frame of its own, that goes up with it)
                    strip(ground, rest, tag | TIPS, dark, line, -SUNK, line, -SUNK - 0.4F, i, j, 0.0F, 2.0F, 0.0F, 2.0F, ground.way(ey, -ex, 0.0F));
                    strip(ground, rest, tag | TIPS, dark, line, -SUNK - 0.4F, grown(line, -0.45F), -SUNK - 0.4F, i, j, 0.0F, 2.0F, 0.0F, 2.0F, ground.way(0.0F, 0.0F, -1.0F));
                }
            }
        }

        private void strip(Ground ground, int bone, int tag, Patch patch, float[][] from, float high, float[][] to, float low, int i, int j, float u0, float u1, float v0, float v1, float[] way) {
            float[][] four = {from[i], from[j], to[j], to[i]};
            List<float[]> corners = new ArrayList<>(4);
            for (int c = 0; c < 4; c++) {
                float[] at = ground.off(four[c][0], four[c][1], ground.level(four[c][0], four[c][1]) + (c < 2 ? high : low));
                corners.add(new float[] {at[0], at[1], at[2], c == 0 || c == 3 ? u0 : u1, c < 2 ? v0 : v1});
            }
            faces.add(new Face(bone, 0, tag, patch, corners, way));
        }
    }

    /** {@code line}, {@code by} further out all the way round, or further in for less than nothing. */
    private static float[][] grown(float[][] line, float by) {
        return com.reiko.cars.glass.LampShapes.grown(line, by);
    }
}
