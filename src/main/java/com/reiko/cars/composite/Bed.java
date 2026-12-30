package com.reiko.cars.composite;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.Showing;
import com.reiko.cars.glass.Outline;
import com.reiko.cars.sheet.PanelShape;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What a panel's shape is, lying in its mold: seen square on from the side there's most of it to see from, and cut up in squares for the cloth to
 * be rolled out on. Both sides work it out alike, from the part's own model.
 */
public final class Bed {
    /** How many squares there are along the longer side of it, at most; and in all of it, or something square'd take for ever. */
    public static final int LONG = 24;
    private static final float MOST = 270.0F;
    private static final int SHORT = 7;
    private static final Map<String, Bed> PLAIN = new ConcurrentHashMap<>();

    public final int columns;
    public final int rows;
    /** How wide it is for how tall. */
    public final float aspect;
    /** How many squares there's any of it in. */
    public final int covered;
    private final boolean[] there;
    /** Its edge, for whatever cuts round that. */
    public final Outline edge;
    /** The faces that can be seen of it, flat: six numbers for each half of one, across and down, 0 to 1. */
    private final List<float[]> triangles;

    public static Bed of(CustomPart part, @Nullable PanelShape shape) {
        return shape != null ? shape.made("bed", () -> measure(part, shape)) : PLAIN.computeIfAbsent(part.id(), id -> measure(part, null));
    }

    public boolean has(int column, int row) {
        return column >= 0 && row >= 0 && column < columns && row < rows && there[row * columns + column];
    }

    /** Whether there's any of it at a place that's {@code x} across and {@code y} down, 0 to 1. */
    public boolean covers(float x, float y) {
        for (float[] t : triangles) {
            if (inside(t, x, y)) {
                return true;
            }
        }
        return false;
    }

    private static List<Piece> pieces(CustomPart part, @Nullable PanelShape shape, Showing on) {
        return on.layout().pieces(on.slot(), Fitted.tight(part.plain()).withShape(shape));
    }

    /** How much of {@code part} takes paint, of all there is to see of it: 0 to 1. */
    static float painted(CustomPart part) {
        float paint = 0.0F;
        float all = 0.0F;
        for (Piece piece : pieces(part, null, Showing.of(part))) {
            for (int face = 0; face < piece.mesh.faces; face++) {
                float area = area(piece.mesh.corners, face);
                all += area;
                paint += isPaint(piece.mesh, face) ? area : 0.0F;
            }
        }
        return all <= 0.0F ? 0.0F : paint / all;
    }

    private static boolean isPaint(PartMesh mesh, int face) {
        return mesh.bone(face) == PartMesh.BODY || mesh.bone(face) == PartMesh.MOVE_PAINT;
    }

    private static float area(float[] c, int face) {
        int f = face * 12;
        float ax = c[f + 6] - c[f];
        float ay = c[f + 7] - c[f + 1];
        float az = c[f + 8] - c[f + 2];
        float bx = c[f + 9] - c[f + 3];
        float by = c[f + 10] - c[f + 4];
        float bz = c[f + 11] - c[f + 5];
        return Mth.sqrt(Mth.square(ay * bz - az * by) + Mth.square(az * bx - ax * bz) + Mth.square(ax * by - ay * bx)) / 2.0F;
    }

    private static Bed measure(CustomPart part, @Nullable PanelShape shape) {
        Showing on = Showing.of(part.plain());
        Layout layout = on.layout();
        List<float[]> corners = new ArrayList<>();
        float[] seen = new float[3];
        float[] at = new float[3];
        for (Piece piece : pieces(part, shape, on)) {
            for (int face = 0; face < piece.mesh.faces; face++) {
                if (!isPaint(piece.mesh, face)) {
                    continue;
                }
                float[] four = new float[12];
                for (int i = 0; i < 4; i++) {
                    layout.corner(piece, face, i, at);
                    System.arraycopy(at, 0, four, i * 3, 3);
                }
                corners.add(four);
                float area = area(four, 0);
                seen[0] += area * Math.abs(piece.normalX(face));
                seen[1] += area * Math.abs(piece.normalY(face));
                seen[2] += area * Math.abs(piece.normalZ(face));
            }
        }
        // From above, from the side, or from the front.
        int from = seen[1] >= seen[0] && seen[1] >= seen[2] ? 1 : seen[0] >= seen[2] ? 0 : 2;
        int across = from == 0 ? 2 : 0;
        int down = from == 1 ? 2 : 1;
        float up = down == 1 ? -1.0F : 1.0F;
        float[] low = {Float.MAX_VALUE, Float.MAX_VALUE};
        float[] high = {-Float.MAX_VALUE, -Float.MAX_VALUE};
        for (float[] four : corners) {
            for (int i = 0; i < 4; i++) {
                low[0] = Math.min(low[0], four[i * 3 + across]);
                high[0] = Math.max(high[0], four[i * 3 + across]);
                low[1] = Math.min(low[1], four[i * 3 + down] * up);
                high[1] = Math.max(high[1], four[i * 3 + down] * up);
            }
        }
        float wide = Math.max(0.5F, high[0] - low[0]);
        float tall = Math.max(0.5F, high[1] - low[1]);
        List<float[]> triangles = new ArrayList<>();
        for (float[] four : corners) {
            for (int half = 0; half < 2; half++) {
                float[] flat = new float[6];
                int[] which = {0, half + 1, half + 2};
                for (int i = 0; i < 3; i++) {
                    flat[i * 2] = (four[which[i] * 3 + across] - low[0]) / wide;
                    flat[i * 2 + 1] = (four[which[i] * 3 + down] * up - low[1]) / tall;
                }
                if (Math.abs((flat[2] - flat[0]) * (flat[5] - flat[1]) - (flat[4] - flat[0]) * (flat[3] - flat[1])) > 1.0E-5F) {
                    triangles.add(flat);
                }
            }
        }
        return new Bed(triangles, wide / tall);
    }

