package com.reiko.cars.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.reiko.cars.sheet.Panel;
import com.reiko.cars.sheet.PanelShape;
import com.reiko.cars.sheet.SheetTool;
import com.reiko.cars.sheet.Stroke;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * Makes the meshes of panels shaped at a Sheet Metal Bench: a {@link PanelShape}, on whichever front, rear, door or cabin it's for. The surfaces they start
 * out as are in {@code data/reikocars/custom/sheets.json}, and what they're made to look like in the part's own picture, as dabs of paint and
 * metal: {@code tools/models/custom_sheet.py} makes both.
 */
public final class SheetMesh {
    /** The dabs in a part's picture, in the order they're in: its whole pattern, a bit of paint, bare steel, the dark, the underneath, wire mesh, and a roof's lining. */
    private static final int PATTERN = 0;
    private static final int PAINT = 1;
    private static final int STEEL = 2;
    private static final int DARK = 3;
    private static final int UNDER = 4;
    private static final int WIRE = 5;
    private static final int LINING = 6;
    private static final int DABS = 7;
    /** Which of the files' bones what's painted is on, and what isn't. */
    private static final int BODY = 0;
    private static final int TRIM = 1;
    private static final int SMALL = 1;
    /** Metal that's no higher than this is as good as flat. */
    private static final float FLAT = 0.06F;
    /** How far off true a face can be, for several to go as one. */
    private static final float TRUE = 0.045F;
    /** How thick a panel looks. */
    private static final float THICK = 0.3F;

    /**
     * A surface to start from: its points, {@code u} along each of {@code v} rows. A {@code guard}'s all there is over its wheel; any other fender lies
     * on the body. One that's {@code fit} has a point everywhere the metal has a corner, and wants as many faces as that. A door has a handle at
     * {@code grip}, as shares of its pattern, unless it doesn't open; and a roof's {@code lined}, that many pixels up.
     */
    private record Grid(int u, int v, boolean flip, boolean guard, boolean both, boolean fit, @Nullable float[] grip, float lined, float[] at) {
    }

    private static final Map<String, List<Grid>> GRIDS = new HashMap<>();

    static {
        JsonObject json = CustomParts.json("sheets").getAsJsonObject();
        for (String kind : json.keySet()) {
            JsonObject models = json.getAsJsonObject(kind);
            for (String model : models.keySet()) {
                List<Grid> grids = new ArrayList<>();
                models.getAsJsonArray(model).forEach(element -> {
                    JsonObject grid = element.getAsJsonObject();
                    JsonArray points = grid.getAsJsonArray("at");
                    float[] at = new float[points.size()];
                    for (int i = 0; i < at.length; i++) {
                        at[i] = points.get(i).getAsInt() / 100.0F;
                    }
                    grids.add(new Grid(grid.get("u").getAsInt(), grid.get("v").getAsInt(), grid.get("flip").getAsBoolean(), grid.has("guard"), grid.has("both"), grid.has("fit"),
                            grid.has("grip") ? new float[] {grid.getAsJsonArray("grip").get(0).getAsFloat(), grid.getAsJsonArray("grip").get(1).getAsFloat()} : null,
                            grid.has("lined") ? grid.get("lined").getAsInt() / 100.0F : 0.0F, at));
                });
                GRIDS.put(kind + "/" + model, List.copyOf(grids));
            }
        }
    }

    /** Where something is in a part's picture, in texels: from its left and top edges to its right and bottom ones. */
    public record Dab(float u0, float v0, float u1, float v1) {
        float u(float share) {
            return Mth.lerp(share, u0, u1);
        }

        float v(float share) {
            return Mth.lerp(share, v0, v1);
        }
    }

    private SheetMesh() {
    }

    /** {@code part} made to {@code shape}, for the front or rear called {@code model}. */
    public static PartMesh of(PanelShape shape, String part, String model) {
        return shape.made(part + "/" + model, () -> new SheetMesh.Work(shape, PartMesh.of(part, model)).make());
    }

    /** Where the whole pattern is in {@code mesh}'s picture, or null if it isn't one of these. */
    @Nullable
    public static Dab pattern(PartMesh mesh) {
        return dabs(PartMesh.of(mesh.part, mesh.model))[PATTERN];
    }

    /** Which end of the car a part of one of these is for. */
    public static int end(PartMesh mesh) {
        return mesh.part.endsWith("_rear") ? Stroke.REAR : Stroke.FRONT;
    }

    /** Which surfaces in the file a part of one is made on: there are three sorts of trunk lid, for the three sorts of rear that have one. */
    private static String surface(Panel panel, String part, int end) {
        return switch (panel) {
            case HOOD -> "hood";
            case FENDERS -> end == Stroke.REAR ? "rear" : "front";
            case DOOR -> "door";
            case ROOF -> "roof";
            case TRUNK -> part.replace(Panel.TRUNK.part, "trunk");
        };
    }

    private static boolean isDab(PartMesh raw, int face) {
        return raw.corners[face * 12 + 1] > 150.0F;
    }

    private static Dab[] dabs(PartMesh raw) {
        Dab[] dabs = new Dab[DABS];
        for (int face = 0; face < raw.faces; face++) {
            if (isDab(raw, face)) {
                float back = Float.MAX_VALUE;
                float[] at = {Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
                for (int i = 0; i < 4; i++) {
                    back = Math.min(back, raw.corners[face * 12 + i * 3 + 2]);
                    float u = raw.uvs[face * 8 + i * 2];
                    float v = raw.uvs[face * 8 + i * 2 + 1];
                    at[0] = Math.min(at[0], u);
                    at[1] = Math.min(at[1], v);
                    at[2] = Math.max(at[2], u);
                    at[3] = Math.max(at[3], v);
                }
                dabs[Mth.clamp(Math.round((back + 90.0F) / 22.0F), 0, DABS - 1)] = new Dab(at[0], at[1], at[2], at[3]);
            }
        }
        return dabs;
    }

    /** One being made. */
    private static final class Work {
        private final PanelShape shape;
        private final Panel panel;
        private final PartMesh raw;
        private final PartMesh.Maker out;
        private final Dab[] dabs;
        private final int end;
        private final List<Grid> grids;
        /** How many faces the pattern's cut into, across and down. */
        private final int nx;
        private final int ny;

        // The surface being worked on: where each of its points is flat, which way is up from there, and how high it's been raised.
        private boolean guard;
        private float side = 1.0F;
        /** How high up a roof's lining is, or 0 if there's none. */
        private float lined;
        private final float[][] flat;
        private final float[][] way;
        private final float[] high;
        private final int[] kinds;

        Work(PanelShape shape, PartMesh raw) {
            this.shape = shape;
            this.panel = shape.panel;
            this.raw = raw;
            this.out = new PartMesh.Maker(raw);
            this.dabs = dabs(raw);
            this.end = end(raw);
            this.grids = GRIDS.getOrDefault(surface(panel, raw.part, end) + "/" + raw.model, List.of());
            boolean fit = !grids.isEmpty() && grids.getFirst().fit;
            this.nx = fit ? grids.getFirst().u - 1 : panel == Panel.HOOD ? 30 : 28;
            this.ny = fit ? grids.getFirst().v - 1 : panel == Panel.HOOD ? 20 : 8;
            this.flat = new float[(nx + 1) * (ny + 1)][];
            this.way = new float[(nx + 1) * (ny + 1)][];
            this.high = new float[(nx + 1) * (ny + 1)];
            this.kinds = new int[nx * ny];
        }

        PartMesh make() {
            for (int face = 0; face < raw.faces; face++) {
                if (!isDab(raw, face)) {
                    for (int i = 0; i < 4; i++) {
                        out.corner(java.util.Arrays.copyOfRange(raw.corners, face * 12 + i * 3, face * 12 + i * 3 + 3), raw.uvs[face * 8 + i * 2], raw.uvs[face * 8 + i * 2 + 1]);
                    }
                    out.face(raw, face, raw.normals[face * 3], raw.normals[face * 3 + 1], raw.normals[face * 3 + 2]);
                }
            }
            for (int j = 0; j <= ny; j++) {
                for (int i = 0; i <= nx; i++) {
                    high[at(i, j)] = shape.height((float) i / nx * panel.width, (float) j / ny * panel.height, end);
                }
            }
            for (Grid grid : grids) {
                lay(grid);
                for (float q : grid.both ? new float[] {1.0F, -1.0F} : new float[] {1.0F}) {
                    side = q;
                    panel();
                    if (lined > 0.0F) {
                        lining();
                    }
                    if (grid.grip != null) {
                        handle(grid.grip[0] * panel.width, grid.grip[1] * panel.height);
                    }
                    for (int i = 0; i < shape.strokes.size(); i++) {
                        Stroke stroke = shape.strokes.get(i);
                        for (boolean over : stroke.isOn(end) ? PanelShape.sides(stroke) : new boolean[0]) {
                            switch (stroke.tool()) {
                                case SCOOP -> scoop(stroke, shape.corners(i, over));
                                case LOUVERS -> louvers(stroke, shape.corners(i, over));
                                case FIN -> fin(stroke, shape.curve(i, over));
                                case RIVETS -> rivets(shape.curve(i, over));
                                default -> {
                                }
                            }
                        }
                    }
                }
            }
            PartMesh mesh = out.make(raw.plate, raw + "#" + shape.number);
            mesh.shape = shape;
            return mesh;
        }

        private int at(int i, int j) {
            return j * (nx + 1) + i;
        }

        /** Finds where each point of the pattern is, on {@code grid}. */
        private void lay(Grid grid) {
            guard = grid.guard;
            lined = grid.lined;
            float[][] ways = new float[grid.u * grid.v][];
            for (int v = 0; v < grid.v; v++) {
                for (int u = 0; u < grid.u; u++) {
                    float[] n = cross(minus(point(grid, Math.min(u + 1, grid.u - 1), v), point(grid, Math.max(u - 1, 0), v)),
                            minus(point(grid, u, Math.min(v + 1, grid.v - 1)), point(grid, u, Math.max(v - 1, 0))));
                    n = scaled(unit(n), grid.flip ? -1.0F : 1.0F);
                    // (A fender comes out of a car's side more or less straight, whatever that does round the wheel's edge, and a door does. They're the left ones.)
                    ways[v * grid.u + u] = panel.top || grid.guard ? n : unit(mix(n, new float[] {panel == Panel.DOOR ? -1.0F : 1.0F, 0.0F, 0.0F}, 0.75F));
                }
            }
            for (int j = 0; j <= ny; j++) {
                for (int i = 0; i <= nx; i++) {
                    float u = (float) i / nx * (grid.u - 1);
                    // (A fender's edge is along the bottom of its pattern, and the first of its rows.)
                    float v = (panel == Panel.FENDERS ? 1.0F - (float) j / ny : (float) j / ny) * (grid.v - 1);
                    int iu = Math.min((int) u, grid.u - 2);
                    int iv = Math.min((int) v, grid.v - 2);
                    flat[at(i, j)] = mix(mix(point(grid, iu, iv), point(grid, iu + 1, iv), u - iu), mix(point(grid, iu, iv + 1), point(grid, iu + 1, iv + 1), u - iu), v - iv);
                    way[at(i, j)] = unit(mix(mix(ways[iv * grid.u + iu], ways[iv * grid.u + iu + 1], u - iu),
                            mix(ways[(iv + 1) * grid.u + iu], ways[(iv + 1) * grid.u + iu + 1], u - iu), v - iv));
                }
            }
        }

        private static float[] point(Grid grid, int u, int v) {
            int i = (v * grid.u + u) * 3;
            return new float[] {grid.at[i], grid.at[i + 1], grid.at[i + 2]};
        }

        /** Whether it's all the metal there is, as it is of a hood, or a guard over a wheel, rather than something that lies on a body that's there anyway. */
        private boolean whole() {
            return panel != Panel.FENDERS || guard;
        }

        /** Where a point is, raised as far as it's been and {@code more}. */
        private float[] raised(int i, int j, float more) {
            int at = at(i, j);
            return plus(flat[at], way[at], (whole() ? high[at] : Math.max(high[at], 0.0F)) + more);
        }

        // ---- the metal ----

        private void panel() {
            for (int j = 0; j < ny; j++) {
                for (int i = 0; i < nx; i++) {
                    boolean hole = shape.isHole((i + 0.5F) / nx * panel.width, (j + 0.5F) / ny * panel.height, end);
                    float most = Math.max(Math.max(high[at(i, j)], high[at(i + 1, j)]), Math.max(high[at(i, j + 1)], high[at(i + 1, j + 1)]));
                    // (What's cut in the side of a car has mesh behind it: there's nothing in there that wants looking at.)
                    kinds[j * nx + i] = hole ? panel.top ? 0 : 2 : whole() || most > FLAT ? 1 : 0;
                }
            }
            spread(1, 0.0F, false, BODY, PATTERN);
            spread(2, -THICK, false, TRIM, WIRE);
            if (whole() && panel != Panel.DOOR && panel != Panel.ROOF) { // (those have a lining)
                spread(1, -THICK, true, TRIM, UNDER);
            }
            // Its edges, where they stand off what's under them; and round its holes.
            for (int i = 0; i < nx; i++) {
                edge(i, 0, i + 1, 0, i, 0);
                edge(i, ny, i + 1, ny, i, ny - 1);
            }
            for (int j = 0; j < ny; j++) {
                edge(0, j, 0, j + 1, 0, j);
                edge(nx, j, nx, j + 1, nx - 1, j);
            }
            for (int j = 0; j < ny; j++) {
                for (int i = 0; i < nx; i++) {
                    if (i > 0) {
                        rim(i, j, i, j + 1, i - 1, j, i, j);
                    }
                    if (j > 0) {
                        rim(i, j, i + 1, j, i, j - 1, i, j);
                    }
                }
            }
        }

        private int kind(int i, int j) {
            return kinds[j * nx + i];
        }

        /** All the faces that are of {@code kind}, in as few pieces as they'll go in. */
        private void spread(int kind, float more, boolean under, int bone, int dab) {
            boolean[] done = new boolean[nx * ny];
            for (int j = 0; j < ny; j++) {
                for (int i = 0; i < nx; i++) {
                    if (kind(i, j) != kind || done[j * nx + i]) {
                        continue;
                    }
                    int w = 1;
                    while (i + w < nx && kind(i + w, j) == kind && !done[j * nx + i + w] && isTrue(i, j, w + 1, 1)) {
                        w++;
                    }
                    int h = 1;
                    while (j + h < ny && isFree(i, j + h, w, kind, done) && isTrue(i, j, w, h + 1)) {
                        h++;
                    }
                    for (int b = j; b < j + h; b++) {
                        java.util.Arrays.fill(done, b * nx + i, b * nx + i + w, true);
                    }
                    float u0 = (float) i / nx;
                    float v0 = (float) j / ny;
                    float u1 = (float) (i + w) / nx;
                    float v1 = (float) (j + h) / ny;
                    float lift = kind == 2 ? 0.03F + Math.max(0.0F, high[at(i, j)] + more) - high[at(i, j)] : more;
                    float[][] at = lapped(raised(i, j, lift), raised(i + w, j, lift), raised(i + w, j + h, lift), raised(i, j + h, lift));
                    face(bone, 0, dab, at[0], at[1], at[2], at[3], new float[] {u0, v0, u1, v0, u1, v1, u0, v1},
                            scaled(way[at(i, j)], under ? -1.0F : 1.0F));
                }
            }
        }

        /** A hair bigger all round, so that nothing shows between one face and another that ends partway along it. */
        private static float[][] lapped(float[]... at) {
            float[][] out = new float[4][];
            for (int i = 0; i < 4; i++) {
                out[i] = plus(plus(at[i], unit(minus(at[i], at[(i + 1) % 4])), 0.03F), unit(minus(at[i], at[(i + 3) % 4])), 0.03F);
            }
            return out;
        }

        private boolean isFree(int i, int j, int w, int kind, boolean[] done) {
            for (int a = i; a < i + w; a++) {
                if (kind(a, j) != kind || done[j * nx + a]) {
                    return false;
                }
            }
            return true;
        }

        /** Whether {@code w} by {@code h} faces from ({@code i}, {@code j}) are near enough to one flat one. */
        private boolean isTrue(int i, int j, int w, int h) {
            float[] a = raised(i, j, 0.0F);
            float[] b = raised(i + w, j, 0.0F);
            float[] c = raised(i + w, j + h, 0.0F);
            float[] d = raised(i, j + h, 0.0F);
            float[] n = unit(cross(minus(c, a), minus(d, b)));
            if (Math.abs(dot(n, minus(b, a))) > TRUE * 2.0F) {
                return false;
            }
            for (int y = 0; y <= h; y++) {
                for (int x = 0; x <= w; x++) {
                    float[] is = raised(i + x, j + y, 0.0F);
                    float[] would = mix(mix(a, b, (float) x / w), mix(d, c, (float) x / w), (float) y / h);
                    if (distance(is, would) > TRUE) {
                        return false;
                    }
                }
            }
            return true;
        }

        /** The edge of the panel from one point to the next, if face ({@code i}, {@code j}) inside it is there. */
        private void edge(int i0, int j0, int i1, int j1, int i, int j) {
            if (kind(i, j) != 1 || Math.max(high[at(i0, j0)], high[at(i1, j1)]) <= FLAT && !whole()) {
                return;
            }
            float[] a = raised(i0, j0, 0.0F);
            float[] b = raised(i1, j1, 0.0F);
            // (A hood goes down to the car's edge from there, and a fender on into the wheel's well.)
            float[] c = guard ? raised(i1, j1, -THICK) : plus(flat[at(i1, j1)], way[at(i1, j1)], Math.min(0.0F, high[at(i1, j1)]) - 0.4F);
            float[] d = guard ? raised(i0, j0, -THICK) : plus(flat[at(i0, j0)], way[at(i0, j0)], Math.min(0.0F, high[at(i0, j0)]) - 0.4F);
            if (panel == Panel.TRUNK && j0 == j1) { // (a round lid's closed at either end, right down to the deck)
                float deck = Math.min(flat[at(0, j0)][1], flat[at(nx, j0)][1]) - 0.3F;
                c = new float[] {c[0], Math.min(c[1], deck), flat[at(i1, j1)][2]};
                d = new float[] {d[0], Math.min(d[1], deck), flat[at(i0, j0)][2]};
            }
            float[] inside = mix(raised(i, j, 0.0F), raised(i + 1, j + 1, 0.0F), 0.5F);
            wall(BODY, PATTERN, a, b, c, d, i0, j0, i1, j1, minus(mix(a, b, 0.5F), inside));
        }

        /** What's under a roof's metal, flat from side to side: whatever's cut out of the one's cut out of the other. */
        private void lining() {
            float wide = Math.abs(flat[at(nx, 0)][0]) - 0.5F;
            float front = flat[at(0, 0)][2] + 0.7F;
            boolean[] done = new boolean[nx * ny];
            for (int j = 0; j < ny; j++) {
                for (int i = 0; i < nx; i++) {
                    if (kind(i, j) != 1 || done[j * nx + i]) {
                        continue;
                    }
                    int w = 1;
                    while (i + w < nx && kind(i + w, j) == 1 && !done[j * nx + i + w]) {
                        w++;
                    }
                    int h = 1;
                    while (j + h < ny && isFree(i, j + h, w, 1, done)) {
                        h++;
                    }
                    for (int b = j; b < j + h; b++) {
                        java.util.Arrays.fill(done, b * nx + i, b * nx + i + w, true);
                    }
                    float[] shares = {(float) i / nx, (float) j / ny, (float) (i + w) / nx, (float) j / ny, (float) (i + w) / nx, (float) (j + h) / ny, (float) i / nx, (float) (j + h) / ny};
                    face(TRIM, 0, LINING, under(i, j, wide, front), under(i + w, j, wide, front), under(i + w, j + h, wide, front), under(i, j + h, wide, front), shares, new float[] {0.0F, -1.0F, 0.0F});
                }
            }
        }

        private float[] under(int i, int j, float wide, float front) {
            float[] at = flat[at(i, j)];
            return new float[] {Mth.clamp(at[0], -wide, wide), lined, Math.max(at[2], front)};
        }

        /** What you open a door by. It's on whatever the metal does there, as far out as that goes. */
        private void handle(float x, float y) {
            float half = 1.3F;
            float[] middle = on(x, y, 0.0F);
            float[] out = up(x, y);
            float most = 0.0F;
            for (float at = -1.5F; at <= 1.5F; at += 0.5F) {
                most = Math.max(most, dot(minus(on(x + at, y, 0.0F), middle), out));
            }
            float[][] near = new float[4][];
            float[][] far = new float[4][];
            for (int i = 0; i < 4; i++) {
                float z = i == 0 || i == 3 ? -half : half;
                float up = i < 2 ? 0.26F : -0.26F;
                near[i] = plus(new float[] {middle[0], middle[1] + up, middle[2] + z}, out, 0.05F);
                far[i] = plus(new float[] {middle[0], middle[1] + up, middle[2] + z}, out, most + 0.5F);
            }
            float[] all = {0.0F, 0.0F, 0.34F, 0.0F, 0.34F, 0.1F, 0.0F, 0.1F};
            face(TRIM, 0, STEEL, far[0], far[1], far[2], far[3], all, out);
            for (int i = 0; i < 4; i++) {
                int n = (i + 1) % 4;
                face(TRIM, 0, STEEL, near[i], near[n], far[n], far[i], all, minus(mix(far[i], far[n], 0.5F), mix(far[0], far[2], 0.5F)));
            }
        }

        /** What shows of the metal's thickness between one face and the next, where there's a hole in one of them. */
        private void rim(int i0, int j0, int i1, int j1, int i, int j, int i2, int j2) {
            boolean one = shape.isHole((i + 0.5F) / nx * panel.width, (j + 0.5F) / ny * panel.height, end);
            boolean other = shape.isHole((i2 + 0.5F) / nx * panel.width, (j2 + 0.5F) / ny * panel.height, end);
            if (one == other || !whole() && Math.max(high[at(i0, j0)], high[at(i1, j1)]) < FLAT) {
                return;
            }
            float deep = whole() ? THICK : Math.min(THICK, Math.max(high[at(i0, j0)], high[at(i1, j1)]));
            float[] a = raised(i0, j0, 0.0F);
            float[] b = raised(i1, j1, 0.0F);
            float[] from = mix(raised(i, j, 0.0F), raised(i + 1, j + 1, 0.0F), 0.5F);
            float[] to = mix(raised(i2, j2, 0.0F), raised(i2 + 1, j2 + 1, 0.0F), 0.5F);
            float[] c = lined > 0.0F ? new float[] {b[0], lined, b[2]} : raised(i1, j1, -deep);
            float[] d = lined > 0.0F ? new float[] {a[0], lined, a[2]} : raised(i0, j0, -deep);
            wall(BODY, PATTERN, a, b, c, d, i0, j0, i1, j1, scaled(minus(to, from), one ? -1.0F : 1.0F));
        }

        private void wall(int bone, int dab, float[] a, float[] b, float[] c, float[] d, int i0, int j0, int i1, int j1, float[] out) {
            float u0 = (float) i0 / nx;
            float v0 = (float) j0 / ny;
            float u1 = (float) i1 / nx;
            float v1 = (float) j1 / ny;
            // It's the color of the metal beside it: a sliver of that.
            float du = j0 == j1 ? 0.0F : i0 == nx ? -0.03F : 0.03F;
            float dv = j0 == j1 ? j0 == ny ? -0.05F : 0.05F : 0.0F;
            face(bone, 0, dab, a, b, c, d, new float[] {u0, v0, u1, v1, u1 + du, v1 + dv, u0 + du, v0 + dv}, out);
        }

        // ---- what's welded on ----

        /** The point of the metal, as it's been worked, at a point of the pattern in its pixels; and {@code lift} further up. */
        private float[] on(float x, float y, float lift) {
            float u = Mth.clamp(x / panel.width, 0.0F, 1.0F) * nx;
            float v = Mth.clamp(y / panel.height, 0.0F, 1.0F) * ny;
            int i = Math.min((int) u, nx - 1);
            int j = Math.min((int) v, ny - 1);
            float[] at = mix(mix(raised(i, j, 0.0F), raised(i + 1, j, 0.0F), u - i), mix(raised(i, j + 1, 0.0F), raised(i + 1, j + 1, 0.0F), u - i), v - j);
            return plus(at, up(x, y), lift);
        }

        private float[] up(float x, float y) {
            int i = Mth.clamp(Math.round(x / panel.width * nx), 0, nx);
            int j = Mth.clamp(Math.round(y / panel.height * ny), 0, ny);
            return way[at(i, j)];
        }

        /** A point {@code along} the way the car goes, from its nose, and {@code across} that: on a hood, down its pattern, and on a fender or a door, along it. */
        private float[] on(float across, float along, float lift, boolean hood) {
            return hood ? on(across, along, lift) : on(along, across, lift);
        }

        private void scoop(Stroke stroke, float[] box) {
            boolean hood = panel.top;
            float a0 = hood ? box[0] : box[1];
            float a1 = hood ? box[2] : box[3];
            float l0 = hood ? box[1] : box[0];
            float l1 = hood ? box[3] : box[2];
            float middle = (a0 + a1) / 2.0F;
            float half = Math.max(0.5F, (a1 - a0) / 2.0F);
            float mouth = stroke.backward() ? l1 : l0;
            float tail = stroke.backward() ? l0 : l1;
            if (Math.abs(tail - mouth) < 1.0F) {
                tail = mouth + (stroke.backward() ? -1.0F : 1.0F);
            }
            float tall = stroke.high(0.0F);
            float square = Mth.lerp((float) stroke.round() / Stroke.ROUND, 0.22F, 1.0F);
            int bits = stroke.round() == 0 ? 6 : 8;
            int rows = 5;
            float[][][] skin = new float[rows + 1][bits + 1][];
            for (int k = 0; k <= rows; k++) {
                float s = (float) k / rows;
                float up = tall * (1.0F - 0.94F * (float) Math.pow(s, 1.7)) + 0.02F;
                float wide = half * (1.0F - 0.24F * s);
                for (int b = 0; b <= bits; b++) {
                    skin[k][b] = on(middle + wide * across(b, bits, square), Mth.lerp(s, mouth, tail), up * lift(b, bits, square), hood);
                }
            }
            float[] core = on(middle, Mth.lerp(0.4F, mouth, tail), 0.0F, hood);
            for (int k = 0; k < rows; k++) {
                for (int b = 0; b < bits; b++) {
                    float[] m = mix(skin[k][b], skin[k + 1][b + 1], 0.5F);
                    float[] foot = on(middle, Mth.lerp((k + 0.5F) / rows, mouth, tail), 0.0F, hood);
                    face(BODY, 0, PAINT, skin[k][b], skin[k][b + 1], skin[k + 1][b + 1], skin[k + 1][b],
                            new float[] {(float) b / bits, (float) k / rows, (b + 1.0F) / bits, (float) k / rows, (b + 1.0F) / bits, (k + 1.0F) / rows, (float) b / bits, (k + 1.0F) / rows},
                            minus(m, foot));
                }
            }
            // Its mouth: a lip all round it, and dark inside.
            float in = Math.min(0.3F, tall * 0.2F);
            float deep = Mth.lerp(Math.min(0.5F, 0.7F / Math.abs(tail - mouth)), mouth, tail);
            float[][] lip = new float[bits + 1][];
            float[][] back = new float[bits + 1][];
            for (int b = 0; b <= bits; b++) {
                float x = middle + (half - in) * across(b, bits, square);
                float up = Math.max(0.0F, tall - in) * lift(b, bits, square);
                lip[b] = on(x, mouth, up, hood);
                back[b] = on(x, deep, up * 0.98F, hood);
            }
            float[] ahead = minus(on(middle, mouth, tall / 2.0F, hood), core);
            for (int b = 0; b < bits; b++) {
                float s = (float) b / bits;
                float e = (b + 1.0F) / bits;
                face(BODY, 0, PAINT, skin[0][b], skin[0][b + 1], lip[b + 1], lip[b], new float[] {s, 0.0F, e, 0.0F, e, 0.05F, s, 0.05F}, ahead);
                face(TRIM, 0, DARK, lip[b], lip[b + 1], back[b + 1], back[b], new float[] {s, 0.0F, e, 0.0F, e, 1.0F, s, 1.0F}, minus(on(middle, mouth, tall * 0.4F, hood), lip[b]));
            }
            for (int b = 0; b < bits / 2; b++) {
                face(TRIM, 0, WIRE, back[b], back[b + 1], back[bits - b - 1], back[bits - b], new float[] {0.0F, (float) b / bits, 0.0F, (b + 1.0F) / bits, 1.0F, (b + 1.0F) / bits, 1.0F, (float) b / bits},
                        ahead);
            }
        }

        /** How far across point {@code b} of {@code bits} round a scoop is, from -1 to 1, and how far up, from 0 to 1. */
        private static float across(int b, int bits, float square) {
            float turn = Mth.cos(Mth.PI * b / bits);
            return -Math.signum(turn) * (float) Math.pow(Math.abs(turn), square);
        }

        private static float lift(int b, int bits, float square) {
            return (float) Math.pow(Math.max(0.0F, Mth.sin(Mth.PI * b / bits)), square);
        }

        private void louvers(Stroke stroke, float[] box) {
            boolean hood = panel.top;
            float a0 = hood ? box[0] : box[1];
            float a1 = hood ? box[2] : box[3];
            float l0 = hood ? box[1] : box[0];
            float l1 = hood ? box[3] : box[2];
            int count = Math.max(1, Math.round((l1 - l0) / 1.5F));
            float pitch = Math.max(0.8F, (l1 - l0) / count);
            float tall = stroke.high(0.0F);
            for (int i = 0; i < count; i++) {
                float low = l0 + (i + (stroke.backward() ? 0.85F : 0.15F)) * pitch; // (most are open at the back)
                float open = l0 + (i + (stroke.backward() ? 0.15F : 0.85F)) * pitch;
                float[] a = on(a0, low, 0.02F, hood);
                float[] b = on(a1, low, 0.02F, hood);
                float[] c = on(a1 - 0.15F, open, tall, hood);
                float[] d = on(a0 + 0.15F, open, tall, hood);
                float[] e = on(a1, open, 0.02F, hood);
                float[] f = on(a0, open, 0.02F, hood);
                float[] up = up(hood ? (a0 + a1) / 2.0F : open, hood ? open : (a0 + a1) / 2.0F);
                face(BODY, 0, PAINT, a, b, c, d, new float[] {0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 0.3F, 0.0F, 0.3F}, up);
                face(TRIM, 0, DARK, d, c, e, f, new float[] {0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, 1.0F}, minus(e, b));
                face(BODY, SMALL, PAINT, a, d, f, f, new float[] {0.0F, 0.0F, 0.2F, 0.0F, 0.2F, 0.2F, 0.2F, 0.2F}, minus(a, b));
                face(BODY, SMALL, PAINT, b, c, e, e, new float[] {0.0F, 0.0F, 0.2F, 0.0F, 0.2F, 0.2F, 0.2F, 0.2F}, minus(b, a));
            }
        }

        private void fin(Stroke stroke, float[] points) {
            int bits = 6;
            int step = (points.length / 2 - 1) / bits;
            float[][] rows = new float[bits + 1][];
            for (int k = 0; k <= bits; k++) {
                int i = k * step;
                int before = Math.max(0, i - 1);
                int after = Math.min(points.length / 2 - 1, i + 1);
                float dx = points[after * 2] - points[before * 2];
                float dy = points[after * 2 + 1] - points[before * 2 + 1];
                float length = Math.max(1.0E-3F, Mth.sqrt(dx * dx + dy * dy));
                float high = stroke.high((float) k / bits);
                rows[k] = new float[] {points[i * 2], points[i * 2 + 1], -dy / length * 0.2F, dx / length * 0.2F, high};
            }
            for (int k = 0; k < bits; k++) {
                float[] a = rows[k];
                float[] b = rows[k + 1];
                float s = (float) k / bits;
                float e = (k + 1.0F) / bits;
                float[] top0 = on(a[0], a[1], a[4]);
                float[] top1 = on(b[0], b[1], b[4]);
                for (float q : new float[] {1.0F, -1.0F}) {
                    float[] foot0 = on(a[0] + a[2] * q, a[1] + a[3] * q, -0.05F);
                    float[] foot1 = on(b[0] + b[2] * q, b[1] + b[3] * q, -0.05F);
                    face(BODY, 0, PAINT, foot0, foot1, top1, top0, new float[] {s, 1.0F, e, 1.0F, e, 0.0F, s, 0.0F}, minus(foot0, on(a[0] - a[2] * q, a[1] - a[3] * q, -0.05F)));
                }
            }
            for (int k : new int[] {0, bits}) {
                float[] a = rows[k];
                float[] near = rows[k == 0 ? 1 : bits - 1];
                float[] top = on(a[0], a[1], a[4]);
                face(BODY, SMALL, PAINT, on(a[0] + a[2], a[1] + a[3], -0.05F), on(a[0] - a[2], a[1] - a[3], -0.05F), top, top, new float[] {0.0F, 1.0F, 0.05F, 1.0F, 0.05F, 0.0F, 0.0F, 0.0F},
                        minus(on(a[0], a[1], 0.0F), on(near[0], near[1], 0.0F)));
            }
        }

        private void rivets(float[] points) {
            float length = 0.0F;
            for (int i = 2; i < points.length; i += 2) {
                length += Mth.sqrt(Mth.square(points[i] - points[i - 2]) + Mth.square(points[i + 1] - points[i - 1]));
            }
            int count = Mth.clamp(Math.round(length / 1.5F), 1, 20);
            float walked = 0.0F;
            int next = 0;
            for (int i = 2; i < points.length && next <= count; i += 2) {
                float dx = points[i] - points[i - 2];
                float dy = points[i + 1] - points[i - 1];
                float step = Mth.sqrt(dx * dx + dy * dy);
                while (next <= count && next * length / count <= walked + step + 1.0E-3F) {
                    float t = step < 1.0E-4F ? 0.0F : (next * length / count - walked) / step;
                    rivet(points[i - 2] + dx * t, points[i - 1] + dy * t);
                    next++;
                }
                walked += step;
            }
        }

        private void rivet(float x, float y) {
            float r = 0.27F;
            float[] middle = on(x, y, 0.0F);
            float[][] foot = {on(x - r, y - r, 0.0F), on(x + r, y - r, 0.0F), on(x + r, y + r, 0.0F), on(x - r, y + r, 0.0F)};
            float[][] top = new float[4][];
            for (int i = 0; i < 4; i++) {
                top[i] = plus(mix(middle, foot[i], 0.6F), up(x, y), 0.2F);
            }
            float[] all = {0.0F, 0.0F, 0.06F, 0.0F, 0.06F, 0.08F, 0.0F, 0.08F};
            face(TRIM, SMALL, STEEL, top[0], top[1], top[2], top[3], all, up(x, y));
            for (int i = 0; i < 4; i++) {
                int n = (i + 1) % 4;
                face(TRIM, SMALL, STEEL, foot[i], foot[n], top[n], top[i], all, minus(mix(foot[i], foot[n], 0.5F), middle));
            }
        }

        // ---- faces ----

        /** One face: its corners, in order round it, on this side of the car, with where each is on {@code dab} as shares of that; it looks {@code way}. */
        private void face(int bone, int flag, int dab, float[] a, float[] b, float[] c, float[] d, float[] shares, float[] way) {
            float[] n = cross(minus(c, a), minus(d, b));
            if (dot(n, n) < 1.0E-7F) {
                return; // nothing to it
            }
            boolean over = dot(n, way) < 0.0F != side < 0.0F; // (they all go round the same way, seen from where they look)
            float[][] corners = over ? new float[][] {d, c, b, a} : new float[][] {a, b, c, d};
            for (int i = 0; i < 4; i++) {
                int k = over ? 3 - i : i;
                float[] at = corners[i];
                out.corner(new float[] {at[0] * side, at[1], at[2]}, dabs[dab].u(Mth.clamp(shares[k * 2], 0.0F, 1.0F)), dabs[dab].v(Mth.clamp(shares[k * 2 + 1], 0.0F, 1.0F)));
            }
            out.face(bone, flag, way[0] * side, way[1], way[2]);
        }
    }

    // ---- sums ----

    private static float[] minus(float[] a, float[] b) {
        return new float[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    private static float[] plus(float[] a, float[] way, float by) {
        return new float[] {a[0] + way[0] * by, a[1] + way[1] * by, a[2] + way[2] * by};
    }

    private static float[] scaled(float[] a, float by) {
        return new float[] {a[0] * by, a[1] * by, a[2] * by};
    }

    private static float[] mix(float[] a, float[] b, float t) {
        return new float[] {Mth.lerp(t, a[0], b[0]), Mth.lerp(t, a[1], b[1]), Mth.lerp(t, a[2], b[2])};
    }

    private static float[] cross(float[] a, float[] b) {
        return new float[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static float dot(float[] a, float[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    private static float distance(float[] a, float[] b) {
        float[] d = minus(a, b);
        return Mth.sqrt(dot(d, d));
    }

    private static float[] unit(float[] a) {
        float length = Mth.sqrt(dot(a, a));
        return length < 1.0E-6F ? new float[] {0.0F, 1.0F, 0.0F} : scaled(a, 1.0F / length);
    }
}