    private static boolean inside(float[] t, float x, float y) {
        float a = (t[2] - t[0]) * (y - t[1]) - (x - t[0]) * (t[3] - t[1]);
        float b = (t[4] - t[2]) * (y - t[3]) - (x - t[2]) * (t[5] - t[3]);
        float c = (t[0] - t[4]) * (y - t[5]) - (x - t[4]) * (t[1] - t[5]);
        return a >= -1.0E-6F && b >= -1.0E-6F && c >= -1.0E-6F || a <= 1.0E-6F && b <= 1.0E-6F && c <= 1.0E-6F;
    }

    private Bed(List<float[]> triangles, float real) {
        this.triangles = triangles;
        // (Nothing's so long and thin that there's no rolling it: that'd be laid over double.)
        this.aspect = Mth.clamp(real, 0.3F, 3.4F);
        float ratio = Math.max(aspect, 1.0F / aspect);
        float size = Math.min(LONG, Mth.sqrt(MOST * ratio));
        this.columns = Math.max(SHORT, Math.round(aspect >= 1.0F ? size : size / ratio));
        this.rows = Math.max(SHORT, Math.round(aspect >= 1.0F ? size / ratio : size));
        boolean[] any = new boolean[columns * rows];
        for (int i = 0; i < any.length; i++) {
            int in = 0;
            for (int k = 0; k < 9; k++) {
                in += covers((i % columns + (k % 3 + 0.5F) / 3.0F) / columns, (i / columns + (k / 3 + 0.5F) / 3.0F) / rows) ? 1 : 0;
            }
            any[i] = in >= 4;
        }
        this.there = holeless(any);
        int count = 0;
        for (boolean each : there) {
            count += each ? 1 : 0;
        }
        if (count < 12) { // (something that thin is laid up as a strip)
            Arrays.fill(there, true);
            count = there.length;
        }
        this.covered = count;
        this.edge = round();
    }

    /** With the holes in it filled: the cloth goes straight across them. */
    private boolean[] holeless(boolean[] any) {
        boolean[] outside = new boolean[any.length];
        ArrayDeque<Integer> next = new ArrayDeque<>();
        for (int i = 0; i < any.length; i++) {
            if (!any[i] && (i % columns == 0 || i % columns == columns - 1 || i < columns || i >= any.length - columns)) {
                outside[i] = true;
                next.add(i);
            }
        }
        while (!next.isEmpty()) {
            int i = next.poll();
            for (int k = 0; k < 4; k++) {
                int x = i % columns + (k == 0 ? -1 : k == 1 ? 1 : 0);
                int y = i / columns + (k == 2 ? -1 : k == 3 ? 1 : 0);
                if (x >= 0 && y >= 0 && x < columns && y < rows && !any[y * columns + x] && !outside[y * columns + x]) {
                    outside[y * columns + x] = true;
                    next.add(y * columns + x);
                }
            }
        }
        boolean[] out = new boolean[any.length];
        for (int i = 0; i < any.length; i++) {
            out[i] = !outside[i];
        }
        return out;
    }

    /** What a saw goes round: how far it reaches from its middle, sixteen ways. */
    private Outline round() {
        float mx = 0.0F;
        float my = 0.0F;
        for (int i = 0; i < there.length; i++) {
            mx += there[i] ? (i % columns + 0.5F) / columns / covered : 0.0F;
            my += there[i] ? (i / columns + 0.5F) / rows / covered : 0.0F;
        }
        int[] at = new int[Outline.MOST * 2];
        for (int k = 0; k < Outline.MOST; k++) {
            // (Its corners as well as its sides, whatever shape it is.)
            double angle = (k + 0.5) * Math.PI * 2.0 / Outline.MOST;
            float dx = (float) Math.cos(angle);
            float dy = (float) Math.sin(angle);
            float far = 0.08F;
            for (float t = 0.08F; t < 1.5F; t += 0.01F) {
                int x = Mth.floor((mx + dx * t) * columns);
                int y = Mth.floor((my + dy * t) * rows);
                far = has(x, y) ? t : far;
            }
            at[k * 2] = Mth.clamp(Math.round((mx + dx * far) * (Outline.SIDE - 1)), 0, Outline.SIDE - 1);
            at[k * 2 + 1] = Mth.clamp(Math.round((my + dy * far) * (Outline.SIDE - 1)), 0, Outline.SIDE - 1);
        }
        Outline out = new Outline(at, 3).filling();
        int last = Outline.SIDE - 1;
        return out.isValid() ? out : new Outline(new int[] {2, 2, last - 2, 2, last - 2, last - 2, 2, last - 2}, 2);
    }
}
